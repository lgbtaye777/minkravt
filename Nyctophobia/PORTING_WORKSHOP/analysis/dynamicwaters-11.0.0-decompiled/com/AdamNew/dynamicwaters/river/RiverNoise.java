package com.AdamNew.dynamicwaters.river;

import com.AdamNew.dynamicwaters.noise.Noise2D;
import com.AdamNew.dynamicwaters.noise.Noise3D;
import net.minecraft.util.Mth;

public final class RiverNoise {
   public static final int SEA_LEVEL_Y = 62;

   public static RiverNoiseSampler wide(final long seed) {
      return new RiverNoiseSampler() {
         final Noise2D baseNoise = new Noise2D(seed).octaves(4).spread(0.05F).scaled(-2.5F, 1.5F);
         final Noise2D distNoise = new Noise2D(seed + 71892341L).octaves(4).spread(0.05F).scaled(-0.15F, 0.15F);
         double height;

         @Override
         public double setColumnAndSampleHeight(RiverInfo info, int x, int z, double heightIn, double caveWeight) {
            double distFac = info.normDistSq() * 0.8F + this.distNoise.noise((double)x, (double)z);
            double riverHeight = 58.0 + distFac * 7.0 + this.baseNoise.noise((double)x, (double)z);
            return this.height = Math.min(riverHeight, heightIn);
         }

         @Override
         public double noise(int y, double noiseIn) {
            return (double)y > this.height ? 0.0 : noiseIn;
         }
      };
   }

   public static RiverNoiseSampler canyon(final long seed) {
      return new RiverNoiseSampler() {
         final Noise2D baseNoise = new Noise2D(seed).octaves(4).spread(0.05F).scaled(-7.0F, 3.0F);
         final Noise2D distNoise = new Noise2D(seed + 971823749132L).octaves(4).spread(0.05F).scaled(-0.3F, 0.2F);
         final Noise2D lowFreqCliffNoise = new Noise2D(seed + 7189234132L).spread(7.0E-4F).clamped(0.0F, 1.0F);
         double height;

         @Override
         public double setColumnAndSampleHeight(RiverInfo info, int x, int z, double heightIn, double caveWeight) {
            double distFac = info.normDistSq() * 1.3 + this.distNoise.noise((double)x, (double)z);
            double adjDistFac = distFac > 0.6 ? distFac * 0.4 + 0.8 : distFac;
            double riverHeight = 55.0
               + Mth.m_14139_(this.lowFreqCliffNoise.noise((double)x, (double)z), distFac, adjDistFac) * 16.0
               + this.baseNoise.noise((double)x, (double)z);
            return this.height = Math.min(riverHeight, heightIn);
         }

         @Override
         public double noise(int y, double noiseIn) {
            return (double)y > this.height ? 0.0 : noiseIn;
         }
      };
   }

   public static RiverNoiseSampler tallCanyon(final long seed) {
      return new RiverNoiseSampler() {
         final Noise2D baseNoise = new Noise2D(seed).octaves(4).spread(0.05F).scaled(-7.0F, 3.0F);
         final Noise2D distNoise = new Noise2D(seed + 971823749132L).octaves(4).spread(0.05F).scaled(-0.3F, 0.2F);
         final Noise3D cliffNoise = new Noise3D(seed).octaves(2).spread(0.1F).scaled(0.0F, 3.0F);
         private double distFac;
         private int x;
         private int z;

         @Override
         public double setColumnAndSampleHeight(RiverInfo info, int x, int z, double heightIn, double caveWeight) {
            double distFac = info.normDistSq() * 1.3 + this.distNoise.noise((double)x, (double)z);
            double adjDistFac = distFac > 0.32 ? distFac * 0.2 + 1.6 : distFac;
            double riverHeight = 55.0 + adjDistFac * 16.0 + this.baseNoise.noise((double)x, (double)z);
            this.distFac = Math.max(0.0, distFac * 0.7);
            this.x = x;
            this.z = z;
            return Math.min(riverHeight, heightIn);
         }

         @Override
         public double noise(int y, double noiseIn) {
            return Mth.m_14085_(this.rawNoise(y), noiseIn, this.distFac);
         }

         private double rawNoise(int y) {
            if (y > 97) {
               return 0.0;
            } else if (y > 82) {
               double easing = (double)(1.0F - (float)(y - 62 - 20) / 15.0F);
               return easing * this.cliffNoise.noise((double)this.x, (double)y, (double)this.z);
            } else if (y > 62) {
               return this.cliffNoise.noise((double)this.x, (double)y, (double)this.z);
            } else if (y > 54) {
               double easing = (double)(y - 62 + 8) / 8.0;
               return easing * this.cliffNoise.noise((double)this.x, (double)y, (double)this.z);
            } else {
               return 0.0;
            }
         }
      };
   }

   public static RiverNoiseSampler cave(final long seed) {
      return new RiverNoiseSampler() {
         final Noise2D carvingCenterNoise = new Noise2D(seed).octaves(2).spread(0.02F).scaled(59.0F, 65.0F);
         final Noise2D carvingHeightNoise = new Noise2D(seed + 1197823749123L).octaves(4).spread(0.15F).scaled(8.0F, 14.0F);
         double weight;
         double height;
         double carvingHeight;
         double carvingCenter;

         @Override
         public double setColumnAndSampleHeight(RiverInfo info, int x, int z, double heightIn, double caveWeight) {
            this.weight = Mth.m_14008_(info.normDistSq() * 1.3 - 0.1, 0.0, 1.0);
            this.height = heightIn;
            this.carvingHeight = this.carvingHeightNoise.noise((double)x, (double)z);
            this.carvingCenter = this.carvingCenterNoise.noise((double)x, (double)z);
            double minHeight = this.carvingCenter - this.carvingHeight;
            double maxHeight = this.carvingCenter + this.carvingHeight;
            if (caveWeight > 0.75) {
               return heightIn;
            } else if (caveWeight > 0.25) {
               double canyonMaxHeight = Math.min(55.0 + info.normDistSq() * 1.3 * 16.0, heightIn);
               double interiorHeight = caveWeight > 0.5
                  ? Mth.m_144914_(caveWeight, 0.5, 0.75, Math.min(maxHeight, heightIn), heightIn)
                  : Math.min(heightIn, Mth.m_144914_(caveWeight, 0.25, 0.5, canyonMaxHeight, minHeight));
               double exteriorHeight = caveWeight > 0.5 ? Mth.m_144914_(caveWeight, 0.5, 0.75, Math.min(canyonMaxHeight, heightIn), heightIn) : canyonMaxHeight;
               return this.height = Mth.m_14139_(this.weight, interiorHeight, exteriorHeight);
            } else {
               return heightIn;
            }
         }

         @Override
         public double noise(int y, double noiseIn) {
            double distance = Math.abs((double)y - this.carvingCenter) / this.carvingHeight;
            double noise = Math.max(1.0 - distance * distance, 0.0);
            return Mth.m_14139_(this.weight, noise, noiseIn);
         }
      };
   }
}
