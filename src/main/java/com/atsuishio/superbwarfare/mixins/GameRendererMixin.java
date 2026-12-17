package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleScreenEffects;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.FixedWingCockpitCamera;
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraFrameDiagnostic;
import com.atsuishio.superbwarfare.client.camera.VehiclePassengerCamera;
import com.atsuishio.superbwarfare.client.input.AircraftCollisionPicking;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Shadow
   @Final
   private Camera mainCamera;
   @Unique
   private FixedWingCockpitCamera.Frame sbw$authoredFixedWingCamera;

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void sbw$beginCameraFrameDiagnostic(float partialTick, long limitTime, PoseStack view, CallbackInfo ci) {
      VehiclePassengerCamera.enforce();
      VehicleCameraFrameDiagnostic.beginFrame(partialTick);
   }

   @ModifyArg(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"),
      index = 0
   )
   private PoseStack sbw$observeProjectionBeforeEffects(PoseStack projection) {
      return VehicleCameraFrameDiagnostic.beforeProjectionEffects(projection);
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V", shift = Shift.AFTER)
   )
   private void sbw$observeProjectionAfterEffects(float partialTick, long limitTime, PoseStack view, CallbackInfo ci) {
      VehicleCameraFrameDiagnostic.afterProjectionEffects();
   }

   @Inject(method = "bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("HEAD"), cancellable = true)
   private void sbw$noHurtTiltInVehicle(PoseStack pose, float partialTick, CallbackInfo ci) {
      if (VehicleScreenEffects.shields(this.mainCamera.getEntity())) {
         ci.cancel();
      }
   }

   @Inject(method = "pick(F)V", at = @At("HEAD"))
   private void sbw$beginPhysicalUiPick(float partialTicks, CallbackInfo ci) {
      AircraftCollisionPicking.beginUiPick(partialTicks);
   }

   @Inject(method = "pick(F)V", at = @At("RETURN"))
   private void sbw$endPhysicalUiPick(float partialTicks, CallbackInfo ci) {
      AircraftCollisionPicking.endUiPick();
   }

   @Inject(method = "bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("HEAD"), cancellable = true)
   public void bobView(PoseStack p_109139_, float p_109140_, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.getItem() instanceof GunItem && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V")
   )
   public void superbWarfare$renderWorld(float tickDelta, long limitTime, PoseStack matrices, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      this.sbw$authoredFixedWingCamera = FixedWingCockpitCamera.capture(
         minecraft.getCameraEntity(), minecraft.options.getCameraType() == CameraType.FIRST_PERSON, tickDelta
      );
      Entity entity = this.mainCamera.getEntity();
      matrices.mulPose(Axis.ZP.rotationDegrees(ClientEventHandler.cameraRoll));
      if (entity instanceof Player player
         && !player.isSpectator()
         && player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())
         && !VehicleScreenEffects.shields(player)) {
         float shakeStrength = ((Integer)DisplayConfig.SHOCK_SCREEN_SHAKE.get()).intValue() / 100.0F;
         if (shakeStrength <= 0.0F) {
            return;
         }

         matrices.mulPose(Axis.ZP.rotationDegrees((float)Mth.nextDouble(RandomSource.create(), 8.0, 12.0) * shakeStrength));
      }
   }

   @Inject(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
         shift = Shift.AFTER
      )
   )
   private void sbw$applyCurrentVehicleBank(float tickDelta, long limitTime, PoseStack matrices, CallbackInfo ci) {
      VehicleCameraFrameDiagnostic.afterCameraSetup(this.mainCamera, matrices);

      try {
         this.sbw$applyVehicleBank(tickDelta, matrices);
      } finally {
         VehicleCameraFrameDiagnostic.afterVehicleBank(matrices);
      }
   }

   @Unique
   private void sbw$applyVehicleBank(float tickDelta, PoseStack matrices) {
      FixedWingCockpitCamera.Frame frame = this.sbw$authoredFixedWingCamera;
      this.sbw$authoredFixedWingCamera = null;
      if (frame != null && this.mainCamera.getEntity() == frame.passenger() && !this.mainCamera.isDetached()) {
         matrices.mulPose(
            Axis.ZP
               .rotationDegrees(
                  FixedWingCockpitCamera.rollDegrees(this.mainCamera.getYRot(), this.mainCamera.getXRot(), frame.bodyYaw(), frame.bodyPitch(), frame.bodyRoll())
               )
         );
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         Entity entity = this.mainCamera.getEntity();
         if (frame == null
            && entity != null
            && minecraft.options.getCameraType().isFirstPerson()
            && entity.getRootVehicle() instanceof VehicleEntity vehicle
            && !this.mainCamera.isDetached()
            && !AircraftArmamentClient.sensorView(vehicle)
            && !(entity instanceof Player suitePlayer && HelicopterWtCamera.levelFirstPerson(suitePlayer, vehicle))
            && !vehicle.isPassengerStationLocalAimController(entity)) {
            float a = Mth.wrapDegrees(this.mainCamera.getYRot() - Mth.lerp(tickDelta, vehicle.yRotO, vehicle.getYRot()));
            List<SeatInfo> seats = vehicle.computed().seats();
            int index = vehicle.getSeatIndex(entity);
            if (index < 0 || index >= seats.size()) {
               return;
            }

            SeatInfo seat = seats.get(index);
            if (seat.transform.equals("VehicleFlat")) {
               a = 0.0F;
            }

            float r = (Mth.abs(a) - 90.0F) / 90.0F;
            float r2;
            if (Mth.abs(a) <= 90.0F) {
               r2 = a / 90.0F;
            } else if (a < 0.0F) {
               r2 = -(180.0F + a) / 90.0F;
            } else {
               r2 = (180.0F - a) / 90.0F;
            }

            matrices.mulPose(Axis.ZP.rotationDegrees(-r * vehicle.getRoll(tickDelta) - r2 * vehicle.getViewXRot(tickDelta)));
            CameraPos camera = seat.getCameraPos();
            boolean authoredEye = camera != null && camera.getEyeAttachment() != null && !camera.getEyeAttachment().isBlank();
            if (!vehicle.useFixedCameraPos(entity) && !authoredEye) {
               float eye = entity.getEyeHeight();
               Vector3f offset = new Vector3f(0.0F, -eye, 0.0F);
               Quaternionf quaternion = Axis.XP.rotationDegrees(0.0F);
               quaternion.mul(Axis.YP.rotationDegrees(-vehicle.getViewYRot(tickDelta)));
               quaternion.mul(Axis.XP.rotationDegrees(vehicle.getViewXRot(tickDelta)));
               quaternion.mul(Axis.ZP.rotationDegrees(vehicle.getRoll(tickDelta)));
               offset.rotate(quaternion);
               matrices.mulPose(Axis.XP.rotationDegrees(this.mainCamera.getXRot()));
               matrices.mulPose(Axis.YP.rotationDegrees(this.mainCamera.getYRot() + 180.0F));
               matrices.translate(offset.x(), offset.y() + eye, offset.z());
               matrices.mulPose(Axis.YP.rotationDegrees(-this.mainCamera.getYRot() - 180.0F));
               matrices.mulPose(Axis.XP.rotationDegrees(-this.mainCamera.getXRot()));
            }
         }
      }
   }

   @Inject(method = "getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F", at = @At("RETURN"), cancellable = true)
   private static void getNightVisionScale(LivingEntity pLivingEntity, float pNanoTime, CallbackInfoReturnable<Float> cir) {
      boolean hasThermalImagingVehicle = false;
      if (pLivingEntity.getVehicle() instanceof VehicleEntity vehicle) {
         int index = vehicle.getSeatIndex(pLivingEntity);
         List<SeatInfo> seats = vehicle.computed().seats();
         if (index < 0 || index >= seats.size()) {
            return;
         }

         SeatInfo seat = seats.get(index);
         if (com.atsuishio.superbwarfare.tools.VehicleOpticsPolicy.seatHasThermal(vehicle, seat)) {
            hasThermalImagingVehicle = true;
         }
      }

      if (ClientEventHandler.activeVehicleNvd && !ClientEventHandler.activeThermalImaging) {
         cir.cancel();
         cir.setReturnValue(1.0F);
      } else if (ClientEventHandler.activeThermalImaging || ClientEventHandler.hasThermalImagingGoggles() || hasThermalImagingVehicle) {
         cir.cancel();
         cir.setReturnValue(pLivingEntity.hasEffect(MobEffects.NIGHT_VISION) ? 1.0F : 0.0F);
      }
   }
}
