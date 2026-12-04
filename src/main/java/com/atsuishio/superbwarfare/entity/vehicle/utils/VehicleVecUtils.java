package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.data.StringOrVec3;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.math.Axis;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Quaternionfc;
import org.joml.Vector4d;

public final class VehicleVecUtils {
   @NotNull
   public static final VehicleVecUtils INSTANCE = new VehicleVecUtils();

   private VehicleVecUtils() {
   }

   @JvmStatic
   @NotNull
   public static final Vector4d transformPosition(@NotNull Matrix4d transform, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(transform, "transform");
      Vector4d var10000 = transform.transform(new Vector4d(x, y, z, 1.0));
      Intrinsics.checkNotNullExpressionValue(var10000, "transform(...)");
      return var10000;
   }

   @JvmStatic
   public static final double getYRotFromVector(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      return Mth.atan2(vec3.x, vec3.z) * (180.0 / Math.PI);
   }

   @JvmStatic
   public static final double getXRotFromVector(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      return Mth.atan2(vec3.y, vec3.horizontalDistance()) * (180.0 / Math.PI);
   }

   @JvmStatic
   public static final double getSubmergedHeight(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity.getFluidTypeHeight(entity.level().getFluidState(entity.blockPosition()).getFluidType());
   }

   @JvmStatic
   public static final double calculateAngle(@NotNull Vec3 move, @NotNull Vec3 view) {
      Intrinsics.checkNotNullParameter(move, "move");
      Intrinsics.checkNotNullParameter(view, "view");
      Vec3 nMove = move.multiply(1.0, 0.0, 1.0).normalize();
      Vec3 nView = view.multiply(1.0, 0.0, 1.0).normalize();
      Intrinsics.checkNotNull(nMove);
      Intrinsics.checkNotNull(nView);
      return VectorToolKt.angleTo(nMove, nView);
   }

   @NotNull
   public final Vec3 entityEyePos(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new Vec3(
         Mth.lerp(partialTicks, entity.xo, entity.getX()),
         Mth.lerp(partialTicks, entity.yo + entity.getEyeHeight(), entity.getEyeY()),
         Mth.lerp(partialTicks, entity.zo, entity.getZ())
      );
   }

   @NotNull
   public final Vec3 simulate3P(@NotNull Entity entity, float partialTicks, double distance, double height) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new Vec3(
         Mth.lerp(partialTicks, entity.xo, entity.getX()) - distance * entity.getViewVector(partialTicks).x,
         Mth.lerp(partialTicks, entity.yo + entity.getEyeHeight() + height, entity.getEyeY() + height) - distance * entity.getViewVector(partialTicks).y,
         Mth.lerp(partialTicks, entity.zo, entity.getZ()) - distance * entity.getViewVector(partialTicks).z
      );
   }

   public final void setDriverAngle(@NotNull VehicleEntity vehicle, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      if (vehicle.hasTurret()) {
         Vec3 barrelVector = vehicle.getBarrelVector(1.0F);
         double xRot = getXRotFromVector(barrelVector);
         double yRot = getYRotFromVector(barrelVector);
         player.xRotO = -((float)xRot);
         player.setXRot(-((float)xRot));
         player.yRotO = -((float)yRot);
         player.setYRot(-((float)yRot));
         player.setYHeadRot(-((float)yRot));
      } else {
         player.xRotO = vehicle.getXRot();
         player.setXRot(vehicle.getXRot());
         player.yRotO = vehicle.getYRot();
         player.setYRot(vehicle.getYRot());
      }
   }

   public final float getDamageSourceAngle(@NotNull VehicleEntity vehicle, @NotNull DamageSource source, float multiplier) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      Entity attacker = source.getDirectEntity();
      if (attacker == null) {
         attacker = source.getEntity();
      }

      if (attacker != null) {
         Vec3 toVec = new Vec3(vehicle.getX(), vehicle.getY() + vehicle.getBbHeight() / 2, vehicle.getZ()).vectorTo(attacker.position()).normalize();
         return (float)org.joml.Math.max(1.0F - multiplier * toVec.dot(vehicle.getViewVector(1.0F)), 0.5);
      } else {
         return 1.0F;
      }
   }

   @NotNull
   public final Vec3 getViewVec(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      GunData var10000 = vehicle.getGunData(vehicle.getSeatIndex(entity));
      if (var10000 == null) {
         Vec3 var21 = vehicle.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var21, "getViewVector(...)");
         return var21;
      } else {
         GunData data = var10000;
         StringOrVec3 stringOrVec3 = data.get(GunProp.SHOOT_POS).getViewDirection();
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks);
         } else if (stringOrVec3.isString()) {
            if (Intrinsics.areEqual(stringOrVec3.getString(), "Bomb")) {
               Vec3 bombHitPosO = ClientEventHandler.bombHitPosO;
               Vec3 bombHitPos = ClientEventHandler.bombHitPos;
               double bombHitPosX = Mth.lerp(partialTicks, bombHitPosO.x, bombHitPos.x);
               double bombHitPosY = Mth.lerp(partialTicks, bombHitPosO.y, bombHitPos.y);
               double bombHitPosZ = Mth.lerp(partialTicks, bombHitPosO.z, bombHitPos.z);
               Vec3 var20 = this.getViewPos(vehicle, entity, partialTicks).vectorTo(new Vec3(bombHitPosX, bombHitPosY, bombHitPosZ));
               Intrinsics.checkNotNullExpressionValue(var20, "vectorTo(...)");
               return var20;
            } else {
               String var10001 = stringOrVec3.getString();
               Intrinsics.checkNotNull(var10001);
               return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity));
            }
         } else {
            Vec3 var18 = stringOrVec3.getVec3();
            Intrinsics.checkNotNull(var18);
            Vec3 vec3 = var18;
            Vector4d worldPosition = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
               vec3.x + stringOrVec3.getVec3().x,
               vec3.y + stringOrVec3.getVec3().y,
               vec3.z + stringOrVec3.getVec3().z
            );
            Vector4d worldPositionO = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            );
            Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
            Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            Vec3 var19 = startPos.vectorTo(endPos).normalize();
            Intrinsics.checkNotNullExpressionValue(var19, "normalize(...)");
            return var19;
         }
      }
   }

   @NotNull
   public final Vec3 getViewPos(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      GunData var10000 = vehicle.getGunData(vehicle.getSeatIndex(entity));
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks);
      } else {
         GunData data = var10000;
         Vec3 vec3 = data.get(GunProp.SHOOT_POS).getViewPosition();
         Vec3 var7;
         if (vec3 == null) {
            var7 = vehicle.getCameraPos(entity, partialTicks);
         } else {
            Vector4d worldPosition = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            );
            var7 = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
         }

         return var7;
      }
   }

   @Nullable
   public final Vec3 getSeekVec(@NotNull VehicleEntity vehicle, @Nullable Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GunData var10000 = vehicle.getGunData(vehicle.getSeatIndex(entity));
      if (var10000 == null) {
         return vehicle.getViewVector(partialTicks);
      } else {
         GunData data = var10000;
         SeekWeaponInfo var11 = data.get(GunProp.SEEK_WEAPON_INFO);
         StringOrVec3 stringOrVec3 = var11 != null ? var11.getSeekDirection() : null;
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks);
         } else if (stringOrVec3.isString()) {
            String var10001 = stringOrVec3.getString();
            Intrinsics.checkNotNull(var10001);
            return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity));
         } else {
            Vec3 var12 = stringOrVec3.getVec3();
            Intrinsics.checkNotNull(var12);
            Vec3 vec3 = var12;
            Vector4d worldPosition = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
               vec3.x + stringOrVec3.getVec3().x,
               vec3.y + stringOrVec3.getVec3().y,
               vec3.z + stringOrVec3.getVec3().z
            );
            Vector4d worldPositionO = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            );
            Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
            Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            return startPos.vectorTo(endPos).normalize();
         }
      }
   }

   @NotNull
   public final Vec3 getShootVec(@NotNull VehicleEntity vehicle, @Nullable Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GunData var10000 = vehicle.getGunData(vehicle.getSeatIndex(entity));
      if (var10000 == null) {
         Vec3 var13 = vehicle.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var13, "getViewVector(...)");
         return var13;
      } else {
         GunData data = var10000;
         StringOrVec3 stringOrVec3 = data.fireDirection();
         if (stringOrVec3.isString()) {
            String var14 = stringOrVec3.getString();
            Intrinsics.checkNotNull(var14);
            return vehicle.getVectorFromString(var14, partialTicks, vehicle.getSeatIndex(entity));
         } else {
            Vec3 vec3 = data.firePosition();
            Matrix4d var11 = vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks);
            double var10001 = vec3.x;
            Vec3 var10002 = stringOrVec3.getVec3();
            Intrinsics.checkNotNull(var10002);
            Vector4d worldPosition = transformPosition(var11, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z);
            Vector4d worldPositionO = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            );
            Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
            Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            Vec3 var12 = startPos.vectorTo(endPos).normalize();
            Intrinsics.checkNotNullExpressionValue(var12, "normalize(...)");
            return var12;
         }
      }
   }

   @NotNull
   public final Vec3 getShootVec(@NotNull VehicleEntity vehicle, @NotNull String weaponName, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = vehicle.getGunData(weaponName);
      if (var10000 == null) {
         Vec3 var13 = vehicle.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var13, "getViewVector(...)");
         return var13;
      } else {
         GunData data = var10000;
         StringOrVec3 stringOrVec3 = data.fireDirection();
         if (stringOrVec3.isString()) {
            return vehicle.getVectorFromString(stringOrVec3.getString(), partialTicks);
         } else {
            Vec3 vec3 = data.firePosition();
            Matrix4d var11 = vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks);
            double var10001 = vec3.x;
            Vec3 var10002 = stringOrVec3.getVec3();
            Intrinsics.checkNotNull(var10002);
            Vector4d worldPosition = transformPosition(var11, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z);
            Vector4d worldPositionO = transformPosition(
               vehicle.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            );
            Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
            Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            Vec3 var12 = startPos.vectorTo(endPos).normalize();
            Intrinsics.checkNotNullExpressionValue(var12, "normalize(...)");
            return var12;
         }
      }
   }

   @NotNull
   public final Vec3 getCameraPos(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = vehicle.getSeatIndex(entity);
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(vehicle.computed().seats(), index);
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks);
      } else {
         SeatInfo seat = var10000;
         CameraPos var10 = seat.getCameraPos();
         if (var10 == null) {
            return this.entityEyePos(entity, partialTicks);
         } else {
            CameraPos data = var10;
            if (data.getUseSimulate3P()) {
               Vec2 simulate3PPos = data.getSimulate3PPos();
               return this.simulate3P(entity, partialTicks, simulate3PPos.x, simulate3PPos.y);
            } else if (data.getUseFixedCameraPos()) {
               Vec3 vec3 = data.getPosition();
               Vector4d worldPosition = transformPosition(vehicle.getTransformFromString(data.getTransform(), partialTicks), vec3.x, vec3.y, vec3.z);
               return new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            } else {
               return this.entityEyePos(entity, partialTicks);
            }
         }
      }
   }

   @NotNull
   public final Vec3 getCameraDirection(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = vehicle.getSeatIndex(entity);
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(vehicle.computed().seats(), index);
      if (var10000 == null) {
         Vec3 var19 = entity.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var19, "getViewVector(...)");
         return var19;
      } else {
         SeatInfo seat = var10000;
         CameraPos var13 = seat.getCameraPos();
         if (var13 == null) {
            Vec3 var18 = entity.getViewVector(partialTicks);
            Intrinsics.checkNotNullExpressionValue(var18, "getViewVector(...)");
            return var18;
         } else {
            CameraPos data = var13;
            if (data.getUseSimulate3P()) {
               Vec3 var17 = entity.getViewVector(partialTicks);
               Intrinsics.checkNotNullExpressionValue(var17, "getViewVector(...)");
               return var17;
            } else {
               StringOrVec3 stringOrVec3 = data.getDirection();
               if (stringOrVec3.isString()) {
                  Vec3 var16;
                  if (Intrinsics.areEqual(stringOrVec3.getString(), "Default")) {
                     if (ClientEventHandler.zoomVehicle) {
                        var16 = vehicle.getZoomDirection(entity, partialTicks);
                     } else {
                        Vec3 var12 = entity.getViewVector(partialTicks);
                        Intrinsics.checkNotNull(var12);
                        var16 = var12;
                     }
                  } else {
                     String var20 = stringOrVec3.getString();
                     Intrinsics.checkNotNull(var20);
                     var16 = vehicle.getVectorFromString(var20, partialTicks, vehicle.getSeatIndex(entity));
                  }

                  return var16;
               } else {
                  Vec3 vec3 = data.getPosition();
                  Matrix4d var14 = vehicle.getTransformFromString(data.getTransform(), partialTicks);
                  double var10001 = vec3.x;
                  Vec3 var10002 = stringOrVec3.getVec3();
                  Intrinsics.checkNotNull(var10002);
                  Vector4d worldPosition = transformPosition(var14, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z);
                  Vec3 startPos = this.getCameraPos(vehicle, entity, partialTicks);
                  Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
                  Vec3 var15 = startPos.vectorTo(endPos).normalize();
                  Intrinsics.checkNotNullExpressionValue(var15, "normalize(...)");
                  return var15;
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 getZoomPos(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = vehicle.getSeatIndex(entity);
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(vehicle.computed().seats(), index);
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks);
      } else {
         SeatInfo seat = var10000;
         CameraPos var9 = seat.getCameraPos();
         if (var9 == null) {
            return this.entityEyePos(entity, partialTicks);
         } else {
            CameraPos data = var9;
            Vec3 vec3 = data.getZoomPosition();
            Vec3 var10;
            if (vec3 != null) {
               Vector4d worldPosition = transformPosition(vehicle.getTransformFromString(data.getTransform(), partialTicks), vec3.x, vec3.y, vec3.z);
               var10 = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            } else {
               var10 = this.getCameraPos(vehicle, entity, partialTicks);
            }

            return var10;
         }
      }
   }

   @NotNull
   public final Vec3 getZoomDirection(@NotNull VehicleEntity vehicle, @NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = vehicle.getSeatIndex(entity);
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(vehicle.computed().seats(), index);
      if (var10000 == null) {
         Vec3 var19 = entity.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var19, "getViewVector(...)");
         return var19;
      } else {
         SeatInfo seat = var10000;
         CameraPos var13 = seat.getCameraPos();
         if (var13 == null) {
            Vec3 var18 = entity.getViewVector(partialTicks);
            Intrinsics.checkNotNullExpressionValue(var18, "getViewVector(...)");
            return var18;
         } else {
            CameraPos data = var13;
            StringOrVec3 stringOrVec3 = data.getZoomDirection();
            if (stringOrVec3 != null) {
               Vec3 var15;
               if (stringOrVec3.isString()) {
                  String var10001 = stringOrVec3.getString();
                  Intrinsics.checkNotNull(var10001);
                  var15 = vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity));
               } else {
                  Vec3 var16 = data.getZoomPosition();
                  if (var16 == null) {
                     var16 = Vec3.ZERO;
                  }

                  Vec3 vec3 = var16;
                  Matrix4d var17 = vehicle.getTransformFromString(data.getTransform(), partialTicks);
                  double var20 = vec3.x;
                  Vec3 var10002 = stringOrVec3.getVec3();
                  Intrinsics.checkNotNull(var10002);
                  Vector4d worldPosition = transformPosition(var17, var20 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z);
                  Vec3 startPos = vehicle.getShootPos(entity, partialTicks);
                  Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
                  Vec3 var8 = startPos.vectorTo(endPos).normalize();
                  Intrinsics.checkNotNull(var8);
                  var15 = var8;
               }

               return var15;
            } else {
               Vec3 var14 = entity.getViewVector(partialTicks);
               Intrinsics.checkNotNullExpressionValue(var14, "getViewVector(...)");
               return var14;
            }
         }
      }
   }

   @NotNull
   public final Matrix4d getVehicleYawOffsetTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = new Matrix4d();
      Vec3 chassisPosition = vehicle.getResolvedChassisPosition(partialTicks);
      transform.translate(chassisPosition.x, chassisPosition.y + vehicle.getRotateOffsetHeight(), chassisPosition.z);
      transform.rotate((Quaternionfc)Axis.YP.rotationDegrees(-vehicle.getResolvedChassisYaw(partialTicks)));
      return transform;
   }

   @NotNull
   public final Matrix4d getVehicleYOffsetTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = this.getVehicleYawOffsetTransform(vehicle, partialTicks);
      transform.rotate((Quaternionfc)Axis.XP.rotationDegrees(vehicle.getPitch(partialTicks)));
      transform.rotate((Quaternionfc)Axis.ZP.rotationDegrees(vehicle.getRoll(partialTicks)));
      return transform;
   }

   @NotNull
   public final Matrix4d getVehicleFlatTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = new Matrix4d();
      Vec3 chassisPosition = vehicle.getResolvedChassisPosition(partialTicks);
      transform.translate(chassisPosition.x, chassisPosition.y, chassisPosition.z);
      transform.rotate((Quaternionfc)Axis.YP.rotationDegrees(-vehicle.getResolvedChassisYaw(partialTicks)));
      return transform;
   }

   @NotNull
   public final Matrix4d getClientVehicleYawOffsetTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = new Matrix4d();
      Vec3 chassisPosition = vehicle.getResolvedChassisPosition(partialTicks);
      transform.translate(chassisPosition.x, chassisPosition.y + vehicle.getRotateOffsetHeight(), chassisPosition.z);
      transform.rotate((Quaternionfc)Axis.YP.rotationDegrees((float)(-vehicle.getResolvedChassisYaw(partialTicks) + ClientMouseHandler.freeCameraYaw)));
      return transform;
   }

   @NotNull
   public final Matrix4d getClientVehicleTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = this.getClientVehicleYawOffsetTransform(vehicle, partialTicks);
      transform.rotate((Quaternionfc)Axis.XP.rotationDegrees((float)(vehicle.getPitch(partialTicks) + ClientMouseHandler.freeCameraPitch)));
      return transform;
   }

   @NotNull
   public final Matrix4d getTurretTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transformV = vehicle.getVehicleTransformWithCustomPitch(partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 var10000 = vehicle.getTurretPos();
      if (var10000 == null) {
         return transformV;
      } else {
         Vec3 pos = var10000;
         Vector4d worldPosition = transformPosition(transform, pos.x, pos.y, pos.z);
         transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z);
         transformV.rotate((Quaternionfc)Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, vehicle.getTurretYRotO(), vehicle.getTurretYRot())));
         return transformV;
      }
   }

   @NotNull
   public final Vec3 getTurretVector(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = this.getTurretTransform(vehicle, partialTicks);
      Vector4d rootPosition = transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d targetPosition = transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(new Vec3(targetPosition.x, targetPosition.y, targetPosition.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public final Matrix4d getBarrelTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transformT = this.getTurretTransform(vehicle, partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 pos = vehicle.getBarrelPosition();
      Intrinsics.checkNotNull(pos);
      Vector4d worldPosition = transformPosition(transform, pos.x, pos.y, pos.z);
      transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      float x = Mth.lerp(partialTicks, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
      transformT.rotate((Quaternionfc)Axis.XP.rotationDegrees(x));
      return transformT;
   }

   @NotNull
   public final Matrix4d getGunTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      boolean hullParented = vehicle.isHullParentedPassengerWeaponStation();
      Matrix4d transformT = hullParented ? vehicle.getVehicleTransform(partialTicks) : this.getTurretTransform(vehicle, partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 var10000 = vehicle.getPassengerWeaponStationPosition();
      if (var10000 == null) {
         return transformT;
      } else {
         Vec3 pos = var10000;
         Vector4d worldPosition = transformPosition(transform, pos.x, pos.y, pos.z);
         transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z);
         float stationYaw = Mth.rotLerp(partialTicks, vehicle.getGunYRotO(), vehicle.getGunYRot());
         float relativeYaw = hullParented ? stationYaw : stationYaw - Mth.rotLerp(partialTicks, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
         transformT.rotate((Quaternionfc)Axis.YP.rotationDegrees(Mth.wrapDegrees(relativeYaw + vehicle.getPassengerWeaponStationBaseYawDegrees())));
         return transformT;
      }
   }

   @NotNull
   public final Matrix4d getPassengerWeaponStationBarrelTransform(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transformG = this.getGunTransform(vehicle, partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 pos = vehicle.getPassengerWeaponStationBarrelPosition();
      Intrinsics.checkNotNull(pos);
      Vector4d worldPosition = transformPosition(transform, pos.x, pos.y, pos.z);
      transformG.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      float x = Mth.lerp(partialTicks, vehicle.getGunXRotO(), vehicle.getGunXRot());
      transformG.rotate((Quaternionfc)Axis.XP.rotationDegrees(x));
      return transformG;
   }

   @NotNull
   public final Vec3 getPassengerWeaponStationVector(@NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Matrix4d transform = this.getPassengerWeaponStationBarrelTransform(vehicle, partialTicks);
      Vector4d rootPosition = transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d targetPosition = transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(new Vec3(targetPosition.x, targetPosition.y, targetPosition.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }
}
