package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntity.class})
public class ItemEntityMixin {
   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void dynamicwaters$slowDownInWater(CallbackInfo ci) {
      ItemEntity item = (ItemEntity)this;
      if (item.m_20069_()) {
         Vec3 flow = HydrologyManager.getRiverFlow(item.m_20185_(), (int)item.m_20186_(), item.m_20189_(), item.m_9236_());
         if (!flow.equals(Vec3.f_82478_)) {
            double mult = (Double)Config.ITEM_SPEED.get();
            Vec3 delta = item.m_20184_();
            item.m_20334_(flow.f_82479_ * mult * 0.2, delta.f_82480_, flow.f_82481_ * mult * 0.2);
         }
      }
   }
}
