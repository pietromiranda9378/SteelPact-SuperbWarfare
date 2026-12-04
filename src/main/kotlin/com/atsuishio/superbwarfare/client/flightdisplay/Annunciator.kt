package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.CockpitGaugesResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.CockpitGaugesResource.Gauge
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexSorting
import com.mojang.blaze3d.vertex.PoseStack.Pose
import java.util.ArrayList
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.NoSuchElementException
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Entity
import org.apache.logging.log4j.Logger
import org.joml.Matrix4f
import org.joml.Vector3f
import org.joml.Vector3fc
import org.lwjgl.opengl.GL11

public object Annunciator {
   private final val LOGGER: Logger = Mod.LOGGER
   private final val ATLAS: ResourceLocation = Mod.Companion.loc("dynamic/annunciator_captions")
   private final val CASE_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/misc/flight_display_housing.png")
   internal const val COLS: Int = 16
   internal const val ROWS: Int = 16
   internal const val MAX_CAPTIONS: Int = 255
   private const val CELL_W: Int = 128
   private const val CELL_H: Int = 64
   private const val SIZE_W: Int = 2048
   private const val SIZE_H: Int = 1024
   private const val WHITE_CELL: Int = 0
   private const val GAP: Float = 0.0025F
   private const val MARGIN: Float = 0.004F
   private const val PROUD: Float = 0.004F
   private final var atlas: RenderTarget?
   private final val cells: HashMap<String, Int> = HashMap()
   private final val pending: LinkedHashSet<String> = LinkedHashSet()
   private final val panelCache: IdentityFitCache<CockpitGaugesResource, com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.ParsedPanels> =
      IdentityFitCache(Annunciator::panelCache$lambda$5)
      private final var whitePainted: Boolean
   private final var whiteRequested: Boolean
   private final var failed: Boolean
   private final var liveVehicleId: Int = -1
   private final var liveSeat: Int = -1
   private final var lit: Set<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition> = SetsKt.emptySet()
   private final var lastEvaluated: Long

   public fun resetResources() {
      run label17@{
         panelCache.clear()
         cells.clear()
         pending.clear()
         val old: RenderTarget = atlas
         atlas = null
         whitePainted = false
         whiteRequested = false
         failed = false
         liveVehicleId = -1
         liveSeat = -1
         lit = SetsKt.emptySet()
         lastEvaluated = 0L
         if (old != null) {
            RenderSystem.assertOnRenderThread()

            try {
               Minecraft.getInstance().textureManager.release(ATLAS)
            } catch (var3: java.lang.Throwable) {
               old.destroyBuffers()
            }

            old.destroyBuffers()
         }
      }
   }

   public fun renderTick(partialTick: Float) {
      if (!failed) {
         if (!pending.isEmpty() || whiteRequested && !whitePainted) {
            try {
               var var10000: RenderTarget = atlas
               if (atlas == null) {
                  val seat: RenderTarget = this.create()
                  atlas = seat
                  var10000 = seat
               }

               this.paint(var10000, Annunciator::renderTick$lambda$9)
            } catch (var19: java.lang.Throwable) {
               failed = true
               LOGGER.error("Annunciator panels failed; disabled for this session", var19)
               return
            }
         }

         if (BvpSettingsConfig.instrumentsStatic()) {
            liveVehicleId = -1
            liveSeat = -1
         } else {
            val var20: Minecraft = Minecraft.getInstance()
            val now: Entity = if (var20.player != null) var20.player.getVehicle() else null
            val var45: VehicleEntity = now as? VehicleEntity
            if ((now as? VehicleEntity) == null) {
               val var23: Annunciator = this
               liveVehicleId = -1
               liveSeat = -1
            } else {
               val var21: Int = FlightDisplayState.Companion.crewSeat(var45)
               val var22: Long = System.nanoTime()
               if (liveVehicleId != var45.getId() || liveSeat != var21 || var22 - lastEvaluated >= 50000000L) {
                  lastEvaluated = var22
                  val wanted: java.lang.Iterable = this.panels(var45)
                  val `$this$mapTo$iv$iv`: java.util.Collection = ArrayList()

                  for (Object element$iv$iv : $this$filter$iv) {
                     if ((`element$iv$iv` as Annunciator.Panel).getSeat() == var21) {
                        `$this$mapTo$iv$iv`.add(`element$iv$iv`)
                     }
                  }

                  val panels: java.util.List = `$this$mapTo$iv$iv` as java.util.List
                  if (!(`$this$mapTo$iv$iv` as java.util.List).isEmpty() && !var45.isWreck()) {
                     var var26: java.lang.Iterable = panels
                     var `destination$iv$ivx`: java.util.Collection = ArrayList()

                     for (Object element$iv$ivx : $this$flatMap$iv) {
                        CollectionsKt.addAll(`destination$iv$ivx`, (`element$iv$ivx` as Annunciator.Panel).getLamps())
                     }

                     var26 = `destination$iv$ivx` as java.util.List
                     `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivx` as java.util.List, 10))

                     for (Object item$iv$iv : $this$flatMap$iv) {
                        `destination$iv$ivx`.add((var40 as Annunciator.Lamp).getCondition())
                     }

                     val var25: java.util.Set = CollectionsKt.toSet(`destination$iv$ivx` as java.util.List)
                     val var46: FlightDisplayState = FlightDisplayState.Companion.sample(var45, partialTick)
                     if (var46 == null) {
                        val var33: Annunciator = this
                        liveVehicleId = -1
                        liveSeat = -1
                     } else {
                        lit = this.evaluate(
                           var46,
                           if (!var25.contains(Annunciator.Condition.RWR_LOCK) && !var25.contains(Annunciator.Condition.MISSILE_LAUNCH))
                              RwrDisplayState.STILL
                              else
                              RwrDisplayState.Companion.sample(var45, partialTick)
                        )
                        liveVehicleId = var45.getId()
                        liveSeat = var21
                     }
                  } else {
                     liveVehicleId = -1
                     liveSeat = -1
                  }
               }
            }
         }
      }
   }

   private fun evaluate(s: FlightDisplayState, rwr: RwrDisplayState): Set<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition> {
      val out: HashSet = HashSet()
      var var10001: Annunciator.Condition = Annunciator.Condition.LOW_FUEL
      var var10002: java.lang.Double = s.getFuel()
      evaluate$on(out, var10001, (var10002 ?: 1.0) < 0.15)
      evaluate$on(out, Annunciator.Condition.ENGINE_OUT, !s.getEngineRunning())
      evaluate$on(out, Annunciator.Condition.ENGINE_RUN, s.getEngineRunning())
      evaluate$on(out, Annunciator.Condition.DAMAGE, s.getHealth() < 0.5)
      evaluate$on(out, Annunciator.Condition.FIRE, s.getHealth() < 0.25)
      evaluate$on(out, Annunciator.Condition.RWR_LOCK, rwr.getLocked())
      evaluate$on(out, Annunciator.Condition.MISSILE_LAUNCH, rwr.getLaunch())
      val gear: java.lang.Double = s.getGear()
      if (gear != null) {
         evaluate$on(out, Annunciator.Condition.GEAR_DOWN, gear >= 0.99)
         evaluate$on(out, Annunciator.Condition.GEAR_UP, gear <= 0.01)
         evaluate$on(out, Annunciator.Condition.GEAR_TRANSIT, gear > 0.01 && gear < 0.99)
      }

      run label137@{
         var10001 = Annunciator.Condition.STALL
         var10002 = s.getAngleOfAttack()
         evaluate$on(out, var10001, (var10002 ?: 0.0) > 18.0 && s.getSpeedKmh() > 60.0)
         var10001 = Annunciator.Condition.OVER_G
         var10002 = s.getLiftG()
         evaluate$on(out, var10001, Math.abs(var10002 ?: 1.0) > 8.0)
         var10001 = Annunciator.Condition.OVERSPEED
         var10002 = s.getMach()
         evaluate$on(out, var10001, (var10002 ?: 0.0) > 1.9)
         var10001 = Annunciator.Condition.LOW_ALT
         var10002 = s.getRadarAltitude()
         if ((var10002 ?: 1000.0) < 60.0 && s.getSpeedKmh() > 60.0) {
            var10002 = s.getGear()
            if ((var10002 ?: 1.0) < 0.99) {
               var18 = true
               return@label137
            }
         }

         var18 = false
      }

      evaluate$on(out, var10001, var18)
      evaluate$on(out, Annunciator.Condition.AFTERBURNER, s.getAfterburner())
      evaluate$on(out, Annunciator.Condition.AIRBRAKE, s.getAirbrake() > 0.3)
      val rotor: java.lang.Double = s.getRotorRpm()
      if (rotor != null && s.getEngineRunning()) {
         evaluate$on(out, Annunciator.Condition.ROTOR_RPM_LOW, rotor < 0.9)
         evaluate$on(out, Annunciator.Condition.ROTOR_RPM_HIGH, rotor > 1.1)
      }

      run label126@{
         var10001 = Annunciator.Condition.TORQUE_HIGH
         var10002 = s.getTorque()
         evaluate$on(out, var10001, (var10002 ?: 0.0) > 1.0)
         var10001 = Annunciator.Condition.AMMO_LOW
         label125@
         if (s.getAmmo() != null) {
            val var20: Int = s.getAmmo()
            if (var20 != null) {
               if (var20 == Integer.MAX_VALUE) {
                  break@label125
               }
            }

            if (s.getAmmo() < 50) {
               var21 = true
               return@label126
            }
         }

         var21 = false
      }

      evaluate$on(out, var10001, var21)
      return out
   }

   private fun isLit(
      panel: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel,
      lamp: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Lamp,
      live: Set<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition>,
      blink: Boolean
   ): Boolean {
      var var10000: Boolean
      label86@
      switch (Annunciator.WhenMappings.$EnumSwitchMapping$0[lamp.getCondition().ordinal()]) {
         case 1:
            var10000 = false
            break
         case 2:
            val `$this$any$ivx`: java.lang.Iterable = panel.getLamps()
            if (`$this$any$ivx` is java.util.Collection && (`$this$any$ivx` as java.util.Collection).isEmpty()) {
               var10000 = false
            } else {
               for (Object element$ivx : $this$any$ivx) {
                  if ((`element$ivx` as Annunciator.Lamp).getColour() === Annunciator.Colour.AMBER
                     && (`element$ivx` as Annunciator.Lamp).getCondition() != Annunciator.Condition.MASTER_CAUTION
                     && (`element$ivx` as Annunciator.Lamp).getCondition() != Annunciator.Condition.MASTER_WARNING
                     && live.contains((`element$ivx` as Annunciator.Lamp).getCondition())) {
                     var10000 = true
                     break@label86
                  }
               }

               var10000 = false
            }
            break
         case 3:
            val `$this$any$iv`: java.lang.Iterable = panel.getLamps()
            if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
               var10000 = false
            } else {
               for (Object element$iv : $this$any$iv) {
                  if ((`element$iv` as Annunciator.Lamp).getColour() === Annunciator.Colour.RED
                     && (`element$iv` as Annunciator.Lamp).getCondition() != Annunciator.Condition.MASTER_CAUTION
                     && (`element$iv` as Annunciator.Lamp).getCondition() != Annunciator.Condition.MASTER_WARNING
                     && live.contains((`element$iv` as Annunciator.Lamp).getCondition())) {
                     var10000 = true
                     break@label86
                  }
               }

               var10000 = false
            }
            break
         default:
            var10000 = live.contains(lamp.getCondition())
      }

      return var10000 && (!lamp.getCondition().getFlash() || blink)
   }

   private fun parsed(vehicle: VehicleEntity): com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.ParsedPanels? {
      val var10000: DefaultVehicleResource.CockpitGaugesResource = VehicleResource.getDefault(vehicle).getCockpitGauges()
      return if (var10000 == null) null else panelCache.get(var10000)
   }

   private fun panels(vehicle: VehicleEntity): List<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel> {
      val var10000: Annunciator.ParsedPanels = this.parsed(vehicle)
      if (var10000 != null) {
         val var2: java.util.List = var10000.getPanels()
         if (var2 != null) {
            return var2
         }
      }

      return CollectionsKt.emptyList()
   }

   internal fun hasGearLamp(vehicle: VehicleEntity): Boolean {
      val var10000: Annunciator.ParsedPanels = this.parsed(vehicle)
      return var10000 != null && var10000.getHasGearLamp()
   }

   public fun render(vehicle: VehicleEntity, poseStack: PoseStack, buffers: MultiBufferSource, packedLight: Int) {
      if (!failed) {
         val panels: java.util.List = this.panels(vehicle)
         if (!panels.isEmpty()) {
            val pose: Pose = poseStack.last()
            val var7: VertexConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(CASE_TEXTURE))

            for (Annunciator.Panel panel : panels) {
               this.housing(var7, pose, blink, packedLight)
            }

            if (!whitePainted) {
               whiteRequested = true
            } else {
               var var32: java.util.Set
               run label75@{
                  if (liveVehicleId == vehicle.getId()) {
                     val var10000: LocalPlayer = Minecraft.getInstance().player
                     if ((if (var10000 != null) var10000.getVehicle() else null) === vehicle) {
                        var32 = lit
                        return@label75
                     }
                  }

                  var32 = SetsKt.emptySet()
               }

               val var30: java.util.Set = var32
               val var31: Boolean = System.currentTimeMillis() / 300L % 2L == 0L
               val faces: VertexConsumer = buffers.getBuffer(RenderType.text(ATLAS))

               for (Annunciator.Panel panel : panels) {
                  val rows: Int = (panel.getLamps().size() + panel.getColumns() - 1) / panel.getColumns()
                  val lw: Float = (2 * panel.getHalfW() - 0.008F - (panel.getColumns() - 1) * 0.0025F) / panel.getColumns()
                  val lh: Float = (2 * panel.getHalfH() - 0.008F - (rows - 1) * 0.0025F) / rows
                  val var16: java.util.Iterator = panel.getLamps().iterator()
                  var var17: Int = 0

                  while (var16.hasNext()) {
                     val i: Int = var17++
                     val lamp: Annunciator.Lamp = var16.next() as Annunciator.Lamp
                     val x: Float = -panel.getHalfW() + 0.004F + i % panel.getColumns() * (lw + 0.0025F) + lw / 2
                     val y: Float = panel.getHalfH() - 0.004F - i / panel.getColumns() * (lh + 0.0025F) - lh / 2
                     val on: Boolean = this.isLit(panel, lamp, if (panel.getSeat() == liveSeat) var30 else SetsKt.emptySet(), var31)
                     var var33: Int = cells.get(lamp.getText())
                     if (var33 == null) {
                        val `$this$render_u24lambda_u2417`: Annunciator = this
                        if (cells.size() < 255) {
                           cells.put(lamp.getText(), cells.size() + 1)
                           pending.add(lamp.getText())
                        }

                        var33 = null
                     }

                     var var10002: Matrix4f = pose.pose()
                     this.quad(
                        faces,
                        var10002,
                        panel,
                        x,
                        y,
                        lw / 2.toFloat(),
                        lh / 2.toFloat(),
                        0.004F,
                        0,
                        if (on) lamp.getColour().getLit() else lamp.getColour().getDark()
                     )
                     if (var33 != null) {
                        var10002 = pose.pose()
                        this.quad(faces, var10002, panel, x, y, lw / 2.toFloat(), lh / 2.toFloat(), 0.0046F, var33, if (on) -15724536 else -7697792)
                     }
                  }
               }
            }
         }
      }
   }

   private fun quad(
      consumer: VertexConsumer,
      matrix: Matrix4f,
      p: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel,
      cx: Float,
      cy: Float,
      hw: Float,
      hh: Float,
      lift: Float,
      cell: Int,
      argb: Int
   ) {
      val u0: Float = (cell % 16).toFloat() / 16
      val v0: Float = (cell / 16).toFloat() / 16
      val du: Float = 0.0625F
      val dv: Float = 0.0625F
      val r: Int = argb shr 16 and 255
      val g: Int = argb shr 8 and 255
      val b: Int = argb and 255

      val var19: Array<FloatArray>
      for (float[] c : var19) {
         quad$emit(cx, cy, p, lift, u0, hw, du, v0, hh, dv, consumer, matrix, r, g, b, c)
      }

      val var18: <unknown>
      for (float[] c : (float[][])ArraysKt.reversedArray((Object[])var18)) {
         quad$emit(cx, cy, p, lift, u0, hw, du, v0, hh, dv, consumer, matrix, r, g, b, c)
      }
   }

   private fun housing(consumer: VertexConsumer, pose: Pose, p: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel, light: Int) {
      val w: Float = p.getHalfW()
      val h: Float = p.getHalfH()
      this.box(consumer, pose, p, -w, -h, w, h, -0.001F, p.getDepth(), light)
   }

   private fun box(
      consumer: VertexConsumer,
      pose: Pose,
      p: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel,
      x0: Float,
      y0: Float,
      x1: Float,
      y1: Float,
      front: Float,
      back: Float,
      light: Int
   ) {
      val n: Vector3f = p.getNormal()
      this.quad(
         consumer,
         pose,
         p.point(x0, y0, front),
         p.point(x1, y0, front),
         p.point(x1, y1, front),
         p.point(x0, y1, front),
         Vector3f(n as Vector3fc),
         light,
         0.07F
      )
      var var10003: Vector3f = p.point(x0, y1, back)
      var var10004: Vector3f = p.point(x1, y1, back)
      var var10005: Vector3f = p.point(x1, y0, back)
      var var10006: Vector3f = p.point(x0, y0, back)
      var var10007: Vector3f = Vector3f(n as Vector3fc).negate()
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.06F)
      this.quad(
         consumer,
         pose,
         p.point(x0, y1, front),
         p.point(x1, y1, front),
         p.point(x1, y1, back),
         p.point(x0, y1, back),
         Vector3f(p.getUp() as Vector3fc),
         light,
         0.09F
      )
      var10003 = p.point(x1, y0, front)
      var10004 = p.point(x0, y0, front)
      var10005 = p.point(x0, y0, back)
      var10006 = p.point(x1, y0, back)
      var10007 = Vector3f(p.getUp() as Vector3fc).negate()
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.05F)
      this.quad(
         consumer,
         pose,
         p.point(x1, y1, front),
         p.point(x1, y0, front),
         p.point(x1, y0, back),
         p.point(x1, y1, back),
         Vector3f(p.getRight() as Vector3fc),
         light,
         0.08F
      )
      var10003 = p.point(x0, y0, front)
      var10004 = p.point(x0, y1, front)
      var10005 = p.point(x0, y1, back)
      var10006 = p.point(x0, y0, back)
      var10007 = Vector3f(p.getRight() as Vector3fc).negate()
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.08F)
   }

   private fun quad(consumer: VertexConsumer, pose: Pose, a: Vector3f, b: Vector3f, c: Vector3f, e: Vector3f, normal: Vector3f, light: Int, grey: Float) {
      val n: Vector3f = pose.normal().transform(Vector3f(normal as Vector3fc).normalize())
      val uv: Array<FloatArray> = new float[][]{{0.0F, 0.0F}, {0.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}}
      val var18: Int = RangesKt.coerceIn((int)(grey * 255.toFloat() / 0.2F), 0, 255)
      val var14: Array<Vector3f> = new Vector3f[]{a, b, c, e}
      val var22: Array<Vector3f> = var14
      var var23: Int = 0

      for (int var15 = var14.length; var23 < var15; var23++) {
         consumer.vertex(pose.pose(), var22[var23].x, var22[var23].y, var22[var23].z)
            .color(var18, var18, var18, 255)
            .uv(uv[var23][0], uv[var23][1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex()
      }
   }

   private fun caption(g: GuiGraphics, text: String) {
      var var14: java.lang.Iterable = StringsKt.split$default(text, new char[]{'|'}, false, 0, 6, null)
      var step: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var14, 10))

      for (Object item$iv$iv : $this$map$iv) {
         step.add(StringsKt.trim(var10 as java.lang.String).toString())
      }

      var14 = step as java.util.List
      step = ArrayList()

      for (Object element$iv$iv : $this$map$iv) {
         if ((var31 as java.lang.String).length() > 0) {
            step.add(var31)
         }
      }

      val lines: java.util.List = CollectionsKt.take(step as java.util.List, 2)
      if (!lines.isEmpty()) {
         val var16: Font = DisplayDraw.INSTANCE.getFont()
         val var20: java.util.Iterator = lines.iterator()
         if (!var20.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var24: Int = var16.width(var20.next() as java.lang.String)

            while (var20.hasNext()) {
               val var29: Int = var16.width(var20.next() as java.lang.String)
               if (var24 < var29) {
                  var24 = var29
               }
            }

            val scale: Float = Math.min(2.6F, Math.min(118.0F / RangesKt.coerceAtLeast(var24, 1).toFloat(), 56.0F / (lines.size().toFloat() * 11.0F)))
            val var21: Float = 11.0F * scale
            val var25: Float = 32.0F - (lines.size() - 1) * (11.0F * scale) / 2
            val var30: java.util.Iterator = lines.iterator()
            var var33: Int = 0

            while (var30.hasNext()) {
               DisplayDraw.INSTANCE.text(g, var30.next() as java.lang.String, 64.0F, var25 + (var33++).toFloat() * var21, scale, -1, DisplayDraw.Align.CENTER)
            }
         }
      }
   }

   private fun create(): RenderTarget {
      val target: TextureTarget = TextureTarget(2048, 1024, false, Minecraft.ON_OSX)
      target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F)
      target.setFilterMode(9729)
      target.clear(Minecraft.ON_OSX)
      Minecraft.getInstance().textureManager.register(ATLAS, Annunciator.TargetTexture(target as RenderTarget))
      return target as RenderTarget
   }

   private inline fun cell(g: GuiGraphics, index: Int, body: () -> Unit) {
      val x: Int = index % 16 * 128
      val y: Int = index / 16 * 64
      RenderSystem.enableScissor(x, 1024 - index / 16 * 64 - 64, 128, 64)
      g.pose().pushPose()
      g.pose().translate(x.toFloat(), y.toFloat(), 0.0F)
      body.invoke()
      g.flush()
      g.pose().popPose()
      RenderSystem.disableScissor()
   }

   private fun paint(target: RenderTarget, body: (GuiGraphics) -> Unit) {
      run label25@{
         val mc: Minecraft = Minecraft.getInstance()
         RenderSystem.assertOnRenderThread()
         RenderSystem.backupProjectionMatrix()
         val modelView: PoseStack = RenderSystem.getModelViewStack()
         modelView.pushPose()
         val previousScissor: Boolean = GL11.glIsEnabled(3089)

         try {
            target.bindWrite(true)
            RenderSystem.setProjectionMatrix(Matrix4f().setOrtho(0.0F, 2048.0F, 1024.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z)
            modelView.setIdentity()
            modelView.translate(0.0F, 0.0F, -2000.0F)
            RenderSystem.applyModelViewMatrix()
            RenderSystem.disableDepthTest()
            RenderSystem.enableBlend()
            RenderSystem.defaultBlendFunc()
            val graphics: GuiGraphics = GuiGraphics(mc, MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()))
            body.invoke(graphics)
            graphics.flush()
         } catch (var8: java.lang.Throwable) {
            RenderSystem.disableScissor()
            if (previousScissor) {
               GL11.glEnable(3089)
            }

            modelView.popPose()
            RenderSystem.applyModelViewMatrix()
            RenderSystem.restoreProjectionMatrix()
            RenderSystem.enableDepthTest()
            mc.getMainRenderTarget().bindWrite(true)
         }

         RenderSystem.disableScissor()
         if (previousScissor) {
            GL11.glEnable(3089)
         }

         modelView.popPose()
         RenderSystem.applyModelViewMatrix()
         RenderSystem.restoreProjectionMatrix()
         RenderSystem.enableDepthTest()
         mc.getMainRenderTarget().bindWrite(true)
      }
   }

   @JvmStatic
   fun `panelCache$lambda$5`(resource: DefaultVehicleResource.CockpitGaugesResource): Annunciator.ParsedPanels {
      val var10000: Annunciator.ParsedPanels
      if (!(resource.frame == "VEHICLE_LOCAL_BLOCKS")) {
         var10000 = Annunciator.ParsedPanels(CollectionsKt.emptyList(), false)
      } else {
         if (resource.gauges == null) {
            val var41: Any = new DefaultVehicleResource.CockpitGaugesResource.Gauge[0]
         }

         var `destination$iv$iv`: java.util.Collection = ArrayList()

         val var20: Any
         for (Object element$iv$iv : var20) {
            if (StringsKt.equals("ANNUNCIATOR", ((DefaultVehicleResource.CockpitGaugesResource.Gauge)`$this$any$iv`).kind, true)) {
               `destination$iv$iv`.add(`$this$any$iv`)
            }
         }

         var20 = `destination$iv$iv` as java.util.List
         `destination$iv$iv` = ArrayList()

         for (Object element$iv$iv$iv : var20) {
            val it: DefaultVehicleResource.CockpitGaugesResource.Gauge = `$i$f$any` as DefaultVehicleResource.CockpitGaugesResource.Gauge
            val var42: Annunciator.Panel.Companion = Annunciator.Panel.Companion
            val var43: Annunciator.Panel = var42.of(it)
            val var44: Annunciator.Panel
            if (var43 != null) {
               var43.setSeat(it.seat)
               var44 = var43
            } else {
               var44 = null
            }

            if (var44 != null) {
               `destination$iv$iv`.add(var44)
            }
         }

         val list: java.util.List = `destination$iv$iv` as java.util.List
         val var25: java.lang.Iterable = `destination$iv$iv` as java.util.List
         var var46: Boolean
         if (`destination$iv$iv` as java.util.List is java.util.Collection && ((`destination$iv$iv` as java.util.List) as java.util.Collection).isEmpty()) {
            var46 = false
         } else {
            val var28: java.util.Iterator = var25.iterator()

            while (true) {
               if (!var28.hasNext()) {
                  var46 = false
                  break
               }

               val `$this$any$ivx`: java.lang.Iterable = (var28.next() as Annunciator.Panel).getLamps()
               var var45: Boolean
               if (`$this$any$ivx` is java.util.Collection && (`$this$any$ivx` as java.util.Collection).isEmpty()) {
                  var45 = false
               } else {
                  val var37: java.util.Iterator = `$this$any$ivx`.iterator()

                  while (true) {
                     if (!var37.hasNext()) {
                        var45 = false
                        break
                     }

                     val var39: Annunciator.Lamp = var37.next() as Annunciator.Lamp
                     if (var39.getCondition() === Annunciator.Condition.GEAR_DOWN
                        || var39.getCondition() === Annunciator.Condition.GEAR_UP
                        || var39.getCondition() === Annunciator.Condition.GEAR_TRANSIT) {
                        var45 = true
                        break
                     }
                  }
               }

               if (var45) {
                  var46 = true
                  break
               }
            }
         }

         var10000 = Annunciator.ParsedPanels(list, var46)
      }

      return var10000
   }

   @JvmStatic
   fun `renderTick$lambda$9`(g: GuiGraphics): Unit {
      if (!whitePainted) {
         val `this_$iv`: Annunciator = INSTANCE
         val `this_$ivx`: Int = 0 % 16 * 128
         val `$i$f$cell`: Int = 0 / 16 * 64
         RenderSystem.enableScissor(`this_$ivx`, 1024 - 0 / 16 * 64 - 64, 128, 64)
         g.pose().pushPose()
         g.pose().translate((float)`this_$ivx`, (float)`$i$f$cell`, 0.0F)
         g.fill(0, 0, 128, 64, -1)
         g.flush()
         g.pose().popPose()
         RenderSystem.disableScissor()
         whitePainted = true
         whiteRequested = false
      }

      var var10000: java.util.Iterator = pending.iterator()
      val var9: java.util.Iterator = var10000

      while (var9.hasNext()) {
         var10000 = (java.util.Iterator)var9.next()
         val var10: java.lang.String = var10000 as java.lang.String
         val var16: Int = cells.get(var10000 as java.lang.String)
         if (var16 != null) {
            val var11: Int = var16
            val var12: Annunciator = INSTANCE
            val var14: Int = var11 % 16 * 128
            val `y$iv`: Int = var11 / 16 * 64
            RenderSystem.enableScissor(var14, 1024 - var11 / 16 * 64 - 64, 128, 64)
            g.pose().pushPose()
            g.pose().translate(var14.toFloat(), (float)`y$iv`, 0.0F)
            INSTANCE.caption(g, var10)
            g.flush()
            g.pose().popPose()
            RenderSystem.disableScissor()
         }
      }

      pending.clear()
      return Unit
   }

   @JvmStatic
   fun `evaluate$on`(out: HashSet<Annunciator.Condition>, c: Annunciator.Condition, v: Boolean) {
      if (v) {
         out.add(c)
      }
   }

   @JvmStatic
   fun `quad$emit`(
      `$cx`: Float,
      `$cy`: Float,
      `$p`: Annunciator.Panel,
      `$lift`: Float,
      u0: Float,
      `$hw`: Float,
      du: Float,
      v0: Float,
      `$hh`: Float,
      dv: Float,
      `$consumer`: VertexConsumer,
      `$matrix`: Matrix4f,
      r: Int,
      g: Int,
      b: Int,
      c: FloatArray
   ) {
      val q: Vector3f = `$p`.point(`$cx` + c[0], `$cy` + c[1], -`$lift`)
      `$consumer`.vertex(`$matrix`, q.x, q.y, q.z)
         .color(r, g, b, 255)
         .uv(u0 + (c[0] / `$hw` * 0.5F + 0.5F) * du, 1.0F - (v0 + (0.5F - c[1] / `$hh` * 0.5F) * dv))
         .uv2(15728880)
         .endVertex()
   }

   private enum class Colour(lit: Int, dark: Int) {
      AMBER(-19420, -12964334),
      RED(-1033686, -12970990),
      GREEN(-11739046, -15451624),
      WHITE(-855320, -13750740),
      BLUE(-10836225, -15457222)
      public final val lit: Int
      public final val dark: Int
      @JvmStatic
      public Annunciator.Colour.Companion Companion = Annunciator.Colour.Companion(null);

      init {
         this.lit = lit
         this.dark = dark
      }

      @JvmStatic
      fun getEntries(): EnumEntries<Annunciator.Colour> {
         return $ENTRIES
      }

      public companion object {
         public fun of(name: String?): com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Colour {
            val var10000: java.lang.String
            if (name != null) {
               var10000 = name.toLowerCase(Locale.ROOT)
            } else {
               var10000 = null
            }

            if (var10000 != null) {
               switch (var10000.hashCode()) {
                  case 112785:
                     if (var10000.equals("red")) {
                        return Annunciator.Colour.RED
                     }
                     break
                  case 3027034:
                     if (var10000.equals("blue")) {
                        return Annunciator.Colour.BLUE
                     }
                     break
                  case 98619139:
                     if (var10000.equals("green")) {
                        return Annunciator.Colour.GREEN
                     }
                     break
                  case 113101865:
                     if (var10000.equals("white")) {
                        return Annunciator.Colour.WHITE
                     }
                  default:
               }
            }

            return Annunciator.Colour.AMBER
         }
      }
   }

      public enum class Condition(flash: Boolean = false) {
      NONE(false, 1, null),
      MASTER_CAUTION(false, 1, null),
      MASTER_WARNING(false, 1, null),
      LOW_FUEL(false, 1, null),
      ENGINE_OUT(false, 1, null),
      DAMAGE(false, 1, null),
      FIRE(true),
      RWR_LOCK(false, 1, null),
      MISSILE_LAUNCH(true),
      GEAR_DOWN(false, 1, null),
      GEAR_UP(false, 1, null),
      GEAR_TRANSIT(false, 1, null),
      STALL(true),
      OVER_G(false, 1, null),
      OVERSPEED(false, 1, null),
      LOW_ALT(false, 1, null),
      AFTERBURNER(false, 1, null),
      AIRBRAKE(false, 1, null),
      ROTOR_RPM_LOW(false, 1, null),
      ROTOR_RPM_HIGH(false, 1, null),
      TORQUE_HIGH(false, 1, null),
      AMMO_LOW(false, 1, null),
      ENGINE_RUN(false, 1, null)
      public final val flash: Boolean
      @JvmStatic
      public Annunciator.Condition.Companion Companion = Annunciator.Condition.Companion(null);
      @JvmStatic
      private java.util.Map<java.lang.String, Annunciator.Condition> byName

      init {
         this.flash = flash
      }

      @JvmStatic
      fun getEntries(): EnumEntries<Annunciator.Condition> {
         return $ENTRIES
      }

      @JvmStatic
      fun {
         val `$this$associateBy$iv`: Array<Any> = values()
         val `destination$iv$iv`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(`$this$associateBy$iv`.length), 16))

         for (Object element$iv$iv : $this$associateBy$iv) {
            `destination$iv$iv`.put(((Annunciator.Condition)`element$iv$iv`).name(), `element$iv$iv`)
         }

         byName = `destination$iv$iv`
      }

            public companion object {
         private final val byName: Map<String, com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition>

         public fun of(name: String?): com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition {
            if (name != null) {
               val var10000: java.lang.String = name.toUpperCase(Locale.ROOT)
               if (var10000 != null) {
                  val var6: Annunciator.Condition = Annunciator.Condition.access$getByName$cp().get(var10000) as Annunciator.Condition
                  if (var6 != null) {
                     return var6
                  }
               }
            }

            return Annunciator.Condition.NONE
         }
      }
   }

   private class Lamp(text: String,
      condition: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition,
      colour: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Colour
   ) {
      public final val text: String
      public final val condition: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Condition
      public final val colour: com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Colour

      init {
         this.text = text
         this.condition = condition
         this.colour = colour
      }
   }

   private class Panel(centre: Vector3f,
      normal: Vector3f,
      up: Vector3f,
      right: Vector3f,
      halfW: Float,
      halfH: Float,
      depth: Float,
      columns: Int,
      lamps: List<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Lamp>
   ) {
      public final val centre: Vector3f
      public final val normal: Vector3f
      public final val up: Vector3f
      public final val right: Vector3f
      public final val halfW: Float
      public final val halfH: Float
      public final val depth: Float
      public final val columns: Int
      public final val lamps: List<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Lamp>

      public final var seat: Int
         internal set

      init {
         this.centre = centre
         this.normal = normal
         this.up = up
         this.right = right
         this.halfW = halfW
         this.halfH = halfH
         this.depth = depth
         this.columns = columns
         this.lamps = lamps
      }

      public fun point(x: Float, y: Float, back: Float): Vector3f {
         val var10000: Vector3f = Vector3f(this.centre as Vector3fc)
            .add(Vector3f(this.right as Vector3fc).mul(x) as Vector3fc)
            .add(Vector3f(this.up as Vector3fc).mul(y) as Vector3fc)
            .sub(Vector3f(this.normal as Vector3fc).mul(back) as Vector3fc)
         return var10000
      }

            public companion object {
         public fun of(d: Gauge): com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel? {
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

                        val var22: Vector3f = var10000.sub(Vector3f(var10000 as Vector3fc).mul(var10000.dot(var10000 as Vector3fc)) as Vector3fc)
                        var10000 = if (var22.lengthSquared() > 1.0E-6F) var22 else null
                        if (var10000 != null) {
                           var10000 = var10000.normalize()
                           if (var10000 != null) {
                              val w: Double = if (d.width != null) d.width else d.diameter
                              val h: Double = if (d.height != null) d.height else d.diameter
                              if (w > 0.01 && w < 1.0 && h > 0.01 && h < 1.0) {
                                 var10000 = d.lamps
                                 if (d.lamps == null) {
                                    var10000 = new DefaultVehicleResource.CockpitGaugesResource.Lamp[0]
                                 }

                                 var var24: java.lang.Iterable = ArraysKt.filterNotNull(var10000)
                                 var `destination$iv$iv`: java.util.Collection = ArrayList()

                                 for (Object element$iv$iv : $this$filter$iv) {
                                    if ((`item$iv$iv` as DefaultVehicleResource.CockpitGaugesResource.Lamp).text != null
                                       && !StringsKt.isBlank((`item$iv$iv` as DefaultVehicleResource.CockpitGaugesResource.Lamp).text)) {
                                       `destination$iv$iv`.add(`item$iv$iv`)
                                    }
                                 }

                                 var24 = `destination$iv$iv` as java.util.List
                                 `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$iv` as java.util.List, 10))

                                 for (Object item$iv$iv : $this$filter$iv) {
                                    val var33: DefaultVehicleResource.CockpitGaugesResource.Lamp = var32 as DefaultVehicleResource.CockpitGaugesResource.Lamp
                                    val var10002: java.lang.String = (var32 as DefaultVehicleResource.CockpitGaugesResource.Lamp).text
                                    `destination$iv$iv`.add(
                                       Annunciator.Lamp(
                                          StringsKt.trim(var10002).toString(),
                                          Annunciator.Condition.Companion.of(var33.condition),
                                          Annunciator.Colour.Companion.of(var33.colour)
                                       )
                                    )
                                 }

                                 val lamps: java.util.List = `destination$iv$iv` as java.util.List
                                 if ((`destination$iv$iv` as java.util.List).isEmpty()) {
                                    return null
                                 }

                                 val var26: Vector3f = Vector3f(var10000 as Vector3fc).cross(var10000 as Vector3fc).normalize()
                                 return Annunciator.Panel(
                                    var10000,
                                    var10000,
                                    var10000,
                                    var26,
                                    (w / 2).toFloat(),
                                    (h / 2).toFloat(),
                                    RangesKt.coerceIn(d.depth.toFloat(), 0.004F, 0.1F),
                                    RangesKt.coerceIn(if (d.columns != null) d.columns else 3, 1, 8),
                                    lamps
                                 )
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

   private class ParsedPanels(panels: List<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel>, hasGearLamp: Boolean) {
      public final val panels: List<com.atsuishio.superbwarfare.client.flightdisplay.Annunciator.Panel>
      public final val hasGearLamp: Boolean

      init {
         this.panels = panels
         this.hasGearLamp = hasGearLamp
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
