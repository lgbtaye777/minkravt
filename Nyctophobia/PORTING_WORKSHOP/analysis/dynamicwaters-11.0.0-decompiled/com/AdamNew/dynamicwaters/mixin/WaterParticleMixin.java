package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.HydrologyManager;
import com.AdamNew.dynamicwaters.registry.ModParticles;
import com.AdamNew.dynamicwaters.registry.ModSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Block.class})
public class WaterParticleMixin {
   private static long lastRiverSoundTime = 0L;

   @Inject(
      method = {"animateTick", "m_214162_"},
      at = {@At("HEAD")}
   )
   private void dynamicwaters$animateRiverParticles(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
      if (level.f_46443_) {
         if (this instanceof LiquidBlock) {
            if (state.m_60819_().m_76170_() && level.m_8055_(pos.m_7494_()).m_60795_()) {
               Vec3 flow = HydrologyManager.getRiverFlow((double)pos.m_123341_() + 0.5, pos.m_123342_(), (double)pos.m_123343_() + 0.5, level);
               if (flow.m_82556_() > 0.01) {
                  if ((Boolean)Config.ENABLE_RIVER_SOUND.get()) {
                     long currentTime = level.m_46467_();
                     if (currentTime - lastRiverSoundTime > 10L && random.m_188503_(3) == 0) {
                        lastRiverSoundTime = currentTime;
                        float volume = 0.08F + (float)Math.min(0.05, flow.m_82556_() * 0.02);
                        float pitch = 0.3F + random.m_188501_() * 0.05F;
                        level.m_7785_(
                           (double)pos.m_123341_() + 0.5,
                           (double)pos.m_123342_() + 0.5,
                           (double)pos.m_123343_() + 0.5,
                           (SoundEvent)ModSounds.RIVER_FLOW.get(),
                           SoundSource.AMBIENT,
                           volume,
                           pitch,
                           false
                        );
                     }
                  }

                  if ((Boolean)Config.ENABLE_RIVER_PARTICLES.get()) {
                     if (random.m_188503_((Integer)Config.RIVER_PARTICLE_DENSITY.get()) == 0) {
                        int count = 1 + random.m_188503_(2);

                        for (int i = 0; i < count; i++) {
                           double px = (double)pos.m_123341_() + random.m_188500_();
                           double py = (double)pos.m_123342_() + 0.5 + random.m_188500_() * 0.3;
                           double pz = (double)pos.m_123343_() + random.m_188500_();
                           double vx = flow.f_82479_ * 0.15;
                           double vy = 0.01 + random.m_188500_() * 0.02;
                           double vz = flow.f_82481_ * 0.15;
                           if (level instanceof ClientLevel clientLevel) {
                              clientLevel.m_7107_((ParticleOptions)ModParticles.RIVER_BUBBLE.get(), px, py, pz, vx, vy, vz);
                           }
                        }
                     }

                     if (flow.m_82556_() > 1.2 && random.m_188503_(3) == 0 && level instanceof ClientLevel clientLevel) {
                        clientLevel.m_7107_(
                           ParticleTypes.f_123796_,
                           (double)pos.m_123341_() + random.m_188500_(),
                           (double)pos.m_123342_() + 0.9,
                           (double)pos.m_123343_() + random.m_188500_(),
                           flow.f_82479_ * 0.1,
                           0.05,
                           flow.f_82481_ * 0.1
                        );
                     }
                  }
               }
            }
         }
      }
   }
}
