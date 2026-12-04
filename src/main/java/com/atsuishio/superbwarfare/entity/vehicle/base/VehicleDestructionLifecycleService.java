package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCombatEffects;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.destruction.TurretEjectionPolicy;
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext;
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;

public final class VehicleDestructionLifecycleService {
   @NotNull
   private final VehicleEntity vehicle;
   @Nullable
   private VehicleDestructionContext activeContext;
   private boolean farDeathPublished;

   public VehicleDestructionLifecycleService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
   }

   @Nullable
   public final VehicleDestructionContext getActiveContext() {
      return this.activeContext;
   }

   public final void setActiveContext(@Nullable VehicleDestructionContext var1) {
      this.activeContext = var1;
   }

   private final boolean getAircraft() {
      return this.vehicle.getVehicleType() == VehicleType.AIRPLANE || this.vehicle.getVehicleType() == VehicleType.HELICOPTER;
   }

   private final void publishFarDeath() {
      if (!this.farDeathPublished && !this.vehicle.level().isClientSide) {
         this.farDeathPublished = true;
         if (this.vehicle.getAircraftWreckStart() < 0L) {
            this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime());
         }

         if (this.getAircraft()) {
            AircraftCombatEffects.aircraftBreakup(this.vehicle);
         } else if (this.vehicle.computed().getDestroyInfo().getDeathBurst() && this.vehicle.computed().getDeathChargeKg() <= 0.0) {
            ExplosionBurstMessage.Companion.sendFarDeath(this.vehicle);
         }
      }
   }

   public final void tickAfterVanilla() {
      boolean wasWreckAtTickStart = this.vehicle.isWreck();
      if (!this.vehicle.level().isClientSide
         && !this.vehicle.isWreck()
         && AircraftWreckBreakup.mask(this.vehicle) != 0
         && (
            this.vehicle.isInFluidType()
               || this.vehicle.hasRecentFixedWingWorldContact() && this.vehicle.level().getGameTime() - this.vehicle.getAircraftWreckStart() >= 10L
         )) {
         this.vehicle.setCrash(true);
         RegistryAccess var10000 = this.vehicle.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10000, "registryAccess(...)");
         Entity var10001 = this.vehicle;
         Entity var10002 = this.vehicle.getLastDriver();
         if (var10002 == null) {
            var10002 = this.vehicle;
         }

         DamageSource source = ModDamageTypes.causeVehicleStrikeDamage(var10000, var10001, var10002);
         this.vehicle
            .applyResolvedDamage(
               new ResolvedVehicleDamageRequest(source, this.vehicle.getMaxHealth(), ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, true)
            );
      }

      if (this.vehicle.level() instanceof ServerLevel && this.vehicle.getHealth() <= 0.0F && !this.vehicle.isWreck()) {
         this.publishFarDeath();
         this.vehicle.setWreck(true);
         this.vehicle.destroy();
      }

      if (this.vehicle.isWreck()) {
         if (!this.vehicle.level().isClientSide && this.vehicle.getAircraftWreckStart() < 0L) {
            this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime());
         }

         int ownLifetime = this.vehicle.computed().getDestroyInfo().getWreckLifetimeTicks();
         if (!this.vehicle.level().isClientSide
            && this.vehicle.level().getGameTime() - this.vehicle.getAircraftWreckStart() >= (ownLifetime > 0 && !this.getAircraft() ? ownLifetime : 400L)) {
            this.vehicle.discard();
            this.vehicle.generateWreckageLoot();
         } else {
            if (this.getAircraft()) {
               AircraftWreckBreakup.INSTANCE.update(this.vehicle);
            }

            boolean aircraft = this.vehicle.getVehicleType() == VehicleType.AIRPLANE || this.vehicle.getVehicleType() == VehicleType.HELICOPTER;
            boolean destructiveFixedWingContact = this.vehicle.hasRecentFixedWingWorldContact();
            if (aircraft
               && (this.vehicle.onGround() || this.vehicle.isInFluidType() || destructiveFixedWingContact || this.vehicle.getAircraftWreckImpactTime() >= 0L)
               && !this.vehicle.getSympatheticDetonated()) {
               this.vehicle.setSympatheticDetonated(true);
               DestroyInfo destroyInfo = this.vehicle.computed().getDestroyInfo();
               if (destroyInfo.getExplodePassengers()) {
                  if (this.vehicle.getCrash() && destroyInfo.getCrashPassengers()) {
                     this.vehicle.invokeCrashPassengers$superbwarfare();
                  } else {
                     this.vehicle.invokeExplodePassengers$superbwarfare();
                  }
               }

               this.vehicle.vehicleExplosion(destroyInfo);
               this.vehicle.ejectPassengers();
            }

            if ((wasWreckAtTickStart || aircraft)
               && this.vehicle.getHealth() <= -this.vehicle.getMaxHealth()
               && (!aircraft || this.vehicle.getSympatheticDetonated())) {
               this.vehicle.discard();
               if (!this.vehicle.computed().getDestroyInfo().getDeathBurst()) {
                  this.vehicle.generateWreckageLoot();
                  return;
               }

               double wreckPopKg = VehicleDestructionLifecycleServiceKt.wreckDisposalChargeKg$default(
                  this.vehicle.computed().getDeathChargeKg(), false, 2, null
               );
               this.vehicle
                  .createCustomExplosion()
                  .radius(0.0F)
                  .damage(0.0F)
                  .tntEquivalent(wreckPopKg)
                  .withParticleType(ParticleTool.ParticleType.SMALL)
                  .keepBlock()
                  .explode();
               this.vehicle.generateWreckageLoot();
            }

            if (!aircraft) {
               this.vehicle.ejectPassengers();
            }
         }
      }
   }

   public final void destroyBase() {
      VehicleDestructionContext var10000 = this.activeContext;
      if (this.activeContext == null) {
         var10000 = this.vehicle.defaultDestructionContext();
      }

      VehicleDestructionContext resolvedContext = var10000;
      this.activeContext = resolvedContext;
      this.performDestruction(resolvedContext);
   }

   public final void destroy(@NotNull VehicleDestructionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      this.publishFarDeath();
      this.activeContext = context;
      this.vehicle.setWreck(true);
      this.vehicle.destroy();
   }

   public final void vehicleExplosion(@NotNull DestroyInfo destroyInfo) {
      Intrinsics.checkNotNullParameter(destroyInfo, "destroyInfo");
      VehicleDestructionContext var10000 = this.activeContext;
      if (this.activeContext == null) {
         var10000 = this.vehicle.defaultDestructionContext();
      }

      VehicleDestructionContext context = var10000;
      this.performVehicleExplosion(destroyInfo, context);
   }

   public final void vehicleExplosion(@NotNull DestroyInfo destroyInfo, @NotNull VehicleDestructionContext context) {
      Intrinsics.checkNotNullParameter(destroyInfo, "destroyInfo");
      Intrinsics.checkNotNullParameter(context, "context");
      this.activeContext = context;
      this.performVehicleExplosion(destroyInfo, context);
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private final void performDestruction(VehicleDestructionContext context) {
      this.publishFarDeath();
      this.vehicle.setWreck(true);
      DestroyInfo destroyInfo = this.vehicle.computed().getDestroyInfo();
      if (!this.getAircraft() && !destroyInfo.getNoWreck() && this.vehicle.getHealth() <= -this.vehicle.getMaxHealth()) {
         this.vehicle.setHealth(RangesKt.coerceAtMost(-this.vehicle.getMaxHealth() + 1.0F, 0.0F));
      }

      if (this.vehicle.getVehicleType() != VehicleType.AIRPLANE && this.vehicle.getVehicleType() != VehicleType.HELICOPTER) {
         if (destroyInfo.getExplodePassengers()) {
            if (this.vehicle.getCrash() && destroyInfo.getCrashPassengers()) {
               this.vehicle.invokeCrashPassengers$superbwarfare();
            } else {
               this.vehicle.invokeExplodePassengers$superbwarfare();
            }
         }

         this.vehicle.vehicleExplosion(destroyInfo);
      }

      Object var10000;

      context.turretPolicy();
      boolean ejectTurret = switch (var10000 == null ? -1 : VehicleDestructionLifecycleService.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var10000).ordinal()]) {
         case 1 -> destroyInfo.getSympatheticDetonation() && Math.random() < destroyInfo.getSympatheticDetonationChance();
         case 2 -> false;
         case 3 -> true;
         default -> throw new NoWhenBranchMatchedException();
      };
      if (this.vehicle.hasTurret() && this.vehicle.allowsTurretEjection() && ejectTurret && !this.vehicle.getSympatheticDetonated()) {
         this.spawnTurretWreck(destroyInfo, context);
      }

      if (destroyInfo.getNoWreck() && !this.getAircraft()) {
         this.vehicle.discard();
      }
   }

   private final void spawnTurretWreck(DestroyInfo destroyInfo, VehicleDestructionContext context) {
      this.vehicle.setSympatheticDetonated(true);
      if (this.vehicle.getAircraftWreckStart() < 0L) {
         this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime());
      }

      Vec3 nativeDirection = this.vehicle.getUpVec(1.0F).add(this.vehicle.getDeltaMovement().add(new Vec3(0.0, this.vehicle.computed().getGravity(), 0.0)));
      double nativeRandomScale = (Math.random() - 0.5) * 0.4 + 1;
      Vec3 var10000 = context.turretImpulse();
      if (var10000 == null) {
         var10000 = new Vec3(nativeDirection.x, nativeDirection.y, nativeDirection.z)
            .normalize()
            .add(
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare(),
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare(),
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare()
            )
            .scale(destroyInfo.getSympatheticDetonationForce() * nativeRandomScale);
      }

      Vec3 launch;
      ResourceLocation vehicleId;
      label24: {
         launch = var10000;
         vehicleId = ForgeRegistries.ENTITY_TYPES.getKey(this.vehicle.getType());
         var10000 = this.vehicle.getTurretPos();
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_VehicleDestructionLifecycleService$spawnTurretWreck$start$1 = 0;
            var10000 = this.vehicle.position().add(it);
            if (var10000 != null) {
               break label24;
            }
         }

         var10000 = new Vec3(this.vehicle.getX(), this.vehicle.getEyeY(), this.vehicle.getZ());
      }

      Vec3 start = var10000;
      if (!VehicleDestructionContexts.cosmeticTurret(vehicleId)) {
         Intrinsics.checkNotNull(launch);
         this.spawnTurretWreckEntity(start, launch, vehicleId, context);
      } else {
         this.vehicle.setAircraftWreckMotionX((float)RangesKt.coerceIn(launch.x, -99.0, 99.0));
         this.vehicle.setAircraftWreckMotionY((float)RangesKt.coerceIn(launch.y, -99.0, 99.0));
         this.vehicle.setAircraftWreckMotionZ((float)RangesKt.coerceIn(launch.z, -99.0, 99.0));
         ResourceLocation var14 = context.turretCrushPolicyId();
         if (var14 != null) {
            ResourceLocation crushPolicy = var14;
            TurretLandingCrush var15 = TurretLandingCrush.INSTANCE;
            VehicleEntity var10001 = this.vehicle;
            Intrinsics.checkNotNull(launch);
            var15.start(var10001, start, launch, crushPolicy);
         }
      }
   }

   private final void spawnTurretWreckEntity(Vec3 position, Vec3 launch, ResourceLocation vehicleId, VehicleDestructionContext context) {
      String var8 = null;
      Object var10002 = ModEntities.TURRET_WRECK.get();
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      var10002 = (EntityType)var10002;
      Level var10003 = this.vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
      TurretWreckEntity turretWreckEntity = new TurretWreckEntity((EntityType<TurretWreckEntity>)var10002, var10003);
      turretWreckEntity.setPos(position.x, position.y, position.z);
      turretWreckEntity.setDeltaMovement(launch);
      Quaterniond quaternion = VectorTool.combineRotationsTurret(1.0F, this.vehicle);
      turretWreckEntity.setVehicleName(String.valueOf(vehicleId));
      ResourceLocation var10001 = context.wreckVisualId();
      if (var10001 == null) {
         var10001 = vehicleId;
      }

      label14: {
         turretWreckEntity.setWreckVisualId(String.valueOf(var10001));
         var10001 = context.turretCrushPolicyId();
         if (var10001 != null) {
            var8 = var10001.toString();
            if (var8 != null) {
               break label14;
            }
         }

         var8 = "";
      }

      turretWreckEntity.setCrushPolicyId(var8);
      turretWreckEntity.setXRot(this.vehicle.getTurretPitch(1.0F));
      turretWreckEntity.setYRot(-((float)VehicleVecUtils.getYRotFromVector(this.vehicle.getBarrelVector(1.0F))));
      turretWreckEntity.setQuaternion0(quaternion);
      turretWreckEntity.setQuaternion(quaternion);
      this.vehicle.level().addFreshEntity(turretWreckEntity);
   }

   private final void performVehicleExplosion(DestroyInfo destroyInfo, VehicleDestructionContext context) {
      float radius = destroyInfo.getExplosionRadius();
      double charge = this.vehicle.computed().getDeathChargeKg();
      if (charge > 0.0 && TntBlast.active(charge)) {
         ResourceLocation var10001 = context.explosionCauseId();
         double kg = charge * (Intrinsics.areEqual(var10001 != null ? var10001.getPath() : null, "ammo_rack") ? 2.0 : 1.0);
         Mod.Companion.queueServerWork(1, () -> VehicleDestructionLifecycleService.performVehicleExplosion$lambda$1(this, context, kg));
      } else if (!(radius <= 0.0F)) {
         Mod.Companion.queueServerWork(1, () -> VehicleDestructionLifecycleService.performVehicleExplosion$lambda$3(this, context, radius, destroyInfo));
      }
   }

   private static final void performVehicleExplosion$lambda$1(VehicleDestructionLifecycleService this$0, VehicleDestructionContext $context, double $kg) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($context, "$context");
      CustomExplosion.Builder explosion = this$0.vehicle
         .createCustomExplosion($context)
         .radius(0.0F)
         .damage(0.0F)
         .tntEquivalent($kg)
         .withParticleType(ParticleTool.ParticleType.MINI)
         .emitFx($context.emitExplosionFx())
         .explosionCause($context.explosionCauseId())
         .explosionProfile($context.explosionProfileId())
         .keepBlock();
      Vec3 var10000 = $context.particlePosition();
      if (var10000 != null) {
         Vec3 p0 = var10000;
         int $i$a$_let_VehicleDestructionLifecycleService$performVehicleExplosion$1$1 = 0;
         explosion.particlePosition(p0);
      }

      Mod.LOGGER
         .info(
            "[Blast Damage] death explosion vehicle={} tnt_kg={} cause={}",
            ForgeRegistries.ENTITY_TYPES.getKey(this$0.vehicle.getType()),
            $kg,
            $context.explosionCauseId()
         );
      explosion.explode();
   }

   private static final void performVehicleExplosion$lambda$3(
      VehicleDestructionLifecycleService this$0, VehicleDestructionContext $context, float $radius, DestroyInfo $destroyInfo
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($destroyInfo, "$destroyInfo");
      CustomExplosion.Builder explosion = this$0.vehicle
         .createCustomExplosion($context)
         .radius($radius)
         .damage($destroyInfo.getExplosionDamage())
         .withParticleType($destroyInfo.getParticleType())
         .emitFx($context.emitExplosionFx())
         .explosionCause($context.explosionCauseId())
         .explosionProfile($context.explosionProfileId())
         .keepBlock();
      Vec3 var10000 = $context.particlePosition();
      if (var10000 != null) {
         Vec3 p0 = var10000;
         int $i$a$_let_VehicleDestructionLifecycleService$performVehicleExplosion$2$1 = 0;
         explosion.particlePosition(p0);
      }

      explosion.explode();
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[TurretEjectionPolicy.values().length];

         try {
            var0[TurretEjectionPolicy.DEFAULT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[TurretEjectionPolicy.KEEP_ATTACHED.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[TurretEjectionPolicy.FORCE_EJECT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
