package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

internal class VehicleSupportingBlockSearch {
   public final var x: Int
      private set

   public final var y: Int
      private set

   public final var z: Int
      private set

   private final val pos: MutableBlockPos = MutableBlockPos()

   public fun find(level: Level, entity: Entity, box: AABB): Boolean {
      val context: CollisionContext = CollisionContext.of(entity)
      var entityShape: Any = null
      val x0: Int = Mth.floor(box.minX - 1.0E-7) - 1
      val x1: Int = Mth.floor(box.maxX + 1.0E-7) + 1
      val y0: Int = Mth.floor(box.minY - 1.0E-7) - 1
      val y1: Int = Mth.floor(box.maxY + 1.0E-7) + 1
      val z0: Int = Mth.floor(box.minZ - 1.0E-7) - 1
      val z1: Int = Mth.floor(box.maxZ + 1.0E-7) + 1
      val ex: Double = entity.getX()
      val ey: Double = entity.getY()
      val ez: Double = entity.getZ()
      var found: Boolean = false
      var best: Double = java.lang.Double.MAX_VALUE
      var bx: Int = 0
      var by: Int = 0
      var bz: Int = 0
      var chunk: BlockGetter = null
      var chunkX: Int = 0
      var chunkZ: Int = 0
      var cz: Int = z0
      if (z0 <= z1) {
         while (true) {
            var cy: Int = y0
            if (y0 <= y1) {
               while (true) {
                  var cx: Int = x0
                  if (x0 <= x1) {
                     while (true) {
                        if (cx == x0 || cx == x1) {
                           0++
                        }

                        if (cy == y0 || cy == y1) {
                           0++
                        }

                        if (cz == z0 || cz == z1) {
                           0++
                        }

                        if (0 != 3) {
                           val scx: Int = SectionPos.blockToSectionCoord(cx)
                           val scz: Int = SectionPos.blockToSectionCoord(cz)
                           if (chunk == null || scx != chunkX || scz != chunkZ) {
                              chunk = level.getChunkForCollisions(scx, scz)
                              chunkX = scx
                              chunkZ = scz
                           }

                           if (chunk != null) {
                              this.pos.set(cx, cy, cz)
                              val state: BlockState = chunk.getBlockState(this.pos as BlockPos)
                              if ((0 != 1 || state.hasLargeCollisionShape()) && (0 != 2 || state.is(Blocks.MOVING_PISTON))) {
                                 val shape: VoxelShape = state.getCollisionShape(level as BlockGetter, this.pos as BlockPos, context)
                                 val var10000: Boolean
                                 if (shape === Shapes.block()) {
                                    var10000 = box.intersects(cx.toDouble(), cy.toDouble(), cz.toDouble(), cx.toDouble() + 1.0, cy.toDouble() + 1.0, cz.toDouble() + 1.0)
                                 } else if (shape.isEmpty()) {
                                    var10000 = false
                                 } else {
                                    var var48: Any = entityShape
                                    if (entityShape == null) {
                                       val dy: VoxelShape = Shapes.create(box)
                                       entityShape = dy
                                       var48 = dy
                                    }

                                    var10000 = Shapes.joinIsNotEmpty(shape.move(cx.toDouble(), cy.toDouble(), cz.toDouble()), (VoxelShape)var48, BooleanOp.AND)
                                 }

                                 if (var10000) {
                                    val var45: Double = cx + 0.5 - ex
                                    val var46: Double = cy + 0.5 - ey
                                    val distance: Double = var45 * var45 + (cy + 0.5 - ey) * (cy + 0.5 - ey) + (cz + 0.5 - ez) * (cz + 0.5 - ez)
                                    if (var45 * var45 + var46 * var46 + (cz + 0.5 - ez) * (cz + 0.5 - ez) < best
                                       || var45 * var45 + var46 * var46 + (cz + 0.5 - ez) * (cz + 0.5 - ez) == best
                                          && (!found || this.compareBlockPos(bx, by, bz, cx, cy, cz) < 0)) {
                                       found = true
                                       bx = cx
                                       by = cy
                                       bz = cz
                                       best = distance
                                    }
                                 }
                              }
                           }
                        }

                        if (cx == x1) {
                           break
                        }

                        cx++
                     }
                  }

                  if (cy == y1) {
                     break
                  }

                  cy++
               }
            }

            if (cz == z1) {
               break
            }

            cz++
         }
      }

      this.x = bx
      this.y = by
      this.z = bz
      return found
   }

   private fun compareBlockPos(ax: Int, ay: Int, az: Int, bx: Int, by: Int, bz: Int): Int {
      return if (ay == by) (if (az == bz) ax - bx else az - bz) else ay - by
   }
}
