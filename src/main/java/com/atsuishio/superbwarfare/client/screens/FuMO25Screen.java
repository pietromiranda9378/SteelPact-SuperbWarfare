package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.network.message.send.RadarChangeModeMessage;
import com.atsuishio.superbwarfare.network.message.send.RadarSetParametersMessage;
import com.atsuishio.superbwarfare.network.message.send.RadarSetPosMessage;
import com.atsuishio.superbwarfare.network.message.send.RadarSetTargetMessage;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class FuMO25Screen extends AbstractContainerScreen<FuMO25Menu> {
   @NotNull
   public static final FuMO25Screen.Companion Companion = new FuMO25Screen.Companion(null);
   @Nullable
   private BlockPos currentPos;
   @Nullable
   private Entity currentTarget;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/radar.png");
   @NotNull
   private static final ResourceLocation SCAN = Mod.Companion.loc("textures/gui/radar_scan.png");

   public FuMO25Screen(@NotNull FuMO25Menu pMenu, @NotNull Inventory pPlayerInventory, @NotNull Component pTitle) {
      Intrinsics.checkNotNullParameter(pMenu, "pMenu");
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(pTitle, "pTitle");
      super(pMenu, pPlayerInventory, pTitle);
      super.imageWidth = 340;
      super.imageHeight = 166;
   }

   protected void renderBg(@NotNull GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      pGuiGraphics.blit(TEXTURE, i, j, 0.0F, 0.0F, super.imageWidth, super.imageHeight, 358, 328);
      this.renderTargets(pGuiGraphics);
      this.renderScan(pGuiGraphics);
      this.renderXLine(pGuiGraphics, i, j);
      AbstractContainerMenu var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      long energy = ((FuMO25Menu)var10000).getEnergy();
      float energyRate = (float)energy / 1000000.0F;
      pGuiGraphics.blit(TEXTURE, i + 278, j + 39, 178.0F, 167.0F, (int)(54 * energyRate), 16, 358, 328);
      this.renderInfo(pGuiGraphics);
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private final void renderXLine(GuiGraphics guiGraphics, int i, int j) {
      PoseStack poseStack = guiGraphics.pose();
      poseStack.pushPose();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.setShader(FuMO25Screen::renderXLine$lambda$0);
      RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
      guiGraphics.blit(TEXTURE, i + 8, j + 11, 0.0F, 167.0F, 147, 147, 358, 328);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.setShader(FuMO25Screen::renderXLine$lambda$1);
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      poseStack.popPose();
   }

   private final void renderTargets(GuiGraphics guiGraphics) {
      List entities = FuMO25ScreenHelper.getEntities();
      Collection pos = entities;
      if (pos != null && !pos.isEmpty()) {
         BlockPos var10000 = FuMO25ScreenHelper.getPos();
         if (var10000 != null) {
            BlockPos posx = var10000;
            AbstractContainerMenu var18 = super.menu;
            Intrinsics.checkNotNull(super.menu);
            if (((FuMO25Menu)var18).isPowered()) {
               AbstractContainerMenu var19 = super.menu;
               Intrinsics.checkNotNull(super.menu);
               int type = (int)((FuMO25Menu)var19).getFuncType();
               int range = type == 1 ? 128 : 96;
               PoseStack poseStack = guiGraphics.pose();
               poseStack.pushPose();
               int i = (super.width - super.imageWidth) / 2;
               int j = (super.height - super.imageHeight) / 2;
               int centerX = i + 81;
               int centerY = j + 84;

               for (Entity entity : entities) {
                  double moveX = (entity.getX() - posx.getX()) / range * 74;
                  double moveZ = (entity.getZ() - posx.getZ()) / range * 74;
                  RenderHelper.preciseBlit(guiGraphics, TEXTURE, (float)(centerX + moveX), (float)(centerY + moveZ), 233.0F, 167.0F, 4.0F, 4.0F, 358.0F, 328.0F);
               }

               poseStack.popPose();
            }
         }
      }
   }

   private final void renderScan(GuiGraphics guiGraphics) {
      AbstractContainerMenu var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      if (((FuMO25Menu)var10000).getEnergy() > 0L) {
         var10000 = super.menu;
         Intrinsics.checkNotNull(super.menu);
         if (((FuMO25Menu)var10000).isPowered()) {
            PoseStack poseStack = guiGraphics.pose();
            poseStack.pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(FuMO25Screen::renderScan$lambda$2);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            int i = (super.width - super.imageWidth) / 2;
            int j = (super.height - super.imageHeight) / 2;
            poseStack.rotateAround(Axis.ZP.rotationDegrees((float)(System.currentTimeMillis() % 36000000) / 30.0F), i + 9 + 72.5F, j + 12 + 72.5F, 0.0F);
            guiGraphics.blit(SCAN, i + 9, j + 12, 0.0F, 0.0F, 145, 145, 145, 145);
            poseStack.popPose();
         }
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private final void renderInfo(GuiGraphics guiGraphics) {
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      if (this.currentPos != null) {
         Font var10001 = super.font;
         Object[] type = new Object[1];
         BlockPos var10005 = this.currentPos;
         Intrinsics.checkNotNull(this.currentPos);
         int var14 = var10005.getX();
         BlockPos var10006 = this.currentPos;
         Intrinsics.checkNotNull(this.currentPos);
         int var15 = var10006.getY();
         BlockPos var10007 = this.currentPos;
         Intrinsics.checkNotNull(this.currentPos);
         type[0] = "[" + var14 + ", " + var15 + ", " + var10007.getZ() + "]";
         guiGraphics.drawString(var10001, (Component)Component.translatable("des.superbwarfare.fumo_25.current_pos", type), i + 173, j + 13, 16777215);
      }

      if (this.currentTarget != null) {
         StringBuilder sb = new StringBuilder();
         Entity var12 = this.currentTarget;
         Intrinsics.checkNotNull(this.currentTarget);
         sb.append(var12.getDisplayName().getString());
         Entity var10000 = this.currentTarget;
         Intrinsics.checkNotNull(this.currentTarget);
         Entity ct = var10000;
         if (ct instanceof LivingEntity) {
            sb.append(
               " (HP: "
                  + FormatTool.format1D$default(((LivingEntity)ct).getHealth(), null, 2, null)
                  + "/"
                  + FormatTool.format1D$default(((LivingEntity)ct).getMaxHealth(), null, 2, null)
                  + ")"
            );
         } else if (ct instanceof VehicleEntity) {
            sb.append(
               " (HP: "
                  + FormatTool.format1D$default(((VehicleEntity)ct).getHealth(), null, 2, null)
                  + "/"
                  + FormatTool.format1D$default(((VehicleEntity)ct).getMaxHealth(), null, 2, null)
                  + ")"
            );
         }

         Font var13 = super.font;
         Object[] var6 = new Object[]{sb};
         guiGraphics.drawString(var13, (Component)Component.translatable("des.superbwarfare.fumo_25.current_target", var6), i + 173, j + 24, 16777215);
      }

      Intrinsics.checkNotNull(super.menu);
      <unknown> var10;
      int type = (int)((FuMO25Menu)var10_1).getFuncType();

      MutableComponent component = switch (type) {
         case 1 -> Component.translatable("des.superbwarfare.fumo_25.type_1");
         case 2 -> Component.translatable("des.superbwarfare.fumo_25.type_2");
         case 3 -> Component.translatable("des.superbwarfare.fumo_25.type_3");
         default -> Component.translatable("des.superbwarfare.fumo_25.type_0");
      };
      guiGraphics.drawString(super.font, (Component)component, i + 173, j + 43, 16777215);
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      List entities = FuMO25ScreenHelper.getEntities();
      Collection pos = entities;
      if (pos == null || pos.isEmpty()) {
         return super.mouseClicked(pMouseX, pMouseY, pButton);
      } else {
         BlockPos var10000 = FuMO25ScreenHelper.getPos();
         if (var10000 == null) {
            return super.mouseClicked(pMouseX, pMouseY, pButton);
         } else {
            BlockPos posx = var10000;
            if (pButton != 0) {
               return super.mouseClicked(pMouseX, pMouseY, pButton);
            } else {
               AbstractContainerMenu var24 = super.menu;
               Intrinsics.checkNotNull(super.menu);
               if (!((FuMO25Menu)var24).isPowered()) {
                  return super.mouseClicked(pMouseX, pMouseY, pButton);
               } else {
                  AbstractContainerMenu var25 = super.menu;
                  Intrinsics.checkNotNull(super.menu);
                  int type = (int)((FuMO25Menu)var25).getFuncType();
                  int range = type == 1 ? 128 : 96;
                  int i = (super.width - super.imageWidth) / 2;
                  int j = (super.height - super.imageHeight) / 2;
                  int centerX = i + 81;
                  int centerY = j + 84;

                  for (Entity entity : entities) {
                     double moveX = (entity.getX() - posx.getX()) / range * 74;
                     double moveZ = (entity.getZ() - posx.getZ()) / range * 74;
                     double var20 = centerX + moveX;
                     if (pMouseX <= centerX + moveX + 4 ? var20 <= pMouseX : false) {
                        var20 = centerY + moveZ;
                        if (pMouseY <= centerY + moveZ + 4 ? var20 <= pMouseY : false) {
                           BlockPos var10002 = entity.getOnPos();
                           Intrinsics.checkNotNullExpressionValue(var10002, "getOnPos(...)");
                           MinecraftUtil.sendPacketToServer(new RadarSetPosMessage(var10002));
                           this.currentPos = entity.getOnPos();
                           this.currentTarget = entity;
                           return true;
                        }
                     }
                  }

                  return super.mouseClicked(pMouseX, pMouseY, pButton);
               }
            }
         }
      }
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderBackground(pGuiGraphics);
      pGuiGraphics.pose().pushPose();
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      pGuiGraphics.pose().popPose();
      this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
   }

   protected void renderTooltip(@NotNull GuiGraphics pGuiGraphics, int pX, int pY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      super.renderTooltip(pGuiGraphics, pX, pY);
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      List tooltip = new ArrayList();
      Object[] var7 = new Object[2];
      AbstractContainerMenu var10004 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      var7[0] = ((FuMO25Menu)var10004).getEnergy();
      var7[1] = 1000000;
      tooltip.add(Component.translatable("des.superbwarfare.charging_station.energy", var7));
      int var8 = pX - i;
      if (278 <= var8 ? var8 < 333 : false) {
         int var9 = pY - j;
         if (39 <= var9 ? var9 < 56 : false) {
            pGuiGraphics.renderTooltip(super.font, tooltip, Optional.empty(), pX, pY);
         }
      }
   }

   protected void renderLabels(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
   }

   protected void init() {
      super.init();
      super.titleLabelX = 33;
      super.titleLabelY = 5;
      super.inventoryLabelX = 105;
      super.inventoryLabelY = 128;
      this.currentPos = null;
      this.currentTarget = null;
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      FuMO25Screen.LockButton lockButton = new FuMO25Screen.LockButton(i + 304, j + 61);
      this.addRenderableWidget((GuiEventListener)lockButton);
      FuMO25Screen.ModeButton widerButton = new FuMO25Screen.ModeButton(i + 171, j + 61, 1);
      this.addRenderableWidget((GuiEventListener)widerButton);
      FuMO25Screen.ModeButton glowButton = new FuMO25Screen.ModeButton(i + 201, j + 61, 2);
      this.addRenderableWidget((GuiEventListener)glowButton);
      FuMO25Screen.ModeButton guideButton = new FuMO25Screen.ModeButton(i + 231, j + 61, 3);
      this.addRenderableWidget((GuiEventListener)guideButton);
   }

   private static final ShaderInstance renderXLine$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance renderXLine$lambda$1() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance renderScan$lambda$2() {
      return GameRenderer.getPositionTexShader();
   }

   // $VF: synthetic method
   public static final AbstractContainerMenu access$getMenu$p(FuMO25Screen $this) {
      return $this.menu;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @OnlyIn(Dist.CLIENT)
      public final class LockButton extends AbstractButton {
      public LockButton(int pX, int pY) {
         super(pX, pY, 29, 15, (Component)Component.empty());
      }

      public void onPress() {
         AbstractContainerMenu var10000 = FuMO25Screen.access$getMenu$p(FuMO25Screen.this);
         Intrinsics.checkNotNull(var10000);
         if (((FuMO25Menu)var10000).getFuncType() == 3L) {
            var10000 = FuMO25Screen.access$getMenu$p(FuMO25Screen.this);
            Intrinsics.checkNotNull(var10000);
            if (((FuMO25Menu)var10000).getSlot(0).getItem().isEmpty()) {
               if (FuMO25Screen.this.currentTarget == null) {
                  return;
               }

               Entity var10002 = FuMO25Screen.this.currentTarget;
               Intrinsics.checkNotNull(var10002);
               UUID var2 = var10002.getUUID();
               Intrinsics.checkNotNullExpressionValue(var2, "getUUID(...)");
               MinecraftUtil.sendPacketToServer(new RadarSetTargetMessage(var2));
               return;
            }
         }

         MinecraftUtil.sendPacketToServer(RadarSetParametersMessage.INSTANCE);
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         AbstractContainerMenu var10000 = FuMO25Screen.access$getMenu$p(FuMO25Screen.this);
         Intrinsics.checkNotNull(var10000);
         if (((FuMO25Menu)var10000).getFuncType() == 3L) {
            var10000 = FuMO25Screen.access$getMenu$p(FuMO25Screen.this);
            Intrinsics.checkNotNull(var10000);
            if (((FuMO25Menu)var10000).getSlot(0).getItem().isEmpty()) {
               pGuiGraphics.blit(FuMO25Screen.TEXTURE, this.getX(), this.getY(), 148.0F, this.isHovered() ? 311 : 295, 29, 15, 358, 328);
               return;
            }
         }

         pGuiGraphics.blit(FuMO25Screen.TEXTURE, this.getX(), this.getY(), 148.0F, this.isHovered() ? 183 : 167, 29, 15, 358, 328);
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }
   }

   @OnlyIn(Dist.CLIENT)
      public static final class ModeButton extends AbstractButton {
      private final int mode;

      public ModeButton(int pX, int pY, int mode) {
         super(pX, pY, 29, 15, (Component)Component.empty());
         this.mode = mode;
      }

      public void onPress() {
         MinecraftUtil.sendPacketToServer(new RadarChangeModeMessage((byte)this.mode));
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.blit(
            FuMO25Screen.TEXTURE, this.getX(), this.getY(), 148.0F, this.isHovered() ? 183 + this.mode * 32 : 167 + this.mode * 32, 29, 15, 358, 328
         );
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }
   }
}
