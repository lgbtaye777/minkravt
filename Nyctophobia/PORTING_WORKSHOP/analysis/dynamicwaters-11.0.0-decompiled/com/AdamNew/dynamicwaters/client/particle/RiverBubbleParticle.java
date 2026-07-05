package com.AdamNew.dynamicwaters.client.particle;

import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

public class RiverBubbleParticle extends TextureSheetParticle {
   public RiverBubbleParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
      super(level, x, y, z);
      this.m_107250_(0.02F, 0.02F);
      this.f_107663_ = this.f_107663_ * (this.f_107223_.m_188501_() * 0.4F + 0.3F);
      this.f_107215_ = vx;
      this.f_107216_ = vy * 0.2;
      this.f_107217_ = vz;
      this.f_107225_ = 100 + this.f_107223_.m_188503_(60);
      this.f_107226_ = -0.004F;
      this.f_172258_ = 0.98F;
   }

   public void m_5989_() {
      this.f_107209_ = this.f_107212_;
      this.f_107210_ = this.f_107213_;
      this.f_107211_ = this.f_107214_;
      if (this.f_107225_-- <= 0) {
         this.m_107274_();
         this.f_107208_.m_7106_(ParticleTypes.f_123772_, this.f_107212_, this.f_107213_, this.f_107214_, 0.0, 0.0, 0.0);
      } else if (this.f_107208_.m_8055_(BlockPos.m_274561_(this.f_107212_, this.f_107213_ + 0.1, this.f_107214_)).m_60795_()) {
         this.m_107274_();
         this.f_107208_.m_7106_(ParticleTypes.f_123772_, this.f_107212_, this.f_107213_, this.f_107214_, 0.0, 0.0, 0.0);
      } else {
         Vec3 flow = HydrologyManager.getRiverFlow(this.f_107212_, (int)this.f_107213_, this.f_107214_, this.f_107208_);
         if (flow.m_82556_() > 0.001) {
            this.f_107215_ = this.f_107215_ * 0.8 + flow.f_82479_ * 0.04;
            this.f_107217_ = this.f_107217_ * 0.8 + flow.f_82481_ * 0.04;
         }

         this.m_6257_(this.f_107215_, this.f_107216_, this.f_107217_);
         this.f_107216_ = this.f_107216_ - (double)this.f_107226_;
         this.f_107216_ *= 0.9;
      }
   }

   public ParticleRenderType m_7556_() {
      return ParticleRenderType.f_107430_;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet sprite) {
         this.sprite = sprite;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
         RiverBubbleParticle particle = new RiverBubbleParticle(level, x, y, z, vx, vy, vz);
         particle.m_108335_(this.sprite);
         return particle;
      }
   }
}
