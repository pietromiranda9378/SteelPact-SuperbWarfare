package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.Collections
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.UUID

public object AircraftLoadoutHologramState {
   private final var activeVehicle: UUID?
   private final var bombBayActive: Boolean
   private final var activeZone: String?
   private final var focusedStoreId: String?
   private final var focusedMountIds: Set<String> = SetsKt.emptySet()
   private final var previewSelections: Map<String, String>?
   private final var previewCounts: Map<String, Int>?

   @JvmStatic
   public fun publish(
      vehicle: UUID,
      bombBayActive: Boolean,
      activeZone: String?,
      focusedStoreId: String?,
      focusedMountIds: Set<String>,
      selections: Map<String, String>,
      counts: Map<String, Int>
   ) {
      activeVehicle = vehicle
      bombBayActive = bombBayActive
      activeZone = activeZone
      focusedStoreId = focusedStoreId
      focusedMountIds = Collections.unmodifiableSet(new LinkedHashSet<>(focusedMountIds))
      previewSelections = Collections.unmodifiableMap(new LinkedHashMap<>(selections))
      previewCounts = Collections.unmodifiableMap(new LinkedHashMap<>(counts))
   }

   @JvmStatic
   public fun clear() {
      activeVehicle = null
      bombBayActive = false
      activeZone = null
      focusedStoreId = null
      focusedMountIds = SetsKt.emptySet()
      previewSelections = null
      previewCounts = null
   }

   @JvmStatic
   public fun isBombBayActive(vehicle: VehicleEntity?): Boolean {
      return vehicle != null && bombBayActive && activeVehicle == vehicle.getUUID()
   }

   @JvmStatic
   public fun activeZone(vehicle: VehicleEntity?): String? {
      return if (vehicle != null && activeVehicle == vehicle.getUUID()) activeZone else null
   }

   @JvmStatic
   public fun focusedStoreId(vehicle: VehicleEntity?): String? {
      return if (vehicle != null && activeVehicle == vehicle.getUUID()) focusedStoreId else null
   }

   @JvmStatic
   public fun focusedMountIds(vehicle: VehicleEntity?): Set<String> {
      return if (vehicle != null && activeVehicle == vehicle.getUUID()) focusedMountIds else SetsKt.emptySet()
   }

   @JvmStatic
   public fun previewSelections(vehicle: VehicleEntity?): Map<String, String>? {
      return if (vehicle != null && activeVehicle == vehicle.getUUID()) previewSelections else null
   }

   @JvmStatic
   public fun previewCounts(vehicle: VehicleEntity?): Map<String, Int>? {
      return if (vehicle != null && activeVehicle == vehicle.getUUID()) previewCounts else null
   }
}
