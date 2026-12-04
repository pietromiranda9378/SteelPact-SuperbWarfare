package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.audio.SpatialAudio;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.item.projectile.MortarShellItem;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.TrajectoryCalculator;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public class MortarEntity extends ArtilleryEntity {
   public static final EntityDataAccessor<Integer> FIRE_TIME = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Float> TARGET_PITCH = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Float> TARGET_YAW = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Boolean> INTELLIGENT = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> NEED_RESET_TARGET = SynchedEntityData.defineId(MortarEntity.class, EntityDataSerializers.BOOLEAN);
   private LivingEntity shooter = null;

   public MortarEntity(EntityType<MortarEntity> type, Level level) {
      super(type, level);
   }

   public MortarEntity(Level level, float yRot) {
      super((EntityType<?>)ModEntities.MORTAR.get(), level);
      this.setYRot(yRot);
      this.entityData.set(TARGET_YAW, yRot);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(INTELLIGENT, false);
      this.entityData.define(TARGET_PITCH, -70.0F);
      this.entityData.define(TARGET_YAW, this.getYRot());
      this.entityData.define(FIRE_TIME, 0);
      this.entityData.define(NEED_RESET_TARGET, true);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("TargetPitch", (Float)this.entityData.get(TARGET_PITCH));
      compound.putFloat("TargetYaw", (Float)this.entityData.get(TARGET_YAW));
      compound.putBoolean("Intelligent", (Boolean)this.entityData.get(INTELLIGENT));
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TargetPitch")) {
         this.entityData.set(TARGET_PITCH, compound.getFloat("TargetPitch"));
      }

      if (compound.contains("TargetYaw")) {
         this.entityData.set(TARGET_YAW, compound.getFloat("TargetYaw"));
      }

      if (compound.contains("Intelligent")) {
         this.entityData.set(INTELLIGENT, compound.getBoolean("Intelligent"));
      }
   }

   @Override
   public void vehicleShoot(LivingEntity living, @NotNull String weaponName) {
      if (((ItemStack)this.getItems().get(0)).getItem() instanceof MortarShellItem) {
         GunData gunData = this.getGunData(weaponName);
         if (gunData != null) {
            if ((Integer)this.entityData.get(FIRE_TIME) == 0) {
               SoundInfo soundInfo = gunData.get(GunProp.SOUND_INFO);
               this.shooter = living;
               this.entityData.set(FIRE_TIME, 25);
               if (!this.level().isClientSide()) {
                  VehicleReloadAudio.playOperatorCue(living, soundInfo.vehicleReload, 1.0F, 1.0F);
               }

               if (this.level() instanceof ServerLevel serverLevel) {
                  float radius = gunData.get(GunProp.SOUND_RADIUS).floatValue();
                  SpatialAudio.Cue cue = SpatialAudio.weaponCue(
                     soundInfo.getFire1P(), soundInfo.fire3P, soundInfo.fire3PFar, null, 0.25F * radius, radius, radius
                  );
                  SpatialAudio.emit(
                     serverLevel, this.position(), cue, 1.0F, this.random.nextFloat() * 0.1F + 1.0F, this, living, SpatialAudio.Category.WEAPON, weaponName
                  );
               }
            }
         }
      }
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      InteractionResult result = super.interact(player, hand);
      if (result != InteractionResult.PASS) {
         return result;
      } else {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem.getItem() instanceof ArtilleryIndicatorItem indicator && (Boolean)this.entityData.get(INTELLIGENT)) {
            return indicator.bind(mainHandItem, player, this);
         } else if (mainHandItem.getItem() instanceof MonitorItem && !(Boolean)this.entityData.get(INTELLIGENT)) {
            this.entityData.set(INTELLIGENT, true);
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.level().playSound(null, serverPlayer.getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F);
            }

            if (!player.isCreative()) {
               mainHandItem.shrink(1);
            }

            return InteractionResult.SUCCESS;
         } else if (mainHandItem.is(ModTags.Items.TOOLS_CROWBAR)) {
            if (((ItemStack)this.getItems().get(0)).getItem() instanceof MortarShellItem
               && (Integer)this.entityData.get(FIRE_TIME) == 0
               && this.level() instanceof ServerLevel) {
               this.vehicleShoot(player, "Main");
            }

            return InteractionResult.SUCCESS;
         } else if (mainHandItem.getItem() instanceof MortarShellItem
            && !player.isShiftKeyDown()
            && (Integer)this.entityData.get(FIRE_TIME) == 0
            && ((ItemStack)this.getItems().get(0)).isEmpty()) {
            this.getItems().set(0, mainHandItem.copyWithCount(1));
            if (!player.isCreative()) {
               mainHandItem.shrink(1);
            }

            this.vehicleShoot(player, "Main");
            this.entityData.set(NEED_RESET_TARGET, false);
            return InteractionResult.SUCCESS;
         } else {
            if (player.getMainHandItem().getItem() == ModItems.FIRING_PARAMETERS.get()) {
               this.setTarget(player.getMainHandItem(), player, "Main");
            }

            if (player.getOffhandItem().getItem() == ModItems.FIRING_PARAMETERS.get()) {
               this.setTarget(player.getOffhandItem(), player, "Main");
            }

            if (player.isShiftKeyDown()) {
               this.entityData.set(TARGET_YAW, player.getYRot());
            }

            return InteractionResult.FAIL;
         }
      }
   }

   @NotNull
   @Override
   public List<ItemStack> getRetrieveItems() {
      ArrayList<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack((ItemLike)ModItems.MORTAR_DEPLOYER.get()));
      if ((Boolean)this.entityData.get(INTELLIGENT)) {
         list.add(new ItemStack((ItemLike)ModItems.MONITOR.get()));
      }

      if (this.getItems().get(0) != ItemStack.EMPTY) {
         list.add((ItemStack)this.getItems().get(0));
      }

      return list;
   }

   protected float getEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pSize) {
      return 0.2F;
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if ((Integer)this.entityData.get(FIRE_TIME) > 0) {
         this.entityData.set(FIRE_TIME, (Integer)this.entityData.get(FIRE_TIME) - 1);
      }

      if ((Integer)this.entityData.get(FIRE_TIME) == 5 && ((ItemStack)this.getItems().get(0)).getItem() instanceof MortarShellItem) {
         Level level = this.level();
         GunData gunData = this.getGunData("Main");
         if (level instanceof ServerLevel server && gunData != null) {
            MortarShellEntity entityToSpawn = MortarShellItem.createShell(
               this.shooter,
               level,
               (ItemStack)this.getItems().get(0),
               this.getProjectileGravity("Main"),
               gunData.get(GunProp.DAMAGE).floatValue(),
               gunData.get(GunProp.EXPLOSION_DAMAGE).floatValue(),
               gunData.get(GunProp.EXPLOSION_RADIUS).floatValue()
            );
            TntEquivalents.stamp(entityToSpawn, gunData);
            entityToSpawn.setPos(this.getX(), this.getEyeY(), this.getZ());
            entityToSpawn.shoot(
               this.getLookAngle().x, this.getLookAngle().y, this.getLookAngle().z, this.getProjectileVelocity("Main"), this.getProjectileSpread("Main")
            );
            entityToSpawn.setLife(gunData.get(GunProp.PROJECTILE_LIFE));
            level.addFreshEntity(entityToSpawn);
            ParticleTool.spawnMediumCannonMuzzleParticles(
               this.getLookAngle(), new Vec3(this.getX(), this.getEyeY(), this.getZ()).add(this.getLookAngle().scale(1.5)), server, this
            );
            this.clearContent();
            if ((Boolean)this.entityData.get(INTELLIGENT) && (Boolean)this.entityData.get(NEED_RESET_TARGET)) {
               this.resetTarget("Main");
            }

            this.entityData.set(NEED_RESET_TARGET, true);
            gunData.shakePlayers(this);
         }
      }
   }

   @Override
   public void setTarget(@NotNull ItemStack stack, Entity entity, @NotNull String weaponName) {
      FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(stack);
      boolean canAim = true;
      this.setTargetPos(parameters.pos());
      this.setDepressed(!parameters.isDepressed());
      this.setRadius(parameters.radius());
      Vec3 randomPos = VectorToolKt.randomPos(this.getTargetPos().getCenter(), this.getRadius()).add(0.0, -1.0, 0.0);
      Vec3 flatTrajectory = TrajectoryCalculator.calculateLaunchVector(
         this.getEyePosition(), randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), this.getDepressed()
      );
      Vec3 highTrajectory = TrajectoryCalculator.calculateLaunchVector(
         this.getEyePosition(), randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), !this.getDepressed()
      );
      Component component = Component.literal("");
      Component location = Component.translatable("tips.superbwarfare.mortar.position", new Object[]{this.getDisplayName()})
         .append(
            Component.literal(
               " X:" + FormatTool.format0D(this.getX()) + " Y:" + FormatTool.format0D(this.getY()) + " Z:" + FormatTool.format0D(this.getZ()) + " "
            )
         );
      float angle = this.getXRot();
      if (flatTrajectory != null && highTrajectory != null) {
         angle = (float)(-VehicleVecUtils.getXRotFromVector(flatTrajectory));
         float angle2 = (float)(-VehicleVecUtils.getXRotFromVector(highTrajectory));
         if (angle < -this.getTurretMaxPitch() || angle > -this.getTurretMinPitch()) {
            if (!(angle2 > -this.getTurretMaxPitch()) || !(angle2 < -this.getTurretMinPitch())) {
               component = Component.translatable("tips.superbwarfare.mortar.warn", new Object[]{this.getDisplayName()});
               if (entity instanceof Player player) {
                  player.displayClientMessage(location.copy().append(component).withStyle(ChatFormatting.RED), false);
               }

               return;
            }

            component = Component.translatable("tips.superbwarfare.ballistics.warn2");
            canAim = false;
         }

         if (angle < -this.getTurretMaxPitch()) {
            component = Component.translatable("tips.superbwarfare.ballistics.warn");
            canAim = false;
         }
      } else {
         canAim = false;
         component = Component.translatable("tips.superbwarfare.mortar.out_of_range");
      }

      if (canAim) {
         this.look(randomPos);
         this.entityData.set(TARGET_PITCH, angle);
      } else if (entity instanceof Player player) {
         player.displayClientMessage(location.copy().append(component).withStyle(ChatFormatting.RED), false);
      }
   }

   @Override
   public void resetTarget(@NotNull String weaponName) {
      Vec3 randomPos = VectorToolKt.randomPos(this.getTargetPos().getCenter(), this.getRadius()).add(0.0, -1.0, 0.0);
      Vec3 launchVector = TrajectoryCalculator.calculateLaunchVector(
         this.getEyePosition(), randomPos, this.getProjectileVelocity(weaponName), this.getProjectileGravity(weaponName), this.getDepressed()
      );
      this.look(randomPos);
      if (launchVector != null) {
         float angle = (float)(-VehicleVecUtils.getXRotFromVector(launchVector));
         if (angle > -this.getTurretMaxPitch() && angle < -this.getTurretMinPitch()) {
            this.entityData.set(TARGET_PITCH, angle);
         }
      }
   }

   public void look(Vec3 pTarget) {
      Vec3 vec3 = Anchor.EYES.apply(this);
      double d0 = (pTarget.x - vec3.x) * 0.2;
      double d2 = (pTarget.z - vec3.z) * 0.2;
      this.entityData.set(TARGET_YAW, Mth.wrapDegrees((float)(Mth.atan2(d2, d0) * 180.0F / (float)Math.PI) - 90.0F));
   }

   @Override
   public void travel() {
      float diffY = Mth.wrapDegrees((Float)this.entityData.get(TARGET_YAW) - this.getYRot());
      float diffX = Mth.wrapDegrees((Float)this.entityData.get(TARGET_PITCH) - this.getXRot());
      this.setYRot(this.getYRot() + Mth.clamp(0.5F * diffY, -20.0F, 20.0F));
      this.setXRot(Mth.clamp(this.getXRot() + Mth.clamp(0.5F * diffX, -20.0F, 20.0F), -this.getTurretMaxPitch(), -this.getTurretMinPitch()));
   }

   private PlayState movementPredicate(AnimationState<MortarEntity> event) {
      return this.entityData.get(FIRE_TIME) > 0
         ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.mortar.fire"))
         : event.setAndContinue(RawAnimation.begin().thenLoop("animation.mortar.idle"));
   }

   @Override
   public void destroy() {
      if (this.level() instanceof ServerLevel level) {
         double x = this.getX();
         double y = this.getY();
         double z = this.getZ();
         ParticleTool.spawnMiniExplosionParticles(level, this.position());
         ItemEntity mortar = new ItemEntity(level, x, y + 1.0, z, new ItemStack((ItemLike)ModItems.MORTAR_DEPLOYER.get()));
         mortar.setPickUpDelay(10);
         level.addFreshEntity(mortar);
         if ((Boolean)this.entityData.get(INTELLIGENT)) {
            ItemEntity monitor = new ItemEntity(level, x, y + 1.0, z, new ItemStack((ItemLike)ModItems.MONITOR.get()));
            monitor.setPickUpDelay(10);
            level.addFreshEntity(monitor);
         }
      }

      super.destroy();
      this.discard();
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
   }

   @Override
   public int getMaxStackSize() {
      return 1;
   }

   @Override
   public void setChanged() {
      super.setChanged();
      if (!(Boolean)this.entityData.get(INTELLIGENT)) {
         this.vehicleShoot(null, "Main");
      }
   }

   @Nullable
   @Override
   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ModItems.MORTAR_DEPLOYER.get());
   }

   @Override
   public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
      return super.canPlaceItem(slot, stack) && (Integer)this.entityData.get(FIRE_TIME) == 0 && stack.getItem() instanceof MortarShellItem;
   }

   @Override
   public boolean canBind() {
      return (Boolean)this.entityData.get(INTELLIGENT);
   }
}
