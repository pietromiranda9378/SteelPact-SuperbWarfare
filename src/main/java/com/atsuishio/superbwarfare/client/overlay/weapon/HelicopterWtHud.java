package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight;
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera;
import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw;
import com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplayState;
import com.atsuishio.superbwarfare.client.overlay.GroundHudLayout;
import com.atsuishio.superbwarfare.client.overlay.IncomingMissileOverlay;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot;
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSystem;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HelicopterWtHud {
   @NotNull
   public static final HelicopterWtHud INSTANCE = new HelicopterWtHud();
   public static final int GREEN = -11731094;
   private static final int FAINT = 1431109482;
   private static final int NAME_COLOR = -7347201;
   public static final int RED = -49088;
   @NotNull
   public static final String ERR = "ERR";
   public static final double BORESIGHT_RANGE = 1000.0;
   public static final boolean ALTITUDE_ABOVE_GROUND = false;

   private HelicopterWtHud() {
   }

   @JvmStatic
   public static final boolean render(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle, @NotNull Player player, float partialTick, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      HelicopterWtSuite var10000 = HelicopterWtSuites.of(vehicle);
      if (var10000 == null) {
         return false;
      } else {
         HelicopterWtSuite suite = var10000;
         HelicopterWtViewData var13 = suite.wtViewData();
         if (var13 == null) {
            return false;
         } else {
            HelicopterWtViewData data = var13;
            Minecraft mc = Minecraft.getInstance();
            if (vehicle.isWreck() || player != mc.player || width < 32 || height < 32) {
               return false;
            } else if (!AircraftArmamentClient.sensorView(vehicle) && !AircraftTvClient.active()) {
               int seat = vehicle.getSeatIndex((Entity)player);
               boolean pilot = seat == 0;
               boolean gunner = data.isGunnerSeat(seat) && mc.options.getCameraType().isFirstPerson();
               if (!pilot && !gunner) {
                  return false;
               } else {
                  HelicopterWtHudLayout layout = new HelicopterWtHudLayout(width, height, mc.getWindow().getGuiScale());
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  if (pilot) {
                     INSTANCE.pilot(g, layout, suite, data, vehicle, player, partialTick);
                  } else {
                     INSTANCE.gunner(g, layout, data, vehicle, player, partialTick);
                  }

                  INSTANCE.weaponName$superbwarfare(g, vehicle, player, width, height);
                  g.flush();
                  return true;
               }
            } else {
               return false;
            }
         }
      }
   }

   private final void pilot(
      GuiGraphics g, HelicopterWtHudLayout l, HelicopterWtSuite suite, HelicopterWtViewData data, VehicleEntity vehicle, Player player, float partial
   ) {
      Minecraft mc = Minecraft.getInstance();
      Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
      Vec3 forward = Vec3.directionFromRotation(vehicle.getPitch(partial), vehicle.getResolvedChassisYaw(partial));
      Vec3 nose = HelicopterWtCamera.worldPoint(vehicle, partial, data.getNoseX(), data.getNoseY(), data.getNoseZ());
      Vec3 boresight = nose.add(forward.scale(1000.0));
      Intrinsics.checkNotNull(boresight);
      if (!this.numbers$superbwarfare(boresight)) {
         this.fault$superbwarfare(vehicle, "hardpoint marker", "boresight point " + boresight);
      } else {
         Vec3 var10000 = this.onScreen$superbwarfare(boresight, l);
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_HelicopterWtHud$pilot$1 = 0;
            INSTANCE.hardpoint$superbwarfare(g, l, (float)it.x, (float)it.y);
         }
      }

      Vec3 aim = HelicopterWtCamera.aimDirection(player, vehicle, partial);
      Vec3 aimPoint = camera.add(aim.scale(1000.0));
      Intrinsics.checkNotNull(aimPoint);
      if (!this.numbers$superbwarfare(aimPoint)) {
         this.fault$superbwarfare(vehicle, "aim circle", "aim point " + aimPoint);
      } else {
         Vec3 var22 = this.onScreen$superbwarfare(aimPoint, l);
         if (var22 != null) {
            Vec3 it = var22;
            int $i$a$_let_HelicopterWtHud$pilot$2 = 0;
            DisplayDraw.INSTANCE
               .disc(g, (float)it.x, (float)it.y, l.getAimRingRadius() + l.getStroke() / 2.0F, l.getAimRingRadius() - l.getStroke() / 2.0F, -11731094, 48);
         }
      }

      FixedWingGunSight var23 = FixedWingGunSight.INSTANCE;
      Intrinsics.checkNotNull(forward);
      FixedWingGunSight.Sight sight = var23.pilotBallisticSight(vehicle, player, partial, nose, forward);
      if (!this.numbers$superbwarfare(sight.getPoint())) {
         this.fault$superbwarfare(vehicle, "gun sight", "sight point " + sight.getPoint());
      } else {
         Vec3 var24 = this.onScreen$superbwarfare(sight.getPoint(), l);
         if (var24 != null) {
            Vec3 it = var24;
            int $i$a$_let_HelicopterWtHud$pilot$3 = 0;
            INSTANCE.crosshair$superbwarfare(g, l, (float)it.x, (float)it.y);
         }
      }

      this.arrow(g, l, vehicle, data, partial);
      this.ladder$superbwarfare(g, l, vehicle, partial);
      this.block$superbwarfare(g, l, this.blockLines(suite, vehicle, partial), IncomingMissileOverlay.INSTANCE.panelBottom(vehicle));
      if (HelicopterWtCamera.pilotView(player, vehicle) != HelicopterWtPilotView.CHASE) {
         this.headingTape$superbwarfare(g, l);
      }
   }

   private final List<Pair<String, String>> blockLines(HelicopterWtSuite suite, VehicleEntity vehicle, float partial) {
      double speed = Mth.lerp(partial, vehicle.getAbsoluteSpeedO(), vehicle.getAbsoluteSpeed()) * 72.0;
      ArrayList lines = new ArrayList(4);
      lines.add(TuplesKt.to("THR", this.thrust(vehicle, suite.wtThrottle())));
      lines.add(TuplesKt.to("RPM", this.readout$superbwarfare(vehicle, "rotor", suite.wtRotor() * 100.0, " %")));
      lines.add(TuplesKt.to("SPD", this.readout$superbwarfare(vehicle, "speed", speed, " km/h")));
      if (vehicle.getHoverMode()) {
         lines.add(TuplesKt.to("HOVER", "ON"));
      }

      return lines;
   }

   private final String thrust(VehicleEntity vehicle, double share) {
      if (Double.isInfinite(share) || Double.isNaN(share)) {
         this.fault$superbwarfare(vehicle, "thrust", String.valueOf(share));
         return "ERR";
      } else {
         return HelicopterWtHudLayout.Companion.collectivePercent(share) + " %";
      }
   }

   public final void fault$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String instrument, @NotNull String value) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(instrument, "instrument");
      Intrinsics.checkNotNullParameter(value, "value");
      HelicopterWtFaults.report(
         vehicle, "hud:" + instrument, "the HUD's " + instrument + " has no usable value (" + value + ")", "It shows ERR or stays off until the value is back"
      );
   }

   @NotNull
   public final String readout$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String instrument, double value, @NotNull String unit) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(instrument, "instrument");
      Intrinsics.checkNotNullParameter(unit, "unit");
      if (Double.isInfinite(value) || Double.isNaN(value)) {
         this.fault$superbwarfare(vehicle, instrument, String.valueOf(value));
         return "ERR";
      } else {
         return HelicopterWtHudLayout.Companion.whole(value) + unit;
      }
   }

   public final boolean numbers$superbwarfare(@NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      double var2 = point.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = point.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = point.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   public final void block$superbwarfare(@NotNull GuiGraphics g, @NotNull HelicopterWtHudLayout l, @NotNull List<Pair<String, String>> lines, int topInset) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(l, "l");
      Intrinsics.checkNotNullParameter(lines, "lines");
      Iterator var5 = lines.iterator();
      int var6 = 0;

      while (var5.hasNext()) {
         int index = var6++;
         Pair line = (Pair)var5.next();
         float y = l.blockLineY(index, topInset);
         DisplayDraw.INSTANCE.text(g, (String)line.getFirst(), l.getBlockLeft(), y, l.getTextScale(), -11731094, DisplayDraw.Align.LEFT);
         DisplayDraw.INSTANCE.text(g, (String)line.getSecond(), l.getBlockRight(), y, l.getTextScale(), -11731094, DisplayDraw.Align.RIGHT);
      }
   }

   public final void crosshair$superbwarfare(@NotNull GuiGraphics g, @NotNull HelicopterWtHudLayout l, float cx, float cy) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(l, "l");
      DisplayDraw.INSTANCE.line(g, cx - l.getCrosshairLineOuter(), cy, cx - l.getCrosshairLineInner(), cy, l.getStroke(), -11731094);
      DisplayDraw.INSTANCE.line(g, cx + l.getCrosshairLineInner(), cy, cx + l.getCrosshairLineOuter(), cy, l.getStroke(), -11731094);
      float half = l.getCrosshairSquare() / 2.0F;
      float thin = RangesKt.coerceAtMost(l.getStroke() * 0.75F, half * 0.66F);
      this.box$superbwarfare(g, cx - half, cy - half, cx + half, cy + half, thin, -11731094);
   }

   // $VF: synthetic method
   public static void crosshair$superbwarfare$default(
      HelicopterWtHud var0, GuiGraphics var1, HelicopterWtHudLayout var2, float var3, float var4, int var5, Object var6
   ) {
      if ((var5 & 4) != 0) {
         var3 = var2.getCenterX();
      }

      if ((var5 & 8) != 0) {
         var4 = var2.getCenterY();
      }

      var0.crosshair$superbwarfare(var1, var2, var3, var4);
   }

   public final void hardpoint$superbwarfare(@NotNull GuiGraphics g, @NotNull HelicopterWtHudLayout l, float x, float y) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(l, "l");
      float top = y - l.getHardpointHalfHeight();
      float bottom = y + l.getHardpointHalfHeight();
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfGap(), top, x - l.getHardpointHalfGap(), bottom, l.getStroke(), -11731094);
      DisplayDraw.INSTANCE.line(g, x + l.getHardpointHalfGap(), top, x + l.getHardpointHalfGap(), bottom, l.getStroke(), -11731094);
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfWidth(), top, x + l.getHardpointHalfWidth(), top, l.getStroke(), -11731094);
      DisplayDraw.INSTANCE.line(g, x - l.getHardpointHalfWidth(), bottom, x + l.getHardpointHalfWidth(), bottom, l.getStroke(), -11731094);
   }

   private final void arrow(GuiGraphics g, HelicopterWtHudLayout l, VehicleEntity vehicle, HelicopterWtViewData data, float partial) {
      double yaw = Math.toRadians(vehicle.getResolvedChassisYaw(partial));
      Vec3 motion = vehicle.getDeltaMovement();
      double forward = (motion.x * -Math.sin(yaw) + motion.z * Math.cos(yaw)) * 72.0;
      double right = (motion.x * -Math.cos(yaw) + motion.z * -Math.sin(yaw)) * 72.0;
      if (!Double.isInfinite(forward) && !Double.isNaN(forward) && !Double.isInfinite(right) && !Double.isNaN(right)) {
         HelicopterWtHudLayout.Arrow arrow = l.arrow(forward, right, data.getTopSpeedKmh());
         if (arrow.getVisible()) {
            float tipX = l.getCenterX() + arrow.getDx();
            float tipY = l.getCenterY() + arrow.getDy();
            DisplayDraw.INSTANCE.line(g, l.getCenterX(), l.getCenterY(), tipX, tipY, l.getStroke(), -11731094);
            float ux = arrow.getDx() / arrow.getLength();
            float uy = arrow.getDy() / arrow.getLength();
            float head = RangesKt.coerceAtMost(l.getArrowHead(), arrow.getLength());
            int[] var20 = new int[]{-1, 1};
            int[] var19 = var20;
            int var27 = 0;

            for (int var21 = var20.length; var27 < var21; var27++) {
               int side = var19[var27];
               double angle = Math.toRadians(150.0 * side);
               float hx = (float)(ux * Math.cos(angle) - uy * Math.sin(angle));
               float hy = (float)(ux * Math.sin(angle) + uy * Math.cos(angle));
               DisplayDraw.INSTANCE.line(g, tipX, tipY, tipX + hx * head, tipY + hy * head, l.getStroke(), -11731094);
            }
         }
      } else {
         this.fault$superbwarfare(vehicle, "velocity arrow", forward + ", " + right + " km/h");
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getCenterY() + l.getAimRingRadius() * 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER);
      }
   }

   public final void ladder$superbwarfare(@NotNull GuiGraphics g, @NotNull HelicopterWtHudLayout l, @NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(l, "l");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      FlightDisplayState state = FlightDisplayState.Companion.sample(vehicle, partial);
      Double vertical = state != null ? state.getVerticalSpeed() : null;
      Double altitude = state != null ? state.getAltitude() : null;

      for (int index = 0; index < 17; index++) {
         float y = l.ladderTickY(index);
         float length = l.ladderTickLong(index) ? l.getLadderLongTick() : l.getLadderShortTick();
         DisplayDraw.INSTANCE.line(g, l.getLadderX() - length, y, l.getLadderX(), y, l.getStroke(), -11731094);
      }

      float c;
      label62: {
         float tip = l.getLadderX() + l.getStroke() * 2.0F;
         c = l.getLadderCaret();
         if (vertical != null) {
            double var18 = vertical;
            if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
               float caretY = l.ladderCaretY(vertical);
               DisplayDraw.INSTANCE.line(g, tip, caretY, tip + c * 1.6F, caretY - c * 0.6F, l.getStroke(), -11731094);
               DisplayDraw.INSTANCE.line(g, tip, caretY, tip + c * 1.6F, caretY + c * 0.6F, l.getStroke(), -11731094);
               DisplayDraw.INSTANCE.line(g, tip + c * 1.6F, caretY - c * 0.6F, tip + c * 1.6F, caretY + c * 0.6F, l.getStroke(), -11731094);
               double shown = Math.abs(vertical) < 0.05 ? 0.0 : vertical;
               DisplayDraw var10000 = DisplayDraw.INSTANCE;
               Locale var13 = Locale.ROOT;
               String var14 = "%.1f m/s";
               Object[] var15 = new Object[]{shown};
               String var10002 = String.format(var13, var14, Arrays.copyOf(var15, var15.length));
               Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
               var10000.text(g, var10002, tip + c * 3.2F, caretY, l.getTextScale(), -11731094, DisplayDraw.Align.LEFT);
               break label62;
            }
         }

         this.fault$superbwarfare(vehicle, "climb readout", String.valueOf(vertical));
         DisplayDraw.INSTANCE.text(g, "ERR", tip + c * 3.2F, l.getCenterY(), l.getTextScale(), -49088, DisplayDraw.Align.LEFT);
      }

      float altitudeX = l.getLadderX() - l.getLadderLongTick() - c;
      if (altitude != null) {
         double var21 = altitude;
         if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
            DisplayDraw.INSTANCE
               .text(g, HelicopterWtHudLayout.Companion.whole(altitude) + " m", altitudeX, l.getCenterY(), l.getTextScale(), -11731094, DisplayDraw.Align.RIGHT);
            return;
         }
      }

      this.fault$superbwarfare(vehicle, "altitude readout", String.valueOf(altitude));
      DisplayDraw.INSTANCE.text(g, "ERR", altitudeX, l.getCenterY(), l.getTextScale(), -49088, DisplayDraw.Align.RIGHT);
   }

   public final void headingTape$superbwarfare(@NotNull GuiGraphics g, @NotNull HelicopterWtHudLayout l) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(l, "l");
      double yaw = Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
      double view = Mth.positiveModulo(yaw + 180.0, 360.0);
      int first = (int)Math.floor((view - l.getTapeHalfSpanDegrees()) / 2.5);
      int last = (int)Math.ceil((view + l.getTapeHalfSpanDegrees()) / 2.5);
      float tickTop = l.getTapeY() + l.getTextScale() * 6.0F;
      int step = first;
      if (first <= last) {
         while (true) {
            Float var10000 = l.tapeX(step * 2.5, view);
            if (var10000 != null) {
               float c = var10000;
               boolean major = Math.floorMod(step, 2) == 0;
               DisplayDraw.INSTANCE.line(g, c, tickTop, c, tickTop + (major ? l.getTapeLongTick() : l.getTapeShortTick()), l.getStroke(), -11731094);
               if (major) {
                  DisplayDraw.INSTANCE
                     .text(
                        g, HelicopterWtHudLayout.Companion.headingLabel(step / 2 * 5), c, l.getTapeY(), l.getTextScale(), -11731094, DisplayDraw.Align.CENTER
                     );
               }
            }

            if (step == last) {
               break;
            }

            step++;
         }
      }

      float caretTop = tickTop + l.getTapeLongTick() + l.getStroke() * 2.0F;
      float c = l.getTapeShortTick();
      DisplayDraw.INSTANCE.line(g, l.getCenterX(), caretTop, l.getCenterX() - c * 0.6F, caretTop + c, l.getStroke(), -11731094);
      DisplayDraw.INSTANCE.line(g, l.getCenterX(), caretTop, l.getCenterX() + c * 0.6F, caretTop + c, l.getStroke(), -11731094);
   }

   private final void gunner(GuiGraphics g, HelicopterWtHudLayout l, HelicopterWtViewData data, VehicleEntity vehicle, Player player, float partial) {
      this.box$superbwarfare(
         g, l.getCenterX() - l.getFrameHalfWidth(), l.getFrameTop(), l.getCenterX() + l.getFrameHalfWidth(), l.getFrameBottom(), l.getStroke(), -11731094
      );
      this.headingTape$superbwarfare(g, l);
      this.sight(g, l);
      this.ladder$superbwarfare(g, l, vehicle, partial);
      float lookYaw = player.getViewYRot(partial);
      float lookPitch = player.getViewXRot(partial);
      float bodyYaw = vehicle.getResolvedChassisYaw(partial);
      float bodyPitch = vehicle.getPitch(partial);
      float bodyRoll = vehicle.getRoll(partial);
      String bad = HelicopterWtGunnerLimits.invalid(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll);
      if (bad != null) {
         this.fault$superbwarfare(vehicle, "sight-position box", bad + " is not a number");
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getBoxTop() + l.getBoxHeight() / 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER);
      } else {
         HelicopterWtGunnerLimits.Relative look = HelicopterWtGunnerLimits.relative(lookYaw, lookPitch, bodyYaw, bodyPitch, bodyRoll);
         this.sightBox(g, l, look.getYaw(), look.getPitch(), data);
      }
   }

   private final void sight(GuiGraphics g, HelicopterWtHudLayout l) {
      float cx = l.getCenterX();
      float cy = l.getCenterY();
      float inner = l.getSightGap();
      float outer = l.getSightGap() + l.getSightArm();
      float cap = l.getSightGap() * 0.45F;
      int[] var9 = new int[]{-1, 1};
      int[] var8 = var9;
      int var17 = 0;

      for (int var10 = var9.length; var17 < var10; var17++) {
         int sign = var8[var17];
         DisplayDraw.INSTANCE.line(g, cx + sign * inner, cy, cx + sign * outer, cy, l.getStroke(), -11731094);
         DisplayDraw.INSTANCE.line(g, cx + sign * inner, cy - cap, cx + sign * inner, cy + cap, l.getStroke(), -11731094);
         DisplayDraw.INSTANCE.line(g, cx, cy + sign * inner, cx, cy + sign * outer, l.getStroke(), -11731094);
         DisplayDraw.INSTANCE.line(g, cx - cap, cy + sign * inner, cx + cap, cy + sign * inner, l.getStroke(), -11731094);
         DisplayDraw.INSTANCE.line(g, cx, cy + sign * l.getSightOuterStart(), cx, cy + sign * l.getSightOuterEnd(), l.getStroke(), -11731094);
         int[] var13 = new int[]{-1, 1};
         int[] var12 = var13;
         int var18 = 0;

         for (int var14 = var13.length; var18 < var14; var18++) {
            int other = var12[var18];
            float d = 0.70710677F;
            DisplayDraw.INSTANCE
               .line(
                  g,
                  cx + sign * d * l.getSightDiagonalStart(),
                  cy + other * d * l.getSightDiagonalStart(),
                  cx + sign * d * l.getSightDiagonalEnd(),
                  cy + other * d * l.getSightDiagonalEnd(),
                  l.getStroke(),
                  1431109482
               );
         }
      }
   }

   private final void sightBox(GuiGraphics g, HelicopterWtHudLayout l, double yaw, double pitch, HelicopterWtViewData data) {
      float left = l.getCenterX() - l.getBoxHalfWidth();
      float right = l.getCenterX() + l.getBoxHalfWidth();
      float top = l.getBoxTop();
      float bottom = l.getBoxTop() + l.getBoxHeight();
      float c = l.getBoxCorner();
      Pair[] mark = new Pair[]{TuplesKt.to(left, 1.0F), TuplesKt.to(right, -1.0F)};
      Pair[] station = mark;
      int var26 = 0;

      for (int tick = mark.length; var26 < tick; var26++) {
         Pair var16 = station[var26];
         float x = ((Number)var16.component1()).floatValue();
         float dx = ((Number)var16.component2()).floatValue();
         Pair[] var20 = new Pair[]{TuplesKt.to(top, 1.0F), TuplesKt.to(bottom, -1.0F)};
         Pair[] var19 = var20;
         int var31 = 0;

         for (int var21 = var20.length; var31 < var21; var31++) {
            Pair var22 = var19[var31];
            float y = ((Number)var22.component1()).floatValue();
            float dy = ((Number)var22.component2()).floatValue();
            DisplayDraw.INSTANCE.line(g, x, y, x + dx * c, y, l.getStroke(), -11731094);
            DisplayDraw.INSTANCE.line(g, x, y, x, y + dy * c, l.getStroke(), -11731094);
         }
      }

      HelicopterWtGunnerView var10000 = data.getGunner();
      if (var10000 == null) {
         int $i$a$_requireNotNull_HelicopterWtHud$sightBox$station$1 = 0;
         String var30 = "Helicopter suite: a gunner HUD on a type without a gunner";
         throw new IllegalArgumentException(var30.toString());
      } else {
         HelicopterWtGunnerView stationx = var10000;
         HelicopterWtHudLayout.Point markx = l.boxMark(yaw, pitch, stationx.getYawLimit(), stationx.getPitchUp(), stationx.getPitchDown());
         this.box$superbwarfare(
            g,
            markx.getX() - l.getBoxMarkHalfWidth(),
            markx.getY() - l.getBoxMarkHalfHeight(),
            markx.getX() + l.getBoxMarkHalfWidth(),
            markx.getY() + l.getBoxMarkHalfHeight(),
            l.getStroke(),
            -11731094
         );
         float tick = l.getBoxMarkHalfHeight() * 0.55F;
         DisplayDraw.INSTANCE.line(g, markx.getX() - tick, markx.getY(), markx.getX() + tick, markx.getY(), l.getStroke(), -11731094);
         DisplayDraw.INSTANCE.line(g, markx.getX(), markx.getY() - tick, markx.getX(), markx.getY() + tick, l.getStroke(), -11731094);
      }
   }

   public final void weaponName$superbwarfare(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle, @NotNull Player player, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      VehicleWeaponHudSnapshot var10000 = VehicleWeaponHudSnapshot.Companion.capture(vehicle, player);
      if (var10000 != null) {
         VehicleWeaponHudSnapshot snapshot = var10000;
         if (!snapshot.getSystems().isEmpty()) {
            Iterable $this$firstOrNull$iv = snapshot.getSystems();
            int $i$f$firstOrNull = 0;
            Iterator font = $this$firstOrNull$iv.iterator();

            while (true) {
               if (font.hasNext()) {
                  Object element$iv = font.next();
                  VehicleWeaponHudSystem it = (VehicleWeaponHudSystem)element$iv;
                  int $i$a$_firstOrNull_HelicopterWtHud$weaponName$primary$1 = 0;
                  if (!it.getPrimary()) {
                     continue;
                  }

                  var10000 = (VehicleWeaponHudSnapshot)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            VehicleWeaponHudSystem primary = (VehicleWeaponHudSystem)var10000;
            Iterable $this$firstOrNull$ivx = snapshot.getSystems();
            int $i$f$firstOrNullx = 0;
            Iterator var21 = $this$firstOrNull$ivx.iterator();

            while (true) {
               if (!var21.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = var21.next();
               VehicleWeaponHudSystem it = (VehicleWeaponHudSystem)element$iv;
               int $i$a$_firstOrNull_HelicopterWtHud$weaponName$secondary$1 = 0;
               if (it.getSecondary() && !it.getPrimary()) {
                  var10000 = (VehicleWeaponHudSnapshot)element$iv;
                  break;
               }
            }

            VehicleWeaponHudSystem secondary = (VehicleWeaponHudSystem)var10000;
            StringBuilder var19 = new StringBuilder();
            int $i$a$_buildString_HelicopterWtHud$weaponName$text$1 = 0;
            if (secondary != null) {
               var19.append("2 ").append(secondary.getDisplayName().getString()).append("    ");
            }

            if (primary != null) {
               var19.append("1 ").append(primary.getDisplayName().getString());
            }

            String var29 = var19.toString();
            Intrinsics.checkNotNullExpressionValue(var29, "toString(...)");
            String text = var29;
            if (!StringsKt.isBlank(text)) {
               Font fontx = Minecraft.getInstance().font;
               GroundHudLayout layout = new GroundHudLayout(width, height, snapshot.getSystems().size());
               String shown = fontx.plainSubstrByWidth(text, RangesKt.coerceAtLeast(width - 148, 40));
               g.drawString(fontx, shown, layout.getPanelRight() - fontx.width(shown), layout.getFirstRowTop() - 35, -7347201, true);
            }
         }
      }
   }

   @Nullable
   public final Vec3 onScreen$superbwarfare(@NotNull Vec3 point, @NotNull HelicopterWtHudLayout l) {
      Intrinsics.checkNotNullParameter(point, "point");
      Intrinsics.checkNotNullParameter(l, "l");
      Vec3 screen = VectorToolKt.worldToScreen(point);
      double var4 = screen.x;
      if (!Double.isInfinite(var4) && !Double.isNaN(var4)) {
         var4 = screen.y;
         if (!Double.isInfinite(var4) && !Double.isNaN(var4) && screen.z > 0.0) {
            if (!(screen.x < 0.0) && !(screen.y < 0.0) && !(screen.x > l.getWidth()) && !(screen.y > l.getHeight())) {
               return screen;
            }

            return null;
         }
      }

      return null;
   }

   public final void box$superbwarfare(@NotNull GuiGraphics g, float x0, float y0, float x1, float y1, float w, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      DisplayDraw.INSTANCE.line(g, x0, y0, x1, y0, w, color);
      DisplayDraw.INSTANCE.line(g, x0, y1, x1, y1, w, color);
      DisplayDraw.INSTANCE.line(g, x0, y0 - w / 2.0F, x0, y1 + w / 2.0F, w, color);
      DisplayDraw.INSTANCE.line(g, x1, y0 - w / 2.0F, x1, y1 + w / 2.0F, w, color);
   }
}
