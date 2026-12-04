package com.atsuishio.superbwarfare.client.flightdisplay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import org.joml.Matrix4f

internal object DisplayDraw {
   public final val font: Font
      public final get() {
         val var10000: Font = Minecraft.getInstance().font
         return var10000
      }


   private final var scissorScaleX: Float = 1.0F
   private final var scissorScaleY: Float = 1.0F
   private final var scissorOffsetX: Float
   private final var scissorOffsetY: Float

   public fun text(
      g: GuiGraphics,
      text: String,
      x: Float,
      y: Float,
      size: Float,
      color: Int,
      align: com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw.Align
   ) {
      val f: Font = this.getFont()
      val w: Int = f.width(text)
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.translate(x, y, 0.0F)
      pose.scale(size, size, 1.0F)
      var var10000: Float
      switch (DisplayDraw.WhenMappings.$EnumSwitchMapping$0[align.ordinal()]) {
         case 1:
            var10000 = 0.0F
            break
         case 2:
            var10000 = -w / 2.0F
            break
         case 3:
            var10000 = -w
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      pose.translate(var10000, -4.0F, 0.0F)
      g.drawString(f, text, 0, 0, color, false)
      pose.popPose()
   }

   public fun outline(g: GuiGraphics, x0: Int, y0: Int, x1: Int, y1: Int, t: Int, color: Int) {
      g.fill(x0, y0, x1, y0 + t, color)
      g.fill(x0, y1 - t, x1, y1, color)
      g.fill(x0, y0, x0 + t, y1, color)
      g.fill(x1 - t, y0, x1, y1, color)
   }

   public fun radialTick(g: GuiGraphics, cx: Float, cy: Float, deg: Float, r0: Float, r1: Float, w: Float, color: Int) {
      val a: Double = Math.toRadians(deg.toDouble())
      val sx: Float = Math.sin(a).toFloat()
      val sy: Float = -(Math.cos(a).toFloat())
      this.line(g, cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color)
   }

   public fun line(g: GuiGraphics, x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
      val dx: Float = x1 - x0
      val dy: Float = y1 - y0
      val ny: java.lang.Float = Math.sqrt.toFloat()((double)(dx * dx + (y1 - y0) * (y1 - y0)))
      val it: Float = ny.floatValue()
      val var10000: java.lang.Float = if (it > 1.0E-4F) ny else null
      if ((if (it > 1.0E-4F) ny else null) != null) {
         val len: Float = var10000
         this.quad(
            g,
            x0 + -dy / len * w / 2.toFloat(),
            y0 + dx / len * w / 2.toFloat(),
            x1 + -dy / len * w / 2.toFloat(),
            y1 + dx / len * w / 2.toFloat(),
            x1 - -dy / len * w / 2.toFloat(),
            y1 - dx / len * w / 2.toFloat(),
            x0 - -dy / len * w / 2.toFloat(),
            y0 - dx / len * w / 2.toFloat(),
            color
         )
      }
   }

   public fun triangle(g: GuiGraphics, x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
      this.polygon(g, new float[]{x0, y0, x1, y1, x2, y2}, color)
   }

   public fun quad(g: GuiGraphics, x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Int) {
      this.polygon(g, new float[]{x0, y0, x1, y1, x2, y2, x3, y3}, color)
   }

   public fun polygon(g: GuiGraphics, xy: FloatArray, color: Int) {
      val n: Int = xy.length / 2
      if (xy.length / 2 >= 3) {
         g.flush()
         val matrix: Matrix4f = g.pose().last().pose()
         val a: Float = (color ushr 24 and 255) / 255.0F
         val r: Float = (color shr 16 and 255) / 255.0F
         val gg: Float = (color shr 8 and 255) / 255.0F
         val b: Float = (color and 255) / 255.0F
         RenderSystem.setShader(DisplayDraw::polygon$lambda$1)
         RenderSystem.disableCull()
         val buffer: BufferBuilder = Tesselator.getInstance().getBuilder()
         buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)
         var k: Int = 1

         for (int var12 = n - 1; k < var12; k++) {
            buffer.vertex(matrix, xy[0], xy[1], 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, xy[2 * k], xy[2 * k + 1], 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, xy[2 * k + 2], xy[2 * k + 3], 0.0F).color(r, gg, b, a).endVertex()
         }

         BufferUploader.drawWithShader(buffer.end())
         RenderSystem.enableCull()
      }
   }

   public fun disc(g: GuiGraphics, cx: Float, cy: Float, outer: Float, inner: Float, color: Int, segments: Int = 64) {
      g.flush()
      val matrix: Matrix4f = g.pose().last().pose()
      val a: Float = (color ushr 24 and 255) / 255.0F
      val r: Float = (color shr 16 and 255) / 255.0F
      val gg: Float = (color shr 8 and 255) / 255.0F
      val b: Float = (color and 255) / 255.0F
      RenderSystem.setShader(DisplayDraw::disc$lambda$2)
      RenderSystem.disableCull()
      val buffer: BufferBuilder = Tesselator.getInstance().getBuilder()
      buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)

      for (int k = 0; k < segments; k++) {
         val a0: Double = k * 2 * Math.PI / segments
         val a1: Double = (k + 1) * 2 * Math.PI / segments
         val c0: Float = Math.cos(a0).toFloat()
         val s0: Float = Math.sin(a0).toFloat()
         val c1: Float = Math.cos(a1).toFloat()
         val s1: Float = Math.sin(a1).toFloat()
         if (inner <= 0.0F) {
            buffer.vertex(matrix, cx, cy, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c0 * outer, cy + s0 * outer, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex()
         } else {
            buffer.vertex(matrix, cx + c0 * inner, cy + s0 * inner, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c0 * outer, cy + s0 * outer, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c0 * inner, cy + s0 * inner, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c1 * outer, cy + s1 * outer, 0.0F).color(r, gg, b, a).endVertex()
            buffer.vertex(matrix, cx + c1 * inner, cy + s1 * inner, 0.0F).color(r, gg, b, a).endVertex()
         }
      }

      BufferUploader.drawWithShader(buffer.end())
      RenderSystem.enableCull()
   }

   public inline fun shapes(g: GuiGraphics, body: (com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw.Shapes) -> Unit) {
      val s: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
      body.invoke(s)
      s.draw()
   }

   public fun setScissorTransform(scaleX: Float, scaleY: Float, offsetX: Float, offsetY: Float) {
      scissorScaleX = scaleX
      scissorScaleY = scaleY
      scissorOffsetX = offsetX
      scissorOffsetY = offsetY
   }

   public fun resetScissorTransform() {
      scissorScaleX = 1.0F
      scissorScaleY = 1.0F
      scissorOffsetX = 0.0F
      scissorOffsetY = 0.0F
   }

   public fun scissor(size: Int, x0: Int, y0: Int, x1: Int, y1: Int, scale: Int) {
      val sx0: Int = RangesKt.coerceIn((int)((x0.toFloat() * scissorScaleX + scissorOffsetX) * scale.toFloat()), 0, size * scale)
      val sx1: Int = RangesKt.coerceIn((int)((x1.toFloat() * scissorScaleX + scissorOffsetX) * scale.toFloat()), sx0, size * scale)
      val sy0: Int = RangesKt.coerceIn((int)((y0.toFloat() * scissorScaleY + scissorOffsetY) * scale.toFloat()), 0, size * scale)
      val sy1: Int = RangesKt.coerceIn((int)((y1.toFloat() * scissorScaleY + scissorOffsetY) * scale.toFloat()), sy0, size * scale)
      RenderSystem.enableScissor(sx0, RangesKt.coerceAtLeast(size * scale - sy1, 0), RangesKt.coerceAtLeast(sx1 - sx0, 0), RangesKt.coerceAtLeast(sy1 - sy0, 0))
   }

   @JvmStatic
   fun `polygon$lambda$1`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   @JvmStatic
   fun `disc$lambda$2`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   public enum class Align {
      LEFT,
      CENTER,
      RIGHT
      @JvmStatic
      fun getEntries(): EnumEntries<DisplayDraw.Align> {
         return $ENTRIES;
      }
   }

      public class Shapes(g: GuiGraphics) {
      private final val g: GuiGraphics
      private final val buffer: BufferBuilder
      private final val matrix: Matrix4f

      init {
         this.g = g
         this.buffer = Tesselator.getInstance().getBuilder()
         this.matrix = this.g.pose().last().pose()
         this.g.flush()
         this.buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)
      }

      public fun tri(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
         val a: Float = (color ushr 24 and 255) / 255.0F
         val r: Float = (color shr 16 and 255) / 255.0F
         val gg: Float = (color shr 8 and 255) / 255.0F
         val b: Float = (color and 255) / 255.0F
         this.buffer.vertex(this.matrix, x0, y0, 0.0F).color(r, gg, (color and 255).toFloat() / 255.0F, a).endVertex()
         this.buffer.vertex(this.matrix, x1, y1, 0.0F).color(r, gg, b, a).endVertex()
         this.buffer.vertex(this.matrix, x2, y2, 0.0F).color(r, gg, b, a).endVertex()
      }

      public fun rect(x0: Float, y0: Float, x1: Float, y1: Float, color: Int) {
         this.tri(x0, y0, x0, y1, x1, y1, color)
         this.tri(x0, y0, x1, y1, x1, y0, color)
      }

      public fun outline(x0: Float, y0: Float, x1: Float, y1: Float, t: Float, color: Int) {
         this.rect(x0, y0, x1, y0 + t, color)
         this.rect(x0, y1 - t, x1, y1, color)
         this.rect(x0, y0, x0 + t, y1, color)
         this.rect(x1 - t, y0, x1, y1, color)
      }

      public fun poly(xy: FloatArray, color: Int) {
         var k: Int = 1

         for (int var4 = xy.length / 2 - 1; k < var4; k++) {
            this.tri(xy[0], xy[1], xy[2 * k], xy[2 * k + 1], xy[2 * k + 2], xy[2 * k + 3], color)
         }
      }

      public fun line(x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
         val dx: Float = x1 - x0
         val dy: Float = y1 - y0
         val ny: java.lang.Float = Math.sqrt.toFloat()((double)(dx * dx + (y1 - y0) * (y1 - y0)))
         val it: Float = ny.floatValue()
         val var10000: java.lang.Float = if (it > 1.0E-4F) ny else null
         if ((if (it > 1.0E-4F) ny else null) != null) {
            val len: Float = var10000
            val nx: Float = -dy / len * w / 2
            val var14: Float = dx / len * w / 2
            this.tri(x0 + nx, y0 + dx / len * w / 2.toFloat(), x1 + nx, y1 + dx / len * w / 2.toFloat(), x1 - nx, y1 - dx / len * w / 2.toFloat(), color)
            this.tri(x0 + nx, y0 + var14, x1 - nx, y1 - var14, x0 - nx, y0 - var14, color)
         }
      }

      public fun tick(cx: Float, cy: Float, deg: Double, r0: Float, r1: Float, w: Float, color: Int) {
         val a: Double = Math.toRadians(deg)
         val sx: Float = Math.sin(a).toFloat()
         val sy: Float = -(Math.cos(a).toFloat())
         this.line(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color)
      }

      public fun disc(cx: Float, cy: Float, outer: Float, inner: Float, color: Int, segments: Int = 64) {
         for (int k = 0; k < segments; k++) {
            val a0: Double = k * 2 * Math.PI / segments
            val a1: Double = (k + 1) * 2 * Math.PI / segments
            val c0: Float = Math.cos(a0).toFloat()
            val s0: Float = Math.sin(a0).toFloat()
            val c1: Float = Math.cos(a1).toFloat()
            val s1: Float = Math.sin(a1).toFloat()
            if (inner <= 0.0F) {
               this.tri(cx, cy, cx + c0 * outer, cy + s0 * outer, cx + c1 * outer, cy + s1 * outer, color)
            } else {
               this.tri(cx + c0 * inner, cy + s0 * inner, cx + c0 * outer, cy + s0 * outer, cx + c1 * outer, cy + s1 * outer, color)
               this.tri(cx + c0 * inner, cy + s0 * inner, cx + c1 * outer, cy + s1 * outer, cx + c1 * inner, cy + s1 * inner, color)
            }
         }
      }

      public fun draw() {
         RenderSystem.setShader(DisplayDraw.Shapes::draw$lambda$1)
         RenderSystem.disableCull()
         BufferUploader.drawWithShader(this.buffer.end())
         RenderSystem.enableCull()
      }

      @JvmStatic
      fun `draw$lambda$1`(): ShaderInstance {
         return GameRenderer.getPositionColorShader()
      }
   }
}
