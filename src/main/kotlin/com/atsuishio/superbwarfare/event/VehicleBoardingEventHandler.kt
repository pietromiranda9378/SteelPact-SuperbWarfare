package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.Mod as ModEntry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraftforge.event.entity.player.PlayerInteractEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = ModEntry.MODID)
object VehicleBoardingEventHandler {
    @SubscribeEvent
    fun interact(event: PlayerInteractEvent.EntityInteract) {
        forward(event, event.target)
    }

    @SubscribeEvent
    fun interactAt(event: PlayerInteractEvent.EntityInteractSpecific) {
        forward(event, event.target)
    }

    private fun forward(event: PlayerInteractEvent, target: Entity) {
        val player = event.entity
        if (player.isPassenger || player.isShiftKeyDown) return
        val vehicle = target.vehicle as? VehicleEntity ?: return
        if (vehicle.hidePassenger(target)) {
            event.cancellationResult = vehicle.interact(player, event.hand)
            event.isCanceled = true
        }
    }
}
