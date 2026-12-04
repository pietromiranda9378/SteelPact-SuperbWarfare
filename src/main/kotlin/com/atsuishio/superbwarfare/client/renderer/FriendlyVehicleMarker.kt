package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import java.util.ArrayList
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import org.joml.Matrix4f

public object FriendlyVehicleMarker {
   private const val SEGMENTS: Int = 16
   private const val RADIUS: Float = 0.3F
   private const val RIM: Float = 0.07F
   private final var level: Any?
   private final var expires: Long
   private final var friendly: Set<UUID> = SetsKt.emptySet()

   public fun clear() {
      level = null
      expires = 0L
      friendly = SetsKt.emptySet()
   }

   public fun receive(dimension: String, ids: List<String>) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         if (var10000.dimension().location().toString() == dimension) {
            val `$this$mapNotNull$iv`: java.lang.Iterable = ids
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               val it: java.lang.String = `element$iv$iv$iv` as java.lang.String
               val var17: FriendlyVehicleMarker = INSTANCE

               var `$this$receive_u24lambda_u241_u24lambda_u240`: Any
               try {
                  `$this$receive_u24lambda_u241_u24lambda_u240` = Result.constructor-impl(UUID.fromString(it))
               } catch (var22: java.lang.Throwable) {
                  `$this$receive_u24lambda_u241_u24lambda_u240` = Result.constructor-impl(ResultKt.createFailure(var22))
               }

               val var23: UUID = (
                  if (Result.isFailure-impl(`$this$receive_u24lambda_u241_u24lambda_u240`)) null else `$this$receive_u24lambda_u241_u24lambda_u240`
               ) as UUID
               if (var23 != null) {
                  `destination$iv$iv`.add(var23)
               }
            }

            friendly = CollectionsKt.toSet(`destination$iv$iv` as java.util.List)
            level = var10000
            expires = var10000.getGameTime() + 30
         }
      }
   }

   public fun render(vehicle: VehicleEntity, poses: PoseStack, buffers: MultiBufferSource) {
      val mc: Minecraft = Minecraft.getInstance()
      label42:
      if (!mc.options.hideGui
         && level === mc.level
         && vehicle.level() === level
         && vehicle.level().getGameTime() <= expires
         && friendly.contains(vehicle.getUUID())
         && !vehicle.isRemoved()
         && !vehicle.isWreck()
         && !(vehicle.getHealth() <= 0.0F)
         && !vehicle.isInvisible()
         && (if (mc.player != null) mc.player.getVehicle() else null) != vehicle
         && buffers === mc.renderBuffers().bufferSource()) {
         val size: Float = RangesKt.coerceIn.toFloat()(mc.gameRenderer.getMainCamera().getPosition().distanceTo(vehicle.position()) * 0.008, 0.35, 8.0)
         poses.pushPose()

         try {
            poses.translate(0.0, RangesKt.coerceIn(vehicle.getBoundingBox().maxY - vehicle.getY(), 0.7, 16.0) + (size * 0.3F).toDouble() + 0.25, 0.0)
            poses.mulPose(mc.gameRenderer.getMainCamera().rotation())
            poses.scale(size, size, size)
            val matrix: Matrix4f = poses.last().pose()
            val consumer: VertexConsumer = (buffers as BufferSource).getBuffer(RenderType.debugQuads())
            this.ring(consumer, matrix, 0.0F, 0.3F, 60, 150, 255, 255)
            this.ring(consumer, matrix, 0.3F, 0.37F, 20, 50, 120, 230)
         } catch (var10: java.lang.Throwable) {
            poses.popPose()
         }

         poses.popPose()
      }
   }

   private fun ring(consumer: VertexConsumer, matrix: Matrix4f, inner: Float, outer: Float, r: Int, g: Int, b: Int, a: Int) {
      for (int i = 0; i < 16; i++) {
         val c0: Float = Math.cos.toFloat()((Math.PI * 2) * i.toDouble() / 16.toDouble())
         val s0: Float = Math.sin.toFloat()((Math.PI * 2) * i.toDouble() / 16.toDouble())
         val c1: Float = Math.cos.toFloat()((Math.PI * 2) * (i + 1).toDouble() / 16.toDouble())
         val s1: Float = Math.sin.toFloat()((Math.PI * 2) * (i + 1).toDouble() / 16.toDouble())
         consumer.vertex(matrix, c0 * inner, s0 * inner, 0.0F).color(r, g, b, a).endVertex()
         consumer.vertex(matrix, c0 * outer, s0 * outer, 0.0F).color(r, g, b, a).endVertex()
         consumer.vertex(matrix, c1 * outer, s1 * outer, 0.0F).color(r, g, b, a).endVertex()
         consumer.vertex(matrix, c1 * inner, s1 * inner, 0.0F).color(r, g, b, a).endVertex()
      }
   }
}
