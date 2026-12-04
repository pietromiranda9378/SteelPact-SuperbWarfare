package com.atsuishio.superbwarfare.item.projectile;

import com.atsuishio.superbwarfare.entity.projectile.EDDEntity;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EDDItem extends Item {
   public EDDItem() {
      super(new Properties());
   }

   public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, @NotNull List<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      Intrinsics.checkNotNullParameter(pTooltipComponents, "pTooltipComponents");
      Intrinsics.checkNotNullParameter(pIsAdvanced, "pIsAdvanced");
      MutableComponent var10001 = Component.translatable("des.superbwarfare.edd").withStyle(ChatFormatting.GRAY);
      Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
      pTooltipComponents.add(var10001);
   }

   @NotNull
   public InteractionResult useOn(@NotNull UseOnContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      BlockPos pos = context.getClickedPos();
      Direction direction = context.getClickedFace();
      BlockPos relative = pos.relative(direction);
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      if (player != null) {
         Intrinsics.checkNotNull(direction);
         Intrinsics.checkNotNull(stack);
         Intrinsics.checkNotNull(relative);
         if (!this.mayPlace(player, direction, stack, relative)) {
            return InteractionResult.FAIL;
         }
      }

      if (direction.getAxis().isVertical()) {
         return InteractionResult.FAIL;
      } else {
         Level level = context.getLevel();
         LivingEntity var10003 = (LivingEntity)player;
         Intrinsics.checkNotNull(level);
         Intrinsics.checkNotNull(relative);
         Intrinsics.checkNotNull(direction);
         Intrinsics.checkNotNull(pos);
         Vec3 var10010 = context.getClickLocation();
         Intrinsics.checkNotNullExpressionValue(var10010, "getClickLocation(...)");
         EDDEntity entity = new EDDEntity(null, var10003, level, relative, direction, this.getCornerFromHit(direction, pos, var10010), 1, null);
         if (entity.survives()) {
            if (!level.isClientSide) {
               entity.playPlacementSound();
               level.gameEvent((Entity)player, GameEvent.ENTITY_PLACE, entity.position());
               level.addFreshEntity((Entity)entity);
            }

            stack.shrink(1);
            InteractionResult var10000 = InteractionResult.sidedSuccess(level.isClientSide);
            Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
            return var10000;
         } else {
            return InteractionResult.CONSUME;
         }
      }
   }

   public boolean mayPlace(@NotNull Player player, @NotNull Direction direction, @NotNull ItemStack stack, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return !player.level().isOutsideBuildHeight(pos) && player.mayUseItemAt(pos, direction, stack);
   }

   public final int getCornerFromHit(@NotNull Direction face, @NotNull BlockPos pos, @NotNull Vec3 hitVec) {
      Intrinsics.checkNotNullParameter(face, "face");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      double x = hitVec.x;
      double y = hitVec.y;
      double z = hitVec.z;
      boolean top = y > pos.getY() + 0.5;

      boolean left = switch (face) {
         case WEST -> z < pos.getZ() + 0.5;
         case EAST -> z > pos.getZ() + 0.5;
         case SOUTH -> x < pos.getX() + 0.5;
         case NORTH -> x > pos.getX() + 0.5;
         default -> false;
      };
      return left && top ? 0 : (left ? 1 : (!top ? 2 : 3));
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Direction.values().length];

         try {
            var0[Direction.WEST.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[Direction.EAST.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Direction.SOUTH.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Direction.NORTH.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
