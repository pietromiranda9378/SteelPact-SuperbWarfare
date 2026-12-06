package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;
import org.jetbrains.annotations.NotNull;

@Serializable
public enum VehicleWeaponSlot {
   PRIMARY,
   SECONDARY;

   @NotNull
   public static final VehicleWeaponSlot.Companion Companion = new VehicleWeaponSlot.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, () -> (KSerializer<Object>)(KSerializer<?>)EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot", values())
   );
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleWeaponSlot> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleWeaponSlot[] $values() {
      return new VehicleWeaponSlot[]{PRIMARY, SECONDARY};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleWeaponSlot> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)VehicleWeaponSlot.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
