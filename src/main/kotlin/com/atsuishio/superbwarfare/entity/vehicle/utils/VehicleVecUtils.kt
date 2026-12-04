package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.math.Axis
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Quaternionfc
import org.joml.Vector4d

public object VehicleVecUtils {
   @JvmStatic
   public fun transformPosition(transform: Matrix4d, x: Double, y: Double, z: Double): Vector4d {
      val var10000: Vector4d = transform.transform(Vector4d(x, y, z, 1.0))
      return var10000
   }

   @JvmStatic
   public fun getYRotFromVector(vec3: Vec3): Double {
      return Mth.atan2(vec3.x, vec3.z) * (180.0 / Math.PI)
   }

   @JvmStatic
   public fun getXRotFromVector(vec3: Vec3): Double {
      return Mth.atan2(vec3.y, vec3.horizontalDistance()) * (180.0 / Math.PI)
   }

   @JvmStatic
   public fun getSubmergedHeight(entity: Entity): Double {
      return entity.getFluidTypeHeight(entity.level().getFluidState(entity.blockPosition()).getFluidType())
   }

   @JvmStatic
   public fun calculateAngle(move: Vec3, view: Vec3): Double {
      val nMove: Vec3 = move.multiply(1.0, 0.0, 1.0).normalize()
      val nView: Vec3 = view.multiply(1.0, 0.0, 1.0).normalize()
      return VectorToolKt.angleTo(nMove, nView)
   }

   public fun entityEyePos(entity: Entity, partialTicks: Float): Vec3 {
      return Vec3(
         Mth.lerp(partialTicks.toDouble(), entity.xo, entity.getX()),
         Mth.lerp(partialTicks.toDouble(), entity.yo + entity.getEyeHeight().toDouble(), entity.getEyeY()),
         Mth.lerp(partialTicks.toDouble(), entity.zo, entity.getZ())
      )
   }

   public fun simulate3P(entity: Entity, partialTicks: Float, distance: Double, height: Double): Vec3 {
      return Vec3(
         Mth.lerp(partialTicks.toDouble(), entity.xo, entity.getX()) - distance * entity.getViewVector(partialTicks).x,
         Mth.lerp(partialTicks.toDouble(), entity.yo + entity.getEyeHeight().toDouble() + height, entity.getEyeY() + height)
            - distance * entity.getViewVector(partialTicks).y,
         Mth.lerp(partialTicks.toDouble(), entity.zo, entity.getZ()) - distance * entity.getViewVector(partialTicks).z
      )
   }

   public fun setDriverAngle(vehicle: VehicleEntity, player: Player) {
      if (vehicle.hasTurret()) {
         val barrelVector: Vec3 = vehicle.getBarrelVector(1.0F)
         val xRot: Double = getXRotFromVector(barrelVector)
         val yRot: Double = getYRotFromVector(barrelVector)
         player.xRotO = -(xRot.toFloat())
         player.setXRot(-(xRot.toFloat()))
         player.yRotO = -(yRot.toFloat())
         player.setYRot(-(yRot.toFloat()))
         player.setYHeadRot(-(yRot.toFloat()))
      } else {
         player.xRotO = vehicle.getXRot()
         player.setXRot(vehicle.getXRot())
         player.yRotO = vehicle.getYRot()
         player.setYRot(vehicle.getYRot())
      }
   }

   public fun getDamageSourceAngle(vehicle: VehicleEntity, source: DamageSource, multiplier: Float): Float {
      run label13@{
         var attacker: Entity = source.getDirectEntity()
         if (attacker == null) {
            attacker = source.getEntity()
         }

         return if (attacker != null)
            org.joml.Math.max.toFloat()(
               1.0F.toDouble()
                  - multiplier.toDouble()
                     * Vec3(vehicle.getX(), vehicle.getY() + (double)(vehicle.getBbHeight() / 2.toFloat()), vehicle.getZ())
                        .vectorTo(attacker.position())
                        .normalize()
                        .dot(vehicle.getViewVector(1.0F)),
               0.5
            )
            else
            1.0F
      }
   }

   public fun getViewVec(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         val var21: Vec3 = vehicle.getViewVector(partialTicks)
         return var21
      } else {
         val stringOrVec3: StringOrVec3 = var10000.get(GunProp.SHOOT_POS).getViewDirection()
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks)
         } else if (stringOrVec3.isString()) {
            if (stringOrVec3.getString() == "Bomb") {
               val var14: Vec3 = ClientEventHandler.bombHitPosO
               val var15: Vec3 = ClientEventHandler.bombHitPos
               val var20: Vec3 = this.getViewPos(vehicle, entity, partialTicks)
                  .vectorTo(
                     Vec3(
                        Mth.lerp(partialTicks.toDouble(), ClientEventHandler.bombHitPosO.x, ClientEventHandler.bombHitPos.x),
                        Mth.lerp(partialTicks.toDouble(), var14.y, var15.y),
                        Mth.lerp(partialTicks.toDouble(), var14.z, var15.z)
                     )
                  )
               return var20
            } else {
               val var10001: java.lang.String = stringOrVec3.getString()
               return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
            }
         } else {
            val var18: Vec3 = stringOrVec3.getVec3()
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
               var18.x + stringOrVec3.getVec3().x,
               var18.y + stringOrVec3.getVec3().y,
               var18.z + stringOrVec3.getVec3().z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), var18.x, var18.y, var18.z
            )
            val var19: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
            return var19
         }
      }
   }

   public fun getViewPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks)
      } else {
         val vec3: Vec3 = var10000.get(GunProp.SHOOT_POS).getViewPosition()
         val var7: Vec3
         if (vec3 == null) {
            var7 = vehicle.getCameraPos(entity, partialTicks)
         } else {
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            )
            var7 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         }

         return var7
      }
   }

   public fun getSeekVec(vehicle: VehicleEntity, entity: Entity?, partialTicks: Float): Vec3? {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         return vehicle.getViewVector(partialTicks)
      } else {
         val var11: SeekWeaponInfo = var10000.get(GunProp.SEEK_WEAPON_INFO)
         val stringOrVec3: StringOrVec3 = if (var11 != null) var11.getSeekDirection() else null
         if (stringOrVec3 == null) {
            return vehicle.getShootVec(entity, partialTicks)
         } else if (stringOrVec3.isString()) {
            val var10001: java.lang.String = stringOrVec3.getString()
            return vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
         } else {
            val var12: Vec3 = stringOrVec3.getVec3()
            val worldPosition: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
               var12.x + stringOrVec3.getVec3().x,
               var12.y + stringOrVec3.getVec3().y,
               var12.z + stringOrVec3.getVec3().z
            )
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), var12.x, var12.y, var12.z
            )
            return Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
         }
      }
   }

   public fun getShootVec(vehicle: VehicleEntity, entity: Entity?, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(entity))
      if (var10000 == null) {
         val var13: Vec3 = vehicle.getViewVector(partialTicks)
         return var13
      } else {
         val stringOrVec3: StringOrVec3 = var10000.fireDirection()
         if (stringOrVec3.isString()) {
            val var14: java.lang.String = stringOrVec3.getString()
            return vehicle.getVectorFromString(var14, partialTicks, vehicle.getSeatIndex(entity))
         } else {
            val vec3: Vec3 = var10000.firePosition()
            val var11: Matrix4d = vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks)
            val var10001: Double = vec3.x
            val var10002: Vec3 = stringOrVec3.getVec3()
            val worldPosition: Vector4d = transformPosition(var11, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z)
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            )
            val var12: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
            return var12
         }
      }
   }

   public fun getShootVec(vehicle: VehicleEntity, weaponName: String, partialTicks: Float): Vec3 {
      val var10000: GunData = vehicle.getGunData(weaponName)
      if (var10000 == null) {
         val var13: Vec3 = vehicle.getViewVector(partialTicks)
         return var13
      } else {
         val stringOrVec3: StringOrVec3 = var10000.fireDirection()
         if (stringOrVec3.isString()) {
            return vehicle.getVectorFromString(stringOrVec3.getString(), partialTicks)
         } else {
            val vec3: Vec3 = var10000.firePosition()
            val var11: Matrix4d = vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks)
            val var10001: Double = vec3.x
            val var10002: Vec3 = stringOrVec3.getVec3()
            val worldPosition: Vector4d = transformPosition(var11, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z)
            val worldPositionO: Vector4d = transformPosition(
               vehicle.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
            )
            val var12: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
               .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
               .normalize()
            return var12
         }
      }
   }

   public fun getCameraPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks)
      } else {
         val var10: CameraPos = var10000.getCameraPos()
         if (var10 == null) {
            return this.entityEyePos(entity, partialTicks)
         } else if (var10.getUseSimulate3P()) {
            val var9: Vec2 = var10.getSimulate3PPos()
            return this.simulate3P(entity, partialTicks, var9.x.toDouble(), var9.y.toDouble())
         } else if (var10.getUseFixedCameraPos()) {
            val vec3: Vec3 = var10.getPosition()
            val worldPosition: Vector4d = transformPosition(vehicle.getTransformFromString(var10.getTransform(), partialTicks), vec3.x, vec3.y, vec3.z)
            return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         } else {
            return this.entityEyePos(entity, partialTicks)
         }
      }
   }

   public fun getCameraDirection(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         val var19: Vec3 = entity.getViewVector(partialTicks)
         return var19
      } else {
         val var13: CameraPos = var10000.getCameraPos()
         if (var13 == null) {
            val var18: Vec3 = entity.getViewVector(partialTicks)
            return var18
         } else if (var13.getUseSimulate3P()) {
            val var17: Vec3 = entity.getViewVector(partialTicks)
            return var17
         } else {
            val stringOrVec3: StringOrVec3 = var13.getDirection()
            if (stringOrVec3.isString()) {
               val var16: Vec3
               if (stringOrVec3.getString() == "Default") {
                  if (ClientEventHandler.zoomVehicle) {
                     var16 = vehicle.getZoomDirection(entity, partialTicks)
                  } else {
                     val var12: Vec3 = entity.getViewVector(partialTicks)
                     var16 = var12
                  }
               } else {
                  val var20: java.lang.String = stringOrVec3.getString()
                  var16 = vehicle.getVectorFromString(var20, partialTicks, vehicle.getSeatIndex(entity))
               }

               return var16
            } else {
               val vec3: Vec3 = var13.getPosition()
               val var14: Matrix4d = vehicle.getTransformFromString(var13.getTransform(), partialTicks)
               val var10001: Double = vec3.x
               val var10002: Vec3 = stringOrVec3.getVec3()
               val worldPosition: Vector4d = transformPosition(
                  var14, var10001 + var10002.x, vec3.y + stringOrVec3.getVec3().y, vec3.z + stringOrVec3.getVec3().z
               )
               val var15: Vec3 = this.getCameraPos(vehicle, entity, partialTicks)
                  .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
                  .normalize()
               return var15
            }
         }
      }
   }

   public fun getZoomPos(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         return this.entityEyePos(entity, partialTicks)
      } else {
         val var9: CameraPos = var10000.getCameraPos()
         if (var9 == null) {
            return this.entityEyePos(entity, partialTicks)
         } else {
            val vec3: Vec3 = var9.getZoomPosition()
            val var10: Vec3
            if (vec3 != null) {
               val worldPosition: Vector4d = transformPosition(vehicle.getTransformFromString(var9.getTransform(), partialTicks), vec3.x, vec3.y, vec3.z)
               var10 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            } else {
               var10 = this.getCameraPos(vehicle, entity, partialTicks)
            }

            return var10
         }
      }
   }

   public fun getZoomDirection(vehicle: VehicleEntity, entity: Entity, partialTicks: Float): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), vehicle.getSeatIndex(entity)) as SeatInfo
      if (var10000 == null) {
         val var19: Vec3 = entity.getViewVector(partialTicks)
         return var19
      } else {
         val var13: CameraPos = var10000.getCameraPos()
         if (var13 == null) {
            val var18: Vec3 = entity.getViewVector(partialTicks)
            return var18
         } else {
            val stringOrVec3: StringOrVec3 = var13.getZoomDirection()
            if (stringOrVec3 != null) {
               val var15: Vec3
               if (stringOrVec3.isString()) {
                  val var10001: java.lang.String = stringOrVec3.getString()
                  var15 = vehicle.getVectorFromString(var10001, partialTicks, vehicle.getSeatIndex(entity))
               } else {
                  var var16: Vec3 = var13.getZoomPosition()
                  if (var16 == null) {
                     var16 = Vec3.ZERO
                  }

                  val var17: Matrix4d = vehicle.getTransformFromString(var13.getTransform(), partialTicks)
                  val var20: Double = var16.x
                  val var10002: Vec3 = stringOrVec3.getVec3()
                  val worldPosition: Vector4d = transformPosition(
                     var17, var20 + var10002.x, var16.y + stringOrVec3.getVec3().y, var16.z + stringOrVec3.getVec3().z
                  )
                  val var8: Vec3 = vehicle.getShootPos(entity, partialTicks).vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z)).normalize()
                  var15 = var8
               }

               return var15
            } else {
               val var14: Vec3 = entity.getViewVector(partialTicks)
               return var14
            }
         }
      }
   }

   public fun getVehicleYawOffsetTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      val chassisPosition: Vec3 = vehicle.getResolvedChassisPosition(partialTicks)
      transform.translate(chassisPosition.x, chassisPosition.y + vehicle.getRotateOffsetHeight(), chassisPosition.z)
      transform.rotate(Axis.YP.rotationDegrees(-vehicle.getResolvedChassisYaw(partialTicks)) as Quaternionfc)
      return transform
   }

   public fun getVehicleYOffsetTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = this.getVehicleYawOffsetTransform(vehicle, partialTicks)
      transform.rotate(Axis.XP.rotationDegrees(vehicle.getPitch(partialTicks)) as Quaternionfc)
      transform.rotate(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTicks)) as Quaternionfc)
      return transform
   }

   public fun getVehicleFlatTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      val chassisPosition: Vec3 = vehicle.getResolvedChassisPosition(partialTicks)
      transform.translate(chassisPosition.x, chassisPosition.y, chassisPosition.z)
      transform.rotate(Axis.YP.rotationDegrees(-vehicle.getResolvedChassisYaw(partialTicks)) as Quaternionfc)
      return transform
   }

   public fun getClientVehicleYawOffsetTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      val chassisPosition: Vec3 = vehicle.getResolvedChassisPosition(partialTicks)
      transform.translate(chassisPosition.x, chassisPosition.y + vehicle.getRotateOffsetHeight(), chassisPosition.z)
      transform.rotate(
         Axis.YP.rotationDegrees((float)((double)(-vehicle.getResolvedChassisYaw(partialTicks)) + ClientMouseHandler.freeCameraYaw)) as Quaternionfc
      )
      return transform
   }

   public fun getClientVehicleTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = this.getClientVehicleYawOffsetTransform(vehicle, partialTicks)
      transform.rotate(Axis.XP.rotationDegrees((float)(vehicle.getPitch(partialTicks).toDouble() + ClientMouseHandler.freeCameraPitch)) as Quaternionfc)
      return transform
   }

   public fun getTurretTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformV: Matrix4d = vehicle.getVehicleTransformWithCustomPitch(partialTicks)
      val transform: Matrix4d = Matrix4d()
      val var10000: Vec3 = vehicle.getTurretPos()
      if (var10000 == null) {
         return transformV
      } else {
         val worldPosition: Vector4d = transformPosition(transform, var10000.x, var10000.y, var10000.z)
         transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
         transformV.rotate(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, vehicle.getTurretYRotO(), vehicle.getTurretYRot())) as Quaternionfc)
         return transformV
      }
   }

   public fun getTurretVector(vehicle: VehicleEntity, partialTicks: Float): Vec3 {
      val transform: Matrix4d = this.getTurretTransform(vehicle, partialTicks)
      val rootPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }

   public fun getBarrelTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformT: Matrix4d = this.getTurretTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val pos: Vec3 = vehicle.getBarrelPosition()
      val worldPosition: Vector4d = transformPosition(transform, pos.x, pos.y, pos.z)
      transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformT.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, vehicle.getTurretXRotO(), vehicle.getTurretXRot())) as Quaternionfc)
      return transformT
   }

   public fun getGunTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val hullParented: Boolean = vehicle.isHullParentedPassengerWeaponStation()
      val transformT: Matrix4d = if (hullParented) vehicle.getVehicleTransform(partialTicks) else this.getTurretTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val var10000: Vec3 = vehicle.getPassengerWeaponStationPosition()
      if (var10000 == null) {
         return transformT
      } else {
         val worldPosition: Vector4d = transformPosition(transform, var10000.x, var10000.y, var10000.z)
         transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z)
         val stationYaw: Float = Mth.rotLerp(partialTicks, vehicle.getGunYRotO(), vehicle.getGunYRot())
         transformT.rotate(
            Axis.YP
               .rotationDegrees(
                  Mth.wrapDegrees(
                     (if (hullParented) stationYaw else stationYaw - Mth.rotLerp(partialTicks, vehicle.getTurretYRotO(), vehicle.getTurretYRot()))
                        + vehicle.getPassengerWeaponStationBaseYawDegrees()
                  )
               ) as Quaternionfc
         )
         return transformT
      }
   }

   public fun getPassengerWeaponStationBarrelTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transformG: Matrix4d = this.getGunTransform(vehicle, partialTicks)
      val transform: Matrix4d = Matrix4d()
      val pos: Vec3 = vehicle.getPassengerWeaponStationBarrelPosition()
      val worldPosition: Vector4d = transformPosition(transform, pos.x, pos.y, pos.z)
      transformG.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformG.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, vehicle.getGunXRotO(), vehicle.getGunXRot())) as Quaternionfc)
      return transformG
   }

   public fun getPassengerWeaponStationVector(vehicle: VehicleEntity, partialTicks: Float): Vec3 {
      val transform: Matrix4d = this.getPassengerWeaponStationBarrelTransform(vehicle, partialTicks)
      val rootPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }
}
