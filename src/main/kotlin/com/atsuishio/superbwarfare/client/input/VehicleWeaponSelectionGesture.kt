package com.atsuishio.superbwarfare.client.input

class VehicleWeaponSelectionGesture {
    enum class Action {
        NONE,
        SELECT_PRIMARY_TWO,
        CYCLE_SECONDARY
    }

    private var startedAt: Long? = null
    private var completed: Boolean = false
    private var binding: Any = Unit

    fun bind(identity: Any) {
        if (binding != identity) {
            cancel()
            binding = identity
        }
    }

    fun press(nowNanos: Long) {
        if (startedAt == null) {
            startedAt = nowNanos
            completed = false
        }
    }

    fun advance(nowNanos: Long): Action {
        val start = startedAt ?: return Action.NONE
        if (nowNanos - start < 0L) {
            cancel()
            return Action.NONE
        }
        if (!completed && nowNanos - start >= HOLD_NANOS) {
            completed = true
            return Action.CYCLE_SECONDARY
        }
        return Action.NONE
    }

    fun release(nowNanos: Long): Action {
        if (startedAt == null) {
            return Action.NONE
        }
        val thresholdAction = advance(nowNanos)
        val result = when {
            thresholdAction != Action.NONE -> thresholdAction
            startedAt != null && !completed -> Action.SELECT_PRIMARY_TWO
            else -> Action.NONE
        }
        cancel()
        return result
    }

    fun progress(nowNanos: Long): Float? {
        val start = startedAt ?: return null
        return ((nowNanos - start).toDouble() / HOLD_NANOS.toDouble()).coerceIn(0.0, 1.0).toFloat()
    }

    fun cancel() {
        startedAt = null
        completed = false
    }

    companion object {
        const val HOLD_MILLIS = 400L
        const val FEEDBACK_DELAY_MILLIS = 100L
        const val HOLD_NANOS = 400_000_000L
        const val FEEDBACK_DELAY_NANOS = 100_000_000L
        private const val FEEDBACK_START_PROGRESS = 0.25f

        fun feedbackProgress(fullHoldProgress: Float?): Float? {
            val progress = fullHoldProgress?.takeIf { it.isFinite() && it >= FEEDBACK_START_PROGRESS } ?: return null
            return ((progress - FEEDBACK_START_PROGRESS) / (1.0f - FEEDBACK_START_PROGRESS)).coerceIn(0.0f, 1.0f)
        }
    }
}
