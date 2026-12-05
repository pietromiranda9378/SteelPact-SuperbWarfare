package com.atsuishio.superbwarfare.api.vehicle.aim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.IdMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainer.Strategy;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleLaserSavedTerrain {
   @NotNull
   public static final VehicleLaserSavedTerrain INSTANCE = new VehicleLaserSavedTerrain();
   @NotNull
   private static final Semaphore reads = new Semaphore(24);
   @NotNull
   private static final Codec<PalettedContainer<BlockState>> blockCodec;
   private static final int READ_AHEAD = 16;
   @NotNull
   private static final Set<String> TERRAIN_STATUSES;

   private VehicleLaserSavedTerrain() {
   }

   @NotNull
   public final CompletableFuture<Double> trace(
      @NotNull ServerLevel level, @NotNull Vec3 start, @NotNull Vec3 end, @NotNull LinkedHashMap<ChunkPos, List<BlockPos>> missing, @Nullable Vec3 known
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(missing, "missing");
      Set var10000 = missing.entrySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-entries>(...)");
      List chunks = CollectionsKt.toList(var10000);
      if (chunks.size() > 1536) {
         CompletableFuture var21 = CompletableFuture.completedFuture(null);
         Intrinsics.checkNotNullExpressionValue(var21, "completedFuture(...)");
         return var21;
      } else {
         boolean deadline;
         try {
            deadline = reads.tryAcquire(250L, TimeUnit.MILLISECONDS);
         } catch (InterruptedException var18) {
            Thread.currentThread().interrupt();
            deadline = false;
         }

         if (!deadline) {
            CompletableFuture var20 = CompletableFuture.completedFuture(null);
            Intrinsics.checkNotNullExpressionValue(var20, "completedFuture(...)");
            return var20;
         } else {
            long deadlinex = System.nanoTime() + TimeUnit.SECONDS.toNanos(8L);
            ChunkMap chunkMap = level.getChunkSource().chunkMap;
            ResourceKey dimension = level.dimension();
            Supplier storage = () -> VehicleLaserSavedTerrain.trace$lambda$0(level);
            int current = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            CompletableFuture[] pending = new CompletableFuture[chunks.size()];

            CompletableFuture var15;
            try {
               var15 = trace$next(chunks, known, start, deadlinex, pending, chunkMap, current, dimension, storage, level, end, 0)
                  .orTimeout(8L, TimeUnit.SECONDS)
                  .exceptionally(_a0 -> VehicleLaserSavedTerrain.trace$lambda$9((Throwable)_a0))
                  .whenComplete((_a0, _a1) -> VehicleLaserSavedTerrain.trace$lambda$10((Double)_a0, (Throwable)_a1));
            } catch (RuntimeException var17) {
               reads.release();
               var15 = CompletableFuture.completedFuture(null);
            }

            return var15;
         }
      }
   }

   @Nullable
   public final Vec3 firstHit$superbwarfare(@NotNull BlockGetter view, @NotNull List<? extends BlockPos> cells, @NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(view, "view");
      Intrinsics.checkNotNullParameter(cells, "cells");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");

      for (BlockPos pos : cells) {
         BlockState state = view.getBlockState(pos);
         VehicleLaserRangefinder var10000 = VehicleLaserRangefinder.INSTANCE;
         Intrinsics.checkNotNull(state);
         if (!var10000.isLaserTransparent$superbwarfare(state)) {
            BlockHitResult hit = state.getCollisionShape(view, pos).clip(start, end, pos);
            if (hit != null) {
               return hit.getLocation();
            }
         }
      }

      return null;
   }

   public final boolean terrainFinal$superbwarfare(@NotNull String status) {
      Intrinsics.checkNotNullParameter(status, "status");
      return TERRAIN_STATUSES.contains(StringsKt.removePrefix(status, "minecraft:"));
   }

   @Nullable
   public final BlockGetter decode$superbwarfare(@NotNull CompoundTag tag, @NotNull final ChunkPos expected, final int minimumY, final int worldHeight) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(expected, "expected");
      if (tag.contains("sections", 9) && tag.getInt("xPos") == expected.x && tag.getInt("zPos") == expected.z) {
         String var10001 = tag.getString("Status");
         Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
         if (this.terrainFinal$superbwarfare(var10001)) {
            final HashMap sections = new HashMap();
            ListTag list = tag.getList("sections", 10);
            int index = 0;

            for (int var8 = list.size(); index < var8; index++) {
               CompoundTag section = list.getCompound(index);
               if (section.contains("block_states", 10)) {
                  PalettedContainer var10000 = (PalettedContainer)blockCodec.parse((DynamicOps)NbtOps.INSTANCE, section.getCompound("block_states"))
                     .result()
                     .orElse(null);
                  if (var10000 == null) {
                     return null;
                  }

                  PalettedContainer palette = var10000;
                  sections.put(Integer.valueOf(section.getByte("Y")), palette);
               }
            }

            return new BlockGetter() {
               public int getHeight() {
                  return worldHeight;
               }

               public int getMinBuildHeight() {
                  return minimumY;
               }

               public BlockEntity getBlockEntity(BlockPos pos) {
                  Intrinsics.checkNotNullParameter(pos, "pos");
                  return null;
               }

               public FluidState getFluidState(BlockPos pos) {
                  Intrinsics.checkNotNullParameter(pos, "pos");
                  FluidState var10000 = this.getBlockState(pos).getFluidState();
                  Intrinsics.checkNotNullExpressionValue(var10000, "getFluidState(...)");
                  return var10000;
               }

               public BlockState getBlockState(BlockPos pos) {
                  Intrinsics.checkNotNullParameter(pos, "pos");
                  BlockState var10000;
                  if (pos.getX() >> 4 == expected.x && pos.getZ() >> 4 == expected.z) {
                     label15: {
                        PalettedContainer var3 = (PalettedContainer)sections.get(pos.getY() >> 4);
                        if (var3 != null) {
                           var10000 = (BlockState)var3.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
                           if (var10000 != null) {
                              break label15;
                           }
                        }

                        var10000 = Blocks.AIR.defaultBlockState();
                     }

                     BlockState var2 = var10000;
                     Intrinsics.checkNotNull(var2);
                     var10000 = var2;
                  } else {
                     var10000 = Blocks.AIR.defaultBlockState();
                     Intrinsics.checkNotNullExpressionValue(var10000, "defaultBlockState(...)");
                  }

                  return var10000;
               }
            };
         }
      }

      return null;
   }

   private static final DimensionDataStorage trace$lambda$0(ServerLevel $level) {
      Intrinsics.checkNotNullParameter($level, "$level");
      return $level.getDataStorage();
   }

   private static final BlockGetter trace$load$lambda$5$lambda$1(
      int $current,
      ChunkMap $chunkMap,
      ResourceKey $dimension,
      Supplier $storage,
      VehicleLaserSavedTerrain $this_run,
      ChunkPos $chunkPos,
      ServerLevel $level,
      Optional saved
   ) {
      Intrinsics.checkNotNullParameter($storage, "$storage");
      Intrinsics.checkNotNullParameter($this_run, "$this_run");
      Intrinsics.checkNotNullParameter($chunkPos, "$chunkPos");
      Intrinsics.checkNotNullParameter($level, "$level");
      CompoundTag var10000 = (CompoundTag)saved.orElse(null);
      if (var10000 == null) {
         return null;
      } else {
         CompoundTag raw = var10000;
         CompoundTag tag = ChunkStorage.getVersion(raw) < $current ? $chunkMap.upgradeChunkTag($dimension, $storage, raw, Optional.empty()) : raw;
         Intrinsics.checkNotNull(tag);
         return $this_run.decode$superbwarfare(tag, $chunkPos, $level.getMinBuildHeight(), $level.getHeight());
      }
   }

   private static final BlockGetter trace$load$lambda$5$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (BlockGetter)$tmp0.invoke(p0);
   }

   private static final BlockGetter trace$load$lambda$5$lambda$3(Throwable it) {
      return null;
   }

   private static final CompletableFuture<BlockGetter> trace$load(
      CompletableFuture<BlockGetter>[] pending,
      List<? extends Entry<ChunkPos, List<BlockPos>>> chunks,
      ChunkMap chunkMap,
      int current,
      ResourceKey<Level> dimension,
      Supplier<DimensionDataStorage> storage,
      ServerLevel $level,
      int index
   ) {
      CompletableFuture var10000 = pending[index];
      if (pending[index] == null) {
         VehicleLaserSavedTerrain $this$trace_u24load_u24lambda_u245 = INSTANCE;
         int $i$a$_run_VehicleLaserSavedTerrain$trace$load$1 = 0;
         Object var14 = ((Entry)chunks.get(index)).getKey();
         Intrinsics.checkNotNullExpressionValue(var14, "<get-key>(...)");
         ChunkPos chunkPos = (ChunkPos)var14;
         CompletableFuture var11 = chunkMap.read(chunkPos)
            .thenApplyAsync(_a0 -> VehicleLaserSavedTerrain.trace$load$lambda$5$lambda$1(current, chunkMap, dimension, storage, INSTANCE, chunkPos, $level, (Optional)_a0))
            .exceptionally(VehicleLaserSavedTerrain::trace$load$lambda$5$lambda$3);
         int $i$a$_also_VehicleLaserSavedTerrain$trace$load$1$3 = 0;
         pending[index] = var11;
         var10000 = var11;
         Intrinsics.checkNotNullExpressionValue(var11, "run(...)");
      }

      return var10000;
   }

   private static final CompletionStage trace$next$lambda$7(
      CompletableFuture[] $pending,
      int $index,
      Vec3 $start,
      List $chunks,
      Vec3 $end,
      Vec3 $known,
      long $deadline,
      ChunkMap $chunkMap,
      int $current,
      ResourceKey $dimension,
      Supplier $storage,
      ServerLevel $level,
      BlockGetter view
   ) {
      Intrinsics.checkNotNullParameter($pending, "$pending");
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter($chunks, "$chunks");
      Intrinsics.checkNotNullParameter($end, "$end");
      Intrinsics.checkNotNullParameter($storage, "$storage");
      Intrinsics.checkNotNullParameter($level, "$level");
      $pending[$index] = null;
      Vec3 var17;
      if (view != null) {
         int $i$a$_let_VehicleLaserSavedTerrain$trace$next$2$point$1 = 0;
         VehicleLaserSavedTerrain var10000 = INSTANCE;
         Object var10002 = ((Entry)$chunks.get($index)).getValue();
         Intrinsics.checkNotNullExpressionValue(var10002, "<get-value>(...)");
         var17 = var10000.firstHit$superbwarfare(view, (List<? extends BlockPos>)var10002, $start, $end);
      } else {
         var17 = null;
      }

      Vec3 point = var17;
      return point != null
         ? CompletableFuture.completedFuture($start.distanceTo(point))
         : trace$next($chunks, $known, $start, $deadline, $pending, $chunkMap, $current, $dimension, $storage, $level, $end, $index + 1);
   }

   private static final CompletionStage trace$next$lambda$8(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (CompletionStage)$tmp0.invoke(p0);
   }

   private static final CompletableFuture<Double> trace$next(
      List<? extends Entry<ChunkPos, List<BlockPos>>> chunks,
      Vec3 $known,
      Vec3 $start,
      long deadline,
      CompletableFuture<BlockGetter>[] pending,
      ChunkMap chunkMap,
      int current,
      ResourceKey<Level> dimension,
      Supplier<DimensionDataStorage> storage,
      ServerLevel $level,
      Vec3 $end,
      int index
   ) {
      if (index == chunks.size()) {
         Double var18;
         if ($known != null) {
            int $i$a$_let_VehicleLaserSavedTerrain$trace$next$1 = 0;
            var18 = $start.distanceTo($known);
         } else {
            var18 = null;
         }

         CompletableFuture var19 = CompletableFuture.completedFuture(var18);
         Intrinsics.checkNotNullExpressionValue(var19, "completedFuture(...)");
         return var19;
      } else if (System.nanoTime() >= deadline) {
         CompletableFuture var17 = CompletableFuture.completedFuture(null);
         Intrinsics.checkNotNullExpressionValue(var17, "completedFuture(...)");
         return var17;
      } else {
         int ahead = index;

         for (int var14 = Math.min(chunks.size(), index + 16); ahead < var14; ahead++) {
            trace$load(pending, chunks, chunkMap, current, dimension, storage, $level, ahead);
         }

         CompletableFuture var10000 = trace$load(pending, chunks, chunkMap, current, dimension, storage, $level, index)
            .thenComposeAsync(_a0 -> VehicleLaserSavedTerrain.trace$next$lambda$7(pending, index, $start, chunks, $end, $known, deadline, chunkMap, current, dimension, storage, $level, (BlockGetter)_a0));
         Intrinsics.checkNotNullExpressionValue(var10000, "thenComposeAsync(...)");
         return var10000;
      }
   }

   private static final Double trace$lambda$9(Throwable it) {
      return null;
   }

   private static final Unit trace$lambda$10(Double var0, Throwable var1) {
      reads.release();
      return Unit.INSTANCE;
   }

   private static final void trace$lambda$11(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0, p1);
   }

   static {
      Codec var10000 = PalettedContainer.codecRW((IdMap)Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState());
      Intrinsics.checkNotNullExpressionValue(var10000, "codecRW(...)");
      blockCodec = var10000;
      String[] var0 = new String[]{"surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"};
      TERRAIN_STATUSES = SetsKt.setOf(var0);
   }
}
