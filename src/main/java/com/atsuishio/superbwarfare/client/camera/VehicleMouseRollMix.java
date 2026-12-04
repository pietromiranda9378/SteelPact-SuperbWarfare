package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleMouseRollMix {
   @NotNull
   public static final VehicleMouseRollMix INSTANCE = new VehicleMouseRollMix();
   @NotNull
   private static final Set<VehicleType> GROUND_TYPES;

   private VehicleMouseRollMix() {
   }

   @JvmStatic
   public static final boolean appliesRollMix(boolean hasFlightStrategy, @Nullable VehicleType type) {
      return hasFlightStrategy || !CollectionsKt.contains(GROUND_TYPES, type);
   }

   @JvmStatic
   public static final double mixYaw(double dx, double dy, float roll) {
      float absRoll = Math.abs(roll);
      double i = 0.0;
      if (roll < 0.0F) {
         i = 1.0;
      } else if (roll > 0.0F) {
         i = -1.0;
      }

      if (absRoll > 90.0F) {
         i *= 1 - (absRoll - 90) / 90;
      }

      return (1 - absRoll / 90) * dx + absRoll / 90 * dy * i;
   }

   @JvmStatic
   public static final double mixPitch(double dy, double dx, float roll) {
      float absRoll = Math.abs(roll);
      return (1 - absRoll / 90) * dy + absRoll / 90 * dx * (roll < 0.0F ? -1 : 1);
   }

   static {
      VehicleType[] var0 = new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.ARTILLERY, VehicleType.DEFENSE};
      GROUND_TYPES = SetsKt.setOf(var0);
   }
}
