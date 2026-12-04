package com.atsuishio.superbwarfare.inventory.menu;

import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModMenuTypes;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData;
import com.atsuishio.superbwarfare.network.dataslot.SimpleEnergyData;
import com.atsuishio.superbwarfare.network.message.receive.RadarMenuCloseMessage;
import com.atsuishio.superbwarfare.network.message.receive.RadarMenuOpenMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Optional;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.player.PlayerContainerEvent.Close;
import net.minecraftforge.event.entity.player.PlayerContainerEvent.Open;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FuMO25Menu extends EnergyMenu {
   @NotNull
   public static final FuMO25Menu.Companion Companion = new FuMO25Menu.Companion(null);
   @NotNull
   private final Container container;
   @NotNull
   private final ContainerLevelAccess access;
   @NotNull
   private final ContainerEnergyData containerData;
   private int posX;
   private int posY;
   private int posZ;
   public static final int X_OFFSET = 164;
   public static final int Y_OFFSET = 0;

   public FuMO25Menu(
      int pContainerId,
      @NotNull Inventory inventory,
      @NotNull Container container,
      @NotNull ContainerLevelAccess access,
      @NotNull ContainerEnergyData containerData
   ) {
      Intrinsics.checkNotNullParameter(inventory, "inventory");
      Intrinsics.checkNotNullParameter(container, "container");
      Intrinsics.checkNotNullParameter(access, "access");
      Intrinsics.checkNotNullParameter(containerData, "containerData");
      Object var10001 = ModMenuTypes.FUMO_25_MENU.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((MenuType<?>)var10001, pContainerId, containerData);
      this.posX = Integer.MIN_VALUE;
      this.posY = Integer.MIN_VALUE;
      this.posZ = Integer.MIN_VALUE;
      AbstractContainerMenu.checkContainerSize(container, 1);
      this.container = container;
      this.access = access;
      this.containerData = containerData;
      this.addSlot(new FuMO25Menu.ParaSlot(container, 0, 278, 60));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot((Container)inventory, j + i * 9 + 9, 8 + j * 18 + 164, 84 + i * 18 + 0));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlot(new Slot((Container)inventory, k, 8 + k * 18 + 164, 142));
      }
   }

   @NotNull
   protected final Container getContainer() {
      return this.container;
   }

   @NotNull
   protected final ContainerLevelAccess getAccess() {
      return this.access;
   }

   @NotNull
   protected final ContainerEnergyData getContainerData() {
      return this.containerData;
   }

   public FuMO25Menu(int pContainerId, @NotNull Inventory pPlayerInventory) {
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Container var10003 = (Container)(new SimpleContainer(1));
      ContainerLevelAccess var10004 = ContainerLevelAccess.NULL;
      Intrinsics.checkNotNullExpressionValue(ContainerLevelAccess.NULL, "NULL");
      this(pContainerId, pPlayerInventory, var10003, var10004, new SimpleEnergyData(5));
   }

   public FuMO25Menu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull ContainerLevelAccess access, @NotNull ContainerEnergyData containerData) {
      this(pContainerId, pPlayerInventory, (Container)(new SimpleContainer(1)), access, containerData);
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(access, "access");
      Intrinsics.checkNotNullParameter(containerData, "containerData");
   }

   public final void setPos(int x, int y, int z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
   }

   public final void resetPos() {
      this.posX = Integer.MIN_VALUE;
      this.posY = Integer.MIN_VALUE;
      this.posZ = Integer.MIN_VALUE;
   }

   public final void setPosToParameters() {
      if (this.posX != Integer.MIN_VALUE && this.posY != Integer.MIN_VALUE) {
         ItemStack stack = this.container.getItem(0);
         if (stack.isEmpty()) {
            return;
         }

         Intrinsics.checkNotNull(stack);
         FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
         boolean isDepressed = parameters.isDepressed();
         int radius = parameters.radius();
         FiringParametersItemKt.setFiringParameters(
            stack, new FiringParametersItem.Parameters(new BlockPos(this.posX, this.posY, this.posZ), radius, isDepressed)
         );
         this.resetPos();
         this.container.setChanged();
      }
   }

   @Nullable
   public final BlockPos getCurrentPos() {
      return this.posX != Integer.MIN_VALUE && this.posY != Integer.MIN_VALUE && this.posZ != Integer.MIN_VALUE
         ? new BlockPos(this.posX, this.posY, this.posZ)
         : null;
   }

   @NotNull
   public final Optional<BlockPos> getSelfPos() {
      Optional var10000 = this.access.evaluate(FuMO25Menu::_get_selfPos_$lambda$0);
      Intrinsics.checkNotNullExpressionValue(var10000, "evaluate(...)");
      return var10000;
   }

   @NotNull
   public ItemStack quickMoveStack(@NotNull Player pPlayer, int pIndex) {
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      ItemStack itemstack = ItemStack.EMPTY;
      ItemStack var10000 = (ItemStack)super.slots.get(pIndex);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      Slot slot = (Slot)var10000;
      if (slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (pIndex != 0) {
            if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
               var10000 = ItemStack.EMPTY;
               Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
               return var10000;
            }

            if (1 <= pIndex ? pIndex < 28 : false) {
               if (!this.moveItemStackTo(itemstack1, 28, 37, false)) {
                  var10000 = ItemStack.EMPTY;
                  Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
                  return var10000;
               }
            } else if ((28 <= pIndex ? pIndex < 37 : false) && !this.moveItemStackTo(itemstack1, 1, 28, false)) {
               var10000 = ItemStack.EMPTY;
               Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
               return var10000;
            }
         } else if (!this.moveItemStackTo(itemstack1, 1, 37, false)) {
            var10000 = ItemStack.EMPTY;
            Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
            return var10000;
         }

         if (itemstack1.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            var10000 = ItemStack.EMPTY;
            Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
            return var10000;
         }

         slot.onTake(pPlayer, itemstack1);
      }

      Intrinsics.checkNotNull(itemstack);
      return itemstack;
   }

   public boolean stillValid(@NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      Object var10000 = this.access.evaluate((_a0, _a1) -> FuMO25Menu.stillValid$lambda$1(pPlayer, _a0, _a1), true);
      Intrinsics.checkNotNullExpressionValue(var10000, "evaluate(...)");
      return (Boolean)var10000;
   }

   public void removed(@NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      super.removed(pPlayer);
      this.access.execute((_a0, _a1) -> FuMO25Menu.removed$lambda$2(this, pPlayer, _a0, _a1));
   }

   public final long getEnergy() {
      return this.containerData.get(0);
   }

   public final long getFuncType() {
      return this.containerData.get(1);
   }

   public final void setFuncType(long type) {
      this.containerData.set(1, type);
   }

   public final boolean isPowered() {
      return this.containerData.get(2) == 1L;
   }

   private static final BlockPos _get_selfPos_$lambda$0(Level var0, BlockPos pos) {
      return pos;
   }

   private static final Boolean stillValid$lambda$1(Player $pPlayer, Level level, BlockPos pos) {
      Intrinsics.checkNotNullParameter($pPlayer, "$pPlayer");
      Intrinsics.checkNotNull(level);
      if (level.getBlockState(pos).is((Block)ModBlocks.FUMO_25.get())) {
         Intrinsics.checkNotNull(pos);
         if ($pPlayer.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0) {
            return true;
         }
      }

      return false;
   }

   private static final void removed$lambda$2(FuMO25Menu this$0, Player $pPlayer, Level var2, BlockPos var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($pPlayer, "$pPlayer");
      ItemStack para = this$0.container.getItem(0);
      if (!para.isEmpty()) {
         $pPlayer.getInventory().placeItemBackInInventory(para);
      }

      this$0.container.removeItemNoUpdate(0);
      this$0.resetPos();
   }

   @EventBusSubscriber(bus = Bus.FORGE)
      public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public final void onFuMO25MenuOpened(@NotNull Open event) {
         Intrinsics.checkNotNullParameter(event, "event");
         AbstractContainerMenu var4 = event.getContainer();
         FuMO25Menu var10000 = var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null;
         if ((var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null) != null) {
            FuMO25Menu menu = var10000;
            Player var5 = event.getEntity();
            ServerPlayer var6 = var5 instanceof ServerPlayer ? (ServerPlayer)var5 : null;
            if ((var5 instanceof ServerPlayer ? (ServerPlayer)var5 : null) != null) {
               ServerPlayer player = var6;
               menu.getSelfPos().ifPresent(_a0 -> FuMO25Menu.Companion.onFuMO25MenuOpened$lambda$0(player, (BlockPos)_a0));
            }
         }
      }

      @SubscribeEvent
      public final void onFuMO25MenuClosed(@NotNull Close event) {
         Intrinsics.checkNotNullParameter(event, "event");
         if (event.getContainer() instanceof FuMO25Menu) {
            Player var3 = event.getEntity();
            ServerPlayer var10000 = var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null;
            if ((var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null) != null) {
               ServerPlayer player = var10000;
               MinecraftUtil.sendPacketTo((Player)player, RadarMenuCloseMessage.INSTANCE);
            }
         }
      }

      private static final Unit onFuMO25MenuOpened$lambda$0(ServerPlayer $player, BlockPos it) {
         Intrinsics.checkNotNullParameter($player, "$player");
         Intrinsics.checkNotNullParameter(it, "it");
         MinecraftUtil.sendPacketTo((Player)$player, new RadarMenuOpenMessage(it));
         return Unit.INSTANCE;
      }

      private static final void onFuMO25MenuOpened$lambda$1(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         $tmp0.invoke(p0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class ParaSlot extends Slot {
      public ParaSlot(@NotNull Container pContainer, int pSlot, int pX, int pY) {
         super(pContainer, pSlot, pX, pY);
         Intrinsics.checkNotNullParameter(pContainer, "pContainer");
      }

      public boolean mayPlace(@NotNull ItemStack pStack) {
         Intrinsics.checkNotNullParameter(pStack, "pStack");
         return pStack.is((Item)ModItems.FIRING_PARAMETERS.get());
      }
   }
}
