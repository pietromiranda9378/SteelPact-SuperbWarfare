package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.SpreadBuilder;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftMissileLauncher {
   @NotNull
   public static final AircraftMissileLauncher INSTANCE = new AircraftMissileLauncher();
   @NotNull
   private static final Set<String> AIR_TO_AIR_MODES;
   private static final int AIR_TO_AIR_LIFETIME_TICKS = 2400;
   @NotNull
   private static final Lazy api$delegate = LazyKt.lazy(AircraftMissileLauncher::api_delegate$lambda$7);
   private static final long FAILURE_LOG_INTERVAL_MS = 10000L;
   @NotNull
   private static final ConcurrentHashMap<String, Long> lastFailureLog = new ConcurrentHashMap<>();

   private AircraftMissileLauncher() {
   }

   @Nullable
   public final AircraftMissileLauncher.Guidance guidance(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonObject var10000 = store.getAsJsonObject("Guidance");
      if (var10000 == null) {
         return null;
      } else {
         JsonObject raw = var10000;
         String mode = raw.get("Mode").getAsString();
         double ticks = raw.get("LockTicks").getAsDouble();
         double range = raw.get("Range").getAsDouble();
         double cone = raw.get("ConeDegrees").getAsDouble();
         double vulnerability = raw.get("CountermeasureVulnerability").getAsDouble();
         String[] var12 = new String[]{"ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "INFRARED", "ANTI_RADIATION", "GROUND_INFRARED", "ACTIVE_SURFACE_RADAR"};
         if (!SetsKt.setOf(var12).contains(mode)) {
            String var18 = "Failed requirement.";
            throw new IllegalArgumentException(var18.toString());
         } else if (Double.isInfinite(ticks) || Double.isNaN(ticks) || ticks != Math.floor(ticks) || (0.0 <= ticks ? !(ticks <= 200.0) : true)) {
            String var17 = "Failed requirement.";
            throw new IllegalArgumentException(var17.toString());
         } else {
            var12 = new String[]{"INFRARED", "GROUND_INFRARED"};
            if (SetsKt.setOf(var12).contains(mode) && !(ticks >= 1.0)) {
               String var16 = "Failed requirement.";
               throw new IllegalArgumentException(var16.toString());
            } else if (Double.isInfinite(range)
               || Double.isNaN(range)
               || (16.0 <= range ? !(range <= 5000.0) : true)
               || Double.isInfinite(cone)
               || Double.isNaN(cone)
               || (1.0 <= cone ? !(cone <= 120.0) : true)) {
               String var15 = "Failed requirement.";
               throw new IllegalArgumentException(var15.toString());
            } else if (Double.isInfinite(vulnerability) || Double.isNaN(vulnerability) || (0.0 <= vulnerability ? !(vulnerability <= 2.0) : true)) {
               String var13 = "Failed requirement.";
               throw new IllegalArgumentException(var13.toString());
            } else {
               Intrinsics.checkNotNull(mode);
               return new AircraftMissileLauncher.Guidance(
                  mode, (int)ticks, RangesKt.coerceAtMost(range, AircraftMobileRadar.INSTANCE.getFfaMaxRange$superbwarfare()), cone, vulnerability
               );
            }
         }
      }
   }

   private final double ffaMaxCone() {
      return AircraftFfaBridge.INSTANCE.supportsOverhaulV1() ? 120.0 : 60.0;
   }

   private final AircraftMissileLauncher.Api getApi() {
      Lazy var1 = api$delegate;
      return (AircraftMissileLauncher.Api)var1.getValue();
   }

   private final void logFailure(String operation, Throwable failure) {
      long now = System.currentTimeMillis();
      Long last = lastFailureLog.get(operation);
      if (last == null || now - last >= 10000L) {
         Long var6 = now;
         lastFailureLog.put(operation, var6);
         Mod.LOGGER.warn("FFA aircraft missile hook '{}' failed (repeats suppressed for {} s)", operation, 10L, failure);
      }
   }

   @Nullable
   public final String visualModel$superbwarfare(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("Model");
      if (var10000 != null) {
         String var5 = var10000.getAsString();
         if (var5 != null) {
            String path = var5;
            var10000 = store.get("MissileId");
            if (Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "igla")) {
               return "heli_igla";
            }

            MatchResult var3 = new Regex("berts_vehicle_pack:custom_geo/aircraft_stores/([a-z0-9_]+)\\.geo\\.json").matchEntire(path);
            if (var3 != null) {
               List var4 = var3.getGroupValues();
               if (var4 != null) {
                  return (String)var4.get(1);
               }
            }

            return null;
         }
      }

      return null;
   }

   private final Vec3 forward(VehicleEntity vehicle) {
      Vector3d d = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0)).normalize();
      return new Vec3(d.x, d.y, d.z);
   }

   public final void clear(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftMissileLauncher var2 = this;

      try {
         AircraftMissileLauncher.Api var10;
         label18: {
            AircraftMissileLauncher $this$clear_u24lambda_u248 = var2;
            int $i$a$_runCatching_AircraftMissileLauncher$clear$1 = 0;
            var10 = $this$clear_u24lambda_u248.getApi();
            if (var10 != null) {
               Method var9 = var10.getClear();
               if (var9 != null) {
                  Object[] var5 = new Object[]{vehicle};
                  var10 = (AircraftMissileLauncher.Api)var9.invoke(null, var5);
                  break label18;
               }
            }

            var10 = null;
         }

         Object var8 = ((Object)(var10));
      } catch (Throwable var6) {
         Object $this$clear_u24lambda_u248 = ((Object)(ResultKt.createFailure(var6)));
      }
   }

   public final void clear(@NotNull VehicleEntity vehicle, @NotNull String channel) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      AircraftMissileLauncher var3 = this;

      try {
         AircraftMissileLauncher.Api var11;
         label18: {
            AircraftMissileLauncher $this$clear_u24lambda_u249 = var3;
            int $i$a$_runCatching_AircraftMissileLauncher$clear$2 = 0;
            var11 = $this$clear_u24lambda_u249.getApi();
            if (var11 != null) {
               Method var10 = var11.getClearChannel();
               if (var10 != null) {
                  Object[] var6 = new Object[]{vehicle, channel};
                  var11 = (AircraftMissileLauncher.Api)var10.invoke(null, var6);
                  break label18;
               }
            }

            var11 = null;
         }

         Object var9 = ((Object)(var11));
      } catch (Throwable var7) {
         Object $this$clear_u24lambda_u249 = ((Object)(ResultKt.createFailure(var7)));
      }
   }

   @NotNull
   public final CompoundTag state(@NotNull VehicleEntity vehicle, @NotNull String channel) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      AircraftMissileLauncher var3 = this;

      AircraftMissileLauncher $this$state_u24lambda_u2410;
      try {
         AircraftMissileLauncher.Api var13;
         label32: {
            $this$state_u24lambda_u2410 = var3;
            int $i$a$_runCatching_AircraftMissileLauncher$state$1 = 0;
            var13 = $this$state_u24lambda_u2410.getApi();
            if (var13 != null) {
               Method var12 = var13.getState();
               if (var12 != null) {
                  Object[] var6 = new Object[]{vehicle, channel};
                  var13 = (AircraftMissileLauncher.Api)var12.invoke(null, var6);
                  break label32;
               }
            }

            var13 = null;
         }

         Object var7 = var13;
         CompoundTag var14 = var7 instanceof CompoundTag ? (CompoundTag)var7 : null;
         if ((var7 instanceof CompoundTag ? (CompoundTag)var7 : null) == null) {
            var14 = new CompoundTag();
         }

         $this$state_u24lambda_u2410 = (AircraftMissileLauncher)((Object)(var14));
      } catch (Throwable var8) {
         $this$state_u24lambda_u2410 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var8)));
      }

      CompoundTag var11 = new CompoundTag();
      return (CompoundTag)((($this$state_u24lambda_u2410) instanceof kotlin.Result.Failure) ? var11 : $this$state_u24lambda_u2410);
   }

   public final int update(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull String channel, @NotNull JsonObject store, @Nullable AircraftHelmetSight.Line line
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftMissileLauncher var6 = this;

      AircraftMissileLauncher $this$update_u24lambda_u2412;
      try {
         $this$update_u24lambda_u2412 = var6;
         int $i$a$_runCatching_AircraftMissileLauncher$update$1 = 0;
         AircraftMissileLauncher.Guidance var10000 = $this$update_u24lambda_u2412.guidance(store);
         if (var10000 == null) {
            return -1;
         }

         AircraftMissileLauncher.Guidance p = var10000;
         if (!AircraftArmamentManager.INSTANCE.antiRadiationReceiverAvailable$superbwarfare(vehicle, store)
            || !physicalFlightAvailable$superbwarfare$default($this$update_u24lambda_u2412, store, null, 2, null)) {
            $this$update_u24lambda_u2412.clear(vehicle, channel);
            return -1;
         }

         MissileMotorTable.Seeker seeker = seeker$superbwarfare$default($this$update_u24lambda_u2412, store, null, 2, null);
         AircraftMissileLauncher.Api var30 = $this$update_u24lambda_u2412.getApi();
         Method seekerMethod = var30 != null ? var30.getUpdateSeeker() : null;
         if (seeker != null && seekerMethod != null) {
            Vec3 nose = $this$update_u24lambda_u2412.forward(vehicle);
            AircraftHelmetSight.Line var35;
            if (line != null) {
               int $i$a$_takeIf_AircraftMissileLauncher$update$1$cue$1 = 0;
               var35 = line.getCue() ? line : null;
            } else {
               var35 = null;
            }

            double effectiveCone;
            Object[] var19;
            CompoundTag seekerTag;
            AircraftHelmetSight.Line cue;
            Vec3 var36;
            label94: {
               cue = var35;
               effectiveCone = RangesKt.coerceAtMost(
                  $this$update_u24lambda_u2412.effectiveSeekerHalfCone$superbwarfare(store, seeker, vehicle), $this$update_u24lambda_u2412.ffaMaxCone()
               );
               seekerTag = effectiveSeekerTag$superbwarfare$default($this$update_u24lambda_u2412, store, seeker, vehicle, false, 8, null);
               var19 = new Object[11];
               var19[0] = vehicle;
               var19[1] = player;
               var19[2] = channel;
               var19[3] = nose;
               if (cue != null) {
                  var36 = cue.getForward();
                  if (var36 != null) {
                     break label94;
                  }
               }

               var36 = nose;
            }

            var19[4] = var36;
            var19[5] = cue != null ? cue.getConeDegrees() : 0.0;
            var19[6] = p.getMode();
            var19[7] = p.getLockTicks();
            var19[8] = p.getRange();
            var19[9] = effectiveCone;
            var19[10] = seekerTag;
            Object var20 = seekerMethod.invoke(null, var19);
            return (var20 instanceof Integer ? (Integer)var20 : null) != null ? var20 instanceof Integer ? (Integer)var20 : null : -1;
         }

         label89: {
            AircraftMissileLauncher.Api var31 = $this$update_u24lambda_u2412.getApi();
            if (var31 != null) {
               Method var32 = var31.getUpdate();
               if (var32 != null) {
                  Object[] seekerTagx;
                  Vec3 var10004;
                  label85: {
                     seekerTagx = new Object[8];
                     seekerTagx[0] = vehicle;
                     seekerTagx[1] = player;
                     seekerTagx[2] = channel;
                     if (line != null) {
                        var10004 = line.getForward();
                        if (var10004 != null) {
                           break label85;
                        }
                     }

                     var10004 = $this$update_u24lambda_u2412.forward(vehicle);
                  }

                  seekerTagx[3] = var10004;
                  seekerTagx[4] = p.getMode();
                  seekerTagx[5] = p.getLockTicks();
                  seekerTagx[6] = p.getRange();
                  seekerTagx[7] = RangesKt.coerceAtMost(line != null ? line.getConeDegrees() : p.getCone(), $this$update_u24lambda_u2412.ffaMaxCone());
                  var10000 = (AircraftMissileLauncher.Guidance)var32.invoke(null, seekerTagx);
                  break label89;
               }
            }

            var10000 = null;
         }

         Object cuex = var10000;
         $this$update_u24lambda_u2412 = (AircraftMissileLauncher)((Object)((cuex instanceof Integer ? (Integer)cuex : null) != null ? cuex instanceof Integer ? (Integer)cuex : null : -1));
      } catch (Throwable var21) {
         $this$update_u24lambda_u2412 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var21)));
      }

      Throwable var34 = (($this$update_u24lambda_u2412) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$update_u24lambda_u2412)).exception : null);
      if (var34 != null) {
         Throwable var24 = var34;
         int $i$a$_onFailure_AircraftMissileLauncher$update$2 = 0;
         INSTANCE.logFailure("update", var24);
      }

      Integer var25 = -1;
      return ((Number)((($this$update_u24lambda_u2412) instanceof kotlin.Result.Failure) ? var25 : $this$update_u24lambda_u2412)).intValue();
   }

   // $VF: synthetic method
   public static int update$default(
      AircraftMissileLauncher var0, VehicleEntity var1, ServerPlayer var2, String var3, JsonObject var4, AircraftHelmetSight.Line var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.update(var1, var2, var3, var4, var5);
   }

   @Nullable
   public final MissileMotorTable.Seeker seeker$superbwarfare(@NotNull JsonObject store, @NotNull Function0<Boolean> supports) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(supports, "supports");
      JsonObject var10000 = store.getAsJsonObject("Guidance");
      if (var10000 != null) {
         JsonElement var8 = var10000.get("Mode");
         if (var8 != null) {
            String var9 = var8.getAsString();
            if (var9 != null) {
               String mode = var9;
               if (!AIR_TO_AIR_MODES.contains(mode)) {
                  return null;
               }

               MissileMotorTable.Entry var10 = MissileMotorTable.INSTANCE.resolve(store);
               if (var10 != null) {
                  MissileMotorTable.Seeker var11 = var10.getSeeker();
                  if (var11 != null) {
                     MissileMotorTable.Seeker seeker = var11;
                     if (Intrinsics.areEqual(seeker.getKind(), "RADAR") != !Intrinsics.areEqual(mode, "INFRARED")) {
                        return null;
                     }

                     int $i$a$_takeIf_AircraftMissileLauncher$seeker$2 = 0;
                     return supports.invoke() ? seeker : null;
                  }
               }

               return null;
            }
         }
      }

      return null;
   }

   // $VF: synthetic method
   public static MissileMotorTable.Seeker seeker$superbwarfare$default(AircraftMissileLauncher var0, JsonObject var1, Function0 var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = AircraftMissileLauncher::seeker$lambda$15;
      }

      return var0.seeker$superbwarfare(var1, var2);
   }

   public final double effectiveSeekerHalfCone$superbwarfare(
      @NotNull JsonObject store, @NotNull MissileMotorTable.Seeker seeker, @Nullable VehicleEntity vehicle
   ) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(seeker, "seeker");
      boolean designated = seeker.getRadarDesignation() && vehicle != null && this.radarOn$superbwarfare(vehicle);
      if (!Intrinsics.areEqual(seeker.getKind(), "RADAR") && !designated) {
         AircraftMissileLauncher.Guidance var10000 = this.guidance(store);
         double storeCone = var10000 != null ? var10000.getCone() : seeker.getLockAngleMaxDegrees();
         double uncagedFloor = Math.min(seeker.getGimbalDegrees(), 15.0);
         return RangesKt.coerceIn(
            Math.max(seeker.getFovDegrees() / 2.0, RangesKt.coerceAtLeast(Math.min(seeker.getLockAngleMaxDegrees(), storeCone), uncagedFloor)), 1.0, 120.0
         );
      } else {
         return RangesKt.coerceIn(seeker.getLockAngleMaxDegrees(), 1.0, 120.0);
      }
   }

   // $VF: synthetic method
   public static double effectiveSeekerHalfCone$superbwarfare$default(
      AircraftMissileLauncher var0, JsonObject var1, MissileMotorTable.Seeker var2, VehicleEntity var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      return var0.effectiveSeekerHalfCone$superbwarfare(var1, var2, var3);
   }

   @NotNull
   public final CompoundTag effectiveSeekerTag$superbwarfare(
      @NotNull JsonObject store, @NotNull MissileMotorTable.Seeker seeker, @Nullable VehicleEntity vehicle, boolean allowGroundSam
   ) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(seeker, "seeker");
      CompoundTag tag = seeker.toTag();
      tag.putDouble("FovDegrees", seeker.getFovDegrees());
      double halfCone = this.effectiveSeekerHalfCone$superbwarfare(store, seeker, vehicle);
      tag.putDouble("LockAngleMaxDegrees", Math.max(seeker.getLockAngleMaxDegrees(), halfCone));
      tag.putDouble("GimbalDegrees", Math.max(seeker.getGimbalDegrees(), halfCone));
      MissileSeekerClasses.SeekerClass seekerClass = MissileSeekerClasses.INSTANCE.resolve(store);
      boolean rearAspectOnly = seekerClass != null ? seekerClass.getRearAspectOnly() : false;
      boolean designated = seeker.getRadarDesignation() && vehicle != null && this.radarOn$superbwarfare(vehicle);
      boolean uncaged = Intrinsics.areEqual(seeker.getKind(), "RADAR") || !rearAspectOnly || designated;
      double warmUp = seeker.getWarmUpSeconds() > 0.0
         ? seeker.getWarmUpSeconds()
         : (Intrinsics.areEqual(seeker.getKind(), "IR") && seeker.getLockSeconds() == 0.0 ? 0.35 : 0.0);
      tag.putDouble("SearchConeDegrees", halfCone);
      tag.putBoolean("Uncaged", uncaged);
      tag.putBoolean("RearAspectOnly", rearAspectOnly);
      if (warmUp > 0.0) {
         tag.putDouble("WarmUpSeconds", warmUp);
      }

      if (allowGroundSam) {
         tag.putBoolean("AllowGroundSam", true);
      }

      return tag;
   }

   // $VF: synthetic method
   public static CompoundTag effectiveSeekerTag$superbwarfare$default(
      AircraftMissileLauncher var0, JsonObject var1, MissileMotorTable.Seeker var2, VehicleEntity var3, boolean var4, int var5, Object var6
   ) {
      if ((var5 & 4) != 0) {
         var3 = null;
      }

      if ((var5 & 8) != 0) {
         var4 = false;
      }

      return var0.effectiveSeekerTag$superbwarfare(var1, var2, var3, var4);
   }

   @JvmOverloads
   @Nullable
   public final Double seekerDisplayCone(@NotNull JsonObject store, @Nullable VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(store, "store");
      MissileMotorTable.Seeker var10000 = seeker$superbwarfare$default(this, store, null, 2, null);
      Double var5;
      if (var10000 != null) {
         MissileMotorTable.Seeker it = var10000;
         int $i$a$_let_AircraftMissileLauncher$seekerDisplayCone$1 = 0;
         var5 = INSTANCE.effectiveSeekerHalfCone$superbwarfare(store, it, vehicle);
      } else {
         var5 = null;
      }

      return var5;
   }

   // $VF: synthetic method
   public static Double seekerDisplayCone$default(AircraftMissileLauncher var0, JsonObject var1, VehicleEntity var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = null;
      }

      return var0.seekerDisplayCone(var1, var2);
   }

   @Nullable
   public final Double seekerFovDegrees(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      MissileMotorTable.Seeker var10000 = seeker$superbwarfare$default(this, store, null, 2, null);
      return var10000 != null ? var10000.getFovDegrees() : null;
   }

   @Nullable
   public final Double seekerLockCone(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      MissileMotorTable.Seeker var10000 = seeker$superbwarfare$default(this, store, null, 2, null);
      return var10000 != null ? RangesKt.coerceIn(var10000.getLockAngleMaxDegrees(), 0.0, 120.0) : null;
   }

   public final boolean radarOn$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
      if (var10000 != null) {
         var10000 = var10000.getAsJsonObject("Radar");
         if (var10000 != null) {
            JsonElement var3 = var10000.get("Enabled");
            if (var3 != null) {
               return var3.getAsBoolean() && !vehicle.getPersistentData().getBoolean("FfaRadarOff");
            }
         }
      }

      return false && !vehicle.getPersistentData().getBoolean("FfaRadarOff");
   }

   public final int updateToward(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull String channel, @NotNull Vec3 forward, @NotNull JsonObject store
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftMissileLauncher var6 = this;

      AircraftMissileLauncher $this$updateToward_u24lambda_u2418;
      try {
         $this$updateToward_u24lambda_u2418 = var6;
         int $i$a$_runCatching_AircraftMissileLauncher$updateToward$1 = 0;
         AircraftMissileLauncher.Guidance var10000 = $this$updateToward_u24lambda_u2418.guidance(store);
         if (var10000 == null) {
            return -1;
         }

         AircraftMissileLauncher.Guidance p = var10000;
         if (!AircraftArmamentManager.INSTANCE.antiRadiationReceiverAvailable$superbwarfare(vehicle, store)
            || !physicalFlightAvailable$superbwarfare$default($this$updateToward_u24lambda_u2418, store, null, 2, null)) {
            $this$updateToward_u24lambda_u2418.clear(vehicle, channel);
            return -1;
         }

         label44: {
            AircraftMissileLauncher.Api var18 = $this$updateToward_u24lambda_u2418.getApi();
            if (var18 != null) {
               Method var19 = var18.getUpdate();
               if (var19 != null) {
                  Object[] var10 = new Object[]{
                     vehicle,
                     player,
                     channel,
                     forward,
                     p.getMode(),
                     p.getLockTicks(),
                     p.getRange(),
                     RangesKt.coerceAtMost(p.getCone(), $this$updateToward_u24lambda_u2418.ffaMaxCone())
                  };
                  var10000 = (AircraftMissileLauncher.Guidance)var19.invoke(null, var10);
                  break label44;
               }
            }

            var10000 = null;
         }

         Object var11 = var10000;
         $this$updateToward_u24lambda_u2418 = (AircraftMissileLauncher)((Object)((var11 instanceof Integer ? (Integer)var11 : null) != null ? var11 instanceof Integer ? (Integer)var11 : null : -1));
      } catch (Throwable var12) {
         $this$updateToward_u24lambda_u2418 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var12)));
      }

      Throwable var21 = (($this$updateToward_u24lambda_u2418) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$updateToward_u24lambda_u2418)).exception : null);
      if (var21 != null) {
         Throwable var15 = var21;
         int $i$a$_onFailure_AircraftMissileLauncher$updateToward$2 = 0;
         INSTANCE.logFailure("updateToward", var15);
      }

      Integer var16 = -1;
      return ((Number)((($this$updateToward_u24lambda_u2418) instanceof kotlin.Result.Failure) ? var16 : $this$updateToward_u24lambda_u2418)).intValue();
   }

   public final int updateTowardSeeker(
      @NotNull VehicleEntity vehicle,
      @NotNull ServerPlayer player,
      @NotNull String channel,
      @NotNull Vec3 forward,
      @NotNull JsonObject store,
      boolean allowGroundSam
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftMissileLauncher var7 = this;

      AircraftMissileLauncher $this$updateTowardSeeker_u24lambda_u2420;
      try {
         $this$updateTowardSeeker_u24lambda_u2420 = var7;
         int $i$a$_runCatching_AircraftMissileLauncher$updateTowardSeeker$1 = 0;
         AircraftMissileLauncher.Guidance var10000 = $this$updateTowardSeeker_u24lambda_u2420.guidance(store);
         if (var10000 == null) {
            return -1;
         }

         AircraftMissileLauncher.Guidance p = var10000;
         if (!AircraftArmamentManager.INSTANCE.antiRadiationReceiverAvailable$superbwarfare(vehicle, store)
            || !physicalFlightAvailable$superbwarfare$default($this$updateTowardSeeker_u24lambda_u2420, store, null, 2, null)) {
            $this$updateTowardSeeker_u24lambda_u2420.clear(vehicle, channel);
            return -1;
         }

         MissileMotorTable.Seeker seeker = seeker$superbwarfare$default($this$updateTowardSeeker_u24lambda_u2420, store, null, 2, null);
         AircraftMissileLauncher.Api var24 = $this$updateTowardSeeker_u24lambda_u2420.getApi();
         Method seekerMethod = var24 != null ? var24.getUpdateSeeker() : null;
         if (seeker != null && seekerMethod != null) {
            double effectiveCone = RangesKt.coerceAtMost(
               $this$updateTowardSeeker_u24lambda_u2420.effectiveSeekerHalfCone$superbwarfare(store, seeker, vehicle),
               $this$updateTowardSeeker_u24lambda_u2420.ffaMaxCone()
            );
            CompoundTag seekerTag = $this$updateTowardSeeker_u24lambda_u2420.effectiveSeekerTag$superbwarfare(store, seeker, vehicle, allowGroundSam);
            Object[] var16 = new Object[]{
               vehicle, player, channel, forward, forward, 0.0, p.getMode(), p.getLockTicks(), p.getRange(), effectiveCone, seekerTag
            };
            Object var17 = seekerMethod.invoke(null, var16);
            return (var17 instanceof Integer ? (Integer)var17 : null) != null ? var17 instanceof Integer ? (Integer)var17 : null : -1;
         }

         $this$updateTowardSeeker_u24lambda_u2420 = (AircraftMissileLauncher)((Object)($this$updateTowardSeeker_u24lambda_u2420.updateToward(vehicle, player, channel, forward, store)));
      } catch (Throwable var18) {
         $this$updateTowardSeeker_u24lambda_u2420 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var18)));
      }

      Throwable var25 = (($this$updateTowardSeeker_u24lambda_u2420) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$updateTowardSeeker_u24lambda_u2420)).exception : null);
      if (var25 != null) {
         Throwable var21 = var25;
         int $i$a$_onFailure_AircraftMissileLauncher$updateTowardSeeker$2 = 0;
         INSTANCE.logFailure("updateTowardSeeker", var21);
      }

      Integer var22 = -1;
      return ((Number)((($this$updateTowardSeeker_u24lambda_u2420) instanceof kotlin.Result.Failure) ? var22 : $this$updateTowardSeeker_u24lambda_u2420)).intValue();
   }

   // $VF: synthetic method
   public static int updateTowardSeeker$default(
      AircraftMissileLauncher var0, VehicleEntity var1, ServerPlayer var2, String var3, Vec3 var4, JsonObject var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 32) != 0) {
         var6 = true;
      }

      return var0.updateTowardSeeker(var1, var2, var3, var4, var5, var6);
   }

   public final boolean available() {
      AircraftMissileLauncher.Api var10000 = this.getApi();
      return (var10000 != null ? var10000.getLaunchProfile() : null) != null;
   }

   public final boolean physicalFlightAvailable$superbwarfare(@NotNull JsonObject store, @NotNull Function0<Boolean> supports) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(supports, "supports");
      JsonObject var10000 = store.getAsJsonObject("Flight");
      return (var10000 != null ? !var10000.has("PhysicalMotor") : true) || (Boolean)supports.invoke();
   }

   // $VF: synthetic method
   public static boolean physicalFlightAvailable$superbwarfare$default(AircraftMissileLauncher var0, JsonObject var1, Function0 var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = AircraftMissileLauncher::physicalFlightAvailable$lambda$23;
      }

      return var0.physicalFlightAvailable$superbwarfare(var1, var2);
   }

   public final boolean launchAt(
      @NotNull VehicleEntity vehicle,
      @NotNull ServerPlayer player,
      @NotNull String channel,
      @NotNull Vec3 origin,
      @NotNull Vec3 forward,
      @NotNull JsonObject store
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftMissileLauncher var7 = this;

      AircraftMissileLauncher $this$launchAt_u24lambda_u2426;
      try {
         label50: {
            $this$launchAt_u24lambda_u2426 = var7;
            int $i$a$_runCatching_AircraftMissileLauncher$launchAt$1 = 0;
            AircraftMissileLauncher.Guidance var10000 = $this$launchAt_u24lambda_u2426.guidance(store);
            if (var10000 == null) {
               return false;
            }

            AircraftMissileLauncher.Guidance p = var10000;
            if (!AircraftArmamentManager.INSTANCE.antiRadiationReceiverAvailable$superbwarfare(vehicle, store)
               || !physicalFlightAvailable$superbwarfare$default($this$launchAt_u24lambda_u2426, store, null, 2, null)) {
               return false;
            }

            CompoundTag profile = $this$launchAt_u24lambda_u2426.flightProfile$superbwarfare(store, $this$launchAt_u24lambda_u2426.launchMotor(store));
            profile.putDouble("LauncherRadarConeDeg", 180.0);
            MissileSeekerClasses.INSTANCE.writeIfKinematic(profile, store, MissileMotorTable.INSTANCE.resolve(store));
            double tnt = ExternalMunitionBlasts.storeCharge(store);
            AircraftMissileLauncher.Api var21 = $this$launchAt_u24lambda_u2426.getApi();
            if (var21 != null) {
               Method var22 = var21.getLaunchProfile();
               if (var22 != null) {
                  Method method = var22;
                  Level var23 = vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var23, "level(...)");
                  $this$launchAt_u24lambda_u2426 = (AircraftMissileLauncher)((Object)(IncomingMissileWarning.<Boolean>launch(
                        var23,
                        p.getMode(),
                        $this$launchAt_u24lambda_u2426.lockedTarget(vehicle, channel),
                        () -> AircraftMissileLauncher.launchAt$lambda$26$lambda$25(vehicle, tnt, store, method, player, channel, origin, forward, p, this_runCatching, profile)
                     )));
                  break label50;
               }
            }

            return false;
         }
      } catch (Throwable var15) {
         $this$launchAt_u24lambda_u2426 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var15)));
      }

      Throwable var24 = (($this$launchAt_u24lambda_u2426) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$launchAt_u24lambda_u2426)).exception : null);
      if (var24 != null) {
         Throwable var18 = var24;
         int $i$a$_onFailure_AircraftMissileLauncher$launchAt$2 = 0;
         INSTANCE.logFailure("launchAt", var18);
      }

      Boolean var19 = false;
      return (Boolean)((($this$launchAt_u24lambda_u2426) instanceof kotlin.Result.Failure) ? var19 : $this$launchAt_u24lambda_u2426);
   }

   private final UUID lockedTarget(VehicleEntity vehicle, String channel) {
      CompoundTag var3 = this.state(vehicle, channel);
      int $i$a$_takeIf_AircraftMissileLauncher$lockedTarget$1 = 0;
      CompoundTag var10000 = var3.hasUUID("TargetUUID") ? var3 : null;
      return var10000 != null ? var10000.getUUID("TargetUUID") : null;
   }

   private final MissileMotorTable.Entry launchMotor(JsonObject store) {
      MissileMotorTable.Entry var10000 = MissileMotorTable.INSTANCE.resolve(store);
      if (var10000 != null) {
         MissileMotorTable.Entry var2 = var10000;
         int $i$a$_takeIf_AircraftMissileLauncher$launchMotor$1 = 0;
         AircraftMissileLauncher var5 = INSTANCE;

         Object $this$launchMotor_u24lambda_u2430_u24lambda_u2429;
         try {
            boolean var13 = false;
            label29: {
               int $i$a$_runCatching_AircraftMissileLauncher$launchMotor$1$1 = 0;
               AircraftMissileLauncher.Api var11 = var5.getApi();
               if (var11 != null) {
                  Method var12 = var11.getMotorModel();
                  if (var12 != null) {
                     var13 = Intrinsics.areEqual(var12.invoke(null), true);
                     break label29;
                  }
               }

               var13 = false;
            }

            $this$launchMotor_u24lambda_u2430_u24lambda_u2429 = ((Object)(var13));
         } catch (Throwable var8) {
            $this$launchMotor_u24lambda_u2430_u24lambda_u2429 = ((Object)(ResultKt.createFailure(var8)));
         }

         Boolean var10 = false;
         var10000 = (($this$launchMotor_u24lambda_u2430_u24lambda_u2429) instanceof kotlin.Result.Failure) ? var10 : $this$launchMotor_u24lambda_u2430_u24lambda_u2429
            ? var2
            : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   @NotNull
   public final CompoundTag flightProfile$superbwarfare(@NotNull JsonObject store, @Nullable MissileMotorTable.Entry motor) {
      JsonObject flight;
      CompoundTag profile;
      boolean usesTableMotor;
      boolean var30;
      label178: {
         Intrinsics.checkNotNullParameter(store, "store");
         flight = store.getAsJsonObject("Flight");
         profile = new CompoundTag();
         usesTableMotor = (flight != null ? !flight.has("PhysicalMotor") : true) && motor != null;
         if (flight != null) {
            JsonElement var10000 = flight.get("EnforceTurnDegreesCap");
            if (var10000 != null) {
               JsonElement isAirToAir = var10000;
               int $i$a$_takeIf_AircraftMissileLauncher$flightProfile$enforceTurnCap$1 = 0;
               JsonElement var29 = isAirToAir.isJsonPrimitive() && isAirToAir.getAsJsonPrimitive().isBoolean() ? isAirToAir : null;
               if (var29 != null) {
                  var30 = var29.getAsBoolean();
                  break label178;
               }
            }
         }

         var30 = false;
      }

      boolean enforceTurnCap = var30;
      String[] mode = new String[]{
         "InitialSpeed", "MaxSpeed", "AccelerationPerTick", "TurnDegreesPerSecond", "Damage", "BlastRadius", "MaxLoadFactorG", "BodyTurnLimitScale"
      };

      for (String key : CollectionsKt.listOf(mode)) {
         if ((!Intrinsics.areEqual(key, "TurnDegreesPerSecond") || !usesTableMotor || enforceTurnCap) && flight != null) {
            JsonElement var31 = flight.get(key);
            if (var31 != null) {
               JsonElement it = var31;
               int $i$a$_let_AircraftMissileLauncher$flightProfile$1 = 0;
               profile.putDouble(key, it.getAsDouble());
            }
         }
      }

      String var32 = this.visualModel$superbwarfare(store);
      if (var32 != null) {
         String it = var32;
         int $i$a$_let_AircraftMissileLauncher$flightProfile$2 = 0;
         profile.putString("VisualModel", it);
      }

      if (flight != null) {
         JsonObject var33 = flight.getAsJsonObject("PhysicalMotor");
         if (var33 != null) {
            JsonObject it = var33;
            int $i$a$_let_AircraftMissileLauncher$flightProfile$3 = 0;
            profile.put("PhysicalMotor", (Tag)PhysicalRocketFlight.Companion.parseConfiguration(it).toTag());
         }
      }

      if (flight != null) {
         JsonElement var34 = flight.get("LifetimeTicks");
         if (var34 != null) {
            JsonElement it = var34;
            int $i$a$_let_AircraftMissileLauncher$flightProfile$4 = 0;
            if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
               String var27 = "Failed requirement.";
               throw new IllegalArgumentException(var27.toString());
            }

            int ticks = it.getAsBigDecimal().intValueExact();
            if (20 <= ticks ? ticks >= 4801 : true) {
               String var13 = "Failed requirement.";
               throw new IllegalArgumentException(var13.toString());
            }

            profile.putInt("LifetimeTicks", ticks);
         }
      }

      if (usesTableMotor) {
         String var38 = null;
         String category;
         label135: {
            Intrinsics.checkNotNull(motor);
            motor.writeTo(profile);
            JsonElement var35 = store.get("Category");
            category = var35 != null ? var35.getAsString() : null;
            JsonObject var36 = store.getAsJsonObject("Guidance");
            if (var36 != null) {
               JsonElement var37 = var36.get("Mode");
               if (var37 != null) {
                  var38 = var37.getAsString();
                  break label135;
               }
            }

            var38 = null;
         }

         boolean isAirToAir;
         label119: {
            String modex = var38;
            isAirToAir = Intrinsics.areEqual(category, "AIR_TO_AIR") || category == null && (modex == null || AIR_TO_AIR_MODES.contains(modex));
            if (!Intrinsics.areEqual(category, "GROUND_SAM")) {
               String[] var25 = new String[]{"GROUND_INFRARED", "GROUND_SEMI_ACTIVE_RADAR", "GROUND_ACTIVE_RADAR", "GROUND_SACLOS"};
               if (!CollectionsKt.contains(SetsKt.setOf(var25), modex)) {
                  var30 = false;
                  break label119;
               }
            }

            var30 = true;
         }

         boolean isGroundSam = var30;
         if (isAirToAir || isGroundSam) {
            profile.putBoolean("LoftEnabled", false);
         }

         if (!isAirToAir) {
            double var41 = 0.0;
            label108: {
               if (flight != null) {
                  JsonElement var40 = flight.get("MaxLoadFactorG");
                  if (var40 != null) {
                     var41 = var40.getAsDouble();
                     break label108;
                  }
               }

               var41 = 0.0;
            }

            double authoredG = var41;
            profile.putDouble("MaxLoadFactorG", Math.max(authoredG, motor.getMaxLoadFactorG()));
            if (motor.getPeakMach() <= 1.0 && motor.getCornerMach() > 1.0) {
               profile.putDouble("CornerMach", 1.0);
            }
         }
      }

      return profile;
   }

   // $VF: synthetic method
   public static CompoundTag flightProfile$superbwarfare$default(
      AircraftMissileLauncher var0, JsonObject var1, MissileMotorTable.Entry var2, int var3, Object var4
   ) {
      if ((var3 & 2) != 0) {
         var2 = MissileMotorTable.INSTANCE.resolve(var1);
      }

      return var0.flightProfile$superbwarfare(var1, var2);
   }

   public final void applyAirToAirLifetimeDefault$superbwarfare(@NotNull CompoundTag profile, @NotNull String mode) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(mode, "mode");
      if (AIR_TO_AIR_MODES.contains(mode) && !profile.contains("LifetimeTicks")) {
         profile.putInt("LifetimeTicks", 2400);
      }
   }

   public final boolean launch(
      @NotNull VehicleEntity vehicle,
      @NotNull ServerPlayer player,
      @NotNull String channel,
      @NotNull Vec3 mount,
      @NotNull JsonObject store,
      @Nullable Vec3 launchOffset,
      @Nullable Vec3 launchForward
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftMissileLauncher var8 = this;

      AircraftMissileLauncher $this$launch_u24lambda_u2441;
      try {
         double var56 = 0.0;
         Vec3 var61 = null;
         $this$launch_u24lambda_u2441 = var8;
         int $i$a$_runCatching_AircraftMissileLauncher$launch$1 = 0;
         AircraftMissileLauncher.Guidance var10000 = $this$launch_u24lambda_u2441.guidance(store);
         if (var10000 == null) {
            return false;
         }

         AircraftMissileLauncher.Guidance p = var10000;
         if (!AircraftArmamentManager.INSTANCE.antiRadiationReceiverAvailable$superbwarfare(vehicle, store)
            || !physicalFlightAvailable$superbwarfare$default($this$launch_u24lambda_u2441, store, null, 2, null)) {
            return false;
         }

         Vec3 var55 = launchOffset;
         if (launchOffset == null) {
            if (store.has("LaunchOffset")) {
               var55 = AircraftArmamentRegistry.INSTANCE.vector(store.get("LaunchOffset"));
               if (var55 == null) {
                  String position = "Required value was null.";
                  throw new IllegalArgumentException(position.toString());
               }
            } else {
               var55 = Vec3.ZERO;
            }
         }

         CompoundTag profile;
         Vector3d position;
         label175: {
            Vec3 offset = var55;
            Vec3 local = mount.add(offset);
            position = vehicle.getVehicleTransform(1.0F).transformPosition(new Vector3d(local.x, local.y, local.z));
            profile = $this$launch_u24lambda_u2441.flightProfile$superbwarfare(store, $this$launch_u24lambda_u2441.launchMotor(store));
            JsonObject var16 = AircraftArmamentManager.definition(vehicle);
            if (var16 != null) {
               JsonObject var17 = var16.getAsJsonObject("Radar");
               if (var17 != null) {
                  JsonElement method = var17.get("ConeDeg");
                  if (method != null) {
                     int $i$a$_takeIf_AircraftMissileLauncher$launch$1$launcherRadarCone$1 = 0;
                     JsonElement direction = method.isJsonPrimitive() && method.getAsJsonPrimitive().isNumber() ? method : null;
                     if (direction != null) {
                        Double args = direction.getAsDouble();
                        double it = args.doubleValue();
                        int $i$a$_takeIf_AircraftMissileLauncher$launch$1$launcherRadarCone$2 = 0;
                        Double var49 = !Double.isInfinite(it) && !Double.isNaN(it) && (10.0 <= it ? it <= 180.0 : false) ? args : null;
                        if (var49 != null) {
                           var56 = var49;
                           break label175;
                        }
                     }
                  }
               }
            }

            var56 = 60.0;
         }

         double launcherRadarCone = var56;
         profile.putDouble("LauncherRadarConeDeg", launcherRadarCone);
         $this$launch_u24lambda_u2441.applyAirToAirLifetimeDefault$superbwarfare(profile, p.getMode());
         MissileSeekerClasses.INSTANCE.writeIfKinematic(profile, store, MissileMotorTable.INSTANCE.resolve(store));
         double tnt = ExternalMunitionBlasts.storeCharge(store);
         Method var58;
         if (profile.isEmpty()) {
            AircraftMissileLauncher.Api var57 = $this$launch_u24lambda_u2441.getApi();
            var58 = var57 != null ? var57.getLaunch() : null;
         } else {
            AircraftMissileLauncher.Api var59 = $this$launch_u24lambda_u2441.getApi();
            var58 = var59 != null ? var59.getLaunchProfile() : null;
         }

         Method method;
         label148: {
            method = var58;
            if (launchForward != null) {
               boolean var60 = false;
               label140: {
                  int $i$a$_takeIf_AircraftMissileLauncher$launch$1$direction$1 = 0;
                  double var52 = launchForward.x;
                  if (!Double.isInfinite(var52) && !Double.isNaN(var52)) {
                     var52 = launchForward.y;
                     if (!Double.isInfinite(var52) && !Double.isNaN(var52)) {
                        var52 = launchForward.z;
                        if (!Double.isInfinite(var52) && !Double.isNaN(var52) && launchForward.lengthSqr() > 1.0E-6) {
                           var60 = true;
                           break label140;
                        }
                     }
                  }

                  var60 = false;
               }

               Vec3 resolvedSeeker = var60 ? launchForward : null;
               if (resolvedSeeker != null) {
                  Vec3 it = resolvedSeeker.normalize();
                  if (it != null) {
                     var61 = it;
                     break label148;
                  }
               }
            }

            var61 = $this$launch_u24lambda_u2441.forward(vehicle);
         }

         Vec3 direction = var61;
         MissileMotorTable.Entry var62 = MissileMotorTable.INSTANCE.resolve(store);
         MissileMotorTable.Seeker resolvedSeeker = var62 != null ? var62.getSeeker() : null;
         double var33 = p.getCone();
         double var35 = resolvedSeeker != null ? resolvedSeeker.getGimbalDegrees() : 0.0;
         double var27 = resolvedSeeker != null ? resolvedSeeker.getLockAngleMaxDegrees() : 0.0;
         double launchCone = RangesKt.coerceIn(Math.max(var33, Math.max(var35, var27)), 1.0, $this$launch_u24lambda_u2441.ffaMaxCone());
         Object[] var39 = new Object[]{
            vehicle,
            player,
            channel,
            new Vec3(position.x, position.y, position.z),
            direction,
            p.getMode(),
            p.getLockTicks(),
            p.getRange(),
            launchCone,
            p.getVulnerability()
         };
         Level var63 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var63, "level(...)");
         $this$launch_u24lambda_u2441 = (AircraftMissileLauncher)((Object)(IncomingMissileWarning.<Boolean>launch(
               var63, p.getMode(), $this$launch_u24lambda_u2441.lockedTarget(vehicle, channel), () -> AircraftMissileLauncher.launch$lambda$41$lambda$40(vehicle, tnt, store, method, this_runCatching, args, profile)
            )));
      } catch (Throwable var40) {
         $this$launch_u24lambda_u2441 = (AircraftMissileLauncher)((Object)(ResultKt.createFailure(var40)));
      }

      Throwable var64 = (($this$launch_u24lambda_u2441) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$launch_u24lambda_u2441)).exception : null);
      if (var64 != null) {
         Throwable var43 = var64;
         int $i$a$_onFailure_AircraftMissileLauncher$launch$2 = 0;
         INSTANCE.logFailure("launch", var43);
      }

      Boolean var44 = false;
      return (Boolean)((($this$launch_u24lambda_u2441) instanceof kotlin.Result.Failure) ? var44 : $this$launch_u24lambda_u2441);
   }

   // $VF: synthetic method
   public static boolean launch$default(
      AircraftMissileLauncher var0, VehicleEntity var1, ServerPlayer var2, String var3, Vec3 var4, JsonObject var5, Vec3 var6, Vec3 var7, int var8, Object var9
   ) {
      if ((var8 & 32) != 0) {
         var6 = null;
      }

      if ((var8 & 64) != 0) {
         var7 = null;
      }

      return var0.launch(var1, var2, var3, var4, var5, var6, var7);
   }

   @JvmOverloads
   @Nullable
   public final Double seekerDisplayCone(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      return seekerDisplayCone$default(this, store, null, 2, null);
   }

   private static final AircraftMissileLauncher.Api api_delegate$lambda$7() {
      AircraftMissileLauncher var0 = INSTANCE;

      Object $this$api_delegate_u24lambda_u247_u24lambda_u245;
      try {
         int $i$a$_runCatching_AircraftMissileLauncher$api$2$1 = 0;
         Class cls = Class.forName("dev.ballistics.AircraftMissileHooks");
         Class[] $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = new Class[]{
            Entity.class, Entity.class, String.class, Vec3.class, String.class, int.class, double.class, double.class
         };
         Method var10000 = cls.getMethod("updateLock", $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244);
         Intrinsics.checkNotNullExpressionValue(var10000, "getMethod(...)");
         $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = new Class[]{
            Entity.class, Entity.class, String.class, Vec3.class, Vec3.class, String.class, int.class, double.class, double.class, double.class
         };
         Method var10001 = cls.getMethod("launch", $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244);
         Intrinsics.checkNotNullExpressionValue(var10001, "getMethod(...)");
         Method var6 = var10001;
         Method var7 = var10000;

         try {
            int $i$a$_runCatching_AircraftMissileLauncher$api$2$1$1 = 0;
            Class[] var9 = new Class[]{
               Entity.class,
               Entity.class,
               String.class,
               Vec3.class,
               Vec3.class,
               String.class,
               int.class,
               double.class,
               double.class,
               double.class,
               CompoundTag.class
            };
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(cls.getMethod("launch", var9)));
         } catch (Throwable var32) {
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(ResultKt.createFailure(var32)));
         }

         Method var10002 = (Method)(
            (($this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244) instanceof kotlin.Result.Failure)
               ? null
               : $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244
         );
         $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = new Class[]{Entity.class};
         Method var10003 = cls.getMethod("clearLock", $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244);
         Intrinsics.checkNotNullExpressionValue(var10003, "getMethod(...)");
         $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = new Class[]{Entity.class, String.class};
         Method var10004 = cls.getMethod("clearLock", $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244);
         Intrinsics.checkNotNullExpressionValue(var10004, "getMethod(...)");
         $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = new Class[]{Entity.class, String.class};
         Method var10005 = cls.getMethod("getLockState", $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244);
         Intrinsics.checkNotNullExpressionValue(var10005, "getMethod(...)");
         Method var11 = var10005;
         Method var12 = var10004;
         Method var13 = var10003;
         Method var10 = var10002;

         try {
            int $i$a$_runCatching_AircraftMissileLauncher$api$2$1$2 = 0;
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(cls.getMethod("supportsPhysicalMotorV1")));
         } catch (Throwable var31) {
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(ResultKt.createFailure(var31)));
         }

         Method var14 = (Method)(
            (($this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244) instanceof kotlin.Result.Failure)
               ? null
               : $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244
         );

         try {
            int $i$a$_runCatching_AircraftMissileLauncher$api$2$1$3 = 0;
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(cls.getMethod("supportsMissileMotorV1")));
         } catch (Throwable var30) {
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(ResultKt.createFailure(var30)));
         }

         Method var15 = (Method)(
            (($this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244) instanceof kotlin.Result.Failure)
               ? null
               : $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244
         );

         try {
            int $i$a$_runCatching_AircraftMissileLauncher$api$2$1$4 = 0;
            Class[] var50 = new Class[]{
               Entity.class,
               Entity.class,
               String.class,
               Vec3.class,
               Vec3.class,
               double.class,
               String.class,
               int.class,
               double.class,
               double.class,
               CompoundTag.class
            };
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(cls.getMethod("updateLockSeeker", var50)));
         } catch (Throwable var29) {
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(ResultKt.createFailure(var29)));
         }

         Method var16 = (Method)(
            (($this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244) instanceof kotlin.Result.Failure)
               ? null
               : $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244
         );

         try {
            int $i$a$_runCatching_AircraftMissileLauncher$api$2$1$5 = 0;
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(cls.getMethod("supportsSeekerLockV1")));
         } catch (Throwable var28) {
            $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244 = (Class[])((Object)(ResultKt.createFailure(var28)));
         }

         Method var18 = (Method)(
            (($this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244) instanceof kotlin.Result.Failure)
               ? null
               : $this$api_delegate_u24lambda_u247_u24lambda_u245_u24lambda_u244
         );
         $this$api_delegate_u24lambda_u247_u24lambda_u245 = ((Object)(new AircraftMissileLauncher.Api(var7, var6, var10, var13, var12, var11, var14, var15, var16, var18)));
      } catch (Throwable var33) {
         $this$api_delegate_u24lambda_u247_u24lambda_u245 = ((Object)(ResultKt.createFailure(var33)));
      }

      Throwable var51 = (($this$api_delegate_u24lambda_u247_u24lambda_u245) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$api_delegate_u24lambda_u247_u24lambda_u245)).exception : null);
      if (var51 != null) {
         $this$api_delegate_u24lambda_u247_u24lambda_u245 = var51;
         int $i$a$_onFailure_AircraftMissileLauncher$api$2$2 = 0;
         Mod.LOGGER
            .warn(
               "FFA aircraft missile hooks are unavailable; aircraft missiles cannot lock or launch",
               (Throwable)$this$api_delegate_u24lambda_u247_u24lambda_u245
            );
      }

      return (AircraftMissileLauncher.Api)(
         (($this$api_delegate_u24lambda_u247_u24lambda_u245) instanceof kotlin.Result.Failure) ? null : $this$api_delegate_u24lambda_u247_u24lambda_u245
      );
   }

   private static final boolean seeker$lambda$15() {
      AircraftMissileLauncher var0 = INSTANCE;

      Object $this$seeker_u24lambda_u2415_u24lambda_u2414;
      try {
         boolean var7;
         label23: {
            int $i$a$_runCatching_AircraftMissileLauncher$seeker$1$1 = 0;
            AircraftMissileLauncher.Api var10000 = var0.getApi();
            if (var10000 != null) {
               Method var6 = var10000.getSeekerLock();
               if (var6 != null) {
                  var7 = Intrinsics.areEqual(var6.invoke(null), true);
                  break label23;
               }
            }

            var7 = false;
         }

         $this$seeker_u24lambda_u2415_u24lambda_u2414 = ((Object)(var7));
      } catch (Throwable var3) {
         $this$seeker_u24lambda_u2415_u24lambda_u2414 = ((Object)(ResultKt.createFailure(var3)));
      }

      Boolean var5 = false;
      return (Boolean)((($this$seeker_u24lambda_u2415_u24lambda_u2414) instanceof kotlin.Result.Failure) ? var5 : $this$seeker_u24lambda_u2415_u24lambda_u2414);
   }

   private static final boolean physicalFlightAvailable$lambda$23() {
      AircraftMissileLauncher var0 = INSTANCE;

      Object $this$physicalFlightAvailable_u24lambda_u2423_u24lambda_u2422;
      try {
         boolean var7;
         label23: {
            int $i$a$_runCatching_AircraftMissileLauncher$physicalFlightAvailable$1$1 = 0;
            AircraftMissileLauncher.Api var10000 = var0.getApi();
            if (var10000 != null) {
               Method var6 = var10000.getPhysicalMotor();
               if (var6 != null) {
                  var7 = Intrinsics.areEqual(var6.invoke(null), true);
                  break label23;
               }
            }

            var7 = false;
         }

         $this$physicalFlightAvailable_u24lambda_u2423_u24lambda_u2422 = ((Object)(var7));
      } catch (Throwable var3) {
         $this$physicalFlightAvailable_u24lambda_u2423_u24lambda_u2422 = ((Object)(ResultKt.createFailure(var3)));
      }

      Boolean var5 = false;
      return (Boolean)(
         (($this$physicalFlightAvailable_u24lambda_u2423_u24lambda_u2422) instanceof kotlin.Result.Failure)
            ? var5
            : $this$physicalFlightAvailable_u24lambda_u2423_u24lambda_u2422
      );
   }

   private static final boolean launchAt$lambda$26$lambda$25$lambda$24(
      Method $method,
      VehicleEntity $vehicle,
      ServerPlayer $player,
      String $channel,
      Vec3 $origin,
      Vec3 $forward,
      AircraftMissileLauncher.Guidance $p,
      AircraftMissileLauncher $this_runCatching,
      CompoundTag $profile
   ) {
      Intrinsics.checkNotNullParameter($method, "$method");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($channel, "$channel");
      Intrinsics.checkNotNullParameter($origin, "$origin");
      Intrinsics.checkNotNullParameter($forward, "$forward");
      Intrinsics.checkNotNullParameter($p, "$p");
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter($profile, "$profile");
      Object[] var9 = new Object[]{
         $vehicle,
         $player,
         $channel,
         $origin,
         $forward,
         $p.getMode(),
         $p.getLockTicks(),
         $p.getRange(),
         RangesKt.coerceAtMost($p.getCone(), $this_runCatching.ffaMaxCone()),
         $p.getVulnerability(),
         $profile
      };
      return Intrinsics.areEqual($method.invoke(null, var9), true);
   }

   private static final boolean launchAt$lambda$26$lambda$25(
      VehicleEntity $vehicle,
      double $tnt,
      JsonObject $store,
      Method $method,
      ServerPlayer $player,
      String $channel,
      Vec3 $origin,
      Vec3 $forward,
      AircraftMissileLauncher.Guidance $p,
      AircraftMissileLauncher $this_runCatching,
      CompoundTag $profile
   ) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($store, "$store");
      Intrinsics.checkNotNullParameter($method, "$method");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($channel, "$channel");
      Intrinsics.checkNotNullParameter($origin, "$origin");
      Intrinsics.checkNotNullParameter($forward, "$forward");
      Intrinsics.checkNotNullParameter($p, "$p");
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter($profile, "$profile");
      Level var10000 = $vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      return ExternalMunitionBlasts.<Boolean>launch(
         var10000,
         $tnt,
         ExternalMunitionBlasts.storeShapedBlast($store),
         ExternalMunitionBlasts.storeHitClass($store),
         () -> AircraftMissileLauncher.launchAt$lambda$26$lambda$25$lambda$24(method, vehicle, player, channel, origin, forward, p, this_runCatching, profile)
      );
   }

   private static final boolean launch$lambda$41$lambda$40$lambda$39(
      Method $method, AircraftMissileLauncher $this_runCatching, Object[] $args, CompoundTag $profile
   ) {
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter($args, "$args");
      Intrinsics.checkNotNullParameter($profile, "$profile");
      AircraftMissileLauncher.Api var10001 = $this_runCatching.getApi();
      boolean var10000;
      if (Intrinsics.areEqual($method, var10001 != null ? var10001.getLaunchProfile() : null)) {
         if ($method != null) {
            SpreadBuilder var4 = new SpreadBuilder(2);
            var4.addSpread($args);
            var4.add($profile);
            var10000 = Intrinsics.areEqual($method.invoke(null, var4.toArray(new Object[var4.size()])), true);
         } else {
            var10000 = false;
         }
      } else {
         var10000 = $method != null ? Intrinsics.areEqual($method.invoke(null, Arrays.copyOf($args, $args.length)), true) : false;
      }

      return var10000;
   }

   private static final boolean launch$lambda$41$lambda$40(
      VehicleEntity $vehicle, double $tnt, JsonObject $store, Method $method, AircraftMissileLauncher $this_runCatching, Object[] $args, CompoundTag $profile
   ) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($store, "$store");
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter($args, "$args");
      Intrinsics.checkNotNullParameter($profile, "$profile");
      Level var10000 = $vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      return ExternalMunitionBlasts.<Boolean>launch(
         var10000,
         $tnt,
         ExternalMunitionBlasts.storeShapedBlast($store),
         ExternalMunitionBlasts.storeHitClass($store),
         () -> AircraftMissileLauncher.launch$lambda$41$lambda$40$lambda$39(method, this_runCatching, args, profile)
      );
   }

   static {
      String[] var0 = new String[]{"INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR"};
      AIR_TO_AIR_MODES = SetsKt.setOf(var0);
   }

      private static final class Api {
      @NotNull
      private final Method update;
      @NotNull
      private final Method launch;
      @Nullable
      private final Method launchProfile;
      @NotNull
      private final Method clear;
      @NotNull
      private final Method clearChannel;
      @NotNull
      private final Method state;
      @Nullable
      private final Method physicalMotor;
      @Nullable
      private final Method motorModel;
      @Nullable
      private final Method updateSeeker;
      @Nullable
      private final Method seekerLock;

      public Api(
         @NotNull Method update,
         @NotNull Method launch,
         @Nullable Method launchProfile,
         @NotNull Method clear,
         @NotNull Method clearChannel,
         @NotNull Method state,
         @Nullable Method physicalMotor,
         @Nullable Method motorModel,
         @Nullable Method updateSeeker,
         @Nullable Method seekerLock
      ) {
         super();
         Intrinsics.checkNotNullParameter(update, "update");
         Intrinsics.checkNotNullParameter(launch, "launch");
         Intrinsics.checkNotNullParameter(clear, "clear");
         Intrinsics.checkNotNullParameter(clearChannel, "clearChannel");
         Intrinsics.checkNotNullParameter(state, "state");
         this.update = update;
         this.launch = launch;
         this.launchProfile = launchProfile;
         this.clear = clear;
         this.clearChannel = clearChannel;
         this.state = state;
         this.physicalMotor = physicalMotor;
         this.motorModel = motorModel;
         this.updateSeeker = updateSeeker;
         this.seekerLock = seekerLock;
      }

      @NotNull
      public final Method getUpdate() {
         return this.update;
      }

      @NotNull
      public final Method getLaunch() {
         return this.launch;
      }

      @Nullable
      public final Method getLaunchProfile() {
         return this.launchProfile;
      }

      @NotNull
      public final Method getClear() {
         return this.clear;
      }

      @NotNull
      public final Method getClearChannel() {
         return this.clearChannel;
      }

      @NotNull
      public final Method getState() {
         return this.state;
      }

      @Nullable
      public final Method getPhysicalMotor() {
         return this.physicalMotor;
      }

      @Nullable
      public final Method getMotorModel() {
         return this.motorModel;
      }

      @Nullable
      public final Method getUpdateSeeker() {
         return this.updateSeeker;
      }

      @Nullable
      public final Method getSeekerLock() {
         return this.seekerLock;
      }

      @NotNull
      public final Method component1() {
         return this.update;
      }

      @NotNull
      public final Method component2() {
         return this.launch;
      }

      @Nullable
      public final Method component3() {
         return this.launchProfile;
      }

      @NotNull
      public final Method component4() {
         return this.clear;
      }

      @NotNull
      public final Method component5() {
         return this.clearChannel;
      }

      @NotNull
      public final Method component6() {
         return this.state;
      }

      @Nullable
      public final Method component7() {
         return this.physicalMotor;
      }

      @Nullable
      public final Method component8() {
         return this.motorModel;
      }

      @Nullable
      public final Method component9() {
         return this.updateSeeker;
      }

      @Nullable
      public final Method component10() {
         return this.seekerLock;
      }

      @NotNull
      public final AircraftMissileLauncher.Api copy(
         @NotNull Method update,
         @NotNull Method launch,
         @Nullable Method launchProfile,
         @NotNull Method clear,
         @NotNull Method clearChannel,
         @NotNull Method state,
         @Nullable Method physicalMotor,
         @Nullable Method motorModel,
         @Nullable Method updateSeeker,
         @Nullable Method seekerLock
      ) {
         Intrinsics.checkNotNullParameter(update, "update");
         Intrinsics.checkNotNullParameter(launch, "launch");
         Intrinsics.checkNotNullParameter(clear, "clear");
         Intrinsics.checkNotNullParameter(clearChannel, "clearChannel");
         Intrinsics.checkNotNullParameter(state, "state");
         return new AircraftMissileLauncher.Api(update, launch, launchProfile, clear, clearChannel, state, physicalMotor, motorModel, updateSeeker, seekerLock);
      }

      // $VF: synthetic method
      public static AircraftMissileLauncher.Api copy$default(
         AircraftMissileLauncher.Api var0,
         Method var1,
         Method var2,
         Method var3,
         Method var4,
         Method var5,
         Method var6,
         Method var7,
         Method var8,
         Method var9,
         Method var10,
         int var11,
         Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.update;
         }

         if ((var11 & 2) != 0) {
            var2 = var0.launch;
         }

         if ((var11 & 4) != 0) {
            var3 = var0.launchProfile;
         }

         if ((var11 & 8) != 0) {
            var4 = var0.clear;
         }

         if ((var11 & 16) != 0) {
            var5 = var0.clearChannel;
         }

         if ((var11 & 32) != 0) {
            var6 = var0.state;
         }

         if ((var11 & 64) != 0) {
            var7 = var0.physicalMotor;
         }

         if ((var11 & 128) != 0) {
            var8 = var0.motorModel;
         }

         if ((var11 & 256) != 0) {
            var9 = var0.updateSeeker;
         }

         if ((var11 & 512) != 0) {
            var10 = var0.seekerLock;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "Api(update="
            + this.update
            + ", launch="
            + this.launch
            + ", launchProfile="
            + this.launchProfile
            + ", clear="
            + this.clear
            + ", clearChannel="
            + this.clearChannel
            + ", state="
            + this.state
            + ", physicalMotor="
            + this.physicalMotor
            + ", motorModel="
            + this.motorModel
            + ", updateSeeker="
            + this.updateSeeker
            + ", seekerLock="
            + this.seekerLock
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.update.hashCode();
         result = result * 31 + this.launch.hashCode();
         result = result * 31 + (this.launchProfile == null ? 0 : this.launchProfile.hashCode());
         result = result * 31 + this.clear.hashCode();
         result = result * 31 + this.clearChannel.hashCode();
         result = result * 31 + this.state.hashCode();
         result = result * 31 + (this.physicalMotor == null ? 0 : this.physicalMotor.hashCode());
         result = result * 31 + (this.motorModel == null ? 0 : this.motorModel.hashCode());
         result = result * 31 + (this.updateSeeker == null ? 0 : this.updateSeeker.hashCode());
         return result * 31 + (this.seekerLock == null ? 0 : this.seekerLock.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftMissileLauncher.Api var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.update, var2.update)) {
            return false;
         } else if (!Intrinsics.areEqual(this.launch, var2.launch)) {
            return false;
         } else if (!Intrinsics.areEqual(this.launchProfile, var2.launchProfile)) {
            return false;
         } else if (!Intrinsics.areEqual(this.clear, var2.clear)) {
            return false;
         } else if (!Intrinsics.areEqual(this.clearChannel, var2.clearChannel)) {
            return false;
         } else if (!Intrinsics.areEqual(this.state, var2.state)) {
            return false;
         } else if (!Intrinsics.areEqual(this.physicalMotor, var2.physicalMotor)) {
            return false;
         } else if (!Intrinsics.areEqual(this.motorModel, var2.motorModel)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.updateSeeker, var2.updateSeeker) ? false : Intrinsics.areEqual(this.seekerLock, var2.seekerLock);
         }
      }
   }

      public static final class Guidance {
      @NotNull
      private final String mode;
      private final int lockTicks;
      private final double range;
      private final double cone;
      private final double vulnerability;

      public Guidance(@NotNull String mode, int lockTicks, double range, double cone, double vulnerability) {
         super();
         Intrinsics.checkNotNullParameter(mode, "mode");
         this.mode = mode;
         this.lockTicks = lockTicks;
         this.range = range;
         this.cone = cone;
         this.vulnerability = vulnerability;
      }

      @NotNull
      public final String getMode() {
         return this.mode;
      }

      public final int getLockTicks() {
         return this.lockTicks;
      }

      public final double getRange() {
         return this.range;
      }

      public final double getCone() {
         return this.cone;
      }

      public final double getVulnerability() {
         return this.vulnerability;
      }

      @NotNull
      public final String component1() {
         return this.mode;
      }

      public final int component2() {
         return this.lockTicks;
      }

      public final double component3() {
         return this.range;
      }

      public final double component4() {
         return this.cone;
      }

      public final double component5() {
         return this.vulnerability;
      }

      @NotNull
      public final AircraftMissileLauncher.Guidance copy(@NotNull String mode, int lockTicks, double range, double cone, double vulnerability) {
         Intrinsics.checkNotNullParameter(mode, "mode");
         return new AircraftMissileLauncher.Guidance(mode, lockTicks, range, cone, vulnerability);
      }

      // $VF: synthetic method
      public static AircraftMissileLauncher.Guidance copy$default(
         AircraftMissileLauncher.Guidance var0, String var1, int var2, double var3, double var5, double var7, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.mode;
         }

         if ((var9 & 2) != 0) {
            var2 = var0.lockTicks;
         }

         if ((var9 & 4) != 0) {
            var3 = var0.range;
         }

         if ((var9 & 8) != 0) {
            var5 = var0.cone;
         }

         if ((var9 & 16) != 0) {
            var7 = var0.vulnerability;
         }

         return var0.copy(var1, var2, var3, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Guidance(mode="
            + this.mode
            + ", lockTicks="
            + this.lockTicks
            + ", range="
            + this.range
            + ", cone="
            + this.cone
            + ", vulnerability="
            + this.vulnerability
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mode.hashCode();
         result = result * 31 + Integer.hashCode(this.lockTicks);
         result = result * 31 + Double.hashCode(this.range);
         result = result * 31 + Double.hashCode(this.cone);
         return result * 31 + Double.hashCode(this.vulnerability);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftMissileLauncher.Guidance var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mode, var2.mode)) {
            return false;
         } else if (this.lockTicks != var2.lockTicks) {
            return false;
         } else if (Double.compare(this.range, var2.range) != 0) {
            return false;
         } else {
            return Double.compare(this.cone, var2.cone) != 0 ? false : Double.compare(this.vulnerability, var2.vulnerability) == 0;
         }
      }
   }
}
