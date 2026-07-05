package com.AdamNew.dynamicwaters.river;

import net.minecraft.util.Mth;

public final class RiverHelpers {
   public static double distancePointToLineSq(double vx, double vy, double wx, double wy, double px, double py) {
      double t = projectAlongLine(vx, vy, wx, wy, px, py);
      double x0 = vx + t * (wx - vx);
      double y0 = vy + t * (wy - vy);
      return norm2(x0 - px, y0 - py);
   }

   public static double projectAlongLine(double vx, double vy, double wx, double wy, double px, double py) {
      double l2 = norm2(vx - wx, vy - wy);
      return l2 == 0.0 ? l2 : Mth.m_14008_(((px - vx) * (wx - vx) + (py - vy) * (wy - vy)) / l2, 0.0, 1.0);
   }

   public static double norm2(double x, double y) {
      return x * x + y * y;
   }

   public static double normInf(double x, double y) {
      return Math.max(Math.abs(x), Math.abs(y));
   }

   public static long pack(double x, double y) {
      return pack(floor(x), floor(y));
   }

   public static long pack(int x, int y) {
      return (long)x & 4294967295L | (long)y << 32;
   }

   public static int unpackX(long key) {
      return (int)key;
   }

   public static int unpackZ(long key) {
      return (int)(key >> 32);
   }

   public static int floor(double f) {
      return f >= 0.0 ? (int)f : (int)f - 1;
   }
}
