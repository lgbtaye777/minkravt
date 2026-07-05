package dev.optimizedfps.sodiummenu;

import agency.highlysuspect.autothirdperson.AutoThirdPerson;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.cheaterpaul.fallingleaves.FallingLeavesMod;
import einstein.subtle_effects.configs.items.ItemRarityConfigs.DisplayType;
import einstein.subtle_effects.init.ModConfigs;
import games.enchanted.blockplaceparticles.config.ConfigHandler;
import dev.vercim.handycam.config.HandycamConfig;
import hub.smoothcameramovement.SmoothCameraConfig;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import mod.crend.autohud.AutoHud;
import net.caffeinemc.mods.sodium.client.gui.options.OptionGroup;
import net.caffeinemc.mods.sodium.client.gui.options.OptionImpl;
import net.caffeinemc.mods.sodium.client.gui.options.OptionImpact;
import net.caffeinemc.mods.sodium.client.gui.options.OptionPage;
import net.caffeinemc.mods.sodium.client.gui.options.control.CyclingControl;
import net.caffeinemc.mods.sodium.client.gui.options.control.SliderControl;
import net.caffeinemc.mods.sodium.client.gui.options.control.TickBoxControl;
import net.caffeinemc.mods.sodium.client.gui.options.storage.OptionStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import pigcart.particlerain.config.ConfigManager;
import punchy.config.PunchyConfig;
import toni.sodiumoptionsapi.api.ExtendedOptionGroup;
import toni.sodiumoptionsapi.api.OptionGUIConstruction;
import toni.sodiumoptionsapi.api.OptionIdentifier;
import toni.sodiumoptionsapi.util.IOptionGroupIdAccessor;

@Mod(value = OptimizedFpsSodiumMenu.MOD_ID, dist = Dist.CLIENT)
public final class OptimizedFpsSodiumMenu {
    public static final String MOD_ID = "optimizedfpsmenu";

    private static final PunchyOptionStorage PUNCHY_STORAGE = new PunchyOptionStorage();
    private static final AutoHudOptionStorage AUTO_HUD_STORAGE = new AutoHudOptionStorage();
    private static final SmoothCameraOptionStorage SMOOTH_CAMERA_STORAGE = new SmoothCameraOptionStorage();
    private static final HandycamOptionStorage HANDYCAM_STORAGE = new HandycamOptionStorage();
    private static final AutoThirdPersonOptionStorage AUTO_THIRD_PERSON_STORAGE = new AutoThirdPersonOptionStorage();
    private static final ParticlePresetOptionStorage PARTICLE_PRESET_STORAGE = new ParticlePresetOptionStorage();

    public OptimizedFpsSodiumMenu(IEventBus modBus) {
        modBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        OptionGUIConstruction.EVENT.register(OptimizedFpsSodiumMenu::addPages);
    }

    private static void addPages(java.util.List<OptionPage> pages) {
        PUNCHY_STORAGE.refresh();
        AUTO_HUD_STORAGE.refresh();
        SMOOTH_CAMERA_STORAGE.refresh();
        HANDYCAM_STORAGE.refresh();
        AUTO_THIRD_PERSON_STORAGE.refresh();
        PARTICLE_PRESET_STORAGE.refresh();

        OptionPage page = new OptionPage(
                Component.translatable("options.optimizedfpsmenu.page"),
                ImmutableList.of(
                        createPunchyCompatibilityGroup(),
                        createInterfaceGroup(),
                        createCameraGroup(),
                        createParticlesGroup()));

        ((IOptionGroupIdAccessor) page).sodiumOptionsAPI$setId(ResourceLocation.fromNamespaceAndPath(MOD_ID, "pack_settings"));
        pages.add(page);
    }

    private static OptionGroup createPunchyCompatibilityGroup() {
        return ExtendedOptionGroup.createBuilder(OptionIdentifier.create(MOD_ID, "punchy_compatibility"))
                .add(OptionImpl.createBuilder(Boolean.TYPE, PUNCHY_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.punchy.better_combat.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.punchy.better_combat.tooltip"))
                        .setControl(TickBoxControl::new)
                        .setBinding((options, value) -> options.bettercombatCompat = value, options -> options.bettercombatCompat)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .build();
    }

    private static OptionGroup createInterfaceGroup() {
        return ExtendedOptionGroup.createBuilder(OptionIdentifier.create(MOD_ID, "interface"))
                .add(OptionImpl.createBuilder(Boolean.TYPE, AUTO_HUD_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.autohud.dynamic.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.autohud.dynamic.tooltip"))
                        .setControl(TickBoxControl::new)
                        .setBinding((options, value) -> options.dynamicHud = value, options -> options.dynamicHud)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .build();
    }

    private static OptionGroup createCameraGroup() {
        Component[] cameraShakePresetNames = new Component[] {
                Component.translatable("options.optimizedfpsmenu.handycam.shake.off"),
                Component.translatable("options.optimizedfpsmenu.handycam.shake.less"),
                Component.translatable("options.optimizedfpsmenu.handycam.shake.standard")
        };

        return ExtendedOptionGroup.createBuilder(OptionIdentifier.create(MOD_ID, "camera"))
                .add(OptionImpl.createBuilder(Boolean.TYPE, AUTO_THIRD_PERSON_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.auto_third_person.enabled.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.auto_third_person.enabled.tooltip"))
                        .setControl(TickBoxControl::new)
                        .setBinding((options, value) -> options.enabled = value, options -> options.enabled)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .add(OptionImpl.createBuilder(Boolean.TYPE, AUTO_THIRD_PERSON_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.auto_third_person.combat.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.auto_third_person.combat.tooltip"))
                        .setControl(TickBoxControl::new)
                        .setBinding((options, value) -> options.combatEnabled = value, options -> options.combatEnabled)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .add(OptionImpl.createBuilder(CameraShakePreset.class, HANDYCAM_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.handycam.shake.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.handycam.shake.tooltip"))
                        .setControl(option -> new CyclingControl<>(option, CameraShakePreset.class, cameraShakePresetNames))
                        .setBinding((options, value) -> options.preset = value, options -> options.preset)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .add(OptionImpl.createBuilder(Boolean.TYPE, SMOOTH_CAMERA_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.smooth_camera.enabled.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.smooth_camera.enabled.tooltip"))
                        .setControl(TickBoxControl::new)
                        .setBinding((options, value) -> options.enabled = value, options -> options.enabled)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .add(OptionImpl.createBuilder(Integer.TYPE, SMOOTH_CAMERA_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.smooth_camera.sensitivity.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.smooth_camera.sensitivity.tooltip"))
                        .setControl(option -> new SliderControl(option, 10, 100, 1, value -> Component.literal(value + "%")))
                        .setBinding((options, value) -> options.baseSensitivityPercent = value, options -> options.baseSensitivityPercent)
                        .setImpact(OptionImpact.LOW)
                        .build())
                .build();
    }

    private static OptionGroup createParticlesGroup() {
        Component[] presetNames = new Component[] {
                Component.translatable("options.optimizedfpsmenu.particles.amount.off"),
                Component.translatable("options.optimizedfpsmenu.particles.amount.less"),
                Component.translatable("options.optimizedfpsmenu.particles.amount.standard")
        };

        return ExtendedOptionGroup.createBuilder(OptionIdentifier.create(MOD_ID, "particles"))
                .add(OptionImpl.createBuilder(ParticleAmountPreset.class, PARTICLE_PRESET_STORAGE)
                        .setName(Component.translatable("options.optimizedfpsmenu.particles.amount.name"))
                        .setTooltip(Component.translatable("options.optimizedfpsmenu.particles.amount.tooltip"))
                        .setControl(option -> new CyclingControl<>(option, ParticleAmountPreset.class, presetNames))
                        .setBinding((options, value) -> options.preset = value, options -> options.preset)
                        .setImpact(OptionImpact.MEDIUM)
                        .build())
                .build();
    }

    private static final class PunchyOptionStorage implements OptionStorage<PunchyConfig.Data> {
        private PunchyConfig.Data data;

        private void refresh() {
            this.data = PunchyConfig.snapshot();
        }

        @Override
        public PunchyConfig.Data getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null) {
                PunchyConfig.applyAndSave(this.data);
                this.refresh();
            }
        }
    }

    private static final class AutoHudOptionStorage implements OptionStorage<AutoHudOptions> {
        private static final Gson GSON = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();

        private final Path configPath = FMLPaths.CONFIGDIR.get().resolve("autohud.json5");
        private AutoHudOptions data;

        private void refresh() {
            this.data = new AutoHudOptions(this.readDynamicHud());
        }

        @Override
        public AutoHudOptions getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null) {
                this.writeDynamicHud(this.data.dynamicHud);
                AutoHud.loadConfig();
                this.refresh();
            }
        }

        private boolean readDynamicHud() {
            if (!Files.exists(this.configPath)) {
                return true;
            }

            try (Reader reader = Files.newBufferedReader(this.configPath)) {
                JsonObject config = JsonParser.parseReader(reader).getAsJsonObject();
                return !config.has("dynamicOnLoad") || config.get("dynamicOnLoad").getAsBoolean();
            } catch (RuntimeException | IOException ignored) {
                return true;
            }
        }

        private void writeDynamicHud(boolean enabled) {
            JsonObject config = new JsonObject();

            if (Files.exists(this.configPath)) {
                try (Reader reader = Files.newBufferedReader(this.configPath)) {
                    config = JsonParser.parseReader(reader).getAsJsonObject();
                } catch (RuntimeException | IOException ignored) {
                    config = new JsonObject();
                }
            }

            config.addProperty("dynamicOnLoad", enabled);

            try {
                Files.createDirectories(this.configPath.getParent());

                try (Writer writer = Files.newBufferedWriter(this.configPath)) {
                    GSON.toJson(config, writer);
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to save Auto HUD config", exception);
            }
        }
    }

    private static final class SmoothCameraOptionStorage implements OptionStorage<SmoothCameraOptions> {
        private SmoothCameraOptions data;

        private void refresh() {
            this.data = new SmoothCameraOptions(
                    SmoothCameraConfig.isEnabled(),
                    sensitivityToPercent(SmoothCameraConfig.getBaseSensitivity()));
        }

        @Override
        public SmoothCameraOptions getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null) {
                SmoothCameraConfig.setEnabled(this.data.enabled);
                SmoothCameraConfig.setBaseSensitivity(percentToSensitivity(this.data.baseSensitivityPercent));
                this.refresh();
            }
        }

        private static int sensitivityToPercent(double sensitivity) {
            return Math.max(10, Math.min(100, (int) Math.round(sensitivity * 100.0)));
        }

        private static double percentToSensitivity(int percent) {
            return Math.max(10, Math.min(100, percent)) / 100.0;
        }
    }

    private static final class HandycamOptionStorage implements OptionStorage<HandycamOptions> {
        private static final float STANDARD_INTENSITY = 2.0F;
        private static final float LESS_INTENSITY = 1.0F;
        private HandycamOptions data;

        private void refresh() {
            HandycamConfig config = HandycamConfig.get();
            this.data = new HandycamOptions(this.detectPreset(config));
        }

        @Override
        public HandycamOptions getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null) {
                this.applyPreset(this.data.preset);
                HandycamConfig.save(FMLPaths.CONFIGDIR.get());
                this.refresh();
            }
        }

        private CameraShakePreset detectPreset(HandycamConfig config) {
            if (!config.effectsEnabled || config.masterIntensity <= 0.01F) {
                return CameraShakePreset.OFF;
            }

            if (config.masterIntensity < STANDARD_INTENSITY - 0.01F) {
                return CameraShakePreset.LESS;
            }

            return CameraShakePreset.STANDARD;
        }

        private void applyPreset(CameraShakePreset preset) {
            HandycamConfig config = HandycamConfig.get();

            switch (preset) {
                case OFF -> {
                    config.effectsEnabled = false;
                    config.masterIntensity = 0.0F;
                }
                case LESS -> {
                    config.effectsEnabled = true;
                    config.masterIntensity = LESS_INTENSITY;
                }
                case STANDARD -> {
                    config.effectsEnabled = true;
                    config.masterIntensity = STANDARD_INTENSITY;
                }
            }
        }
    }

    private static final class AutoThirdPersonOptionStorage implements OptionStorage<AutoThirdPersonOptions> {
        private final Path configPath = FMLPaths.CONFIGDIR.get().resolve("auto_third_person-client.toml");
        private AutoThirdPersonOptions data;

        private void refresh() {
            AutoThirdPerson mod = AutoThirdPerson.instance;
            this.data = new AutoThirdPersonOptions(mod == null || mod.state.modEnabled, this.readCombatEnabled());
        }

        @Override
        public AutoThirdPersonOptions getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null && AutoThirdPerson.instance != null) {
                AutoThirdPerson mod = AutoThirdPerson.instance;

                if (!this.data.enabled && mod.state.isActive()) {
                    mod.setCameraType(mod.state.oldPerspective);
                    mod.state.reset();
                }

                mod.state.modEnabled = this.data.enabled;
                this.writeCombatEnabled(this.data.combatEnabled);
                mod.refreshConfig();
                this.refresh();
            }
        }

        private boolean readCombatEnabled() {
            if (!Files.exists(this.configPath)) {
                return true;
            }

            try {
                boolean inScenarios = false;

                for (String line : Files.readAllLines(this.configPath, StandardCharsets.UTF_8)) {
                    String trimmed = line.trim();

                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        inScenarios = "[scenarios]".equals(trimmed);
                        continue;
                    }

                    if (inScenarios && trimmed.matches("combat\\s*=.*")) {
                        return Boolean.parseBoolean(trimmed.substring(trimmed.indexOf('=') + 1).trim());
                    }
                }
            } catch (IOException ignored) {
                return true;
            }

            return true;
        }

        private void writeCombatEnabled(boolean enabled) {
            try {
                Files.createDirectories(this.configPath.getParent());

                List<String> lines = Files.exists(this.configPath)
                        ? new ArrayList<>(Files.readAllLines(this.configPath, StandardCharsets.UTF_8))
                        : new ArrayList<>();

                boolean foundScenarios = false;
                boolean inScenarios = false;

                for (int i = 0; i < lines.size(); i++) {
                    String trimmed = lines.get(i).trim();

                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        if (inScenarios) {
                            lines.add(i, "\tcombat = " + enabled);
                            Files.write(this.configPath, lines, StandardCharsets.UTF_8);
                            return;
                        }

                        inScenarios = "[scenarios]".equals(trimmed);
                        foundScenarios |= inScenarios;
                        continue;
                    }

                    if (inScenarios && trimmed.matches("combat\\s*=.*")) {
                        lines.set(i, "\tcombat = " + enabled);
                        Files.write(this.configPath, lines, StandardCharsets.UTF_8);
                        return;
                    }
                }

                if (inScenarios) {
                    lines.add("\tcombat = " + enabled);
                } else {
                    if (!lines.isEmpty()) {
                        lines.add("");
                    }

                    if (!foundScenarios) {
                        lines.add("[scenarios]");
                    }

                    lines.add("\tcombat = " + enabled);
                }

                Files.write(this.configPath, lines, StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to save Auto Third Person config", exception);
            }
        }
    }

    private static final class ParticlePresetOptionStorage implements OptionStorage<ParticlePresetOptions> {
        private ParticlePresetOptions data;
        private final Path softImprintsConfigPath = FMLPaths.CONFIGDIR.get()
                .resolve("softimprints")
                .resolve("softimprints-client.toml");

        private void refresh() {
            this.ensureParticleRainLoaded();
            this.data = new ParticlePresetOptions(this.detectPreset());
        }

        @Override
        public ParticlePresetOptions getData() {
            if (this.data == null) {
                this.refresh();
            }

            return this.data;
        }

        @Override
        public void save() {
            if (this.data != null) {
                this.applyPreset(this.data.preset);
                this.refresh();
            }
        }

        private ParticleAmountPreset detectPreset() {
            this.ensureParticleRainLoaded();

            if (!ConfigHandler.general_extraParticlePhysicsEnabled
                    || ConfigManager.config.perf.maxParticleAmount <= 150
                    || !ModConfigs.ENVIRONMENT.fireflies.firefliesEnabled.get()) {
                return ParticleAmountPreset.OFF;
            }

            if (ConfigManager.config.perf.particleDensity <= 60
                    || FallingLeavesMod.CONFIG.leafSpawnRate.get() <= 4
                    || ModConfigs.GENERAL.particleRenderDistance.get() <= 3
                    || !this.readSoftImprintsEnabled()) {
                return ParticleAmountPreset.LESS;
            }

            return ParticleAmountPreset.STANDARD;
        }

        private void applyPreset(ParticleAmountPreset preset) {
            this.ensureParticleRainLoaded();
            applyParticleInteractions(preset);
            applyParticleRain(preset);
            applyFallingLeaves(preset);
            applySubtleEffects(preset);
            this.applySoftImprints(preset);
        }

        private void ensureParticleRainLoaded() {
            if (ConfigManager.config == null) {
                ConfigManager.load();
            }
        }

        private boolean readSoftImprintsEnabled() {
            if (!Files.exists(this.softImprintsConfigPath)) {
                return true;
            }

            try {
                boolean inGeneral = false;

                for (String line : Files.readAllLines(this.softImprintsConfigPath, StandardCharsets.UTF_8)) {
                    String trimmed = line.trim();

                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        inGeneral = "[general]".equals(trimmed);
                        continue;
                    }

                    if (inGeneral && trimmed.matches("enable_imprints\\s*=.*")) {
                        return Boolean.parseBoolean(trimmed.substring(trimmed.indexOf('=') + 1).trim());
                    }
                }
            } catch (IOException ignored) {
                return true;
            }

            return true;
        }

        private void applySoftImprints(ParticleAmountPreset preset) {
            this.writeSoftImprintsEnabled(preset == ParticleAmountPreset.STANDARD);
        }

        private void writeSoftImprintsEnabled(boolean enabled) {
            try {
                Files.createDirectories(this.softImprintsConfigPath.getParent());

                List<String> lines = Files.exists(this.softImprintsConfigPath)
                        ? new ArrayList<>(Files.readAllLines(this.softImprintsConfigPath, StandardCharsets.UTF_8))
                        : new ArrayList<>();

                boolean foundGeneral = false;
                boolean inGeneral = false;

                for (int i = 0; i < lines.size(); i++) {
                    String trimmed = lines.get(i).trim();

                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        if (inGeneral) {
                            lines.add(i, "\tenable_imprints = " + enabled);
                            Files.write(this.softImprintsConfigPath, lines, StandardCharsets.UTF_8);
                            return;
                        }

                        inGeneral = "[general]".equals(trimmed);
                        foundGeneral |= inGeneral;
                        continue;
                    }

                    if (inGeneral && trimmed.matches("enable_imprints\\s*=.*")) {
                        lines.set(i, "\tenable_imprints = " + enabled);
                        Files.write(this.softImprintsConfigPath, lines, StandardCharsets.UTF_8);
                        return;
                    }
                }

                if (inGeneral) {
                    lines.add("\tenable_imprints = " + enabled);
                } else {
                    if (!lines.isEmpty()) {
                        lines.add("");
                    }

                    if (!foundGeneral) {
                        lines.add("[general]");
                    }

                    lines.add("\tenable_imprints = " + enabled);
                }

                Files.write(this.softImprintsConfigPath, lines, StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to save Soft Imprints config", exception);
            }
        }

        private static void applyParticleInteractions(ParticleAmountPreset preset) {
            boolean enabled = preset != ParticleAmountPreset.OFF;
            double scale = preset == ParticleAmountPreset.LESS ? 0.5D : 1.0D;

            ConfigHandler.general_extraParticlePhysicsEnabled = enabled;

            ConfigHandler.underwaterBubbles_onBreak = enabled;
            ConfigHandler.snowflake_enabled = enabled;
            ConfigHandler.cherryPetal_enabled = enabled;
            ConfigHandler.azaleaLeaf_enabled = enabled;
            ConfigHandler.floweringAzaleaLeaf_enabled = enabled;
            ConfigHandler.tintedLeaves_enabled = enabled;
            ConfigHandler.grassBlade_enabled = enabled;
            ConfigHandler.heavyGrassBlade_enabled = enabled;
            ConfigHandler.mossClump_enabled = enabled;
            ConfigHandler.paleMossClump_enabled = enabled;
            ConfigHandler.dust_enabled = enabled;
            ConfigHandler.block_enabled = enabled;
            ConfigHandler.underwaterBubbles_onPlace = enabled;
            ConfigHandler.campfireSpark_enabled = enabled;
            ConfigHandler.fireSpark_enabled = enabled;
            ConfigHandler.anvilUseSparks_enabled = enabled;
            ConfigHandler.grindstoneUseSparks_enabled = enabled;
            ConfigHandler.minecart_enabled = enabled;
            ConfigHandler.blaze_spawnOnHurt = enabled;
            ConfigHandler.tintedWaterSplash_onPlace = enabled;
            ConfigHandler.lavaSplash_onPlace = enabled;
            ConfigHandler.genericSplash_onPlace = enabled;
            ConfigHandler.flintAndSteelSpark_onUse = enabled;
            ConfigHandler.fireCharge_onUse = enabled;
            ConfigHandler.axeStrip_onUse = enabled;
            ConfigHandler.hoeTill_onUse = enabled;
            ConfigHandler.shovelFlatten_onUse = enabled;

            ConfigHandler.maxUnderwaterBubbles_onBreak = scaled(6, scale, enabled);
            ConfigHandler.maxSnowflakes_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxSnowflakes_onBreak = scaled(3, scale, enabled);
            ConfigHandler.maxCherryPetals_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxCherryPetals_onBreak = scaled(1, scale, enabled);
            ConfigHandler.maxAzaleaLeaves_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxAzaleaLeaves_onBreak = scaled(1, scale, enabled);
            ConfigHandler.maxFloweringAzaleaLeaves_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxFloweringAzaleaLeaves_onBreak = scaled(1, scale, enabled);
            ConfigHandler.maxTintedLeaves_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxTintedLeaves_onBreak = scaled(1, scale, enabled);
            ConfigHandler.maxGrassBlade_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxGrassBlade_onBreak = scaled(4, scale, enabled);
            ConfigHandler.maxHeavyGrassBlade_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxHeavyGrassBlade_onBreak = scaled(4, scale, enabled);
            ConfigHandler.maxMossClump_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxMossClump_onBreak = scaled(3, scale, enabled);
            ConfigHandler.maxPaleMossClump_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxPaleMossClump_onBreak = scaled(3, scale, enabled);
            ConfigHandler.maxDust_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxDust_onBreak = scaled(3, scale, enabled);
            ConfigHandler.maxBlock_onPlace = scaled(2, scale, enabled);
            ConfigHandler.maxBlock_onBreak = scaled(2, scale, enabled);
            ConfigHandler.maxUnderwaterBubbles_onPlace = scaled(12, scale, enabled);
            ConfigHandler.maxAnvilUseSparks_onUse = scaled(18, scale, enabled);
            ConfigHandler.maxGrindstoneUseSparks_onUse = scaled(12, scale, enabled);
            ConfigHandler.blaze_amountToSpawnOnHurt = scaled(6, scale, enabled);
            ConfigHandler.maxTintedWaterSplash_onPlace = scaled(12, scale, enabled);
            ConfigHandler.maxLavaSplash_onPlace = scaled(7, scale, enabled);
            ConfigHandler.maxGenericSplash_onPlace = scaled(10, scale, enabled);
            ConfigHandler.flintAndSteelSpark_intensity = scaled(5, scale, enabled);
            ConfigHandler.maxFlintAndSteelSpark_onUse = scaled(12, scale, enabled);
            ConfigHandler.fireCharge_intensity = scaled(5, scale, enabled);
            ConfigHandler.maxFireCharge_onUse = scaled(12, scale, enabled);
            ConfigHandler.maxAxeStrip_onUse = scaled(12, scale, enabled);
            ConfigHandler.maxHoeTill_onUse = scaled(12, scale, enabled);
            ConfigHandler.maxShovelFlatten_onUse = scaled(12, scale, enabled);

            ConfigHandler.save();
            ConfigHandler.load();
        }

        private static void applyParticleRain(ParticleAmountPreset preset) {
            switch (preset) {
                case OFF -> {
                    ConfigManager.config.perf.maxParticleAmount = 100;
                    ConfigManager.config.perf.particleDensity = 0;
                    ConfigManager.config.perf.particleStormDensity = 0;
                    ConfigManager.config.perf.particleDistance = 4;
                    ConfigManager.config.perf.surfaceRange = 30;
                    ConfigManager.config.ripple.opacity = 0.0F;
                    ConfigManager.config.streak.opacity = 0.0F;
                    ConfigManager.config.mist.opacity = 0.0F;
                }
                case LESS -> {
                    ConfigManager.config.perf.maxParticleAmount = 600;
                    ConfigManager.config.perf.particleDensity = 40;
                    ConfigManager.config.perf.particleStormDensity = 80;
                    ConfigManager.config.perf.particleDistance = 10;
                    ConfigManager.config.perf.surfaceRange = 60;
                    ConfigManager.config.ripple.opacity = 0.45F;
                    ConfigManager.config.streak.opacity = 0.55F;
                    ConfigManager.config.mist.opacity = 0.45F;
                }
                case STANDARD -> {
                    ConfigManager.config.perf.maxParticleAmount = 1500;
                    ConfigManager.config.perf.particleDensity = 100;
                    ConfigManager.config.perf.particleStormDensity = 200;
                    ConfigManager.config.perf.particleDistance = 16;
                    ConfigManager.config.perf.surfaceRange = 100;
                    ConfigManager.config.ripple.opacity = 0.8F;
                    ConfigManager.config.streak.opacity = 0.9F;
                    ConfigManager.config.mist.opacity = 1.0F;
                }
            }

            ConfigManager.config.updateTransientVariables();
            ConfigManager.save();
            ConfigManager.load();
        }

        private static void applyFallingLeaves(ParticleAmountPreset preset) {
            switch (preset) {
                case OFF -> {
                    FallingLeavesMod.CONFIG.leafSpawnRate.set(1);
                    FallingLeavesMod.CONFIG.coniferLeafSpawnRate.set(1);
                    FallingLeavesMod.CONFIG.maxDecayingLeaves.set(1);
                    FallingLeavesMod.CONFIG.snowSpawnRate.set(1);
                    FallingLeavesMod.CONFIG.maxDecayingSnowParticles.set(1);
                    FallingLeavesMod.CONFIG.disableSnow.set(true);
                }
                case LESS -> {
                    FallingLeavesMod.CONFIG.leafSpawnRate.set(4);
                    FallingLeavesMod.CONFIG.coniferLeafSpawnRate.set(1);
                    FallingLeavesMod.CONFIG.maxDecayingLeaves.set(1);
                    FallingLeavesMod.CONFIG.snowSpawnRate.set(3);
                    FallingLeavesMod.CONFIG.maxDecayingSnowParticles.set(4);
                    FallingLeavesMod.CONFIG.disableSnow.set(false);
                }
                case STANDARD -> {
                    FallingLeavesMod.CONFIG.leafSpawnRate.set(8);
                    FallingLeavesMod.CONFIG.coniferLeafSpawnRate.set(1);
                    FallingLeavesMod.CONFIG.maxDecayingLeaves.set(2);
                    FallingLeavesMod.CONFIG.snowSpawnRate.set(6);
                    FallingLeavesMod.CONFIG.maxDecayingSnowParticles.set(12);
                    FallingLeavesMod.CONFIG.disableSnow.set(false);
                }
            }

            FallingLeavesMod.CONFIG.leafSpawnRate.save();
        }

        private static void applySubtleEffects(ParticleAmountPreset preset) {
            boolean enabled = preset != ParticleAmountPreset.OFF;
            boolean standard = preset == ParticleAmountPreset.STANDARD;

            ModConfigs.GENERAL.enableParticleCulling.accept(true);
            ModConfigs.GENERAL.particleRenderDistance.accept(standard ? 5 : enabled ? 3 : 2);
            ModConfigs.GENERAL.cullParticlesInUnloadedChunks.accept(true);
            ModConfigs.GENERAL.lavaSparkSmoke = enabled;
            ModConfigs.GENERAL.sparksScale.accept(standard ? 1.0F : enabled ? 0.5F : 0.25F);
            ModConfigs.GENERAL.poppingBubbles = enabled;
            ModConfigs.GENERAL.leavesLandOnGround = enabled;
            ModConfigs.GENERAL.leavesLandOnWater.accept(enabled);
            ModConfigs.GENERAL.leavesLandingOnWaterRipples.accept(enabled);
            ModConfigs.GENERAL.fallenLeavesLifeTime.accept(standard ? 40 : enabled ? 25 : 10);
            ModConfigs.GENERAL.rainIncreasesLeavesMovementSpeed = enabled;

            ModConfigs.BLOCKS.anvilBreakParticles = enabled;
            ModConfigs.BLOCKS.anvilUseParticles = enabled;
            ModConfigs.BLOCKS.grindstoneUseParticles = enabled;
            ModConfigs.BLOCKS.smithingTableUseParticles = enabled;
            ModConfigs.BLOCKS.stonecutterUseParticles = enabled;
            ModConfigs.BLOCKS.cauldronUseParticles = enabled;
            ModConfigs.BLOCKS.compostingCompostParticles = enabled;
            ModConfigs.BLOCKS.compostingItemParticles = enabled;
            ModConfigs.BLOCKS.beaconParticlesDensity.accept(standard ? 10 : enabled ? 4 : 0);
            ModConfigs.BLOCKS.respawnAnchorParticles = enabled;
            ModConfigs.BLOCKS.beehiveShearParticles = enabled;
            ModConfigs.BLOCKS.endPortalParticles = enabled;
            ModConfigs.BLOCKS.leavesDecayEffects = enabled;
            ModConfigs.BLOCKS.farmlandDestroyEffects = enabled;
            ModConfigs.BLOCKS.floweringAzaleaPetals = enabled;
            ModConfigs.BLOCKS.sculkBlockSculkDust = enabled;
            ModConfigs.BLOCKS.sculkVeinSculkDust = enabled;
            ModConfigs.BLOCKS.rainWaterRipples.accept(enabled);
            ModConfigs.BLOCKS.rainWaterRipplesDensity.accept(standard ? 0.35F : enabled ? 0.15F : 0.0F);
            ModConfigs.BLOCKS.underwaterBlockBreakBubbles = enabled;
            ModConfigs.BLOCKS.dispenseItemBubbles = enabled;
            ModConfigs.BLOCKS.rainIncreasesLeavesSpawningParticles = enabled;
            ModConfigs.BLOCKS.sparks.candleSparks = enabled;
            ModConfigs.BLOCKS.sparks.furnaceSparks = enabled;
            ModConfigs.BLOCKS.sparks.fireSparks = enabled;
            ModConfigs.BLOCKS.sparks.campfireSparks = enabled;
            ModConfigs.BLOCKS.sparks.torchSparks = enabled;
            ModConfigs.BLOCKS.sparks.lanternSparksDensity.accept(standard ? 5 : enabled ? 2 : 0);
            ModConfigs.BLOCKS.sparks.lavaSparksDensity.accept(standard ? 1.0D : enabled ? 0.35D : 0.0D);
            ModConfigs.BLOCKS.sparks.brewingStandSparks = enabled;
            ModConfigs.BLOCKS.sparks.monsterSpawnerSparks = enabled;
            ModConfigs.BLOCKS.fallingBlocks.whileFallingDust.accept(enabled);
            ModConfigs.BLOCKS.fallingBlocks.onLandDust = enabled;
            ModConfigs.BLOCKS.fallingBlocks.weakSupportDust = enabled;
            ModConfigs.BLOCKS.fallingBlocks.weakSupportDustDensity.accept(standard ? 1 : 0);
            ModConfigs.BLOCKS.updatedSmoke.candleSmoke = enabled;
            ModConfigs.BLOCKS.updatedSmoke.furnaceSmoke = enabled;
            ModConfigs.BLOCKS.updatedSmoke.fireSmoke = enabled;
            ModConfigs.BLOCKS.updatedSmoke.torchSmoke = enabled;
            ModConfigs.BLOCKS.updatedSmoke.campfireDowseSmoke = enabled;
            ModConfigs.BLOCKS.steam.lavaFizzSteam = enabled;
            ModConfigs.BLOCKS.steam.replaceCampfireFoodSmoke = enabled;
            ModConfigs.BLOCKS.steam.spongeDryingOutSteam = enabled;
            ModConfigs.BLOCKS.steam.replaceRainEvaporationSteam = enabled;
            ModConfigs.BLOCKS.steam.lavaCauldronsEvaporateRain = enabled;

            ModConfigs.ENTITIES.allayMagicDensity.accept(standard ? 0.2D : enabled ? 0.1D : 0.0D);
            ModConfigs.ENTITIES.vexMagicDensity.accept(standard ? 0.2D : enabled ? 0.1D : 0.0D);
            ModConfigs.ENTITIES.sheepShearFluff = enabled;
            ModConfigs.ENTITIES.endCrystalParticles = enabled;
            ModConfigs.ENTITIES.minecartSparksDensity.accept(standard ? 0.5F : enabled ? 0.2F : 0.0F);
            ModConfigs.ENTITIES.slimeTrails = enabled;
            ModConfigs.ENTITIES.magmaCubeTrails = enabled;
            ModConfigs.ENTITIES.ironGolemCrackParticles = enabled;
            ModConfigs.ENTITIES.spectralArrowParticles = enabled;
            ModConfigs.ENTITIES.freezingSnowFlakes = enabled;
            ModConfigs.ENTITIES.animalFeedingParticles = enabled;
            ModConfigs.ENTITIES.underwaterEntityPoofBubbles = enabled;
            ModConfigs.ENTITIES.burning.smokeDensity.accept(standard ? 1.0F : enabled ? 0.45F : 0.0F);
            ModConfigs.ENTITIES.burning.flamesDensity.accept(standard ? 1.0F : enabled ? 0.45F : 0.0F);
            ModConfigs.ENTITIES.burning.sparksDensity.accept(standard ? 1.0F : enabled ? 0.35F : 0.0F);
            ModConfigs.ENTITIES.splashes.splashEffects.accept(enabled);
            ModConfigs.ENTITIES.splashes.splashRipples.accept(enabled);
            ModConfigs.ENTITIES.splashes.splashDroplets.accept(enabled);
            ModConfigs.ENTITIES.splashes.waterSplashBubbles.accept(enabled);
            ModConfigs.ENTITIES.splashes.secondarySplash.accept(enabled);
            ModConfigs.ENTITIES.splashes.secondarySplashRipples.accept(enabled);
            ModConfigs.ENTITIES.dustClouds.playerRunning = false;

            ModConfigs.ENVIRONMENT.biomes.biomeParticlesRadius.accept(standard ? 32 : enabled ? 20 : 8);
            ModConfigs.ENVIRONMENT.biomes.mushroomSporeDensity.accept(standard ? 10 : enabled ? 4 : 0);
            ModConfigs.ENVIRONMENT.biomes.pollenDensity.accept(standard ? 50 : enabled ? 18 : 0);
            ModConfigs.ENVIRONMENT.biomes.sculkDustDensity.accept(standard ? 5 : enabled ? 2 : 0);
            ModConfigs.ENVIRONMENT.fireflies.firefliesEnabled.accept(enabled);
            ModConfigs.ENVIRONMENT.fireflies.defaultDensity.accept(standard ? 3 : enabled ? 1 : 0);
            ModConfigs.ENVIRONMENT.fireflies.habitatBiomeDensity.accept(standard ? 3 : enabled ? 1 : 0);
            ModConfigs.ENVIRONMENT.waterfalls.waterfallsEnabled.accept(false);
            ModConfigs.ENVIRONMENT.waterfalls.smallWaterfallsEnabled.accept(false);
            ModConfigs.ENVIRONMENT.waterfalls.mediumWaterfallParticleDensity.accept(0.0F);
            ModConfigs.ENVIRONMENT.waterfalls.forceSpawnMediumWaterfallParticles.accept(false);
            ModConfigs.ENVIRONMENT.waterfalls.largeWaterfallsEnabled.accept(false);
            ModConfigs.ENVIRONMENT.waterfalls.largeWaterfallParticleDensity.accept(0.0F);
            ModConfigs.ENVIRONMENT.waterfalls.forceSpawnLargeWaterfallParticles.accept(false);

            ModConfigs.ITEMS.axeStripParticles.accept(enabled);
            ModConfigs.ITEMS.boneMealUsingParticles = enabled;
            ModConfigs.ITEMS.flintAndSteelParticles = enabled;
            ModConfigs.ITEMS.increasedItemBreakParticles = enabled;
            ModConfigs.ITEMS.fluidBucketUseParticles = enabled;
            ModConfigs.ITEMS.powderSnowBucketUseParticles = enabled;
            ModConfigs.ITEMS.lingeringPotionClouds = enabled;
            ModConfigs.ITEMS.splashPotionClouds = enabled;
            ModConfigs.ITEMS.spawnEggUseParticles = enabled;
            ModConfigs.ITEMS.itemRarity.particlesDisplayType.accept(DisplayType.OFF);
            ModConfigs.ITEMS.itemRarity.useItemBorder.accept(false);
            ModConfigs.ITEMS.itemRarity.particleDensity.accept(0.0D);
            ModConfigs.ITEMS.projectiles.enderPearlTrailDensity.accept(standard ? 0.5F : enabled ? 0.2F : 0.0F);
            ModConfigs.ITEMS.projectiles.xpBottleParticlesDensity.accept(standard ? 10 : enabled ? 4 : 0);
            ModConfigs.ITEMS.projectiles.eggSplatParticles = enabled;
            ModConfigs.ITEMS.projectiles.snowballTrailDensity.accept(standard ? 0.5D : enabled ? 0.2D : 0.0D);
            ModConfigs.ITEMS.projectiles.snowballPoofsHaveSnowflakes = enabled;

            saveSubtleConfigs();
        }

        private static int scaled(int standard, double scale, boolean enabled) {
            if (!enabled) {
                return Math.max(1, Math.min(standard, 1));
            }

            return Math.max(1, (int) Math.round(standard * scale));
        }

        private static void saveSubtleConfigs() {
            ModConfigs.GENERAL.save();
            ModConfigs.BLOCKS.save();
            ModConfigs.ENTITIES.save();
            ModConfigs.ENVIRONMENT.save();
            ModConfigs.ITEMS.save();

            ModConfigs.GENERAL.onUpdateClient();
            ModConfigs.BLOCKS.onUpdateClient();
            ModConfigs.ENTITIES.onUpdateClient();
            ModConfigs.ENVIRONMENT.onUpdateClient();
            ModConfigs.ITEMS.onUpdateClient();
        }
    }

    private static final class AutoHudOptions {
        private boolean dynamicHud;

        private AutoHudOptions(boolean dynamicHud) {
            this.dynamicHud = dynamicHud;
        }
    }

    private static final class AutoThirdPersonOptions {
        private boolean enabled;
        private boolean combatEnabled;

        private AutoThirdPersonOptions(boolean enabled, boolean combatEnabled) {
            this.enabled = enabled;
            this.combatEnabled = combatEnabled;
        }
    }

    private static final class SmoothCameraOptions {
        private boolean enabled;
        private int baseSensitivityPercent;

        private SmoothCameraOptions(boolean enabled, int baseSensitivityPercent) {
            this.enabled = enabled;
            this.baseSensitivityPercent = baseSensitivityPercent;
        }
    }

    private static final class HandycamOptions {
        private CameraShakePreset preset;

        private HandycamOptions(CameraShakePreset preset) {
            this.preset = preset;
        }
    }

    private static final class ParticlePresetOptions {
        private ParticleAmountPreset preset;

        private ParticlePresetOptions(ParticleAmountPreset preset) {
            this.preset = preset;
        }
    }

    private enum CameraShakePreset {
        OFF,
        LESS,
        STANDARD
    }

    private enum ParticleAmountPreset {
        OFF,
        LESS,
        STANDARD
    }
}
