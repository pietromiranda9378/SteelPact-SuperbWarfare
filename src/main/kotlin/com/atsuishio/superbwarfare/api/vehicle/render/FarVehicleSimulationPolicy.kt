package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.config.server.FarRenderConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.server.level.ServerLevel
import kotlin.math.abs

object FarVehicleSimulationPolicy {
    const val PARK_HEALTH_SHARE = 0.1
    const val PARK_MOVED_SQUARED = 1.0E-4

    fun resumeLoadedFlight(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        if (needsAirbornePromotion(
                vehicle.isFixedWingFlightVehicle(),
                vehicle.onGround(),
                VehicleConfig.VEHICLE_CHUNK_LOADING.get(),
                vehicle.computed().keepChunkLoaded,
                level.isPositionEntityTicking(vehicle.blockPosition())
            )
        ) {
            val ahead = vehicle.deltaMovement.normalize()
            vehicle.keepChunkLoaded(vehicle.position(), 2)
            vehicle.keepChunkLoaded(vehicle.position().add(ahead.scale(16.0)), 2)
            vehicle.keepChunkLoaded(vehicle.position().add(ahead.scale(32.0)), 2)
        }
    }

    internal fun needsAirbornePromotion(
        fixedWing: Boolean,
        grounded: Boolean,
        chunkLoading: Boolean,
        keepsChunks: Boolean,
        entityTicking: Boolean,
    ): Boolean {
        return fixedWing && !grounded && chunkLoading && keepsChunks && !entityTicking
    }

    fun shouldRenewSimulationTicket(vehicle: VehicleEntity): Boolean {
        val level = vehicle.level() as? ServerLevel ?: return false
        if (!vehicle.isFixedWingFlightVehicle()) {
            val movedSquared = vehicle.position().distanceToSqr(vehicle.xo, vehicle.yo, vehicle.zo)
            return !canPark(
                vehicle.tickCount,
                vehicle.passengers.isNotEmpty(),
                vehicle.engineRunning(),
                vehicle.isWreck(),
                vehicle.isOnFire(),
                vehicle.turretBurned,
                vehicle.health.toDouble(),
                vehicle.maxHealth.toDouble(),
                movedSquared
            )
        }
        if (!FarRenderConfig.ENABLED.get()) {
            return true
        }
        if (!canRest(
                vehicle.tickCount,
                vehicle.onGround(),
                vehicle.passengers.isNotEmpty(),
                vehicle.engineRunning(),
                vehicle.isWreck(),
                vehicle.isOnFire(),
                vehicle.health.toDouble(),
                vehicle.maxHealth.toDouble(),
                vehicle.deltaMovement.lengthSqr()
            )
        ) {
            return true
        }
        for (id in AircraftSurfaceModules.ids) {
            val state = AircraftSurfaceModules.state(vehicle, id) ?: continue
            if (state.destroyed || !state.health.isFinite() || state.health < state.maxHealth) {
                return true
            }
        }
        val chunk = vehicle.chunkPosition()
        val distance = level.server.playerList.simulationDistance
        for (player in level.players()) {
            val playerChunk = player.chunkPosition()
            if (insideSimulation(chunk.x, chunk.z, playerChunk.x, playerChunk.z, distance)) {
                return true
            }
        }
        return false
    }

    internal fun canRest(
        ageTicks: Int,
        grounded: Boolean,
        occupied: Boolean,
        engineRunning: Boolean,
        wreck: Boolean,
        burning: Boolean,
        health: Double,
        maxHealth: Double,
        speedSquared: Double,
    ): Boolean {
        return ageTicks >= 100 &&
            grounded &&
            !occupied &&
            !engineRunning &&
            !wreck &&
            !burning &&
            health.isFinite() &&
            maxHealth.isFinite() &&
            maxHealth > 0.0 &&
            health >= maxHealth &&
            speedSquared.isFinite() &&
            speedSquared in 0.0..1.0E-6
    }

    internal fun canPark(
        ageTicks: Int,
        occupied: Boolean,
        engineRunning: Boolean,
        wreck: Boolean,
        burning: Boolean,
        turretBurning: Boolean,
        health: Double,
        maxHealth: Double,
        movedSquared: Double,
    ): Boolean {
        return ageTicks >= 100 &&
            !occupied &&
            !engineRunning &&
            !wreck &&
            !burning &&
            !turretBurning &&
            health.isFinite() &&
            maxHealth.isFinite() &&
            maxHealth > 0.0 &&
            health > PARK_HEALTH_SHARE * maxHealth &&
            movedSquared.isFinite() &&
            movedSquared in 0.0..PARK_MOVED_SQUARED
    }

    internal fun insideSimulation(x: Int, z: Int, playerX: Int, playerZ: Int, distance: Int): Boolean {
        return abs(x.toLong() - playerX.toLong()) <= distance + 1L &&
            abs(z.toLong() - playerZ.toLong()) <= distance + 1L
    }

    fun wakeAfterDamage(vehicle: VehicleEntity, damage: Float) {
        if (damage > 0.0F &&
            !vehicle.isRemoved() &&
            vehicle.level() is ServerLevel &&
            vehicle.isFixedWingFlightVehicle() &&
            FarRenderConfig.ENABLED.get() &&
            VehicleConfig.VEHICLE_CHUNK_LOADING.get() &&
            vehicle.computed().keepChunkLoaded
        ) {
            vehicle.keepChunkLoaded(vehicle.position())
        }
    }
}
