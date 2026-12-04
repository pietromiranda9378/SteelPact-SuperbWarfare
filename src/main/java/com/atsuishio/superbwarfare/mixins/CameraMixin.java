package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.ICustomCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraFrameDiagnostic;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin implements ICustomCamera {
   @Shadow
   @Final
   private Quaternionf rotation;
   @Shadow
   @Final
   private Vector3f forwards;
   @Shadow
   @Final
   private Vector3f up;
   @Shadow
   @Final
   private Vector3f left;
   @Shadow
   private float xRot;
   @Shadow
   private float yRot;

   @Shadow(aliases = "Lnet/minecraft/client/Camera;setRotation(FF)V")
   protected abstract void setRotation(float var1, float var2);

   @Shadow(aliases = "Lnet/minecraft/client/Camera;setPosition(DDD)V")
   protected abstract void setPosition(double var1, double var3, double var5);

   @Inject(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0),
      method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
      cancellable = true
   )
   private void onSetup(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTicks, CallbackInfo info) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
            DroneEntity drone = EntityFindUtil.findDrone(player.level(), stack.getOrCreateTag().getString("LinkedDrone"));
            if (drone != null) {
               boolean firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
                  || Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
               if (firstPerson) {
                  Matrix4d transform = superbWarfare$getDroneTransform(drone, partialTicks);
                  double x0 = 0.0;
                  double y0 = 0.075;
                  double z0 = 0.18;
                  Vector4d worldPosition = superbWarfare$transformPosition(transform, x0, y0, z0);
                  this.setRotation(drone.getYaw(partialTicks), drone.getPitch(partialTicks));
                  this.setPosition(worldPosition.x, worldPosition.y, worldPosition.z);
                  info.cancel();
               } else {
                  Vec2 rotation = drone.getCameraRotation(partialTicks, player, false, false);
                  if (rotation != null) {
                     this.setRotation(rotation.x, rotation.y);
                  }

                  Vec3 position = drone.getCameraPosition(partialTicks, player, false, false);
                  if (position != null) {
                     this.setPosition(position.x, position.y, position.z);
                  }

                  if (rotation != null || position != null) {
                     info.cancel();
                  }
               }
            }

            return;
         }

         if (player.getVehicle() instanceof VehicleEntity vehicle) {
            if (VehicleFreeCameraController.hasPresentation(player, vehicle)) {
               VehicleFreeCameraController.followBody(player, vehicle, partialTicks);
               VehicleCameraResolver.updateFreeCameraSession(player.getUUID(), true);
               return;
            }

            VehicleCameraResolver.updateFreeCameraSession(player.getUUID(), false);
            boolean firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;
            boolean attachmentZoom = ClientEventHandler.zoomVehicle && firstPerson;
            Vec2 rotationx = vehicle.getCameraRotation(partialTicks, player, attachmentZoom, firstPerson);
            if (rotationx != null) {
               VehicleCameraFrameDiagnostic.requestedRotation(rotationx.x, rotationx.y);
               this.setRotation(rotationx.x, rotationx.y);
            }

            Vec3 positionx = vehicle.getCameraPosition(partialTicks, player, attachmentZoom, firstPerson);
            if (positionx != null) {
               this.setPosition(positionx.x, positionx.y, positionx.z);
            }

            if (positionx != null) {
               info.cancel();
            }
         }
      }
   }

   @Redirect(
      method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0)
   )
   private void superbWarfare$applyHeldFreeCameraRotation(Camera camera, float yaw, float pitch) {
      LocalPlayer player = Minecraft.getInstance().player;
      VehicleEntity vehicle = player != null && player.getVehicle() instanceof VehicleEntity mountedVehicle ? mountedVehicle : null;
      Vec2 freeCameraRotation = vehicle == null ? null : VehicleFreeCameraController.rotationOverride(player, vehicle);
      if (freeCameraRotation == null) {
         this.setRotation(yaw, pitch);
      } else if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
         this.setRotation(freeCameraRotation.x - 180.0F, -freeCameraRotation.y);
      } else {
         this.setRotation(freeCameraRotation.x, freeCameraRotation.y);
      }
   }

   @Unique
   private static Matrix4d superbWarfare$getDroneTransform(DroneEntity vehicle, float ticks) {
      Matrix4d transform = new Matrix4d();
      transform.translate(Mth.lerp(ticks, vehicle.xo, vehicle.getX()), Mth.lerp(ticks, vehicle.yo, vehicle.getY()), Mth.lerp(ticks, vehicle.zo, vehicle.getZ()));
      transform.rotate(Axis.YP.rotationDegrees(-vehicle.getYaw(ticks)));
      transform.rotate(Axis.XP.rotationDegrees(vehicle.getBodyPitch(ticks)));
      transform.rotate(Axis.ZP.rotationDegrees(vehicle.getRoll(ticks)));
      return transform;
   }

   @Unique
   private static Vector4d superbWarfare$transformPosition(Matrix4d transform, double x, double y, double z) {
      return transform.transform(new Vector4d(x, y, z, 1.0));
   }

   @Inject(method = "setup", at = @At("TAIL"))
   public void superbWarfare$setup(BlockGetter area, Entity entity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      VehicleCameraFrameDiagnostic.setupTail();
      if (entity instanceof Player player && player.getVehicle() instanceof VehicleEntity vehicle) {
         Vec2 freeCameraRotation = VehicleFreeCameraController.rotationOverride(player, vehicle);
         if (freeCameraRotation != null) {
            Vec3 position = vehicle.getCameraPosition(
               tickDelta,
               player,
               ClientEventHandler.zoomVehicle && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON,
               Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
            );
            if (position != null) {
               this.setPosition(position.x, position.y, position.z);
            }

            VehicleCameraFrameDiagnostic.requestedRotation(freeCameraRotation.x, freeCameraRotation.y);
            this.setRotation(freeCameraRotation.x, freeCameraRotation.y);
            if (position != null) {
               return;
            }
         }
      }

      if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK
         && entity instanceof Player playerx
         && playerx.getMainHandItem().getItem() instanceof GunItem
         && Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos) > 0.0) {
         this.move(
            -this.getMaxZoom(-2.9 * Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos)),
            0.0,
            -ClientEventHandler.cameraLocation * Math.max(ClientEventHandler.bowPullPos, ClientEventHandler.zoomPos)
         );
      } else if (thirdPerson && entity.getVehicle() instanceof VehicleEntity vehiclex) {
         Vec3 var14 = vehiclex.getThirdPersonCameraPosition();
         this.move(-this.getMaxZoom(var14.x()), var14.y(), var14.z());
      }
   }

   @Shadow
   protected abstract void move(double var1, double var3, double var5);

   @Shadow
   protected abstract double getMaxZoom(double var1);

   @Override
   public Quaternionf superbwarfare$getRotation() {
      return this.rotation;
   }
}
