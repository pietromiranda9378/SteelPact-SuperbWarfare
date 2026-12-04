package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.player.Player
import net.minecraftforge.client.settings.IKeyConflictContext

public object VehicleKeyConflictContext : IKeyConflictContext {
   public open fun isActive(): Boolean {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (minecraft.screen != null || !minecraft.isWindowActive()) {
         return false
      } else if (minecraft.player == null) {
         return false
      } else {
         val player: LocalPlayer = minecraft.player
         if (minecraft.player.isAlive() && !player.isSpectator()) {
            return player.getVehicle() is VehicleEntity || this.controlsLinkedMonitor(player as Player)
         } else {
            return false
         }
      }
   }

   public open fun conflicts(other: IKeyConflictContext): Boolean {
      return other === this
   }

   private fun controlsLinkedMonitor(player: Player): Boolean {
      return VehicleControlProfile.Companion.controlsLinkedDrone(player)
   }
}
