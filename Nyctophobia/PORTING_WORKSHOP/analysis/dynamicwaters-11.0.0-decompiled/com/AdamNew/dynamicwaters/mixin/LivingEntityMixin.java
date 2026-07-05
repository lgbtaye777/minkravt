package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntity.class})
public class LivingEntityMixin {
   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void dynamicwaters$pushMobsInRiver(CallbackInfo ci) {
      LivingEntity entity = (LivingEntity)this;
      if (entity.m_20069_()) {
         Vec3 flow = HydrologyManager.getRiverFlow(entity.m_20185_(), (int)entity.m_20186_(), entity.m_20189_(), entity.m_9236_());
         if (!flow.equals(Vec3.f_82478_)) {
            double mult = Config.getFlowMultiplierForEntity(entity);
            if (mult > 0.0) {
               entity.m_20256_(entity.m_20184_().m_82549_(flow.m_82490_(mult * 0.05)));
            }
         }
      }
   }
}
