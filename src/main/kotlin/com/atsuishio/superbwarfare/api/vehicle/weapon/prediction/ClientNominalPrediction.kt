package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

enum class NominalPredictionSliceStatus {
    IN_PROGRESS,
    COMPLETE,
    CANCELLED,
}

data class NominalPredictionSliceBudget(
    val maxSegments: Int = 1,
    val maxVoxelVisits: Int = 64,
    val maxNanos: Long = 2_000_000L,
) {
    init {
        require(maxSegments >= 0) { "maxSegments must be non-negative" }
        require(maxVoxelVisits >= 0) { "maxVoxelVisits must be non-negative" }
        require(maxNanos >= 0L) { "maxNanos must be non-negative" }
    }
}

data class NominalPredictionCursor internal constructor(
    val snapshot: NominalShotSnapshot,
    internal val level: Level,
    internal val trajectory: NominalRelativeTrajectoryCache.Trajectory,
    internal val segmentIndex: Int,
    internal val position: Vec3,
    internal val travelled: Double,
    internal val traceCursor: LoadedTraceCursor?,
    internal val sourceVehicle: VehicleEntity?,
    internal val vehicleCandidates: VehicleNominalCollision.Candidates?,
    internal val vehicleQueryCursor: VehicleNominalCollision.Cursor?,
    internal val vehicleQueryDone: Boolean,
    internal val vehicleHit: VehicleNominalCollision.Hit?,
)

data class NominalPredictionSlice(
    val status: NominalPredictionSliceStatus,
    val cursor: NominalPredictionCursor? = null,
    val result: NominalShotResult? = null,
    val segments: Int = 0,
    val voxelVisits: Int = 0,
)
