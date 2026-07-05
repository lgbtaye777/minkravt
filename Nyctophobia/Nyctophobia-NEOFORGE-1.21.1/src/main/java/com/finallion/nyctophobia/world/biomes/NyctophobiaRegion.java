package com.finallion.nyctophobia.world.biomes;

import com.finallion.nyctophobia.config.GraveyardConfig;
import com.finallion.nyctophobia.init.TGBiomes;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class NyctophobiaRegion extends Region {
    private static final Climate.Parameter FULL_RANGE = Climate.Parameter.span(-1.0F, 1.0F);
    private static final Climate.Parameter LAND = Climate.Parameter.span(-0.11F, 1.0F);
    private static final Climate.Parameter INLAND = Climate.Parameter.span(0.03F, 1.0F);
    private static final Climate.Parameter LOW_TO_MID_EROSION = Climate.Parameter.span(-1.0F, 0.45F);
    private static final Climate.Parameter MID_TO_HIGH_EROSION = Climate.Parameter.span(0.05F, 1.0F);

    public NyctophobiaRegion(ResourceLocation name, int overworldWeight) {
        super(name, RegionType.OVERWORLD, overworldWeight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        if (GraveyardConfig.COMMON.enableHauntedForest.get()) {
            addSurfaceBiome(
                    mapper,
                    Climate.Parameter.span(0.0F, 0.75F),
                    Climate.Parameter.span(0.35F, 1.0F),
                    INLAND,
                    LOW_TO_MID_EROSION,
                    FULL_RANGE,
                    TGBiomes.HAUNTED_FOREST_KEY);
        }

        if (GraveyardConfig.COMMON.enableErodedHauntedForest.get()) {
            addSurfaceBiome(
                    mapper,
                    Climate.Parameter.span(-0.15F, 0.65F),
                    Climate.Parameter.span(0.2F, 0.9F),
                    INLAND,
                    MID_TO_HIGH_EROSION,
                    Climate.Parameter.span(-0.4F, 1.0F),
                    TGBiomes.ERODED_HAUNTED_FOREST_KEY);
        }

        if (GraveyardConfig.COMMON.enableHauntedLakes.get()) {
            addSurfaceBiome(
                    mapper,
                    Climate.Parameter.span(0.25F, 1.0F),
                    Climate.Parameter.span(0.7F, 1.0F),
                    LAND,
                    MID_TO_HIGH_EROSION,
                    FULL_RANGE,
                    TGBiomes.HAUNTED_LAKES_KEY);
        }

        if (GraveyardConfig.COMMON.enableDeepDarkForest.get()) {
            addSurfaceBiome(
                    mapper,
                    Climate.Parameter.span(0.1F, 0.8F),
                    Climate.Parameter.span(0.6F, 1.0F),
                    INLAND,
                    LOW_TO_MID_EROSION,
                    FULL_RANGE,
                    TGBiomes.DEEP_DARK_FOREST_KEY);
        }
    }

    private static void addSurfaceBiome(
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper,
            Climate.Parameter temperature,
            Climate.Parameter humidity,
            Climate.Parameter continentalness,
            Climate.Parameter erosion,
            Climate.Parameter weirdness,
            ResourceKey<Biome> biome
    ) {
        addBiome(mapper, temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, biome);
        addBiome(mapper, temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, biome);
    }

    private static void addBiome(
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper,
            Climate.Parameter temperature,
            Climate.Parameter humidity,
            Climate.Parameter continentalness,
            Climate.Parameter erosion,
            Climate.Parameter depth,
            Climate.Parameter weirdness,
            ResourceKey<Biome> biome
    ) {
        mapper.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, depth, weirdness, 0.0F), biome));
    }
}
