package com.beash.atmospherica.client;

import com.beash.atmospherica.config.AtmosphereRules;
import com.beash.atmospherica.config.FogSettings;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AtmosphereRulesScreen
extends Screen {
    private final Screen parent;
    private Tab tab = Tab.UNDERGROUND;
    private boolean updating;
    private EditBox thresholdBox;
    private EditBox idsBox;
    private EditBox startBox;
    private EditBox endBox;
    private EditBox densityBox;
    private EditBox transitionBox;
    private EditBox fogColorBox;
    private EditBox skyColorBox;
    private EditBox nightStartBox;
    private EditBox nightEndBox;
    private EditBox nightDensityBox;
    private EditBox nightColorBox;
    private EditBox nightSkyDarkenBox;

    public AtmosphereRulesScreen(Screen parent) {
        super(Component.translatable("screen.atmospherica.rules.title"));
        this.parent = parent;
    }

    protected void init() {
        this.clearWidgets();
        ClientOnly.config().atmosphereRules().sanitize();
        int contentWidth = Math.min(420, this.width - 24);
        int left = (this.width - contentWidth) / 2;
        int y = Math.max(18, (this.height - 246) / 2);
        this.addTabs(left, y, contentWidth);
        y += 28;
        if (this.tab == Tab.UNDERGROUND) {
            this.addUnderground(left, y, contentWidth);
        } else if (this.tab == Tab.CAVES) {
            this.addCaves(left, y, contentWidth);
        } else {
            this.addDimensions(left, y, contentWidth);
        }
        int half = (contentWidth - 6) / 2;
        int bottomY = Math.min(this.height - 26, y + 184);
        this.addRenderableWidget(Button.builder(Component.translatable("screen.atmospherica.done"), button -> {
            this.applyTextFields();
            ClientOnly.config().save();
            Minecraft.getInstance().setScreen(this.parent);
        }).bounds(left, bottomY, half, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.atmospherica.exit"), button -> Minecraft.getInstance().setScreen(this.parent)).bounds(left + half + 6, bottomY, half, 20).build());
    }

    public boolean isPauseScreen() {
        return false;
    }

    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    private void addTabs(int left, int y, int width) {
        int tabW = (width - 8) / 3;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.atmospherica.rules.underground"), b -> this.switchTab(Tab.UNDERGROUND)).bounds(left, y, tabW, 20).build()).active = this.tab != Tab.UNDERGROUND;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.atmospherica.rules.caves"), b -> this.switchTab(Tab.CAVES)).bounds(left + tabW + 4, y, tabW, 20).build()).active = this.tab != Tab.CAVES;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.atmospherica.rules.dimensions"), b -> this.switchTab(Tab.DIMENSIONS)).bounds(left + (tabW + 4) * 2, y, width - (tabW + 4) * 2, 20).build()).active = this.tab != Tab.DIMENSIONS;
    }

    private void switchTab(Tab next) {
        this.applyTextFields();
        this.tab = next;
        this.rebuildWidgets();
    }

    private void addUnderground(int left, int y, int width) {
        AtmosphereRules.UndergroundRules underground = ClientOnly.config().atmosphereRules().underground;
        int half = (width - 6) / 2;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.enabled", underground.enabled), b -> {
            underground.enabled = !underground.enabled;
            b.setMessage(this.onOff("screen.atmospherica.rules.enabled", underground.enabled));
        }).bounds(left, y, half, 20).build());
        this.thresholdBox = this.field(left + half + 6, y, half, Integer.toString(underground.thresholdY), text -> {
            underground.thresholdY = this.parseInt(text, underground.thresholdY, -64, 320);
        });
        y += 24;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.require_no_sky", underground.requireNoSky), b -> {
            underground.requireNoSky = !underground.requireNoSky;
            b.setMessage(this.onOff("screen.atmospherica.rules.require_no_sky", underground.requireNoSky));
        }).bounds(left, y, half, 20).build());
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.suppress_sky", underground.suppressSkyOverride), b -> {
            underground.suppressSkyOverride = !underground.suppressSkyOverride;
            b.setMessage(this.onOff("screen.atmospherica.rules.suppress_sky", underground.suppressSkyOverride));
        }).bounds(left + half + 6, y, half, 20).build());
        y += 24;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.ignore_night", underground.ignoreNight), b -> {
            underground.ignoreNight = !underground.ignoreNight;
            b.setMessage(this.onOff("screen.atmospherica.rules.ignore_night", underground.ignoreNight));
        }).bounds(left, y, half, 20).build());
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.ignore_weather", underground.ignoreWeather), b -> {
            underground.ignoreWeather = !underground.ignoreWeather;
            b.setMessage(this.onOff("screen.atmospherica.rules.ignore_weather", underground.ignoreWeather));
        }).bounds(left + half + 6, y, half, 20).build());
        y += 28;
        this.addProfileFields(left, y, width, underground.profile);
    }

    private void addCaves(int left, int y, int width) {
        AtmosphereRules.CaveBiomeRules caves = ClientOnly.config().atmosphereRules().caveBiomes;
        int half = (width - 6) / 2;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.enabled", caves.enabled), b -> {
            caves.enabled = !caves.enabled;
            b.setMessage(this.onOff("screen.atmospherica.rules.enabled", caves.enabled));
        }).bounds(left, y, half, 20).build());
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.match_cave", caves.matchCaveName), b -> {
            caves.matchCaveName = !caves.matchCaveName;
            b.setMessage(this.onOff("screen.atmospherica.rules.match_cave", caves.matchCaveName));
        }).bounds(left + half + 6, y, half, 20).build());
        y += 24;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.ignore_night", caves.ignoreNight), b -> {
            caves.ignoreNight = !caves.ignoreNight;
            b.setMessage(this.onOff("screen.atmospherica.rules.ignore_night", caves.ignoreNight));
        }).bounds(left, y, half, 20).build());
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.ignore_weather", caves.ignoreWeather), b -> {
            caves.ignoreWeather = !caves.ignoreWeather;
            b.setMessage(this.onOff("screen.atmospherica.rules.ignore_weather", caves.ignoreWeather));
        }).bounds(left + half + 6, y, half, 20).build());
        y += 24;
        this.addRenderableWidget(Button.builder(this.onOff("screen.atmospherica.rules.suppress_sky", caves.suppressSkyOverride), b -> {
            caves.suppressSkyOverride = !caves.suppressSkyOverride;
            b.setMessage(this.onOff("screen.atmospherica.rules.suppress_sky", caves.suppressSkyOverride));
        }).bounds(left, y, width, 20).build());
        y += 30;
        this.idsBox = this.field(left, y, width, caves.idsText(), text -> caves.setIdsText(text));
        this.idsBox.setMaxLength(512);
    }

    private void addDimensions(int left, int y, int width) {
        AtmosphereRules rules = ClientOnly.config().atmosphereRules();
        rules.sanitize();
        y = this.addDimensionRule(left, y, width, "minecraft:the_nether", Component.translatable("screen.atmospherica.rules.nether"));
        this.addDimensionRule(left, y + 10, width, "minecraft:the_end", Component.translatable("screen.atmospherica.rules.end"));
    }

    private int addDimensionRule(int left, int y, int width, String id, Component title) {
        AtmosphereRules.StableContextRule rule = ClientOnly.config().atmosphereRules().dimensionRules.computeIfAbsent(id, key -> AtmosphereRules.StableContextRule.stable());
        int third = (width - 12) / 3;
        this.addRenderableWidget(Button.builder(this.onOffLiteral(title.getString() + " Night", rule.ignoreNight), b -> {
            rule.ignoreNight = !rule.ignoreNight;
            b.setMessage(this.onOffLiteral(title.getString() + " Night", rule.ignoreNight));
        }).bounds(left, y, third, 20).build());
        this.addRenderableWidget(Button.builder(this.onOffLiteral(title.getString() + " Weather", rule.ignoreWeather), b -> {
            rule.ignoreWeather = !rule.ignoreWeather;
            b.setMessage(this.onOffLiteral(title.getString() + " Weather", rule.ignoreWeather));
        }).bounds(left + third + 6, y, third, 20).build());
        this.addRenderableWidget(Button.builder(this.onOffLiteral(title.getString() + " Sky", rule.suppressSkyOverride), b -> {
            rule.suppressSkyOverride = !rule.suppressSkyOverride;
            b.setMessage(this.onOffLiteral(title.getString() + " Sky", rule.suppressSkyOverride));
        }).bounds(left + (third + 6) * 2, y, width - (third + 6) * 2, 20).build());
        return y + 24;
    }

    private void addProfileFields(int left, int y, int width, FogSettings profile) {
        int fieldW = (width - 12) / 3;
        this.startBox = this.field(left, y, fieldW, this.format(profile.getStart()), text -> profile.setStart(this.parseFloat(text, profile.getStart(), 0.0f, 512.0f)));
        this.endBox = this.field(left + fieldW + 6, y, fieldW, this.format(profile.getEnd()), text -> profile.setEnd(this.parseFloat(text, profile.getEnd(), 1.0f, 1024.0f)));
        this.densityBox = this.field(left + (fieldW + 6) * 2, y, width - (fieldW + 6) * 2, this.format(profile.getDensity()), text -> profile.setDensity(this.parseFloat(text, profile.getDensity(), 0.05f, 5.0f)));
        y += 24;
        this.transitionBox = this.field(left, y, fieldW, this.format(profile.getTransitionSpeed()), text -> profile.setTransitionSpeed(this.parseFloat(text, profile.getTransitionSpeed(), 0.0f, 5.0f)));
        this.fogColorBox = this.field(left + fieldW + 6, y, fieldW, this.hex(profile.getColor()), text -> profile.setColor(this.parseHex(text, profile.getColor())));
        this.skyColorBox = this.field(left + (fieldW + 6) * 2, y, width - (fieldW + 6) * 2, this.hex(profile.getSkyColor()), text -> profile.setSkyColor(this.parseHex(text, profile.getSkyColor())));
        y += 24;
        this.nightStartBox = this.field(left, y, fieldW, this.format(profile.getNightStart()), text -> profile.setNightStart(this.parseFloat(text, profile.getNightStart(), 0.0f, 512.0f)));
        this.nightEndBox = this.field(left + fieldW + 6, y, fieldW, this.format(profile.getNightEnd()), text -> profile.setNightEnd(this.parseFloat(text, profile.getNightEnd(), 1.0f, 1024.0f)));
        this.nightDensityBox = this.field(left + (fieldW + 6) * 2, y, width - (fieldW + 6) * 2, this.format(profile.getNightDensity()), text -> profile.setNightDensity(this.parseFloat(text, profile.getNightDensity(), 0.05f, 5.0f)));
        y += 24;
        this.nightColorBox = this.field(left, y, fieldW, this.hex(profile.getNightColor()), text -> profile.setNightColor(this.parseHex(text, profile.getNightColor())));
        this.nightSkyDarkenBox = this.field(left + fieldW + 6, y, fieldW, this.format(profile.getNightSkyDarken()), text -> profile.setNightSkyDarken(this.parseFloat(text, profile.getNightSkyDarken(), 0.0f, 1.0f)));
    }

    private EditBox field(int x, int y, int width, String value, java.util.function.Consumer<String> responder) {
        EditBox box = new EditBox(this.font, x, y, width, 20, Component.empty());
        box.setMaxLength(32);
        box.setValue(value);
        box.setResponder(text -> {
            if (!this.updating) {
                responder.accept(text);
            }
        });
        this.addRenderableWidget(box);
        return box;
    }

    private void applyTextFields() {
        AtmosphereRules rules = ClientOnly.config().atmosphereRules();
        rules.sanitize();
        if (this.thresholdBox != null) {
            rules.underground.thresholdY = this.parseInt(this.thresholdBox.getValue(), rules.underground.thresholdY, -64, 320);
        }
        if (this.idsBox != null) {
            rules.caveBiomes.setIdsText(this.idsBox.getValue());
        }
        rules.underground.profile.sanitize(0x25272D, 0x171A20);
        rules.sanitize();
    }

    private Component onOff(String key, boolean enabled) {
        return Component.translatable(key).append(Component.literal(enabled ? ": ON" : ": OFF"));
    }

    private Component onOffLiteral(String label, boolean enabled) {
        return Component.literal(label + (enabled ? ": ON" : ": OFF"));
    }

    private String format(float value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private String hex(int value) {
        return String.format(Locale.ROOT, "%06X", value & 0xFFFFFF);
    }

    private int parseInt(String text, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(text.trim());
            return Math.max(min, Math.min(max, value));
        }
        catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private float parseFloat(String text, float fallback, float min, float max) {
        try {
            float value = Float.parseFloat(text.trim().replace(',', '.'));
            return Math.max(min, Math.min(max, value));
        }
        catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private int parseHex(String text, int fallback) {
        String normalized = text.trim();
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        }
        try {
            return Integer.parseInt(normalized, 16) & 0xFFFFFF;
        }
        catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFF);
        if (this.tab == Tab.UNDERGROUND) {
            this.drawUndergroundLabels(graphics);
        } else if (this.tab == Tab.CAVES && this.idsBox != null) {
            graphics.drawString(this.font, Component.translatable("screen.atmospherica.rules.ids"), this.idsBox.getX(), this.idsBox.getY() - 10, 0xA0A0A0, false);
        }
    }

    private void drawUndergroundLabels(GuiGraphics graphics) {
        if (this.thresholdBox != null) {
            graphics.drawString(this.font, Component.translatable("screen.atmospherica.rules.threshold"), this.thresholdBox.getX(), this.thresholdBox.getY() - 10, 0xA0A0A0, false);
        }
        if (this.startBox != null) {
            int y = this.startBox.getY() - 10;
            graphics.drawString(this.font, "start", this.startBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "end", this.endBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "density", this.densityBox.getX(), y, 0xA0A0A0, false);
            y = this.transitionBox.getY() - 10;
            graphics.drawString(this.font, "transition", this.transitionBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "fog color", this.fogColorBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "sky color", this.skyColorBox.getX(), y, 0xA0A0A0, false);
            y = this.nightStartBox.getY() - 10;
            graphics.drawString(this.font, "night start", this.nightStartBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "night end", this.nightEndBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "night density", this.nightDensityBox.getX(), y, 0xA0A0A0, false);
            y = this.nightColorBox.getY() - 10;
            graphics.drawString(this.font, "night color", this.nightColorBox.getX(), y, 0xA0A0A0, false);
            graphics.drawString(this.font, "sky darken", this.nightSkyDarkenBox.getX(), y, 0xA0A0A0, false);
        }
    }

    private enum Tab {
        UNDERGROUND,
        CAVES,
        DIMENSIONS
    }
}
