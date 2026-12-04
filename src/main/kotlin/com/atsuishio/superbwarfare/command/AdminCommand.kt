package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutSnapshots
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.brigadier.builder.ArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

val ADMIN_COMMAND: ArgumentBuilder<CommandSourceStack, *> = Commands.literal("admin")
    .requires { it.hasPermission(2) }
    .then(
        Commands.literal("reload").executes { context ->
            val source = context.source
            try {
                val player = source.playerOrException
                val vehicle = requireNotNull(player.vehicle as? VehicleEntity) { "Sit in an aircraft first." }
                val message = AircraftLoadoutSnapshots.restore(player, vehicle)
                source.sendSuccess({ Component.literal(message) }, true)
                1
            } catch (e: IllegalArgumentException) {
                source.sendFailure(Component.literal(e.message ?: "Cannot reload this aircraft."))
                0
            }
        }
    )
