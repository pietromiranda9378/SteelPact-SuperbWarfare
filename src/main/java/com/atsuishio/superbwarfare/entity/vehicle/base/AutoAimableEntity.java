package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.RoundManager;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.projectile.DestroyableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;

public class AutoAimableEntity extends GeoVehicleEntity implements OwnableEntity {
   @NotNull
   public static final AutoAimableEntity.Companion Companion = new AutoAimableEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   private int changeTargetTimer;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> ACTIVE;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> TARGET_UUID;

   public AutoAimableEntity(@NotNull EntityType<?> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   public int getChangeTargetTimer() {
      return this.changeTargetTimer;
   }

   public void setChangeTargetTimer(int var1) {
      this.changeTargetTimer = var1;
   }

   @NotNull
   public String getTargetUUID() {
      return EntityUtilKt.getValue(TARGET_UUID, this, $$delegatedProperties[0]);
   }

   public void setTargetUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(TARGET_UUID, this, $$delegatedProperties[0], var1);
   }

   private static Object getTargetUUID$delegate(AutoAimableEntity var0) {
      return TARGET_UUID;
   }

   @NotNull
   public Optional<UUID> getOptionalOwnerUUID() {
      return EntityUtilKt.getValue(OWNER_UUID, this, $$delegatedProperties[1]);
   }

   public void setOptionalOwnerUUID(@NotNull Optional<UUID> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(OWNER_UUID, this, $$delegatedProperties[1], var1);
   }

   private static Object getOptionalOwnerUUID$delegate(AutoAimableEntity var0) {
      return OWNER_UUID;
   }

   public boolean getActive() {
      return EntityUtilKt.<Boolean>getValue(ACTIVE, this, $$delegatedProperties[2]);
   }

   public void setActive(boolean var1) {
      EntityUtilKt.setValue(ACTIVE, this, $$delegatedProperties[2], var1);
   }

   private static Object getActive$delegate(AutoAimableEntity var0) {
      return ACTIVE;
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      ItemStack stack = player.getMainHandItem();
      if (player.isCrouching() && !this.isWreck()) {
         if (player.level().isClientSide || !stack.is(ModTags.Items.TOOLS_CROWBAR) || this.getOwner() != null && player != this.getOwner()) {
            if (this.getOptionalOwnerUUID().isEmpty()) {
               this.setOwnerUUID(player.getUUID());
            }

            if (this.getOwner() == player) {
               this.setActive(!this.getActive());
               if (player instanceof ServerPlayer) {
                  player.level().playSound(null, ((ServerPlayer)player).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F);
               }

               InteractionResult var10000 = InteractionResult.sidedSuccess(this.level().isClientSide());
               Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
               return var10000;
            } else {
               return InteractionResult.PASS;
            }
         } else {
            ItemStack container = ContainerBlockItem.Companion.createInstance(this);
            if (!player.addItem(container)) {
               player.drop(container, false);
            }

            this.remove(RemovalReason.DISCARDED);
            this.discard();
            return InteractionResult.SUCCESS;
         }
      } else {
         this.setTargetUUID("");
         return super.interact(player, hand);
      }
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      SynchedEntityData $this$defineSynchedData_u24lambda_u240 = super.entityData;
      int $i$a$_with_AutoAimableEntity$defineSynchedData$1 = 0;
      $this$defineSynchedData_u24lambda_u240.define(TARGET_UUID, "");
      $this$defineSynchedData_u24lambda_u240.define(OWNER_UUID, Optional.empty());
      $this$defineSynchedData_u24lambda_u240.define(ACTIVE, false);
   }

   public void setOwnerUUID(@Nullable UUID pUuid) {
      this.setOptionalOwnerUUID(Optional.ofNullable(pUuid));
   }

   @Nullable
   public UUID getOwnerUUID() {
      return this.getOptionalOwnerUUID().orElse(null);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Active", this.getActive());
      if (this.getOptionalOwnerUUID().isPresent()) {
         compound.putUUID("Owner", this.getOptionalOwnerUUID().get());
      }
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      this.setActive(compound.getBoolean("Active"));
      UUID uuid = null;
      if (compound.hasUUID("Owner")) {
         uuid = compound.getUUID("Owner");
      } else {
         String s = compound.getString("Owner");

         try {
            MinecraftServer server = this.getServer();
            uuid = server == null ? UUID.fromString(s) : OldUsersConverter.convertMobOwnerIfNecessary(server, s);
         } catch (Exception var6) {
            Mod.LOGGER.error("Couldn't load owner UUID of {}: {}", this, var6);
            uuid = null;
         }
      }

      if (uuid != null) {
         try {
            this.setOwnerUUID(uuid);
         } catch (Throwable var5) {
         }
      }
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      this.autoAim();
      LivingEntity var10000 = this.getOwner();
      Team pTeam = var10000 != null ? var10000.getTeam() : null;
      if (pTeam != null && pTeam instanceof PlayerTeam && this.level() instanceof ServerLevel) {
         this.level().getScoreboard().addPlayerToTeam(this.getStringUUID(), (PlayerTeam)pTeam);
      }
   }

   public void autoAim() {
      if (!this.isWreck()) {
         if (this.getFirstPassenger() == null && this.getActive()) {
            String weaponName = "Main";
            GunData var10000 = this.getGunData(weaponName);
            if (var10000 != null) {
               GunData data = var10000;
               SeekInfo var26 = this.data().compute().getSeekInfo();
               if (var26 != null) {
                  SeekInfo seekInfo = var26;
                  double maxSeekRange = seekInfo.getMaxSeekRange();
                  double minSeekRange = seekInfo.getMinSeekRange();
                  int changeTargetTime = seekInfo.getChangeTargetTime();
                  int seekIterative = Math.max(1, seekInfo.getSeekIterative());
                  double minTargetSize = seekInfo.getMinTargetSize();
                  if (this.hasOperationalPower(seekInfo.getSeekEnergyCost())) {
                     ProjectileInfo projectileInfo = data.get(GunProp.PROJECTILE);
                     String projectileType = projectileInfo.getItemId();
                     String var27 = StringsKt.trim(projectileType).toString().toLowerCase(Locale.ROOT);
                     Intrinsics.checkNotNullExpressionValue(var27, "toLowerCase(...)");
                     String projectileTypeStr = var27;
                     int rpm = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(weaponName) / 60));
                     if (Intrinsics.areEqual(projectileTypeStr, "ray")
                        && this.getChargeProgress() < 1.0F
                        && this.getEnergy() > data.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                        float chargeSpeed = 1.0F / rpm;
                        this.setChargeProgress(Mth.clamp(this.getChargeProgress() + chargeSpeed, 0.0F, 1.0F));
                     }

                     Vec3 barrelRootPos = this.getShootPos(weaponName, 1.0F);
                     if (Intrinsics.areEqual(this.getTargetUUID(), "") && super.tickCount % seekIterative == 0) {
                        Entity nearestEntity = this.seekNearLivingEntity(
                           barrelRootPos, this.getTurretMinPitch(), this.getTurretMaxPitch(), minSeekRange, maxSeekRange, minTargetSize
                        );
                        if (nearestEntity != null) {
                           this.setTargetUUID(nearestEntity.getStringUUID());
                           this.consumeOperationalPower(seekInfo.getSeekEnergyCost());
                        }
                     }

                     label160: {
                        Level var28 = (Level)this.level();
                        Intrinsics.checkNotNullExpressionValue(var28, "level(...)");
                        Entity target = EntityFindUtil.findEntity(var28, this.getTargetUUID());
                        if (target != null && SeekTool.NOT_IN_SMOKE.test(target)) {
                           if (SeekTool.IS_INVULNERABLE.test(target) || VehicleVecUtils.getSubmergedHeight(target) >= target.getBbHeight()) {
                              break label160;
                           }

                           double targetVehicle = target.distanceTo(this);
                           if ((minSeekRange <= targetVehicle ? !(targetVehicle <= maxSeekRange) : true)
                              || target instanceof LivingEntity && ((LivingEntity)target).getHealth() <= 0.0F
                              || target instanceof VehicleEntity && ((VehicleEntity)target).isWreck()
                              || target == this
                              || target instanceof TargetEntity
                              || target instanceof Projectile
                                 && (((Projectile)target).onGround() || ((Projectile)target).getDeltaMovement().lengthSqr() < 1.0E-4)) {
                              break label160;
                           }

                           Entity targetVehiclex = target.getVehicle();
                           if (targetVehiclex != null) {
                              this.setTargetUUID(targetVehiclex.getStringUUID());
                           }

                           if (!target.isAlive()) {
                              this.setTargetUUID("");
                           }

                           Vec3 targetPos = target.getBoundingBox().getCenter();
                           Vec3 targetVel = target.getDeltaMovement();
                           Vec3 var29;
                           if (Intrinsics.areEqual(projectileTypeStr, "ray")) {
                              var29 = barrelRootPos.vectorTo(targetPos).normalize();
                           } else {
                              Intrinsics.checkNotNull(targetPos);
                              Vec3 var10002 = targetVel.scale(1.1 + super.random.nextFloat() * 0.2F);
                              Intrinsics.checkNotNullExpressionValue(var10002, "scale(...)");
                              var29 = RangeTool.calculateFiringSolution(
                                 barrelRootPos, targetPos, var10002, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName)
                              );
                           }

                           Vec3 targetVec = var29;
                           if (this.getLaserScale() == 0.0F) {
                              this.turretAutoAimFromVector(targetVec);
                              Vec3 var30 = this.getShootVec(weaponName, 1.0F);
                              Intrinsics.checkNotNull(targetVec);
                              if (VectorTool.calculateAngle(var30, targetVec) < 1.0) {
                                 if (!this.checkNoClip(target, barrelRootPos) || data.overHeat.get()) {
                                    int var22 = this.getChangeTargetTimer();
                                    this.setChangeTargetTimer(var22 + 1);
                                 } else if (this.level() instanceof ServerLevel) {
                                    if (Intrinsics.areEqual(projectileTypeStr, "ray") && this.getChargeProgress() == 1.0F) {
                                       this.rayShoot(this.getOwner(), target, data);
                                       this.setChangeTargetTimer(0);
                                    } else if (this.getAmmoCount(weaponName) > 0 && super.tickCount % rpm == 0) {
                                       this.vehicleShoot(this.getOwner(), "Main");
                                       this.setChangeTargetTimer(0);
                                    }
                                 }
                              }
                           }
                        } else {
                           this.setTargetUUID("");
                        }

                        if (this.getChangeTargetTimer() > changeTargetTime) {
                           this.setTargetUUID("");
                           this.setChangeTargetTimer(0);
                        }

                        return;
                     }

                     this.setTargetUUID("");
                  }
               }
            }
         }
      }
   }

   public boolean basicEnemyFilter(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof Projectile) {
         return false;
      } else {
         LivingEntity var10000 = this.getOwner();
         if (var10000 == null) {
            return false;
         } else {
            LivingEntity owner = var10000;
            return entity.getTeam() == null
               ? false
               : !entity.isAlliedTo((Entity)owner) && !entity.isAlliedTo(this) || TDMSavedData.Companion.enabledTDM(entity);
         }
      }
   }

   public boolean basicEnemyProjectileFilter(@NotNull Projectile projectile) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      LivingEntity var10000 = this.getOwner();
      if (var10000 == null) {
         return false;
      } else {
         LivingEntity owner = var10000;
         Entity var4 = projectile.getOwner();
         if (var4 == null) {
            return false;
         } else {
            Entity projectileOwner = var4;
            return projectileOwner == owner
               ? false
               : !projectileOwner.isAlliedTo((Entity)owner) || projectileOwner.getTeam() != null && TDMSavedData.Companion.enabledTDM(projectileOwner);
         }
      }
   }

   @Nullable
   public Entity seekNearLivingEntity(@NotNull Vec3 pos, double minAngle, double maxAngle, double minRange, double seekRange, double size) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      AABB box = new AABB(pos, pos).inflate(seekRange);
      int $i$a$_let_AutoAimableEntity$seekNearLivingEntity$1 = 0;
      List target = this.level().getEntitiesOfClass(Entity.class, box, _a0 -> AutoAimableEntity.seekNearLivingEntity$lambda$4$lambda$1((Entity)_a0));
      int $i$a$_also_AutoAimableEntity$seekNearLivingEntity$1$2 = 0;
      Level var10000 = (Level)this.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      Intrinsics.checkNotNull(box);
      Intrinsics.checkNotNull(target);
      RoundManager.addTargets(var10000, box, target, null, Entity.class);
      Intrinsics.checkNotNullExpressionValue(target, "let(...)");
      Iterable $this$sortedBy$iv = target;
      int $i$f$sortedBy = 0;
      Iterable var19 = CollectionsKt.sortedWith($this$sortedBy$iv, new AutoAimableEntity$seekNearLivingEntity$$inlined$sortedBy$1(pos));
      Iterator var20 = var19.iterator();

      while (true) {
         boolean var24 = false;
         Object var21 = null;
         if (!var20.hasNext()) {
            var10000 = null;
            break;
         }

         label54: {
            var21 = var20.next();
            Entity targetx = (Entity)var21;
            int $i$a$_find_AutoAimableEntity$seekNearLivingEntity$3 = 0;
            if (targetx.distanceToSqr(this) > minRange * minRange && targetx.distanceToSqr(this) <= seekRange * seekRange) {
               AutoAimableEntity.Companion var23 = Companion;
               Intrinsics.checkNotNull(targetx);
               if (var23.canAim(pos, targetx, minAngle, maxAngle)
                  && VehicleVecUtils.getSubmergedHeight(targetx) <= targetx.getBbHeight()
                  && this.checkNoClip(targetx, pos)
                  && (!(targetx instanceof Player) || !((Player)targetx).isSpectator() && !((Player)targetx).isCreative())
                  && (
                     targetx instanceof LivingEntity && targetx instanceof Enemy && ((LivingEntity)targetx).getHealth() > 0.0F
                        || this.isThreateningEntity(targetx, size, pos)
                        || this.basicEnemyFilter(targetx)
                  )
                  && SeekTool.NOT_IN_SMOKE.test(targetx)
                  && !SeekTool.IN_BLACKLIST.test(targetx)) {
                  var24 = true;
                  break label54;
               }
            }

            var24 = false;
         }

         if (var24) {
            var10000 = (Level)var21;
            break;
         }
      }

      return (Entity)var10000;
   }

   public boolean isThreateningEntity(@NotNull Entity target, double size, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (target instanceof SmallCannonShellEntity) {
         return false;
      } else {
         return !target.onGround() && target instanceof Projectile && (((Projectile)target).getBbWidth() >= size || ((Projectile)target).getBbHeight() >= size)
            ? this.checkNoClip(target, pos) && this.basicEnemyProjectileFilter((Projectile)target)
            : false;
      }
   }

   public boolean checkNoClip(@NotNull Entity target, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return this.level().clip(new ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, this)).getType() != Type.BLOCK;
   }

   public void rayShoot(@Nullable LivingEntity living, @NotNull Entity target, @NotNull GunData gunData) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      Level var10000 = (Level)this.level();
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
      ServerLevel serverLevel = (ServerLevel)var10000;
      SimpleParticleType var10001 = ParticleTypes.END_ROD;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
      ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, target.getX(), target.getEyeY(), target.getZ(), 12, 0.0, 0.0, 0.0, 0.05, true);
      var10001 = ParticleTypes.LAVA;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
      ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, target.getX(), target.getEyeY(), target.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true);
      Vec3 pos = target.getBoundingBox().getCenter();
      this.setLaserLength((float)this.getShootPos("Main", 1.0F).distanceTo(pos));
      RegistryAccess var7 = this.level().registryAccess();
      Intrinsics.checkNotNullExpressionValue(var7, "registryAccess(...)");
      DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserStaticDamage(var7, this, (Entity)living), (float)gunData.get(GunProp.DAMAGE).doubleValue());
      target.invulnerableTime = 0;
      if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
         Intrinsics.checkNotNull(pos);
         this.findNearEntity(pos, gunData, (Entity)living);
      }

      if (Math.random() < 0.25 && target instanceof LivingEntity) {
         ((LivingEntity)target).setRemainingFireTicks(40);
      }

      if (target instanceof Projectile && !(target instanceof DestroyableProjectile)) {
         Intrinsics.checkNotNull(pos);
         this.causeAirExplode(pos);
         target.discard();
      }

      if (!target.isAlive()) {
         this.setTargetUUID("");
      }

      this.setLaserScale(gunData.get(GunProp.SHOOT_ANIMATION_TIME).intValue());
      this.setChargeProgress(0.0F);
      this.playShootSound3p(living, "Main");
      this.consumeEnergy(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue());
   }

   public final void findNearEntity(@NotNull Vec3 vec, @NotNull GunData gunData, @Nullable Entity shooter) {
      Intrinsics.checkNotNullParameter(vec, "vec");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      Level var6 = (Level)this.level();
      ServerLevel var10000 = var6 instanceof ServerLevel ? (ServerLevel)var6 : null;
      if ((var6 instanceof ServerLevel ? (ServerLevel)var6 : null) != null) {
         ServerLevel serverLevel = var10000;
         double aoeDamage = gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue();
         double range = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue();

         for (Entity e : new SeekTool.Builder(this)
            .withinRange(vec, range)
            .notItsVehicle()
            .baseFilter()
            .smokeFilter()
            .noVehicle()
            .differentTeam()
            .notFriendly()
            .build()) {
            double dis = vec.distanceTo(e.getEyePosition());

            for (float i = 0.0F; i < dis; i += 0.2F) {
               Vec3 toVec = vec.vectorTo(e.getEyePosition()).normalize();
               Vec3 pos = vec.add(toVec.scale(i));
               SimpleParticleType var10001 = ParticleTypes.END_ROD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
               ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true);
            }

            SimpleParticleType var18 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var18, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true);
            RegistryAccess var19 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var19, "registryAccess(...)");
            DamageHandlerKt.forceHurt(
               e, ModDamageTypes.causeLaserDamage(var19, this, shooter), (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage)
            );
            if (shooter instanceof ServerPlayer) {
               Holder holder = Holder.direct(ModSounds.INDICATION.get());
               ((ServerPlayer)shooter)
                  .connection
                  .send(
                     (Packet)(
                        new ClientboundSoundPacket(
                           holder,
                           SoundSource.PLAYERS,
                           ((ServerPlayer)shooter).getX(),
                           ((ServerPlayer)shooter).getY(),
                           ((ServerPlayer)shooter).getZ(),
                           1.0F,
                           1.0F,
                           ((ServerPlayer)shooter).level().random.nextLong()
                        )
                     )
                  );
               MinecraftUtil.sendPacket((Player)shooter, new ClientIndicatorMessage(0, 5));
            }
         }
      }
   }

   private final void causeLaserExplode(Vec3 vec3, GunData gunData, Entity living) {
      float radius = (float)gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue();
      ParticleTool.ParticleType particleType = radius <= 4.0F
         ? ParticleTool.ParticleType.SMALL
         : (radius < 10.0F ? ParticleTool.ParticleType.MEDIUM : (radius < 20.0 ? ParticleTool.ParticleType.HUGE : ParticleTool.ParticleType.GIANT));
      this.createCustomExplosion()
         .damage((float)gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue())
         .radius(radius)
         .attacker(living)
         .position(vec3)
         .withParticleType(particleType)
         .tntEquivalent(gunData.get(GunProp.TNT_EQUIVALENT_KG).doubleValue())
         .explode();
   }

   private final void causeAirExplode(Vec3 vec3) {
      this.createCustomExplosion()
         .damage(5.0F)
         .radius(1.0F)
         .keepBlock()
         .attacker((Entity)this.getOwner())
         .position(vec3)
         .withParticleType(ParticleTool.ParticleType.MEDIUM)
         .tntEquivalent(TntBlast.tableCharge("superbwarfare:auto_aimable#air_burst"))
         .explode();
   }

   private static final boolean seekNearLivingEntity$lambda$4$lambda$1(Entity it) {
      return true;
   }

   private static final boolean seekNearLivingEntity$lambda$4$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   @JvmStatic
   public static final boolean canAim(@NotNull Vec3 pos, @NotNull Entity target, double minAngle, double maxAngle) {
      return Companion.canAim(pos, target, minAngle, maxAngle);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public EntityGetter level() {
      return (EntityGetter)this.level();
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(AutoAimableEntity.class, "targetUUID", "getTargetUUID()Ljava/lang/String;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(
               new MutablePropertyReference1Impl(AutoAimableEntity.class, "optionalOwnerUUID", "getOptionalOwnerUUID()Ljava/util/Optional;", 0)
            )
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(AutoAimableEntity.class, "active", "getActive()Z", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      ACTIVE = var10000;
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.OPTIONAL_UUID);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      OWNER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TARGET_UUID = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final boolean canAim(@NotNull Vec3 pos, @NotNull Entity target, double minAngle, double maxAngle) {
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(target, "target");
         Vec3 targetPos = target.getBoundingBox().getCenter();
         Vec3 toVec = pos.vectorTo(targetPos).normalize();
         Intrinsics.checkNotNull(toVec);
         double targetAngle = VehicleVecUtils.getXRotFromVector(toVec);
         return minAngle < targetAngle && targetAngle < maxAngle;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
