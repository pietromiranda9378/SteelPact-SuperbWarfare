package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmPolicy;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.GunEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class ReloadMessage extends ServerPacketPayload {
   @NotNull
   public static final ReloadMessage INSTANCE = new ReloadMessage();

   private ReloadMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      ServerPlayer player = this.sender($this$handler);
      Entity vehicle = player.getVehicle();
      if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))) {
         int seat = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
         String weaponName = ((VehicleEntity)vehicle).getGunName(seat);
         GunData gunData = ((VehicleEntity)vehicle).getGunData(seat);
         if (AircraftCountermeasures.Companion.isAircraft((VehicleEntity)vehicle)
            && gunData != null
            && !AircraftRearmPolicy.isIntegratedAircraftGun((VehicleEntity)vehicle, weaponName, gunData)) {
            player.displayClientMessage(
               (Component)Component.literal("Suspended aircraft munitions cannot be reloaded in flight — land and stop to re-arm."), true
            );
         } else {
            ((VehicleEntity)vehicle).modifyGunData(seat, _a0 -> ReloadMessage.handler$lambda$0(vehicle, _a0));
         }
      } else {
         ItemStack stack = player.getMainHandItem();
         if (stack.getItem() instanceof GunItem) {
            GunEventHandler var10000 = GunEventHandler.INSTANCE;
            Entity var10001 = (Entity)player;
            GunData.Companion var10002 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            var10000.tryStartReload(var10001, GunData.Companion.from$default(var10002, stack, null, 2, null));
         }
      }
   }

   private static final void handler$lambda$0(Entity $vehicle, GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GunEventHandler.INSTANCE.tryStartReload(((VehicleEntity)$vehicle).getAmmoSupplier(), data);
   }
}
