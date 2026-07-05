package dev.godbless.weborientationfix.mixin;

import dev.godbless.weborientationfix.WebBlockStateHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import potatowolfie.web.entity.custom.SpiderWebProjectileEntity;

@Mixin(value = SpiderWebProjectileEntity.class, remap = false)
public abstract class SpiderWebProjectileEntityMixin extends AbstractArrow {
    private static final ResourceLocation WEB_LAND_SOUND = ResourceLocation.fromNamespaceAndPath("web", "web_land");

    protected SpiderWebProjectileEntityMixin(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void webOrientationFix$placeOrientedBlock(BlockHitResult hit, CallbackInfo ci) {
        Level level = this.level();
        if (level.isClientSide) {
            return;
        }

        Vec3 soundPos = this.position();
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(WEB_LAND_SOUND);
        level.playSound(null, soundPos.x, soundPos.y, soundPos.z, sound, SoundSource.BLOCKS, 0.8F, 1.0F);

        BlockPos hitPos = hit.getBlockPos();
        Direction hitSide = hit.getDirection();
        BlockPos placePos = hitPos.relative(hitSide);
        if (level.getBlockState(placePos).canBeReplaced()) {
            BlockState webState = WebBlockStateHelper.stateForProjectileHit(level, placePos, hitSide, this);
            level.setBlock(placePos, webState, Block.UPDATE_ALL);
        }

        this.discard();
        ci.cancel();
    }
}
