package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics
import com.atsuishio.superbwarfare.client.FarEffectsClient
import com.atsuishio.superbwarfare.client.particle.FxLights
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.GsonBuilder
import java.io.File
import java.lang.management.ManagementFactory
import java.time.Instant
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.projectile.Projectile
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object PerfProbe {
    private const val REQUEST = "diagnostic-perf.request"
    private const val POLL_TICKS = 4
    private const val PHASES = 8
    private val PHASE_NAMES = listOf(
        "clientTickMs",
        "ticks",
        "entityTickMs",
        "particleTickMs",
        "renderMs",
        "entitiesJoined",
        "meshPoolUploads",
        "meshPoolUploadMs",
    )

    private var capture: Capture? = null
    private var fxNanos0 = 0L
    private var farDrawn0 = 0L
    private var farCulled0 = 0L
    private var poll = 0

    @SubscribeEvent
    fun onRenderTick(event: RenderTickEvent) {
        val active = capture ?: return
        val now = System.nanoTime()
        if (event.phase == Phase.END) {
            FramePhases.renderNanos += now - FramePhases.renderStart
        } else {
            if (active.lastFrame != Long.MIN_VALUE) {
                active.add((now - active.lastFrame).toFloat() / 1_000_000.0f)
            }
            FramePhases.reset()
            active.lastFrame = now
            FramePhases.renderStart = now
        }
    }

    @SubscribeEvent
    fun onEntityJoin(event: EntityJoinLevelEvent) {
        if (FramePhases.active && event.level.isClientSide) {
            FramePhases.joins++
        }
    }

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent) {
        if (FramePhases.active) {
            if (event.phase == Phase.START) {
                FramePhases.tickStart = System.nanoTime()
                return
            }
            FramePhases.tickNanos += System.nanoTime() - FramePhases.tickStart
            FramePhases.ticks++
        }
        if (event.phase != Phase.END) return
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return

        val mc = Minecraft.getInstance()
        val active = capture
        if (active != null) {
            if ((System.nanoTime() - active.startedNanos) / 1.0E9 >= active.seconds) {
                finish(mc, active)
            }
            return
        }

        if (++poll < POLL_TICKS) return
        poll = 0

        val file = File(mc.gameDirectory, REQUEST)
        if (!file.isFile) return

        val parts = runCatching { file.readText().trim().split(Regex("\\s+")) }.getOrElse { emptyList() }
        file.delete()

        val label = parts.getOrNull(0)?.takeIf { Regex("[A-Za-z0-9_-]{1,60}").matches(it) } ?: return
        val seconds = parts.getOrNull(1)?.toDoubleOrNull()?.coerceIn(1.0, 300.0) ?: 10.0
        val batch = "batch=off" !in parts

        FxLights.enabled = "fx=off" !in parts
        fxNanos0 = FxLights.renderNanos
        ParticleProbe.hideParticles = "particles=off" in parts
        ParticleProbe.hideBlasts = "blasts=off" in parts
        ParticleProbe.start()

        if ("mcprof=on" in parts) {
            val started = mc.debugClientMetricsStart { Mod.LOGGER.info("BVP_PERF mcprof {}", it.string) }
            Mod.LOGGER.info("BVP_PERF mcprof started={}", started)
        }

        ClientRenderPerformanceDiagnostics.setBatchingDisabled(!batch)
        ClientRenderPerformanceDiagnostics.setProbeActive(true)
        capture = Capture(label, seconds, batch)
        NetProbe.start(mc.connection?.connection?.channel())

        FarEffectsClient.cullParticles = "farcull=off" !in parts
        farDrawn0 = FarEffectsClient.drawnParticles
        farCulled0 = FarEffectsClient.culledParticles

        FramePhases.reset()
        FramePhases.active = true
        Mod.LOGGER.info("BVP_PERF start {} {}s batch={}", label, seconds, batch)
    }

    private fun finish(mc: Minecraft, active: Capture) {
        capture = null
        FramePhases.active = false

        val breakdown = frameBreakdown(active)
        val wallSeconds = (System.nanoTime() - active.startedNanos) / 1.0E9
        val counters = ClientRenderPerformanceDiagnostics.snapshot()
        val passes = ClientRenderPerformanceDiagnostics.batchPasses()
        ClientRenderPerformanceDiagnostics.setProbeActive(false)
        ClientRenderPerformanceDiagnostics.setBatchingDisabled(false)

        val fxEnabled = FxLights.enabled
        val hidden = listOfNotNull(
            "particles".takeIf { ParticleProbe.hideParticles },
            "blasts".takeIf { ParticleProbe.hideBlasts },
        )
        ParticleProbe.hideParticles = false
        ParticleProbe.hideBlasts = false
        FxLights.enabled = true

        val frames = active.frames.copyOf(active.count).apply { sort() }
        val totalMs = frames.sum().toDouble()

        fun pct(p: Double): Float =
            if (frames.isEmpty()) 0.0f else frames[(p * frames.size).toInt().coerceIn(0, frames.size - 1)]

        val alloc = allocatedBytes() - active.allocated0
        val rt = Runtime.getRuntime()
        val report = linkedMapOf<String, Any?>(
            "schema" to 1,
            "label" to active.label,
            "startedUtc" to active.startedUtc,
            "completedUtc" to Instant.now().toString(),
            "wallSeconds" to wallSeconds,
            "batched" to active.batch,
            "frames" to frames.size,
            "fps" to if (totalMs > 0.0) frames.size * 1000.0 / totalMs else 0.0,
            "frameMs" to linkedMapOf(
                "mean" to if (frames.isEmpty()) 0.0 else totalMs / frames.size,
                "p50" to pct(0.5),
                "p90" to pct(0.9),
                "p95" to pct(0.95),
                "p99" to pct(0.99),
                "p999" to pct(0.999),
                "max" to (frames.lastOrNull() ?: 0.0f),
            ),
            "framesOver16_7ms" to frames.count { it > 16.7f },
            "framesOver33ms" to frames.count { it > 33.3f },
            "lows" to linkedMapOf(
                "onePercentLowFps" to lowFps(frames, 0.01),
                "pointOnePercentLowFps" to lowFps(frames, 0.001),
                "fivePercentLowFps" to lowFps(frames, 0.05),
            ),
            "frameBreakdown" to breakdown,
            "perFrame" to linkedMapOf(
                "vehicleRenders" to per(counters.vehicleRenders(), frames.size),
                "vehicleRenderMs" to perMs(counters.vehicleRenderNanos(), frames.size),
                "meshDraws" to per(counters.polyMeshDrawCalls(), frames.size),
                "batchedPasses" to per(passes, frames.size),
                "vboUploads" to per(counters.polyMeshUploads(), frames.size),
                "trackLinkRebuilds" to per(counters.linksTransformRebuilds(), frames.size),
                "trackLinksEvaluated" to per(counters.linksEvaluated(), frames.size),
                "trackMs" to perMs(counters.linksTransformNanos(), frames.size),
                "tracerRenderMs" to perMs(counters.tracerRenderNanos(), frames.size),
                "tracerDiscoveryMs" to perMs(counters.tracerDiscoveryNanos(), frames.size),
                "tracerBeams" to per(counters.tracerBeamsDrawn(), frames.size),
                "ccipMs" to perMs(counters.ccipSampleNanos(), frames.size),
                "modelLoadMs" to perMs(counters.vehicleModelLoadNanos(), frames.size),
                "fxLightMs" to perMs(FxLights.renderNanos - fxNanos0, frames.size),
            ),
            "fxLights" to linkedMapOf(
                "enabled" to fxEnabled,
                "alive" to FxLights.lastLights,
                "groundQuads" to FxLights.lastPoolQuads,
            ),
            "renderThreadAllocatedMBPerSecond" to if (active.allocated0 >= 0L && alloc >= 0L) {
                alloc / 1048576.0 / wallSeconds
            } else {
                null
            },
            "gc" to linkedMapOf(
                "collections" to (gcCount() - active.gcCount0),
                "millis" to (gcMillis() - active.gcMillis0),
            ),
            "heapUsedMB" to (rt.totalMemory() - rt.freeMemory()) / 1048576.0,
            "entitiesAtStart" to active.entities0,
            "entitiesAtEnd" to entityCounts(),
            "entityTypesAtEnd" to entityTypes(),
            "levelRenderer" to runCatching { mc.levelRenderer.entityStatistics }.getOrNull(),
            "particles" to runCatching { mc.particleEngine.countParticles() }.getOrNull(),
            "hidden" to hidden,
            "drawnParticlesPerFrame" to ParticleProbe.finish(frames.size),
            "window" to "${mc.window.width}x${mc.window.height}",
            "renderDistance" to mc.options.renderDistance().get(),
            "network" to NetProbe.report(wallSeconds),
            "farParticles" to linkedMapOf(
                "culling" to FarEffectsClient.cullParticles,
                "drawnPerFrame" to per(FarEffectsClient.drawnParticles - farDrawn0, frames.size),
                "culledPerFrame" to per(FarEffectsClient.culledParticles - farCulled0, frames.size),
            ),
        )

        NetProbe.stop()
        FarEffectsClient.cullParticles = true

        try {
            val dir = File(mc.gameDirectory, "logs/bvp-perf").apply { mkdirs() }
            File(dir, "${active.label}.json").writeText(
                GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report)
            )
        } catch (e: Exception) {
            Mod.LOGGER.error("BVP_PERF write failed", e)
        }

        Mod.LOGGER.info(
            "BVP_PERF done {} fps={} p50={} p99={} frames={}",
            active.label,
            "%.1f".format(report["fps"] as Double),
            pct(0.5),
            pct(0.99),
            frames.size,
        )
    }

    private fun lowFps(sorted: FloatArray, share: Double): Double {
        if (sorted.isEmpty()) return 0.0
        val n = (sorted.size * share).toInt().coerceAtLeast(1)
        var sum = 0.0
        for (i in sorted.size - n until sorted.size) {
            sum += sorted[i]
        }
        return if (sum > 0.0) n * 1000.0 / sum else 0.0
    }

    private fun frameBreakdown(active: Capture): Map<String, Any> {
        val n = active.count
        if (n == 0) return emptyMap()
        val order = (0 until n).sortedBy { active.frames[it] }

        fun band(from: Double, to: Double): Map<String, Any> {
            val a = (n * from).toInt().coerceIn(0, n - 1)
            val b = (n * to).toInt().coerceIn(a + 1, n)
            val idx = order.subList(a, b)
            val out = linkedMapOf<String, Any>(
                "frames" to idx.size,
                "frameMs" to idx.map { active.frames[it].toDouble() }.average(),
            )
            var accounted = 0.0
            for (k in 0 until PHASES) {
                val mean = idx.map { active.phases[it * PHASES + k].toDouble() }.average()
                out[PHASE_NAMES[k]] = mean
                if (k == 0 || k == 4) accounted += mean
            }
            out["otherMs"] = (out["frameMs"] as Double) - accounted
            return out
        }

        var uploads = 0.0
        var uploadMs = 0.0
        for (i in 0 until n) {
            uploads += active.phases[i * PHASES + 6]
            uploadMs += active.phases[i * PHASES + 7]
        }
        return linkedMapOf(
            "median" to band(0.4, 0.6),
            "slowest10pct" to band(0.9, 1.0),
            "worst1pct" to band(0.99, 1.0),
            "meshPoolUploadsTotal" to uploads,
            "meshPoolUploadMsTotal" to uploadMs,
        )
    }

    private fun per(value: Long, frames: Int): Double =
        if (frames == 0) 0.0 else value.toDouble() / frames

    private fun perMs(nanos: Long, frames: Int): Double =
        if (frames == 0) 0.0 else nanos / 1_000_000.0 / frames

    private fun gcCount(): Long =
        ManagementFactory.getGarbageCollectorMXBeans().sumOf { it.collectionCount.coerceAtLeast(0L) }

    private fun gcMillis(): Long =
        ManagementFactory.getGarbageCollectorMXBeans().sumOf { it.collectionTime.coerceAtLeast(0L) }

    private fun allocatedBytes(): Long = runCatching {
        val bean = ManagementFactory.getThreadMXBean() as? com.sun.management.ThreadMXBean ?: return@runCatching -1L
        if (bean.isThreadAllocatedMemorySupported && bean.isThreadAllocatedMemoryEnabled) {
            bean.getThreadAllocatedBytes(Thread.currentThread().id)
        } else {
            -1L
        }
    }.getOrDefault(-1L)

    private fun entityTypes(): Map<String, Int> {
        val level = Minecraft.getInstance().level ?: return emptyMap()
        val counts = HashMap<String, Int>()
        for (entity in level.entitiesForRendering()) {
            val key = ForgeRegistries.ENTITY_TYPES.getKey(entity.type)?.toString() ?: "?"
            counts.merge(key, 1, Int::plus)
        }
        return counts.entries
            .sortedByDescending { it.value }
            .take(25)
            .associate { it.key to it.value }
    }

    private fun entityCounts(): Map<String, Int> {
        val level = Minecraft.getInstance().level ?: return emptyMap()
        var vehicles = 0
        var projectiles = 0
        var other = 0
        for (entity in level.entitiesForRendering()) {
            when (entity) {
                is VehicleEntity -> vehicles++
                is Projectile -> projectiles++
                else -> other++
            }
        }
        return linkedMapOf("vehicles" to vehicles, "projectiles" to projectiles, "other" to other)
    }

    private class Capture(
        val label: String,
        val seconds: Double,
        val batch: Boolean,
    ) {
        val startedNanos = System.nanoTime()
        val startedUtc: String = Instant.now().toString()
        var frames = FloatArray(4096)
        var phases = FloatArray(32768)
        var count = 0
        var lastFrame = Long.MIN_VALUE
        val gcCount0 = gcCount()
        val gcMillis0 = gcMillis()
        val allocated0 = allocatedBytes()
        val entities0 = entityCounts()

        fun add(ms: Float) {
            if (count == frames.size) {
                frames = frames.copyOf(frames.size * 2)
                phases = phases.copyOf(frames.size * PHASES)
            }
            val at = count * PHASES
            phases[at] = FramePhases.tickNanos.toFloat() / 1_000_000.0f
            phases[at + 1] = FramePhases.ticks.toFloat()
            phases[at + 2] = FramePhases.entitiesNanos.toFloat() / 1_000_000.0f
            phases[at + 3] = FramePhases.particlesNanos.toFloat() / 1_000_000.0f
            phases[at + 4] = FramePhases.renderNanos.toFloat() / 1_000_000.0f
            phases[at + 5] = FramePhases.joins.toFloat()
            phases[at + 6] = FramePhases.meshUploads.toFloat()
            phases[at + 7] = FramePhases.meshUploadNanos.toFloat() / 1_000_000.0f
            frames[count++] = ms
        }
    }
}
