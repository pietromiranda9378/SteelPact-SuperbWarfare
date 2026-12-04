package com.atsuishio.superbwarfare.data.vehicle.subdata;

import java.lang.annotation.Annotation;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;
import org.jetbrains.annotations.NotNull;

@Serializable
public enum PassengerWeaponStationWeaponKind {
   @SerialName("HEAVY_MACHINE_GUN")
   HEAVY_MACHINE_GUN,
   @SerialName("RECOILLESS_GUN")
   RECOILLESS_GUN,
   @SerialName("LOW_PRESSURE_CANNON")
   LOW_PRESSURE_CANNON,
   @SerialName("ROCKET_POD")
   ROCKET_POD,
   @SerialName("AUTOCANNON")
   AUTOCANNON,
   @SerialName("UNSPECIFIED")
   UNSPECIFIED;

   @NotNull
   public static final PassengerWeaponStationWeaponKind.Companion Companion = new PassengerWeaponStationWeaponKind.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION,
      () -> {
         Enum[] var10001 = values();
         String[] var0 = new String[]{"HEAVY_MACHINE_GUN", "RECOILLESS_GUN", "LOW_PRESSURE_CANNON", "ROCKET_POD", "AUTOCANNON", "UNSPECIFIED"};
         Annotation[][] var1 = new Annotation[][]{null, null, null, null, null, null};
         return EnumsKt.createAnnotatedEnumSerializer(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind", var10001, var0, var1, null
         );
      }
   );
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<PassengerWeaponStationWeaponKind> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final PassengerWeaponStationWeaponKind[] $values() {
      return new PassengerWeaponStationWeaponKind[]{HEAVY_MACHINE_GUN, RECOILLESS_GUN, LOW_PRESSURE_CANNON, ROCKET_POD, AUTOCANNON, UNSPECIFIED};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PassengerWeaponStationWeaponKind> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)PassengerWeaponStationWeaponKind.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
