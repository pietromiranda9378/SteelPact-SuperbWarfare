package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.network.message.receive.RicochetTracerMessage
import com.atsuishio.superbwarfare.resource.BedrockModelLoader
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object RicochetTracers {
   public const val LIFE_TICKS: Int = 40
   private const val MAX_TRACERS: Int = 256
   private final val tracers: ArrayList<com.atsuishio.superbwarfare.client.renderer.RicochetTracers.Tracer> = ArrayList()
   private final var world: Any?
   private final val TEXTURE: ResourceLocation = Mod.Companion.loc("textures/bedrock/projectile/projectile.png")

   private final val RENDER_TYPE: RenderType by LazyKt.lazy(RicochetTracers::RENDER_TYPE_delegate$lambda$0)
      private final get() {
         val var10000: Any = RENDER_TYPE$delegate.getValue()
         return var10000 as RenderType
      }


   @JvmStatic
   public fun spawn(message: RicochetTracerMessage) {
      tracers.clear()
   }

   @JvmStatic
   public fun count(): Int {
      return tracers.size()
   }

   private fun syncWorld() {
      val level: ClientLevel = Minecraft.getInstance().level
      if (world != level) {
         tracers.clear()
         world = level
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         this.syncWorld()
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            if (!mc.isPaused() && !tracers.isEmpty()) {
               var var10000: java.util.Iterator = tracers.iterator()
               val var4: java.util.Iterator = var10000

               while (var4.hasNext()) {
                  var10000 = (java.util.Iterator)var4.next()
                  val t: RicochetTracers.Tracer = var10000 as RicochetTracers.Tracer
                  (var10000 as RicochetTracers.Tracer).setPrevious((var10000 as RicochetTracers.Tracer).getPosition())
                  val next: Vec3 = t.getPosition().add(t.getVelocity())
                  val hit: BlockHitResult = level.clip(ClipContext(t.getPosition(), next, Block.COLLIDER, Fluid.NONE, mc.player as Entity))
                  if (hit.getType() != Type.MISS) {
                     t.setPosition(hit.getLocation())
                     t.setDead(true)
                  } else {
                     t.setPosition(next)
                  }

                  t.setVelocity(t.getVelocity().add(0.0, -t.getGravity(), 0.0))
                  t.setAge(t.getAge() + 1)
               }

               tracers.removeIf(RicochetTracers::tick$lambda$2)
            }
         }
      }
   }

   @SubscribeEvent
   public fun render(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES && !tracers.isEmpty()) {
         var var10000: BedrockModel = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getPROJECTILE_MODEL())
         if (var10000 != null) {
            run label59@{
               val model: BedrockModel = var10000
               val mc: Minecraft = Minecraft.getInstance()
               val camera: Vec3 = event.getCamera().getPosition()
               val buffers: BufferSource = mc.renderBuffers().bufferSource()
               val pose: PoseStack = event.getPoseStack()
               val consumer: VertexConsumer = buffers.getBuffer(this.getRENDER_TYPE())
               val var16: java.util.Iterator = tracers.iterator()
               val var8: java.util.Iterator = var16

               while (var8.hasNext()) {
                  var10000 = (BedrockModel)var8.next()
                  val t: RicochetTracers.Tracer = var10000 as RicochetTracers.Tracer
                  val position: Vec3 = (var10000 as RicochetTracers.Tracer)
                     .getPrevious()
                     .lerp((var10000 as RicochetTracers.Tracer).getPosition(), event.getPartialTick().toDouble())
                  if (!(position.distanceToSqr(camera) > 262144.0) && event.getFrustum().isVisible(AABB(position, position).inflate(2.0))) {
                     val speed: Double = t.getVelocity().length()
                     if (!(speed < 1.0E-4)) {
                        pose.pushPose()

                        try {
                           pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z)
                           pose.mulPose(Axis.YP.rotationDegrees(VehicleVecUtils.getYRotFromVector.toFloat()(t.getVelocity())))
                           pose.mulPose(Axis.XP.rotationDegrees(-(VehicleVecUtils.getXRotFromVector.toFloat()(t.getVelocity()))))
                           pose.scale(t.getWidth(), t.getWidth(), (0.7 * speed).toFloat())
                           model.renderToBuffer(pose, consumer, 15728880, OverlayTexture.NO_OVERLAY, t.getRed(), t.getGreen(), t.getBlue(), 1.0F)
                        } catch (var14: java.lang.Throwable) {
                           pose.popPose()
                        }

                        pose.popPose()
                     }
                  }
               }

               buffers.endBatch(this.getRENDER_TYPE())
            }
         }
      }
   }

   @JvmStatic
   fun `RENDER_TYPE_delegate$lambda$0`(): RenderType {
      return RenderType.energySwirl(TEXTURE, 15.0F, 15.0F)
   }

   @JvmStatic
   fun `tick$lambda$1`(`$level`: ClientLevel, it: RicochetTracers.Tracer): Boolean {
      return it.getDead() && it.getAge() > 1 || it.getAge() >= 40 || it.getPosition().y < `$level`.getMinBuildHeight() - 32
   }

   @JvmStatic
   fun `tick$lambda$2`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private class Tracer(position: Vec3, velocity: Vec3, red: Float, green: Float, blue: Float, width: Float, gravity: Double) {
      public final var position: Vec3
         internal set

      public final var velocity: Vec3
         internal set

      public final val red: Float
      public final val green: Float
      public final val blue: Float
      public final val width: Float
      public final val gravity: Double

      public final var previous: Vec3
         internal set

      public final var age: Int
         internal set

      public final var dead: Boolean
         internal set

      init {
         this.position = position
         this.velocity = velocity
         this.red = red
         this.green = green
         this.blue = blue
         this.width = width
         this.gravity = gravity
         this.previous = this.position
      }
   }
}
