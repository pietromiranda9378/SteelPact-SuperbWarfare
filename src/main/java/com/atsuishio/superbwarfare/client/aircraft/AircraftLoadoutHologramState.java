package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutHologramState {
   @NotNull
   public static final AircraftLoadoutHologramState INSTANCE = new AircraftLoadoutHologramState();
   @Nullable
   private static volatile UUID activeVehicle;
   private static volatile boolean bombBayActive;
   @Nullable
   private static volatile String activeZone;
   @Nullable
   private static volatile String focusedStoreId;
   @NotNull
   private static volatile Set<String> focusedMountIds = SetsKt.emptySet();
   @Nullable
   private static volatile Map<String, String> previewSelections;
   @Nullable
   private static volatile Map<String, Integer> previewCounts;

   private AircraftLoadoutHologramState() {
   }

   @JvmStatic
   public static final void publish(
      @NotNull UUID vehicle,
      boolean bombBayActive,
      @Nullable String activeZone,
      @Nullable String focusedStoreId,
      @NotNull Set<String> focusedMountIds,
      @NotNull Map<String, String> selections,
      @NotNull Map<String, Integer> counts
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(focusedMountIds, "focusedMountIds");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(counts, "counts");
      activeVehicle = vehicle;
      AircraftLoadoutHologramState.bombBayActive = bombBayActive;
      AircraftLoadoutHologramState.activeZone = activeZone;
      AircraftLoadoutHologramState.focusedStoreId = focusedStoreId;
      AircraftLoadoutHologramState.focusedMountIds = Collections.unmodifiableSet(new LinkedHashSet<>(focusedMountIds));
      previewSelections = Collections.unmodifiableMap(new LinkedHashMap<>(selections));
      previewCounts = Collections.unmodifiableMap(new LinkedHashMap<>(counts));
   }

   @JvmStatic
   public static final void clear() {
      activeVehicle = null;
      bombBayActive = false;
      activeZone = null;
      focusedStoreId = null;
      focusedMountIds = SetsKt.emptySet();
      previewSelections = null;
      previewCounts = null;
   }

   @JvmStatic
   public static final boolean isBombBayActive(@Nullable VehicleEntity vehicle) {
      return vehicle != null && bombBayActive && Intrinsics.areEqual(activeVehicle, vehicle.getUUID());
   }

   @JvmStatic
   @Nullable
   public static final String activeZone(@Nullable VehicleEntity vehicle) {
      return vehicle != null && Intrinsics.areEqual(activeVehicle, vehicle.getUUID()) ? activeZone : null;
   }

   @JvmStatic
   @Nullable
   public static final String focusedStoreId(@Nullable VehicleEntity vehicle) {
      return vehicle != null && Intrinsics.areEqual(activeVehicle, vehicle.getUUID()) ? focusedStoreId : null;
   }

   @JvmStatic
   @NotNull
   public static final Set<String> focusedMountIds(@Nullable VehicleEntity vehicle) {
      return vehicle != null && Intrinsics.areEqual(activeVehicle, vehicle.getUUID()) ? focusedMountIds : SetsKt.emptySet();
   }

   @JvmStatic
   @Nullable
   public static final Map<String, String> previewSelections(@Nullable VehicleEntity vehicle) {
      return vehicle != null && Intrinsics.areEqual(activeVehicle, vehicle.getUUID()) ? previewSelections : null;
   }

   @JvmStatic
   @Nullable
   public static final Map<String, Integer> previewCounts(@Nullable VehicleEntity vehicle) {
      return vehicle != null && Intrinsics.areEqual(activeVehicle, vehicle.getUUID()) ? previewCounts : null;
   }
}
