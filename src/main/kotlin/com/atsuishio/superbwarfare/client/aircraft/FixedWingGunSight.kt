package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.NoSuchElementException
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector3d

@OnlyIn(Dist.CLIENT)
public object FixedWingGunSight {
   public const val DEFAULT_RANGE: Double = 600.0
   public const val MAX_RANGE: Double = 1000.0
   private final var vehicleId: Int = -1
   private final var level: Any?
   private final var point: Vec3?
   private final var frameNanos: Long

   public fun aimPoint(vehicle: VehicleEntity, player: Player, partialTick: Float, camera: Vec3, forward: Vec3): com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight.Sight {
      val direction: Vec3 = forward.normalize()
      val range: Double = this.sightRange$superbwarfare(vehicle, player, camera, direction)
      val var11: FixedWingGunSight = this

      var it: FixedWingGunSight
      try {
         it = var11
         val var14: NominalShotSnapshot = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, player as Entity, partialTick)
            .getSnapshot()
         it = (FixedWingGunSight)Result.constructor-impl(
            if (var14 != null) VehicleRangeBallistics.INSTANCE.atRangePlane(var14, camera, direction, range) else null
         )
      } catch (var17: java.lang.Throwable) {
         it = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var17))
      }

      val world: Vec3 = (if (Result.isFailure-impl(it)) null else it) as Vec3
      var var25: Vec3
      if (world != null) {
         run label69@{
            var var21: Double = world.x
            if (!java.lang.Double.isInfinite(world.x) && !java.lang.Double.isNaN(var21)) {
               var21 = world.y
               if (!java.lang.Double.isInfinite(world.y) && !java.lang.Double.isNaN(var21)) {
                  var21 = world.z
                  if (!java.lang.Double.isInfinite(world.z) && !java.lang.Double.isNaN(var21)) {
                     var24 = true
                     return@label69
                  }
               }
            }

            var24 = false
         }

         var25 = if (var24) world else null
      } else {
         var25 = null
      }

      var25 = var25
      if (var25 == null) {
         var25 = camera.add(direction.scale(range))
      }

      vehicleId = vehicle.getId()
      level = vehicle.level()
      point = var25
      frameNanos = System.nanoTime()
      return FixedWingGunSight.Sight(var25, range, var25 != null)
   }

   public fun pilotBallisticSight(vehicle: VehicleEntity, player: Player, partialTick: Float, referenceOrigin: Vec3, bodyForward: Vec3): com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight.Sight {
      val fallbackDirection: Vec3 = bodyForward.normalize()
      val range: FixedWingGunSight = this

      var it: FixedWingGunSight
      try {
         it = range
         it = (FixedWingGunSight)Result.constructor-impl(
            VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, player as Entity, partialTick).getSnapshot()
         )
      } catch (var19: java.lang.Throwable) {
         it = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var19))
      }

      var snapshot: NominalShotSnapshot
      var var39: Vec3
      run label154@{
         val traceDirection: NominalShotSnapshot = (if (Result.isFailure-impl(it)) null else it) as NominalShotSnapshot
         snapshot = if (traceDirection != null) INSTANCE.centerSymmetricWingPod(vehicle, partialTick, traceDirection) else null
         if (snapshot != null) {
            val var21: VehicleMuzzleFrame = snapshot.getMuzzle()
            if (var21 != null) {
               it = var21.getDirection()
               if (it != null) {
                  run label144@{
                     var var15: Double = it.x
                     if (!java.lang.Double.isInfinite(it.x) && !java.lang.Double.isNaN(var15)) {
                        var15 = it.y
                        if (!java.lang.Double.isInfinite(it.y) && !java.lang.Double.isNaN(var15)) {
                           var15 = it.z
                           if (!java.lang.Double.isInfinite(it.z) && !java.lang.Double.isNaN(var15) && it.lengthSqr() > 1.0E-12) {
                              var38 = true
                              return@label144
                           }
                        }
                     }

                     var38 = false
                  }

                  val var26: Vec3 = if (var38) it else null
                  if ((if (var38) it else null) != null) {
                     val world: Vec3 = var26.normalize()
                     if (world != null) {
                        var39 = world
                        return@label154
                     }
                  }
               }
            }
         }

         var39 = fallbackDirection
      }

      val var20: Vec3 = var39
      val var22: Double = this.sightRange$superbwarfare(vehicle, player, referenceOrigin, var39)
      val itx: FixedWingGunSight = this

      var var30: FixedWingGunSight
      try {
         var30 = itx
         var30 = (FixedWingGunSight)Result.constructor-impl(
            if (snapshot != null) VehicleRangeBallistics.INSTANCE.atRangePlane(snapshot, referenceOrigin, var20, var22) else null
         )
      } catch (var18: java.lang.Throwable) {
         var30 = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var18))
      }

      val var28: Vec3 = (if (Result.isFailure-impl(var30)) null else var30) as Vec3
      if (var28 != null) {
         run label115@{
            var itxx: Double = var28.x
            if (!java.lang.Double.isInfinite(var28.x) && !java.lang.Double.isNaN(itxx)) {
               itxx = var28.y
               if (!java.lang.Double.isInfinite(var28.y) && !java.lang.Double.isNaN(itxx)) {
                  itxx = var28.z
                  if (!java.lang.Double.isInfinite(var28.z) && !java.lang.Double.isNaN(itxx)) {
                     var41 = true
                     return@label115
                  }
               }
            }

            var41 = false
         }

         var39 = if (var41) var28 else null
      } else {
         var39 = null
      }

      var39 = var39
      if (var39 == null) {
         var39 = referenceOrigin.add(fallbackDirection.scale(var22))
      }

      vehicleId = vehicle.getId()
      level = vehicle.level()
      point = var39
      frameNanos = System.nanoTime()
      return FixedWingGunSight.Sight(var39, var22, var39 != null)
   }

   private fun centerSymmetricWingPod(vehicle: VehicleEntity, partialTick: Float, snapshot: NominalShotSnapshot): NominalShotSnapshot {
      val var10000: GunData = vehicle.getGunData(snapshot.getSeatIndex(), snapshot.getSelectedWeaponIndex())
      if (var10000 == null) {
         return snapshot
      } else {
         val shootPos: ShootPos = var10000.get(GunProp.SHOOT_POS)
         val transformName: java.lang.String = shootPos.getTransform()
         if (!(transformName == "Vehicle") && !(transformName == "Default")) {
            return snapshot
         } else {
            run label130@{
               val positions: ArrayList = shootPos.getPositions()
               if (positions.size() >= 2) {
                  var hull: java.util.Iterator = positions.iterator()
                  if (!hull.hasNext()) {
                     throw NoSuchElementException()
                  }

                  var localDir: Double = (hull.next() as Vec3).x

                  while (hull.hasNext()) {
                     localDir = Math.min(localDir, (hull.next() as Vec3).x)
                  }

                  if (localDir < -0.05) {
                     hull = positions.iterator()
                     if (!hull.hasNext()) {
                        throw NoSuchElementException()
                     }

                     localDir = (hull.next() as Vec3).x

                     while (hull.hasNext()) {
                        localDir = Math.max(localDir, (hull.next() as Vec3).x)
                     }

                     if (localDir > 0.05) {
                        var43 = true
                        return@label130
                     }
                  }
               }

               var43 = false
            }

            if (!var43 && !this.hasOppositeSideChannel(vehicle, snapshot.getSeatIndex(), snapshot.getWeaponName())) {
               return snapshot
            } else {
               val var24: Matrix4d = vehicle.getVehicleTransform(partialTick)
               val var26: Matrix4d = Matrix4d(var24 as Matrix4dc).invert()
               val var28: Vector3d = var26.transformPosition(
                  Vector3d(snapshot.getMuzzle().getPosition().x, snapshot.getMuzzle().getPosition().y, snapshot.getMuzzle().getPosition().z)
               )
               val var30: Vector3d = var26.transformDirection(
                  Vector3d(snapshot.getMuzzle().getDirection().x, snapshot.getMuzzle().getDirection().y, snapshot.getMuzzle().getDirection().z)
               )
               var28.x = 0.0
               var30.x = 0.0
               if (var30.lengthSquared() <= 1.0E-12) {
                  return snapshot
               } else {
                  var30.normalize()
                  val worldPos4: Vector3d = var24.transformPosition(var28)
                  val var32: Vector3d = var24.transformDirection(var30).normalize()
                  val var34: Vec3 = Vec3(worldPos4.x, worldPos4.y, worldPos4.z)
                  val var36: Vec3 = Vec3(var32.x, var32.y, var32.z)
                  var centeredMuzzle: Double = var34.x
                  if (!java.lang.Double.isInfinite(var34.x) && !java.lang.Double.isNaN(centeredMuzzle)) {
                     centeredMuzzle = var34.y
                     if (!java.lang.Double.isInfinite(var34.y) && !java.lang.Double.isNaN(centeredMuzzle)) {
                        centeredMuzzle = var34.z
                        if (!java.lang.Double.isInfinite(var34.z) && !java.lang.Double.isNaN(centeredMuzzle)) {
                           centeredMuzzle = var36.x
                           if (!java.lang.Double.isInfinite(var36.x) && !java.lang.Double.isNaN(centeredMuzzle)) {
                              centeredMuzzle = var36.y
                              if (!java.lang.Double.isInfinite(var36.y) && !java.lang.Double.isNaN(centeredMuzzle)) {
                                 centeredMuzzle = var36.z
                                 if (!java.lang.Double.isInfinite(var36.z) && !java.lang.Double.isNaN(centeredMuzzle)) {
                                    val var42: VehicleMuzzleFrame = VehicleMuzzleFrame.copy$default(
                                       snapshot.getMuzzle(), null, var34, var36, var34, var36, null, 33, null
                                    )
                                    val centeredMotion: Vec3 = NominalProjectileMotion.initialMotion(
                                       var36, snapshot.getLaunchSpeedBlocksPerTick(), snapshot.getInheritedPlatformMotion()
                                    )
                                    val var44: RocketMotorFlight = snapshot.getRocketFlight()
                                    return NominalShotSnapshot.copy$default(
                                       snapshot,
                                       null,
                                       0,
                                       0,
                                       null,
                                       null,
                                       null,
                                       var42,
                                       0.0,
                                       null,
                                       centeredMotion,
                                       0.0,
                                       0,
                                       0,
                                       0.0,
                                       null,
                                       null,
                                       null,
                                       if (var44 != null) RocketMotorFlight(var44.getMotor(), 0.0, 0.0, var36) else null,
                                       130495,
                                       null
                                    )
                                 }
                              }
                           }
                        }
                     }
                  }

                  return snapshot
               }
            }
         }
      }
   }

   private fun hasOppositeSideChannel(vehicle: VehicleEntity, seatIndex: Int, weaponName: String): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(vehicle.computed().seats(), seatIndex) as SeatInfo
      if (var10000 != null) {
         val var6: java.util.List = var10000.weapons()
         if (var6 != null) {
            val var7: java.lang.String
            if (StringsKt.contains$default(weaponName, "_left", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "_left", "_right", false, 4, null)
            } else if (StringsKt.contains$default(weaponName, "_right", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "_right", "_left", false, 4, null)
            } else if (StringsKt.contains$default(weaponName, "Left", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "Left", "Right", false, 4, null)
            } else {
               if (!StringsKt.contains$default(weaponName, "Right", false, 2, null)) {
                  return false
               }

               var7 = StringsKt.replaceFirst$default(weaponName, "Right", "Left", false, 4, null)
            }

            return !(var7 == weaponName) && var6.contains(var7)
         }
      }

      return false
   }

   internal fun sightRange(vehicle: VehicleEntity, player: Player, camera: Vec3, direction: Vec3): Double {
      val level: Level = vehicle.level()
      val block: BlockHitResult = level.clip(ClipContext(camera, camera.add(direction.scale(1000.0)), Block.COLLIDER, Fluid.NONE, player as Entity))
      var range: Double = if (block.getType() === Type.MISS) java.lang.Double.POSITIVE_INFINITY else block.getLocation().subtract(camera).dot(direction)
      val reach: Vec3 = camera.add(direction.scale(if (!java.lang.Double.isInfinite(range) && !java.lang.Double.isNaN(range)) range else 1000.0))
      val world: ClientLevel = Minecraft.getInstance().level
      if (world === level) {
         for (Entity entity : world.entitiesForRendering()) {
            if (this.targetable(entity, vehicle, player)) {
               val var10000: Vec3 = entity.getBoundingBox().inflate(entity.getPickRadius().toDouble() + 0.3).clip(camera, reach).orElse(null) as Vec3
               if (var10000 != null) {
                  val depth: Double = var10000.subtract(camera).dot(direction)
                  if (1.0 <= depth && depth <= range) {
                     range = depth
                  }
               }
            }
         }
      }

      return if (!java.lang.Double.isInfinite(range) && !java.lang.Double.isNaN(range) && range >= 1.0) range else 600.0
   }

   private fun targetable(entity: Entity, vehicle: VehicleEntity, player: Player): Boolean {
      if (entity != vehicle
         && entity != player
         && !entity.isRemoved()
         && !entity.isSpectator()
         && entity.getRootVehicle() != vehicle
         && (entity is VehicleEntity || entity.isPickable())) {
         val var4: Double = entity.getBoundingBox().getSize()
         if (0.2 <= var4 && var4 <= 64.0) {
            return true
         }
      }

      return false
   }

   public fun laserRay(vehicle: VehicleEntity, origin: Vec3): Vec3? {
      if (point == null) {
         return null
      } else {
         val target: Vec3 = point
         if (vehicleId == vehicle.getId() && level === vehicle.level() && System.nanoTime() - frameNanos <= 500000000L) {
            val ray: Vec3 = target.subtract(origin)
            val length: Double = ray.length()
            return if (length > 0.001 && !java.lang.Double.isInfinite(length) && !java.lang.Double.isNaN(length)) ray.scale(1.0 / length) else null
         } else {
            return null
         }
      }
   }

   public fun reset() {
      vehicleId = -1
      level = null
      point = null
      frameNanos = 0L
   }

   public data class Sight(point: Vec3, range: Double, gunSolved: Boolean) {
      public final val point: Vec3
      public final val range: Double
      public final val gunSolved: Boolean

      init {
         this.point = point
         this.range = range
         this.gunSolved = gunSolved
      }

      public operator fun component1(): Vec3 {
         return this.point
      }

      public operator fun component2(): Double {
         return this.range
      }

      public operator fun component3(): Boolean {
         return this.gunSolved
      }

      public fun copy(point: Vec3 = this.point, range: Double = this.range, gunSolved: Boolean = this.gunSolved): com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight.Sight {
         return FixedWingGunSight.Sight(point, range, gunSolved)
      }

      public override fun toString(): String {
         return "Sight(point=${this.point}, range=${this.range}, gunSolved=${this.gunSolved})"
      }

      public override fun hashCode(): Int {
         return (this.point.hashCode() * 31 + java.lang.Double.hashCode(this.range)) * 31 + java.lang.Boolean.hashCode(this.gunSolved)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingGunSight.Sight) {
            return false
         } else {
            val var2: FixedWingGunSight.Sight = other as FixedWingGunSight.Sight
            if (!(this.point == (other as FixedWingGunSight.Sight).point)) {
               return false
            } else if (java.lang.Double.compare(this.range, var2.range) != 0) {
               return false
            } else {
               return this.gunSolved == var2.gunSolved
            }
         }
      }
   }
}
