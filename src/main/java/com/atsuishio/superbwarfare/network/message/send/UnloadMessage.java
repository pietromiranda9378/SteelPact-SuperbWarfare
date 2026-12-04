package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class UnloadMessage extends ServerPacketPayload {
   @NotNull
   public static final UnloadMessage INSTANCE = new UnloadMessage();

   private UnloadMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof GunItem) {
         GunData.Companion var10000 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
         data.withdrawAmmo((Entity)player);
         data.save();
         Object var10001 = ModSounds.EDIT.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         SoundTool.playLocalSound(player, (SoundEvent)var10001, 1.0F, 1.0F);
      }
   }
}
