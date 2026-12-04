package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.api.effect.MissilePresentation
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import java.util.BitSet
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4f
import org.joml.Vector3f

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FxLights {
   private const val MAX_LIGHTS: Int = 48
   private const val MAX_POOL_LIGHTS: Int = 16
   private const val MAX_POOL_QUADS: Int = 6000
   private const val MAX_POOL_RADIUS: Int = 24
   private const val MAX_RADIUS: Double = 48.0
   private final val SURFACE: Types = Types.MOTION_BLOCKING
   private final val probe: MutableBlockPos = MutableBlockPos()
   private final val lights: Array<com.atsuishio.superbwarfare.client.particle.FxLights.Light>
   private final var count: Int
   private final var level: Any?
   private final var now: Double

   @JvmStatic
   public final var enabled: Boolean

   @JvmStatic
   public final var renderNanos: Long
      private set

   @JvmStatic
   public final var lastLights: Int
      private set

   @JvmStatic
   public final var lastPoolQuads: Int
      private set

   private const val GLOW_NEAR: Double = 48.0
   private const val GLOW_FULL: Double = 96.0
   private const val GLOW_SEGMENTS: Int = 8
   private const val INTERIOR_RADIUS: Int = 12
   private const val MAX_INTERIOR_BUILDS: Int = 2
   private const val MAX_INTERIOR_FACES: Int = 2500
   private final val DIR: Array<IntArray>
   private final var occ: BitSet
   private final val scanPos: MutableBlockPos
   private final val pq: FloatArray
   private final val py: FloatArray
   private final val pc: FloatArray
   private const val MAX_WALL_QUADS: Int = 4000
   private final val SIDE_X: IntArray
   private final val SIDE_Z: IntArray
   private final val wq: FloatArray
   private final val wc: FloatArray
   private final var heights: IntArray
   private const val HZ_SECTORS: Int = 64
   private const val HZ_STEP: Double = 0.5
   private const val HZ_MAX_STEPS: Int = 64
   private final val horizon: FloatArray
   private final var hzSteps: Int
   private final var hzEye: Double
   public const val ROCKET_NOZZLE_CALIBRES: Double = 9.0

   private fun top(world: Level, x: Int, z: Int, aboveY: Int): Int {
      var top: Int = world.getHeight(SURFACE, x, z)
      if (top <= aboveY) {
         return top
      } else {
         val steps: Int = 0

         while (steps++ < 16 && world.getBlockState((BlockPos)probe.set(x, top - 1, z)).is(BlockTags.LEAVES)) {
            top--

            while (steps++ < 32 && top > aboveY && world.getBlockState((BlockPos)probe.set(x, top - 1, z)).isAir()) {
               top--
            }
         }

         return top
      }
   }

   private fun fullTop(world: Level, x: Int, top: Int, z: Int): Boolean {
      return world.getBlockState(probe.set(x, top - 1, z) as BlockPos).isSolidRender(world as BlockGetter, probe as BlockPos)
   }

   private fun clock(): Double {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level == null) {
         return now
      } else {
         val world: ClientLevel = mc.level
         if (mc.level != level) {
            level = mc.level
            count = 0
         }

         return Math.max(now, mc.level.getGameTime().toDouble())
      }
   }

   private fun slot(key: Long, t: Double): com.atsuishio.superbwarfare.client.particle.FxLights.Light? {
      if (key != 0L) {
         var weakest: Int = 0

         for (int w = count; i < w; i++) {
            if (lights[weakest].getKey() == key) {
               return lights[weakest]
            }
         }
      }

      if (count < 48) {
         return lights[count++]
      } else {
         var var12: FxLights.Light = null
         var var14: Double = java.lang.Double.MAX_VALUE
         var i: Int = 0

         for (int var9 = count; i < var9; i++) {
            val c: Double = lights[i].current(t) * lights[i].getRadius()
            if (c < var14) {
               var14 = c
               var12 = lights[i]
            }
         }

         return var12
      }
   }

   @JvmStatic
   public fun glowBoost(partialTick: Float): Float {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level == null) {
         return 1.15F
      } else {
         val world: ClientLevel = mc.level
         val pos: BlockPos = BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition() as Position)
         return 1.15F
            + 1.35F
               * (
                  1.0F
                     - RangesKt.coerceIn(
                        Math.max(
                           world.getBrightness(LightLayer.SKY, pos).toFloat() / 15.0F * RangesKt.coerceIn(world.getSkyDarken(partialTick), 0.0F, 1.0F),
                           world.getBrightness(LightLayer.BLOCK, pos).toFloat() / 15.0F * 0.8F
                        ),
                        0.0F,
                        1.0F
                     )
               )
      }
   }

   @JvmStatic
   public fun flash(x: Double, y: Double, z: Double, radius: Double, level: Double, ticks: Double) {
      flash(x, y, z, radius, level, ticks, 1.0, 1.0F, 0.5F, 0.22F)
   }

   @JvmStatic
   public fun flash(x: Double, y: Double, z: Double, radius: Double, level: Double, ticks: Double, boost: Double, r: Float, g: Float, b: Float) {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(z)
         && !java.lang.Double.isNaN(z)
         && !(radius <= 0.0)
         && !(level <= 0.0)) {
         val t: Double = INSTANCE.clock()
         var l: Int = 0

         for (int var20 = count; i < var20; i++) {
            val o: FxLights.Light = lights[l]
            if (lights[l].getKey() == 0L && !(o.getLife() <= 0.0) && o.getBoost() == boost) {
               val dx: Double = o.getX() - x
               val dy: Double = o.getY() - y
               val dz: Double = o.getZ() - z
               if (dx * dx + dy * dy + dz * dz < 2.25) {
                  o.setRadius(Math.max(o.current(t) / Math.max(o.getLevel(), 0.001) * o.getRadius(), Math.min(radius, 48.0)))
                  o.setLevel(Math.max(o.current(t), Math.min(level, 15.0)))
                  o.setBorn(t)
                  o.setLife(Math.max(ticks, 0.5))
                  return
               }
            }
         }

         val var10000: FxLights.Light = INSTANCE.slot(0L, t)
         if (var10000 != null) {
            var10000.setKey(0L)
            var10000.setX(x)
            var10000.setY(y)
            var10000.setZ(z)
            var10000.setRadius(Math.min(radius, 48.0))
            var10000.setLevel(Math.min(level, 15.0))
            var10000.setBorn(t)
            var10000.setLife(Math.max(ticks, 0.5))
            var10000.setSeen(t)
            var10000.setBoost(boost)
            var10000.setR(r)
            var10000.setG(g)
            var10000.setB(b)
            var10000.setFaceKey(java.lang.Long.MIN_VALUE)
            var10000.setFaceCount(0)
         }
      }
   }

   @JvmStatic
   public fun sustain(key: Long, x: Double, y: Double, z: Double, radius: Double, level: Double) {
      sustain(key, x, y, z, radius, level, 1.0, 1.0F, 0.5F, 0.22F)
   }

   @JvmStatic
   public fun sustain(key: Long, x: Double, y: Double, z: Double, radius: Double, level: Double, boost: Double, r: Float, g: Float, b: Float) {
      if (!java.lang.Double.isInfinite(x)
         && !java.lang.Double.isNaN(x)
         && !java.lang.Double.isInfinite(y)
         && !java.lang.Double.isNaN(y)
         && !java.lang.Double.isInfinite(z)
         && !java.lang.Double.isNaN(z)
         && !(radius <= 0.0)
         && !(level <= 0.05)) {
         val t: Double = INSTANCE.clock()
         val var10000: FxLights.Light = INSTANCE.slot(key, t)
         if (var10000 != null) {
            if (var10000.getKey() != key) {
               var10000.setFaceKey(java.lang.Long.MIN_VALUE)
               var10000.setFaceCount(0)
            }

            var10000.setKey(key)
            var10000.setX(x)
            var10000.setY(y)
            var10000.setZ(z)
            var10000.setRadius(Math.min(radius, 48.0))
            var10000.setLevel(Math.min(level, 15.0))
            var10000.setLife(0.0)
            var10000.setSeen(t)
            var10000.setBoost(boost)
            var10000.setR(r)
            var10000.setG(g)
            var10000.setB(b)
         }
      }
   }

   @JvmStatic
   public fun levelAt(x: Double, y: Double, z: Double): Int {
      if (count != 0 && enabled) {
         val t: Double = now
         var best: Double = 0.0
         var i: Int = 0

         for (int var11 = count; i < var11; i++) {
            val l: FxLights.Light = lights[i]
            val dx: Double = x - lights[i].getX()
            val dy: Double = y - l.getY()
            val dz: Double = z - l.getZ()
            val r2: Double = l.getRadius() * l.getRadius()
            val d2: Double = dx * dx + dy * dy + dz * dz
            if (!(dx * dx + dy * dy + dz * dz >= r2)) {
               val f: Double = 1.0 - Math.sqrt(d2 / r2)
               val v: Double = l.current(t) * f * (2.0 - f)
               if (v > best) {
                  best = v
               }
            }
         }

         return RangesKt.coerceIn(best.toInt(), 0, 15)
      } else {
         return 0
      }
   }

   @SubscribeEvent
   public fun onRender(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
         run label29@{
            val started: Long = System.nanoTime()

            try {
               this.renderGround(event)
               this.renderGlows(event)
            } catch (var5: java.lang.Throwable) {
               renderNanos = renderNanos + (System.nanoTime() - started)
            }

            renderNanos = renderNanos + (System.nanoTime() - started)
         }
      }
   }

   private fun renderGround(event: RenderLevelStageEvent) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val world: ClientLevel = mc.level
         now = mc.level.getGameTime().toDouble() + event.getPartialTick()
         var n: Int = 0
         var cam: Int = 0

         for (int order = count; i < order; i++) {
            if (lights[cam].current(now) > 0.05) {
               if (n != cam) {
                  val quads: FxLights.Light = lights[n]
                  lights[n] = lights[cam]
                  lights[cam] = quads
               }

               n++
            }
         }

         count = n
         lastLights = count
         lastPoolQuads = 0
         if (count != 0 && enabled) {
            val var75: Vec3 = event.getCamera().getPosition()
            val var76: java.util.List = CollectionsKt.take(
               CollectionsKt.sortedWith(RangesKt.until(0, count) as java.lang.Iterable, new FxLights$renderGround$$inlined$sortedByDescending$1()), 16
            )
            var var78: Int = 0
            var var79: Int = 0
            var builds: Int = 0
            val pose: Matrix4f = event.getPoseStack().last().pose()
            val builder: java.util.Iterator = var76.iterator()

            while (true) {
               val l: FxLights.Light
               val a: Double
               val strength: Double
               val lby: Int
               while (true) {
                  if (!builder.hasNext()) {
                     lastPoolQuads = var78 + var79
                     if (var78 + var79 == 0) {
                        return
                     }

                     val var80: BufferBuilder = Tesselator.getInstance().getBuilder()
                     var80.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
                     var var81: Int = 0

                     for (int var83 = walls; q < var83; q++) {
                        val var85: Int = var81 * 16

                        for (int v = 0; v < 4; v++) {
                           val var88: Float = wq[var85 + v * 4 + 3]
                           val over: Float = Math.max(1.0F, wq[var85 + v * 4 + 3])
                           var80.vertex(pose, wq[var85 + v * 4], wq[var85 + v * 4 + 1], wq[var85 + v * 4 + 2])
                              .color(
                                 Math.min(1.0F, wc[var81 * 3] * over),
                                 Math.min(1.0F, wc[var81 * 3 + 1] * over),
                                 Math.min(1.0F, wc[var81 * 3 + 2] * over),
                                 Math.min(1.0F, var88)
                              )
                              .endVertex()
                        }
                     }

                     var81 = 0

                     for (int var84 = quads; q < var84; q++) {
                        val var86: Int = var81 * 12

                        for (int v = 0; v < 4; v++) {
                           val var89: Float = pq[var86 + var87 * 3 + 2]
                           val var90: Float = Math.max(1.0F, pq[var86 + var87 * 3 + 2])
                           var80.vertex(pose, pq[var86 + var87 * 3], py[var81], pq[var86 + var87 * 3 + 1])
                              .color(
                                 Math.min(1.0F, pc[var81 * 3] * var90),
                                 Math.min(1.0F, pc[var81 * 3 + 1] * var90),
                                 Math.min(1.0F, pc[var81 * 3 + 2] * var90),
                                 Math.min(1.0F, var89)
                              )
                              .endVertex()
                        }
                     }

                     RenderSystem.setShader(FxLights::renderGround$lambda$1)
                     RenderSystem.enableBlend()
                     RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE)
                     RenderSystem.depthMask(false)
                     RenderSystem.enableDepthTest()
                     RenderSystem.disableCull()
                     BufferUploader.drawWithShader(var80.end())
                     RenderSystem.enableCull()
                     RenderSystem.depthMask(true)
                     RenderSystem.defaultBlendFunc()
                     RenderSystem.disableBlend()
                     return
                  }

                  l = lights[(builder.next() as java.lang.Number).toInt()]
                  val o: Double = l.current(now)
                  if (!(o < 6.0) && !(l.getRadius() < 8.0)) {
                     a = Math.min(l.getRadius(), 24.0)
                     strength = RangesKt.coerceAtMost(o / 15.0 * (o / 15.0) * 0.32 * l.getBoost(), 1.6)
                     val lbx: Int = Math.floor.toInt()(l.getX())
                     lby = Math.floor.toInt()(l.getY())
                     val lbz: Int = Math.floor.toInt()(l.getZ())
                     val key: Long = BlockPos.asLong(lbx, lby, lbz)
                     if (l.getFaceKey() == key) {
                        break
                     }

                     var bx0: FxLights.Light = null
                     var bx1: Int = 0

                     for (int bz0 = count; j < bz0; j++) {
                        val bz1: FxLights.Light = lights[bx1]
                        if (lights[bx1] != l && lights[bx1].getFaceKey() == key) {
                           bx0 = bz1
                           break
                        }
                     }

                     if (bx0 != null) {
                        l.setCovered(bx0.getCovered())
                        l.setFaceCount(bx0.getFaceCount())
                        if (l.getFaces().length < bx0.getFaceCount() * 15) {
                           l.setFaces(new float[37500])
                        }

                        System.arraycopy(bx0.getFaces(), 0, l.getFaces(), 0, bx0.getFaceCount() * 15)
                     } else {
                        if (builds >= 2) {
                           continue
                        }

                        l.setCovered(this.top(world as Level, lbx, lbz, lby + 1) > lby + 1)
                        if (l.getCovered()) {
                           this.buildInterior(world, l, lbx, lby, lbz)
                           builds++
                        } else {
                           l.setFaceCount(0)
                        }
                     }

                     l.setFaceKey(key)
                     break
                  }
               }

               if (l.getCovered()) {
                  val var92: Double = Math.min(a, 12.0)
                  val var95: Double = RangesKt.coerceAtMost(strength * 1.25, 1.8)
                  val var97: FloatArray = l.getFaces()
                  var var98: Int = 0

                  for (int var100 = l.getFaceCount(); k < var100 && walls < 4000; k++) {
                     val var102: Int = var98 * 15
                     val var103: Float = var97[var98 * 15 + 12]
                     val var104: Float = var97[var98 * 15 + 13]
                     val nz: Float = var97[var102 + 14]
                     val var106: Int = var79 * 16
                     var var107: Float = 0.0F

                     for (int v = 0; v < 4; v++) {
                        val var111: Double = var97[var102 + var109 * 3]
                        val var113: Double = var97[var102 + var109 * 3 + 1]
                        val var115: Double = var97[var102 + var109 * 3 + 2]
                        val var117: Float = this.interior(l, var92, var95, var111, var113, var97.toDouble()[var102 + var109 * 3 + 2], var103, var104, nz)
                        wq[var106 + var109 * 4] = (var111 - var75.x).toFloat()
                        wq[var106 + var109 * 4 + 1] = (var113 - var75.y).toFloat()
                        wq[var106 + var109 * 4 + 2] = (var115 - var75.z).toFloat()
                        wq[var106 + var109 * 4 + 3] = var117
                        var107 += var117
                     }

                     if (!(var107 < 0.004F)) {
                        wc[var79 * 3] = l.getR()
                        wc[var79 * 3 + 1] = l.getG()
                        wc[var79 * 3 + 2] = l.getB()
                        var79++
                     }
                  }
               } else {
                  val var91: Int = Math.floor.toInt()(l.getX() - a)
                  val var93: Int = Math.floor.toInt()(l.getX() + a)
                  val var94: Int = Math.floor.toInt()(l.getZ() - a)
                  val var96: Int = Math.floor.toInt()(l.getZ() + a)
                  val gw: Int = var93 - var91 + 3
                  val gh: Int = var96 - var94 + 3
                  if (heights.length < gw * (var96 - var94 + 3)) {
                     heights = new int[gw * gh]
                  }

                  for (int gx = 0; gx < gw; gx++) {
                     for (int gz = 0; gz < gh; gz++) {
                        heights[bx * gh + bz] = this.top(world as Level, var91 - 1 + bx, var94 - 1 + bz, lby + 1)
                     }
                  }

                  this.buildHorizon(l, a, var91, var94, gw, gh)
                  var var99: Int = var91
                  if (var91 <= var93) {
                     while (true) {
                        var var101: Int = var94
                        if (var94 <= var96) {
                           while (quads < 6000) {
                              val topI: Int = heights[(var99 - var91 + 1) * gh + var101 - var94 + 1]
                              val top: Double = heights[(var99 - var91 + 1) * gh + var101 - var94 + 1]
                              if (!(topI - l.getY() < a + 1) || !(l.getY() - topI < a + 1) || this.fullTop(world as Level, var99, topI, var101)) {
                                 for (int d = 0; d < 4 && walls < 4000; d++) {
                                    val dx: Int = SIDE_X[dy]
                                    val o: Int = SIDE_Z[dy]
                                    val a00: Int = heights[(var99 - var91 + 1 + dx) * gh + var101 - var94 + 1 + SIDE_Z[dy]]
                                    if (heights[(var99 - var91 + 1 + dx) * gh + var101 - var94 + 1 + SIDE_Z[dy]] < topI) {
                                       val a10: Double = if (dx > 0) var99 + 1.0 else (if (dx < 0) var99 else 0.0)
                                       val a01: Double = if (o > 0) var101 + 1.0 else (if (o < 0) var101 else 0.0)
                                       if (!(
                                          (if (dx != 0) (l.getX() - a10) * dx else (l.getZ() - (if (o > 0) var101 + 1.0 else (if (o < 0) var101 else 0.0))) * o)
                                             <= 0.05
                                       )) {
                                          val z0: Double = Math.max(a00.toDouble(), l.getY() - a)
                                          val y1: Double = Math.min(top, l.getY() + a)
                                          if (!(y1 - z0 < 0.05)) {
                                             val var119: Double
                                             val var120: Double
                                             val var121: Double
                                             val var122: Double
                                             if (dx != 0) {
                                                var119 = a10
                                                var121 = a10
                                                var120 = var101
                                                var122 = var101 + 1.0
                                             } else {
                                                var120 = a01
                                                var122 = a01
                                                var119 = var99
                                                var121 = var99 + 1.0
                                             }

                                             val ox: Double = dx * 0.015
                                             val oz: Double = o * 0.015
                                             val midX: Double = (var119 + var121) * 0.5 + dx * 0.05
                                             val midZ: Double = (var120 + var122) * 0.5 + o * 0.05
                                             var ya: Double = z0

                                             while (ya < y1 - 1.0E-6 && walls < 4000) {
                                                val yb: Double = Math.min(y1, Math.floor(ya) + 1.0)
                                                if (!this.occluded(l, midX, yb, midZ)) {
                                                   val w00: Float = this.wall(l, a, strength, var119, ya, var120)
                                                   val w01: Float = this.wall(l, a, strength, var119, yb, var120)
                                                   val w11: Float = this.wall(l, a, strength, var121, yb, var122)
                                                   val w10: Float = this.wall(l, a, strength, var121, ya, var122)
                                                   if (w00 + w01 + w11 + w10 >= 0.004F) {
                                                      val w: Int = var79 * 16
                                                      wq[var79 * 16] = (var119 + ox - var75.x).toFloat()
                                                      wq[w + 1] = (ya - var75.y).toFloat()
                                                      wq[w + 2] = (var120 + oz - var75.z).toFloat()
                                                      wq[w + 3] = w00
                                                      wq[w + 4] = (var119 + ox - var75.x).toFloat()
                                                      wq[w + 5] = (yb - var75.y).toFloat()
                                                      wq[w + 6] = (var120 + oz - var75.z).toFloat()
                                                      wq[w + 7] = w01
                                                      wq[w + 8] = (var121 + ox - var75.x).toFloat()
                                                      wq[w + 9] = (yb - var75.y).toFloat()
                                                      wq[w + 10] = (var122 + oz - var75.z).toFloat()
                                                      wq[w + 11] = w11
                                                      wq[w + 12] = (var121 + ox - var75.x).toFloat()
                                                      wq[w + 13] = (ya - var75.y).toFloat()
                                                      wq[w + 14] = (var122 + oz - var75.z).toFloat()
                                                      wq[w + 15] = w10
                                                      wc[var79 * 3] = l.getR()
                                                      wc[var79 * 3 + 1] = l.getG()
                                                      wc[var79 * 3 + 2] = l.getB()
                                                      var79++
                                                   }
                                                }

                                                ya = yb
                                             }
                                          }
                                       }
                                    }
                                 }

                                 val var105: Double = l.getY() - top
                                 if (!(var105 < -1.0) && !(var105 > a) && !this.occluded(l, var99.toDouble() + 0.5, top, var101.toDouble() + 0.5)) {
                                    val var108: Int = var78 * 12
                                    pc[var78 * 3] = l.getR()
                                    pc[var78 * 3 + 1] = l.getG()
                                    pc[var78 * 3 + 2] = l.getB()
                                    val var110: Float = this.pool(l, a, strength, var99.toDouble(), top, var101.toDouble())
                                    val var112: Float = this.pool(l, a, strength, var99.toDouble() + 1.0, top, var101.toDouble())
                                    val a11: Float = this.pool(l, a, strength, var99.toDouble() + 1.0, top, var101.toDouble() + 1.0)
                                    val var114: Float = this.pool(l, a, strength, var99.toDouble(), top, var101.toDouble() + 1.0)
                                    if (!(var110 + var112 + a11 + var114 < 0.004F)) {
                                       val yf: Float = (top + 0.015 - var75.y).toFloat()
                                       val var116: Float = (var99 - var75.x).toFloat()
                                       val x1: Float = (var99 + 1 - var75.x).toFloat()
                                       val var118: Float = (var101 - var75.z).toFloat()
                                       val z1: Float = (var101 + 1 - var75.z).toFloat()
                                       pq[var108] = var116
                                       pq[var108 + 1] = var118
                                       pq[var108 + 2] = var110
                                       pq[var108 + 3] = var116
                                       pq[var108 + 4] = z1
                                       pq[var108 + 5] = var114
                                       pq[var108 + 6] = x1
                                       pq[var108 + 7] = z1
                                       pq[var108 + 8] = a11
                                       pq[var108 + 9] = x1
                                       pq[var108 + 10] = var118
                                       pq[var108 + 11] = var112
                                       py[var78] = yf
                                       var78++
                                    }
                                 }
                              }

                              if (var101 == var96) {
                                 break
                              }

                              var101++
                           }
                        }

                        if (var99 == var93) {
                           break
                        }

                        var99++
                     }
                  }
               }
            }
         }
      }
   }

   private fun renderGlows(event: RenderLevelStageEvent) {
      if (count != 0 && enabled) {
         val camera: Camera = event.getCamera()
         val cam: Vec3 = camera.getPosition()
         val left: Vector3f = camera.getLeftVector()
         val up: Vector3f = camera.getUpVector()
         val pose: Matrix4f = event.getPoseStack().last().pose()
         var builder: BufferBuilder = null
         var i: Int = 0

         for (int var9 = count; i < var9; i++) {
            val l: FxLights.Light = lights[i]
            val lv: Double = lights[i].current(now)
            if (!(lv < 3.0)) {
               val dx: Double = l.getX() - cam.x
               val dy: Double = l.getY() - cam.y
               val dz: Double = l.getZ() - cam.z
               val dist: Double = Math.sqrt(dx * dx + dy * dy + dz * dz)
               if (!(dist < 48.0)) {
                  val a: Float = RangesKt.coerceAtMost(
                     (float)(lv / 15.0 * (lv / 15.0) * 0.55 * Math.min(l.getBoost(), 2.0) * RangesKt.coerceIn((dist - 48.0) / 48.0, 0.0, 1.0)), 1.0F
                  )
                  if (!(a < 0.01F)) {
                     val size: Float = Math.max.toFloat()(l.getRadius() * 0.3 * (lv / 15.0), dist * 0.0013)
                     if (builder == null) {
                        builder = Tesselator.getInstance().getBuilder()
                        builder.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)
                     }

                     val cx: Float = dx.toFloat()
                     val cy: Float = dy.toFloat()
                     val cz: Float = dz.toFloat()
                     val over: Float = Math.max(1.0F, a)
                     val r: Float = Math.min(1.0F, l.getR() * over)
                     val g: Float = Math.min(1.0F, l.getG() * over)
                     val b: Float = Math.min(1.0F, l.getB() * over)

                     for (int k = 0; k < 8; k++) {
                        val a0: Double = k * (Math.PI / 4)
                        val a1: Double = (k + 1) * (Math.PI / 4)
                        val c0: Float = Math.cos(a0).toFloat() * size
                        val s0: Float = Math.sin(a0).toFloat() * size
                        val c1: Float = Math.cos(a1).toFloat() * size
                        val s1: Float = Math.sin(a1).toFloat() * size
                        builder.vertex(pose, cx, cy, cz).color(r, g, b, a).endVertex()
                        builder.vertex(pose, cx + left.x() * c0 + up.x() * s0, cy + left.y() * c0 + up.y() * s0, cz + left.z() * c0 + up.z() * s0)
                           .color(r, g, b, 0.0F)
                           .endVertex()
                        builder.vertex(pose, cx + left.x() * c1 + up.x() * s1, cy + left.y() * c1 + up.y() * s1, cz + left.z() * c1 + up.z() * s1)
                           .color(r, g, b, 0.0F)
                           .endVertex()
                     }
                  }
               }
            }
         }

         if (builder != null) {
            RenderSystem.setShader(FxLights::renderGlows$lambda$2)
            RenderSystem.enableBlend()
            RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE)
            RenderSystem.depthMask(false)
            RenderSystem.enableDepthTest()
            RenderSystem.disableCull()
            BufferUploader.drawWithShader(builder.end())
            RenderSystem.enableCull()
            RenderSystem.depthMask(true)
            RenderSystem.defaultBlendFunc()
            RenderSystem.disableBlend()
         }
      }
   }

   private fun buildInterior(world: ClientLevel, l: com.atsuishio.superbwarfare.client.particle.FxLights.Light, lbx: Int, lby: Int, lbz: Int) {
      val n: Int = 12 * 2 + 3
      val x0: Int = lbx - 12 - 1
      val y0: Int = lby - 12 - 1
      val z0: Int = lbz - 12 - 1
      occ.clear()

      for (int gx = 0; gx < n; gx++) {
         for (int gy = 0; gy < n; gy++) {
            val wy: Int = y0 + gy
            if (!world.isOutsideBuildHeight(y0 + gy)) {
               for (int gz = 0; gz < n; gz++) {
                  scanPos.set(x0 + lx, wy, z0 + lz)
                  val state: BlockState = world.getBlockState(scanPos as BlockPos)
                  if (!state.isAir() && state.isSolidRender(world as BlockGetter, scanPos as BlockPos)) {
                     occ.set((lx * n + gy) * n + lz)
                  }
               }
            }
         }
      }

      val var69: Double = l.getX()
      var var82: Double = l.getY()
      val var70: Double = l.getZ()
      val count: FxLights = this
      var gyx: Int = lby - y0
      var gx: Int = lbx - x0
      val gzx: Int = lbz - z0

      var gyxx: Int
      for (gyxx = 0; gyxx < 3 && gyx > 0 && occ.get((gx * n + gyx) * n + gzx); gyxx++) {
         gyx--
      }

      if (gyxx > 0) {
         var82 = y0 + gyx + 0.5
      }

      if (l.getFaces().length < 37500) {
         l.setFaces(new float[37500])
      }

      val f: FloatArray = l.getFaces()
      val var71: Int = 0
      val var72: Double = (12 + 0.5) * (12 + 0.5)
      gx = 1

      label88@
      for (int var74 = n - 1; gx < var74; gx++) {
         gyxx = 1

         for (int var23 = n - 1; gyxx < var23; gyxx++) {
            var gzxx: Int = 1

            for (int var25 = n - 1; gzxx < var25; gzxx++) {
               if (occ.get((gx * n + gyxx) * n + gzxx)) {
                  val bx: Int = x0 + gx
                  val by: Int = y0 + gyxx
                  val bz: Int = z0 + gzxx
                  if (!(
                     (bx + 0.5 - var69) * (bx + 0.5 - var69) + (by + 0.5 - var82) * (by + 0.5 - var82) + (z0 + gzxx + 0.5 - var70) * (z0 + gzxx + 0.5 - var70)
                        > var72
                  )) {
                     for (int[] d : DIR) {
                        if (!occ.get(((gx + d[0]) * n + gyxx + d[1]) * n + gzxx + d[2])) {
                           val fx: Double = bx + 0.5 + d[0] * 0.5
                           val fy: Double = by + 0.5 + d[1] * 0.5
                           val fz: Double = bz + 0.5 + d[2] * 0.5
                           if (!((var69 - fx) * d[0] + (var82 - fy) * d[1] + (var70 - (bz + 0.5 + d[2] * 0.5)) * d[2] <= 0.05)
                              && this.clear(
                                 n,
                                 x0,
                                 y0,
                                 z0,
                                 var69,
                                 var82,
                                 var70,
                                 fx + d.toDouble()[0] * 0.05,
                                 fy + d.toDouble()[1] * 0.05,
                                 bz.toDouble() + 0.5 + d.toDouble()[2] * 0.5 + d.toDouble()[2] * 0.05
                              )) {
                              val o: Int = var71 * 15
                              val px: Double = fx + d[0] * 0.015
                              val py: Double = fy + d[1] * 0.015
                              val pz: Double = fz + d[2] * 0.015
                              val var76: Double
                              val var77: Double
                              val var78: Double
                              val var79: Double
                              val var80: Double
                              val var81: Double
                              if (d[0] != 0) {
                                 var76 = 0.0
                                 var77 = 0.5
                                 var78 = 0.0
                                 var79 = 0.0
                                 var80 = 0.0
                                 var81 = 0.5
                              } else if (d[1] != 0) {
                                 var76 = 0.5
                                 var77 = 0.0
                                 var78 = 0.0
                                 var79 = 0.0
                                 var80 = 0.0
                                 var81 = 0.5
                              } else {
                                 var76 = 0.5
                                 var77 = 0.0
                                 var78 = 0.0
                                 var79 = 0.0
                                 var80 = 0.5
                                 var81 = 0.0
                              }

                              f[o] = (px - var76 - var79).toFloat()
                              f[o + 1] = (py - var77 - var80).toFloat()
                              f[o + 2] = (pz - var78 - var81).toFloat()
                              f[o + 3] = (px + var76 - var79).toFloat()
                              f[o + 4] = (py + var77 - var80).toFloat()
                              f[o + 5] = (pz + var78 - var81).toFloat()
                              f[o + 6] = (px + var76 + var79).toFloat()
                              f[o + 7] = (py + var77 + var80).toFloat()
                              f[o + 8] = (pz + var78 + var81).toFloat()
                              f[o + 9] = (px - var76 + var79).toFloat()
                              f[o + 10] = (py - var77 + var80).toFloat()
                              f[o + 11] = (pz - var78 + var81).toFloat()
                              f[o + 12] = d[0]
                              f[o + 13] = d[1]
                              f[o + 14] = d[2]
                              if (++var71 >= 2500) {
                                 break@label88
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      l.setFaceCount(var71)
   }

   private fun clear(n: Int, x0: Int, y0: Int, z0: Int, sx: Double, sy: Double, sz: Double, tx: Double, ty: Double, tz: Double): Boolean {
      var ix: Int = Math.floor(sx).toInt()
      var iy: Int = Math.floor(sy).toInt()
      var iz: Int = Math.floor(sz).toInt()
      val ex: Int = Math.floor(tx).toInt()
      val ey: Int = Math.floor(ty).toInt()
      val ez: Int = Math.floor(tz).toInt()
      val dx: Double = tx - sx
      val dy: Double = ty - sy
      val dz: Double = tz - sz
      val stepX: Int = if (dx > 0.0) 1 else -1
      val stepY: Int = if (dy > 0.0) 1 else -1
      val stepZ: Int = if (dz > 0.0) 1 else -1
      val tdx: Double = if (dx != 0.0) Math.abs(1.0 / dx) else java.lang.Double.MAX_VALUE
      val tdy: Double = if (dy != 0.0) Math.abs(1.0 / dy) else java.lang.Double.MAX_VALUE
      val tdz: Double = if (dz != 0.0) Math.abs(1.0 / dz) else java.lang.Double.MAX_VALUE
      var tmx: Double = if (dx != 0.0) (if (dx > 0.0) ix + 1 - sx else sx - ix) * tdx else java.lang.Double.MAX_VALUE
      var tmy: Double = if (dy != 0.0) (if (dy > 0.0) iy + 1 - sy else sy - iy) * tdy else java.lang.Double.MAX_VALUE
      var tmz: Double = if (dz != 0.0) (if (dz > 0.0) iz + 1 - sz else sz - iz) * tdz else java.lang.Double.MAX_VALUE
      val guard: Int = 0

      while ((ix != ex || iy != ey || iz != ez) && guard++ < n * 3) {
         if (tmx < tmy && tmx < tmz) {
            ix += stepX
            tmx += tdx
         } else if (tmy < tmz) {
            iy += stepY
            tmy += tdy
         } else {
            iz += stepZ
            tmz += tdz
         }

         val gx: Int = ix - x0
         val gy: Int = iy - y0
         val gz: Int = iz - z0
         if (gx < 0 || gy < 0 || iz - z0 < 0 || gx >= n || gy >= n || iz - z0 >= n) {
            return true
         }

         if (occ.get((gx * n + gy) * n + gz)) {
            return false
         }
      }

      return true
   }

   private fun interior(
      l: com.atsuishio.superbwarfare.client.particle.FxLights.Light,
      r: Double,
      strength: Double,
      x: Double,
      y: Double,
      z: Double,
      nx: Float,
      ny: Float,
      nz: Float
   ): Float {
      val dx: Double = l.getX() - x
      val dy: Double = l.getY() - y
      val dz: Double = l.getZ() - z
      val dist: Double = Math.sqrt(dx * dx + dy * dy + dz * dz)
      return if (dist / r >= 1.0)
         0.0F
         else
         (float)(
            strength
               * ((1.0 - dist / r) * (1.0 - dist / r))
               * (0.35 + 0.65 * (if (dist > 1.0E-6) RangesKt.coerceIn((dx * nx.toDouble() + dy * ny.toDouble() + dz * nz.toDouble()) / dist, 0.0, 1.0) else 1.0))
         )
   }

   private fun buildHorizon(l: com.atsuishio.superbwarfare.client.particle.FxLights.Light, r: Double, bx0: Int, bz0: Int, gw: Int, gh: Int) {
      hzSteps = Math.min(64, Math.ceil(r / 0.5).toInt())
      val lx: Int = Math.floor.toInt()(l.getX()) - bx0 + 1
      val lz: Int = Math.floor.toInt()(l.getZ()) - bz0 + 1
      val under: Double = if (0 <= lx && lx < gw && 0 <= lz && lz < gh) heights[lx * gh + lz] else l.getY()
      hzEye = Math.max(l.getY(), under + 0.25)

      for (int sct = 0; sct < 64; sct++) {
         val cx: Double = Math.cos(sct.toDouble() * 0.09817477042468103)
         val cz: Double = Math.sin(sct.toDouble() * 0.09817477042468103)
         var best: Float = -1.0E9F
         var k: Int = 0

         for (int var21 = hzSteps; k < var21; k++) {
            val d: Double = (k + 1) * 0.5
            val gx: Int = Math.floor.toInt()(l.getX() + cx * ((k + 1).toDouble() * 0.5)) - bx0 + 1
            val gz: Int = Math.floor.toInt()(l.getZ() + cz * ((k + 1).toDouble() * 0.5)) - bz0 + 1
            if (0 <= gx && gx < gw && 0 <= gz && gz < gh) {
               val slope: Float = (float)((heights[gx * gh + gz] - hzEye) / d)
               if ((float)((heights[gx * gh + gz] - hzEye) / d) > best) {
                  best = slope
               }
            }

            horizon[sct * 64 + k] = best
         }
      }
   }

   private fun occluded(l: com.atsuishio.superbwarfare.client.particle.FxLights.Light, x: Double, y: Double, z: Double): Boolean {
      val dx: Double = x - l.getX()
      val dz: Double = z - l.getZ()
      val d: Double = Math.sqrt(dx * dx + dz * dz)
      val k: Int = Math.min(Math.floor.toInt()((d - 0.75) / 0.5) - 1, hzSteps - 1)
      if (k < 0) {
         return false
      } else {
         val s0: Int = Math.floor.toInt()((Math.atan2(dz, dx) / (Math.PI * 2) * 64.toDouble() + 64.toDouble()) % 64.toDouble()) % 64
         return (y - hzEye) / d < Math.min(horizon[s0 * 64 + k], horizon[(s0 + 1) % 64 * 64 + k]) - 0.05
      }
   }

   private fun wall(l: com.atsuishio.superbwarfare.client.particle.FxLights.Light, r: Double, strength: Double, x: Double, y: Double, z: Double): Float {
      val dx: Double = x - l.getX()
      val dy: Double = y - l.getY()
      val dz: Double = z - l.getZ()
      val d: Double = Math.sqrt(dx * dx + dy * dy + dz * dz) / r
      return if (d >= 1.0) 0.0F else (float)(strength * 0.85 * (1.0 - d) * (1.0 - d) * (1.0 - d))
   }

   @SubscribeEvent
   public fun onClientTick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val world: ClientLevel = mc.level
            val cam: Vec3 = mc.gameRenderer.getMainCamera().getPosition()

            for (Entity entity : world.entitiesForRendering()) {
               if (entity is Projectile) {
                  val rocket: RocketMotorFlight = if ((entity as? FastThrowableProjectile) != null)
                     (entity as? FastThrowableProjectile).rocketMotorFlight()
                     else
                     null
                  if (rocket != null) {
                     val var16: Double = (entity as FastThrowableProjectile).rocketFlightSeconds(1.0F)
                     if (rocket.burning(var16 - 0.05) && !((entity as FastThrowableProjectile).distanceToSqr(cam) > 262144.0)) {
                        var var24: Vec3
                        run label77@{
                           val key: Vec3 = (entity as FastThrowableProjectile).getDeltaMovement()
                           var24 = if (key.lengthSqr() > 1.0E-8) key else null
                           if (var24 != null) {
                              var24 = var24.normalize()
                              if (var24 != null) {
                                 return@label77
                              }
                           }

                           var24 = rocket.getLaunchAxis()
                        }

                        val var21: Vec3 = (entity as FastThrowableProjectile)
                           .position()
                           .add(0.0, (entity as FastThrowableProjectile).toDouble().getBbHeight() * 0.5, 0.0)
                           .subtract(var24.scale(9.0 * rocket.getMotor().getCaliberMetres()))
                        val var22: Long = 84662395338752L or (entity as FastThrowableProjectile).getId()
                        if (var16 <= 0.1) {
                           motorBright(var22, var21.x, var21.y, var21.z)
                        } else {
                           motor(var22, var21.x, var21.y, var21.z)
                        }
                     }
                  } else if (MissilePresentation.isMissile(entity)
                     && !((entity as Projectile).distanceToSqr(cam) > 262144.0)
                     && !((entity as Projectile).getDeltaMovement().lengthSqr() < 0.09)
                     && (
                        entity !is WireGuideMissileEntity
                           || !(entity as WireGuideMissileEntity).hasGuidedPropulsion()
                           || (entity as WireGuideMissileEntity).isGuidedPropulsionThrusting()
                              && !(entity as WireGuideMissileEntity).suppressesGuidedPropulsionTrail()
                     )) {
                     val key: FxLights = this

                     var it: FxLights
                     try {
                        it = key
                        it = (FxLights)Result.constructor-impl(MissilePresentation.nozzlePosition(entity, 1.0F))
                     } catch (var15: java.lang.Throwable) {
                        it = (FxLights)Result.constructor-impl(ResultKt.createFailure(var15))
                     }

                     val nozzle: Vec3 = (
                        if (Result.exceptionOrNull-impl(it) == null)
                           it
                           else
                           (entity as Projectile).position().subtract((entity as Projectile).getDeltaMovement().normalize().scale(0.6))
                     ) as Vec3
                     val var17: Long = 84662395338752L or (entity as Projectile).getId()
                     if (entity is WireGuideMissileEntity && (entity as WireGuideMissileEntity).hasGuidedPropulsion()) {
                        motorBright(var17, nozzle.x, nozzle.y, nozzle.z)
                     } else {
                        motor(var17, nozzle.x, nozzle.y, nozzle.z)
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun motor(key: Long, x: Double, y: Double, z: Double) {
      sustain(key, x, y, z, 5.0, 7.0, 0.5, 1.0F, 0.72F, 0.4F)
   }

   @JvmStatic
   public fun motorBright(key: Long, x: Double, y: Double, z: Double) {
      sustain(key, x, y, z, 6.0, 8.0, 0.6, 1.0F, 0.84F, 0.58F)
   }

   private fun pool(l: com.atsuishio.superbwarfare.client.particle.FxLights.Light, r: Double, strength: Double, x: Double, y: Double, z: Double): Float {
      val dx: Double = x - l.getX()
      val dy: Double = (y - l.getY()) * 1.5
      val dz: Double = z - l.getZ()
      val d: Double = Math.sqrt(dx * dx + dy * dy + dz * dz) / r
      return if (d >= 1.0) 0.0F else (float)(strength * (1.0 - d) * (1.0 - d) * (1.0 - d))
   }

   @JvmStatic
   fun `renderGround$lambda$1`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   @JvmStatic
   fun `renderGlows$lambda$2`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   @JvmStatic
   fun {
      var var0: Int = 0

      val var1: Array<FxLights.Light>
      for (var1 = new FxLights.Light[48]; var0 < 48; var0++) {
         var1[var0] = FxLights.Light()
      }

      lights = var1
      enabled = true
      DIR = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}
      occ = BitSet()
      scanPos = MutableBlockPos()
      pq = new float[72000]
      py = new float[6000]
      pc = new float[18000]
      SIDE_X = new int[]{1, -1, 0, 0}
      SIDE_Z = new int[]{0, 0, 1, -1}
      wq = new float[64000]
      wc = new float[12000]
      heights = new int[4096]
      horizon = new float[4096]
   }

   private class Light {
      public final var key: Long
         internal set

      public final var x: Double
         internal set

      public final var y: Double
         internal set

      public final var z: Double
         internal set

      public final var radius: Double
         internal set

      public final var level: Double
         internal set

      public final var born: Double
         internal set

      public final var life: Double
         internal set

      public final var seen: Double
         internal set

      public final var boost: Double = 1.0
         internal set

      public final var r: Float = 1.0F
         internal set

      public final var g: Float = 0.5F
         internal set

      public final var b: Float = 0.22F
         internal set

      public final var faceKey: Long = java.lang.Long.MIN_VALUE
         internal set

      public final var faces: FloatArray = new float[0]
         internal set

      public final var faceCount: Int
         internal set

      public final var covered: Boolean
         internal set

      public fun current(now: Double): Double {
         return if (this.life > 0.0) this.level * Math.max(0.0, 1.0 - (now - this.born) / this.life) else (if (now - this.seen <= 2.0) this.level else 0.0)
      }
   }
}
