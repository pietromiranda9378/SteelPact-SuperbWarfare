package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.ClientTerrainImpact
import com.atsuishio.superbwarfare.client.FarTerrainClient
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig
import com.atsuishio.superbwarfare.config.server.BlastConfig
import com.atsuishio.superbwarfare.diagnostics.ParticleProbe
import com.atsuishio.superbwarfare.network.message.receive.FireballMessage
import com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage
import com.atsuishio.superbwarfare.tools.blast.BlastModel
import com.atsuishio.superbwarfare.tools.blast.BlastVisuals
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import java.util.ArrayList
import java.util.Arrays
import java.util.Collections
import java.util.IdentityHashMap
import java.util.Random
import kotlin.jvm.functions.Function1
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.ParticleStatus
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction.Axis
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.apache.logging.log4j.Logger
import org.joml.Quaternionf
import org.joml.Vector3f

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object BlastEffects {
   private const val MAX_BLASTS: Int = 64
   private const val MAX_QUADS: Int = 40000
   private const val MAX_SHOCKWAVES: Int = 16
   private const val GRAVITY: Double = 0.04
   private const val EJECTA_GRAVITY: Double = 0.04
   private const val LOG_INTERVAL_MS: Long = 5000L

   @JvmStatic
   public final var shader: ShaderInstance?

   private final val blasts: ArrayList<com.atsuishio.superbwarfare.client.particle.BlastEffects.Blast> = ArrayList()
   private final val shockwaves: ArrayList<com.atsuishio.superbwarfare.client.particle.BlastEffects.Shockwave> = ArrayList()
   private final var trackedLevel: ClientLevel?
   private final var lastLogAt: Long
   private final var effectTicks: Long
   private final val quads: com.atsuishio.superbwarfare.client.particle.BlastEffects.QuadList = BlastEffects.QuadList(40000)
   private final val FACE_SHADE: FloatArray = new float[]{0.8F, 0.8F, 1.0F, 0.55F, 0.9F, 0.9F}
   private final val CUBE_NORMALS: Array<FloatArray>
   private final val CUBE_FACES: Array<Array<FloatArray>>
   private const val FULL_BRIGHT: Int = 15728880

   @JvmStatic
   public fun onFireball(message: FireballMessage) {
      INSTANCE.fireball(message, null)
   }

   internal fun onTerrainImpact(impact: ClientTerrainImpact) {
      val var10000: TntBlast.Plan = TntBlast.plan$default(impact.getPayload().getTntKg(), null, 2, null)
      if (var10000 != null) {
         val at: Vec3 = impact.getHit().getLocation()
         val seed: Long = impact.getId().getMostSignificantBits() xor impact.getId().getLeastSignificantBits()
         if (BlastConfig.fireballVisible()) {
            this.fireball(FireballMessage(at, RangesKt.coerceAtMost(var10000.getRadii().getFireball().toFloat(), 64.0F), seed), impact)
         }

         val budget: Int = BlastConfig.shockwaveMaxParticles()
         if (var10000.getProducesShockwave() && budget > 0) {
            onShockwave(
               ShockwaveMessage(
                  at,
                  var10000.getRadii().getFireball().toFloat(),
                  RangesKt.coerceAtMost(var10000.getRadii().getModerate().toFloat(), 512.0F),
                  BlastConfig.shockwaveDurationTicks(),
                  RangesKt.coerceAtMost(budget, 4000),
                  seed.inv()
               )
            )
         }
      }
   }

   private fun fireball(message: FireballMessage, surface: ClientTerrainImpact?) {
      val var10000: ClientLevel = this.level()
      if (var10000 != null) {
         if (message.valid()) {
            if (blasts.size() >= 64) {
               blasts.remove(0)
            }

            val var16: ParticleStatus = Minecraft.getInstance().options.particles().get() as ParticleStatus
            var var17: Double
            switch (var16 == null ? -1 : BlastEffects.WhenMappings.$EnumSwitchMapping$0[var16.ordinal()]) {
               case 1:
                  var17 = 1.0
                  break
               case 2:
                  var17 = 0.6
                  break
               default:
                  var17 = 0.35
            }

            val p: Vec3 = message.getPosition()
            val blast: BlastEffects.Blast = BlastEffects.Blast(var10000, p.x, p.y, p.z, message.getRadius(), message.getSeed(), effectTicks, var17, surface)
            blasts.add(blast)
            FxLights.flash(p.x, p.y + blast.getRadius() * 0.5, p.z, RangesKt.coerceIn(blast.getRadius() * 7.0, 12.0, 32.0), 15.0, 4.0, 2.0, 1.0F, 0.9F, 0.7F)
            FxLights.flash(
               p.x,
               p.y + blast.getRadius() * 0.5,
               p.z,
               Math.max(10.0, blast.getRadius() * 6.0),
               15.0,
               BlastVisuals.expansionTicks(blast.getKg()) + 12.0,
               1.4,
               1.0F,
               0.55F,
               0.22F
            )
            val clock: Long = System.currentTimeMillis()
            if (clock - lastLogAt >= 5000L) {
               lastLogAt = clock
               val var18: Logger = Mod.LOGGER
               var var11: Array<Any> = new Object[]{blast.getKg()}
               val var10002: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var11, var11.length))
               var11 = new Object[]{blast.getRadius()}
               val var10003: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var11, var11.length))
               var11 = new Object[]{BlastVisuals.expansionTicks(blast.getKg())}
               val var10004: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var11, var11.length))
               var18.info(
                  "TNT blast presented: {} kg, fireball {} m, expansion {} ticks, {} fire / {} smoke / {} chunks{}{}",
                  var10002,
                  var10003,
                  var10004,
                  blast.getFire().length,
                  blast.getSmoke().length,
                  blast.getChunks().size(),
                  if (blast.getGroundBurst()) ", ground burst" else "",
                  if (blast.getMushroom()) ", mushroom cloud" else ""
               )
            }
         }
      }
   }

   @JvmStatic
   public fun onShockwave(message: ShockwaveMessage) {
      if (INSTANCE.level() != null) {
         if (message.valid()) {
            if (shockwaves.size() >= 16) {
               shockwaves.remove(0)
            }

            val p: Vec3 = message.getPosition()
            shockwaves.add(
               BlastEffects.Shockwave(
                  p.x, p.y, p.z, message.getFromRadius().toDouble(), message.getToRadius().toDouble(), message.getDurationTicks(), effectTicks, message.getSeed()
               )
            )
            val var10000: Logger = Mod.LOGGER
            var var4: Array<Any> = new Object[]{message.getFromRadius()}
            val var10002: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var4, var4.length))
            var4 = new Object[]{message.getToRadius()}
            val var10003: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var4, var4.length))
            var10000.info("TNT shockwave presented: {} -> {} m, {} ticks", var10002, var10003, message.getDurationTicks())
         }
      }
   }

   private fun level(): ClientLevel? {
      val level: ClientLevel = Minecraft.getInstance().level
      if (level != trackedLevel) {
         trackedLevel = level
         blasts.clear()
         shockwaves.clear()
      }

      return level
   }

   @SubscribeEvent
   public fun onClientTick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val var10000: ClientLevel = this.level()
         if (var10000 != null) {
            if (!Minecraft.getInstance().isPaused()) {
               effectTicks++
               val now: Long = effectTicks
               blasts.removeIf(BlastEffects::onClientTick$lambda$1)
               shockwaves.removeIf(BlastEffects::onClientTick$lambda$3)
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun onRender(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         if (!ParticleProbe.hideBlasts) {
            var var10000: ClientLevel = this.level()
            if (var10000 != null) {
               val level: ClientLevel = var10000
               if (!blasts.isEmpty() || !shockwaves.isEmpty()) {
                  val mc: Minecraft = Minecraft.getInstance()
                  val camera: Camera = event.getCamera()
                  val cam: Vec3 = camera.getPosition()
                  val time: Double = effectTicks.toDouble() + event.getPartialTick()
                  val var10003: PoseStack = event.getPoseStack()
                  this.renderChunks(mc, var10000, var10003, cam.x, cam.y, cam.z, time, event.getPartialTick())
                  val var16: Array<TextureAtlasSprite> = BlastSprites.INSTANCE.fireballFrames()
                  if (var16 != null) {
                     val var17: Array<TextureAtlasSprite> = BlastSprites.INSTANCE.sootFrames()
                     if (var17 != null) {
                        val var18: Array<TextureAtlasSprite> = BlastSprites.INSTANCE.glowSprites()
                        if (var18 != null) {
                           val sprites: BlastEffects.Sprites = BlastEffects.Sprites(var16, var17, var18[0], var18[1])
                           quads.clear()
                           quads.setPuffs(sprites.getPuffs())
                           val var19: java.util.Iterator = blasts.iterator()
                           var var12: java.util.Iterator = var19

                           while (var12.hasNext()) {
                              var10000 = (ClientLevel)var12.next()
                              (var10000 as BlastEffects.Blast).emit(quads, sprites, level, time, cam.x, cam.y, cam.z)
                           }

                           val var21: java.util.Iterator = shockwaves.iterator()
                           var12 = var21

                           while (var12.hasNext()) {
                              var10000 = (ClientLevel)var12.next()
                              (var10000 as BlastEffects.Shockwave).emit(quads, sprites, time, cam.x, cam.y, cam.z)
                           }

                           if (quads.getSize() != 0) {
                              val var10002: PoseStack = event.getPoseStack()
                              this.drawQuads(mc, var10002, camera)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private fun drawQuads(mc: Minecraft, poseStack: PoseStack, camera: Camera) {
      if (shader != null) {
         label35: {
            val program: ShaderInstance = shader
            quads.sortBackToFront()
            val left: Vector3f = camera.getLeftVector()
            val up: Vector3f = camera.getUpVector()
            val modelView: PoseStack = RenderSystem.getModelViewStack()
            modelView.pushPose()
            modelView.mulPoseMatrix(poseStack.last().pose())
            RenderSystem.applyModelViewMatrix()
            mc.gameRenderer.lightTexture().turnOnLightLayer()
            RenderSystem.setShader(BlastEffects::drawQuads$lambda$4)
            program.safeGetUniform("GlowBoost").set(FxLights.glowBoost(Minecraft.getInstance().getFrameTime()))
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
            RenderSystem.enableBlend()
            RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA)
            RenderSystem.depthMask(false)
            RenderSystem.enableDepthTest()
            RenderSystem.disableCull()
            val oldFogStart: Float = RenderSystem.getShaderFogStart()
            val oldFogEnd: Float = RenderSystem.getShaderFogEnd()
            val farRange: Float = this.farRange()
            if (farRange > 0.0F) {
               RenderSystem.setShaderFogStart(Math.max(oldFogStart, farRange))
               RenderSystem.setShaderFogEnd(Math.max(oldFogEnd, farRange + 512.0F))
            }

            val var10000: BufferBuilder = Tesselator.getInstance().getBuilder()
            val builder: BufferBuilder = var10000
            var10000.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE)
            quads.write(var10000, left.x().toDouble(), left.y().toDouble(), left.z().toDouble(), up.x().toDouble(), up.y().toDouble(), up.z().toDouble())

            try {
               BufferUploader.drawWithShader(builder.end())
            } catch (var13: java.lang.Throwable) {
               RenderSystem.setShaderFogStart(oldFogStart)
               RenderSystem.setShaderFogEnd(oldFogEnd)
            }

            RenderSystem.setShaderFogStart(oldFogStart)
            RenderSystem.setShaderFogEnd(oldFogEnd)
         }
      }
   }

   private fun farRange(): Float {
      val var1: BlastEffects = this

      var `$this$farRange_u24lambda_u245`: BlastEffects
      try {
         `$this$farRange_u24lambda_u245` = var1
         `$this$farRange_u24lambda_u245` = (BlastEffects)Result.constructor-impl(
            if (FarVehicleRenderConfig.ENABLED.get() && FarTerrainClient.ready()) FarTerrainClient.renderRadius().toFloat() else 0.0F
         )
      } catch (var4: java.lang.Throwable) {
         `$this$farRange_u24lambda_u245` = (BlastEffects)Result.constructor-impl(ResultKt.createFailure(var4))
      }

      return ((if (Result.isFailure-impl(`$this$farRange_u24lambda_u245`)) 0.0F else `$this$farRange_u24lambda_u245`) as java.lang.Number).floatValue()
   }

   private fun renderChunks(mc: Minecraft, level: ClientLevel, poseStack: PoseStack, cx: Double, cy: Double, cz: Double, time: Double, partial: Float) {
      val buffers: java.lang.Iterable = blasts
      var var10000: Boolean
      if (blasts is java.util.Collection && blasts.isEmpty()) {
         var10000 = true
      } else {
         label97: {
            for (Object element$iv : $this$none$iv) {
               if (!(rotation as BlastEffects.Blast).getChunks().isEmpty()) {
                  var10000 = false
                  break label97
               }
            }

            var10000 = true
         }
      }

      if (!var10000) {
         val var44: BufferSource = mc.renderBuffers().bufferSource()
         val var45: RenderType = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)
         val var46: VertexConsumer = var44.getBuffer(var45)
         val var47: Quaternionf = Quaternionf()
         val var48: Vector3f = Vector3f()
         val var49: Vector3f = Vector3f()
         val var50: java.util.Iterator = blasts.iterator()
         val var19: java.util.Iterator = var50

         while (var19.hasNext()) {
            val var51: Any = var19.next()
            val blast: BlastEffects.Blast = var51 as BlastEffects.Blast
            val var52: TextureAtlasSprite = (var51 as BlastEffects.Blast).getChunkSprite()
            if (var52 != null) {
               val sprite: TextureAtlasSprite = var52
               val var53: java.util.Iterator = blast.getChunks().iterator()
               val var22: java.util.Iterator = var53

               while (var22.hasNext()) {
                  val var54: Any = var22.next()
                  val chunk: BlastEffects.Chunk = var54 as BlastEffects.Chunk
                  val scale: Double = (var54 as BlastEffects.Chunk).scale(time)
                  if (!(scale <= 0.0)) {
                     val x: Double = chunk.getPx() + (chunk.getX() - chunk.getPx()) * partial
                     val y: Double = chunk.getPy() + (chunk.getY() - chunk.getPy()) * partial
                     val z: Double = chunk.getPz() + (chunk.getZ() - chunk.getPz()) * partial
                     var47.identity().rotateAxis((float)(chunk.getAngle() + chunk.getSpin() * partial.toDouble()), chunk.getAx(), chunk.getAy(), chunk.getAz())
                     val light: Int = LevelRenderer.getLightColor(level as BlockAndTintGetter, BlockPos.containing(x, y + 0.2, z))
                     val half: Float = (float)(chunk.getSize() * scale * 0.5)
                     poseStack.pushPose()
                     poseStack.translate(x - cx, y - cy, z - cz)
                     poseStack.mulPose(var47)
                     val pose: Pose = poseStack.last()

                     for (int face = 0; face < 6; face++) {
                        var49.set(CUBE_NORMALS[face][0], CUBE_NORMALS[face][1], CUBE_NORMALS[face][2])
                        val shade: Float = FACE_SHADE[face]

                        for (int v = 0; v < 4; v++) {
                           var48.set(CUBE_FACES[face][v][0] * half, CUBE_FACES[face][v][1] * half, CUBE_FACES[face][v][2] * half)
                           val var10001: Double = chunk.getU0()
                           var var10002: Double
                           switch (v) {
                              case 1:
                              case 2:
                                 var10002 = chunk.getUvSpan()
                                 break
                              default:
                                 var10002 = 0.0
                           }

                           var46.vertex(pose.pose(), var48.x, var48.y, var48.z)
                              .color(blast.getChunkRed() * shade, blast.getChunkGreen() * shade, blast.getChunkBlue() * shade, 1.0F)
                              .uv(sprite.getU((var10001 + var10002) * 16.0), sprite.getV((chunk.getV0() + (if (v >= 2) chunk.getUvSpan() else 0.0)) * 16.0))
                              .overlayCoords(OverlayTexture.NO_OVERLAY)
                              .uv2(light)
                              .normal(pose.normal(), var49.x, var49.y, var49.z)
                              .endVertex()
                        }
                     }

                     poseStack.popPose()
                  }
               }
            }
         }

         var44.endBatch(var45)
      }
   }

   private fun smoothstep(edge0: Double, edge1: Double, x: Double): Double {
      val t: Double = RangesKt.coerceIn((x - edge0) / (edge1 - edge0), 0.0, 1.0)
      return t * t * (3.0 - 2.0 * t)
   }

   private fun fireColor(temperature: Double, intensity: Double, out: DoubleArray) {
      val t: Double = RangesKt.coerceIn(temperature, 0.0, 2.0)
      if (t <= 1.0) {
         out[0] = 1.0
         out[1] = 0.95 - 0.42 * t
         out[2] = 0.75 - 0.62 * t
      } else {
         val k: Double = t - 1.0
         out[0] = 1.0 - 0.45 * (t - 1.0)
         out[1] = 0.53 - 0.41 * (t - 1.0)
         out[2] = 0.13 - 0.1 * k
      }

      out[0] *= intensity
      out[1] *= intensity
      out[2] *= intensity
   }

   @JvmStatic
   fun `onClientTick$lambda$0`(`$level`: ClientLevel, `$now`: Long, it: BlastEffects.Blast): Boolean {
      return !it.tick(`$level`, `$now`)
   }

   @JvmStatic
   fun `onClientTick$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `onClientTick$lambda$2`(`$now`: Long, it: BlastEffects.Shockwave): Boolean {
      return `$now` - it.getStart() > it.getDuration() + 1
   }

   @JvmStatic
   fun `onClientTick$lambda$3`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `drawQuads$lambda$4`(`$program`: ShaderInstance): ShaderInstance {
      return `$program`
   }

      public class Blast @JvmOverloads  public constructor(level: ClientLevel,
      x: Double,
      y: Double,
      z: Double,
      fireballRadius: Double,
      seed: Long,
      start: Long,
      quality: Double,
      contact: ClientTerrainImpact? = null
   ) {
      public final val x: Double
      public final val y: Double
      public final val z: Double
      public final val start: Long
      public final val kg: Double
      public final val radius: Double
      private final val scale: Double
      public final val mushroom: Boolean
      public final val groundY: Double
      public final val groundBurst: Boolean
      private final val groundState: BlockState?
      public final val chunkSprite: TextureAtlasSprite?

      public final var chunkRed: Float
         internal set

      public final var chunkGreen: Float
         internal set

      public final var chunkBlue: Float
         internal set

      private final val dustR: Double
      private final val dustG: Double
      private final val dustB: Double
      private final val light: Int
      private final val end: Double
      public final val fire: DoubleArray
      public final val smoke: DoubleArray
      private final val dust: DoubleArray
      private final val cap: DoubleArray
      private final val stem: DoubleArray
      public final val chunks: ArrayList<com.atsuishio.superbwarfare.client.particle.BlastEffects.Chunk>
      private final val ejecta: DoubleArray
      private final val color: DoubleArray

      init {
         var random: Random
         var var67: Double
         label165: {
            super()
            this.x = x
            this.y = y
            this.z = z
            this.start = start
            this.kg = BlastVisuals.chargeFromFireballRadius$default(fireballRadius, 0.0, 2, null)
            this.radius = BlastVisuals.visualRadius(fireballRadius)
            this.scale = BlastVisuals.scale(this.kg)
            this.mushroom = BlastVisuals.producesMushroom(this.kg)
            this.chunkRed = 1.0F
            this.chunkGreen = 1.0F
            this.chunkBlue = 1.0F
            this.end = this.start + BlastVisuals.totalTicks(this.kg)
            this.chunks = new ArrayList<>()
            this.color = new double[3]
            random = Random(seed)
            if (contact != null) {
               val var10000: BlockHitResult = contact.getHit()
               if (var10000 != null) {
                  val var66: Vec3 = var10000.getLocation()
                  if (var66 != null) {
                     var67 = var66.y
                     break label165
                  }
               }
            }

            var67 = java.lang.Double.NaN
         }

         var surface: Double = var67
         var state: BlockState = if (contact != null) contact.getState() else null
         if (state == null) {
            val lightAt: Int = (this.radius * 1.2 + 2.0).toInt()
            val mc: MutableBlockPos = MutableBlockPos()
            var nFire: Int = 0
            if (0 <= lightAt) {
               while (true) {
                  mc.set(this.x, this.y - nFire.toDouble() - 0.01, this.z)
                  val nSmoke: BlockState = level.getBlockState(mc as BlockPos)
                  val nDust: VoxelShape = nSmoke.getCollisionShape(level as BlockGetter, mc as BlockPos)
                  if (!nSmoke.isAir() && !nDust.isEmpty()) {
                     surface = mc.getY() + nDust.max(Axis.Y)
                     state = nSmoke
                     break
                  }

                  if (!nSmoke.getFluidState().isEmpty() || nFire == lightAt) {
                     break
                  }

                  nFire++
               }
            }
         }

         this.groundY = if (java.lang.Double.isNaN(surface)) this.y else surface
         this.groundBurst = !java.lang.Double.isNaN(surface) && this.y - surface <= Math.max(1.0, 0.6 * this.radius)
         this.groundState = if (this.groundBurst) state else null
         val var37: BlockPos = BlockPos.containing(this.x, this.y + 0.5, this.z)
         this.light = if (contact == null)
            LevelRenderer.getLightColor(level as BlockAndTintGetter, var37)
            else
            LevelRenderer.getLightColor(level as BlockAndTintGetter, contact.getState(), var37)
         val var38: Minecraft = Minecraft.getInstance()
         var var68: BlastEffects.Blast = this
         val var10001: TextureAtlasSprite
         if (this.groundState != null) {
            val var44: BlockState = this.groundState
            var10001 = var38.getBlockRenderer().getBlockModelShaper().getParticleIcon(var44)
            var68 = this
         } else {
            var10001 = null
         }

         var68.chunkSprite = var10001
         if (this.groundState != null) {
            label136: {
               if (contact != null) {
                  val var69: BlockHitResult = contact.getHit()
                  if (var69 != null) {
                     var70 = var69.getBlockPos()
                     if (var70 != null) {
                        break label136
                     }
                  }
               }

               var70 = BlockPos.containing(this.x, this.groundY - 0.5, this.z)
            }

            val var41: Int = var38.getBlockColors().getColor(this.groundState, level as BlockAndTintGetter, var70, 0)
            if (var41 != -1) {
               this.chunkRed = (var41 shr 16 and 255) / 255.0F
               this.chunkGreen = (var41 shr 8 and 255) / 255.0F
               this.chunkBlue = (var41 and 255) / 255.0F
            }

            val var45: Int = this.groundState.getMapColor(level as BlockGetter, var70).col
            val var49: Double = (var45 shr 16 and 255) / 255.0
            val o: Double = (var45 shr 8 and 255) / 255.0
            val oy: Double = (var45 and 255) / 255.0
            this.dustR = 0.55 * var49 + 0.24750000000000003
            this.dustG = 0.55 * o + 0.225
            this.dustB = 0.55 * oy + 0.2025
         } else {
            this.dustR = 0.5
            this.dustG = 0.47
            this.dustB = 0.43
         }

         val var40: Int = RangesKt.coerceAtLeast((int)(BlastVisuals.firePuffCount(this.radius).toDouble() * quality), 6)
         this.fire = new double[var40 * 8]

         for (int i = 0; i < nFire; i++) {
            val var46: Int = var42 * 8
            val var50: Triple = this.ballPoint(random, this.groundBurst)
            val ix: Double = (var50.component1() as java.lang.Number).doubleValue()
            val o: Double = (var50.component2() as java.lang.Number).doubleValue()
            val oz: Double = (var50.component3() as java.lang.Number).doubleValue()
            val reach: Double = 0.25 + 0.75 * Math.cbrt(random.nextDouble())
            this.fire[var46] = ix * reach
            this.fire[var46 + 1] = o * reach
            this.fire[var46 + 2] = oz * reach
            this.fire[var46 + 3] = 0.42 + 0.28 * random.nextDouble()
            this.fire[var46 + 4] = random.nextDouble() * 0.35 * BlastVisuals.expansionTicks(this.kg)
            this.fire[var46 + 5] = random.nextDouble() * 2 * Math.PI
            this.fire[var46 + 6] = (random.nextDouble() - 0.5) * 0.08
            this.fire[var46 + 7] = random.nextInt(8)
         }

         val var43: Int = RangesKt.coerceAtLeast((int)(BlastVisuals.smokePuffCount(this.radius).toDouble() * quality), 6)
         this.smoke = new double[var43 * 8]

         for (int i = 0; i < nSmoke; i++) {
            val var51: Int = var47 * 8
            val var55: Triple = this.ballPoint(random, this.groundBurst)
            val var60: Double = (var55.component1() as java.lang.Number).doubleValue()
            val var65: Double = (var55.component2() as java.lang.Number).doubleValue()
            val oz: Double = (var55.component3() as java.lang.Number).doubleValue()
            val reach: Double = 0.55 * Math.cbrt(random.nextDouble())
            this.smoke[var51] = var60 * reach
            this.smoke[var51 + 1] = Math.abs(var65) * reach * (if (this.groundBurst) 1.0 else 0.8)
            this.smoke[var51 + 2] = oz * reach
            this.smoke[var51 + 3] = 0.5 + 0.35 * random.nextDouble()
            this.smoke[var51 + 4] = BlastVisuals.expansionTicks(this.kg) + random.nextDouble() * BlastVisuals.fireHoldTicks(this.kg) * 1.5
            this.smoke[var51 + 5] = random.nextDouble() * 2 * Math.PI
            this.smoke[var51 + 6] = 0.7 + 0.6 * random.nextDouble()
            this.smoke[var51 + 7] = random.nextInt(6)
         }

         val var48: Int = if (this.groundBurst) RangesKt.coerceAtLeast((int)(BlastVisuals.dustPuffCount(this.radius).toDouble() * quality), 6) else 0
         this.dust = new double[var48 * 4]

         for (int i = 0; i < nDust; i++) {
            val var56: Int = var52 * 4
            this.dust[var52 * 4] = (Math.PI * 2) * (var52 + random.nextDouble() * 0.6) / var48
            this.dust[var56 + 1] = 0.8 + 0.5 * random.nextDouble()
            this.dust[var56 + 2] = random.nextDouble() * 2 * Math.PI
            this.dust[var56 + 3] = random.nextInt(6)
         }

         if (this.mushroom) {
            val var53: Int = RangesKt.coerceAtLeast((int)(Math.min(120.0, 40.0 + 3.0 * this.scale) * quality), 24)
            this.cap = new double[var53 * 5]

            for (int i = 0; i < nCap; i++) {
               val var61: Int = var57 * 5
               this.cap[var57 * 5] = (Math.PI * 2) * random.nextDouble()
               this.cap[var61 + 1] = (Math.PI * 2) * random.nextDouble()
               this.cap[var61 + 2] = if (var57 % 5 == 0) 0.45 else 1.0
               this.cap[var61 + 3] = random.nextDouble() * 2 * Math.PI
               this.cap[var61 + 4] = random.nextInt(6)
            }

            val var58: Int = RangesKt.coerceAtLeast((int)(Math.min(70.0, 20.0 + 2.0 * this.scale) * quality), 12)
            this.stem = new double[var58 * 4]

            for (int i = 0; i < nStem; i++) {
               val var64: Int = var62 * 4
               this.stem[var62 * 4] = (var62 + random.nextDouble()) / var58
               this.stem[var64 + 1] = (Math.PI * 2) * random.nextDouble()
               this.stem[var64 + 2] = random.nextDouble() * 2 * Math.PI
               this.stem[var64 + 3] = random.nextInt(6)
            }
         } else {
            this.cap = new double[0]
            this.stem = new double[0]
         }

         val var54: Int = if (this.groundState != null)
            RangesKt.coerceIn((int)(BlastVisuals.chunkCount(this.kg).toDouble() / 3.0 * Math.max(0.5, quality)), 5, 16)
            else
            0
         this.ejecta = new double[var54 * 6]

         for (int i = 0; i < nEjecta; i++) {
            val var63: Int = var59 * 6
            this.ejecta[var59 * 6] = (Math.PI * 2) * (var59 + random.nextDouble() * 0.7) / var54
            this.ejecta[var63 + 1] = Math.toRadians(55.0 + 30.0 * random.nextDouble())
            this.ejecta[var63 + 2] = BlastVisuals.chunkSpeed(this.kg) / 20.0 * (0.6 + 0.6 * random.nextDouble())
            this.ejecta[var63 + 3] = this.radius * (0.18 + 0.14 * random.nextDouble())
            this.ejecta[var63 + 4] = random.nextDouble() * 2 * Math.PI
            this.ejecta[var63 + 5] = random.nextInt(6)
         }
      }

      private fun ballPoint(random: Random, upper: Boolean): Triple<Double, Double, Double> {
         val px: Double
         val py: Double
         val pz: Double
         do {
            px = random.nextDouble() * 2 - 1
            py = random.nextDouble() * 2 - 1
            pz = random.nextDouble() * 2 - 1
            val d: Double = px * px + py * py + pz * pz
         } while (px * px + py * py + pz * pz > 1.0 || px * px + py * py + pz * pz < 1.0E-6)

         val n: Double = Math.sqrt(px * px + py * py + pz * pz)
         return Triple(px / n, if (upper) Math.abs(py) / n else py / n, pz / n)
      }

      public fun tick(level: ClientLevel, now: Long): Boolean {
         val cursor: MutableBlockPos = MutableBlockPos()
         var var10000: java.util.Iterator = this.chunks.iterator()
         val var5: java.util.Iterator = var10000

         while (var5.hasNext()) {
            var10000 = (java.util.Iterator)var5.next()
            val chunk: BlastEffects.Chunk = var10000 as BlastEffects.Chunk
            (var10000 as BlastEffects.Chunk).setPx((var10000 as BlastEffects.Chunk).getX())
            chunk.setPy(chunk.getY())
            chunk.setPz(chunk.getZ())
            if (chunk.getLandedAt() >= 0.0) {
               chunk.setSpin(0.0)
            } else {
               chunk.setAngle(chunk.getAngle() + chunk.getSpin())
               chunk.setVy(chunk.getVy() - 0.04)
               chunk.setVx(chunk.getVx() * 0.985)
               chunk.setVy(chunk.getVy() * 0.985)
               chunk.setVz(chunk.getVz() * 0.985)
               val nx: Double = chunk.getX() + chunk.getVx()
               val ny: Double = chunk.getY() + chunk.getVy()
               val nz: Double = chunk.getZ() + chunk.getVz()
               cursor.set(nx, ny - chunk.getSize() * 0.4, nz)
               val shape: VoxelShape = level.getBlockState(cursor as BlockPos).getCollisionShape(level as BlockGetter, cursor as BlockPos)
               if (chunk.getVy() < 0.0 && !shape.isEmpty()) {
                  chunk.setX(nx)
                  chunk.setZ(nz)
                  chunk.setY(cursor.getY().toDouble() + shape.max(Axis.Y) + chunk.getSize() * 0.4)
                  chunk.setLandedAt(now.toDouble())
               } else if (now - this.start > 200L) {
                  chunk.setLandedAt(now.toDouble())
               } else {
                  chunk.setX(nx)
                  chunk.setY(ny)
                  chunk.setZ(nz)
               }
            }
         }

         return now <= this.end
      }

      public fun emit(
         out: com.atsuishio.superbwarfare.client.particle.BlastEffects.QuadList,
         sprites: com.atsuishio.superbwarfare.client.particle.BlastEffects.Sprites,
         level: ClientLevel,
         time: Double,
         cx: Double,
         cy: Double,
         cz: Double
      ) {
         val age: Double = time - this.start
         if (!(time - this.start < 0.0)) {
            val ox: Double = this.x - cx
            val oy: Double = this.y - cy
            val oz: Double = this.z - cz
            val expansion: Double = BlastVisuals.expansionTicks(this.kg)
            val hold: Double = BlastVisuals.fireHoldTicks(this.kg)
            val fade: Double = BlastVisuals.fireFadeTicks(this.kg)
            val flash: Double = BlastVisuals.flashTicks(this.kg)
            val fireRadius: Double = this.radius
            if (age < flash) {
               out.add(
                  ox,
                  oy + 0.1 * this.radius,
                  oz,
                  this.radius * 2.4 * (0.7 + 0.3 * (1.0 - age / flash)),
                  0.0,
                  1.6 * (1.0 - age / flash),
                  1.45 * (1.0 - age / flash),
                  1.1 * (1.0 - age / flash),
                  0.0,
                  sprites.getFlash(),
                  15728880
               )
            }

            if (age < expansion + hold + fade + 2) {
               val smokeLife: Double = RangesKt.coerceIn((age - expansion - hold) / fade, 0.0, 1.0)
               val t: Double = if (age < expansion + hold) 1.0 else Math.pow(1.0 - smokeLife, 1.3)
               val life: Double = if (age < expansion)
                  0.35 * age / expansion
                  else
                  (if (age < expansion + hold) 0.35 + 0.65 * (age - expansion) / hold else 1.0 + smokeLife)
               val rise: Double = if (age > expansion) 0.05 * this.radius * (age - expansion) / 20.0 * (1.0 + this.scale * 0.1) else 0.0
               val fadeOut: Int = this.fire.length / 8

               for (int i = 0; i < count; i++) {
                  val fadeIn: Int = vh * 8
                  val ix: Double = BlastVisuals.expansionAt(age - this.fire[vh * 8 + 4], this.kg)
                  if (!(ix <= 0.0)) {
                     val reach: Double = 0.35 + 0.65 * ix
                     val px: Double = ox + this.fire[fadeIn] * fireRadius * ix
                     val pz: Double = oy + this.fire[fadeIn + 1] * fireRadius * ix + rise * (0.6 + 0.4 * this.fire[fadeIn + 1])
                     val py: Double = oz + this.fire[fadeIn + 2] * fireRadius * ix
                     val half: Double = this.fire[fadeIn + 3] * fireRadius * reach * (1.0 + 0.3 * smokeLife)
                     BlastEffects.access$fireColor(
                        BlastEffects.INSTANCE, life + 0.25 * (1.0 - Math.abs(this.fire[fadeIn + 1])) * smokeLife, 1.15 * t, this.color
                     )
                     val baseY: Double = 0.35 * t * (1.0 - smokeLife)
                     val stemTop: Int = (this.fire[fadeIn + 7] + smokeLife * 3).toInt() % 8
                     out.add(
                        px,
                        pz,
                        py,
                        half,
                        this.fire[fadeIn + 5] + this.fire[fadeIn + 6] * age,
                        this.color[0],
                        this.color[1],
                        this.color[2],
                        baseY,
                        sprites.getFire()[stemTop],
                        15728880
                     )
                  }
               }
            }

            val var80: Double = BlastVisuals.smokeTicks(this.kg)
            val ix: BlastEffects.Blast = this
            val v: Int = this.smoke.length / 8

            for (int ixx = 0; ixx < count; ixx++) {
               val vy: Int = ixx * 8
               val var94: Double = age - ix.smoke[ixx * 8 + 4]
               if (!(age - ix.smoke[ixx * 8 + 4] <= 0.0) && !(age - ix.smoke[ixx * 8 + 4] >= var80)) {
                  val var98: Double = var94 / var80
                  val minor: Double = 0.6
                     * BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 12.0, var94)
                     * (1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.35, 1.0, var94 / var80))
                  if (!(minor <= 0.01)) {
                     val roll: Double = var94 / 20.0
                     val glow: Double = (0.35 + 0.06 * ix.radius) * ix.smoke[vy + 6]
                     val count: Double = 1.0 + 0.35 * (1.0 - Math.exp(-roll / 3.0))
                     out.add(
                        ox + ix.smoke[vy] * ix.radius * count,
                        oy + ix.smoke[vy + 1] * ix.radius + glow * roll * (1.0 - 0.4 * var98),
                        oz + ix.smoke[vy + 2] * ix.radius * count,
                        ix.smoke[vy + 3] * ix.radius * (0.9 + 0.9 * (1.0 - Math.exp(-roll / 4.0))),
                        ix.smoke[vy + 5] + 0.02 * roll,
                        (0.52 + 0.14 * var98) * minor,
                        (0.52 + 0.14 * var98) * 0.95 * minor,
                        (0.52 + 0.14 * var98) * 0.9 * minor,
                        minor,
                        sprites.getSmoke()[ix.smoke.toInt()[vy + 7]],
                        ix.light
                     )
                  }
               }
            }

            if (this.ejecta.length != 0) {
               val countx: Int = this.ejecta.length / 6

               for (int ixxx = 0; ixxx < countx; ixxx++) {
                  val var86: Int = ixxx * 6
                  val var89: Double = this.ejecta[ixxx * 6 + 2]
                  val var93: Double = this.ejecta[ixxx * 6 + 2] * Math.sin(this.ejecta[ixxx * 6 + 1])
                  val var97: Double = var89 * Math.cos(this.ejecta[var86 + 1])
                  val var101: Double = 2.0 * var93 / 0.04
                  val var105: Double = RangesKt.coerceAtMost(age, 2.0 * var93 / 0.04 * 1.15)
                  if (!(age > var101 * 1.6)) {
                     val var108: Double = RangesKt.coerceAtLeast(var93 * var105 - 0.02 * var105 * var105, 0.0)
                     val var111: Double = ox + Math.cos(this.ejecta[var86]) * (var97 * var105 + this.radius * 0.2)
                     val var114: Double = oz + Math.sin(this.ejecta[var86]) * (var97 * var105 + this.radius * 0.2)
                     val var117: Double = this.groundY - cy + var108 + this.ejecta[var86 + 3] * 0.5
                     val var120: Double = RangesKt.coerceIn(age / (var101 * 1.6), 0.0, 1.0)
                     val var122: Double = 0.7
                        * BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 0.05, var120)
                        * (1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.55, 1.0, var120))
                     out.add(
                        var111,
                        var117,
                        var114,
                        this.ejecta[var86 + 3] * (0.6 + 0.8 * var120),
                        this.ejecta[var86 + 4],
                        this.dustR * 0.8 * var122,
                        this.dustG * 0.8 * var122,
                        this.dustB * 0.8 * var122,
                        var122,
                        sprites.getSmoke()[this.ejecta.toInt()[var86 + 5]],
                        this.light
                     )
                  }
               }
            }

            if (this.dust.length != 0) {
               val var82: Double = BlastVisuals.dustTicks(this.kg)
               if (age < var82) {
                  val var91: Double = 1.0 - Math.pow(1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 0.35, age / var82), 2.0)
                  val var95: Double = 0.55
                     * BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 0.04, age / var82)
                     * (1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.45, 1.0, age / var82))
                  val countx: Int = this.dust.length / 4

                  for (int ixxxx = 0; ixxxx < countx; ixxxx++) {
                     val var106: Double = this.radius * (0.6 + 1.8 * var91) * this.dust[ixxxx * 4 + 1]
                     out.add(
                        ox + Math.cos(this.dust[ixxxx * 4]) * var106,
                        this.groundY - cy + this.radius * 0.25 * (0.6 + var91),
                        oz + Math.sin(this.dust[ixxxx * 4]) * var106,
                        this.radius * (0.35 + 0.5 * var91),
                        this.dust[ixxxx * 4 + 2],
                        this.dustR * var95,
                        this.dustG * var95,
                        this.dustB * var95,
                        var95,
                        sprites.getSmoke()[this.dust.toInt()[ixxxx * 4 + 3]],
                        this.light
                     )
                  }
               }
            }

            if (this.mushroom && age > expansion) {
               val var83: Double = age - expansion
               val var88: Double = BlastVisuals.mushroomTicks(this.kg)
               if (var83 < var88) {
                  val var92: Double = BlastVisuals.mushroomRiseAt(var83, this.kg)
                  val var96: Double = 1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.65, 1.0, var83 / var88)
                  val var100: Double = BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 6.0, var83)
                  val var104: Double = this.radius * (0.6 + 5.0 * var92)
                  val var107: Double = this.radius * (0.8 + 0.8 * var92)
                  val var110: Double = this.radius * 0.55 * (1.0 + 0.45 * var92)
                  val var113: Double = var83 / 20.0 * 0.6
                  val var116: Double = 1.0 - BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 40.0 + 2.0 * this.scale, var83)
                  val countx: Int = this.cap.length / 5
                  val var121: Double = this.groundY - cy

                  for (int ixxxx = 0; ixxxx < countx; ixxxx++) {
                     val var125: Int = ixxxx * 5
                     val var126: Double = this.cap[ixxxx * 5]
                     val o: Double = this.cap[ixxxx * 5 + 1] + var113
                     val ring: Double = var107 * this.cap[var125 + 2] + var110 * Math.cos(this.cap[var125 + 1] + var113)
                     val px: Double = ox + Math.cos(var126) * ring
                     val pz: Double = oz + Math.sin(var126) * ring
                     val py: Double = var121 + var104 + var110 * Math.sin(o)
                     val half: Double = var110 * (0.8 + 0.25 * this.cap[var125 + 2])
                     val top: Double = 0.5 + 0.5 * Math.sin(o)
                     val alpha: Double = 0.8 * var100 * var96
                     val grey: Double = (0.42 + 0.18 * top) * (0.8 * var100 * var96)
                     BlastEffects.access$fireColor(BlastEffects.INSTANCE, 1.0 + (1.0 - var116), var116 * 0.9, this.color)
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        this.cap[var125 + 3] + 0.01 * var83,
                        grey + this.color[0] * 0.6,
                        grey * 0.93 + this.color[1] * 0.6,
                        grey * 0.86 + this.color[2] * 0.6,
                        alpha,
                        sprites.getSmoke()[this.cap.toInt()[var125 + 4]],
                        this.light
                     )
                  }

                  val var124: Double = var104 - var110 * 0.4
                  val var127: Int = this.stem.length / 4

                  for (int ixxxx = 0; ixxxx < stemCount; ixxxx++) {
                     val var129: Int = ixxxx * 4
                     val var130: Double = this.stem[ixxxx * 4]
                     val var131: Double = var124 * this.stem[ixxxx * 4] * RangesKt.coerceAtLeast(var92, 0.15)
                     val width: Double = this.radius * (0.3 + 0.4 * (1.0 - var130) * (1.0 - var130))
                     val a: Double = this.stem[var129 + 1] + var83 / 20.0 * 0.25
                     val px: Double = ox + Math.cos(this.stem[var129 + 1] + var83 / 20.0 * 0.25) * width * 0.6
                     val pz: Double = oz + Math.sin(a) * width * 0.6
                     val alpha: Double = 0.7 * var100 * var96 * BlastEffects.access$smoothstep(BlastEffects.INSTANCE, 0.0, 0.08, var130 + 0.05)
                     out.add(
                        px,
                        var121 + var131,
                        pz,
                        width,
                        this.stem[var129 + 2],
                        this.dustR * (alpha * (0.85 + 0.15 * var130)) * 0.75,
                        this.dustG * (alpha * (0.85 + 0.15 * var130)) * 0.75,
                        this.dustB * (alpha * (0.85 + 0.15 * var130)) * 0.75,
                        alpha,
                        sprites.getSmoke()[this.stem.toInt()[var129 + 3]],
                        this.light
                     )
                  }
               }
            }
         }
      }

      @JvmOverloads
      fun Blast(level: ClientLevel, x: Double, y: Double, z: Double, fireballRadius: Double, seed: Long, start: Long, quality: Double) {
         this(level, x, y, z, fireballRadius, seed, start, quality, null, 256, null)
      }
   }

   public class Chunk(x: Double,
      y: Double,
      z: Double,
      vx: Double,
      vy: Double,
      vz: Double,
      size: Double,
      ax: Float,
      ay: Float,
      az: Float,
      spin: Double,
      u0: Double,
      v0: Double,
      uvSpan: Double
   ) {
      public final var x: Double
         internal set

      public final var y: Double
         internal set

      public final var z: Double
         internal set

      public final var vx: Double
         internal set

      public final var vy: Double
         internal set

      public final var vz: Double
         internal set

      public final val size: Double
      public final val ax: Float
      public final val ay: Float
      public final val az: Float

      public final var spin: Double
         internal set

      public final val u0: Double
      public final val v0: Double
      public final val uvSpan: Double

      public final var px: Double
         internal set

      public final var py: Double
         internal set

      public final var pz: Double
         internal set

      public final var angle: Double
         internal set

      public final var landedAt: Double
         internal set

      public final var restTicks: Double
         internal set

      init {
         this.x = x
         this.y = y
         this.z = z
         this.vx = vx
         this.vy = vy
         this.vz = vz
         this.size = size
         this.ax = ax
         this.ay = ay
         this.az = az
         this.spin = spin
         this.u0 = u0
         this.v0 = v0
         this.uvSpan = uvSpan
         this.px = this.x
         this.py = this.y
         this.pz = this.z
         this.landedAt = -1.0
         this.restTicks = 60.0
      }

      public fun scale(time: Double): Double {
         if (this.landedAt < 0.0) {
            return 1.0
         } else {
            return if (time - this.landedAt < this.restTicks) 1.0 else RangesKt.coerceIn(1.0 - (time - this.landedAt - this.restTicks) / 20.0, 0.0, 1.0)
         }
      }
   }

   public class QuadList(capacity: Int) {
      private final val capacity: Int
      private final val data: DoubleArray
      private final val lights: IntArray
      private final var order: IntArray
      private final val depth: DoubleArray

      public final var size: Int
         private set

      public final var puffs: Set<TextureAtlasSprite>
         internal final set(value) {
            this.puffs = value
            this.lastSprite = null
         }


      private final var lastSprite: TextureAtlasSprite?
      private final var lastPuff: Boolean
      private final var keys: LongArray

      init {
         this.capacity = capacity
         this.data = new double[this.capacity * 13]
         this.lights = new int[this.capacity]
         this.order = new int[this.capacity]
         this.depth = new double[this.capacity]
         this.puffs = SetsKt.emptySet()
         this.keys = new long[0]
      }

      public fun clear() {
         this.size = 0
         this.lastSprite = null
      }

      public fun add(
         x: Double,
         y: Double,
         z: Double,
         half: Double,
         roll: Double,
         r: Double,
         g: Double,
         b: Double,
         cover: Double,
         sprite: TextureAtlasSprite,
         light: Int
      ) {
         if (this.size < this.capacity && !(half <= 0.0)) {
            val a: Double = RangesKt.coerceIn(cover, 0.0, 1.0)
            if (!(r + g + b + a < 0.004)) {
               val o: Int = this.size * 13
               this.data[this.size * 13] = x
               this.data[o + 1] = y
               this.data[o + 2] = z
               this.data[o + 4] = roll
               if (sprite != this.lastSprite) {
                  this.lastSprite = sprite
                  this.lastPuff = this.puffs.contains(sprite)
               }

               this.data[o + 3] = if (this.lastPuff) half * 1.35 else half
               this.data[o + 5] = Math.max(0.0, r)
               this.data[o + 6] = Math.max(0.0, g)
               this.data[o + 7] = Math.max(0.0, b)
               this.data[o + 8] = a
               this.data[o + 9] = sprite.getU0()
               this.data[o + 10] = sprite.getU1()
               this.data[o + 11] = sprite.getV0()
               this.data[o + 12] = sprite.getV1()
               this.depth[this.size] = x * x + y * y + z * z
               this.lights[this.size] = light
               val var24: Int = this.size++
            }
         }
      }

      public fun sortBackToFront() {
         if (this.order.length < this.size) {
            this.order = new int[this.capacity]
         }

         if (this.keys.length < this.size) {
            this.keys = new long[this.capacity]
         }

         var i: Int = 0

         for (int var2 = this.size; i < var2; i++) {
            this.keys[i] = 2147483647L - (java.lang.Float.floatToRawIntBits(this.depth.toFloat()[i]) and 2147483647L) shl 32 or i
         }

         Arrays.sort(this.keys, 0, this.size)
         i = 0

         for (int var6 = this.size; i < var6; i++) {
            this.order[i] = (this.keys[i] and 4294967295L).toInt()
         }
      }

      public fun write(builder: BufferBuilder, lx: Double, ly: Double, lz: Double, ux: Double, uy: Double, uz: Double) {
         var i: Int = 0

         for (int var15 = this.size; i < var15; i++) {
            val q: Int = this.order[i]
            val o: Int = this.order[i] * 13
            val x: Double = this.data[this.order[i] * 13]
            val y: Double = this.data[this.order[i] * 13 + 1]
            val z: Double = this.data[o + 2]
            val h: Double = this.data[o + 3]
            val c: Double = Math.cos(this.data[o + 4]) * h
            val s: Double = Math.sin(this.data[o + 4]) * h
            val ax: Double = lx * c + ux * s
            val ay: Double = ly * c + uy * s
            val az: Double = lz * c + uz * s
            val bx: Double = ux * c - lx * s
            val by: Double = uy * c - ly * s
            val bz: Double = uz * c - lz * s
            val r: Float = RangesKt.coerceAtMost(this.data.toFloat()[o + 5], 4.0F)
            val g: Float = RangesKt.coerceAtMost(this.data.toFloat()[o + 6], 4.0F)
            val bl: Float = RangesKt.coerceAtMost(this.data.toFloat()[o + 7], 4.0F)
            val a: Float = this.data.toFloat()[o + 8]
            val u0: Float = this.data.toFloat()[o + 9]
            val u1: Float = this.data.toFloat()[o + 10]
            val v0: Float = this.data.toFloat()[o + 11]
            val v1: Float = this.data.toFloat()[o + 12]
            val light: Int = this.lights[q]
            builder.vertex(x - ax - bx, y - ay - by, z - az - bz)
               .uv(u1, v1)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex()
            builder.vertex(x - ax + bx, y - ay + by, z - az + bz)
               .uv(u1, v0)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex()
            builder.vertex(x + ax + bx, y + ay + by, z + az + bz)
               .uv(u0, v0)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex()
            builder.vertex(x + ax - bx, y + ay - by, z + az - bz)
               .uv(u0, v1)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex()
         }
      }

      public companion object {
         private const val STRIDE: Int
      }
   }

   public class Shockwave(x: Double, y: Double, z: Double, from: Double, to: Double, duration: Int, start: Long, seed: Long) {
      public final val x: Double
      public final val y: Double
      public final val z: Double
      public final val from: Double
      public final val to: Double
      public final val duration: Int
      public final val start: Long
      private final val phase: Double

      init {
         this.x = x
         this.y = y
         this.z = z
         this.from = from
         this.to = to
         this.duration = duration
         this.start = start
         this.phase = Random(seed).nextDouble() * 2 * Math.PI
      }

      public fun emit(
         out: com.atsuishio.superbwarfare.client.particle.BlastEffects.QuadList,
         sprites: com.atsuishio.superbwarfare.client.particle.BlastEffects.Sprites,
         time: Double,
         cx: Double,
         cy: Double,
         cz: Double
      ) {
         val age: Double = time - this.start
         if (!(time - this.start < 0.0) && !(time - this.start > this.duration)) {
            val p: Double = age / this.duration
            val r: Double = BlastModel.shockwaveRadiusAt(age / this.duration.toDouble(), this.from, this.to)
            val alpha: Double = 0.22 * Math.pow(1.0 - p, 1.4)
            val segments: Int = 40

            for (int ring = 0; ring < 5; ring++) {
               val elevation: Double = dustAlpha * (Math.PI / 2) / 5.0
               val a: Double = r * Math.cos(dustAlpha.toDouble() * (Math.PI / 2) / 5.0)
               val yy: Double = r * Math.sin(dustAlpha.toDouble() * (Math.PI / 2) / 5.0)
               val n: Int = Math.max(6, (int)(segments.toDouble() * Math.cos(elevation)))

               for (int i = 0; i < n; i++) {
                  val ax: Double = this.phase + (Math.PI * 2) * i / n
                  out.add(
                     this.x - cx + Math.cos(this.phase + (Math.PI * 2) * i.toDouble() / n.toDouble()) * a,
                     this.y - cy + yy,
                     this.z - cz + Math.sin(ax) * a,
                     r * 0.22,
                     ax,
                     0.8 * alpha,
                     0.8 * alpha,
                     0.82 * alpha,
                     alpha * 0.9,
                     sprites.getSmoke()[i % sprites.getSmoke().length],
                     15728880
                  )
               }
            }

            val var31: Double = 0.45 * Math.pow(1.0 - p, 1.2)

            for (int i = 0; i < segments; i++) {
               val var32: Double = this.phase + (Math.PI * 2) * (i + 0.5) / segments
               out.add(
                  this.x - cx + Math.cos(this.phase + (Math.PI * 2) * (i.toDouble() + 0.5) / segments.toDouble()) * r,
                  this.y - cy + r * 0.04,
                  this.z - cz + Math.sin(var32) * r,
                  r * 0.12,
                  var32,
                  0.45 * var31,
                  0.41 * var31,
                  0.37 * var31,
                  var31,
                  sprites.getSmoke()[i % sprites.getSmoke().length],
                  15728880
               )
            }
         }
      }
   }

      public class Sprites(vararg fire: Any, vararg smoke: Any, flash: TextureAtlasSprite, ring: TextureAtlasSprite) {
      public final val fire: Array<TextureAtlasSprite>
      public final val smoke: Array<TextureAtlasSprite>
      public final val flash: TextureAtlasSprite
      public final val ring: TextureAtlasSprite
      public final val puffs: Set<TextureAtlasSprite>

      init {
         this.fire = fire
         this.smoke = smoke
         this.flash = flash
         this.ring = ring
         val var5: java.util.Set = Collections.newSetFromMap(IdentityHashMap())
         CollectionsKt.addAll(var5, this.fire)
         CollectionsKt.addAll(var5, this.smoke)
         this.puffs = var5
      }
   }
}
