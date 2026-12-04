package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

@OnlyIn(Dist.CLIENT)
public final class LandVehicleHud {
   @NotNull
   public static final LandVehicleHud INSTANCE = new LandVehicleHud();
   @NotNull
   public static final String ID = "@Land";
   @NotNull
   private static final ResourceLocation COMPASS = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png");
   @NotNull
   private static final ResourceLocation ROLL_IND = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png");
   private static float lerpRecoil;

   private LandVehicleHud() {
   }

   public final float getLerpRecoil() {
      return lerpRecoil;
   }

   public final void setLerpRecoil(float var1) {
      lerpRecoil = <set-?>;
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
      if (vehicle.getSeatIndex((Entity)player) == vehicle.computed().getTurretControllerIndex()) {
         PoseStack poseStack = guiGraphics.pose();
         int color = vehicle.getHudColor();
         poseStack.pushPose();
         float recoil = Mth.lerp(partialTick, (float)vehicle.getRecoilShakeO(), (float)vehicle.getRecoilShake());
         lerpRecoil = Mth.lerp(0.1F * partialTick, lerpRecoil, recoil * (float)(2 * (Math.random() - 0.5F)));
         poseStack.translate(lerpRecoil * 6 + screenWidth * 0.025F * recoil, recoil * 3 + screenHeight * 0.025F * recoil, 0.0F);
         poseStack.scale(1 - recoil * 0.05F, 1 - recoil * 0.05F, 1.0F);
         poseStack.rotateAround(
            Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 2.5F * lerpRecoil), screenWidth / 2.0F, screenHeight / 2.0F, 0.0F
         );
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(LandVehicleHud::render$lambda$0);
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         if (Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
            RenderHelper.blit(
               poseStack, COMPASS, (float)screenWidth / 2 - 128, 10.0F, 128 + 1.4222223F * player.getYRot(), 0.0F, 256.0F, 16.0F, 512.0F, 16.0F, color
            );
            RenderHelper.blit(poseStack, ROLL_IND, screenWidth / 2.0F - 8, 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color);
            VehicleHudLayout.ScaledLayout layout = VehicleHudLayout.scaled(screenWidth, screenHeight, mc.font.lineHeight);
            VehicleHudLayout.ScaledZone decoyZone = layout.element("decoy");
            Font var10004 = mc.font;
            Intrinsics.checkNotNullExpressionValue(mc.font, "font");
            VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var10004);
            if (vehicle.hasDecoy() && player == vehicle.getFirstPassenger()) {
               if (vehicle.getDecoyReady()) {
                  String prompt = Component.translatable("tips.superbwarfare.smoke.ready")
                     .append((Component)Component.literal(" [" + ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString() + "]"))
                     .getString();
                  Font var10002 = mc.font;
                  Intrinsics.checkNotNullExpressionValue(mc.font, "font");
                  Intrinsics.checkNotNull(prompt);
                  this.drawBoundedText(
                     guiGraphics, var10002, prompt, decoyZone, decoyZone.centerX, decoyZone.centerY, color, LandVehicleHud.TextAlignment.CENTER, false
                  );
               } else {
                  String prompt = Component.translatable("tips.superbwarfare.smoke.reloading").getString();
                  Font var16 = mc.font;
                  Intrinsics.checkNotNullExpressionValue(mc.font, "font");
                  Intrinsics.checkNotNull(prompt);
                  this.drawBoundedText(
                     guiGraphics, var16, prompt, decoyZone, decoyZone.centerX, decoyZone.centerY, 16711680, LandVehicleHud.TextAlignment.CENTER, false
                  );
               }
            }
         }

         poseStack.popPose();
      }
   }

   private final void drawBoundedText(
      GuiGraphics guiGraphics,
      Font font,
      String text,
      VehicleHudLayout.ScaledZone zone,
      int anchorX,
      int y,
      int color,
      LandVehicleHud.TextAlignment alignment,
      boolean shadow
   ) {
      int boundedWidth = RangesKt.coerceAtLeast(zone.maxTextWidth, 1);
      String var10000;
      if (font.width(text) <= boundedWidth) {
         var10000 = text;
      } else {
         String suffix = "…";
         int prefixWidth = RangesKt.coerceAtLeast(boundedWidth - font.width(suffix), 0);
         var10000 = font.plainSubstrByWidth(text, prefixWidth) + suffix;
      }

      String shown = var10000;
      int shownWidth = font.width(shown);

      int drawX = switch (alignment) {
         case LEFT -> 0;
         case CENTER -> -shownWidth / 2;
         case RIGHT -> -shownWidth;
         default -> throw new NoWhenBranchMatchedException();
      };
      int boundedY = RangesKt.coerceIn(y, zone.top, java.lang.Math.max(zone.top, zone.bottom - font.lineHeight));
      PoseStack pose = guiGraphics.pose();
      pose.pushPose();
      pose.translate(anchorX, boundedY, 0.0F);
      guiGraphics.drawString(font, shown, drawX, 0, color, shadow);
      pose.popPose();
   }

   // $VF: synthetic method
   static void drawBoundedText$default(
      LandVehicleHud var0,
      GuiGraphics var1,
      Font var2,
      String var3,
      VehicleHudLayout.ScaledZone var4,
      int var5,
      int var6,
      int var7,
      LandVehicleHud.TextAlignment var8,
      boolean var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 256) != 0) {
         var9 = true;
      }

      var0.drawBoundedText(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

      private static enum TextAlignment {
      LEFT,
      CENTER,
      RIGHT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<LandVehicleHud.TextAlignment> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final LandVehicleHud.TextAlignment[] $values() {
         return new LandVehicleHud.TextAlignment[]{LEFT, CENTER, RIGHT};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[LandVehicleHud.TextAlignment.values().length];

         try {
            var0[LandVehicleHud.TextAlignment.LEFT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[LandVehicleHud.TextAlignment.CENTER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[LandVehicleHud.TextAlignment.RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
