package com.beash.atmospherica.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class AtmosphereRules {
    public UndergroundRules underground = new UndergroundRules();
    public CaveBiomeRules caveBiomes = new CaveBiomeRules();
    public Map<String, StableContextRule> dimensionRules = new HashMap<String, StableContextRule>();

    public void sanitize() {
        if (this.underground == null) {
            this.underground = new UndergroundRules();
        }
        this.underground.sanitize();
        if (this.caveBiomes == null) {
            this.caveBiomes = new CaveBiomeRules();
        }
        this.caveBiomes.sanitize();
        if (this.dimensionRules == null) {
            this.dimensionRules = new HashMap<String, StableContextRule>();
        }
        this.dimensionRules.values().removeIf(rule -> rule == null);
        this.dimensionRules.computeIfAbsent("minecraft:the_nether", key -> StableContextRule.stable());
        this.dimensionRules.computeIfAbsent("minecraft:the_end", key -> StableContextRule.stable());
        for (StableContextRule rule : this.dimensionRules.values()) {
            rule.sanitize();
        }
    }

    public static final class UndergroundRules {
        public boolean enabled = true;
        public int thresholdY = 56;
        public boolean requireNoSky = true;
        public boolean ignoreNight = true;
        public boolean ignoreWeather = true;
        public boolean suppressSkyOverride = true;
        public FogSettings profile = new FogSettings(0.0f, 96.0f, 1.65f, 0.8f, 0x25272D, 0x171A20, 0.0f, 96.0f, 1.65f, 0x25272D, 0.0f);

        public void sanitize() {
            this.thresholdY = Math.max(-64, Math.min(320, this.thresholdY));
            if (this.profile == null) {
                this.profile = new FogSettings(0.0f, 96.0f, 1.65f, 0.8f, 0x25272D, 0x171A20, 0.0f, 96.0f, 1.65f, 0x25272D, 0.0f);
            }
            this.profile.sanitize(0x25272D, 0x171A20);
        }
    }

    public static final class CaveBiomeRules {
        public boolean enabled = true;
        public boolean matchCaveName = true;
        public boolean ignoreNight = true;
        public boolean ignoreWeather = true;
        public boolean suppressSkyOverride = true;
        public List<String> biomeIds = new ArrayList<String>();

        public void sanitize() {
            if (this.biomeIds == null) {
                this.biomeIds = new ArrayList<String>();
            }
            this.biomeIds.removeIf(id -> id == null || id.trim().isEmpty());
            this.addDefault("minecraft:dripstone_caves");
            this.addDefault("minecraft:lush_caves");
            this.addDefault("minecraft:deep_dark");
        }

        public boolean matches(ResourceLocation biomeId) {
            if (!this.enabled || biomeId == null) {
                return false;
            }
            String full = biomeId.toString();
            for (String id : this.biomeIds) {
                if (full.equals(id.trim())) {
                    return true;
                }
            }
            if (!this.matchCaveName) {
                return false;
            }
            String path = biomeId.getPath();
            return path.contains("cave") || path.contains("caves") || path.equals("deep_dark");
        }

        public String idsText() {
            return String.join(",", this.biomeIds);
        }

        public void setIdsText(String text) {
            this.biomeIds.clear();
            if (text != null) {
                for (String part : text.split(",")) {
                    String id = part.trim();
                    if (!id.isEmpty()) {
                        this.biomeIds.add(id);
                    }
                }
            }
            this.sanitize();
        }

        private void addDefault(String id) {
            if (!this.biomeIds.contains(id)) {
                this.biomeIds.add(id);
            }
        }
    }

    public static final class StableContextRule {
        public boolean ignoreNight = true;
        public boolean ignoreWeather = true;
        public boolean suppressSkyOverride = true;

        public static StableContextRule stable() {
            return new StableContextRule();
        }

        public void sanitize() {
        }
    }
}
