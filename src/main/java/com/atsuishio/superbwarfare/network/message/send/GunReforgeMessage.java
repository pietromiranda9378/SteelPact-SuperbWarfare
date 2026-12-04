package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class GunReforgeMessage extends ServerPacketPayload {
   @NotNull
   public static final GunReforgeMessage INSTANCE = new GunReforgeMessage();

   private GunReforgeMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      ReforgingTableMenu var10000 = var4 instanceof ReforgingTableMenu ? (ReforgingTableMenu)var4 : null;
      if ((var4 instanceof ReforgingTableMenu ? (ReforgingTableMenu)var4 : null) != null) {
         ReforgingTableMenu menu = var10000;
         if (menu.stillValid((Player)player)) {
            menu.generateResult();
         }
      }
   }
}
