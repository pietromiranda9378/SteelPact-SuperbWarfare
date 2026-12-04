package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingGearSupport
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingTerrainPrisms
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import java.util.HashSet
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.ChunkStatus
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext

internal class FixedWingGearSupportProbe(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   public fun sample(gear: List<OBB>, movement: Vec3, rotationLift: Double): com.atsuishio.superbwarfare.entity.vehicle.base.FixedWingGearSupportProbe.Result {
      val visited: Level = this.vehicle.level()
      val var10000: ServerLevel = visited as? ServerLevel
      if ((visited as? ServerLevel) == null) {
         return FixedWingGearSupportProbe.Result(null, false, 0)
      } else {
         val level: ServerLevel = var10000
         if (!gear.isEmpty() && gear.size() <= 32 && !(movement.lengthSqr() > 64.0)) {
            val terrain: ArrayList = ArrayList()
            val var26: HashSet = HashSet()
            val position: MutableBlockPos = MutableBlockPos()
            val context: CollisionContext = CollisionContext.of(this.vehicle)

            for (OBB wheel : gear) {
               val bounds: AABB = FixedWingContactSweep.Body(wheel)
                  .getBounds()
                  .move(movement.x, 0.0, movement.z)
                  .expandTowards(0.0, rotationLift + 1.0E-6, 0.0)
                  .expandTowards(0.0, Math.min(movement.y, 0.0) - 1.0E-6, 0.0)
                  .inflate(1.0)
               val minX: Int = Mth.floor(bounds.minX)
               val maxX: Int = Mth.floor(bounds.maxX)
               val minY: Int = Math.max(level.getMinBuildHeight(), Mth.floor(bounds.minY))
               val maxY: Int = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(bounds.maxY))
               val minZ: Int = Mth.floor(bounds.minZ)
               val maxZ: Int = Mth.floor(bounds.maxZ)
               if ((maxX.toLong() - minX + 1L) * (maxY.toLong() - minY + 1L) * (maxZ.toLong() - minZ + 1L) > 8192L) {
                  return FixedWingGearSupportProbe.Result(null, false, var26.size())
               }

               val var29: Level = level as Level

               for (AABB deck : DeckCollisions.boxes(var29, bounds, this.vehicle)) {
                  if (terrain.size() >= 2048) {
                     return FixedWingGearSupportProbe.Result(null, false, var26.size())
                  }

                  terrain.add(z)
               }

               var var27: Int = minX
               if (minX <= maxX) {
                  while (true) {
                     var var28: Int = minZ
                     if (minZ <= maxZ) {
                        while (true) {
                           val var30: ChunkAccess = level.getChunkSource().getChunk(var27 shr 4, var28 shr 4, ChunkStatus.FULL, false)
                           if (var30 == null) {
                              return FixedWingGearSupportProbe.Result(null, false, var26.size())
                           }

                           val chunk: ChunkAccess = var30
                           var y: Int = minY
                           if (minY <= maxY) {
                              while (true) {
                                 position.set(var27, y, var28)
                                 if (var26.add(position.asLong())) {
                                    if (var26.size() > 8192) {
                                       return FixedWingGearSupportProbe.Result(null, false, var26.size())
                                    }

                                    val state: BlockState = chunk.getBlockState(position as BlockPos)
                                    if (!state.isAir()) {
                                       for (AABB box : state.getCollisionShape((BlockGetter)level, (BlockPos)position, context).toAabbs()) {
                                          if (terrain.size() >= 2048) {
                                             return FixedWingGearSupportProbe.Result(null, false, var26.size())
                                          }

                                          terrain.add(box.move(var27.toDouble(), y.toDouble(), var28.toDouble()))
                                       }
                                    }
                                 }

                                 if (y == maxY) {
                                    break
                                 }

                                 y++
                              }
                           }

                           if (var28 == maxZ) {
                              break
                           }

                           var28++
                        }
                     }

                     if (var27 == maxX) {
                        break
                     }

                     var27++
                  }
               }
            }

            return FixedWingGearSupportProbe.Result(
               FixedWingGearSupport.INSTANCE.supportHeight(gear, FixedWingTerrainPrisms.INSTANCE.compact(terrain), movement, rotationLift), true, var26.size()
            )
         } else {
            return FixedWingGearSupportProbe.Result(null, false, 0)
         }
      }
   }

   public data class Result(height: Double?, complete: Boolean, cells: Int) {
      public final val height: Double?
      public final val complete: Boolean
      public final val cells: Int

      init {
         this.height = height
         this.complete = complete
         this.cells = cells
      }

      public operator fun component1(): Double? {
         return this.height
      }

      public operator fun component2(): Boolean {
         return this.complete
      }

      public operator fun component3(): Int {
         return this.cells
      }

      public fun copy(height: Double? = this.height, complete: Boolean = this.complete, cells: Int = this.cells): com.atsuishio.superbwarfare.entity.vehicle.base.FixedWingGearSupportProbe.Result {
         return FixedWingGearSupportProbe.Result(height, complete, cells)
      }

      public override fun toString(): String {
         return "Result(height=${this.height}, complete=${this.complete}, cells=${this.cells})"
      }

      public override fun hashCode(): Int {
         return ((if (this.height == null) 0 else this.height.hashCode()) * 31 + java.lang.Boolean.hashCode(this.complete)) * 31 + Integer.hashCode(this.cells)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingGearSupportProbe.Result) {
            return false
         } else {
            val var2: FixedWingGearSupportProbe.Result = other as FixedWingGearSupportProbe.Result
            if (!(this.height == (other as FixedWingGearSupportProbe.Result).height)) {
               return false
            } else if (this.complete != var2.complete) {
               return false
            } else {
               return this.cells == var2.cells
            }
         }
      }
   }
}
