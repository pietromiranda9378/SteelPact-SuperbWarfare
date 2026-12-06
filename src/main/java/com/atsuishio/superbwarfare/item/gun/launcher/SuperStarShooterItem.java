package com.atsuishio.superbwarfare.item.gun.launcher;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.model.item.SuperStarShooterItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class SuperStarShooterItem extends GunGeoItem {
   public SuperStarShooterItem() {
      super(new Properties().rarity(ModRarities.SUPERB));
   }

   @NotNull
   @Override
   public Supplier<? extends GeoItemRenderer<?>> getRenderer() {
      Supplier var10000 = GunRendererBuilder.simple(SuperStarShooterItem::getRenderer$lambda$0);
      Intrinsics.checkNotNullExpressionValue(var10000, "simple(...)");
      return var10000;
   }

   @Override
   public void tick(@Nullable Entity shooter, @NotNull GunData data, boolean inMainHand) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter != null) {
         Level var10000 = shooter.level();
         if (var10000 != null) {
            Level level = var10000;
            if (level.isNight() && level.getGameTime() % 84L == 0L && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
               data.ammo.add(1);
               if (inMainHand && shooter instanceof ServerPlayer var5) {
                  Object var10001 = ModSounds.STAR_RECOVER.get();
                  Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                  SoundToolKt.playLocalSound(var5, (SoundEvent)var10001, SoundSource.PLAYERS, 0.5F, 1.0F);
               }
            }

            return;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   @Override
   public IClientItemExtensions getClientExtensions() {
      return new IClientItemExtensions() {
         private final BlockEntityWithoutLevelRenderer renderer;
         private final ArmPose POSE;

         {
            Object var10001 = SuperStarShooterItem.this.getRenderer().get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            this.renderer = (BlockEntityWithoutLevelRenderer)var10001;
            var10001 = ArmPose.create("SuperStarShooterItem", false, (model, entity, arm) -> POSE$lambda$0(model, entity, arm));
            Intrinsics.checkNotNullExpressionValue(var10001, "create(...)");
            this.POSE = (ArmPose)var10001;
         }

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return this.renderer;
         }

         public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack stack) {
            Intrinsics.checkNotNullParameter(entityLiving, "entityLiving");
            Intrinsics.checkNotNullParameter(hand, "hand");
            Intrinsics.checkNotNullParameter(stack, "stack");
            return !stack.isEmpty() && entityLiving.getUsedItemHand() == hand ? this.POSE : ArmPose.EMPTY;
         }

         private static final void POSE$lambda$0(HumanoidModel model, LivingEntity entity, HumanoidArm arm) {
            Intrinsics.checkNotNullParameter(model, "model");
            Intrinsics.checkNotNullParameter(arm, "arm");
            if (arm != HumanoidArm.LEFT) {
               model.rightArm.xRot = -1.2217305F + model.head.xRot;
               model.rightArm.yRot = 0.0F;
               model.rightArm.zRot = 0.0F;
               model.leftArm.xRot = -1.2217305F + model.head.xRot;
               model.leftArm.yRot = 0.0F;
               model.leftArm.zRot = 0.0F;
            }
         }
      };
   }

   private static final GeoModel getRenderer$lambda$0() {
      return new SuperStarShooterItemModel();
   }
}
