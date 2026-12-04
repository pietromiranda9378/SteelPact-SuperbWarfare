package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object VehiclePassengerCamera {
    private var priorView: CameraType? = null

    @SubscribeEvent
    fun tick(event: ClientTickEvent) {
        if (event.phase === Phase.END) {
            enforce()
        }
    }

    @JvmStatic
    fun enforce() {
        val mc = Minecraft.getInstance()
        val player = mc.player
        val vehicle = player?.vehicle as? VehicleEntity
        val index = if (vehicle != null && player != null) vehicle.getSeatIndex(player) else -1
        val seat = vehicle?.getSeat(index)
        if (seat != null && transportPassengerView(vehicle.vehicleType, index, seat.weapons().isNotEmpty())) {
            if (priorView == null) {
                priorView = mc.options.cameraType
            }
            if (mc.options.cameraType === CameraType.FIRST_PERSON) {
                mc.options.cameraType = CameraType.THIRD_PERSON_BACK
            }
        } else {
            priorView?.let { mc.options.cameraType = it }
            priorView = null
        }
    }
}

internal fun transportPassengerView(type: VehicleType?, seatIndex: Int, armed: Boolean): Boolean {
    return (type == VehicleType.TANK || type == VehicleType.APC) && seatIndex > 0 && !armed
}
