package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSurface
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingGearSupport
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingTerrainPrisms
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Body
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Contact
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.longs.LongArrayList
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import java.util.ArrayList
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.ChunkStatus
import net.minecraft.world.level.chunk.LevelChunkSection
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

internal class FixedWingWorldContactProbe(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   public fun sample(
      movement: Vec3,
      originOffset: Vec3,
      initialSupportFloor: Double? = null,
      previousBodies: List<Body>? = null,
      terrainBoxes: List<OBBInfo>? = null
   ): com.atsuishio.superbwarfare.entity.vehicle.base.FixedWingWorldContactProbe.Result {
      val cells: Level = this.vehicle.level()
      var var10000: ServerLevel = cells as? ServerLevel
      if ((cells as? ServerLevel) == null) {
         return FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null)
      } else {
         val level: ServerLevel = var10000
         var var99: java.util.List = terrainBoxes
         if (terrainBoxes == null) {
            var99 = this.vehicle.getObb()
         }

         if (!var99.isEmpty() && var99.size() <= 64) {
            if (terrainBoxes == null) {
               val var69: java.lang.Iterable = var99
               var var100: Boolean
               if (var99 is java.util.Collection && (var99 as java.util.Collection).isEmpty()) {
                  var100 = true
               } else {
                  val sectionVisits: java.util.Iterator = var69.iterator()

                  while (true) {
                     if (!sectionVisits.hasNext()) {
                        var100 = true
                        break
                     }

                     if ((sectionVisits.next() as OBBInfo).getLandingGear()) {
                        var100 = false
                        break
                     }
                  }
               }

               if (var100) {
                  return FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null)
               }
            }

            if (terrainBoxes == null) {
               this.vehicle.updateOBB()
            }

            val var70: Int = 0
            var var71: Int = 0
            val var72: Int = 0
            val var73: Int = 0
            val var74: Int = 0
            var var75: Any = null
            var countedFull: Any = null
            var complete: Boolean = true
            var best: FixedWingContactSweep.Contact = null
            var bestGear: Boolean = false
            var bestPriority: Double = -1.0
            var bodyOverlap: Boolean = false
            val block: MutableBlockPos = MutableBlockPos()
            val context: CollisionContext = CollisionContext.of(this.vehicle)
            val surfaceBudget: FixedWingContactSurface.Budget = FixedWingContactSurface.Budget(0, 1, null)
            val var24: java.util.Iterator = var99.iterator()
            var var25: Int = 0

            while (true) {
               val index: Int
               val info: OBBInfo
               val exactBounds: FixedWingContactSweep.Body
               while (true) {
                  if (!var24.hasNext()) {
                     return FixedWingWorldContactProbe.Result(best, bestGear, complete, var70, var71, bodyOverlap)
                  }

                  index = var25++
                  info = var24.next() as OBBInfo
                  if (terrainBoxes != null || !info.getLandingGear() || !this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() != 1.0F) {
                     try {
                        exactBounds = FixedWingContactSweep.Body(info.getOBB().move(originOffset))
                        break
                     } catch (var68: IllegalArgumentException) {
                        complete = false
                     }
                  }
               }

               val body: FixedWingContactSweep.Body = exactBounds
               val var76: AABB = exactBounds.getBounds().expandTowards(movement).inflate(1.0E-7)
               val terrain: ArrayList = ArrayList()
               val solidCells: LongArrayList = LongArrayList()
               var terrainComplete: Boolean = true
               val swept: AABB = var76.inflate(1.0)
               if (!(swept.getXsize() > 128.0) && !(swept.getYsize() > 128.0) && !(swept.getZsize() > 128.0)) {
                  val minX: Int = Mth.floor(swept.minX)
                  val maxX: Int = Mth.floor(swept.maxX)
                  val minY: Int = Math.max(level.getMinBuildHeight(), Mth.floor(swept.minY))
                  val maxY: Int = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(swept.maxY))
                  val minZ: Int = Mth.floor(swept.minZ)
                  val maxZ: Int = Mth.floor(swept.maxZ)
                  if (minY <= maxY) {
                     var compactTerrain: Int = minX shr 4
                     val deck: Int = maxX shr 4
                     if (compactTerrain <= maxX shr 4) {
                        while (true) {
                           var obstacle: Int = minZ shr 4
                           val raw: Int = maxZ shr 4
                           if (obstacle <= maxZ shr 4) {
                              while (true) {
                                 val contact: ChunkAccess = level.getChunkSource().getChunk(compactTerrain, obstacle, ChunkStatus.FULL, false)
                                 if (contact == null) {
                                    complete = false
                                    terrainComplete = false
                                 } else {
                                    var normal: Int = minY shr 4
                                    val normalSpeed: Int = maxY shr 4
                                    if (normal <= maxY shr 4) {
                                       while (true) {
                                          if (++var72 > 4096) {
                                             return FixedWingWorldContactProbe.Result(best, bestGear, false, var70, var71, bodyOverlap)
                                          }

                                          val section: LevelChunkSection = contact.getSection(normal - level.getMinSection())
                                          if (section.hasOnlyAir()) {
                                             var71++
                                          } else {
                                             val priority: Int = Math.max(minX, compactTerrain shl 4)
                                             val lastX: Int = Math.min(maxX, (compactTerrain shl 4) + 15)
                                             val preferred: Int = Math.max(minY, normal shl 4)
                                             val lastY: Int = Math.min(maxY, (normal shl 4) + 15)
                                             val firstZ: Int = Math.max(minZ, obstacle shl 4)
                                             val lastZ: Int = Math.min(maxZ, (obstacle shl 4) + 15)
                                             var x: Int = priority
                                             if (priority <= lastX) {
                                                while (true) {
                                                   var y: Int = preferred
                                                   if (preferred <= lastY) {
                                                      while (true) {
                                                         var z: Int = firstZ
                                                         if (firstZ <= lastZ) {
                                                            while (true) {
                                                               if (++var70 > 32768) {
                                                                  return FixedWingWorldContactProbe.Result(
                                                                     best, bestGear, false, var70 - 1, var71, bodyOverlap
                                                                  )
                                                               }

                                                               block.set(x, y, z)
                                                               val state: BlockState = section.getBlockState(x and 15, y and 15, z and 15)
                                                               if (!state.isAir()) {
                                                                  val key: Long = block.asLong()
                                                                  if (countedFull != null && countedFull.contains(key)) {
                                                                     if (swept.intersects(
                                                                        x.toDouble(), y.toDouble(), z.toDouble(), x.toDouble() + 1.0, y.toDouble() + 1.0, z.toDouble() + 1.0
                                                                     )) {
                                                                        solidCells.add(key)
                                                                     }
                                                                  } else {
                                                                     val cached: java.util.List = if (var75 != null) var75.get(key) as java.util.List else null
                                                                     if (cached != null) {
                                                                        for (AABB obstaclex : cached) {
                                                                           if (swept.intersects(obstaclex)) {
                                                                              terrain.add(obstaclex)
                                                                           }
                                                                        }
                                                                     } else {
                                                                        val shape: VoxelShape = state.getCollisionShape(
                                                                           level as BlockGetter, block as BlockPos, context
                                                                        )
                                                                        if (shape === Shapes.block()) {
                                                                           if (++var73 > 2048) {
                                                                              return FixedWingWorldContactProbe.Result(
                                                                                 best, bestGear, false, var70, var71, bodyOverlap
                                                                              )
                                                                           }

                                                                           var var104: Any = countedFull
                                                                           if (countedFull == null) {
                                                                              val var91: LongOpenHashSet = LongOpenHashSet()
                                                                              countedFull = var91
                                                                              var104 = var91
                                                                           }

                                                                           var104.add(key)
                                                                           if (swept.intersects(
                                                                              x.toDouble(),
                                                                              y.toDouble(),
                                                                              z.toDouble(),
                                                                              x.toDouble() + 1.0,
                                                                              y.toDouble() + 1.0,
                                                                              z.toDouble() + 1.0
                                                                           )) {
                                                                              solidCells.add(key)
                                                                           }
                                                                        } else {
                                                                           val loaded: ArrayList = ArrayList()

                                                                           for (AABB local : shape.toAabbs()) {
                                                                              if (++var73 > 2048) {
                                                                                 return FixedWingWorldContactProbe.Result(
                                                                                    best, bestGear, false, var70, var71, bodyOverlap
                                                                                 )
                                                                              }

                                                                              loaded.add(obstacle.move(x.toDouble(), y.toDouble(), z.toDouble()))
                                                                           }

                                                                           if (!loaded.isEmpty()) {
                                                                              var10000 = (ServerLevel)var75
                                                                              if (var75 == null) {
                                                                                 val var95: Long2ObjectOpenHashMap = Long2ObjectOpenHashMap()
                                                                                 var75 = var95
                                                                                 var10000 = var95
                                                                              }

                                                                              (var10000 as java.util.Map).put(key, loaded)
                                                                           }

                                                                           val var102: java.util.Iterator = loaded.iterator()
                                                                           val var94: java.util.Iterator = var102

                                                                           while (var94.hasNext()) {
                                                                              var10000 = (ServerLevel)var94.next()
                                                                              val obstaclex: AABB = var10000 as AABB
                                                                              if (swept.intersects(var10000 as AABB)) {
                                                                                 terrain.add(obstaclex)
                                                                              }
                                                                           }
                                                                        }
                                                                     }
                                                                  }
                                                               }

                                                               if (z == lastZ) {
                                                                  break
                                                               }

                                                               z++
                                                            }
                                                         }

                                                         if (y == lastY) {
                                                            break
                                                         }

                                                         y++
                                                      }
                                                   }

                                                   if (x == lastX) {
                                                      break
                                                   }

                                                   x++
                                                }
                                             }
                                          }

                                          if (normal == normalSpeed) {
                                             break
                                          }

                                          normal++
                                       }
                                    }
                                 }

                                 if (obstacle == raw) {
                                    break
                                 }

                                 obstacle++
                              }
                           }

                           if (compactTerrain == deck) {
                              break
                           }

                           compactTerrain++
                        }
                     }

                     val var105: Level = level as Level

                     for (AABB deckx : DeckCollisions.boxes(var105, swept, this.vehicle)) {
                        if (swept.intersects(deckx)) {
                           terrain.add(deckx)
                        }
                     }

                     val var78: java.util.List = FixedWingTerrainPrisms.INSTANCE.compact(terrain, solidCells)

                     for (AABB obstaclexx : compactTerrain) {
                        if (var76.intersects(obstaclexx)) {
                           if (++var74 > 2048) {
                              return FixedWingWorldContactProbe.Result(best, bestGear, false, var70, var71, bodyOverlap)
                           }

                           val var106: FixedWingContactSweep.Contact = body.sweep(movement, obstaclexx)
                           if (var106 != null) {
                              if (!FixedWingGearSupport.INSTANCE
                                 .rotationCreatedFloorOverlap(
                                    body,
                                    if (previousBodies != null) CollectionsKt.getOrNull(previousBodies, index) as FixedWingContactSweep.Body else null,
                                    var106,
                                    movement,
                                    obstaclexx,
                                    initialSupportFloor
                                 )) {
                                 if (!info.getLandingGear() && var106.getInitiallyOverlapping()) {
                                    bodyOverlap = true
                                 }

                                 if (terrainComplete) {
                                    val var107: FixedWingContactSweep.Contact
                                    if (terrainBoxes != null) {
                                       val var84: AircraftTerrainMotionSolver.Query = AircraftTerrainContactQuery.INSTANCE
                                          .resolve(body, info.getOBB(), info.getLandingGear(), movement, obstaclexx, var106, var78, surfaceBudget)
                                       if (!var84.getComplete()) {
                                          complete = false
                                       }

                                       var107 = var84.getContact()
                                       if (var107 == null) {
                                          continue
                                       }
                                    } else {
                                       val var85: FixedWingContactSurface.Result = FixedWingContactSurface.resolve$default(
                                          FixedWingContactSurface.INSTANCE, body, movement, obstaclexx, var106, var78, surfaceBudget, false, false, 192, null
                                       )
                                       if (!var85.getComplete()) {
                                          complete = false
                                       }

                                       val var10002: Vec3 = var85.getNormal()
                                       if (var10002 == null) {
                                          continue
                                       }

                                       var107 = FixedWingContactSweep.Contact.copy$default(var106, 0.0, var10002, false, 0.0, 13, null)
                                    }

                                    val var87: Double = -movement.dot(var107.getNormal())
                                    val var88: Double = if (var87 >= 0.3)
                                       2.0 + var87
                                       else
                                       (if (info.getLandingGear()) 0.0 else 1.0) + RangesKt.coerceIn(var87, 0.0, 0.3)
                                    if (best == null
                                       || (
                                          if (terrainBoxes == null)
                                             var88 > bestPriority
                                             else
                                             AircraftTerrainContactQuery.INSTANCE.preferred(var107, info.getLandingGear(), best, bestGear)
                                       )) {
                                       best = var107
                                       bestGear = info.getLandingGear()
                                       bestPriority = var88
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  complete = false
               }
            }
         } else {
            return FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null)
         }
      }
   }

   private companion object {
      public const val MAX_BOXES: Int
      public const val MAX_CELLS: Int
      public const val MAX_SECTIONS: Int
      public const val MAX_SHAPES: Int
   }

   public data class Result(contact: Contact?, landingGear: Boolean, complete: Boolean, cells: Int, emptySections: Int, bodyOverlap: Boolean = false) {
      public final val contact: Contact?
      public final val landingGear: Boolean
      public final val complete: Boolean
      public final val cells: Int
      public final val emptySections: Int
      public final val bodyOverlap: Boolean

      init {
         this.contact = contact
         this.landingGear = landingGear
         this.complete = complete
         this.cells = cells
         this.emptySections = emptySections
         this.bodyOverlap = bodyOverlap
      }

      public operator fun component1(): Contact? {
         return this.contact
      }

      public operator fun component2(): Boolean {
         return this.landingGear
      }

      public operator fun component3(): Boolean {
         return this.complete
      }

      public operator fun component4(): Int {
         return this.cells
      }

      public operator fun component5(): Int {
         return this.emptySections
      }

      public operator fun component6(): Boolean {
         return this.bodyOverlap
      }

      public fun copy(
         contact: Contact? = this.contact,
         landingGear: Boolean = this.landingGear,
         complete: Boolean = this.complete,
         cells: Int = this.cells,
         emptySections: Int = this.emptySections,
         bodyOverlap: Boolean = this.bodyOverlap
      ): com.atsuishio.superbwarfare.entity.vehicle.base.FixedWingWorldContactProbe.Result {
         return FixedWingWorldContactProbe.Result(contact, landingGear, complete, cells, emptySections, bodyOverlap)
      }

      public override fun toString(): String {
         return "Result(contact=${this.contact}, landingGear=${this.landingGear}, complete=${this.complete}, cells=${this.cells}, emptySections=${this.emptySections}, bodyOverlap=${this.bodyOverlap})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    ((if (this.contact == null) 0 else this.contact.hashCode()) * 31 + java.lang.Boolean.hashCode(this.landingGear)) * 31
                                       + java.lang.Boolean.hashCode(this.complete)
                                 )
                                 * 31
                              + Integer.hashCode(this.cells)
                        )
                        * 31
                     + Integer.hashCode(this.emptySections)
               )
               * 31
            + java.lang.Boolean.hashCode(this.bodyOverlap)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingWorldContactProbe.Result) {
            return false
         } else {
            val var2: FixedWingWorldContactProbe.Result = other as FixedWingWorldContactProbe.Result
            if (!(this.contact == (other as FixedWingWorldContactProbe.Result).contact)) {
               return false
            } else if (this.landingGear != var2.landingGear) {
               return false
            } else if (this.complete != var2.complete) {
               return false
            } else if (this.cells != var2.cells) {
               return false
            } else if (this.emptySections != var2.emptySections) {
               return false
            } else {
               return this.bodyOverlap == var2.bodyOverlap
            }
         }
      }
   }
}
