package com.AdamNew.dynamicwaters;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.phys.Vec3;

public class HydrologyManager {
   public static final int REGION_SIZE = 640;
   private static final Cache<Long, List<MeanderingPath>> REGION_CACHE = CacheBuilder.newBuilder().maximumSize(2048L).build();
   public static final Cache<Long, List<MountainRiverPath>> MOUNTAIN_REGION_CACHE = CacheBuilder.newBuilder().maximumSize(2048L).build();
   public static final int MOUNTAIN_REGION_SIZE = 256;
   private static long WORLD_SEED = 0L;
   private static volatile int WORLD_SEA_LEVEL = 63;
   private static SimplexNoise RIVER_BED_NOISE;
   private static SimplexNoise PILLAR_NOISE;
   private static SimplexNoise SPELEOTHEM_NOISE;
   private static final ThreadLocal<Map<Long, Integer>> BASE_HEIGHT_CACHE = ThreadLocal.withInitial(HashMap::new);
   private static final ThreadLocal<HydrologyManager.MountainRiverContext> MOUNTAIN_RIVER_CONTEXT = ThreadLocal.withInitial(
      HydrologyManager.MountainRiverContext::new
   );
   private static final ThreadLocal<HydrologyManager.RiverContext> RIVER_CONTEXT = ThreadLocal.withInitial(HydrologyManager.RiverContext::new);

   public static boolean isOceanBiome(Holder<Biome> biomeHolder) {
      if (biomeHolder.m_203656_(BiomeTags.f_207603_)) {
         return true;
      } else if (Config.isBiomeBlacklisted(biomeHolder)) {
         return true;
      } else {
         ResourceLocation id = biomeHolder.m_203543_().<ResourceLocation>map(ResourceKey::m_135782_).orElse(null);
         if (id == null) {
            return false;
         } else {
            String path = id.m_135815_();
            return path.contains("ocean") || path.contains("deep_") && !path.contains("dark");
         }
      }
   }

   public static boolean isOceanAt(LevelReader level, BlockPos pos) {
      if (level == null) {
         return false;
      } else if (!level.m_7232_(pos.m_123341_() >> 4, pos.m_123343_() >> 4)) {
         return false;
      } else {
         try {
            return isOceanBiome(level.m_204166_(pos));
         } catch (Exception var3) {
            return false;
         }
      }
   }

   public static void setSeed(long seed) {
      if (WORLD_SEED != seed) {
         WORLD_SEED = seed;
         REGION_CACHE.invalidateAll();
         MOUNTAIN_REGION_CACHE.invalidateAll();
         RIVER_BED_NOISE = new SimplexNoise(new XoroshiroRandomSource(seed ^ 12345L));
         PILLAR_NOISE = new SimplexNoise(new XoroshiroRandomSource(seed ^ 67890L));
         SPELEOTHEM_NOISE = new SimplexNoise(new XoroshiroRandomSource(seed ^ 54321L));
      }
   }

   public static void setSeaLevel(int seaLevel) {
      WORLD_SEA_LEVEL = seaLevel;
   }

   public static int getSeaLevel() {
      return WORLD_SEA_LEVEL;
   }

   private static long getRegionKey(int rx, int rz) {
      return (long)rx & 4294967295L | ((long)rz & 4294967295L) << 32;
   }

   public static List<MeanderingPath> getRegionFractal(int rx, int rz) {
      long key = getRegionKey(rx, rz);

      try {
         return (List<MeanderingPath>)REGION_CACHE.get(key, () -> generateFractalForRegion(rx, rz));
      } catch (Exception var5) {
         return Collections.emptyList();
      }
   }

   private static List<MeanderingPath> generateFractalForRegion(int rx, int rz) {
      long seed = WORLD_SEED + (long)rx * 341873128712L + (long)rz * 132897987541L ^ 84213987123L;
      LegacyRandomSource random = new LegacyRandomSource(seed);
      double sourceX = (double)(rx * 640 + 170 + random.m_188503_(172));
      double sourceZ = (double)(rz * 640 + 170 + random.m_188503_(172));
      int nextRx = rx + (random.m_188499_() ? 1 : 0);
      int nextRz = rz + (nextRx == rx ? 1 : (random.m_188499_() ? 1 : 0));
      long nextSeed = WORLD_SEED + (long)nextRx * 341873128712L + (long)nextRz * 132897987541L ^ 84213987123L;
      LegacyRandomSource nextRandom = new LegacyRandomSource(nextSeed);
      double drainX = (double)(nextRx * 640 + 170 + nextRandom.m_188503_(172));
      double drainZ = (double)(nextRz * 640 + 170 + nextRandom.m_188503_(172));
      List<MeanderingPath> regionPaths = new ArrayList<>();
      double mainWidth = random.m_188503_(100) < 40 ? 13.0 : 11.0;
      MeanderingPath mainRiver = new MeanderingPath(random, 7, sourceX, sourceZ, drainX, drainZ, mainWidth, false);
      regionPaths.add(mainRiver);
      return regionPaths;
   }

   public static List<MountainRiverPath> getMountainRegionPaths(int rx, int rz, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState) {
      long key = getRegionKey(rx, rz);

      try {
         return (List<MountainRiverPath>)MOUNTAIN_REGION_CACHE.get(key, () -> generateMountainPathsForRegion(rx, rz, generator, level, randomState));
      } catch (Exception var8) {
         return Collections.emptyList();
      }
   }

   public static List<MountainRiverPath> getMountainRegionPathsIfCached(int rx, int rz) {
      long key = getRegionKey(rx, rz);
      List<MountainRiverPath> paths = (List<MountainRiverPath>)MOUNTAIN_REGION_CACHE.getIfPresent(key);
      return paths != null ? paths : Collections.emptyList();
   }

   public static int getCachedBaseHeight(ChunkGenerator generator, int x, int z, LevelHeightAccessor level, RandomState randomState) {
      if (generator != null && randomState != null) {
         int gridX = x >> 3;
         int gridZ = z >> 3;
         long key = (long)gridX & 4294967295L | ((long)gridZ & 4294967295L) << 32;
         Map<Long, Integer> cache = BASE_HEIGHT_CACHE.get();
         if (cache.size() > 10000) {
            cache.clear();
         }

         return cache.computeIfAbsent(key, k -> generator.m_214096_(gridX << 3, gridZ << 3, Types.OCEAN_FLOOR_WG, level, randomState));
      } else {
         return WORLD_SEA_LEVEL;
      }
   }

   private static List<MountainRiverPath> generateMountainPathsForRegion(
      int rx, int rz, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState
   ) {
      BASE_HEIGHT_CACHE.get().clear();
      long seed = WORLD_SEED + (long)rx * 93128712L + (long)rz * 15289741L ^ 74213987123L;
      LegacyRandomSource random = new LegacyRandomSource(seed);
      List<MountainRiverPath> paths = new ArrayList<>();
      int seaLevel = WORLD_SEA_LEVEL;
      int count = 16 + random.m_188503_(6);

      for (int i = 0; i < count; i++) {
         double regionCenterX = (double)(rx * 256) + 128.0;
         double regionCenterZ = (double)(rz * 256) + 128.0;
         boolean targetMountain = false;
         double drainX = 0.0;
         double drainZ = 0.0;
         double uphillAngle = 0.0;
         int drainY = seaLevel - 1;
         MountainRiverPath targetedMountainForCollisionCheck = null;
         if (targetMountain) {
            List<MountainRiverPath> availableMountains = new ArrayList<>(paths);

            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (dx != 0 || dz != 0) {
                     availableMountains.addAll(getMountainRegionPathsIfCached(rx + dx, rz + dz));
                  }
               }
            }

            MountainRiverPath closestMountain = null;
            double closestMountainDist = Double.MAX_VALUE;

            for (MountainRiverPath path : availableMountains) {
               if (path.nodeCount >= 20) {
                  MountainRiverPath.RiverNodeData data = path.getClosestNodeData(regionCenterX, regionCenterZ);
                  if (data.distance < closestMountainDist) {
                     closestMountainDist = data.distance;
                     closestMountain = path;
                  }
               }
            }

            if (closestMountain == null) {
               targetMountain = false;
            } else {
               int bestTargetIdx = -1;
               int maxAttempts = 30;
               int maxIdx = Math.max(10, closestMountain.nodeCount - 10);

               for (int attempt = 0; attempt < maxAttempts; attempt++) {
                  int candidateIdx = 5 + random.m_188503_(maxIdx);
                  if (candidateIdx > 2
                     && candidateIdx < closestMountain.nodeCount - 3
                     && closestMountain.segmentsY[candidateIdx] == closestMountain.segmentsY[candidateIdx - 2]
                     && closestMountain.segmentsY[candidateIdx] == closestMountain.segmentsY[candidateIdx + 2]) {
                     bestTargetIdx = candidateIdx;
                     break;
                  }
               }

               int targetIdx = bestTargetIdx != -1 ? bestTargetIdx : 5 + random.m_188503_(maxIdx);
               drainX = closestMountain.segmentsX[targetIdx];
               drainZ = closestMountain.segmentsZ[targetIdx];
               drainY = closestMountain.segmentsY[targetIdx];
               targetedMountainForCollisionCheck = closestMountain;
               Vec3 flow = closestMountain.getClosestNodeData(drainX, drainZ).flowDir;
               if (flow.m_82556_() > 0.001) {
                  double riverAngle = Math.atan2(flow.f_82481_, flow.f_82479_);
                  uphillAngle = riverAngle + Math.PI + (double)(random.m_188499_() ? 1 : -1) * (0.7 + random.m_188500_() * 0.4);
               } else {
                  uphillAngle = random.m_188500_() * Math.PI * 2.0;
               }
            }
         }

         MeanderingPath drainTarget = null;
         if (!targetMountain) {
            int riverRx = (int)Math.floor(regionCenterX / 640.0);
            int riverRz = (int)Math.floor(regionCenterZ / 640.0);
            MeanderingPath closestMain = null;
            double closestMainDist = Double.MAX_VALUE;

            for (int dx = -1; dx <= 1; dx++) {
               for (int dzx = -1; dzx <= 1; dzx++) {
                  for (MeanderingPath pathx : getRegionFractal(riverRx + dx, riverRz + dzx)) {
                     if (!pathx.isTributary) {
                        double dSq = pathx.intersectDistanceSq(regionCenterX, regionCenterZ);
                        if (dSq < closestMainDist) {
                           closestMainDist = dSq;
                           closestMain = pathx;
                        }
                     }
                  }
               }
            }

            drainTarget = closestMain;
            if (closestMain == null) {
               continue;
            }

            int segCount = closestMain.segments.length / 2;
            if (segCount < 2) {
               continue;
            }

            List<Integer> validIndices = new ArrayList<>();
            double maxDistFromCenterSq = 10485.760000000002;

            for (int si = 0; si < segCount - 1; si++) {
               double sx = drainTarget.segments[si * 2];
               double sz = drainTarget.segments[si * 2 + 1];
               int srx = (int)Math.floor(sx / 256.0);
               int srz = (int)Math.floor(sz / 256.0);
               double distSqToCenter = (sx - regionCenterX) * (sx - regionCenterX) + (sz - regionCenterZ) * (sz - regionCenterZ);
               if (srx == rx && srz == rz && distSqToCenter < maxDistFromCenterSq) {
                  validIndices.add(si * 2);
               }
            }

            if (validIndices.isEmpty()) {
               for (int six = 0; six < segCount - 1; six++) {
                  double sx = drainTarget.segments[six * 2];
                  double sz = drainTarget.segments[six * 2 + 1];
                  int srx = (int)Math.floor(sx / 256.0);
                  int srz = (int)Math.floor(sz / 256.0);
                  if (srx == rx && srz == rz) {
                     validIndices.add(six * 2);
                  }
               }
            }

            if (validIndices.isEmpty()) {
               int bestSi = -1;
               double bestDistSq = Double.MAX_VALUE;

               for (int sixx = 0; sixx < segCount - 1; sixx++) {
                  double sx = drainTarget.segments[sixx * 2];
                  double sz = drainTarget.segments[sixx * 2 + 1];
                  double distSq = (sx - regionCenterX) * (sx - regionCenterX) + (sz - regionCenterZ) * (sz - regionCenterZ);
                  if (distSq < bestDistSq) {
                     bestDistSq = distSq;
                     bestSi = sixx * 2;
                  }
               }

               if (bestSi != -1 && bestDistSq < 250000.0) {
                  validIndices.add(bestSi);
               }
            }

            if (validIndices.isEmpty()) {
               continue;
            }

            int targetIdx = validIndices.get(random.m_188503_(validIndices.size()));
            drainX = drainTarget.segments[targetIdx];
            drainZ = drainTarget.segments[targetIdx + 1];
            double nextX = drainTarget.segments[targetIdx + 2];
            double nextZ = drainTarget.segments[targetIdx + 3];
            double riverAngle = Math.atan2(nextZ - drainZ, nextX - drainX);
            uphillAngle = riverAngle + Math.PI + (double)(random.m_188499_() ? 1 : -1) * (0.7 + random.m_188500_() * 0.4);
         }

         List<MeanderingPath> nearbyRivers = new ArrayList<>();
         int riverRx = (int)Math.floor(regionCenterX / 640.0);
         int riverRz = (int)Math.floor(regionCenterZ / 640.0);

         for (int dx = -2; dx <= 2; dx++) {
            for (int dzx = -2; dzx <= 2; dzx++) {
               nearbyRivers.addAll(getRegionFractal(riverRx + dx, riverRz + dzx));
            }
         }

         boolean tooCloseToOtherMain = false;

         for (MeanderingPath other : nearbyRivers) {
            if (other != drainTarget && other.intersectDistanceSq(drainX, drainZ) < 400.0) {
               tooCloseToOtherMain = true;
               break;
            }
         }

         if (!tooCloseToOtherMain) {
            boolean tooCloseToAnother = false;
            List<MountainRiverPath> pathsToCheck = new ArrayList<>(paths);

            for (int dx = -3; dx <= 3; dx++) {
               for (int dzx = -3; dzx <= 3; dzx++) {
                  if (dx != 0 || dzx != 0) {
                     pathsToCheck.addAll(getMountainRegionPathsIfCached(rx + dx, rz + dzx));
                  }
               }
            }

            for (MountainRiverPath ap : pathsToCheck) {
               if (ap.nodeCount > 0) {
                  MountainRiverPath.RiverNodeData data = ap.getClosestNodeData(drainX, drainZ);
                  if (data.distance < 50.0) {
                     tooCloseToAnother = true;
                     break;
                  }
               }
            }

            if (!tooCloseToAnother) {
               List<MountainRiverPath> allOtherPaths = new ArrayList<>(paths);

               for (int dx = -3; dx <= 3; dx++) {
                  for (int dzxx = -3; dzxx <= 3; dzxx++) {
                     if (dx != 0 || dzxx != 0) {
                        allOtherPaths.addAll(getMountainRegionPathsIfCached(rx + dx, rz + dzxx));
                     }
                  }
               }

               MountainRiverPath newPath = new MountainRiverPath(
                  random,
                  drainX,
                  drainZ,
                  uphillAngle,
                  generator,
                  level,
                  randomState,
                  seaLevel,
                  allOtherPaths,
                  nearbyRivers,
                  drainY,
                  (Double)Config.MOUNTAIN_RIVER_BASE_WIDTH.get() + random.m_188500_() * (Double)Config.MOUNTAIN_RIVER_RANDOM_WIDTH.get()
               );
               boolean pathCollision = false;
               if (newPath.nodeCount > 0) {
                  for (MountainRiverPath otherx : allOtherPaths) {
                     if (otherx.nodeCount != 0) {
                        for (int ni = 0; ni < newPath.nodeCount && !pathCollision; ni++) {
                           MountainRiverPath.RiverNodeData otherData = otherx.getClosestNodeData(newPath.segmentsX[ni], newPath.segmentsZ[ni]);
                           if ((otherx != targetedMountainForCollisionCheck || ni >= 8) && otherData.distance < 30.0) {
                              pathCollision = true;
                              newPath.nodeCount = ni;
                              newPath.validNodeCount = Math.min(newPath.validNodeCount, ni);
                           }
                        }

                        if (pathCollision) {
                           break;
                        }
                     }
                  }
               }

               if (newPath.nodeCount > 15) {
                  if (!newPath.hitMainRiver) {
                     newPath.taperEnd();
                  }

                  paths.add(newPath);
                  List<MountainRiverPath> brOtherPaths = new ArrayList<>(paths);

                  for (int dx = -3; dx <= 3; dx++) {
                     for (int dzxxx = -3; dzxxx <= 3; dzxxx++) {
                        if (dx != 0 || dzxxx != 0) {
                           brOtherPaths.addAll(getMountainRegionPathsIfCached(rx + dx, rz + dzxxx));
                        }
                     }
                  }

                  newPath.resolveIntersections(brOtherPaths);
                  int branchMaxIdx = newPath.validNodeCount - 10;
                  if (branchMaxIdx > 5) {
                     List<Integer> validCids = new ArrayList<>();

                     for (int nix = 2; nix < branchMaxIdx; nix++) {
                        if (Math.abs(newPath.segmentsY[nix - 1] - newPath.segmentsY[nix + 1]) <= 8) {
                           validCids.add(nix);
                        }
                     }

                     if (!validCids.isEmpty()) {
                        int numBranches = 30 + random.m_188503_(15);

                        for (int branchIdx = 0; branchIdx < numBranches && !validCids.isEmpty(); branchIdx++) {
                           int pickIdx = random.m_188503_(validCids.size());
                           if (branchIdx == 0) {
                              int minIdx = validCids.get(0);
                              int nixx = 0;

                              while (nixx < validCids.size() && validCids.get(nixx) < minIdx + 20) {
                                 pickIdx = nixx++;
                              }

                              pickIdx = random.m_188503_(pickIdx + 1);
                           }

                           int bestBranchIdx = validCids.get(pickIdx);
                           validCids.removeIf(idx -> Math.abs(idx - bestBranchIdx) < 4);
                           double bx = newPath.segmentsX[bestBranchIdx];
                           double bz = newPath.segmentsZ[bestBranchIdx];
                           int by = newPath.segmentsY[bestBranchIdx];
                           Vec3 flow = newPath.getClosestNodeData(bx, bz).flowDir;
                           double brAngle = random.m_188500_() * Math.PI * 2.0;
                           if (flow.m_82556_() > 0.001) {
                              brAngle = Math.atan2(flow.f_82481_, flow.f_82479_)
                                 + Math.PI
                                 + (double)(random.m_188499_() ? 1 : -1) * (0.7 + random.m_188500_() * 0.4);
                           }

                           MountainRiverPath branchPath = new MountainRiverPath(
                              random,
                              bx,
                              bz,
                              brAngle,
                              generator,
                              level,
                              randomState,
                              seaLevel,
                              brOtherPaths,
                              nearbyRivers,
                              by,
                              (Double)Config.BRANCH_1ST_DEGREE_BASE_WIDTH.get() + random.m_188500_() * (Double)Config.BRANCH_1ST_DEGREE_RANDOM_WIDTH.get()
                           );
                           if (branchPath.nodeCount > 15) {
                              boolean branchCollision = false;

                              for (MountainRiverPath otherPath : brOtherPaths) {
                                 if (otherPath.nodeCount != 0) {
                                    for (int nixx = 0; nixx < branchPath.nodeCount && !branchCollision; nixx++) {
                                       MountainRiverPath.RiverNodeData od = otherPath.getClosestNodeData(branchPath.segmentsX[nixx], branchPath.segmentsZ[nixx]);
                                       if ((otherPath != newPath || nixx >= 5) && od.distance < 9.0) {
                                          branchCollision = true;
                                       }
                                    }

                                    if (branchCollision) {
                                       break;
                                    }
                                 }
                              }

                              if (!branchCollision && nearbyRivers != null) {
                                 for (int nixxx = 0; nixxx < branchPath.nodeCount && !branchCollision; nixxx++) {
                                    for (MeanderingPath mr : nearbyRivers) {
                                       if (mr.intersectDistanceSq(branchPath.segmentsX[nixxx], branchPath.segmentsZ[nixxx])
                                          < (mr.width + 10.0) * (mr.width + 10.0)) {
                                          branchCollision = true;
                                          break;
                                       }
                                    }
                                 }
                              }

                              if (!branchCollision) {
                                 if (!branchPath.hitMainRiver) {
                                    branchPath.taperEnd();
                                 }

                                 paths.add(branchPath);
                                 brOtherPaths.add(branchPath);
                                 branchPath.resolveIntersections(brOtherPaths);
                                 int subBranchMaxIdx = branchPath.validNodeCount - 10;
                                 if (subBranchMaxIdx > 5) {
                                    List<Integer> validSbCids = new ArrayList<>();

                                    for (int nixxx = 2; nixxx < subBranchMaxIdx; nixxx++) {
                                       if (Math.abs(branchPath.segmentsY[nixxx - 1] - branchPath.segmentsY[nixxx + 1]) <= 8) {
                                          validSbCids.add(nixxx);
                                       }
                                    }

                                    if (!validSbCids.isEmpty()) {
                                       int numSubBranches = 25 + random.m_188503_(15);

                                       for (int sb = 0; sb < numSubBranches && !validSbCids.isEmpty(); sb++) {
                                          int sbIdx = validSbCids.get(random.m_188503_(validSbCids.size()));
                                          validSbCids.removeIf(idx -> Math.abs(idx - sbIdx) < 1);
                                          double sbx = branchPath.segmentsX[sbIdx];
                                          double sbz = branchPath.segmentsZ[sbIdx];
                                          int sby = branchPath.segmentsY[sbIdx];
                                          Vec3 sbflow = branchPath.getClosestNodeData(sbx, sbz).flowDir;
                                          double sbAngle = random.m_188500_() * Math.PI * 2.0;
                                          if (sbflow.m_82556_() > 0.001) {
                                             sbAngle = Math.atan2(sbflow.f_82481_, sbflow.f_82479_)
                                                + Math.PI
                                                + (double)(random.m_188499_() ? 1 : -1) * (0.7 + random.m_188500_() * 0.4);
                                          }

                                          double sbWidth = (Double)Config.BRANCH_2ND_DEGREE_BASE_WIDTH.get()
                                             + random.m_188500_() * (Double)Config.BRANCH_2ND_DEGREE_RANDOM_WIDTH.get();
                                          if (random.m_188503_(100) < 40) {
                                             sbWidth = (Double)Config.BRANCH_1ST_DEGREE_BASE_WIDTH.get() * 0.88
                                                + random.m_188500_() * (Double)Config.BRANCH_1ST_DEGREE_RANDOM_WIDTH.get() * 0.8;
                                          }

                                          MountainRiverPath subBranchPath = new MountainRiverPath(
                                             random, sbx, sbz, sbAngle, generator, level, randomState, seaLevel, brOtherPaths, nearbyRivers, sby, sbWidth
                                          );
                                          if (subBranchPath.nodeCount > 5) {
                                             boolean sbCollision = false;

                                             for (MountainRiverPath op : brOtherPaths) {
                                                if (op.nodeCount != 0) {
                                                   for (int nixxxx = 0; nixxxx < subBranchPath.nodeCount && !sbCollision; nixxxx++) {
                                                      if ((op != branchPath || nixxxx >= 5)
                                                         && op.getClosestNodeData(subBranchPath.segmentsX[nixxxx], subBranchPath.segmentsZ[nixxxx]).distance
                                                            < 9.0) {
                                                         sbCollision = true;
                                                      }
                                                   }
                                                }
                                             }

                                             if (!sbCollision && nearbyRivers != null) {
                                                for (int nixxxxx = 0; nixxxxx < subBranchPath.nodeCount && !sbCollision; nixxxxx++) {
                                                   for (MeanderingPath mrx : nearbyRivers) {
                                                      if (mrx.intersectDistanceSq(subBranchPath.segmentsX[nixxxxx], subBranchPath.segmentsZ[nixxxxx])
                                                         < (mrx.width + 10.0) * (mrx.width + 10.0)) {
                                                         sbCollision = true;
                                                         break;
                                                      }
                                                   }
                                                }
                                             }

                                             if (!sbCollision) {
                                                if (!subBranchPath.hitMainRiver) {
                                                   subBranchPath.taperEnd();
                                                }

                                                paths.add(subBranchPath);
                                                brOtherPaths.add(subBranchPath);
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return paths;
   }

   public static HydrologyManager.MountainRiverContext evaluateMountainRiverContext(
      double x, double z, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState, boolean useCacheOnly
   ) {
      int rx = (int)Math.floor(x / 256.0);
      int rz = (int)Math.floor(z / 256.0);
      HydrologyManager.MountainRiverContext ctx = MOUNTAIN_RIVER_CONTEXT.get();
      ctx.distance = Double.MAX_VALUE;
      ctx.width = 3.0;
      ctx.bestPath = null;
      ctx.bestY = 0;
      ctx.bestNodeIndex = -1;
      ctx.flowDir = Vec3.f_82478_;
      List<MountainRiverPath> allPaths = new ArrayList<>();

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            allPaths.addAll(
               useCacheOnly ? getMountainRegionPathsIfCached(rx + dx, rz + dz) : getMountainRegionPaths(rx + dx, rz + dz, generator, level, randomState)
            );
         }
      }

      boolean ctxIsWater = false;

      for (MountainRiverPath path : allPaths) {
         path.resolveIntersections(allPaths);
         MountainRiverPath.RiverNodeData data = path.getClosestNodeData(x, z);
         boolean isWater = data.distance < data.width;
         if (isWater && !ctxIsWater) {
            ctxIsWater = true;
            ctx.distance = data.distance;
            ctx.width = data.width;
            ctx.bestPath = path;
            ctx.bestY = data.y;
            ctx.bestNodeIndex = data.nodeIndex;
            ctx.flowDir = data.flowDir;
         } else if (isWater == ctxIsWater && data.distance < ctx.distance) {
            ctx.distance = data.distance;
            ctx.width = data.width;
            ctx.bestPath = path;
            ctx.bestY = data.y;
            ctx.bestNodeIndex = data.nodeIndex;
            ctx.flowDir = data.flowDir;
         }
      }

      return ctx;
   }

   public static boolean isRiverOrWallBlock(double x, int y, double z) {
      HydrologyManager.MountainRiverContext mCtx = evaluateMountainRiverContext(x, z, null, null, null, true);
      if (mCtx.bestPath != null) {
         double baseBankWidth = 8.0;
         double baseSegmentWidth = mCtx.bestPath.segmentWidths.length > 0 ? mCtx.bestPath.segmentWidths[0] : 1.0;
         if (baseSegmentWidth < 0.1) {
            baseSegmentWidth = 1.0;
         }

         double bankWidth = baseBankWidth * (mCtx.width / baseSegmentWidth);
         if (bankWidth < 5.0) {
            bankWidth = 5.0;
         }

         double outerBlendWidth = Math.max(15.0, bankWidth * 2.5);
         if (mCtx.distance < mCtx.width + bankWidth + outerBlendWidth && y >= mCtx.bestY - 8 && y <= mCtx.bestY + 60) {
            return true;
         }
      }

      int rx = (int)Math.floor(x / 640.0);
      int rz = (int)Math.floor(z / 640.0);

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (MeanderingPath path : getRegionFractal(rx + dx, rz + dz)) {
               double rawDistance = Math.sqrt(path.intersectDistanceSq(x, z));
               double jitter = getRiverJitter(x, z);
               double distance = Math.max(0.0, rawDistance + jitter * (path.width / 10.0));
               if (distance < path.width + 25.0) {
                  int riverY = WORLD_SEA_LEVEL - 1;
                  if (y >= riverY - 10 && y <= riverY + 65) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public static HydrologyManager.RiverContext evaluateRiverContext(double x, double z) {
      int rx = (int)Math.floor(x / 640.0);
      int rz = (int)Math.floor(z / 640.0);
      HydrologyManager.RiverContext ctx = RIVER_CONTEXT.get();
      ctx.distance = Double.MAX_VALUE;
      ctx.width = 10.0;
      ctx.isTributary = false;
      ctx.isCaveRiver = false;
      ctx.bestFractal = null;
      double minRatio = Double.MAX_VALUE;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (MeanderingPath path : getRegionFractal(rx + dx, rz + dz)) {
               double dSq = path.intersectDistanceSq(x, z);
               double dist = Math.sqrt(dSq);
               double ratio = dist / path.width;
               if (ratio < minRatio) {
                  minRatio = ratio;
                  ctx.distance = dist;
                  ctx.width = path.width;
                  ctx.isTributary = path.isTributary;
                  ctx.isCaveRiver = path.isCaveRiver;
                  ctx.bestFractal = path;
               }
            }
         }
      }

      return ctx;
   }

   public static int getTrueTerrainHeight(double x, double z, int baseHeight, int seaLevel) {
      HydrologyManager.RiverCarving carving = calculateRiverCarving(x, z, baseHeight, seaLevel, null, null, null);
      return carving.modifies && carving.waterLevel > carving.targetY && !carving.isMountainRiverWall ? carving.waterLevel : carving.targetY;
   }

   public static HydrologyManager.RiverCarving calculateRiverCarving(
      double x, double z, int originalY, int seaLevel, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState
   ) {
      HydrologyManager.RiverCarving result = new HydrologyManager.RiverCarving();
      result.targetY = originalY;
      result.waterLevel = seaLevel - 1;
      result.cavernRoofY = -999;
      result.modifies = false;
      result.isPillar = false;
      result.isMountainRiver = false;
      result.isMountainRiverWall = false;
      result.wallTopY = -999;
      result.distanceFromCenter = Double.MAX_VALUE;
      result.channelWidth = 0.0;
      boolean skipMainRiver = originalY < seaLevel - 4;
      int rx = (int)Math.floor(x / 640.0);
      int rz = (int)Math.floor(z / 640.0);
      double jitter = getRiverJitter(x, z);
      double floorNoise = getRiverBedNoise(x, z);
      if (!skipMainRiver) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               for (MeanderingPath path : getRegionFractal(rx + dx, rz + dz)) {
                  double rawDistance = Math.sqrt(path.intersectDistanceSq(x, z));
                  double maxRadius = path.width;
                  double distance = Math.max(0.0, rawDistance + jitter * (path.width / 10.0));
                  double baselineY = (double)(seaLevel - 1);
                  double heightDiffForWidth = (double)originalY - baselineY;
                  double widthFactor = Math.min(1.0, Math.max(0.0, (heightDiffForWidth - 3.0) / 10.0));
                  double tunnelFactor = Math.min(1.0, Math.max(0.0, (heightDiffForWidth - 16.0) / 8.0));
                  HydrologyManager.MountainRiverContext mCtx = evaluateMountainRiverContext(x, z, generator, level, randomState, generator == null);
                  if (mCtx.bestPath != null) {
                     double distToMountainRiver = mCtx.distance - mCtx.width;
                     if (distToMountainRiver < 25.0 && distToMountainRiver > -10.0) {
                        double forceTunnel;
                        if (distToMountainRiver < 15.0) {
                           forceTunnel = 1.0;
                        } else {
                           forceTunnel = 1.0 - (distToMountainRiver - 15.0) / 10.0;
                        }

                        double mRiverHeightAboveSea = (double)Math.max(0, mCtx.bestY - (seaLevel - 1));
                        double heightFade = Math.min(1.0, mRiverHeightAboveSea / 8.0);
                        double nodeFade = Math.min(1.0, (double)mCtx.bestNodeIndex / 15.0);
                        double combinedFade = Math.max(heightFade, nodeFade);
                        forceTunnel *= combinedFade;
                        tunnelFactor = Math.max(tunnelFactor, forceTunnel);
                     }
                  }

                  double bankNoise = RIVER_BED_NOISE.m_75464_(x * 0.05, z * 0.05) * 3.0;
                  double baseWidth = 16.0 * (1.0 - widthFactor) + 4.0 * widthFactor;
                  double bankMultiplier = 1.0 - Math.min(1.0, tunnelFactor * 1.5);
                  double targetBankWidth = (baseWidth + bankNoise) * bankMultiplier;
                  if (mCtx.bestPath != null) {
                     double distToMouth = mCtx.distance;
                     double mRiverHeightAboveSea = (double)Math.max(0, mCtx.bestY - (seaLevel - 1));
                     if (distToMouth < 25.0 && mRiverHeightAboveSea < 8.0 && mCtx.bestNodeIndex < 12) {
                        double distFade = Math.max(0.0, 1.0 - distToMouth / 25.0);
                        double heightFadeMouth = Math.max(0.0, 1.0 - mRiverHeightAboveSea / 8.0);
                        double mouthNodeFade = Math.max(0.0, 1.0 - (double)mCtx.bestNodeIndex / 12.0);
                        double mouthFlare = distFade * heightFadeMouth * mouthNodeFade;
                        targetBankWidth = Math.max(targetBankWidth, 12.0 * mouthFlare);
                     }
                  }

                  if (targetBankWidth < 0.0) {
                     targetBankWidth = 0.0;
                  }

                  if (distance < maxRadius + targetBankWidth || distance < maxRadius) {
                     double totalWidth = maxRadius + targetBankWidth;
                     double totalNormDist = totalWidth > 0.0 ? Math.min(1.0, distance / totalWidth) : 1.0;
                     double tunnelArch = Math.cos(totalNormDist * Math.PI / 2.0);
                     double canyonArch = 1.0 - Math.pow(totalNormDist, 4.0);
                     double arch = canyonArch * (1.0 - tunnelFactor) + tunnelArch * tunnelFactor;
                     double canyonNoise = Math.max(0.0, RIVER_BED_NOISE.m_75464_(x * 0.02, z * 0.02));
                     double openH = Math.max(20.0, heightDiffForWidth + 15.0);
                     double tunnelH = (double)((Integer)Config.NORMAL_RIVER_TUNNEL_HEIGHT.get()).intValue() + 4.0 * canyonNoise;
                     double H = openH * (1.0 - tunnelFactor) + tunnelH * tunnelFactor;
                     if (distance < result.distanceFromCenter) {
                        result.distanceFromCenter = distance;
                        result.channelWidth = maxRadius;
                     }

                     int absoluteRoofY = (int)Math.floor(baselineY + H * arch);
                     if (distance < maxRadius) {
                        result.isMainRiverWater = true;
                        result.modifies = true;
                        if (tunnelFactor >= 0.99) {
                           int hash = (int)(x * 31337.0 + z * 42069.0);
                           hash ^= hash >> 16;
                           if (Math.abs(hash % 1000) < 2) {
                              result.isPillar = true;
                           }
                        }

                        double normDist = maxRadius > 0.0 ? distance / maxRadius : 1.0;
                        double roundFactor = 1.0 - Math.sqrt(Math.max(0.0, 1.0 - normDist * normDist));
                        double clampedFloorNoise = floorNoise * Math.max(0.0, 1.0 - normDist * 2.0);
                        double riverHeight = (double)(seaLevel - 6) + roundFactor * 5.0 + clampedFloorNoise;
                        int localTargetY = (int)Math.floor(Math.min(riverHeight, (double)originalY));
                        if (absoluteRoofY < originalY - 2 && tunnelFactor > 0.8) {
                           double sNoise = SPELEOTHEM_NOISE.m_75464_(x * 0.4, z * 0.4);
                           if (sNoise > 0.65) {
                              localTargetY += (int)((sNoise - 0.65) * 12.0);
                           }

                           if (sNoise < -0.65) {
                              absoluteRoofY -= (int)((Math.abs(sNoise) - 0.65) * 12.0);
                           }
                        }

                        result.targetY = Math.min(result.targetY, localTargetY);
                        result.cavernRoofY = Math.max(result.cavernRoofY, absoluteRoofY);
                     } else if (targetBankWidth > 0.0) {
                        result.modifies = true;
                        double t = (distance - maxRadius) / targetBankWidth;
                        if (t > 1.0) {
                           t = 1.0;
                        }

                        double smoothstep = t * t * (3.0 - 2.0 * t);
                        int slopeY = (int)Math.floor(baselineY + heightDiffForWidth * smoothstep);
                        slopeY = Math.min(slopeY, originalY);
                        result.targetY = Math.min(result.targetY, slopeY);
                        result.cavernRoofY = Math.max(result.cavernRoofY, absoluteRoofY);
                     }
                  }
               }
            }
         }
      }

      boolean isMountainWater = false;
      if (generator != null && level != null && randomState != null) {
         for (int dx = -2; dx <= 2; dx++) {
            label244:
            for (int dz = -2; dz <= 2; dz++) {
               int mrx = (int)Math.floor(x / 256.0) + dx;
               int mrz = (int)Math.floor(z / 256.0) + dz;
               Iterator var22 = getMountainRegionPaths(mrx, mrz, generator, level, randomState).iterator();

               while (true) {
                  MountainRiverPath.RiverNodeData data;
                  MountainRiverPath mountainPath;
                  while (true) {
                     if (!var22.hasNext()) {
                        continue label244;
                     }

                     mountainPath = (MountainRiverPath)var22.next();
                     data = mountainPath.getClosestNodeData(x, z);
                     if (!result.isMainRiverWater || !(data.distance >= data.width) || result.cavernRoofY >= originalY - 2 && result.targetY > seaLevel - 1) {
                        if (!skipMainRiver) {
                           break;
                        }

                        boolean inMainRiverZone = false;
                        int qrx = (int)Math.floor(x / 640.0);
                        int qrz = (int)Math.floor(z / 640.0);

                        label236:
                        for (int qdx = -1; qdx <= 1; qdx++) {
                           for (int qdz = -1; qdz <= 1; qdz++) {
                              for (MeanderingPath mpath : getRegionFractal(qrx + qdx, qrz + qdz)) {
                                 if (mpath.intersectDistanceSq(x, z) < (mpath.width + 15.0) * (mpath.width + 15.0)) {
                                    inMainRiverZone = true;
                                    break label236;
                                 }
                              }
                           }
                        }

                        if (!inMainRiverZone) {
                           break;
                        }
                     }
                  }

                  double baseBankWidth = 8.0;
                  double baseSegmentWidth = mountainPath.segmentWidths.length > 0 ? mountainPath.segmentWidths[0] : 1.0;
                  if (baseSegmentWidth < 0.1) {
                     baseSegmentWidth = 1.0;
                  }

                  double bankWidth = baseBankWidth * (data.width / baseSegmentWidth);
                  if (bankWidth < 5.0) {
                     bankWidth = 5.0;
                  }

                  if (data.distance < data.width + bankWidth) {
                     result.modifies = true;
                     result.isMountainRiver = true;
                     double localHeightDiff = (double)(originalY - data.y);
                     double localTunnelFactor = Math.min(1.0, Math.max(0.0, (localHeightDiff - 14.0) / 8.0));
                     double canyonWallDepth = (double)(originalY - seaLevel);
                     if (canyonWallDepth > 10.0) {
                        double distToMainRiverEdge = result.distanceFromCenter - result.channelWidth;
                        if (distToMainRiverEdge < 15.0 && distToMainRiverEdge > -5.0) {
                           double forceTunnel = 1.0 - Math.max(0.0, distToMainRiverEdge / 15.0);
                           double wallSteepness = Math.min(1.0, (canyonWallDepth - 10.0) / 5.0);
                           localTunnelFactor = Math.max(localTunnelFactor, forceTunnel * wallSteepness);
                        }
                     }

                     double distT = Math.min(1.0, data.distance / (data.width + bankWidth));
                     double fullArch = Math.cos(distT * Math.PI / 2.0);
                     int baseTunnelRoof = data.y + 4 + (int)((double)((Integer)Config.MOUNTAIN_RIVER_TUNNEL_HEIGHT.get()).intValue() * fullArch);
                     if (data.distance < data.width) {
                        isMountainWater = true;
                        result.isMountainRiverWall = false;
                        double depthProfile = 1.0 - data.distance / data.width;
                        int depth = 1 + (int)(2.0 * depthProfile);
                        int localTargetY = data.y - depth;
                        int targetWaterLevel = data.y;
                        if (result.isMainRiverWater) {
                           targetWaterLevel = Math.min(targetWaterLevel, seaLevel - 1);
                        }

                        result.waterLevel = Math.max(result.waterLevel, targetWaterLevel);
                        result.targetY = Math.min(result.targetY, localTargetY);
                        result.cavernRoofY = Math.max(result.cavernRoofY, baseTunnelRoof);
                        if (data.distance < result.distanceFromCenter) {
                           result.distanceFromCenter = data.distance;
                           result.channelWidth = data.width;
                        }
                     } else {
                        if (!isMountainWater) {
                           result.isMountainRiverWall = true;
                        }

                        double t = (data.distance - data.width) / bankWidth;
                        double smooth = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
                        double wallNoise = RIVER_BED_NOISE.m_75464_(x * 0.15, z * 0.15) * 1.5 * smooth;
                        int effectiveSurfaceY = result.modifies ? Math.min(result.targetY, originalY) : originalY;
                        if (result.modifies) {
                           Math.max(result.cavernRoofY, effectiveSurfaceY);
                        }

                        int slopeY;
                        if (originalY >= data.y) {
                           double valleyDepth = 4.0 * localTunnelFactor + (double)(effectiveSurfaceY - data.y) * (1.0 - localTunnelFactor);
                           double valleyFloor = (double)data.y + valleyDepth * smooth * smooth;
                           slopeY = (int)(valleyFloor + wallNoise);
                        } else if (t < 0.65) {
                           slopeY = data.y;
                        } else {
                           double edgeT = (t - 0.65) / 0.35;
                           double edgeSmooth = edgeT * edgeT * edgeT * (edgeT * (edgeT * 6.0 - 15.0) + 10.0);
                           slopeY = Math.max(originalY, data.y + (int)((double)(originalY - data.y) * edgeSmooth));
                        }

                        if (originalY >= data.y) {
                           result.wallTopY = Math.max(result.wallTopY, slopeY);
                           result.targetY = Math.min(result.targetY, slopeY);
                        } else {
                           result.wallTopY = Math.max(result.wallTopY, Math.max(slopeY, data.y));
                           if (!isMountainWater) {
                              result.targetY = Math.max(result.targetY, slopeY);
                           }
                        }

                        int tunnelRoof = baseTunnelRoof + (int)wallNoise;
                        result.cavernRoofY = Math.max(result.cavernRoofY, tunnelRoof);
                     }
                  } else if (originalY < data.y) {
                     double outerBlendWidth = Math.max(15.0, bankWidth * 2.5);
                     if (data.distance < data.width + bankWidth + outerBlendWidth) {
                        result.modifies = true;
                        result.isMountainRiver = true;
                        if (!isMountainWater) {
                           result.isMountainRiverWall = true;
                        }

                        double blendT = (data.distance - (data.width + bankWidth)) / outerBlendWidth;
                        double blendSmooth = blendT * blendT * blendT * (blendT * (blendT * 6.0 - 15.0) + 10.0);
                        double wallNoisex = RIVER_BED_NOISE.m_75464_(x * 0.15, z * 0.15) * 1.5 * blendSmooth * (1.0 - blendSmooth);
                        int blendedY = (int)((double)data.y + (double)(originalY - data.y) * blendSmooth + wallNoisex);
                        blendedY = Math.max(originalY, blendedY);
                        result.wallTopY = Math.max(result.wallTopY, blendedY);
                        result.targetY = Math.min(result.targetY, blendedY);
                     }
                  }
               }
            }
         }
      }

      if (isMountainWater) {
         result.isMountainRiverWall = false;
      }

      return result;
   }

   public static double getRiverCarve(double x, double y, double z) {
      int rx = (int)Math.floor(x / 640.0);
      int rz = (int)Math.floor(z / 640.0);
      double minCarve = 0.0;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (MeanderingPath path : getRegionFractal(rx + dx, rz + dz)) {
               double rawDistSq = path.intersectDistanceSq(x, z);
               if (!(rawDistSq > (path.width + 15.0) * (path.width + 15.0))) {
                  double rawDistance = Math.sqrt(rawDistSq);
                  double jitter = Math.sin(x * 0.08) * Math.cos(z * 0.08) * 1.5;
                  jitter += Math.sin(x * 0.04 + z * 0.04) * 0.7;
                  jitter *= path.width / 10.0;
                  double distance = Math.max(0.0, rawDistance + jitter);
                  if (distance < path.width) {
                     double factor = distance / path.width;
                     double smoothFactor = factor * factor * (3.0 - 2.0 * factor);
                     double carve = (smoothFactor - 1.0) * 4.0;
                     if (y > 90.0) {
                        double attenuation = Math.max(0.0, 1.0 - (y - 90.0) / 40.0);
                        carve *= attenuation;
                     }

                     if (carve < minCarve) {
                        minCarve = carve;
                     }
                  }
               }
            }
         }
      }

      return minCarve;
   }

   public static double getRiverBedNoise(double x, double z) {
      return RIVER_BED_NOISE.m_75464_(x * 0.05, z * 0.05) * 1.5;
   }

   public static double getRiverJitter(double x, double z) {
      double jitter = Math.sin(x * 0.04 + z * 0.02) * 0.8;
      return jitter + Math.sin(x * -0.02 + z * 0.04) * 0.6;
   }

   public static Vec3 getRiverFlow(double x, int y, double z) {
      return getRiverFlow(x, y, z, null);
   }

   public static Vec3 getRiverFlow(double x, int y, double z, Level level) {
      if (level != null) {
         BlockPos pos = new BlockPos((int)x, y, (int)z);
         if (isOceanAt(level, pos)) {
            return Vec3.f_82478_;
         }
      }

      ChunkGenerator generator = null;
      RandomState randomState = null;
      boolean useCacheOnly = true;
      if (level instanceof ServerLevel serverLevel) {
         generator = serverLevel.m_7726_().m_8481_();
         randomState = serverLevel.m_7726_().m_214994_();
         useCacheOnly = false;
      }

      HydrologyManager.MountainRiverContext mountainCtx = evaluateMountainRiverContext(x, z, generator, level, randomState, useCacheOnly);
      if (mountainCtx.bestPath != null && mountainCtx.distance < mountainCtx.width) {
         MountainRiverPath.RiverNodeData data = mountainCtx.bestPath.getClosestNodeData(x, z);
         if (y >= data.y - 4 && y <= data.y + 1) {
            Vec3 mountainFlow = data.flowDir;
            double slopeBoost = 1.0;
            MountainRiverPath mPathFlow = mountainCtx.bestPath;
            if (data.nodeIndex > 0 && data.nodeIndex < mPathFlow.nodeCount - 1) {
               int yDiff = Math.abs(mPathFlow.segmentsY[data.nodeIndex] - mPathFlow.segmentsY[Math.max(0, data.nodeIndex - 1)]);
               if (yDiff > 0) {
                  slopeBoost = 1.0 + (double)yDiff * 0.5;
               }
            }

            mountainFlow = mountainFlow.m_82490_(slopeBoost);
            MountainRiverPath mPath = mountainCtx.bestPath;
            double toDrainDist = Math.sqrt((x - mPath.segmentsX[0]) * (x - mPath.segmentsX[0]) + (z - mPath.segmentsZ[0]) * (z - mPath.segmentsZ[0]));
            double totalLen = 0.0;

            for (int i = 0; i < mPath.nodeCount - 1; i++) {
               double sdx = mPath.segmentsX[i + 1] - mPath.segmentsX[i];
               double sdz = mPath.segmentsZ[i + 1] - mPath.segmentsZ[i];
               totalLen += Math.sqrt(sdx * sdx + sdz * sdz);
            }

            double drainProximity = totalLen > 0.0 ? toDrainDist / totalLen : 1.0;
            if (drainProximity < 0.15) {
               HydrologyManager.RiverContext parentCtx = evaluateRiverContext(x, z);
               if (parentCtx.bestFractal != null && parentCtx.distance < parentCtx.width) {
                  Vec3 parentFlow = parentCtx.bestFractal.getFlowDir(x, z);
                  double blendWeight = drainProximity / 0.15;
                  double mAngle = Math.atan2(mountainFlow.f_82481_, mountainFlow.f_82479_);
                  double pAngle = Math.atan2(parentFlow.f_82481_, parentFlow.f_82479_);
                  double diff = pAngle - mAngle;

                  while (diff < -Math.PI) {
                     diff += Math.PI * 2;
                  }

                  while (diff >= Math.PI) {
                     diff -= Math.PI * 2;
                  }

                  double blended = mAngle + diff * (1.0 - blendWeight);
                  return new Vec3(Math.cos(blended), 0.0, Math.sin(blended));
               }
            }

            return mountainFlow;
         }
      }

      HydrologyManager.RiverContext ctx = evaluateRiverContext(x, z);
      if (ctx.isCaveRiver || y >= WORLD_SEA_LEVEL - 6 && y <= WORLD_SEA_LEVEL + 1) {
         if (ctx.bestFractal != null) {
            double rawDistance = ctx.distance;
            double jitter = getRiverJitter(x, z);
            jitter *= ctx.width / 10.0;
            double distance = Math.max(0.0, rawDistance + jitter);
            if (distance < ctx.width * 0.9) {
               int rx = (int)Math.floor(x / 640.0);
               int rz = (int)Math.floor(z / 640.0);
               double sinSum = 0.0;
               double cosSum = 0.0;
               double totalWeight = 0.0;
               double minRatioFlow = Double.MAX_VALUE;

               for (int dx = -1; dx <= 1; dx++) {
                  for (int dz2 = -1; dz2 <= 1; dz2++) {
                     for (MeanderingPath path : getRegionFractal(rx + dx, rz + dz2)) {
                        if (!path.isOutOfBounds(x, z)) {
                           double dSq = path.intersectDistanceSq(x, z);
                           if (!(dSq >= path.width * 2.0 * path.width * 2.0)) {
                              double ratio = Math.sqrt(dSq) / path.width;
                              if (ratio < minRatioFlow) {
                                 minRatioFlow = ratio;
                              }
                           }
                        }
                     }
                  }
               }

               double ratioThreshold = minRatioFlow * 1.3;

               for (int dx = -1; dx <= 1; dx++) {
                  for (int dz2 = -1; dz2 <= 1; dz2++) {
                     for (MeanderingPath pathx : getRegionFractal(rx + dx, rz + dz2)) {
                        if (!pathx.isOutOfBounds(x, z)) {
                           double dSq = pathx.intersectDistanceSq(x, z);
                           if (!(dSq >= pathx.width * 2.0 * pathx.width * 2.0)) {
                              double d = Math.sqrt(dSq);
                              double ratio = d / pathx.width;
                              if (!(ratio > ratioThreshold)) {
                                 double normDist = Math.min(1.0, d / pathx.width);
                                 double w = Math.pow(1.0 - normDist, 2.0);
                                 double drainX = pathx.segments[pathx.segments.length - 2];
                                 double drainZ = pathx.segments[pathx.segments.length - 1];
                                 double srcX = pathx.segments[0];
                                 double srcZ = pathx.segments[1];
                                 double totalLenSq = (drainX - srcX) * (drainX - srcX) + (drainZ - srcZ) * (drainZ - srcZ);
                                 double toDrainSq = (drainX - x) * (drainX - x) + (drainZ - z) * (drainZ - z);
                                 double drainProximity = totalLenSq > 0.0 ? Math.sqrt(toDrainSq / totalLenSq) : 1.0;
                                 double drainFade = Math.min(1.0, drainProximity / 0.4);
                                 w *= drainFade;
                                 if (w > 0.0) {
                                    Vec3 flowVec = pathx.getFlowDir(x, z);
                                    double angle = Math.atan2(flowVec.f_82481_, flowVec.f_82479_);
                                    cosSum += Math.cos(angle) * w;
                                    sinSum += Math.sin(angle) * w;
                                    totalWeight += w;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (totalWeight > 0.0) {
                  double blendedAngle = Math.atan2(sinSum, cosSum);
                  return new Vec3(Math.cos(blendedAngle), 0.0, Math.sin(blendedAngle));
               }

               return ctx.bestFractal.getFlowDir(x, z);
            }
         }

         return Vec3.f_82478_;
      } else {
         return Vec3.f_82478_;
      }
   }

   public static Vec3 findNearestRiverNode(double px, double pz) {
      int rx = (int)Math.floor(px / 640.0);
      int rz = (int)Math.floor(pz / 640.0);
      double minDist = Double.MAX_VALUE;
      double bestX = px;
      double bestZ = pz;

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (MeanderingPath fractal : getRegionFractal(rx + dx, rz + dz)) {
               for (int i = 0; i < fractal.segments.length - 2; i += 2) {
                  double sx = fractal.segments[i];
                  double sz = fractal.segments[i + 1];
                  double ex = fractal.segments[i + 2];
                  double ez = fractal.segments[i + 3];
                  double segmentDx = ex - sx;
                  double segmentDz = ez - sz;
                  double len2 = segmentDx * segmentDx + segmentDz * segmentDz;
                  double t = 0.0;
                  if (len2 != 0.0) {
                     t = Math.max(0.0, Math.min(1.0, ((px - sx) * segmentDx + (pz - sz) * segmentDz) / len2));
                  }

                  double closestX = sx + t * segmentDx;
                  double closestZ = sz + t * segmentDz;
                  double d = (px - closestX) * (px - closestX) + (pz - closestZ) * (pz - closestZ);
                  if (d < minDist) {
                     minDist = d;
                     bestX = closestX;
                     bestZ = closestZ;
                  }
               }
            }
         }
      }

      return new Vec3((double)((int)bestX), 0.0, (double)((int)bestZ));
   }

   public static boolean isNearRiver(int x, int z, int radius, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState) {
      HydrologyManager.RiverContext riverCtx = evaluateRiverContext((double)x, (double)z);
      if (riverCtx.distance < riverCtx.width + (double)radius + 10.0) {
         return true;
      } else {
         HydrologyManager.MountainRiverContext mountainCtx = evaluateMountainRiverContext((double)x, (double)z, generator, level, randomState, false);
         if (mountainCtx.bestPath != null) {
            double baseBankWidth = 8.0;
            double baseSegmentWidth = mountainCtx.bestPath.segmentWidths.length > 0 ? mountainCtx.bestPath.segmentWidths[0] : 1.0;
            if (baseSegmentWidth < 0.1) {
               baseSegmentWidth = 1.0;
            }

            double bankWidth = baseBankWidth * (mountainCtx.width / baseSegmentWidth);
            if (bankWidth < 5.0) {
               bankWidth = 5.0;
            }

            if (mountainCtx.distance < mountainCtx.width + bankWidth + (double)radius + 10.0) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean isTooCloseToRiver(
      int minX, int maxX, int minZ, int maxZ, int minY, int maxY, ChunkGenerator generator, LevelHeightAccessor level, RandomState randomState
   ) {
      int[] xs = new int[]{minX, maxX, (minX + maxX) / 2};
      int[] zs = new int[]{minZ, maxZ, (minZ + maxZ) / 2};

      for (int x : xs) {
         for (int z : zs) {
            HydrologyManager.RiverContext riverCtx = evaluateRiverContext((double)x, (double)z);
            if (riverCtx.distance < riverCtx.width) {
               int riverY = getSeaLevel() - 1;
               if (Math.abs(minY - riverY) <= 70 || Math.abs(maxY - riverY) <= 70 || minY <= riverY && maxY >= riverY) {
                  return true;
               }
            }

            HydrologyManager.MountainRiverContext mountainCtx = evaluateMountainRiverContext((double)x, (double)z, generator, level, randomState, false);
            if (mountainCtx.bestPath != null) {
               double baseBankWidth = 8.0;
               double baseSegmentWidth = mountainCtx.bestPath.segmentWidths.length > 0 ? mountainCtx.bestPath.segmentWidths[0] : 1.0;
               if (baseSegmentWidth < 0.1) {
                  baseSegmentWidth = 1.0;
               }

               double bankWidth = baseBankWidth * (mountainCtx.width / baseSegmentWidth);
               if (bankWidth < 5.0) {
                  bankWidth = 5.0;
               }

               if (mountainCtx.distance < mountainCtx.width + bankWidth) {
                  int riverY = mountainCtx.bestY;
                  if (Math.abs(minY - riverY) <= 70 || Math.abs(maxY - riverY) <= 70 || minY <= riverY && maxY >= riverY) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public static class MountainRiverContext {
      public double distance;
      public double width;
      public MountainRiverPath bestPath;
      public int bestY;
      public int bestNodeIndex;
      public Vec3 flowDir;
   }

   public static class RiverCarving {
      public int targetY;
      public int waterLevel;
      public int cavernRoofY;
      public boolean modifies;
      public boolean isPillar;
      public boolean isMountainRiver = false;
      public boolean isMountainRiverWall = false;
      public boolean isMainRiverWater = false;
      public int wallTopY;
      public double distanceFromCenter = Double.MAX_VALUE;
      public double channelWidth = 0.0;
   }

   public static class RiverContext {
      public double distance;
      public double width;
      public boolean isTributary;
      public boolean isCaveRiver;
      public MeanderingPath bestFractal;
   }
}
