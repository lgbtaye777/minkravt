package com.finallion.nyctophobia.init;

import com.finallion.nyctophobia.Nyctophobia;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public class TGBiomes {
    public static final ResourceKey<Biome> ERODED_HAUNTED_FOREST_KEY = key("eroded_haunted_forest");
    public static final ResourceKey<Biome> HAUNTED_LAKES_KEY = key("haunted_lakes");
    public static final ResourceKey<Biome> HAUNTED_FOREST_KEY = key("haunted_forest");
    public static final ResourceKey<Biome> DEEP_DARK_FOREST_KEY = key("deep_dark_forest");

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, Nyctophobia.location(name));
    }
}
