package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionRole
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftFuselageWreck
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleLandingImpactPresentation
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import kotlin.jvm.internal.Ref.IntRef
import net.minecraft.core.RegistryAccess
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Quaterniond
import org.joml.Vector3d

internal class AircraftTerrainCollisionService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   private final val probe: FixedWingWorldContactProbe
   private final val gearImpactGate: AircraftGearImpactGate
   private final val wheelSupport: AircraftWheelSupportService
   private final var lastContactTick: Int
   private final var lastBodyContactTick: Int
   private final var lastGearSupportTick: Int?
   private final var gearTravelDirection: Vec3

   init {
      this.vehicle = vehicle
      this.probe = FixedWingWorldContactProbe(this.vehicle)
      this.gearImpactGate = AircraftGearImpactGate(0.0, 1, null)
      this.wheelSupport = AircraftWheelSupportService(this.vehicle, this.probe)
      this.lastContactTick = Integer.MIN_VALUE
      this.lastBodyContactTick = Integer.MIN_VALUE
      this.gearTravelDirection = Vec3.ZERO
   }

   public fun recentContact(): Boolean {
      return this.recent(this.lastBodyContactTick) || this.vehicle.isWreck() && this.recent(this.lastContactTick)
   }

   private fun recent(tick: Int): Boolean {
      return tick != Integer.MIN_VALUE && 0 <= this.vehicle.tickCount - tick && this.vehicle.tickCount - tick < 2
   }

   public fun move(requested: Vec3) {
      this.wheelSupport.pivotOnMainGear()
      val var10000: AircraftCollisionSnapshot = this.vehicle.getAircraftCollisionSnapshot(1.0F)
      if (var10000 != null) {
         val snapshot: AircraftCollisionSnapshot = var10000
         val incoming: Vec3 = this.vehicle.getDeltaMovement()
         var sources: java.lang.Iterable = var10000.getParts()
         var var127: Boolean
         if (sources is java.util.Collection && (sources as java.util.Collection).isEmpty()) {
            var127 = false
         } else {
            val canFollowGear: java.util.Iterator = sources.iterator()

            while (true) {
               if (!canFollowGear.hasNext()) {
                  var127 = false
                  break
               }

               val motion: AircraftCollisionPart = canFollowGear.next() as AircraftCollisionPart
               if (motion.getRole() === AircraftCollisionRole.LANDING_GEAR && motion.getActive()) {
                  var127 = true
                  break
               }
            }
         }

         var var46: IntRef
         run label371@{
            sources = this.wheelSupport.prepare(var10000, requested)
            var46 = IntRef()
            if (var127) {
               val var48: Int = this.vehicle.tickCount - 1
               if (this.lastGearSupportTick != null) {
                  if (this.lastGearSupportTick == var48) {
                     run label366@{
                        val var128: OBBInfo = CollectionsKt.lastOrNull(sources) as OBBInfo
                        if (var128 != null) {
                           val var129: OBB = var128.getOBB()
                           if (var129 != null) {
                              var130 = AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(Vec3(0.0, 1.0, 0.0), var129)
                              return@label366
                           }
                        }

                        var130 = false
                     }

                     if (var130) {
                        var131 = true
                        return@label371
                     }
                  }
               }
            }

            var131 = false
         }

         if (requested.x * requested.x + requested.z * requested.z > 1.0E-12) {
            this.gearTravelDirection = Vec3(requested.x, 0.0, requested.z).normalize()
         }

         val var133: Vec3
         if (var131) {
            val var132: AircraftTerrainMotionSolver = AircraftTerrainMotionSolver.INSTANCE
            val var10001: OBB = (CollectionsKt.first(sources) as OBBInfo).getOBB()
            val var10002: OBB = if (this.wheelSupport.getActive()) this.wheelSupport.gearEnvelope() else (CollectionsKt.last(sources) as OBBInfo).getOBB()
            val var10003: Vec3 = this.gearTravelDirection
            var133 = var132.gearSupportReach(var10001, var10002, var10003)
         } else {
            var133 = Vec3.ZERO
         }

         val var134: AircraftTerrainMotionSolver = AircraftTerrainMotionSolver.INSTANCE
         var var157: Vec3 = this.vehicle.getDeltaMovement()
         val var50: AircraftTerrainMotionSolver.Result = var134.resolve(requested, var157, var131, var133, AircraftTerrainCollisionService::move$lambda$2)
         val var51: Vec3 = var50.getMovement()
         val var52: Boolean = var50.getBodyContact()
         val var53: Boolean = var50.getGearContact()
         val complete: Boolean = var50.getComplete()
         val normalSpeedSquared: Double = var50.getNormalSpeedSquared()
         val sectioned: AircraftDamageLayout = AircraftDamageSections.layout(this.vehicle)
         if (var52 && complete && !this.vehicle.isWreck() && sectioned != null) {
            var coreHit: java.lang.Iterable = var10000.getParts()
            var damage: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               if ((`count$iv` as AircraftCollisionPart).getActive()
                  && !(`count$iv` as AircraftCollisionPart).getOnSection()
                  && (`count$iv` as AircraftCollisionPart).getWingSide() == 0
                  && (`count$iv` as AircraftCollisionPart).getRole() != AircraftCollisionRole.LANDING_GEAR) {
                  damage.add(`count$iv`)
               }
            }

            coreHit = damage as java.util.List
            damage = ArrayList(CollectionsKt.collectionSizeOrDefault(damage as java.util.List, 10))

            for (Object item$iv$iv : $this$filter$iv) {
               damage.add((var97 as AircraftCollisionPart).toTerrainInfo$superbwarfare())
            }

            val gearImpactSpeed: java.util.List = damage as java.util.List
            val var135: FixedWingWorldContactProbe = this.probe
            var157 = Vec3.ZERO
            val var57: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(
               var135, requested, var157, null, null, gearImpactSpeed, 12, null
            )
            if (var57.getComplete() && var57.getContact() == null && !var57.getBodyOverlap()) {
               var var62: Boolean = false
               val destructive: Matrix4d = Matrix4d(this.vehicle.getVehicleTransform(1.0F) as Matrix4dc)
               val var71: Quaterniond = destructive.getNormalizedRotation(Quaterniond())

               for (AircraftDamageSurface surface : sectioned.getSurfaces()) {
                  val var28: java.util.Iterator = (CollectionsKt.getIndices(var89.getSections()) as java.lang.Iterable).iterator()

                  while (true) {
                     if (!var28.hasNext()) {
                        var140 = null
                        break
                     }

                     val it: Any = var28.next()
                     val var30: Int = (it as java.lang.Number).toInt()
                     val box: AircraftTerrainBox = var89.getSections().get(var30)
                     var var136: Boolean
                     if (AircraftDamageSections.gone(this.vehicle, AircraftDamageSections.moduleId(var89.getId(), var30))) {
                        var136 = false
                     } else {
                        run label399@{
                           val centre: Vec3 = box.getMinimum().add(box.getMaximum()).scale(0.5)
                           val world: Vector3d = destructive.transformPosition(Vector3d(centre.x, centre.y, centre.z))
                           val contact: OBBInfo = OBBInfo()
                           contact.setSize(box.getMaximum().subtract(box.getMinimum()).scale(0.5))
                           contact.getOBB().center.set(world.x, world.y, world.z)
                           contact.getOBB().updateRotation(var71)
                           val var137: FixedWingWorldContactProbe = this.probe
                           var157 = Vec3.ZERO
                           val var126: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(
                              var137, requested, var157, null, null, CollectionsKt.listOf(contact), 12, null
                           )
                           val var138: FixedWingContactSweep.Contact = var126.getContact()
                           val normal: Vec3 = if (var138 != null) var138.getNormal() else null
                           if (var126.getComplete() && normal != null) {
                              val var139: FixedWingImpactModel = FixedWingImpactModel.INSTANCE
                              if (var139.shearsWing(incoming, normal)) {
                                 var136 = true
                                 return@label399
                              }
                           }

                           var136 = false
                        }
                     }

                     if (var136) {
                        var140 = it
                        break
                     }
                  }

                  val var141: Int = var140 as Int
                  if (var140 as Int != null) {
                     val var98: Int = var141
                     AircraftDamageSections.tear(this.vehicle, var89, var98)
                     EliteDiagnostics.record(
                        this.vehicle,
                        "aircraft_terrain_contact",
                        "SECTION_TEAR",
                        "surface",
                        var89.getId(),
                        "section",
                        var98,
                        "incoming_speed",
                        incoming.length()
                     )
                     var62 = true
                  }
               }

               if (var62) {
                  this.move(requested)
                  return
               }
            }
         }

         if (var52 && complete && !this.vehicle.isWreck() && sectioned == null) {
            var var58: java.lang.Iterable = var10000.getParts()
            var var72: java.util.Collection = ArrayList()

            for (Object element$iv$ivx : $this$filter$iv) {
               if ((`element$iv$ivx` as AircraftCollisionPart).getActive()
                  && (`element$iv$ivx` as AircraftCollisionPart).getWingSide() == 0
                  && (`element$iv$ivx` as AircraftCollisionPart).getRole() != AircraftCollisionRole.LANDING_GEAR) {
                  var72.add(`element$iv$ivx`)
               }
            }

            var58 = var72 as java.util.List
            var72 = ArrayList(CollectionsKt.collectionSizeOrDefault(var72 as java.util.List, 10))

            for (Object item$iv$iv : $this$filter$iv) {
               var72.add((var100 as AircraftCollisionPart).toTerrainInfo$superbwarfare())
            }

            val var54: java.util.List = var72 as java.util.List
            val var143: FixedWingWorldContactProbe = this.probe
            var157 = Vec3.ZERO
            val var60: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(var143, requested, var157, null, null, var54, 12, null)
            if (var60.getComplete() && var60.getContact() == null && !var60.getBodyOverlap()) {
               var var65: Int = 0

               for (int side = 1; side < 3; side++) {
                  var `$this$filter$ivx`: java.lang.Iterable = snapshot.getParts()
                  var `destination$iv$ivx`: java.util.Collection = ArrayList()

                  for (Object element$iv$ivxx : $this$filter$ivx) {
                     if ((`element$iv$ivxx` as AircraftCollisionPart).getActive() && (`element$iv$ivxx` as AircraftCollisionPart).getWingSide() == var67) {
                        `destination$iv$ivx`.add(`element$iv$ivxx`)
                     }
                  }

                  `$this$filter$ivx` = `destination$iv$ivx` as java.util.List
                  `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivx` as java.util.List, 10))

                  for (Object item$iv$iv : $this$filter$ivx) {
                     `destination$iv$ivx`.add((var120 as AircraftCollisionPart).toTerrainInfo$superbwarfare())
                  }

                  val var74: java.util.List = `destination$iv$ivx` as java.util.List
                  if (!(`destination$iv$ivx` as java.util.List).isEmpty()) {
                     val var144: FixedWingWorldContactProbe = this.probe
                     var157 = Vec3.ZERO
                     val var84: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(
                        var144, requested, var157, null, null, var74, 12, null
                     )
                     val var94: FixedWingContactSweep.Contact = var84.getContact()
                     if (var84.getComplete() && var94 != null) {
                        val var145: FixedWingImpactModel = FixedWingImpactModel.INSTANCE
                        if (var145.shearsWing(incoming, var94.getNormal())) {
                           var65 |= var67
                        }
                     }
                  }
               }

               if (var65 != 0) {
                  val var68: AircraftWreckBreakup = AircraftWreckBreakup.INSTANCE
                  val var75: Int = AircraftWreckBreakup.mask(this.vehicle)
                  val var153: VehicleEntity = this.vehicle
                  var68.detach(var153, var65, incoming)
                  if (AircraftWreckBreakup.mask(this.vehicle) != var75) {
                     EliteDiagnostics.record(
                        this.vehicle,
                        "aircraft_terrain_contact",
                        "WING_SHEAR",
                        "sides",
                        var65,
                        "health",
                        this.vehicle.getHealth(),
                        "incoming_speed",
                        incoming.length()
                     )
                     this.move(requested)
                     return
                  }
               }
            }
         }

         if (var52 || var53) {
            this.lastContactTick = this.vehicle.tickCount
         }

         if (var52) {
            this.lastBodyContactTick = this.vehicle.tickCount
         }

         this.vehicle.setPos(this.vehicle.getX() + var51.x, this.vehicle.getY() + var51.y, this.vehicle.getZ() + var51.z)
         this.vehicle.setDeltaMovement(var50.getVelocity())
         this.vehicle.horizontalCollision = var50.getHorizontal()
         this.vehicle.verticalCollision = var50.getVertical()
         this.vehicle.verticalCollisionBelow = var50.getBelow()
         this.vehicle.minorHorizontalCollision = false
         this.vehicle.setOnGroundForCollision$superbwarfare(var50.getBelow(), var51)
         this.wheelSupport.afterMove(var50)
         this.lastGearSupportTick = if (!complete || !var50.getGearGroundContact() && !this.wheelSupport.getSupported()) null else this.vehicle.tickCount
         if (this.lastGearSupportTick == null) {
            this.gearTravelDirection = Vec3.ZERO
         }

         val var55: Double = this.gearImpactGate
            .sample(this.vehicle.level().getGameTime(), complete, var50.getGearGroundContact(), var50.getGearImpactSpeedBlocksPerTick())
         if (var55 > 0.0 && !this.vehicle.isWreck() && !this.wheelSupport.getActive()) {
            VehicleLandingImpactPresentation.onGearImpact(this.vehicle, var55)
         }

         var var66: Float = 0.0F
         var var69: Boolean = false
         if ((var52 || var53) && !this.vehicle.isWreck()) {
            val var76: FixedWingImpactModel.Damage = FixedWingImpactModel.INSTANCE
               .afterWingLoss(
                  AircraftWreckBreakup.mask(this.vehicle),
                  complete,
                  var52,
                  var50.getGearImpactSpeedBlocksPerTick(),
                  incoming.lengthSqr() * 400.0,
                  var50.getDamage()
               )
            var69 = var76.getDestructive()
            if (var76.getHealthFraction() > 0.0 && (var69 || this.vehicle.getCollisionCoolDown() == 0)) {
               val var146: RegistryAccess = this.vehicle.level().registryAccess()
               val var154: Entity = this.vehicle
               var var162: Entity = this.vehicle.getLastDriver()
               if (var162 == null) {
                  var162 = this.vehicle
               }

               val var95: ResolvedVehicleDamageResult = this.vehicle
                  .applyResolvedDamage(
                     ResolvedVehicleDamageRequest(
                        ModDamageTypes.causeVehicleStrikeDamage(var146, var154, var162),
                        (float)(this.vehicle.getMaxHealth().toDouble() * var76.getHealthFraction()),
                        ResolvedVehicleModulePolicy.SKIP_NATIVE,
                        null,
                        false,
                        var69,
                        24,
                        null
                     )
                  )
               if (var95.getAccepted()) {
                  var66 = var95.getAppliedDamage()
                  this.vehicle.setCollisionCoolDown(4)
                  if (this.vehicle.getHealth() <= 0.0F) {
                     val var147: AircraftWreckBreakup = AircraftWreckBreakup.INSTANCE
                     val var155: VehicleEntity = this.vehicle
                     var147.detach(var155, 3, incoming)
                  }
               }
            }
         }

         if (complete && (var52 || var50.getGearGroundContact())) {
            val var148: AircraftFuselageWreck = AircraftFuselageWreck.INSTANCE
            val var156: VehicleEntity = this.vehicle
            var148.contact(var156, incoming, var50.getBelow())
         }

         val var149: Level = this.vehicle.level()
         if (EliteDiagnostics.isEnabled(var149) && (var52 || var53 || !complete || this.vehicle.tickCount % 20 == 0)) {
            val var150: Entity = this.vehicle
            val var77: Array<Any> = new Object[46]
            var77[0] = "defined_boxes"
            var77[1] = snapshot.getParts().size()
            var77[2] = "active_boxes"
            val var86: java.lang.Iterable = snapshot.getParts()
            val var151: Int
            if (var86 is java.util.Collection && (var86 as java.util.Collection).isEmpty()) {
               var151 = 0
            } else {
               val var101: Int = 0

               for (Object element$ivx : var86) {
                  if ((`element$ivx` as AircraftCollisionPart).getActive()) {
                     if (++var101 < 0) {
                        CollectionsKt.throwCountOverflow()
                     }
                  }
               }

               var151 = var101
            }

            var77[3] = var151
            var77[4] = "terrain_samples"
            var77[5] = sources.size()
            var77[6] = "gear_deployed"
            var77[7] = var127
            var77[8] = "fuselage_contact"
            var77[9] = var52
            var77[10] = "gear_contact"
            var77[11] = var53
            var77[12] = "gear_ground_contact"
            var77[13] = var50.getGearGroundContact()
            var77[14] = "gear_approach_speed_blocks_per_tick"
            var77[15] = var50.getGearImpactSpeedBlocksPerTick()
            var77[16] = "gear_impact_event"
            var77[17] = var55 > 0.0
            var77[18] = "gear_follow_eligible"
            var77[19] = var131
            var77[20] = "gear_step_used"
            var77[21] = var50.getGearStepUsed()
            var77[22] = "support_adjustment_blocks"
            var77[23] = var50.getSupportAdjustmentBlocks()
            var77[24] = "normal_speed_squared_mps"
            var77[25] = normalSpeedSquared
            var77[26] = "damage"
            var77[27] = var66
            var77[28] = "destructive"
            var77[29] = var69
            var77[30] = "query_complete"
            var77[31] = complete
            var77[32] = "query_cells"
            var77[33] = var46.element
            var77[34] = "requested_x"
            var77[35] = requested.x
            var77[36] = "requested_y"
            var77[37] = requested.y
            var77[38] = "requested_z"
            var77[39] = requested.z
            var77[40] = "admitted_x"
            var77[41] = var51.x
            var77[42] = "admitted_y"
            var77[43] = var51.y
            var77[44] = "admitted_z"
            var77[45] = var51.z
            EliteDiagnostics.record(var150, "aircraft_terrain_contact", "MOVE", var77)
         }
      }
   }

   @JvmStatic
   fun `move$lambda$2`(`this$0`: AircraftTerrainCollisionService, `$sources`: java.util.List, `$cells`: IntRef, remaining: Vec3, admitted: Vec3): AircraftTerrainMotionSolver.Query {
      val sample: FixedWingWorldContactProbe.Result = FixedWingWorldContactProbe.sample$default(
         `this$0`.probe, remaining, admitted, null, null, `$sources`, 12, null
      )
      `$cells`.element = `$cells`.element + sample.getCells()
      return AircraftTerrainMotionSolver.Query(sample.getContact(), sample.getLandingGear(), sample.getComplete())
   }
}
