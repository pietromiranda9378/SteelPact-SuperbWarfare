package com.atsuishio.superbwarfare.api.vehicle.presentation

import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

data class VehicleModuleHudHealth(
    val health: Float,
    val maximum: Float,
    val destroyed: Boolean
)

data class VehicleModuleHudState(
    val engine: VehicleModuleHudHealth?,
    val leftTrack: VehicleModuleHudHealth?,
    val rightTrack: VehicleModuleHudHealth?,
    val weapon: VehicleModuleHudHealth?
)

data class VehicleModuleHudDamage(
    val fill: Int,
    val outline: Int,
    val destroyed: Boolean
) {
    companion object {
        @JvmField
        val FULL_COLOR: Int = -13708968

        @JvmField
        val HALF_COLOR: Int = -9894

        @JvmField
        val EMPTY_COLOR: Int = -16777216

        @JvmField
        val DESTROYED_OUTLINE: Int = -53200

        @JvmField
        val INVALID_COLOR: Int = -65281

        @JvmField
        val UNKNOWN = VehicleModuleHudDamage(-8549996, -8549996, false)

        @JvmField
        val DESTROYED = VehicleModuleHudDamage(EMPTY_COLOR, DESTROYED_OUTLINE, true)

        @JvmField
        val INVALID = VehicleModuleHudDamage(INVALID_COLOR, INVALID_COLOR, false)

        private val logger = LoggerFactory.getLogger(VehicleModuleHudDamage::class.java)
        private const val OVER_MAXIMUM_TOLERANCE = 1.001f
        private val reported = ConcurrentHashMap.newKeySet<String>()

        @JvmStatic
        fun from(module: VehicleModuleHudHealth?): VehicleModuleHudDamage {
            if (module == null) return UNKNOWN
            if (module.destroyed) return DESTROYED
            val health = module.health
            val maximum = module.maximum
            if (!health.isInfinite() &&
                !health.isNaN() &&
                !maximum.isInfinite() &&
                !maximum.isNaN() &&
                maximum > 0.0f &&
                health <= maximum * OVER_MAXIMUM_TOLERANCE
            ) {
                if (health <= 0.0f) return DESTROYED
                val color = gradient(health.toDouble() / maximum.toDouble())
                return VehicleModuleHudDamage(color, color, false)
            }
            val problem = "health $health of maximum $maximum"
            if (reported.add(problem)) {
                logger.error("[SBW HUD] Module health cannot be drawn: {}", problem)
            }
            return INVALID
        }

        fun gradient(fraction: Double): Int {
            require(!fraction.isNaN()) { "health fraction is NaN" }
            val f = fraction.coerceIn(0.0, 1.0)
            return if (f >= 0.5) {
                mix(HALF_COLOR, FULL_COLOR, (f - 0.5) * 2.0)
            } else {
                mix(EMPTY_COLOR, HALF_COLOR, f * 2.0)
            }
        }

        private fun mix(from: Int, to: Int, t: Double): Int {
            fun channel(shift: Int): Int {
                val a = (from ushr shift) and 0xFF
                val b = (to ushr shift) and 0xFF
                return (a + (b - a) * t).roundToInt().coerceIn(0, 255) shl shift
            }
            return -16777216 or channel(16) or channel(8) or channel(0)
        }
    }
}

interface VehicleModuleHudProvider {
    fun vehicleModuleHudState(): VehicleModuleHudState
}
