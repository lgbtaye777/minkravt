/*
 * Decompiled with CFR 0.152.
 */
package com.beash.atmospherica.config;

public final class StarsSettings {
    public boolean enabled = true;
    public float amount = 100.0f;
    public float brightness = 1.0f;
    public float twinkle = 0.35f;
    public boolean dayStars = false;
    public float dayAmount = 100.0f;
    public float dayBrightness = 1.0f;
    public float dayTwinkle = 0.35f;

    public void sanitize() {
        this.amount = StarsSettings.clamp(this.amount, 0.0f, 1000.0f);
        this.brightness = StarsSettings.clamp(this.brightness, 0.0f, 2.0f);
        this.twinkle = StarsSettings.clamp(this.twinkle, 0.0f, 1.0f);
        this.dayAmount = StarsSettings.clamp(this.dayAmount, 0.0f, 1000.0f);
        this.dayBrightness = StarsSettings.clamp(this.dayBrightness, 0.0f, 2.0f);
        this.dayTwinkle = StarsSettings.clamp(this.dayTwinkle, 0.0f, 1.0f);
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}

