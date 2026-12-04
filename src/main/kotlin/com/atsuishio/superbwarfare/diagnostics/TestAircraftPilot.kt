package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAtmosphere
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalCommand
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalPilot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightModel
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.Util
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.Vec3
import java.util.Random
import java.util.WeakHashMap

internal class TestAircraftPilot(
    private val fighter: Boolean,
    seed: Long,
    orbitDirection: Int,
    var area: TestAircraftArea
) : FixedWingExternalPilot {
    val brain: TestAircraftBrain = TestAircraftBrain(fighter, Random(seed), orbitDirection)

    var faulted: Boolean = false
        private set

    var lastCommandTick: Long = Long.MIN_VALUE
        private set

    private var terrain: TestAircraftTerrain? = null
    private var terrainLevel: ServerLevel? = null

    override fun command(
        vehicle: VehicleEntity,
        strategy: FixedWingFlightStrategy,
        model: FixedWingFlightModel,
        input: VehicleFlightInputContext
    ): FixedWingExternalCommand? {
        if (faulted) return null
        val level = vehicle.level() as? ServerLevel ?: return null
        val sampler = terrain?.takeIf { terrainLevel === level }
            ?: terrainFor(level).also {
                terrain = it
                terrainLevel = level
            }

        val handling = strategy.handling
        val velocity = input.airVelocity.scale(20.0)
        val lookahead = TestAircraftPilotLogic.LOOKAHEAD_SECONDS
        val sensors = DoubleArray(lookahead.size) { index ->
            val seconds = lookahead[index]
            sampler.height(vehicle.x + velocity.x * seconds, vehicle.z + velocity.z * seconds, input.serverTick)
        }

        val below = sampler.height(vehicle.x, vehicle.z, input.serverTick).takeIf { it.isFinite() }
        val sensorState = TestAircraftPilotLogic.Sensors(
            vehicle.x,
            vehicle.y,
            vehicle.z,
            velocity.x,
            velocity.y,
            velocity.z,
            model.yawDegrees,
            model.pitchDegrees,
            model.rollDegrees,
            model.rollRateDegreesPerSecond,
            model.sideslipDegrees,
            model.angleOfAttackDegrees,
            model.stallActive,
            below ?: level.minBuildHeight.toDouble(),
            sensors
        )
        if (!sensorState.finite()) {
            faulted = true
            return null
        }

        val density = FixedWingAtmosphere.densityRatio((vehicle.y - level.seaLevel) / handling.simulationLengthScale)
        val controls = brain.tick(
            sensorState,
            TestAircraftPilotLogic.airframe(handling, density, velocity.lengthSqr(), fighter),
            area
        )
        if (!controls.finite()) {
            faulted = true
            return null
        }

        lastCommandTick = input.serverTick
        return FixedWingExternalCommand(
            controls.elevator,
            controls.aileron,
            controls.rudder,
            1.0,
            controls.afterburner,
            if (input.onGround) 0.0 else 1.0,
            input.onGround
        )
    }

    companion object {
        private val estimatesByLevel = WeakHashMap<ServerLevel, TestAircraftTerrainEstimates>()

        fun terrainFor(level: ServerLevel): TestAircraftTerrain {
            val source = level.chunkSource
            return TestAircraftTerrain(
                { cx, cz -> source.getChunkNow(cx, cz) != null },
                { x, z ->
                    val chunk = source.getChunkNow(x shr 4, z shr 4)
                    if (chunk != null) {
                        chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x and 15, z and 15) + 1
                    } else {
                        level.minBuildHeight
                    }
                },
                { x, z ->
                    source.generator.getBaseHeight(x, z, Heightmap.Types.MOTION_BLOCKING, level, source.randomState())
                },
                estimatesByLevel.getOrPut(level) { TestAircraftTerrainEstimates(Util.backgroundExecutor()) }
            )
        }
    }
}
