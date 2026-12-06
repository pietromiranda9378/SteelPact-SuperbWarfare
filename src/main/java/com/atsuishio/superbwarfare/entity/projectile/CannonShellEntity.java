package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.blast.TntDefaults;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

public class CannonShellEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   @NotNull
   public static final CannonShellEntity.Companion Companion = new CannonShellEntity.Companion(null);
   private float fireProbability;
   private int fireTime;
   @Nullable
   private CannonShellEntity.Type type;
   private int spreadAmount;
   private int spreadAngle;
   public static final double AP_PASS_RESISTANCE = 0.95;

   public CannonShellEntity(@NotNull EntityType<? extends CannonShellEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.type = CannonShellEntity.Type.AP;
      this.spreadAmount = 50;
      this.spreadAngle = 15;
      super.noCulling = true;
   }

   @Override
   public boolean farProjectileUsesBulletTtl() {
      return this.type == CannonShellEntity.Type.AP || this.type == CannonShellEntity.Type.HE;
   }

   @Override
   public boolean farProjectileUsesLoadedFlight() {
      return this.type == CannonShellEntity.Type.AP || this.type == CannonShellEntity.Type.HE;
   }

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      return this.farProjectileUsesBulletTtl() ? 160 : 140;
   }

   @Override
   public int farProjectileLookAheadTicks() {
      return switch (this.type == null ? -1 : CannonShellEntity.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
         case 1, 2 -> super.tickCount >= 3 ? 8 : 0;
         case 3 -> 1;
         default -> 0;
      };
   }

   @NotNull
   public final CannonShellEntity durability(int durability) {
      this.setDurability(durability);
      return this;
   }

   @Override
   public boolean endsFlightAt(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return this.type != CannonShellEntity.Type.AP || entity instanceof VehicleEntity;
   }

   @Override
   protected double passVelocityFactor(@NotNull Entity entity, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(stepStart, "stepStart");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (this.type == CannonShellEntity.Type.AP && !(entity instanceof VehicleEntity)) {
         Entity shooter = this.getOwner();
         return shooter != null && Intrinsics.areEqual(entity, shooter.getVehicle())
            ? 1.0
            : Companion.apPassResistance((Entity)this, entity, stepStart, velocity);
      } else {
         return 1.0;
      }
   }

   @Override
   public void writeSpawnData(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      super.writeSpawnData(buffer);
      buffer.writeByte(this.type != null ? this.type.ordinal() : -1);
   }

   @Override
   public void readSpawnData(@NotNull FriendlyByteBuf additionalData) {
      Intrinsics.checkNotNullParameter(additionalData, "additionalData");
      super.readSpawnData(additionalData);
      int ordinal = additionalData.readByte();
      CannonShellEntity.Type var10001;
      if (ordinal < 0) {
         var10001 = null;
      } else {
         var10001 = (CannonShellEntity.Type)ArraysKt.getOrNull(CannonShellEntity.Type.values(), ordinal);
         if (var10001 == null) {
            int $i$a$_checkNotNull_CannonShellEntity$readSpawnData$1 = 0;
            String var5 = "Unknown cannon shell type " + ordinal;
            throw new IllegalStateException(var5.toString());
         }

         var10001 = var10001;
      }

      this.type = var10001;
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
         CannonShellEntity.Type it = this.type;
         int $i$a$_let_CannonShellEntity$addAdditionalSaveData$1 = 0;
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
         int $i$a$_readIfPresent$default_CannonShellEntity$readAdditionalSaveData$1 = 0;
         this.fireProbability = compound.getFloat(key$iv);
      }

      key$iv = "FireTime";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_CannonShellEntity$readAdditionalSaveData$2 = 0;
         this.fireTime = compound.getInt(key$iv);
      }

      key$iv = "Type";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         String it = key$iv;
         CompoundTag $this$readAdditionalSaveData_u24lambda_u246 = compound;
         int $i$a$_readIfPresent$default_CannonShellEntity$readAdditionalSaveData$3 = 0;
         Object[] $this$firstOrNull$iv = CannonShellEntity.Type.values();
         int $i$f$firstOrNull = 0;
         int $i$a$_let_CannonShellEntity$readAdditionalSaveData$3$2 = 0;
         int var13 = $this$firstOrNull$iv.length;

         Object var10000;
         while (true) {
            if ($i$a$_let_CannonShellEntity$readAdditionalSaveData$3$2 >= var13) {
               var10000 = null;
               break;
            }

            Object element$iv = $this$firstOrNull$iv[$i$a$_let_CannonShellEntity$readAdditionalSaveData$3$2];
            int $i$a$_firstOrNull_CannonShellEntity$readAdditionalSaveData$3$1 = 0;
            if (Intrinsics.areEqual(((CannonShellEntity.Type)element$iv).name(), $this$readAdditionalSaveData_u24lambda_u246.getString(it))) {
               var10000 = element$iv;
               break;
            }

            $i$a$_let_CannonShellEntity$readAdditionalSaveData$3$2++;
         }

         if (var10000 != null) {
            CannonShellEntity.Type itx = (CannonShellEntity.Type)var10000;
            $i$a$_let_CannonShellEntity$readAdditionalSaveData$3$2 = 0;
            this.type = itx;
         }
      }

      key$iv = "SpreadAmount";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_CannonShellEntity$readAdditionalSaveData$4 = 0;
         this.spreadAmount = compound.getInt(key$iv);
      }

      key$iv = "SpreadAngle";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$_readIfPresent$default_CannonShellEntity$readAdditionalSaveData$5 = 0;
         this.spreadAngle = compound.getInt(key$iv);
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.LARGE_SHELL_HE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   protected void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      Level level = this.level();
      if (level instanceof ServerLevel) {
         if (this.type == CannonShellEntity.Type.WP) {
            Entity var10000 = this.getOwner();
            if (var10000 != null) {
               Entity it = var10000;
               int $i$a$_let_CannonShellEntity$onHitBlock$1 = 0;
               Vec3 var10001 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
               this.findNearEntity(var10001, it);
            }

            Vec3 var10 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10, "getLocation(...)");
            this.causeExplode(var10);
            this.discard();
         }

         if (this.type != CannonShellEntity.Type.AP) {
            Vec3 var11 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var11, "getLocation(...)");
            this.causeExplode(var11);
            this.discard();
         } else {
            Double var8 = this.blockPenetrationResistance(result);
            if (var8 == null) {
               return;
            }

            double resistance = var8;
            if (this.shouldEmitDefaultImpactFx()) {
               ServerLevel var9 = (ServerLevel)level;
               Vec3 var12 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var12, "getLocation(...)");
               ParticleTool.cannonHitParticles(var9, var12);
            }

            Object var10002 = ModEntities.CANNON_SHELL.get();
            Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
            CannonShellEntity cannonShell = new CannonShellEntity((EntityType<? extends CannonShellEntity>)var10002, level);
            cannonShell.setPos(result.getLocation().add(this.getDeltaMovement().normalize().scale(0.99)));
            cannonShell.shoot(
               this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, (float)(this.getDeltaMovement().length() * resistance), 0.0F
            );
            this.inheritPenetrationState(cannonShell, resistance, CannonShellEntity::onHitBlock$lambda$10);
            ((ServerLevel)level).addFreshEntity((Entity)cannonShell);
            this.discard();
         }
      }
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Level level = this.level();
      if (level instanceof ServerLevel) {
         Entity entity = result.getEntity();
         if (this.getOwner() != null) {
            Entity var10001 = this.getOwner();
            Intrinsics.checkNotNull(var10001);
            if (Intrinsics.areEqual(entity, var10001.getVehicle())) {
               return;
            }
         }

         RegistryAccess var12 = this.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var12, "registryAccess(...)");
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var12, (Entity)this, this.getOwner()), this.getDamageValue());
         if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).invulnerableTime = 0;
         }

         if (this.type == CannonShellEntity.Type.WP) {
            Entity var10000 = this.getOwner();
            if (var10000 != null) {
               Entity it = var10000;
               int $i$a$_let_CannonShellEntity$onHitEntity$1 = 0;
               Vec3 var13 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var13, "getLocation(...)");
               this.findNearEntity(var13, it);
            }
         }

         if (entity instanceof VehicleEntity) {
            Vec3 var14 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var14, "getLocation(...)");
            this.causeExplode(var14);
            this.discard();
         }

         if (this.type == CannonShellEntity.Type.AP) {
            Vec3 pos = entity.getBoundingBox().getCenter();
            List resultEntities = TraceTool.getEntitiesAlongVector(level, pos, this.getDeltaMovement(), CannonShellEntity::onHitEntity$lambda$12);
            double resistance = 1.0;

            for (TraceTool.RayTraceResultEntity rayTraceResultEntity : (java.lang.Iterable<TraceTool.RayTraceResultEntity>)(resultEntities)) {
               if (rayTraceResultEntity.entity != null) {
                  resistance *= 0.95;
                  Entity target = rayTraceResultEntity.entity;
                  if (rayTraceResultEntity.entity != entity) {
                     var12 = this.level().registryAccess();
                     Intrinsics.checkNotNullExpressionValue(var12, "registryAccess(...)");
                     DamageHandlerKt.forceHurt(
                        target, ModDamageTypes.causeProjectileHitDamage(var12, (Entity)this, this.getOwner()), (float)(this.getDamageValue() * resistance)
                     );
                     if (target instanceof LivingEntity) {
                        ((LivingEntity)target).invulnerableTime = 0;
                     }
                  }
               }
            }

            this.setDeltaMovement(this.getDeltaMovement().scale(resistance));
            this.setDamage((float)(this.getDamageValue() * resistance));
         } else {
            Vec3 var16 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var16, "getLocation(...)");
            this.causeExplode(var16);
            this.discard();
         }
      }
   }

   public final void findNearEntity(@NotNull Vec3 pos, @NotNull Entity shooter) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      if (this.level() instanceof ServerLevel) {
         for (Entity e : new SeekTool.Builder(shooter).withinRange(pos, this.getExplosionRadiusValue()).notItsVehicle().baseFilter().noVehicle().build()) {
            double dis = pos.distanceTo(e.position());
            if (e instanceof LivingEntity && this.checkNoClip(e, pos)) {
               if (e instanceof Player && ((Player)e).isCreative()) {
                  return;
               }

               if (!((LivingEntity)e).level().isClientSide()) {
                  ((LivingEntity)e)
                     .addEffect(
                        new MobEffectInstance(
                           (MobEffect)ModMobEffects.PHOSPHORUS_FIRE.get(), (int)(300 - 30 * dis), (int)Math.max(this.getExplosionRadiusValue() - dis, 0.0)
                        ),
                        this.getOwner()
                     );
               }
            }
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         if ((this.type == CannonShellEntity.Type.CM || this.type == CannonShellEntity.Type.WP) && super.tickCount > 3) {
            int spreadTime = 8;
            BlockHitResult hitResult = this.level()
               .clip(new ClipContext(this.position(), this.position().add(this.getDeltaMovement().scale(spreadTime)), Block.OUTLINE, Fluid.ANY, (Entity)this));
            if (hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
               if (this.type == CannonShellEntity.Type.CM) {
                  this.releaseClusterMunitions(this.getOwner());
               } else {
                  this.releaseWp(this.getOwner());
               }

               return;
            }

            Entity target = TraceTool.findLookingEntity((Entity)this, this.getDeltaMovement().scale(spreadTime).length());
            if (target != null && !Intrinsics.areEqual(target, this)) {
               if (this.type == CannonShellEntity.Type.CM) {
                  this.releaseClusterMunitions(this.getOwner());
               } else {
                  this.releaseWp(this.getOwner());
               }
            }
         }
      }
   }

   public final void releaseClusterMunitions(@Nullable Entity shooter) {
      Level level = this.level();
      if (level instanceof ServerLevel) {
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         ParticleTool.spawnMediumExplosionParticles$default(level, var10001, false, 4, null);
         int var3 = this.spreadAmount;

         for (int var4 = 0; var4 < var3; var4++) {
            int $i$a$_repeat_CannonShellEntity$releaseClusterMunitions$1 = 0;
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

   private final void releaseWp(Entity shooter) {
      Level level = this.level();
      if (level instanceof ServerLevel) {
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         ParticleTool.spawnMediumExplosionParticles$default(level, var10001, false, 4, null);
         int var3 = this.spreadAmount;

         for (int var4 = 0; var4 < var3; var4++) {
            int $i$a$_repeat_CannonShellEntity$releaseWp$1 = 0;
            WhitePhosphorusProjectileEntity whitePhosphorusProjectileEntity = new WhitePhosphorusProjectileEntity(shooter, level);
            whitePhosphorusProjectileEntity.setPos(this.position().x, this.position().y, this.position().z);
            whitePhosphorusProjectileEntity.shoot(
               this.getDeltaMovement().x,
               this.getDeltaMovement().y,
               this.getDeltaMovement().z,
               (float)(super.random.nextFloat() * 0.02F + 0.3F * this.getDeltaMovement().length()),
               this.spreadAngle
            );
            ((ServerLevel)level).addFreshEntity((Entity)whitePhosphorusProjectileEntity);
         }

         this.discard();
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

   @Override
   protected boolean detonatesOnExpiry() {
      return false;
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.SHELL_FLY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.07F;
   }

   @Nullable
   public final CannonShellEntity.Type getShellType() {
      return this.type;
   }

   public final void setType(@Nullable CannonShellEntity.Type type) {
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
      return BedrockModelLoader.INSTANCE.getCANNON_SHELL_MODEL();
   }

   @Override
   public int getHiddenTicks() {
      return 1;
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return this.motionSyncMode() != FastThrowableProjectile.MotionSyncMode.NONE;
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
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }

   private static final Unit onHitBlock$lambda$10(CannonShellEntity $this$inheritPenetrationState) {
      Intrinsics.checkNotNullParameter($this$inheritPenetrationState, "$this$inheritPenetrationState");
      $this$inheritPenetrationState.setType(CannonShellEntity.Type.AP);
      return Unit.INSTANCE;
   }

   private static final boolean onHitEntity$lambda$12(Entity it) {
      return true;
   }

   @JvmStatic
   public static final double apPassResistance(@NotNull Entity round, @NotNull Entity body, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
      return Companion.apPassResistance(round, body, stepStart, velocity);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final double apPassResistance(@NotNull Entity round, @NotNull Entity body, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(round, "round");
         Intrinsics.checkNotNullParameter(body, "body");
         Intrinsics.checkNotNullParameter(stepStart, "stepStart");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Vec3 start = body.getBoundingBox().getCenter();
         double resistance = 1.0;

         for (TraceTool.RayTraceResultEntity hit : TraceTool.getEntitiesAlongVector(
            round.level(), start, velocity, _a0 -> CannonShellEntity.Companion.apPassResistance$lambda$0(round, _a0)
         )) {
            if (hit.entity != null) {
               resistance *= 0.95;
            }
         }

         Level var10000 = round.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         if (ProjectileCollisionQueries.allowsInteraction(var10000, stepStart.x, stepStart.z)
            && TraceTool.onVector(start, velocity, round.getBoundingBox().move(stepStart.subtract(round.position())))) {
            resistance *= 0.95;
         }

         return resistance;
      }

      private static final boolean apPassResistance$lambda$0(Entity $round, Entity it) {
         Intrinsics.checkNotNullParameter($round, "$round");
         return it != $round;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Type {
      AP,
      HE,
      CM,
      WP;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<CannonShellEntity.Type> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final CannonShellEntity.Type[] $values() {
         return new CannonShellEntity.Type[]{AP, HE, CM, WP};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[CannonShellEntity.Type.values().length];

         try {
            var0[CannonShellEntity.Type.CM.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[CannonShellEntity.Type.WP.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[CannonShellEntity.Type.AP.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
