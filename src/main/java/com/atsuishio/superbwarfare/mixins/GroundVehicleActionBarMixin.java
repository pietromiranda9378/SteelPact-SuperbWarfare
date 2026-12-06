package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.overlay.GroundHudLayout;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeGui.class, remap = false)
public abstract class GroundVehicleActionBarMixin extends Gui {
   protected GroundVehicleActionBarMixin(Minecraft minecraft, ItemRenderer renderer) {
      super(minecraft, renderer);
   }

   @Inject(method = "renderRecordOverlay", at = @At("HEAD"), cancellable = true, remap = false)
   private void groundVehicleAlert(int width, int height, float partialTick, GuiGraphics graphics, CallbackInfo ci) {
      LocalPlayer player = this.minecraft.player;
      if (player != null && player.getVehicle() instanceof VehicleEntity vehicle && "@Land".equals(vehicle.computed().getHudType()) && vehicle.banHand(player)) {
         ci.cancel();
         if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
            float remaining = this.overlayMessageTime - partialTick;
            int alpha = Math.min(255, (int)(remaining * 255.0F / 20.0F));
            if (alpha > 8) {
               int color = this.animateOverlayMessageColor ? Mth.hsvToRgb(remaining * 50.0F / 255.0F, 0.7F, 0.6F) : 16777215;
               List<FormattedCharSequence> lines = this.minecraft.font.split(this.overlayMessageString, Math.max(1, width - 24));
               int y = 52;
               int left = GroundHudLayout.alertLeft(height, vehicle.getOrderedPassengers().size(), y - 2, y + lines.size() * (9 + 2), 9);
               if (left > 12) {
                  lines = this.minecraft.font.split(this.overlayMessageString, Math.max(1, width - left - 12));
               }

               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();

               for (FormattedCharSequence line : lines) {
                  int length = this.minecraft.font.width(line);
                  int x = left + (width - left - 12 - length) / 2;
                  graphics.fill(x - 3, y - 2, x + length + 3, y + 9 + 1, alpha * 96 / 255 << 24);
                  graphics.drawString(this.minecraft.font, line, x, y, alpha << 24 | color, true);
                  y += 9 + 2;
               }

               RenderSystem.disableBlend();
            }
         }
      }
   }
}
