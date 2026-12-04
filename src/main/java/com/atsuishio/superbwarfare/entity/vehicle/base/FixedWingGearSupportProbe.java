package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingGearSupport;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingTerrainPrisms;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingGearSupportProbe {
   @NotNull
   private final VehicleEntity vehicle;

   public FixedWingGearSupportProbe(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
   }

   @NotNull
   public final FixedWingGearSupportProbe.Result sample(@NotNull List<OBB> gear, @NotNull Vec3 movement, double rotationLift) {
      Intrinsics.checkNotNullParameter(gear, "gear");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Level visited = this.vehicle.level();
      ServerLevel var10000 = visited instanceof ServerLevel ? (ServerLevel)visited : null;
      if ((visited instanceof ServerLevel ? (ServerLevel)visited : null) == null) {
         return new FixedWingGearSupportProbe.Result(null, false, 0);
      } else {
         ServerLevel level = var10000;
         if (!gear.isEmpty() && gear.size() <= 32 && !(movement.lengthSqr() > 64.0)) {
            ArrayList terrain = new ArrayList();
            HashSet visitedx = new HashSet();
            MutableBlockPos position = new MutableBlockPos();
            CollisionContext context = CollisionContext.of(this.vehicle);

            for (OBB wheel : gear) {
               AABB bounds = new FixedWingContactSweep.Body(wheel)
                  .getBounds()
                  .move(movement.x, 0.0, movement.z)
                  .expandTowards(0.0, rotationLift + 1.0E-6, 0.0)
                  .expandTowards(0.0, Math.min(movement.y, 0.0) - 1.0E-6, 0.0)
                  .inflate(1.0);
               int minX = Mth.floor(bounds.minX);
               int maxX = Mth.floor(bounds.maxX);
               int minY = Math.max(level.getMinBuildHeight(), Mth.floor(bounds.minY));
               int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(bounds.maxY));
               int minZ = Mth.floor(bounds.minZ);
               int maxZ = Mth.floor(bounds.maxZ);
               if (((long)maxX - minX + 1L) * ((long)maxY - minY + 1L) * ((long)maxZ - minZ + 1L) > 8192L) {
                  return new FixedWingGearSupportProbe.Result(null, false, visitedx.size());
               }

               Level var29 = (Level)level;
               Intrinsics.checkNotNull(bounds);

               for (AABB deck : DeckCollisions.boxes(var29, bounds, this.vehicle)) {
                  if (terrain.size() >= 2048) {
                     return new FixedWingGearSupportProbe.Result(null, false, visitedx.size());
                  }

                  terrain.add(deck);
               }

               int x = minX;
               if (minX <= maxX) {
                  while (true) {
                     int z = minZ;
                     if (minZ <= maxZ) {
                        while (true) {
                           ChunkAccess var30 = level.getChunkSource().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false);
                           if (var30 == null) {
                              return new FixedWingGearSupportProbe.Result(null, false, visitedx.size());
                           }

                           ChunkAccess chunk = var30;
                           int y = minY;
                           if (minY <= maxY) {
                              while (true) {
                                 position.set(x, y, z);
                                 if (visitedx.add(position.asLong())) {
                                    if (visitedx.size() > 8192) {
                                       return new FixedWingGearSupportProbe.Result(null, false, visitedx.size());
                                    }

                                    BlockState state = chunk.getBlockState((BlockPos)position);
                                    if (!state.isAir()) {
                                       for (AABB box : state.getCollisionShape((BlockGetter)level, (BlockPos)position, context).toAabbs()) {
                                          if (terrain.size() >= 2048) {
                                             return new FixedWingGearSupportProbe.Result(null, false, visitedx.size());
                                          }

                                          terrain.add(box.move(x, y, z));
                                       }
                                    }
                                 }

                                 if (y == maxY) {
                                    break;
                                 }

                                 y++;
                              }
                           }

                           if (z == maxZ) {
                              break;
                           }

                           z++;
                        }
                     }

                     if (x == maxX) {
                        break;
                     }

                     x++;
                  }
               }
            }

            return new FixedWingGearSupportProbe.Result(
               FixedWingGearSupport.INSTANCE.supportHeight(gear, FixedWingTerrainPrisms.INSTANCE.compact(terrain), movement, rotationLift),
               true,
               visitedx.size()
            );
         } else {
            return new FixedWingGearSupportProbe.Result(null, false, 0);
         }
      }
   }

      public static final class Result {
      @Nullable
      private final Double height;
      private final boolean complete;
      private final int cells;

      public Result(@Nullable Double height, boolean complete, int cells) {
         this.height = height;
         this.complete = complete;
         this.cells = cells;
      }

      @Nullable
      public final Double getHeight() {
         return this.height;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      public final int getCells() {
         return this.cells;
      }

      @Nullable
      public final Double component1() {
         return this.height;
      }

      public final boolean component2() {
         return this.complete;
      }

      public final int component3() {
         return this.cells;
      }

      @NotNull
      public final FixedWingGearSupportProbe.Result copy(@Nullable Double height, boolean complete, int cells) {
         return new FixedWingGearSupportProbe.Result(height, complete, cells);
      }

      // $VF: synthetic method
      public static FixedWingGearSupportProbe.Result copy$default(
         FixedWingGearSupportProbe.Result var0, Double var1, boolean var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.height;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.complete;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.cells;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Result(height=" + this.height + ", complete=" + this.complete + ", cells=" + this.cells + ")";
      }

      @Override
      public int hashCode() {
         int result = this.height == null ? 0 : this.height.hashCode();
         result = result * 31 + Boolean.hashCode(this.complete);
         return result * 31 + Integer.hashCode(this.cells);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingGearSupportProbe.Result var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.height, var2.height)) {
            return false;
         } else {
            return this.complete != var2.complete ? false : this.cells == var2.cells;
         }
      }
   }
}
