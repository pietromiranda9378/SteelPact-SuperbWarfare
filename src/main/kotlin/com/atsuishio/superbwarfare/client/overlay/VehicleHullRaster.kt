package com.atsuishio.superbwarfare.client.overlay

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.NoSuchElementException
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector3d
import org.joml.Vector3dc

public object VehicleHullRaster {
   public fun create(root: JsonObject, size: Int = 192): com.atsuishio.superbwarfare.client.overlay.VehicleHullRaster.Image? {
      if (32 > size || size >= 257) {
         throw IllegalArgumentException("Failed requirement.".toString())
      } else {
         var var10000: JsonArray = root.getAsJsonArray("minecraft:geometry")
         if (var10000 != null) {
            val var189: JsonElement = CollectionsKt.firstOrNull(var10000 as java.lang.Iterable) as JsonElement
            if (var189 != null) {
               val var190: JsonObject = var189.getAsJsonObject()
               if (var190 != null) {
                  var10000 = var190.getAsJsonArray("bones")
                  if (var10000 == null) {
                     return null
                  }

                  val hullName: java.lang.Iterable = var10000 as java.lang.Iterable
                  val polygons: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10000 as java.lang.Iterable, 10))

                  for (Object item$iv$iv : $this$map$iv) {
                     polygons.add((`$i$f$any` as JsonElement).getAsJsonObject())
                  }

                  val bones: java.util.List = polygons as java.util.List
                  if ((polygons as java.util.List).size() > 4096) {
                     return null
                  }

                  val hull: java.lang.Iterable = bones
                  val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
                     RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(bones, 10)), 16)
                  )

                  for (Object element$iv$iv : $this$associateBy$iv) {
                     `destination$iv$ivx`.put((var77 as JsonObject).get("name").getAsString(), var77)
                  }

                  val byName: java.util.Map = `destination$iv$ivx`
                  val transforms: java.util.Iterator = CollectionsKt.listOf(new java.lang.String[]{"hull", "body", "chassis", "vehicle", "root"}).iterator()

                  while (true) {
                     if (!transforms.hasNext()) {
                        var193 = null
                        break
                     }

                     val var61: java.lang.String = transforms.next() as java.lang.String
                     val var84: java.util.Iterator = bones.iterator()

                     while (true) {
                        if (var84.hasNext()) {
                           val var90: Any = var84.next()
                           if (!StringsKt.equals((var90 as JsonObject).get("name").getAsString(), var61, true)) {
                              continue
                           }

                           var10000 = (JsonArray)var90
                           break
                        }

                        var10000 = null
                        break
                     }

                     val var62: JsonObject = var10000 as JsonObject
                     if (var10000 as JsonObject != null) {
                        var193 = var62
                        break
                     }
                  }

                  if (var193 == null) {
                     label338: {
                        for (Object element$iv : var58) {
                           if (!(var72 as JsonObject).has("parent")) {
                              var10000 = (JsonArray)var72
                              break label338
                           }
                        }

                        var10000 = null
                     }

                     var193 = var10000 as JsonObject
                     if (var10000 as JsonObject == null) {
                        return null
                     }
                  }

                  val var54: java.lang.String = var193.get("name").getAsString()
                  val var57: Regex = Regex(
                     "turret|barrel|barell|cannon|gun|wheel|track|weapon|rotor|propeller|missile|rocket|broken|wreck", RegexOption.IGNORE_CASE
                  )
                  val var59: HashMap = HashMap()
                  val var64: ArrayList = ArrayList()
                  var var73: java.lang.Iterable = bones
                  val `destination$iv$ivxx`: java.util.Collection = ArrayList()

                  for (Object element$iv$iv : $this$filter$iv) {
                     val var19: JsonObject = maxZ as JsonObject
                     if (create$belongs$default(var54, var57, byName, var19, null, 16, null)) {
                        `destination$iv$ivxx`.add(maxZ)
                     }
                  }

                  for (JsonObject bone : (java.util.List)destination$iv$ivxx) {
                     val var81: Matrix4d = create$transform$default(var59, byName, var74, null, 8, null)
                     val var86: JsonObject = var74.getAsJsonObject("poly_mesh")
                     if (var86 != null) {
                        val var92: JsonArray = var86.getAsJsonArray("positions")
                        if (var92.size() > 1000000) {
                           throw IllegalArgumentException("Hull vertex limit exceeded".toString())
                        }

                        val `$this$map$ivx`: java.lang.Iterable = var92 as java.lang.Iterable
                        val `destination$iv$ivxxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var92 as java.lang.Iterable, 10))

                        for (Object item$iv$iv : $this$map$ivx) {
                           `destination$iv$ivxxx`.add(var81.transformPosition(create$vector$default((var23 as JsonElement).getAsJsonArray(), null, 2, null)))
                        }

                        val var97: java.util.List = `destination$iv$ivxxx` as java.util.List
                        val var195: java.util.Iterator = var86.getAsJsonArray("polys").iterator()
                        val var106: java.util.Iterator = var195

                        while (var106.hasNext()) {
                           var10000 = (var106.next() as JsonElement).getAsJsonArray()
                           val `$this$map$ivxx`: java.lang.Iterable = var10000 as java.lang.Iterable
                           val `destination$iv$ivxxxx`: java.util.Collection = ArrayList(
                              CollectionsKt.collectionSizeOrDefault(var10000 as java.lang.Iterable, 10)
                           )

                           for (Object item$iv$iv : $this$map$ivxx) {
                              `destination$iv$ivxxxx`.add(var97.get((cz as JsonElement).getAsJsonArray().get(0).getAsInt()) as Vector3d)
                           }

                           val var119: java.util.List = `destination$iv$ivxxxx` as java.util.List
                           val var125: Int = (`destination$iv$ivxxxx` as java.util.List).size()
                           if (3 <= var125 && var125 < 17) {
                              var64.add(var119)
                           }
                        }
                     }

                     var10000 = var74.getAsJsonArray("cubes")
                     if (var10000 == null) {
                        var10000 = JsonArray()
                     }

                     val var198: java.util.Iterator = var10000.iterator()
                     val var93: java.util.Iterator = var198

                     while (var93.hasNext()) {
                        val var107: JsonObject = (var93.next() as JsonElement).getAsJsonObject()
                        val var115: Vector3d = create$vector$default(var107.getAsJsonArray("origin"), null, 2, null)
                        val var120: Vector3d = create$vector$default(var107.getAsJsonArray("size"), null, 2, null)
                        val var199: JsonElement = var107.get("inflate")
                        val var126: Double = if (var199 != null) var199.getAsDouble() else 0.0
                        val var135: Matrix4d = Matrix4d(var81 as Matrix4dc)
                           .mul(
                              create$rotation(
                                 create$vector$default(var107.getAsJsonArray("pivot"), null, 2, null),
                                 create$vector$default(var107.getAsJsonArray("rotation"), null, 2, null)
                              ) as Matrix4dc
                           )
                        val `$this$map$ivx`: java.lang.Iterable = (IntRange(0, 7)) as java.lang.Iterable
                        val `destination$iv$ivxxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$ivx`, 10))
                        val `destination$iv$iv`: java.util.Iterator = `$this$map$ivx`.iterator()

                        while (destination$iv$iv.hasNext()) {
                           val polygon: Int = (`destination$iv$iv` as IntIterator).nextInt()
                           `destination$iv$ivxxx`.add(
                              var135.transformPosition(
                                 Vector3d(
                                    var115.x + (if ((polygon and 1) == 0) -var126 else var120.x + var126),
                                    var115.y + (if ((polygon and 2) == 0) -var126 else var120.y + var126),
                                    var115.z + (if ((polygon and 4) == 0) -var126 else var120.z + var126)
                                 )
                              )
                           )
                        }

                        val var142: java.util.List = `destination$iv$ivxxx` as java.util.List

                        for (int[] face : CollectionsKt.listOf(
                           (Object[])(new int[][]{{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}})
                        )) {
                           val `destination$iv$ivxxxx`: java.util.Collection = ArrayList(var155.length)

                           for (int item$iv$iv : face) {
                              `destination$iv$ivxxxx`.add(var142.get(`$i$f$map`) as Vector3d)
                           }

                           var64.add(`destination$iv$ivxxxx` as java.util.List)
                        }
                     }

                     if (var64.size() > 100000) {
                        throw IllegalArgumentException("Hull polygon limit exceeded".toString())
                     }
                  }

                  val var69: java.util.List = CollectionsKt.flatten(var64)
                  if (!var69.isEmpty()) {
                     var73 = var69
                     var var200: Boolean
                     if (var69 is java.util.Collection && (var69 as java.util.Collection).isEmpty()) {
                        var200 = false
                     } else {
                        label408: {
                           for (Object element$ivx : $this$filter$iv) {
                              if (!(`element$ivx` as Vector3d).isFinite()) {
                                 var200 = true
                                 break label408
                              }
                           }

                           var200 = false
                        }
                     }

                     if (!var200) {
                        val var95: java.util.Iterator = var69.iterator()
                        if (!var95.hasNext()) {
                           throw NoSuchElementException()
                        }

                        var var116: Double = (var95.next() as Vector3d).x

                        while (var95.hasNext()) {
                           var116 = Math.min(var116, (var95.next() as Vector3d).x)
                        }

                        val var112: java.util.Iterator = var69.iterator()
                        if (!var112.hasNext()) {
                           throw NoSuchElementException()
                        }

                        var var128: Double = (var112.next() as Vector3d).x

                        while (var112.hasNext()) {
                           var128 = Math.max(var128, (var112.next() as Vector3d).x)
                        }

                        val var122: java.util.Iterator = var69.iterator()
                        if (!var122.hasNext()) {
                           throw NoSuchElementException()
                        }

                        var var138: Double = (var122.next() as Vector3d).z

                        while (var122.hasNext()) {
                           var138 = Math.min(var138, (var122.next() as Vector3d).z)
                        }

                        val var134: java.util.Iterator = var69.iterator()
                        if (!var134.hasNext()) {
                           throw NoSuchElementException()
                        }

                        var var150: Double = (var134.next() as Vector3d).z

                        while (var134.hasNext()) {
                           var150 = Math.max(var150, (var134.next() as Vector3d).z)
                        }

                        var128 = Math.max(var128 - var116, var150 - var138)
                        if (var128 < 1.0E-6) {
                           return null
                        }

                        val var140: Double = (size - 4) / var128
                        val var151: Double = (var116 + var128) / 2
                        val var165: Double = (var138 + var150) / 2
                        val var172: ByteArray = new byte[size * size]
                        val var201: java.util.Iterator = var64.iterator()
                        val var174: java.util.Iterator = var201

                        while (var174.hasNext()) {
                           var10000 = (JsonArray)var174.next()
                           val `$this$map$ivx`: java.lang.Iterable = var10000 as java.util.List
                           val `destination$iv$ivxxx`: java.util.Collection = ArrayList(
                              CollectionsKt.collectionSizeOrDefault(var10000 as java.util.List, 10)
                           )

                           for (Object item$iv$iv : $this$map$ivx) {
                              `destination$iv$ivxxx`.add(create$project(var151, var140, size, var165, `item$iv$iv` as Vector3d))
                           }

                           val var177: java.util.List = `destination$iv$ivxxx` as java.util.List
                           var var180: Int = 1

                           for (int var182 = projected.size() - 1; i < var182; i++) {
                              val a: Pair = var177.get(0) as Pair
                              val var184: Pair = var177.get(var180) as Pair
                              val var185: Pair = var177.get(var180 + 1) as Pair
                              val var186: Double = create$edge(
                                 a, var184, (var185.getFirst() as java.lang.Number).doubleValue(), (var185.getSecond() as java.lang.Number).doubleValue()
                              )
                              if (!(Math.abs(var186) < 1.0E-8)) {
                                 val var187: Int = RangesKt.coerceIn(
                                    Math.floor.toInt()(
                                       Math.min(
                                          (a.getFirst() as java.lang.Number).doubleValue(),
                                          Math.min((var184.getFirst() as java.lang.Number).doubleValue(), (var185.getFirst() as java.lang.Number).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 )
                                 val var188: Int = RangesKt.coerceIn(
                                    Math.ceil.toInt()(
                                       Math.max(
                                          (a.getFirst() as java.lang.Number).doubleValue(),
                                          Math.max((var184.getFirst() as java.lang.Number).doubleValue(), (var185.getFirst() as java.lang.Number).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 )
                                 val top: Int = RangesKt.coerceIn(
                                    Math.floor.toInt()(
                                       Math.min(
                                          (a.getSecond() as java.lang.Number).doubleValue(),
                                          Math.min(
                                             (var184.getSecond() as java.lang.Number).doubleValue(), (var185.getSecond() as java.lang.Number).doubleValue()
                                          )
                                       )
                                    ),
                                    0,
                                    size - 1
                                 )
                                 val bottom: Int = RangesKt.coerceIn(
                                    Math.ceil.toInt()(
                                       Math.max(
                                          (a.getSecond() as java.lang.Number).doubleValue(),
                                          Math.max(
                                             (var184.getSecond() as java.lang.Number).doubleValue(), (var185.getSecond() as java.lang.Number).doubleValue()
                                          )
                                       )
                                    ),
                                    0,
                                    size - 1
                                 )
                                 var y: Int = top
                                 if (top <= bottom) {
                                    while (true) {
                                       var x: Int = var187
                                       if (var187 <= var188) {
                                          while (true) {
                                             if (create$edge(a, var184, x.toDouble() + 0.5, y.toDouble() + 0.5) * var186 >= 0.0
                                                && create$edge(var184, var185, x.toDouble() + 0.5, y.toDouble() + 0.5) * var186 >= 0.0
                                                && create$edge(var185, a, x.toDouble() + 0.5, y.toDouble() + 0.5) * var186 >= 0.0) {
                                                var172[y * size + x] = -1
                                             }

                                             if (x == var188) {
                                                break
                                             }

                                             x++
                                          }
                                       }

                                       if (y == bottom) {
                                          break
                                       }

                                       y++
                                    }
                                 }
                              }
                           }
                        }

                        return VehicleHullRaster.Image(size, var172, var64.size(), var151, var165, var128)
                     }
                  }

                  return null
               }
            }
         }

         return null
      }
   }

   @JvmStatic
   fun `create$belongs`(
      hullName: java.lang.String, excluded: Regex, byName: MutableMap<java.lang.String, JsonObject>, bone: JsonObject, visited: MutableSet<java.lang.String>
   ): Boolean {
      val name: java.lang.String = bone.get("name").getAsString()
      if (!visited.add(name)) {
         return false
      } else if (name == hullName) {
         return true
      } else if (excluded.containsMatchIn(name)) {
         return false
      } else {
         val var10000: JsonElement = bone.get("parent")
         if (var10000 != null) {
            val var10: java.lang.String = var10000.getAsString()
            if (var10 != null) {
               val var11: JsonObject = byName.get(var10) as JsonObject
               if (var11 != null) {
                  return create$belongs(hullName, excluded, byName, var11, visited)
               }
            }
         }

         return false
      }
   }

   @JvmStatic
   fun `create$vector`(array: JsonArray, fallback: Vector3d): Vector3d {
      return if (array != null && array.size() == 3)
         Vector3d(array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble())
         else
         fallback
   }

   @JvmStatic
   fun `create$rotation`(pivot: Vector3d, angles: Vector3d): Matrix4d {
      val var10000: Matrix4d = Matrix4d()
         .translate(pivot as Vector3dc)
         .rotateZYX(Math.toRadians(angles.z), Math.toRadians(angles.y), Math.toRadians(angles.x))
         .translate(-pivot.x, -pivot.y, -pivot.z)
      return var10000
   }

   @JvmStatic
   fun `create$transform`(
      transforms: HashMap<java.lang.String, Matrix4d>,
      byName: MutableMap<java.lang.String, JsonObject>,
      bone: JsonObject,
      visited: MutableSet<java.lang.String>
   ): Matrix4d {
      val name: java.lang.String = bone.get("name").getAsString()
      val parent: Matrix4d = transforms.get(name) as Matrix4d
      if (parent != null) {
         return Matrix4d(parent as Matrix4dc)
      } else if (!visited.add(name)) {
         throw IllegalArgumentException("Cyclic hull bone hierarchy".toString())
      } else {
         var var15: JsonObject
         label22: {
            val var10000: JsonElement = bone.get("parent")
            if (var10000 != null) {
               val var14: java.lang.String = var10000.getAsString()
               if (var14 != null) {
                  var15 = byName.get(var14) as JsonObject
                  break label22
               }
            }

            var15 = null
         }

         val result: Matrix4d = if (var15 == null) Matrix4d() else create$transform(transforms, byName, var15, visited)
         result.mul(
            create$rotation(
               create$vector$default(bone.getAsJsonArray("pivot"), null, 2, null), create$vector$default(bone.getAsJsonArray("rotation"), null, 2, null)
            ) as Matrix4dc
         )
         transforms.put(name, Matrix4d(result as Matrix4dc))
         return result
      }
   }

   @JvmStatic
   fun `create$project`(cx: Double, scale: Double, `$size`: Int, cz: Double, point: Vector3d): Pair<java.lang.Double, java.lang.Double> {
      return Pair((cx - point.x) * scale + (double)`$size` / 2.0, (point.z - cz) * scale + (double)`$size` / 2.0)
   }

   @JvmStatic
   fun `create$edge`(a: Pair<java.lang.Double, java.lang.Double>, b: Pair<java.lang.Double, java.lang.Double>, x: Double, y: Double): Double {
      return ((b.getFirst() as java.lang.Number).doubleValue() - (a.getFirst() as java.lang.Number).doubleValue())
            * (y - (a.getSecond() as java.lang.Number).doubleValue())
         - ((b.getSecond() as java.lang.Number).doubleValue() - (a.getSecond() as java.lang.Number).doubleValue())
            * (x - (a.getFirst() as java.lang.Number).doubleValue())
   }

   public data class Image(size: Int, alpha: ByteArray, polygonCount: Int, centerX: Double, centerZ: Double, span: Double) {
      public final val size: Int
      public final val alpha: ByteArray
      public final val polygonCount: Int
      public final val centerX: Double
      public final val centerZ: Double
      public final val span: Double

      init {
         this.size = size
         this.alpha = alpha
         this.polygonCount = polygonCount
         this.centerX = centerX
         this.centerZ = centerZ
         this.span = span
      }

      public fun hudX(modelX: Double): Double {
         return (this.centerX - modelX) * (this.size - 4) / this.span * 36 / this.size
      }

      public fun hudY(modelZ: Double): Double {
         return (modelZ - this.centerZ) * (this.size - 4) / this.span * 36 / this.size
      }

      public operator fun component1(): Int {
         return this.size
      }

      public operator fun component2(): ByteArray {
         return this.alpha
      }

      public operator fun component3(): Int {
         return this.polygonCount
      }

      public operator fun component4(): Double {
         return this.centerX
      }

      public operator fun component5(): Double {
         return this.centerZ
      }

      public operator fun component6(): Double {
         return this.span
      }

      public fun copy(
         size: Int = this.size,
         alpha: ByteArray = this.alpha,
         polygonCount: Int = this.polygonCount,
         centerX: Double = this.centerX,
         centerZ: Double = this.centerZ,
         span: Double = this.span
      ): com.atsuishio.superbwarfare.client.overlay.VehicleHullRaster.Image {
         return VehicleHullRaster.Image(size, alpha, polygonCount, centerX, centerZ, span)
      }

      public override fun toString(): String {
         return "Image(size=${this.size}, alpha=${Arrays.toString(this.alpha)}, polygonCount=${this.polygonCount}, centerX=${this.centerX}, centerZ=${this.centerZ}, span=${this.span})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((Integer.hashCode(this.size) * 31 + Arrays.hashCode(this.alpha)) * 31 + Integer.hashCode(this.polygonCount)) * 31
                              + java.lang.Double.hashCode(this.centerX)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.centerZ)
               )
               * 31
            + java.lang.Double.hashCode(this.span)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleHullRaster.Image) {
            return false
         } else {
            val var2: VehicleHullRaster.Image = other as VehicleHullRaster.Image
            if (this.size != (other as VehicleHullRaster.Image).size) {
               return false
            } else if (!(this.alpha == var2.alpha)) {
               return false
            } else if (this.polygonCount != var2.polygonCount) {
               return false
            } else if (java.lang.Double.compare(this.centerX, var2.centerX) != 0) {
               return false
            } else if (java.lang.Double.compare(this.centerZ, var2.centerZ) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.span, var2.span) == 0
            }
         }
      }
   }
}
