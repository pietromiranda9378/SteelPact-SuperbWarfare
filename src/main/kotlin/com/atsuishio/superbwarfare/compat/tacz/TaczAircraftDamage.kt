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
        if (id in fiftyCalibreAmmoIds) return 2.5f
        val p = ammoId?.path?.lowercase(Locale.ROOT) ?: return 0.2f
        return when {
            "20x" in p || "20mm" in p -> 5.5f
            "145x114" in p || "14_5" in p -> 4.0f
            "50bmg" in p || "127x99" in p || "127x108" in p || "12.7x108" in p -> 2.5f
            "408" in p || "338" in p || "300wm" in p || "300_win" in p -> 1.4f
            "762x54" in p || "762x51" in p || "308" in p || "3006" in p || "30_06" in p || "792x57" in p || "68x51" in p || "creedmoor" in p -> 0.9f
            "556" in p || "223" in p || "545" in p || "58x42" in p || "762x39" in p || "300blk" in p || "9x39" in p -> 0.5f
            "57x28" in p || "46x30" in p -> 0.35f
            else -> 0.15f
        }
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
