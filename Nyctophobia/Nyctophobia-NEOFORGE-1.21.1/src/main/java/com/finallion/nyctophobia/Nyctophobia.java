package com.finallion.nyctophobia;

import com.finallion.nyctophobia.config.GraveyardConfig;
import com.finallion.nyctophobia.init.TGFeatures;
import com.finallion.nyctophobia.init.TGStructures;
import com.finallion.nyctophobia.init.TGTrunkPlacer;
import com.finallion.nyctophobia.world.biomes.NyctophobiaRegion;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import terrablender.api.Regions;

@Mod(Nyctophobia.MOD_ID)
public class Nyctophobia {
    public static final String MOD_ID = "nyctophobia";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Nyctophobia(IEventBus modEventBus, ModContainer modContainer) {
        TGFeatures.FEATURES.register(modEventBus);
        TGTrunkPlacer.TRUNK_PLACERS.register(modEventBus);
        TGStructures.STRUCTURES.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modContainer.registerConfig(ModConfig.Type.COMMON, GraveyardConfig.COMMON_SPEC);

        LOGGER.info("Nyctophobia NeoForge worldgen port loaded");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> Regions.register(
                new NyctophobiaRegion(location("biome_provider"), GraveyardConfig.COMMON.nyctophobiaBiomeWeight.get())));
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
