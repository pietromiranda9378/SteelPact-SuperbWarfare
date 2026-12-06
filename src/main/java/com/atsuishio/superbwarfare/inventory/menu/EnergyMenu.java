package com.atsuishio.superbwarfare.inventory.menu;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData;
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyDataSlot;
import com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.event.entity.player.PlayerContainerEvent.Close;
import net.minecraftforge.event.entity.player.PlayerContainerEvent.Open;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

public abstract class EnergyMenu extends AbstractContainerMenu {
   @NotNull
   public static final EnergyMenu.Companion Companion = new EnergyMenu.Companion(null);
   @NotNull
   private final List<ContainerEnergyDataSlot> containerEnergyDataSlots;
   @NotNull
   private final List<ServerPlayer> usingPlayers;

   public EnergyMenu(@NotNull MenuType<?> pMenuType, int pContainerId) {
      super(pMenuType, pContainerId);
      Intrinsics.checkNotNullParameter(pMenuType, "pMenuType");
      this.containerEnergyDataSlots = new ArrayList<>();
      this.usingPlayers = new ArrayList<>();
   }

   public EnergyMenu(@NotNull MenuType<?> pMenuType, int id, @NotNull ContainerEnergyData containerData) {
      super(pMenuType, id);
      Intrinsics.checkNotNullParameter(pMenuType, "pMenuType");
      Intrinsics.checkNotNullParameter(containerData, "containerData");
      this.containerEnergyDataSlots = new ArrayList<>();
      this.usingPlayers = new ArrayList<>();
      int i = 0;

      for (int var5 = containerData.getCount(); i < var5; i++) {
         this.containerEnergyDataSlots.add(ContainerEnergyDataSlot.Companion.forContainer(containerData, i));
      }
   }

   public void broadcastChanges() {
      List pairs = new ArrayList();
      int i = 0;

      for (int $i$f$forEach = this.containerEnergyDataSlots.size(); i < $i$f$forEach; i++) {
         ContainerEnergyDataSlot dataSlot = this.containerEnergyDataSlots.get(i);
         if (dataSlot.checkAndClearUpdateFlag()) {
            pairs.add(new ContainerDataMessage.Pair(i, dataSlot.get()));
         }
      }

      if (!pairs.isEmpty()) {
         Iterable $this$forEach$iv = this.usingPlayers;
         int $i$f$forEachx = 0;

         for (Object element$iv : $this$forEach$iv) {
            ServerPlayer p = (ServerPlayer)element$iv;
            int $i$a$_forEach_EnergyMenu$broadcastChanges$1 = 0;
            MinecraftUtil.sendPacket((Player)p, new ContainerDataMessage(super.containerId, pairs));
         }
      }

      super.broadcastChanges();
   }

   public void setData(int id, int data) {
      if (id >= 0 && id < this.containerEnergyDataSlots.size()) {
         this.containerEnergyDataSlots.get(id).set(data);
      } else {
         Mod.LOGGER.error("EnergyMenu.setData(Int) id out of bounds: {}", id);
      }
   }

   public final void setData(int id, long data) {
      if (id >= 0 && id < this.containerEnergyDataSlots.size()) {
         this.containerEnergyDataSlots.get(id).set(data);
      } else {
         Mod.LOGGER.error("EnergyMenu.setData(Long) id out of bounds: {}", id);
      }
   }

   @EventBusSubscriber(bus = Bus.FORGE)
      public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public static void __sub_onEnergyMenuOpened_1(@NotNull Open event) {
         Companion.onEnergyMenuOpened(event);
      }

      public final void onEnergyMenuOpened(@NotNull Open event) {
         Intrinsics.checkNotNullParameter(event, "event");
         AbstractContainerMenu toSync = event.getContainer();
         EnergyMenu var10000 = toSync instanceof EnergyMenu ? (EnergyMenu)toSync : null;
         if ((toSync instanceof EnergyMenu ? (EnergyMenu)toSync : null) != null) {
            EnergyMenu menu = var10000;
            Player i = event.getEntity();
            ServerPlayer var9 = i instanceof ServerPlayer ? (ServerPlayer)i : null;
            if ((i instanceof ServerPlayer ? (ServerPlayer)i : null) != null) {
               ServerPlayer player = var9;
               menu.usingPlayers.add(player);
               List toSyncx = new ArrayList();
               int ix = 0;

               for (int var6 = menu.containerEnergyDataSlots.size(); ix < var6; ix++) {
                  toSyncx.add(new ContainerDataMessage.Pair(ix, menu.containerEnergyDataSlots.get(ix).get()));
               }

               MinecraftUtil.sendPacketTo((Player)player, new ContainerDataMessage(menu.containerId, toSyncx));
            }
         }
      }

      @SubscribeEvent
      public static void __sub_onEnergyMenuClosed_2(@NotNull Close event) {
         Companion.onEnergyMenuClosed(event);
      }

      public final void onEnergyMenuClosed(@NotNull Close event) {
         Intrinsics.checkNotNullParameter(event, "event");
         AbstractContainerMenu var4 = event.getContainer();
         EnergyMenu var10000 = var4 instanceof EnergyMenu ? (EnergyMenu)var4 : null;
         if ((var4 instanceof EnergyMenu ? (EnergyMenu)var4 : null) != null) {
            EnergyMenu menu = var10000;
            Player var5 = event.getEntity();
            ServerPlayer var6 = var5 instanceof ServerPlayer ? (ServerPlayer)var5 : null;
            if ((var5 instanceof ServerPlayer ? (ServerPlayer)var5 : null) != null) {
               ServerPlayer player = var6;
               menu.usingPlayers.remove(player);
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
