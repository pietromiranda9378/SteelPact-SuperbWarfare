package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.gun.ProjectileFactory
import com.atsuishio.superbwarfare.item.gun.resolvedProfileId
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

object AircraftLaserLauncher {
    @JvmOverloads
    @JvmStatic
    fun launch(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        localMount: Vec3,
        store: JsonObject,
        channel: String? = null,
        launchOffset: Vec3? = null,
    ): Boolean {
        if (vehicle.level().isClientSide || player.level() !== vehicle.level() || !vehicle.isAlive) return false
        val gunProfileId = store.get("LaunchGunProfile")?.asString ?: return false
        val rawGun = CustomData.GUN_DATA.get(gunProfileId) ?: return false
        val profileRaw = store.get("ProjectileProfile")?.asString ?: return false
        val profileId = ResourceLocation.tryParse(profileRaw) ?: return false
        if (ProjectileProfiles.hasConflictingPhysicalPropulsion(profileId)) return false
        val resolved = ProjectileProfiles.resolve(profileId) ?: return false

        val physicalTv = try {
            TvPhysicalRocketFlight.fromProfile(resolved)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val physicalLaser = try {
            if (physicalTv == null) GuidedPhysicalRocketFlight.fromProfile(resolved) else null
        } catch (_: IllegalArgumentException) {
            return false
        }
        if (physicalLaser == null && physicalTv == null) {
            val guided = resolved.guidedPropulsion
            if (guided == null || !guided.isValid) return false
        }

        val gunData = GunData.from(ItemStack(ModItems.VEHICLE_GUN.get())) { rawGun }
        if (gunData.get(GunProp.PROJECTILE).resolvedProfileId() != profileId) return false

        val offset = when {
            launchOffset != null -> launchOffset.takeIf { it.length() <= 8.0 } ?: return false
            store.has("LaunchOffset") -> AircraftArmamentRegistry.vector(store.get("LaunchOffset"))
                ?.takeIf { it.length() <= 8.0 } ?: return false
            else -> Vec3.ZERO
        }
        val local = localMount.add(offset)
        val launchDir = AircraftStoreLaunchDirection.read(store) ?: return false

        val transform = vehicle.getVehicleTransform(1.0f)
        val originVec = transform.transformPosition(Vector3d(local.x, local.y, local.z))
        val dirVec = transform.transformDirection(Vector3d(launchDir.x, launchDir.y, launchDir.z)).normalize()
        val origin = Vec3(originVec.x, originVec.y, originVec.z)
        val forward = Vec3(dirVec.x, dirVec.y, dirVec.z)
        if (!origin.x.isFinite() || !origin.y.isFinite() || !origin.z.isFinite() ||
            !forward.x.isFinite() || !forward.y.isFinite() || !forward.z.isFinite()
        ) {
            return false
        }

        val commandMode = store.getAsJsonObject("CommandGuidance")?.get("Mode")?.asString
        if (physicalTv != null && commandMode != "TV") return false
        if (physicalLaser != null && commandMode != null) return false

        val guidanceContext = if (commandMode != null && commandMode != "TV") {
            if (commandMode !in setOf("MCLOS", "SACLOS") || channel == null) return false
            vehicle.captureVehicleWeaponGuidanceContext(player, channel, gunData) ?: return false
        } else {
            null
        }

        val params = ShootParameters(
            vehicle,
            player,
            player.serverLevel(),
            origin,
            forward,
            gunData,
            0.0,
            false,
            null,
            null,
            false,
            null,
            null,
            null,
            guidanceContext,
            null,
            null,
        )
        val prepared = ProjectileFactory.prepare(params) ?: return false
        val missile = prepared.entity as? WireGuideMissileEntity ?: return false
        if (ProjectileProfiles.profileId(missile) != profileId) return false
        if (prepared.physicalLaser == null && prepared.physicalTv == null && ProjectileProfiles.guidedPropulsion(missile) == null) {
            return false
        }

        if (commandMode == "TV") {
            missile.persistentData.putString("BvpCommandMode", "TV")
            val level = player.serverLevel()
            val point = AircraftDesignationData.get(level).get(vehicle.uuid)
            AircraftTvGuidance.attach(missile, vehicle, player, initialTarget = point?.live(level))
            if (!ProjectileFactory.spawn(prepared, params)) return false
            vehicle.playShootSound3p(player, gunData, origin)
            AircraftTvGuidance.openView(missile, vehicle, player)
            return true
        }

        if (commandMode != null) {
            missile.persistentData.putString("BvpCommandMode", commandMode)
            val up = transform.transformDirection(Vector3d(0.0, 1.0, 0.0)).normalize()
            missile.persistentData.putDouble("BvpCommandUpX", up.x)
            missile.persistentData.putDouble("BvpCommandUpY", up.y)
            missile.persistentData.putDouble("BvpCommandUpZ", up.z)
        } else {
            missile.persistentData.putUUID("BvpLaserAircraft", vehicle.uuid)
            missile.persistentData.putString("BvpLaserDimension", vehicle.level().dimension().location().toString())
            AircraftArmamentManager.assignLaserPoint(missile.persistentData, vehicle)
            AircraftArmamentManager.laserTarget(missile)
        }

        if (!ProjectileFactory.spawn(prepared, params)) return false
        vehicle.playShootSound3p(player, gunData, origin)
        return true
    }
}
