package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.client.animation.AnimationCurves;
import com.atsuishio.superbwarfare.client.animation.AnimationTimer;
import com.atsuishio.superbwarfare.client.animation.ValueAnimator;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItemKt;
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class AmmoCountOverlay extends CommonOverlay {
   @NotNull
   public static final AmmoCountOverlay INSTANCE = new AmmoCountOverlay();
   @NotNull
   private static final AnimationTimer ammoInfoTimer;
   @NotNull
   private static final AnimationTimer ammoBoxTimer;
   private static final ValueAnimator<Integer>[] ammoCountAnimators = ValueAnimator.create(AmmoCountOverlay.EntriesMappings.entries$0.size(), 800L, 0);
   private static final ValueAnimator<Integer>[] ammoBoxAnimators = ValueAnimator.create(AmmoCountOverlay.EntriesMappings.entries$0.size(), 800L, 0);

   private AmmoCountOverlay() {
      super("ammo_count");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      boolean startRenderingAmmoInfo = false;
      boolean isAmmoBox = false;
      long currentTime = System.currentTimeMillis();
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if ((stack.getItem() instanceof AmmoSupplierItem || stack.getItem() == ModItems.AMMO_BOX.get())
         && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer()))) {
         startRenderingAmmoInfo = ammoInfoTimer.getProgress(currentTime) == 0.0F;
         ammoInfoTimer.forward(currentTime);
         if (stack.getItem() == ModItems.AMMO_BOX.get()) {
            isAmmoBox = true;
            ammoBoxTimer.forward(currentTime);
         } else {
            ammoBoxTimer.backward(currentTime);
         }
      } else {
         ammoInfoTimer.backward(currentTime);
         ammoBoxTimer.backward(currentTime);
      }

      if (ammoInfoTimer.isForward() || !ammoInfoTimer.finished(currentTime)) {
         PoseStack poseStack = $this$render.getGuiGraphics().pose();
         poseStack.pushPose();
         float ammoX = ammoInfoTimer.lerp($this$render.getW() + 120, (float)$this$render.getW() / 2 + 40, currentTime);
         int fontHeight = 15;
         float yOffset = (-$this$render.getScreenHeight() - AmmoCountOverlay.EntriesMappings.entries$0.size() * fontHeight) / 2.0F;
         Font font = Minecraft.getInstance().font;

         for (Ammo type : AmmoCountOverlay.EntriesMappings.entries$0) {
            int index = type.ordinal();
            int ammoCount = type.get((Player)$this$render.getPlayer());
            ValueAnimator var10000 = ammoCountAnimators[index];
            Intrinsics.checkNotNullExpressionValue(ammoCountAnimators[index], "get(...)");
            ValueAnimator animator = var10000;
            var10000 = ammoBoxAnimators[index];
            Intrinsics.checkNotNullExpressionValue(ammoBoxAnimators[index], "get(...)");
            ValueAnimator boxAnimator = var10000;
            Integer boxAmmoCount = (Integer)boxAnimator.newValue();
            boolean boxAmmoSelected = false;
            if (isAmmoBox) {
               Intrinsics.checkNotNull(stack);
               Ammo ammoBoxType = AmmoBoxItemKt.getAmmoBoxData(stack).getType();
               boxAmmoCount = type.get(stack);
               if (ammoBoxType != null && ammoBoxType != type) {
                  boxAnimator.reset(boxAmmoCount);
               } else {
                  boxAnimator.forward(currentTime);
                  boxAmmoSelected = true;
               }
            }

            if (startRenderingAmmoInfo) {
               animator.reset(ammoCount);
               animator.endForward(currentTime);
               if (isAmmoBox) {
                  boxAnimator.reset(type.get(stack));
                  boxAnimator.endForward(currentTime);
               }
            }

            Integer _oldAmmo = (Integer)animator.oldValue();
            Intrinsics.checkNotNull(_oldAmmo);
            int ammoAdd = Intrinsics.compare(ammoCount, _oldAmmo.intValue());
            animator.compareAndUpdate(ammoCount, () -> AmmoCountOverlay.render$lambda$0(animator, currentTime));
            float progress = animator.getProgress(currentTime);
            Integer _oldAmmo2 = (Integer)animator.oldValue();
            Intrinsics.checkNotNull(_oldAmmo2);
            String ammoCountStr = String.valueOf(MathKt.roundToInt(animator.lerp(_oldAmmo2.intValue(), ammoCount, currentTime)));
            int fontColor = ARGB32.lerp(progress, switch (ammoAdd) {
               case -1 -> -65536;
               default -> -1;
               case 1 -> -16711936;
            }, -1);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, ammoInfoTimer.lerp(0.0F, 1.0F, currentTime));
            $this$render.getGuiGraphics()
               .drawString(font, ammoCountStr, ammoX + (30 - font.width(ammoCountStr)), $this$render.getScreenHeight() + yOffset, fontColor, true);
            $this$render.getGuiGraphics()
               .drawString(font, Component.translatable(type.translationKey).getString(), ammoX + 35, $this$render.getScreenHeight() + yOffset, fontColor, true);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, ammoBoxTimer.lerp(0.0F, 1.0F, currentTime));
            float ammoBoxX = ammoBoxTimer.lerp(-30.0F, (float)$this$render.getScreenWidth() / 2, currentTime);
            Integer _oldBox = (Integer)boxAnimator.oldValue();
            Intrinsics.checkNotNullExpressionValue(_oldBox, "oldValue(...)");
            int ammoBoxAdd = Intrinsics.compare(boxAmmoCount, _oldBox.intValue());
            boxAnimator.compareAndUpdate(boxAmmoCount, () -> AmmoCountOverlay.render$lambda$1(boxAnimator, currentTime));
            int targetColor = boxAmmoSelected ? -256 : -1;
            int boxFontColor = ARGB32.lerp(boxAnimator.getProgress(currentTime), switch (ammoBoxAdd) {
               case -1 -> -65536;
               default -> targetColor;
               case 1 -> -16711936;
            }, targetColor);
            $this$render.getGuiGraphics()
               .drawString(
                  Minecraft.getInstance().font,
                  String.valueOf(MathKt.roundToInt(boxAnimator.lerp(((Number)boxAnimator.oldValue()).intValue(), boxAmmoCount.intValue(), currentTime))),
                  ammoBoxX - 70,
                  $this$render.getScreenHeight() + yOffset,
                  boxFontColor,
                  true
               );
            yOffset += fontHeight;
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         poseStack.popPose();
      }
   }

   private static final void render$lambda$0(ValueAnimator $animator, long $currentTime) {
      Intrinsics.checkNotNullParameter($animator, "$animator");
      $animator.beginForward($currentTime);
   }

   private static final void render$lambda$1(ValueAnimator $boxAnimator, long $currentTime) {
      Intrinsics.checkNotNullParameter($boxAnimator, "$boxAnimator");
      $boxAnimator.beginForward($currentTime);
   }

   static {
      AnimationTimer var10000 = new AnimationTimer(500L, 2000L).forwardAnimation(AnimationCurves.EASE_OUT_EXPO).backwardAnimation(AnimationCurves.EASE_IN_EXPO);
      Intrinsics.checkNotNullExpressionValue(var10000, "backwardAnimation(...)");
      ammoInfoTimer = var10000;
      var10000 = new AnimationTimer(500L).forwardAnimation(AnimationCurves.EASE_OUT_EXPO).backwardAnimation(AnimationCurves.EASE_IN_EXPO);
      Intrinsics.checkNotNullExpressionValue(var10000, "backwardAnimation(...)");
      ammoBoxTimer = var10000;
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
