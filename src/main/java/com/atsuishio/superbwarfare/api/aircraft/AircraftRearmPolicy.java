package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftRearmPolicy {
   @NotNull
   public static final AircraftRearmPolicy INSTANCE = new AircraftRearmPolicy();
   public static final int INTEGRATED_GUN_RELOAD_TICKS = 1200;
   public static final int REARM_DURATION_TICKS = 300;
   public static final int PARTIAL_CONFIRM_WINDOW_TICKS = 200;
   public static final double MAX_STOPPED_HORIZ_SPEED = 0.05;
   public static final double MAX_STOPPED_VERT_SPEED = 0.1;
   @NotNull
   private static final List<String> NON_GUN_TOKENS;
   @NotNull
   private static final List<String> NON_GUN_PROJECTILE_TOKENS;

   private AircraftRearmPolicy() {
   }

   @JvmStatic
   public static final boolean isStoppedOnGround(boolean onGround, double dx, double dy, double dz) {
      if (!onGround) {
         return false;
      } else {
         return !Double.isInfinite(dx) && !Double.isNaN(dx) && !Double.isInfinite(dy) && !Double.isNaN(dy) && !Double.isInfinite(dz) && !Double.isNaN(dz)
            ? dx * dx + dz * dz <= 0.0025000000000000005 && Math.abs(dy) <= 0.1
            : false;
      }
   }

   @JvmStatic
   public static final boolean isStoppedOnGround(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return vehicle.isAlive()
         && !vehicle.isWreck()
         && !vehicle.isRemoved()
         && isStoppedOnGround(vehicle.onGround(), vehicle.getDeltaMovement().x, vehicle.getDeltaMovement().y, vehicle.getDeltaMovement().z);
   }

   @JvmStatic
   public static final boolean isIntegratedAircraftGun(
      boolean isAircraft,
      @Nullable String weaponName,
      @NotNull Collection<String> builtInWeapons,
      @NotNull Collection<String> suspendedWeapons,
      @NotNull Collection<String> gunPodChannels,
      @NotNull Collection<String> turretChannels,
      boolean isNativeGunChannel
   ) {
      Intrinsics.checkNotNullParameter(builtInWeapons, "builtInWeapons");
      Intrinsics.checkNotNullParameter(suspendedWeapons, "suspendedWeapons");
      Intrinsics.checkNotNullParameter(gunPodChannels, "gunPodChannels");
      Intrinsics.checkNotNullParameter(turretChannels, "turretChannels");
      if (isAircraft) {
         CharSequence var7 = weaponName;
         if (var7 != null && !StringsKt.isBlank(var7)) {
            if (AircraftStoreWeapons.INSTANCE.mountId(weaponName) != null) {
               return false;
            }

            if (AircraftGunPodGroups.INSTANCE.isAlias(weaponName)) {
               return false;
            }

            if (gunPodChannels.contains(weaponName)) {
               return false;
            }

            if (builtInWeapons.contains(weaponName)) {
               return true;
            }

            if (turretChannels.contains(weaponName)) {
               return true;
            }

            if (suspendedWeapons.contains(weaponName)) {
               return false;
            }

            return isNativeGunChannel;
         }
      }

      return false;
   }

   // $VF: synthetic method
   public static boolean isIntegratedAircraftGun$default(
      boolean var0, String var1, Collection var2, Collection var3, Collection var4, Collection var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 64) != 0) {
         var6 = true;
      }

      return isIntegratedAircraftGun(var0, var1, var2, var3, var4, var5, var6);
   }

   @JvmStatic
   public static final boolean isIntegratedAircraftGun(@NotNull VehicleEntity vehicle, @Nullable String weaponName, @Nullable GunData data) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         return false;
      } else {
         CharSequence _wpnCs = weaponName;
         if (_wpnCs == null || StringsKt.isBlank(_wpnCs)) {
            return false;
         } else if (AircraftStoreWeapons.INSTANCE.mountId(weaponName) == null && !AircraftGunPodGroups.INSTANCE.isAlias(weaponName)) {
            List var27;
            JsonObject def;
            label84: {
               def = AircraftArmamentManager.definition(vehicle);
               if (def != null) {
                  JsonArray var10000 = def.getAsJsonArray("BuiltInWeapons");
                  if (var10000 != null) {
                     Iterable $this$map$iv = (Iterable)var10000;
                     int $i$f$map = 0;
                     var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                     int $i$f$mapTo = 0;

                     for (Object item$iv$iv : $this$map$iv) {
                        JsonElement item$iv$ivx = (JsonElement)item$iv$iv;
                        int $i$a$_map_AircraftRearmPolicy$isIntegratedAircraftGun$builtIn$1 = 0;
                        destination$iv$iv.add(item$iv$ivx.getAsString());
                     }

                     var27 = (List)destination$iv$iv;
                     break label84;
                  }
               }

               var27 = null;
            }

            if (var27 == null) {
               var27 = CollectionsKt.emptyList();
            }

            List builtIn;
            label72: {
               builtIn = var27;
               if (def != null) {
                  JsonArray var28 = def.getAsJsonArray("SuspendedWeapons");
                  if (var28 != null) {
                     Iterable $this$map$iv = (Iterable)var28;
                     int $i$f$map = 0;
                     var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                     int $i$f$mapTo = 0;

                     for (Object item$iv$iv : $this$map$iv) {
                        JsonElement var26 = (JsonElement)item$iv$iv;
                        int $i$a$_map_AircraftRearmPolicy$isIntegratedAircraftGun$suspended$1 = 0;
                        destination$iv$iv.add(var26.getAsString());
                     }

                     var27 = (List)destination$iv$iv;
                     break label72;
                  }
               }

               var27 = null;
            }

            if (var27 == null) {
               var27 = CollectionsKt.emptyList();
            }

            List suspended = var27;
            List gunPods = AircraftArmamentManager.INSTANCE.gunPodChannels$superbwarfare(vehicle, false);
            Set turrets = INSTANCE.turretWeaponChannels(vehicle, def);
            boolean var30;
            if (def != null && !builtIn.contains(weaponName) && !turrets.contains(weaponName) && !suspended.contains(weaponName)) {
               GunData var31 = data;
               if (data == null) {
                  var31 = vehicle.getGunDataMap().get(weaponName);
               }

               var30 = INSTANCE.isNativeBulletOrAutocannon$superbwarfare(var31, weaponName);
            } else if (def == null) {
               GunData var10001 = data;
               if (data == null) {
                  var10001 = vehicle.getGunDataMap().get(weaponName);
               }

               var30 = INSTANCE.isNativeBulletOrAutocannon$superbwarfare(var10001, weaponName);
            } else {
               var30 = true;
            }

            boolean isGunChannel = var30;
            return isIntegratedAircraftGun(true, weaponName, builtIn, suspended, gunPods, turrets, isGunChannel);
         } else {
            return false;
         }
      }
   }

   // $VF: synthetic method
   public static boolean isIntegratedAircraftGun$default(VehicleEntity var0, String var1, GunData var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = null;
      }

      return isIntegratedAircraftGun(var0, var1, var2);
   }

   private final Set<String> turretWeaponChannels(VehicleEntity vehicle, JsonObject def) {
      if (def == null) {
         return SetsKt.emptySet();
      } else {
         LinkedHashSet out = new LinkedHashSet();

         for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(def)) {
            JsonElement var10000 = mount.get("Id");
            if (var10000 != null) {
               String var9 = var10000.getAsString();
               if (var9 != null) {
                  String id = var9;
                  String var10 = AircraftArmamentManager.INSTANCE.equippedStoreId$superbwarfare(vehicle, id);
                  if (var10 != null) {
                     String storeId = var10;
                     JsonObject var11 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
                     if (var11 != null) {
                        JsonObject store = var11;
                        var10000 = store.get("Category");
                        if (Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "GUN_TURRET")) {
                           out.addAll(AircraftArmamentManager.INSTANCE.nativeWeapons$superbwarfare(mount, storeId));
                        }
                     }
                  }
               }
            }
         }

         return out;
      }
   }

   public final boolean isNativeBulletOrAutocannon$superbwarfare(@Nullable GunData data, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      Locale var10000 = Locale.ROOT;
      Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
      String var18 = weaponName.toLowerCase(var10000);
      Intrinsics.checkNotNullExpressionValue(var18, "toLowerCase(...)");
      String lower = var18;
      var $this$any$iv = NON_GUN_TOKENS;
      int $i$f$any = 0;
      boolean var19;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var19 = false;
      } else {
         Iterator $i$f$anyx = $this$any$iv.iterator();

         while (true) {
            if (!$i$f$anyx.hasNext()) {
               var19 = false;
               break;
            }

            Object element$iv = $i$f$anyx.next();
            String it = (String)element$iv;
            int $i$a$_any_AircraftRearmPolicy$isNativeBulletOrAutocannon$1 = 0;
            if (StringsKt.contains(lower, it, false)) {
               var19 = true;
               break;
            }
         }
      }

      if (var19) {
         return false;
      } else {
         String var22 = null;
         label52: {
            if (data != null) {
               ProjectileInfo var20 = data.get(GunProp.PROJECTILE);
               if (var20 != null) {
                  String var21 = var20.getItemId();
                  if (var21 != null) {
                     String var14 = var21;
                     var10000 = Locale.ROOT;
                     Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
                     var22 = var14.toLowerCase(var10000);
                     Intrinsics.checkNotNullExpressionValue(var22, "toLowerCase(...)");
                     break label52;
                  }
               }
            }

            var22 = null;
         }

         if (var22 == null) {
            var22 = "";
         }

         String projectileId = var22;
         var $this$any$ivx = NON_GUN_PROJECTILE_TOKENS;
         int $i$f$anyx = 0;
         boolean var24;
         if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
            var24 = false;
         } else {
            Iterator var15 = $this$any$ivx.iterator();

            while (true) {
               if (!var15.hasNext()) {
                  var24 = false;
                  break;
               }

               Object element$iv = var15.next();
               String it = (String)element$iv;
               int $i$a$_any_AircraftRearmPolicy$isNativeBulletOrAutocannon$2 = 0;
               if (StringsKt.contains(projectileId, it, false)) {
                  var24 = true;
                  break;
               }
            }
         }

         return !var24;
      }
   }

   @JvmStatic
   public static final boolean canInAirReload(@Nullable Object shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      VehicleEntity var10000 = shooter instanceof VehicleEntity ? (VehicleEntity)shooter : null;
      if ((shooter instanceof VehicleEntity ? (VehicleEntity)shooter : null) == null) {
         return true;
      } else {
         VehicleEntity vehicle = var10000;
         return !AircraftCountermeasures.Companion.isAircraft(vehicle) ? true : isIntegratedAircraftGun(vehicle, data.vehicleWeaponIdentity, data);
      }
   }

   @JvmStatic
   @Nullable
   public static final Integer reloadDurationOverrideTicks(@Nullable Object shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      VehicleEntity var10000 = shooter instanceof VehicleEntity ? (VehicleEntity)shooter : null;
      if ((shooter instanceof VehicleEntity ? (VehicleEntity)shooter : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         if (!AircraftCountermeasures.Companion.isAircraft(vehicle)) {
            return null;
         } else {
            return !isIntegratedAircraftGun(vehicle, data.vehicleWeaponIdentity, data) ? null : 1200;
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final AircraftRearmPolicy.Plan plan(
      @NotNull List<AircraftRearmPolicy.DemandLine> lines, @NotNull Map<String, Integer> availableItems, boolean exempt
   ) {
      Intrinsics.checkNotNullParameter(lines, "lines");
      Intrinsics.checkNotNullParameter(availableItems, "availableItems");
      Iterable $this$filter$iv = lines;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftRearmPolicy.DemandLine it = (AircraftRearmPolicy.DemandLine)element$iv$iv;
         int $i$a$_filter_AircraftRearmPolicy$plan$activeLines$1 = 0;
         if (it.getUnitsMissing() > 0 || it.getFreePylonRestore()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List activeLines = (List)destination$iv$iv;
      if (activeLines.isEmpty()) {
         return new AircraftRearmPolicy.Plan(
            AircraftRearmPolicy.Outcome.UP_TO_DATE, MapsKt.emptyMap(), CollectionsKt.emptyList(), CollectionsKt.emptyList(), MapsKt.emptyMap()
         );
      } else if (exempt) {
         Iterable $this$map$iv = activeLines;
         int $i$f$map = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftRearmPolicy.DemandLine var55 = (AircraftRearmPolicy.DemandLine)item$iv$iv;
            int $i$a$_map_AircraftRearmPolicy$plan$allocs$1 = 0;
            destination$iv$ivx.add(new AircraftRearmPolicy.AllocatedLine(var55, var55.getUnitsMissing(), 0));
         }

         List allocs = (List)destination$iv$ivx;
         return new AircraftRearmPolicy.Plan(AircraftRearmPolicy.Outcome.FULL, MapsKt.emptyMap(), CollectionsKt.emptyList(), allocs, MapsKt.emptyMap());
      } else {
         LinkedHashMap totalRequired = new LinkedHashMap();

         for (AircraftRearmPolicy.DemandLine line : (java.lang.Iterable<AircraftRearmPolicy.DemandLine>)(activeLines)) {
            String var10000 = line.getAmmoItemId();
            if (var10000 != null) {
               String item = var10000;
               $i$f$filterTo = line.getItemsNeeded();
               if ($i$f$filterTo > 0) {
                  totalRequired.merge(item, $i$f$filterTo, (_m0, _m1) -> ((Number)_m0).intValue() + ((Number)_m1).intValue());
               }
            }
         }

         Map $this$mapNotNull$iv = totalRequired;
         int $i$f$mapNotNull = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Entry element$iv$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$mapNotNull$iv.entrySet()) {
            int $i$a$_forEach_MapsKt___MapsKt$mapNotNullTo$1$iv$iv = 0;
            int $i$a$_mapNotNull_AircraftRearmPolicy$plan$shortfalls$1 = 0;
            String item = (String)element$iv$iv$iv.getKey();
            int need = ((Number)element$iv$iv$iv.getValue()).intValue();
            Integer var63 = (Integer)availableItems.get(item);
            int have = RangesKt.coerceAtLeast(var63 != null ? var63 : 0, 0);
            AircraftRearmPolicy.Shortfall var64 = have >= need ? null : new AircraftRearmPolicy.Shortfall(item, need, have);
            if (var64 != null) {
               Object it$iv$iv = var64;
               int $i$a$_let_MapsKt___MapsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$ivx.add(it$iv$iv);
            }
         }

         List shortfalls = (List)destination$iv$ivx;
         LinkedHashMap pool = new LinkedHashMap();

         for (Entry var38 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)availableItems.entrySet()) {
            String item = (String)var38.getKey();
            $i$f$mapNotNullTo = ((Number)var38.getValue()).intValue();
            if ($i$f$mapNotNullTo > 0) {
               Integer var53 = $i$f$mapNotNullTo;
               pool.put(item, var53);
            }
         }

         destination$iv$iv = new ArrayList(activeLines.size());
         LinkedHashMap consume = new LinkedHashMap();
         boolean anyProgress = false;

         for (AircraftRearmPolicy.DemandLine linex : (java.lang.Iterable<AircraftRearmPolicy.DemandLine>)(activeLines)) {
            String item = linex.getAmmoItemId();
            if (item != null && linex.getItemsNeeded() != 0) {
               int freeUnits = Math.min(linex.getUnitsMissing(), RangesKt.coerceAtLeast(linex.getFreeVirtualUnits(), 0));
               int remainingUnits = RangesKt.coerceAtLeast(linex.getUnitsMissing() - freeUnits, 0);
               Integer var65 = (Integer)pool.get(item);
               int haveItems = RangesKt.coerceAtLeast(var65 != null ? var65 : 0, 0);
               int step = RangesKt.coerceAtLeast(linex.getUnitsPerItem(), 1);
               int maxItemsUseful = (int)Math.ceil((double)remainingUnits / step);
               int takeItems = Math.min(haveItems, maxItemsUseful);
               int addedUnits = Math.min(remainingUnits, takeItems * step);
               int totalRestored = freeUnits + addedUnits;
               if (takeItems > 0) {
                  pool.put(item, haveItems - takeItems);
                  consume.merge(item, takeItems, (_m0, _m1) -> ((Number)_m0).intValue() + ((Number)_m1).intValue());
               }

               if (totalRestored > 0 || linex.getFreePylonRestore()) {
                  destination$iv$iv.add(new AircraftRearmPolicy.AllocatedLine(linex, totalRestored, takeItems));
                  anyProgress = true;
               }
            } else {
               destination$iv$iv.add(new AircraftRearmPolicy.AllocatedLine(linex, linex.getUnitsMissing(), 0));
               if (linex.getUnitsMissing() > 0 || linex.getFreePylonRestore()) {
                  anyProgress = true;
               }
            }
         }

         AircraftRearmPolicy.Outcome outcome = shortfalls.isEmpty()
            ? AircraftRearmPolicy.Outcome.FULL
            : (anyProgress ? AircraftRearmPolicy.Outcome.PARTIAL : AircraftRearmPolicy.Outcome.NONE);
         return new AircraftRearmPolicy.Plan(outcome, totalRequired, shortfalls, (List<AircraftRearmPolicy.AllocatedLine>)destination$iv$iv, consume);
      }
   }

   @JvmStatic
   @NotNull
   public static final String formatMissing(@NotNull List<AircraftRearmPolicy.Shortfall> shortfalls, @NotNull Function1<? super String, String> nameLookup) {
      Intrinsics.checkNotNullParameter(shortfalls, "shortfalls");
      Intrinsics.checkNotNullParameter(nameLookup, "nameLookup");
      return CollectionsKt.joinToString((Iterable)shortfalls, ", ", "", "", -1, "...", _a0 -> AircraftRearmPolicy.formatMissing$lambda$9(nameLookup, (AircraftRearmPolicy.Shortfall)_a0));
   }

   @JvmStatic
   @NotNull
   public static final String partialPromptMessage(@NotNull String keyLabel) {
      Intrinsics.checkNotNullParameter(keyLabel, "keyLabel");
      CharSequence var2 = keyLabel;
      Object var10000;
      if (StringsKt.isBlank(var2)) {
         int $i$a$_ifBlank_AircraftRearmPolicy$partialPromptMessage$clean$1 = 0;
         var10000 = "F";
      } else {
         var10000 = var2;
      }

      String clean = (String)var10000;
      return "Partial re-arm possible. Press [" + clean + "] again to partially load your munitions.";
   }

   private static final Integer plan$lambda$6(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

   private static final Integer plan$lambda$8(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

   private static final CharSequence formatMissing$lambda$9(Function1 $nameLookup, AircraftRearmPolicy.Shortfall s) {
      Intrinsics.checkNotNullParameter($nameLookup, "$nameLookup");
      Intrinsics.checkNotNullParameter(s, "s");
      String name = (String)$nameLookup.invoke(s.getAmmoItemId());
      return s.getHave() > 0 ? s.getNeeded() + "× " + name + " (have " + s.getHave() + ")" : s.getNeeded() + "× " + name;
   }

   static {
      String[] var0 = new String[]{
         "rocket",
         "missile",
         "bomb",
         "hydra",
         "zuni",
         "ffar",
         "atgm",
         "torpedo",
         "pod",
         "agm",
         "aim",
         "mk8",
         "fab",
         "s5",
         "s8",
         "s13",
         "s24",
         "s25",
         "mighty_mouse",
         "sneb"
      };
      NON_GUN_TOKENS = CollectionsKt.listOf(var0);
      var0 = new String[]{"rocket", "missile", "bomb", "agm", "torpedo", "atgm", "wire_guide", "tv_rocket"};
      NON_GUN_PROJECTILE_TOKENS = CollectionsKt.listOf(var0);
   }

      public static final class AllocatedLine {
      @NotNull
      private final AircraftRearmPolicy.DemandLine line;
      private final int unitsToRestore;
      private final int itemsToConsume;

      public AllocatedLine(@NotNull AircraftRearmPolicy.DemandLine line, int unitsToRestore, int itemsToConsume) {
         super();
         Intrinsics.checkNotNullParameter(line, "line");
         this.line = line;
         this.unitsToRestore = unitsToRestore;
         this.itemsToConsume = itemsToConsume;
      }

      @NotNull
      public final AircraftRearmPolicy.DemandLine getLine() {
         return this.line;
      }

      public final int getUnitsToRestore() {
         return this.unitsToRestore;
      }

      public final int getItemsToConsume() {
         return this.itemsToConsume;
      }

      @NotNull
      public final AircraftRearmPolicy.DemandLine component1() {
         return this.line;
      }

      public final int component2() {
         return this.unitsToRestore;
      }

      public final int component3() {
         return this.itemsToConsume;
      }

      @NotNull
      public final AircraftRearmPolicy.AllocatedLine copy(@NotNull AircraftRearmPolicy.DemandLine line, int unitsToRestore, int itemsToConsume) {
         Intrinsics.checkNotNullParameter(line, "line");
         return new AircraftRearmPolicy.AllocatedLine(line, unitsToRestore, itemsToConsume);
      }

      // $VF: synthetic method
      public static AircraftRearmPolicy.AllocatedLine copy$default(
         AircraftRearmPolicy.AllocatedLine var0, AircraftRearmPolicy.DemandLine var1, int var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.line;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.unitsToRestore;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.itemsToConsume;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "AllocatedLine(line=" + this.line + ", unitsToRestore=" + this.unitsToRestore + ", itemsToConsume=" + this.itemsToConsume + ")";
      }

      @Override
      public int hashCode() {
         int result = this.line.hashCode();
         result = result * 31 + Integer.hashCode(this.unitsToRestore);
         return result * 31 + Integer.hashCode(this.itemsToConsume);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRearmPolicy.AllocatedLine var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.line, var2.line)) {
            return false;
         } else {
            return this.unitsToRestore != var2.unitsToRestore ? false : this.itemsToConsume == var2.itemsToConsume;
         }
      }
   }

      public static final class DemandLine {
      @NotNull
      private final String id;
      @NotNull
      private final AircraftRearmPolicy.LineKind kind;
      private final int unitsMissing;
      @Nullable
      private final String ammoItemId;
      private final int unitsPerItem;
      private final int freeVirtualUnits;
      private final boolean freePylonRestore;

      public DemandLine(
         @NotNull String id,
         @NotNull AircraftRearmPolicy.LineKind kind,
         int unitsMissing,
         @Nullable String ammoItemId,
         int unitsPerItem,
         int freeVirtualUnits,
         boolean freePylonRestore
      ) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(kind, "kind");
         this.id = id;
         this.kind = kind;
         this.unitsMissing = unitsMissing;
         this.ammoItemId = ammoItemId;
         this.unitsPerItem = unitsPerItem;
         this.freeVirtualUnits = freeVirtualUnits;
         this.freePylonRestore = freePylonRestore;
      }

      // $VF: synthetic method
      public DemandLine(
         String var1, AircraftRearmPolicy.LineKind var2, int var3, String var4, int var5, int var6, boolean var7, int var8, DefaultConstructorMarker var9
      ) {
      this(var1, var2, var3, var4, ((var8 & 16) != 0 ? (1) : var5), ((var8 & 32) != 0 ? (0) : var6), ((var8 & 64) != 0 ? (false) : var7));
   }

      @NotNull
      public final String getId() {
         return this.id;
      }

      @NotNull
      public final AircraftRearmPolicy.LineKind getKind() {
         return this.kind;
      }

      public final int getUnitsMissing() {
         return this.unitsMissing;
      }

      @Nullable
      public final String getAmmoItemId() {
         return this.ammoItemId;
      }

      public final int getUnitsPerItem() {
         return this.unitsPerItem;
      }

      public final int getFreeVirtualUnits() {
         return this.freeVirtualUnits;
      }

      public final boolean getFreePylonRestore() {
         return this.freePylonRestore;
      }

      public final int getItemsNeeded() {
         if (this.ammoItemId == null) {
            return 0;
         } else {
            int netUnits = RangesKt.coerceAtLeast(this.unitsMissing - this.freeVirtualUnits, 0);
            if (netUnits <= 0) {
               return 0;
            } else {
               int step = RangesKt.coerceAtLeast(this.unitsPerItem, 1);
               return (int)Math.ceil((double)netUnits / step);
            }
         }
      }

      @NotNull
      public final String component1() {
         return this.id;
      }

      @NotNull
      public final AircraftRearmPolicy.LineKind component2() {
         return this.kind;
      }

      public final int component3() {
         return this.unitsMissing;
      }

      @Nullable
      public final String component4() {
         return this.ammoItemId;
      }

      public final int component5() {
         return this.unitsPerItem;
      }

      public final int component6() {
         return this.freeVirtualUnits;
      }

      public final boolean component7() {
         return this.freePylonRestore;
      }

      @NotNull
      public final AircraftRearmPolicy.DemandLine copy(
         @NotNull String id,
         @NotNull AircraftRearmPolicy.LineKind kind,
         int unitsMissing,
         @Nullable String ammoItemId,
         int unitsPerItem,
         int freeVirtualUnits,
         boolean freePylonRestore
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(kind, "kind");
         return new AircraftRearmPolicy.DemandLine(id, kind, unitsMissing, ammoItemId, unitsPerItem, freeVirtualUnits, freePylonRestore);
      }

      // $VF: synthetic method
      public static AircraftRearmPolicy.DemandLine copy$default(
         AircraftRearmPolicy.DemandLine var0,
         String var1,
         AircraftRearmPolicy.LineKind var2,
         int var3,
         String var4,
         int var5,
         int var6,
         boolean var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.kind;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.unitsMissing;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.ammoItemId;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.unitsPerItem;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.freeVirtualUnits;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.freePylonRestore;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "DemandLine(id="
            + this.id
            + ", kind="
            + this.kind
            + ", unitsMissing="
            + this.unitsMissing
            + ", ammoItemId="
            + this.ammoItemId
            + ", unitsPerItem="
            + this.unitsPerItem
            + ", freeVirtualUnits="
            + this.freeVirtualUnits
            + ", freePylonRestore="
            + this.freePylonRestore
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + this.kind.hashCode();
         result = result * 31 + Integer.hashCode(this.unitsMissing);
         result = result * 31 + (this.ammoItemId == null ? 0 : this.ammoItemId.hashCode());
         result = result * 31 + Integer.hashCode(this.unitsPerItem);
         result = result * 31 + Integer.hashCode(this.freeVirtualUnits);
         return result * 31 + Boolean.hashCode(this.freePylonRestore);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRearmPolicy.DemandLine var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (this.kind != var2.kind) {
            return false;
         } else if (this.unitsMissing != var2.unitsMissing) {
            return false;
         } else if (!Intrinsics.areEqual(this.ammoItemId, var2.ammoItemId)) {
            return false;
         } else if (this.unitsPerItem != var2.unitsPerItem) {
            return false;
         } else {
            return this.freeVirtualUnits != var2.freeVirtualUnits ? false : this.freePylonRestore == var2.freePylonRestore;
         }
      }
   }

      public static enum LineKind {
      PYLON_STORE,
      GUN_MAGAZINE,
      FLARES,
      CHAFF;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AircraftRearmPolicy.LineKind> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftRearmPolicy.LineKind[] $values() {
         return new AircraftRearmPolicy.LineKind[]{PYLON_STORE, GUN_MAGAZINE, FLARES, CHAFF};
      }
   }

      public static enum Outcome {
      UP_TO_DATE,
      FULL,
      PARTIAL,
      NONE;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<AircraftRearmPolicy.Outcome> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftRearmPolicy.Outcome[] $values() {
         return new AircraftRearmPolicy.Outcome[]{UP_TO_DATE, FULL, PARTIAL, NONE};
      }
   }

      public static final class Plan {
      @NotNull
      private final AircraftRearmPolicy.Outcome outcome;
      @NotNull
      private final Map<String, Integer> totalRequired;
      @NotNull
      private final List<AircraftRearmPolicy.Shortfall> shortfalls;
      @NotNull
      private final List<AircraftRearmPolicy.AllocatedLine> allocations;
      @NotNull
      private final Map<String, Integer> itemsToConsume;

      public Plan(
         @NotNull AircraftRearmPolicy.Outcome outcome,
         @NotNull Map<String, Integer> totalRequired,
         @NotNull List<AircraftRearmPolicy.Shortfall> shortfalls,
         @NotNull List<AircraftRearmPolicy.AllocatedLine> allocations,
         @NotNull Map<String, Integer> itemsToConsume
      ) {
         super();
         Intrinsics.checkNotNullParameter(outcome, "outcome");
         Intrinsics.checkNotNullParameter(totalRequired, "totalRequired");
         Intrinsics.checkNotNullParameter(shortfalls, "shortfalls");
         Intrinsics.checkNotNullParameter(allocations, "allocations");
         Intrinsics.checkNotNullParameter(itemsToConsume, "itemsToConsume");
         this.outcome = outcome;
         this.totalRequired = totalRequired;
         this.shortfalls = shortfalls;
         this.allocations = allocations;
         this.itemsToConsume = itemsToConsume;
      }

      @NotNull
      public final AircraftRearmPolicy.Outcome getOutcome() {
         return this.outcome;
      }

      @NotNull
      public final Map<String, Integer> getTotalRequired() {
         return this.totalRequired;
      }

      @NotNull
      public final List<AircraftRearmPolicy.Shortfall> getShortfalls() {
         return this.shortfalls;
      }

      @NotNull
      public final List<AircraftRearmPolicy.AllocatedLine> getAllocations() {
         return this.allocations;
      }

      @NotNull
      public final Map<String, Integer> getItemsToConsume() {
         return this.itemsToConsume;
      }

      public final boolean getNeedsWork() {
         return this.outcome != AircraftRearmPolicy.Outcome.UP_TO_DATE;
      }

      @NotNull
      public final AircraftRearmPolicy.Outcome component1() {
         return this.outcome;
      }

      @NotNull
      public final Map<String, Integer> component2() {
         return this.totalRequired;
      }

      @NotNull
      public final List<AircraftRearmPolicy.Shortfall> component3() {
         return this.shortfalls;
      }

      @NotNull
      public final List<AircraftRearmPolicy.AllocatedLine> component4() {
         return this.allocations;
      }

      @NotNull
      public final Map<String, Integer> component5() {
         return this.itemsToConsume;
      }

      @NotNull
      public final AircraftRearmPolicy.Plan copy(
         @NotNull AircraftRearmPolicy.Outcome outcome,
         @NotNull Map<String, Integer> totalRequired,
         @NotNull List<AircraftRearmPolicy.Shortfall> shortfalls,
         @NotNull List<AircraftRearmPolicy.AllocatedLine> allocations,
         @NotNull Map<String, Integer> itemsToConsume
      ) {
         Intrinsics.checkNotNullParameter(outcome, "outcome");
         Intrinsics.checkNotNullParameter(totalRequired, "totalRequired");
         Intrinsics.checkNotNullParameter(shortfalls, "shortfalls");
         Intrinsics.checkNotNullParameter(allocations, "allocations");
         Intrinsics.checkNotNullParameter(itemsToConsume, "itemsToConsume");
         return new AircraftRearmPolicy.Plan(outcome, totalRequired, shortfalls, allocations, itemsToConsume);
      }

      // $VF: synthetic method
      public static AircraftRearmPolicy.Plan copy$default(
         AircraftRearmPolicy.Plan var0, AircraftRearmPolicy.Outcome var1, Map var2, List var3, List var4, Map var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.outcome;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.totalRequired;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.shortfalls;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.allocations;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.itemsToConsume;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Plan(outcome="
            + this.outcome
            + ", totalRequired="
            + this.totalRequired
            + ", shortfalls="
            + this.shortfalls
            + ", allocations="
            + this.allocations
            + ", itemsToConsume="
            + this.itemsToConsume
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.outcome.hashCode();
         result = result * 31 + this.totalRequired.hashCode();
         result = result * 31 + this.shortfalls.hashCode();
         result = result * 31 + this.allocations.hashCode();
         return result * 31 + this.itemsToConsume.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRearmPolicy.Plan var2)) {
            return false;
         } else if (this.outcome != var2.outcome) {
            return false;
         } else if (!Intrinsics.areEqual(this.totalRequired, var2.totalRequired)) {
            return false;
         } else if (!Intrinsics.areEqual(this.shortfalls, var2.shortfalls)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.allocations, var2.allocations) ? false : Intrinsics.areEqual(this.itemsToConsume, var2.itemsToConsume);
         }
      }
   }

      public static final class Shortfall {
      @NotNull
      private final String ammoItemId;
      private final int needed;
      private final int have;

      public Shortfall(@NotNull String ammoItemId, int needed, int have) {
         super();
         Intrinsics.checkNotNullParameter(ammoItemId, "ammoItemId");
         this.ammoItemId = ammoItemId;
         this.needed = needed;
         this.have = have;
      }

      @NotNull
      public final String getAmmoItemId() {
         return this.ammoItemId;
      }

      public final int getNeeded() {
         return this.needed;
      }

      public final int getHave() {
         return this.have;
      }

      @NotNull
      public final String component1() {
         return this.ammoItemId;
      }

      public final int component2() {
         return this.needed;
      }

      public final int component3() {
         return this.have;
      }

      @NotNull
      public final AircraftRearmPolicy.Shortfall copy(@NotNull String ammoItemId, int needed, int have) {
         Intrinsics.checkNotNullParameter(ammoItemId, "ammoItemId");
         return new AircraftRearmPolicy.Shortfall(ammoItemId, needed, have);
      }

      // $VF: synthetic method
      public static AircraftRearmPolicy.Shortfall copy$default(AircraftRearmPolicy.Shortfall var0, String var1, int var2, int var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.ammoItemId;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.needed;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.have;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Shortfall(ammoItemId=" + this.ammoItemId + ", needed=" + this.needed + ", have=" + this.have + ")";
      }

      @Override
      public int hashCode() {
         int result = this.ammoItemId.hashCode();
         result = result * 31 + Integer.hashCode(this.needed);
         return result * 31 + Integer.hashCode(this.have);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRearmPolicy.Shortfall var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.ammoItemId, var2.ammoItemId)) {
            return false;
         } else {
            return this.needed != var2.needed ? false : this.have == var2.have;
         }
      }
   }
}
