package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileHitReceipts;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.projectile.GroundVehicleBlastPolicy;
import com.atsuishio.superbwarfare.api.projectile.HeavyWarheadBlastPolicy;
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.WarheadFragmentPolicy;
import com.atsuishio.superbwarfare.api.projectile.WarheadFragments;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.network.message.receive.FireballMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage;
import com.atsuishio.superbwarfare.tools.blast.BlastCylinder;
import com.atsuishio.superbwarfare.tools.blast.BlastDamageLog;
import com.atsuishio.superbwarfare.tools.blast.BlastDistance;
import com.atsuishio.superbwarfare.tools.blast.BlastExposure;
import com.atsuishio.superbwarfare.tools.blast.BlastModel;
import com.atsuishio.superbwarfare.tools.blast.BlastParameters;
import com.atsuishio.superbwarfare.tools.blast.BlastPush;
import com.atsuishio.superbwarfare.tools.blast.BlastRadii;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.atsuishio.superbwarfare.tools.blast.ProjectileExplosionEffects;
import com.atsuishio.superbwarfare.tools.blast.StruckVehicles;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.atsuishio.superbwarfare.tools.blast.VehicleDamageClass;
import com.google.gson.JsonElement;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomExplosion extends Explosion {
   @NotNull
   public static final CustomExplosion.Companion Companion = new CustomExplosion.Companion(null);
   @NotNull
   private final Level level;
   @Nullable
   private final Entity pSource;
   private final float damage;
   private final double x;
   private final double y;
   private final double z;
   private final float radius;
   @NotNull
   private final DamageSource damageSource;
   @NotNull
   private final ExplosionDamageCalculator damageCalculator;
   private int fireTime;
   private float damageMultiplier;
   @Nullable
   private GroundVehicleBlastPolicy activeGroundVehicleBlast;
   @Nullable
   private HeavyWarheadBlastPolicy activeHeavyWarheadBlast;
   @Nullable
   private TntBlast.Plan tntPlan;
   @Nullable
   private WarheadFragmentPolicy.Pattern fragmentPatternOverride;
   @Nullable
   private Vec3 fragmentAxisOverride;
   @Nullable
   private WarheadFragmentPolicy fallbackFragmentPolicy;
   public static final double HE_SHELL_INFANTRY_DAMAGE = 1.3;
   @NotNull
   private static final String AIRCRAFT_SPLASHED = "SbwAircraftSplashed";
   public static final double HE_SHELL_INFANTRY_REACH = 1.25;
   @NotNull
   private static final Set<VehicleType> PUSHED_TYPES;

   public CustomExplosion(
      @NotNull Level level,
      @Nullable Entity pSource,
      @Nullable DamageSource source,
      @Nullable ExplosionDamageCalculator pDamageCalculator,
      float damage,
      double x,
      double y,
      double z,
      float radius,
      @NotNull BlockInteraction pBlockInteraction
   ) {
      super(level, pSource, source, null, x, y, z, radius, false, pBlockInteraction);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pBlockInteraction, "pBlockInteraction");
      this.level = level;
      this.pSource = pSource;
      this.damage = damage;
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.damageMultiplier = 1.0F;
      DamageSource var10001 = source;
      if (source == null) {
         var10001 = this.level.damageSources().explosion(this);
         Intrinsics.checkNotNullExpressionValue(var10001, "explosion(...)");
      }

      this.damageSource = var10001;
      ExplosionDamageCalculator var14 = pDamageCalculator;
      if (pDamageCalculator == null) {
         var14 = new ExplosionDamageCalculator();
      }

      this.damageCalculator = var14;
   }

   @NotNull
   public final CustomExplosion setFragmentPattern(
      @Nullable WarheadFragmentPolicy.Pattern pattern, @Nullable Vec3 axis, @Nullable WarheadFragmentPolicy fallbackPolicy
   ) {
      this.fragmentPatternOverride = pattern;
      this.fragmentAxisOverride = axis;
      this.fallbackFragmentPolicy = fallbackPolicy;
      return this;
   }

   // $VF: synthetic method
   public static CustomExplosion setFragmentPattern$default(
      CustomExplosion var0, WarheadFragmentPolicy.Pattern var1, Vec3 var2, WarheadFragmentPolicy var3, int var4, Object var5
   ) {
      if (var5 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: setFragmentPattern");
      } else {
         if ((var4 & 2) != 0) {
            var2 = null;
         }

         if ((var4 & 4) != 0) {
            var3 = null;
         }

         return var0.setFragmentPattern(var1, var2, var3);
      }
   }

   private final Pair<WarheadFragmentPolicy.Pattern, Vec3> inferredFragmentPatternAndAxis() {
      if (this.fragmentPatternOverride != null) {
         Vec3 var10001 = this.fragmentAxisOverride;
         if (this.fragmentAxisOverride == null) {
            var10001 = this.pSource != null ? this.pSource.getDeltaMovement() : null;
         }

         return TuplesKt.to(this.fragmentPatternOverride, var10001);
      } else if (this.pSource == null) {
         return TuplesKt.to(null, null);
      } else {
         Entity source = this.pSource;
         Vec3 motion = source.getDeltaMovement();
         if (motion.lengthSqr() <= 1.0E-4) {
            return TuplesKt.to(null, null);
         } else {
            WarheadFragmentPolicy.Pattern pattern = !(source instanceof MissileProjectile) && !ExternalMunitionBlasts.isExternal(source)
               ? (!(source instanceof SmallCannonShellEntity) && !(source instanceof CannonShellEntity) ? null : WarheadFragmentPolicy.Pattern.FORWARD_CONE)
               : WarheadFragmentPolicy.Pattern.ANNULAR_ROD;
            return TuplesKt.to(pattern, motion);
         }
      }
   }

   public final boolean ownsGroundVehicleBlast(@NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return this.tntPlan != null
         || this.activeHeavyWarheadBlast != null
         || (this.activeGroundVehicleBlast != null ? this.activeGroundVehicleBlast.appliesTo(entity.getVehicleType()) : false);
   }

   public final boolean usesTntModel() {
      return this.tntPlan != null;
   }

   public final double tntEquivalentKg() {
      return this.tntPlan != null ? this.tntPlan.getKg() : 0.0;
   }

   @NotNull
   public final CustomExplosion setTntPlan(@Nullable TntBlast.Plan plan) {
      this.tntPlan = plan;
      return this;
   }

   public final boolean hasLegacyVehicleBlastDamage() {
      float var1 = this.damage;
      return !Float.isInfinite(var1) && !Float.isNaN(var1) && this.damage > 0.0F;
   }

   public CustomExplosion(
      @NotNull Level pLevel,
      @Nullable Entity pSource,
      float damage,
      double pToBlowX,
      double pToBlowY,
      double pToBlowZ,
      float pRadius,
      @NotNull BlockInteraction pBlockInteraction
   ) {
      this(pLevel, pSource, null, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, pBlockInteraction);
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pBlockInteraction, "pBlockInteraction");
   }

   public CustomExplosion(
      @NotNull Level pLevel,
      @Nullable Entity pSource,
      @Nullable DamageSource source,
      float damage,
      double pToBlowX,
      double pToBlowY,
      double pToBlowZ,
      float pRadius,
      @NotNull BlockInteraction pBlockInteraction
   ) {
      this(pLevel, pSource, source, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, pBlockInteraction);
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      Intrinsics.checkNotNullParameter(pBlockInteraction, "pBlockInteraction");
      ShakeClientMessage.Companion
         .sendToNearbyPlayers(this.level, pToBlowX, pToBlowY, pToBlowZ, 4 * this.radius, 20 + 0.2 * this.radius, 50 + 0.5 * this.radius);
   }

   public CustomExplosion(
      @NotNull Level pLevel,
      @Nullable Entity pSource,
      @Nullable DamageSource source,
      float damage,
      double pToBlowX,
      double pToBlowY,
      double pToBlowZ,
      float pRadius
   ) {
      this(pLevel, pSource, source, null, damage, pToBlowX, pToBlowY, pToBlowZ, pRadius, BlockInteraction.KEEP);
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      ShakeClientMessage.Companion.sendToNearbyPlayers(this.level, pToBlowX, pToBlowY, pToBlowZ, this.radius, 5 + 0.2 * this.radius, 2 + 0.02 * this.radius);
   }

   @NotNull
   public final CustomExplosion setFireTime(int fireTime) {
      this.fireTime = fireTime;
      return this;
   }

   @NotNull
   public final CustomExplosion setDamageMultiplier(float damageMultiplier) {
      this.damageMultiplier = damageMultiplier;
      return this;
   }

   public void explode() {
      TntBlast.Plan diagnosticSubject = this.tntPlan;
      if (diagnosticSubject != null) {
         int $i$a$_let_CustomExplosion$explode$1 = 0;
         this.explodeTnt(diagnosticSubject);
      } else {
         if (ExplosionConfig.explosionsBreakBlocks()) {
            this.level.gameEvent(this.pSource, GameEvent.EXPLODE, new Vec3(this.x, this.y, this.z));
            HashSet set = new HashSet();
            Vec3 center = new Vec3(this.x, this.y, this.z);
            RandomSource random = this.level.random;
            AABB aabb = new AABB(
               this.x - 0.5 * this.radius,
               this.y - 0.5 * this.radius,
               this.z - 0.5 * this.radius,
               this.x + 0.5 * this.radius,
               this.y + 0.5 * this.radius,
               this.z + 0.5 * this.radius
            );
            BlockPos minPos = new BlockPos((int)Math.floor(aabb.minX), (int)Math.floor(aabb.minY), (int)Math.floor(aabb.minZ));
            BlockPos maxPos = new BlockPos((int)Math.floor(aabb.maxX), (int)Math.floor(aabb.maxY), (int)Math.floor(aabb.maxZ));
            BlockPos.betweenClosedStream(minPos, maxPos).forEach(_a0 -> CustomExplosion.explode$lambda$2(tmp0, _a0));
            this.getToBlow().addAll(set);
         }

         Entity var10000 = this.pSource;
         if (this.pSource == null) {
            var10000 = this.damageSource.getDirectEntity();
            if (var10000 == null) {
               var10000 = this.damageSource.getEntity();
            }
         }

         Entity diagnosticSubjectx = var10000;
         boolean diagnostics = diagnosticSubjectx != null && EliteDiagnostics.isEnabled(this.level);
         ResolvedProjectileProfile var88;
         if (this.pSource != null) {
            Entity p0 = this.pSource;
            int $i$a$_let_CustomExplosion$explode$blastProfile$1 = 0;
            var88 = ProjectileProfiles.resolve(p0);
         } else {
            var88 = null;
         }

         ResolvedProjectileProfile blastProfile = var88;
         Object policyFailure = null;
         GroundVehicleBlastPolicy var90;
         if (diagnostics) {
            CustomExplosion var58 = this;

            CustomExplosion $this$explode_u24lambda_u243;
            try {
               $this$explode_u24lambda_u243 = var58;
               int $i$a$_runCatching_CustomExplosion$explode$vehicleBlast$1 = 0;
               $this$explode_u24lambda_u243 = (CustomExplosion)((Object)(GroundVehicleBlastPolicy.Companion.parse(blastProfile)));
            } catch (Throwable var49) {
               $this$explode_u24lambda_u243 = (CustomExplosion)((Object)(ResultKt.createFailure(var49)));
            }

            Throwable var89 = (($this$explode_u24lambda_u243) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$explode_u24lambda_u243)).exception : null);
            if (var89 != null) {
               $this$explode_u24lambda_u243 = var89;
               int $i$a$_onFailure_CustomExplosion$explode$vehicleBlast$2 = 0;
               policyFailure = $this$explode_u24lambda_u243;
            }

            var90 = (GroundVehicleBlastPolicy)((($this$explode_u24lambda_u243) instanceof kotlin.Result.Failure) ? null : $this$explode_u24lambda_u243);
         } else {
            var90 = GroundVehicleBlastPolicy.Companion.from(blastProfile);
         }

         GroundVehicleBlastPolicy vehicleBlast = var90;
         this.activeGroundVehicleBlast = vehicleBlast;
         HeavyWarheadBlastPolicy heavyBlast = HeavyWarheadBlastPolicy.Companion.from(blastProfile);
         this.activeHeavyWarheadBlast = heavyBlast;
         if (diagnostics) {
            Object[] var64;
            String var100;
            label394: {
               Intrinsics.checkNotNull(diagnosticSubjectx);
               var64 = new Object[28];
               var64[0] = "source_uuid";
               var64[1] = this.pSource != null ? this.pSource.getUUID() : null;
               var64[2] = "damage_direct_uuid";
               Entity var10005 = this.damageSource.getDirectEntity();
               var64[3] = var10005 != null ? var10005.getUUID() : null;
               var64[4] = "attacker_uuid";
               Entity var97 = this.damageSource.getEntity();
               var64[5] = var97 != null ? var97.getUUID() : null;
               var64[6] = "profile";
               var64[7] = blastProfile != null ? blastProfile.getId() : null;
               var64[8] = "extension";
               if (blastProfile != null) {
                  JsonElement var98 = blastProfile.extension(GroundVehicleBlastPolicy.Companion.getID());
                  if (var98 != null) {
                     var100 = var98.toString();
                     if (var100 != null) {
                        var100 = StringsKt.take(var100, 1024);
                        break label394;
                     }
                  }
               }

               var100 = null;
            }

            label387: {
               var64[9] = var100;
               var64[10] = "policy_resolved";
               var64[11] = vehicleBlast != null;
               var64[12] = "inner";
               var64[13] = vehicleBlast != null ? vehicleBlast.getInnerRadius() : null;
               var64[14] = "outer";
               var64[15] = vehicleBlast != null ? vehicleBlast.getOuterRadius() : null;
               var64[16] = "edge_damage";
               var64[17] = vehicleBlast != null ? vehicleBlast.getEdgeDamage() : null;
               var64[18] = "parser_exception";
               if (policyFailure != null) {
                  Class var101 = policyFailure.getClass();
                  if (var101 != null) {
                     var100 = var101.getName();
                     break label387;
                  }
               }

               var100 = null;
            }

            label382: {
               var64[19] = var100;
               var64[20] = "parser_message";
               if (policyFailure != null) {
                  var100 = policyFailure.getMessage();
                  if (var100 != null) {
                     var100 = StringsKt.take(var100, 512);
                     break label382;
                  }
               }

               var100 = null;
            }

            var64[21] = var100;
            var64[22] = "raw_damage";
            var64[23] = this.damage;
            var64[24] = "raw_radius";
            var64[25] = this.radius;
            var64[26] = "position";
            var64[27] = new Vec3(this.x, this.y, this.z);
            EliteDiagnostics.record(diagnosticSubjectx, "ground_vehicle_blast", "POLICY", var64);
         }

         WarheadFragmentPolicy var91 = WarheadFragmentPolicy.Companion.from(blastProfile);
         if (var91 == null) {
            var91 = this.fallbackFragmentPolicy;
         }

         WarheadFragmentPolicy fragmentPolicy = var91;
         float var67 = this.radius * 2;
         float var10 = vehicleBlast != null ? (float)vehicleBlast.getOuterRadius() : 0.0F;
         float x0 = heavyBlast != null ? (float)heavyBlast.getOuterRadius() : 0.0F;
         float diameter = Math.max(var67, Math.max(var10, x0));
         double var69 = diameter;
         double y0 = fragmentPolicy != null ? fragmentPolicy.getRange() : 0.0;
         double queryRadius = Math.max(var69, y0);
         int x0x = Mth.floor(this.x - queryRadius - 1);
         int x1 = Mth.floor(this.x + queryRadius + 1);
         int y0x = Mth.floor(this.y - queryRadius - 1);
         int y1 = Mth.floor(this.y + queryRadius + 1);
         int z0 = Mth.floor(this.z - queryRadius - 1);
         int z1 = Mth.floor(this.z + queryRadius + 1);
         List list = this.level.getEntities(this.pSource, new AABB(x0x, y0x, z0, x1, y1, z1));
         int candidatesBeforeEvent = diagnostics ? list.size() : 0;
         Level var92 = this.level;
         Explosion var10001 = this;
         Intrinsics.checkNotNull(list);
         ProjectileExplosionEffects.detonate(var92, var10001, list, queryRadius);
         Vec3 position = new Vec3(this.x, this.y, this.z);
         if (diagnostics) {
            Intrinsics.checkNotNull(diagnosticSubjectx);
            Object[] var20 = new Object[]{
               "source_uuid",
               this.pSource != null ? this.pSource.getUUID() : null,
               "profile",
               blastProfile != null ? blastProfile.getId() : null,
               "query_radius",
               diameter,
               "candidates_before_event",
               candidatesBeforeEvent,
               "candidates_after_event",
               list.size()
            };
            EliteDiagnostics.record(diagnosticSubjectx, "ground_vehicle_blast", "QUERY", var20);
         }

         Pair var72 = this.inferredFragmentPatternAndAxis();
         WarheadFragmentPolicy.Pattern inferredPattern = (WarheadFragmentPolicy.Pattern)var72.component1();
         Vec3 inferredAxis = (Vec3)var72.component2();
         Map pendingFragments = fragmentPolicy != null && this.level instanceof ServerLevel
            ? WarheadFragments.INSTANCE
               .compute((ServerLevel)this.level, this.pSource, position, list, fragmentPolicy, inferredPattern, inferredAxis, _a0 -> CustomExplosion.explode$lambda$5(heavyBlast, position, _a0))
            : new LinkedHashMap();
         boolean hit = false;

         for (Entity entity : list) {
            boolean ignoresExplosion = entity.ignoreExplosion();
            if (diagnostics && entity instanceof VehicleEntity) {
               AABB bounds = ((VehicleEntity)entity).getBoundingBox();
               Vec3 nearest = new Vec3(
                  RangesKt.coerceIn(position.x, bounds.minX, bounds.maxX),
                  RangesKt.coerceIn(position.y, bounds.minY, bounds.maxY),
                  RangesKt.coerceIn(position.z, bounds.minZ, bounds.maxZ)
               );
               Object[] xDistance = new Object[]{
                  "source_uuid",
                  this.pSource != null ? this.pSource.getUUID() : null,
                  "profile",
                  blastProfile != null ? blastProfile.getId() : null,
                  "policy_resolved",
                  vehicleBlast != null,
                  "vehicle_type",
                  ((VehicleEntity)entity).getVehicleType(),
                  "bounds",
                  bounds,
                  "nearest",
                  nearest,
                  "distance",
                  nearest.distanceTo(position),
                  "route",
                  ignoresExplosion
                     ? "IGNORES_EXPLOSION"
                     : (
                        vehicleBlast == null
                           ? "NATIVE_NO_POLICY"
                           : (
                              ((VehicleEntity)entity).getVehicleType() != VehicleType.AIRPLANE
                                    && ((VehicleEntity)entity).getVehicleType() != VehicleType.HELICOPTER
                                 ? "RESOLVED_GROUND"
                                 : "NATIVE_AIRCRAFT"
                           )
                     )
               };
               EliteDiagnostics.record(entity, "ground_vehicle_blast", "TARGET_ROUTE", xDistance);
            }

            if (!ignoresExplosion) {
               if (heavyBlast != null && entity instanceof VehicleEntity) {
                  boolean sectioned = AircraftDamageSections.segmented((VehicleEntity)entity);
                  double distance = sectioned
                     ? BlastDistance.toVehicle((VehicleEntity)entity, position)
                     : Math.sqrt(((VehicleEntity)entity).getBoundingBox().distanceToSqr(position));
                  float resolved = heavyBlast.damage(
                     distance,
                     ((VehicleEntity)entity).getVehicleType(),
                     ((VehicleEntity)entity).isLightlyArmored(),
                     ((VehicleEntity)entity).getHealth(),
                     ((VehicleEntity)entity).getMaxHealth()
                  );
                  if (resolved > 0.0F && sectioned && !heavyBlast.lethal(distance, ((VehicleEntity)entity).getVehicleType())) {
                     hit = AircraftDamageSections.blast$default(
                              (VehicleEntity)entity, position, resolved, heavyBlast.getOuterRadius(), this.damageSource, null, 32, null
                           )
                           > 0.0
                        || hit;
                  } else if (resolved > 0.0F) {
                     ResolvedVehicleDamageResult result = ((VehicleEntity)entity)
                        .applyResolvedDamage(
                           new ResolvedVehicleDamageRequest(
                              this.damageSource, resolved, null, null, false, heavyBlast.lethal(distance, ((VehicleEntity)entity).getVehicleType()), 28, null
                           )
                        );
                     hit = hit || result.getAccepted();
                  }
               } else if (vehicleBlast != null && entity instanceof VehicleEntity && vehicleBlast.appliesTo(((VehicleEntity)entity).getVehicleType())) {
                  AABB box = ((VehicleEntity)entity).getBoundingBox();
                  Vec3 nearest = new Vec3(
                     RangesKt.coerceIn(position.x, box.minX, box.maxX),
                     RangesKt.coerceIn(position.y, box.minY, box.maxY),
                     RangesKt.coerceIn(position.z, box.minZ, box.maxZ)
                  );
                  double distance = nearest.distanceTo(position);
                  boolean lethal = vehicleBlast.lethal(distance);
                  float resolved = lethal
                     ? Math.max(((VehicleEntity)entity).getHealth(), ((VehicleEntity)entity).getMaxHealth())
                     : vehicleBlast.damage(distance);
                  if (resolved > 0.0F) {
                     float healthBefore = ((VehicleEntity)entity).getHealth();
                     ResolvedVehicleDamageResult result = ((VehicleEntity)entity)
                        .applyResolvedDamage(new ResolvedVehicleDamageRequest(this.damageSource, resolved, null, null, false, lethal, 28, null));
                     hit = hit || result.getAccepted();
                     if (diagnostics) {
                        Object[] var85 = new Object[]{
                           "source_uuid",
                           this.pSource != null ? this.pSource.getUUID() : null,
                           "profile",
                           blastProfile != null ? blastProfile.getId() : null,
                           "nearest",
                           nearest,
                           "distance",
                           distance,
                           "lethal",
                           lethal,
                           "resolved_damage",
                           resolved,
                           "health_before",
                           healthBefore,
                           "health_after",
                           ((VehicleEntity)entity).getHealth(),
                           "accepted",
                           result.getAccepted(),
                           "applied_damage",
                           result.getAppliedDamage(),
                           "destroyed",
                           result.getDestroyed(),
                           "rejection",
                           result.getRejection()
                        };
                        EliteDiagnostics.record(entity, "ground_vehicle_blast", "RESOLVED_RESULT", var85);
                     }
                  } else if (diagnostics) {
                     Object[] var83 = new Object[]{
                        "source_uuid",
                        this.pSource != null ? this.pSource.getUUID() : null,
                        "profile",
                        blastProfile != null ? blastProfile.getId() : null,
                        "nearest",
                        nearest,
                        "distance",
                        distance,
                        "resolved_damage",
                        resolved
                     };
                     EliteDiagnostics.record(entity, "ground_vehicle_blast", "ZERO_OUTSIDE_RADIUS", var83);
                  }
               } else {
                  double distanceRate = Math.sqrt(entity.distanceToSqr(position)) / diameter;
                  if (distanceRate <= 1.0) {
                     double xDistance = entity.getX() - this.x;
                     double yDistance = (entity instanceof PrimedTnt ? ((PrimedTnt)entity).getY() : entity.getEyeY()) - this.y;
                     double zDistance = entity.getZ() - this.z;
                     double distance = Math.sqrt(xDistance * xDistance + yDistance * yDistance + zDistance * zDistance);
                     if (distance != 0.0) {
                        double var93 = Explosion.getSeenPercent(position, entity);
                        Object var10002 = ExplosionConfig.EXPLOSION_PENETRATION_RATIO.get();
                        Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
                        double seenPercent = RangesKt.coerceIn(var93, 0.01 * ((Number)var10002).doubleValue(), Double.POSITIVE_INFINITY);
                        double damagePercent = (1 - distanceRate) * seenPercent;
                        Float var94 = (Float)pendingFragments.remove(entity);
                        double fragBonus = var94 != null ? var94.floatValue() : 0.0;
                        double damageFinal = (damagePercent * damagePercent + damagePercent) / 2 * this.damage + fragBonus;
                        if (diagnostics && entity instanceof VehicleEntity) {
                           Object[] force = new Object[]{
                              "source_uuid",
                              this.pSource != null ? this.pSource.getUUID() : null,
                              "profile",
                              blastProfile != null ? blastProfile.getId() : null,
                              "distance_rate",
                              distanceRate,
                              "seen_percent",
                              seenPercent,
                              "raw_damage",
                              this.damage,
                              "requested_damage",
                              damageFinal
                           };
                           EliteDiagnostics.record(entity, "ground_vehicle_blast", "NATIVE_DAMAGE", force);
                        }

                        if (entity instanceof Monster) {
                           DamageHandler.doDamage(entity, this.damageSource, (float)damageFinal * (1 + 0.2F * this.damageMultiplier));
                        } else {
                           Intrinsics.checkNotNull(entity);
                           DamageHandler.doDamage(entity, this.damageSource, (float)damageFinal);
                        }

                        if (entity instanceof LivingEntity) {
                           double force = damageFinal * 0.015;
                           force = ProtectionEnchantment.getExplosionKnockbackAfterDampener((LivingEntity)entity, force);
                           Vec3 vec31 = position.vectorTo(((LivingEntity)entity).getBoundingBox().getCenter()).normalize();
                           if (entity instanceof Player && !((Player)entity).isCreative() && !((Player)entity).isSpectator()) {
                              ((Player)entity).setDeltaMovement(((Player)entity).getDeltaMovement().add(vec31.scale(force)));
                           } else {
                              ((LivingEntity)entity).setDeltaMovement(((LivingEntity)entity).getDeltaMovement().add(vec31.scale(force)));
                           }
                        }

                        if (entity instanceof LivingEntity || entity instanceof VehicleEntity) {
                           hit = true;
                        }

                        entity.invulnerableTime = 1;
                        if (this.fireTime > 0) {
                           entity.setSecondsOnFire(this.fireTime);
                        }
                     }
                  }
               }
            }
         }

         if (!pendingFragments.isEmpty()) {
            hit = WarheadFragments.INSTANCE.commitRemaining(pendingFragments, this.damageSource) || hit;
         }

         if (hit && !PairedGunImpact.isAdditional(this.pSource)) {
            Entity player = this.damageSource.getEntity();
            if (player instanceof ServerPlayer var95) {
               var10001 = (Explosion)ModSounds.INDICATION.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound$default(var95, (SoundEvent)var10001, 0.0F, 0.0F, 12, null);
               MinecraftUtil.sendPacket((Player)player, new ClientIndicatorMessage(0, 5));
            }
         }
      }
   }

   private final void explodeTnt(TntBlast.Plan plan) {
      Vec3 center = new Vec3(this.x, this.y, this.z);
      BlastParameters parameters = plan.getParameters();
      BlastRadii radii = plan.getRadii();
      Vec3 var10000 = plan.getPenetratorDirection();
      BlastCylinder var50;
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_CustomExplosion$explodeTnt$cylinder$1 = 0;
         var50 = BlastModel.penetratorCylinder(this.x, this.y, this.z, it.x, it.y, it.z, radii.getFireball(), parameters);
      } else {
         var50 = null;
      }

      BlastCylinder cylinder = var50;
      if (ExplosionConfig.explosionsBreakBlocks()) {
         this.level.gameEvent(this.pSource, GameEvent.EXPLODE, center);
         if (cylinder != null) {
            this.collectCylinderBlocks(cylinder, plan);
         } else {
            this.collectFireballBlocks(plan);
         }
      }

      Entity var51 = this.pSource;
      if (this.pSource == null) {
         var51 = this.damageSource.getDirectEntity();
         if (var51 == null) {
            var51 = this.damageSource.getEntity();
         }
      }

      Entity diagnosticSubject = var51;
      boolean diagnostics = diagnosticSubject != null && EliteDiagnostics.isEnabled(this.level);
      ResolvedProjectileProfile var52;
      if (this.pSource != null) {
         Entity p0 = this.pSource;
         int $i$a$_let_CustomExplosion$explodeTnt$blastProfile$1 = 0;
         var52 = ProjectileProfiles.resolve(p0);
      } else {
         var52 = null;
      }

      ResolvedProjectileProfile blastProfile = var52;
      WarheadFragmentPolicy var53 = WarheadFragmentPolicy.Companion.from(blastProfile);
      if (var53 == null) {
         var53 = this.fallbackFragmentPolicy;
      }

      WarheadFragmentPolicy fragmentPolicy = var53;
      HeavyWarheadBlastPolicy var54 = HeavyWarheadBlastPolicy.Companion.from(blastProfile);
      if (var54 == null) {
         if (this.pSource != null) {
            Entity p0 = this.pSource;
            int $i$a$_let_CustomExplosion$explodeTnt$shapedVehicleBlast$1 = 0;
            var54 = ExternalMunitionBlasts.shapedBlast(p0);
         } else {
            var54 = null;
         }
      }

      HeavyWarheadBlastPolicy var41 = var54;
      HeavyWarheadBlastPolicy var55;
      if (var41 != null) {
         int $i$a$_takeIf_CustomExplosion$explodeTnt$shapedVehicleBlast$2 = 0;
         var55 = var41.getOverridesTntVehicleBlast() ? var41 : null;
      } else {
         var55 = null;
      }

      HeavyWarheadBlastPolicy shapedVehicleBlast = var55;
      double queryReach = BlastModel.queryRadius(radii, parameters, cylinder);
      double var44 = fragmentPolicy != null ? fragmentPolicy.getRange() : 0.0;
      double inferredPattern = shapedVehicleBlast != null ? shapedVehicleBlast.getOuterRadius() : 0.0;
      double reach = Math.max(queryReach, Math.max(var44, inferredPattern));
      queryReach = reach + 1 + 4.0;
      List list = this.level
         .getEntities(
            this.pSource,
            new AABB(this.x - queryReach, this.y - queryReach, this.z - queryReach, this.x + queryReach, this.y + queryReach, this.z + queryReach)
         );
      Level var56 = this.level;
      Explosion var10001 = this;
      Intrinsics.checkNotNull(list);
      ProjectileExplosionEffects.detonate(var56, var10001, list, reach);
      if (diagnostics) {
         Intrinsics.checkNotNull(diagnosticSubject);
         Object[] var46 = new Object[]{
            "source_uuid",
            this.pSource != null ? this.pSource.getUUID() : null,
            "profile",
            blastProfile != null ? blastProfile.getId() : null,
            "tnt_kg",
            plan.getKg(),
            "fireball",
            radii.getFireball(),
            "severe",
            radii.getSevere(),
            "moderate",
            radii.getModerate(),
            "penetrator",
            cylinder != null,
            "cylinder_length",
            cylinder != null ? cylinder.getLength() : null,
            "position",
            center,
            "candidates",
            list.size(),
            "blocks",
            this.getToBlow().size()
         };
         EliteDiagnostics.record(diagnosticSubject, "tnt_blast", "PLAN", var46);
      }

      Pair var47 = this.inferredFragmentPatternAndAxis();
      WarheadFragmentPolicy.Pattern inferredPatternx = (WarheadFragmentPolicy.Pattern)var47.component1();
      Vec3 inferredAxis = (Vec3)var47.component2();
      Map pendingFragments = fragmentPolicy != null && this.level instanceof ServerLevel
         ? WarheadFragments.INSTANCE
            .compute((ServerLevel)this.level, this.pSource, center, list, fragmentPolicy, inferredPatternx, inferredAxis, CustomExplosion::explodeTnt$lambda$10)
         : new LinkedHashMap();
      boolean hit = false;
      boolean heShell = this.pSource instanceof CannonShellEntity
         || this.pSource instanceof SmallCannonShellEntity
         || this.pSource instanceof MortarShellEntity
         || this.pSource instanceof SmallRocketEntity
         || this.pSource instanceof MediumRocketEntity;
      boolean munitionBlast = this.pSource instanceof Projectile;
      double heShellInfantry = heShell ? 1.3 : 1.0;
      BlastRadii infantryRadii = heShell ? BlastRadii.copy$default(radii, 0.0, Math.min(radii.getSevere() * 1.25, radii.getModerate()), 0.0, 5, null) : radii;

      for (Entity entity : list) {
         if (!entity.ignoreExplosion()) {
            AABB box = entity.getBoundingBox();
            double distance = entity instanceof VehicleEntity && munitionBlast
               ? BlastDistance.toVehicle((VehicleEntity)entity, center)
               : Math.sqrt(box.distanceToSqr(center));
            boolean inCylinder = cylinder != null ? cylinder.intersectsBox(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ) : false;
            if (entity instanceof VehicleEntity) {
               hit = (
                     shapedVehicleBlast != null
                        ? this.applyShapedBlastToVehicle((VehicleEntity)entity, shapedVehicleBlast, plan, center, distance)
                        : this.applyTntToVehicle((VehicleEntity)entity, plan, center, distance, cylinder, inCylinder, diagnostics)
                  )
                  || hit;
            } else {
               Entity mount = entity.getVehicle();
               if (!(mount instanceof VehicleEntity) || !((VehicleEntity)mount).isEnclosed(entity)) {
                  double var57;
                  if (inCylinder) {
                     var57 = parameters.getInfantryCentreDamage() * BlastModel.infantryPeakScale(plan.getKg());
                  } else if (distance < infantryRadii.getSevere()) {
                     double var60 = plan.getKg();
                     Level var10003 = this.level;
                     Intrinsics.checkNotNull(entity);
                     var57 = heShellInfantry
                        * BlastModel.infantryDamageFor(var60, distance, BlastExposure.seenFraction(var10003, center, entity), infantryRadii, parameters);
                  } else {
                     var57 = 0.0;
                  }

                  double blastDamage = var57;
                  Float var58 = (Float)pendingFragments.remove(entity);
                  double fragDamage = var58 != null ? var58.floatValue() : 0.0;
                  double combinedDamage = blastDamage + fragDamage;
                  if (!(combinedDamage <= 0.0)) {
                     Intrinsics.checkNotNull(entity);
                     this.applyBlastDamage(entity, center, combinedDamage);
                     if (entity instanceof LivingEntity) {
                        hit = true;
                     }
                  }
               }
            }
         }
      }

      if (!pendingFragments.isEmpty()) {
         hit = WarheadFragments.INSTANCE.commitRemaining(pendingFragments, this.damageSource) || hit;
      }

      if (hit && !PairedGunImpact.isAdditional(this.pSource)) {
         Entity player = this.damageSource.getEntity();
         if (player instanceof ServerPlayer var59) {
            var10001 = (Explosion)ModSounds.INDICATION.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            SoundTool.playLocalSound$default(var59, (SoundEvent)var10001, 0.0F, 0.0F, 12, null);
            MinecraftUtil.sendPacket((Player)player, new ClientIndicatorMessage(0, 5));
         }
      }
   }

   private final boolean applyShapedBlastToVehicle(VehicleEntity vehicle, HeavyWarheadBlastPolicy policy, TntBlast.Plan plan, Vec3 center, double distance) {
      float healthBefore = vehicle.getHealth();
      float rawDamage = policy.damage(distance, vehicle.getVehicleType(), vehicle.isLightlyArmored(), healthBefore, vehicle.getMaxHealth());
      Double direct = StruckVehicles.directDamage(this.pSource, vehicle);
      float damage = (float)StruckVehicles.remainingBlast(rawDamage, direct);
      boolean lethal = policy.lethal(distance, vehicle.getVehicleType()) && (direct == null || damage > 0.0F);
      boolean hit = false;
      if (damage > 0.0F && !lethal && AircraftDamageSections.segmented(vehicle)) {
         Set struckIds = direct != null ? AircraftProjectileDamage.directlyStruck(this.pSource, vehicle) : SetsKt.emptySet();
         hit = AircraftDamageSections.blast(vehicle, center, damage, plan.getRadii().getSevere(), this.damageSource, struckIds) > 0.0;
      } else if (damage > 0.0F) {
         hit = vehicle.applyResolvedDamage(new ResolvedVehicleDamageRequest(this.damageSource, damage, null, null, false, lethal, 28, null)).getAccepted();
      }

      if (vehicle.isAlive()) {
         this.applyBlastPush(vehicle, plan, center, distance);
      }

      if (damage > 0.0F) {
         String var14;
         Entity var10001;
         label38: {
            var10001 = this.pSource;
            VehicleDamageClass var10002 = VehicleDamageClass.Companion.of(vehicle);
            if (var10002 != null) {
               var14 = var10002.name();
               if (var14 != null) {
                  break label38;
               }
            }

            var14 = "UNCLASSED";
         }

         BlastDamageLog.vehicle(vehicle, var10001, var14, "shaped_warhead", plan.getKg(), distance, policy.getOuterRadius(), damage, healthBefore);
      }

      return hit;
   }

   private final boolean applyTntToVehicle(
      VehicleEntity vehicle, TntBlast.Plan plan, Vec3 center, double distance, BlastCylinder cylinder, boolean inCylinder, boolean diagnostics
   ) {
      VehicleDamageClass var10000 = VehicleDamageClass.Companion.of(vehicle);
      if (var10000 == null) {
         return this.applyLegacyTntToVehicle(vehicle, plan, center, distance, cylinder, inCylinder, diagnostics);
      } else {
         VehicleDamageClass damageClass = var10000;
         BlastParameters parameters = plan.getParameters();
         BlastRadii radii = plan.getRadii();
         boolean hit = false;
         float healthBefore = vehicle.getHealth();
         Double direct = StruckVehicles.directDamage(this.pSource, vehicle);
         boolean struck = direct != null;
         boolean missile = damageClass.getAircraft() && this.missileSource(this.pSource);
         String rule = null;
         double var32;
         if (missile) {
            rule = "missile_proximity";
            double proximity = AircraftHitRules.proximity(distance, radii.getSevere());
            var32 = proximity > 0.0 ? AircraftHitRules.missile(plan.getKg(), vehicle.getMaxHealth(), proximity) : 0.0;
         } else if (cylinder != null && inCylinder) {
            rule = "penetrator";
            var32 = parameters.getVehicleDamagePerKg() * plan.getKg() * damageClass.getBlastMultiplier();
         } else if (cylinder != null) {
            rule = "outside_penetrator";
            var32 = this.classBlast(plan.getKg(), distance, radii, damageClass, parameters);
         } else {
            rule = "class_blast";
            var32 = this.classBlast(plan.getKg(), distance, radii, damageClass, parameters);
         }

         double blast;
         boolean sectioned;
         label133: {
            blast = var32;
            sectioned = AircraftDamageSections.segmented(vehicle);
            if (sectioned && this.pSource != null) {
               AircraftProjectileHitReceipts var33 = AircraftProjectileHitReceipts.INSTANCE;
               CompoundTag var10001 = this.pSource.getPersistentData();
               Intrinsics.checkNotNullExpressionValue(var10001, "getPersistentData(...)");
               UUID var10002 = vehicle.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
               if (var33.contains(var10001, var10002)) {
                  var34 = true;
                  break label133;
               }
            }

            var34 = false;
         }

         boolean receipt = var34;
         double damage = StruckVehicles.remainingBlast(blast, direct);
         if (struck) {
            rule = damage > 0.0 ? rule + "+struck" : "struck_directly";
         }

         if (damage > 0.0 && sectioned) {
            label121: {
               if (this.pSource != null) {
                  CompoundTag var35 = this.pSource.getPersistentData();
                  if (var35 != null) {
                     var36 = var35.getCompound("SbwAircraftSplashed");
                     break label121;
                  }
               }

               var36 = null;
            }

            CompoundTag splashed = var36;
            if (!vehicle.isWreck() && (splashed != null ? !splashed.contains(vehicle.getStringUUID()) : true)) {
               Set struckIds = receipt ? AircraftProjectileDamage.directlyStruck(this.pSource, vehicle) : SetsKt.emptySet();
               double dealt = AircraftDamageSections.blast(vehicle, center, damage, radii.getSevere(), this.damageSource, struckIds);
               hit = dealt > 0.0;
               if (this.pSource != null && splashed != null) {
                  splashed.putBoolean(vehicle.getStringUUID(), true);
                  this.pSource.getPersistentData().put("SbwAircraftSplashed", (Tag)splashed);
               }

               if (missile) {
                  StruckVehicles.mark(this.pSource, vehicle);
               }
            }
         } else if (damage > 0.0) {
            ResolvedVehicleDamageResult result = vehicle.applyResolvedDamage(
               new ResolvedVehicleDamageRequest(this.damageSource, (float)damage, ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, false, 56, null)
            );
            hit = result.getAccepted();
            if (result.getAccepted() && missile) {
               StruckVehicles.mark(this.pSource, vehicle);
            }

            if (result.getAccepted() && damageClass == VehicleDamageClass.AIRPLANE) {
               AircraftSurfaceModules.applyBlast$default(vehicle, center, result.getAppliedDamage(), 0.0, 8, null);
            }
         }

         if (vehicle.isAlive()) {
            this.applyBlastPush(vehicle, plan, center, distance);
         }

         if (damage >= 5.0 || diagnostics && (damage > 0.0 || struck)) {
            BlastDamageLog.vehicle(vehicle, this.pSource, damageClass.name(), rule, plan.getKg(), distance, radii.getSevere(), damage, healthBefore);
         }

         if (diagnostics && damage > 0.0) {
            Entity var37 = vehicle;
            Object[] var31 = new Object[]{
               "source_uuid",
               this.pSource != null ? this.pSource.getUUID() : null,
               "tnt_kg",
               plan.getKg(),
               "distance",
               distance,
               "class",
               damageClass.name(),
               "rule",
               rule,
               "damage",
               damage,
               "health_before",
               healthBefore,
               "health_after",
               vehicle.getHealth()
            };
            EliteDiagnostics.record(var37, "tnt_blast", "VEHICLE", var31);
         }

         return hit;
      }
   }

   private final double classBlast(double kg, double distance, BlastRadii radii, VehicleDamageClass damageClass, BlastParameters parameters) {
      return damageClass.getGround()
         ? BlastModel.groundBlastDamage(kg, distance, radii, damageClass.getBlastMultiplier(), parameters)
         : BlastModel.classBlastDamage(kg, distance, radii, damageClass.getBlastMultiplier(), parameters);
   }

   private final boolean missileSource(Entity source) {
      if (source == null) {
         return false;
      } else if (ExternalMunitionBlasts.isExternal(source)) {
         return true;
      } else {
         Projectile var10000 = source instanceof Projectile ? (Projectile)source : null;
         if ((source instanceof Projectile ? (Projectile)source : null) == null) {
            return false;
         } else {
            Projectile projectile = var10000;
            return AircraftProjectileDamage.kindOf(projectile, null) == AircraftHitRules.Kind.MISSILE;
         }
      }
   }

   private final boolean applyLegacyTntToVehicle(
      VehicleEntity vehicle, TntBlast.Plan plan, Vec3 center, double distance, BlastCylinder cylinder, boolean inCylinder, boolean diagnostics
   ) {
      BlastParameters parameters = plan.getParameters();
      BlastRadii radii = plan.getRadii();
      boolean hit = false;
      double trueDamage = cylinder != null
         ? (inCylinder ? BlastModel.vehicleTrueDamageInCylinder(plan.getKg(), parameters) : 0.0)
         : BlastModel.vehicleTrueDamage(plan.getKg(), distance, radii, parameters);
      float healthBefore = vehicle.getHealth();
      if (trueDamage > 0.0) {
         ResolvedVehicleDamageResult result = vehicle.applyResolvedDamage(
            new ResolvedVehicleDamageRequest(this.damageSource, (float)trueDamage, ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, false, 56, null)
         );
         hit = result.getAccepted();
      }

      if (vehicle.isAlive()) {
         this.applyBlastPush(vehicle, plan, center, distance);
      }

      boolean armored = vehicle.hasArmorHitboxes();
      double softDamage = 0.0;
      if (!armored && vehicle.isAlive()) {
         softDamage = inCylinder
            ? parameters.getSoftVehicleCentreDamage()
            : (
               distance < radii.getSevere()
                  ? BlastModel.softVehicleDamage(distance, BlastExposure.seenFraction(this.level, center, vehicle), radii, parameters)
                  : 0.0
            );
         if (softDamage > 0.0 && vehicle.hurt(this.damageSource, (float)softDamage)) {
            hit = true;
         }
      }

      if (diagnostics && (trueDamage > 0.0 || softDamage > 0.0)) {
         Entity var10000 = vehicle;
         Object[] var18 = new Object[]{
            "source_uuid",
            this.pSource != null ? this.pSource.getUUID() : null,
            "tnt_kg",
            plan.getKg(),
            "distance",
            distance,
            "in_cylinder",
            inCylinder,
            "armor_hitboxes",
            armored,
            "true_damage",
            trueDamage,
            "soft_damage",
            softDamage,
            "health_before",
            healthBefore,
            "health_after",
            vehicle.getHealth()
         };
         EliteDiagnostics.record(var10000, "tnt_blast", "VEHICLE", var18);
      }

      return hit;
   }

   private final void applyBlastPush(VehicleEntity vehicle, TntBlast.Plan plan, Vec3 center, double distance) {
      VehicleType type = vehicle.getVehicleType();
      if (CollectionsKt.contains(PUSHED_TYPES, type) && !vehicle.isFixedWingFlightVehicle()) {
         double pushRadius = plan.getRadii().getSevere();
         double speed = BlastPush.speedMps(plan.getKg(), distance, pushRadius, vehicle.getMass());
         if (!(speed <= 0.0)) {
            Vec3 target = vehicle.getBoundingBox().getCenter();
            double hx = target.x - center.x;
            double hz = target.z - center.z;
            double horizontal = Math.sqrt(hx * hx + hz * hz);
            if (horizontal > 1.0E-4) {
               hx /= horizontal;
               hz /= horizontal;
            } else {
               hx = 0.0;
               hz = 0.0;
            }

            double lift = BlastPush.liftShare(distance, pushRadius);
            double side = Math.sqrt(RangesKt.coerceAtLeast(1.0 - lift * lift, 0.0));
            double perTick = speed / 20.0;
            double vx = hx * side * perTick;
            double vy = lift * perTick;
            double vz = hz * side * perTick;
            double yawRadians = Math.toRadians(vehicle.getYRot());
            double forwardX = -Math.sin(yawRadians);
            double forwardZ = Math.cos(yawRadians);
            double along = hx * forwardX + hz * forwardZ;
            double across = hx * forwardZ - hz * forwardX;
            double spin = RangesKt.coerceAtMost(speed * 1.6, 40.0);
            RandomSource random = this.level.random;
            double yawSpin = ((random.nextDouble() - 0.5) * 0.8 + 0.4 * across * Math.signum(along)) * spin * 0.6;
            double pitchSpin = -along * spin * 0.5;
            double rollSpin = across * spin * 0.5;
            vehicle.applyBlastPush(vx, vy, vz, (float)yawSpin, (float)pitchSpin, (float)rollSpin);
         }
      }
   }

   private final void applyBlastDamage(Entity entity, Vec3 center, double damage) {
      if (entity instanceof Monster) {
         DamageHandler.doDamage(entity, this.damageSource, (float)damage * (1 + 0.2F * this.damageMultiplier));
      } else {
         DamageHandler.doDamage(entity, this.damageSource, (float)damage);
      }

      if (entity instanceof LivingEntity) {
         double force = damage * 0.015;
         force = ProtectionEnchantment.getExplosionKnockbackAfterDampener((LivingEntity)entity, force);
         Vec3 direction = center.vectorTo(((LivingEntity)entity).getBoundingBox().getCenter());
         if (direction.lengthSqr() > 1.0E-8) {
            ((LivingEntity)entity).setDeltaMovement(((LivingEntity)entity).getDeltaMovement().add(direction.normalize().scale(force)));
         }
      }

      entity.invulnerableTime = 1;
      if (this.fireTime > 0) {
         entity.setSecondsOnFire(this.fireTime);
      }
   }

   private final void collectFireballBlocks(TntBlast.Plan plan) {
      double fireball = plan.getRadii().getFireball();
      if (!(fireball <= 0.0)) {
         RandomSource random = this.level.random;
         double limit = fireball * fireball;
         MutableBlockPos cursor = new MutableBlockPos();
         LinkedHashSet set = new LinkedHashSet();
         int bx = Mth.floor(this.x - fireball);
         int var10 = Mth.floor(this.x + fireball);
         if (bx <= var10) {
            while (true) {
               int by = Mth.floor(this.y - fireball);
               int var12 = Mth.floor(this.y + fireball);
               if (by <= var12) {
                  while (true) {
                     int bz = Mth.floor(this.z - fireball);
                     int var14 = Mth.floor(this.z + fireball);
                     if (bz <= var14) {
                        while (true) {
                           double dx = bx + 0.5 - this.x;
                           double dy = by + 0.5 - this.y;
                           double dz = bz + 0.5 - this.z;
                           double distanceSqr = dx * dx + dy * dy + dz * dz;
                           if (!(distanceSqr > limit)) {
                              cursor.set(bx, by, bz);
                              if (this.level.isInWorldBounds((BlockPos)cursor)) {
                                 BlockState var10000 = ProjectileExplosionEffects.INSTANCE.blockState(this.level, (BlockPos)cursor);
                                 if (var10000 != null) {
                                    BlockState state = var10000;
                                    if (!state.isAir()) {
                                       float resistance = state.getBlock().defaultDestroyTime();
                                       if (!(resistance < 0.0F)) {
                                          if (state.getSoundType() == SoundType.METAL
                                             || state.getSoundType() == SoundType.COPPER
                                             || state.getSoundType() == SoundType.NETHERITE_BLOCK) {
                                             resistance *= 3.0F;
                                          }

                                          double force = BlastModel.blockForce(
                                             plan.getKg(), Math.sqrt(distanceSqr), fireball, random.nextDouble(), plan.getParameters()
                                          );
                                          if (force > resistance
                                             && this.damageCalculator.shouldBlockExplode(this, (BlockGetter)this.level, (BlockPos)cursor, state, (float)force)) {
                                             set.add(cursor.immutable());
                                          }
                                       }
                                    }
                                 }
                              }
                           }

                           if (bz == var14) {
                              break;
                           }

                           bz++;
                        }
                     }

                     if (by == var12) {
                        break;
                     }

                     by++;
                  }
               }

               if (bx == var10) {
                  break;
               }

               bx++;
            }
         }

         this.getToBlow().addAll(set);
      }
   }

   private final void collectCylinderBlocks(BlastCylinder cylinder, TntBlast.Plan plan) {
      double[] bounds = cylinder.bounds();
      float force = (float)BlastModel.cylinderBlockForce(plan.getKg(), plan.getParameters());
      MutableBlockPos cursor = new MutableBlockPos();
      LinkedHashSet set = new LinkedHashSet();
      int bx = Mth.floor(bounds[0]);
      int var8 = Mth.floor(bounds[3]);
      if (bx <= var8) {
         while (true) {
            int by = Mth.floor(bounds[1]);
            int var10 = Mth.floor(bounds[4]);
            if (by <= var10) {
               while (true) {
                  int bz = Mth.floor(bounds[2]);
                  int var12 = Mth.floor(bounds[5]);
                  if (bz <= var12) {
                     while (true) {
                        if (cylinder.contains(bx + 0.5, by + 0.5, bz + 0.5)) {
                           cursor.set(bx, by, bz);
                           if (this.level.isInWorldBounds((BlockPos)cursor)) {
                              BlockState var10000 = ProjectileExplosionEffects.INSTANCE.blockState(this.level, (BlockPos)cursor);
                              if (var10000 != null) {
                                 BlockState state = var10000;
                                 if (!state.isAir()
                                    && !(state.getBlock().defaultDestroyTime() < 0.0F)
                                    && this.damageCalculator.shouldBlockExplode(this, (BlockGetter)this.level, (BlockPos)cursor, state, force)) {
                                    set.add(cursor.immutable());
                                 }
                              }
                           }
                        }

                        if (bz == var12) {
                           break;
                        }

                        bz++;
                     }
                  }

                  if (by == var10) {
                     break;
                  }

                  by++;
               }
            }

            if (bx == var8) {
               break;
            }

            bx++;
         }
      }

      this.getToBlow().addAll(set);
   }

   public void finalizeExplosion(boolean pSpawnParticles) {
      if (this.level.isClientSide) {
         this.level
            .playLocalSound(
               this.x,
               this.y,
               this.z,
               SoundEvents.GENERIC_EXPLODE,
               SoundSource.BLOCKS,
               4.0F,
               (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
               false
            );
      }

      boolean flag = this.interactsWithBlocks();
      if (flag && !(Boolean)ExplosionConfig.MUNITION_BLOCK_DAMAGE.get()) {
         this.getToBlow().clear();
      }

      if (flag) {
         List var10000 = this.getToBlow();
         Intrinsics.checkNotNullExpressionValue(var10000, "getToBlow(...)");
         if (!var10000.isEmpty()) {
            ObjectArrayList list = new ObjectArrayList();
            boolean flag1 = this.getIndirectSourceEntity() instanceof Player;
            var10000 = this.getToBlow();
            Intrinsics.checkNotNullExpressionValue(var10000, "getToBlow(...)");
            Iterable $this$filter$iv = var10000;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               BlockPos it = (BlockPos)element$iv$iv;
               int $i$a$_filter_CustomExplosion$finalizeExplosion$blowList$1 = 0;
               ProjectileExplosionEffects var29 = ProjectileExplosionEffects.INSTANCE;
               Level var10001 = this.level;
               Intrinsics.checkNotNull(it);
               BlockState var30 = var29.blockState(var10001, it);
               if (var30 != null ? !var30.isAir() : false) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            for (BlockPos blockpos : (List)destination$iv$iv) {
               ProjectileExplosionEffects var31 = ProjectileExplosionEffects.INSTANCE;
               Level var36 = this.level;
               Intrinsics.checkNotNull(blockpos);
               BlockState var32 = var31.blockState(var36, blockpos);
               if (var32 != null) {
                  BlockState blockstate = var32;
                  BlockPos blockpos1 = blockpos.immutable();
                  this.level.getProfiler().push("explosion_blocks");
                  if (this.level instanceof ServerLevel) {
                     BlockEntity blockEntity = blockstate.hasBlockEntity() ? ((ServerLevel)this.level).getBlockEntity(blockpos) : null;
                     net.minecraft.world.level.storage.loot.LootParams.Builder lootParamsBuilder = new net.minecraft.world.level.storage.loot.LootParams.Builder(
                           (ServerLevel)this.level
                        )
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf((Vec3i)blockpos))
                        .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                        .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                        .withOptionalParameter(LootContextParams.THIS_ENTITY, this.pSource)
                        .withParameter(LootContextParams.EXPLOSION_RADIUS, this.radius);
                     blockstate.spawnAfterBreak((ServerLevel)this.level, blockpos, ItemStack.EMPTY, flag1);
                     var10000 = blockstate.getDrops(lootParamsBuilder);
                     Intrinsics.checkNotNullExpressionValue(var10000, "getDrops(...)");
                     Iterable $this$forEach$iv = var10000;
                     int $i$f$forEach = 0;

                     for (Object element$iv : $this$forEach$iv) {
                        ItemStack it = (ItemStack)element$iv;
                        int $i$a$_forEach_CustomExplosion$finalizeExplosion$1 = 0;
                        CustomExplosion.Companion var34 = Companion;
                        Intrinsics.checkNotNull(it);
                        Intrinsics.checkNotNull(blockpos1);
                        var34.addBlockDrops(list, it, blockpos1);
                     }
                  }

                  blockstate.onBlockExploded(this.level, blockpos, this);
                  this.level.getProfiler().pop();
               }
            }

            ObjectListIterator var35 = list.iterator();
            Intrinsics.checkNotNullExpressionValue(var35, "iterator(...)");
            ObjectListIterator var19 = var35;

            while (var19.hasNext()) {
               com.mojang.datafixers.util.Pair pair = (com.mojang.datafixers.util.Pair)var19.next();
               Block.popResource(this.level, (BlockPos)pair.getSecond(), (ItemStack)pair.getFirst());
            }
         }
      }
   }

   private static final Unit explode$lambda$1(CustomExplosion this$0, Vec3 $center, RandomSource $random, HashSet $set, BlockPos blockpos) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($center, "$center");
      Intrinsics.checkNotNullParameter($set, "$set");
      double effectiveRadius = 0.4 * this$0.radius;
      float distanceSqr = (float)blockpos.getCenter().distanceToSqr($center);
      float force = this$0.radius * (0.25F + $random.nextFloat() * 0.15F) * 0.02F * this$0.damage;
      if (distanceSqr > this$0.radius * this$0.radius * 0.15) {
         effectiveRadius += ($random.nextDouble() - 0.5) * this$0.radius * 0.2;
      }

      if (this$0.level.isInWorldBounds(blockpos) && blockpos.getCenter().distanceToSqr($center) <= effectiveRadius * effectiveRadius) {
         ProjectileExplosionEffects var10000 = ProjectileExplosionEffects.INSTANCE;
         Level var10001 = this$0.level;
         Intrinsics.checkNotNull(blockpos);
         BlockState var12 = var10000.blockState(var10001, blockpos);
         if (var12 == null) {
            return Unit.INSTANCE;
         }

         BlockState blockState = var12;
         float resistance = blockState.getBlock().defaultDestroyTime();
         if (blockState.getSoundType() == SoundType.METAL
            || blockState.getSoundType() == SoundType.COPPER
            || blockState.getSoundType() == SoundType.NETHERITE_BLOCK) {
            resistance *= 3.0F;
         }

         force *= (float)(1 - distanceSqr / (effectiveRadius * effectiveRadius));
         if (resistance != -1.0F
            && force > resistance
            && this$0.damageCalculator.shouldBlockExplode(this$0, (BlockGetter)this$0.level, blockpos, blockState, force)) {
            $set.add(blockpos.immutable());
         }
      }

      return Unit.INSTANCE;
   }

   private static final void explode$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final boolean explode$lambda$5(HeavyWarheadBlastPolicy $heavyBlast, Vec3 $position, Entity it) {
      Intrinsics.checkNotNullParameter($position, "$position");
      Intrinsics.checkNotNullParameter(it, "it");
      return it instanceof VehicleEntity
         && ($heavyBlast != null ? $heavyBlast.affects(Math.sqrt(((VehicleEntity)it).getBoundingBox().distanceToSqr($position))) : false);
   }

   private static final boolean explodeTnt$lambda$10(Entity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it instanceof VehicleEntity;
   }

   @JvmStatic
   public static final void addBlockDrops(
      @NotNull ObjectArrayList<com.mojang.datafixers.util.Pair<ItemStack, BlockPos>> pDropPositionArray, @NotNull ItemStack pStack, @NotNull BlockPos pPos
   ) {
      Companion.addBlockDrops(pDropPositionArray, pStack, pPos);
   }

   static {
      VehicleType[] var0 = new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.ARTILLERY};
      PUSHED_TYPES = SetsKt.setOf(var0);
   }

         public static final class Builder {
      @NotNull
      private final Entity directSource;
      @NotNull
      private final Level level;
      @Nullable
      private Entity sourceEntity;
      @Nullable
      private Entity attackerEntity;
      private float damage;
      private float radius;
      @NotNull
      private ParticleTool.ParticleType particleType;
      @NotNull
      private Supplier<BlockInteraction> destroyBlock;
      private int fireTime;
      private float damageMultiplier;
      @Nullable
      private DamageSource damageSource;
      @Nullable
      private Vec3 particlePosition;
      private boolean emitFx;
      @Nullable
      private ResourceLocation explosionCauseId;
      @Nullable
      private ResourceLocation explosionProfileId;
      @Nullable
      private Double tntEquivalentKg;
      @Nullable
      private Vec3 penetratorDirection;
      @Nullable
      private WarheadFragmentPolicy.Pattern fragmentPattern;
      @Nullable
      private Vec3 fragmentAxis;
      @Nullable
      private WarheadFragmentPolicy fallbackFragmentPolicy;
      @NotNull
      private Vec3 position;

      public Builder(@NotNull Entity directSource) {
         super();
         Intrinsics.checkNotNullParameter(directSource, "directSource");
         this.directSource = directSource;
         Level var10001 = this.directSource.level();
         Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
         this.level = var10001;
         this.particleType = ParticleTool.ParticleType.MINI;
         this.destroyBlock = CustomExplosion.Builder::destroyBlock$lambda$0;
         this.damageMultiplier = 1.0F;
         this.emitFx = true;
         this.sourceEntity = this.directSource;
         this.attackerEntity = this.directSource;
         this.position = new Vec3(this.directSource.getX(), this.directSource.getEyeY(), this.directSource.getZ());
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.position = var1;
      }

      @NotNull
      public final CustomExplosion.Builder source(@Nullable Entity source) {
         this.sourceEntity = source;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder attacker(@Nullable Entity attacker) {
         this.attackerEntity = attacker;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder damage(float damage) {
         this.damage = damage;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder radius(float radius) {
         this.radius = radius;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder withParticleType(@NotNull ParticleTool.ParticleType particleType) {
         Intrinsics.checkNotNullParameter(particleType, "particleType");
         this.particleType = particleType;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder emitFx(boolean emitFx) {
         this.emitFx = emitFx;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder explosionCause(@Nullable ResourceLocation causeId) {
         this.explosionCauseId = causeId;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder explosionProfile(@Nullable ResourceLocation profileId) {
         this.explosionProfileId = profileId;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder destroyBlock(@NotNull Supplier<BlockInteraction> destroyBlock) {
         Intrinsics.checkNotNullParameter(destroyBlock, "destroyBlock");
         this.destroyBlock = destroyBlock;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder keepBlock() {
         this.destroyBlock = CustomExplosion.Builder::keepBlock$lambda$1;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder fireTime(int fireTime) {
         this.fireTime = fireTime;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder damageMultiplier(float damageMultiplier) {
         this.damageMultiplier = damageMultiplier;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder damageSource(@Nullable DamageSource damageSource) {
         this.damageSource = damageSource;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder position(@NotNull Vec3 position) {
         Intrinsics.checkNotNullParameter(position, "position");
         this.position = position;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder particlePosition(@Nullable Vec3 particlePosition) {
         this.particlePosition = particlePosition;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder tntEquivalent(double kg) {
         this.tntEquivalentKg = kg;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder penetrator(@Nullable Vec3 direction) {
         this.penetratorDirection = direction;
         return this;
      }

      @NotNull
      public final CustomExplosion.Builder fragmentPattern(
         @Nullable WarheadFragmentPolicy.Pattern pattern, @Nullable Vec3 axis, @Nullable WarheadFragmentPolicy fallbackPolicy
      ) {
         this.fragmentPattern = pattern;
         this.fragmentAxis = axis;
         this.fallbackFragmentPolicy = fallbackPolicy;
         return this;
      }

      // $VF: synthetic method
      public static CustomExplosion.Builder fragmentPattern$default(
         CustomExplosion.Builder var0, WarheadFragmentPolicy.Pattern var1, Vec3 var2, WarheadFragmentPolicy var3, int var4, Object var5
      ) {
         if ((var4 & 2) != 0) {
            var2 = null;
         }

         if ((var4 & 4) != 0) {
            var3 = null;
         }

         return var0.fragmentPattern(var1, var2, var3);
      }

      public final void explode() {
         Level var2 = this.level;
         ServerLevel var10000 = var2 instanceof ServerLevel ? (ServerLevel)var2 : null;
         if ((var2 instanceof ServerLevel ? (ServerLevel)var2 : null) != null) {
            ServerLevel server = var10000;
            ProjectileExplosionEffects.INSTANCE.scoped(server, this.directSource, (Function0)(new Function0<Unit>() {
               public final void invoke() {
                  ((CustomExplosion.Builder)(this)).explodeInScope();
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke() {
                  this.invoke();
                  return Unit.INSTANCE;
               }
            }));
         }
      }

      private final void explodeInScope() {
         if (ProjectileCollisionQueries.allowsEffectCenter(this.level, this.position.x, this.position.y, this.position.z)) {
            DamageSource var10000;
            if (this.damageSource != null) {
               var10000 = this.damageSource;
            } else {
               RegistryAccess var18 = this.level.registryAccess();
               Intrinsics.checkNotNullExpressionValue(var18, "registryAccess(...)");
               var10000 = ModDamageTypes.causeCustomExplosionDamage(var18, this.sourceEntity, this.attackerEntity);
            }

            Intrinsics.checkNotNull(var10000);
            DamageSource source = var10000;
            BlockInteraction var19;
            if (ProjectileProfiles.suppressesVehicleBlockDamage(this.directSource)) {
               var19 = BlockInteraction.KEEP;
            } else {
               Object kg = this.destroyBlock.get();
               Intrinsics.checkNotNull(kg);
               var19 = (BlockInteraction)kg;
            }

            BlockInteraction blockInteraction = var19;
            double kg = this.tntEquivalentKg != null
               ? this.tntEquivalentKg
               : (this.directSource instanceof VehicleEntity ? 0.0 : TntEquivalents.resolve(this.directSource));
            TntBlast.Plan plan = TntBlast.plan(kg, this.penetratorDirection);
            float explosionRadius = plan != null ? Math.max(this.radius, (float)plan.getRadii().getModerate()) : this.radius;
            CustomExplosion customExplosion = new CustomExplosion(
                  this.level, this.directSource, source, this.damage, this.position.x, this.position.y, this.position.z, explosionRadius, blockInteraction
               )
               .setFireTime(this.fireTime)
               .setDamageMultiplier(this.damageMultiplier)
               .setTntPlan(plan)
               .setFragmentPattern(this.fragmentPattern, this.fragmentAxis, this.fallbackFragmentPolicy);
            customExplosion.explode();
            ForgeEventFactory.onExplosionStart(this.directSource.level(), customExplosion);
            customExplosion.finalizeExplosion(false);
            if (!PairedGunImpact.isAdditional(this.directSource)) {
               label84: {
                  if (plan != null) {
                     BlastRadii var20 = plan.getRadii();
                     if (var20 != null) {
                        var21 = (float)var20.getFireball();
                        break label84;
                     }
                  }

                  var21 = 0.0F;
               }

               float fireball = var21;
               float presentationRadius = plan != null ? (float)BlastModel.presentationRadius(this.radius, plan.getRadii()) : this.radius;
               Vec3 var22 = this.particlePosition;
               if (this.particlePosition == null) {
                  var22 = this.position;
               }

               Vec3 visualAt = var22;
               if (ProjectileCollisionQueries.allowsEffectCenter(this.level, visualAt.x, visualAt.y, visualAt.z)) {
                  Level var23 = this.directSource.level();
                  Intrinsics.checkNotNullExpressionValue(var23, "level(...)");
                  ParticleTool.dispatchExplosionFx(
                     var23,
                     new ExplosionFxContext(
                        this.directSource,
                        this.attackerEntity,
                        this.position,
                        visualAt,
                        presentationRadius,
                        this.emitFx,
                        plan != null ? TntBlast.particleType(this.particleType, presentationRadius) : this.particleType,
                        this.explosionCauseId,
                        this.explosionProfileId,
                        fireball
                     )
                  );
                  if (plan != null) {
                     Level var11 = this.level;
                     ServerLevel var24 = var11 instanceof ServerLevel ? (ServerLevel)var11 : null;
                     if ((var11 instanceof ServerLevel ? (ServerLevel)var11 : null) != null) {
                        ServerLevel it = var24;
                        int $i$a$_let_CustomExplosion$Builder$explodeInScope$1 = 0;
                        FireballMessage.Companion.send(it, visualAt, plan.getRadii().getFireball());
                     }
                  }

                  if (plan != null && plan.getProducesShockwave()) {
                     Level var15 = this.level;
                     ServerLevel var25 = var15 instanceof ServerLevel ? (ServerLevel)var15 : null;
                     if ((var15 instanceof ServerLevel ? (ServerLevel)var15 : null) != null) {
                        ServerLevel it = var25;
                        int $i$a$_let_CustomExplosion$Builder$explodeInScope$2 = 0;
                        ShockwaveMessage.Companion.send(it, visualAt, plan);
                     }
                  }
               }
            }
         }
      }

      private static final BlockInteraction destroyBlock$lambda$0() {
         return ExplosionConfig.explosionsBreakBlocks() ? BlockInteraction.DESTROY : BlockInteraction.KEEP;
      }

      private static final BlockInteraction keepBlock$lambda$1() {
         return BlockInteraction.KEEP;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void addBlockDrops(
         @NotNull ObjectArrayList<com.mojang.datafixers.util.Pair<ItemStack, BlockPos>> pDropPositionArray, @NotNull ItemStack pStack, @NotNull BlockPos pPos
      ) {
         Intrinsics.checkNotNullParameter(pDropPositionArray, "pDropPositionArray");
         Intrinsics.checkNotNullParameter(pStack, "pStack");
         Intrinsics.checkNotNullParameter(pPos, "pPos");
         int i = pDropPositionArray.size();

         for (int j = 0; j < i; j++) {
            com.mojang.datafixers.util.Pair pair = (com.mojang.datafixers.util.Pair)pDropPositionArray.get(j);
            ItemStack itemstack = (ItemStack)pair.getFirst();
            if (ItemEntity.areMergable(itemstack, pStack)) {
               ItemStack itemstack1 = ItemEntity.merge(itemstack, pStack, 16);
               pDropPositionArray.set(j, com.mojang.datafixers.util.Pair.of(itemstack1, pair.getSecond()));
               if (pStack.isEmpty()) {
                  return;
               }
            }
         }

         pDropPositionArray.add(com.mojang.datafixers.util.Pair.of(pStack, pPos));
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
