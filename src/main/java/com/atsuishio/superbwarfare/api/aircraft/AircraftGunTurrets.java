package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftGunTurrets {
   @NotNull
   public static final AircraftGunTurrets INSTANCE = new AircraftGunTurrets();
   @NotNull
   public static final String CATEGORY = "GUN_TURRET";
   @NotNull
   public static final String DEFAULTS = "DefaultSelections";
   @NotNull
   private static final Set<String> STORE_KEYS;

   private AircraftGunTurrets() {
   }

   @JvmStatic
   public static final boolean isTurret(@Nullable JsonObject store) {
      if (store != null) {
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            JsonElement var1 = var10000;
            int $i$a$_takeIf_AircraftGunTurrets$isTurret$1 = 0;
            var10000 = var1.isJsonPrimitive() ? var1 : null;
            if (var10000 != null) {
               return Intrinsics.areEqual(var10000.getAsString(), "GUN_TURRET");
            }
         }
      }

      return Intrinsics.areEqual(null, "GUN_TURRET");
   }

   public final void validateStore(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      if (isTurret(store)) {
         Set var10000 = store.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
         Set extra = SetsKt.minus(var10000, STORE_KEYS);
         if (!extra.isEmpty()) {
            int $i$a$_require_AircraftGunTurrets$validateStore$1 = 0;
            String var6 = "A GUN_TURRET fit is part of the airframe and carries no " + extra + ".";
            throw new IllegalArgumentException(var6.toString());
         } else {
            boolean var9 = false;
            label36: {
               JsonElement var7 = store.get("Capacity");
               if (var7 != null ? var7.getAsInt() == 1 : false) {
                  JsonElement var8 = store.get("MaxPerPylon");
                  if (var8 != null ? var8.getAsInt() == 1 : false) {
                     var9 = true;
                     break label36;
                  }
               }

               var9 = false;
            }

            if (!var9) {
               int $i$a$_require_AircraftGunTurrets$validateStore$2 = 0;
               String var4 = "A GUN_TURRET fit is one turret: Capacity and MaxPerPylon are 1.";
               throw new IllegalArgumentException(var4.toString());
            }
         }
      }
   }

   @NotNull
   public final Map<String, String> defaults(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      JsonElement var10000 = definition.get("DefaultSelections");
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonElement raw = var10000;
         if (!raw.isJsonObject() || raw.getAsJsonObject().size() > 16) {
            int $i$a$_require_AircraftGunTurrets$defaults$1 = 0;
            String var18 = "DefaultSelections is an object of at most 16 stations.";
            throw new IllegalArgumentException(var18.toString());
         } else {
            Set var21 = raw.getAsJsonObject().entrySet();
            Intrinsics.checkNotNullExpressionValue(var21, "entrySet(...)");
            Iterable $this$associate$iv = var21;
            int $i$f$associate = 0;
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            int $i$f$associateTo = 0;

            for (Object element$iv$iv : $this$associate$iv) {
               Entry var12 = (Entry)element$iv$iv;
               int $i$a$_associate_AircraftGunTurrets$defaults$2 = 0;
               Intrinsics.checkNotNull(var12);
               String station = (String)var12.getKey();
               JsonElement fit = (JsonElement)var12.getValue();
               if (!fit.isJsonPrimitive()
                  || !fit.getAsJsonPrimitive().isString()
                  || fit.getAsString().length() > 128
                  || ResourceLocation.tryParse(fit.getAsString()) == null) {
                  int $i$a$_require_AircraftGunTurrets$defaults$2$1 = 0;
                  String var20 = "DefaultSelections." + station + " is a store id.";
                  throw new IllegalArgumentException(var20.toString());
               }

               Pair var19 = TuplesKt.to(station, fit.getAsString());
               destination$iv$iv.put(var19.getFirst(), var19.getSecond());
            }

            return destination$iv$iv;
         }
      }
   }

   public final void validateArmament(@NotNull JsonObject definition, @NotNull Function1<? super String, JsonObject> stores) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(stores, "stores");
      Iterable $this$associateBy$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         JsonObject var12 = (JsonObject)element$iv$iv;
         int $i$a$_associateBy_AircraftGunTurrets$validateArmament$mounts$1 = 0;
         destination$iv$iv.put(var12.get("Id").getAsString(), element$iv$iv);
      }

      Map mounts = destination$iv$iv;
      Set stations = new LinkedHashSet();

      for (Entry var24 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)destination$iv$iv.entrySet()) {
         String id = (String)var24.getKey();
         JsonObject mount = (JsonObject)var24.getValue();
         JsonArray var10000 = mount.getAsJsonArray("AllowedStores");
         if (var10000 == null) {
            var10000 = new JsonArray();
         }

         Iterable $this$map$iv = (Iterable)var10000;
         int $i$f$map = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            JsonElement element$iv$iv = (JsonElement)item$iv$iv;
            int $i$a$_map_AircraftGunTurrets$validateArmament$allowed$1 = 0;
            destination$iv$ivx.add(element$iv$iv.getAsString());
         }

         List allowed = (List)destination$iv$ivx;
         Iterable $this$filter$iv = allowed;
         int $i$f$filter = 0;
         var destination$iv$ivxx = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            String it = (String)element$iv$iv;
            int $i$a$_filter_AircraftGunTurrets$validateArmament$fits$1 = 0;
            Intrinsics.checkNotNull(it);
            if (isTurret((JsonObject)stores.invoke(it))) {
               destination$iv$ivxx.add(element$iv$iv);
            }
         }

         List fits = (List)destination$iv$ivxx;
         if (!fits.isEmpty()) {
            boolean var62 = false;
            stations.add(id);
            if (fits.size() != allowed.size()) {
               $i$f$filter = 0;
               String var47 = "Turret station " + id + " takes only GUN_TURRET fits, not " + CollectionsKt.minus(allowed, CollectionsKt.toSet(fits)) + ".";
               throw new IllegalArgumentException(var47.toString());
            }

            label112: {
               if (mount.has("Position")) {
                  JsonElement var61 = mount.get("Internal");
                  if (var61 != null ? !var61.getAsBoolean() : true) {
                     var62 = true;
                     break label112;
                  }
               }

               var62 = false;
            }

            if (!var62) {
               $i$f$filter = 0;
               String var45 = "Turret station " + id + " is one external single station.";
               throw new IllegalArgumentException(var45.toString());
            }

            JsonObject nativeVal = mount.getAsJsonObject("NativeWeaponIds");

            for (String fit : (java.lang.Iterable<String>)(fits)) {
               if (nativeVal != null ? !nativeVal.has(fit) : true) {
                  $i$f$filterTo = 0;
                  String var56 = "Turret fit " + fit + " on " + id + " names no guns in NativeWeaponIds.";
                  throw new IllegalArgumentException(var56.toString());
               }
            }
         }
      }

      Map defaults = this.defaults(definition);
      if (!Intrinsics.areEqual(defaults.keySet(), stations)) {
         int $i$a$_require_AircraftGunTurrets$validateArmament$4 = 0;
         String var28 = "DefaultSelections must name exactly the turret stations " + stations + ", not " + defaults.keySet() + ".";
         throw new IllegalArgumentException(var28.toString());
      } else {
         for (Entry var26 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)defaults.entrySet()) {
            String station = (String)var26.getKey();
            String fitx = (String)var26.getValue();
            JsonArray var63 = ((JsonObject)MapsKt.getValue(mounts, station)).getAsJsonArray("AllowedStores");
            Intrinsics.checkNotNullExpressionValue(var63, "getAsJsonArray(...)");
            Iterable var35 = (Iterable)var63;
            int $i$f$any = 0;
            boolean var64;
            if (var35 instanceof Collection && ((Collection)var35).isEmpty()) {
               var64 = false;
            } else {
               Iterator var48 = var35.iterator();

               while (true) {
                  if (!var48.hasNext()) {
                     var64 = false;
                     break;
                  }

                  Object element$iv = var48.next();
                  JsonElement it = (JsonElement)element$iv;
                  int $i$a$_any_AircraftGunTurrets$validateArmament$5 = 0;
                  if (Intrinsics.areEqual(it.getAsString(), fitx)) {
                     var64 = true;
                     break;
                  }
               }
            }

            if (!var64) {
               $i$f$any = 0;
               String var41 = "DefaultSelections." + station + ": " + fitx + " is not one of the station's fits.";
               throw new IllegalArgumentException(var41.toString());
            }
         }
      }
   }

   static {
      String[] var0 = new String[]{"Schema", "Name", "Category", "Capacity", "MaxPerPylon"};
      STORE_KEYS = SetsKt.setOf(var0);
   }
}
