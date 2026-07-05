/*
 * Decompiled with CFR 0.152.
 */
package com.beash.atmospherica.mixin;

import com.beash.atmospherica.client.ClientOnly;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientLevel.class})
public abstract class ClientLevelCloudColorMixin {
    @Inject(method={"getCloudColor"}, at={@At(value="RETURN")}, cancellable=true)
    private void atmospherica$tintCloudColor(float partialTick, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(ClientOnly.getCloudColorTinted(cir.getReturnValue(), partialTick));
    }
}
