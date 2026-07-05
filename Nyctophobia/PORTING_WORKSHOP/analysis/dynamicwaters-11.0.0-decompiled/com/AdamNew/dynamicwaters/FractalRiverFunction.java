package com.AdamNew.dynamicwaters;

import com.mojang.serialization.Codec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public record FractalRiverFunction() implements DensityFunction {
   public static final Codec<FractalRiverFunction> CODEC = Codec.unit(FractalRiverFunction::new);

   public double m_207386_(FunctionContext context) {
      return HydrologyManager.getRiverCarve((double)context.m_207115_(), (double)context.m_207114_(), (double)context.m_207113_());
   }

   public void m_207362_(double[] array, ContextProvider provider) {
      provider.m_207207_(array, this);
   }

   public DensityFunction m_207456_(Visitor visitor) {
      return visitor.m_214017_(this);
   }

   public double m_207402_() {
      return -1.0;
   }

   public double m_207401_() {
      return 1.0;
   }

   public KeyDispatchDataCodec<? extends DensityFunction> m_214023_() {
      return KeyDispatchDataCodec.m_216236_(CODEC);
   }
}
