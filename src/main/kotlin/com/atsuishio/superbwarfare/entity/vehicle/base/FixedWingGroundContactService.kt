package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Body
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import net.minecraft.core.RegistryAccess
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

internal class FixedWingGroundContactService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   private final val probe: FixedWingWorldContactProbe
   private final val gearProbe: FixedWingGearSupportProbe
   private final var lastContactTick: Int
   private final var previousGearMinimum: Double
   private final var previousPosition: Vec3?
   private final var previousPoseTick: Int
   private final var gear: List<OBB>
   private final var rotationLift: Double
   private final var supportedMovement: Vec3?
   private final var initialSupportFloor: Double?
   private final var requestedMovement: Vec3
   private final var nativeCeilingCollision: Boolean
   private final var previousBodies: List<Body>?
   private final var initialSupportBodies: List<Body>?

   init {
      this.vehicle = vehicle
      this.probe = FixedWingWorldContactProbe(this.vehicle)
      this.gearProbe = FixedWingGearSupportProbe(this.vehicle)
      this.lastContactTick = Integer.MIN_VALUE
      this.previousGearMinimum = java.lang.Double.NaN
      this.previousPoseTick = Integer.MIN_VALUE
      this.gear = CollectionsKt.emptyList()
      this.requestedMovement = Vec3.ZERO
   }

   public fun beginMove(requested: Vec3) {
      this.supportedMovement = null
      this.initialSupportFloor = null
      this.initialSupportBodies = null
      this.requestedMovement = requested
      this.nativeCeilingCollision = false
      this.rotationLift = 0.0
      this.vehicle.updateOBB()
      var minimum: java.lang.Iterable = this.vehicle.getObb()
      var rotationDrop: java.util.Collection = ArrayList()

      for (Object element$iv$iv : minimum) {
         if ((`item$iv$iv` as OBBInfo).getLandingGear()) {
            rotationDrop.add(`item$iv$iv`)
         }
      }

      minimum = rotationDrop as java.util.List
      rotationDrop = ArrayList(CollectionsKt.collectionSizeOrDefault(rotationDrop as java.util.List, 10))

      for (Object item$iv$iv : minimum) {
         val var10000: OBB = (var25 as OBBInfo).getOBB()
         val var10001: Vec3 = Vec3.ZERO
         rotationDrop.add(var10000.move(var10001))
      }

      this.gear = rotationDrop as MutableList<OBB>
      val var29: java.lang.Double = this.gearMinimum(this.gear)
      if (var29 == null) {
         this.gear = CollectionsKt.emptyList()
      } else {
         val var15: Double = var29
         val var31: Boolean = this.previousPoseTick == this.vehicle.tickCount - 1
            && this.previousPosition != null
            && this.previousPosition.distanceToSqr(this.vehicle.position()) < 1.0E-10
         if (this.vehicle.onGround()) {
            run label74@{
               if (var31) {
                  val var22: Double = this.previousGearMinimum
                  if (!java.lang.Double.isInfinite(this.previousGearMinimum) && !java.lang.Double.isNaN(var22)) {
                     var32 = this.previousGearMinimum - var15
                     return@label74
                  }
               }

               var32 = 0.0
            }

            this.rotationLift = RangesKt.coerceIn(var32 + 0.00501, 0.0, 0.5)
            if (var31) {
               val var23: Double = this.previousGearMinimum
               if (!java.lang.Double.isInfinite(this.previousGearMinimum)
                  && !java.lang.Double.isNaN(var23)
                  && this.previousBodies != null
                  && this.previousBodies.size() == this.vehicle.getObb().size()) {
                  this.initialSupportFloor = this.previousGearMinimum
                  this.initialSupportBodies = this.previousBodies
               }
            }
         }
      }
   }

   private fun gearMinimum(boxes: List<OBB>): Double? {
      var var2: java.lang.Double
      try {
         val var3: java.util.Iterator = boxes.iterator()
         val var10000: java.lang.Double
         if (!var3.hasNext()) {
            var10000 = null
         } else {
            var var6: Double = FixedWingContactSweep.Body(var3.next() as OBB).getBounds().minY

            while (var3.hasNext()) {
               var6 = Math.min(var6, FixedWingContactSweep.Body(var3.next() as OBB).getBounds().minY)
            }

            var10000 = var6
         }

         var2 = var10000
      } catch (var12: IllegalArgumentException) {
         var2 = null
      }

      return var2
   }

   public fun constrainMovement(nativeResolved: Vec3, collide: (Vec3) -> Vec3): Vec3 {
      this.nativeCeilingCollision = this.requestedMovement.y > 0.0 && nativeResolved.y < this.requestedMovement.y - 1.0E-7
      if (!this.vehicle.isWreck()
         && (!this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() <= 0.15F)
         && !(Math.abs(this.vehicle.getRoll()) > 10.0F)) {
         val result: Float = this.vehicle.getXRot()
         if (-20.0F <= result && result <= 10.0F) {
            if (nativeResolved.y > this.rotationLift + 1.0E-6) {
               return nativeResolved
            }

            val var14: FixedWingGearSupportProbe.Result = this.gearProbe.sample(this.gear, nativeResolved, this.rotationLift)
            if (!var14.getComplete() && this.vehicle.tickCount % 20 == 0) {
               val var10000: Level = this.vehicle.level()
               if (EliteDiagnostics.isEnabled(var10000)) {
                  EliteDiagnostics.record(
                     this.vehicle, "fixed_wing_contact", "SUPPORT_QUERY_UNKNOWN", "query_cells", var14.getCells(), "gear_boxes", this.gear.size()
                  )
               }
            }

            val var19: java.lang.Double = var14.getHeight()
            if (var19 == null) {
               return nativeResolved
            }

            var clearance: FixedWingWorldContactProbe.Result
            run label127@{
               val candidate: Vec3 = Vec3(nativeResolved.x, Math.max(nativeResolved.y, var19), nativeResolved.z)
               if (candidate.y > 1.0E-7 && candidate.y > nativeResolved.y + 1.0E-7) {
                  val admitted: Vec3 = Vec3(0.0, candidate.y, 0.0)
                  val var20: FixedWingWorldContactProbe = this.probe
                  val var10002: Vec3 = Vec3.ZERO
                  clearance = FixedWingWorldContactProbe.sample$default(var20, admitted, var10002, null, null, null, 28, null)
                  if (!clearance.getComplete()) {
                     return@label127
                  }

                  run label93@{
                     val var21: FixedWingContactSweep.Contact = clearance.getContact()
                     if (var21 != null) {
                        val var22: Vec3 = var21.getNormal()
                        if (var22 != null) {
                           var23 = var22.dot(admitted) < -1.0E-8
                           return@label93
                        }
                     }

                     var23 = false
                  }

                  if (var23) {
                     return@label127
                  }
               }

               val var16: Vec3 = if (candidate.y > nativeResolved.y + 1.0E-7) collide.invoke(candidate) as Vec3 else nativeResolved
               if (var16.distanceToSqr(candidate) > 1.0E-12) {
                  return nativeResolved
               }

               this.supportedMovement = var16
               if (this.rotationLift > 1.0E-5 && this.vehicle.tickCount % 20 == 0) {
                  val var24: Level = this.vehicle.level()
                  if (EliteDiagnostics.isEnabled(var24)) {
                     EliteDiagnostics.record(
                        this.vehicle,
                        "fixed_wing_contact",
                        "WHEEL_SUPPORT",
                        "query_cells",
                        var14.getCells(),
                        "query_complete",
                        var14.getComplete(),
                        "rotation_allowance",
                        this.rotationLift,
                        "requested_y",
                        nativeResolved.y,
                        "admitted_y",
                        var16.y
                     )
                  }
               }

               return var16
            }

            if (!clearance.getComplete() && this.vehicle.tickCount % 20 == 0) {
               val var26: Level = this.vehicle.level()
               if (EliteDiagnostics.isEnabled(var26)) {
                  EliteDiagnostics.record(this.vehicle, "fixed_wing_contact", "SUPPORT_PATH_UNKNOWN", "query_cells", clearance.getCells())
               }
            }

            return nativeResolved
         }
      }

      return nativeResolved
   }

   public fun recentContact(): Boolean {
      return this.lastContactTick != Integer.MIN_VALUE && this.vehicle.tickCount >= this.lastContactTick && this.vehicle.tickCount - this.lastContactTick <= 1
   }

   public fun afterMove(requested: Vec3, incomingVelocity: Vec3, previousPosition: Vec3) {
      if (!this.vehicle.level().isClientSide && !this.vehicle.isWreck() && this.vehicle.isFixedWingFlightVehicle()) {
         val resolved: Vec3 = this.vehicle.position().subtract(previousPosition)
         var var10000: Boolean = this.supportedMovement != null && this.supportedMovement.distanceToSqr(resolved) < 1.0E-10
         if (var10000) {
            val var79: VehicleEntity = this.vehicle
            var79.setOnGroundForCollision$superbwarfare(true, resolved)
            this.vehicle.verticalCollisionBelow = true
            this.vehicle.setDeltaMovement(this.vehicle.getDeltaMovement().x, 0.0, this.vehicle.getDeltaMovement().z)
            this.lastContactTick = this.vehicle.tickCount
         }

         this.vehicle.updateOBB()
         var clippedY: java.lang.Iterable = this.vehicle.getObb()
         var var47: java.util.Collection = ArrayList()

         for (Object element$iv$iv : clippedY) {
            if ((bodyOverlap as OBBInfo).getLandingGear()) {
               var47.add(bodyOverlap)
            }
         }

         clippedY = var47 as java.util.List
         var47 = ArrayList(CollectionsKt.collectionSizeOrDefault(var47 as java.util.List, 10))

         for (Object item$iv$iv : clippedY) {
            var47.add((var58 as OBBInfo).getOBB())
         }

         val var10001: java.lang.Double = this.gearMinimum(var47 as MutableList<OBB>)
         this.previousGearMinimum = var10001 ?: java.lang.Double.NaN
         val var32: FixedWingGroundContactService = this

         var clippedX: java.util.List
         try {
            val var39: java.lang.Iterable = this.vehicle.getObb()
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var39, 10))

            for (Object item$iv$iv : var39) {
               `destination$iv$ivx`.add(FixedWingContactSweep.Body((var55 as OBBInfo).getOBB()))
            }

            val var91: java.util.List = `destination$iv$ivx` as java.util.List
            var80 = var32
            clippedX = var91
         } catch (var38: IllegalArgumentException) {
            var80 = this
            clippedX = null
         }

         var80.previousBodies = clippedX
         this.previousPosition = this.vehicle.position()
         this.previousPoseTick = this.vehicle.tickCount
         val var40: Boolean = Math.abs(requested.x - resolved.x) > 1.0E-7
         val var43: Boolean = Math.abs(requested.y - resolved.y) > 1.0E-7
         val var45: Boolean = Math.abs(requested.z - resolved.z) > 1.0E-7
         val var46: Double = if (var10000) Math.max(0.0, resolved.y) else 0.0
         val var82: FixedWingWorldContactProbe.Result
         if (!(requested.lengthSqr() > 1.0E-8) && !var10000) {
            var82 = null
         } else {
            val var81: FixedWingWorldContactProbe = this.probe
            val var10002: Vec3 = previousPosition.subtract(this.vehicle.position())
            var82 = FixedWingWorldContactProbe.sample$default(
               var81, resolved, var10002, if (var46 > 0.0) this.initialSupportFloor else null, this.initialSupportBodies, null, 16, null
            )
         }

         val var57: FixedWingContactSweep.Contact = if (var82 != null) var82.getContact() else null
         if (var82 != null && !var82.getComplete() && this.vehicle.tickCount % 20 == 0) {
            val var83: Level = this.vehicle.level()
            if (EliteDiagnostics.isEnabled(var83)) {
               val var84: Entity = this.vehicle
               val var60: Array<Any> = new Object[]{
                  "query_cells", var82.getCells(), "empty_sections", var82.getEmptySections(), "boxes", this.vehicle.getObb().size(), "gear_boxes", null
               }
               val var65: java.lang.Iterable = this.vehicle.getObb()
               if (var65 is java.util.Collection && (var65 as java.util.Collection).isEmpty()) {
                  var10000 = 0
               } else {
                  val clippedNormalSquared: Int = 0

                  for (Object element$iv : var65) {
                     if ((authoredNormal as OBBInfo).getLandingGear()) {
                        if (++clippedNormalSquared < 0) {
                           CollectionsKt.throwCountOverflow()
                        }
                     }
                  }

                  var10000 = clippedNormalSquared
               }

               var60[7] = var10000
               EliteDiagnostics.record(var84, "fixed_wing_contact", "QUERY_UNKNOWN", var60)
            }
         }

         val var61: Boolean = var82 != null && var82.getBodyOverlap()
         if (var40 || var43 || var45 || var57 != null || var61) {
            this.lastContactTick = this.vehicle.tickCount
            val var66: Double = incomingVelocity.lengthSqr() * 400.0
            val var69: Double = (
                  (if (var40) incomingVelocity.x * incomingVelocity.x else 0.0)
                     + (if (!var43 || var10000 && !(incomingVelocity.y < 0.0) && !this.nativeCeilingCollision) 0.0 else incomingVelocity.y * incomingVelocity.y)
                     + (if (var45) incomingVelocity.z * incomingVelocity.z else 0.0)
               )
               * 400.0
            val var70: Double = if (var57 != null) Math.max(0.0, -incomingVelocity.dot(var57.getNormal())) * 20.0 else 0.0
            val var71: Double = RangesKt.coerceAtMost(Math.max(var69, var70 * var70), var66)
            if (!java.lang.Double.isInfinite(var66) && !java.lang.Double.isNaN(var66) && !java.lang.Double.isInfinite(var71) && !java.lang.Double.isNaN(var71)) {
               run label269@{
                  if ((!this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() <= 0.15F) && Math.abs(this.vehicle.getRoll()) <= 10.0F) {
                     val var72: Float = this.vehicle.getXRot()
                     if (-20.0F <= var72 && var72 <= 10.0F) {
                        var87 = true
                        return@label269
                     }
                  }

                  var87 = false
               }

               val safeGear: Boolean = !this.nativeCeilingCollision
                  && var87
                  && !var61
                  && (var57 == null || var82.getLandingGear() && var57.getNormal().y >= 0.7)
                  && (!var40 && !var45 && (var10000 || var43 && requested.y < 0.0) || var57 != null && var82.getLandingGear() && var57.getNormal().y >= 0.7)
               val damage: FixedWingImpactModel.Damage = FixedWingImpactModel.evaluate$default(
                  FixedWingImpactModel.INSTANCE, var71, var66, safeGear, false, 8, null
               )
               if (!(damage.getHealthFraction() <= 0.0) && (damage.getDestructive() || this.vehicle.getCollisionCoolDown() <= 0)) {
                  val var88: RegistryAccess = this.vehicle.level().registryAccess()
                  val var92: Entity = this.vehicle
                  var var93: Entity = this.vehicle.getLastDriver()
                  if (var93 == null) {
                     var93 = this.vehicle
                  }

                  val result: ResolvedVehicleDamageResult = this.vehicle
                     .applyResolvedDamage(
                        ResolvedVehicleDamageRequest(
                           ModDamageTypes.causeVehicleStrikeDamage(var88, var92, var93),
                           (float)(this.vehicle.getMaxHealth().toDouble() * damage.getHealthFraction()),
                           ResolvedVehicleModulePolicy.SKIP_NATIVE,
                           null,
                           false,
                           damage.getDestructive(),
                           24,
                           null
                        )
                     )
                  if (result.getAccepted()) {
                     this.vehicle.setCollisionCoolDown(4)
                     this.vehicle
                        .level()
                        .playSound(null, this.vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.vehicle.getSoundSource(), 1.0F, 1.0F)
                  }

                  val var89: Level = this.vehicle.level()
                  if (EliteDiagnostics.isEnabled(var89)) {
                     EliteDiagnostics.record(
                        this.vehicle,
                        "fixed_wing_contact",
                        "IMPACT",
                        "normal_speed_squared_mps",
                        var71,
                        "total_speed_squared_mps",
                        var66,
                        "safe_gear",
                        safeGear,
                        "destructive",
                        damage.getDestructive(),
                        "authored_contact",
                        var57 != null,
                        "body_overlap",
                        var61,
                        "wheel_support",
                        java.lang.Boolean.valueOf((boolean)var10000),
                        "rotation_lift",
                        var46,
                        "query_complete",
                        if (var82 != null) var82.getComplete() else null,
                        "query_cells",
                        if (var82 != null) var82.getCells() else null,
                        "empty_sections",
                        if (var82 != null) var82.getEmptySections() else null,
                        "accepted",
                        result.getAccepted(),
                        "damage",
                        result.getAppliedDamage()
                     )
                  }
               }
            }
         }
      }
   }
}
