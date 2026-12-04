package com.atsuishio.superbwarfare.client.overlay;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public enum VehicleTargetTraceSource {
   CAMERA,
   VEHICLE_WEAPON;

   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleTargetTraceSource> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleTargetTraceSource[] $values() {
      return new VehicleTargetTraceSource[]{CAMERA, VEHICLE_WEAPON};
   }
}
