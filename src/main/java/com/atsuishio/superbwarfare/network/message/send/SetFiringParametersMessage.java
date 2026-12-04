package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.SoundTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class SetFiringParametersMessage extends ServerPacketPayload {
   @NotNull
   public static final SetFiringParametersMessage INSTANCE = new SetFiringParametersMessage();

   private SetFiringParametersMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getOffhandItem();
      ItemStack mainStack = player.getMainHandItem();
      boolean lookAtEntity = false;
      Entity lookingEntity = TraceTool.findLookingEntity((Entity)player, 520.0);
      BlockHitResult result = player.level()
         .clip(
            new ClipContext(
               player.getEyePosition(), player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)), Block.OUTLINE, Fluid.NONE, (Entity)player
            )
         );
      BlockPos hitPos = result.getBlockPos();
      if (lookingEntity != null && !player.isShiftKeyDown()) {
         lookAtEntity = true;
      }

      if (stack.is((Item)ModItems.FIRING_PARAMETERS.get())) {
         Intrinsics.checkNotNull(stack);
         FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
         boolean isDepressed = parameters.isDepressed();
         int radius = parameters.radius();
         if (lookAtEntity) {
            BlockPos var10003 = lookingEntity.blockPosition();
            Intrinsics.checkNotNullExpressionValue(var10003, "blockPosition(...)");
            FiringParametersItemKt.setFiringParameters(stack, new FiringParametersItem.Parameters(var10003, radius, isDepressed));
         } else {
            Intrinsics.checkNotNull(hitPos);
            FiringParametersItemKt.setFiringParameters(stack, new FiringParametersItem.Parameters(hitPos, radius, isDepressed));
         }

         BlockPos pos = FiringParametersItemKt.getFiringParameters(stack).pos();
         player.displayClientMessage(
            (Component)Component.translatable("tips.superbwarfare.mortar.target_pos")
               .withStyle(ChatFormatting.GRAY)
               .append((Component)Component.literal("[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]")),
            true
         );
      }

      Item item = mainStack.getItem();
      if (item instanceof ArtilleryIndicatorItem) {
         BlockPos var10000;
         if (lookAtEntity) {
            Intrinsics.checkNotNull(lookingEntity);
            var10000 = BlockPos.containing((Position)lookingEntity.getBoundingBox().getCenter());
         } else {
            var10000 = hitPos;
         }

         BlockPos pos = var10000;
         Intrinsics.checkNotNull(mainStack);
         FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(mainStack);
         boolean isDepressed = parameters.isDepressed();
         int radius = parameters.radius();
         Intrinsics.checkNotNull(pos);
         FiringParametersItemKt.setFiringParameters(mainStack, new FiringParametersItem.Parameters(pos, radius, isDepressed));
         player.displayClientMessage(
            (Component)Component.translatable("tips.superbwarfare.mortar.target_pos")
               .withStyle(ChatFormatting.GRAY)
               .append((Component)Component.literal("[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "]")),
            true
         );
         Object var10001 = ModSounds.CANNON_ZOOM_IN.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         SoundTool.playLocalSound(player, (SoundEvent)var10001, 2.0F, 1.0F);
         ((ArtilleryIndicatorItem)item).setTarget(mainStack, (Player)player);
      }
   }
}
