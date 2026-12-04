package com.atsuishio.superbwarfare.client.debug

import com.atsuishio.superbwarfare.tools.blast.BlastModel
import com.atsuishio.superbwarfare.tools.blast.BlastParameters
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.ArrayList
import java.util.Arrays
import java.util.concurrent.CompletableFuture
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientCommandsEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix3f
import org.joml.Matrix4f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object BlastRadiusDebug {
   private const val SHOW_TICKS: Int = 160
   private const val SEGMENTS: Int = 48

   public final var enabled: Boolean
      private set

   private final val blasts: ArrayList<com.atsuishio.superbwarfare.client.debug.BlastRadiusDebug.Blast> = ArrayList()

   private fun isAuthorized(mc: Minecraft = Minecraft.getInstance()): Boolean {
      label13:
      if (mc.hasSingleplayerServer() && mc.isLocalServer()) {
         return true
      } else {
         return mc.player != null && mc.player.hasPermissions(2)
      }
   }

   @SubscribeEvent
   public fun onRegisterClientCommands(event: RegisterClientCommandsEvent) {
      event.getDispatcher()
         .register(
            ((Commands.literal("blastradius").requires(BlastRadiusDebug::onRegisterClientCommands$lambda$0) as LiteralArgumentBuilder)
                  .executes(BlastRadiusDebug::onRegisterClientCommands$lambda$1) as LiteralArgumentBuilder)
               .then(
                  Commands.argument("state", StringArgumentType.word() as ArgumentType)
                     .suggests(BlastRadiusDebug::onRegisterClientCommands$lambda$2)
                     .executes(BlastRadiusDebug::onRegisterClientCommands$lambda$3)
               ) as LiteralArgumentBuilder
         )
   }

   private fun toggle(on: Boolean) {
      val mc: Minecraft = Minecraft.getInstance()
      if (on) {
         if (!this.isAuthorized(mc)) {
            enabled = false
            synchronized (blasts) {
               blasts.clear()
            }

            if (mc.player != null) {
               mc.player
                  .displayClientMessage(
                     Component.literal("Blast radius display requires operator permission (level 2) on multiplayer servers.") as Component, false
                  )
            }

            return
         }
      }

      enabled = on
      if (!on) {
         synchronized (blasts) {
            blasts.clear()
         }
      }

      if (mc.player != null) {
         mc.player
            .displayClientMessage(
               Component.literal(
                  if (on)
                     "Blast radius display ON: detonations show the inner (fireball) radius in red, infantry radius in orange"
                     else
                     "Blast radius display OFF"
               ) as Component,
               false
            )
      }
   }

   @JvmStatic
   public fun record(position: Vec3, fireballRadius: Double) {
      if (enabled) {
         val mc: Minecraft = Minecraft.getInstance()
         val var10000: BlastRadiusDebug = INSTANCE
         if (!var10000.isAuthorized(mc)) {
            enabled = false
            synchronized (blasts) {
               blasts.clear()
            }
         } else if (mc.level != null) {
            val level: ClientLevel = mc.level
            val p: BlastParameters = BlastParameters.DEFAULT
            val severe: Double = fireballRadius * BlastParameters.DEFAULT.getSevereK() / p.getFireballK()
            val kg: Double = BlastModel.chargeForRadius(fireballRadius, p.getFireballK())
            synchronized (blasts) {
               val var19: Boolean = blasts.add(BlastRadiusDebug.Blast(position, fireballRadius, severe, level.getGameTime() + 160.toLong()))
            }

            if (mc.player != null) {
               val player: LocalPlayer = mc.player
               if (mc.player.position().distanceTo(position) < 512.0) {
                  val var13: Array<Any> = new Object[]{kg, fireballRadius, severe, player.position().distanceTo(position)}
                  val var10001: java.lang.String = java.lang.String.format(
                     "Blast %.1f kg TNT: inner radius %.1f m, infantry radius %.1f m (%.0f m away)", Arrays.copyOf(var13, var13.length)
                  )
                  player.displayClientMessage(Component.literal(var10001) as Component, false)
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onRender(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_PARTICLES && enabled) {
         val mc: Minecraft = Minecraft.getInstance()
         if (!this.isAuthorized(mc)) {
            enabled = false
            synchronized (blasts) {
               blasts.clear()
            }
         } else if (mc.level != null) {
            val now: Long = mc.level.getGameTime()
            val var10000: java.util.List
            synchronized (blasts) {
               blasts.removeIf(BlastRadiusDebug::onRender$lambda$11$lambda$10)
               var10000 = CollectionsKt.toList(blasts)
            }

            if (!var10000.isEmpty()) {
               val camera: Vec3 = event.getCamera().getPosition()
               val var20: PoseStack = event.getPoseStack()
               val var17: PoseStack = var20
               val var19: BufferSource = mc.renderBuffers().bufferSource()
               val lines: VertexConsumer = var19.getBuffer(RenderType.lines())

               val list: java.util.List
               for (BlastRadiusDebug.Blast b : list) {
                  var17.pushPose()
                  var17.translate(b.getPosition().x - camera.x, b.getPosition().y - camera.y, b.getPosition().z - camera.z)
                  this.sphere(lines, var17, b.getFireball().toFloat(), 1.0F, 0.15F, 0.1F, 1.0F)
                  this.sphere(lines, var17, b.getSevere().toFloat(), 1.0F, 0.6F, 0.1F, 0.45F)
                  var17.popPose()
               }

               var19.endBatch(RenderType.lines())
            }
         }
      }
   }

   private fun sphere(c: VertexConsumer, pose: PoseStack, r: Float, red: Float, green: Float, blue: Float, alpha: Float) {
      val m: Matrix4f = pose.last().pose()
      val n: Matrix3f = pose.last().normal()
      sphere$ring(c, m, red, green, blue, alpha, n, BlastRadiusDebug::sphere$lambda$12)
      sphere$ring(c, m, red, green, blue, alpha, n, BlastRadiusDebug::sphere$lambda$13)
      sphere$ring(c, m, red, green, blue, alpha, n, BlastRadiusDebug::sphere$lambda$14)

      val var11: DoubleArray
      for (double lat : var11) {
         sphere$ring(c, m, red, green, blue, alpha, n, BlastRadiusDebug::sphere$lambda$15)
      }
   }

   @JvmStatic
   fun `onRegisterClientCommands$lambda$0`(it: CommandSourceStack): Boolean {
      return isAuthorized$default(INSTANCE, null, 1, null)
   }

   @JvmStatic
   fun `onRegisterClientCommands$lambda$1`(it: CommandContext): Int {
      INSTANCE.toggle(!enabled)
      return 1
   }

   @JvmStatic
   fun `onRegisterClientCommands$lambda$2`(var0: CommandContext, b: SuggestionsBuilder): CompletableFuture {
      return b.suggest("on").suggest("off").buildFuture()
   }

   @JvmStatic
   fun `onRegisterClientCommands$lambda$3`(ctx: CommandContext): Int {
      INSTANCE.toggle(StringsKt.equals(StringArgumentType.getString(ctx, "state"), "on", true))
      return 1
   }

   @JvmStatic
   fun `onRender$lambda$11$lambda$9`(`$now`: Long, it: BlastRadiusDebug.Blast): Boolean {
      return it.getUntil() < `$now`
   }

   @JvmStatic
   fun `onRender$lambda$11$lambda$10`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `sphere$ring`(
      `$c`: VertexConsumer,
      m: Matrix4f,
      `$red`: Float,
      `$green`: Float,
      `$blue`: Float,
      `$alpha`: Float,
      n: Matrix3f,
      point: (java.lang.Double?) -> Triple<java.lang.Float, java.lang.Float, java.lang.Float>
   ) {
      for (int i = 0; i < 48; i++) {
         val a: Triple = point.invoke((Math.PI * 2) * i.toDouble() / 48.toDouble()) as Triple
         val b: Triple = point.invoke((Math.PI * 2) * (i + 1).toDouble() / 48.toDouble()) as Triple
         val dx: Float = (b.getFirst() as java.lang.Number).floatValue() - (a.getFirst() as java.lang.Number).floatValue()
         val dy: Float = (b.getSecond() as java.lang.Number).floatValue() - (a.getSecond() as java.lang.Number).floatValue()
         val dz: Float = (b.getThird() as java.lang.Number).floatValue() - (a.getThird() as java.lang.Number).floatValue()
         val len: Float = RangesKt.coerceAtLeast(Math.sqrt.toFloat()((dx * dx + dy * dy + dz * dz).toDouble()), 1.0E-6F)
         `$c`.vertex(
               m,
               (a.getFirst() as java.lang.Number).floatValue(),
               (a.getSecond() as java.lang.Number).floatValue(),
               (a.getThird() as java.lang.Number).floatValue()
            )
            .color(`$red`, `$green`, `$blue`, `$alpha`)
            .normal(n, dx / len, dy / len, dz / len)
            .endVertex()
         `$c`.vertex(
               m,
               (b.getFirst() as java.lang.Number).floatValue(),
               (b.getSecond() as java.lang.Number).floatValue(),
               (b.getThird() as java.lang.Number).floatValue()
            )
            .color(`$red`, `$green`, `$blue`, `$alpha`)
            .normal(n, dx / len, dy / len, dz / len)
            .endVertex()
      }
   }

   @JvmStatic
   fun `sphere$lambda$12`(`$r`: Float, t: Double): Triple {
      return Triple((float)((double)`$r` * Math.cos(t)), 0.0F, (float)((double)`$r` * Math.sin(t)))
   }

   @JvmStatic
   fun `sphere$lambda$13`(`$r`: Float, t: Double): Triple {
      return Triple((float)((double)`$r` * Math.cos(t)), (float)((double)`$r` * Math.sin(t)), 0.0F)
   }

   @JvmStatic
   fun `sphere$lambda$14`(`$r`: Float, t: Double): Triple {
      return Triple(0.0F, (float)((double)`$r` * Math.cos(t)), (float)((double)`$r` * Math.sin(t)))
   }

   @JvmStatic
   fun `sphere$lambda$15`(`$rr`: Float, `$y`: Float, t: Double): Triple {
      return Triple((float)((double)`$rr` * Math.cos(t)), `$y`, (float)((double)`$rr` * Math.sin(t)))
   }

   private class Blast(position: Vec3, fireball: Double, severe: Double, until: Long) {
      public final val position: Vec3
      public final val fireball: Double
      public final val severe: Double
      public final val until: Long

      init {
         this.position = position
         this.fireball = fireball
         this.severe = severe
         this.until = until
      }
   }
}
