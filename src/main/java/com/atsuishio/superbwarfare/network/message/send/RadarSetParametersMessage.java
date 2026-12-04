package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class RadarSetParametersMessage extends ServerPacketPayload {
   @NotNull
   public static final RadarSetParametersMessage INSTANCE = new RadarSetParametersMessage();

   private RadarSetParametersMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      FuMO25Menu var10000 = var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null;
      if ((var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null) != null) {
         FuMO25Menu menu = var10000;
         if (menu.stillValid((Player)player)) {
            menu.setPosToParameters();
         }
      }
   }
}
