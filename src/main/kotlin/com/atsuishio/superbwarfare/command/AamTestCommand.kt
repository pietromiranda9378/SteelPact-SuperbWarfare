package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.diagnostics.AamTestTargets
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

private fun targetCommand(source: CommandSourceStack, action: () -> String): Int {
    return try {
        val message = action()
        source.sendSuccess({ Component.literal(message) }, false)
        1
    } catch (e: IllegalArgumentException) {
        source.sendFailure(Component.literal(e.message ?: "Cannot create an AAM target here."))
        0
    }
}

val AAM_TEST_COMMAND: LiteralArgumentBuilder<CommandSourceStack> = Commands.literal("test")
    .requires { it.hasPermission(2) }
    .executes {
        targetCommand(it.source) {
            "/sbw test aircraft [64..512] — airborne AAM target (default160m); status; clear."
        }
    }
    .then(
        Commands.literal("aircraft")
            .executes {
                targetCommand(it.source) {
                    AamTestTargets.spawn(it.source.playerOrException, 160)
                }
            }
            .then(
                Commands.argument("distance", IntegerArgumentType.integer(64, 512))
                    .executes {
                        targetCommand(it.source) {
                            AamTestTargets.spawn(it.source.playerOrException, IntegerArgumentType.getInteger(it, "distance"))
                        }
                    }
            )
    )
    .then(
        Commands.literal("status")
            .executes {
                targetCommand(it.source) {
                    AamTestTargets.status(it.source.playerOrException)
                }
            }
    )
    .then(
        Commands.literal("clear")
            .executes {
                targetCommand(it.source) {
                    AamTestTargets.clear(it.source.playerOrException)
                }
            }
    )
