package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData;
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.reflect.KProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector4d;

public class TurretWreckEntity extends Entity {
   @NotNull
   public static final TurretWreckEntity.Companion Companion = new TurretWreckEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   private float qxO;
   private float qyO;
   private float qzO;
   private float qwO;
   private boolean supportByVehicle;
   private double lastTickSpeed;
   private double lastTickVerticalSpeed;
   private int collisionCoolDown;
   @Nullable
   private DamageSource lastDamageSource;
   private long lastDamageStamp;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> QUATERNION_X;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> QUATERNION_Y;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> QUATERNION_Z;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> QUATERNION_W;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> VEHICLE_NAME;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> WRECK_VISUAL_ID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> CRUSH_POLICY_ID;
   @NotNull
   private static final DamageModifier DAMAGE_MODIFIER;
   private static final int LARGE_SMOKE_INTERVAL_TICKS = 2;
   private static final int CAMPFIRE_SMOKE_INTERVAL_TICKS = 5;
   private static final int HOT_CLOUD_INTERVAL_TICKS = 3;
   private static final int DARK_CLOUD_INTERVAL_TICKS = 4;

   public TurretWreckEntity(@NotNull EntityType<TurretWreckEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.qwO = 1.0F;
   }

   public float getQuaternionX() {
      return EntityUtilKt.<Number>getValue(QUATERNION_X, this, $$delegatedProperties[0]).floatValue();
   }

   public void setQuaternionX(float var1) {
      EntityUtilKt.setValue(QUATERNION_X, this, $$delegatedProperties[0], <set-?>);
   }

   private static Object getQuaternionX$delegate(TurretWreckEntity var0) {
      return QUATERNION_X;
   }

   public float getQuaternionY() {
      return EntityUtilKt.<Number>getValue(QUATERNION_Y, this, $$delegatedProperties[1]).floatValue();
   }

   public void setQuaternionY(float var1) {
      EntityUtilKt.setValue(QUATERNION_Y, this, $$delegatedProperties[1], <set-?>);
   }

   private static Object getQuaternionY$delegate(TurretWreckEntity var0) {
      return QUATERNION_Y;
   }

   public float getQuaternionZ() {
      return EntityUtilKt.<Number>getValue(QUATERNION_Z, this, $$delegatedProperties[2]).floatValue();
   }

   public void setQuaternionZ(float var1) {
      EntityUtilKt.setValue(QUATERNION_Z, this, $$delegatedProperties[2], <set-?>);
   }

   private static Object getQuaternionZ$delegate(TurretWreckEntity var0) {
      return QUATERNION_Z;
   }

   public float getQuaternionW() {
      return EntityUtilKt.<Number>getValue(QUATERNION_W, this, $$delegatedProperties[3]).floatValue();
   }

   public void setQuaternionW(float var1) {
      EntityUtilKt.setValue(QUATERNION_W, this, $$delegatedProperties[3], <set-?>);
   }

   private static Object getQuaternionW$delegate(TurretWreckEntity var0) {
      return QUATERNION_W;
   }

   @NotNull
   public String getVehicleName() {
      return EntityUtilKt.getValue(VEHICLE_NAME, this, $$delegatedProperties[4]);
   }

   public void setVehicleName(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(VEHICLE_NAME, this, $$delegatedProperties[4], <set-?>);
   }

   private static Object getVehicleName$delegate(TurretWreckEntity var0) {
      return VEHICLE_NAME;
   }

   public float getHealth() {
      return EntityUtilKt.<Number>getValue(HEALTH, this, $$delegatedProperties[5]).floatValue();
   }

   public void setHealth(float var1) {
      EntityUtilKt.setValue(HEALTH, this, $$delegatedProperties[5], <set-?>);
   }

   private static Object getHealth$delegate(TurretWreckEntity var0) {
      return HEALTH;
   }

   @NotNull
   public String getWreckVisualId() {
      return EntityUtilKt.getValue(WRECK_VISUAL_ID, this, $$delegatedProperties[6]);
   }

   public void setWreckVisualId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(WRECK_VISUAL_ID, this, $$delegatedProperties[6], <set-?>);
   }

   private static Object getWreckVisualId$delegate(TurretWreckEntity var0) {
      return WRECK_VISUAL_ID;
   }

   @NotNull
   public String getCrushPolicyId() {
      return EntityUtilKt.getValue(CRUSH_POLICY_ID, this, $$delegatedProperties[7]);
   }

   public void setCrushPolicyId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      EntityUtilKt.setValue(CRUSH_POLICY_ID, this, $$delegatedProperties[7], <set-?>);
   }

   private static Object getCrushPolicyId$delegate(TurretWreckEntity var0) {
      return CRUSH_POLICY_ID;
   }

   public float getQxO() {
      return this.qxO;
   }

   public void setQxO(float var1) {
      this.qxO = <set-?>;
   }

   public float getQyO() {
      return this.qyO;
   }

   public void setQyO(float var1) {
      this.qyO = <set-?>;
   }

   public float getQzO() {
      return this.qzO;
   }

   public void setQzO(float var1) {
      this.qzO = <set-?>;
   }

   public float getQwO() {
      return this.qwO;
   }

   public void setQwO(float var1) {
      this.qwO = <set-?>;
   }

   public boolean getSupportByVehicle() {
      return this.supportByVehicle;
   }

   public void setSupportByVehicle(boolean var1) {
      this.supportByVehicle = <set-?>;
   }

   public double getLastTickSpeed() {
      return this.lastTickSpeed;
   }

   public void setLastTickSpeed(double var1) {
      this.lastTickSpeed = <set-?>;
   }

   public double getLastTickVerticalSpeed() {
      return this.lastTickVerticalSpeed;
   }

   public void setLastTickVerticalSpeed(double var1) {
      this.lastTickVerticalSpeed = <set-?>;
   }

   public int getCollisionCoolDown() {
      return this.collisionCoolDown;
   }

   public void setCollisionCoolDown(int var1) {
      this.collisionCoolDown = <set-?>;
   }

   @Nullable
   public DamageSource getLastDamageSource() {
      if (this.level().getGameTime() - this.getLastDamageStamp() > 40L) {
         this.setLastDamageSource(null);
      }

      return this.lastDamageSource;
   }

   public void setLastDamageSource(@Nullable DamageSource var1) {
      this.lastDamageSource = <set-?>;
   }

   public long getLastDamageStamp() {
      return this.lastDamageStamp;
   }

   public void setLastDamageStamp(long var1) {
      this.lastDamageStamp = <set-?>;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean canCollideWith(@NotNull Entity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return true;
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      float amountx = DAMAGE_MODIFIER.compute(source, amount);
      super.entityData.set(HEALTH, ((Number)super.entityData.get(HEALTH)).floatValue() - amountx);
      if (this.level() instanceof ServerLevel) {
         Level var10000 = this.level();
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
         ServerLevel serverLevel = (ServerLevel)var10000;
         serverLevel.playSound(null, BlockPos.containing((Position)this.position()), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         Object var10001 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.2, false);
         var10001 = ParticleTypes.SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.SMOKE, "SMOKE");
         ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.01, false);
         this.setLastDamageSource(source);
         this.setLastDamageStamp(this.level().getGameTime());
      }

      return super.hurt(source, amountx);
   }

   protected void defineSynchedData() {
      super.entityData.define(QUATERNION_X, 0.0F);
      super.entityData.define(QUATERNION_Y, 0.0F);
      super.entityData.define(QUATERNION_Z, 0.0F);
      super.entityData.define(QUATERNION_W, 1.0F);
      super.entityData.define(VEHICLE_NAME, "GunMu");
      super.entityData.define(HEALTH, 100.0F);
      super.entityData.define(WRECK_VISUAL_ID, "");
      super.entityData.define(CRUSH_POLICY_ID, "");
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.entityData.set(QUATERNION_X, compound.getFloat("Qx"));
      super.entityData.set(QUATERNION_Y, compound.getFloat("Qy"));
      super.entityData.set(QUATERNION_Z, compound.getFloat("Qz"));
      super.entityData.set(QUATERNION_W, compound.getFloat("Qw"));
      super.entityData.set(VEHICLE_NAME, compound.getString("VehicleName"));
      super.entityData.set(HEALTH, compound.getFloat("Health"));
      super.entityData.set(WRECK_VISUAL_ID, compound.getString("WreckVisualId"));
      super.entityData.set(CRUSH_POLICY_ID, compound.getString("CrushPolicyId"));
   }

   protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      Object var10002 = super.entityData.get(QUATERNION_X);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Qx", ((Number)var10002).floatValue());
      var10002 = super.entityData.get(QUATERNION_Y);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Qy", ((Number)var10002).floatValue());
      var10002 = super.entityData.get(QUATERNION_Z);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Qz", ((Number)var10002).floatValue());
      var10002 = super.entityData.get(QUATERNION_W);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Qw", ((Number)var10002).floatValue());
      compound.putString("VehicleName", (String)super.entityData.get(VEHICLE_NAME));
      var10002 = super.entityData.get(HEALTH);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Health", ((Number)var10002).floatValue());
      compound.putString("WreckVisualId", (String)super.entityData.get(WRECK_VISUAL_ID));
      compound.putString("CrushPolicyId", (String)super.entityData.get(CRUSH_POLICY_ID));
   }

   public void baseTick() {
      this.setQxO(this.getQuaternionX());
      this.setQyO(this.getQuaternionY());
      this.setQzO(this.getQuaternionZ());
      this.setQwO(this.getQuaternionW());
      this.setLastTickSpeed(new Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.04, this.getDeltaMovement().z).length());
      this.setLastTickVerticalSpeed(this.getDeltaMovement().y + 0.04);
      if (this.getCollisionCoolDown() > 0) {
         int f = this.getCollisionCoolDown();
         this.setCollisionCoolDown(f + -1);
      }

      super.baseTick();
      MoverType var10001 = MoverType.SELF;
      Vec3 var10002 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
      this.move(var10001, var10002);
      float f = 0.98F;
      if (!this.onGround() && !this.getSupportByVehicle()) {
         this.setQuaternion(new Quaterniond((Quaternionfc)this.getQuaternion(1.0F).rotateX(0.015F + 0.002F * (float)this.getDeltaMovement().y)));
      } else {
         BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
         f = this.level().getBlockState(pos).getFriction((LevelReader)this.level(), pos, this) * 0.98F;
         float rot = 0.6F;
         if (this.getUpVec(1.0F).y < 0.0) {
            rot = -0.6F;
         }

         this.setQuaternion(new Quaterniond((Quaternionfc)this.getQuaternion(1.0F).rotateX(rot * (float)this.getFrontVec(1.0F).y)));
         this.setQuaternion(new Quaterniond((Quaternionfc)this.getQuaternion(1.0F).rotateZ(rot * (float)this.getRightVec(1.0F).y)));
         this.setSupportByVehicle(false);
      }

      if (this.level().isClientSide) {
         float variation = 2 * (super.random.nextFloat() - 0.5F);
         SimpleParticleType var8 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         this.emitClientParticle(2, (ParticleOptions)var8, 0.7F, 0.35F, 0.01F);
         SimpleParticleType var9 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         this.emitClientParticle(5, (ParticleOptions)var9, 0.7F, 0.35F, 0.005F);
         this.emitClientParticle(
            3, new CustomCloudOption(1.0F, 0.1F, 0.0F, (int)(240 + 40 * variation), 2.5F + 0.5F * variation, -0.07F, true, true), 0.85F, 0.35F, 0.01F
         );
         this.emitClientParticle(
            4, new CustomCloudOption(1.0F, 0.35F, 0.0F, (int)(80 + 40 * variation), 1.5F + 0.5F * variation, -0.07F, false, true), 0.85F, 0.3F, 0.01F
         );
      }

      if (super.tickCount % 15 == 0) {
         this.level().playSound(null, this.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F);
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(f, 0.98, f).add(0.0, -0.04, 0.0));
      this.setHealth(this.getHealth() - 0.05F);
      if (this.getHealth() <= 0.0F) {
         this.discard();
         new CustomExplosion.Builder(this).attacker(null).radius(0.0F).damage(0.0F).withParticleType(ParticleTool.ParticleType.SMALL).keepBlock().explode();
         this.generateWreckageLoot();
      }

      if (!this.level().isClientSide) {
         ResourceLocation var10000 = ResourceLocation.tryParse(this.getCrushPolicyId());
         if (var10000 != null) {
            ResourceLocation policyId = var10000;
            int $i$a$-let-TurretWreckEntity$baseTick$1 = 0;
            VehicleDestructionContexts.applyCrushPolicy(this, policyId);
         }
      }

      this.crushEntities();
   }

   public void generateWreckageLoot() {
      WreckageLootData var10000 = WreckageLootDataManager.INSTANCE.getLootData(new ResourceLocation(this.getVehicleName()));
      if (var10000 != null) {
         WreckageLootData data = var10000;
         List pools = data.getPools();
         if (!pools.isEmpty()) {
            Iterable $this$forEach$iv = pools;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               WreckageLootData.Pool pool = (WreckageLootData.Pool)element$iv;
               int $i$a$-forEach-TurretWreckEntity$generateWreckageLoot$1 = 0;
               WreckageLootData.Pool.Type type = pool.getType();
               if (type != WreckageLootData.Pool.Type.VEHICLE_ONLY && type != WreckageLootData.Pool.Type.COMPLETE) {
                  List entries = pool.getEntries();
                  if (!entries.isEmpty()) {
                     String source = pool.getSource();
                     if (!Intrinsics.areEqual(source, "@Default")) {
                        DamageSource var32 = this.getLastDamageSource();
                        if (var32 == null) {
                           continue;
                        }

                        DamageSource lastSource = var32;
                        ResourceLocation var33 = ResourceLocation.tryParse(source);
                        if (var33 == null) {
                           continue;
                        }

                        ResourceLocation parsedLoc = var33;
                        ResourceKey damageType = ResourceKey.create(Registries.DAMAGE_TYPE, parsedLoc);
                        if (!lastSource.is(damageType)) {
                           continue;
                        }
                     } else {
                        DamageSource var34 = this.getLastDamageSource();
                        if (var34 != null ? var34.is(ModDamageTypes.REPAIR_TOOL) : false) {
                           continue;
                        }
                     }

                     int var30 = pool.getRolls();

                     for (int var31 = 0; var31 < var30; var31++) {
                        int $i$a$-repeat-TurretWreckEntity$generateWreckageLoot$1$1 = 0;
                        Iterable $this$forEach$ivx = entries;
                        int $i$f$forEachx = 0;

                        for (Object element$ivx : $this$forEach$ivx) {
                           WreckageLootData.Entry entry = (WreckageLootData.Entry)element$ivx;
                           int $i$a$-forEach-TurretWreckEntity$generateWreckageLoot$1$1$1 = 0;
                           double random = Random.Default.nextDouble();
                           double var36;
                           if (type == WreckageLootData.Pool.Type.DEFAULT) {
                              double var35 = entry.getChance();
                              Object var10001 = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get();
                              Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                              var36 = var35 * ((Number)var10001).doubleValue();
                           } else {
                              var36 = entry.getChance();
                           }

                           double chance = var36;
                           if (!(random > chance)) {
                              String name = entry.getName();
                              Item var37 = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation(name));
                              if (var37 != null) {
                                 Item item = var37;
                                 int count = entry.getCount();
                                 ItemEntity entity = new ItemEntity(
                                    this.level(), this.getX(), this.getY() + 1, this.getZ(), new ItemStack((ItemLike)item, count)
                                 );
                                 entity.setPickUpDelay(10);
                                 this.level().addFreshEntity((Entity)entity);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void addRandomParticle(@NotNull ParticleOptions particleOptions, @NotNull Vec3 pos, float randomPos, @NotNull Level level, float speed, int count) {
      Intrinsics.checkNotNullParameter(particleOptions, "particleOptions");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(level, "level");

      for (int var7 = 0; var7 < count; var7++) {
         int $i$a$-repeat-TurretWreckEntity$addRandomParticle$1 = 0;
         float randomX = 2 * (super.random.nextFloat() - 0.5F);
         float randomY = 2 * (super.random.nextFloat() - 0.5F);
         float randomZ = 2 * (super.random.nextFloat() - 0.5F);
         level.addParticle(
            particleOptions,
            pos.x + randomPos * randomX,
            pos.y + randomPos * randomY,
            pos.z + randomPos * randomZ,
            randomX * speed,
            randomY * speed,
            randomZ * speed
         );
      }
   }

   private final void emitClientParticle(int intervalTicks, ParticleOptions particleOptions, float heightScale, float spreadScale, float speed) {
      if ((super.tickCount + (this.getId() & 2147483647)) % intervalTicks == 0) {
         Vec3 var10002 = new Vec3(this.getX(), this.getY() + heightScale * this.getBbHeight(), this.getZ());
         float var10003 = spreadScale * this.getBbWidth();
         Level var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle(particleOptions, var10002, var10003, var10004, speed, 1);
      }
   }

   private final void lerpRotationToTarget(Quaternionf targetRotation, float lerpFactor) {
      Quaternionf currentRotation = this.getQuaternion(1.0F);
      currentRotation.slerp((Quaternionfc)targetRotation, lerpFactor);
      this.setQuaternion(new Quaterniond((Quaternionfc)currentRotation));
   }

   public void setQuaternion0(@NotNull Quaterniond quaternion) {
      Intrinsics.checkNotNullParameter(quaternion, "quaternion");
      this.setQxO((float)quaternion.x);
      this.setQyO((float)quaternion.y);
      this.setQzO((float)quaternion.z);
      this.setQwO((float)quaternion.w);
   }

   public void setQuaternion(@NotNull Quaterniond quaternion) {
      Intrinsics.checkNotNullParameter(quaternion, "quaternion");
      this.setQuaternionX((float)quaternion.x);
      this.setQuaternionY((float)quaternion.y);
      this.setQuaternionZ((float)quaternion.z);
      this.setQuaternionW((float)quaternion.w);
   }

   @NotNull
   public Quaternionf getQuaternion(float tickDelta) {
      return new Quaternionf(
         Mth.lerp(tickDelta, this.getQxO(), this.getQuaternionX()),
         Mth.lerp(tickDelta, this.getQyO(), this.getQuaternionY()),
         Mth.lerp(tickDelta, this.getQzO(), this.getQuaternionZ()),
         Mth.lerp(tickDelta, this.getQwO(), this.getQuaternionW())
      );
   }

   @NotNull
   public Matrix4d getWreckTransform(float partialTicks) {
      Matrix4d transform = new Matrix4d();
      transform.translate(
         Mth.lerp(partialTicks, super.xo, this.getX()),
         Mth.lerp(partialTicks, super.yo + 0.6, this.getY() + 0.6),
         Mth.lerp(partialTicks, super.zo, this.getZ())
      );
      transform.rotate((Quaternionfc)this.getQuaternion(partialTicks));
      return transform;
   }

   @NotNull
   public Vec3 getUpVec(float ticks) {
      Matrix4d transform = this.getWreckTransform(ticks);
      Vector4d force0 = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d force1 = this.transformPosition(transform, 0.0, 1.0, 0.0);
      Vec3 var10000 = new Vec3(force0.x, force0.y, force0.z).vectorTo(new Vec3(force1.x, force1.y, force1.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public Vec3 getFrontVec(float ticks) {
      Matrix4d transform = this.getWreckTransform(ticks);
      Vector4d force0 = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d force1 = this.transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(force0.x, force0.y, force0.z).vectorTo(new Vec3(force1.x, force1.y, force1.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public Vec3 getRightVec(float ticks) {
      Matrix4d transform = this.getWreckTransform(ticks);
      Vector4d force0 = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d force1 = this.transformPosition(transform, -1.0, 0.0, 0.0);
      Vec3 var10000 = new Vec3(force0.x, force0.y, force0.z).vectorTo(new Vec3(force1.x, force1.y, force1.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public Vector4d transformPosition(@NotNull Matrix4d transform, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(transform, "transform");
      Vector4d var10000 = transform.transform(new Vector4d(x, y, z, 1.0));
      Intrinsics.checkNotNullExpressionValue(var10000, "transform(...)");
      return var10000;
   }

   public void move(@NotNull MoverType movementType, @NotNull Vec3 movement) {
      Intrinsics.checkNotNullParameter(movementType, "movementType");
      Intrinsics.checkNotNullParameter(movement, "movement");
      super.move(movementType, movement);
      if (!(this.getLastTickSpeed() < 0.3) && this.getCollisionCoolDown() <= 0) {
         if (super.verticalCollision && Mth.abs((float)this.getLastTickVerticalSpeed()) > 0.4) {
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
            }

            Direction var10001 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
            Intrinsics.checkNotNullExpressionValue(var10001, "getOpposite(...)");
            this.bounceVertical(var10001);
         }

         if (super.horizontalCollision) {
            Direction var3 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
            Intrinsics.checkNotNullExpressionValue(var3, "getOpposite(...)");
            this.bounceHorizontal(var3);
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
            }
         }
      }
   }

   public final void bounceHorizontal(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      Axis var10000 = direction.getAxis();
      switch (var10000 == null ? -1 : TurretWreckEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         case 1:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.99, 0.99));
            break;
         case 2:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.8));
      }
   }

   public final void bounceVertical(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      this.setCollisionCoolDown(4);
      if (direction.getAxis() == Axis.Y) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, -0.8, 0.9));
      }
   }

   public final void crushEntities() {
      if (!this.isRemoved()) {
         Vec3 vec3 = this.getDeltaMovement();
         List entities = null;
         AABB frontBox = this.getBoundingBox().move(vec3);
         List $this$filter$iv = this.level().getEntities(EntityTypeTest.forClass(Entity.class), frontBox, TurretWreckEntity::crushEntities$lambda$6);
         Intrinsics.checkNotNullExpressionValue($this$filter$iv, "getEntities(...)");
         Iterable var19 = $this$filter$iv;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : var19) {
            boolean var29;
            Entity entity = (Entity)element$iv$iv;
            int $i$a$-filter-TurretWreckEntity$crushEntities$2 = 0;
            label80:
            if (entity.isAlive()) {
               ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
               Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
               ResourceLocation type = var10000;
               if (!(entity instanceof VehicleEntity)
                  && !(entity instanceof Boat)
                  && !(entity instanceof Minecart)
                  && (!(entity instanceof TurretWreckEntity) || ((TurretWreckEntity)entity).tickCount <= 5)
                  && (!(entity instanceof LivingEntity) || entity instanceof Player && ((Player)entity).isSpectator())) {
                  Object var28 = VehicleConfig.COLLISION_ENTITY_WHITELIST.get();
                  Intrinsics.checkNotNullExpressionValue(var28, "get(...)");
                  if (!CollectionsKt.contains((Iterable)var28, type.toString())) {
                     var29 = false;
                     break label80;
                  }
               }

               var29 = true;
            } else {
               var29 = false;
            }

            if (var29) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         for (Entity entityx : CollectionsKt.toList((Iterable & List)destination$iv$iv)) {
            double entitySize = entityx.getBoundingBox().getSize();
            double thisSize = this.getBoundingBox().getSize();
            double f = 0.0;
            double f1 = 0.0;
            Vec3 v0 = vec3.subtract(entityx.getDeltaMovement());
            Intrinsics.checkNotNull(v0);
            Vec3 var10001 = this.position().vectorTo(entityx.position());
            Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
            if (VectorToolKt.angleTo(v0, var10001) > 90.0) {
               return;
            }

            if (this.getDeltaMovement().lengthSqr() < 0.09) {
               return;
            }

            if (!(entityx instanceof LivingEntity) || !((LivingEntity)entityx).hasEffect((MobEffect)ModMobEffects.STRIKE_PROTECTION.get())) {
               if (entityx instanceof VehicleEntity) {
                  f = Mth.clamp(((VehicleEntity)entityx).getMass() / 3, 0.25, 4.0);
                  f1 = Mth.clamp(3 / ((VehicleEntity)entityx).getMass(), 0.25, 4.0);
               } else {
                  f = Mth.clamp(entitySize / thisSize, 0.25, 4.0);
                  f1 = Mth.clamp(thisSize / entitySize, 0.25, 4.0);
               }

               float length = (float)v0.length();
               Vec3 velAdd = v0.normalize().scale(0.8 * length);
               if (!(length <= 0.3)) {
                  this.level().playSound(null, this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
                  RegistryAccess var30 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var30, "registryAccess(...)");
                  DamageHandlerKt.forceHurt(
                     entityx, ModDamageTypes.causeVehicleStrikeDamage(var30, this, this), (float)(f1 * 80 * (Mth.abs(length) - 0.3) * (Mth.abs(length) - 0.3))
                  );
                  this.pushNew(-0.3F * f * velAdd.x, -0.3F * f * velAdd.y, -0.3F * f * velAdd.z);
                  if (entityx instanceof VehicleEntity) {
                     Vec3 vec31 = this.getDeltaMovement().normalize().scale(velAdd.length());
                     ((VehicleEntity)entityx).pushNew(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z);
                  } else {
                     Vec3 vec31 = this.getDeltaMovement().normalize().scale(velAdd.length());
                     entityx.push(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z);
                  }
               }
            }
         }
      }
   }

   public void pushNew(double pX, double pY, double pZ) {
      this.setDeltaMovement(this.getDeltaMovement().add(pX, pY, pZ));
   }

   private static final boolean crushEntities$lambda$5(TurretWreckEntity this$0, Entity entity) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (entity != this$0) {
         Intrinsics.checkNotNull(entity);
         if (entity.getVehicle() == null) {
            return true;
         }
      }

      return false;
   }

   private static final boolean crushEntities$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "quaternionX", "getQuaternionX()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "quaternionY", "getQuaternionY()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "quaternionZ", "getQuaternionZ()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "quaternionW", "getQuaternionW()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "vehicleName", "getVehicleName()Ljava/lang/String;", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "health", "getHealth()F", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "wreckVisualId", "getWreckVisualId()Ljava/lang/String;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TurretWreckEntity.class, "crushPolicyId", "getCrushPolicyId()Ljava/lang/String;", 0))
         )
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      QUATERNION_X = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      QUATERNION_Y = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      QUATERNION_Z = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      QUATERNION_W = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      VEHICLE_NAME = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      WRECK_VISUAL_ID = var10000;
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      CRUSH_POLICY_ID = var10000;
      DamageModifier var8 = DamageModifier.Companion
         .createDefaultModifier()
         .multiply(0.02F, ModDamageTypes.CUSTOM_EXPLOSION)
         .multiply(0.02F, ModDamageTypes.MINE)
         .multiply(0.02F, ModDamageTypes.PROJECTILE_EXPLOSION);
      ResourceKey var10002 = DamageTypes.EXPLOSION;
      Intrinsics.checkNotNullExpressionValue(DamageTypes.EXPLOSION, "EXPLOSION");
      DAMAGE_MODIFIER = var8.multiply(0.02F, var10002);
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Axis.values().length];

         try {
            var0[Axis.X.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Axis.Z.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
