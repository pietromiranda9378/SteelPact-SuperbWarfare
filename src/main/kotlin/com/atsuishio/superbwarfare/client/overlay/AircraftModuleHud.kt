package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.systems.RenderSystem
import java.io.Closeable
import java.io.InputStream
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.Intrinsics.Kotlin
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager

public object AircraftModuleHud {
   private const val TEX: Int = 256
   private const val SUPER: Int = 3
   private const val RES: Int = 768
   private const val EMPTY: Int = -1
   private final val SKIP: List<String> =
      CollectionsKt.listOf(
         new java.lang.String[]{
            "cockpit", "pilot", "control_stick", "throttle", "suspended", "rotor", "ropeller", "airscrew", "occluder", "wires", "landing_gear", "gear_"
         }
      )
      private final val SECTION: Regex = Regex("^wreck_sec_(.+?)_(\\d+)__")
   private final val FUSELAGE: ResourceLocation = AircraftDamageSections.moduleId("fuselage", 1)
   private final val OUTLINE: Int = -268435456
   private final val cache: LinkedHashMap<String, com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Entry> = LinkedHashMap(16, 0.75F, true)
   private final val NEIGHBOURS: Array<Pair<Int, Int>>

   public fun render(g: GuiGraphics, vehicle: VehicleEntity, width: Int, height: Int) {
      var var10000: AircraftDamageLayout = AircraftDamageSections.layout(vehicle)
      if (var10000 != null) {
         val var60: ResourceLocation = GroundVehicleHullHud.INSTANCE.sourceOf(vehicle)
         if (var60 != null) {
            val raster: java.util.Map = cache
            var fractions: Any = var60.toString()
            var key: Any = raster.get(fractions)
            if (key == null) {
               if (cache.size() >= 8) {
                  val size: java.util.Iterator = cache.entrySet().iterator()
                  var10000 = (AircraftDamageLayout)size.next()
                  val cy: java.util.Map.Entry = var10000 as java.util.Map.Entry
                  val var62: AircraftModuleHud = INSTANCE
                  val var10001: Any = cy.getValue()
                  var62.close(var10001 as AircraftModuleHud.Entry)
                  size.remove()
               }

               val var10002: CompletableFuture = CompletableFuture.supplyAsync(AircraftModuleHud::render$lambda$3$lambda$2, Util.backgroundExecutor())
               val drawn: Any = AircraftModuleHud.Entry(var10002)
               raster.put(fractions, drawn)
               var10000 = (AircraftDamageLayout)drawn
            } else {
               var10000 = (AircraftDamageLayout)key
            }

            val entry: AircraftModuleHud.Entry = var10000 as AircraftModuleHud.Entry
            val var64: AircraftModuleHud.Raster = (var10000 as AircraftModuleHud.Entry).getFuture().getNow(null)
            if (var64 != null) {
               val var29: java.lang.Iterable = var64.getModules()
               val var34: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var29, 10))

               for (Object item$iv$iv : $this$map$iv) {
                  var34.add(INSTANCE.moduleFraction(vehicle, var46 as ResourceLocation))
               }

               fractions = var34 as java.util.List
               key = CollectionsKt.getIndices(var10000.getEngines()) as java.lang.Iterable
               val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault((java.lang.Iterable)key, 10))
               val var47: java.util.Iterator = key.iterator()

               while (var47.hasNext()) {
                  `destination$iv$ivx`.add(
                     AircraftDamageSections.fraction(vehicle, AircraftDamageSections.moduleId("engine", (var47 as IntIterator).nextInt()))
                  )
               }

               val var30: java.util.List = `destination$iv$ivx` as java.util.List
               val var35: java.lang.Iterable = CollectionsKt.plus(fractions as java.util.Collection, `destination$iv$ivx` as java.util.List)
               var var48: Long = 17L

               for (Object element$iv : var35) {
                  var48 = var48 * 31 + (long)((var55 as java.lang.Number).doubleValue() * 32)
               }

               if (entry.getTexture() == null) {
                  val var36: DynamicTexture = DynamicTexture(NativeImage(256, 256, true))
                  var36.setFilter(true, false)
                  entry.setTexture(var36)
                  entry.setLocation(Minecraft.getInstance().textureManager.register("aircraft_module_hud", var36))
               }

               if (entry.getStateKey() != var48) {
                  val var66: DynamicTexture = entry.getTexture()
                  val var67: NativeImage = var66.getPixels()
                  this.paint(var67, var64, (java.util.List<java.lang.Double>)fractions, var10000, var30)
                  val var65: DynamicTexture = entry.getTexture()
                  var65.upload()
                  entry.setStateKey(var48)
               }

               val var37: Int = RangesKt.coerceIn((int)(height.toFloat() * 0.24F), 72, 112)
               val var41: Int = 12 + var37 / 2
               val var45: Int = height - 40 - var37 / 2
               val var49: Int = var37 / 2
               var var53: Int = -(var37 / 2)
               if (-(var37 / 2) <= var49) {
                  while (true) {
                     val var56: Int = Math.sqrt.toInt()((var49 * var49 - var53 * var53).toDouble())
                     g.fill(var41 - var56, var45 + var53, var41 + var56 + 1, var45 + var53 + 1, 1881156409)
                     if (var53 == var49) {
                        break
                     }

                     var53++
                  }
               }

               var53 = (var37 * 0.92F).toInt()
               val var57: Int = var41 - (var37 * 0.92F).toInt() / 2
               val var59: Int = var45 - (var37 * 0.92F).toInt() / 2
               g.flush()
               RenderSystem.enableBlend()
               val var68: ResourceLocation = entry.getLocation()
               g.blit(var68, var57, var59, 0.0F, 0.0F, var53, var53, var53, var53)
               this.drawRudders(g, vehicle, var10000, var41 + var49 + 4, var45, RangesKt.coerceAtLeast((int)(var53.toFloat() * 0.38F), 18))
            }
         }
      }
   }

   private fun moduleFraction(vehicle: VehicleEntity, id: ResourceLocation): Double {
      return if (id == FUSELAGE)
         (if (vehicle.isWreck()) 0.0 else AircraftDamageSections.fuselageFraction(vehicle))
         else
         AircraftDamageSections.fraction(vehicle, id)
   }

   private fun drawRudders(g: GuiGraphics, vehicle: VehicleEntity, layout: AircraftDamageLayout, x: Int, cy: Int, h: Int) {
      val `$this$filter$iv`: java.lang.Iterable = layout.getSurfaces()
      val rudder: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if ((top as AircraftDamageSurface).getKind() == "RUDDER") {
            rudder.add(top)
         }
      }

      val var21: java.util.Iterator = (rudder as java.util.List).iterator()
      var var22: Int = 0

      while (var21.hasNext()) {
         val n: Int = var22++
         val var23: AircraftDamageSurface = var21.next() as AircraftDamageSurface
         val var24: Int = x + n * 7
         val var25: Int = RangesKt.coerceAtLeast(var23.getSections().size(), 1)
         val var26: Int = cy - h / 2
         g.fill(var24 - 1, cy - h / 2 - 1, var24 + 5, cy - h / 2 + h + 1, OUTLINE)

         for (int index = 0; index < count; index++) {
            val var28: Int = var26 + h - var27 * h / var25
            val y0: Int = var26 + h - (var27 + 1) * h / var25
            val fraction: Double = AircraftDamageSections.fraction(vehicle, AircraftDamageSections.moduleId(var23.getId(), var27))
            g.fill(
               var24, y0 + (if (var27 < var25 - 1) 1 else 0), var24 + 4, var28, if (fraction <= 0.0) 1610612736 else this.sectionColour$superbwarfare(fraction)
            )
         }
      }
   }

   private fun close(entry: com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Entry) {
      entry.getFuture().cancel(false)
      val var10000: ResourceLocation = entry.getLocation()
      if (var10000 != null) {
         Minecraft.getInstance().textureManager.release(var10000)
      }
   }

   private fun project(raster: com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster, value: Double, horizontal: Boolean): Double {
      return if (horizontal) 384.0 + (value + raster.getCentreX()) * raster.getScale() else 384.0 - (value - raster.getCentreZ()) * raster.getScale()
   }

   private fun unproject(raster: com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster, pixel: Double, horizontal: Boolean): Double {
      return if (horizontal) -((pixel - 384.0) / raster.getScale() - raster.getCentreX()) else raster.getCentreZ() - (pixel - 384.0) / raster.getScale()
   }

   internal fun sectionColour(fraction: Double): Int {
      val f: Double = RangesKt.coerceIn(fraction, 0.0, 1.0)
      val var10000: Triple = if (f > 0.5)
         this.blend(new int[]{232, 214, 64}, new int[]{196, 206, 214}, (f - 0.5) / 0.5)
         else
         this.blend(new int[]{214, 40, 32}, new int[]{232, 214, 64}, f / 0.5)
      return -536870912 or (var10000.component1() as java.lang.Number).intValue() shl 16 or (var10000.component2() as java.lang.Number).intValue() shl 8 or (var10000.component3() as java.lang.Number)
         .intValue()
   }

   internal fun engineColour(fraction: Double): Int {
      if (fraction <= 0.0) {
         return -16777216
      } else {
         val f: Double = RangesKt.coerceIn(fraction, 0.0, 1.0)
         val var10000: Triple = if (f > 0.5)
            this.blend(new int[]{255, 214, 0}, new int[]{40, 200, 60}, (f - 0.5) / 0.5)
            else
            this.blend(new int[]{200, 16, 16}, new int[]{255, 214, 0}, f / 0.5)
         return -16777216 or (var10000.component1() as java.lang.Number).intValue() shl 16 or (var10000.component2() as java.lang.Number).intValue() shl 8 or (var10000.component3() as java.lang.Number)
            .intValue()
      }
   }

   private fun blend(from: IntArray, to: IntArray, t: Double): Triple<Int, Int, Int> {
      return Triple(
         (int)(from.toDouble()[0] + (to[0] - from[0]).toDouble() * t),
         (int)(from.toDouble()[1] + (to[1] - from[1]).toDouble() * t),
         (int)(from.toDouble()[2] + (to[2] - from[2]).toDouble() * t)
      )
   }

   private fun abgr(argb: Int): Int {
      return argb and -16711936 or argb shr 16 and 255 or (argb and 255) shl 16
   }

   private fun paint(
      image: NativeImage,
      raster: com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster,
      fractions: List<Double>,
      layout: AircraftDamageLayout,
      engines: List<Double>
   ) {
      var colours: Int = 0

      var full: IntArray
      for (full = new int[589824]; colours < 589824; colours++) {
         val a: Int = raster.getLabels()[colours]
         full[colours] = if (a != -1 && !((fractions.get(a) as java.lang.Number).doubleValue() <= 0.0)) a else -1
      }

      val live: IntArray = full
      var var34: Int = 0
      val ty: Int = fractions.size()

      val tx: IntArray
      for (tx = new int[ty]; var34 < ty; var34++) {
         tx[var34] = INSTANCE.sectionColour$superbwarfare((fractions.get(var34) as java.lang.Number).doubleValue())
      }

      val var33: IntArray = tx
      full = new int[589824]

      for (int y = 0; y < 768; y++) {
         for (int x = 0; x < 768; x++) {
            full[var36 * 768 + var39] = if (live[var36 * 768 + var39] == -1)
               0
               else
               (if (this.edge(live, var39, var36, live[var36 * 768 + var39])) OUTLINE else var33[live[var36 * 768 + var39]])
         }
      }

      val var37: java.util.Iterator = layout.getEngines().iterator()
      var var40: Int = 0

      while (var37.hasNext()) {
         val var43: Int = var40++
         val var45: AircraftDamageEngine = var37.next() as AircraftDamageEngine
         val g: Double = this.project(raster, -var45.getMaximum().x, true)
         val argb: Double = this.project(raster, -var45.getMinimum().x, true)
         val c: Double = this.project(raster, var45.getMaximum().z, false)
         val y1: Double = this.project(raster, var45.getMinimum().z, false)
         val l: Int = Math.min(g, argb).toInt()
         val r: Int = Math.max(Math.max(g, argb).toInt(), l + 6)
         val t: Int = Math.min(c, y1).toInt()
         val b: Int = Math.max(Math.max(c, y1).toInt(), t + 9)
         var var10000: AircraftModuleHud = this
         val var10001: Any
         if (0 <= var43 && var43 < engines.size()) {
            var10001 = engines.get(var43)
         } else {
            var10001 = 1.0
            var10000 = this
         }

         val colour: Int = var10000.engineColour$superbwarfare((var10001 as java.lang.Number).doubleValue())
         var y: Int = Math.max(0, t - 3)

         for (int it = Math.min(768, b + 3); y < it; y++) {
            var var51: Int = Math.max(0, l - 3)

            for (int var29 = Math.min(768, r + 3); x < var29; x++) {
               full[y * 768 + var51] = if (var51 >= l && var51 < r && y >= t && y < b) colour else OUTLINE
            }
         }
      }

      for (int tyx = 0; tyx < 256; tyx++) {
         for (int txx = 0; txx < 256; txx++) {
            var var44: Int = 0
            var var46: Int = 0
            var var47: Int = 0
            var b: Int = 0

            for (int sy = 0; sy < 3; sy++) {
               for (int sx = 0; sx < 3; sx++) {
                  val var50: Int = full[(tyx * 3 + var48) * 768 + txx * 3 + sx]
                  val alpha: Int = full[(tyx * 3 + var48) * 768 + txx * 3 + sx] ushr 24
                  var44 += full[(tyx * 3 + var48) * 768 + txx * 3 + sx] ushr 24
                  var46 += (var50 shr 16 and 255) * (full[(tyx * 3 + var48) * 768 + txx * 3 + sx] ushr 24)
                  var47 += (var50 shr 8 and 255) * alpha
                  b += (var50 and 255) * alpha
               }
            }

            image.setPixelRGBA(txx, tyx, this.abgr(if (var44 == 0) 0 else var44 / 9 shl 24 or var46 / var44 shl 16 or var47 / var44 shl 8 or b / var44))
         }
      }
   }

   private fun edge(labels: IntArray, x: Int, y: Int, label: Int): Boolean {
      val var5: Array<Pair> = NEIGHBOURS
      var var6: Int = 0
      val var7: Int = NEIGHBOURS.length

      while (var6 < var7) {
         val dx: Int = (var5[var6].component1() as java.lang.Number).intValue()
         val dy: Int = (var5[var6].component2() as java.lang.Number).intValue()
         val nx: Int = x + dx
         val ny: Int = y + dy
         if (0 <= nx && nx < 768 && 0 <= y + dy && y + dy < 768) {
            if (labels[ny * 768 + nx] != -1 && (Math.abs(dx) + Math.abs(dy) != 1 || labels[ny * 768 + nx] == label)) {
               var6++
               continue
            }

            return true
         }

         return true
      }

      return false
   }

   internal fun cuts(surface: AircraftDamageSurface): com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Cuts? {
      val boxes: java.util.List = surface.getSections()
      if (boxes.size() < 2) {
         return null
      } else {
         label145: {
            val var3: java.lang.String = surface.getKind()
            switch (var3.hashCode()) {
               case 2567248:
                  if (var3.equals("TAIL")) {
                     var var19: Int = 0
                     val var21: Int = boxes.size() - 1

                     val var25: DoubleArray
                     for (var25 = new double[var21]; var19 < var21; var19++) {
                        var25[var19] = ((boxes.get(var19) as AircraftTerrainBox).getMinimum().z + (boxes.get(var19 + 1) as AircraftTerrainBox).getMaximum().z)
                           / 2.0
                     }

                     val var20: java.lang.Iterable = CollectionsKt.zipWithNext(ArraysKt.toList(var25))
                     var var34: Boolean
                     if (var20 is java.util.Collection && (var20 as java.util.Collection).isEmpty()) {
                        var34 = false
                     } else {
                        label125: {
                           for (Object element$iv : $this$any$iv) {
                              if (((var27 as Pair).component2() as java.lang.Number).doubleValue()
                                 >= ((var27 as Pair).component1() as java.lang.Number).doubleValue()) {
                                 var34 = true
                                 break label125
                              }
                           }

                           var34 = false
                        }
                     }

                     if (var34) {
                        return null
                     }

                     return AircraftModuleHud.Cuts(2, java.lang.Double.POSITIVE_INFINITY, var25, true)
                  }

                  return null
               case 2664459:
                  if (!var3.equals("WING")) {
                     return null
                  }
                  break
               case 782485742:
                  if (!var3.equals("ELEVATOR")) {
                     return null
                  }
                  break
               default:
                  return null
            }

            var `$this$any$iv`: Int = 0
            val `$i$f$any`: Int = boxes.size() - 1

            val spacing: DoubleArray
            for (spacing = new double[$i$f$any]; $this$any$iv < $i$f$any; $this$any$iv++) {
               spacing[`$this$any$iv`] = (cuts$outer(boxes, `$this$any$iv`) + cuts$inner(boxes, `$this$any$iv` + 1)) / 2.0
            }

            val var18: Double = cuts$outer(boxes, CollectionsKt.getLastIndex(boxes))
            val `$this$any$ivx`: java.lang.Iterable = CollectionsKt.zipWithNext(ArraysKt.toList(spacing))
            var var10000: Boolean
            if (`$this$any$ivx` is java.util.Collection && (`$this$any$ivx` as java.util.Collection).isEmpty()) {
               var10000 = false
            } else {
               val root: java.util.Iterator = `$this$any$ivx`.iterator()

               while (true) {
                  if (root.hasNext()) {
                     val a: Pair = root.next() as Pair
                     if (!((a.component2() as java.lang.Number).doubleValue() <= (a.component1() as java.lang.Number).doubleValue())) {
                        continue
                     }

                     var10000 = true
                     break
                  }

                  var10000 = false
                  break
               }
            }

            return if (var10000 || var18 <= ArraysKt.last(spacing))
               null
               else
               AircraftModuleHud.Cuts(
                  0,
                  if (surface.getKind() == "WING")
                     ArraysKt.first(spacing) - (var18 - ArraysKt.first(spacing)) / (boxes.size() - 1)
                     else
                     java.lang.Double.NEGATIVE_INFINITY,
                  spacing,
                  false
               )
         }
      }
   }

   private fun build(file: JsonObject, layout: AircraftDamageLayout): com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster {
      var var10000: JsonArray = file.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")
      var modules: java.lang.Iterable = var10000 as java.lang.Iterable
      val bone: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10000 as java.lang.Iterable, 10))

      for (Object item$iv$iv : $this$map$iv) {
         bone.add((minZ as JsonElement).getAsJsonObject())
      }

      modules = bone as java.util.List
      val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(bone as java.util.List, 10)), 16)
      )

      for (Object element$iv$iv : $this$map$iv) {
         `destination$iv$ivx`.put((var73 as JsonObject).get("name").getAsString(), var73)
      }

      val bones: java.util.Map = `destination$iv$ivx`
      val var57: ArrayList = ArrayList()
      val var59: ArrayList = ArrayList()

      for (JsonObject bonex : destination$iv$ivx.values()) {
         var var65: java.lang.String = ""
         var var68: JsonObject = bonex

         while (at != null) {
            label151: {
               var65 = "$var65${var68.get("name").getAsString()} "
               val var126: JsonElement = var68.get("parent")
               if (var126 != null) {
                  val var127: java.lang.String = var126.getAsString()
                  if (var127 != null) {
                     var128 = bones.get(var127) as JsonObject
                     break label151
                  }
               }

               var128 = null
            }

            var68 = var128
         }

         val var70: java.lang.Iterable = SKIP
         var var129: Boolean
         if (SKIP is java.util.Collection && SKIP.isEmpty()) {
            var129 = false
         } else {
            val var77: java.util.Iterator = var70.iterator()

            while (true) {
               if (!var77.hasNext()) {
                  var129 = false
                  break
               }

               if (StringsKt.contains$default(var65, var77.next() as java.lang.String, false, 2, null)) {
                  var129 = true
                  break
               }
            }
         }

         if (!var129) {
            val var130: JsonObject = bonex.getAsJsonObject("poly_mesh")
            if (var130 != null) {
               label211: {
                  val var75: java.lang.String = bonex.get("name").getAsString()
                  val var131: Regex = SECTION
                  val var82: MatchResult = Regex.find$default(var131, var75, 0, 2, null)
                  if (var82 != null) {
                     val var85: ResourceLocation = AircraftDamageSections.moduleId(
                        var82.getGroupValues().get(1) as java.lang.String, Integer.parseInt(var82.getGroupValues().get(2) as java.lang.String)
                     )
                     if (var85 != null) {
                        val var132: java.lang.String = var85.getPath()
                        val var89: ResourceLocation = if (!StringsKt.startsWith$default(var132, "sec_fuselage_", false, 2, null)) var85 else null
                        if (var89 != null) {
                           var133 = var89
                           break label211
                        }
                     }
                  }

                  var133 = FUSELAGE
               }

               val var83: Int = build$label(var57, var133)
               val var86: JsonArray = var130.getAsJsonArray("positions")
               val var134: java.util.Iterator = var130.getAsJsonArray("polys").iterator()
               val var90: java.util.Iterator = var134

               while (var90.hasNext()) {
                  var10000 = (var90.next() as JsonElement).getAsJsonArray()
                  val `$this$map$ivx`: java.lang.Iterable = var10000 as java.lang.Iterable
                  var `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10000 as java.lang.Iterable, 10))

                  for (Object item$iv$iv : $this$map$ivx) {
                     `destination$iv$ivxx`.add(var86.get((`item$iv$iv` as JsonElement).getAsJsonArray().get(0).getAsInt()).getAsJsonArray())
                  }

                  val var94: java.util.List = `destination$iv$ivxx` as java.util.List
                  var var98: Int = 1

                  for (int var102 = corners.size() - 1; i < var102; i++) {
                     val py: java.util.List = CollectionsKt.listOf(
                        new JsonArray[]{(JsonArray)var94.get(0), (JsonArray)var94.get(var98), (JsonArray)var94.get(var98 + 1)}
                     )
                     `destination$iv$ivxx` = var59
                     var var112: Int = 0

                     var var116: DoubleArray
                     for (var116 = new double[3]; var112 < 3; var112++) {
                        var116[var112] = (py.get(var112) as JsonArray).get(0).getAsDouble() / 16
                     }

                     var112 = 0

                     for (var116 = new double[3]; var112 < 3; var112++) {
                        var116[var112] = -(py.get(var112) as JsonArray).get(2).getAsDouble() / 16
                     }

                     val var114: java.lang.Iterable = py
                     var var118: Double = 0.0

                     for (Object var123 : var114) {
                        var118 += (var123 as JsonArray).get(1).getAsDouble()
                     }

                     `destination$iv$ivxx`.add(Tri(var116, var116, var118 / 48.toDouble(), var83))
                  }
               }
            }
         }
      }

      var var61: Double = java.lang.Double.POSITIVE_INFINITY
      var var66: Double = java.lang.Double.NEGATIVE_INFINITY
      var var72: Double = java.lang.Double.POSITIVE_INFINITY
      var var79: Double = java.lang.Double.NEGATIVE_INFINITY
      val var137: java.util.Iterator = var59.iterator()
      val var87: java.util.Iterator = var137

      while (var87.hasNext()) {
         var10000 = (JsonArray)var87.next()
         val var91: Tri = var10000 as Tri

         for (int i = 0; i < 3; i++) {
            var61 = Math.min(var61, var91.getXs()[var92])
            var66 = Math.max(var66, var91.getXs()[var92])
            var72 = Math.min(var72, var91.getZs()[var92])
            var79 = Math.max(var79, var91.getZs()[var92])
         }
      }

      val var88: Double = 750 / Math.max(var66 - var61, Math.max(var79 - var72, 0.001))
      var var95: Int = 0

      val var99: IntArray
      for (var99 = new int[589824]; var95 < 589824; var95++) {
         var99[var95] = -1
      }

      val var93: AircraftModuleHud.Raster = AircraftModuleHud.Raster(var99, var57, (var61 + var66) / 2, (var72 + var79) / 2, var88)

      for (Tri t : CollectionsKt.sortedWith(tris, new AircraftModuleHud$build$$inlined$sortedBy$1())) {
         var var105: Int = 0

         val var109: DoubleArray
         for (var109 = new double[3]; var105 < 3; var105++) {
            var109[var105] = INSTANCE.project(var93, -var101.getXs()[var105], true)
         }

         val var104: DoubleArray = var109
         var var110: Int = 0

         val var115: DoubleArray
         for (var115 = new double[3]; var110 < 3; var110++) {
            var115[var110] = INSTANCE.project(var93, var101.getZs()[var110], false)
         }

         val var106: DoubleArray = var115
         val var111: Double = (var109[1] - var109[0]) * (var115[2] - var115[0]) - (var109[2] - var109[0]) * (var115[1] - var115[0])
         if (!(Math.abs((var109[1] - var109[0]) * (var115[2] - var115[0]) - (var109[2] - var109[0]) * (var115[1] - var115[0])) < 1.0E-9)) {
            var var119: Int = Math.max(0, ArraysKt.minOrThrow(var115).toInt())
            val var120: Int = Math.min(767, ArraysKt.maxOrThrow(var115).toInt())
            if (var119 <= var120) {
               while (true) {
                  var var122: Int = Math.max(0, ArraysKt.minOrThrow(var104).toInt())
                  val var124: Int = Math.min(767, ArraysKt.maxOrThrow(var104).toInt())
                  if (var122 <= var124) {
                     while (true) {
                        if (((var104[1] - (var122 + 0.5)) * (var106[2] - (var119 + 0.5)) - (var104[2] - (var122 + 0.5)) * (var106[1] - (var119 + 0.5)))
                                 / var111
                              >= 0.0
                           && ((var104[2] - (var122 + 0.5)) * (var106[0] - (var119 + 0.5)) - (var104[0] - (var122 + 0.5)) * (var106[2] - (var119 + 0.5)))
                                 / var111
                              >= 0.0
                           && ((var104[1] - (var122 + 0.5)) * (var106[2] - (var119 + 0.5)) - (var104[2] - (var122 + 0.5)) * (var106[1] - (var119 + 0.5)))
                                    / var111
                                 + ((var104[2] - (var122 + 0.5)) * (var106[0] - (var119 + 0.5)) - (var104[0] - (var122 + 0.5)) * (var106[2] - (var119 + 0.5)))
                                    / var111
                              <= 1.0) {
                           var93.getLabels()[var119 * 768 + var122] = var101.getLabel()
                        }

                        if (var122 == var124) {
                           break
                        }

                        var122++
                     }
                  }

                  if (var119 == var120) {
                     break
                  }

                  var119++
               }
            }
         }
      }

      this.straighten(var93, layout, (Function1<ResourceLocation, Integer>(var57) {
         {
            super(1, Kotlin::class.java, "label", "build$label(Ljava/util/ArrayList;Lnet/minecraft/resources/ResourceLocation;)I", 0)
            this.$modules = `$modules`
         }

         public final Integer invoke(ResourceLocation p0) {
            return AircraftModuleHud.access$build$label(this.$modules, p0)
         }
      }) as (ResourceLocation?) -> Int)
      return var93
   }

   private fun straighten(
      raster: com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster,
      layout: AircraftDamageLayout,
      label: (ResourceLocation) -> Int
   ) {
      val fuselage: Int = (label.invoke(FUSELAGE) as java.lang.Number).intValue()

      for (AircraftDamageSurface surface : layout.getSurfaces()) {
         val var10000: AircraftModuleHud.Cuts = this.cuts$superbwarfare(surface)
         if (var10000 != null) {
            val cuts: AircraftModuleHud.Cuts = var10000
            var relabel: java.lang.Iterable = CollectionsKt.getIndices(surface.getSections()) as java.lang.Iterable
            var at: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(relabel, 10))
            val `$i$f$mapTo`: java.util.Iterator = relabel.iterator()

            while ($i$f$mapTo.hasNext()) {
               at.add(raster.getModules().indexOf(AircraftDamageSections.moduleId(surface.getId(), (`$i$f$mapTo` as IntIterator).nextInt())))
            }

            relabel = at as java.util.List
            at = ArrayList()

            for (Object element$iv$iv : $this$map$iv) {
               if ((var33 as java.lang.Number).intValue() >= 0) {
                  at.add(var33)
               }
            }

            val own: java.util.Set = CollectionsKt.toSet(at as java.util.List)
            if (!own.isEmpty()) {
               val `$this$map$ivx`: java.lang.Iterable = CollectionsKt.getIndices(surface.getSections()) as java.lang.Iterable
               val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$ivx`, 10))
               val var34: java.util.Iterator = `$this$map$ivx`.iterator()

               while (var34.hasNext()) {
                  `destination$iv$ivx`.add(
                     (label.invoke(AircraftDamageSections.moduleId(surface.getId(), (var34 as IntIterator).nextInt())) as java.lang.Number).intValue()
                  )
               }

               val var21: java.util.List = `destination$iv$ivx` as java.util.List

               for (int y = 0; y < 768; y++) {
                  for (int x = 0; x < 768; x++) {
                     val var27: Int = var24 * 768 + var25
                     if (own.contains(raster.getLabels()[var24 * 768 + var25])) {
                        val var30: Double = if (cuts.getAxis() == 0)
                           Math.abs(this.unproject(raster, var25.toDouble() + 0.5, true))
                           else
                           this.unproject(raster, var24.toDouble() + 0.5, false)
                        raster.getLabels()[var27] = if (!cuts.inside(var30))
                           fuselage
                           else
                           (var21.get(RangesKt.coerceAtMost(cuts.section(var30), CollectionsKt.getLastIndex(var21))) as java.lang.Number).intValue()
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   fun `render$lambda$3$lambda$2`(`$resources`: ResourceManager, `$source`: ResourceLocation, `$layout`: AircraftDamageLayout): AircraftModuleHud.Raster {
      label27: {
         var var3: Closeable
         try {
            var3 = (`$resources`.getResource(`$source`).orElseThrow() as Resource).open()
            var failure: java.lang.Throwable = null

            try {
               try {
                  val it: InputStream = var3 as InputStream
                  val var10000: AircraftModuleHud = INSTANCE
                  val var10001: ByteArray = it.readAllBytes()
                  val var16: JsonObject = JsonParser.parseString(new java.lang.String(var10001, Charsets.UTF_8)).getAsJsonObject()
                  val var15: AircraftModuleHud.Raster = var10000.build(var16, `$layout`)
               } catch (var9: java.lang.Throwable) {
                  failure = var9
                  throw var9
               }
            } catch (var10: java.lang.Throwable) {
               CloseableKt.closeFinally(var3, failure)
            }

            CloseableKt.closeFinally(var3, null)
         } catch (var11: Exception) {
            Mod.LOGGER.warn("Cannot build aircraft module HUD for {}", `$source`, var11)
            var3 = null
         }

         return var3
      }
   }

   @JvmStatic
   fun `cuts$inner`(boxes: MutableList<AircraftTerrainBox>, i: Int): Double {
      val it: AircraftTerrainBox = boxes.get(i) as AircraftTerrainBox
      return if (it.getMinimum().x * it.getMaximum().x <= 0.0) 0.0 else Math.min(Math.abs(it.getMinimum().x), Math.abs(it.getMaximum().x))
   }

   @JvmStatic
   fun `cuts$outer`(boxes: MutableList<AircraftTerrainBox>, i: Int): Double {
      val it: AircraftTerrainBox = boxes.get(i) as AircraftTerrainBox
      return Math.max(Math.abs(it.getMinimum().x), Math.abs(it.getMaximum().x))
   }

   @JvmStatic
   fun `build$label`(modules: ArrayList<ResourceLocation>, id: ResourceLocation): Int {
      var var2: Int = modules.indexOf(id)
      var it: Int = var2.intValue()
      val var10000: Int = if (it >= 0) var2 else null
      val var8: Int
      if ((if (it >= 0) var2 else null) != null) {
         var8 = var10000
      } else {
         var2 = modules.size()
         it = var2.intValue()
         modules.add(id)
         var8 = var2.intValue()
      }

      return var8
   }

   internal class Cuts(axis: Int, root: Double, dividers: DoubleArray, descending: Boolean) {
      public final val axis: Int
      public final val root: Double
      public final val dividers: DoubleArray
      public final val descending: Boolean

      init {
         this.axis = axis
         this.root = root
         this.dividers = dividers
         this.descending = descending
      }

      public fun section(value: Double): Int {
         var index: Int = 0

         for (double d : this.dividers) {
            if (if (this.descending) value < d else value > d) {
               index++
            }
         }

         return index
      }

      public fun inside(value: Double): Boolean {
         return if (this.descending) value <= this.root else value >= this.root
      }
   }

   private class Entry(future: CompletableFuture<com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster?>) {
      public final val future: CompletableFuture<com.atsuishio.superbwarfare.client.overlay.AircraftModuleHud.Raster?>

      public final var texture: DynamicTexture?
         internal set

      public final var location: ResourceLocation?
         internal set

      public final var stateKey: Long
         internal set

      init {
         this.future = future
         this.stateKey = java.lang.Long.MIN_VALUE
      }
   }

   private class Raster(labels: IntArray, modules: List<ResourceLocation>, centreX: Double, centreZ: Double, scale: Double) {
      public final val labels: IntArray
      public final val modules: List<ResourceLocation>
      public final val centreX: Double
      public final val centreZ: Double
      public final val scale: Double

      init {
         this.labels = labels
         this.modules = modules
         this.centreX = centreX
         this.centreZ = centreZ
         this.scale = scale
      }
   }
}
