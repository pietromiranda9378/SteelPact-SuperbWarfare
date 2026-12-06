package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.nbt.CompoundTag

internal object FarProjectileLifetime {
    const val MAX_TICKS: Int = 140
    const val BULLET_TTL_TICKS: Int = 160
    private const val KEY: String = "sbwFarProjectileLifetime"
    private const val HELD: String = "Held"

    fun expired(
        data: CompoundTag,
        now: Long,
        dimension: String,
        nativeLifetime: Int,
        age: Int,
        maximumTicks: Int = MAX_TICKS
    ): Boolean {
        if (now < 0L || maximumTicks !in 1..40000) {
            return true
        }
        if (!data.contains(KEY)) {
            val remaining = nativeLifetime.coerceIn(1, maximumTicks).toLong() - age.coerceAtLeast(0)
            if (remaining <= 0L || now > Long.MAX_VALUE - remaining) {
                return true
            }
            val state = CompoundTag()
            state.putInt("Version", 1)
            state.putLong("Born", now)
            state.putLong("Last", now)
            state.putLong("Deadline", now + remaining)
            state.putString("Dimension", dimension)
            data.put(KEY, state)
        }

        if (!data.contains(KEY, 10)) {
            return true
        }
        val state = data.getCompound(KEY)
        if (!state.contains("Version", 3) ||
            state.getInt("Version") != 1 ||
            !state.contains("Born", 4) ||
            !state.contains("Last", 4) ||
            !state.contains("Deadline", 4) ||
            !state.contains("Dimension", 8)
        ) {
            return true
        }

        val born = state.getLong("Born")
        val last = state.getLong("Last")
        val deadline = state.getLong("Deadline")
        val held = held(state)
        if (born < 0L ||
            last < born ||
            now < last ||
            deadline <= born ||
            deadline - born > maximumTicks ||
            held < 0L ||
            held > Long.MAX_VALUE - deadline ||
            state.getString("Dimension") != dimension ||
            now >= deadline + held
        ) {
            return true
        }
        state.putLong("Last", now)
        return false
    }

    private fun held(state: CompoundTag): Long {
        return if (state.contains(HELD, 4)) state.getLong(HELD) else 0L
    }

    fun elapsedTicks(data: CompoundTag, now: Long): Long {
        if (!data.contains(KEY, 10)) {
            return -1L
        }
        val state = data.getCompound(KEY)
        if (!state.contains("Born", 4)) {
            return -1L
        }
        val born = state.getLong("Born")
        val held = held(state)
        return if (born >= 0L && now >= born && held >= 0L) (now - born - held).coerceAtLeast(0L) else -1L
    }

    fun accepted(data: CompoundTag, dimension: String): Accepted? {
        val state = data.get(KEY) as? CompoundTag ?: return null
        val held = held(state)
        return Accepted(
            state,
            dimension,
            state.getLong("Deadline") + held,
            state.getLong("Last"),
            state.getLong("Born"),
            held
        )
    }

    class Accepted internal constructor(
        private val state: CompoundTag,
        private val dimension: String,
        private val deadline: Long,
        private var last: Long,
        val born: Long = state.getLong("Born"),
        val held: Long = held(state)
    ) {
        private var persisted: Long = last

        fun elapsedAt(now: Long): Long {
            return (now - born - held).coerceAtLeast(0L)
        }

        fun advance(now: Long, dimensionKey: String): Boolean {
            if (dimensionKey == dimension && now >= last && now < deadline) {
                last = now
                return true
            }
            return false
        }

        fun flush() {
            if (persisted != last) {
                state.putLong("Last", last)
                persisted = last
            }
        }
    }
}
