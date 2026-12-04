package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.TraceTool;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;

public final class InteractMessage extends ServerPacketPayload {
   @NotNull
   public static final InteractMessage INSTANCE = new InteractMessage();

   private InteractMessage() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      CompoundTag tag = stack.getOrCreateTag();
      if (stack.is((Item)ModItems.MONITOR.get()) && tag.getBoolean("Using") && tag.getBoolean("Linked") && !player.getCooldowns().isOnCooldown(stack.getItem())
         )
       {
         Level var10000 = player.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         String var10001 = tag.getString("LinkedDrone");
         Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
         DroneEntity var9 = EntityFindUtil.findDrone(var10000, var10001);
         if (var9 == null) {
            return;
         }

         DroneEntity drone = var9;
         Vec3 looking = Vec3.atLowerCornerOf(
            (Vec3i)player.level()
               .clip(
                  new ClipContext(
                     drone.getEyePosition(), drone.getEyePosition().add(drone.getLookAngle().scale(2.0)), Block.OUTLINE, Fluid.NONE, (Entity)player
                  )
               )
               .getBlockPos()
         );
         BlockPos blockPos = BlockPos.containing(looking.x(), looking.y(), looking.z());
         player.level()
            .getBlockState(blockPos)
            .use(
               player.level(),
               (Player)player,
               InteractionHand.MAIN_HAND,
               BlockHitResult.miss(new Vec3(blockPos.getX(), blockPos.getY(), blockPos.getZ()), Direction.UP, blockPos)
            );
         Entity var10 = TraceTool.findLookingEntity(drone, 2.0);
         if (var10 == null) {
            return;
         }

         Entity lookingEntity = var10;
         player.attack(lookingEntity);
         player.getCooldowns().addCooldown(stack.getItem(), 13);
      }
   }
}
