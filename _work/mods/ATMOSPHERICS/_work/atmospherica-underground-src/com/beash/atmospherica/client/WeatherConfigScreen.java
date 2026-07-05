/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.AbstractSliderButton
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.biome.Biome
 */
package com.beash.atmospherica.client;

import com.beash.atmospherica.client.ClientOnly;
import com.beash.atmospherica.config.FogConfig;
import com.beash.atmospherica.config.WeatherProfile;
import com.beash.atmospherica.config.WeatherSettings;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

public final class WeatherConfigScreen
extends Screen {
    private final Screen parent;
    private final FogConfig config;
    private Mode mode = Mode.RAIN;
    private ResourceLocation biomeId;
    private int biomeDefaultFogColor;
    private EditBox redBox;
    private EditBox greenBox;
    private EditBox blueBox;
    private EditBox fogField;
    private EditBox skyField;
    private EditBox fogStartField;
    private EditBox fogEndField;
    private EditBox densityField;
    private WeatherSlider fogSlider;
    private WeatherSlider skySlider;
    private WeatherSlider fogStartSlider;
    private WeatherSlider fogEndSlider;
    private WeatherSlider densitySlider;
    private Button rainButton;
    private Button thunderButton;
    private boolean updatingFields;
    private boolean updatingColorFields;
    private boolean customColor;
    private AbstractSliderButton activeDragSlider;
    private int left;
    private int contentWidth;
    private int pickerX;
    private int pickerY;
    private int pickerSize;
    private int hueX;
    private int hueY;
    private int hueW;
    private int hueH;
    private int infoX;
    private int infoY;
    private int infoW;
    private int infoH;
    private int color;
    private float hue;
    private float saturation;
    private float value;
    private float cachedHue = -1.0f;
    private DynamicTexture pickerTexture;
    private ResourceLocation pickerTextureId;
    private DynamicTexture hueTexture;
    private ResourceLocation hueTextureId;
    private boolean draggingPicker;
    private boolean draggingHue;

    public WeatherConfigScreen(Screen parent) {
        super((Component)Component.translatable((String)"screen.atmospherica.weather.title"));
        this.parent = parent;
        this.config = ClientOnly.config();
    }

    protected void init() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            minecraft.setScreen(this.parent);
            return;
        }
        ResourceKey biomeKey = level.getBiome(minecraft.player.blockPosition()).unwrapKey().orElse(null);
        if (biomeKey == null) {
            minecraft.setScreen(this.parent);
            return;
        }
        this.biomeId = biomeKey.location();
        this.biomeDefaultFogColor = ((Biome)level.getBiome(minecraft.player.blockPosition()).value()).getSpecialEffects().getFogColor();
        this.clearWidgets();
        this.contentWidth = 330;
        this.left = (this.width - this.contentWidth) / 2;
        this.pickerSize = Math.max(84, Math.min(126, this.height - 284));
        int top = 8;
        int half = (this.contentWidth - 6) / 2;
        Button biomeButton = Button.builder((Component)Component.literal((String)this.biomeId.toString()), b -> {}).bounds(this.left, top, this.contentWidth, 20).build();
        biomeButton.active = false;
        this.addRenderableWidget(biomeButton);
        this.rainButton = (Button)this.addRenderableWidget(Button.builder((Component)Component.empty(), b -> {
            this.save(false);
            this.mode = Mode.RAIN;
            this.fillFields();
        }).bounds(this.left, top += 28, half, 20).build());
        this.thunderButton = (Button)this.addRenderableWidget(Button.builder((Component)Component.empty(), b -> {
            this.save(false);
            this.mode = Mode.THUNDER;
            this.fillFields();
        }).bounds(this.left + half + 6, top, half, 20).build());
        this.pickerX = this.left;
        this.pickerY = top += 28;
        this.hueX = this.pickerX + this.pickerSize + 8;
        this.hueY = this.pickerY;
        this.hueW = 16;
        this.hueH = this.pickerSize;
        this.infoX = this.hueX + this.hueW + 12;
        this.infoY = this.pickerY;
        this.infoW = Math.max(110, this.left + this.contentWidth - this.infoX);
        this.infoH = this.pickerSize;
        int fieldW = Math.max(26, Math.min(42, (this.infoW - 56) / 3));
        int gap = 6;
        int fieldY = this.infoY + 22;
        this.redBox = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.infoX + 20, fieldY, fieldW, 12, (Component)Component.empty()));
        this.greenBox = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.infoX + 20 + fieldW + gap + 14, fieldY, fieldW, 12, (Component)Component.empty()));
        this.blueBox = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.infoX + 20 + (fieldW + gap + 14) * 2, fieldY, fieldW, 12, (Component)Component.empty()));
        this.redBox.setMaxLength(3);
        this.greenBox.setMaxLength(3);
        this.blueBox.setMaxLength(3);
        int sliderFieldW = Math.max(24, Math.min(36, this.contentWidth / 10));
        int sliderGap = 6;
        int sliderX = this.left + sliderFieldW + sliderGap;
        int sliderW = this.contentWidth - sliderFieldW - sliderGap;
        int y = this.pickerY + this.pickerSize + 8;
        this.fogField = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, y, sliderFieldW, 20, (Component)Component.empty()));
        this.fogField.setMaxLength(7);
        this.fogSlider = (WeatherSlider)this.addRenderableWidget(new WeatherSlider(sliderX, y, sliderW, 20, 0.0, 1.0, this.currentProfile().fog, "screen.atmospherica.weather.night_fog.slider", true));
        this.fogSlider.setValueField(this.fogField);
        this.fogField.setResponder(v -> {
            if (!this.updatingFields) {
                this.fogSlider.applyFromField((String)v);
            }
        });
        this.skyField = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.skyField.setMaxLength(7);
        this.skySlider = (WeatherSlider)this.addRenderableWidget(new WeatherSlider(sliderX, y, sliderW, 20, 0.0, 1.0, this.currentProfile().sky, "screen.atmospherica.weather.sky.slider", true));
        this.skySlider.setValueField(this.skyField);
        this.skyField.setResponder(v -> {
            if (!this.updatingFields) {
                this.skySlider.applyFromField((String)v);
            }
        });
        this.fogStartField = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.fogStartField.setMaxLength(7);
        this.fogStartSlider = (WeatherSlider)this.addRenderableWidget(new WeatherSlider(sliderX, y, sliderW, 20, 0.0, 5.0, this.currentProfile().fogStart, "screen.atmospherica.weather.fog_start.slider", true));
        this.fogStartSlider.setValueField(this.fogStartField);
        this.fogStartField.setResponder(v -> {
            if (!this.updatingFields) {
                this.fogStartSlider.applyFromField((String)v);
            }
        });
        this.fogEndField = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.fogEndField.setMaxLength(7);
        this.fogEndSlider = (WeatherSlider)this.addRenderableWidget(new WeatherSlider(sliderX, y, sliderW, 20, 0.0, 5.0, this.currentProfile().fogEnd, "screen.atmospherica.weather.fog_end.slider", true));
        this.fogEndSlider.setValueField(this.fogEndField);
        this.fogEndField.setResponder(v -> {
            if (!this.updatingFields) {
                this.fogEndSlider.applyFromField((String)v);
            }
        });
        this.densityField = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.densityField.setMaxLength(7);
        this.densitySlider = (WeatherSlider)this.addRenderableWidget(new WeatherSlider(sliderX, y, sliderW, 20, 0.05, 5.0, this.currentProfile().density, "screen.atmospherica.weather.density.slider", true));
        this.densitySlider.setValueField(this.densityField);
        this.densityField.setResponder(v -> {
            if (!this.updatingFields) {
                this.densitySlider.applyFromField((String)v);
            }
        });
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.weather.reset"), b -> {
            this.resetCurrentMode();
            this.fillFields();
            this.save(true);
        }).bounds(this.left, y += 28, half, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.done"), b -> {
            this.save(true);
            minecraft.setScreen(this.parent);
        }).bounds(this.left + half + 6, y, half, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.exit"), b -> minecraft.setScreen(this.parent)).bounds(this.left, y += 24, this.contentWidth, 20).build());
        this.redBox.setResponder(v -> this.tryUpdateFromRgbBoxes());
        this.greenBox.setResponder(v -> this.tryUpdateFromRgbBoxes());
        this.blueBox.setResponder(v -> this.tryUpdateFromRgbBoxes());
        this.rebuildHueTexture();
        this.fillFields();
    }

    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.activeDragSlider != null) {
            this.activeDragSlider.render(graphics, mouseX, mouseY, partialTick);
            return;
        }
        this.renderColorPicker(graphics);
        this.renderColorInfo(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        AbstractSliderButton hovered;
        if (button == 0) {
            if (this.isInside(mouseX, mouseY, this.pickerX, this.pickerY, this.pickerSize, this.pickerSize)) {
                this.draggingPicker = true;
                this.updatePicker(mouseX, mouseY);
                return true;
            }
            if (this.isInside(mouseX, mouseY, this.hueX, this.hueY, this.hueW, this.hueH)) {
                this.draggingHue = true;
                this.updateHue(mouseY);
                return true;
            }
        }
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (button == 0 && (hovered = this.findHoveredSlider(mouseX, mouseY)) != null) {
            this.activeDragSlider = hovered;
        }
        return handled;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            if (this.draggingPicker) {
                this.updatePicker(mouseX, mouseY);
                return true;
            }
            if (this.draggingHue) {
                this.updateHue(mouseY);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseReleased(mouseX, mouseY, button);
        if (button == 0) {
            this.draggingPicker = false;
            this.draggingHue = false;
            this.activeDragSlider = null;
        }
        return handled;
    }

    private void refreshModeButtons() {
        this.rainButton.setMessage((Component)Component.translatable((String)"screen.atmospherica.weather.rain"));
        this.rainButton.active = this.mode != Mode.RAIN;
        this.thunderButton.setMessage((Component)Component.translatable((String)"screen.atmospherica.weather.thunder"));
        this.thunderButton.active = this.mode != Mode.THUNDER;
    }

    private void fillFields() {
        this.refreshModeButtons();
        WeatherProfile profile = this.currentProfile();
        this.customColor = profile.hasFogColor();
        this.color = profile.getFogColorOrDefault(this.biomeDefaultFogColor);
        this.applyHsvFromColor(this.color);
        this.syncRgbBoxesFromColor();
        this.fogSlider.setCurrentValue(profile.fog);
        this.skySlider.setCurrentValue(profile.sky);
        this.fogStartSlider.setCurrentValue(profile.fogStart);
        this.fogEndSlider.setCurrentValue(profile.fogEnd);
        this.densitySlider.setCurrentValue(profile.density);
    }

    private void resetCurrentMode() {
        WeatherSettings defaults = new WeatherSettings();
        WeatherProfile target = this.currentProfile();
        WeatherProfile source = this.mode == Mode.RAIN ? defaults.rain : defaults.thunder;
        target.fog = source.fog;
        target.sky = source.sky;
        target.fogStart = source.fogStart;
        target.fogEnd = source.fogEnd;
        target.density = source.density;
        target.clearFogColor();
        this.config.weather(this.biomeId).sanitize();
    }

    private void save(boolean persist) {
        WeatherProfile profile = this.currentProfile();
        profile.fog = (float)this.fogSlider.getCurrentValue();
        profile.sky = (float)this.skySlider.getCurrentValue();
        profile.fogStart = (float)this.fogStartSlider.getCurrentValue();
        profile.fogEnd = (float)this.fogEndSlider.getCurrentValue();
        profile.density = (float)this.densitySlider.getCurrentValue();
        profile.fogColor = this.customColor ? Integer.valueOf(this.color & 0xFFFFFF) : null;
        this.config.weather(this.biomeId).sanitize();
        if (persist) {
            this.config.save();
        }
    }

    private WeatherProfile currentProfile() {
        WeatherSettings weather = this.config.weather(this.biomeId);
        return this.mode == Mode.RAIN ? weather.rain : weather.thunder;
    }

    private void renderColorPicker(GuiGraphics graphics) {
        int border = -13948117;
        graphics.fill(this.pickerX - 1, this.pickerY - 1, this.pickerX + this.pickerSize + 1, this.pickerY + this.pickerSize + 1, border);
        if (Math.abs(this.hue - this.cachedHue) > 1.0E-4f) {
            this.rebuildPickerTexture();
        }
        if (this.pickerTextureId != null) {
            graphics.blit(this.pickerTextureId, this.pickerX, this.pickerY, 0.0f, 0.0f, this.pickerSize, this.pickerSize, this.pickerSize, this.pickerSize);
        }
        int crossX = this.pickerX + Math.round(this.saturation * (float)(this.pickerSize - 1));
        int crossY = this.pickerY + Math.round((1.0f - this.value) * (float)(this.pickerSize - 1));
        graphics.drawString(this.font, "+", crossX - 2, crossY - 4, -1);
        graphics.fill(this.hueX - 1, this.hueY - 1, this.hueX + this.hueW + 1, this.hueY + this.hueH + 1, border);
        if (this.hueTextureId != null) {
            graphics.blit(this.hueTextureId, this.hueX, this.hueY, 0.0f, 0.0f, this.hueW, this.hueH, this.hueW, this.hueH);
        }
        int hueYPos = this.hueY + Math.round(this.hue * (float)(this.hueH - 1));
        graphics.fill(this.hueX - 2, hueYPos - 1, this.hueX + this.hueW + 2, hueYPos + 1, -1);
    }

    private void renderColorInfo(GuiGraphics graphics) {
        int bg = -2143272896;
        graphics.fill(this.infoX, this.infoY, this.infoX + this.infoW, this.infoY + this.infoH, bg);
        MutableComponent modeText = Component.translatable((String)(this.mode == Mode.RAIN ? "screen.atmospherica.weather.rain" : "screen.atmospherica.weather.thunder"));
        graphics.drawString(this.font, (Component)modeText, this.infoX + 8, this.infoY + 8, 0xFFFFFF);
        String hex = String.format(Locale.ROOT, "#%06X", this.color & 0xFFFFFF);
        graphics.drawString(this.font, (Component)Component.translatable((String)"screen.atmospherica.weather.color", (Object[])new Object[]{hex}), this.infoX + 8, this.infoY + 40, 0xCFCFCF);
        int r = this.color >> 16 & 0xFF;
        int g = this.color >> 8 & 0xFF;
        int b = this.color & 0xFF;
        graphics.drawString(this.font, String.format(Locale.ROOT, "RGB: %d, %d, %d", r, g, b), this.infoX + 8, this.infoY + 54, 0xCFCFCF);
        int previewY = this.infoY + this.infoH - 26;
        graphics.fill(this.infoX + 8, previewY, this.infoX + this.infoW - 8, previewY + 18, 0xFF000000 | this.color);
    }

    private void updatePicker(double mouseX, double mouseY) {
        float s = (float)((mouseX - (double)this.pickerX) / (double)(this.pickerSize - 1));
        float v = 1.0f - (float)((mouseY - (double)this.pickerY) / (double)(this.pickerSize - 1));
        this.saturation = Mth.clamp((float)s, (float)0.0f, (float)1.0f);
        this.value = Mth.clamp((float)v, (float)0.0f, (float)1.0f);
        this.updateColorFromHsv();
    }

    private void updateHue(double mouseY) {
        float h = (float)((mouseY - (double)this.hueY) / (double)(this.hueH - 1));
        this.hue = Mth.clamp((float)h, (float)0.0f, (float)1.0f);
        this.updateColorFromHsv();
    }

    private void updateColorFromHsv() {
        this.color = WeatherConfigScreen.hsvToRgb(this.hue, this.saturation, this.value);
        this.customColor = true;
        this.currentProfile().fogColor = this.color & 0xFFFFFF;
        this.syncRgbBoxesFromColor();
    }

    private void syncRgbBoxesFromColor() {
        this.updatingColorFields = true;
        this.redBox.setValue(Integer.toString(this.color >> 16 & 0xFF));
        this.greenBox.setValue(Integer.toString(this.color >> 8 & 0xFF));
        this.blueBox.setValue(Integer.toString(this.color & 0xFF));
        this.updatingColorFields = false;
    }

    private void tryUpdateFromRgbBoxes() {
        if (this.updatingColorFields) {
            return;
        }
        Integer r = this.parseRgbBox(this.redBox);
        Integer g = this.parseRgbBox(this.greenBox);
        Integer b = this.parseRgbBox(this.blueBox);
        if (r == null || g == null || b == null) {
            return;
        }
        int newColor = r << 16 | g << 8 | b;
        if (newColor == this.color) {
            return;
        }
        this.color = newColor;
        this.customColor = true;
        this.currentProfile().fogColor = this.color & 0xFFFFFF;
        this.applyHsvFromColor(this.color);
    }

    private Integer parseRgbBox(EditBox box) {
        String text = box.getValue().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            int value = Integer.parseInt(text);
            if (value < 0 || value > 255) {
                return null;
            }
            return value;
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean isInside(double x, double y, int left, int top, int width, int height) {
        return x >= (double)left && x <= (double)(left + width) && y >= (double)top && y <= (double)(top + height);
    }

    private AbstractSliderButton findHoveredSlider(double mouseX, double mouseY) {
        for (GuiEventListener child : this.children()) {
            if (!(child instanceof AbstractSliderButton)) continue;
            AbstractSliderButton slider = (AbstractSliderButton)child;
            if (!slider.visible || !slider.active || !slider.isMouseOver(mouseX, mouseY)) continue;
            return slider;
        }
        return null;
    }

    private void applyHsvFromColor(int rgb) {
        float[] hsv = WeatherConfigScreen.rgbToHsv(rgb);
        if (hsv[1] > 1.0E-4f) {
            this.hue = hsv[0];
        }
        this.saturation = hsv[1];
        this.value = hsv[2];
    }

    private void rebuildPickerTexture() {
        this.cachedHue = this.hue;
        if (this.pickerTexture != null) {
            this.pickerTexture.close();
        }
        NativeImage image = new NativeImage(this.pickerSize, this.pickerSize, false);
        for (int y = 0; y < this.pickerSize; ++y) {
            float v = 1.0f - (float)y / (float)(this.pickerSize - 1);
            for (int x = 0; x < this.pickerSize; ++x) {
                float s = (float)x / (float)(this.pickerSize - 1);
                int rgb = WeatherConfigScreen.hsvToRgb(this.cachedHue, s, v);
                int r = rgb >> 16 & 0xFF;
                int g = rgb >> 8 & 0xFF;
                int b = rgb & 0xFF;
                int abgr = 0xFF000000 | b << 16 | g << 8 | r;
                image.setPixelRGBA(x, y, abgr);
            }
        }
        this.pickerTexture = new DynamicTexture(image);
        this.pickerTextureId = Minecraft.getInstance().getTextureManager().register("atmospherica_weather_picker", this.pickerTexture);
    }

    private void rebuildHueTexture() {
        if (this.hueTexture != null) {
            this.hueTexture.close();
        }
        NativeImage image = new NativeImage(this.hueW, this.hueH, false);
        for (int y = 0; y < this.hueH; ++y) {
            float h = (float)y / (float)(this.hueH - 1);
            int rgb = WeatherConfigScreen.hsvToRgb(h, 1.0f, 1.0f);
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            int abgr = 0xFF000000 | b << 16 | g << 8 | r;
            for (int x = 0; x < this.hueW; ++x) {
                image.setPixelRGBA(x, y, abgr);
            }
        }
        this.hueTexture = new DynamicTexture(image);
        this.hueTextureId = Minecraft.getInstance().getTextureManager().register("atmospherica_weather_hue", this.hueTexture);
    }

    private static int hsvToRgb(float h, float s, float v) {
        return Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }

    private static float[] rgbToHsv(int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        return Color.RGBtoHSB(r, g, b, null);
    }

    private static double sliderValue(double min, double max, double current) {
        if (max <= min) {
            return 0.0;
        }
        return Mth.clamp((double)((current - min) / (max - min)), (double)0.0, (double)1.0);
    }

    private static double parseSliderField(String text, double fallback, double min, double max, boolean fractional) {
        if (text == null || text.isBlank()) {
            return fallback;
        }
        try {
            String cleaned = text.trim().replace(',', '.');
            double parsed = Double.parseDouble(cleaned);
            if (!fractional) {
                parsed = Math.round(parsed);
            }
            return Mth.clamp((double)parsed, (double)min, (double)max);
        }
        catch (Exception ignored) {
            return fallback;
        }
    }

    private static enum Mode {
        RAIN,
        THUNDER;

    }

    private final class WeatherSlider
    extends AbstractSliderButton {
        private final double min;
        private final double max;
        private final String key;
        private final boolean fractional;
        private EditBox valueField;

        private WeatherSlider(int x, int y, int width, int height, double min, double max, double current, String key, boolean fractional) {
            super(x, y, width, height, (Component)Component.empty(), WeatherConfigScreen.sliderValue(min, max, current));
            this.min = min;
            this.max = max;
            this.key = key;
            this.fractional = fractional;
            this.updateMessage();
        }

        protected void updateMessage() {
            String valueText = this.fractional ? String.format(Locale.ROOT, "%.2f", this.getCurrentValue()) : Integer.toString((int)Math.round(this.getCurrentValue()));
            this.setMessage((Component)Component.translatable((String)this.key, (Object[])new Object[]{valueText}));
            this.setFieldText(valueText);
        }

        protected void applyValue() {
            WeatherConfigScreen.this.save(false);
            this.updateMessage();
        }

        private void setValueField(EditBox field) {
            this.valueField = field;
            this.updateMessage();
        }

        private void applyFromField(String text) {
            double next = WeatherConfigScreen.parseSliderField(text, this.getCurrentValue(), this.min, this.max, this.fractional);
            this.setCurrentValue(next);
            WeatherConfigScreen.this.save(false);
            this.updateMessage();
        }

        private double getCurrentValue() {
            return Mth.clamp((double)(this.min + this.value * (this.max - this.min)), (double)this.min, (double)this.max);
        }

        private void setCurrentValue(double current) {
            this.value = WeatherConfigScreen.sliderValue(this.min, this.max, current);
            this.updateMessage();
        }

        private void setFieldText(String text) {
            if (this.valueField == null || WeatherConfigScreen.this.updatingFields) {
                return;
            }
            WeatherConfigScreen.this.updatingFields = true;
            this.valueField.setValue(text);
            WeatherConfigScreen.this.updatingFields = false;
        }
    }
}
