package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class JavelinMissileEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   @NotNull
   public static final JavelinMissileEntity.Companion Companion = new JavelinMissileEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> TOP;

   public final boolean isTop() {
      return EntityUtilKt.<Boolean>getValue(TOP, this, $$delegatedProperties[0]);
   }

   public final void setTop(boolean var1) {
      EntityUtilKt.setValue(TOP, this, $$delegatedProperties[0], <set-?>);
   }

   private static Object isTop$delegate(JavelinMissileEntity var0) {
      return TOP;
   }

   public JavelinMissileEntity(@NotNull EntityType<? extends JavelinMissileEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      super.noCulling = true;
   }

   public JavelinMissileEntity(
      @Nullable Entity entity, @NotNull Level level, float damage, float explosionDamage, float explosionRadius, int guideType, @Nullable Vec3 targetPos
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.JAVELIN_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, entity, level);
      super.noCulling = true;
      this.setDamageValue(damage);
      this.setExplosionDamageValue(explosionDamage);
      this.setExplosionRadiusValue(explosionRadius);
      this.guideType = guideType;
      this.setDurability(50);
      if (targetPos != null) {
         this.targetPos = targetPos;
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.JAVELIN_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   public final void setAttackMode(boolean mode) {
      this.setTop(mode);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(TOP, false);
   }

   @Override
   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         if (this.level() instanceof ServerLevel) {
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(
               entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue() * (this.isTop() ? 1.25F : 1.0F)
            );
            if (entity instanceof LivingEntity) {
               ((LivingEntity)entity).invulnerableTime = 0;
            }

            Vec3 var4 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var4, "getLocation(...)");
            this.causeExplode(var4);
            this.discard();
         }
      }
   }

   @Override
   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      Intrinsics.checkNotNullParameter(blockHitResult, "blockHitResult");
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         this.destroyBlock(blockHitResult);
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID());
         if (!this.distracted) {
            Entity var22 = SeekTool.seekDecoy((Entity)this, 32.0, 90.0);
            if (var22 != null) {
               Entity e = var22;
               int $i$a$_let_JavelinMissileEntity$tick$1 = 0;
               this.setTargetUUID(e.getStringUUID());
               this.distracted = true;
            }
         }

         if (this.guideType != 0 && Intrinsics.areEqual(this.getTargetUUID(), "none")) {
            if (this.guideType == 1 && this.targetPos != null) {
               Vec3 var24 = this.targetPos;
               Intrinsics.checkNotNull(this.targetPos);
               double dis = var24.vectorTo(this.position()).horizontalDistance();
               double height = dis > 30.0 ? 0.2 * (dis - 30) : 0.0;
               Vec3 var25 = this.position();
               Vec3 var10001 = this.targetPos;
               Intrinsics.checkNotNull(this.targetPos);
               boolean dir = var25.vectorTo(var10001).horizontalDistanceSqr() < 900.0;
               Vec3 var26 = this.getEyePosition();
               var10001 = this.targetPos;
               Intrinsics.checkNotNull(this.targetPos);
               Vec3 toVec = var26.vectorTo(var10001.add(0.0, height, 0.0)).normalize();
               if (super.tickCount > 3) {
                  if (this.isTop()) {
                     if (!dir) {
                        Vec3 var10002 = this.targetPos;
                        Intrinsics.checkNotNull(this.targetPos);
                        double var33 = var10002.x;
                        Vec3 var10003 = this.targetPos;
                        Intrinsics.checkNotNull(this.targetPos);
                        double var35 = var10003.y + RangesKt.coerceIn(5 * super.tickCount, 0, 90);
                        Vec3 var10004 = this.targetPos;
                        Intrinsics.checkNotNull(this.targetPos);
                        Vec3 targetTopPos = new Vec3(var33, var35, var10004.z);
                        Vec3 toTopVec = this.getEyePosition().vectorTo(targetTopPos).normalize();
                        Intrinsics.checkNotNull(toTopVec);
                        this.turn(toTopVec, 6.0F);
                     } else {
                        double var27 = this.getY();
                        var10001 = this.targetPos;
                        Intrinsics.checkNotNull(this.targetPos);
                        boolean lostTarget = var27 < var10001.y;
                        if (!lostTarget) {
                           Intrinsics.checkNotNull(toVec);
                           this.turn(toVec, 180.0F);
                        }
                     }
                  } else {
                     Vec3 var28 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var28, "getDeltaMovement(...)");
                     Intrinsics.checkNotNull(toVec);
                     boolean lostTarget = VectorToolKt.angleTo(var28, toVec) > 80.0;
                     if (!lostTarget) {
                        this.turn(toVec, 6.0F);
                     }
                  }
               }
            }
         } else if (entity != null) {
            boolean dir = this.position().vectorTo(entity.position()).horizontalDistanceSqr() < 900.0;
            double dis = entity.position().vectorTo(this.position()).horizontalDistance();
            double height = dis > 30.0 ? 0.2 * (dis - 30) : 0.0;
            Vec3 targetPos = new Vec3(
               entity.getX(), entity.getY() + 0.5F * entity.getBbHeight() + (entity instanceof EnderDragon ? -3 : 0) + height, entity.getZ()
            );
            Vec3 targetVec = new Vec3(entity.getDeltaMovement().x, 0.0, entity.getDeltaMovement().z);
            Vec3 toVec = this.position().vectorTo(targetPos.add(targetVec)).normalize();
            if ((!entity.getPassengers().isEmpty() || entity instanceof VehicleEntity)
               && entity.tickCount % (int)Math.max(0.04 * this.distanceTo(entity), 2.0) == 0) {
               entity.level()
                  .playSound(
                     null,
                     entity.getOnPos(),
                     entity instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                     SoundSource.PLAYERS,
                     2.0F,
                     1.0F
                  );
            }

            if (super.tickCount > 3) {
               if (this.isTop()) {
                  if (!dir) {
                     Vec3 targetTopPos = new Vec3(targetPos.x, targetPos.y + RangesKt.coerceIn(6 * super.tickCount, 0, 90), targetPos.z);
                     Vec3 toTopVec = this.position().vectorTo(targetTopPos).normalize();
                     Intrinsics.checkNotNull(toTopVec);
                     this.turn(toTopVec, 6.0F);
                  } else {
                     boolean lostTarget = this.getY() < entity.getY();
                     if (!lostTarget) {
                        Intrinsics.checkNotNull(toVec);
                        this.turn(toVec, 180.0F);
                     }
                  }
               } else {
                  Vec3 var23 = this.getLookAngle();
                  Intrinsics.checkNotNullExpressionValue(var23, "getLookAngle(...)");
                  Intrinsics.checkNotNull(toVec);
                  boolean lostTarget = VectorTool.calculateAngle(var23, toVec) > 80.0;
                  if (!lostTarget) {
                     this.turn(toVec, 6.0F);
                  }
               }
            }
         }

         Vec3 var32;
         if (super.tickCount > 3) {
            NativeMissileThrust var31 = NativeMissileThrust.INSTANCE;
            Vec3 var34 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var34, "getDeltaMovement(...)");
            Vec3 var36 = this.getLookAngle();
            Intrinsics.checkNotNullExpressionValue(var36, "getLookAngle(...)");
            var32 = var31.step(var34, var36, super.tickCount - 3, 6.4, 0.16);
         } else {
            var32 = this.getDeltaMovement().multiply(0.8, 0.8, 0.8);
         }

         this.setDeltaMovement(var32);
      }
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.ROCKET_FLY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.4F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getJAVELIN_MISSILE_MODEL();
   }

   @Nullable
   @Override
   public ResourceLocation getAnimation() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimation(this);
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this);
   }

   @Nullable
   @Override
   public ResourceLocation getEmissiveTexture() {
      return BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this);
   }

   @Override
   public int getHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this);
   }

   @Override
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(JavelinMissileEntity.class, "isTop", "isTop()Z", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(JavelinMissileEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TOP = var10000;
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
