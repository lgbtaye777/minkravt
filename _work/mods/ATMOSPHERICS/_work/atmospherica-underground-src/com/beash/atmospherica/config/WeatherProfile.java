/*
 * Decompiled with CFR 0.152.
 */
package com.beash.atmospherica.config;

public final class WeatherProfile {
    public float fog = 0.15f;
    public float sky = 0.15f;
    public float fogStart = 1.0f;
    public float fogEnd = 1.0f;
    public float density = 1.0f;
    public Integer fogColor;

    public void sanitize() {
        this.fog = WeatherProfile.clamp01(this.fog);
        this.sky = WeatherProfile.clamp01(this.sky);
        this.fogStart = WeatherProfile.clampDistance(this.fogStart);
        this.fogEnd = WeatherProfile.clampDistance(this.fogEnd);
        this.density = WeatherProfile.clampDistance(this.density);
        if (this.fogColor != null) {
            this.fogColor = this.fogColor & 0xFFFFFF;
        }
    }

    public int getFogColorOrDefault(int fallback) {
        return this.fogColor == null ? fallback & 0xFFFFFF : this.fogColor & 0xFFFFFF;
    }

    public boolean hasFogColor() {
        return this.fogColor != null;
    }

    public void clearFogColor() {
        this.fogColor = null;
    }

    private static float clamp01(float value) {
        if (value < 0.0f) {
            return 0.0f;
        }
        return Math.min(value, 1.0f);
    }

    private static float clampDistance(float value) {
        if (value < 0.0f) {
            return 0.0f;
        }
        return Math.min(value, 5.0f);
    }
}
