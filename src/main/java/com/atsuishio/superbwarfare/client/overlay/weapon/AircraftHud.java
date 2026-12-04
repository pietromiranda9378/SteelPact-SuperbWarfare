package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath;
import com.atsuishio.superbwarfare.client.overlay.VehicleSystemsHud;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

@OnlyIn(Dist.CLIENT)
public final class AircraftHud {
   @NotNull
   public static final AircraftHud INSTANCE = new AircraftHud();
   private static final int JOYSTICK_TICKS = 3;
   private static final float TICK_GAP = 1.4F;
   private static final float TICK_SPACING = 4.6F;
   private static final float TICK_HALF_LENGTH = 1.0F;
   private static final float TICK_HALF_WIDTH = 0.3F;
   private static final int TICK_ALPHA = 200;
   private static final float NOSE_CLEARANCE = 4.0F;
   @NotNull
   public static final String ID = "@Aircraft";
   @NotNull
   private static final ResourceLocation HUD_LINE = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line.png");
   @NotNull
   private static final ResourceLocation HUD_LINE_3P = Mod.Companion.loc("textures/overlay/vehicle/aircraft/hud_line_3p.png");
   @NotNull
   private static final ResourceLocation ROLL_HUD_3P = Mod.Companion.loc("textures/overlay/vehicle/aircraft/roll_hud_3p.png");
   @NotNull
   private static final ResourceLocation POWER_RULER = Mod.Companion.loc("textures/overlay/vehicle/aircraft/power_ruler.png");

   private AircraftHud() {
   }

   @NotNull
   public final ResourceLocation getHUD_LINE() {
      return HUD_LINE;
   }

   @NotNull
   public final ResourceLocation getHUD_LINE_3P() {
      return HUD_LINE_3P;
   }

   @NotNull
   public final ResourceLocation getROLL_HUD_3P() {
      return ROLL_HUD_3P;
   }

   @NotNull
   public final ResourceLocation getPOWER_RULER() {
      return POWER_RULER;
   }

   public final void render(
      @NotNull VehicleEntity vehicle,
      @NotNull Player player,
      @NotNull ForgeGui gui,
      @NotNull GuiGraphics guiGraphics,
      float partialTick,
      int screenWidth,
      int screenHeight
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(gui, "gui");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      if (player == vehicle.getFirstPassenger()
         && MinecraftUtil.getMc().options.getCameraType().isFirstPerson()
         && vehicle.getVehicleType() != VehicleType.HELICOPTER
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()) {
         boolean fixedWing = vehicle.isFixedWingFlightVehicle();
         if (fixedWing || vehicle.getVehicleType() == VehicleType.AIRPLANE) {
            VehicleFlightInstrumentSnapshot flight = this.flightSnapshot(vehicle, partialTick);
            if (fixedWing) {
               this.renderFlightAim(vehicle, player, guiGraphics, flight, screenWidth, screenHeight, partialTick);
            }

            VehicleSystemsHud.INSTANCE
               .aircraft(
                  guiGraphics,
                  vehicle,
                  player,
                  screenWidth,
                  fixedWing ? (flight != null ? flight.getThrottle() : null) : (double)vehicle.getPower(),
                  fixedWing ? FixedWingHudMetrics.INSTANCE.speedKmh(flight) : vehicle.getAbsoluteSpeed() * 72
               );
         }
      }
   }

   public final void renderFlightControls(
      @NotNull VehicleEntity vehicle, @NotNull Player player, @NotNull GuiGraphics graphics, float partialTick, int width, int height
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      if (player == vehicle.getFirstPassenger()
         && vehicle.usesPilotIntentSteering()
         && !AircraftArmamentClient.isPodActive(vehicle)
         && !AircraftTvClient.active()) {
         this.renderFlightAim(vehicle, player, graphics, this.flightSnapshot(vehicle, partialTick), width, height, partialTick);
      }
   }

   private final VehicleFlightInstrumentSnapshot flightSnapshot(VehicleEntity vehicle, float partialTick) {
      return vehicle.isFixedWingFlightVehicle() && !Float.isInfinite(partialTick) && !Float.isNaN(partialTick)
         ? FixedWingHudMetrics.INSTANCE.acceptedSnapshot(vehicle.getVehicleFlightPresentationSnapshot(partialTick))
         : null;
   }

   private final void renderFlightAim(
      VehicleEntity vehicle, Player player, GuiGraphics graphics, VehicleFlightInstrumentSnapshot flight, int width, int height, float partialTick
   ) {
      float var40 = 0.0F;
      boolean var38;
      label84: {
         if (flight != null) {
            FixedWingControlSurfaceSnapshot var10000 = flight.getControlSurfaces();
            if (var10000 != null) {
               var38 = var10000.getWheelBrakeActive();
               break label84;
            }
         }

         var38 = false;
      }

      if (var38) {
         MutableComponent braking = Component.literal("BRAKING");
         graphics.drawString(
            MinecraftUtil.getMc().font, (Component)braking, width - MinecraftUtil.getMc().font.width((FormattedText)braking) - 12, height - 122, -21184, false
         );
      }

      label78: {
         if (flight != null) {
            FixedWingControlSurfaceSnapshot var39 = flight.getControlSurfaces();
            if (var39 != null) {
               var40 = var39.getAirbrake();
               break label78;
            }
         }

         var40 = 0.0F;
      }

      if (var40 > 0.01F) {
         MutableComponent label = Component.literal("AIRBRAKE");
         graphics.drawString(
            MinecraftUtil.getMc().font, (Component)label, width - MinecraftUtil.getMc().font.width((FormattedText)label) - 12, height - 134, -21184, false
         );
      }

      FixedWingPilotIntentClientStream.View var41 = FixedWingPilotIntentClient.activeView(player);
      if (var41 != null) {
         FixedWingPilotIntentClientStream.View view = var41;
         FixedWingPilotIntent var42 = FixedWingPilotIntent.Companion.normalized$default(
            FixedWingPilotIntent.Companion, view.getDirectionX(), view.getDirectionY(), view.getDirectionZ(), 0, null, false, false, 112, null
         );
         if (var42 != null) {
            FixedWingPilotIntent target = var42;
            if (ClientEventHandler.modelViewMatrix != null) {
               Matrix4f matrix = ClientEventHandler.modelViewMatrix;
               if (ClientEventHandler.projectionMatrix != null) {
                  Matrix4f projection = ClientEventHandler.projectionMatrix;
                  FixedWingMouseAimMath.Marker var43 = FixedWingMouseAimMath.INSTANCE
                     .project(target.getDirectionX(), target.getDirectionY(), target.getDirectionZ(), (Matrix4fc)matrix, (Matrix4fc)projection, width, height);
                  if (var43 != null) {
                     FixedWingMouseAimMath.Marker marker = var43;
                     int color = -21184;
                     PoseStack pose = graphics.pose();
                     pose.pushPose();
                     pose.translate(marker.getX(), marker.getY(), 0.0F);
                     VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
                     FixedWingJoystickRing var44 = FixedWingJoystickRing.INSTANCE;
                     Matrix4f var10001 = pose.last().pose();
                     Intrinsics.checkNotNullExpressionValue(var10001, "pose(...)");
                     Intrinsics.checkNotNull(buffer);
                     var44.emit(var10001, buffer, color);
                     pose.popPose();
                     Vec3 nose = Vec3.directionFromRotation(vehicle.getPitch(partialTick), vehicle.getResolvedChassisYaw(partialTick));
                     FixedWingMouseAimMath.Marker noseMarker = FixedWingMouseAimMath.INSTANCE
                        .project(nose.x, nose.y, nose.z, (Matrix4fc)matrix, (Matrix4fc)projection, width, height);
                     if (noseMarker != null) {
                        float dx = noseMarker.getX() - marker.getX();
                        float dy = noseMarker.getY() - marker.getY();
                        float distance = (float)Math.hypot(dx, dy);
                        if (distance > 0.001F) {
                           float ux = dx / distance;
                           float uy = dy / distance;
                           Matrix4f m = pose.last().pose();
                           int r = color >>> 16 & 0xFF;
                           int g = color >>> 8 & 0xFF;
                           int b = color & 0xFF;

                           for (int i = 0; i < 3; i++) {
                              float along = 7.9F + i * 4.6F;
                              if (along > distance - 4.0F) {
                                 break;
                              }

                              float cx = marker.getX() + ux * along;
                              float cy = marker.getY() + uy * along;
                              float ax = -uy * 1.0F;
                              float ay = ux * 1.0F;
                              float wx = ux * 0.3F;
                              float wy = uy * 0.3F;
                              buffer.vertex(m, cx - ax - wx, cy - ay - wy, 0.0F).color(r, g, b, 200).endVertex();
                              buffer.vertex(m, cx + ax - wx, cy + ay - wy, 0.0F).color(r, g, b, 200).endVertex();
                              buffer.vertex(m, cx + ax + wx, cy + ay + wy, 0.0F).color(r, g, b, 200).endVertex();
                              buffer.vertex(m, cx - ax + wx, cy - ay + wy, 0.0F).color(r, g, b, 200).endVertex();
                           }
                        }
                     }

                     label54: {
                        graphics.flush();
                        if (flight != null) {
                           FixedWingControlSurfaceSnapshot var45 = flight.getControlSurfaces();
                           if (var45 != null) {
                              var38 = var45.getAfterburnerActive();
                              break label54;
                           }
                        }

                        var38 = false;
                     }

                     if (var38) {
                        MutableComponent boost = Component.translatable("hud.superbwarfare.afterburner");
                        graphics.drawString(
                           MinecraftUtil.getMc().font,
                           (Component)boost,
                           width - MinecraftUtil.getMc().font.width((FormattedText)boost) - 12,
                           height - 109,
                           -21184,
                           false
                        );
                     }
                  }
               }
            }
         }
      }
   }
}
