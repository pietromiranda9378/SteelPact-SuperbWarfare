package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudDamage
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudLayoutProvider
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.ArrayList
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.Mth

public object GroundVehicleStatusHud {
   private final var lastDiagnosticVehicle: Int = -1
   private final var lastDiagnosticTick: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun auxiliaryY(height: Int, row: Int): Int {
      return height - 58 + row * 12
   }

   @JvmStatic
   public fun textWidth(width: Int): Int {
      return Math.min(104, width - 24)
   }

   public fun render(g: GuiGraphics, v: VehicleEntity, partial: Float, width: Int, height: Int) {
      val font: Font = Minecraft.getInstance().font
      val size: Int = RangesKt.coerceIn((int)(height.toFloat() * 0.18F), 52, 84)
      val cx: Int = 12 + size / 2
      val cy: Int = height - 68 - size / 2
      val radius: Int = size / 2
      var pose: Int = -(size / 2)
      if (-(size / 2) <= radius) {
         while (true) {
            val scale: Int = Math.sqrt.toInt()((radius * radius - pose * pose).toDouble())
            g.fill(cx - scale, cy + pose, cx + scale + 1, cy + pose + 1, 1881156409)
            if (pose == radius) {
               break
            }

            pose++
         }
      }

      val var41: PoseStack = g.pose()
      var41.pushPose()
      var41.translate(cx.toDouble(), cy.toDouble(), 0.0)
      var41.scale(size.toFloat() / 40.0F, size.toFloat() / 40.0F, 1.0F)
      var41.pushPose()
      var41.mulPose(Axis.ZP.rotationDegrees(Mth.rotLerp(partial, v.getTurretYRotO(), v.getTurretYRot())))
      val hull: VehicleHullRaster.Image = GroundVehicleHullHud.INSTANCE.draw(g, v)
      val labels: ArrayList = ArrayList()
      if (hull != null) {
         var var76: java.util.List
         label204: {
            val var10000: VehicleModuleHudLayoutProvider = v as? VehicleModuleHudLayoutProvider
            if ((v as? VehicleModuleHudLayoutProvider) != null) {
               var76 = var10000.vehicleModuleHudLayout(partial)
               if (var76 != null) {
                  break label204
               }
            }

            var76 = NativeVehicleModuleHudLayout.INSTANCE.sample(v, partial)
         }

         val tick: Long = v.level().getGameTime()
         val capture: Boolean = EliteDiagnostics.isClientEnabled()
            && (lastDiagnosticVehicle != v.getId() || tick - lastDiagnosticTick >= 20L || tick < lastDiagnosticTick)
         if (capture) {
            lastDiagnosticVehicle = v.getId()
            lastDiagnosticTick = tick
            EliteDiagnostics.record(v, "ground_hud", "module_layout", "count", var76.size())
         }

         val `$this$sortedByDescending$iv`: java.lang.Iterable = var76
         val x: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            if (VehicleModuleFootprints.INSTANCE.hasFootprint(x as VehicleModuleHudMarker)) {
               x.add(x)
            }
         }

         for (VehicleModuleHudMarker marker : CollectionsKt.sortedWith(
            (java.util.List)destination$iv$iv, new GroundVehicleStatusHud$render$$inlined$sortedByDescending$1(hull)
         )) {
            val placed: VehicleModuleHudDamage = VehicleModuleHudDamage.Companion.from(var51.getHealth())
            VehicleModuleFootprints.INSTANCE.draw(g, var51, hull, placed.getFill(), placed.getOutline(), placed.getDestroyed())
            val var58: Pair = VehicleModuleFootprints.INSTANCE.centre(var51, hull)
            val var61: Double = (var58.component1() as java.lang.Number).doubleValue()
            val var68: Double = (var58.component2() as java.lang.Number).doubleValue()
            labels.add(Triple(VehicleModuleFootprints.INSTANCE.label(var51), var61, var68))
            if (capture) {
               EliteDiagnostics.record(
                  v,
                  "ground_hud",
                  "module_outline",
                  "module",
                  var51.getId(),
                  "kind",
                  var51.getKind(),
                  "polygons",
                  var51.getFootprints().size(),
                  "label_x",
                  var61,
                  "label_y",
                  var68,
                  "color",
                  placed
               )
            }
         }

         val speed: java.util.List
         for (VehicleModuleHudMarker markerx : speed) {
            if (!VehicleModuleFootprints.INSTANCE.hasFootprint(markerx)) {
               var var54: Double = markerx.getModelX()
               if (!java.lang.Double.isInfinite(var54) && !java.lang.Double.isNaN(var54)) {
                  var54 = markerx.getModelZ()
                  if (!java.lang.Double.isInfinite(var54) && !java.lang.Double.isNaN(var54)) {
                     val var56: java.util.List = VehicleSystemGlyphs.INSTANCE.module(markerx.getKind())
                     val var59: Int = MathKt.roundToInt(hull.hudX(markerx.getModelX())) - (var56.get(0) as java.lang.String).length() / 2
                     val var62: Boolean = markerx.getKind() === VehicleModuleHudKind.TRACK
                     if (var62) {
                        var var64: Double = markerx.getModelMinZ()
                        if (java.lang.Double.isInfinite(var64) || java.lang.Double.isNaN(var64)) {
                           continue
                        }

                        var64 = markerx.getModelMaxZ()
                        if (java.lang.Double.isInfinite(var64) || java.lang.Double.isNaN(var64) || markerx.getModelMaxZ() <= markerx.getModelMinZ()) {
                           continue
                        }
                     }

                     val yx: Int = if (var62)
                        Math.floor.toInt()(hull.hudY(markerx.getModelMinZ()))
                        else
                        MathKt.roundToInt(hull.hudY(markerx.getModelZ())) - var56.size() / 2
                     val var69: Int = if (var62) Math.ceil.toInt()(hull.hudY(markerx.getModelMaxZ())) else yx + var56.size()
                     val var71: VehicleModuleHudDamage = VehicleModuleHudDamage.Companion.from(markerx.getHealth())
                     if (var62) {
                        VehicleSystemGlyphs.INSTANCE.drawTrack(g, var59, yx, var69, var71.getFill(), var71.getOutline())
                     } else {
                        VehicleSystemGlyphs.INSTANCE.drawModule(g, var56, var59, yx, var71.getFill(), var71.getOutline())
                     }

                     if (capture) {
                        EliteDiagnostics.record(
                           v,
                           "ground_hud",
                           "module_marker",
                           "module",
                           markerx.getId(),
                           "kind",
                           markerx.getKind(),
                           "model_x",
                           markerx.getModelX(),
                           "model_z",
                           markerx.getModelZ(),
                           "hud_x",
                           var59,
                           "hud_y",
                           yx,
                           "model_min_z",
                           markerx.getModelMinZ(),
                           "model_max_z",
                           markerx.getModelMaxZ(),
                           "hud_bottom",
                           var69,
                           "health",
                           markerx.getHealth().getHealth(),
                           "maximum",
                           markerx.getHealth().getMaximum(),
                           "destroyed",
                           markerx.getHealth().getDestroyed(),
                           "color",
                           var71
                        )
                     }
                  }
               }
            }
         }
      }

      var41.popPose()
      if (!labels.isEmpty()) {
         val var43: Double = Math.toRadians(Mth.rotLerp.toDouble()(partial, v.getTurretYRotO(), v.getTurretYRot()))
         val c: Double = Math.cos(var43)
         val var46: Double = Math.sin(var43)
         val var53: Float = 0.42F
         val var57: ArrayList = ArrayList()
         var var80: java.util.Iterator = labels.iterator()
         val var60: java.util.Iterator = var80

         while (var60.hasNext()) {
            var80 = (java.util.Iterator)var60.next()
            val var63: Triple = var80 as Triple
            val var67: java.lang.String = (var80 as Triple).component1() as java.lang.String
            val xx: Double = ((var80 as Triple).component2() as java.lang.Number).doubleValue()
            val yxx: Double = (var63.component3() as java.lang.Number).doubleValue()
            val rx: Float = (xx * c - yxx * var46).toFloat()
            val ry: Float = (xx * var46 + yxx * c).toFloat()
            val w: Float = font.width(var67) * var53
            val box: FloatArray = new float[]{rx - w / 2 - 0.5F, ry - 8 * var53 / 2 - 0.5F, rx + w / 2 + 0.5F, ry + 8 * var53 / 2 + 0.5F}
            val var75: java.lang.Iterable = var57
            var var82: Boolean
            if (var57 is java.util.Collection && (var57 as java.util.Collection).isEmpty()) {
               var82 = false
            } else {
               val var37: java.util.Iterator = var75.iterator()

               while (true) {
                  if (!var37.hasNext()) {
                     var82 = false
                     break
                  }

                  val it: FloatArray = var37.next() as FloatArray
                  if (it[0] < box[2] && box[0] < it[2] && it[1] < box[3] && box[1] < it[3]) {
                     var82 = true
                     break
                  }
               }
            }

            if (!var82) {
               var57.add(box)
               var41.pushPose()
               var41.translate(rx.toDouble(), ry.toDouble(), 0.0)
               var41.scale(var53, var53, 1.0F)
               g.drawString(font, var67, -font.width(var67) / 2, -4, -855310, true)
               var41.popPose()
            }
         }
      }

      if (v.hasTurret()) {
         g.fill(0, -20, 1, -16, -3484965)
      }

      var41.popPose()
      g.drawString(
         font,
         "SPD  ${RangesKt.coerceAtLeast.toInt()(Mth.lerp(partial.toDouble(), v.getAbsoluteSpeedO(), v.getAbsoluteSpeed()) * 72.0, 0.0)} km/h",
         12,
         auxiliaryY(height, 0),
         -855310,
         true
      )
   }
}
