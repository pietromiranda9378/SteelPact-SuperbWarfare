package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.LivingEntity
import java.util.UUID

object VehicleWeaponShotDiagnostics {
    private const val MAX_KEYS = 256
    private const val REPEAT_INTERVAL_TICKS = 20L

    private val enabled: Boolean
        get() = EliteDiagnostics.isServerEnabled()

    private val attempts = object : LinkedHashMap<AttemptKey, LastAttempt>(MAX_KEYS, 0.75F, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<AttemptKey, LastAttempt>): Boolean {
            return size > MAX_KEYS
        }
    }

    @JvmStatic
    fun isEnabled(): Boolean = enabled

    @JvmStatic
    fun recordBoundary(
        vehicle: VehicleEntity,
        controller: LivingEntity?,
        weaponName: String?,
        boundary: Boundary,
        detail: String,
    ) {
        if (!enabled) return
        val normalized = detail.trim().take(96).ifBlank { "UNSPECIFIED" }
        emit(vehicle, controller, weaponName, "${boundary.name}:$normalized")
    }

    @JvmStatic
    fun recordCanShootFailure(vehicle: VehicleEntity, controller: LivingEntity?, weaponName: String?, data: GunData) {
        if (!enabled) return
        val failures = ArrayList<String>(6)
        val projectileAmount = runCatching { data.get(GunProp.PROJECTILE_AMOUNT) }.getOrNull()
        if (projectileAmount == null) {
            failures.add("PROJECTILE_COUNT_UNREADABLE")
        } else if (projectileAmount <= 0) {
            failures.add("PROJECTILE_COUNT")
        }

        val overHeat = runCatching { data.overHeat.get() }.getOrNull()
        if (overHeat == null) {
            failures.add("OVERHEAT_UNREADABLE")
        } else if (overHeat) {
            failures.add("OVERHEAT")
        }

        val heatPerShoot = runCatching { data.get(GunProp.HEAT_PER_SHOOT) }.getOrNull()
        val heat = runCatching { data.heat.get() }.getOrNull()
        if (heatPerShoot != null && heat != null) {
            if (heatPerShoot > 100.0 + heatPerShoot - heat) {
                failures.add("HEAT")
            }
        } else {
            failures.add("HEAT_UNREADABLE")
        }

        val reloading = runCatching { data.reloading() }
        if (reloading.exceptionOrNull() == null) {
            if (reloading.getOrThrow()) failures.add("RELOAD")
        } else {
            failures.add("RELOAD_UNREADABLE")
        }

        val charging = runCatching { data.charging() }
        if (charging.exceptionOrNull() == null) {
            if (charging.getOrThrow()) failures.add("CHARGE")
        } else {
            failures.add("CHARGE_UNREADABLE")
        }

        val bolt = runCatching { data.bolt.needed.get() }
        if (bolt.exceptionOrNull() == null) {
            if (bolt.getOrThrow()) failures.add("BOLT")
        } else {
            failures.add("BOLT_UNREADABLE")
        }

        val ammoCost = runCatching { data.get(GunProp.AMMO_COST_PER_SHOOT) }.getOrNull()
        val ammo = runCatching { vehicle.getAmmo(data) }.getOrNull()
        if (ammoCost != null && ammo != null) {
            if (ammo < ammoCost) failures.add("AMMO")
        } else {
            failures.add("AMMO_UNREADABLE")
        }

        if (failures.isEmpty()) {
            failures.add("CUSTOM_OR_UNCLASSIFIED")
        }
        recordBoundary(vehicle, controller, weaponName, Boundary.CAN_SHOOT, failures.joinToString("+"))
    }

    @JvmStatic
    fun recordProjectileBoundary(parameters: ShootParameters, boundary: Boundary, detail: String) {
        if (!enabled) return
        val vehicle = parameters.ammoSupplier as? VehicleEntity
            ?: parameters.shooter?.vehicle as? VehicleEntity
            ?: return
        val controller = parameters.shooter as? LivingEntity
        val weaponName = parameters.frameReference?.weaponName ?: "<unknown>"
        recordBoundary(vehicle, controller, weaponName, boundary, detail)
    }

    @JvmStatic
    fun record(vehicle: VehicleEntity, controller: LivingEntity?, weaponName: String?, result: ShotResult) {
        if (enabled && !result.isAccepted) {
            emit(vehicle, controller, weaponName, "RESULT:${result.reason.name}")
        }
    }

    private fun emit(vehicle: VehicleEntity, controller: LivingEntity?, weaponName: String?, reason: String) {
        if (!enabled) return
        val key = AttemptKey(
            vehicleUuid = vehicle.uuid,
            dimension = vehicle.level().dimension().location().toString(),
            controllerUuid = controller?.uuid,
            seatIndex = vehicle.getSeatIndex(controller),
            weaponName = weaponName?.takeIf { it.isNotBlank() } ?: "<selected>"
        )
        val tick = vehicle.tickCount.toLong()
        val shouldEmit = synchronized(attempts) {
            val previous = attempts[key]
            val elapsed = if (previous != null) tick - previous.tick else Long.MAX_VALUE
            val emit = previous == null || previous.reason != reason || elapsed >= REPEAT_INTERVAL_TICKS || elapsed < 0L
            if (emit) {
                attempts[key] = LastAttempt(tick, reason)
            }
            emit
        }
        if (shouldEmit) {
            EliteDiagnostics.record(
                vehicle,
                "weapon",
                "rejected",
                "controller",
                controller?.uuid,
                "seat",
                key.seatIndex,
                "weapon",
                key.weaponName,
                "reason",
                reason
            )
        }
    }

    private data class AttemptKey(
        val vehicleUuid: UUID,
        val dimension: String,
        val controllerUuid: UUID?,
        val seatIndex: Int,
        val weaponName: String,
    )

    enum class Boundary {
        INPUT,
        SCHEDULER,
        SELECTION,
        CAN_SHOOT,
        BELT,
        PROJECTILE_ENTITY,
        PROJECTILE_PROFILE,
        INSERTION,
    }

    private data class LastAttempt(
        val tick: Long,
        val reason: String,
    )
}
