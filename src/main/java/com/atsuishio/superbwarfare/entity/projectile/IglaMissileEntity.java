package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCartridges;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IglaMissileEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   @NotNull
   public static final IglaMissileEntity.Companion Companion = new IglaMissileEntity.Companion(null);
   private static final double FLARE_SCAN_RANGE = 36.0;
   private static final double FLARE_GATE_HALF_DEG = 30.0;

   public IglaMissileEntity(@NotNull EntityType<? extends IglaMissileEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super.noCulling = true;
   }

   public IglaMissileEntity(@Nullable Entity entity, @NotNull Level level, float damage, float explosionDamage, float explosionRadius) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.IGLA_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, entity, level);
      super.noCulling = true;
      this.setDamageValue(damage);
      this.setExplosionDamageValue(explosionDamage);
      this.setExplosionRadiusValue(explosionRadius);
      this.setDurability(0);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.MEDIUM_ANTI_AIR_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID());
         if (!this.distracted && !this.level().isClientSide) {
            if (CountermeasureConfig.kinematic()) {
               if (super.tickCount % 2 == 0) {
                  FlareDecoyEntity var12 = this.evaluateKinematicFlareDecoy(entity);
                  if (var12 != null) {
                     FlareDecoyEntity flare = var12;
                     int $i$a$_let_IglaMissileEntity$tick$1 = 0;
                     this.setTargetUUID(flare.getStringUUID());
                     this.distracted = true;
                  }
               }
            } else {
               Entity var13 = SeekTool.seekDecoy((Entity)this, 32.0, 90.0);
               if (var13 != null) {
                  Entity e = var13;
                  int $i$a$_let_IglaMissileEntity$tick$2 = 0;
                  this.setTargetUUID(e.getStringUUID());
                  this.distracted = true;
               }
            }
         }

         if (entity != null && !Intrinsics.areEqual(this.getTargetUUID(), "none")) {
            boolean var14 = false;
            label111:
            if (entity instanceof VehicleEntity) {
               if (CountermeasureConfig.strictWarningHardware()) {
                  AircraftCountermeasureDefinition var15 = AircraftCountermeasures.Companion.definition((VehicleEntity)entity);
                  if (var15 != null ? !var15.getMissileApproachWarning() : true) {
                     var14 = false;
                     break label111;
                  }
               }

               var14 = true;
            } else {
               var14 = true;
            }

            boolean allowDirectWarning = var14;
            if (allowDirectWarning
               && (!entity.getPassengers().isEmpty() || entity instanceof VehicleEntity)
               && entity.tickCount % (int)Math.max(0.04 * this.distanceTo(entity), 2.0) == 0) {
               entity.level()
                  .playSound(
                     null,
                     entity.getOnPos(),
                     entity instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                     SoundSource.PLAYERS,
                     2.0F,
                     1.0F
                  );
            }

            Vec3 targetPos = new Vec3(entity.getX(), entity.getY() + 0.5F * entity.getBbHeight() + (entity instanceof EnderDragon ? -3 : 0), entity.getZ());
            Vec3 var16 = this.position();
            Intrinsics.checkNotNullExpressionValue(var16, "position(...)");
            Vec3 var10002 = entity.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
            Vec3 toVec = RangeTool.calculateFiringSolution(var16, targetPos, var10002, this.getDeltaMovement().length(), 0.0);
            if (super.tickCount > 1) {
               Vec3 var10001 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
               this.lostTarget = VectorToolKt.angleTo(var10001, toVec) > 120.0 && !this.lostTarget;
               Entity owner = this.getOwner();
               if (owner instanceof Player && ((Player)owner).getMainHandItem().is((Item)ModItems.IGLA_9K38.get()) && !this.lost) {
                  boolean var19 = false;
                  label88: {
                     ItemStack handItem = ((Player)owner).getMainHandItem();
                     GunData.Companion var17 = GunData.Companion;
                     Intrinsics.checkNotNull(handItem);
                     GunData data = GunData.Companion.from$default(var17, handItem, null, 2, null);
                     if (data.zooming.get()) {
                        var10001 = ((Player)owner).getEyePosition();
                        Intrinsics.checkNotNullExpressionValue(var10001, "getEyePosition(...)");
                        Level var10003 = this.level();
                        Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
                        if (VectorTool.checkNoClip(var10001, targetPos, var10003)) {
                           var19 = false;
                           break label88;
                        }
                     }

                     var19 = true;
                  }

                  this.lost = var19;
               }

               if (!this.lostTarget && !this.lost) {
                  this.turn(toVec, RangesKt.coerceIn((super.tickCount - 1) * 0.5F, 0.0F, 15.0F));
                  NativeMissileThrust var20 = NativeMissileThrust.INSTANCE;
                  var10002 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
                  Vec3 var22 = this.getLookAngle();
                  Intrinsics.checkNotNullExpressionValue(var22, "getLookAngle(...)");
                  this.setDeltaMovement(var20.step(var10002, var22, super.tickCount, 8.4, 0.24));
               }

               if (this.lostTarget) {
                  this.setTargetUUID("none");
               }
            }
         }

         if (this.lost) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.03, 0.0));
            this.setTargetUUID("none");
         }
      }
   }

   private final FlareDecoyEntity evaluateKinematicFlareDecoy(Entity target) {
      Vec3 velocity = this.getDeltaMovement();
      Vec3 dir = velocity.lengthSqr() > 1.0E-6 ? velocity.normalize() : this.getLookAngle();
      AABB box = this.getBoundingBox().inflate(36.0);
      List flares = this.level().getEntitiesOfClass(FlareDecoyEntity.class, box, _a0 -> IglaMissileEntity.evaluateKinematicFlareDecoy$lambda$2((FlareDecoyEntity)_a0));
      if (flares.isEmpty()) {
         return null;
      } else {
         double gateCos = Math.cos(Math.toRadians(30.0));
         double weightSum = 0.0;
         FlareDecoyEntity bestFlare = null;
         double bestWeight = 0.0;

         for (FlareDecoyEntity flare : (java.util.List<FlareDecoyEntity>)(flares)) {
            Vec3 rel = flare.position().subtract(this.position());
            double distSqr = rel.lengthSqr();
            if (!(distSqr <= 1.0E-6) && !(distSqr > 1296.0)) {
               double cosAngle = dir.dot(rel.scale(1.0 / Math.sqrt(distSqr)));
               if (!(cosAngle < gateCos)) {
                  double brightness = KinematicCountermeasureState.Companion.flareBrightness(flare.tickCount);
                  if (!(brightness <= 0.05)) {
                     double angleFactor = RangesKt.coerceIn((cosAngle - gateCos) / (1.0 - gateCos), 0.0, 1.0);
                     double weight = brightness * (0.45 + 0.55 * angleFactor);
                     weightSum += weight;
                     if (weight > bestWeight) {
                        bestWeight = weight;
                        bestFlare = flare;
                     }
                  }
               }
            }
         }

         if (bestFlare != null && !(weightSum <= 0.0)) {
            Pair var26 = this.targetSignature(target);
            double targetHeat = ((Number)var26.component1()).doubleValue();
            double targetGLoad = ((Number)var26.component2()).doubleValue();
            double chance = Companion.kinematicFlareDistractionChance$superbwarfare(weightSum, targetHeat, targetGLoad);
            return chance > 0.0 && super.random.nextDouble() < chance ? bestFlare : null;
         } else {
            return null;
         }
      }
   }

   private final Pair<Double, Double> targetSignature(Entity target) {
      VehicleEntity var10000 = target instanceof VehicleEntity ? (VehicleEntity)target : null;
      if ((target instanceof VehicleEntity ? (VehicleEntity)target : null) == null) {
         return TuplesKt.to(0.85, 1.0);
      } else {
         VehicleEntity vehicle = var10000;
         if (!AircraftCountermeasures.Companion.isAircraft(vehicle)) {
            return TuplesKt.to(0.85, 1.0);
         } else {
            double var18 = 0.0;
            double heat;
            label48: {
               boolean heli = vehicle.getVehicleType() == VehicleType.HELICOPTER;
               VehicleFlightInstrumentSnapshot snapshot = vehicle.getVehicleFlightInstrumentSnapshot(1.0F);
               AircraftCartridges var15 = AircraftCartridges.INSTANCE;
               boolean var10002 = vehicle.engineRunning();
               FixedWingControlSurfaceSnapshot var10003 = snapshot.getControlSurfaces();
               heat = var15.heat(heli, var10002, var10003 != null ? var10003.getAfterburnerActive() : false, snapshot.getThrottle());
               Double var16 = snapshot.getFixedWingSignedLiftG();
               if (var16 != null) {
                  Double var9 = var16;
                  double it = var9.doubleValue();
                  int $i$a$_takeIf_IglaMissileEntity$targetSignature$gLoad$1 = 0;
                  Double var17 = !Double.isInfinite(it) && !Double.isNaN(it) ? var9 : null;
                  if (var17 != null) {
                     var18 = var17;
                     break label48;
                  }
               }

               var18 = vehicle.getLastAircraftGLoad$superbwarfare();
            }

            double gLoad = var18;
            return TuplesKt.to(heat, gLoad);
         }
      }
   }

   @Override
   public boolean isMotorProjectile() {
      return true;
   }

   @Override
   public boolean isMotorBurning() {
      int var1 = super.tickCount;
      return (2 <= var1 ? var1 < 121 : false) && !this.lost;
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

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getIGLA_9K38_MISSILE_MODEL();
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

   private static final boolean evaluateKinematicFlareDecoy$lambda$2(FlareDecoyEntity it) {
      return it.isAlive() && !it.isRemoved();
   }

   private static final boolean evaluateKinematicFlareDecoy$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   @JvmStatic
   public static final double manoeuvre$superbwarfare(double gLoad) {
      return Companion.manoeuvre$superbwarfare(gLoad);
   }

   @JvmStatic
   public static final double kinematicFlareDistractionChance$superbwarfare(double flareWeightSum, double targetHeat, double targetGLoad) {
      return Companion.kinematicFlareDistractionChance$superbwarfare(flareWeightSum, targetHeat, targetGLoad);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final double manoeuvre$superbwarfare(double gLoad) {
         double g = !Double.isInfinite(gLoad) && !Double.isNaN(gLoad) ? Math.abs(gLoad) : 1.0;
         return 1.0 + RangesKt.coerceIn(g - 1.0, 0.0, 6.0) * 0.28;
      }

      @JvmStatic
      public final double kinematicFlareDistractionChance$superbwarfare(double flareWeightSum, double targetHeat, double targetGLoad) {
         if (!Double.isInfinite(flareWeightSum) && !Double.isNaN(flareWeightSum) && !(flareWeightSum <= 0.0)) {
            double heat = !Double.isInfinite(targetHeat) && !Double.isNaN(targetHeat) ? Math.max(targetHeat, 0.15) : 1.0;
            double ratio = flareWeightSum * this.manoeuvre$superbwarfare(targetGLoad) / heat;
            return ratio < 0.7 ? 0.0 : RangesKt.coerceIn((ratio - 0.7) / 3.0, 0.0, 0.65);
         } else {
            return 0.0;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
