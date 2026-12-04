package com.atsuishio.superbwarfare.client.overlay.weapon

import com.mojang.blaze3d.vertex.VertexConsumer
import org.joml.Matrix4f

internal object FixedWingJoystickRing {
   public const val SEGMENTS: Int = 96
   public const val OUTER_RADIUS: Float = 6.5F
   public const val STROKE_WIDTH: Float = 0.75F
   private const val FEATHER: Float = 0.5F
   private const val PIXEL_CENTER: Float = 0.5F
   private final val radii: FloatArray = new float[]{5.25F, 5.75F, 6.0F, 6.5F}
   private final val coverage: IntArray = new int[]{0, 1, 1, 0}
   private final val circle: FloatArray

   public fun emit(pose: Matrix4f, buffer: VertexConsumer, color: Int) {
      val red: Int = color ushr 16 and 255
      val green: Int = color ushr 8 and 255
      val blue: Int = color and 255
      val alpha: Int = color ushr 24 and 255

      for (int band = 0; band < 3; band++) {
         val inner: Float = radii[band]
         val outer: Float = radii[band + 1]
         val innerAlpha: Int = alpha * coverage[band]
         val outerAlpha: Int = alpha * coverage[band + 1]

         for (int i = 0; i < 96; i++) {
            val a: Int = i * 2
            val b: Int = i * 2 + 2
            this.vertex(buffer, pose, 0.5F + circle[i * 2] * inner, 0.5F + circle[i * 2 + 1] * inner, red, green, blue, innerAlpha)
            this.vertex(buffer, pose, 0.5F + circle[b] * inner, 0.5F + circle[b + 1] * inner, red, green, blue, innerAlpha)
            this.vertex(buffer, pose, 0.5F + circle[b] * outer, 0.5F + circle[b + 1] * outer, red, green, blue, outerAlpha)
            this.vertex(buffer, pose, 0.5F + circle[a] * outer, 0.5F + circle[a + 1] * outer, red, green, blue, outerAlpha)
         }
      }
   }

   private fun vertex(buffer: VertexConsumer, pose: Matrix4f, x: Float, y: Float, red: Int, green: Int, blue: Int, alpha: Int) {
      buffer.vertex(
            (double)(pose.m00() * x + pose.m10() * y + pose.m30()),
            (double)(pose.m01() * x + pose.m11() * y + pose.m31()),
            (double)(pose.m02() * x + pose.m12() * y + pose.m32())
         )
         .color(red, green, blue, alpha)
         .endVertex()
   }

   @JvmStatic
   fun {
      val var7: FloatArray = FloatArray(194)
      val points: FloatArray = var7

      for (int i = 0; i < 96; i++) {
         points[i * 2] = Math.cos.toFloat()(i.toDouble() * 0.06544984694978735)
         points[i * 2 + 1] = Math.sin.toFloat()(i.toDouble() * 0.06544984694978735)
      }

      points[192] = points[0]
      points[193] = points[1]
      circle = var7
   }
}
