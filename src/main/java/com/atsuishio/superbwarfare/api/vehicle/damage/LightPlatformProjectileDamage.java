package com.atsuishio.superbwarfare.api.vehicle.damage;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LightPlatformProjectileDamage {
   @NotNull
   public static final LightPlatformProjectileDamage INSTANCE = new LightPlatformProjectileDamage();
   @NotNull
   private static final String RECEIPTS = "SBWLightPlatformHits";
   private static final ProjectileImpactResult NATIVE_EFFECTS = ProjectileImpactResult.builder(ProjectileImpactDisposition.DEFAULT)
      .suppressNativeModuleDamage(true)
      .build();

   private LightPlatformProjectileDamage() {
   }

   @JvmStatic
   @Nullable
   public static final ProjectileImpactResult resolve(@NotNull ProjectileImpactContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      if (context.getKind() == ProjectileImpactContext.Kind.ENTITY && !context.getProjectile().level().isClientSide) {
         Entity source = context.getTarget();
         VehicleEntity var10000 = source instanceof VehicleEntity ? (VehicleEntity)source : null;
         if ((source instanceof VehicleEntity ? (VehicleEntity)source : null) == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            Projectile hit = context.getProjectile();
            Projectile var11 = hit instanceof Projectile ? hit : null;
            if ((hit instanceof Projectile ? hit : null) == null) {
               return null;
            } else {
               Projectile projectile = var11;
               DamageSource var12 = context.getDamageSource();
               if (var12 == null) {
                  return null;
               } else {
                  DamageSource sourcex = var12;
                  if (!INSTANCE.qualifies(vehicle, projectile)) {
                     return null;
                  } else {
                     Entity var13 = sourcex.getEntity();
                     if ((var13 != null ? var13.getRootVehicle() : null) != vehicle) {
                        Entity var14 = projectile.getOwner();
                        if ((var14 != null ? var14.getRootVehicle() : null) != vehicle) {
                           if (vehicle.level() != projectile.level()) {
                              return null;
                           }

                           Vec3 hitx = context.getHitVec();
                           double var5 = hitx.x;
                           if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
                              var5 = hitx.y;
                              if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
                                 var5 = hitx.z;
                                 if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
                                    INSTANCE.apply(vehicle, projectile, sourcex);
                                    return NATIVE_EFFECTS;
                                 }
                              }
                           }

                           return null;
                        }
                     }

                     return null;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   @JvmStatic
   @Nullable
   public static final Boolean handleNativeDamage(@NotNull VehicleEntity vehicle, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      if (vehicle.computed().getLethalDirectCaliberMm() == null) {
         return null;
      } else {
         Entity var3 = source.getDirectEntity();
         Projectile var10000 = var3 instanceof Projectile ? (Projectile)var3 : null;
         if ((var3 instanceof Projectile ? (Projectile)var3 : null) == null) {
            return null;
         } else {
            Projectile projectile = var10000;
            if (projectile.getPersistentData().getCompound("SBWLightPlatformHits").contains(vehicle.getUUID().toString())) {
               return true;
            } else if (!source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(ModDamageTypes.CUSTOM_EXPLOSION)) {
               if ((source.is(DamageTypeTags.IS_PROJECTILE) || source.is(ModDamageTypes.PROJECTILE_HIT) || DamageTypeTool.isGunDamage(source))
                  && INSTANCE.qualifies(vehicle, projectile)) {
                  Entity var4 = source.getEntity();
                  if ((var4 != null ? var4.getRootVehicle() : null) != vehicle) {
                     Entity var5 = projectile.getOwner();
                     if ((var5 != null ? var5.getRootVehicle() : null) != vehicle) {
                        return vehicle.level().isClientSide ? false : INSTANCE.apply(vehicle, projectile, source);
                     }
                  }

                  return false;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      }
   }

   private final boolean qualifies(VehicleEntity vehicle, Projectile projectile) {
      Double var10000 = vehicle.computed().getLethalDirectCaliberMm();
      if (var10000 != null) {
         double threshold = var10000;
         var10000 = ProjectileCalibers.resolveMillimetres(projectile);
         if (var10000 == null) {
            return false;
         } else {
            double caliber = var10000;
            return !Double.isInfinite(threshold)
               && !Double.isNaN(threshold)
               && threshold > 0.0
               && !Double.isInfinite(caliber)
               && !Double.isNaN(caliber)
               && caliber >= threshold;
         }
      } else {
         return false;
      }
   }

   private final boolean apply(VehicleEntity vehicle, Projectile projectile, DamageSource source) {
      CompoundTag receipts = projectile.getPersistentData().getCompound("SBWLightPlatformHits");
      String var10000 = vehicle.getUUID().toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String key = var10000;
      if (receipts.contains(key)) {
         return true;
      } else if (receipts.size() >= 64) {
         return false;
      } else {
         ResolvedVehicleDamageResult result = vehicle.applyResolvedDamage(
            new ResolvedVehicleDamageRequest(
               source, RangesKt.coerceAtLeast(vehicle.computed().getMaxHealth(), 1.0F), ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, true, 24, null
            )
         );
         if (result.getAccepted()) {
            receipts.putBoolean(key, true);
            projectile.getPersistentData().put("SBWLightPlatformHits", (Tag)receipts);
         }

         Level var8 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var8, "level(...)");
         if (EliteDiagnostics.isEnabled(var8)) {
            Entity var9 = vehicle;
            Object[] var7 = new Object[]{
               "projectile",
               projectile.getUUID(),
               "caliber_mm",
               ProjectileCalibers.resolveMillimetres(projectile),
               "accepted",
               result.getAccepted(),
               "destroyed",
               result.getDestroyed(),
               "applied_hp",
               result.getAppliedDamage()
            };
            EliteDiagnostics.record(var9, "light_platform_damage", "DIRECT_CANNON_HIT", var7);
         }

         return result.getAccepted();
      }
   }
}
