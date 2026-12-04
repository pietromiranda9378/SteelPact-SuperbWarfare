package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.client.flightdisplay.DisplayDraw.Align

internal interface HudCanvas {
   public abstract fun clear(argb: Int) {
   }

   public abstract fun line(x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
   }

   public abstract fun tri(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
   }

   public abstract fun poly(xy: FloatArray, color: Int) {
   }

   public abstract fun disc(cx: Float, cy: Float, outer: Float, inner: Float, color: Int, segments: Int = ...) {
   }

   public abstract fun text(text: String, x: Float, y: Float, size: Float, color: Int, align: Align = ...) {
   }

   public open fun flush() {
   }

   public open fun tick(cx: Float, cy: Float, deg: Double, r0: Float, r1: Float, w: Float, color: Int) {
   }

   public open fun arc(cx: Float, cy: Float, outer: Float, inner: Float, startDeg: Double, endDeg: Double, color: Int, segments: Int = ...) {
   }

   public open fun dashedLine(x0: Float, y0: Float, x1: Float, y1: Float, w: Float, dash: Float, gap: Float, color: Int) {
   }

   public open fun rectOutline(x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
   }

   public open fun diamond(cx: Float, cy: Float, half: Float, color: Int) {
   }

   public open fun diamondOutline(cx: Float, cy: Float, half: Float, w: Float, color: Int) {
   }

   public open fun ring(cx: Float, cy: Float, radius: Float, w: Float, color: Int, segments: Int = ...) {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun flush(`$this`: HudCanvas) {
      }

      @JvmStatic
      fun tick(`$this`: HudCanvas, cx: Float, cy: Float, deg: Double, r0: Float, r1: Float, w: Float, color: Int) {
         val a: Double = Math.toRadians(deg)
         val sx: Float = Math.sin(a).toFloat()
         val sy: Float = -(Math.cos(a).toFloat())
         `$this`.line(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, w, color)
      }

      @JvmStatic
      fun arc(`$this`: HudCanvas, cx: Float, cy: Float, outer: Float, inner: Float, startDeg: Double, endDeg: Double, color: Int, segments: Int) {
         val span: Double = endDeg - startDeg
         if (!(Math.abs(endDeg - startDeg) < 1.0E-4)) {
            val n: Int = Math.max(2, segments)
            val inR: Float = RangesKt.coerceAtLeast(inner, 0.0F)

            for (int k = 0; k < n; k++) {
               val a0: Double = Math.toRadians(startDeg + span * k.toDouble() / n.toDouble())
               val a1: Double = Math.toRadians(startDeg + span * (k + 1).toDouble() / n.toDouble())
               val sx0: Float = Math.sin(a0).toFloat()
               val sy0: Float = -(Math.cos(a0).toFloat())
               val sx1: Float = Math.sin(a1).toFloat()
               val sy1: Float = -(Math.cos(a1).toFloat())
               if (inR <= 0.0F) {
                  `$this`.tri(cx, cy, cx + sx0 * outer, cy + sy0 * outer, cx + sx1 * outer, cy + sy1 * outer, color)
               } else {
                  `$this`.tri(cx + sx0 * inR, cy + sy0 * inR, cx + sx0 * outer, cy + sy0 * outer, cx + sx1 * outer, cy + sy1 * outer, color)
                  `$this`.tri(cx + sx0 * inR, cy + sy0 * inR, cx + sx1 * outer, cy + sy1 * outer, cx + sx1 * inR, cy + sy1 * inR, color)
               }
            }
         }
      }

      @JvmStatic
      fun dashedLine(`$this`: HudCanvas, x0: Float, y0: Float, x1: Float, y1: Float, w: Float, dash: Float, gap: Float, color: Int) {
         val dx: Float = x1 - x0
         val dy: Float = y1 - y0
         val len: Float = Math.hypot.toFloat()(dx.toDouble(), (y1 - y0).toDouble())
         if (!(len < 1.0E-4F) && !(dash <= 0.0F)) {
            val ux: Float = dx / len
            val uy: Float = dy / len
            var pos: Float = 0.0F

            for (float step = dash + RangesKt.coerceAtLeast(gap, 1.0F); pos < len; pos += step) {
               val end: Float = Math.min(pos + dash, len)
               `$this`.line(x0 + ux * pos, y0 + uy * pos, x0 + ux * end, y0 + uy * end, w, color)
            }
         }
      }

      @JvmStatic
      fun rectOutline(`$this`: HudCanvas, x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int) {
         `$this`.line(x0, y0, x1, y0, w, color)
         `$this`.line(x0, y1, x1, y1, w, color)
         `$this`.line(x0, y0, x0, y1, w, color)
         `$this`.line(x1, y0, x1, y1, w, color)
      }

      @JvmStatic
      fun diamond(`$this`: HudCanvas, cx: Float, cy: Float, half: Float, color: Int) {
         `$this`.poly(new float[]{cx, cy - half, cx + half, cy, cx, cy + half, cx - half, cy}, color)
      }

      @JvmStatic
      fun diamondOutline(`$this`: HudCanvas, cx: Float, cy: Float, half: Float, w: Float, color: Int) {
         `$this`.line(cx, cy - half, cx + half, cy, w, color)
         `$this`.line(cx + half, cy, cx, cy + half, w, color)
         `$this`.line(cx, cy + half, cx - half, cy, w, color)
         `$this`.line(cx - half, cy, cx, cy - half, w, color)
      }

      @JvmStatic
      fun ring(`$this`: HudCanvas, cx: Float, cy: Float, radius: Float, w: Float, color: Int, segments: Int) {
         `$this`.disc(cx, cy, radius + w / 2.0F, RangesKt.coerceAtLeast(radius - w / 2.0F, 0.0F), color, segments)
      }
   }
}
