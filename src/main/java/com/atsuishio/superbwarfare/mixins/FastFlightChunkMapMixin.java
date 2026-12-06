package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.vehicle.render.FastFlightChunks;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkMap.class)
public abstract class FastFlightChunkMapMixin {
   @Inject(method = "skipPlayer", at = @At("HEAD"), cancellable = true)
   private void sbw$fastFlight(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
      if (FastFlightChunks.limited(player)) {
         cir.setReturnValue(true);
      }
   }
}
