package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

internal enum class LoadedTraceEvent {
    BLOCK,
    LIQUID,
    CONTEXT_SENSITIVE,
    UNLOADED,
    CLEAR,
}

internal data class LoadedBlockTrace(
    val event: LoadedTraceEvent,
    val hit: BlockHitResult? = null,
    val completedFraction: Double = 1.0,
    val frontier: Vec3,
)

internal data class LoadedTraceCursor(
    val start: Vec3,
    val end: Vec3,
    val collisionModel: NominalBlockCollisionModel,
    val detectLiquid: Boolean,
    val rejectContextSensitive: Boolean,
    val blockX: Int,
    val blockY: Int,
    val blockZ: Int,
    val signX: Int,
    val signY: Int,
    val signZ: Int,
    val stepX: Double,
    val stepY: Double,
    val stepZ: Double,
    val nextX: Double,
    val nextY: Double,
    val nextZ: Double,
    val initialCellPending: Boolean,
)

internal data class LoadedTraceAdvance(
    val cursor: LoadedTraceCursor?,
    val result: LoadedBlockTrace?,
    val visited: Int,
)

internal object LoadedChunkBlockTrace {
    private val CONTEXT_SENSITIVE_BLOCKS: Set<Block> = setOf(Blocks.POWDER_SNOW, Blocks.SCAFFOLDING)

    fun begin(
        start: Vec3,
        end: Vec3,
        collisionModel: NominalBlockCollisionModel,
        detectLiquid: Boolean,
        rejectContextSensitive: Boolean,
    ): LoadedTraceCursor {
        val endX = Mth.lerp(-1.0E-7, end.x, start.x)
        val endY = Mth.lerp(-1.0E-7, end.y, start.y)
        val endZ = Mth.lerp(-1.0E-7, end.z, start.z)
        val startX = Mth.lerp(-1.0E-7, start.x, end.x)
        val startY = Mth.lerp(-1.0E-7, start.y, end.y)
        val startZ = Mth.lerp(-1.0E-7, start.z, end.z)
        val blockX = Mth.floor(startX)
        val blockY = Mth.floor(startY)
        val blockZ = Mth.floor(startZ)
        val deltaX = endX - startX
        val deltaY = endY - startY
        val deltaZ = endZ - startZ
        val signX = Mth.sign(deltaX)
        val signY = Mth.sign(deltaY)
        val signZ = Mth.sign(deltaZ)
        val stepX = if (signX == 0) Double.MAX_VALUE else signX / deltaX
        val stepY = if (signY == 0) Double.MAX_VALUE else signY / deltaY
        val stepZ = if (signZ == 0) Double.MAX_VALUE else signZ / deltaZ
        return LoadedTraceCursor(
            start = start,
            end = end,
            collisionModel = collisionModel,
            detectLiquid = detectLiquid,
            rejectContextSensitive = rejectContextSensitive,
            blockX = blockX,
            blockY = blockY,
            blockZ = blockZ,
            signX = signX,
            signY = signY,
            signZ = signZ,
            stepX = stepX,
            stepY = stepY,
            stepZ = stepZ,
            nextX = stepX * if (signX > 0) 1.0 - Mth.frac(startX) else Mth.frac(startX),
            nextY = stepY * if (signY > 0) 1.0 - Mth.frac(startY) else Mth.frac(startY),
            nextZ = stepZ * if (signZ > 0) 1.0 - Mth.frac(startZ) else Mth.frac(startZ),
            initialCellPending = true
        )
    }

    fun advance(level: Level, initial: LoadedTraceCursor, maxVoxelVisits: Int, deadlineNanos: Long = 0L): LoadedTraceAdvance {
        if (maxVoxelVisits <= 0) {
            return LoadedTraceAdvance(initial, null, 0)
        }
        if (initial.start == initial.end) {
            return LoadedTraceAdvance(null, LoadedBlockTrace(LoadedTraceEvent.CLEAR, completedFraction = 0.0, frontier = initial.end), 0)
        }
        val context = ClipContext(initial.start, initial.end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null)
        val liquidContext = if (initial.detectLiquid) {
            ClipContext(initial.start, initial.end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null)
        } else {
            null
        }
        var state = initial
        var visited = 0
        val mutablePos = BlockPos.MutableBlockPos(initial.blockX, initial.blockY, initial.blockZ)

        while (visited < maxVoxelVisits) {
            if (deadlineReached(deadlineNanos)) {
                return LoadedTraceAdvance(state, null, visited)
            }
            val enteredFraction: Double
            if (state.initialCellPending) {
                enteredFraction = 0.0
                state = state.copy(initialCellPending = false)
            } else {
                if (state.nextX > 1.0 && state.nextY > 1.0 && state.nextZ > 1.0) {
                    return LoadedTraceAdvance(null, LoadedBlockTrace(LoadedTraceEvent.CLEAR, completedFraction = 0.0, frontier = state.end), visited)
                }
                if (state.nextX < state.nextY) {
                    if (state.nextX < state.nextZ) {
                        enteredFraction = state.nextX
                        state = state.copy(blockX = state.blockX + state.signX, nextX = state.nextX + state.stepX)
                    } else {
                        enteredFraction = state.nextZ
                        state = state.copy(blockZ = state.blockZ + state.signZ, nextZ = state.nextZ + state.stepZ)
                    }
                } else if (state.nextY < state.nextZ) {
                    enteredFraction = state.nextY
                    state = state.copy(blockY = state.blockY + state.signY, nextY = state.nextY + state.stepY)
                } else {
                    enteredFraction = state.nextZ
                    state = state.copy(blockZ = state.blockZ + state.signZ, nextZ = state.nextZ + state.stepZ)
                }
            }

            mutablePos.set(state.blockX, state.blockY, state.blockZ)
            visited++
            val result = visit(
                level,
                context,
                liquidContext,
                mutablePos,
                state.collisionModel,
                state.rejectContextSensitive,
                state.start,
                state.end,
                enteredFraction
            )
            if (result != null) {
                return LoadedTraceAdvance(null, result, visited)
            }
            if (deadlineReached(deadlineNanos)) {
                return LoadedTraceAdvance(state, null, visited)
            }
        }
        return LoadedTraceAdvance(state, null, visited)
    }

    fun trace(
        level: Level,
        start: Vec3,
        end: Vec3,
        collisionModel: NominalBlockCollisionModel,
        detectLiquid: Boolean,
        rejectContextSensitive: Boolean,
    ): LoadedBlockTrace {
        var cursor = begin(start, end, collisionModel, detectLiquid, rejectContextSensitive)
        while (true) {
            val slice = advance(level, cursor, Int.MAX_VALUE)
            slice.result?.let { return it }
            cursor = slice.cursor!!
        }
    }

    private fun visit(
        level: Level,
        blockContext: ClipContext,
        liquidContext: ClipContext?,
        pos: BlockPos,
        collisionModel: NominalBlockCollisionModel,
        rejectContextSensitive: Boolean,
        start: Vec3,
        end: Vec3,
        enteredFraction: Double,
    ): LoadedBlockTrace? {
        val frontierFraction = enteredFraction.coerceIn(0.0, 1.0)
        if (!level.hasChunkAt(pos)) {
            return LoadedBlockTrace(LoadedTraceEvent.UNLOADED, completedFraction = frontierFraction, frontier = frontier(start, end, frontierFraction))
        }
        val state = level.getBlockState(pos)
        val fluidState = level.getFluidState(pos)
        if (collisionModel === NominalBlockCollisionModel.SBW_PROJECTILE && ProjectileEntity.isNominalBlockIgnored(state)) {
            return null
        }
        if (rejectContextSensitive && state.block in CONTEXT_SENSITIVE_BLOCKS) {
            return LoadedBlockTrace(LoadedTraceEvent.CONTEXT_SENSITIVE, completedFraction = frontierFraction, frontier = frontier(start, end, frontierFraction))
        }

        val blockHit = clipCell(level, blockContext, pos, state, fluidState, collisionModel)
        val liquidHit = if (liquidContext != null && !fluidState.isEmpty) {
            clipCell(level, liquidContext, pos, state, fluidState, collisionModel)
        } else {
            null
        }
        val blockDist = blockHit?.location?.let { start.distanceToSqr(it) } ?: Double.POSITIVE_INFINITY
        val liquidDist = liquidHit?.location?.let { start.distanceToSqr(it) } ?: Double.POSITIVE_INFINITY
        val hit = if (liquidDist < blockDist) liquidHit else blockHit
        if (hit == null) return null

        val fraction = if (start.distanceToSqr(end) <= 1.0E-18) 0.0 else start.distanceTo(hit.location) / start.distanceTo(end)
        val event = if (hit === liquidHit) LoadedTraceEvent.LIQUID else LoadedTraceEvent.BLOCK
        return LoadedBlockTrace(event, hit, fraction, hit.location)
    }

    private fun frontier(start: Vec3, end: Vec3, fraction: Double): Vec3 {
        return Vec3(
            start.x + (end.x - start.x) * fraction,
            start.y + (end.y - start.y) * fraction,
            start.z + (end.z - start.z) * fraction
        )
    }

    private fun clipCell(
        level: Level,
        context: ClipContext,
        pos: BlockPos,
        blockState: BlockState,
        fluidState: FluidState,
        collisionModel: NominalBlockCollisionModel,
    ): BlockHitResult? {
        return when (collisionModel) {
            NominalBlockCollisionModel.SBW_PROJECTILE -> ProjectileEntity.rayTraceAcceptedNominalCell(level, context, pos, blockState, fluidState)
            NominalBlockCollisionModel.STANDARD_PROJECTILE -> {
                val blockHit = level.clipWithInteractionOverride(
                    context.from,
                    context.to,
                    pos,
                    context.getBlockShape(blockState, level, pos),
                    blockState
                )
                val fluidHit = context.getFluidShape(fluidState, level, pos).clip(context.from, context.to, pos)
                val blockDist = blockHit?.location?.let { context.from.distanceToSqr(it) } ?: Double.POSITIVE_INFINITY
                val fluidDist = fluidHit?.location?.let { context.from.distanceToSqr(it) } ?: Double.POSITIVE_INFINITY
                if (blockDist <= fluidDist) blockHit else fluidHit
            }
        }
    }

    private fun deadlineReached(deadlineNanos: Long): Boolean {
        return deadlineNanos != 0L && System.nanoTime() >= deadlineNanos
    }
}
