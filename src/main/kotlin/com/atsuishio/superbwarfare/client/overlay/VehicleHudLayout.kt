package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.Closeable
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Reader
import java.nio.charset.StandardCharsets
import java.util.ArrayList
import java.util.Collections
import java.util.LinkedHashMap
import java.util.Optional
import java.util.Map.Entry
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object VehicleHudLayout : SimplePreparableReloadListener<JsonElement> {
   public const val EDITABLE_LAYOUT_PATH: String = "assets/superbwarfare/hud/vehicle_ground_layout.json"
   private const val RESOURCE_PATH: String = "hud/vehicle_ground_layout.json"
   private const val SCHEMA: Int = 1
   private const val DEFAULT_MIN_TEXT_SCALE: Float = 0.72F
   private const val DEFAULT_SAFE_PADDING: Float = 0.025F
   public const val INFO_PANEL_TOP_INSET_LINES: Float = 1.15F
   public const val INFO_PANEL_LINE_SPACING: Float = 1.1F
   private final val layoutResource: ResourceLocation = ResourceLocation("superbwarfare", "hud/vehicle_ground_layout.json")
   private final val requiredZones: List<String> =
      CollectionsKt.listOf(
         new java.lang.String[]{
            "upper_left", "upper_center", "upper_right", "middle_left", "middle_center", "middle_right", "lower_left", "lower_center", "lower_right"
         }
      )
      private final val requiredElements: List<String> =
      CollectionsKt.listOf(
         new java.lang.String[]{
            "info1", "info2", "module_status", "orientation", "speed", "ammo", "reload", "selection", "zero", "selected_ammo", "zoom", "decoy"
         }
      )
      private final val defaultSnapshot: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot =
      VehicleHudLayout.Snapshot(INSTANCE.defaultZones(), INSTANCE.defaultAssignments())
      private final var currentSnapshot: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot = defaultSnapshot
   private final var scaledCache: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledLayout?
   private final var invalidDiagnosticEmitted: Boolean

   protected open fun prepare(resourceManager: ResourceManager, profiler: ProfilerFiller): JsonElement {
      label44: {
         var resource: Any
         try {
            val var27: Optional = resourceManager.getResource(layoutResource)
            val var10000: Any
            if (var27.isEmpty()) {
               var10000 = JsonNull.INSTANCE as JsonElement
            } else {
               val var4: Closeable = (var27.get() as Resource).open()
               var var5: java.lang.Throwable = null

               try {
                  try {
                     val var8: Closeable = InputStreamReader(var4 as InputStream, StandardCharsets.UTF_8)
                     var var9: java.lang.Throwable = null

                     try {
                        try {
                           val var28: JsonElement = JsonParser.parseReader(var8 as Reader)
                        } catch (var12: java.lang.Throwable) {
                           var9 = var12
                           throw var12
                        }
                     } catch (var13: java.lang.Throwable) {
                        CloseableKt.closeFinally(var8, var9)
                     }

                     CloseableKt.closeFinally(var8, null)
                  } catch (var14: java.lang.Throwable) {
                     var5 = var14
                     throw var14
                  }
               } catch (var15: java.lang.Throwable) {
                  CloseableKt.closeFinally(var4, var5)
               }

               var10000 = var4
               CloseableKt.closeFinally(var4, null)
            }

            resource = var10000
         } catch (var16: Exception) {
            resource = JsonNull.INSTANCE as JsonElement
         }

         return (JsonElement)resource
      }
   }

   protected open fun apply(prepared: JsonElement, resourceManager: ResourceManager, profiler: ProfilerFiller) {
      val next: VehicleHudLayout.Snapshot = this.parse(prepared)
      synchronized (this) {
         var var10000: VehicleHudLayout.Snapshot = next
         if (next == null) {
            INSTANCE.emitInvalidDiagnostic()
            var10000 = defaultSnapshot
         }

         currentSnapshot = var10000
         scaledCache = null
         if (next != null) {
            invalidDiagnosticEmitted = false
         }
      }
   }

   @SubscribeEvent
   public fun registerReloadListener(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener(this as PreparableReloadListener)
   }

   @JvmStatic
   public fun snapshot(): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot {
      return currentSnapshot
   }

   @JvmStatic
   public fun scaled(width: Int, height: Int, lineHeight: Int): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledLayout {
      val snapshot: VehicleHudLayout.Snapshot = currentSnapshot
      if (scaledCache != null
         && scaledCache.snapshot === currentSnapshot
         && scaledCache.width == width
         && scaledCache.height == height
         && scaledCache.lineHeight == lineHeight) {
         return scaledCache
      } else {
         label71: {
            val var5: VehicleHudLayout = INSTANCE
            synchronized (INSTANCE){} // $VF: monitorenter 

            label40: {
               try {
                  if (scaledCache != null
                     && scaledCache.snapshot === snapshot
                     && scaledCache.width == width
                     && scaledCache.height == height
                     && scaledCache.lineHeight == lineHeight) {
                     break label40
                  }

                  scaledCache = VehicleHudLayout.ScaledLayout(snapshot, width, height, lineHeight)
               } catch (var13: java.lang.Throwable) {
                  // $VF: monitorexit
               }

               // $VF: monitorexit
            }

            // $VF: monitorexit
         }
      }
   }

   @JvmStatic
   public fun scaled(width: Int, height: Int): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledLayout {
      return scaled(width, height, Minecraft.getInstance().font.lineHeight)
   }

   private fun parse(root: JsonElement?): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot? {
      try {
         if (root != null) {
            var var10000: JsonElement = if (root.isJsonObject()) root else null
            if (var10000 != null) {
               val var66: JsonObject = var10000.getAsJsonObject()
               if (var66 != null) {
                  if (!(this.number(var66, "schema") == 1.0)) {
                     return null
                  }

                  var10000 = var66.get("zones")
                  if (var10000 != null) {
                     var10000 = if (var10000.isJsonArray()) var10000 else null
                     if (var10000 != null) {
                        val var69: JsonArray = var10000.getAsJsonArray()
                        if (var69 != null) {
                           val zones: LinkedHashMap = LinkedHashMap(requiredZones.size())
                           val var70: java.util.Iterator = var69.iterator()
                           val zoneValues: java.util.Iterator = var70

                           while (zoneValues.hasNext()) {
                              val var25: JsonElement = zoneValues.next() as JsonElement
                              var10000 = if (var25.isJsonObject()) var25 else null
                              if (var10000 != null) {
                                 val var72: JsonObject = var10000.getAsJsonObject()
                                 if (var72 != null) {
                                    var10000 = var72.get("id")
                                    if (var10000 != null) {
                                       var10000 = if (var10000.isJsonPrimitive() && var10000.getAsJsonPrimitive().isString()) var10000 else null
                                       if (var10000 != null) {
                                          val var75: java.lang.String = var10000.getAsString()
                                          if (var75 != null) {
                                             if (!requiredZones.contains(var75) || zones.containsKey(var75)) {
                                                return null
                                             }

                                             val var76: java.lang.Double = this.number(var72, "x")
                                             if (var76 == null) {
                                                return null
                                             }

                                             val `$i$f$map`: Float = var76.doubleValue().toFloat()
                                             val var77: java.lang.Double = this.number(var72, "y")
                                             if (var77 == null) {
                                                return null
                                             }

                                             val `$this$mapTo$iv$iv`: Float = var77.doubleValue().toFloat()
                                             val var78: java.lang.Double = this.number(var72, "width")
                                             if (var78 == null) {
                                                return null
                                             }

                                             val var54: Float = var78.doubleValue().toFloat()
                                             val var79: java.lang.Double = this.number(var72, "height")
                                             if (var79 == null) {
                                                return null
                                             }

                                             val `$i$f$mapTo`: Float = var79.doubleValue().toFloat()
                                             val var80: java.lang.Double = this.number(var72, "safePadding")
                                             if (var80 == null) {
                                                return null
                                             }

                                             val var60: Float = var80.doubleValue().toFloat()
                                             val var82: Float
                                             if (var72.has("minTextScale")) {
                                                val var81: java.lang.Double = this.number(var72, "minTextScale")
                                                if (var81 == null) {
                                                   return null
                                                }

                                                var82 = var81.doubleValue().toFloat()
                                             } else {
                                                var82 = 0.72F
                                             }

                                             val it: VehicleHudLayout.ZoneSpec = VehicleHudLayout.ZoneSpec(
                                                var75, `$i$f$map`, `$this$mapTo$iv$iv`, var54, `$i$f$mapTo`, var60, var82
                                             )
                                             if (!it.isValid()) {
                                                return null
                                             }

                                             zones.put(var75, it)
                                             continue
                                          }
                                       }
                                    }

                                    return null
                                 }
                              }

                              return null
                           }

                           if (!(zones.keySet() == CollectionsKt.toSet(requiredZones))) {
                              return null
                           }

                           val var83: java.util.Collection = zones.values()
                           val var20: java.lang.Iterable = var83
                           var var84: Boolean
                           if ((var83 as java.util.Collection).isEmpty()) {
                              var84 = false
                           } else {
                              val var31: java.util.Iterator = var20.iterator()

                              while (true) {
                                 if (!var31.hasNext()) {
                                    var84 = false
                                    break
                                 }

                                 val var43: VehicleHudLayout.ZoneSpec = var31.next() as VehicleHudLayout.ZoneSpec
                                 if (var43.x + var43.width > 1.0F || var43.y + var43.height > 1.0F) {
                                    var84 = true
                                    break
                                 }
                              }
                           }

                           if (var84) {
                              return null
                           }

                           val var85: java.util.Collection = zones.values()
                           val `$this$any$ivx`: java.lang.Iterable = var85
                           var var86: Boolean
                           if ((var85 as java.util.Collection).isEmpty()) {
                              var86 = false
                           } else {
                              val var32: java.util.Iterator = `$this$any$ivx`.iterator()

                              while (true) {
                                 if (!var32.hasNext()) {
                                    var86 = false
                                    break
                                 }

                                 val var44: VehicleHudLayout.ZoneSpec = var32.next() as VehicleHudLayout.ZoneSpec
                                 if (var44.x + var44.safePadding < 0.0F
                                    || var44.y + var44.safePadding < 0.0F
                                    || var44.x + var44.width - var44.safePadding > 1.0F
                                    || var44.y + var44.height - var44.safePadding > 1.0F) {
                                    var86 = true
                                    break
                                 }
                              }
                           }

                           if (var86) {
                              return null
                           }

                           val var87: java.util.Collection = zones.values()
                           val `$this$any$ivxx`: java.lang.Iterable = var87
                           var var88: Boolean
                           if ((var87 as java.util.Collection).isEmpty()) {
                              var88 = false
                           } else {
                              val var33: java.util.Iterator = `$this$any$ivxx`.iterator()

                              while (true) {
                                 if (!var33.hasNext()) {
                                    var88 = false
                                    break
                                 }

                                 val var45: VehicleHudLayout.ZoneSpec = var33.next() as VehicleHudLayout.ZoneSpec
                                 if (var45.getContentWidth() <= 0.0F || var45.getContentHeight() <= 0.0F) {
                                    var88 = true
                                    break
                                 }
                              }
                           }

                           if (var88) {
                              return null
                           }

                           val var89: java.util.Collection = zones.values()
                           val var23: java.util.List = CollectionsKt.toList(var89)
                           var var29: Int = 0

                           for (int var34 = zoneValues.size(); i < var34; i++) {
                              var var40: Int = var29 + 1

                              for (int var46 = zoneValues.size(); j < var46; j++) {
                                 val var90: VehicleHudLayout.ZoneSpec = var23.get(var29) as VehicleHudLayout.ZoneSpec
                                 val var10001: Any = var23.get(var40)
                                 if (var90.overlaps(var10001 as VehicleHudLayout.ZoneSpec)) {
                                    return null
                                 }
                              }
                           }

                           var10000 = var66.get("elements")
                           if (var10000 != null) {
                              var10000 = if (var10000.isJsonObject()) var10000 else null
                              if (var10000 != null) {
                                 val var93: JsonObject = var10000.getAsJsonObject()
                                 if (var93 != null) {
                                    val var30: JsonObject = var93
                                    val var35: LinkedHashMap = LinkedHashMap(requiredElements.size())

                                    for (java.lang.String element : requiredElements) {
                                       val var56: JsonElement = var30.get(var48)
                                       if (var56 != null) {
                                          val var58: JsonElement = if (var56.isJsonPrimitive() && var56.getAsJsonPrimitive().isString()) var56 else null
                                          if (var58 != null) {
                                             val var61: java.lang.String = var58.getAsString()
                                             if (var61 != null) {
                                                if (!zones.containsKey(var61)) {
                                                   return null
                                                }

                                                var35.put(var48, var61)
                                                continue
                                             }
                                          }
                                       }

                                       return null
                                    }

                                    val var94: java.util.Set = var30.entrySet()
                                    val var42: java.lang.Iterable = var94
                                    val var57: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var94, 10))

                                    for (Object item$iv$iv : $this$map$iv) {
                                       var57.add((var63 as Entry).getKey() as java.lang.String)
                                    }

                                    if (!(CollectionsKt.toSet(var57 as java.util.List) == CollectionsKt.toSet(requiredElements))) {
                                       return null
                                    }

                                    return VehicleHudLayout.Snapshot(MapsKt.toMap(zones), MapsKt.toMap(var35))
                                 }
                              }
                           }

                           return null
                        }
                     }
                  }

                  return null
               }
            }
         }

         return null
      } catch (var18: RuntimeException) {
         return null
      }
   }

   private fun number(objectRoot: JsonObject, name: String): Double? {
      val var10000: JsonElement = objectRoot.get(name)
      if (var10000 == null) {
         return null
      } else if (var10000.isJsonPrimitive() && var10000.getAsJsonPrimitive().isNumber()) {
         val var6: java.lang.Double = var10000.getAsDouble()
         val it: Double = var6.doubleValue()
         return if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var6 else null
      } else {
         return null
      }
   }

   private fun emitInvalidDiagnostic() {
      if (!invalidDiagnosticEmitted) {
         invalidDiagnosticEmitted = true
         Mod.LOGGER.warn("Invalid {}; using built-in ground HUD layout", "assets/superbwarfare/hud/vehicle_ground_layout.json")
      }
   }

   private fun defaultZones(): Map<String, com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec> {
      val zones: LinkedHashMap = LinkedHashMap(requiredZones.size())

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 3; column++) {
            var var10000: java.lang.String
            switch (row) {
               case 0:
                  var10000 = CollectionsKt.listOf(new java.lang.String[]{"upper_left", "upper_center", "upper_right"}).get(column) as java.lang.String
                  break
               case 1:
                  var10000 = CollectionsKt.listOf(new java.lang.String[]{"middle_left", "middle_center", "middle_right"}).get(column) as java.lang.String
                  break
               default:
                  var10000 = CollectionsKt.listOf(new java.lang.String[]{"lower_left", "lower_center", "lower_right"}).get(column) as java.lang.String
            }

            zones.put(var10000, VehicleHudLayout.ZoneSpec(var10000, column.toFloat() / 3.0F, row.toFloat() / 3.0F, 0.33333334F, 0.33333334F, 0.025F, 0.72F))
         }
      }

      return zones
   }

   private fun defaultAssignments(): Map<String, String> {
      return MapsKt.linkedMapOf(
         new Pair[]{
            TuplesKt.to("info1", "upper_left"),
            TuplesKt.to("info2", "upper_right"),
            TuplesKt.to("module_status", "upper_left"),
            TuplesKt.to("orientation", "upper_center"),
            TuplesKt.to("speed", "upper_left"),
            TuplesKt.to("ammo", "lower_left"),
            TuplesKt.to("reload", "upper_right"),
            TuplesKt.to("selection", "upper_right"),
            TuplesKt.to("zero", "upper_left"),
            TuplesKt.to("selected_ammo", "upper_right"),
            TuplesKt.to("zoom", "upper_left"),
            TuplesKt.to("decoy", "middle_center")
         }
      )
   }

      public class ScaledLayout internal constructor(snapshot: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot,
      width: Int,
      height: Int,
      lineHeight: Int
   ) {
      public final val snapshot: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.Snapshot
      public final val width: Int
      public final val height: Int
      public final val lineHeight: Int
      private final val scaledZones: Map<String, com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledZone>

      init {
         this.snapshot = snapshot
         this.width = width
         this.height = height
         this.lineHeight = lineHeight
         val `destination$iv$iv`: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(this.snapshot.getZones().size()))

         val `$this$associateByTo$iv$iv$iv`: java.lang.Iterable
         for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
            `destination$iv$iv`.put(
               (`element$iv$iv$iv` as Entry).getKey(),
               VehicleHudLayout.ScaledZone((`element$iv$iv$iv` as Entry).getValue() as VehicleHudLayout.ZoneSpec, this.width, this.height, this.lineHeight)
            )
         }

         val var24: java.util.Map = Collections.unmodifiableMap(`destination$iv$iv`)
         this.scaledZones = var24
      }

      public fun zone(id: String): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledZone {
         var var10000: VehicleHudLayout.ScaledZone = this.scaledZones.get(id)
         if (var10000 == null) {
            var10000 = MapsKt.getValue(this.scaledZones, "middle_center") as VehicleHudLayout.ScaledZone
         }

         return var10000
      }

      public fun element(element: String): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledZone {
         var var10001: java.lang.String = this.snapshot.getAssignments().get(element)
         if (var10001 == null) {
            var10001 = "middle_center"
         }

         return this.zone(var10001)
      }
   }

   public class ScaledZone internal constructor(spec: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec,
      viewportWidth: Int,
      viewportHeight: Int,
      lineHeight: Int
   ) {
      public final val lineHeight: Int
      public final val left: Int
      public final val top: Int
      public final val right: Int
      public final val bottom: Int
      public final val width: Int
      public final val height: Int
      public final val centerX: Int
      public final val centerY: Int
      public final val maxTextWidth: Int
      public final val minTextScale: Float
      private final val baselineLimit: Int
      public final val baseline: Int

      init {
         this.lineHeight = lineHeight
         this.left = MathKt.roundToInt((spec.x + spec.safePadding) * viewportWidth.toFloat())
         this.top = MathKt.roundToInt((spec.y + spec.safePadding) * viewportHeight.toFloat())
         this.right = MathKt.roundToInt((spec.x + spec.width - spec.safePadding) * viewportWidth.toFloat())
         this.bottom = MathKt.roundToInt((spec.y + spec.height - spec.safePadding) * viewportHeight.toFloat())
         this.width = Math.max(1, this.right - this.left)
         this.height = Math.max(1, this.bottom - this.top)
         this.centerX = (this.left + this.right) / 2
         this.centerY = (this.top + this.bottom) / 2
         this.maxTextWidth = this.width
         this.minTextScale = spec.minTextScale
         this.baselineLimit = Math.max(this.top, this.bottom - this.lineHeight)
         this.baseline = RangesKt.coerceAtMost(this.top + Math.max(2, this.lineHeight / 3), this.baselineLimit)
      }

      public fun baseline(offset: Int): Int {
         return RangesKt.coerceAtLeast(RangesKt.coerceAtMost(this.baseline + offset * this.lineHeight, this.baselineLimit), this.top)
      }

      public fun panelBaseline(offset: Int): Int {
         return RangesKt.coerceAtLeast(
            RangesKt.coerceAtMost(
               this.baseline + MathKt.roundToInt(1.15F * this.lineHeight.toFloat()) + MathKt.roundToInt((offset * this.lineHeight).toFloat() * 1.1F),
               this.baselineLimit
            ),
            this.top
         )
      }
   }

      public class Snapshot internal constructor(zones: Map<String, com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec>,
      assignments: Map<String, String>
   ) {
      public final val zones: Map<String, com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec>
      public final val assignments: Map<String, String>

      init {
         var var10001: java.util.Map = Collections.unmodifiableMap(LinkedHashMap(zones))
         this.zones = var10001
         var10001 = Collections.unmodifiableMap(LinkedHashMap(assignments))
         this.assignments = var10001
      }

      public fun zone(id: String): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec? {
         return this.zones.get(id)
      }

      public fun elementZone(element: String): com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec? {
         val var10000: java.lang.String = this.assignments.get(element)
         return if (var10000 != null) this.zones.get(var10000) else null
      }
   }

   public class ZoneSpec(id: String, x: Float, y: Float, width: Float, height: Float, safePadding: Float, minTextScale: Float) {
      public final val id: String
      public final val x: Float
      public final val y: Float
      public final val width: Float
      public final val height: Float
      public final val safePadding: Float
      public final val minTextScale: Float

      public final val contentWidth: Float
         public final get() {
            return this.width - this.safePadding * 2.0F
         }


      public final val contentHeight: Float
         public final get() {
            return this.height - this.safePadding * 2.0F
         }


      init {
         this.id = id
         this.x = x
         this.y = y
         this.width = width
         this.height = height
         this.safePadding = safePadding
         this.minTextScale = minTextScale
      }

      public fun isValid(): Boolean {
         var var1: Float = this.x
         if (!java.lang.Float.isInfinite(this.x) && !java.lang.Float.isNaN(var1)) {
            var1 = this.y
            if (!java.lang.Float.isInfinite(this.y) && !java.lang.Float.isNaN(var1)) {
               var1 = this.width
               if (!java.lang.Float.isInfinite(this.width) && !java.lang.Float.isNaN(var1)) {
                  var1 = this.height
                  if (!java.lang.Float.isInfinite(this.height) && !java.lang.Float.isNaN(var1)) {
                     var1 = this.safePadding
                     if (!java.lang.Float.isInfinite(this.safePadding) && !java.lang.Float.isNaN(var1)) {
                        var1 = this.minTextScale
                        if (!java.lang.Float.isInfinite(this.minTextScale)
                           && !java.lang.Float.isNaN(var1)
                           && this.width > 0.0F
                           && this.height > 0.0F
                           && this.safePadding >= 0.0F
                           && this.minTextScale > 0.0F
                           && this.minTextScale <= 1.0F
                           && this.getContentWidth() > 0.0F
                           && this.getContentHeight() > 0.0F) {
                           return true
                        }
                     }
                  }
               }
            }
         }

         return false
      }

      public fun overlaps(other: com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ZoneSpec): Boolean {
         return this.x < other.x + other.width && other.x < this.x + this.width && this.y < other.y + other.height && other.y < this.y + this.height
      }
   }
}
