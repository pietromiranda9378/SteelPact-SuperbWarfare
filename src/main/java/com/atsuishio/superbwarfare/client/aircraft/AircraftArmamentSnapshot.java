package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftAntiRadiation;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftEcmPods;
import com.atsuishio.superbwarfare.api.aircraft.AircraftElectronicSupport;
import com.atsuishio.superbwarfare.api.aircraft.AircraftExternalFuelTanks;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGuidanceLabels;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunTurrets;
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep;
import com.atsuishio.superbwarfare.api.aircraft.AircraftNativePayloadVisibility;
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreModelForward;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftArmamentSnapshot {
   @NotNull
   public static final AircraftArmamentSnapshot.Companion Companion = new AircraftArmamentSnapshot.Companion(null);
   @NotNull
   private final UUID vehicle;
   private final int entityId;
   private final long revision;
   @NotNull
   private final AircraftDefinitionView definition;
   @NotNull
   private final Map<String, AircraftStoreView> stores;
   @NotNull
   private final Map<String, String> selections;
   @NotNull
   private final Map<String, Map<String, String>> presets;
   @Nullable
   private final Vec3 point;
   private final boolean podActive;
   @NotNull
   private final String message;
   @NotNull
   private final Map<String, Integer> fired;
   @NotNull
   private final String seekPair;
   private final int seekStatus;
   @Nullable
   private final AircraftSeekView seek;
   @NotNull
   private final Map<String, Integer> counts;
   @NotNull
   private final List<AircraftDesignationMark> marks;
   private final boolean messageError;
   private final boolean ammoExempt;
   @NotNull
   private final Map<String, Integer> paid;
   @NotNull
   private final Map<String, Map<String, Integer>> presetCosts;
   @Nullable
   private final AircraftHelmetSight.Sight helmetSight;
   @NotNull
   private final Lazy rackLayout$delegate;
   @NotNull
   private static final Set<String> RELEASED_ONE_BY_ONE;
   @NotNull
   private static final Set<String> categories = AircraftArmamentRegistry.INSTANCE.getCategories();

   public AircraftArmamentSnapshot(
      @NotNull UUID vehicle,
      int entityId,
      long revision,
      @NotNull AircraftDefinitionView definition,
      @NotNull Map<String, AircraftStoreView> stores,
      @NotNull Map<String, String> selections,
      @NotNull Map<String, ? extends Map<String, String>> presets,
      @Nullable Vec3 point,
      boolean podActive,
      @NotNull String message,
      @NotNull Map<String, Integer> fired,
      @NotNull String seekPair,
      int seekStatus,
      @Nullable AircraftSeekView seek,
      @NotNull Map<String, Integer> counts,
      @NotNull List<AircraftDesignationMark> marks,
      boolean messageError,
      boolean ammoExempt,
      @NotNull Map<String, Integer> paid,
      @NotNull Map<String, ? extends Map<String, Integer>> presetCosts,
      @Nullable AircraftHelmetSight.Sight helmetSight
   ) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(stores, "stores");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(presets, "presets");
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(fired, "fired");
      Intrinsics.checkNotNullParameter(seekPair, "seekPair");
      Intrinsics.checkNotNullParameter(counts, "counts");
      Intrinsics.checkNotNullParameter(marks, "marks");
      Intrinsics.checkNotNullParameter(paid, "paid");
      Intrinsics.checkNotNullParameter(presetCosts, "presetCosts");
      this.vehicle = vehicle;
      this.entityId = entityId;
      this.revision = revision;
      this.definition = definition;
      this.stores = stores;
      this.selections = selections;
      this.presets = (Map<String,Map<String,String>>)(Object)(Map<String,Map<String,String>>)(Object)(presets);
      this.point = point;
      this.podActive = podActive;
      this.message = message;
      this.fired = fired;
      this.seekPair = seekPair;
      this.seekStatus = seekStatus;
      this.seek = seek;
      this.counts = counts;
      this.marks = marks;
      this.messageError = messageError;
      this.ammoExempt = ammoExempt;
      this.paid = paid;
      this.presetCosts = (Map<String,Map<String,Integer>>)(Object)(Map<String,Map<String,Integer>>)(Object)(presetCosts);
      this.helmetSight = helmetSight;
      this.rackLayout$delegate = LazyKt.lazy(() -> AircraftArmamentSnapshot.rackLayout_delegate$lambda$6(this));
   }

   // $VF: synthetic method
   public AircraftArmamentSnapshot(
      UUID var1,
      int var2,
      long var3,
      AircraftDefinitionView var5,
      Map var6,
      Map var7,
      Map var8,
      Vec3 var9,
      boolean var10,
      String var11,
      Map var12,
      String var13,
      int var14,
      AircraftSeekView var15,
      Map var16,
      List var17,
      boolean var18,
      boolean var19,
      Map var20,
      Map var21,
      AircraftHelmetSight.Sight var22,
      int var23,
      DefaultConstructorMarker var24
   ) {
      this(var1, var2, var3, var5, var6, var7, var8, var9, var10, var11, ((var23 & 1024) != 0 ? (MapsKt.emptyMap()) : var12), ((var23 & 2048) != 0 ? ("") : var13), ((var23 & 4096) != 0 ? (0) : var14), ((var23 & 8192) != 0 ? (null) : var15), ((var23 & 16384) != 0 ? (MapsKt.emptyMap()) : var16), ((var23 & 32768) != 0 ? (CollectionsKt.emptyList()) : var17), ((var23 & 65536) != 0 ? (false) : var18), ((var23 & 131072) != 0 ? (false) : var19), ((var23 & 262144) != 0 ? (MapsKt.emptyMap()) : var20), ((var23 & 524288) != 0 ? (MapsKt.emptyMap()) : var21), ((var23 & 1048576) != 0 ? (null) : var22));
   }

   @NotNull
   public final UUID getVehicle() {
      return this.vehicle;
   }

   public final int getEntityId() {
      return this.entityId;
   }

   public final long getRevision() {
      return this.revision;
   }

   @NotNull
   public final AircraftDefinitionView getDefinition() {
      return this.definition;
   }

   @NotNull
   public final Map<String, AircraftStoreView> getStores() {
      return this.stores;
   }

   @NotNull
   public final Map<String, String> getSelections() {
      return this.selections;
   }

   @NotNull
   public final Map<String, Map<String, String>> getPresets() {
      return this.presets;
   }

   @Nullable
   public final Vec3 getPoint() {
      return this.point;
   }

   public final boolean getPodActive() {
      return this.podActive;
   }

   @NotNull
   public final String getMessage() {
      return this.message;
   }

   @NotNull
   public final Map<String, Integer> getFired() {
      return this.fired;
   }

   @NotNull
   public final String getSeekPair() {
      return this.seekPair;
   }

   public final int getSeekStatus() {
      return this.seekStatus;
   }

   @Nullable
   public final AircraftSeekView getSeek() {
      return this.seek;
   }

   @NotNull
   public final Map<String, Integer> getCounts() {
      return this.counts;
   }

   @NotNull
   public final List<AircraftDesignationMark> getMarks() {
      return this.marks;
   }

   public final boolean getMessageError() {
      return this.messageError;
   }

   public final boolean getAmmoExempt() {
      return this.ammoExempt;
   }

   @NotNull
   public final Map<String, Integer> getPaid() {
      return this.paid;
   }

   @NotNull
   public final Map<String, Map<String, Integer>> getPresetCosts() {
      return this.presetCosts;
   }

   @Nullable
   public final AircraftHelmetSight.Sight getHelmetSight() {
      return this.helmetSight;
   }

   @NotNull
   public final List<AircraftDesignationMark> getDesignationMarks() {
      Collection var1 = this.marks;
      Object var5;
      if (var1.isEmpty()) {
         int $i$a$_ifEmpty_AircraftArmamentSnapshot$designationMarks$1 = 0;
         if (this.point != null) {
            Vec3 it = this.point;
            int $i$a$_let_AircraftArmamentSnapshot$designationMarks$1$1 = 0;
            var5 = new AircraftDesignationMark(it, null, null, 6, null);
         } else {
            var5 = null;
         }

         var5 = CollectionsKt.listOfNotNull(var5);
      } else {
         var5 = var1;
      }

      return (List<AircraftDesignationMark>)var5;
   }

   public final double payloadKg(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> quantities) {
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(quantities, "quantities");
      Iterable var3 = this.definition.getMounts();
      double var4 = 0.0;

      for (Object var7 : var3) {
         AircraftMountView mount = (AircraftMountView)var7;
         int $i$a$_sumOfDouble_AircraftArmamentSnapshot$payloadKg$1 = 0;
         AircraftStoreView var10000 = this.stores.get(choices.get(mount.getId()));
         double var15;
         if (var10000 == null) {
            var15 = 0.0;
         } else {
            AircraftStoreView store = var10000;
            Integer var10002 = (Integer)quantities.get(mount.getId());
            int var16;
            if (var10002 != null) {
               var16 = var10002;
            } else {
               Integer var17 = store.getFixedRackCount();
               var16 = var17 != null ? var17 : 1;
            }

            var15 = this.optionMassKg(store, var16) * mount.storePositions(store).size();
         }

         double var13 = var15;
         var4 += var13;
      }

      return var4;
   }

   // $VF: synthetic method
   public static double payloadKg$default(AircraftArmamentSnapshot var0, Map var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.selections;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.counts;
      }

      return var0.payloadKg(var1, var2);
   }

   private final double optionMassKg(AircraftStoreView store, int copies) {
      Double var10000 = store.getSelectionMassKg();
      double var3;
      if (var10000 != null) {
         var3 = var10000;
      } else {
         Integer var10001 = store.getCapacity();
         var3 = store.getMassKg() * (var10001 != null ? var10001 : 1) * copies + store.getRackMassKg();
      }

      return var3;
   }

   private final Map<String, Double> massPerMount(Map<String, String> choices, Map<String, Integer> quantities) {
      Iterable $this$mapNotNull$iv = this.definition.getMounts();
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         AircraftMountView mount = (AircraftMountView)element$iv$iv$iv;
         int $i$a$_mapNotNull_AircraftArmamentSnapshot$massPerMount$1 = 0;
         AircraftStoreView var10000 = this.stores.get(choices.get(mount.getId()));
         Pair var19;
         if (var10000 == null) {
            var19 = null;
         } else {
            AircraftStoreView store = var10000;
            String var20 = mount.getId();
            Integer var10003 = (Integer)quantities.get(mount.getId());
            int var21;
            if (var10003 != null) {
               var21 = var10003;
            } else {
               Integer var22 = store.getFixedRackCount();
               var21 = var22 != null ? var22 : 1;
            }

            var19 = TuplesKt.to(var20, this.optionMassKg(store, var21) * mount.storePositions(store).size());
         }

         if (var19 != null) {
            Object it$iv$iv = var19;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      return MapsKt.toMap((List)destination$iv$iv);
   }

   @Nullable
   public final AircraftLoadoutRules.SideMassStatus sideMassStatus(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> quantities) {
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(quantities, "quantities");
      return this.definition.getLoadoutRules().sideMassStatus(this.massPerMount(choices, quantities));
   }

   // $VF: synthetic method
   public static AircraftLoadoutRules.SideMassStatus sideMassStatus$default(AircraftArmamentSnapshot var0, Map var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.selections;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.counts;
      }

      return var0.sideMassStatus(var1, var2);
   }

   @NotNull
   public final List<String> massErrors(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> quantities) {
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(quantities, "quantities");
      ArrayList errors = new ArrayList();
      double totalKg = 0.0;

      for (AircraftMountView mount : this.definition.getMounts()) {
         AircraftStoreView var10000 = this.stores.get(choices.get(mount.getId()));
         if (var10000 != null) {
            AircraftStoreView store = var10000;
            if (!Intrinsics.areEqual(store.getCategory(), "GUN_TURRET")) {
               Integer var23 = (Integer)quantities.get(mount.getId());
               int var24;
               if (var23 != null) {
                  var24 = var23;
               } else {
                  Integer var25 = store.getFixedRackCount();
                  var24 = var25 != null ? var25 : 1;
               }

               int copies = RangesKt.coerceAtLeast(var24, 1);
               double perPylon = this.optionMassKg(store, copies);
               double var12 = mount.getMaxPylonMassKg();
               if (!Double.isInfinite(var12) && !Double.isNaN(var12) && mount.getMaxPylonMassKg() > 0.0 && perPylon > mount.getMaxPylonMassKg() + 1.0E-6) {
                  Collection var21 = errors;
                  String var13 = mount.getName() + " load (%.0f kg) exceeds %.0f kg pylon limit.";
                  Locale var14 = Locale.ROOT;
                  Object[] var15 = new Object[]{perPylon, mount.getMaxPylonMassKg()};
                  String var26 = String.format(var14, var13, Arrays.copyOf(var15, var15.length));
                  Intrinsics.checkNotNullExpressionValue(var26, "format(...)");
                  var13 = var26;
                  var21.add(var13);
               }

               totalKg += perPylon * mount.storePositions(store).size();
            }
         }
      }

      if (this.definition.getMaxPayloadKg() > 0.0 && totalKg > this.definition.getMaxPayloadKg() + 1.0E-6) {
         Collection var16 = errors;
         String var17 = "Total payload (%.0f kg) exceeds %.0f kg limit.";
         Locale var19 = Locale.ROOT;
         Object[] var20 = new Object[]{totalKg, this.definition.getMaxPayloadKg()};
         String var27 = String.format(var19, var17, Arrays.copyOf(var20, var20.length));
         Intrinsics.checkNotNullExpressionValue(var27, "format(...)");
         var17 = var27;
         var16.add(var17);
      }

      return errors;
   }

   // $VF: synthetic method
   public static List massErrors$default(AircraftArmamentSnapshot var0, Map var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.selections;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.counts;
      }

      return var0.massErrors(var1, var2);
   }

   @NotNull
   public final List<String> loadoutErrors(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> quantities) {
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(quantities, "quantities");
      return CollectionsKt.plus(
         this.massErrors(choices, quantities), this.definition.getLoadoutRules().evaluate(choices, this.massPerMount(choices, quantities))
      );
   }

   // $VF: synthetic method
   public static List loadoutErrors$default(AircraftArmamentSnapshot var0, Map var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.selections;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.counts;
      }

      return var0.loadoutErrors(var1, var2);
   }

   public final int maxCopies(@NotNull AircraftMountView mount, @NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftPylonRacks var10000 = AircraftPylonRacks.INSTANCE;
      int var10001 = this.definition.getMaxWeaponsPerPylon();
      int var10002 = mount.getMaxWeaponsPerPylon();
      Integer var10005 = store.getCapacity();
      return var10000.maxCopies(
         var10001,
         var10002,
         store.getMaxPerPylon(),
         store.getCategory(),
         var10005 != null ? var10005 : 1,
         store.getMassKg(),
         mount.getMaxPylonMassKg(),
         mount.getInternal(),
         store.getRackMassKg(),
         store.getSelectionMassKg(),
         store.getFixedRackCount()
      );
   }

   private final Map<String, AircraftStoreAttachment.Layout> getRackLayout() {
      Lazy var1 = this.rackLayout$delegate;
      return (Map<String, AircraftStoreAttachment.Layout>)var1.getValue();
   }

   private final List<Vec3> sweepOffsets(AircraftMountView mount, double speed) {
      List var10000;
      if (mount.getSweepFrames().isEmpty()) {
         var10000 = null;
      } else {
         Iterable $this$map$iv = (Iterable)CollectionsKt.getIndices(mount.getPositions());
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;
         Iterator var9 = $this$map$iv.iterator();

         while (var9.hasNext()) {
            int item$iv$iv = ((IntIterator)var9).nextInt();
            int $i$a$_map_AircraftArmamentSnapshot$sweepOffsets$1 = 0;
            destination$iv$iv.add(mount.position(item$iv$iv, speed).subtract(mount.getPositions().get(item$iv$iv)));
         }

         var10000 = (List)destination$iv$iv;
      }

      return var10000;
   }

   private final List<Vec3> sweepOffsetsAtFraction(AircraftMountView mount, double fraction) {
      List var10000;
      if (mount.getSweepFrames().isEmpty()) {
         var10000 = null;
      } else {
         Iterable $this$map$iv = (Iterable)CollectionsKt.getIndices(mount.getPositions());
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;
         Iterator var9 = $this$map$iv.iterator();

         while (var9.hasNext()) {
            int item$iv$iv = ((IntIterator)var9).nextInt();
            int $i$a$_map_AircraftArmamentSnapshot$sweepOffsetsAtFraction$1 = 0;
            destination$iv$iv.add(mount.positionAtFraction(item$iv$iv, fraction).subtract(mount.getPositions().get(item$iv$iv)));
         }

         var10000 = (List)destination$iv$iv;
      }

      return var10000;
   }

   @NotNull
   public final List<Vec3> rackPositions(@NotNull AircraftMountView mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      AircraftStoreAttachment.Layout var10000 = this.getRackLayout().get(mount.getId());
      if (var10000 != null) {
         List var2 = var10000.getPoints();
         if (var2 != null) {
            return var2;
         }
      }

      return CollectionsKt.emptyList();
   }

   @NotNull
   public final List<Vec3> rackPositions(@NotNull AircraftMountView mount, double speed) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Iterable $this$map$iv = this.rackPlacements(mount, speed);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftStoreAttachment.Placement it = (AircraftStoreAttachment.Placement)item$iv$iv;
         int $i$a$_map_AircraftArmamentSnapshot$rackPositions$1 = 0;
         destination$iv$iv.add(it.getPoint());
      }

      return (List<Vec3>)destination$iv$iv;
   }

   @NotNull
   public final List<Vec3> rackPositionsAtSweep(@NotNull AircraftMountView mount, double fraction) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Iterable $this$map$iv = this.rackPlacementsAtSweep(mount, fraction);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftStoreAttachment.Placement it = (AircraftStoreAttachment.Placement)item$iv$iv;
         int $i$a$_map_AircraftArmamentSnapshot$rackPositionsAtSweep$1 = 0;
         destination$iv$iv.add(it.getPoint());
      }

      return (List<Vec3>)destination$iv$iv;
   }

   @NotNull
   public final List<AircraftStoreAttachment.Placement> rackPlacements(@NotNull AircraftMountView mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      AircraftStoreAttachment.Layout var10000 = this.getRackLayout().get(mount.getId());
      if (var10000 != null) {
         List var2 = var10000.getPlacements();
         if (var2 != null) {
            return var2;
         }
      }

      return CollectionsKt.emptyList();
   }

   @NotNull
   public final List<AircraftStoreAttachment.Placement> rackPlacements(@NotNull AircraftMountView mount, double speed) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      List neutral = this.rackPlacements(mount);
      List var10000 = this.sweepOffsets(mount, speed);
      if (var10000 == null) {
         return neutral;
      } else {
         List offsets = var10000;
         Iterable $this$mapIndexed$iv = neutral;
         int $i$f$mapIndexed = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var14 = index$iv$iv++;
            if (var14 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            AircraftStoreAttachment.Placement placement = (AircraftStoreAttachment.Placement)item$iv$iv;
            int $i$a$_mapIndexed_AircraftArmamentSnapshot$rackPlacements$1 = 0;
            Integer var18 = placement.getPosition();
            int it = var18.intValue();
            int $i$a$_takeIf_AircraftArmamentSnapshot$rackPlacements$1$1 = 0;
            boolean var23 = 0 <= it ? it < offsets.size() : false;
            destination$iv$iv.add(placement.translated((Vec3)offsets.get((var23 ? var18 : null) != null ? var23 ? var18 : null : var14 % offsets.size())));
         }

         return (List<AircraftStoreAttachment.Placement>)destination$iv$iv;
      }
   }

   @NotNull
   public final List<AircraftStoreAttachment.Placement> rackPlacementsAtSweep(@NotNull AircraftMountView mount, double fraction) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      List neutral = this.rackPlacements(mount);
      List var10000 = this.sweepOffsetsAtFraction(mount, fraction);
      if (var10000 == null) {
         return neutral;
      } else {
         List offsets = var10000;
         Iterable $this$mapIndexed$iv = neutral;
         int $i$f$mapIndexed = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var14 = index$iv$iv++;
            if (var14 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            AircraftStoreAttachment.Placement placement = (AircraftStoreAttachment.Placement)item$iv$iv;
            int $i$a$_mapIndexed_AircraftArmamentSnapshot$rackPlacementsAtSweep$1 = 0;
            Integer var18 = placement.getPosition();
            int it = var18.intValue();
            int $i$a$_takeIf_AircraftArmamentSnapshot$rackPlacementsAtSweep$1$1 = 0;
            boolean var23 = 0 <= it ? it < offsets.size() : false;
            destination$iv$iv.add(placement.translated((Vec3)offsets.get((var23 ? var18 : null) != null ? var23 ? var18 : null : var14 % offsets.size())));
         }

         return (List<AircraftStoreAttachment.Placement>)destination$iv$iv;
      }
   }

   @NotNull
   public final List<AircraftStoreAttachment.AdapterPlacement> rackAdapters(@NotNull AircraftMountView mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      AircraftStoreAttachment.Layout var10000 = this.getRackLayout().get(mount.getId());
      if (var10000 != null) {
         List var2 = var10000.getAdapters();
         if (var2 != null) {
            return var2;
         }
      }

      return CollectionsKt.emptyList();
   }

   @NotNull
   public final List<AircraftStoreAttachment.AdapterPlacement> rackAdapters(@NotNull AircraftMountView mount, double speed) {
      List var16;
      label24: {
         Intrinsics.checkNotNullParameter(mount, "mount");
         AircraftStoreAttachment.Layout var10000 = this.getRackLayout().get(mount.getId());
         if (var10000 != null) {
            var16 = var10000.getAdapters();
            if (var16 != null) {
               break label24;
            }
         }

         var16 = CollectionsKt.emptyList();
      }

      List neutral = var16;
      var16 = this.sweepOffsets(mount, speed);
      if (var16 == null) {
         return neutral;
      } else {
         List offsets = var16;
         Iterable $this$map$iv = neutral;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftStoreAttachment.AdapterPlacement it = (AircraftStoreAttachment.AdapterPlacement)item$iv$iv;
            int $i$a$_map_AircraftArmamentSnapshot$rackAdapters$1 = 0;
            destination$iv$iv.add(it.translated((Vec3)offsets.get(it.getPosition())));
         }

         return (List<AircraftStoreAttachment.AdapterPlacement>)destination$iv$iv;
      }
   }

   @NotNull
   public final List<AircraftStoreAttachment.AdapterPlacement> rackAdaptersAtSweep(@NotNull AircraftMountView mount, double fraction) {
      List var16;
      label24: {
         Intrinsics.checkNotNullParameter(mount, "mount");
         AircraftStoreAttachment.Layout var10000 = this.getRackLayout().get(mount.getId());
         if (var10000 != null) {
            var16 = var10000.getAdapters();
            if (var16 != null) {
               break label24;
            }
         }

         var16 = CollectionsKt.emptyList();
      }

      List neutral = var16;
      var16 = this.sweepOffsetsAtFraction(mount, fraction);
      if (var16 == null) {
         return neutral;
      } else {
         List offsets = var16;
         Iterable $this$map$iv = neutral;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftStoreAttachment.AdapterPlacement it = (AircraftStoreAttachment.AdapterPlacement)item$iv$iv;
            int $i$a$_map_AircraftArmamentSnapshot$rackAdaptersAtSweep$1 = 0;
            destination$iv$iv.add(it.translated((Vec3)offsets.get(it.getPosition())));
         }

         return (List<AircraftStoreAttachment.AdapterPlacement>)destination$iv$iv;
      }
   }

   public final boolean storePresent(@NotNull AircraftMountView mount, int position, @NotNull Function<String, Integer> nativeAmmo) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(nativeAmmo, "nativeAmmo");
      AircraftStoreView var10000 = this.stores.get(this.selections.get(mount.getId()));
      if (var10000 == null) {
         return false;
      } else {
         AircraftStoreView store = var10000;
         if (!store.getNativePayloadModel()) {
            return this.storePresent(mount, position);
         } else {
            int var5 = mount.getPositions().size();
            Integer var10001 = this.counts.get(mount.getId());
            int var6 = var10001 != null ? var10001 : 1;
            List var10003 = mount.getNativeWeaponIds().get(store.getId());
            if (var10003 == null) {
               var10003 = CollectionsKt.emptyList();
            }

            return AircraftNativePayloadVisibility.present(var5, var6, position, var10003, nativeAmmo);
         }
      }
   }

   public final boolean storePresent(@NotNull AircraftMountView mount, int position) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      AircraftStoreView var10000 = this.stores.get(this.selections.get(mount.getId()));
      if (var10000 == null) {
         return false;
      } else {
         AircraftStoreView store = var10000;
         if (store.getNativePayloadModel()) {
            return false;
         } else if (!RELEASED_ONE_BY_ONE.contains(store.getCategory()) && !store.getGuidedAirToAir()) {
            return true;
         } else {
            Integer var5 = store.getCapacity();
            int capacity = var5 != null ? var5 : 1;
            Integer var6 = this.fired.get(mount.getId());
            int var7 = var6 != null ? var6 : 0;
            int var10001 = (capacity - 1) * mount.getPositions().size();
            Integer var10002 = this.counts.get(mount.getId());
            return var7 < var10001 * (var10002 != null ? var10002 : 1) + position + 1;
         }
      }
   }

   @NotNull
   public final Set<String> visibleBones() {
      Set var1 = SetsKt.createSetBuilder();
      Set $this$visibleBones_u24lambda_u2417 = var1;
      int $i$a$_buildSet_AircraftArmamentSnapshot$visibleBones$1 = 0;

      for (AircraftMountView mount : this.definition.getMounts()) {
         List var10000 = mount.getGroups().get(this.selections.get(mount.getId()));
         if (var10000 != null) {
            Collection p0 = var10000;
            int $i$a$_let_AircraftArmamentSnapshot$visibleBones$1$1 = 0;
            $this$visibleBones_u24lambda_u2417.addAll(p0);
         }
      }

      Set var8 = Collections.unmodifiableSet(SetsKt.build(var1));
      Intrinsics.checkNotNullExpressionValue(var8, "unmodifiableSet(...)");
      return var8;
   }

   @NotNull
   public final Set<String> allStoreBones() {
      Set var1 = SetsKt.createSetBuilder();
      Set $this$allStoreBones_u24lambda_u2420 = var1;
      int $i$a$_buildSet_AircraftArmamentSnapshot$allStoreBones$1 = 0;
      Iterable $this$forEach$iv = this.definition.getNeutralGroups().values();
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         Collection p0 = (Collection)element$iv;
         int $i$a$_forEach_AircraftArmamentSnapshot$allStoreBones$1$1 = 0;
         $this$allStoreBones_u24lambda_u2420.addAll(p0);
      }

      $this$forEach$iv = this.definition.getMounts();
      $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         AircraftMountView mount = (AircraftMountView)element$iv;
         int $i$a$_forEach_AircraftArmamentSnapshot$allStoreBones$1$2 = 0;
         Iterable $this$forEach$ivx = mount.getGroups().values();
         int $i$f$forEachx = 0;

         for (Object element$ivx : $this$forEach$ivx) {
            Collection p0 = (Collection)element$ivx;
            int $i$a$_forEach_AircraftArmamentSnapshot$allStoreBones$1$2$1 = 0;
            $this$allStoreBones_u24lambda_u2420.addAll(p0);
         }
      }

      Set var10000 = Collections.unmodifiableSet(SetsKt.build(var1));
      Intrinsics.checkNotNullExpressionValue(var10000, "unmodifiableSet(...)");
      return var10000;
   }

   @NotNull
   public final UUID component1() {
      return this.vehicle;
   }

   public final int component2() {
      return this.entityId;
   }

   public final long component3() {
      return this.revision;
   }

   @NotNull
   public final AircraftDefinitionView component4() {
      return this.definition;
   }

   @NotNull
   public final Map<String, AircraftStoreView> component5() {
      return this.stores;
   }

   @NotNull
   public final Map<String, String> component6() {
      return this.selections;
   }

   @NotNull
   public final Map<String, Map<String, String>> component7() {
      return this.presets;
   }

   @Nullable
   public final Vec3 component8() {
      return this.point;
   }

   public final boolean component9() {
      return this.podActive;
   }

   @NotNull
   public final String component10() {
      return this.message;
   }

   @NotNull
   public final Map<String, Integer> component11() {
      return this.fired;
   }

   @NotNull
   public final String component12() {
      return this.seekPair;
   }

   public final int component13() {
      return this.seekStatus;
   }

   @Nullable
   public final AircraftSeekView component14() {
      return this.seek;
   }

   @NotNull
   public final Map<String, Integer> component15() {
      return this.counts;
   }

   @NotNull
   public final List<AircraftDesignationMark> component16() {
      return this.marks;
   }

   public final boolean component17() {
      return this.messageError;
   }

   public final boolean component18() {
      return this.ammoExempt;
   }

   @NotNull
   public final Map<String, Integer> component19() {
      return this.paid;
   }

   @NotNull
   public final Map<String, Map<String, Integer>> component20() {
      return this.presetCosts;
   }

   @Nullable
   public final AircraftHelmetSight.Sight component21() {
      return this.helmetSight;
   }

   @NotNull
   public final AircraftArmamentSnapshot copy(
      @NotNull UUID vehicle,
      int entityId,
      long revision,
      @NotNull AircraftDefinitionView definition,
      @NotNull Map<String, AircraftStoreView> stores,
      @NotNull Map<String, String> selections,
      @NotNull Map<String, ? extends Map<String, String>> presets,
      @Nullable Vec3 point,
      boolean podActive,
      @NotNull String message,
      @NotNull Map<String, Integer> fired,
      @NotNull String seekPair,
      int seekStatus,
      @Nullable AircraftSeekView seek,
      @NotNull Map<String, Integer> counts,
      @NotNull List<AircraftDesignationMark> marks,
      boolean messageError,
      boolean ammoExempt,
      @NotNull Map<String, Integer> paid,
      @NotNull Map<String, ? extends Map<String, Integer>> presetCosts,
      @Nullable AircraftHelmetSight.Sight helmetSight
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(stores, "stores");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(presets, "presets");
      Intrinsics.checkNotNullParameter(message, "message");
      Intrinsics.checkNotNullParameter(fired, "fired");
      Intrinsics.checkNotNullParameter(seekPair, "seekPair");
      Intrinsics.checkNotNullParameter(counts, "counts");
      Intrinsics.checkNotNullParameter(marks, "marks");
      Intrinsics.checkNotNullParameter(paid, "paid");
      Intrinsics.checkNotNullParameter(presetCosts, "presetCosts");
      return new AircraftArmamentSnapshot(
         vehicle,
         entityId,
         revision,
         definition,
         stores,
         selections,
         presets,
         point,
         podActive,
         message,
         fired,
         seekPair,
         seekStatus,
         seek,
         counts,
         marks,
         messageError,
         ammoExempt,
         paid,
         presetCosts,
         helmetSight
      );
   }

   // $VF: synthetic method
   public static AircraftArmamentSnapshot copy$default(
      AircraftArmamentSnapshot var0,
      UUID var1,
      int var2,
      long var3,
      AircraftDefinitionView var5,
      Map var6,
      Map var7,
      Map var8,
      Vec3 var9,
      boolean var10,
      String var11,
      Map var12,
      String var13,
      int var14,
      AircraftSeekView var15,
      Map var16,
      List var17,
      boolean var18,
      boolean var19,
      Map var20,
      Map var21,
      AircraftHelmetSight.Sight var22,
      int var23,
      Object var24
   ) {
      if ((var23 & 1) != 0) {
         var1 = var0.vehicle;
      }

      if ((var23 & 2) != 0) {
         var2 = var0.entityId;
      }

      if ((var23 & 4) != 0) {
         var3 = var0.revision;
      }

      if ((var23 & 8) != 0) {
         var5 = var0.definition;
      }

      if ((var23 & 16) != 0) {
         var6 = var0.stores;
      }

      if ((var23 & 32) != 0) {
         var7 = var0.selections;
      }

      if ((var23 & 64) != 0) {
         var8 = var0.presets;
      }

      if ((var23 & 128) != 0) {
         var9 = var0.point;
      }

      if ((var23 & 256) != 0) {
         var10 = var0.podActive;
      }

      if ((var23 & 512) != 0) {
         var11 = var0.message;
      }

      if ((var23 & 1024) != 0) {
         var12 = var0.fired;
      }

      if ((var23 & 2048) != 0) {
         var13 = var0.seekPair;
      }

      if ((var23 & 4096) != 0) {
         var14 = var0.seekStatus;
      }

      if ((var23 & 8192) != 0) {
         var15 = var0.seek;
      }

      if ((var23 & 16384) != 0) {
         var16 = var0.counts;
      }

      if ((var23 & 32768) != 0) {
         var17 = var0.marks;
      }

      if ((var23 & 65536) != 0) {
         var18 = var0.messageError;
      }

      if ((var23 & 131072) != 0) {
         var19 = var0.ammoExempt;
      }

      if ((var23 & 262144) != 0) {
         var20 = var0.paid;
      }

      if ((var23 & 524288) != 0) {
         var21 = var0.presetCosts;
      }

      if ((var23 & 1048576) != 0) {
         var22 = var0.helmetSight;
      }

      return var0.copy(
         var1, var2, var3, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19, var20, var21, var22
      );
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftArmamentSnapshot(vehicle="
         + this.vehicle
         + ", entityId="
         + this.entityId
         + ", revision="
         + this.revision
         + ", definition="
         + this.definition
         + ", stores="
         + this.stores
         + ", selections="
         + this.selections
         + ", presets="
         + this.presets
         + ", point="
         + this.point
         + ", podActive="
         + this.podActive
         + ", message="
         + this.message
         + ", fired="
         + this.fired
         + ", seekPair="
         + this.seekPair
         + ", seekStatus="
         + this.seekStatus
         + ", seek="
         + this.seek
         + ", counts="
         + this.counts
         + ", marks="
         + this.marks
         + ", messageError="
         + this.messageError
         + ", ammoExempt="
         + this.ammoExempt
         + ", paid="
         + this.paid
         + ", presetCosts="
         + this.presetCosts
         + ", helmetSight="
         + this.helmetSight
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.vehicle.hashCode();
      result = result * 31 + Integer.hashCode(this.entityId);
      result = result * 31 + Long.hashCode(this.revision);
      result = result * 31 + this.definition.hashCode();
      result = result * 31 + this.stores.hashCode();
      result = result * 31 + this.selections.hashCode();
      result = result * 31 + this.presets.hashCode();
      result = result * 31 + (this.point == null ? 0 : this.point.hashCode());
      result = result * 31 + Boolean.hashCode(this.podActive);
      result = result * 31 + this.message.hashCode();
      result = result * 31 + this.fired.hashCode();
      result = result * 31 + this.seekPair.hashCode();
      result = result * 31 + Integer.hashCode(this.seekStatus);
      result = result * 31 + (this.seek == null ? 0 : this.seek.hashCode());
      result = result * 31 + this.counts.hashCode();
      result = result * 31 + this.marks.hashCode();
      result = result * 31 + Boolean.hashCode(this.messageError);
      result = result * 31 + Boolean.hashCode(this.ammoExempt);
      result = result * 31 + this.paid.hashCode();
      result = result * 31 + this.presetCosts.hashCode();
      return result * 31 + (this.helmetSight == null ? 0 : this.helmetSight.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftArmamentSnapshot var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
         return false;
      } else if (this.entityId != var2.entityId) {
         return false;
      } else if (this.revision != var2.revision) {
         return false;
      } else if (!Intrinsics.areEqual(this.definition, var2.definition)) {
         return false;
      } else if (!Intrinsics.areEqual(this.stores, var2.stores)) {
         return false;
      } else if (!Intrinsics.areEqual(this.selections, var2.selections)) {
         return false;
      } else if (!Intrinsics.areEqual(this.presets, var2.presets)) {
         return false;
      } else if (!Intrinsics.areEqual(this.point, var2.point)) {
         return false;
      } else if (this.podActive != var2.podActive) {
         return false;
      } else if (!Intrinsics.areEqual(this.message, var2.message)) {
         return false;
      } else if (!Intrinsics.areEqual(this.fired, var2.fired)) {
         return false;
      } else if (!Intrinsics.areEqual(this.seekPair, var2.seekPair)) {
         return false;
      } else if (this.seekStatus != var2.seekStatus) {
         return false;
      } else if (!Intrinsics.areEqual(this.seek, var2.seek)) {
         return false;
      } else if (!Intrinsics.areEqual(this.counts, var2.counts)) {
         return false;
      } else if (!Intrinsics.areEqual(this.marks, var2.marks)) {
         return false;
      } else if (this.messageError != var2.messageError) {
         return false;
      } else if (this.ammoExempt != var2.ammoExempt) {
         return false;
      } else if (!Intrinsics.areEqual(this.paid, var2.paid)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.presetCosts, var2.presetCosts) ? false : Intrinsics.areEqual(this.helmetSight, var2.helmetSight);
      }
   }

   private static final Map rackLayout_delegate$lambda$6(AircraftArmamentSnapshot this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Iterable $this$associate$iv = this$0.definition.getMounts();
      int $i$f$associate = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateTo = 0;

      for (Object element$iv$iv : $this$associate$iv) {
         AircraftMountView mount = (AircraftMountView)element$iv$iv;
         int $i$a$_associate_AircraftArmamentSnapshot$rackLayout$2$1 = 0;
         AircraftStoreView store = this$0.stores.get(this$0.selections.get(mount.getId()));
         int var10000;
         if (store == null) {
            var10000 = 1;
         } else {
            Integer var32 = this$0.counts.get(mount.getId());
            var10000 = RangesKt.coerceIn(var32 != null ? var32 : 1, 1, this$0.maxCopies(mount, store));
         }

         int copies = var10000;
         String var33 = mount.getId();
         AircraftStoreAttachment.Layout var10001;
         if (store == null) {
            var10001 = new AircraftStoreAttachment.Layout(CollectionsKt.emptyList(), CollectionsKt.emptyList());
         } else {
            AircraftStoreAttachment var34 = AircraftStoreAttachment.INSTANCE;
            List var10002 = mount.getPositions();
            List var10003 = mount.getStations();
            boolean var10004 = mount instanceof AircraftPairView;
            boolean var10005 = mount.getInternal();
            AircraftStoreAttachment.Anchors var10006 = store.getAnchors();
            AircraftStoreAttachment.RackAdapter var10007 = mount.getRackAdapters().get(store.getId());
            if (var10007 == null) {
               var10007 = store.getRackAdapter();
            }

            Vec3 var10009 = store.getRackSpacing();
            Integer var10010 = store.getRackColumns();
            String var10011 = store.getId();
            boolean var10012 = mount.getRackAdapters().containsKey(store.getId()) || store.getPreferRackAdapter();
            List var14 = mount.storePositions(store);
            boolean var16 = var10012;
            String var17 = var10011;
            Integer var18 = var10010;
            Vec3 var19 = var10009;
            AircraftStoreAttachment.RackAdapter var21 = var10007;
            AircraftStoreAttachment.Anchors var22 = var10006;
            boolean var23 = var10005;
            boolean var24 = var10004;
            List var25 = var10003;
            List var26 = var10002;
            AircraftStoreAttachment var27 = var34;
            String var28 = var33;
            int $i$a$_takeIf_AircraftArmamentSnapshot$rackLayout$2$1$1 = 0;
            boolean var30 = var14.size() < mount.getPositions().size();
            var33 = var28;
            var10001 = var27.layout(
               var26,
               var25,
               var24,
               var23,
               var22,
               var21,
               copies,
               var19,
               var18,
               var17,
               var16,
               (var30 ? var14 : null) != null ? (Integer)CollectionsKt.single(var30 ? var14 : null) : null,
               mount.getPylonAdapter()
            );
         }

         Pair var31 = TuplesKt.to(var33, var10001);
         destination$iv$iv.put(var31.getFirst(), var31.getSecond());
      }

      return destination$iv$iv;
   }

   static {
      String[] var0 = new String[]{"LASER_GUIDED", "COMMAND_GUIDED", "BOMB", "CRUISE"};
      RELEASED_ONE_BY_ONE = SetsKt.setOf(var0);
   }

         public static final class Companion {
      private Companion() {
      }

      @Nullable
      public final AircraftArmamentSnapshot decode(@NotNull JsonObject json) {
         Intrinsics.checkNotNullParameter(json, "json");
         AircraftArmamentSnapshot.DecodeResult var2 = this.decodeResult(json);
         return (var2 instanceof AircraftArmamentSnapshot.DecodeResult.Ok ? (AircraftArmamentSnapshot.DecodeResult.Ok)var2 : null) != null
            ? (var2 instanceof AircraftArmamentSnapshot.DecodeResult.Ok ? (AircraftArmamentSnapshot.DecodeResult.Ok)var2 : null).getSnapshot()
            : null;
      }

      @NotNull
      public final AircraftArmamentSnapshot.DecodeResult decodeResult(@NotNull JsonObject json) {
         Intrinsics.checkNotNullParameter(json, "json");

         try {
            UUID vehicle = UUID.fromString(string$default(this, json, "Vehicle", 36, false, 8, null));
            int entityId = this.integer(json, "EntityId", 0, Integer.MAX_VALUE);
            JsonElement var178 = json.get("Revision");
            if (var178 == null) {
               throw new IllegalStateException("revision".toString());
            } else if (!var178.isJsonPrimitive() || !var178.getAsJsonPrimitive().isNumber()) {
               String var180 = "Failed requirement.";
               throw new IllegalArgumentException(var180.toString());
            } else {
               long raw = var178.getAsBigDecimal().longValueExact();
               int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$revision$1 = 0;
               if (raw < 0L) {
                  String var189 = "Failed requirement.";
                  throw new IllegalArgumentException(var189.toString());
               } else {
                  JsonObject it = json.getAsJsonObject("Definition");
                  if (it == null) {
                     throw new IllegalStateException("definition".toString());
                  } else {
                     JsonObject rawx = it;
                     if (this.integer(it, "Schema", 1, 1) != 1) {
                        String var185 = "Failed requirement.";
                        throw new IllegalArgumentException(var185.toString());
                     } else {
                        AircraftHelmetSight.Sight var649;
                        label801: {
                           AircraftHelmetSight.INSTANCE.validateSight(it);
                           JsonElement var183 = it.get("HelmetSight");
                           if (var183 != null) {
                              int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$helmetSight$1 = 0;
                              JsonElement var186 = !var183.isJsonNull() ? var183 : null;
                              if (var186 != null) {
                                 JsonObject pairs = var186.getAsJsonObject();
                                 if (pairs != null) {
                                    int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$helmetSight$2 = 0;
                                    String var10002 = pairs.get("Name").getAsString();
                                    Intrinsics.checkNotNullExpressionValue(var10002, "getAsString(...)");
                                    var649 = new AircraftHelmetSight.Sight(var10002, pairs.get("MaxOffBoresightDegrees").getAsDouble());
                                    break label801;
                                 }
                              }
                           }

                           var649 = null;
                        }

                        AircraftHelmetSight.Sight helmetSight = var649;
                        Map sharedAdapters = AircraftStoreAttachment.INSTANCE.sharedAdapters(it);
                        Map sharedPylons = AircraftStoreAttachment.INSTANCE.sharedPylonAdapters(it);
                        Iterable $this$map$iv = (Iterable)this.array(it, "Pairs", 32);
                        int $i$f$map = 0;
                        var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                        int $i$f$mapTo = 0;

                        for (Object item$iv$iv : $this$map$iv) {
                           JsonElement counts = (JsonElement)item$iv$iv;
                           int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$pairs$1 = 0;
                           JsonObject pair = counts.getAsJsonObject();
                           if (pair.has("Position")) {
                              String var287 = "Failed requirement.";
                              throw new IllegalArgumentException(var287.toString());
                           }

                           AircraftArmamentSnapshot.Companion var650 = AircraftArmamentSnapshot.Companion;
                           Intrinsics.checkNotNull(pair);
                           List rawPresets = var650.strings(pair, "AllowedStores", 256);
                           int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$1$allowed$1 = 0;
                           Iterable hasMessageError = rawPresets;
                           AircraftArmamentSnapshot.Companion messageError = AircraftArmamentSnapshot.Companion;
                           int $i$f$forEach = 0;

                           for (Object element$iv : hasMessageError) {
                              String p0 = (String)element$iv;
                              int $i$a$_forEach_AircraftArmamentSnapshot$Companion$decodeResult$pairs$1$allowed$1$1 = 0;
                              messageError.resource(p0);
                           }

                           List allowed = rawPresets;
                           Map groups = AircraftArmamentSnapshot.Companion.groups(pair, "StoreGroups");
                           var $this$all$iv = groups.keySet();
                           $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$1$allowed$1 = 0;
                           boolean var651;
                           if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                              var651 = true;
                           } else {
                              Iterator var329 = $this$all$iv.iterator();

                              while (true) {
                                 if (!var329.hasNext()) {
                                    var651 = true;
                                    break;
                                 }

                                 Object element$iv = var329.next();
                                 String itx = (String)element$iv;
                                 int $i$a$_all_AircraftArmamentSnapshot$Companion$decodeResult$pairs$1$1 = 0;
                                 if (!allowed.contains(itx)) {
                                    var651 = false;
                                    break;
                                 }
                              }
                           }

                           if (!var651) {
                              String var316 = "Failed requirement.";
                              throw new IllegalArgumentException(var316.toString());
                           }

                           String var700 = string$default(AircraftArmamentSnapshot.Companion, pair, "Id", 64, false, 8, null);
                           String var10003 = string$default(AircraftArmamentSnapshot.Companion, pair, "Name", 96, false, 8, null);
                           Vec3 var10004 = AircraftArmamentSnapshot.Companion.vector(pair.get("Left"), 4096.0);
                           Vec3 var10005 = AircraftArmamentSnapshot.Companion.vector(pair.get("Right"), 4096.0);
                           int var10008 = AircraftArmamentSnapshot.Companion.optionalInteger(pair, "MaxWeaponsPerPylon", 12);
                           double var10009 = AircraftArmamentSnapshot.Companion
                              .number(
                                 pair,
                                 "MaxPylonMassKg",
                                 AircraftArmamentSnapshot.Companion.number(rawx, "MaxPylonMassKg", Double.POSITIVE_INFINITY, 0.1, 100000.0),
                                 0.1,
                                 100000.0
                              );
                           List var10010 = AircraftMountSweep.Companion.decode(pair, 2);
                           List var10011 = AircraftArmamentSnapshot.Companion.stations(pair, sharedAdapters, sharedPylons);
                           Map var10012 = AircraftStoreAttachment.INSTANCE.mountAdapters(pair, sharedAdapters);
                           Map var10013 = AircraftArmamentSnapshot.Companion.nativeWeaponIds(pair, allowed);
                           JsonElement var10014 = pair.get("OneSidedPosition");
                           AircraftPairView var76 = new AircraftPairView(
                              var700,
                              var10003,
                              var10004,
                              var10005,
                              allowed,
                              groups,
                              var10008,
                              var10009,
                              var10010,
                              var10011,
                              var10012,
                              var10013,
                              Intrinsics.areEqual(var10014 != null ? var10014.getAsString() : null, "Left") ? 0 : 1,
                              AircraftStoreAttachment.INSTANCE.pylonAdapter(pair, sharedPylons, sharedAdapters)
                           );
                           destination$iv$iv.add(var76);
                        }

                        List var190 = (List)destination$iv$iv;
                        int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$2 = 0;
                        Iterable $this$map$ivx = var190;
                        $i$f$mapTo = 0;
                        var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                        int $i$f$mapTox = 0;

                        for (Object item$iv$iv : $this$map$ivx) {
                           AircraftPairView var288 = (AircraftPairView)item$iv$iv;
                           int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$pairs$2$1 = 0;
                           destination$iv$ivx.add(var288.getId());
                        }

                        if (CollectionsKt.distinct((List)destination$iv$ivx).size() != var190.size()) {
                           String var223 = "Failed requirement.";
                           throw new IllegalArgumentException(var223.toString());
                        } else {
                           Iterable $this$map$ivxx = (Iterable)this.array(rawx, "Singles", 32);
                           $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$2 = 0;
                           var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivxx, 10));
                           int $i$f$mapToxx = 0;

                           for (Object item$iv$iv : $this$map$ivxx) {
                              JsonElement var258 = (JsonElement)item$iv$iv;
                              int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$singles$1 = 0;
                              JsonObject mount = var258.getAsJsonObject();
                              if (mount.has("Left") || mount.has("Right")) {
                                 String var305 = "Failed requirement.";
                                 throw new IllegalArgumentException(var305.toString());
                              }

                              AircraftArmamentSnapshot.Companion var652 = AircraftArmamentSnapshot.Companion;
                              Intrinsics.checkNotNull(mount);
                              List var303 = var652.strings(mount, "AllowedStores", 256);
                              int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1 = 0;
                              Iterable var341 = var303;
                              AircraftArmamentSnapshot.Companion var354 = AircraftArmamentSnapshot.Companion;
                              int $i$f$forEach = 0;

                              for (Object element$iv : var341) {
                                 String p0 = (String)element$iv;
                                 int $i$a$_forEach_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1$1 = 0;
                                 var354.resource(p0);
                              }

                              List allowedx = var303;
                              Map groupsx = AircraftArmamentSnapshot.Companion.groups(mount, "StoreGroups");
                              var $this$all$ivx = groupsx.keySet();
                              $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1 = 0;
                              boolean var653;
                              if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                                 var653 = true;
                              } else {
                                 Iterator var342 = $this$all$ivx.iterator();

                                 while (true) {
                                    if (!var342.hasNext()) {
                                       var653 = true;
                                       break;
                                    }

                                    Object element$iv = var342.next();
                                    String itx = (String)element$iv;
                                    int $i$a$_all_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$1 = 0;
                                    if (!allowedx.contains(itx)) {
                                       var653 = false;
                                       break;
                                    }
                                 }
                              }

                              if (!var653) {
                                 String var333 = "Failed requirement.";
                                 throw new IllegalArgumentException(var333.toString());
                              }

                              JsonElement var654 = mount.get("Internal");
                              boolean isInternal = var654 != null ? var654.getAsBoolean() : false;
                              $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1 = isInternal
                                 ? (
                                    mount.has("MaxWeaponsPerPylon") && !mount.get("MaxWeaponsPerPylon").isJsonNull()
                                       ? AircraftArmamentSnapshot.Companion.optionalInteger(mount, "MaxWeaponsPerPylon", 12)
                                       : (
                                          rawx.has("MaxWeaponsPerPylon") && !rawx.get("MaxWeaponsPerPylon").isJsonNull()
                                             ? AircraftArmamentSnapshot.Companion.optionalInteger(rawx, "MaxWeaponsPerPylon", 12)
                                             : 512
                                       )
                                 )
                                 : AircraftArmamentSnapshot.Companion.optionalInteger(mount, "MaxWeaponsPerPylon", 12);
                              String var655 = string$default(AircraftArmamentSnapshot.Companion, mount, "Id", 64, false, 8, null);
                              String var10001 = string$default(AircraftArmamentSnapshot.Companion, mount, "Name", 96, false, 8, null);
                              Vec3 var701 = AircraftArmamentSnapshot.Companion.vector(mount.get("Position"), 128.0);
                              List var707 = allowedx;
                              Map var711 = groupsx;
                              int var716 = $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1;
                              double var10006 = AircraftArmamentSnapshot.Companion
                                 .number(
                                    mount,
                                    "MaxPylonMassKg",
                                    AircraftArmamentSnapshot.Companion.number(rawx, "MaxPylonMassKg", Double.POSITIVE_INFINITY, 0.1, 100000.0),
                                    0.1,
                                    100000.0
                                 );
                              boolean var10007 = isInternal;
                              JsonElement var730 = mount.get("QuantitySelectable");
                              boolean var731 = var730 != null ? var730.getAsBoolean() : isInternal;
                              List var735 = AircraftMountSweep.Companion.decode(mount, 1);
                              List var739 = AircraftArmamentSnapshot.Companion.stations(mount, sharedAdapters, sharedPylons);
                              Map var744 = AircraftStoreAttachment.INSTANCE.mountAdapters(mount, sharedAdapters);
                              Map var748 = AircraftArmamentSnapshot.Companion.nativeWeaponIds(mount, allowedx);
                              String var753;
                              if (mount.get("Mirror") != null) {
                                 Map var35 = var748;
                                 Map var36 = var744;
                                 List $this$associate$iv = var739;
                                 List rawCosts = var735;
                                 boolean $i$f$associate = var731;
                                 double $this$associateTo$iv$iv = var10006;
                                 Vec3 var46 = var701;
                                 String var47 = var10001;
                                 String var48 = var655;
                                 int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$2 = 0;
                                 String $this$associate$ivx = string$default(AircraftArmamentSnapshot.Companion, mount, "Mirror", 64, false, 8, null);
                                 var655 = var48;
                                 var10001 = var47;
                                 var701 = var46;
                                 var707 = allowedx;
                                 var711 = groupsx;
                                 var716 = $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$singles$1$allowed$1;
                                 var10006 = $this$associateTo$iv$iv;
                                 var10007 = isInternal;
                                 var731 = $i$f$associate;
                                 var735 = rawCosts;
                                 var739 = $this$associate$iv;
                                 var744 = var36;
                                 var748 = var35;
                                 var753 = $this$associate$ivx;
                              } else {
                                 var753 = null;
                              }

                              AircraftStoreAttachment.PylonAdapter var94 = AircraftStoreAttachment.INSTANCE.pylonAdapter(mount, sharedPylons, sharedAdapters);
                              String var95 = var753;
                              Map var96 = var748;
                              Map var97 = var744;
                              List var98 = var739;
                              List var99 = var735;
                              boolean var100 = var731;
                              boolean var101 = var10007;
                              double var102 = var10006;
                              int var104 = var716;
                              Map var105 = var711;
                              List var106 = var707;
                              Vec3 var107 = var701;
                              String var108 = var10001;
                              String var109 = var655;
                              AircraftSingleView var606 = new AircraftSingleView(
                                 var109, var108, var107, var106, var105, var104, var102, var101, var100, var99, var98, var97, var96, var95, var94
                              );
                              destination$iv$ivxx.add(var606);
                           }

                           List singles = (List)destination$iv$ivxx;
                           if (var190.size() + singles.size() > 32) {
                              String var206 = "Failed requirement.";
                              throw new IllegalArgumentException(var206.toString());
                           } else {
                              Iterable $this$map$ivxxx = var190;
                              $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$2 = 0;
                              var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivxxx, 10));
                              $i$f$mapToxx = 0;

                              for (Object item$iv$iv : $this$map$ivxxx) {
                                 AircraftPairView var259 = (AircraftPairView)item$iv$iv;
                                 int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$1 = 0;
                                 String var607 = var259.getId();
                                 destination$iv$ivxxx.add(var607);
                              }

                              var var656 = (Collection & List)destination$iv$ivxxx;
                              Iterable var195 = singles;
                              Collection var75 = var656;
                              $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$pairs$2 = 0;
                              var destination$iv$ivxxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var195, 10));
                              $i$f$mapToxx = 0;

                              for (Object item$iv$iv : var195) {
                                 AircraftSingleView var260 = (AircraftSingleView)item$iv$iv;
                                 int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$2 = 0;
                                 String var609 = var260.getId();
                                 destination$iv$ivxxxx.add(var609);
                              }

                              List var608 = (List)destination$iv$ivxxxx;
                              boolean var196 = CollectionsKt.distinct(CollectionsKt.plus(var75, var608)).size() == var190.size() + singles.size();
                              if (!var196) {
                                 String var205 = "Failed requirement.";
                                 throw new IllegalArgumentException(var205.toString());
                              } else {
                                 Object pod = null;
                                 Object var657 = null;
                                 label890: {
                                    JsonElement var202 = rawx.get("Pod");
                                    if (var202 != null) {
                                       int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$pod$1 = 0;
                                       JsonElement var208 = !var202.isJsonNull() ? var202 : null;
                                       if (var208 != null) {
                                          JsonObject var217 = var208.getAsJsonObject();
                                          if (var217 != null) {
                                             $i$f$mapTox = 0;
                                             float yaw = (float)AircraftArmamentSnapshot.Companion.number(var217, "YawLimit", 170.0, 1.0, 180.0);
                                             float min = (float)AircraftArmamentSnapshot.Companion.number(var217, "PitchMin", -90.0, -90.0, 90.0);
                                             float max = (float)AircraftArmamentSnapshot.Companion.number(var217, "PitchMax", 20.0, -90.0, 90.0);
                                             if (!(min < max)) {
                                                String var314 = "Failed requirement.";
                                                throw new IllegalArgumentException(var314.toString());
                                             }

                                             String var658;
                                             if (var217.get("Mount") != null) {
                                                int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$pod$2$mount$1 = 0;
                                                var658 = string$default(AircraftArmamentSnapshot.Companion, var217, "Mount", 64, false, 8, null);
                                             } else {
                                                var658 = null;
                                             }

                                             String mountx = var658;
                                             var657 = new AircraftPodView(
                                                AircraftArmamentSnapshot.Companion.vector(var217.get("Position"), 4096.0),
                                                yaw,
                                                min,
                                                max,
                                                string$default(AircraftArmamentSnapshot.Companion, var217, "Source", 512, false, 8, null),
                                                AircraftArmamentSnapshot.Companion.number(var217, "MaxZoom", 24.0, 1.0, 64.0),
                                                AircraftArmamentSnapshot.Companion.number(var217, "Range", 8192.0, 1.0, 8192.0),
                                                mountx,
                                                mountx == null ? 0 : AircraftArmamentSnapshot.Companion.integer(var217, "MountPosition", 0, 1)
                                             );
                                             break label890;
                                          }
                                       }
                                    }

                                    var657 = null;
                                 }

                                 AircraftPodView _pod = (AircraftPodView)var657;
                                 label923: {
                                    if (_pod != null) {
                                       String var203 = _pod.getMount();
                                       if (var203 != null) {
                                          int var666 = 0;
                                          String mountx = var203;
                                          $i$f$mapToxx = 0;
                                          Iterable $this$firstOrNull$iv = var190;
                                          $i$f$mapTox = 0;
                                          Object _pairFound = null;
                                          Iterator var262 = $this$firstOrNull$iv.iterator();

                                          while (true) {
                                             if (var262.hasNext()) {
                                                Object element$iv = var262.next();
                                                AircraftPairView itx = (AircraftPairView)element$iv;
                                                int $i$a$_firstOrNull_AircraftArmamentSnapshot$Companion$decodeResult$3$positions$1 = 0;
                                                if (!Intrinsics.areEqual(itx.getId(), mountx)) {
                                                   continue;
                                                }

                                                _pairFound = element$iv;
                                                break;
                                             }

                                             _pairFound = null;
                                             break;
                                          }

                                          label944: {
                                             AircraftPairView var661 = (AircraftPairView)_pairFound;
                                             if (var661 != null) {
                                                List var662 = var661.getPositions();
                                                if (var662 != null) {
                                                   var666 = var662.size();
                                                   break label944;
                                                }
                                             }

                                             Iterable $this$firstOrNull$ivx = singles;
                                             int $i$f$firstOrNull = 0;
                                             Object _singleFound = null;
                                             Iterator var307 = $this$firstOrNull$ivx.iterator();

                                             while (true) {
                                                if (!var307.hasNext()) {
                                                   _singleFound = null;
                                                   break;
                                                }

                                                Object element$iv = var307.next();
                                                AircraftSingleView itx = (AircraftSingleView)element$iv;
                                                int $i$a$_firstOrNull_AircraftArmamentSnapshot$Companion$decodeResult$3$positions$2 = 0;
                                                if (Intrinsics.areEqual(itx.getId(), mountx)) {
                                                   _singleFound = element$iv;
                                                   break;
                                                }
                                             }

                                             AircraftSingleView var664 = (AircraftSingleView)_singleFound;
                                             if (var664 == null) {
                                                throw new IllegalStateException("unknown pod station".toString());
                                             }

                                             List var665 = var664.getPositions();
                                             if (var665 == null) {
                                                throw new IllegalStateException("unknown pod station".toString());
                                             }

                                             var666 = var665.size();
                                          }

                                          int positions = var666;
                                          if (_pod.getMountPosition() >= positions) {
                                             String var244 = "Failed requirement.";
                                             throw new IllegalArgumentException(var244.toString());
                                          }
                                          break label923;
                                       }
                                    }

                                    var649 = null;
                                 }

                                 String var667 = string$default(this, rawx, "Name", 96, false, 8, null);
                                 List var690 = this.strings(rawx, "BuiltInWeapons", 64);
                                 List var209 = Collections.unmodifiableList(var190);
                                 Intrinsics.checkNotNullExpressionValue(var209, "unmodifiableList(...)");
                                 Map var712 = this.groups(rawx, "StoreGroups");
                                 List var210 = Collections.unmodifiableList(singles);
                                 Intrinsics.checkNotNullExpressionValue(var210, "unmodifiableList(...)");
                                 double var722 = this.number(rawx, "MaxPayloadKg", 0.0, 0.0, 100000.0);
                                 int var726 = this.optionalInteger(rawx, "MaxWeaponsPerPylon", 1);
                                 $this$map$ivx = var190;
                                 AircraftLoadoutRules.Companion var86 = AircraftLoadoutRules.Companion;
                                 int var85 = var726;
                                 double var83 = var722;
                                 Map var81 = var712;
                                 List var78 = var690;
                                 String var610 = var667;
                                 $i$f$mapTo = 0;
                                 destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                                 $i$f$mapTox = 0;

                                 for (Object item$iv$iv : $this$map$ivx) {
                                    AircraftPairView var293 = (AircraftPairView)item$iv$iv;
                                    int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$definition$1 = 0;
                                    String var89 = var293.getId();
                                    destination$iv$ivx.add(var89);
                                 }

                                 List var88 = (List)destination$iv$ivx;
                                 Collection var740 = var88;
                                 $this$map$ivx = singles;
                                 Collection var636 = var740;
                                 $i$f$mapTo = 0;
                                 destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                                 $i$f$mapTox = 0;

                                 for (Object item$iv$iv : $this$map$ivx) {
                                    AircraftSingleView var294 = (AircraftSingleView)item$iv$iv;
                                    int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeResult$definition$2 = 0;
                                    String var90 = var294.getId();
                                    destination$iv$ivx.add(var90);
                                 }

                                 List var640 = (List)destination$iv$ivx;
                                 AircraftLoadoutRules var110 = var86.parse(rawx, CollectionsKt.toSet(CollectionsKt.plus(var636, var640)));
                                 AircraftDefinitionView definition = new AircraftDefinitionView(var610, var78, var209, _pod, var81, var210, var83, var85, var110);
                                 JsonObject var221 = json.getAsJsonObject("Stores");
                                 if (var221 == null) {
                                    throw new IllegalStateException("stores".toString());
                                 } else if (var221.size() > 256) {
                                    String var232 = "Failed requirement.";
                                    throw new IllegalArgumentException(var232.toString());
                                 } else {
                                    Set var228 = var221.entrySet();
                                    Intrinsics.checkNotNullExpressionValue(var228, "entrySet(...)");
                                    Iterable $this$associate$iv = var228;
                                    int $i$f$associate = 0;
                                    $i$f$mapTox = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
                                    Map destination$iv$ivxxxxx = new LinkedHashMap($i$f$mapTox);
                                    int $i$f$associateTo = 0;

                                    for (Object element$iv$iv : $this$associate$iv) {
                                       ResourceLocation ammoItem = null;
                                       double var741 = 0.0;
                                       Double var670 = 0.0;
                                       Entry var344 = (Entry)element$iv$iv;
                                       int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$stores$1 = 0;
                                       Intrinsics.checkNotNull(var344);
                                       String id = (String)var344.getKey();
                                       JsonElement value = (JsonElement)var344.getValue();
                                       AircraftArmamentSnapshot.Companion var668 = AircraftArmamentSnapshot.Companion;
                                       Intrinsics.checkNotNull(id);
                                       var668.resource(id);
                                       JsonObject store = value.getAsJsonObject();
                                       AircraftArmamentSnapshot.Companion var669 = AircraftArmamentSnapshot.Companion;
                                       Intrinsics.checkNotNull(store);
                                       if (var669.integer(store, "Schema", 1, 1) != 1) {
                                          String var395 = "Failed requirement.";
                                          throw new IllegalArgumentException(var395.toString());
                                       }

                                       AircraftStoreAttachment.INSTANCE.validateStore(store);
                                       AircraftElectronicSupport.INSTANCE.validateStore(store);
                                       AircraftEcmPods.INSTANCE.validateStore(store);
                                       AircraftExternalFuelTanks.validateStore(store);
                                       AircraftAntiRadiation.validateStore(store);
                                       AircraftGunTurrets.INSTANCE.validateStore(store);
                                       AircraftHelmetSight.INSTANCE.validateStore(store);
                                       String var393 = string$default(AircraftArmamentSnapshot.Companion, store, "Category", 32, false, 8, null);
                                       int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$category$1 = 0;
                                       if (!AircraftArmamentSnapshot.categories.contains(var393)) {
                                          int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$category$1$1 = 0;
                                          String var420 = "unknown store category: " + var393;
                                          throw new IllegalArgumentException(var420.toString());
                                       }

                                       String releaseAmmoId;
                                       ammoItem = AircraftArmamentSnapshot.Companion.optionalResource(store, "AmmoItem");
                                       releaseAmmoId = AircraftLoadoutCost.ammoId(store);
                                       label758:
                                       if (Intrinsics.areEqual(var393, "AIR_TO_AIR")) {
                                          JsonObject var417 = store.getAsJsonObject("Guidance");
                                          if (var417 != null) {
                                             JsonElement var439 = var417.get("HelmetOffBoresightDegrees");
                                             if (var439 != null) {
                                                int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$helmetLimit$1 = 0;
                                                JsonElement var475 = !var439.isJsonNull() ? var439 : null;
                                                if (var475 != null) {
                                                   var670 = var475.getAsDouble();
                                                   break label758;
                                                }
                                             }
                                          }

                                          var670 = null;
                                       } else {
                                          var670 = null;
                                       }

                                       Double helmetLimit = var670;
                                       AircraftStorePerformance.Stats performanceStats = AircraftStorePerformance.INSTANCE
                                          .of(store, AircraftStorePerformance.LoadedProfiles.INSTANCE);
                                       String var671 = id;
                                       String var691 = id;
                                       String var703 = string$default(AircraftArmamentSnapshot.Companion, store, "Name", 96, false, 8, null);
                                       String var708 = var393;
                                       ResourceLocation var713 = AircraftArmamentSnapshot.Companion.optionalResource(store, "Item");
                                       ResourceLocation var718 = AircraftArmamentSnapshot.Companion.optionalResource(store, "Model");
                                       ResourceLocation var723 = AircraftArmamentSnapshot.Companion.optionalResource(store, "Texture");
                                       double var727 = AircraftArmamentSnapshot.Companion.number(store, "Scale", 1.0, 0.001, 64.0);
                                       Integer var732;
                                       if (store.get("Capacity") != null) {
                                          double destination$iv$ivxxxxxx = var727;
                                          ResourceLocation element$iv$ivx = var723;
                                          ResourceLocation element$iv$ivxx = var718;
                                          ResourceLocation var502 = var713;
                                          String var520 = var703;
                                          int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$1 = 0;
                                          Integer itx = AircraftArmamentSnapshot.Companion.integer(store, "Capacity", 1, 100000);
                                          var671 = id;
                                          var691 = id;
                                          var703 = var520;
                                          var708 = var393;
                                          var713 = var502;
                                          var718 = element$iv$ivxx;
                                          var723 = element$iv$ivx;
                                          var727 = destination$iv$ivxxxxxx;
                                          var732 = itx;
                                       } else {
                                          var732 = null;
                                       }

                                       boolean var736;
                                       int var745;
                                       Vec3 var750;
                                       label742: {
                                          String[] var440 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"};
                                          var736 = SetsKt.setOf(var440).contains(var393) && store.has("Guidance");
                                          var741 = AircraftArmamentSnapshot.Companion.number(store, "MassKg", 0.0, 0.0, 50000.0);
                                          var745 = AircraftArmamentSnapshot.Companion.optionalInteger(store, "MaxPerPylon", 1);
                                          JsonElement var749 = store.get("RackSpacing");
                                          if (var749 != null) {
                                             JsonElement var459 = var749;
                                             int $i$f$associatex = var745;
                                             double capacity$iv = var741;
                                             boolean destination$iv$ivxxxxxx = var736;
                                             Integer var550 = var732;
                                             double var478 = var727;
                                             ResourceLocation var487 = var723;
                                             ResourceLocation var495 = var718;
                                             ResourceLocation var503 = var713;
                                             String var511 = var708;
                                             String var521 = var703;
                                             String presetName = var691;
                                             String costObj = var671;
                                             int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$2 = 0;
                                             Vec3 $i$f$associateTox = AircraftArmamentSnapshot.Companion.vector(var459, 8.0);
                                             var671 = costObj;
                                             var691 = presetName;
                                             var703 = var521;
                                             var708 = var511;
                                             var713 = var503;
                                             var718 = var495;
                                             var723 = var487;
                                             var727 = var478;
                                             var732 = var550;
                                             var736 = destination$iv$ivxxxxxx;
                                             var741 = capacity$iv;
                                             var745 = $i$f$associatex;
                                             var750 = $i$f$associateTox;
                                             if ($i$f$associateTox != null) {
                                                break label742;
                                             }
                                          }

                                          var750 = new Vec3(0.6, 0.4, 0.0);
                                       }

                                       Integer var754;
                                       if (store.get("FixedRackCount") != null) {
                                          Vec3 var576 = var750;
                                          int var557 = var745;
                                          double var564 = var741;
                                          boolean var570 = var736;
                                          Integer var551 = var732;
                                          double var479 = var727;
                                          ResourceLocation var488 = var723;
                                          ResourceLocation var496 = var718;
                                          ResourceLocation var504 = var713;
                                          String var512 = var708;
                                          String var522 = var703;
                                          String var529 = var691;
                                          String var543 = var671;
                                          int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$3 = 0;
                                          Integer var59 = AircraftArmamentSnapshot.Companion.integer(store, "FixedRackCount", 2, 12);
                                          var671 = var543;
                                          var691 = var529;
                                          var703 = var522;
                                          var708 = var512;
                                          var713 = var504;
                                          var718 = var496;
                                          var723 = var488;
                                          var727 = var479;
                                          var732 = var551;
                                          var736 = var570;
                                          var741 = var564;
                                          var745 = var557;
                                          var750 = var576;
                                          var754 = var59;
                                       } else {
                                          var754 = null;
                                       }

                                       String var757 = AircraftGuidanceLabels.INSTANCE.mode(store);
                                       ResourceLocation var10015 = ammoItem;
                                       Integer var10016;
                                       if (store.get("RackColumns") != null) {
                                          String var61 = var757;
                                          Integer var582 = var754;
                                          Vec3 var577 = var750;
                                          int var558 = var745;
                                          double var565 = var741;
                                          boolean var571 = var736;
                                          Integer var552 = var732;
                                          double var480 = var727;
                                          ResourceLocation var489 = var723;
                                          ResourceLocation var497 = var718;
                                          ResourceLocation var505 = var713;
                                          String var513 = var708;
                                          String var523 = var703;
                                          String var530 = var691;
                                          String var544 = var671;
                                          int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$4 = 0;
                                          Integer var62 = AircraftArmamentSnapshot.Companion.integer(store, "RackColumns", 1, 12);
                                          var671 = var544;
                                          var691 = var530;
                                          var703 = var523;
                                          var708 = var513;
                                          var713 = var505;
                                          var718 = var497;
                                          var723 = var489;
                                          var727 = var480;
                                          var732 = var552;
                                          var736 = var571;
                                          var741 = var565;
                                          var745 = var558;
                                          var750 = var577;
                                          var754 = var582;
                                          var757 = var61;
                                          var10015 = ammoItem;
                                          var10016 = var62;
                                       } else {
                                          var10016 = null;
                                       }

                                       String var763;
                                       double var10017;
                                       label735: {
                                          var10017 = AircraftArmamentSnapshot.Companion.number(store, "RackMassKg", 0.0, 0.0, 2000.0);
                                          JsonElement var10018 = store.get("ModelForward");
                                          if (var10018 != null) {
                                             var763 = var10018.getAsString();
                                             if (var763 != null) {
                                                String var462 = var763;
                                                double var63 = var10017;
                                                Integer var593 = var10016;
                                                ResourceLocation element$iv$ivx = var10015;
                                                String var590 = var757;
                                                Integer var583 = var754;
                                                Vec3 var578 = var750;
                                                int var559 = var745;
                                                double var566 = var741;
                                                boolean var572 = var736;
                                                Integer var553 = var732;
                                                double var481 = var727;
                                                ResourceLocation var490 = var723;
                                                ResourceLocation var498 = var718;
                                                ResourceLocation var506 = var713;
                                                String var514 = var708;
                                                String var524 = var703;
                                                String var531 = var691;
                                                String var545 = var671;
                                                int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$5 = 0;
                                                if (!AircraftStoreModelForward.INSTANCE.getValues().contains(var462)) {
                                                   String var66 = "Failed requirement.";
                                                   throw new IllegalArgumentException(var66.toString());
                                                }

                                                Unit var67 = Unit.INSTANCE;
                                                var671 = var545;
                                                var691 = var531;
                                                var703 = var524;
                                                var708 = var514;
                                                var713 = var506;
                                                var718 = var498;
                                                var723 = var490;
                                                var727 = var481;
                                                var732 = var553;
                                                var736 = var572;
                                                var741 = var566;
                                                var745 = var559;
                                                var750 = var578;
                                                var754 = var583;
                                                var757 = var590;
                                                var10015 = element$iv$ivx;
                                                var10016 = var593;
                                                var10017 = var63;
                                                var763 = var462;
                                                if (var462 != null) {
                                                   break label735;
                                                }
                                             }
                                          }

                                          var763 = "-Z";
                                       }

                                       Vec3 var765;
                                       label727: {
                                          JsonElement var10019 = store.get("MountAnchor");
                                          if (var10019 != null) {
                                             JsonElement var471 = var10019;
                                             String var603 = var763;
                                             double var598 = var10017;
                                             Integer var594 = var10016;
                                             ResourceLocation var587 = var10015;
                                             String var591 = var757;
                                             Integer var584 = var754;
                                             Vec3 var579 = var750;
                                             int var560 = var745;
                                             double var567 = var741;
                                             boolean var573 = var736;
                                             Integer var554 = var732;
                                             double var482 = var727;
                                             ResourceLocation var491 = var723;
                                             ResourceLocation var499 = var718;
                                             ResourceLocation var507 = var713;
                                             String var515 = var708;
                                             String var525 = var703;
                                             String var532 = var691;
                                             String var546 = var671;
                                             int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$6 = 0;
                                             Vec3 var68 = AircraftArmamentSnapshot.Companion.vector(var471, 8.0);
                                             var671 = var546;
                                             var691 = var532;
                                             var703 = var525;
                                             var708 = var515;
                                             var713 = var507;
                                             var718 = var499;
                                             var723 = var491;
                                             var727 = var482;
                                             var732 = var554;
                                             var736 = var573;
                                             var741 = var567;
                                             var745 = var560;
                                             var750 = var579;
                                             var754 = var584;
                                             var757 = var591;
                                             var10015 = var587;
                                             var10016 = var594;
                                             var10017 = var598;
                                             var763 = var603;
                                             var765 = var68;
                                             if (var68 != null) {
                                                break label727;
                                             }
                                          }

                                          var765 = Vec3.ZERO;
                                       }

                                       Vec3 var441 = var765;
                                       Intrinsics.checkNotNull(var441);
                                       AircraftStoreAttachment.Anchors var442 = AircraftStoreAttachment.INSTANCE.anchors(store);
                                       String var604 = var763;
                                       double var599 = var10017;
                                       Integer var595 = var10016;
                                       ResourceLocation var588 = var10015;
                                       String var592 = var757;
                                       Integer var585 = var754;
                                       Vec3 var580 = var750;
                                       int var561 = var745;
                                       double var568 = var741;
                                       boolean var574 = var736;
                                       Integer var555 = var732;
                                       double var483 = var727;
                                       ResourceLocation var492 = var723;
                                       ResourceLocation var500 = var718;
                                       ResourceLocation var508 = var713;
                                       String var516 = var708;
                                       String var526 = var703;
                                       String var533 = var691;
                                       String var547 = var671;
                                       int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$7 = 0;
                                       double var69 = var442.getScale();
                                       if ((0.001 <= var69 ? !(var69 <= 64.0) : true) || !(var442.getLaunchOffset().length() <= 8.0)) {
                                          String var602 = "Failed requirement.";
                                          throw new IllegalArgumentException(var602.toString());
                                       }

                                       Unit var71 = Unit.INSTANCE;
                                       String var672 = var547;
                                       String var692 = var533;
                                       var703 = var526;
                                       var708 = var516;
                                       ResourceLocation var714 = var508;
                                       var718 = var500;
                                       ResourceLocation var724 = var492;
                                       double var728 = var483;
                                       var732 = var555;
                                       var736 = var574;
                                       double var742 = var568;
                                       var745 = var561;
                                       var750 = var580;
                                       var754 = var585;
                                       var757 = var592;
                                       var10015 = var588;
                                       var10016 = var595;
                                       var10017 = var599;
                                       var763 = var604;
                                       var765 = var441;
                                       AircraftStoreAttachment.Anchors var10020 = var442;
                                       AircraftStoreAttachment.RackAdapter var10021 = AircraftStoreAttachment.INSTANCE.adapter(store);
                                       JsonElement var10022 = store.get("PreferRackAdapter");
                                       boolean var768 = var10022 != null ? var10022.getAsBoolean() : false;
                                       Double var10023;
                                       if (store.get("SelectionMassKg") != null) {
                                          boolean var72 = var768;
                                          AircraftStoreAttachment.RackAdapter var73 = var10021;
                                          int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$stores$1$8 = 0;
                                          Double var74 = AircraftArmamentSnapshot.Companion.number(store, "SelectionMassKg", 0.0, 0.01, 50000.0);
                                          var672 = var547;
                                          var692 = var533;
                                          var703 = var526;
                                          var708 = var516;
                                          var714 = var508;
                                          var718 = var500;
                                          var724 = var492;
                                          var728 = var483;
                                          var732 = var555;
                                          var736 = var574;
                                          var742 = var568;
                                          var745 = var561;
                                          var750 = var580;
                                          var754 = var585;
                                          var757 = var592;
                                          var10015 = var588;
                                          var10016 = var595;
                                          var10017 = var599;
                                          var763 = var604;
                                          var765 = var441;
                                          var10020 = var442;
                                          var10021 = var73;
                                          var768 = var72;
                                          var10023 = var74;
                                       } else {
                                          var10023 = null;
                                       }

                                       JsonElement var10024 = store.get("NativePayloadModel");
                                       boolean var769 = var10024 != null ? var10024.getAsBoolean() : false;
                                       boolean var10025 = AircraftArmamentRegistry.INSTANCE.oneSided(store);
                                       AircraftStoreAttachment.SideModel var123 = AircraftStoreAttachment.INSTANCE.sideModel(store);
                                       boolean var124 = var10025;
                                       boolean var125 = var769;
                                       Double var126 = var10023;
                                       boolean var127 = var768;
                                       AircraftStoreAttachment.RackAdapter var128 = var10021;
                                       AircraftStoreAttachment.Anchors var129 = var10020;
                                       Vec3 var130 = var765;
                                       String var131 = var763;
                                       double var132 = var10017;
                                       Integer var134 = var10016;
                                       ResourceLocation var135 = var10015;
                                       String var136 = var757;
                                       Integer var137 = var754;
                                       Vec3 var138 = var750;
                                       int var139 = var745;
                                       double var140 = var742;
                                       boolean var142 = var736;
                                       Integer var143 = var732;
                                       double var144 = var728;
                                       ResourceLocation var146 = var724;
                                       ResourceLocation var147 = var718;
                                       ResourceLocation var148 = var714;
                                       String var149 = var708;
                                       String var150 = var703;
                                       String var151 = var692;
                                       Pair var345 = TuplesKt.to(
                                          var672,
                                          new AircraftStoreView(
                                             var151,
                                             var150,
                                             var149,
                                             var148,
                                             var147,
                                             var146,
                                             var144,
                                             var143,
                                             var142,
                                             var140,
                                             var139,
                                             var138,
                                             var137,
                                             var136,
                                             var135,
                                             var134,
                                             var132,
                                             var131,
                                             var130,
                                             var129,
                                             var128,
                                             var127,
                                             var126,
                                             var125,
                                             var124,
                                             var123,
                                             releaseAmmoId,
                                             helmetLimit,
                                             performanceStats
                                          )
                                       );
                                       destination$iv$ivxxxxx.put(var345.getFirst(), var345.getSecond());
                                    }

                                    Map stores = destination$iv$ivxxxxx;

                                    for (AircraftMountView mountx : definition.getMounts()) {
                                       for (String idx : mountx.getAllowed()) {
                                          AircraftStoreView var280 = (AircraftStoreView)stores.get(idx);
                                          if (var280 != null ? var280.getNativePayloadModel() : false) {
                                             boolean var673 = false;
                                             label707: {
                                                if (mountx.getPositions().size() == 1) {
                                                   List var281 = mountx.getNativeWeaponIds().get(idx);
                                                   if ((var281 != null ? var281.size() == 1 : false) && !mountx.getGroups().containsKey(idx)) {
                                                      var673 = true;
                                                      break label707;
                                                   }
                                                }

                                                var673 = false;
                                             }

                                             boolean var282 = var673;
                                             if (!var282) {
                                                $i$f$associateTo = 0;
                                                String var297 = "NativePayloadModel needs one explicit native channel on a single dynamic-model mount";
                                                throw new IllegalArgumentException(var297.toString());
                                             }
                                          }
                                       }
                                    }

                                    Map selections = this.selections(json.getAsJsonObject("Selections"), definition);
                                    JsonObject var255 = json.getAsJsonObject("Counts");
                                    JsonObject var674 = var255;
                                    if (var255 == null) {
                                       var674 = new JsonObject();
                                    }

                                    JsonObject rawCounts = var674;
                                    if (rawCounts.size() > selections.size()) {
                                       String var269 = "Failed requirement.";
                                       throw new IllegalArgumentException(var269.toString());
                                    } else {
                                       Set var266 = rawCounts.entrySet();
                                       Intrinsics.checkNotNullExpressionValue(var266, "entrySet(...)");
                                       Iterable $this$associate$ivx = var266;
                                       int $i$f$associatex = 0;
                                       $i$f$associateTo = RangesKt.coerceAtLeast(
                                          MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivx, 10)), 16
                                       );
                                       Map destination$iv$ivxxxxxx = new LinkedHashMap($i$f$associateTo);
                                       int $i$f$associateTox = 0;

                                       for (Object element$iv$iv : $this$associate$ivx) {
                                          Entry var372 = (Entry)element$iv$iv;
                                          int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$counts$1 = 0;
                                          Intrinsics.checkNotNull(var372);
                                          String key = (String)var372.getKey();
                                          Iterable $this$firstOrNull$iv = definition.getMounts();
                                          int $i$f$firstOrNull = 0;
                                          Object _mountViewFound = null;
                                          Iterator var421 = $this$firstOrNull$iv.iterator();

                                          while (true) {
                                             if (!var421.hasNext()) {
                                                _mountViewFound = null;
                                                break;
                                             }

                                             Object element$iv = var421.next();
                                             AircraftMountView itx = (AircraftMountView)element$iv;
                                             int $i$a$_firstOrNull_AircraftArmamentSnapshot$Companion$decodeResult$counts$1$mount$1 = 0;
                                             if (Intrinsics.areEqual(itx.getId(), key)) {
                                                _mountViewFound = element$iv;
                                                break;
                                             }
                                          }

                                          AircraftMountView var676 = (AircraftMountView)_mountViewFound;
                                          if (var676 == null) {
                                             throw new IllegalStateException("unknown rack".toString());
                                          }

                                          AircraftMountView mountx = var676;
                                          AircraftStoreView var677 = (AircraftStoreView)stores.get(selections.get(key));
                                          if (var677 == null) {
                                             throw new IllegalStateException("empty rack".toString());
                                          }

                                          AircraftStoreView storex = var677;
                                          AircraftPylonRacks var678 = AircraftPylonRacks.INSTANCE;
                                          int var693 = definition.getMaxWeaponsPerPylon();
                                          int var705 = mountx.getMaxWeaponsPerPylon();
                                          Integer var720 = storex.getCapacity();
                                          int maximum = var678.maxCopies(
                                             var693,
                                             var705,
                                             storex.getMaxPerPylon(),
                                             storex.getCategory(),
                                             var720 != null ? var720 : 1,
                                             storex.getMassKg(),
                                             mountx.getMaxPylonMassKg(),
                                             mountx.getInternal(),
                                             storex.getRackMassKg(),
                                             storex.getSelectionMassKg(),
                                             storex.getFixedRackCount()
                                          );
                                          AircraftArmamentSnapshot.Companion var694 = AircraftArmamentSnapshot.Companion;
                                          Intrinsics.checkNotNull(key);
                                          Pair var476 = TuplesKt.to(key, var694.integer(rawCounts, key, 1, maximum));
                                          destination$iv$ivxxxxxx.put(var476.getFirst(), var476.getSecond());
                                       }

                                       JsonObject var284 = json.getAsJsonObject("Fired");
                                       JsonObject var679 = var284;
                                       if (var284 == null) {
                                          var679 = new JsonObject();
                                       }

                                       JsonObject rawFired = var679;
                                       if (rawFired.size() > definition.getMounts().size()) {
                                          String var302 = "Failed requirement.";
                                          throw new IllegalArgumentException(var302.toString());
                                       } else {
                                          Set var299 = rawFired.entrySet();
                                          Intrinsics.checkNotNullExpressionValue(var299, "entrySet(...)");
                                          Iterable $this$associate$ivxx = var299;
                                          int $i$f$associatexx = 0;
                                          int capacity$iv = RangesKt.coerceAtLeast(
                                             MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivxx, 10)), 16
                                          );
                                          Map destination$iv$ivxxxxxxx = new LinkedHashMap(capacity$iv);
                                          int $i$f$associateToxx = 0;

                                          for (Object element$iv$iv : $this$associate$ivxx) {
                                             Entry var397 = (Entry)element$iv$iv;
                                             int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$fired$1 = 0;
                                             Intrinsics.checkNotNull(var397);
                                             String key = (String)var397.getKey();
                                             var $this$any$iv = definition.getMounts();
                                             int $i$f$any = 0;
                                             boolean var680;
                                             if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                                                var680 = false;
                                             } else {
                                                Iterator var444 = $this$any$iv.iterator();

                                                while (true) {
                                                   if (!var444.hasNext()) {
                                                      var680 = false;
                                                      break;
                                                   }

                                                   Object element$iv = var444.next();
                                                   AircraftMountView itx = (AircraftMountView)element$iv;
                                                   int $i$a$_any_AircraftArmamentSnapshot$Companion$decodeResult$fired$1$1 = 0;
                                                   if (Intrinsics.areEqual(itx.getId(), key)) {
                                                      var680 = true;
                                                      break;
                                                   }
                                                }
                                             }

                                             if (!var680) {
                                                String var433 = "Failed requirement.";
                                                throw new IllegalArgumentException(var433.toString());
                                             }

                                             AircraftArmamentSnapshot.Companion var695 = AircraftArmamentSnapshot.Companion;
                                             Intrinsics.checkNotNull(key);
                                             Pair var398 = TuplesKt.to(key, var695.integer(rawFired, key, 0, 20000));
                                             destination$iv$ivxxxxxxx.put(var398.getFirst(), var398.getSecond());
                                          }

                                          JsonObject var312 = json.getAsJsonObject("Presets");
                                          JsonObject var681 = var312;
                                          if (var312 == null) {
                                             var681 = new JsonObject();
                                          }

                                          JsonObject rawPresets = var681;
                                          if (rawPresets.size() > 64) {
                                             String var328 = "Failed requirement.";
                                             throw new IllegalArgumentException(var328.toString());
                                          } else {
                                             String var682 = null;
                                             Set var325 = rawPresets.entrySet();
                                             Intrinsics.checkNotNullExpressionValue(var325, "entrySet(...)");
                                             Iterable $this$associate$ivxxx = var325;
                                             $i$f$associateTox = 0;
                                             int capacity$ivx = RangesKt.coerceAtLeast(
                                                MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivxxx, 10)), 16
                                             );
                                             Map destination$iv$ivxxxxxxxx = new LinkedHashMap(capacity$ivx);
                                             int $i$f$associateToxxx = 0;

                                             for (Object element$iv$iv : $this$associate$ivxxx) {
                                                Entry var413 = (Entry)element$iv$iv;
                                                int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$presets$1 = 0;
                                                Intrinsics.checkNotNull(var413);
                                                String name = (String)var413.getKey();
                                                JsonElement valuex = (JsonElement)var413.getValue();
                                                Intrinsics.checkNotNull(name);
                                                if (StringsKt.isBlank(name) || name.length() > 32) {
                                                   String var453 = "Failed requirement.";
                                                   throw new IllegalArgumentException(var453.toString());
                                                }

                                                Pair var414 = TuplesKt.to(
                                                   name, AircraftArmamentSnapshot.Companion.selections(valuex.getAsJsonObject(), definition)
                                                );
                                                destination$iv$ivxxxxxxxx.put(var414.getFirst(), var414.getSecond());
                                             }

                                             label651: {
                                                JsonElement var338 = json.get("Message");
                                                if (var338 != null) {
                                                   $i$f$associateToxxx = 0;
                                                   String var349 = AircraftArmamentSnapshot.Companion.string(json, "Message", 512, true);
                                                   var682 = var349;
                                                   if (var349 != null) {
                                                      break label651;
                                                   }
                                                }

                                                var682 = "";
                                             }

                                             String message = var682;
                                             boolean hasMessageError = json.has("MessageError") && !json.get("MessageError").isJsonNull();
                                             if (!StringsKt.isBlank(message) && !hasMessageError) {
                                                int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$5 = 0;
                                                String var352 = "MessageError is required when Message is non-blank";
                                                throw new IllegalArgumentException(var352.toString());
                                             } else {
                                                UUID var689 = null;
                                                Object var685 = null;
                                                Vec3 var729 = null;
                                                int var699 = 0;
                                                Map var725 = null;
                                                Object var688 = null;
                                                Map var743 = null;
                                                boolean messageError = false;
                                                boolean ammoExempt = false;
                                                Map presetCosts = null;
                                                label637: {
                                                   messageError = hasMessageError ? this.readBoolean(json, "MessageError", false) : false;
                                                   ammoExempt = this.readBoolean(json, "AmmoExempt", false);
                                                   JsonElement var376 = json.get("Paid");
                                                   if (var376 != null) {
                                                      int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$paid$1 = 0;
                                                      JsonElement var382 = !var376.isJsonNull() ? var376 : null;
                                                      if (var382 != null) {
                                                         int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$paid$2 = 0;
                                                         if (!var382.isJsonObject()) {
                                                            int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$paid$2$1 = 0;
                                                            String var438 = "Paid must be an object";
                                                            throw new IllegalArgumentException(var438.toString());
                                                         }

                                                         JsonObject rawPaid = var382.getAsJsonObject();
                                                         if (rawPaid.size() > definition.getMounts().size()) {
                                                            int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$paid$2$2 = 0;
                                                            String var457 = "Paid exceeds mount count";
                                                            throw new IllegalArgumentException(var457.toString());
                                                         }

                                                         Set var683 = rawPaid.entrySet();
                                                         Intrinsics.checkNotNullExpressionValue(var683, "entrySet(...)");
                                                         Iterable $this$associate$ivxxxx = var683;
                                                         int $i$f$associatexxx = 0;
                                                         int capacity$ivxx = RangesKt.coerceAtLeast(
                                                            MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivxxxx, 10)), 16
                                                         );
                                                         Map destination$iv$ivxxxxxxxxx = new LinkedHashMap(capacity$ivxx);
                                                         int $i$f$associateToxxxx = 0;

                                                         for (Object element$iv$iv : $this$associate$ivxxxx) {
                                                            Entry var509 = (Entry)element$iv$iv;
                                                            int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$paid$2$3 = 0;
                                                            Intrinsics.checkNotNull(var509);
                                                            String keyx = (String)var509.getKey();
                                                            var $this$any$ivx = definition.getMounts();
                                                            int $i$f$anyx = 0;
                                                            boolean var684;
                                                            if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                                                               var684 = false;
                                                            } else {
                                                               Iterator var539 = $this$any$ivx.iterator();

                                                               while (true) {
                                                                  if (!var539.hasNext()) {
                                                                     var684 = false;
                                                                     break;
                                                                  }

                                                                  Object element$iv = var539.next();
                                                                  AircraftMountView itx = (AircraftMountView)element$iv;
                                                                  int $i$a$_any_AircraftArmamentSnapshot$Companion$decodeResult$paid$2$3$1 = 0;
                                                                  if (Intrinsics.areEqual(itx.getId(), keyx)) {
                                                                     var684 = true;
                                                                     break;
                                                                  }
                                                               }
                                                            }

                                                            if (!var684) {
                                                               $i$f$anyx = 0;
                                                               String var537 = "Unknown Paid mount: " + keyx;
                                                               throw new IllegalArgumentException(var537.toString());
                                                            }

                                                            AircraftArmamentSnapshot.Companion var696 = AircraftArmamentSnapshot.Companion;
                                                            Intrinsics.checkNotNull(rawPaid);
                                                            Intrinsics.checkNotNull(keyx);
                                                            Pair var510 = TuplesKt.to(keyx, var696.integer(rawPaid, keyx, 0, 2000000));
                                                            destination$iv$ivxxxxxxxxx.put(var510.getFirst(), var510.getSecond());
                                                         }

                                                         Map var400 = Collections.unmodifiableMap(destination$iv$ivxxxxxxxxx);
                                                         var685 = var400;
                                                         if (var400 != null) {
                                                            break label637;
                                                         }
                                                      }
                                                   }

                                                   var685 = MapsKt.emptyMap();
                                                }

                                                label614: {
                                                   destination$iv$ivxxxxxxxx = ((Map)var685);
                                                   JsonElement var383 = json.get("PresetCosts");
                                                   if (var383 != null) {
                                                      int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$1 = 0;
                                                      JsonElement var401 = !var383.isJsonNull() ? var383 : null;
                                                      if (var401 != null) {
                                                         int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2 = 0;
                                                         if (!var401.isJsonObject()) {
                                                            int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2$1 = 0;
                                                            String var449 = "PresetCosts must be an object";
                                                            throw new IllegalArgumentException(var449.toString());
                                                         }

                                                         JsonObject rawCosts = var401.getAsJsonObject();
                                                         if (rawCosts.size() > 64) {
                                                            int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2$2 = 0;
                                                            String var469 = "PresetCosts exceeds preset limit";
                                                            throw new IllegalArgumentException(var469.toString());
                                                         }

                                                         Set var686 = rawCosts.entrySet();
                                                         Intrinsics.checkNotNullExpressionValue(var686, "entrySet(...)");
                                                         Iterable $this$associate$ivxxxx = var686;
                                                         int $i$f$associatexxx = 0;
                                                         int capacity$ivxx = RangesKt.coerceAtLeast(
                                                            MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivxxxx, 10)), 16
                                                         );
                                                         Map destination$iv$ivxxxxxxxxx = new LinkedHashMap(capacity$ivxx);
                                                         int $i$f$associateToxxxx = 0;

                                                         for (Object element$iv$iv : $this$associate$ivxxxx) {
                                                            Entry var518 = (Entry)element$iv$iv;
                                                            int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2$3 = 0;
                                                            Intrinsics.checkNotNull(var518);
                                                            String presetName = (String)var518.getKey();
                                                            JsonElement entryVal = (JsonElement)var518.getValue();
                                                            if (!entryVal.isJsonObject()) {
                                                               int $i$a$_require_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2$3$1 = 0;
                                                               String var542 = "PresetCosts entry '" + presetName + "' must be an object";
                                                               throw new IllegalArgumentException(var542.toString());
                                                            }

                                                            JsonObject costObj = entryVal.getAsJsonObject();
                                                            Set var697 = costObj.entrySet();
                                                            Intrinsics.checkNotNullExpressionValue(var697, "entrySet(...)");
                                                            Iterable var540 = var697;
                                                            int $i$f$associatexxxx = 0;
                                                            int capacity$ivxxx = RangesKt.coerceAtLeast(
                                                               MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var540, 10)), 16
                                                            );
                                                            Map destination$iv$ivxxxxxxxxxx = new LinkedHashMap(capacity$ivxxx);
                                                            int $i$f$associateToxxxxx = 0;

                                                            for (Object element$iv$ivxx : var540) {
                                                               Entry var596 = (Entry)element$iv$ivxx;
                                                               int $i$a$_associate_AircraftArmamentSnapshot$Companion$decodeResult$presetCosts$2$3$2 = 0;
                                                               Intrinsics.checkNotNull(var596);
                                                               String ammoId = (String)var596.getKey();
                                                               AircraftArmamentSnapshot.Companion var687 = AircraftArmamentSnapshot.Companion;
                                                               Intrinsics.checkNotNull(ammoId);
                                                               var687.resource(ammoId);
                                                               AircraftArmamentSnapshot.Companion var698 = AircraftArmamentSnapshot.Companion;
                                                               Intrinsics.checkNotNull(costObj);
                                                               Pair var597 = TuplesKt.to(ammoId, var698.integer(costObj, ammoId, -2000000, 2000000));
                                                               destination$iv$ivxxxxxxxxxx.put(var597.getFirst(), var597.getSecond());
                                                            }

                                                            Pair var519 = TuplesKt.to(presetName, Collections.unmodifiableMap(destination$iv$ivxxxxxxxxxx));
                                                            destination$iv$ivxxxxxxxxx.put(var519.getFirst(), var519.getSecond());
                                                         }

                                                         Map var408 = Collections.unmodifiableMap(destination$iv$ivxxxxxxxxx);
                                                         var688 = var408;
                                                         if (var408 != null) {
                                                            break label614;
                                                         }
                                                      }
                                                   }

                                                   var688 = MapsKt.emptyMap();
                                                }

                                                long var706;
                                                AircraftDefinitionView var710;
                                                Map var721;
                                                label595: {
                                                   presetCosts = (Map)var688;
                                                   Intrinsics.checkNotNull(vehicle);
                                                   var689 = vehicle;
                                                   var699 = entityId;
                                                   var706 = raw;
                                                   var710 = definition;
                                                   Map var384 = Collections.unmodifiableMap(stores);
                                                   Intrinsics.checkNotNullExpressionValue(var384, "unmodifiableMap(...)");
                                                   var712 = var384;
                                                   var721 = selections;
                                                   var384 = Collections.unmodifiableMap(destination$iv$ivxxxxxxxx);
                                                   Intrinsics.checkNotNullExpressionValue(var384, "unmodifiableMap(...)");
                                                   var725 = var384;
                                                   JsonElement var386 = json.get("Point");
                                                   if (var386 != null) {
                                                      int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$6 = 0;
                                                      boolean var87 = var386.isJsonNull();
                                                      var689 = vehicle;
                                                      var699 = entityId;
                                                      var706 = raw;
                                                      var710 = definition;
                                                      var712 = var384;
                                                      var721 = selections;
                                                      var725 = var384;
                                                      JsonElement var402 = !var87 ? var386 : null;
                                                      if (var402 != null) {
                                                         $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeResult$6 = 0;
                                                         Vec3 var632 = AircraftArmamentSnapshot.Companion.vector(var402, 3.0E7);
                                                         var689 = vehicle;
                                                         var699 = entityId;
                                                         var706 = raw;
                                                         var710 = definition;
                                                         var712 = var384;
                                                         var721 = selections;
                                                         var725 = var384;
                                                         var729 = var632;
                                                         break label595;
                                                      }
                                                   }

                                                   var729 = null;
                                                }

                                                boolean var734;
                                                String var738;
                                                String var747;
                                                label584: {
                                                   var734 = this.readBoolean(json, "PodActive", false) && pod != null;
                                                   var738 = message;
                                                   Map var387 = Collections.unmodifiableMap(destination$iv$ivxxxxxxx);
                                                   Intrinsics.checkNotNullExpressionValue(var387, "unmodifiableMap(...)");
                                                   var743 = var387;
                                                   JsonElement var388 = json.get("SeekPair");
                                                   if (var388 != null) {
                                                      boolean var637 = var734;
                                                      Vec3 var633 = var729;
                                                      Map var629 = var725;
                                                      Map var625 = var721;
                                                      Map var622 = var712;
                                                      AircraftDefinitionView var619 = var710;
                                                      long var616 = var706;
                                                      int var80 = var699;
                                                      UUID var611 = var689;
                                                      int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$8 = 0;
                                                      String var91 = AircraftArmamentSnapshot.Companion.string(json, "SeekPair", 48, true);
                                                      var689 = var611;
                                                      var699 = var80;
                                                      var706 = var616;
                                                      var710 = var619;
                                                      var712 = var622;
                                                      var721 = var625;
                                                      var725 = var629;
                                                      var729 = var633;
                                                      var734 = var637;
                                                      var738 = message;
                                                      var743 = var387;
                                                      var747 = var91;
                                                      if (var91 != null) {
                                                         break label584;
                                                      }
                                                   }

                                                   var747 = "";
                                                }

                                                JsonElement var389 = json.get("SeekStatus");
                                                int var752;
                                                if (var389 != null) {
                                                   String var646 = var747;
                                                   Map var644 = var743;
                                                   String var641 = var738;
                                                   boolean var638 = var734;
                                                   Vec3 var634 = var729;
                                                   Map var630 = var725;
                                                   Map var626 = var721;
                                                   Map var623 = var712;
                                                   AircraftDefinitionView var620 = var710;
                                                   long var617 = var706;
                                                   int var614 = var699;
                                                   UUID var612 = var689;
                                                   int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$9 = 0;
                                                   int var92 = AircraftArmamentSnapshot.Companion.integer(json, "SeekStatus", -1, 2);
                                                   var689 = var612;
                                                   var699 = var614;
                                                   var706 = var617;
                                                   var710 = var620;
                                                   var712 = var623;
                                                   var721 = var626;
                                                   var725 = var630;
                                                   var729 = var634;
                                                   var734 = var638;
                                                   var738 = var641;
                                                   var743 = var644;
                                                   var747 = var646;
                                                   var752 = var92;
                                                } else {
                                                   var752 = 0;
                                                }

                                                JsonObject var390 = json.getAsJsonObject("Seek");
                                                AircraftSeekView var756;
                                                if (var390 != null) {
                                                   int var648 = var752;
                                                   String var647 = var747;
                                                   Map var645 = var743;
                                                   String var642 = var738;
                                                   boolean var639 = var734;
                                                   Vec3 var635 = var729;
                                                   Map var631 = var725;
                                                   Map var627 = var721;
                                                   Map var624 = var712;
                                                   AircraftDefinitionView var621 = var710;
                                                   long var618 = var706;
                                                   int var615 = var699;
                                                   UUID var613 = var689;
                                                   int $i$a$_let_AircraftArmamentSnapshot$Companion$decodeResult$10 = 0;
                                                   AircraftSeekView var93 = this.decodeSeek(var390);
                                                   var689 = var613;
                                                   var699 = var615;
                                                   var706 = var618;
                                                   var710 = var621;
                                                   var712 = var624;
                                                   var721 = var627;
                                                   var725 = var631;
                                                   var729 = var635;
                                                   var734 = var639;
                                                   var738 = var642;
                                                   var743 = var645;
                                                   var747 = var647;
                                                   var752 = var648;
                                                   var756 = var93;
                                                } else {
                                                   var756 = null;
                                                }

                                                Map var391 = Collections.unmodifiableMap(destination$iv$ivxxxxxx);
                                                Intrinsics.checkNotNullExpressionValue(var391, "unmodifiableMap(...)");
                                                List var157 = AircraftDesignationMark.Companion.decode(json);
                                                AircraftSeekView var159 = var756;
                                                int var160 = var752;
                                                String var161 = var747;
                                                Map var162 = var743;
                                                String var163 = var738;
                                                boolean var164 = var734;
                                                Vec3 var165 = var729;
                                                Map var166 = var725;
                                                Map var167 = var721;
                                                Map var168 = var712;
                                                AircraftDefinitionView var169 = var710;
                                                long var170 = var706;
                                                int var172 = var699;
                                                UUID var173 = var689;
                                                AircraftArmamentSnapshot var174 = new AircraftArmamentSnapshot(
                                                   var173,
                                                   var172,
                                                   var170,
                                                   var169,
                                                   var168,
                                                   var167,
                                                   var166,
                                                   var165,
                                                   var164,
                                                   var163,
                                                   var162,
                                                   var161,
                                                   var160,
                                                   var159,
                                                   var391,
                                                   var157,
                                                   messageError,
                                                   ammoExempt,
                                                   destination$iv$ivxxxxxxxx,
                                                   presetCosts,
                                                   helmetSight
                                                );
                                                return new AircraftArmamentSnapshot.DecodeResult.Ok(var174);
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         } catch (RuntimeException var176) {
            String var10000;
            label579: {
               String revision = var176.getMessage();
               if (revision != null) {
                  int $i$a$_takeIf_AircraftArmamentSnapshot$Companion$decodeResult$11 = 0;
                  boolean var77 = !StringsKt.isBlank(revision);
                  String var6 = var77 ? revision : null;
                  var10000 = var6;
                  if (var6 != null) {
                     break label579;
                  }
               }

               var10000 = var176.getClass().getSimpleName();
            }

            String rawRevision = var10000;
            Intrinsics.checkNotNull(rawRevision);
            return new AircraftArmamentSnapshot.DecodeResult.Invalid(rawRevision);
         }
      }

      private final List<List<AircraftStoreAttachment.Station>> stations(JsonObject mount, Map<String, JsonObject> shared, Map<String, JsonObject> sharedPylons) {
         AircraftStoreAttachment.INSTANCE.validateMount(mount, shared, sharedPylons);
         Iterable $this$map$iv = AircraftStoreAttachment.INSTANCE.stations(mount);
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            List it = (List)item$iv$iv;
            int $i$a$_map_AircraftArmamentSnapshot$Companion$stations$1 = 0;
            destination$iv$iv.add(Collections.unmodifiableList(it));
         }

         return (List<List<AircraftStoreAttachment.Station>>)destination$iv$iv;
      }

      // $VF: synthetic method
      static List stations$default(AircraftArmamentSnapshot.Companion var0, JsonObject var1, Map var2, Map var3, int var4, Object var5) {
         if ((var4 & 2) != 0) {
            var2 = MapsKt.emptyMap();
         }

         if ((var4 & 4) != 0) {
            var3 = MapsKt.emptyMap();
         }

         return var0.stations(var1, var2, var3);
      }

      private final int optionalInteger(JsonObject json, String key, int defaultVal) {
         return json.has(key) ? this.integer(json, key, 1, 12) : defaultVal;
      }

      @NotNull
      public final AircraftSeekView decodeSeek(@NotNull JsonObject json) {
         Intrinsics.checkNotNullParameter(json, "json");
         JsonElement var10000 = json.get("Revision");
         if (var10000 == null) {
            throw new IllegalStateException("seek revision".toString());
         } else {
            JsonElement rawRevision = var10000;
            if (!rawRevision.isJsonPrimitive() || !rawRevision.getAsJsonPrimitive().isNumber()) {
               String var4 = "Failed requirement.";
               throw new IllegalArgumentException(var4.toString());
            } else {
               long status = rawRevision.getAsBigDecimal().longValueExact();
               int $i$a$_also_AircraftArmamentSnapshot$Companion$decodeSeek$revision$1 = 0;
               if (status < 0L) {
                  String var25 = "Failed requirement.";
                  throw new IllegalArgumentException(var25.toString());
               } else {
                  String target = string$default(this, json, "Status", 32, false, 8, null);
                  $i$a$_also_AircraftArmamentSnapshot$Companion$decodeSeek$revision$1 = 0;
                  String[] progress = new String[]{"NO_TARGET", "ACQUIRING", "READY", "UNAVAILABLE"};
                  if (!SetsKt.setOf(progress).contains(target)) {
                     String var26 = "Failed requirement.";
                     throw new IllegalArgumentException(var26.toString());
                  } else {
                     Object var41 = null;
                     Vec3 var44 = null;
                     label169: {
                        var10000 = json.get("TargetUUID");
                        if (var10000 != null) {
                           JsonElement var23 = var10000;
                           int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeSeek$target$1 = 0;
                           if ((!var23.isJsonNull() ? var23 : null) != null) {
                              $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeSeek$target$1 = 0;
                              var41 = UUID.fromString(string$default(AircraftArmamentSnapshot.Companion, json, "TargetUUID", 36, false, 8, null));
                              break label169;
                           }
                        }

                        var41 = null;
                     }

                     UUID targetUuid = (UUID)var41;
                     label163: {
                        
                        var10000 = json.get("TargetPosition");
                        if (var10000 != null) {
                           JsonElement it = var10000;
                           int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeSeek$position$1 = 0;
                           var10000 = !it.isJsonNull() ? it : null;
                           if (var10000 != null) {
                              JsonElement itx = var10000;
                              $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeSeek$position$1 = 0;
                              var44 = AircraftArmamentSnapshot.Companion.vector(itx, 3.0E7);
                              break label163;
                           }
                        }

                        var44 = null;
                     }

                     Vec3 position = var44;
                     boolean ready = this.readBoolean(json, "Ready", false);
                     double progressx = this.number(json, "Progress", 0.0, 0.0, 1.0);
                     String weapon = this.string(json, "WeaponId", 128, true);
                     var10000 = json.get("TargetType");
                     boolean block = Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "BLOCK");
                     if (position != null && targetUuid == null && !block) {
                        String var36 = "Failed requirement.";
                        throw new IllegalArgumentException(var36.toString());
                     } else if (targetUuid != null && position == null) {
                        String var35 = "Failed requirement.";
                        throw new IllegalArgumentException(var35.toString());
                     } else if ((targetUuid != null || block) && StringsKt.isBlank(weapon)) {
                        String var34 = "Failed requirement.";
                        throw new IllegalArgumentException(var34.toString());
                     } else if (Intrinsics.areEqual(target, "READY") != ready) {
                        String var33 = "Failed requirement.";
                        throw new IllegalArgumentException(var33.toString());
                     } else if (ready && (position == null || !Intrinsics.areEqual(target, "READY") || progressx != 1.0)) {
                        String var32 = "Failed requirement.";
                        throw new IllegalArgumentException(var32.toString());
                     } else {
                        String category = decodeSeek$optionalString(json, "Category");
                        String mode = decodeSeek$optionalString(json, "GuidanceMode");
                        String slot = decodeSeek$optionalString(json, "Slot");
                        if (category.length() != 0 && !AircraftArmamentSnapshot.categories.contains(category)) {
                           String var39 = "Failed requirement.";
                           throw new IllegalArgumentException(var39.toString());
                        } else {
                           String[] var17 = new String[]{"", "INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "ANTI_RADIATION", "GROUND_INFRARED"};
                           if (!SetsKt.setOf(var17).contains(mode)) {
                              String var38 = "Failed requirement.";
                              throw new IllegalArgumentException(var38.toString());
                           } else {
                              var17 = new String[]{"", "PRIMARY", "SECONDARY"};
                              if (!SetsKt.setOf(var17).contains(slot)) {
                                 String var18 = "Failed requirement.";
                                 throw new IllegalArgumentException(var18.toString());
                              } else {
                                 return new AircraftSeekView(
                                    status,
                                    weapon,
                                    targetUuid,
                                    position,
                                    progressx,
                                    ready,
                                    target,
                                    category,
                                    mode,
                                    this.number(json, "ConeDegrees", 0.0, 0.0, 120.0),
                                    this.number(json, "Range", 0.0, 0.0, 5000.0),
                                    json.has("LockTicks") ? this.integer(json, "LockTicks", 0, 200) : 0,
                                    slot,
                                    this.decodeReach(json),
                                    this.number(json, "FovDegrees", 0.0, 0.0, 90.0)
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private final List<AircraftTargetReach.Reach> decodeReach(JsonObject json) {
         JsonElement var10000 = json.get("Reach");
         if (var10000 != null) {
            JsonElement $this$mapTo$iv$iv = var10000;
            int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeReach$raw$1 = 0;
            var10000 = !$this$mapTo$iv$iv.isJsonNull() ? $this$mapTo$iv$iv : null;
            if (var10000 != null) {
               JsonElement raw = var10000;
               if (!raw.isJsonArray() || raw.getAsJsonArray().size() > 4) {
                  String var15 = "Failed requirement.";
                  throw new IllegalArgumentException(var15.toString());
               }

               JsonArray var18 = raw.getAsJsonArray();
               Intrinsics.checkNotNullExpressionValue(var18, "getAsJsonArray(...)");
               Iterable $this$map$iv = (Iterable)var18;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$decodeReach$raw$1 = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  JsonElement it = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftArmamentSnapshot$Companion$decodeReach$1 = 0;
                  if (!it.isJsonObject()) {
                     String var12 = "Failed requirement.";
                     throw new IllegalArgumentException(var12.toString());
                  }

                  JsonObject o = it.getAsJsonObject();
                  AircraftArmamentSnapshot.Companion var10002 = AircraftArmamentSnapshot.Companion;
                  Intrinsics.checkNotNull(o);
                  destination$iv$iv.add(
                     new AircraftTargetReach.Reach(
                        var10002.number(o, "Cone", 0.0, 0.0, 120.0), AircraftArmamentSnapshot.Companion.number(o, "Range", 0.0, 0.0, 5000.0)
                     )
                  );
               }

               return (List<AircraftTargetReach.Reach>)destination$iv$iv;
            }
         }

         return CollectionsKt.emptyList();
      }

      private final Map<String, List<String>> nativeWeaponIds(JsonObject mount, List<String> allowed) {
         LinkedHashMap result = new LinkedHashMap();
         JsonElement var10000 = mount.get("WeaponId");
         if (var10000 != null) {
            boolean var46 = false;
            JsonElement it;
            label134: {
               it = var10000;
               int $i$a$_let_AircraftArmamentSnapshot$Companion$nativeWeaponIds$1 = 0;
               if (it.isJsonPrimitive() && it.getAsJsonPrimitive().isString()) {
                  int fallback = it.getAsString().length();
                  if (1 <= fallback ? fallback < 129 : false) {
                     var46 = true;
                     break label134;
                  }
               }

               var46 = false;
            }

            if (!var46) {
               String var33 = "Failed requirement.";
               throw new IllegalArgumentException(var33.toString());
            }

            List fallback = Collections.singletonList(it.getAsString());
            Iterable $this$forEach$iv = allowed;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               String id = (String)element$iv;
               int $i$a$_forEach_AircraftArmamentSnapshot$Companion$nativeWeaponIds$1$1 = 0;
               result.put(id, fallback);
            }
         }

         var10000 = mount.get("NativeWeaponIds");
         if (var10000 != null) {
            JsonElement raw = var10000;
            int $i$a$_let_AircraftArmamentSnapshot$Companion$nativeWeaponIds$2 = 0;
            if (!raw.isJsonObject() || raw.getAsJsonObject().size() > 256) {
               String var32 = "Failed requirement.";
               throw new IllegalArgumentException(var32.toString());
            }

            for (Entry var31 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.getAsJsonObject().entrySet()) {
               Intrinsics.checkNotNull(var31);
               String id = (String)var31.getKey();
               JsonElement value = (JsonElement)var31.getValue();
               if (!allowed.contains(id)) {
                  String var39 = "Failed requirement.";
                  throw new IllegalArgumentException(var39.toString());
               }

               List var49;
               if (value.isJsonArray()) {
                  JsonArray var48 = value.getAsJsonArray();
                  Intrinsics.checkNotNullExpressionValue(var48, "getAsJsonArray(...)");
                  var49 = CollectionsKt.toList((Iterable)var48);
               } else {
                  var49 = CollectionsKt.listOf(value);
               }

               List values = var49;
               int var37 = values.size();
               if (1 <= var37 ? var37 >= 33 : true) {
                  String var43 = "Failed requirement.";
                  throw new IllegalArgumentException(var43.toString());
               }

               Map var38 = result;
               Iterable $this$map$iv = values;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  boolean var52 = false;
                  JsonElement itx;
                  label107: {
                     itx = (JsonElement)item$iv$iv;
                     int $i$a$_map_AircraftArmamentSnapshot$Companion$nativeWeaponIds$2$1 = 0;
                     if (itx.isJsonPrimitive() && itx.getAsJsonPrimitive().isString()) {
                        int $this$none$iv = itx.getAsString().length();
                        if (1 <= $this$none$iv ? $this$none$iv < 129 : false) {
                           boolean var51 = false;
                           String var50 = itx.getAsString();
                           Intrinsics.checkNotNullExpressionValue(var50, "getAsString(...)");
                           CharSequence $this$none$ivx = var50;
                           int $i$f$none = 0;
                           int var24 = 0;

                           while (true) {
                              if (var24 >= $this$none$ivx.length()) {
                                 var51 = true;
                                 break;
                              }

                              char element$iv = $this$none$ivx.charAt(var24);
                              int $i$a$_none_AircraftArmamentSnapshot$Companion$nativeWeaponIds$2$1$1 = 0;
                              if (Character.isISOControl(element$iv)) {
                                 var51 = false;
                                 break;
                              }

                              var24++;
                           }

                           if (var51) {
                              var52 = true;
                              break label107;
                           }
                        }
                     }

                     var52 = false;
                  }

                  if (!var52) {
                     String var45 = "Failed requirement.";
                     throw new IllegalArgumentException(var45.toString());
                  }

                  destination$iv$iv.add(itx.getAsString());
               }

               List var42 = Collections.unmodifiableList((List)destination$iv$iv);
               var38.put(id, var42);
            }
         }

         Map var53 = Collections.unmodifiableMap(result);
         Intrinsics.checkNotNullExpressionValue(var53, "unmodifiableMap(...)");
         return var53;
      }

      @NotNull
      public final Map<String, String> selections(@Nullable JsonObject raw, @NotNull AircraftDefinitionView definition) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         LinkedHashMap result = new LinkedHashMap();
         if (raw == null) {
            Map var21 = Collections.unmodifiableMap(result);
            Intrinsics.checkNotNullExpressionValue(var21, "unmodifiableMap(...)");
            return var21;
         } else if (raw.size() > definition.getMounts().size()) {
            String var16 = "Failed requirement.";
            throw new IllegalArgumentException(var16.toString());
         } else {
            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.entrySet()) {
               Intrinsics.checkNotNull(var5);
               String pairId = (String)var5.getKey();
               JsonElement value = (JsonElement)var5.getValue();
               Iterable $this$firstOrNull$iv = definition.getMounts();
               int $i$f$firstOrNull = 0;
               Iterator var12 = $this$firstOrNull$iv.iterator();

               Object var10000;
               while (true) {
                  if (!var12.hasNext()) {
                     var10000 = null;
                     break;
                  }

                  Object element$iv = var12.next();
                  AircraftMountView it = (AircraftMountView)element$iv;
                  int $i$a$_firstOrNull_AircraftArmamentSnapshot$Companion$selections$pair$1 = 0;
                  if (Intrinsics.areEqual(it.getId(), pairId)) {
                     var10000 = element$iv;
                     break;
                  }
               }

               var10000 = (AircraftMountView)var10000;
               if ((AircraftMountView)var10000 == null) {
                  throw new IllegalStateException("unknown hardpoint".toString());
               }

               AircraftMountView pair = (AircraftMountView)var10000;
               if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                  String var17 = "Failed requirement.";
                  throw new IllegalArgumentException(var17.toString());
               }

               String id = value.getAsString();
               if (!pair.getAllowed().contains(id)) {
                  String var18 = "Failed requirement.";
                  throw new IllegalArgumentException(var18.toString());
               }

               result.put(pairId, id);
            }

            Map var20 = Collections.unmodifiableMap(result);
            Intrinsics.checkNotNullExpressionValue(var20, "unmodifiableMap(...)");
            return var20;
         }
      }

      @NotNull
      public final Vec3 vector(@Nullable JsonElement value, double limit) {
         if (value != null) {
            JsonArray var10000 = value.getAsJsonArray();
            if (var10000 != null) {
               JsonArray array = var10000;
               if (array.size() != 3) {
                  String var6 = "Failed requirement.";
                  throw new IllegalArgumentException(var6.toString());
               }

               JsonElement var10001 = array.get(0);
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               double x = this.finiteNumber(var10001, -limit, limit);
               var10001 = array.get(1);
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               double y = this.finiteNumber(var10001, -limit, limit);
               var10001 = array.get(2);
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               double z = this.finiteNumber(var10001, -limit, limit);
               return new Vec3(x, y, z);
            }
         }

         throw new IllegalStateException("vector".toString());
      }

      private final Map<String, List<String>> groups(JsonObject json, String key) {
         JsonObject var10000 = json.getAsJsonObject(key);
         if (var10000 == null) {
            return MapsKt.emptyMap();
         } else {
            JsonObject raw = var10000;
            if (raw.size() > 256) {
               String var5 = "Failed requirement.";
               throw new IllegalArgumentException(var5.toString());
            } else {
               int count = 0;
               Set var22 = raw.entrySet();
               Intrinsics.checkNotNullExpressionValue(var22, "entrySet(...)");
               Iterable $this$associate$iv = var22;
               int $i$f$associate = 0;
               int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
               Map destination$iv$iv = new LinkedHashMap(capacity$iv);
               int $i$f$associateTo = 0;

               for (Object element$iv$iv : $this$associate$iv) {
                  Entry var15 = (Entry)element$iv$iv;
                  int $i$a$_associate_AircraftArmamentSnapshot$Companion$groups$1 = 0;
                  Intrinsics.checkNotNull(var15);
                  String id = (String)var15.getKey();
                  JsonElement value = (JsonElement)var15.getValue();
                  AircraftArmamentSnapshot.Companion var23 = AircraftArmamentSnapshot.Companion;
                  Intrinsics.checkNotNull(id);
                  var23.resource(id);
                  AircraftArmamentSnapshot.Companion var24 = AircraftArmamentSnapshot.Companion;
                  JsonArray var10001 = value.getAsJsonArray();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonArray(...)");
                  List names = var24.strings(var10001, 128);
                  count += names.size();
                  if (count > 1024) {
                     String var20 = "Failed requirement.";
                     throw new IllegalArgumentException(var20.toString());
                  }

                  Pair var21 = TuplesKt.to(id, names);
                  destination$iv$iv.put(var21.getFirst(), var21.getSecond());
               }

               Map var25 = Collections.unmodifiableMap(destination$iv$iv);
               Intrinsics.checkNotNullExpressionValue(var25, "unmodifiableMap(...)");
               return var25;
            }
         }
      }

      private final List<String> strings(JsonObject json, String key, int cap) {
         return this.strings(this.array(json, key, cap), cap);
      }

      private final List<String> strings(JsonArray array, int cap) {
         if (array.size() > cap) {
            String var18 = "Failed requirement.";
            throw new IllegalArgumentException(var18.toString());
         } else {
            Iterable $this$map$iv = (Iterable)array;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonElement it = (JsonElement)item$iv$iv;
               int $i$a$_map_AircraftArmamentSnapshot$Companion$strings$result$1 = 0;
               if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isString()) {
                  String text = "Failed requirement.";
                  throw new IllegalArgumentException(text.toString());
               }

               String var14 = it.getAsString();
               int $i$a$_also_AircraftArmamentSnapshot$Companion$strings$result$1$1 = 0;
               Intrinsics.checkNotNull(var14);
               if (StringsKt.isBlank(var14) || var14.length() > 128) {
                  String var16 = "Failed requirement.";
                  throw new IllegalArgumentException(var16.toString());
               }

               destination$iv$iv.add(var14);
            }

            List result = (List)destination$iv$iv;
            if (CollectionsKt.distinct(result).size() != result.size()) {
               String var19 = "Failed requirement.";
               throw new IllegalArgumentException(var19.toString());
            } else {
               List var10000 = Collections.unmodifiableList(result);
               Intrinsics.checkNotNullExpressionValue(var10000, "unmodifiableList(...)");
               return var10000;
            }
         }
      }

      private final JsonArray array(JsonObject json, String key, int cap) {
         JsonArray var10000 = json.getAsJsonArray(key);
         if (var10000 == null) {
            var10000 = new JsonArray();
         }

         JsonArray var4 = var10000;
         int $i$a$_also_AircraftArmamentSnapshot$Companion$array$1 = 0;
         if (var4.size() > cap) {
            String var7 = "Failed requirement.";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return var4;
         }
      }

      private final ResourceLocation resource(String text) {
         ResourceLocation var10000 = ResourceLocation.tryParse(text);
         if (var10000 != null) {
            ResourceLocation var2 = var10000;
            int $i$a$_takeIf_AircraftArmamentSnapshot$Companion$resource$1 = 0;
            var10000 = text.length() <= 256 ? var2 : null;
            if (var10000 != null) {
               return var10000;
            }
         }

         throw new IllegalStateException("resource ID".toString());
      }

      private final ResourceLocation optionalResource(JsonObject json, String key) {
         JsonElement var10000 = json.get(key);
         if (var10000 != null) {
            JsonElement var3 = var10000;
            int $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$optionalResource$1 = 0;
            if ((!var3.isJsonNull() ? var3 : null) != null) {
               $i$a$_takeUnless_AircraftArmamentSnapshot$Companion$optionalResource$1 = 0;
               return AircraftArmamentSnapshot.Companion.resource(string$default(AircraftArmamentSnapshot.Companion, json, key, 256, false, 8, null));
            }
         }

         return null;
      }

      private final String string(JsonObject json, String key, int cap, boolean empty) {
         JsonElement var10000 = json.get(key);
         if (var10000 == null) {
            throw new IllegalStateException(key.toString());
         } else {
            JsonElement value = var10000;
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
               String var10 = "Failed requirement.";
               throw new IllegalArgumentException(var10.toString());
            } else {
               boolean var11 = false;
               String var6;
               label36: {
                  label35: {
                     var6 = value.getAsString();
                     int $i$a$_also_AircraftArmamentSnapshot$Companion$string$1 = 0;
                     if (var6.length() <= cap) {
                        if (empty) {
                           break label35;
                        }

                        Intrinsics.checkNotNull(var6);
                        if (!StringsKt.isBlank(var6)) {
                           break label35;
                        }
                     }

                     var11 = false;
                     break label36;
                  }

                  var11 = true;
               }

               if (!var11) {
                  String var9 = "Failed requirement.";
                  throw new IllegalArgumentException(var9.toString());
               } else {
                  Intrinsics.checkNotNullExpressionValue(var6, "also(...)");
                  return var6;
               }
            }
         }
      }

      // $VF: synthetic method
      static String string$default(AircraftArmamentSnapshot.Companion var0, JsonObject var1, String var2, int var3, boolean var4, int var5, Object var6) {
         if ((var5 & 8) != 0) {
            var4 = false;
         }

         return var0.string(var1, var2, var3, var4);
      }

      private final boolean readBoolean(JsonObject json, String key, boolean fallback) {
         JsonElement var10000 = json.get(key);
         if (var10000 == null) {
            return fallback;
         } else {
            JsonElement value = var10000;
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
               String var5 = "Failed requirement.";
               throw new IllegalArgumentException(var5.toString());
            } else {
               return value.getAsBoolean();
            }
         }
      }

      private final int integer(JsonObject json, String key, int min, int max) {
         JsonElement var10001 = json.get(key);
         if (var10001 == null) {
            throw new IllegalStateException(key.toString());
         } else {
            double number = this.finiteNumber(var10001, min, max);
            if (number != Math.floor(number)) {
               String var7 = "Failed requirement.";
               throw new IllegalArgumentException(var7.toString());
            } else {
               return (int)number;
            }
         }
      }

      private final double number(JsonObject json, String key, double fallback, double min, double max) {
         JsonElement var10000 = json.get(key);
         double var11;
         if (var10000 != null) {
            JsonElement it = var10000;
            int $i$a$_let_AircraftArmamentSnapshot$Companion$number$1 = 0;
            var11 = AircraftArmamentSnapshot.Companion.finiteNumber(it, min, max);
         } else {
            var11 = fallback;
         }

         return var11;
      }

      private final double finiteNumber(JsonElement value, double min, double max) {
         if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            String it = "Failed requirement.";
            throw new IllegalArgumentException(it.toString());
         } else {
            double var6 = value.getAsDouble();
            int $i$a$_also_AircraftArmamentSnapshot$Companion$finiteNumber$1 = 0;
            if (Double.isInfinite(var6) || Double.isNaN(var6) || (min <= var6 ? !(var6 <= max) : true)) {
               String var13 = "Failed requirement.";
               throw new IllegalArgumentException(var13.toString());
            } else {
               return var6;
            }
         }
      }

      private static final String decodeSeek$optionalString(JsonObject $json, String key) {
         return $json.has(key) ? AircraftArmamentSnapshot.Companion.string($json, key, 32, true) : "";
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public abstract static sealed class DecodeResult permits AircraftArmamentSnapshot.DecodeResult.Invalid, AircraftArmamentSnapshot.DecodeResult.Ok {
      private DecodeResult() {
      }

      // $VF: synthetic method
      public DecodeResult(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Invalid extends AircraftArmamentSnapshot.DecodeResult {
         @NotNull
         private final String reason;

         public Invalid(@NotNull String reason) {
            super(null);
            Intrinsics.checkNotNullParameter(reason, "reason");
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftArmamentSnapshot.DecodeResult.Invalid copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftArmamentSnapshot.DecodeResult.Invalid(reason);
         }

         // $VF: synthetic method
         public static AircraftArmamentSnapshot.DecodeResult.Invalid copy$default(
            AircraftArmamentSnapshot.DecodeResult.Invalid var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Invalid(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftArmamentSnapshot.DecodeResult.Invalid var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }

            public static final class Ok extends AircraftArmamentSnapshot.DecodeResult {
         @NotNull
         private final AircraftArmamentSnapshot snapshot;

         public Ok(@NotNull AircraftArmamentSnapshot snapshot) {
            super(null);
            Intrinsics.checkNotNullParameter(snapshot, "snapshot");
            this.snapshot = snapshot;
         }

         @NotNull
         public final AircraftArmamentSnapshot getSnapshot() {
            return this.snapshot;
         }

         @NotNull
         public final AircraftArmamentSnapshot component1() {
            return this.snapshot;
         }

         @NotNull
         public final AircraftArmamentSnapshot.DecodeResult.Ok copy(@NotNull AircraftArmamentSnapshot snapshot) {
            Intrinsics.checkNotNullParameter(snapshot, "snapshot");
            return new AircraftArmamentSnapshot.DecodeResult.Ok(snapshot);
         }

         // $VF: synthetic method
         public static AircraftArmamentSnapshot.DecodeResult.Ok copy$default(
            AircraftArmamentSnapshot.DecodeResult.Ok var0, AircraftArmamentSnapshot var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.snapshot;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Ok(snapshot=" + this.snapshot + ")";
         }

         @Override
         public int hashCode() {
            return this.snapshot.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftArmamentSnapshot.DecodeResult.Ok var2) ? false : Intrinsics.areEqual(this.snapshot, var2.snapshot);
            }
         }
      }
   }
}
