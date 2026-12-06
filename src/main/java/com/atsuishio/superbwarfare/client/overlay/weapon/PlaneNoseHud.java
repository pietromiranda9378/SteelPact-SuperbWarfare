package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView;
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight;
import com.atsuishio.superbwarfare.client.camera.FixedWingNoseCamera;
import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw;
import com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplayState;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class PlaneNoseHud {
   @NotNull
   public static final PlaneNoseHud INSTANCE = new PlaneNoseHud();
   private static final float FPM_RING_SHARE = 0.55F;

   private PlaneNoseHud() {
   }

   @JvmStatic
   public static final boolean render(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle, @NotNull Player player, float partialTick, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Minecraft mc = Minecraft.getInstance();
      if (vehicle.isFixedWingFlightVehicle() && !vehicle.isWreck() && player == mc.player && width >= 32 && height >= 32) {
         if (FixedWingNoseCamera.pilotView(player, vehicle) != HelicopterWtPilotView.NOSE) {
            return false;
         } else if (!AircraftArmamentClient.sensorView(vehicle) && !AircraftTvClient.active()) {
            HelicopterWtHudLayout l = new HelicopterWtHudLayout(width, height, mc.getWindow().getGuiScale());
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
            double range = 1000.0;
            Vec3 forward = Vec3.directionFromRotation(vehicle.getPitch(partialTick), vehicle.getResolvedChassisYaw(partialTick));
            Vec3 boresight = camera.add(forward.scale(range));
            HelicopterWtHud var10000 = HelicopterWtHud.INSTANCE;
            Intrinsics.checkNotNull(boresight);
            if (!var10000.numbers$superbwarfare(boresight)) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "boresight", "point " + boresight);
            } else {
               Vec3 var23 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(boresight, l);
               if (var23 != null) {
                  Vec3 it = var23;
                  int $i$a$_let_PlaneNoseHud$render$1 = 0;
                  HelicopterWtHud.INSTANCE.hardpoint$superbwarfare(g, l, (float)it.x, (float)it.y);
               }
            }

            FixedWingPilotIntentClientStream.View view = FixedWingPilotIntentClient.activeView(player);
            if (view == null) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "aim circle", "no mouse aim for this frame");
            } else {
               Vec3 aimPoint = camera.add(new Vec3(view.getDirectionX(), view.getDirectionY(), view.getDirectionZ()).normalize().scale(range));
               var10000 = HelicopterWtHud.INSTANCE;
               Intrinsics.checkNotNull(aimPoint);
               if (!var10000.numbers$superbwarfare(aimPoint)) {
                  HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "aim circle", "aim point " + aimPoint);
               } else {
                  Vec3 var25 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(aimPoint, l);
                  if (var25 != null) {
                     Vec3 it = var25;
                     int $i$a$_let_PlaneNoseHud$render$2 = 0;
                     DisplayDraw.INSTANCE
                        .disc(
                           g, (float)it.x, (float)it.y, l.getAimRingRadius() + l.getStroke() / 2.0F, l.getAimRingRadius() - l.getStroke() / 2.0F, -11731094, 48
                        );
                  }
               }
            }

            FixedWingGunSight var26 = FixedWingGunSight.INSTANCE;
            Intrinsics.checkNotNull(camera);
            Intrinsics.checkNotNull(forward);
            FixedWingGunSight.Sight sight = var26.pilotBallisticSight(vehicle, player, partialTick, camera, forward);
            if (!HelicopterWtHud.INSTANCE.numbers$superbwarfare(sight.getPoint())) {
               HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "gun sight", "point " + sight.getPoint());
            } else {
               Vec3 var27 = HelicopterWtHud.INSTANCE.onScreen$superbwarfare(sight.getPoint(), l);
               if (var27 != null) {
                  Vec3 it = var27;
                  int $i$a$_let_PlaneNoseHud$render$3 = 0;
                  HelicopterWtHud.INSTANCE.crosshair$superbwarfare(g, l, (float)it.x, (float)it.y);
               }
            }

            FlightDisplayState state = FlightDisplayState.Companion.sample(vehicle, partialTick);
            INSTANCE.flightPath(g, l, vehicle, camera, range);
            HelicopterWtHud.INSTANCE.ladder$superbwarfare(g, l, vehicle, partialTick);
            HelicopterWtHud.INSTANCE.block$superbwarfare(g, l, INSTANCE.blockLines(vehicle, state), 0);
            HelicopterWtHud.INSTANCE.headingTape$superbwarfare(g, l);
            HelicopterWtHud.INSTANCE.weaponName$superbwarfare(g, vehicle, player, width, height);
            g.flush();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private final void flightPath(GuiGraphics g, HelicopterWtHudLayout l, VehicleEntity vehicle, Vec3 camera, double range) {
      Vec3 motion = vehicle.getDeltaMovement();
      HelicopterWtHud var10000 = HelicopterWtHud.INSTANCE;
      Intrinsics.checkNotNull(motion);
      if (!var10000.numbers$superbwarfare(motion)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "flight path marker", "motion " + motion);
         DisplayDraw.INSTANCE.text(g, "ERR", l.getCenterX(), l.getCenterY() + l.getAimRingRadius() * 2.0F, l.getTextScale(), -49088, DisplayDraw.Align.CENTER);
      } else if (!(motion.lengthSqr() < 1.0E-6)) {
         Vec3 point = camera.add(motion.normalize().scale(range));
         var10000 = HelicopterWtHud.INSTANCE;
         Intrinsics.checkNotNull(point);
         Vec3 var14 = var10000.onScreen$superbwarfare(point, l);
         if (var14 != null) {
            Vec3 screen = var14;
            float x = (float)screen.x;
            float y = (float)screen.y;
            float r = l.getAimRingRadius() * 0.55F;
            DisplayDraw.INSTANCE.disc(g, x, y, r + l.getStroke() / 2.0F, r - l.getStroke() / 2.0F, -11731094, 32);
            DisplayDraw.INSTANCE.line(g, x - r * 2.6F, y, x - r, y, l.getStroke(), -11731094);
            DisplayDraw.INSTANCE.line(g, x + r, y, x + r * 2.6F, y, l.getStroke(), -11731094);
            DisplayDraw.INSTANCE.line(g, x, y - r, x, y - r * 2.0F, l.getStroke(), -11731094);
         }
      }
   }

   private final List<Pair<String, String>> blockLines(VehicleEntity vehicle, FlightDisplayState state) {
      if (state == null) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "flight block", "no flight state for this frame");
         return CollectionsKt.listOf(TuplesKt.to("SPD", "ERR"));
      } else {
         ArrayList lines;
         Collection var4;
         String var37;
         String var10000;
         label89: {
            lines = new ArrayList(7);
            var4 = lines;
            var10000 = "THR";
            Double var10001 = state.getThrottle();
            if (var10001 != null) {
               double var7 = var10001.doubleValue();
               String var13 = "THR";
               int $i$a$_let_PlaneNoseHud$blockLines$1 = 0;
               var37 = HelicopterWtHud.INSTANCE.readout$superbwarfare(vehicle, "throttle", var7 * 100.0, " %");
               var10000 = var13;
               if (var37 != null) {
                  break label89;
               }
            }

            var37 = this.missing(vehicle, "throttle");
         }

         label84: {
            var4.add(TuplesKt.to(var10000, var37));
            lines.add(TuplesKt.to("SPD", HelicopterWtHud.INSTANCE.readout$superbwarfare(vehicle, "speed", state.getSpeedKmh(), " km/h")));
            var4 = lines;
            var10000 = "M";
            Double var38 = state.getMach();
            if (var38 != null) {
               double var18 = var38.doubleValue();
               String var27 = "M";
               int $i$a$_let_PlaneNoseHud$blockLines$2 = 0;
               var37 = INSTANCE.mach(vehicle, var18);
               var10000 = var27;
               if (var37 != null) {
                  break label84;
               }
            }

            var37 = this.missing(vehicle, "Mach");
         }

         label79: {
            var4.add(TuplesKt.to(var10000, var37));
            var4 = lines;
            var10000 = "G";
            Double var40 = state.getLiftG();
            if (var40 != null) {
               double var19 = var40.doubleValue();
               String var28 = "G";
               int $i$a$_let_PlaneNoseHud$blockLines$3 = 0;
               var37 = INSTANCE.decimal(vehicle, "G", var19);
               var10000 = var28;
               if (var37 != null) {
                  break label79;
               }
            }

            var37 = this.missing(vehicle, "G");
         }

         label74: {
            var4.add(TuplesKt.to(var10000, var37));
            var4 = lines;
            var10000 = "AOA";
            Double var42 = state.getAngleOfAttack();
            if (var42 != null) {
               double var20 = var42.doubleValue();
               String var29 = "AOA";
               int $i$a$_let_PlaneNoseHud$blockLines$4 = 0;
               var37 = INSTANCE.decimal(vehicle, "angle of attack", var20) + " deg";
               var10000 = var29;
               if (var37 != null) {
                  break label74;
               }
            }

            var37 = "--";
         }

         var4.add(TuplesKt.to(var10000, var37));
         Double var33 = state.getGear();
         if (var33 != null) {
            double it = var33.doubleValue();
            int $i$a$_let_PlaneNoseHud$blockLines$5 = 0;
            lines.add(TuplesKt.to("GEAR", it > 0.99 ? "DOWN" : (it < 0.01 ? "UP" : "MOVING")));
         }

         Double var34 = state.getWingSweep();
         if (var34 != null) {
            String status;
            label58: {
               double sweep = var34.doubleValue();
               int $i$a$_let_PlaneNoseHud$blockLines$6 = 0;
               status = sweep >= 0.99 && state.getWingSweepSwept() ? "SWEPT" : (sweep <= 0.01 && !state.getWingSweepSwept() ? "EXT" : "MOVING");
               Double var35 = state.getWingSweepDegrees();
               if (var35 != null) {
                  double it = var35.doubleValue();
                  int $i$a$_let_PlaneNoseHud$blockLines$6$deg$1 = 0;
                  var10000 = (int)Math.rint(it) + "°";
                  if (var10000 != null) {
                     break label58;
                  }
               }

               var10000 = "";
            }

            String deg = var10000;
            lines.add(TuplesKt.to("SWEEP", deg.length() > 0 ? status + " " + deg : status));
         }

         return lines;
      }
   }

   private final String missing(VehicleEntity vehicle, String instrument) {
      HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, instrument, "the flight state carries none");
      return "ERR";
   }

   private final String mach(VehicleEntity vehicle, double value) {
      if (Double.isInfinite(value) || Double.isNaN(value)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, "Mach", String.valueOf(value));
         return "ERR";
      } else {
         Locale var5 = Locale.ROOT;
         String var6 = "%.2f";
         Object[] var7 = new Object[]{value};
         String var10000 = String.format(var5, var6, Arrays.copyOf(var7, var7.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         return var10000;
      }
   }

   private final String decimal(VehicleEntity vehicle, String instrument, double value) {
      if (Double.isInfinite(value) || Double.isNaN(value)) {
         HelicopterWtHud.INSTANCE.fault$superbwarfare(vehicle, instrument, String.valueOf(value));
         return "ERR";
      } else {
         Locale var6 = Locale.ROOT;
         String var7 = "%.1f";
         Object[] var8 = new Object[]{value};
         String var10000 = String.format(var6, var7, Arrays.copyOf(var8, var8.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         return var10000;
      }
   }
}
