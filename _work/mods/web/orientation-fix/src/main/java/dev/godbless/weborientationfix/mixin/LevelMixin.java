package dev.godbless.weborientationfix.mixin;

import dev.godbless.weborientationfix.WebBlockStateHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public boolean isClientSide;

    @Shadow
    public abstract BlockState getBlockState(BlockPos pos);

    @Shadow
    public abstract boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft);

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"), cancellable = true)
    private void webOrientationFix$replaceVanillaCobweb(BlockPos pos, BlockState state, int flags, int recursionLeft,
                                                         CallbackInfoReturnable<Boolean> cir) {
        if (isClientSide || !WebBlockStateHelper.isVanillaCobweb(state)) {
            return;
        }

        BlockState replacement = WebBlockStateHelper.stateForVanillaCobwebReplacement((Level) (Object) this, pos);
        cir.setReturnValue(setBlock(pos, replacement, flags, recursionLeft));
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("RETURN"))
    private void webOrientationFix$orientGeneratedWeb(BlockPos pos, BlockState state, int flags, int recursionLeft,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (isClientSide || !cir.getReturnValueZ() || !WebBlockStateHelper.isGroundWeb(state)) {
            return;
        }

        BlockState currentState = getBlockState(pos);
        if (!WebBlockStateHelper.isGroundWeb(currentState)) {
            return;
        }

        BlockState orientedState = WebBlockStateHelper.orientGeneratedWeb(currentState, (Level) (Object) this, pos);
        if (orientedState != currentState) {
            setBlock(pos, orientedState, flags, recursionLeft);
        }
    }
}
