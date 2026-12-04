package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight
import com.atsuishio.superbwarfare.client.camera.FixedWingNoseCamera
import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw
import com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplayState
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream
import com.mojang.blaze3d.systems.RenderSystem
import java.util.ArrayList
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

public object PlaneNoseHud {
   private const val FPM_RING_SHARE: Float = 0.55F

   @JvmStatic
   public fun render(g: GuiGraphics, vehicle: VehicleEntity, player: Player, partialTick: Float, width: Int, height: Int): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (vehicle.isFixedWingFlightVehicle() && !vehicle.isWreck() && player === mc.player && width >= 32 && height >= 32) {
         if (FixedWingNoseCamera.pilotView(player, vehicle) != HelicopterWtPilotView.NOSE) {
            return false
         } else if (!AircraftArmamentClient.sensorView(vehicle) && !AircraftTvClient.active()) {
            val l: HelicopterWtHudLayout = HelicopterWtHudLayout(width, height, mc.getWindow().getGuiScale())
            RenderSystem.enableBlend()
            RenderSystem.defaultBlendFunc()
            val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
            val forward: Vec3 = Vec3.directionFromRotation(vehicle.getPitch(partialTick), vehicle.getResolvedChassisYaw(partialTick))
            val boresight: Vec3 = camera.add(forward.scale(1000.0))
            var var10000: HelicopterWtHud = HelicopterWtHud.INSTANCE
            if (!var10000.numbers$superbwarfare(boresight)) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "boresight", "point $boresight")
            } else {
               val var23: Vec3 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(boresight, l)
               if (var23 != null) {
                  HelicopterWtHud.INSTANCE.hardpoint$superbwarfare(g, l, var23.x.toFloat(), var23.y.toFloat())
               }
            }

            val view: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(player)
            if (view == null) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "aim circle", "no mouse aim for this frame")
            } else {
               val sight: Vec3 = camera.add(Vec3(view.getDirectionX(), view.getDirectionY(), view.getDirectionZ()).normalize().scale(1000.0))
               var10000 = HelicopterWtHud.INSTANCE
               if (!var10000.numbers$superbwarfare(sight)) {
                  HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "aim circle", "aim point $sight")
               } else {
                  val var25: Vec3 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(sight, l)
                  if (var25 != null) {
                     DisplayDraw.INSTANCE
                        .disc(
                           g,
                           var25.x.toFloat(),
                           var25.y.toFloat(),
                           l.getAimRingRadius() + l.getStroke() / 2.0F,
                           l.getAimRingRadius() - l.getStroke() / 2.0F,
                           -11731094,
                           48
                        )
                  }
               }
            }

            val var26: FixedWingGunSight = FixedWingGunSight.INSTANCE
            val var19: FixedWingGunSight.Sight = var26.pilotBallisticSight(vehicle, player, partialTick, camera, forward)
            if (!HelicopterWtHud.INSTANCE.numbers$superbwarfare(var19.getPoint())) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "gun sight", "point ${var19.getPoint()}")
            } else {
               val var27: Vec3 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(var19.getPoint(), l)
               if (var27 != null) {
                  HelicopterWtHud.INSTANCE.crosshair$superbwarfare(g, l, var27.x.toFloat(), var27.y.toFloat())
               }
            }

            val var20: FlightDisplayState = FlightDisplayState.Companion.sample(vehicle, partialTick)
            INSTANCE.flightPath(g, l, vehicle, camera, 1000.0)
            HelicopterWtHud.INSTANCE.ladder$superbwarfare(g, l, vehicle, partialTick)
            HelicopterWtHud.INSTANCE.block$superbwarfare(g, l, INSTANCE.blockLines(vehicle, var20), 0)
            HelicopterWtHud.INSTANCE.headingTape$superbwarfare(g, l)
            HelicopterWtHud.INSTANCE.weaponName$superbwarfare(g, vehicle, player, width, height)
            g.flush()
            return true
         } else {
            return false
         }
      } else {
         return false
      }
   }

   private fun flightPath(g: GuiGraphics, l: HelicopterWtHudLayout, vehicle: VehicleEntity, camera: Vec3, range: Double) {
      val motion: Vec3 = vehicle.getDeltaMovement()
      var var10000: HelicopterWtHud = HelicopterWtHud.INSTANCE
      if (!var10000.numbers$superbwarfare(motion)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "flight path marker", "motion $motion")
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getCenterY() + l.getAimRingRadius() * 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER)
      } else if (!(motion.lengthSqr() < 1.0E-6)) {
         val point: Vec3 = camera.add(motion.normalize().scale(range))
         var10000 = HelicopterWtHud.INSTANCE
         val var14: Vec3 = var10000.onScreen$superbwarfare(point, l)
         if (var14 != null) {
            val x: Float = var14.x.toFloat()
            val y: Float = var14.y.toFloat()
            val r: Float = l.getAimRingRadius() * 0.55F
            DisplayDraw.INSTANCE.disc(g, x, y, r + l.getStroke() / 2.0F, r - l.getStroke() / 2.0F, -11731094, 32)
            DisplayDraw.INSTANCE.line(g, x - r * 2.6F, y, x - r, y, l.getStroke(), -11731094)
            DisplayDraw.INSTANCE.line(g, x + r, y, x + r * 2.6F, y, l.getStroke(), -11731094)
            DisplayDraw.INSTANCE.line(g, x, y - r, x, y - r * 2.0F, l.getStroke(), -11731094)
         }
      }
   }

   private fun blockLines(vehicle: VehicleEntity, state: FlightDisplayState?): List<Pair<String, String>> {
      if (state == null) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "flight block", "no flight state for this frame")
         return CollectionsKt.listOf(TuplesKt.to("SPD", "ERR"))
      } else {
         var lines: ArrayList
         var var4: java.util.Collection
         var var37: java.lang.String
         var var10000: java.lang.String
         label89: {
            lines = ArrayList(7)
            var4 = lines
            var10000 = "THR"
            val var10001: java.lang.Double = state.getThrottle()
            if (var10001 != null) {
               var37 = HelicopterWtHud.INSTANCE.readout$superbwarfare(vehicle, "throttle", var10001.doubleValue() * 100.0, " %")
               var10000 = "THR"
               if (var37 != null) {
                  break label89
               }
            }

            var37 = this.missing(vehicle, "throttle")
         }

         label84: {
            var4.add(TuplesKt.to(var10000, var37))
            lines.add(TuplesKt.to("SPD", HelicopterWtHud.INSTANCE.readout$superbwarfare(vehicle, "speed", state.getSpeedKmh(), " km/h")))
            var4 = lines
            var10000 = "M"
            val var38: java.lang.Double = state.getMach()
            if (var38 != null) {
               var37 = INSTANCE.mach(vehicle, var38.doubleValue())
               var10000 = "M"
               if (var37 != null) {
                  break label84
               }
            }

            var37 = this.missing(vehicle, "Mach")
         }

         label79: {
            var4.add(TuplesKt.to(var10000, var37))
            var4 = lines
            var10000 = "G"
            val var40: java.lang.Double = state.getLiftG()
            if (var40 != null) {
               var37 = INSTANCE.decimal(vehicle, "G", var40.doubleValue())
               var10000 = "G"
               if (var37 != null) {
                  break label79
               }
            }

            var37 = this.missing(vehicle, "G")
         }

         label74: {
            var4.add(TuplesKt.to(var10000, var37))
            var4 = lines
            var10000 = "AOA"
            val var42: java.lang.Double = state.getAngleOfAttack()
            if (var42 != null) {
               var37 = "${INSTANCE.decimal(vehicle, "angle of attack", var42.doubleValue())} deg"
               var10000 = "AOA"
               if (var37 != null) {
                  break label74
               }
            }

            var37 = "--"
         }

         var4.add(TuplesKt.to(var10000, var37))
         val var33: java.lang.Double = state.getGear()
         if (var33 != null) {
            val sweep: Double = var33.doubleValue()
            lines.add(TuplesKt.to("GEAR", if (sweep > 0.99) "DOWN" else (if (sweep < 0.01) "UP" else "MOVING")))
         }

         val var34: java.lang.Double = state.getWingSweep()
         if (var34 != null) {
            var status: java.lang.String
            label58: {
               val var17: Double = var34.doubleValue()
               status = if (var17 >= 0.99 && state.getWingSweepSwept()) "SWEPT" else (if (var17 <= 0.01 && !state.getWingSweepSwept()) "EXT" else "MOVING")
               val var35: java.lang.Double = state.getWingSweepDegrees()
               if (var35 != null) {
                  var10000 = "${Math.rint.toInt()(var35.doubleValue())}°"
                  if (var10000 != null) {
                     break label58
                  }
               }

               var10000 = ""
            }

            lines.add(TuplesKt.to("SWEEP", if (var10000.length() > 0) "$status $var10000" else status))
         }

         return lines
      }
   }

   private fun missing(vehicle: VehicleEntity, instrument: String): String {
      HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, instrument, "the flight state carries none")
      return "ERR"
   }

   private fun mach(vehicle: VehicleEntity, value: Double): String {
      if (java.lang.Double.isInfinite(value) || java.lang.Double.isNaN(value)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "Mach", java.lang.String.valueOf(value))
         return "ERR"
      } else {
         val var5: Locale = Locale.ROOT
         val var7: Array<Any> = new Object[]{value}
         val var10000: java.lang.String = java.lang.String.format(var5, "%.2f", Arrays.copyOf(var7, var7.length))
         return var10000
      }
   }

   private fun decimal(vehicle: VehicleEntity, instrument: String, value: Double): String {
      if (java.lang.Double.isInfinite(value) || java.lang.Double.isNaN(value)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, instrument, java.lang.String.valueOf(value))
         return "ERR"
      } else {
         val var6: Locale = Locale.ROOT
         val var8: Array<Any> = new Object[]{value}
         val var10000: java.lang.String = java.lang.String.format(var6, "%.1f", Arrays.copyOf(var8, var8.length))
         return var10000
      }
   }
}
