package com.AdamNew.dynamicwaters;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class MeanderingPath {
   private static final double JITTER_MAX = 0.2F;
   private static final double JITTER_MIN = 0.05F;
   private static final int MAX_BISECTIONS = 10;
   public final double[] segments;
   public final double width;
   public final boolean isTributary;
   public final boolean isCaveRiver;
   public final double minX;
   public final double maxX;
   public final double minZ;
   public final double maxZ;

   public MeanderingPath(
      RandomSource random, int bisections, double sourceX, double sourceY, double drainX, double drainY, double width, boolean isTributary, boolean isCaveRiver
   ) {
      if (bisections >= 0 && bisections < 10) {
         this.segments = bisect(random, bisections, new double[]{sourceX, sourceY, drainX, drainY});
         this.width = width;
         this.isTributary = isTributary;
         this.isCaveRiver = isCaveRiver;
         double txMin = Double.MAX_VALUE;
         double txMax = -Double.MAX_VALUE;
         double tzMin = Double.MAX_VALUE;
         double tzMax = -Double.MAX_VALUE;

         for (int i = 0; i < this.segments.length; i += 2) {
            if (this.segments[i] < txMin) {
               txMin = this.segments[i];
            }

            if (this.segments[i] > txMax) {
               txMax = this.segments[i];
            }

            if (this.segments[i + 1] < tzMin) {
               tzMin = this.segments[i + 1];
            }

            if (this.segments[i + 1] > tzMax) {
               tzMax = this.segments[i + 1];
            }
         }

         this.minX = txMin;
         this.maxX = txMax;
         this.minZ = tzMin;
         this.maxZ = tzMax;
      } else {
         throw new IllegalArgumentException("Bisections must be within [0, MAX_BISECTIONS)");
      }
   }

   public MeanderingPath(RandomSource random, int bisections, double sourceX, double sourceY, double drainX, double drainY, double width, boolean isTributary) {
      this(random, bisections, sourceX, sourceY, drainX, drainY, width, isTributary, false);
   }

   private static double[] bisect(RandomSource random, int bisections, double[] segments) {
      for (int i = 0; i < bisections; i++) {
         double[] splitSegments = new double[(segments.length << 1) - 2];
         splitSegments[0] = segments[0];
         splitSegments[1] = segments[1];
         int splitIndex = 2;

         for (int index = 0; index < segments.length - 2; index += 2) {
            double sourceX = segments[index];
            double sourceY = segments[index + 1];
            double drainX = segments[index + 2];
            double drainY = segments[index + 3];
            double midX = (sourceX + drainX) * 0.5;
            double midY = (sourceY + drainY) * 0.5;
            double segDx = drainX - sourceX;
            double segDy = drainY - sourceY;
            double segLen = Math.sqrt(segDx * segDx + segDy * segDy);
            double jitter = randomJitter(random);
            double bisectX;
            double bisectY;
            if (segLen > 0.001) {
               double perpX = -segDy / segLen;
               double perpY = segDx / segLen;
               double disp = jitter * segLen * 0.5;
               bisectX = midX + perpX * disp;
               bisectY = midY + perpY * disp;
            } else {
               bisectX = midX;
               bisectY = midY;
            }

            splitSegments[splitIndex] = bisectX;
            splitSegments[splitIndex + 1] = bisectY;
            splitSegments[splitIndex + 2] = drainX;
            splitSegments[splitIndex + 3] = drainY;
            splitIndex += 4;
         }

         segments = splitSegments;
      }

      int nodeCount = segments.length / 2;

      for (int pass = 0; pass < 3; pass++) {
         for (int i = 1; i < nodeCount - 1; i++) {
            double ax = segments[(i - 1) * 2];
            double ay = segments[(i - 1) * 2 + 1];
            double bx = segments[i * 2];
            double by = segments[i * 2 + 1];
            double cx = segments[(i + 1) * 2];
            double cy = segments[(i + 1) * 2 + 1];
            double d1x = bx - ax;
            double d1y = by - ay;
            double d2x = cx - bx;
            double d2y = cy - by;
            double len1 = Math.sqrt(d1x * d1x + d1y * d1y);
            double len2 = Math.sqrt(d2x * d2x + d2y * d2y);
            if (!(len1 < 0.001) && !(len2 < 0.001)) {
               double dot = (d1x * d2x + d1y * d2y) / (len1 * len2);
               if (dot < 0.34) {
                  double idealX = (ax + cx) * 0.5;
                  double idealY = (ay + cy) * 0.5;
                  double blend = 1.0 - (dot - -1.0) / 1.34;
                  blend = Math.min(0.7, blend * 0.7);
                  segments[i * 2] = bx + (idealX - bx) * blend;
                  segments[i * 2 + 1] = by + (idealY - by) * blend;
               }
            }
         }
      }

      double meanderFreq = 0.5 + random.m_188500_() * 2.0;
      double meanderAmp = random.m_188500_() > 0.5 ? 8.0 + random.m_188500_() * 12.0 : 3.0 + random.m_188500_() * 5.0;
      double meanderPhase = random.m_188500_() * Math.PI * 2.0;
      double[] meandered = new double[segments.length];
      meandered[0] = segments[0];
      meandered[1] = segments[1];
      meandered[segments.length - 2] = segments[segments.length - 2];
      meandered[segments.length - 1] = segments[segments.length - 1];
      double[] dists = new double[nodeCount];
      double totalLen = 0.0;

      for (int ix = 1; ix < nodeCount; ix++) {
         double dx = segments[ix * 2] - segments[(ix - 1) * 2];
         double dy = segments[ix * 2 + 1] - segments[(ix - 1) * 2 + 1];
         totalLen += Math.sqrt(dx * dx + dy * dy);
         dists[ix] = totalLen;
      }

      double maxSafeAmp = totalLen * 0.8 / (meanderFreq * Math.PI * 2.0);
      if (meanderAmp > maxSafeAmp) {
         meanderAmp = maxSafeAmp;
      }

      for (int ix = 1; ix < nodeCount - 1; ix++) {
         double t = totalLen > 0.0 ? dists[ix] / totalLen : 0.0;
         int prevIdx = Math.max(0, ix - 3) * 2;
         int nextIdx = Math.min(nodeCount - 1, ix + 3) * 2;
         double dx = segments[nextIdx] - segments[prevIdx];
         double dy = segments[nextIdx + 1] - segments[prevIdx + 1];
         double len = Math.sqrt(dx * dx + dy * dy);
         double nx = 0.0;
         double ny = 0.0;
         if (len > 0.001) {
            nx = -dy / len;
            ny = dx / len;
         }

         double taper = 1.0;
         if (t < 0.15) {
            taper = t / 0.15;
         } else if (t > 0.85) {
            taper = (1.0 - t) / 0.15;
         }

         taper = taper * taper * taper * (taper * (taper * 6.0 - 15.0) + 10.0);
         double offset = Math.sin(t * meanderFreq * Math.PI * 2.0 + meanderPhase) * meanderAmp * taper;
         meandered[ix * 2] = segments[ix * 2] + nx * offset;
         meandered[ix * 2 + 1] = segments[ix * 2 + 1] + ny * offset;
      }

      segments = meandered;
      int smoothingPasses = 7;

      for (int pass = 0; pass < smoothingPasses; pass++) {
         double[] smoothed = new double[segments.length];
         smoothed[0] = segments[0];
         smoothed[1] = segments[1];
         smoothed[segments.length - 2] = segments[segments.length - 2];
         smoothed[segments.length - 1] = segments[segments.length - 1];

         for (int ix = 2; ix < segments.length - 2; ix += 2) {
            smoothed[ix] = (segments[ix - 2] + segments[ix] * 2.0 + segments[ix + 2]) * 0.25;
            smoothed[ix + 1] = (segments[ix - 1] + segments[ix + 1] * 2.0 + segments[ix + 3]) * 0.25;
         }

         segments = smoothed;
      }

      return segments;
   }

   private static double randomJitter(RandomSource random) {
      double value = 2.0 * random.m_188500_() - 1.0;
      return 0.15000000223517418 * value + (value < 0.0 ? -0.05F : 0.05F);
   }

   public double intersectDistanceSq(double x, double y) {
      if (!(x < this.minX - 150.0) && !(x > this.maxX + 150.0) && !(y < this.minZ - 150.0) && !(y > this.maxZ + 150.0)) {
         double min = Double.MAX_VALUE;

         for (int i = 0; i < this.segments.length - 2; i += 2) {
            double d = VectorMathUtil.distancePointToLineSq(this.segments[i], this.segments[i + 1], this.segments[i + 2], this.segments[i + 3], x, y);
            if (d < min) {
               min = d;
            }
         }

         return min;
      } else {
         return Double.MAX_VALUE;
      }
   }

   public boolean isOutOfBounds(double x, double z) {
      double minSq = Double.MAX_VALUE;
      int minIndex = -1;
      double bestUnclampedT = 0.0;

      for (int i = 0; i < this.segments.length - 2; i += 2) {
         double x1 = this.segments[i];
         double z1 = this.segments[i + 1];
         double x2 = this.segments[i + 2];
         double z2 = this.segments[i + 3];
         double l2 = (x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1);
         double t = l2 == 0.0 ? 0.0 : ((x - x1) * (x2 - x1) + (z - z1) * (z2 - z1)) / l2;
         double clampedT = Math.max(0.0, Math.min(1.0, t));
         double projX = x1 + clampedT * (x2 - x1);
         double projZ = z1 + clampedT * (z2 - z1);
         double dSq = (x - projX) * (x - projX) + (z - projZ) * (z - projZ);
         if (dSq < minSq) {
            minSq = dSq;
            minIndex = i;
            bestUnclampedT = t;
         }
      }

      if (minIndex == -1) {
         return true;
      } else {
         return minIndex == 0 && bestUnclampedT <= -0.3 ? true : minIndex == this.segments.length - 4 && bestUnclampedT >= 1.3;
      }
   }

   public Vec3 getFlowDir(double x, double z) {
      double minSq = Double.MAX_VALUE;
      int minIndex = -1;
      double bestT = 0.0;

      for (int i = 0; i < this.segments.length - 2; i += 2) {
         double x1 = this.segments[i];
         double z1 = this.segments[i + 1];
         double x2 = this.segments[i + 2];
         double z2 = this.segments[i + 3];
         double l2 = (x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1);
         double t = l2 == 0.0 ? 0.0 : ((x - x1) * (x2 - x1) + (z - z1) * (z2 - z1)) / l2;
         double clampedT = Math.max(0.0, Math.min(1.0, t));
         double projX = x1 + clampedT * (x2 - x1);
         double projZ = z1 + clampedT * (z2 - z1);
         double dSq = (x - projX) * (x - projX) + (z - projZ) * (z - projZ);
         if (dSq < minSq) {
            minSq = dSq;
            minIndex = i;
            bestT = clampedT;
         }
      }

      if (minIndex == -1) {
         return Vec3.f_82478_;
      } else {
         double angle1 = Math.atan2(this.segments[minIndex + 3] - this.segments[minIndex + 1], this.segments[minIndex + 2] - this.segments[minIndex]);
         double finalAngle = angle1;
         if (minIndex < this.segments.length - 4) {
            double angle2 = Math.atan2(this.segments[minIndex + 5] - this.segments[minIndex + 3], this.segments[minIndex + 4] - this.segments[minIndex + 2]);
            double angleDelta = Math.abs(lerpAngle(angle1, angle2, 0.0) - angle2);
            double startT = Math.max(0.0, 0.2 - angleDelta / Math.PI * 0.4);
            if (bestT > startT) {
               double weight = Math.min(1.0, (bestT - startT) / (1.0 - startT));
               finalAngle = lerpAngle(angle1, angle2, weight);
            }
         } else if (bestT < 0.8 && minIndex > 0) {
            double angle0 = Math.atan2(this.segments[minIndex + 1] - this.segments[minIndex - 1], this.segments[minIndex] - this.segments[minIndex - 2]);
            double weight = Math.min(1.0, (0.8 - bestT) / 0.8);
            finalAngle = lerpAngle(angle0, angle1, 1.0 - weight);
         }

         return new Vec3(Math.cos(finalAngle), 0.0, Math.sin(finalAngle));
      }
   }

   private static double lerpAngle(double from, double to, double weight) {
      double diff = to - from;

      while (diff < -Math.PI) {
         diff += Math.PI * 2;
      }

      while (diff >= Math.PI) {
         diff -= Math.PI * 2;
      }

      return from + diff * weight;
   }
}
