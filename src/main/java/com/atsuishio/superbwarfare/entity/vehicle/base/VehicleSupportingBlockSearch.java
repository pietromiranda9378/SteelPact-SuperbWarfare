package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public final class VehicleSupportingBlockSearch {
   private int x;
   private int y;
   private int z;
   @NotNull
   private final MutableBlockPos pos = new MutableBlockPos();

   public final int getX() {
      return this.x;
   }

   public final int getY() {
      return this.y;
   }

   public final int getZ() {
      return this.z;
   }

   public final boolean find(@NotNull Level level, @NotNull Entity entity, @NotNull AABB box) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(box, "box");
      CollisionContext context = CollisionContext.of(entity);
      Object entityShape = null;
      int x0 = Mth.floor(box.minX - 1.0E-7) - 1;
      int x1 = Mth.floor(box.maxX + 1.0E-7) + 1;
      int y0 = Mth.floor(box.minY - 1.0E-7) - 1;
      int y1 = Mth.floor(box.maxY + 1.0E-7) + 1;
      int z0 = Mth.floor(box.minZ - 1.0E-7) - 1;
      int z1 = Mth.floor(box.maxZ + 1.0E-7) + 1;
      double ex = entity.getX();
      double ey = entity.getY();
      double ez = entity.getZ();
      boolean found = false;
      double best = Double.MAX_VALUE;
      int bx = 0;
      int by = 0;
      int bz = 0;
      BlockGetter chunk = null;
      int chunkX = 0;
      int chunkZ = 0;
      int cz = z0;
      if (z0 <= z1) {
         while (true) {
            int cy = y0;
            if (y0 <= y1) {
               while (true) {
                  int cx = x0;
                  if (x0 <= x1) {
                     while (true) {
                        int edges = 0;
                        if (cx == x0 || cx == x1) {
                           edges++;
                        }

                        if (cy == y0 || cy == y1) {
                           edges++;
                        }

                        if (cz == z0 || cz == z1) {
                           edges++;
                        }

                        if (edges != 3) {
                           int scx = SectionPos.blockToSectionCoord(cx);
                           int scz = SectionPos.blockToSectionCoord(cz);
                           if (chunk == null || scx != chunkX || scz != chunkZ) {
                              chunk = level.getChunkForCollisions(scx, scz);
                              chunkX = scx;
                              chunkZ = scz;
                           }

                           if (chunk != null) {
                              this.pos.set(cx, cy, cz);
                              BlockState state = chunk.getBlockState((BlockPos)this.pos);
                              if ((edges != 1 || state.hasLargeCollisionShape()) && (edges != 2 || state.is(Blocks.MOVING_PISTON))) {
                                 VoxelShape shape = state.getCollisionShape((BlockGetter)level, (BlockPos)this.pos, context);
                                 boolean var10000;
                                 if (shape == Shapes.block()) {
                                    var10000 = box.intersects(cx, cy, cz, cx + 1.0, cy + 1.0, cz + 1.0);
                                 } else if (shape.isEmpty()) {
                                    var10000 = false;
                                 } else {
                                    Object var48 = entityShape;
                                    if (entityShape == null) {
                                       VoxelShape dy = Shapes.create(box);
                                       int $i$a$_also_VehicleSupportingBlockSearch$find$supports$bodyShape$1 = 0;
                                       entityShape = dy;
                                       var48 = dy;
                                    }

                                    VoxelShape bodyShape = (VoxelShape)var48;
                                    var10000 = Shapes.joinIsNotEmpty(shape.move(cx, cy, cz), bodyShape, BooleanOp.AND);
                                 }

                                 boolean supports = var10000;
                                 if (supports) {
                                    double dx = cx + 0.5 - ex;
                                    double dy = cy + 0.5 - ey;
                                    double dz = cz + 0.5 - ez;
                                    double distance = dx * dx + dy * dy + dz * dz;
                                    if (distance < best || distance == best && (!found || this.compareBlockPos(bx, by, bz, cx, cy, cz) < 0)) {
                                       found = true;
                                       bx = cx;
                                       by = cy;
                                       bz = cz;
                                       best = distance;
                                    }
                                 }
                              }
                           }
                        }

                        if (cx == x1) {
                           break;
                        }

                        cx++;
                     }
                  }

                  if (cy == y1) {
                     break;
                  }

                  cy++;
               }
            }

            if (cz == z1) {
               break;
            }

            cz++;
         }
      }

      this.x = bx;
      this.y = by;
      this.z = bz;
      return found;
   }

   private final int compareBlockPos(int ax, int ay, int az, int bx, int by, int bz) {
      return ay == by ? (az == bz ? ax - bx : az - bz) : ay - by;
   }
}
