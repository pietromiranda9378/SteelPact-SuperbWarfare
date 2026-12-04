package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.audio.SpatialAudio;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModSerializers;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.projectile.MediumRocketItem;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;

public class SodayoPickUpRocketEntity extends ArtilleryEntity {
   public static final EntityDataAccessor<List<Integer>> LOADED_AMMO = SynchedEntityData.defineId(
      SodayoPickUpRocketEntity.class, (EntityDataSerializer)ModSerializers.INT_LIST_SERIALIZER.get()
   );
   public OBB body1;
   public OBB body2;
   public OBB body3;
   public OBB[] barrel = new OBB[12];
   public OBB turret;
   public OBB wheelLF;
   public OBB wheelRF;
   public OBB wheelLB;
   public OBB wheelRB;
   public int cooldown;

   public SodayoPickUpRocketEntity(EntityType<SodayoPickUpRocketEntity> type, Level world) {
      super(type, world);
      this.body1 = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(1.1875, 0.5, 3.41), new Quaterniond(), OBB.Part.BODY);
      this.body2 = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(1.1875, 0.375, 0.1875), new Quaterniond(), OBB.Part.BODY);
      this.body3 = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(1.1875, 0.094, 0.34375), new Quaterniond(), OBB.Part.BODY);
      this.wheelLF = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.25, 0.5, 0.5), new Quaterniond(), OBB.Part.WHEEL_LEFT);
      this.wheelLB = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.25, 0.5, 0.5), new Quaterniond(), OBB.Part.WHEEL_LEFT);
      this.wheelRF = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.25, 0.5, 0.5), new Quaterniond(), OBB.Part.WHEEL_RIGHT);
      this.wheelRB = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.25, 0.5, 0.5), new Quaterniond(), OBB.Part.WHEEL_RIGHT);
      this.barrel[0] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[1] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[2] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[3] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[4] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[5] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[6] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[7] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[8] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[9] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[10] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.barrel[11] = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.09375, 0.09375, 0.0625), new Quaterniond(), OBB.Part.INTERACTIVE);
      this.turret = new OBB(OBB.vec3ToVector3d(this.position()), new Vector3d(0.4765625, 0.3515625, 0.7578125), new Quaterniond(), OBB.Part.TURRET);
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((source, damage) -> this.getSourceAngle(source, 0.25F) * damage);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      IntArrayList list = new IntArrayList();

      for (int i = 0; i < this.getContainerSize(); i++) {
         list.add(-1);
      }

      this.entityData.define(LOADED_AMMO, list);
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.setChanged();
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getMainHandItem();
      OBB lookingObb = OBB.getLookingObb(player, player.getEntityReach());
      if (stack.isEmpty()) {
         player.swing(InteractionHand.MAIN_HAND);
         if (this.level() instanceof ServerLevel serverLevel && this.cooldown == 0) {
            for (int i = 0; i < this.barrel.length; i++) {
               if (lookingObb == this.barrel[i]) {
                  if (((ItemStack)this.getItems().get(i)).isEmpty()) {
                     return super.interact(player, hand);
                  }

                  player.addItem(((ItemStack)this.getItems().get(i)).copyWithCount(1));
                  Vec3 vec3 = OBB.vector3dToVec3(this.barrel[i].center);
                  serverLevel.playSound(
                     null, vec3.x, vec3.y, vec3.z, (SoundEvent)ModSounds.TYPE_63_RELOAD.get(), SoundSource.PLAYERS, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
                  );
                  this.cooldown = 5;
                  this.getItems().set(i, ItemStack.EMPTY);
                  this.setChanged();
                  return InteractionResult.SUCCESS;
               }
            }
         }
      }

      if (stack.getItem() instanceof MediumRocketItem) {
         for (int ix = 0; ix < this.barrel.length; ix++) {
            if (lookingObb == this.barrel[ix]
               && ((ItemStack)this.getItems().get(ix)).isEmpty()
               && this.level() instanceof ServerLevel serverLevel
               && this.cooldown == 0) {
               this.setItem(ix, stack.copyWithCount(1));
               if (!player.isCreative()) {
                  stack.shrink(1);
               }

               Vec3 vec3 = OBB.vector3dToVec3(this.barrel[ix].center);
               serverLevel.playSound(
                  null, vec3.x, vec3.y, vec3.z, (SoundEvent)ModSounds.TYPE_63_RELOAD.get(), SoundSource.PLAYERS, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
               );
               this.cooldown = 5;
               this.setChanged();
            }

            player.swing(InteractionHand.MAIN_HAND);
         }

         return InteractionResult.SUCCESS;
      } else {
         if (this.cooldown == 0 && !player.isShiftKeyDown() && (stack.is(ModTags.Items.TOOLS_CROWBAR) || stack.is(Items.FLINT_AND_STEEL))) {
            if (this.lookingAtBarrel(player)) {
               for (int ix = 0; ix < this.barrel.length; ix++) {
                  if (lookingObb == this.barrel[ix] && ((ItemStack)this.getItems().get(ix)).getItem() instanceof MediumRocketItem) {
                     this.cooldown = 10;
                     this.shoot(player, ix);
                     this.getItems().set(ix, ItemStack.EMPTY);
                     this.setChanged();
                  }
               }

               player.swing(InteractionHand.MAIN_HAND);
               return InteractionResult.SUCCESS;
            }

            for (int ixx = 0; ixx < 12; ixx++) {
               if (((ItemStack)this.getItems().get(ixx)).getItem() instanceof MediumRocketItem) {
                  this.cooldown = 10;
                  this.shoot(player, ixx);
                  this.getItems().set(ixx, ItemStack.EMPTY);
                  this.setChanged();
                  player.swing(InteractionHand.MAIN_HAND);
                  return InteractionResult.SUCCESS;
               }
            }
         }

         return super.interact(player, hand);
      }
   }

   public boolean lookingAtBarrel(Player player) {
      OBB lookingObb = OBB.getLookingObb(player, player.getEntityReach());

      for (int i = 0; i < 12; i++) {
         if (lookingObb == this.barrel[i]) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean canBind() {
      return true;
   }

   @Override
   public void vehicleShoot(@Nullable LivingEntity living, @NotNull String name) {
      if (!this.isWreck()) {
         for (int i = 0; i < 12; i++) {
            if (((ItemStack)this.getItems().get(i)).getItem() instanceof MediumRocketItem && living instanceof Player player && this.cooldown == 0) {
               this.shoot(player, i);
               this.cooldown = 3;
               this.getItems().set(i, ItemStack.EMPTY);
               this.setChanged();
            }
         }
      }
   }

   public void shoot(Player player, int i) {
      ItemStack stack = (ItemStack)this.getItems().get(i);
      if (stack.getItem() instanceof MediumRocketItem rocketItem) {
         GunData gunData = this.getGunData(rocketItem.type.toString());
         if (gunData != null) {
            float shootVelocity = this.getProjectileVelocity(gunData);
            float shootSpread = this.getProjectileSpread(gunData);
            float shootGravity = this.getProjectileGravity(gunData);
            OBB obb = this.barrel[i];
            Vec3 shootPos = OBB.vector3dToVec3(obb.center);
            MediumRocketEntity entityToSpawn = new MediumRocketEntity(
               (EntityType<? extends ThrowableItemProjectile>)ModEntities.MEDIUM_ROCKET.get(),
               shootPos.x,
               shootPos.y,
               shootPos.z,
               this.level(),
               gunData.get(GunProp.DAMAGE).floatValue(),
               gunData.get(GunProp.EXPLOSION_RADIUS).floatValue(),
               gunData.get(GunProp.EXPLOSION_DAMAGE).floatValue(),
               0.0F,
               0,
               rocketItem.type,
               gunData.get(GunProp.SPREAD_AMOUNT),
               gunData.get(GunProp.SPREAD_ANGLE)
            );
            entityToSpawn.durability(gunData.get(GunProp.AP_DURABILITY));
            TntEquivalents.stamp(entityToSpawn, gunData);
            entityToSpawn.setGravity(shootGravity);
            entityToSpawn.setOwner(player);
            Vec3 barrelVector = this.getBarrelVector(1.0F);
            entityToSpawn.shoot(barrelVector.x, barrelVector.y, barrelVector.z, shootVelocity, shootSpread);
            this.level().addFreshEntity(entityToSpawn);
            if (this.level() instanceof ServerLevel serverLevel) {
               float radius = gunData.get(GunProp.SOUND_RADIUS).floatValue();
               SpatialAudio.emit(
                  serverLevel,
                  shootPos,
                  SpatialAudio.weaponCue(null, gunData.get(GunProp.SOUND_INFO).fire3P, null, null, radius, radius, radius),
                  1.0F,
                  this.random.nextFloat() * 0.1F + 0.95F,
                  this,
                  player,
                  SpatialAudio.Category.WEAPON,
                  gunData.vehicleWeaponIdentity
               );
            }

            AABB ab = new AABB(this.getBoundingBox().getCenter(), this.getBoundingBox().getCenter())
               .inflate(0.75)
               .move(barrelVector.scale(-2.0))
               .expandTowards(barrelVector.scale(-5.0));

            for (Entity entity : this.level().getEntities(EntityTypeTest.forClass(Entity.class), ab, target -> target != this)) {
               entity.hurt(ModDamageTypes.causeBurnDamage(entity.level().registryAccess(), player), 30.0F - 2.0F * entity.distanceTo(this));
               double force = 4.0 - 0.7 * entity.distanceTo(this);
               entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z);
            }

            if (this.level() instanceof ServerLevel serverLevel) {
               ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector.scale(-1.0), shootPos.add(barrelVector.scale(-0.5)), serverLevel, this);
               ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector.scale(-1.0), shootPos.add(barrelVector.scale(-1.5)), serverLevel, this);
               ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, shootPos.add(barrelVector.scale(1.5)), serverLevel, this);
            }

            gunData.shakePlayers(this);
         }
      }
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.decoyInputDown()) {
         this.horn();
      }

      if (this.cooldown > 0) {
         this.cooldown--;
      }

      this.refreshDimensions();
   }

   @Override
   public int getMaxStackSize() {
      return 1;
   }

   @Override
   public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
      return false;
   }

   @NotNull
   @Override
   public List<OBB> getOBBs() {
      return List.of(
         this.barrel[0],
         this.barrel[1],
         this.barrel[2],
         this.barrel[3],
         this.barrel[4],
         this.barrel[5],
         this.barrel[6],
         this.barrel[7],
         this.barrel[8],
         this.barrel[9],
         this.barrel[10],
         this.barrel[11],
         this.turret,
         this.body1,
         this.body2,
         this.body3,
         this.wheelLB,
         this.wheelRB,
         this.wheelLF,
         this.wheelRF
      );
   }

   @Override
   public void updateOBB() {
      Matrix4d transform = this.getVehicleTransform(1.0F);
      Vector4d worldPositionBody1 = this.transformPosition(transform, 0.0, 1.0, 0.593);
      this.body1.center.set(new Vector3f((float)worldPositionBody1.x, (float)worldPositionBody1.y, (float)worldPositionBody1.z));
      this.body1.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionBody2 = this.transformPosition(transform, 0.0, 1.875, 0.375);
      this.body2.center.set(new Vector3f((float)worldPositionBody2.x, (float)worldPositionBody2.y, (float)worldPositionBody2.z));
      this.body2.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionBody3 = this.transformPosition(transform, 0.0, 2.15625, 0.9);
      this.body3.center.set(new Vector3f((float)worldPositionBody3.x, (float)worldPositionBody3.y, (float)worldPositionBody3.z));
      this.body3.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionWheelLF = this.transformPosition(transform, 1.0, 0.5, 2.875);
      this.wheelLF.center.set(new Vector3f((float)worldPositionWheelLF.x, (float)worldPositionWheelLF.y, (float)worldPositionWheelLF.z));
      this.wheelLF.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionWheelRF = this.transformPosition(transform, -1.0, 0.5, 2.875);
      this.wheelRF.center.set(new Vector3f((float)worldPositionWheelRF.x, (float)worldPositionWheelRF.y, (float)worldPositionWheelRF.z));
      this.wheelRF.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionWheelLB = this.transformPosition(transform, 1.0, 0.5, -1.28);
      this.wheelLB.center.set(new Vector3f((float)worldPositionWheelLB.x, (float)worldPositionWheelLB.y, (float)worldPositionWheelLB.z));
      this.wheelLB.updateRotation(VectorTool.combineRotations(1.0F, this));
      Vector4d worldPositionWheelRB = this.transformPosition(transform, -1.0, 0.5, -1.28);
      this.wheelRB.center.set(new Vector3f((float)worldPositionWheelRB.x, (float)worldPositionWheelRB.y, (float)worldPositionWheelRB.z));
      this.wheelRB.updateRotation(VectorTool.combineRotations(1.0F, this));
      Matrix4d transformB = this.getBarrelTransform(1.0F);
      double i = 0.24375F;
      this.setBarrelOBB(0, -0.3659375, 0.244375);
      this.setBarrelOBB(1, -0.3659375 + i, 0.244375);
      this.setBarrelOBB(2, -0.3659375 + 2.0 * i, 0.244375);
      this.setBarrelOBB(3, -0.3659375 + 3.0 * i, 0.244375);
      this.setBarrelOBB(4, -0.3659375, 0.244375 - i);
      this.setBarrelOBB(5, -0.3659375 + i, 0.244375 - i);
      this.setBarrelOBB(6, -0.3659375 + 2.0 * i, 0.244375 - i);
      this.setBarrelOBB(7, -0.3659375 + 3.0 * i, 0.244375 - i);
      this.setBarrelOBB(8, -0.3659375, 0.244375 - 2.0 * i);
      this.setBarrelOBB(9, -0.3659375 + i, 0.244375 - 2.0 * i);
      this.setBarrelOBB(10, -0.3659375 + 2.0 * i, 0.244375 - 2.0 * i);
      this.setBarrelOBB(11, -0.3659375 + 3.0 * i, 0.244375 - 2.0 * i);
      Vector4d worldPositionTurret = this.transformPosition(transformB, 0.0, 0.0, 0.3740625);
      this.turret.center.set(new Vector3f((float)worldPositionTurret.x, (float)worldPositionTurret.y, (float)worldPositionTurret.z));
      this.turret.updateRotation(VectorTool.combineRotationsBarrel(1.0F, this));
   }

   private void setBarrelOBB(int index, double x, double y) {
      Vector4d vec = this.transformPosition(this.getBarrelTransform(1.0F), x, y, -0.44625);
      this.barrel[index].center.set(new Vector3f((float)vec.x, (float)vec.y, (float)vec.z));
      this.barrel[index].updateRotation(VectorTool.combineRotationsBarrel(1.0F, this));
   }

   @Override
   public void setChanged() {
      super.setChanged();
      ArrayList<Integer> list = new ArrayList<>();

      for (ItemStack item : this.getItems()) {
         if (item.getItem() instanceof MediumRocketItem mediumRocketItem) {
            list.add(mediumRocketItem.type.ordinal());
         } else {
            list.add(-1);
         }
      }

      this.entityData.set(LOADED_AMMO, list);
   }
}
