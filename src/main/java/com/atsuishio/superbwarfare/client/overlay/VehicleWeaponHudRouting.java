package com.atsuishio.superbwarfare.client.overlay;

import org.jetbrains.annotations.NotNull;

public final class VehicleWeaponHudRouting {
   @NotNull
   public static final VehicleWeaponHudRouting INSTANCE = new VehicleWeaponHudRouting();

   private VehicleWeaponHudRouting() {
   }

   public final boolean independentPanel(boolean groundScheme, boolean banHand, boolean aircraft) {
      return aircraft || groundScheme && banHand;
   }

   // $VF: synthetic method
   public static boolean independentPanel$default(VehicleWeaponHudRouting var0, boolean var1, boolean var2, boolean var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = false;
      }

      return var0.independentPanel(var1, var2, var3);
   }
}
