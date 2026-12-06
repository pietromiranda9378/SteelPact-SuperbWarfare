package com.atsuishio.superbwarfare.data.projectile;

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
public enum MotionSyncPolicy {
   INHERIT,
   NONE,
   ENTITY_INTERVAL,
   EVERY_TICK;

   @NotNull
   public static final MotionSyncPolicy.Companion Companion = new MotionSyncPolicy.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, () -> (KSerializer<Object>)(KSerializer<?>)EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.data.projectile.MotionSyncPolicy", values())
   );
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<MotionSyncPolicy> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final MotionSyncPolicy[] $values() {
      return new MotionSyncPolicy[]{INHERIT, NONE, ENTITY_INTERVAL, EVERY_TICK};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<MotionSyncPolicy> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)MotionSyncPolicy.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
