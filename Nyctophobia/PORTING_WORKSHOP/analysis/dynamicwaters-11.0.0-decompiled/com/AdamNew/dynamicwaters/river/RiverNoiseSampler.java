package com.AdamNew.dynamicwaters.river;

public interface RiverNoiseSampler {
   RiverNoiseSampler NONE = new RiverNoiseSampler() {
   };

   default double setColumnAndSampleHeight(RiverInfo info, int x, int z, double heightIn, double caveWeight) {
      return heightIn;
   }

   default double noise(int y, double noiseIn) {
      return noiseIn;
   }
}
