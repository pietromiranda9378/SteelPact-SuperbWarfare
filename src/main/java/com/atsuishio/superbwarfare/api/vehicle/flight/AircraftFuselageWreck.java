package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftFuselageWreck {
   @NotNull
   public static final AircraftFuselageWreck INSTANCE = new AircraftFuselageWreck();
   public static final int LIFETIME_TICKS = 400;

   private AircraftFuselageWreck() {
   }

   @NotNull
   public final Vec3 bounce$superbwarfare(@NotNull Vec3 incoming, int completed) {
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      return completed == 0 ? WreckDebrisPhysics.INSTANCE.deflect(incoming, new Vec3(0.0, 1.0, 0.0)) : new Vec3(incoming.x, 0.0, incoming.z);
   }

   @JvmStatic
   public static final boolean fragmented(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
      if (var10000 != null) {
         List var1 = var10000.getWreckSections();
         if (var1 != null) {
            return var1.size() == 4;
         }
      }

      return false;
   }

   public final void contact(@NotNull VehicleEntity vehicle, @NotNull Vec3 incoming, boolean below) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      if (!vehicle.level().isClientSide && vehicle.isWreck() && fragmented(vehicle)) {
         long now = vehicle.level().getGameTime();
         boolean first = vehicle.getAircraftWreckImpactTime() < 0L;
         boolean firstGround = !first && below && vehicle.getAircraftLastWreckBounce$superbwarfare() == Long.MIN_VALUE;
         if (firstGround) {
            vehicle.setAircraftWreckImpactTime(now);
            AircraftWreckBreakup.recordMomentum(vehicle, incoming);
         }

         if (!first && AircraftWreckBreakup.mask(vehicle) != 3 && AircraftDamageSections.segmented(vehicle)) {
            AircraftWreckBreakup.INSTANCE.detach(vehicle, 3, incoming);
            AircraftDamageSections.onCrash(vehicle);
         }

         if (first) {
            vehicle.setAircraftWreckImpactTime(now);
            AircraftWreckBreakup.recordMomentum(vehicle, incoming);
            AircraftWreckBreakup.INSTANCE.detach(vehicle, 3, incoming);
            AircraftDamageSections.onCrash(vehicle);
         }

         if (first
            || firstGround
            || below
               && !(incoming.y >= -0.02)
               && (vehicle.getAircraftLastWreckBounce$superbwarfare() == Long.MIN_VALUE || now - vehicle.getAircraftLastWreckBounce$superbwarfare() >= 2L)) {
            if (below) {
               vehicle.setDeltaMovement(this.bounce$superbwarfare(incoming, vehicle.getAircraftWreckBounces$superbwarfare()));
               vehicle.setAircraftWreckBounces$superbwarfare(RangesKt.coerceAtMost(vehicle.getAircraftWreckBounces$superbwarfare() + 1, 3));
               vehicle.setAircraftLastWreckBounce$superbwarfare(now);
            }
         }
      }
   }

   @NotNull
   public final Vec3 hullMotion$superbwarfare(@NotNull Vec3 previous, boolean resting, boolean inFluid, double gravity) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      Vec3 var10000;
      if (inFluid) {
         var10000 = previous.scale(0.92).add(0.0, -gravity, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      } else if (resting) {
         WreckDebrisPhysics var9 = WreckDebrisPhysics.INSTANCE;
         Vec3 var10001 = previous.scale(0.998);
         Intrinsics.checkNotNullExpressionValue(var10001, "scale(...)");
         Vec3 it = var9.slide(var10001, 0.55, gravity);
         int $i$a$_let_AircraftFuselageWreck$hullMotion$1 = 0;
         Vec3 var6 = it.horizontalDistanceSqr() < 2.5E-5 ? new Vec3(0.0, -gravity, 0.0) : it.add(0.0, -gravity, 0.0);
         Intrinsics.checkNotNullExpressionValue(var6, "let(...)");
         var10000 = var6;
      } else {
         var10000 = previous.scale(0.998).add(0.0, -gravity, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      }

      return var10000;
   }

   @Nullable
   public final VehicleFlightTickResult step$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull VehicleFlightInputContext input, double gravity) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(input, "input");
      if (vehicle.getAircraftWreckImpactTime() < 0L) {
         return null;
      } else {
         Vec3 var15 = null;
         boolean resting;
         Vec3 motion;
         int sign;
         AircraftTerrainBox var13;
         label56: {
            resting = vehicle.onGround() && !input.getInFluid();
            motion = this.hullMotion$superbwarfare(input.getPreviousMotion(), resting, input.getInFluid(), gravity);
            sign = (vehicle.getUUID().getLeastSignificantBits() & 1L) == 0L ? 1 : -1;
            AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
            if (var10000 != null) {
               List var12 = var10000.getWreckSections();
               if (var12 != null) {
                  var13 = (AircraftTerrainBox)CollectionsKt.getOrNull(var12, 1);
                  break label56;
               }
            }

            var13 = null;
         }

         label51: {
            AircraftTerrainBox section = var13;
            if (section != null) {
               Vec3 var14 = section.getMaximum();
               if (var14 != null) {
                  var15 = var14.subtract(section.getMinimum());
                  break label51;
               }
            }

            var15 = null;
         }

         Vec3 size = var15;
         double restingRoll = size != null && size.x < size.y * 0.5 ? 90.0 : 0.0;
         return new VehicleFlightTickResult(
            motion,
            0.0,
            0.0,
            0.0,
            0.0,
            (float)Mth.wrapDegrees(input.getBodyYawDegrees() + (resting ? 0.0 : sign * 0.6)),
            resting ? step$settled$default(input.getBodyPitchDegrees(), 0.0, 2, null) : (float)Mth.wrapDegrees(input.getBodyPitchDegrees() + 0.7),
            resting ? step$settled(input.getBodyRollDegrees(), restingRoll) : (float)Mth.wrapDegrees(input.getBodyRollDegrees() + sign * 1.0),
            true,
            null,
            512,
            null
         );
      }
   }

   private static final float step$settled(double angle, double offset) {
      double target = offset + Math.rint((angle - offset) / 180.0) * 180.0;
      return (float)Mth.wrapDegrees(angle + Mth.wrapDegrees(target - angle) * 0.16);
   }

   // $VF: synthetic method
   static float step$settled$default(double var0, double var2, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = 0.0;
      }

      return step$settled(var0, var2);
   }
}
