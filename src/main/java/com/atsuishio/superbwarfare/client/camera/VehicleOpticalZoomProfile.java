package com.atsuishio.superbwarfare.client.camera;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum VehicleOpticalZoomProfile {
   TANK_PRIMARY(2.0, 2.0, 12.0),
   TANK_PASSENGER_HMG(2.0, 2.0, 4.0),
   HELICOPTER_PILOT(2.0, 2.0, 18.0),
   HELICOPTER_GUNNER(2.0, 2.0, 24.0),
   FIXED_WING_PILOT(2.0, 2.0, 8.0);

   private final double defaultMagnification;
   private final double minMagnification;
   private final double maxMagnification;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private VehicleOpticalZoomProfile(double defaultMagnification, double minMagnification, double maxMagnification) {
      this.defaultMagnification = defaultMagnification;
      this.minMagnification = minMagnification;
      this.maxMagnification = maxMagnification;
   }

   public final double getDefaultMagnification() {
      return this.defaultMagnification;
   }

   public final double getMinMagnification() {
      return this.minMagnification;
   }

   public final double getMaxMagnification() {
      return this.maxMagnification;
   }

   @NotNull
   public static EnumEntries<VehicleOpticalZoomProfile> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleOpticalZoomProfile[] $values() {
      return new VehicleOpticalZoomProfile[]{TANK_PRIMARY, TANK_PASSENGER_HMG, HELICOPTER_PILOT, HELICOPTER_GUNNER, FIXED_WING_PILOT};
   }
}
