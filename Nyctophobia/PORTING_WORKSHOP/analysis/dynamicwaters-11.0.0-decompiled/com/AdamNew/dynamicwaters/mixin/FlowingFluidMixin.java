package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.EntityPhysicsContext;
import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({FlowingFluid.class})
public class FlowingFluidMixin {
   @Inject(
      method = {"getFlow"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void dynamicwaters_getFlow(BlockGetter level, BlockPos pos, FluidState state, CallbackInfoReturnable<Vec3> cir) {
      boolean foundOcean = false;
      if (level instanceof LevelReader levelReader) {
         for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
               BlockPos neighborPos = pos.m_7918_(dx, 0, dz);
               if (HydrologyManager.isOceanAt(levelReader, neighborPos)) {
                  foundOcean = true;
                  break;
               }
            }

            if (foundOcean) {
               break;
            }
         }
      } else {
         try {
            if (FMLEnvironment.dist.isClient()) {
               Object result = Class.forName("com.AdamNew.dynamicwaters.client.ClientOceanChecker")
                  .getMethod("isOceanAtClient", BlockPos.class)
                  .invoke(null, pos);
               if (result instanceof Boolean && (Boolean)result) {
                  foundOcean = true;
               }
            }
         } catch (Throwable var11) {
         }
      }

      if (foundOcean) {
         cir.setReturnValue(Vec3.f_82478_);
      } else {
         Vec3 riverFlow = HydrologyManager.getRiverFlow((double)pos.m_123341_(), pos.m_123342_(), (double)pos.m_123343_(), level instanceof Level l ? l : null);
         if (!riverFlow.equals(Vec3.f_82478_)) {
            boolean isPhysics = level instanceof Level;
            if (isPhysics) {
               Entity ctxEntity = EntityPhysicsContext.get();
               if (ctxEntity != null) {
                  double mult = Config.getFlowMultiplierForEntity(ctxEntity);
                  cir.setReturnValue(riverFlow.m_82490_(mult));
               } else {
                  cir.setReturnValue(riverFlow);
               }
            } else if ((Boolean)Config.ENABLE_RIVER_VISUAL_FLOW.get()) {
               cir.setReturnValue(riverFlow);
            }
         }
      }
   }
}
