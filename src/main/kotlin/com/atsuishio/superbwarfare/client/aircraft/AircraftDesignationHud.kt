package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.PoseStack
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.phys.Vec3

internal object AircraftDesignationHud {
   private const val RED: Int = -54485
   private const val HALF_GUI: Double = 5.0
   private const val EDGE_GUI: Double = 8.0

   public fun geometry(guiScale: Double): com.atsuishio.superbwarfare.client.aircraft.AircraftDesignationHud.Geometry {
      val var6: java.lang.Double = guiScale
      val it: Double = var6.doubleValue()
      val var10000: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it) && it >= 1.0) var6 else null
      val scale: Double = var10000 ?: 1.0
      val frame: Int = RangesKt.coerceAtLeast((scale / 2.0).toInt(), 1)
      return AircraftDesignationHud.Geometry(MathKt.roundToInt(5.0 * scale), frame, frame)
   }

   public fun render(graphics: GuiGraphics, points: List<Vec3>, width: Int, height: Int) {
      if (!points.isEmpty()) {
         val mc: Minecraft = Minecraft.getInstance()
         val scale: Double = mc.getWindow().getGuiScale()
         val g: AircraftDesignationHud.Geometry = this.geometry(scale)
         val numbered: Boolean = points.size() > 1
         val `$this$forEachIndexed$iv`: java.lang.Iterable = points
         var `index$iv`: Int = 0

         for (Object item$iv : $this$forEachIndexed$iv) {
            val var15: Int = `index$iv`++
            if (var15 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val p: Vec3 = VectorToolKt.worldToScreen(`item$iv` as Vec3)
            var var20: Double = p.x
            if (!java.lang.Double.isInfinite(p.x) && !java.lang.Double.isNaN(var20)) {
               var20 = p.y
               if (!java.lang.Double.isInfinite(p.y) && !java.lang.Double.isNaN(var20)) {
                  var20 = p.z
                  if (!java.lang.Double.isInfinite(p.z)
                     && !java.lang.Double.isNaN(var20)
                     && !(p.z <= 1.0E-4)
                     && 8.0 <= p.x
                     && p.x <= width - 8.0
                     && 8.0 <= p.y
                     && p.y <= height - 8.0) {
                     val pose: PoseStack = graphics.pose()
                     pose.pushPose()
                     pose.translate(p.x, p.y, 0.0)
                     pose.scale((1.0 / scale).toFloat(), (1.0 / scale).toFloat(), 1.0F)
                     val h: Int = g.getHalf()
                     val t: Int = g.getFrame()
                     graphics.fill(-h, -h, h, -h + t, -54485)
                     graphics.fill(-h, h - t, h, h, -54485)
                     graphics.fill(-h, -h + t, -h + t, h - t, -54485)
                     graphics.fill(h - t, -h + t, h, h - t, -54485)
                     graphics.fill(-g.getDot(), -g.getDot(), g.getDot(), g.getDot(), -54485)
                     pose.popPose()
                     if (numbered) {
                        pose.pushPose()
                        pose.translate(p.x, p.y - g.getHalf().toDouble() / scale - 2.0 - mc.font.lineHeight.toDouble(), 0.0)
                        graphics.drawCenteredString(mc.font, java.lang.String.valueOf(var15 + 1), 0, 0, -54485)
                        pose.popPose()
                     }
                  }
               }
            }
         }
      }
   }

   public data class Geometry(half: Int, frame: Int, dot: Int) {
      public final val half: Int
      public final val frame: Int
      public final val dot: Int

      init {
         this.half = half
         this.frame = frame
         this.dot = dot
      }

      public operator fun component1(): Int {
         return this.half
      }

      public operator fun component2(): Int {
         return this.frame
      }

      public operator fun component3(): Int {
         return this.dot
      }

      public fun copy(half: Int = this.half, frame: Int = this.frame, dot: Int = this.dot): com.atsuishio.superbwarfare.client.aircraft.AircraftDesignationHud.Geometry {
         return AircraftDesignationHud.Geometry(half, frame, dot)
      }

      public override fun toString(): String {
         return "Geometry(half=${this.half}, frame=${this.frame}, dot=${this.dot})"
      }

      public override fun hashCode(): Int {
         return (Integer.hashCode(this.half) * 31 + Integer.hashCode(this.frame)) * 31 + Integer.hashCode(this.dot)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftDesignationHud.Geometry) {
            return false
         } else {
            val var2: AircraftDesignationHud.Geometry = other as AircraftDesignationHud.Geometry
            if (this.half != (other as AircraftDesignationHud.Geometry).half) {
               return false
            } else if (this.frame != var2.frame) {
               return false
            } else {
               return this.dot == var2.dot
            }
         }
      }
   }
}
