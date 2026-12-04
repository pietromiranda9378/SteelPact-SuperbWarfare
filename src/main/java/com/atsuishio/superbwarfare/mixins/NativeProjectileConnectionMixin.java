package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.network.NativeProjectileConnection;
import com.atsuishio.superbwarfare.network.NativeProjectileEventQueue;
import com.atsuishio.superbwarfare.network.NativeProjectileTick;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraftforge.network.NetworkDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class NativeProjectileConnectionMixin implements NativeProjectileConnection {
   @Unique
   private volatile NativeProjectileEventQueue sbw$eventQueue;
   @Unique
   private boolean sbw$registeredForTickEnd;

   @Override
   public void sbw$queueProjectileEvent(NativeProjectileTick tick, ClientPacketPayload event) {
      if (!this.sbw$registeredForTickEnd) {
         tick.sbw$finishWith(this);
         this.sbw$registeredForTickEnd = true;
      }

      if (this.sbw$eventQueue == null) {
         Connection connection = (Connection)(Object)this;
         this.sbw$eventQueue = new NativeProjectileEventQueue(
            payload -> connection.send(NetworkRegistry.PACKET_HANDLER.toVanillaPacket(payload, NetworkDirection.PLAY_TO_CLIENT))
         );
      }

      this.sbw$eventQueue.append(event);
   }

   @Override
   public void sbw$finishProjectileTick() {
      this.sbw$registeredForTickEnd = false;
      this.sbw$eventQueue.beforeSend();
   }

   @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketSendListener;)V", at = @At("HEAD"))
   private void sbw$beforeOutbound(Packet<?> packet, PacketSendListener listener, CallbackInfo ci) {
      NativeProjectileEventQueue queue = this.sbw$eventQueue;
      if (queue != null) {
         queue.beforeSend();
      }
   }
}
