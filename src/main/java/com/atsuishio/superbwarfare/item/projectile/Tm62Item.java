package com.atsuishio.superbwarfare.item.projectile;

import com.atsuishio.superbwarfare.client.renderer.item.Tm62ItemRenderer;
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.item.DispenserLaunchable;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Consumer;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

public class Tm62Item extends Item implements DispenserLaunchable {
   public Tm62Item() {
      super(new Properties().stacksTo(8));
   }

   public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      super.initializeClient(consumer);
      consumer.accept(new IClientItemExtensions() {
         private BlockEntityWithoutLevelRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               BlockEntityRenderDispatcher var10003 = MinecraftUtil.getMc().getBlockEntityRenderDispatcher();
               Intrinsics.checkNotNullExpressionValue(var10003, "getBlockEntityRenderDispatcher(...)");
               EntityModelSet var10004 = MinecraftUtil.getMc().getEntityModels();
               Intrinsics.checkNotNullExpressionValue(var10004, "getEntityModels(...)");
               this.renderer = new Tm62ItemRenderer(var10003, var10004);
            }

            BlockEntityWithoutLevelRenderer var10000 = this.renderer;
            Intrinsics.checkNotNull(this.renderer);
            return var10000;
         }
      });
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide) {
         float randomRot = (float)Mth.clamp((2 * Math.random() - 1) * 180, -180.0, 180.0);
         Tm62Entity entity = new Tm62Entity((LivingEntity)player, level, player.isShiftKeyDown());
         entity.moveTo(player.getX(), player.getY() + 1.1, player.getZ(), randomRot, 0.0F);
         entity.setYBodyRot(randomRot);
         entity.setYHeadRot(randomRot);
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z);
         level.addFreshEntity(entity);
      }

      player.getCooldowns().addCooldown(this, 20);
      if (!player.getAbilities().instabuild) {
         stack.shrink(1);
      }

      InteractionResultHolder var10000 = InteractionResultHolder.success(stack);
      Intrinsics.checkNotNullExpressionValue(var10000, "success(...)");
      return var10000;
   }

   @NotNull
   @Override
   public DispenseItemBehavior getLaunchBehavior() {
      return (DispenseItemBehavior)(new DefaultDispenseItemBehavior() {
         public ItemStack execute(BlockSource pSource, ItemStack pStack) {
            Intrinsics.checkNotNullParameter(pSource, "pSource");
            Intrinsics.checkNotNullParameter(pStack, "pStack");
            ServerLevel var10000 = pSource.getLevel();
            Intrinsics.checkNotNullExpressionValue(var10000, "getLevel(...)");
            Level level = (Level)var10000;
            Position position = DispenserBlock.getDispensePosition(pSource);
            Direction direction = (Direction)pSource.getBlockState().getValue((Property)DispenserBlock.FACING);
            Object var10002 = ModEntities.TM_62.get();
            Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
            Tm62Entity tm62 = new Tm62Entity((EntityType<Tm62Entity>)var10002, level);
            tm62.setPos(position.x(), position.y(), position.z());
            float randomRot = (float)RangesKt.coerceIn((2 * Math.random() - 1) * 180, -180.0, 180.0);
            int pX = direction.getStepX();
            int pY = direction.getStepY();
            int pZ = direction.getStepZ();
            tm62.shoot(pX, pY, pZ, 0.2F, 25.0F);
            tm62.setYRot(randomRot);
            tm62.yRotO = tm62.getYRot();
            level.addFreshEntity(tm62);
            pStack.shrink(1);
            return pStack;
         }
      });
   }
}
