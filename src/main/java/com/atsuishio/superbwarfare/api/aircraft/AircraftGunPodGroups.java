package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSelection;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.MapMaker;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftGunPodGroups {
   @NotNull
   public static final AircraftGunPodGroups INSTANCE = new AircraftGunPodGroups();
   @NotNull
   public static final String GROUP = "AircraftGunPods";
   public static final int MAX_GROUP_MEMBERS = 24;
   @NotNull
   private static final Map<VehicleEntity, Map<String, AircraftGunPodGroups.Alias>> aliases;

   private AircraftGunPodGroups() {
   }

   @NotNull
   public final List<String> equipped(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return AircraftArmamentManager.INSTANCE.gunPodChannels$superbwarfare(vehicle, true);
   }

   public final boolean isPod(@NotNull VehicleEntity vehicle, @NotNull String name) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(name, "name");
      return AircraftArmamentManager.INSTANCE.gunPodChannels$superbwarfare(vehicle, false).contains(name);
   }

   public final boolean isAlias(@NotNull String name) {
      Intrinsics.checkNotNullParameter(name, "name");
      return Intrinsics.areEqual(name, "AircraftGunPods") || StringsKt.startsWith(name, "AircraftGunPods:", false);
   }

   @NotNull
   public final List<String> members(@NotNull VehicleEntity vehicle, @NotNull String alias) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(alias, "alias");
      List var10000 = AircraftArmamentManager.groupMembers(vehicle, alias);
      if (var10000 == null) {
         var10000 = CollectionsKt.emptyList();
      }

      return var10000;
   }

   @NotNull
   public final List<String> loaded(@NotNull VehicleEntity vehicle, @NotNull String alias) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(alias, "alias");
      Iterable $this$filter$iv = this.members(vehicle, alias);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         String it = (String)element$iv$iv;
         int $i$a$_filter_AircraftGunPodGroups$loaded$1 = 0;
         GunData var10000 = vehicle.getGunDataMap().get(it);
         if ((var10000 != null && var10000.ammo != null ? var10000.ammo.get() : 0) > 0) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return (List<String>)destination$iv$iv;
   }

   // $VF: synthetic method
   public static List loaded$default(AircraftGunPodGroups var0, VehicleEntity var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = "AircraftGunPods";
      }

      return var0.loaded(var1, var2);
   }

   @Nullable
   public final GunData data(@NotNull VehicleEntity vehicle, @NotNull String identity) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(identity, "identity");
      List members = this.members(vehicle, identity);
      String var10000 = (String)CollectionsKt.firstOrNull(members);
      if (var10000 != null) {
         String it = var10000;
         int $i$a$_let_AircraftGunPodGroups$data$first$1 = 0;
         GunData var27 = vehicle.getGunDataMap().get(it);
         if (var27 != null) {
            GunData first = var27;
            Map $this$getOrPut$iv = aliases;
            int $i$f$getOrPut = 0;
            it = (String)$this$getOrPut$iv.get(vehicle);
            if (it == null) {
               $i$a$_let_AircraftGunPodGroups$data$first$1 = 0;
               Object answer$iv = new LinkedHashMap();
               $this$getOrPut$iv.put(vehicle, answer$iv);
               var10000 = (String)answer$iv;
            } else {
               var10000 = it;
            }

            Map entries = (Map)var10000;
            AircraftGunPodGroups.Alias previous = (AircraftGunPodGroups.Alias)entries.get(identity);
            GunData var29;
            if ((previous != null ? previous.getSource() : null) == first && previous.getTick() == vehicle.tickCount) {
               var29 = previous.getData();
            } else {
               GunData var23 = first.copy();
               int $i$a$_also_AircraftGunPodGroups$data$data$1 = 0;
               entries.put(identity, new AircraftGunPodGroups.Alias(first, vehicle.tickCount, identity, var23));
               var29 = var23;
            }

            GunData data = var29;
            int $i$a$_also_AircraftGunPodGroups$data$1 = 0;
            data.vehicleWeaponIdentity = identity;
            Iterable var11 = members;
            int var12 = 0;

            for (Object var14 : var11) {
               String itx = (String)var14;
               int $i$a$_sumOfInt_AircraftGunPodGroups$data$1$remaining$1 = 0;
               GunData var30 = vehicle.getGunDataMap().get(itx);
               int var18 = var30 != null && var30.ammo != null ? var30.ammo.get() : 0;
               var12 += var18;
            }

            if (data.ammo.get() != var12) {
               data.ammo.set(var12);
            }

            return data;
         }
      }

      return null;
   }

   // $VF: synthetic method
   public static GunData data$default(AircraftGunPodGroups var0, VehicleEntity var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = "AircraftGunPods";
      }

      return var0.data(var1, var2);
   }

   @Nullable
   public final AircraftWeaponPresentation presentation(@NotNull VehicleEntity vehicle, @NotNull String identity) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(identity, "identity");
      List members = this.members(vehicle, identity);
      if (members.isEmpty()) {
         return null;
      } else {
         Iterable var4 = members;
         String var11 = "Gun pods";
         String var10 = "CNN";
         int var5 = 0;

         for (Object var7 : var4) {
            String it = (String)var7;
            int $i$a$_sumOfInt_AircraftGunPodGroups$presentation$1 = 0;
            GunData var10000 = vehicle.getGunDataMap().get(it);
            int var13 = var10000 != null && var10000.ammo != null ? var10000.ammo.get() : 0;
            var5 += var13;
         }

         var4 = members;
         var5 = 0;

         for (Object var25 : var4) {
            String var26 = (String)var25;
            int $i$a$_sumOfInt_AircraftGunPodGroups$presentation$2 = 0;
            GunData var30 = vehicle.getGunDataMap().get(var26);
            int var14 = var30 != null ? var30.get(GunProp.MAGAZINE).intValue() : 0;
            var5 += var14;
         }

         Object var15 = null;
         byte var16 = 16;
         Object var17 = null;
         return new AircraftWeaponPresentation(var10, var11, var5, var5, (String)var17, var16, (DefaultConstructorMarker)var15);
      }
   }

   // $VF: synthetic method
   public static AircraftWeaponPresentation presentation$default(AircraftGunPodGroups var0, VehicleEntity var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = "AircraftGunPods";
      }

      return var0.presentation(var1, var2);
   }

   @Nullable
   public final List<String> bank(@NotNull VehicleWeaponSelection selection) {
      Intrinsics.checkNotNullParameter(selection, "selection");
      VehicleEntity vehicle = selection.getVehicle();
      JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         JsonObject definition = var10000;
         if (this.isAlias(selection.getWeaponName())) {
            return this.members(vehicle, selection.getWeaponName());
         } else if (selection.getSeatIndex() != 0) {
            return null;
         } else {
            JsonArray var17 = definition.getAsJsonArray("BuiltInWeapons");
            List var18;
            if (var17 != null) {
               Iterable $this$map$iv = (Iterable)var17;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  JsonElement it = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftGunPodGroups$bank$builtIn$1 = 0;
                  destination$iv$iv.add(it.getAsString());
               }

               var18 = (List)destination$iv$iv;
            } else {
               var18 = CollectionsKt.emptyList();
            }

            List builtIn = var18;
            List var19 = this.members$superbwarfare(selection.getWeaponName(), builtIn, CollectionsKt.emptyList());
            if (var19 == null) {
               return null;
            } else {
               List bank = var19;
               List own = vehicle.getWeaponIds(0);
               return this.pilotBank$superbwarfare(bank, selection.getWeaponName(), _a0 -> AircraftGunPodGroups.bank$lambda$9(own, vehicle, _a0));
            }
         }
      }
   }

   @Nullable
   public final List<String> pilotBank$superbwarfare(
      @NotNull List<String> builtIn, @NotNull String selected, @NotNull Function1<? super String, Boolean> bankable
   ) {
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(selected, "selected");
      Intrinsics.checkNotNullParameter(bankable, "bankable");
      Iterable $this$filter$iv = builtIn;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         if ((Boolean)((kotlin.jvm.functions.Function1)bankable).invoke(element$iv$iv)) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List var11 = (List)destination$iv$iv;
      int $i$a$_takeIf_AircraftGunPodGroups$pilotBank$1 = 0;
      return var11.contains(selected) ? var11 : null;
   }

   private final boolean pilotBankable(VehicleEntity vehicle, int index, String name) {
      String var6;
      label27: {
         GunData var10000 = vehicle.getGunDataMap().get(name);
         if (var10000 != null) {
            ShootPos var5 = var10000.get(GunProp.SHOOT_POS);
            if (var5 != null) {
               var6 = var5.getTransform();
               break label27;
            }
         }

         var6 = null;
      }

      String var4 = var6;
      return Intrinsics.areEqual(var4, "Vehicle")
         ? true
         : (
            Intrinsics.areEqual(var4, "WeaponStationBarrel")
               ? vehicle.isHullParentedPassengerWeaponStation() && vehicle.isPassengerWeaponStationWeapon(0, index)
               : false
         );
   }

   @NotNull
   public final Map<String, List<String>> pilotBankTypes(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonObject definition = var10000;
         JsonArray var25 = definition.getAsJsonArray("BuiltInWeapons");
         if (var25 == null) {
            return MapsKt.emptyMap();
         } else {
            Iterable $this$map$iv = (Iterable)var25;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonElement name = (JsonElement)item$iv$iv;
               int $i$a$_map_AircraftGunPodGroups$pilotBankTypes$builtIn$1 = 0;
               destination$iv$iv.add(name.getAsString());
            }

            List builtIn = (List)destination$iv$iv;
            List own = vehicle.getWeaponIds(0);
            $this$map$iv = CollectionsKt.distinct(builtIn);
            boolean var18 = false;
            destination$iv$iv = new ArrayList();
            boolean var20 = false;

            for (Object element$iv$iv : $this$map$iv) {
               boolean var27 = false;
               label33: {
                  String name = (String)element$iv$iv;
                  int $i$a$_filter_AircraftGunPodGroups$pilotBankTypes$bank$1 = 0;
                  int index = own.indexOf(name);
                  if (index >= 0 && vehicle.getGunDataMap().get(name) != null) {
                     AircraftGunPodGroups var26 = INSTANCE;
                     Intrinsics.checkNotNull(name);
                     if (var26.pilotBankable(vehicle, index, name)) {
                        var27 = true;
                        break label33;
                     }
                  }

                  var27 = false;
               }

               if (var27) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            List bank = (List)destination$iv$iv;
            return this.sameType$superbwarfare(bank, _a0 -> AircraftGunPodGroups.pilotBankTypes$lambda$14(vehicle, _a0));
         }
      }
   }

   @NotNull
   public final Set<String> pilotBankTwins(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Iterable $this$flatMapTo$iv = this.pilotBankTypes(vehicle).values();
      var destination$iv = new HashSet();
      int $i$f$flatMapTo = 0;

      for (Object element$iv : $this$flatMapTo$iv) {
         List it = (List)element$iv;
         int $i$a$_flatMapTo_AircraftGunPodGroups$pilotBankTwins$1 = 0;
         Iterable list$iv = CollectionsKt.drop(it, 1);
         CollectionsKt.addAll(destination$iv, list$iv);
      }

      return (Set<String>)destination$iv;
   }

   @NotNull
   public final Map<String, List<String>> sameType$superbwarfare(@NotNull List<String> bank, @NotNull Function1<? super String, String> type) {
      Intrinsics.checkNotNullParameter(bank, "bank");
      Intrinsics.checkNotNullParameter(type, "type");
      LinkedHashMap byType = new LinkedHashMap();

      for (String name : bank) {
         Map $i$f$associateTo;
         String var22;
         label30: {
            $i$f$associateTo = byType;
            var22 = (String)((kotlin.jvm.functions.Function1)type).invoke(name);
            if (var22 != null) {
               String it = var22;
               int $i$a$_let_AircraftGunPodGroups$sameType$1 = 0;
               var22 = "type:" + it;
               if ("type:" + it != null) {
                  break label30;
               }
            }

            var22 = "gun:" + name;
         }

         Object key$iv = var22;
         int $i$f$getOrPut = 0;
         Object value$iv = $i$f$associateTo.get(key$iv);
         if (value$iv == null) {
            int $i$a$_getOrPut_AircraftGunPodGroups$sameType$2 = 0;
            Object answer$iv = new ArrayList();
            $i$f$associateTo.put(key$iv, answer$iv);
            var22 = (String)answer$iv;
         } else {
            var22 = (String)value$iv;
         }

         ((Collection)var22).add(name);
      }

      Collection var24 = byType.values();
      Intrinsics.checkNotNullExpressionValue(var24, "<get-values>(...)");
      Iterable var12 = var24;
      Map destination$iv = new LinkedHashMap();
      int $i$f$associateTox = 0;

      for (Object element$iv : var12) {
         List it = (List)element$iv;
         int $i$a$_associateTo_AircraftGunPodGroups$sameType$3 = 0;
         Intrinsics.checkNotNull(it);
         Pair var20 = TuplesKt.to(CollectionsKt.first(it), it);
         destination$iv.put(var20.getFirst(), var20.getSecond());
      }

      return destination$iv;
   }

   @Nullable
   public final List<String> members$superbwarfare(@NotNull String trigger, @NotNull List<String> builtIn, @NotNull List<String> pods) {
      Intrinsics.checkNotNullParameter(trigger, "trigger");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pods, "pods");
      return Intrinsics.areEqual(trigger, "AircraftGunPods")
         ? CollectionsKt.distinct(pods)
         : (builtIn.contains(trigger) ? CollectionsKt.distinct(builtIn) : null);
   }

   private static final boolean bank$lambda$9(List $own, VehicleEntity $vehicle, String name) {
      Intrinsics.checkNotNullParameter($own, "$own");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(name, "name");
      int index = $own.indexOf(name);
      return index >= 0 && INSTANCE.pilotBankable($vehicle, index, name);
   }

   private static final String pilotBankTypes$lambda$14(VehicleEntity $vehicle, String it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      GunData var10000 = $vehicle.getGunDataMap().get(it);
      if (var10000 != null) {
         DefaultGunData var5 = var10000.getDefault();
         if (var5 != null) {
            String var6 = var5.getName();
            if (var6 != null) {
               String var2 = var6;
               int $i$a$_takeIf_AircraftGunPodGroups$pilotBankTypes$1$1 = 0;
               return !StringsKt.isBlank(var2) ? var2 : null;
            }
         }
      }

      return null;
   }

   static {
      ConcurrentMap var10000 = new MapMaker().weakKeys().makeMap();
      Intrinsics.checkNotNullExpressionValue(var10000, "makeMap(...)");
      aliases = var10000;
   }

      private static final class Alias {
      @NotNull
      private final GunData source;
      private final int tick;
      @NotNull
      private final String identity;
      @NotNull
      private final GunData data;

      public Alias(@NotNull GunData source, int tick, @NotNull String identity, @NotNull GunData data) {
         super();
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(data, "data");
         this.source = source;
         this.tick = tick;
         this.identity = identity;
         this.data = data;
      }

      @NotNull
      public final GunData getSource() {
         return this.source;
      }

      public final int getTick() {
         return this.tick;
      }

      @NotNull
      public final String getIdentity() {
         return this.identity;
      }

      @NotNull
      public final GunData getData() {
         return this.data;
      }

      @NotNull
      public final GunData component1() {
         return this.source;
      }

      public final int component2() {
         return this.tick;
      }

      @NotNull
      public final String component3() {
         return this.identity;
      }

      @NotNull
      public final GunData component4() {
         return this.data;
      }

      @NotNull
      public final AircraftGunPodGroups.Alias copy(@NotNull GunData source, int tick, @NotNull String identity, @NotNull GunData data) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(data, "data");
         return new AircraftGunPodGroups.Alias(source, tick, identity, data);
      }

      // $VF: synthetic method
      public static AircraftGunPodGroups.Alias copy$default(
         AircraftGunPodGroups.Alias var0, GunData var1, int var2, String var3, GunData var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.source;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.tick;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.identity;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.data;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Alias(source=" + this.source + ", tick=" + this.tick + ", identity=" + this.identity + ", data=" + this.data + ")";
      }

      @Override
      public int hashCode() {
         int result = this.source.hashCode();
         result = result * 31 + Integer.hashCode(this.tick);
         result = result * 31 + this.identity.hashCode();
         return result * 31 + this.data.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftGunPodGroups.Alias var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.source, var2.source)) {
            return false;
         } else if (this.tick != var2.tick) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.identity, var2.identity) ? false : Intrinsics.areEqual(this.data, var2.data);
         }
      }
   }
}
