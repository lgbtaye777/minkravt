package com.AdamNew.dynamicwaters.fluid;

import com.AdamNew.dynamicwaters.Config;
import com.AdamNew.dynamicwaters.block.RiverWaterBlock;
import com.AdamNew.dynamicwaters.registry.ModBlocks;
import com.AdamNew.dynamicwaters.registry.ModFluids;
import com.AdamNew.dynamicwaters.river.Flow;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;

public class RiverWaterFluid extends WaterFluid {
   public static final EnumProperty<Flow> FLOW = EnumProperty.m_61587_("flow", Flow.class);

   private static boolean isSameAbove(FluidState fluid, BlockGetter level, BlockPos pos) {
      return fluid.m_76152_().m_6212_(level.m_6425_(pos.m_7494_()).m_76152_());
   }

   public boolean m_7444_(FluidState state) {
      return true;
   }

   public boolean m_6212_(Fluid fluid) {
      return super.m_6212_(fluid) || fluid == ModFluids.RIVER_WATER.get();
   }

   public FluidType getFluidType() {
      return (FluidType)ForgeMod.WATER_TYPE.get();
   }

   public float m_6098_(FluidState fluid, BlockGetter level, BlockPos pos) {
      return isSameAbove(fluid, level, pos) ? 1.0F : this.m_7427_(fluid);
   }

   public BlockState m_5804_(FluidState state) {
      return (BlockState)((Block)ModBlocks.RIVER_WATER.get()).m_49966_().m_61124_(RiverWaterBlock.FLOW, (Flow)state.m_61143_(FLOW));
   }

   public FluidState m_76068_(boolean falling) {
      return (FluidState)((FluidState)((Fluid)ModFluids.RIVER_WATER.get()).m_76145_().m_61124_(BlockStateProperties.f_61434_, false)).m_61124_(FLOW, Flow.NONE);
   }

   protected void m_7180_(Builder<Fluid, FluidState> builder) {
      super.m_7180_(builder.m_61104_(new Property[]{FLOW}));
   }

   public Vec3 m_7000_(BlockGetter level, BlockPos pos, FluidState fluid) {
      if (level instanceof LevelReader levelReader) {
         Holder<Biome> biomeHolder = levelReader.m_204166_(pos);
         if (biomeHolder.m_203656_(BiomeTags.f_207603_)) {
            return Vec3.f_82478_;
         }

         if (Config.isBiomeBlacklisted(biomeHolder)) {
            return Vec3.f_82478_;
         }

         ResourceLocation id = biomeHolder.m_203543_().<ResourceLocation>map(ResourceKey::m_135782_).orElse(null);
         if (id != null && (id.m_135815_().contains("ocean") || id.m_135815_().contains("deep_"))) {
            return Vec3.f_82478_;
         }
      }

      Flow flow = (Flow)fluid.m_61143_(FLOW);
      Vec3 vector = flow.getVector();
      if ((Boolean)fluid.m_61143_(f_75947_)) {
         MutableBlockPos cursor = new MutableBlockPos();

         for (Direction direction : Plane.HORIZONTAL) {
            cursor.m_122159_(pos, direction);
            if (this.m_75990_(level, cursor, direction) || this.m_75990_(level, cursor.m_7494_(), direction)) {
               vector = vector.m_82541_().m_82520_(0.0, -6.0, 0.0);
               break;
            }
         }
      }

      return vector.m_82556_() < 1.0E-4 ? Vec3.f_82478_ : vector.m_82541_();
   }

   public int m_7430_(FluidState state) {
      return 8;
   }

   private Flow getFlowFromDirection(LevelReader level, BlockPos pos, Direction direction) {
      FluidState adjacentFluid = level.m_6425_(pos.m_121945_(direction));
      return adjacentFluid.m_61138_(FLOW) ? (Flow)adjacentFluid.m_61143_(FLOW) : Flow.NONE;
   }
}
