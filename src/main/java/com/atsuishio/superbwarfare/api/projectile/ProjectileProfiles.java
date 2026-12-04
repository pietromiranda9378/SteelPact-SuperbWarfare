package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltTracer;
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.GuidedPropulsionData;
import com.atsuishio.superbwarfare.data.projectile.MotionSyncPolicy;
import com.atsuishio.superbwarfare.data.projectile.PenetrationCurve;
import com.atsuishio.superbwarfare.data.projectile.ProjectileCollisionData;
import com.atsuishio.superbwarfare.data.projectile.ProjectileCombatData;
import com.atsuishio.superbwarfare.data.projectile.ProjectileHeAspectData;
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode;
import com.atsuishio.superbwarfare.data.projectile.RicochetCurve;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileProfiles {
   @NotNull
   public static final ProjectileProfiles INSTANCE = new ProjectileProfiles();
   @NotNull
   private static final String PROFILE_TAG = "SBWProjectileProfile";
   @NotNull
   private static final String PROFILE_SNAPSHOT_TAG = "SBWProjectileProfileSnapshot";
   @NotNull
   private static final String SHOT_SEQUENCE_TAG = "SBWProjectileShotSequence";
   private static final int PROFILE_SNAPSHOT_VERSION = 1;
   @NotNull
   private static final AtomicLong cacheGeneration = new AtomicLong();
   @NotNull
   private static final ConcurrentHashMap<ResourceLocation, ProjectileProfiles.CachedProfile> resolvedProfiles = new ConcurrentHashMap<>();
   @NotNull
   private static final Map<Entity, Vec3> serverLaunchPositions;

   private ProjectileProfiles() {
   }

   @JvmStatic
   public static final void assign(@NotNull Entity entity, @Nullable ResourceLocation id) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ProfiledProjectile var10000 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
      if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) != null) {
         var10000.setProjectileProfileId(id);
      }
   }

   @JvmStatic
   public static final boolean assignShotTracerPolicy(@NotNull Entity entity, @Nullable ProjectileBeltTracer policy) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (policy != null && policy != ProjectileBeltTracer.INHERIT) {
         ProfiledProjectile var10000 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
         if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) == null) {
            return false;
         } else {
            ProfiledProjectile target = var10000;
            ResolvedProjectileProfile var5 = target.getResolvedProjectileProfile();
            if (var5 == null) {
               return false;
            } else {
               ResolvedProjectileProfile template = var5;
               ResolvedProjectileProfile snapshot = INSTANCE.shotTracerProfile$superbwarfare(template, policy);
               target.copyProjectileProfileFrom(new ProjectileProfiles.SnapshotProfileSource(snapshot.getId(), snapshot));
               return true;
            }
         }
      } else {
         return true;
      }
   }

   @NotNull
   public final ResolvedProjectileProfile shotTracerProfile$superbwarfare(@NotNull ResolvedProjectileProfile template, @NotNull ProjectileBeltTracer policy) {
      Intrinsics.checkNotNullParameter(template, "template");
      Intrinsics.checkNotNullParameter(policy, "policy");
      if (policy == ProjectileBeltTracer.INHERIT) {
         return template;
      } else {
         ProjectilePresentationPatch patch = ProjectileProfilePolicies.presentation(
            new ProjectilePresentationInput(template, ProjectilePresentationPurpose.SHOT_TRACER, policy, template.getRenderScale())
         );
         boolean suppressed = policy == ProjectileBeltTracer.NONE || policy == ProjectileBeltTracer.SUPPRESS;
         return patch == null && !suppressed
            ? template
            : this.presentationSnapshot$superbwarfare(template, patch, template.getTrailMode(), false, suppressed ? ProjectileTrailMode.SUPPRESS : null);
      }
   }

   @JvmStatic
   public static final boolean assignTypedSmallWhiteTracerPresentation(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ProfiledProjectile var10000 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
      if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) == null) {
         return false;
      } else {
         ProfiledProjectile target = var10000;
         ResolvedProjectileProfile var5 = target.getResolvedProjectileProfile();
         if (var5 == null) {
            return false;
         } else {
            ResolvedProjectileProfile template = var5;
            ProjectilePresentationPatch var6 = ProjectileProfilePolicies.presentation(
               new ProjectilePresentationInput(template, ProjectilePresentationPurpose.SMALL_WHITE_TRACER, null, template.getRenderScale())
            );
            if (var6 == null) {
               return true;
            } else {
               ProjectilePresentationPatch patch = var6;
               ResolvedProjectileProfile snapshot = presentationSnapshot$superbwarfare$default(
                  INSTANCE, template, patch, template.getTrailMode(), false, null, 16, null
               );
               target.copyProjectileProfileFrom(new ProjectileProfiles.SnapshotProfileSource(snapshot.getId(), snapshot));
               return true;
            }
         }
      }
   }

   @NotNull
   public final ResolvedProjectileProfile presentationSnapshot$superbwarfare(
      @NotNull ResolvedProjectileProfile template,
      @Nullable ProjectilePresentationPatch patch,
      @NotNull ProjectileTrailMode fallbackTrail,
      boolean fragment,
      @Nullable ProjectileTrailMode forcedTrail
   ) {
      Intrinsics.checkNotNullParameter(template, "template");
      Intrinsics.checkNotNullParameter(fallbackTrail, "fallbackTrail");
      ResolvedProjectileProfile var10000 = new ResolvedProjectileProfile;
      ResourceLocation var10002 = template.getId();
      ProjectileCombatDescriptor var10003 = template.getCombat();
      ResourceLocation var10004 = template.getVisualProfileId();
      ResourceLocation var10005 = fragment ? null : template.getImpactVisualProfileId();
      MotionSyncPolicy var10006 = template.getMotionSync();
      ResolvedProjectileCollision var10007 = template.getCollision();
      int var10008 = template.getLuminance();
      ProjectileTrailMode var10009 = forcedTrail;
      if (forcedTrail == null) {
         var10009 = patch != null ? patch.getTrailMode() : null;
         if (var10009 == null) {
            var10009 = fallbackTrail;
         }
      }

      float var10010;
      JsonObject var10011;
      label28: {
         var10010 = patch != null ? patch.getRenderScale() : template.getRenderScale();
         if (patch != null) {
            var10011 = patch.extensions();
            if (var10011 != null) {
               break label28;
            }
         }

         var10011 = template.extensions();
      }

      var10000./* $VF: Unable to resugar constructor */<init>(
         var10002, var10003, var10004, var10005, var10006, var10007, var10008, var10009, var10010, var10011, template.getGuidedPropulsion()
      );
      return var10000;
   }

   // $VF: synthetic method
   public static ResolvedProjectileProfile presentationSnapshot$superbwarfare$default(
      ProjectileProfiles var0,
      ResolvedProjectileProfile var1,
      ProjectilePresentationPatch var2,
      ProjectileTrailMode var3,
      boolean var4,
      ProjectileTrailMode var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.presentationSnapshot$superbwarfare(var1, var2, var3, var4, var5);
   }

   @JvmStatic
   public static final void assignShotSequence(@NotNull Entity entity, long sequence) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      SequencedProjectile var10000 = entity instanceof SequencedProjectile ? (SequencedProjectile)entity : null;
      if ((entity instanceof SequencedProjectile ? (SequencedProjectile)entity : null) != null) {
         var10000.setProjectileShotSequence(RangesKt.coerceAtLeast(sequence, 0L));
      }
   }

   @JvmStatic
   public static final long shotSequence(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return (entity instanceof SequencedProjectile ? (SequencedProjectile)entity : null) != null
         ? RangesKt.coerceAtLeast((entity instanceof SequencedProjectile ? (SequencedProjectile)entity : null).getProjectileShotSequence(), 0L)
         : 0L;
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation profileId(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return (entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) != null
         ? (entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null).getProjectileProfileId()
         : null;
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile resolve(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return (entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) != null
         ? (entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null).getResolvedProjectileProfile()
         : null;
   }

   @JvmStatic
   public static final boolean hasConflictingPhysicalPropulsion(@Nullable ResourceLocation id) {
      if (id != null) {
         int $i$a$_let_ProjectileProfiles$hasConflictingPhysicalPropulsion$1 = 0;
         DefaultProjectileProfile var10000 = CustomData.PROJECTILE_PROFILE.get(id.toString());
         if (var10000 != null) {
            DefaultProjectileProfile it = var10000;
            ProjectileProfiles var5 = INSTANCE;
            int $i$a$_let_ProjectileProfiles$hasConflictingPhysicalPropulsion$2 = 0;
            return var5.hasConflictingPhysicalPropulsion$superbwarfare(it);
         }
      }

      return false;
   }

   public final boolean hasConflictingPhysicalPropulsion$superbwarfare(@NotNull DefaultProjectileProfile data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.getGuidedPropulsion() != null
            && (
               data.getExtensions().has(PhysicalRocketFlight.ID.toString())
                  || data.getExtensions().has(GuidedPhysicalRocketFlight.ID.toString())
                  || data.getExtensions().has(TvPhysicalRocketFlight.ID.toString())
            )
         || data.getExtensions().has(GuidedPhysicalRocketFlight.ID.toString()) && data.getExtensions().has(TvPhysicalRocketFlight.ID.toString());
   }

   @JvmStatic
   @Nullable
   public static final GuidedPropulsionProfile guidedPropulsion(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResolvedProjectileProfile var10000 = resolve(entity);
      return var10000 != null ? var10000.getGuidedPropulsion() : null;
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile resolve(@Nullable ResourceLocation id) {
      if (id == null) {
         return null;
      } else {
         while (true) {
            long generation = cacheGeneration.get();
            ProjectileProfiles.CachedProfile resolved = resolvedProfiles.get(id);
            if (resolved != null) {
               int $i$a$_takeIf_ProjectileProfiles$resolve$1 = 0;
               ProjectileProfiles.CachedProfile cached = resolved.getGeneration() == generation ? resolved : null;
               if (cached != null) {
                  $i$a$_takeIf_ProjectileProfiles$resolve$1 = 0;
                  return cached.getProfile();
               }
            }

            ResolvedProjectileProfile resolvedx = INSTANCE.resolveUncached(id);
            if (cacheGeneration.get() == generation) {
               if (resolvedx == null) {
                  return null;
               }

               ProjectileProfiles.CachedProfile cached = new ProjectileProfiles.CachedProfile(generation, resolvedx);
               resolvedProfiles.put(id, cached);
               if (cacheGeneration.get() == generation) {
                  return resolvedx;
               }

               resolvedProfiles.remove(id, cached);
            }
         }
      }
   }

   @JvmStatic
   public static final void invalidateCache() {
      cacheGeneration.incrementAndGet();
      resolvedProfiles.clear();
   }

   @JvmStatic
   public static final void recordServerLaunchPosition(@NotNull Entity entity, @Nullable Vec3 position) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.level().isClientSide && INSTANCE.finite(position)) {
         Map var10000 = serverLaunchPositions;
         Intrinsics.checkNotNull(position);
         var10000.put(entity, new Vec3(position.x, position.y, position.z));
      } else {
         serverLaunchPositions.remove(entity);
      }
   }

   @JvmStatic
   public static final void clearServerLaunchPosition(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      serverLaunchPositions.remove(entity);
   }

   @JvmStatic
   @Nullable
   public static final Double launchToImpactTravelRangeMetres(@NotNull Entity entity, @Nullable Vec3 impactPosition) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.level().isClientSide && INSTANCE.finite(impactPosition)) {
         Vec3 var10000 = serverLaunchPositions.get(entity);
         if (var10000 == null) {
            return null;
         } else {
            Vec3 launchPosition = var10000;
            Intrinsics.checkNotNull(impactPosition);
            double dx = impactPosition.x - launchPosition.x;
            double dy = impactPosition.y - launchPosition.y;
            double dz = impactPosition.z - launchPosition.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            Double var11 = distance;
            double it = var11.doubleValue();
            int $i$a$_takeIf_ProjectileProfiles$launchToImpactTravelRangeMetres$1 = 0;
            return !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0 ? var11 : null;
         }
      } else {
         return null;
      }
   }

   private final ResolvedProjectileProfile resolveUncached(ResourceLocation id) {
      DefaultProjectileProfile var10000 = CustomData.PROJECTILE_PROFILE.get(id.toString());
      if (var10000 == null) {
         return null;
      } else {
         DefaultProjectileProfile data = var10000;
         if (this.hasConflictingPhysicalPropulsion$superbwarfare(data)) {
            return null;
         } else {
            ProjectileCombatData combatData = data.getCombat();
            ProjectileCombatDescriptor var47;
            if (combatData == null) {
               var47 = null;
            } else {
               var47 = this.completeCombatDescriptor(id, combatData);
               if (var47 == null) {
                  return null;
               }
            }

            ProjectileCombatDescriptor combat = var47;
            ProjectileCollisionData var48 = data.getCollision();
            ResolvedProjectileCollision var49;
            if (var48 != null) {
               ProjectileCollisionData it = var48;
               int $i$a$_let_ProjectileProfiles$resolveUncached$collision$1 = 0;
               var49 = it.getWidth() > 0.0F && it.getHeight() > 0.0F ? new ResolvedProjectileCollision(it.getWidth(), it.getHeight()) : null;
            } else {
               var49 = null;
            }

            ResourceLocation var51;
            ResourceLocation var52;
            MotionSyncPolicy var53;
            int var54;
            ProjectileTrailMode var55;
            ProjectileCombatDescriptor var10001;
            ResolvedProjectileCollision var10005;
            float var10008;
            JsonObject var10009;
            GuidedPropulsionProfile var10010;
            label75: {
               ResolvedProjectileCollision collision = var49;
               var51 = data.getVisualProfile();
               var52 = data.getImpactVisualProfile();
               var53 = data.getMotionSync();
               var54 = RangesKt.coerceIn(data.getLuminance(), 0, 15);
               var55 = data.getTrailMode();
               Float var7 = data.getRenderScale();
               float var40 = var7.floatValue();
               ProjectileTrailMode var23 = var55;
               int var22 = var54;
               MotionSyncPolicy var20 = var53;
               ResourceLocation var19 = var52;
               ResourceLocation var18 = var51;
               int $i$a$_takeIf_ProjectileProfiles$resolveUncached$1 = 0;
               boolean var24 = var40 > 0.0F;
               var50 = id;
               var10001 = combat;
               var51 = var18;
               var52 = var19;
               var53 = var20;
               var10005 = collision;
               var54 = var22;
               var55 = var23;
               var10008 = (var24 ? var7 : null) != null ? var24 ? var7 : null : 1.0F;
               var10009 = data.getExtensions();
               GuidedPropulsionData var6 = data.getGuidedPropulsion();
               if (var6 != null) {
                  JsonObject var25 = var10009;
                  float var44 = var10008;
                  int $i$a$_takeIf_ProjectileProfiles$resolveUncached$2 = 0;
                  boolean var26 = INSTANCE.supportsGuidedMunition(combat != null ? combat.getMunitionType() : null);
                  var50 = id;
                  var10001 = combat;
                  var51 = var18;
                  var52 = var19;
                  var53 = var20;
                  var10005 = collision;
                  var54 = var22;
                  var55 = var23;
                  var10008 = var44;
                  var10009 = var25;
                  GuidedPropulsionData var39 = var26 ? var6 : null;
                  if (var39 != null) {
                     GuidedPropulsionProfile.Companion var42 = GuidedPropulsionProfile.Companion;
                     int $i$a$_let_ProjectileProfiles$resolveUncached$3 = 0;
                     GuidedPropulsionProfile var45 = var42.from(var39);
                     var50 = id;
                     var10001 = combat;
                     var51 = var18;
                     var52 = var19;
                     var53 = var20;
                     var10005 = collision;
                     var54 = var22;
                     var55 = var23;
                     var10008 = var44;
                     var10009 = var25;
                     if (var45 != null) {
                        int $i$a$_let_ProjectileProfiles$resolveUncached$4 = 0;
                        ProjectileProfiles var43 = INSTANCE;

                        Object $this$resolveUncached_u24lambda_u249_u24lambda_u248;
                        try {
                           int $i$a$_runCatching_ProjectileProfiles$resolveUncached$4$motor$1 = 0;
                           $this$resolveUncached_u24lambda_u249_u24lambda_u248 = Result.constructor-impl(
                              RocketMotorFlight.Companion.parseExtension(data.getExtensions().get(RocketMotorFlight.ID.toString()))
                           );
                        } catch (Throwable var38) {
                           $this$resolveUncached_u24lambda_u249_u24lambda_u248 = Result.constructor-impl(ResultKt.createFailure(var38));
                        }

                        GuidedPropulsionProfile var46 = Result.isFailure-impl($this$resolveUncached_u24lambda_u249_u24lambda_u248)
                           ? null
                           : GuidedPropulsionProfile.copy$default(
                              var45,
                              0.0,
                              0.0,
                              0.0,
                              0,
                              0.0,
                              0,
                              0,
                              0.0,
                              0.0,
                              0.0,
                              0.0,
                              (RocketMotorFlight.Motor)(
                                 Result.isFailure-impl($this$resolveUncached_u24lambda_u249_u24lambda_u248)
                                    ? null
                                    : $this$resolveUncached_u24lambda_u249_u24lambda_u248
                              ),
                              2047,
                              null
                           );
                        var50 = id;
                        var10001 = combat;
                        var51 = var18;
                        var52 = var19;
                        var53 = var20;
                        var10005 = collision;
                        var54 = var22;
                        var55 = var23;
                        var10008 = var44;
                        var10009 = var25;
                        var10010 = var46;
                        break label75;
                     }
                  }
               }

               var10010 = null;
            }

            GuidedPropulsionProfile var27 = var10010;
            JsonObject var28 = var10009;
            float var29 = var10008;
            ProjectileTrailMode var30 = var55;
            int var31 = var54;
            ResolvedProjectileCollision var32 = var10005;
            MotionSyncPolicy var33 = var53;
            ResourceLocation var34 = var52;
            ResourceLocation var35 = var51;
            ProjectileCombatDescriptor var36 = var10001;
            ResourceLocation var37 = var50;
            return new ResolvedProjectileProfile(var37, var36, var35, var34, var33, var32, var31, var30, var29, var28, var27);
         }
      }
   }

   private final boolean supportsGuidedMunition(ResourceLocation munitionType) {
      if (munitionType != null) {
         String var10000 = munitionType.getPath();
         if (var10000 != null) {
            var10000 = var10000.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
            if (var10000 != null) {
               String path = var10000;
               return Intrinsics.areEqual(path, "atgm") || Intrinsics.areEqual(path, "guided") || Intrinsics.areEqual(path, "sam");
            }
         }
      }

      return false;
   }

   private final ProjectileCombatDescriptor completeCombatDescriptor(ResourceLocation profileId, ProjectileCombatData data) {
      ProjectileHullDamageClass var10000 = data.getHullDamageClass();
      if (var10000 == null) {
         return null;
      } else {
         ProjectileHullDamageClass hullDamageClass = var10000;
         Integer var69 = data.getHullDamage();
         if (var69 != null) {
            int hullDamage = var69;
            Integer var70 = data.getModuleDamage();
            if (var70 == null) {
               return null;
            } else {
               int moduleDamage = var70;
               if (hullDamage >= 0 && moduleDamage >= 0) {
                  Double var71 = data.getCaliberMm();
                  Double var72;
                  if (var71 != null) {
                     Double heAspect = var71;
                     double it = heAspect.doubleValue();
                     int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$caliber$1 = 0;
                     var72 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? heAspect : null;
                  } else {
                     var72 = null;
                  }

                  Double caliber = var72;
                  if (data.getCaliberMm() != null && caliber == null) {
                     return null;
                  } else {
                     Double var73 = data.getDiameterMm();
                     Double var74;
                     if (var73 != null) {
                        Double var52 = var73;
                        double it = var52.doubleValue();
                        int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$diameter$1 = 0;
                        var74 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var52 : null;
                     } else {
                        var74 = null;
                     }

                     Double diameter = var74;
                     if (data.getDiameterMm() != null && diameter == null) {
                        return null;
                     } else if (caliber == null && diameter == null) {
                        return null;
                     } else {
                        ProjectileHeAspectData var75 = data.getHeAspect();
                        ProjectileHeAspect var76;
                        if (var75 != null) {
                           ProjectileHeAspectData raw = var75;
                           int $i$a$_let_ProjectileProfiles$completeCombatDescriptor$heAspect$1 = 0;
                           Double var77 = raw.getPenetrationMm();
                           if (var77 == null) {
                              return null;
                           }

                           Double var13 = var77;
                           double it = var13.doubleValue();
                           int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$penetration$1 = 0;
                           Double var78 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0 ? var13 : null;
                           if (var78 == null) {
                              return null;
                           }

                           double penetration = var78;
                           Integer var79 = raw.getHullDamage();
                           if (var79 == null) {
                              return null;
                           }

                           Integer var21 = var79;
                           int itx = var21.intValue();
                           $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$penetration$1 = 0;
                           Integer var80 = itx >= 0 ? var21 : null;
                           if ((itx >= 0 ? var21 : null) == null) {
                              return null;
                           }

                           int heHull = var80;
                           Integer var81 = raw.getModuleDamage();
                           if (var81 == null) {
                              return null;
                           }

                           Integer var61 = var81;
                           $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$penetration$1 = var61.intValue();
                           int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$heModule$1 = 0;
                           Integer var82 = $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$penetration$1 >= 0 ? var61 : null;
                           if (($i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$heAspect$1$penetration$1 >= 0 ? var61 : null) == null) {
                              return null;
                           }

                           int heModule = var82;
                           var76 = new ProjectileHeAspect(penetration, heHull, heModule);
                        } else {
                           var76 = null;
                        }

                        ProjectileHeAspect heAspect = var76;
                        ResourceLocation var83 = profileId;
                        ResourceLocation var10001 = data.getWeaponId();
                        ResourceLocation var10002 = data.getRoundId();
                        ResourceLocation var10003 = data.getMunitionType();
                        ResourceLocation var10004 = data.getDamageType();
                        Double var10005 = caliber;
                        Double var10006 = data.getPenetrationMm();
                        boolean var10007 = data.getTandem();
                        PenetrationCurve var10008 = data.getPenetrationCurve();
                        if (var10008 != null) {
                           PenetrationCurve var53 = var10008;
                           boolean var33 = var10007;
                           Double var32 = var10006;
                           ResourceLocation var30 = var10004;
                           ResourceLocation var29 = var10003;
                           ResourceLocation var28 = var10002;
                           ResourceLocation var27 = var10001;
                           int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$1 = 0;
                           boolean var34 = var53.isValid();
                           var83 = profileId;
                           var10001 = var27;
                           var10002 = var28;
                           var10003 = var29;
                           var10004 = var30;
                           var10005 = caliber;
                           var10006 = var32;
                           var10007 = var33;
                           var10008 = var34 ? var53 : null;
                        } else {
                           var10008 = null;
                        }

                        RicochetCurve var10009 = data.getRicochetCurve();
                        if (var10009 != null) {
                           RicochetCurve var54 = var10009;
                           PenetrationCurve var68 = var10008;
                           boolean var67 = var10007;
                           Double var66 = var10006;
                           Double var31 = var10005;
                           ResourceLocation var65 = var10004;
                           ResourceLocation var64 = var10003;
                           ResourceLocation var63 = var10002;
                           ResourceLocation var62 = var10001;
                           ResourceLocation var26 = var83;
                           int $i$a$_takeIf_ProjectileProfiles$completeCombatDescriptor$2 = 0;
                           boolean var35 = var54.isValid();
                           var83 = var26;
                           var10001 = var62;
                           var10002 = var63;
                           var10003 = var64;
                           var10004 = var65;
                           var10005 = var31;
                           var10006 = var66;
                           var10007 = var67;
                           var10008 = var68;
                           var10009 = var35 ? var54 : null;
                        } else {
                           var10009 = null;
                        }

                        RicochetCurve var41 = var10009;
                        PenetrationCurve var42 = var10008;
                        boolean var43 = var10007;
                        Double var44 = var10006;
                        Double var45 = var10005;
                        ResourceLocation var46 = var10004;
                        ResourceLocation var47 = var10003;
                        ResourceLocation var48 = var10002;
                        ResourceLocation var49 = var10001;
                        ResourceLocation var50 = var83;
                        return new ProjectileCombatDescriptor(
                           var50, var49, var48, var47, var46, var45, var44, var43, var42, var41, diameter, hullDamageClass, hullDamage, moduleDamage, heAspect
                        );
                     }
                  }
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      }
   }

   @JvmStatic
   public static final void copy(@NotNull Entity source, @NotNull Entity target) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(target, "target");
      ProfiledProjectile var10000 = source instanceof ProfiledProjectile ? (ProfiledProjectile)source : null;
      if ((source instanceof ProfiledProjectile ? (ProfiledProjectile)source : null) != null) {
         ProfiledProjectile sourceProfile = var10000;
         var10000 = target instanceof ProfiledProjectile ? (ProfiledProjectile)target : null;
         if ((target instanceof ProfiledProjectile ? (ProfiledProjectile)target : null) != null) {
            ProfiledProjectile targetProfile = var10000;
            targetProfile.copyProjectileProfileFrom(sourceProfile);
            long sourceSequence = (source instanceof SequencedProjectile ? (SequencedProjectile)source : null) != null
               ? (source instanceof SequencedProjectile ? (SequencedProjectile)source : null).getProjectileShotSequence()
               : 0L;
            SequencedProjectile var7 = target instanceof SequencedProjectile ? (SequencedProjectile)target : null;
            if ((target instanceof SequencedProjectile ? (SequencedProjectile)target : null) != null) {
               var7.setProjectileShotSequence(sourceSequence);
            }
         }
      }
   }

   @JvmStatic
   public static final boolean assignImpactTracerProfile(@NotNull Entity entity, @Nullable ResourceLocation templateId, float renderScale) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResolvedProjectileProfile var10000 = resolve(templateId);
      if (var10000 == null) {
         return false;
      } else {
         ResolvedProjectileProfile template = var10000;
         return assignImpactFragmentProfile(entity, template, renderScale);
      }
   }

   @JvmStatic
   public static final boolean assignImpactFragmentProfile(@NotNull Entity entity, @NotNull ResolvedProjectileProfile template, float renderScale) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(template, "template");
      ProfiledProjectile var10000 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
      if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) == null) {
         return false;
      } else {
         ProfiledProjectile target = var10000;
         if (template.getCombat() == null) {
            return false;
         } else {
            ResolvedProjectileProfile snapshot = INSTANCE.impactFragmentProfile$superbwarfare(template, renderScale);
            target.copyProjectileProfileFrom(new ProjectileProfiles.SnapshotProfileSource(snapshot.getId(), snapshot));
            return true;
         }
      }
   }

   @NotNull
   public final ResolvedProjectileProfile impactFragmentProfile$superbwarfare(@NotNull ResolvedProjectileProfile template, float renderScale) {
      Intrinsics.checkNotNullParameter(template, "template");
      ProjectilePresentationPatch patch = !Float.isInfinite(renderScale) && !Float.isNaN(renderScale) && renderScale > 0.0F
         ? ProjectileProfilePolicies.presentation(new ProjectilePresentationInput(template, ProjectilePresentationPurpose.IMPACT_FRAGMENT, null, renderScale))
         : null;
      return presentationSnapshot$superbwarfare$default(this, template, patch, ProjectileTrailMode.SUPPRESS, true, null, 16, null);
   }

   @JvmStatic
   @Nullable
   public static final ProjectileCombatDescriptor combatDescriptor(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResolvedProjectileProfile var10000 = resolve(entity);
      return var10000 != null ? var10000.getCombat() : null;
   }

   @JvmStatic
   public static final boolean suppressesVehicleBlockDamage(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Projectile var10000 = entity instanceof Projectile ? (Projectile)entity : null;
      if ((entity instanceof Projectile ? (Projectile)entity : null) == null) {
         return false;
      } else {
         Projectile projectile = var10000;
         Entity var5 = projectile.getOwner();
         if (var5 == null) {
            return false;
         } else {
            Entity owner = var5;
            ProfiledProjectile var6 = entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null;
            if ((entity instanceof ProfiledProjectile ? (ProfiledProjectile)entity : null) == null) {
               return false;
            } else {
               ResourceLocation var9;
               ResourceLocation var10002;
               label35: {
                  ProfiledProjectile profiled = var6;
                  var7 = new ProjectileTerrainInput;
                  var10002 = profiled.getProjectileProfileId();
                  ResolvedProjectileProfile var10003 = profiled.getResolvedProjectileProfile();
                  if (var10003 != null) {
                     ProjectileCombatDescriptor var8 = var10003.getCombat();
                     if (var8 != null) {
                        var9 = var8.getWeaponId();
                        break label35;
                     }
                  }

                  var9 = null;
               }

               var7./* $VF: Unable to resugar constructor */<init>(var10002, var9, owner.getRootVehicle() instanceof VehicleEntity);
               return ProjectileProfilePolicies.terrain(var7) == ProjectileTerrainDecision.KEEP;
            }
         }
      }
   }

   @JvmStatic
   public static final boolean isKpvtRoundId(@Nullable ResourceLocation roundId) {
      return ProjectileProfilePolicies.roundMatches(ProjectileRoundQuery.CYCLIC_145, roundId);
   }

   @JvmStatic
   public static final boolean isKpvtProjectile(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ProjectileCombatDescriptor var10000 = combatDescriptor(entity);
      return isKpvtRoundId(var10000 != null ? var10000.getRoundId() : null);
   }

   @JvmStatic
   public static final boolean isSmallWhiteTracerRoundId(@Nullable ResourceLocation roundId) {
      return ProjectileProfilePolicies.roundMatches(ProjectileRoundQuery.SMALL_WHITE_TRACER, roundId);
   }

   @JvmStatic
   @Nullable
   public static final Double penetrationMm(@NotNull Entity entity, double travelRangeMetres) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResolvedProjectileProfile var10000 = resolve(entity);
      if (var10000 != null) {
         ProjectileCombatDescriptor var3 = var10000.getCombat();
         if (var3 != null) {
            return var3.penetrationAtTravelRange(travelRangeMetres);
         }
      }

      return null;
   }

   private final boolean finite(Vec3 position) {
      if (position != null) {
         double var2 = position.x;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = position.y;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               var2 = position.z;
               if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @JvmStatic
   @NotNull
   public static final FastThrowableProjectile.MotionSyncMode motionSyncMode(
      @NotNull ProfiledProjectile projectile, @NotNull FastThrowableProjectile.MotionSyncMode legacy
   ) {
      MotionSyncPolicy var2;
      label19: {
         Intrinsics.checkNotNullParameter(projectile, "projectile");
         Intrinsics.checkNotNullParameter(legacy, "legacy");
         ResolvedProjectileProfile var10000 = projectile.getResolvedProjectileProfile();
         if (var10000 != null) {
            var2 = var10000.getMotionSync();
            if (var2 != null) {
               break label19;
            }
         }

         var2 = MotionSyncPolicy.INHERIT;
      }
      return switch (var2) {
         case INHERIT -> legacy;
         case NONE -> FastThrowableProjectile.MotionSyncMode.NONE;
         case ENTITY_INTERVAL -> FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL;
         case EVERY_TICK -> FastThrowableProjectile.MotionSyncMode.EVERY_TICK;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @JvmStatic
   public static final void writeSpawnData(@NotNull ProfiledProjectile projectile, @NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      ResourceLocation id = projectile.getProjectileProfileId();
      buffer.writeBoolean(id != null);
      if (id != null) {
         buffer.writeResourceLocation(id);
      }

      ResolvedProjectileProfile snapshot = projectile.getResolvedProjectileProfile();
      buffer.writeVarInt(snapshot != null ? ProjectileProfileTable.handleOf(snapshot) : 0);
      SequencedProjectile var6 = projectile instanceof SequencedProjectile ? (SequencedProjectile)projectile : null;
      long shotSequence = var6 != null ? RangesKt.coerceAtLeast(var6.getProjectileShotSequence(), 0L) : 0L;
      buffer.writeVarLong(shotSequence);
   }

   @JvmStatic
   public static final void readSpawnData(@NotNull ProfiledProjectile projectile, @NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      if (buffer.isReadable()) {
         ResourceLocation var10000;
         if (buffer.readBoolean()) {
            if (!buffer.isReadable()) {
               return;
            }

            ProjectileProfiles var4 = INSTANCE;

            Object $this$readSpawnData_u24lambda_u2418;
            try {
               int $i$a$_runCatching_ProjectileProfiles$readSpawnData$id$1 = 0;
               $this$readSpawnData_u24lambda_u2418 = Result.constructor-impl(buffer.readResourceLocation());
            } catch (Throwable var12) {
               $this$readSpawnData_u24lambda_u2418 = Result.constructor-impl(ResultKt.createFailure(var12));
            }

            var10000 = (ResourceLocation)(Result.isFailure-impl($this$readSpawnData_u24lambda_u2418) ? null : $this$readSpawnData_u24lambda_u2418);
            if (var10000 == null) {
               return;
            }
         } else {
            var10000 = null;
         }

         ResourceLocation id;
         id = var10000;
         label94:
         if (buffer.isReadable()) {
            ProjectileProfiles var15 = INSTANCE;

            Object var18;
            try {
               int $i$a$_runCatching_ProjectileProfiles$readSpawnData$snapshot$1 = 0;
               var18 = Result.constructor-impl(buffer.readVarInt());
            } catch (Throwable var11) {
               var18 = Result.constructor-impl(ResultKt.createFailure(var11));
            }

            Integer var13 = (Integer)(Result.isFailure-impl(var18) ? null : var18);
            if (var13 != null) {
               int it = var13.intValue();
               int $i$a$_let_ProjectileProfiles$readSpawnData$snapshot$2 = 0;
               ResolvedProjectileProfile var16 = ProjectileProfileTable.received(it);
               if (var16 != null) {
                  $i$a$_let_ProjectileProfiles$readSpawnData$snapshot$2 = 0;
                  var25 = id == null || Intrinsics.areEqual(var16.getId(), id) ? var16 : null;
                  break label94;
               }
            }

            var25 = null;
         } else {
            var25 = null;
         }

         ResolvedProjectileProfile snapshot = var25;
         INSTANCE.applyDecodedProfile(projectile, id, snapshot);
         if (buffer.isReadable()) {
            ProjectileProfiles var17 = INSTANCE;

            Object var19;
            try {
               int $i$a$_runCatching_ProjectileProfiles$readSpawnData$1 = 0;
               var19 = Result.constructor-impl(buffer.readVarLong());
            } catch (Throwable var10) {
               var19 = Result.constructor-impl(ResultKt.createFailure(var10));
            }

            Long var14 = (Long)(Result.isFailure-impl(var19) ? null : var19);
            if (var14 != null) {
               long sequence = var14.longValue();
               int $i$a$_let_ProjectileProfiles$readSpawnData$2 = 0;
               SequencedProjectile var9 = projectile instanceof SequencedProjectile ? (SequencedProjectile)projectile : null;
               if (var9 != null) {
                  var9.setProjectileShotSequence(RangesKt.coerceAtLeast(sequence, 0L));
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void writeAdditionalSaveData(@NotNull ProfiledProjectile projectile, @NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(compound, "compound");
      ResourceLocation var10000 = projectile.getProjectileProfileId();
      if (var10000 != null) {
         ResourceLocation it = var10000;
         int $i$a$_let_ProjectileProfiles$writeAdditionalSaveData$1 = 0;
         compound.putString("SBWProjectileProfile", it.toString());
      }

      ResolvedProjectileProfile var8 = projectile.getResolvedProjectileProfile();
      if (var8 != null) {
         ResolvedProjectileProfile it = var8;
         int $i$a$_let_ProjectileProfiles$writeAdditionalSaveData$2 = 0;
         compound.put("SBWProjectileProfileSnapshot", (Tag)INSTANCE.encodeSnapshot(it));
      }

      long shotSequence = (projectile instanceof SequencedProjectile ? (SequencedProjectile)projectile : null) != null
         ? (projectile instanceof SequencedProjectile ? (SequencedProjectile)projectile : null).getProjectileShotSequence()
         : 0L;
      if (shotSequence > 0L) {
         compound.putLong("SBWProjectileShotSequence", shotSequence);
      }
   }

   @JvmStatic
   public static final void readAdditionalSaveData(@NotNull ProfiledProjectile projectile, @NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(compound, "compound");
      boolean hasLegacyId = compound.contains("SBWProjectileProfile", 8);
      String sequenced = compound.getString("SBWProjectileProfile");
      int $i$a$_takeIf_ProjectileProfiles$readAdditionalSaveData$id$1 = 0;
      String snapshot = hasLegacyId ? sequenced : null;
      ResourceLocation var10000;
      if (snapshot != null) {
         $i$a$_takeIf_ProjectileProfiles$readAdditionalSaveData$id$1 = 0;
         var10000 = ResourceLocation.tryParse(snapshot);
      } else {
         var10000 = null;
      }

      ResourceLocation id = var10000;
      ResolvedProjectileProfile var12;
      if (compound.contains("SBWProjectileProfileSnapshot", 10)) {
         ProjectileProfiles var11 = INSTANCE;
         CompoundTag var10001 = compound.getCompound("SBWProjectileProfileSnapshot");
         Intrinsics.checkNotNullExpressionValue(var10001, "getCompound(...)");
         var12 = var11.decodeSnapshot(var10001, id);
      } else {
         var12 = null;
      }

      ResolvedProjectileProfile snapshotx = var12;
      if (hasLegacyId || snapshotx != null) {
         INSTANCE.applyDecodedProfile(projectile, id, snapshotx);
      }

      SequencedProjectile sequencedx = projectile instanceof SequencedProjectile ? (SequencedProjectile)projectile : null;
      if (sequencedx != null && compound.contains("SBWProjectileShotSequence", 4)) {
         sequencedx.setProjectileShotSequence(RangesKt.coerceAtLeast(compound.getLong("SBWProjectileShotSequence"), 0L));
      }
   }

   private final void applyDecodedProfile(ProfiledProjectile projectile, ResourceLocation legacyId, ResolvedProjectileProfile snapshot) {
      if (snapshot == null) {
         projectile.setProjectileProfileId(legacyId);
      } else {
         projectile.copyProjectileProfileFrom(new ProjectileProfiles.SnapshotProfileSource(snapshot.getId(), snapshot));
      }
   }

   @JvmStatic
   @NotNull
   public static final CompoundTag presentationSnapshot(@NotNull ResolvedProjectileProfile profile) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      return INSTANCE.encodeSnapshot(profile);
   }

   @JvmStatic
   @Nullable
   public static final ResolvedProjectileProfile readPresentationSnapshot(@NotNull CompoundTag tag, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(id, "id");
      return INSTANCE.decodeSnapshot(tag, id);
   }

   private final CompoundTag encodeSnapshot(ResolvedProjectileProfile profile) {
      CompoundTag var2 = new CompoundTag();
      int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1 = 0;
      var2.putInt("Version", 1);
      var2.putString("Id", profile.getId().toString());
      ProjectileCombatDescriptor var10000 = profile.getCombat();
      if (var10000 != null) {
         ProjectileCombatDescriptor combat = var10000;
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1 = 0;
         CompoundTag var7 = new CompoundTag();
         String var9 = "Combat";
         int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1$1$1 = 0;
         var7.putString("ProfileId", combat.getProfileId().toString());
         ResourceLocation var68 = combat.getWeaponId();
         if (var68 != null) {
            ResourceLocation it = var68;
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$1 = 0;
            var7.putString("WeaponId", it.toString());
         }

         ResourceLocation var69 = combat.getRoundId();
         if (var69 != null) {
            ResourceLocation it = var69;
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$2 = 0;
            var7.putString("RoundId", it.toString());
         }

         ResourceLocation var70 = combat.getMunitionType();
         if (var70 != null) {
            ResourceLocation it = var70;
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$3 = 0;
            var7.putString("MunitionType", it.toString());
         }

         ResourceLocation var71 = combat.getDamageType();
         if (var71 != null) {
            ResourceLocation it = var71;
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$4 = 0;
            var7.putString("DamageType", it.toString());
         }

         Double var72 = combat.getCaliberMm();
         if (var72 != null) {
            double it = var72.doubleValue();
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$5 = 0;
            var7.putDouble("CaliberMm", it);
         }

         Double var73 = combat.getDiameterMm();
         if (var73 != null) {
            double it = var73.doubleValue();
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$6 = 0;
            var7.putDouble("DiameterMm", it);
         }

         ProjectileHullDamageClass var74 = combat.getHullDamageClass();
         if (var74 != null) {
            ProjectileHullDamageClass it = var74;
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$7 = 0;
            var7.putString("HullDamageClass", it.name());
         }

         int it = combat.getHullDamage();
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$8 = 0;
         var7.putInt("HullDamage", it);
         it = combat.getModuleDamage();
         $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$8 = 0;
         var7.putInt("ModuleDamage", it);
         Double var75 = combat.getPenetrationMm();
         if (var75 != null) {
            double itx = var75.doubleValue();
            int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$10 = 0;
            var7.putDouble("PenetrationMm", itx);
         }

         PenetrationCurve var76 = combat.getPenetrationCurve();
         if (var76 != null) {
            PenetrationCurve var41 = var76;
            int $i$a$_takeIf_ProjectileProfiles$encodeSnapshot$1$1$1$11 = 0;
            PenetrationCurve var77 = var41.isValid() ? var41 : null;
            if (var77 != null) {
               PenetrationCurve curve = var77;
               $i$a$_takeIf_ProjectileProfiles$encodeSnapshot$1$1$1$11 = 0;
               CompoundTag $this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2445_u24lambda_u2444 = new CompoundTag();
               String var19 = "PenetrationCurve";
               int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1$1$1$12$1 = 0;
               $this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2445_u24lambda_u2444.put(
                  "DistancesMetres", (Tag)INSTANCE.doubleListTag(curve.getDistancesMetres())
               );
               $this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2445_u24lambda_u2444.put(
                  "PenetrationMm", (Tag)INSTANCE.doubleListTag(curve.getPenetrationMm())
               );
               Unit var22 = Unit.INSTANCE;
               var7.put(var19, (Tag)$this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2445_u24lambda_u2444);
            }
         }

         RicochetCurve var78 = combat.getRicochetCurve();
         if (var78 != null) {
            RicochetCurve var42 = var78;
            int $i$a$_takeIf_ProjectileProfiles$encodeSnapshot$1$1$1$13 = 0;
            RicochetCurve var79 = var42.isValid() ? var42 : null;
            if (var79 != null) {
               RicochetCurve curve = var79;
               $i$a$_takeIf_ProjectileProfiles$encodeSnapshot$1$1$1$13 = 0;
               CompoundTag var63 = new CompoundTag();
               String var64 = "RicochetCurve";
               int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1$1$1$14$1 = 0;
               var63.put("IncidenceAnglesDegrees", (Tag)INSTANCE.doubleListTag(curve.getIncidenceAnglesDegrees()));
               var63.put("Probability", (Tag)INSTANCE.doubleListTag(curve.getProbability()));
               Unit var67 = Unit.INSTANCE;
               var7.put(var64, (Tag)var63);
            }
         }

         var7.putBoolean("Tandem", combat.getTandem());
         ProjectileHeAspect var80 = combat.getHeAspect();
         if (var80 != null) {
            ProjectileHeAspect aspect = var80;
            $i$a$_let_ProjectileProfiles$encodeSnapshot$1$1$1$8 = 0;
            CompoundTag var62 = new CompoundTag();
            String $this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2443_u24lambda_u2442 = "HeAspect";
            int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1$1$1$15$1 = 0;
            var62.putDouble("PenetrationMm", aspect.getPenetrationMm());
            var62.putInt("HullDamage", aspect.getHullDamage());
            var62.putInt("ModuleDamage", aspect.getModuleDamage());
            Unit var66 = Unit.INSTANCE;
            var7.put($this$encodeSnapshot_u24lambda_u2453_u24lambda_u2447_u24lambda_u2446_u24lambda_u2443_u24lambda_u2442, (Tag)var62);
         }

         Unit var23 = Unit.INSTANCE;
         var2.put(var9, (Tag)var7);
      }

      ResourceLocation var81 = profile.getVisualProfileId();
      if (var81 != null) {
         ResourceLocation itx = var81;
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$2 = 0;
         var2.putString("VisualProfileId", itx.toString());
      }

      ResourceLocation var82 = profile.getImpactVisualProfileId();
      if (var82 != null) {
         ResourceLocation itx = var82;
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$3 = 0;
         var2.putString("ImpactVisualProfileId", itx.toString());
      }

      var2.putString("MotionSync", profile.getMotionSync().name());
      ResolvedProjectileCollision var83 = profile.getCollision();
      if (var83 != null) {
         ResolvedProjectileCollision collision = var83;
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$4 = 0;
         CompoundTag var32 = new CompoundTag();
         String var33 = "Collision";
         int $i$a$_apply_ProjectileProfiles$encodeSnapshot$1$4$1 = 0;
         var32.putFloat("Width", collision.getWidth());
         var32.putFloat("Height", collision.getHeight());
         Unit var44 = Unit.INSTANCE;
         var2.put(var33, (Tag)var32);
      }

      var2.putInt("Luminance", profile.getLuminance());
      var2.putString("TrailMode", profile.getTrailMode().name());
      var2.putFloat("RenderScale", profile.getRenderScale());
      GuidedPropulsionProfile var84 = profile.getGuidedPropulsion();
      if (var84 != null) {
         GuidedPropulsionProfile propulsion = var84;
         int $i$a$_let_ProjectileProfiles$encodeSnapshot$1$5 = 0;
         var2.put("GuidedPropulsion", (Tag)propulsion.toTag());
      }

      var2.putString("Extensions", profile.extensions().toString());
      return var2;
   }

   private final ResolvedProjectileProfile decodeSnapshot(CompoundTag tag, ResourceLocation expectedId) {
      if (tag.contains("Version", 3) && tag.getInt("Version") == 1) {
         ResourceLocation var10000 = this.readResourceLocation(tag, "Id");
         if (var10000 == null) {
            return null;
         } else {
            ResourceLocation id = var10000;
            if (expectedId != null && !Intrinsics.areEqual(id, expectedId)) {
               return null;
            } else {
               ProjectileCombatDescriptor var92;
               if (tag.contains("Combat", 10)) {
                  CompoundTag combatTag = tag.getCompound("Combat");
                  Intrinsics.checkNotNull(combatTag);
                  String key$iv = "HullDamageClass";
                  int $i$f$readRequiredEnum = 0;
                  Enum var83;
                  if (!combatTag.contains(key$iv, 8)) {
                     var83 = null;
                  } else {
                     String name$iv = combatTag.getString(key$iv);
                     Object[] $this$firstOrNull$iv$iv = ProjectileHullDamageClass.values();
                     int $i$f$firstOrNull = 0;
                     int var15 = 0;
                     int var16 = $this$firstOrNull$iv$iv.length;

                     while (true) {
                        if (var15 < var16) {
                           Object element$iv$iv = $this$firstOrNull$iv$iv[var15];
                           Enum it$iv = (Enum)element$iv$iv;
                           int $i$a$_firstOrNull_ProjectileProfiles$readRequiredEnum$1$iv = 0;
                           if (!Intrinsics.areEqual(it$iv.name(), name$iv)) {
                              var15++;
                              continue;
                           }

                           var10000 = (ResourceLocation)element$iv$iv;
                        } else {
                           var10000 = null;
                        }

                        var83 = (Enum)var10000;
                        break;
                     }
                  }

                  ProjectileHullDamageClass var85 = (ProjectileHullDamageClass)var83;
                  if ((ProjectileHullDamageClass)var83 == null) {
                     return null;
                  }

                  ProjectileHullDamageClass damageClass = var85;
                  Integer var86 = this.readNonNegativeInt(combatTag, "HullDamage");
                  if (var86 == null) {
                     return null;
                  }

                  int renderScale = var86;
                  Integer var87 = this.readNonNegativeInt(combatTag, "ModuleDamage");
                  if (var87 == null) {
                     return null;
                  }

                  int this_$iv = var87;
                  boolean key$ivx = combatTag.contains("CaliberMm");
                  boolean var53 = combatTag.contains("DiameterMm");
                  Double var57 = this.readFiniteDouble(combatTag, "CaliberMm");
                  Double var61 = this.readFiniteDouble(combatTag, "DiameterMm");
                  if (key$ivx && var57 == null
                     || var53 && var61 == null
                     || var57 != null && var57 <= 0.0
                     || var61 != null && var61 <= 0.0
                     || var57 == null && var61 == null) {
                     return null;
                  }

                  ProjectileHeAspect var91;
                  if (combatTag.contains("HeAspect", 10)) {
                     CompoundTag aspectTag = combatTag.getCompound("HeAspect");
                     Intrinsics.checkNotNull(aspectTag);
                     Double var88 = this.readFiniteDouble(aspectTag, "PenetrationMm");
                     if (var88 == null) {
                        return null;
                     }

                     Double var74 = var88;
                     double it = var74.doubleValue();
                     int $i$a$_takeIf_ProjectileProfiles$decodeSnapshot$combat$heAspect$1 = 0;
                     Double var89 = it >= 0.0 ? var74 : null;
                     if ((it >= 0.0 ? var74 : null) == null) {
                        return null;
                     }

                     double var90 = var89;
                     Integer var10001 = this.readNonNegativeInt(aspectTag, "HullDamage");
                     if (var10001 == null) {
                        return null;
                     }

                     int var99 = var10001;
                     Integer var10002 = this.readNonNegativeInt(aspectTag, "ModuleDamage");
                     if (var10002 == null) {
                        return null;
                     }

                     int var29 = var10002;
                     int var30 = var99;
                     double var31 = var90;
                     var91 = new ProjectileHeAspect(var31, var30, var29);
                  } else {
                     var91 = null;
                  }

                  ProjectileHeAspect heAspect = var91;
                  var92 = new ProjectileCombatDescriptor;
                  ResourceLocation var100 = this.readResourceLocation(combatTag, "ProfileId");
                  if (var100 == null) {
                     var100 = id;
                  }

                  var92./* $VF: Unable to resugar constructor */<init>(
                     var100,
                     this.readResourceLocation(combatTag, "WeaponId"),
                     this.readResourceLocation(combatTag, "RoundId"),
                     this.readResourceLocation(combatTag, "MunitionType"),
                     this.readResourceLocation(combatTag, "DamageType"),
                     var57,
                     this.readFiniteDouble(combatTag, "PenetrationMm"),
                     combatTag.contains("Tandem", 1) && combatTag.getBoolean("Tandem"),
                     this.readPenetrationCurve(combatTag),
                     this.readRicochetCurve(combatTag),
                     var61,
                     damageClass,
                     renderScale,
                     this_$iv,
                     heAspect
                  );
               } else {
                  var92 = null;
               }

               ProjectileCombatDescriptor combat = var92;
               ResolvedProjectileCollision var93;
               if (tag.contains("Collision", 10)) {
                  CompoundTag collisionTag = tag.getCompound("Collision");
                  float width = collisionTag.getFloat("Width");
                  float height = collisionTag.getFloat("Height");
                  var93 = collisionTag.contains("Width", 5)
                        && collisionTag.contains("Height", 5)
                        && !Float.isInfinite(width)
                        && !Float.isNaN(width)
                        && !Float.isInfinite(height)
                        && !Float.isNaN(height)
                        && width > 0.0F
                        && height > 0.0F
                     ? new ResolvedProjectileCollision(width, height)
                     : null;
               } else {
                  var93 = null;
               }

               ResolvedProjectileCollision collision = var93;
               int luminance = tag.contains("Luminance", 3) ? RangesKt.coerceIn(tag.getInt("Luminance"), 0, 15) : 0;
               Float var50 = tag.getFloat("RenderScale");
               float itx = var50.floatValue();
               int $i$a$_takeIf_ProjectileProfiles$decodeSnapshot$renderScale$1 = 0;
               boolean var94 = tag.contains("RenderScale", 5) && !Float.isInfinite(itx) && !Float.isNaN(itx) && itx > 0.0F;
               float renderScalex = (var94 ? var50 : null) != null ? var94 ? var50 : null : 1.0F;
               ResourceLocation var101 = this.readResourceLocation(tag, "VisualProfileId");
               ResourceLocation var10003 = this.readResourceLocation(tag, "ImpactVisualProfileId");
               String var51 = "MotionSync";
               Enum var55 = MotionSyncPolicy.INHERIT;
               ResourceLocation var24 = var10003;
               ResourceLocation var23 = var101;
               $i$a$_takeIf_ProjectileProfiles$decodeSnapshot$renderScale$1 = 0;
               Enum var95;
               if (!tag.contains(var51, 8)) {
                  var95 = var55;
               } else {
                  String name$iv = tag.getString(var51);
                  Object[] $this$firstOrNull$iv$iv = MotionSyncPolicy.values();
                  int $i$f$firstOrNull = 0;
                  int var70 = 0;
                  int var72 = $this$firstOrNull$iv$iv.length;

                  while (true) {
                     if (var70 >= var72) {
                        var10000 = null;
                        break;
                     }

                     Object element$iv$iv = $this$firstOrNull$iv$iv[var70];
                     Enum it$iv = (Enum)element$iv$iv;
                     int $i$a$_firstOrNull_ProjectileProfiles$readEnum$1$iv = 0;
                     if (Intrinsics.areEqual(it$iv.name(), name$iv)) {
                        var10000 = (ResourceLocation)element$iv$iv;
                        break;
                     }

                     var70++;
                  }

                  var95 = (Enum)var10000;
                  if ((Enum)var10000 == null) {
                     var95 = var55;
                  }
               }

               Enum var25 = var95;
               MotionSyncPolicy var10004 = (MotionSyncPolicy)var25;
               String var52 = "TrailMode";
               Enum var56 = ProjectileTrailMode.DEFAULT;
               MotionSyncPolicy var82 = var10004;
               $i$a$_takeIf_ProjectileProfiles$decodeSnapshot$renderScale$1 = 0;
               Enum var97;
               if (!tag.contains(var52, 8)) {
                  var97 = var56;
               } else {
                  String name$iv = tag.getString(var52);
                  Object[] $this$firstOrNull$iv$iv = ProjectileTrailMode.values();
                  int $i$f$firstOrNull = 0;
                  int var71 = 0;
                  int var73 = $this$firstOrNull$iv$iv.length;

                  while (true) {
                     if (var71 >= var73) {
                        var10000 = null;
                        break;
                     }

                     Object element$iv$iv = $this$firstOrNull$iv$iv[var71];
                     Enum it$iv = (Enum)element$iv$iv;
                     int $i$a$_firstOrNull_ProjectileProfiles$readEnum$1$iv = 0;
                     if (Intrinsics.areEqual(it$iv.name(), name$iv)) {
                        var10000 = (ResourceLocation)element$iv$iv;
                        break;
                     }

                     var71++;
                  }

                  var97 = (Enum)var10000;
                  if ((Enum)var10000 == null) {
                     var97 = var56;
                  }
               }

               Enum var28 = var97;
               ProjectileTrailMode var10007 = (ProjectileTrailMode)var28;
               JsonObject var10009 = this.readExtensions(tag);
               GuidedPropulsionProfile var33 = this.readGuidedPropulsion(tag, combat);
               JsonObject var34 = var10009;
               ProjectileTrailMode var36 = var10007;
               return new ResolvedProjectileProfile(id, combat, var23, var24, var82, collision, luminance, var36, renderScalex, var34, var33);
            }
         }
      } else {
         return null;
      }
   }

   private final ResourceLocation readResourceLocation(CompoundTag tag, String key) {
      return !tag.contains(key, 8) ? null : ResourceLocation.tryParse(tag.getString(key));
   }

   private final Double readFiniteDouble(CompoundTag tag, String key) {
      if (!tag.contains(key, 6)) {
         return null;
      } else {
         Double var3 = tag.getDouble(key);
         double it = var3.doubleValue();
         int $i$a$_takeIf_ProjectileProfiles$readFiniteDouble$1 = 0;
         return !Double.isInfinite(it) && !Double.isNaN(it) ? var3 : null;
      }
   }

   private final Integer readNonNegativeInt(CompoundTag tag, String key) {
      if (!tag.contains(key, 3)) {
         return null;
      } else {
         Integer var3 = tag.getInt(key);
         int it = var3.intValue();
         int $i$a$_takeIf_ProjectileProfiles$readNonNegativeInt$1 = 0;
         return it >= 0 ? var3 : null;
      }
   }

   private final PenetrationCurve readPenetrationCurve(CompoundTag tag) {
      if (!tag.contains("PenetrationCurve", 10)) {
         return null;
      } else {
         CompoundTag curveTag = tag.getCompound("PenetrationCurve");
         Intrinsics.checkNotNull(curveTag);
         List var10000 = this.readDoubleList(curveTag, "DistancesMetres");
         if (var10000 == null) {
            return null;
         } else {
            List distances = var10000;
            var10000 = this.readDoubleList(curveTag, "PenetrationMm");
            if (var10000 == null) {
               return null;
            } else {
               List penetration = var10000;
               if (distances.size() != penetration.size()) {
                  return null;
               } else {
                  PenetrationCurve var5 = new PenetrationCurve(distances, penetration);
                  int $i$a$_takeIf_ProjectileProfiles$readPenetrationCurve$1 = 0;
                  return var5.isValid() ? var5 : null;
               }
            }
         }
      }
   }

   private final RicochetCurve readRicochetCurve(CompoundTag tag) {
      if (!tag.contains("RicochetCurve", 10)) {
         return null;
      } else {
         CompoundTag curveTag = tag.getCompound("RicochetCurve");
         Intrinsics.checkNotNull(curveTag);
         List var10000 = this.readDoubleList(curveTag, "IncidenceAnglesDegrees");
         if (var10000 == null) {
            return null;
         } else {
            List angles = var10000;
            var10000 = this.readDoubleList(curveTag, "Probability");
            if (var10000 == null) {
               return null;
            } else {
               List probability = var10000;
               if (angles.size() != probability.size()) {
                  return null;
               } else {
                  RicochetCurve var5 = new RicochetCurve(angles, probability);
                  int $i$a$_takeIf_ProjectileProfiles$readRicochetCurve$1 = 0;
                  return var5.isValid() ? var5 : null;
               }
            }
         }
      }
   }

   private final GuidedPropulsionProfile readGuidedPropulsion(CompoundTag tag, ProjectileCombatDescriptor combat) {
      if (this.supportsGuidedMunition(combat != null ? combat.getMunitionType() : null) && tag.contains("GuidedPropulsion", 10)) {
         CompoundTag propulsion = tag.getCompound("GuidedPropulsion");
         GuidedPropulsionProfile.Companion var10000 = GuidedPropulsionProfile.Companion;
         Intrinsics.checkNotNull(propulsion);
         return var10000.fromTag(propulsion);
      } else {
         return null;
      }
   }

   private final ListTag doubleListTag(List<Double> values) {
      ListTag var2 = new ListTag();
      ListTag list = var2;
      int $i$a$_also_ProjectileProfiles$doubleListTag$1 = 0;
      Iterable $this$forEach$iv = values;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         double it = ((Number)element$iv).doubleValue();
         int $i$a$_forEach_ProjectileProfiles$doubleListTag$1$1 = 0;
         list.add(DoubleTag.valueOf(it));
      }

      return var2;
   }

   private final List<Double> readDoubleList(CompoundTag tag, String key) {
      if (!tag.contains(key, 9)) {
         return null;
      } else {
         ListTag list = tag.getList(key, 6);
         int values = list.size();
         if (1 <= values ? values >= 33 : true) {
            return null;
         } else {
            ArrayList valuesx = new ArrayList(list.size());
            int index = 0;

            for (int var6 = list.size(); index < var6; index++) {
               Tag var10 = list.get(index);
               DoubleTag var10000 = var10 instanceof DoubleTag ? (DoubleTag)var10 : null;
               if ((var10 instanceof DoubleTag ? (DoubleTag)var10 : null) == null) {
                  return null;
               }

               double value = var10000.getAsDouble();
               if (Double.isInfinite(value) || Double.isNaN(value) || value < 0.0) {
                  return null;
               }

               Double var12 = value;
               valuesx.add(var12);
            }

            return valuesx;
         }
      }
   }

   // $VF: synthetic method
   private final <E extends Enum<E>> E readEnum(CompoundTag tag, String key, E fallback) {
      int $i$f$readEnum = 0;
      if (!tag.contains(key, 8)) {
         return (E)fallback;
      } else {
         String name = tag.getString(key);
         Intrinsics.reifiedOperationMarker(5, "E");
         Object[] $this$firstOrNull$iv = new Enum[0];
         int $i$f$firstOrNull = 0;
         int var8 = 0;
         int var9 = $this$firstOrNull$iv.length;

         Object var10000;
         while (true) {
            if (var8 >= var9) {
               var10000 = null;
               break;
            }

            Object element$iv = $this$firstOrNull$iv[var8];
            Enum it = (Enum)element$iv;
            int $i$a$_firstOrNull_ProjectileProfiles$readEnum$1 = 0;
            if (Intrinsics.areEqual(it.name(), name)) {
               var10000 = element$iv;
               break;
            }

            var8++;
         }

         return (E)((Enum)var10000 != null ? var10000 : fallback);
      }
   }

   // $VF: synthetic method
   private final <E extends Enum<E>> E readRequiredEnum(CompoundTag tag, String key) {
      int $i$f$readRequiredEnum = 0;
      if (!tag.contains(key, 8)) {
         return null;
      } else {
         String name = tag.getString(key);
         Intrinsics.reifiedOperationMarker(5, "E");
         Object[] $this$firstOrNull$iv = new Enum[0];
         int $i$f$firstOrNull = 0;
         int var7 = 0;
         int var8 = $this$firstOrNull$iv.length;

         Object var10000;
         while (true) {
            if (var7 >= var8) {
               var10000 = null;
               break;
            }

            Object element$iv = $this$firstOrNull$iv[var7];
            Enum it = (Enum)element$iv;
            int $i$a$_firstOrNull_ProjectileProfiles$readRequiredEnum$1 = 0;
            if (Intrinsics.areEqual(it.name(), name)) {
               var10000 = element$iv;
               break;
            }

            var7++;
         }

         return (E)var10000;
      }
   }

   private final JsonObject readExtensions(CompoundTag tag) {
      if (!tag.contains("Extensions", 8)) {
         return new JsonObject();
      } else {
         ProjectileProfiles var3 = this;

         ProjectileProfiles $this$readExtensions_u24lambda_u2464;
         try {
            $this$readExtensions_u24lambda_u2464 = var3;
            int $i$a$_runCatching_ProjectileProfiles$readExtensions$1 = 0;
            $this$readExtensions_u24lambda_u2464 = (ProjectileProfiles)Result.constructor-impl(JsonParser.parseString(tag.getString("Extensions")));
         } catch (Throwable var7) {
            $this$readExtensions_u24lambda_u2464 = (ProjectileProfiles)Result.constructor-impl(ResultKt.createFailure(var7));
         }

         JsonElement var2 = (JsonElement)(Result.isFailure-impl($this$readExtensions_u24lambda_u2464) ? null : $this$readExtensions_u24lambda_u2464);
         if (var2 != null) {
            int $i$a$_takeIf_ProjectileProfiles$readExtensions$2 = 0;
            JsonElement var8 = var2.isJsonObject() ? var2 : null;
            if (var8 != null) {
               $this$readExtensions_u24lambda_u2464 = var8.getAsJsonObject();
               if ($this$readExtensions_u24lambda_u2464 != null) {
                  return $this$readExtensions_u24lambda_u2464;
               }
            }
         }

         return new JsonObject();
      }
   }

   static {
      Map var10000 = Collections.synchronizedMap(new WeakHashMap());
      Intrinsics.checkNotNullExpressionValue(var10000, "synchronizedMap(...)");
      serverLaunchPositions = var10000;
   }

      private static final class CachedProfile {
      private final long generation;
      @NotNull
      private final ResolvedProjectileProfile profile;

      public CachedProfile(long generation, @NotNull ResolvedProjectileProfile profile) {
         Intrinsics.checkNotNullParameter(profile, "profile");
         super();
         this.generation = generation;
         this.profile = profile;
      }

      public final long getGeneration() {
         return this.generation;
      }

      @NotNull
      public final ResolvedProjectileProfile getProfile() {
         return this.profile;
      }

      public final long component1() {
         return this.generation;
      }

      @NotNull
      public final ResolvedProjectileProfile component2() {
         return this.profile;
      }

      @NotNull
      public final ProjectileProfiles.CachedProfile copy(long generation, @NotNull ResolvedProjectileProfile profile) {
         Intrinsics.checkNotNullParameter(profile, "profile");
         return new ProjectileProfiles.CachedProfile(generation, profile);
      }

      // $VF: synthetic method
      public static ProjectileProfiles.CachedProfile copy$default(
         ProjectileProfiles.CachedProfile var0, long var1, ResolvedProjectileProfile var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.generation;
         }

         if ((var4 & 2) != 0) {
            var3 = var0.profile;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "CachedProfile(generation=" + this.generation + ", profile=" + this.profile + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.generation);
         return result * 31 + this.profile.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProjectileProfiles.CachedProfile var2)) {
            return false;
         } else {
            return this.generation != var2.generation ? false : Intrinsics.areEqual(this.profile, var2.profile);
         }
      }
   }

      private static final class SnapshotProfileSource implements ProfiledProjectile {
      @NotNull
      private final ResourceLocation id;
      @NotNull
      private final ResolvedProjectileProfile profile;

      public SnapshotProfileSource(@NotNull ResourceLocation id, @NotNull ResolvedProjectileProfile profile) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(profile, "profile");
         super();
         this.id = id;
         this.profile = profile;
      }

      @NotNull
      @Override
      public ResourceLocation getProjectileProfileId() {
         return this.id;
      }

      @NotNull
      @Override
      public ResolvedProjectileProfile getResolvedProjectileProfile() {
         return this.profile;
      }

      @Override
      public void setProjectileProfileId(@Nullable ResourceLocation id) {
         throw new UnsupportedOperationException("Decoded projectile profile snapshots are immutable");
      }

      @Override
      public void copyProjectileProfileFrom(@NotNull ProfiledProjectile source) {
         ProfiledProjectile.DefaultImpls.copyProjectileProfileFrom(this, source);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[MotionSyncPolicy.values().length];

         try {
            var0[MotionSyncPolicy.INHERIT.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[MotionSyncPolicy.NONE.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[MotionSyncPolicy.ENTITY_INTERVAL.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[MotionSyncPolicy.EVERY_TICK.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
