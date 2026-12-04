package com.atsuishio.superbwarfare.mixins.compat;

import com.atsuishio.superbwarfare.compat.PresenceSuppressionPolicy;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tacz.presence.network.PresenceNetwork", remap = false)
public abstract class PresenceSuppressionNetworkMixin {
   @Inject(method = "sendToPlayer", at = @At("HEAD"), cancellable = true)
   private static void sbw$noMountedSuppression(ServerPlayer player, Object packet, CallbackInfo ci) {
      if (packet != null && PresenceSuppressionPolicy.blocksPacket(player.isPassenger(), packet.getClass().getName())) {
         ci.cancel();
      }
   }
}
