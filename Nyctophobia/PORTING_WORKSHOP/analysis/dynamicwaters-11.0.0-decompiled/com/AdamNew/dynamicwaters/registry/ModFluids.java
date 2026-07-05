package com.AdamNew.dynamicwaters.registry;

import com.AdamNew.dynamicwaters.fluid.RiverWaterFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModFluids {
   public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, "dynamicwaters");
   public static final RegistryObject<Fluid> RIVER_WATER = FLUIDS.register("river_water", RiverWaterFluid::new);
}
