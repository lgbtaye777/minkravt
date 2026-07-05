package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.EntityPhysicsContext;
import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class EntityMixin {
   @Inject(
      method = {"updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z"},
      at = {@At("HEAD")}
   )
   private void dynamicwaters$captureContextHead(TagKey<Fluid> fluidTag, double motionScale, CallbackInfoReturnable<Boolean> cir) {
      EntityPhysicsContext.set((Entity)this);
   }

   @Inject(
      method = {"updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z"},
      at = {@At("RETURN")}
   )
   private void dynamicwaters$captureContextReturn(TagKey<Fluid> fluidTag, double motionScale, CallbackInfoReturnable<Boolean> cir) {
      EntityPhysicsContext.clear();
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void dynamicwaters$pushVehiclesAndPhysics(CallbackInfo ci) {
      Entity entity = (Entity)this;
      if (!entity.m_9236_().m_5776_()) {
         if (entity.m_20069_()) {
            boolean isBoat = entity instanceof Boat;
            String className = entity.getClass().getName().toLowerCase();
            boolean isPhysicsObj = className.contains("physics")
               || className.contains("ship")
               || className.contains("valkyrien")
               || className.contains("eureka")
               || className.contains("vs2");
            if (isBoat || isPhysicsObj) {
               Vec3 flow = HydrologyManager.getRiverFlow(entity.m_20185_(), (int)entity.m_20186_(), entity.m_20189_(), entity.m_9236_());
               if (!flow.equals(Vec3.f_82478_)) {
                  double mult = Config.getFlowMultiplierForEntity(entity);
                  entity.m_20256_(entity.m_20184_().m_82549_(flow.m_82490_(mult * 0.05)));
               }
            }
         }
      }
   }
}
