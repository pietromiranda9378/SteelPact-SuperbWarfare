package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmPolicy
import com.atsuishio.superbwarfare.data.gun.GunData.Companion.from
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.GunEventHandler.tryStartReload
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.network.chat.Component

object ReloadMessage : ServerPacketPayload() {
    override fun PayloadContext.handler() {
        val player = sender()
        val vehicle = player.vehicle

        if (vehicle is VehicleEntity && vehicle.hasWeapon(vehicle.getSeatIndex(player))) {
            val seat = vehicle.getSeatIndex(player)
            val weaponName = vehicle.getGunName(seat)
            val gunData = vehicle.getGunData(seat)
            if (AircraftCountermeasures.isAircraft(vehicle)
                && gunData != null
                && !AircraftRearmPolicy.isIntegratedAircraftGun(vehicle, weaponName, gunData)
            ) {
                player.displayClientMessage(
                    Component.literal("Suspended aircraft munitions cannot be reloaded in flight — land and stop to re-arm."),
                    true
                )
                return
            }
            vehicle.modifyGunData(seat) { data -> tryStartReload(vehicle.ammoSupplier, data) }
            return
        }

        val stack = player.mainHandItem
        if (stack.item !is GunItem) return
        tryStartReload(player, from(stack))
    }
}
