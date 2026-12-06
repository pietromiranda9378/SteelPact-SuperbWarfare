package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage;
import com.atsuishio.superbwarfare.capability.energy.VehicleEnergyStorage;
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler;
import java.util.Iterator;
import java.util.Optional;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleInventoryEnergyService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final VehicleContainerHandler inventory;
   private LazyOptional<VehicleContainerHandler> itemHandler;
   private SyncedEntityEnergyStorage energyStorage;
   @NotNull
   private LazyOptional<IEnergyStorage> energyHandler;

   public VehicleInventoryEnergyService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.inventory = new VehicleContainerHandler(102, this.vehicle);
      this.itemHandler = LazyOptional.of(() -> VehicleInventoryEnergyService.itemHandler$lambda$0(this));
      LazyOptional var10001 = LazyOptional.of(() -> VehicleInventoryEnergyService.energyHandler$lambda$1(this));
      Intrinsics.checkNotNullExpressionValue(var10001, "of(...)");
      this.energyHandler = var10001;
   }

   @NotNull
   public final VehicleContainerHandler getInventory() {
      return this.inventory;
   }

   public final void initializeEnergyStorage() {
      if (this.vehicle.hasEnergyStorage()) {
         this.energyStorage = new VehicleEnergyStorage(this.vehicle);
      }
   }

   @NotNull
   public final SyncedEntityEnergyStorage syncedEnergyStorage() {
      SyncedEntityEnergyStorage var10000 = this.energyStorage;
      if (this.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
         var10000 = null;
      }

      return var10000;
   }

   public final void replaceEnergyStorage(@NotNull SyncedEntityEnergyStorage storage) {
      Intrinsics.checkNotNullParameter(storage, "storage");
      this.energyStorage = storage;
   }

   @NotNull
   public final NonNullList<ItemStack> items() {
      return this.inventory.getItems();
   }

   public final void resizeItems() {
      int newSize = this.vehicle.getContainerSize();
      int oldSize = this.inventory.getSlots();
      if (newSize != oldSize) {
         NonNullList oldStacks = NonNullList.withSize(oldSize, ItemStack.EMPTY);

         for (int i = 0; i < oldSize; i++) {
            oldStacks.set(i, this.inventory.getStackInSlot(i));
         }

         this.inventory.setSize(newSize);
         int i = 0;

         for (int stack = Math.min(oldSize, newSize); i < stack; i++) {
            this.inventory.setStackInSlot(i, (ItemStack)oldStacks.get(i));
         }

         if (newSize < oldSize) {
            for (int ix = newSize; ix < oldSize; ix++) {
               Object var10000 = oldStacks.get(ix);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               ItemStack stack = (ItemStack)var10000;
               if (!stack.isEmpty()) {
                  this.vehicle.spawnAtLocation(stack, 0.5F);
               }
            }
         }
      }
   }

   @NotNull
   public final ItemStack getItem(int slot) {
      if (this.vehicle.hasContainer() && (0 <= slot ? slot < this.vehicle.getContainerSize() : false)) {
         ItemStack var2 = this.inventory.getStackInSlot(slot);
         Intrinsics.checkNotNullExpressionValue(var2, "getStackInSlot(...)");
         return var2;
      } else {
         ItemStack var10000 = ItemStack.EMPTY;
         Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
         return var10000;
      }
   }

   @NotNull
   public final ItemStack removeItem(int slot, int amount) {
      if (this.vehicle.hasContainer() && (0 <= slot ? slot < this.vehicle.getContainerSize() : false)) {
         ItemStack var3 = this.inventory.extractItem(slot, amount, false);
         Intrinsics.checkNotNullExpressionValue(var3, "extractItem(...)");
         return var3;
      } else {
         ItemStack var10000 = ItemStack.EMPTY;
         Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
         return var10000;
      }
   }

   public final void setItem(int slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (this.vehicle.hasContainer() && (0 <= slot ? slot < this.vehicle.getContainerSize() : false)) {
         int limit = Math.min(this.vehicle.getMaxStackSize(), stack.getMaxStackSize());
         if (!stack.isEmpty() && stack.getCount() > limit) {
            Mod.LOGGER.warn("try inserting ItemStack {} exceeding the maximum stack size: {}, clamped to {}", stack.getItem(), limit, limit);
            stack.setCount(limit);
         }

         this.inventory.setStackInSlot(slot, stack);
      }
   }

   public final void publishChanged() {
      if (!this.vehicle.level().isClientSide) {
         VehicleContainerHandler var10000 = (VehicleContainerHandler)this.itemHandler.resolve().orElse(null);
         if (var10000 != null) {
            VehicleContainerHandler item = var10000;
            VehicleEntity var2 = this.vehicle;
            CompoundTag var10001 = item.serializeNBT();
            Intrinsics.checkNotNullExpressionValue(var10001, "serializeNBT(...)");
            var2.publishVehicleInventorySnapshot$superbwarfare(var10001);
         }
      }
   }

   public final void clear() {
      this.inventory.clear();
   }

   public final boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (this.vehicle.hasContainer() && (0 <= slot ? slot < this.vehicle.getContainerSize() : false)) {
         ItemStack var10000 = this.inventory.getStackInSlot(slot);
         Intrinsics.checkNotNullExpressionValue(var10000, "getStackInSlot(...)");
         ItemStack currentStack = var10000;
         if (!currentStack.isEmpty() && currentStack.getItem() != stack.getItem()) {
            return false;
         } else {
            int combinedCount = currentStack.getCount() + stack.getCount();
            return combinedCount <= this.vehicle.getMaxStackSize() && combinedCount <= stack.getMaxStackSize();
         }
      } else {
         return false;
      }
   }

   public final boolean canTakeItem(int slot) {
      return this.vehicle.hasContainer() && (0 <= slot ? slot < this.vehicle.getContainerSize() : false);
   }

   public final void dropContentsOnRemoval() {
      int i = 0;

      for (int var2 = this.inventory.getSlots(); i < var2; i++) {
         ItemStack var10000 = this.inventory.getStackInSlot(i);
         Intrinsics.checkNotNullExpressionValue(var10000, "getStackInSlot(...)");
         ItemStack stack = var10000;
         if (!stack.isEmpty()) {
            this.vehicle.spawnAtLocation(stack, 0.5F);
         }
      }
   }

   @NotNull
   public final LazyOptional<VehicleContainerHandler> itemCapability() {
      LazyOptional var10000 = this.itemHandler;
      Intrinsics.checkNotNullExpressionValue(this.itemHandler, "itemHandler");
      return var10000;
   }

   public final void invalidateItemCapability() {
      this.itemHandler.invalidate();
   }

   public final void reviveItemCapability() {
      this.itemHandler = LazyOptional.of(() -> VehicleInventoryEnergyService.reviveItemCapability$lambda$2(this));
   }

   public final void consumeEnergy(int amount) {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to consume energy of vehicle {}, but it has no energy storage", this.vehicle.getName());
      } else {
         if (this.vehicle.level() instanceof ServerLevel) {
            SyncedEntityEnergyStorage var10000 = this.energyStorage;
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
               var10000 = null;
            }

            var10000.extractEnergy(amount, false);
         }
      }
   }

   public final boolean canConsume(int amount) {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to check if can consume energy of vehicle {}, but it has no energy storage", this.vehicle.getName());
         return false;
      } else {
         return this.vehicle.getEnergy() >= amount;
      }
   }

   public final int energy() {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get energy of vehicle {}, but it has no energy storage", this.vehicle.getName());
         return Integer.MAX_VALUE;
      } else {
         SyncedEntityEnergyStorage var10000 = this.energyStorage;
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
            var10000 = null;
         }

         return var10000.getEnergyStored();
      }
   }

   public final void setEnergy(int energy) {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to set energy of vehicle {}, but it has no energy storage", this.vehicle.getName());
      } else {
         int targetEnergy = Mth.clamp(energy, 0, this.vehicle.getMaxEnergy());
         SyncedEntityEnergyStorage var10001 = this.energyStorage;
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
            var10001 = null;
         }

         if (targetEnergy > var10001.getEnergyStored()) {
            SyncedEntityEnergyStorage var10000 = this.energyStorage;
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
               var10000 = null;
            }

            SyncedEntityEnergyStorage var10002 = this.energyStorage;
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
               var10002 = null;
            }

            var10000.receiveEnergy(targetEnergy - var10002.getEnergyStored(), false);
         } else {
            SyncedEntityEnergyStorage var3 = this.energyStorage;
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
               var3 = null;
            }

            var10001 = this.energyStorage;
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
               var10001 = null;
            }

            var3.extractEnergy(var10001.getEnergyStored() - targetEnergy, false);
         }
      }
   }

   @Nullable
   public final IEnergyStorage getEnergyStorage() {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get energy storage of vehicle {}, but it has no energy storage", this.vehicle.getName());
      }

      SyncedEntityEnergyStorage var10000 = this.energyStorage;
      if (this.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
         var10000 = null;
      }

      return (IEnergyStorage)var10000;
   }

   public final int maxEnergy() {
      int var10000;
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get max energy of vehicle {}, but it has no energy storage", this.vehicle.getName());
         var10000 = Integer.MAX_VALUE;
      } else {
         var10000 = this.vehicle.computed().getMaxEnergy();
      }

      return var10000;
   }

   public final boolean hasEnergyStorage() {
      return this.vehicle.computed().getMaxEnergy() > 0;
   }

   public final void readEnergy(@Nullable Tag tag) {
      if (this.vehicle.hasEnergyStorage() && tag instanceof IntTag) {
         SyncedEntityEnergyStorage var10000 = this.energyStorage;
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
            var10000 = null;
         }

         var10000.deserializeNBT(tag);
      }
   }

   public final void writeEnergy(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      if (this.vehicle.hasEnergyStorage()) {
         SyncedEntityEnergyStorage var10002 = this.energyStorage;
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
            var10002 = null;
         }

         compound.put("Energy", var10002.serializeNBT());
      }
   }

   public final void chargeFromInventory() {
      if (this.vehicle.hasEnergyStorage() && this.vehicle.tickCount % 20 == 0) {
         Iterator var10000 = this.inventory.getItems().iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var1 = var10000;

         while (var1.hasNext()) {
            ItemStack stack = (ItemStack)var1.next();
            int neededEnergy = this.vehicle.getMaxEnergy() - this.vehicle.getEnergy();
            if (neededEnergy <= 0) {
               break;
            }

            Optional energyCap = stack.getCapability(ForgeCapabilities.ENERGY).resolve();
            if (!energyCap.isEmpty()) {
               var10000 = (Iterator)energyCap.get();
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               IEnergyStorage stackEnergy = (IEnergyStorage)var10000;
               int stored = stackEnergy.getEnergyStored();
               if (stored > 0) {
                  int energyToExtract = Math.min(stored, neededEnergy);
                  stackEnergy.extractEnergy(energyToExtract, false);
                  VehicleEntity var8 = this.vehicle;
                  var8.setEnergy(var8.getEnergy() + energyToExtract);
               }
            }
         }
      }
   }

   @NotNull
   public final LazyOptional<IEnergyStorage> energyCapability() {
      return this.energyHandler;
   }

   public final void replaceEnergyCapability(@NotNull LazyOptional<IEnergyStorage> capability) {
      Intrinsics.checkNotNullParameter(capability, "capability");
      this.energyHandler = capability;
   }

   public final void invalidateEnergyCapability() {
      this.energyHandler.invalidate();
   }

   public final void reviveEnergyCapability() {
      this.energyHandler = LazyOptional.of(() -> VehicleInventoryEnergyService.reviveEnergyCapability$lambda$3(this));
   }

   private static final VehicleContainerHandler itemHandler$lambda$0(VehicleInventoryEnergyService this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return this$0.inventory;
   }

   private static final IEnergyStorage energyHandler$lambda$1(VehicleInventoryEnergyService this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      SyncedEntityEnergyStorage var10000 = this$0.energyStorage;
      if (this$0.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
         var10000 = null;
      }

      return (IEnergyStorage)var10000;
   }

   private static final VehicleContainerHandler reviveItemCapability$lambda$2(VehicleInventoryEnergyService this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return this$0.inventory;
   }

   private static final IEnergyStorage reviveEnergyCapability$lambda$3(VehicleInventoryEnergyService this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      SyncedEntityEnergyStorage var10000 = this$0.energyStorage;
      if (this$0.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage");
         var10000 = null;
      }

      return (IEnergyStorage)var10000;
   }
}
