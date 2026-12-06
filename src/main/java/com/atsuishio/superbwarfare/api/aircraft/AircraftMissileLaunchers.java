package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftMissileLaunchers {
   @NotNull
   public static final AircraftMissileLaunchers INSTANCE = new AircraftMissileLaunchers();
   @NotNull
   public static final String CATEGORY = "MISSILE_LAUNCHER";
   @NotNull
   public static final String WEAPON_SEAT = "WeaponSeat";
   @NotNull
   public static final String WEAPON_SEATS = "WeaponSeats";

   private AircraftMissileLaunchers() {
   }

   @JvmStatic
   public static final int weaponSeat(@Nullable JsonObject definition) {
      if (definition != null) {
         JsonElement var10000 = definition.get("WeaponSeat");
         if (var10000 != null) {
            JsonElement var1 = var10000;
            int $i$a$_takeIf_AircraftMissileLaunchers$weaponSeat$1 = 0;
            var10000 = var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isNumber() ? var1 : null;
            if (var10000 != null) {
               return RangesKt.coerceIn(var10000.getAsInt(), 0, 31);
            }
         }
      }

      return 0;
   }

   @JvmStatic
   public static final int weaponSeat(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return weaponSeat(AircraftArmamentManager.definition(vehicle));
   }

   @JvmStatic
   @NotNull
   public static final List<Integer> weaponSeats(@Nullable JsonObject definition) {
      int primary;
      List var10000;
      label66: {
         primary = weaponSeat(definition);
         if (definition != null) {
            JsonElement var3 = definition.get("WeaponSeats");
            if (var3 != null) {
               int $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$1 = 0;
               JsonElement var4 = var3.isJsonArray() ? var3 : null;
               if (var4 != null) {
                  JsonArray var5 = var4.getAsJsonArray();
                  if (var5 != null) {
                     Iterable var26 = (Iterable)var5;
                     int $i$f$mapNotNull = 0;
                     var destination$iv$iv = new ArrayList();
                     int $i$f$mapNotNullTo = 0;
                     int $i$f$forEach = 0;

                     for (Object element$iv$iv$iv : var26) {
                        int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                        JsonElement e = (JsonElement)element$iv$iv$iv;
                        int $i$a$_mapNotNull_AircraftMissileLaunchers$weaponSeats$listed$2 = 0;
                        int $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$2$1 = 0;
                        JsonElement var28 = e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e : null;
                        Integer var29;
                        if (var28 != null) {
                           Integer it = var28.getAsInt();
                           $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$2$1 = it.intValue();
                           int $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$2$2 = 0;
                           var29 = (
                                 0 <= $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$2$1
                                    ? $i$a$_takeIf_AircraftMissileLaunchers$weaponSeats$listed$2$1 < 32
                                    : false
                              )
                              ? it
                              : null;
                        } else {
                           var29 = null;
                        }

                        if (var29 != null) {
                           Object it$iv$iv = var29;
                           int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                           destination$iv$iv.add(it$iv$iv);
                        }
                     }

                     var10000 = (List)destination$iv$iv;
                     break label66;
                  }
               }
            }
         }

         var10000 = CollectionsKt.emptyList();
      }

      List listed = var10000;
      return CollectionsKt.distinct(CollectionsKt.plus(CollectionsKt.listOf(primary), listed));
   }

   @JvmStatic
   public static final boolean isWeaponSeat(@Nullable JsonObject definition, int seat) {
      return seat >= 0 && weaponSeats(definition).contains(seat);
   }

   @JvmStatic
   public static final boolean isWeaponSeat(@NotNull VehicleEntity vehicle, int seat) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return isWeaponSeat(AircraftArmamentManager.definition(vehicle), seat);
   }

   @JvmStatic
   public static final int releasingSeat(@Nullable JsonObject definition, int shooterSeat) {
      return isWeaponSeat(definition, shooterSeat) ? shooterSeat : weaponSeat(definition);
   }
}
