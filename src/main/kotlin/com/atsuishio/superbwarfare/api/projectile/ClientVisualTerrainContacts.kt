package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3
import java.util.ArrayDeque
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

class ClientVisualTerrainContacts<S, P>(
    private val probe: (S) -> Read<P>,
    private val impact: (UUID, P) -> Unit,
    private val combine: (S, S) -> S? = { _, _ -> null }
) {
    private val pending = HashMap<UUID, Wait<S, P>>()
    private val retry = ArrayDeque<UUID>()
    private var extraQueued: Int = 0
    private val ends = HashMap<UUID, End>()
    private var firstExpiry: Long = Long.MAX_VALUE

    private fun retain(id: UUID, until: Long): End? {
        val end = ends[id] ?: return null
        if (until > end.expires) {
            end.expires = until
        }
        return end
    }

    @JvmOverloads
    fun ended(id: UUID, retainUntil: Long = Long.MIN_VALUE): Boolean {
        return retain(id, retainUntil)?.voxelImpact ?: false
    }

    fun hasTerminal(id: UUID): Boolean {
        return ends.containsKey(id)
    }

    fun hasPending(id: UUID): Boolean {
        return pending.containsKey(id)
    }

    fun confirmedNative(id: UUID, expires: Long) {
        val until = max(expires, pending[id]?.expires ?: Long.MIN_VALUE)
        if (retain(id, until) == null) {
            ends[id] = End(false, until)
            firstExpiry = min(firstExpiry, until)
        }
    }

    fun step(id: UUID, segment: S, expires: Long) {
        if (retain(id, expires) != null) return
        var wait = pending[id]
        if (wait?.knownHit != null) return

        val result = probe(segment)
        if (result.pending) {
            if (wait == null) {
                if (pending.size >= MAX_PENDING_ROUNDS) return
                wait = Wait(expires)
                pending[id] = wait
                retry.addLast(id)
            } else {
                val last = wait.segments.peekLast()
                val joined = if (last == null) null else combine(last, segment)
                if (joined != null) {
                    wait.segments.removeLast()
                    wait.segments.addLast(joined)
                    wait.expires = expires
                    return
                }
                if (wait.segments.size >= MAX_PER_ROUND ||
                    (wait.segments.size >= RESERVED_PER_ROUND && extraQueued >= MAX_EXTRA_SEGMENTS)
                ) {
                    return
                }
            }
            wait.expires = expires
            if (wait.segments.size >= RESERVED_PER_ROUND) {
                extraQueued++
            }
            wait.segments.addLast(segment)
        } else if (result.hit != null) {
            if (wait == null) {
                finish(id, expires, result.hit)
            } else {
                wait.knownHit = result.hit
            }
        }
    }

    fun tick(now: Long) {
        if (now > firstExpiry) {
            ends.entries.removeIf { it.value.expires < now }
            firstExpiry = ends.values.minOfOrNull { it.expires } ?: Long.MAX_VALUE
        }

        val count = min(retry.size, MAX_RETRIES_PER_TICK)
        repeat(count) {
            val id = retry.removeFirst()
            val wait = pending.getValue(id)
            if (now <= wait.expires && !ends.containsKey(id)) {
                val result = probe(wait.segments.first)
                if (!result.pending) {
                    if (wait.segments.size > RESERVED_PER_ROUND) {
                        extraQueued--
                    }
                    wait.segments.removeFirst()
                    if (result.hit != null) {
                        finish(id, wait.expires, result.hit)
                    } else if (wait.segments.isEmpty()) {
                        wait.knownHit?.let { finish(id, wait.expires, it) }
                    }
                }
                if (!ends.containsKey(id) && wait.segments.isNotEmpty()) {
                    retry.addLast(id)
                    return@repeat
                }
            }
            extraQueued -= (wait.segments.size - RESERVED_PER_ROUND).coerceAtLeast(0)
            pending.remove(id)
        }
    }

    private fun finish(id: UUID, expires: Long, point: P) {
        if (ends.putIfAbsent(id, End(true, expires)) == null) {
            firstExpiry = min(firstExpiry, expires)
            impact(id, point)
        }
    }

    fun clear() {
        pending.clear()
        retry.clear()
        ends.clear()
        extraQueued = 0
        firstExpiry = Long.MAX_VALUE
    }

    companion object {
        private const val MAX_PER_ROUND = 128
        private const val RESERVED_PER_ROUND = 32
        private const val MAX_PENDING_ROUNDS = 4096
        private const val MAX_EXTRA_SEGMENTS = 8192
        private const val MAX_RETRIES_PER_TICK = 256

        internal fun cachedFirst(cachedDistanceSqr: Double, loadedDistanceSqr: Double): Boolean {
            return cachedDistanceSqr < loadedDistanceSqr
        }

        internal fun straightContinuation(a: Vec3, b: Vec3, c: Vec3): Boolean {
            val ac = c.subtract(a)
            val length = ac.lengthSqr()
            if (length == 0.0 || length > 262144.0) {
                return false
            }
            val ab = b.subtract(a)
            val fraction = ab.dot(ac) / length
            if (fraction <= 0.0 || fraction >= 1.0) {
                return false
            }
            return ab.cross(ac).lengthSqr() == 0.0 || a.lerp(c, fraction) == b
        }
    }

    private class End(val voxelImpact: Boolean, var expires: Long)

    data class Read<P>(val hit: P? = null, val pending: Boolean = false)

    private class Wait<S, P>(var expires: Long) {
        val segments = ArrayDeque<S>()
        var knownHit: P? = null
    }
}
