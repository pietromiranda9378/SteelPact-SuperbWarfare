package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehiclePassengerStationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead.Command
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead.Lead
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence.BoreAngles
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus
import java.util.ArrayList
import net.minecraft.client.Camera
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleGunnerSightClient {
   private final var leadHistory: com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.LeadHistory?
   private const val TICKS_PER_SECOND: Double = 20.0
   private const val MAX_LEAD_SAMPLES: Int = 256
   private const val MIN_LEAD_SAMPLE_TICKS: Double = 0.05

   public fun frameSight(vehicle: VehicleEntity, player: Player, partialTicks: Float): com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight? {
      val minecraft: Minecraft = Minecraft.getInstance()
      val camera: Camera = minecraft.gameRenderer.getMainCamera()
      val firstPerson: Boolean = minecraft.options.getCameraType() === CameraType.FIRST_PERSON
      val origin: Vec3 = if (firstPerson)
         camera.getPosition()
         else
         vehicle.resolveGunnerSightOrigin(player as Entity, partialTicks, ClientEventHandler.zoomVehicle)
      val direction: Vec3 = if (firstPerson) Vec3(camera.getLookVector()) else player.getViewVector(partialTicks)
      return this.sight(vehicle, origin, direction)
   }

   public fun tickSight(vehicle: VehicleEntity, player: Player): com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight? {
      val var10002: Vec3 = vehicle.resolveGunnerSightOrigin(player as Entity, 1.0F, ClientEventHandler.zoomVehicle)
      val var10003: Vec3 = player.getViewVector(1.0F)
      return this.sight(vehicle, var10002, var10003)
   }

   public fun desiredBore(vehicle: VehicleEntity, player: Player, muzzle: Vec3, sight: com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight): Vec3? {
      val var10000: VehicleGunnerSightClient.DesiredAim = this.desiredAim(vehicle, player, muzzle, sight, 1.0F)
      return if (var10000 != null) INSTANCE.layBore(vehicle, muzzle, var10000.getPoint(), var10000.getFallback()) else null
   }

   private fun desiredAim(
      vehicle: VehicleEntity,
      player: Player,
      muzzle: Vec3,
      sight: com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight,
      partialTicks: Float
   ): com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.DesiredAim? {
      var fcs: VehicleGeometricZeroDistanceClient.ActiveFcsView
      var var25: java.lang.Double
      label76: {
         val lasedRange: VehicleGeometricZeroDistanceClient.ActiveFcsView = VehicleGeometricZeroDistanceClient.activeFcsState(player)
         fcs = if (lasedRange != null) (if (lasedRange.getStatus() === VehicleGeometricZeroWireStatus.SOLUTION) lasedRange else null) else null
         if (fcs != null) {
            var25 = fcs.getMeasuredRangeBlocks()
            if (var25 != null) {
               val var19: Double = var25.doubleValue()
               var25 = if (!java.lang.Double.isInfinite(var19) && !java.lang.Double.isNaN(var19) && var19 > 0.0) var25 else null
               break label76
            }
         }

         var25 = null
      }

      label61: {
         if (fcs != null) {
            var25 = fcs.getElevationOffsetDegrees()
            if (var25 != null) {
               val target: Double = var25.doubleValue()
               var25 = if (!java.lang.Double.isInfinite(target) && !java.lang.Double.isNaN(target)) var25 else null
               break label61
            }
         }

         var25 = null
      }

      if (var25 != null && var25 != null) {
         val var18: Double = VehicleSightConvergence.INSTANCE
            .turretConvergenceRange(vehicle, muzzle, sight.getOrigin(), sight.getDirection(), var25, partialTicks)
         val var21: Vec3 = sight.getOrigin().add(sight.getDirection().scale(var18))
         val var28: Vec3 = VehicleSightConvergence.INSTANCE.direction(muzzle, sight.getOrigin(), sight.getDirection(), var18)
         if (var28 == null) {
            return null
         } else {
            val var23: Vec3 = VehicleSightConvergence.INSTANCE.elevate(var28, var25)
            val var29: Vec3 = muzzle.add(var23.scale(muzzle.distanceTo(var21)))
            return VehicleGunnerSightClient.DesiredAim(var29, var23, java.lang.Double.NaN)
         }
      } else {
         val var17: Double = VehicleSightConvergence.INSTANCE
            .turretConvergenceRange(vehicle, muzzle, sight.getOrigin(), sight.getDirection(), sight.getRange(), partialTicks)
         val var10002: Vec3 = sight.getOrigin().add(sight.getDirection().scale(var17))
         return VehicleGunnerSightClient.DesiredAim(var10002, sight.getDirection(), var17)
      }
   }

   private fun layBore(vehicle: VehicleEntity, muzzle: Vec3, aimPoint: Vec3, fallback: Vec3): Vec3 {
      var var10000: Vec3 = VehicleSightConvergence.INSTANCE.turretBoreThrough(vehicle, muzzle, aimPoint, 1.0F)
      if (var10000 == null) {
         var10000 = fallback.normalize()
      }

      return var10000
   }

   public fun ledBore(
      vehicle: VehicleEntity,
      player: Player,
      frame: VehicleAimPresentationFrame?,
      sight: com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight,
      partialTicks: Float
   ): Lead? {
      if (frame == null) {
         return null
      } else {
         val seatIndex: Int = vehicle.getSeatIndex(player as Entity)
         val helicopterGunner: Boolean = HelicopterTurretAim.gunner(vehicle.getVehicleType(), frame.getChannel(), seatIndex)
         if (frame.getChannel() === VehicleAimChannel.TURRET || helicopterGunner && frame.getChannel() === VehicleAimChannel.PASSENGER_WEAPON) {
            val minecraft: Minecraft = Minecraft.getInstance()
            if (minecraft.options.getCameraType() != CameraType.FIRST_PERSON) {
               return null
            } else if (vehicle.resolveVehicleFlightStrategy() != null && !helicopterGunner) {
               return null
            } else {
               val type: VehicleType = vehicle.getVehicleType()
               if (helicopterGunner || type != VehicleType.AIRPLANE && type != VehicleType.HELICOPTER && type != VehicleType.BOAT) {
                  val channel: VehicleAimChannel = frame.getChannel()
                  val controllerSeat: Int = if (channel === VehicleAimChannel.TURRET)
                     vehicle.getTurretControllerIndex()
                     else
                     vehicle.getPassengerWeaponStationControllerIndex()
                  if (seatIndex >= 0 && frame.getSeatIndex() == seatIndex && seatIndex == controllerSeat && vehicle.getNthEntity(controllerSeat) === player) {
                     val reloadStowed: Boolean = channel === VehicleAimChannel.TURRET
                        && vehicle.isVehicleAimChannelReloadStowed(RangesKt.coerceAtLeast(frame.getSelectedWeaponIndex(), 0))
                     if ((channel != VehicleAimChannel.TURRET || !vehicle.isPassengerStationLocalAim(seatIndex, frame.getSelectedWeaponIndex()))
                        && !vehicle.isVehicleAimChannelStowed(channel)
                        && !reloadStowed) {
                        val var10000: VehicleAimProfile = vehicle.getVehicleAimPresentationProfile(player as Entity, channel)
                        if (var10000 == null) {
                           return null
                        } else if (var10000.getChannel() === channel && var10000.getDefaultMode() === VehicleAimMode.PLAYER_LOOK_AIM) {
                           val attachments: VehicleAttachmentSnapshot = frame.getAttachments()
                           val var33: VehicleTransformSnapshot
                           val var34: VehicleTransformSnapshot
                           val var35: VehicleTransformSnapshot
                           if (channel === VehicleAimChannel.TURRET) {
                              val var38: VehicleTransformSnapshot = attachments.transform("VehicleCustomPitch")
                              if (var38 == null) {
                                 return null
                              }

                              var33 = var38
                              val var39: VehicleTransformSnapshot = attachments.transform("Turret")
                              if (var39 == null) {
                                 return null
                              }

                              var34 = var39
                              val var40: VehicleTransformSnapshot = attachments.transform("Barrel")
                              if (var40 == null) {
                                 return null
                              }

                              var35 = var40
                           } else {
                              if (!vehicle.isHullParentedPassengerWeaponStation()) {
                                 return null
                              }

                              val var41: VehicleTransformSnapshot = attachments.transform("Vehicle")
                              if (var41 == null) {
                                 return null
                              }

                              val var42: Vec3 = vehicle.getPassengerWeaponStationPosition()
                              if (var42 == null) {
                                 return null
                              }

                              var33 = VehicleTransformSnapshot(
                                 "WeaponStationBase",
                                 var41.getSequence(),
                                 var41.getServerTick(),
                                 VehiclePassengerStationFrame.base(var41.matrix(), var42, vehicle.getPassengerWeaponStationBaseYawDegrees())
                              )
                              val var43: VehicleTransformSnapshot = attachments.transform("WeaponStation")
                              if (var43 == null) {
                                 return null
                              }

                              var34 = var43
                              var var44: VehicleTransformSnapshot = attachments.transform("WeaponStationBarrel")
                              if (var44 == null) {
                                 var44 = var43
                              }

                              var35 = var44
                           }

                           val var10001: Vec3 = Vec3.ZERO
                           val var36: Vec3 = var35.localToWorld(var10001)
                           val var10004: Vec3 = Vec3.ZERO
                           val var37: VehicleSightConvergence.TurretBoreGeometry = VehicleSightConvergence.TurretBoreGeometry(
                              var33.worldToLocal(var34.localToWorld(var10004)), var34.worldToLocal(var36), var35.worldToLocal(frame.getMuzzle().getPosition())
                           )
                           val var45: VehicleSightConvergence.BoreAngles = VehicleAimLead.INSTANCE
                              .angles(var33.worldDirectionToLocal(var35.localDirectionToWorld(Vec3(0.0, 0.0, 1.0))))
                           if (var45 == null) {
                              return null
                           } else {
                              val var46: VehicleGunnerSightClient.DesiredAim = this.desiredAim(
                                 vehicle, player, vehicle.getShootPos(player as Entity, partialTicks), sight, partialTicks
                              )
                              if (var46 == null) {
                                 return null
                              } else {
                                 var var47: VehicleSightConvergence.BoreAngles = VehicleSightConvergence.solveBoreAngles$default(
                                    VehicleSightConvergence.INSTANCE, var37, var33.worldToLocal(var46.getPoint()), 0.0, 4, null
                                 )
                                 if (var47 == null) {
                                    var47 = VehicleAimLead.INSTANCE.angles(var33.worldDirectionToLocal(var46.getFallback()))
                                    if (var47 == null) {
                                       return null
                                    }
                                 }

                                 label110: {
                                    val var48: ClientPacketListener = minecraft.getConnection()
                                    if (var48 != null) {
                                       val var49: PlayerInfo = var48.getPlayerInfo(player.getUUID())
                                       if (var49 != null) {
                                          var50 = var49.getLatency()
                                          break label110
                                       }
                                    }

                                    var50 = 0
                                 }

                                 val var51: VehicleAimLead.Lead = VehicleAimLead.INSTANCE
                                    .lead(
                                       var37,
                                       var45,
                                       var33.worldDirectionToLocal(frame.getMuzzle().getDirection()),
                                       this.recentCommands(
                                          vehicle,
                                          seatIndex,
                                          frame.getSelectedWeaponIndex(),
                                          vehicle.tickCount.toDouble() + partialTicks.toDouble(),
                                          VehicleAimLead.INSTANCE.ageTicks(var50),
                                          var33,
                                          var47
                                       ),
                                       Math.abs(vehicle.resolveVehicleAimYawRateDegreesPerSecond.toDouble()(channel, var10000.getYawRateDegreesPerSecond()) / 20.0),
                                       Math.abs(
                                          vehicle.resolveVehicleAimPitchRateDegreesPerSecond.toDouble()(channel, var10000.getPitchRateDegreesPerSecond()) / 20.0
                                       ),
                                       VehicleAimLead.Limits(var10000.getMinYaw(), var10000.getMaxYaw(), var10000.getMinPitch(), var10000.getMaxPitch()),
                                       var46.getRangeBlocks()
                                    )
                                 if (var51 == null) {
                                    return null
                                 } else {
                                    val direction: Vec3 = var33.localDirectionToWorld(var51.getDirection())
                                    if (direction.lengthSqr() <= 1.0E-12) {
                                       return null
                                    } else {
                                       val var10002: Vec3 = var33.localToWorld(var51.getMuzzle())
                                       val var10003: Vec3 = direction.normalize()
                                       return VehicleAimLead.Lead(var10002, var10003, var51.getProgress(), var51.getLiveRangeBlocks())
                                    }
                                 }
                              }
                           }
                        } else {
                           return null
                        }
                     } else {
                        return null
                     }
                  } else {
                     return null
                  }
               } else {
                  return null
               }
            }
         } else {
            return null
         }
      }
   }

   private fun recentCommands(
      vehicle: VehicleEntity,
      seatIndex: Int,
      weaponIndex: Int,
      now: Double,
      age: Double,
      base: VehicleTransformSnapshot,
      desired: BoreAngles
   ): List<Command> {
      var var10000: VehicleGunnerSightClient.LeadHistory
      label73: {
         if (leadHistory != null) {
            val commands: VehicleGunnerSightClient.LeadHistory = leadHistory
            var10000 = if (leadHistory.getVehicleId() == vehicle.getId()
                  && commands.getSeatIndex() == seatIndex
                  && commands.getWeaponIndex() == weaponIndex
                  && (commands.getTimes().isEmpty() || (commands.getTimes().last() as java.lang.Number).doubleValue() <= now + 1.0E-6))
               commands
               else
               null
            if (var10000 != null) {
               break label73
            }
         }

         val var19: VehicleGunnerSightClient.LeadHistory = VehicleGunnerSightClient.LeadHistory(vehicle.getId(), seatIndex, weaponIndex)
         leadHistory = var19
         var10000 = var19
      }

      val history: VehicleGunnerSightClient.LeadHistory = var10000
      if (!(var10000.getTimes() as java.util.Collection).isEmpty() && (var10000.getTimes().last() as java.lang.Number).doubleValue() >= now - 0.05) {
         var10000.getTimes().removeLast()
         var10000.getBores().removeLast()
      }

      var10000.getTimes().addLast(now)
      var10000.getBores().addLast(base.localDirectionToWorld(desired.localDirection()))

      while (history.getTimes().size() > 256 || history.getTimes().size() > 1 && ((java.lang.Number)history.getTimes().get(1)).doubleValue() <= now - 10.0) {
         history.getTimes().removeFirst()
         history.getBores().removeFirst()
      }

      val windowStart: Double = now - age
      val var20: ArrayList = ArrayList(history.getTimes().size() + 1)
      var i: Int = 1

      for (int var22 = history.getTimes().size(); i < var22; i++) {
         val end: Double = (history.getTimes().get(i) as java.lang.Number).doubleValue()
         if (!(end <= windowStart)) {
            val var23: VehicleSightConvergence.BoreAngles = VehicleAimLead.INSTANCE.angles(base.worldDirectionToLocal(history.getBores().get(i) as Vec3))
            if (var23 != null) {
               var20.add(VehicleAimLead.Command(var23, end - Math.max((history.getTimes().get(i - 1) as java.lang.Number).doubleValue(), windowStart)))
            }
         }
      }

      var20.add(VehicleAimLead.Command(desired, 0.0))
      return var20
   }

   private fun sight(vehicle: VehicleEntity, origin: Vec3, direction: Vec3): com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight? {
      if (this.finite(origin) && this.finite(direction) && !(direction.lengthSqr() <= 1.0E-12)) {
         val var10000: ClientLevel = Minecraft.getInstance().level
         if (var10000 == null) {
            return null
         } else if (vehicle.level() != var10000) {
            return null
         } else {
            val unit: Vec3 = direction.normalize()
            val var8: VehicleSightConvergence = VehicleSightConvergence.INSTANCE
            val var10001: Level = var10000 as Level
            val var10005: java.lang.Iterable = var10000.entitiesForRendering()
            return VehicleGunnerSightClient.Sight(origin, unit, var8.measure(var10001, vehicle, origin, unit, var10005))
         }
      } else {
         return null
      }
   }

   private fun finite(value: Vec3): Boolean {
      var var2: Double = value.x
      if (!java.lang.Double.isInfinite(value.x) && !java.lang.Double.isNaN(var2)) {
         var2 = value.y
         if (!java.lang.Double.isInfinite(value.y) && !java.lang.Double.isNaN(var2)) {
            var2 = value.z
            if (!java.lang.Double.isInfinite(value.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   private class DesiredAim(point: Vec3, fallback: Vec3, rangeBlocks: Double) {
      public final val point: Vec3
      public final val fallback: Vec3
      public final val rangeBlocks: Double

      init {
         this.point = point
         this.fallback = fallback
         this.rangeBlocks = rangeBlocks
      }
   }

   private class LeadHistory(vehicleId: Int, seatIndex: Int, weaponIndex: Int) {
      public final val vehicleId: Int
      public final val seatIndex: Int
      public final val weaponIndex: Int
      public final val times: ArrayDeque<Double>
      public final val bores: ArrayDeque<Vec3>

      init {
         this.vehicleId = vehicleId
         this.seatIndex = seatIndex
         this.weaponIndex = weaponIndex
         this.times = ArrayDeque()
         this.bores = ArrayDeque()
      }
   }

   public data class Sight(origin: Vec3, direction: Vec3, range: Double) {
      public final val origin: Vec3
      public final val direction: Vec3
      public final val range: Double

      public final val point: Vec3
         public final get() {
            val var10000: Vec3 = this.origin.add(this.direction.scale(this.range))
            return var10000
         }


      init {
         this.origin = origin
         this.direction = direction
         this.range = range
      }

      public operator fun component1(): Vec3 {
         return this.origin
      }

      public operator fun component2(): Vec3 {
         return this.direction
      }

      public operator fun component3(): Double {
         return this.range
      }

      public fun copy(origin: Vec3 = this.origin, direction: Vec3 = this.direction, range: Double = this.range): com.atsuishio.superbwarfare.client.VehicleGunnerSightClient.Sight {
         return VehicleGunnerSightClient.Sight(origin, direction, range)
      }

      public override fun toString(): String {
         return "Sight(origin=${this.origin}, direction=${this.direction}, range=${this.range})"
      }

      public override fun hashCode(): Int {
         return (this.origin.hashCode() * 31 + this.direction.hashCode()) * 31 + java.lang.Double.hashCode(this.range)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleGunnerSightClient.Sight) {
            return false
         } else {
            val var2: VehicleGunnerSightClient.Sight = other as VehicleGunnerSightClient.Sight
            if (!(this.origin == (other as VehicleGunnerSightClient.Sight).origin)) {
               return false
            } else if (!(this.direction == var2.direction)) {
               return false
            } else {
               return java.lang.Double.compare(this.range, var2.range) == 0
            }
         }
      }
   }
}
