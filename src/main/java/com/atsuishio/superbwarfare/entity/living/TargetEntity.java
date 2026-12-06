package com.atsuishio.superbwarfare.entity.living;

import com.atsuishio.superbwarfare.client.animation.entity.TargetAnimationInstance;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TargetEntity extends LivingEntity {
   @NotNull
   public static final TargetEntity.Companion Companion = new TargetEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @Nullable
   private final TargetAnimationInstance animationInstance;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> DOWN_TIME;
   @NotNull
   private static final DamageModifier DAMAGE_MODIFIER;

   public TargetEntity(@NotNull EntityType<TargetEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.animationInstance = this.level().isClientSide ? new TargetAnimationInstance(this) : null;
      super.noCulling = true;
   }

   @Nullable
   public TargetAnimationInstance getAnimationInstance() {
      return this.animationInstance;
   }

   public int getDownTime() {
      return EntityUtilKt.getValue(DOWN_TIME, this, $$delegatedProperties[0]).intValue();
   }

   public void setDownTime(int var1) {
      EntityUtilKt.setValue(DOWN_TIME, this, $$delegatedProperties[0], var1);
   }

   private static Object getDownTime$delegate(TargetEntity var0) {
      return DOWN_TIME;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(DOWN_TIME, 0);
   }

   protected float getStandingEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pSize) {
      Intrinsics.checkNotNullParameter(pPose, "pPose");
      Intrinsics.checkNotNullParameter(pSize, "pSize");
      return 1.57F;
   }

   @NotNull
   public Iterable<ItemStack> getArmorSlots() {
      NonNullList var10000 = NonNullList.withSize(1, ItemStack.EMPTY);
      Intrinsics.checkNotNullExpressionValue(var10000, "withSize(...)");
      return (Iterable<ItemStack>)var10000;
   }

   @NotNull
   public ItemStack getItemBySlot(@NotNull EquipmentSlot pSlot) {
      Intrinsics.checkNotNullParameter(pSlot, "pSlot");
      ItemStack var10000 = ItemStack.EMPTY;
      Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
      return var10000;
   }

   public void setItemSlot(@NotNull EquipmentSlot pSlot, @NotNull ItemStack pStack) {
      Intrinsics.checkNotNullParameter(pSlot, "pSlot");
      Intrinsics.checkNotNullParameter(pStack, "pStack");
   }

   public boolean causeFallDamage(float l, float d, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(source, "source");
      return false;
   }

   public boolean shouldRenderAtSqrDistance(double pDistance) {
      return true;
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (source.is(DamageTypes.GENERIC_KILL)) {
         this.remove(RemovalReason.KILLED);
         return super.hurt(source, amount);
      } else {
         float amountx = DAMAGE_MODIFIER.compute(source, amount);
         if (!(amountx <= 0.0F) && this.getDownTime() <= 0) {
            if (!this.level().isClientSide()) {
               this.level()
                  .playSound(null, BlockPos.containing(this.getX(), this.getY(), this.getZ()), (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
            }

            return super.hurt(source, amountx);
         } else {
            return false;
         }
      }
   }

   public boolean isPickable() {
      return this.getDownTime() == 0;
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      if (!player.getMainHandItem().isEmpty() && !player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
         return InteractionResult.PASS;
      } else {
         if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
               this.discard();
            }

            if (!player.getAbilities().instabuild) {
               player.addItem(new ItemStack((ItemLike)ModItems.TARGET_DEPLOYER.get()));
            }
         } else {
            this.lookAt(Anchor.EYES, new Vec3(player.getX(), this.getY(), player.getZ()));
            this.setXRot(0.0F);
            super.xRotO = this.getXRot();
            this.setDownTime(0);
         }

         InteractionResult var10000 = InteractionResult.sidedSuccess(this.level().isClientSide());
         Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
         return var10000;
      }
   }

   public void tick() {
      super.tick();
      if (this.getDownTime() > 0) {
         this.setDownTime(this.getDownTime() - 1);
      }
   }

   @NotNull
   public Vec3 getDeltaMovement() {
      return new Vec3(0.0, 0.0, 0.0);
   }

   public boolean isPushable() {
      return false;
   }

   @NotNull
   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   protected void doPush(@NotNull Entity entityIn) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
   }

   protected void pushEntities() {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
      this.setNoGravity(true);
   }

   protected void tickDeath() {
      super.deathTime++;
      if (super.deathTime >= 100) {
         this.spawnAtLocation(new ItemStack((ItemLike)ModItems.TARGET_DEPLOYER.get()));
         this.remove(RemovalReason.KILLED);
      }
   }

   @Nullable
   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ModItems.TARGET_DEPLOYER.get());
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(TargetEntity.class, "downTime", "getDownTime()I", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(TargetEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DOWN_TIME = var10000;
      DamageModifier var1 = DamageModifier.Companion.createDefaultModifier();
      ResourceKey var10001 = DamageTypes.LIGHTNING_BOLT;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.LIGHTNING_BOLT, "LIGHTNING_BOLT");
      DamageModifier var2 = var1.immuneTo(var10001);
      var10001 = DamageTypes.FALLING_ANVIL;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.FALLING_ANVIL, "FALLING_ANVIL");
      DamageModifier var3 = var2.immuneTo(var10001);
      var10001 = DamageTypes.MAGIC;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.MAGIC, "MAGIC");
      DAMAGE_MODIFIER = var3.immuneTo(var10001);
   }

      public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() { return Companion.createAttributes(); }
   @EventBusSubscriber
   public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public static void __sub_onTargetDown_1(@NotNull LivingDeathEvent event) {
         Companion.onTargetDown(event);
      }

      public final void onTargetDown(@NotNull LivingDeathEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         LivingEntity var4 = event.getEntity();
         TargetEntity var10000 = var4 instanceof TargetEntity ? (TargetEntity)var4 : null;
         if ((var4 instanceof TargetEntity ? (TargetEntity)var4 : null) != null) {
            TargetEntity entity = var10000;
            if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
               Entity sourceEntity = event.getSource().getEntity();
               event.setCanceled(true);
               entity.setHealth(entity.getMaxHealth());
               if (sourceEntity instanceof Player) {
                  Object[] var5 = new Object[]{FormatTool.format1D(entity.position().distanceTo(((Player)sourceEntity).position()), "m")};
                  ((Player)sourceEntity).displayClientMessage((Component)Component.translatable("tips.superbwarfare.target.down", var5), true);
                  Player var6 = (Player)sourceEntity;
                  Object var10001 = ModSounds.TARGET_DOWN.get();
                  Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                  SoundToolKt.playLocalSound(var6, (SoundEvent)var10001, 1.0F, 1.0F);
                  entity.setDownTime(40);
               }
            }
         }
      }

      @NotNull
      public final Builder createAttributes() {
         Builder var10000 = Mob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.ARMOR, 0.0)
            .add(Attributes.ATTACK_DAMAGE, 0.0)
            .add(Attributes.FOLLOW_RANGE, 16.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.FLYING_SPEED, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
         return var10000;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
