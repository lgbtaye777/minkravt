package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.HydrologyManager;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Structure.class})
public class StructureMixin {
   @Inject(
      method = {"generate"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void dynamicwaters$cancelStructureInRiver(
      RegistryAccess pRegistryAccess,
      ChunkGenerator pChunkGenerator,
      BiomeSource pBiomeSource,
      RandomState pRandomState,
      StructureTemplateManager pStructureTemplateManager,
      long pSeed,
      ChunkPos pChunkPos,
      int pReferences,
      LevelHeightAccessor pLevel,
      Predicate<Holder<Biome>> pValidBiome,
      CallbackInfoReturnable<StructureStart> cir
   ) {
      StructureStart start = (StructureStart)cir.getReturnValue();
      if (start != null && start.m_73603_()) {
         HydrologyManager.setSeed(pSeed);
         boolean tooClose = false;
         BoundingBox box = start.m_73601_();
         int cx = (box.m_162395_() + box.m_162399_()) / 2;
         int cz = (box.m_162398_() + box.m_162401_()) / 2;
         int radius = Math.max(box.m_162399_() - box.m_162395_(), box.m_162401_() - box.m_162398_()) / 2;
         if (HydrologyManager.isNearRiver(cx, cz, radius, pChunkGenerator, pLevel, pRandomState)) {
            if (HydrologyManager.isTooCloseToRiver(
               box.m_162395_(), box.m_162399_(), box.m_162398_(), box.m_162401_(), box.m_162396_(), box.m_162400_(), pChunkGenerator, pLevel, pRandomState
            )) {
               tooClose = true;
            } else {
               for (StructurePiece piece : start.m_73602_()) {
                  BoundingBox pBox = piece.m_73547_();
                  if (HydrologyManager.isTooCloseToRiver(
                     pBox.m_162395_(),
                     pBox.m_162399_(),
                     pBox.m_162398_(),
                     pBox.m_162401_(),
                     pBox.m_162396_(),
                     pBox.m_162400_(),
                     pChunkGenerator,
                     pLevel,
                     pRandomState
                  )) {
                     tooClose = true;
                     break;
                  }
               }
            }
         }

         if (tooClose) {
            cir.setReturnValue(StructureStart.f_73561_);
         }
      }
   }
}
