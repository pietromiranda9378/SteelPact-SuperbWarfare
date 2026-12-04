package com.atsuishio.superbwarfare.api.aircraft;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftWeaponPresentation {
   @NotNull
   private final String category;
   @NotNull
   private final String name;
   private final int ammo;
   private final int capacity;
   @NotNull
   private final String guidance;

   public AircraftWeaponPresentation(@NotNull String category, @NotNull String name, int ammo, int capacity, @NotNull String guidance) {
      super();
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(guidance, "guidance");
      this.category = category;
      this.name = name;
      this.ammo = ammo;
      this.capacity = capacity;
      this.guidance = guidance;
   }

   // $VF: synthetic method
   public AircraftWeaponPresentation(String var1, String var2, int var3, int var4, String var5, int var6, DefaultConstructorMarker var7) {
      if ((var6 & 16) != 0) {
         var5 = "";
      }

      this(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final String getCategory() {
      return this.category;
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   public final int getAmmo() {
      return this.ammo;
   }

   public final int getCapacity() {
      return this.capacity;
   }

   @NotNull
   public final String getGuidance() {
      return this.guidance;
   }

   @NotNull
   public final String component1() {
      return this.category;
   }

   @NotNull
   public final String component2() {
      return this.name;
   }

   public final int component3() {
      return this.ammo;
   }

   public final int component4() {
      return this.capacity;
   }

   @NotNull
   public final String component5() {
      return this.guidance;
   }

   @NotNull
   public final AircraftWeaponPresentation copy(@NotNull String category, @NotNull String name, int ammo, int capacity, @NotNull String guidance) {
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(guidance, "guidance");
      return new AircraftWeaponPresentation(category, name, ammo, capacity, guidance);
   }

   // $VF: synthetic method
   public static AircraftWeaponPresentation copy$default(
      AircraftWeaponPresentation var0, String var1, String var2, int var3, int var4, String var5, int var6, Object var7
   ) {
      if ((var6 & 1) != 0) {
         var1 = var0.category;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.name;
      }

      if ((var6 & 4) != 0) {
         var3 = var0.ammo;
      }

      if ((var6 & 8) != 0) {
         var4 = var0.capacity;
      }

      if ((var6 & 16) != 0) {
         var5 = var0.guidance;
      }

      return var0.copy(var1, var2, var3, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftWeaponPresentation(category="
         + this.category
         + ", name="
         + this.name
         + ", ammo="
         + this.ammo
         + ", capacity="
         + this.capacity
         + ", guidance="
         + this.guidance
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.category.hashCode();
      result = result * 31 + this.name.hashCode();
      result = result * 31 + Integer.hashCode(this.ammo);
      result = result * 31 + Integer.hashCode(this.capacity);
      return result * 31 + this.guidance.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftWeaponPresentation var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.category, var2.category)) {
         return false;
      } else if (!Intrinsics.areEqual(this.name, var2.name)) {
         return false;
      } else if (this.ammo != var2.ammo) {
         return false;
      } else {
         return this.capacity != var2.capacity ? false : Intrinsics.areEqual(this.guidance, var2.guidance);
      }
   }
}
