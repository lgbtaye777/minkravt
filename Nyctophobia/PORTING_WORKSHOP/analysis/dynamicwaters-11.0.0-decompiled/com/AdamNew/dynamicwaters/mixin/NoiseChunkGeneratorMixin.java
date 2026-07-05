package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.HydrologyManager;
import java.util.BitSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.GenerationStep.Carving;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({NoiseBasedChunkGenerator.class})
public class NoiseChunkGeneratorMixin {
   private static final ThreadLocal<int[][]> ORIGINAL_HEIGHT_CACHE = ThreadLocal.withInitial(() -> new int[16][16]);

   @Unique
   private void dynamicwaters$setRiverBiome(ChunkAccess chunk, int x, int y, int z, Holder<Biome> riverBiome, Holder<Biome> frozenRiverBiome) {
   }

   @Inject(
      method = {"buildSurface"},
      at = {@At("HEAD")}
   )
   private void dynamicwaters$carveAndFillRiver(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
      if (level.m_6018_().m_46472_() == Level.f_46428_) {
         HydrologyManager.setSeed(level.m_6018_().m_7328_());
         HydrologyManager.setSeaLevel(((NoiseBasedChunkGenerator)this).m_6337_());
         Registry<Biome> biomeRegistry = level.m_9598_().m_175515_(Registries.f_256952_);
         Holder<Biome> riverBiome = biomeRegistry.m_246971_(Biomes.f_48208_);
         Holder<Biome> frozenRiverBiome = biomeRegistry.m_246971_(Biomes.f_48212_);
         ChunkPos chunkPos = chunk.m_7697_();
         int startX = chunkPos.m_45604_();
         int startZ = chunkPos.m_45605_();
         int seaLevel = ((NoiseBasedChunkGenerator)this).m_6337_();
         List<StructureStart> chunkStructures = structureManager.m_220477_(chunkPos, s -> true);
         BitSet[] protectedBlocksMap = new BitSet[256];
         int minH = level.m_141937_();

         for (StructureStart start : chunkStructures) {
            BoundingBox sBox = start.m_73601_();
            int pad = 8;
            if (sBox.m_162399_() + pad >= startX
               && sBox.m_162395_() - pad <= startX + 15
               && sBox.m_162401_() + pad >= startZ
               && sBox.m_162398_() - pad <= startZ + 15) {
               for (StructurePiece piece : start.m_73602_()) {
                  BoundingBox pBox = piece.m_73547_();
                  if (pBox.m_162399_() + pad >= startX
                     && pBox.m_162395_() - pad <= startX + 15
                     && pBox.m_162401_() + pad >= startZ
                     && pBox.m_162398_() - pad <= startZ + 15) {
                     int pMinX = Math.max(0, pBox.m_162395_() - startX);
                     int pMaxX = Math.min(15, pBox.m_162399_() - startX);
                     int pMinZ = Math.max(0, pBox.m_162398_() - startZ);
                     int pMaxZ = Math.min(15, pBox.m_162401_() - startZ);

                     for (int px = pMinX; px <= pMaxX; px++) {
                        for (int pz = pMinZ; pz <= pMaxZ; pz++) {
                           int idx = px + pz * 16;
                           if (protectedBlocksMap[idx] == null) {
                              protectedBlocksMap[idx] = new BitSet(level.m_151558_() - minH + 1);
                           }

                           for (int sy = pBox.m_162396_(); sy <= pBox.m_162400_(); sy++) {
                              int bitIndex = sy - minH;
                              if (bitIndex >= 0) {
                                 protectedBlocksMap[idx].set(bitIndex);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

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
                  int targetY = carving.targetY;
                  int cavernRoofY = carving.cavernRoofY;
                  int carveTopY = Math.min(originalY, cavernRoofY);
                  BitSet protectedBlocks = protectedBlocksMap[x + z * 16];
                  if (protectedBlocks == null) {
                     protectedBlocks = new BitSet(0);
                  }

                  boolean hasSurfaceStructure = false;
                  if (!protectedBlocks.isEmpty()) {
                     for (int syx = targetY - 2; syx <= carveTopY + 5; syx++) {
                        int bitIndex = syx - minH;
                        if (bitIndex >= 0 && protectedBlocks.get(bitIndex)) {
                           hasSurfaceStructure = true;
                           break;
                        }
                     }
                  }

                  if (carving.modifies) {
                     BlockState topBlock = Blocks.f_50440_.m_49966_();
                     BlockState fillerBlock = Blocks.f_50493_.m_49966_();
                     BlockState baseBlock = Blocks.f_50069_.m_49966_();

                     label389:
                     for (int ty = originalY; ty > Math.max(level.m_141937_(), originalY - 10); ty--) {
                        BlockState s = chunk.m_8055_(new BlockPos(startX + x, ty, startZ + z));
                        boolean isSOre = s.m_204336_(net.minecraftforge.common.Tags.Blocks.ORES);
                        if (s.m_280296_() && !isSOre) {
                           topBlock = s;
                           fillerBlock = s;
                           baseBlock = s;

                           for (int fy = ty - 1; fy > Math.max(level.m_141937_(), ty - 6); fy--) {
                              BlockState fs = chunk.m_8055_(new BlockPos(startX + x, fy, startZ + z));
                              boolean isFsOre = fs.m_204336_(net.minecraftforge.common.Tags.Blocks.ORES);
                              if (fs.m_280296_() && !fs.equals(topBlock) && !isFsOre) {
                                 fillerBlock = fs;
                                 baseBlock = fs;

                                 for (int by = fy - 1; by > Math.max(level.m_141937_(), fy - 15); by--) {
                                    BlockState bs = chunk.m_8055_(new BlockPos(startX + x, by, startZ + z));
                                    boolean isBsOre = bs.m_204336_(net.minecraftforge.common.Tags.Blocks.ORES);
                                    if (bs.m_280296_() && !bs.equals(fillerBlock) && !isBsOre) {
                                       baseBlock = bs;
                                       break label389;
                                    }
                                 }
                                 break label389;
                              }
                           }
                           break;
                        }
                     }

                     if (!hasSurfaceStructure) {
                        if (carving.isMountainRiverWall && targetY < originalY) {
                           for (int y = carveTopY; y > targetY; y--) {
                              if (y < minH || !protectedBlocks.get(y - minH)) {
                                 chunk.m_6978_(new BlockPos(startX + x, y, startZ + z), Blocks.f_50016_.m_49966_(), false);
                              }
                           }

                           if (targetY >= minH && !protectedBlocks.get(targetY - minH)) {
                              boolean steep = carving.waterLevel > targetY + 3;
                              if (steep) {
                                 chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), Blocks.f_49994_.m_49966_(), false);
                                 chunk.m_6978_(new BlockPos(startX + x, targetY - 1, startZ + z), baseBlock, false);
                                 chunk.m_6978_(new BlockPos(startX + x, targetY - 2, startZ + z), baseBlock, false);
                              } else {
                                 chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), topBlock, false);
                                 chunk.m_6978_(new BlockPos(startX + x, targetY - 1, startZ + z), fillerBlock, false);
                                 chunk.m_6978_(new BlockPos(startX + x, targetY - 2, startZ + z), fillerBlock, false);
                              }
                           }
                        }

                        if (carving.isMountainRiverWall && targetY > originalY) {
                           for (int yx = originalY + 1; yx <= targetY; yx++) {
                              if (yx < minH || !protectedBlocks.get(yx - minH)) {
                                 if (yx == targetY) {
                                    chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), topBlock, false);
                                 } else if (yx >= targetY - 2) {
                                    chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), fillerBlock, false);
                                 } else {
                                    chunk.m_6978_(new BlockPos(startX + x, yx, startZ + z), baseBlock, false);
                                 }
                              }
                           }
                        }

                        if (originalY >= 90) {
                           for (int yxx = seaLevel; yxx <= originalY; yxx++) {
                              if (yxx < minH || !protectedBlocks.get(yxx - minH)) {
                                 BlockState currentState = chunk.m_8055_(new BlockPos(startX + x, yxx, startZ + z));
                                 if (currentState.m_60795_()) {
                                    chunk.m_6978_(new BlockPos(startX + x, yxx, startZ + z), baseBlock, false);
                                 }
                              }
                           }
                        }

                        int sealDepth;
                        if (targetY > carving.waterLevel + 1) {
                           sealDepth = 3;
                        } else if (targetY >= carving.waterLevel) {
                           sealDepth = 5;
                        } else {
                           sealDepth = 6 + (carving.waterLevel - targetY);
                           if (sealDepth > 12) {
                              sealDepth = 12;
                           }
                        }

                        for (int scan = targetY; scan >= targetY - sealDepth && (scan < minH || !protectedBlocks.get(scan - minH)); scan--) {
                           BlockPos pos = new BlockPos(startX + x, scan, startZ + z);
                           BlockState s = chunk.m_8055_(pos);
                           if (!s.m_60795_() && !s.m_60713_(Blocks.f_49990_) && !s.m_60713_(Blocks.f_49991_)) {
                              break;
                           }

                           BlockState stateToPlace;
                           if (carving.isMountainRiverWall) {
                              boolean sealSteep = carving.waterLevel > targetY + 3;
                              if (scan == targetY) {
                                 stateToPlace = sealSteep ? Blocks.f_49994_.m_49966_() : topBlock;
                              } else if (scan >= targetY - 2) {
                                 stateToPlace = sealSteep ? baseBlock : fillerBlock;
                              } else {
                                 stateToPlace = baseBlock;
                              }
                           } else {
                              stateToPlace = originalY > carving.waterLevel + 2 ? baseBlock : fillerBlock;
                           }

                           chunk.m_6978_(pos, stateToPlace, false);
                        }

                        if (targetY < carveTopY) {
                           for (int yxxx = carveTopY; yxxx > targetY; yxxx--) {
                              if (yxxx < minH || !protectedBlocks.get(yxxx - minH)) {
                                 chunk.m_6978_(new BlockPos(startX + x, yxxx, startZ + z), Blocks.f_50016_.m_49966_(), false);
                              }
                           }
                        }

                        if (targetY > originalY) {
                           targetY = originalY;
                        }

                        if (targetY <= carving.waterLevel && !carving.isMountainRiverWall) {
                           for (int yxxxx = carving.waterLevel; yxxxx >= targetY + 1; yxxxx--) {
                              if (yxxxx < minH || !protectedBlocks.get(yxxxx - minH)) {
                                 BlockState riverWater = Blocks.f_49990_.m_49966_();
                                 if (carving.channelWidth >= 4.0 && carving.distanceFromCenter < carving.channelWidth - 3.5) {
                                    this.dynamicwaters$setRiverBiome(chunk, startX + x, yxxxx, startZ + z, riverBiome, frozenRiverBiome);
                                 }

                                 if (yxxxx == carving.waterLevel && carving.isMountainRiver) {
                                    HydrologyManager.MountainRiverContext mCtx = HydrologyManager.evaluateMountainRiverContext(
                                       worldX, worldZ, (ChunkGenerator)this, chunk, random, false
                                    );
                                    if (mCtx.bestPath != null) {
                                       double distRatio = mCtx.distance / mCtx.width;
                                       if (distRatio > 0.4) {
                                          int flowLevel = 1 + (int)((distRatio - 0.4) / 0.6 * 6.0);
                                          flowLevel = Math.max(1, Math.min(7, flowLevel));
                                          riverWater = (BlockState)riverWater.m_61124_(LiquidBlock.f_54688_, flowLevel);
                                       }
                                    }
                                 }

                                 chunk.m_6978_(new BlockPos(startX + x, yxxxx, startZ + z), riverWater, false);
                              }
                           }

                           if (carving.isMountainRiver) {
                              int depth = carving.waterLevel - targetY;
                              int hash = (startX + x) * 31337 + (startZ + z) * 42069;
                              hash ^= hash >> 16;
                              int hashAbs = Math.abs(hash % 100);
                              if (depth >= 3
                                 && hashAbs < 5
                                 && targetY >= minH - 1
                                 && !protectedBlocks.get(targetY + 1 - minH)
                                 && !protectedBlocks.get(targetY + 2 - minH)) {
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
                              } else if (depth >= 2 && hashAbs < 15 && targetY >= minH - 1 && !protectedBlocks.get(targetY + 1 - minH)) {
                                 chunk.m_6978_(new BlockPos(startX + x, targetY + 1, startZ + z), Blocks.f_50037_.m_49966_(), false);
                              }
                           }

                           if (targetY < originalY && (targetY < minH || !protectedBlocks.get(targetY - minH))) {
                              chunk.m_6978_(new BlockPos(startX + x, targetY, startZ + z), Blocks.f_50069_.m_49966_(), false);
                              int hash = (startX + x) * 31337 + (startZ + z) * 42069;
                              hash ^= hash >> 16;
                              hash ^= hash << 5;
                              int hashAbs = Math.abs(hash % 100);
                              if (targetY < seaLevel - 2) {
                                 if (hashAbs < 3
                                    && targetY < seaLevel - 3
                                    && targetY >= minH - 1
                                    && !protectedBlocks.get(targetY + 1 - minH)
                                    && !protectedBlocks.get(targetY + 2 - minH)) {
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
                                 } else if (hashAbs < 10 && targetY >= minH - 1 && !protectedBlocks.get(targetY + 1 - minH)) {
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
   }

   @Inject(
      method = {"applyCarvers"},
      at = {@At("HEAD")}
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
      method = {"applyCarvers"},
      at = {@At("RETURN")}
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
         Registry<Biome> biomeRegistry = level.m_9598_().m_175515_(Registries.f_256952_);
         Holder<Biome> riverBiome = biomeRegistry.m_246971_(Biomes.f_48208_);
         Holder<Biome> frozenRiverBiome = biomeRegistry.m_246971_(Biomes.f_48212_);
         if (step == Carving.AIR || step == Carving.LIQUID) {
            ChunkPos chunkPos = chunk.m_7697_();
            int startX = chunkPos.m_45604_();
            int startZ = chunkPos.m_45605_();
            int seaLevel = ((NoiseBasedChunkGenerator)this).m_6337_();

            for (int x = 0; x < 16; x++) {
               for (int z = 0; z < 16; z++) {
                  double worldX = (double)(startX + x);
                  double worldZ = (double)(startZ + z);
                  boolean inRiver = false;
                  ChunkGenerator generator = (ChunkGenerator)this;
                  HydrologyManager.MountainRiverContext mountainCtx = HydrologyManager.evaluateMountainRiverContext(
                     worldX, worldZ, generator, chunk, randomState, false
                  );
                  HydrologyManager.RiverContext ctx = HydrologyManager.evaluateRiverContext(worldX, worldZ);
                  if (mountainCtx.bestPath != null && mountainCtx.distance < mountainCtx.width + 40.0) {
                     inRiver = true;
                  } else if (ctx.bestFractal != null && ctx.distance < ctx.width + 3.0) {
                     inRiver = true;
                  }

                  if (inRiver) {
                     int originalY = ORIGINAL_HEIGHT_CACHE.get()[x][z];
                     Holder<Biome> biomeHolder = chunk.m_203495_(x >> 2, originalY >> 2, z >> 2);
                     if (!HydrologyManager.isOceanBiome(biomeHolder)) {
                        HydrologyManager.RiverCarving carving = HydrologyManager.calculateRiverCarving(
                           worldX, worldZ, originalY, seaLevel, (ChunkGenerator)this, chunk, randomState
                        );
                        int targetY = carving.modifies && carving.targetY <= originalY ? carving.targetY : originalY;
                        int cavernRoofY = carving.cavernRoofY;
                        int carveTopY = Math.min(originalY, cavernRoofY);
                        BitSet protectedBlocks2 = new BitSet(level.m_151558_() - level.m_141937_() + 1);
                        int minH = level.m_141937_();
                        boolean hasSurfaceStructure2 = false;
                        ChunkPos colChunkPos2 = new ChunkPos((int)worldX >> 4, (int)worldZ >> 4);

                        for (StructureStart start : structureManager.m_220477_(colChunkPos2, s -> true)) {
                           BoundingBox sBox = start.m_73601_();
                           int pad = 8;
                           if (worldX >= (double)(sBox.m_162395_() - pad)
                              && worldX <= (double)(sBox.m_162399_() + pad)
                              && worldZ >= (double)(sBox.m_162398_() - pad)
                              && worldZ <= (double)(sBox.m_162401_() + pad)) {
                              for (StructurePiece piece : start.m_73602_()) {
                                 BoundingBox pBox = piece.m_73547_();
                                 if (worldX >= (double)(pBox.m_162395_() - pad)
                                    && worldX <= (double)(pBox.m_162399_() + pad)
                                    && worldZ >= (double)(pBox.m_162398_() - pad)
                                    && worldZ <= (double)(pBox.m_162401_() + pad)) {
                                    if (worldX >= (double)pBox.m_162395_()
                                       && worldX <= (double)pBox.m_162399_()
                                       && worldZ >= (double)pBox.m_162398_()
                                       && worldZ <= (double)pBox.m_162401_()) {
                                       for (int sy = pBox.m_162396_(); sy <= pBox.m_162400_(); sy++) {
                                          int bitIndex = sy - minH;
                                          if (bitIndex >= 0) {
                                             protectedBlocks2.set(bitIndex);
                                          }
                                       }
                                    }

                                    if (pBox.m_162396_() <= carveTopY + 5 && pBox.m_162400_() >= targetY - 2) {
                                       hasSurfaceStructure2 = true;
                                    }
                                 }
                              }
                           }
                        }

                        if (!hasSurfaceStructure2) {
                           if (carving.isPillar) {
                              for (int y = originalY; y >= seaLevel - 15; y--) {
                                 if (y < minH || !protectedBlocks2.get(y - minH)) {
                                    BlockState s = chunk.m_8055_(new BlockPos(startX + x, y, startZ + z));
                                    if (s.m_60795_() || s.m_60713_(Blocks.f_49990_)) {
                                       chunk.m_6978_(new BlockPos(startX + x, y, startZ + z), Blocks.f_50069_.m_49966_(), false);
                                    }
                                 }
                              }
                           } else {
                              int sealedFloorY = targetY;

                              for (int scan = targetY; scan >= targetY - 14 && (scan < minH || !protectedBlocks2.get(scan - minH)); sealedFloorY = scan--) {
                                 BlockPos scanPos = new BlockPos(startX + x, scan, startZ + z);
                                 BlockState s = chunk.m_8055_(scanPos);
                                 if (!s.m_60795_() && !s.m_60713_(Blocks.f_49990_)) {
                                    break;
                                 }

                                 chunk.m_6978_(scanPos, Blocks.f_50069_.m_49966_(), false);
                              }

                              BlockState repairState;
                              if (carving.isMountainRiverWall) {
                                 repairState = originalY > carving.waterLevel + 2 ? Blocks.f_50069_.m_49966_() : Blocks.f_50493_.m_49966_();
                              } else {
                                 repairState = Blocks.f_49990_.m_49966_();
                              }

                              int repairBottomY = Math.min(sealedFloorY, carving.waterLevel - 8);
                              if (carving.isMountainRiverWall || carving.isMountainRiver) {
                                 repairBottomY = Math.min(repairBottomY, sealedFloorY);
                              }

                              int repairTopY = carving.isMountainRiverWall ? Math.max(carving.waterLevel, carving.wallTopY) : carving.waterLevel;

                              for (int yx = repairTopY; yx > repairBottomY; yx--) {
                                 if (yx < minH || !protectedBlocks2.get(yx - minH)) {
                                    BlockPos pos = new BlockPos(startX + x, yx, startZ + z);
                                    BlockState currentState = chunk.m_8055_(pos);
                                    boolean shouldOverwrite = carving.isMountainRiverWall
                                       ? !currentState.m_280296_() || currentState.m_60713_(Blocks.f_49990_) || currentState.m_60713_(Blocks.f_49991_)
                                       : currentState.m_60795_() || currentState.m_60713_(Blocks.f_49990_) || currentState.m_60713_(Blocks.f_49991_);
                                    if (shouldOverwrite) {
                                       BlockState stateToPlace;
                                       if (carving.isMountainRiverWall) {
                                          stateToPlace = repairState;
                                          if (yx == repairTopY && originalY <= repairTopY + 2) {
                                             stateToPlace = Blocks.f_50440_.m_49966_();
                                          }
                                       } else if (yx <= carving.targetY) {
                                          stateToPlace = originalY > carving.waterLevel + 2 ? Blocks.f_50069_.m_49966_() : Blocks.f_50493_.m_49966_();
                                       } else {
                                          boolean isMainTunnel = !carving.isMountainRiver
                                             && carving.cavernRoofY < originalY - 2
                                             && originalY > carving.waterLevel + 5;
                                          boolean isStoneWall = carving.distanceFromCenter >= carving.channelWidth + 2.0;
                                          if (isMainTunnel && isStoneWall) {
                                             stateToPlace = Blocks.f_50069_.m_49966_();
                                          } else {
                                             stateToPlace = Blocks.f_49990_.m_49966_();
                                             if (carving.channelWidth >= 4.0 && carving.distanceFromCenter < carving.channelWidth - 3.5) {
                                                this.dynamicwaters$setRiverBiome(chunk, startX + x, yx, startZ + z, riverBiome, frozenRiverBiome);
                                             }

                                             if (carving.isMountainRiver) {
                                                chunk.m_8113_(pos);
                                             }
                                          }
                                       }

                                       chunk.m_6978_(pos, stateToPlace, false);
                                    }
                                 }
                              }

                              if (carving.isMountainRiver && !carving.isMountainRiverWall) {
                                 int depth = carving.waterLevel - targetY;
                                 int hash = (startX + x) * 31337 + (startZ + z) * 42069;
                                 hash ^= hash >> 16;
                                 int hashAbs = Math.abs(hash % 100);
                                 if (depth >= 3
                                    && hashAbs < 5
                                    && targetY >= minH - 1
                                    && !protectedBlocks2.get(targetY + 1 - minH)
                                    && !protectedBlocks2.get(targetY + 2 - minH)) {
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
                                 } else if (depth >= 2 && hashAbs < 15 && targetY >= minH - 1 && !protectedBlocks2.get(targetY + 1 - minH)) {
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
   }
}
