package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class HelicopterHud {
   @NotNull
   public static final HelicopterHud INSTANCE = new HelicopterHud();
   @NotNull
   public static final String ID = "@Helicopter";
   @NotNull
   private static final ResourceLocation HELI_BASE = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_base.png");
   @NotNull
   private static final ResourceLocation ROLL_IND = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png");
   @NotNull
   private static final ResourceLocation HELI_POWER_RULER = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power_ruler.png");
   @NotNull
   private static final ResourceLocation HELI_POWER = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power.png");
   @NotNull
   private static final ResourceLocation HELI_VY_MOVE = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_vy_move.png");
   @NotNull
   private static final ResourceLocation SPEED_FRAME = Mod.Companion.loc("textures/overlay/vehicle/helicopter/speed_frame.png");
   @NotNull
   private static final ResourceLocation CROSSHAIR_IND = Mod.Companion.loc("textures/overlay/vehicle/helicopter/crosshair_ind.png");
   @NotNull
   private static final ResourceLocation HELI_DRIVER_ANGLE = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_driver_angle.png");
   @NotNull
   private static final ResourceLocation LINE = Mod.Companion.loc("textures/overlay/vehicle/land/line.png");
   @NotNull
   private static final ResourceLocation COMPASS = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png");
   @NotNull
   private static final ResourceLocation CROSSHAIR_3P = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera_2.png");
   @NotNull
   private static final ResourceLocation RING = Mod.Companion.loc("textures/overlay/vehicle/aircraft/rex_circle.png");
   @NotNull
   private static final ResourceLocation BLOCK = Mod.Companion.loc("textures/overlay/misc/block_white.png");
   private static float scopeScale = 1.0F;
   private static float lerpVy = 1.0F;
   private static float lerpPower;
   private static float mouseX;
   private static float mouseY;

   private HelicopterHud() {
   }

   @NotNull
   public final ResourceLocation getHELI_POWER_RULER() {
      return HELI_POWER_RULER;
   }

   @NotNull
   public final ResourceLocation getHELI_POWER() {
      return HELI_POWER;
   }

   @NotNull
   public final ResourceLocation getCROSSHAIR_3P() {
      return CROSSHAIR_3P;
   }

   @NotNull
   public final ResourceLocation getRING() {
      return RING;
   }

   @NotNull
   public final ResourceLocation getBLOCK() {
      return BLOCK;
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
      Minecraft mc = gui.getMinecraft();
      PoseStack poseStack = guiGraphics.pose();
      int index = vehicle.getSeatIndex((Entity)player);
      GunData data = vehicle.getGunData(index);
      if (data == null) {
         scopeScale = 0.7F;
      } else {
         int color = vehicle.getHudColor();
         if (AircraftArmamentClient.isSightActive(vehicle)) {
            Font var14 = mc.font;
            Intrinsics.checkNotNullExpressionValue(mc.font, "font");
            VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, data, var14, screenWidth, screenHeight, color);
         } else {
            if (vehicle.getSeatIndex((Entity)player) == vehicle.computed().getTurretControllerIndex() && vehicle.hasTurret() && ClientEventHandler.zoomVehicle) {
               GunData var10003 = vehicle.getGunData((Entity)player);
               Intrinsics.checkNotNull(var10003);
               Font var10004 = mc.font;
               Intrinsics.checkNotNullExpressionValue(mc.font, "font");
               VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, var10003, var10004, screenWidth, screenHeight, color);
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(HelicopterHud::render$lambda$0);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderHelper.blit(
                  poseStack,
                  COMPASS,
                  (float)screenWidth / 2 - 128,
                  10.0F,
                  128 - 1.4222223F * (float)VehicleVecUtils.getYRotFromVector(new Vec3(mc.gameRenderer.getMainCamera().getLookVector())),
                  0.0F,
                  256.0F,
                  16.0F,
                  512.0F,
                  16.0F,
                  color
               );
               RenderHelper.blit(poseStack, ROLL_IND, screenWidth / 2.0F - 8, 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color);
               RenderHelper.blit(poseStack, LINE, screenWidth / 2.0F - 64, (float)(screenHeight - 56), 0.0F, 0.0F, 128.0F, 1.0F, 128.0F, 1.0F, color);
               guiGraphics.drawString(
                  mc.font,
                  (Component)Component.literal(FormatTool.format0D(vehicle.getAbsoluteSpeed() * 72, " km/h")),
                  screenWidth / 2 + 160,
                  screenHeight / 2 - 48,
                  color,
                  false
               );
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  (Component)Component.literal(FormatTool.format0D(vehicle.getY(), " m")),
                  screenWidth / 2 + 160,
                  screenHeight / 2 - 39,
                  color,
                  false
               );
               var10004 = mc.font;
               Intrinsics.checkNotNullExpressionValue(mc.font, "font");
               VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var10004);
            }
         }
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
