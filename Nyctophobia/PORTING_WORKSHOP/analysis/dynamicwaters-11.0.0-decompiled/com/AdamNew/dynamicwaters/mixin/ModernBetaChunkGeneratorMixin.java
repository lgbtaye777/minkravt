package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.GenerationStep.Carving;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {"mod.bluestaggo.modernerbeta.level.chunk.ModernBetaChunkGenerator"}
)
public class ModernBetaChunkGeneratorMixin {
   private static final ThreadLocal<int[][]> ORIGINAL_HEIGHT_CACHE = ThreadLocal.withInitial(() -> new int[16][16]);

   @Inject(
      method = {"buildSurface", "m_214194_"},
      at = {@At("HEAD")},
      remap = false
   )
   private void dynamicwaters$carveAndFillRiver(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
      if (level.m_6018_().m_46472_() == Level.f_46428_) {
         HydrologyManager.setSeed(level.m_6018_().m_7328_());
         HydrologyManager.setSeaLevel(((ChunkGenerator)this).m_6337_());
         ChunkPos chunkPos = chunk.m_7697_();
         int startX = chunkPos.m_45604_();
         int startZ = chunkPos.m_45605_();
         int seaLevel = ((ChunkGenerator)this).m_6337_();

         for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
               double worldX = (double)(startX + x);
               double worldZ = (double)(startZ + z);
               int originalY = chunk.m_5885_(Types.OCEAN_FLOOR_WG, x, z);
               Holder<Biome> biomeHolder = chunk.m_203495_(x >> 2, originalY >> 2, z >> 2);
               if (!HydrologyManager.isOceanBiome(biomeHolder)) {
                  HydrologyManager.RiverCarving carving = HydrologyManager.calculateRiverCarving(
                     worldX, worldZ, originalY, seaLevel, (ChunkGenerator)this, chunk, random
                  );
                  if (carving.modifies) {
                     int targetY = carving.targetY;
                     int cavernRoofY = carving.cavernRoofY;
                     int carveTopY = Math.min(originalY, cavernRoofY);
                     if (carving.isMountainRiverWall && targetY <= originalY) {
                        chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), Blocks.f_50440_.m_49966_(), false);
                        chunk.m_6978_(new BlockPos(startX + x, targetY - 1, startZ + z), Blocks.f_50493_.m_49966_(), false);
                        chunk.m_6978_(new BlockPos(startX + x, targetY - 2, startZ + z), Blocks.f_50493_.m_49966_(), false);
                     }

                     if (originalY >= 90) {
                        for (int y = seaLevel; y <= originalY; y++) {
                           BlockState currentState = chunk.m_8055_(new BlockPos(startX + x, y, startZ + z));
                           if (currentState.m_60795_()) {
                              chunk.m_6978_(new BlockPos(startX + x, y, startZ + z), Blocks.f_50069_.m_49966_(), false);
                           }
                        }
                     }

                     chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), Blocks.f_50069_.m_49966_(), false);
                     chunk.m_6978_(new BlockPos(startX + x, targetY - 1, startZ + z), Blocks.f_50069_.m_49966_(), false);
                     if (targetY < carveTopY) {
                        for (int yx = carveTopY; yx > targetY; yx--) {
                           chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), Blocks.f_50016_.m_49966_(), false);
                        }
                     }

                     if (targetY > originalY) {
                        targetY = originalY;
                     }

                     if (targetY <= carving.waterLevel && !carving.isMountainRiverWall) {
                        BlockState riverWater = Blocks.f_49990_.m_49966_();

                        for (int yx = carving.waterLevel; yx >= targetY + 1; yx--) {
                           chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), riverWater, false);
                        }

                        if (targetY < originalY) {
                           chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), Blocks.f_50069_.m_49966_(), false);
                           int hash = (startX + x) * 31337 + (startZ + z) * 42069;
                           hash ^= hash >> 16;
                           hash ^= hash << 5;
                           int hashAbs = Math.abs(hash % 100);
                           if (targetY < seaLevel - 2) {
                              if (hashAbs < 3 && targetY < seaLevel - 3) {
                                 chunk.m_6978_(
                                    new BlockPos(startX + x, targetY + 1, startZ + z),
                                    (BlockState)Blocks.f_50038_.m_49966_().m_61124_(BlockStateProperties.f_61401_, DoubleBlockHalf.LOWER),
                                    false
                                 );
                                 chunk.m_6978_(
                                    new BlockPos(startX + x, targetY + 2, startZ + z),
                                    (BlockState)Blocks.f_50038_.m_49966_().m_61124_(BlockStateProperties.f_61401_, DoubleBlockHalf.UPPER),
                                    false
                                 );
                              } else if (hashAbs < 10) {
                                 chunk.m_6978_(new BlockPos(startX + x, targetY + 1, startZ + z), Blocks.f_50037_.m_49966_(), false);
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

   @Inject(
      method = {"applyCarvers", "m_213679_"},
      at = {@At("HEAD")},
      remap = false
   )
   private void dynamicwaters$saveHeightsBeforeCarvers(
      WorldGenRegion level,
      long seed,
      RandomState randomState,
      BiomeManager biomeManager,
      StructureManager structureManager,
      ChunkAccess chunk,
      Carving step,
      CallbackInfo ci
   ) {
      if (level.m_6018_().m_46472_() == Level.f_46428_) {
         if (step == Carving.AIR || step == Carving.LIQUID) {
            int[][] heights = ORIGINAL_HEIGHT_CACHE.get();

            for (int x = 0; x < 16; x++) {
               for (int z = 0; z < 16; z++) {
                  heights[x][z] = chunk.m_5885_(Types.OCEAN_FLOOR_WG, x, z);
               }
            }
         }
      }
   }

   @Inject(
      method = {"applyCarvers", "m_213679_"},
      at = {@At("RETURN")},
      remap = false
   )
   private void dynamicwaters$repairRiverAfterCarvers(
      WorldGenRegion level,
      long seed,
      RandomState randomState,
      BiomeManager biomeManager,
      StructureManager structureManager,
      ChunkAccess chunk,
      Carving step,
      CallbackInfo ci
   ) {
      if (level.m_6018_().m_46472_() == Level.f_46428_) {
         HydrologyManager.setSeed(level.m_6018_().m_7328_());
         if (step == Carving.AIR) {
            ChunkPos chunkPos = chunk.m_7697_();
            int startX = chunkPos.m_45604_();
            int startZ = chunkPos.m_45605_();
            int seaLevel = ((ChunkGenerator)this).m_6337_();

            for (int x = 0; x < 16; x++) {
               for (int z = 0; z < 16; z++) {
                  double worldX = (double)(startX + x);
                  double worldZ = (double)(startZ + z);
                  boolean inRiver = false;
                  ChunkGenerator generator = (ChunkGenerator)this;
                  HydrologyManager.MountainRiverContext mountainCtx = HydrologyManager.evaluateMountainRiverContext(
                     worldX, worldZ, generator, chunk, randomState, false
                  );
                  if (mountainCtx.bestPath != null && mountainCtx.distance < mountainCtx.width + 12.0) {
                     inRiver = true;
                  } else {
                     HydrologyManager.RiverContext ctx = HydrologyManager.evaluateRiverContext(worldX, worldZ);
                     if (ctx.bestFractal != null && ctx.distance < ctx.width) {
                        inRiver = true;
                     }
                  }

                  if (inRiver) {
                     int originalY = ORIGINAL_HEIGHT_CACHE.get()[x][z];
                     Holder<Biome> biomeHolder = chunk.m_203495_(x >> 2, originalY >> 2, z >> 2);
                     if (!HydrologyManager.isOceanBiome(biomeHolder)) {
                        HydrologyManager.RiverCarving carving = HydrologyManager.calculateRiverCarving(
                           worldX, worldZ, originalY, seaLevel, (ChunkGenerator)this, chunk, randomState
                        );
                        if (carving.isPillar) {
                           for (int y = originalY; y >= seaLevel - 15; y--) {
                              BlockState s = chunk.m_8055_(new BlockPos(startX + x, y, startZ + z));
                              if (s.m_60795_() || s.m_60713_(Blocks.f_49990_)) {
                                 chunk.m_6978_(new BlockPos(startX + x, y, startZ + z), Blocks.f_50069_.m_49966_(), false);
                              }
                           }
                        } else {
                           int targetY = carving.modifies && carving.targetY <= originalY ? carving.targetY : originalY;
                           int sealedFloorY = targetY;

                           for (int scan = targetY; scan >= targetY - 14; sealedFloorY = scan--) {
                              BlockState s = chunk.m_8055_(new BlockPos(startX + x, scan, startZ + z));
                              if (!s.m_60795_() && !s.m_60713_(Blocks.f_49990_)) {
                                 break;
                              }

                              chunk.m_6978_(new BlockPos(startX + x, scan, startZ + z), Blocks.f_50069_.m_49966_(), false);
                           }

                           BlockState repairState;
                           if (carving.isMountainRiverWall) {
                              if (originalY > carving.waterLevel + 2) {
                                 repairState = Blocks.f_50069_.m_49966_();
                              } else {
                                 repairState = Blocks.f_50493_.m_49966_();
                              }
                           } else {
                              repairState = Blocks.f_49990_.m_49966_();
                           }

                           int repairBottomY = Math.min(sealedFloorY, carving.waterLevel - 8);
                           if (carving.isMountainRiverWall) {
                              repairBottomY = Math.min(repairBottomY, originalY);
                           }

                           int repairTopY = carving.isMountainRiverWall ? Math.max(carving.waterLevel, carving.wallTopY) : carving.waterLevel;

                           for (int yx = repairTopY; yx > repairBottomY; yx--) {
                              BlockState currentState = chunk.m_8055_(new BlockPos(startX + x, yx, startZ + z));
                              if (currentState.m_60795_()) {
                                 BlockState stateToPlace = repairState;
                                 if (carving.isMountainRiverWall && yx == repairTopY && originalY <= repairTopY + 2) {
                                    stateToPlace = Blocks.f_50440_.m_49966_();
                                 }

                                 chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), stateToPlace, false);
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
