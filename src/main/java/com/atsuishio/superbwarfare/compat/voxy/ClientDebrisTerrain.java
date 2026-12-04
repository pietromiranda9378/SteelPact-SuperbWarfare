package com.atsuishio.superbwarfare.compat.voxy;

import com.atsuishio.superbwarfare.client.FarTerrainClient;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ClientDebrisTerrain implements BlockGetter {
   @NotNull
   public static final ClientDebrisTerrain INSTANCE = new ClientDebrisTerrain();

   private ClientDebrisTerrain() {
   }

   public final void clear() {
      ClientVoxySections.INSTANCE.clear();
   }

   public final void tick() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel var1 = var10000;
         ClientVoxySections var2 = ClientVoxySections.INSTANCE;
         Level p0 = (Level)var1;
         int $i$a$-let-ClientDebrisTerrain$tick$1 = 0;
         var2.tickIfUsed(p0);
      }
   }

   public final void prefetch(@NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(position, "position");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         BlockPos pos = BlockPos.containing((Position)position);
         if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null
            && !FarTerrainClient.contains(ChunkPos.asLong(pos))
            && ClientVoxySections.INSTANCE.available((Level)level)) {
            ClientVoxySections.INSTANCE.section(pos.getX() >> 5, pos.getY() >> 5, pos.getZ() >> 5);
         }
      }
   }

   @NotNull
   public BlockState getBlockState(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         BlockState var11 = Blocks.AIR.defaultBlockState();
         Intrinsics.checkNotNullExpressionValue(var11, "defaultBlockState(...)");
         return var11;
      } else {
         ClientLevel level = var10000;
         LevelChunk var3 = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
         if (var3 != null) {
            int $i$a$-let-ClientDebrisTerrain$getBlockState$1 = 0;
            BlockState var10 = var3.getBlockState(pos);
            Intrinsics.checkNotNullExpressionValue(var10, "getBlockState(...)");
            return var10;
         } else if (FarTerrainClient.contains(ChunkPos.asLong(pos))) {
            return FarTerrainClient.INSTANCE.getBlockState(pos);
         } else {
            if (ClientVoxySections.INSTANCE.available((Level)level)) {
               VoxyBlockSection var8 = ClientVoxySections.INSTANCE.section(pos.getX() >> 5, pos.getY() >> 5, pos.getZ() >> 5);
               if (var8 != null) {
                  BlockState var4 = var8.block(pos.getX(), pos.getY(), pos.getZ());
                  if (var4 != null) {
                     int $i$a$-let-ClientDebrisTerrain$getBlockState$2 = 0;
                     return var4;
                  }
               }
            }

            BlockState var9 = Blocks.AIR.defaultBlockState();
            Intrinsics.checkNotNullExpressionValue(var9, "defaultBlockState(...)");
            return var9;
         }
      }
   }

   @Nullable
   public BlockEntity getBlockEntity(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return null;
   }

   public FluidState getFluidState(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return this.getBlockState(pos).getFluidState();
   }

   public int getHeight() {
      return FarTerrainClient.INSTANCE.getHeight();
   }

   public int getMinBuildHeight() {
      return FarTerrainClient.INSTANCE.getMinBuildHeight();
   }
}
