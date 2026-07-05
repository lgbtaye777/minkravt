package dev.optimizedfps.mobdismembermentfilter.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "me.ichun.mods.mobdismemberment.client.core.EventHandlerClient", remap = false)
public abstract class EventHandlerClientMixin {
    @Inject(method = "dismember", at = @At("HEAD"), cancellable = true, remap = false)
    private void optimizedfps$onlySkeletons(ClientLevel world, LivingEntity living, Entity explosionSource, CallbackInfoReturnable<Boolean> cir) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        if (!isAllowedSkeleton(id)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isAllowedSkeleton(ResourceLocation id) {
        if (id == null || !"minecraft".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return "skeleton".equals(path) || "wither_skeleton".equals(path) || "stray".equals(path) || "bogged".equals(path);
    }
}
