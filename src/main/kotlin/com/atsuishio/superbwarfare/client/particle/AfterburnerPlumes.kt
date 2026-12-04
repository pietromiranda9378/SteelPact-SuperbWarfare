package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.api.vehicle.render.AfterburnerStyles
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import java.util.ArrayList
import java.util.Arrays
import java.util.Comparator
import java.util.HashMap
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AfterburnerPlumes {
   internal const val CHAMBER_IGNITE_TICKS: Double = 3.0
   internal const val CHAMBER_COOL_TICKS: Double = 10.0
   internal const val PLUME_EXTEND_TICKS: Double = 6.0
   internal const val PLUME_RETRACT_TICKS: Double = 6.0
   internal const val CHAMBER_PLUME_THRESHOLD: Double = 0.35
   internal const val FLAT_CAVITY_THRESHOLD: Double = 0.08
   internal const val FLAT_DISC_OFFSET: Double = 0.015
   private const val IGNITION_TICKS: Double = 5.0
   private const val MAX_PLUMES: Int = 128
   internal const val RADIAL_SEGMENTS: Int = 12
   private const val SHEATH_BANDS: Int = 24
   private const val CORE_BANDS: Int = 8
   internal const val DIAMOND_V_OFFSET: Float = 2.0F
   internal const val DIAMOND_CORE_V_OFFSET: Float = 4.0F
   internal const val DIAMOND_WAIST_V: Float = 2.38F
   private final val DIAMOND_KNOTS: DoubleArray = new double[]{0.0, 0.19, 0.38, 0.68, 1.0}
   private const val MAX_VOL_QUADS: Int = 16000
   private const val VOL_QUAD_FLOATS: Int = 36
   private const val MAX_SMOKE_QUADS: Int = 1024
   private const val SMOKE_QUAD_FLOATS: Int = 20
   private const val FULL_BRIGHT: Int = 15728880
   private final val COS_RING: DoubleArray
   private final val SIN_RING: DoubleArray
   private final val plumes: HashMap<Long, com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume>
   private final val orderedScratch: ArrayList<com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume>
   private final var level: Any?
   private final val volQuads: FloatArray
   private final var volQuadCount: Int
   private final val smokeQuads: FloatArray
   private final var smokeQuadCount: Int
   private final val DIST_DESC: Comparator<com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume>
   public final val DEFAULT_PALETTE: FloatArray

   @JvmStatic
   public final var shader: ShaderInstance?

   @JvmStatic
   public final var afterburnerShader: ShaderInstance?

   @JvmStatic
   internal fun advanceStaging(active: Boolean, dtTicks: Double, chamberGlow: Double, plumeIntensity: Double): Pair<Double, Double> {
      val dt: Double = if (!java.lang.Double.isInfinite(dtTicks) && !java.lang.Double.isNaN(dtTicks)) RangesKt.coerceIn(dtTicks, 0.0, 4.0) else 0.0
      var chamber: Double = RangesKt.coerceIn(chamberGlow, 0.0, 1.0)
      var plume: Double = RangesKt.coerceIn(plumeIntensity, 0.0, 1.0)
      if (active) {
         chamber = Math.min(1.0, chamber + dt / 3.0)
         if (chamber >= 0.35) {
            plume = Math.min(1.0, plume + dt / 6.0)
         }
      } else {
         plume = Math.max(0.0, plume - dt / 6.0)
         chamber = Math.max(0.0, chamber - dt * (if (plume > 0.25) 0.5 else 1.0) / 10.0)
      }

      return TuplesKt.to(chamber, plume)
   }

   @JvmStatic
   internal fun isRecessedCavity(cavityDepth: Double): Boolean {
      return java.lang.Double.isInfinite(cavityDepth) || java.lang.Double.isNaN(cavityDepth) || cavityDepth < 0.0 || cavityDepth >= 0.08
   }

   @JvmStatic
   internal fun chamberSpan(inset: Double, radius: Double, cavityDepth: Double): com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.ChamberSpan {
      val a: Double = if (!java.lang.Double.isInfinite(inset) && !java.lang.Double.isNaN(inset)) RangesKt.coerceIn(inset, 0.0, 1.0) else 0.0
      val r: Double = RangesKt.coerceIn(radius, 0.1, 1.5)
      if (!isRecessedCavity$superbwarfare(cavityDepth)) {
         return AfterburnerPlumes.ChamberSpan(a + 0.015, a + 0.015, true)
      } else {
         val var10000: Double
         if (a > 0.02) {
            var10000 = a
         } else {
            val var15: java.lang.Double = cavityDepth
            val it: Double = var15.doubleValue()
            val var24: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it) && it > 0.0) var15 else null
            var10000 = Math.max(0.08, Math.min(var24 ?: r * 0.55, r * 0.85))
         }

         return AfterburnerPlumes.ChamberSpan(0.0, var10000, false)
      }
   }

   @JvmStatic
   internal fun diamondCountForTier(tier: Int, styleDiamonds: Int?): Int {
      return if (tier == 0)
         0
         else
         (if (tier == 1) 3 else (if (tier == 2) 5 else (if (tier == 3) 6 else (if (tier >= 4) 7 else RangesKt.coerceIn(styleDiamonds ?: 5, 0, 7)))))
   }

   @JvmStatic
   internal fun daylightScale(skyDarken: Float): Double {
      return 1.0
         - 0.42
            * (
               (
                     (if (!java.lang.Float.isInfinite(skyDarken) && !java.lang.Float.isNaN(skyDarken)) RangesKt.coerceIn(skyDarken.toDouble(), 0.2, 1.0) else 1.0)
                        - 0.2
                  )
                  / 0.8
            )
   }

   @JvmStatic
   internal fun sheathRadiusAt(radius: Double, t: Double, spread: Double): Double {
      val u: Double = RangesKt.coerceIn(t, 0.0, 1.0)
      return radius
         * Math.max(
            0.035,
            (if (u < 0.08) 0.88 + 0.08 * (u / 0.08) else 0.96 * Math.pow(RangesKt.coerceAtLeast(1.0 - (u - 0.08) / 0.92, 0.0), 0.82))
               + RangesKt.coerceIn(spread, 0.0, 0.8) * 0.28 * u * (1.0 - u)
         )
   }

   @JvmStatic
   internal fun thrusterWaveFactor(t: Double, diamondCount: Int, time: Double, seed: Double): Double {
      val u: Double = RangesKt.coerceIn(t, 0.0, 1.0)
      return 1.0
         + RangesKt.coerceAtLeast(Math.sin(Math.PI * u), 0.0)
            * (1.0 - 0.45 * u)
            * (
               (if (diamondCount > 0) Math.sin(u * diamondCount.toDouble() * 2.0 * Math.PI) * 0.065 else 0.0)
                  + (Math.sin(u * 20.0 - time * 3.8 + seed) * 0.055 + Math.sin(u * 34.0 - time * 6.4 + seed * 1.3) * 0.028)
            )
   }

   @JvmStatic
   internal fun diamondCenters(radius: Double, length: Double, count: Int, regularity: Double, time: Double, seed: Double): DoubleArray {
      if (count > 0 && !(length <= radius * 0.8)) {
         val first: Double = radius * 0.82
         val baseStep: Double = RangesKt.coerceIn(
               RangesKt.coerceAtLeast(length * 0.84 - radius * 0.82, 0.0) / Math.max(1, count - 1).toDouble(), radius * 0.95, radius * 1.62
            )
            * (1.0 + 0.03 * (1.0 - regularity) * Math.sin(time * 0.9 + seed))
         val out: DoubleArray = new double[count]
         var written: Int = 0
         var cursor: Double = first

         for (int n = 0; n < count; n++) {
            val c: Double = cursor + radius * (0.018 + 0.045 * (1.0 - regularity)) * Math.sin(time * 6.5 + n.toDouble() * 2.1 + seed)
            if (c > length * 0.88) {
               break
            }

            out[written++] = c
            cursor += baseStep * Math.pow(0.95, n.toDouble())
         }

         val var10000: DoubleArray
         if (written == count) {
            var10000 = out
         } else {
            var10000 = Arrays.copyOf(out, written)
         }

         return var10000
      } else {
         return new double[0]
      }
   }

   @JvmStatic
   internal fun shockCellModulation(sPastLip: Double, centers: DoubleArray, radius: Double): Double {
      if (centers.length != 0 && !(radius <= 0.0)) {
         var nearest: Double = java.lang.Double.POSITIVE_INFINITY

         for (double c : centers) {
            val d: Double = Math.abs(sPastLip - proximity)
            if (d < nearest) {
               nearest = d
            }
         }

         val var14: Double = 1.0 - RangesKt.coerceIn(nearest / (radius * 0.56), 0.0, 1.0)
         return 0.66 + 0.42 * var14 * var14
      } else {
         return 1.0
      }
   }

   @JvmStatic
   internal fun diamondDimensions(radius: Double, sheathRadius: Double, step: Double, crisp: Double, index: Int): Pair<Double, Double> {
      val waist: Double = RangesKt.coerceAtLeast(
         Math.min(radius * (0.74 - 0.03 * crisp) * RangesKt.coerceAtLeast(1.0 - 0.065 * index.toDouble(), 0.45), sheathRadius * 0.88), radius * 0.14
      )
      return TuplesKt.to(waist, RangesKt.coerceAtLeast(Math.min(step * 0.92, waist * 1.72), radius * 0.28))
   }

   @JvmStatic
   internal fun diamondProfile(u: Double): Double {
      if (!(u <= 0.0) && !(u >= 1.0)) {
         return if (u < 0.38)
            0.02 + 0.98 * (Math.pow(u / 0.38, 0.95) * 0.44 + Math.pow(Math.sin(u / 0.38 * Math.PI * 0.5), 1.05) * 0.56)
            else
            0.02 + 0.98 * (Math.pow(1.0 - (u - 0.38) / 0.62, 1.25) * 0.44 + Math.pow(Math.cos((u - 0.38) / 0.62 * Math.PI * 0.5), 1.25) * 0.56)
      } else {
         return 0.02
      }
   }

   @JvmStatic
   public fun submit(
      entityId: Int,
      outlet: Int,
      x: Double,
      y: Double,
      z: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      nozzleRadius: Double,
      active: Boolean,
      time: Double
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, null, 0.0, 1.0)
   }

   @JvmStatic
   public fun submit(
      entityId: Int,
      outlet: Int,
      x: Double,
      y: Double,
      z: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      nozzleRadius: Double,
      active: Boolean,
      time: Double,
      palette: FloatArray?,
      throttle: Double,
      hazeScale: Double
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, 0.0)
   }

   @JvmStatic
   public fun submit(
      entityId: Int,
      outlet: Int,
      x: Double,
      y: Double,
      z: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      nozzleRadius: Double,
      active: Boolean,
      time: Double,
      palette: FloatArray?,
      throttle: Double,
      hazeScale: Double,
      exitInset: Double
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, exitInset, -1)
   }

   @JvmStatic
   public fun submit(
      entityId: Int,
      outlet: Int,
      x: Double,
      y: Double,
      z: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      nozzleRadius: Double,
      active: Boolean,
      time: Double,
      palette: FloatArray?,
      throttle: Double,
      hazeScale: Double,
      exitInset: Double,
      eraTier: Int
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, exitInset, eraTier, -1.0)
   }

   @JvmStatic
   public fun submit(
      entityId: Int,
      outlet: Int,
      x: Double,
      y: Double,
      z: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      nozzleRadius: Double,
      active: Boolean,
      time: Double,
      palette: FloatArray?,
      throttle: Double,
      hazeScale: Double,
      exitInset: Double,
      eraTier: Int,
      cavityDepth: Double
   ) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != level) {
         plumes.clear()
         level = mc.level
      }

      val length: Double = Math.sqrt(dx * dx + dy * dy + dz * dz)
      if (length > 1.0E-6
         && !java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(z)
         && !java.lang.Double.isNaN(z)) {
         val key: Long = entityId.toLong() shl 8 or outlet and 255L
         var var10000: AfterburnerPlumes.Plume = plumes.get(entityId.toLong() shl 8 or outlet.toLong() and 255L)
         if (var10000 == null) {
            val `$this$submit_u24lambda_u242`: AfterburnerPlumes = INSTANCE
            if (plumes.size() >= 128) {
               return
            }

            val var39: AfterburnerPlumes.Plume = AfterburnerPlumes.Plume()
            plumes.put(key, var39)
            var10000 = var39
         }

         var10000.setX(x)
         var10000.setY(y)
         var10000.setZ(z)
         var10000.setDx(dx / length)
         var10000.setDy(dy / length)
         var10000.setDz(dz / length)
         var10000.setRadius(RangesKt.coerceIn(nozzleRadius, 0.1, 1.5))
         var10000.setInset(if (!java.lang.Double.isInfinite(exitInset) && !java.lang.Double.isNaN(exitInset)) RangesKt.coerceIn(exitInset, 0.0, 1.0) else 0.0)
         var10000.setCavityDepth(if (!java.lang.Double.isInfinite(cavityDepth) && !java.lang.Double.isNaN(cavityDepth)) cavityDepth else -1.0)
         if (active && !var10000.getActive() && var10000.getIntensity() < 0.35) {
            var10000.setIgnitedAt(time)
         }

         var10000.setActive(active)
         val step: Double = if (java.lang.Double.isNaN(var10000.getClock())) 0.0 else RangesKt.coerceIn(time - var10000.getClock(), 0.0, 4.0)
         var10000.setClock(time)
         val var50: Pair = advanceStaging$superbwarfare(active, step, var10000.getChamberGlow(), var10000.getIntensity())
         val nextPlume: Double = (var50.component2() as java.lang.Number).doubleValue()
         var10000.setChamberGlow((var50.component1() as java.lang.Number).doubleValue())
         var10000.setIntensity(nextPlume)
         var10000.setTier(if (0 <= eraTier && eraTier < 5) eraTier else -1)
         var10000.palette(palette, var10000.getTier())
         var10000.setHazeScale(
            if (!java.lang.Double.isInfinite(hazeScale) && !java.lang.Double.isNaN(hazeScale)) RangesKt.coerceIn(hazeScale, 0.0, 2.0) else 1.0
         )
         val var52: Double = if (!java.lang.Double.isInfinite(throttle) && !java.lang.Double.isNaN(throttle)) RangesKt.coerceIn(throttle, 0.0, 1.0) else 0.0
         var10000.setThrottle(var52)
         var10000.setHazeTarget((0.25 + 0.75 * var52) * Math.pow(1.0 - Math.max(var10000.getIntensity(), var10000.getChamberGlow() * 0.4), 2.0))
         var10000.setHaze(var10000.getHaze() + (var10000.getHazeTarget() - var10000.getHaze()) * Math.min(1.0, step / 8.0))
         var10000.setSeenAt(time)
         val glowStrength: Double = Math.max(var10000.getIntensity(), var10000.getChamberGlow() * 0.45)
         if (glowStrength > 0.02) {
            val back: Double = var10000.getInset() + var10000.getRadius() * (0.6 + 2.4 * var10000.getIntensity())
            FxLights.sustain(
               key or 4683743612465315840L,
               x + var10000.getDx() * back,
               y + var10000.getDy() * back,
               z + var10000.getDz() * back,
               2.5 + 6.0 * glowStrength,
               15.0 * glowStrength,
               1.25,
               1.0F,
               0.52F,
               0.24F
            )
         }
      }
   }

   @SubscribeEvent
   public fun onRender(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val world: ClientLevel = mc.level
            if (mc.level != level) {
               plumes.clear()
               level = world
            } else if (!plumes.isEmpty()) {
               val time: Double = world.getGameTime().toDouble() + event.getPartialTick()
               plumes.values().removeIf(AfterburnerPlumes::onRender$lambda$4)
               val cam: Vec3 = event.getCamera().getPosition()
               volQuadCount = 0
               smokeQuadCount = 0
               val var10000: AfterburnerPlumes.HeatHaze = AfterburnerPlumes.HeatHaze.INSTANCE
               val var10003: java.util.Collection = plumes.values()
               var10000.render(mc, event, var10003, time)
               orderedScratch.clear()

               for (Object var18 : plumes.values()) {
                  val dayScale: AfterburnerPlumes.Plume = var18 as AfterburnerPlumes.Plume
                  if ((var18 as AfterburnerPlumes.Plume).getIntensity() > 0.005
                     || (var18 as AfterburnerPlumes.Plume).getChamberGlow() > 0.01
                     || time - (var18 as AfterburnerPlumes.Plume).getIgnitedAt() < 5.0) {
                     val dx: Double = dayScale.getX() - cam.x
                     val dy: Double = dayScale.getY() - cam.y
                     val dz: Double = dayScale.getZ() - cam.z
                     dayScale.setCamDistSq(dx * dx + dy * dy + dz * dz)
                     orderedScratch.add(dayScale)
                  }
               }

               if (!orderedScratch.isEmpty()) {
                  CollectionsKt.sortWith(orderedScratch, DIST_DESC)
                  val var15: Array<TextureAtlasSprite> = BlastSprites.INSTANCE.sootFrames()
                  val var16: Double = daylightScale$superbwarfare(world.getSkyDarken(event.getPartialTick()))
                  var k: Int = 0

                  for (int var17 = orderedScratch.size(); k < var17; k++) {
                     val var10001: Any = orderedScratch.get(k)
                     this.emit(var10001 as AfterburnerPlumes.Plume, time, cam.x, cam.y, cam.z, var15, var16)
                  }

                  if (smokeQuadCount > 0) {
                     this.drawSmoke(mc, event)
                  }

                  if (volQuadCount > 0) {
                     this.drawVolumetric(mc, event)
                  }
               }
            }
         }
      }
   }

   private fun emit(
      p: com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume,
      time: Double,
      cx: Double,
      cy: Double,
      cz: Double,
      soot: Array<TextureAtlasSprite>?,
      dayScale: Double
   ) {
      val r: Double = p.getRadius()
      val i: Double = p.getIntensity()
      val chamber: Double = p.getChamberGlow()
      val ox: Double = p.getX() - cx
      val oy: Double = p.getY() - cy
      val oz: Double = p.getZ() - cz
      val dx: Double = p.getDx()
      val dy: Double = p.getDy()
      val dz: Double = p.getDz()
      var var181: Double
      var var183: Double
      val var185: Double
      if (Math.abs(dy) < 0.92) {
         var181 = dz
         var183 = 0.0
         var185 = -dx
      } else {
         var181 = 0.0
         var183 = -dz
         var185 = dy
      }

      val rl: Double = RangesKt.coerceAtLeast(Math.sqrt(var181 * var181 + var183 * var183 + var185 * var185), 1.0E-6)
      var181 = var181 / rl
      var183 = var183 / rl
      val var186: Double = var185 / rl
      val ux: Double = dy * (var185 / rl) - dz * var183
      val uy: Double = dz * var181 - dx * (var185 / rl)
      val uz: Double = dx * var183 - dy * var181
      val a: Double = p.getInset()
      val st: AfterburnerStyles.Style = if (p.getTier() >= 0) AfterburnerStyles.of(p.getTier(), Math.max(i, 0.05), p.getThrottle()) else null
      val rag: Double = if (st != null) st.raggedness else 0.05
      val crisp: Double = if (st != null) st.diamondCrispness else 0.72
      val regular: Double = if (st != null) st.diamondRegularity else 0.78
      val gain: Double = if (st != null) st.bodyGain else 1.0
      val smoke: Double = if (st != null) st.smoke else 0.0
      val sinceIgnition: Double = time - p.getIgnitedAt()
      val ignition: Double = if (0.0 <= sinceIgnition && sinceIgnition <= 5.0) 1.0 - sinceIgnition / 5.0 else 0.0
      val flicker: Double = 1.0
         + (if (st != null) st.flicker else 0.7) * (0.032 * Math.sin(time * 2.9 + p.getSeed()) + 0.024 * Math.sin(time * 5.7 + p.getSeed() * 1.7))
         + (if (st != null) st.lengthNoise else 0.0) * (0.55 * Math.sin(time * 11.3 + p.getSeed() * 2.1) + 0.35 * Math.sin(time * 17.9 + p.getSeed() * 0.3))
      val length: Double = r
         * (if (p.getTier() >= 3) 12.2 else (if (p.getTier() == 2) 12.8 else (if (p.getTier() == 1) 11.6 else (if (p.getTier() == 0) 10.6 else 12.2))))
         * (0.28 + 0.72 * i)
         * (1.0 + 0.16 * ignition)
         * flicker
         * (if (st != null) st.lengthScale else 1.0)
      val pal: FloatArray = p.getPalette()
      val modernBlue: Boolean = p.getTier() >= 3
      val dCount: Int = diamondCountForTier$superbwarfare(p.getTier(), if (st != null) st.diamonds else null)
      val chamberDay: Double = 0.78 + 0.22 * dayScale
      val coreDay: Double = 0.64 + 0.36 * dayScale
      val diamondDay: Double = 0.68 + 0.32 * dayScale
      val sheathAlphaDay: Double = 0.55 + 0.45 * dayScale
      if (smoke > 0.5 && i > 0.05 && soot != null && soot.length != 0) {
         this.emitT0Smoke(p, time, ox, oy, oz, a, length, r, i, smoke, soot)
      }

      if (chamber > 0.01) {
         val ringLevel: AfterburnerPlumes.ChamberSpan = chamberSpan$superbwarfare(a, r, p.getCavityDepth())
         val ember: Double = this.smooth(chamber) * chamberDay
         val sheathStart: Double = 0.45 + 0.55 * i
         val sheathEnd: Double = RangesKt.coerceIn(1.0 * ember, 0.0, 1.0)
         val sheathSpan: Double = RangesKt.coerceIn((0.3 + 0.42 * sheathStart) * ember, 0.0, 1.0)
         val spread: Double = RangesKt.coerceIn((0.06 + 0.24 * sheathStart) * ember, 0.0, 1.0)
         if (ringLevel.getFlatDisc()) {
            emitDisc$default(
               this,
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               ringLevel.getStartS(),
               r * 0.86,
               sheathEnd * 1.05,
               sheathSpan * 0.92,
               spread * 0.85,
               0.22 * ember,
               0.0F,
               262144,
               null
            )
            this.emitRing(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               ringLevel.getStartS() + 0.004,
               r * 0.42,
               r * 0.74,
               1.0 * ember,
               (0.68 + 0.22 * sheathStart) * ember,
               (0.3 + 0.25 * sheathStart) * ember,
               0.06 * ember
            )
         } else {
            val sheathGain: Double = Math.max(0.08, ringLevel.getEndS() - ringLevel.getStartS())
            this.emitFrustum(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               ringLevel.getStartS(),
               ringLevel.getStartS() + sheathGain,
               r * 0.84,
               r * 0.92,
               0.3F,
               0.55F,
               sheathEnd * 0.85,
               sheathSpan * 0.65,
               spread * 0.45,
               0.16 * ember,
               sheathEnd * 0.95,
               sheathSpan * 0.8,
               spread * 0.62,
               0.08 * ember,
               0.45
            )
            val shR0: Double = ringLevel.getStartS() + sheathGain * 0.35
            emitDisc$default(
               this,
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               shR0,
               r * 0.78,
               sheathEnd * 0.95,
               sheathSpan * 0.75,
               spread * 0.55,
               0.14 * ember,
               0.0F,
               262144,
               null
            )
            this.emitRing(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               shR0 + 0.015,
               r * 0.36,
               r * 0.68,
               1.0 * ember,
               (0.72 + 0.2 * sheathStart) * ember,
               (0.34 + 0.25 * sheathStart) * ember,
               0.04 * ember
            )
         }
      }

      if (ignition > 0.01) {
         val var187: Double = Math.max(0.0, a - r * 0.05)
         this.emitFrustum(
            ox,
            oy,
            oz,
            dx,
            dy,
            dz,
            var181,
            var183,
            var186,
            ux,
            uy,
            uz,
            var187,
            var187 + r * (1.5 + 2.2 * (1.0 - ignition)),
            r * 0.86,
            r * (0.95 + 0.55 * (1.0 - ignition)),
            0.08F,
            0.88F,
            1.0 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.72 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.36 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.02 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.95 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.44 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.16 * (ignition * 0.74 * (0.72 + 0.28 * dayScale)),
            0.0,
            0.22
         )
      }

      if (!(i <= 0.005)) {
         val var188: Double = RangesKt.coerceIn((i - 0.35) / 0.5, 0.0, 1.0)
         val var189: DoubleArray = if (var188 > 0.01 && dCount > 0)
            diamondCenters$superbwarfare(r, length, dCount, regular, time, p.getSeed())
            else
            new double[0]
         val var190: Double = Math.max(0.0, a - r * 0.15)
         val var192: Double = Math.max(0.05, a + length - var190)
         val var193: Double = if (st != null) st.spread else 0.0
         val var194: Double = (if (modernBlue) 0.38 else 0.36) * i * gain * dayScale
         val var195: Double = if (modernBlue) pal[3] * 0.72 + 0.1 else pal[3]
         val shG0: Double = if (modernBlue) pal[4] * 0.78 + 0.06 else pal[4]
         val shB0: Double = if (modernBlue) Math.min(1.0, pal.toDouble()[5] * 1.15 + 0.14) else pal[5]
         val shR1: Double = if (modernBlue) pal[6] * 0.76 + 0.14 else pal[6]
         val shG1: Double = if (modernBlue) pal[7] * 0.68 + 0.08 else pal[7]
         val shB1: Double = if (modernBlue) Math.min(1.0, pal.toDouble()[8] * 1.05 + 0.18) else pal[8]
         val dayAlphaBoost: Double = 0.032 + 0.024 * RangesKt.coerceIn((1.0 - dayScale) / 0.42, 0.0, 1.0)

         for (int b = 0; b < 24; b++) {
            val t0: Double = coreStart.toDouble() / 24
            val dmDay: Double = (coreStart + 1).toDouble() / 24
            val coreLen: Double = var190 + var192 * t0
            val coreR: Double = var190 + var192 * dmDay
            val coreG: Double = (1.0 + rag * 0.35 * Math.sin(time * 5.6 + coreStart.toDouble() * 1.7 + p.getSeed()))
               * thrusterWaveFactor$superbwarfare(t0, dCount, time, p.getSeed())
            val coreB: Double = (1.0 + rag * 0.35 * Math.sin(time * 5.6 + (coreStart + 1).toDouble() * 1.7 + p.getSeed()))
               * thrusterWaveFactor$superbwarfare(dmDay, dCount, time, p.getSeed())
            val coreGain: Double = sheathRadiusAt$superbwarfare(r, t0, var193) * coreG
            val coreBaseRadius: Double = sheathRadiusAt$superbwarfare(r, dmDay, var193) * coreB
            val haloR: Double = if (var189.length != 0) shockCellModulation$superbwarfare(coreLen - a, var189, r) else 1.0
            val haloG: Double = if (var189.length != 0) shockCellModulation$superbwarfare(coreR - a, var189, r) else 1.0
            val haloB: Double = Math.pow(1.0 - t0, 1.05) * var194 * haloR
            val hotR: Double = Math.pow(1.0 - dmDay, 1.05) * var194 * haloG
            this.emitFrustum(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               coreLen,
               coreR,
               coreGain,
               coreBaseRadius,
               t0.toFloat(),
               dmDay.toFloat(),
               (shR1 + (var195 - shR1) * (1.0 - t0)) * haloB,
               (shG1 + (shG0 - shG1) * (1.0 - t0)) * haloB,
               (shB1 + (shB0 - shB1) * (1.0 - t0)) * haloB,
               RangesKt.coerceIn(dayAlphaBoost * Math.pow(1.0 - t0, 1.3) * i, 0.0, 0.075),
               (shR1 + (var195 - shR1) * (1.0 - dmDay)) * hotR,
               (shG1 + (shG0 - shG1) * (1.0 - dmDay)) * hotR,
               (shB1 + (shB0 - shB1) * (1.0 - dmDay)) * hotR,
               RangesKt.coerceIn(dayAlphaBoost * Math.pow(1.0 - dmDay, 1.3) * i, 0.0, 0.075),
               0.05
            )
         }

         val var196: Double = Math.max(0.0, a - r * 0.1)
         val hasDiamonds: Boolean = var189.length != 0
         val var197: Double = 0.5 + 0.5 * RangesKt.coerceIn((dayScale - 0.58) / 0.42, 0.0, 1.0)
         val var198: Double = if (hasDiamonds) length * 0.74 else length * 0.54
         val var199: Double = if (modernBlue) 0.88 else pal[0]
         val var200: Double = if (modernBlue) 0.44 else pal[1] * 0.78
         val var201: Double = if (modernBlue) 0.32 else pal[2] * 0.55
         val var202: Double = (if (hasDiamonds) 0.19 else 0.54) * i * gain * (if (hasDiamonds) var197 else coreDay)
         val var203: Double = if (hasDiamonds) 0.38 else 0.52

         for (int b = 0; b < 8; b++) {
            val t0: Double = var204.toDouble() / 8
            val t1: Double = (var204 + 1).toDouble() / 8
            val s0: Double = var196 + var198 * t0
            val s1: Double = var196 + var198 * t1
            val corePulse0: Double = 1.0 + 0.04 * Math.sin(t0 * 18.0 - time * 4.5 + p.getSeed())
            val corePulse1: Double = 1.0 + 0.04 * Math.sin(t1 * 18.0 - time * 4.5 + p.getSeed())
            val n: Double = r * (var203 * Math.pow(1.0 - t0, 1.05) + 0.035) * flicker * corePulse0
            val c: Double = r * (var203 * Math.pow(1.0 - t1, 1.05) + 0.035) * flicker * corePulse1
            val step: Double = Math.pow(1.0 - t0, 1.25) * var202
            val frac: Double = Math.pow(1.0 - t1, 1.25) * var202
            this.emitFrustum(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               var181,
               var183,
               var186,
               ux,
               uy,
               uz,
               s0,
               s1,
               n,
               c,
               (0.04 + 0.9 * t0).toFloat(),
               (0.04 + 0.9 * t1).toFloat(),
               var199 * step,
               var200 * step,
               var201 * step,
               0.012 * step,
               var199 * frac,
               var200 * frac,
               var201 * frac,
               0.012 * frac,
               0.0
            )
         }

         if (var189.length != 0) {
            val var205: Double = if (modernBlue) 0.76 + 0.24 * pal[9] else 0.65 + 0.35 * pal[9]
            val var206: Double = if (modernBlue) 0.3192 + 0.24 * pal[10] else 0.312 + 0.35 * pal[10]
            val var207: Double = if (modernBlue) 0.16720000000000002 + 0.24 * pal[11] else 0.09100000000000001 + 0.35 * pal[11]
            val var208: Double = 1.0
            val var209: Double = if (modernBlue) 0.88 else 0.91
            val var210: Double = if (modernBlue) 0.76 else 0.62
            val var211: DoubleArray = DIAMOND_KNOTS
            var var212: Int = 0

            for (int var213 = centers.length; n < var213; n += 1) {
               val var214: Double = var189[var212]
               val var215: Double = if (var212 + 1 < var189.length)
                  RangesKt.coerceAtLeast(var189[var212 + 1] - var189[var212], r * 0.75)
                  else
                  (if (var212 > 0) RangesKt.coerceAtLeast(var189[var212] - var189[var212 - 1], r * 0.75) else r * 1.2)
               val var216: Double = RangesKt.coerceIn(var189[var212] / length, 0.0, 1.0)
               val decay: Double = RangesKt.coerceAtLeast(1.0 - 0.105 * var212.toDouble(), 0.24) * (1.0 - var216 * 0.34)
               val shimmer: Double = 0.96
                  + 0.04 * Math.sin(time * 8.4 + var212.toDouble() * 2.3 + p.getSeed() * 0.7)
                  - 0.12 * (1.0 - regular) * (0.5 - 0.5 * Math.sin(time * 4.7 + var212.toDouble() * 1.9 + p.getSeed()))
               val kHalo: Double = (0.36 + 0.17 * crisp) * var188 * decay * shimmer * var197
               val kHot: Double = (0.4 + 0.2 * crisp) * var188 * decay * shimmer * var197
               val var154: Pair = diamondDimensions$superbwarfare(r, sheathRadiusAt$superbwarfare(r, var216, var193), var215, crisp, var212)
               val waist: Double = (var154.component1() as java.lang.Number).doubleValue()
               val totalLen: Double = (var154.component2() as java.lang.Number).doubleValue()
               val sStart: Double = a + var214 - totalLen * 0.38
               var cLen: Int = 0

               for (int var162 = knots.length - 1; j < var162; j += 1) {
                  val cStart: Double = var211[cLen]
                  val cWaist: Double = var211[cLen + 1]
                  val j: Double = waist * diamondProfile$superbwarfare(cStart)
                  val u0: Double = waist * diamondProfile$superbwarfare(cWaist)
                  val u1: Double = 0.35 + 0.65 * Math.pow(RangesKt.coerceAtLeast(Math.sin(cStart * Math.PI), 0.0), 0.65)
                  val rad0: Double = 0.35 + 0.65 * Math.pow(RangesKt.coerceAtLeast(Math.sin(cWaist * Math.PI), 0.0), 0.65)
                  this.emitFrustum(
                     ox,
                     oy,
                     oz,
                     dx,
                     dy,
                     dz,
                     var181,
                     var183,
                     var186,
                     ux,
                     uy,
                     uz,
                     sStart + totalLen * cStart,
                     sStart + totalLen * cWaist,
                     j,
                     u0,
                     2.0F + cStart.toFloat(),
                     2.0F + cWaist.toFloat(),
                     var205 * kHalo * u1,
                     var206 * kHalo * u1,
                     var207 * kHalo * u1,
                     0.032 * kHalo * u1,
                     var205 * kHalo * rad0,
                     var206 * kHalo * rad0,
                     var207 * kHalo * rad0,
                     0.032 * kHalo * rad0,
                     0.0
                  )
               }

               val var217: Double = totalLen * 0.64
               val var218: Double = a + var214 - totalLen * 0.64 * 0.38
               val var219: Double = waist * 0.58
               var jx: Int = 0

               for (int var168 = knots.length - 1; jx < var168; jx += 1) {
                  val var221: Double = var211[jx]
                  val var222: Double = var211[jx + 1]
                  val var223: Double = var219 * diamondProfile$superbwarfare(var221)
                  val rad1: Double = var219 * diamondProfile$superbwarfare(var222)
                  val g0: Double = 0.42 + 0.58 * Math.pow(RangesKt.coerceAtLeast(Math.sin(var221 * Math.PI), 0.0), 0.65)
                  val g1: Double = 0.42 + 0.58 * Math.pow(RangesKt.coerceAtLeast(Math.sin(var222 * Math.PI), 0.0), 0.65)
                  this.emitFrustum(
                     ox,
                     oy,
                     oz,
                     dx,
                     dy,
                     dz,
                     var181,
                     var183,
                     var186,
                     ux,
                     uy,
                     uz,
                     var218 + var217 * var221,
                     var218 + var217 * var222,
                     var223,
                     rad1,
                     4.0F + var221.toFloat(),
                     4.0F + var222.toFloat(),
                     var208 * kHot * g0,
                     var209 * kHot * g0,
                     var210 * kHot * g0,
                     0.024 * kHot * g0,
                     var208 * kHot * g1,
                     var209 * kHot * g1,
                     var210 * kHot * g1,
                     0.024 * kHot * g1,
                     0.0
                  )
               }

               this.emitDisc(
                  ox,
                  oy,
                  oz,
                  dx,
                  dy,
                  dz,
                  var181,
                  var183,
                  var186,
                  ux,
                  uy,
                  uz,
                  a + var214,
                  waist * 0.78,
                  var208 * kHot * 0.4,
                  var209 * kHot * 0.34,
                  var210 * kHot * 0.26,
                  0.014 * kHot,
                  2.38F
               )
            }
         }
      }
   }

   private fun emitFrustum(
      ox: Double,
      oy: Double,
      oz: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      rx: Double,
      ry: Double,
      rz: Double,
      ux: Double,
      uy: Double,
      uz: Double,
      s0: Double,
      s1: Double,
      rad0: Double,
      rad1: Double,
      v0: Float,
      v1: Float,
      r0: Double,
      g0: Double,
      b0: Double,
      a0: Double,
      r1: Double,
      g1: Double,
      b1: Double,
      a1: Double,
      facingBias: Double
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r0 + g0 + b0 + a0 + r1 + g1 + b1 + a1 < 0.004)) {
            val slope: Double = (rad0 - rad1) / RangesKt.coerceAtLeast(s1 - s0, 1.0E-4)
            val invNormLen: Double = 1.0 / Math.sqrt(1.0 + slope * slope)
            val ax: Double = ox + dx * s0
            val ay: Double = oy + dy * s0
            val az: Double = oz + dz * s0
            val bx: Double = ox + dx * s1
            val by: Double = oy + dy * s1
            val bz: Double = oz + dz * s1
            val fr0: Float = RangesKt.coerceIn(r0.toFloat(), 0.0F, 1.0F)
            val fg0: Float = RangesKt.coerceIn(g0.toFloat(), 0.0F, 1.0F)
            val fb0: Float = RangesKt.coerceIn(b0.toFloat(), 0.0F, 1.0F)
            val fa0: Float = RangesKt.coerceIn(a0.toFloat(), 0.0F, 1.0F)
            val fr1: Float = RangesKt.coerceIn(r1.toFloat(), 0.0F, 1.0F)
            val fg1: Float = RangesKt.coerceIn(g1.toFloat(), 0.0F, 1.0F)
            val fb1: Float = RangesKt.coerceIn(b1.toFloat(), 0.0F, 1.0F)
            val fa1: Float = RangesKt.coerceIn(a1.toFloat(), 0.0F, 1.0F)
            val q: FloatArray = volQuads

            for (int k = 0; k < 12; k++) {
               val c0: Double = COS_RING[k]
               val sn0: Double = SIN_RING[k]
               val c1: Double = COS_RING[k + 1]
               val sn1: Double = SIN_RING[k + 1]
               val nx0: Double = rx * c0 + ux * sn0
               val ny0: Double = ry * c0 + uy * sn0
               val nz0: Double = rz * c0 + uz * sn0
               val nx1: Double = rx * c1 + ux * sn1
               val ny1: Double = ry * c1 + uy * sn1
               val nz1: Double = rz * c1 + uz * sn1
               val snx0: Double = (nx0 + dx * slope) * invNormLen
               val sny0: Double = (ny0 + dy * slope) * invNormLen
               val snz0: Double = (nz0 + dz * slope) * invNormLen
               val snx1: Double = (nx1 + dx * slope) * invNormLen
               val sny1: Double = (ny1 + dy * slope) * invNormLen
               val snz1: Double = (nz1 + dz * slope) * invNormLen
               val x00: Double = ax + nx0 * rad0
               val y00: Double = ay + ny0 * rad0
               val z00: Double = az + nz0 * rad0
               val x01: Double = ax + nx1 * rad0
               val y01: Double = ay + ny1 * rad0
               val z01: Double = az + nz1 * rad0
               val x11: Double = bx + nx1 * rad1
               val y11: Double = by + ny1 * rad1
               val z11: Double = bz + nz1 * rad1
               val x10: Double = bx + nx0 * rad1
               val y10: Double = by + ny0 * rad1
               val z10: Double = bz + nz0 * rad1
               val u00: Float = this.fresnelUv(x00, y00, z00, snx0, sny0, snz0, facingBias)
               val u01: Float = this.fresnelUv(x01, y01, z01, snx1, sny1, snz1, facingBias)
               val u11: Float = this.fresnelUv(x11, y11, z11, snx1, sny1, snz1, facingBias)
               val u10: Float = this.fresnelUv(x10, y10, z10, snx0, sny0, snz0, facingBias)
               val o: Int = volQuadCount * 36
               this.putVolVertex(q, volQuadCount * 36, x00, y00, z00, u00, v0, fr0, fg0, fb0, fa0)
               this.putVolVertex(q, o + 9, x01, y01, z01, u01, v0, fr0, fg0, fb0, fa0)
               this.putVolVertex(q, o + 18, x11, y11, z11, u11, v1, fr1, fg1, fb1, fa1)
               this.putVolVertex(q, o + 27, x10, y10, z10, u10, v1, fr1, fg1, fb1, fa1)
               val var142: Int = volQuadCount++
            }
         }
      }
   }

   private fun emitDisc(
      ox: Double,
      oy: Double,
      oz: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      rx: Double,
      ry: Double,
      rz: Double,
      ux: Double,
      uy: Double,
      uz: Double,
      s: Double,
      radius: Double,
      r: Double,
      g: Double,
      b: Double,
      a: Double,
      vCoord: Float = 0.35F
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r + g + b + a < 0.004)) {
            val cx: Double = ox + dx * s
            val cy: Double = oy + dy * s
            val cz: Double = oz + dz * s
            val fr: Float = RangesKt.coerceIn(r.toFloat(), 0.0F, 1.0F)
            val fg: Float = RangesKt.coerceIn(g.toFloat(), 0.0F, 1.0F)
            val fb: Float = RangesKt.coerceIn(b.toFloat(), 0.0F, 1.0F)
            val fa: Float = RangesKt.coerceIn(a.toFloat(), 0.0F, 1.0F)
            val q: FloatArray = volQuads
            val innerR: Double = radius * 0.04

            for (int k = 0; k < 12; k++) {
               val c0: Double = COS_RING[k]
               val sn0: Double = SIN_RING[k]
               val c1: Double = COS_RING[k + 1]
               val sn1: Double = SIN_RING[k + 1]
               val nx0: Double = rx * c0 + ux * sn0
               val ny0: Double = ry * c0 + uy * sn0
               val nz0: Double = rz * c0 + uz * sn0
               val nx1: Double = rx * c1 + ux * sn1
               val ny1: Double = ry * c1 + uy * sn1
               val nz1: Double = rz * c1 + uz * sn1
               val o: Int = volQuadCount * 36
               this.putVolVertex(q, volQuadCount * 36, cx + nx0 * innerR, cy + ny0 * innerR, cz + nz0 * innerR, 0.5F, vCoord, fr, fg, fb, fa)
               this.putVolVertex(q, o + 9, cx + nx1 * innerR, cy + ny1 * innerR, cz + nz1 * innerR, 0.5F, vCoord, fr, fg, fb, fa)
               this.putVolVertex(q, o + 18, cx + nx1 * radius, cy + ny1 * radius, cz + nz1 * radius, 0.0F, vCoord, fr * 0.3F, fg * 0.2F, fb * 0.1F, 0.0F)
               this.putVolVertex(q, o + 27, cx + nx0 * radius, cy + ny0 * radius, cz + nz0 * radius, 0.0F, vCoord, fr * 0.3F, fg * 0.2F, fb * 0.1F, 0.0F)
               val var73: Int = volQuadCount++
            }
         }
      }
   }

   private fun emitRing(
      ox: Double,
      oy: Double,
      oz: Double,
      dx: Double,
      dy: Double,
      dz: Double,
      rx: Double,
      ry: Double,
      rz: Double,
      ux: Double,
      uy: Double,
      uz: Double,
      s: Double,
      innerRadius: Double,
      outerRadius: Double,
      r: Double,
      g: Double,
      b: Double,
      a: Double
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r + g + b + a < 0.004)) {
            val cx: Double = ox + dx * s
            val cy: Double = oy + dy * s
            val cz: Double = oz + dz * s
            val fr: Float = RangesKt.coerceIn(r.toFloat(), 0.0F, 1.0F)
            val fg: Float = RangesKt.coerceIn(g.toFloat(), 0.0F, 1.0F)
            val fb: Float = RangesKt.coerceIn(b.toFloat(), 0.0F, 1.0F)
            val fa: Float = RangesKt.coerceIn(a.toFloat(), 0.0F, 1.0F)
            val q: FloatArray = volQuads

            for (int k = 0; k < 12; k++) {
               val c0: Double = COS_RING[k]
               val sn0: Double = SIN_RING[k]
               val c1: Double = COS_RING[k + 1]
               val sn1: Double = SIN_RING[k + 1]
               val nx0: Double = rx * c0 + ux * sn0
               val ny0: Double = ry * c0 + uy * sn0
               val nz0: Double = rz * c0 + uz * sn0
               val nx1: Double = rx * c1 + ux * sn1
               val ny1: Double = ry * c1 + uy * sn1
               val nz1: Double = rz * c1 + uz * sn1
               val o: Int = volQuadCount * 36
               this.putVolVertex(q, volQuadCount * 36, cx + nx0 * innerRadius, cy + ny0 * innerRadius, cz + nz0 * innerRadius, 0.02F, 0.35F, fr, fg, fb, fa)
               this.putVolVertex(q, o + 9, cx + nx1 * innerRadius, cy + ny1 * innerRadius, cz + nz1 * innerRadius, 0.02F, 0.35F, fr, fg, fb, fa)
               this.putVolVertex(q, o + 18, cx + nx1 * outerRadius, cy + ny1 * outerRadius, cz + nz1 * outerRadius, 0.98F, 0.35F, fr, fg, fb, fa)
               this.putVolVertex(q, o + 27, cx + nx0 * outerRadius, cy + ny0 * outerRadius, cz + nz0 * outerRadius, 0.98F, 0.35F, fr, fg, fb, fa)
               val var72: Int = volQuadCount++
            }
         }
      }
   }

   private fun fresnelUv(vx: Double, vy: Double, vz: Double, nx: Double, ny: Double, nz: Double, bias: Double): Float {
      return RangesKt.coerceIn(
         (float)(
            0.5
               * (
                  bias
                     + (1.0 - bias)
                        * RangesKt.coerceIn(
                           Math.abs((nx * -vx + ny * -vy + nz * -vz) * (1.0 / RangesKt.coerceAtLeast(Math.sqrt(vx * vx + vy * vy + vz * vz), 1.0E-6))),
                           0.0,
                           1.0
                        )
               )
         ),
         0.0F,
         0.5F
      )
   }

   private fun putVolVertex(q: FloatArray, o: Int, x: Double, y: Double, z: Double, u: Float, v: Float, r: Float, g: Float, b: Float, a: Float) {
      q[o] = x.toFloat()
      q[o + 1] = y.toFloat()
      q[o + 2] = z.toFloat()
      q[o + 3] = u
      q[o + 4] = v
      q[o + 5] = r
      q[o + 6] = g
      q[o + 7] = b
      q[o + 8] = a
   }

   private fun emitT0Smoke(
      p: com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume,
      time: Double,
      ox: Double,
      oy: Double,
      oz: Double,
      a: Double,
      length: Double,
      r: Double,
      i: Double,
      smoke: Double,
      soot: Array<TextureAtlasSprite>
   ) {
      val vx: Double = -ox
      val vy: Double = -oy
      val vz: Double = -oz
      val vl: Double = RangesKt.coerceAtLeast(Math.sqrt(vx * vx + vy * vy + -oz * -oz), 1.0E-6)
      var sx: Double = p.getDy() * -oz - p.getDz() * vy
      var sy: Double = p.getDz() * vx - p.getDx() * vz
      var sz: Double = p.getDx() * vy - p.getDy() * vx
      val sl: Double = Math.sqrt(sx * sx + sy * sy + sz * sz)
      if (!(sl <= 1.0E-4 * vl)) {
         sx = sx / sl
         sy = sy / sl
         sz = sz / sl
         val alongView: Double = Math.abs((p.getDx() * vx + p.getDy() * vy + p.getDz() * vz) / vl)
         val side: Double = RangesKt.coerceIn(1.0 - alongView * alongView, 0.0, 1.0)
         if (!(side <= 0.04)) {
            val puffs: Int = 5
            val drift: Double = (time / 10.0 + p.getSeed() * 0.37) % 1.0

            for (int k = 0; k < puffs; k++) {
               if (smokeQuadCount >= 1024) {
                  return
               }

               val phase: Double = (k.toDouble() / puffs + drift) % 1.0
               val centre: Double = a + length * (0.65 + 1.15 * ((k.toDouble() / puffs + drift) % 1.0))
               val half: Double = length * 0.22
               val w0: Double = r * 1.35 * (0.75 + 1.25 * phase)
               val w1: Double = r * 1.35 * (0.75 + 1.25 * phase) * 1.12
               val cover: Double = (smoke - 0.5) * 0.55 * Math.pow(1.0 - phase, 1.25) * Math.min(1.0, phase * 5.0) * i * side
               if (!(cover < 0.005)) {
                  val grey: Double = 0.08 * cover
                  val s0: Double = centre - half
                  val s1: Double = centre + half
                  val ax: Double = ox + p.getDx() * (centre - half)
                  val ay: Double = oy + p.getDy() * s0
                  val az: Double = oz + p.getDz() * s0
                  val bx: Double = ox + p.getDx() * s1
                  val by: Double = oy + p.getDy() * s1
                  val bz: Double = oz + p.getDz() * s1
                  val sprite: TextureAtlasSprite = soot[(k + (time * 0.35).toInt()) % soot.length]
                  val o: Int = smokeQuadCount * 20
                  val q: FloatArray = smokeQuads
                  smokeQuads[o] = (ax - sx * w0).toFloat()
                  smokeQuads[o + 1] = (ay - sy * w0).toFloat()
                  smokeQuads[o + 2] = (az - sz * w0).toFloat()
                  smokeQuads[o + 3] = (ax + sx * w0).toFloat()
                  smokeQuads[o + 4] = (ay + sy * w0).toFloat()
                  smokeQuads[o + 5] = (az + sz * w0).toFloat()
                  smokeQuads[o + 6] = (bx + sx * w1).toFloat()
                  smokeQuads[o + 7] = (by + sy * w1).toFloat()
                  smokeQuads[o + 8] = (bz + sz * w1).toFloat()
                  smokeQuads[o + 9] = (bx - sx * w1).toFloat()
                  smokeQuads[o + 10] = (by - sy * w1).toFloat()
                  smokeQuads[o + 11] = (bz - sz * w1).toFloat()
                  smokeQuads[o + 12] = RangesKt.coerceIn(grey.toFloat(), 0.0F, 1.0F)
                  q[o + 13] = RangesKt.coerceIn((grey * 0.95).toFloat(), 0.0F, 1.0F)
                  q[o + 14] = RangesKt.coerceIn((grey * 0.9).toFloat(), 0.0F, 1.0F)
                  q[o + 15] = RangesKt.coerceIn(cover.toFloat(), 0.0F, 1.0F)
                  q[o + 16] = sprite.getU0()
                  q[o + 17] = sprite.getU1()
                  q[o + 18] = sprite.getV0()
                  q[o + 19] = sprite.getV1()
                  val var78: Int = smokeQuadCount++
               }
            }
         }
      }
   }

   private fun smooth(x: Double): Double {
      val t: Double = RangesKt.coerceIn(x, 0.0, 1.0)
      return t * t * (3.0 - 2.0 * t)
   }

   private fun drawVolumetric(mc: Minecraft, event: RenderLevelStageEvent) {
      if (afterburnerShader != null) {
         val program: ShaderInstance = afterburnerShader
         val modelView: PoseStack = RenderSystem.getModelViewStack()
         modelView.pushPose()
         modelView.mulPoseMatrix(event.getPoseStack().last().pose())
         RenderSystem.applyModelViewMatrix()
         RenderSystem.setShader(AfterburnerPlumes::drawVolumetric$lambda$6)
         program.safeGetUniform("GlowBoost").set(FxLights.glowBoost(mc.getFrameTime()))
         RenderSystem.enableBlend()
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA)
         RenderSystem.depthMask(false)
         RenderSystem.enableDepthTest()
         RenderSystem.disableCull()
         val builder: BufferBuilder = Tesselator.getInstance().getBuilder()
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)
         val q: FloatArray = volQuads
         var n: Int = 0

         for (int var8 = volQuadCount; n < var8; n++) {
            val base: Int = n * 36

            for (int v = 0; v < 4; v++) {
               builder.vertex(q.toDouble()[base + v * 9], q.toDouble()[base + v * 9 + 1], q.toDouble()[base + v * 9 + 2])
                  .uv(q[base + v * 9 + 3], q[base + v * 9 + 4])
                  .color(q[base + v * 9 + 5], q[base + v * 9 + 6], q[base + v * 9 + 7], q[base + v * 9 + 8])
                  .endVertex()
            }
         }

         BufferUploader.drawWithShader(builder.end())
         RenderSystem.enableCull()
         RenderSystem.depthMask(true)
         RenderSystem.defaultBlendFunc()
         RenderSystem.disableBlend()
         modelView.popPose()
         RenderSystem.applyModelViewMatrix()
      }
   }

   private fun drawSmoke(mc: Minecraft, event: RenderLevelStageEvent) {
      val var10000: ShaderInstance = BlastEffects.getShader()
      if (var10000 != null) {
         val modelView: PoseStack = RenderSystem.getModelViewStack()
         modelView.pushPose()
         modelView.mulPoseMatrix(event.getPoseStack().last().pose())
         RenderSystem.applyModelViewMatrix()
         mc.gameRenderer.lightTexture().turnOnLightLayer()
         RenderSystem.setShader(AfterburnerPlumes::drawSmoke$lambda$7)
         var10000.safeGetUniform("GlowBoost").set(1.0F)
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
         RenderSystem.enableBlend()
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA)
         RenderSystem.depthMask(false)
         RenderSystem.enableDepthTest()
         RenderSystem.disableCull()
         val builder: BufferBuilder = Tesselator.getInstance().getBuilder()
         builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE)
         val q: FloatArray = smokeQuads
         var n: Int = 0

         for (int var8 = smokeQuadCount; n < var8; n++) {
            val o: Int = n * 20
            val r: Float = q[n * 20 + 12]
            val g: Float = q[n * 20 + 13]
            val b: Float = q[o + 14]
            val a: Float = q[o + 15]
            val u0: Float = q[o + 16]
            val u1: Float = q[o + 17]
            val v0: Float = q[o + 18]
            val v1: Float = q[o + 19]
            builder.vertex(q.toDouble()[o], q.toDouble()[o + 1], q.toDouble()[o + 2]).uv(u1, q[o + 19]).color(r, g, b, a).uv2(15728880).endVertex()
            builder.vertex(q.toDouble()[o + 3], q.toDouble()[o + 4], q.toDouble()[o + 5]).uv(u1, v0).color(r, g, b, a).uv2(15728880).endVertex()
            builder.vertex(q.toDouble()[o + 6], q.toDouble()[o + 7], q.toDouble()[o + 8]).uv(u0, v0).color(r, g, b, a).uv2(15728880).endVertex()
            builder.vertex(q.toDouble()[o + 9], q.toDouble()[o + 10], q.toDouble()[o + 11]).uv(u0, v1).color(r, g, b, a).uv2(15728880).endVertex()
         }

         BufferUploader.drawWithShader(builder.end())
         RenderSystem.enableCull()
         RenderSystem.depthMask(true)
         RenderSystem.defaultBlendFunc()
         RenderSystem.disableBlend()
         mc.gameRenderer.lightTexture().turnOffLightLayer()
         modelView.popPose()
         RenderSystem.applyModelViewMatrix()
      }
   }

   @JvmStatic
   fun `onRender$lambda$3`(`$time`: Double, it: AfterburnerPlumes.Plume): Boolean {
      return `$time` - it.getSeenAt() > 3.0
   }

   @JvmStatic
   fun `onRender$lambda$4`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `DIST_DESC$lambda$5`(a: AfterburnerPlumes.Plume, b: AfterburnerPlumes.Plume): Int {
      return java.lang.Double.compare(b.getCamDistSq(), a.getCamDistSq())
   }

   @JvmStatic
   fun `drawVolumetric$lambda$6`(`$program`: ShaderInstance): ShaderInstance {
      return `$program`
   }

   @JvmStatic
   fun `drawSmoke$lambda$7`(`$program`: ShaderInstance): ShaderInstance {
      return `$program`
   }

   @JvmStatic
   fun {
      var var3: Int = 0

      var var1: DoubleArray
      for (var1 = new double[13]; var3 < 13; var3++) {
         var1[var3] = Math.cos(var3.toDouble() * 2.0 * Math.PI / 12.toDouble())
      }

      COS_RING = var1
      var3 = 0

      for (var1 = new double[13]; var3 < 13; var3++) {
         var1[var3] = Math.sin(var3.toDouble() * 2.0 * Math.PI / 12.toDouble())
      }

      SIN_RING = var1
      plumes = new HashMap<>()
      orderedScratch = new ArrayList<>(128)
      volQuads = new float[576000]
      smokeQuads = new float[20480]
      DIST_DESC = AfterburnerPlumes::DIST_DESC$lambda$5
      DEFAULT_PALETTE = new float[]{0.95F, 0.78F, 0.5F, 1.0F, 0.7F, 0.32F, 1.0F, 0.36F, 0.1F, 1.0F, 0.76F, 0.46F}
   }

   internal data class ChamberSpan(startS: Double, endS: Double, flatDisc: Boolean) {
      public final val startS: Double
      public final val endS: Double
      public final val flatDisc: Boolean

      init {
         this.startS = startS
         this.endS = endS
         this.flatDisc = flatDisc
      }

      public operator fun component1(): Double {
         return this.startS
      }

      public operator fun component2(): Double {
         return this.endS
      }

      public operator fun component3(): Boolean {
         return this.flatDisc
      }

      public fun copy(startS: Double = this.startS, endS: Double = this.endS, flatDisc: Boolean = this.flatDisc): com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.ChamberSpan {
         return AfterburnerPlumes.ChamberSpan(startS, endS, flatDisc)
      }

      public override fun toString(): String {
         return "ChamberSpan(startS=${this.startS}, endS=${this.endS}, flatDisc=${this.flatDisc})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.startS) * 31 + java.lang.Double.hashCode(this.endS)) * 31 + java.lang.Boolean.hashCode(this.flatDisc)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AfterburnerPlumes.ChamberSpan) {
            return false
         } else {
            val var2: AfterburnerPlumes.ChamberSpan = other as AfterburnerPlumes.ChamberSpan
            if (java.lang.Double.compare(this.startS, (other as AfterburnerPlumes.ChamberSpan).startS) != 0) {
               return false
            } else if (java.lang.Double.compare(this.endS, var2.endS) != 0) {
               return false
            } else {
               return this.flatDisc == var2.flatDisc
            }
         }
      }
   }

      private object HeatHaze {
      private final var copy: TextureTarget?
      private final val q: FloatArray = new float[12288]
      private final var n: Int

      public fun render(
         mc: Minecraft,
         event: RenderLevelStageEvent,
         plumes: Collection<com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes.Plume>,
         time: Double
      ) {
         val var10000: ShaderInstance = AfterburnerPlumes.getShader()
         if (var10000 != null) {
            n = 0
            val cam: Vec3 = event.getCamera().getPosition()
            val lx: Double = event.getCamera().getLeftVector().x()
            val ly: Double = event.getCamera().getLeftVector().y()
            val lz: Double = event.getCamera().getLeftVector().z()
            val ux: Double = event.getCamera().getUpVector().x()
            val uy: Double = event.getCamera().getUpVector().y()
            val uz: Double = event.getCamera().getUpVector().z()

            for (AfterburnerPlumes.Plume p : plumes) {
               val hgt: Double = w.getHaze() * w.getHazeScale()
               if (!(hgt < 0.02)) {
                  val modelView: Double = w.getX() - cam.x
                  val k: Double = w.getY() - cam.y
                  val o: Double = w.getZ() - cam.z
                  val b: Double = modelView * modelView + k * k + o * o
                  if (!(modelView * modelView + k * k + o * o > 25600.0)) {
                     val r: Double = w.getRadius()
                     val vl: Double = RangesKt.coerceAtLeast(Math.sqrt(b), 1.0E-6)
                     var sx: Double = w.getDy() * -o - w.getDz() * -k
                     var sy: Double = w.getDz() * -modelView - w.getDx() * -o
                     var sz: Double = w.getDx() * -k - w.getDy() * -modelView
                     val sl: Double = Math.sqrt(sx * sx + sy * sy + sz * sz)
                     val along: Double = Math.abs((w.getDx() * -modelView + w.getDy() * -k + w.getDz() * -o) / vl)
                     val side: Double = RangesKt.coerceIn(1.0 - along * along, 0.0, 1.0)
                     if (sl > 1.0E-4 * vl && side > 0.02) {
                        sx = sx / sl
                        sy = sy / sl
                        sz = sz / sl
                        val back: Double = r * 10.0 + w.getInset()
                        val s: Int = 4

                        for (int kx = 0; kx < pieces; kx++) {
                           val c: Double = back * kx / s
                           val cx: Double = back * (kx + 1) / s
                           val cy: Double = r * (0.85 + 1.1 * kx / s)
                           val cz: Double = r * (0.85 + 1.1 * (kx + 1) / s)
                           val a: Double = hgt * side * (1.0 - kx.toDouble() / s)
                           val a1: Double = hgt * side * (1.0 - (kx + 1).toDouble() / s)
                           val ax: Double = modelView + w.getDx() * c
                           val ay: Double = k + w.getDy() * c
                           val az: Double = o + w.getDz() * c
                           val bx: Double = modelView + w.getDx() * cx
                           val by: Double = k + w.getDy() * cx
                           val bz: Double = o + w.getDz() * cx
                           this.add(
                              ax - sx * cy,
                              ay - sy * cy,
                              az - sz * cy,
                              0.0F,
                              kx.toFloat() / s.toFloat(),
                              a,
                              ax + sx * cy,
                              ay + sy * cy,
                              az + sz * cy,
                              1.0F,
                              kx.toFloat() / s.toFloat(),
                              a,
                              bx + sx * cz,
                              by + sy * cz,
                              bz + sz * cz,
                              1.0F,
                              (kx.toFloat() + 1.0F) / s.toFloat(),
                              a1,
                              bx - sx * cz,
                              by - sy * cz,
                              bz - sz * cz,
                              0.0F,
                              (kx.toFloat() + 1.0F) / s.toFloat(),
                              a1
                           )
                        }
                     }

                     val var91: Double = 1.0 - side
                     if (1.0 - side > 0.02) {
                        val var92: Double = r * 1.6
                        val var93: Double = w.getInset() + r * 0.5
                        val var94: Double = modelView + w.getDx() * var93
                        val var95: Double = k + w.getDy() * var93
                        val var96: Double = o + w.getDz() * var93
                        this.add(
                           var94 - (lx + ux) * var92,
                           var95 - (ly + uy) * var92,
                           var96 - (lz + uz) * var92,
                           0.0F,
                           0.0F,
                           hgt * var91,
                           var94 - (lx - ux) * var92,
                           var95 - (ly - uy) * var92,
                           var96 - (lz - uz) * var92,
                           0.0F,
                           1.0F,
                           hgt * var91,
                           var94 + (lx + ux) * var92,
                           var95 + (ly + uy) * var92,
                           var96 + (lz + uz) * var92,
                           1.0F,
                           1.0F,
                           hgt * var91,
                           var94 + (lx - ux) * var92,
                           var95 + (ly - uy) * var92,
                           var96 + (lz - uz) * var92,
                           1.0F,
                           0.0F,
                           hgt * var91
                        )
                     }
                  }
               }
            }

            if (n != 0) {
               var var76: RenderTarget
               var var77: Int
               var var78: Int
               label93: {
                  var76 = mc.getMainRenderTarget()
                  var77 = var76.width
                  var78 = var76.height
                  if (copy != null) {
                     val var80: TextureTarget = copy
                     var98 = if (copy.width == var76.width && copy.height == var76.height) copy else null
                     if ((if (copy.width == var76.width && copy.height == var76.height) copy else null) != null) {
                        break label93
                     }
                  }

                  val `$this$render_u24lambda_u242`: AfterburnerPlumes.HeatHaze = this
                  if (copy != null) {
                     copy.destroyBuffers()
                  }

                  val v: TextureTarget = TextureTarget(var76.width, var76.height, false, Minecraft.ON_OSX)
                  v.setFilterMode(9729)
                  copy = v
                  var98 = v
               }

               GlStateManager._glBindFramebuffer(36008, var76.frameBufferId)
               GlStateManager._glBindFramebuffer(36009, var98.frameBufferId)
               GlStateManager._glBlitFrameBuffer(0, 0, var77, var78, 0, 0, var77, var78, 16384, 9728)
               var76.bindWrite(false)
               val var79: PoseStack = RenderSystem.getModelViewStack()
               var79.pushPose()
               var79.mulPoseMatrix(event.getPoseStack().last().pose())
               RenderSystem.applyModelViewMatrix()
               RenderSystem.setShader(AfterburnerPlumes.HeatHaze::render$lambda$3)
               RenderSystem.setShaderTexture(0, var98.getColorTextureId())
               RenderSystem.enableBlend()
               RenderSystem.defaultBlendFunc()
               RenderSystem.depthMask(false)
               RenderSystem.enableDepthTest()
               RenderSystem.disableCull()
               val builder: BufferBuilder = Tesselator.getInstance().getBuilder()
               builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)
               var var81: Int = 0

               for (int var82 = n; k < var82; k++) {
                  val var85: Int = var81 * 24

                  for (int v = 0; v < 4; v++) {
                     builder.vertex(q.toDouble()[var85 + var86 * 6], q.toDouble()[var85 + var86 * 6 + 1], q.toDouble()[var85 + var86 * 6 + 2])
                        .uv(q[var85 + var86 * 6 + 3], q[var85 + var86 * 6 + 4])
                        .color(1.0F, 1.0F, 1.0F, RangesKt.coerceIn(q[var85 + var86 * 6 + 5], 0.0F, 1.0F))
                        .endVertex()
                  }
               }

               BufferUploader.drawWithShader(builder.end())
               RenderSystem.enableCull()
               RenderSystem.depthMask(true)
               RenderSystem.disableBlend()
               var79.popPose()
               RenderSystem.applyModelViewMatrix()
            }
         }
      }

      private fun add(
         x0: Double,
         y0: Double,
         z0: Double,
         u0: Float,
         v0: Float,
         a0: Double,
         x1: Double,
         y1: Double,
         z1: Double,
         u1: Float,
         v1: Float,
         a1: Double,
         x2: Double,
         y2: Double,
         z2: Double,
         u2: Float,
         v2: Float,
         a2: Double,
         x3: Double,
         y3: Double,
         z3: Double,
         u3: Float,
         v3: Float,
         a3: Double
      ) {
         if ((n + 1) * 24 <= q.length) {
            val o: Int = n * 24
            this.vertex(n * 24, x0, y0, z0, u0, v0, a0)
            this.vertex(o + 6, x1, y1, z1, u1, v1, a1)
            this.vertex(o + 12, x2, y2, z2, u2, v2, a2)
            this.vertex(o + 18, x3, y3, z3, u3, v3, a3)
            val var42: Int = n++
         }
      }

      private fun vertex(b: Int, x: Double, y: Double, z: Double, u: Float, v: Float, alpha: Double) {
         q[b] = x.toFloat()
         q[b + 1] = y.toFloat()
         q[b + 2] = z.toFloat()
         q[b + 3] = u
         q[b + 4] = v
         q[b + 5] = alpha.toFloat()
      }

      @JvmStatic
      fun `render$lambda$3`(`$program`: ShaderInstance): ShaderInstance {
         return `$program`
      }
   }

   private class Plume {
      public final var x: Double
         internal set

      public final var y: Double
         internal set

      public final var z: Double
         internal set

      public final var dx: Double
         internal set

      public final var dy: Double
         internal set

      public final var dz: Double = -1.0
         internal set

      public final var radius: Double = 0.4
         internal set

      public final var inset: Double
         internal set

      public final var cavityDepth: Double = -1.0
         internal set

      public final var active: Boolean
         internal set

      public final var intensity: Double
         internal set

      public final var chamberGlow: Double
         internal set

      public final var clock: Double = java.lang.Double.NaN
         internal set

      public final var ignitedAt: Double = -1.0E9
         internal set

      public final var seenAt: Double
         internal set

      public final val seed: Double = Math.random() * 1000.0

      public final var palette: FloatArray = AfterburnerPlumes.DEFAULT_PALETTE
         internal set

      private final var paletteSource: FloatArray?
      private final var paletteTier: Int = -1

      public final var tier: Int = -1
         internal set

      public final var throttle: Double = 1.0
         internal set

      public final var haze: Double
         internal set

      public final var hazeTarget: Double
         internal set

      public final var hazeScale: Double = 1.0
         internal set

      public final var camDistSq: Double
         internal set

      public fun palette(source: FloatArray?, tier: Int) {
         if (source != this.paletteSource || tier != this.paletteTier) {
            this.paletteSource = source
            this.paletteTier = tier
            this.palette = if (tier < 0)
               (if (source != null && source.length >= 12) source else AfterburnerPlumes.DEFAULT_PALETTE)
               else
               AfterburnerStyles.blend(
                  if (source != null && source.length >= 12) source else AfterburnerPlumes.DEFAULT_PALETTE,
                  AfterburnerPlumes.DEFAULT_PALETTE,
                  AfterburnerStyles.of(tier, 1.0, 1.0)
               )
         }
      }
   }
}
