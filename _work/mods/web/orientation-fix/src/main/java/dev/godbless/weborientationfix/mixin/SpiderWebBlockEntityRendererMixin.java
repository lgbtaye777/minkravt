package dev.godbless.weborientationfix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import potatowolfie.web.block.custom.SpiderWebBlock;
import potatowolfie.web.entity.client.SpiderWebBlockEntityModel;
import potatowolfie.web.entity.client.SpiderWebBlockEntityRenderer;
import potatowolfie.web.entity.custom.SpiderWebBlockEntity;

@Mixin(value = SpiderWebBlockEntityRenderer.class, remap = false)
public abstract class SpiderWebBlockEntityRendererMixin {
    private static final ResourceLocation WEB_ORIENTATION_FIX$TEXTURE =
            ResourceLocation.fromNamespaceAndPath("web", "textures/entity/webs/spider_web.png");

    @Shadow(remap = false)
    @Final
    private SpiderWebBlockEntityModel model;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void webOrientationFix$renderFacingGroundWeb(SpiderWebBlockEntity entity, float tickDelta,
                                                          PoseStack poseStack, MultiBufferSource bufferSource,
                                                          int packedLight, int packedOverlay, CallbackInfo ci) {
        BlockState state = entity.getBlockState();
        if (state.getValue(SpiderWebBlock.WEB_TYPE) != SpiderWebBlock.WebType.GROUND) {
            return;
        }

        Direction facing = state.hasProperty(BlockStateProperties.FACING)
                ? state.getValue(BlockStateProperties.FACING)
                : Direction.UP;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        applyAttachmentRotation(poseStack, facing);
        poseStack.translate(-0.5, -0.5, -0.5);

        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0, -1.5, 0.0);
        poseStack.scale(1.0F, 1.0F, 1.0F);
        poseStack.translate(0.45, 0.0, -0.5);

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(WEB_ORIENTATION_FIX$TEXTURE));
        this.model.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        ci.cancel();
    }

    private static void applyAttachmentRotation(PoseStack poseStack, Direction facing) {
        switch (facing) {
            case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case SOUTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case EAST -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            case WEST -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            default -> {
            }
        }
    }
}
