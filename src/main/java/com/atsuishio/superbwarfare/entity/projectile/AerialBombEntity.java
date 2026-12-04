package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.aircraft.AircraftBombFlight;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPenetrator;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombRetarder;
import com.atsuishio.superbwarfare.api.aircraft.AircraftClusterBomb;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMunitionDebug;
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AerialBombEntity extends DestroyableProjectile {
   @Nullable
   private Double clientDrag;
   private boolean clientGuided;
   @Nullable
   private AircraftBombRetarder retarder;

   public AerialBombEntity(@NotNull EntityType<? extends AerialBombEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
   }

   public boolean ignoreExplosion() {
      return true;
   }

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      return 2400;
   }

   @Override
   public double farProjectileExplosionRadius() {
      return !AircraftClusterBomb.INSTANCE.configured(this)
            && !AircraftClusterBomb.INSTANCE.isTypedChild(this)
            && !AircraftClusterBomb.INSTANCE.isSensorDispenser(this)
         ? super.farProjectileExplosionRadius()
         : 0.0;
   }

   public final boolean hasGuidedFlight() {
      String[] var1 = new String[]{"LASER", "GPS", "TV"};
      return SetsKt.setOf(var1).contains(this.getPersistentData().getString("BvpBombMode"));
   }

   @JvmOverloads
   public final void configure(
      @NotNull String mode,
      @NotNull UUID aircraft,
      float gravity,
      double drag,
      double turnDegrees,
      float damage,
      float radius,
      @Nullable Vec3 gps,
      @Nullable UUID target
   ) {
      boolean var10000;
      label26: {
         Intrinsics.checkNotNullParameter(mode, "mode");
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         if (!this.level().isClientSide) {
            String[] var12 = new String[]{"DUMB", "LASER", "GPS", "TV"};
            if (SetsKt.setOf(var12).contains(mode)) {
               var10000 = true;
               break label26;
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         String it = "Failed requirement.";
         throw new IllegalArgumentException(it.toString());
      } else {
         this.setGravity(gravity);
         this.setExplosionDamageValue(damage);
         this.setExplosionRadiusValue(radius);
         this.getPersistentData().putString("BvpBombMode", mode);
         this.getPersistentData().putUUID("BvpBombAircraft", aircraft);
         this.getPersistentData().putDouble("BvpBombDrag", drag);
         this.getPersistentData().putDouble("BvpBombTurn", turnDegrees);
         if (target != null) {
            int $i$a$_let_AerialBombEntity$configure$1 = 0;
            this.getPersistentData().putUUID("BvpBombTarget", target);
         }

         if (gps != null) {
            int $i$a$_let_AerialBombEntity$configure$2 = 0;
            this.getPersistentData().putDouble("BvpBombGpsX", gps.x);
            this.getPersistentData().putDouble("BvpBombGpsY", gps.y);
            this.getPersistentData().putDouble("BvpBombGpsZ", gps.z);
         }
      }
   }

   // $VF: synthetic method
   public static void configure$default(
      AerialBombEntity var0,
      String var1,
      UUID var2,
      float var3,
      double var4,
      double var6,
      float var8,
      float var9,
      Vec3 var10,
      UUID var11,
      int var12,
      Object var13
   ) {
      if (var13 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: configure");
      } else {
         if ((var12 & 256) != 0) {
            var11 = null;
         }

         var0.configure(var1, var2, var3, var4, var6, var8, var9, var10, var11);
      }
   }

   public final void configureRetarder(@NotNull AircraftBombRetarder.Configuration configuration) {
      Intrinsics.checkNotNullParameter(configuration, "configuration");
      if (this.level().isClientSide
         || !Intrinsics.areEqual(this.getPersistentData().getString("BvpBombMode"), "DUMB")
         || this.getPersistentData().getDouble("BvpBombDrag") != 0.0
         || AircraftClusterBomb.INSTANCE.configured(this)) {
         String var2 = "Failed requirement.";
         throw new IllegalArgumentException(var2.toString());
      } else {
         this.retarder = AircraftBombRetarder.Companion.start(configuration);
      }
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      if (this.retarder != null) {
         AircraftBombRetarder it = this.retarder;
         int $i$a$_let_AerialBombEntity$addAdditionalSaveData$1 = 0;
         compound.put("BvpBombRetarderV1", (Tag)it.toTag());
      }
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      AircraftBombRetarder var4;
      if (compound.contains("BvpBombRetarderV1")) {
         if (!compound.contains("BvpBombRetarderV1", 10)) {
            String var2 = "Failed requirement.";
            throw new IllegalArgumentException(var2.toString());
         }

         AircraftBombRetarder.Companion var10001 = AircraftBombRetarder.Companion;
         CompoundTag var10002 = compound.getCompound("BvpBombRetarderV1");
         Intrinsics.checkNotNullExpressionValue(var10002, "getCompound(...)");
         var4 = var10001.fromTag(var10002);
      } else {
         var4 = null;
      }

      this.retarder = var4;
      if (this.retarder != null
         && (
            !Intrinsics.areEqual(this.getPersistentData().getString("BvpBombMode"), "DUMB")
               || this.getPersistentData().getDouble("BvpBombDrag") != 0.0
               || AircraftClusterBomb.INSTANCE.configured(this)
         )) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      }
   }

   @Override
   public boolean interpolatesFlight() {
      return this.retarder != null || (this.level().isClientSide ? this.clientGuided : this.hasGuidedFlight());
   }

   private final Double bombDrag() {
      return this.level().isClientSide
         ? this.clientDrag
         : (this.getPersistentData().contains("BvpBombMode") ? this.getPersistentData().getDouble("BvpBombDrag") : null);
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return !this.interpolatesFlight() && this.motionSyncMode() != FastThrowableProjectile.MotionSyncMode.NONE;
   }

   @Override
   public void lerpMotion(double x, double y, double z) {
      if (!this.level().isClientSide || this.retarder == null) {
         super.lerpMotion(x, y, z);
      }
   }

   @Override
   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
      if (!this.level().isClientSide || this.retarder == null) {
         super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
      }
   }

   @NotNull
   @Override
   public Vec3 ballisticStep(@NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      Vec3 base = super.ballisticStep(velocity);
      Double var10000 = this.bombDrag();
      if (var10000 != null) {
         double drag = var10000;
         return AircraftBombFlight.applyHorizontalDrag(base, drag);
      } else {
         return base;
      }
   }

   @Override
   protected boolean deferTickSynchronization() {
      return true;
   }

   @Override
   public void writeSpawnData(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      super.writeSpawnData(buffer);
      Double var10001 = this.bombDrag();
      buffer.writeDouble(var10001 != null ? var10001 : -1.0);
      buffer.writeBoolean(this.hasGuidedFlight());
      AircraftBombRetarder.Companion.writeSpawn(this.retarder, buffer);
   }

   @Override
   public void readSpawnData(@NotNull FriendlyByteBuf additionalData) {
      Intrinsics.checkNotNullParameter(additionalData, "additionalData");
      super.readSpawnData(additionalData);
      double drag = additionalData.readDouble();
      this.clientDrag = !Double.isInfinite(drag) && !Double.isNaN(drag) && drag >= 0.0 ? drag : null;
      this.clientGuided = additionalData.readBoolean();
      this.retarder = AircraftBombRetarder.Companion.readSpawn(additionalData);
      if (this.retarder != null && (this.clientGuided || !Intrinsics.areEqual(this.clientDrag, 0.0))) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      }
   }

   @Override
   protected void afterClientFlightStep() {
      Double var10000 = this.bombDrag();
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$_let_AerialBombEntity$afterClientFlightStep$1 = 0;
         Vec3 var10001 = this.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
         this.setDeltaMovement(AircraftBombFlight.applyHorizontalDrag(var10001, it));
      }
   }

   @Override
   public void tick() {
      try {
         this.flightTick();
      } finally {
         this.commitTickSynchronization();
      }
   }

   private final void flightTick() {
      super.tick();
      if (!this.isRemoved()) {
         if (!this.level().isClientSide) {
            if (!AircraftBombPenetrator.INSTANCE.tick(this)) {
               if (!AircraftClusterBomb.INSTANCE.tick(this)) {
                  AircraftBombRetarder data = this.retarder;
                  if (data != null) {
                     int $i$a$_let_AerialBombEntity$flightTick$1 = 0;
                     Vec3 var10002 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
                     this.setDeltaMovement(data.advance(var10002));
                  } else {
                     CompoundTag datax = this.getPersistentData();
                     if (datax.contains("BvpBombMode")) {
                        String mode = datax.getString("BvpBombMode");
                        boolean guided = !Intrinsics.areEqual(mode, "DUMB");
                        Vec3 velocity = this.getDeltaMovement();
                        if (!guided) {
                           Intrinsics.checkNotNull(velocity);
                           velocity = AircraftBombFlight.applyHorizontalDrag(velocity, datax.getDouble("BvpBombDrag"));
                        }

                        Vec3 var25;
                        label150: {
                           if (mode != null) {
                              switch (mode.hashCode()) {
                                 case 2690:
                                    if (mode.equals("TV")) {
                                       if (AircraftTvGuidance.INSTANCE.isTv((Entity)this)) {
                                          var25 = AircraftTvGuidance.aimPoint((Entity)this);
                                       } else if (datax.hasUUID("BvpBombTarget")) {
                                          Level var18 = this.level();
                                          Entity entity = (var18 instanceof ServerLevel ? (ServerLevel)var18 : null) != null
                                             ? (var18 instanceof ServerLevel ? (ServerLevel)var18 : null).getEntity(datax.getUUID("BvpBombTarget"))
                                             : null;
                                          if (entity == null
                                             || entity.isAlive()
                                                && !entity.isRemoved()
                                                && (
                                                   (entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null
                                                      ? !(entity instanceof VehicleEntity ? (VehicleEntity)entity : null).isWreck()
                                                      : true
                                                )) {
                                             if (entity != null) {
                                                AABB var26 = entity.getBoundingBox();
                                                if (var26 != null) {
                                                   var25 = var26.getCenter();
                                                   break label150;
                                                }
                                             }

                                             var25 = null;
                                          } else {
                                             datax.remove("BvpBombTarget");
                                             var25 = null;
                                          }
                                       } else {
                                          var25 = null;
                                       }
                                       break label150;
                                    }
                                    break;
                                 case 70794:
                                    if (mode.equals("GPS")) {
                                       var25 = datax.contains("BvpBombGpsX")
                                          ? new Vec3(datax.getDouble("BvpBombGpsX"), datax.getDouble("BvpBombGpsY"), datax.getDouble("BvpBombGpsZ"))
                                          : null;
                                       break label150;
                                    }
                                    break;
                                 case 72205995:
                                    if (mode.equals("LASER")) {
                                       Level var8 = this.level();
                                       ServerLevel var10000 = var8 instanceof ServerLevel ? (ServerLevel)var8 : null;
                                       if ((var8 instanceof ServerLevel ? (ServerLevel)var8 : null) != null) {
                                          ServerLevel server = var10000;
                                          int $i$a$_let_AerialBombEntity$flightTick$target$1 = 0;
                                          if (datax.hasUUID("BvpBombAircraft")) {
                                             AircraftDesignationData var24 = AircraftDesignationData.Companion.get(server);
                                             UUID var10001 = datax.getUUID("BvpBombAircraft");
                                             Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
                                             AircraftDesignationData.Point turn = var24.get(var10001);
                                             var25 = turn != null ? turn.live(server, datax.getLong("BvpLaserPoint")) : null;
                                          } else {
                                             var25 = null;
                                          }
                                       } else {
                                          var25 = null;
                                       }
                                       break label150;
                                    }
                              }
                           }

                           var25 = null;
                        }

                        Vec3 target = var25;
                        if (!Intrinsics.areEqual(datax.getString("BvpBombMode"), "DUMB")) {
                           boolean hadTarget = datax.getBoolean("BvpBombHadTarget");
                           if (target != null != hadTarget) {
                              datax.putBoolean("BvpBombHadTarget", target != null);
                              AircraftMunitionDebug.log((Entity)this, target != null ? "bomb guidance acquired" : "bomb guidance lost");
                           }
                        }

                        if (!guided) {
                           this.setDeltaMovement(velocity);
                        } else {
                           Vec3 start = velocity.add(0.0, this.getGravity(), 0.0);
                           double maxTurn = Math.toRadians(RangesKt.coerceIn(datax.getDouble("BvpBombTurn"), 0.0, 15.0));
                           if (Intrinsics.areEqual(mode, "TV")) {
                              AircraftBombFlight.Glide.Companion var30 = AircraftBombFlight.Glide.Companion;
                              Intrinsics.checkNotNull(datax);
                              AircraftBombFlight.Glide glide = var30.of(datax, AircraftBombFlight.Glide.Companion.getTV_DEFAULT());
                              var25 = this.position();
                              Intrinsics.checkNotNullExpressionValue(var25, "position(...)");
                              Intrinsics.checkNotNull(start);
                              Vec3 desired = AircraftBombFlight.tvGlideDirection(var25, start, target, glide);
                              double turn = AircraftBombFlight.tvMaxTurn(start.length(), this.getGravity(), maxTurn, glide);
                              this.setDeltaMovement(
                                 AircraftBombFlight.limitTvSpeed(AircraftBombFlight.glideStep(start, this.getGravity(), desired, turn, glide), start.length())
                              );
                           } else {
                              AircraftBombFlight.Glide.Companion var27 = AircraftBombFlight.Glide.Companion;
                              Intrinsics.checkNotNull(datax);
                              AircraftBombFlight.Glide glide = AircraftBombFlight.Glide.Companion.of$default(var27, datax, null, 2, null);
                              if (target != null) {
                                 int $i$a$_let_AerialBombEntity$flightTick$desired$1 = 0;
                                 var25 = this.position();
                                 Intrinsics.checkNotNullExpressionValue(var25, "position(...)");
                                 var25 = AircraftBombFlight.guidedDirection(var25, target, glide);
                              } else {
                                 var25 = null;
                              }

                              Vec3 desired = var25;
                              Intrinsics.checkNotNull(start);
                              this.setDeltaMovement(AircraftBombFlight.glideStep(start, this.getGravity(), desired, maxTurn, glide));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.MEDIUM_AERIAL_BOMB.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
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
      return 0.7F;
   }

   @Override
   protected void onHit(@NotNull HitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.getLocation().y)) {
         this.discard();
      } else if (!AircraftBombPenetrator.INSTANCE.isFuzing(this)) {
         if (!this.level().isClientSide
            && result instanceof EntityHitResult
            && AircraftClusterBomb.INSTANCE.configured(this)
            && !AircraftClusterBomb.INSTANCE.isTypedChild(this)) {
            Entity entity = ((EntityHitResult)result).getEntity();
            Entity owner = this.getOwner();
            if (!Intrinsics.areEqual(entity, owner)
               && (owner == null || !Intrinsics.areEqual(entity, owner.getVehicle()))
               && !(entity instanceof AerialBombEntity)) {
               AircraftClusterBomb var10000 = AircraftClusterBomb.INSTANCE;
               Vec3 var10002 = ((EntityHitResult)result).getLocation();
               Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
               if (var10000.release(this, var10002)) {
                  return;
               }
            }
         }

         super.onHit(result);
      }
   }

   @Override
   public boolean endsFlightAt(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return !(entity instanceof AerialBombEntity);
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (!Intrinsics.areEqual(entity, owner) && (owner == null || !Intrinsics.areEqual(entity, owner.getVehicle())) && !(entity instanceof AerialBombEntity)) {
         if (!AircraftClusterBomb.INSTANCE.isTypedChild(this) && !AircraftClusterBomb.INSTANCE.consumeSensorImpact(this)) {
            AircraftClusterBomb var10000 = AircraftClusterBomb.INSTANCE;
            Vec3 var10002 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
            if (!var10000.release(this, var10002)) {
               AircraftMunitionDebug.log((Entity)this, "bomb entity impact");
               super.onHitEntity(result);
               if (this.level() instanceof ServerLevel) {
                  if (this.extraCraterEnabled()) {
                     AABB aabb = new AABB(result.getLocation(), result.getLocation()).inflate(5.0);
                     BlockPos.betweenClosedStream(aabb).forEach(_a0 -> AerialBombEntity.onHitEntity$lambda$7(this, result, (BlockPos)_a0));
                  }

                  Vec3 var5 = result.getLocation();
                  Intrinsics.checkNotNullExpressionValue(var5, "getLocation(...)");
                  this.causeExplode(var5);
                  this.discard();
               }
            }
         } else {
            Vec3 var10001 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            this.detonateTypedChild(var10001);
            this.discard();
         }
      }
   }

   protected void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      Intrinsics.checkNotNullParameter(blockHitResult, "blockHitResult");
      if (!AircraftClusterBomb.INSTANCE.isTypedChild(this) && !AircraftClusterBomb.INSTANCE.consumeSensorImpact(this)) {
         AircraftClusterBomb var10000 = AircraftClusterBomb.INSTANCE;
         Vec3 var10002 = blockHitResult.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
         if (!var10000.release(this, var10002)) {
            if (!AircraftBombPenetrator.INSTANCE.begin(this, blockHitResult)) {
               AircraftMunitionDebug.log((Entity)this, "bomb block impact");
               super.onHitBlock(blockHitResult);
               if (this.level() instanceof ServerLevel) {
                  if (this.extraCraterEnabled()) {
                     AABB aabb = new AABB(blockHitResult.getLocation(), blockHitResult.getLocation()).inflate(5.0);
                     BlockPos.betweenClosedStream(aabb).forEach(_a0 -> AerialBombEntity.onHitBlock$lambda$9(this, blockHitResult, (BlockPos)_a0));
                  }

                  Vec3 var3 = blockHitResult.getLocation();
                  Intrinsics.checkNotNullExpressionValue(var3, "getLocation(...)");
                  this.causeExplode(var3);
                  this.discard();
               }
            }
         }
      } else {
         Vec3 var10001 = blockHitResult.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
         this.detonateTypedChild(var10001);
         this.discard();
      }
   }

   @Override
   public void causeExplode(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      if (FarProjectileSimulation.isBelowBedrock(this.level(), vec3.y) || FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         this.discard();
      } else if (!AircraftClusterBomb.INSTANCE.isTypedChild(this) && !AircraftClusterBomb.INSTANCE.consumeSensorImpact(this)) {
         if (!AircraftClusterBomb.INSTANCE.release(this, vec3)) {
            super.causeExplode(vec3);
         }
      } else {
         this.detonateTypedChild(vec3);
         this.discard();
      }
   }

   @NotNull
   @Override
   public CustomExplosion.Builder buildExplosion(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      return super.buildExplosion(vec3).penetrator(AircraftBombPenetrator.INSTANCE.direction(this));
   }

   private final void detonateTypedChild(Vec3 at) {
      if (!this.getExploded() && this.level() instanceof ServerLevel && TntBlast.active((Entity)this)) {
         this.setExploded(true);
         this.buildExplosion(at).explode();
      }
   }

   private final boolean extraCraterEnabled() {
      return ExplosionConfig.extraBlockEffects() && !TntBlast.active((Entity)this);
   }

   @JvmOverloads
   public final void configure(
      @NotNull String mode, @NotNull UUID aircraft, float gravity, double drag, double turnDegrees, float damage, float radius, @Nullable Vec3 gps
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      configure$default(this, mode, aircraft, gravity, drag, turnDegrees, damage, radius, gps, null, 256, null);
   }

   private static final Unit onHitEntity$lambda$7(AerialBombEntity this$0, EntityHitResult $result, BlockPos it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($result, "$result");
      float hard = this$0.level().getBlockState(it).getBlock().defaultDestroyTime();
      if (hard != -1.0F && new Vec3(it.getX(), it.getY(), it.getZ()).distanceTo($result.getLocation()) < 3.0) {
         this$0.level().destroyBlock(it, true);
      }

      return Unit.INSTANCE;
   }

   private static final void onHitEntity$lambda$8(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit onHitBlock$lambda$9(AerialBombEntity this$0, BlockHitResult $blockHitResult, BlockPos it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($blockHitResult, "$blockHitResult");
      float hard = this$0.level().getBlockState(it).getBlock().defaultDestroyTime();
      if (hard != -1.0F && new Vec3(it.getX(), it.getY(), it.getZ()).distanceTo($blockHitResult.getLocation()) < 3.0) {
         this$0.level().destroyBlock(it, true);
      }

      return Unit.INSTANCE;
   }

   private static final void onHitBlock$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }
}
