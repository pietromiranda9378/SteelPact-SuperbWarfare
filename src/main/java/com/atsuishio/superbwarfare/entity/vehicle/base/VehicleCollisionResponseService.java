package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class VehicleCollisionResponseService {
   @NotNull
   public static final VehicleCollisionResponseService.Companion Companion = new VehicleCollisionResponseService.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final HashMap<Integer, Long> resolvedTick;
   @NotNull
   private final HashMap<Integer, Pair<Long, Double>> lastHit;
   private long contactTick;
   private long movedTick;
   public static final double QUERY_MARGIN = 12.0;
   public static final double FLAT_NORMAL_MIN = 0.35;
   public static final long DAMAGE_COOLDOWN = 10L;
   public static final double MERGED_DEPTH = 0.3;

   public VehicleCollisionResponseService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.resolvedTick = new HashMap<>();
      this.lastHit = new HashMap<>();
      this.contactTick = Long.MIN_VALUE;
      this.movedTick = Long.MIN_VALUE;
   }

   public final long getContactTick() {
      return this.contactTick;
   }

   public final boolean touchedVehicleThisTick() {
      return this.contactTick == this.vehicle.level().getGameTime();
   }

   public final void tick() {
      if (!this.vehicle.level().isClientSide && !this.vehicle.isRemoved() && !this.vehicle.noPhysics && this.vehicle.getVehicle() == null) {
         if (this.vehicle.getVehicleType() != VehicleType.DRONE) {
            if (!(this.vehicle instanceof DeckSurfaceEntity)) {
               boolean moving = this.vehicle.getDeltaMovement().lengthSqr() > 1.0E-6;
               if (moving || this.vehicle.tickCount % 4 == 0) {
                  long gameTime = this.vehicle.level().getGameTime();
                  if (this.vehicle.tickCount % 100 == 0) {
                     this.prune(gameTime);
                  }

                  AABB bounds = VehicleMotionUtils.INSTANCE.calculateCombinedAABBOptimized(this.vehicle);
                  AABB query = bounds.expandTowards(this.vehicle.getDeltaMovement()).inflate(12.0);
                  List candidates = this.vehicle.level().getEntitiesOfClass(VehicleEntity.class, query, _a0 -> VehicleCollisionResponseService.tick$lambda$0(this, (VehicleEntity)_a0));
                  if (!candidates.isEmpty()) {
                     Object own = null;

                     for (VehicleEntity other : (java.lang.Iterable<VehicleEntity>)(candidates)) {
                        if (this.vehicle.isRemoved() || !this.vehicle.isAlive()) {
                           return;
                        }

                        Long var10000 = this.resolvedTick.get(other.getId());
                        if ((var10000 == null || var10000 != gameTime) && !other.isRemoved()) {
                           VehicleMotionUtils var19 = VehicleMotionUtils.INSTANCE;
                           Intrinsics.checkNotNull(other);
                           AABB otherBounds = var19.calculateCombinedAABBOptimized(other);
                           if (otherBounds.expandTowards(other.getDeltaMovement())
                              .intersects(bounds.expandTowards(this.vehicle.getDeltaMovement()).inflate(0.05))) {
                              List _ownParts = (List)own;
                              if (_ownParts == null) {
                                 List relative = VehicleEntityContacts.INSTANCE.parts(this.vehicle);
                                 int $i$a$_also_VehicleCollisionResponseService$tick$ownParts$1 = 0;
                                 own = relative;
                                 _ownParts = relative;
                              }

                              List ownParts = _ownParts;
                              if (ownParts.isEmpty()) {
                                 return;
                              }

                              Vec3 otherMotion = other.getCollisionResponse$superbwarfare().movedTick == gameTime ? Vec3.ZERO : other.getDeltaMovement();
                              Vec3 relative = this.vehicle.getDeltaMovement().subtract(otherMotion);
                              VehicleEntityContacts var21 = VehicleEntityContacts.INSTANCE;
                              List var10002 = VehicleEntityContacts.INSTANCE.parts(other);
                              Intrinsics.checkNotNull(relative);
                              VehicleEntityContacts.Impact var22 = var21.impact(ownParts, var10002, relative);
                              if (var22 != null) {
                                 VehicleEntityContacts.Impact impact = var22;
                                 Long var16 = gameTime;
                                 this.resolvedTick.put(other.getId(), var16);
                                 var16 = gameTime;
                                 other.getCollisionResponse$superbwarfare().resolvedTick.put(this.vehicle.getId(), var16);
                                 this.resolve(other, impact, gameTime);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final long getMovedTick() {
      return this.movedTick;
   }

   public final void afterMove() {
      if (!this.vehicle.level().isClientSide) {
         this.movedTick = this.vehicle.level().getGameTime();
      }
   }

   private final void resolve(VehicleEntity other, VehicleEntityContacts.Impact impact, long gameTime) {
      boolean ownAircraft = Companion.isAircraft(this.vehicle);
      boolean otherAircraft = Companion.isAircraft(other);
      Vec3 normal = impact.getNormal();
      Vec3 ownVelocity = this.vehicle.getDeltaMovement();
      Vec3 otherVelocity = other.getDeltaMovement();
      if (!ownAircraft && !otherAircraft) {
         Vec3 flat = new Vec3(normal.x, 0.0, normal.z);
         if (flat.lengthSqr() >= 0.12249999999999998) {
            normal = flat.normalize();
         } else {
            if (!(impact.getDepth() > 0.3)) {
               return;
            }

            Vec3 apart = this.vehicle.position().subtract(other.position()).multiply(1.0, 0.0, 1.0);
            Vec3 var10000;
            if (apart.lengthSqr() > 1.0E-6) {
               var10000 = apart.normalize();
               Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
            } else {
               var10000 = this.vehicle.getId() < other.getId() ? new Vec3(1.0, 0.0, 0.0) : new Vec3(-1.0, 0.0, 0.0);
            }

            normal = var10000;
            ownVelocity = Vec3.ZERO;
            otherVelocity = Vec3.ZERO;
         }
      }

      if (this.solidTo(other)) {
         this.contactTick = gameTime;
      }

      if (this.solidTo(this.vehicle)) {
         other.getCollisionResponse$superbwarfare().contactTick = gameTime;
      }

      VehicleImpactModel var17 = VehicleImpactModel.INSTANCE;
      double var10003 = this.vehicle.getMass();
      Intrinsics.checkNotNull(ownVelocity);
      VehicleImpactModel.Body var10001 = new VehicleImpactModel.Body(var10003, ownVelocity, ownAircraft, impact.getOwnZones());
      double var10004 = other.getMass();
      Intrinsics.checkNotNull(otherVelocity);
      VehicleImpactModel.Outcome outcome = var17.resolve(
         var10001, new VehicleImpactModel.Body(var10004, otherVelocity, otherAircraft, impact.getOtherZones()), normal, impact.getDepth()
      );
      this.applyDelta(this.vehicle, outcome.getDeltaA());
      this.applyDelta(other, outcome.getDeltaB());
      if (outcome.getDamages()) {
         Pair previous = this.lastHit.get(other.getId());
         if (previous == null
            || gameTime - ((Number)previous.getFirst()).longValue() >= 10L
            || !(outcome.getClosingSpeed() < ((Number)previous.getSecond()).doubleValue() * 1.5)) {
            this.lastHit.put(other.getId(), TuplesKt.to(gameTime, outcome.getClosingSpeed()));
            other.getCollisionResponse$superbwarfare().lastHit.put(this.vehicle.getId(), TuplesKt.to(gameTime, outcome.getClosingSpeed()));
            this.vehicle.level().playSound(null, this.vehicle, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.vehicle.getSoundSource(), 1.0F, 1.0F);
            Vec3 incoming = this.vehicle.getDeltaMovement().subtract(outcome.getDeltaA());
            Vec3 otherIncoming = other.getDeltaMovement().subtract(outcome.getDeltaB());
            VehicleEntity var20 = this.vehicle;
            var10003 = outcome.getDamageA();
            boolean var23 = outcome.getLethalA();
            boolean var10005 = outcome.getShearA();
            boolean var10006 = outcome.getProtectedA();
            Set var10007 = impact.getOwnZones();
            Intrinsics.checkNotNull(incoming);
            this.damage(var20, other, var10003, var23, var10005, var10006, var10007, incoming);
            VehicleEntity var10002 = this.vehicle;
            var10003 = outcome.getDamageB();
            boolean var24 = outcome.getLethalB();
            var10005 = outcome.getShearB();
            var10006 = outcome.getProtectedB();
            var10007 = impact.getOtherZones();
            Intrinsics.checkNotNull(otherIncoming);
            this.damage(other, var10002, var10003, var24, var10005, var10006, var10007, otherIncoming);
            Level var18 = this.vehicle.level();
            Intrinsics.checkNotNullExpressionValue(var18, "level(...)");
            if (EliteDiagnostics.isEnabled(var18)) {
               Entity var19 = this.vehicle;
               Object[] var14 = new Object[]{
                  "other",
                  other.getStringUUID(),
                  "closing_blocks_per_tick",
                  outcome.getClosingSpeed(),
                  "mass",
                  this.vehicle.getMass(),
                  "other_mass",
                  other.getMass(),
                  "damage_fraction",
                  outcome.getDamageA(),
                  "other_damage_fraction",
                  outcome.getDamageB(),
                  "zones",
                  CollectionsKt.joinToString(impact.getOwnZones(), ", ", "", "", -1, "...", null),
                  "other_zones",
                  CollectionsKt.joinToString(impact.getOtherZones(), ", ", "", "", -1, "...", null)
               };
               EliteDiagnostics.record(var19, "vehicle_impact", "HIT", var14);
            }
         }
      }
   }

   private final void damage(
      VehicleEntity target,
      VehicleEntity striker,
      double fraction,
      boolean lethal,
      boolean shear,
      boolean protectedVal,
      Set<? extends VehicleImpactModel.Zone> zones,
      Vec3 incoming
   ) {
      if (!target.isWreck() && !target.isRemoved() && !(fraction <= 0.0)) {
         if (shear && !zones.contains(VehicleImpactModel.Zone.BODY)) {
            int side = this.wingSide(target, striker);
            if (side != 0) {
               AircraftWreckBreakup.INSTANCE.detach(target, side, incoming);
            }
         }

         RegistryAccess var10000 = target.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10000, "registryAccess(...)");
         Entity var10001 = striker;
         Entity var10002 = striker.getLastDriver();
         if (var10002 == null) {
            var10002 = striker;
         }

         DamageSource source = ModDamageTypes.causeVehicleStrikeDamage(var10000, var10001, var10002);
         float amount = (float)(target.getMaxHealth() * fraction);
         if (protectedVal) {
            amount = Math.min(amount, target.getHealth() - 1.0F);
         }

         if (amount > 0.0F) {
            ResolvedVehicleDamageResult result = target.applyResolvedDamage(
               new ResolvedVehicleDamageRequest(source, amount, ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, lethal)
            );
            if (result.getAccepted() && target.getHealth() <= 0.0F && Companion.isAircraft(target)) {
               AircraftWreckBreakup.INSTANCE.detach(target, 3, incoming);
            }
         }
      }
   }

   private final int wingSide(VehicleEntity target, VehicleEntity striker) {
      AircraftCollisionSnapshot var10000 = target.getAircraftCollisionSnapshot(1.0F);
      if (var10000 == null) {
         return 0;
      } else {
         AircraftCollisionSnapshot snapshot = var10000;
         Vec3 point = striker.position();
         int best = 0;
         double bestDistance = Double.POSITIVE_INFINITY;

         for (AircraftCollisionPart part : snapshot.getParts()) {
            if (part.getActive() && part.getWingSide() != 0) {
               Vec3 center = part.getWorldBounds().getCenter();
               double distance = center.distanceToSqr(point);
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = part.getWingSide();
               }
            }
         }

         return best;
      }
   }

   private final void applyDelta(VehicleEntity target, Vec3 delta) {
      if (!(delta.lengthSqr() < 1.0E-10)) {
         Vec3 var10001 = target.getDeltaMovement().add(delta);
         Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
         target.setDeltaMovement(var10001);
         target.hasImpulse = true;
      }
   }

   private final boolean solidTo(VehicleEntity partner) {
      return partner.canBeCollidedWith() || partner.usesAircraftPhysicalCollision$superbwarfare();
   }

   private final void prune(long gameTime) {
      this.resolvedTick.values().removeIf(_a0 -> VehicleCollisionResponseService.prune$lambda$3(gameTime, (Long)_a0));
      this.lastHit.values().removeIf(_a0 -> VehicleCollisionResponseService.prune$lambda$5(gameTime, (Pair)_a0));
   }

   private static final boolean tick$lambda$0(VehicleCollisionResponseService this$0, VehicleEntity other) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return other != this$0.vehicle
         && other.isAlive()
         && !other.noPhysics
         && other.getVehicle() == null
         && other.getVehicleType() != VehicleType.DRONE
         && !(other instanceof DeckSurfaceEntity)
         && !this$0.vehicle.hasPassenger(other)
         && !other.hasPassenger(this$0.vehicle);
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean prune$lambda$3(long $gameTime, Long it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $gameTime - it > 2L;
   }

   private static final boolean prune$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean prune$lambda$5(long $gameTime, Pair it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $gameTime - ((Number)it.getFirst()).longValue() > 10L;
   }

   private static final boolean prune$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class Companion {
      private Companion() {
      }

      public final boolean isAircraft(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
