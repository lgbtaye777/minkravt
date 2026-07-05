package com.finallion.nyctophobia.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CommonConfig {
    public final ModConfigSpec.IntValue nyctophobiaBiomeWeight;

    public final ModConfigSpec.BooleanValue enableHauntedForest;
    public final ModConfigSpec.BooleanValue enableHauntedLakes;
    public final ModConfigSpec.BooleanValue enableErodedHauntedForest;
    public final ModConfigSpec.BooleanValue enableDeepDarkForest;

    public CommonConfig(ModConfigSpec.Builder builder) {
        builder.push("Biome Generation");
        this.nyctophobiaBiomeWeight = builder
                .comment("TerraBlender weight for additional Nyctophobia overworld biomes.")
                .defineInRange("nyctophobiaBiomeWeight", 2, 0, 100);

        this.enableHauntedForest = builder.define("haunted_forest.generate", true);
        this.enableHauntedLakes = builder.define("haunted_lakes.generate", true);
        this.enableErodedHauntedForest = builder.define("eroded_haunted_forest.generate", true);
        this.enableDeepDarkForest = builder.define("deep_dark_forest.generate", true);
        builder.pop();
    }
}
