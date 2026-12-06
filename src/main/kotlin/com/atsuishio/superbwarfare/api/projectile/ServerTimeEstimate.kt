package com.atsuishio.superbwarfare.api.projectile

object ServerTimeEstimate {
    private val filter = ServerTimeFilter()

    @JvmStatic
    fun accept(gameTime: Long, nowNs: Long) {
        filter.accept(gameTime, nowNs)
    }

    @JvmStatic
    fun tick(nowNs: Long) {
        filter.tick(nowNs)
    }

    @JvmStatic
    fun serverTime(): Double? {
        return filter.serverTime.takeIf { !it.isNaN() }
    }

    @JvmStatic
    fun rate(): Double {
        return filter.rate
    }

    @JvmStatic
    fun rateMeasured(): Boolean {
        return filter.rateMeasured
    }

    @JvmStatic
    fun reset() {
        filter.reset()
    }
}
