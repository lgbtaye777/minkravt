package com.AdamNew.dynamicwaters.river;

import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;

public enum Flow implements StringRepresentable {
   EEE("e"),
   NEE("nee"),
   N_E("ne"),
   NNE("nne"),
   NNN("n"),
   NNW("nnw"),
   N_W("nw"),
   NWW("nww"),
   WWW("w"),
   SWW("sww"),
   S_W("sw"),
   SSW("ssw"),
   SSS("s"),
   SSE("sse"),
   S_E("se"),
   SEE("see"),
   ___("none");

   public static final Flow NONE = ___;
   private static final Flow[] VALUES = values();
   private static final int MODULUS = VALUES.length - 1;
   private final String name;
   private final Vec3 vector;

   public static Flow valueOf(int i) {
      return i >= 0 && i < VALUES.length ? VALUES[i] : NONE;
   }

   public static Flow fromAngle(double angle) {
      int ordinal = (int)Math.round(8.0 * (angle / (float) Math.PI));
      if (ordinal < 0) {
         ordinal += MODULUS;
      }

      return VALUES[ordinal];
   }

   public static Flow lerp(Flow flow00, Flow flow01, Flow flow10, Flow flow11, float delta0, float delta1) {
      Flow flow0 = lerp(flow00, flow01, delta0);
      Flow flow1 = lerp(flow10, flow11, delta0);
      return lerp(flow0, flow1, delta1, lerpWeight(flow00, flow01, delta0), lerpWeight(flow10, flow11, delta0));
   }

   public static Flow lerp(Flow left, Flow right, float delta) {
      return lerp(left, right, delta, left == NONE ? 0.0F : 1.0F, right == NONE ? 0.0F : 1.0F);
   }

   private static Flow lerp(Flow left, Flow right, float delta, float weightLeft, float weightRight) {
      if (left == NONE && right == NONE) {
         return NONE;
      } else if (left == NONE) {
         return Mth.m_14179_(delta, weightLeft, weightRight) < 0.5F ? left : right;
      } else if (right == NONE) {
         return Mth.m_14179_(delta, weightLeft, weightRight) >= 0.5F ? left : right;
      } else {
         return lerpNonEmpty(left, right, delta);
      }
   }

   private static Flow lerpNonEmpty(Flow left, Flow right, float delta) {
      int ordinalDistance = Math.abs(left.ordinal() - right.ordinal());
      if (ordinalDistance == 8) {
         return delta == 0.5F ? NONE : (delta < 0.5F ? left : right);
      } else if (ordinalDistance < 8) {
         return VALUES[lerp(left.ordinal(), right.ordinal(), delta)];
      } else {
         int leftValue = left.ordinal();
         int rightValue = right.ordinal();
         if (leftValue < rightValue) {
            leftValue += MODULUS;
         } else {
            rightValue += MODULUS;
         }

         return VALUES[lerp(leftValue, rightValue, delta) % MODULUS];
      }
   }

   private static int lerp(int left, int right, float delta) {
      return Math.round(Mth.m_14179_(delta, (float)left, (float)right));
   }

   private static float lerpWeight(Flow left, Flow right, float delta) {
      if (left == NONE && right == NONE) {
         return 0.0F;
      } else if (left == NONE) {
         return delta;
      } else {
         return right == NONE ? 1.0F - delta : 1.0F;
      }
   }

   private Flow(String name) {
      this.name = name;
      if (name.equals("none")) {
         this.vector = Vec3.f_82478_;
      } else {
         float angle = (float)this.ordinal() * 0.125F * (float) Math.PI;
         this.vector = new Vec3((double)Mth.m_14089_(angle), 0.0, (double)(-Mth.m_14031_(angle)));
      }
   }

   public String m_7912_() {
      return this.name;
   }

   public Vec3 getVector() {
      return this.vector;
   }
}
