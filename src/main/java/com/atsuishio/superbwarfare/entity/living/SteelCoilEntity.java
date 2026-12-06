package com.atsuishio.superbwarfare.entity.living;

import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SteelCoilEntity extends PathfinderMob implements NeutralMob {
   @NotNull
   public static final SteelCoilEntity.Companion Companion = new SteelCoilEntity.Companion(null);
   private float wheelRot;
   private float wheelRotO;
   @NotNull
   private Vec3 targetPosition;
   private boolean startCrush;
   private int restartCrushTimer;
   private int remainingPersistentAngerTime;
   @Nullable
   private UUID persistentAngerTarget;
   private boolean wasMoving;
   @NotNull
   private static final DamageModifier DAMAGE_MODIFIER;
   @NotNull
   private static Consumer<SteelCoilEntity> playMoveSound = SteelCoilEntity::playMoveSound$lambda$3;

   public SteelCoilEntity(@NotNull EntityType<SteelCoilEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.targetPosition = new Vec3(0.0, 0.0, 0.0);
   }

   public final float getWheelRot() {
      return this.wheelRot;
   }

   public final void setWheelRot(float var1) {
      this.wheelRot = var1;
   }

   public final float getWheelRotO() {
      return this.wheelRotO;
   }

   public final void setWheelRotO(float var1) {
      this.wheelRotO = var1;
   }

   @NotNull
   public Vec3 getTargetPosition() {
      return this.targetPosition;
   }

   public void setTargetPosition(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.targetPosition = var1;
   }

   public boolean getStartCrush() {
      return this.startCrush;
   }

   public void setStartCrush(boolean var1) {
      this.startCrush = var1;
   }

   public int getRestartCrushTimer() {
      return this.restartCrushTimer;
   }

   public void setRestartCrushTimer(int var1) {
      this.restartCrushTimer = var1;
   }

   public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
      Intrinsics.checkNotNullParameter(pCompound, "pCompound");
      super.addAdditionalSaveData(pCompound);
      this.addPersistentAngerSaveData(pCompound);
   }

   public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
      Intrinsics.checkNotNullParameter(pCompound, "pCompound");
      super.readAdditionalSaveData(pCompound);
      this.readPersistentAngerSaveData(this.level(), pCompound);
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      return super.hurt(source, DAMAGE_MODIFIER.compute(source, amount));
   }

   protected void registerGoals() {
      super.goalSelector.addGoal(0, new SteelCoilEntity.SteelCoilCrushGoal(this));
      GoalSelector var10000 = super.targetSelector;
      PathfinderMob var10004 = this;
      Class[] var1 = new Class[]{SteelCoilEntity.class};
      var10000.addGoal(0, (Goal)new HurtByTargetGoal(var10004, var1).setAlertOthers(new Class[0]));
      super.targetSelector.addGoal(2, (Goal)(new ResetUniversalAngerTargetGoal((Mob)this, true)));
   }

   public boolean canBeAffected(@NotNull MobEffectInstance pEffectInstance) {
      Intrinsics.checkNotNullParameter(pEffectInstance, "pEffectInstance");
      return false;
   }

   @NotNull
   protected SoundEvent getHurtSound(@NotNull DamageSource pDamageSource) {
      Intrinsics.checkNotNullParameter(pDamageSource, "pDamageSource");
      Object var10000 = ModSounds.INDICATION_VEHICLE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @NotNull
   protected SoundEvent getDeathSound() {
      Object var10000 = ModSounds.STEEL_PIPE_DROP.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   public void aiStep() {
      super.aiStep();
      Level level = this.level();
      if (level instanceof ServerLevel) {
         this.updatePersistentAnger((ServerLevel)level, true);
      }
   }

   public boolean canCollideWith(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity instanceof SteelCoilEntity;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean isPushable() {
      return false;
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

   @NotNull
   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      Packet var10000 = NetworkHooks.getEntitySpawningPacket((Entity)this);
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntitySpawningPacket(...)");
      return var10000;
   }

   public void baseTick() {
      if (this.level().isClientSide && !this.wasMoving && this.moving()) {
         playMoveSound.accept(this);
      }

      this.wasMoving = this.moving();
      this.wheelRotO = this.wheelRot;
      super.baseTick();
      float speed = (float)this.getDeltaMovement().dot(this.getForward());
      if (speed > 0.0F) {
         float c = (float) (Math.PI * 4);
         float t = c / speed;
         float rpt = 360.0F / t;
         this.wheelRot += (float) Math.PI * rpt;
      }

      if (this.getTarget() != null && super.tickCount % 20 == 0) {
         LivingEntity var10000 = this.getTarget();
         Intrinsics.checkNotNull(var10000);
         Vec3 var6 = var10000.position();
         Vec3 var10001 = this.position();
         LivingEntity var10002 = this.getTarget();
         Intrinsics.checkNotNull(var10002);
         var10001 = var10001.vectorTo(var10002.position()).normalize();
         Vec3 var8 = this.position();
         LivingEntity var10003 = this.getTarget();
         Intrinsics.checkNotNull(var10003);
         Vec3 targetPos = var6.add(var10001.scale(RangesKt.coerceAtLeast(var8.distanceTo(var10003.position()), 1.0)));
         this.setTargetPosition(targetPos);
      }

      this.crushEntities();
   }

   public boolean moving() {
      return this.getDeltaMovement().lengthSqr() > 1.0E-4 && this.onGround();
   }

   public final boolean isAttackableEntity(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity.isAlive() || entity instanceof Player && !((Player)entity).isCreative() && !((Player)entity).isSpectator();
   }

   protected final float lerpRot(float pSourceAngle, float pTargetAngle, float pMaximumChange) {
      float f = Mth.wrapDegrees(pTargetAngle - pSourceAngle);
      if (f > pMaximumChange) {
         f = pMaximumChange;
      }

      if (f < -pMaximumChange) {
         f = -pMaximumChange;
      }

      float f1 = pSourceAngle + f;
      if (f1 < 0.0F) {
         f1 += 360.0F;
      } else if (f1 > 360.0F) {
         f1 -= 360.0F;
      }

      return f1;
   }

   public final float getRotation(float ticks) {
      return Mth.lerp(ticks, this.wheelRotO, this.wheelRot);
   }

   public final void crushEntities() {
      if (!this.isRemoved()) {
         Vec3 vec3 = this.getDeltaMovement();
         if (!(vec3.lengthSqr() <= 1.0E-4)) {
            AABB frontBox = this.getBoundingBox().move(vec3);
            List var4 = this.level().getEntities(EntityTypeTest.forClass(Entity.class), frontBox, _a0 -> SteelCoilEntity.crushEntities$lambda$0(this, (Entity)_a0));
            Intrinsics.checkNotNullExpressionValue(var4, "getEntities(...)");

            for (Entity entity : SequencesKt.toList(SequencesKt.filter(CollectionsKt.<Entity>asSequence((List<Entity>)var4), SteelCoilEntity::crushEntities$lambda$2))) {
               double entitySize = entity.getBoundingBox().getSize();
               double thisSize = this.getBoundingBox().getSize();
               double f = 0.0;
               double f1 = 0.0;
               Vec3 v0 = vec3.subtract(entity.getDeltaMovement());
               Intrinsics.checkNotNull(v0);
               Vec3 var10001 = this.position().vectorTo(entity.position());
               Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
               if (VectorToolKt.angleTo(v0, var10001) > 90.0) {
                  return;
               }

               if (this.getDeltaMovement().lengthSqr() < 0.04) {
                  return;
               }

               if (!(entity instanceof LivingEntity) || !((LivingEntity)entity).hasEffect((MobEffect)ModMobEffects.STRIKE_PROTECTION.get())) {
                  if (entity instanceof VehicleEntity) {
                     f = RangesKt.coerceIn(((VehicleEntity)entity).getMass() / 30, 0.25, 4.0);
                     f1 = RangesKt.coerceIn(30 / ((VehicleEntity)entity).getMass(), 0.25, 4.0);
                  } else {
                     f = RangesKt.coerceIn(2 * entitySize / thisSize, 0.25, 4.0);
                     f1 = RangesKt.coerceIn(thisSize / 2 * entitySize, 0.25, 4.0);
                  }

                  float length = (float)v0.length();
                  Vec3 velAdd = v0.normalize().scale(0.8 * length);
                  if (!(length <= 0.01)) {
                     this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
                     RegistryAccess var22 = this.level().registryAccess();
                     Intrinsics.checkNotNullExpressionValue(var22, "registryAccess(...)");
                     DamageHandlerKt.forceHurt(
                        entity,
                        ModDamageTypes.causeVehicleStrikeDamage(var22, (Entity)this, (Entity)this),
                        (float)(this.getAttributes().getValue(Attributes.ATTACK_DAMAGE) + f1 * 240 * (Mth.abs(length) - 0.01) * (Mth.abs(length) - 0.01))
                     );
                     this.pushNew(-0.3F * f * velAdd.x, -0.3F * f * velAdd.y, -0.3F * f * velAdd.z);
                     if (entity instanceof VehicleEntity) {
                        Vec3 vec31 = this.getDeltaMovement().normalize().scale(velAdd.length());
                        ((VehicleEntity)entity).pushNew(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z);
                     } else {
                        Vec3 vec31 = this.getDeltaMovement().normalize().scale(velAdd.length());
                        entity.push(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z);
                     }
                  }
               }
            }
         }
      }
   }

   public void pushNew(double pX, double pY, double pZ) {
      this.setDeltaMovement(this.getDeltaMovement().add(pX, pY, pZ));
   }

   public int getRemainingPersistentAngerTime() {
      return this.remainingPersistentAngerTime;
   }

   public void setRemainingPersistentAngerTime(int pRemainingPersistentAngerTime) {
      this.remainingPersistentAngerTime = pRemainingPersistentAngerTime;
   }

   @Nullable
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   public void setPersistentAngerTarget(@Nullable UUID pPersistentAngerTarget) {
      this.persistentAngerTarget = pPersistentAngerTarget;
   }

   public void startPersistentAngerTimer() {
      this.remainingPersistentAngerTime = super.random.nextIntBetweenInclusive(20, 30);
   }

   private static final boolean crushEntities$lambda$0(SteelCoilEntity this$0, Entity entity) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (entity != this$0) {
         Intrinsics.checkNotNull(entity);
         if (entity.getVehicle() == null && !(entity instanceof SteelCoilEntity)) {
            return true;
         }
      }

      return false;
   }

   private static final boolean crushEntities$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean crushEntities$lambda$2(Entity entity) {
      if (!entity.isAlive()) {
         return false;
      } else {
         ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
         ResourceLocation type = var10000;
         if (!(entity instanceof VehicleEntity)
            && !(entity instanceof Boat)
            && !(entity instanceof Minecart)
            && (!(entity instanceof TurretWreckEntity) || ((TurretWreckEntity)entity).tickCount <= 5)
            && (!(entity instanceof LivingEntity) || entity instanceof Player && ((Player)entity).isSpectator())) {
            var10000 = (ResourceLocation)VehicleConfig.COLLISION_ENTITY_WHITELIST.get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            if (!CollectionsKt.contains((Iterable)var10000, type.toString())) {
               return false;
            }
         }

         return true;
      }
   }

   private static final void playMoveSound$lambda$3(SteelCoilEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
   }

   // $VF: synthetic method
   public static final MoveControl access$getMoveControl$p(SteelCoilEntity $this) {
      return $this.moveControl;
   }

   static {
      DamageModifier var10000 = DamageModifier.Companion.createDefaultModifier();
      ResourceKey var10001 = DamageTypes.IN_WALL;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.IN_WALL, "IN_WALL");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.DROWN;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.DROWN, "DROWN");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.FALL;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.FALL, "FALL");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.IN_FIRE;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.IN_FIRE, "IN_FIRE");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.ON_FIRE;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.ON_FIRE, "ON_FIRE");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.CACTUS;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.CACTUS, "CACTUS");
      var10000 = var10000.immuneTo(var10001);
      var10001 = DamageTypes.MAGIC;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.MAGIC, "MAGIC");
      var10000 = var10000.immuneTo(var10001);
      ResourceKey var10002 = DamageTypes.EXPLOSION;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.EXPLOSION, "EXPLOSION");
      var10000 = var10000.multiply(0.5F, var10002);
      var10002 = DamageTypes.PLAYER_EXPLOSION;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.PLAYER_EXPLOSION, "PLAYER_EXPLOSION");
      var10000 = var10000.multiply(0.5F, var10002).multiply(0.25F, ModTags.DamageTypes.PROJECTILE);
      var10002 = DamageTypes.PLAYER_ATTACK;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.PLAYER_ATTACK, "PLAYER_ATTACK");
      DAMAGE_MODIFIER = var10000.multiply(0.5F, var10002).multiply(2.0F, ModDamageTypes.REPAIR_TOOL);
   }

      public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() { return Companion.createAttributes(); }
   public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Builder createAttributes() {
         Builder var10000 = PathfinderMob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.MAX_HEALTH, 200.0)
            .add(Attributes.ARMOR, 30.0)
            .add(Attributes.ARMOR_TOUGHNESS, 20.0)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), 2.0);
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
         return var10000;
      }

      @NotNull
      public final Consumer<SteelCoilEntity> getPlayMoveSound() {
         return SteelCoilEntity.playMoveSound;
      }

      public final void setPlayMoveSound(@NotNull Consumer<SteelCoilEntity> var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         SteelCoilEntity.playMoveSound = var1;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class SteelCoilCrushGoal extends Goal {
      @NotNull
      private final SteelCoilEntity entity;

      public SteelCoilCrushGoal(@NotNull SteelCoilEntity entity) {
         super();
         Intrinsics.checkNotNullParameter(entity, "entity");
         this.entity = entity;
         this.setFlags(EnumSet.of((Enum)Flag.MOVE));
      }

      @NotNull
      public final SteelCoilEntity getEntity() {
         return this.entity;
      }

      public boolean canUse() {
         float rate = this.entity.getHealth() / this.entity.getMaxHealth();
         return rate > ((Number)MiscConfig.STEEL_COIL_AWAKE_PERCENTAGE.get()).doubleValue() ? false : this.entity.getTarget() != null;
      }

      public final void refresh() {
         if (!this.entity.getStartCrush()) {
            this.entity.setStartCrush(true);
            this.entity.setRestartCrushTimer(0);
         }

         if (this.entity.getTarget() != null) {
            SteelCoilEntity var10000 = this.entity;
            LivingEntity var10001 = this.entity.getTarget();
            Intrinsics.checkNotNull(var10001);
            if (!var10000.isAttackableEntity((Entity)var10001)) {
               this.entity.setTarget(null);
            }
         }
      }

      public void start() {
         super.start();
         this.refresh();
      }

      public void stop() {
         super.stop();
         SteelCoilEntity.access$getMoveControl$p(this.entity).setWantedPosition(this.entity.getX(), this.entity.getY(), this.entity.getZ(), 0.0);
         this.entity.setStartCrush(false);
         this.entity.setRestartCrushTimer(0);
         this.entity.setTarget(null);
      }

      public boolean canContinueToUse() {
         LivingEntity var10000 = this.entity.getTarget();
         return var10000 != null ? var10000.isAlive() : false;
      }

      public void tick() {
         super.tick();
         LivingEntity var10000 = this.entity.getTarget();
         if (var10000 != null) {
            LivingEntity target = var10000;
            if (this.entity.getStartCrush()) {
               SteelCoilEntity d0 = this.entity;
               int var3 = d0.getRestartCrushTimer();
               d0.setRestartCrushTimer(var3 + 1);
               double d0x = target.position().x - this.entity.getX();
               double d1 = target.position().z - this.entity.getZ();
               if (this.entity.isAttackableEntity((Entity)target)) {
                  float f9 = (float)(Mth.atan2(d1, d0x) * 180.0F / (float)Math.PI) - 90.0F;
                  this.entity.setYRot(this.entity.lerpRot(this.entity.getYRot(), f9, 3.0F));
               }

               float rate = this.entity.getHealth() / this.entity.getMaxHealth();
               double speed = RangesKt.coerceIn((1 - RangesKt.coerceAtLeast(rate, 0.0F)) * 5.0, 2.0, 5.0);
               SteelCoilEntity.access$getMoveControl$p(this.entity)
                  .setWantedPosition(this.entity.getTargetPosition().x, this.entity.getTargetPosition().y, this.entity.getTargetPosition().z, speed);
               if (this.entity.position().distanceToSqr(this.entity.getTargetPosition()) < 2.0 || this.entity.getRestartCrushTimer() > 100) {
                  this.refresh();
                  if (this.entity.getTarget() == null) {
                     this.stop();
                  }
               }
            }
         }
      }
   }
}
