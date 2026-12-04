package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class BlueprintCraftMessage extends ServerPacketPayload {
   @NotNull
   public static final BlueprintCraftMessage INSTANCE = new BlueprintCraftMessage();

   private BlueprintCraftMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      BlueprintResearchTableMenu var10000 = var4 instanceof BlueprintResearchTableMenu ? (BlueprintResearchTableMenu)var4 : null;
      if ((var4 instanceof BlueprintResearchTableMenu ? (BlueprintResearchTableMenu)var4 : null) != null) {
         BlueprintResearchTableMenu menu = var10000;
         if (menu.stillValid((Player)player)) {
            menu.setActivated(true);
         }
      }
   }
}
