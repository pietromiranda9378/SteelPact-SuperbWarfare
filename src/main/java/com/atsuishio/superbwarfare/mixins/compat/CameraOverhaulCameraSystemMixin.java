package com.atsuishio.superbwarfare.mixins.compat;

import com.atsuishio.superbwarfare.client.camera.VehicleCameraEffectOwnership;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraFrameDiagnostic;
import com.atsuishio.superbwarfare.client.camera.VehicleScreenFx;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mirsario.cameraoverhaul.CameraSystem", priority = 900, remap = false)
public abstract class CameraOverhaulCameraSystemMixin {
   @Shadow
   @Final
   private Vector3d prevCameraEulerRot;
   @Shadow
   @Final
   private Vector3d prevEntityVelocity;
   @Shadow
   private double prevVerticalVelocityPitchOffset;
   @Shadow
   private double prevForwardVelocityPitchOffset;
   @Shadow
   private double turningRollTargetOffset;
   @Shadow
   private double prevStrafingRollOffset;
   @Shadow
   private double cameraSwayFactor;
   @Shadow
   private double cameraSwayFactorTarget;
   @Shadow
   private boolean msInit;
   @Unique
   private final VehicleCameraEffectOwnership.State sbw$cameraOwnership = new VehicleCameraEffectOwnership.State();

   @Unique
   private static boolean sbw$owned() {
      return VehicleCameraEffectOwnership.ownsMountedCamera() || VehicleScreenFx.riding();
   }

   @Inject(method = "modifyCameraTransform", at = @At("HEAD"), cancellable = true)
   private void sbw$singleVehicleCameraOwner(CallbackInfo ci) {
      boolean owned = sbw$owned();
      boolean suppressed = this.sbw$cameraOwnership.suppressTransform(owned);
      VehicleCameraFrameDiagnostic.foreignCameraTransform(owned, suppressed);
      if (suppressed) {
         ci.cancel();
      }
   }

   @Inject(method = "onCameraUpdate", at = @At("HEAD"), cancellable = true)
   private void sbw$rebasePedestrianEffects(CallbackInfo ci) {
      boolean owned = sbw$owned();
      boolean suppressed = this.sbw$cameraOwnership.suppressUpdate(owned);
      VehicleCameraFrameDiagnostic.foreignCameraUpdate(owned, suppressed);
      if (suppressed) {
         ci.cancel();
      } else if (this.sbw$cameraOwnership.resetBeforeOrdinaryUpdate()) {
         this.prevVerticalVelocityPitchOffset = 0.0;
         this.prevForwardVelocityPitchOffset = 0.0;
         this.turningRollTargetOffset = 0.0;
         this.prevStrafingRollOffset = 0.0;
         this.cameraSwayFactor = 0.0;
         this.cameraSwayFactorTarget = 0.0;
         this.msInit = false;
         Minecraft mc = Minecraft.getInstance();
         Camera camera = mc.gameRenderer.getMainCamera();
         this.prevCameraEulerRot.set(camera.getXRot(), camera.getYRot(), 0.0);
         Entity entity = mc.getCameraEntity();
         if (entity == null) {
            this.prevEntityVelocity.zero();
         } else {
            Vec3 velocity = entity.getDeltaMovement();
            this.prevEntityVelocity.set(velocity.x, velocity.y, velocity.z);
         }
      }
   }
}
