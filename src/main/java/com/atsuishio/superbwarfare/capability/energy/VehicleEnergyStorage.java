package com.atsuishio.superbwarfare.capability.energy;

import com.atsuishio.superbwarfare.data.vehicle.VehicleData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.syncher.SynchedEntityData;
import org.jetbrains.annotations.NotNull;

public class VehicleEnergyStorage extends SyncedEntityEnergyStorage {
   @NotNull
   private VehicleEntity vehicle;

   public VehicleEnergyStorage(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      SynchedEntityData var10002 = vehicle.getEntityData();
      Intrinsics.checkNotNullExpressionValue(var10002, "getEntityData(...)");
      super(Integer.MAX_VALUE, var10002, vehicle.getEnergyDataAccessor());
      this.vehicle = vehicle;
   }

   @NotNull
   protected final VehicleEntity getVehicle() {
      return this.vehicle;
   }

   protected final void setVehicle(@NotNull VehicleEntity var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehicle = <set-?>;
   }

   @Override
   public int extractEnergy(int maxExtract, boolean simulate) {
      if (VehicleData.getDefault(this.vehicle).isDefaultData) {
         return 0;
      } else {
         super.capacity = this.getMaxEnergyStored();
         super.maxExtract = this.getMaxEnergyStored();
         return super.extractEnergy(maxExtract, simulate);
      }
   }

   @Override
   public int receiveEnergy(int maxReceive, boolean simulate) {
      if (VehicleData.getDefault(this.vehicle).isDefaultData) {
         return 0;
      } else {
         super.capacity = this.getMaxEnergyStored();
         super.maxReceive = this.getMaxEnergyStored();
         return super.receiveEnergy(maxReceive, simulate);
      }
   }

   public boolean canReceive() {
      return !VehicleData.getDefault(this.vehicle).isDefaultData && super.canReceive() && this.vehicle.computed().getMaxEnergy() > 0;
   }

   public boolean canExtract() {
      return !VehicleData.getDefault(this.vehicle).isDefaultData && super.canExtract();
   }

   public int getMaxEnergyStored() {
      return this.vehicle.computed().getMaxEnergy();
   }
}
