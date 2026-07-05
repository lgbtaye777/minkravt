package com.AdamNew.dynamicwaters.mixin;

import com.AdamNew.dynamicwaters.HydrologyManager;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({WorldCarver.class})
public class WorldCarverMixin {
   @Inject(
      method = {"carveBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void dynamicwaters$protectRiversFromCarving(
      CarvingContext context,
      CarverConfiguration config,
      ChunkAccess chunk,
      Function<BlockPos, Holder<Biome>> posToBiome,
      CarvingMask mask,
      MutableBlockPos pos,
      MutableBlockPos nextPos,
      Aquifer aquifer,
      MutableBoolean isSurface,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (HydrologyManager.isRiverOrWallBlock((double)pos.m_123341_(), pos.m_123342_(), (double)pos.m_123343_())) {
         cir.setReturnValue(false);
      }
   }
}
