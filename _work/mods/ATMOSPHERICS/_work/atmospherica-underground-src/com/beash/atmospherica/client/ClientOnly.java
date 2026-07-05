/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraft.world.level.material.FogType
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Post
 *  net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
 *  net.neoforged.neoforge.client.event.RenderGuiEvent$Post
 *  net.neoforged.neoforge.client.event.ViewportEvent$ComputeFogColor
 *  net.neoforged.neoforge.client.event.ViewportEvent$RenderFog
 *  net.neoforged.neoforge.client.settings.IKeyConflictContext
 *  net.neoforged.neoforge.client.settings.KeyConflictContext
 *  net.neoforged.neoforge.client.settings.KeyModifier
 *  net.neoforged.neoforge.common.NeoForge
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.beash.atmospherica.client;

import com.beash.atmospherica.client.FogConfigScreen;
import com.beash.atmospherica.client.WeatherConfigScreen;
import com.beash.atmospherica.config.AtmosphereRules;
import com.beash.atmospherica.config.FogConfig;
import com.beash.atmospherica.config.FogSettings;
import com.beash.atmospherica.config.WeatherProfile;
import com.beash.atmospherica.config.WeatherSettings;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ClientOnly {
    private static final FogConfig CONFIG = FogConfig.load();
    private static KeyMapping OPEN_MENU;
    private static boolean fogInitialized;
    private static float currentStart;
    private static float currentEnd;
    private static float currentRed;
    private static float currentGreen;
    private static float currentBlue;
    private static boolean skyInitialized;
    private static float currentSkyRed;
    private static float currentSkyGreen;
    private static float currentSkyBlue;
    private static ResourceLocation lastBiomeId;
    private static ResourceLocation lastContextId;
    private static boolean currentSuppressSkyOverride;
    private static boolean currentSuppressSunriseBlend;
    private static boolean showBiomeOverlay;
    private static Level skyNightBlendWorld;
    private static boolean hasSkyNightBlendSmooth;
    private static float skyNightBlendSmooth;
    private static long skyNightBlendLastNanos;
    private static float currentCloudTintNightBlend;

    private ClientOnly() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(ClientOnly::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(ClientOnly::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientOnly::onRenderFog);
        NeoForge.EVENT_BUS.addListener(ClientOnly::onComputeFogColor);
        NeoForge.EVENT_BUS.addListener(ClientOnly::onRenderGui);
    }

    public static FogConfig config() {
        return CONFIG;
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        OPEN_MENU = new KeyMapping("key.atmospherica.open", InputConstants.Type.KEYSYM, 66, "key.categories.atmospherica");
        event.register(OPEN_MENU);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        float nightDarken;
        float nightFogDark;
        Minecraft minecraft;
        if (OPEN_MENU == null) {
            return;
        }
        if (OPEN_MENU.consumeClick()) {
            minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                minecraft.setScreen((Screen)new FogConfigScreen(minecraft.screen));
            }
        }
        minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return;
        }
        boolean fogEnabled = CONFIG.isFogEnabled();
        boolean skyEnabled = CONFIG.isSkyEnabled();
        if (!fogEnabled && !skyEnabled) {
            return;
        }
        BlockPos basePos = minecraft.gameRenderer != null ? minecraft.gameRenderer.getMainCamera().getBlockPosition() : minecraft.player.blockPosition();
        ResourceKey biomeKey = level.getBiome(basePos).unwrapKey().orElse(null);
        if (biomeKey == null) {
            return;
        }
        ResourceLocation biomeId = biomeKey.location();
        Biome baseBiome = (Biome)level.getBiome(basePos).value();
        int baseDefaultColor = baseBiome.getSpecialEffects().getFogColor();
        int baseDefaultSkyColor = baseBiome.getSpecialEffects().getSkyColor();
        AtmosphereContext context = ClientOnly.resolveAtmosphereContext(level, basePos, biomeId);
        boolean contextChanged = lastContextId == null || !lastContextId.equals((Object)context.id);
        boolean biomeChanged = lastBiomeId == null || !lastBiomeId.equals((Object)biomeId);
        float nightFactor = context.ignoreNight ? 0.0f : ClientOnly.getNightBlend((Level)level);
        float skyNightFactor = context.ignoreNight ? 0.0f : ClientOnly.getSmoothedSkyNightBlend((Level)level);
        currentCloudTintNightBlend = skyNightFactor;
        boolean createdBase = !context.syntheticProfile && !CONFIG.has(biomeId);
        FogSettings centerSettings = context.syntheticProfile ? context.profile : CONFIG.getOrCreate(biomeId, baseDefaultColor, baseDefaultSkyColor);
        int blendRadius = context.useBiomeBlend ? (Integer)minecraft.options.biomeBlendRadius().get() : 0;
        float sumStart = 0.0f;
        float sumEnd = 0.0f;
        float sumDensity = 0.0f;
        float sumNightStart = 0.0f;
        float sumNightEnd = 0.0f;
        float sumNightDensity = 0.0f;
        float sumNightSkyDarken = 0.0f;
        int sumDayRed = 0;
        int sumDayGreen = 0;
        int sumDayBlue = 0;
        int sumNightRed = 0;
        int sumNightGreen = 0;
        int sumNightBlue = 0;
        int sumSkyRed = 0;
        int sumSkyGreen = 0;
        int sumSkyBlue = 0;
        int samples = 0;
        if (blendRadius > 0) {
            for (int dx = -blendRadius; dx <= blendRadius; ++dx) {
                for (int dz = -blendRadius; dz <= blendRadius; ++dz) {
                    BlockPos pos = basePos.offset(dx, 0, dz);
                    Biome biome = (Biome)level.getBiome(pos).value();
                    ResourceKey key = level.getBiome(pos).unwrapKey().orElse(null);
                    if (key == null) continue;
                    int defaultColor = biome.getSpecialEffects().getFogColor();
                    int defaultSkyColor = biome.getSpecialEffects().getSkyColor();
                    FogSettings settings = CONFIG.getOrCreate(key.location(), defaultColor, defaultSkyColor);
                    sumStart += settings.getStart();
                    sumEnd += settings.getEnd();
                    sumDensity += settings.getDensity();
                    sumNightStart += settings.getNightStart();
                    sumNightEnd += settings.getNightEnd();
                    sumNightDensity += settings.getNightDensity();
                    sumNightSkyDarken += settings.getNightSkyDarken();
                    int dayColor = settings.getColor();
                    sumDayRed += dayColor >> 16 & 0xFF;
                    sumDayGreen += dayColor >> 8 & 0xFF;
                    sumDayBlue += dayColor & 0xFF;
                    int nightColor = settings.getNightColor();
                    sumNightRed += nightColor >> 16 & 0xFF;
                    sumNightGreen += nightColor >> 8 & 0xFF;
                    sumNightBlue += nightColor & 0xFF;
                    int skyColor = settings.getSkyColor();
                    sumSkyRed += skyColor >> 16 & 0xFF;
                    sumSkyGreen += skyColor >> 8 & 0xFF;
                    sumSkyBlue += skyColor & 0xFF;
                    ++samples;
                }
            }
        }
        if (samples == 0) {
            sumStart = centerSettings.getStart();
            sumEnd = centerSettings.getEnd();
            sumDensity = centerSettings.getDensity();
            sumNightStart = centerSettings.getNightStart();
            sumNightEnd = centerSettings.getNightEnd();
            sumNightDensity = centerSettings.getNightDensity();
            sumNightSkyDarken = centerSettings.getNightSkyDarken();
            int dayColor = centerSettings.getColor();
            sumDayRed = dayColor >> 16 & 0xFF;
            sumDayGreen = dayColor >> 8 & 0xFF;
            sumDayBlue = dayColor & 0xFF;
            int nightColor = centerSettings.getNightColor();
            sumNightRed = nightColor >> 16 & 0xFF;
            sumNightGreen = nightColor >> 8 & 0xFF;
            sumNightBlue = nightColor & 0xFF;
            int skyColor = centerSettings.getSkyColor();
            sumSkyRed = skyColor >> 16 & 0xFF;
            sumSkyGreen = skyColor >> 8 & 0xFF;
            sumSkyBlue = skyColor & 0xFF;
            samples = 1;
        }
        float avgStart = sumStart / (float)samples;
        float avgEnd = sumEnd / (float)samples;
        float avgDensity = sumDensity / (float)samples;
        float avgNightStart = sumNightStart / (float)samples;
        float avgNightEnd = sumNightEnd / (float)samples;
        float avgNightDensity = sumNightDensity / (float)samples;
        float avgNightSkyDarken = sumNightSkyDarken / (float)samples;
        int dayColor = sumDayRed / samples << 16 | sumDayGreen / samples << 8 | sumDayBlue / samples;
        int nightColor = sumNightRed / samples << 16 | sumNightGreen / samples << 8 | sumNightBlue / samples;
        int skyColor = sumSkyRed / samples << 16 | sumSkyGreen / samples << 8 | sumSkyBlue / samples;
        float baseStart = ClientOnly.lerp(avgStart, avgNightStart, nightFactor);
        float baseEnd = ClientOnly.lerp(avgEnd, avgNightEnd, nightFactor);
        float baseDensity = ClientOnly.lerp(avgDensity, avgNightDensity, nightFactor);
        WeatherProfile profile = null;
        float weatherStrength = 0.0f;
        if (!context.ignoreWeather) {
            WeatherSettings weather = CONFIG.weather(biomeId);
            float rainLevel = level.getRainLevel(1.0f);
            float thunderLevel = level.getThunderLevel(1.0f);
            if (thunderLevel > 0.0f) {
                profile = weather.thunder;
                weatherStrength = thunderLevel;
            } else if (rainLevel > 0.0f) {
                profile = weather.rain;
                weatherStrength = rainLevel;
            }
        }
        if (profile != null && weatherStrength > 0.0f) {
            float startMul = ClientOnly.lerp(1.0f, profile.fogStart, weatherStrength);
            float endMul = ClientOnly.lerp(1.0f, profile.fogEnd, weatherStrength);
            baseStart *= startMul;
            baseEnd *= endMul;
        }
        float targetStart = Math.max(0.0f, baseStart);
        float targetEnd = Math.max(targetStart + 1.0f, baseEnd);
        float density = Math.max(0.05f, baseDensity);
        if (profile != null && weatherStrength > 0.0f) {
            density *= ClientOnly.lerp(1.0f, profile.density, weatherStrength);
        }
        density = Math.max(0.05f, density);
        float range = Math.max(1.0f, targetEnd - targetStart);
        targetEnd = targetStart + range / density;
        float targetRed = ClientOnly.lerp((float)(dayColor >> 16 & 0xFF) / 255.0f, (float)(nightColor >> 16 & 0xFF) / 255.0f, nightFactor);
        float targetGreen = ClientOnly.lerp((float)(dayColor >> 8 & 0xFF) / 255.0f, (float)(nightColor >> 8 & 0xFF) / 255.0f, nightFactor);
        float targetBlue = ClientOnly.lerp((float)(dayColor & 0xFF) / 255.0f, (float)(nightColor & 0xFF) / 255.0f, nightFactor);
        if (profile != null && weatherStrength > 0.0f && profile.hasFogColor()) {
            int weatherColor = profile.getFogColorOrDefault(dayColor);
            targetRed = ClientOnly.lerp(targetRed, (float)(weatherColor >> 16 & 0xFF) / 255.0f, weatherStrength);
            targetGreen = ClientOnly.lerp(targetGreen, (float)(weatherColor >> 8 & 0xFF) / 255.0f, weatherStrength);
            targetBlue = ClientOnly.lerp(targetBlue, (float)(weatherColor & 0xFF) / 255.0f, weatherStrength);
        }
        if (profile != null && weatherStrength > 0.0f && nightFactor > 0.0f && (nightFogDark = Mth.clamp((float)(profile.fog * weatherStrength * nightFactor), (float)0.0f, (float)1.0f)) > 0.0f) {
            float fogMul = 1.0f - nightFogDark;
            targetRed *= fogMul;
            targetGreen *= fogMul;
            targetBlue *= fogMul;
        }
        currentSuppressSkyOverride = context.suppressSkyOverride;
        currentSuppressSunriseBlend = context.suppressSkyOverride;
        if (!fogInitialized) {
            currentStart = targetStart;
            currentEnd = targetEnd;
            currentRed = targetRed;
            currentGreen = targetGreen;
            currentBlue = targetBlue;
            fogInitialized = true;
        }
        float targetSkyRed = (float)(skyColor >> 16 & 0xFF) / 255.0f;
        float targetSkyGreen = (float)(skyColor >> 8 & 0xFF) / 255.0f;
        float targetSkyBlue = (float)(skyColor & 0xFF) / 255.0f;
        if (skyNightFactor > 0.0f && (nightDarken = Mth.clamp((float)(avgNightSkyDarken * skyNightFactor), (float)0.0f, (float)1.0f)) > 0.0f) {
            float nightMul = 1.0f - nightDarken;
            targetSkyRed *= nightMul;
            targetSkyGreen *= nightMul;
            targetSkyBlue *= nightMul;
        }
        if (profile != null && weatherStrength > 0.0f) {
            float skyDark = Mth.clamp((float)(profile.sky * weatherStrength), (float)0.0f, (float)1.0f);
            float skyMul = 1.0f - skyDark;
            targetSkyRed *= skyMul;
            targetSkyGreen *= skyMul;
            targetSkyBlue *= skyMul;
        }
        if (!skyInitialized) {
            currentSkyRed = targetSkyRed;
            currentSkyGreen = targetSkyGreen;
            currentSkyBlue = targetSkyBlue;
            skyInitialized = true;
        }
        if (createdBase) {
            CONFIG.save();
        }
        if ((minecraft.screen instanceof FogConfigScreen || minecraft.screen instanceof WeatherConfigScreen || minecraft.screen instanceof AtmosphereRulesScreen) && !contextChanged && !biomeChanged) {
            currentStart = targetStart;
            currentEnd = targetEnd;
            currentRed = targetRed;
            currentGreen = targetGreen;
            currentBlue = targetBlue;
            currentSkyRed = targetSkyRed;
            currentSkyGreen = targetSkyGreen;
            currentSkyBlue = targetSkyBlue;
            return;
        }
        float speed = Math.max(0.0f, centerSettings.getTransitionSpeed());
        if (speed <= 0.0f) {
            currentStart = targetStart;
            currentEnd = targetEnd;
            currentRed = targetRed;
            currentGreen = targetGreen;
            currentBlue = targetBlue;
            currentSkyRed = targetSkyRed;
            currentSkyGreen = targetSkyGreen;
            currentSkyBlue = targetSkyBlue;
            lastBiomeId = biomeId;
            lastContextId = context.id;
            return;
        }
        float factor = Math.min(1.0f, speed * 0.02f);
        if (contextChanged || biomeChanged) {
            factor = Math.min(factor, 0.05f);
        }
        currentStart = ClientOnly.lerp(currentStart, targetStart, factor);
        currentEnd = ClientOnly.lerp(currentEnd, targetEnd, factor);
        currentRed = ClientOnly.lerp(currentRed, targetRed, factor);
        currentGreen = ClientOnly.lerp(currentGreen, targetGreen, factor);
        currentBlue = ClientOnly.lerp(currentBlue, targetBlue, factor);
        currentSkyRed = ClientOnly.lerp(currentSkyRed, targetSkyRed, factor);
        currentSkyGreen = ClientOnly.lerp(currentSkyGreen, targetSkyGreen, factor);
        currentSkyBlue = ClientOnly.lerp(currentSkyBlue, targetSkyBlue, factor);
        lastBiomeId = biomeId;
        lastContextId = context.id;
    }

    private static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return;
        }
        if (!CONFIG.isFogEnabled()) {
            return;
        }
        FogType fogType = event.getCamera().getFluidInCamera();
        if (fogType == FogType.WATER || fogType == FogType.LAVA || fogType == FogType.POWDER_SNOW) {
            return;
        }
        ResourceKey biomeKey = level.getBiome(minecraft.player.blockPosition()).unwrapKey().orElse(null);
        if (biomeKey == null) {
            return;
        }
        if (!fogInitialized) {
            return;
        }
        event.setNearPlaneDistance(currentStart);
        event.setFarPlaneDistance(currentEnd);
        event.setCanceled(true);
    }

    private static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return;
        }
        if (!CONFIG.isFogEnabled()) {
            return;
        }
        FogType fogType = event.getCamera().getFluidInCamera();
        if (fogType == FogType.WATER || fogType == FogType.LAVA || fogType == FogType.POWDER_SNOW) {
            return;
        }
        ResourceKey biomeKey = level.getBiome(minecraft.player.blockPosition()).unwrapKey().orElse(null);
        if (biomeKey == null) {
            return;
        }
        if (!fogInitialized) {
            return;
        }
        float red = currentRed;
        float green = currentGreen;
        float blue = currentBlue;
        float partialTick = (float)event.getPartialTick();
        float rainLevel = level.getRainLevel(partialTick);
        float thunderLevel = level.getThunderLevel(partialTick);
        float[] sunrise = level.effects().getSunriseColor(level.getTimeOfDay(partialTick), partialTick);
        if (!currentSuppressSunriseBlend && sunrise != null && rainLevel <= 0.0f && thunderLevel <= 0.0f) {
            Vector3f look = event.getCamera().getLookVector();
            float horizon = 1.0f - Math.abs(look.y());
            float sunAngle = level.getSunAngle(partialTick);
            Vector3f sunDir = new Vector3f(-Mth.sin((float)sunAngle), Mth.cos((float)sunAngle), 0.0f);
            float towardSun = look.dot((Vector3fc)sunDir);
            towardSun = Mth.clamp((float)((towardSun + 1.0f) * 0.5f), (float)0.0f, (float)1.0f);
            float blend = Mth.clamp((float)(sunrise[3] * horizon * towardSun), (float)0.0f, (float)1.0f);
            red = Mth.lerp((float)blend, (float)red, (float)sunrise[0]);
            green = Mth.lerp((float)blend, (float)green, (float)sunrise[1]);
            blue = Mth.lerp((float)blend, (float)blue, (float)sunrise[2]);
        }
        event.setRed(red);
        event.setGreen(green);
        event.setBlue(blue);
    }

    public static Vec3 getSkyColor() {
        if (!CONFIG.isSkyEnabled() || !skyInitialized || currentSuppressSkyOverride) {
            return null;
        }
        return new Vec3((double)currentSkyRed, (double)currentSkyGreen, (double)currentSkyBlue);
    }

    public static Vec3 getCloudColorTinted(Vec3 vanillaCloudColor, float partialTick) {
        if (vanillaCloudColor == null || !CONFIG.isCloudTintEnabled() || !CONFIG.isSkyEnabled() || !skyInitialized || currentSuppressSkyOverride) {
            return vanillaCloudColor;
        }
        float nightBlend = Mth.clamp((float)currentCloudTintNightBlend, (float)0.0f, (float)1.0f);
        float strength = ClientOnly.lerp(CONFIG.getCloudTintStrength(), CONFIG.getCloudTintNightStrength(), nightBlend);
        if (strength <= 0.0f) {
            return vanillaCloudColor;
        }
        float skyMax = Math.max(0.001f, Math.max(currentSkyRed, Math.max(currentSkyGreen, currentSkyBlue)));
        float skyHueRed = Mth.clamp((float)(currentSkyRed / skyMax), (float)0.0f, (float)1.0f);
        float skyHueGreen = Mth.clamp((float)(currentSkyGreen / skyMax), (float)0.0f, (float)1.0f);
        float skyHueBlue = Mth.clamp((float)(currentSkyBlue / skyMax), (float)0.0f, (float)1.0f);
        float tintRed = ClientOnly.lerp(1.0f, skyHueRed, strength);
        float tintGreen = ClientOnly.lerp(1.0f, skyHueGreen, strength);
        float tintBlue = ClientOnly.lerp(1.0f, skyHueBlue, strength);
        return new Vec3(
            (double)Mth.clamp((float)((float)vanillaCloudColor.x * tintRed), (float)0.0f, (float)1.0f),
            (double)Mth.clamp((float)((float)vanillaCloudColor.y * tintGreen), (float)0.0f, (float)1.0f),
            (double)Mth.clamp((float)((float)vanillaCloudColor.z * tintBlue), (float)0.0f, (float)1.0f)
        );
    }

    private static AtmosphereContext resolveAtmosphereContext(ClientLevel level, BlockPos pos, ResourceLocation biomeId) {
        AtmosphereRules rules = CONFIG.atmosphereRules();
        ResourceLocation dimensionId = level.dimension().location();
        AtmosphereRules.StableContextRule dimensionRule = rules.dimensionRules.get(dimensionId.toString());
        if (dimensionRule != null && ("minecraft:the_nether".equals(dimensionId.toString()) || "minecraft:the_end".equals(dimensionId.toString()))) {
            return new AtmosphereContext(
                ResourceLocation.fromNamespaceAndPath("atmospherica", "dimension/" + dimensionId.getNamespace() + "/" + dimensionId.getPath()),
                null,
                false,
                true,
                dimensionRule.ignoreNight,
                dimensionRule.ignoreWeather,
                dimensionRule.suppressSkyOverride
            );
        }
        if (rules.caveBiomes.matches(biomeId)) {
            return new AtmosphereContext(
                ResourceLocation.fromNamespaceAndPath("atmospherica", "cave/" + biomeId.getNamespace() + "/" + biomeId.getPath()),
                null,
                false,
                true,
                rules.caveBiomes.ignoreNight,
                rules.caveBiomes.ignoreWeather,
                rules.caveBiomes.suppressSkyOverride
            );
        }
        AtmosphereRules.UndergroundRules underground = rules.underground;
        boolean belowThreshold = pos.getY() <= underground.thresholdY;
        boolean noSky = !underground.requireNoSky || !level.canSeeSkyFromBelowWater(pos);
        if (underground.enabled && belowThreshold && noSky) {
            return new AtmosphereContext(
                ResourceLocation.fromNamespaceAndPath("atmospherica", "underground"),
                underground.profile,
                true,
                false,
                underground.ignoreNight,
                underground.ignoreWeather,
                underground.suppressSkyOverride
            );
        }
        return new AtmosphereContext(
            ResourceLocation.fromNamespaceAndPath("atmospherica", "surface/" + biomeId.getNamespace() + "/" + biomeId.getPath()),
            null,
            false,
            true,
            false,
            false,
            false
        );
    }

    private static final class AtmosphereContext {
        final ResourceLocation id;
        final FogSettings profile;
        final boolean syntheticProfile;
        final boolean useBiomeBlend;
        final boolean ignoreNight;
        final boolean ignoreWeather;
        final boolean suppressSkyOverride;

        AtmosphereContext(ResourceLocation id, FogSettings profile, boolean syntheticProfile, boolean useBiomeBlend, boolean ignoreNight, boolean ignoreWeather, boolean suppressSkyOverride) {
            this.id = id;
            this.profile = profile;
            this.syntheticProfile = syntheticProfile;
            this.useBiomeBlend = useBiomeBlend;
            this.ignoreNight = ignoreNight;
            this.ignoreWeather = ignoreWeather;
            this.suppressSkyOverride = suppressSkyOverride;
        }
    }

    public static ClientLevel minecraftLevel() {
        return Minecraft.getInstance().level;
    }

    public static boolean isBiomeOverlayEnabled() {
        return showBiomeOverlay;
    }

    public static void toggleBiomeOverlay() {
        showBiomeOverlay = !showBiomeOverlay;
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return;
        }
        if (!showBiomeOverlay) {
            return;
        }
        ResourceKey biomeKey = level.getBiome(minecraft.player.blockPosition()).unwrapKey().orElse(null);
        if (biomeKey == null) {
            return;
        }
        String name = biomeKey.location().toString();
        int x = 8;
        int y = 12;
        int textColor = 0xFFFFFF;
        int width = minecraft.font.width(name);
        int height = 10;
        event.getGuiGraphics().fill(x - 3, y - 3, x + width + 3, y + height + 3, 0x66000000);
        event.getGuiGraphics().drawString(minecraft.font, name, x, y, textColor, false);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float getNightBlend(Level level) {
        long time = level.getDayTime() % 24000L;
        if (time < 12100L) {
            return 0.0f;
        }
        if (time < 14000L) {
            float t = (float)(time - 12100L) / 1900.0f;
            return (float)Math.sqrt(Mth.clamp((float)t, (float)0.0f, (float)1.0f));
        }
        if (time <= 22000L) {
            return 1.0f;
        }
        if (time <= 24000L) {
            return 1.0f - (float)(time - 22000L) / 2000.0f;
        }
        return 0.0f;
    }

    private static float getSkyNightBlend(Level level) {
        long time = level.getDayTime() % 24000L;
        if (time < 12000L) {
            return 0.0f;
        }
        if (time < 14000L) {
            return ClientOnly.smoothstep(12000.0f, 14000.0f, time);
        }
        if (time <= 22000L) {
            return 1.0f;
        }
        if (time <= 24000L) {
            return 1.0f - ClientOnly.smoothstep(22000.0f, 24000.0f, time);
        }
        return 0.0f;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Mth.clamp((float)((x - edge0) / (edge1 - edge0)), (float)0.0f, (float)1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private static float getSmoothedSkyNightBlend(Level level) {
        if (skyNightBlendWorld != level) {
            hasSkyNightBlendSmooth = false;
            skyNightBlendWorld = level;
        }
        float target = ClientOnly.getSkyNightBlend(level);
        long now = System.nanoTime();
        if (!hasSkyNightBlendSmooth) {
            skyNightBlendSmooth = target;
            skyNightBlendLastNanos = now;
            hasSkyNightBlendSmooth = true;
            return target;
        }
        float dt = Math.max(0.0f, Math.min(0.5f, (float)(now - skyNightBlendLastNanos) / 1.0E9f));
        skyNightBlendLastNanos = now;
        float alpha = ClientOnly.expAlpha(dt, 0.85f);
        skyNightBlendSmooth = Mth.lerp((float)alpha, (float)skyNightBlendSmooth, (float)target);
        return skyNightBlendSmooth;
    }

    private static float expAlpha(float dtSeconds, float tauSeconds) {
        if (tauSeconds <= 0.0f) {
            return 1.0f;
        }
        return (float)(1.0 - Math.exp(-dtSeconds / tauSeconds));
    }

    static {
        fogInitialized = false;
        skyInitialized = false;
        showBiomeOverlay = false;
    }
}
