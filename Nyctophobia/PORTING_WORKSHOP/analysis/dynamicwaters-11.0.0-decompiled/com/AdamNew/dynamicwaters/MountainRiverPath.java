package com.AdamNew.dynamicwaters;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;

public class MountainRiverPath {
   private static final int MIN_TERRACE_LENGTH = 16;
   private static final int MAX_TERRACE_LENGTH = 35;
   private static final int WATERFALL_THRESHOLD = 2;
   private static final int MAX_WATERFALL_DROP = 4;
   private static final double STEP_SIZE = 3.0;
   public final double[] segmentsX;
   public final double[] segmentsZ;
   public final int[] segmentsY;
   public final int[] segmentsTerrainY;
   public final double[] segmentWidths;
   public boolean hitMainRiver = false;
   public int nodeCount;
   public int validNodeCount;
   public boolean intersectionsResolved = false;
   public final double minX;
   public final double maxX;
   public final double minZ;
   public final double maxZ;

   public MountainRiverPath(
      int nodeCount,
      int validNodeCount,
      boolean hitMainRiver,
      double[] segmentsX,
      double[] segmentsZ,
      int[] segmentsY,
      int[] segmentsTerrainY,
      double[] segmentWidths
   ) {
      this.nodeCount = nodeCount;
      this.validNodeCount = validNodeCount;
      this.hitMainRiver = hitMainRiver;
      this.segmentsX = segmentsX;
      this.segmentsZ = segmentsZ;
      this.segmentsY = segmentsY;
      this.segmentsTerrainY = segmentsTerrainY;
      this.segmentWidths = segmentWidths;
      this.intersectionsResolved = true;
      double txMin = Double.MAX_VALUE;
      double txMax = -Double.MAX_VALUE;
      double tzMin = Double.MAX_VALUE;
      double tzMax = -Double.MAX_VALUE;

      for (int i = 0; i < nodeCount; i++) {
         if (segmentsX[i] < txMin) {
            txMin = segmentsX[i];
         }

         if (segmentsX[i] > txMax) {
            txMax = segmentsX[i];
         }

         if (segmentsZ[i] < tzMin) {
            tzMin = segmentsZ[i];
         }

         if (segmentsZ[i] > tzMax) {
            tzMax = segmentsZ[i];
         }
      }

      this.minX = txMin;
      this.maxX = txMax;
      this.minZ = tzMin;
      this.maxZ = tzMax;
   }

   public MountainRiverPath(
      RandomSource random,
      double drainX,
      double drainZ,
      double initialAngle,
      ChunkGenerator generator,
      LevelHeightAccessor level,
      RandomState randomState,
      int seaLevel,
      List<MountainRiverPath> otherPaths,
      List<MeanderingPath> parentRivers,
      int drainY,
      double drainWidth
   ) {
      List<Double> xList = new ArrayList<>();
      List<Double> zList = new ArrayList<>();
      List<Integer> yList = new ArrayList<>();
      List<Integer> terrainYList = new ArrayList<>();
      List<Double> wList = new ArrayList<>();
      double cx = drainX;
      double cz = drainZ;
      int cy = drainY;
      xList.add(drainX);
      zList.add(drainZ);
      yList.add(drainY);
      terrainYList.add(drainY);
      wList.add(drainWidth);
      double angle = initialAngle;
      int totalSteps = 0;
      int maxSteps;
      if (drainWidth > 3.5) {
         maxSteps = 250 + random.m_188503_(150);
      } else if (drainWidth > 2.5) {
         maxSteps = 80 + random.m_188503_(40);
      } else if (drainWidth > 1.8) {
         maxSteps = 12 + random.m_188503_(8);
      } else {
         maxSteps = 4 + random.m_188503_(4);
      }

      int stepsOnCurrentTerrace = 0;
      int currentTerraceTarget = 16 + random.m_188503_(20);
      double cyclePeriod = 16.0 + random.m_188500_() * 12.0;
      double meanderPhase = random.m_188500_() * Math.PI * 2.0;
      double windingStrength = 0.6 + random.m_188500_() * 0.5;

      while (totalSteps < maxSteps) {
         double minSafetyDist = 100.0;
         if (parentRivers != null) {
            for (MeanderingPath mainPath : parentRivers) {
               double d = Math.sqrt(mainPath.intersectDistanceSq(cx, cz));
               double widthThreshold = mainPath.width;
               if (mainPath.isCaveRiver) {
                  widthThreshold += 25.0;
               }

               minSafetyDist = Math.min(minSafetyDist, d - widthThreshold);
            }
         }

         for (MountainRiverPath other : otherPaths) {
            MountainRiverPath.RiverNodeData data = other.getClosestNodeData(cx, cz);
            minSafetyDist = Math.min(minSafetyDist, data.distance);
         }

         double safetyFactor = Math.max(0.0, Math.min(1.0, (minSafetyDist - 35.0) / 40.0));
         double meanderSafety = Math.max(0.35, safetyFactor);
         double targetDelta = Math.sin((double)totalSteps * ((Math.PI * 2) / cyclePeriod) + meanderPhase) * windingStrength * meanderSafety;
         double bestNx = 0.0;
         double bestNz = 0.0;
         int bestTerrainY = -1;
         double bestAngle = angle;
         boolean foundValidStep = false;
         double bestScore = -Double.MAX_VALUE;
         double baseJitter = (random.m_188500_() - 0.5) * 0.2;
         double[] angleOffsets = new double[]{0.0, 0.1, -0.1, 0.4, -0.4, 0.8, -0.8, 1.2, -1.2};

         for (double offset : angleOffsets) {
            double testAngle;
            if (offset == 0.0) {
               testAngle = angle;
            } else if (Math.abs(offset) <= 0.15) {
               testAngle = angle + offset;
            } else {
               testAngle = angle + baseJitter + offset;
            }

            double angleDiff = Math.abs(testAngle - initialAngle);

            while (angleDiff > Math.PI) {
               angleDiff -= Math.PI * 2;
            }

            while (angleDiff < -Math.PI) {
               angleDiff += Math.PI * 2;
            }

            if (!(Math.abs(angleDiff) > 2.0420352248333655)) {
               double tx = cx + Math.cos(testAngle) * 3.0;
               double tz = cz + Math.sin(testAngle) * 3.0;
               double distFromDrain = Math.sqrt((tx - drainX) * (tx - drainX) + (tz - drainZ) * (tz - drainZ));
               if (!(distFromDrain > 600.0)) {
                  boolean collision = false;

                  for (MountainRiverPath other : otherPaths) {
                     MountainRiverPath.RiverNodeData data = other.getClosestNodeData(tx, tz);
                     double startDist = other.getClosestNodeData(drainX, drainZ).distance;
                     boolean isParent = startDist < 10.0;
                     double limit = isParent ? 16.0 : 48.0;
                     if (data.distance < limit && (!isParent || totalSteps >= 8)) {
                        collision = true;
                        break;
                     }
                  }

                  if (!collision) {
                     if (totalSteps > 15) {
                        for (int k = 0; k < xList.size() - 10; k++) {
                           double sx = xList.get(k);
                           double sz = zList.get(k);
                           double distSq = (tx - sx) * (tx - sx) + (tz - sz) * (tz - sz);
                           if (distSq < 625.0) {
                              collision = true;
                              break;
                           }
                        }
                     }

                     if (!collision) {
                        double score = 0.0;
                        if (parentRivers != null) {
                           boolean collisionMain = false;

                           for (MeanderingPath mainPath : parentRivers) {
                              double collisionRadius = mainPath.width + 5.0;
                              if (mainPath.isCaveRiver) {
                                 collisionRadius += 25.0;
                              }

                              double dSq = mainPath.intersectDistanceSq(tx, tz);
                              if (dSq < collisionRadius * collisionRadius) {
                                 double startDSq = mainPath.intersectDistanceSq(drainX, drainZ);
                                 if (totalSteps >= 8 || !(startDSq < collisionRadius * collisionRadius)) {
                                    collisionMain = true;
                                    break;
                                 }
                              }
                           }

                           if (collisionMain) {
                              continue;
                           }

                           double minMainDist = Double.MAX_VALUE;

                           for (MeanderingPath mainPath : parentRivers) {
                              double dSq = mainPath.intersectDistanceSq(tx, tz);
                              double d = Math.max(0.0, Math.sqrt(dSq) - mainPath.width);
                              if (d < minMainDist) {
                                 minMainDist = d;
                              }
                           }

                           if (minMainDist < 120.0) {
                              score += minMainDist * 1.5;
                           }
                        }

                        int baseHeight = HydrologyManager.getCachedBaseHeight(generator, (int)tx, (int)tz, level, randomState);
                        if (baseHeight >= cy - 8 && (totalSteps <= 15 || baseHeight >= seaLevel || cy < seaLevel + 2)) {
                           if (totalSteps < 6) {
                              double entranceCurve = Math.sin(meanderPhase) > 0.0 ? 0.4 : -0.4;
                              score -= Math.abs(offset - entranceCurve) * 8.0;
                           } else {
                              score -= Math.abs(offset - targetDelta) * 7.5;
                           }

                           int heightDiff = baseHeight - cy;
                           if (totalSteps < 10 && drainY > seaLevel) {
                              if (heightDiff == 0) {
                                 score += 25.0;
                              } else {
                                 score -= (double)Math.abs(heightDiff) * 20.0;
                              }
                           } else {
                              if (heightDiff == 0) {
                                 score += 15.0;
                              } else if (heightDiff > 0 && heightDiff <= 2) {
                                 score += 5.0;
                              } else if (heightDiff > 2 && heightDiff <= 4) {
                                 score += 0.0;
                              } else if (heightDiff > 4) {
                                 score -= (double)(heightDiff - 4) * 2.0;
                              } else {
                                 score -= 5.0;
                              }

                              if (heightDiff > 0 && totalSteps > 10) {
                                 double normalizedAngle = (testAngle % (Math.PI * 2) + (Math.PI * 2)) % (Math.PI * 2);
                                 double angleToCardinal = Math.abs(normalizedAngle % (Math.PI / 2) - (Math.PI / 4));
                                 double cardinalDist = (Math.PI / 4) - angleToCardinal;
                                 score -= cardinalDist * 500.0;
                              }
                           }

                           if (score > bestScore) {
                              bestScore = score;
                              bestNx = tx;
                              bestNz = tz;
                              bestTerrainY = baseHeight;
                              bestAngle = testAngle;
                              foundValidStep = true;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (!foundValidStep) {
            break;
         }

         angle = bestAngle;
         int ny;
         if (++stepsOnCurrentTerrace >= currentTerraceTarget && bestTerrainY > cy + 2) {
            int rise = Math.min(bestTerrainY - cy, 4);
            ny = cy + rise;
            stepsOnCurrentTerrace = 0;
            currentTerraceTarget = 16 + random.m_188503_(20);
         } else if (bestTerrainY > cy + 1 && stepsOnCurrentTerrace > currentTerraceTarget / 2) {
            ny = cy + 1;
         } else {
            ny = cy;
         }

         if (ny < cy) {
            ny = cy;
         }

         if (ny > bestTerrainY && bestTerrainY >= cy) {
            ny = bestTerrainY;
         }

         cx = bestNx;
         cz = bestNz;
         cy = ny;
         double w = 3.0 + random.m_188500_() * 1.0;
         xList.add(bestNx);
         zList.add(bestNz);
         yList.add(ny);
         terrainYList.add(bestTerrainY);
         wList.add(w);
         if (parentRivers != null && ++totalSteps > 5) {
            boolean merged = false;

            for (MeanderingPath mainPathx : parentRivers) {
               if (mainPathx.intersectDistanceSq(cx, cz) < (mainPathx.width + 1.0) * (mainPathx.width + 1.0)) {
                  merged = true;
                  break;
               }
            }

            if (merged) {
               this.hitMainRiver = true;
               break;
            }
         }
      }

      if (xList.size() > 1) {
         int currentWaterY = yList.get(0);

         for (int i = 1; i < xList.size(); i++) {
            int terrainAtNode = yList.get(i);
            int heightDiffx = terrainAtNode - currentWaterY;
            if (heightDiffx > 6) {
               int rise = Math.max(1, heightDiffx / 6);
               currentWaterY += rise;
            } else if (heightDiffx < 0) {
            }

            yList.set(i, currentWaterY);
         }
      }

      this.nodeCount = xList.size();
      this.segmentsX = new double[this.nodeCount];
      this.segmentsZ = new double[this.nodeCount];
      this.segmentsY = new int[this.nodeCount];
      this.segmentsTerrainY = new int[this.nodeCount];

      for (int i = 0; i < this.nodeCount; i++) {
         this.segmentsX[i] = xList.get(i);
         this.segmentsZ[i] = zList.get(i);
         this.segmentsY[i] = yList.get(i);
         this.segmentsTerrainY[i] = terrainYList.get(i);
      }

      this.segmentWidths = new double[this.nodeCount];

      for (int i = 0; i < this.nodeCount; i++) {
         double endW = Math.max(1.0, drainWidth * 0.35);
         if (this.nodeCount <= 1) {
            this.segmentWidths[0] = drainWidth;
            break;
         }

         double t = (double)i / (double)(this.nodeCount - 1);
         this.segmentWidths[i] = drainWidth * (1.0 - t) + endW * t;
      }

      this.validNodeCount = this.nodeCount;
      double txMin = Double.MAX_VALUE;
      double txMax = -Double.MAX_VALUE;
      double tzMin = Double.MAX_VALUE;
      double tzMax = -Double.MAX_VALUE;

      for (int i = 0; i < this.nodeCount; i++) {
         if (this.segmentsX[i] < txMin) {
            txMin = this.segmentsX[i];
         }

         if (this.segmentsX[i] > txMax) {
            txMax = this.segmentsX[i];
         }

         if (this.segmentsZ[i] < tzMin) {
            tzMin = this.segmentsZ[i];
         }

         if (this.segmentsZ[i] > tzMax) {
            tzMax = this.segmentsZ[i];
         }
      }

      this.minX = txMin;
      this.maxX = txMax;
      this.minZ = tzMin;
      this.maxZ = tzMax;
   }

   public synchronized void resolveIntersections(List<MountainRiverPath> allPaths) {
      if (!this.intersectionsResolved) {
         int earliestTruncation = this.nodeCount;

         for (MountainRiverPath other : allPaths) {
            if (other != this) {
               long thisId = Double.doubleToLongBits(this.segmentsX[0]) ^ Double.doubleToLongBits(this.segmentsZ[0]);
               long otherId = Double.doubleToLongBits(other.segmentsX[0]) ^ Double.doubleToLongBits(other.segmentsZ[0]);
               if (thisId >= otherId) {
                  for (int i = 15; i < earliestTruncation; i++) {
                     MountainRiverPath.RiverNodeData otherData = other.getClosestNodeData(this.segmentsX[i], this.segmentsZ[i]);
                     if (otherData.distance < 24.0) {
                        earliestTruncation = i;
                        break;
                     }
                  }
               }
            }
         }

         if (earliestTruncation < this.nodeCount) {
            this.validNodeCount = earliestTruncation;
            if (this.validNodeCount > 3) {
               this.segmentWidths[this.validNodeCount - 1] = 0.0;
               this.segmentWidths[this.validNodeCount - 2] = this.segmentWidths[this.validNodeCount - 2] * 0.5;
            }
         }

         this.intersectionsResolved = true;
      }
   }

   public void taperEnd() {
      if (this.nodeCount > 3) {
         this.segmentWidths[this.nodeCount - 1] = 0.0;
         this.segmentWidths[this.nodeCount - 2] = this.segmentWidths[this.nodeCount - 2] * 0.5;
      }
   }

   public MountainRiverPath.RiverNodeData getClosestNodeData(double x, double z) {
      if (!(x < this.minX - 150.0) && !(x > this.maxX + 150.0) && !(z < this.minZ - 150.0) && !(z > this.maxZ + 150.0)) {
         double minDist = Double.MAX_VALUE;
         int bestIdx = 0;
         double bestProjY = 0.0;
         double bestProjTerrainY = 0.0;
         double bestProjWidth = 0.0;
         int searchCount = this.intersectionsResolved ? this.validNodeCount : this.nodeCount;
         if (searchCount <= 0) {
            return new MountainRiverPath.RiverNodeData(x, z, 0, 0, 0.0, Double.MAX_VALUE, Vec3.f_82478_, 0);
         } else {
            for (int i = 0; i < searchCount - 1; i++) {
               double sx = this.segmentsX[i];
               double sz = this.segmentsZ[i];
               double ex = this.segmentsX[i + 1];
               double ez = this.segmentsZ[i + 1];
               double dx = ex - sx;
               double dz = ez - sz;
               double len2 = dx * dx + dz * dz;
               double t = len2 == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, ((x - sx) * dx + (z - sz) * dz) / len2));
               double projX = sx + t * dx;
               double projZ = sz + t * dz;
               double dist = Math.sqrt((x - projX) * (x - projX) + (z - projZ) * (z - projZ));
               if (dist < minDist) {
                  minDist = dist;
                  bestIdx = i;
                  bestProjY = (double)this.segmentsY[i] + t * (double)(this.segmentsY[i + 1] - this.segmentsY[i]);
                  bestProjTerrainY = (double)this.segmentsTerrainY[i] + t * (double)(this.segmentsTerrainY[i + 1] - this.segmentsTerrainY[i]);
                  bestProjWidth = this.segmentWidths[i] + t * (this.segmentWidths[i + 1] - this.segmentWidths[i]);
               }
            }

            if (searchCount > 0) {
               double d = Math.sqrt(
                  (x - this.segmentsX[searchCount - 1]) * (x - this.segmentsX[searchCount - 1])
                     + (z - this.segmentsZ[searchCount - 1]) * (z - this.segmentsZ[searchCount - 1])
               );
               if (d < minDist) {
                  minDist = d;
                  bestIdx = searchCount - 1;
                  bestProjY = (double)this.segmentsY[searchCount - 1];
                  bestProjTerrainY = (double)this.segmentsTerrainY[searchCount - 1];
                  bestProjWidth = this.segmentWidths[searchCount - 1];
               }
            }

            Vec3 flowDir;
            if (bestIdx > 0) {
               double fdx = this.segmentsX[bestIdx - 1] - this.segmentsX[bestIdx];
               double fdz = this.segmentsZ[bestIdx - 1] - this.segmentsZ[bestIdx];
               double flen = Math.sqrt(fdx * fdx + fdz * fdz);
               if (flen > 0.01) {
                  flowDir = new Vec3(fdx / flen, 0.0, fdz / flen);
               } else {
                  flowDir = Vec3.f_82478_;
               }
            } else if (searchCount > 1) {
               double fdx = this.segmentsX[0] - this.segmentsX[1];
               double fdz = this.segmentsZ[0] - this.segmentsZ[1];
               double flen = Math.sqrt(fdx * fdx + fdz * fdz);
               flowDir = flen > 0.01 ? new Vec3(fdx / flen, 0.0, fdz / flen) : Vec3.f_82478_;
            } else {
               flowDir = Vec3.f_82478_;
            }

            return new MountainRiverPath.RiverNodeData(
               this.segmentsX[bestIdx],
               this.segmentsZ[bestIdx],
               (int)Math.round(bestProjY),
               (int)Math.round(bestProjTerrainY),
               bestProjWidth,
               minDist,
               flowDir,
               bestIdx
            );
         }
      } else {
         return new MountainRiverPath.RiverNodeData(x, z, 0, 0, 0.0, Double.MAX_VALUE, Vec3.f_82478_, 0);
      }
   }

   public static class RiverNodeData {
      public final double x;
      public final double z;
      public final int y;
      public final int terrainY;
      public final double width;
      public final double distance;
      public final Vec3 flowDir;
      public final int nodeIndex;

      public RiverNodeData(double x, double z, int y, int terrainY, double width, double distance, Vec3 flowDir, int nodeIndex) {
         this.x = x;
         this.z = z;
         this.y = y;
         this.terrainY = terrainY;
         this.width = width;
         this.distance = distance;
         this.flowDir = flowDir;
         this.nodeIndex = nodeIndex;
      }
   }
}
