package com.AdamNew.dynamicwaters.river;

import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;

public enum RiverBlendType {
   NONE(seed -> RiverNoiseSampler.NONE),
   WIDE(RiverNoise::wide),
   CANYON(RiverNoise::canyon),
   TALL_CANYON(RiverNoise::tallCanyon),
   CAVE(RiverNoise::cave);

   public static final RiverBlendType[] ALL = values();
   public static final int SIZE = ALL.length;
   private final Long2ObjectFunction<RiverNoiseSampler> factory;

   private RiverBlendType(Long2ObjectFunction<RiverNoiseSampler> factory) {
      this.factory = factory;
   }

   public RiverNoiseSampler createNoiseSampler(long seed) {
      return (RiverNoiseSampler)this.factory.apply(seed);
   }
}
