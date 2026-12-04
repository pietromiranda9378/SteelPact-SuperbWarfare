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
public enum PassengerWeaponStationParent {
   @SerialName("TURRET")
   TURRET,
   @SerialName("HULL")
   HULL;

   @NotNull
   public static final PassengerWeaponStationParent.Companion Companion = new PassengerWeaponStationParent.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, () -> {
      Enum[] var10001 = values();
      String[] var0 = new String[]{"TURRET", "HULL"};
      Annotation[][] var1 = new Annotation[][]{null, null};
      return EnumsKt.createAnnotatedEnumSerializer("com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationParent", var10001, var0, var1, null);
   });
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<PassengerWeaponStationParent> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final PassengerWeaponStationParent[] $values() {
      return new PassengerWeaponStationParent[]{TURRET, HULL};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PassengerWeaponStationParent> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)PassengerWeaponStationParent.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
