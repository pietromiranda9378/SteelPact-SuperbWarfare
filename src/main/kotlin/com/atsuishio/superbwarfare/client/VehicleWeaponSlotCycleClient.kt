package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.CycleVehicleWeaponSlotMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleWeaponSlotCycleClient {
   private final var observedConnection: ClientPacketListener?
   private final var nextSequence: Long

   @JvmOverloads
   @JvmStatic
   public fun request(slot: VehicleWeaponSlot, direction: Int = 1): Boolean {
      if (direction != -1 && direction != 1) {
         return false
      } else {
         val minecraft: Minecraft = Minecraft.getInstance()
         if (minecraft.player == null) {
            return false
         } else {
            val player: LocalPlayer = minecraft.player
            val seatIndex: Entity = minecraft.player.getVehicle()
            val var10000: VehicleEntity = seatIndex as? VehicleEntity
            if ((seatIndex as? VehicleEntity) == null) {
               return false
            } else {
               val var8: ClientPacketListener = minecraft.getConnection()
               if (var8 == null) {
                  return false
               } else {
                  val var7: Int = var10000.getSeatIndex(player as Entity)
                  if (player.isAlive()
                     && !player.isSpectator()
                     && !player.isRemoved()
                     && !var10000.isRemoved()
                     && !var10000.isWreck()
                     && var10000.level() === player.level()
                     && var7 >= 0
                     && var10000.getNthEntity(var7) === player) {
                     if (observedConnection != var8) {
                        observedConnection = var8
                        nextSequence = 0L
                     }

                     if (nextSequence == java.lang.Long.MAX_VALUE) {
                        return false
                     } else {
                        nextSequence++
                        val var10002: Int = var10000.getId()
                        val var10003: UUID = var10000.getUUID()
                        val var10004: ResourceLocation = var10000.level().dimension().location()
                        MinecraftUtil.sendPacketToServer(CycleVehicleWeaponSlotMessage(var10002, var10003, var10004, var7, slot, nextSequence, direction))
                        return true
                     }
                  } else {
                     return false
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun clear() {
      observedConnection = null
      nextSequence = 0L
   }

   @JvmOverloads
   @JvmStatic
   fun request(slot: VehicleWeaponSlot): Boolean {
      return request$default(slot, 0, 2, null)
   }
}
