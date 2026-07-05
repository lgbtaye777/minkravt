/*
 * Decompiled with CFR 0.152.
 */
package com.beash.atmospherica.config;

public final class FogSettings {
    public static final float DEFAULT_START = 0.0f;
    public static final float DEFAULT_END = 128.0f;
    public static final float DEFAULT_DENSITY = 1.0f;
    public static final float DEFAULT_TRANSITION = 1.0f;
    public static final float DEFAULT_NIGHT_START = 0.0f;
    public static final float DEFAULT_NIGHT_END = 96.0f;
    public static final float DEFAULT_NIGHT_DENSITY = 1.25f;
    public static final int DEFAULT_NIGHT_COLOR = 1973807;
    public static final float DEFAULT_NIGHT_SKY_DARKEN = 1.0f;
    private float start;
    private float end;
    private float density;
    private float transitionSpeed;
    private int color;
    private int skyColor;
    private float nightStart;
    private float nightEnd;
    private float nightDensity;
    private int nightColor;
    private float nightSkyDarken;

    public FogSettings() {
        this(0.0f, 128.0f, 1.0f, 1.0f, 12638463, 8037631, 0.0f, 96.0f, 1.25f, 1973807, 1.0f);
    }

    public FogSettings(float start, float end, float density, float transitionSpeed, int color, int skyColor, float nightStart, float nightEnd, float nightDensity, int nightColor, float nightSkyDarken) {
        this.start = start;
        this.end = end;
        this.density = density;
        this.transitionSpeed = transitionSpeed;
        this.color = color;
        this.skyColor = skyColor;
        this.nightStart = nightStart;
        this.nightEnd = nightEnd;
        this.nightDensity = nightDensity;
        this.nightColor = nightColor;
        this.nightSkyDarken = nightSkyDarken;
    }

    public float getStart() {
        return this.start;
    }

    public void setStart(float start) {
        this.start = start;
    }

    public float getEnd() {
        return this.end;
    }

    public void setEnd(float end) {
        this.end = end;
    }

    public float getDensity() {
        return this.density;
    }

    public void setDensity(float density) {
        this.density = density;
    }

    public float getTransitionSpeed() {
        return this.transitionSpeed;
    }

    public void setTransitionSpeed(float transitionSpeed) {
        this.transitionSpeed = transitionSpeed;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color & 0xFFFFFF;
    }

    public int getSkyColor() {
        return this.skyColor;
    }

    public void setSkyColor(int skyColor) {
        this.skyColor = skyColor & 0xFFFFFF;
    }

    public float getNightStart() {
        return this.nightStart;
    }

    public void setNightStart(float nightStart) {
        this.nightStart = nightStart;
    }

    public float getNightEnd() {
        return this.nightEnd;
    }

    public void setNightEnd(float nightEnd) {
        this.nightEnd = nightEnd;
    }

    public float getNightDensity() {
        return this.nightDensity;
    }

    public void setNightDensity(float nightDensity) {
        this.nightDensity = nightDensity;
    }

    public int getNightColor() {
        return this.nightColor;
    }

    public void setNightColor(int nightColor) {
        this.nightColor = nightColor & 0xFFFFFF;
    }

    public float getNightSkyDarken() {
        return this.nightSkyDarken;
    }

    public void setNightSkyDarken(float nightSkyDarken) {
        this.nightSkyDarken = nightSkyDarken;
    }

    public void sanitize(int defaultColor, int defaultSkyColor) {
        boolean looksLikeLegacyNightDefault;
        this.color &= 0xFFFFFF;
        this.skyColor &= 0xFFFFFF;
        this.nightColor &= 0xFFFFFF;
        if (this.transitionSpeed < 0.0f) {
            this.transitionSpeed = 1.0f;
        }
        if (this.start < 0.0f) {
            this.start = 0.0f;
        }
        this.end = Math.max(this.start + 1.0f, this.end);
        this.density = Math.max(0.05f, this.density);
        this.nightStart = Math.max(0.0f, this.nightStart);
        this.nightEnd = Math.max(this.nightStart + 1.0f, this.nightEnd);
        this.nightDensity = Math.max(0.05f, this.nightDensity);
        this.nightSkyDarken = Math.max(0.0f, Math.min(1.0f, this.nightSkyDarken));
        boolean bl = looksLikeLegacyNightDefault = this.nightColor == (defaultColor & 0xFFFFFF) && this.nightStart == 0.0f && this.nightEnd == 96.0f && this.nightDensity == 1.25f && this.nightSkyDarken == 1.0f;
        if (looksLikeLegacyNightDefault) {
            this.nightColor = 1973807;
        }
    }
}

