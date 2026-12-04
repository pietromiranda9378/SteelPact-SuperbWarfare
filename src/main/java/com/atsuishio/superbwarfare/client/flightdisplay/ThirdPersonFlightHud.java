package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class ThirdPersonFlightHud {
   @NotNull
   public static final ThirdPersonFlightHud INSTANCE = new ThirdPersonFlightHud();

   private ThirdPersonFlightHud() {
   }

   @JvmStatic
   public static final boolean render(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle, float partialTick, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Minecraft mc = Minecraft.getInstance();
      if (!BvpSettingsConfig.hudStatic()
         && !mc.options.getCameraType().isFirstPerson()
         && !mc.options.hideGui
         && mc.screen == null
         && !vehicle.isWreck()
         && FlightDisplayState.Companion.crewSeat(vehicle) >= 0
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()
         && (vehicle.isFixedWingFlightVehicle() || vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER)) {
         FlightDisplayState var10000 = FlightDisplayState.Companion.sample(vehicle, partialTick);
         if (var10000 == null) {
            return false;
         } else {
            FlightDisplayState state = var10000;
            double[] var38 = state.getPose();
            if (var38 == null) {
               return false;
            } else {
               double[] pose = var38;
               Quaterniond orientation = FlightDisplayState.Companion.orientation(pose[0], pose[1], pose[2]);
               Vector3d forward = orientation.transform(new Vector3d(0.0, 0.0, 1.0));
               Vector3d up = orientation.transform(new Vector3d(0.0, 1.0, 0.0));
               Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
               Intrinsics.checkNotNull(forward);
               Vec3 nose = render$project(camera, forward);
               double oneDegree = Math.toRadians(1.0);
               Vector3d var10001 = new Vector3d((Vector3dc)forward)
                  .mul(Math.cos(oneDegree))
                  .add((Vector3dc)new Vector3d((Vector3dc)up).mul(Math.sin(oneDegree)));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               Vec3 adjacent = render$project(camera, var10001);
               Vector3d right = orientation.transform(new Vector3d(-1.0, 0.0, 0.0));
               var10001 = new Vector3d((Vector3dc)forward).mul(Math.cos(oneDegree)).add((Vector3dc)new Vector3d((Vector3dc)right).mul(Math.sin(oneDegree)));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               Vec3 rightAdjacent = render$project(camera, var10001);
               Double var39 = ThirdPersonHudAttitude.INSTANCE.bankDegrees(nose.x, nose.y, nose.z, rightAdjacent.x, rightAdjacent.y, rightAdjacent.z);
               if (var39 == null) {
                  return false;
               } else {
                  double screenBank = var39;
                  ThirdPersonHudProjection.Placement var40 = ThirdPersonHudProjection.INSTANCE
                     .fit(width, height, nose.x, nose.y, nose.z, adjacent.x, adjacent.y, adjacent.z);
                  if (var40 == null) {
                     return false;
                  } else {
                     ThirdPersonHudProjection.Placement placement = var40;
                     HudPainter.Alerts alerts = new HudPainter.Alerts(vehicle.getAircraftThreatLevel() > 0, (vehicle.getIncomingMissileWarning() & 1) != 0);
                     float paintWidth = 512.0F;
                     float paintHeight = 368.0F;
                     Double frame = mc.getWindow().getGuiScale();
                     double it = frame.doubleValue();
                     int $i$a$-takeIf-ThirdPersonFlightHud$render$guiScale$1 = 0;
                     Double var41 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? frame : null;
                     double guiScale = var41 != null ? var41 : 1.0;
                     HudPainter.StrokeStyle stroke = new HudPainter.StrokeStyle(
                        0.0F, (float)(2.0 / (guiScale * placement.getScale())), 0.0F, 1.0F / placement.getScale(), 0.5F, 4, null
                     );
                     HudPainter.Frame framex = new HudPainter.Frame(
                        placement.getTexelsPerDegree(),
                        paintWidth / 2,
                        paintHeight / 2,
                        24.0F,
                        24.0F,
                        paintWidth - 24.0F,
                        paintHeight - 24.0F,
                        stroke,
                        screenBank
                     );
                     int clipTop = RangesKt.coerceAtLeast((int)((float)Math.floor(placement.getTop())), 0);
                     int clipBottom = RangesKt.coerceAtMost(
                        (int)((float)Math.ceil(placement.getTop() + placement.getHeight())), ThirdPersonHudProjection.INSTANCE.clipBottom(height)
                     );
                     if (clipBottom <= clipTop) {
                        return false;
                     } else {
                        g.flush();
                        g.enableScissor(
                           RangesKt.coerceAtLeast((int)((float)Math.floor(placement.getLeft())), 0),
                           clipTop,
                           RangesKt.coerceAtMost((int)((float)Math.ceil(placement.getLeft() + placement.getWidth())), width),
                           clipBottom
                        );
                        g.pose().pushPose();

                        try {
                           g.pose().translate(placement.getLeft(), placement.getTop(), 0.0F);
                           float scale = placement.getScale();
                           g.pose().scale(scale, scale, 1.0F);
                           HudPainter.INSTANCE.paint(g, state, framex, alerts, 5046122, false);
                           g.flush();
                        } finally {
                           g.pose().popPose();
                           g.disableScissor();
                        }

                        return true;
                     }
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private static final Vec3 render$project(Vec3 camera, Vector3d direction) {
      Vec3 var10000 = camera.add(direction.x * 1000, direction.y * 1000, direction.z * 1000);
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return VectorToolKt.worldToScreen(var10000);
   }
}
