package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class AircraftExternalFuelTanks {
   @NotNull
   public static final AircraftExternalFuelTanks INSTANCE = new AircraftExternalFuelTanks();
   @NotNull
   public static final String CATEGORY = "FUEL_TANK";
   @NotNull
   public static final String KEY = "FuelTank";
   public static final double MAX_CAPACITY_LITRES = 100000.0;
   @NotNull
   public static final String JETTISON_ACTION = "superbwarfare:jettison_stores";
   public static final double AFTERBURNER_SECONDS_PER_1000L = 18.0;
   public static final double MAX_EXTRA_AFTERBURNER_SECONDS = 360.0;
   @NotNull
   private static final Regex RESOURCE_ID = new Regex("[a-z0-9_.-]+:[a-z0-9/._-]+");
   @NotNull
   private static final Set<String> INCOMPATIBLE;

   private AircraftExternalFuelTanks() {
   }

   @JvmStatic
   public static final void validateStore(@NotNull JsonObject store) {
      String var34;
      label157: {
         Intrinsics.checkNotNullParameter(store, "store");
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            JsonElement litres = var10000;
            int $i$a$_takeIf_AircraftExternalFuelTanks$validateStore$category$1 = 0;
            JsonElement var33 = litres.isJsonPrimitive() && litres.getAsJsonPrimitive().isString() ? litres : null;
            if (var33 != null) {
               var34 = var33.getAsString();
               break label157;
            }
         }

         var34 = null;
      }

      String category = var34;
      if (Intrinsics.areEqual(category, "FUEL_TANK") != store.has("FuelTank")) {
         int $i$a$_require_AircraftExternalFuelTanks$validateStore$1 = 0;
         String var16 = "Only FUEL_TANK stores carry a required FuelTank block.";
         throw new IllegalArgumentException(var16.toString());
      } else if (Intrinsics.areEqual(category, "FUEL_TANK")) {
         var $this$none$iv = INCOMPATIBLE;
         int $i$f$none = 0;
         boolean var35;
         if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
            var35 = true;
         } else {
            Iterator var17 = $this$none$iv.iterator();

            while (true) {
               if (!var17.hasNext()) {
                  var35 = true;
                  break;
               }

               Object element$iv = var17.next();
               String p0 = (String)element$iv;
               int $i$a$_none_AircraftExternalFuelTanks$validateStore$2 = 0;
               if (store.has(p0)) {
                  var35 = false;
                  break;
               }
            }
         }

         if (!var35) {
            $i$f$none = 0;
            String var14 = "External fuel tanks cannot carry firing or sensor definitions.";
            throw new IllegalArgumentException(var14.toString());
         } else {
            String[] var10 = new String[]{"Model", "Texture"};

            for (String key : CollectionsKt.listOf(var10)) {
               boolean var37 = false;
               label128: {
                  JsonElement raw = store.get(key);
                  if (raw != null && raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isString() && raw.getAsString().length() <= 128) {
                     Regex var36 = RESOURCE_ID;
                     String var10001 = raw.getAsString();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
                     if (var36.matches(var10001)) {
                        var37 = true;
                        break label128;
                     }
                  }

                  var37 = false;
               }

               if (!var37) {
                  int $i$a$_require_AircraftExternalFuelTanks$validateStore$4 = 0;
                  String var28 = "Fuel tank " + key + " requires a resource ID.";
                  throw new IllegalArgumentException(var28.toString());
               }
            }

            JsonElement var38 = store.get("Capacity");
            if (var38 != null) {
               JsonElement it = var38;
               int $i$a$_let_AircraftExternalFuelTanks$validateStore$5 = 0;
               if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber() || it.getAsBigDecimal().compareTo(BigDecimal.ONE) != 0) {
                  int $i$a$_require_AircraftExternalFuelTanks$validateStore$5$1 = 0;
                  String var30 = "Fuel tank Capacity is one physical item, not an ammunition count.";
                  throw new IllegalArgumentException(var30.toString());
               }
            }

            JsonElement raw = store.get("FuelTank");
            if (!raw.isJsonObject() || !Intrinsics.areEqual(raw.getAsJsonObject().keySet(), SetsKt.setOf("CapacityLitres"))) {
               int $i$a$_require_AircraftExternalFuelTanks$validateStore$6 = 0;
               String var22 = "FuelTank requires only CapacityLitres.";
               throw new IllegalArgumentException(var22.toString());
            } else {
               JsonElement capacity = raw.getAsJsonObject().get("CapacityLitres");
               if (!capacity.isJsonPrimitive() || !capacity.getAsJsonPrimitive().isNumber()) {
                  int $i$a$_require_AircraftExternalFuelTanks$validateStore$7 = 0;
                  String var25 = "CapacityLitres must be numeric.";
                  throw new IllegalArgumentException(var25.toString());
               } else {
                  double litres = capacity.getAsDouble();
                  if (Double.isInfinite(litres) || Double.isNaN(litres) || !(litres > 0.0) || !(litres <= 100000.0)) {
                     int $i$a$_require_AircraftExternalFuelTanks$validateStore$8 = 0;
                     String var32 = "Invalid external fuel capacity.";
                     throw new IllegalArgumentException(var32.toString());
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final double capacityLitres(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      validateStore(store);
      JsonElement var10000 = store.get("Category");
      if (var10000 != null) {
         JsonElement var1 = var10000;
         int $i$a$_takeIf_AircraftExternalFuelTanks$capacityLitres$1 = 0;
         var10000 = var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isString() ? var1 : null;
         if (var10000 != null) {
            return Intrinsics.areEqual(var10000.getAsString(), "FUEL_TANK") ? store.getAsJsonObject("FuelTank").get("CapacityLitres").getAsDouble() : 0.0;
         }
      }

      return Intrinsics.areEqual(null, "FUEL_TANK") ? store.getAsJsonObject("FuelTank").get("CapacityLitres").getAsDouble() : 0.0;
   }

   @JvmStatic
   public static final double carriedCapacityLitres(@NotNull Map<String, JsonObject> storesByMount, @NotNull Map<String, Integer> physicalCountsByMount) {
      Intrinsics.checkNotNullParameter(storesByMount, "storesByMount");
      Intrinsics.checkNotNullParameter(physicalCountsByMount, "physicalCountsByMount");
      var $this$all$iv = physicalCountsByMount.keySet();
      int $i$f$all = 0;
      boolean var10000;
      if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
         var10000 = true;
      } else {
         Iterator var4 = $this$all$iv.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = var4.next();
            String p0 = (String)element$iv;
            int $i$a$_all_AircraftExternalFuelTanks$carriedCapacityLitres$1 = 0;
            if (!storesByMount.containsKey(p0)) {
               var10000 = false;
               break;
            }
         }
      }

      if (!var10000) {
         $i$f$all = 0;
         String var15 = "Tank count refers to an unknown fitted mount.";
         throw new IllegalArgumentException(var15.toString());
      } else {
         double total = 0.0;

         for (Entry var17 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)storesByMount.entrySet()) {
            String mount = (String)var17.getKey();
            JsonObject store = (JsonObject)var17.getValue();
            double litres = capacityLitres(store);
            if (litres != 0.0) {
               Object var25 = physicalCountsByMount.get(mount);
               if (var25 == null) {
                  int $i$a$_requireNotNull_AircraftExternalFuelTanks$carriedCapacityLitres$count$1 = 0;
                  String var24 = "Missing physical tank count for " + mount + ".";
                  throw new IllegalArgumentException(var24.toString());
               }

               int count = ((Number)var25).intValue();
               if (0 <= count ? count >= 33 : true) {
                  int $i$a$_require_AircraftExternalFuelTanks$carriedCapacityLitres$3 = 0;
                  String var22 = "Invalid physical tank count for " + mount + ".";
                  throw new IllegalArgumentException(var22.toString());
               }

               total += litres * count;
               if (Double.isInfinite(total) || Double.isNaN(total)) {
                  int $i$a$_require_AircraftExternalFuelTanks$carriedCapacityLitres$4 = 0;
                  String var20 = "Carried fuel capacity overflow.";
                  throw new IllegalArgumentException(var20.toString());
               }
            }
         }

         return total;
      }
   }

   @JvmStatic
   public static final double extraAfterburnerSeconds(double litres) {
      return !Double.isInfinite(litres) && !Double.isNaN(litres) && !(litres <= 0.0) ? RangesKt.coerceIn(litres / 1000.0 * 18.0, 0.0, 360.0) : 0.0;
   }

   @JvmStatic
   public static final double fuelBurnMultiplier(double litres) {
      if (!Double.isInfinite(litres) && !Double.isNaN(litres) && !(litres <= 0.0)) {
         double factor = RangesKt.coerceAtMost(litres / 2500.0, 1.5);
         return 1.0 / (1.0 + factor);
      } else {
         return 1.0;
      }
   }

   @JvmStatic
   public static final double carriedLitres(
      @NotNull JsonObject definition,
      @NotNull Function1<? super String, String> selections,
      @NotNull Function1<? super String, JsonObject> store,
      @NotNull Function1<? super Vec3, Boolean> detached
   ) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(detached, "detached");
      LinkedHashMap storesByMount = new LinkedHashMap();
      LinkedHashMap countsByMount = new LinkedHashMap();

      for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
         String mountId = mount.get("Id").getAsString();
         Intrinsics.checkNotNull(mountId);
         String var10000 = (String)((kotlin.jvm.functions.Function1)selections).invoke(mountId);
         if (var10000 != null) {
            String id = var10000;
            JsonArray var29 = mount.getAsJsonArray("AllowedStores");
            boolean var31;
            if (var29 != null) {
               Iterable $this$none$iv = (Iterable)var29;
               int $i$f$none = 0;
               boolean var30;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var30 = true;
               } else {
                  Iterator $this$count$iv = $this$none$iv.iterator();

                  while (true) {
                     if (!$this$count$iv.hasNext()) {
                        var30 = true;
                        break;
                     }

                     Object element$iv = $this$count$iv.next();
                     JsonElement it = (JsonElement)element$iv;
                     int $i$a$_none_AircraftExternalFuelTanks$carriedLitres$1 = 0;
                     if (Intrinsics.areEqual(it.getAsString(), id)) {
                        var30 = false;
                        break;
                     }
                  }
               }

               var31 = !var30;
            } else {
               var31 = false;
            }

            if (var31) {
               JsonObject var32 = (JsonObject)((kotlin.jvm.functions.Function1)store).invoke(id);
               if (var32 != null) {
                  JsonObject fitted;
                  label92: {
                     fitted = var32;
                     JsonElement var33 = fitted.get("Category");
                     if (var33 != null) {
                        JsonElement var22 = var33;
                        int $i$a$_takeIf_AircraftExternalFuelTanks$carriedLitres$2 = 0;
                        JsonElement var34 = var22.isJsonPrimitive() && var22.getAsJsonPrimitive().isString() ? var22 : null;
                        if (var34 != null) {
                           var10000 = var34.getAsString();
                           break label92;
                        }
                     }

                     var10000 = null;
                  }

                  if (Intrinsics.areEqual(var10000, "FUEL_TANK")) {
                     List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
                     var $this$count$iv = AircraftArmamentRegistry.INSTANCE.storePositions(mount, fitted);
                     int $i$f$count = 0;
                     int var36;
                     if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
                        var36 = 0;
                     } else {
                        int count$iv = 0;

                        for (Object element$iv : $this$count$iv) {
                           int it = ((Number)element$iv).intValue();
                           int $i$a$_count_AircraftExternalFuelTanks$carriedLitres$intact$1 = 0;
                           if (!(Boolean)((kotlin.jvm.functions.Function1)detached).invoke(positions.get(it))) {
                              if (++count$iv < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        var36 = count$iv;
                     }

                     int intact = var36;
                     if (intact > 0) {
                        storesByMount.put(mountId, fitted);
                        Integer var25 = intact;
                        countsByMount.put(mountId, var25);
                     }
                  }
               }
            }
         }
      }

      return storesByMount.isEmpty() ? 0.0 : carriedCapacityLitres(storesByMount, countsByMount);
   }

   static {
      String[] var0 = new String[]{
         "Guidance",
         "TargetingPod",
         "ElectronicSupport",
         "CommandGuidance",
         "Flight",
         "Bomb",
         "ProjectileProfile",
         "LaunchGunProfile",
         "GunProfile",
         "AmmoItem",
         "Damage",
         "BlastDamage",
         "BlastRadius",
         "EnergyCost",
         "FireRate",
         "AnyPylon"
      };
      INCOMPATIBLE = SetsKt.setOf(var0);
   }
}
