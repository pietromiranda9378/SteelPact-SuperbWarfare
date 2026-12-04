package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftSingleView implements AircraftMountView {
   @NotNull
   private final String id;
   @NotNull
   private final String name;
   @NotNull
   private final Vec3 position;
   @NotNull
   private final List<String> allowed;
   @NotNull
   private final Map<String, List<String>> groups;
   private final int maxWeaponsPerPylon;
   private final double maxPylonMassKg;
   private final boolean internal;
   private final boolean quantitySelectable;
   @NotNull
   private final List<AircraftMountSweep> sweepFrames;
   @NotNull
   private final List<List<AircraftStoreAttachment.Station>> stations;
   @NotNull
   private final Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters;
   @NotNull
   private final Map<String, List<String>> nativeWeaponIds;
   @Nullable
   private final String mirror;
   @Nullable
   private final AircraftStoreAttachment.PylonAdapter pylonAdapter;
   @NotNull
   private final List<Vec3> positions;

   public AircraftSingleView(
      @NotNull String id,
      @NotNull String name,
      @NotNull Vec3 position,
      @NotNull List<String> allowed,
      @NotNull Map<String, ? extends List<String>> groups,
      int maxWeaponsPerPylon,
      double maxPylonMassKg,
      boolean internal,
      boolean quantitySelectable,
      @NotNull List<AircraftMountSweep> sweepFrames,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      @NotNull Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters,
      @NotNull Map<String, ? extends List<String>> nativeWeaponIds,
      @Nullable String mirror,
      @Nullable AircraftStoreAttachment.PylonAdapter pylonAdapter
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(allowed, "allowed");
      Intrinsics.checkNotNullParameter(groups, "groups");
      Intrinsics.checkNotNullParameter(sweepFrames, "sweepFrames");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(rackAdapters, "rackAdapters");
      Intrinsics.checkNotNullParameter(nativeWeaponIds, "nativeWeaponIds");
      super();
      this.id = id;
      this.name = name;
      this.position = position;
      this.allowed = allowed;
      this.groups = groups;
      this.maxWeaponsPerPylon = maxWeaponsPerPylon;
      this.maxPylonMassKg = maxPylonMassKg;
      this.internal = internal;
      this.quantitySelectable = quantitySelectable;
      this.sweepFrames = sweepFrames;
      this.stations = stations;
      this.rackAdapters = rackAdapters;
      this.nativeWeaponIds = nativeWeaponIds;
      this.mirror = mirror;
      this.pylonAdapter = pylonAdapter;
      List var10001 = Collections.singletonList(this.position);
      Intrinsics.checkNotNullExpressionValue(var10001, "singletonList(...)");
      this.positions = var10001;
   }

   // $VF: synthetic method
   public AircraftSingleView(
      String var1,
      String var2,
      Vec3 var3,
      List var4,
      Map var5,
      int var6,
      double var7,
      boolean var9,
      boolean var10,
      List var11,
      List var12,
      Map var13,
      Map var14,
      String var15,
      AircraftStoreAttachment.PylonAdapter var16,
      int var17,
      DefaultConstructorMarker var18
   ) {
      if ((var17 & 32) != 0) {
         var6 = 12;
      }

      if ((var17 & 64) != 0) {
         var7 = Double.POSITIVE_INFINITY;
      }

      if ((var17 & 128) != 0) {
         var9 = false;
      }

      if ((var17 & 256) != 0) {
         var10 = var9;
      }

      if ((var17 & 512) != 0) {
         var11 = CollectionsKt.emptyList();
      }

      if ((var17 & 1024) != 0) {
         var12 = CollectionsKt.emptyList();
      }

      if ((var17 & 2048) != 0) {
         var13 = MapsKt.emptyMap();
      }

      if ((var17 & 4096) != 0) {
         var14 = MapsKt.emptyMap();
      }

      if ((var17 & 8192) != 0) {
         var15 = null;
      }

      if ((var17 & 16384) != 0) {
         var16 = null;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   @NotNull
   @Override
   public String getId() {
      return this.id;
   }

   @NotNull
   @Override
   public String getName() {
      return this.name;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   @Override
   public List<String> getAllowed() {
      return this.allowed;
   }

   @NotNull
   @Override
   public Map<String, List<String>> getGroups() {
      return this.groups;
   }

   @Override
   public int getMaxWeaponsPerPylon() {
      return this.maxWeaponsPerPylon;
   }

   @Override
   public double getMaxPylonMassKg() {
      return this.maxPylonMassKg;
   }

   @Override
   public boolean getInternal() {
      return this.internal;
   }

   @Override
   public boolean getQuantitySelectable() {
      return this.quantitySelectable;
   }

   @NotNull
   @Override
   public List<AircraftMountSweep> getSweepFrames() {
      return this.sweepFrames;
   }

   @NotNull
   @Override
   public List<List<AircraftStoreAttachment.Station>> getStations() {
      return this.stations;
   }

   @NotNull
   @Override
   public Map<String, AircraftStoreAttachment.RackAdapter> getRackAdapters() {
      return this.rackAdapters;
   }

   @NotNull
   @Override
   public Map<String, List<String>> getNativeWeaponIds() {
      return this.nativeWeaponIds;
   }

   @Nullable
   @Override
   public String getMirror() {
      return this.mirror;
   }

   @Nullable
   @Override
   public AircraftStoreAttachment.PylonAdapter getPylonAdapter() {
      return this.pylonAdapter;
   }

   @NotNull
   @Override
   public List<Vec3> getPositions() {
      return this.positions;
   }

   @NotNull
   public final String component1() {
      return this.id;
   }

   @NotNull
   public final String component2() {
      return this.name;
   }

   @NotNull
   public final Vec3 component3() {
      return this.position;
   }

   @NotNull
   public final List<String> component4() {
      return this.allowed;
   }

   @NotNull
   public final Map<String, List<String>> component5() {
      return this.groups;
   }

   public final int component6() {
      return this.maxWeaponsPerPylon;
   }

   public final double component7() {
      return this.maxPylonMassKg;
   }

   public final boolean component8() {
      return this.internal;
   }

   public final boolean component9() {
      return this.quantitySelectable;
   }

   @NotNull
   public final List<AircraftMountSweep> component10() {
      return this.sweepFrames;
   }

   @NotNull
   public final List<List<AircraftStoreAttachment.Station>> component11() {
      return this.stations;
   }

   @NotNull
   public final Map<String, AircraftStoreAttachment.RackAdapter> component12() {
      return this.rackAdapters;
   }

   @NotNull
   public final Map<String, List<String>> component13() {
      return this.nativeWeaponIds;
   }

   @Nullable
   public final String component14() {
      return this.mirror;
   }

   @Nullable
   public final AircraftStoreAttachment.PylonAdapter component15() {
      return this.pylonAdapter;
   }

   @NotNull
   public final AircraftSingleView copy(
      @NotNull String id,
      @NotNull String name,
      @NotNull Vec3 position,
      @NotNull List<String> allowed,
      @NotNull Map<String, ? extends List<String>> groups,
      int maxWeaponsPerPylon,
      double maxPylonMassKg,
      boolean internal,
      boolean quantitySelectable,
      @NotNull List<AircraftMountSweep> sweepFrames,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      @NotNull Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters,
      @NotNull Map<String, ? extends List<String>> nativeWeaponIds,
      @Nullable String mirror,
      @Nullable AircraftStoreAttachment.PylonAdapter pylonAdapter
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(allowed, "allowed");
      Intrinsics.checkNotNullParameter(groups, "groups");
      Intrinsics.checkNotNullParameter(sweepFrames, "sweepFrames");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(rackAdapters, "rackAdapters");
      Intrinsics.checkNotNullParameter(nativeWeaponIds, "nativeWeaponIds");
      return new AircraftSingleView(
         id,
         name,
         position,
         allowed,
         groups,
         maxWeaponsPerPylon,
         maxPylonMassKg,
         internal,
         quantitySelectable,
         sweepFrames,
         stations,
         rackAdapters,
         nativeWeaponIds,
         mirror,
         pylonAdapter
      );
   }

   // $VF: synthetic method
   public static AircraftSingleView copy$default(
      AircraftSingleView var0,
      String var1,
      String var2,
      Vec3 var3,
      List var4,
      Map var5,
      int var6,
      double var7,
      boolean var9,
      boolean var10,
      List var11,
      List var12,
      Map var13,
      Map var14,
      String var15,
      AircraftStoreAttachment.PylonAdapter var16,
      int var17,
      Object var18
   ) {
      if ((var17 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var17 & 2) != 0) {
         var2 = var0.name;
      }

      if ((var17 & 4) != 0) {
         var3 = var0.position;
      }

      if ((var17 & 8) != 0) {
         var4 = var0.allowed;
      }

      if ((var17 & 16) != 0) {
         var5 = var0.groups;
      }

      if ((var17 & 32) != 0) {
         var6 = var0.maxWeaponsPerPylon;
      }

      if ((var17 & 64) != 0) {
         var7 = var0.maxPylonMassKg;
      }

      if ((var17 & 128) != 0) {
         var9 = var0.internal;
      }

      if ((var17 & 256) != 0) {
         var10 = var0.quantitySelectable;
      }

      if ((var17 & 512) != 0) {
         var11 = var0.sweepFrames;
      }

      if ((var17 & 1024) != 0) {
         var12 = var0.stations;
      }

      if ((var17 & 2048) != 0) {
         var13 = var0.rackAdapters;
      }

      if ((var17 & 4096) != 0) {
         var14 = var0.nativeWeaponIds;
      }

      if ((var17 & 8192) != 0) {
         var15 = var0.mirror;
      }

      if ((var17 & 16384) != 0) {
         var16 = var0.pylonAdapter;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftSingleView(id="
         + this.id
         + ", name="
         + this.name
         + ", position="
         + this.position
         + ", allowed="
         + this.allowed
         + ", groups="
         + this.groups
         + ", maxWeaponsPerPylon="
         + this.maxWeaponsPerPylon
         + ", maxPylonMassKg="
         + this.maxPylonMassKg
         + ", internal="
         + this.internal
         + ", quantitySelectable="
         + this.quantitySelectable
         + ", sweepFrames="
         + this.sweepFrames
         + ", stations="
         + this.stations
         + ", rackAdapters="
         + this.rackAdapters
         + ", nativeWeaponIds="
         + this.nativeWeaponIds
         + ", mirror="
         + this.mirror
         + ", pylonAdapter="
         + this.pylonAdapter
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + this.name.hashCode();
      result = result * 31 + this.position.hashCode();
      result = result * 31 + this.allowed.hashCode();
      result = result * 31 + this.groups.hashCode();
      result = result * 31 + Integer.hashCode(this.maxWeaponsPerPylon);
      result = result * 31 + Double.hashCode(this.maxPylonMassKg);
      result = result * 31 + Boolean.hashCode(this.internal);
      result = result * 31 + Boolean.hashCode(this.quantitySelectable);
      result = result * 31 + this.sweepFrames.hashCode();
      result = result * 31 + this.stations.hashCode();
      result = result * 31 + this.rackAdapters.hashCode();
      result = result * 31 + this.nativeWeaponIds.hashCode();
      result = result * 31 + (this.mirror == null ? 0 : this.mirror.hashCode());
      return result * 31 + (this.pylonAdapter == null ? 0 : this.pylonAdapter.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftSingleView var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.name, var2.name)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (!Intrinsics.areEqual(this.allowed, var2.allowed)) {
         return false;
      } else if (!Intrinsics.areEqual(this.groups, var2.groups)) {
         return false;
      } else if (this.maxWeaponsPerPylon != var2.maxWeaponsPerPylon) {
         return false;
      } else if (Double.compare(this.maxPylonMassKg, var2.maxPylonMassKg) != 0) {
         return false;
      } else if (this.internal != var2.internal) {
         return false;
      } else if (this.quantitySelectable != var2.quantitySelectable) {
         return false;
      } else if (!Intrinsics.areEqual(this.sweepFrames, var2.sweepFrames)) {
         return false;
      } else if (!Intrinsics.areEqual(this.stations, var2.stations)) {
         return false;
      } else if (!Intrinsics.areEqual(this.rackAdapters, var2.rackAdapters)) {
         return false;
      } else if (!Intrinsics.areEqual(this.nativeWeaponIds, var2.nativeWeaponIds)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.mirror, var2.mirror) ? false : Intrinsics.areEqual(this.pylonAdapter, var2.pylonAdapter);
      }
   }

   @Override
   public int getOneSidedPosition() {
      return AircraftMountView.DefaultImpls.getOneSidedPosition(this);
   }

   @NotNull
   @Override
   public Vec3 position(int index, double speed) {
      return AircraftMountView.DefaultImpls.position(this, index, speed);
   }

   @NotNull
   @Override
   public Vec3 positionAtFraction(int index, double fraction) {
      return AircraftMountView.DefaultImpls.positionAtFraction(this, index, fraction);
   }

   @NotNull
   @Override
   public List<Integer> storePositions(@Nullable AircraftStoreView store) {
      return AircraftMountView.DefaultImpls.storePositions(this, store);
   }
}
