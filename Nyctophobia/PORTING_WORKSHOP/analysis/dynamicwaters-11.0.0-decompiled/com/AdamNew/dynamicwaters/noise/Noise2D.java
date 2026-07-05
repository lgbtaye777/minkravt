package com.AdamNew.dynamicwaters.noise;

import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class Noise2D {
   private final SimplexNoise noise;
   private float spread = 1.0F;
   private float scaleMin = -1.0F;
   private float scaleMax = 1.0F;
   private int octaves = 1;

   public Noise2D(long seed) {
      this.noise = new SimplexNoise(new XoroshiroRandomSource(seed));
   }

   public Noise2D spread(float s) {
      this.spread = s;
      return this;
   }

   public Noise2D scaled(float min, float max) {
      this.scaleMin = min;
      this.scaleMax = max;
      return this;
   }

   public Noise2D octaves(int o) {
      this.octaves = o;
      return this;
   }

   public Noise2D clamped(float min, float max) {
      return this.scaled(min, max);
   }

   public double noise(double x, double z) {
      double val = this.noise.m_75464_(x * (double)this.spread, z * (double)this.spread);
      return (double)this.scaleMin + (val + 1.0) / 2.0 * (double)(this.scaleMax - this.scaleMin);
   }
}
