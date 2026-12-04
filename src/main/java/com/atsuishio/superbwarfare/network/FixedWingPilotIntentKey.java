package com.atsuishio.superbwarfare.network;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingPilotIntentKey {
   @NotNull
   private final UUID operatorUuid;
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;

   public FixedWingPilotIntentKey(@NotNull UUID operatorUuid, int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation dimension) {
      super();
      Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      this.operatorUuid = operatorUuid;
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
   }

   @NotNull
   public final UUID getOperatorUuid() {
      return this.operatorUuid;
   }

   public final int getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID getVehicleUuid() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation getDimension() {
      return this.dimension;
   }

   @NotNull
   public final UUID component1() {
      return this.operatorUuid;
   }

   public final int component2() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID component3() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation component4() {
      return this.dimension;
   }

   @NotNull
   public final FixedWingPilotIntentKey copy(@NotNull UUID operatorUuid, int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation dimension) {
      Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      return new FixedWingPilotIntentKey(operatorUuid, vehicleId, vehicleUuid, dimension);
   }

   // $VF: synthetic method
   public static FixedWingPilotIntentKey copy$default(
      FixedWingPilotIntentKey var0, UUID var1, int var2, UUID var3, ResourceLocation var4, int var5, Object var6
   ) {
      if ((var5 & 1) != 0) {
         var1 = var0.operatorUuid;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.vehicleId;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.vehicleUuid;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.dimension;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "FixedWingPilotIntentKey(operatorUuid="
         + this.operatorUuid
         + ", vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.operatorUuid.hashCode();
      result = result * 31 + Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      return result * 31 + this.dimension.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FixedWingPilotIntentKey var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.operatorUuid, var2.operatorUuid)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid) ? false : Intrinsics.areEqual(this.dimension, var2.dimension);
      }
   }
}
