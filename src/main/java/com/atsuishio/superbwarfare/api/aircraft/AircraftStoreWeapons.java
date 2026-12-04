package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.DataMap;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.google.common.collect.MapMaker;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.json.Json;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStoreWeapons {
   @NotNull
   public static final AircraftStoreWeapons INSTANCE = new AircraftStoreWeapons();
   @NotNull
   public static final String PREFIX = "AircraftStore:";
   public static final int RELEASE_INTERVAL_TICKS = 2;
   public static final int RELEASE_RPM = 600;
   @NotNull
   private static final Map<VehicleEntity, Map<String, AircraftStoreWeapons.Cached>> cache;

   private AircraftStoreWeapons() {
   }

   private final DefaultGunData withReleaseRate(DefaultGunData profile, int capacity) {
      AircraftStoreWeapons var3 = this;

      AircraftStoreWeapons $this$withReleaseRate_u24lambda_u241;
      try {
         $this$withReleaseRate_u24lambda_u241 = var3;
         int $i$a$_runCatching_AircraftStoreWeapons$withReleaseRate$1 = 0;
         Json json = DataLoader.INSTANCE.getJSON();
         Object var7 = json.decodeFromJsonElement(
            (DeserializationStrategy)DefaultGunData.Companion.serializer(),
            json.encodeToJsonElement((SerializationStrategy)DefaultGunData.Companion.serializer(), profile)
         );
         DefaultGunData $this$withReleaseRate_u24lambda_u241_u24lambda_u240 = (DefaultGunData)var7;
         int $i$a$_apply_AircraftStoreWeapons$withReleaseRate$1$1 = 0;
         $this$withReleaseRate_u24lambda_u241_u24lambda_u240.setRpm(600);
         $this$withReleaseRate_u24lambda_u241_u24lambda_u240.setMagazine(Math.max(1, capacity));
         $this$withReleaseRate_u24lambda_u241_u24lambda_u240.setEmptyReloadTime(0);
         $this$withReleaseRate_u24lambda_u241_u24lambda_u240.setNormalReloadTime(0);
         $this$withReleaseRate_u24lambda_u241 = (AircraftStoreWeapons)((Object)((DefaultGunData)var7));
      } catch (Throwable var10) {
         $this$withReleaseRate_u24lambda_u241 = (AircraftStoreWeapons)((Object)(ResultKt.createFailure(var10)));
      }

      Object var10000;
      if ((($this$withReleaseRate_u24lambda_u241) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$withReleaseRate_u24lambda_u241)).exception : null) == null) {
         var10000 = $this$withReleaseRate_u24lambda_u241;
      } else {
         int $i$a$_getOrElse_AircraftStoreWeapons$withReleaseRate$2 = 0;
         var10000 = profile;
      }

      return (DefaultGunData)var10000;
   }

   @Nullable
   public final String mountId(@NotNull String weapon) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      int $i$a$_takeIf_AircraftStoreWeapons$mountId$1 = 0;
      String var10000 = StringsKt.startsWith(weapon, "AircraftStore:", false) ? weapon : null;
      return var10000 != null ? StringsKt.removePrefix(var10000, "AircraftStore:") : null;
   }

   public final boolean launchable$superbwarfare(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("Category");
      String var2 = var10000 != null ? var10000.getAsString() : null;
      if (var2 != null) {
         switch (var2.hashCode()) {
            case -1499952900:
               if (var2.equals("LASER_GUIDED")) {
                  return true;
               }
               break;
            case -1150626692:
               if (var2.equals("COMMAND_GUIDED")) {
                  return true;
               }
               break;
            case -912900581:
               if (var2.equals("AIR_TO_AIR")) {
                  return store.has("Guidance");
               }
               break;
            case -308208906:
               if (var2.equals("AIR_TO_GROUND")) {
                  return store.has("Guidance");
               }
               break;
            case 2044578:
               if (var2.equals("BOMB")) {
                  return store.has("Bomb");
               }
               break;
            case 327883716:
               if (var2.equals("ANTI_RADIATION")) {
                  return store.has("Guidance");
               }
               break;
            case 1996486869:
               if (var2.equals("CRUISE")) {
                  return store.has("Flight");
               }
         }
      }

      return false;
   }

   @NotNull
   public final List<String> ids(@NotNull VehicleEntity vehicle, int seat, @NotNull List<String> nativeVal) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(nativeVal, "nativeVal");
      JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
      if (var10000 == null) {
         return nativeVal;
      } else {
         JsonObject definition = var10000;
         List var17;
         if (AircraftMissileLaunchers.isWeaponSeat(definition, seat)) {
            Iterable $this$map$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonObject it = (JsonObject)item$iv$iv;
               int $i$a$_map_AircraftStoreWeapons$ids$stores$1 = 0;
               destination$iv$iv.add("AircraftStore:" + it.get("Id").getAsString());
            }

            var17 = (List)destination$iv$iv;
         } else {
            var17 = CollectionsKt.emptyList();
         }

         List stores = var17;
         List pods = AircraftArmamentManager.INSTANCE.gunPodAliases$superbwarfare(vehicle, seat, nativeVal);
         return CollectionsKt.plus(CollectionsKt.plus(nativeVal, stores), pods);
      }
   }

   public final boolean available(@NotNull VehicleEntity vehicle, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      String var10000 = this.mountId(weapon);
      if (var10000 == null) {
         return false;
      } else {
         String mount = var10000;
         JsonObject var5 = AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, mount);
         if (var5 == null) {
            return false;
         } else {
            JsonObject store = var5;
            return this.launchable$superbwarfare(store) && AircraftArmamentManager.INSTANCE.mountRemaining$superbwarfare(vehicle, mount) > 0;
         }
      }
   }

   @Nullable
   public final GunData data(@NotNull VehicleEntity vehicle, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      if (AircraftGunPodGroups.INSTANCE.isAlias(weapon)) {
         return AircraftGunPodGroups.INSTANCE.data(vehicle, weapon);
      } else {
         String var10000 = this.mountId(weapon);
         if (var10000 == null) {
            return null;
         } else {
            String mount = var10000;
            List var39 = AircraftArmamentManager.groupMembers(vehicle, weapon);
            if (var39 == null) {
               return null;
            } else {
               List members = var39;
               JsonObject var40 = AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, mount);
               if (var40 == null) {
                  return null;
               } else {
                  JsonObject store = var40;
                  Iterable entries = members;
                  int cached = 0;

                  for (Object it : entries) {
                     String var11 = (String)it;
                     int $i$a$_sumOfInt_AircraftStoreWeapons$data$capacity$1 = 0;
                     AircraftArmamentManager var41 = AircraftArmamentManager.INSTANCE;
                     String var10002 = INSTANCE.mountId(var11);
                     int var42;
                     if (var10002 == null) {
                        byte var13 = 0;
                        var42 = var13;
                     } else {
                        var42 = var41.mountCapacity$superbwarfare(vehicle, var10002);
                     }

                     int var23 = var42;
                     cached += var23;
                  }

                  Map $this$getOrPut$iv = cache;
                  int $i$f$getOrPut = 0;
                  Object value$iv = $this$getOrPut$iv.get(vehicle);
                  if (value$iv == null) {
                     int $i$a$_getOrPut_AircraftStoreWeapons$data$entries$1 = 0;
                     Object answer$iv = new LinkedHashMap();
                     $this$getOrPut$iv.put(vehicle, answer$iv);
                     var10000 = (String)answer$iv;
                  } else {
                     var10000 = (String)value$iv;
                  }

                  Map entriesx = (Map)var10000;
                  AircraftStoreWeapons.Cached cachedx = (AircraftStoreWeapons.Cached)entriesx.get(weapon);
                  if ((cachedx != null ? cachedx.getStore() : null) != store || (cachedx != null ? cachedx.getCapacity() != cached : true)) {
                     JsonElement var44 = store.get("Category");
                     DefaultGunData var47;
                     if (Intrinsics.areEqual(var44 != null ? var44.getAsString() : null, "COMMAND_GUIDED")) {
                        DataMap var45 = CustomData.GUN_DATA;
                        JsonElement var10001 = store.get("LaunchGunProfile");
                        DefaultGunData var46 = (DefaultGunData)var45.get(var10001 != null ? var10001.getAsString() : null);
                        if (var46 == null) {
                           return null;
                        }

                        value$iv = var46;
                        var47 = this.withReleaseRate((DefaultGunData)value$iv, cached);
                     } else {
                        value$iv = new DefaultGunData();
                        int $i$a$_apply_AircraftStoreWeapons$data$profile$1 = 0;
                        ((DefaultGunData)value$iv).setName(store.get("Name").getAsString());
                        ((DefaultGunData)value$iv).setMagazine(cached);
                        ((DefaultGunData)value$iv).setRpm(600);
                        ((DefaultGunData)value$iv).setProjectileAmount(1);
                        ((DefaultGunData)value$iv).setDefaultFireMode("Semi");
                        var47 = (DefaultGunData)value$iv;
                     }

                     DefaultGunData profile = var47;
                     cachedx = new AircraftStoreWeapons.Cached(
                        store, cached, GunData.Companion.from(new ItemStack((ItemLike)ModItems.VEHICLE_GUN.get()), () -> AircraftStoreWeapons.data$lambda$8(profile))
                     );
                     entriesx.put(weapon, cachedx);
                  }

                  GunData var29 = cachedx.getData();
                  int $i$a$_also_AircraftStoreWeapons$data$2 = 0;
                  var29.vehicleWeaponIdentity = weapon;
                  Iterable var37 = members;
                  int var38 = 0;

                  for (Object var15 : var37) {
                     String it = (String)var15;
                     int $i$a$_sumOfInt_AircraftStoreWeapons$data$2$remaining$1 = 0;
                     AircraftArmamentManager var48 = AircraftArmamentManager.INSTANCE;
                     String var50 = INSTANCE.mountId(it);
                     int var49;
                     if (var50 == null) {
                        byte var19 = 0;
                        var49 = var19;
                     } else {
                        var49 = var48.mountRemaining$superbwarfare(vehicle, var50);
                     }

                     int var20 = var49;
                     var38 += var20;
                  }

                  if (var29.ammo.get() != var38) {
                     var29.ammo.set(var38);
                  }

                  return var29;
               }
            }
         }
      }
   }

   public final void clear() {
      cache.clear();
   }

   private static final DefaultGunData data$lambda$8(DefaultGunData $profile) {
      Intrinsics.checkNotNullParameter($profile, "$profile");
      return $profile;
   }

   static {
      ConcurrentMap var10000 = new MapMaker().weakKeys().makeMap();
      Intrinsics.checkNotNullExpressionValue(var10000, "makeMap(...)");
      cache = var10000;
   }

      private static final class Cached {
      @NotNull
      private final JsonObject store;
      private final int capacity;
      @NotNull
      private final GunData data;

      public Cached(@NotNull JsonObject store, int capacity, @NotNull GunData data) {
         super();
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(data, "data");
         this.store = store;
         this.capacity = capacity;
         this.data = data;
      }

      @NotNull
      public final JsonObject getStore() {
         return this.store;
      }

      public final int getCapacity() {
         return this.capacity;
      }

      @NotNull
      public final GunData getData() {
         return this.data;
      }

      @NotNull
      public final JsonObject component1() {
         return this.store;
      }

      public final int component2() {
         return this.capacity;
      }

      @NotNull
      public final GunData component3() {
         return this.data;
      }

      @NotNull
      public final AircraftStoreWeapons.Cached copy(@NotNull JsonObject store, int capacity, @NotNull GunData data) {
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(data, "data");
         return new AircraftStoreWeapons.Cached(store, capacity, data);
      }

      // $VF: synthetic method
      public static AircraftStoreWeapons.Cached copy$default(AircraftStoreWeapons.Cached var0, JsonObject var1, int var2, GunData var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.store;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.capacity;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.data;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Cached(store=" + this.store + ", capacity=" + this.capacity + ", data=" + this.data + ")";
      }

      @Override
      public int hashCode() {
         int result = this.store.hashCode();
         result = result * 31 + Integer.hashCode(this.capacity);
         return result * 31 + this.data.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreWeapons.Cached var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else {
            return this.capacity != var2.capacity ? false : Intrinsics.areEqual(this.data, var2.data);
         }
      }
   }
}
