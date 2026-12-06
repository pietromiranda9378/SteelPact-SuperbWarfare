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
public enum ProjectileTrailMode {
   DEFAULT,
   REPLACE,
   SUPPRESS;

   @NotNull
   public static final ProjectileTrailMode.Companion Companion = new ProjectileTrailMode.Companion(null);
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, () -> (KSerializer<Object>)(KSerializer<?>)EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode", values())
   );
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<ProjectileTrailMode> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ProjectileTrailMode[] $values() {
      return new ProjectileTrailMode[]{DEFAULT, REPLACE, SUPPRESS};
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileTrailMode> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)ProjectileTrailMode.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
