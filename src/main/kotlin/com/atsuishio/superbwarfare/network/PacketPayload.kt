package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.Mod
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Supplier

typealias PayloadContext = Supplier<NetworkEvent.Context>

sealed class PacketPayload {
    abstract fun handleInternal(message: PacketPayload, context: PayloadContext)
    abstract fun PayloadContext.handler()
}

abstract class ServerPacketPayload : PacketPayload() {
    fun PayloadContext.sender() = get().sender as ServerPlayer

    override fun handleInternal(
        message: PacketPayload,
        context: PayloadContext,
    ) {
        with(context.get()) {
            val registered = NetworkPacketManifest.schemaFor(message::class.java)
            if (registered.schema.direction != PacketDirection.PLAY_TO_SERVER) {
                NetworkTelemetry.recordReject(registered, PacketRejectReason.WRONG_DIRECTION)
                packetHandled = true
                return
            }

            val player = sender
            if (player == null) {
                NetworkTelemetry.recordReject(registered, PacketRejectReason.MISSING_SENDER)
                packetHandled = true
                return
            }

            when (NetworkPacketGuard.check(player, registered)) {
                PacketAdmission.ADMIT -> {
                    if (!NetworkTelemetry.tryEnqueue(registered)) {
                        player.connection.disconnect(
                            Component.literal("Superb Warfare network work queue is overloaded; reconnect after recovery.")
                        )
                        packetHandled = true
                        return
                    }
                    val queuedAt = System.nanoTime()
                    enqueueWork {
                        val startedAt = System.nanoTime()
                        try {
                            with(message) { context.handler() }
                        } catch (t: Throwable) {
                            PacketFailureLog.report("server", message, t)
                        } finally {
                            NetworkTelemetry.recordHandled(registered, queuedAt, startedAt)
                        }
                    }
                    packetHandled = true
                }

                PacketAdmission.DROP -> {
                    NetworkTelemetry.recordReject(registered, PacketRejectReason.RATE_LIMIT)
                    packetHandled = true
                }

                PacketAdmission.FLOOD -> {
                    NetworkTelemetry.recordReject(registered, PacketRejectReason.RATE_LIMIT)
                    player.connection.disconnect(
                        Component.literal("Superb Warfare rejected an excessive packet rate.")
                    )
                    packetHandled = true
                }
            }
        }
    }
}

abstract class ClientPacketPayload : PacketPayload() {
    override fun handleInternal(message: PacketPayload, context: PayloadContext) {
        with(context.get()) {
            val registered = NetworkPacketManifest.schemaFor(message::class.java)
            if (registered.schema.direction != PacketDirection.PLAY_TO_CLIENT) {
                NetworkTelemetry.recordReject(registered, PacketRejectReason.WRONG_DIRECTION)
                packetHandled = true
                return
            }

            if (!NetworkTelemetry.tryEnqueue(registered)) {
                networkManager.disconnect(
                    Component.literal("Superb Warfare client network work queue is overloaded; reconnect after recovery.")
                )
                packetHandled = true
                return
            }

            val queuedAt = System.nanoTime()
            enqueueWork {
                val startedAt = System.nanoTime()
                try {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                        DistExecutor.SafeRunnable { with(message) { context.handler() } }
                    }
                } catch (t: Throwable) {
                    PacketFailureLog.report("client", message, t)
                } finally {
                    NetworkTelemetry.recordHandled(registered, queuedAt, startedAt)
                }
            }
            packetHandled = true
        }
    }
}

internal object PacketFailureLog {
    private const val INTERVAL_NANOS = 10_000_000_000L
    private val last = ConcurrentHashMap<Class<*>, Long>()

    fun report(side: String, message: PacketPayload, failure: Throwable) {
        val now = System.nanoTime()
        val previous = last[message::class.java]
        if (previous == null || now - previous >= INTERVAL_NANOS) {
            last[message::class.java] = now
            Mod.LOGGER.error(
                "Superb Warfare {} packet handler {} failed (repeats suppressed for 10 s)",
                side,
                message::class.java.simpleName,
                failure
            )
        }
    }
}