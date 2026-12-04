package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera
import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw
import com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplayState
import com.atsuishio.superbwarfare.client.overlay.GroundHudLayout
import com.atsuishio.superbwarfare.client.overlay.IncomingMissileOverlay
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSystem
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.systems.RenderSystem
import java.util.ArrayList
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

public object HelicopterWtHud {
   public const val GREEN: Int = -11731094
   private const val FAINT: Int = 1431109482
   private const val NAME_COLOR: Int = -7347201
   internal const val RED: Int = -49088
   internal const val ERR: String = "ERR"
   public const val BORESIGHT_RANGE: Double = 1000.0
   public const val ALTITUDE_ABOVE_GROUND: Boolean = false

   @JvmStatic
   public fun render(g: GuiGraphics, vehicle: VehicleEntity, player: Player, partialTick: Float, width: Int, height: Int): Boolean {
      val var10000: HelicopterWtSuite = HelicopterWtSuites.of(vehicle)
      if (var10000 == null) {
         return false
      } else {
         val var13: HelicopterWtViewData = var10000.wtViewData()
         if (var13 == null) {
            return false
         } else {
            val mc: Minecraft = Minecraft.getInstance()
            if (vehicle.isWreck() || player != mc.player || width < 32 || height < 32) {
               return false
            } else if (!AircraftArmamentClient.sensorView(vehicle) && !AircraftTvClient.active()) {
               val seat: Int = vehicle.getSeatIndex(player as Entity)
               val pilot: Boolean = seat == 0
               if (seat != 0 && (!var13.isGunnerSeat(seat) || !mc.options.getCameraType().isFirstPerson())) {
                  return false
               } else {
                  val layout: HelicopterWtHudLayout = HelicopterWtHudLayout(width, height, mc.getWindow().getGuiScale())
                  RenderSystem.enableBlend()
                  RenderSystem.defaultBlendFunc()
                  if (pilot) {
                     INSTANCE.pilot(g, layout, var10000, var13, vehicle, player, partialTick)
                  } else {
                     INSTANCE.gunner(g, layout, var13, vehicle, player, partialTick)
                  }

                  INSTANCE.weaponName$superbwarfare(g, vehicle, player, width, height)
                  g.flush()
                  return true
               }
            } else {
               return false
            }
         }
      }
   }

   private fun pilot(
      g: GuiGraphics,
      l: HelicopterWtHudLayout,
      suite: HelicopterWtSuite,
      data: HelicopterWtViewData,
      vehicle: VehicleEntity,
      player: Player,
      partial: Float
   ) {
      val camera: Vec3 = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
      val forward: Vec3 = Vec3.directionFromRotation(vehicle.getPitch(partial), vehicle.getResolvedChassisYaw(partial))
      val nose: Vec3 = HelicopterWtCamera.worldPoint(vehicle, partial, data.getNoseX(), data.getNoseY(), data.getNoseZ())
      val boresight: Vec3 = nose.add(forward.scale(1000.0))
      if (!this.numbers$superbwarfare(boresight)) {
         this.fault$superbwarfare(vehicle, "hardpoint marker", "boresight point $boresight")
      } else {
         val var10000: Vec3 = this.onScreen$superbwarfare(boresight, l)
         if (var10000 != null) {
            INSTANCE.hardpoint$superbwarfare(g, l, var10000.x.toFloat(), var10000.y.toFloat())
         }
      }

      val aimPoint: Vec3 = camera.add(HelicopterWtCamera.aimDirection(player, vehicle, partial).scale(1000.0))
      if (!this.numbers$superbwarfare(aimPoint)) {
         this.fault$superbwarfare(vehicle, "aim circle", "aim point $aimPoint")
      } else {
         val var22: Vec3 = this.onScreen$superbwarfare(aimPoint, l)
         if (var22 != null) {
            DisplayDraw.INSTANCE
               .disc(g, var22.x.toFloat(), var22.y.toFloat(), l.getAimRingRadius() + l.getStroke() / 2.0F, l.getAimRingRadius() - l.getStroke() / 2.0F, -11731094, 48)
         }
      }

      val var23: FixedWingGunSight = FixedWingGunSight.INSTANCE
      val var20: FixedWingGunSight.Sight = var23.pilotBallisticSight(vehicle, player, partial, nose, forward)
      if (!this.numbers$superbwarfare(var20.getPoint())) {
         this.fault$superbwarfare(vehicle, "gun sight", "sight point ${var20.getPoint()}")
      } else {
         val var24: Vec3 = this.onScreen$superbwarfare(var20.getPoint(), l)
         if (var24 != null) {
            INSTANCE.crosshair$superbwarfare(g, l, var24.x.toFloat(), var24.y.toFloat())
         }
      }

      this.arrow(g, l, vehicle, data, partial)
      this.ladder$superbwarfare(g, l, vehicle, partial)
      this.block$superbwarfare(g, l, this.blockLines(suite, vehicle, partial), IncomingMissileOverlay.INSTANCE.panelBottom(vehicle))
      if (HelicopterWtCamera.pilotView(player, vehicle) != HelicopterWtPilotView.CHASE) {
         this.headingTape$superbwarfare(g, l)
      }
   }

   private fun blockLines(suite: HelicopterWtSuite, vehicle: VehicleEntity, partial: Float): List<Pair<String, String>> {
      val speed: Double = Mth.lerp(partial.toDouble(), vehicle.getAbsoluteSpeedO(), vehicle.getAbsoluteSpeed()) * 72.0
      val lines: ArrayList = ArrayList(4)
      lines.add(TuplesKt.to("THR", this.thrust(vehicle, suite.wtThrottle())))
      lines.add(TuplesKt.to("RPM", this.readout$superbwarfare(vehicle, "rotor", suite.wtRotor() * 100.0, " %")))
      lines.add(TuplesKt.to("SPD", this.readout$superbwarfare(vehicle, "speed", speed, " km/h")))
      if (vehicle.getHoverMode()) {
         lines.add(TuplesKt.to("HOVER", "ON"))
      }

      return lines
   }

   private fun thrust(vehicle: VehicleEntity, share: Double): String {
      if (java.lang.Double.isInfinite(share) || java.lang.Double.isNaN(share)) {
         this.fault$superbwarfare(vehicle, "thrust", java.lang.String.valueOf(share))
         return "ERR"
      } else {
         return "${HelicopterWtHudLayout.Companion.collectivePercent(share)} %"
      }
   }

   internal fun fault(vehicle: VehicleEntity, instrument: String, value: String) {
      HelicopterWtFaults.report(
         vehicle, "hud:$instrument", "the HUD's $instrument has no usable value ($value)", "It shows ERR or stays off until the value is back"
      )
   }

   internal fun readout(vehicle: VehicleEntity, instrument: String, value: Double, unit: String): String {
      if (java.lang.Double.isInfinite(value) || java.lang.Double.isNaN(value)) {
         this.fault$superbwarfare(vehicle, instrument, java.lang.String.valueOf(value))
         return "ERR"
      } else {
         return "${HelicopterWtHudLayout.Companion.whole(value)}$unit"
      }
   }

   internal fun numbers(point: Vec3): Boolean {
      var var2: Double = point.x
      if (!java.lang.Double.isInfinite(point.x) && !java.lang.Double.isNaN(var2)) {
         var2 = point.y
         if (!java.lang.Double.isInfinite(point.y) && !java.lang.Double.isNaN(var2)) {
            var2 = point.z
            if (!java.lang.Double.isInfinite(point.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   internal fun block(g: GuiGraphics, l: HelicopterWtHudLayout, lines: List<Pair<String, String>>, topInset: Int) {
      val var5: java.util.Iterator = lines.iterator()
      var var6: Int = 0

      while (var5.hasNext()) {
         val index: Int = var6++
         val line: Pair = var5.next() as Pair
         val y: Float = l.blockLineY(index, topInset)
         DisplayDraw.INSTANCE.text(g, line.getFirst() as java.lang.String, l.getBlockLeft(), y, l.getTextScale(), -11731094, DisplayDraw.Align.LEFT)
         DisplayDraw.INSTANCE.text(g, line.getSecond() as java.lang.String, l.getBlockRight(), y, l.getTextScale(), -11731094, DisplayDraw.Align.RIGHT)
      }
   }

   internal fun crosshair(g: GuiGraphics, l: HelicopterWtHudLayout, cx: Float = ..., cy: Float = ...) {
      DisplayDraw.INSTANCE.line(g, cx - l.getCrosshairLineOuter(), cy, cx - l.getCrosshairLineInner(), cy, l.getStroke(), -11731094)
      DisplayDraw.INSTANCE.line(g, cx + l.getCrosshairLineInner(), cy, cx + l.getCrosshairLineOuter(), cy, l.getStroke(), -11731094)
      val half: Float = l.getCrosshairSquare() / 2.0F
      this.box$superbwarfare(g, cx - half, cy - half, cx + half, cy + half, RangesKt.coerceAtMost(l.getStroke() * 0.75F, half * 0.66F), -11731094)
   }

   internal fun hardpoint(g: GuiGraphics, l: HelicopterWtHudLayout, x: Float, y: Float) {
      val top: Float = y - l.getHardpointHalfHeight()
      val bottom: Float = y + l.getHardpointHalfHeight()
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfGap(), top, x - l.getHardpointHalfGap(), bottom, l.getStroke(), -11731094)
      DisplayDraw.INSTANCE.line(g, x + l.getHardpointHalfGap(), top, x + l.getHardpointHalfGap(), bottom, l.getStroke(), -11731094)
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfWidth(), top, x + l.getHardpointHalfWidth(), top, l.getStroke(), -11731094)
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfWidth(), bottom, x + l.getHardpointHalfWidth(), bottom, l.getStroke(), -11731094)
   }

   private fun arrow(g: GuiGraphics, l: HelicopterWtHudLayout, vehicle: VehicleEntity, data: HelicopterWtViewData, partial: Float) {
      val yaw: Double = Math.toRadians(vehicle.getResolvedChassisYaw(partial).toDouble())
      val motion: Vec3 = vehicle.getDeltaMovement()
      val forward: Double = (motion.x * -Math.sin(yaw) + motion.z * Math.cos(yaw)) * 72.0
      val right: Double = (motion.x * -Math.cos(yaw) + motion.z * -Math.sin(yaw)) * 72.0
      if (!java.lang.Double.isInfinite(forward) && !java.lang.Double.isNaN(forward) && !java.lang.Double.isInfinite(right) && !java.lang.Double.isNaN(right)) {
         val arrow: HelicopterWtHudLayout.Arrow = l.arrow(forward, right, data.getTopSpeedKmh())
         if (arrow.getVisible()) {
            val tipX: Float = l.getCenterX() + arrow.getDx()
            val tipY: Float = l.getCenterY() + arrow.getDy()
            DisplayDraw.INSTANCE.line(g, l.getCenterX(), l.getCenterY(), tipX, tipY, l.getStroke(), -11731094)
            val ux: Float = arrow.getDx() / arrow.getLength()
            val uy: Float = arrow.getDy() / arrow.getLength()
            val head: Float = RangesKt.coerceAtMost(l.getArrowHead(), arrow.getLength())

            val var20: IntArray
            for (int side : var20) {
               val angle: Double = Math.toRadians(150.0 * side.toDouble())
               DisplayDraw.INSTANCE
                  .line(
                     g,
                     tipX,
                     tipY,
                     tipX + (float)(ux.toDouble() * Math.cos(angle) - uy.toDouble() * Math.sin(angle)) * head,
                     tipY + (float)(ux.toDouble() * Math.sin(angle) + uy.toDouble() * Math.cos(angle)) * head,
                     l.getStroke(),
                     -11731094
                  )
            }
         }
      } else {
         this.fault$superbwarfare(vehicle, "velocity arrow", "$forward, $right km/h")
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getCenterY() + l.getAimRingRadius() * 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER)
      }
   }

   internal fun ladder(g: GuiGraphics, l: HelicopterWtHudLayout, vehicle: VehicleEntity, partial: Float) {
      val state: FlightDisplayState = FlightDisplayState.Companion.sample(vehicle, partial)
      val vertical: java.lang.Double = if (state != null) state.getVerticalSpeed() else null
      val altitude: java.lang.Double = if (state != null) state.getAltitude() else null

      for (int index = 0; index < 17; index++) {
         val c: Float = l.ladderTickY(tip)
         DisplayDraw.INSTANCE
            .line(
               g,
               l.getLadderX() - (if (l.ladderTickLong(tip)) l.getLadderLongTick() else l.getLadderShortTick()),
               c,
               l.getLadderX(),
               c,
               l.getStroke(),
               -11731094
            )
      }

      var var17: Float
      label62: {
         val var16: Float = l.getLadderX() + l.getStroke() * 2.0F
         var17 = l.getLadderCaret()
         if (vertical != null) {
            val var18: Double = vertical
            if (!java.lang.Double.isInfinite(var18) && !java.lang.Double.isNaN(var18)) {
               val var19: Float = l.ladderCaretY(vertical)
               DisplayDraw.INSTANCE.line(g, var16, var19, var16 + var17 * 1.6F, var19 - var17 * 0.6F, l.getStroke(), -11731094)
               DisplayDraw.INSTANCE.line(g, var16, var19, var16 + var17 * 1.6F, var19 + var17 * 0.6F, l.getStroke(), -11731094)
               DisplayDraw.INSTANCE.line(g, var16 + var17 * 1.6F, var19 - var17 * 0.6F, var16 + var17 * 1.6F, var19 + var17 * 0.6F, l.getStroke(), -11731094)
               val shown: Double = if (Math.abs(vertical) < 0.05) 0.0 else vertical
               val var10000: DisplayDraw = DisplayDraw.INSTANCE
               val var13: Locale = Locale.ROOT
               val var15: Array<Any> = new Object[]{shown}
               val var10002: java.lang.String = java.lang.String.format(var13, "%.1f m/s", Arrays.copyOf(var15, var15.length))
               var10000.text(g, var10002, var16 + var17 * 3.2F, var19, l.getTextScale(), -11731094, DisplayDraw.Align.LEFT)
               break label62
            }
         }

         this.fault$superbwarfare(vehicle, "climb readout", java.lang.String.valueOf(vertical))
         DisplayDraw.INSTANCE.text(g, "ERR", var16 + var17 * 3.2F, l.getCenterY(), l.getTextScale(), -49088, DisplayDraw.Align.LEFT)
      }

      val var20: Float = l.getLadderX() - l.getLadderLongTick() - var17
      if (altitude != null) {
         val var21: Double = altitude
         if (!java.lang.Double.isInfinite(var21) && !java.lang.Double.isNaN(var21)) {
            DisplayDraw.INSTANCE
               .text(g, "${HelicopterWtHudLayout.Companion.whole(altitude)} m", var20, l.getCenterY(), l.getTextScale(), -11731094, DisplayDraw.Align.RIGHT)
            return
         }
      }

      this.fault$superbwarfare(vehicle, "altitude readout", java.lang.String.valueOf(altitude))
      DisplayDraw.INSTANCE.text(g, "ERR", var20, l.getCenterY(), l.getTextScale(), -49088, DisplayDraw.Align.RIGHT)
   }

   internal fun headingTape(g: GuiGraphics, l: HelicopterWtHudLayout) {
      val view: Double = Mth.positiveModulo(Minecraft.getInstance().gameRenderer.getMainCamera().getYRot().toDouble() + 180.0, 360.0)
      val first: Int = Math.floor.toInt()((view - l.getTapeHalfSpanDegrees()) / 2.5)
      val last: Int = Math.ceil.toInt()((view + l.getTapeHalfSpanDegrees()) / 2.5)
      val tickTop: Float = l.getTapeY() + l.getTextScale() * 6.0F
      var caretTop: Int = first
      if (first <= last) {
         while (true) {
            val var10000: java.lang.Float = l.tapeX(caretTop.toDouble() * 2.5, view)
            if (var10000 != null) {
               val c: Float = var10000
               val major: Boolean = Math.floorMod(caretTop, 2) == 0
               DisplayDraw.INSTANCE.line(g, c, tickTop, c, tickTop + (if (major) l.getTapeLongTick() else l.getTapeShortTick()), l.getStroke(), -11731094)
               if (major) {
                  DisplayDraw.INSTANCE
                     .text(
                        g,
                        HelicopterWtHudLayout.Companion.headingLabel(caretTop / 2 * 5),
                        c,
                        l.getTapeY(),
                        l.getTextScale(),
                        -11731094,
                        DisplayDraw.Align.CENTER
                     )
               }
            }

            if (caretTop == last) {
               break
            }

            caretTop++
         }
      }

      val var13: Float = tickTop + l.getTapeLongTick() + l.getStroke() * 2.0F
      val var14: Float = l.getTapeShortTick()
      DisplayDraw.INSTANCE.line(g, l.getCenterX(), var13, l.getCenterX() - var14 * 0.6F, var13 + var14, l.getStroke(), -11731094)
      DisplayDraw.INSTANCE.line(g, l.getCenterX(), var13, l.getCenterX() + var14 * 0.6F, var13 + var14, l.getStroke(), -11731094)
   }

   private fun gunner(g: GuiGraphics, l: HelicopterWtHudLayout, data: HelicopterWtViewData, vehicle: VehicleEntity, player: Player, partial: Float) {
      this.box$superbwarfare(
         g, l.getCenterX() - l.getFrameHalfWidth(), l.getFrameTop(), l.getCenterX() + l.getFrameHalfWidth(), l.getFrameBottom(), l.getStroke(), -11731094
      )
      this.headingTape$superbwarfare(g, l)
      this.sight(g, l)
      this.ladder$superbwarfare(g, l, vehicle, partial)
      val lookYaw: Float = player.getViewYRot(partial)
      val lookPitch: Float = player.getViewXRot(partial)
      val bodyYaw: Float = vehicle.getResolvedChassisYaw(partial)
      val bodyPitch: Float = vehicle.getPitch(partial)
      val bodyRoll: Float = vehicle.getRoll(partial)
      val bad: java.lang.String = HelicopterWtGunnerLimits.invalid(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll)
      if (bad != null) {
         this.fault$superbwarfare(vehicle, "sight-position box", "$bad is not a number")
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getBoxTop() + l.getBoxHeight() / 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER)
      } else {
         val look: HelicopterWtGunnerLimits.Relative = HelicopterWtGunnerLimits.relative(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll)
         this.sightBox(g, l, look.getYaw(), look.getPitch(), data)
      }
   }

   private fun sight(g: GuiGraphics, l: HelicopterWtHudLayout) {
      val cx: Float = l.getCenterX()
      val cy: Float = l.getCenterY()
      val inner: Float = l.getSightGap()
      val outer: Float = l.getSightGap() + l.getSightArm()
      val cap: Float = l.getSightGap() * 0.45F

      val var9: IntArray
      for (int sign : var9) {
         DisplayDraw.INSTANCE.line(g, cx + sign.toFloat() * inner, cy, cx + sign.toFloat() * outer, cy, l.getStroke(), -11731094)
         DisplayDraw.INSTANCE.line(g, cx + sign.toFloat() * inner, cy - cap, cx + sign.toFloat() * inner, cy + cap, l.getStroke(), -11731094)
         DisplayDraw.INSTANCE.line(g, cx, cy + sign.toFloat() * inner, cx, cy + sign.toFloat() * outer, l.getStroke(), -11731094)
         DisplayDraw.INSTANCE.line(g, cx - cap, cy + sign.toFloat() * inner, cx + cap, cy + sign.toFloat() * inner, l.getStroke(), -11731094)
         DisplayDraw.INSTANCE.line(g, cx, cy + sign.toFloat() * l.getSightOuterStart(), cx, cy + sign.toFloat() * l.getSightOuterEnd(), l.getStroke(), -11731094)

         val var13: IntArray
         for (int other : var13) {
            DisplayDraw.INSTANCE
               .line(
                  g,
                  cx + sign.toFloat() * 0.70710677F * l.getSightDiagonalStart(),
                  cy + other.toFloat() * 0.70710677F * l.getSightDiagonalStart(),
                  cx + sign.toFloat() * 0.70710677F * l.getSightDiagonalEnd(),
                  cy + other.toFloat() * 0.70710677F * l.getSightDiagonalEnd(),
                  l.getStroke(),
                  1431109482
               )
         }
      }
   }

   private fun sightBox(g: GuiGraphics, l: HelicopterWtHudLayout, yaw: Double, pitch: Double, data: HelicopterWtViewData) {
      val left: Float = l.getCenterX() - l.getBoxHalfWidth()
      val right: Float = l.getCenterX() + l.getBoxHalfWidth()
      val top: Float = l.getBoxTop()
      val bottom: Float = l.getBoxTop() + l.getBoxHeight()
      val c: Float = l.getBoxCorner()

      val mark: Array<Pair>
      for (Pair var16 : mark) {
         val x: Float = (var16.component1() as java.lang.Number).floatValue()
         val dx: Float = (var16.component2() as java.lang.Number).floatValue()

         val var20: Array<Pair>
         for (Pair var22 : var20) {
            val y: Float = (var22.component1() as java.lang.Number).floatValue()
            val dy: Float = (var22.component2() as java.lang.Number).floatValue()
            DisplayDraw.INSTANCE.line(g, x, y, x + dx * c, y, l.getStroke(), -11731094)
            DisplayDraw.INSTANCE.line(g, x, y, x, y + dy * c, l.getStroke(), -11731094)
         }
      }

      val var10000: HelicopterWtGunnerView = data.getGunner()
      if (var10000 == null) {
         throw IllegalArgumentException("Helicopter suite: a gunner HUD on a type without a gunner".toString())
      } else {
         val var27: HelicopterWtHudLayout.Point = l.boxMark(
            yaw, pitch, var10000.getYawLimit().toDouble(), var10000.getPitchUp().toDouble(), var10000.getPitchDown().toDouble()
         )
         this.box$superbwarfare(
            g,
            var27.getX() - l.getBoxMarkHalfWidth(),
            var27.getY() - l.getBoxMarkHalfHeight(),
            var27.getX() + l.getBoxMarkHalfWidth(),
            var27.getY() + l.getBoxMarkHalfHeight(),
            l.getStroke(),
            -11731094
         )
         val var28: Float = l.getBoxMarkHalfHeight() * 0.55F
         DisplayDraw.INSTANCE.line(g, var27.getX() - var28, var27.getY(), var27.getX() + var28, var27.getY(), l.getStroke(), -11731094)
         DisplayDraw.INSTANCE.line(g, var27.getX(), var27.getY() - var28, var27.getX(), var27.getY() + var28, l.getStroke(), -11731094)
      }
   }

   internal fun weaponName(g: GuiGraphics, vehicle: VehicleEntity, player: Player, width: Int, height: Int) {
      var var10000: VehicleWeaponHudSnapshot = VehicleWeaponHudSnapshot.Companion.capture(vehicle, player)
      if (var10000 != null) {
         if (!var10000.getSystems().isEmpty()) {
            val font: java.util.Iterator = var10000.getSystems().iterator()

            while (true) {
               if (font.hasNext()) {
                  val layout: Any = font.next()
                  if (!(layout as VehicleWeaponHudSystem).getPrimary()) {
                     continue
                  }

                  var10000 = (VehicleWeaponHudSnapshot)layout
                  break
               }

               var10000 = null
               break
            }

            val primary: VehicleWeaponHudSystem = var10000 as VehicleWeaponHudSystem
            val var21: java.util.Iterator = var10000.getSystems().iterator()

            while (true) {
               if (!var21.hasNext()) {
                  var10000 = null
                  break
               }

               val var23: Any = var21.next()
               if ((var23 as VehicleWeaponHudSystem).getSecondary() && !(var23 as VehicleWeaponHudSystem).getPrimary()) {
                  var10000 = (VehicleWeaponHudSnapshot)var23
                  break
               }
            }

            val var15: VehicleWeaponHudSystem = var10000 as VehicleWeaponHudSystem
            val var19: StringBuilder = StringBuilder()
            if (var15 != null) {
               var19.append("2 ").append(var15.getDisplayName().getString()).append("    ")
            }

            if (primary != null) {
               var19.append("1 ").append(primary.getDisplayName().getString())
            }

            val var29: java.lang.String = var19.toString()
            if (!StringsKt.isBlank(var29)) {
               val var20: Font = Minecraft.getInstance().font
               val var22: GroundHudLayout = GroundHudLayout(width, height, var10000.getSystems().size())
               val var25: java.lang.String = var20.plainSubstrByWidth(var29, RangesKt.coerceAtLeast(width - 148, 40))
               g.drawString(var20, var25, var22.getPanelRight() - var20.width(var25), var22.getFirstRowTop() - 35, -7347201, true)
            }
         }
      }
   }

   internal fun onScreen(point: Vec3, l: HelicopterWtHudLayout): Vec3? {
      val screen: Vec3 = VectorToolKt.worldToScreen(point)
      var var4: Double = screen.x
      if (!java.lang.Double.isInfinite(screen.x) && !java.lang.Double.isNaN(var4)) {
         var4 = screen.y
         if (!java.lang.Double.isInfinite(screen.y) && !java.lang.Double.isNaN(var4) && screen.z > 0.0) {
            if (!(screen.x < 0.0) && !(screen.y < 0.0) && !(screen.x > l.getWidth()) && !(screen.y > l.getHeight())) {
               return screen
            }

            return null
         }
      }

      return null
   }

   internal fun box(g: GuiGraphics, x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
      DisplayDraw.INSTANCE.line(g, x0, y0, x1, y0, w, color)
      DisplayDraw.INSTANCE.line(g, x0, y1, x1, y1, w, color)
      DisplayDraw.INSTANCE.line(g, x0, y0 - w / 2.0F, x0, y1 + w / 2.0F, w, color)
      DisplayDraw.INSTANCE.line(g, x1, y0 - w / 2.0F, x1, y1 + w / 2.0F, w, color)
   }
}
