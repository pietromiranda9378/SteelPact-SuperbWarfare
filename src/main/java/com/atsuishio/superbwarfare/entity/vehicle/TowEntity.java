package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;

public final class TowEntity extends GeoVehicleEntity {
   @NotNull
   public static final TowEntity.Companion Companion = new TowEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> LOADED;
   @NotNull
   private static final EntityDataAccessor<Integer> RELOAD_COOLDOWN;

   public TowEntity(@NotNull EntityType<TowEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      SynchedEntityData $this$defineSynchedData_u24lambda_u240 = super.entityData;
      int $i$a$_with_TowEntity$defineSynchedData$1 = 0;
      $this$defineSynchedData_u24lambda_u240.define(LOADED, false);
      $this$defineSynchedData_u24lambda_u240.define(RELOAD_COOLDOWN, 0);
   }

   public final boolean getLoaded() {
      return EntityUtilKt.<Boolean>getValue(LOADED, this, $$delegatedProperties[0]);
   }

   public final void setLoaded(boolean var1) {
      EntityUtilKt.setValue(LOADED, this, $$delegatedProperties[0], b);
   }

   private static Object getLoaded$delegate(TowEntity var0) {
      return LOADED;
   }

   public final int getReloadCooldown() {
      return EntityUtilKt.<Number>getValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1]).intValue();
   }

   public final void setReloadCooldown(int var1) {
      EntityUtilKt.setValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1], i);
   }

   private static Object getReloadCooldown$delegate(TowEntity var0) {
      return RELOAD_COOLDOWN;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putBoolean("State", this.getLoaded());
      compound.putInt("ReloadCoolDown", this.getReloadCooldown());
   }

   @Override
   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      this.setLoaded(compound.getBoolean("State"));
      this.setReloadCooldown(compound.getInt("ReloadCoolDown"));
   }

   @NotNull
   @Override
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      GunData var10000 = this.getGunData(0);
      if (var10000 == null) {
         return InteractionResult.SUCCESS;
      } else {
         GunData gunData = var10000;
         int coolDown = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(0) / 60));
         ItemStack stack = player.getMainHandItem();
         if (gunData.hasEnoughAmmoToShoot((Entity)player)) {
            this.setLoaded(true);
            return super.interact(player, hand);
         } else {
            if (!this.getLoaded()) {
               AmmoConsumer var7 = GunData.selectedAmmoConsumer$default(gunData, null, 1, null);
               Intrinsics.checkNotNull(stack);
               if (!var7.isAmmoItem(stack)) {
                  return super.interact(player, hand);
               }

               Level level = this.level();
               if (level instanceof ServerLevel && this.getReloadCooldown() == 0) {
                  this.modifyGunData(0, _a0 -> TowEntity.interact$lambda$1(player, _a0));
                  this.setLoaded(true);
                  VehicleReloadAudio.playOperatorCue((Entity)player, (SoundEvent)ModSounds.TYPE_63_RELOAD.get(), 1.0F, super.random.nextFloat() * 0.1F + 0.9F);
               } else {
                  player.displayClientMessage(
                     (Component)Component.literal(
                        FormatTool.format1DZ$default((double)(coolDown - this.getReloadCooldown()) / 20, null, 2, null)
                           + " / "
                           + FormatTool.format1DZ$default((double)coolDown / 20, null, 2, null)
                     ),
                     true
                  );
               }
            } else {
               this.setLoaded(false);
            }

            return InteractionResult.SUCCESS;
         }
      }
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.getReloadCooldown() > 0) {
         int var1 = this.getReloadCooldown();
         this.setReloadCooldown(var1 + -1);
      }
   }

   @NotNull
   @Override
   public List<ItemStack> getRetrieveItems() {
      ArrayList list = new ArrayList();
      list.add(new ItemStack((ItemLike)ModItems.TOW_DEPLOYER.get()));
      GunData data = this.getGunData(0);
      if (this.getLoaded() && data != null) {
         ItemStack stack = GunData.selectedAmmoConsumer$default(data, null, 1, null).stack().copyWithCount(data.withdrawAmmoCount());
         if (!stack.isEmpty()) {
            list.add(stack.copy());
         }
      }

      return list;
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (!result.isAccepted()) {
         return result;
      } else {
         Vec3 barrelVector = this.getBarrelVector(1.0F);
         Vec3 pos = this.getShootPos((Entity)living, 1.0F).add(barrelVector.scale(-0.5));
         AABB ab = new AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0));
         int coolDown = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(0) / 60));
         this.setReloadCooldown(coolDown);

         for (Entity entity : this.level().getEntities(EntityTypeTest.forClass(Entity.class), ab, _a0 -> TowEntity.vehicleShootResult$lambda$3(tmp0, _a0))) {
            RegistryAccess var10001 = entity.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            entity.hurt(ModDamageTypes.causeBurnDamage(var10001, (Entity)living), 30 - 2 * entity.distanceTo(this));
            double force = 4 - 0.7 * entity.distanceTo(this);
            entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z);
         }

         Level level = this.level();
         if (level instanceof ServerLevel) {
            Vec3 var10000 = VectorToolKt.unaryMinus(barrelVector);
            Intrinsics.checkNotNull(pos);
            ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, (ServerLevel)level, this);
            ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, (ServerLevel)level, this);
         }

         return result;
      }
   }

   @Override
   public void destroy() {
      Level level = this.level();
      if (level instanceof ServerLevel) {
         double x = this.getX();
         double y = this.getY();
         double z = this.getZ();
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         ParticleTool.spawnMiniExplosionParticles$default(level, var10001, false, 4, null);
         ItemEntity mortar = new ItemEntity(level, x, y + 1, z, new ItemStack((ItemLike)ModItems.MORTAR_BARREL.get()));
         mortar.setPickUpDelay(10);
         ((ServerLevel)level).addFreshEntity((Entity)mortar);
      }

      super.destroy();
      this.discard();
   }

   private static final void interact$lambda$1(Player $player, GunData data) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(data, "data");
      GunData.reloadAmmo$default(data, (Entity)$player, false, 2, null);
   }

   private static final boolean vehicleShootResult$lambda$2(TowEntity this$0, Entity target) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return target != this$0 && target != this$0.getFirstPassenger() && target.getVehicle() == null;
   }

   private static final boolean vehicleShootResult$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(TowEntity.class, "loaded", "getLoaded()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(TowEntity.class, "reloadCooldown", "getReloadCooldown()I", 0))
         )
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LOADED = var10000;
      var10000 = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      RELOAD_COOLDOWN = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final EntityDataAccessor<Integer> getRELOAD_COOLDOWN() {
         return TowEntity.RELOAD_COOLDOWN;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
