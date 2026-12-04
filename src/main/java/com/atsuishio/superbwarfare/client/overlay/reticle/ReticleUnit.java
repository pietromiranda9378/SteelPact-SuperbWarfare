package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public enum ReticleUnit {
   USSR_THOUSANDTH("ussr_thousandth", 0.0010471975511965976),
   NATO_MIL("nato_mil", 9.817477042468104E-4),
   MRAD("mrad", 0.001);

   @NotNull
   public static final ReticleUnit.Companion Companion = new ReticleUnit.Companion(null);
   @NotNull
   private final String key;
   private final double radians;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private ReticleUnit(String key, double radians) {
      this.key = key;
      this.radians = radians;
   }

   @NotNull
   public final String getKey() {
      return this.key;
   }

   public final double getRadians() {
      return this.radians;
   }

   @NotNull
   public static EnumEntries<ReticleUnit> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final ReticleUnit[] $values() {
      return new ReticleUnit[]{USSR_THOUSANDTH, NATO_MIL, MRAD};
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ReticleUnit of(@NotNull String key) {
         Intrinsics.checkNotNullParameter(key, "key");
         Iterable $this$firstOrNull$iv = (Iterable)ReticleUnit.getEntries();
         int $i$f$firstOrNull = 0;
         Iterator var4 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var4.hasNext()) {
               Object element$iv = var4.next();
               ReticleUnit it = (ReticleUnit)element$iv;
               int $i$a$_firstOrNull_ReticleUnit$Companion$of$1 = 0;
               if (!Intrinsics.areEqual(it.getKey(), key)) {
                  continue;
               }

               var10000 = (ReticleUnit)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = var10000;
         if (var10000 == null) {
            throw new VehicleReticleFormatException(
               "unknown Units '"
                  + key
                  + "' (known: "
                  + CollectionsKt.joinToString$default(
                     (Iterable)ReticleUnit.getEntries(), null, null, null, 0, null, ReticleUnit.Companion::of$lambda$1, 31, null
                  )
                  + ")"
            );
         } else {
            return var10000;
         }
      }

      private static final CharSequence of$lambda$1(ReticleUnit it) {
         Intrinsics.checkNotNullParameter(it, "it");
         return it.getKey();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
