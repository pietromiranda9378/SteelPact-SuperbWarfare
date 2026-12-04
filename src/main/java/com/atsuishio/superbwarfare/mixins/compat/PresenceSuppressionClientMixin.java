package com.atsuishio.superbwarfare.mixins.compat;

import com.atsuishio.superbwarfare.compat.PresenceSuppressionPolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tacz.presence.client.overlay.SuppressionHandler", remap = false)
public abstract class PresenceSuppressionClientMixin {
   @Shadow
   private static void reset() {
      throw new AssertionError();
   }

   @Unique
   private static boolean sbw$mounted() {
      LocalPlayer player = Minecraft.getInstance().player;
      return PresenceSuppressionPolicy.clearIfMounted(player != null && player.isPassenger(), PresenceSuppressionClientMixin::reset);
   }

   @Inject(method = {"onSuppressionPacket", "onClientTick", "onCameraSetup", "onRenderLevel"}, at = @At("HEAD"), cancellable = true)
   private static void sbw$blockMountedEffects(CallbackInfo ci) {
      if (sbw$mounted()) {
         ci.cancel();
      }
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void sbw$blockMountedOverlay(CallbackInfo ci) {
      if (sbw$mounted()) {
         ci.cancel();
      }
   }
}
