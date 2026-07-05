package com.AdamNew.dynamicwaters.registry;

import com.AdamNew.dynamicwaters.block.RiverWaterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "dynamicwaters");
   public static final RegistryObject<Block> RIVER_WATER = BLOCKS.register(
      "river_water", () -> new RiverWaterBlock(() -> (FlowingFluid)ModFluids.RIVER_WATER.get(), Properties.m_60926_(Blocks.f_49990_))
   );
}
