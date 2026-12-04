package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

object AircraftBombLauncher {
    @JvmOverloads
    @JvmStatic
    fun launch(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        mount: Vec3,
        store: JsonObject,
        channel: String? = null,
        launchOffset: Vec3? = null,
    ): Boolean {
        val level = vehicle.level() as? ServerLevel ?: return false
        if (player.level() !== level || !vehicle.isAlive) return false

        val config = store.getAsJsonObject("Bomb") ?: return false
        val retarder = try {
            AircraftBombRetarder.resolveFromBomb(store, config)
        } catch (_: RuntimeException) {
            return false
        }

        val tv = config.get("Mode")?.asString == "TV"
        val locked = if (tv && channel != null && AircraftMissileLauncher.update(vehicle, player, channel, store) == 2) {
            val state = AircraftMissileLauncher.state(vehicle, channel)
            if (state.hasUUID("TargetUUID")) {
                level.getEntity(state.getUUID("TargetUUID"))?.takeIf { it.isAlive && !it.isRemoved }
            } else {
                null
            }
        } else {
            null
        }

        val cluster = config.getAsJsonObject("Cluster")
        if (cluster != null) {
            val profileKey = when (cluster.get("Mode")?.asString) {
                "HEAT" -> "BombletProfile"
                "SENSOR_FUZED" -> "SensorProjectileProfile"
                else -> null
            }
            if (profileKey != null) {
                val profileId = ResourceLocation.tryParse(cluster.get(profileKey)?.asString ?: "") ?: return false
                if (ProjectileProfiles.resolve(profileId)?.combat == null) return false
            }
        }

        val mass = store.get("MassKg")?.asDouble ?: return false
        val bomb: AerialBombEntity = when {
            mass < 125.0 -> ModEntities.SC_50.get().create(level)
            mass < 1000.0 -> ModEntities.SC_250.get().create(level)
            else -> ModEntities.MK_82.get().create(level)
        } ?: return false

        val offset = launchOffset ?: AircraftArmamentRegistry.vector(store.get("LaunchOffset")) ?: Vec3.ZERO
        val local = mount.add(offset)
        val gps = AircraftBombTargeting.gpsTarget(vehicle)
        val origin = AircraftBombFlight.launchOrigin(vehicle, local)
        val motion = AircraftBombFlight.initialMotion(vehicle.deltaMovement)
        if (!origin.x.isFinite() || !origin.y.isFinite() || !origin.z.isFinite() ||
            !motion.x.isFinite() || !motion.y.isFinite() || !motion.z.isFinite()
        ) {
            return false
        }

        bomb.owner = player
        bomb.setPos(origin.x, origin.y, origin.z)
        bomb.deltaMovement = motion
        bomb.lifeValue = if (tv) AircraftBombFlight.TV_LIFETIME_TICKS else 600
        bomb.configure(
            config.get("Mode").asString,
            vehicle.uuid,
            config.get("Gravity").asFloat,
            if (retarder != null) 0.0 else config.get("DragMultiplier").asDouble,
            config.get("TurnDegreesPerTick").asDouble,
            config.get("BlastDamage").asFloat,
            config.get("BlastRadius").asFloat,
            gps,
            locked?.uuid,
        )
        if (config.get("Mode").asString == "LASER") {
            AircraftArmamentManager.assignLaserPoint(bomb.persistentData, vehicle)
        }
        AircraftBombFlight.Glide.store(bomb.persistentData, config)
        if (retarder != null) {
            bomb.configureRetarder(retarder)
        }
        TntEquivalents.set(bomb, config.get("TntEquivalentKg")?.asDouble ?: 0.0)
        config.getAsJsonObject("Cluster")?.let { AircraftClusterBomb.configure(bomb, it) }
        config.getAsJsonObject("Penetrator")?.let { AircraftBombPenetrator.configure(bomb, it) }
        store.get("ProjectileProfile")?.asString?.let { ProjectileProfiles.assign(bomb, ResourceLocation(it)) }

        if (tv) {
            val point = AircraftDesignationData.get(level).get(vehicle.uuid)
            AircraftTvGuidance.attach(bomb, vehicle, player, locked, point?.live(level))
        }

        val accepted = level.addFreshEntity(bomb)
        if (accepted && tv) {
            AircraftTvGuidance.openView(bomb, vehicle, player)
        }
        if (accepted && config.get("Mode").asString == "GPS") {
            AircraftBombTargeting.consumeGpsTarget(vehicle, gps)
        }
        if (accepted) {
            AircraftMunitionDebug.log(bomb, "bomb release mode=${config.get("Mode").asString} massKg=$mass")
        }
        return accepted
    }
}
