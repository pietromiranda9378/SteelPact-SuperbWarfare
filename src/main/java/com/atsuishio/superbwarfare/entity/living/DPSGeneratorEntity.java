package com.atsuishio.superbwarfare.entity.living;

import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage;
import com.atsuishio.superbwarfare.client.animation.entity.DPSGeneratorAnimationInstance;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DPSGeneratorEntity extends LivingEntity {
   @NotNull
   public static final DPSGeneratorEntity.Companion Companion = new DPSGeneratorEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @Nullable
   private final DPSGeneratorAnimationInstance animationInstance;
   @NotNull
   private final SyncedEntityEnergyStorage energyStorage;
   @NotNull
   private final LazyOptional<IEnergyStorage> energyCap;
   private float damageDealt;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> DOWN_TIME;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> ENERGY;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> LEVEL;
   @NotNull
   private static final DamageModifier DAMAGE_MODIFIER;

   public DPSGeneratorEntity(@NotNull EntityType<DPSGeneratorEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.animationInstance = this.level().isClientSide ? new DPSGeneratorAnimationInstance(this) : null;
      SynchedEntityData var10006 = super.entityData;
      Intrinsics.checkNotNullExpressionValue(super.entityData, "entityData");
      this.energyStorage = new SyncedEntityEnergyStorage(5120, 0, 2560, var10006, ENERGY);
      LazyOptional var10001 = LazyOptional.of(() -> DPSGeneratorEntity.energyCap$lambda$0(this));
      Intrinsics.checkNotNullExpressionValue(var10001, "of(...)");
      this.energyCap = var10001;
      super.noCulling = true;
   }

   @Nullable
   public final DPSGeneratorAnimationInstance getAnimationInstance() {
      return this.animationInstance;
   }

   @NotNull
   protected final SyncedEntityEnergyStorage getEnergyStorage() {
      return this.energyStorage;
   }

   @NotNull
   public final LazyOptional<IEnergyStorage> getEnergyCap() {
      return this.energyCap;
   }

   public int getDownTime() {
      return EntityUtilKt.getValue(DOWN_TIME, this, $$delegatedProperties[0]).intValue();
   }

   public void setDownTime(int var1) {
      EntityUtilKt.setValue(DOWN_TIME, this, $$delegatedProperties[0], var1);
   }

   private static Object getDownTime$delegate(DPSGeneratorEntity var0) {
      return DOWN_TIME;
   }

   public int getEnergy() {
      return EntityUtilKt.getValue(ENERGY, this, $$delegatedProperties[1]).intValue();
   }

   public void setEnergy(int var1) {
      EntityUtilKt.setValue(ENERGY, this, $$delegatedProperties[1], var1);
   }

   private static Object getEnergy$delegate(DPSGeneratorEntity var0) {
      return ENERGY;
   }

   public int getGeneratorLevel() {
      return EntityUtilKt.getValue(LEVEL, this, $$delegatedProperties[2]).intValue();
   }

   public void setGeneratorLevel(int var1) {
      EntityUtilKt.setValue(LEVEL, this, $$delegatedProperties[2], var1);
   }

   private static Object getGeneratorLevel$delegate(DPSGeneratorEntity var0) {
      return LEVEL;
   }

   public final int getMaxEnergy() {
      return switch (this.getGeneratorLevel()) {
         case 1 -> 25600;
         case 2 -> 102400;
         case 3 -> 409600;
         case 4 -> 1638400;
         case 5 -> 6553600;
         case 6 -> 26214400;
         case 7 -> 104857600;
         default -> 5120;
      };
   }

   public final int getMaxTransfer() {
      return this.getMaxEnergy() / 2;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      SynchedEntityData $this$defineSynchedData_u24lambda_u241 = super.entityData;
      int $i$a$_with_DPSGeneratorEntity$defineSynchedData$1 = 0;
      $this$defineSynchedData_u24lambda_u241.define(DOWN_TIME, 0);
      $this$defineSynchedData_u24lambda_u241.define(ENERGY, 0);
      $this$defineSynchedData_u24lambda_u241.define(LEVEL, 0);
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

   protected float getStandingEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pSize) {
      Intrinsics.checkNotNullParameter(pPose, "pPose");
      Intrinsics.checkNotNullParameter(pSize, "pSize");
      return 1.57F;
   }

   public boolean causeFallDamage(float l, float d, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(source, "source");
      return false;
   }

   public boolean shouldRenderAtSqrDistance(double pDistance) {
      return true;
   }

   public void addAdditionalSaveData(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.addAdditionalSaveData(tag);
      tag.put("Energy", this.energyStorage.serializeNBT());
      tag.putInt("Level", this.getGeneratorLevel());
   }

   public void readAdditionalSaveData(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super.readAdditionalSaveData(tag);
      Tag energyNBT = tag.get("Energy");
      if (energyNBT instanceof IntTag) {
         this.energyStorage.deserializeNBT(energyNBT);
      }

      this.setGeneratorLevel(tag.getInt("Level"));
      this.energyStorage.setCapacity(this.getMaxEnergy());
      this.energyStorage.setMaxExtract(this.getMaxTransfer());
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      float amountx = DAMAGE_MODIFIER.compute(source, amount);
      if (source.is(DamageTypes.GENERIC_KILL)) {
         this.remove(RemovalReason.KILLED);
         return super.hurt(source, amountx);
      } else {
         this.damageDealt += amountx;
         if (this.getHealth() < 0.01F) {
            amountx = 0.0F;
         }

         if (!this.level().isClientSide()) {
            this.level()
               .playSound(null, BlockPos.containing(this.getX(), this.getY(), this.getZ()), (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         } else {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
         }

         return super.hurt(source, (float)(amountx / Math.pow(2.0, this.getGeneratorLevel())));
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
               player.addItem(new ItemStack((ItemLike)ModItems.DPS_GENERATOR_DEPLOYER.get()));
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

      if (super.tickCount % 20 == 0) {
         float damage = this.getMaxHealth() - this.getHealth();
         LazyOptional entityCap = this.energyCap;
         if (damage > 0.0F && entityCap.isPresent()) {
            DamageSource lastSource = this.getLastDamageSource();
            if (lastSource != null) {
               Entity attacker = lastSource.getEntity();
               if (attacker instanceof Player && !this.level().isClientSide) {
                  float displayDamage = lastSource.is(ModDamageTypes.BEAST) ? Float.POSITIVE_INFINITY : this.damageDealt;
                  Player var10000 = (Player)attacker;
                  Object[] var6 = new Object[]{FormatTool.format1DZ(displayDamage)};
                  var10000.displayClientMessage((Component)Component.translatable("tips.superbwarfare.dps_generator.dps", var6), true);
               }
            }

            entityCap.ifPresent(_a0 -> DPSGeneratorEntity.tick$lambda$2(this, damage, (IEnergyStorage)_a0));
         }

         this.chargeBlockBelow();
         if (this.getHealth() < 0.01F) {
            this.setGeneratorLevel(RangesKt.coerceAtMost(this.getGeneratorLevel() + 1, 7));
            entityCap.ifPresent(_a0 -> DPSGeneratorEntity.tick$lambda$4(this, ((IEnergyStorage)_a0)));
            if (!this.level().isClientSide()) {
               this.level()
                  .playSound(
                     null,
                     BlockPos.containing(this.getX(), this.getY(), this.getZ()),
                     (SoundEvent)ModSounds.DPS_GENERATOR_EVOLVE.get(),
                     SoundSource.BLOCKS,
                     0.5F,
                     1.0F
                  );
            } else {
               this.level()
                  .playLocalSound(
                     this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.DPS_GENERATOR_EVOLVE.get(), SoundSource.BLOCKS, 0.5F, 1.0F, false
                  );
            }
         }

         this.setHealth(this.getMaxHealth());
         this.damageDealt = 0.0F;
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
         this.spawnAtLocation(new ItemStack((ItemLike)ModItems.DPS_GENERATOR_DEPLOYER.get()));
         this.remove(RemovalReason.KILLED);
      }
   }

   protected final void chargeBlockBelow() {
      LazyOptional entityCap = this.energyCap;
      if (entityCap.isPresent()) {
         entityCap.ifPresent(_a0 -> DPSGeneratorEntity.chargeBlockBelow$lambda$7(this, (IEnergyStorage)_a0));
      }
   }

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap) {
      Intrinsics.checkNotNullParameter(cap, "cap");
      LazyOptional var10000 = ForgeCapabilities.ENERGY.orEmpty(cap, this.energyCap);
      Intrinsics.checkNotNullExpressionValue(var10000, "orEmpty(...)");
      return var10000;
   }

   public void invalidateCaps() {
      super.invalidateCaps();
      this.energyCap.invalidate();
   }

   public final void beastCharge() {
      if (this.getGeneratorLevel() < 7) {
         this.setGeneratorLevel(7);
         this.energyCap.ifPresent(_a0 -> DPSGeneratorEntity.beastCharge$lambda$9(this, (IEnergyStorage)_a0));
      }
   }

   @Nullable
   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ModItems.DPS_GENERATOR_DEPLOYER.get());
   }

   private static final IEnergyStorage energyCap$lambda$0(DPSGeneratorEntity this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return (IEnergyStorage)this$0.energyStorage;
   }

   private static final Unit tick$lambda$2(DPSGeneratorEntity this$0, float $damage, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      if (it instanceof SyncedEntityEnergyStorage) {
         ((SyncedEntityEnergyStorage)it).setMaxReceive(this$0.getMaxEnergy());
         ((SyncedEntityEnergyStorage)it)
            .receiveEnergy(MathKt.roundToInt(128.0 * Math.max(this$0.getGeneratorLevel(), 1) * Math.pow(2.0, this$0.getGeneratorLevel()) * $damage), false);
         ((SyncedEntityEnergyStorage)it).setMaxReceive(0);
      }

      return Unit.INSTANCE;
   }

   private static final void tick$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final void tick$lambda$4(DPSGeneratorEntity this$0, IEnergyStorage cap) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (cap instanceof SyncedEntityEnergyStorage) {
         ((SyncedEntityEnergyStorage)cap).setCapacity(this$0.getMaxEnergy());
         ((SyncedEntityEnergyStorage)cap).setMaxExtract(this$0.getMaxTransfer());
      }
   }

   private static final Unit chargeBlockBelow$lambda$7$lambda$5(IEnergyStorage $cap, DPSGeneratorEntity this$0, BlockPos $blockPos, IEnergyStorage blockCap) {
      Intrinsics.checkNotNullParameter($cap, "$cap");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(blockCap, "blockCap");
      if (!blockCap.canReceive()) {
         return Unit.INSTANCE;
      } else {
         int extract = $cap.extractEnergy($cap.getEnergyStored(), true);
         int extracted = blockCap.receiveEnergy(extract, false);
         if (extracted <= 0) {
            return Unit.INSTANCE;
         } else {
            this$0.level().blockEntityChanged($blockPos);
            $cap.extractEnergy(extracted, false);
            return Unit.INSTANCE;
         }
      }
   }

   private static final void chargeBlockBelow$lambda$7$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit chargeBlockBelow$lambda$7(DPSGeneratorEntity this$0, IEnergyStorage cap) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(cap, "cap");
      if (cap.canExtract() && cap.getEnergyStored() > 0) {
         BlockPos blockPos = this$0.blockPosition().below();
         BlockEntity var10000 = this$0.level().getBlockEntity(blockPos);
         if (var10000 == null) {
            return Unit.INSTANCE;
         } else {
            BlockEntity blockEntity = var10000;
            blockEntity.getCapability(ForgeCapabilities.ENERGY, Direction.UP).ifPresent(_a0 -> DPSGeneratorEntity.chargeBlockBelow$lambda$7$lambda$5(cap, this$0, blockPos, (IEnergyStorage)_a0));
            return Unit.INSTANCE;
         }
      } else {
         return Unit.INSTANCE;
      }
   }

   private static final void chargeBlockBelow$lambda$8(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final Unit beastCharge$lambda$9(DPSGeneratorEntity this$0, IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      if (it instanceof SyncedEntityEnergyStorage) {
         ((SyncedEntityEnergyStorage)it).setCapacity(this$0.getMaxEnergy());
         ((SyncedEntityEnergyStorage)it).setMaxExtract(this$0.getMaxTransfer());
         ((SyncedEntityEnergyStorage)it).setEnergy(this$0.getMaxEnergy());
      }

      return Unit.INSTANCE;
   }

   private static final void beastCharge$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(DPSGeneratorEntity.class, "downTime", "getDownTime()I", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(DPSGeneratorEntity.class, "energy", "getEnergy()I", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(DPSGeneratorEntity.class, "generatorLevel", "getGeneratorLevel()I", 0))
         )
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DOWN_TIME = var10000;
      var10000 = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      ENERGY = var10000;
      var10000 = SynchedEntityData.defineId(DPSGeneratorEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LEVEL = var10000;
      DamageModifier var3 = DamageModifier.Companion.createDefaultModifier();
      ResourceKey var10001 = DamageTypes.IN_WALL;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.IN_WALL, "IN_WALL");
      DamageModifier var4 = var3.immuneTo(var10001);
      var10001 = DamageTypes.DROWN;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.DROWN, "DROWN");
      DamageModifier var5 = var4.immuneTo(var10001);
      var10001 = DamageTypes.LAVA;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.LAVA, "LAVA");
      DamageModifier var6 = var5.immuneTo(var10001);
      var10001 = DamageTypes.CACTUS;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.CACTUS, "CACTUS");
      DamageModifier var7 = var6.immuneTo(var10001);
      var10001 = DamageTypes.FALL;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.FALL, "FALL");
      DamageModifier var8 = var7.immuneTo(var10001);
      var10001 = DamageTypes.SWEET_BERRY_BUSH;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.SWEET_BERRY_BUSH, "SWEET_BERRY_BUSH");
      DamageModifier var9 = var8.immuneTo(var10001);
      var10001 = DamageTypes.BAD_RESPAWN_POINT;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.BAD_RESPAWN_POINT, "BAD_RESPAWN_POINT");
      DAMAGE_MODIFIER = var9.immuneTo(var10001);
   }

      public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() { return Companion.createAttributes(); }
   @EventBusSubscriber
   public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public static void __sub_onDPSGeneratorDown_1(@NotNull LivingDeathEvent event) {
         Companion.onDPSGeneratorDown(event);
      }

      public final void onDPSGeneratorDown(@NotNull LivingDeathEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         LivingEntity var4 = event.getEntity();
         DPSGeneratorEntity var10000 = var4 instanceof DPSGeneratorEntity ? (DPSGeneratorEntity)var4 : null;
         if ((var4 instanceof DPSGeneratorEntity ? (DPSGeneratorEntity)var4 : null) != null) {
            DPSGeneratorEntity entity = var10000;
            if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
               Entity sourceEntity = event.getSource().getEntity();
               event.setCanceled(true);
               entity.setHealth(1.0E-5F);
               if (sourceEntity instanceof Player var5) {
                  Object var10001 = ModSounds.TARGET_DOWN.get();
                  Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                  SoundToolKt.playLocalSound(var5, (SoundEvent)var10001, 1.0F, 1.0F);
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
