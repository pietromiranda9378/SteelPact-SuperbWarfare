package com.atsuishio.superbwarfare.compat.voxy

import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

object ClientVoxyProjectileTerrain {

    data class Result(
        val hit: BlockHitResult?,
        val pending: Boolean,
        val voxelSizeBlocks: Int = if (hit == null) 0 else 1,
        val state: BlockState? = null,
    )

    private val noContact = Result(null, false)
    private val awaiting = Result(null, true)
    private const val MAX_PENDING_SECTIONS_PER_TRACE = 8

    @JvmStatic
    fun available(level: Level): Boolean = ClientVoxySections.available(level)

    internal fun prefetch(level: Level, from: Vec3, to: Vec3, isLoaded: (Int, Int) -> Boolean) {
        if (!ClientVoxySections.canPrefetch()) return
        val motion = to.subtract(from)
        val center = BlockPos.containing(to.add(motion.scale(0.5)))
        prefetchAt(level, center, isLoaded)
        val end = BlockPos.containing(to.add(motion))
        if (center.x shr 5 != end.x shr 5 || center.y shr 5 != end.y shr 5 || center.z shr 5 != end.z shr 5) {
            prefetchAt(level, end, isLoaded)
        }
    }

    private fun prefetchAt(level: Level, pos: BlockPos, isLoaded: (Int, Int) -> Boolean) {
        if (pos.y in level.minBuildHeight until level.maxBuildHeight && !isLoaded(pos.x shr 4, pos.z shr 4)) {
            ClientVoxySections.prefetch(pos.x shr 5, pos.y shr 5, pos.z shr 5)
        }
    }

    @JvmStatic
    fun trace(level: Level, context: ClipContext, isLoaded: (Int, Int) -> Boolean): Result {
        if (!available(level)) return noContact
        return trace(
            context = context,
            minY = level.minBuildHeight,
            maxY = level.maxBuildHeight,
            isLoaded = isLoaded,
            sectionAt = ClientVoxySections::preferredSection,
            native = { pos -> level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)?.getBlockState(pos) },
        )
    }

    internal fun trace(
        context: ClipContext,
        minY: Int,
        maxY: Int,
        isLoaded: (Int, Int) -> Boolean,
        sectionAt: (Int, Int, Int) -> VoxyBlockSection?,
        native: (BlockPos) -> BlockState?,
    ): Result {
        val from = context.from
        val to = context.to
        require(
            from.x.isFinite() && from.y.isFinite() && from.z.isFinite() &&
                to.x.isFinite() && to.y.isFinite() && to.z.isFinite()
        ) { "Non-finite Voxy segment $from -> $to" }

        if (from == to || minOf(from.y, to.y) >= maxY || maxOf(from.y, to.y) < minY) {
            return noContact
        }

        val view = TraceView(minY, maxY, isLoaded, sectionAt, native)
        val delta = to.subtract(from)
        val low = if (delta.y == 0.0) 0.0 else minOf((minY - from.y) / delta.y, (maxY - from.y) / delta.y).coerceIn(0.0, 1.0)
        val high = if (delta.y == 0.0) 1.0 else maxOf((minY - from.y) / delta.y, (maxY - from.y) / delta.y).coerceIn(0.0, 1.0)
        val scaledFrom = (if (low == 0.0) from else from.add(delta.scale(low))).scale(0.0625)
        val scaledTo = (if (high == 1.0) to else from.add(delta.scale(high))).scale(0.0625)
        val contact = BlockGetter.traverseBlocks(
            scaledFrom,
            scaledTo,
            view,
            { _, cell ->
                val x = cell.x
                val y = cell.y
                val z = cell.z
                if (y < (minY shr 4) || y > ((maxY - 1) shr 4) || isLoaded(x, z)) {
                    null
                } else {
                    val section = view.section(x shr 1, y shr 1, z shr 1)
                    when {
                        section === ClientVoxySections.WAITING && view.pendingSections >= MAX_PENDING_SECTIONS_PER_TRACE -> awaiting
                        section != null && section != ClientVoxySections.WAITING && section.containsBlocks(x, y, z) ->
                            view.clipCell(context, delta, x, y, z, section)
                        else -> null
                    }
                }
            },
            { null },
        )
        return contact ?: if (view.pending) awaiting else noContact
    }

    private class TraceView(
        private val minY: Int,
        private val maxY: Int,
        private val isLoaded: (Int, Int) -> Boolean,
        private val sectionAt: (Int, Int, Int) -> VoxyBlockSection?,
        private val native: (BlockPos) -> BlockState?,
    ) : BlockGetter {

        var pending = false
        var pendingSections = 0
        private var missingShapeInput = false
        private var lastX = Int.MIN_VALUE
        private var lastY = Int.MIN_VALUE
        private var lastZ = Int.MIN_VALUE
        private var lastSection: VoxyBlockSection? = null
        private var entry = 0.0
        private var exit = 1.0
        private var sampleLod = 0
        private var sampleOrigin: BlockPos = BlockPos.ZERO

        fun section(x: Int, y: Int, z: Int): VoxyBlockSection? {
            if (lastX != x || lastY != y || lastZ != z) {
                lastX = x
                lastY = y
                lastZ = z
                lastSection = sectionAt(x, y, z)
                if (lastSection === ClientVoxySections.WAITING) {
                    pendingSections++
                }
            }
            if (lastSection === ClientVoxySections.WAITING) {
                pending = true
            }
            return lastSection
        }

        fun clipCell(context: ClipContext, delta: Vec3, x: Int, y: Int, z: Int, section: VoxyBlockSection): Result? {
            val from = context.from
            val to = context.to
            entry = 0.0
            exit = 1.0
            if (!slab(x, from.x, delta.x) || !slab(y, from.y, delta.y) || !slab(z, from.z, delta.z)) {
                return null
            }
            val a = if (entry <= 0.0) from else from.add(delta.scale(maxOf(0.0, entry - 1.0E-8)))
            val b = if (exit >= 1.0) to else from.add(delta.scale(minOf(1.0, exit + 1.0E-8)))
            val lod = section.lod
            val size = section.voxelSize.toDouble()
            val localA = if (lod == 0) a else a.scale(1.0 / size)
            val localB = if (lod == 0) b else b.scale(1.0 / size)
            return BlockGetter.traverseBlocks(
                localA,
                localB,
                this,
                { _, voxel ->
                    val pos = if (lod == 0) voxel else BlockPos(voxel.x shl lod, voxel.y shl lod, voxel.z shl lod)
                    if (pos.x shr 4 != x || pos.y shr 4 != y || pos.z shr 4 != z || pos.y !in minY until maxY) {
                        null
                    } else {
                        val state = section.block(pos.x, pos.y, pos.z)
                        if (state == null) {
                            null
                        } else {
                            missingShapeInput = false
                            val origin = if (lod == 0) Vec3.ZERO else Vec3.atLowerCornerOf(pos)
                            val rayFrom = if (lod == 0) a else origin.add(a.subtract(origin).scale(1.0 / size))
                            val rayTo = if (lod == 0) b else origin.add(b.subtract(origin).scale(1.0 / size))
                            sampleLod = lod
                            sampleOrigin = pos
                            val contact = try {
                                val blockShape = context.getBlockShape(state, this, pos)
                                val block = clipWithInteractionOverride(rayFrom, rayTo, pos, blockShape, state)
                                val fluid = context.getFluidShape(state.fluidState, this, pos).clip(rayFrom, rayTo, pos)
                                if (fluid != null && (block == null || !(rayFrom.distanceToSqr(block.location) <= rayFrom.distanceToSqr(fluid.location)))) {
                                    fluid
                                } else {
                                    block
                                }
                            } finally {
                                sampleLod = 0
                            }
                            if (contact != null && !missingShapeInput) {
                                val hit = if (lod == 0) {
                                    contact
                                } else {
                                    BlockHitResult(
                                        origin.add(contact.location.subtract(origin).scale(size)),
                                        contact.direction,
                                        pos,
                                        contact.isInside,
                                    )
                                }
                                Result(hit, pending, section.voxelSize, state)
                            } else {
                                null
                            }
                        }
                    }
                },
                { null },
            )
        }

        private fun slab(cell: Int, origin: Double, direction: Double): Boolean {
            val low = cell.toDouble() * 16.0
            val high = low + 16.0
            if (direction != 0.0) {
                val t0 = (low - origin) / direction
                val t1 = (high - origin) / direction
                entry = maxOf(entry, minOf(t0, t1))
                exit = minOf(exit, maxOf(t0, t1))
                return entry <= exit
            }
            return origin in low..high
        }

        override fun getBlockState(position: BlockPos): BlockState {
            val pos = if (sampleLod == 0) {
                position
            } else {
                BlockPos(
                    sampleOrigin.x + ((position.x - sampleOrigin.x) shl sampleLod),
                    sampleOrigin.y + ((position.y - sampleOrigin.y) shl sampleLod),
                    sampleOrigin.z + ((position.z - sampleOrigin.z) shl sampleLod),
                )
            }
            if (pos.y !in minY until maxY) {
                return Blocks.AIR.defaultBlockState()
            }
            if (isLoaded(pos.x shr 4, pos.z shr 4)) {
                return native(pos) ?: unavailable()
            }
            val data = section(pos.x shr 5, pos.y shr 5, pos.z shr 5)
            if (data == null || data == ClientVoxySections.WAITING) {
                return unavailable()
            }
            return data.block(pos.x, pos.y, pos.z) ?: Blocks.AIR.defaultBlockState()
        }

        private fun unavailable(): BlockState {
            missingShapeInput = true
            return Blocks.AIR.defaultBlockState()
        }

        override fun getFluidState(pos: BlockPos): FluidState = getBlockState(pos).fluidState

        override fun getBlockEntity(pos: BlockPos): BlockEntity? = null

        override fun getHeight(): Int = maxY - minY

        override fun getMinBuildHeight(): Int = minY
    }
}
