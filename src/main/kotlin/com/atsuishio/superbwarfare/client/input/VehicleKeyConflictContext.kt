package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.player.Player
import net.minecraftforge.client.settings.IKeyConflictContext

object VehicleKeyConflictContext : IKeyConflictContext {
    override fun isActive(): Boolean {
        val minecraft = Minecraft.getInstance()
        if (minecraft.screen != null || !minecraft.isWindowActive) {
            return false
        }
        val player = minecraft.player ?: return false
        if (!player.isAlive || player.isSpectator) {
            return false
        }
        return player.vehicle is VehicleEntity || controlsLinkedMonitor(player)
    }

    override fun conflicts(other: IKeyConflictContext): Boolean = other === this

    private fun controlsLinkedMonitor(player: Player): Boolean {
        return VehicleControlProfile.controlsLinkedDrone(player)
    }
}
