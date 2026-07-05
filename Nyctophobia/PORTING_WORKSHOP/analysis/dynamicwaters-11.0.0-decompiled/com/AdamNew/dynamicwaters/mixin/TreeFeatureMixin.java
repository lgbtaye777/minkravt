package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({TreeFeature.class})
public class TreeFeatureMixin {
   @Inject(
      method = {"place"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void dynamicwaters$blockTreesInRivers(FeaturePlaceContext<TreeConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
      BlockPos origin = context.m_159777_();
      double x = (double)origin.m_123341_();
      double z = (double)origin.m_123343_();
      HydrologyManager.RiverContext riverCtx = HydrologyManager.evaluateRiverContext(x, z);
      if (riverCtx.bestFractal != null && riverCtx.distance < riverCtx.width + 2.0 && origin.m_123342_() < HydrologyManager.getSeaLevel() + 15) {
         cir.setReturnValue(false);
      } else {
         HydrologyManager.MountainRiverContext mountainCtx = HydrologyManager.evaluateMountainRiverContext(x, z, null, null, null, true);
         if (mountainCtx.bestPath != null && mountainCtx.distance < mountainCtx.width + 2.0 && origin.m_123342_() < mountainCtx.bestY + 15) {
            cir.setReturnValue(false);
         }
      }
   }
}
