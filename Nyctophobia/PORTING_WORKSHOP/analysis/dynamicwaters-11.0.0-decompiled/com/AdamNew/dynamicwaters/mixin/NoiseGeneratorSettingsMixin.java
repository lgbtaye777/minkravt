package com.AdamNew.dynamicwaters.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import net.minecraft.world.level.levelgen.DensityFunctions.HolderHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({NoiseGeneratorSettings.class})
public class NoiseGeneratorSettingsMixin {
   @Inject(
      method = {"noiseRouter"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void dynamicwaters$forceRidges(CallbackInfoReturnable<NoiseRouter> cir) {
      NoiseRouter original = (NoiseRouter)cir.getReturnValue();
      Visitor riverFlattener = new Visitor() {
         public DensityFunction m_214017_(DensityFunction fn) {
            if (fn instanceof HolderHolder holder && holder.f_208636_().m_203543_().isPresent()) {
               String path = ((ResourceKey)holder.f_208636_().m_203543_().get()).m_135782_().m_135815_();
               if (path.equals("overworld/ridges") || path.endsWith("/ridges") || path.endsWith("ridges_folded")) {
                  return NoiseGeneratorSettingsMixin.this.dynamicwaters$flattenRidges(fn);
               }
            }

            return fn;
         }
      };
      DensityFunction newRidges = this.dynamicwaters$flattenRidges(original.f_209389_());
      DensityFunction newInitialDensity = original.f_209390_().m_207456_(riverFlattener);
      DensityFunction newFinalDensity = original.f_209391_().m_207456_(riverFlattener);
      NoiseRouter newRouter = new NoiseRouter(
         original.f_209378_().m_207456_(riverFlattener),
         original.f_209379_(),
         original.f_209380_(),
         original.f_209381_(),
         original.f_209384_(),
         original.f_224392_(),
         original.f_209386_(),
         original.f_209387_(),
         original.f_209388_(),
         newRidges,
         newInitialDensity,
         newFinalDensity,
         original.f_209392_(),
         original.f_209393_(),
         original.f_209394_()
      );
      cir.setReturnValue(newRouter);
   }

   private DensityFunction dynamicwaters$flattenRidges(DensityFunction originalRidges) {
      DensityFunction arg2 = DensityFunctions.m_208287_(originalRidges, -1000000.0, 0.0, DensityFunctions.m_208264_(-1.0), DensityFunctions.m_208264_(1.0));
      DensityFunction whenInRange = DensityFunctions.m_208363_(DensityFunctions.m_208264_(0.1), arg2);
      return DensityFunctions.m_208287_(originalRidges, -0.15, 0.15, whenInRange, originalRidges);
   }
}
