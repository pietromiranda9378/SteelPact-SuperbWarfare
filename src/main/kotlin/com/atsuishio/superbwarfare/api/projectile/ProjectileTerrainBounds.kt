package com.atsuishio.superbwarfare.api.projectile

internal object ProjectileTerrainBounds {
    fun intersects(
        minY: Double,
        maxY: Double,
        dy: Double,
        lookAhead: Int,
        padding: Double,
        minBuildHeight: Int,
        maxBuildHeight: Int
    ): Boolean {
        require(minY.isFinite() && maxY.isFinite() && minY <= maxY && dy.isFinite())
        require(lookAhead in 0..8 && padding.isFinite() && padding >= 0.0 && minBuildHeight < maxBuildHeight)
        val scale = (1 + lookAhead).toDouble()
        return minY + minOf(0.0, dy * scale) - padding < maxBuildHeight
            && maxY + maxOf(0.0, dy * scale) + padding >= minBuildHeight
    }
}
