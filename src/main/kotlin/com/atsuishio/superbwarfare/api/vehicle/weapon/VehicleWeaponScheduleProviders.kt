package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.gun.FireMode
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

object VehicleWeaponScheduleProviders {
    private const val LEGACY_DEFAULT_RPM = 240
    private const val ATGM_DEFAULT_RPM = 40
    private const val AUTOMATIC_RELEASE_GRACE_TICKS = 4
    private val nativeProviderId = Mod.loc("native_weapon_cadence")
    private val nativeProvider = object : VehicleWeaponScheduleProvider {
        override fun resolve(selection: VehicleWeaponSelection): VehicleWeaponScheduleProfile {
            val atgm = isAtgm(selection)
            val eventRpm = selection.gunData.get(GunProp.RPM).takeIf { it > 0 }
                ?: if (atgm) ATGM_DEFAULT_RPM else LEGACY_DEFAULT_RPM
            val projectiles = selection.gunData.get(GunProp.PROJECTILE_AMOUNT).coerceAtLeast(1)
            val repeatWhileHeld = selection.gunData.selectedFireModeInfo().mode != FireMode.SEMI
            return VehicleWeaponScheduleProfile(
                id = nativeProviderId,
                bulletRpm = bulletRpm(eventRpm, projectiles),
                eventRpm = eventRpm,
                projectilesPerEvent = projectiles,
                soundIntervalProjectiles = projectiles,
                repeatWhileHeld = repeatWhileHeld,
                preserveAcceptedCadenceAcrossPresses = atgm,
                releaseGraceTicks = if (repeatWhileHeld) AUTOMATIC_RELEASE_GRACE_TICKS else 0
            )
        }
    }
    private val providers = OrderedProviderRegistry<ResourceLocation, VehicleWeaponScheduleProvider>()

    const val GROUND_ATGM_MAX_RPM = 60
    const val LARGE_UNGUIDED_ROCKET_MAX_RPM = 360
    private val LARGE_UNGUIDED_ROCKET_PATTERN = Regex(
        "(^|[^a-z0-9])(tiny_tim|s24[a-z0-9]*|s25[a-z0-9]*|s13[a-z0-9]*|b13[a-z0-9]*|zuni|lau10|hvar|rp3|s1of|rs132|rs82|m8|matra_t10|hpsrak|srak|psrak)([^a-z0-9]|$)"
    )

    @JvmStatic
    fun register(id: ResourceLocation, provider: VehicleWeaponScheduleProvider) {
        providers.register(id, provider)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = providers.unregister(id)

    internal fun resolve(vehicle: VehicleEntity, controller: LivingEntity): ResolvedVehicleWeaponSchedule? {
        return resolve(vehicle, controller, vehicle.getSelectedWeapon(vehicle.getSeatIndex(controller)))
    }

    internal fun resolve(vehicle: VehicleEntity, controller: LivingEntity, weaponIndex: Int): ResolvedVehicleWeaponSchedule? {
        val seatIndex = vehicle.getSeatIndex(controller)
        if (seatIndex < 0 || weaponIndex < 0) return null
        val weaponName = vehicle.getGunName(seatIndex, weaponIndex) ?: return null
        val gunData = vehicle.getGunData(seatIndex, weaponIndex) ?: return null
        val selection = VehicleWeaponSelection(vehicle, controller, seatIndex, weaponIndex, weaponName, gunData)

        for ((providerId, provider) in providers.snapshot()) {
            try {
                val profile = provider.resolve(selection)
                if (profile != null) {
                    return ResolvedVehicleWeaponSchedule(providerId, provider, selection, applyCadencePolicy(selection, profile))
                }
            } catch (e: RuntimeException) {
                Mod.LOGGER.warn(
                    "Vehicle weapon schedule provider {} failed for entity {} seat {} weapon {}",
                    providerId,
                    vehicle.id,
                    seatIndex,
                    weaponIndex,
                    e
                )
            }
        }

        return ResolvedVehicleWeaponSchedule(
            nativeProviderId,
            nativeProvider,
            selection,
            applyCadencePolicy(selection, nativeProvider.resolve(selection))
        )
    }

    @JvmStatic
    fun hasSchedule(vehicle: VehicleEntity, controller: LivingEntity): Boolean {
        val seatIndex = vehicle.getSeatIndex(controller)
        val weaponIndex = vehicle.getSelectedWeapon(seatIndex)
        if (seatIndex < 0 || weaponIndex < 0) return false
        return vehicle.getGunName(seatIndex, weaponIndex) != null && vehicle.getGunData(seatIndex, weaponIndex) != null
    }

    private fun bulletRpm(eventRpm: Int, projectiles: Int): Int {
        return (eventRpm.toLong() * projectiles.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    private fun isAtgm(selection: VehicleWeaponSelection): Boolean {
        return VehicleWeaponGuidance.isAtgm(selection.gunData)
    }

    private fun applyCadencePolicy(
        selection: VehicleWeaponSelection,
        profile: VehicleWeaponScheduleProfile,
    ): VehicleWeaponScheduleProfile {
        val belt = selection.gunData.get(GunProp.PROJECTILE_BELT)
        val projectile = selection.gunData.get(GunProp.PROJECTILE)
        val profileId = projectile.profile ?: CustomData.LAUNCHABLE_ENTITY[projectile.itemId.trim()]?.profile
        val input = VehicleWeaponCadenceInput(
            beltFamily = belt?.family,
            roundId = ProjectileProfiles.resolve(profileId)?.combat?.roundId
        )
        val cadence = VehicleWeaponCadencePolicies.apply(input, profile)
        val capacity = VehicleFixedGunBanks.eventCapacity(cadence.eventRpm)
        val resolved = cadence.copy(
            heatPolicy = if (selection.gunData.get(GunProp.OVERHEAT_ENABLED)) cadence.heatPolicy else null,
            maxCatchUpEvents = max(cadence.maxCatchUpEvents, capacity ?: 2)
        )
        if (isAtgm(selection)) {
            val rate = atgmEventRpm(resolved.eventRpm, airborne(selection.vehicle))
            return resolved.copy(
                bulletRpm = bulletRpm(rate, resolved.projectilesPerEvent),
                eventRpm = rate,
                preserveAcceptedCadenceAcrossPresses = true,
                maxCatchUpEvents = 1
            )
        }
        val rocketRate = rocketEventRpm(
            resolved.eventRpm,
            selection.weaponName,
            selection.gunData.default.name,
            profileId?.toString(),
            projectile.itemId
        )
        val adjusted = if (rocketRate != resolved.eventRpm) {
            resolved.copy(
                bulletRpm = bulletRpm(rocketRate, resolved.projectilesPerEvent),
                eventRpm = rocketRate,
                maxCatchUpEvents = max(1, VehicleFixedGunBanks.eventCapacity(rocketRate) ?: 1)
            )
        } else {
            resolved
        }
        return consolidate(selection, adjusted, projectile.itemId)
    }

    internal fun isLargeUnguidedRocket(vararg identifiers: String?): Boolean {
        val joined = identifiers.filterNotNull().joinToString(" ") {
            it.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").lowercase(Locale.ROOT)
        }
        if (joined.isBlank()) return false
        return !joined.contains("laser") &&
            !joined.contains("apkws") &&
            !joined.contains("himars") &&
            !joined.contains("scud") &&
            LARGE_UNGUIDED_ROCKET_PATTERN.containsMatchIn(joined)
    }

    internal fun rocketEventRpm(authoredRpm: Int, vararg identifiers: String?): Int {
        return if (authoredRpm > 400 && isLargeUnguidedRocket(*identifiers)) {
            min(authoredRpm, LARGE_UNGUIDED_ROCKET_MAX_RPM)
        } else {
            authoredRpm
        }
    }

    internal fun atgmEventRpm(authoredRpm: Int, airborne: Boolean): Int {
        return if (airborne) authoredRpm else min(GROUND_ATGM_MAX_RPM, authoredRpm)
    }

    private fun airborne(vehicle: VehicleEntity): Boolean {
        return vehicle.vehicleType in setOf(VehicleType.AIRPLANE, VehicleType.HELICOPTER)
    }

    private fun consolidate(
        selection: VehicleWeaponSelection,
        profile: VehicleWeaponScheduleProfile,
        projectileItemId: String,
    ): VehicleWeaponScheduleProfile {
        return profile.consolidated(
            AircraftRoundConsolidation.scheduleWeight(
                AircraftRoundConsolidation.isAircraft(selection.vehicle),
                profile.eventRpm,
                profile.repeatWhileHeld && selection.gunData.selectedFireModeInfo().mode != FireMode.BURST,
                AircraftRoundConsolidation.isGunRound(projectileItemId)
            )
        )
    }
}
