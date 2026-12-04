package com.atsuishio.superbwarfare.item.ammo;

import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AmmoBoxItem extends Item {
   public AmmoBoxItem() {
      super(new Properties().stacksTo(1));
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      ItemStack stack = player.getItemInHand(hand);
      if (hand == InteractionHand.OFF_HAND) {
         InteractionResultHolder var21 = InteractionResultHolder.fail(stack);
         Intrinsics.checkNotNullExpressionValue(var21, "fail(...)");
         return var21;
      } else {
         player.getCooldowns().addCooldown(this, 10);
         Intrinsics.checkNotNull(stack);
         AmmoBoxItem.AmmoBoxData info = AmmoBoxItemKt.getAmmoBoxData(stack);
         if (!level.isClientSide()) {
            Ammo[] $this$all$iv = info.getSelectedTypes();
            int $i$f$all = 0;

            for (int var8 = $this$all$iv.length; $i$f$all < var8; $i$f$all++) {
               Ammo type = $this$all$iv[$i$f$all];
               if (player.isCrouching() && !info.isDrop()) {
                  int storedCount = type.get(player);
                  int countToStore = RangesKt.coerceAtLeast(Math.min(storedCount, type.getAmmoBoxLimit() - type.get(stack)), 0);
                  type.add(stack, countToStore);
                  type.add(player, -countToStore);
               } else {
                  int storedCount = type.get(stack);
                  int countToStore = RangesKt.coerceAtLeast(Math.min(storedCount, type.getLimit() - type.get(player)), 0);
                  type.add(player, countToStore);
                  type.add(stack, -countToStore);
               }
            }

            level.playSound(null, player.blockPosition(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (info.isDrop()) {
               Iterable $this$all$ivx = (Iterable)AmmoBoxItem.EntriesMappings.entries$0;
               $i$f$all = 0;
               boolean var10000;
               if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                  var10000 = true;
               } else {
                  label68: {
                     for (Object element$iv : $this$all$ivx) {
                        Ammo it = (Ammo)element$iv;
                        int $i$a$_all_AmmoBoxItem$use$1 = 0;
                        if (it.get(stack) > 0) {
                           var10000 = false;
                           break label68;
                        }
                     }

                     var10000 = true;
                  }
               }

               if (var10000) {
                  stack.shrink(1);
               }
            }
         }

         InteractionResultHolder var20 = InteractionResultHolder.consume(stack);
         Intrinsics.checkNotNullExpressionValue(var20, "consume(...)");
         return var20;
      }
   }

   public boolean onEntitySwing(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity.isCrouching() && entity instanceof ServerPlayer) {
         AmmoBoxItemKt.setAmmoBoxData(stack, AmmoBoxItemKt.getAmmoBoxData(stack).switchToNextType());
         ServerPlayer var10000 = (ServerPlayer)entity;
         Object var10001 = ModSounds.FIRE_RATE.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         SoundTool.playLocalSound(var10000, (SoundEvent)var10001, SoundSource.PLAYERS, 1.0F, 1.0F);
         Ammo type = AmmoBoxItemKt.getAmmoBoxData(stack).getType();
         if (type == null) {
            ((ServerPlayer)entity)
               .displayClientMessage((Component)Component.translatable("des.superbwarfare.ammo_box.type.all").withStyle(ChatFormatting.WHITE), true);
            return true;
         }

         ((ServerPlayer)entity)
            .displayClientMessage((Component)Component.translatable("des.superbwarfare.ammo_box.type." + type.name).withStyle(type.color), true);
      }

      return true;
   }

   public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(tooltipComponents, "tooltipComponents");
      Intrinsics.checkNotNullParameter(pIsAdvanced, "pIsAdvanced");
      Ammo type = AmmoBoxItemKt.getAmmoBoxData(stack).getType();
      MutableComponent var10001 = Component.translatable("des.superbwarfare.ammo_box").withStyle(ChatFormatting.GRAY);
      Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
      tooltipComponents.add(var10001);

      for (Ammo ammo : AmmoBoxItem.EntriesMappings.entries$0) {
         var10001 = Component.translatable("des.superbwarfare.ammo_box." + ammo.name).withStyle(ammo.color);
         Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
         MutableComponent var10002 = Component.empty().withStyle(ChatFormatting.RESET);
         Intrinsics.checkNotNullExpressionValue(var10002, "withStyle(...)");
         var10001 = MinecraftUtil.plus(var10001, (Component)var10002);
         var10002 = Component.literal(FormatTool.format0D$default(ammo.get(stack), null, 2, null) + (type != null && type != ammo ? " " : " ←-"))
            .withStyle(ChatFormatting.BOLD);
         Intrinsics.checkNotNullExpressionValue(var10002, "withStyle(...)");
         tooltipComponents.add(MinecraftUtil.plus(var10001, (Component)var10002));
      }
   }

   public boolean overrideOtherStackedOnMe(
      @NotNull ItemStack stack, @NotNull ItemStack other, @NotNull Slot slot, @NotNull ClickAction action, @NotNull Player player, @NotNull SlotAccess access
   ) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(other, "other");
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(action, "action");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(access, "access");
      AmmoBoxItem.AmmoBoxData info = AmmoBoxItemKt.getAmmoBoxData(stack);
      if (!info.isDrop() && other.isEmpty() && action == ClickAction.SECONDARY) {
         AmmoBoxItemKt.setAmmoBoxData(stack, AmmoBoxItemKt.getAmmoBoxData(stack).switchToNextType());
         player.playSound((SoundEvent)ModSounds.FIRE_RATE.get());
         return true;
      } else {
         return super.overrideOtherStackedOnMe(stack, other, slot, action, player, access);
      }
   }

   public boolean overrideStackedOnOther(@NotNull ItemStack stack, @NotNull Slot slot, @NotNull ClickAction action, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(action, "action");
      Intrinsics.checkNotNullParameter(player, "player");
      ItemStack slotStack = slot.getItem();
      Item slotItem = slotStack.getItem();
      AmmoBoxItem.AmmoBoxData info = AmmoBoxItemKt.getAmmoBoxData(stack);
      int count = Math.min(slotStack.getMaxStackSize(), slotStack.getCount());
      if (action == ClickAction.SECONDARY
         && (
            slotStack.isEmpty() || slotItem instanceof AmmoSupplierItem && (((AmmoSupplierItem)slotItem).getType() == info.getType() || info.getType() == null)
         )) {
         Ammo var10000 = info.getType();
         if (var10000 == null) {
            var10000 = (slotItem instanceof AmmoSupplierItem ? (AmmoSupplierItem)slotItem : null) != null
               ? (slotItem instanceof AmmoSupplierItem ? (AmmoSupplierItem)slotItem : null).getType()
               : null;
            if (var10000 == null) {
               return false;
            }
         }

         Ammo type = var10000;
         AmmoSupplierItem var17;
         if (slotStack.isEmpty()) {
            var17 = type.getItem();
         } else {
            Intrinsics.checkNotNull(slotItem, "null cannot be cast to non-null type com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem");
            var17 = (AmmoSupplierItem)slotItem;
         }

         AmmoSupplierItem newItem = var17;
         ItemStack newStack = slotStack.isEmpty() ? type.getItemStack() : slotStack.copy();
         int currentStackCount = slotStack.isEmpty() ? 0 : count;
         int currentCount = info.getSelectedAmmoCount();
         int countToStore = Math.min(newStack.getMaxStackSize() - currentStackCount, currentCount / newItem.getAmmoToAdd());
         if (countToStore > 0) {
            slot.safeInsert(newStack.copyWithCount(countToStore));
            type.add(stack, -countToStore * newItem.getAmmoToAdd());
            player.playSound((SoundEvent)ModSounds.FIRE_RATE.get());
            return true;
         }
      }

      if (!info.isDrop() && action == ClickAction.PRIMARY && slotItem instanceof AmmoSupplierItem) {
         Ammo typex = ((AmmoSupplierItem)slotItem).getType();
         int addCount = RangesKt.coerceAtMost(info.restCount(typex) / ((AmmoSupplierItem)slotItem).getAmmoToAdd(), count);
         if (addCount < 0) {
            return true;
         } else {
            typex.add(stack, addCount * ((AmmoSupplierItem)slotItem).getAmmoToAdd());
            slot.safeTake(count, addCount, player);
            player.playSound((SoundEvent)ModSounds.BULLET_SUPPLY.get());
            return true;
         }
      } else {
         return false;
      }
   }

         public static final class AmmoBoxData {
      @Nullable
      private final Ammo selectedType;
      private final boolean isDrop;
      @NotNull
      private final Map<Ammo, Integer> storedAmmo;
      @Nullable
      private final Ammo type;

      public AmmoBoxData(@Nullable Ammo selectedType, boolean isDrop, @NotNull Map<Ammo, Integer> storedAmmo) {
         super();
         Intrinsics.checkNotNullParameter(storedAmmo, "storedAmmo");
         this.selectedType = selectedType;
         this.isDrop = isDrop;
         this.storedAmmo = storedAmmo;
         this.type = this.isDrop ? null : this.selectedType;
      }

      // $VF: synthetic method
      public AmmoBoxData(Ammo var1, boolean var2, Map var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 1) != 0) {
            var1 = null;
         }

         if ((var4 & 2) != 0) {
            var2 = false;
         }

         if ((var4 & 4) != 0) {
            var3 = MapsKt.emptyMap();
         }

         this(var1, var2, var3);
      }

      @Nullable
      public final Ammo getSelectedType() {
         return this.selectedType;
      }

      public final boolean isDrop() {
         return this.isDrop;
      }

      @NotNull
      public final Map<Ammo, Integer> getStoredAmmo() {
         return this.storedAmmo;
      }

      @Nullable
      public final Ammo getType() {
         return this.type;
      }

      @NotNull
      public final Ammo[] getSelectedTypes() {
         Ammo[] var10000;
         if (this.type == null) {
            Collection $this$toTypedArray$iv = (Collection)AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0;
            int $i$f$toTypedArray = 0;
            var10000 = $this$toTypedArray$iv.toArray(new Ammo[0]);
         } else {
            Ammo[] var4 = new Ammo[]{this.type};
            var10000 = var4;
         }

         return var10000;
      }

      public final int getSelectedAmmoCount() {
         Integer var10000 = this.storedAmmo.get(this.type);
         return var10000 != null ? var10000 : 0;
      }

      public final int restCount(@NotNull Ammo type) {
         Intrinsics.checkNotNullParameter(type, "type");
         int var10000 = type.getAmmoBoxLimit();
         Integer var10001 = this.storedAmmo.get(type);
         return var10000 - (var10001 != null ? var10001 : 0);
      }

      @NotNull
      public final AmmoBoxItem.AmmoBoxData switchToNextType() {
         if (this.isDrop) {
            return this;
         } else if (this.type == null) {
            return copy$default(this, (Ammo)AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.get(0), false, null, 6, null);
         } else {
            return this.type.ordinal() == AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.size() - 1
               ? copy$default(this, null, false, null, 6, null)
               : copy$default(this, (Ammo)AmmoBoxItem.AmmoBoxData.EntriesMappings.entries$0.get(this.type.ordinal() + 1), false, null, 6, null);
         }
      }

      @NotNull
      public final AmmoBoxItem.AmmoBoxData asDrop() {
         return copy$default(this, null, true, null, 4, null);
      }

      @Nullable
      public final Ammo component1() {
         return this.selectedType;
      }

      public final boolean component2() {
         return this.isDrop;
      }

      @NotNull
      public final Map<Ammo, Integer> component3() {
         return this.storedAmmo;
      }

      @NotNull
      public final AmmoBoxItem.AmmoBoxData copy(@Nullable Ammo selectedType, boolean isDrop, @NotNull Map<Ammo, Integer> storedAmmo) {
         Intrinsics.checkNotNullParameter(storedAmmo, "storedAmmo");
         return new AmmoBoxItem.AmmoBoxData(selectedType, isDrop, storedAmmo);
      }

      // $VF: synthetic method
      public static AmmoBoxItem.AmmoBoxData copy$default(AmmoBoxItem.AmmoBoxData var0, Ammo var1, boolean var2, Map var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.selectedType;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.isDrop;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.storedAmmo;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "AmmoBoxData(selectedType=" + this.selectedType + ", isDrop=" + this.isDrop + ", storedAmmo=" + this.storedAmmo + ")";
      }

      @Override
      public int hashCode() {
         int result = this.selectedType == null ? 0 : this.selectedType.hashCode();
         result = result * 31 + Boolean.hashCode(this.isDrop);
         return result * 31 + this.storedAmmo.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AmmoBoxItem.AmmoBoxData var2)) {
            return false;
         } else if (this.selectedType != var2.selectedType) {
            return false;
         } else {
            return this.isDrop != var2.isDrop ? false : Intrinsics.areEqual(this.storedAmmo, var2.storedAmmo);
         }
      }

      public AmmoBoxData() {
         this(null, false, null, 7, null);
      }

      // $VF: synthetic class
            public class EntriesMappings {
         // $VF: synthetic field
         public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
      }
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
