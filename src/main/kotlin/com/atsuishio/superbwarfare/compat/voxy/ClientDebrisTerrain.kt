package com.atsuishio.superbwarfare.compat.voxy

import com.atsuishio.superbwarfare.client.FarTerrainClient
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.Vec3

object ClientDebrisTerrain : BlockGetter {

    fun clear() {
        ClientVoxySections.clear()
    }

    fun tick() {
        Minecraft.getInstance().level?.let { ClientVoxySections.tickIfUsed(it) }
    }

    fun prefetch(position: Vec3) {
        val level = Minecraft.getInstance().level ?: return
        val pos = BlockPos.containing(position)
        if (level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4) == null
            && !FarTerrainClient.contains(ChunkPos.asLong(pos))
            && ClientVoxySections.available(level)
        ) {
            ClientVoxySections.section(pos.x shr 5, pos.y shr 5, pos.z shr 5)
        }
    }

    override fun getBlockState(pos: BlockPos): BlockState {
        val level = Minecraft.getInstance().level ?: return Blocks.AIR.defaultBlockState()
        level.chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)?.let {
            return it.getBlockState(pos)
        }
        if (FarTerrainClient.contains(ChunkPos.asLong(pos))) {
            return FarTerrainClient.getBlockState(pos)
        }
        if (ClientVoxySections.available(level)) {
            ClientVoxySections.section(pos.x shr 5, pos.y shr 5, pos.z shr 5)
                ?.block(pos.x, pos.y, pos.z)
                ?.let { return it }
        }
        return Blocks.AIR.defaultBlockState()
    }

    override fun getBlockEntity(pos: BlockPos): BlockEntity? = null

    override fun getFluidState(pos: BlockPos): FluidState = getBlockState(pos).fluidState

    override fun getHeight(): Int = FarTerrainClient.height

    override fun getMinBuildHeight(): Int = FarTerrainClient.minBuildHeight
}
