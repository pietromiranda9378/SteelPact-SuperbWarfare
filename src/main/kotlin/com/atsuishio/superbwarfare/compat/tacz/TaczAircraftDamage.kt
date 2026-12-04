package com.atsuishio.superbwarfare.compat.tacz

import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules
import java.util.Locale
import net.minecraft.resources.ResourceLocation

object TaczAircraftDamage {

    private val aircraftRocketAmmoIds = setOf(
        "tacz:rpg_rocket",
        "sbw_flans:pg7v",
    )

    private val fiftyCalibreAmmoIds = setOf(
        "tacz:50bmg",
        "tacz:50ae",
        "tacz:500mag",
        "ea:50gi",
        "ea:50beowulf",
        "ea:127x55",
        "ea:127x108",
        "suffuse:12.7x55",
        "suffuse:12.7x108mm",
        "sbw_flans:50_action_express",
    )

    private val rocketTokens = listOf(
        "rpg",
        "pg7",
        "pg_7",
        "pf89",
        "pf98",
        "at4",
        "law",
        "m72",
        "smaw",
        "gustaf",
        "panzerfaust",
        "pzf",
        "javelin",
        "nlaw",
        "matador",
        "dzj",
        "rpo",
        "shmel",
        "spg",
        "rocket",
        "bazooka",
        "stinger",
        "igla",
        "strela",
        "fim92",
        "fim_92",
        "manpads",
        "atgm",
        "hj8",
        "hj_8",
        "tow",
        "kornet",
        "metis",
        "konkurs",
        "fagot",
        "eryx",
        "milan",
    )

    private val grenadeLauncherTokens = listOf(
        "m32",
        "mgl",
        "rg6",
        "m79",
        "m203",
        "gp25",
        "gp_25",
        "ags",
        "gm94",
        "gm_94",
        "qlu",
        "qlz",
        "lg3",
        "lg5",
        "40mm",
        "35mm",
        "grenade",
    )

    @JvmStatic
    fun damageForAmmo(ammoId: ResourceLocation?, targetMaxHealth: Float): Float {
        val id = ammoId?.toString()
        if (id in aircraftRocketAmmoIds) {
            return if (targetMaxHealth.isFinite() && targetMaxHealth > 0.0f) {
                AircraftHitRules.rocket(targetMaxHealth.toDouble()).toFloat()
            } else {
                0.2f
            }
        }
        return if (id in fiftyCalibreAmmoIds) 2.5f else 0.2f
    }

    @JvmStatic
    fun damageForBullet(
        ammoId: ResourceLocation?,
        gunId: ResourceLocation?,
        explosion: Boolean,
        explosionDamage: Float,
        explosionRadius: Float,
        targetMaxHealth: Float,
    ): Float {
        if (ammoId?.toString() in aircraftRocketAmmoIds) {
            return damageForAmmo(ammoId, targetMaxHealth)
        }
        if (!explosion || !targetMaxHealth.isFinite() || targetMaxHealth <= 0.0f) {
            return damageForAmmo(ammoId, targetMaxHealth)
        }
        val ammoPath = ammoId?.path?.lowercase(Locale.ROOT) ?: ""
        val gunPath = gunId?.path?.lowercase(Locale.ROOT) ?: ""
        val combined = "$ammoPath $gunPath"
        val isGrenadeLauncher = grenadeLauncherTokens.any { it in combined }
        val isRocket = rocketTokens.any { it in combined } || (!isGrenadeLauncher && (explosionRadius >= 4.0f || explosionDamage >= 60.0f))
        return if (isRocket && !isGrenadeLauncher) {
            AircraftHitRules.rocket(targetMaxHealth.toDouble()).toFloat()
        } else {
            (targetMaxHealth * 0.25f).coerceIn(24.0f, 65.0f)
        }
    }
}
