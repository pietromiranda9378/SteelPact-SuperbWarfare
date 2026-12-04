package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftPodView;
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;

public final class AircraftSensorDisplay {
   @NotNull
   public static final AircraftSensorDisplay INSTANCE = new AircraftSensorDisplay();
   public static final int WIDTH = 512;
   public static final int HEIGHT = 384;
   @NotNull
   private static final ResourceLocation LIVE = Mod.Companion.loc("dynamic/aircraft_sensor_live");
   @NotNull
   private static final ResourceLocation OFF = Mod.Companion.loc("dynamic/aircraft_sensor_off");
   @Nullable
   private static RenderTarget target;
   @Nullable
   private static RenderTarget offTarget;
   private static boolean offRequested;
   @Nullable
   private static Object level;
   @Nullable
   private static UUID owner;
   @NotNull
   private static final AircraftSensorFeedState<AircraftSensorDisplay.Telemetry> feeds = new AircraftSensorFeedState<>();
   private static long renderedAt;
   @Nullable
   private static UUID renderedOwner;
   private static boolean failureLogged;
   @Nullable
   private static Vec3 podLine;
   @Nullable
   private static Vector3d rememberedPodLocal;

   private AircraftSensorDisplay() {
   }

   private final void disposeTarget(RenderTarget rt, ResourceLocation location) {
      RenderSystem.assertOnRenderThread();

      try {
         Minecraft.getInstance().textureManager.release(location);
      } finally {
         rt.destroyBuffers();
      }
   }

   public final void resetResources() {
      RenderTarget oldTarget = target;
      RenderTarget oldOff = offTarget;
      target = null;
      offTarget = null;
      offRequested = false;
      level = null;
      owner = null;
      feeds.reset();
      renderedAt = 0L;
      renderedOwner = null;
      failureLogged = false;
      podLine = null;
      rememberedPodLocal = null;
      if (oldTarget != null) {
         int $i$a$_let_AircraftSensorDisplay$resetResources$1 = 0;
         INSTANCE.disposeTarget(oldTarget, LIVE);
      }

      if (oldOff != null) {
         int $i$a$_let_AircraftSensorDisplay$resetResources$2 = 0;
         INSTANCE.disposeTarget(oldOff, OFF);
      }
   }

   @JvmStatic
   public static final boolean has(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      DefaultVehicleResource.FlightDisplaysResource var10000 = VehicleResource.getDefault(vehicle).getFlightDisplays();
      boolean var13;
      if (var10000 != null) {
         label42: {
            DefaultVehicleResource.FlightDisplaysResource it = var10000;
            int $i$a$_let_AircraftSensorDisplay$has$1 = 0;
            if (Intrinsics.areEqual(it.frame, "VEHICLE_LOCAL_BLOCKS")) {
               boolean var11;
               if (it.displays == null) {
                  var11 = false;
               } else {
                  Object[] $this$any$iv = it.displays;
                  int $i$f$any = 0;
                  int var5 = 0;
                  int var6 = $this$any$iv.length;

                  while (true) {
                     if (var5 >= var6) {
                        var10 = false;
                        break;
                     }

                     Object element$iv = $this$any$iv[var5];
                     int $i$a$_any_AircraftSensorDisplay$has$1$1 = 0;
                     if (StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)element$iv).kind, "SENSOR", true)) {
                        var10 = true;
                        break;
                     }

                     var5++;
                  }

                  var11 = var10;
               }

               if (var11) {
                  var12 = true;
                  break label42;
               }
            }

            var12 = false;
         }

         var13 = var12;
      } else {
         var13 = false;
      }

      return var13;
   }

   private final void sync(VehicleEntity vehicle) {
      ClientLevel current = Minecraft.getInstance().level;
      if (level != current || !Intrinsics.areEqual(owner, vehicle != null ? vehicle.getUUID() : null)) {
         level = current;
         owner = vehicle != null ? vehicle.getUUID() : null;
         feeds.reset();
         podLine = null;
         rememberedPodLocal = null;
         renderedOwner = null;
         renderedAt = 0L;
         failureLogged = false;
      }
   }

   public final void receive(@NotNull JsonObject json, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(json, "json");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (has(vehicle)) {
         this.sync(vehicle);
         JsonObject var10000 = json.getAsJsonObject("SensorFeed");
         if (var10000 != null) {
            JsonObject feed = var10000;
            AircraftSensorDisplay var4 = this;

            AircraftSensorDisplay $this$receive_u24lambda_u244;
            try {
               $this$receive_u24lambda_u244 = var4;
               int $i$a$_runCatching_AircraftSensorDisplay$receive$1 = 0;
               long sequence = feed.get("Sequence").getAsLong();
               long tick = feed.get("Tick").getAsLong();
               if (!feed.get("Active").getAsBoolean()) {
                  if (feeds.accept(sequence, tick, null, System.nanoTime())) {
                     renderedOwner = null;
                  }

                  return;
               }

               Vec3 var23 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Origin"));
               if (var23 == null) {
                  String var20 = "Required value was null.";
                  throw new IllegalArgumentException(var20.toString());
               }

               Vec3 origin = var23;
               Vec3 var24 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Target"));
               if (var24 == null) {
                  String var21 = "Required value was null.";
                  throw new IllegalArgumentException(var21.toString());
               }

               Vec3 point = var24;
               Vec3 var25 = AircraftArmamentRegistry.INSTANCE.vector(feed.get("Velocity"));
               if (var25 == null) {
                  String var22 = "Required value was null.";
                  throw new IllegalArgumentException(var22.toString());
               }

               Vec3 velocity = var25;
               if (!(origin.distanceToSqr(point) > 1.0E-6)) {
                  String var15 = "Failed requirement.";
                  throw new IllegalArgumentException(var15.toString());
               }

               UUID var10004 = UUID.fromString(feed.get("MunitionUUID").getAsString());
               Intrinsics.checkNotNullExpressionValue(var10004, "fromString(...)");
               AircraftSensorDisplay.Telemetry next = new AircraftSensorDisplay.Telemetry(sequence, tick, var10004, origin, point, velocity);
               $this$receive_u24lambda_u244 = (AircraftSensorDisplay)((Object)(feeds.accept(sequence, tick, next, System.nanoTime())));
            } catch (Throwable var16) {
               $this$receive_u24lambda_u244 = (AircraftSensorDisplay)((Object)(ResultKt.createFailure(var16)));
            }

            Throwable var26 = (($this$receive_u24lambda_u244) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$receive_u24lambda_u244)).exception : null);
            if (var26 != null) {
               $this$receive_u24lambda_u244 = var26;
               int $i$a$_onFailure_AircraftSensorDisplay$receive$2 = 0;
               Mod.LOGGER.debug("Rejected aircraft sensor telemetry", $this$receive_u24lambda_u244);
            }
         }
      }
   }

   public final boolean podEnabled(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (has(vehicle)) {
         AircraftArmamentSnapshot var10000 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
         boolean var4;
         if (var10000 == null) {
            var4 = false;
         } else {
            AircraftArmamentSnapshot it = var10000;
            int $i$a$_let_AircraftSensorDisplay$podEnabled$1 = 0;
            var4 = it.getPodActive() && it.getDefinition().getPod() != null;
         }

         if (var4) {
            return true;
         }
      }

      return false;
   }

   public final void rememberPodLine(@NotNull VehicleEntity vehicle, @Nullable Vec3 direction, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (has(vehicle) && direction != null && !(direction.lengthSqr() < 1.0E-8)) {
         this.sync(vehicle);
         rememberedPodLocal = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partial))
            .invert()
            .transformDirection(new Vector3d(direction.x, direction.y, direction.z))
            .normalize();
      }
   }

   @Nullable
   public final AircraftSensorDisplay.View podView(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (this.podEnabled(vehicle) && !Float.isInfinite(partial) && !Float.isNaN(partial) && !AircraftArmamentClient.sensorView(vehicle)) {
         Minecraft mc = Minecraft.getInstance();
         AircraftArmamentSnapshot var10000 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
         if (var10000 == null) {
            return null;
         } else {
            AircraftArmamentSnapshot state = var10000;
            AircraftPodView var26 = state.getDefinition().getPod();
            if (var26 == null) {
               return null;
            } else {
               AircraftPodView pod = var26;
               Vec3 var27 = AircraftArmamentClient.INSTANCE.podOrigin(vehicle, partial);
               if (var27 == null) {
                  return null;
               } else {
                  Vec3 eye = var27;
                  if (rememberedPodLocal == null && !AircraftSensorRenderPass.active()) {
                     Vec3 sight = FixedWingGunSight.INSTANCE.laserRay(vehicle, eye);
                     Camera camera = mc.gameRenderer.getMainCamera();
                     Vec3 var28;
                     if (camera.isInitialized()) {
                        Vector3f it = camera.getLookVector();
                        int $i$a$_let_AircraftSensorDisplay$podView$fromView$1 = 0;
                        var28 = new Vec3(it.x(), it.y(), it.z());
                     } else {
                        var28 = null;
                     }

                     Vec3 fromView = var28;
                     Vec3 var29 = sight;
                     if (sight == null) {
                        var29 = fromView;
                        if (fromView == null) {
                           var29 = podLine;
                        }
                     }

                     Vec3 wanted = var29;
                     if (wanted != null && wanted.lengthSqr() > 1.0E-8) {
                        podLine = wanted.normalize();
                     }
                  }

                  Matrix4d hull = vehicle.getVehicleTransform(partial);
                  Vector3d var30;
                  if (rememberedPodLocal != null) {
                     Vector3d it = rememberedPodLocal;
                     int $i$a$_let_AircraftSensorDisplay$podView$local$1 = 0;
                     var30 = new Vector3d((Vector3dc)it);
                  } else {
                     AircraftSensorDisplay $this$podView_u24lambda_u249 = this;
                     int $i$a$_run_AircraftSensorDisplay$podView$local$2 = 0;
                     if (podLine == null) {
                        return null;
                     }

                     Vec3 line = podLine;
                     var30 = new Matrix4d((Matrix4dc)hull).invert().transformDirection(new Vector3d(line.x, line.y, line.z)).normalize();
                  }

                  Vector3d local = var30;
                  double yaw = RangesKt.coerceIn(Math.toDegrees(Math.atan2(-local.x, local.z)), -pod.getYawLimit(), pod.getYawLimit());
                  double pitch = RangesKt.coerceIn(Math.toDegrees(Math.atan2(-local.y, Math.hypot(local.x, local.z))), pod.getPitchMin(), pod.getPitchMax());
                  double y = Math.toRadians(yaw);
                  double p = Math.toRadians(pitch);
                  Vector3d world = hull.transformDirection(new Vector3d(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p))).normalize();
                  return new AircraftSensorDisplay.View(
                     eye,
                     new Vec3(world.x, world.y, world.z),
                     "POD   STAB OFF",
                     0.0F,
                     (float)yaw,
                     (float)pitch,
                     !state.getDesignationMarks().isEmpty(),
                     8,
                     null
                  );
               }
            }
         }
      } else {
         return null;
      }
   }

   private final AircraftSensorDisplay.View view(VehicleEntity vehicle, float partial) {
      AircraftSensorFeedState.Sample sample = feeds.sample(System.nanoTime());
      if (sample != null) {
         Vec3 origin;
         Vec3 point;
         Vec3 var16;
         label22: {
            AircraftSensorDisplay.Telemetry current = (AircraftSensorDisplay.Telemetry)sample.getCurrent();
            AircraftSensorDisplay.Telemetry from = (AircraftSensorDisplay.Telemetry)sample.getPrevious();
            double t = sample.getFraction();
            origin = from.getOrigin().lerp(current.getOrigin(), t);
            point = from.getPoint().lerp(current.getPoint(), t);
            Vec3 line = point.subtract(origin).normalize();
            Vec3 var13 = current.getVelocity();
            int $i$a$_takeIf_AircraftSensorDisplay$view$heading$1 = 0;
            var16 = var13.lengthSqr() > 1.0E-6 ? var13 : null;
            if (var16 != null) {
               var16 = var16.normalize();
               if (var16 != null) {
                  break label22;
               }
            }

            var16 = line;
         }

         Vec3 heading = var16;
         Vec3 eye = origin.add(heading.scale(5.5));
         Intrinsics.checkNotNull(eye);
         Vec3 var10003 = point.subtract(eye).normalize();
         Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
         return new AircraftSensorDisplay.View(eye, var10003, "MISSILE   TRACK", 0.0F, 0.0F, 0.0F, true, 56, null);
      } else {
         return this.podView(vehicle, partial);
      }
   }

   private final boolean isSensorCrewSeat(VehicleEntity vehicle, int seat) {
      if (seat < 0) {
         return false;
      } else {
         DefaultVehicleResource.FlightDisplaysResource var10000 = VehicleResource.getDefault(vehicle).getFlightDisplays();
         if (var10000 != null && var10000.displays != null) {
            DefaultVehicleResource.FlightDisplaysResource.Display[] displays = var10000.displays;
            Object[] $this$none$iv = displays;
            int $i$f$none = 0;
            int var6 = 0;
            int var7 = displays.length;

            while (true) {
               if (var6 >= var7) {
                  var18 = true;
                  break;
               }

               Object element$iv = $this$none$iv[var6];
               int $i$a$_none_AircraftSensorDisplay$isSensorCrewSeat$1 = 0;
               if (StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)element$iv).kind, "SENSOR", true)) {
                  var18 = false;
                  break;
               }

               var6++;
            }

            if (var18) {
               return false;
            } else {
               if (0 <= seat ? seat >= 3 : true) {
                  $this$none$iv = displays;
                  $i$f$none = 0;
                  var6 = 0;
                  var7 = displays.length;

                  while (true) {
                     if (var6 >= var7) {
                        var19 = false;
                        break;
                     }

                     Object element$iv = $this$none$iv[var6];
                     int $i$a$_any_AircraftSensorDisplay$isSensorCrewSeat$2 = 0;
                     if (((DefaultVehicleResource.FlightDisplaysResource.Display)element$iv).seat == seat
                        && StringsKt.equals(((DefaultVehicleResource.FlightDisplaysResource.Display)element$iv).kind, "SENSOR", true)) {
                        var19 = true;
                        break;
                     }

                     var6++;
                  }

                  if (!var19) {
                     return false;
                  }
               }

               return true;
            }
         } else {
            return false;
         }
      }
   }

   public final void renderTick(float partial) {
      if (!AircraftSensorRenderPass.active()) {
         Minecraft mc = Minecraft.getInstance();
         Entity frame = mc.player != null ? mc.player.getVehicle() : null;
         VehicleEntity var10000 = frame instanceof VehicleEntity ? (VehicleEntity)frame : null;
         if ((frame instanceof VehicleEntity ? (VehicleEntity)frame : null) != null) {
            VehicleEntity var13 = var10000;
            int $i$a$_takeIf_AircraftSensorDisplay$renderTick$vehicle$1 = 0;
            var10000 = has(var13) && !var13.isWreck() && !var13.isRemoved() ? var13 : null;
         } else {
            var10000 = null;
         }

         VehicleEntity vehicle = var10000;
         this.sync(vehicle);
         if (mc.level != null) {
            if (offTarget == null && (offRequested || vehicle != null)) {
               RenderTarget seat = this.create(OFF);
               int $i$a$_also_AircraftSensorDisplay$renderTick$1 = 0;
               draw$default(INSTANCE, seat, "OFF", true, null, 0.0F, 0.0F, false, 120, null);
               offTarget = seat;
               offRequested = false;
            }

            if (vehicle != null) {
               if (!this.podEnabled(vehicle)) {
                  rememberedPodLocal = null;
                  podLine = null;
               }

               if (!AircraftArmamentClient.sensorView(vehicle)) {
                  if (BvpSettingsConfig.instrumentsStatic()) {
                     renderedOwner = null;
                  } else if (!failureLogged) {
                     if (mc.player != null) {
                        Entity p0 = (Entity)mc.player;
                        int $i$a$_let_AircraftSensorDisplay$renderTick$seat$1 = 0;
                        int var12 = vehicle.getSeatIndex(p0);
                        if (this.isSensorCrewSeat(vehicle, var12)) {
                           if (mc.options.getCameraType() == CameraType.FIRST_PERSON && mc.screen == null) {
                              AircraftSensorDisplay.View var22 = this.view(vehicle, partial);
                              if (var22 == null) {
                                 AircraftSensorDisplay $this$renderTick_u24lambda_u2415 = this;
                                 $i$a$_let_AircraftSensorDisplay$renderTick$seat$1 = 0;
                                 renderedOwner = null;
                              } else {
                                 AircraftSensorDisplay.View framex = var22;
                                 if (System.nanoTime() - renderedAt >= 50000000L) {
                                    RenderTarget var23 = target;
                                    if (target == null) {
                                       RenderTarget var17 = this.create(LIVE);
                                       int $i$a$_also_AircraftSensorDisplay$renderTick$screen$1 = 0;
                                       target = var17;
                                       var23 = var17;
                                    }

                                    RenderTarget screen = var23;

                                    try {
                                       if (AircraftSensorRenderPass.render(screen, framex.getEye(), framex.getLook(), partial, framex.getFov())) {
                                          String vid = VehicleResource.getDefault(vehicle).getId().toString();
                                          DisplayTheme theme = DisplayTheme.Companion.resolve$default(DisplayTheme.Companion, null, vid, false, 4, null);
                                          this.draw(screen, framex.getLabel(), false, theme, framex.getAzDeg(), framex.getElDeg(), framex.getLaserActive());
                                          renderedOwner = vehicle.getUUID();
                                          renderedAt = System.nanoTime();
                                       }
                                    } catch (Throwable var11) {
                                       renderedOwner = null;
                                       renderedAt = System.nanoTime();
                                       if (!failureLogged) {
                                          failureLogged = true;
                                          Mod.LOGGER.error("Aircraft cockpit sensor world pass failed", var11);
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

   @Nullable
   public final ResourceLocation texture(@NotNull VehicleEntity vehicle, int seat) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (AircraftSensorRenderPass.active()) {
         return null;
      } else {
         Minecraft mc = Minecraft.getInstance();
         int var10000;
         if ((mc.player != null ? mc.player.getVehicle() : null) == vehicle) {
            if (mc.player != null) {
               Entity p0 = (Entity)mc.player;
               int $i$a$_let_AircraftSensorDisplay$texture$playerSeat$1 = 0;
               var10000 = vehicle.getSeatIndex(p0);
            } else {
               var10000 = -1;
            }
         } else {
            var10000 = -1;
         }

         int playerSeat = var10000;
         if (!Intrinsics.areEqual(renderedOwner, vehicle.getUUID())
            || !this.isSensorCrewSeat(vehicle, playerSeat)
            || playerSeat != seat && (0 <= seat ? seat >= 3 : true)) {
            if (offTarget != null) {
               return OFF;
            } else {
               offRequested = true;
               return null;
            }
         } else {
            return LIVE;
         }
      }
   }

   private final RenderTarget create(ResourceLocation name) {
      final TextureTarget result = new TextureTarget(512, 384, true, Minecraft.ON_OSX);
      result.setClearColor(0.012F, 0.016F, 0.013F, 1.0F);
      Minecraft.getInstance().textureManager.register(name, new AbstractTexture() {
         public int getId() {
            return result.getColorTextureId();
         }

         public void load(ResourceManager manager) {
            Intrinsics.checkNotNullParameter(manager, "manager");
         }

         public void releaseId() {
         }

         public void setFilter(boolean blur, boolean mipmap) {
            GlStateManager._bindTexture(super.id);
            GlStateManager._texParameter(3553, 10241, 9729);
            GlStateManager._texParameter(3553, 10240, 9729);
         }
      });
      Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
      return (RenderTarget)result;
   }

   private final void draw(RenderTarget screen, String label, boolean clear, DisplayTheme theme, float azDeg, float elDeg, boolean laserActive) {
      Minecraft mc = Minecraft.getInstance();
      Runnable restore = AircraftSensorRenderPass.saveGraphicsState();
      PoseStack model = RenderSystem.getModelViewStack();
      model.pushPose();

      try {
         if (clear) {
            screen.clear(Minecraft.ON_OSX);
         }

         screen.bindWrite(true);
         RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, 512.0F, 384.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
         model.setIdentity();
         model.translate(0.0F, 0.0F, -2000.0F);
         RenderSystem.applyModelViewMatrix();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         GuiGraphics graphics = new GuiGraphics(mc, MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()));
         int color = theme.getCyrillic() ? -10027122 : (!theme.getFrench() && !theme.getSwedish() ? -2494752 : -8591105);
         int accent = laserActive ? -18384 : color;
         graphics.drawString(mc.font, label, 12, 12, color, false);
         if (!clear) {
            int x = 256;
            int y = 192;
            String modeTag = theme.getCyrillic() ? "ТВП / ОЛС" : "FLIR / WHOT";
            String lsrTag = laserActive && theme.getCyrillic() ? "ЛД ИЗЛ" : (laserActive ? "LSR ARM" : (theme.getCyrillic() ? "ЛД ГОТ" : "LSR STBY"));
            graphics.drawString(mc.font, modeTag, 512 - mc.font.width(modeTag) - 12, 12, color, false);
            graphics.drawString(mc.font, lsrTag, 12, 364, accent, false);
            String this_$iv = "AZ %+04d  EL %+03d";
            Object[] $i$f$shapes = new Object[]{(int)azDeg, (int)elDeg};
            String var10000 = String.format(this_$iv, Arrays.copyOf($i$f$shapes, $i$f$shapes.length));
            Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
            String gimTag = var10000;
            graphics.drawString(mc.font, gimTag, 512 - mc.font.width(gimTag) - 12, 364, color, false);
            DisplayDraw this_$ivx = DisplayDraw.INSTANCE;
            int $i$f$shapesx = 0;
            DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(graphics);
            DisplayDraw.Shapes $this$draw_u24lambda_u2418 = s$iv;
            int $i$a$_shapes_AircraftSensorDisplay$draw$1 = 0;
            s$iv.rect(x - 24.0F, y - 0.8F, x - 7.0F, y + 0.8F, color);
            s$iv.rect(x + 7.0F, y - 0.8F, x + 24.0F, y + 0.8F, color);
            s$iv.rect(x - 0.8F, y - 24.0F, x + 0.8F, y - 7.0F, color);
            s$iv.rect(x - 0.8F, y + 7.0F, x + 0.8F, y + 24.0F, color);
            float gBox = 36.0F;
            float arm = 10.0F;
            s$iv.rect(x - gBox, y - gBox, x - gBox + arm, y - gBox + 1.5F, accent);
            s$iv.rect(x - gBox, y - gBox, x - gBox + 1.5F, y - gBox + arm, accent);
            s$iv.rect(x + gBox - arm, y - gBox, x + gBox, y - gBox + 1.5F, accent);
            s$iv.rect(x + gBox - 1.5F, y - gBox, x + gBox, y - gBox + arm, accent);
            s$iv.rect(x - gBox, y + gBox - 1.5F, x - gBox + arm, y + gBox, accent);
            s$iv.rect(x - gBox, y + gBox - arm, x - gBox + 1.5F, y + gBox, accent);
            s$iv.rect(x + gBox - arm, y + gBox - 1.5F, x + gBox, y + gBox, accent);
            s$iv.rect(x + gBox - 1.5F, y + gBox - arm, x + gBox, y + gBox, accent);
            float azY = 30.0F;
            s$iv.rect(136.0F, azY, 376.0F, azY + 1.5F, color);

            for (int k = -3; k < 4; k++) {
               float tx = 256.0F + k * 36.0F;
               $this$draw_u24lambda_u2418.rect(tx - 0.8F, azY - 4.0F, tx + 0.8F, azY + 4.0F, color);
            }

            float azBug = 256.0F + RangesKt.coerceIn(azDeg / 90.0F, -1.0F, 1.0F) * 116.0F;
            $this$draw_u24lambda_u2418.tri(azBug - 5.0F, azY + 9.0F, azBug + 5.0F, azY + 9.0F, azBug, azY + 2.0F, accent);
            float elX = 486.0F;
            $this$draw_u24lambda_u2418.rect(elX, 76.0F, elX + 1.5F, 308.0F, color);

            for (int k = -2; k < 3; k++) {
               float ty = 192.0F + k * 48.0F;
               $this$draw_u24lambda_u2418.rect(elX - 4.0F, ty - 0.8F, elX + 4.0F, ty + 0.8F, color);
            }

            float elNorm = RangesKt.coerceIn((-elDeg - 30.0F) / 60.0F, -1.0F, 1.0F);
            float elBug = 192.0F + elNorm * 108.0F;
            $this$draw_u24lambda_u2418.tri(elX - 9.0F, elBug - 5.0F, elX - 9.0F, elBug + 5.0F, elX - 2.0F, elBug, accent);
            s$iv.draw();
         }

         graphics.flush();
      } finally {
         model.popPose();
         RenderSystem.applyModelViewMatrix();
         restore.run();
      }
   }

   // $VF: synthetic method
   static void draw$default(
      AircraftSensorDisplay var0, RenderTarget var1, String var2, boolean var3, DisplayTheme var4, float var5, float var6, boolean var7, int var8, Object var9
   ) {
      if ((var8 & 8) != 0) {
         var4 = DisplayTheme.US_LEGACY;
      }

      if ((var8 & 16) != 0) {
         var5 = 0.0F;
      }

      if ((var8 & 32) != 0) {
         var6 = 0.0F;
      }

      if ((var8 & 64) != 0) {
         var7 = false;
      }

      var0.draw(var1, var2, var3, var4, var5, var6, var7);
   }

      private static final class Telemetry {
      private final long sequence;
      private final long tick;
      @NotNull
      private final UUID missile;
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final Vec3 point;
      @NotNull
      private final Vec3 velocity;

      public Telemetry(long sequence, long tick, @NotNull UUID missile, @NotNull Vec3 origin, @NotNull Vec3 point, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(missile, "missile");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         super();
         this.sequence = sequence;
         this.tick = tick;
         this.missile = missile;
         this.origin = origin;
         this.point = point;
         this.velocity = velocity;
      }

      public final long getSequence() {
         return this.sequence;
      }

      public final long getTick() {
         return this.tick;
      }

      @NotNull
      public final UUID getMissile() {
         return this.missile;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final long component1() {
         return this.sequence;
      }

      public final long component2() {
         return this.tick;
      }

      @NotNull
      public final UUID component3() {
         return this.missile;
      }

      @NotNull
      public final Vec3 component4() {
         return this.origin;
      }

      @NotNull
      public final Vec3 component5() {
         return this.point;
      }

      @NotNull
      public final Vec3 component6() {
         return this.velocity;
      }

      @NotNull
      public final AircraftSensorDisplay.Telemetry copy(
         long sequence, long tick, @NotNull UUID missile, @NotNull Vec3 origin, @NotNull Vec3 point, @NotNull Vec3 velocity
      ) {
         Intrinsics.checkNotNullParameter(missile, "missile");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return new AircraftSensorDisplay.Telemetry(sequence, tick, missile, origin, point, velocity);
      }

      // $VF: synthetic method
      public static AircraftSensorDisplay.Telemetry copy$default(
         AircraftSensorDisplay.Telemetry var0, long var1, long var3, UUID var5, Vec3 var6, Vec3 var7, Vec3 var8, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.sequence;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.tick;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.missile;
         }

         if ((var9 & 8) != 0) {
            var6 = var0.origin;
         }

         if ((var9 & 16) != 0) {
            var7 = var0.point;
         }

         if ((var9 & 32) != 0) {
            var8 = var0.velocity;
         }

         return var0.copy(var1, var3, var5, var6, var7, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "Telemetry(sequence="
            + this.sequence
            + ", tick="
            + this.tick
            + ", missile="
            + this.missile
            + ", origin="
            + this.origin
            + ", point="
            + this.point
            + ", velocity="
            + this.velocity
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.sequence);
         result = result * 31 + Long.hashCode(this.tick);
         result = result * 31 + this.missile.hashCode();
         result = result * 31 + this.origin.hashCode();
         result = result * 31 + this.point.hashCode();
         return result * 31 + this.velocity.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSensorDisplay.Telemetry var2)) {
            return false;
         } else if (this.sequence != var2.sequence) {
            return false;
         } else if (this.tick != var2.tick) {
            return false;
         } else if (!Intrinsics.areEqual(this.missile, var2.missile)) {
            return false;
         } else if (!Intrinsics.areEqual(this.origin, var2.origin)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : Intrinsics.areEqual(this.velocity, var2.velocity);
         }
      }
   }

      public static final class View {
      @NotNull
      private final Vec3 eye;
      @NotNull
      private final Vec3 look;
      @NotNull
      private final String label;
      private final float fov;
      private final float azDeg;
      private final float elDeg;
      private final boolean laserActive;

      public View(@NotNull Vec3 eye, @NotNull Vec3 look, @NotNull String label, float fov, float azDeg, float elDeg, boolean laserActive) {
         Intrinsics.checkNotNullParameter(eye, "eye");
         Intrinsics.checkNotNullParameter(look, "look");
         Intrinsics.checkNotNullParameter(label, "label");
         super();
         this.eye = eye;
         this.look = look;
         this.label = label;
         this.fov = fov;
         this.azDeg = azDeg;
         this.elDeg = elDeg;
         this.laserActive = laserActive;
      }

      // $VF: synthetic method
      public View(Vec3 var1, Vec3 var2, String var3, float var4, float var5, float var6, boolean var7, int var8, DefaultConstructorMarker var9) {
         if ((var8 & 8) != 0) {
            var4 = 38.0F;
         }

         if ((var8 & 16) != 0) {
            var5 = 0.0F;
         }

         if ((var8 & 32) != 0) {
            var6 = 0.0F;
         }

         if ((var8 & 64) != 0) {
            var7 = false;
         }

         this(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      public final Vec3 getEye() {
         return this.eye;
      }

      @NotNull
      public final Vec3 getLook() {
         return this.look;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      public final float getFov() {
         return this.fov;
      }

      public final float getAzDeg() {
         return this.azDeg;
      }

      public final float getElDeg() {
         return this.elDeg;
      }

      public final boolean getLaserActive() {
         return this.laserActive;
      }

      @NotNull
      public final Vec3 component1() {
         return this.eye;
      }

      @NotNull
      public final Vec3 component2() {
         return this.look;
      }

      @NotNull
      public final String component3() {
         return this.label;
      }

      public final float component4() {
         return this.fov;
      }

      public final float component5() {
         return this.azDeg;
      }

      public final float component6() {
         return this.elDeg;
      }

      public final boolean component7() {
         return this.laserActive;
      }

      @NotNull
      public final AircraftSensorDisplay.View copy(
         @NotNull Vec3 eye, @NotNull Vec3 look, @NotNull String label, float fov, float azDeg, float elDeg, boolean laserActive
      ) {
         Intrinsics.checkNotNullParameter(eye, "eye");
         Intrinsics.checkNotNullParameter(look, "look");
         Intrinsics.checkNotNullParameter(label, "label");
         return new AircraftSensorDisplay.View(eye, look, label, fov, azDeg, elDeg, laserActive);
      }

      // $VF: synthetic method
      public static AircraftSensorDisplay.View copy$default(
         AircraftSensorDisplay.View var0, Vec3 var1, Vec3 var2, String var3, float var4, float var5, float var6, boolean var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.eye;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.look;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.label;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.fov;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.azDeg;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.elDeg;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.laserActive;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "View(eye="
            + this.eye
            + ", look="
            + this.look
            + ", label="
            + this.label
            + ", fov="
            + this.fov
            + ", azDeg="
            + this.azDeg
            + ", elDeg="
            + this.elDeg
            + ", laserActive="
            + this.laserActive
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.eye.hashCode();
         result = result * 31 + this.look.hashCode();
         result = result * 31 + this.label.hashCode();
         result = result * 31 + Float.hashCode(this.fov);
         result = result * 31 + Float.hashCode(this.azDeg);
         result = result * 31 + Float.hashCode(this.elDeg);
         return result * 31 + Boolean.hashCode(this.laserActive);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSensorDisplay.View var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.eye, var2.eye)) {
            return false;
         } else if (!Intrinsics.areEqual(this.look, var2.look)) {
            return false;
         } else if (!Intrinsics.areEqual(this.label, var2.label)) {
            return false;
         } else if (Float.compare(this.fov, var2.fov) != 0) {
            return false;
         } else if (Float.compare(this.azDeg, var2.azDeg) != 0) {
            return false;
         } else {
            return Float.compare(this.elDeg, var2.elDeg) != 0 ? false : this.laserActive == var2.laserActive;
         }
      }
   }
}
