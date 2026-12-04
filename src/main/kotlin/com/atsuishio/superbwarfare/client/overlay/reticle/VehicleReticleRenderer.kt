package com.atsuishio.superbwarfare.client.overlay.reticle

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import org.joml.Matrix4f

public object VehicleReticleRenderer {
   private const val FONT_CAP: Float = 7.0F
   private final val HALO_OFFSETS: List<Pair<Int, Int>> =
      CollectionsKt.listOf(
         new Pair[]{
            TuplesKt.to(-1, -1),
            TuplesKt.to(0, -1),
            TuplesKt.to(1, -1),
            TuplesKt.to(-1, 0),
            TuplesKt.to(1, 0),
            TuplesKt.to(-1, 1),
            TuplesKt.to(0, 1),
            TuplesKt.to(1, 1)
         }
      )
      private const val UNASSIGNED_RED: Int = -53200
   private const val UNASSIGNED_EDGE: Int = -1073741824

   public fun draw(
      g: GuiGraphics,
      family: VehicleReticleFamily,
      channel: ReticleChannel,
      x: Double,
      y: Double,
      pixelsPerUnit: Double,
      guiScale: Double,
      rangeText: String,
      zoomText: String,
      sightX: Double,
      sightY: Double,
      boreRiseUnits: Double
   ) {
      val frame: VehicleReticleGeometry.Frame = VehicleReticleGeometry.Frame(x, y, pixelsPerUnit, guiScale, boreRiseUnits)
      g.flush()
      val matrix: Matrix4f = g.pose().last().pose()
      val buffer: BufferBuilder = Tesselator.getInstance().getBuilder()
      RenderSystem.setShader(VehicleReticleRenderer::draw$lambda$0)
      RenderSystem.disableCull()
      buffer.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)
      VehicleReticleGeometry.INSTANCE.emit(family, channel, frame, VehicleReticleRenderer::draw$lambda$1)
      BufferUploader.drawWithShader(buffer.end())
      RenderSystem.enableCull()
      RenderSystem.setShader(VehicleReticleRenderer::draw$lambda$2)
      val colors: ReticleColors = family.colors(channel)

      for (ReticleMark mark : family.marks(channel)) {
         if (readout is ReticleMark.Text) {
            val var10002: java.lang.String = (readout as ReticleMark.Text).getText()
            val var10003: Double = frame.x((readout as ReticleMark.Text).getX())
            val var10004: Double = frame.y((readout as ReticleMark.Text).getY(), (readout as ReticleMark.Text).getAnchor())
            val var10009: Int = (readout as ReticleMark.Text).getInk()
            this.text(
               g,
               var10002,
               var10003,
               var10004,
               (readout as ReticleMark.Text).getSize(),
               (readout as ReticleMark.Text).getAlign(),
               pixelsPerUnit,
               guiScale,
               var10009 ?: colors.getInk(),
               colors.getHalo()
            )
         }
      }

      for (ReticleReadout readout : family.getReadouts()) {
         val var28: java.lang.String = var27.text(rangeText, zoomText)
         val var29: Double = sightX + var27.getX() * pixelsPerUnit
         val var30: Double = sightY + var27.getY() * pixelsPerUnit
         val var31: Int = var27.getInk()
         this.text(g, var28, var29, var30, var27.getSize(), var27.getAlign(), pixelsPerUnit, guiScale, var31 ?: colors.getInk(), colors.getHalo())
      }

      g.flush()
   }

   private fun text(
      g: GuiGraphics,
      value: String,
      anchorX: Double,
      anchorY: Double,
      size: Double,
      align: ReticleTextAlign,
      pixelsPerUnit: Double,
      guiScale: Double,
      ink: Int,
      halo: Int
   ) {
      val font: Font = Minecraft.getInstance().font
      val place: VehicleReticleGeometry.TextPlacement = VehicleReticleGeometry.INSTANCE
         .placeText(anchorX, anchorY, size, align, pixelsPerUnit, VehicleReticleRenderer::text$lambda$3)
      val s: Float = (float)(place.getCapHeight() / 7.0F)
      val pose: PoseStack = g.pose()
      pose.pushPose()
      pose.translate(place.getLeft(), place.getMiddleY() - place.getCapHeight() / 2.0, 0.0)
      pose.scale(s, s, 1.0F)
      val step: Float = (1.0 / guiScale / s).toFloat()

      for (Pair var22 : HALO_OFFSETS) {
         g.drawString(
            font,
            value,
            (float)(var22.component1() as java.lang.Number).intValue() * step,
            (float)(var22.component2() as java.lang.Number).intValue() * step,
            halo,
            false
         )
      }

      g.drawString(font, value, 0.0F, 0.0F, ink, false)
      pose.popPose()
   }

   public fun drawUnassigned(g: GuiGraphics, x: Float, y: Float, vehicleId: String) {
      val xi: Int = Math.round(x)
      val yi: Int = Math.round(y)

      for (Pair var12 : CollectionsKt.listOf(new Pair[]{TuplesKt.to(1, -1073741824), TuplesKt.to(0, -53200)})) {
         val edge: Int = (var12.component1() as java.lang.Number).intValue()
         val color: Int = (var12.component2() as java.lang.Number).intValue()
         g.fill(xi - 12 - edge, yi - 1 - edge, xi - 3 + edge, yi + 1 + edge, color)
         g.fill(xi + 3 - edge, yi - 1 - edge, xi + 12 + edge, yi + 1 + edge, color)
         g.fill(xi - 1 - edge, yi - 12 - edge, xi + 1 + edge, yi - 3 + edge, color)
         g.fill(xi - 1 - edge, yi + 3 - edge, xi + 1 + edge, yi + 12 + edge, color)
      }

      val var11: Font = Minecraft.getInstance().font
      val var13: java.lang.String = "NO RETICLE: $vehicleId"
      g.drawString(var11, var13, xi - var11.width(var13) / 2, yi + 16, -53200, true)
   }

   @JvmStatic
   fun `draw$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   @JvmStatic
   fun `draw$lambda$1`(`$buffer`: BufferBuilder, `$matrix`: Matrix4f, vx: Double, vy: Double, color: Int) {
      `$buffer`.vertex(`$matrix`, vx.toFloat(), vy.toFloat(), 0.0F)
         .color(color shr 16 and 255, color shr 8 and 255, color and 255, color ushr 24 and 255)
         .endVertex()
   }

   @JvmStatic
   fun `draw$lambda$2`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }

   @JvmStatic
   fun `text$lambda$3`(`$font`: Font, `$value`: java.lang.String, cap: Double): Double {
      return `$font`.width(`$value`) * cap / 7.0F
   }
}
