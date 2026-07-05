package com.finallion.nyctophobia.util;

import com.finallion.nyctophobia.Nyctophobia;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class TGTags {
    public static final TagKey<Block> DEAD_CORAL_BLOCKS = blockTag("dead_coral_blocks");
    public static final TagKey<Block> DEAD_CORAL_PLANTS = blockTag("dead_coral_plants");
    public static final TagKey<Block> DEAD_CORALS = blockTag("dead_corals");
    public static final TagKey<Block> DEAD_WALL_CORALS = blockTag("dead_wall_corals");

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, Nyctophobia.location(name));
    }
}
