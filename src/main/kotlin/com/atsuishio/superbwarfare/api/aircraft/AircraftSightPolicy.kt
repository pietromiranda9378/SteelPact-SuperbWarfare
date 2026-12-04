package com.atsuishio.superbwarfare.api.aircraft

object AircraftSightPolicy {
    @JvmStatic
    fun mayEnter(seat: Int, sightSeat: Int, weaponSeats: List<Int>): Boolean {
        return sightSeat >= 0 && seat >= 0 && (seat == 0 || seat == sightSeat || weaponSeats.contains(seat))
    }

    @JvmStatic
    fun stillActive(
        active: Boolean,
        enteredSeat: Int,
        currentSeat: Int,
        seatedAlive: Boolean,
        sightSeat: Int
    ): Boolean {
        return active && seatedAlive && sightSeat >= 0 && enteredSeat >= 0 && enteredSeat == currentSeat
    }

    @JvmStatic
    fun zoomLimit(podMaxZoom: Double?): Double {
        return (podMaxZoom ?: 1.0).coerceIn(1.0, 64.0)
    }
}
