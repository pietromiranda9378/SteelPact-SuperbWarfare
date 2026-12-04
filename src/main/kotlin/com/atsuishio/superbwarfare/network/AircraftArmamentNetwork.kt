package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.network.message.receive.AircraftArmamentStateMessage
import com.atsuishio.superbwarfare.network.message.send.AircraftArmamentRequestMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.minecraft.client.Minecraft
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object AircraftArmamentNetwork {
    const val MAX_REQUEST_CHARS = 16_384
    const val MAX_SNAPSHOT_CHARS = 786_432
    private const val WARN_INTERVAL_NANOS = 5_000_000_000L

    private val epochs = mutableMapOf<UUID, Long>()
    private val lastReceiveWarnNanos = HashMap<String, Long>()
    private var connection: Any? = null
    private var sequence = 0L

    @JvmStatic
    fun resetClient() {
        epochs.clear()
        lastReceiveWarnNanos.clear()
        connection = null
        sequence = 0L
    }

    private fun warnThrottled(reasonKey: String, message: String, vararg args: Any?) {
        val now = System.nanoTime()
        val last = lastReceiveWarnNanos[reasonKey]
        if (last == null || now - last >= WARN_INTERVAL_NANOS) {
            lastReceiveWarnNanos[reasonKey] = now
            Mod.LOGGER.warn(message, *args)
        }
    }

    @JvmStatic
    fun request(operation: String, vehicle: UUID, payload: JsonObject): Boolean {
        val minecraft = Minecraft.getInstance()
        val level = minecraft.level ?: return false
        val current = minecraft.connection ?: return false
        if (connection != current) {
            resetClient()
            connection = current
        }

        val json = payload.toString()
        check(json.length <= MAX_REQUEST_CHARS) {
            "Aircraft armament request '$operation' for $vehicle exceeds $MAX_REQUEST_CHARS chars (${json.length})"
        }

        val epoch = epochs[vehicle] ?: 0L
        sequence++
        MinecraftUtil.sendPacketToServer(
            AircraftArmamentRequestMessage(
                vehicle = vehicle,
                dimension = level.dimension().location(),
                epoch = epoch,
                sequence = sequence,
                operation = operation,
                payloadJson = json,
            )
        )
        return true
    }

    @JvmStatic
    fun receive(payload: JsonObject) {
        val rawVehicle = payload.get("Vehicle")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
        val vehicle = try {
            if (rawVehicle == null) {
                throw IllegalArgumentException("missing Vehicle UUID")
            }
            UUID.fromString(rawVehicle)
        } catch (e: RuntimeException) {
            warnThrottled(
                "bad_vehicle_id",
                "Dropped aircraft armament reply with invalid Vehicle id '{}': {}",
                rawVehicle,
                e.message,
            )
            return
        }

        val minecraft = Minecraft.getInstance()
        val current = minecraft.connection ?: return
        if (connection != current) {
            resetClient()
            connection = current
        }
        val level = minecraft.level ?: return
        val replyDim = payload.get("Dimension")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
        val currentDim = level.dimension().location().toString()
        if (replyDim != currentDim) {
            warnThrottled(
                "wrong_dimension",
                "Dropped aircraft armament reply for {} in dimension '{}' (client is in '{}')",
                vehicle,
                replyDim,
                currentDim,
            )
            return
        }

        payload.get("Epoch")?.let { epochs[vehicle] = it.asLong }
        AircraftArmamentClient.receive(payload)
    }

    @JvmStatic
    fun send(player: ServerPlayer, payload: JsonObject) {
        val text = payload.toString()
        require(text.length <= MAX_SNAPSHOT_CHARS) { "Aircraft snapshot exceeds schema limit" }
        MinecraftUtil.sendPacketTo(player, AircraftArmamentStateMessage(text))
    }

    fun parseRequest(text: String): JsonObject? {
        if (text.length > MAX_REQUEST_CHARS) return null
        var depth = 0
        var quoted = false
        var escaped = false
        for (i in 0 until text.length) {
            val ch = text[i]
            if (quoted) {
                if (escaped) {
                    escaped = false
                } else if (ch == '\\') {
                    escaped = true
                } else if (ch == '"') {
                    quoted = false
                }
            } else {
                when (ch) {
                    '"' -> quoted = true
                    '{', '[' -> {
                        depth++
                        if (depth > 8) return null
                    }
                    '}', ']' -> depth--
                }
            }
        }
        return runCatching { JsonParser.parseString(text).asJsonObject }.getOrNull()
    }
}
