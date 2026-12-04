package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.VertexConsumer
import kotlin.jvm.internal.Ref.DoubleRef
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Matrix4f
import org.joml.Vector3d

public object AircraftSeekerHud {
   private final val presentation: AircraftSeekerPresentation = AircraftSeekerPresentation()

   public fun reset() {
      presentation.reset()
      AircraftSeekerSounds.INSTANCE.reset()
      AircraftHelmetSightClient.INSTANCE.reset()
   }

   internal fun angularRadiusPixels(halfAngleDeg: Double, fovYDeg: Double, screenHeight: Int): Double {
      return if (!java.lang.Double.isInfinite(halfAngleDeg)
            && !java.lang.Double.isNaN(halfAngleDeg)
            && !java.lang.Double.isInfinite(fovYDeg)
            && !java.lang.Double.isNaN(fovYDeg)
            && screenHeight > 0)
         Math.tan(Math.toRadians(RangesKt.coerceIn(halfAngleDeg, 0.25, 85.0)))
            / Math.tan(Math.toRadians(RangesKt.coerceIn(fovYDeg, 5.0, 170.0) * 0.5))
            * (screenHeight * 0.5)
         else
         0.0
   }

   public fun render(
      graphics: GuiGraphics,
      vehicle: VehicleEntity,
      seek: AircraftSeekView?,
      target: Vec3?,
      partial: Float,
      width: Int,
      height: Int,
      search: com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerHud.Search? = null
   ) {
      if (seek == null || !seek.getActiveAam()) {
         presentation.reset()
      } else if (search != null && target == null) {
         presentation.reset()
      } else {
         label338: {
            val mc: Minecraft = Minecraft.getInstance()
            val centre: Vec3 = mc.gameRenderer.getMainCamera().getPosition().add(render$axis(vehicle.getVehicleTransform(partial), 0.0, 0.0, 1.0).scale(200.0))
            var var10000: Vec3
            if (search != null) {
               var10000 = Vec3(search.getX(), search.getY(), 1.0)
            } else {
               var10000 = VectorToolKt.worldToScreen(centre)
            }

            val projectedCentre: Vec3 = var10000
            if (!(var10000.z <= 0.01)) {
               var fovYDeg: Double = var10000.x
               if (!java.lang.Double.isInfinite(var10000.x) && !java.lang.Double.isNaN(fovYDeg)) {
                  fovYDeg = var10000.y
                  if (!java.lang.Double.isInfinite(var10000.y) && !java.lang.Double.isNaN(fovYDeg)) {
                     var fittedRadius: Double
                     var innerTrackerRadius: Double
                     label184: {
                        fovYDeg = RangesKt.coerceIn((double)(mc.options.fov().get() as java.lang.Number).intValue(), 30.0, 110.0)
                        fittedRadius = if (search != null)
                           search.getRadius()
                           else
                           RangesKt.coerceIn(
                              this.angularRadiusPixels$superbwarfare(seek.getConeDegrees(), fovYDeg, height), 8.0, Math.max(width, height).toDouble() * 1.5
                           )
                        val trackerHalfAngle: Double = if (seek.getFovDegrees() > 0.0) seek.getFovDegrees() * 0.5 else 0.0
                        innerTrackerRadius = if (trackerHalfAngle > 0.0 && trackerHalfAngle < seek.getConeDegrees() * 0.85)
                           RangesKt.coerceIn(this.angularRadiusPixels$superbwarfare(trackerHalfAngle, fovYDeg, height), 5.0, fittedRadius * 0.85)
                           else
                           0.0
                        if (target != null) {
                           var10000 = VectorToolKt.worldToScreen(target)
                           if (var10000 != null) {
                              label179: {
                                 if (var10000.z > 0.01) {
                                    var i: Double = var10000.x
                                    if (!java.lang.Double.isInfinite(var10000.x) && !java.lang.Double.isNaN(i)) {
                                       i = var10000.y
                                       if (!java.lang.Double.isInfinite(var10000.y) && !java.lang.Double.isNaN(i)) {
                                          var72 = true
                                          break label179
                                       }
                                    }
                                 }

                                 var72 = false
                              }

                              var10000 = if (var72) var10000 else null
                              break label184
                           }
                        }

                        var10000 = null
                     }

                     val acquired: Vec3 = var10000
                     val var73: AircraftSeekerPresentation = presentation
                     var var10001: AircraftSeekView = seek
                     val var10002: Double = Util.getNanos() / 1.0E9
                     var var10003: Double = var10000.x
                     var var10004: Double = var10000.y
                     val var10005: Double = if (innerTrackerRadius > 0.0) innerTrackerRadius else fittedRadius
                     val var10006: Pair
                     if (var10000 != null) {
                        val var43: Double = var10000.y
                        val var41: Double = var10000.x
                        val var47: Pair = Pair(var10000.x, var10000.y)
                        var10001 = seek
                        var10003 = var41
                        var10004 = var43
                        var10006 = var47
                     } else {
                        var10006 = null
                     }

                     val circle: AircraftSeekerPresentation.Circle = var73.circle(var10001, var10002, var10003, var10004, var10005, var10006)
                     val var52: Int = if (seek.getReady()) -8323180 else -536874576
                     val outerColor: Int = if (seek.getReady()) -2139029612 else -1996492368
                     var var54: Vec3 = null
                     graphics.enableScissor(0, 0, width, height)

                     try {
                        if (SetsKt.setOf(new java.lang.String[]{"ANTI_RADIATION", "GROUND_INFRARED"}).contains(seek.getGuidanceMode())) {
                           val var59: Double = circle.getRadius()
                           val var63: java.util.List = CollectionsKt.listOf(
                              new Vec3[]{
                                 Vec3(circle.getX() - var59, circle.getY() - var59, 1.0),
                                 Vec3(circle.getX() + var59, circle.getY() - var59, 1.0),
                                 Vec3(circle.getX() + var59, circle.getY() + var59, 1.0),
                                 Vec3(circle.getX() - var59, circle.getY() + var59, 1.0)
                              }
                           )
                           var var68: Int = 0

                           for (int var69 = points.size(); i < var69; i++) {
                              this.line$superbwarfare(graphics, var63.get(var68) as Vec3, var63.get((var68 + 1) % 4) as Vec3, width, height, var52)
                           }
                        } else {
                           if (innerTrackerRadius > 0.0 && search == null) {
                              var var57: Vec3 = null
                              val angle: AircraftSeekerPresentation.Circle = AircraftSeekerPresentation.Circle(
                                 projectedCentre.x, projectedCentre.y, fittedRadius
                              )

                              for (int i = 0; i < 97; i++) {
                                 val coords: Pair = angle.point(i.toDouble() * Math.PI * 2.toDouble() / 96.toDouble())
                                 val pt: Vec3 = Vec3(
                                    (coords.getFirst() as java.lang.Number).doubleValue(), (coords.getSecond() as java.lang.Number).doubleValue(), 1.0
                                 )
                                 if (var57 != null) {
                                    this.line$superbwarfare(graphics, var57, pt, width, height, outerColor)
                                 }

                                 var57 = pt
                              }
                           }

                           for (int i = 0; i < 97; i++) {
                              val var66: Pair = circle.point(var58.toDouble() * Math.PI * 2.toDouble() / 96.toDouble())
                              val point: Vec3 = Vec3(
                                 (var66.getFirst() as java.lang.Number).doubleValue(), (var66.getSecond() as java.lang.Number).doubleValue(), 1.0
                              )
                              if (var54 != null) {
                                 this.line$superbwarfare(graphics, var54, point, width, height, var52)
                              }

                              var54 = point
                           }
                        }

                        if (acquired != null && seek.getReady() && 0.0 <= acquired.x && acquired.x <= width && 0.0 <= acquired.y && acquired.y <= height) {
                           graphics.drawCenteredString(mc.font, "LOCK", acquired.x.toInt(), acquired.y.toInt() + 13, var52)
                        }
                     } catch (var48: java.lang.Throwable) {
                        graphics.disableScissor()
                     }

                     graphics.disableScissor()
                  }
               }
            }
         }
      }
   }

   internal fun line(g: GuiGraphics, a: Vec3, b: Vec3, width: Int, height: Int, color: Int) {
      val dx: Double = b.x - a.x
      val dy: Double = b.y - a.y
      val low: DoubleRef = DoubleRef()
      val high: DoubleRef = DoubleRef()
      high.element = 1.0
      if (line$clip(high, low, -dx, a.x)
         && line$clip(high, low, dx, width.toDouble() - a.x)
         && line$clip(high, low, -dy, a.y)
         && line$clip(high, low, dy, height.toDouble() - a.y)) {
         val x: Double = a.x + low.element * dx
         val y: Double = a.y + low.element * dy
         val sx: Double = (high.element - low.element) * dx
         val sy: Double = (high.element - low.element) * dy
         val length: Double = Math.hypot(sx, (high.element - low.element) * dy)
         if (!(length < 0.01)) {
            val ox: Double = -sy / length * 0.3
            val oy: Double = sx / length * 0.3
            val buffer: VertexConsumer = g.bufferSource().getBuffer(RenderType.gui())
            val matrix: Matrix4f = g.pose().last().pose()
            line$vertex(buffer, matrix, color, x + ox, y + oy)
            line$vertex(buffer, matrix, color, x + sx + ox, y + sy + oy)
            line$vertex(buffer, matrix, color, x + sx - ox, y + sy - oy)
            line$vertex(buffer, matrix, color, x - ox, y - oy)
         }
      }
   }

   @JvmStatic
   fun `render$axis`(transform: Matrix4d, x: Double, y: Double, z: Double): Vec3 {
      val v: Vector3d = transform.transformDirection(Vector3d(x, y, z)).normalize()
      return Vec3(v.x, v.y, v.z)
   }

   @JvmStatic
   fun `line$clip`(high: DoubleRef, low: DoubleRef, p: Double, q: Double): Boolean {
      if (Math.abs(p) < 1.0E-9) {
         return q >= 0.0
      } else {
         val r: Double = q / p
         if (p < 0.0) {
            if (r > high.element) {
               return false
            }

            low.element = Math.max(low.element, r)
         } else {
            if (r < low.element) {
               return false
            }

            high.element = Math.min(high.element, r)
         }

         return true
      }
   }

   @JvmStatic
   fun `line$vertex`(buffer: VertexConsumer, matrix: Matrix4f, `$color`: Int, px: Double, py: Double) {
      buffer.vertex(matrix, px.toFloat(), py.toFloat(), 0.0F)
         .color(`$color` ushr 16 and 255, `$color` ushr 8 and 255, `$color` and 255, `$color` ushr 24 and 255)
         .endVertex()
   }

   public data class Search(x: Double, y: Double, radius: Double) {
      public final val x: Double
      public final val y: Double
      public final val radius: Double

      init {
         this.x = x
         this.y = y
         this.radius = radius
      }

      public operator fun component1(): Double {
         return this.x
      }

      public operator fun component2(): Double {
         return this.y
      }

      public operator fun component3(): Double {
         return this.radius
      }

      public fun copy(x: Double = this.x, y: Double = this.y, radius: Double = this.radius): com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerHud.Search {
         return AircraftSeekerHud.Search(x, y, radius)
      }

      public override fun toString(): String {
         return "Search(x=${this.x}, y=${this.y}, radius=${this.radius})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.x) * 31 + java.lang.Double.hashCode(this.y)) * 31 + java.lang.Double.hashCode(this.radius)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftSeekerHud.Search) {
            return false
         } else {
            val var2: AircraftSeekerHud.Search = other as AircraftSeekerHud.Search
            if (java.lang.Double.compare(this.x, (other as AircraftSeekerHud.Search).x) != 0) {
               return false
            } else if (java.lang.Double.compare(this.y, var2.y) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.radius, var2.radius) == 0
            }
         }
      }
   }
}
