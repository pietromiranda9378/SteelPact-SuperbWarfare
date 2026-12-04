package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftMountView;
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView;
import com.atsuishio.superbwarfare.client.aircraft.AircraftStoreView;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StoresDisplayState {
   @NotNull
   public static final StoresDisplayState.Companion Companion = new StoresDisplayState.Companion(null);
   @NotNull
   private final double[][] planform;
   @NotNull
   private final List<StoresDisplayState.Station> stations;
   @NotNull
   private final List<String> guns;
   private final double payloadKg;
   private final boolean live;
   @Nullable
   private final Integer flares;
   @Nullable
   private final Integer chaff;
   @NotNull
   private final String cmProgram;
   @JvmField
   @NotNull
   public static final StoresDisplayState STILL = new StoresDisplayState(
      new double[0][], CollectionsKt.emptyList(), CollectionsKt.emptyList(), 0.0, false, null, null, null, 224, null
   );
   @NotNull
   private static final Set<String> CONSUMABLE_CATEGORIES;

   @JvmOverloads
   public StoresDisplayState(
      @NotNull double[][] planform,
      @NotNull List<StoresDisplayState.Station> stations,
      @NotNull List<String> guns,
      double payloadKg,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff,
      @NotNull String cmProgram
   ) {
      Intrinsics.checkNotNullParameter(planform, "planform");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(guns, "guns");
      Intrinsics.checkNotNullParameter(cmProgram, "cmProgram");
      super();
      this.planform = planform;
      this.stations = stations;
      this.guns = guns;
      this.payloadKg = payloadKg;
      this.live = live;
      this.flares = flares;
      this.chaff = chaff;
      this.cmProgram = cmProgram;
   }

   // $VF: synthetic method
   public StoresDisplayState(
      double[][] var1, List var2, List var3, double var4, boolean var6, Integer var7, Integer var8, String var9, int var10, DefaultConstructorMarker var11
   ) {
      if ((var10 & 32) != 0) {
         var7 = null;
      }

      if ((var10 & 64) != 0) {
         var8 = null;
      }

      if ((var10 & 128) != 0) {
         var9 = "";
      }

      this(var1, var2, var3, var4, var6, var7, var8, var9);
   }

   @NotNull
   public final double[][] getPlanform() {
      return this.planform;
   }

   @NotNull
   public final List<StoresDisplayState.Station> getStations() {
      return this.stations;
   }

   @NotNull
   public final List<String> getGuns() {
      return this.guns;
   }

   public final double getPayloadKg() {
      return this.payloadKg;
   }

   public final boolean getLive() {
      return this.live;
   }

   @Nullable
   public final Integer getFlares() {
      return this.flares;
   }

   @Nullable
   public final Integer getChaff() {
      return this.chaff;
   }

   @NotNull
   public final String getCmProgram() {
      return this.cmProgram;
   }

   @Override
   public boolean equals(@Nullable Object other) {
      return this == other;
   }

   @Override
   public int hashCode() {
      return System.identityHashCode(this);
   }

   @NotNull
   public final double[][] component1() {
      return this.planform;
   }

   @NotNull
   public final List<StoresDisplayState.Station> component2() {
      return this.stations;
   }

   @NotNull
   public final List<String> component3() {
      return this.guns;
   }

   public final double component4() {
      return this.payloadKg;
   }

   public final boolean component5() {
      return this.live;
   }

   @Nullable
   public final Integer component6() {
      return this.flares;
   }

   @Nullable
   public final Integer component7() {
      return this.chaff;
   }

   @NotNull
   public final String component8() {
      return this.cmProgram;
   }

   @NotNull
   public final StoresDisplayState copy(
      @NotNull double[][] planform,
      @NotNull List<StoresDisplayState.Station> stations,
      @NotNull List<String> guns,
      double payloadKg,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff,
      @NotNull String cmProgram
   ) {
      Intrinsics.checkNotNullParameter(planform, "planform");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(guns, "guns");
      Intrinsics.checkNotNullParameter(cmProgram, "cmProgram");
      return new StoresDisplayState(planform, stations, guns, payloadKg, live, flares, chaff, cmProgram);
   }

   // $VF: synthetic method
   public static StoresDisplayState copy$default(
      StoresDisplayState var0,
      double[][] var1,
      List var2,
      List var3,
      double var4,
      boolean var6,
      Integer var7,
      Integer var8,
      String var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 1) != 0) {
         var1 = var0.planform;
      }

      if ((var10 & 2) != 0) {
         var2 = var0.stations;
      }

      if ((var10 & 4) != 0) {
         var3 = var0.guns;
      }

      if ((var10 & 8) != 0) {
         var4 = var0.payloadKg;
      }

      if ((var10 & 16) != 0) {
         var6 = var0.live;
      }

      if ((var10 & 32) != 0) {
         var7 = var0.flares;
      }

      if ((var10 & 64) != 0) {
         var8 = var0.chaff;
      }

      if ((var10 & 128) != 0) {
         var9 = var0.cmProgram;
      }

      return var0.copy(var1, var2, var3, var4, var6, var7, var8, var9);
   }

   @NotNull
   @Override
   public String toString() {
      return "StoresDisplayState(planform="
         + Arrays.toString((Object[])this.planform)
         + ", stations="
         + this.stations
         + ", guns="
         + this.guns
         + ", payloadKg="
         + this.payloadKg
         + ", live="
         + this.live
         + ", flares="
         + this.flares
         + ", chaff="
         + this.chaff
         + ", cmProgram="
         + this.cmProgram
         + ")";
   }

   @JvmOverloads
   public StoresDisplayState(
      @NotNull double[][] planform,
      @NotNull List<StoresDisplayState.Station> stations,
      @NotNull List<String> guns,
      double payloadKg,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff
   ) {
      Intrinsics.checkNotNullParameter(planform, "planform");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(guns, "guns");
      this(planform, stations, guns, payloadKg, live, flares, chaff, null, 128, null);
   }

   @JvmOverloads
   public StoresDisplayState(
      @NotNull double[][] planform,
      @NotNull List<StoresDisplayState.Station> stations,
      @NotNull List<String> guns,
      double payloadKg,
      boolean live,
      @Nullable Integer flares
   ) {
      Intrinsics.checkNotNullParameter(planform, "planform");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(guns, "guns");
      this(planform, stations, guns, payloadKg, live, flares, null, null, 192, null);
   }

   @JvmOverloads
   public StoresDisplayState(
      @NotNull double[][] planform, @NotNull List<StoresDisplayState.Station> stations, @NotNull List<String> guns, double payloadKg, boolean live
   ) {
      Intrinsics.checkNotNullParameter(planform, "planform");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(guns, "guns");
      this(planform, stations, guns, payloadKg, live, null, null, null, 224, null);
   }

   @JvmStatic
   @NotNull
   public static final StoresDisplayState sample(@NotNull VehicleEntity vehicle, @Nullable double[][] planform) {
      return Companion.sample(vehicle, planform);
   }

   static {
      String[] var0 = new String[]{
         "LASER_GUIDED", "COMMAND_GUIDED", "BOMB", "CRUISE", "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "ROCKET_POD", "GUN_POD"
      };
      CONSUMABLE_CATEGORIES = SetsKt.setOf(var0);
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Set<String> getCONSUMABLE_CATEGORIES$superbwarfare() {
         return StoresDisplayState.CONSUMABLE_CATEGORIES;
      }

      public final int goneAtPosition$superbwarfare(int fired, int carryingIndex, int carryingCount) {
         int slots = RangesKt.coerceAtLeast(carryingCount, 1);
         return fired > carryingIndex ? (fired - carryingIndex + slots - 1) / slots : 0;
      }

      @JvmStatic
      @NotNull
      public final StoresDisplayState sample(@NotNull VehicleEntity vehicle, @Nullable double[][] planform) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         AircraftArmamentSnapshot var10000 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
         if (var10000 == null) {
            StoresDisplayState var128 = new StoresDisplayState;
            double[][] var129 = planform;
            if (planform == null) {
               var129 = new double[0][];
            }

            var128./* $VF: Unable to resugar constructor */<init>(
               var129, CollectionsKt.emptyList(), CollectionsKt.emptyList(), 0.0, true, null, null, null, 224, null
            );
            return var128;
         } else {
            AircraftArmamentSnapshot snap = var10000;
            Integer selectedStoreIds = FlightDisplayState.Companion.crewSeat(vehicle);
            int it = selectedStoreIds.intValue();
            int $i$a$_takeIf_StoresDisplayState$Companion$sample$seat$1 = 0;
            int seat = (it >= 0 ? selectedStoreIds : null) != null ? it >= 0 ? selectedStoreIds : null : 0;
            Set var36 = SetsKt.createSetBuilder();
            $i$a$_takeIf_StoresDisplayState$Companion$sample$seat$1 = 0;
            Integer cm = vehicle.getPrimaryWeaponIndex(seat);
            int itx = cm.intValue();
            int $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = 0;
            Integer var97 = itx >= 0 ? cm : null;
            if ((itx >= 0 ? cm : null) != null) {
               $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = var97.intValue();
               int $i$a$_let_StoresDisplayState$Companion$sample$activeWeapons$1$2 = 0;
               String var98 = vehicle.getGunName(seat, $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1);
               if (var98 != null) {
                  String p0 = var98;
                  $i$a$_let_StoresDisplayState$Companion$sample$activeWeapons$1$2 = 0;
                  var36.add(p0);
               }
            }

            Integer var99 = vehicle.getSecondaryWeaponIndex(seat);
            if (var99 != null) {
               Integer var46 = var99;
               $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = var46.intValue();
               int $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$4 = 0;
               Integer var100 = $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 >= 0 ? var46 : null;
               if (($i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 >= 0 ? var46 : null) != null) {
                  $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$4 = var100.intValue();
                  int $i$a$_let_StoresDisplayState$Companion$sample$activeWeapons$1$5 = 0;
                  String var101 = vehicle.getGunName(seat, $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$4);
                  if (var101 != null) {
                     String p0 = var101;
                     $i$a$_let_StoresDisplayState$Companion$sample$activeWeapons$1$5 = 0;
                     var36.add(p0);
                  }
               }
            }

            String var102 = vehicle.getGunName(seat);
            if (var102 != null) {
               String p0 = var102;
               $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = 0;
               var36.add(p0);
            }

            Set activeWeapons = SetsKt.build(var36);
            HashSet selectedStoreIdsx = new HashSet();
            HashSet selectedNativeIds = new HashSet();
            AircraftSeekView var103 = snap.getSeek();
            if (var103 != null) {
               String var104 = var103.getWeaponId();
               if (var104 != null) {
                  String var54 = var104;
                  int $i$a$_takeIf_StoresDisplayState$Companion$sample$1 = 0;
                  String var105 = !StringsKt.isBlank(var54) ? var54 : null;
                  if (var105 != null) {
                     String p0 = var105;
                     $i$a$_takeIf_StoresDisplayState$Companion$sample$1 = 0;
                     selectedStoreIdsx.add(p0);
                  }
               }
            }

            String var42 = snap.getSeekPair();
            $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = 0;
            String var106 = !StringsKt.isBlank(var42) ? var42 : null;
            if (var106 != null) {
               String itxx = var106;
               $i$a$_takeIf_StoresDisplayState$Companion$sample$activeWeapons$1$1 = 0;
               String var107 = snap.getSelections().get(itxx);
               if (var107 != null) {
                  String p0 = var107;
                  int $i$a$_let_StoresDisplayState$Companion$sample$4$1 = 0;
                  selectedStoreIdsx.add(p0);
               }
            }

            for (String weapon : activeWeapons) {
               String var108 = AircraftStoreWeapons.INSTANCE.mountId(weapon);
               if (var108 != null) {
                  String mountId = var108;
                  int $i$a$_let_StoresDisplayState$Companion$sample$5 = 0;
                  String var109 = snap.getSelections().get(mountId);
                  if (var109 != null) {
                     String p0 = var109;
                     int $i$a$_let_StoresDisplayState$Companion$sample$5$1 = 0;
                     selectedStoreIdsx.add(p0);
                  }
               }

               if (AircraftGunPodGroups.INSTANCE.isAlias(weapon)) {
                  selectedNativeIds.addAll(AircraftGunPodGroups.INSTANCE.members(vehicle, weapon));
               } else {
                  selectedNativeIds.add(weapon);
               }

               List var110 = AircraftArmamentManager.groupMembers(vehicle, weapon);
               if (var110 != null) {
                  Iterable $this$forEach$iv = var110;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     String member = (String)element$iv;
                     int $i$a$_forEach_StoresDisplayState$Companion$sample$6 = 0;
                     String var111 = AircraftStoreWeapons.INSTANCE.mountId(member);
                     if (var111 != null) {
                        String itxx = var111;
                        int $i$a$_let_StoresDisplayState$Companion$sample$6$1 = 0;
                        String var112 = snap.getSelections().get(itxx);
                        if (var112 != null) {
                           String p0 = var112;
                           int $i$a$_let_StoresDisplayState$Companion$sample$6$1$1 = 0;
                           selectedStoreIdsx.add(p0);
                        }
                     }

                     selectedNativeIds.add(member);
                  }
               }
            }

            ArrayList stations = new ArrayList();

            for (AircraftMountView mount : snap.getDefinition().getMounts()) {
               AircraftStoreView store = snap.getStores().get(snap.getSelections().get(mount.getId()));
               int var113;
               if (store == null) {
                  var113 = 0;
               } else {
                  Integer var114 = snap.getCounts().get(mount.getId());
                  if (var114 != null) {
                     var113 = var114;
                  } else {
                     Integer var115 = store.getFixedRackCount();
                     var113 = var115 != null ? var115 : 1;
                  }
               }

               int copies = var113;
               int var116;
               if (store == null) {
                  var116 = 0;
               } else {
                  Integer var117 = store.getCapacity();
                  var116 = (var117 != null ? var117 : 1) * copies;
               }

               int perPosition = var116;
               Integer var118 = snap.getFired().get(mount.getId());
               int fired = var118 != null ? var118 : 0;
               List carrying = mount.storePositions(store);
               int slots = RangesKt.coerceAtLeast(carrying.size(), 1);
               List var119;
               if (store != null) {
                  var119 = mount.getNativeWeaponIds().get(store.getId());
                  if (var119 == null) {
                     var119 = CollectionsKt.emptyList();
                  }
               } else {
                  var119 = CollectionsKt.emptyList();
               }

               List nativeIds;
               label268: {
                  label383: {
                     nativeIds = var119;
                     if (store != null) {
                        if (selectedStoreIdsx.contains(store.getId())) {
                           break label383;
                        }

                        var $this$any$iv = nativeIds;
                        int $i$f$any = 0;
                        boolean var120;
                        if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                           var120 = false;
                        } else {
                           Iterator $this$mapNotNull$iv = $this$any$iv.iterator();

                           while (true) {
                              if (!$this$mapNotNull$iv.hasNext()) {
                                 var120 = false;
                                 break;
                              }

                              Object element$iv = $this$mapNotNull$iv.next();
                              String itxx = (String)element$iv;
                              int $i$a$_any_StoresDisplayState$Companion$sample$selected$1 = 0;
                              if (selectedNativeIds.contains(itxx)) {
                                 var120 = true;
                                 break;
                              }
                           }
                        }

                        if (var120) {
                           break label383;
                        }
                     }

                     var121 = false;
                     break label268;
                  }

                  var121 = true;
               }

               boolean selected;
               boolean consumable;
               label290: {
                  selected = var121;
                  consumable = store != null && this.getCONSUMABLE_CATEGORIES$superbwarfare().contains(store.getCategory());
                  if (store != null) {
                     String[] var86 = new String[]{"ROCKET_POD", "GUN_POD"};
                     if (SetsKt.setOf(var86).contains(store.getCategory()) && !nativeIds.isEmpty()) {
                        Iterable $this$mapNotNull$iv = nativeIds;
                        int $i$f$mapNotNull = 0;
                        var destination$iv$iv = new ArrayList();
                        int $i$f$mapNotNullTo = 0;
                        int $i$f$forEach = 0;

                        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                           int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                           String itxx = (String)element$iv$iv$iv;
                           int $i$a$_mapNotNull_StoresDisplayState$Companion$sample$podChannels$1 = 0;
                           GunData var123 = vehicle.getGunDataMap().get(itxx);
                           Integer var125 = var123 != null && var123.ammo != null ? var123.ammo.get() : null;
                           if (var125 != null) {
                              Object it$iv$iv = var125;
                              int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                              destination$iv$iv.add(it$iv$iv);
                           }
                        }

                        var122 = (List)destination$iv$iv;
                        break label290;
                     }
                  }

                  var122 = CollectionsKt.emptyList();
               }

               List podChannels = var122;
               Iterator var88 = mount.getPositions().iterator();
               int var90 = 0;

               while (var88.hasNext()) {
                  int index = var90++;
                  Vec3 p = (Vec3)var88.next();
                  int carryingIdx = carrying.indexOf(index);
                  if (carryingIdx < 0) {
                     stations.add(new StoresDisplayState.Station(p.x, p.z, mount.getName(), null, null, 0, false, mount.getInternal(), false));
                  } else {
                     int gone = this.goneAtPosition$superbwarfare(fired, carryingIdx, slots);
                     int var126;
                     if (store == null) {
                        var126 = 0;
                     } else if (podChannels.size() == slots) {
                        var126 = RangesKt.coerceAtLeast(((Number)podChannels.get(carryingIdx)).intValue(), 0);
                     } else if (!podChannels.isEmpty()) {
                        int total = RangesKt.coerceAtLeast(CollectionsKt.sumOfInt(podChannels), 0);
                        var126 = (total + slots - 1 - carryingIdx) / slots;
                     } else {
                        var126 = consumable ? RangesKt.coerceAtLeast(perPosition - gone, 0) : perPosition;
                     }

                     int remaining = var126;
                     stations.add(
                        new StoresDisplayState.Station(
                           p.x,
                           p.z,
                           mount.getName(),
                           store != null ? store.getName() : null,
                           store != null ? store.getCategory() : null,
                           remaining,
                           store != null && (!consumable || remaining > 0),
                           mount.getInternal(),
                           selected
                        )
                     );
                  }
               }
            }

            Pair cmx = vehicle.getCountermeasureCartridges();
            StoresDisplayState var127 = new StoresDisplayState;
            double[][] var10002 = planform;
            if (planform == null) {
               var10002 = new double[0][];
            }

            var127./* $VF: Unable to resugar constructor */<init>(
               var10002,
               stations,
               snap.getDefinition().getBuiltIn(),
               AircraftArmamentSnapshot.payloadKg$default(snap, null, null, 3, null),
               true,
               cmx != null ? (Integer)cmx.getFirst() : null,
               cmx != null ? (Integer)cmx.getSecond() : null,
               vehicle.getCountermeasureProgram().getShortLabel()
            );
            return var127;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Station {
      private final double x;
      private final double z;
      @NotNull
      private final String mount;
      @Nullable
      private final String store;
      @Nullable
      private final String category;
      private final int remaining;
      private final boolean loaded;
      private final boolean internal;
      private final boolean selected;

      public Station(
         double x,
         double z,
         @NotNull String mount,
         @Nullable String store,
         @Nullable String category,
         int remaining,
         boolean loaded,
         boolean internal,
         boolean selected
      ) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         super();
         this.x = x;
         this.z = z;
         this.mount = mount;
         this.store = store;
         this.category = category;
         this.remaining = remaining;
         this.loaded = loaded;
         this.internal = internal;
         this.selected = selected;
      }

      public final double getX() {
         return this.x;
      }

      public final double getZ() {
         return this.z;
      }

      @NotNull
      public final String getMount() {
         return this.mount;
      }

      @Nullable
      public final String getStore() {
         return this.store;
      }

      @Nullable
      public final String getCategory() {
         return this.category;
      }

      public final int getRemaining() {
         return this.remaining;
      }

      public final boolean getLoaded() {
         return this.loaded;
      }

      public final boolean getInternal() {
         return this.internal;
      }

      public final boolean getSelected() {
         return this.selected;
      }

      public final double component1() {
         return this.x;
      }

      public final double component2() {
         return this.z;
      }

      @NotNull
      public final String component3() {
         return this.mount;
      }

      @Nullable
      public final String component4() {
         return this.store;
      }

      @Nullable
      public final String component5() {
         return this.category;
      }

      public final int component6() {
         return this.remaining;
      }

      public final boolean component7() {
         return this.loaded;
      }

      public final boolean component8() {
         return this.internal;
      }

      public final boolean component9() {
         return this.selected;
      }

      @NotNull
      public final StoresDisplayState.Station copy(
         double x,
         double z,
         @NotNull String mount,
         @Nullable String store,
         @Nullable String category,
         int remaining,
         boolean loaded,
         boolean internal,
         boolean selected
      ) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         return new StoresDisplayState.Station(x, z, mount, store, category, remaining, loaded, internal, selected);
      }

      // $VF: synthetic method
      public static StoresDisplayState.Station copy$default(
         StoresDisplayState.Station var0,
         double var1,
         double var3,
         String var5,
         String var6,
         String var7,
         int var8,
         boolean var9,
         boolean var10,
         boolean var11,
         int var12,
         Object var13
      ) {
         if ((var12 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var12 & 2) != 0) {
            var3 = var0.z;
         }

         if ((var12 & 4) != 0) {
            var5 = var0.mount;
         }

         if ((var12 & 8) != 0) {
            var6 = var0.store;
         }

         if ((var12 & 16) != 0) {
            var7 = var0.category;
         }

         if ((var12 & 32) != 0) {
            var8 = var0.remaining;
         }

         if ((var12 & 64) != 0) {
            var9 = var0.loaded;
         }

         if ((var12 & 128) != 0) {
            var10 = var0.internal;
         }

         if ((var12 & 256) != 0) {
            var11 = var0.selected;
         }

         return var0.copy(var1, var3, var5, var6, var7, var8, var9, var10, var11);
      }

      @NotNull
      @Override
      public String toString() {
         return "Station(x="
            + this.x
            + ", z="
            + this.z
            + ", mount="
            + this.mount
            + ", store="
            + this.store
            + ", category="
            + this.category
            + ", remaining="
            + this.remaining
            + ", loaded="
            + this.loaded
            + ", internal="
            + this.internal
            + ", selected="
            + this.selected
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.z);
         result = result * 31 + this.mount.hashCode();
         result = result * 31 + (this.store == null ? 0 : this.store.hashCode());
         result = result * 31 + (this.category == null ? 0 : this.category.hashCode());
         result = result * 31 + Integer.hashCode(this.remaining);
         result = result * 31 + Boolean.hashCode(this.loaded);
         result = result * 31 + Boolean.hashCode(this.internal);
         return result * 31 + Boolean.hashCode(this.selected);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StoresDisplayState.Station var2)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else if (Double.compare(this.z, var2.z) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.mount, var2.mount)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else if (!Intrinsics.areEqual(this.category, var2.category)) {
            return false;
         } else if (this.remaining != var2.remaining) {
            return false;
         } else if (this.loaded != var2.loaded) {
            return false;
         } else {
            return this.internal != var2.internal ? false : this.selected == var2.selected;
         }
      }
   }
}
