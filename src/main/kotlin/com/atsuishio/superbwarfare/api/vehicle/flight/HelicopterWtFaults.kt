package com.atsuishio.superbwarfare.api.vehicle.flight

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object HelicopterWtFaults {
    private val LOGGER: Logger = LogManager.getLogger("HelicopterWtSuite")

    @JvmStatic
    fun report(vehicle: Entity, key: String, what: String, consequence: String) {
        val id = vehicle.type.descriptionId
        if (!HelicopterWtFaultLog.first(id, key)) return
        val text = HelicopterWtFaultLog.text(id, what, consequence)
        LOGGER.error(text)
        val line = Component.literal("[BVP] $text").withStyle(ChatFormatting.RED)
        for (passenger in vehicle.passengers) {
            (passenger as? Player)?.displayClientMessage(line, false)
        }
    }
}
