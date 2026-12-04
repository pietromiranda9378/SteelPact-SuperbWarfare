package com.atsuishio.superbwarfare.item;

import com.atsuishio.superbwarfare.client.renderer.item.LungeMineRenderer;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Consumer;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LungeMine extends Item implements GeoItem {
   @NotNull
   public static final LungeMine.Companion Companion = new LungeMine.Companion(null);
   @NotNull
   private final AnimatableInstanceCache cache;
   @Nullable
   private static ItemDisplayContext transformType;

   public LungeMine() {
      super(new Properties().stacksTo(4));
      AnimatableInstanceCache var10001 = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
      Intrinsics.checkNotNullExpressionValue(var10001, "createInstanceCache(...)");
      this.cache = var10001;
   }

   public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      super.initializeClient(consumer);
      consumer.accept(new IClientItemExtensions() {
         private final BlockEntityWithoutLevelRenderer renderer = (BlockEntityWithoutLevelRenderer)(new LungeMineRenderer());
         private final ArmPose LUNGE_MINE_POSE;

         {
            ArmPose var10001 = ArmPose.create("LungeMine", false, <unrepresentable>::LUNGE_MINE_POSE$lambda$0);
            Intrinsics.checkNotNullExpressionValue(var10001, "create(...)");
            this.LUNGE_MINE_POSE = var10001;
         }

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return this.renderer;
         }

         public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            Intrinsics.checkNotNullParameter(entityLiving, "entityLiving");
            Intrinsics.checkNotNullParameter(itemStack, "itemStack");
            return !itemStack.isEmpty() && entityLiving.getUsedItemHand() == hand ? this.LUNGE_MINE_POSE : ArmPose.EMPTY;
         }

         private static final void LUNGE_MINE_POSE$lambda$0(HumanoidModel model, LivingEntity var1, HumanoidArm arm) {
            if (arm != HumanoidArm.LEFT) {
               Intrinsics.checkNotNull(model);
               model.rightArm.xRot = (float) (Math.PI / 9) + model.head.xRot;
               model.rightArm.yRot = (float) (-Math.PI / 15);
               model.leftArm.xRot = (float) (-Math.PI / 4) + model.head.xRot;
               model.leftArm.yRot = (float) (Math.PI * 2.0 / 9.0);
            }
         }
      });
   }

   public final void getTransformType(@Nullable ItemDisplayContext type) {
      transformType = type;
   }

   private final PlayState idlePredicate(AnimationState<LungeMine> event) {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         return PlayState.STOP;
      } else {
         LocalPlayer player = var10000;
         if (ClientEventHandler.lungeSprint > 0) {
            return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.sprint"));
         } else if (ClientEventHandler.lungeDraw > 0) {
            return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.draw"));
         } else if (ClientEventHandler.lungeAttack > 0) {
            return event.setAndContinue(RawAnimation.begin().thenPlay("animation.lunge_mine.fire"));
         } else {
            return player.isSprinting() && player.onGround() && ClientEventHandler.lungeDraw == 0
               ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.lunge_mine.run"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.lunge_mine.idle"));
         }
      }
   }

   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      AnimationController idleController = new AnimationController((GeoAnimatable)this, "idleController", 2, LungeMine::registerControllers$lambda$0);
      AnimationController[] var3 = new AnimationController[]{idleController};
      data.add(var3);
   }

   @NotNull
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public boolean onEntitySwing(@Nullable ItemStack stack, @Nullable LivingEntity entity) {
      return false;
   }

   public boolean shouldCauseReequipAnimation(@Nullable ItemStack oldStack, @Nullable ItemStack newStack, boolean slotChanged) {
      return false;
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player playerIn, @NotNull InteractionHand handIn) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(playerIn, "playerIn");
      Intrinsics.checkNotNullParameter(handIn, "handIn");
      ItemStack stack = playerIn.getItemInHand(handIn);
      if (playerIn instanceof ServerPlayer) {
         level.playSound(null, ((ServerPlayer)playerIn).getOnPos(), (SoundEvent)ModSounds.LUNGE_MINE_GROWL.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
      }

      if (!playerIn.level().isClientSide()) {
         MobEffectInstance var10001 = new MobEffectInstance;
         MobEffect var10003 = MobEffects.MOVEMENT_SPEED;
         int var5;
         if (playerIn.hasEffect(MobEffects.MOVEMENT_SPEED)) {
            MobEffectInstance var10005 = playerIn.getEffect(MobEffects.MOVEMENT_SPEED);
            Intrinsics.checkNotNull(var10005);
            var5 = var10005.getAmplifier();
         } else {
            var5 = 0;
         }

         var10001./* $VF: Unable to resugar constructor */<init>(var10003, 100, var5 + 2);
         playerIn.addEffect(var10001);
      } else {
         ClientEventHandler.lungeSprint = 180;
      }

      playerIn.getCooldowns().addCooldown(stack.getItem(), 300);
      InteractionResultHolder var10000 = InteractionResultHolder.consume(stack);
      Intrinsics.checkNotNullExpressionValue(var10000, "consume(...)");
      return var10000;
   }

   public boolean canAttackBlock(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(player, "player");
      return false;
   }

   private static final PlayState registerControllers$lambda$0(LungeMine this$0, AnimationState it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      return this$0.idlePredicate(it);
   }

      public static final class Companion {
      private Companion() {
      }

      @Nullable
      public final ItemDisplayContext getTransformType() {
         return LungeMine.transformType;
      }

      public final void setTransformType(@Nullable ItemDisplayContext var1) {
         LungeMine.transformType = <set-?>;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
