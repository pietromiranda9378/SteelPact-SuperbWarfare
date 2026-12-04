package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Arrays;
import java.util.Locale;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftDamageLog {
   @NotNull
   public static final AircraftDamageLog INSTANCE = new AircraftDamageLog();
   private static final double ALWAYS_FROM_MM = 20.0;
   private static final double QUIET_BELOW_HP = 10.0;

   private AircraftDamageLog() {
   }

   @JvmStatic
   public static final void hit(
      @NotNull VehicleEntity vehicle,
      @Nullable Entity projectile,
      @NotNull String kind,
      @Nullable Double calibre,
      double damage,
      float healthBefore,
      boolean accepted
   ) {
      Locale var10;
      String var11;
      Object[] var12;
      AircraftDamageLog var10000;
      VehicleEntity var10001;
      String var10002;
      boolean var10003;
      Object[] var10004;
      byte var10005;
      String var10006;
      label31: {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(kind, "kind");
         boolean quiet = damage < 10.0 && (calibre != null ? calibre : 0.0) < 20.0 || !accepted && healthBefore <= 0.0F;
         var10000 = INSTANCE;
         var10001 = vehicle;
         var10002 = "HIT";
         var10003 = quiet;
         var10 = Locale.ROOT;
         var11 = "kind=%s cal=%s damage=%.1f hp=%.1f->%.1f/%.0f%s";
         var12 = new Object[7];
         var12[0] = kind;
         var10004 = var12;
         var10005 = 1;
         if (calibre != null) {
            double it = calibre.doubleValue();
            byte var24 = 1;
            String var21 = "HIT";
            AircraftDamageLog var19 = var10000;
            int $i$a$-let-AircraftDamageLog$hit$1 = 0;
            Locale var16 = Locale.ROOT;
            String var17 = "%.1f";
            Object[] var18 = new Object[]{it};
            String var26 = String.format(var16, var17, Arrays.copyOf(var18, var18.length));
            Intrinsics.checkNotNullExpressionValue(var26, "format(...)");
            String var25 = var26;
            var10000 = var19;
            var10001 = vehicle;
            var10002 = var21;
            var10003 = quiet;
            var10004 = var12;
            var10005 = var24;
            var10006 = var25;
            if (var25 != null) {
               break label31;
            }
         }

         var10006 = "-";
      }

      var10004[var10005] = var10006;
      var12[2] = damage;
      var12[3] = healthBefore;
      var12[4] = vehicle.getHealth();
      var12[5] = vehicle.getMaxHealth();
      var12[6] = accepted ? "" : " REJECTED";
      String var27 = String.format(var10, var11, Arrays.copyOf(var12, var12.length));
      Intrinsics.checkNotNullExpressionValue(var27, "format(...)");
      Object[] var9 = new Object[]{
         "projectile",
         projectile != null ? projectile.getType() : null,
         "kind",
         kind,
         "calibre",
         calibre,
         "damage",
         damage,
         "health_before",
         healthBefore,
         "health_after",
         vehicle.getHealth(),
         "accepted",
         accepted
      };
      var10000.emit(var10001, var10002, var10003, var27, var9);
   }

   @JvmStatic
   @JvmOverloads
   public static final void event(@NotNull VehicleEntity vehicle, @NotNull String event, @NotNull String detail, boolean quiet) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(detail, "detail");
      AircraftDamageLog var10000 = INSTANCE;
      Object[] var4 = new Object[]{"detail", detail};
      var10000.emit(vehicle, event, quiet, detail, var4);
   }

   // $VF: synthetic method
   public static void event$default(VehicleEntity var0, String var1, String var2, boolean var3, int var4, Object var5) {
      if ((var4 & 8) != 0) {
         var3 = false;
      }

      event(var0, var1, var2, var3);
   }

   private final void emit(VehicleEntity vehicle, String event, boolean quiet, String detail, Object... fields) {
      Level var10000 = vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      boolean diagnostics = EliteDiagnostics.isEnabled(var10000);
      if (diagnostics) {
         EliteDiagnostics.record(vehicle, "aircraft_damage_model", event, Arrays.copyOf(fields, fields.length));
      }

      if (diagnostics || !quiet) {
         Mod.LOGGER.info("[Aircraft Damage] {} aircraft={} {}", event, ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()), detail);
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final void event(@NotNull VehicleEntity vehicle, @NotNull String event, @NotNull String detail) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(detail, "detail");
      event$default(vehicle, event, detail, false, 8, null);
   }
}
