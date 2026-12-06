package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class TruckEntity extends GeoVehicleEntity {
   @NotNull
   public static final TruckEntity.Companion Companion = new TruckEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> GREEN;

   public TruckEntity(@NotNull EntityType<TruckEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(GREEN, false);
   }

   public final boolean isGreen() {
      return EntityUtilKt.<Boolean>getValue(GREEN, this, $$delegatedProperties[0]);
   }

   public final void setGreen(boolean var1) {
      EntityUtilKt.setValue(GREEN, this, $$delegatedProperties[0], var1);
   }

   private static Object isGreen$delegate(TruckEntity var0) {
      return GREEN;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Green", this.isGreen());
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      this.setGreen(compound.getBoolean("Green"));
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() == Items.LIME_DYE && !this.isGreen()) {
         this.setGreen(true);
         if (!player.isCreative()) {
            stack.shrink(1);
         }

         this.level().playSound(null, this, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 2.0F, 1.0F);
         InteractionResult var4 = InteractionResult.sidedSuccess(this.level().isClientSide());
         Intrinsics.checkNotNullExpressionValue(var4, "sidedSuccess(...)");
         return var4;
      } else if (stack.getItem() == Items.RED_DYE && this.isGreen()) {
         this.setGreen(false);
         if (!player.isCreative()) {
            stack.shrink(1);
         }

         this.level().playSound(null, this, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 2.0F, 1.0F);
         InteractionResult var10000 = InteractionResult.sidedSuccess(this.level().isClientSide());
         Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
         return var10000;
      } else {
         return super.interact(player, hand);
      }
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> TruckEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.decoyInputDown()) {
         this.horn();
      }
   }

   private static final float getDamageModifier$lambda$0(TruckEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.25F) * damage;
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(TruckEntity.class, "isGreen", "isGreen()Z", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(TruckEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GREEN = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
