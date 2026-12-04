package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponSlots {
   @NotNull
   public static final VehicleWeaponSlots.Companion Companion = new VehicleWeaponSlots.Companion(null);
   @NotNull
   private final List<Integer> primary;
   @NotNull
   private final List<Integer> secondary;

   public VehicleWeaponSlots(@NotNull List<Integer> primary, @NotNull List<Integer> secondary) {
      super();
      Intrinsics.checkNotNullParameter(primary, "primary");
      Intrinsics.checkNotNullParameter(secondary, "secondary");
      this.primary = primary;
      this.secondary = secondary;
   }

   @NotNull
   public final List<Integer> getPrimary() {
      return this.primary;
   }

   @NotNull
   public final List<Integer> getSecondary() {
      return this.secondary;
   }

   @Nullable
   public final VehicleWeaponSlots select(@NotNull List<? extends List<Integer>> valid, int seat, int primaryIndex, @Nullable Integer secondaryIndex) {
      Intrinsics.checkNotNullParameter(valid, "valid");
      if ((0 <= seat ? seat < valid.size() : false) && this.primary.size() == valid.size() && this.secondary.size() == valid.size()) {
         List ordered = (List)valid.get(seat);
         if (ordered.contains(primaryIndex)
            && (secondaryIndex == null || secondaryIndex != primaryIndex)
            && (secondaryIndex == null || ordered.contains(secondaryIndex))) {
            List s = CollectionsKt.toMutableList(this.primary);
            int $i$a$_also_VehicleWeaponSlots$select$p$1 = 0;
            s.set(seat, primaryIndex);
            List it = CollectionsKt.toMutableList(this.secondary);
            int $i$a$_also_VehicleWeaponSlots$select$s$1 = 0;
            it.set(seat, secondaryIndex != null ? secondaryIndex : -1);
            return new VehicleWeaponSlots(CollectionsKt.toList(s), CollectionsKt.toList(it));
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @NotNull
   public final List<Integer> component1() {
      return this.primary;
   }

   @NotNull
   public final List<Integer> component2() {
      return this.secondary;
   }

   @NotNull
   public final VehicleWeaponSlots copy(@NotNull List<Integer> primary, @NotNull List<Integer> secondary) {
      Intrinsics.checkNotNullParameter(primary, "primary");
      Intrinsics.checkNotNullParameter(secondary, "secondary");
      return new VehicleWeaponSlots(primary, secondary);
   }

   // $VF: synthetic method
   public static VehicleWeaponSlots copy$default(VehicleWeaponSlots var0, List var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.primary;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.secondary;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponSlots(primary=" + this.primary + ", secondary=" + this.secondary + ")";
   }

   @Override
   public int hashCode() {
      int result = this.primary.hashCode();
      return result * 31 + this.secondary.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponSlots var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.primary, var2.primary) ? false : Intrinsics.areEqual(this.secondary, var2.secondary);
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final VehicleWeaponSlots normalize(@NotNull List<? extends List<Integer>> valid, @NotNull List<Integer> primary, @NotNull List<Integer> secondary) {
         Intrinsics.checkNotNullParameter(valid, "valid");
         Intrinsics.checkNotNullParameter(primary, "primary");
         Intrinsics.checkNotNullParameter(secondary, "secondary");
         ArrayList p = new ArrayList(valid.size());
         ArrayList s = new ArrayList(valid.size());
         Iterator var6 = valid.iterator();
         int var7 = 0;

         while (var6.hasNext()) {
            ArrayList var28 = null;
            int seat;
            List ordered;
            int var27;
            label48: {
               seat = var7++;
               ordered = (List)var6.next();
               Integer var10000 = (Integer)CollectionsKt.getOrNull(primary, seat);
               if (var10000 != null) {
                  Integer var11 = var10000;
                  int it = var11.intValue();
                  int $i$a$_takeIf_VehicleWeaponSlots$Companion$normalize$selected$1 = 0;
                  var10000 = ordered.contains(it) ? var11 : null;
                  if (var10000 != null) {
                     var27 = var10000;
                     break label48;
                  }
               }

               var10000 = (Integer)CollectionsKt.firstOrNull(ordered);
               var27 = var10000 != null ? var10000 : -1;
            }

            int var32;
            label74: {
               Object var29 = null;
               int selected = var27;
               p.add(selected);
               var28 = s;
               Integer var10001 = (Integer)CollectionsKt.getOrNull(secondary, seat);
               if (var10001 != null) {
                  Integer var20 = var10001;
                  int var21 = var20.intValue();
                  int $i$a$_takeIf_VehicleWeaponSlots$Companion$normalize$1 = 0;
                  boolean var19 = ordered.contains(var21) && var21 != selected;
                  var28 = s;
                  var10001 = var19 ? var20 : null;
                  if ((var19 ? var20 : null) != null) {
                     var32 = var10001;
                     break label74;
                  }
               }

               Iterable var22 = ordered;
               ArrayList var18 = var28;
               int $i$f$firstOrNull = 0;
               Iterator var14 = var22.iterator();

               while (true) {
                  if (var14.hasNext()) {
                     Object element$iv = var14.next();
                     int it = ((Number)element$iv).intValue();
                     int $i$a$_firstOrNull_VehicleWeaponSlots$Companion$normalize$2 = 0;
                     if (it == selected) {
                        continue;
                     }

                     var29 = element$iv;
                     break;
                  }

                  var29 = null;
                  break;
               }

               var28 = var18;
               var32 = (Integer)var29 != null ? (Integer)var29 : -1;
            }

            var28.add(var32);
         }

         return new VehicleWeaponSlots(CollectionsKt.toList(p), CollectionsKt.toList(s));
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
