package com.atsuishio.superbwarfare.client.overlay.reticle


public object VehicleReticleGeometry {
   private const val CIRCLE_SEGMENTS: Int = 96
   public const val MIN_CORE_PHYSICAL_PX: Double = 1.3
   public const val FRINGE_PHYSICAL_PX: Double = 0.7
   public const val HALO_PHYSICAL_PX: Double = 1.8

   public fun boreRiseUnits(scale: ReticleScale, elevationOffsetDegrees: Double): Double {
      if (java.lang.Double.isInfinite(elevationOffsetDegrees) || java.lang.Double.isNaN(elevationOffsetDegrees)) {
         throw IllegalArgumentException(("elevation offset is not finite: $elevationOffsetDegrees").toString())
      } else {
         val var10000: Double
         if (scale is ReticleScale.Angular) {
            var10000 = Math.toRadians(elevationOffsetDegrees) / (scale as ReticleScale.Angular).getUnit().getRadians()
         } else {
            if (scale !is ReticleScale.Screen) {
               throw NoWhenBranchMatchedException()
            }

            var10000 = 0.0
         }

         return var10000
      }
   }

   public fun pixelsPerUnit(scale: ReticleScale, screenWidth: Double, screenHeight: Double, baseFovDegrees: Double): Double {
      if (!(screenWidth > 0.0) || !(screenHeight > 0.0)) {
         throw IllegalArgumentException(("screen size must be > 0: $screenWidth x $screenHeight").toString())
      } else if (java.lang.Double.isInfinite(baseFovDegrees) || java.lang.Double.isNaN(baseFovDegrees) || !(baseFovDegrees > 0.0) || !(baseFovDegrees < 180.0)) {
         throw IllegalArgumentException(("field of view out of range: $baseFovDegrees").toString())
      } else {
         val var10000: Double
         if (scale is ReticleScale.Angular) {
            var10000 = screenHeight
               / 2.0
               / Math.tan(Math.toRadians(baseFovDegrees / (scale as ReticleScale.Angular).getRatedMagnification()) / 2.0)
               * (scale as ReticleScale.Angular).getUnit().getRadians()
         } else {
            if (scale !is ReticleScale.Screen) {
               throw NoWhenBranchMatchedException()
            }

            var10000 = Math.min(screenWidth, screenHeight) / (scale as ReticleScale.Screen).getUnitsPerScreen()
         }

         return var10000
      }
   }

   public fun coreWidth(family: VehicleReticleFamily, weight: Double, frame: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.Frame): Double {
      return Math.max(family.getStroke() * weight * frame.getPixelsPerUnit(), 1.3 / frame.getGuiScale())
   }

   public fun emit(
      family: VehicleReticleFamily,
      channel: ReticleChannel,
      frame: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.Frame,
      sink: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.VertexSink
   ) {
      val colors: ReticleColors = family.colors(channel)
      val marks: java.util.List = family.marks(channel)
      val fringe: Double = 0.7 / frame.getGuiScale()

      for (boolean halo : CollectionsKt.listOf(new java.lang.Boolean[]{true, false})) {
         val extra: Double = if (var23) 1.8 / frame.getGuiScale() else 0.0

         for (ReticleMark mark : marks) {
            val var10000: Int
            if (var23) {
               var10000 = colors.getHalo()
            } else {
               val var27: Int = mark.getInk()
               var10000 = var27 ?: colors.getInk()
            }

            val color: Int = var10000
            if (mark is ReticleMark.Line) {
               this.line(
                  frame.x((mark as ReticleMark.Line).getX0()),
                  frame.y((mark as ReticleMark.Line).getY0(), (mark as ReticleMark.Line).getAnchor()),
                  frame.x((mark as ReticleMark.Line).getX1()),
                  frame.y((mark as ReticleMark.Line).getY1(), (mark as ReticleMark.Line).getAnchor()),
                  this.coreWidth(family, (mark as ReticleMark.Line).getWeight(), frame) + extra,
                  fringe,
                  var10000,
                  sink
               )
            } else if (mark is ReticleMark.Path) {
               val var24: Double = this.coreWidth(family, (mark as ReticleMark.Path).getWeight(), frame) + extra
               val var19: IntProgression = RangesKt.step(RangesKt.until(0, (mark as ReticleMark.Path).getPoints().size() - 2) as IntProgression, 2)
               var var25: Int = var19.getFirst()
               val var26: Int = var19.getLast()
               val var22: Int = var19.getStep()
               if (var22 > 0 && var25 <= var26 || var22 < 0 && var26 <= var25) {
                  while (true) {
                     this.line(
                        frame.x((mark as ReticleMark.Path).getPoints().get(var25).doubleValue()),
                        frame.y((mark as ReticleMark.Path).getPoints().get(var25 + 1).doubleValue(), (mark as ReticleMark.Path).getAnchor()),
                        frame.x((mark as ReticleMark.Path).getPoints().get(var25 + 2).doubleValue()),
                        frame.y((mark as ReticleMark.Path).getPoints().get(var25 + 3).doubleValue(), (mark as ReticleMark.Path).getAnchor()),
                        var24,
                        fringe,
                        color,
                        sink
                     )
                     if (var25 == var26) {
                        break
                     }

                     var25 += var22
                  }
               }
            } else if (mark is ReticleMark.Circle) {
               this.ring(
                  frame.x((mark as ReticleMark.Circle).getCx()),
                  frame.y((mark as ReticleMark.Circle).getCy(), (mark as ReticleMark.Circle).getAnchor()),
                  (mark as ReticleMark.Circle).getRadius() * frame.getPixelsPerUnit(),
                  this.coreWidth(family, (mark as ReticleMark.Circle).getWeight(), frame) + extra,
                  fringe,
                  var10000,
                  sink
               )
            } else if (mark !is ReticleMark.Triangle) {
               if (mark !is ReticleMark.Text) {
                  throw NoWhenBranchMatchedException()
               }
            } else {
               val p: java.util.List = (mark as ReticleMark.Triangle).getPoints()
               val w: Double = this.coreWidth(family, 1.0, frame) + extra

               for (int i = 0; i < 3; i++) {
                  this.line(
                     frame.x((p.get(2 * i) as java.lang.Number).doubleValue()),
                     frame.y((p.get(2 * i + 1) as java.lang.Number).doubleValue(), (mark as ReticleMark.Triangle).getAnchor()),
                     frame.x((p.get(2 * ((i + 1) % 3)) as java.lang.Number).doubleValue()),
                     frame.y((p.get(2 * ((i + 1) % 3) + 1) as java.lang.Number).doubleValue(), (mark as ReticleMark.Triangle).getAnchor()),
                     w,
                     fringe,
                     color,
                     sink
                  )
               }

               if (!var23) {
                  this.triangle(
                     frame.x((p.get(0) as java.lang.Number).doubleValue()),
                     frame.y((p.get(1) as java.lang.Number).doubleValue(), (mark as ReticleMark.Triangle).getAnchor()),
                     color,
                     frame.x((p.get(2) as java.lang.Number).doubleValue()),
                     frame.y((p.get(3) as java.lang.Number).doubleValue(), (mark as ReticleMark.Triangle).getAnchor()),
                     color,
                     frame.x((p.get(4) as java.lang.Number).doubleValue()),
                     frame.y((p.get(5) as java.lang.Number).doubleValue(), (mark as ReticleMark.Triangle).getAnchor()),
                     color,
                     sink
                  )
               }
            }
         }
      }
   }

   private fun triangle(
      x0: Double,
      y0: Double,
      c0: Int,
      x1: Double,
      y1: Double,
      c1: Int,
      x2: Double,
      y2: Double,
      c2: Int,
      sink: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.VertexSink
   ) {
      sink.vertex(x0, y0, c0)
      sink.vertex(x1, y1, c1)
      sink.vertex(x2, y2, c2)
   }

   private fun strip(
      x0: Double,
      y0: Double,
      x1: Double,
      y1: Double,
      inner: Int,
      x2: Double,
      y2: Double,
      x3: Double,
      y3: Double,
      outer: Int,
      sink: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.VertexSink
   ) {
      this.triangle(x0, y0, inner, x1, y1, inner, x2, y2, outer, sink)
      this.triangle(x0, y0, inner, x2, y2, outer, x3, y3, outer, sink)
   }

   private fun line(
      x0: Double,
      y0: Double,
      x1: Double,
      y1: Double,
      width: Double,
      fringe: Double,
      color: Int,
      sink: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.VertexSink
   ) {
      val length: Double = Math.hypot(x1 - x0, y1 - y0)
      if (!(length > 0.0)) {
         throw IllegalArgumentException(("zero-length reticle segment at $x0, $y0").toString())
      } else {
         val ux: Double = (x1 - x0) / length
         val uy: Double = (y1 - y0) / length
         val nx: Double = -((y1 - y0) / length) * width / 2
         val ny: Double = ux * width / 2
         val fx: Double = -uy * fringe
         val fy: Double = ux * fringe
         val transparent: Int = color and 16777215
         this.strip(x0 + nx, y0 + ny, x1 + nx, y1 + ny, color, x1 - nx, y1 - ny, x0 - nx, y0 - ny, color, sink)
         this.strip(x0 + nx, y0 + ny, x1 + nx, y1 + ny, color, x1 + nx + fx, y1 + ny + fy, x0 + nx + fx, y0 + ny + fy, transparent, sink)
         this.strip(x1 - nx, y1 - ny, x0 - nx, y0 - ny, color, x0 - nx - fx, y0 - ny - fy, x1 - nx - fx, y1 - ny - fy, transparent, sink)
         this.strip(
            x0 - nx,
            y0 - ny,
            x0 + nx,
            y0 + ny,
            color,
            x0 + nx - ux * fringe,
            y0 + ny - uy * fringe,
            x0 - nx - ux * fringe,
            y0 - ny - uy * fringe,
            transparent,
            sink
         )
         this.strip(
            x1 + nx,
            y1 + ny,
            x1 - nx,
            y1 - ny,
            color,
            x1 - nx + ux * fringe,
            y1 - ny + uy * fringe,
            x1 + nx + ux * fringe,
            y1 + ny + uy * fringe,
            transparent,
            sink
         )
      }
   }

   private fun ring(
      x: Double,
      y: Double,
      radius: Double,
      width: Double,
      fringe: Double,
      color: Int,
      sink: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.VertexSink
   ) {
      val inner: Double = Math.max(0.0, radius - width / 2.toDouble())
      val outer: Double = radius + width / 2
      val transparent: Int = color and 16777215

      for (int i = 0; i < 96; i++) {
         val a: Double = i * 2 * Math.PI / 96
         val b: Double = (i + 1) * 2 * Math.PI / 96
         val ca: Double = Math.cos(a)
         val sa: Double = Math.sin(a)
         val cb: Double = Math.cos(b)
         val sb: Double = Math.sin(b)
         this.strip(
            x + ca * inner, y + sa * inner, x + cb * inner, y + sb * inner, color, x + cb * outer, y + sb * outer, x + ca * outer, y + sa * outer, color, sink
         )
         this.strip(
            x + ca * outer,
            y + sa * outer,
            x + cb * outer,
            y + sb * outer,
            color,
            x + cb * (outer + fringe),
            y + sb * (outer + fringe),
            x + ca * (outer + fringe),
            y + sa * (outer + fringe),
            transparent,
            sink
         )
         val inside: Double = Math.max(0.0, inner - fringe)
         this.strip(
            x + cb * inner,
            y + sb * inner,
            x + ca * inner,
            y + sa * inner,
            color,
            x + ca * inside,
            y + sa * inside,
            x + cb * inside,
            y + sb * inside,
            transparent,
            sink
         )
      }
   }

   public fun placeText(anchorX: Double, anchorY: Double, size: Double, align: ReticleTextAlign, pixelsPerUnit: Double, width: (Double) -> Double): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.TextPlacement {
      val cap: Double = size * pixelsPerUnit
      val w: Double = (width.invoke(size * pixelsPerUnit) as java.lang.Number).doubleValue()
      var var10000: Double
      switch (VehicleReticleGeometry.WhenMappings.$EnumSwitchMapping$0[align.ordinal()]) {
         case 1:
            var10000 = anchorX
            break
         case 2:
            var10000 = anchorX - w / 2
            break
         case 3:
            var10000 = anchorX - w
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return VehicleReticleGeometry.TextPlacement(var10000, anchorY, cap)
   }

      public data class Frame(centerX: Double, centerY: Double, pixelsPerUnit: Double, guiScale: Double, boreRiseUnits: Double) {
      public final val centerX: Double
      public final val centerY: Double
      public final val pixelsPerUnit: Double
      public final val guiScale: Double
      public final val boreRiseUnits: Double

      init {
         var var10000: Boolean
         label86: {
            super()
            this.centerX = centerX
            this.centerY = centerY
            this.pixelsPerUnit = pixelsPerUnit
            this.guiScale = guiScale
            this.boreRiseUnits = boreRiseUnits
            var var11: Double = this.centerX
            if (!java.lang.Double.isInfinite(this.centerX) && !java.lang.Double.isNaN(var11)) {
               var11 = this.centerY
               if (!java.lang.Double.isInfinite(this.centerY) && !java.lang.Double.isNaN(var11)) {
                  var10000 = true
                  break label86
               }
            }

            var10000 = false
         }

         if (!var10000) {
            throw IllegalArgumentException(("reticle centre is not finite: ${this.centerX}, ${this.centerY}").toString())
         } else {
            var var14: Double = this.pixelsPerUnit
            if (java.lang.Double.isInfinite(this.pixelsPerUnit) || java.lang.Double.isNaN(var14) || !(this.pixelsPerUnit > 0.0)) {
               throw IllegalArgumentException(("pixels per unit must be > 0: ${this.pixelsPerUnit}").toString())
            } else {
               var14 = this.guiScale
               if (java.lang.Double.isInfinite(this.guiScale) || java.lang.Double.isNaN(var14) || !(this.guiScale > 0.0)) {
                  throw IllegalArgumentException(("GUI scale must be > 0: ${this.guiScale}").toString())
               } else {
                  var14 = this.boreRiseUnits
                  if (java.lang.Double.isInfinite(this.boreRiseUnits) || java.lang.Double.isNaN(var14)) {
                     throw IllegalArgumentException(("bore rise is not finite: ${this.boreRiseUnits}").toString())
                  }
               }
            }
         }
      }

      public fun x(u: Double): Double {
         return this.centerX + u * this.pixelsPerUnit
      }

      public fun y(u: Double, anchor: ReticleAnchor): Double {
         return this.centerY + (if (anchor === ReticleAnchor.BORE) u - this.boreRiseUnits else u) * this.pixelsPerUnit
      }

      public operator fun component1(): Double {
         return this.centerX
      }

      public operator fun component2(): Double {
         return this.centerY
      }

      public operator fun component3(): Double {
         return this.pixelsPerUnit
      }

      public operator fun component4(): Double {
         return this.guiScale
      }

      public operator fun component5(): Double {
         return this.boreRiseUnits
      }

      public fun copy(
         centerX: Double = this.centerX,
         centerY: Double = this.centerY,
         pixelsPerUnit: Double = this.pixelsPerUnit,
         guiScale: Double = this.guiScale,
         boreRiseUnits: Double = this.boreRiseUnits
      ): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.Frame {
         return VehicleReticleGeometry.Frame(centerX, centerY, pixelsPerUnit, guiScale, boreRiseUnits)
      }

      public override fun toString(): String {
         return "Frame(centerX=${this.centerX}, centerY=${this.centerY}, pixelsPerUnit=${this.pixelsPerUnit}, guiScale=${this.guiScale}, boreRiseUnits=${this.boreRiseUnits})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (java.lang.Double.hashCode(this.centerX) * 31 + java.lang.Double.hashCode(this.centerY)) * 31
                              + java.lang.Double.hashCode(this.pixelsPerUnit)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.guiScale)
               )
               * 31
            + java.lang.Double.hashCode(this.boreRiseUnits)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleReticleGeometry.Frame) {
            return false
         } else {
            val var2: VehicleReticleGeometry.Frame = other as VehicleReticleGeometry.Frame
            if (java.lang.Double.compare(this.centerX, (other as VehicleReticleGeometry.Frame).centerX) != 0) {
               return false
            } else if (java.lang.Double.compare(this.centerY, var2.centerY) != 0) {
               return false
            } else if (java.lang.Double.compare(this.pixelsPerUnit, var2.pixelsPerUnit) != 0) {
               return false
            } else if (java.lang.Double.compare(this.guiScale, var2.guiScale) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.boreRiseUnits, var2.boreRiseUnits) == 0
            }
         }
      }
   }

   public data class TextPlacement(left: Double, middleY: Double, capHeight: Double) {
      public final val left: Double
      public final val middleY: Double
      public final val capHeight: Double

      init {
         this.left = left
         this.middleY = middleY
         this.capHeight = capHeight
      }

      public operator fun component1(): Double {
         return this.left
      }

      public operator fun component2(): Double {
         return this.middleY
      }

      public operator fun component3(): Double {
         return this.capHeight
      }

      public fun copy(left: Double = this.left, middleY: Double = this.middleY, capHeight: Double = this.capHeight): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry.TextPlacement {
         return VehicleReticleGeometry.TextPlacement(left, middleY, capHeight)
      }

      public override fun toString(): String {
         return "TextPlacement(left=${this.left}, middleY=${this.middleY}, capHeight=${this.capHeight})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.left) * 31 + java.lang.Double.hashCode(this.middleY)) * 31 + java.lang.Double.hashCode(this.capHeight)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleReticleGeometry.TextPlacement) {
            return false
         } else {
            val var2: VehicleReticleGeometry.TextPlacement = other as VehicleReticleGeometry.TextPlacement
            if (java.lang.Double.compare(this.left, (other as VehicleReticleGeometry.TextPlacement).left) != 0) {
               return false
            } else if (java.lang.Double.compare(this.middleY, var2.middleY) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.capHeight, var2.capHeight) == 0
            }
         }
      }
   }

   public fun interface VertexSink {
      public abstract fun vertex(x: Double, y: Double, color: Int) {
      }
   }
}
