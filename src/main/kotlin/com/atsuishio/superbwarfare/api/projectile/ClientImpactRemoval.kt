package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.weapon.FlightRoundReplay
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.client.ContactEaseClient
import com.atsuishio.superbwarfare.client.ProjectileDrawReport
import com.atsuishio.superbwarfare.network.message.receive.ThrottledCount
import com.atsuishio.superbwarfare.network.message.receive.UnmatchedImpactPoints
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.Locale
import java.util.UUID
import kotlin.math.max

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object ClientImpactRemoval {
    private val removals = DeferredRemovals<Pending>(System::nanoTime) { roundTimes(it) }
    private var removing: Boolean = false
    private var stalls: Int = 0
    private var stallEpisode: Long = Long.MIN_VALUE
    private var stalledRemovals: Int = 0
    private var longestStall: Long = 0L
    private var lastStallReport: Long = Long.MIN_VALUE

    private val heldLongReports = ThrottledCount(10_000_000_000L) { count, example, suffix ->
        Mod.LOGGER.error(
            "[SBW PROJECTILE] {} client-flown round(s) at rest on a contact were held for far flight by the server for more than {} server ticks ({} s, the server's own long-hold ERROR interval) with no state; kept, still waiting for the server's removal (last: {}){}",
            count,
            LONG_HOLD_TICKS,
            30L,
            example,
            suffix
        )
    }

    const val LONG_HOLD_TICKS: Long = 600L
    const val LOST_REMOVAL_TICKS: Int = 100
    private const val LOST_REPORT_INTERVAL_NS: Long = 10_000_000_000L
    private var lostCount: Int = 0
    private var lostExample: String = ""
    private var lastLostReport: Long = Long.MIN_VALUE

    init {
        FlightRoundReplay.setClipper { from, to, source -> replayContact(from, to, source) }
        FlightRoundReplay.setClock(object : FlightRoundReplay.ServerClock {
            override fun latest(): Long? {
                return ClientServerClock.latest.takeIf { ClientServerClock.received > 0L }
            }

            override fun stale(): Boolean {
                return ClientServerClock.stale(System.nanoTime())
            }
        })
    }

    private fun roundTimes(item: Pending): DeferredRemovals.RoundTimes? {
        if (item.level != Minecraft.getInstance().level) {
            return null
        }
        val entity = item.level.getEntity(item.id) ?: return null
        return if (entity !is SmoothedBallisticProjectile) {
            DeferredRemovals.RoundTimes(Double.NaN, Double.NaN, Double.NaN)
        } else {
            DeferredRemovals.RoundTimes(
                entity.clientPresentedSteps(),
                entity.clientPresentedSteps(0.0f),
                if (entity.clientImpactPending()) entity.clientImpactPendingAt() else entity.clientImpactAt()
            )
        }
    }

    @JvmStatic
    fun defer(level: ClientLevel, id: Int, reason: Entity.RemovalReason): Boolean {
        if (removing) {
            return false
        }
        val entity = level.getEntity(id) ?: return false
        if (ClientProjectileTerrainImpacts.ended(entity)) {
            return false
        }
        if (entity !is SmoothedBallisticProjectile || !entity.smoothsBallisticFlight()) {
            return false
        }
        if (entity is ClientFlownImpact && entity.clientFinalImpactKnown() && entity.clientImpactPending()) {
            removals.defer(
                Pending(level, id, reason),
                DeferredRemovals.flyingDeadlineTicks(
                    entity.clientImpactPendingAt() - entity.clientPresentedSteps(),
                    ServerTimeEstimate.rate()
                ),
                true
            )
            return true
        }
        if (!entity.clientImpactConfirmed()) {
            return false
        }
        val point = entity.clientImpactPoint()
        if (point == null) {
            Mod.LOGGER.error(
                "[SBW PROJECTILE] Round {} has a confirmed impact without a point; allowing immediate removal",
                entity.uuid
            )
            return false
        }
        if (atRest(entity, point)) {
            return false
        }
        removals.defer(Pending(level, id, reason), 2L, false)
        return true
    }

    private fun atRest(entity: Entity, point: Vec3): Boolean {
        return entity.x == point.x &&
            entity.y == point.y &&
            entity.z == point.z &&
            entity.xo == point.x &&
            entity.yo == point.y &&
            entity.zo == point.z
    }

    private fun ready(item: Pending): Boolean {
        val entity = item.level.getEntity(item.id) ?: return true
        if (entity !is SmoothedBallisticProjectile || !entity.clientImpactConfirmed()) {
            return false
        }
        val point = entity.clientImpactPoint()
        return point != null && atRest(entity, point)
    }

    @SubscribeEvent
    fun frameEnded(event: RenderTickEvent) {
        if (event.phase == Phase.END) {
            val current = Minecraft.getInstance().level
            val done = removals.frameEnded { it.level != current || ready(it) }
            if (done.isNotEmpty()) {
                removeAll(done)
            }
        }
    }

    @SubscribeEvent
    fun clientTick(event: ClientTickEvent) {
        val now = System.nanoTime()
        if (event.phase == Phase.END) {
            StallHoldReport.tick(now)
            ProjectileDrawReport.tick(now)
            return
        }

        ServerTimeEstimate.tick(now)
        reportLost(now)
        heldLongReports.tick(now)
        UnmatchedImpactPoints.tick(now)
        val late = removals.tickStarted()
        if (late.stalled.isNotEmpty()) {
            if (late.stallStartedAt != stallEpisode) {
                stallEpisode = late.stallStartedAt
                stalls++
            }
            stalledRemovals += late.stalled.size
            longestStall = max(longestStall, late.longestStallTicks)
        }

        reportStalls(now, false)

        if (late.faulty.isNotEmpty()) {
            Mod.LOGGER.error(
                "[SBW PROJECTILE] {} impacting round removal(s) waited past their deadline with frames rendered, none showing the round at rest on the impact point ({} still flying to a point that arrived while they were behind; one: due at rest at presented step {}, presented step {} at its deadline, {} frame(s) rendered since it was due); removed without it",
                late.faulty.size,
                late.faultyFlying,
                step(late.faultyDueAtRest),
                step(late.faultyPresented),
                late.faultyFramesSinceDue
            )
        }

        if (late.overdue.isNotEmpty()) {
            Mod.LOGGER.error(
                "[SBW PROJECTILE] {} impacting round removal(s) waited {} ms, past the wall bound of {} ms ({} client ticks at 20 TPS, the lost-removal bound), without a frame showing the round at rest on the impact point ({} still flying to it; one: due at rest at presented step {}, presented step {}, {} frame(s) rendered since it was due); removed without it",
                late.overdue.size,
                late.overdueWaitedNs / 1_000_000L,
                5000L,
                LOST_REMOVAL_TICKS,
                late.overdueFlying,
                step(late.overdueDueAtRest),
                step(late.overduePresented),
                late.overdueFramesSinceDue
            )
        }

        if (!late.isEmpty) {
            removeAll(late.stalled + late.faulty + late.overdue + late.gone)
        }
    }

    private fun step(value: Double): String {
        return if (value.isNaN()) "unknown" else java.lang.String.format(Locale.ROOT, "%.2f", value)
    }

    private fun reportStalls(now: Long, force: Boolean) {
        if (stalledRemovals == 0) return
        if (force || lastStallReport == Long.MIN_VALUE || now - lastStallReport > LOST_REPORT_INTERVAL_NS) {
            lastStallReport = now
            Mod.LOGGER.warn(
                "[SBW PROJECTILE] {} impacting round removal(s) removed during a client frame stall (no frame rendered for up to {} client ticks; {} stall(s)); not shown at their impact point because no frame was drawn{}",
                stalledRemovals,
                longestStall,
                stalls,
                if (force) " (logged at disconnect)" else ""
            )
            stalledRemovals = 0
            stalls = 0
            longestStall = 0L
        }
    }

    @SubscribeEvent
    fun loggedOut(event: LoggingOut) {
        StallHoldReport.flush()
        PresentationReport.flush()
        if (lostCount > 0) {
            logLost(" (logged at disconnect)")
        }
        heldLongReports.flush()
        UnmatchedImpactPoints.flush()
        ProjectileDrawReport.flush()
        ContactEaseClient.clear()
        reportStalls(System.nanoTime(), true)
        lastStallReport = Long.MIN_VALUE
        stallEpisode = Long.MIN_VALUE
        ClientServerClock.reset()
        removals.clear()
    }

    @JvmStatic
    fun removalDeferred(entity: Entity): Boolean {
        val level = entity.level()
        val id = entity.id
        return removals.any { it.level === level && it.id == id }
    }

    @JvmStatic
    fun heldLong(entity: Entity) {
        heldLongReports.add(
            "${EntityType.getKey(entity.type)} ${entity.stringUUID} at ${entity.position()}",
            System.nanoTime()
        )
    }

    @JvmStatic
    fun removeLost(entity: Entity) {
        val level = entity.level() as? ClientLevel
            ?: throw IllegalStateException("removeLost on a non-client level for ${entity.uuid}")
        lostCount++
        lostExample = "${EntityType.getKey(entity.type)} ${entity.stringUUID} at ${entity.position()}"
        reportLost(System.nanoTime())
        removing = true
        try {
            level.removeEntity(entity.id, Entity.RemovalReason.DISCARDED)
        } finally {
            removing = false
        }
    }

    private fun reportLost(now: Long) {
        if (lostCount == 0) return
        if (lastLostReport == Long.MIN_VALUE || now - lastLostReport > LOST_REPORT_INTERVAL_NS) {
            lastLostReport = now
            logLost("")
        }
    }

    private fun logLost(suffix: String) {
        Mod.LOGGER.error(
            "[SBW PROJECTILE] {} client-flown round(s) waited {} ticks for a server removal that never came; removed on the client (last: {}){}",
            lostCount,
            LOST_REMOVAL_TICKS,
            lostExample,
            suffix
        )
        lostCount = 0
    }

    private fun removeAll(items: List<Pending>) {
        val current = Minecraft.getInstance().level
        removing = true
        try {
            for (item in items) {
                if (item.level === current) {
                    item.level.removeEntity(item.id, item.reason)
                }
            }
        } finally {
            removing = false
        }
    }

    private fun replayContact(from: Vec3, to: Vec3, source: UUID?): Vec3? {
        val level = Minecraft.getInstance().level ?: return null
        val hit = ClientImpactClip.clip(
            level,
            null,
            from,
            to,
            { source != null && (it.uuid == source || it.rootVehicle.uuid == source) },
            { level.clip(it) },
            ClientImpactClip.BodyTest.SHELL
        )
        return hit?.point
    }

    private class Pending(
        val level: ClientLevel,
        val id: Int,
        val reason: Entity.RemovalReason
    )
}
