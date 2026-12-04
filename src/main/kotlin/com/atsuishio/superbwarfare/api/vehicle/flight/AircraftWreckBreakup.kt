package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage
import com.atsuishio.superbwarfare.tools.SoundTool
import java.util.UUID
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import org.slf4j.LoggerFactory

object AircraftWreckBreakup {
    private val missingShearSoundLogged = AtomicBoolean(false)
    const val LEFT = 1
    const val RIGHT = 2
    const val IMPACT_EVENT_TICKS = 8L
    private val momentumStamps = WeakHashMap<VehicleEntity, Long>()

    @JvmStatic
    fun detachedAt(vehicle: VehicleEntity, point: Vec3): Boolean {
        if (AircraftDamageSections.onBrokenSection(vehicle, point)) return true
        val missing = mask(vehicle)
        if (missing == 0) return false

        for ((side, id) in listOf(LEFT to "superbwarfare:wing_left", RIGHT to "superbwarfare:wing_right")) {
            if ((missing and side) == 0) continue
            val module = vehicle.computed().aircraftSurfaceModules.firstOrNull { it.id == id } ?: continue
            val hitboxes = module.hitboxes
            if (hitboxes.isEmpty()) continue
            val minX = hitboxes.minOf { it.min.x }
            val maxX = hitboxes.maxOf { it.max.x }
            if (point.x >= minX - 0.15 && point.x <= maxX + 0.15) return true
        }
        return false
    }

    @JvmStatic
    fun mask(id: UUID): Int = outcome(Math.floorMod(id.hashCode(), 100))

    @JvmStatic
    fun delayTicks(id: UUID): Int = 40 + Math.floorMod(id.mostSignificantBits xor (id.leastSignificantBits ushr 17), 161L).toInt()

    internal fun timedMask(id: UUID, age: Long, impacted: Boolean): Int {
        val initial = mask(id)
        if (initial != 0) return initial
        if (age >= delayTicks(id) && !impacted) {
            return if ((id.mostSignificantBits and 1L) == 0L) LEFT else RIGHT
        }
        return 0
    }

    fun update(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide || !vehicle.isWreck) return

        val sectioned = AircraftDamageSections.segmented(vehicle)
        if (sectioned) {
            AircraftDamageSections.onKilled(vehicle)
            if (vehicle.aircraftWreckWings < 0) {
                detach(vehicle, 0)
            }
        } else if (vehicle.aircraftWreckWings < 0) {
            detach(vehicle, mask(vehicle.uuid))
        }

        if (vehicle.crash && vehicle.hasRecentFixedWingWorldContact()) {
            detach(vehicle, LEFT or RIGHT)
        }

        if (!sectioned && vehicle.aircraftWreckWings == 0 && !vehicle.sympatheticDetonated && !vehicle.onGround() && !vehicle.isInFluidType) {
            detach(vehicle, timedMask(vehicle.uuid, vehicle.level().gameTime - vehicle.aircraftWreckStart, false))
        }
    }

    @JvmStatic
    fun recordMomentum(vehicle: VehicleEntity, momentum: Vec3) {
        if (vehicle.level().isClientSide) return
        if (!momentum.x.isFinite() || !momentum.y.isFinite() || !momentum.z.isFinite()) return

        val now = vehicle.level().gameTime
        val stored = Vec3(
            vehicle.aircraftWreckMotionX.toDouble(),
            vehicle.aircraftWreckMotionY.toDouble(),
            vehicle.aircraftWreckMotionZ.toDouble()
        )
        if (keepsStoredMomentum(stored, momentumStamps[vehicle], momentum, now)) return

        vehicle.aircraftWreckMotionX = momentum.x.coerceIn(-99.0, 99.0).toFloat()
        vehicle.aircraftWreckMotionY = momentum.y.coerceIn(-99.0, 99.0).toFloat()
        vehicle.aircraftWreckMotionZ = momentum.z.coerceIn(-99.0, 99.0).toFloat()
        momentumStamps[vehicle] = now
    }

    internal fun keepsStoredMomentum(stored: Vec3, storedAt: Long?, incoming: Vec3, now: Long): Boolean {
        return storedAt != null && (now - storedAt) in 0L until 9L && stored.lengthSqr() >= incoming.lengthSqr()
    }

    @JvmOverloads
    fun detach(vehicle: VehicleEntity, sides: Int, momentum: Vec3 = vehicle.deltaMovement) {
        if (vehicle.level().isClientSide || !supported(vehicle)) return

        val previous = vehicle.aircraftWreckWings.coerceAtLeast(0)
        val next = previous or (sides and 3)
        if (vehicle.aircraftWreckStart < 0L) {
            vehicle.aircraftWreckStart = vehicle.level().gameTime
        }

        if (next != previous || vehicle.aircraftWreckWings < 0) {
            recordMomentum(vehicle, momentum)
            vehicle.aircraftWreckWings = next
            if (next != previous) {
                AircraftDamageSections.onWingDetached(vehicle, next xor previous)
                val level = vehicle.level() as? ServerLevel ?: return
                val soundId = ResourceLocation("berts_vehicle_pack", "impact_metal")
                val sound = ForgeRegistries.SOUND_EVENTS.getValue(soundId)
                if (sound != null) {
                    SoundTool.playDistantSound(
                        level,
                        sound,
                        vehicle.boundingBox.center,
                        10.0f,
                        0.8f,
                        vehicle,
                        vehicle,
                        null,
                        "aircraft_wing_shear",
                        128
                    )
                } else if (missingShearSoundLogged.compareAndSet(false, true)) {
                    LoggerFactory.getLogger(AircraftWreckBreakup::class.java)
                        .error("[SBW AircraftBreakup] Missing required wing-shear sound '{}' for vehicle {}", soundId, vehicle.type)
                }

                val wingId = if (((next xor previous) and LEFT) != 0) "superbwarfare:wing_left" else "superbwarfare:wing_right"
                val pos = AircraftSurfaceModules.wreckFirePosition(vehicle, ResourceLocation(wingId), 1.0f)
                    ?: vehicle.boundingBox.center
                ExplosionBurstMessage.send(level, ExplosionBurstMessage.Recipe.AIR_MISSILE, pos, vehicle.isInFluidType)
            }
        }
    }

    @JvmStatic
    fun syncRepairedWings(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide || vehicle.isWreck || !supported(vehicle)) return
        val current = vehicle.aircraftWreckWings
        if (current <= 0) return

        val layout = AircraftDamageSections.layout(vehicle)
        var next = current
        for ((bit, name) in listOf(LEFT to "wing_left", RIGHT to "wing_right")) {
            if ((next and bit) == 0) continue
            val surface = layout?.surfaces?.firstOrNull { it.id == name }
            val repaired = if (surface != null) {
                (0..min(1, surface.sections.lastIndex)).none {
                    AircraftDamageSections.gone(vehicle, AircraftDamageSections.moduleId(name, it))
                }
            } else {
                !AircraftSurfaceModules.damaged(vehicle, ResourceLocation("superbwarfare", name))
            }
            if (repaired) {
                next = next and bit.inv()
            }
        }

        if (next != current) {
            vehicle.aircraftWreckWings = next
            if (next == 0) {
                vehicle.aircraftWreckStart = -1L
            }
            vehicle.refreshSectionCollision()
        }
    }

    internal fun outcome(percentile: Int): Int = when (percentile) {
        in 0..24 -> LEFT
        in 25..49 -> RIGHT
        in 50..69 -> LEFT or RIGHT
        else -> 0
    }

    private fun supported(vehicle: VehicleEntity): Boolean {
        if (vehicle.vehicleType !== VehicleType.AIRPLANE) return false
        val modules = vehicle.computed().aircraftSurfaceModules
        return modules.any { it.id == "superbwarfare:wing_left" } && modules.any { it.id == "superbwarfare:wing_right" }
    }

    @JvmStatic
    fun mask(vehicle: VehicleEntity): Int {
        if (!supported(vehicle)) return 0
        val stored = vehicle.aircraftWreckWings.takeIf { it >= 0 }
        if (stored != null) return stored
        return if (vehicle.isWreck && !AircraftDamageSections.segmented(vehicle)) mask(vehicle.uuid) else 0
    }
}
