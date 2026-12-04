package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtAim
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream
import com.atsuishio.superbwarfare.tools.CameraTool
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Vector4d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object HelicopterWtCamera {
   public const val CHASE_PIVOT_RISE: Double = 0.22
   private final var boundVehicle: VehicleEntity?
   private final var view: HelicopterWtPilotView = HelicopterWtPilotView.FIRST

   private fun localPilot(player: Player?, vehicle: VehicleEntity?): Boolean {
      return player != null
         && vehicle != null
         && player === Minecraft.getInstance().player
         && (player as LocalPlayer).getVehicle() === vehicle
         && HelicopterWtSuites.active(vehicle)
         && vehicle.getSeatIndex(player as Entity) == 0
   }

   @JvmStatic
   public fun pilotView(player: Player?, vehicle: VehicleEntity?): HelicopterWtPilotView? {
      if (INSTANCE.localPilot(player, vehicle) && boundVehicle === vehicle) {
         val firstPerson: Boolean = Minecraft.getInstance().options.getCameraType().isFirstPerson()
         return if (view.getFirstPerson() == firstPerson) view else (if (firstPerson) HelicopterWtPilotView.COCKPIT else HelicopterWtPilotView.CHASE)
      } else {
         return null
      }
   }

   @JvmStatic
   public fun togglePerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
      val var10000: HelicopterWtPilotView = pilotView(player, vehicle)
      if (var10000 == null) {
         return false
      } else {
         view = var10000.next()
         INSTANCE.apply()
         return true
      }
   }

   private fun apply() {
      Minecraft.getInstance().options.setCameraType(if (view.getFirstPerson()) CameraType.FIRST_PERSON else CameraType.THIRD_PERSON_BACK)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val player: LocalPlayer = Minecraft.getInstance().player
         val var4: Entity = if (player != null) player.getVehicle() else null
         val vehicle: VehicleEntity = var4 as? VehicleEntity
         if (!this.localPilot(player as Player, var4 as? VehicleEntity)) {
            boundVehicle = null
         } else {
            if (boundVehicle != vehicle) {
               boundVehicle = vehicle
               view = HelicopterWtPilotView.FIRST
               this.apply()
            }
         }
      }
   }

   @JvmStatic
   public fun aimDirection(player: Player, vehicle: VehicleEntity, partialTicks: Float): Vec3 {
      val var10000: FixedWingPilotIntent = FixedWingMouseAimInput.suiteAim(player, vehicle)
      if (var10000 != null) {
         return Vec3(var10000.getDirectionX(), var10000.getDirectionY(), var10000.getDirectionZ())
      } else {
         val var8: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(player)
         if (var8 != null) {
            val aim: HelicopterWtAim.Direction = HelicopterWtAim.clamp(var8.getDirectionX(), var8.getDirectionY(), var8.getDirectionZ())
            if (aim != null) {
               return Vec3(aim.getX(), aim.getY(), aim.getZ())
            }

            HelicopterWtFaults.report(
               vehicle,
               "camera:aim",
               "the aim last sent is not a direction (${var8.getDirectionX()}, ${var8.getDirectionY()}, ${var8.getDirectionZ()})",
               "The view looks along the nose until the mouse gives a new aim"
            )
         }

         val var9: Vec3 = Vec3.directionFromRotation(vehicle.getPitch(partialTicks), vehicle.getResolvedChassisYaw(partialTicks))
         return var9
      }
   }

   @JvmStatic
   public fun worldPoint(vehicle: VehicleEntity, partialTicks: Float, x: Double, y: Double, z: Double): Vec3 {
      val point: Vector4d = vehicle.getTransformFromString("Vehicle", partialTicks).transform(Vector4d(x, y, z, 1.0))
      return Vec3(point.x, point.y, point.z)
   }

   private fun sensorView(vehicle: VehicleEntity): Boolean {
      return AircraftArmamentClient.sensorView(vehicle)
   }

   internal fun rotation(request: VehicleCameraRequest): Vec2? {
      val shown: HelicopterWtPilotView = pilotView(request.getPlayer(), request.getVehicle())
      if (shown != null && !INSTANCE.sensorView(request.getVehicle())) {
         val aim: Vec3 = aimDirection(request.getPlayer(), request.getVehicle(), request.getPartialTicks())
         val yaw: Float = HelicopterWtAim.yawDegrees(aim.x, aim.z).toFloat()
         val pitch: Float = HelicopterWtAim.pitchDegrees(aim.x, aim.y, aim.z).toFloat()
         return if (shown === HelicopterWtPilotView.NOSE)
            PilotNoseCamera.limitLook(request.getVehicle(), request.getPartialTicks(), yaw, pitch)
            else
            Vec2(yaw, pitch)
      } else {
         return null
      }
   }

   internal fun position(request: VehicleCameraRequest): Vec3? {
      val var10000: HelicopterWtSuite = HelicopterWtSuites.of(request.getVehicle())
      if (var10000 != null) {
         val var17: HelicopterWtViewData = var10000.wtViewData()
         if (var17 != null) {
            if (INSTANCE.sensorView(request.getVehicle())) {
               return null
            }

            val var18: Vec3 = INSTANCE.gunnerSight(request.getPlayer(), request.getVehicle(), var17, request.getFirstPerson(), request.getPartialTicks())
            if (var18 != null) {
               return var18
            }

            val var19: HelicopterWtPilotView = pilotView(request.getPlayer(), request.getVehicle())
            if (var19 == null) {
               return null
            }

            var look: Vec3
            run label76@{
               var var22: Vec3
               switch (HelicopterWtCamera.WhenMappings.$EnumSwitchMapping$0[var19.ordinal()]) {
                  case 1:
                     var22 = worldPoint(request.getVehicle(), request.getPartialTicks(), var17.getNoseX(), var17.getNoseY(), var17.getNoseZ())
                     break
                  case 2:
                     var22 = null
                     break
                  case 3:
                     val var20: SeatInfo = CollectionsKt.getOrNull(request.getVehicle().computed().seats(), 0) as SeatInfo
                     val seat: CameraPos = if (var20 != null) var20.getCameraPos() else null
                     if (seat == null) {
                        HelicopterWtFaults.report(
                           request.getVehicle(),
                           "camera:chase",
                           "the pilot's seat has no CameraPos in the vehicle data",
                           "The chase view uses the vehicle's default camera"
                        )
                        return null
                     }

                     val chase: VehicleCameraResolver.ChaseFrame = VehicleCameraResolver.INSTANCE
                        .helicopterChaseFrame$superbwarfare(
                           request.getVehicle(),
                           request.getPartialTicks(),
                           AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), seat.getAircraftCameraPos())
                        )
                     val pivot: Vec3 = chase.getCenter().add(0.0, chase.getRadius() * 0.22, 0.0)
                     val held: Vec2 = VehicleFreeCameraController.heldRotation(request.getPlayer(), request.getVehicle())
                     look = if (held != null)
                        Vec3.directionFromRotation(held.y, held.x)
                        else
                        aimDirection(request.getPlayer(), request.getVehicle(), request.getPartialTicks())
                     var var10: Double = look.x
                     if (java.lang.Double.isInfinite(look.x) || java.lang.Double.isNaN(var10)) {
                        return@label76
                     }

                     var10 = look.y
                     if (java.lang.Double.isInfinite(look.y) || java.lang.Double.isNaN(var10)) {
                        return@label76
                     }

                     var10 = look.z
                     if (java.lang.Double.isInfinite(look.z) || java.lang.Double.isNaN(var10)) {
                        return@label76
                     }

                     val camera: Vec3 = pivot.subtract(look.scale(chase.getRadius()))
                     val var21: Vector4d = Vector4d(camera.x, camera.y, camera.z, 1.0)
                     val var10001: Matrix4d = Matrix4d().translation(pivot.x, pivot.y, pivot.z)
                     var22 = CameraTool.maxZoom(var21, var10001)
                     break
                  default:
                     throw NoWhenBranchMatchedException()
               }

               return var22
            }

            HelicopterWtFaults.report(
               request.getVehicle(), "camera:orbit", "the chase look is not a direction ($look)", "The chase view uses the vehicle's default camera"
            )
            return null
         }
      }

      return null
   }

   private fun gunnerSight(player: Player, vehicle: VehicleEntity, data: HelicopterWtViewData, firstPerson: Boolean, partialTicks: Float): Vec3? {
      val var10000: HelicopterWtGunnerView = data.getGunner()
      if (var10000 == null) {
         return null
      } else {
         return if (firstPerson && vehicle.getSeatIndex(player as Entity) == var10000.getSeat())
            worldPoint(vehicle, partialTicks, var10000.getSightX(), var10000.getSightY(), var10000.getSightZ())
            else
            null
      }
   }

   @JvmStatic
   public fun gunnerView(player: Player?, vehicle: VehicleEntity?): Boolean {
      if (player != null && vehicle != null && player === Minecraft.getInstance().player) {
         val var10000: HelicopterWtSuite = HelicopterWtSuites.of(vehicle)
         if (var10000 != null) {
            val var3: HelicopterWtViewData = var10000.wtViewData()
            if (var3 != null) {
               return (player as LocalPlayer).getVehicle() === vehicle
                  && var3.isGunnerSeat(vehicle.getSeatIndex(player as Entity))
                  && Minecraft.getInstance().options.getCameraType().isFirstPerson()
            }
         }

         return false
      } else {
         return false
      }
   }

   @JvmStatic
   public fun hidesAirframe(entity: Entity?): Boolean {
      var var10000: VehicleEntity = entity as? VehicleEntity
      if ((entity as? VehicleEntity) == null) {
         val var3: Entity = if (entity != null) entity.getVehicle() else null
         var10000 = var3 as? VehicleEntity
         if ((var3 as? VehicleEntity) == null) {
            return false
         }
      }

      val var4: LocalPlayer = Minecraft.getInstance().player
      if (var4 == null) {
         return false
      } else if (var4.getVehicle() === var10000 && !INSTANCE.sensorView(var10000)) {
         return pilotView(var4 as Player, var10000) === HelicopterWtPilotView.NOSE
      } else {
         return false
      }
   }

   @JvmStatic
   public fun levelFirstPerson(player: Player?, vehicle: VehicleEntity?): Boolean {
      val var10000: HelicopterWtPilotView = pilotView(player, vehicle)
      return var10000 != null && var10000.getFirstPerson() || gunnerView(player, vehicle)
   }
}
