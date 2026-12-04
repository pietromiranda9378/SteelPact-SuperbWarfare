package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public final class LoadedChunkBlockTrace {
   @NotNull
   public static final LoadedChunkBlockTrace INSTANCE = new LoadedChunkBlockTrace();
   @NotNull
   private static final Set<Block> CONTEXT_SENSITIVE_BLOCKS;

   private LoadedChunkBlockTrace() {
   }

   @NotNull
   public final LoadedTraceCursor begin(
      @NotNull Vec3 start, @NotNull Vec3 end, @NotNull NominalBlockCollisionModel collisionModel, boolean detectLiquid, boolean rejectContextSensitive
   ) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(collisionModel, "collisionModel");
      double startX = Mth.lerp(-1.0E-7, end.x, start.x);
      double startY = Mth.lerp(-1.0E-7, end.y, start.y);
      double startZ = Mth.lerp(-1.0E-7, end.z, start.z);
      double endX = Mth.lerp(-1.0E-7, start.x, end.x);
      double endY = Mth.lerp(-1.0E-7, start.y, end.y);
      double endZ = Mth.lerp(-1.0E-7, start.z, end.z);
      int blockX = Mth.floor(endX);
      int blockY = Mth.floor(endY);
      int blockZ = Mth.floor(endZ);
      double deltaX = startX - endX;
      double deltaY = startY - endY;
      double deltaZ = startZ - endZ;
      int signX = Mth.sign(deltaX);
      int signY = Mth.sign(deltaY);
      int signZ = Mth.sign(deltaZ);
      double stepX = signX == 0 ? Double.MAX_VALUE : signX / deltaX;
      double stepY = signY == 0 ? Double.MAX_VALUE : signY / deltaY;
      double stepZ = signZ == 0 ? Double.MAX_VALUE : signZ / deltaZ;
      return new LoadedTraceCursor(
         start,
         end,
         collisionModel,
         detectLiquid,
         rejectContextSensitive,
         blockX,
         blockY,
         blockZ,
         signX,
         signY,
         signZ,
         stepX,
         stepY,
         stepZ,
         stepX * (signX > 0 ? 1 - Mth.frac(endX) : Mth.frac(endX)),
         stepY * (signY > 0 ? 1 - Mth.frac(endY) : Mth.frac(endY)),
         stepZ * (signZ > 0 ? 1 - Mth.frac(endZ) : Mth.frac(endZ)),
         true
      );
   }

   @NotNull
   public final LoadedTraceAdvance advance(@NotNull Level level, @NotNull LoadedTraceCursor initial, int maxVoxelVisits, long deadlineNanos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(initial, "initial");
      if (maxVoxelVisits <= 0) {
         return new LoadedTraceAdvance(initial, null, 0);
      } else if (Intrinsics.areEqual(initial.getStart(), initial.getEnd())) {
         return new LoadedTraceAdvance(null, new LoadedBlockTrace(LoadedTraceEvent.CLEAR, null, 0.0, initial.getEnd(), 6, null), 0);
      } else {
         ClipContext context = new ClipContext(initial.getStart(), initial.getEnd(), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, null);
         ClipContext liquidContext = initial.getDetectLiquid()
            ? new ClipContext(initial.getStart(), initial.getEnd(), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.ANY, null)
            : null;
         LoadedTraceCursor state = initial;
         int visited = 0;
         MutableBlockPos mutablePos = new MutableBlockPos(initial.getBlockX(), initial.getBlockY(), initial.getBlockZ());

         while (visited < maxVoxelVisits) {
            if (this.deadlineReached(deadlineNanos)) {
               return new LoadedTraceAdvance(state, null, visited);
            }

            double enteredFraction = 0.0;
            if (state.getInitialCellPending()) {
               enteredFraction = 0.0;
               state = LoadedTraceCursor.copy$default(
                  state, null, null, null, false, false, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 131071, null
               );
            } else {
               if (state.getNextX() > 1.0 && state.getNextY() > 1.0 && state.getNextZ() > 1.0) {
                  return new LoadedTraceAdvance(null, new LoadedBlockTrace(LoadedTraceEvent.CLEAR, null, 0.0, state.getEnd(), 6, null), visited);
               }

               if (state.getNextX() < state.getNextY()) {
                  if (state.getNextX() < state.getNextZ()) {
                     enteredFraction = state.getNextX();
                     state = LoadedTraceCursor.copy$default(
                        state,
                        null,
                        null,
                        null,
                        false,
                        false,
                        state.getBlockX() + state.getSignX(),
                        0,
                        0,
                        0,
                        0,
                        0,
                        0.0,
                        0.0,
                        0.0,
                        state.getNextX() + state.getStepX(),
                        0.0,
                        0.0,
                        false,
                        245727,
                        null
                     );
                  } else {
                     enteredFraction = state.getNextZ();
                     state = LoadedTraceCursor.copy$default(
                        state,
                        null,
                        null,
                        null,
                        false,
                        false,
                        0,
                        0,
                        state.getBlockZ() + state.getSignZ(),
                        0,
                        0,
                        0,
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        state.getNextZ() + state.getStepZ(),
                        false,
                        196479,
                        null
                     );
                  }
               } else if (state.getNextY() < state.getNextZ()) {
                  enteredFraction = state.getNextY();
                  state = LoadedTraceCursor.copy$default(
                     state,
                     null,
                     null,
                     null,
                     false,
                     false,
                     0,
                     state.getBlockY() + state.getSignY(),
                     0,
                     0,
                     0,
                     0,
                     0.0,
                     0.0,
                     0.0,
                     0.0,
                     state.getNextY() + state.getStepY(),
                     0.0,
                     false,
                     229311,
                     null
                  );
               } else {
                  enteredFraction = state.getNextZ();
                  state = LoadedTraceCursor.copy$default(
                     state,
                     null,
                     null,
                     null,
                     false,
                     false,
                     0,
                     0,
                     state.getBlockZ() + state.getSignZ(),
                     0,
                     0,
                     0,
                     0.0,
                     0.0,
                     0.0,
                     0.0,
                     0.0,
                     state.getNextZ() + state.getStepZ(),
                     false,
                     196479,
                     null
                  );
               }
            }

            mutablePos.set(state.getBlockX(), state.getBlockY(), state.getBlockZ());
            visited++;
            LoadedBlockTrace var13 = this.visit(
               level,
               context,
               liquidContext,
               (BlockPos)mutablePos,
               state.getCollisionModel(),
               state.getRejectContextSensitive(),
               state.getStart(),
               state.getEnd(),
               enteredFraction
            );
            if (var13 != null) {
               int $i$a$_let_LoadedChunkBlockTrace$advance$1 = 0;
               return new LoadedTraceAdvance(null, var13, visited);
            }

            if (this.deadlineReached(deadlineNanos)) {
               return new LoadedTraceAdvance(state, null, visited);
            }
         }

         return new LoadedTraceAdvance(state, null, visited);
      }
   }

   // $VF: synthetic method
   public static LoadedTraceAdvance advance$default(LoadedChunkBlockTrace var0, Level var1, LoadedTraceCursor var2, int var3, long var4, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var4 = 0L;
      }

      return var0.advance(var1, var2, var3, var4);
   }

   @NotNull
   public final LoadedBlockTrace trace(
      @NotNull Level level,
      @NotNull Vec3 start,
      @NotNull Vec3 end,
      @NotNull NominalBlockCollisionModel collisionModel,
      boolean detectLiquid,
      boolean rejectContextSensitive
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(collisionModel, "collisionModel");
      LoadedTraceCursor cursor = this.begin(start, end, collisionModel, detectLiquid, rejectContextSensitive);

      while (true) {
         LoadedTraceAdvance slice = advance$default(this, level, cursor, Integer.MAX_VALUE, 0L, 8, null);
         LoadedBlockTrace var10000 = slice.getResult();
         if (var10000 != null) {
            LoadedBlockTrace it = var10000;
            int $i$a$_let_LoadedChunkBlockTrace$trace$1 = 0;
            return it;
         }

         LoadedTraceCursor var12 = slice.getCursor();
         if (var12 == null) {
            String var9 = "Required value was null.";
            throw new IllegalArgumentException(var9.toString());
         }

         cursor = var12;
      }
   }

   private final LoadedBlockTrace visit(
      Level level,
      ClipContext blockContext,
      ClipContext liquidContext,
      BlockPos pos,
      NominalBlockCollisionModel collisionModel,
      boolean rejectContextSensitive,
      Vec3 start,
      Vec3 end,
      double enteredFraction
   ) {
      double frontierFraction = RangesKt.coerceIn(enteredFraction, 0.0, 1.0);
      if (!level.hasChunkAt(pos)) {
         return new LoadedBlockTrace(LoadedTraceEvent.UNLOADED, null, frontierFraction, this.frontier(start, end, frontierFraction), 2, null);
      } else {
         BlockState state = level.getBlockState(pos);
         FluidState fluidState = level.getFluidState(pos);
         if (collisionModel == NominalBlockCollisionModel.SBW_PROJECTILE) {
            ProjectileEntity.Companion var10000 = ProjectileEntity.Companion;
            Intrinsics.checkNotNull(state);
            if (var10000.isNominalBlockIgnored(state)) {
               return null;
            }
         }

         if (rejectContextSensitive && CONTEXT_SENSITIVE_BLOCKS.contains(state.getBlock())) {
            return new LoadedBlockTrace(LoadedTraceEvent.CONTEXT_SENSITIVE, null, frontierFraction, this.frontier(start, end, frontierFraction), 2, null);
         } else {
            Object var31 = null;
            double var33 = 0.0;
            BlockHitResult blockHit;
            BlockHitResult var29;
            label71: {
               Intrinsics.checkNotNull(state);
               Intrinsics.checkNotNull(fluidState);
               blockHit = this.clipCell(level, blockContext, pos, state, fluidState, collisionModel);
               if (liquidContext != null) {
                  int $i$a$_takeIf_LoadedChunkBlockTrace$visit$liquidHit$1 = 0;
                  ClipContext blockDistance = !fluidState.isEmpty() ? liquidContext : null;
                  if (blockDistance != null) {
                     $i$a$_takeIf_LoadedChunkBlockTrace$visit$liquidHit$1 = 0;
                     var29 = INSTANCE.clipCell(level, blockDistance, pos, state, fluidState, collisionModel);
                     break label71;
                  }
               }

               var29 = null;
            }

            BlockHitResult liquidHit;
            label65: {
               liquidHit = var29;
               if (blockHit != null) {
                  Vec3 var30 = blockHit.getLocation();
                  if (var30 != null) {
                     Vec3 p0 = var30;
                     int $i$a$_let_LoadedChunkBlockTrace$visit$blockDistance$1 = 0;
                     var31 = start.distanceToSqr(p0);
                     break label65;
                  }
               }

               var31 = Double.POSITIVE_INFINITY;
            }

            double blockDistance;
            label60: {
               blockDistance = ((Number)var31).doubleValue();
               if (liquidHit != null) {
                  Vec3 var32 = liquidHit.getLocation();
                  if (var32 != null) {
                     Vec3 p0 = var32;
                     int $i$a$_let_LoadedChunkBlockTrace$visit$liquidDistance$1 = 0;
                     var33 = start.distanceToSqr(p0);
                     break label60;
                  }
               }

               var33 = Double.POSITIVE_INFINITY;
            }

            double liquidDistance = var33;
            BlockHitResult hit = liquidDistance < blockDistance ? liquidHit : blockHit;
            if (hit != null) {
               double fraction = start.distanceToSqr(end) <= 1.0E-18 ? 0.0 : start.distanceTo(hit.getLocation()) / start.distanceTo(end);
               LoadedTraceEvent var10002 = hit == liquidHit ? LoadedTraceEvent.LIQUID : LoadedTraceEvent.BLOCK;
               Vec3 var10005 = hit.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10005, "getLocation(...)");
               return new LoadedBlockTrace(var10002, hit, fraction, var10005);
            } else {
               return null;
            }
         }
      }
   }

   private final Vec3 frontier(Vec3 start, Vec3 end, double fraction) {
      return new Vec3(start.x + (end.x - start.x) * fraction, start.y + (end.y - start.y) * fraction, start.z + (end.z - start.z) * fraction);
   }

   private final BlockHitResult clipCell(
      Level level, ClipContext context, BlockPos pos, BlockState blockState, FluidState fluidState, NominalBlockCollisionModel collisionModel
   ) {
      return switch (collisionModel) {
         case SBW_PROJECTILE -> ProjectileEntity.Companion.rayTraceAcceptedNominalCell$superbwarfare(level, context, pos, blockState, fluidState);
         case STANDARD_PROJECTILE -> {
            BlockHitResult blockHit;
            BlockHitResult fluidHit;
            double var22;
            label28: {
               VoxelShape blockShape = context.getBlockShape(blockState, (BlockGetter)level, pos);
               blockHit = level.clipWithInteractionOverride(context.getFrom(), context.getTo(), pos, blockShape, blockState);
               VoxelShape fluidShape = context.getFluidShape(fluidState, (BlockGetter)level, pos);
               fluidHit = fluidShape.clip(context.getFrom(), context.getTo(), pos);
               if (blockHit != null) {
                  Vec3 var10000 = blockHit.getLocation();
                  if (var10000 != null) {
                     Vec3 var15 = var10000;
                     Vec3 var16 = context.getFrom();
                     int $i$a$_let_LoadedChunkBlockTrace$clipCell$blockDistance$1 = 0;
                     var22 = var16.distanceToSqr(var15);
                     break label28;
                  }
               }

               var22 = Double.POSITIVE_INFINITY;
            }

            double blockDistance;
            label23: {
               blockDistance = var22;
               if (fluidHit != null) {
                  Vec3 var23 = fluidHit.getLocation();
                  if (var23 != null) {
                     Vec3 p0 = var23;
                     Vec3 var21 = context.getFrom();
                     int $i$a$_let_LoadedChunkBlockTrace$clipCell$fluidDistance$1 = 0;
                     var22 = var21.distanceToSqr(p0);
                     break label23;
                  }
               }

               var22 = Double.POSITIVE_INFINITY;
            }

            double fluidDistance = var22;
            yield blockDistance <= fluidDistance ? blockHit : fluidHit;
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final boolean deadlineReached(long deadlineNanos) {
      return deadlineNanos != 0L && System.nanoTime() >= deadlineNanos;
   }

   static {
      Block[] var0 = new Block[]{Blocks.POWDER_SNOW, Blocks.SCAFFOLDING};
      CONTEXT_SENSITIVE_BLOCKS = SetsKt.setOf(var0);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[NominalBlockCollisionModel.values().length];

         try {
            var0[NominalBlockCollisionModel.SBW_PROJECTILE.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[NominalBlockCollisionModel.STANDARD_PROJECTILE.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
