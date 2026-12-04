package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftContactFuze;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData;
import com.atsuishio.superbwarfare.api.aircraft.AircraftManualCommand;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProximityIndex;
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance;
import com.atsuishio.superbwarfare.api.projectile.GuidedManeuverPolicy;
import com.atsuishio.superbwarfare.api.projectile.GuidedMissileGuidance;
import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionPhase;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionState;
import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleHudAimRay;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WireGuideMissileEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   @NotNull
   public static final WireGuideMissileEntity.Companion Companion = new WireGuideMissileEntity.Companion(null);
   @Nullable
   private UUID launcherVehicleUUID;
   @Nullable
   private VehicleWeaponGuidanceContext launcherWeaponGuidanceContext;
   @Nullable
   private GuidedPhysicalRocketFlight physicalLaserFlight;
   @Nullable
   private TvPhysicalRocketFlight physicalTvFlight;
   @Nullable
   private GuidedPropulsionState propulsionState;
   private boolean propulsionInitialized;
   private Vec3 inheritedPlatformMotion;
   private boolean guidedPropulsionEnabled;
   @Nullable
   private Boolean latchedTopAttack;
   @Nullable
   private UUID actualGuidanceTargetUUID;
   private Vec3 previousFlightWobble;
   private boolean laserLosBlocked;
   private static final float GLIDE_GRAVITY_PER_TICK = 0.008F;
   @NotNull
   private static final String SIGHT_CHECKED = "SbwSightChecked";
   @NotNull
   private static final ResourceLocation TOP_ATTACK_LOFT_EXT = new ResourceLocation("superbwarfare", "top_attack_loft_v1");
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> TV_FUEL_REMAINING_KG;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> GUIDED_PROPULSION_ENABLED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Byte> GUIDED_PROPULSION_PHASE;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> GUIDED_PROPULSION_SPEED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> GUIDED_PROPULSION_INHERITED_X;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> GUIDED_PROPULSION_INHERITED_Y;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> GUIDED_PROPULSION_INHERITED_Z;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> GUIDED_PROPULSION_TRAIL_ACTIVE;
   public static final double MIN_INTERCEPTION_RADIUS = 0.05;
   public static final double INTERCEPTION_RADIUS_FRACTION = 0.25;
   public static final double MAX_INTERCEPTION_RADIUS = 0.2;

   public WireGuideMissileEntity(@NotNull EntityType<? extends WireGuideMissileEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.inheritedPlatformMotion = Vec3.ZERO;
      super.noCulling = true;
      this.previousFlightWobble = Vec3.ZERO;
   }

   @Nullable
   public final UUID getLauncherVehicleUUID() {
      return this.launcherVehicleUUID;
   }

   public final void setLauncherVehicleUUID(@Nullable UUID var1) {
      this.launcherVehicleUUID = var1;
   }

   @Nullable
   public final VehicleWeaponGuidanceContext launcherGuidanceContext() {
      return this.launcherWeaponGuidanceContext;
   }

   public final boolean hasPhysicalTvFlight() {
      return this.physicalTvFlight != null;
   }

   @Override
   public int farProjectileLifetimeTicks() {
      return RangesKt.coerceIn(this.getLife(), 0, this.farProjectileMaximumLifetimeTicks() - 1) + 1;
   }

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      int authored = this.getLife() + 1;
      if (this.physicalTvFlight == null) {
         return RangesKt.coerceAtMost(Math.max(super.farProjectileMaximumLifetimeTicks(), authored), 40000);
      } else {
         TvPhysicalRocketFlight flight = this.physicalTvFlight;
         double seconds = flight.getConfiguration().getGuided().getFlight().getMotor().getBurnDurationSeconds()
            + flight.getConfiguration().getEjectionTicks() / 20.0
            + 180.0;
         return RangesKt.coerceAtMost(Math.max((int)Math.ceil(seconds * 20.0), authored), 40000);
      }
   }

   public final double tvFuelRemainingKg() {
      return this.level().isClientSide
         ? ((Number)super.entityData.get(TV_FUEL_REMAINING_KG)).floatValue()
         : (this.physicalTvFlight != null ? this.physicalTvFlight.getFuelRemainingKg() : 0.0);
   }

   public final void initializePhysicalTvFlight(@NotNull TvPhysicalRocketFlight.Configuration configuration, @NotNull Vec3 sampledAxis) {
      Intrinsics.checkNotNullParameter(configuration, "configuration");
      Intrinsics.checkNotNullParameter(sampledAxis, "sampledAxis");
      if (this.level().isClientSide || this.physicalTvFlight != null || this.physicalLaserFlight != null || this.hasPhysicalRocketMotor()) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      } else {
         this.disableGuidedPropulsion();
         this.physicalTvFlight = TvPhysicalRocketFlight.Companion.start(configuration, sampledAxis);
         this.publishPhysicalTvPhase();
      }
   }

   private final void publishPhysicalTvPhase() {
      if (this.physicalTvFlight != null) {
         TvPhysicalRocketFlight state = this.physicalTvFlight;
         super.entityData.set(GUIDED_PROPULSION_ENABLED, true);
         super.entityData
            .set(
               GUIDED_PROPULSION_PHASE,
               state.getEjecting()
                  ? GuidedPropulsionPhase.EJECTION.getCode()
                  : (state.getBurning() ? GuidedPropulsionPhase.THRUST.getCode() : GuidedPropulsionPhase.FUEL_OUT.getCode())
            );
         super.entityData.set(GUIDED_PROPULSION_SPEED, (float)this.getDeltaMovement().length());
         super.entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, state.getThrustAppliedLastStep() && state.getBurning());
         super.entityData.set(TV_FUEL_REMAINING_KG, (float)state.getFuelRemainingKg());
      }
   }

   public final void initializePhysicalLaserFlight(@NotNull GuidedPhysicalRocketFlight.Configuration configuration, @NotNull Vec3 sampledAxis) {
      Intrinsics.checkNotNullParameter(configuration, "configuration");
      Intrinsics.checkNotNullParameter(sampledAxis, "sampledAxis");
      if (this.level().isClientSide || this.physicalLaserFlight != null || this.physicalTvFlight != null || this.hasPhysicalRocketMotor()) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      } else if (!this.getPersistentData().hasUUID("BvpLaserAircraft") || this.getPersistentData().contains("BvpCommandMode")) {
         int $i$a$_require_WireGuideMissileEntity$initializePhysicalLaserFlight$1 = 0;
         String var4 = "Physical LASER motor requires the aircraft laser launch path";
         throw new IllegalArgumentException(var4.toString());
      } else {
         this.disableGuidedPropulsion();
         this.physicalLaserFlight = GuidedPhysicalRocketFlight.Companion.start(configuration, sampledAxis);
         this.publishPhysicalLaserPhase();
      }
   }

   private final void publishPhysicalLaserPhase() {
      if (this.physicalLaserFlight != null) {
         GuidedPhysicalRocketFlight state = this.physicalLaserFlight;
         super.entityData.set(GUIDED_PROPULSION_ENABLED, true);
         super.entityData.set(GUIDED_PROPULSION_PHASE, state.getBurning() ? GuidedPropulsionPhase.THRUST.getCode() : GuidedPropulsionPhase.FUEL_OUT.getCode());
         super.entityData.set(GUIDED_PROPULSION_SPEED, (float)this.getDeltaMovement().length());
         super.entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, state.getBurning());
      }
   }

   private final boolean usesLatchedTopAttack() {
      boolean var10000;
      if (this.latchedTopAttack != null) {
         var10000 = this.latchedTopAttack;
      } else {
         boolean var1 = GuidedMissileGuidance.GuidedTargetMode.Companion.fromProfile(ProjectileProfiles.resolve((Entity)this))
            == GuidedMissileGuidance.GuidedTargetMode.TOP_ATTACK;
         int $i$a$_also_WireGuideMissileEntity$usesLatchedTopAttack$1 = 0;
         this.latchedTopAttack = var1;
         var10000 = var1;
      }

      return var10000;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      super.entityData.define(TV_FUEL_REMAINING_KG, 0.0F);
      super.entityData.define(GUIDED_PROPULSION_ENABLED, false);
      super.entityData.define(GUIDED_PROPULSION_PHASE, GuidedPropulsionPhase.FUEL_OUT.getCode());
      super.entityData.define(GUIDED_PROPULSION_SPEED, 0.0F);
      super.entityData.define(GUIDED_PROPULSION_INHERITED_X, 0.0F);
      super.entityData.define(GUIDED_PROPULSION_INHERITED_Y, 0.0F);
      super.entityData.define(GUIDED_PROPULSION_INHERITED_Z, 0.0F);
      super.entityData.define(GUIDED_PROPULSION_TRAIL_ACTIVE, false);
   }

   public final boolean hasGuidedPropulsion() {
      return this.physicalTvFlight != null
         || this.physicalLaserFlight != null
         || this.guidedPropulsionEnabled
         || (Boolean)super.entityData.get(GUIDED_PROPULSION_ENABLED);
   }

   @NotNull
   public final GuidedPropulsionPhase guidedPropulsionPhase() {
      GuidedPropulsionPhase.Companion var10000 = GuidedPropulsionPhase.Companion;
      Object var10001 = super.entityData.get(GUIDED_PROPULSION_PHASE);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.fromCode(((Number)var10001).byteValue());
   }

   public final boolean isGuidedPropulsionThrusting() {
      return this.hasGuidedPropulsion() && this.guidedPropulsionPhase() == GuidedPropulsionPhase.THRUST;
   }

   public final boolean suppressesGuidedPropulsionTrail() {
      return this.hasGuidedPropulsion()
         && (
            this.guidedPropulsionPhase() == GuidedPropulsionPhase.EJECTION
               || this.isGuidedPropulsionThrusting() && !(Boolean)super.entityData.get(GUIDED_PROPULSION_TRAIL_ACTIVE)
         );
   }

   public final double guidedPropulsionSpeed() {
      if (this.physicalLaserFlight == null && this.physicalTvFlight == null) {
         double syncSpeed = ((Number)super.entityData.get(GUIDED_PROPULSION_SPEED)).floatValue();
         return this.level().isClientSide && !Double.isInfinite(syncSpeed) && !Double.isNaN(syncSpeed) && syncSpeed > 0.0
            ? syncSpeed
            : (this.propulsionState != null ? this.propulsionState.getSpeed() : 0.0);
      } else {
         return this.getDeltaMovement().length();
      }
   }

   public final boolean initializeGuidedPropulsion(@NotNull GuidedPropulsionProfile profile, @NotNull Vec3 initialRelativeMotion, @NotNull Vec3 inheritedMotion) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(initialRelativeMotion, "initialRelativeMotion");
      Intrinsics.checkNotNullParameter(inheritedMotion, "inheritedMotion");
      if (profile.isValid() && Companion.finite(initialRelativeMotion) && Companion.finite(inheritedMotion)) {
         this.propulsionInitialized = true;
         this.propulsionState = GuidedPropulsionState.Companion.launch(profile);
         this.inheritedPlatformMotion = Vec3.ZERO;
         this.guidedPropulsionEnabled = true;
         super.entityData.set(GUIDED_PROPULSION_ENABLED, true);
         if (this.propulsionState == null) {
            String var12 = "Required value was null.";
            throw new IllegalArgumentException(var12.toString());
         } else {
            Vec3 var13;
            label64: {
               super.entityData.set(GUIDED_PROPULSION_PHASE, this.propulsionState.getPhase().getCode());
               int $i$a$_takeIf_WireGuideMissileEntity$initializeGuidedPropulsion$direction$1 = 0;
               var13 = initialRelativeMotion.lengthSqr() > 1.0E-12 ? initialRelativeMotion : null;
               if (var13 != null) {
                  var13 = var13.normalize();
                  if (var13 != null) {
                     break label64;
                  }
               }

               Vec3 var9 = this.getLookAngle();
               int $i$a$_takeIf_WireGuideMissileEntity$initializeGuidedPropulsion$direction$2 = 0;
               WireGuideMissileEntity.Companion var14 = Companion;
               Intrinsics.checkNotNull(var9);
               boolean var15 = var14.finite(var9) && var9.lengthSqr() > 1.0E-12;
               var13 = (var15 ? var9 : null) != null ? (var15 ? var9 : null).normalize() : null;
               if (var13 == null) {
                  var13 = new Vec3(0.0, 0.0, 1.0);
               }
            }

            Vec3 direction = var13;
            Vec3 initialVelocity = direction.scale(profile.launchSpeed()).add(inheritedMotion);
            this.setDeltaMovement(initialVelocity);
            super.entityData.set(GUIDED_PROPULSION_SPEED, (float)initialVelocity.length());
            super.entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, false);
            super.entityData.set(GUIDED_PROPULSION_INHERITED_X, 0.0F);
            super.entityData.set(GUIDED_PROPULSION_INHERITED_Y, 0.0F);
            super.entityData.set(GUIDED_PROPULSION_INHERITED_Z, 0.0F);
            return true;
         }
      } else {
         this.disableGuidedPropulsion();
         return false;
      }
   }

   private final void disableGuidedPropulsion() {
      this.propulsionInitialized = true;
      this.propulsionState = null;
      this.inheritedPlatformMotion = Vec3.ZERO;
      this.guidedPropulsionEnabled = false;
      super.entityData.set(GUIDED_PROPULSION_ENABLED, false);
      super.entityData.set(GUIDED_PROPULSION_PHASE, GuidedPropulsionPhase.FUEL_OUT.getCode());
      super.entityData.set(GUIDED_PROPULSION_SPEED, 0.0F);
      super.entityData.set(GUIDED_PROPULSION_INHERITED_X, 0.0F);
      super.entityData.set(GUIDED_PROPULSION_INHERITED_Y, 0.0F);
      super.entityData.set(GUIDED_PROPULSION_INHERITED_Z, 0.0F);
      super.entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, false);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.MEDIUM_ANTI_GROUND_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Nullable
   public final UUID getActualGuidanceTargetUUID() {
      return this.actualGuidanceTargetUUID;
   }

   @Override
   public void tick() {
      Object var130 = null;
      double var134 = 0.0;
      GuidedPhysicalRocketFlight physical;
      TvPhysicalRocketFlight tvPhysical;
      GuidedManeuverPolicy var127;
      label590: {
         this.actualGuidanceTargetUUID = null;
         physical = this.physicalLaserFlight;
         tvPhysical = this.physicalTvFlight;
         if (tvPhysical != null) {
            TvPhysicalRocketFlight.Configuration var10000 = tvPhysical.getConfiguration();
            if (var10000 != null) {
               GuidedPhysicalRocketFlight.Configuration var126 = var10000.getGuided();
               if (var126 != null) {
                  var127 = var126.getManeuver();
                  if (var127 != null) {
                     break label590;
                  }
               }
            }
         }

         if (physical != null) {
            GuidedPhysicalRocketFlight.Configuration var128 = physical.getConfiguration();
            if (var128 != null) {
               var127 = var128.getManeuver();
               break label590;
            }
         }

         var127 = null;
      }

      label576: {
         if (var127 != null) {
            var127 = var127.oneToOneScale();
            if (var127 != null) {
               break label576;
            }
         }

         var127 = GuidedManeuverPolicy.Companion.from(ProjectileProfiles.resolve((Entity)this));
      }

      GuidedManeuverPolicy maneuver;
      label571: {
         maneuver = var127;
         if (this.propulsionState != null) {
            var130 = this.propulsionState.getProfile();
            if (var130 != null) {
               break label571;
            }
         }

         var130 = ProjectileProfiles.guidedPropulsion((Entity)this);
         if (var130 == null) {
            var130 = GuidedPropulsionProfile.DEFAULT;
         }
      }

      GuidedPropulsionProfile guided;
      label591: {
         guided = var130;
         if (tvPhysical != null) {
            TvPhysicalRocketFlight.Configuration var131 = tvPhysical.getConfiguration();
            if (var131 != null) {
               GuidedPhysicalRocketFlight.Configuration var132 = var131.getGuided();
               if (var132 != null) {
                  var134 = var132.getTurnDegreesPerSecond();
                  break label591;
               }
            }
         }

         if (physical != null) {
            GuidedPhysicalRocketFlight.Configuration var133 = physical.getConfiguration();
            if (var133 != null) {
               var134 = var133.getTurnDegreesPerSecond();
               break label591;
            }
         }

         var134 = guided.getMaxTurnRateDegreesPerSecond();
      }

      double turnRate = var134;
      if (!this.level().isClientSide && !this.propulsionInitialized && physical == null && tvPhysical == null) {
         Vec3 var10002 = this.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
         Vec3 var10003 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.initializeGuidedPropulsion(guided, var10002, var10003);
      }

      GuidedPropulsionPhase movementPhase = this.guidedPropulsionPhase();
      super.tick();
      if (!this.isRemoved()) {
         WireGuideMissileEntity.Companion var135 = Companion;
         Vec3 var10001 = this.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
         if (!var135.finite(var10001)) {
            this.discard();
         } else {
            boolean laserPointMode = this.getPersistentData().hasUUID("BvpLaserAircraft");
            boolean tvMode = Intrinsics.areEqual(this.getPersistentData().getString("BvpCommandMode"), "TV");
            boolean topAttackMode = !laserPointMode && this.usesLatchedTopAttack();
            if (!this.level().isClientSide && super.tickCount > 1 && (tvMode || laserPointMode || topAttackMode || this.launcherVehicleUUID != null)) {
               Projectile var136 = (Projectile)this;
               var10001 = new Vec3(super.xo, super.yo, super.zo);
               Vec3 var189 = this.position();
               Intrinsics.checkNotNullExpressionValue(var189, "position(...)");
               EntityHitResult guidedInheritedMotion = AircraftContactFuze.strike(
                  var136, var10001, var189, 0.5 * Math.max((double)this.getBbWidth(), (double)this.getBbHeight()), _a0 -> WireGuideMissileEntity.tick$lambda$4(this, _a0)
               );
               if (guidedInheritedMotion != null) {
                  int $i$a$_let_WireGuideMissileEntity$tick$2 = 0;
                  this.impactFromCarrier(guidedInheritedMotion);
                  if (this.isRemoved()) {
                     return;
                  }
               } else {
                  Object var137 = null;
               }
            }

            Object guidedInheritedMotion = null;
            guidedInheritedMotion = this.effectiveInheritedMotion();
            if (!this.level().isClientSide) {
               GuidedMissileGuidance var176 = GuidedMissileGuidance.INSTANCE;
               Vec3 var190 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var190, "getDeltaMovement(...)");
               Vec3 var10004 = this.previousFlightWobble;
               Intrinsics.checkNotNullExpressionValue(this.previousFlightWobble, "previousFlightWobble");
               this.setDeltaMovement(var176.removeSpinPerturbation(var190, (Vec3)guidedInheritedMotion, var10004));
               this.previousFlightWobble = Vec3.ZERO;
               if (physical != null) {
                  int $i$a$_let_WireGuideMissileEntity$tick$3 = 0;
                  var190 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var190, "getDeltaMovement(...)");
                  this.setDeltaMovement(physical.advance(var190));
                  this.publishPhysicalLaserPhase();
               } else {
                  Object var138 = null;
               }

               if (tvPhysical != null) {
                  int $i$a$_let_WireGuideMissileEntity$tick$4 = 0;
                  var190 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var190, "getDeltaMovement(...)");
                  this.setDeltaMovement(tvPhysical.advance(var190));
                  this.publishPhysicalTvPhase();
               } else {
                  Object var139 = null;
               }

               if (this.propulsionState != null) {
                  GuidedPropulsionState state = this.propulsionState;
                  int $i$a$_let_WireGuideMissileEntity$tick$5 = 0;
                  double relativeSpeed = this.getDeltaMovement().subtract((Vec3)guidedInheritedMotion).length();
                  if (Double.isInfinite(relativeSpeed) || Double.isNaN(relativeSpeed)) {
                     this.discard();
                     return;
                  }

                  Double powered = state.completeMovement(relativeSpeed);
                  if (powered != null) {
                     double p0 = powered.doubleValue();
                     int $i$a$_let_WireGuideMissileEntity$tick$5$1 = 0;
                     this.applyGuidedPropulsionMagnitude(p0);
                  } else {
                     Object var140 = null;
                  }

                  super.entityData.set(GUIDED_PROPULSION_PHASE, state.getPhase().getCode());
                  super.entityData.set(GUIDED_PROPULSION_SPEED, (float)state.getSpeed());
                  super.entityData
                     .set(GUIDED_PROPULSION_TRAIL_ACTIVE, movementPhase == GuidedPropulsionPhase.THRUST && state.getPhase() == GuidedPropulsionPhase.THRUST);
               } else {
                  Object var141 = null;
               }

               guidedInheritedMotion = this.effectiveInheritedMotion();
            } else if (physical == null && tvPhysical == null && this.isGuidedPropulsionThrusting()) {
               this.applyGuidedPropulsionMagnitude(this.guidedPropulsionSpeed());
            }

            this.mediumTrail();
            Entity owner = this.getOwner();
            Entity vehicle = owner != null ? owner.getVehicle() : null;
            if (!this.level().isClientSide
               && this.hasGuidedPropulsion()
               && movementPhase != GuidedPropulsionPhase.EJECTION
               && super.tickCount > 0
               && (physical != null ? laserPointMode : laserPointMode || tvMode || topAttackMode || owner != null && vehicle instanceof VehicleEntity)) {
               boolean acceptedPhysicalGuidance = false;
               Object toVec = null;
               toVec = this.getDeltaMovement().subtract((Vec3)guidedInheritedMotion);
               double relativeSpeedx = toVec.length();
               Vec3 var146;
               if (topAttackMode) {
                  Entity var143;
                  if (!Intrinsics.areEqual(this.getTargetUUID(), "none")) {
                     Level var142 = this.level();
                     Intrinsics.checkNotNullExpressionValue(var142, "level(...)");
                     var143 = EntityFindUtil.findEntity(var142, this.getTargetUUID());
                  } else {
                     var143 = null;
                  }

                  Entity tracked = var143;
                  if (tracked != null && tracked.isAlive()) {
                     Vec3 var79 = tracked.getBoundingBox().getCenter();
                     WireGuideMissileEntity.Companion saclosAirLead = Companion;
                     int $i$a$_takeIf_WireGuideMissileEntity$tick$topAttackTarget$1 = 0;
                     Vec3 var144 = saclosAirLead.finite(var79) ? var79 : null;
                     if (var144 != null) {
                        Vec3 it = var144;
                        int $i$a$_let_WireGuideMissileEntity$tick$topAttackTarget$2 = 0;
                        this.targetPos = it;
                     } else {
                        Object var145 = null;
                     }
                  }

                  if (this.targetPos != null) {
                     Vec3 var80 = this.targetPos;
                     WireGuideMissileEntity.Companion var85 = Companion;
                     int $i$a$_takeIf_WireGuideMissileEntity$tick$topAttackTarget$3 = 0;
                     var146 = var85.finite(var80) ? var80 : null;
                  } else {
                     var146 = null;
                  }
               } else {
                  var146 = null;
               }

               Vec3 topAttackTarget = var146;
               if (tvMode) {
                  Vec3 var173 = AircraftTvGuidance.steeringDirection((Entity)this);
                  if (var173 != null) {
                     Vec3 it = var173;
                     int $i$a$_let_WireGuideMissileEntity$tick$6 = 0;
                     toVec = it;
                     acceptedPhysicalGuidance = true;
                     this.actualGuidanceTargetUUID = AircraftTvGuidance.INSTANCE.trackedVehicle((Entity)this);
                  } else {
                     Object var174 = null;
                  }
               } else if (Intrinsics.areEqual(this.getPersistentData().getString("BvpCommandMode"), "MCLOS")) {
                  VehicleWeaponGuidanceContext context = this.launcherWeaponGuidanceContext;
                  if (vehicle instanceof VehicleEntity
                     && owner instanceof ServerPlayer
                     && Intrinsics.areEqual(this.launcherVehicleUUID, ((VehicleEntity)vehicle).getUUID())
                     && Intrinsics.areEqual(context != null ? context.getLauncherControllerUUID() : null, ((ServerPlayer)owner).getUUID())
                     && ((VehicleEntity)vehicle).getSeatIndex(owner) == context.getSeatIndex()
                     && Intrinsics.areEqual(((VehicleEntity)vehicle).getGunName(context.getSeatIndex(), context.getWeaponIndex()), context.getWeaponName())) {
                     Vec3 up = new Vec3(
                        this.getPersistentData().getDouble("BvpCommandUpX"),
                        this.getPersistentData().getDouble("BvpCommandUpY"),
                        this.getPersistentData().getDouble("BvpCommandUpZ")
                     );
                     AircraftManualCommand var172 = AircraftManualCommand.INSTANCE;
                     VehicleEntity var184 = (VehicleEntity)vehicle;
                     ServerPlayer var197 = (ServerPlayer)owner;
                     Intrinsics.checkNotNullExpressionValue(toVec, "element");
                     toVec = var172.direction(var184, var197, (Vec3)toVec, up, guided.getMaxTurnRateDegreesPerSecond());
                  }
               } else if (laserPointMode) {
                  AircraftArmamentManager.LaserDesignation designation = AircraftArmamentManager.laserDesignation((Entity)this);
                  Vec3 point = designation != null ? designation.getPoint() : null;
                  Level var87 = this.level();
                  ServerLevel serverLevel = var87 instanceof ServerLevel ? (ServerLevel)var87 : null;
                  if (point != null && serverLevel != null && super.tickCount % 10 == 0) {
                     VehicleEntity designator = designation.getDesignator();
                     WireGuideMissileEntity var161 = this;
                     boolean var179;
                     if (designator == null) {
                        var179 = false;
                     } else {
                        boolean var162 = false;
                        Vec3 origin = designator.getBoundingBox().getCenter();
                        LoadedProjectileFlight var100 = LoadedProjectileFlight.INSTANCE;
                        Intrinsics.checkNotNull(origin);
                        Vec3 var105 = origin;
                        int $i$f$crossesGap = 0;
                        int $i$f$visitColumns = 0;
                        int x$iv$iv = LoadedProjectileFlight.access$column(var100, origin.x);
                        int z$iv$iv = LoadedProjectileFlight.access$column(var100, origin.z);
                        int lastX$iv$iv = LoadedProjectileFlight.access$column(var100, point.x);
                        int lastZ$iv$iv = LoadedProjectileFlight.access$column(var100, point.z);
                        int stepX$iv$iv = Intrinsics.compare(lastX$iv$iv, x$iv$iv);
                        int stepZ$iv$iv = Intrinsics.compare(lastZ$iv$iv, z$iv$iv);
                        double dx$iv$iv = Math.abs(point.x - origin.x);
                        double dz$iv$iv = Math.abs(point.z - origin.z);

                        while (true) {
                           int $i$a$_visitColumns_LoadedProjectileFlight$crossesGap$1$iv = 0;
                           int $i$a$_crossesGap_WireGuideMissileEntity$tick$7 = 0;
                           if (!ProjectileCollisionQueries.isLoaded(serverLevel, x$iv$iv, z$iv$iv)) {
                              var162 = true;
                              break;
                           }

                           if (x$iv$iv == lastX$iv$iv && z$iv$iv == lastZ$iv$iv) {
                              var162 = false;
                              break;
                           }

                           if (x$iv$iv == lastX$iv$iv) {
                              z$iv$iv += stepZ$iv$iv;
                           } else if (z$iv$iv == lastZ$iv$iv) {
                              x$iv$iv += stepX$iv$iv;
                           } else {
                              double boundaryX$iv$iv = ((double)x$iv$iv + (stepX$iv$iv > 0 ? 1 : 0)) * 16.0;
                              double boundaryZ$iv$iv = ((double)z$iv$iv + (stepZ$iv$iv > 0 ? 1 : 0)) * 16.0;
                              double alongX$iv$iv = Math.abs(boundaryX$iv$iv - var105.x) * dz$iv$iv;
                              double alongZ$iv$iv = Math.abs(boundaryZ$iv$iv - var105.z) * dx$iv$iv;
                              if (alongX$iv$iv <= alongZ$iv$iv) {
                                 x$iv$iv += stepX$iv$iv;
                              }

                              if (alongZ$iv$iv <= alongX$iv$iv) {
                                 z$iv$iv += stepZ$iv$iv;
                              }
                           }
                        }

                        boolean var54 = var162;
                        var161 = this;
                        if (!var54) {
                           BlockHitResult clip = serverLevel.clip(new ClipContext(origin, point, Block.COLLIDER, Fluid.NONE, designator));
                           var179 = clip.getType() == Type.BLOCK && clip.getLocation().distanceToSqr(point) > 4.0;
                        } else {
                           var179 = false;
                        }
                     }

                     var161.laserLosBlocked = var179;
                  }

                  Vec3 activePoint = this.laserLosBlocked ? null : point;
                  VehicleEntity paintedTarget = designation != null ? designation.getPaintedTarget() : null;
                  Vec3 var163;
                  if (activePoint != null && paintedTarget != null) {
                     WireGuideMissileEntity.Companion var164 = Companion;
                     var10001 = this.position();
                     Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                     Vec3 var194 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var194, "getDeltaMovement(...)");
                     var163 = var164.leadInterceptPoint$superbwarfare(var10001, var194, activePoint, Companion.entityVelocity(paintedTarget), relativeSpeedx);
                  } else {
                     var163 = activePoint;
                  }

                  Vec3 aimedPoint = var163;
                  GuidedMissileGuidance.TopAttackLoftSpec loftSpec = GuidedMissileGuidance.TopAttackLoftSpec.Companion
                     .fromProfile(ProjectileProfiles.resolve((Entity)this));
                  Vec3 var165;
                  if (aimedPoint != null && loftSpec != null && loftSpec.getEnabled()) {
                     Vec3 var166 = this.position();
                     Intrinsics.checkNotNullExpressionValue(var166, "position(...)");
                     double loft = GuidedMissileGuidance.topAttackLoftBlocks(var166, aimedPoint, loftSpec);
                     var165 = aimedPoint.add(0.0, loft, 0.0);
                  } else {
                     var165 = aimedPoint;
                  }

                  Vec3 loftAimPoint = var165;
                  double seekerCone = maneuver != null ? maneuver.getSeekerConeDegrees() : 45.0;
                  Vec3 var168;
                  if (loftAimPoint != null && aimedPoint != null && loftAimPoint != aimedPoint) {
                     GuidedMissileGuidance var169 = GuidedMissileGuidance.INSTANCE;
                     var10001 = this.position();
                     Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                     Vec3 var196 = this.getLookAngle();
                     Intrinsics.checkNotNullExpressionValue(var196, "getLookAngle(...)");
                     if (var169.laserSeekerDirection(var10001, var196, aimedPoint, relativeSpeedx, (Vec3)guidedInheritedMotion, seekerCone) != null) {
                        GuidedMissileGuidance var170 = GuidedMissileGuidance.INSTANCE;
                        var10001 = this.position();
                        Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                        var168 = var170.laserInterceptDirection(var10001, loftAimPoint, relativeSpeedx, (Vec3)guidedInheritedMotion);
                     } else {
                        var168 = null;
                     }
                  } else {
                     GuidedMissileGuidance var167 = GuidedMissileGuidance.INSTANCE;
                     var10001 = this.position();
                     Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                     Vec3 var195 = this.getLookAngle();
                     Intrinsics.checkNotNullExpressionValue(var195, "getLookAngle(...)");
                     var168 = var167.laserSeekerDirection(var10001, var195, aimedPoint, relativeSpeedx, (Vec3)guidedInheritedMotion, seekerCone);
                  }

                  Vec3 desired = var168;
                  if (desired != null) {
                     toVec = desired;
                     acceptedPhysicalGuidance = true;
                     if (paintedTarget != null) {
                        this.actualGuidanceTargetUUID = paintedTarget.getUUID();
                     } else if (activePoint != null) {
                        List var116 = this.level()
                           .getEntitiesOfClass(VehicleEntity.class, new AABB(activePoint, activePoint).inflate(0.001), _a0 -> WireGuideMissileEntity.tick$lambda$14(activePoint, (VehicleEntity)_a0));
                        Intrinsics.checkNotNullExpressionValue(var116, "getEntitiesOfClass(...)");
                        Iterable var117 = var116;
                        int $i$f$minByOrNull = 0;
                        Iterator iterator$iv = var117.iterator();
                        Object var171;
                        if (!iterator$iv.hasNext()) {
                           var171 = null;
                        } else {
                           Object minElem$iv = iterator$iv.next();
                           if (!iterator$iv.hasNext()) {
                              var171 = minElem$iv;
                           } else {
                              VehicleEntity it = (VehicleEntity)minElem$iv;
                              int $i$a$_minByOrNull_WireGuideMissileEntity$tick$9 = 0;
                              int minValue$iv = it.getId();

                              do {
                                 Object e$iv = iterator$iv.next();
                                 VehicleEntity itx = (VehicleEntity)e$iv;
                                 int $i$a$_minByOrNull_WireGuideMissileEntity$tick$9x = 0;
                                 int v$iv = itx.getId();
                                 if (minValue$iv > v$iv) {
                                    minElem$iv = e$iv;
                                    minValue$iv = v$iv;
                                 }
                              } while (iterator$iv.hasNext());

                              var171 = minElem$iv;
                           }
                        }

                        VehicleEntity var115 = (VehicleEntity)var171;
                        this.actualGuidanceTargetUUID = var115 != null ? var115.getUUID() : null;
                     }
                  }
               } else if (topAttackTarget != null) {
                  ResolvedProjectileProfile resolvedProfile = ProjectileProfiles.resolve((Entity)this);
                  GuidedMissileGuidance.TopAttackLoftSpec var157 = GuidedMissileGuidance.TopAttackLoftSpec.Companion.fromProfile(resolvedProfile);
                  if (var157 == null) {
                     throw new IllegalStateException(
                        "[SBW Top Attack] "
                           + (resolvedProfile != null ? resolvedProfile.getId() : null)
                           + ": TOP_ATTACK requires superbwarfare:top_attack_loft_v1"
                     );
                  }

                  GuidedMissileGuidance.TopAttackLoftSpec loftSpecx = var157;
                  GuidedMissileGuidance var158 = GuidedMissileGuidance.INSTANCE;
                  var10001 = this.position();
                  Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                  Vec3 var159 = var158.topAttackDirection(var10001, topAttackTarget, loftSpecx);
                  if (var159 != null) {
                     Vec3 it = var159;
                     int $i$a$_let_WireGuideMissileEntity$tick$10 = 0;
                     toVec = it;
                     if (!this.lost && !this.lostTarget && !this.distracted) {
                        WireGuideMissileEntity var104 = this;

                        WireGuideMissileEntity $this$tick_u24lambda_u2418_u24lambda_u2417;
                        try {
                           $this$tick_u24lambda_u2418_u24lambda_u2417 = var104;
                           int $i$a$_runCatching_WireGuideMissileEntity$tick$10$1 = 0;
                           $this$tick_u24lambda_u2418_u24lambda_u2417 = (WireGuideMissileEntity)((Object)(UUID.fromString($this$tick_u24lambda_u2418_u24lambda_u2417.getTargetUUID())));
                        } catch (Throwable var55) {
                           $this$tick_u24lambda_u2418_u24lambda_u2417 = (WireGuideMissileEntity)((Object)(ResultKt.createFailure(var55)));
                        }

                        this.actualGuidanceTargetUUID = (UUID)(
                           (($this$tick_u24lambda_u2418_u24lambda_u2417) instanceof kotlin.Result.Failure) ? null : $this$tick_u24lambda_u2418_u24lambda_u2417
                        );
                     }
                  } else {
                     Object var160 = null;
                  }
               } else if (vehicle instanceof VehicleEntity && Intrinsics.areEqual(this.launcherVehicleUUID, ((VehicleEntity)vehicle).getUUID())) {
                  if (!this.getPersistentData().getBoolean("SbwSightChecked")) {
                     boolean var148 = false;
                     label480: {
                        this.getPersistentData().putBoolean("SbwSightChecked", true);
                        Level var73 = this.level();
                        ServerLevel serverLevelx = var73 instanceof ServerLevel ? (ServerLevel)var73 : null;
                        if (serverLevelx != null) {
                           AircraftDesignationData var147 = AircraftDesignationData.Companion.get(serverLevelx);
                           UUID var177 = ((VehicleEntity)vehicle).getUUID();
                           Intrinsics.checkNotNullExpressionValue(var177, "getUUID(...)");
                           if (var147.get(var177) != null) {
                              var148 = true;
                              break label480;
                           }
                        }

                        var148 = false;
                     }

                     boolean hasDesignation = var148;
                     if (owner instanceof ServerPlayer
                           && AircraftArmamentManager.sightActive((VehicleEntity)vehicle, ((VehicleEntity)vehicle).getSeatIndex(owner))
                        || hasDesignation) {
                        CompoundTag var149 = this.getPersistentData();
                        Intrinsics.checkNotNullExpressionValue(var149, "getPersistentData(...)");
                        AircraftArmamentManager.tagDesignatedGuidance(var149, (VehicleEntity)vehicle);
                     }
                  }

                  Vec3 designated = AircraftArmamentManager.designatedTarget((Entity)this);
                  VehicleWeaponGuidanceContext launchContext = this.launcherWeaponGuidanceContext;
                  VehicleHudAimRay var151;
                  if (launchContext != null) {
                     LivingEntity var150 = owner instanceof LivingEntity ? (LivingEntity)owner : null;
                     if ((owner instanceof LivingEntity ? (LivingEntity)owner : null) != null) {
                        LivingEntity it = var150;
                        int $i$a$_let_WireGuideMissileEntity$tick$guidanceRay$1 = 0;
                        var151 = ((VehicleEntity)vehicle).resolveLaunchedWeaponGuidanceRay(it, launchContext);
                     } else {
                        var151 = null;
                     }
                  } else {
                     var151 = null;
                  }

                  VehicleHudAimRay guidanceRay = var151;
                  Pair var152;
                  if (designated == null && guidanceRay != null) {
                     Level var98 = this.level();
                     ServerLevel var153 = var98 instanceof ServerLevel ? (ServerLevel)var98 : null;
                     if ((var98 instanceof ServerLevel ? (ServerLevel)var98 : null) != null) {
                        ServerLevel serverLevelx = var153;
                        int $i$a$_let_WireGuideMissileEntity$tick$saclosAirLead$1 = 0;
                        WireGuideMissileEntity.Companion var154 = Companion;
                        VehicleEntity var193 = (VehicleEntity)vehicle;
                        Vec3 var201 = this.position();
                        Intrinsics.checkNotNullExpressionValue(var201, "position(...)");
                        Vec3 var202 = this.getDeltaMovement();
                        Intrinsics.checkNotNullExpressionValue(var202, "getDeltaMovement(...)");
                        var152 = var154.saclosAirLeadDirection(
                           serverLevelx, var193, var201, var202, guidanceRay.getOrigin(), guidanceRay.getDirection(), relativeSpeedx
                        );
                     } else {
                        var152 = null;
                     }
                  } else {
                     var152 = null;
                  }

                  Pair saclosAirLead = var152;
                  if (saclosAirLead != null) {
                     toVec = saclosAirLead.getFirst();
                     this.actualGuidanceTargetUUID = (UUID)saclosAirLead.getSecond();
                  } else {
                     Vec3 var155 = this.position();
                     Intrinsics.checkNotNullExpressionValue(var155, "position(...)");
                     Vec3 var92 = GuidedMissileGuidance.designatedOrRay(
                        var155,
                        designated,
                        guidanceRay != null ? guidanceRay.getOrigin() : null,
                        guidanceRay != null ? guidanceRay.getDirection() : null,
                        relativeSpeedx,
                        guided.getGuidanceLookAheadTicks()
                     );
                     if (var92 != null) {
                        int $i$a$_let_WireGuideMissileEntity$tick$11 = 0;
                        toVec = var92;
                     } else {
                        Object var156 = null;
                     }
                  }
               }

               if (tvPhysical != null) {
                  if (acceptedPhysicalGuidance) {
                     Vec3 var198 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var198, "getDeltaMovement(...)");
                     Intrinsics.checkNotNullExpressionValue(toVec, "element");
                     var10001 = tvPhysical.steer(var198, (Vec3)toVec);
                  } else {
                     var10001 = this.getDeltaMovement();
                  }
               } else if (physical != null) {
                  if (acceptedPhysicalGuidance) {
                     Vec3 var199 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var199, "getDeltaMovement(...)");
                     Intrinsics.checkNotNullExpressionValue(toVec, "element");
                     var10001 = physical.steer(var199, (Vec3)toVec);
                  } else {
                     var10001 = this.getDeltaMovement();
                  }
               } else if (maneuver == null) {
                  var10001 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
                  Intrinsics.checkNotNullExpressionValue(toVec, "element");
                  var10001 = GuidedMissileGuidance.steer(var10001, (Vec3)guidedInheritedMotion, (Vec3)toVec, turnRate);
               } else {
                  GuidedMissileGuidance var187 = GuidedMissileGuidance.INSTANCE;
                  Vec3 var200 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var200, "getDeltaMovement(...)");
                  Intrinsics.checkNotNullExpressionValue(toVec, "element");
                  var10001 = var187.steerManeuver(var200, (Vec3)guidedInheritedMotion, (Vec3)toVec, turnRate, maneuver);
               }

               this.setDeltaMovement(var10001);
               Vec3 relative = this.getDeltaMovement().subtract((Vec3)guidedInheritedMotion);
               if (relative.lengthSqr() > 1.0E-12) {
                  this.setYRot((float)Math.toDegrees(Math.atan2(-relative.x, relative.z)));
                  this.setXRot((float)Math.toDegrees(Math.atan2(-relative.y, relative.horizontalDistance())));
               }
            }

            if (!this.level().isClientSide && this.hasGuidedPropulsion() && movementPhase != GuidedPropulsionPhase.EJECTION && maneuver == null) {
               Vec3 clean = this.getDeltaMovement();
               GuidedMissileGuidance var188 = GuidedMissileGuidance.INSTANCE;
               Intrinsics.checkNotNull(clean);
               this.setDeltaMovement(var188.spinPerturbation(clean, (Vec3)guidedInheritedMotion, super.tickCount, guided.getMaxSpeed()));
               this.previousFlightWobble = this.getDeltaMovement().subtract(clean);
               Vec3 relative = this.getDeltaMovement().subtract((Vec3)guidedInheritedMotion);
               this.setYRot((float)Math.toDegrees(Math.atan2(-relative.x, relative.z)));
               this.setXRot((float)Math.toDegrees(Math.atan2(-relative.y, relative.horizontalDistance())));
            }

            this.commitTickSynchronization();
         }
      }
   }

   @Override
   protected boolean deferTickSynchronization() {
      return true;
   }

   private final boolean gliding() {
      if (this.guidedPropulsionPhase() == GuidedPropulsionPhase.FUEL_OUT && this.hasGuidedPropulsion()) {
         GuidedPropulsionProfile var10000;
         label40: {
            if (this.propulsionState != null) {
               var10000 = this.propulsionState.getProfile();
               if (var10000 != null) {
                  break label40;
               }
            }

            var10000 = ProjectileProfiles.guidedPropulsion((Entity)this);
         }

         if ((var10000 != null ? var10000.getHasGlide() : false)
            || (this.propulsionState != null ? this.propulsionState.getBurnMode() : null) == GuidedPropulsionState.BurnMode.FIXED) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isNoGravity() {
      return this.physicalTvFlight == null
         && this.physicalLaserFlight == null
         && this.guidedPropulsionPhase() != GuidedPropulsionPhase.EJECTION
         && !this.gliding();
   }

   @Override
   public float getGravity() {
      float var10000;
      if (this.physicalTvFlight != null) {
         var10000 = 0.008005141F;
      } else if (this.physicalLaserFlight != null) {
         var10000 = this.getGravityValue();
      } else if (this.gliding()) {
         var10000 = 0.008F;
      } else if (this.guidedPropulsionPhase() == GuidedPropulsionPhase.EJECTION) {
         Object var1 = null;
         label22: {
            if (this.propulsionState != null) {
               var1 = this.propulsionState.getProfile();
               if (var1 != null) {
                  break label22;
               }
            }

            var1 = ProjectileProfiles.guidedPropulsion((Entity)this);
            if (var1 == null) {
               var1 = GuidedPropulsionProfile.DEFAULT;
            }
         }

         var10000 = (float)var1.getEjectionGravityPerTick();
      } else {
         var10000 = 0.0F;
      }

      return var10000;
   }

   private final void applyGuidedPropulsionMagnitude(double speed) {
      if (!Double.isInfinite(speed) && !Double.isNaN(speed) && !(speed <= 0.0)) {
         Vec3 inherited = this.effectiveInheritedMotion();
         Vec3 relative = this.getDeltaMovement().subtract(inherited);
         double relativeLengthSquared = relative.lengthSqr();
         Vec3 fallback = this.getLookAngle();
         Vec3 var11;
         if (!Double.isInfinite(relativeLengthSquared) && !Double.isNaN(relativeLengthSquared) && relativeLengthSquared > 1.0E-10) {
            var11 = relative.normalize();
         } else {
            WireGuideMissileEntity.Companion var10000 = Companion;
            Intrinsics.checkNotNull(fallback);
            var11 = var10000.finite(fallback) && fallback.lengthSqr() > 1.0E-10 ? fallback.normalize() : new Vec3(0.0, 0.0, 1.0);
         }

         Vec3 direction = var11;
         this.setDeltaMovement(direction.scale(speed).add(inherited));
      }
   }

   private final Vec3 effectiveInheritedMotion() {
      if (this.physicalLaserFlight != null || this.physicalTvFlight != null) {
         Vec3 var3 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         return var3;
      } else if (!this.level().isClientSide) {
         Vec3 var2 = this.inheritedPlatformMotion;
         Intrinsics.checkNotNullExpressionValue(this.inheritedPlatformMotion, "inheritedPlatformMotion");
         return var2;
      } else {
         Vec3 syncSpeed = new Vec3(
            ((Number)super.entityData.get(GUIDED_PROPULSION_INHERITED_X)).floatValue(),
            ((Number)super.entityData.get(GUIDED_PROPULSION_INHERITED_Y)).floatValue(),
            ((Number)super.entityData.get(GUIDED_PROPULSION_INHERITED_Z)).floatValue()
         );
         Vec3 var10000;
         if (Companion.finite(syncSpeed)) {
            var10000 = syncSpeed;
         } else {
            var10000 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         }

         return var10000;
      }
   }

   @Override
   public void lerpMotion(double x, double y, double z) {
      if (!this.level().isClientSide || this.physicalLaserFlight == null && this.physicalTvFlight == null) {
         super.lerpMotion(x, y, z);
      }
   }

   @Override
   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
      if (!this.level().isClientSide || this.physicalLaserFlight == null && this.physicalTvFlight == null) {
         super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
      }
   }

   @Override
   public void writeSpawnData(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      super.writeSpawnData(buffer);
      GuidedPhysicalRocketFlight.Companion.writeSpawn(this.physicalLaserFlight, buffer);
      TvPhysicalRocketFlight.Companion.writeSpawn(this.physicalTvFlight, buffer);
   }

   @Override
   public void readSpawnData(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      super.readSpawnData(buffer);
      this.physicalLaserFlight = GuidedPhysicalRocketFlight.Companion.readSpawn(buffer);
      this.physicalTvFlight = TvPhysicalRocketFlight.Companion.readSpawn(buffer);
      if (this.physicalLaserFlight != null && this.physicalTvFlight != null) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      } else {
         if (this.physicalLaserFlight != null || this.physicalTvFlight != null) {
            if (this.hasPhysicalRocketMotor()) {
               String var2 = "Failed requirement.";
               throw new IllegalArgumentException(var2.toString());
            }

            this.propulsionInitialized = true;
            UUID var10000 = super.uuid;
            Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
            FlightRoundVisuals.useNativeClientPresentation(var10000);
         }
      }
   }

   @Override
   public boolean isMotorProjectile() {
      return true;
   }

   @Override
   public boolean isMotorBurning() {
      return this.isGuidedPropulsionThrusting();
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
      return 0.4F;
   }

   public final void setLauncherVehicle(@Nullable UUID uuid) {
      this.launcherVehicleUUID = uuid;
   }

   public final void setLauncherWeaponGuidanceContext(@Nullable VehicleWeaponGuidanceContext context) {
      this.launcherWeaponGuidanceContext = context;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      if (this.physicalLaserFlight != null) {
         GuidedPhysicalRocketFlight it = this.physicalLaserFlight;
         int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$1 = 0;
         compound.put("SbwPhysicalLaserFlight", (Tag)it.toTag());
      }

      if (this.physicalTvFlight != null) {
         TvPhysicalRocketFlight it = this.physicalTvFlight;
         int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$2 = 0;
         compound.put("SbwPhysicalTvFlight", (Tag)it.toTag());
      }

      if (this.targetPos != null) {
         Vec3 var7 = this.targetPos;
         WireGuideMissileEntity.Companion var11 = Companion;
         int $i$a$_takeIf_WireGuideMissileEntity$addAdditionalSaveData$3 = 0;
         Vec3 var10000 = var11.finite(var7) ? var7 : null;
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$4 = 0;
            compound.putDouble("LatchedTargetX", it.x);
            compound.putDouble("LatchedTargetY", it.y);
            compound.putDouble("LatchedTargetZ", it.z);
         }
      }

      if (this.guidedPropulsionEnabled) {
         WireGuideMissileEntity.Companion var19 = Companion;
         Vec3 var10001 = this.inheritedPlatformMotion;
         Intrinsics.checkNotNullExpressionValue(this.inheritedPlatformMotion, "inheritedPlatformMotion");
         if (var19.finite(var10001)) {
            if (this.propulsionState != null) {
               this.propulsionState.writeTo(compound);
            }

            compound.putDouble("GuidedPropulsionInheritedX", this.inheritedPlatformMotion.x);
            compound.putDouble("GuidedPropulsionInheritedY", this.inheritedPlatformMotion.y);
            compound.putDouble("GuidedPropulsionInheritedZ", this.inheritedPlatformMotion.z);
         }
      }

      if (this.launcherVehicleUUID != null) {
         UUID it = this.launcherVehicleUUID;
         int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$5 = 0;
         compound.putUUID("LauncherVehicleUUID", it);
      }

      if (this.launcherWeaponGuidanceContext != null) {
         VehicleWeaponGuidanceContext context = this.launcherWeaponGuidanceContext;
         int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$6 = 0;
         compound.putUUID("LauncherContextVehicleUUID", context.getLauncherVehicleUUID());
         UUID var20 = context.getLauncherControllerUUID();
         if (var20 != null) {
            UUID it = var20;
            int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$6$1 = 0;
            compound.putUUID("LauncherControllerUUID", it);
         }

         compound.putInt("LauncherSeatIndex", context.getSeatIndex());
         compound.putInt("LauncherWeaponIndex", context.getWeaponIndex());
         compound.putString("LauncherWeaponName", context.getWeaponName());
         compound.putBoolean("LauncherHelicopterAtgm", context.getHelicopterAtgm());
         ResourceLocation var21 = context.getRoundId();
         if (var21 != null) {
            ResourceLocation it = var21;
            int $i$a$_let_WireGuideMissileEntity$addAdditionalSaveData$6$2 = 0;
            compound.putString("LauncherRoundId", it.toString());
         }
      }
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      this.latchedTopAttack = null;
      String[] state = new String[]{"LatchedTargetX", "LatchedTargetY", "LatchedTargetZ"};
      var var29 = CollectionsKt.listOf(state);
      int $i$f$all = 0;
      boolean var10000;
      if (var29 instanceof Collection && ((Collection)var29).isEmpty()) {
         var10000 = true;
      } else {
         Iterator var4 = var29.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = var4.next();
            String it = (String)element$iv;
            int $i$a$_all_WireGuideMissileEntity$readAdditionalSaveData$1 = 0;
            if (!compound.contains(it, 6)) {
               var10000 = false;
               break;
            }
         }
      }

      boolean var20 = var10000;
      WireGuideMissileEntity var48 = this;
      Vec3 var10001;
      if (var20) {
         Vec3 var30 = new Vec3(compound.getDouble("LatchedTargetX"), compound.getDouble("LatchedTargetY"), compound.getDouble("LatchedTargetZ"));
         WireGuideMissileEntity.Companion var33 = Companion;
         int $i$a$_takeIf_WireGuideMissileEntity$readAdditionalSaveData$2 = 0;
         var20 = var33.finite(var30);
         var48 = this;
         var10001 = var20 ? var30 : null;
      } else {
         var10001 = null;
      }

      var48.targetPos = var10001;
      this.disableGuidedPropulsion();
      label196:
      if (compound.getBoolean("GuidedPropulsionEnabled")
         && compound.contains("GuidedPropulsionPhase", 1)
         && compound.contains("GuidedPropulsionSpeed", 6)
         && compound.contains("GuidedPropulsionElapsed", 3)
         && compound.contains("GuidedPropulsionInheritedX", 6)
         && compound.contains("GuidedPropulsionInheritedY", 6)
         && compound.contains("GuidedPropulsionInheritedZ", 6)) {
         GuidedPropulsionState.Companion var49 = GuidedPropulsionState.Companion;
         GuidedPropulsionProfile var10002 = ProjectileProfiles.guidedPropulsion((Entity)this);
         if (var10002 == null) {
            var10002 = GuidedPropulsionProfile.DEFAULT;
         }

         GuidedPropulsionState statex = var49.restore(compound, var10002);
         Vec3 inherited = new Vec3(
            compound.getDouble("GuidedPropulsionInheritedX"),
            compound.getDouble("GuidedPropulsionInheritedY"),
            compound.getDouble("GuidedPropulsionInheritedZ")
         );
         if (statex != null && Companion.finite(inherited)) {
            WireGuideMissileEntity.Companion var50 = Companion;
            var10001 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
            if (var50.finite(var10001)) {
               this.propulsionState = statex;
               this.inheritedPlatformMotion = inherited;
               this.guidedPropulsionEnabled = true;
               super.entityData.set(GUIDED_PROPULSION_ENABLED, true);
               super.entityData.set(GUIDED_PROPULSION_PHASE, statex.getPhase().getCode());
               super.entityData.set(GUIDED_PROPULSION_SPEED, (float)statex.getSpeed());
               super.entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, statex.getPhase() == GuidedPropulsionPhase.THRUST && statex.getMotorTicks() > 0);
               super.entityData.set(GUIDED_PROPULSION_INHERITED_X, (float)inherited.x);
               super.entityData.set(GUIDED_PROPULSION_INHERITED_Y, (float)inherited.y);
               super.entityData.set(GUIDED_PROPULSION_INHERITED_Z, (float)inherited.z);
               break label196;
            }
         }

         this.disableGuidedPropulsion();
      }

      GuidedPhysicalRocketFlight var57;
      if (compound.contains("SbwPhysicalLaserFlight")) {
         if (!compound.contains("SbwPhysicalLaserFlight", 10) || compound.getBoolean("GuidedPropulsionEnabled") || this.hasPhysicalRocketMotor()) {
            String var35 = "Failed requirement.";
            throw new IllegalArgumentException(var35.toString());
         }

         GuidedPhysicalRocketFlight.Companion var56 = GuidedPhysicalRocketFlight.Companion;
         CompoundTag var61 = compound.getCompound("SbwPhysicalLaserFlight");
         Intrinsics.checkNotNullExpressionValue(var61, "getCompound(...)");
         var57 = var56.fromTag(var61);
      } else {
         var57 = null;
      }

      this.physicalLaserFlight = var57;
      if (this.physicalLaserFlight != null) {
         this.disableGuidedPropulsion();
         this.publishPhysicalLaserPhase();
      }

      TvPhysicalRocketFlight var59;
      if (compound.contains("SbwPhysicalTvFlight")) {
         if (!compound.contains("SbwPhysicalTvFlight", 10)
            || this.physicalLaserFlight != null
            || compound.getBoolean("GuidedPropulsionEnabled")
            || this.hasPhysicalRocketMotor()) {
            String var36 = "Failed requirement.";
            throw new IllegalArgumentException(var36.toString());
         }

         TvPhysicalRocketFlight.Companion var58 = TvPhysicalRocketFlight.Companion;
         CompoundTag var62 = compound.getCompound("SbwPhysicalTvFlight");
         Intrinsics.checkNotNullExpressionValue(var62, "getCompound(...)");
         var59 = var58.fromTag(var62);
      } else {
         var59 = null;
      }

      this.physicalTvFlight = var59;
      if (this.physicalTvFlight != null) {
         this.disableGuidedPropulsion();
         this.publishPhysicalTvPhase();
      }

      this.launcherVehicleUUID = compound.hasUUID("LauncherVehicleUUID") ? compound.getUUID("LauncherVehicleUUID") : null;
      WireGuideMissileEntity var51 = this;
      VehicleWeaponGuidanceContext var60;
      if (compound.contains("LauncherSeatIndex")
         && compound.contains("LauncherWeaponIndex")
         && compound.contains("LauncherWeaponName")
         && compound.contains("LauncherHelicopterAtgm")) {
            Object var37 = null;
         WireGuideMissileEntity var32 = this;

         try {
            Object var54 = null;
            label234: {
               WireGuideMissileEntity $this$readAdditionalSaveData_u24lambda_u2435 = var32;
               int $i$a$_runCatching_WireGuideMissileEntity$readAdditionalSaveData$3 = 0;
               UUID var52;
               if (compound.hasUUID("LauncherContextVehicleUUID")) {
                  var52 = compound.getUUID("LauncherContextVehicleUUID");
               } else {
                  var52 = $this$readAdditionalSaveData_u24lambda_u2435.launcherVehicleUUID;
                  if ($this$readAdditionalSaveData_u24lambda_u2435.launcherVehicleUUID == null) {
                     var54 = null;
                     break label234;
                  }
               }

               UUID contextVehicleUuid = var52;
               UUID contextControllerUuid = compound.hasUUID("LauncherControllerUUID") ? compound.getUUID("LauncherControllerUUID") : null;
               boolean helicopterAtgm = compound.getBoolean("LauncherHelicopterAtgm");
               String var8 = compound.getString("LauncherRoundId");
               int $i$a$_takeIf_WireGuideMissileEntity$readAdditionalSaveData$3$roundId$1 = 0;
               Intrinsics.checkNotNull(var8);
               String var11 = !StringsKt.isBlank(var8) && var8.length() <= 128 ? var8 : null;
               ResourceLocation var53;
               if (var11 != null) {
                  $i$a$_takeIf_WireGuideMissileEntity$readAdditionalSaveData$3$roundId$1 = 0;
                  var53 = ResourceLocation.tryParse(var11);
               } else {
                  var53 = null;
               }

               ResourceLocation roundId = var53;
               if (helicopterAtgm && roundId == null) {
                  var54 = null;
               } else {
                  Intrinsics.checkNotNull(contextVehicleUuid);
                  int var63 = compound.getInt("LauncherSeatIndex");
                  int var10003 = compound.getInt("LauncherWeaponIndex");
                  var8 = compound.getString("LauncherWeaponName");
                  int var13 = var10003;
                  int var14 = var63;
                  $i$a$_takeIf_WireGuideMissileEntity$readAdditionalSaveData$3$roundId$1 = 0;
                  boolean var17 = var8.length() <= 128;
                  String var10004 = var17 ? var8 : null;
                  if ((var17 ? var8 : null) == null) {
                     Object var18 = null;
                     var54 = (VehicleWeaponGuidanceContext)var18;
                  } else {
                     String var23 = var10004;
                     var54 = new VehicleWeaponGuidanceContext(contextVehicleUuid, contextControllerUuid, var14, var13, var23, helicopterAtgm, roundId);
                  }
               }
            }

            var37 = ((Object)(var54));
         } catch (Throwable var28) {
            var37 = ((Object)(ResultKt.createFailure(var28)));
         }

         var51 = this;
         var60 = (VehicleWeaponGuidanceContext)(((var37) instanceof kotlin.Result.Failure) ? null : var37);
      } else {
         var60 = null;
      }

      var51.launcherWeaponGuidanceContext = var60;
   }

   @Override
   public float getMaxHealth() {
      return 20.0F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getWIRE_GUIDE_MISSILE_MODEL();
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

   private static final boolean tick$lambda$4(WireGuideMissileEntity this$0, VehicleEntity it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.canHitEntity(it);
   }

   private static final boolean tick$lambda$14(Vec3 $activePoint, VehicleEntity it) {
      return it.isAlive() && !it.isWreck() && it.getBoundingBox().contains($activePoint);
   }

   private static final boolean tick$lambda$15(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   @JvmStatic
   public static final double interceptionRadius(@NotNull WireGuideMissileEntity missile) {
      return Companion.interceptionRadius(missile);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 preciseInterceptionHitPoint(@NotNull WireGuideMissileEntity missile, @NotNull Vec3 start, @NotNull Vec3 end) {
      return Companion.preciseInterceptionHitPoint(missile, start, end);
   }

   @JvmStatic
   public static final boolean preciseInterceptionHit(@NotNull WireGuideMissileEntity missile, @NotNull Vec3 start, @NotNull Vec3 end) {
      return Companion.preciseInterceptionHit(missile, start, end);
   }

   static {
      EntityDataAccessor var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TV_FUEL_REMAINING_KG = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_ENABLED = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.BYTE);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_PHASE = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_SPEED = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_INHERITED_X = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_INHERITED_Y = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_INHERITED_Z = var10000;
      var10000 = SynchedEntityData.defineId(WireGuideMissileEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUIDED_PROPULSION_TRAIL_ACTIVE = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final double interceptionRadius(@NotNull WireGuideMissileEntity missile) {
         Intrinsics.checkNotNullParameter(missile, "missile");
         double diameter = Math.min((double)missile.getBbWidth(), (double)missile.getBbHeight());
         return !Double.isInfinite(diameter) && !Double.isNaN(diameter) && !(diameter <= 0.0) ? Math.max(0.05, Math.min(0.2, diameter * 0.25)) : Double.NaN;
      }

      @JvmStatic
      @Nullable
      public final Vec3 preciseInterceptionHitPoint(@NotNull WireGuideMissileEntity missile, @NotNull Vec3 start, @NotNull Vec3 end) {
         Intrinsics.checkNotNullParameter(missile, "missile");
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         if (!missile.isRemoved() && this.finite(start) && this.finite(end)) {
            double radius = this.interceptionRadius(missile);
            if (!Double.isInfinite(radius) && !Double.isNaN(radius) && !(radius <= 0.0)) {
               AABB box = missile.getBoundingBox();
               Vec3 center = new Vec3((box.minX + box.maxX) * 0.5, (box.minY + box.maxY) * 0.5, (box.minZ + box.maxZ) * 0.5);
               if (!this.finite(center)) {
                  return null;
               } else {
                  Vec3 rawShift = missile.tickCount > 0
                     ? new Vec3(missile.getX() - missile.xo, missile.getY() - missile.yo, missile.getZ() - missile.zo)
                     : missile.getDeltaMovement();
                  Intrinsics.checkNotNull(rawShift);
                  Vec3 missileShift = this.finite(rawShift) && rawShift.lengthSqr() <= 400.0 ? rawShift : Vec3.ZERO;
                  Vec3 relStart = start.add(missileShift);
                  double dx = end.x - relStart.x;
                  double dy = end.y - relStart.y;
                  double dz = end.z - relStart.z;
                  double a = dx * dx + dy * dy + dz * dz;
                  double radiusSquared = radius * radius;
                  if (Double.isInfinite(a) || Double.isNaN(a) || Double.isInfinite(radiusSquared) || Double.isNaN(radiusSquared)) {
                     return null;
                  } else if (a <= 1.0E-12) {
                     return relStart.distanceToSqr(center) <= radiusSquared ? start : null;
                  } else {
                     double fx = relStart.x - center.x;
                     double fy = relStart.y - center.y;
                     double fz = relStart.z - center.z;
                     double b = 2.0 * (fx * dx + fy * dy + fz * dz);
                     double c = fx * fx + fy * fy + fz * fz - radiusSquared;
                     double startDistanceSquared = fx * fx + fy * fy + fz * fz;
                     if (Double.isInfinite(startDistanceSquared) || Double.isNaN(startDistanceSquared)) {
                        return null;
                     } else if (startDistanceSquared <= radiusSquared) {
                        return start;
                     } else {
                        double discriminant = b * b - 4.0 * a * c;
                        if (!Double.isInfinite(b)
                           && !Double.isNaN(b)
                           && !Double.isInfinite(c)
                           && !Double.isNaN(c)
                           && !Double.isInfinite(discriminant)
                           && !Double.isNaN(discriminant)
                           && !(discriminant < 0.0)) {
                           double root = Math.sqrt(RangesKt.coerceAtLeast(discriminant, 0.0));
                           double denominator = 2.0 * a;
                           double t = (-b - root) / denominator;
                           if (t < 0.0) {
                              t = (-b + root) / denominator;
                           }

                           if (!Double.isInfinite(t) && !Double.isNaN(t) && !(t < -1.0E-9) && !(t > 1.000000001)) {
                              t = RangesKt.coerceIn(t, 0.0, 1.0);
                              return new Vec3(start.x + (end.x - start.x) * t, start.y + (end.y - start.y) * t, start.z + (end.z - start.z) * t);
                           } else {
                              return null;
                           }
                        } else {
                           return null;
                        }
                     }
                  }
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }

      @JvmStatic
      public final boolean preciseInterceptionHit(@NotNull WireGuideMissileEntity missile, @NotNull Vec3 start, @NotNull Vec3 end) {
         Intrinsics.checkNotNullParameter(missile, "missile");
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         return this.preciseInterceptionHitPoint(missile, start, end) != null;
      }

      private final Vec3 entityVelocity(VehicleEntity entity) {
         Vec3 step = new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
         if (this.finite(step)) {
            double var3 = step.lengthSqr();
            if (1.0E-8 <= var3 ? var3 <= 400.0 : false) {
               return step;
            }
         }

         Vec3 var10001 = entity.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
         Vec3 var10000;
         if (this.finite(var10001)) {
            var10000 = entity.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10000, "getDeltaMovement(...)");
         } else {
            var10000 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         }

         return var10000;
      }

      @NotNull
      public final Vec3 leadInterceptPoint$superbwarfare(
         @NotNull Vec3 missilePos, @NotNull Vec3 missileVel, @NotNull Vec3 targetPos, @NotNull Vec3 targetVel, double missileSpeed
      ) {
         Intrinsics.checkNotNullParameter(missilePos, "missilePos");
         Intrinsics.checkNotNullParameter(missileVel, "missileVel");
         Intrinsics.checkNotNullParameter(targetPos, "targetPos");
         Intrinsics.checkNotNullParameter(targetVel, "targetVel");
         if (this.finite(targetVel) && !(targetVel.lengthSqr() < 1.0E-6)) {
            Vec3 rel = targetPos.subtract(missilePos);
            double dist = rel.length();
            if (!Double.isInfinite(dist) && !Double.isNaN(dist) && !(dist < 1.0)) {
               Vec3 los = rel.scale(1.0 / dist);
               double closing = Math.max(missileVel.subtract(targetVel).dot(los), Math.max(missileSpeed * 0.5, 0.5));
               double tgo = RangesKt.coerceIn(dist / closing, 0.0, 40.0);
               Vec3 lead = targetPos.add(targetVel.scale(tgo));
               Intrinsics.checkNotNull(lead);
               return this.finite(lead) ? lead : targetPos;
            } else {
               return targetPos;
            }
         } else {
            return targetPos;
         }
      }

      private final Pair<Vec3, UUID> saclosAirLeadDirection(
         ServerLevel level, VehicleEntity launcher, Vec3 missilePos, Vec3 missileVel, Vec3 rayOrigin, Vec3 rayDirection, double missileSpeed
      ) {
         if (this.finite(rayDirection) && !(rayDirection.lengthSqr() < 1.0E-12)) {
            Vec3 dir = rayDirection.normalize();
            double minCos = Math.cos(Math.toRadians(6.0));
            ObjectRef bestAircraft = new ObjectRef();
            DoubleRef bestScore = new DoubleRef();
            bestScore.element = Double.POSITIVE_INFINITY;
            AircraftProximityIndex.forEachAirborne(level, _a0 -> WireGuideMissileEntity.Companion.saclosAirLeadDirection$lambda$0(launcher, rayOrigin, dir, minCos, bestScore, bestAircraft, _a0));
            VehicleEntity var10000 = (VehicleEntity)bestAircraft.element;
            if ((VehicleEntity)bestAircraft.element == null) {
               return null;
            } else {
               VehicleEntity target = var10000;
               Vec3 targetVel = this.entityVelocity(target);
               if (targetVel.lengthSqr() < 0.0025) {
                  return null;
               } else {
                  Vec3 var10003 = target.getBoundingBox().getCenter();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getCenter(...)");
                  Vec3 lead = this.leadInterceptPoint$superbwarfare(missilePos, missileVel, var10003, targetVel, missileSpeed);
                  Vec3 steering = lead.subtract(missilePos);
                  Intrinsics.checkNotNull(steering);
                  return this.finite(steering) && !(steering.lengthSqr() < 1.0E-12) ? TuplesKt.to(steering, target.getUUID()) : null;
               }
            }
         } else {
            return null;
         }
      }

      private final boolean finite(Vec3 vector) {
         double var2 = vector.x;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = vector.y;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               var2 = vector.z;
               if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
                  var2 = vector.lengthSqr();
                  if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }

      private static final Unit saclosAirLeadDirection$lambda$0(
         VehicleEntity $launcher, Vec3 $rayOrigin, Vec3 $dir, double $minCos, DoubleRef $bestScore, ObjectRef $bestAircraft, VehicleEntity aircraft
      ) {
         Intrinsics.checkNotNullParameter($launcher, "$launcher");
         Intrinsics.checkNotNullParameter($rayOrigin, "$rayOrigin");
         Intrinsics.checkNotNullParameter($bestScore, "$bestScore");
         Intrinsics.checkNotNullParameter($bestAircraft, "$bestAircraft");
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         if (aircraft == $launcher) {
            return Unit.INSTANCE;
         } else {
            Vec3 center = aircraft.getBoundingBox().getCenter();
            Vec3 toTarget = center.subtract($rayOrigin);
            double along = toTarget.dot($dir);
            if (along <= 4.0) {
               return Unit.INSTANCE;
            } else {
               double distSqr = toTarget.lengthSqr();
               if (distSqr <= 1.0E-6) {
                  return Unit.INSTANCE;
               } else if (along / Math.sqrt(distSqr) < $minCos) {
                  return Unit.INSTANCE;
               } else {
                  double perpSqr = RangesKt.coerceAtLeast(distSqr - along * along, 0.0);
                  if (perpSqr > 144.0) {
                     return Unit.INSTANCE;
                  } else {
                     if (perpSqr < $bestScore.element) {
                        $bestScore.element = perpSqr;
                        $bestAircraft.element = aircraft;
                     }

                     return Unit.INSTANCE;
                  }
               }
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
