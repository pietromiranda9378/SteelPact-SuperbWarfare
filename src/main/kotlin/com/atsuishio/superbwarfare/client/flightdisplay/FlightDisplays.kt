package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.FlightDisplaysResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.FlightDisplaysResource.Display
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.NoSuchElementException
import kotlin.enums.EnumEntries
import kotlin.math.MathKt
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.apache.logging.log4j.Logger
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Vector3f
import org.joml.Vector3fc

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FlightDisplays {
   private final val LOGGER: Logger = Mod.LOGGER
   private final var loggedRender: Int
   private final val HOUSING_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/misc/flight_display_housing.png")
   private const val SUPERSAMPLE: Int = 1
   private const val MAX_RENDER_DISTANCE_SQ: Double = 9216.0
   private const val DETAIL_DISTANCE_SQ: Double = 1024.0
   private const val OTHER_AIRCRAFT_DETAIL_DISTANCE_SQ: Double = 256.0
   private const val STATIC_OTHER_AIRCRAFT_DETAIL_DISTANCE_SQ: Double = 100.0
   private const val CRT_DETAIL_DISTANCE_SQ: Double = 100.0
   public const val LIVE_REPAINT_NANOS: Long = 50000000L
   internal const val MAX_LIVE_SLOTS: Int = 8
   internal const val MAX_STILL_SLOTS: Int = 12
   private const val BEZEL: Double = 0.12
   private const val FACE: Float = 0.006F
   private final var controlVehicleId: Int = -1
   private final var controlSeat: Int = -1
   private final val displayPageIndex: HashMap<Int, Int> = HashMap()
   private final var radarRangeStep: Int
   private final var radarModeTws: Boolean
   private final val liveSlots: ArrayList<com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.LiveSlot> = ArrayList(8)
   private final val liveSpecToSlot: HashMap<
      com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec,
      com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.LiveSlot
   > = HashMap()
   private final val stillSlots: ArrayList<com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.StillSlot> = ArrayList(12)
   private final val stillSpecToSlot: HashMap<
      com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec,
      com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.StillSlot
   > = HashMap()
   private final val stillRequested: LinkedHashSet<com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec> = LinkedHashSet()
   private final var stillClock: Long
   private final var liveVehicleId: Int = -1
   private final var liveSeat: Int = -1
   private final var failed: Boolean
   private final var loggedFirstLive: Boolean
   private final var paintsLogged: Int
   private final var tickLogged: Boolean
   private final var lastLivePaint: Long
   private final val geometryCache: IdentityFitCache<Display, com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CachedDisplayGeometry> =
      IdentityFitCache(FlightDisplays::geometryCache$lambda$9)
      private final val drawPool: ArrayList<com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.DrawItem> = ArrayList(16)
   private final val texGroupOrder: ArrayList<ResourceLocation> = ArrayList(12)
   private final val texGroupItems: HashMap<ResourceLocation, ArrayList<com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.DrawItem>> =
      HashMap()
      private final val scratchNormal: Vector3f = Vector3f()
   private const val CRT_GRID: Int = 6
   private const val CRT_BARREL: Float = 0.075F
   private const val CRT_FILL: Float = 0.965F
   private const val CRT_BULGE: Float = 0.05F
   private final val BLOOM_OFFSETS: Array<FloatArray>
   private final var planformSource: Any?
   private final var planformCache: Array<DoubleArray>?

   internal fun isAirlinerId(id: String): Boolean {
      val var10000: java.lang.String = StringsKt.substringAfter$default(id, ':', null, 2, null).toLowerCase(Locale.ROOT)
      return StringsKt.contains$default(var10000, "757", false, 2, null) || StringsKt.contains$default(var10000, "md_11", false, 2, null)
   }

   internal fun quantizeAspect(aspect: Float): Int {
      return if (!java.lang.Float.isInfinite(aspect) && !java.lang.Float.isNaN(aspect) && !(Math.abs(aspect - 1.0F) <= 0.08F))
         RangesKt.coerceIn(MathKt.roundToInt(RangesKt.coerceIn(aspect, 0.45F, 2.2F) * 20.0F), 9, 44)
         else
         20
   }

   internal fun aspectTransform(aspectBucket: Int): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.AspectTransform {
      val aspect: Float = aspectBucket / 20.0F
      if (Math.abs(aspectBucket.toFloat() / 20.0F - 1.0F) <= 0.08F) {
         return FlightDisplays.AspectTransform(1.0F, 1.0F, 0.0F, 0.0F)
      } else {
         val scaleX: Float = if (aspect > 1.0F) RangesKt.coerceIn(1.0F / aspect, 0.45F, 1.0F) else 1.0F
         val scaleY: Float = if (aspect < 1.0F) RangesKt.coerceIn(aspect, 0.45F, 1.0F) else 1.0F
         return FlightDisplays.AspectTransform(scaleX, scaleY, 256.0F * (1.0F - scaleX), 256.0F * (1.0F - scaleY))
      }
   }

   internal fun activeRadarRangeOverride(): Double? {
      return if (1 <= radarRangeStep && radarRangeStep <= RadarDisplayState.Companion.getSELECTABLE_SCALES().length)
         RadarDisplayState.Companion.getSELECTABLE_SCALES()[radarRangeStep - 1]
         else
         null
   }

   internal fun activeRadarMode(): String {
      return if (radarModeTws) "TWS" else "RWS"
   }

   internal fun resetInteractiveState() {
      controlVehicleId = -1
      controlSeat = -1
      displayPageIndex.clear()
      radarRangeStep = 0
      radarModeTws = false
   }

   internal fun resolveDisplayPages(display: Display, theme: DisplayTheme, isAirliner: Boolean): List<DisplayPageKind> {
      if (StringsKt.equals(display.kind, "SENSOR", true)) {
         return CollectionsKt.listOf(DisplayPageKind.SENSOR)
      } else {
         var var36: java.util.List
         if (display.pages != null) {
            val defaults: Array<Any> = display.pages
            val `$this$filterTo$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               val var10000: DisplayPageKind = DisplayPageKind.Companion.parseOrNull((java.lang.String)var16)
               if (var10000 != null) {
                  `$this$filterTo$iv$iv`.add(var10000)
               }
            }

            val var25: java.lang.Iterable = `$this$filterTo$iv$iv` as java.util.List
            val `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               if (!(var33 as DisplayPageKind).getSensor()) {
                  `destination$iv$ivx`.add(var33)
               }
            }

            var36 = CollectionsKt.distinct(`destination$iv$ivx` as java.util.List)
         } else {
            var36 = null
         }

         if (var36 != null && !var36.isEmpty()) {
            return var36
         } else {
            var var37: DisplayPageKind = DisplayPageKind.Companion.parseOrNull(display.defaultPage)
            if (var37 == null) {
               var37 = DisplayPageKind.Companion.of(display.kind)
            }

            val primary: DisplayPageKind = if (var37 === DisplayPageKind.PFD && theme.getHelicopter()) DisplayPageKind.HELI_PFD else var37
            var36 = if (isAirliner || primary.getAirliner() != null)
               CollectionsKt.listOf(new DisplayPageKind[]{DisplayPageKind.EADI, DisplayPageKind.EHSI, DisplayPageKind.EICAS_UPPER, DisplayPageKind.EICAS_LOWER})
               else
               (
                  if (theme.getHelicopter())
                     CollectionsKt.listOf(
                        new DisplayPageKind[]{
                           DisplayPageKind.HELI_PFD,
                           DisplayPageKind.RADAR_PPI,
                           DisplayPageKind.STORES,
                           DisplayPageKind.RWR,
                           DisplayPageKind.ROTOR,
                           DisplayPageKind.HSI
                        }
                     )
                     else
                     CollectionsKt.listOf(
                        new DisplayPageKind[]{
                           DisplayPageKind.PFD, DisplayPageKind.RADAR, DisplayPageKind.STORES, DisplayPageKind.RWR, DisplayPageKind.ENG, DisplayPageKind.HSI
                        }
                     )
               )
            val var29: LinkedHashSet = LinkedHashSet()
            var29.add(primary)
            var29.addAll(var36)
            return CollectionsKt.toList(var29)
         }
      }
   }

   internal fun activePageKind(displayIndex: Int, display: Display, theme: DisplayTheme, isAirliner: Boolean, liveOverrides: Boolean): DisplayPageKind {
      val pages: java.util.List = this.resolveDisplayPages$superbwarfare(display, theme, isAirliner)
      if (pages.size() <= 1) {
         return CollectionsKt.first(pages) as DisplayPageKind
      } else {
         val var10000: Int
         if (display.defaultPage != null) {
            val target: DisplayPageKind = DisplayPageKind.Companion.parseOrNull(display.defaultPage)
            var10000 = if (target != null) RangesKt.coerceAtLeast(pages.indexOf(target), 0) else 0
         } else {
            var10000 = 0
         }

         if (!liveOverrides) {
            return pages.get(var10000) as DisplayPageKind
         } else {
            val var12: Int = displayPageIndex.get(displayIndex)
            return pages.get(((var12 ?: var10000) % pages.size() + pages.size()) % pages.size()) as DisplayPageKind
         }
      }
   }

   internal fun sideDisplayIndices(displays: Array<Display>, seat: Int, leftSide: Boolean): List<Int> {
      val left: java.lang.Iterable = ArraysKt.getIndices(displays) as java.lang.Iterable
      val mid: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         val it: DefaultVehicleResource.FlightDisplaysResource.Display = displays[(`$i$f$filterTo` as java.lang.Number).toInt()]
         if (it.seat == seat && !StringsKt.equals(it.kind, "SENSOR", true)) {
            mid.add(`$i$f$filterTo`)
         }
      }

      val candidates: java.util.List = mid as java.util.List
      if ((mid as java.util.List).isEmpty()) {
         return CollectionsKt.emptyList()
      } else if (candidates.size() == 1) {
         return candidates
      } else {
         val `$this$filter$ivx`: java.lang.Iterable = candidates
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$ivx : $this$filter$ivx) {
            var var34: Double
            run label84@{
               val var30: Int = (`element$iv$ivx` as java.lang.Number).toInt()
               if (displays[var30].center != null) {
                  val var10000: java.lang.Double = ArraysKt.getOrNull(displays[var30].center, 0)
                  if (var10000 != null) {
                     var34 = var10000
                     return@label84
                  }
               }

               var34 = 0.0
            }

            if (var34 > 0.03) {
               `destination$iv$ivx`.add(`element$iv$ivx`)
            }
         }

         val var16: java.util.List = `destination$iv$ivx` as java.util.List
         val `$this$filter$ivxx`: java.lang.Iterable = candidates
         val `destination$iv$ivxx`: java.util.Collection = ArrayList()

         for (Object element$iv$ivx : $this$filter$ivxx) {
            var var36: Double
            run label74@{
               val var33: Int = (`element$iv$ivx` as java.lang.Number).toInt()
               if (displays[var33].center != null) {
                  val var35: java.lang.Double = ArraysKt.getOrNull(displays[var33].center, 0)
                  if (var35 != null) {
                     var36 = var35
                     return@label74
                  }
               }

               var36 = 0.0
            }

            if (var36 < -0.03) {
               `destination$iv$ivxx`.add(`element$iv$ivx`)
            }
         }

         val var20: java.util.List = if (leftSide) var16 else `destination$iv$ivxx` as java.util.List
         if (!(if (leftSide) var16 else `destination$iv$ivxx` as java.util.List).isEmpty()) {
            return var20
         } else {
            val var22: Int = candidates.size() / 2
            return if (leftSide) candidates.subList(0, RangesKt.coerceAtLeast(var22, 1)) else candidates.subList(var22, candidates.size())
         }
      }
   }

   internal fun cycleMfdSide(displays: Array<Display>, seat: Int, vehicleId: String, isHelicopter: Boolean, leftSide: Boolean): DisplayPageKind? {
      val indices: java.util.List = this.sideDisplayIndices$superbwarfare(displays, seat, leftSide)
      if (indices.isEmpty()) {
         return null
      } else {
         val isAirliner: Boolean = this.isAirlinerId$superbwarfare(vehicleId)
         var lastKind: DisplayPageKind = null
         val var9: java.util.Iterator = indices.iterator()

         while (var9.hasNext()) {
            val idx: Int = (var9.next() as java.lang.Number).toInt()
            val d: DefaultVehicleResource.FlightDisplaysResource.Display = displays[idx]
            val pages: java.util.List = this.resolveDisplayPages$superbwarfare(
               displays[idx], DisplayTheme.Companion.resolve(displays[idx].theme, vehicleId, isHelicopter), isAirliner
            )
            if (pages.size() > 1) {
               val var10000: Int = displayPageIndex.get(idx)
               var var22: Int
               if (var10000 != null) {
                  var22 = var10000
               } else {
                  run label29@{
                     if (d.defaultPage != null) {
                        val var23: DisplayPageKind = DisplayPageKind.Companion.parseOrNull(d.defaultPage)
                        val var24: Int = if (var23 != null) RangesKt.coerceAtLeast(pages.indexOf(var23), 0) else null
                        if (var24 != null) {
                           var22 = var24
                           return@label29
                        }
                     }

                     var22 = 0
                  }
               }

               val next: Int = (var22 + 1) % pages.size()
               displayPageIndex.put(idx, next)
               lastKind = pages.get(next) as DisplayPageKind
            }
         }

         lastLivePaint = 0L
         return lastKind
      }
   }

   internal fun cycleRadarSetting(toggleMode: Boolean): String {
      if (toggleMode) {
         radarModeTws = !radarModeTws
      } else {
         radarRangeStep = (radarRangeStep + 1) % (RadarDisplayState.Companion.getSELECTABLE_SCALES().length + 1)
      }

      var var6: java.lang.String
      run label20@{
         lastLivePaint = 0L
         val var10000: java.lang.Double = this.activeRadarRangeOverride$superbwarfare()
         if (var10000 != null) {
            var6 = "${MathKt.roundToInt(var10000.toDouble())}m"
            if (var6 != null) {
               return@label20
            }
         }

         var6 = "AUTO"
      }

      return "$var6 ${this.activeRadarMode$superbwarfare()}"
   }

   @SubscribeEvent
   public fun onClientTick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         val player: LocalPlayer = mc.player
         val seat: Entity = if (mc.player != null) mc.player.getVehicle() else null
         val vehicle: VehicleEntity = seat as? VehicleEntity
         if ((seat as? VehicleEntity) != null && mc.screen == null && !(seat as? VehicleEntity).isWreck()) {
            val var16: Int = FlightDisplayState.Companion.crewSeat(vehicle)
            if (controlVehicleId != vehicle.getId() || controlSeat != var16) {
               this.resetInteractiveState$superbwarfare()
               controlVehicleId = vehicle.getId()
               controlSeat = var16
            }

            val resource: DefaultVehicleResource.FlightDisplaysResource = this.displays(vehicle)
            val list: Array<DefaultVehicleResource.FlightDisplaysResource.Display> = if (resource != null) resource.displays else null
            val vid: java.lang.String = VehicleResource.getDefault(vehicle).getId().toString()
            val isHeli: Boolean = vehicle.getVehicleType() === VehicleType.HELICOPTER
            val theme: DisplayTheme = DisplayTheme.Companion.resolve(null, vid, isHeli)
            var cycledLeft: Boolean = false

            while (ModKeyMappings.MFD_CYCLE_LEFT.consumeClick()) {
               cycledLeft = true
            }

            if (cycledLeft && list != null && list.length != 0) {
               val cycledRight: DisplayPageKind = this.cycleMfdSide$superbwarfare(list, var16, vid, isHeli, true)
               if (cycledRight != null) {
                  player.displayClientMessage(Component.literal("${if (theme.getCyrillic()) "Л-МФИ" else "L-MFD"}: ${cycledRight.name()}") as Component, true)
               }
            }

            var var17: Boolean = false

            while (ModKeyMappings.MFD_CYCLE_RIGHT.consumeClick()) {
               var17 = true
            }

            if (var17 && list != null && list.length != 0) {
               val var18: DisplayPageKind = this.cycleMfdSide$superbwarfare(list, var16, vid, isHeli, false)
               if (var18 != null) {
                  player.displayClientMessage(Component.literal("${if (theme.getCyrillic()) "П-МФИ" else "R-MFD"}: ${var18.name()}") as Component, true)
               }
            }

            var var19: Boolean = false

            while (ModKeyMappings.RADAR_CYCLE_RANGE.consumeClick()) {
               var19 = true
            }

            if (var19) {
               player.displayClientMessage(
                  Component.literal("${if (theme.getCyrillic()) "РЛС" else "RADAR"}: ${this.cycleRadarSetting$superbwarfare(Screen.hasShiftDown())}") as Component,
                  true
               )
            }
         } else {
            while (ModKeyMappings.MFD_CYCLE_LEFT.consumeClick()) {
            }

            while (ModKeyMappings.MFD_CYCLE_RIGHT.consumeClick()) {
            }

            while (ModKeyMappings.RADAR_CYCLE_RANGE.consumeClick()) {
            }
         }
      }
   }

   private fun disposeTarget(target: RenderTarget, location: ResourceLocation) {
      run label15@{
         RenderSystem.assertOnRenderThread()

         try {
            Minecraft.getInstance().textureManager.release(location)
         } catch (var4: java.lang.Throwable) {
            target.destroyBuffers()
         }

         target.destroyBuffers()
      }
   }

   public fun resetResources() {
      val oldLive: java.util.List = CollectionsKt.toList(liveSlots)
      val oldStill: java.util.List = CollectionsKt.toList(stillSlots)
      liveSlots.clear()
      liveSpecToSlot.clear()
      stillSlots.clear()
      stillSpecToSlot.clear()
      stillRequested.clear()
      stillClock = 0L
      liveVehicleId = -1
      liveSeat = -1
      failed = false
      lastLivePaint = 0L
      planformSource = null
      planformCache = null
      geometryCache.clear()
      this.resetInteractiveState$superbwarfare()
      AirlinerDisplayPainter.INSTANCE.resetState()

      for (FlightDisplays.LiveSlot slot : oldLive) {
         this.disposeTarget(slot.getTarget(), slot.getTexture())
      }

      for (FlightDisplays.StillSlot slot : oldStill) {
         this.disposeTarget(var6.getTarget(), var6.getTexture())
      }
   }

   private fun acquireLiveSlot(slotIndex: Int): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.LiveSlot {
      while (liveSlots.size() <= slotIndex) {
         val i: Int = liveSlots.size()
         val loc: ResourceLocation = Mod.Companion.loc("dynamic/flight_display_live_slot_$i")
         liveSlots.add(FlightDisplays.LiveSlot(i, loc, this.create(loc)))
      }

      val var10000: Any = liveSlots.get(slotIndex)
      return var10000 as FlightDisplays.LiveSlot
   }

   private fun prepareStillSlot(spec: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.StillSlot {
      val slot: FlightDisplays.StillSlot = stillSpecToSlot.get(spec)
      if (slot != null) {
         stillClock++
         slot.setLastUsed(stillClock)
         return slot
      } else {
         val var10000: FlightDisplays.StillSlot
         if (stillSlots.size() < 12) {
            val `$this$minBy$iv`: Int = stillSlots.size()
            val evicted: ResourceLocation = Mod.Companion.loc("dynamic/flight_display_still_slot_$`$this$minBy$iv`")
            val var5: FlightDisplays.StillSlot = FlightDisplays.StillSlot(`$this$minBy$iv`, evicted, this.create(evicted), null, 0L, 24, null)
            stillSlots.add(var5)
            var10000 = var5
         } else {
            val var18: java.util.Iterator = stillSlots.iterator()
            if (!var18.hasNext()) {
               throw NoSuchElementException()
            }

            var it: Any = var18.next()
            var var27: Any
            if (!var18.hasNext()) {
               var27 = it
            } else {
               var var23: Long = (it as FlightDisplays.StillSlot).getLastUsed()

               do {
                  val var25: Any = var18.next()
                  val var26: Long = (var25 as FlightDisplays.StillSlot).getLastUsed()
                  if (var23 > var26) {
                     it = var25
                     var23 = var26
                  }
               } while (iterator$iv.hasNext())

               var27 = it
            }

            var27 = (var27 as FlightDisplays.StillSlot).getSpec()
            if (var27 != null) {
               stillSpecToSlot.remove(var27)
            }

            var10000 = var27 as FlightDisplays.StillSlot
         }

         var10000.setSpec(spec)
         stillClock++
         var10000.setLastUsed(stillClock)
         stillSpecToSlot.put(spec, var10000)
         return var10000
      }
   }

   private fun specFor(
      displayIndex: Int,
      display: Display,
      geom: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CachedDisplayGeometry,
      vehicleId: String,
      isHelicopter: Boolean,
      isAirliner: Boolean,
      liveOverrides: Boolean
   ): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec {
      val theme: DisplayTheme = DisplayTheme.Companion.resolve(display.theme, vehicleId, isHelicopter)
      val kind: DisplayPageKind = this.activePageKind$superbwarfare(displayIndex, display, theme, isAirliner, liveOverrides)
      return FlightDisplays.RenderSpec(
         kind, DisplayPalette.Companion.of(display.style, isAirliner || kind.getAirliner() != null), theme, geom.getAspectBucket(), isAirliner
      )
   }

   @SubscribeEvent
   public fun onRenderTick(event: RenderTickEvent) {
      if (event.phase === Phase.START && !AircraftSensorRenderPass.active()) {
         AircraftSensorDisplay.INSTANCE.renderTick(event.renderTickTime)
         if (!failed) {
            if (!tickLogged) {
               tickLogged = true
               LOGGER.info("Flight displays: render tick hook active")
            }

            try {
               CockpitGauges.INSTANCE.renderTick(event.renderTickTime)
            } catch (var31: java.lang.Throwable) {
               LOGGER.error("Cockpit gauges failed", var31)
            }

            try {
               Annunciator.INSTANCE.renderTick(event.renderTickTime)
            } catch (var30: java.lang.Throwable) {
               LOGGER.error("Annunciator panels failed", var30)
            }

            HeadUpDisplay.INSTANCE.renderTick(event.renderTickTime)
            if (!stillRequested.isEmpty()) {
               val mc: java.util.List = CollectionsKt.toList(stillRequested)
               stillRequested.clear()

               for (FlightDisplays.RenderSpec spec : pending) {
                  if (!stillSpecToSlot.containsKey(vehicle)) {
                     try {
                        this.paint(
                           this.prepareStillSlot(vehicle).getTarget(),
                           vehicle,
                           FlightDisplayState.STILL,
                           RadarDisplayState.STILL,
                           StoresDisplayState.STILL,
                           RwrDisplayState.STILL
                        )
                     } catch (var29: java.lang.Throwable) {
                        failed = true
                        LOGGER.error("Flight display still image failed; displays disabled for this session", var29)
                        return
                     }
                  }
               }
            }

            if (BvpSettingsConfig.instrumentsStatic()) {
               liveVehicleId = -1
            } else {
               val var33: Minecraft = Minecraft.getInstance()
               if (var33.options.getCameraType() === CameraType.FIRST_PERSON && var33.screen == null) {
                  if (var33.player != null) {
                     val list: Entity = var33.player.getVehicle()
                     val var10000: VehicleEntity = list as? VehicleEntity
                     if ((list as? VehicleEntity) == null) {
                        val var38: FlightDisplays = this
                        liveVehicleId = -1
                     } else {
                        val var35: VehicleEntity = var10000
                        val var74: DefaultVehicleResource.FlightDisplaysResource = this.displays(var10000)
                        if (var74 == null) {
                           val var39: FlightDisplays = this
                           liveVehicleId = -1
                        } else {
                           val var37: Array<DefaultVehicleResource.FlightDisplaysResource.Display> = var74.displays
                           if (var74.displays != null && var74.displays.length != 0 && !var10000.isWreck() && !(var74.still == true)) {
                              val seat: Int = FlightDisplayState.Companion.crewSeat(var10000)
                              if (controlVehicleId != var10000.getId() || controlSeat != seat) {
                                 this.resetInteractiveState$superbwarfare()
                                 controlVehicleId = var10000.getId()
                                 controlSeat = seat
                              }

                              val vid: java.lang.String = VehicleResource.getDefault(var10000).getId().toString()
                              val isAirliner: Boolean = this.isAirlinerId$superbwarfare(vid)
                              val isHeli: Boolean = var10000.getVehicleType() === VehicleType.HELICOPTER
                              val specs: LinkedHashSet = LinkedHashSet()
                              var now: Int = 0

                              for (int var13 = list.length; i < var13; i++) {
                                 val state: DefaultVehicleResource.FlightDisplaysResource.Display = var37[now]
                                 if (var37[now].seat == seat && !StringsKt.equals(var37[now].kind, "SENSOR", true)) {
                                    val var75: IdentityFitCache = geometryCache
                                    val var76: FlightDisplays.CachedDisplayGeometry = var75.get(state) as FlightDisplays.CachedDisplayGeometry
                                    if (var76 != null) {
                                       specs.add(this.specFor(now, state, var76, vid, isHeli, isAirliner, true))
                                       if (specs.size() >= 8) {
                                          break
                                       }
                                    }
                                 }
                              }

                              if (specs.isEmpty()) {
                                 liveVehicleId = -1
                              } else {
                                 val var42: Long = System.nanoTime()
                                 if (liveVehicleId != var10000.getId()
                                    || liveSeat != seat
                                    || !(specs == liveSpecToSlot.keySet())
                                    || var42 - lastLivePaint >= 50000000L) {
                                    lastLivePaint = var42
                                    val var77: FlightDisplayState = FlightDisplayState.Companion.sample(var10000, event.renderTickTime)
                                    if (var77 != null) {
                                       val var43: FlightDisplayState = var77
                                       if (isAirliner) {
                                          val var44: java.lang.Iterable = specs
                                          var var78: Boolean
                                          if (specs is java.util.Collection && (specs as java.util.Collection).isEmpty()) {
                                             var78 = false
                                          } else {
                                             run label342@{
                                                for (Object element$iv : $this$any$iv) {
                                                   if ((modeOvr as FlightDisplays.RenderSpec).getKind().getAirliner() != null) {
                                                      var78 = true
                                                      return@label342
                                                   }
                                                }

                                                var78 = false
                                             }
                                          }

                                          if (var78) {
                                             AirlinerFailures.INSTANCE.update(var10000)
                                          }
                                       }

                                       val `$this$any$ivx`: java.lang.Iterable = specs
                                       var var79: Boolean
                                       if (specs is java.util.Collection && (specs as java.util.Collection).isEmpty()) {
                                          var79 = false
                                       } else {
                                          run label343@{
                                             for (Object element$ivx : $this$any$ivx) {
                                                if ((`element$ivx` as FlightDisplays.RenderSpec).getKind() === DisplayPageKind.RADAR) {
                                                   var79 = true
                                                   return@label343
                                                }
                                             }

                                             var79 = false
                                          }
                                       }

                                       val `$this$any$ivxx`: java.lang.Iterable = specs
                                       var var80: Boolean
                                       if (specs is java.util.Collection && (specs as java.util.Collection).isEmpty()) {
                                          var80 = false
                                       } else {
                                          run label344@{
                                             for (Object element$ivxx : $this$any$ivxx) {
                                                if ((`element$ivxx` as FlightDisplays.RenderSpec).getKind() === DisplayPageKind.RADAR_PPI) {
                                                   var80 = true
                                                   return@label344
                                                }
                                             }

                                             var80 = false
                                          }
                                       }

                                       val var50: java.lang.Double = this.activeRadarRangeOverride$superbwarfare()
                                       val var53: java.lang.String = this.activeRadarMode$superbwarfare()
                                       val var56: RadarDisplayState = if (var79)
                                          RadarDisplayState.Companion.sample(var10000, event.renderTickTime, var50, var53, false)
                                          else
                                          RadarDisplayState.STILL
                                       val var59: RadarDisplayState = if (var80)
                                          RadarDisplayState.Companion.sample(var10000, event.renderTickTime, var50, var53, true)
                                          else
                                          RadarDisplayState.STILL
                                       val `$this$any$ivxxx`: java.lang.Iterable = specs
                                       var var81: Boolean
                                       if (specs is java.util.Collection && (specs as java.util.Collection).isEmpty()) {
                                          var81 = false
                                       } else {
                                          val `$i$f$any`: java.util.Iterator = `$this$any$ivxxx`.iterator()

                                          while (true) {
                                             if (!`$i$f$any`.hasNext()) {
                                                var81 = false
                                                break
                                             }

                                             if ((`$i$f$any`.next() as FlightDisplays.RenderSpec).getKind().getUsesStores()) {
                                                var81 = true
                                                break
                                             }
                                          }
                                       }

                                       val var61: StoresDisplayState = if (var81)
                                          StoresDisplayState.Companion.sample(var10000, this.planform(var74))
                                          else
                                          StoresDisplayState.STILL
                                       val `$this$any$ivxxxx`: java.lang.Iterable = specs
                                       var var82: Boolean
                                       if (specs is java.util.Collection && (specs as java.util.Collection).isEmpty()) {
                                          var82 = false
                                       } else {
                                          val var68: java.util.Iterator = `$this$any$ivxxxx`.iterator()

                                          while (true) {
                                             if (!var68.hasNext()) {
                                                var82 = false
                                                break
                                             }

                                             if ((var68.next() as FlightDisplays.RenderSpec).getKind().getUsesRwr()) {
                                                var82 = true
                                                break
                                             }
                                          }
                                       }

                                       val var63: RwrDisplayState = if (var82)
                                          RwrDisplayState.Companion.sample(var10000, event.renderTickTime)
                                          else
                                          RwrDisplayState.STILL

                                       try {
                                          liveSpecToSlot.clear()
                                          var var65: Int = 0
                                          val var83: java.util.Iterator = specs.iterator()
                                          val var67: java.util.Iterator = var83

                                          while (var67.hasNext()) {
                                             val var84: Any = var67.next()
                                             val specx: FlightDisplays.RenderSpec = var84 as FlightDisplays.RenderSpec
                                             val var71: FlightDisplays.LiveSlot = this.acquireLiveSlot(var65++)
                                             this.paint(var71.getTarget(), specx, var43, if (specx.getKind().getFull360Radar()) var59 else var56, var61, var63)
                                             liveSpecToSlot.put(specx, var71)
                                          }

                                          liveVehicleId = var35.getId()
                                          liveSeat = seat
                                          if (!loggedFirstLive) {
                                             loggedFirstLive = true
                                             LOGGER.info("Live flight displays active for {}: {} slots", vid, liveSpecToSlot.size())
                                          }
                                       } catch (var32: java.lang.Throwable) {
                                          failed = true
                                          LOGGER.error("Flight display rendering failed; displays disabled for this session", var32)
                                       }
                                    }
                                 }
                              }
                           } else {
                              liveVehicleId = -1
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun render(vehicle: VehicleEntity, poseStack: PoseStack, buffers: MultiBufferSource, packedLight: Int) {
      if (!vehicle.isWreck()) {
         val mc: Minecraft = Minecraft.getInstance()
         val distanceSq: Double = vehicle.position().distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())
         if (!(distanceSq > 9216.0)) {
            CanopyGlass.INSTANCE.render(vehicle, poseStack, buffers, packedLight)
            val riding: Boolean = (if (mc.player != null) mc.player.getVehicle() else null) === vehicle
            val lean: Boolean = BvpSettingsConfig.instrumentsStatic()
            if (!(distanceSq > (if (riding) 1024.0 else (if (lean) 100.0 else 256.0)))) {
               CockpitGauges.INSTANCE.render(vehicle, poseStack, buffers, packedLight)
               Annunciator.INSTANCE.render(vehicle, poseStack, buffers, packedLight)
               HeadUpDisplay.INSTANCE.render(vehicle, poseStack, buffers)
               if (!failed) {
                  val crtDetail: Boolean = riding && !lean && distanceSq <= 100.0
                  val var10000: DefaultVehicleResource.FlightDisplaysResource = INSTANCE.displays(vehicle)
                  if (var10000 != null) {
                     if (var10000.displays != null) {
                        val list: Array<DefaultVehicleResource.FlightDisplaysResource.Display> = var10000.displays
                        if (var10000.displays.length != 0) {
                           val vid: java.lang.String = VehicleResource.getDefault(vehicle).getId().toString()
                           val isAirliner: Boolean = INSTANCE.isAirlinerId$superbwarfare(vid)
                           val isHeli: Boolean = vehicle.getVehicleType() === VehicleType.HELICOPTER
                           val isLive: Boolean = liveVehicleId == vehicle.getId() && riding
                           val pose: Pose = poseStack.last()
                           val matrix: Matrix4f = pose.pose()
                           val normalMatrix: Matrix3f = pose.normal()
                           var drawCount: Int = 0
                           var anyHousing: Boolean = false
                           var anyCrt: Boolean = false
                           var gIdx: Int = 0

                           for (int k = list.length; i < k; i++) {
                              val tex: DefaultVehicleResource.FlightDisplaysResource.Display = list[gIdx]
                              val var81: IdentityFitCache = geometryCache
                              val var82: FlightDisplays.CachedDisplayGeometry = var81.get(tex) as FlightDisplays.CachedDisplayGeometry
                              if (var82 != null) {
                                 val var65: ResourceLocation
                                 val var69: Boolean
                                 val var73: Boolean
                                 if (StringsKt.equals(tex.kind, "SENSOR", true)) {
                                    var65 = AircraftSensorDisplay.INSTANCE.texture(vehicle, tex.seat)
                                    var69 = false
                                    var73 = false
                                 } else {
                                    var item: FlightDisplays.RenderSpec
                                    item = INSTANCE.specFor(gIdx, tex, var82, vid, isHeli, isAirliner, isLive && tex.seat == liveSeat)
                                    label270@
                                    if (isLive && tex.seat == liveSeat) {
                                       val var85: FlightDisplays.LiveSlot = liveSpecToSlot.get(item)
                                       if (var85 != null) {
                                          var84 = var85.getTexture()
                                          if (var84 != null) {
                                             break@label270
                                          }
                                       }

                                       val var86: FlightDisplays.StillSlot = stillSpecToSlot.get(item)
                                       if (var86 != null) {
                                          stillClock++
                                          var86.setLastUsed(stillClock)
                                          var84 = var86.getTexture()
                                       } else {
                                          var84 = null
                                       }
                                    } else {
                                       run label351@{
                                          val var83: FlightDisplays.StillSlot = stillSpecToSlot.get(item)
                                          if (var83 != null) {
                                             stillClock++
                                             var83.setLastUsed(stillClock)
                                             var84 = var83.getTexture()
                                             if (var84 != null) {
                                                return@label351
                                             }
                                          }

                                          val var79: FlightDisplays = INSTANCE
                                          stillRequested.add(item)
                                          var84 = null
                                       }
                                    }

                                    var65 = var84
                                    var69 = item.getPalette().getCrt() && crtDetail && var84 != null
                                    var73 = !(tex.housing == false)
                                 }

                                 if (var73 || var65 != null) {
                                    if (drawCount >= drawPool.size()) {
                                       drawPool.add(FlightDisplays.DrawItem(null, null, false, false, 15, null))
                                    }

                                    val var87: Any = drawPool.get(drawCount++)
                                    val var76: FlightDisplays.DrawItem = var87 as FlightDisplays.DrawItem
                                    (var87 as FlightDisplays.DrawItem).setGeom(var82)
                                    var76.setTexture(var65)
                                    var76.setDrawHousing(var73)
                                    var76.setCrt(var69)
                                    if (var73) {
                                       anyHousing = true
                                    }

                                    if (var69) {
                                       anyCrt = true
                                    }
                                 }
                              }
                           }

                           if (drawCount != 0) {
                              if (anyHousing) {
                                 val var38: VertexConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(HOUSING_TEXTURE))
                                 var var45: Int = 0

                                 for (int var51 = drawCount; k < var51; k++) {
                                    var var88: FlightDisplays.CachedDisplayGeometry = drawPool.get(var45)
                                    val itemx: FlightDisplays.DrawItem = var88 as FlightDisplays.DrawItem
                                    if ((var88 as FlightDisplays.DrawItem).getDrawHousing()) {
                                       var88 = itemx.getGeom()
                                       val var61: FlightDisplays.HousingMesh = var88.housing(!lean)
                                       val var90: FlightDisplays = INSTANCE
                                       var90.emitHousingMesh(var38, matrix, normalMatrix, var61, packedLight)
                                    }
                                 }
                              }

                              texGroupOrder.clear()
                              gIdx = 0

                              for (int var46 = drawCount; i < var46; i++) {
                                 var var91: Any = drawPool.get(gIdx)
                                 val itemx: FlightDisplays.DrawItem = var91 as FlightDisplays.DrawItem
                                 var91 = (var91 as FlightDisplays.DrawItem).getTexture()
                                 if (var91 != null) {
                                    var var62: ArrayList = texGroupItems.get(var91)
                                    if (var62 == null) {
                                       var62 = ArrayList(4)
                                       texGroupItems.put((ResourceLocation)var91, var62)
                                    }

                                    if (var62.isEmpty()) {
                                       texGroupOrder.add((ResourceLocation)var91)
                                    }

                                    var62.add(itemx)
                                 }
                              }

                              gIdx = 0

                              for (int var47 = texGroupOrder.size(); i < var47; i++) {
                                 var var93: FlightDisplays.CachedDisplayGeometry = texGroupOrder.get(gIdx)
                                 val var53: ResourceLocation = var93 as ResourceLocation
                                 var93 = texGroupItems.get(var93 as ResourceLocation)
                                 val groupx: ArrayList = var93 as ArrayList
                                 val var63: VertexConsumer = buffers.getBuffer(RenderType.text(var53))
                                 var var66: Int = 0

                                 for (int var70 = groupx.size(); m < var70; m++) {
                                    var93 = groupx.get(var66)
                                    val itemx: FlightDisplays.DrawItem = var93 as FlightDisplays.DrawItem
                                    var93 = (var93 as FlightDisplays.DrawItem).getGeom()
                                    if (itemx.getCrt()) {
                                       val crt: FlightDisplays.CrtMesh = var93.crtMesh()
                                       val var97: FlightDisplays = INSTANCE
                                       var97.emitCrtGlassAndRaster(var63, matrix, crt)
                                    } else {
                                       val var98: FlightDisplays = INSTANCE
                                       var98.emitFlatScreen(var63, matrix, var93.getFlatScreenVerts())
                                    }
                                 }
                              }

                              if (anyCrt) {
                                 gIdx = 0

                                 for (int var48 = texGroupOrder.size(); i < var48; i++) {
                                    var var99: FlightDisplays = texGroupOrder.get(gIdx)
                                    val var54: ResourceLocation = var99 as ResourceLocation
                                    var99 = texGroupItems.get(var99 as ResourceLocation)
                                    val groupx: ArrayList = var99 as ArrayList
                                    var var64: Boolean = false
                                    var var67: Int = 0

                                    for (int var71 = groupx.size(); m < var71; m++) {
                                       if ((groupx.get(var67) as FlightDisplays.DrawItem).getCrt()) {
                                          var64 = true
                                          break
                                       }
                                    }

                                    if (var64) {
                                       val var68: VertexConsumer = buffers.getBuffer(RenderType.eyes(var54))
                                       var mx: Int = 0

                                       for (int var75 = groupx.size(); mx < var75; mx++) {
                                          var99 = groupx.get(mx)
                                          val itemx: FlightDisplays.DrawItem = var99 as FlightDisplays.DrawItem
                                          if ((var99 as FlightDisplays.DrawItem).getCrt()) {
                                             var99 = INSTANCE
                                             val var10003: FlightDisplays.CachedDisplayGeometry = itemx.getGeom()
                                             var99.emitCrtBloom(var68, matrix, var10003.crtMesh())
                                          }
                                       }
                                    }
                                 }

                                 val var42: VertexConsumer = buffers.getBuffer(RenderType.lightning())
                                 var var49: Int = 0

                                 for (int var55 = drawCount; k < var55; k++) {
                                    var var103: FlightDisplays = drawPool.get(var49)
                                    val itemx: FlightDisplays.DrawItem = var103 as FlightDisplays.DrawItem
                                    if ((var103 as FlightDisplays.DrawItem).getCrt()) {
                                       var103 = INSTANCE
                                       val var106: FlightDisplays.CachedDisplayGeometry = itemx.getGeom()
                                       var103.emitCrtSheen(var42, matrix, var106.crtMesh())
                                    }
                                 }
                              }

                              gIdx = 0

                              for (int var50 = texGroupOrder.size(); i < var50; i++) {
                                 val var105: ArrayList = texGroupItems.get(texGroupOrder.get(gIdx))
                                 if (var105 != null) {
                                    var105.clear()
                                 }
                              }

                              texGroupOrder.clear()
                              if (loggedRender < 4 && (loggedRender == 0 || isLive)) {
                                 gIdx = loggedRender++
                                 LOGGER.info("Flight display drawn: vehicle {} live {} displays {} poseDet {}", vid, isLive, list.length, matrix.determinant())
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private fun displays(vehicle: VehicleEntity): FlightDisplaysResource? {
      val var10000: DefaultVehicleResource.FlightDisplaysResource = VehicleResource.getDefault(vehicle).getFlightDisplays()
      if (var10000 == null) {
         return null
      } else {
         return if (var10000.frame == "VEHICLE_LOCAL_BLOCKS") var10000 else null
      }
   }

   private fun buildFlatScreen(q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad): FloatArray {
      val lift: Float = 0.0015F
      val h: Float = q.getHalf()
      val v: Float = q.getHalfHeight()
      val corners: Array<FloatArray> = new float[][]{{-h, v, 0.0F, 1.0F}, {-h, -v, 0.0F, 0.0F}, {h, -v, 1.0F, 0.0F}, {h, v, 1.0F, 1.0F}}
      val var11: FloatArray = new float[40]
      var var15: Int = 0

      for (int i = 0; i < 4; i++) {
         val c: FloatArray = corners[i]
         val p: Vector3f = q.point(corners[i][0], corners[i][1], -lift)
         var11[var15++] = p.x
         var11[var15++] = p.y
         var11[var15++] = p.z
         var11[var15++] = c[2]
         var11[var15++] = c[3]
      }

      for (int i = 3; -1 < i; i--) {
         val var25: FloatArray = corners[var24]
         val var26: Vector3f = q.point(corners[var24][0], corners[var24][1], -lift)
         var11[var15++] = var26.x
         var11[var15++] = var26.y
         var11[var15++] = var26.z
         var11[var15++] = var25[2]
         var11[var15++] = var25[3]
      }

      return var11
   }

   private fun emitFlatScreen(consumer: VertexConsumer, matrix: Matrix4f, verts: FloatArray) {
      for (int i = 0; i < verts.length; i += 5) {
         consumer.vertex(matrix, verts[i], verts[i + 1], verts[i + 2]).color(255, 255, 255, 255).uv(verts[i + 3], verts[i + 4]).uv2(15728880).endVertex()
      }
   }

   private fun dome(q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad, sx: Float, sy: Float): Float {
      return Math.min(q.getHalf(), q.getHalfHeight()) * 0.05F * (1.0F - RangesKt.coerceAtMost((sx * sx + sy * sy) / 2.0F, 1.0F))
   }

   private fun crtPoint(q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad, tx: Float, ty: Float, lift: Float): Vector3f {
      return q.point(
         tx * ((1.0F - 0.075F * (tx * tx + ty * ty)) / 0.925F * 0.965F) * q.getHalf(),
         ty * ((1.0F - 0.075F * (tx * tx + ty * ty)) / 0.925F * 0.965F) * q.getHalfHeight(),
         -(lift + this.dome(q, tx * ((1.0F - 0.075F * (tx * tx + ty * ty)) / 0.925F * 0.965F), ty * ((1.0F - 0.075F * (tx * tx + ty * ty)) / 0.925F * 0.965F)))
      )
   }

   private fun buildCrtMesh(q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh {
      val n: Int = 6
      val verts: Int = 6 * 6 * 8
      val glassPos: FloatArray = new float[6 * 6 * 8 * 3]
      val rasterPos: FloatArray = new float[6 * 6 * 8 * 3]
      val rasterUv: FloatArray = new float[verts * 2]
      val bloomPos: FloatArray = new float[verts * 3]
      val sheenPos: FloatArray = new float[verts * 3]
      val sheenAlpha: FloatArray = new float[verts]
      var rasterGrid: Int = 0
      var bloomGrid: Int = 6 + 1

      var sheenGrid: Array<Array<Vector3f>>
      for (sheenGrid = new Vector3f[6 + 1][]; rasterGrid < bloomGrid; rasterGrid++) {
         val sheenA: Int = rasterGrid
         var vIdx: Int = 0
         val cornerDi: Int = n + 1

         val cornerDj: Array<Vector3f>
         for (cornerDj = new Vector3f[n + 1]; vIdx < cornerDi; vIdx++) {
            cornerDj[vIdx] = q.point(
               (-1.0F + 2.0F * sheenA.toFloat() / n.toFloat()) * q.getHalf(),
               (-1.0F + 2.0F * vIdx.toFloat() / n.toFloat()) * q.getHalfHeight(),
               -(0.001F + INSTANCE.dome(q, -1.0F + 2.0F * sheenA.toFloat() / n.toFloat(), -1.0F + 2.0F * vIdx.toFloat() / n.toFloat()))
            )
         }

         sheenGrid[rasterGrid] = cornerDj
      }

      val glassGrid: Array<Array<Vector3f>> = sheenGrid
      bloomGrid = 0
      val var38: Int = n + 1

      val var41: Array<Array<Vector3f>>
      for (var41 = new Vector3f[n + 1][]; bloomGrid < var38; bloomGrid++) {
         val var45: Int = bloomGrid
         var var50: Int = 0
         val var55: Int = n + 1

         val order: Array<Vector3f>
         for (order = new Vector3f[n + 1]; var50 < var55; var50++) {
            order[var50] = INSTANCE.crtPoint(q, -1.0F + 2.0F * var45.toFloat() / n.toFloat(), -1.0F + 2.0F * var50.toFloat() / n.toFloat(), 0.0016F)
         }

         var41[bloomGrid] = order
      }

      val var35: Array<Array<Vector3f>> = var41
      var var39: Int = 0
      val var42: Int = n + 1

      val var46: Array<Array<Vector3f>>
      for (var46 = new Vector3f[n + 1][]; var39 < var42; var39++) {
         val var51: Int = var39
         var var56: Int = 0
         val var61: Int = n + 1

         val var66: Array<Vector3f>
         for (var66 = new Vector3f[n + 1]; var56 < var61; var56++) {
            var66[var56] = INSTANCE.crtPoint(q, -1.0F + 2.0F * var51.toFloat() / n.toFloat(), -1.0F + 2.0F * var56.toFloat() / n.toFloat(), 0.0018F)
         }

         var46[var39] = var66
      }

      val var37: Array<Array<Vector3f>> = var46
      var var43: Int = 0
      val var47: Int = n + 1

      val var52: Array<Array<Vector3f>>
      for (var52 = new Vector3f[n + 1][]; var43 < var47; var43++) {
         val var57: Int = var43
         var var62: Int = 0
         val var67: Int = n + 1

         val var71: Array<Vector3f>
         for (var71 = new Vector3f[n + 1]; var62 < var67; var62++) {
            var71[var62] = q.point(
               (-1.0F + 2.0F * var57.toFloat() / n.toFloat()) * q.getHalf(),
               (-1.0F + 2.0F * var62.toFloat() / n.toFloat()) * q.getHalfHeight(),
               -(0.0028F + INSTANCE.dome(q, -1.0F + 2.0F * var57.toFloat() / n.toFloat(), -1.0F + 2.0F * var62.toFloat() / n.toFloat()))
            )
         }

         var52[var43] = var71
      }

      sheenGrid = var52
      var var48: Int = 0
      val var53: Int = n + 1

      val var58: Array<FloatArray>
      for (var58 = new float[n + 1][]; var48 < var53; var48++) {
         val var63: Int = var48
         var var68: Int = 0
         val var72: Int = n + 1

         val var22: FloatArray
         for (var22 = new float[n + 1]; var68 < var72; var68++) {
            val gj: Float = Math.exp.toFloat()(
               (double)(
                  -(
                        (-1.0F + 2.0F * var63.toFloat() / n.toFloat() + 0.35F) * (-1.0F + 2.0F * var63.toFloat() / n.toFloat() + 0.35F)
                           + (-1.0F + 2.0F * var68.toFloat() / n.toFloat() - 0.5F) * (-1.0F + 2.0F * var68.toFloat() / n.toFloat() - 0.5F)
                     )
                     / 0.12F
               )
            )
            val p3: Float = RangesKt.coerceIn(
               (
                     (-1.0F + 2.0F * var63.toFloat() / n.toFloat()) * (-1.0F + 2.0F * var63.toFloat() / n.toFloat())
                        + (-1.0F + 2.0F * var68.toFloat() / n.toFloat()) * (-1.0F + 2.0F * var68.toFloat() / n.toFloat())
                  )
                  / 2.0F,
               0.0F,
               1.0F
            )
            var22[var68] = RangesKt.coerceIn(0.1F * gj + 0.035F * p3 * p3, 0.0F, 1.0F)
         }

         var58[var48] = var22
      }

      val var44: Array<FloatArray> = var58
      var var49: Int = 0
      val var54: IntArray = new int[]{0, 0, 1, 1}
      val var60: IntArray = new int[]{0, 1, 1, 0}
      val var65: IntArray = new int[]{0, 1, 2, 3, 3, 2, 1, 0}

      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            for (int k : order) {
               val var78: Int = var70 + var54[var77]
               val var79: Int = var73 + var60[var77]
               val var80: Int = var49 * 3
               val p2: Int = var49 * 2
               val gp: Vector3f = glassGrid[var78][var79]
               glassPos[var80] = glassGrid[var78][var79].x
               glassPos[var80 + 1] = glassGrid[var78][var79].y
               glassPos[var80 + 2] = gp.z
               val rp: Vector3f = var35[var78][var79]
               rasterPos[var80] = var35[var78][var79].x
               rasterPos[var80 + 1] = var35[var78][var79].y
               rasterPos[var80 + 2] = rp.z
               rasterUv[p2] = var78.toFloat() / n
               rasterUv[p2 + 1] = var79.toFloat() / n
               val bp: Vector3f = var37[var78][var79]
               bloomPos[var80] = var37[var78][var79].x
               bloomPos[var80 + 1] = var37[var78][var79].y
               bloomPos[var80 + 2] = bp.z
               val sp: Vector3f = sheenGrid[var78][var79]
               sheenPos[var80] = sheenGrid[var78][var79].x
               sheenPos[var80 + 1] = sheenGrid[var78][var79].y
               sheenPos[var80 + 2] = sp.z
               sheenAlpha[var49] = var44[var78][var79]
               var49++
            }
         }
      }

      return FlightDisplays.CrtMesh(verts, glassPos, rasterPos, rasterUv, bloomPos, sheenPos, sheenAlpha)
   }

   private fun emitCrtGlassAndRaster(consumer: VertexConsumer, matrix: Matrix4f, m: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh) {
      for (int i = 0; i < m.getVertexCount(); i++) {
         consumer.vertex(matrix, m.getGlassPos()[i * 3], m.getGlassPos()[i * 3 + 1], m.getGlassPos()[i * 3 + 2])
            .color(6, 8, 7, 255)
            .uv(0.5F, 0.5F)
            .uv2(15728880)
            .endVertex()
      }

      for (int var7 = 0; var7 < m.getVertexCount(); var7++) {
         consumer.vertex(matrix, m.getRasterPos()[var7 * 3], m.getRasterPos()[var7 * 3 + 1], m.getRasterPos()[var7 * 3 + 2])
            .color(255, 255, 255, 255)
            .uv(m.getRasterUv()[var7 * 2], m.getRasterUv()[var7 * 2 + 1])
            .uv2(15728880)
            .endVertex()
      }
   }

   private fun emitCrtBloom(glow: VertexConsumer, matrix: Matrix4f, m: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh) {
      for (float[] ring : BLOOM_OFFSETS) {
         val dx: Float = ring[0]
         val dy: Float = ring[1]
         val level: Int = ring.toInt()[2]

         for (int i = 0; i < m.getVertexCount(); i++) {
            glow.vertex(matrix, m.getBloomPos()[i * 3], m.getBloomPos()[i * 3 + 1], m.getBloomPos()[i * 3 + 2])
               .color(level, level, level, 255)
               .uv(m.getRasterUv()[i * 2] + dx, m.getRasterUv()[i * 2 + 1] + dy)
               .overlayCoords(OverlayTexture.NO_OVERLAY)
               .uv2(15728880)
               .normal(0.0F, 1.0F, 0.0F)
               .endVertex()
         }
      }
   }

   private fun emitCrtSheen(sheen: VertexConsumer, matrix: Matrix4f, m: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh) {
      for (int i = 0; i < m.getVertexCount(); i++) {
         sheen.vertex(matrix, m.getSheenPos()[i * 3], m.getSheenPos()[i * 3 + 1], m.getSheenPos()[i * 3 + 2])
            .color(0.85F, 0.92F, 1.0F, m.getSheenAlpha()[i])
            .endVertex()
      }
   }

   private fun buildHousingMesh(q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad, buttons: Boolean): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh {
      val b: FlightDisplays.HousingBuilder = FlightDisplays.HousingBuilder()
      val hx: Float = q.getHalf()
      val hy: Float = q.getHalfHeight()
      val ref: Float = Math.min(hx, hy)
      val ox: Float = hx + ref * 2.0F * 0.12F
      val oy: Float = hy + ref * 2.0F * 0.12F
      val n: Vector3f = Vector3f(q.getNormal() as Vector3fc)
      FlightDisplays.HousingBuilder.box$default(b, q, -ox, -oy, ox, oy, 0.0F, q.getDepth(), 0.12F, false, 256, null)
      b.rect(q, -ox, hy, ox, oy, -0.006F, n, 0.13F)
      b.rect(q, -ox, -oy, ox, -hy, -0.006F, n, 0.13F)
      b.rect(q, -ox, -hy, -hx, hy, -0.006F, n, 0.13F)
      b.rect(q, hx, -hy, ox, hy, -0.006F, n, 0.13F)
      b.box(q, -ox, -oy, ox, oy, -0.006F, 0.0F, 0.12F, false)
      var var10001: Vector3f = q.point(-hx, hy, -0.006F)
      var var10002: Vector3f = q.point(hx, hy, -0.006F)
      var var10003: Vector3f = q.point(hx, hy, 0.0F)
      var var10004: Vector3f = q.point(-hx, hy, 0.0F)
      var var10005: Vector3f = Vector3f(q.getUp() as Vector3fc).negate()
      b.quad(var10001, var10002, var10003, var10004, var10005, 0.08F)
      b.quad(
         q.point(-hx, -hy, 0.0F), q.point(hx, -hy, 0.0F), q.point(hx, -hy, -0.006F), q.point(-hx, -hy, -0.006F), Vector3f(q.getUp() as Vector3fc), 0.08F
      )
      b.quad(
         q.point(-hx, -hy, -0.006F), q.point(-hx, hy, -0.006F), q.point(-hx, hy, 0.0F), q.point(-hx, -hy, 0.0F), Vector3f(q.getRight() as Vector3fc), 0.08F
      )
      var10001 = q.point(hx, -hy, 0.0F)
      var10002 = q.point(hx, hy, 0.0F)
      var10003 = q.point(hx, hy, -0.006F)
      var10004 = q.point(hx, -hy, -0.006F)
      var10005 = Vector3f(q.getRight() as Vector3fc).negate()
      b.quad(var10001, var10002, var10003, var10004, var10005, 0.08F)
      if (buttons) {
         val stripX: Float = (ox + hx) / 2.0F
         val stripY: Float = (oy + hy) / 2.0F
         val bw: Float = ref * 0.16F
         val bh: Float = ref * 0.1F
         val proud: Float = 0.01F

         for (int k = 0; k < 5; k++) {
            val y: Float = -hx + 2.0F * hx * (rk + 1) / 6.0F
            FlightDisplays.HousingBuilder.box$default(
               b,
               q,
               -hx + 2.0F * hx * (rk + 1).toFloat() / 6.0F - bw / 2.toFloat(),
               stripY - bh / 2.toFloat(),
               -hx + 2.0F * hx * (rk + 1).toFloat() / 6.0F + bw / 2.toFloat(),
               stripY + bh / 2.toFloat(),
               -proud,
               -0.006F,
               0.2F,
               false,
               256,
               null
            )
            FlightDisplays.HousingBuilder.box$default(
               b, q, y - bw / 2.toFloat(), -stripY - bh / 2.toFloat(), y + bw / 2.toFloat(), -stripY + bh / 2.toFloat(), -proud, -0.006F, 0.2F, false, 256, null
            )
         }

         for (int k = 0; k < 6; k++) {
            val var31: Float = hy - 2.0F * hy * (var29 + 1) / 7.0F
            FlightDisplays.HousingBuilder.box$default(
               b,
               q,
               stripX - bh / 2.toFloat(),
               hy - 2.0F * hy * (var29 + 1).toFloat() / 7.0F - bw / 2.toFloat(),
               stripX + bh / 2.toFloat(),
               hy - 2.0F * hy * (var29 + 1).toFloat() / 7.0F + bw / 2.toFloat(),
               -proud,
               -0.006F,
               0.2F,
               false,
               256,
               null
            )
            FlightDisplays.HousingBuilder.box$default(
               b, q, -stripX - bh / 2.toFloat(), var31 - bw / 2.toFloat(), -stripX + bh / 2.toFloat(), var31 + bw / 2.toFloat(), -proud, -0.006F, 0.2F, false, 256, null
            )
         }

         val var30: Float = ref * 0.09F

         val var20: FloatArray
         for (float sx : var20) {
            val var24: FloatArray
            for (float sy : var24) {
               FlightDisplays.HousingBuilder.box$default(
                  b,
                  q,
                  sx * stripX - var30,
                  sy * stripY - var30 * 1.6F,
                  sx * stripX + var30,
                  sy * stripY + var30 * 1.6F,
                  -proud - 0.002F,
                  -0.006F,
                  0.17F,
                  false,
                  256,
                  null
               )
            }
         }
      }

      return b.build()
   }

   private fun emitHousingMesh(
      consumer: VertexConsumer,
      matrix: Matrix4f,
      normalMatrix: Matrix3f,
      mesh: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh,
      light: Int
   ) {
      val n: Vector3f = scratchNormal

      for (int i = 0; i < mesh.getVertexCount(); i++) {
         val p3: Int = i * 3
         val p2: Int = i * 2
         n.set(mesh.getNorm()[p3], mesh.getNorm()[p3 + 1], mesh.getNorm()[p3 + 2])
         normalMatrix.transform(n)
         val g: Int = mesh.getShade()[i]
         consumer.vertex(matrix, mesh.getPos()[p3], mesh.getPos()[p3 + 1], mesh.getPos()[p3 + 2])
            .color(g, g, g, 255)
            .uv(mesh.getUv()[p2], mesh.getUv()[p2 + 1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex()
      }
   }

   private fun create(location: ResourceLocation): RenderTarget {
      val target: TextureTarget = TextureTarget(512, 512, false, Minecraft.ON_OSX)
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F)
      target.setFilterMode(9729)
      Minecraft.getInstance().textureManager.register(location, FlightDisplays.TargetTexture(target as RenderTarget))
      return target as RenderTarget
   }

   private fun planform(resource: FlightDisplaysResource): Array<DoubleArray>? {
      if (planformSource != resource) {
         planformSource = resource
         val var26: Array<DoubleArray>
         if (resource.planform == null) {
            var26 = null
         } else {
            val `$this$toTypedArray$iv`: Array<Any> = resource.planform as Array<Any>
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               run label52@{
                  val it: DoubleArray = `element$iv$iv` as DoubleArray
                  if ((`element$iv$iv` as DoubleArray).length >= 4) {
                     val `$this$all$iv`: DoubleArray = it
                     var var14: Int = 0
                     val var15: Int = it.length

                     while (true) {
                        if (var14 >= var15) {
                           var10000 = true
                           break
                        }

                        if (java.lang.Double.isInfinite(`$this$all$iv`[var14]) || java.lang.Double.isNaN(`$this$all$iv`[var14])) {
                           var10000 = false
                           break
                        }

                        var14++
                     }

                     if (var10000) {
                        var25 = true
                        return@label52
                     }
                  }

                  var25 = false
               }

               if (var25) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            var26 = (`destination$iv$iv` as java.util.List).toArray(new double[0][])
         }

         planformCache = var26
      }

      return planformCache
   }

   private fun paint(
      target: RenderTarget,
      spec: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec,
      state: FlightDisplayState,
      radar: RadarDisplayState,
      stores: StoresDisplayState,
      rwr: RwrDisplayState
   ) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index -1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:64)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:70)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:266)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:361)
      //   at java.base/java.util.ArrayList.remove(ArrayList.java:504)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 003: astore 7
      // 005: invokestatic com/mojang/blaze3d/systems/RenderSystem.assertOnRenderThread ()V
      // 008: ldc_w 512.0
      // 00b: fstore 8
      // 00d: invokestatic com/mojang/blaze3d/systems/RenderSystem.backupProjectionMatrix ()V
      // 010: invokestatic com/mojang/blaze3d/systems/RenderSystem.getModelViewStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 013: astore 9
      // 015: aload 9
      // 017: invokevirtual com/mojang/blaze3d/vertex/PoseStack.pushPose ()V
      // 01a: sipush 3089
      // 01d: invokestatic org/lwjgl/opengl/GL11.glIsEnabled (I)Z
      // 020: istore 10
      // 022: nop
      // 023: aload 1
      // 024: getstatic net/minecraft/client/Minecraft.ON_OSX Z
      // 027: invokevirtual com/mojang/blaze3d/pipeline/RenderTarget.clear (Z)V
      // 02a: aload 1
      // 02b: bipush 1
      // 02c: invokevirtual com/mojang/blaze3d/pipeline/RenderTarget.bindWrite (Z)V
      // 02f: new org/joml/Matrix4f
      // 032: dup
      // 033: invokespecial org/joml/Matrix4f.<init> ()V
      // 036: fconst_0
      // 037: fload 8
      // 039: fload 8
      // 03b: fconst_0
      // 03c: ldc_w 1000.0
      // 03f: ldc_w 3000.0
      // 042: invokevirtual org/joml/Matrix4f.setOrtho (FFFFFF)Lorg/joml/Matrix4f
      // 045: getstatic com/mojang/blaze3d/vertex/VertexSorting.ORTHOGRAPHIC_Z Lcom/mojang/blaze3d/vertex/VertexSorting
      // 048: invokestatic com/mojang/blaze3d/systems/RenderSystem.setProjectionMatrix (Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexSorting;)V
      // 04b: aload 9
      // 04d: invokevirtual com/mojang/blaze3d/vertex/PoseStack.setIdentity ()V
      // 050: aload 9
      // 052: fconst_0
      // 053: fconst_0
      // 054: ldc_w -2000.0
      // 057: invokevirtual com/mojang/blaze3d/vertex/PoseStack.translate (FFF)V
      // 05a: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 05d: invokestatic com/mojang/blaze3d/systems/RenderSystem.disableDepthTest ()V
      // 060: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableBlend ()V
      // 063: invokestatic com/mojang/blaze3d/systems/RenderSystem.defaultBlendFunc ()V
      // 066: invokestatic com/mojang/blaze3d/vertex/Tesselator.getInstance ()Lcom/mojang/blaze3d/vertex/Tesselator
      // 069: invokevirtual com/mojang/blaze3d/vertex/Tesselator.getBuilder ()Lcom/mojang/blaze3d/vertex/BufferBuilder
      // 06c: invokestatic net/minecraft/client/renderer/MultiBufferSource.immediate (Lcom/mojang/blaze3d/vertex/BufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource
      // 06f: astore 11
      // 071: new net/minecraft/client/gui/GuiGraphics
      // 074: dup
      // 075: aload 7
      // 077: aload 11
      // 079: invokespecial net/minecraft/client/gui/GuiGraphics.<init> (Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V
      // 07c: astore 12
      // 07e: nop
      // 07f: aload 12
      // 081: bipush 0
      // 082: bipush 0
      // 083: sipush 512
      // 086: sipush 512
      // 089: aload 2
      // 08a: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 08d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette.getBackground ()I
      // 090: invokevirtual net/minecraft/client/gui/GuiGraphics.fill (IIIII)V
      // 093: aload 0
      // 094: aload 2
      // 095: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getAspectBucket ()I
      // 098: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays.aspectTransform$superbwarfare (I)Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform
      // 09b: astore 13
      // 09d: aload 13
      // 09f: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleX ()F
      // 0a2: fconst_1
      // 0a3: fcmpg
      // 0a4: ifne 0ab
      // 0a7: bipush 1
      // 0a8: goto 0ac
      // 0ab: bipush 0
      // 0ac: ifeq 0c1
      // 0af: aload 13
      // 0b1: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleY ()F
      // 0b4: fconst_1
      // 0b5: fcmpg
      // 0b6: ifne 0bd
      // 0b9: bipush 1
      // 0ba: goto 0be
      // 0bd: bipush 0
      // 0be: ifne 0c5
      // 0c1: bipush 1
      // 0c2: goto 0c6
      // 0c5: bipush 0
      // 0c6: istore 14
      // 0c8: iload 14
      // 0ca: ifeq 126
      // 0cd: aload 12
      // 0cf: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0d2: invokevirtual com/mojang/blaze3d/vertex/PoseStack.pushPose ()V
      // 0d5: aload 12
      // 0d7: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0da: fload 8
      // 0dc: fconst_2
      // 0dd: fdiv
      // 0de: fload 8
      // 0e0: fconst_2
      // 0e1: fdiv
      // 0e2: fconst_0
      // 0e3: invokevirtual com/mojang/blaze3d/vertex/PoseStack.translate (FFF)V
      // 0e6: aload 12
      // 0e8: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0eb: aload 13
      // 0ed: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleX ()F
      // 0f0: aload 13
      // 0f2: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleY ()F
      // 0f5: fconst_1
      // 0f6: invokevirtual com/mojang/blaze3d/vertex/PoseStack.scale (FFF)V
      // 0f9: aload 12
      // 0fb: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0fe: fload 8
      // 100: fneg
      // 101: fconst_2
      // 102: fdiv
      // 103: fload 8
      // 105: fneg
      // 106: fconst_2
      // 107: fdiv
      // 108: fconst_0
      // 109: invokevirtual com/mojang/blaze3d/vertex/PoseStack.translate (FFF)V
      // 10c: getstatic com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw
      // 10f: aload 13
      // 111: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleX ()F
      // 114: aload 13
      // 116: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getScaleY ()F
      // 119: aload 13
      // 11b: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getOffsetX ()F
      // 11e: aload 13
      // 120: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$AspectTransform.getOffsetY ()F
      // 123: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.setScissorTransform (FFFF)V
      // 126: nop
      // 127: aload 2
      // 128: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getKind ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPageKind
      // 12b: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$WhenMappings.$EnumSwitchMapping$0 [I
      // 12e: swap
      // 12f: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayPageKind.ordinal ()I
      // 132: iaload
      // 133: tableswitch 298 1 13 65 65 65 65 104 126 148 170 192 214 235 255 275
      // 174: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AirlinerDisplayPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AirlinerDisplayPainter
      // 177: aload 12
      // 179: aload 2
      // 17a: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getKind ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPageKind
      // 17d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayPageKind.getAirliner ()Lcom/atsuishio/superbwarfare/client/flightdisplay/AirlinerDisplayPainter$Page
      // 180: dup
      // 181: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 184: aload 3
      // 185: bipush 1
      // 186: aload 2
      // 187: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 18a: aload 2
      // 18b: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getAirlinerFailures ()Z
      // 18e: aload 2
      // 18f: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 192: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme.getEngineCount ()I
      // 195: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AirlinerDisplayPainter.paint (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/AirlinerDisplayPainter$Page;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;ZI)V
      // 198: goto 26f
      // 19b: getstatic com/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter
      // 19e: aload 12
      // 1a0: aload 4
      // 1a2: bipush 1
      // 1a3: aload 2
      // 1a4: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 1a7: aload 2
      // 1a8: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 1ab: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter.paint (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 1ae: goto 26f
      // 1b1: getstatic com/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter
      // 1b4: aload 12
      // 1b6: aload 4
      // 1b8: bipush 1
      // 1b9: aload 2
      // 1ba: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 1bd: aload 2
      // 1be: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 1c1: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayPainter.paintPpi (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/RadarDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 1c4: goto 26f
      // 1c7: getstatic com/atsuishio/superbwarfare/client/flightdisplay/StoresDisplayPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/StoresDisplayPainter
      // 1ca: aload 12
      // 1cc: aload 5
      // 1ce: bipush 1
      // 1cf: aload 2
      // 1d0: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 1d3: aload 2
      // 1d4: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 1d7: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/StoresDisplayPainter.paint (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/StoresDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 1da: goto 26f
      // 1dd: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 1e0: aload 12
      // 1e2: aload 6
      // 1e4: aload 2
      // 1e5: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 1e8: aload 2
      // 1e9: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 1ec: bipush 0
      // 1ed: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintRwr (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/RwrDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;Z)V
      // 1f0: goto 26f
      // 1f3: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 1f6: aload 12
      // 1f8: aload 6
      // 1fa: aload 2
      // 1fb: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 1fe: aload 2
      // 1ff: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 202: bipush 1
      // 203: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintRwr (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/RwrDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;Z)V
      // 206: goto 26f
      // 209: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 20c: aload 12
      // 20e: aload 3
      // 20f: bipush 1
      // 210: aload 2
      // 211: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 214: aload 2
      // 215: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 218: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintHeliPfd (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 21b: goto 26f
      // 21e: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 221: aload 12
      // 223: aload 3
      // 224: aload 2
      // 225: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 228: aload 2
      // 229: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 22c: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintEngine (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 22f: goto 26f
      // 232: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 235: aload 12
      // 237: aload 3
      // 238: aload 2
      // 239: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 23c: aload 2
      // 23d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 240: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintRotor (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 243: goto 26f
      // 246: getstatic com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter
      // 249: aload 12
      // 24b: aload 3
      // 24c: aload 6
      // 24e: bipush 1
      // 24f: aload 2
      // 250: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 253: aload 2
      // 254: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 257: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/AvionicsPagesPainter.paintHsi (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/RwrDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 25a: goto 26f
      // 25d: getstatic com/atsuishio/superbwarfare/client/flightdisplay/PrimaryFlightDisplayPainter.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/PrimaryFlightDisplayPainter
      // 260: aload 12
      // 262: aload 3
      // 263: bipush 1
      // 264: aload 2
      // 265: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getPalette ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette
      // 268: aload 2
      // 269: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays$RenderSpec.getTheme ()Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme
      // 26c: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/PrimaryFlightDisplayPainter.paint (Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;ILcom/atsuishio/superbwarfare/client/flightdisplay/DisplayPalette;Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayTheme;)V
      // 26f: iload 14
      // 271: ifeq 282
      // 274: aload 12
      // 276: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 279: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 27c: getstatic com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw
      // 27f: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.resetScissorTransform ()V
      // 282: goto 29d
      // 285: astore 15
      // 287: iload 14
      // 289: ifeq 29a
      // 28c: aload 12
      // 28e: invokevirtual net/minecraft/client/gui/GuiGraphics.pose ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 291: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 294: getstatic com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw
      // 297: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.resetScissorTransform ()V
      // 29a: aload 15
      // 29c: athrow
      // 29d: aload 12
      // 29f: invokevirtual net/minecraft/client/gui/GuiGraphics.flush ()V
      // 2a2: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays.paintsLogged I
      // 2a5: bipush 3
      // 2a6: if_icmpge 314
      // 2a9: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays.paintsLogged I
      // 2ac: istore 15
      // 2ae: iload 15
      // 2b0: bipush 1
      // 2b1: iadd
      // 2b2: putstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays.paintsLogged I
      // 2b5: bipush 4
      // 2b6: invokestatic org/lwjgl/BufferUtils.createByteBuffer (I)Ljava/nio/ByteBuffer
      // 2b9: astore 15
      // 2bb: sipush 256
      // 2be: sipush 384
      // 2c1: bipush 1
      // 2c2: bipush 1
      // 2c3: sipush 6408
      // 2c6: sipush 5121
      // 2c9: aload 15
      // 2cb: invokestatic org/lwjgl/opengl/GL11.glReadPixels (IIIIIILjava/nio/ByteBuffer;)V
      // 2ce: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplays.LOGGER Lorg/apache/logging/log4j/Logger
      // 2d1: ldc_w "Flight display painted: texture id {} centre-top pixel rgba {} {} {} {}"
      // 2d4: aload 1
      // 2d5: invokevirtual com/mojang/blaze3d/pipeline/RenderTarget.getColorTextureId ()I
      // 2d8: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 2db: aload 15
      // 2dd: bipush 0
      // 2de: invokevirtual java/nio/ByteBuffer.get (I)B
      // 2e1: sipush 255
      // 2e4: iand
      // 2e5: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 2e8: aload 15
      // 2ea: bipush 1
      // 2eb: invokevirtual java/nio/ByteBuffer.get (I)B
      // 2ee: sipush 255
      // 2f1: iand
      // 2f2: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 2f5: aload 15
      // 2f7: bipush 2
      // 2f8: invokevirtual java/nio/ByteBuffer.get (I)B
      // 2fb: sipush 255
      // 2fe: iand
      // 2ff: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 302: aload 15
      // 304: bipush 3
      // 305: invokevirtual java/nio/ByteBuffer.get (I)B
      // 308: sipush 255
      // 30b: iand
      // 30c: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 30f: invokeinterface org/apache/logging/log4j/Logger.info (Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V 7
      // 314: getstatic com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw
      // 317: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.resetScissorTransform ()V
      // 31a: invokestatic com/mojang/blaze3d/systems/RenderSystem.disableScissor ()V
      // 31d: iload 10
      // 31f: ifeq 328
      // 322: sipush 3089
      // 325: invokestatic org/lwjgl/opengl/GL11.glEnable (I)V
      // 328: aload 9
      // 32a: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 32d: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 330: invokestatic com/mojang/blaze3d/systems/RenderSystem.restoreProjectionMatrix ()V
      // 333: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableDepthTest ()V
      // 336: aload 7
      // 338: invokevirtual net/minecraft/client/Minecraft.getMainRenderTarget ()Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 33b: bipush 1
      // 33c: invokevirtual com/mojang/blaze3d/pipeline/RenderTarget.bindWrite (Z)V
      // 33f: goto 372
      // 342: astore 11
      // 344: getstatic com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw
      // 347: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/DisplayDraw.resetScissorTransform ()V
      // 34a: invokestatic com/mojang/blaze3d/systems/RenderSystem.disableScissor ()V
      // 34d: iload 10
      // 34f: ifeq 358
      // 352: sipush 3089
      // 355: invokestatic org/lwjgl/opengl/GL11.glEnable (I)V
      // 358: aload 9
      // 35a: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 35d: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 360: invokestatic com/mojang/blaze3d/systems/RenderSystem.restoreProjectionMatrix ()V
      // 363: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableDepthTest ()V
      // 366: aload 7
      // 368: invokevirtual net/minecraft/client/Minecraft.getMainRenderTarget ()Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 36b: bipush 1
      // 36c: invokevirtual com/mojang/blaze3d/pipeline/RenderTarget.bindWrite (Z)V
      // 36f: aload 11
      // 371: athrow
      // 372: return
   }

   @JvmStatic
   fun `geometryCache$lambda$9`(it: DefaultVehicleResource.FlightDisplaysResource.Display): FlightDisplays.CachedDisplayGeometry {
      return FlightDisplays.CachedDisplayGeometry.Companion.build(it)
   }

   internal data class AspectTransform(scaleX: Float, scaleY: Float, offsetX: Float, offsetY: Float) {
      public final val scaleX: Float
      public final val scaleY: Float
      public final val offsetX: Float
      public final val offsetY: Float

      init {
         this.scaleX = scaleX
         this.scaleY = scaleY
         this.offsetX = offsetX
         this.offsetY = offsetY
      }

      public operator fun component1(): Float {
         return this.scaleX
      }

      public operator fun component2(): Float {
         return this.scaleY
      }

      public operator fun component3(): Float {
         return this.offsetX
      }

      public operator fun component4(): Float {
         return this.offsetY
      }

      public fun copy(scaleX: Float = this.scaleX, scaleY: Float = this.scaleY, offsetX: Float = this.offsetX, offsetY: Float = this.offsetY): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.AspectTransform {
         return FlightDisplays.AspectTransform(scaleX, scaleY, offsetX, offsetY)
      }

      public override fun toString(): String {
         return "AspectTransform(scaleX=${this.scaleX}, scaleY=${this.scaleY}, offsetX=${this.offsetX}, offsetY=${this.offsetY})"
      }

      public override fun hashCode(): Int {
         return ((java.lang.Float.hashCode(this.scaleX) * 31 + java.lang.Float.hashCode(this.scaleY)) * 31 + java.lang.Float.hashCode(this.offsetX)) * 31
            + java.lang.Float.hashCode(this.offsetY)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FlightDisplays.AspectTransform) {
            return false
         } else {
            val var2: FlightDisplays.AspectTransform = other as FlightDisplays.AspectTransform
            if (java.lang.Float.compare(this.scaleX, (other as FlightDisplays.AspectTransform).scaleX) != 0) {
               return false
            } else if (java.lang.Float.compare(this.scaleY, var2.scaleY) != 0) {
               return false
            } else if (java.lang.Float.compare(this.offsetX, var2.offsetX) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.offsetY, var2.offsetY) == 0
            }
         }
      }
   }

      internal class CachedDisplayGeometry(quad: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad,
      aspectBucket: Int,
      flatScreenVerts: FloatArray,
      housingFull: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh,
      housingLean: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh
   ) {
      public final val quad: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad
      public final val aspectBucket: Int
      public final val flatScreenVerts: FloatArray
      private final val housingFull: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh
      private final val housingLean: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh
      private final var crtCached: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh?

      init {
         this.quad = quad
         this.aspectBucket = aspectBucket
         this.flatScreenVerts = flatScreenVerts
         this.housingFull = housingFull
         this.housingLean = housingLean
      }

      public fun housing(buttons: Boolean): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh {
         return if (buttons) this.housingFull else this.housingLean
      }

      public fun crtMesh(): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CrtMesh {
         var var10000: FlightDisplays.CrtMesh = this.crtCached
         if (this.crtCached == null) {
            val var1: FlightDisplays.CrtMesh = FlightDisplays.access$buildCrtMesh(FlightDisplays.INSTANCE, this.quad)
            this.crtCached = var1
            var10000 = var1
         }

         return var10000
      }

      public companion object {
         public fun build(d: Display): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CachedDisplayGeometry? {
            val var10000: FlightDisplays.Quad = FlightDisplays.Quad.Companion.of(d)
            return if (var10000 == null)
               null
               else
               FlightDisplays.CachedDisplayGeometry(
                  var10000,
                  FlightDisplays.INSTANCE.quantizeAspect$superbwarfare(var10000.getHalf() / var10000.getHalfHeight()),
                  FlightDisplays.access$buildFlatScreen(FlightDisplays.INSTANCE, var10000),
                  FlightDisplays.access$buildHousingMesh(FlightDisplays.INSTANCE, var10000, true),
                  FlightDisplays.access$buildHousingMesh(FlightDisplays.INSTANCE, var10000, false)
               )
         }
      }
   }

   internal class CrtMesh(vertexCount: Int,
      glassPos: FloatArray,
      rasterPos: FloatArray,
      rasterUv: FloatArray,
      bloomPos: FloatArray,
      sheenPos: FloatArray,
      sheenAlpha: FloatArray
   ) {
      public final val vertexCount: Int
      public final val glassPos: FloatArray
      public final val rasterPos: FloatArray
      public final val rasterUv: FloatArray
      public final val bloomPos: FloatArray
      public final val sheenPos: FloatArray
      public final val sheenAlpha: FloatArray

      init {
         this.vertexCount = vertexCount
         this.glassPos = glassPos
         this.rasterPos = rasterPos
         this.rasterUv = rasterUv
         this.bloomPos = bloomPos
         this.sheenPos = sheenPos
         this.sheenAlpha = sheenAlpha
      }
   }

   private class DrawItem(geom: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CachedDisplayGeometry? = null,
      texture: ResourceLocation? = null,
      drawHousing: Boolean = false,
      crt: Boolean = false
   ) {
      public final var geom: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.CachedDisplayGeometry?
         internal set

      public final var texture: ResourceLocation?
         internal set

      public final var drawHousing: Boolean
         internal set

      public final var crt: Boolean
         internal set

      init {
         this.geom = geom
         this.texture = texture
         this.drawHousing = drawHousing
         this.crt = crt
      }

      fun DrawItem() {
         this(null, null, false, false, 15, null)
      }
   }

   private class HousingBuilder {
      private final var count: Int
      private final var pos: FloatArray = new float[3072]
      private final var norm: FloatArray = new float[3072]
      private final var uv: FloatArray = new float[2048]
      private final var shade: IntArray = new int[1024]

      private fun ensure(extra: Int) {
         val need: Int = this.count + extra
         if (this.count + extra > this.shade.length) {
            var cap: Int = this.shade.length

            while (cap < need) {
               cap *= 2
            }

            var var10001: FloatArray = Arrays.copyOf(this.pos, cap * 3)
            this.pos = var10001
            var10001 = Arrays.copyOf(this.norm, cap * 3)
            this.norm = var10001
            var10001 = Arrays.copyOf(this.uv, cap * 2)
            this.uv = var10001
            val var6: IntArray = Arrays.copyOf(this.shade, cap)
            this.shade = var6
         }
      }

      public fun quad(a: Vector3f, b: Vector3f, c: Vector3f, d: Vector3f, normal: Vector3f, grey: Float) {
         this.ensure(4)
         val g: Int = RangesKt.coerceIn((int)(grey * 255.toFloat() / 0.2F), 0, 255)
         val pts: Array<Vector3f> = new Vector3f[]{a, b, c, d}
         val var15: FloatArray = new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F}

         for (int k = 0; k < 4; k++) {
            val p: Vector3f = pts[var16]
            val p3: Int = this.count * 3
            val p2: Int = this.count * 2
            this.pos[p3] = p.x
            this.pos[p3 + 1] = p.y
            this.pos[p3 + 2] = p.z
            this.norm[p3] = normal.x
            this.norm[p3 + 1] = normal.y
            this.norm[p3 + 2] = normal.z
            this.uv[p2] = var15[var16 * 2]
            this.uv[p2 + 1] = var15[var16 * 2 + 1]
            this.shade[this.count] = g
            val var14: Int = this.count++
         }
      }

      public fun rect(
         q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad,
         x0: Float,
         y0: Float,
         x1: Float,
         y1: Float,
         back: Float,
         n: Vector3f,
         grey: Float
      ) {
         this.quad(q.point(x0, y1, back), q.point(x0, y0, back), q.point(x1, y0, back), q.point(x1, y1, back), n, grey)
      }

      public fun box(
         q: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad,
         x0: Float,
         y0: Float,
         x1: Float,
         y1: Float,
         front: Float,
         back: Float,
         grey: Float,
         frontFace: Boolean = true
      ) {
         val b: Array<Vector3f> = new Vector3f[]{q.point(x0, y1, front), q.point(x1, y1, front), q.point(x1, y0, front), q.point(x0, y0, front)}
         val var12: Array<Vector3f> = new Vector3f[]{q.point(x0, y1, back), q.point(x1, y1, back), q.point(x1, y0, back), q.point(x0, y0, back)}
         if (frontFace) {
            this.quad(b[0], b[3], b[2], b[1], Vector3f(q.getNormal() as Vector3fc), grey)
         }

         var var10001: Vector3f = var12[0]
         var var10002: Vector3f = var12[1]
         var var10003: Vector3f = var12[2]
         var var10004: Vector3f = var12[3]
         var var10005: Vector3f = Vector3f(q.getNormal() as Vector3fc).negate()
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.8F)
         this.quad(b[0], b[1], var12[1], var12[0], Vector3f(q.getUp() as Vector3fc), grey)
         var10001 = b[3]
         var10002 = var12[3]
         var10003 = var12[2]
         var10004 = b[2]
         var10005 = Vector3f(q.getUp() as Vector3fc).negate()
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.85F)
         this.quad(b[1], b[2], var12[2], var12[1], Vector3f(q.getRight() as Vector3fc), grey * 0.9F)
         var10001 = b[0]
         var10002 = var12[0]
         var10003 = var12[3]
         var10004 = b[3]
         var10005 = Vector3f(q.getRight() as Vector3fc).negate()
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.9F)
      }

      public fun build(): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.HousingMesh {
         val var10002: Int = this.count
         val var10003: FloatArray = Arrays.copyOf(this.pos, this.count * 3)
         val var10004: FloatArray = Arrays.copyOf(this.norm, this.count * 3)
         val var10005: FloatArray = Arrays.copyOf(this.uv, this.count * 2)
         val var10006: IntArray = Arrays.copyOf(this.shade, this.count)
         return FlightDisplays.HousingMesh(var10002, var10003, var10004, var10005, var10006)
      }
   }

   internal class HousingMesh(vertexCount: Int, pos: FloatArray, norm: FloatArray, uv: FloatArray, shade: IntArray) {
      public final val vertexCount: Int
      public final val pos: FloatArray
      public final val norm: FloatArray
      public final val uv: FloatArray
      public final val shade: IntArray

      init {
         this.vertexCount = vertexCount
         this.pos = pos
         this.norm = norm
         this.uv = uv
         this.shade = shade
      }
   }

   private class LiveSlot(index: Int, texture: ResourceLocation, target: RenderTarget) {
      public final val index: Int
      public final val texture: ResourceLocation
      public final val target: RenderTarget

      init {
         this.index = index
         this.texture = texture
         this.target = target
      }
   }

   internal enum class Page(radar: Boolean, palette: DisplayPalette, stores: Boolean = false, airliner: AirlinerDisplayPainter.Page? = null) {
      PFD_LCD(false, DisplayPalette.LCD, false, null, 12, null),
      PFD_CRT(false, DisplayPalette.CRT, false, null, 12, null),
      RADAR_LCD(true, DisplayPalette.LCD, false, null, 12, null),
      RADAR_CRT(true, DisplayPalette.CRT, false, null, 12, null),
      STORES_LCD(false, DisplayPalette.LCD, true, null, 8, null),
      STORES_CRT(false, DisplayPalette.CRT, true, null, 8, null),
      EADI_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EADI, 4, null),
      EADI_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EADI, 4, null),
      EHSI_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EHSI, 4, null),
      EHSI_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EHSI, 4, null),
      EICAS_UPPER_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EICAS_UPPER, 4, null),
      EICAS_UPPER_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EICAS_UPPER, 4, null),
      EICAS_LOWER_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EICAS_LOWER, 4, null),
      EICAS_LOWER_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EICAS_LOWER, 4, null)
      public final val radar: Boolean
      public final val palette: DisplayPalette
      public final val stores: Boolean
      public final val airliner: AirlinerDisplayPainter.Page?
      public final val liveTexture: ResourceLocation
      public final val stillTexture: ResourceLocation
      @JvmStatic
      public FlightDisplays.Page.Companion Companion = FlightDisplays.Page.Companion(null);

      init {
         this.radar = radar
         this.palette = palette
         this.stores = stores
         this.airliner = airliner
         var var10001: Mod.Companion = Mod.Companion
         var var10002: java.lang.String = this.name().toLowerCase(Locale.ROOT)
         this.liveTexture = var10001.loc("dynamic/flight_display_live_$var10002")
         var10001 = Mod.Companion
         var10002 = this.name().toLowerCase(Locale.ROOT)
         this.stillTexture = var10001.loc("dynamic/flight_display_still_$var10002")
      }

      @JvmStatic
      fun getEntries(): EnumEntries<FlightDisplays.Page> {
         return $ENTRIES
      }

      public companion object {
         public fun of(d: Display): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Page {
            val crt: Boolean = DisplayPalette.Companion.of$default(DisplayPalette.Companion, d.style, false, 2, null).getCrt()
            return if (StringsKt.equals(d.kind, "EADI", true))
               (if (crt) FlightDisplays.Page.EADI_CRT else FlightDisplays.Page.EADI_LCD)
               else
               (
                  if (StringsKt.equals(d.kind, "EHSI", true))
                     (if (crt) FlightDisplays.Page.EHSI_CRT else FlightDisplays.Page.EHSI_LCD)
                     else
                     (
                        if (StringsKt.equals(d.kind, "EICAS_UPPER", true))
                           (if (crt) FlightDisplays.Page.EICAS_UPPER_CRT else FlightDisplays.Page.EICAS_UPPER_LCD)
                           else
                           (
                              if (StringsKt.equals(d.kind, "EICAS_LOWER", true))
                                 (if (crt) FlightDisplays.Page.EICAS_LOWER_CRT else FlightDisplays.Page.EICAS_LOWER_LCD)
                                 else
                                 (
                                    if (!StringsKt.equals(d.kind, "RADAR", true) && !StringsKt.equals(d.kind, "RADAR_PPI", true))
                                       (
                                          if (StringsKt.equals(d.kind, "STORES", true))
                                             (if (crt) FlightDisplays.Page.STORES_CRT else FlightDisplays.Page.STORES_LCD)
                                             else
                                             (if (crt) FlightDisplays.Page.PFD_CRT else FlightDisplays.Page.PFD_LCD)
                                       )
                                       else
                                       (if (crt) FlightDisplays.Page.RADAR_CRT else FlightDisplays.Page.RADAR_LCD)
                                 )
                           )
                     )
               )
         }
      }
   }

   internal class Quad(centre: Vector3f, normal: Vector3f, up: Vector3f, right: Vector3f, half: Float, halfHeight: Float, depth: Float) {
      public final val centre: Vector3f
      public final val normal: Vector3f
      public final val up: Vector3f
      public final val right: Vector3f
      public final val half: Float
      public final val halfHeight: Float
      public final val depth: Float

      init {
         this.centre = centre
         this.normal = normal
         this.up = up
         this.right = right
         this.half = half
         this.halfHeight = halfHeight
         this.depth = depth
      }

      public fun point(sx: Float, sy: Float, back: Float): Vector3f {
         val var10000: Vector3f = Vector3f(this.centre as Vector3fc)
            .add(Vector3f(this.right as Vector3fc).mul(sx) as Vector3fc)
            .add(Vector3f(this.up as Vector3fc).mul(sy) as Vector3fc)
            .sub(Vector3f(this.normal as Vector3fc).mul(back) as Vector3fc)
         return var10000
      }

            public companion object {
         public fun of(d: Display): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.Quad? {
            var var10000: Vector3f = this.vec(d.center)
            if (var10000 == null) {
               return null
            } else {
               var10000 = this.vec(d.normal)
               if (var10000 != null) {
                  var10000 = if (var10000.lengthSquared() > 1.0E-6F) var10000 else null
                  if (var10000 != null) {
                     var10000 = var10000.normalize()
                     if (var10000 != null) {
                        var10000 = this.vec(d.up)
                        if (var10000 == null) {
                           return null
                        }

                        val var16: Vector3f = var10000.sub(Vector3f(var10000 as Vector3fc).mul(var10000.dot(var10000 as Vector3fc)) as Vector3fc)
                        var10000 = if (var16.lengthSquared() > 1.0E-6F) var16 else null
                        if (var10000 != null) {
                           var10000 = var10000.normalize()
                           if (var10000 != null) {
                              if (d.width > 0.01 && d.width < 2.0) {
                                 run label65@{
                                    if (d.height != null) {
                                       val var9: java.lang.Double = d.height
                                       val it: Double = d.height.toDouble()
                                       val var24: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var9 else null
                                       if (var24 != null) {
                                          var25 = var24
                                          return@label65
                                       }
                                    }

                                    var25 = d.width
                                 }

                                 if (var25 > 0.01 && var25 < 2.0) {
                                    val r: Vector3f = Vector3f(var10000 as Vector3fc).cross(var10000 as Vector3fc).normalize()
                                    return FlightDisplays.Quad(
                                       var10000,
                                       var10000,
                                       var10000,
                                       r,
                                       (d.width / 2).toFloat(),
                                       (var25 / 2).toFloat(),
                                       RangesKt.coerceIn(d.depth.toFloat(), 0.005F, 0.2F)
                                    )
                                 }

                                 return null
                              }

                              return null
                           }
                        }

                        return null
                     }
                  }
               }

               return null
            }
         }

         private fun vec(a: DoubleArray?): Vector3f? {
            if (a != null) {
               var var18: Boolean
               run label47@{
                  if (a.length == 3) {
                     val `$this$all$iv`: DoubleArray = a
                     var var8: Int = 0
                     val var9: Int = a.length

                     while (true) {
                        if (var8 >= var9) {
                           var18 = true
                           break
                        }

                        if (java.lang.Double.isInfinite(`$this$all$iv`[var8]) || java.lang.Double.isNaN(`$this$all$iv`[var8])) {
                           var18 = false
                           break
                        }

                        var8++
                     }

                     if (var18) {
                        var18 = true
                        return@label47
                     }
                  }

                  var18 = false
               }

               val var2: DoubleArray = if (var18) a else null
               if ((if (var18) a else null) != null) {
                  return Vector3f(-(var2.toFloat()[0]), var2.toFloat()[1], -(var2.toFloat()[2]))
               }
            }

            return null
         }
      }
   }

   internal data class RenderSpec(kind: DisplayPageKind,
      palette: DisplayPalette,
      theme: DisplayTheme,
      aspectBucket: Int = 20,
      airlinerFailures: Boolean = false
   ) {
      public final val kind: DisplayPageKind
      public final val palette: DisplayPalette
      public final val theme: DisplayTheme
      public final val aspectBucket: Int
      public final val airlinerFailures: Boolean

      init {
         this.kind = kind
         this.palette = palette
         this.theme = theme
         this.aspectBucket = aspectBucket
         this.airlinerFailures = airlinerFailures
      }

      public operator fun component1(): DisplayPageKind {
         return this.kind
      }

      public operator fun component2(): DisplayPalette {
         return this.palette
      }

      public operator fun component3(): DisplayTheme {
         return this.theme
      }

      public operator fun component4(): Int {
         return this.aspectBucket
      }

      public operator fun component5(): Boolean {
         return this.airlinerFailures
      }

      public fun copy(
         kind: DisplayPageKind = this.kind,
         palette: DisplayPalette = this.palette,
         theme: DisplayTheme = this.theme,
         aspectBucket: Int = this.aspectBucket,
         airlinerFailures: Boolean = this.airlinerFailures
      ): com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec {
         return FlightDisplays.RenderSpec(kind, palette, theme, aspectBucket, airlinerFailures)
      }

      public override fun toString(): String {
         return "RenderSpec(kind=${this.kind}, palette=${this.palette}, theme=${this.theme}, aspectBucket=${this.aspectBucket}, airlinerFailures=${this.airlinerFailures})"
      }

      public override fun hashCode(): Int {
         return (((this.kind.hashCode() * 31 + this.palette.hashCode()) * 31 + this.theme.hashCode()) * 31 + Integer.hashCode(this.aspectBucket)) * 31
            + java.lang.Boolean.hashCode(this.airlinerFailures)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FlightDisplays.RenderSpec) {
            return false
         } else {
            val var2: FlightDisplays.RenderSpec = other as FlightDisplays.RenderSpec
            if (this.kind != (other as FlightDisplays.RenderSpec).kind) {
               return false
            } else if (!(this.palette == var2.palette)) {
               return false
            } else if (this.theme != var2.theme) {
               return false
            } else if (this.aspectBucket != var2.aspectBucket) {
               return false
            } else {
               return this.airlinerFailures == var2.airlinerFailures
            }
         }
      }
   }

   private class StillSlot(index: Int,
      texture: ResourceLocation,
      target: RenderTarget,
      spec: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec? = null,
      lastUsed: Long = 0L
   ) {
      public final val index: Int
      public final val texture: ResourceLocation
      public final val target: RenderTarget

      public final var spec: com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays.RenderSpec?
         internal set

      public final var lastUsed: Long
         internal set

      init {
         this.index = index
         this.texture = texture
         this.target = target
         this.spec = spec
         this.lastUsed = lastUsed
      }
   }

   private class TargetTexture(target: RenderTarget) : AbstractTexture {
      private final val target: RenderTarget

      init {
         this.target = target
      }

      public open fun getId(): Int {
         return this.target.getColorTextureId()
      }

      public open fun load(manager: ResourceManager) {
      }

      public open fun releaseId() {
      }

      public open fun setFilter(blur: Boolean, mipmap: Boolean) {
         GlStateManager._bindTexture(this.getId())
         GlStateManager._texParameter(3553, 10241, 9729)
         GlStateManager._texParameter(3553, 10240, 9729)
      }
   }
}
