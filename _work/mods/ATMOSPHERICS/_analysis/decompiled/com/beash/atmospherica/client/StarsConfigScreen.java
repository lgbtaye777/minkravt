/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.AbstractSliderButton
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package com.beash.atmospherica.client;

import com.beash.atmospherica.client.ClientOnly;
import com.beash.atmospherica.config.FogConfig;
import com.beash.atmospherica.config.StarsSettings;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class StarsConfigScreen
extends Screen {
    private final Screen parent;
    private final FogConfig config;
    private Mode mode = Mode.NIGHT;
    private float amount;
    private float brightness;
    private float twinkle;
    private float dayAmount;
    private float dayBrightness;
    private float dayTwinkle;
    private boolean dayStars;
    private boolean stateLoaded;
    private boolean updatingFields;
    private EditBox amountField;
    private EditBox brightnessField;
    private EditBox twinkleField;
    private StarsSlider amountSlider;
    private StarsSlider brightnessSlider;
    private StarsSlider twinkleSlider;
    private Button dayButton;
    private Button nightButton;
    private AbstractSliderButton activeDragSlider;

    public StarsConfigScreen(Screen parent) {
        super((Component)Component.translatable((String)"screen.atmospherica.stars.title"));
        this.parent = parent;
        this.config = ClientOnly.config();
    }

    protected void init() {
        this.clearWidgets();
        this.loadStateIfNeeded();
        int contentWidth = 330;
        int left = (this.width - contentWidth) / 2;
        int y = Math.max(12, (this.height - 184) / 2);
        int half = (contentWidth - 6) / 2;
        this.dayButton = (Button)this.addRenderableWidget((GuiEventListener)Button.builder((Component)this.tabLabel(Mode.DAY), b -> {
            this.mode = Mode.DAY;
            this.init();
        }).bounds(left, y, half, 20).build());
        this.dayButton.active = this.mode != Mode.DAY;
        this.nightButton = (Button)this.addRenderableWidget((GuiEventListener)Button.builder((Component)this.tabLabel(Mode.NIGHT), b -> {
            this.mode = Mode.NIGHT;
            this.init();
        }).bounds(left + half + 6, y, half, 20).build());
        this.nightButton.active = this.mode != Mode.NIGHT;
        int sliderFieldW = Math.max(24, Math.min(36, contentWidth / 10));
        int sliderGap = 6;
        int sliderX = left + sliderFieldW + sliderGap;
        int sliderW = contentWidth - sliderFieldW - sliderGap;
        this.amountField = (EditBox)this.addRenderableWidget((GuiEventListener)new EditBox(this.font, left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.amountField.setMaxLength(7);
        this.amountSlider = (StarsSlider)this.addRenderableWidget((GuiEventListener)new StarsSlider(sliderX, y, sliderW, 20, 0.0, 1000.0, this.currentAmount(), "screen.atmospherica.stars.amount", true){

            @Override
            protected void onValueChanged(double value) {
                StarsConfigScreen.this.setCurrentAmount((float)value);
            }
        });
        this.amountSlider.setValueField(this.amountField);
        this.amountField.setResponder(v -> {
            if (this.updatingFields) {
                return;
            }
            this.amountSlider.applyFromField((String)v);
        });
        this.brightnessField = (EditBox)this.addRenderableWidget((GuiEventListener)new EditBox(this.font, left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.brightnessField.setMaxLength(7);
        this.brightnessSlider = (StarsSlider)this.addRenderableWidget((GuiEventListener)new StarsSlider(sliderX, y, sliderW, 20, 0.0, 2.0, this.currentBrightness(), "screen.atmospherica.stars.brightness", false){

            @Override
            protected void onValueChanged(double value) {
                StarsConfigScreen.this.setCurrentBrightness((float)value);
            }
        });
        this.brightnessSlider.setValueField(this.brightnessField);
        this.brightnessField.setResponder(v -> {
            if (this.updatingFields) {
                return;
            }
            this.brightnessSlider.applyFromField((String)v);
        });
        this.twinkleField = (EditBox)this.addRenderableWidget((GuiEventListener)new EditBox(this.font, left, y += 24, sliderFieldW, 20, (Component)Component.empty()));
        this.twinkleField.setMaxLength(7);
        this.twinkleSlider = (StarsSlider)this.addRenderableWidget((GuiEventListener)new StarsSlider(sliderX, y, sliderW, 20, 0.0, 1.0, this.currentTwinkle(), "screen.atmospherica.stars.twinkle", false){

            @Override
            protected void onValueChanged(double value) {
                StarsConfigScreen.this.setCurrentTwinkle((float)value);
            }
        });
        this.twinkleSlider.setValueField(this.twinkleField);
        this.twinkleField.setResponder(v -> {
            if (this.updatingFields) {
                return;
            }
            this.twinkleSlider.applyFromField((String)v);
        });
        y += 24;
        if (this.mode == Mode.DAY) {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)this.dayStarsLabel(this.dayStars), b -> {
                this.dayStars = !this.dayStars;
                b.setMessage(this.dayStarsLabel(this.dayStars));
                this.save(true);
            }).bounds(left, y, contentWidth, 20).build());
            y += 24;
        }
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"screen.atmospherica.done"), b -> Minecraft.getInstance().setScreen(this.parent)).bounds(left, y, half, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.translatable((String)"screen.atmospherica.exit"), b -> Minecraft.getInstance().setScreen(this.parent)).bounds(left + half + 6, y, half, 20).build());
    }

    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.activeDragSlider != null) {
            this.activeDragSlider.render(graphics, mouseX, mouseY, partialTick);
            return;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        AbstractSliderButton hovered;
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (button == 0 && (hovered = this.findHoveredSlider(mouseX, mouseY)) != null) {
            this.activeDragSlider = hovered;
        }
        return handled;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseReleased(mouseX, mouseY, button);
        if (button == 0) {
            this.activeDragSlider = null;
        }
        return handled;
    }

    private void loadStateIfNeeded() {
        if (this.stateLoaded) {
            return;
        }
        StarsSettings s = this.config.stars();
        this.amount = s.amount;
        this.brightness = s.brightness;
        this.twinkle = s.twinkle;
        this.dayAmount = s.dayAmount;
        this.dayBrightness = s.dayBrightness;
        this.dayTwinkle = s.dayTwinkle;
        this.dayStars = s.dayStars;
        this.stateLoaded = true;
    }

    private Component dayStarsLabel(boolean enabled) {
        return Component.translatable((String)(enabled ? "screen.atmospherica.stars.day.on" : "screen.atmospherica.stars.day.off")).withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private Component tabLabel(Mode tabMode) {
        return Component.translatable((String)(tabMode == Mode.DAY ? "screen.atmospherica.mode.day" : "screen.atmospherica.mode.night"));
    }

    private float currentAmount() {
        return this.mode == Mode.DAY ? this.dayAmount : this.amount;
    }

    private void setCurrentAmount(float value) {
        if (this.mode == Mode.DAY) {
            this.dayAmount = value;
        } else {
            this.amount = value;
        }
        this.save(false);
    }

    private float currentBrightness() {
        return this.mode == Mode.DAY ? this.dayBrightness : this.brightness;
    }

    private void setCurrentBrightness(float value) {
        if (this.mode == Mode.DAY) {
            this.dayBrightness = value;
        } else {
            this.brightness = value;
        }
        this.save(false);
    }

    private float currentTwinkle() {
        return this.mode == Mode.DAY ? this.dayTwinkle : this.twinkle;
    }

    private void setCurrentTwinkle(float value) {
        if (this.mode == Mode.DAY) {
            this.dayTwinkle = value;
        } else {
            this.twinkle = value;
        }
        this.save(false);
    }

    private void save(boolean persist) {
        StarsSettings s = this.config.stars();
        s.amount = this.amount;
        s.brightness = this.brightness;
        s.twinkle = this.twinkle;
        s.dayAmount = this.dayAmount;
        s.dayBrightness = this.dayBrightness;
        s.dayTwinkle = this.dayTwinkle;
        s.dayStars = this.dayStars;
        s.sanitize();
        if (persist) {
            this.config.save();
        }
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
            double value = Double.parseDouble(cleaned);
            if (!fractional) {
                value = Math.round(value);
            }
            return Mth.clamp((double)value, (double)min, (double)max);
        }
        catch (Exception ignored) {
            return fallback;
        }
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

    private static enum Mode {
        DAY,
        NIGHT;

    }

    private abstract class StarsSlider
    extends AbstractSliderButton {
        private final double min;
        private final double max;
        private final String key;
        private final boolean integerValue;
        private EditBox valueField;

        protected StarsSlider(int x, int y, int width, int height, double min, double max, double current, String key, boolean integerValue) {
            super(x, y, width, height, (Component)Component.empty(), StarsConfigScreen.sliderValue(min, max, current));
            this.min = min;
            this.max = max;
            this.key = key;
            this.integerValue = integerValue;
            this.updateMessage();
        }

        protected void updateMessage() {
            double current = this.getCurrentValue();
            String valueText = this.integerValue ? Integer.toString((int)Math.round(current)) : String.format(Locale.ROOT, "%.2f", current);
            this.setMessage((Component)Component.translatable((String)this.key, (Object[])new Object[]{valueText}));
            this.setFieldText(valueText);
        }

        protected void applyValue() {
            this.onValueChanged(this.getCurrentValue());
            this.updateMessage();
        }

        private void setValueField(EditBox field) {
            this.valueField = field;
            this.updateMessage();
        }

        private void applyFromField(String text) {
            boolean fractional = !this.integerValue;
            double next = StarsConfigScreen.parseSliderField(text, this.getCurrentValue(), this.min, this.max, fractional);
            this.setCurrentValue(next);
            this.onValueChanged(this.getCurrentValue());
            this.updateMessage();
        }

        private double getCurrentValue() {
            return Mth.clamp((double)(this.min + this.value * (this.max - this.min)), (double)this.min, (double)this.max);
        }

        private void setCurrentValue(double current) {
            this.value = StarsConfigScreen.sliderValue(this.min, this.max, current);
            this.updateMessage();
        }

        private void setFieldText(String text) {
            if (this.valueField == null || StarsConfigScreen.this.updatingFields) {
                return;
            }
            StarsConfigScreen.this.updatingFields = true;
            this.valueField.setValue(text);
            StarsConfigScreen.this.updatingFields = false;
        }

        protected abstract void onValueChanged(double var1);
    }
}

