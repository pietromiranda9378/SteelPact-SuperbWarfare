package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics
import com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface
import com.mojang.blaze3d.vertex.PoseStack
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function2
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockAndTintGetter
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
import org.joml.Quaternionf
import org.joml.Quaternionfc

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object JettisonedParts {
   private const val MAX_PARTS: Int = 48
   private final val parts: ArrayList<com.atsuishio.superbwarfare.client.renderer.JettisonedParts.Part> = ArrayList()
   private final var world: Any?
   private final val surface: Surface = JettisonedParts::surface$lambda$1

   @JvmStatic
   public fun spawn(
      position: Vec3,
      velocity: Vec3,
      orientation: Quaternionf,
      spin: Vec3,
      halfExtents: Vec3,
      lifeTicks: Int,
      visual: com.atsuishio.superbwarfare.client.renderer.JettisonedParts.Visual
   ) {
      if (INSTANCE.finite(position) && INSTANCE.finite(velocity) && INSTANCE.finite(spin) && INSTANCE.finite(halfExtents) && lifeTicks > 0) {
         INSTANCE.syncWorld()
         if (parts.size() >= 48) {
            parts.remove(0)
         }

         val var10004: Quaternionf = Quaternionf(orientation as Quaternionfc).normalize()
         val motion: AircraftDebrisMotion = AircraftDebrisMotion(
            position,
            velocity,
            var10004,
            spin,
            Math.random() * Math.PI * 2,
            0.024516625,
            0,
            halfExtents,
            WreckDebrisPhysics.Rest.FUSELAGE,
            0.65,
            0.0,
            0,
            0,
            7168,
            null
         )
         AircraftDebrisMotion.placeOn$default(motion, surface, 0, 2, null)
         parts.add(JettisonedParts.Part(motion, visual, RangesKt.coerceIn(halfExtents.length(), 0.25, 16.0), lifeTicks))
      }
   }

   @JvmStatic
   public fun count(): Int {
      return parts.size()
   }

   private fun finite(v: Vec3): Boolean {
      var var2: Double = v.x
      if (!java.lang.Double.isInfinite(v.x) && !java.lang.Double.isNaN(var2)) {
         var2 = v.y
         if (!java.lang.Double.isInfinite(v.y) && !java.lang.Double.isNaN(var2)) {
            var2 = v.z
            if (!java.lang.Double.isInfinite(v.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   private fun syncWorld() {
      val level: ClientLevel = Minecraft.getInstance().level
      if (world != level) {
         parts.clear()
         world = level
      }
   }

   private fun clip(start: Vec3, end: Vec3): BlockHitResult? {
      val var3: ClientLevel = Minecraft.getInstance().level
      if (var3 != null) {
         val var4: BlockHitResult = var3.clip(ClipContext(start, end, Block.COLLIDER, Fluid.NONE, Minecraft.getInstance().player as Entity))
         if (var4 != null) {
            return if (var4.getType() != Type.MISS) var4 else null
         }
      }

      return null
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         this.syncWorld()
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            if (!mc.isPaused() && !parts.isEmpty()) {
               parts.removeIf(JettisonedParts::tick$lambda$3)
               var var10000: java.util.Iterator = parts.iterator()
               val var4: java.util.Iterator = var10000

               while (var4.hasNext()) {
                  var10000 = (java.util.Iterator)var4.next()
                  val motion: AircraftDebrisMotion = (var10000 as JettisonedParts.Part).getMotion()
                  motion.tick(JettisonedParts::tick$lambda$5, surface)
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun render(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES && !parts.isEmpty()) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            run label56@{
               val level: ClientLevel = mc.level
               val camera: Vec3 = event.getCamera().getPosition()
               val buffers: BufferSource = mc.renderBuffers().bufferSource()
               val pose: PoseStack = event.getPoseStack()
               var var10000: java.util.Iterator = parts.iterator()
               val var7: java.util.Iterator = var10000

               while (var7.hasNext()) {
                  var10000 = (java.util.Iterator)var7.next()
                  val part: JettisonedParts.Part = var10000 as JettisonedParts.Part
                  val motion: AircraftDebrisMotion = (var10000 as JettisonedParts.Part).getMotion()
                  val position: Vec3 = motion.getPreviousPosition().lerp(motion.getPosition(), event.getPartialTick().toDouble())
                  if (!(position.distanceToSqr(camera) > 262144.0) && event.getFrustum().isVisible(AABB(position, position).inflate(part.getRadius()))) {
                     val light: Int = LevelRenderer.getLightColor(
                        level as BlockAndTintGetter, BlockPos.containing(position.add(0.0, part.getRadius() * 0.5, 0.0) as Position)
                     )
                     pose.pushPose()

                     try {
                        pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z)
                        pose.mulPose(
                           Quaternionf(motion.getPreviousOrientation() as Quaternionfc)
                              .slerp(motion.getOrientation() as Quaternionfc, event.getPartialTick())
                        )
                        val var16: JettisonedParts.Visual = part.getVisual()
                        var16.render(pose, buffers as MultiBufferSource, light)
                     } catch (var13: java.lang.Throwable) {
                        pose.popPose()
                     }

                     pose.popPose()
                  }
               }

               buffers.endBatch()
            }
         }
      }
   }

   @JvmStatic
   fun `surface$lambda$1`(from: Vec3, depth: Double): java.lang.Double {
      return AircraftDebrisContact.INSTANCE
         .surface(
            from,
            depth,
            (
               Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
                  {
                     super(
                        2,
                        receiver,
                        JettisonedParts::class.java,
                        "clip",
                        "clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/BlockHitResult;",
                        0
                     )
                  }

                  public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
                     return JettisonedParts.access$clip(this.receiver as JettisonedParts, p0, p1)
                  }
               }
            ) as (Vec3?, Vec3?) -> BlockHitResult
         )
   }

   @JvmStatic
   fun `tick$lambda$2`(`$level`: ClientLevel, it: JettisonedParts.Part): Boolean {
      return it.getMotion().getAge() >= it.getLife() || it.getMotion().getPosition().y < `$level`.getMinBuildHeight() - 32
   }

   @JvmStatic
   fun `tick$lambda$3`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `tick$lambda$5$lambda$4`(start: Vec3, end: Vec3): AircraftDebrisMotion.Contact {
      return AircraftDebrisContact.INSTANCE
         .relaxedSweep(
            start,
            end,
            1.0,
            (
               Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
                  {
                     super(
                        2,
                        receiver,
                        JettisonedParts::class.java,
                        "clip",
                        "clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/BlockHitResult;",
                        0
                     )
                  }

                  public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
                     return JettisonedParts.access$clip(this.receiver as JettisonedParts, p0, p1)
                  }
               }
            ) as (Vec3?, Vec3?) -> BlockHitResult
         )
   }

   @JvmStatic
   fun `tick$lambda$5`(`$motion`: AircraftDebrisMotion, from: Vec3, to: Vec3): AircraftDebrisMotion.Contact {
      return `$motion`.sweep(from, to, JettisonedParts::tick$lambda$5$lambda$4)
   }

   private class Part(motion: AircraftDebrisMotion, visual: com.atsuishio.superbwarfare.client.renderer.JettisonedParts.Visual, radius: Double, life: Int) {
      public final val motion: AircraftDebrisMotion
      public final val visual: com.atsuishio.superbwarfare.client.renderer.JettisonedParts.Visual
      public final val radius: Double
      public final val life: Int

      init {
         this.motion = motion
         this.visual = visual
         this.radius = radius
         this.life = life
      }
   }

   public fun interface Visual {
      public abstract fun render(pose: PoseStack, buffers: MultiBufferSource, light: Int) {
      }
   }
}
