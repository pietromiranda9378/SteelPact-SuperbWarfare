package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.google.gson.JsonObject
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import java.lang.reflect.Method
import kotlin.math.floor

object AircraftCruiseLauncher {
    private val launchMethod: Method? by lazy {
        runCatching {
            Class.forName("dev.ballistics.AircraftCruiseHooks").getMethod(
                "launch",
                Entity::class.java,
                Entity::class.java,
                Vec3::class.java,
                Vec3::class.java,
                BlockPos::class.java,
                CompoundTag::class.java,
            )
        }.getOrNull()
    }

    fun launch(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        mount: Vec3,
        store: JsonObject,
        launchOffset: Vec3? = null,
    ): Boolean {
        val result = runCatching {
            val flight = store.getAsJsonObject("Flight") ?: return false
            val offset = launchOffset ?: AircraftArmamentRegistry.vector(store.get("LaunchOffset")) ?: Vec3.ZERO
            val local = mount.add(offset)
            val origin = vehicle.getVehicleTransform(1.0f).transformPosition(Vector3d(local.x, local.y, local.z))
            val heading = vehicle.getVehicleTransform(1.0f).transformDirection(Vector3d(0.0, 0.0, 1.0)).normalize()
            val profile = CompoundTag()
            for (key in listOf(
                "InitialSpeed",
                "MaxSpeed",
                "AccelerationPerTick",
                "TurnDegreesPerSecond",
                "Damage",
                "BlastRadius",
                "Range",
            )) {
                profile.putDouble(key, flight.get(key).asDouble)
            }
            AircraftMissileLauncher.visualModel(store)?.let { profile.putString("VisualModel", it) }
            flight.get("Trajectory")?.let { profile.putString("Trajectory", it.asString) }
            flight.get("LoftHeight")?.let { profile.putDouble("LoftHeight", it.asDouble) }

            val start = Vec3(origin.x, origin.y, origin.z)
            val isGps = AircraftBombTargeting.isGpsStore(store)
            val range = floor(flight.get("Range").asDouble)
            val gpsPoint = if (isGps) AircraftBombTargeting.gpsTargetWithin(vehicle, start, range) else null
            if (isGps && gpsPoint == null && AircraftBombTargeting.gpsTarget(vehicle) != null) {
                val msg = "No GPS waypoint within this missile's ${range.toInt()} block range."
                player.displayClientMessage(Component.literal(msg), true)
                throw OutOfReach(msg)
            }

            val gps = gpsPoint?.let { BlockPos.containing(it) }
            val tnt = ExternalMunitionBlasts.storeCharge(store)
            val launched = ExternalMunitionBlasts.launch(vehicle.level(), tnt) {
                val method = launchMethod
                method != null && method.invoke(
                    null,
                    vehicle,
                    player,
                    start,
                    Vec3(heading.x, heading.y, heading.z),
                    gps,
                    profile,
                ) == true
            }
            if (launched && isGps) {
                if (gpsPoint != null) {
                    AircraftBombTargeting.consumeGpsTarget(vehicle, gpsPoint)
                } else {
                    player.displayClientMessage(
                        Component.literal("No GPS waypoint set: the missile flies straight ahead."),
                        true,
                    )
                }
            }
            launched
        }
        return result.getOrElse { error ->
            if (error is OutOfReach) {
                throw IllegalArgumentException(error.message)
            }
            false
        }
    }

    private class OutOfReach(message: String) : IllegalArgumentException(message)
}
