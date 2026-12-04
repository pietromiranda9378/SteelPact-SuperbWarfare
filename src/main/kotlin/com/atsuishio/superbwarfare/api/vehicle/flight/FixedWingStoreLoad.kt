package com.atsuishio.superbwarfare.api.vehicle.flight

data class FixedWingStoreLoad(
    val massScale: Double,
    val rollScale: Double,
    val extraDragPerMetre: Double,
) {
    init {
        require(massScale.isFinite() && massScale in 0.05..1.0)
        require(rollScale.isFinite() && rollScale in 0.05..1.0)
        require(extraDragPerMetre.isFinite() && extraDragPerMetre >= 0.0)
    }

    companion object {
        @JvmField
        val CLEAN: FixedWingStoreLoad = FixedWingStoreLoad(1.0, 1.0, 0.0)
    }
}
