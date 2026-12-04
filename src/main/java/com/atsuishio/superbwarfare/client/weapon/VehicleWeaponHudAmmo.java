package com.atsuishio.superbwarfare.client.weapon;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponHudAmmo {
   @NotNull
   public static final VehicleWeaponHudAmmo.Companion Companion = new VehicleWeaponHudAmmo.Companion(null);
   @Nullable
   private final Integer loaded;
   @Nullable
   private final Integer reserve;
   private final boolean infinite;

   public VehicleWeaponHudAmmo(@Nullable Integer loaded, @Nullable Integer reserve, boolean infinite) {
      this.loaded = loaded;
      this.reserve = reserve;
      this.infinite = infinite;
   }

   @Nullable
   public final Integer getLoaded() {
      return this.loaded;
   }

   @Nullable
   public final Integer getReserve() {
      return this.reserve;
   }

   public final boolean getInfinite() {
      return this.infinite;
   }

   @Nullable
   public final Integer component1() {
      return this.loaded;
   }

   @Nullable
   public final Integer component2() {
      return this.reserve;
   }

   public final boolean component3() {
      return this.infinite;
   }

   @NotNull
   public final VehicleWeaponHudAmmo copy(@Nullable Integer loaded, @Nullable Integer reserve, boolean infinite) {
      return new VehicleWeaponHudAmmo(loaded, reserve, infinite);
   }

   // $VF: synthetic method
   public static VehicleWeaponHudAmmo copy$default(VehicleWeaponHudAmmo var0, Integer var1, Integer var2, boolean var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.loaded;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.reserve;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.infinite;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponHudAmmo(loaded=" + this.loaded + ", reserve=" + this.reserve + ", infinite=" + this.infinite + ")";
   }

   @Override
   public int hashCode() {
      int result = this.loaded == null ? 0 : this.loaded.hashCode();
      result = result * 31 + (this.reserve == null ? 0 : this.reserve.hashCode());
      return result * 31 + Boolean.hashCode(this.infinite);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponHudAmmo var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.loaded, var2.loaded)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.reserve, var2.reserve) ? false : this.infinite == var2.infinite;
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final VehicleWeaponHudAmmo from(int magazineSize, int loaded, int reserve, boolean infiniteConsumer) {
         boolean infinite = infiniteConsumer || reserve == Integer.MAX_VALUE;
         Integer var6 = loaded;
         int it = var6.intValue();
         int $i$a$_takeIf_VehicleWeaponHudAmmo$Companion$from$1 = 0;
         Integer var10000 = magazineSize > 0 && it >= 0 ? var6 : null;
         var6 = reserve;
         it = var6.intValue();
         Integer var9 = var10000;
         $i$a$_takeIf_VehicleWeaponHudAmmo$Companion$from$1 = 0;
         boolean var10 = !infinite && it >= 0;
         Integer var12 = var10 ? var6 : null;
         return new VehicleWeaponHudAmmo(var9, var12, infinite);
      }

      @NotNull
      public final VehicleWeaponHudAmmo combined(@NotNull List<VehicleWeaponHudAmmo> feeds) {
         Intrinsics.checkNotNullParameter(feeds, "feeds");
         if (feeds.isEmpty()) {
            return new VehicleWeaponHudAmmo(null, null, false);
         } else {
            var $this$any$iv = feeds;
            int $i$f$any = 0;
            boolean var10000;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var10000 = false;
            } else {
               Iterator $this$mapNotNullTo$iv$iv = $this$any$iv.iterator();

               while (true) {
                  if (!$this$mapNotNullTo$iv$iv.hasNext()) {
                     var10000 = false;
                     break;
                  }

                  Object element$iv = $this$mapNotNullTo$iv$iv.next();
                  VehicleWeaponHudAmmo it = (VehicleWeaponHudAmmo)element$iv;
                  int $i$a$_any_VehicleWeaponHudAmmo$Companion$combined$infinite$1 = 0;
                  if (it.getInfinite()) {
                     var10000 = true;
                     break;
                  }
               }
            }

            boolean infinite = var10000;
            Iterable $this$mapNotNull$iv = feeds;
            int $i$f$mapNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               VehicleWeaponHudAmmo it = (VehicleWeaponHudAmmo)element$iv$iv$iv;
               int $i$a$_mapNotNull_VehicleWeaponHudAmmo$Companion$combined$1 = 0;
               Integer var39 = it.getLoaded();
               if (var39 != null) {
                  Object it$iv$iv = var39;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List var25 = (List)destination$iv$iv;
            int $i$a$_takeIf_VehicleWeaponHudAmmo$Companion$combined$2 = 0;
            List var40 = Boolean.valueOf(!var25.isEmpty()) ? var25 : null;
            Integer var41 = var40 != null ? CollectionsKt.sumOfInt(var40) : null;
            Integer var10001;
            if (infinite) {
               var10001 = null;
            } else {
               $this$any$iv = feeds;
               Integer var19 = var41;
               $i$f$any = 0;
               var destination$iv$ivx = new ArrayList();
               int $i$f$mapNotNullTox = 0;
               int $i$f$forEachx = 0;

               for (Object element$iv$iv$ivx : $this$any$iv) {
                  int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                  VehicleWeaponHudAmmo it = (VehicleWeaponHudAmmo)element$iv$iv$ivx;
                  int $i$a$_mapNotNull_VehicleWeaponHudAmmo$Companion$combined$3 = 0;
                  Integer var42 = it.getReserve();
                  if (var42 != null) {
                     Object it$iv$iv = var42;
                     int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                     destination$iv$ivx.add(it$iv$iv);
                  }
               }

               List var43 = (List)destination$iv$ivx;
               var41 = var19;
               var10001 = (Integer)CollectionsKt.maxOrNull((Iterable<Integer>)(List)var43);
            }

            Integer var21 = var10001;
            Integer var22 = var41;
            return new VehicleWeaponHudAmmo(var22, var21, infinite);
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
