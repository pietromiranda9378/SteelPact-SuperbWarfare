package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.IdentityHashMap;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface FixedWingExternalPilot {
   @NotNull
   FixedWingExternalPilot.Companion Companion = FixedWingExternalPilot.Companion.$$INSTANCE;

   @Nullable
   FixedWingExternalCommand command(
      @NotNull VehicleEntity var1, @NotNull FixedWingFlightStrategy var2, @NotNull FixedWingFlightModel var3, @NotNull VehicleFlightInputContext var4
   );

   @JvmStatic
   static void register(@NotNull VehicleEntity vehicle, @NotNull FixedWingExternalPilot pilot) {
      Companion.register(vehicle, pilot);
   }

   @JvmStatic
   static void unregister(@NotNull VehicleEntity vehicle) {
      Companion.unregister(vehicle);
   }

   @JvmStatic
   @Nullable
   static FixedWingExternalPilot of(@NotNull VehicleEntity vehicle) {
      return Companion.of(vehicle);
   }

   @JvmStatic
   static void clear() {
      Companion.clear();
   }

      public static final class Companion {
      // $VF: synthetic field
      static final FixedWingExternalPilot.Companion $$INSTANCE = new FixedWingExternalPilot.Companion();
      @NotNull
      private static final IdentityHashMap<VehicleEntity, FixedWingExternalPilot> pilots = new IdentityHashMap<>();

      private Companion() {
      }

      @JvmStatic
      public final void register(@NotNull VehicleEntity vehicle, @NotNull FixedWingExternalPilot pilot) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(pilot, "pilot");
         pilots.put(vehicle, pilot);
      }

      @JvmStatic
      public final void unregister(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         pilots.remove(vehicle);
      }

      @JvmStatic
      @Nullable
      public final FixedWingExternalPilot of(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return vehicle.level().isClientSide ? null : pilots.get(vehicle);
      }

      @JvmStatic
      public final void clear() {
         pilots.clear();
      }
   }
}
