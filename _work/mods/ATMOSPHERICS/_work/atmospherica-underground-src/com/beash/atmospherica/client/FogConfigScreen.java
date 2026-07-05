/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.AbstractSliderButton
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.ConfirmScreen
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.biome.Biome
 */
package com.beash.atmospherica.client;

import com.beash.atmospherica.client.ClientOnly;
import com.beash.atmospherica.client.StarsConfigScreen;
import com.beash.atmospherica.client.WeatherConfigScreen;
import com.beash.atmospherica.config.FogConfig;
import com.beash.atmospherica.config.FogSettings;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

public final class FogConfigScreen
extends Screen {
    private final Screen parent;
    private ResourceLocation biomeId;
    private int biomeDefaultColor;
    private FogSettings settings;
    private EditBox startBox;
    private EditBox endBox;
    private EditBox densityBox;
    private EditBox transitionBox;
    private EditBox cloudTintBox;
    private EditBox cloudTintNightBox;
    private ValueSlider startSlider;
    private ValueSlider endSlider;
    private ValueSlider densitySlider;
    private ValueSlider transitionSlider;
    private ValueSlider cloudTintSlider;
    private ValueSlider cloudTintNightSlider;
    private EditBox redBox;
    private EditBox greenBox;
    private EditBox blueBox;
    private int pickerX;
    private int pickerY;
    private int pickerSize;
    private int hueX;
    private int hueY;
    private int hueW;
    private int hueH;
    private int left;
    private int contentWidth;
    private boolean sidePanelsEnabled;
    private int infoX;
    private int infoY;
    private int infoW;
    private int infoH;
    private float hue;
    private float saturation;
    private float value;
    private int color;
    private DynamicTexture pickerTexture;
    private ResourceLocation pickerTextureId;
    private DynamicTexture hueTexture;
    private ResourceLocation hueTextureId;
    private float cachedHue = -1.0f;
    private Tab currentTab = Tab.FOG;
    private boolean draggingPicker;
    private boolean draggingHue;
    private boolean updatingColorFields;
    private boolean updatingNumericFields;
    private boolean updatingSliderFields;
    private AbstractSliderButton activeDragSlider;
    private Button biomeDisplayButton;
    private Button nightTabButton;
    private Button weatherTabButton;
    private Button fogTabButton;
    private Button skyTabButton;
    private Button fogToggleButton;
    private Button skyToggleButton;
    private Button cloudTintToggleButton;
    private Button starsToggleButton;
    private Button disableAllButton;
    private int fieldsTop;
    private int rowGap;

    public FogConfigScreen(Screen parent) {
        super((Component)Component.translatable((String)"screen.atmospherica.title"));
        this.parent = parent;
    }

    protected void init() {
        int top;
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
        this.biomeDefaultColor = ((Biome)level.getBiome(minecraft.player.blockPosition()).value()).getSpecialEffects().getFogColor();
        int defaultSkyColor = ((Biome)level.getBiome(minecraft.player.blockPosition()).value()).getSpecialEffects().getSkyColor();
        FogConfig config = ClientOnly.config();
        this.settings = config.getOrCreate(this.biomeId, this.biomeDefaultColor, defaultSkyColor);
        this.loadTabColor();
        this.contentWidth = 330;
        this.left = (this.width - this.contentWidth) / 2;
        this.sidePanelsEnabled = this.left >= 95;
        int available = Math.max(84, this.height - 300);
        this.pickerSize = Math.max(84, Math.min(130, available));
        int sliderRows = this.currentTab == Tab.SKY ? 3 : (this.currentTab == Tab.FOG ? 4 : 3);
        int total = 98 + this.pickerSize + 8 + sliderRows * 24 + 20 + 34;
        int layoutTop = top = Math.max(10, (this.height - total) / 2);
        this.addBiomeTopRow(this.left, this.contentWidth, top);
        this.addQuickAccessRow(this.left, this.contentWidth, top += 24);
        this.addAtmosphereRulesRow(this.left, this.contentWidth, top += 24);
        this.addMainTabs(this.left, this.contentWidth, top += 24);
        this.pickerX = this.left;
        this.pickerY = top += 26;
        this.hueX = this.pickerX + this.pickerSize + 8;
        this.hueY = this.pickerY;
        this.hueW = 16;
        this.hueH = this.pickerSize;
        this.infoX = this.hueX + this.hueW + 12;
        this.infoY = this.pickerY;
        this.infoW = Math.max(110, this.left + this.contentWidth - this.infoX);
        this.infoH = this.pickerSize;
        if (this.sidePanelsEnabled) {
            this.addSideButtons(this.left, this.contentWidth, layoutTop);
        }
        int panelW = this.infoW;
        int fieldW = Math.max(26, Math.min(42, (panelW - 56) / 3));
        int gap = 6;
        int fieldY = this.infoY + 22;
        this.redBox = new EditBox(this.font, this.infoX + 20, fieldY, fieldW, 12, (Component)Component.empty());
        this.greenBox = new EditBox(this.font, this.infoX + 20 + fieldW + gap + 14, fieldY, fieldW, 12, (Component)Component.empty());
        this.blueBox = new EditBox(this.font, this.infoX + 20 + (fieldW + gap + 14) * 2, fieldY, fieldW, 12, (Component)Component.empty());
        this.redBox.setMaxLength(3);
        this.greenBox.setMaxLength(3);
        this.blueBox.setMaxLength(3);
        this.addRenderableWidget(this.redBox);
        this.addRenderableWidget(this.greenBox);
        this.addRenderableWidget(this.blueBox);
        this.syncRgbBoxesFromColor();
        int fieldWidth = Math.max(24, Math.min(36, this.contentWidth / 10));
        int fieldHeight = 20;
        int fieldsTop = this.pickerY + this.pickerSize + 8;
        int sliderGap = 6;
        int sliderX = this.left + fieldWidth + sliderGap;
        int sliderW = this.contentWidth - fieldWidth - sliderGap;
        int boxX = this.left;
        int rowGap = 24;
        this.startBox = new EditBox(this.font, boxX, fieldsTop, fieldWidth, fieldHeight, (Component)Component.empty());
        this.endBox = new EditBox(this.font, boxX, fieldsTop + rowGap, fieldWidth, fieldHeight, (Component)Component.empty());
        this.densityBox = new EditBox(this.font, boxX, fieldsTop + rowGap * 2, fieldWidth, fieldHeight, (Component)Component.empty());
        this.transitionBox = new EditBox(this.font, boxX, fieldsTop + rowGap * 3, fieldWidth, fieldHeight, (Component)Component.empty());
        this.cloudTintBox = new EditBox(this.font, boxX, fieldsTop, fieldWidth, fieldHeight, (Component)Component.empty());
        this.cloudTintNightBox = new EditBox(this.font, boxX, fieldsTop + rowGap, fieldWidth, fieldHeight, (Component)Component.empty());
        this.startBox.setMaxLength(10);
        this.endBox.setMaxLength(10);
        this.densityBox.setMaxLength(10);
        this.transitionBox.setMaxLength(10);
        this.cloudTintBox.setMaxLength(10);
        this.cloudTintNightBox.setMaxLength(10);
        this.addRenderableWidget(this.startBox);
        this.addRenderableWidget(this.endBox);
        this.addRenderableWidget(this.densityBox);
        this.addRenderableWidget(this.transitionBox);
        this.addRenderableWidget(this.cloudTintBox);
        this.addRenderableWidget(this.cloudTintNightBox);
        this.startSlider = new ValueSlider(sliderX, fieldsTop, sliderW, fieldHeight, 0.0f, 256.0f, 0.0f, (Component)Component.translatable((String)"screen.atmospherica.start"));
        this.endSlider = new ValueSlider(sliderX, fieldsTop + rowGap, sliderW, fieldHeight, 1.0f, 1024.0f, 0.0f, (Component)Component.translatable((String)"screen.atmospherica.end"));
        this.densitySlider = new ValueSlider(sliderX, fieldsTop + rowGap * 2, sliderW, fieldHeight, 0.05f, 5.0f, 0.05f, (Component)Component.translatable((String)"screen.atmospherica.density"));
        this.transitionSlider = new ValueSlider(sliderX, fieldsTop + rowGap * 3, sliderW, fieldHeight, 0.0f, 5.0f, 0.0f, (Component)Component.translatable((String)"screen.atmospherica.transition"));
        this.cloudTintSlider = new ValueSlider(sliderX, fieldsTop, sliderW, fieldHeight, 0.0f, 1.0f, 0.01f, (Component)Component.literal((String)"Cloud tint day"));
        this.cloudTintNightSlider = new ValueSlider(sliderX, fieldsTop + rowGap, sliderW, fieldHeight, 0.0f, 1.0f, 0.01f, (Component)Component.literal((String)"Cloud tint night"));
        this.cloudTintToggleButton = Button.builder((Component)Component.empty(), button -> {
            FogConfig fogConfig = ClientOnly.config();
            fogConfig.setCloudTintEnabled(!fogConfig.isCloudTintEnabled());
            fogConfig.save();
            this.updateCloudTintToggleLabel();
        }).bounds(this.left, fieldsTop + rowGap * 2, this.contentWidth, fieldHeight).build();
        this.addRenderableWidget(this.startSlider);
        this.addRenderableWidget(this.endSlider);
        this.addRenderableWidget(this.densitySlider);
        this.addRenderableWidget(this.transitionSlider);
        this.addRenderableWidget(this.cloudTintSlider);
        this.addRenderableWidget(this.cloudTintNightSlider);
        this.addRenderableWidget(this.cloudTintToggleButton);
        this.syncNumericBoxesFromSettings();
        this.syncCloudTintFieldsFromConfig();
        this.updateFieldVisibility();
        this.updateTabStates();
        this.updateRightToggleLabels();
        int half = (this.contentWidth - 6) / 2;
        int buttonY = fieldsTop + rowGap * sliderRows + 6;
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.done"), button -> {
            this.applyChanges();
            ClientOnly.config().save();
            minecraft.setScreen(this.parent);
        }).bounds(this.left, buttonY, half, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.exit"), button -> minecraft.setScreen(this.parent)).bounds(this.left + half + 6, buttonY, half, 20).build());
        this.fieldsTop = fieldsTop;
        this.rowGap = rowGap;
        this.rebuildHueTexture();
        this.rebuildPickerTexture();
    }

    private void addBiomeTopRow(int left, int contentWidth, int y) {
        Button biomeButton = Button.builder((Component)Component.literal((String)(this.biomeId == null ? "" : this.biomeId.toString())), button -> {}).bounds(left, y, contentWidth, 20).build();
        biomeButton.active = false;
        this.addRenderableWidget(biomeButton);
    }

    private void addQuickAccessRow(int left, int contentWidth, int y) {
        int half = (contentWidth - 6) / 2;
        this.nightTabButton = Button.builder((Component)Component.translatable((String)"screen.atmospherica.night"), button -> {
            this.currentTab = Tab.NIGHT;
            this.loadTabColor();
            this.syncNumericBoxesFromSettings();
            this.updateFieldVisibility();
            this.updateTabStates();
        }).bounds(left, y, half, 20).build();
        this.addRenderableWidget(this.nightTabButton);
        this.weatherTabButton = Button.builder((Component)Component.translatable((String)"screen.atmospherica.weather"), button -> Minecraft.getInstance().setScreen((Screen)new WeatherConfigScreen(this))).bounds(left + half + 6, y, half, 20).build();
        this.addRenderableWidget(this.weatherTabButton);
    }

    private void addAtmosphereRulesRow(int left, int contentWidth, int y) {
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.left.atmosphere"), button -> {
            this.applyChanges();
            ClientOnly.config().save();
            Minecraft.getInstance().setScreen((Screen)new AtmosphereRulesScreen(this));
        }).bounds(left, y, contentWidth, 20).build());
    }

    private void addMainTabs(int left, int contentWidth, int y) {
        int half = (contentWidth - 6) / 2;
        this.fogTabButton = Button.builder((Component)Component.translatable((String)"screen.atmospherica.fog"), button -> {
            this.currentTab = Tab.FOG;
            this.loadTabColor();
            this.syncNumericBoxesFromSettings();
            this.updateFieldVisibility();
            this.updateTabStates();
        }).bounds(left, y, half, 20).build();
        this.addRenderableWidget(this.fogTabButton);
        this.skyTabButton = Button.builder((Component)Component.translatable((String)"screen.atmospherica.sky"), button -> {
            this.currentTab = Tab.SKY;
            this.loadTabColor();
            this.syncNumericBoxesFromSettings();
            this.updateFieldVisibility();
            this.updateTabStates();
        }).bounds(left + half + 6, y, half, 20).build();
        this.addRenderableWidget(this.skyTabButton);
    }

    private void addSideButtons(int left, int contentWidth, int topY) {
        int width = 76;
        int leftX = left - 84;
        int rightX = left + contentWidth + 8;
        int height = 20;
        int gap = 4;
        int y = topY;
        this.biomeDisplayButton = Button.builder((Component)Component.translatable((String)"screen.atmospherica.left.biome"), button -> {
            ClientOnly.toggleBiomeOverlay();
            this.updateBiomeDisplayLabel();
        }).bounds(leftX, y, width, height).build();
        this.addRenderableWidget(this.biomeDisplayButton);
        this.updateBiomeDisplayLabel();
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.left.stars"), button -> Minecraft.getInstance().setScreen((Screen)new StarsConfigScreen(this))).bounds(leftX, y += height + gap, width, height).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.left.reset_biome"), button -> this.resetCurrentBiome()).bounds(leftX, y += height + gap, width, height).build());
        this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"screen.atmospherica.left.reset_all"), button -> {
            Minecraft minecraft = Minecraft.getInstance();
            ConfirmScreen confirm = new ConfirmScreen(confirmed -> {
                if (confirmed) {
                    ClientOnly.config().clear();
                    ClientOnly.config().save();
                    this.reloadCurrentBiome();
                }
                minecraft.setScreen((Screen)this);
            }, (Component)Component.translatable((String)"screen.atmospherica.reset_all.title"), (Component)Component.translatable((String)"screen.atmospherica.reset_all.body"));
            minecraft.setScreen((Screen)confirm);
        }).bounds(leftX, y += height + gap, width, height).build());
        int ry = topY;
        this.fogToggleButton = Button.builder((Component)Component.empty(), b -> {
            FogConfig config = ClientOnly.config();
            config.setFogEnabled(!config.isFogEnabled());
            config.save();
            this.updateRightToggleLabels();
        }).bounds(rightX, ry, width, height).build();
        this.addRenderableWidget(this.fogToggleButton);
        this.skyToggleButton = Button.builder((Component)Component.empty(), b -> {
            FogConfig config = ClientOnly.config();
            config.setSkyEnabled(!config.isSkyEnabled());
            config.save();
            this.updateRightToggleLabels();
        }).bounds(rightX, ry += height + gap, width, height).build();
        this.addRenderableWidget(this.skyToggleButton);
        this.starsToggleButton = Button.builder((Component)Component.empty(), b -> {
            FogConfig config = ClientOnly.config();
            config.stars().enabled = !config.stars().enabled;
            config.stars().sanitize();
            config.save();
            this.updateRightToggleLabels();
        }).bounds(rightX, ry += height + gap, width, height).build();
        this.addRenderableWidget(this.starsToggleButton);
        this.disableAllButton = Button.builder((Component)Component.empty(), b -> {
            FogConfig config = ClientOnly.config();
            boolean allEnabled = this.allFeaturesEnabled();
            config.setFogEnabled(!allEnabled);
            config.setSkyEnabled(!allEnabled);
            config.setCloudTintEnabled(!allEnabled);
            config.stars().enabled = !allEnabled;
            config.stars().sanitize();
            config.save();
            this.updateRightToggleLabels();
        }).bounds(rightX, ry += height + gap, width, height).build();
        this.addRenderableWidget(this.disableAllButton);
    }

    private void updateBiomeDisplayLabel() {
        if (this.biomeDisplayButton == null) {
            return;
        }
        boolean enabled = ClientOnly.isBiomeOverlayEnabled();
        MutableComponent base = Component.translatable((String)"screen.atmospherica.left.biome");
        MutableComponent state = Component.literal((String)(enabled ? ": ON" : ": OFF")).withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
        this.biomeDisplayButton.setMessage((Component)base.copy().append((Component)state));
    }

    private void updateTabStates() {
        if (this.nightTabButton != null) {
            boolean bl = this.nightTabButton.active = this.currentTab != Tab.NIGHT;
        }
        if (this.weatherTabButton != null) {
            this.weatherTabButton.active = true;
        }
        if (this.fogTabButton != null) {
            boolean bl = this.fogTabButton.active = this.currentTab != Tab.FOG;
        }
        if (this.skyTabButton != null) {
            this.skyTabButton.active = this.currentTab != Tab.SKY;
        }
    }

    private void updateRightToggleLabels() {
        FogConfig config = ClientOnly.config();
        if (this.fogToggleButton != null) {
            this.fogToggleButton.setMessage(this.toggleLabel("screen.atmospherica.right.fog", config.isFogEnabled()));
        }
        if (this.skyToggleButton != null) {
            this.skyToggleButton.setMessage(this.toggleLabel("screen.atmospherica.right.sky", config.isSkyEnabled()));
        }
        if (this.starsToggleButton != null) {
            this.starsToggleButton.setMessage(this.toggleLabel("screen.atmospherica.right.stars", config.stars().enabled));
        }
        if (this.disableAllButton != null) {
            this.disableAllButton.setMessage((Component)Component.translatable((String)(this.allFeaturesEnabled() ? "screen.atmospherica.right.off_all" : "screen.atmospherica.right.on_all")));
        }
        this.updateCloudTintToggleLabel();
    }

    private void updateCloudTintToggleLabel() {
        if (this.cloudTintToggleButton == null) {
            return;
        }
        boolean enabled = ClientOnly.config().isCloudTintEnabled();
        this.cloudTintToggleButton.setMessage((Component)Component.literal((String)("Cloud tint: " + (enabled ? "ON" : "OFF"))).withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private boolean allFeaturesEnabled() {
        FogConfig config = ClientOnly.config();
        return config.isFogEnabled() && config.isSkyEnabled() && config.isCloudTintEnabled() && config.stars().enabled;
    }

    private Component toggleLabel(String keyPrefix, boolean enabled) {
        return Component.translatable((String)(keyPrefix + (enabled ? ".on" : ".off"))).withStyle(style -> style.withColor(enabled ? 0x55FF55 : 0xFF5555));
    }

    private void addDisabledButton(int x, int y, int width, int height, String key) {
        Button button = Button.builder((Component)Component.translatable((String)key), b -> {}).bounds(x, y, width, height).build();
        button.active = false;
        this.addRenderableWidget(button);
    }

    public void tick() {
        super.tick();
        if (!this.updatingColorFields) {
            this.tryUpdateFromRgbBoxes();
        }
        if (!this.updatingNumericFields && !this.updatingSliderFields) {
            if (this.currentTab == Tab.SKY) {
                this.tryUpdateFromCloudTintBox();
            } else {
                this.tryUpdateFromNumericBoxes();
            }
        }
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
        if (button == 0) {
            this.draggingPicker = false;
            this.draggingHue = false;
            this.activeDragSlider = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.activeDragSlider != null) {
            this.activeDragSlider.render(graphics, mouseX, mouseY, partialTick);
            return;
        }
        this.renderColorPicker(graphics);
        this.renderColorInfo(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.sidePanelsEnabled) {
            this.drawLiveInfo(graphics);
        }
    }

    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            Minecraft.getInstance().setScreen(this.parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean isPauseScreen() {
        return false;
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
        String hex = String.format(Locale.ROOT, "#%06X", this.color & 0xFFFFFF);
        graphics.drawString(this.font, (Component)Component.translatable((String)"screen.atmospherica.selected", (Object[])new Object[]{hex}), this.infoX + 8, this.infoY + 8, 0xFFFFFF);
        int r = this.color >> 16 & 0xFF;
        int g = this.color >> 8 & 0xFF;
        int b = this.color & 0xFF;
        graphics.drawString(this.font, "RGB:", this.infoX + 8, this.infoY + 40, 0xCFCFCF);
        graphics.drawString(this.font, String.format(Locale.ROOT, "%d, %d, %d", r, g, b), this.infoX + 36, this.infoY + 40, 0xCFCFCF);
        int previewY = this.infoY + this.infoH - 26;
        graphics.fill(this.infoX + 8, previewY, this.infoX + this.infoW - 8, previewY + 18, 0xFF000000 | this.color);
    }

    private void drawLiveInfo(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        int y = Math.max(10, (this.height - (this.pickerSize + 24 + 26 + 24 + 20 + 34)) / 2) + 132;
        MutableComponent liveTitle = Component.literal((String)"Live");
        MutableComponent biomeText = minecraft.level != null ? Component.literal((String)this.shortBiomeId(this.biomeId == null ? "" : this.biomeId.toString())) : Component.literal((String)"no world");
        long dayTime = minecraft.level != null ? minecraft.level.getDayTime() % 24000L : 0L;
        MutableComponent timeText = Component.literal((String)("Game time: " + dayTime));
        int configuredBiomes = ClientOnly.config().configCount();
        int totalBiomes = 0;
        if (minecraft.level != null) {
            totalBiomes = (int)minecraft.level.registryAccess().registryOrThrow(Registries.BIOME).stream().count();
        }
        MutableComponent totalBiomesText = Component.literal((String)("Biomes in game: " + totalBiomes));
        MutableComponent configuredBiomesText = Component.literal((String)("Configured: " + configuredBiomes));
        int maxTextWidth = 0;
        maxTextWidth = Math.max(maxTextWidth, this.font.width((FormattedText)liveTitle));
        maxTextWidth = Math.max(maxTextWidth, this.font.width((FormattedText)biomeText));
        maxTextWidth = Math.max(maxTextWidth, this.font.width((FormattedText)timeText));
        maxTextWidth = Math.max(maxTextWidth, this.font.width((FormattedText)totalBiomesText));
        maxTextWidth = Math.max(maxTextWidth, this.font.width((FormattedText)configuredBiomesText));
        int w = Math.max(76, maxTextWidth + 12);
        int x = Math.min(this.left + this.contentWidth + 8, this.width - w - 4);
        int panelBottom = y + 70;
        graphics.fill(x - 2, y - 2, x + w + 2, panelBottom, -1440866786);
        graphics.drawCenteredString(this.font, (Component)liveTitle, x + w / 2, y + 2, -2039584);
        graphics.drawString(this.font, (Component)biomeText, x + 6, y + 16, -3092272);
        graphics.drawString(this.font, (Component)timeText, x + 6, y + 28, -3092272);
        graphics.drawString(this.font, (Component)totalBiomesText, x + 6, y + 40, -3092272);
        graphics.drawString(this.font, (Component)configuredBiomesText, x + 6, y + 52, -3092272);
    }

    private String shortBiomeId(String biome) {
        int i = biome.indexOf(58);
        if (i >= 0 && i + 1 < biome.length()) {
            return biome.substring(i + 1);
        }
        return biome;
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
        this.color = FogConfigScreen.hsvToRgb(this.hue, this.saturation, this.value);
        if (this.currentTab == Tab.SKY) {
            this.settings.setSkyColor(this.color);
        } else if (this.currentTab == Tab.NIGHT) {
            this.settings.setNightColor(this.color);
        } else {
            this.settings.setColor(this.color);
        }
        this.syncRgbBoxesFromColor();
    }

    private void syncRgbBoxesFromColor() {
        this.updatingColorFields = true;
        int r = this.color >> 16 & 0xFF;
        int g = this.color >> 8 & 0xFF;
        int b = this.color & 0xFF;
        this.redBox.setValue(Integer.toString(r));
        this.greenBox.setValue(Integer.toString(g));
        this.blueBox.setValue(Integer.toString(b));
        this.updatingColorFields = false;
    }

    private void tryUpdateFromRgbBoxes() {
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
        if (this.currentTab == Tab.SKY) {
            this.settings.setSkyColor(this.color);
        } else if (this.currentTab == Tab.NIGHT) {
            this.settings.setNightColor(this.color);
        } else {
            this.settings.setColor(this.color);
        }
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

    private void syncNumericBoxesFromSettings() {
        this.updatingNumericFields = true;
        if (this.currentTab == Tab.SKY) {
            this.syncCloudTintFieldsFromConfig();
            this.updatingNumericFields = false;
            return;
        }
        if (this.currentTab == Tab.NIGHT) {
            this.startBox.setValue(FogConfigScreen.formatFloat(this.settings.getNightStart()));
            this.endBox.setValue(FogConfigScreen.formatFloat(this.settings.getNightEnd()));
            this.densityBox.setValue(FogConfigScreen.formatFloat(this.settings.getNightDensity()));
            this.setSliderFromValue(this.startSlider, this.settings.getNightStart());
            this.setSliderFromValue(this.endSlider, this.settings.getNightEnd());
            this.setSliderFromValue(this.densitySlider, this.settings.getNightDensity());
        } else {
            this.startBox.setValue(FogConfigScreen.formatFloat(this.settings.getStart()));
            this.endBox.setValue(FogConfigScreen.formatFloat(this.settings.getEnd()));
            this.densityBox.setValue(FogConfigScreen.formatFloat(this.settings.getDensity()));
            this.setSliderFromValue(this.startSlider, this.settings.getStart());
            this.setSliderFromValue(this.endSlider, this.settings.getEnd());
            this.setSliderFromValue(this.densitySlider, this.settings.getDensity());
        }
        if (this.currentTab == Tab.FOG) {
            this.transitionBox.setValue(FogConfigScreen.formatFloat(this.settings.getTransitionSpeed()));
            this.setSliderFromValue(this.transitionSlider, this.settings.getTransitionSpeed());
        }
        this.updatingNumericFields = false;
    }

    private void syncCloudTintFieldsFromConfig() {
        FogConfig config = ClientOnly.config();
        float strength = config.getCloudTintStrength();
        float nightStrength = config.getCloudTintNightStrength();
        if (this.cloudTintBox != null) {
            this.cloudTintBox.setValue(FogConfigScreen.formatFloat(strength));
        }
        if (this.cloudTintNightBox != null) {
            this.cloudTintNightBox.setValue(FogConfigScreen.formatFloat(nightStrength));
        }
        this.setSliderFromValue(this.cloudTintSlider, strength);
        this.setSliderFromValue(this.cloudTintNightSlider, nightStrength);
        this.updateCloudTintToggleLabel();
    }

    private void tryUpdateFromNumericBoxes() {
        if (this.currentTab == Tab.SKY) {
            return;
        }
        Float start = this.parseFloatBox(this.startBox);
        Float end = this.parseFloatBox(this.endBox);
        Float density = this.parseFloatBox(this.densityBox);
        Float transition = this.parseFloatBox(this.transitionBox);
        if (start != null) {
            this.setSliderFromValue(this.startSlider, start.floatValue());
            if (this.currentTab == Tab.NIGHT) {
                this.settings.setNightStart(Math.max(0.0f, start.floatValue()));
            } else {
                this.settings.setStart(Math.max(0.0f, start.floatValue()));
            }
        }
        if (end != null) {
            this.setSliderFromValue(this.endSlider, end.floatValue());
            float minEnd = (this.currentTab == Tab.NIGHT ? this.settings.getNightStart() : this.settings.getStart()) + 1.0f;
            if (this.currentTab == Tab.NIGHT) {
                this.settings.setNightEnd(Math.max(minEnd, end.floatValue()));
            } else {
                this.settings.setEnd(Math.max(minEnd, end.floatValue()));
            }
        }
        if (density != null) {
            this.setSliderFromValue(this.densitySlider, density.floatValue());
            if (this.currentTab == Tab.NIGHT) {
                this.settings.setNightDensity(Math.max(0.05f, density.floatValue()));
            } else {
                this.settings.setDensity(Math.max(0.05f, density.floatValue()));
            }
        }
        if (this.currentTab == Tab.FOG && transition != null) {
            this.setSliderFromValue(this.transitionSlider, transition.floatValue());
            this.settings.setTransitionSpeed(Math.max(0.0f, transition.floatValue()));
        }
    }

    private void tryUpdateFromCloudTintBox() {
        if (this.cloudTintBox == null || this.cloudTintNightBox == null) {
            return;
        }
        Float strength = this.parseFloatBox(this.cloudTintBox);
        if (strength != null) {
            float clamped = Mth.clamp((float)strength.floatValue(), (float)0.0f, (float)1.0f);
            this.setSliderFromValue(this.cloudTintSlider, clamped);
            ClientOnly.config().setCloudTintStrength(clamped);
        }
        Float nightStrength = this.parseFloatBox(this.cloudTintNightBox);
        if (nightStrength != null) {
            float clampedNight = Mth.clamp((float)nightStrength.floatValue(), (float)0.0f, (float)1.0f);
            this.setSliderFromValue(this.cloudTintNightSlider, clampedNight);
            ClientOnly.config().setCloudTintNightStrength(clampedNight);
        }
    }

    private Float parseFloatBox(EditBox box) {
        String text = box.getValue().trim().replace(',', '.');
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Float.valueOf(Float.parseFloat(text));
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }

    private void applyChanges() {
        if (this.currentTab == Tab.SKY) {
            this.tryUpdateFromCloudTintBox();
        } else {
            this.tryUpdateFromNumericBoxes();
        }
        if (this.currentTab == Tab.SKY) {
            this.settings.setSkyColor(this.color);
        } else if (this.currentTab == Tab.NIGHT) {
            this.settings.setNightColor(this.color);
        } else {
            this.settings.setColor(this.color);
        }
    }

    private void updateFieldVisibility() {
        boolean showFogFields = this.currentTab != Tab.SKY;
        boolean showTransition = this.currentTab == Tab.FOG;
        boolean showCloudTint = this.currentTab == Tab.SKY;
        this.startBox.visible = showFogFields;
        this.startBox.active = showFogFields;
        this.endBox.visible = showFogFields;
        this.endBox.active = showFogFields;
        this.densityBox.visible = showFogFields;
        this.densityBox.active = showFogFields;
        this.startSlider.visible = showFogFields;
        this.startSlider.active = showFogFields;
        this.endSlider.visible = showFogFields;
        this.endSlider.active = showFogFields;
        this.densitySlider.visible = showFogFields;
        this.densitySlider.active = showFogFields;
        this.transitionBox.visible = showTransition;
        this.transitionBox.active = showTransition;
        this.transitionSlider.visible = showTransition;
        this.transitionSlider.active = showTransition;
        this.cloudTintBox.visible = showCloudTint;
        this.cloudTintBox.active = showCloudTint;
        this.cloudTintNightBox.visible = showCloudTint;
        this.cloudTintNightBox.active = showCloudTint;
        this.cloudTintSlider.visible = showCloudTint;
        this.cloudTintSlider.active = showCloudTint;
        this.cloudTintNightSlider.visible = showCloudTint;
        this.cloudTintNightSlider.active = showCloudTint;
        this.cloudTintToggleButton.visible = showCloudTint;
        this.cloudTintToggleButton.active = showCloudTint;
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

    private static String formatFloat(float value) {
        if (value == (float)((long)value)) {
            return Long.toString((long)value);
        }
        return String.format(Locale.ROOT, "%.2f", Float.valueOf(value));
    }

    private static int hsvToRgb(float h, float s, float v) {
        return Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }

    private static float[] rgbToHsv(int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        return new float[]{hsb[0], hsb[1], hsb[2]};
    }

    private void loadTabColor() {
        this.color = this.currentTab == Tab.SKY ? this.settings.getSkyColor() : (this.currentTab == Tab.NIGHT ? this.settings.getNightColor() : this.settings.getColor());
        this.applyHsvFromColor(this.color);
        if (this.redBox != null) {
            this.syncRgbBoxesFromColor();
        }
    }

    private void setSliderFromValue(ValueSlider slider, float value) {
        if (slider == null) {
            return;
        }
        this.updatingSliderFields = true;
        slider.setFromValue(value);
        this.updatingSliderFields = false;
    }

    private void resetCurrentBiome() {
        if (this.biomeId == null) {
            return;
        }
        ClientOnly.config().remove(this.biomeId);
        ClientOnly.config().save();
        this.reloadCurrentBiome();
    }

    private void reloadCurrentBiome() {
        this.settings = ClientOnly.config().getOrCreate(this.biomeId, this.biomeDefaultColor, this.getDefaultSkyColor());
        this.loadTabColor();
        this.syncNumericBoxesFromSettings();
        this.updateFieldVisibility();
    }

    private int getDefaultSkyColor() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return 8037631;
        }
        return ((Biome)level.getBiome(minecraft.player.blockPosition()).value()).getSpecialEffects().getSkyColor();
    }

    private void applyHsvFromColor(int rgb) {
        float[] hsv = FogConfigScreen.rgbToHsv(rgb);
        if (hsv[1] > 1.0E-4f) {
            this.hue = hsv[0];
        }
        this.saturation = hsv[1];
        this.value = hsv[2];
    }

    private void drawLabelWithPlate(GuiGraphics graphics, Component text, int x, int y) {
        int w = this.font.width((FormattedText)text);
        int h = 10;
        graphics.fill(x - 2, y - 2, x + w + 4, y + h + 2, 0x66000000);
        graphics.drawString(this.font, text, x, y, 0xE0E0E0);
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
                int rgb = FogConfigScreen.hsvToRgb(this.cachedHue, s, v);
                int r = rgb >> 16 & 0xFF;
                int g = rgb >> 8 & 0xFF;
                int b = rgb & 0xFF;
                int abgr = 0xFF000000 | b << 16 | g << 8 | r;
                image.setPixelRGBA(x, y, abgr);
            }
        }
        this.pickerTexture = new DynamicTexture(image);
        this.pickerTextureId = Minecraft.getInstance().getTextureManager().register("atmospherica_picker", this.pickerTexture);
    }

    private void rebuildHueTexture() {
        if (this.hueTexture != null) {
            this.hueTexture.close();
        }
        NativeImage image = new NativeImage(this.hueW, this.hueH, false);
        for (int y = 0; y < this.hueH; ++y) {
            float h = (float)y / (float)(this.hueH - 1);
            int rgb = FogConfigScreen.hsvToRgb(h, 1.0f, 1.0f);
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            int abgr = 0xFF000000 | b << 16 | g << 8 | r;
            for (int x = 0; x < this.hueW; ++x) {
                image.setPixelRGBA(x, y, abgr);
            }
        }
        this.hueTexture = new DynamicTexture(image);
        this.hueTextureId = Minecraft.getInstance().getTextureManager().register("atmospherica_hue", this.hueTexture);
    }

    private static enum Tab {
        FOG,
        SKY,
        NIGHT;

    }

    private final class ValueSlider
    extends AbstractSliderButton {
        private final float min;
        private final float max;
        private final float step;
        private final Component label;

        private ValueSlider(int x, int y, int width, int height, float min, float max, float step, Component label) {
            super(x, y, width, height, (Component)Component.empty(), 0.0);
            this.min = min;
            this.max = max;
            this.step = step;
            this.label = label;
            this.updateMessage();
        }

        private float toValue() {
            float value = this.min + (float)(this.value * (double)(this.max - this.min));
            if (this.step > 0.0f) {
                value = (float)Math.round(value / this.step) * this.step;
            }
            return Mth.clamp((float)value, (float)this.min, (float)this.max);
        }

        private void setFromValue(float val) {
            double pct;
            float clamped = Mth.clamp((float)val, (float)this.min, (float)this.max);
            this.value = pct = (double)(clamped - this.min) / (double)(this.max - this.min);
            this.updateMessage();
        }

        protected void updateMessage() {
            float val = this.toValue();
            this.setMessage((Component)this.label.copy().append((Component)Component.literal((String)(": " + FogConfigScreen.formatFloat(val)))));
        }

        protected void applyValue() {
            if (FogConfigScreen.this.updatingNumericFields) {
                return;
            }
            FogConfigScreen.this.updatingSliderFields = true;
            float val = this.toValue();
            if (this == FogConfigScreen.this.startSlider) {
                FogConfigScreen.this.startBox.setValue(FogConfigScreen.formatFloat(val));
            } else if (this == FogConfigScreen.this.endSlider) {
                FogConfigScreen.this.endBox.setValue(FogConfigScreen.formatFloat(val));
            } else if (this == FogConfigScreen.this.densitySlider) {
                FogConfigScreen.this.densityBox.setValue(FogConfigScreen.formatFloat(val));
            } else if (this == FogConfigScreen.this.transitionSlider) {
                FogConfigScreen.this.transitionBox.setValue(FogConfigScreen.formatFloat(val));
            } else if (this == FogConfigScreen.this.cloudTintSlider) {
                FogConfigScreen.this.cloudTintBox.setValue(FogConfigScreen.formatFloat(val));
            } else if (this == FogConfigScreen.this.cloudTintNightSlider) {
                FogConfigScreen.this.cloudTintNightBox.setValue(FogConfigScreen.formatFloat(val));
            }
            FogConfigScreen.this.updatingSliderFields = false;
            if (this == FogConfigScreen.this.cloudTintSlider || this == FogConfigScreen.this.cloudTintNightSlider) {
                FogConfigScreen.this.tryUpdateFromCloudTintBox();
            } else {
                FogConfigScreen.this.tryUpdateFromNumericBoxes();
            }
        }
    }
}
