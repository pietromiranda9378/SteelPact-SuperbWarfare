package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import kotlin.enums.EnumEntries
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

public enum class VehicleControlProfile {
   LAND,
   PLANE,
   HELICOPTER,
   DRONE   @JvmStatic
   public VehicleControlProfile.Companion Companion = VehicleControlProfile.Companion(null);

   @JvmStatic
   fun getEntries(): EnumEntries<VehicleControlProfile> {
      return $ENTRIES
   }

   public companion object {
      public fun resolve(player: Player): VehicleControlProfile? {
         if (player.isAlive() && !player.isSpectator()) {
            val var3: Entity = player.getVehicle()
            val vehicle: VehicleEntity = var3 as? VehicleEntity
            if ((var3 as? VehicleEntity) == null || (var3 as? VehicleEntity).getFirstPassenger() != player) {
               return if (this.controlsLinkedDrone(player)) VehicleControlProfile.DRONE else null
            } else {
               return if (!vehicle.isRemoved() && !vehicle.isWreck()) this.classify(vehicle.getVehicleType(), vehicle.isFixedWingFlightVehicle()) else null
            }
         } else {
            return null
         }
      }

      public fun classify(type: VehicleType?, fixedWing: Boolean): VehicleControlProfile {
         return if (!fixedWing && type != VehicleType.AIRPLANE)
            (
               if (type === VehicleType.HELICOPTER)
                  VehicleControlProfile.HELICOPTER
                  else
                  (if (type === VehicleType.DRONE) VehicleControlProfile.DRONE else VehicleControlProfile.LAND)
            )
            else
            VehicleControlProfile.PLANE
      }

      public fun controlsLinkedDrone(player: Player): Boolean {
         val stack: ItemStack = player.getMainHandItem()
         if (!stack.is(ModItems.MONITOR.get() as Item)) {
            return false
         } else {
            val var10000: CompoundTag = stack.getTag()
            if (var10000 == null) {
               return false
            } else if (var10000.getBoolean("Using") && var10000.getBoolean("Linked")) {
               val var5: Level = player.level()
               val var10001: java.lang.String = var10000.getString("LinkedDrone")
               val var6: DroneEntity = EntityFindUtil.findDrone(var5, var10001)
               if (var6 == null) {
                  return false
               } else {
                  return !var6.isRemoved() && !var6.isWreck()
               }
            } else {
               return false
            }
         }
      }
   }
}
