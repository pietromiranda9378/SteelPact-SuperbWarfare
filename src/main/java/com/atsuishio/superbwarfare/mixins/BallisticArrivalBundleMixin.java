package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ClientBallisticArrival;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class BallisticArrivalBundleMixin {
   @Inject(method = "handleBundlePacket", at = @At("RETURN"))
   private void sbw$ballisticArrivals(ClientboundBundlePacket packet, CallbackInfo callback) {
      if (Minecraft.getInstance().isSameThread()) {
         ClientBallisticArrival.bundleHandled();
      }
   }
}
