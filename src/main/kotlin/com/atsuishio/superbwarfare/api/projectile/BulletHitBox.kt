package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.tools.HitboxHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import kotlin.math.max
import kotlin.math.min

object BulletHitBox {
    @JvmStatic
    fun box(
        box: AABB,
        velocity: Vec3,
        player: Boolean,
        standingPlayer: Boolean,
        riding: Boolean
    ): AABB {
        var expanded = box
            .expandTowards(0.0, if (standingPlayer) 0.0625 else 0.0, 0.0)
            .expandTowards(velocity.x, velocity.y, velocity.z)
        if (player) {
            if (riding) {
                expanded = expanded.move(velocity.multiply(1.5, 1.5, 1.5))
            }
            expanded = expanded.move(velocity.multiply(3.0, 3.0, 3.0))
        }
        if (riding) {
            expanded = expanded.move(velocity.multiply(-2.5, -2.5, -2.5))
        }
        return expanded.move(velocity.multiply(-5.0, -5.0, -5.0))
    }

    @JvmStatic
    fun step(target: Entity, shooter: Entity?): AABB {
        var box = target.boundingBox
        var velocity = lastMove(target)
        if (target is ServerPlayer && shooter is ServerPlayer) {
            val ping = pingTicks(shooter)
            box = HitboxHelper.getBoundingBox(target, ping)
            velocity = HitboxHelper.getVelocity(target, ping)
        }
        return box(box, velocity, target is ServerPlayer, standingPlayer(target), target.vehicle != null)
    }

    @JvmStatic
    fun predicted(target: Entity, shooter: Entity?, ticksAhead: Int): AABB {
        require(ticksAhead >= 1) {
            "A prediction is for a later step: $ticksAhead ticks ahead"
        }
        return if (target is ServerPlayer && shooter is ServerPlayer) {
            val back = min(
                pingTicks(shooter),
                min(HitboxHelper.recordedTicks(target) + ticksAhead, HitboxHelper.maxRecords()) - 1
            ) - ticksAhead
            val box: AABB
            val velocity: Vec3
            if (back >= 0) {
                box = HitboxHelper.getBoundingBox(target, back)
                velocity = HitboxHelper.getVelocity(target, back)
            } else {
                val ahead = -1 - back
                val perTick = packetMotion(target)
                box = target.boundingBox.move(perTick.scale(ahead.toDouble()))
                velocity = recordedVelocity(target, perTick, ahead)
            }
            box(box, velocity, true, standingPlayer(target), target.vehicle != null)
        } else {
            val motion = if (target is ServerPlayer) packetMotion(target) else lastMove(target)
            val box = target.boundingBox.move(motion.scale(ticksAhead.toDouble()))
            box(box, lastMove(target), target is ServerPlayer, standingPlayer(target), target.vehicle != null)
        }
    }

    private fun packetMotion(player: ServerPlayer): Vec3 {
        val kept = HitboxHelper.recordedPositions(player)
        if (kept.isEmpty()) {
            return Vec3.ZERO
        }
        val now = player.position()
        val last = kept.first()
        return Vec3(now.x - last.x, now.y - last.y, now.z - last.z)
    }

    private fun recordedVelocity(player: ServerPlayer, perTick: Vec3, ahead: Int): Vec3 {
        val history = ArrayList<Vec3>(HitboxHelper.recordedPositions(player).asReversed())
        val now = player.position()
        for (newest in 0..ahead) {
            history.add(if (newest == 0) now else now.add(perTick.scale(newest.toDouble())))
        }
        if (history.size == 1) {
            return Vec3.ZERO
        }
        val latest = history.last()
        val oldest = history[max(0, history.size - 3)]
        return Vec3(latest.x - oldest.x, latest.y - oldest.y, latest.z - oldest.z)
    }

    @JvmStatic
    fun client(target: Entity, shooterIsPlayer: Boolean): AABB {
        val velocity = if (target !is Player) {
            lastMove(target)
        } else if (shooterIsPlayer) {
            lastMove(target).scale(2.0)
        } else {
            Vec3.ZERO
        }
        return box(target.boundingBox, velocity, target is Player, standingPlayer(target), target.vehicle != null)
    }

    @JvmStatic
    fun pingTicks(shooter: ServerPlayer): Int {
        return pingTicks(shooter.latency)
    }

    @JvmStatic
    fun pingTicks(latencyMs: Int): Int {
        return Mth.floor(latencyMs.toDouble() / 1000.0 * 20.0 + 0.5)
    }

    private fun lastMove(target: Entity): Vec3 {
        return Vec3(target.x - target.xOld, target.y - target.yOld, target.z - target.zOld)
    }

    private fun standingPlayer(target: Entity): Boolean {
        return target is Player && !target.isCrouching
    }
}
