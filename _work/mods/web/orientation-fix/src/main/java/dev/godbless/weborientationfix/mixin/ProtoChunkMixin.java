package dev.godbless.weborientationfix.mixin;

import dev.godbless.weborientationfix.WebBlockStateHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProtoChunk.class)
public abstract class ProtoChunkMixin {
    @Inject(method = "setBlockState", at = @At("HEAD"), cancellable = true)
    private void webOrientationFix$replaceVanillaCobwebInProtoChunk(BlockPos pos, BlockState state, boolean isMoving,
                                                                     CallbackInfoReturnable<BlockState> cir) {
        if (!WebBlockStateHelper.isVanillaCobweb(state)) {
            return;
        }

        BlockState replacement = WebBlockStateHelper.stateForVanillaCobwebReplacement((ProtoChunk) (Object) this, pos);
        cir.setReturnValue(((ProtoChunk) (Object) this).setBlockState(pos, replacement, isMoving));
    }
}
