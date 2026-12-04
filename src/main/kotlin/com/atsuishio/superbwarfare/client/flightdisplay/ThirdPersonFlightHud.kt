package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Vector3d
import org.joml.Vector3dc

public object ThirdPersonFlightHud {
   @JvmStatic
   public fun render(g: GuiGraphics, vehicle: VehicleEntity, partialTick: Float, width: Int, height: Int): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (!BvpSettingsConfig.hudStatic()
         && !mc.options.getCameraType().isFirstPerson()
         && !mc.options.hideGui
         && mc.screen == null
         && !vehicle.isWreck()
         && FlightDisplayState.Companion.crewSeat(vehicle) >= 0
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()
         && (vehicle.isFixedWingFlightVehicle() || vehicle.getVehicleType() === VehicleType.AIRPLANE || vehicle.getVehicleType() === VehicleType.HELICOPTER)) {
         val var10000: FlightDisplayState = FlightDisplayState.Companion.sample(vehicle, partialTick)
         if (var10000 == null) {
            return false
         } else {
            val state: FlightDisplayState = var10000
            val var38: DoubleArray = var10000.getPose()
            if (var38 == null) {
               return false
            } else {
               val orientation: Quaterniond = FlightDisplayState.Companion.orientation(var38[0], var38[1], var38[2])
               val forward: Vector3d = orientation.transform(Vector3d(0.0, 0.0, 1.0))
               val up: Vector3d = orientation.transform(Vector3d(0.0, 1.0, 0.0))
               val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
               val nose: Vec3 = render$project(camera, forward)
               val oneDegree: Double = Math.toRadians(1.0)
               var var10001: Vector3d = Vector3d(forward as Vector3dc)
                  .mul(Math.cos(oneDegree))
                  .add(Vector3d(up as Vector3dc).mul(Math.sin(oneDegree)) as Vector3dc)
               val adjacent: Vec3 = render$project(camera, var10001)
               var10001 = Vector3d(forward as Vector3dc)
                  .mul(Math.cos(oneDegree))
                  .add(Vector3d(orientation.transform(Vector3d(-1.0, 0.0, 0.0)) as Vector3dc).mul(Math.sin(oneDegree)) as Vector3dc)
               val rightAdjacent: Vec3 = render$project(camera, var10001)
               val var39: java.lang.Double = ThirdPersonHudAttitude.INSTANCE
                  .bankDegrees(nose.x, nose.y, nose.z, rightAdjacent.x, rightAdjacent.y, rightAdjacent.z)
               if (var39 == null) {
                  return false
               } else {
                  val screenBank: Double = var39
                  val var40: ThirdPersonHudProjection.Placement = ThirdPersonHudProjection.INSTANCE
                     .fit(width, height, nose.x, nose.y, nose.z, adjacent.x, adjacent.y, adjacent.z)
                  if (var40 == null) {
                     return false
                  } else {
                     val placement: ThirdPersonHudProjection.Placement = var40
                     val alerts: HudPainter.Alerts = HudPainter.Alerts(
                        vehicle.getAircraftThreatLevel() > 0, (vehicle.getIncomingMissileWarning() and 1) != 0
                     )
                     val frame: java.lang.Double = mc.getWindow().getGuiScale()
                     val clipTop: Double = frame.toDouble()
                     val var41: java.lang.Double = if (!java.lang.Double.isInfinite(clipTop) && !java.lang.Double.isNaN(clipTop) && clipTop > 0.0)
                        frame
                        else
                        null
                     val var35: HudPainter.Frame = HudPainter.Frame(
                        var40.getTexelsPerDegree(),
                        512.0F / 2,
                        368.0F / 2,
                        24.0F,
                        24.0F,
                        512.0F - 24.0F,
                        368.0F - 24.0F,
                        HudPainter.StrokeStyle(0.0F, (float)(2.0 / ((var41 ?: 1.0) * var40.getScale())), 0.0F, 1.0F / var40.getScale(), 0.5F, 4, null),
                        screenBank
                     )
                     val var36: Int = RangesKt.coerceAtLeast((int)(Math.floor.toFloat()(var40.getTop().toDouble())), 0)
                     val clipBottom: Int = RangesKt.coerceAtMost(
                        (int)(Math.ceil.toFloat()((double)(var40.getTop() + var40.getHeight()))), ThirdPersonHudProjection.INSTANCE.clipBottom(height)
                     )
                     if (clipBottom <= var36) {
                        return false
                     } else {
                        run label187@{
                           g.flush()
                           g.enableScissor(
                              RangesKt.coerceAtLeast((int)(Math.floor.toFloat()(var40.getLeft().toDouble())), 0),
                              var36,
                              RangesKt.coerceAtMost((int)(Math.ceil.toFloat()((double)(var40.getLeft() + var40.getWidth()))), width),
                              clipBottom
                           )
                           g.pose().pushPose()

                           try {
                              g.pose().translate(placement.getLeft(), placement.getTop(), 0.0F)
                              val var37: Float = placement.getScale()
                              g.pose().scale(var37, var37, 1.0F)
                              HudPainter.INSTANCE.paint(g, state, var35, alerts, 5046122, false)
                              g.flush()
                           } catch (var33: java.lang.Throwable) {
                              g.pose().popPose()
                              g.disableScissor()
                           }

                           g.pose().popPose()
                           g.disableScissor()
                        }
                     }
                  }
               }
            }
         }
      } else {
         return false
      }
   }

   @JvmStatic
   fun `render$project`(camera: Vec3, direction: Vector3d): Vec3 {
      val var10000: Vec3 = camera.add(direction.x * 1000.toDouble(), direction.y * 1000.toDouble(), direction.z * 1000.toDouble())
      return VectorToolKt.worldToScreen(var10000)
   }
}
