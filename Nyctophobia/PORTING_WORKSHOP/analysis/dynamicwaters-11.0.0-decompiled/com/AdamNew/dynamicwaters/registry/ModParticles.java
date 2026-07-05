package com.AdamNew.dynamicwaters.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.f_256890_, "dynamicwaters");
   public static final RegistryObject<SimpleParticleType> RIVER_BUBBLE = PARTICLE_TYPES.register("river_bubble", () -> new SimpleParticleType(false));
}
