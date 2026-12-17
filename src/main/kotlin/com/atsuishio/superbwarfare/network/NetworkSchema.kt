package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.Mod
import net.minecraft.server.level.ServerPlayer
import java.util.WeakHashMap

enum class PacketDirection {
    PLAY_TO_CLIENT,
    PLAY_TO_SERVER,
}

enum class PacketDelivery {
    EXACT_EVENT,
    RELIABLE_EDGE,
    LATEST_SNAPSHOT,
    BULK_STATE,
    REPLACEABLE_PRESENTATION,
}

enum class PacketPriority {
    P0,
    P1,
    P2,
    P3,
}

enum class PacketAdmission {
    ADMIT,
    DROP,
    FLOOD,
}

data class PacketCodecLimits(
    val maxWireBytes: Int,
    val maxCollectionElements: Int,
    val maxStringChars: Int,
    val maxNbtBytes: Int,
    val maxCompressedBytes: Int,
    val maxDecompressedBytes: Int,
)

data class PacketSchema(
    val id: Int,
    val direction: PacketDirection,
    val sinceSchemaVersion: Int,
    val limits: PacketCodecLimits,
    val delivery: PacketDelivery,
    val priority: PacketPriority,
    val handlerOwner: String,
    val feature: String,
    val ratePerSecond: Int = 0,
    val burst: Int = 0,
)

data class RegisteredPacketSchema(
    val schema: PacketSchema,
    val type: Class<out PacketPayload>,
)

object PacketLimitProfiles {
    val NATIVE_PROJECTILE_EVENTS = PacketCodecLimits(3073, 64, 1, 0, 0, 0)
    val FAR_TERRAIN = PacketCodecLimits(1_048_576, 2048, 256, 0, 0, 0)
    val FAR_TERRAIN_CONTROL = PacketCodecLimits(32_768, 2048, 256, 0, 0, 0)
    val AIRCRAFT_REQUEST = PacketCodecLimits(65_536, 32, 16_384, 0, 0, 0)
    val AIRCRAFT_STATE = PacketCodecLimits(1_048_576, 32, 262_144, 0, 0, 0)
    val FAR_RENDER = PacketCodecLimits(262_144, 256, 8192, 0, 0, 0)
    val TINY = PacketCodecLimits(8192, 64, 256, 0, 0, 0)
    val CONTROL = PacketCodecLimits(32_768, 512, 512, 0, 0, 0)
    val PRESENTATION = PacketCodecLimits(131_072, 2048, 2048, 0, 0, 0)
    val FIRED_VISUAL = PacketCodecLimits(131_072, 2048, 2048, 16_384, 0, 0)
    val NBT_STATE = PacketCodecLimits(524_288, 2048, 512, 262_144, 0, 0)
    val CONTACT_STATE = PacketCodecLimits(1_048_576, 2048, 512, 131_072, 0, 0)
    val DATASET = PacketCodecLimits(1_048_576, 4096, 512, 0, 1_048_576, 16_777_216)
    val DETACHED_ROUNDS = PacketCodecLimits(131_072, 16, 256, 0, 0, 0)
}

object NetworkPacketManifest {
    const val PROTOCOL_VERSION = 67
    const val EXPECTED_PACKET_COUNT = 100
    private const val DATASET_HARD_MAX_BYTES = 1_048_576

    private val byId = LinkedHashMap<Int, RegisteredPacketSchema>()
    private val byType = LinkedHashMap<Class<out PacketPayload>, RegisteredPacketSchema>()
    private var sealed = false

    @JvmStatic
    fun accepts(remoteVersion: String): Boolean {
        return remoteVersion == "$PROTOCOL_VERSION"
    }

    @Synchronized
    fun register(schema: PacketSchema, type: Class<out PacketPayload>) {
        check(!sealed) { "The SBW packet manifest is already sealed" }
        require(schema.id >= 0) { "Negative packet discriminator ${schema.id} for ${type.name}" }
        require(schema.limits.maxWireBytes in 1..DATASET_HARD_MAX_BYTES) {
            "Invalid wire bound for ${type.name}: ${schema.limits.maxWireBytes}"
        }
        require(schema.limits.maxCollectionElements > 0) { "Missing collection bound for ${type.name}" }
        require(schema.limits.maxStringChars > 0) { "Missing string bound for ${type.name}" }
        require(schema.handlerOwner.isNotBlank()) { "Missing handler owner for ${type.name}" }
        require(schema.feature.isNotBlank()) { "Missing feature for ${type.name}" }
        require(
            schema.direction != PacketDirection.PLAY_TO_SERVER ||
                (schema.ratePerSecond > 0 && schema.burst >= schema.ratePerSecond)
        ) { "Missing C2S rate limit for ${type.name}" }

        val entry = RegisteredPacketSchema(schema, type)
        check(byId.putIfAbsent(schema.id, entry) == null) {
            "Duplicate packet discriminator ${schema.id}"
        }
        check(byType.putIfAbsent(type, entry) == null) {
            "Duplicate packet registration ${type.name}"
        }
    }

    @Synchronized
    fun seal() {
        check(!sealed) { "The SBW packet manifest was sealed twice" }
        check(byId.size == EXPECTED_PACKET_COUNT) {
            "Expected $EXPECTED_PACKET_COUNT SBW packets, registered ${byId.size}"
        }
        val missing = (0 until EXPECTED_PACKET_COUNT).filterNot { byId.containsKey(it) }
        check(missing.isEmpty()) { "Missing SBW packet discriminators: $missing" }
        sealed = true
    }

    @Synchronized
    fun schemaFor(type: Class<out PacketPayload>): RegisteredPacketSchema {
        return checkNotNull(byType[type]) { "Unregistered packet type ${type.name}" }
    }

    @Synchronized
    fun entries(): List<RegisteredPacketSchema> = byId.values.toList()
}

class PacketBudgetLedger {
    private val buckets = HashMap<Int, Bucket>()

    fun tryTake(id: Int, ratePerSecond: Double, burst: Double, nowNanos: Long): Boolean {
        val bucket = buckets.getOrPut(id) { Bucket(burst, nowNanos) }
        val elapsedSeconds = (nowNanos - bucket.lastRefillNanos).coerceAtLeast(0L) / 1.0E9
        bucket.lastRefillNanos = nowNanos
        bucket.tokens = (bucket.tokens + elapsedSeconds * ratePerSecond).coerceAtMost(burst)
        if (bucket.tokens < 1.0) {
            return false
        }
        bucket.tokens -= 1.0
        return true
    }

    fun clear() {
        buckets.clear()
    }

    private class Bucket(
        var tokens: Double,
        var lastRefillNanos: Long,
    )
}

object ClientPacketBudget {
    const val JITTER_SECONDS = 0.5
    private const val WARN_INTERVAL_NANOS = 10_000_000_000L

    private val budget = PacketBudgetLedger()
    private val lastWarn = HashMap<Int, Long>()

    fun mirrorBurst(schema: PacketSchema): Double {
        return (schema.burst - schema.ratePerSecond * JITTER_SECONDS).coerceAtLeast(1.0)
    }

    @Synchronized
    fun admit(payload: Any, nowNanos: Long = System.nanoTime()): Boolean {
        val type = (payload as? PacketPayload)?.javaClass ?: return true
        val schema = runCatching { NetworkPacketManifest.schemaFor(type).schema }.getOrNull() ?: return true
        if (schema.direction != PacketDirection.PLAY_TO_SERVER || schema.ratePerSecond <= 0) {
            return true
        }
        if (budget.tryTake(schema.id, schema.ratePerSecond.toDouble(), mirrorBurst(schema), nowNanos)) {
            return true
        }

        val previous = lastWarn[schema.id]
        if (previous == null || nowNanos - previous >= WARN_INTERVAL_NANOS) {
            lastWarn[schema.id] = nowNanos
            Mod.LOGGER.warn(
                "Superb Warfare held back {} packets over their {}/s budget (repeats suppressed for 10 s)",
                type.simpleName,
                schema.ratePerSecond
            )
        }
        return false
    }

    @Synchronized
    fun reset() {
        budget.clear()
        lastWarn.clear()
    }
}

object NetworkPacketGuard {
    const val FLOOD_REJECTS = 1000
    const val FLOOD_WINDOW_NANOS = 5_000_000_000L

    private val playerLedgers = WeakHashMap<ServerPlayer, PlayerLedger>()

    @Synchronized
    fun check(player: ServerPlayer, registered: RegisteredPacketSchema, nowNanos: Long = System.nanoTime()): PacketAdmission {
        val schema = registered.schema
        if (schema.direction != PacketDirection.PLAY_TO_SERVER) {
            return PacketAdmission.DROP
        }
        return playerLedgers.getOrPut(player) { PlayerLedger() }.admit(schema, nowNanos)
    }

    fun admit(player: ServerPlayer, registered: RegisteredPacketSchema, nowNanos: Long = System.nanoTime()): Boolean {
        return check(player, registered, nowNanos) === PacketAdmission.ADMIT
    }

    class PlayerLedger {
        val budget = PacketBudgetLedger()
        private var windowStartNanos = 0L
        private var windowRejects = 0
        private var windowOpen = false

        fun admit(schema: PacketSchema, nowNanos: Long): PacketAdmission {
            if (budget.tryTake(schema.id, schema.ratePerSecond.toDouble(), schema.burst.toDouble(), nowNanos)) {
                return PacketAdmission.ADMIT
            }
            if (!windowOpen || nowNanos - windowStartNanos >= FLOOD_WINDOW_NANOS || nowNanos < windowStartNanos) {
                windowOpen = true
                windowStartNanos = nowNanos
                windowRejects = 0
            }
            windowRejects++
            return if (windowRejects > FLOOD_REJECTS) PacketAdmission.FLOOD else PacketAdmission.DROP
        }
    }
}
