package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private ClientLevel level;

   @Inject(
      method = "handleSetEntityPassengersPacket(Lnet/minecraft/network/protocol/game/ClientboundSetPassengersPacket;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   public void vehicleEntityUpdate(ClientboundSetPassengersPacket pPacket, CallbackInfo ci) {
      PacketUtils.ensureRunningOnSameThread(pPacket, (ClientPacketListener)(Object)this, this.minecraft);
      Entity entity = this.level.getEntity(pPacket.getVehicle());
      if (entity instanceof VehicleEntity vehicle) {
         ci.cancel();
         LocalPlayer player = this.minecraft.player;

         assert player != null;

         boolean hasIndirectPassenger = entity.hasIndirectPassenger(player);
         entity.ejectPassengers();
         int[] passengers = pPacket.getPassengers();
         vehicle.setEntityIndexOverride(e -> {
            for (int ix = 0; ix < passengers.length; ix++) {
               if (e != null && passengers[ix] == e.getId()) {
                  return ix;
               }
            }

            return -1;
         });

         for (int i : passengers) {
            if (i != -1) {
               Entity passenger = this.level.getEntity(i);
               if (passenger != null) {
                  passenger.startRiding(entity, true);
                  if (passenger == player || hasIndirectPassenger) {
                     Component component = Component.translatable("mount.onboard", new Object[]{ModKeyMappings.DISMOUNT.getTranslatedKeyMessage()});
                     if (vehicle.allowEjection(vehicle.getSeatIndex(passenger))) {
                        component = Component.translatable("tips.superbwarfare.mount.onboard", new Object[]{ModKeyMappings.DISMOUNT.getTranslatedKeyMessage()});
                     }

                     this.minecraft.gui.setOverlayMessage(component, false);
                     this.minecraft.getNarrator().sayNow(component);
                  }
               }
            }
         }

         vehicle.setEntityIndexOverride(null);
      }
   }
}
