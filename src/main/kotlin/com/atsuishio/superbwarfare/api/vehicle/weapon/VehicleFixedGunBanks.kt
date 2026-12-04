package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.phys.Vec3
import kotlin.math.max

internal object VehicleFixedGunBanks {
    const val MAX_GUNS = 8
    const val MAX_EVENTS_PER_TICK = 10
    private const val MAX_MUZZLES = 32
    private val projectileTypes = setOf("superbwarfare:projectile", "superbwarfare:small_cannon_shell")
    private val podRocketProjectileTypes = setOf(
        "superbwarfare:small_rocket",
        "superbwarfare:medium_rocket",
        "berts_vehicle_pack:s8ko_rocket"
    )

    internal fun isPodRocketProjectile(itemId: String): Boolean {
        return itemId in podRocketProjectileTypes || itemId.contains("rocket", ignoreCase = true)
    }

    internal fun allowsPodRocketChannel(isPod: Boolean, projectileItemId: String): Boolean {
        return isPod && isPodRocketProjectile(projectileItemId)
    }

    internal fun memberIndices(bank: List<String>, owned: List<String>, maximum: Int = MAX_GUNS): IntArray? {
        if (bank.isEmpty() || bank.size > maximum) return null
        val indices = IntArray(bank.size)
        for ((ordinal, name) in bank.withIndex()) {
            if (name.isBlank() || name.length > 96 || name.any { it.isISOControl() }) return null
            if (bank.indexOf(name) != ordinal) return null
            val index = owned.indexOf(name)
            if (index < 0 || owned.lastIndexOf(name) != index) return null
            indices[ordinal] = index
        }
        return indices
    }

    internal fun ownsMember(seatWeapons: List<List<String>>, bankSeat: Int, name: String): Boolean {
        val weapons = seatWeapons.getOrNull(bankSeat) ?: return false
        return weapons.count { it == name } == 1
    }

    internal fun eventCapacity(rpm: Int): Int? {
        return if (rpm in 1..12000) (rpm + 1199) / 1200 else null
    }

    internal fun matchesAuthoredRate(profile: VehicleWeaponScheduleProfile, rpm: Int): Boolean {
        return profile.bulletRpm == rpm && profile.eventRpm == AircraftRoundConsolidation.eventRpm(rpm, profile.roundWeight)
    }

    fun bankSnapshot(selection: VehicleWeaponSelection): List<String>? {
        return AircraftGunPodGroups.bank(selection)
            ?: selection.vehicle.getSeat(selection.seatIndex)
                ?.fixedGunBank
                ?.takeIf { selection.weaponName in it }
                ?.toList()
    }

    fun expand(
        anchor: ResolvedVehicleWeaponSchedule,
        primary: Boolean,
        reject: ((String) -> Unit)? = null,
    ): List<ResolvedVehicleWeaponSchedule>? {
        fun refuse(reason: String): List<ResolvedVehicleWeaponSchedule>? {
            reject?.invoke(reason)
            return null
        }

        val selection = anchor.selection
        val vehicle = selection.vehicle
        val seat = vehicle.getSeat(selection.seatIndex)
            ?: return refuse("no seat ${selection.seatIndex}")

        val podBank = AircraftGunPodGroups.bank(selection)
        val bank = podBank ?: seat.fixedGunBank
        if (podBank == null && (bank.isEmpty() || selection.weaponName !in bank)) {
            return listOf(anchor)
        }
        if (selection.controller.vehicle !== vehicle || !selection.controller.isAlive) {
            return refuse("controller not aboard")
        }
        val indices = memberIndices(bank, vehicle.getWeaponIds(selection.seatIndex), if (podBank != null) 24 else MAX_GUNS)
            ?: return refuse("bank $bank is not listed once each on seat ${selection.seatIndex}")

        val result = ArrayList<ResolvedVehicleWeaponSchedule>(bank.size)
        val muzzleOwners = HashSet<String>()
        for (index in indices) {
            val resolved = if (index == selection.weaponIndex) {
                anchor
            } else {
                VehicleWeaponScheduleProviders.resolve(vehicle, selection.controller, index)
                    ?: return refuse("member $index has no schedule")
            }
            val member = resolved.selection
            if (!ownsMember(vehicle.computed().seats().map { it.weapons() }, selection.seatIndex, member.weaponName)) {
                return refuse("${member.weaponName} is not owned by seat ${selection.seatIndex}")
            }
            val isPodChannel = podBank != null && AircraftGunPodGroups.isPod(vehicle, member.weaponName)
            if (isPodChannel && member.gunData.ammo.get() <= 0) continue

            var invalid = ""
            if (!validGun(member, member.gunData, isPodChannel) { invalid = it }) {
                return refuse("${member.weaponName}: $invalid")
            }

            val profile = resolved.profile
            val required = eventCapacity(profile.eventRpm)
                ?: return refuse("${member.weaponName}: event rate ${profile.eventRpm} out of range")
            val authoredRpm = member.gunData.get(GunProp.RPM)
            val podRocket = allowsPodRocketChannel(isPodChannel, member.gunData.get(GunProp.PROJECTILE).itemId)
            val rateOk = matchesAuthoredRate(profile, authoredRpm) ||
                (podRocket && profile.eventRpm in 1..authoredRpm && profile.bulletRpm == profile.eventRpm)
            if (profile.projectilesPerEvent != 1 || !rateOk || profile.maxCatchUpEvents > MAX_EVENTS_PER_TICK) {
                return refuse(
                    "${member.weaponName}: profile ${profile.id} (${profile.projectilesPerEvent}/event, ${profile.bulletRpm}/${profile.eventRpm} rpm, catch-up ${profile.maxCatchUpEvents}) does not match $authoredRpm rpm"
                )
            }

            for (muzzle in member.gunData.get(GunProp.SHOOT_POS).muzzleAttachments) {
                if (!muzzleOwners.add(muzzle)) {
                    return refuse("${member.weaponName}: muzzle $muzzle is shared")
                }
            }

            if (podBank != null || primary || index == selection.weaponIndex) {
                result.add(
                    resolved.copy(
                        profile = profile.copy(
                            allowCatchUp = true,
                            maxCatchUpEvents = max(profile.maxCatchUpEvents, required)
                        )
                    )
                )
            }
        }
        return result
    }

    fun permitsEvent(selection: VehicleWeaponSelection, profile: VehicleWeaponScheduleProfile): Boolean {
        val data = selection.vehicle.getGunData(selection.seatIndex, selection.weaponIndex) ?: return false
        val isPod = AircraftGunPodGroups.isPod(selection.vehicle, selection.weaponName)
        if (isPod && (data.ammo.get() <= 0 || selection.weaponName !in AircraftGunPodGroups.equipped(selection.vehicle))) {
            return false
        }
        val authoredRpm = data.get(GunProp.RPM)
        val podRocket = allowsPodRocketChannel(isPod, data.get(GunProp.PROJECTILE).itemId)
        val rateOk = matchesAuthoredRate(profile, authoredRpm) ||
            (podRocket && profile.eventRpm in 1..authoredRpm && profile.bulletRpm == profile.eventRpm)
        if (!validGun(selection, data, isPod) || !rateOk) return false

        val belt = data.resolveProjectileBelt()
        if (belt.status === ProjectileBeltResolutionStatus.INVALID) return true
        return supportedProjectile(belt.projectileData ?: data, isPod)
    }

    internal fun sameDirection(frame: Vec3, authored: StringOrVec3): Boolean {
        return authored.vec3 == frame
    }

    private fun supportedProjectile(data: GunData, allowPodRockets: Boolean = false): Boolean {
        val projectile = data.get(GunProp.PROJECTILE)
        if (allowsPodRocketChannel(allowPodRockets, projectile.itemId)) return true
        return projectile.itemId in projectileTypes && (projectile.data == null || projectile.data.entrySet().isEmpty())
    }

    private fun validGun(
        selection: VehicleWeaponSelection,
        data: GunData,
        allowPodRockets: Boolean = false,
        refuse: (String) -> Unit = {},
    ): Boolean {
        fun invalid(reason: String): Boolean {
            refuse(reason)
            return false
        }

        if (data.get(GunProp.PROJECTILE_AMOUNT) != 1 || data.get(GunProp.AMMO_COST_PER_SHOOT) != 1 || data.get(GunProp.MAGAZINE) <= 0) {
            return invalid("not a one-round magazine gun")
        }
        if (!supportedProjectile(data, allowPodRockets)) {
            return invalid("projectile ${data.get(GunProp.PROJECTILE).itemId} is not a gun round")
        }
        val podRocket = allowsPodRocketChannel(allowPodRockets, data.get(GunProp.PROJECTILE).itemId)
        val shootPos = data.get(GunProp.SHOOT_POS)
        val count = shootPos.positions.size
        val station = selection.vehicle.isHullParentedPassengerWeaponStation &&
            selection.vehicle.isPassengerWeaponStationWeapon(selection.seatIndex, selection.weaponIndex)
        val parent = when (shootPos.transform) {
            "Vehicle" -> "Vehicle"
            "WeaponStationBarrel" -> {
                if (!station) {
                    return invalid("station barrel gun on seat ${selection.seatIndex}, which does not aim the station")
                }
                "WeaponStationBarrel"
            }
            else -> return invalid("transform ${shootPos.transform} is not bankable")
        }

        if ((shootPos.boundUpWithAmmoAmount && !podRocket) ||
            count !in 1..MAX_MUZZLES ||
            shootPos.directions.size != count ||
            shootPos.muzzleAttachments.size != count ||
            shootPos.muzzleDirectionAttachments != shootPos.muzzleAttachments
        ) {
            return invalid("shoot positions, directions and muzzle attachments do not line up")
        }

        val attachments = selection.vehicle.computed().attachments
        for (index in 0 until count) {
            val attachment = attachments[shootPos.muzzleAttachments[index]]
                ?: return invalid("no attachment ${shootPos.muzzleAttachments[index]}")
            val position = shootPos.positions[index]
            val direction = attachment.direction
            if (attachment.parent != parent ||
                attachment.position != position ||
                (parent == "WeaponStationBarrel" && !sameDirection(attachment.direction, shootPos.directions[index])) ||
                !position.x.isFinite() || !position.y.isFinite() || !position.z.isFinite() ||
                !direction.x.isFinite() || !direction.y.isFinite() || !direction.z.isFinite() ||
                !direction.lengthSqr().isFinite() || direction.lengthSqr() <= 1.0E-12
            ) {
                return invalid("muzzle ${shootPos.muzzleAttachments[index]} differs from its attachment frame")
            }
        }
        return true
    }
}
