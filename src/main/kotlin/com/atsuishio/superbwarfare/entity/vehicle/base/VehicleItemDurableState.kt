package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag

internal object VehicleItemDurableState {
   public const val INITIAL_BOARDING_APPLIED: String = "InitialPassengerReloadProgressApplied"
   public final val keys: Set<String> =
      SetsKt.setOf(
         new java.lang.String[]{
            "Override",
            "Health",
            "WeaponState",
            "InitialPassengerReloadProgressApplied",
            "TurretHealth",
            "LeftWheelHealth",
            "RightWheelHealth",
            "MainEngineHealth",
            "SubEngineHealth",
            "TurretDamaged",
            "LeftWheelDamaged",
            "RightWheelDamaged",
            "MainEngineDamaged",
            "SubEngineDamaged",
            "SBWModuleStates",
            "DogTagIcon",
            "SelectedWeapon",
            "SecondaryWeapon",
            "Energy",
            "Inventory",
            "BvpSpentEraBricks"
         }
      )

   public fun validBoardingMarker(state: CompoundTag): Boolean {
      val var10000: Tag = state.get("InitialPassengerReloadProgressApplied")
      if (var10000 == null) {
         return true
      } else {
         if (var10000 is ByteTag) {
            val var3: Byte = (var10000 as ByteTag).getAsByte()
            if (0 <= var3 && var3 < 2) {
               return true
            }
         }

         return false
      }
   }

   public fun project(state: CompoundTag): CompoundTag {
      val var2: CompoundTag = CompoundTag()
      val durable: CompoundTag = var2

      for (java.lang.String key : keys) {
         val var10000: Tag = state.get(key)
         if (var10000 != null) {
            durable.put(key, var10000.copy())
         }
      }

      return var2
   }

   public fun forRestore(validatedState: CompoundTag, armsOnFirstBoarding: Boolean): CompoundTag {
      val var3: CompoundTag = this.project(validatedState)
      if (armsOnFirstBoarding && !var3.contains("InitialPassengerReloadProgressApplied")) {
         var3.putBoolean("InitialPassengerReloadProgressApplied", true)
      }

      return var3
   }
}
