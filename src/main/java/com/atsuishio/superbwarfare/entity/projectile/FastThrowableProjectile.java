package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage;
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent;
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import com.atsuishio.superbwarfare.api.projectile.BallisticArrival;
import com.atsuishio.superbwarfare.api.projectile.BallisticPass;
import com.atsuishio.superbwarfare.api.projectile.BallisticSync;
import com.atsuishio.superbwarfare.api.projectile.ClientFlightPresentation;
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactClip;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactState;
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock;
import com.atsuishio.superbwarfare.api.projectile.ContactEase;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile;
import com.atsuishio.superbwarfare.api.projectile.MunitionFlightSync;
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import com.atsuishio.superbwarfare.api.projectile.PassVelocityReport;
import com.atsuishio.superbwarfare.api.projectile.PassedBody;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.PresentationClock;
import com.atsuishio.superbwarfare.api.projectile.PresentationIdCodec;
import com.atsuishio.superbwarfare.api.projectile.PresentationReport;
import com.atsuishio.superbwarfare.api.projectile.PresentedImpact;
import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile;
import com.atsuishio.superbwarfare.api.projectile.PresentedRound;
import com.atsuishio.superbwarfare.api.projectile.ProfiledProjectile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailKind;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileCollision;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.projectile.SequencedProjectile;
import com.atsuishio.superbwarfare.api.projectile.ServerImpactLookahead;
import com.atsuishio.superbwarfare.api.projectile.ServerTickClock;
import com.atsuishio.superbwarfare.api.projectile.ServerTimeEstimate;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.api.projectile.StallHold;
import com.atsuishio.superbwarfare.api.projectile.StallHoldReport;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentationOutcome;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResolver;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;
import com.atsuishio.superbwarfare.api.projectile.impact.VehicleImpactOutcomes;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.ClientRenderHandler;
import com.atsuishio.superbwarfare.client.MunitionFlightClient;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteVehicleDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.UUID;
import java.util.function.Consumer;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

public abstract class FastThrowableProjectile
   extends ThrowableItemProjectile
   implements CustomSyncMotionEntity,
   IEntityAdditionalSpawnData,
   ExplosiveProjectile,
   ProfiledProjectile,
   SequencedProjectile,
   ProjectileImpactDamagePolicy,
   FarProjectileAccess,
   SmoothedBallisticProjectile,
   PresentedProjectile,
   ClientFlownImpact {
   @NotNull
   public static final FastThrowableProjectile.Companion Companion = new FastThrowableProjectile.Companion(null);
   private double farTntRadius;
   private int farTntRadiusTick;
   @Nullable
   private ResourceLocation _projectileProfileId;
   @Nullable
   private ResolvedProjectileProfile _resolvedProjectileProfile;
   private long _projectileShotSequence;
   @Nullable
   private ResourceLocation _presentationId;
   @Nullable
   private EntityDimensions _projectileDimensions;
   @Nullable
   private ProjectileImpactResult activeImpactResult;
   private boolean motionSyncPending;
   private int pendingMotionSyncTick;
   @Nullable
   private Vec3 ballisticStartPosition;
   @NotNull
   private Vec3 ballisticStartVelocity;
   @NotNull
   private final BallisticSync.Correction ballisticCorrection;
   private boolean ballisticSpawned;
   @Nullable
   private PhysicalRocketFlight physicalRocketFlight;
   @Nullable
   private RocketMotorFlight rocketMotorFlight;
   private float damageValue;
   private float explosionDamageValue;
   private float explosionRadiusValue;
   @NotNull
   private ProjectileTerrainPayload clientTerrainPayload;
   private float gravityValue;
   private int lifeValue;
   private int durability;
   private boolean firstHit;
   private boolean isFastMoving;
   private boolean motorSoundStarted;
   private boolean coastSoundStarted;
   private boolean exploded;
   @Nullable
   private Vec3 stampedPresentationImpact;
   @NotNull
   private final ClientImpactState clientImpact;
   private int clipShooterId;
   private int clipShooterRootId;
   private boolean contactThisStep;
   @Nullable
   private ServerImpactLookahead.Prediction sentPrediction;
   @Nullable
   private ServerImpactLookahead.Prediction passedPrediction;
   @NotNull
   private final StallHold stallHold;
   @Nullable
   private ClientFlightPresentation presentation;
   private int spawnStep;
   @Nullable
   private Vec3 spawnPosition;
   private boolean resumePending;
   @NotNull
   private final <unrepresentable> presentedRound;
   @NotNull
   private final PassedBody passedBody;
   @Nullable
   private String passDetail;
   @Nullable
   private String hitPath;
   private long lastStepGameTime;
   private static final double NATIVE_TRAIL_SAMPLE_SPACING = 2.0;
   @NotNull
   private static Consumer<FastThrowableProjectile> playFlySound = FastThrowableProjectile::playFlySound$lambda$55;
   @NotNull
   private static Consumer<FastThrowableProjectile> playCoastSound = FastThrowableProjectile::playCoastSound$lambda$56;
   @NotNull
   private static Consumer<FastThrowableProjectile> playNearFlySound = FastThrowableProjectile::playNearFlySound$lambda$57;

   public final void farQueryRadiusChanged$superbwarfare() {
      this.farTntRadius = Double.NaN;
   }

   @Override
   public double farProjectileExplosionRadius() {
      if (Double.isNaN(this.farTntRadius) || super.tickCount - this.farTntRadiusTick >= 200) {
         this.farTntRadius = TntBlast.farQueryRadius((Entity)this);
         this.farTntRadiusTick = super.tickCount;
      }

      return Math.max((double)this.explosionRadiusValue, this.farTntRadius);
   }

   @Override
   public int farProjectileLifetimeTicks() {
      return RangesKt.coerceIn(this.getLife(), 0, 2399) + 1;
   }

   @Override
   public boolean farProjectileTerminatesNextTick(int currentAge) {
      return currentAge >= this.getLife();
   }

   public final boolean hasPhysicalRocketMotor() {
      return this.physicalRocketFlight != null;
   }

   public final void initializePhysicalRocketFlight(@NotNull PhysicalRocketFlight.Configuration configuration, @NotNull Vec3 sampledRelativeAxis) {
      Intrinsics.checkNotNullParameter(configuration, "configuration");
      Intrinsics.checkNotNullParameter(sampledRelativeAxis, "sampledRelativeAxis");
      if (this.level().isClientSide || !(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      } else if (this.physicalRocketFlight != null) {
         int $i$a$-require-FastThrowableProjectile$initializePhysicalRocketFlight$1 = 0;
         String var4 = "Physical rocket motor already initialized";
         throw new IllegalArgumentException(var4.toString());
      } else {
         this.physicalRocketFlight = PhysicalRocketFlight.Companion.start(configuration, sampledRelativeAxis);
      }
   }

   @Nullable
   public final RocketMotorFlight rocketMotorFlight() {
      return this.rocketMotorFlight;
   }

   public final void initializeRocketMotorFlight(@NotNull RocketMotorFlight flight) {
      Intrinsics.checkNotNullParameter(flight, "flight");
      if (this.level().isClientSide || !(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      } else if (this.rocketMotorFlight != null || this.physicalRocketFlight != null) {
         int $i$a$-require-FastThrowableProjectile$initializeRocketMotorFlight$1 = 0;
         String var3 = "Rocket motor already initialized";
         throw new IllegalArgumentException(var3.toString());
      } else {
         this.rocketMotorFlight = flight;
         this.gravityValue = 0.0F;
      }
   }

   public final double rocketFlightSeconds(float partialTick) {
      return (this.presentedOnClient() ? this.presentedSteps(partialTick) : (double)super.tickCount + partialTick) * 0.05;
   }

   private final boolean presentedOnClient() {
      return this.level().isClientSide && this.ballisticSpawned && this.smoothsBallisticFlight();
   }

   private final double presentedSteps(float partialTick) {
      double presented = this.clientPresentedSteps(partialTick);
      if (Double.isNaN(presented)) {
         int $i$a$-check-FastThrowableProjectile$presentedSteps$1 = 0;
         String var5 = "Client-flown round " + super.stringUUID + " has no presentation";
         throw new IllegalStateException(var5.toString());
      } else {
         return presented;
      }
   }

   private final double drawnSteps() {
      return this.presentedOnClient() ? this.presentedSteps(1.0F) : super.tickCount;
   }

   public final float getDamageValue() {
      return this.damageValue;
   }

   public final void setDamageValue(float var1) {
      this.damageValue = <set-?>;
   }

   public final float getExplosionDamageValue() {
      return this.explosionDamageValue;
   }

   public final void setExplosionDamageValue(float var1) {
      this.explosionDamageValue = <set-?>;
   }

   public final float getExplosionRadiusValue() {
      return this.explosionRadiusValue;
   }

   public final void setExplosionRadiusValue(float var1) {
      this.explosionRadiusValue = <set-?>;
   }

   @NotNull
   public final ProjectileTerrainPayload getClientTerrainPayload$superbwarfare() {
      return this.clientTerrainPayload;
   }

   public final float getGravityValue() {
      return this.gravityValue;
   }

   public final void setGravityValue(float var1) {
      this.gravityValue = <set-?>;
   }

   public final int getLifeValue() {
      return this.lifeValue;
   }

   public final void setLifeValue(int var1) {
      this.lifeValue = <set-?>;
   }

   public final int getDurability() {
      return this.durability;
   }

   public final void setDurability(int var1) {
      this.durability = <set-?>;
   }

   public final boolean getFirstHit() {
      return this.firstHit;
   }

   public final void setFirstHit(boolean var1) {
      this.firstHit = <set-?>;
   }

   public final boolean getExploded() {
      return this.exploded;
   }

   public final void setExploded(boolean var1) {
      this.exploded = <set-?>;
   }

   public final void setSyncedTick(int value) {
      super.tickCount = value;
   }

   public FastThrowableProjectile(@NotNull EntityType<? extends ThrowableItemProjectile> pEntityType, @NotNull Level pLevel) {
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      super(pEntityType, pLevel);
      this.farTntRadius = Double.NaN;
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.ballisticStartVelocity = var10001;
      this.ballisticCorrection = new BallisticSync.Correction();
      this.clientTerrainPayload = ProjectileTerrainPayload.EMPTY;
      this.gravityValue = 0.05F;
      this.lifeValue = 400;
      this.durability = 50;
      this.firstHit = true;
      this.clientImpact = new ClientImpactState();
      this.clipShooterId = -1;
      this.clipShooterRootId = -1;
      this.stallHold = new StallHold();
      this.spawnStep = Integer.MIN_VALUE;
      this.presentedRound = new PresentedRound() {
         @Override
         public Vec3 position() {
            Vec3 var10000 = FastThrowableProjectile.this.position();
            Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
            return var10000;
         }

         @Override
         public void setPosition(Vec3 position) {
            Intrinsics.checkNotNullParameter(position, "position");
            FastThrowableProjectile.this.setPos(position);
         }

         @Override
         public int getSteps() {
            return FastThrowableProjectile.super.tickCount;
         }

         @Override
         public void setSteps(int value) {
            FastThrowableProjectile.super.tickCount = value;
         }

         @Override
         public boolean getRemoved() {
            return FastThrowableProjectile.this.isRemoved();
         }

         @Override
         public void step() {
            FastThrowableProjectile.this.stepOnce();
         }
      };
      this.passedBody = new PassedBody();
      this.lastStepGameTime = Long.MIN_VALUE;
   }

   public FastThrowableProjectile(@NotNull EntityType<? extends ThrowableItemProjectile> pEntityType, double pX, double pY, double pZ, @NotNull Level pLevel) {
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      super(pEntityType, pX, pY, pZ, pLevel);
      this.farTntRadius = Double.NaN;
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.ballisticStartVelocity = var10001;
      this.ballisticCorrection = new BallisticSync.Correction();
      this.clientTerrainPayload = ProjectileTerrainPayload.EMPTY;
      this.gravityValue = 0.05F;
      this.lifeValue = 400;
      this.durability = 50;
      this.firstHit = true;
      this.clientImpact = new ClientImpactState();
      this.clipShooterId = -1;
      this.clipShooterRootId = -1;
      this.stallHold = new StallHold();
      this.spawnStep = Integer.MIN_VALUE;
      this.presentedRound = new PresentedRound() {
         @Override
         public Vec3 position() {
            Vec3 var10000 = FastThrowableProjectile.this.position();
            Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
            return var10000;
         }

         @Override
         public void setPosition(Vec3 position) {
            Intrinsics.checkNotNullParameter(position, "position");
            FastThrowableProjectile.this.setPos(position);
         }

         @Override
         public int getSteps() {
            return FastThrowableProjectile.super.tickCount;
         }

         @Override
         public void setSteps(int value) {
            FastThrowableProjectile.super.tickCount = value;
         }

         @Override
         public boolean getRemoved() {
            return FastThrowableProjectile.this.isRemoved();
         }

         @Override
         public void step() {
            FastThrowableProjectile.this.stepOnce();
         }
      };
      this.passedBody = new PassedBody();
      this.lastStepGameTime = Long.MIN_VALUE;
   }

   public FastThrowableProjectile(@NotNull EntityType<? extends ThrowableItemProjectile> pEntityType, @Nullable Entity pShooter, @NotNull Level pLevel) {
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      super(pEntityType, pLevel);
      this.farTntRadius = Double.NaN;
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.ballisticStartVelocity = var10001;
      this.ballisticCorrection = new BallisticSync.Correction();
      this.clientTerrainPayload = ProjectileTerrainPayload.EMPTY;
      this.gravityValue = 0.05F;
      this.lifeValue = 400;
      this.durability = 50;
      this.firstHit = true;
      this.clientImpact = new ClientImpactState();
      this.clipShooterId = -1;
      this.clipShooterRootId = -1;
      this.stallHold = new StallHold();
      this.spawnStep = Integer.MIN_VALUE;
      this.presentedRound = new PresentedRound() {
         @Override
         public Vec3 position() {
            Vec3 var10000 = FastThrowableProjectile.this.position();
            Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
            return var10000;
         }

         @Override
         public void setPosition(Vec3 position) {
            Intrinsics.checkNotNullParameter(position, "position");
            FastThrowableProjectile.this.setPos(position);
         }

         @Override
         public int getSteps() {
            return FastThrowableProjectile.super.tickCount;
         }

         @Override
         public void setSteps(int value) {
            FastThrowableProjectile.super.tickCount = value;
         }

         @Override
         public boolean getRemoved() {
            return FastThrowableProjectile.this.isRemoved();
         }

         @Override
         public void step() {
            FastThrowableProjectile.this.stepOnce();
         }
      };
      this.passedBody = new PassedBody();
      this.lastStepGameTime = Long.MIN_VALUE;
      this.setOwner(pShooter);
      if (pShooter != null) {
         this.setPos(pShooter.getX(), pShooter.getEyeY() - 0.1, pShooter.getZ());
      }
   }

   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      String key$iv = "Damage";
      Integer tagType$iv = null;
      int $i$f$readIfPresent = 0;
      boolean present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$1 = 0;
         this.damageValue = compound.getFloat(key$iv);
      }

      key$iv = "ExplosionDamage";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$2 = 0;
         this.explosionDamageValue = compound.getFloat(key$iv);
      }

      key$iv = "Radius";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$3 = 0;
         this.explosionRadiusValue = compound.getFloat(key$iv);
      }

      key$iv = "Durability";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$4 = 0;
         this.durability = compound.getInt(key$iv);
      }

      key$iv = "Life";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$5 = 0;
         this.lifeValue = compound.getInt(key$iv);
      }

      key$iv = "Gravity";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$6 = 0;
         this.gravityValue = compound.getFloat(key$iv);
      }

      key$iv = "FirstHit";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$7 = 0;
         this.firstHit = compound.getBoolean(key$iv);
      }

      key$iv = "Exploded";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$8 = 0;
         this.exploded = compound.getBoolean(key$iv);
      }

      key$iv = "SbwProjectileAge";
      tagType$iv = null;
      $i$f$readIfPresent = 0;
      present$iv = compound.contains(key$iv);
      if (present$iv) {
         int $i$a$-readIfPresent$default-FastThrowableProjectile$readAdditionalSaveData$9 = 0;
         super.tickCount = RangesKt.coerceAtLeast(compound.getInt(key$iv), 0);
      }

      ProjectileProfiles.readAdditionalSaveData(this, compound);
      this._presentationId = PresentationIdCodec.read(compound);
      PhysicalRocketFlight var53;
      if (compound.contains("SbwPhysicalRocketFlight")) {
         if (!(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
            key$iv = "Failed requirement.";
            throw new IllegalArgumentException(key$iv.toString());
         }

         if (!compound.contains("SbwPhysicalRocketFlight", 10)) {
            key$iv = "Failed requirement.";
            throw new IllegalArgumentException(key$iv.toString());
         }

         PhysicalRocketFlight.Companion var10001 = PhysicalRocketFlight.Companion;
         CompoundTag var10002 = compound.getCompound("SbwPhysicalRocketFlight");
         Intrinsics.checkNotNullExpressionValue(var10002, "getCompound(...)");
         var53 = var10001.fromTag(var10002);
      } else {
         var53 = null;
      }

      this.physicalRocketFlight = var53;
      RocketMotorFlight var55;
      if (compound.contains("SbwRocketMotorFlight", 10)) {
         if (!(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
            key$iv = "Failed requirement.";
            throw new IllegalArgumentException(key$iv.toString());
         }

         RocketMotorFlight.Companion var54 = RocketMotorFlight.Companion;
         CompoundTag var56 = compound.getCompound("SbwRocketMotorFlight");
         Intrinsics.checkNotNullExpressionValue(var56, "getCompound(...)");
         var55 = var54.fromTag(var56);
      } else {
         var55 = null;
      }

      this.rocketMotorFlight = var55;
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      if (this.damageValue > 0.0F) {
         compound.putFloat("Damage", this.damageValue);
      }

      if (this.explosionDamageValue > 0.0F) {
         compound.putFloat("ExplosionDamage", this.explosionDamageValue);
      }

      if (this.explosionRadiusValue > 0.0F) {
         compound.putFloat("Radius", this.explosionRadiusValue);
      }

      if (this.durability > 0) {
         compound.putInt("Durability", this.durability);
      }

      if (this.lifeValue > 0) {
         compound.putInt("Life", this.lifeValue);
      }

      compound.putFloat("Gravity", this.gravityValue);
      compound.putBoolean("FirstHit", this.firstHit);
      compound.putBoolean("Exploded", this.exploded);
      compound.putInt("SbwProjectileAge", RangesKt.coerceAtLeast(super.tickCount, 0));
      ProjectileProfiles.writeAdditionalSaveData(this, compound);
      PresentationIdCodec.write(this._presentationId, compound);
      if (this.physicalRocketFlight != null) {
         PhysicalRocketFlight it = this.physicalRocketFlight;
         int $i$a$-let-FastThrowableProjectile$addAdditionalSaveData$1 = 0;
         compound.put("SbwPhysicalRocketFlight", (Tag)it.toTag());
      }

      if (this.rocketMotorFlight != null) {
         RocketMotorFlight it = this.rocketMotorFlight;
         int $i$a$-let-FastThrowableProjectile$addAdditionalSaveData$2 = 0;
         compound.put("SbwRocketMotorFlight", (Tag)it.toTag());
      }
   }

   @Nullable
   @Override
   public ResourceLocation getPresentationId() {
      return this._presentationId;
   }

   @Override
   public void setPresentationId(@Nullable ResourceLocation id) {
      this._presentationId = id;
   }

   @Nullable
   @Override
   public ResourceLocation getProjectileProfileId() {
      return this._projectileProfileId;
   }

   @Nullable
   @Override
   public ResolvedProjectileProfile getResolvedProjectileProfile() {
      return this._resolvedProjectileProfile;
   }

   @Override
   public long getProjectileShotSequence() {
      return this._projectileShotSequence;
   }

   @Override
   public void setProjectileShotSequence(long sequence) {
      this._projectileShotSequence = RangesKt.coerceAtLeast(sequence, 0L);
   }

   @Override
   public void setProjectileProfileId(@Nullable ResourceLocation id) {
      this.applyProjectileProfile(id, ProjectileProfiles.resolve(id));
   }

   @Override
   public void copyProjectileProfileFrom(@NotNull ProfiledProjectile source) {
      Intrinsics.checkNotNullParameter(source, "source");
      this.applyProjectileProfile(source.getProjectileProfileId(), source.getResolvedProjectileProfile());
      this.setProjectileShotSequence(
         (source instanceof SequencedProjectile ? (SequencedProjectile)source : null) != null
            ? (source instanceof SequencedProjectile ? (SequencedProjectile)source : null).getProjectileShotSequence()
            : 0L
      );
   }

   private final void applyProjectileProfile(ResourceLocation id, ResolvedProjectileProfile profile) {
      EntityDimensions var6;
      FastThrowableProjectile var10000;
      label12: {
         this._projectileProfileId = id;
         this._resolvedProjectileProfile = profile;
         var10000 = this;
         if (profile != null) {
            ResolvedProjectileCollision var10001 = profile.getCollision();
            if (var10001 != null) {
               ResolvedProjectileCollision it = var10001;
               int $i$a$-let-FastThrowableProjectile$applyProjectileProfile$1 = 0;
               var6 = EntityDimensions.fixed(it.getWidth(), it.getHeight());
               var10000 = this;
               break label12;
            }
         }

         var6 = null;
      }

      var10000._projectileDimensions = var6;
      this.refreshDimensions();
   }

   @NotNull
   public EntityDimensions getDimensions(@NotNull Pose pPose) {
      Intrinsics.checkNotNullParameter(pPose, "pPose");
      EntityDimensions var10000 = this._projectileDimensions;
      if (this._projectileDimensions == null) {
         var10000 = super.getDimensions(pPose);
         Intrinsics.checkNotNullExpressionValue(var10000, "getDimensions(...)");
      }

      return var10000;
   }

   private final ClientFlightPresentation clientPresentation() {
      ClientFlightPresentation start = this.presentation;
      if (start != null) {
         int $i$a$-let-FastThrowableProjectile$clientPresentation$1 = 0;
         return start;
      } else if (!this.level().isClientSide || !this.ballisticSpawned || !this.smoothsBallisticFlight()) {
         return null;
      } else if (this.spawnPosition == null) {
         int $i$a$-checkNotNull-FastThrowableProjectile$clientPresentation$start$1 = 0;
         String var6 = "Client-flown round " + super.stringUUID + " has spawn data but no spawn position";
         throw new IllegalStateException(var6.toString());
      } else {
         Vec3 startx = this.spawnPosition;
         ClientFlightPresentation var2 = new ClientFlightPresentation(this.spawnStep, startx);
         int $i$a$-also-FastThrowableProjectile$clientPresentation$2 = 0;
         this.presentation = var2;
         return var2;
      }
   }

   private final ClientFlightPresentation requirePresentation(String what) {
      ClientFlightPresentation var10000 = this.clientPresentation();
      if (var10000 == null) {
         int $i$a$-checkNotNull-FastThrowableProjectile$requirePresentation$1 = 0;
         String var3 = what + " for " + EntityType.getKey(this.getType()) + " " + super.stringUUID + ", which this client does not fly";
         throw new IllegalStateException(var3.toString());
      } else {
         return var10000;
      }
   }

   private final String presentationLabel() {
      return EntityType.getKey(this.getType()) + " " + super.stringUUID + " (client step " + super.tickCount + ")";
   }

   public void remove(@NotNull RemovalReason reason) {
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (!PairedGunImpact.deferRemoval((Entity)this, reason)) {
         if (!this.level().isClientSide
            || !this.smoothsBallisticFlight()
            || FarProjectileSimulation.isBelowBedrock((Entity)this)
            || reason != RemovalReason.DISCARDED && reason != RemovalReason.KILLED) {
            if (!this.level().isClientSide && !PairedGunImpact.isAdditional((Entity)this)) {
               FlightRoundVisuals.end((Entity)this, this.stampedPresentationImpact);
               Vec3 impact = this.stampedPresentationImpact;
               if (impact != null && !this.isRemoved() && this.smoothsBallisticFlight()) {
                  MinecraftUtil.sendPacketToTrackingThis(
                     (Entity)this, new ProjectileImpactPointMessage(this.getId(), impact.x, impact.y, impact.z, super.tickCount, true)
                  );
               }
            }

            super.remove(reason);
         } else {
            this.clientImpact.noteLinger(ClientServerClock.getLatest());
         }
      }
   }

   private final ClientImpactClip.Contact clientContact(Vec3 from, Vec3 to) {
      Level level = this.level();
      int shooterId = this.clipShooterId;
      int shooterRootId = this.clipShooterRootId;
      boolean bodiesPass = this.bodiesPassOnStep(super.tickCount);
      int passed = this.passedBody.excludedOn(super.tickCount);
      Intrinsics.checkNotNull(level);
      return ClientImpactClip.clipStep(
         level,
         (Entity)this,
         from,
         to,
         FastThrowableProjectile::clientContact$lambda$19,
         FastThrowableProjectile::clientContact$lambda$20,
         ClientImpactClip.BodyTest.SHELL,
         null,
         FastThrowableProjectile::clientContact$lambda$21,
         0
      );
   }

   protected double passVelocityFactor(@NotNull Entity entity, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(stepStart, "stepStart");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return 1.0;
   }

   @Override
   public int passedBodyExcludedOn(int step) {
      return this.passedBody.excludedOn(step);
   }

   protected boolean canHitEntity(@NotNull Entity target) {
      Intrinsics.checkNotNullParameter(target, "target");
      return target.getId() == this.passedBody.excludedOn(super.tickCount) ? false : super.canHitEntity(target);
   }

   @Override
   public double contactPassVelocityFactor(@NotNull Entity body, @NotNull Vec3 point, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(body, "body");
      Intrinsics.checkNotNullParameter(point, "point");
      Intrinsics.checkNotNullParameter(stepStart, "stepStart");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (this.endsFlightAt(body)) {
         return 1.0;
      } else if (body.getRootVehicle() instanceof VehicleEntity && VehicleImpactOutcomes.predict((Entity)this, body, point, velocity) != null) {
         return 1.0;
      } else {
         double factor = this.passVelocityFactor(body, stepStart, velocity);
         if (Double.isInfinite(factor) || Double.isNaN(factor) || !(factor > 0.0)) {
            int $i$a$-require-FastThrowableProjectile$contactPassVelocityFactor$1 = 0;
            String var9 = EntityType.getKey(this.getType()) + " pass velocity factor " + factor + " on " + EntityType.getKey(body.getType());
            throw new IllegalArgumentException(var9.toString());
         } else {
            return factor;
         }
      }
   }

   public boolean endsFlightAt(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return true;
   }

   private final boolean contactPasses(Entity entity, Vec3 point, Vec3 direction) {
      if (!this.endsFlightAt(entity)) {
         return true;
      } else if (!(entity.getRootVehicle() instanceof VehicleEntity)) {
         return false;
      } else {
         Boolean answer = VehicleImpactOutcomes.predict((Entity)this, entity, point, direction);
         if (answer != null) {
            return !answer;
         } else {
            if (!this.level().isClientSide && VehicleImpactOutcomes.externallyResolved(this.getOwner(), (Projectile)this, entity, point)) {
               VehicleImpactOutcomes.reportMissingPredictor(entity, (Entity)this);
            }

            return false;
         }
      }
   }

   @Override
   public void acceptPredictedContact(int step, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$acceptPredictedContact$1 = 0;
         String var4 = "Predicted contacts are presented on the client";
         throw new IllegalStateException(var4.toString());
      } else if (!this.isRemoved() && !this.clientImpact.getStopped() && !this.clientImpact.getPending()) {
         if (super.tickCount >= step) {
            ClientImpactState.stop$default(this.clientImpact, point, false, step, true, 0, false, 48, null);
            this.clientImpact.noteLinger(ClientServerClock.getLatest());
            this.ballisticCorrection.clear();
            ClientFlightPresentation var10000 = this.clientPresentation();
            if (var10000 != null) {
               var10000.stopOnTakenStep(this.presentedRound, step, point);
            }
         } else {
            this.clientImpact.predict(step, point);
         }
      }
   }

   @Override
   public void withdrawPredictedContact(int step) {
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$withdrawPredictedContact$1 = 0;
         String var3 = "Predicted contacts are presented on the client";
         throw new IllegalStateException(var3.toString());
      } else if (!this.isRemoved()) {
         if (this.clientImpact.withdraw(step)) {
            this.resumePending = true;
         }
      }
   }

   private final void predictContactAhead() {
      Level prediction = this.level();
      ServerLevel var10000 = prediction instanceof ServerLevel ? (ServerLevel)prediction : null;
      if ((prediction instanceof ServerLevel ? (ServerLevel)prediction : null) != null) {
         ServerLevel level = var10000;
         if (!this.isRemoved() && this.smoothsBallisticFlight()) {
            if (ServerTickClock.hasTrackers(level, (Entity)this)) {
               int var7;
               Entity var10001;
               SmoothedBallisticProjectile var10002;
               int var10003;
               label54: {
                  Entity owner = this.getOwner();
                  var10001 = (Entity)this;
                  var10002 = this;
                  var10003 = owner != null ? owner.getId() : -1;
                  if (owner != null) {
                     Entity var10004 = owner.getRootVehicle();
                     if (var10004 != null) {
                        var7 = var10004.getId();
                        break label54;
                     }
                  }

                  var7 = -1;
               }

               ServerImpactLookahead.Prediction predictionx = ServerImpactLookahead.predict(
                  level,
                  var10001,
                  var10002,
                  var10003,
                  var7,
                  FastThrowableProjectile::predictContactAhead$lambda$25,
                  ClientImpactClip.BodyTest.SHELL,
                  (Function3<? super Entity, ? super Vec3, ? super Vec3, Boolean>)(new Function3<Entity, Vec3, Vec3, Boolean>(this) {
                     public final Boolean invoke(Entity p0, Vec3 p1, Vec3 p2) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        Intrinsics.checkNotNullParameter(p1, "p1");
                        Intrinsics.checkNotNullParameter(p2, "p2");
                        return ((FastThrowableProjectile)this.receiver).contactPasses(p0, p1, p2);
                     }

                     // $VF: synthetic method
                     // $VF: bridge method
                     public Object invoke(Object p1, Object p2, Object p3) {
                        return this.invoke((Entity)p1, (Vec3)p2, (Vec3)p3);
                     }
                  })
               );
               ServerImpactLookahead.Prediction sent = this.sentPrediction;
               if (predictionx == null) {
                  if (sent != null) {
                     this.withdrawPrediction(sent, "no contact on the path any more (target moved, block gone)");
                  }
               } else {
                  Vec3 point = predictionx.point;
                  if (sent != null) {
                     if (predictionx.step == sent.step && sent.point.distanceToSqr(point) < 1.0E-4) {
                        return;
                     }

                     if (predictionx.step != sent.step) {
                        this.withdrawPrediction(
                           sent, predictionx.step > sent.step ? "the contact moved to a later step" : "the contact moved to an earlier step"
                        );
                     }
                  }

                  this.sentPrediction = predictionx;
                  MinecraftUtil.sendPacketToTrackingThis(
                     (Entity)this, new ProjectileImpactPointMessage(this.getId(), point.x, point.y, point.z, predictionx.step, false)
                  );
               }
            }
         }
      }
   }

   private final void withdrawPrediction(ServerImpactLookahead.Prediction sent, String cause) {
      this.sentPrediction = null;
      ServerImpactLookahead.reportWithdrawn(cause);
      MinecraftUtil.sendPacketToTrackingThis((Entity)this, new ProjectileContactWithdrawnMessage(this.getId(), sent.step));
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.motion_correction", 0, 0, 0, 0, 0L, 62, null);
      MinecraftUtil.sendPacketToTrackingThis((Entity)this, ClientMotionSyncMessage.Companion.ballistic((Entity)this));
   }

   private final void notePassedPrediction() {
      if (this.sentPrediction != null) {
         ServerImpactLookahead.Prediction sent = this.sentPrediction;
         if (!this.isRemoved() && sent.step <= super.tickCount) {
            this.sentPrediction = null;
            this.passedPrediction = sent;
         }
      }
   }

   @Override
   public double clientPresentedSteps() {
      ClientFlightPresentation var10000 = this.clientPresentation();
      if (var10000 != null) {
         PresentationClock var1 = var10000.getClock();
         if (var1 != null) {
            return var1.getPresented();
         }
      }

      return Double.NaN;
   }

   @Override
   public double clientPresentedSteps(float partialTick) {
      ClientFlightPresentation var10000 = this.clientPresentation();
      return var10000 != null ? var10000.presentedAt(partialTick) : Double.NaN;
   }

   private final PresentationClock presentationClock() {
      ClientFlightPresentation var10000 = this.clientPresentation();
      return var10000 != null ? var10000.getClock() : null;
   }

   @Nullable
   @Override
   public Vec3 clientImpactPoint() {
      return PresentedImpact.point(this.clientImpact, this.presentationClock());
   }

   @Override
   public boolean clientImpactConfirmed() {
      return PresentedImpact.confirmed(this.clientImpact, this.presentationClock());
   }

   @Override
   public boolean clientImpactPending() {
      return PresentedImpact.pending(this.clientImpact, this.presentationClock());
   }

   @Override
   public int clientImpactPendingStep() {
      return PresentedImpact.pendingStep(this.clientImpact, this.presentationClock());
   }

   @Override
   public double clientImpactPendingAt() {
      return PresentedImpact.pendingAt(this.clientImpact, this.presentationClock());
   }

   @Override
   public double clientImpactAt() {
      return PresentedImpact.impactAt(this.clientImpact, this.presentationClock());
   }

   @Override
   public boolean clientStallHeld() {
      return PresentedImpact.stallHeld(this.clientImpact, this.presentationClock(), this.isRemoved());
   }

   @Override
   public boolean clientFinalImpactKnown() {
      return this.clientImpact.getConfirmed() || this.clientImpact.getPending();
   }

   @Nullable
   @Override
   public Integer clientShooterId() {
      Integer var1 = this.clipShooterId;
      int it = var1.intValue();
      int $i$a$-takeIf-FastThrowableProjectile$clientShooterId$1 = 0;
      return it >= 0 ? var1 : null;
   }

   @Nullable
   @Override
   public ContactEase.Stop clientContactStop() {
      return this.clientImpact.easeStop();
   }

   @Nullable
   @Override
   public Integer clientServerStep() {
      return this.stallHold.serverStep(System.nanoTime());
   }

   @Nullable
   @Override
   public Integer clientShooterRootVehicleId() {
      Integer var1 = this.clipShooterRootId;
      int it = var1.intValue();
      int $i$a$-takeIf-FastThrowableProjectile$clientShooterRootVehicleId$1 = 0;
      return it >= 0 ? var1 : null;
   }

   @Override
   public void acceptImpactPoint(@NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      this.acceptImpactPoint(point, super.tickCount);
   }

   @Override
   public void acceptImpactPoint(@NotNull Vec3 point, int step) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$acceptImpactPoint$1 = 0;
         String var4 = "Impact points are presented on the client";
         throw new IllegalStateException(var4.toString());
      } else if (!this.isRemoved()) {
         if (super.tickCount >= step) {
            this.clientImpact.confirm(point);
            this.clientImpact.noteLinger(ClientServerClock.getLatest());
            this.ballisticCorrection.clear();
            ClientFlightPresentation var6 = this.clientPresentation();
            if (var6 != null) {
               var6.stopOnTakenStep(this.presentedRound, step, point);
            }
         } else {
            if (this.clientImpact.getPoint() != null) {
               ClientFlightPresentation var10000 = this.clientPresentation();
               if (var10000 != null) {
                  PresentationClock var5 = var10000.getClock();
                  if (var5 != null) {
                     var5.clearContact();
                  }
               }
            }

            this.clientImpact.confirmLater(point, step);
         }
      }
   }

   @Override
   public void clientRebaseFlight(int step, @NotNull Vec3 position, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$clientRebaseFlight$1 = 0;
         String var6 = "Client-flown rounds are rebased on the client";
         throw new IllegalStateException(var6.toString());
      } else {
         ClientFlightPresentation var10000 = this.clientPresentation();
         if (var10000 != null) {
            ClientFlightPresentation presentation = var10000;
            this.ballisticCorrection.clear();
            super.tickCount = step;
            presentation.rebase(this.presentedRound, step, position);
            super.xo = position.x;
            super.yo = position.y;
            super.zo = position.z;
            super.xOld = position.x;
            super.yOld = position.y;
            super.zOld = position.z;
            this.setDeltaMovement(velocity);
         }
      }
   }

   @Override
   public void clientFarFlightPaused(boolean paused) {
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$clientFarFlightPaused$1 = 0;
         String var3 = "Far-flight pauses are presented on the client";
         throw new IllegalStateException(var3.toString());
      } else {
         ClientFlightPresentation var10000 = this.clientPresentation();
         if (var10000 != null) {
            var10000.setServerPaused(paused);
         }
      }
   }

   @Override
   public boolean clientFarFlightPaused() {
      if (!this.level().isClientSide) {
         int $i$a$-check-FastThrowableProjectile$clientFarFlightPaused$2 = 0;
         String var2 = "Far-flight pauses are presented on the client";
         throw new IllegalStateException(var2.toString());
      } else {
         return this.clientPresentation() == null
            ? false
            : PresentedImpact.farFlightPaused(this.clientImpact, this.requirePresentation("Far-flight pause state"), this.isRemoved());
      }
   }

   public void tick() {
      if (this.level().isClientSide && this.clientImpact.getLingering()) {
         ClientImpactState var10000 = this.clientImpact;
         long var10001 = ClientServerClock.getLatest();
         ClientFlightPresentation var10003 = this.clientPresentation();
         switch (var10000.lingerCheck(
            var10001, 100, var10003 != null ? var10003.getServerPaused() : false, ClientImpactRemoval.removalDeferred((Entity)this), 600L
         )) {
            case LOST:
               ClientImpactRemoval.removeLost((Entity)this);
               return;
            case HELD_LONG:
               ClientImpactRemoval.heldLong((Entity)this);
            case WAITING:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }

      ClientFlightPresentation presentation = this.clientPresentation();
      if (presentation == null) {
         this.stepOnce();
      } else {
         long now = System.nanoTime();
         double rate = ServerTimeEstimate.rate();
         Integer newest = this.stallHold.serverStep(now);
         Double var11 = ServerTimeEstimate.serverTime();
         if (var11 != null) {
            double it = var11.doubleValue();
            int $i$a$-let-FastThrowableProjectile$tick$smoothed$1 = 0;
            var11 = this.stallHold.serverStepAt(it, now);
         } else {
            var11 = null;
         }

         Double smoothed = var11;
         presentation.setStopAhead(this.clientImpact.stopAhead());
         presentation.tick(
            this.presentedRound, smoothed, newest, rate, this.clientImpact.getPendingFinalStep(), (Function0<String>)(new Function0<String>(this) {
               public final String invoke() {
                  return ((FastThrowableProjectile)this.receiver).presentationLabel();
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke() {
                  return this.invoke();
               }
            })
         );
         StallHoldReport.presented(rate);
         if (presentation.getClock().getHeld() && !presentation.getServerPaused()) {
            StallHoldReport.holding(this.getId(), presentation.getClock().getPresented() - (newest != null ? newest : super.tickCount), now);
         }
      }
   }

   protected void afterClientFlightStep() {
   }

   private final void stepOnce() {
      if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         this.discard();
      } else {
         Vec3 stepStart = this.position();
         Vec3 stepVelocity = this.getDeltaMovement();
         if (!this.level().isClientSide) {
            FlightRoundVisuals.beginStep((Entity)this);
         }

         if (!this.level().isClientSide) {
            this.contactThisStep = false;
            this.passDetail = null;
         }

         this.motionSyncPending = false;
         this.ballisticStartPosition = null;
         if (!this.level().isClientSide && this.smoothsBallisticFlight()) {
            this.ballisticStartPosition = this.position();
            this.ballisticStartVelocity = this.getDeltaMovement();
         }

         EliteVehicleDiagnostics.projectile(this);
         Vec3 restingVelocity = this.level().isClientSide && this.clientImpact.getStopped() ? this.getDeltaMovement() : null;
         float restingXRot = this.getXRot();
         float restingYRot = this.getYRot();
         if (restingVelocity != null) {
            this.setDeltaMovement(Vec3.ZERO);
         }

         super.tick();
         if (restingVelocity != null) {
            this.setDeltaMovement(restingVelocity);
            this.setXRot(restingXRot);
            this.setYRot(restingYRot);
         }

         if (!this.isRemoved()) {
            if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
               this.discard();
            } else {
               if (this.level().isClientSide) {
                  boolean fastNow = this.isFastMoving();
                  if (this.isMotorProjectile()) {
                     boolean burning = this.isMotorBurning();
                     if (!this.motorSoundStarted && burning && fastNow) {
                        this.motorSoundStarted = true;
                        playFlySound.accept(this);
                     } else if (!this.coastSoundStarted && this.motorSoundStarted && !burning && fastNow) {
                        this.coastSoundStarted = true;
                        playCoastSound.accept(this);
                     }
                  } else if (!this.isFastMoving && fastNow) {
                     playFlySound.accept(this);
                  }

                  if (fastNow) {
                     playNearFlySound.accept(this);
                  }

                  this.isFastMoving = fastNow;
               } else {
                  this.isFastMoving = this.isFastMoving();
               }

               float friction = this.isInWater() ? 0.8F : 0.99F;
               Vec3 vanillaMotion = this.getDeltaMovement();
               double vanillaGravity = this.getGravity();
               double configuredGravity = this.getGravity();
               Intrinsics.checkNotNull(vanillaMotion);
               Vec3 var10001 = NominalProjectileMotion.finiteThrowableStep(vanillaMotion, vanillaGravity, friction, configuredGravity);
               if (var10001 == null) {
                  var10001 = NominalProjectileMotion.afterVanillaThrowableStep(vanillaMotion, vanillaGravity, friction, configuredGravity);
               }

               this.setDeltaMovement(var10001);
               if (!this.level().isClientSide && !this.isRemoved()) {
                  if (this.physicalRocketFlight != null) {
                     PhysicalRocketFlight it = this.physicalRocketFlight;
                     int $i$a$-let-FastThrowableProjectile$stepOnce$1 = 0;
                     Vec3 var10002 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
                     this.setDeltaMovement(it.advance(var10002));
                  }
               }

               if (!this.isRemoved()) {
                  if (this.rocketMotorFlight != null) {
                     RocketMotorFlight it = this.rocketMotorFlight;
                     int $i$a$-let-FastThrowableProjectile$stepOnce$2 = 0;
                     int var43 = super.tickCount;
                     Vec3 var10003 = this.getDeltaMovement();
                     Intrinsics.checkNotNullExpressionValue(var10003, "getDeltaMovement(...)");
                     this.setDeltaMovement(it.step(var43, var10003));
                  }
               }

               if (this.level().isClientSide && !this.isRemoved()) {
                  int finalStep = this.clientImpact.getPendingFinalStep();
                  Vec3 dueFinal = this.clientImpact.takeDueFinal(super.tickCount);
                  if (dueFinal != null) {
                     this.clientImpact.noteLinger(ClientServerClock.getLatest());
                     this.ballisticCorrection.clear();
                     ClientFlightPresentation var10000 = this.clientPresentation();
                     if (var10000 != null) {
                        PresentationClock var34 = var10000.getClock();
                        if (var34 != null) {
                           Vec3 touched = finalStep == super.tickCount ? this.position() : dueFinal;
                           Intrinsics.checkNotNull(touched);
                           var34.contact(finalStep, dueFinal, touched);
                        }
                     }
                  }

                  Vec3 stoppedAt = this.clientImpact.getPoint();
                  if (stoppedAt != null) {
                     this.setPos(stoppedAt);
                  } else {
                     Vec3 var35 = this.ballisticCorrection.next();
                     if (var35 != null) {
                        Vec3 it = var35;
                        int $i$a$-let-FastThrowableProjectile$stepOnce$3 = 0;
                        this.setPos(this.getX() + it.x, this.getY() + it.y, this.getZ() + it.z);
                     }

                     if (this.ballisticSpawned && this.smoothsBallisticFlight()) {
                        Intrinsics.checkNotNull(stepStart);
                        Vec3 var44 = this.position();
                        Intrinsics.checkNotNullExpressionValue(var44, "position(...)");
                        ClientImpactClip.Contact touched = this.clientContact(stepStart, var44);
                        ClientImpactClip.Contact var36;
                        if (touched != null) {
                           int $i$a$-takeUnless-FastThrowableProjectile$stepOnce$contact$1 = 0;
                           var36 = !touched.passes ? touched : null;
                        } else {
                           var36 = null;
                        }

                        ClientImpactClip.Contact contact = var36;
                        if (touched != null && touched.passes) {
                           Entity var40 = touched.entity;
                           Intrinsics.checkNotNull(touched.entity);
                           var44 = touched.point;
                           Intrinsics.checkNotNull(stepVelocity);
                           double factor = this.contactPassVelocityFactor(var40, var44, stepStart, stepVelocity);
                           if (factor != 1.0) {
                              BallisticPass.Step pass = BallisticPass.after(this, stepStart, stepVelocity, factor, super.tickCount);
                              Vec3 blend = this.position().subtract(stepStart.add(stepVelocity));
                              this.setPos(pass.end.add(blend));
                              this.setDeltaMovement(pass.velocity);
                              PassedBody var37 = this.passedBody;
                              Entity var41 = touched.entity;
                              Intrinsics.checkNotNull(touched.entity);
                              var37.passed(var41.getId(), super.tickCount);
                           }
                        }

                        Vec3 predicted = this.clientImpact.predictedFor(super.tickCount);
                        Vec3 stopAt = this.clientImpact.nearer(stepStart, contact != null ? contact.point : null, predicted);
                        if (stopAt != null) {
                           boolean own;
                           label207: {
                              own = contact != null && stopAt == contact.point;
                              if (own) {
                                 Intrinsics.checkNotNull(contact);
                                 if (contact.entity != null) {
                                    var46 = true;
                                    break label207;
                                 }
                              }

                              var46 = false;
                           }

                           boolean var10004 = stopAt == predicted;
                           int var10005;
                           if (own) {
                              Intrinsics.checkNotNull(contact);
                              var10005 = contact.entity != null ? contact.entity.getId() : -1;
                           } else {
                              var10005 = -1;
                           }

                           this.clientImpact.stop(stopAt, var46, super.tickCount, var10004, var10005, predicted != null);
                           this.clientImpact.noteLinger(ClientServerClock.getLatest());
                           this.ballisticCorrection.clear();
                           ClientFlightPresentation var38 = this.clientPresentation();
                           if (var38 != null) {
                              PresentationClock var39 = var38.getClock();
                              if (var39 != null) {
                                 int var42 = super.tickCount;
                                 Vec3 var47 = this.position();
                                 Intrinsics.checkNotNullExpressionValue(var47, "position(...)");
                                 var39.contact(var42, stopAt, var47);
                              }
                           }

                           this.setPos(stopAt);
                        }
                     }
                  }

                  this.afterClientFlightStep();
               }

               if (!this.level().isClientSide) {
                  this.lastStepGameTime = this.level().getGameTime();
                  this.notePassedPrediction();
               }

               if (!this.isRemoved() && FarProjectileSimulation.isBelowBedrock((Entity)this)) {
                  this.discard();
               } else {
                  if (!this.isRemoved()) {
                     if (this.deferTickSynchronization()) {
                        this.pendingMotionSyncTick = super.tickCount;
                        this.motionSyncPending = true;
                     } else {
                        this.syncMotion();
                     }
                  }

                  int effectiveLife = this.farProjectileUsesBulletTtl()
                     ? Math.min(this.getLife(), ActiveProjectileReduction.effectiveBulletTtlTicks(this.level()))
                     : this.getLife();
                  if (this.level() instanceof ServerLevel
                     && super.tickCount > effectiveLife
                     && (!FarProjectileSimulation.ignoresNativeExpiry((Entity)this) || this.farProjectileUsesBulletTtl())) {
                     this.expireAtLifeEnd$superbwarfare();
                  }

                  this.predictContactAhead();
                  if (!this.level().isClientSide) {
                     FlightRoundVisuals.endStep((Entity)this);
                  }
               }
            }
         }
      }
   }

   protected boolean detonatesOnExpiry() {
      return true;
   }

   public final void expireAtLifeEnd$superbwarfare() {
      if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         this.discard();
      } else {
         if (this.explosionRadiusValue > 0.0F && this.detonatesOnExpiry()) {
            Vec3 var10001 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            this.causeExplode(var10001);
         }

         this.discard();
      }
   }

   protected void updateRotation() {
      Vec3 vec3 = this.getDeltaMovement();
      double d0 = vec3.horizontalDistance();
      this.setXRot(ThrowableItemProjectile.lerpRotation(super.xRotO, -((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))));
      this.setYRot(ThrowableItemProjectile.lerpRotation(super.yRotO, -((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))));
   }

   public final void impactFromCarrier(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (!this.level().isClientSide && !this.isRemoved()) {
         this.onHit((HitResult)result);
      }
   }

   protected void onHit(@NotNull HitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.getLocation().y)) {
         this.discard();
      } else {
         PairedGunImpact.contactStarted((Projectile)this, result);
         if (result instanceof BlockHitResult && ((BlockHitResult)result).getType() == Type.BLOCK) {
            Level var10000 = this.level();
            Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
            ProjectileCollisionQueries.noteBlockContact(var10000, (BlockHitResult)result);
         }

         if (!this.level().isClientSide && result.getType() != Type.MISS) {
            this.contactThisStep = true;
         }

         Entity struck = (result instanceof EntityHitResult ? (EntityHitResult)result : null) != null
            ? (result instanceof EntityHitResult ? (EntityHitResult)result : null).getEntity()
            : null;
         Entity var13;
         if (struck != null) {
            int $i$a$-takeIf-FastThrowableProjectile$onHit$vehicle$1 = 0;
            var13 = struck.getRootVehicle() instanceof VehicleEntity ? struck : null;
         } else {
            var13 = null;
         }

         Entity vehicle = var13;
         Boolean var14;
         if (!this.level().isClientSide && vehicle != null) {
            var13 = (Entity)this;
            Vec3 var10002 = ((EntityHitResult)result).getLocation();
            Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
            Vec3 var10003 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10003, "getDeltaMovement(...)");
            var14 = VehicleImpactOutcomes.predict(var13, vehicle, var10002, var10003);
         } else {
            var14 = null;
         }

         Boolean predicted = var14;
         Vec3 velocityBefore = this.getDeltaMovement();
         double var16;
         if (this.level().isClientSide || !this.smoothsBallisticFlight()) {
            var16 = Double.NaN;
         } else if (result instanceof EntityHitResult) {
            Entity var10001 = ((EntityHitResult)result).getEntity();
            Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
            Vec3 var20 = ((EntityHitResult)result).getLocation();
            Intrinsics.checkNotNullExpressionValue(var20, "getLocation(...)");
            Vec3 var24 = this.position();
            Intrinsics.checkNotNullExpressionValue(var24, "position(...)");
            Intrinsics.checkNotNull(velocityBefore);
            var16 = this.contactPassVelocityFactor(var10001, var20, var24, velocityBefore);
         } else {
            var16 = 1.0;
         }

         double modeledFactor = var16;
         Vec3 previous = this.stampedPresentationImpact;
         this.stampedPresentationImpact = result.getLocation();
         this.hitPath = null;

         try {
            PairedGunImpact.Contact pair = PairedGunImpact.prepare((Projectile)this, result);
            if (pair == null) {
               this.onHitResolved(result);
            } else {
               PairedGunImpact.resolve(pair, result, FastThrowableProjectile::onHit$lambda$38, FastThrowableProjectile::onHit$lambda$39);
            }
         } finally {
            this.stampedPresentationImpact = previous;
         }

         if (!this.level().isClientSide
            && result instanceof EntityHitResult
            && !this.isRemoved()
            && this.getDeltaMovement().lengthSqr() < velocityBefore.lengthSqr()) {
            this.passedBody.passed(((EntityHitResult)result).getEntity().getId(), super.tickCount);
         }

         if (!Double.isNaN(modeledFactor) && !this.isRemoved() && result.getType() != Type.MISS) {
            var13 = (Entity)this;
            Intrinsics.checkNotNull(velocityBefore);
            Vec3 var10004 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10004, "getDeltaMovement(...)");
            PassVelocityReport.check(var13, result, velocityBefore, modeledFactor, var10004);
         }

         if (!this.level().isClientSide && result instanceof EntityHitResult) {
            if (vehicle != null) {
               var13 = (Entity)this;
               Vec3 var21 = ((EntityHitResult)result).getLocation();
               Intrinsics.checkNotNullExpressionValue(var21, "getLocation(...)");
               VehicleImpactOutcomes.checkOutcome(var13, vehicle, var21, predicted, this.isRemoved());
            }

            if (!this.isRemoved()) {
               ResourceLocation var19 = EntityType.getKey(((EntityHitResult)result).getEntity().getType());
               Object var23;
               if (vehicle != null) {
                  if (predicted == null) {
                     var23 = "nothing";
                  } else if (Intrinsics.areEqual(predicted, true)) {
                     var23 = "ends";
                  } else {
                     if (!Intrinsics.areEqual(predicted, false)) {
                        throw new NoWhenBranchMatchedException();
                     }

                     var23 = "passes";
                  }

                  var23 = " (vehicle predictor said " + var23 + ")";
               } else {
                  var23 = "";
               }

               String var25 = this.hitPath;
               if (this.hitPath == null) {
                  var25 = "no recorded hit path";
               }

               Entity var10005 = ((EntityHitResult)result).getEntity();
               Intrinsics.checkNotNullExpressionValue(var10005, "getEntity(...)");
               this.passDetail = var19 + var23 + " via " + var25 + "; family rule endsFlightAt = " + this.endsFlightAt(var10005);
            }
         }
      }
   }

   private final void onHitResolved(HitResult result) {
      if (result.getType() != Type.MISS) {
         if (this.level().isClientSide) {
            super.onHit(result);
         } else {
            boolean var10000;
            if (result instanceof EntityHitResult) {
               Entity var10002 = this.getOwner();
               Projectile var10003 = (Projectile)this;
               Entity var10004 = ((EntityHitResult)result).getEntity();
               Intrinsics.checkNotNullExpressionValue(var10004, "getEntity(...)");
               Vec3 var10005 = ((EntityHitResult)result).getLocation();
               Intrinsics.checkNotNullExpressionValue(var10005, "getLocation(...)");
               var10000 = MinecraftUtil.postEvent(new ProjectileHitEvent.HitEntity(var10002, var10003, var10004, var10005));
            } else if (result instanceof BlockHitResult) {
               BlockPos var22 = ((BlockHitResult)result).getBlockPos();
               Intrinsics.checkNotNullExpressionValue(var22, "getBlockPos(...)");
               BlockState var24 = this.level().getBlockState(((BlockHitResult)result).getBlockPos());
               Intrinsics.checkNotNullExpressionValue(var24, "getBlockState(...)");
               Direction var26 = ((BlockHitResult)result).getDirection();
               Intrinsics.checkNotNullExpressionValue(var26, "getDirection(...)");
               Entity var28 = this.getOwner();
               Projectile var10006 = (Projectile)this;
               Vec3 var10007 = ((BlockHitResult)result).getLocation();
               Intrinsics.checkNotNullExpressionValue(var10007, "getLocation(...)");
               var10000 = MinecraftUtil.postEvent(new ProjectileHitEvent.HitBlock(var22, var24, var26, var28, var10006, var10007));
            } else {
               var10000 = false;
            }

            boolean legacyEventCancelled = var10000;
            if (legacyEventCancelled) {
               this.hitPath = "a legacy HitEntity / HitBlock event listener cancelled the hit";
            } else {
               ProjectileImpactContext var16;
               if (result instanceof EntityHitResult) {
                  Entity var15 = this.getOwner();
                  Projectile var10001 = (Projectile)this;
                  Entity var23 = ((EntityHitResult)result).getEntity();
                  Vec3 var25 = ((EntityHitResult)result).getLocation();
                  RegistryAccess var27 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var27, "registryAccess(...)");
                  var16 = ProjectileImpactContext.entity(
                     var15, var10001, var23, var25, ModDamageTypes.causeProjectileHitDamage(var27, (Entity)this, this.getOwner())
                  );
               } else {
                  var16 = result instanceof BlockHitResult
                     ? ProjectileImpactContext.block(
                        this.getOwner(),
                        (Projectile)this,
                        ((BlockHitResult)result).getLocation(),
                        ((BlockHitResult)result).getBlockPos(),
                        this.level().getBlockState(((BlockHitResult)result).getBlockPos()),
                        ((BlockHitResult)result).getDirection()
                     )
                     : null;
               }

               label112: {
                  ProjectileImpactContext context = var16;
                  if (context != null) {
                     int $i$a$-let-FastThrowableProjectile$onHitResolved$resolution$1 = 0;
                     var17 = ProjectileImpactResolver.resolve(context);
                     if (var17 != null) {
                        break label112;
                     }
                  }

                  var17 = ProjectileImpactResult.defaultResult();
               }

               ProjectileImpactResult resolution = var17;
               this.hitPath = "impact resolver: "
                  + resolution.getDisposition()
                  + ", "
                  + resolution.getPresentationOutcome()
                  + (resolution.continuesDefaultPipeline() ? ", then the family's own hit code" : "");
               if (!resolution.continuesDefaultPipeline()) {
                  if (resolution.consumesProjectile()) {
                     if (resolution.getPresentationOutcome() != ProjectileImpactPresentationOutcome.RICOCHET) {
                        Vec3 var21 = result.getLocation();
                        Intrinsics.checkNotNullExpressionValue(var21, "getLocation(...)");
                        Intrinsics.checkNotNull(resolution);
                        this.detonateResolvedImpact(var21, resolution);
                     }

                     this.discard();
                  }
               } else {
                  Float var18 = resolution.getResidualDamage();
                  if (var18 != null) {
                     float it = var18.floatValue();
                     int $i$a$-let-FastThrowableProjectile$onHitResolved$1 = 0;
                     this.damageValue = it;
                  }

                  Float var19 = resolution.getResidualExplosionDamage();
                  if (var19 != null) {
                     float it = var19.floatValue();
                     int $i$a$-let-FastThrowableProjectile$onHitResolved$2 = 0;
                     this.explosionDamageValue = it;
                  }

                  Float var20 = resolution.getResidualExplosionRadius();
                  if (var20 != null) {
                     float it = var20.floatValue();
                     int $i$a$-let-FastThrowableProjectile$onHitResolved$3 = 0;
                     this.explosionRadiusValue = it;
                  }

                  this.activeImpactResult = resolution;

                  try {
                     super.onHit(result);
                  } finally {
                     this.activeImpactResult = null;
                  }
               }
            }
         }
      }
   }

   public void destroyBlock(@NotNull BlockHitResult blockHitResult) {
      Intrinsics.checkNotNullParameter(blockHitResult, "blockHitResult");
      BlockPos resultPos = blockHitResult.getBlockPos();
      float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
      if (hardness != -1.0F) {
         if (ExplosionConfig.explosionsBreakBlocks()) {
            if (this.firstHit) {
               Vec3 var10001 = blockHitResult.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
               this.causeExplode(var10001);
               this.firstHit = false;
               Mod.Companion.queueServerWork(3, FastThrowableProjectile::destroyBlock$lambda$43);
            }

            if ((Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() && !ProjectileProfiles.suppressesVehicleBlockDamage((Entity)this)) {
               this.level().destroyBlock(resultPos, true);
            }
         }
      } else {
         Vec3 var4 = blockHitResult.getLocation();
         Intrinsics.checkNotNullExpressionValue(var4, "getLocation(...)");
         this.causeExplode(var4);
         this.discard();
      }

      if (!ExplosionConfig.explosionsBreakBlocks()) {
         Vec3 var5 = blockHitResult.getLocation();
         Intrinsics.checkNotNullExpressionValue(var5, "getLocation(...)");
         this.causeExplode(var5);
         this.discard();
      }
   }

   @Nullable
   protected final Double blockPenetrationResistance(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (!ExplosionConfig.explosionsBreakBlocks()) {
         this.destroyBlock(result);
         return null;
      } else {
         Level level = this.level();
         BlockPos pos = result.getBlockPos();
         BlockState blockState = level.getBlockState(pos);
         float hardness = blockState.getBlock().defaultDestroyTime();
         double resistance = 0.95 - RangesKt.coerceIn(hardness / 100, 0.0F, 1.0F);
         if (blockState.canOcclude() || blockState.getSoundType() == SoundType.GLASS) {
            this.durability -= 5 + (int)hardness;
         }

         if (blockState.getSoundType() == SoundType.STONE) {
            this.durability -= 5;
         }

         if (blockState.getSoundType() == SoundType.METAL
            || blockState.getSoundType() == SoundType.COPPER
            || blockState.getSoundType() == SoundType.NETHERITE_BLOCK) {
            this.durability -= 25;
         }

         if (hardness <= this.durability && hardness != -1.0F && !ProjectileProfiles.suppressesVehicleBlockDamage((Entity)this)) {
            level.destroyBlock(pos, true);
         }

         if (hardness != -1.0F && !(hardness > this.durability) && this.durability > 0) {
            return resistance;
         } else {
            Vec3 var10001 = pos.getCenter();
            Intrinsics.checkNotNullExpressionValue(var10001, "getCenter(...)");
            this.causeExplode(var10001);
            this.discard();
            return null;
         }
      }
   }

   private final void detonateResolvedImpact(Vec3 location, ProjectileImpactResult resolution) {
      if (!this.exploded && TntBlast.active((Entity)this)) {
         this.exploded = true;
         this.activeImpactResult = resolution;

         try {
            this.buildExplosion(location).explode();
         } finally {
            this.activeImpactResult = null;
         }
      }
   }

   @NotNull
   protected final <T extends FastThrowableProjectile> T inheritPenetrationState(
      @NotNull T target, double resistance, @NotNull Function1<? super T, Unit> configureSubtype
   ) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(configureSubtype, "configureSubtype");
      ((Projectile)target).setOwner(this.getOwner());
      target.durability = this.durability;
      configureSubtype.invoke(target);
      target.setGravity(this.gravityValue);
      target.setLife(this.lifeValue - super.tickCount);
      target.setDamage((float)(this.damageValue * resistance));
      target.setExplosionDamage((float)(this.explosionDamageValue * resistance));
      target.setExplosionRadius((float)(this.explosionRadiusValue * resistance));
      ProjectileProfiles.copy((Entity)this, (Entity)target);
      TntEquivalents.copy((Entity)this, (Entity)target);
      return (T)target;
   }

   @NotNull
   public CustomExplosion.Builder buildExplosion(@NotNull Vec3 vec3) {
      float var4;
      label21: {
         Intrinsics.checkNotNullParameter(vec3, "vec3");
         if (this.activeImpactResult != null) {
            Float var10000 = this.activeImpactResult.getResidualExplosionDamage();
            if (var10000 != null) {
               var4 = var10000;
               break label21;
            }
         }

         var4 = this.explosionDamageValue;
      }

      float resolvedExplosionDamage;
      label16: {
         resolvedExplosionDamage = var4;
         if (this.activeImpactResult != null) {
            Float var5 = this.activeImpactResult.getResidualExplosionRadius();
            if (var5 != null) {
               var4 = var5;
               break label16;
            }
         }

         var4 = this.explosionRadiusValue;
      }

      float resolvedExplosionRadius = var4;
      return new CustomExplosion.Builder((Entity)this)
         .attacker(this.getOwner())
         .damage(resolvedExplosionDamage)
         .radius(resolvedExplosionRadius)
         .position(vec3)
         .withParticleType(this.explosionParticleType(resolvedExplosionRadius))
         .emitFx(this.shouldEmitDefaultImpactFx())
         .tntEquivalent(TntEquivalents.resolve((Entity)this));
   }

   public void causeExplode(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      if (!FarProjectileSimulation.isBelowBedrock(this.level(), vec3.y) && !FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         if (!this.exploded) {
            this.exploded = true;
            if ((this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultExplosion() : true) || TntBlast.active((Entity)this)) {
               this.buildExplosion(vec3).explode();
            }
         }

         if (this.discardAfterExplode()) {
            this.discard();
         }
      } else {
         this.discard();
      }
   }

   protected final boolean shouldEmitDefaultImpactFx() {
      return !PairedGunImpact.isAdditional((Entity)this) && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true);
   }

   @Override
   public boolean suppressesNativeVehicleModuleDamage() {
      return this.activeImpactResult != null ? this.activeImpactResult.suppressesNativeModuleDamage() : false;
   }

   @NotNull
   public ParticleTool.ParticleType explosionParticleType(float radius) {
      return radius < 2.0
         ? ParticleTool.ParticleType.MINI
         : (
            RangesKt.doubleRangeContains(RangesKt.rangeUntil(2.0, 4.0), radius)
               ? ParticleTool.ParticleType.SMALL
               : (
                  RangesKt.doubleRangeContains(RangesKt.rangeUntil(4.0, 7.0), radius)
                     ? ParticleTool.ParticleType.MEDIUM
                     : (
                        RangesKt.doubleRangeContains(RangesKt.rangeUntil(7.0, 10.0), radius)
                           ? ParticleTool.ParticleType.LARGE
                           : (
                              RangesKt.doubleRangeContains(RangesKt.rangeUntil(10.0, 20.0), radius)
                                 ? ParticleTool.ParticleType.HUGE
                                 : ParticleTool.ParticleType.GIANT
                           )
                     )
               )
         );
   }

   public boolean discardAfterExplode() {
      return false;
   }

   protected boolean deferTickSynchronization() {
      return false;
   }

   protected void commitTickSynchronization() {
      if (this.motionSyncPending) {
         this.motionSyncPending = false;
         if (this.pendingMotionSyncTick == super.tickCount && !this.isRemoved()) {
            this.syncMotion();
         }
      }
   }

   @Override
   public void syncMotion() {
      if (!this.level().isClientSide && !this.isRemoved()) {
         Vec3 start;
         boolean var10000;
         label51: {
            start = this.ballisticStartPosition;
            this.ballisticStartPosition = null;
            if (start != null) {
               Vec3 var10001 = this.ballisticStartVelocity;
               Vec3 var10002 = this.position();
               Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
               Vec3 var10003 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10003, "getDeltaMovement(...)");
               if (!BallisticSync.deviates(start, var10001, var10002, var10003, this.ballisticStepAt(super.tickCount, this.ballisticStartVelocity))) {
                  var10000 = false;
                  break label51;
               }
            }

            var10000 = true;
         }

         boolean deviated = var10000;
         ServerImpactLookahead.Prediction passed = this.passedPrediction;
         this.passedPrediction = null;
         if (passed != null) {
            Level var5 = this.level();
            Intrinsics.checkNotNull(var5, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
            ServerImpactLookahead.reportWrong((ServerLevel)var5, (Entity)this, passed, this.contactThisStep, deviated, start, this.passDetail);
         }

         if (this.interpolatesFlight()) {
            MunitionFlightSync.queue(this);
         } else {
            FastThrowableProjectile.MotionSyncMode mode = this.motionSyncMode();
            if (mode == FastThrowableProjectile.MotionSyncMode.EVERY_TICK && this.smoothsBallisticFlight()) {
               NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.motion_correction", 0, 0, 0, 0, 0L, 62, null);
               MinecraftUtil.sendPacketToTrackingThis((Entity)this, ClientMotionSyncMessage.Companion.ballistic((Entity)this));
            } else {
               switch (mode) {
                  case NONE:
                     return;
                  case ENTITY_INTERVAL:
                     if (this.smoothsBallisticFlight()) {
                        if (!deviated && !this.contactThisStep && passed == null && super.tickCount % 10 != 0) {
                           return;
                        }

                        NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.motion_correction", 0, 0, 0, 0, 0L, 62, null);
                        MinecraftUtil.sendPacketToTrackingThis((Entity)this, ClientMotionSyncMessage.Companion.ballistic((Entity)this));
                        return;
                     } else if (super.tickCount % this.getType().updateInterval() != 0) {
                        return;
                     }
                  case EVERY_TICK:
                     NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.motion_correction", 0, 0, 0, 0, 0L, 62, null);
                     MinecraftUtil.sendPacketToTrackingThis((Entity)this, new ClientMotionSyncMessage((Entity)this));
                     return;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }
         }
      }
   }

   @NotNull
   public FastThrowableProjectile.MotionSyncMode motionSyncMode() {
      return !this.shouldSyncMotion()
         ? FastThrowableProjectile.MotionSyncMode.NONE
         : ProjectileProfiles.motionSyncMode(this, FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL);
   }

   public boolean isFastMoving() {
      return this.getDeltaMovement().length() >= 0.5;
   }

   public boolean isMotorProjectile() {
      return this.physicalRocketFlight != null || this.rocketMotorFlight != null || this instanceof MissileProjectile;
   }

   public boolean isMotorBurning() {
      PhysicalRocketFlight var1 = this.physicalRocketFlight;
      if (var1 != null) {
         int $i$a$-let-FastThrowableProjectile$isMotorBurning$1 = 0;
         return super.tickCount / 20.0 < var1.getConfiguration().getMotor().getBurnDurationSeconds();
      } else {
         RocketMotorFlight var4 = this.rocketMotorFlight;
         if (var4 != null) {
            int $i$a$-let-FastThrowableProjectile$isMotorBurning$2 = 0;
            return super.tickCount <= var4.getMotor().getBurnTicks();
         } else {
            return this.isFastMoving();
         }
      }
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return false;
   }

   public boolean interpolatesFlight() {
      return this.hasPhysicalRocketMotor();
   }

   @NotNull
   @Override
   public Vec3 ballisticStep(@NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return NominalProjectileMotion.afterFastThrowableAirStep(velocity, this.getGravity());
   }

   @NotNull
   @Override
   public Vec3 ballisticStepAt(int tick, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      Vec3 native = this.ballisticStep(velocity);
      if (this.rocketMotorFlight != null) {
         RocketMotorFlight var4 = this.rocketMotorFlight;
         int $i$a$-takeIf-FastThrowableProjectile$ballisticStepAt$1 = 0;
         RocketMotorFlight var10000 = tick >= 1 ? var4 : null;
         if ((tick >= 1 ? var4 : null) != null) {
            Vec3 var7 = var10000.step(tick, native);
            if (var7 != null) {
               return var7;
            }
         }
      }

      return native;
   }

   @Override
   public void acceptBallisticState(int tick, @NotNull Vec3 position, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (this.level().isClientSide && !this.isRemoved()) {
         this.stallHold.anchor(tick, System.nanoTime());
         boolean provisionalStop = this.clientImpact.getPoint() != null && !this.clientImpact.getConfirmed();
         if (!this.clientImpact.holdsAgainst(tick)) {
            boolean released = this.resumePending || provisionalStop && this.clientImpact.getPoint() == null;
            this.resumePending = false;
            ClientFlightPresentation var10000 = this.clientPresentation();
            if (var10000 != null) {
               ClientFlightPresentation presentation = var10000;
               double gravity = this.getGravity();
               double dragProduct = 0.9999999607572647;
               RocketMotorFlight motor = this.rocketMotorFlight;
               Function2 unstep = FastThrowableProjectile::acceptBallisticState$lambda$47;
               Function1 pathAt = FastThrowableProjectile::acceptBallisticState$lambda$48;
               Pair aligned = BallisticSync.INSTANCE
                  .alignAt(
                     tick,
                     super.tickCount,
                     position,
                     velocity,
                     (Function2<? super Integer, ? super Vec3, ? extends Vec3>)(new Function2<Integer, Vec3, Vec3>(this) {
                        public final Vec3 invoke(int p0, Vec3 p1) {
                           Intrinsics.checkNotNullParameter(p1, "p1");
                           return ((FastThrowableProjectile)this.receiver).ballisticStepAt(p0, p1);
                        }

                        // $VF: synthetic method
                        // $VF: bridge method
                        public Object invoke(Object p1, Object p2) {
                           return this.invoke(((Number)p1).intValue(), (Vec3)p2);
                        }
                     }),
                     unstep
                  );
               if (aligned == null) {
                  PresentationReport.rebasedFarFromServer((Function0<String>)(new Function0<String>(this) {
                     public final String invoke() {
                        return ((FastThrowableProjectile)this.receiver).presentationLabel();
                     }

                     // $VF: synthetic method
                     // $VF: bridge method
                     public Object invoke() {
                        return this.invoke();
                     }
                  }));
                  this.clientRebaseFlight(tick, position, velocity);
               } else {
                  this.setDeltaMovement((Vec3)aligned.getSecond());
                  double speed = ((Vec3)aligned.getSecond()).length();
                  if (!released) {
                     BallisticSync.Correction var19 = this.ballisticCorrection;
                     Vec3 var20 = ((Vec3)aligned.getFirst()).subtract(presentation.getPhysical());
                     Intrinsics.checkNotNullExpressionValue(var20, "subtract(...)");
                     if (!var19.offer(var20, speed)) {
                        this.snapBallistic(presentation, pathAt, aligned);
                     }
                  } else {
                     Vec3 offset = presentation.resume(this.presentedRound, FastThrowableProjectile::acceptBallisticState$lambda$49);
                     if (offset != null) {
                        BallisticSync.Correction var18 = this.ballisticCorrection;
                        Vec3 var10001 = offset.scale(-1.0);
                        Intrinsics.checkNotNullExpressionValue(var10001, "scale(...)");
                        if (var18.offer(var10001, speed)) {
                           return;
                        }
                     }

                     this.snapBallistic(presentation, pathAt, aligned);
                  }
               }
            }
         }
      }
   }

   private final void snapBallistic(
      ClientFlightPresentation presentation,
      Function1<? super Integer, ? extends Pair<? extends Vec3, ? extends Vec3>> pathAt,
      Pair<? extends Vec3, ? extends Vec3> at
   ) {
      this.ballisticCorrection.clear();
      presentation.snap(this.presentedRound, FastThrowableProjectile::snapBallistic$lambda$50, (Vec3)at.getFirst());
      Vec3 drawn = presentation.getDrawn();
      super.xo = drawn.x;
      super.yo = drawn.y;
      super.zo = drawn.z;
      super.xOld = drawn.x;
      super.yOld = drawn.y;
      super.zOld = drawn.z;
      this.setDeltaMovement((Vec3)at.getSecond());
   }

   public void lerpMotion(double x, double y, double z) {
      if (!this.level().isClientSide || !this.interpolatesFlight() || !this.hasPhysicalRocketMotor() && !MunitionFlightClient.playing(this)) {
         if (!this.ballisticSpawned || !this.level().isClientSide || !this.smoothsBallisticFlight()) {
            super.lerpMotion(x, y, z);
         }
      }
   }

   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
      if (!this.level().isClientSide || !this.interpolatesFlight() || !this.hasPhysicalRocketMotor() && !MunitionFlightClient.playing(this)) {
         if (this.level().isClientSide && this.smoothsBallisticFlight()) {
            ClientFlightPresentation var10000 = this.clientPresentation();
            if (var10000 != null) {
               ClientFlightPresentation presentation = var10000;
               Vec3 target = new Vec3(x, y, z);
               Vec3 var13 = target.subtract(presentation.getPhysical());
               Intrinsics.checkNotNullExpressionValue(var13, "subtract(...)");
               Vec3 var10001 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
               if (BallisticSync.grossDivergence(var13, var10001)) {
                  this.snapBallistic(presentation, FastThrowableProjectile::lerpTo$lambda$51, TuplesKt.to(target, this.getDeltaMovement()));
               }
            }
         } else {
            super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
         }
      }
   }

   public boolean shouldSyncMotion() {
      return true;
   }

   public void writeSpawnData(@NotNull FriendlyByteBuf buffer) {
      int var4;
      label21: {
         Intrinsics.checkNotNullParameter(buffer, "buffer");
         Vec3 motion = this.getDeltaMovement();
         buffer.writeFloat((float)motion.x);
         buffer.writeFloat((float)motion.y);
         buffer.writeFloat((float)motion.z);
         buffer.writeVarInt(super.tickCount);
         buffer.writeFloat(this.gravityValue);
         buffer.writeVarInt(AircraftRoundConsolidation.weight((Entity)this));
         ProjectileTerrainPayload.Companion.from((Entity)this).writeSpawn$superbwarfare(buffer);
         ProjectileProfiles.writeSpawnData(this, buffer);
         FlightRoundVisuals.writeSpawn((Entity)this, buffer);
         PhysicalRocketFlight.Companion.writeSpawn(this.physicalRocketFlight, buffer);
         RocketMotorFlight.Companion.writeSpawn(this.rocketMotorFlight, buffer);
         PresentationIdCodec.writeSpawn(this._presentationId, buffer);
         Entity owner = this.getOwner();
         buffer.writeVarInt(owner != null ? owner.getId() : -1);
         if (owner != null) {
            Entity var10001 = owner.getRootVehicle();
            if (var10001 != null) {
               var4 = var10001.getId();
               break label21;
            }
         }

         var4 = -1;
      }

      buffer.writeVarInt(var4);
      buffer.writeVarLong(this.lastStepGameTime == Long.MIN_VALUE ? this.level().getGameTime() : this.lastStepGameTime);
   }

   public void readSpawnData(@NotNull FriendlyByteBuf additionalData) {
      Intrinsics.checkNotNullParameter(additionalData, "additionalData");
      this.setDeltaMovement(additionalData.readFloat(), additionalData.readFloat(), additionalData.readFloat());
      super.tickCount = additionalData.readVarInt();
      float syncedGravity = additionalData.readFloat();
      if (!Float.isInfinite(syncedGravity) && !Float.isNaN(syncedGravity)) {
         this.gravityValue = syncedGravity;
      }

      AircraftRoundConsolidation.mark((Entity)this, additionalData.readVarInt());
      this.ballisticSpawned = true;
      this.clientTerrainPayload = ProjectileTerrainPayload.Companion.readSpawn$superbwarfare(additionalData);
      ProjectileProfiles.readSpawnData(this, additionalData);
      FlightRoundVisuals.readSpawn((Entity)this, additionalData);
      this.physicalRocketFlight = PhysicalRocketFlight.Companion.readSpawn(additionalData);
      if (this.hasPhysicalRocketMotor()) {
         if (!(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
            String var5 = "Failed requirement.";
            throw new IllegalArgumentException(var5.toString());
         }

         UUID var10000 = super.uuid;
         Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
         FlightRoundVisuals.useNativeClientPresentation(var10000);
      }

      this.rocketMotorFlight = RocketMotorFlight.Companion.readSpawn(additionalData);
      if (this.rocketMotorFlight != null && !(this instanceof SmallRocketEntity) && !(this instanceof MediumRocketEntity)) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      } else {
         this._presentationId = PresentationIdCodec.readSpawn(additionalData);
         this.clipShooterId = additionalData.readVarInt();
         this.clipShooterRootId = additionalData.readVarInt();
         this.stallHold.anchorAt(super.tickCount, additionalData.readVarLong(), System.nanoTime());
         this.spawnStep = super.tickCount;
         this.spawnPosition = this.position();
         this.registerAircraftReleaseRenderOrigin();
         BallisticArrival.arrived((Entity)this);
      }
   }

   private final void registerAircraftReleaseRenderOrigin() {
      if (this.level().isClientSide && this.spawnStep == 0 && this.clipShooterRootId >= 0) {
         boolean var16;
         label115: {
            label101:
            if (!(this instanceof AerialBombEntity)) {
               if (this instanceof WireGuideMissileEntity && !this.hasPhysicalRocketMotor()) {
                  GuidedPropulsionProfile var10000 = ProjectileProfiles.guidedPropulsion((Entity)this);
                  if ((var10000 != null ? var10000.getRocketMotor() : null) == null) {
                     break label101;
                  }
               }

               var16 = false;
               break label115;
            }

            var16 = true;
         }

         boolean unpoweredDrop = var16;
         if (unpoweredDrop) {
            Entity lag = this.level().getEntity(this.clipShooterRootId);
            VehicleEntity var17 = lag instanceof VehicleEntity ? (VehicleEntity)lag : null;
            if ((lag instanceof VehicleEntity ? (VehicleEntity)lag : null) != null) {
               VehicleEntity aircraft = var17;
               if (AircraftProjectileDamage.isAircraft(aircraft)) {
                  Vec3 serverAnchor = aircraft.getPositionCodec().decode(0L, 0L, 0L);
                  Vec3 lagx = aircraft.position().subtract(serverAnchor);
                  double lagSq = lagx.lengthSqr();
                  if (!Double.isInfinite(lagSq) && !Double.isNaN(lagSq) && (1.0E-6 <= lagSq ? lagSq <= 4096.0 : false)) {
                     Matrix4d inv = new Matrix4d((Matrix4dc)aircraft.getVehicleTransform(1.0F)).invert();
                     Vec3 shifted = this.position().add(lagx);
                     Vector3d local = inv.transformPosition(new Vector3d(shifted.x, shifted.y, shifted.z));
                     Vec3 localVec = new Vec3(local.x, local.y, local.z);
                     double var11 = localVec.x;
                     if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                        var11 = localVec.y;
                        if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                           var11 = localVec.z;
                           if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                              UUID var18 = super.uuid;
                              Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
                              ClientRenderHandler.registerAircraftDropOrigin(var18, aircraft.getId(), localVec);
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
   public SoundEvent getSound() {
      SoundEvent var10000 = SoundEvents.EMPTY;
      Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
      return var10000;
   }

   public float getVolume() {
      return 0.5F;
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      Packet var10000 = NetworkHooks.getEntitySpawningPacket((Entity)this);
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntitySpawningPacket(...)");
      return var10000;
   }

   public boolean shouldRenderAtSqrDistance(double pDistance) {
      return true;
   }

   @Override
   public void setDamage(float damage) {
      this.damageValue = damage;
   }

   @Override
   public void setExplosionDamage(float explosionDamage) {
      this.explosionDamageValue = explosionDamage;
   }

   @Override
   public void setExplosionRadius(float radius) {
      this.explosionRadiusValue = radius;
   }

   @Override
   public void setLife(int life) {
      this.lifeValue = life;
   }

   public int getLife() {
      return this.lifeValue;
   }

   public float getGravity() {
      return this.gravityValue;
   }

   @Override
   public void setGravity(float gravity) {
      this.gravityValue = gravity;
   }

   public void largeTrail() {
      ProjectileTrailKind kind$iv = ProjectileTrailKind.LARGE;
      int $i$f$emitNativeTrail = 0;
      Level level$iv = this.level();
      if (level$iv.isClientSide && !ProjectileTrailProviders.emit(this, kind$iv) && !(this.drawnSteps() <= 2.0)) {
         Vec3 current$iv = new Vec3(this.getX(), this.getY() + this.getBbHeight() / 2, this.getZ());
         Vec3 currentToPrevious$iv = new Vec3(super.xo, super.yo + this.getBbHeight() / 2, super.zo).subtract(current$iv);
         double segmentLength$iv = currentToPrevious$iv.length();
         if (!(segmentLength$iv <= 1.0E-6)) {
            Vec3 direction$iv = currentToPrevious$iv.scale(1.0 / segmentLength$iv);

            for (double distance$iv = 0.0; distance$iv < segmentLength$iv; distance$iv += 2.0) {
               Intrinsics.checkNotNull(level$iv);
               Vec3 var10001 = current$iv.add(direction$iv.scale(distance$iv));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               Vec3 pos = var10001;
               int $i$a$-emitNativeTrail-FastThrowableProjectile$largeTrail$1 = 0;
               level$iv.addParticle((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   public void mediumTrail() {
      ProjectileTrailKind kind$iv = ProjectileTrailKind.MEDIUM;
      int $i$f$emitNativeTrail = 0;
      Level level$iv = this.level();
      if (level$iv.isClientSide && !ProjectileTrailProviders.emit(this, kind$iv) && !(this.drawnSteps() <= 2.0)) {
         Vec3 current$iv = new Vec3(this.getX(), this.getY() + this.getBbHeight() / 2, this.getZ());
         Vec3 currentToPrevious$iv = new Vec3(super.xo, super.yo + this.getBbHeight() / 2, super.zo).subtract(current$iv);
         double segmentLength$iv = currentToPrevious$iv.length();
         if (!(segmentLength$iv <= 1.0E-6)) {
            Vec3 direction$iv = currentToPrevious$iv.scale(1.0 / segmentLength$iv);

            for (double distance$iv = 0.0; distance$iv < segmentLength$iv; distance$iv += 2.0) {
               Intrinsics.checkNotNull(level$iv);
               Vec3 var10001 = current$iv.add(direction$iv.scale(distance$iv));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               Vec3 pos = var10001;
               int $i$a$-emitNativeTrail-FastThrowableProjectile$mediumTrail$1 = 0;
               float random = super.random.nextFloat();
               level$iv.addParticle(
                  new CustomCloudOption(0.6F, 0.58F, 0.57F, (int)(120 + 40 * random), 1.5F + 0.5F * random, 0.0F, false, false),
                  pos.x + 0.25F * random,
                  pos.y + 0.25F * random,
                  pos.z + 0.25F * random,
                  0.0,
                  0.0,
                  0.0
               );
            }
         }
      }
   }

   public void smallTrail() {
      ProjectileTrailKind kind$iv = ProjectileTrailKind.SMALL;
      int $i$f$emitNativeTrail = 0;
      Level level$iv = this.level();
      if (level$iv.isClientSide && !ProjectileTrailProviders.emit(this, kind$iv) && !(this.drawnSteps() <= 2.0)) {
         Vec3 current$iv = new Vec3(this.getX(), this.getY() + this.getBbHeight() / 2, this.getZ());
         Vec3 currentToPrevious$iv = new Vec3(super.xo, super.yo + this.getBbHeight() / 2, super.zo).subtract(current$iv);
         double segmentLength$iv = currentToPrevious$iv.length();
         if (!(segmentLength$iv <= 1.0E-6)) {
            Vec3 direction$iv = currentToPrevious$iv.scale(1.0 / segmentLength$iv);

            for (double distance$iv = 0.0; distance$iv < segmentLength$iv; distance$iv += 2.0) {
               Intrinsics.checkNotNull(level$iv);
               Vec3 var10001 = current$iv.add(direction$iv.scale(distance$iv));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               Vec3 pos = var10001;
               int $i$a$-emitNativeTrail-FastThrowableProjectile$smallTrail$1 = 0;
               float random = super.random.nextFloat();
               level$iv.addParticle((ParticleOptions)ParticleTypes.SMOKE, pos.x + 0.25F * random, pos.y + 0.25F * random, pos.z + 0.25F * random, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   private final void emitNativeTrail(ProjectileTrailKind kind, Function2<? super Level, ? super Vec3, Unit> emitParticle) {
      int $i$f$emitNativeTrail = 0;
      Level level = this.level();
      if (level.isClientSide && !ProjectileTrailProviders.emit(this, kind) && !(this.drawnSteps() <= 2.0)) {
         Vec3 current = new Vec3(this.getX(), this.getY() + this.getBbHeight() / 2, this.getZ());
         Vec3 currentToPrevious = new Vec3(super.xo, super.yo + this.getBbHeight() / 2, super.zo).subtract(current);
         double segmentLength = currentToPrevious.length();
         if (!(segmentLength <= 1.0E-6)) {
            Vec3 direction = currentToPrevious.scale(1.0 / segmentLength);

            for (double distance = 0.0; distance < segmentLength; distance += 2.0) {
               Intrinsics.checkNotNull(level);
               Vec3 var10002 = current.add(direction.scale(distance));
               Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
               emitParticle.invoke(level, var10002);
            }
         }
      }
   }

   public final boolean checkNoClip(@NotNull Entity target, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return this.level().clip(new ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, (Entity)this)).getType() != Type.BLOCK;
   }

   public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
      Vec3 vec3 = new Vec3(pX, pY, pZ)
         .normalize()
         .add(
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy)
         )
         .scale(pVelocity);
      this.setDeltaMovement(vec3);
      double d0 = vec3.horizontalDistance();
      this.setYRot((float)(-Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(-Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI));
      super.yRotO = this.getYRot();
      super.xRotO = this.getXRot();
   }

   @Override
   public boolean bodiesPassOnStep(int step) {
      return SmoothedBallisticProjectile.DefaultImpls.bodiesPassOnStep(this, step);
   }

   @NotNull
   @Override
   public Vec3 ballisticStepThrough(@NotNull Vec3 from, @NotNull Vec3 to, @NotNull Vec3 velocity, int tick, boolean startsInWater) {
      return SmoothedBallisticProjectile.DefaultImpls.ballisticStepThrough(this, from, to, velocity, tick, startsInWater);
   }

   @Override
   public boolean touchesWaterAt(@NotNull Vec3 position) {
      return SmoothedBallisticProjectile.DefaultImpls.touchesWaterAt(this, position);
   }

   private static final boolean clientContact$lambda$19(int $shooterId, int $shooterRootId, int $passed, Entity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getId() == $shooterId || $shooterRootId >= 0 && it.getRootVehicle().getId() == $shooterRootId || it.getId() == $passed;
   }

   private static final BlockHitResult clientContact$lambda$20(Level $level, ClipContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      BlockHitResult var10000 = $level.clip(context);
      Intrinsics.checkNotNullExpressionValue(var10000, "clip(...)");
      return var10000;
   }

   private static final boolean clientContact$lambda$21(boolean $bodiesPass, FastThrowableProjectile this$0, Entity entity, Vec3 point, Vec3 direction) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(point, "point");
      Intrinsics.checkNotNullParameter(direction, "direction");
      return $bodiesPass || this$0.contactPasses(entity, point, direction);
   }

   private static final BlockHitResult predictContactAhead$lambda$25(ServerLevel $level, ClipContext context) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(context, "context");
      BlockHitResult var10000 = $level.clip(context);
      Intrinsics.checkNotNullExpressionValue(var10000, "clip(...)");
      return var10000;
   }

   private static final void onHit$lambda$38(HitResult $result, Projectile it) {
      Intrinsics.checkNotNullParameter($result, "$result");
      if (!ForgeEventFactory.onProjectileImpact(it, $result)) {
         Intrinsics.checkNotNull(it, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile");
         ((FastThrowableProjectile)it).onHitResolved($result);
      }
   }

   private static final void onHit$lambda$39(FastThrowableProjectile this$0, CompoundTag it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.readAdditionalSaveData(it);
   }

   private static final void destroyBlock$lambda$43(FastThrowableProjectile this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.discard();
   }

   private static final Vec3 acceptBallisticState$lambda$47(RocketMotorFlight $motor, double $gravity, double $dragProduct, int step, Vec3 v) {
      Intrinsics.checkNotNullParameter(v, "v");
      return ($motor != null && step >= 1 ? $motor.unstep(step, v) : v).add(0.0, $gravity, 0.0).scale(1.0 / $dragProduct);
   }

   private static final Pair acceptBallisticState$lambda$48(int $tick, Vec3 $position, Vec3 $velocity, FastThrowableProjectile this$0, Function2 $unstep, int k) {
      Intrinsics.checkNotNullParameter($position, "$position");
      Intrinsics.checkNotNullParameter($velocity, "$velocity");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($unstep, "$unstep");
      return BallisticSync.INSTANCE
         .alignAt($tick, k, $position, $velocity, (Function2<? super Integer, ? super Vec3, ? extends Vec3>)(new Function2<Integer, Vec3, Vec3>(this$0) {
            public final Vec3 invoke(int p0, Vec3 p1) {
               Intrinsics.checkNotNullParameter(p1, "p1");
               return ((FastThrowableProjectile)this.receiver).ballisticStepAt(p0, p1);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2) {
               return this.invoke(((Number)p1).intValue(), (Vec3)p2);
            }
         }), $unstep);
   }

   private static final Vec3 acceptBallisticState$lambda$49(Function1 $pathAt, int it) {
      Intrinsics.checkNotNullParameter($pathAt, "$pathAt");
      Pair var10000 = (Pair)$pathAt.invoke(it);
      return var10000 != null ? (Vec3)var10000.getFirst() : null;
   }

   private static final Vec3 snapBallistic$lambda$50(Function1 $pathAt, int it) {
      Intrinsics.checkNotNullParameter($pathAt, "$pathAt");
      Pair var10000 = (Pair)$pathAt.invoke(it);
      return var10000 != null ? (Vec3)var10000.getFirst() : null;
   }

   private static final Pair lerpTo$lambda$51(int it) {
      return null;
   }

   private static final void playFlySound$lambda$55(FastThrowableProjectile it) {
      Intrinsics.checkNotNullParameter(it, "it");
   }

   private static final void playCoastSound$lambda$56(FastThrowableProjectile it) {
      Intrinsics.checkNotNullParameter(it, "it");
   }

   private static final void playNearFlySound$lambda$57(FastThrowableProjectile it) {
      Intrinsics.checkNotNullParameter(it, "it");
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Consumer<FastThrowableProjectile> getPlayFlySound() {
         return FastThrowableProjectile.playFlySound;
      }

      public final void setPlayFlySound(@NotNull Consumer<FastThrowableProjectile> var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         FastThrowableProjectile.playFlySound = <set-?>;
      }

      @NotNull
      public final Consumer<FastThrowableProjectile> getPlayCoastSound() {
         return FastThrowableProjectile.playCoastSound;
      }

      public final void setPlayCoastSound(@NotNull Consumer<FastThrowableProjectile> var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         FastThrowableProjectile.playCoastSound = <set-?>;
      }

      @NotNull
      public final Consumer<FastThrowableProjectile> getPlayNearFlySound() {
         return FastThrowableProjectile.playNearFlySound;
      }

      public final void setPlayNearFlySound(@NotNull Consumer<FastThrowableProjectile> var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         FastThrowableProjectile.playNearFlySound = <set-?>;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum MotionSyncMode {
      NONE,
      ENTITY_INTERVAL,
      EVERY_TICK;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<FastThrowableProjectile.MotionSyncMode> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final FastThrowableProjectile.MotionSyncMode[] $values() {
         return new FastThrowableProjectile.MotionSyncMode[]{NONE, ENTITY_INTERVAL, EVERY_TICK};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[ClientImpactState.LingerCheck.values().length];

         try {
            var0[ClientImpactState.LingerCheck.LOST.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[ClientImpactState.LingerCheck.HELD_LONG.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ClientImpactState.LingerCheck.WAITING.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[FastThrowableProjectile.MotionSyncMode.values().length];

         try {
            var0[FastThrowableProjectile.MotionSyncMode.NONE.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[FastThrowableProjectile.MotionSyncMode.EVERY_TICK.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
