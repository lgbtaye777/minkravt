/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.util.Mth
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.beash.atmospherica.mixin;

import com.beash.atmospherica.client.ClientOnly;
import com.beash.atmospherica.config.StarsSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientLevel.class})
public abstract class ClientLevelStarsMixin {
    @Inject(method={"getStarBrightness"}, at={@At(value="RETURN")}, cancellable=true)
    private void atmospherica$modifyStarBrightness(float partialTick, CallbackInfoReturnable<Float> cir) {
        boolean day;
        StarsSettings stars = ClientOnly.config().stars();
        if (stars == null) {
            return;
        }
        stars.sanitize();
        if (!stars.enabled) {
            return;
        }
        float base = cir.getReturnValueF();
        boolean bl = day = base < 0.05f;
        if (day && !stars.dayStars) {
            return;
        }
        float amount = day ? stars.dayAmount : stars.amount;
        float brightness = day ? stars.dayBrightness : stars.brightness;
        float twinkle = day ? stars.dayTwinkle : stars.twinkle;
        float amountMul = Mth.clamp((float)(amount / 100.0f), (float)0.0f, (float)10.0f);
        float baseBrightness = day ? 1.0f : base;
        float result = baseBrightness * brightness * amountMul;
        ClientLevel level = (ClientLevel)this;
        if (twinkle > 0.0f) {
            float time = ((float)level.getGameTime() + partialTick) * 0.02f;
            float flicker = 1.0f + (float)(Math.sin(time) * (double)0.35f + Math.sin(time * 1.91f) * (double)0.15f) * twinkle;
            result *= flicker;
        }
        result = Mth.clamp((float)result, (float)0.0f, (float)1.0f);
        cir.setReturnValue((Object)Float.valueOf(result));
    }
}

