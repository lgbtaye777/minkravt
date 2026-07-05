/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.VertexBuffer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraft.util.Mth
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.beash.atmospherica.mixin;

import com.beash.atmospherica.client.ClientOnly;
import com.beash.atmospherica.config.StarsSettings;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LevelRenderer.class})
public abstract class LevelRendererStarsMixin {
    @Shadow
    private VertexBuffer starBuffer;
    private static float atmospherica$partialTick;

    @Inject(method={"renderSky"}, at={@At(value="HEAD")})
    private void atmospherica$storePartial(Matrix4f model, Matrix4f projection, float partialTick, Camera camera, boolean isFoggy, Runnable setupFog, CallbackInfo ci) {
        atmospherica$partialTick = partialTick;
    }

    @Redirect(method={"renderSky"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
    private float atmospherica$starBrightnessForRender(ClientLevel level, float partialTick) {
        float base = level.getStarBrightness(partialTick);
        StarsSettings stars = ClientOnly.config().stars();
        if (stars == null) {
            return base;
        }
        stars.sanitize();
        if (!stars.enabled) {
            return base;
        }
        if (base >= 0.05f) {
            return base;
        }
        if (!stars.dayStars) {
            return base;
        }
        float amount = stars.dayAmount;
        if (amount <= 0.0f) {
            return base;
        }
        float brightness = Mth.clamp((float)stars.dayBrightness, (float)0.0f, (float)2.0f);
        return Math.max(base, 0.1f * brightness);
    }

    @Redirect(method={"renderSky"}, at=@At(value="INVOKE", target="Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"))
    private void atmospherica$drawStars(VertexBuffer buffer, Matrix4f model, Matrix4f projection, ShaderInstance shader) {
        float partialLayer;
        int fullLayers;
        boolean day;
        if (buffer != this.starBuffer) {
            buffer.drawWithShader(model, projection, shader);
            return;
        }
        ClientLevel level = ClientOnly.minecraftLevel();
        if (level == null) {
            buffer.drawWithShader(model, projection, shader);
            return;
        }
        float base = level.getStarBrightness(atmospherica$partialTick);
        StarsSettings stars = ClientOnly.config().stars();
        if (stars == null) {
            buffer.drawWithShader(model, projection, shader);
            return;
        }
        stars.sanitize();
        if (!stars.enabled) {
            buffer.drawWithShader(model, projection, shader);
            return;
        }
        boolean bl = day = base < 0.05f;
        if (day && !stars.dayStars) {
            buffer.drawWithShader(model, projection, shader);
            return;
        }
        float amount = day ? stars.dayAmount : stars.amount;
        float brightness = day ? stars.dayBrightness : stars.brightness;
        float twinkle = day ? stars.dayTwinkle : stars.twinkle;
        float amountFactor = Mth.clamp((float)(amount / 100.0f), (float)0.0f, (float)10.0f);
        if (amountFactor <= 0.0f) {
            return;
        }
        if (amountFactor < 1.0f) {
            fullLayers = 0;
            partialLayer = amountFactor;
        } else {
            fullLayers = (int)Math.floor(amountFactor);
            partialLayer = amountFactor - (float)fullLayers;
        }
        float baseBrightness = day ? 1.0f : base;
        int layerIndex = 0;
        if (fullLayers > 0) {
            for (int i = 0; i < fullLayers; ++i) {
                this.drawLayer(buffer, model, projection, shader, level, baseBrightness, brightness, twinkle, 1.0f, layerIndex++);
            }
        } else if (partialLayer > 0.01f) {
            this.drawLayer(buffer, model, projection, shader, level, baseBrightness, brightness, twinkle, partialLayer, layerIndex++);
        }
        if (partialLayer > 0.01f && fullLayers > 0) {
            this.drawLayer(buffer, model, projection, shader, level, baseBrightness, brightness, twinkle, partialLayer, layerIndex);
        }
    }

    private void drawLayer(VertexBuffer buffer, Matrix4f model, Matrix4f projection, ShaderInstance shader, ClientLevel level, float baseBrightness, float brightness, float twinkle, float layerMul, int layerIndex) {
        Matrix4f layerModel = new Matrix4f((Matrix4fc)model);
        if (layerIndex > 0) {
            float ry = (float)layerIndex * 31.0f * ((float)Math.PI / 180);
            float rx = (float)layerIndex * 17.0f * ((float)Math.PI / 180);
            layerModel.rotateY(ry).rotateX(rx);
        }
        float result = baseBrightness * brightness * layerMul;
        if (twinkle > 0.0f) {
            float time = ((float)level.getGameTime() + atmospherica$partialTick) * (0.22f + 0.05f * (float)(layerIndex % 5));
            float phase = (float)layerIndex * 1.73f;
            float flicker = 1.0f + (float)(Math.sin(time + phase) * (double)0.24f + Math.sin(time * 1.91f + phase * 0.6f) * (double)0.12f) * twinkle;
            result *= flicker;
        }
        result = Mth.clamp((float)result, (float)0.0f, (float)1.0f);
        RenderSystem.setShaderColor((float)result, (float)result, (float)result, (float)result);
        buffer.drawWithShader(layerModel, projection, shader);
    }
}

