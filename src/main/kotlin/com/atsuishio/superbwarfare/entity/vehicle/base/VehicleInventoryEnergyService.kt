package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage
import com.atsuishio.superbwarfare.capability.energy.VehicleEnergyStorage
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler
import java.util.Optional
import kotlin.jvm.internal.Intrinsics
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemStack
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.util.LazyOptional
import net.minecraftforge.energy.IEnergyStorage

internal class VehicleInventoryEnergyService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   public final val inventory: VehicleContainerHandler
   private final var itemHandler: LazyOptional<VehicleContainerHandler>
   private final lateinit var energyStorage: SyncedEntityEnergyStorage
   private final var energyHandler: LazyOptional<IEnergyStorage>

   init {
      this.vehicle = vehicle
      this.inventory = VehicleContainerHandler(102, this.vehicle)
      this.itemHandler = LazyOptional.of(VehicleInventoryEnergyService::itemHandler$lambda$0)
      val var10001: LazyOptional = LazyOptional.of(VehicleInventoryEnergyService::energyHandler$lambda$1)
      this.energyHandler = var10001
   }

   public fun initializeEnergyStorage() {
      if (this.vehicle.hasEnergyStorage()) {
         this.energyStorage = VehicleEnergyStorage(this.vehicle)
      }
   }

   public fun syncedEnergyStorage(): SyncedEntityEnergyStorage {
      var var10000: SyncedEntityEnergyStorage = this.energyStorage
      if (this.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
         var10000 = null
      }

      return var10000
   }

   public fun replaceEnergyStorage(storage: SyncedEntityEnergyStorage) {
      this.energyStorage = storage
   }

   public fun items(): NonNullList<ItemStack> {
      return this.inventory.getItems()
   }

   public fun resizeItems() {
      val newSize: Int = this.vehicle.getContainerSize()
      val oldSize: Int = this.inventory.getSlots()
      if (newSize != oldSize) {
         val oldStacks: NonNullList = NonNullList.withSize(oldSize, ItemStack.EMPTY)

         for (int i = 0; i < oldSize; i++) {
            oldStacks.set(i, this.inventory.getStackInSlot(i))
         }

         this.inventory.setSize(newSize)
         var var6: Int = 0

         for (int stack = Math.min(oldSize, newSize); i < stack; i++) {
            this.inventory.setStackInSlot(var6, oldStacks.get(var6) as ItemStack)
         }

         if (newSize < oldSize) {
            for (int ix = newSize; ix < oldSize; ix++) {
               val var10000: Any = oldStacks.get(ix)
               val var8: ItemStack = var10000 as ItemStack
               if (!(var10000 as ItemStack).isEmpty()) {
                  this.vehicle.spawnAtLocation(var8, 0.5F)
               }
            }
         }
      }
   }

   public fun getItem(slot: Int): ItemStack {
      if (this.vehicle.hasContainer() && 0 <= slot && slot < this.vehicle.getContainerSize()) {
         val var2: ItemStack = this.inventory.getStackInSlot(slot)
         return var2
      } else {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      }
   }

   public fun removeItem(slot: Int, amount: Int): ItemStack {
      if (this.vehicle.hasContainer() && 0 <= slot && slot < this.vehicle.getContainerSize()) {
         val var3: ItemStack = this.inventory.extractItem(slot, amount, false)
         return var3
      } else {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      }
   }

   public fun setItem(slot: Int, stack: ItemStack) {
      if (this.vehicle.hasContainer() && 0 <= slot && slot < this.vehicle.getContainerSize()) {
         val limit: Int = Math.min(this.vehicle.getMaxStackSize(), stack.getMaxStackSize())
         if (!stack.isEmpty() && stack.getCount() > limit) {
            Mod.LOGGER.warn("try inserting ItemStack {} exceeding the maximum stack size: {}, clamped to {}", stack.getItem(), limit, limit)
            stack.setCount(limit)
         }

         this.inventory.setStackInSlot(slot, stack)
      }
   }

   public fun publishChanged() {
      if (!this.vehicle.level().isClientSide) {
         val var10000: VehicleContainerHandler = this.itemHandler.resolve().orElse(null) as VehicleContainerHandler
         if (var10000 != null) {
            val var2: VehicleEntity = this.vehicle
            val var10001: CompoundTag = var10000.serializeNBT()
            var2.publishVehicleInventorySnapshot$superbwarfare(var10001)
         }
      }
   }

   public fun clear() {
      this.inventory.clear()
   }

   public fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      if (this.vehicle.hasContainer() && 0 <= slot && slot < this.vehicle.getContainerSize()) {
         val var10000: ItemStack = this.inventory.getStackInSlot(slot)
         if (!var10000.isEmpty() && var10000.getItem() != stack.getItem()) {
            return false
         } else {
            val combinedCount: Int = var10000.getCount() + stack.getCount()
            return combinedCount <= this.vehicle.getMaxStackSize() && combinedCount <= stack.getMaxStackSize()
         }
      } else {
         return false
      }
   }

   public fun canTakeItem(slot: Int): Boolean {
      return this.vehicle.hasContainer() && 0 <= slot && slot < this.vehicle.getContainerSize()
   }

   public fun dropContentsOnRemoval() {
      var i: Int = 0

      for (int var2 = this.inventory.getSlots(); i < var2; i++) {
         val var10000: ItemStack = this.inventory.getStackInSlot(i)
         if (!var10000.isEmpty()) {
            this.vehicle.spawnAtLocation(var10000, 0.5F)
         }
      }
   }

   public fun itemCapability(): LazyOptional<VehicleContainerHandler> {
      val var10000: LazyOptional = this.itemHandler
      return var10000
   }

   public fun invalidateItemCapability() {
      this.itemHandler.invalidate()
   }

   public fun reviveItemCapability() {
      this.itemHandler = LazyOptional.of(VehicleInventoryEnergyService::reviveItemCapability$lambda$2)
   }

   public fun consumeEnergy(amount: Int) {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to consume energy of vehicle {}, but it has no energy storage", this.vehicle.getName())
      } else {
         if (this.vehicle.level() is ServerLevel) {
            var var10000: SyncedEntityEnergyStorage = this.energyStorage
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
               var10000 = null
            }

            var10000.extractEnergy(amount, false)
         }
      }
   }

   public fun canConsume(amount: Int): Boolean {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to check if can consume energy of vehicle {}, but it has no energy storage", this.vehicle.getName())
         return false
      } else {
         return this.vehicle.getEnergy() >= amount
      }
   }

   public fun energy(): Int {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get energy of vehicle {}, but it has no energy storage", this.vehicle.getName())
         return Integer.MAX_VALUE
      } else {
         var var10000: SyncedEntityEnergyStorage = this.energyStorage
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
            var10000 = null
         }

         return var10000.getEnergyStored()
      }
   }

   public fun setEnergy(energy: Int) {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to set energy of vehicle {}, but it has no energy storage", this.vehicle.getName())
      } else {
         val targetEnergy: Int = Mth.clamp(energy, 0, this.vehicle.getMaxEnergy())
         var var10001: SyncedEntityEnergyStorage = this.energyStorage
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
            var10001 = null
         }

         if (targetEnergy > var10001.getEnergyStored()) {
            var var10000: SyncedEntityEnergyStorage = this.energyStorage
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
               var10000 = null
            }

            var var10002: SyncedEntityEnergyStorage = this.energyStorage
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
               var10002 = null
            }

            var10000.receiveEnergy(targetEnergy - var10002.getEnergyStored(), false)
         } else {
            var var3: SyncedEntityEnergyStorage = this.energyStorage
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
               var3 = null
            }

            var10001 = this.energyStorage
            if (this.energyStorage == null) {
               Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
               var10001 = null
            }

            var3.extractEnergy(var10001.getEnergyStored() - targetEnergy, false)
         }
      }
   }

   public fun getEnergyStorage(): IEnergyStorage? {
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get energy storage of vehicle {}, but it has no energy storage", this.vehicle.getName())
      }

      var var10000: SyncedEntityEnergyStorage = this.energyStorage
      if (this.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
         var10000 = null
      }

      return var10000 as IEnergyStorage
   }

   public fun maxEnergy(): Int {
      val var10000: Int
      if (!this.vehicle.hasEnergyStorage()) {
         Mod.LOGGER.warn("Trying to get max energy of vehicle {}, but it has no energy storage", this.vehicle.getName())
         var10000 = Integer.MAX_VALUE
      } else {
         var10000 = this.vehicle.computed().getMaxEnergy()
      }

      return var10000
   }

   public fun hasEnergyStorage(): Boolean {
      return this.vehicle.computed().getMaxEnergy() > 0
   }

   public fun readEnergy(tag: Tag?) {
      if (this.vehicle.hasEnergyStorage() && tag is IntTag) {
         var var10000: SyncedEntityEnergyStorage = this.energyStorage
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
            var10000 = null
         }

         var10000.deserializeNBT(tag)
      }
   }

   public fun writeEnergy(compound: CompoundTag) {
      if (this.vehicle.hasEnergyStorage()) {
         var var10002: SyncedEntityEnergyStorage = this.energyStorage
         if (this.energyStorage == null) {
            Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
            var10002 = null
         }

         compound.put("Energy", var10002.serializeNBT())
      }
   }

   public fun chargeFromInventory() {
      if (this.vehicle.hasEnergyStorage() && this.vehicle.tickCount % 20 == 0) {
         var var10000: java.util.Iterator = this.inventory.getItems().iterator()
         val var1: java.util.Iterator = var10000

         while (var1.hasNext()) {
            val stack: ItemStack = var1.next() as ItemStack
            val neededEnergy: Int = this.vehicle.getMaxEnergy() - this.vehicle.getEnergy()
            if (neededEnergy <= 0) {
               break
            }

            val energyCap: Optional = stack.getCapability(ForgeCapabilities.ENERGY).resolve()
            if (!energyCap.isEmpty()) {
               var10000 = (java.util.Iterator)energyCap.get()
               val stackEnergy: IEnergyStorage = var10000 as IEnergyStorage
               val stored: Int = (var10000 as IEnergyStorage).getEnergyStored()
               if (stored > 0) {
                  val energyToExtract: Int = Math.min(stored, neededEnergy)
                  stackEnergy.extractEnergy(energyToExtract, false)
                  this.vehicle.setEnergy(this.vehicle.getEnergy() + energyToExtract)
               }
            }
         }
      }
   }

   public fun energyCapability(): LazyOptional<IEnergyStorage> {
      return this.energyHandler
   }

   public fun replaceEnergyCapability(capability: LazyOptional<IEnergyStorage>) {
      this.energyHandler = capability
   }

   public fun invalidateEnergyCapability() {
      this.energyHandler.invalidate()
   }

   public fun reviveEnergyCapability() {
      this.energyHandler = LazyOptional.of(VehicleInventoryEnergyService::reviveEnergyCapability$lambda$3)
   }

   @JvmStatic
   fun `itemHandler$lambda$0`(`this$0`: VehicleInventoryEnergyService): VehicleContainerHandler {
      return `this$0`.inventory
   }

   @JvmStatic
   fun `energyHandler$lambda$1`(`this$0`: VehicleInventoryEnergyService): IEnergyStorage {
      var var10000: SyncedEntityEnergyStorage = `this$0`.energyStorage
      if (`this$0`.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
         var10000 = null
      }

      return var10000 as IEnergyStorage
   }

   @JvmStatic
   fun `reviveItemCapability$lambda$2`(`this$0`: VehicleInventoryEnergyService): VehicleContainerHandler {
      return `this$0`.inventory
   }

   @JvmStatic
   fun `reviveEnergyCapability$lambda$3`(`this$0`: VehicleInventoryEnergyService): IEnergyStorage {
      var var10000: SyncedEntityEnergyStorage = `this$0`.energyStorage
      if (`this$0`.energyStorage == null) {
         Intrinsics.throwUninitializedPropertyAccessException("energyStorage")
         var10000 = null
      }

      return var10000 as IEnergyStorage
   }
}
