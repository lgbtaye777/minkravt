/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.fml.loading.FMLPaths
 */
package com.beash.atmospherica.config;

import com.beash.atmospherica.config.FogSettings;
import com.beash.atmospherica.config.StarsSettings;
import com.beash.atmospherica.config.WeatherProfile;
import com.beash.atmospherica.config.WeatherSettings;
import com.beash.atmospherica.config.AtmosphereRules;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

public final class FogConfig {
    private static final String FILE_NAME = "atmospherica.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, FogSettings> byBiome = new HashMap<String, FogSettings>();
    private Map<String, WeatherSettings> weatherByBiome = new HashMap<String, WeatherSettings>();
    private WeatherSettings weather = new WeatherSettings();
    private StarsSettings stars = new StarsSettings();
    private AtmosphereRules atmosphereRules = new AtmosphereRules();
    private Boolean fogEnabled;
    private Boolean skyEnabled;
    private Boolean cloudTintEnabled;
    private Float cloudTintStrength;
    private Float cloudTintNightStrength;

    public void save() {
        Path path = FogConfig.getPath();
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
        }
        catch (IOException ex) {
            return;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, new OpenOption[0]);){
            GSON.toJson((Object)this, (Appendable)writer);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public FogSettings getOrCreate(ResourceLocation biomeId, int defaultColor, int defaultSkyColor) {
        FogSettings settings = this.byBiome.computeIfAbsent(biomeId.toString(), key -> new FogSettings(0.0f, 128.0f, 1.0f, 1.0f, defaultColor, defaultSkyColor, 0.0f, 96.0f, 1.25f, 1973807, 1.0f));
        settings.sanitize(defaultColor, defaultSkyColor);
        return settings;
    }

    public WeatherSettings weather() {
        return this.weather(null);
    }

    public WeatherSettings weather(ResourceLocation biomeId) {
        if (biomeId == null) {
            if (this.weather == null) {
                this.weather = new WeatherSettings();
            }
            this.weather.sanitize();
            return this.weather;
        }
        if (this.weatherByBiome == null) {
            this.weatherByBiome = new HashMap<String, WeatherSettings>();
        }
        WeatherSettings settings = this.weatherByBiome.computeIfAbsent(biomeId.toString(), key -> {
            WeatherSettings created = new WeatherSettings();
            if (this.weather != null) {
                this.weather.sanitize();
                FogConfig.copyWeather(this.weather.rain, created.rain);
                FogConfig.copyWeather(this.weather.thunder, created.thunder);
            }
            return created;
        });
        settings.sanitize();
        return settings;
    }

    public void removeWeather(ResourceLocation biomeId) {
        if (biomeId == null || this.weatherByBiome == null) {
            return;
        }
        this.weatherByBiome.remove(biomeId.toString());
    }

    private static void copyWeather(WeatherProfile source, WeatherProfile target) {
        target.fog = source.fog;
        target.sky = source.sky;
        target.fogStart = source.fogStart;
        target.fogEnd = source.fogEnd;
        target.density = source.density;
        target.fogColor = source.fogColor;
    }

    public void sanitize() {
        if (this.weather == null) {
            this.weather = new WeatherSettings();
        }
        this.weather.sanitize();
        if (this.atmosphereRules == null) {
            this.atmosphereRules = new AtmosphereRules();
        }
        this.atmosphereRules.sanitize();
        if (this.cloudTintStrength != null) {
            this.cloudTintStrength = Math.max(0.0f, Math.min(1.0f, this.cloudTintStrength.floatValue()));
        }
        if (this.cloudTintNightStrength != null) {
            this.cloudTintNightStrength = Math.max(0.0f, Math.min(1.0f, this.cloudTintNightStrength.floatValue()));
        }
        if (this.weatherByBiome == null) {
            this.weatherByBiome = new HashMap<String, WeatherSettings>();
            return;
        }
        this.weatherByBiome.values().removeIf(settings -> settings == null);
        for (WeatherSettings settings2 : this.weatherByBiome.values()) {
            settings2.sanitize();
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static FogConfig load() {
        Path path = FogConfig.getPath();
        if (!Files.exists(path, new LinkOption[0])) {
            return new FogConfig();
        }
        try (BufferedReader reader = Files.newBufferedReader(path);){
            FogConfig loaded = (FogConfig)GSON.fromJson((Reader)reader, FogConfig.class);
            if (loaded == null || loaded.byBiome == null) {
                FogConfig fogConfig2 = new FogConfig();
                return fogConfig2;
            }
            loaded.sanitize();
            FogConfig fogConfig = loaded;
            return fogConfig;
        }
        catch (IOException ex) {
            return new FogConfig();
        }
    }

    public boolean isFogEnabled() {
        return this.fogEnabled == null || this.fogEnabled != false;
    }

    public void setFogEnabled(boolean enabled) {
        this.fogEnabled = enabled;
    }

    public boolean isSkyEnabled() {
        return this.skyEnabled == null || this.skyEnabled != false;
    }

    public void setSkyEnabled(boolean enabled) {
        this.skyEnabled = enabled;
    }

    public boolean isCloudTintEnabled() {
        return this.cloudTintEnabled == null || this.cloudTintEnabled != false;
    }

    public void setCloudTintEnabled(boolean enabled) {
        this.cloudTintEnabled = enabled;
    }

    public float getCloudTintStrength() {
        if (this.cloudTintStrength == null) {
            return 0.35f;
        }
        return Math.max(0.0f, Math.min(1.0f, this.cloudTintStrength.floatValue()));
    }

    public void setCloudTintStrength(float strength) {
        this.cloudTintStrength = Math.max(0.0f, Math.min(1.0f, strength));
    }

    public float getCloudTintNightStrength() {
        if (this.cloudTintNightStrength == null) {
            return 0.25f;
        }
        return Math.max(0.0f, Math.min(1.0f, this.cloudTintNightStrength.floatValue()));
    }

    public void setCloudTintNightStrength(float strength) {
        this.cloudTintNightStrength = Math.max(0.0f, Math.min(1.0f, strength));
    }

    public StarsSettings stars() {
        if (this.stars == null) {
            this.stars = new StarsSettings();
        }
        this.stars.sanitize();
        return this.stars;
    }

    public AtmosphereRules atmosphereRules() {
        if (this.atmosphereRules == null) {
            this.atmosphereRules = new AtmosphereRules();
        }
        this.atmosphereRules.sanitize();
        return this.atmosphereRules;
    }

    public int configCount() {
        return this.byBiome.size();
    }

    public boolean has(ResourceLocation biomeId) {
        return this.byBiome.containsKey(biomeId.toString());
    }

    public void remove(ResourceLocation biomeId) {
        this.byBiome.remove(biomeId.toString());
    }

    public void clear() {
        this.byBiome.clear();
        if (this.weatherByBiome != null) {
            this.weatherByBiome.clear();
        }
    }

    private static Path getPath() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
    }
}
