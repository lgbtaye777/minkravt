package hub.smoothcameramovement.mixin;

import hub.smoothcameramovement.SmoothCameraConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class CameraMixin {
    @Unique
    private static final double smoothcameramovement$MAX_REASONABLE_MOUSE_DELTA = 120.0D;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private double smoothcameramovement$targetYaw = 0.0D;

    @Unique
    private double smoothcameramovement$targetPitch = 0.0D;

    @Unique
    private boolean smoothcameramovement$initialized = false;

    @Unique
    private double smoothcameramovement$lastMouseX = 0.0D;

    @Unique
    private double smoothcameramovement$lastMouseY = 0.0D;

    @Unique
    private boolean smoothcameramovement$wasInMenu = false;

    @Unique
    private boolean smoothcameramovement$cameraLocked = false;

    @Unique
    private long smoothcameramovement$lastCameraMoveTime = 0L;

    @Unique
    private double smoothcameramovement$normalizeAngle(double angleDiff) {
        angleDiff %= 360.0D;
        if (angleDiff > 180.0D) {
            angleDiff -= 360.0D;
        } else if (angleDiff < -180.0D) {
            angleDiff += 360.0D;
        }
        return angleDiff;
    }

    @Inject(method = "turnPlayer(D)V", at = @At("HEAD"), cancellable = true)
    private void onTurnPlayer(CallbackInfo ci) {
        if (!SmoothCameraConfig.isEnabled()) {
            return;
        }

        if (this.minecraft.player == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        float rotDiff = Math.abs(this.minecraft.player.yRotO - this.minecraft.player.getYRot());

        if (!this.minecraft.options.getCameraType().isFirstPerson()) {
            if (rotDiff < 0.01F) {
                if (this.smoothcameramovement$lastCameraMoveTime == 0L) {
                    this.smoothcameramovement$lastCameraMoveTime = currentTime;
                } else if (currentTime - this.smoothcameramovement$lastCameraMoveTime > 500L) {
                    this.smoothcameramovement$cameraLocked = true;
                }
            } else {
                this.smoothcameramovement$lastCameraMoveTime = 0L;
                this.smoothcameramovement$cameraLocked = false;
            }
        } else {
            this.smoothcameramovement$lastCameraMoveTime = 0L;
            this.smoothcameramovement$cameraLocked = false;
        }

        if (this.smoothcameramovement$cameraLocked && !this.minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        if (SmoothCameraConfig.isDisableInThirdPerson() && !this.minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        boolean inMenu = this.minecraft.isPaused() || this.minecraft.screen != null;
        if (inMenu) {
            SmoothCameraConfig.markGuiOpen();
            this.smoothcameramovement$wasInMenu = true;
            return;
        }

        boolean resetAfterGui = this.smoothcameramovement$wasInMenu || SmoothCameraConfig.consumeMouseResetAfterGui();
        this.smoothcameramovement$wasInMenu = false;

        double currentMouseX = this.minecraft.mouseHandler.xpos();
        double currentMouseY = -this.minecraft.mouseHandler.ypos();

        if (!this.smoothcameramovement$initialized || resetAfterGui) {
            this.smoothcameramovement$targetYaw = this.minecraft.player.getYRot();
            this.smoothcameramovement$targetPitch = this.minecraft.player.getXRot();
            this.smoothcameramovement$lastMouseX = currentMouseX;
            this.smoothcameramovement$lastMouseY = currentMouseY;
            this.smoothcameramovement$initialized = true;
            ci.cancel();
            return;
        }

        double deltaX = currentMouseX - this.smoothcameramovement$lastMouseX;
        double deltaY = currentMouseY - this.smoothcameramovement$lastMouseY;

        this.smoothcameramovement$lastMouseX = currentMouseX;
        this.smoothcameramovement$lastMouseY = currentMouseY;

        if (Math.abs(deltaX) > smoothcameramovement$MAX_REASONABLE_MOUSE_DELTA || Math.abs(deltaY) > smoothcameramovement$MAX_REASONABLE_MOUSE_DELTA) {
            this.smoothcameramovement$targetYaw = this.minecraft.player.getYRot();
            this.smoothcameramovement$targetPitch = this.minecraft.player.getXRot();
            ci.cancel();
            return;
        }

        if (deltaX != 0.0D || deltaY != 0.0D) {
            double baseSensitivity = SmoothCameraConfig.getBaseSensitivity();
            float adjustedDeltaX = (float)(deltaX * baseSensitivity);
            float adjustedDeltaY = (float)(deltaY * baseSensitivity);

            this.smoothcameramovement$targetYaw += adjustedDeltaX;
            this.smoothcameramovement$targetPitch -= adjustedDeltaY;

            if (this.smoothcameramovement$targetPitch > 90.0D) {
                this.smoothcameramovement$targetPitch = 90.0D;
            }

            if (this.smoothcameramovement$targetPitch < -90.0D) {
                this.smoothcameramovement$targetPitch = -90.0D;
            }
        }

        float currentYaw = this.minecraft.player.getYRot();
        float currentPitch = this.minecraft.player.getXRot();

        double yawDiff = this.smoothcameramovement$normalizeAngle(this.smoothcameramovement$targetYaw - currentYaw);
        double pitchDiff = this.smoothcameramovement$targetPitch - currentPitch;

        double yawFactor = SmoothCameraConfig.getSmoothingFactor();
        double pitchFactor = SmoothCameraConfig.getSmoothingFactor();

        if (Math.abs(yawDiff) > 10.0D) {
            yawFactor *= 1.5D;
        }

        if (Math.abs(pitchDiff) > 10.0D) {
            pitchFactor *= 1.5D;
        }

        float newYaw = currentYaw + (float)(yawDiff * yawFactor);
        float newPitch = currentPitch + (float)(pitchDiff * pitchFactor);

        this.minecraft.player.setYRot(newYaw);
        this.minecraft.player.setXRot(newPitch);
        ci.cancel();
    }
}
