package com.atsuishio.superbwarfare.api.projectile

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap
import java.util.function.ToIntFunction
import java.util.random.RandomGenerator
import kotlin.math.ceil
import kotlin.math.min

internal class ActiveProjectileReductionPool<T : Any>(
    private val random: RandomGenerator,
    private val onEpisodeStart: () -> Unit,
    private val ageOf: ToIntFunction<T>
) {
    private val autocannon = Bucket<T>()
    private val machineGun = Bucket<T>()
    private var pendingNotice: Boolean = false
    private var healthyTicks: Int = 0
    private var lastDrainTick: Long = Long.MIN_VALUE
    private var discarding: T? = null

    var active: Boolean = false
        private set

    val size: Int
        get() = autocannon.members.size + machineGun.members.size

    constructor(random: RandomGenerator, ageOf: ToIntFunction<T>) : this(random, {}, ageOf)

    private fun bucket(kind: ProjectileReductionEligibility.Kind): Bucket<T> = when (kind) {
        ProjectileReductionEligibility.Kind.AUTOCANNON -> autocannon
        ProjectileReductionEligibility.Kind.MACHINE_GUN -> machineGun
    }

    fun contains(value: T): Boolean = autocannon.contains(value) || machineGun.contains(value)

    fun add(value: T, kind: ProjectileReductionEligibility.Kind) {
        val target = bucket(kind)
        if (target.contains(value)) return
        val alreadyEnrolled = if (target === autocannon) machineGun.remove(value) else autocannon.remove(value)
        target.add(value)
        if (!alreadyEnrolled && !active && size >= START_AT) {
            beginEpisode()
        }
    }

    fun remove(value: T) {
        if (autocannon.remove(value) || machineGun.remove(value)) {
            if (active && size < STOP_AT) {
                endEpisode()
            }
        }
    }

    private fun beginEpisode() {
        active = true
        pendingNotice = true
        onEpisodeStart()
    }

    private fun endEpisode() {
        active = false
        pendingNotice = false
        healthyTicks = 0
    }

    fun committedRemoval(value: T): Boolean {
        val ours = discarding === value && contains(value)
        if (ours) {
            discarding = null
        }
        remove(value)
        return ours
    }

    fun removeIf(predicate: (T) -> Boolean) {
        for (index in autocannon.members.lastIndex downTo 0) {
            val member = autocannon.members[index]
            if (predicate(member)) {
                remove(member)
            }
        }
        for (index in machineGun.members.lastIndex downTo 0) {
            val member = machineGun.members[index]
            if (predicate(member)) {
                remove(member)
            }
        }
    }

    private fun currentTier(): Bucket<T> = if (autocannon.members.isNotEmpty()) autocannon else machineGun

    private fun canTrimTo(target: Int): Boolean = active && !pendingNotice && size > target

    private fun validate(
        tier: Bucket<T>,
        member: T,
        target: Int,
        liveKind: (T) -> ProjectileReductionEligibility.Kind?
    ): Boolean {
        if (!tier.contains(member)) return false
        val kind = liveKind(member)
        if (!canTrimTo(target) || !tier.contains(member)) return false
        if (kind == null) {
            remove(member)
            return false
        }
        if (bucket(kind) !== tier) {
            add(member, kind)
            return false
        }
        return true
    }

    fun drain(
        tick: Int,
        averageTickMillis: Double,
        started: () -> Unit,
        liveKind: (T) -> ProjectileReductionEligibility.Kind?,
        discard: (T) -> Boolean
    ): Int {
        if (lastDrainTick == tick.toLong()) return 0
        if (!active) {
            if (size < START_AT || averageTickMillis <= TICK_BUDGET_MS) {
                return 0
            }
            beginEpisode()
        }

        lastDrainTick = tick.toLong()
        if (pendingNotice) {
            pendingNotice = false
            started()
        }
        if (!active || pendingNotice) return 0

        val initialSize = size
        if (averageTickMillis <= TICK_BUDGET_MS && initialSize <= START_AT) {
            healthyTicks++
            if (healthyTicks >= RECOVERY_TICKS) {
                endEpisode()
            }
            return 0
        }

        healthyTicks = 0
        val relief = ceil((averageTickMillis - TICK_BUDGET_MS) * ROUNDS_PER_EXCESS_MS).toInt().coerceIn(0, MAX_PER_TICK)
        val target = (min(initialSize, START_AT) - relief).coerceAtLeast(STOP_AT)
        val budget = initialSize - target
        var discarded = 0

        while (discarded < budget && canTrimTo(target)) {
            val tier = currentTier()
            val n = tier.members.size
            val first = tier.members[random.nextInt(n)]
            val second = tier.members[random.nextInt(n)]
            if (!validate(tier, first, target, liveKind)) continue
            if (first !== second && !validate(tier, second, target, liveKind)) continue
            if (currentTier() !== tier || !tier.contains(first)) continue

            val victim = if (first !== second && ageOf.applyAsInt(second) > ageOf.applyAsInt(first)) second else first
            discarding = victim
            val removed = try {
                discard(victim)
            } finally {
                discarding = null
            }
            if (!removed) break
            remove(victim)
            discarded++
        }

        return discarded
    }

    private class Bucket<T : Any> {
        val members = ArrayList<T>()
        private val indices = Reference2IntOpenHashMap<T>().apply { defaultReturnValue(-1) }

        fun contains(value: T): Boolean = indices.containsKey(value)

        fun add(value: T) {
            indices.put(value, members.size)
            members.add(value)
        }

        fun remove(value: T): Boolean {
            val index = indices.removeInt(value)
            if (index < 0) return false
            val tail = members.removeAt(members.lastIndex)
            if (index < members.size) {
                members[index] = tail
                indices.put(tail, index)
            }
            return true
        }
    }

    companion object {
        const val START_AT: Int = 15000
        const val STOP_AT: Int = 10000
        const val MAX_PER_TICK: Int = 128
        private const val TICK_BUDGET_MS: Double = 50.0
        private const val ROUNDS_PER_EXCESS_MS: Double = 8.0
        private const val RECOVERY_TICKS: Int = 20
    }
}
