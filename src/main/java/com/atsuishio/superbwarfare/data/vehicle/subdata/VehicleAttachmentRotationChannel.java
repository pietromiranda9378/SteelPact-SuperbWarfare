package com.atsuishio.superbwarfare.data.vehicle.subdata;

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
public enum VehicleAttachmentRotationChannel {
   TURRET_PITCH;

   @NotNull
   public static final VehicleAttachmentRotationChannel.Companion Companion = new VehicleAttachmentRotationChannel.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION,
      () -> (KSerializer<Object>)(KSerializer<?>)EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAttachmentRotationChannel", values())
   );
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleAttachmentRotationChannel> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleAttachmentRotationChannel[] $values() {
      return new VehicleAttachmentRotationChannel[]{TURRET_PITCH};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleAttachmentRotationChannel> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)VehicleAttachmentRotationChannel.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
