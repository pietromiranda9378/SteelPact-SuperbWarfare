package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleCameraRequest {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final Player player;
   private final float partialTicks;
   private final boolean zoom;
   private final boolean firstPerson;

   public VehicleCameraRequest(@NotNull VehicleEntity vehicle, @NotNull Player player, float partialTicks, boolean zoom, boolean firstPerson) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      this.vehicle = vehicle;
      this.player = player;
      this.partialTicks = partialTicks;
      this.zoom = zoom;
      this.firstPerson = firstPerson;
   }

   @NotNull
   public final VehicleEntity getVehicle() {
      return this.vehicle;
   }

   @NotNull
   public final Player getPlayer() {
      return this.player;
   }

   public final float getPartialTicks() {
      return this.partialTicks;
   }

   public final boolean getZoom() {
      return this.zoom;
   }

   public final boolean getFirstPerson() {
      return this.firstPerson;
   }

   @NotNull
   public final VehicleEntity component1() {
      return this.vehicle;
   }

   @NotNull
   public final Player component2() {
      return this.player;
   }

   public final float component3() {
      return this.partialTicks;
   }

   public final boolean component4() {
      return this.zoom;
   }

   public final boolean component5() {
      return this.firstPerson;
   }

   @NotNull
   public final VehicleCameraRequest copy(@NotNull VehicleEntity vehicle, @NotNull Player player, float partialTicks, boolean zoom, boolean firstPerson) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      return new VehicleCameraRequest(vehicle, player, partialTicks, zoom, firstPerson);
   }

   // $VF: synthetic method
   public static VehicleCameraRequest copy$default(
      VehicleCameraRequest var0, VehicleEntity var1, Player var2, float var3, boolean var4, boolean var5, int var6, Object var7
   ) {
      if ((var6 & 1) != 0) {
         var1 = var0.vehicle;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.player;
      }

      if ((var6 & 4) != 0) {
         var3 = var0.partialTicks;
      }

      if ((var6 & 8) != 0) {
         var4 = var0.zoom;
      }

      if ((var6 & 16) != 0) {
         var5 = var0.firstPerson;
      }

      return var0.copy(var1, var2, var3, var4, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleCameraRequest(vehicle="
         + this.vehicle
         + ", player="
         + this.player
         + ", partialTicks="
         + this.partialTicks
         + ", zoom="
         + this.zoom
         + ", firstPerson="
         + this.firstPerson
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.vehicle.hashCode();
      result = result * 31 + this.player.hashCode();
      result = result * 31 + Float.hashCode(this.partialTicks);
      result = result * 31 + Boolean.hashCode(this.zoom);
      return result * 31 + Boolean.hashCode(this.firstPerson);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleCameraRequest var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
         return false;
      } else if (!Intrinsics.areEqual(this.player, var2.player)) {
         return false;
      } else if (Float.compare(this.partialTicks, var2.partialTicks) != 0) {
         return false;
      } else {
         return this.zoom != var2.zoom ? false : this.firstPerson == var2.firstPerson;
      }
   }
}
