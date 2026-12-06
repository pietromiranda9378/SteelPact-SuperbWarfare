package com.atsuishio.superbwarfare.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.ChatFormatting
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer

object ActiveProjectileReductionNotice {

    private const val MUTE_KEY = "superbwarfare:mute_projectile_reduction_notice"
    private const val TEXT = "commands.superbwarfare.projectile_reduction"
    private const val COMMAND = "/sbw projectile_reduction"

    val command: LiteralArgumentBuilder<CommandSourceStack> = Commands.literal("projectile_reduction")
        .requires { source ->
            source.player?.let { source.server.playerList.isOp(it.gameProfile) } ?: false
        }
        .then(Commands.literal("mute").executes { setPreference(it.source, true) })
        .then(Commands.literal("unmute").executes { setPreference(it.source, false) })

    @JvmStatic
    fun started(server: MinecraftServer) {
        val notice = message()
        val players = server.playerList
        for (player in players.players) {
            if (players.isOp(player.gameProfile) && !muted(player.persistentData)) {
                player.sendSystemMessage(notice)
            }
        }
    }

    internal fun message(): Component {
        val mute = Component.translatable("$TEXT.mute_button").withStyle {
            it.withColor(ChatFormatting.AQUA)
                .withUnderlined(true)
                .withClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, "$COMMAND mute"))
        }
        return Component.translatable("$TEXT.started", mute)
    }

    internal fun muted(data: CompoundTag): Boolean {
        return data.getCompound("PlayerPersisted").getBoolean(MUTE_KEY)
    }

    internal fun setMuted(data: CompoundTag, mute: Boolean) {
        val persisted = data.getCompound("PlayerPersisted")
        if (mute) {
            persisted.putBoolean(MUTE_KEY, true)
            data.put("PlayerPersisted", persisted)
        } else {
            persisted.remove(MUTE_KEY)
        }
    }

    private fun setPreference(source: CommandSourceStack, mute: Boolean): Int {
        setMuted(source.playerOrException.persistentData, mute)
        val key = if (mute) "$TEXT.muted" else "$TEXT.unmuted"
        source.sendSuccess({ Component.translatable(key) }, false)
        return 1
    }
}
