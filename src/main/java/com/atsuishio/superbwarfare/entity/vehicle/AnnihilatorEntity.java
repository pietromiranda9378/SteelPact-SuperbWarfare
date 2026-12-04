package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.api.weapon.ShotStatus;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.QuietExplosion;
import com.atsuishio.superbwarfare.tools.TraceTool;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Vector4d;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public class AnnihilatorEntity extends ArtilleryEntity {
   public static final EntityDataAccessor<Float> LASER_LEFT_LENGTH = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Float> LASER_MIDDLE_LENGTH = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Float> LASER_RIGHT_LENGTH = SynchedEntityData.defineId(AnnihilatorEntity.class, EntityDataSerializers.FLOAT);

   public AnnihilatorEntity(EntityType<AnnihilatorEntity> type, Level world) {
      super(type, world);
      this.noCulling = true;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(LASER_LEFT_LENGTH, 0.0F);
      this.entityData.define(LASER_MIDDLE_LENGTH, 0.0F);
      this.entityData.define(LASER_RIGHT_LENGTH, 0.0F);
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getMainHandItem();
      if (player.getMainHandItem().getItem() == ModItems.FIRING_PARAMETERS.get() && player.isCrouching()) {
         this.setTarget(player.getOffhandItem());
         return InteractionResult.SUCCESS;
      } else if (player.getOffhandItem().getItem() == ModItems.FIRING_PARAMETERS.get() && player.isCrouching()) {
         this.setTarget(player.getOffhandItem());
         return InteractionResult.SUCCESS;
      } else if (stack.is(ModTags.Items.TOOLS_CROWBAR) && !player.isCrouching()) {
         if (this.getChargeProgress() >= 1.0F) {
            this.vehicleShoot(player, "Main");
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.interact(player, hand);
      }
   }

   public void setTarget(ItemStack stack) {
      if (!this.isWreck()) {
         FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
         BlockPos pos = parameters.pos();
         this.setTargetPos(pos);
      }
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((source, damage) -> this.getSourceAngle(source, 3.0F) * damage);
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (!this.isWreck()) {
         String weaponName = "Main";
         GunData data = this.getGunData(weaponName);
         if (data != null) {
            ProjectileInfo projectileInfo = data.get(GunProp.PROJECTILE);
            String projectileType = projectileInfo.getId();
            String projectileTypeStr = projectileType.trim().toLowerCase(Locale.ROOT);
            int rpm = (int)Math.ceil(20.0F / (this.vehicleWeaponRpm(weaponName) / 60.0F));
            if (projectileTypeStr.equals("ray") && this.getChargeProgress() < 1.0F && this.getEnergy() > data.get(GunProp.AMMO_COST_PER_SHOOT)) {
               float chargeSpeed = 1.0F / rpm;
               this.setChargeProgress(Mth.clamp(this.getChargeProgress() + chargeSpeed, 0.0F, 1.0F));
            }
         }
      }
   }

   private float laserLength(Vec3 pos, LivingEntity living, GunData data) {
      BlockHitResult result = this.level().clip(new ClipContext(pos, pos.add(this.getBarrelVector(1.0F).scale(512.0)), Block.COLLIDER, Fluid.NONE, this));
      Vec3 hitPos = result.getLocation();
      BlockPos blockPos = result.getBlockPos();
      float hardness = this.level().getBlockState(blockPos).getBlock().defaultDestroyTime();
      if (ExplosionConfig.extraBlockEffects() && hardness != -1.0F) {
         net.minecraft.world.level.block.Block.dropResources(this.level().getBlockState(blockPos), this.level(), blockPos, null);
         this.level().destroyBlock(blockPos, true);
      }

      this.causeLaserExplode(hitPos, data, living);
      if (this.level() instanceof ServerLevel serverLevel) {
         QuietExplosion.explode(
            serverLevel,
            living,
            hitPos.x,
            hitPos.y,
            hitPos.z,
            (float)(data.get(GunProp.EXPLOSION_RADIUS) * 0.5),
            ExplosionConfig.explosionsBreakBlocks() ? ExplosionInteraction.BLOCK : ExplosionInteraction.NONE
         );
      }

      return (float)pos.distanceTo(hitPos);
   }

   private float laserLengthEntity(Vec3 pos, LivingEntity living, GunData data) {
      if (this.level() instanceof ServerLevel) {
         double distance = 262144.0;
         HitResult hitResult = TraceTool.pickNew(pos, 512.0, this.getBarrelVector(1.0F), this);
         if (hitResult.getType() != Type.MISS) {
            distance = hitResult.getLocation().distanceToSqr(pos);
            double blockReach = 5.0;
            if (distance > blockReach * blockReach) {
               Vec3 posB = hitResult.getLocation();
               hitResult = BlockHitResult.miss(posB, Direction.getNearest(pos.x, pos.y, pos.z), BlockPos.containing(posB));
            }
         }

         Vec3 viewVec = this.getBarrelVector(1.0F);
         Vec3 toVec = pos.add(viewVec.x * 512.0, viewVec.y * 512.0, viewVec.z * 512.0);
         AABB aabb = this.getBoundingBox().expandTowards(viewVec.scale(512.0)).inflate(1.0);
         EntityHitResult entityhitresult = ProjectileUtil.getEntityHitResult(this, pos, toVec, aabb, p -> !p.isSpectator(), distance);
         if (entityhitresult != null) {
            Vec3 targetPos = entityhitresult.getLocation();
            double distanceToTarget = pos.distanceToSqr(targetPos);
            if (distanceToTarget > distance || distanceToTarget > 262144.0) {
               hitResult = BlockHitResult.miss(targetPos, Direction.getNearest(viewVec.x, viewVec.y, viewVec.z), BlockPos.containing(targetPos));
            } else if (distanceToTarget < distance) {
               hitResult = entityhitresult;
            }

            if (hitResult.getType() == Type.ENTITY) {
               Entity passenger = this.getFirstPassenger();
               Entity target = ((EntityHitResult)hitResult).getEntity();
               DamageHandler.doDamage(
                  target, ModDamageTypes.causeLaserDamage(this.level().registryAccess(), this, passenger), data.get(GunProp.DAMAGE).floatValue()
               );
               target.invulnerableTime = 0;
               this.causeLaserExplode(targetPos, data, living);
               return (float)pos.distanceTo(hitResult.getLocation());
            }
         }
      }

      return 512.0F;
   }

   private void causeLaserExplode(Vec3 vec3, GunData gunData, Entity living) {
      float radius = gunData.get(GunProp.EXPLOSION_RADIUS).floatValue();
      ParticleTool.ParticleType particleType;
      if (radius <= 4.0F) {
         particleType = ParticleTool.ParticleType.SMALL;
      } else if (radius > 4.0F && radius < 10.0F) {
         particleType = ParticleTool.ParticleType.MEDIUM;
      } else if (radius >= 10.0F && radius < 20.0F) {
         particleType = ParticleTool.ParticleType.HUGE;
      } else {
         particleType = ParticleTool.ParticleType.GIANT;
      }

      this.createCustomExplosion()
         .damage(gunData.get(GunProp.EXPLOSION_DAMAGE).floatValue())
         .radius(radius)
         .attacker(living)
         .position(vec3)
         .withParticleType(particleType)
         .explode();
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(LivingEntity living, @NotNull String weaponName) {
      return this.shootResult(living, this.getGunData(weaponName), weaponName, false);
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(LivingEntity living, UUID uuid, Vec3 targetPos) {
      String weaponName = this.getGunName(this.getSeatIndex(living));
      return this.shootResult(living, this.getGunData(living), weaponName, true);
   }

   private ShotResult shootResult(LivingEntity living, GunData gunData, String weaponName, boolean enforceSchedule) {
      if (this.isWreck()) {
         return ShotResult.Companion.rejected(ShotRejectionReason.WRECKED, weaponName);
      } else if (!(this.level() instanceof ServerLevel)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.NOT_SERVER_AUTHORITY, weaponName);
      } else if (this.isVehicleActionFireAllowed() && (!enforceSchedule || this.permitsVehicleShotAttempt(living))) {
         if (gunData != null && weaponName != null) {
            int energyCost = gunData.get(GunProp.AMMO_COST_PER_SHOOT);
            if (gunData.canShoot(this.getAmmoSupplier()) && this.canConsume(energyCost)) {
               this.shoot(living, gunData);
               Matrix4d transform = this.getBarrelTransform(1.0F);
               Vector4d center = this.transformPosition(transform, 0.0, -0.045, 15.75);
               return new ShotResult(
                  ShotStatus.ACCEPTED,
                  ShotRejectionReason.NONE,
                  weaponName,
                  null,
                  new Vec3(center.x, center.y, center.z),
                  this.getBarrelVector(1.0F),
                  List.of()
               );
            } else {
               return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, weaponName);
            }
         } else {
            return ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, weaponName);
         }
      } else {
         return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName);
      }
   }

   public void shoot(LivingEntity living, GunData gunData) {
      if (gunData != null) {
         if (this.level() instanceof ServerLevel) {
            this.setChargeProgress(0.0F);
            this.consumeEnergy(gunData.get(GunProp.AMMO_COST_PER_SHOOT));
            Matrix4d transform = this.getBarrelTransform(1.0F);
            Vector4d worldPosition1 = this.transformPosition(transform, 2.703, -0.045, 15.75);
            Vector4d worldPosition2 = this.transformPosition(transform, 0.0, -0.045, 15.75);
            Vector4d worldPosition3 = this.transformPosition(transform, -2.703, -0.045, 15.75);
            Vec3 barrelLeftPos = new Vec3(worldPosition1.x, worldPosition1.y, worldPosition1.z);
            Vec3 barrelMiddlePos = new Vec3(worldPosition2.x, worldPosition2.y, worldPosition2.z);
            Vec3 barrelRightPos = new Vec3(worldPosition3.x, worldPosition3.y, worldPosition3.z);

            for (int i = 0; i < 10; i++) {
               Mod.queueServerWork(
                  i,
                  () -> {
                     this.entityData
                        .set(
                           LASER_LEFT_LENGTH,
                           Math.min(this.laserLength(barrelLeftPos, living, gunData), this.laserLengthEntity(barrelLeftPos, living, gunData))
                        );
                     this.entityData
                        .set(
                           LASER_MIDDLE_LENGTH,
                           Math.min(this.laserLength(barrelMiddlePos, living, gunData), this.laserLengthEntity(barrelMiddlePos, living, gunData))
                        );
                     this.entityData
                        .set(
                           LASER_RIGHT_LENGTH,
                           Math.min(this.laserLength(barrelRightPos, living, gunData), this.laserLengthEntity(barrelRightPos, living, gunData))
                        );
                  }
               );
            }

            int reloadTime = (int)Mth.clamp(20.0F / (Math.max(this.vehicleWeaponRpm("Main"), 1) / 60.0F), 1.0F, 2.1474836E9F);
            Mod.queueServerWork(reloadTime - 20, () -> {
               if (this.isAlive()) {
                  VehicleReloadAudio.playOperatorCue(living, gunData.get(GunProp.SOUND_INFO).vehicleReload, 1.0F, 1.0F);
               }
            });
            gunData.shakePlayers(this);
            this.playShootSound3p(living, gunData, barrelMiddlePos);
         }
      }
   }

   @Override
   public boolean canShoot(LivingEntity living) {
      GunData gunData = this.getGunData(this.getSeatIndex(living));
      return gunData != null && gunData.canShoot(this.getAmmoSupplier()) && this.canConsume(gunData.get(GunProp.AMMO_COST_PER_SHOOT)) && !this.isWreck();
   }

   private PlayState movementPredicate(AnimationState<AnnihilatorEntity> event) {
      return this.getChargeProgress() < 1.0F
         ? event.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.annihilator.fire"))
         : event.setAndContinue(RawAnimation.begin().thenLoop("animation.annihilator.idle"));
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
   }
}
