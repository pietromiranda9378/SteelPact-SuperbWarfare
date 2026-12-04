package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.GuidedManeuverPolicy;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketMotor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStorePerformance {
   @NotNull
   public static final AircraftStorePerformance INSTANCE = new AircraftStorePerformance();
   public static final double TICKS_PER_SECOND = 20.0;
   @NotNull
   public static final String UNGUIDED = "Unguided";
   @NotNull
   public static final String UNPOWERED = "Unpowered";
   @NotNull
   public static final String FREE_FALL = "Free fall";
   @NotNull
   public static final String NO_CHARGE = "None";
   @NotNull
   public static final String FFA_DEFAULT = "Ballistics mod default";
   @NotNull
   public static final String NOT_AUTHORED = "Not authored";

   private AircraftStorePerformance() {
   }

   @Nullable
   public final AircraftStorePerformance.Stats of(@NotNull JsonObject store, @NotNull AircraftStorePerformance.Sources sources) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(sources, "sources");
      JsonElement var10000 = store.get("Category");
      if (var10000 != null) {
         JsonElement var6 = var10000;
         int $i$a$_takeIf_AircraftStorePerformance$of$category$1 = 0;
         var10000 = var6.isJsonPrimitive() ? var6 : null;
         if (var10000 != null) {
            String var11 = var10000.getAsString();
            if (var11 != null) {
               String category = var11;
               JsonObject flight = store.getAsJsonObject("Flight");
               String[] var5 = new String[]{"VISUAL_ONLY", "TARGETING_POD", "ECM_POD", "MISSILE_LAUNCHER", "GUN_TURRET"};
               AircraftStorePerformance.Stats var12;
               if (SetsKt.setOf(var5).contains(category)) {
                  var12 = null;
               } else if (Intrinsics.areEqual(category, "BOMB")) {
                  var12 = this.bomb(store);
               } else if (store.has("Guidance") && this.motor(store) != null) {
                  JsonObject var10002 = this.motor(store);
                  if (var10002 == null) {
                     String var9 = "Required value was null.";
                     throw new IllegalArgumentException(var9.toString());
                  }

                  var12 = this.motorStats(store, var10002, flight);
               } else {
                  var12 = flight != null
                     ? new AircraftStorePerformance.Stats(
                        this.positive(flight, "TurnDegreesPerSecond"),
                        this.charge(ExternalMunitionBlasts.storeCharge(store)),
                        this.positive(flight, "AccelerationPerTick"),
                        this.positive(flight, "MaxSpeed"),
                        null,
                        null,
                        null,
                        112,
                        null
                     )
                     : (
                        store.has("Guidance")
                           ? new AircraftStorePerformance.Stats(
                              AircraftStorePerformance.Figure.Companion.none("Ballistics mod default"),
                              this.charge(ExternalMunitionBlasts.storeCharge(store)),
                              AircraftStorePerformance.Figure.Companion.none("Ballistics mod default"),
                              AircraftStorePerformance.Figure.Companion.none("Ballistics mod default"),
                              null,
                              null,
                              null,
                              112,
                              null
                           )
                           : (Intrinsics.areEqual(category, "AIR_TO_AIR") ? null : this.launched(store, category, sources))
                     );
               }

               return var12;
            }
         }
      }

      return null;
   }

   private final JsonObject motor(JsonObject store) {
      JsonObject var10000 = store.getAsJsonObject("MotorSummary");
      if (var10000 == null) {
         MissileMotorTable.Entry var5 = MissileMotorTable.INSTANCE.resolve(store);
         if (var5 != null) {
            MissileMotorTable.Entry var2 = var5;
            int $i$a$_takeIf_AircraftStorePerformance$motor$1 = 0;
            var10000 = store.getAsJsonObject("Flight");
            MissileMotorTable.Entry var7 = (var10000 != null ? !var10000.has("PhysicalMotor") : true) ? var2 : null;
            if (var7 != null) {
               return var7.summary();
            }
         }

         var10000 = null;
      }

      return var10000;
   }

   private final AircraftStorePerformance.Stats motorStats(JsonObject store, JsonObject motor, JsonObject flight) {
      double corner;
      double mach;
      double var25;
      label91: {
         corner = motor.get("T").getAsDouble();
         mach = motor.get("M").getAsDouble();
         JsonElement var10000 = motor.get("S");
         if (var10000 != null) {
            JsonElement var12 = var10000;
            int $i$a$_takeIf_AircraftStorePerformance$motorStats$speedScale$1 = 0;
            JsonElement var23 = var12.isJsonPrimitive() && var12.getAsJsonPrimitive().isNumber() ? var12 : null;
            if (var23 != null) {
               Double it = var23.getAsDouble();
               double itx = it.doubleValue();
               int $i$a$_takeIf_AircraftStorePerformance$motorStats$speedScale$2 = 0;
               Double var24 = !Double.isInfinite(itx) && !Double.isNaN(itx) && itx >= 1.0 ? it : null;
               if (var24 != null) {
                  var25 = var24;
                  break label91;
               }
            }
         }

         var25 = 1.0;
      }

      double speedScale;
      label68: {
         speedScale = var25;
         if (flight != null) {
            JsonElement var26 = flight.get("EnforceTurnDegreesCap");
            if (var26 != null) {
               JsonElement it = var26;
               int $i$a$_takeIf_AircraftStorePerformance$motorStats$enforceCap$1 = 0;
               JsonElement var27 = it.isJsonPrimitive() && it.getAsJsonPrimitive().isBoolean() ? it : null;
               if (var27 != null) {
                  var28 = var27.getAsBoolean();
                  break label68;
               }
            }
         }

         var28 = false;
      }

      boolean enforceCap = var28;
      label56:
      if (enforceCap) {
         if (flight != null) {
            int $i$a$_let_AircraftStorePerformance$motorStats$turnRate$1 = 0;
            Double var29 = INSTANCE.number(flight, "TurnDegreesPerSecond");
            if (var29 != null) {
               var25 = RangesKt.coerceAtMost(var29, corner);
               break label56;
            }
         }

         var25 = corner;
      } else {
         var25 = corner;
      }

      double turnRate = var25;
      return new AircraftStorePerformance.Stats(
         AircraftStorePerformance.Figure.Companion.of(turnRate),
         this.charge(ExternalMunitionBlasts.storeCharge(store)),
         AircraftStorePerformance.Figure.Companion.of(motor.get("A").getAsDouble() * speedScale),
         AircraftStorePerformance.Figure.Companion.of(mach * 400.0 * speedScale / 3.6 / 20.0),
         motor.get("G").getAsDouble(),
         motor.get("B").getAsDouble(),
         mach
      );
   }

   public final double burnAcceleration(@NotNull AircraftStorePerformance.PropulsionFigures propulsion) {
      Intrinsics.checkNotNullParameter(propulsion, "propulsion");
      Double var10000 = propulsion.getAverageAccelerationBlocksPerTickSquared();
      return var10000 != null
         ? var10000
         : RangesKt.coerceAtLeast(propulsion.getMaxSpeedBlocksPerTick() - propulsion.getLaunchSpeedBlocksPerTick(), 0.0)
            / RangesKt.coerceAtLeast(propulsion.getThrustDurationTicks(), 1);
   }

   private final AircraftStorePerformance.Stats bomb(JsonObject store) {
      JsonObject var10000 = store.getAsJsonObject("Bomb");
      if (var10000 == null) {
         return null;
      } else {
         JsonObject bomb = var10000;
         Double var8 = this.number(bomb, "TurnDegreesPerTick");
         double turnPerTick = var8 != null ? var8 : 0.0;
         JsonObject cluster = bomb.getAsJsonObject("Cluster");
         double var11;
         if (cluster != null) {
            Double var9 = this.number(cluster, "BombletTntEquivalentKg");
            double var10 = TntEquivalents.sanitize(var9 != null ? var9 : 0.0);
            Double var10001 = this.number(cluster, "Count");
            var11 = var10 * (var10001 != null ? var10001 : 0.0);
         } else {
            Double var12 = this.number(bomb, "TntEquivalentKg");
            var11 = TntEquivalents.sanitize(var12 != null ? var12 : 0.0);
         }

         double kg = var11;
         return new AircraftStorePerformance.Stats(
            turnPerTick > 0.0 ? AircraftStorePerformance.Figure.Companion.of(turnPerTick * 20.0) : AircraftStorePerformance.Figure.Companion.none("Unguided"),
            this.charge(kg),
            AircraftStorePerformance.Figure.Companion.none("Unpowered"),
            AircraftStorePerformance.Figure.Companion.none("Free fall"),
            null,
            null,
            null,
            112,
            null
         );
      }
   }

   private final AircraftStorePerformance.Stats launched(JsonObject store, String category, AircraftStorePerformance.Sources sources) {
      String[] profileId = new String[]{"GUN_POD", "ROCKET_POD"};
      String var10000 = SetsKt.setOf(profileId).contains(category) ? this.text(store, "GunProfile") : null;
      if (var10000 == null) {
         var10000 = this.text(store, "LaunchGunProfile");
      }

      String gunId = var10000;
      AircraftStorePerformance.GunFigures var60;
      if (gunId != null) {
         int $i$a$_let_AircraftStorePerformance$launched$gun$1 = 0;
         var60 = sources.gun(gunId);
      } else {
         var60 = null;
      }

      AircraftStorePerformance.GunFigures gun = var60;
      var10000 = this.text(store, "ProjectileProfile");
      if (var10000 == null) {
         var10000 = gun != null ? gun.getProjectileProfile() : null;
      }

      String profileIdx = var10000;
      AircraftStorePerformance.PropulsionFigures var62;
      if (profileIdx != null) {
         int $i$a$_let_AircraftStorePerformance$launched$propulsion$1 = 0;
         var62 = sources.propulsion(profileIdx);
      } else {
         var62 = null;
      }

      AircraftStorePerformance.PropulsionFigures propulsion;
      label121: {
         propulsion = var62;
         if (gun != null) {
            Double it = gun.getTntEquivalentKg();
            double itx = it.doubleValue();
            int $i$a$_takeIf_AircraftStorePerformance$launched$kg$1 = 0;
            Double var63 = itx > 0.0 ? it : null;
            if ((itx > 0.0 ? it : null) != null) {
               var65 = var63;
               break label121;
            }
         }

         Double var64 = this.number(store, "TntEquivalentKg");
         var65 = var64 != null ? var64 : 0.0;
      }

      double kg = var65;
      String[] missing = new String[]{"LASER_GUIDED", "COMMAND_GUIDED"};
      boolean guided = SetsKt.setOf(missing).contains(category);
      if (propulsion != null) {
         AircraftStorePerformance.Figure var67 = guided
            ? AircraftStorePerformance.Figure.Companion.of(propulsion.getMaxTurnRateDegreesPerSecond())
            : AircraftStorePerformance.Figure.Companion.none("Unguided");
         AircraftStorePerformance.Figure var69 = this.charge(TntEquivalents.sanitize(kg));
         AircraftStorePerformance.Figure var71 = AircraftStorePerformance.Figure.Companion.of(this.burnAcceleration(propulsion));
         AircraftStorePerformance.Figure var74 = AircraftStorePerformance.Figure.Companion.of(propulsion.getMaxSpeedBlocksPerTick());
         Double var10004 = guided ? propulsion.getMaxLoadFactorG() : null;
         Integer var12 = propulsion.getThrustDurationTicks();
         int var47 = var12.intValue();
         Double var25 = var10004;
         AircraftStorePerformance.Figure var58 = var74;
         AircraftStorePerformance.Figure var56 = var71;
         AircraftStorePerformance.Figure var55 = var69;
         AircraftStorePerformance.Figure var54 = var67;
         int $i$a$_takeIf_AircraftStorePerformance$launched$1 = 0;
         Boolean var26 = var47 > 0;
         AircraftStorePerformance.Figure var68 = var54;
         var69 = var55;
         var71 = var56;
         var74 = var58;
         var10004 = var25;
         Integer var10005 = var26 ? var12 : null;
         Double var77;
         if (var10005 != null) {
            var47 = var10005.intValue();
            $i$a$_takeIf_AircraftStorePerformance$launched$1 = 0;
            Double var59 = var47 / 20.0;
            var68 = var54;
            var69 = var55;
            var71 = var56;
            var74 = var58;
            var10004 = var25;
            var77 = var59;
         } else {
            var77 = null;
         }

         Double var27 = guided ? propulsion.getMaxSpeedBlocksPerTick() * 20.0 * 3.6 / 400.0 : null;
         Double var28 = var77;
         Double var29 = var10004;
         AircraftStorePerformance.Figure var30 = var74;
         AircraftStorePerformance.Figure var31 = var71;
         AircraftStorePerformance.Figure var32 = var69;
         AircraftStorePerformance.Figure var33 = var68;
         return new AircraftStorePerformance.Stats(var33, var32, var31, var30, var29, var28, var27);
      } else {
         AircraftStorePerformance.Figure var73;
         AircraftStorePerformance.Figure var10001;
         AircraftStorePerformance.Figure var10002;
         label112: {
            String missingx = gun == null ? "Not authored" : "Unpowered";
            var66 = guided ? AircraftStorePerformance.Figure.Companion.none("Not authored") : AircraftStorePerformance.Figure.Companion.none("Unguided");
            var10001 = this.charge(TntEquivalents.sanitize(kg));
            var10002 = AircraftStorePerformance.Figure.Companion.none(missingx);
            if (gun != null) {
               Double var15 = gun.getVelocityBlocksPerTick();
               double var51 = var15.doubleValue();
               AircraftStorePerformance.Figure var23 = var10002;
               AircraftStorePerformance.Figure var22 = var10001;
               AircraftStorePerformance.Figure var21 = var66;
               int $i$a$_takeIf_AircraftStorePerformance$launched$3 = 0;
               boolean var24 = !Double.isInfinite(var51) && !Double.isNaN(var51) && var51 > 0.0;
               var66 = var21;
               var10001 = var22;
               var10002 = var23;
               Double var10003 = var24 ? var15 : null;
               if ((var24 ? var15 : null) != null) {
                  Double var52 = var10003;
                  AircraftStorePerformance.Figure.Companion var17 = AircraftStorePerformance.Figure.Companion;
                  double var53 = var52.doubleValue();
                  int $i$a$_let_AircraftStorePerformance$launched$4 = 0;
                  AircraftStorePerformance.Figure var57 = var17.of(var53);
                  var66 = var21;
                  var10001 = var22;
                  var10002 = var23;
                  var73 = var57;
                  if (var57 != null) {
                     break label112;
                  }
               }
            }

            var73 = AircraftStorePerformance.Figure.Companion.none("Not authored");
         }

         Object var34 = null;
         byte var35 = 112;
         Object var36 = null;
         Object var37 = null;
         Object var38 = null;
         AircraftStorePerformance.Figure var39 = var73;
         AircraftStorePerformance.Figure var40 = var10002;
         AircraftStorePerformance.Figure var41 = var10001;
         AircraftStorePerformance.Figure var42 = var66;
         return new AircraftStorePerformance.Stats(
            var42, var41, var40, var39, (Double)var38, (Double)var37, (Double)var36, var35, (DefaultConstructorMarker)var34
         );
      }
   }

   private final AircraftStorePerformance.Figure charge(double kg) {
      return kg > 0.0 ? AircraftStorePerformance.Figure.Companion.of(kg) : AircraftStorePerformance.Figure.Companion.none("None");
   }

   private final AircraftStorePerformance.Figure positive(JsonObject json, String key) {
      Double var10000 = this.number(json, key);
      if (var10000 != null) {
         Double var3 = var10000;
         double it = var3.doubleValue();
         int $i$a$_takeIf_AircraftStorePerformance$positive$1 = 0;
         var10000 = it > 0.0 ? var3 : null;
         if ((it > 0.0 ? var3 : null) != null) {
            Double var9 = var10000;
            AircraftStorePerformance.Figure.Companion var5 = AircraftStorePerformance.Figure.Companion;
            double p0 = var9.doubleValue();
            int $i$a$_let_AircraftStorePerformance$positive$2 = 0;
            AircraftStorePerformance.Figure var12 = var5.of(p0);
            if (var12 != null) {
               return var12;
            }
         }
      }

      return AircraftStorePerformance.Figure.Companion.none("Not authored");
   }

   private final Double number(JsonObject json, String key) {
      JsonElement var3 = json.get(key);
      if (var3 != null) {
         int $i$a$_takeIf_AircraftStorePerformance$number$1 = 0;
         JsonElement var4 = var3.isJsonPrimitive() && var3.getAsJsonPrimitive().isNumber() ? var3 : null;
         if (var4 != null) {
            Double var13 = var4.getAsDouble();
            double it = var13.doubleValue();
            int $i$a$_takeIf_AircraftStorePerformance$number$2 = 0;
            return !Double.isInfinite(it) && !Double.isNaN(it) ? var13 : null;
         }
      }

      return null;
   }

   private final String text(JsonObject json, String key) {
      JsonElement var3 = json.get(key);
      if (var3 != null) {
         int $i$a$_takeIf_AircraftStorePerformance$text$1 = 0;
         JsonElement var4 = var3.isJsonPrimitive() && var3.getAsJsonPrimitive().isString() ? var3 : null;
         if (var4 != null) {
            return var4.getAsString();
         }
      }

      return null;
   }

      public static final class Figure {
      @NotNull
      public static final AircraftStorePerformance.Figure.Companion Companion = new AircraftStorePerformance.Figure.Companion(null);
      @Nullable
      private final Double value;
      @Nullable
      private final String reason;

      public Figure(@Nullable Double value, @Nullable String reason) {
         this.value = value;
         this.reason = reason;
      }

      @Nullable
      public final Double getValue() {
         return this.value;
      }

      @Nullable
      public final String getReason() {
         return this.reason;
      }

      @Nullable
      public final Double component1() {
         return this.value;
      }

      @Nullable
      public final String component2() {
         return this.reason;
      }

      @NotNull
      public final AircraftStorePerformance.Figure copy(@Nullable Double value, @Nullable String reason) {
         return new AircraftStorePerformance.Figure(value, reason);
      }

      // $VF: synthetic method
      public static AircraftStorePerformance.Figure copy$default(AircraftStorePerformance.Figure var0, Double var1, String var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.value;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.reason;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Figure(value=" + this.value + ", reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         int result = this.value == null ? 0 : this.value.hashCode();
         return result * 31 + (this.reason == null ? 0 : this.reason.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStorePerformance.Figure var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.value, var2.value) ? false : Intrinsics.areEqual(this.reason, var2.reason);
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final AircraftStorePerformance.Figure of(double value) {
            return new AircraftStorePerformance.Figure(value, null);
         }

         @NotNull
         public final AircraftStorePerformance.Figure none(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftStorePerformance.Figure(null, reason);
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class GunFigures {
      private final double velocityBlocksPerTick;
      private final double tntEquivalentKg;
      @Nullable
      private final String projectileProfile;

      public GunFigures(double velocityBlocksPerTick, double tntEquivalentKg, @Nullable String projectileProfile) {
         this.velocityBlocksPerTick = velocityBlocksPerTick;
         this.tntEquivalentKg = tntEquivalentKg;
         this.projectileProfile = projectileProfile;
      }

      public final double getVelocityBlocksPerTick() {
         return this.velocityBlocksPerTick;
      }

      public final double getTntEquivalentKg() {
         return this.tntEquivalentKg;
      }

      @Nullable
      public final String getProjectileProfile() {
         return this.projectileProfile;
      }

      public final double component1() {
         return this.velocityBlocksPerTick;
      }

      public final double component2() {
         return this.tntEquivalentKg;
      }

      @Nullable
      public final String component3() {
         return this.projectileProfile;
      }

      @NotNull
      public final AircraftStorePerformance.GunFigures copy(double velocityBlocksPerTick, double tntEquivalentKg, @Nullable String projectileProfile) {
         return new AircraftStorePerformance.GunFigures(velocityBlocksPerTick, tntEquivalentKg, projectileProfile);
      }

      // $VF: synthetic method
      public static AircraftStorePerformance.GunFigures copy$default(
         AircraftStorePerformance.GunFigures var0, double var1, double var3, String var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.velocityBlocksPerTick;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.tntEquivalentKg;
         }

         if ((var6 & 4) != 0) {
            var5 = var0.projectileProfile;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "GunFigures(velocityBlocksPerTick="
            + this.velocityBlocksPerTick
            + ", tntEquivalentKg="
            + this.tntEquivalentKg
            + ", projectileProfile="
            + this.projectileProfile
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.velocityBlocksPerTick);
         result = result * 31 + Double.hashCode(this.tntEquivalentKg);
         return result * 31 + (this.projectileProfile == null ? 0 : this.projectileProfile.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStorePerformance.GunFigures var2)) {
            return false;
         } else if (Double.compare(this.velocityBlocksPerTick, var2.velocityBlocksPerTick) != 0) {
            return false;
         } else {
            return Double.compare(this.tntEquivalentKg, var2.tntEquivalentKg) != 0
               ? false
               : Intrinsics.areEqual(this.projectileProfile, var2.projectileProfile);
         }
      }
   }

         public static final class LoadedProfiles implements AircraftStorePerformance.Sources {
      @NotNull
      public static final AircraftStorePerformance.LoadedProfiles INSTANCE = new AircraftStorePerformance.LoadedProfiles();

      private LoadedProfiles() {
      }

      @Nullable
      @Override
      public AircraftStorePerformance.GunFigures gun(@NotNull String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         DefaultGunData var10000 = CustomData.GUN_DATA.get(id);
         AircraftStorePerformance.GunFigures var4;
         if (var10000 != null) {
            DefaultGunData it = var10000;
            int $i$a$_let_AircraftStorePerformance$LoadedProfiles$gun$1 = 0;
            double var10002 = it.velocity;
            ResourceLocation var10004 = ProjectileFactoryKt.resolvedProfileId(it.projectile.value);
            var4 = new AircraftStorePerformance.GunFigures(var10002, it.getTntEquivalentKg(), var10004 != null ? var10004.toString() : null);
         } else {
            var4 = null;
         }

         return var4;
      }

      @Nullable
      @Override
      public AircraftStorePerformance.PropulsionFigures propulsion(@NotNull String profileId) {
         Intrinsics.checkNotNullParameter(profileId, "profileId");
         ResolvedProjectileProfile var10000 = ProjectileProfiles.resolve(ResourceLocation.tryParse(profileId));
         if (var10000 == null) {
            return null;
         } else {
            ResolvedProjectileProfile profile = var10000;
            AircraftStorePerformance.LoadedProfiles motor = this;

            AircraftStorePerformance.LoadedProfiles $this$propulsion_u24lambda_u241;
            try {
               $this$propulsion_u24lambda_u241 = motor;
               int $i$a$_runCatching_AircraftStorePerformance$LoadedProfiles$propulsion$tv$1 = 0;
               $this$propulsion_u24lambda_u241 = (AircraftStorePerformance.LoadedProfiles)Result.constructor-impl(
                  TvPhysicalRocketFlight.Companion.fromProfile(profile)
               );
            } catch (Throwable var22) {
               $this$propulsion_u24lambda_u241 = (AircraftStorePerformance.LoadedProfiles)Result.constructor-impl(ResultKt.createFailure(var22));
            }

            TvPhysicalRocketFlight.Configuration tv = (TvPhysicalRocketFlight.Configuration)(
               Result.isFailure-impl($this$propulsion_u24lambda_u241) ? null : $this$propulsion_u24lambda_u241
            );
            if (tv != null) {
               PhysicalRocketMotor motorx = tv.getGuided().getFlight().getMotor();
               return new AircraftStorePerformance.PropulsionFigures(
                  0.0,
                  tv.getGuided().getFlight().getMaximumSpeedMetresPerSecond() / 20.0 * 0.3265188842196688,
                  (int)Math.ceil(motorx.getBurnDurationSeconds() * 20.0),
                  tv.getGuided().getTurnDegreesPerSecond(),
                  motorx.deltaVelocityMetresPerSecond(0.0, motorx.getBurnDurationSeconds()) / motorx.getBurnDurationSeconds() / 400.0 * 0.3265188842196688,
                  tv.getGuided().getManeuver().getMaxLoadFactorG()
               );
            } else {
               GuidedPropulsionProfile var24 = profile.getGuidedPropulsion();
               if (var24 != null) {
                  int $i$a$_takeIf_AircraftStorePerformance$LoadedProfiles$propulsion$1 = 0;
                  $this$propulsion_u24lambda_u241 = var24.isValid() ? var24 : null;
                  if ($this$propulsion_u24lambda_u241 != null) {
                     $i$a$_takeIf_AircraftStorePerformance$LoadedProfiles$propulsion$1 = 0;
                     double var10002 = $this$propulsion_u24lambda_u241.launchSpeed();
                     double var10003 = $this$propulsion_u24lambda_u241.getMaxSpeed();
                     int var10004 = $this$propulsion_u24lambda_u241.getThrustDurationTicks();
                     double var10005 = $this$propulsion_u24lambda_u241.getMaxTurnRateDegreesPerSecond();
                     GuidedManeuverPolicy var10007 = GuidedManeuverPolicy.Companion.from(profile);
                     return new AircraftStorePerformance.PropulsionFigures(
                        var10002, var10003, var10004, var10005, null, var10007 != null ? var10007.getMaxLoadFactorG() : null, 16, null
                     );
                  }
               }

               RocketMotorFlight.Motor var25 = RocketMotorFlight.Companion.motorOf(profile);
               if (var25 != null) {
                  int $i$a$_let_AircraftStorePerformance$LoadedProfiles$propulsion$3 = 0;
                  double exitSpeed = var25.getExitSpeedMetresPerSecond() * 0.32652 / 20.0;
                  int burnTicks = RangesKt.coerceAtLeast(var25.getBurnTicks(), 1);
                  RocketMotorFlight sim = new RocketMotorFlight(var25, 0.0, 0.0, new Vec3(0.0, 0.0, 1.0));
                  Vec3 v = new Vec3(0.0, 0.0, exitSpeed);
                  double peak = exitSpeed;
                  int tick = 1;
                  if (tick <= burnTicks) {
                     while (true) {
                        Vec3 stepped = sim.step(tick, v);
                        Vec3 levelStep = new Vec3(stepped.x, stepped.y + 0.008005168395, stepped.z);
                        double speed = levelStep.length();
                        if (speed > peak) {
                           peak = speed;
                        }

                        v = new Vec3(0.0, 0.0, speed);
                        if (tick == burnTicks) {
                           break;
                        }

                        tick++;
                     }
                  }

                  double avgAccel = RangesKt.coerceAtLeast(peak - exitSpeed, 0.0) / burnTicks;
                  return new AircraftStorePerformance.PropulsionFigures(exitSpeed, peak, burnTicks, 0.0, avgAccel, null, 32, null);
               } else {
                  AircraftStorePerformance.LoadedProfiles var30 = this;

                  AircraftStorePerformance.LoadedProfiles $this$propulsion_u24lambda_u245;
                  try {
                     label74: {
                        $this$propulsion_u24lambda_u245 = var30;
                        int $i$a$_runCatching_AircraftStorePerformance$LoadedProfiles$propulsion$4 = 0;
                        JsonElement var42 = profile.extension(PhysicalRocketFlight.ID);
                        if (var42 != null) {
                           JsonObject var43 = var42.getAsJsonObject();
                           if (var43 != null) {
                              JsonObject var35 = var43;
                              PhysicalRocketFlight.Companion peak = PhysicalRocketFlight.Companion;
                              int $i$a$_let_AircraftStorePerformance$LoadedProfiles$propulsion$4$1 = 0;
                              var44 = peak.parseConfiguration(var35);
                              break label74;
                           }
                        }

                        var44 = null;
                     }

                     $this$propulsion_u24lambda_u245 = (AircraftStorePerformance.LoadedProfiles)Result.constructor-impl(var44);
                  } catch (Throwable var23) {
                     $this$propulsion_u24lambda_u245 = (AircraftStorePerformance.LoadedProfiles)Result.constructor-impl(ResultKt.createFailure(var23));
                  }

                  PhysicalRocketFlight.Configuration var26 = (PhysicalRocketFlight.Configuration)(
                     Result.isFailure-impl($this$propulsion_u24lambda_u245) ? null : $this$propulsion_u24lambda_u245
                  );
                  if (var26 != null) {
                     int $i$a$_let_AircraftStorePerformance$LoadedProfiles$propulsion$5 = 0;
                     int burnTicks = RangesKt.coerceAtLeast((int)Math.ceil(var26.getMotor().getBurnDurationSeconds() * 20.0), 1);
                     double peak = var26.getMaximumSpeedMetresPerSecond() / 20.0;
                     double avgAccel = var26.getMotor().deltaVelocityMetresPerSecond(0.0, var26.getMotor().getBurnDurationSeconds())
                        / var26.getMotor().getBurnDurationSeconds()
                        / 400.0;
                     return new AircraftStorePerformance.PropulsionFigures(0.0, peak, burnTicks, 0.0, avgAccel, null, 32, null);
                  } else {
                     return null;
                  }
               }
            }
         }
      }
   }

      public static final class PropulsionFigures {
      private final double launchSpeedBlocksPerTick;
      private final double maxSpeedBlocksPerTick;
      private final int thrustDurationTicks;
      private final double maxTurnRateDegreesPerSecond;
      @Nullable
      private final Double averageAccelerationBlocksPerTickSquared;
      @Nullable
      private final Double maxLoadFactorG;

      public PropulsionFigures(
         double launchSpeedBlocksPerTick,
         double maxSpeedBlocksPerTick,
         int thrustDurationTicks,
         double maxTurnRateDegreesPerSecond,
         @Nullable Double averageAccelerationBlocksPerTickSquared,
         @Nullable Double maxLoadFactorG
      ) {
         this.launchSpeedBlocksPerTick = launchSpeedBlocksPerTick;
         this.maxSpeedBlocksPerTick = maxSpeedBlocksPerTick;
         this.thrustDurationTicks = thrustDurationTicks;
         this.maxTurnRateDegreesPerSecond = maxTurnRateDegreesPerSecond;
         this.averageAccelerationBlocksPerTickSquared = averageAccelerationBlocksPerTickSquared;
         this.maxLoadFactorG = maxLoadFactorG;
      }

      // $VF: synthetic method
      public PropulsionFigures(double var1, double var3, int var5, double var6, Double var8, Double var9, int var10, DefaultConstructorMarker var11) {
         if ((var10 & 16) != 0) {
            var8 = null;
         }

         if ((var10 & 32) != 0) {
            var9 = null;
         }

         this(var1, var3, var5, var6, var8, var9);
      }

      public final double getLaunchSpeedBlocksPerTick() {
         return this.launchSpeedBlocksPerTick;
      }

      public final double getMaxSpeedBlocksPerTick() {
         return this.maxSpeedBlocksPerTick;
      }

      public final int getThrustDurationTicks() {
         return this.thrustDurationTicks;
      }

      public final double getMaxTurnRateDegreesPerSecond() {
         return this.maxTurnRateDegreesPerSecond;
      }

      @Nullable
      public final Double getAverageAccelerationBlocksPerTickSquared() {
         return this.averageAccelerationBlocksPerTickSquared;
      }

      @Nullable
      public final Double getMaxLoadFactorG() {
         return this.maxLoadFactorG;
      }

      public final double component1() {
         return this.launchSpeedBlocksPerTick;
      }

      public final double component2() {
         return this.maxSpeedBlocksPerTick;
      }

      public final int component3() {
         return this.thrustDurationTicks;
      }

      public final double component4() {
         return this.maxTurnRateDegreesPerSecond;
      }

      @Nullable
      public final Double component5() {
         return this.averageAccelerationBlocksPerTickSquared;
      }

      @Nullable
      public final Double component6() {
         return this.maxLoadFactorG;
      }

      @NotNull
      public final AircraftStorePerformance.PropulsionFigures copy(
         double launchSpeedBlocksPerTick,
         double maxSpeedBlocksPerTick,
         int thrustDurationTicks,
         double maxTurnRateDegreesPerSecond,
         @Nullable Double averageAccelerationBlocksPerTickSquared,
         @Nullable Double maxLoadFactorG
      ) {
         return new AircraftStorePerformance.PropulsionFigures(
            launchSpeedBlocksPerTick,
            maxSpeedBlocksPerTick,
            thrustDurationTicks,
            maxTurnRateDegreesPerSecond,
            averageAccelerationBlocksPerTickSquared,
            maxLoadFactorG
         );
      }

      // $VF: synthetic method
      public static AircraftStorePerformance.PropulsionFigures copy$default(
         AircraftStorePerformance.PropulsionFigures var0, double var1, double var3, int var5, double var6, Double var8, Double var9, int var10, Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.launchSpeedBlocksPerTick;
         }

         if ((var10 & 2) != 0) {
            var3 = var0.maxSpeedBlocksPerTick;
         }

         if ((var10 & 4) != 0) {
            var5 = var0.thrustDurationTicks;
         }

         if ((var10 & 8) != 0) {
            var6 = var0.maxTurnRateDegreesPerSecond;
         }

         if ((var10 & 16) != 0) {
            var8 = var0.averageAccelerationBlocksPerTickSquared;
         }

         if ((var10 & 32) != 0) {
            var9 = var0.maxLoadFactorG;
         }

         return var0.copy(var1, var3, var5, var6, var8, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "PropulsionFigures(launchSpeedBlocksPerTick="
            + this.launchSpeedBlocksPerTick
            + ", maxSpeedBlocksPerTick="
            + this.maxSpeedBlocksPerTick
            + ", thrustDurationTicks="
            + this.thrustDurationTicks
            + ", maxTurnRateDegreesPerSecond="
            + this.maxTurnRateDegreesPerSecond
            + ", averageAccelerationBlocksPerTickSquared="
            + this.averageAccelerationBlocksPerTickSquared
            + ", maxLoadFactorG="
            + this.maxLoadFactorG
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.launchSpeedBlocksPerTick);
         result = result * 31 + Double.hashCode(this.maxSpeedBlocksPerTick);
         result = result * 31 + Integer.hashCode(this.thrustDurationTicks);
         result = result * 31 + Double.hashCode(this.maxTurnRateDegreesPerSecond);
         result = result * 31 + (this.averageAccelerationBlocksPerTickSquared == null ? 0 : this.averageAccelerationBlocksPerTickSquared.hashCode());
         return result * 31 + (this.maxLoadFactorG == null ? 0 : this.maxLoadFactorG.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStorePerformance.PropulsionFigures var2)) {
            return false;
         } else if (Double.compare(this.launchSpeedBlocksPerTick, var2.launchSpeedBlocksPerTick) != 0) {
            return false;
         } else if (Double.compare(this.maxSpeedBlocksPerTick, var2.maxSpeedBlocksPerTick) != 0) {
            return false;
         } else if (this.thrustDurationTicks != var2.thrustDurationTicks) {
            return false;
         } else if (Double.compare(this.maxTurnRateDegreesPerSecond, var2.maxTurnRateDegreesPerSecond) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.averageAccelerationBlocksPerTickSquared, var2.averageAccelerationBlocksPerTickSquared)
               ? false
               : Intrinsics.areEqual(this.maxLoadFactorG, var2.maxLoadFactorG);
         }
      }
   }

      public interface Sources {
      @Nullable
      AircraftStorePerformance.GunFigures gun(@NotNull String var1);

      @Nullable
      AircraftStorePerformance.PropulsionFigures propulsion(@NotNull String var1);
   }

      public static final class Stats {
      @NotNull
      private final AircraftStorePerformance.Figure turnRateDegreesPerSecond;
      @NotNull
      private final AircraftStorePerformance.Figure explosiveKgTnt;
      @NotNull
      private final AircraftStorePerformance.Figure accelerationBlocksPerTickSquared;
      @NotNull
      private final AircraftStorePerformance.Figure topSpeedBlocksPerTick;
      @Nullable
      private final Double maxLoadFactorG;
      @Nullable
      private final Double motorBurnSeconds;
      @Nullable
      private final Double topSpeedMach;

      public Stats(
         @NotNull AircraftStorePerformance.Figure turnRateDegreesPerSecond,
         @NotNull AircraftStorePerformance.Figure explosiveKgTnt,
         @NotNull AircraftStorePerformance.Figure accelerationBlocksPerTickSquared,
         @NotNull AircraftStorePerformance.Figure topSpeedBlocksPerTick,
         @Nullable Double maxLoadFactorG,
         @Nullable Double motorBurnSeconds,
         @Nullable Double topSpeedMach
      ) {
         Intrinsics.checkNotNullParameter(turnRateDegreesPerSecond, "turnRateDegreesPerSecond");
         Intrinsics.checkNotNullParameter(explosiveKgTnt, "explosiveKgTnt");
         Intrinsics.checkNotNullParameter(accelerationBlocksPerTickSquared, "accelerationBlocksPerTickSquared");
         Intrinsics.checkNotNullParameter(topSpeedBlocksPerTick, "topSpeedBlocksPerTick");
         super();
         this.turnRateDegreesPerSecond = turnRateDegreesPerSecond;
         this.explosiveKgTnt = explosiveKgTnt;
         this.accelerationBlocksPerTickSquared = accelerationBlocksPerTickSquared;
         this.topSpeedBlocksPerTick = topSpeedBlocksPerTick;
         this.maxLoadFactorG = maxLoadFactorG;
         this.motorBurnSeconds = motorBurnSeconds;
         this.topSpeedMach = topSpeedMach;
      }

      // $VF: synthetic method
      public Stats(
         AircraftStorePerformance.Figure var1,
         AircraftStorePerformance.Figure var2,
         AircraftStorePerformance.Figure var3,
         AircraftStorePerformance.Figure var4,
         Double var5,
         Double var6,
         Double var7,
         int var8,
         DefaultConstructorMarker var9
      ) {
         if ((var8 & 16) != 0) {
            var5 = null;
         }

         if ((var8 & 32) != 0) {
            var6 = null;
         }

         if ((var8 & 64) != 0) {
            var7 = null;
         }

         this(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      public final AircraftStorePerformance.Figure getTurnRateDegreesPerSecond() {
         return this.turnRateDegreesPerSecond;
      }

      @NotNull
      public final AircraftStorePerformance.Figure getExplosiveKgTnt() {
         return this.explosiveKgTnt;
      }

      @NotNull
      public final AircraftStorePerformance.Figure getAccelerationBlocksPerTickSquared() {
         return this.accelerationBlocksPerTickSquared;
      }

      @NotNull
      public final AircraftStorePerformance.Figure getTopSpeedBlocksPerTick() {
         return this.topSpeedBlocksPerTick;
      }

      @Nullable
      public final Double getMaxLoadFactorG() {
         return this.maxLoadFactorG;
      }

      @Nullable
      public final Double getMotorBurnSeconds() {
         return this.motorBurnSeconds;
      }

      @Nullable
      public final Double getTopSpeedMach() {
         return this.topSpeedMach;
      }

      @NotNull
      public final AircraftStorePerformance.Figure component1() {
         return this.turnRateDegreesPerSecond;
      }

      @NotNull
      public final AircraftStorePerformance.Figure component2() {
         return this.explosiveKgTnt;
      }

      @NotNull
      public final AircraftStorePerformance.Figure component3() {
         return this.accelerationBlocksPerTickSquared;
      }

      @NotNull
      public final AircraftStorePerformance.Figure component4() {
         return this.topSpeedBlocksPerTick;
      }

      @Nullable
      public final Double component5() {
         return this.maxLoadFactorG;
      }

      @Nullable
      public final Double component6() {
         return this.motorBurnSeconds;
      }

      @Nullable
      public final Double component7() {
         return this.topSpeedMach;
      }

      @NotNull
      public final AircraftStorePerformance.Stats copy(
         @NotNull AircraftStorePerformance.Figure turnRateDegreesPerSecond,
         @NotNull AircraftStorePerformance.Figure explosiveKgTnt,
         @NotNull AircraftStorePerformance.Figure accelerationBlocksPerTickSquared,
         @NotNull AircraftStorePerformance.Figure topSpeedBlocksPerTick,
         @Nullable Double maxLoadFactorG,
         @Nullable Double motorBurnSeconds,
         @Nullable Double topSpeedMach
      ) {
         Intrinsics.checkNotNullParameter(turnRateDegreesPerSecond, "turnRateDegreesPerSecond");
         Intrinsics.checkNotNullParameter(explosiveKgTnt, "explosiveKgTnt");
         Intrinsics.checkNotNullParameter(accelerationBlocksPerTickSquared, "accelerationBlocksPerTickSquared");
         Intrinsics.checkNotNullParameter(topSpeedBlocksPerTick, "topSpeedBlocksPerTick");
         return new AircraftStorePerformance.Stats(
            turnRateDegreesPerSecond, explosiveKgTnt, accelerationBlocksPerTickSquared, topSpeedBlocksPerTick, maxLoadFactorG, motorBurnSeconds, topSpeedMach
         );
      }

      // $VF: synthetic method
      public static AircraftStorePerformance.Stats copy$default(
         AircraftStorePerformance.Stats var0,
         AircraftStorePerformance.Figure var1,
         AircraftStorePerformance.Figure var2,
         AircraftStorePerformance.Figure var3,
         AircraftStorePerformance.Figure var4,
         Double var5,
         Double var6,
         Double var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.turnRateDegreesPerSecond;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.explosiveKgTnt;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.accelerationBlocksPerTickSquared;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.topSpeedBlocksPerTick;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.maxLoadFactorG;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.motorBurnSeconds;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.topSpeedMach;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Stats(turnRateDegreesPerSecond="
            + this.turnRateDegreesPerSecond
            + ", explosiveKgTnt="
            + this.explosiveKgTnt
            + ", accelerationBlocksPerTickSquared="
            + this.accelerationBlocksPerTickSquared
            + ", topSpeedBlocksPerTick="
            + this.topSpeedBlocksPerTick
            + ", maxLoadFactorG="
            + this.maxLoadFactorG
            + ", motorBurnSeconds="
            + this.motorBurnSeconds
            + ", topSpeedMach="
            + this.topSpeedMach
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.turnRateDegreesPerSecond.hashCode();
         result = result * 31 + this.explosiveKgTnt.hashCode();
         result = result * 31 + this.accelerationBlocksPerTickSquared.hashCode();
         result = result * 31 + this.topSpeedBlocksPerTick.hashCode();
         result = result * 31 + (this.maxLoadFactorG == null ? 0 : this.maxLoadFactorG.hashCode());
         result = result * 31 + (this.motorBurnSeconds == null ? 0 : this.motorBurnSeconds.hashCode());
         return result * 31 + (this.topSpeedMach == null ? 0 : this.topSpeedMach.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStorePerformance.Stats var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.turnRateDegreesPerSecond, var2.turnRateDegreesPerSecond)) {
            return false;
         } else if (!Intrinsics.areEqual(this.explosiveKgTnt, var2.explosiveKgTnt)) {
            return false;
         } else if (!Intrinsics.areEqual(this.accelerationBlocksPerTickSquared, var2.accelerationBlocksPerTickSquared)) {
            return false;
         } else if (!Intrinsics.areEqual(this.topSpeedBlocksPerTick, var2.topSpeedBlocksPerTick)) {
            return false;
         } else if (!Intrinsics.areEqual(this.maxLoadFactorG, var2.maxLoadFactorG)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.motorBurnSeconds, var2.motorBurnSeconds) ? false : Intrinsics.areEqual(this.topSpeedMach, var2.topSpeedMach);
         }
      }
   }
}
