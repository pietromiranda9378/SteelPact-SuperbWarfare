package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.Map;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleReticleSeat {
   private final int seat;
   @NotNull
   private final ReticleSight sight;
   @NotNull
   private final Map<String, ReticleSight> weapons;

   public VehicleReticleSeat(int seat, @NotNull ReticleSight sight, @NotNull Map<String, ReticleSight> weapons) {
      super();
      Intrinsics.checkNotNullParameter(sight, "sight");
      Intrinsics.checkNotNullParameter(weapons, "weapons");
      this.seat = seat;
      this.sight = sight;
      this.weapons = weapons;
   }

   public final int getSeat() {
      return this.seat;
   }

   @NotNull
   public final ReticleSight getSight() {
      return this.sight;
   }

   @NotNull
   public final Map<String, ReticleSight> getWeapons() {
      return this.weapons;
   }

   @NotNull
   public final ReticleSight sightFor(@NotNull String weapon) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      ReticleSight var10000 = this.weapons.get(weapon);
      if (var10000 == null) {
         var10000 = this.sight;
      }

      return var10000;
   }

   public final int component1() {
      return this.seat;
   }

   @NotNull
   public final ReticleSight component2() {
      return this.sight;
   }

   @NotNull
   public final Map<String, ReticleSight> component3() {
      return this.weapons;
   }

   @NotNull
   public final VehicleReticleSeat copy(int seat, @NotNull ReticleSight sight, @NotNull Map<String, ReticleSight> weapons) {
      Intrinsics.checkNotNullParameter(sight, "sight");
      Intrinsics.checkNotNullParameter(weapons, "weapons");
      return new VehicleReticleSeat(seat, sight, weapons);
   }

   // $VF: synthetic method
   public static VehicleReticleSeat copy$default(VehicleReticleSeat var0, int var1, ReticleSight var2, Map var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.seat;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.sight;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.weapons;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleReticleSeat(seat=" + this.seat + ", sight=" + this.sight + ", weapons=" + this.weapons + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.seat);
      result = result * 31 + this.sight.hashCode();
      return result * 31 + this.weapons.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleReticleSeat var2)) {
         return false;
      } else if (this.seat != var2.seat) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.sight, var2.sight) ? false : Intrinsics.areEqual(this.weapons, var2.weapons);
      }
   }
}
