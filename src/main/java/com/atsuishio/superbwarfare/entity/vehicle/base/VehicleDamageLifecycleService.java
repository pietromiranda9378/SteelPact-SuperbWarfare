package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileHits;
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage;
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy;
import com.atsuishio.superbwarfare.api.vehicle.damage.LightPlatformProjectileDamage;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSimulationPolicy;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.atsuishio.superbwarfare.world.phys.ProjectileContact;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.NotNull;

public final class VehicleDamageLifecycleService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final VehicleDamageTransaction<DamageSource, VehicleDestructionContext> transaction;

   public VehicleDamageLifecycleService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.transaction = new VehicleDamageTransaction<>(new VehicleDamageAccess<DamageSource, VehicleDestructionContext>() {
         @Override
         public boolean isServerAuthority() {
            return VehicleDamageLifecycleService.this.vehicle.level() instanceof ServerLevel;
         }

         @Override
         public boolean isWreck() {
            return VehicleDamageLifecycleService.this.vehicle.isWreck();
         }

         @Override
         public boolean isAlive() {
            return VehicleDamageLifecycleService.this.vehicle.isAlive();
         }

         @Override
         public float getHealth() {
            return VehicleDamageLifecycleService.this.vehicle.getHealth();
         }

         @Override
         public float getMaxHealth() {
            return VehicleDamageLifecycleService.this.vehicle.getMaxHealth();
         }

         public boolean acceptsSource(DamageSource source) {
            Intrinsics.checkNotNullParameter(source, "source");
            return VehicleDamageLifecycleService.this.vehicle.acceptsDamageSource(source);
         }

         public void reportDebug(DamageSource source, float amount) {
            Intrinsics.checkNotNullParameter(source, "source");
            VehicleDamageLifecycleService.this.vehicle.reportDamageDebug$superbwarfare(source, amount);
         }

         public float computeAfterModifiers(DamageSource source, float amount) {
            Intrinsics.checkNotNullParameter(source, "source");
            return VehicleDamageLifecycleService.this.vehicle.computeVehicleDamageAfterModifiers(source, amount);
         }

         public void commit(DamageSource source, float amount, ResolvedVehicleModulePolicy modulePolicy, boolean feedback) {
            Intrinsics.checkNotNullParameter(source, "source");
            Intrinsics.checkNotNullParameter(modulePolicy, "modulePolicy");
            VehicleDamageLifecycleService.this.commit(source, amount, modulePolicy, feedback);
         }

         public boolean invokeVanillaHurt(DamageSource source, float amount) {
            Intrinsics.checkNotNullParameter(source, "source");
            return VehicleDamageLifecycleService.this.vehicle.invokeVanillaHurt$superbwarfare(source, amount);
         }

         public VehicleDestructionContext defaultDestructionContext() {
            return VehicleDamageLifecycleService.this.vehicle.defaultDestructionContext();
         }

         public void destroy(VehicleDestructionContext context) {
            Intrinsics.checkNotNullParameter(context, "context");
            VehicleDamageLifecycleService.this.vehicle.destroy(context);
         }

      });
   }

   public final boolean acceptsSource(@NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (source.is(ModTags.DamageTypes.VEHICLE_IMMUNE)) {
         return false;
      } else {
         if (DamageTypeTool.isGunDamage(source) && source.getEntity() != null) {
            Entity var10000 = source.getEntity();
            Intrinsics.checkNotNull(var10000);
            if (var10000.getVehicle() == this.vehicle) {
               return false;
            }
         }

         Entity lastDriver = this.vehicle.getLastDriver();
         if (source.getEntity() != null && lastDriver != null && SeekTool.IS_FRIENDLY.test(lastDriver, source.getEntity()) && lastDriver.getTeam() != null) {
            Entity var3 = source.getEntity();
            Intrinsics.checkNotNull(var3);
            if (var3.getTeam() != null) {
               var3 = source.getEntity();
               Intrinsics.checkNotNull(var3);
               if (var3.getTeam() == lastDriver.getTeam()) {
                  var3 = source.getEntity();
                  Intrinsics.checkNotNull(var3);
                  Team var6 = var3.getTeam();
                  Intrinsics.checkNotNull(var6);
                  if (!var6.isAllowFriendlyFire() && source.getEntity() == lastDriver && !source.is(ModDamageTypes.VEHICLE_STRIKE)) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public final boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (ExternalMunitionBlasts.ownsVehicleDamage(source)) {
         return false;
      } else {
         VehicleHitObserver.Listener observer = VehicleHitObserver.getListener();
         float before = this.vehicle.getHealth();
         Boolean var10000 = AircraftMissileHits.handle(this.vehicle, source);
         boolean var6;
         if (var10000 != null) {
            var6 = var10000;
         } else {
            Boolean var7 = LightPlatformProjectileDamage.handleNativeDamage(this.vehicle, source);
            if (var7 != null) {
               var6 = var7;
            } else {
               var7 = AircraftProjectileDamage.handleNativeDamage(this.vehicle, source);
               var6 = var7 != null ? var7 : this.transaction.hurt(source, amount);
            }
         }

         boolean result = var6;
         if (observer != null) {
            observer.hit(this.vehicle, source, amount, before - this.vehicle.getHealth());
         }

         return result;
      }
   }

   @NotNull
   public final ResolvedVehicleDamageResult applyResolved(@NotNull ResolvedVehicleDamageRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      return this.transaction
         .applyResolved(
            request.getSource(), request.getAmount(), request.getLethal(), request.getModulePolicy(), request.getFeedback(), request.getDestructionContext()
         );
   }

   public final float computeAfterModifiers(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (source.is(ModTags.DamageTypes.BYPASSES_VEHICLE)) {
         return amount;
      }
      float computed = this.vehicle.getDamageModifier().compute(source, amount);
      return attenuateTaczSmallArms(source, computed);
   }

   private final float attenuateTaczSmallArms(DamageSource source, float amount) {
      if (amount <= 0.0F || source.is(DamageTypeTags.IS_EXPLOSION) || source.is(ModDamageTypes.CUSTOM_EXPLOSION)) {
         return amount;
      }
      Entity direct = source.getDirectEntity();
      boolean isTaczBullet = source.typeHolder().unwrapKey()
         .map(k -> "tacz".equals(k.location().getNamespace()))
         .orElse(false)
         || (direct != null && direct.getClass().getName().equals("com.tacz.guns.entity.EntityKineticBullet"));
      if (!isTaczBullet) {
         return amount;
      }
      Double caliberMm = direct instanceof Projectile p ? ProjectileCalibers.resolveMillimetres(p) : null;
      if (caliberMm != null && Double.isFinite(caliberMm)) {
         if (caliberMm >= 20.0) {
            return amount;
         }
         if (caliberMm >= 12.0) {
            return this.vehicle.isLightlyArmored() ? amount * 0.45F : amount * 0.10F;
         }
         return this.vehicle.isLightlyArmored() ? amount * 0.12F : 0.0F;
      }
      String ammoHint = "";
      if (direct != null) {
         try {
            Object id = direct.getClass().getMethod("getAmmoId").invoke(direct);
            if (id != null) {
               ammoHint = id.toString().toLowerCase(java.util.Locale.ROOT);
            }
         } catch (Throwable ignored) {
         }
      }
      if (ammoHint.contains("rpg") || ammoHint.contains("at4") || ammoHint.contains("40mm")
          || ammoHint.contains("35mm") || ammoHint.contains("30mm") || ammoHint.contains("25mm")
          || ammoHint.contains("20mm") || ammoHint.contains("23x") || ammoHint.contains("90mm") || ammoHint.contains("120mm")) {
         return amount;
      }
      if (ammoHint.contains("50bmg") || ammoHint.contains("127x") || ammoHint.contains("12.7")
          || ammoHint.contains("145x") || ammoHint.contains("14.5") || ammoHint.contains("50_bmg")) {
         return this.vehicle.isLightlyArmored() ? amount * 0.45F : amount * 0.10F;
      }
      return this.vehicle.isLightlyArmored() ? amount * 0.12F : 0.0F;
   }

   private final void commit(DamageSource source, float amount, ResolvedVehicleModulePolicy modulePolicy, boolean feedback) {
      this.vehicle.setCrash(source.is(ModDamageTypes.VEHICLE_STRIKE));
      if (source.getEntity() != null) {
         VehicleEntity var10000 = this.vehicle;
         Entity var10001 = source.getEntity();
         Intrinsics.checkNotNull(var10001);
         var10000.setLastAttackerUUID(var10001.getStringUUID());
      }

      Entity projectile = source.getDirectEntity();
      boolean suppressNativeModuleDamage = projectile instanceof ProjectileImpactDamagePolicy
         && ((ProjectileImpactDamagePolicy)projectile).suppressesNativeVehicleModuleDamage();
      OBB.Part appliedPart = OBB.Part.EMPTY;
      float leftBefore = this.vehicle.getLeftWheelHealth();
      float rightBefore = this.vehicle.getRightWheelHealth();
      if (modulePolicy == ResolvedVehicleModulePolicy.APPLY_NATIVE && !suppressNativeModuleDamage && projectile instanceof Projectile) {
         OBBHitter accessor = OBBHitter.Companion.getInstance(projectile);
         ProjectileContact var15 = accessor.sbw$getProjectileContact();
         OBB.Part part = var15 != null
            ? var15.partFor(this.vehicle.getUUID(), this.vehicle.level().getGameTime(), source.is(DamageTypeTags.IS_EXPLOSION))
            : null;
         OBB.Part var16 = part;
         if (part == null) {
            var16 = OBB.Part.EMPTY;
         }

         appliedPart = var16;
         if (part != null) {
            switch (part) {
               case TURRET:
                  this.vehicle.setTurretHealth(RangesKt.coerceAtLeast(this.vehicle.getTurretHealth() - amount, 0.0F));
                  break;
               case WHEEL_LEFT:
                  this.vehicle.setLeftWheelHealth(RangesKt.coerceAtLeast(this.vehicle.getLeftWheelHealth() - amount, 0.0F));
                  break;
               case WHEEL_RIGHT:
                  this.vehicle.setRightWheelHealth(RangesKt.coerceAtLeast(this.vehicle.getRightWheelHealth() - amount, 0.0F));
                  break;
               case MAIN_ENGINE:
                  this.vehicle.setMainEngineHealth(RangesKt.coerceAtLeast(this.vehicle.getMainEngineHealth() - amount, 0.0F));
                  break;
               case SUB_ENGINE:
                  this.vehicle.setSubEngineHealth(RangesKt.coerceAtLeast(this.vehicle.getSubEngineHealth() - amount, 0.0F));
            }
         }
      }

      this.vehicle.setLastDamageSource(source);
      this.vehicle.setLastDamageStamp(this.vehicle.level().getGameTime());
      float healthBefore = this.vehicle.getHealth();
      this.vehicle.onHurt(amount, source.getEntity(), feedback);
      if (feedback && healthBefore > 0.0F && !this.vehicle.isWreck()) {
         this.vehicle.sendHitFeedback(source, healthBefore - this.vehicle.getHealth(), healthBefore > 0.0F && this.vehicle.getHealth() <= 0.0F);
      }

      FarVehicleSimulationPolicy.INSTANCE.wakeAfterDamage(this.vehicle, amount);
      Level var17 = this.vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var17, "level(...)");
      if (EliteDiagnostics.isEnabled(var17)) {
         Entity var18 = this.vehicle;
         Object[] var14 = new Object[26];
         var14[0] = "source";
         var14[1] = source.getMsgId();
         var14[2] = "owner";
         Entity var10005 = source.getEntity();
         var14[3] = var10005 != null ? var10005.getUUID() : null;
         var14[4] = "direct_entity";
         var10005 = source.getDirectEntity();
         var14[5] = var10005 != null ? var10005.getUUID() : null;
         var14[6] = "requested_damage";
         var14[7] = amount;
         var14[8] = "health_before";
         var14[9] = healthBefore;
         var14[10] = "health_after";
         var14[11] = this.vehicle.getHealth();
         var14[12] = "contact_part";
         var14[13] = appliedPart;
         var14[14] = "left_track_before";
         var14[15] = leftBefore;
         var14[16] = "left_track_after";
         var14[17] = this.vehicle.getLeftWheelHealth();
         var14[18] = "right_track_before";
         var14[19] = rightBefore;
         var14[20] = "right_track_after";
         var14[21] = this.vehicle.getRightWheelHealth();
         var14[22] = "module_policy";
         var14[23] = modulePolicy;
         var14[24] = "native_modules_suppressed";
         var14[25] = suppressNativeModuleDamage;
         EliteDiagnostics.record(var18, "damage", "hull_commit", var14);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[OBB.Part.values().length];

         try {
            var0[OBB.Part.TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[OBB.Part.WHEEL_LEFT.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[OBB.Part.WHEEL_RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[OBB.Part.MAIN_ENGINE.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[OBB.Part.SUB_ENGINE.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
