package com.atsuishio.superbwarfare.client.overlay.weapon

import com.mojang.blaze3d.vertex.VertexConsumer
import org.joml.Matrix4f

internal object FixedWingJoystickArc {
   private const val SEGMENTS: Int = 128
   private final val circle: Array<Pair<Float, Float>>

   public fun opacity(x: Float, y: Float, edgeX: Float, edgeY: Float): Float {
      val radius: Float = Math.hypot.toFloat()(x.toDouble(), y.toDouble())
      if (radius <= 0.75F) {
         return 0.0F
      } else {
         val proximity: Float = RangesKt.coerceIn((radius - 0.75F) / 0.25F, 0.0F, 1.0F)
         val alignment: Float = RangesKt.coerceIn(((x * edgeX + y * edgeY) / radius - 0.8F) / 0.2F, 0.0F, 1.0F)
         return proximity * proximity * (3.0F - 2.0F * proximity) * alignment * alignment
      }
   }

   public fun emit(pose: Matrix4f, buffer: VertexConsumer, radius: Float, x: Float, y: Float) {
      if (!(Math.hypot.toFloat()(x.toDouble(), y.toDouble()) <= 0.75F)) {
         for (int i = 0; i < 128; i++) {
            val a: Pair = circle[i]
            val b: Pair = circle[i + 1]
            val alphaA: Int = (int)(160 * this.opacity(x, y, (a.getFirst() as java.lang.Number).floatValue(), (a.getSecond() as java.lang.Number).floatValue()))
            val alphaB: Int = (int)(160 * this.opacity(x, y, (b.getFirst() as java.lang.Number).floatValue(), (b.getSecond() as java.lang.Number).floatValue()))
            if (alphaA != 0 || alphaB != 0) {
               buffer.vertex(
                     pose,
                     (a.getFirst() as java.lang.Number).floatValue() * (radius - 1.0F),
                     (a.getSecond() as java.lang.Number).floatValue() * (radius - 1.0F),
                     0.0F
                  )
                  .color(255, 173, 64, alphaA)
                  .endVertex()
               buffer.vertex(
                     pose,
                     (b.getFirst() as java.lang.Number).floatValue() * (radius - 1.0F),
                     (b.getSecond() as java.lang.Number).floatValue() * (radius - 1.0F),
                     0.0F
                  )
                  .color(255, 173, 64, alphaB)
                  .endVertex()
               buffer.vertex(pose, (b.getFirst() as java.lang.Number).floatValue() * radius, (b.getSecond() as java.lang.Number).floatValue() * radius, 0.0F)
                  .color(255, 173, 64, alphaB)
                  .endVertex()
               buffer.vertex(pose, (a.getFirst() as java.lang.Number).floatValue() * radius, (a.getSecond() as java.lang.Number).floatValue() * radius, 0.0F)
                  .color(255, 173, 64, alphaA)
                  .endVertex()
            }
         }
      }
   }

   @JvmStatic
   fun {
      var var0: Int = 0

      val var1: Array<Pair>
      for (var1 = new Pair[129]; var0 < 129; var0++) {
         var1[var0] = TuplesKt.to(Math.cos.toFloat()(var0.toDouble() * 2.0 * Math.PI / 128.toDouble()), Math.sin.toFloat()(var0.toDouble() * 2.0 * Math.PI / 128.toDouble()))
      }

      circle = var1
   }
}
