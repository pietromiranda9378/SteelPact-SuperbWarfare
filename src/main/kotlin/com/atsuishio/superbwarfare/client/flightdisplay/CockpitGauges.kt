package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Kind
import com.atsuishio.superbwarfare.client.flightdisplay.GaugePainter.Style
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.CockpitGaugesResource.Gauge
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexSorting
import com.mojang.blaze3d.vertex.PoseStack.Pose
import java.util.ArrayList
import java.util.HashSet
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Entity
import org.apache.logging.log4j.Logger
import org.joml.Matrix4f
import org.joml.Vector3f
import org.joml.Vector3fc
import org.lwjgl.opengl.GL11

public object CockpitGauges {
   private final val LOGGER: Logger = Mod.LOGGER
   private final val ATLAS: ResourceLocation = Mod.Companion.loc("dynamic/cockpit_gauges")
   private final val CASE_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/misc/flight_display_housing.png")
   private const val GRID: Int = 9
   private const val SIZE: Int = 2304
   private final val LIVE: List<Kind>
   private final var atlas: RenderTarget?
   private final var staticPainted: Boolean
   private final var staticRequested: Boolean
   private final var liveVehicleId: Int
   private final val liveKinds: HashSet<Kind>
   private final var liveSeat: Int
   private final var failed: Boolean
   private final var logged: Boolean
   private final var lastLivePaint: Long
   private final val dials: IdentityFitCache<Gauge, com.atsuishio.superbwarfare.client.flightdisplay.CockpitGauges.Dial>
   private const val SEGMENTS: Int = 16
   private const val STATIC_SEGMENTS: Int = 12
   private const val RIM: Float = 0.16F
   private const val PROUD: Float = 0.006F

   private fun liveCell(kind: Kind): Int {
      return LIVE.indexOf(kind)
   }

   private fun stillCell(kind: Kind, style: Style): Int {
      return LIVE.size() + style.ordinal() * GaugePainter.Kind.values().length + kind.ordinal()
   }

   private fun styleOf(vehicle: VehicleEntity): Style {
      return GaugePainter.Style.Companion.of(VehicleResource.getDefault(vehicle).getId().toString())
   }

   public fun resetResources() {
      label17: {
         dials.clear()
         val old: RenderTarget = atlas
         atlas = null
         staticPainted = false
         staticRequested = false
         liveVehicleId = -1
         liveSeat = -1
         liveKinds.clear()
         failed = false
         lastLivePaint = 0L
         GaugePainter.INSTANCE.resetPeaks()
         if (old != null) {
            RenderSystem.assertOnRenderThread()

            try {
               Minecraft.getInstance().textureManager.release(ATLAS)
            } catch (var3: java.lang.Throwable) {
               old.destroyBuffers()
            }

            old.destroyBuffers()
         }
      }
   }

   public fun renderTick(partialTick: Float) {
      if (!failed) {
         if (staticRequested && !staticPainted) {
            try {
               var var10000: RenderTarget = atlas
               if (atlas == null) {
                  val gauges: RenderTarget = this.create()
                  atlas = gauges
                  var10000 = gauges
               }

               this.paint(var10000, true, CockpitGauges::renderTick$lambda$4)
               staticPainted = true
               LOGGER.info("Cockpit gauge faces painted")
            } catch (var23: java.lang.Throwable) {
               failed = true
               LOGGER.error("Cockpit gauges failed; disabled for this session", var23)
               return
            }
         }

         if (BvpSettingsConfig.instrumentsStatic()) {
            liveVehicleId = -1
         } else {
            val var24: Minecraft = Minecraft.getInstance()
            val seat: Entity = if (var24.player != null) var24.player.getVehicle() else null
            val var48: VehicleEntity = seat as? VehicleEntity
            if ((seat as? VehicleEntity) == null) {
               val var28: CockpitGauges = this
               liveVehicleId = -1
            } else {
               val vehicle: VehicleEntity = var48
               if (this.gauges(var48) == null) {
                  val var31: CockpitGauges = this
                  liveVehicleId = -1
               } else if (!var48.isWreck() && staticPainted) {
                  val var26: Int = FlightDisplayState.Companion.crewSeat(var48)
                  var rwr: java.util.Collection = ArrayList()

                  val var25: Array<DefaultVehicleResource.CockpitGaugesResource.Gauge>
                  for (Object element$iv$iv : var25) {
                     if (((DefaultVehicleResource.CockpitGaugesResource.Gauge)it).seat == var26) {
                        rwr.add(it)
                     }
                  }

                  var now: java.lang.Iterable = rwr as java.util.List
                  rwr = ArrayList()

                  for (Object element$iv$iv$iv : now) {
                     val var50: GaugePainter.Kind = GaugePainter.Kind.Companion.of((var15 as DefaultVehicleResource.CockpitGaugesResource.Gauge).kind)
                     if (var50 != null) {
                        rwr.add(var50)
                     }
                  }

                  now = rwr as java.util.List
                  rwr = ArrayList()

                  for (Object element$iv$ivx : now) {
                     if ((`element$iv$ivx` as GaugePainter.Kind).getLive()) {
                        rwr.add(`element$iv$ivx`)
                     }
                  }

                  val var27: java.util.Set = CollectionsKt.toSet(rwr as java.util.List)
                  if (var27.isEmpty()) {
                     liveVehicleId = -1
                  } else {
                     val var30: Long = System.nanoTime()
                     if (liveVehicleId != var48.getId() || liveSeat != var26 || !(var27 == liveKinds) || var30 - lastLivePaint >= 50000000L) {
                        lastLivePaint = var30
                        val var51: FlightDisplayState = FlightDisplayState.Companion.sample(var48, partialTick)
                        if (var51 != null) {
                           val var36: FlightDisplayState = var51
                           val var39: RwrDisplayState = if (var27.contains(GaugePainter.Kind.RWR))
                              RwrDisplayState.Companion.sample(var48, partialTick)
                              else
                              RwrDisplayState.STILL
                           if (liveVehicleId != var48.getId()) {
                              GaugePainter.INSTANCE.resetPeaks()
                           }

                           try {
                              if (atlas == null) {
                                 return
                              }

                              this.paint(atlas, false, CockpitGauges::renderTick$lambda$11)
                              liveKinds.clear()
                              liveKinds.addAll(var27)
                              liveVehicleId = vehicle.getId()
                              liveSeat = var26
                              if (!logged) {
                                 logged = true
                                 LOGGER.info("Live cockpit gauges active for {}: {}", VehicleResource.getDefault(vehicle).getId(), var27)
                              }
                           } catch (var22: java.lang.Throwable) {
                              failed = true
                              LOGGER.error("Cockpit gauges failed; disabled for this session", var22)
                           }
                        }
                     }
                  }
               } else {
                  liveVehicleId = -1
               }
            }
         }
      }
   }

   private fun gauges(vehicle: VehicleEntity): Array<Gauge>? {
      val var10000: DefaultVehicleResource.CockpitGaugesResource = VehicleResource.getDefault(vehicle).getCockpitGauges()
      if (var10000 == null) {
         return null
      } else if (!(var10000.frame == "VEHICLE_LOCAL_BLOCKS")) {
         return null
      } else {
         return if (var10000.gauges != null) (if (var10000.gauges.length != 0) var10000.gauges else null) else null
      }
   }

   public fun render(vehicle: VehicleEntity, poseStack: PoseStack, buffers: MultiBufferSource, packedLight: Int) {
      if (!failed) {
         if (this.gauges(vehicle) != null) {
            if (!staticPainted) {
               staticRequested = true
            } else {
               var var24: Boolean
               label76: {
                  if (liveVehicleId == vehicle.getId()) {
                     val var23: LocalPlayer = Minecraft.getInstance().player
                     if ((if (var23 != null) var23.getVehicle() else null) === vehicle) {
                        var24 = true
                        break label76
                     }
                  }

                  var24 = false
               }

               val isLive: Boolean = var24
               val pose: Pose = poseStack.last()
               val faces: VertexConsumer = buffers.getBuffer(RenderType.text(ATLAS))
               val style: GaugePainter.Style = this.styleOf(vehicle)
               val lean: Boolean = BvpSettingsConfig.instrumentsStatic()
               val segments: Int = if (lean) 12 else 16

               val list: Array<DefaultVehicleResource.CockpitGaugesResource.Gauge>
               for (DefaultVehicleResource.CockpitGaugesResource.Gauge gauge : list) {
                  val var25: GaugePainter.Kind = GaugePainter.Kind.Companion.of(gauge.kind)
                  if (var25 != null) {
                     val var26: CockpitGauges.Dial = dials.get(gauge)
                     if (var26 != null) {
                        val cell: Int = if (isLive && gauge.seat == liveSeat && liveKinds.contains(var25))
                           this.liveCell(var25)
                           else
                           this.stillCell(var25, style)
                        val var10002: Matrix4f = pose.pose()
                        this.face(faces, var10002, var26, cell, segments)
                     }
                  }
               }

               val var18: VertexConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(CASE_TEXTURE))

               for (DefaultVehicleResource.CockpitGaugesResource.Gauge gaugex : list) {
                  if (GaugePainter.Kind.Companion.of(gaugex.kind) != null) {
                     val var27: CockpitGauges.Dial = dials.get(gaugex)
                     if (var27 != null) {
                        this.case(var18, pose, var27, packedLight, segments, !lean)
                     }
                  }
               }
            }
         }
      }
   }

   private fun face(
      consumer: VertexConsumer,
      matrix: Matrix4f,
      d: com.atsuishio.superbwarfare.client.flightdisplay.CockpitGauges.Dial,
      cell: Int,
      segments: Int
   ) {
      val u0: Float = (cell % 9).toFloat() / 9
      val v0: Float = (cell / 9).toFloat() / 9
      val du: Float = 0.11111111F
      val r: Float = d.getRadius()
      val lift: Float = 0.001F

      for (int k = 0; k < segments; k++) {
         val a0: Double = k * 2 * Math.PI / segments
         val a1: Double = (k + 1) * 2 * Math.PI / segments
         val x0: Float = (float)(Math.cos(a0) * r)
         val y0: Float = (float)(Math.sin(a0) * r)
         val x1: Float = (float)(Math.cos(a1) * r)
         val y1: Float = (float)(Math.sin(a1) * r)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x0, y0)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x1, y1)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x1, y1)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, x0, y0)
         face$emit(d, lift, u0, r, du, v0, consumer, matrix, 0.0F, 0.0F)
      }
   }

   private fun case(
      consumer: VertexConsumer,
      pose: Pose,
      d: com.atsuishio.superbwarfare.client.flightdisplay.CockpitGauges.Dial,
      light: Int,
      segments: Int,
      walls: Boolean
   ) {
      val r: Float = d.getRadius()
      val outer: Float = r * 1.16F

      for (int k = 0; k < segments; k++) {
         val a0: Double = k * 2 * Math.PI / segments
         val a1: Double = (k + 1) * 2 * Math.PI / segments
         val c0: Float = Math.cos(a0).toFloat()
         val s0: Float = Math.sin(a0).toFloat()
         val c1: Float = Math.cos(a1).toFloat()
         val s1: Float = Math.sin(a1).toFloat()
         this.quad(
            consumer,
            pose,
            d.point(c0 * r, s0 * r, -0.006F),
            d.point(c0 * outer, s0 * outer, -0.006F),
            d.point(c1 * outer, s1 * outer, -0.006F),
            d.point(c1 * r, s1 * r, -0.006F),
            Vector3f(d.getNormal() as Vector3fc),
            light,
            0.1F
         )
         if (walls) {
            val nIn: Vector3f = Vector3f(d.getRight() as Vector3fc)
               .mul(-(c0 + c1) / 2.toFloat())
               .add(Vector3f(d.getUp() as Vector3fc).mul(-(s0 + s1) / 2.toFloat()) as Vector3fc)
            var var10003: Vector3f = d.point(c0 * r, s0 * r, -0.006F)
            var var10004: Vector3f = d.point(c1 * r, s1 * r, -0.006F)
            var var10005: Vector3f = d.point(c1 * r, s1 * r, 0.0F)
            var var10006: Vector3f = d.point(c0 * r, s0 * r, 0.0F)
            this.quad(consumer, pose, var10003, var10004, var10005, var10006, nIn, light, 0.06F)
            val nOut: Vector3f = Vector3f(nIn as Vector3fc).negate()
            var10003 = d.point(c0 * outer, s0 * outer, -0.006F)
            var10004 = d.point(c0 * outer, s0 * outer, d.getDepth())
            var10005 = d.point(c1 * outer, s1 * outer, d.getDepth())
            var10006 = d.point(c1 * outer, s1 * outer, -0.006F)
            this.quad(consumer, pose, var10003, var10004, var10005, var10006, nOut, light, 0.09F)
         }
      }
   }

   private fun quad(consumer: VertexConsumer, pose: Pose, a: Vector3f, b: Vector3f, c: Vector3f, e: Vector3f, normal: Vector3f, light: Int, grey: Float) {
      val n: Vector3f = pose.normal().transform(Vector3f(normal as Vector3fc).normalize())
      val uv: Array<FloatArray> = new float[][]{{0.0F, 0.0F}, {0.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}}
      val var18: Int = RangesKt.coerceIn((int)(grey * 255.toFloat() / 0.2F), 0, 255)
      val var14: Array<Vector3f> = new Vector3f[]{a, b, c, e}
      val var22: Array<Vector3f> = var14
      var var23: Int = 0

      for (int var15 = var14.length; var23 < var15; var23++) {
         consumer.vertex(pose.pose(), var22[var23].x, var22[var23].y, var22[var23].z)
            .color(var18, var18, var18, 255)
            .uv(uv[var23][0], uv[var23][1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex()
      }
   }

   private fun create(): RenderTarget {
      val target: TextureTarget = TextureTarget(2304, 2304, false, Minecraft.ON_OSX)
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F)
      target.setFilterMode(9729)
      Minecraft.getInstance().textureManager.register(ATLAS, CockpitGauges.TargetTexture(target as RenderTarget))
      return target as RenderTarget
   }

   private inline fun cell(g: GuiGraphics, index: Int, body: () -> Unit) {
      val x: Int = index % 9 * 256
      val y: Int = index / 9 * 256
      RenderSystem.enableScissor(index % 9 * 256, 2304 - index / 9 * 256 - 256, 256, 256)
      g.pose().pushPose()
      g.pose().translate(x.toFloat(), y.toFloat(), 0.0F)
      g.fill(0, 0, 256, 256, -16777216)
      body.invoke()
      g.flush()
      g.pose().popPose()
      RenderSystem.disableScissor()
   }

   private fun paint(target: RenderTarget, clear: Boolean, body: (GuiGraphics) -> Unit) {
      label31: {
         val mc: Minecraft = Minecraft.getInstance()
         RenderSystem.assertOnRenderThread()
         RenderSystem.backupProjectionMatrix()
         val modelView: PoseStack = RenderSystem.getModelViewStack()
         modelView.pushPose()
         val previousScissor: Boolean = GL11.glIsEnabled(3089)

         try {
            if (clear) {
               target.clear(Minecraft.ON_OSX)
            }

            target.bindWrite(true)
            RenderSystem.setProjectionMatrix(Matrix4f().setOrtho(0.0F, 2304.0F, 2304.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z)
            modelView.setIdentity()
            modelView.translate(0.0F, 0.0F, -2000.0F)
            RenderSystem.applyModelViewMatrix()
            RenderSystem.disableDepthTest()
            RenderSystem.enableBlend()
            RenderSystem.defaultBlendFunc()
            val graphics: GuiGraphics = GuiGraphics(mc, MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()))
            body.invoke(graphics)
            graphics.flush()
         } catch (var9: java.lang.Throwable) {
            RenderSystem.disableScissor()
            if (previousScissor) {
               GL11.glEnable(3089)
            }

            modelView.popPose()
            RenderSystem.applyModelViewMatrix()
            RenderSystem.restoreProjectionMatrix()
            RenderSystem.enableDepthTest()
            mc.getMainRenderTarget().bindWrite(true)
         }

         RenderSystem.disableScissor()
         if (previousScissor) {
            GL11.glEnable(3089)
         }

         modelView.popPose()
         RenderSystem.applyModelViewMatrix()
         RenderSystem.restoreProjectionMatrix()
         RenderSystem.enableDepthTest()
         mc.getMainRenderTarget().bindWrite(true)
      }
   }

   @JvmStatic
   fun `dials$lambda$1`(it: DefaultVehicleResource.CockpitGaugesResource.Gauge): CockpitGauges.Dial {
      return CockpitGauges.Dial.Companion.of(it)
   }

   @JvmStatic
   fun `renderTick$lambda$4`(g: GuiGraphics): Unit {
      for (GaugePainter.Style style : GaugePainter.Style.values()) {
         for (GaugePainter.Kind kind : GaugePainter.Kind.values()) {
            val `this_$iv`: CockpitGauges = INSTANCE
            val `index$iv`: Int = INSTANCE.stillCell(kind, style)
            val `x$iv`: Int = `index$iv` % 9 * 256
            val `y$iv`: Int = `index$iv` / 9 * 256
            RenderSystem.enableScissor(`index$iv` % 9 * 256, 2304 - `index$iv` / 9 * 256 - 256, 256, 256)
            g.pose().pushPose()
            g.pose().translate((float)`x$iv`, (float)`y$iv`, 0.0F)
            g.fill(0, 0, 256, 256, -16777216)
            GaugePainter.paint$default(GaugePainter.INSTANCE, g, kind, FlightDisplayState.STILL, null, style, 8, null)
            g.flush()
            g.pose().popPose()
            RenderSystem.disableScissor()
         }
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderTick$lambda$11`(`$vehicle`: VehicleEntity, `$kinds`: java.util.Set, `$state`: FlightDisplayState, `$rwr`: RwrDisplayState, g: GuiGraphics): Unit {
      val style: GaugePainter.Style = INSTANCE.styleOf(`$vehicle`)

      for (GaugePainter.Kind kind : $kinds) {
         val `this_$iv`: CockpitGauges = INSTANCE
         val `index$iv`: Int = INSTANCE.liveCell(kind)
         val `x$iv`: Int = `index$iv` % 9 * 256
         val `y$iv`: Int = `index$iv` / 9 * 256
         RenderSystem.enableScissor(`index$iv` % 9 * 256, 2304 - `index$iv` / 9 * 256 - 256, 256, 256)
         g.pose().pushPose()
         g.pose().translate((float)`x$iv`, (float)`y$iv`, 0.0F)
         g.fill(0, 0, 256, 256, -16777216)
         GaugePainter.INSTANCE.paint(g, kind, `$state`, `$rwr`, style)
         g.flush()
         g.pose().popPose()
         RenderSystem.disableScissor()
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `face$emit`(
      `$d`: CockpitGauges.Dial, lift: Float, u0: Float, r: Float, du: Float, v0: Float, `$consumer`: VertexConsumer, `$matrix`: Matrix4f, x: Float, y: Float
   ) {
      val p: Vector3f = `$d`.point(x, y, -lift)
      `$consumer`.vertex(`$matrix`, p.x, p.y, p.z)
         .color(236, 236, 230, 255)
         .uv(u0 + (x / r * 0.5F + 0.5F) * du, 1.0F - (v0 + (0.5F - y / r * 0.5F) * du))
         .uv2(15728880)
         .endVertex()
   }

   @JvmStatic
   fun {
      val `$this$filter$iv`: Array<Any> = GaugePainter.Kind.values()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (((GaugePainter.Kind)`element$iv$iv`).getLive()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      LIVE = `destination$iv$iv` as MutableList<GaugePainter.Kind>
      liveVehicleId = -1
      liveKinds = new HashSet<>()
      liveSeat = -1
      dials = new IdentityFitCache<>(CockpitGauges::dials$lambda$1)
   }

   private class Dial(centre: Vector3f, normal: Vector3f, up: Vector3f, right: Vector3f, radius: Float, depth: Float) {
      public final val centre: Vector3f
      public final val normal: Vector3f
      public final val up: Vector3f
      public final val right: Vector3f
      public final val radius: Float
      public final val depth: Float

      init {
         this.centre = centre
         this.normal = normal
         this.up = up
         this.right = right
         this.radius = radius
         this.depth = depth
      }

      public fun point(x: Float, y: Float, back: Float): Vector3f {
         val var10000: Vector3f = Vector3f(this.centre as Vector3fc)
            .add(Vector3f(this.right as Vector3fc).mul(x) as Vector3fc)
            .add(Vector3f(this.up as Vector3fc).mul(y) as Vector3fc)
            .sub(Vector3f(this.normal as Vector3fc).mul(back) as Vector3fc)
         return var10000
      }

            public companion object {
         public fun of(d: Gauge): com.atsuishio.superbwarfare.client.flightdisplay.CockpitGauges.Dial? {
            var var10000: Vector3f = this.vec(d.center)
            if (var10000 == null) {
               return null
            } else {
               var10000 = this.vec(d.normal)
               if (var10000 != null) {
                  var10000 = if (var10000.lengthSquared() > 1.0E-6F) var10000 else null
                  if (var10000 != null) {
                     var10000 = var10000.normalize()
                     if (var10000 != null) {
                        var10000 = this.vec(d.up)
                        if (var10000 == null) {
                           return null
                        }

                        val var10: Vector3f = var10000.sub(Vector3f(var10000 as Vector3fc).mul(var10000.dot(var10000 as Vector3fc)) as Vector3fc)
                        var10000 = if (var10.lengthSquared() > 1.0E-6F) var10 else null
                        if (var10000 != null) {
                           var10000 = var10000.normalize()
                           if (var10000 != null) {
                              if (d.diameter > 0.01 && d.diameter < 0.5) {
                                 val r: Vector3f = Vector3f(var10000 as Vector3fc).cross(var10000 as Vector3fc).normalize()
                                 return CockpitGauges.Dial(
                                    var10000, var10000, var10000, r, (d.diameter / 2).toFloat(), RangesKt.coerceIn(d.depth.toFloat(), 0.004F, 0.1F)
                                 )
                              }

                              return null
                           }
                        }

                        return null
                     }
                  }
               }

               return null
            }
         }

         private fun vec(a: DoubleArray?): Vector3f? {
            if (a != null) {
               var var18: Boolean
               label47: {
                  if (a.length == 3) {
                     val `$this$all$iv`: DoubleArray = a
                     var var8: Int = 0
                     val var9: Int = a.length

                     while (true) {
                        if (var8 >= var9) {
                           var18 = true
                           break
                        }

                        if (java.lang.Double.isInfinite(`$this$all$iv`[var8]) || java.lang.Double.isNaN(`$this$all$iv`[var8])) {
                           var18 = false
                           break
                        }

                        var8++
                     }

                     if (var18) {
                        var18 = true
                        break label47
                     }
                  }

                  var18 = false
               }

               val var2: DoubleArray = if (var18) a else null
               if ((if (var18) a else null) != null) {
                  return Vector3f(-(var2.toFloat()[0]), var2.toFloat()[1], -(var2.toFloat()[2]))
               }
            }

            return null
         }
      }
   }

   private class TargetTexture(target: RenderTarget) : AbstractTexture {
      private final val target: RenderTarget

      init {
         this.target = target
      }

      public open fun getId(): Int {
         return this.target.getColorTextureId()
      }

      public open fun load(manager: ResourceManager) {
      }

      public open fun releaseId() {
      }

      public open fun setFilter(blur: Boolean, mipmap: Boolean) {
         GlStateManager._bindTexture(this.getId())
         GlStateManager._texParameter(3553, 10241, 9729)
         GlStateManager._texParameter(3553, 10240, 9729)
      }
   }
}
