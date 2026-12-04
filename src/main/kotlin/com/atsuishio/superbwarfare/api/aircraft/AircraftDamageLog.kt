package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraftforge.registries.ForgeRegistries
import java.util.Locale

object AircraftDamageLog {
    private const val ALWAYS_FROM_MM: Double = 20.0
    private const val QUIET_BELOW_HP: Double = 10.0

    @JvmStatic
    fun hit(
        vehicle: VehicleEntity,
        projectile: Entity?,
        kind: String,
        calibre: Double?,
        damage: Double,
        healthBefore: Float,
        accepted: Boolean,
    ) {
        val quiet = (damage < QUIET_BELOW_HP && (calibre ?: 0.0) < ALWAYS_FROM_MM) ||
            (!accepted && healthBefore <= 0.0f)
        val calText = calibre?.let { java.lang.String.format(Locale.ROOT, "%.1f", it) } ?: "-"
        val detail = java.lang.String.format(
            Locale.ROOT,
            "kind=%s cal=%s damage=%.1f hp=%.1f->%.1f/%.0f%s",
            kind,
            calText,
            damage,
            healthBefore,
            vehicle.health,
            vehicle.maxHealth,
            if (accepted) "" else " REJECTED",
        )
        emit(
            vehicle,
            "HIT",
            quiet,
            detail,
            "projectile",
            projectile?.type,
            "kind",
            kind,
            "calibre",
            calibre,
            "damage",
            damage,
            "health_before",
            healthBefore,
            "health_after",
            vehicle.health,
            "accepted",
            accepted,
        )
    }

    @JvmOverloads
    @JvmStatic
    fun event(vehicle: VehicleEntity, event: String, detail: String, quiet: Boolean = false) {
        emit(vehicle, event, quiet, detail, "detail", detail)
    }

    private fun emit(vehicle: VehicleEntity, event: String, quiet: Boolean, detail: String, vararg fields: Any?) {
        val diagnostics = EliteDiagnostics.isEnabled(vehicle.level())
        if (diagnostics) {
            EliteDiagnostics.record(vehicle, "aircraft_damage_model", event, *fields)
        }
        if (diagnostics || !quiet) {
            Mod.LOGGER.info(
                "[Aircraft Damage] {} aircraft={} {}",
                event,
                ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type),
                detail,
            )
        }
    }
}
