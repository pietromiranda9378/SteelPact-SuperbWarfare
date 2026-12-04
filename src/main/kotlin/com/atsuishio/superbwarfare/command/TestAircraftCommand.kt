package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.diagnostics.TestAircraftManager
import com.atsuishio.superbwarfare.diagnostics.TestAircraftRoster
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

private fun testAircraftCommand(source: CommandSourceStack, action: () -> String): Int {
    return try {
        val message = action()
        source.sendSuccess({ Component.literal(message) }, false)
        1
    } catch (e: IllegalArgumentException) {
        source.sendFailure(Component.literal(e.message ?: "Cannot spawn test aircraft here."))
        0
    }
}

private fun usage(): String {
    return "/sbw test <old|coldwar|modern> <fighter|attacker|bomber> <distance 0-1000> [amount 1-5]; /sbw test terminate" +
        if (DebugFeaturePolicy.allowsDebugTools()) "; /sbw test aircraft|status|clear (AAM target)" else ""
}

private fun spawn(
    context: CommandContext<CommandSourceStack>,
    era: TestAircraftRoster.Era,
    role: TestAircraftRoster.Role,
    amount: Int,
): Int {
    return testAircraftCommand(context.source) {
        TestAircraftManager.spawn(
            context.source,
            era,
            role,
            IntegerArgumentType.getInteger(context, "distance"),
            amount,
        )
    }
}

private fun roleBranch(era: TestAircraftRoster.Era, role: TestAircraftRoster.Role): ArgumentBuilder<CommandSourceStack, *> {
    return Commands.literal(role.id)
        .then(
            Commands.argument("distance", IntegerArgumentType.integer(0, 1000))
                .executes { spawn(it, era, role, 1) }
                .then(
                    Commands.argument("amount", IntegerArgumentType.integer(1, 5))
                        .executes { spawn(it, era, role, IntegerArgumentType.getInteger(it, "amount")) }
                )
        )
}

val TEST_AIRCRAFT_COMMAND: ArgumentBuilder<CommandSourceStack, *> = Commands.literal("test")
    .requires { it.hasPermission(2) }
    .executes { testAircraftCommand(it.source) { usage() } }
    .then(
        Commands.literal("terminate")
            .executes { testAircraftCommand(it.source) { TestAircraftManager.terminate(it.source.server) } }
    )
    .also { test ->
        for (era in TestAircraftRoster.Era.entries) {
            val node = Commands.literal(era.id)
            for (role in TestAircraftRoster.Role.entries) {
                node.then(roleBranch(era, role))
            }
            test.then(node)
        }
    }
