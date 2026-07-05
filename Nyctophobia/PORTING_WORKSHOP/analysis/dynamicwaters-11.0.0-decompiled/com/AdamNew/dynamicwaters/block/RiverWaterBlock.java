package com.AdamNew.dynamicwaters.block;

import com.AdamNew.dynamicwaters.fluid.RiverWaterFluid;
import com.AdamNew.dynamicwaters.river.Flow;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

public class RiverWaterBlock extends LiquidBlock {
   public static final EnumProperty<Flow> FLOW = EnumProperty.m_61587_("flow", Flow.class);

   public RiverWaterBlock(Supplier<? extends FlowingFluid> fluid, Properties properties) {
      super(fluid, properties);
      this.m_49959_((BlockState)((BlockState)((BlockState)this.m_49965_().m_61090_()).m_61124_(f_54688_, 0)).m_61124_(FLOW, Flow.NONE));
   }

   public void m_214162_(BlockState state, Level level, BlockPos pos, RandomSource random) {
      super.m_214162_(state, level, pos, random);
   }

   public FluidState m_5888_(BlockState state) {
      return (FluidState)this.getFluid().m_76145_().m_61124_(RiverWaterFluid.FLOW, (Flow)state.m_61143_(FLOW));
   }

   protected void m_7926_(Builder<Block, BlockState> builder) {
      super.m_7926_(builder.m_61104_(new Property[]{FLOW}));
   }
}
