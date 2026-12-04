package com.atsuishio.superbwarfare.api.projectile;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;

public enum GuidedPropulsionPhase {
   THRUST((byte)0),
   FUEL_OUT((byte)1),
   EJECTION((byte)2);

   @NotNull
   public static final GuidedPropulsionPhase.Companion Companion = new GuidedPropulsionPhase.Companion(null);
   private final byte code;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private GuidedPropulsionPhase(byte code) {
      this.code = code;
   }

   public final byte getCode() {
      return this.code;
   }

   @NotNull
   public static EnumEntries<GuidedPropulsionPhase> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final GuidedPropulsionPhase[] $values() {
      return new GuidedPropulsionPhase[]{THRUST, FUEL_OUT, EJECTION};
   }

   @JvmStatic
   @NotNull
   public static final GuidedPropulsionPhase fromCode(byte code) {
      return Companion.fromCode(code);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final GuidedPropulsionPhase fromCode(byte code) {
         Iterable $this$firstOrNull$iv = (Iterable)GuidedPropulsionPhase.getEntries();
         int $i$f$firstOrNull = 0;
         Iterator var4 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var4.hasNext()) {
               Object element$iv = var4.next();
               GuidedPropulsionPhase it = (GuidedPropulsionPhase)element$iv;
               int $i$a$_firstOrNull_GuidedPropulsionPhase$Companion$fromCode$1 = 0;
               if (it.getCode() != code) {
                  continue;
               }

               var10000 = (GuidedPropulsionPhase)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = var10000;
         if (var10000 == null) {
            var10000 = GuidedPropulsionPhase.FUEL_OUT;
         }

         return ((GuidedPropulsionPhase)var10000);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
