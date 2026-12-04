package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.client.ContactEaseClient
import com.atsuishio.superbwarfare.client.FarProjectilePlayback
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.tools.MinecraftUtil.clientLevel
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

@Serializable
data class ProjectileImpactPointMessage(
    val id: Int,
    val x: Double,
    val y: Double,
    val z: Double,
    val step: Int,
    val final: Boolean,
) : ClientPacketPayload() {
    fun valid(): Boolean {
        return x.isFinite()
            && y.isFinite()
            && z.isFinite()
            && abs(x) <= 3.0E7
            && abs(z) <= 3.0E7
            && abs(y) <= 2.0E7
            && step in 0..40000
    }

    override fun PayloadContext.handler() {
        check(valid()) { "Invalid projectile impact point for entity $id: ($x, $y, $z) step $step" }
        val entity = clientLevel?.getEntity(id)
        if (entity != null && ClientProjectileTerrainImpacts.ended(entity)) return
        if (entity is SmoothedBallisticProjectile && entity.smoothsBallisticFlight()) {
            val level = clientLevel!!
            if (final) {
                ContactEaseClient.exactPointArrived(level, entity, entity)
                FarProjectilePlayback.finalImpactArrived(entity)
                entity.acceptImpactPoint(Vec3(x, y, z), step)
                ClientProjectileTerrainImpacts.confirmedNative(level, entity, step)
            } else {
                ContactEaseClient.predictionArrived(level, entity, entity, step, Vec3(x, y, z))
                entity.acceptPredictedContact(step, Vec3(x, y, z))
            }
        } else {
            unmatched(entity?.let { "${it.type} (not a client-flown ballistic round)" } ?: "no such entity")
        }
    }

    private fun unmatched(what: String) = UnmatchedImpactPoints.report(id, what)
}

internal object UnmatchedImpactPoints {
    private val counter = ThrottledCount(10_000_000_000L) { count, example, suffix ->
        Mod.LOGGER.error(
            "[SBW PROJECTILE] {} server impact point(s) had no client-flown round to land on (e.g. {}){}",
            count,
            example,
            suffix,
        )
    }

    fun report(id: Int, what: String) = counter.add("entity $id: $what", System.nanoTime())

    @JvmStatic
    fun tick(nowNs: Long) = counter.tick(nowNs)

    @JvmStatic
    fun flush() = counter.flush()
}

internal class ThrottledCount(
    private val everyNs: Long,
    private val log: (Int, String, String) -> Unit,
) {
    var pending: Int = 0
        private set
    private var example = ""
    private var last = Long.MIN_VALUE

    fun add(example: String, nowNs: Long) {
        pending++
        this.example = example
        tick(nowNs)
    }

    fun tick(nowNs: Long) {
        if (pending != 0 && (last == Long.MIN_VALUE || nowNs - last > everyNs)) {
            last = nowNs
            write("")
        }
    }

    fun flush() {
        if (pending > 0) write(" (logged at disconnect)")
        last = Long.MIN_VALUE
    }

    private fun write(suffix: String) {
        log(pending, example, suffix)
        pending = 0
    }
}
