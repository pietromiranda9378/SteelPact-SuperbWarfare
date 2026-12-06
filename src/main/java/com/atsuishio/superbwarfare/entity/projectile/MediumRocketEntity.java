package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.blast.TntDefaults;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.List;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MediumRocketEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   @Nullable
   private MediumRocketEntity.Type type;
   private float fireProbability;
   private int fireTime;
   private int spreadAmount;
   private int spreadAngle;

   @Override
   public int farProjectileLookAheadTicks() {
      return switch (this.type == null ? -1 : MediumRocketEntity.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
         case 1 -> super.tickCount >= 3 ? 8 : 0;
         case 2 -> 1;
         default -> 0;
      };
   }

   public MediumRocketEntity(@NotNull EntityType<? extends MediumRocketEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      this.type = MediumRocketEntity.Type.AP;
      this.spreadAmount = 50;
      this.spreadAngle = 15;
      super.noCulling = true;
   }

   public MediumRocketEntity(
      @NotNull EntityType<? extends ThrowableItemProjectile> pEntityType,
      double pX,
      double pY,
      double pZ,
      @NotNull Level pLevel,
      float damage,
      float radius,
      float explosionDamage,
      float fireProbability,
      int fireTime,
      @Nullable MediumRocketEntity.Type type,
      int spreadAmount,
      int spreadAngle
   ) {
      super(pEntityType, pX, pY, pZ, pLevel);
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      this.type = MediumRocketEntity.Type.AP;
      this.spreadAmount = 50;
      this.spreadAngle = 15;
      super.noCulling = true;
      this.setDamageValue(damage);
      this.setExplosionRadiusValue(radius);
      this.setExplosionDamageValue(explosionDamage);
      this.fireProbability = fireProbability;
      this.fireTime = fireTime;
      this.type = type;
      this.spreadAmount = spreadAmount;
      this.spreadAngle = spreadAngle;
   }

   @NotNull
   public final MediumRocketEntity durability(int durability) {
      this.setDurability(durability);
      return this;
   }

   public boolean isColliding(@NotNull BlockPos pPos, @NotNull BlockState pState) {
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pState, "pState");
      return true;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putFloat("FireProbability", this.fireProbability);
      compound.putInt("FireTime", this.fireTime);
      if (this.type != null) {
         MediumRocketEntity.Type it = this.type;
         int $i$a$_let_MediumRocketEntity$addAdditionalSaveData$1 = 0;
         compound.putString("Type", it.name());
      }

      compound.putInt("SpreadAmount", this.spreadAmount);
      compound.putInt("SpreadAngle", this.spreadAngle);
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      String key$iv = "FireProbability";
      Integer tagType$iv = null;
      int $i$f$readIfPresent = 0;
      boolean present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_MediumRocketEntity$readAdditionalSaveData$1 = 0;
         this.fireProbability = compound.getFloat(key$iv);
      }

      key$iv = "FireTime";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_MediumRocketEntity$readAdditionalSaveData$2 = 0;
         this.fireTime = compound.getInt(key$iv);
      }

      key$iv = "Type";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         String it = key$iv;
         CompoundTag $this$readAdditionalSaveData_u24lambda_u245 = compound;
         int $i$a$_readIfPresent$default_MediumRocketEntity$readAdditionalSaveData$3 = 0;
         Object[] $this$firstOrNull$iv = MediumRocketEntity.Type.values();
         int $i$f$firstOrNull = 0;
         int $i$a$_let_MediumRocketEntity$readAdditionalSaveData$3$2 = 0;
         int var13 = $this$firstOrNull$iv.length;

         Object var10000;
         while (true) {
            if ($i$a$_let_MediumRocketEntity$readAdditionalSaveData$3$2 >= var13) {
               var10000 = null;
               break;
            }

            Object element$iv = $this$firstOrNull$iv[$i$a$_let_MediumRocketEntity$readAdditionalSaveData$3$2];
            int $i$a$_firstOrNull_MediumRocketEntity$readAdditionalSaveData$3$1 = 0;
            if (Intrinsics.areEqual(((MediumRocketEntity.Type)element$iv).name(), $this$readAdditionalSaveData_u24lambda_u245.getString(it))) {
               var10000 = element$iv;
               break;
            }

            $i$a$_let_MediumRocketEntity$readAdditionalSaveData$3$2++;
         }

         if (var10000 != null) {
            MediumRocketEntity.Type itx = (MediumRocketEntity.Type)var10000;
            $i$a$_let_MediumRocketEntity$readAdditionalSaveData$3$2 = 0;
            this.type = itx;
         }
      }

      key$iv = "SpreadAmount";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_MediumRocketEntity$readAdditionalSaveData$4 = 0;
         this.spreadAmount = compound.getInt(key$iv);
      }

      key$iv = "SpreadAngle";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_MediumRocketEntity$readAdditionalSaveData$5 = 0;
         this.spreadAngle = compound.getInt(key$iv);
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.SMALL_ROCKET.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      Level level = this.level();
      if (level instanceof ServerLevel) {
         if (this.type == MediumRocketEntity.Type.HE || this.type == MediumRocketEntity.Type.CM) {
            Vec3 var7 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var7, "getLocation(...)");
            this.causeExplode(var7);
            this.discard();
            return;
         }

         Double var10000 = this.blockPenetrationResistance(result);
         if (var10000 == null) {
            return;
         }

         double resistance = var10000;
         ServerLevel var6 = (ServerLevel)level;
         Vec3 var10001 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
         ParticleTool.cannonHitParticles(var6, var10001);
         Object var10002 = ModEntities.MEDIUM_ROCKET.get();
         Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
         MediumRocketEntity mediumRocket = new MediumRocketEntity((EntityType<? extends MediumRocketEntity>)var10002, level);
         mediumRocket.setPos(result.getLocation().add(this.getDeltaMovement().normalize().scale(0.99)));
         mediumRocket.shoot(
            this.getDeltaMovement().x,
            this.getDeltaMovement().y - this.getGravityValue(),
            this.getDeltaMovement().z,
            (float)(this.getDeltaMovement().length() * resistance),
            0.0F
         );
         this.inheritPenetrationState(mediumRocket, resistance, MediumRocketEntity::onHitBlock$lambda$8);
         ((ServerLevel)level).addFreshEntity((Entity)mediumRocket);
         this.discard();
      }
   }

   @Override
   public boolean endsFlightAt(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity instanceof VehicleEntity;
   }

   @Override
   public boolean bodiesPassOnStep(int step) {
      return step < 2;
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      if (super.tickCount >= 2) {
         Level level = this.level();
         if (level instanceof ServerLevel) {
            Entity entity = result.getEntity();
            Entity owner = this.getOwner();
            if (owner != null && Intrinsics.areEqual(entity, owner.getVehicle())) {
               return;
            }

            RegistryAccess var10001 = ((ServerLevel)level).registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue());
            if (entity instanceof LivingEntity) {
               ((LivingEntity)entity).invulnerableTime = 0;
            }

            if (entity instanceof VehicleEntity) {
               Vec3 var12 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var12, "getLocation(...)");
               this.causeExplode(var12);
               this.discard();
            }

            if (this.type == MediumRocketEntity.Type.AP) {
               Vec3 pos = entity.getBoundingBox().getCenter();
               List resultEntities = TraceTool.getEntitiesAlongVector(level, pos, this.getDeltaMovement(), MediumRocketEntity::onHitEntity$lambda$9);
               double resistance = 1.0;

               for (TraceTool.RayTraceResultEntity rayTraceResultEntity : (java.lang.Iterable<TraceTool.RayTraceResultEntity>)(resultEntities)) {
                  if (rayTraceResultEntity.entity != null) {
                     resistance *= 0.95;
                     Entity target = rayTraceResultEntity.entity;
                     if (rayTraceResultEntity.entity != entity) {
                        var10001 = ((ServerLevel)level).registryAccess();
                        Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
                        DamageHandlerKt.forceHurt(
                           target, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), (float)(this.getDamageValue() * resistance)
                        );
                        if (target instanceof LivingEntity) {
                           ((LivingEntity)target).invulnerableTime = 0;
                        }
                     }
                  }
               }

               this.setDeltaMovement(this.getDeltaMovement().scale(resistance));
               this.setDamage((float)(this.getDamageValue() * resistance));
            }
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.largeTrail();
         if (this.type == MediumRocketEntity.Type.CM && super.tickCount > 3) {
            BlockHitResult hitResult = this.level()
               .clip(new ClipContext(this.position(), this.position().add(this.getDeltaMovement().scale(8.0)), Block.OUTLINE, Fluid.ANY, (Entity)this));
            if (hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
               this.releaseClusterMunitions(this.getOwner());
            }
         }
      }
   }

   @NotNull
   @Override
   public FastThrowableProjectile.MotionSyncMode motionSyncMode() {
      return !this.shouldSyncMotion()
         ? FastThrowableProjectile.MotionSyncMode.NONE
         : ProjectileProfiles.motionSyncMode(this, FastThrowableProjectile.MotionSyncMode.EVERY_TICK);
   }

   @Override
   public boolean discardAfterExplode() {
      return true;
   }

   private final void releaseClusterMunitions(Entity shooter) {
      Level level = this.level();
      if (level instanceof ServerLevel) {
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         ParticleTool.spawnMediumExplosionParticles$default(level, var10001, false, 4, null);
         int var3 = this.spreadAmount;

         for (int var4 = 0; var4 < var3; var4++) {
            int $i$a$_repeat_MediumRocketEntity$releaseClusterMunitions$1 = 0;
            GunGrenadeEntity gunGrenadeEntity = new GunGrenadeEntity(
               shooter,
               level,
               6 * this.getDamageValue() / this.spreadAmount,
               5 * this.getExplosionDamageValue() / this.spreadAmount,
               this.getExplosionRadiusValue() / 2
            );
            Entity var10000 = (Entity)gunGrenadeEntity;
            Double var8 = TntDefaults.get("superbwarfare:cannon_shell#cm_submunition");
            TntEquivalents.set(var10000, var8 != null ? var8 : 0.0);
            gunGrenadeEntity.setPos(this.position().x, this.position().y, this.position().z);
            gunGrenadeEntity.shoot(
               this.getDeltaMovement().x,
               this.getDeltaMovement().y,
               this.getDeltaMovement().z,
               (float)(super.random.nextFloat() * 0.2F + 0.4F * this.getDeltaMovement().length()),
               this.spreadAngle
            );
            ((ServerLevel)level).addFreshEntity((Entity)gunGrenadeEntity);
         }

         this.discard();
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
      return 0.7F;
   }

   @Nullable
   public final MediumRocketEntity.Type getShellType() {
      return this.type;
   }

   public final void setType(@Nullable MediumRocketEntity.Type type) {
      this.type = type;
   }

   public final void setSpreadAmount(int spreadAmount) {
      this.spreadAmount = spreadAmount;
   }

   public final void setSpreadAngle(int spreadAngle) {
      this.spreadAngle = spreadAngle;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getMEDIUM_ROCKET_MODEL();
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return !this.hasPhysicalRocketMotor() && this.motionSyncMode() != FastThrowableProjectile.MotionSyncMode.NONE;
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

   private static final Unit onHitBlock$lambda$8(MediumRocketEntity $this$inheritPenetrationState) {
      Intrinsics.checkNotNullParameter($this$inheritPenetrationState, "$this$inheritPenetrationState");
      $this$inheritPenetrationState.setType(MediumRocketEntity.Type.AP);
      return Unit.INSTANCE;
   }

   private static final boolean onHitEntity$lambda$9(Entity it) {
      return true;
   }

      public static enum Type {
      AP,
      HE,
      CM;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<MediumRocketEntity.Type> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final MediumRocketEntity.Type[] $values() {
         return new MediumRocketEntity.Type[]{AP, HE, CM};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[MediumRocketEntity.Type.values().length];

         try {
            var0[MediumRocketEntity.Type.CM.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[MediumRocketEntity.Type.AP.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
