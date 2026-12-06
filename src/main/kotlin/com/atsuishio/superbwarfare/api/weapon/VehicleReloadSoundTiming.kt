package com.atsuishio.superbwarfare.api.weapon

object VehicleReloadSoundTiming {
    @JvmStatic
    fun ticksUntilCompletion(rawTimer: Int): Int {
        return (rawTimer.toLong() - 2L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    }

    @JvmStatic
    fun countdownFor(
        reloadDurationTicks: Int,
        clipDurationTicks: Int,
        legacyCountdown: Int,
        timerOffsetTicks: Int
    ): Int {
        if (reloadDurationTicks <= 0) return 0

        val maxCountdown = reloadDurationTicks.toLong() + timerOffsetTicks.coerceAtLeast(0)
        return if (clipDurationTicks <= 0 && legacyCountdown > 0) {
            legacyCountdown.coerceIn(1, maxCountdown.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        } else {
            val effectiveClip = if (clipDurationTicks > 0) {
                clipDurationTicks.coerceAtMost(reloadDurationTicks)
            } else {
                reloadDurationTicks
            }
            val elapsed = (reloadDurationTicks - effectiveClip).coerceAtLeast(0).toLong()
            (reloadDurationTicks.toLong() - elapsed + 2L).coerceIn(1L, maxCountdown).toInt()
        }
    }
}
