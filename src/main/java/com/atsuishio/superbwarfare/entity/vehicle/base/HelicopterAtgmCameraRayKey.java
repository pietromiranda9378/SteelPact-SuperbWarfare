package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HelicopterAtgmCameraRayKey {
   @NotNull
   private final UUID controllerUuid;
   private final int seatIndex;

   public HelicopterAtgmCameraRayKey(@NotNull UUID controllerUuid, int seatIndex) {
      super();
      Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
      this.controllerUuid = controllerUuid;
      this.seatIndex = seatIndex;
   }

   @NotNull
   public final UUID getControllerUuid() {
      return this.controllerUuid;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   @NotNull
   public final UUID component1() {
      return this.controllerUuid;
   }

   public final int component2() {
      return this.seatIndex;
   }

   @NotNull
   public final HelicopterAtgmCameraRayKey copy(@NotNull UUID controllerUuid, int seatIndex) {
      Intrinsics.checkNotNullParameter(controllerUuid, "controllerUuid");
      return new HelicopterAtgmCameraRayKey(controllerUuid, seatIndex);
   }

   // $VF: synthetic method
   public static HelicopterAtgmCameraRayKey copy$default(HelicopterAtgmCameraRayKey var0, UUID var1, int var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.controllerUuid;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.seatIndex;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "HelicopterAtgmCameraRayKey(controllerUuid=" + this.controllerUuid + ", seatIndex=" + this.seatIndex + ")";
   }

   @Override
   public int hashCode() {
      int result = this.controllerUuid.hashCode();
      return result * 31 + Integer.hashCode(this.seatIndex);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HelicopterAtgmCameraRayKey var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.controllerUuid, var2.controllerUuid) ? false : this.seatIndex == var2.seatIndex;
      }
   }
}
