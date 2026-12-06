package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public final class ParachuteMessage extends ServerPacketPayload {
   @NotNull
   public static final ParachuteMessage INSTANCE = new ParachuteMessage();

   private ParachuteMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      ServerPlayer player = this.sender($this$handler);
      CuriosApi.getCuriosInventory((LivingEntity)player).ifPresent(_a0 -> ParachuteMessage.handler$lambda$2(player, (ICuriosItemHandler)_a0));
   }

   private static final Unit handler$lambda$2$lambda$0(ServerPlayer $player, SlotResult s) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(s, "s");
      ItemStack stack = s.stack();
      if (!$player.getCooldowns().isOnCooldown(stack.getItem())) {
         CompoundTag tag = stack.getOrCreateTag();
         if (!tag.getBoolean("Open") && $player.getDeltaMovement().y < -0.6 && $player.fallDistance > 4.0F) {
            tag.putBoolean("Open", true);
            $player.getCooldowns().addCooldown(stack.getItem(), 10);
            $player.level()
               .playSound(null, $player.getX(), $player.getY(), $player.getZ(), (SoundEvent)ModSounds.PARACHUTE_OPEN.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         } else if (tag.getBoolean("Open")) {
            tag.putBoolean("Open", false);
            $player.getCooldowns().addCooldown(stack.getItem(), 10);
            $player.level()
               .playSound(null, $player.getX(), $player.getY(), $player.getZ(), (SoundEvent)ModSounds.PARACHUTE_CLOSE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }
      }

      return Unit.INSTANCE;
   }

   private static final void handler$lambda$2$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit handler$lambda$2(ServerPlayer $player, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.PARACHUTE.get()).ifPresent(_a0 -> ParachuteMessage.handler$lambda$2$lambda$0($player, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void handler$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }
}
