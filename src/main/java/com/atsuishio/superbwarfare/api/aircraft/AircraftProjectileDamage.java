package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.NativeVehicleHitFeedback;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactVisualPolicy;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.JavelinMissileEntity;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity;
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.atsuishio.superbwarfare.tools.blast.StruckVehicles;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftProjectileDamage {
   @NotNull
   public static final AircraftProjectileDamage INSTANCE = new AircraftProjectileDamage();
   private static final ProjectileImpactResult NATIVE_FOLLOWUP = ProjectileImpactResult.builder(ProjectileImpactDisposition.DEFAULT)
      .suppressNativeModuleDamage(true)
      .suppressDefaultExplosion(true)
      .visualPolicy(ProjectileImpactVisualPolicy.SUPPRESS)
      .build();
   private static final ProjectileImpactResult INVALID_CONTACT = ProjectileImpactResult.builder(ProjectileImpactDisposition.CONSUME).build();
   private static final double RAY_BACK = 4.0;
   private static final double RAY_ON = 12.0;
   @NotNull
   private static final String STRUCK_SECTIONS = "SBWAircraftStruckSections";

   private AircraftProjectileDamage() {
   }

   @JvmStatic
   public static final boolean isAircraft(@Nullable Entity entity) {
      return entity instanceof VehicleEntity && AircraftProjectileHitPolicy.appliesTo(((VehicleEntity)entity).getVehicleType());
   }

   @JvmStatic
   @Nullable
   public static final ProjectileImpactResult resolve(@NotNull ProjectileImpactContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      if (context.getKind() == ProjectileImpactContext.Kind.ENTITY && !context.getProjectile().level().isClientSide && isAircraft(context.getTarget())) {
         Entity var10000 = context.getTarget();
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
         VehicleEntity vehicle = (VehicleEntity)var10000;
         if (vehicle.level() != context.getProjectile().level()) {
            return INVALID_CONTACT;
         } else {
            Vec3 hit = context.getHitVec();
            double var3 = hit.x;
            if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
               var3 = hit.y;
               if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                  var3 = hit.z;
                  if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                     AircraftProjectileDamage var7 = INSTANCE;
                     Projectile var10002 = context.getProjectile();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getProjectile(...)");
                     DamageSource var10003 = context.getDamageSource();
                     if (var10003 == null) {
                        return INVALID_CONTACT;
                     }

                     var7.applyPhysicalHit(vehicle, var10002, var10003, context);
                     return NATIVE_FOLLOWUP;
                  }
               }
            }

            return INVALID_CONTACT;
         }
      } else {
         return null;
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   @Nullable
   public static final Boolean handleNativeDamage(@NotNull VehicleEntity vehicle, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      if (!isAircraft(vehicle)) {
         return null;
      } else {
         Entity route = source.getDirectEntity();
         Projectile var10000 = route instanceof Projectile ? (Projectile)route : null;
         if ((route instanceof Projectile ? (Projectile)route : null) == null) {
            return null;
         } else {
            Projectile projectile = var10000;
            if (projectile.level() != vehicle.level()) {
               return null;
            } else {
               boolean externalMissile = ExternalMunitionBlasts.isExternal((Entity)projectile)
                  || source.typeHolder().unwrapKey().map(_a0 -> AircraftProjectileDamage.handleNativeDamage$lambda$1(tmp0, _a0)).orElse(false);
               Object var10002;
               Intrinsics.checkNotNullExpressionValue(var10002, "getPersistentData(...)");
               Object var10003;
               Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
               Object var6;
               Object var10001;
               AircraftProjectileDamageRoute route = var6.nativeRoute$superbwarfare(
                  var10001.contains((CompoundTag)var10002, (UUID)var10003),
                  !externalMissile && (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(ModDamageTypes.CUSTOM_EXPLOSION)),
                  externalMissile || source.is(DamageTypeTags.IS_PROJECTILE) || source.is(ModDamageTypes.PROJECTILE_HIT) || DamageTypeTool.isGunDamage(source)
               );

               projectile.getPersistentData();
               vehicle.getUUID();
               return switch (route) {
                  case UNRELATED -> null;
                  case DUPLICATE -> true;
                  case PHYSICAL_HIT -> vehicle.level().isClientSide ? false : applyPhysicalHit$default(INSTANCE, vehicle, projectile, source, null, 8, null);
                  default -> throw new NoWhenBranchMatchedException();
               };
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final AircraftHitRules.Kind kindOf(@NotNull Projectile projectile, @Nullable Double caliber) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      ProjectileCombatDescriptor var2 = ProjectileProfiles.combatDescriptor((Entity)projectile);
      if (var2 != null) {
         int $i$a$_let_AircraftProjectileDamage$kindOf$1 = 0;
         ResourceLocation var10000 = var2.getMunitionType();
         return AircraftHitRules.kind(var10000 != null ? var10000.getPath() : null, var2.getHullDamageClass().name(), caliber);
      } else {
         return projectile instanceof JavelinMissileEntity || projectile instanceof WireGuideMissileEntity
            ? AircraftHitRules.Kind.ATGM
            : (
               projectile instanceof SwarmDroneEntity
                  ? AircraftHitRules.Kind.ROCKET
                  : (
                     projectile instanceof MissileProjectile
                        ? AircraftHitRules.Kind.MISSILE
                        : (
                           !(projectile instanceof SmallRocketEntity)
                                 && !(projectile instanceof MediumRocketEntity)
                                 && !(projectile instanceof RpgRocketStandardEntity)
                                 && !(projectile instanceof RpgRocketTBGEntity)
                              ? (
                                 projectile instanceof CannonShellEntity
                                    ? AircraftHitRules.Kind.TANK_SHELL
                                    : (
                                       ExternalMunitionBlasts.isExternal((Entity)projectile)
                                          ? AircraftHitRules.Kind.MISSILE
                                          : AircraftHitRules.kind(null, null, caliber)
                                    )
                              )
                              : AircraftHitRules.Kind.ROCKET
                        )
                  )
            );
      }
   }

   private final List<ResourceLocation> struckSections(VehicleEntity vehicle, Projectile projectile, ProjectileImpactContext context) {
      Vec3 previous;
      Vec3 current;
      Vec3 motion;
      Vec3 var22;
      label61: {
         previous = new Vec3(projectile.xo, projectile.yo, projectile.zo);
         current = projectile.position();
         Vec3 path = current.subtract(previous);
         motion = path.lengthSqr() > 1.0E-12 ? path : projectile.getDeltaMovement();
         if (context != null) {
            var22 = context.getIncomingVelocity();
            if (var22 != null) {
               Vec3 var11 = var22;
               int $i$a$_takeIf_AircraftProjectileDamage$struckSections$incoming$1 = 0;
               var22 = var11.lengthSqr() > 1.0E-12 ? var11 : null;
               if (var22 != null) {
                  break label61;
               }
            }
         }

         var22 = motion;
      }

      Vec3 incoming = var22;
      if (context != null && incoming.lengthSqr() > 1.0E-12) {
         Vec3 direction = incoming.normalize();
         Vec3 var10001 = context.getHitVec().subtract(direction.scale(4.0));
         Intrinsics.checkNotNullExpressionValue(var10001, "subtract(...)");
         Vec3 var10002 = context.getHitVec().add(direction.scale(12.0));
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         List var16 = vehicle.aircraftHitModules(var10001, var10002);
         int $i$a$_takeIf_AircraftProjectileDamage$struckSections$1 = 0;
         List var10 = !var16.isEmpty() ? var16 : null;
         if (var10 != null) {
            $i$a$_takeIf_AircraftProjectileDamage$struckSections$1 = 0;
            return var10;
         }
      }

      if (motion.lengthSqr() > 1.0E-12) {
         Vec3 direction = motion.normalize();
         Vec3 var23 = previous.subtract(direction.scale(4.0));
         Intrinsics.checkNotNullExpressionValue(var23, "subtract(...)");
         Vec3 var24 = current.add(direction.scale(12.0));
         Intrinsics.checkNotNullExpressionValue(var24, "add(...)");
         List var17 = vehicle.aircraftHitModules(var23, var24);
         int $i$a$_takeIf_AircraftProjectileDamage$struckSections$3 = 0;
         List var15 = !var17.isEmpty() ? var17 : null;
         if (var15 != null) {
            $i$a$_takeIf_AircraftProjectileDamage$struckSections$3 = 0;
            return var15;
         }
      }

      return CollectionsKt.listOf(AircraftDamageSections.moduleId("fuselage", 1));
   }

   @JvmStatic
   @NotNull
   public static final Set<ResourceLocation> directlyStruck(@Nullable Entity projectile, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (projectile != null) {
         CompoundTag var10000 = projectile.getPersistentData();
         if (var10000 != null) {
            var10000 = var10000.getCompound("SBWAircraftStruckSections");
            if (var10000 != null) {
               String var27 = var10000.getString(vehicle.getStringUUID());
               if (var27 != null) {
                  String list = var27;
                  CharSequence var28 = list;
                  char[] $this$mapNotNull$iv = new char[]{','};
                  Iterable $this$filter$iv = StringsKt.split$default(var28, $this$mapNotNull$iv, false, 0, 6, null);
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : $this$filter$iv) {
                     String it = (String)element$iv$iv;
                     int $i$a$_filter_AircraftProjectileDamage$directlyStruck$1 = 0;
                     if (it.length() > 0) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  var var19 = (Iterable & List)destination$iv$iv;
                  $i$f$filter = 0;
                  destination$iv$iv = new ArrayList();
                  $i$f$filterTo = 0;
                  int $i$f$forEach = 0;

                  for (Object element$iv$iv$iv : var19) {
                     int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                     String it = (String)element$iv$iv$iv;
                     int $i$a$_mapNotNull_AircraftProjectileDamage$directlyStruck$2 = 0;
                     ResourceLocation var29 = ResourceLocation.tryParse(it);
                     if (var29 != null) {
                        Object it$iv$iv = var29;
                        int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                        destination$iv$iv.add(it$iv$iv);
                     }
                  }

                  return CollectionsKt.toSet((Iterable & List)destination$iv$iv);
               }
            }
         }
      }

      return SetsKt.emptySet();
   }

   private final void recordStruck(Projectile projectile, VehicleEntity vehicle, Collection<? extends ResourceLocation> ids) {
      CompoundTag tag = projectile.getPersistentData().getCompound("SBWAircraftStruckSections");
      if (tag.size() < 16 || tag.contains(vehicle.getStringUUID())) {
         tag.putString(vehicle.getStringUUID(), CollectionsKt.joinToString$default(ids, ",", null, null, 0, null, null, 62, null));
         projectile.getPersistentData().put("SBWAircraftStruckSections", (Tag)tag);
      }
   }

   private final boolean applySectionHit(
      VehicleEntity vehicle,
      Projectile projectile,
      DamageSource source,
      List<? extends ResourceLocation> sections,
      double damage,
      AircraftHitRules.Kind kind,
      Double caliber,
      float healthBefore
   ) {
      ArrayList took = new ArrayList();

      for (ResourceLocation id : sections) {
         if (vehicle.isWreck()) {
            break;
         }

         ResourceLocation var10000 = AircraftDamageSections.damage(vehicle, id, damage, source);
         if (var10000 != null) {
            ResourceLocation struck = var10000;
            took.add(struck);
            VehicleModuleState state = vehicle.getVehicleModuleState(struck);
            Locale var10002 = Locale.ROOT;
            Object[] var15 = new Object[]{
               id.getPath(),
               struck.getPath(),
               damage,
               state != null ? state.getHealth() : 0.0F,
               state != null ? state.getMaxHealth() : 0.0F,
               (state != null ? state.getDestroyed() : false) ? " BROKEN" : "",
               vehicle.getHealth(),
               vehicle.getMaxHealth()
            };
            String var16 = String.format(var10002, "hit=%s took=%s damage=%.1f hp=%.1f/%.0f%s hull=%.1f/%.0f", var15);
            Intrinsics.checkNotNullExpressionValue(var16, "format(...)");
            AircraftDamageLog.event(vehicle, "SECTION", var16, damage < 10.0);
         }
      }

      this.recordStruck(projectile, vehicle, took);
      StruckVehicles.mark((Entity)projectile, vehicle, Math.max(damage, (double)(healthBefore - vehicle.getHealth())));
      AircraftDamageSections.checkFuselage(vehicle, source);
      if (!took.isEmpty() && !vehicle.isWreck() && vehicle.getHealth() > 0.0F) {
         vehicle.sendHitFeedback(source, (float)damage, false);
      }

      String var17;
      Entity var10001;
      label58: {
         var10001 = (Entity)projectile;
         if (kind != null) {
            var17 = kind.name();
            if (var17 != null) {
               break label58;
            }
         }

         var17 = "TACZ_POLICY";
      }

      AircraftDamageLog.hit(vehicle, var10001, var17, caliber, damage, healthBefore, true);
      NativeVehicleHitFeedback.accepted(projectile, vehicle);
      return true;
   }

   private final double groundGunMultiplier(Projectile projectile, Double caliber) {
      if (caliber != null) {
         double shooterVehicle = caliber;
         if (!Double.isInfinite(shooterVehicle) && !Double.isNaN(shooterVehicle) && !(caliber >= 20.0)) {
            Entity var10000 = projectile.getOwner();
            Entity var5 = var10000 != null ? var10000.getRootVehicle() : null;
            VehicleEntity var7 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
            if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) == null) {
               return 1.0;
            }

            VehicleEntity shooterVehiclex = var7;
            return !isAircraft(shooterVehiclex) ? 1.5 : 1.0;
         }
      }

      return 1.0;
   }

   private final boolean applyPhysicalHit(VehicleEntity vehicle, Projectile projectile, DamageSource source, ProjectileImpactContext context) {
      AircraftProjectileHitReceipts var10000 = AircraftProjectileHitReceipts.INSTANCE;
      CompoundTag var10001 = projectile.getPersistentData();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPersistentData(...)");
      UUID var10002 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
      if (!var10000.claim(var10001, var10002)) {
         return true;
      } else {
         Entity var31 = source.getEntity();
         if ((var31 != null ? var31.getRootVehicle() : null) != vehicle) {
            Entity var32 = projectile.getOwner();
            if ((var32 != null ? var32.getRootVehicle() : null) != vehicle) {
               Object var38 = null;
               String var40 = null;
               AircraftProjectileDamageOverride caliber = projectile instanceof AircraftProjectileDamageOverride
                  ? (AircraftProjectileDamageOverride)projectile
                  : null;
               Float directOverride = caliber != null ? caliber.aircraftDirectHitDamage(vehicle.getMaxHealth()) : null;
               Double caliber = directOverride == null ? ProjectileCalibers.resolveMillimetres(projectile) : null;
               AircraftHitRules.Kind kind = directOverride == null ? kindOf(projectile, caliber) : null;
               double maxHealth = vehicle.getMaxHealth();
               boolean sectioned = AircraftDamageSections.segmented(vehicle);

               Double damage = switch (kind == null ? -1 : AircraftProjectileDamage.WhenMappings.$EnumSwitchMapping$1[kind.ordinal()]) {
                  case -1 -> {
                     if (directOverride != null) {
                        Double start = (double)directOverride.floatValue();
                        double it = start.doubleValue();
                        int $i$a$_takeIf_AircraftProjectileDamage$applyPhysicalHit$damage$1 = 0;
                        yield !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? start : null;
                     } else {
                        yield null;
                     }
                  }
                  default -> throw new NoWhenBranchMatchedException();
                  case 1 -> {
                     Double previous = AircraftHitRules.gun(caliber);
                     yield previous != null
                        ? previous * AircraftRoundConsolidation.weight((Entity)projectile) * this.groundGunMultiplier(projectile, caliber)
                        : null;
                  }
                  case 2 -> sectioned ? AircraftHitRules.shell(caliber) : Math.max(maxHealth, (double)vehicle.getHealth());
                  case 3 -> AircraftHitRules.rocket(maxHealth);
                  case 4 -> AircraftHitRules.atgm(maxHealth);
                  case 5 -> AircraftHitRules.missile$default(TntEquivalents.resolve((Entity)projectile), maxHealth, 0.0, 4, null);
               };
               if (damage == null) {
                  Level var36 = vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var36, "level(...)");
                  if (EliteDiagnostics.isEnabled(var36)) {
                     Entity var37 = vehicle;
                     String var43 = directOverride == null ? "CALIBER_UNAVAILABLE" : "INVALID_PROJECTILE_POLICY";
                     Object[] var23 = new Object[]{"projectile", projectile.getUUID(), "projectile_type", projectile.getType(), "caliber_mm", caliber};
                     EliteDiagnostics.record(var37, "aircraft_damage", var43, var23);
                  }

                  return false;
               }

               float healthBefore = vehicle.getHealth();
               if (sectioned) {
                  return this.applySectionHit(
                     vehicle, projectile, source, this.struckSections(vehicle, projectile, context), damage, kind, caliber, healthBefore
                  );
               }

               ResolvedVehicleDamageResult result;
               label128: {
                  float var24 = (float)damage.doubleValue();
                  boolean current = kind == AircraftHitRules.Kind.TANK_SHELL;
                  ResolvedVehicleModulePolicy var28 = ResolvedVehicleModulePolicy.SKIP_NATIVE;
                  result = vehicle.applyResolvedDamage(new ResolvedVehicleDamageRequest(source, var24, var28, null, false, current, 24, null));
                  var38 = (Entity)projectile;
                  if (kind != null) {
                     var40 = kind.name();
                     if (var40 != null) {
                        break label128;
                     }
                  }

                  var40 = "TACZ_POLICY";
               }

               AircraftDamageLog.hit(vehicle, var38, var40, caliber, damage, healthBefore, result.getAccepted());
               if (result.getAccepted()) {
                  NativeVehicleHitFeedback.accepted(projectile, vehicle);
                  if (context != null) {
                     Vec3 var39 = projectile.position();
                     Intrinsics.checkNotNullExpressionValue(var39, "position(...)");
                     Vec3 var41 = context.getHitVec();
                     Intrinsics.checkNotNullExpressionValue(var41, "getHitVec(...)");
                     Vec3 var10003 = context.getIncomingVelocity();
                     Intrinsics.checkNotNullExpressionValue(var10003, "getIncomingVelocity(...)");
                     AircraftSurfaceModules.applyAcceptedHit(vehicle, var39, var41, var10003, result.getAppliedDamage());
                  } else if (vehicle.usesDetailedProjectileCollision()) {
                     Vec3 previous = new Vec3(projectile.xo, projectile.yo, projectile.zo);
                     Vec3 current = projectile.position();
                     Vec3 start = previous.distanceToSqr(current) > 1.0E-12 ? previous : current;
                     Vec3 end = previous.distanceToSqr(current) > 1.0E-12 ? current : current.add(projectile.getDeltaMovement());
                     Intrinsics.checkNotNull(start);
                     Intrinsics.checkNotNull(end);
                     ProjectileCollisionTarget.Hit hit = vehicle.clipProjectile(start, end);
                     if (hit != null) {
                        Vec3 var42 = hit.point();
                        Intrinsics.checkNotNullExpressionValue(var42, "point(...)");
                        Vec3 var44 = end.subtract(start);
                        Intrinsics.checkNotNullExpressionValue(var44, "subtract(...)");
                        AircraftSurfaceModules.applyAcceptedHit(vehicle, start, var42, var44, result.getAppliedDamage());
                     }
                  }
               }

               Level var34 = vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var34, "level(...)");
               if (EliteDiagnostics.isEnabled(var34)) {
                  Object var35 = null;
                  Object[] var26;
                  String var10005;
                  label120: {
                     var35 = vehicle;
                     var26 = new Object[14];
                     var26[0] = "projectile";
                     var26[1] = projectile.getUUID();
                     var26[2] = "caliber_mm";
                     var26[3] = caliber;
                     var26[4] = "damage_policy";
                     if (kind != null) {
                        var10005 = kind.name();
                        if (var10005 != null) {
                           break label120;
                        }
                     }

                     var10005 = "DIRECT_PROJECTILE_POLICY";
                  }

                  var26[5] = var10005;
                  var26[6] = "requested_hp";
                  var26[7] = damage;
                  var26[8] = "applied_hp";
                  var26[9] = result.getAppliedDamage();
                  var26[10] = "accepted";
                  var26[11] = result.getAccepted();
                  var26[12] = "rejection";
                  var26[13] = result.getRejection();
                  EliteDiagnostics.record(var35, "aircraft_damage", "PHYSICAL_HIT", var26);
               }

               return result.getAccepted();
            }
         }

         return false;
      }
   }

   // $VF: synthetic method
   static boolean applyPhysicalHit$default(
      AircraftProjectileDamage var0, VehicleEntity var1, Projectile var2, DamageSource var3, ProjectileImpactContext var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.applyPhysicalHit(var1, var2, var3, var4);
   }

   private static final Boolean handleNativeDamage$lambda$0(ResourceKey it) {
      return Intrinsics.areEqual(it.location().getPath(), "air_defense_hit");
   }

   private static final Boolean handleNativeDamage$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[AircraftProjectileDamageRoute.values().length];

         try {
            var0[AircraftProjectileDamageRoute.UNRELATED.ordinal()] = 1;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[AircraftProjectileDamageRoute.DUPLICATE.ordinal()] = 2;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[AircraftProjectileDamageRoute.PHYSICAL_HIT.ordinal()] = 3;
         } catch (NoSuchFieldError var7) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[AircraftHitRules.Kind.values().length];

         try {
            var0[AircraftHitRules.Kind.GUN.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[AircraftHitRules.Kind.TANK_SHELL.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[AircraftHitRules.Kind.ROCKET.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AircraftHitRules.Kind.ATGM.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AircraftHitRules.Kind.MISSILE.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
