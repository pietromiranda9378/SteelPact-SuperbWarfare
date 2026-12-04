package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.compat.realcamera.RealCameraCompatHolder;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.Ah6Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class CrossHairOverlay extends CommonOverlay {
   @NotNull
   public static final CrossHairOverlay INSTANCE = new CrossHairOverlay();
   @NotNull
   public static final String CROSSHAIR_EMPTY = "@Empty";
   @NotNull
   public static final String CROSSHAIR_CUSTOM = "@Custom";
   @NotNull
   public static final String CROSSHAIR_GUN_DEFAULT = "@GunDefault";
   @NotNull
   public static final String CROSSHAIR_GUN_REPAIR_TOOL = "@GunRepairTool";
   @NotNull
   public static final String CROSSHAIR_GUN_BOCEK = "@GunBocek";
   @NotNull
   public static final String CROSSHAIR_GUN_GRENADE = "@GunGrenade";
   @NotNull
   private static final ResourceLocation REX = Mod.Companion.loc("textures/overlay/crosshair/rex.png");
   @NotNull
   private static final ResourceLocation REX_HORIZONTAL = Mod.Companion.loc("textures/overlay/crosshair/rex_horizontal.png");
   @NotNull
   private static final ResourceLocation REX_VERTICAL = Mod.Companion.loc("textures/overlay/crosshair/rex_vertical.png");
   @NotNull
   private static final ResourceLocation POINT = Mod.Companion.loc("textures/overlay/crosshair/point.png");
   @NotNull
   private static final ResourceLocation SHOTGUN = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png");
   @NotNull
   private static final ResourceLocation HIT_MARKER = Mod.Companion.loc("textures/overlay/crosshair/hit_marker.png");
   @NotNull
   private static final ResourceLocation HIT_MARKER_VEHICLE = Mod.Companion.loc("textures/overlay/crosshair/hit_marker_vehicle.png");
   @NotNull
   private static final ResourceLocation HEADSHOT_MARKER = Mod.Companion.loc("textures/overlay/crosshair/headshot_marker.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_1 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_1.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_2 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_2.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_3 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_3.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_4 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_4.png");
   @JvmField
   public static int hitIndicator;
   @JvmField
   public static int headIndicator;
   @JvmField
   public static int killIndicator;
   @JvmField
   public static int vehicleIndicator;
   @JvmField
   public static float gunRot;
   private static float scopeScale = 1.0F;

   private CrossHairOverlay() {
      super("cross_hair");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && !ClientEventHandler.isEditing;
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (stack.getItem() instanceof GunItem
         && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer()))) {
         GunData.Companion var10000 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
         String crosshair = data.get(GunProp.CROSSHAIR);
         if (!Intrinsics.areEqual(crosshair, "@Empty") && !Intrinsics.areEqual(crosshair, "@Custom")) {
            double spread = ClientEventHandler.gunSpread + 1 * ClientEventHandler.boltMove;
            float moveX = 0.0F;
            float moveY = 0.0F;
            int r = 1;
            if (MinecraftUtil.getMc().options.getCameraType() != CameraType.FIRST_PERSON) {
               r = 0;
            }

            if ((Boolean)DisplayConfig.FLOAT_CROSS_HAIR.get() && vehicle == null) {
               moveX = (float)(-6 * ClientEventHandler.turnRot[1] * r - ($this$render.getPlayer().isSprinting() ? 10 : 6) * ClientEventHandler.movePosX);
               moveY = (float)(
                  -6 * ClientEventHandler.turnRot[0] * r
                     + 6 * (float)ClientEventHandler.velocityY
                     - ($this$render.getPlayer().isSprinting() ? 10 : 6) * ClientEventHandler.movePosY
                     - 0.25 * ClientEventHandler.boltMove
               );
               if (RealCameraCompatHolder.hasMod()) {
                  moveX = RealCameraCompatHolder.getCompatMoveX(moveX);
                  moveY = RealCameraCompatHolder.getCompatMoveY(moveY);
               }
            }

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(CrossHairOverlay::render$lambda$0);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            scopeScale = (float)Mth.lerp(0.5F * $this$render.getDeltaFrame(), scopeScale, 1 + 1.5F * spread);
            float minLength = Math.min($this$render.getScreenWidth(), $this$render.getScreenHeight());
            float scaledMinLength = Math.min($this$render.getScreenWidth() / minLength, $this$render.getScreenHeight() / minLength) * 0.012F * scopeScale;
            float finLength = Mth.floor(minLength * scaledMinLength);
            float finPosX = ($this$render.getScreenWidth() - finLength) / 2 + moveX;
            float finPosY = ($this$render.getScreenHeight() - finLength) / 2 + moveY;
            if (Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) {
               switch (crosshair.hashCode()) {
                  case -850173988:
                     if (crosshair.equals("@GunBocek")) {
                        this.renderBocekCrosshair(
                           $this$render.getGuiGraphics(),
                           data,
                           (Player)$this$render.getPlayer(),
                           $this$render.getScreenWidth(),
                           $this$render.getScreenHeight(),
                           moveX,
                           moveY,
                           finPosX,
                           finPosY,
                           finLength,
                           spread
                        );
                     }
                     break;
                  case -742868914:
                     if (crosshair.equals("@GunGrenade")) {
                        this.renderGrenadeCrosshair($this$render.getGuiGraphics(), stack, $this$render.getScreenWidth(), $this$render.getScreenHeight());
                     }
                     break;
                  case 304079813:
                     if (crosshair.equals("@GunRepairTool")) {
                        this.renderRepairToolCrosshair(
                           $this$render.getGuiGraphics(),
                           data,
                           (Player)$this$render.getPlayer(),
                           $this$render.getScreenWidth(),
                           $this$render.getScreenHeight(),
                           moveX,
                           moveY
                        );
                     }
                     break;
                  case 517964097:
                     if (crosshair.equals("@GunDefault")) {
                        this.renderGunDefaultCrosshair(
                           $this$render.getGuiGraphics(),
                           stack,
                           (Player)$this$render.getPlayer(),
                           $this$render.getScreenWidth(),
                           $this$render.getScreenHeight(),
                           moveX,
                           moveY,
                           finPosX,
                           finPosY,
                           finLength,
                           spread
                        );
                     }
               }
            }

            if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK
               && (ClientEventHandler.zoomTime > 0.0 || ClientEventHandler.bowPullPos > 0.0)) {
               this.renderGunDefaultCrosshair(
                  $this$render.getGuiGraphics(),
                  stack,
                  (Player)$this$render.getPlayer(),
                  $this$render.getScreenWidth(),
                  $this$render.getScreenHeight(),
                  moveX,
                  moveY,
                  finPosX,
                  finPosY,
                  finLength,
                  spread
               );
            }

            if ((Boolean)DisplayConfig.KILL_INDICATION.get()
               && (!(vehicle instanceof Ah6Entity) || ((Ah6Entity)vehicle).getFirstPassenger() != $this$render.getPlayer())) {
               this.renderKillIndicatorDynamic($this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight(), moveX, moveY);
            }

            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   public final void normalCrossHair(@NotNull GuiGraphics guiGraphics, int w, int h, double spread, float moveX, float moveY) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      PoseStack poseStack = guiGraphics.pose();
      poseStack.pushPose();
      poseStack.rotateAround(Axis.ZP.rotationDegrees(-gunRot * (180.0F / (float)Math.PI)), w / 2.0F + moveX, h / 2.0F + moveY, 0.0F);
      RenderHelper.preciseBlit(
         guiGraphics, REX_HORIZONTAL, (float)(w / 2.0F - 13.5F - 2.8F * spread) + moveX, h / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      );
      RenderHelper.preciseBlit(
         guiGraphics, REX_HORIZONTAL, (float)(w / 2.0F - 2.5F + 2.8F * spread) + moveX, h / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      );
      RenderHelper.preciseBlit(
         guiGraphics, REX_VERTICAL, w / 2.0F - 7.5F + moveX, (float)(h / 2.0F - 2.5F + 2.8F * spread) + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      );
      RenderHelper.preciseBlit(
         guiGraphics, REX_VERTICAL, w / 2.0F - 7.5F + moveX, (float)(h / 2.0F - 13.5F - 2.8F * spread) + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      );
      poseStack.popPose();
   }

   public final void shotgunCrossHair(@Nullable GuiGraphics guiGraphics, float finPosX, float finPosY, float finLength) {
      RenderHelper.preciseBlit(guiGraphics, SHOTGUN, finPosX, finPosY, 0.0F, 0.0F, finLength, finLength, finLength, finLength);
   }

   public final void renderGunDefaultCrosshair(
      @NotNull GuiGraphics guiGraphics,
      @NotNull ItemStack stack,
      @NotNull Player player,
      int screenWidth,
      int screenHeight,
      float moveX,
      float moveY,
      float finPosX,
      float finPosY,
      float finLength,
      double spread
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON
         || !(ClientEventHandler.zoomTime > 0.8)
         || !GunResource.compute(stack).hideCrosshairWhenZoom) {
         RenderHelper.preciseBlit(
            guiGraphics, POINT, screenWidth / 2.0F - 7.5F + moveX, screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
         );
         if (!player.isSprinting() || ClientEventHandler.noSprintTicks > 0.0F) {
            if (data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
               this.shotgunCrossHair(guiGraphics, finPosX, finPosY, finLength);
            } else {
               this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY);
            }
         }
      }
   }

   public final void renderRepairToolCrosshair(
      @NotNull GuiGraphics guiGraphics, @NotNull GunData data, @NotNull Player player, int screenWidth, int screenHeight, float moveX, float moveY
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      int range = data.get(GunProp.RANGE).intValue();
      Entity lookingEntity = TraceTool.findLookingEntity((Entity)player, range);
      float health = 0.0F;
      if (lookingEntity instanceof LivingEntity) {
         health = ((LivingEntity)lookingEntity).getHealth() / ((LivingEntity)lookingEntity).getMaxHealth();
      } else if (lookingEntity instanceof VehicleEntity) {
         health = ((VehicleEntity)lookingEntity).getHealth() / ((VehicleEntity)lookingEntity).getMaxHealth();
      }

      RenderHelper.preciseBlit(
         guiGraphics, POINT, screenWidth / 2.0F - 7.5F + moveX, screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
      );
      if (health > 0.0F) {
         float var10001 = screenWidth / 2.0F + moveX;
         float var10002 = screenHeight / 2.0F + moveY;
         float[] var11 = new float[]{0.0F, 0.0F, 0.0F, 0.4F};
         float[] var12 = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
         RenderHelper.renderCircularRing(guiGraphics, var10001, var10002, 0.035F, 0.028F, var11, var12, health, true);
      }
   }

   public final void renderBocekCrosshair(
      @NotNull GuiGraphics guiGraphics,
      @NotNull GunData data,
      @NotNull Player player,
      int screenWidth,
      int screenHeight,
      float moveX,
      float moveY,
      float finPosX,
      float finPosY,
      float finLength,
      double spread
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      if (!(ClientEventHandler.zoomPos >= 0.7)) {
         Perk perk = data.perk.get(Perk.Type.AMMO);
         RenderHelper.preciseBlit(
            guiGraphics, POINT, screenWidth / 2.0F - 7.5F + moveX, screenHeight / 2.0F - 7.5F + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
         );
         if (!player.isSprinting() || ClientEventHandler.noSprintTicks > 0.0F || ClientEventHandler.bowPullPos > 0.0) {
            if (ClientEventHandler.zoomTime < 0.1) {
               if (perk instanceof AmmoPerk && ((AmmoPerk)perk).getSlug()) {
                  this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY);
               } else {
                  this.shotgunCrossHair(guiGraphics, finPosX, finPosY, finLength);
               }
            } else {
               this.normalCrossHair(guiGraphics, screenWidth, screenHeight, spread, moveX, moveY);
            }
         }
      }
   }

   public final void renderGrenadeCrosshair(@NotNull GuiGraphics guiGraphics, @Nullable ItemStack stack, int screenWidth, int screenHeight) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      if (!(ClientEventHandler.zoomTime > 0.8) || !GunResource.compute(stack).hideCrosshairWhenZoom) {
         guiGraphics.blit(REX, screenWidth / 2 - 16, screenHeight / 2 - 16, 0.0F, 0.0F, 32, 32, 32, 32);
      }
   }

   private final void renderKillIndicatorDynamic(GuiGraphics guiGraphics, int w, int h, float moveX, float moveY) {
      float posX = w / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F));
      float posY = h / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F));
      float rate = (40 - killIndicator * 5) / 5.5F;
      if (hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX + moveX, posY + moveY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (killIndicator > 0) {
         float posX1 = w / 2.0F - 7.5F - 2 + rate + moveX;
         float posY1 = h / 2.0F - 7.5F - 2 + rate + moveY;
         float posX2 = w / 2.0F - 7.5F + 2 - rate + moveX;
         float posY2 = h / 2.0F - 7.5F + 2 - rate + moveY;
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }
   }

   @JvmStatic
   public static final void handleRenderDamageIndicator() {
      headIndicator = Math.max(0, headIndicator - 1);
      hitIndicator = Math.max(0, hitIndicator - 1);
      killIndicator = Math.max(0, killIndicator - 1);
      vehicleIndicator = Math.max(0, vehicleIndicator - 1);
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
