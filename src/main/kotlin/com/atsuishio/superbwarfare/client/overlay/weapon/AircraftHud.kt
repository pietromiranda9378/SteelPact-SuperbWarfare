package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath
import com.atsuishio.superbwarfare.client.overlay.VehicleSystemsHud
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.gui.overlay.ForgeGui
import org.joml.Matrix4f
import org.joml.Matrix4fc

@OnlyIn(Dist.CLIENT)
public object AircraftHud {
   private const val JOYSTICK_TICKS: Int = 3
   private const val TICK_GAP: Float = 1.4F
   private const val TICK_SPACING: Float = 4.6F
   private const val TICK_HALF_LENGTH: Float = 1.0F
   private const val TICK_HALF_WIDTH: Float = 0.3F
   private const val TICK_ALPHA: Int = 200
   private const val NOSE_CLEARANCE: Float = 4.0F
   public const val ID: String = "@Aircraft"
   public final val HUD_LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line.png")
   public final val HUD_LINE_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line_3p.png")
   public final val ROLL_HUD_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/roll_hud_3p.png")
   public final val POWER_RULER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/power_ruler.png")

   public fun render(vehicle: VehicleEntity, player: Player, gui: ForgeGui, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (player === vehicle.getFirstPassenger()
         && MinecraftUtil.getMc().options.getCameraType().isFirstPerson()
         && vehicle.getVehicleType() != VehicleType.HELICOPTER
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()) {
         val fixedWing: Boolean = vehicle.isFixedWingFlightVehicle()
         if (fixedWing || vehicle.getVehicleType() === VehicleType.AIRPLANE) {
            val flight: VehicleFlightInstrumentSnapshot = this.flightSnapshot(vehicle, partialTick)
            if (fixedWing) {
               this.renderFlightAim(vehicle, player, guiGraphics, flight, screenWidth, screenHeight, partialTick)
            }

            VehicleSystemsHud.INSTANCE
               .aircraft(
                  guiGraphics,
                  vehicle,
                  player,
                  screenWidth,
                  if (fixedWing) (if (flight != null) flight.getThrottle() else null) else vehicle.getPower().toDouble(),
                  if (fixedWing) FixedWingHudMetrics.INSTANCE.speedKmh(flight) else vehicle.getAbsoluteSpeed() * 72.toDouble()
               )
         }
      }
   }

   public fun renderFlightControls(vehicle: VehicleEntity, player: Player, graphics: GuiGraphics, partialTick: Float, width: Int, height: Int) {
      if (player === vehicle.getFirstPassenger()
         && vehicle.usesPilotIntentSteering()
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()) {
         this.renderFlightAim(vehicle, player, graphics, this.flightSnapshot(vehicle, partialTick), width, height, partialTick)
      }
   }

   private fun flightSnapshot(vehicle: VehicleEntity, partialTick: Float): VehicleFlightInstrumentSnapshot? {
      return if (vehicle.isFixedWingFlightVehicle() && !java.lang.Float.isInfinite(partialTick) && !java.lang.Float.isNaN(partialTick))
         FixedWingHudMetrics.INSTANCE.acceptedSnapshot(vehicle.getVehicleFlightPresentationSnapshot(partialTick))
         else
         null
   }

   private fun renderFlightAim(
      vehicle: VehicleEntity,
      player: Player,
      graphics: GuiGraphics,
      flight: VehicleFlightInstrumentSnapshot?,
      width: Int,
      height: Int,
      partialTick: Float
   ) {
      var var38: Boolean
      run label84@{
         if (flight != null) {
            val var10000: FixedWingControlSurfaceSnapshot = flight.getControlSurfaces()
            if (var10000 != null) {
               var38 = var10000.getWheelBrakeActive()
               return@label84
            }
         }

         var38 = false
      }

      if (var38) {
         val view: MutableComponent = Component.literal("BRAKING")
         graphics.drawString(
            MinecraftUtil.getMc().font, view as Component, width - MinecraftUtil.getMc().font.width(view as FormattedText) - 12, height - 122, -21184, false
         )
      }

      run label78@{
         if (flight != null) {
            val var39: FixedWingControlSurfaceSnapshot = flight.getControlSurfaces()
            if (var39 != null) {
               var40 = var39.getAirbrake()
               return@label78
            }
         }

         var40 = 0.0F
      }

      if (var40 > 0.01F) {
         val var35: MutableComponent = Component.literal("AIRBRAKE")
         graphics.drawString(
            MinecraftUtil.getMc().font, var35 as Component, width - MinecraftUtil.getMc().font.width(var35 as FormattedText) - 12, height - 134, -21184, false
         )
      }

      val var41: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(player)
      if (var41 != null) {
         val var42: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
            FixedWingPilotIntent.Companion, var41.getDirectionX(), var41.getDirectionY(), var41.getDirectionZ(), 0, null, false, false, 112, null
         )
         if (var42 != null) {
            if (ClientEventHandler.modelViewMatrix != null) {
               val matrix: Matrix4f = ClientEventHandler.modelViewMatrix
               if (ClientEventHandler.projectionMatrix != null) {
                  val projection: Matrix4f = ClientEventHandler.projectionMatrix
                  val var43: FixedWingMouseAimMath.Marker = FixedWingMouseAimMath.INSTANCE
                     .project(var42.getDirectionX(), var42.getDirectionY(), var42.getDirectionZ(), matrix as Matrix4fc, projection as Matrix4fc, width, height)
                  if (var43 != null) {
                     val marker: FixedWingMouseAimMath.Marker = var43
                     val pose: PoseStack = graphics.pose()
                     pose.pushPose()
                     pose.translate(var43.getX(), var43.getY(), 0.0F)
                     val buffer: VertexConsumer = graphics.bufferSource().getBuffer(RenderType.gui())
                     val var44: FixedWingJoystickRing = FixedWingJoystickRing.INSTANCE
                     val var10001: Matrix4f = pose.last().pose()
                     var44.emit(var10001, buffer, -21184)
                     pose.popPose()
                     val nose: Vec3 = Vec3.directionFromRotation(vehicle.getPitch(partialTick), vehicle.getResolvedChassisYaw(partialTick))
                     val noseMarker: FixedWingMouseAimMath.Marker = FixedWingMouseAimMath.INSTANCE
                        .project(nose.x, nose.y, nose.z, matrix as Matrix4fc, projection as Matrix4fc, width, height)
                     if (noseMarker != null) {
                        val boost: Float = noseMarker.getX() - var43.getX()
                        val dy: Float = noseMarker.getY() - var43.getY()
                        val distance: Float = Math.hypot.toFloat()(boost.toDouble(), dy.toDouble())
                        if (distance > 0.001F) {
                           val ux: Float = boost / distance
                           val uy: Float = dy / distance
                           val m: Matrix4f = pose.last().pose()
                           val r: Int = -21184 ushr 16 and 255
                           val g: Int = -21184 ushr 8 and 255
                           val b: Int = -21184 and 255

                           for (int i = 0; i < 3; i++) {
                              val along: Float = 7.9F + i * 4.6F
                              if (7.9F + i * 4.6F > distance - 4.0F) {
                                 break
                              }

                              val cx: Float = marker.getX() + ux * along
                              val cy: Float = marker.getY() + uy * along
                              val ax: Float = -uy * 1.0F
                              val ay: Float = ux * 1.0F
                              val wx: Float = ux * 0.3F
                              val wy: Float = uy * 0.3F
                              buffer.vertex(m, cx - ax - wx, cy - ay - uy * 0.3F, 0.0F).color(r, g, b, 200).endVertex()
                              buffer.vertex(m, cx + ax - wx, cy + ay - wy, 0.0F).color(r, g, b, 200).endVertex()
                              buffer.vertex(m, cx + ax + wx, cy + ay + wy, 0.0F).color(r, g, b, 200).endVertex()
                              buffer.vertex(m, cx - ax + wx, cy - ay + wy, 0.0F).color(r, g, b, 200).endVertex()
                           }
                        }
                     }

                     run label54@{
                        graphics.flush()
                        if (flight != null) {
                           val var45: FixedWingControlSurfaceSnapshot = flight.getControlSurfaces()
                           if (var45 != null) {
                              var38 = var45.getAfterburnerActive()
                              return@label54
                           }
                        }

                        var38 = false
                     }

                     if (var38) {
                        val var37: MutableComponent = Component.translatable("hud.superbwarfare.afterburner")
                        graphics.drawString(
                           MinecraftUtil.getMc().font,
                           var37 as Component,
                           width - MinecraftUtil.getMc().font.width(var37 as FormattedText) - 12,
                           height - 109,
                           -21184,
                           false
                        )
                     }
                  }
               }
            }
         }
      }
   }
}
