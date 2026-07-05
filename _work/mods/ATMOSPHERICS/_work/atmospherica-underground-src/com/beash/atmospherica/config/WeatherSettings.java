/*
 * Decompiled with CFR 0.152.
 */
package com.beash.atmospherica.config;

import com.beash.atmospherica.config.WeatherProfile;

public final class WeatherSettings {
    public WeatherProfile rain = new WeatherProfile();
    public WeatherProfile thunder = new WeatherProfile();

    public WeatherSettings() {
        this.thunder.fog = 0.18f;
        this.thunder.sky = 0.18f;
    }

    public void sanitize() {
        if (this.rain == null) {
            this.rain = new WeatherProfile();
        }
        this.rain.sanitize();
        if (this.thunder == null) {
            this.thunder = new WeatherProfile();
            this.thunder.fog = 0.18f;
            this.thunder.sky = 0.18f;
        }
        this.thunder.sanitize();
    }
}

