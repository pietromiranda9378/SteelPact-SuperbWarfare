package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot
import com.atsuishio.superbwarfare.client.aircraft.AircraftPodView
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.google.gson.JsonObject
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexSorting
import java.util.Arrays
import java.util.UUID
import net.minecraft.client.Camera
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Matrix4f
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f

public object AircraftSensorDisplay {
   public const val WIDTH: Int = 512
   public const val HEIGHT: Int = 384
   private final val LIVE: ResourceLocation = Mod.Companion.loc("dynamic/aircraft_sensor_live")
   private final val OFF: ResourceLocation = Mod.Companion.loc("dynamic/aircraft_sensor_off")
   private final var target: RenderTarget?
   private final var offTarget: RenderTarget?
   private final var offRequested: Boolean
   private final var level: Any?
   private final var owner: UUID?
   private final val feeds: AircraftSensorFeedState<com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay.Telemetry> =
      AircraftSensorFeedState()
      private final var renderedAt: Long
   private final var renderedOwner: UUID?
   private final var failureLogged: Boolean
   private final var podLine: Vec3?
   private final var rememberedPodLocal: Vector3d?

   private fun disposeTarget(rt: RenderTarget, location: ResourceLocation) {
      run label15@{
         RenderSystem.assertOnRenderThread()

         try {
            Minecraft.getInstance().textureManager.release(location)
         } catch (var4: java.lang.Throwable) {
            rt.destroyBuffers()
         }

         rt.destroyBuffers()
      }
   }

   public fun resetResources() {
      val oldTarget: RenderTarget = target
      val oldOff: RenderTarget = offTarget
      target = null
      offTarget = null
      offRequested = false
      level = null
      owner = null
      feeds.reset()
      renderedAt = 0L
      renderedOwner = null
      failureLogged = false
      podLine = null
      rememberedPodLocal = null
      if (oldTarget != null) {
         INSTANCE.disposeTarget(oldTarget, LIVE)
      }

      if (oldOff != null) {
         INSTANCE.disposeTarget(oldOff, OFF)
      }
   }

   @JvmStatic
   public fun has(vehicle: VehicleEntity): Boolean {
      val var10000: DefaultVehicleResource.FlightDisplaysResource = VehicleResource.getDefault(vehicle).getFlightDisplays()
      val var13: Boolean
      if (var10000 != null) {
         run label42@{
            if (var10000.frame == "VEHICLE_LOCAL_BLOCKS") {
               val var11: Boolean
               if (var10000.displays == null) {
                  var11 = false
               } else {
                  val `$this$any$iv`: Array<Any> = var10000.displays
                  var var5: Int = 0
                  val var6: Int = var10000.displays.length

                  while (true) {
                     if (var5 >= var6) {
                        var10 = false
                        break
                     }

                     if (StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)`$this$any$iv`[var5]).kind, "SENSOR", true)) {
                        var10 = true
                        break
                     }

                     var5++
                  }

                  var11 = var10
               }

               if (var11) {
                  var12 = true
                  return@label42
               }
            }

            var12 = false
         }

         var13 = var12
      } else {
         var13 = false
      }

      return var13
   }

   private fun sync(vehicle: VehicleEntity?) {
      val current: ClientLevel = Minecraft.getInstance().level
      if (level != current || !(owner == (if (vehicle != null) vehicle.getUUID() else null))) {
         level = current
         owner = if (vehicle != null) vehicle.getUUID() else null
         feeds.reset()
         podLine = null
         rememberedPodLocal = null
         renderedOwner = null
         renderedAt = 0L
         failureLogged = false
      }
   }

   public fun receive(json: JsonObject, vehicle: VehicleEntity) {
      if (has(vehicle)) {
         this.sync(vehicle)
         val var10000: JsonObject = json.getAsJsonObject("SensorFeed")
         if (var10000 != null) {
            val feed: JsonObject = var10000
            val var4: AircraftSensorDisplay = this

            var `$this$receive_u24lambda_u244`: AircraftSensorDisplay
            try {
               `$this$receive_u24lambda_u244` = var4
               val var7: Long = feed.get("Sequence").getAsLong()
               val tick: Long = feed.get("Tick").getAsLong()
               if (!feed.get("Active").getAsBoolean()) {
                  if (feeds.accept(var7, tick, null, System.nanoTime())) {
                     renderedOwner = null
                  }

                  return
               }

               val var23: Vec3 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Origin"))
               if (var23 == null) {
                  throw IllegalArgumentException("Required value was null.".toString())
               }

               val var24: Vec3 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Target"))
               if (var24 == null) {
                  throw IllegalArgumentException("Required value was null.".toString())
               }

               val var25: Vec3 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Velocity"))
               if (var25 == null) {
                  throw IllegalArgumentException("Required value was null.".toString())
               }

               if (!(var23.distanceToSqr(var24) > 1.0E-6)) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var10004: UUID = UUID.fromString(feed.get("MunitionUUID").getAsString())
               `$this$receive_u24lambda_u244` = (AircraftSensorDisplay)Result.constructor-impl(
                  feeds.accept(var7, tick, AircraftSensorDisplay.Telemetry(var7, tick, var10004, var23, var24, var25), System.nanoTime())
               )
            } catch (var16: java.lang.Throwable) {
               `$this$receive_u24lambda_u244` = (AircraftSensorDisplay)Result.constructor-impl(ResultKt.createFailure(var16))
            }

            val var26: java.lang.Throwable = Result.exceptionOrNull-impl(`$this$receive_u24lambda_u244`)
            if (var26 != null) {
               Mod.LOGGER.debug("Rejected aircraft sensor telemetry", var26)
            }
         }
      }
   }

   public fun podEnabled(vehicle: VehicleEntity): Boolean {
      if (has(vehicle)) {
         val var10000: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(vehicle)
         if (var10000 != null && var10000.getPodActive() && var10000.getDefinition().getPod() != null) {
            return true
         }
      }

      return false
   }

   public fun rememberPodLine(vehicle: VehicleEntity, direction: Vec3?, partial: Float) {
      if (has(vehicle) && direction != null && !(direction.lengthSqr() < 1.0E-8)) {
         this.sync(vehicle)
         rememberedPodLocal = Matrix4d(vehicle.getVehicleTransform(partial) as Matrix4dc)
            .invert()
            .transformDirection(Vector3d(direction.x, direction.y, direction.z))
            .normalize()
      }
   }

   public fun podView(vehicle: VehicleEntity, partial: Float): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay.View? {
      if (this.podEnabled(vehicle) && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial) && !AircraftArmamentClient.sensorView(vehicle)) {
         val mc: Minecraft = Minecraft.getInstance()
         val var10000: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(vehicle)
         if (var10000 == null) {
            return null
         } else {
            val var26: AircraftPodView = var10000.getDefinition().getPod()
            if (var26 == null) {
               return null
            } else {
               val var27: Vec3 = AircraftArmamentClient.INSTANCE.podOrigin(vehicle, partial)
               if (var27 == null) {
                  return null
               } else {
                  if (rememberedPodLocal == null && !AircraftSensorRenderPass.active()) {
                     val hull: Vec3 = FixedWingGunSight.INSTANCE.laserRay(vehicle, var27)
                     val local: Camera = mc.gameRenderer.getMainCamera()
                     val var28: Vec3
                     if (local.isInitialized()) {
                        val pitch: Vector3f = local.getLookVector()
                        var28 = Vec3(pitch.x(), pitch.y(), pitch.z())
                     } else {
                        var28 = null
                     }

                     var var29: Vec3 = hull
                     if (hull == null) {
                        var29 = var28
                        if (var28 == null) {
                           var29 = podLine
                        }
                     }

                     if (var29 != null && var29.lengthSqr() > 1.0E-8) {
                        podLine = var29.normalize()
                     }
                  }

                  val var18: Matrix4d = vehicle.getVehicleTransform(partial)
                  val var30: Vector3d
                  if (rememberedPodLocal != null) {
                     var30 = Vector3d(rememberedPodLocal as Vector3dc)
                  } else {
                     val var23: AircraftSensorDisplay = this
                     if (podLine == null) {
                        return null
                     }

                     val line: Vec3 = podLine
                     var30 = Matrix4d(var18 as Matrix4dc).invert().transformDirection(Vector3d(line.x, line.y, line.z)).normalize()
                  }

                  val var20: Double = RangesKt.coerceIn(
                     Math.toDegrees(Math.atan2(-var30.x, var30.z)), -(var26.getYawLimit().toDouble()), var26.getYawLimit().toDouble()
                  )
                  val var21: Double = RangesKt.coerceIn(
                     Math.toDegrees(Math.atan2(-var30.y, Math.hypot(var30.x, var30.z))), var26.getPitchMin().toDouble(), var26.getPitchMax().toDouble()
                  )
                  val var25: Double = Math.toRadians(var20)
                  val p: Double = Math.toRadians(var21)
                  val world: Vector3d = var18.transformDirection(Vector3d(-Math.sin(var25) * Math.cos(p), -Math.sin(p), Math.cos(var25) * Math.cos(p)))
                     .normalize()
                  return AircraftSensorDisplay.View(
                     var27,
                     Vec3(world.x, world.y, world.z),
                     "POD   STAB OFF",
                     0.0F,
                     var20.toFloat(),
                     var21.toFloat(),
                     !var10000.getDesignationMarks().isEmpty(),
                     8,
                     null
                  )
               }
            }
         }
      } else {
         return null
      }
   }

   private fun view(vehicle: VehicleEntity, partial: Float): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay.View? {
      val sample: AircraftSensorFeedState.Sample = feeds.sample(System.nanoTime())
      if (sample != null) {
         var origin: Vec3
         var point: Vec3
         var var16: Vec3
         run label22@{
            val current: AircraftSensorDisplay.Telemetry = sample.getCurrent() as AircraftSensorDisplay.Telemetry
            val from: AircraftSensorDisplay.Telemetry = sample.getPrevious() as AircraftSensorDisplay.Telemetry
            val t: Double = sample.getFraction()
            origin = from.getOrigin().lerp(current.getOrigin(), t)
            point = from.getPoint().lerp(current.getPoint(), t)
            val line: Vec3 = point.subtract(origin).normalize()
            val var13: Vec3 = current.getVelocity()
            var16 = if (var13.lengthSqr() > 1.0E-6) var13 else null
            if (var16 != null) {
               var16 = var16.normalize()
               if (var16 != null) {
                  return@label22
               }
            }

            var16 = line
         }

         val eye: Vec3 = origin.add(var16.scale(5.5))
         val var10003: Vec3 = point.subtract(eye).normalize()
         return AircraftSensorDisplay.View(eye, var10003, "MISSILE   TRACK", 0.0F, 0.0F, 0.0F, true, 56, null)
      } else {
         return this.podView(vehicle, partial)
      }
   }

   private fun isSensorCrewSeat(vehicle: VehicleEntity, seat: Int): Boolean {
      if (seat < 0) {
         return false
      } else {
         val var10000: DefaultVehicleResource.FlightDisplaysResource = VehicleResource.getDefault(vehicle).getFlightDisplays()
         if (var10000 != null && var10000.displays != null) {
            var `$this$any$iv`: Array<Any> = var10000.displays
            var var6: Int = 0
            var var7: Int = var10000.displays.length

            while (true) {
               if (var6 >= var7) {
                  var18 = true
                  break
               }

               if (StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)`$this$any$iv`[var6]).kind, "SENSOR", true)) {
                  var18 = false
                  break
               }

               var6++
            }

            if (var18) {
               return false
            } else {
               if (0 > seat || seat >= 3) {
                  `$this$any$iv` = var10000.displays
                  var6 = 0
                  var7 = var10000.displays.length

                  while (true) {
                     if (var6 >= var7) {
                        var19 = false
                        break
                     }

                     if (((DefaultVehicleResource.FlightDisplaysResource.Display)`$this$any$iv`[var6]).seat == seat
                        && StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)`$this$any$iv`[var6]).kind, "SENSOR", true)) {
                        var19 = true
                        break
                     }

                     var6++
                  }

                  if (!var19) {
                     return false
                  }
               }

               return true
            }
         } else {
            return false
         }
      }
   }

   public fun renderTick(partial: Float) {
      if (!AircraftSensorRenderPass.active()) {
         val mc: Minecraft = Minecraft.getInstance()
         val frame: Entity = if (mc.player != null) mc.player.getVehicle() else null
         var var10000: VehicleEntity = frame as? VehicleEntity
         val vehicle: VehicleEntity
         var10000 = vehicle = if ((frame as? VehicleEntity) != null)
            (
               if (has(frame as? VehicleEntity) && !(frame as? VehicleEntity).isWreck() && !(frame as? VehicleEntity).isRemoved())
                  (frame as? VehicleEntity)
                  else
                  null
            )
            else
            null
         this.sync(var10000)
         if (mc.level != null) {
            if (offTarget == null && (offRequested || var10000 != null)) {
               val seat: RenderTarget = this.create(OFF)
               draw$default(INSTANCE, seat, "OFF", true, null, 0.0F, 0.0F, false, 120, null)
               offTarget = seat
               offRequested = false
            }

            if (var10000 != null) {
               if (!this.podEnabled(var10000)) {
                  rememberedPodLocal = null
                  podLine = null
               }

               if (!AircraftArmamentClient.sensorView(var10000)) {
                  if (BvpSettingsConfig.instrumentsStatic()) {
                     renderedOwner = null
                  } else if (!failureLogged) {
                     if (mc.player != null) {
                        if (this.isSensorCrewSeat(var10000, var10000.getSeatIndex(mc.player as Entity))) {
                           if (mc.options.getCameraType() === CameraType.FIRST_PERSON && mc.screen == null) {
                              val var22: AircraftSensorDisplay.View = this.view(var10000, partial)
                              if (var22 == null) {
                                 val var19: AircraftSensorDisplay = this
                                 renderedOwner = null
                              } else {
                                 val var14: AircraftSensorDisplay.View = var22
                                 if (System.nanoTime() - renderedAt >= 50000000L) {
                                    var var23: RenderTarget = target
                                    if (target == null) {
                                       val var17: RenderTarget = this.create(LIVE)
                                       target = var17
                                       var23 = var17
                                    }

                                    val var15: RenderTarget = var23

                                    try {
                                       if (AircraftSensorRenderPass.render(var15, var14.getEye(), var14.getLook(), partial, var14.getFov())) {
                                          this.draw(
                                             var15,
                                             var14.getLabel(),
                                             false,
                                             DisplayTheme.Companion.resolve$default(
                                                DisplayTheme.Companion, null, VehicleResource.getDefault(vehicle).getId().toString(), false, 4, null
                                             ),
                                             var14.getAzDeg(),
                                             var14.getElDeg(),
                                             var14.getLaserActive()
                                          )
                                          renderedOwner = vehicle.getUUID()
                                          renderedAt = System.nanoTime()
                                       }
                                    } catch (var11: java.lang.Throwable) {
                                       renderedOwner = null
                                       renderedAt = System.nanoTime()
                                       if (!failureLogged) {
                                          failureLogged = true
                                          Mod.LOGGER.error("Aircraft cockpit sensor world pass failed", var11)
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun texture(vehicle: VehicleEntity, seat: Int): ResourceLocation? {
      if (AircraftSensorRenderPass.active()) {
         return null
      } else {
         val mc: Minecraft = Minecraft.getInstance()
         val var10000: Int = if ((if (mc.player != null) mc.player.getVehicle() else null) === vehicle)
            (if (mc.player != null) vehicle.getSeatIndex(mc.player as Entity) else -1)
            else
            -1
         if (!(renderedOwner == vehicle.getUUID()) || !this.isSensorCrewSeat(vehicle, var10000) || var10000 != seat && (0 > seat || seat >= 3)) {
            if (offTarget != null) {
               return OFF
            } else {
               offRequested = true
               return null
            }
         } else {
            return LIVE
         }
      }
   }

   private fun create(name: ResourceLocation): RenderTarget {
      val result: TextureTarget = TextureTarget(512, 384, true, Minecraft.ON_OSX)
      result.setClearColor(0.012F, 0.016F, 0.013F, 1.0F)
      Minecraft.getInstance().textureManager.register(name, AbstractTexture(result) {
         {
            this.$result = `$result`
         }

         public int getId() {
            return this.$result.getColorTextureId()
         }

         public void load(ResourceManager manager) {
         }

         public void releaseId() {
         }

         public void setFilter(boolean blur, boolean mipmap) {
            GlStateManager._bindTexture(super.id)
            GlStateManager._texParameter(3553, 10241, 9729)
            GlStateManager._texParameter(3553, 10240, 9729)
         }
      })
      Minecraft.getInstance().getMainRenderTarget().bindWrite(true)
      return result as RenderTarget
   }

   private fun draw(
      screen: RenderTarget,
      label: String,
      clear: Boolean,
      theme: DisplayTheme = DisplayTheme.US_LEGACY,
      azDeg: Float = 0.0F,
      elDeg: Float = 0.0F,
      laserActive: Boolean = false
   ) {
      run label81@{
         val mc: Minecraft = Minecraft.getInstance()
         val restore: Runnable = AircraftSensorRenderPass.saveGraphicsState()
         val model: PoseStack = RenderSystem.getModelViewStack()
         model.pushPose()

         try {
            if (clear) {
               screen.clear(Minecraft.ON_OSX)
            }

            screen.bindWrite(true)
            RenderSystem.setProjectionMatrix(Matrix4f().setOrtho(0.0F, 512.0F, 384.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z)
            model.setIdentity()
            model.translate(0.0F, 0.0F, -2000.0F)
            RenderSystem.applyModelViewMatrix()
            RenderSystem.disableDepthTest()
            RenderSystem.enableBlend()
            RenderSystem.defaultBlendFunc()
            val graphics: GuiGraphics = GuiGraphics(mc, MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()))
            val color: Int = if (theme.getCyrillic()) -10027122 else (if (!theme.getFrench() && !theme.getSwedish()) -2494752 else -8591105)
            val accent: Int = if (laserActive) -18384 else color
            graphics.drawString(mc.font, label, 12, 12, color, false)
            if (!clear) {
               val modeTag: java.lang.String = if (theme.getCyrillic()) "ТВП / ОЛС" else "FLIR / WHOT"
               val lsrTag: java.lang.String = if (laserActive && theme.getCyrillic())
                  "ЛД ИЗЛ"
                  else
                  (if (laserActive) "LSR ARM" else (if (theme.getCyrillic()) "ЛД ГОТ" else "LSR STBY"))
               graphics.drawString(mc.font, modeTag, 512 - mc.font.width(modeTag) - 12, 12, color, false)
               graphics.drawString(mc.font, lsrTag, 12, 364, accent, false)
               val `$i$f$shapes`: Array<Any> = new Object[]{azDeg.toInt(), elDeg.toInt()}
               val var10000: java.lang.String = java.lang.String.format("AZ %+04d  EL %+03d", Arrays.copyOf(`$i$f$shapes`, `$i$f$shapes`.length))
               graphics.drawString(mc.font, var10000, 512 - mc.font.width(var10000) - 12, 364, color, false)
               val var33: DisplayDraw = DisplayDraw.INSTANCE
               val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(graphics)
               val `$this$draw_u24lambda_u2418`: DisplayDraw.Shapes = `s$iv`
               `s$iv`.rect(256.toFloat() - 24.0F, 192.toFloat() - 0.8F, 256.toFloat() - 7.0F, 192.toFloat() + 0.8F, color)
               `s$iv`.rect(256.toFloat() + 7.0F, 192.toFloat() - 0.8F, 256.toFloat() + 24.0F, 192.toFloat() + 0.8F, color)
               `s$iv`.rect(256.toFloat() - 0.8F, 192.toFloat() - 24.0F, 256.toFloat() + 0.8F, 192.toFloat() - 7.0F, color)
               `s$iv`.rect(256.toFloat() - 0.8F, 192.toFloat() + 7.0F, 256.toFloat() + 0.8F, 192.toFloat() + 24.0F, color)
               `s$iv`.rect(256.toFloat() - 36.0F, 192.toFloat() - 36.0F, 256.toFloat() - 36.0F + 10.0F, 192.toFloat() - 36.0F + 1.5F, accent)
               `s$iv`.rect(256.toFloat() - 36.0F, 192.toFloat() - 36.0F, 256.toFloat() - 36.0F + 1.5F, 192.toFloat() - 36.0F + 10.0F, accent)
               `s$iv`.rect(256.toFloat() + 36.0F - 10.0F, 192.toFloat() - 36.0F, 256.toFloat() + 36.0F, 192.toFloat() - 36.0F + 1.5F, accent)
               `s$iv`.rect(256.toFloat() + 36.0F - 1.5F, 192.toFloat() - 36.0F, 256.toFloat() + 36.0F, 192.toFloat() - 36.0F + 10.0F, accent)
               `s$iv`.rect(256.toFloat() - 36.0F, 192.toFloat() + 36.0F - 1.5F, 256.toFloat() - 36.0F + 10.0F, 192.toFloat() + 36.0F, accent)
               `s$iv`.rect(256.toFloat() - 36.0F, 192.toFloat() + 36.0F - 10.0F, 256.toFloat() - 36.0F + 1.5F, 192.toFloat() + 36.0F, accent)
               `s$iv`.rect(256.toFloat() + 36.0F - 10.0F, 192.toFloat() + 36.0F - 1.5F, 256.toFloat() + 36.0F, 192.toFloat() + 36.0F, accent)
               `s$iv`.rect(256.toFloat() + 36.0F - 1.5F, 192.toFloat() + 36.0F - 10.0F, 256.toFloat() + 36.0F, 192.toFloat() + 36.0F, accent)
               val azY: Float = 30.0F
               `s$iv`.rect(136.0F, 30.0F, 376.0F, 30.0F + 1.5F, color)

               for (int k = -3; k < 4; k++) {
                  `$this$draw_u24lambda_u2418`.rect(256.0F + azBug.toFloat() * 36.0F - 0.8F, azY - 4.0F, 256.0F + azBug.toFloat() * 36.0F + 0.8F, azY + 4.0F, color)
               }

               val var35: Float = 256.0F + RangesKt.coerceIn(azDeg / 90.0F, -1.0F, 1.0F) * 116.0F
               `$this$draw_u24lambda_u2418`.tri(var35 - 5.0F, azY + 9.0F, var35 + 5.0F, azY + 9.0F, var35, azY + 2.0F, accent)
               val var36: Float = 486.0F
               `$this$draw_u24lambda_u2418`.rect(486.0F, 76.0F, 486.0F + 1.5F, 308.0F, color)

               for (int k = -2; k < 3; k++) {
                  `$this$draw_u24lambda_u2418`.rect(
                     var36 - 4.0F, 192.0F + elNorm.toFloat() * 48.0F - 0.8F, var36 + 4.0F, 192.0F + elNorm.toFloat() * 48.0F + 0.8F, color
                  )
               }

               val var38: Float = 192.0F + RangesKt.coerceIn((-elDeg - 30.0F) / 60.0F, -1.0F, 1.0F) * 108.0F
               `$this$draw_u24lambda_u2418`.tri(var36 - 9.0F, var38 - 5.0F, var36 - 9.0F, var38 + 5.0F, var36 - 2.0F, var38, accent)
               `s$iv`.draw()
            }

            graphics.flush()
         } catch (var31: java.lang.Throwable) {
            model.popPose()
            RenderSystem.applyModelViewMatrix()
            restore.run()
         }

         model.popPose()
         RenderSystem.applyModelViewMatrix()
         restore.run()
      }
   }

   private data class Telemetry(sequence: Long, tick: Long, missile: UUID, origin: Vec3, point: Vec3, velocity: Vec3) {
      public final val sequence: Long
      public final val tick: Long
      public final val missile: UUID
      public final val origin: Vec3
      public final val point: Vec3
      public final val velocity: Vec3

      init {
         this.sequence = sequence
         this.tick = tick
         this.missile = missile
         this.origin = origin
         this.point = point
         this.velocity = velocity
      }

      public operator fun component1(): Long {
         return this.sequence
      }

      public operator fun component2(): Long {
         return this.tick
      }

      public operator fun component3(): UUID {
         return this.missile
      }

      public operator fun component4(): Vec3 {
         return this.origin
      }

      public operator fun component5(): Vec3 {
         return this.point
      }

      public operator fun component6(): Vec3 {
         return this.velocity
      }

      public fun copy(
         sequence: Long = this.sequence,
         tick: Long = this.tick,
         missile: UUID = this.missile,
         origin: Vec3 = this.origin,
         point: Vec3 = this.point,
         velocity: Vec3 = this.velocity
      ): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay.Telemetry {
         return AircraftSensorDisplay.Telemetry(sequence, tick, missile, origin, point, velocity)
      }

      public override fun toString(): String {
         return "Telemetry(sequence=${this.sequence}, tick=${this.tick}, missile=${this.missile}, origin=${this.origin}, point=${this.point}, velocity=${this.velocity})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((java.lang.Long.hashCode(this.sequence) * 31 + java.lang.Long.hashCode(this.tick)) * 31 + this.missile.hashCode()) * 31
                              + this.origin.hashCode()
                        )
                        * 31
                     + this.point.hashCode()
               )
               * 31
            + this.velocity.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftSensorDisplay.Telemetry) {
            return false
         } else {
            val var2: AircraftSensorDisplay.Telemetry = other as AircraftSensorDisplay.Telemetry
            if (this.sequence != (other as AircraftSensorDisplay.Telemetry).sequence) {
               return false
            } else if (this.tick != var2.tick) {
               return false
            } else if (!(this.missile == var2.missile)) {
               return false
            } else if (!(this.origin == var2.origin)) {
               return false
            } else if (!(this.point == var2.point)) {
               return false
            } else {
               return this.velocity == var2.velocity
            }
         }
      }
   }

   public data class View(eye: Vec3, look: Vec3, label: String, fov: Float = 38.0F, azDeg: Float = 0.0F, elDeg: Float = 0.0F, laserActive: Boolean = false) {
      public final val eye: Vec3
      public final val look: Vec3
      public final val label: String
      public final val fov: Float
      public final val azDeg: Float
      public final val elDeg: Float
      public final val laserActive: Boolean

      init {
         this.eye = eye
         this.look = look
         this.label = label
         this.fov = fov
         this.azDeg = azDeg
         this.elDeg = elDeg
         this.laserActive = laserActive
      }

      public operator fun component1(): Vec3 {
         return this.eye
      }

      public operator fun component2(): Vec3 {
         return this.look
      }

      public operator fun component3(): String {
         return this.label
      }

      public operator fun component4(): Float {
         return this.fov
      }

      public operator fun component5(): Float {
         return this.azDeg
      }

      public operator fun component6(): Float {
         return this.elDeg
      }

      public operator fun component7(): Boolean {
         return this.laserActive
      }

      public fun copy(
         eye: Vec3 = this.eye,
         look: Vec3 = this.look,
         label: String = this.label,
         fov: Float = this.fov,
         azDeg: Float = this.azDeg,
         elDeg: Float = this.elDeg,
         laserActive: Boolean = this.laserActive
      ): com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay.View {
         return AircraftSensorDisplay.View(eye, look, label, fov, azDeg, elDeg, laserActive)
      }

      public override fun toString(): String {
         return "View(eye=${this.eye}, look=${this.look}, label=${this.label}, fov=${this.fov}, azDeg=${this.azDeg}, elDeg=${this.elDeg}, laserActive=${this.laserActive})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (((this.eye.hashCode() * 31 + this.look.hashCode()) * 31 + this.label.hashCode()) * 31 + java.lang.Float.hashCode(this.fov)) * 31
                              + java.lang.Float.hashCode(this.azDeg)
                        )
                        * 31
                     + java.lang.Float.hashCode(this.elDeg)
               )
               * 31
            + java.lang.Boolean.hashCode(this.laserActive)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftSensorDisplay.View) {
            return false
         } else {
            val var2: AircraftSensorDisplay.View = other as AircraftSensorDisplay.View
            if (!(this.eye == (other as AircraftSensorDisplay.View).eye)) {
               return false
            } else if (!(this.look == var2.look)) {
               return false
            } else if (!(this.label == var2.label)) {
               return false
            } else if (java.lang.Float.compare(this.fov, var2.fov) != 0) {
               return false
            } else if (java.lang.Float.compare(this.azDeg, var2.azDeg) != 0) {
               return false
            } else if (java.lang.Float.compare(this.elDeg, var2.elDeg) != 0) {
               return false
            } else {
               return this.laserActive == var2.laserActive
            }
         }
      }
   }
}
