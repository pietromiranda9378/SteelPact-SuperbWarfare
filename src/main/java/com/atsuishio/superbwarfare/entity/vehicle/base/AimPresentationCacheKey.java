package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AimPresentationCacheKey {
   @NotNull
   private final VehicleAimChannel channel;
   private final int seatIndex;
   private final int weaponIndex;

   public AimPresentationCacheKey(@NotNull VehicleAimChannel channel, int seatIndex, int weaponIndex) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      super();
      this.channel = channel;
      this.seatIndex = seatIndex;
      this.weaponIndex = weaponIndex;
   }

   @NotNull
   public final VehicleAimChannel getChannel() {
      return this.channel;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   public final int getWeaponIndex() {
      return this.weaponIndex;
   }

   @NotNull
   public final VehicleAimChannel component1() {
      return this.channel;
   }

   public final int component2() {
      return this.seatIndex;
   }

   public final int component3() {
      return this.weaponIndex;
   }

   @NotNull
   public final AimPresentationCacheKey copy(@NotNull VehicleAimChannel channel, int seatIndex, int weaponIndex) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return new AimPresentationCacheKey(channel, seatIndex, weaponIndex);
   }

   // $VF: synthetic method
   public static AimPresentationCacheKey copy$default(AimPresentationCacheKey var0, VehicleAimChannel var1, int var2, int var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.channel;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.seatIndex;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.weaponIndex;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "AimPresentationCacheKey(channel=" + this.channel + ", seatIndex=" + this.seatIndex + ", weaponIndex=" + this.weaponIndex + ")";
   }

   @Override
   public int hashCode() {
      int result = this.channel.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      return result * 31 + Integer.hashCode(this.weaponIndex);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AimPresentationCacheKey var2)) {
         return false;
      } else if (this.channel != var2.channel) {
         return false;
      } else {
         return this.seatIndex != var2.seatIndex ? false : this.weaponIndex == var2.weaponIndex;
      }
   }
}
