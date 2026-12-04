package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleLandingImpactPresentation
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Map.Entry
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d

internal class AircraftWheelSupportService(vehicle: VehicleEntity, probe: FixedWingWorldContactProbe) {
   private final val vehicle: VehicleEntity
   private final val probe: FixedWingWorldContactProbe
   private final var definition: AircraftTerrainContact?
   private final var wheels: List<Wheel>
   private final var previousPoints: Map<String, Vec3>
   private final var expectedPoints: Map<String, Vec3>
   private final var previousTick: Int?
   private final var mainSupportPitch: Float?
   private final val events: AircraftWheelContactEvents
   private final val kernel: AircraftWheelSupportKernel

   public final val active: Boolean
      public final get() {
         return this.definition != null
      }


   public final var supported: Boolean
      private set

   init {
      this.vehicle = vehicle
      this.probe = probe
      this.wheels = CollectionsKt.emptyList()
      this.previousPoints = MapsKt.emptyMap()
      this.expectedPoints = MapsKt.emptyMap()
      this.events = AircraftWheelContactEvents()
      this.kernel = AircraftWheelSupportKernel(AircraftWheelSupportService::kernel$lambda$0)
   }

   public fun pivotOnMainGear() {
      if (this.mainSupportPitch != null) {
         val pitch: Float = this.mainSupportPitch
         this.mainSupportPitch = null
         var var10000: AircraftTerrainContact = this.vehicle.computed().getAircraftTerrainContact()
         if (var10000 != null) {
            val delta: Int = this.vehicle.tickCount - 1
            if (this.previousTick != null) {
               if (this.previousTick == delta
                  && this.vehicle.getAircraftWreckImpactTime() < 0L
                  && var10000.validWheelContacts()
                  && var10000.gearDeployed(this.vehicle.getSynchedGearRot())) {
                  val var24: Double = Mth.wrapDegrees(this.vehicle.getXRot() - pitch)
                  val roll: Double = this.vehicle.getRoll()
                  if (!(Math.abs(var24) < 1.0E-6) && !(Math.abs(var24) > 10.0) && !(Math.abs(roll) > 15.0)) {
                     val frame: Matrix4d = this.vehicle.getVehicleTransform(1.0F)
                     val pivot: Double = this.vehicle.getRotateOffsetHeight()
                     val before: Matrix4d = AircraftWheelGeometry.INSTANCE.pitchAround(frame, Vec3(0.0, pivot, 0.0), roll, -var24)
                     val correction: java.lang.Iterable = AircraftWheelGeometry.INSTANCE.sample(var10000, frame)
                     val `minElem$iv`: java.util.Collection = ArrayList()

                     for (Object element$iv$iv : correction) {
                        if ((`v$iv` as AircraftWheelGeometry.Wheel).getGroup() === AircraftWheelContactGroup.MAIN) {
                           `minElem$iv`.add(`v$iv`)
                        }
                     }

                     val `iterator$iv`: java.util.Iterator = (`minElem$iv` as java.util.List).iterator()
                     if (!`iterator$iv`.hasNext()) {
                        var10000 = null
                     } else {
                        var var33: Any = `iterator$iv`.next()
                        if (!`iterator$iv`.hasNext()) {
                           var10000 = (AircraftTerrainContact)var33
                        } else {
                           var var35: Double = (var33 as AircraftWheelGeometry.Wheel).getWorld().y

                           do {
                              val var37: Any = `iterator$iv`.next()
                              val var39: Double = (var37 as AircraftWheelGeometry.Wheel).getWorld().y
                              if (java.lang.Double.compare(var35, var39) > 0) {
                                 var33 = var37
                                 var35 = var39
                              }
                           } while (iterator$iv.hasNext())

                           var10000 = (AircraftTerrainContact)var33
                        }
                     }

                     val pivoted: AircraftWheelGeometry.Wheel = var10000 as AircraftWheelGeometry.Wheel
                     if (var10000 as AircraftWheelGeometry.Wheel != null) {
                        val var27: Vec3 = pivoted.getLocalSupport()
                        if (var27 != null) {
                           val var28: Vec3 = AircraftWheelGeometry.INSTANCE
                              .originCorrection(before, AircraftWheelGeometry.INSTANCE.pitchAround(before, var27, roll, var24), pivot, roll, var24)
                           var var30: Double = var28.x
                           if (!java.lang.Double.isInfinite(var28.x) && !java.lang.Double.isNaN(var30)) {
                              var30 = var28.y
                              if (!java.lang.Double.isInfinite(var28.y) && !java.lang.Double.isNaN(var30)) {
                                 var30 = var28.z
                                 if (!java.lang.Double.isInfinite(var28.z) && !java.lang.Double.isNaN(var30)) {
                                    this.vehicle.setPos(this.vehicle.getX() + var28.x, this.vehicle.getY() + var28.y, this.vehicle.getZ() + var28.z)
                                    return
                                 }
                              }
                           }

                           return
                        }
                     }

                     return
                  }

                  return
               }
            }
         }
      }
   }

   public fun prepare(snapshot: AircraftCollisionSnapshot, requested: Vec3): List<OBBInfo> {
      val data: AircraftTerrainContact = this.vehicle.computed().getAircraftTerrainContact()
      var var10000: AircraftWheelSupportService = this
      val var10001: AircraftTerrainContact
      if (data != null) {
         val var17: Boolean = this.vehicle.getAircraftWreckImpactTime() < 0L
            && (this.vehicle.isFixedWingFlightVehicle() || this.vehicle.getVehicleType() === VehicleType.HELICOPTER && data.hasWheelVolumes())
            && data.validWheelContacts()
            && data.gearDeployed(this.vehicle.getSynchedGearRot())
         var10000 = this
         var10001 = if (var17) data else null
      } else {
         var10001 = null
      }

      var10000.definition = var10001
      if (this.definition == null) {
         val var24: AircraftWheelSupportService = this
         this.events.sample(this.vehicle.level().getGameTime(), false, MapsKt.emptyMap(), MapsKt.emptyMap())
         var24.previousPoints = MapsKt.emptyMap()
         var24.wheels = CollectionsKt.emptyList()
         var24.previousTick = null
         var24.supported = false
         var24.mainSupportPitch = null
         return snapshot.terrainInfos$superbwarfare()
      } else {
         run label58@{
            this.wheels = AircraftWheelGeometry.INSTANCE.sample(this.definition, this.vehicle.getVehicleTransform(1.0F))
            val `$this$map$iv`: Int = this.vehicle.tickCount - 1
            if (this.previousTick != null) {
               if (this.previousTick == `$this$map$iv`) {
                  return@label58
               }
            }

            this.previousPoints = MapsKt.emptyMap()
         }

         var var18: java.lang.Iterable = this.wheels
         val `$i$f$mapTo`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(this.wheels, 10)), 16)
         )

         for (Object element$iv$iv : $this$filterNot$iv) {
            val var36: Pair = TuplesKt.to((it as AircraftWheelGeometry.Wheel).getId(), (it as AircraftWheelGeometry.Wheel).getWorld().add(requested))
            `$i$f$mapTo`.put(var36.getFirst(), var36.getSecond())
         }

         this.expectedPoints = `$i$f$mapTo`
         var18 = snapshot.terrainInfos$superbwarfare()
         var `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filterNot$iv) {
            if (!(var31 as OBBInfo).getLandingGear()) {
               `destination$iv$ivx`.add(var31)
            }
         }

         val var37: java.util.Collection = `destination$iv$ivx` as java.util.List
         var18 = this.wheels
         `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(this.wheels, 10))

         for (Object item$iv$iv : $this$filterNot$iv) {
            `destination$iv$ivx`.add((var32 as AircraftWheelGeometry.Wheel).terrainInfo())
         }

         return CollectionsKt.plus(var37, `destination$iv$ivx` as java.util.List)
      }
   }

   public fun gearEnvelope(): OBB {
      return AircraftWheelGeometry.INSTANCE.envelope(this.wheels)
   }

   public fun afterMove(motion: Result) {
      if (this.definition != null) {
         val data: AircraftTerrainContact = this.definition
         val frame: Matrix4d = this.vehicle.getVehicleTransform(1.0F)
         var samples: java.util.List = AircraftWheelGeometry.INSTANCE.sample(data, frame)
         val weight: VehicleFlightStrategy = this.vehicle.resolveVehicleFlightStrategy()
         val var48: Double = if (!motion.getComplete() || motion.getBodyContact() || this.vehicle.isWreck() || AircraftWreckBreakup.mask(this.vehicle) != 0)
            0.0
            else
            (
               if ((weight as? FixedWingFlightStrategy) != null)
                  (weight as? FixedWingFlightStrategy).groundGearSettleWeight$superbwarfare(this.vehicle.getDeltaMovement().length() * 20.0)
                  else
                  (
                     if (motion.getGearGroundContact()
                           && this.vehicle.getDeltaMovement().y <= 0.001
                           && this.vehicle.getDeltaMovement().horizontalDistanceSqr() < 0.0625)
                        1.0
                        else
                        0.0
                  )
            )
         val capture: Double = if ((weight as? FixedWingFlightStrategy) != null && var48 > 0.5 && Math.abs(this.vehicle.getDeltaMovement().y) <= 0.03)
            0.12
            else
            0.0
         val plan: java.lang.Iterable = data.bodyVolumes()
         var var10000: Boolean
         if (plan is java.util.Collection && (plan as java.util.Collection).isEmpty()) {
            var10000 = false
         } else {
            run label294@{
               for (Object element$iv : $this$any$iv) {
                  if (!((speeds as AircraftTerrainBox).getBone() == "hull")) {
                     var10000 = true
                     return@label294
                  }
               }

               var10000 = false
            }
         }

         val var49: AircraftWheelSupportKernel.Plan = this.kernel
            .plan(
               data,
               frame,
               this.vehicle.getRoll().toDouble(),
               var48,
               capture,
               if (var10000) AircraftSurfaceModules.INSTANCE.boneMatrices$superbwarfare(this.vehicle, 1.0F) else null
            )
         var var50: AircraftWheelSupportKernel.Contacts = var49.getContacts()
         if (var49.getDeltaPitch() != 0.0 || !(var49.getFrame() == frame)) {
            val var51: Vec3 = AircraftWheelGeometry.INSTANCE
               .originCorrection(frame, var49.getFrame(), this.vehicle.getRotateOffsetHeight(), this.vehicle.getRoll().toDouble(), var49.getDeltaPitch())
            this.vehicle.setPos(this.vehicle.getX() + var51.x, this.vehicle.getY() + var51.y, this.vehicle.getZ() + var51.z)
            this.vehicle.acceptWheelSupportPitch$superbwarfare((float)(this.vehicle.getXRot().toDouble() + var49.getDeltaPitch()))
            val var53: java.util.List = AircraftWheelGeometry.INSTANCE.sample(data, this.vehicle.getVehicleTransform(1.0F))
            this.expectedPoints = AircraftWheelGeometry.INSTANCE.addRotation(this.expectedPoints, samples, var53)
            samples = var53
            var50 = this.kernel.contacts(var53)
         }

         if (motion.getComplete() && var50.getComplete() && !var50.getRows().isEmpty() && !motion.getBodyContact() && this.vehicle.getDeltaMovement().y <= 0.0) {
            this.vehicle.setOnGroundForCollision$superbwarfare(true, motion.getMovement())
            this.vehicle.verticalCollisionBelow = true
            this.vehicle.setDeltaMovement(this.vehicle.getDeltaMovement().x, 0.0, this.vehicle.getDeltaMovement().z)
         }

         val var54: java.lang.Iterable = var50.getRows()
         val `$i$f$any`: java.util.Map = LinkedHashMap()

         for (Object element$iv$iv : $this$groupBy$iv) {
            val `element$iv$ivx`: Any = (it as AircraftWheelSupportKernel.Contact).getWheel().getGroup()
            val var26: Any = `$i$f$any`.get(`element$iv$ivx`)
            val var104: Any
            if (var26 == null) {
               val var99: Any = ArrayList()
               `$i$f$any`.put(`element$iv$ivx`, var99)
               var104 = var99
            } else {
               var104 = var26
            }

            (var104 as java.util.List).add(it)
         }

         val var105: AircraftWheelGeometry = AircraftWheelGeometry.INSTANCE
         var var10001: java.util.List = var50.getRows()
         val var57: java.lang.Iterable = this.wheels
         val var43: java.util.Map = this.previousPoints
         var `destination$iv$ivx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var57, 10)), 16)
         )

         for (Object element$iv$iv : var57) {
            val var92: Pair = TuplesKt.to((var87 as AircraftWheelGeometry.Wheel).getId(), (var87 as AircraftWheelGeometry.Wheel).getWorld())
            `destination$iv$ivx`.put(var92.getFirst(), var92.getSecond())
         }

         val var55: java.util.Map = var105.closingSpeeds(var10001, var43, `destination$iv$ivx`, this.expectedPoints)
         val var106: AircraftWheelContactEvents = this.events
         val var111: Long = this.vehicle.level().getGameTime()
         val var44: Boolean = motion.getComplete() && var50.getComplete()
         `destination$iv$ivx` = LinkedHashMap(MapsKt.mapCapacity(`$i$f$any`.size()))

         val var83: java.lang.Iterable
         for (Object element$iv$iv$iv : var83) {
            var10001 = (java.util.List)(var93 as Entry).getKey()
            val `$this$map$iv`: java.lang.Iterable = (var93 as Entry).getValue() as java.util.List
            val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

            for (Object item$iv$iv : $this$map$iv) {
               `destination$iv$ivxx`.add((`item$iv$iv` as AircraftWheelSupportKernel.Contact).getPoint())
            }

            `destination$iv$ivx`.put(var10001, `destination$iv$ivxx` as java.util.List)
         }

         val var58: java.util.List = var106.sample(var111, var44, `destination$iv$ivx`, var55)
         if (!this.vehicle.isWreck() && !motion.getBodyContact()) {
            val var60: java.lang.Iterable
            for (Object element$ivx : var60) {
               VehicleLandingImpactPresentation.onWheelTouchdown(this.vehicle, `element$ivx` as AircraftWheelTouchdown)
            }
         }

         var var61: java.lang.Iterable = samples
         val `destination$iv$ivxx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(samples, 10)), 16)
         )

         for (Object element$iv$iv : var61) {
            val var97: Pair = TuplesKt.to((var91 as AircraftWheelGeometry.Wheel).getId(), (var91 as AircraftWheelGeometry.Wheel).getWorld())
            `destination$iv$ivxx`.put(var97.getFirst(), var97.getSecond())
         }

         run label179@{
            this.previousPoints = `destination$iv$ivxx`
            this.previousTick = this.vehicle.tickCount
            this.supported = motion.getComplete() && var50.getComplete() && !var50.getRows().isEmpty()
            var107 = this
            if (this.supported && !motion.getBodyContact()) {
               var61 = var50.getRows()
               if (var61 is java.util.Collection && (var61 as java.util.Collection).isEmpty()) {
                  var10000 = false
               } else {
                  run label298@{
                     for (Object element$ivx : var61) {
                        if ((`element$ivx` as AircraftWheelSupportKernel.Contact).getWheel().getGroup() === AircraftWheelContactGroup.MAIN) {
                           var10000 = true
                           return@label298
                        }
                     }

                     var10000 = false
                  }
               }

               var107 = this
               if (var10000) {
                  var113 = this.vehicle.getXRot()
                  return@label179
               }
            }

            var113 = null
         }

         var107.mainSupportPitch = var113
         val var109: Level = this.vehicle.level()
         if (EliteDiagnostics.isEnabled(var109) && (var49.getDeltaPitch() != 0.0 || !var58.isEmpty() || this.vehicle.tickCount % 20 == 0)) {
            val var110: Entity = this.vehicle
            val var63: Array<Any> = new Object[12]
            var63[0] = "main"
            var var10005: java.util.List = `$i$f$any`.get(AircraftWheelContactGroup.MAIN) as java.util.List
            var63[1] = if (var10005 != null) var10005.size() else 0
            var63[2] = "nose"
            var10005 = `$i$f$any`.get(AircraftWheelContactGroup.NOSE) as java.util.List
            var63[3] = if (var10005 != null) var10005.size() else 0
            var63[4] = "tail"
            var10005 = `$i$f$any`.get(AircraftWheelContactGroup.TAIL) as java.util.List
            var63[5] = if (var10005 != null) var10005.size() else 0
            var63[6] = "pitch_adjustment_degrees"
            var63[7] = var49.getDeltaPitch()
            var63[8] = "query_complete"
            var63[9] = var50.getComplete()
            var63[10] = "touchdown_events"
            var63[11] = var58.size()
            EliteDiagnostics.record(var110, "aircraft_wheel_contact", "SUPPORT", var63)
         }
      }
   }

   @JvmStatic
   fun `kernel$lambda$0`(`this$0`: AircraftWheelSupportService, boxes: java.util.List, movement: Vec3, offset: Vec3): AircraftWheelSupportKernel.Probe {
      val result: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(`this$0`.probe, movement, offset, null, null, boxes, 12, null)
      return AircraftWheelSupportKernel.Probe(result.getContact(), result.getComplete(), result.getBodyOverlap())
   }

   private companion object {
      public const val MAX_PIVOT_DEGREES: Double
   }
}
