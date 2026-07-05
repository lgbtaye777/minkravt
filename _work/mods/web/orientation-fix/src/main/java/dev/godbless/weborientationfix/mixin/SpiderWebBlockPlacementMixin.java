package dev.godbless.weborientationfix.mixin;

import dev.godbless.weborientationfix.WebBlockStateHelper;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import potatowolfie.web.block.custom.SpiderWebBlock;

@Mixin(value = SpiderWebBlock.class, remap = false)
public abstract class SpiderWebBlockPlacementMixin {
    @Inject(method = "getStateForPlacement", at = @At("HEAD"), cancellable = true, remap = false)
    private void webOrientationFix$getStateForPlacement(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        cir.setReturnValue(WebBlockStateHelper.stateForPlacement(context));
    }
}
