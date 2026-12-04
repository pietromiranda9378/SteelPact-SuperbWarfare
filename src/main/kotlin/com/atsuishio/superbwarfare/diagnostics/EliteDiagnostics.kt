package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.EliteDiagnosticsStateMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.ModList
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.loading.FMLPaths
import net.minecraftforge.registries.ForgeRegistries
import java.util.UUID

@EventBusSubscriber(modid = "superbwarfare")
object EliteDiagnostics {
    @Volatile
    private var serverSink: EliteDiagnosticSink? = null

    @Volatile
    private var clientSink: EliteDiagnosticSink? = null

    @Volatile
    private var serverEntityScope: Set<UUID>? = null

    private var startedServerTick: Int = 0
    private var lastOutcome: String = "Elite diagnostics disabled"
    private const val MAX_CAPTURE_TICKS: Int = 6000
    private val clientCountersOnly: Boolean = java.lang.Boolean.getBoolean("bvp.diagnostics.countersOnly")

    private fun clientCategoryEnabled(category: String): Boolean {
        return !clientCountersOnly || category == "performance"
    }

    @JvmStatic
    fun isServerEnabled(): Boolean {
        return DebugFeaturePolicy.allowsDebugTools() && serverSink?.accepting == true
    }

    @JvmStatic
    fun isClientEnabled(): Boolean {
        return DebugFeaturePolicy.allowsDebugTools() && clientSink?.accepting == true
    }

    @JvmStatic
    fun clientSessionId(): UUID? {
        return clientSink?.takeIf { it.accepting }?.session
    }

    @JvmStatic
    fun isEnabled(level: Level): Boolean {
        return if (level.isClientSide) isClientEnabled() else isServerEnabled()
    }

    fun start(server: MinecraftServer): String = startWithScope(server, null)

    fun startForEntities(server: MinecraftServer, entityIds: Set<UUID>): String {
        require(entityIds.isNotEmpty() && entityIds.size <= 256) {
            "Expected 1 to 256 diagnostic entities"
        }
        return startWithScope(server, entityIds.toSet())
    }

    @JvmStatic
    fun includeServerEntity(entityId: UUID) {
        val scope = serverEntityScope ?: return
        if (entityId in scope) return
        require(scope.size < 256) { "Diagnostic entity selection is full" }
        serverEntityScope = scope + entityId
        serverSink?.offer(-1L, "session", "entity_scope_added", mapOf("entity_uuid" to entityId.toString()))
    }

    private fun startWithScope(server: MinecraftServer, entityIds: Set<UUID>?): String {
        if (!DebugFeaturePolicy.allowsDebugTools()) {
            return "Elite diagnostics are disabled in this playtest artifact"
        }
        stop(server)
        NetworkTelemetry.INSTANCE.resetElite()
        val session = UUID.randomUUID()
        serverEntityScope = entityIds
        val sink = open(session, "server", entityIds)
        serverSink = sink
        startedServerTick = server.tickCount
        server.playerList.players.forEach { player ->
            MinecraftUtil.sendPacketTo(player, EliteDiagnosticsStateMessage(session, true))
        }
        return "Elite diagnostics enabled (all categories, maximum 5 minutes). Output: ${sink.path}"
    }

    fun stop(server: MinecraftServer): String {
        NetworkTelemetry.INSTANCE.flushElite(true)
        val previous = serverSink
        serverSink = null
        serverEntityScope = null
        previous?.close()
        server.playerList.players.forEach { player ->
            MinecraftUtil.sendPacketTo(player, EliteDiagnosticsStateMessage(previous?.session ?: UUID(0L, 0L), false))
        }
        val detail = previous?.let { sink ->
            val err = sink.failure?.let { "; error=$it" } ?: ""
            "; output: ${sink.path}; dropped=${sink.dropped.get()}$err"
        } ?: ""
        lastOutcome = "Elite diagnostics disabled$detail"
        return lastOutcome
    }

    fun status(): String {
        return serverSink?.let { sink ->
            val state = if (sink.accepting) "enabled" else "stopped"
            val err = sink.failure?.let { "; error=$it" } ?: ""
            "Elite diagnostics $state; dropped=${sink.dropped.get()}; output=${sink.path}$err"
        } ?: lastOutcome
    }

    @JvmStatic
    fun setClientSession(session: UUID, enabled: Boolean) {
        if (!DebugFeaturePolicy.allowsDebugTools()) {
            ClientRenderPerformanceDiagnostics.setEnabled(false)
            return
        }
        if (enabled && clientSink?.session == session && isClientEnabled()) {
            return
        }
        if (!isServerEnabled() && !isClientEnabled() && enabled) {
            NetworkTelemetry.INSTANCE.resetElite()
        }
        if (!enabled) {
            NetworkTelemetry.INSTANCE.flushElite(true)
        }
        clientSink?.close()
        clientSink = if (enabled) open(session, "client") else null
        if (!ClientRenderPerformanceDiagnostics.isProbeActive()) {
            ClientRenderPerformanceDiagnostics.setEnabled(enabled)
        }
    }

    private fun open(session: UUID, side: String, entityIds: Set<UUID>? = null): EliteDiagnosticSink {
        val versions = ModList.get().mods
            .filter { it.modId in setOf("superbwarfare", "berts_vehicle_pack", "ballistics", "tacz", "clowder_modern") }
            .associate { it.modId to it.version.toString() }
        val artifacts = versions.keys.associateWith { id ->
            ModList.get().getModFileById(id).file.filePath.toString()
        }
        val path = FMLPaths.GAMEDIR.get().resolve("logs/elite-diagnostics/$session-$side.jsonl")
        val metadata = mapOf(
            "mods" to versions,
            "code_source" to EliteDiagnostics::class.java.protectionDomain.codeSource?.location?.toString(),
            "artifacts" to artifacts,
            "max_seconds" to 300,
            "client_probe_mode" to if (side == "client" && clientCountersOnly) "performance_counters_only" else "full",
            "scope" to if (entityIds == null) {
                "loaded vehicles and projectiles; no chat/input content"
            } else {
                "selected server entities; process counters remain aggregate; no chat/input content"
            },
            "selected_entity_uuids" to entityIds?.map { it.toString() }?.sorted()
        )
        return EliteDiagnosticSink(
            path,
            session,
            side,
            metadata,
            onFailure = { error -> Mod.LOGGER.error("Elite diagnostics {} writer failed: {}", side, error) }
        )
    }

    @JvmStatic
    fun record(entity: Entity, category: String, event: String, vararg fields: Any?) {
        if (!isEnabled(entity.level())) return
        if (entity.level().isClientSide && !clientCategoryEnabled(category)) return
        val scope = serverEntityScope
        if (!entity.level().isClientSide && scope != null && entity.uuid !in scope) return
        val data = pairs(fields)
        data["entity_uuid"] = entity.uuid.toString()
        data["entity_id"] = entity.id
        data["entity_type"] = ForgeRegistries.ENTITY_TYPES.getKey(entity.type).toString()
        data["dimension"] = entity.level().dimension().location().toString()
        emit(entity.level().isClientSide, entity.level().gameTime, category, event, data)
    }

    @JvmStatic
    fun recordClient(tick: Long, category: String, event: String, vararg fields: Any?) {
        if (isClientEnabled() && clientCategoryEnabled(category)) {
            emit(true, tick, category, event, pairs(fields))
        }
    }

    internal fun recordProcess(category: String, event: String, vararg fields: Pair<String, Any?>) {
        val sink = serverSink?.takeIf { it.accepting }
            ?: clientSink?.takeIf { it.accepting }
            ?: return
        if (sink === clientSink && !clientCategoryEnabled(category)) return
        sink.offer(-1L, category, event, fields.toMap() + ("scope" to "process_aggregate"))
    }

    private fun emit(client: Boolean, tick: Long, category: String, event: String, data: Map<String, Any?>) {
        val sink = if (client) clientSink else serverSink
        sink?.offer(tick, category, event, data)
    }

    private fun pairs(fields: Array<out Any?>): MutableMap<String, Any?> {
        val result = LinkedHashMap<String, Any?>(fields.size / 2)
        for (index in 0 until fields.size - 1 step 2) {
            val value = fields[index + 1]
            val key = fields[index].toString().take(96)
            val normalized: Any? = when (value) {
                null, is Boolean -> value
                is Number -> value.takeIf { it.toDouble().isFinite() }
                else -> value.toString().take(4096)
            }
            result[key] = normalized
        }
        return result
    }

    @SubscribeEvent
    fun login(event: PlayerLoggedInEvent) {
        val player = event.entity as? ServerPlayer ?: return
        val sink = serverSink?.takeIf { it.accepting } ?: return
        MinecraftUtil.sendPacketTo(player, EliteDiagnosticsStateMessage(sink.session, true))
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase == Phase.END && serverSink != null) {
            if (!isServerEnabled() || event.server.tickCount - startedServerTick >= MAX_CAPTURE_TICKS) {
                stop(event.server)
            }
        }
    }

    @SubscribeEvent
    fun shutdown(event: ServerStoppingEvent) {
        stop(event.server)
    }
}
