package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.projectile.Sc50Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftClusterBomb {
   @NotNull
   public static final AircraftClusterBomb INSTANCE = new AircraftClusterBomb();
   public static final int MAX_SUBMUNITIONS = 256;
   @NotNull
   private static final String KEY = "BvpCluster";
   @NotNull
   private static final String SENSOR_KEY = "BvpClusterSensor";
   @NotNull
   private static final String TYPED_CHILD_KEY = "BvpClusterTypedChild";
   @NotNull
   private static final String TNT_KEY = "TntKg";
   @NotNull
   private static final String DROP_ID_KEY = "ClusterDropId";
   @NotNull
   public static final String BOMBLET_TNT_JSON_KEY = "BombletTntEquivalentKg";
   @NotNull
   private static final WeakHashMap<ServerLevel, LinkedHashMap<UUID, Map<UUID, Integer>>> dropEngagements = new WeakHashMap<>();
   @NotNull
   private static final ResourceLocation CHILD_PROFILE = new ResourceLocation("berts_vehicle_pack", "cluster_bomblet");
   public static final double OPENING_CHARGE_KG = 1.0;

   private AircraftClusterBomb() {
   }

   public final boolean configured(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      return bomb.getPersistentData().contains("BvpCluster");
   }

   public final boolean isTypedChild(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      return bomb.getPersistentData().getBoolean("BvpClusterTypedChild");
   }

   public final boolean isSensorDispenser(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      return bomb.getPersistentData().contains("BvpClusterSensor");
   }

   @JvmStatic
   public static final void configure(@NotNull AerialBombEntity bomb, @NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      Intrinsics.checkNotNullParameter(json, "json");
      if (bomb.level().isClientSide) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      } else {
         String var10;
         label48: {
            JsonElement var10000 = json.get("Mode");
            if (var10000 != null) {
               var10 = var10000.getAsString();
               if (var10 != null) {
                  break label48;
               }
            }

            var10 = "HE";
         }

         String mode = var10;
         int var10002 = json.get("Count").getAsInt();
         double var10003 = json.get("ReleaseHeight").getAsDouble();
         double var10004 = json.get("SpreadSpeed").getAsDouble();
         float var10005 = json.get("BombletDamage").getAsFloat();
         float var10006 = json.get("BombletRadius").getAsFloat();
         int var10007 = json.get("LifetimeTicks").getAsInt();
         ResourceLocation var10009 = configure$profile(json, "BombletProfile");
         JsonElement var10010 = json.get("SensorRadius");
         double var14 = var10010 != null ? var10010.getAsDouble() : 0.0;
         JsonElement var10011 = json.get("SensorShots");
         AircraftClusterBomb.Configuration config = new AircraftClusterBomb.Configuration(
            var10002,
            var10003,
            var10004,
            var10005,
            var10006,
            var10007,
            mode,
            var10009,
            var14,
            var10011 != null ? var10011.getAsInt() : 0,
            configure$profile(json, "SensorProjectileProfile")
         );
         CompoundTag tag = new CompoundTag();
         tag.putInt("Count", config.getCount());
         tag.putDouble("Height", config.getReleaseHeight());
         tag.putDouble("Spread", config.getSpreadSpeed());
         tag.putFloat("Damage", config.getDamage());
         tag.putFloat("Radius", config.getRadius());
         tag.putInt("Life", config.getLifetime());
         tag.putString("Mode", config.getMode());
         ResourceLocation var11 = config.getBombletProfile();
         if (var11 != null) {
            ResourceLocation it = var11;
            int $i$a$_let_AircraftClusterBomb$configure$1 = 0;
            tag.putString("BombletProfile", it.toString());
         }

         ResourceLocation var12 = config.getSensorProjectileProfile();
         if (var12 != null) {
            ResourceLocation it = var12;
            int $i$a$_let_AircraftClusterBomb$configure$2 = 0;
            tag.putString("SensorProjectileProfile", it.toString());
         }

         if (Intrinsics.areEqual(mode, "SENSOR_FUZED")) {
            tag.putDouble("SensorRadius", config.getSensorRadius());
            tag.putInt("SensorShots", config.getSensorShots());
         }

         JsonElement var13 = json.get("BombletTntEquivalentKg");
         tag.putDouble("TntKg", TntEquivalents.sanitize(var13 != null ? var13.getAsDouble() : 0.0));
         bomb.getPersistentData().put("BvpCluster", (Tag)tag);
         bomb.setExplosionDamageValue(0.0F);
         bomb.setExplosionRadiusValue(0.0F);
         TntEquivalents.set((Entity)bomb, 0.0);
      }
   }

   public final boolean tick(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      Level var4 = bomb.level();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) == null) {
         return false;
      } else {
         ServerLevel level = var10000;
         if (this.isSensorDispenser(bomb)) {
            return this.sensorTick(bomb, level);
         } else if (bomb.getPersistentData().contains("BvpCluster") && bomb.tickCount >= 4 && !(bomb.getDeltaMovement().y >= 0.0)) {
            double height = RangesKt.coerceIn(bomb.getPersistentData().getCompound("BvpCluster").getDouble("Height"), 2.0, 32.0);
            Vec3 motion = bomb.getDeltaMovement();
            double fall = -motion.y;
            BlockHitResult point = level.clip(
               new ClipContext(bomb.position(), bomb.position().add(0.0, -(height + fall + 1.0), 0.0), Block.COLLIDER, Fluid.NONE, (Entity)bomb)
            );
            if (point.getType() == Type.MISS) {
               return false;
            } else {
               Double var11 = this.openFraction$superbwarfare(bomb.getY() - point.getLocation().y, height, fall);
               if (var11 != null) {
                  double t = var11;
                  Vec3 var10002 = bomb.position().add(motion.scale(t));
                  Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
                  return this.release(bomb, var10002);
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }
   }

   @Nullable
   public final Double openFraction$superbwarfare(double clearance, double height, double fall) {
      if (!Double.isInfinite(clearance) && !Double.isNaN(clearance) && fall > 0.0) {
         double over = clearance - height;
         if (over <= 0.0) {
            return 0.0;
         } else {
            return over > fall ? null : over / fall;
         }
      } else {
         return null;
      }
   }

   @NotNull
   public final List<Vec3> spread$superbwarfare(int count, double speed, double phase) {
      if ((1 <= count ? count >= 257 : true)
         || Double.isInfinite(speed)
         || Double.isNaN(speed)
         || (0.0 <= speed ? !(speed <= 1.0) : true)
         || Double.isInfinite(phase)
         || Double.isNaN(phase)) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      } else {
         double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
         Iterable $this$map$iv = (Iterable)RangesKt.until(0, count);
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;
         Iterator var13 = $this$map$iv.iterator();

         while (var13.hasNext()) {
            int item$iv$iv = ((IntIterator)var13).nextInt();
            int $i$a$_map_AircraftClusterBomb$spread$1 = 0;
            double radius = speed * Math.sqrt((item$iv$iv + 0.5) / count);
            double angle = phase + goldenAngle * item$iv$iv;
            destination$iv$iv.add(new Vec3(Math.cos(angle) * radius, -0.04, Math.sin(angle) * radius));
         }

         return (List<Vec3>)destination$iv$iv;
      }
   }

   private final Map<UUID, Integer> engagementMap(ServerLevel level, UUID dropId) {
      LinkedHashMap perLevel = dropEngagements.computeIfAbsent(level, _a0 -> AircraftClusterBomb.engagementMap$lambda$4((ServerLevel)_a0));
      if (!perLevel.containsKey(dropId) && perLevel.size() >= 256) {
         Set var10000 = perLevel.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
         UUID var6 = (UUID)CollectionsKt.firstOrNull(var10000);
         if (var6 != null) {
            UUID p0 = var6;
            int $i$a$_let_AircraftClusterBomb$engagementMap$1 = 0;
            Map var7 = (Map)perLevel.remove(p0);
         }
      }

      Object var8 = perLevel.computeIfAbsent(dropId, _a0 -> AircraftClusterBomb.engagementMap$lambda$6((UUID)_a0));
      Intrinsics.checkNotNullExpressionValue(var8, "computeIfAbsent(...)");
      return (Map<UUID, Integer>)var8;
   }

   @NotNull
   public final Vec3 skeetLeadDirection$superbwarfare(@NotNull Vec3 origin, @NotNull Vec3 targetCenter, @NotNull Vec3 targetVelocity, double skeetSpeed) {
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(targetCenter, "targetCenter");
      Intrinsics.checkNotNullParameter(targetVelocity, "targetVelocity");
      Vec3 rel = targetCenter.subtract(origin);
      double dist = rel.length();
      if (!Double.isInfinite(dist) && !Double.isNaN(dist) && !(dist <= 1.0E-4)) {
         double tgo;
         Vec3 var10000;
         label50: {
            tgo = RangesKt.coerceIn(dist / Math.max(skeetSpeed, 0.5), 0.0, 20.0);
            double aim = targetVelocity.x;
            if (!Double.isInfinite(aim) && !Double.isNaN(aim)) {
               aim = targetVelocity.y;
               if (!Double.isInfinite(aim) && !Double.isNaN(aim)) {
                  aim = targetVelocity.z;
                  if (!Double.isInfinite(aim) && !Double.isNaN(aim) && targetVelocity.lengthSqr() <= 16.0) {
                     var10000 = targetVelocity;
                     break label50;
                  }
               }
            }

            var10000 = Vec3.ZERO;
         }

         Vec3 validVel = var10000;
         Vec3 aim = targetCenter.add(validVel.scale(tgo)).subtract(origin);
         if (aim.lengthSqr() > 1.0E-6) {
            var10000 = aim.normalize();
            Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
         } else {
            var10000 = rel.normalize();
            Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
         }

         return var10000;
      } else {
         return new Vec3(0.0, -1.0, 0.0);
      }
   }

   // $VF: synthetic method
   public static Vec3 skeetLeadDirection$superbwarfare$default(AircraftClusterBomb var0, Vec3 var1, Vec3 var2, Vec3 var3, double var4, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var4 = 1.6;
      }

      return var0.skeetLeadDirection$superbwarfare(var1, var2, var3, var4);
   }

   private final boolean sensorTick(AerialBombEntity dispenser, ServerLevel level) {
      if (dispenser.tickCount % 2 != 0) {
         return true;
      } else {
         CompoundTag tag = dispenser.getPersistentData().getCompound("BvpClusterSensor");
         int remaining = tag.getInt("Shots");
         if (remaining <= 0) {
            dispenser.discard();
            return true;
         } else {
            double radius = RangesKt.coerceIn(tag.getDouble("Radius"), 2.0, 16.0);
            ResourceLocation profile = ResourceLocation.tryParse(tag.getString("Profile"));
            if (profile != null) {
               ResolvedProjectileProfile var10000 = ProjectileProfiles.resolve(profile);
               if ((var10000 != null ? var10000.getCombat() : null) != null) {
                  UUID var34 = null;
                  UUID dropId = tag.hasUUID("ClusterDropId") ? tag.getUUID("ClusterDropId") : null;
                  Map var29;
                  if (dropId != null) {
                     int $i$a$_let_AircraftClusterBomb$sensorTick$engagements$1 = 0;
                     var29 = INSTANCE.engagementMap(level, dropId);
                  } else {
                     var29 = null;
                  }

                  Map engagements = var29;
                  List candidates = level.getEntitiesOfClass(
                     VehicleEntity.class, AABB.ofSize(dispenser.position(), radius * 2, radius * 2, radius * 2), _a0 -> AircraftClusterBomb.sensorTick$lambda$9(dispenser, radius, (VehicleEntity)_a0)
                  );
                  Intrinsics.checkNotNull(candidates);
                  Iterable var30 = candidates;
                  Function1[] targetStep = new Function1[]{_a0 -> AircraftClusterBomb.sensorTick$lambda$11(engagements, ((VehicleEntity)_a0)), ((VehicleEntity)_a0) -> AircraftClusterBomb.sensorTick$lambda$12(dispenser, ((VehicleEntity)_a0))};
                  Iterable var21 = CollectionsKt.sortedWith(var30, ComparisonsKt.compareBy(targetStep));
                  int $i$f$firstOrNull = 0;
                  Iterator aircraft = var21.iterator();

                  while (true) {
                     if (aircraft.hasNext()) {
                        Object element$iv = aircraft.next();
                        VehicleEntity vehicle = (VehicleEntity)element$iv;
                        int $i$a$_firstOrNull_AircraftClusterBomb$sensorTick$target$3 = 0;
                        if (level.clip(
                                 new ClipContext(dispenser.position(), vehicle.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.NONE, (Entity)dispenser)
                              )
                              .getType()
                           != Type.MISS) {
                           continue;
                        }

                        var10000 = (ResolvedProjectileProfile)element$iv;
                        break;
                     }

                     var10000 = null;
                     break;
                  }

                  VehicleEntity var32 = (VehicleEntity)var10000;
                  if ((VehicleEntity)var10000 == null) {
                     return true;
                  }

                  VehicleEntity target = var32;
                  Sc50Entity var33 = (Sc50Entity)((EntityType)ModEntities.SC_50.get()).create((Level)level);
                  if (var33 == null) {
                     return true;
                  }

                  Sc50Entity child;
                  label76: {
                     child = var33;
                     child.setOwner(dispenser.getOwner());
                     child.setPos(dispenser.getX(), dispenser.getY(), dispenser.getZ());
                     Vec3 targetStepx = new Vec3(target.getX() - target.xo, target.getY() - target.yo, target.getZ() - target.zo);
                     double var24 = targetStepx.lengthSqr();
                     Vec3 targetVel = (1.0E-6 <= var24 ? var24 <= 16.0 : false) ? targetStepx : target.getDeltaMovement();
                     Vec3 var10002 = dispenser.position();
                     Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
                     Vec3 var10003 = target.getBoundingBox().getCenter();
                     Intrinsics.checkNotNullExpressionValue(var10003, "getCenter(...)");
                     Intrinsics.checkNotNull(targetVel);
                     child.setDeltaMovement(this.skeetLeadDirection$superbwarfare(var10002, var10003, targetVel, 1.6).scale(1.6));
                     child.setLifeValue(30);
                     CompoundTag var27 = dispenser.getPersistentData();
                     int $i$a$_takeIf_AircraftClusterBomb$sensorTick$aircraft$1 = 0;
                     CompoundTag var26 = var27.hasUUID("BvpBombAircraft") ? var27 : null;
                     if (var26 != null) {
                        UUID var28 = var26.getUUID("BvpBombAircraft");
                        if (var28 != null) {
                           var34 = var28;
                           break label76;
                        }
                     }

                     var34 = dispenser.getUUID();
                  }

                  UUID aircraftx = var34;
                  AerialBombEntity var35 = child;
                  Intrinsics.checkNotNull(aircraftx);
                  AerialBombEntity.configure$default(var35, "DUMB", aircraftx, 0.01F, 0.0, 0.0, 0.0F, 0.0F, null, null, 256, null);
                  child.getPersistentData().putBoolean("BvpClusterTypedChild", true);
                  TntEquivalents.set((Entity)child, tag.getDouble("TntKg") / RangesKt.coerceAtLeast(tag.getInt("TotalShots"), 1));
                  ProjectileProfiles.assign((Entity)child, profile);
                  if (level.addFreshEntity((Entity)child)) {
                     if (engagements != null) {
                        Integer var36 = engagements.merge(target.getUUID(), 1, (_m0, _m1) -> ((Number)_m0).intValue() + ((Number)_m1).intValue());
                     }

                     tag.putInt("Shots", remaining - 1);
                     if (remaining == 1) {
                        dispenser.discard();
                     }
                  }

                  return true;
               }
            }

            dispenser.discard();
            return true;
         }
      }
   }

   public final boolean consumeSensorImpact(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      if (!this.isSensorDispenser(bomb)) {
         return false;
      } else {
         bomb.discard();
         return true;
      }
   }

   private final void burst(AerialBombEntity bomb, Vec3 at) {
      AircraftClusterBomb var3 = this;

      Object $this$burst_u24lambda_u2416;
      try {
         $this$burst_u24lambda_u2416 = var3;
         int $i$a$_runCatching_AircraftClusterBomb$burst$1 = 0;
         new CustomExplosion.Builder((Entity)bomb).attacker(bomb.getOwner()).damage(0.0F).radius(0.0F).position(at).tntEquivalent(1.0).keepBlock().explode();
         $this$burst_u24lambda_u2416 = (AircraftClusterBomb)((Object)(Unit.INSTANCE));
      } catch (Throwable var7) {
         $this$burst_u24lambda_u2416 = (AircraftClusterBomb)((Object)(ResultKt.createFailure(var7)));
      }

      Throwable var10000 = (($this$burst_u24lambda_u2416) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$burst_u24lambda_u2416)).exception : null);
      if (var10000 != null) {
         $this$burst_u24lambda_u2416 = var10000;
         int $i$a$_onFailure_AircraftClusterBomb$burst$2 = 0;
         AircraftMunitionDebug.log((Entity)bomb, "cluster opening burst failed: " + $this$burst_u24lambda_u2416.getMessage());
      }
   }

   public final boolean release(@NotNull AerialBombEntity bomb, @NotNull Vec3 at) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      Intrinsics.checkNotNullParameter(at, "at");
      Level tag = bomb.level();
      ServerLevel var10000 = tag instanceof ServerLevel ? (ServerLevel)tag : null;
      if ((tag instanceof ServerLevel ? (ServerLevel)tag : null) == null) {
         return false;
      } else {
         ServerLevel level = var10000;
         CompoundTag data = bomb.getPersistentData();
         if (!data.contains("BvpCluster")) {
            return false;
         } else if (data.getBoolean("BvpClusterReleased")) {
            return true;
         } else {
            data.putBoolean("BvpClusterReleased", true);
            CompoundTag tagx = data.getCompound("BvpCluster");

            AircraftClusterBomb.Configuration profile;
            try {
               int var76 = tagx.getInt("Count");
               double var10001 = tagx.getDouble("Height");
               double var10002 = tagx.getDouble("Spread");
               float var10003 = tagx.getFloat("Damage");
               float var10004 = tagx.getFloat("Radius");
               int var10005 = tagx.getInt("Life");
               CharSequence aircraft = tagx.getString("Mode");
               Object var10006;
               if (StringsKt.isBlank(aircraft)) {
                  int var24 = var10005;
                  float var23 = var10004;
                  float var22 = var10003;
                  double var20 = var10002;
                  double var18 = var10001;
                  int var17 = var76;
                  int $i$a$_ifBlank_AircraftClusterBomb$release$config$1 = 0;
                  String var25 = "HE";
                  var76 = var17;
                  var10001 = var18;
                  var10002 = var20;
                  var10003 = var22;
                  var10004 = var23;
                  var10005 = var24;
                  var10006 = var25;
               } else {
                  var10006 = aircraft;
               }

               Intrinsics.checkNotNullExpressionValue(var10006, "ifBlank(...)");
               var10006 = (String)var10006;
               String var48 = tagx.getString("BombletProfile");
               String var71 = (String)var10006;
               int var69 = var10005;
               float var67 = var10004;
               float var65 = var10003;
               double var63 = var10002;
               double var61 = var10001;
               int var59 = var76;
               int $i$a$_takeIf_AircraftClusterBomb$release$config$2 = 0;
               Intrinsics.checkNotNull(var48);
               boolean var26 = !StringsKt.isBlank(var48);
               int var77 = var59;
               var10001 = var61;
               var10002 = var63;
               var10003 = var65;
               var10004 = var67;
               var10005 = var69;
               var10006 = var71;
               String var10007 = var26 ? var48 : null;
               ResourceLocation var95;
               if ((var26 ? var48 : null) != null) {
                  String var52 = var10007;
                  $i$a$_takeIf_AircraftClusterBomb$release$config$2 = 0;
                  ResourceLocation var73 = ResourceLocation.tryParse(var52);
                  var77 = var59;
                  var10001 = var61;
                  var10002 = var63;
                  var10003 = var65;
                  var10004 = var67;
                  var10005 = var69;
                  var10006 = var71;
                  var95 = var73;
               } else {
                  var95 = null;
               }

               double var10008 = tagx.getDouble("SensorRadius");
               int var10009 = tagx.getInt("SensorShots");
               String var49 = tagx.getString("SensorProjectileProfile");
               int var29 = var10009;
               double var27 = var10008;
               ResourceLocation var74 = var95;
               var71 = (String)var10006;
               var69 = var10005;
               var67 = var10004;
               var65 = var10003;
               var63 = var10002;
               var61 = var10001;
               var59 = var77;
               $i$a$_takeIf_AircraftClusterBomb$release$config$2 = 0;
               Intrinsics.checkNotNull(var49);
               boolean var30 = !StringsKt.isBlank(var49);
               int var78 = var59;
               var10001 = var61;
               var10002 = var63;
               var10003 = var65;
               var10004 = var67;
               var10005 = var69;
               var10006 = var71;
               ResourceLocation var96 = var74;
               var10008 = var27;
               var10009 = var29;
               String var10010 = var30 ? var49 : null;
               ResourceLocation var99;
               if ((var30 ? var49 : null) != null) {
                  String var53 = var10010;
                  $i$a$_takeIf_AircraftClusterBomb$release$config$2 = 0;
                  ResourceLocation var75 = ResourceLocation.tryParse(var53);
                  var78 = var59;
                  var10001 = var61;
                  var10002 = var63;
                  var10003 = var65;
                  var10004 = var67;
                  var10005 = var69;
                  var10006 = var71;
                  var96 = var74;
                  var10008 = var27;
                  var10009 = var29;
                  var99 = var75;
               } else {
                  var99 = null;
               }

               ResourceLocation var31 = var99;
               int var32 = var10009;
               double var33 = var10008;
               ResourceLocation var35 = var96;
               String var36 = (String)var10006;
               int var37 = var10005;
               float var38 = var10004;
               float var39 = var10003;
               double var40 = var10002;
               double var42 = var10001;
               int var44 = var78;
               profile = new AircraftClusterBomb.Configuration(var44, var42, var40, var39, var38, var37, var36, var35, var33, var32, var31);
            } catch (IllegalArgumentException var45) {
               bomb.discard();
               return true;
            }

            AircraftClusterBomb.Configuration config = profile;
            String var50 = profile.getMode();
            ResourceLocation profilex = Intrinsics.areEqual(var50, "HEAT")
               ? profile.getBombletProfile()
               : (Intrinsics.areEqual(var50, "SENSOR_FUZED") ? profile.getSensorProjectileProfile() : CHILD_PROFILE);
            label127:
            if (profilex != null) {
               if (!Intrinsics.areEqual(profile.getMode(), "HE")) {
                  ResolvedProjectileProfile var79 = ProjectileProfiles.resolve(profilex);
                  if ((var79 != null ? var79.getCombat() : null) == null) {
                     break label127;
                  }
               }

               UUID aircraftx = data.hasUUID("BvpBombAircraft") ? data.getUUID("BvpBombAircraft") : bomb.getUUID();
               Vec3 motion = bomb.getDeltaMovement();
               this.burst(bomb, at);
               UUID dropId = UUID.randomUUID();
               int spawned = 0;

               for (Vec3 offset : this.spread$superbwarfare(profile.getCount(), profile.getSpreadSpeed(), level.random.nextDouble() * Math.PI * 2)) {
                  Sc50Entity var80 = (Sc50Entity)((EntityType)ModEntities.SC_50.get()).create((Level)level);
                  if (var80 != null) {
                     Sc50Entity child = var80;
                     child.setOwner(bomb.getOwner());
                     child.setPos(at.x, at.y + 0.15, at.z);
                     child.setDeltaMovement(motion.add(offset));
                     child.setLifeValue(config.getLifetime());
                     boolean sensor = Intrinsics.areEqual(config.getMode(), "SENSOR_FUZED");
                     AerialBombEntity var81 = child;
                     Intrinsics.checkNotNull(aircraftx);
                     AerialBombEntity.configure$default(
                        var81,
                        "DUMB",
                        aircraftx,
                        sensor ? 0.025F : bomb.getGravityValue(),
                        1.0,
                        0.0,
                        sensor ? 0.0F : config.getDamage(),
                        sensor ? 0.0F : config.getRadius(),
                        null,
                        null,
                        256,
                        null
                     );
                     TntEquivalents.set((Entity)child, sensor ? 0.0 : tagx.getDouble("TntKg"));
                     if (sensor) {
                        CompoundTag sensorTag = new CompoundTag();
                        sensorTag.putDouble("Radius", config.getSensorRadius());
                        sensorTag.putInt("Shots", config.getSensorShots());
                        sensorTag.putInt("TotalShots", config.getSensorShots());
                        sensorTag.putString("Profile", profilex.toString());
                        sensorTag.putDouble("TntKg", tagx.getDouble("TntKg"));
                        sensorTag.putUUID("ClusterDropId", dropId);
                        child.getPersistentData().put("BvpClusterSensor", (Tag)sensorTag);
                        ProjectileProfiles.assign((Entity)child, CHILD_PROFILE);
                     } else {
                        if (Intrinsics.areEqual(config.getMode(), "HEAT")) {
                           child.getPersistentData().putBoolean("BvpClusterTypedChild", true);
                        }

                        ProjectileProfiles.assign((Entity)child, profilex);
                     }

                     if (level.addFreshEntity((Entity)child)) {
                        spawned++;
                     }
                  }
               }

               AircraftMunitionDebug.log(
                  (Entity)bomb, "cluster release mode=" + config.getMode() + " bomblets=" + spawned + " lifetime=" + config.getLifetime()
               );
               bomb.discard();
               return true;
            }

            bomb.discard();
            return true;
         }
      }
   }

   private static final ResourceLocation configure$profile(JsonObject $json, String key) {
      JsonElement var10000 = $json.get(key);
      if (var10000 != null) {
         String var4 = var10000.getAsString();
         if (var4 != null) {
            String it = var4;
            int $i$a$_let_AircraftClusterBomb$configure$profile$1 = 0;
            ResourceLocation var5 = ResourceLocation.tryParse(it);
            if (var5 == null) {
               throw new IllegalStateException(("Invalid cluster " + key).toString());
            }

            return var5;
         }
      }

      return null;
   }

   private static final LinkedHashMap engagementMap$lambda$4(ServerLevel it) {
      return new LinkedHashMap();
   }

   private static final LinkedHashMap engagementMap$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (LinkedHashMap<UUID, Map<UUID, Integer>>)$tmp0.invoke(p0);
   }

   private static final Map engagementMap$lambda$6(UUID it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new HashMap();
   }

   private static final Map engagementMap$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Map)$tmp0.invoke(p0);
   }

   private static final boolean sensorTick$lambda$9(AerialBombEntity $dispenser, double $radius, VehicleEntity target) {
      Intrinsics.checkNotNullParameter($dispenser, "$dispenser");
      if (target.isAlive() && !target.isWreck() && !AircraftProjectileDamage.isAircraft(target)) {
         Entity var10001 = $dispenser.getOwner();
         if (target != (var10001 != null ? var10001.getVehicle() : null)
            && target.getY() <= $dispenser.getY() + 1.0
            && target.position().distanceToSqr($dispenser.position()) <= $radius * $radius) {
            return true;
         }
      }

      return false;
   }

   private static final boolean sensorTick$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Comparable sensorTick$lambda$11(Map $engagements, VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      if ($engagements != null) {
         Integer var10000 = (Integer)$engagements.get(it.getUUID());
         if (var10000 != null) {
            return var10000;
         }
      }

      return 0;
   }

   private static final Comparable sensorTick$lambda$12(AerialBombEntity $dispenser, VehicleEntity it) {
      Intrinsics.checkNotNullParameter($dispenser, "$dispenser");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.position().distanceToSqr($dispenser.position());
   }

   private static final Integer sensorTick$lambda$15(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

      public static final class Configuration {
      private final int count;
      private final double releaseHeight;
      private final double spreadSpeed;
      private final float damage;
      private final float radius;
      private final int lifetime;
      @NotNull
      private final String mode;
      @Nullable
      private final ResourceLocation bombletProfile;
      private final double sensorRadius;
      private final int sensorShots;
      @Nullable
      private final ResourceLocation sensorProjectileProfile;

      public Configuration(
         int count,
         double releaseHeight,
         double spreadSpeed,
         float damage,
         float radius,
         int lifetime,
         @NotNull String mode,
         @Nullable ResourceLocation bombletProfile,
         double sensorRadius,
         int sensorShots,
         @Nullable ResourceLocation sensorProjectileProfile
      ) {
            super();
         boolean var10000;
         label226: {
            Intrinsics.checkNotNullParameter(mode, "mode");
            this.count = count;
            this.releaseHeight = releaseHeight;
            this.spreadSpeed = spreadSpeed;
            this.damage = damage;
            this.radius = radius;
            this.lifetime = lifetime;
            this.mode = mode;
            this.bombletProfile = bombletProfile;
            this.sensorRadius = sensorRadius;
            this.sensorShots = sensorShots;
            this.sensorProjectileProfile = sensorProjectileProfile;
            int var15 = this.count;
            if (1 <= var15 ? var15 < 257 : false) {
               double var17 = this.releaseHeight;
               if (!Double.isInfinite(var17) && !Double.isNaN(var17)) {
                  double var18 = this.releaseHeight;
                  if (2.0 <= var18 ? var18 <= 32.0 : false) {
                     var10000 = true;
                     break label226;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var37 = "Failed requirement.";
            throw new IllegalArgumentException(var37.toString());
         } else {
            label208: {
               double var19 = this.spreadSpeed;
               if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                  var19 = this.spreadSpeed;
                  if (0.0 <= var19 ? var19 <= 1.0 : false) {
                     var10000 = true;
                     break label208;
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               String var36 = "Failed requirement.";
               throw new IllegalArgumentException(var36.toString());
            } else {
               label196: {
                  float var21 = this.damage;
                  if (!Float.isInfinite(var21) && !Float.isNaN(var21)) {
                     var21 = this.damage;
                     if (0.0F <= var21 ? var21 <= 2000.0F : false) {
                        var21 = this.radius;
                        if (!Float.isInfinite(var21) && !Float.isNaN(var21)) {
                           var21 = this.radius;
                           if (0.1F <= var21 ? var21 <= 8.0F : false) {
                              var10000 = true;
                              break label196;
                           }
                        }
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  String var35 = "Failed requirement.";
                  throw new IllegalArgumentException(var35.toString());
               } else {
                  int var25 = this.lifetime;
                  if (20 <= var25 ? var25 >= 201 : true) {
                     String var34 = "Failed requirement.";
                     throw new IllegalArgumentException(var34.toString());
                  } else {
                     String[] var26 = new String[]{"HE", "HEAT", "SENSOR_FUZED"};
                     if (!SetsKt.setOf(var26).contains(this.mode)) {
                        String var33 = "Failed requirement.";
                        throw new IllegalArgumentException(var33.toString());
                     } else if (Intrinsics.areEqual(this.mode, "HEAT") != (this.bombletProfile != null)) {
                        String var32 = "Failed requirement.";
                        throw new IllegalArgumentException(var32.toString());
                     } else if (Intrinsics.areEqual(this.mode, "SENSOR_FUZED") != (this.sensorProjectileProfile != null)) {
                        String var31 = "Failed requirement.";
                        throw new IllegalArgumentException(var31.toString());
                     } else {
                        if (Intrinsics.areEqual(this.mode, "SENSOR_FUZED")) {
                           label164: {
                              double var27 = this.sensorRadius;
                              if (2.0 <= var27 ? var27 <= 16.0 : false) {
                                 var25 = this.sensorShots;
                                 if (1 <= var25 ? var25 < 5 : false) {
                                    var10000 = true;
                                    break label164;
                                 }
                              }

                              var10000 = false;
                           }

                           if (!var10000) {
                              String var16 = "Failed requirement.";
                              throw new IllegalArgumentException(var16.toString());
                           }
                        } else if (this.sensorRadius != 0.0 || this.sensorShots != 0) {
                           String var30 = "Failed requirement.";
                           throw new IllegalArgumentException(var30.toString());
                        }

                        if (!Intrinsics.areEqual(this.mode, "HE") && this.damage != 0.0F) {
                           String var29 = "Failed requirement.";
                           throw new IllegalArgumentException(var29.toString());
                        }
                     }
                  }
               }
            }
         }
      }

      // $VF: synthetic method
      public Configuration(
         int var1,
         double var2,
         double var4,
         float var6,
         float var7,
         int var8,
         String var9,
         ResourceLocation var10,
         double var11,
         int var13,
         ResourceLocation var14,
         int var15,
         DefaultConstructorMarker var16
      ) {
      this(var1, var2, var4, var6, var7, var8, ((var15 & 64) != 0 ? ("HE") : var9), ((var15 & 128) != 0 ? (null) : var10), ((var15 & 256) != 0 ? (0.0) : var11), ((var15 & 512) != 0 ? (0) : var13), ((var15 & 1024) != 0 ? (null) : var14));
   }

      public final int getCount() {
         return this.count;
      }

      public final double getReleaseHeight() {
         return this.releaseHeight;
      }

      public final double getSpreadSpeed() {
         return this.spreadSpeed;
      }

      public final float getDamage() {
         return this.damage;
      }

      public final float getRadius() {
         return this.radius;
      }

      public final int getLifetime() {
         return this.lifetime;
      }

      @NotNull
      public final String getMode() {
         return this.mode;
      }

      @Nullable
      public final ResourceLocation getBombletProfile() {
         return this.bombletProfile;
      }

      public final double getSensorRadius() {
         return this.sensorRadius;
      }

      public final int getSensorShots() {
         return this.sensorShots;
      }

      @Nullable
      public final ResourceLocation getSensorProjectileProfile() {
         return this.sensorProjectileProfile;
      }

      public final int component1() {
         return this.count;
      }

      public final double component2() {
         return this.releaseHeight;
      }

      public final double component3() {
         return this.spreadSpeed;
      }

      public final float component4() {
         return this.damage;
      }

      public final float component5() {
         return this.radius;
      }

      public final int component6() {
         return this.lifetime;
      }

      @NotNull
      public final String component7() {
         return this.mode;
      }

      @Nullable
      public final ResourceLocation component8() {
         return this.bombletProfile;
      }

      public final double component9() {
         return this.sensorRadius;
      }

      public final int component10() {
         return this.sensorShots;
      }

      @Nullable
      public final ResourceLocation component11() {
         return this.sensorProjectileProfile;
      }

      @NotNull
      public final AircraftClusterBomb.Configuration copy(
         int count,
         double releaseHeight,
         double spreadSpeed,
         float damage,
         float radius,
         int lifetime,
         @NotNull String mode,
         @Nullable ResourceLocation bombletProfile,
         double sensorRadius,
         int sensorShots,
         @Nullable ResourceLocation sensorProjectileProfile
      ) {
         Intrinsics.checkNotNullParameter(mode, "mode");
         return new AircraftClusterBomb.Configuration(
            count, releaseHeight, spreadSpeed, damage, radius, lifetime, mode, bombletProfile, sensorRadius, sensorShots, sensorProjectileProfile
         );
      }

      // $VF: synthetic method
      public static AircraftClusterBomb.Configuration copy$default(
         AircraftClusterBomb.Configuration var0,
         int var1,
         double var2,
         double var4,
         float var6,
         float var7,
         int var8,
         String var9,
         ResourceLocation var10,
         double var11,
         int var13,
         ResourceLocation var14,
         int var15,
         Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.count;
         }

         if ((var15 & 2) != 0) {
            var2 = var0.releaseHeight;
         }

         if ((var15 & 4) != 0) {
            var4 = var0.spreadSpeed;
         }

         if ((var15 & 8) != 0) {
            var6 = var0.damage;
         }

         if ((var15 & 16) != 0) {
            var7 = var0.radius;
         }

         if ((var15 & 32) != 0) {
            var8 = var0.lifetime;
         }

         if ((var15 & 64) != 0) {
            var9 = var0.mode;
         }

         if ((var15 & 128) != 0) {
            var10 = var0.bombletProfile;
         }

         if ((var15 & 256) != 0) {
            var11 = var0.sensorRadius;
         }

         if ((var15 & 512) != 0) {
            var13 = var0.sensorShots;
         }

         if ((var15 & 1024) != 0) {
            var14 = var0.sensorProjectileProfile;
         }

         return var0.copy(var1, var2, var4, var6, var7, var8, var9, var10, var11, var13, var14);
      }

      @NotNull
      @Override
      public String toString() {
         return "Configuration(count="
            + this.count
            + ", releaseHeight="
            + this.releaseHeight
            + ", spreadSpeed="
            + this.spreadSpeed
            + ", damage="
            + this.damage
            + ", radius="
            + this.radius
            + ", lifetime="
            + this.lifetime
            + ", mode="
            + this.mode
            + ", bombletProfile="
            + this.bombletProfile
            + ", sensorRadius="
            + this.sensorRadius
            + ", sensorShots="
            + this.sensorShots
            + ", sensorProjectileProfile="
            + this.sensorProjectileProfile
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.count);
         result = result * 31 + Double.hashCode(this.releaseHeight);
         result = result * 31 + Double.hashCode(this.spreadSpeed);
         result = result * 31 + Float.hashCode(this.damage);
         result = result * 31 + Float.hashCode(this.radius);
         result = result * 31 + Integer.hashCode(this.lifetime);
         result = result * 31 + this.mode.hashCode();
         result = result * 31 + (this.bombletProfile == null ? 0 : this.bombletProfile.hashCode());
         result = result * 31 + Double.hashCode(this.sensorRadius);
         result = result * 31 + Integer.hashCode(this.sensorShots);
         return result * 31 + (this.sensorProjectileProfile == null ? 0 : this.sensorProjectileProfile.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftClusterBomb.Configuration var2)) {
            return false;
         } else if (this.count != var2.count) {
            return false;
         } else if (Double.compare(this.releaseHeight, var2.releaseHeight) != 0) {
            return false;
         } else if (Double.compare(this.spreadSpeed, var2.spreadSpeed) != 0) {
            return false;
         } else if (Float.compare(this.damage, var2.damage) != 0) {
            return false;
         } else if (Float.compare(this.radius, var2.radius) != 0) {
            return false;
         } else if (this.lifetime != var2.lifetime) {
            return false;
         } else if (!Intrinsics.areEqual(this.mode, var2.mode)) {
            return false;
         } else if (!Intrinsics.areEqual(this.bombletProfile, var2.bombletProfile)) {
            return false;
         } else if (Double.compare(this.sensorRadius, var2.sensorRadius) != 0) {
            return false;
         } else {
            return this.sensorShots != var2.sensorShots ? false : Intrinsics.areEqual(this.sensorProjectileProfile, var2.sensorProjectileProfile);
         }
      }
   }
}
