package com.atsuishio.superbwarfare.entity.vehicle.base

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import java.lang.ref.WeakReference
import java.util.ArrayList
import java.util.HashSet
import java.util.WeakHashMap
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.core.SectionPos
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB

internal class PhysicalBoundsIndex<T> {
   private final val entries: WeakHashMap<Any, com.atsuishio.superbwarfare.entity.vehicle.base.PhysicalBoundsIndex.Entry<Any>> = WeakHashMap()
   private final val sections: Long2ObjectOpenHashMap<MutableSet<com.atsuishio.superbwarfare.entity.vehicle.base.PhysicalBoundsIndex.Entry<Any>>> =
      Long2ObjectOpenHashMap()
      private final val oversized: HashSet<com.atsuishio.superbwarfare.entity.vehicle.base.PhysicalBoundsIndex.Entry<Any>> = HashSet()

   public fun update(owner: Any, bounds: AABB) {
      val cells: java.util.Set = this.cells(bounds)
      val old: PhysicalBoundsIndex.Entry = this.entries.get(owner)
      if (old != null && old.getCells() == cells) {
         old.setBounds(bounds)
      } else {
         this.remove((T)owner)
         val entry: PhysicalBoundsIndex.Entry = new PhysicalBoundsIndex.Entry<>(owner, bounds, cells)
         this.entries.put((T)owner, entry)
         if (cells == null) {
            this.oversized.add(entry)
         } else {
            val var6: java.util.Iterator = cells.iterator()

            while (var6.hasNext()) {
               val cell: Long = (var6.next() as java.lang.Number).longValue()
               var var10000: java.util.Set = this.sections.get(cell) as java.util.Set
               if (var10000 == null) {
                  val var11: HashSet = HashSet()
                  this.sections.put(cell, var11)
                  var10000 = var11
               }

               var10000.add(entry)
            }
         }
      }
   }

   public fun remove(owner: Any) {
      val var10000: PhysicalBoundsIndex.Entry = this.entries.remove(owner)
      if (var10000 != null) {
         val entry: PhysicalBoundsIndex.Entry = var10000
         if (var10000.getCells() == null) {
            this.oversized.remove(var10000)
         } else {
            val var3: java.util.Iterator = var10000.getCells().iterator()

            while (var3.hasNext()) {
               val cell: Long = (var3.next() as java.lang.Number).longValue()
               val var10: java.util.Set = this.sections.get(cell) as java.util.Set
               if (var10 != null) {
                  var10.remove(entry)
                  if (var10.isEmpty()) {
                     this.sections.remove(cell)
                  }
               }
            }
         }
      }
   }

   public fun query(bounds: AABB): List<Any> {
      if (this.entries.isEmpty()) {
         return CollectionsKt.emptyList()
      } else {
         val minX: Int = Mth.floor(bounds.minX) shr 4
         val maxX: Int = Mth.floor(bounds.maxX) shr 4
         val minY: Int = Mth.floor(bounds.minY) shr 4
         val maxY: Int = Mth.floor(bounds.maxY) shr 4
         val minZ: Int = Mth.floor(bounds.minZ) shr 4
         val maxZ: Int = Mth.floor(bounds.maxZ) shr 4
         val nx: Long = maxX.toLong() - minX + 1L
         val ny: Long = maxY.toLong() - minY + 1L
         val nz: Long = maxZ.toLong() - minZ + 1L
         val out: ObjectRef = ObjectRef()
         val seen: ObjectRef = ObjectRef()
         if (nx <= 4096L && ny <= 4096L && nz <= 4096L && nx * ny * nz <= 4096L) {
            var var27: java.util.Iterator = this.oversized.iterator()
            val var23: java.util.Iterator = var27

            while (var23.hasNext()) {
               var27 = (java.util.Iterator)var23.next()
               query$offer(bounds, seen, out, var27 as PhysicalBoundsIndexEntry<T>)
            }

            var var24: Int = minX
            if (minX <= maxX) {
               while (true) {
                  var var26: Int = minY
                  if (minY <= maxY) {
                     while (true) {
                        var z: Int = minZ
                        if (minZ <= maxZ) {
                           while (true) {
                              if (this.sections.get(SectionPos.asLong(var24, var26, z)) as java.util.Set != null) {
                                 val cell: java.util.Set
                                 for (PhysicalBoundsIndex.Entry entry : cell) {
                                    query$offer(bounds, seen, out, entry)
                                 }
                              }

                              if (z == maxZ) {
                                 break
                              }

                              z++
                           }
                        }

                        if (var26 == maxY) {
                           break
                        }

                        var26++
                     }
                  }

                  if (var24 == maxX) {
                     break
                  }

                  var24++
               }
            }
         } else {
            val var10000: java.util.Collection = this.entries.values()

            for (PhysicalBoundsIndex.Entry entry : CollectionsKt.toList(var10000)) {
               query$offer(bounds, seen, out, y)
            }
         }

         return (java.util.List<T>)(if (out.element as ArrayList != null) out.element as ArrayList else CollectionsKt.emptyList())
      }
   }

   private fun cells(bounds: AABB): Set<Long>? {
      val minX: Int = Mth.floor(bounds.minX) shr 4
      val maxX: Int = Mth.floor(bounds.maxX) shr 4
      val minY: Int = Mth.floor(bounds.minY) shr 4
      val maxY: Int = Mth.floor(bounds.maxY) shr 4
      val minZ: Int = Mth.floor(bounds.minZ) shr 4
      val maxZ: Int = Mth.floor(bounds.maxZ) shr 4
      val nx: Long = maxX.toLong() - minX + 1L
      val ny: Long = maxY.toLong() - minY + 1L
      val nz: Long = maxZ.toLong() - minZ + 1L
      if (nx <= 4096L && ny <= 4096L && maxZ.toLong() - minZ + 1L <= 4096L) {
         if (nx * ny * nz > 4096L) {
            return null
         } else {
            val var16: java.util.Set = SetsKt.createSetBuilder()
            val `$this$cells_u24lambda_u245`: java.util.Set = var16
            var x: Int = minX
            if (minX <= maxX) {
               while (true) {
                  var y: Int = minY
                  if (minY <= maxY) {
                     while (true) {
                        var z: Int = minZ
                        if (minZ <= maxZ) {
                           while (true) {
                              `$this$cells_u24lambda_u245`.add(SectionPos.asLong(x, y, z))
                              if (z == maxZ) {
                                 break
                              }

                              z++
                           }
                        }

                        if (y == maxY) {
                           break
                        }

                        y++
                     }
                  }

                  if (x == maxX) {
                     break
                  }

                  x++
               }
            }

            return SetsKt.build(var16)
         }
      } else {
         return null
      }
   }

   @JvmStatic
   fun <T> `query$offer`(
      `$bounds`: AABB, seen: ObjectRef<HashSet<PhysicalBoundsIndexEntry<T>>>, out: ObjectRef<ArrayList<T>>, entry: PhysicalBoundsIndexEntry<T>
   ) {
      var var10000: ArrayList = (ArrayList)entry.getOwner().get()
      if (var10000 != null) {
         if (entry.getBounds().intersects(`$bounds`)) {
            var10000 = seen.element as HashSet
            if (seen.element as HashSet == null) {
               val var6: HashSet = HashSet()
               seen.element = var6
               var10000 = var6
            }

            if (var10000.add(entry)) {
               var10000 = out.element as ArrayList
               if (out.element as ArrayList == null) {
                  val var9: ArrayList = ArrayList()
                  out.element = var9
                  var10000 = var9
               }

               var10000.add(var10000)
            }
         }
      }
   }

   private class Entry<T>(owner: Any, bounds: AABB, cells: Set<Long>?) {
      public final var bounds: AABB
         internal set

      public final val cells: Set<Long>?
      public final val owner: WeakReference<Any>

      init {
         this.bounds = bounds
         this.cells = cells
         this.owner = new WeakReference<>((T)owner)
      }
   }
}
