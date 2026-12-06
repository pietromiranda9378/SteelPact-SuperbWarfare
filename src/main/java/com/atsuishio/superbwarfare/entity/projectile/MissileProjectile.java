package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class MissileProjectile extends DestroyableProjectile implements CustomSyncMotionEntity, IEntityAdditionalSpawnData {
   @NotNull
   public static final MissileProjectile.Companion Companion = new MissileProjectile.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   private boolean friendlySyncPending;
   private int pendingFriendlySyncTick;
   @JvmField
   @Nullable
   public Vec3 targetPos;
   @JvmField
   public int guideType;
   @JvmField
   public boolean distracted;
   @JvmField
   public boolean lost;
   @JvmField
   public boolean lostTarget;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> TARGET_UUID;

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      return 2400;
   }

   @Override
   protected boolean canHitEntity(@NotNull Entity target) {
      Intrinsics.checkNotNullParameter(target, "target");
      Entity launcher = this.getOwner();
      if (target != launcher && (launcher == null || target != launcher.getVehicle())) {
         if (this.getPersistentData().hasUUID("BvpLaserAircraft")
            && Intrinsics.areEqual(target.getUUID(), this.getPersistentData().getUUID("BvpLaserAircraft"))) {
            return false;
         } else {
            return this.getPersistentData().hasUUID("BvpTvAircraft")
                  && Intrinsics.areEqual(target.getUUID(), this.getPersistentData().getUUID("BvpTvAircraft"))
               ? false
               : super.canHitEntity(target);
         }
      } else {
         return false;
      }
   }

   @NotNull
   public String getTargetUUID() {
      return EntityUtilKt.getValue(TARGET_UUID, this, $$delegatedProperties[0]);
   }

   public void setTargetUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(TARGET_UUID, this, $$delegatedProperties[0], var1);
   }

   private static Object getTargetUUID$delegate(MissileProjectile var0) {
      return TARGET_UUID;
   }

   public MissileProjectile(@NotNull EntityType<? extends ThrowableItemProjectile> pEntityType, @NotNull Level pLevel) {
      super(pEntityType, pLevel);
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
   }

   public MissileProjectile(@NotNull EntityType<? extends ThrowableItemProjectile> pEntityType, @Nullable Entity pShooter, @NotNull Level pLevel) {
      super(pEntityType, pLevel);
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      this.setOwner(pShooter);
      if (pShooter != null) {
         this.setPos(pShooter.getX(), pShooter.getEyeY() - 0.1, pShooter.getZ());
      }
   }

   public final void setTargetUuid(@NotNull String uuid) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      this.setTargetUUID(uuid);
   }

   public final void setGuideType(int guideType) {
      this.guideType = guideType;
   }

   public final void setTargetVec(@Nullable Vec3 targetPos) {
      if (targetPos != null) {
         this.targetPos = targetPos;
      }
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(TARGET_UUID, "none");
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      if (compound.contains("TargetUuid")) {
         this.setTargetUUID(compound.getString("TargetUuid"));
      }
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putString("TargetUuid", this.getTargetUUID());
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      if (this.level() instanceof ServerLevel) {
         if (this.getFirstHit()) {
            this.setFirstHit(false);
            Vec3 var10001 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            this.causeExplode(var10001);
         }

         BlockPos resultPos = result.getBlockPos();
         float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
         if (hardness != -1.0F
            && ExplosionConfig.explosionsBreakBlocks()
            && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()
            && !ProjectileProfiles.suppressesVehicleBlockDamage((Entity)this)) {
            this.level().destroyBlock(resultPos, true);
         }

         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(result.getLocation());
         this.discard();
      }
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      Intrinsics.checkNotNull(entity);
      if (this.canHitEntity(entity)) {
         super.onHitEntity(result);
         if (this.level() instanceof ServerLevel) {
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue());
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
   protected void updateRotation() {
   }

   @Override
   public boolean interpolatesFlight() {
      return true;
   }

   public final void turn(@NotNull Vec3 vec3, float turnSpeed) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Vec3 v0 = this.getDeltaMovement().normalize();
      Vec3 vec3x = vec3.add(v0.scale(-0.4));
      Vec3 var10001 = this.getDeltaMovement();
      double var10002 = 1;
      Intrinsics.checkNotNull(v0);
      this.setDeltaMovement(var10001.scale(var10002 - 4.0E-4 * VehicleVecUtils.calculateAngle(vec3x, v0)));
      MissileTurn var10000 = MissileTurn.INSTANCE;
      var10001 = this.getLookAngle();
      Intrinsics.checkNotNullExpressionValue(var10001, "getLookAngle(...)");
      Vec3 var8 = var10000.rotateToward(var10001, vec3x, turnSpeed);
      if (var8 != null) {
         Vec3 facing = var8;
         double horizontal = facing.horizontalDistance();
         if (horizontal > 0.001) {
            this.setYRot((float)(-Mth.atan2(facing.x, facing.z) * (180.0 / Math.PI)));
         }

         this.setXRot((float)(-Mth.atan2(facing.y, horizontal) * (180.0 / Math.PI)));
      }
   }

   public boolean isNoGravity() {
      return true;
   }

   @Override
   public float getGravity() {
      return 0.0F;
   }

   @Override
   public void tick() {
      this.friendlySyncPending = false;
      super.tick();
      if (!this.isRemoved()) {
         if (this.deferTickSynchronization()) {
            this.pendingFriendlySyncTick = super.tickCount;
            this.friendlySyncPending = true;
         } else {
            this.syncFriendlyMissileState();
         }
      }
   }

   @Override
   protected void commitTickSynchronization() {
      boolean commitFriendly = this.friendlySyncPending && this.pendingFriendlySyncTick == super.tickCount;
      this.friendlySyncPending = false;
      super.commitTickSynchronization();
      if (commitFriendly && !this.isRemoved()) {
         this.syncFriendlyMissileState();
      }
   }

   private final void syncFriendlyMissileState() {
      if (!this.isRemoved()) {
         Level level = this.level();
         if ((Boolean)MiscConfig.SYNC_ENTITY_OVER_RANGE.get()) {
            if (this.getServer() != null) {
               MinecraftServer var10000 = this.getServer();
               Intrinsics.checkNotNull(var10000);
               int var8 = var10000.getTickCount();
               Object var10001 = MiscConfig.SYNC_ENTITY_INTERVAL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               if (var8 % ((Number)var10001).intValue() != 0) {
                  return;
               }
            }

            if (level instanceof ServerLevel && this.getOwner() != null) {
               ArrayList friendlyMissileList = new ArrayList();
               int var10002 = this.getId();
               ResourceLocation var10003 = ForgeRegistries.ENTITY_TYPES.getKey(this.getType());
               Intrinsics.checkNotNull(var10003);
               Vec3 var10004 = this.position();
               Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
               Vec3 var10005 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
               CompoundTag var10006 = this.serializeNBT();
               Intrinsics.checkNotNullExpressionValue(var10006, "serializeNBT(...)");
               EntitySyncMessage.SyncedEntity synced = new EntitySyncMessage.SyncedEntity(var10002, var10003, var10004, var10005, (Tag)var10006);
               friendlyMissileList.add(synced);
               MinecraftServer var9 = this.getServer();
               Intrinsics.checkNotNull(var9);
               List players = var9.getPlayerList().getPlayers();
               int recipients = 0;

               for (ServerPlayer player : (java.lang.Iterable<ServerPlayer>)(players)) {
                  if (SeekTool.IS_FRIENDLY.test(player, this.getOwner())) {
                     recipients++;
                     Intrinsics.checkNotNull(player);
                     Player var10 = (Player)player;
                     var10003 = ((ServerLevel)level).dimension().location();
                     Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
                     MinecraftUtil.sendPacketTo(var10, new EntitySyncMessage(var10003, friendlyMissileList, true));
                  }
               }

               NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "contact.missile", players.size(), recipients, 1, 0, 0L, 48, null);
            }
         }
      }
   }

   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(MissileProjectile.class, "targetUUID", "getTargetUUID()Ljava/lang/String;", 0))
         )
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(MissileProjectile.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TARGET_UUID = var10000;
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
