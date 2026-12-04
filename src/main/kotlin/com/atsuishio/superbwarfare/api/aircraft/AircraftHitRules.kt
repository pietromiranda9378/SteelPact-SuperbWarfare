package com.atsuishio.superbwarfare.api.aircraft

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object AircraftHitRules {
    private val GUN_MM: DoubleArray = doubleArrayOf(7.62, 12.7, 14.5, 20.0, 23.0, 25.0, 30.0, 37.0, 40.0, 57.0)
    private val GUN_HP: DoubleArray = doubleArrayOf(2.4, 6.5, 9.5, 14.0, 17.0, 20.0, 26.0, 36.0, 42.0, 80.0)

    const val LETHAL_CALIBRE_MM: Double = 70.0
    const val ROCKET_FRACTION: Double = 0.7
    const val ROCKET_CAP: Double = 350.0
    const val ATGM_FRACTION: Double = 0.9
    const val ATGM_CAP: Double = 600.0
    const val SMALL_MISSILE_MAX_KG: Double = 8.0
    const val SMALL_MISSILE_REFERENCE_HP: Double = 600.0
    const val PROXIMITY_FLOOR: Double = 0.6
    const val SHELL_BASE_HP: Double = 150.0
    const val SHELL_HP_PER_MM: Double = 2.0
    const val MISSILE_FUSE_REACH: Double = 7.0
    const val MISSILE_HIT_FLOOR: Double = 0.8
    const val AAM_REFERENCE_HP: Double = 600.0
    const val AAM_REFERENCE_KG: Double = 4.6
    const val AAM_REFERENCE_SHARE: Double = 0.66
    const val AAM_MAX_SHARE: Double = 2.0

    @JvmStatic
    fun gun(calibreMm: Double?): Double? {
        if (calibreMm == null || !calibreMm.isFinite() || calibreMm < 1.0) return null
        if (calibreMm <= GUN_MM[0]) {
            return GUN_HP[0] * max(0.25, calibreMm / GUN_MM[0])
        }
        for (i in 1 until GUN_MM.size) {
            if (calibreMm <= GUN_MM[i]) {
                return GUN_HP[i - 1] + (calibreMm - GUN_MM[i - 1]) / (GUN_MM[i] - GUN_MM[i - 1]) * (GUN_HP[i] - GUN_HP[i - 1])
            }
        }
        return GUN_HP.last() + (calibreMm - GUN_MM.last()) / (LETHAL_CALIBRE_MM - GUN_MM.last()) * LETHAL_CALIBRE_MM
    }

    @JvmStatic
    fun shell(calibreMm: Double?): Double {
        val mm = calibreMm?.takeIf { it.isFinite() && it > 0.0 } ?: LETHAL_CALIBRE_MM
        return SHELL_BASE_HP + (mm - LETHAL_CALIBRE_MM).coerceAtLeast(0.0) * SHELL_HP_PER_MM
    }

    @JvmStatic
    fun rocket(targetMaxHealth: Double): Double = min(ROCKET_FRACTION * targetMaxHealth, ROCKET_CAP)

    @JvmStatic
    fun atgm(targetMaxHealth: Double): Double = min(ATGM_FRACTION * targetMaxHealth, ATGM_CAP)

    @JvmOverloads
    @JvmStatic
    fun missile(kg: Double, targetMaxHealth: Double, proximity: Double = 1.0): Double {
        val charge = if (kg.isFinite() && kg > 0.0) kg else 1.0
        val base = if (charge < SMALL_MISSILE_MAX_KG) {
            (0.55 + 0.2 * ((charge - 0.5) / 7.5).coerceIn(0.0, 1.0)) * min(targetMaxHealth, SMALL_MISSILE_REFERENCE_HP)
        } else {
            1000.0 * (charge / 20.0).pow(0.3)
        }
        return base * proximity.coerceIn(0.0, 1.0)
    }

    @JvmStatic
    fun proximity(distance: Double, severeRadius: Double): Double {
        if (!distance.isFinite() || distance < 0.0 || severeRadius <= 0.0 || distance > severeRadius) {
            return 0.0
        }
        return 1.0 - (1.0 - PROXIMITY_FLOOR) * (distance / severeRadius)
    }

    @JvmStatic
    fun missileHit(missileClass: MissileClass, targetMaxHealth: Double): Double {
        return missileClass.share * min(targetMaxHealth.coerceAtLeast(0.0), missileClass.referenceHp)
    }

    @JvmStatic
    fun aamHit(kg: Double, targetMaxHealth: Double): Double {
        return aamShare(kg) * min(targetMaxHealth.coerceAtLeast(0.0), AAM_REFERENCE_HP)
    }

    @JvmStatic
    fun aamShare(kg: Double): Double {
        if (!kg.isFinite() || kg <= 0.0) return 0.0
        val ratio = kg / AAM_REFERENCE_KG
        return min(AAM_MAX_SHARE, AAM_REFERENCE_SHARE * ratio.pow(if (ratio >= 1.0) 0.52 else 0.11))
    }

    @JvmStatic
    fun aamSecondSection(kg: Double): Double {
        return (0.15 + 0.35 * (aamShare(kg) - 0.4)).coerceIn(0.15, 0.5)
    }

    @JvmStatic
    fun missileProximity(distance: Double, severeRadius: Double): Double {
        val reach = max(MISSILE_FUSE_REACH, if (severeRadius.isFinite()) severeRadius else 0.0)
        if (!distance.isFinite() || distance < 0.0 || distance > reach) return 0.0
        return 1.0 - (1.0 - MISSILE_HIT_FLOOR) * (distance / reach)
    }

    @JvmStatic
    fun kind(munition: String?, hullClass: String?, calibreMm: Double?): Kind {
        val key = munition ?: ""
        return when {
            key == "atgm" || key == "sam" -> {
                if (hullClass == "ATGM" || hullClass == "HEAT") Kind.ATGM else Kind.MISSILE
            }
            key == "rocket" -> Kind.ROCKET
            key == "tank_shell" -> Kind.TANK_SHELL
            (key == "heat_fs" || key == "he") && (calibreMm == null || calibreMm >= LETHAL_CALIBRE_MM) -> Kind.TANK_SHELL
            calibreMm != null && calibreMm >= LETHAL_CALIBRE_MM -> Kind.TANK_SHELL
            else -> Kind.GUN
        }
    }

    enum class Kind {
        GUN,
        TANK_SHELL,
        ROCKET,
        ATGM,
        MISSILE,
    }

    enum class MissileClass(val share: Double, val referenceHp: Double) {
        SHORT(0.46, 600.0),
        MEDIUM(0.8, 750.0),
        EXTREME(1.5, 1000.0),
    }
}
