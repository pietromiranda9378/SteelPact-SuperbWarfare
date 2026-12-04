package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent;
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import com.atsuishio.superbwarfare.api.projectile.BallisticArrival;
import com.atsuishio.superbwarfare.api.projectile.BallisticSync;
import com.atsuishio.superbwarfare.api.projectile.BulletHitBox;
import com.atsuishio.superbwarfare.api.projectile.ClientFlightPresentation;
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactClip;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval;
import com.atsuishio.superbwarfare.api.projectile.ClientImpactState;
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock;
import com.atsuishio.superbwarfare.api.projectile.ContactEase;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep;
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import com.atsuishio.superbwarfare.api.projectile.PresentationClock;
import com.atsuishio.superbwarfare.api.projectile.PresentationReport;
import com.atsuishio.superbwarfare.api.projectile.PresentedImpact;
import com.atsuishio.superbwarfare.api.projectile.PresentedRound;
import com.atsuishio.superbwarfare.api.projectile.ProfiledProjectile;
import com.atsuishio.superbwarfare.api.projectile.ProjectileClearTerrain;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileCollision;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.SequencedProjectile;
import com.atsuishio.superbwarfare.api.projectile.ServerImpactLookahead;
import com.atsuishio.superbwarfare.api.projectile.ServerTickClock;
import com.atsuishio.superbwarfare.api.projectile.ServerTimeEstimate;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.api.projectile.StallHold;
import com.atsuishio.superbwarfare.api.projectile.StallHoldReport;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentationOutcome;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentations;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResolver;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponDamagePolicy;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.particle.BulletDecalOption;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.client.particle.ImpactDebrisOption;
import com.atsuishio.superbwarfare.config.server.ProjectileConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.diagnostics.ProjectileHitDiagnostics;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.weapon.BeastItem;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage;
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.atsuishio.superbwarfare.world.phys.EntityResult;
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult;
import com.atsuishio.superbwarfare.world.phys.ProjectileContact;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import com.atsuishio.superbwarfare.world.phys.ProjectileSweepTraversal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ProjectileEntity
   extends Projectile
   implements CustomSyncMotionEntity,
   ExplosiveProjectile,
   IEntityAdditionalSpawnData,
   ProfiledProjectile,
   SequencedProjectile,
   ProjectileImpactDamagePolicy,
   FarProjectileAccess,
   SmoothedBallisticProjectile,
   ClientFlownImpact,
   PairedGunImpact.Carrier {
   @NotNull
   public static final ProjectileEntity.Companion Companion = new ProjectileEntity.Companion(null);
   @Nullable
   private PairedGunImpact.Group gunGroup;
   @Nullable
   private ResourceLocation _projectileProfileId;
   @Nullable
   private ResolvedProjectileProfile _resolvedProjectileProfile;
   private long _projectileShotSequence;
   @Nullable
   private EntityDimensions _projectileDimensions;
   @Nullable
   private ProjectileImpactResult activeImpactResult;
   private boolean lastImpactPassed;
   private boolean lastImpactStopsTraversal;
   private boolean tntDetonated;
   private boolean impactShrapnel;
   @Nullable
   private Vec3 ballisticStartPosition;
   @NotNull
   private Vec3 ballisticStartVelocity;
   @Nullable
   private Vec3 ballisticExpectedVelocity;
   private boolean ballisticEnteredWater;
   @NotNull
   private final BallisticSync.Correction ballisticCorrection;
   private boolean ballisticSpawned;
   @NotNull
   private final ClientImpactState clientImpact;
   private int clipShooterId;
   private int clipShooterRootId;
   private boolean contactThisStep;
   @Nullable
   private ServerImpactLookahead.Prediction sentPrediction;
   @Nullable
   private ServerImpactLookahead.Prediction passedPrediction;
   private long lastStepGameTime;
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
   @Nullable
   private Entity shooter;
   private int shooterId;
   private float damage;
   private float headShot;
   private float legShot;
   private boolean beast;
   private boolean isZoom;
   private float bypassArmorRate;
   private float explosionDamage;
   private float explosionRadius;
   @NotNull
   private ProjectileTerrainPayload clientTerrainPayload;
   private int fireLevel;
   private boolean dragonBreath;
   private float knockback;
   private float velocity;
   private boolean forceKnockback;
   private boolean isPenetrating;
   @NotNull
   private final ArrayList<MobEffectInstance> mobEffects;
   @Nullable
   private String gunItemId;
   private float gravity;
   private int life;
   @Nullable
   private Vec3 presentationImpact;
   @NotNull
   private static final String PROJECTILE_DATA_TAG = "SbwProjectileData";
   private static final double IMPACT_DEBRIS_SPEED = 0.26;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> COLOR_R;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> COLOR_G;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> COLOR_B;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> IMPACT_SHRAPNEL;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> IMPACT_SHRAPNEL_LIFE;
   @NotNull
   private static final Predicate<Entity> PROJECTILE_TARGETS = ProjectileEntity::PROJECTILE_TARGETS$lambda$59;
   @NotNull
   private static final Predicate<BlockState> IGNORE_LIST = ProjectileEntity::IGNORE_LIST$lambda$60;
   public static final float DEFAULT_R = 1.0F;
   public static final float DEFAULT_G = 0.87058824F;
   public static final float DEFAULT_B = 0.15294118F;

   public ProjectileEntity(@NotNull EntityType<? extends ProjectileEntity> entityType, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(entityType, "entityType");
      Intrinsics.checkNotNullParameter(level, "level");
      super(entityType, level);
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.ballisticStartVelocity = var10001;
      this.ballisticCorrection = new BallisticSync.Correction();
      this.clientImpact = new ClientImpactState();
      this.clipShooterId = -1;
      this.clipShooterRootId = -1;
      this.lastStepGameTime = Long.MIN_VALUE;
      this.stallHold = new StallHold();
      this.spawnStep = Integer.MIN_VALUE;
      this.presentedRound = new PresentedRound() {
         @Override
         public Vec3 position() {
            Vec3 var10000 = ProjectileEntity.this.position();
            Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
            return var10000;
         }

         @Override
         public void setPosition(Vec3 position) {
            Intrinsics.checkNotNullParameter(position, "position");
            ProjectileEntity.this.setPos(position);
         }

         @Override
         public int getSteps() {
            return ProjectileEntity.super.tickCount;
         }

         @Override
         public void setSteps(int value) {
            ProjectileEntity.super.tickCount = value;
         }

         @Override
         public boolean getRemoved() {
            return ProjectileEntity.this.isRemoved();
         }

         @Override
         public void step() {
            ProjectileEntity.this.stepOnce();
         }
      };
      this.damage = 1.0F;
      this.headShot = 1.0F;
      this.legShot = 0.5F;
      this.clientTerrainPayload = ProjectileTerrainPayload.EMPTY;
      this.knockback = 0.05F;
      this.velocity = 20.0F;
      this.mobEffects = new ArrayList<>();
      this.gravity = 0.05F;
      this.life = 40;
      super.noCulling = true;
   }

   @Nullable
   @Override
   public PairedGunImpact.Group gunImpactGroup() {
      return this.gunGroup;
   }

   @Override
   public void setGunImpactGroup(@Nullable PairedGunImpact.Group group) {
      this.gunGroup = group;
   }

   @Override
   public double farProjectileExplosionRadius() {
      return Math.max((double)this.explosionRadius, TntBlast.farQueryRadius((Entity)this));
   }

   @Override
   public double farProjectileCollisionPadding() {
      return 3.0;
   }

   @Override
   public boolean farProjectileUsesBulletTtl() {
      return this.fireLevel == 0 && !this.isImpactShrapnel();
   }

   @Override
   public boolean farProjectileUsesLoadedFlight() {
      return this.fireLevel == 0 && !this.isImpactShrapnel();
   }

   @Override
   public int farProjectileLifetimeTicks() {
      return RangesKt.coerceIn(this.fireLevel > 0 ? 10 : this.life, 0, 2399) + 1;
   }

   @Override
   public int farProjectileMaximumLifetimeTicks() {
      return this.farProjectileUsesBulletTtl() ? 160 : 140;
   }

   @Override
   public boolean farProjectileTerminatesNextTick(int currentAge) {
      return currentAge >= (this.fireLevel > 0 ? 10 : this.life);
   }

   private final Vec3 fluidStep(Vec3 velocity, int tick, boolean entersWater, boolean endsInLiquid) {
      Vec3 v = entersWater ? velocity.multiply(0.1, 0.1, 0.1) : velocity;
      Intrinsics.checkNotNull(v);
      v = this.ballisticStepAt(tick, v);
      Vec3 var10000;
      if (endsInLiquid) {
         var10000 = v.multiply(0.75, 0.75, 0.75);
         Intrinsics.checkNotNullExpressionValue(var10000, "multiply(...)");
      } else {
         var10000 = v;
      }

      return var10000;
   }

   private final boolean stepEndsInWaterBlock(Level level, Vec3 from, Vec3 to) {
      BlockHitResult fluid = Companion.rayTraceBlocks(
         level,
         new ClipContext(from, to, Block.COLLIDER, Fluid.ANY, (Entity)this),
         !this.isPenetrating && !this.beast ? Companion.nominalBlockIgnorePredicate() : ProjectileEntity::stepEndsInWaterBlock$lambda$0
      );
      return level.getBlockState(fluid.getBlockPos()).getBlock() == Blocks.WATER;
   }

   @NotNull
   @Override
   public Vec3 ballisticStepThrough(@NotNull Vec3 from, @NotNull Vec3 to, @NotNull Vec3 velocity, int tick, boolean startsInWater) {
      Level level;
      boolean var10003;
      label12: {
         Intrinsics.checkNotNullParameter(from, "from");
         Intrinsics.checkNotNullParameter(to, "to");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         level = this.level();
         if (!startsInWater) {
            Intrinsics.checkNotNull(level);
            if (this.stepEndsInWaterBlock(level, from, to)) {
               var10003 = true;
               break label12;
            }
         }

         var10003 = false;
      }

      Intrinsics.checkNotNull(level);
      return this.fluidStep(velocity, tick, var10003, VectorTool.isInLiquid(level, to));
   }

   @Override
   public boolean touchesWaterAt(@NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(position, "position");
      AABB box = this.getBoundingBox().move(position.subtract(this.position())).deflate(0.001);
      Level level = this.level();
      MutableBlockPos cursor = new MutableBlockPos();
      int x = Mth.floor(box.minX);

      for (int var6 = Mth.ceil(box.maxX); x < var6; x++) {
         int y = Mth.floor(box.minY);

         for (int var8 = Mth.ceil(box.maxY); y < var8; y++) {
            int z = Mth.floor(box.minZ);

            for (int var10 = Mth.ceil(box.maxZ); z < var10; z++) {
               cursor.set(x, y, z);
               FluidState fluid = level.getFluidState((BlockPos)cursor);
               if (fluid.is(FluidTags.WATER) && y + fluid.getHeight((BlockGetter)level, (BlockPos)cursor) >= box.minY) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private final ClientFlightPresentation clientPresentation() {
      ClientFlightPresentation start = this.presentation;
      if (start != null) {
         int $i$a$-let-ProjectileEntity$clientPresentation$1 = 0;
         return start;
      } else if (!this.level().isClientSide || !this.ballisticSpawned || !this.smoothsBallisticFlight()) {
         return null;
      } else if (this.spawnPosition == null) {
         int $i$a$-checkNotNull-ProjectileEntity$clientPresentation$start$1 = 0;
         String var6 = "Client-flown round " + super.stringUUID + " has spawn data but no spawn position";
         throw new IllegalStateException(var6.toString());
      } else {
         Vec3 startx = this.spawnPosition;
         ClientFlightPresentation var2 = new ClientFlightPresentation(this.spawnStep, startx);
         int $i$a$-also-ProjectileEntity$clientPresentation$2 = 0;
         this.presentation = var2;
         return var2;
      }
   }

   private final ClientFlightPresentation requirePresentation(String what) {
      ClientFlightPresentation var10000 = this.clientPresentation();
      if (var10000 == null) {
         int $i$a$-checkNotNull-ProjectileEntity$requirePresentation$1 = 0;
         String var3 = what + " for " + EntityType.getKey(this.getType()) + " " + super.stringUUID + ", which this client does not fly";
         throw new IllegalStateException(var3.toString());
      } else {
         return var10000;
      }
   }

   private final String presentationLabel() {
      return EntityType.getKey(this.getType()) + " " + super.stringUUID + " (client step " + super.tickCount + ")";
   }

   @Nullable
   public final Entity getShooter() {
      if (this.shooter == null) {
         this.shooter = this.getOwner();
         this.shooterId = this.shooter != null ? this.shooter.getId() : 0;
      }

      return this.shooter;
   }

   protected final void setShooter(@Nullable Entity value) {
      this.shooter = value;
      this.shooterId = value != null ? value.getId() : 0;
   }

   public final int getShooterId() {
      return this.shooterId;
   }

   protected final void setShooterId(int var1) {
      this.shooterId = <set-?>;
   }

   public final boolean isZoom() {
      return this.isZoom;
   }

   public final float getBypassArmorRate() {
      return this.bypassArmorRate;
   }

   @NotNull
   public final ProjectileTerrainPayload getClientTerrainPayload$superbwarfare() {
      return this.clientTerrainPayload;
   }

   public final float terrainBlastRadius$superbwarfare() {
      return this.explosionRadius;
   }

   public final boolean isPenetrating() {
      return this.isPenetrating;
   }

   public final void setPenetrating(boolean var1) {
      this.isPenetrating = <set-?>;
   }

   @Nullable
   public final String getGunItemId() {
      return this.gunItemId;
   }

   public ProjectileEntity(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.PROJECTILE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      this((EntityType<? extends ProjectileEntity>)var10001, level);
   }

   protected void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      PairedGunImpact.saveCompanion(this, compound);
      ProjectileProfiles.writeAdditionalSaveData(this, compound);
      CompoundTag projectileData = new CompoundTag();
      projectileData.putInt("Version", 1);
      projectileData.putFloat("Damage", this.damage);
      projectileData.putFloat("HeadShot", this.headShot);
      projectileData.putFloat("LegShot", this.legShot);
      projectileData.putBoolean("Beast", this.beast);
      projectileData.putBoolean("Zoom", this.isZoom);
      projectileData.putFloat("BypassArmorRate", this.bypassArmorRate);
      projectileData.putFloat("ExplosionDamage", this.explosionDamage);
      projectileData.putFloat("ExplosionRadius", this.explosionRadius);
      projectileData.putInt("FireLevel", this.fireLevel);
      projectileData.putBoolean("DragonBreath", this.dragonBreath);
      projectileData.putFloat("Knockback", this.knockback);
      projectileData.putFloat("Velocity", this.velocity);
      projectileData.putBoolean("ForceKnockback", this.forceKnockback);
      projectileData.putBoolean("Penetrating", this.isPenetrating);
      projectileData.putBoolean("ImpactShrapnel", this.isImpactShrapnel());
      projectileData.putBoolean("TntDetonated", this.tntDetonated);
      projectileData.putFloat("Gravity", this.gravity);
      projectileData.putInt("Life", this.life);
      projectileData.putInt("Age", RangesKt.coerceAtLeast(super.tickCount, 0));
      if (this.gunItemId != null) {
         String it = this.gunItemId;
         int $i$a$-let-ProjectileEntity$addAdditionalSaveData$1 = 0;
         projectileData.putString("GunItemId", it);
      }

      ListTag effects = new ListTag();
      Iterable $this$forEach$iv = this.mobEffects;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         MobEffectInstance it = (MobEffectInstance)element$iv;
         int $i$a$-forEach-ProjectileEntity$addAdditionalSaveData$2 = 0;
         effects.add(it.save(new CompoundTag()));
      }

      projectileData.put("MobEffects", (Tag)effects);
      compound.put("SbwProjectileData", (Tag)projectileData);
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      PairedGunImpact.loadCompanion(this, compound);
      ProjectileProfiles.readAdditionalSaveData(this, compound);
      if (compound.contains("SbwProjectileData", 10)) {
         CompoundTag projectileData = compound.getCompound("SbwProjectileData");
         Intrinsics.checkNotNull(projectileData);
         String index = "Damage";
         int tagType$iv = 5;
         int $i$f$readIfPresent = 0;
         boolean present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$1 = 0;
            this.damage = projectileData.getFloat(index);
         }

         index = "HeadShot";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$2 = 0;
            this.headShot = projectileData.getFloat(index);
         }

         index = "LegShot";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$3 = 0;
            this.legShot = projectileData.getFloat(index);
         }

         index = "Beast";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$4 = 0;
            this.beast = projectileData.getBoolean(index);
         }

         index = "Zoom";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$5 = 0;
            this.isZoom = projectileData.getBoolean(index);
         }

         index = "BypassArmorRate";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$6 = 0;
            this.bypassArmorRate = projectileData.getFloat(index);
         }

         index = "ExplosionDamage";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$7 = 0;
            this.explosionDamage = projectileData.getFloat(index);
         }

         index = "ExplosionRadius";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$8 = 0;
            this.explosionRadius = projectileData.getFloat(index);
         }

         index = "FireLevel";
         tagType$iv = 3;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$9 = 0;
            this.fireLevel = projectileData.getInt(index);
         }

         index = "DragonBreath";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$10 = 0;
            this.dragonBreath = projectileData.getBoolean(index);
         }

         index = "Knockback";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$11 = 0;
            this.knockback = projectileData.getFloat(index);
         }

         index = "Velocity";
         tagType$iv = 5;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$12 = 0;
            this.velocity = projectileData.getFloat(index);
         }

         index = "ForceKnockback";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$13 = 0;
            this.forceKnockback = projectileData.getBoolean(index);
         }

         this.tntDetonated = projectileData.getBoolean("TntDetonated");
         index = "Penetrating";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$14 = 0;
            this.isPenetrating = projectileData.getBoolean(index);
         }

         index = "ImpactShrapnel";
         tagType$iv = 1;
         $i$f$readIfPresent = 0;
         present$iv = projectileData.contains(index, tagType$iv);
         if (present$iv) {
            int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$15 = 0;
            this.impactShrapnel = projectileData.getBoolean(index);
            super.entityData.set(IMPACT_SHRAPNEL, this.impactShrapnel);
         }

         if (!this.retireImpactShrapnel()) {
            index = "Gravity";
            tagType$iv = 5;
            $i$f$readIfPresent = 0;
            present$iv = projectileData.contains(index, tagType$iv);
            if (present$iv) {
               int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$16 = 0;
               this.gravity = projectileData.getFloat(index);
            }

            index = "Life";
            tagType$iv = 3;
            $i$f$readIfPresent = 0;
            present$iv = projectileData.contains(index, tagType$iv);
            if (present$iv) {
               int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$17 = 0;
               this.life = projectileData.getInt(index);
            }

            if (this.impactShrapnel) {
               super.entityData.set(IMPACT_SHRAPNEL_LIFE, RangesKt.coerceIn(this.life, 1, 16));
            }

            index = "Age";
            tagType$iv = 3;
            $i$f$readIfPresent = 0;
            present$iv = projectileData.contains(index, tagType$iv);
            if (present$iv) {
               int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$18 = 0;
               super.tickCount = RangesKt.coerceAtLeast(projectileData.getInt(index), 0);
            }

            index = "GunItemId";
            tagType$iv = 8;
            $i$f$readIfPresent = 0;
            present$iv = projectileData.contains(index, tagType$iv);
            if (present$iv) {
               int $i$a$-readIfPresent-ProjectileEntity$readAdditionalSaveData$19 = 0;
               this.gunItemId = projectileData.getString(index);
            }

            if (projectileData.contains("MobEffects", 9)) {
               this.mobEffects.clear();
               ListTag effects = projectileData.getList("MobEffects", 10);
               int indexx = 0;

               for (int var48 = effects.size(); indexx < var48; indexx++) {
                  MobEffectInstance var10000 = MobEffectInstance.load(effects.getCompound(indexx));
                  if (var10000 != null) {
                     MobEffectInstance var85 = var10000;
                     ArrayList it = this.mobEffects;
                     int $i$a$-let-ProjectileEntity$readAdditionalSaveData$20 = 0;
                     it.add(var85);
                  }
               }
            }
         }
      }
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
      ProjectileEntity var10000;
      label12: {
         this._projectileProfileId = id;
         this._resolvedProjectileProfile = profile;
         var10000 = this;
         if (profile != null) {
            ResolvedProjectileCollision var10001 = profile.getCollision();
            if (var10001 != null) {
               ResolvedProjectileCollision it = var10001;
               int $i$a$-let-ProjectileEntity$applyProjectileProfile$1 = 0;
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

   public void writeSpawnData(@NotNull FriendlyByteBuf buffer) {
      int var4;
      label21: {
         Intrinsics.checkNotNullParameter(buffer, "buffer");
         Vec3 motion = this.getDeltaMovement();
         buffer.writeFloat((float)motion.x);
         buffer.writeFloat((float)motion.y);
         buffer.writeFloat((float)motion.z);
         buffer.writeVarInt(super.tickCount);
         buffer.writeFloat(this.gravity);
         buffer.writeVarInt(AircraftRoundConsolidation.weight((Entity)this));
         ProjectileTerrainPayload.Companion.from((Entity)this).writeSpawn$superbwarfare(buffer);
         ProjectileProfiles.writeSpawnData(this, buffer);
         FlightRoundVisuals.writeSpawn((Entity)this, buffer);
         Entity shooter = this.getShooter();
         buffer.writeVarInt(shooter != null ? shooter.getId() : -1);
         if (shooter != null) {
            Entity var10001 = shooter.getRootVehicle();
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
         this.gravity = syncedGravity;
      }

      AircraftRoundConsolidation.mark((Entity)this, additionalData.readVarInt());
      this.ballisticSpawned = true;
      this.clientTerrainPayload = ProjectileTerrainPayload.Companion.readSpawn$superbwarfare(additionalData);
      ProjectileProfiles.readSpawnData(this, additionalData);
      FlightRoundVisuals.readSpawn((Entity)this, additionalData);
      this.clipShooterId = additionalData.readVarInt();
      this.clipShooterRootId = additionalData.readVarInt();
      this.stallHold.anchorAt(super.tickCount, additionalData.readVarLong(), System.nanoTime());
      this.spawnStep = super.tickCount;
      this.spawnPosition = this.position();
      this.setOldPosAndRot();
      BallisticArrival.arrived((Entity)this);
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return this.motionSyncMode() == FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL;
   }

   @NotNull
   @Override
   public Vec3 ballisticStep(@NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return NominalProjectileMotion.afterStep(velocity, this.gravity);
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
               double gravity = this.gravity;
               Function1 unstep = ProjectileEntity::acceptBallisticState$lambda$27;
               Function1 pathAt = ProjectileEntity::acceptBallisticState$lambda$28;
               Pair aligned = BallisticSync.INSTANCE
                  .align(tick, super.tickCount, position, velocity, (Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(this) {
                     public final Vec3 invoke(Vec3 p0) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        return ((ProjectileEntity)this.receiver).ballisticStep(p0);
                     }

                     // $VF: synthetic method
                     // $VF: bridge method
                     public Object invoke(Object p1) {
                        return this.invoke((Vec3)p1);
                     }
                  }), unstep);
               if (aligned == null) {
                  PresentationReport.rebasedFarFromServer((Function0<String>)(new Function0<String>(this) {
                     public final String invoke() {
                        return ((ProjectileEntity)this.receiver).presentationLabel();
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
                     BallisticSync.Correction var16 = this.ballisticCorrection;
                     Vec3 var17 = ((Vec3)aligned.getFirst()).subtract(presentation.getPhysical());
                     Intrinsics.checkNotNullExpressionValue(var17, "subtract(...)");
                     if (!var16.offer(var17, speed)) {
                        this.snapBallistic(presentation, pathAt, aligned);
                     }
                  } else {
                     Vec3 offset = presentation.resume(this.presentedRound, ProjectileEntity::acceptBallisticState$lambda$29);
                     if (offset != null) {
                        BallisticSync.Correction var15 = this.ballisticCorrection;
                        Vec3 var10001 = offset.scale(-1.0);
                        Intrinsics.checkNotNullExpressionValue(var10001, "scale(...)");
                        if (var15.offer(var10001, speed)) {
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

   public final boolean clipsClientVisualTerrain() {
      return !this.isPenetrating && !this.beast;
   }

   private final ClientImpactClip.Contact clientContact(Vec3 from, Vec3 to) {
      Level level = this.level();
      Intrinsics.checkNotNull(level);
      return ClientImpactClip.clip$default(
         level,
         (Entity)this,
         from,
         to,
         this.clipShooterId,
         this.clipShooterRootId,
         this.isPenetrating ? null : ProjectileEntity::clientContact$lambda$30,
         ClientImpactClip.BodyTest.BULLET,
         null,
         256,
         null
      );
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
      int $i$a$-takeIf-ProjectileEntity$clientShooterId$1 = 0;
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
      int $i$a$-takeIf-ProjectileEntity$clientShooterRootVehicleId$1 = 0;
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
         int $i$a$-check-ProjectileEntity$acceptImpactPoint$1 = 0;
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
   public void acceptPredictedContact(int step, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (!this.level().isClientSide) {
         int $i$a$-check-ProjectileEntity$acceptPredictedContact$1 = 0;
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
         int $i$a$-check-ProjectileEntity$withdrawPredictedContact$1 = 0;
         String var3 = "Predicted contacts are presented on the client";
         throw new IllegalStateException(var3.toString());
      } else if (!this.isRemoved()) {
         if (this.clientImpact.withdraw(step)) {
            this.resumePending = true;
         }
      }
   }

   @Override
   public void clientRebaseFlight(int step, @NotNull Vec3 position, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (!this.level().isClientSide) {
         int $i$a$-check-ProjectileEntity$clientRebaseFlight$1 = 0;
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
         int $i$a$-check-ProjectileEntity$clientFarFlightPaused$1 = 0;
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
         int $i$a$-check-ProjectileEntity$clientFarFlightPaused$2 = 0;
         String var2 = "Far-flight pauses are presented on the client";
         throw new IllegalStateException(var2.toString());
      } else {
         return this.clientPresentation() == null
            ? false
            : PresentedImpact.farFlightPaused(this.clientImpact, this.requirePresentation("Far-flight pause state"), this.isRemoved());
      }
   }

   private final void predictContactAhead() {
      Level prediction = this.level();
      ServerLevel var10000 = prediction instanceof ServerLevel ? (ServerLevel)prediction : null;
      if ((prediction instanceof ServerLevel ? (ServerLevel)prediction : null) != null) {
         ServerLevel level = var10000;
         if (!this.isRemoved() && this.smoothsBallisticFlight()) {
            if (ServerTickClock.hasTrackers(level, (Entity)this)) {
               if (!this.beast) {
                  int var7;
                  Entity var10001;
                  SmoothedBallisticProjectile var10002;
                  int var10003;
                  label62: {
                     Entity shooter = this.getShooter();
                     var10001 = (Entity)this;
                     var10002 = this;
                     var10003 = shooter != null ? shooter.getId() : -1;
                     if (shooter != null) {
                        Entity var10004 = shooter.getRootVehicle();
                        if (var10004 != null) {
                           var7 = var10004.getId();
                           break label62;
                        }
                     }

                     var7 = -1;
                  }

                  ServerImpactLookahead.Prediction predictionx = ServerImpactLookahead.predict$default(
                     level,
                     var10001,
                     var10002,
                     var10003,
                     var7,
                     this.isPenetrating ? null : ProjectileEntity::predictContactAhead$lambda$39,
                     ClientImpactClip.BodyTest.BULLET,
                     null,
                     128,
                     null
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

   private final void snapBallistic(
      ClientFlightPresentation presentation,
      Function1<? super Integer, ? extends Pair<? extends Vec3, ? extends Vec3>> pathAt,
      Pair<? extends Vec3, ? extends Vec3> at
   ) {
      this.ballisticCorrection.clear();
      presentation.snap(this.presentedRound, ProjectileEntity::snapBallistic$lambda$40, (Vec3)at.getFirst());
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
      if (!this.ballisticSpawned || !this.level().isClientSide || !this.smoothsBallisticFlight()) {
         super.lerpMotion(x, y, z);
      }
   }

   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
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
               this.snapBallistic(presentation, ProjectileEntity::lerpTo$lambda$41, TuplesKt.to(target, this.getDeltaMovement()));
            }
         }
      } else {
         super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
      }
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      Packet var10000 = NetworkHooks.getEntitySpawningPacket((Entity)this);
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntitySpawningPacket(...)");
      return var10000;
   }

   @Nullable
   protected final EntityResult findEntityOnPath(@NotNull Vec3 startVec, @NotNull Vec3 endVec) {
      Intrinsics.checkNotNullParameter(startVec, "startVec");
      Intrinsics.checkNotNullParameter(endVec, "endVec");
      EntityResult nearest = null;
      List entities = this.level()
         .getEntities((Entity)this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(this.beast ? 3 : 1), PROJECTILE_TARGETS);
      double closestDistance = Double.MAX_VALUE;

      for (Entity entity : entities) {
         if (!Intrinsics.areEqual(entity, this.getShooter())) {
            if (this.getShooter() != null) {
               Entity var10001 = this.getShooter();
               Intrinsics.checkNotNull(var10001);
               if (Intrinsics.areEqual(entity, var10001.getVehicle())) {
                  continue;
               }
            }

            if (this.getShooter() != null) {
               Entity var10000 = entity.getRootVehicle();
               Entity var14 = this.getShooter();
               Intrinsics.checkNotNull(var14);
               if (var10000 == var14.getRootVehicle()) {
                  continue;
               }
            }

            if ((!(entity instanceof TargetEntity) || ((Number)((TargetEntity)entity).getEntityData().get(TargetEntity.DOWN_TIME)).intValue() <= 0)
               && (
                  !(entity instanceof DPSGeneratorEntity)
                     || ((Number)((DPSGeneratorEntity)entity).getEntityData().get(DPSGeneratorEntity.DOWN_TIME)).intValue() <= 0
               )) {
               Intrinsics.checkNotNull(entity);
               EntityResult var13 = this.getHitResult(entity, startVec, endVec);
               if (var13 != null) {
                  EntityResult result = var13;
                  Vec3 hitPos = result.getHitPos();
                  double distanceToHit = startVec.distanceTo(hitPos);
                  if (distanceToHit < closestDistance) {
                     nearest = result;
                     closestDistance = distanceToHit;
                  }
               }
            }
         }
      }

      return nearest;
   }

   @NotNull
   protected final List<EntityResult> findEntitiesOnPath(@NotNull Vec3 startVec, @NotNull Vec3 endVec) {
      Intrinsics.checkNotNullParameter(startVec, "startVec");
      Intrinsics.checkNotNullParameter(endVec, "endVec");
      List hitEntities = new ArrayList();

      for (Entity entity : this.level()
         .getEntities((Entity)this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0), PROJECTILE_TARGETS)) {
         if (this.getShooter() != null) {
            if (entity == this.getShooter()) {
               continue;
            }

            Entity var10001 = this.getShooter();
            Intrinsics.checkNotNull(var10001);
            if (entity == var10001.getVehicle()) {
               continue;
            }
         }

         Intrinsics.checkNotNull(entity);
         EntityResult var10000 = this.getHitResult(entity, startVec, endVec);
         if (var10000 != null) {
            EntityResult result = var10000;
            if (entity.getVehicle() != null && this.getShooter() != null) {
               Entity var8 = entity.getVehicle();
               Entity var9 = this.getShooter();
               Intrinsics.checkNotNull(var9);
               if (var8 == var9.getVehicle()) {
                  continue;
               }
            }

            hitEntities.add(result);
         }
      }

      return hitEntities;
   }

   private final EntityResult getHitResult(Entity entity, Vec3 startVec, Vec3 endVec) {
      Vec3 hitPos = null;
      OBB.Part hitPart = null;
      if (!this.level().isClientSide && entity instanceof ProjectileCollisionTarget && ((ProjectileCollisionTarget)entity).usesDetailedProjectileCollision()) {
         ProjectileCollisionTarget.Hit var16 = ProjectileHitDiagnostics.query(
            (Entity)this,
            entity,
            "bullet_detailed",
            startVec,
            endVec,
            ProjectileCollisionQueries.loadedPartHit(
               (Entity)this,
               startVec,
               endVec,
               (Function2<? super Vec3, ? super Vec3, ProjectileCollisionTarget.Hit>)(new Function2<Vec3, Vec3, ProjectileCollisionTarget.Hit>(entity) {
                  public final ProjectileCollisionTarget.Hit invoke(Vec3 p0, Vec3 p1) {
                     return ((ProjectileCollisionTarget)this.receiver).clipProjectile(p0, p1);
                  }

                  // $VF: synthetic method
                  // $VF: bridge method
                  public Object invoke(Object p1, Object p2) {
                     return this.invoke((Vec3)p1, (Vec3)p2);
                  }
               })
            )
         );
         if (var16 == null) {
            return null;
         }

         ProjectileCollisionTarget.Hit hit = var16;
         hitPos = hit.point();
         hitPart = hit.part();
      } else if (entity instanceof WireGuideMissileEntity && !(this instanceof WireGuideMissileEntity)) {
         hitPos = ProjectileCollisionQueries.loadedPointHit((Entity)this, startVec, endVec, ProjectileEntity::getHitResult$lambda$42);
      } else if (entity instanceof OBBEntity && !((OBBEntity)entity).enableAABB()) {
         List boxes = ((OBBEntity)entity).getOBBs();
         ProjectileCollisionTarget.Hit var10000 = ProjectileHitDiagnostics.query(
            (Entity)this,
            entity,
            "bullet_obb",
            startVec,
            endVec,
            ProjectileCollisionQueries.loadedPartHit((Entity)this, startVec, endVec, ProjectileEntity::getHitResult$lambda$43)
         );
         if (var10000 == null) {
            return null;
         }

         ProjectileCollisionTarget.Hit hit = var10000;
         hitPos = hit.point();
         hitPart = hit.part();
      } else {
         AABB boundingBox = BulletHitBox.step(entity, this.getShooter());
         if (this.beast) {
            boundingBox = boundingBox.inflate(3.0);
         }

         hitPos = ProjectileCollisionQueries.loadedBoxHit((Entity)this, boundingBox, startVec, endVec, false);
      }

      if (hitPos == null) {
         return null;
      } else {
         Vec3 hitBoxPos = hitPos.subtract(entity.position());
         boolean headshot = false;
         boolean legShot = false;
         float eyeHeight = entity.getEyeHeight();
         float bodyHeight = entity.getBbHeight();
         if (eyeHeight - 0.25 < hitBoxPos.y && hitBoxPos.y < eyeHeight + 0.3 && entity instanceof LivingEntity) {
            headshot = true;
         }

         if (hitBoxPos.y < 0.33 * bodyHeight && entity instanceof LivingEntity) {
            legShot = true;
         }

         return new EntityResult(entity, hitPos, headshot, legShot, hitPart);
      }
   }

   protected void defineSynchedData() {
      super.entityData.define(COLOR_R, 1.0F);
      super.entityData.define(COLOR_G, 0.87058824F);
      super.entityData.define(COLOR_B, 0.15294118F);
      super.entityData.define(IMPACT_SHRAPNEL, false);
      super.entityData.define(IMPACT_SHRAPNEL_LIFE, 0);
   }

   public void remove(@NotNull RemovalReason reason) {
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (!PairedGunImpact.deferRemoval((Entity)this, reason)) {
         if (!this.level().isClientSide
            || !this.smoothsBallisticFlight()
            || FarProjectileSimulation.isBelowBedrock((Entity)this)
            || reason != RemovalReason.DISCARDED && reason != RemovalReason.KILLED) {
            if (!this.level().isClientSide && !PairedGunImpact.isAdditional((Entity)this)) {
               FlightRoundVisuals.end((Entity)this, this.presentationImpact);
               Vec3 impact = this.presentationImpact;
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

   public void tick() {
      if (!this.retireImpactShrapnel()) {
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
               int $i$a$-let-ProjectileEntity$tick$smoothed$1 = 0;
               var11 = this.stallHold.serverStepAt(it, now);
            } else {
               var11 = null;
            }

            Double smoothed = var11;
            presentation.setStopAhead(this.clientImpact.stopAhead());
            presentation.tick(
               this.presentedRound, smoothed, newest, rate, this.clientImpact.getPendingFinalStep(), (Function0<String>)(new Function0<String>(this) {
                  public final String invoke() {
                     return ((ProjectileEntity)this.receiver).presentationLabel();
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
   }

   private final void stepOnce() {
      if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         this.discard();
      } else {
         if (!this.level().isClientSide) {
            FlightRoundVisuals.beginStep((Entity)this);
         }

         super.tick();
         this.updateHeading();
         Vec3 vec = this.getDeltaMovement();
         Level level = this.level();
         boolean startsInWater = this.isInWater();
         Vec3 flownFrom = null;
         Vec3 flownTo = null;
         if (!level.isClientSide()) {
            Vec3 startVec;
            Vec3 endVec;
            boolean var37;
            label217: {
               this.ballisticStartPosition = this.position();
               this.ballisticStartVelocity = vec;
               this.ballisticExpectedVelocity = null;
               this.contactThisStep = false;
               startVec = this.position();
               endVec = startVec.add(this.getDeltaMovement());
               if (level instanceof ServerLevel && ProjectileCollisionQueries.inScope(level)) {
                  ServerLevel var10000 = (ServerLevel)level;
                  Intrinsics.checkNotNull(startVec);
                  Intrinsics.checkNotNull(endVec);
                  if (ProjectileClearTerrain.isClear(var10000, startVec, endVec)) {
                     var37 = true;
                     break label217;
                  }
               }

               var37 = false;
            }

            boolean clearTerrain = var37;
            BlockHitResult var39;
            if (clearTerrain) {
               var39 = NativeProjectileSweep.miss(startVec, endVec);
            } else if (!this.isPenetrating && !this.beast) {
               ProjectileEntity.Companion var40 = Companion;
               Intrinsics.checkNotNull(level);
               var39 = var40.rayTraceNominalBlocks(level, new ClipContext(startVec, endVec, Block.COLLIDER, Fluid.NONE, (Entity)this));
            } else {
               ProjectileEntity.Companion var38 = Companion;
               Intrinsics.checkNotNull(level);
               var39 = var38.rayTraceBlocks(
                  level, new ClipContext(startVec, endVec, Block.COLLIDER, Fluid.NONE, (Entity)this), ProjectileEntity::stepOnce$lambda$45
               );
            }

            BlockHitResult result = var39;
            BlockHitResult var42;
            if (clearTerrain) {
               Intrinsics.checkNotNull(result);
               var42 = result;
            } else {
               ProjectileEntity.Companion var41 = Companion;
               Intrinsics.checkNotNull(level);
               ClipContext var10002 = new ClipContext(startVec, endVec, Block.COLLIDER, Fluid.ANY, (Entity)this);
               Predicate var10003;
               if (this.isPenetrating || this.beast) {
                  var10003 = ProjectileEntity::stepOnce$lambda$46;
               } else if (ProjectileConfig.projectilesBreakBlocks()) {
                  var10003 = IGNORE_LIST.and(ProjectileEntity::stepOnce$lambda$47);
                  Intrinsics.checkNotNullExpressionValue(var10003, "and(...)");
               } else {
                  var10003 = IGNORE_LIST;
               }

               var42 = var41.rayTraceBlocks(level, var10002, var10003);
            }

            BlockHitResult fluidResult = var42;
            this.ballisticEnteredWater = !startsInWater && !clearTerrain && level.getBlockState(fluidResult.getBlockPos()).getBlock() == Blocks.WATER;
            if (result.getType() != Type.MISS) {
               endVec = result.getLocation();
            }

            AABB bounds = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0);
            List var43;
            if (level instanceof ServerLevel && NativeProjectileSweep.bodiesAbsent((ServerLevel)level, bounds)) {
               var43 = CollectionsKt.emptyList();
            } else {
               Intrinsics.checkNotNull(startVec);
               Intrinsics.checkNotNull(endVec);
               List stopAt = this.findEntitiesOnPath(startVec, endVec);
               int $i$a$-also-ProjectileEntity$stepOnce$entityResults$1 = 0;
               if (stopAt.size() > 1) {
                  ProjectileHitSelection.sortFromStart(stopAt, startVec, ProjectileEntity::stepOnce$lambda$49$lambda$48);
               }

               var43 = stopAt;
            }

            List entityResults = var43;
            Intrinsics.checkNotNull(level);
            if (EliteDiagnostics.isEnabled(level)) {
               Entity var44 = (Entity)this;
               Object[] startPos = new Object[]{"start", startVec, "clipped_end", endVec, "block", result.getType(), "contacts", entityResults.size()};
               EliteDiagnostics.record(var44, "hitreg", "bullet_sweep", startPos);
            }

            ProjectileSweepTraversal.visit(entityResults, ProjectileEntity::stepOnce$lambda$50, ProjectileEntity::stepOnce$lambda$51);
            Vec3 var10001 = fluidResult.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            this.onHitWater(var10001, fluidResult);
            this.setPos(this.getX() + vec.x, this.getY() + vec.y, this.getZ() + vec.z);
         } else {
            Vec3 from = this.position();
            Vec3 to = from.add(vec);
            int finalStep = this.clientImpact.getPendingFinalStep();
            Vec3 dueFinal = this.clientImpact.takeDueFinal(super.tickCount);
            if (dueFinal != null) {
               this.clientImpact.noteLinger(ClientServerClock.getLatest());
               this.ballisticCorrection.clear();
               ClientFlightPresentation var45 = this.clientPresentation();
               if (var45 != null) {
                  PresentationClock var46 = var45.getClock();
                  if (var46 != null) {
                     Vec3 var29 = finalStep == super.tickCount ? to : dueFinal;
                     Intrinsics.checkNotNull(var29);
                     var46.contact(finalStep, dueFinal, var29);
                  }
               }
            }

            Vec3 stoppedAt = this.clientImpact.getPoint();
            if (stoppedAt != null) {
               this.setPos(stoppedAt);
            } else {
               ClientImpactClip.Contact var47;
               if (this.ballisticSpawned && this.smoothsBallisticFlight() && !this.beast) {
                  Intrinsics.checkNotNull(from);
                  Intrinsics.checkNotNull(to);
                  var47 = this.clientContact(from, to);
               } else {
                  var47 = null;
               }

               ClientImpactClip.Contact contact = var47;
               Vec3 predicted = this.clientImpact.predictedFor(super.tickCount);
               ClientImpactState var48 = this.clientImpact;
               Intrinsics.checkNotNull(from);
               Vec3 stopAt = var48.nearer(from, contact != null ? contact.point : null, predicted);
               if (stopAt != null) {
                  boolean own;
                  boolean var59;
                  label228: {
                     own = contact != null && stopAt == contact.point;
                     if (own) {
                        Intrinsics.checkNotNull(contact);
                        if (contact.entity != null) {
                           var59 = true;
                           break label228;
                        }
                     }

                     var59 = false;
                  }

                  boolean var10004 = stopAt == predicted;
                  int var10005;
                  if (own) {
                     Intrinsics.checkNotNull(contact);
                     var10005 = contact.entity != null ? contact.entity.getId() : -1;
                  } else {
                     var10005 = -1;
                  }

                  this.clientImpact.stop(stopAt, var59, super.tickCount, var10004, var10005, predicted != null);
                  this.clientImpact.noteLinger(ClientServerClock.getLatest());
                  this.ballisticCorrection.clear();
                  ClientFlightPresentation var49 = this.clientPresentation();
                  if (var49 != null) {
                     PresentationClock var50 = var49.getClock();
                     if (var50 != null) {
                        int var53 = super.tickCount;
                        Intrinsics.checkNotNull(to);
                        var50.contact(var53, stopAt, to);
                     }
                  }

                  this.setPos(stopAt);
               } else {
                  Vec3 blend = this.ballisticCorrection.next();
                  this.setPos(blend == null ? to : to.add(blend));
                  flownFrom = from;
                  flownTo = to;
               }
            }
         }

         if (!this.isRemoved()) {
            if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
               this.discard();
            } else {
               Vec3 var55;
               if (flownFrom != null && flownTo != null && this.smoothsBallisticFlight()) {
                  Intrinsics.checkNotNull(vec);
                  var55 = this.ballisticStepThrough(flownFrom, flownTo, vec, super.tickCount, startsInWater);
               } else {
                  var55 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var55, "getDeltaMovement(...)");
                  var55 = NominalProjectileMotion.afterStep(var55, this.gravity);
               }

               this.setDeltaMovement(var55);
               int effectiveLife = this.fireLevel > 0
                  ? 10
                  : (this.farProjectileUsesBulletTtl() ? Math.min(this.life, ActiveProjectileReduction.effectiveBulletTtlTicks(level)) : this.life);
               if (super.tickCount > effectiveLife) {
                  boolean keepFlying = this.farProjectileUsesBulletTtl()
                     ? false
                     : (level.isClientSide ? this.farProjectileUsesLoadedFlight() : FarProjectileSimulation.ignoresNativeExpiry((Entity)this));
                  if (!keepFlying) {
                     this.discard();
                  }
               }

               if (this.fireLevel > 0 && this.dragonBreath && level instanceof ServerLevel) {
                  double randomPos = super.tickCount * 0.08 * (Math.random() - 0.5);
                  ServerLevel var51 = (ServerLevel)level;
                  SimpleParticleType var56 = ParticleTypes.FLAME;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.FLAME, "FLAME");
                  ParticleTool.sendParticle(
                     var51,
                     (ParticleOptions)var56,
                     (super.xo + this.getX()) / 2 + randomPos,
                     (super.yo + this.getY()) / 2 + randomPos,
                     (super.zo + this.getZ()) / 2 + randomPos,
                     0,
                     this.getDeltaMovement().x,
                     this.getDeltaMovement().y,
                     this.getDeltaMovement().z,
                     Math.max(this.getDeltaMovement().length() - 1.1 * super.tickCount, 0.2),
                     true
                  );
               }

               if (level instanceof ServerLevel) {
                  var55 = this.position();
                  Intrinsics.checkNotNullExpressionValue(var55, "position(...)");
                  boolean endsInLiquid = VectorTool.isInLiquid(level, var55);
                  if (endsInLiquid) {
                     this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, 0.75, 0.75));
                  }

                  Intrinsics.checkNotNull(vec);
                  this.ballisticExpectedVelocity = this.fluidStep(vec, super.tickCount, this.ballisticEnteredWater, endsInLiquid);
                  if (this.isInWater()) {
                     double l = this.getDeltaMovement().length();

                     for (double i = 0.0; i < l; i++) {
                        Vec3 startPos = new Vec3(super.xo, super.yo, super.zo);
                        Vec3 pos = startPos.add(this.getDeltaMovement().normalize().scale(i));
                        ServerLevel var52 = (ServerLevel)level;
                        SimpleParticleType var58 = ParticleTypes.BUBBLE_COLUMN_UP;
                        Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
                        ParticleTool.sendParticle(var52, (ParticleOptions)var58, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.001, true);
                     }
                  }
               }

               if (!this.level().isClientSide) {
                  this.lastStepGameTime = this.level().getGameTime();
                  this.notePassedPrediction();
               }

               this.syncMotion();
               this.predictContactAhead();
               if (!this.level().isClientSide) {
                  FlightRoundVisuals.endStep((Entity)this);
               }
            }
         }
      }
   }

   @Override
   public void syncMotion() {
      if (!this.level().isClientSide) {
         switch (this.motionSyncMode()) {
            case NONE:
               return;
            case ENTITY_INTERVAL:
               Vec3 start = this.ballisticStartPosition;
               this.ballisticStartPosition = null;
               if (this.isRemoved()) {
                  return;
               } else {
                  boolean var10000;
                  label41: {
                     if (start != null) {
                        Vec3 var10001 = this.ballisticStartVelocity;
                        Vec3 var10002 = this.position();
                        Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
                        Vec3 var10003 = this.getDeltaMovement();
                        Intrinsics.checkNotNullExpressionValue(var10003, "getDeltaMovement(...)");
                        if (this.ballisticExpectedVelocity == null) {
                           int $i$a$-checkNotNull-ProjectileEntity$syncMotion$deviated$1 = 0;
                           String var9 = EntityType.getKey(this.getType()) + " step " + super.tickCount + " without its expected velocity";
                           throw new IllegalStateException(var9.toString());
                        }

                        if (!BallisticSync.deviates(start, var10001, var10002, var10003, this.ballisticExpectedVelocity)) {
                           var10000 = false;
                           break label41;
                        }
                     }

                     var10000 = true;
                  }

                  boolean deviated = var10000;
                  ServerImpactLookahead.Prediction passed = this.passedPrediction;
                  this.passedPrediction = null;
                  if (passed != null) {
                     Level var10 = this.level();
                     Intrinsics.checkNotNull(var10, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
                     ServerImpactLookahead.reportWrong((ServerLevel)var10, (Entity)this, passed, this.contactThisStep, deviated, start, null);
                  }

                  if (!deviated && !this.contactThisStep && passed == null && super.tickCount % 10 != 0) {
                     return;
                  }

                  NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.motion_correction", 0, 0, 0, 0, 0L, 62, null);
                  MinecraftUtil.sendPacketToTrackingThis((Entity)this, ClientMotionSyncMessage.Companion.ballistic((Entity)this));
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

   @NotNull
   public FastThrowableProjectile.MotionSyncMode motionSyncMode() {
      return ProjectileProfiles.motionSyncMode(this, FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL);
   }

   protected void onHit(@NotNull HitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.getLocation().y)) {
         this.discard();
      } else {
         PairedGunImpact.contactStarted(this, result);
         if (result instanceof BlockHitResult && ((BlockHitResult)result).getType() == Type.BLOCK) {
            Level var10000 = this.level();
            Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
            ProjectileCollisionQueries.noteBlockContact(var10000, (BlockHitResult)result);
         }

         if (!this.level().isClientSide && result.getType() != Type.MISS) {
            this.contactThisStep = true;
         }

         Vec3 previous = this.presentationImpact;
         this.presentationImpact = result.getLocation();

         try {
            PairedGunImpact.Contact pair = PairedGunImpact.prepare(this, result);
            if (pair == null) {
               this.onHitResolved(result);
            } else {
               PairedGunImpact.resolve(pair, result, ProjectileEntity::onHit$lambda$53, ProjectileEntity::onHit$lambda$54);
            }
         } finally {
            this.presentationImpact = previous;
         }
      }
   }

   private final void onHitResolved(HitResult result) {
      this.lastImpactPassed = false;
      this.lastImpactStopsTraversal = false;
      if (!this.retireImpactShrapnel()) {
         if (result.getType() != Type.MISS) {
            if (result instanceof ExtendedEntityRayTraceResult) {
               Entity entity = ((ExtendedEntityRayTraceResult)result).getEntity();
               if (entity.getId() == this.shooterId) {
                  return;
               }

               if (this.getShooter() instanceof Player) {
                  Entity var10001 = this.getShooter();
                  Intrinsics.checkNotNull(var10001);
                  if (entity.hasIndirectPassenger(var10001)) {
                     return;
                  }
               }

               OBBHitter var10000 = OBBHitter.Companion.getInstance((Entity)this);
               ProjectileContact var32 = new ProjectileContact;
               UUID var10003 = entity.getUUID();
               long var10004 = this.level().getGameTime();
               OBB.Part var10005 = ((ExtendedEntityRayTraceResult)result).getHitPart();
               if (var10005 == null) {
                  var10005 = OBB.Part.EMPTY;
               }

               var32./* $VF: Unable to resugar constructor */<init>(var10003, var10004, var10005);
               var10000.sbw$setProjectileContact(var32);
               if (((ExtendedEntityRayTraceResult)result).getHitPart() != null
                  && this.level() instanceof ServerLevel
                  && !ProjectileImpactPresentations.ownsMaterialAudio((Entity)this)) {
                  this.level()
                     .playSound(
                        null,
                        BlockPos.containing((Position)((ExtendedEntityRayTraceResult)result).getLocation()),
                        (SoundEvent)ModSounds.HIT.get(),
                        SoundSource.PLAYERS,
                        1.0F,
                        1.0F
                     );
               }
            } else {
               OBBHitter.Companion.getInstance((Entity)this).sbw$setProjectileContact(null);
            }

            boolean var25;
            if (result instanceof ExtendedEntityRayTraceResult) {
               var25 = MinecraftUtil.postEvent(new ProjectileHitEvent.HitEntity(this.getShooter(), this, (ExtendedEntityRayTraceResult)result));
            } else if (result instanceof BlockHitResult) {
               BlockPos var10002 = ((BlockHitResult)result).getBlockPos();
               Intrinsics.checkNotNullExpressionValue(var10002, "getBlockPos(...)");
               BlockState var40 = this.level().getBlockState(((BlockHitResult)result).getBlockPos());
               Intrinsics.checkNotNullExpressionValue(var40, "getBlockState(...)");
               Direction var42 = ((BlockHitResult)result).getDirection();
               Intrinsics.checkNotNullExpressionValue(var42, "getDirection(...)");
               Entity var44 = this.getShooter();
               Projectile var10006 = this;
               Vec3 var10007 = ((BlockHitResult)result).getLocation();
               Intrinsics.checkNotNullExpressionValue(var10007, "getLocation(...)");
               var25 = MinecraftUtil.postEvent(new ProjectileHitEvent.HitBlock(var10002, var40, var42, var44, var10006, var10007));
            } else {
               var25 = false;
            }

            boolean legacyEventCancelled = var25;
            if (legacyEventCancelled) {
               this.lastImpactPassed = true;
               this.lastImpactStopsTraversal = this.isRemoved();
            } else {
               ProjectileImpactContext var27;
               if (result instanceof ExtendedEntityRayTraceResult) {
                  Entity var26 = this.getShooter();
                  Projectile var33 = this;
                  Entity var36 = ((ExtendedEntityRayTraceResult)result).getEntity();
                  Vec3 var41 = ((ExtendedEntityRayTraceResult)result).getLocation();
                  RegistryAccess var43 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var43, "registryAccess(...)");
                  var27 = ProjectileImpactContext.entity(var26, var33, var36, var41, ModDamageTypes.causeGunFireDamage(var43, (Entity)this, this.getShooter()));
               } else {
                  var27 = result instanceof BlockHitResult
                     ? ProjectileImpactContext.block(
                        this.getShooter(),
                        this,
                        ((BlockHitResult)result).getLocation(),
                        ((BlockHitResult)result).getBlockPos(),
                        this.level().getBlockState(((BlockHitResult)result).getBlockPos()),
                        ((BlockHitResult)result).getDirection()
                     )
                     : null;
               }

               label297: {
                  ProjectileImpactContext context = var27;
                  if (context != null) {
                     int $i$a$-let-ProjectileEntity$onHitResolved$resolution$1 = 0;
                     var28 = ProjectileImpactResolver.resolve(context);
                     if (var28 != null) {
                        break label297;
                     }
                  }

                  var28 = ProjectileImpactResult.defaultResult();
               }

               ProjectileImpactResult resolution = var28;
               if (!resolution.continuesDefaultPipeline()) {
                  this.lastImpactPassed = resolution.getDisposition() == ProjectileImpactDisposition.PASS;
                  this.lastImpactStopsTraversal = ProjectileSweepTraversal.stops(resolution);
                  if (resolution.consumesProjectile()) {
                     if (!this.tntDetonated
                        && TntBlast.active((Entity)this)
                        && resolution.getPresentationOutcome() != ProjectileImpactPresentationOutcome.RICOCHET) {
                        this.activeImpactResult = resolution;

                        try {
                           Entity var35 = (Entity)this;
                           Vec3 var39 = result.getLocation();
                           Intrinsics.checkNotNullExpressionValue(var39, "getLocation(...)");
                           this.explosionBullet(var35, var39);
                        } finally {
                           this.activeImpactResult = null;
                        }
                     }

                     this.discard();
                  }
               } else {
                  Float var29 = resolution.getResidualDamage();
                  if (var29 != null) {
                     float it = var29.floatValue();
                     int $i$a$-let-ProjectileEntity$onHitResolved$1 = 0;
                     this.damage = it;
                  }

                  Float var30 = resolution.getResidualExplosionDamage();
                  if (var30 != null) {
                     float it = var30.floatValue();
                     int $i$a$-let-ProjectileEntity$onHitResolved$2 = 0;
                     this.explosionDamage = it;
                  }

                  Float var31 = resolution.getResidualExplosionRadius();
                  if (var31 != null) {
                     float it = var31.floatValue();
                     int $i$a$-let-ProjectileEntity$onHitResolved$3 = 0;
                     this.explosionRadius = it;
                  }

                  this.activeImpactResult = resolution;

                  try {
                     if (result instanceof BlockHitResult) {
                        Level level = this.level();
                        if (((BlockHitResult)result).getType() == Type.MISS) {
                           return;
                        }

                        BlockPos resultPos = ((BlockHitResult)result).getBlockPos();
                        BlockState state = level.getBlockState(resultPos);
                        SoundEvent event = state.getBlock().getSoundType(state, (LevelReader)level, resultPos, (Entity)this).getBreakSound();
                        if (!PairedGunImpact.isAdditional((Entity)this) && !resolution.suppressesDefaultVisuals()) {
                           level.playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, 1.0F, 1.0F);
                        }

                        Vec3 hitVec = result.getLocation();
                        Intrinsics.checkNotNull(hitVec);
                        this.onHitBlock(hitVec, (BlockHitResult)result);
                        Intrinsics.checkNotNull(resolution);
                        if (this.shouldExplode(resolution)) {
                           this.explosionBullet((Entity)this, hitVec);
                        }
                     }

                     if (result instanceof ExtendedEntityRayTraceResult) {
                        Entity entityx = ((ExtendedEntityRayTraceResult)result).getEntity();
                        Intrinsics.checkNotNull(entityx);
                        Vec3 var37 = ((ExtendedEntityRayTraceResult)result).getLocation();
                        Intrinsics.checkNotNullExpressionValue(var37, "getLocation(...)");
                        this.emitDefaultEntityImpactParticles(entityx, var37);
                        Intrinsics.checkNotNull(resolution);
                        if (this.shouldExplode(resolution)) {
                           Entity var34 = (Entity)this;
                           var37 = ((ExtendedEntityRayTraceResult)result).getLocation();
                           Intrinsics.checkNotNullExpressionValue(var37, "getLocation(...)");
                           this.explosionBullet(var34, var37);
                        }

                        this.onHitEntity(entityx, (ExtendedEntityRayTraceResult)result);
                        entityx.invulnerableTime = 0;
                     }
                  } finally {
                     this.activeImpactResult = null;
                  }
               }
            }
         }
      }
   }

   private final boolean takeLastImpactPassed() {
      boolean passed = this.lastImpactPassed;
      this.lastImpactPassed = false;
      return passed;
   }

   private final boolean takeLastImpactStopsTraversal() {
      boolean stopsTraversal = this.lastImpactStopsTraversal;
      this.lastImpactStopsTraversal = false;
      return stopsTraversal;
   }

   private final void emitDefaultEntityImpactParticles(Entity entity, Vec3 location) {
      Level level = this.level();
      if (!PairedGunImpact.isAdditional((Entity)this)
         && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true)
         && level instanceof ServerLevel
         && entity instanceof OBBEntity
         && !((OBBEntity)entity).enableAABB()) {
         ServerLevel var10000 = (ServerLevel)level;
         Object var10001 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, location.x, location.y, location.z, 2, 0.0, 0.0, 0.0, 0.2, false);
         var10000 = (ServerLevel)level;
         var10001 = ParticleTypes.SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.SMOKE, "SMOKE");
         ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, location.x, location.y, location.z, 2, 0.0, 0.0, 0.0, 0.01, false);
      }
   }

   private final int getRings(Direction direction, Vec3 hitVec) {
      double x = Math.abs(Mth.frac(hitVec.x) - 0.5);
      double y = Math.abs(Mth.frac(hitVec.y) - 0.5);
      double z = Math.abs(Mth.frac(hitVec.z) - 0.5);
      Axis axis = direction.getAxis();
      double v = axis == Axis.Y ? Math.max(x, z) : (axis == Axis.Z ? Math.max(x, y) : Math.max(y, z));
      return Math.max(1, (int)Math.ceil(10.0 * RangesKt.coerceIn((0.5 - v) / 0.5, 0.0, 1.0)));
   }

   public void recordHitScore(@NotNull Direction direction, @NotNull Vec3 hitVec) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      Entity var10000 = this.getShooter();
      if (var10000 != null) {
         Entity shooter = var10000;
         int score = this.getRings(direction, hitVec);
         double distance = shooter.position().distanceTo(hitVec);
         if (shooter instanceof Player) {
            if (!PairedGunImpact.isAdditional((Entity)this)) {
               ((Player)shooter)
                  .displayClientMessage(
                     (Component)Component.literal(String.valueOf(score))
                        .append((Component)Component.translatable("tips.superbwarfare.shoot.rings"))
                        .append((Component)Component.literal(" " + FormatTool.format1D(distance, "m"))),
                     false
                  );
            }

            if (shooter instanceof ServerPlayer && !PairedGunImpact.isAdditional((Entity)this)) {
               Holder holder = score == 10 ? Holder.direct(ModSounds.HEADSHOT.get()) : Holder.direct(ModSounds.INDICATION.get());
               MinecraftUtil.sendPacketTo(
                  (Player)shooter,
                  new ClientboundSoundPacket(
                     holder,
                     SoundSource.PLAYERS,
                     ((ServerPlayer)shooter).getX(),
                     ((ServerPlayer)shooter).getY(),
                     ((ServerPlayer)shooter).getZ(),
                     1.0F,
                     1.0F,
                     shooter.level().random.nextLong()
                  )
               );
               MinecraftUtil.sendPacketTo((Player)shooter, new ClientIndicatorMessage(score == 10 ? 1 : 0, 5));
            }

            ItemStack stack = ((Player)shooter).getOffhandItem();
            if (stack.is((Item)ModItems.TRANSCRIPT.get())) {
               int size = 10;
               ListTag tags = stack.getOrCreateTag().getList("Scores", 10);
               Queue queue = new ArrayDeque();
               int i = 0;

               for (int newTags = ((Collection)tags).size(); i < newTags; i++) {
                  queue.add(tags.getCompound(i));
               }

               CompoundTag tag = new CompoundTag();
               tag.putInt("Score", score);
               tag.putDouble("Distance", distance);
               queue.offer(tag);

               while (queue.size() > size) {
                  queue.poll();
               }

               ListTag newTags = new ListTag();
               newTags.addAll(queue);
               stack.getOrCreateTag().put("Scores", (Tag)newTags);
            }
         }
      }
   }

   protected final void onHitWater(@NotNull Vec3 location, @NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(result, "result");
      Level level = this.level();
      if (level instanceof ServerLevel) {
         BlockPos pos = result.getBlockPos();
         BlockState state = this.level().getBlockState(pos);
         if (state.getBlock() != Blocks.WATER && state.getBlock() != Blocks.LAVA) {
            return;
         }

         Direction face = result.getDirection();
         Vec3 dir = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ()).add(this.getDeltaMovement().normalize().scale(-0.1));
         if (state.getBlock() == Blocks.WATER) {
            if (!this.isInWater()) {
               CustomCloudOption particleData = new CustomCloudOption(1.0F, 1.0F, 1.0F, 80, 0.5F, 1.0F, false, false);

               for (int i = 0; i < 10; i++) {
                  Intrinsics.checkNotNull(dir);
                  Vec3 vec3 = this.randomVec(dir, 40.0);
                  ParticleTool.sendParticle(
                     (ServerLevel)level,
                     particleData,
                     location.x + 0.12 * i * dir.x,
                     location.y + 0.12 * i * dir.y,
                     location.z + 0.12 * i * dir.z,
                     0,
                     vec3.x,
                     vec3.y,
                     vec3.z,
                     15.0,
                     true
                  );
               }

               ParticleTool.spawnBulletHitWaterParticles(level, location);
               ((ServerLevel)level)
                  .playSound(
                     null,
                     new BlockPos((int)location.x, (int)location.y, (int)location.z),
                     (SoundEvent)ModSounds.HIT_WATER.get(),
                     SoundSource.BLOCKS,
                     1.0F,
                     1.0F
                  );
               double l = this.getDeltaMovement().length();

               for (double i = 0.0; i < l; i++) {
                  Vec3 p = location.add(this.getDeltaMovement().normalize().scale(i));
                  ServerLevel var10000 = (ServerLevel)level;
                  SimpleParticleType var10001 = ParticleTypes.BUBBLE_COLUMN_UP;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
                  ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.001, false);
               }

               this.setDeltaMovement(this.getDeltaMovement().multiply(0.1, 0.1, 0.1));
            }
         } else if (state.getBlock() == Blocks.LAVA && !this.isInLava()) {
            BlockParticleOption particleData = new BlockParticleOption(ParticleTypes.BLOCK, state);

            for (int i = 0; i < 7; i++) {
               Intrinsics.checkNotNull(dir);
               Vec3 vec3 = this.randomVec(dir, 20.0);
               ParticleTool.sendParticle(
                  (ServerLevel)level,
                  (ParticleOptions)particleData,
                  location.x + 0.1 * i * dir.x,
                  location.y + 0.1 * i * dir.y,
                  location.z + 0.1 * i * dir.z,
                  0,
                  vec3.x,
                  vec3.y,
                  vec3.z,
                  10.0,
                  true
               );
            }

            ServerLevel var20 = (ServerLevel)level;
            SimpleParticleType var21 = ParticleTypes.LAVA;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.LAVA, "LAVA");
            ParticleTool.sendParticle(var20, (ParticleOptions)var21, location.x, location.y, location.z, 4, 0.0, 0.0, 0.0, 0.6, true);
            ((ServerLevel)level)
               .playSound(null, new BlockPos((int)location.x, (int)location.y, (int)location.z), SoundEvents.LAVA_POP, SoundSource.BLOCKS, 1.0F, 1.0F);
            this.discard();
         }
      }
   }

   protected final void onHitBlock(@NotNull Vec3 location, @NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(result, "result");
      Level level = this.level();
      if (level instanceof ServerLevel) {
         BlockPos pos = result.getBlockPos();
         Direction face = result.getDirection();
         BlockState state = this.level().getBlockState(pos);
         double vx = face.getStepX();
         double vy = face.getStepY();
         double vz = face.getStepZ();
         Vec3 dir = new Vec3(vx, vy, vz);
         if (this.beast) {
            if (!PairedGunImpact.isAdditional((Entity)this) && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true)) {
               ServerLevel var15 = (ServerLevel)level;
               SimpleParticleType var16 = ParticleTypes.END_ROD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.END_ROD, "END_ROD");
               ParticleTool.sendParticle(var15, (ParticleOptions)var16, location.x, location.y, location.z, 15, 0.1, 0.1, 0.1, 0.05, true);
            }
         } else {
            if (!PairedGunImpact.isAdditional((Entity)this) && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true)) {
               BulletDecalOption var10000;
               if (Intrinsics.areEqual((Float)super.entityData.get(COLOR_R), 1.0F)
                  && Intrinsics.areEqual((Float)super.entityData.get(COLOR_G), 0.87058824F)
                  && Intrinsics.areEqual((Float)super.entityData.get(COLOR_B), 0.15294118F)) {
                  Direction var17 = result.getDirection();
                  Intrinsics.checkNotNullExpressionValue(var17, "getDirection(...)");
                  BlockPos var18 = result.getBlockPos();
                  Intrinsics.checkNotNullExpressionValue(var18, "getBlockPos(...)");
                  var10000 = new BulletDecalOption(var17, var18, 0.0F, 0.0F, 0.0F, 28, null);
               } else {
                  Direction var10002 = result.getDirection();
                  Intrinsics.checkNotNullExpressionValue(var10002, "getDirection(...)");
                  BlockPos var10003 = result.getBlockPos();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getBlockPos(...)");
                  Object var10004 = super.entityData.get(COLOR_R);
                  Intrinsics.checkNotNullExpressionValue(var10004, "get(...)");
                  float var19 = ((Number)var10004).floatValue();
                  Object var10005 = super.entityData.get(COLOR_G);
                  Intrinsics.checkNotNullExpressionValue(var10005, "get(...)");
                  float var20 = ((Number)var10005).floatValue();
                  Object var10006 = super.entityData.get(COLOR_B);
                  Intrinsics.checkNotNullExpressionValue(var10006, "get(...)");
                  var10000 = new BulletDecalOption(var10002, var10003, var19, var20, ((Number)var10006).floatValue());
               }

               BulletDecalOption bulletDecalOption = var10000;
               ParticleTool.sendParticle((ServerLevel)level, bulletDecalOption, location.x, location.y, location.z, 1, 0.0, 0.0, 0.0, 0.0, true);
               ServerLevel var10001 = (ServerLevel)level;
               Intrinsics.checkNotNull(state);
               this.summonVectorParticle(var10001, state, location, dir);
            }

            this.discard();
         }

         if (!PairedGunImpact.isAdditional((Entity)this) && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true)) {
            ((ServerLevel)level)
               .playSound(
                  null, new BlockPos((int)location.x, (int)location.y, (int)location.z), (SoundEvent)ModSounds.LAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F
               );
         }
      }
   }

   public void summonVectorParticle(@NotNull ServerLevel serverLevel, @NotNull BlockState state, @NotNull Vec3 pos, @NotNull Vec3 dir) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(dir, "dir");
      ParticleTool.sendParticle(serverLevel, new ImpactDebrisOption(state, dir, 0.26), pos.x, pos.y, pos.z, 7, 0.05, 0.05, 0.05, 0.0, true);

      for (int i = 0; i < 3; i++) {
         Vec3 vec3 = this.randomVec(dir, 20.0);
         SimpleParticleType var10001 = ParticleTypes.SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.SMOKE, "SMOKE");
         ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 0, vec3.x, vec3.y, vec3.z, 0.05, true);
      }

      SoundType soundType = state.getSoundType();
      if (soundType == SoundType.METAL
         || soundType == SoundType.ANVIL
         || soundType == SoundType.CHAIN
         || soundType == SoundType.COPPER
         || soundType == SoundType.NETHERITE_BLOCK) {
         serverLevel.playSound(null, pos.x, pos.y, pos.z, (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 2.0F, 1.0F);

         for (int i = 0; i < 3; i++) {
            Vec3 vec3 = this.randomVec(dir, 80.0);
            Object var10 = ModParticleTypes.FIRE_STAR.get();
            Intrinsics.checkNotNullExpressionValue(var10, "get(...)");
            ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10, pos.x, pos.y, pos.z, 0, vec3.x, vec3.y, vec3.z, 0.2 + 0.1 * Math.random(), true);
         }
      }
   }

   @NotNull
   public final Vec3 randomVec(@NotNull Vec3 vec3, double spread) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Vec3 var10000 = vec3.normalize()
         .add(super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread));
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   protected final void onHitEntity(@Nullable Entity entity, @NotNull ExtendedEntityRayTraceResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (entity != null) {
         Entity entityx = entity;
         boolean headshot = result.isHeadshot();
         boolean legShot = result.isLegShot();
         if (entity instanceof PartEntity) {
            entityx = ((PartEntity)entity).getParent();
         }

         if (entityx instanceof LivingEntity) {
            if (!PairedGunImpact.isAdditional((Entity)this)) {
               entityx.level()
                  .playSound(
                     null,
                     ((LivingEntity)entityx).getOnPos(),
                     (SoundEvent)ModSounds.MELEE_HIT.get(),
                     SoundSource.PLAYERS,
                     1.0F,
                     (float)(2 * Math.random() - 1) * 0.1F + 1.0F
                  );
            }

            if (this.beast) {
               BeastItem.Companion.beastKill(this.getShooter(), entityx);
               return;
            }
         }

         this.damage = this.damage * (float)RangesKt.coerceIn(this.getDeltaMovement().length() / this.velocity, 0.0, 1.0);
         Entity shooter = this.getShooter();
         if (headshot) {
            if (shooter instanceof ServerPlayer && !PairedGunImpact.isAdditional((Entity)this)) {
               Holder holder = Holder.direct(ModSounds.HEADSHOT.get());
               MinecraftUtil.sendPacketTo(
                  (Player)shooter,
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
               );
               MinecraftUtil.sendPacketTo((Player)shooter, new ClientIndicatorMessage(1, 5));
            }

            this.performOnHit(entityx, this.damage, true, this.knockback);
         } else {
            if (shooter instanceof ServerPlayer && !PairedGunImpact.isAdditional((Entity)this)) {
               Holder holder = Holder.direct(ModSounds.INDICATION.get());
               MinecraftUtil.sendPacketTo(
                  (Player)shooter,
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
               );
               MinecraftUtil.sendPacketTo((Player)shooter, new ClientIndicatorMessage(0, 5));
            }

            if (legShot) {
               if (entityx instanceof LivingEntity) {
                  if (entityx instanceof Player && ((Player)entityx).isCreative()) {
                     return;
                  }

                  if (!entityx.level().isClientSide()) {
                     ((LivingEntity)entityx).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, false));
                  }
               }

               this.damage = this.damage * this.legShot;
            }

            this.performOnHit(entityx, this.damage, false, this.knockback);
         }

         if (!this.mobEffects.isEmpty() && entityx instanceof LivingEntity) {
            Iterator var10000 = this.mobEffects.iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            Iterator var10 = var10000;

            while (var10.hasNext()) {
               var10000 = (Iterator)var10.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               MobEffectInstance instance = (MobEffectInstance)var10000;
               ((LivingEntity)entityx).addEffect(instance, this.getShooter());
            }
         }

         this.discard();
      }
   }

   public void performOnHit(@NotNull Entity entity, float damage, boolean headshot, double knockback) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof LivingEntity) {
         if (this.forceKnockback) {
            Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize();
            entity.addDeltaMovement(vec3.scale(knockback));
            this.performDamage(entity, damage, headshot);
         } else {
            ICustomKnockback iCustomKnockback = ICustomKnockback.Companion.getInstance((LivingEntity)entity);
            iCustomKnockback.superbWarfare$setKnockbackStrength(knockback);
            this.performDamage(entity, damage, headshot);
            iCustomKnockback.superbWarfare$resetKnockbackStrength();
         }
      } else {
         this.performDamage(entity, damage, headshot);
      }
   }

   private final boolean shouldExplode(ProjectileImpactResult resolution) {
      return TntBlast.active((Entity)this) ? !this.tntDetonated : this.explosionDamage > 0.0F && !resolution.suppressesDefaultExplosion();
   }

   protected final void explosionBullet(@NotNull Entity projectile, @NotNull Vec3 hitVec) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      if (!FarProjectileSimulation.isBelowBedrock(this.level(), hitVec.y) && !FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         double kg = TntEquivalents.resolve(projectile);
         if (TntBlast.active(kg)) {
            if (this.tntDetonated) {
               return;
            }

            this.tntDetonated = true;
         }

         new CustomExplosion.Builder(projectile)
            .attacker(this.getShooter())
            .damage(this.explosionDamage)
            .radius(this.explosionRadius)
            .position(hitVec)
            .emitFx(
               !PairedGunImpact.isAdditional((Entity)this) && (this.activeImpactResult != null ? !this.activeImpactResult.suppressesDefaultVisuals() : true)
            )
            .tntEquivalent(kg)
            .explode();
      } else {
         this.discard();
      }
   }

   @Override
   public boolean suppressesNativeVehicleModuleDamage() {
      return this.activeImpactResult != null ? this.activeImpactResult.suppressesNativeModuleDamage() : false;
   }

   @Override
   public void setDamage(float damage) {
      this.damage = damage;
   }

   public final float getDamage() {
      return this.damage;
   }

   public void shoot(@Nullable LivingEntity living, double vecX, double vecY, double vecZ, float velocity, float spread) {
      Vec3 vec3 = new Vec3(vecX, vecY, vecZ)
         .normalize()
         .add(super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread))
         .scale(velocity);
      this.setDeltaMovement(vec3);
      double d0 = vec3.horizontalDistance();
      this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI));
      super.yRotO = this.getYRot();
      super.xRotO = this.getXRot();
   }

   public void updateHeading() {
      double horizontalDistance = this.getDeltaMovement().horizontalDistance();
      this.setYRot((float)(Mth.atan2(this.getDeltaMovement().x(), this.getDeltaMovement().z()) * (180.0 / Math.PI)));
      this.setXRot((float)(Mth.atan2(this.getDeltaMovement().y(), horizontalDistance) * (180.0 / Math.PI)));
      super.yRotO = this.getYRot();
      super.xRotO = this.getXRot();
   }

   private final void performDamage(Entity entity, float damage, boolean isHeadshot) {
      float rate = RangesKt.coerceIn(this.bypassArmorRate, 0.0F, 1.0F);
      float normalDamage = damage * RangesKt.coerceIn(1 - rate, 0.0F, 1.0F);
      float absoluteDamage = damage * RangesKt.coerceIn(rate, 0.0F, 1.0F);
      entity.invulnerableTime = 0;
      float headShotModifier = isHeadshot ? this.headShot : 1.0F;
      if (absoluteDamage > 0.0F) {
         DamageSource var8;
         if (isHeadshot) {
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            var8 = ModDamageTypes.causeGunFireHeadshotAbsoluteDamage(var10001, (Entity)this, this.getShooter());
         } else {
            RegistryAccess var9 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var9, "registryAccess(...)");
            var8 = ModDamageTypes.causeGunFireAbsoluteDamage(var9, (Entity)this, this.getShooter());
         }

         DamageHandlerKt.forceHurt(entity, var8, absoluteDamage * headShotModifier);
         entity.invulnerableTime = 0;
         if (entity instanceof VehicleEntity && this.bypassArmorRate > 1.0F) {
            VehicleEntity var10000 = (VehicleEntity)entity;
            RegistryAccess var10 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10, "registryAccess(...)");
            var10000.hurt(
               ModDamageTypes.causeGunFireAbsoluteDamage(var10, (Entity)this, this.getShooter()),
               (float)(absoluteDamage * (this.bypassArmorRate - 1) * 0.5F * VehicleWeaponDamagePolicy.scale((Entity)this))
            );
         }
      }

      if (normalDamage > 0.0F) {
         DamageSource var12;
         if (isHeadshot) {
            RegistryAccess var11 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var11, "registryAccess(...)");
            var12 = ModDamageTypes.causeGunFireHeadshotDamage(var11, (Entity)this, this.getShooter());
         } else {
            RegistryAccess var13 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var13, "registryAccess(...)");
            var12 = ModDamageTypes.causeGunFireDamage(var13, (Entity)this, this.getShooter());
         }

         DamageHandlerKt.forceHurt(entity, var12, normalDamage * headShotModifier);
         entity.invulnerableTime = 0;
      }
   }

   @Override
   public void setGravity(float gravity) {
      this.gravity = gravity;
   }

   @Override
   public void setExplosionDamage(float explosionDamage) {
      this.explosionDamage = explosionDamage;
   }

   @Override
   public void setExplosionRadius(float radius) {
      this.explosionRadius = radius;
   }

   @NotNull
   public final ProjectileEntity shooter(@Nullable Entity shooter) {
      this.setShooter(shooter);
      this.setOwner(shooter);
      return this;
   }

   @NotNull
   public final ProjectileEntity damage(float damage) {
      this.damage = damage;
      return this;
   }

   @NotNull
   public final ProjectileEntity velocity(float velocity) {
      this.velocity = velocity;
      return this;
   }

   @NotNull
   public final ProjectileEntity headShot(float headShot) {
      this.headShot = headShot;
      return this;
   }

   @NotNull
   public final ProjectileEntity legShot(float legShot) {
      this.legShot = legShot;
      return this;
   }

   @NotNull
   public final ProjectileEntity beast() {
      this.beast = true;
      return this;
   }

   @NotNull
   public final ProjectileEntity fireBullet(int fireLevel, boolean dragonBreath) {
      this.fireLevel = fireLevel;
      this.dragonBreath = dragonBreath;
      return this;
   }

   @NotNull
   public final ProjectileEntity zoom(boolean zoom) {
      this.isZoom = zoom;
      return this;
   }

   @NotNull
   public final ProjectileEntity bypassArmorRate(float bypassArmorRate) {
      this.bypassArmorRate = bypassArmorRate;
      return this;
   }

   @NotNull
   public final ProjectileEntity effect(@NotNull List<? extends MobEffectInstance> mobEffectInstances) {
      Intrinsics.checkNotNullParameter(mobEffectInstances, "mobEffectInstances");
      this.mobEffects.addAll(mobEffectInstances);
      return this;
   }

   @NotNull
   public final float[] tracerRgb() {
      return new float[]{
         ((Number)super.entityData.get(COLOR_R)).floatValue(),
         ((Number)super.entityData.get(COLOR_G)).floatValue(),
         ((Number)super.entityData.get(COLOR_B)).floatValue()
      };
   }

   public final float gravityPerTick() {
      return this.gravity;
   }

   public final int presentationLifetime() {
      return RangesKt.coerceIn(this.fireLevel > 0 ? 11 : this.life + 1, 1, 12000);
   }

   public final void setRGB(@NotNull float[] rgb) {
      Intrinsics.checkNotNullParameter(rgb, "rgb");
      super.entityData.set(COLOR_R, rgb[0]);
      super.entityData.set(COLOR_G, rgb[1]);
      super.entityData.set(COLOR_B, rgb[2]);
   }

   @NotNull
   public final ProjectileEntity knockback(float knockback) {
      this.knockback = knockback;
      return this;
   }

   @NotNull
   public final ProjectileEntity forceKnockback() {
      this.forceKnockback = true;
      return this;
   }

   @NotNull
   public final ProjectileEntity setGunItemId(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      this.gunItemId = stack.getDescriptionId();
      return this;
   }

   @NotNull
   public final ProjectileEntity setGunItemId(@Nullable String id) {
      this.gunItemId = id;
      return this;
   }

   @NotNull
   public final ProjectileEntity markImpactShrapnel() {
      this.impactShrapnel = true;
      super.entityData.set(IMPACT_SHRAPNEL, true);
      super.entityData.set(IMPACT_SHRAPNEL_LIFE, RangesKt.coerceIn(this.life, 1, 16));
      this.retireImpactShrapnel();
      return this;
   }

   private final boolean retireImpactShrapnel() {
      if (!this.level().isClientSide && this.isImpactShrapnel()) {
         this.discard();
         return true;
      } else {
         return false;
      }
   }

   public final boolean isImpactShrapnel() {
      return this.impactShrapnel || super.entityData != null && (Boolean)super.entityData.get(IMPACT_SHRAPNEL);
   }

   public final int impactShrapnelLifetime() {
      Object var10000 = super.entityData.get(IMPACT_SHRAPNEL_LIFE);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return ((Number)var10000).intValue();
   }

   @Override
   public void setLife(int life) {
      this.life = life;
      if (this.isImpactShrapnel()) {
         super.entityData.set(IMPACT_SHRAPNEL_LIFE, RangesKt.coerceIn(life, 1, 16));
      }
   }

   @NotNull
   @Override
   public Vec3 ballisticStepAt(int tick, @NotNull Vec3 velocity) {
      return SmoothedBallisticProjectile.DefaultImpls.ballisticStepAt(this, tick, velocity);
   }

   @Override
   public double contactPassVelocityFactor(@NotNull Entity body, @NotNull Vec3 point, @NotNull Vec3 stepStart, @NotNull Vec3 velocity) {
      return SmoothedBallisticProjectile.DefaultImpls.contactPassVelocityFactor(this, body, point, stepStart, velocity);
   }

   @Override
   public boolean bodiesPassOnStep(int step) {
      return SmoothedBallisticProjectile.DefaultImpls.bodiesPassOnStep(this, step);
   }

   @Override
   public int passedBodyExcludedOn(int step) {
      return SmoothedBallisticProjectile.DefaultImpls.passedBodyExcludedOn(this, step);
   }

   private static final boolean stepEndsInWaterBlock$lambda$0(BlockState it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return true;
   }

   private static final Vec3 acceptBallisticState$lambda$27(double $gravity, Vec3 v) {
      Intrinsics.checkNotNullParameter(v, "v");
      return v.add(0.0, $gravity, 0.0);
   }

   private static final Pair acceptBallisticState$lambda$28(int $tick, Vec3 $position, Vec3 $velocity, ProjectileEntity this$0, Function1 $unstep, int k) {
      Intrinsics.checkNotNullParameter($position, "$position");
      Intrinsics.checkNotNullParameter($velocity, "$velocity");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($unstep, "$unstep");
      return BallisticSync.INSTANCE.align($tick, k, $position, $velocity, (Function1<? super Vec3, ? extends Vec3>)(new Function1<Vec3, Vec3>(this$0) {
         public final Vec3 invoke(Vec3 p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            return ((ProjectileEntity)this.receiver).ballisticStep(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            return this.invoke((Vec3)p1);
         }
      }), $unstep);
   }

   private static final Vec3 acceptBallisticState$lambda$29(Function1 $pathAt, int it) {
      Intrinsics.checkNotNullParameter($pathAt, "$pathAt");
      Pair var10000 = (Pair)$pathAt.invoke(it);
      return var10000 != null ? (Vec3)var10000.getFirst() : null;
   }

   private static final BlockHitResult clientContact$lambda$30(Level $level, ClipContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      ProjectileEntity.Companion var10000 = Companion;
      Intrinsics.checkNotNull($level);
      return var10000.rayTraceNominalBlocks($level, context);
   }

   private static final BlockHitResult predictContactAhead$lambda$39(ServerLevel $level, ClipContext context) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(context, "context");
      return Companion.rayTraceNominalBlocks((Level)$level, context);
   }

   private static final Vec3 snapBallistic$lambda$40(Function1 $pathAt, int it) {
      Intrinsics.checkNotNullParameter($pathAt, "$pathAt");
      Pair var10000 = (Pair)$pathAt.invoke(it);
      return var10000 != null ? (Vec3)var10000.getFirst() : null;
   }

   private static final Pair lerpTo$lambda$41(int it) {
      return null;
   }

   private static final Vec3 getHitResult$lambda$42(Entity $entity, Vec3 from, Vec3 to) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return WireGuideMissileEntity.Companion.preciseInterceptionHitPoint((WireGuideMissileEntity)$entity, from, to);
   }

   private static final ProjectileCollisionTarget.Hit getHitResult$lambda$43(List $boxes, Vec3 from, Vec3 to) {
      Intrinsics.checkNotNullParameter($boxes, "$boxes");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return ProjectileHitSelection.nearestObb($boxes, from, to, 0.0);
   }

   private static final boolean stepOnce$lambda$45(BlockState it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return true;
   }

   private static final boolean stepOnce$lambda$46(BlockState it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return true;
   }

   private static final boolean stepOnce$lambda$47(BlockState input) {
      return !input.is(ModTags.Blocks.BULLET_CAN_DESTROY);
   }

   private static final Vec3 stepOnce$lambda$49$lambda$48(EntityResult it) {
      return it.getHitPos();
   }

   private static final boolean stepOnce$lambda$50(ProjectileEntity this$0, EntityResult entityResult) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(entityResult);
      ExtendedEntityRayTraceResult entityHit = new ExtendedEntityRayTraceResult(entityResult);
      Entity resEntity = entityResult.getEntity();
      Entity shooter = this$0.getShooter();
      if (resEntity instanceof Player && shooter instanceof Player && !((Player)shooter).canHarmPlayer((Player)resEntity)) {
         entityHit = null;
      }

      boolean stopsTraversal = false;
      boolean var10000;
      if (entityHit != null) {
         this$0.onHit((HitResult)entityHit);
         stopsTraversal = this$0.takeLastImpactStopsTraversal();
         var10000 = this$0.takeLastImpactPassed();
      } else {
         var10000 = false;
      }

      boolean passedImpact = var10000;
      if (!stopsTraversal && !this$0.isRemoved()) {
         if (!this$0.beast && !passedImpact) {
            this$0.bypassArmorRate -= 0.2F;
            if (this$0.bypassArmorRate < 0.8F
               && entityHit != null
               && (!(resEntity instanceof TargetEntity) || ((Number)resEntity.getEntityData().get(TargetEntity.DOWN_TIME)).intValue() <= 0)
               && (!(resEntity instanceof DPSGeneratorEntity) || ((Number)resEntity.getEntityData().get(DPSGeneratorEntity.DOWN_TIME)).intValue() <= 0)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static final void stepOnce$lambda$51(ProjectileEntity this$0, BlockHitResult $blockResult) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (!this$0.isRemoved()) {
         Intrinsics.checkNotNull($blockResult);
         this$0.onHit((HitResult)$blockResult);
      }
   }

   private static final void onHit$lambda$53(HitResult $result, Projectile it) {
      Intrinsics.checkNotNullParameter($result, "$result");
      Intrinsics.checkNotNull(it, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity");
      ((ProjectileEntity)it).onHitResolved($result);
   }

   private static final void onHit$lambda$54(ProjectileEntity this$0, CompoundTag it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.readAdditionalSaveData(it);
      this$0.lastImpactPassed = true;
      this$0.lastImpactStopsTraversal = false;
   }

   private static final boolean PROJECTILE_TARGETS$lambda$59(Entity input) {
      return input != null && input.isPickable() && !input.isSpectator() && input.isAlive();
   }

   private static final boolean IGNORE_LIST$lambda$60(BlockState input) {
      Intrinsics.checkNotNullParameter(input, "input");
      return input.is(ModTags.Blocks.BULLET_IGNORE) && !input.is(Blocks.IRON_DOOR) && !input.is(Blocks.IRON_TRAPDOOR);
   }

   @JvmStatic
   @NotNull
   public static final BlockHitResult rayTraceNominalBlocks(@NotNull Level world, @NotNull ClipContext context) {
      return Companion.rayTraceNominalBlocks(world, context);
   }

   @JvmStatic
   @Nullable
   public static final BlockHitResult rayTraceNominalCell(@NotNull Level world, @NotNull ClipContext context, @NotNull BlockPos blockPos) {
      return Companion.rayTraceNominalCell(world, context, blockPos);
   }

   @JvmStatic
   @Nullable
   public static final BlockHitResult rayTraceAcceptedNominalCell$superbwarfare(
      @NotNull Level world, @NotNull ClipContext context, @NotNull BlockPos blockPos, @NotNull BlockState blockState, @NotNull FluidState fluidState
   ) {
      return Companion.rayTraceAcceptedNominalCell$superbwarfare(world, context, blockPos, blockState, fluidState);
   }

   @JvmStatic
   public static final boolean isNominalBlockIgnored(@NotNull BlockState blockState) {
      return Companion.isNominalBlockIgnored(blockState);
   }

   @JvmStatic
   @NotNull
   public static final BlockHitResult rayTraceBlocks(@NotNull Level world, @NotNull ClipContext context, @NotNull Predicate<BlockState> ignorePredicate) {
      return Companion.rayTraceBlocks(world, context, ignorePredicate);
   }

   static {
      EntityDataAccessor var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      COLOR_R = var10000;
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      COLOR_G = var10000;
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      COLOR_B = var10000;
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      IMPACT_SHRAPNEL = var10000;
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      IMPACT_SHRAPNEL_LIFE = var10000;
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final BlockHitResult rayTraceNominalBlocks(@NotNull Level world, @NotNull ClipContext context) {
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(context, "context");
         return this.rayTraceBlocks(world, context, this.nominalBlockIgnorePredicate());
      }

      @JvmStatic
      @Nullable
      public final BlockHitResult rayTraceNominalCell(@NotNull Level world, @NotNull ClipContext context, @NotNull BlockPos blockPos) {
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(context, "context");
         Intrinsics.checkNotNullParameter(blockPos, "blockPos");
         return this.rayTraceCell(world, context, blockPos, this.nominalBlockIgnorePredicate());
      }

      @JvmStatic
      @Nullable
      public final BlockHitResult rayTraceAcceptedNominalCell$superbwarfare(
         @NotNull Level world, @NotNull ClipContext context, @NotNull BlockPos blockPos, @NotNull BlockState blockState, @NotNull FluidState fluidState
      ) {
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(context, "context");
         Intrinsics.checkNotNullParameter(blockPos, "blockPos");
         Intrinsics.checkNotNullParameter(blockState, "blockState");
         Intrinsics.checkNotNullParameter(fluidState, "fluidState");
         return this.clipAcceptedCell(world, context, blockPos, blockState, fluidState);
      }

      @JvmStatic
      public final boolean isNominalBlockIgnored(@NotNull BlockState blockState) {
         Intrinsics.checkNotNullParameter(blockState, "blockState");
         return this.nominalBlockIgnorePredicate().test(blockState);
      }

      private final Predicate<BlockState> nominalBlockIgnorePredicate() {
         Predicate var10000;
         if (ProjectileConfig.projectilesBreakBlocks()) {
            Predicate var1 = ProjectileEntity.IGNORE_LIST.and(ProjectileEntity.Companion::nominalBlockIgnorePredicate$lambda$0);
            Intrinsics.checkNotNull(var1);
            var10000 = var1;
         } else {
            var10000 = ProjectileEntity.IGNORE_LIST;
         }

         return var10000;
      }

      @JvmStatic
      @NotNull
      public final BlockHitResult rayTraceBlocks(@NotNull Level world, @NotNull ClipContext context, @NotNull Predicate<BlockState> ignorePredicate) {
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(context, "context");
         Intrinsics.checkNotNullParameter(ignorePredicate, "ignorePredicate");
         return this.performRayTrace(context, ProjectileEntity.Companion::rayTraceBlocks$lambda$1, ProjectileEntity.Companion::rayTraceBlocks$lambda$2);
      }

      private final BlockHitResult rayTraceCell(Level world, ClipContext context, BlockPos blockPos, Predicate<BlockState> ignorePredicate) {
         BlockState blockState = world.getBlockState(blockPos);
         if (ignorePredicate.test(blockState)) {
            return null;
         } else {
            Intrinsics.checkNotNull(blockState);
            FluidState var10005 = world.getFluidState(blockPos);
            Intrinsics.checkNotNullExpressionValue(var10005, "getFluidState(...)");
            return this.clipAcceptedCell(world, context, blockPos, blockState, var10005);
         }
      }

      private final BlockHitResult clipAcceptedCell(Level world, ClipContext context, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
         BlockHitResult blockResult;
         BlockHitResult fluidResult;
         double var23;
         label26: {
            Vec3 startVec = context.getFrom();
            Vec3 endVec = context.getTo();
            VoxelShape blockShape = context.getBlockShape(blockState, (BlockGetter)world, blockPos);
            blockResult = world.clipWithInteractionOverride(startVec, endVec, blockPos, blockShape, blockState);
            VoxelShape fluidShape = context.getFluidShape(fluidState, (BlockGetter)world, blockPos);
            fluidResult = fluidShape.clip(startVec, endVec, blockPos);
            if (blockResult != null) {
               Vec3 var10000 = blockResult.getLocation();
               if (var10000 != null) {
                  Vec3 var16 = var10000;
                  Vec3 var17 = context.getFrom();
                  int $i$a$-let-ProjectileEntity$Companion$clipAcceptedCell$blockDistance$1 = 0;
                  var23 = var17.distanceToSqr(var16);
                  break label26;
               }
            }

            var23 = Double.MAX_VALUE;
         }

         double blockDistance;
         label21: {
            blockDistance = var23;
            if (fluidResult != null) {
               Vec3 var24 = fluidResult.getLocation();
               if (var24 != null) {
                  Vec3 p0 = var24;
                  Vec3 var22 = context.getFrom();
                  int $i$a$-let-ProjectileEntity$Companion$clipAcceptedCell$fluidDistance$1 = 0;
                  var23 = var22.distanceToSqr(p0);
                  break label21;
               }
            }

            var23 = Double.MAX_VALUE;
         }

         double fluidDistance = var23;
         return blockDistance <= fluidDistance ? blockResult : fluidResult;
      }

      private final <T> T performRayTrace(ClipContext context, BiFunction<ClipContext, BlockPos, T> hitFunction, Function<ClipContext, T> function) {
         Vec3 startVec = context.getFrom();
         Vec3 endVec = context.getTo();
         if (!Intrinsics.areEqual(startVec, endVec)) {
            double startX = Mth.lerp(-1.0E-7, endVec.x, startVec.x);
            double startY = Mth.lerp(-1.0E-7, endVec.y, startVec.y);
            double startZ = Mth.lerp(-1.0E-7, endVec.z, startVec.z);
            double endX = Mth.lerp(-1.0E-7, startVec.x, endVec.x);
            double endY = Mth.lerp(-1.0E-7, startVec.y, endVec.y);
            double endZ = Mth.lerp(-1.0E-7, startVec.z, endVec.z);
            int blockX = Mth.floor(endX);
            int blockY = Mth.floor(endY);
            int blockZ = Mth.floor(endZ);
            MutableBlockPos mutablePos = new MutableBlockPos(blockX, blockY, blockZ);
            Object t = hitFunction.apply(context, mutablePos);
            if (t != null) {
               return (T)t;
            }

            double deltaX = startX - endX;
            double deltaY = startY - endY;
            double deltaZ = startZ - endZ;
            int signX = Mth.sign(deltaX);
            int signY = Mth.sign(deltaY);
            int signZ = Mth.sign(deltaZ);
            double d9 = signX == 0 ? Double.MAX_VALUE : signX / deltaX;
            double d10 = signY == 0 ? Double.MAX_VALUE : signY / deltaY;
            double d11 = signZ == 0 ? Double.MAX_VALUE : signZ / deltaZ;
            double d12 = d9 * (signX > 0 ? 1 - Mth.frac(endX) : Mth.frac(endX));
            double d13 = d10 * (signY > 0 ? 1 - Mth.frac(endY) : Mth.frac(endY));
            double d14 = d11 * (signZ > 0 ? 1 - Mth.frac(endZ) : Mth.frac(endZ));

            while (d12 <= 1.0 || d13 <= 1.0 || d14 <= 1.0) {
               if (d12 < d13) {
                  if (d12 < d14) {
                     blockX += signX;
                     d12 += d9;
                  } else {
                     blockZ += signZ;
                     d14 += d11;
                  }
               } else if (d13 < d14) {
                  blockY += signY;
                  d13 += d10;
               } else {
                  blockZ += signZ;
                  d14 += d11;
               }

               Object t1 = hitFunction.apply(context, mutablePos.set(blockX, blockY, blockZ));
               if (t1 != null) {
                  return (T)t1;
               }
            }
         }

         return (T)function.apply(context);
      }

      private static final boolean nominalBlockIgnorePredicate$lambda$0(BlockState input) {
         return !input.is(ModTags.Blocks.BULLET_CAN_DESTROY);
      }

      private static final BlockHitResult rayTraceBlocks$lambda$1(Level $world, Predicate $ignorePredicate, ClipContext rayTraceContext, BlockPos blockPos) {
         Intrinsics.checkNotNullParameter($world, "$world");
         Intrinsics.checkNotNullParameter($ignorePredicate, "$ignorePredicate");
         Intrinsics.checkNotNullParameter(rayTraceContext, "rayTraceContext");
         Intrinsics.checkNotNullParameter(blockPos, "blockPos");
         return ProjectileEntity.Companion.rayTraceCell($world, rayTraceContext, blockPos, $ignorePredicate);
      }

      private static final BlockHitResult rayTraceBlocks$lambda$2(ClipContext rayTraceContext) {
         Intrinsics.checkNotNullParameter(rayTraceContext, "rayTraceContext");
         Vec3 vec3 = rayTraceContext.getFrom().subtract(rayTraceContext.getTo());
         return BlockHitResult.miss(
            rayTraceContext.getTo(), Direction.getNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing((Position)rayTraceContext.getTo())
         );
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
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
