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

public final class AircraftPairView implements AircraftMountView {
   @NotNull
   private final String id;
   @NotNull
   private final String name;
   @NotNull
   private final Vec3 left;
   @NotNull
   private final Vec3 right;
   @NotNull
   private final List<String> allowed;
   @NotNull
   private final Map<String, List<String>> groups;
   private final int maxWeaponsPerPylon;
   private final double maxPylonMassKg;
   @NotNull
   private final List<AircraftMountSweep> sweepFrames;
   @NotNull
   private final List<List<AircraftStoreAttachment.Station>> stations;
   @NotNull
   private final Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters;
   @NotNull
   private final Map<String, List<String>> nativeWeaponIds;
   private final int oneSidedPosition;
   @Nullable
   private final AircraftStoreAttachment.PylonAdapter pylonAdapter;
   @NotNull
   private final List<Vec3> positions;

   public AircraftPairView(
      @NotNull String id,
      @NotNull String name,
      @NotNull Vec3 left,
      @NotNull Vec3 right,
      @NotNull List<String> allowed,
      @NotNull Map<String, ? extends List<String>> groups,
      int maxWeaponsPerPylon,
      double maxPylonMassKg,
      @NotNull List<AircraftMountSweep> sweepFrames,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      @NotNull Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters,
      @NotNull Map<String, ? extends List<String>> nativeWeaponIds,
      int oneSidedPosition,
      @Nullable AircraftStoreAttachment.PylonAdapter pylonAdapter
   ) {
      super();
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(left, "left");
      Intrinsics.checkNotNullParameter(right, "right");
      Intrinsics.checkNotNullParameter(allowed, "allowed");
      Intrinsics.checkNotNullParameter(groups, "groups");
      Intrinsics.checkNotNullParameter(sweepFrames, "sweepFrames");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(rackAdapters, "rackAdapters");
      Intrinsics.checkNotNullParameter(nativeWeaponIds, "nativeWeaponIds");
      this.id = id;
      this.name = name;
      this.left = left;
      this.right = right;
      this.allowed = allowed;
      this.groups = groups;
      this.maxWeaponsPerPylon = maxWeaponsPerPylon;
      this.maxPylonMassKg = maxPylonMassKg;
      this.sweepFrames = sweepFrames;
      this.stations = stations;
      this.rackAdapters = rackAdapters;
      this.nativeWeaponIds = nativeWeaponIds;
      this.oneSidedPosition = oneSidedPosition;
      this.pylonAdapter = pylonAdapter;
      Vec3[] var16 = new Vec3[]{this.left, this.right};
      List var10001 = Collections.unmodifiableList(CollectionsKt.listOf(var16));
      Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableList(...)");
      this.positions = var10001;
   }

   // $VF: synthetic method
   public AircraftPairView(
      String var1,
      String var2,
      Vec3 var3,
      Vec3 var4,
      List var5,
      Map var6,
      int var7,
      double var8,
      List var10,
      List var11,
      Map var12,
      Map var13,
      int var14,
      AircraftStoreAttachment.PylonAdapter var15,
      int var16,
      DefaultConstructorMarker var17
   ) {
      if ((var16 & 64) != 0) {
         var7 = 12;
      }

      if ((var16 & 128) != 0) {
         var8 = Double.POSITIVE_INFINITY;
      }

      if ((var16 & 256) != 0) {
         var10 = CollectionsKt.emptyList();
      }

      if ((var16 & 512) != 0) {
         var11 = CollectionsKt.emptyList();
      }

      if ((var16 & 1024) != 0) {
         var12 = MapsKt.emptyMap();
      }

      if ((var16 & 2048) != 0) {
         var13 = MapsKt.emptyMap();
      }

      if ((var16 & 4096) != 0) {
         var14 = 1;
      }

      if ((var16 & 8192) != 0) {
         var15 = null;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12, var13, var14, var15);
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
   public final Vec3 getLeft() {
      return this.left;
   }

   @NotNull
   public final Vec3 getRight() {
      return this.right;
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

   @Override
   public int getOneSidedPosition() {
      return this.oneSidedPosition;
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
      return this.left;
   }

   @NotNull
   public final Vec3 component4() {
      return this.right;
   }

   @NotNull
   public final List<String> component5() {
      return this.allowed;
   }

   @NotNull
   public final Map<String, List<String>> component6() {
      return this.groups;
   }

   public final int component7() {
      return this.maxWeaponsPerPylon;
   }

   public final double component8() {
      return this.maxPylonMassKg;
   }

   @NotNull
   public final List<AircraftMountSweep> component9() {
      return this.sweepFrames;
   }

   @NotNull
   public final List<List<AircraftStoreAttachment.Station>> component10() {
      return this.stations;
   }

   @NotNull
   public final Map<String, AircraftStoreAttachment.RackAdapter> component11() {
      return this.rackAdapters;
   }

   @NotNull
   public final Map<String, List<String>> component12() {
      return this.nativeWeaponIds;
   }

   public final int component13() {
      return this.oneSidedPosition;
   }

   @Nullable
   public final AircraftStoreAttachment.PylonAdapter component14() {
      return this.pylonAdapter;
   }

   @NotNull
   public final AircraftPairView copy(
      @NotNull String id,
      @NotNull String name,
      @NotNull Vec3 left,
      @NotNull Vec3 right,
      @NotNull List<String> allowed,
      @NotNull Map<String, ? extends List<String>> groups,
      int maxWeaponsPerPylon,
      double maxPylonMassKg,
      @NotNull List<AircraftMountSweep> sweepFrames,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      @NotNull Map<String, AircraftStoreAttachment.RackAdapter> rackAdapters,
      @NotNull Map<String, ? extends List<String>> nativeWeaponIds,
      int oneSidedPosition,
      @Nullable AircraftStoreAttachment.PylonAdapter pylonAdapter
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(left, "left");
      Intrinsics.checkNotNullParameter(right, "right");
      Intrinsics.checkNotNullParameter(allowed, "allowed");
      Intrinsics.checkNotNullParameter(groups, "groups");
      Intrinsics.checkNotNullParameter(sweepFrames, "sweepFrames");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(rackAdapters, "rackAdapters");
      Intrinsics.checkNotNullParameter(nativeWeaponIds, "nativeWeaponIds");
      return new AircraftPairView(
         id,
         name,
         left,
         right,
         allowed,
         groups,
         maxWeaponsPerPylon,
         maxPylonMassKg,
         sweepFrames,
         stations,
         rackAdapters,
         nativeWeaponIds,
         oneSidedPosition,
         pylonAdapter
      );
   }

   // $VF: synthetic method
   public static AircraftPairView copy$default(
      AircraftPairView var0,
      String var1,
      String var2,
      Vec3 var3,
      Vec3 var4,
      List var5,
      Map var6,
      int var7,
      double var8,
      List var10,
      List var11,
      Map var12,
      Map var13,
      int var14,
      AircraftStoreAttachment.PylonAdapter var15,
      int var16,
      Object var17
   ) {
      if ((var16 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var16 & 2) != 0) {
         var2 = var0.name;
      }

      if ((var16 & 4) != 0) {
         var3 = var0.left;
      }

      if ((var16 & 8) != 0) {
         var4 = var0.right;
      }

      if ((var16 & 16) != 0) {
         var5 = var0.allowed;
      }

      if ((var16 & 32) != 0) {
         var6 = var0.groups;
      }

      if ((var16 & 64) != 0) {
         var7 = var0.maxWeaponsPerPylon;
      }

      if ((var16 & 128) != 0) {
         var8 = var0.maxPylonMassKg;
      }

      if ((var16 & 256) != 0) {
         var10 = var0.sweepFrames;
      }

      if ((var16 & 512) != 0) {
         var11 = var0.stations;
      }

      if ((var16 & 1024) != 0) {
         var12 = var0.rackAdapters;
      }

      if ((var16 & 2048) != 0) {
         var13 = var0.nativeWeaponIds;
      }

      if ((var16 & 4096) != 0) {
         var14 = var0.oneSidedPosition;
      }

      if ((var16 & 8192) != 0) {
         var15 = var0.pylonAdapter;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12, var13, var14, var15);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftPairView(id="
         + this.id
         + ", name="
         + this.name
         + ", left="
         + this.left
         + ", right="
         + this.right
         + ", allowed="
         + this.allowed
         + ", groups="
         + this.groups
         + ", maxWeaponsPerPylon="
         + this.maxWeaponsPerPylon
         + ", maxPylonMassKg="
         + this.maxPylonMassKg
         + ", sweepFrames="
         + this.sweepFrames
         + ", stations="
         + this.stations
         + ", rackAdapters="
         + this.rackAdapters
         + ", nativeWeaponIds="
         + this.nativeWeaponIds
         + ", oneSidedPosition="
         + this.oneSidedPosition
         + ", pylonAdapter="
         + this.pylonAdapter
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + this.name.hashCode();
      result = result * 31 + this.left.hashCode();
      result = result * 31 + this.right.hashCode();
      result = result * 31 + this.allowed.hashCode();
      result = result * 31 + this.groups.hashCode();
      result = result * 31 + Integer.hashCode(this.maxWeaponsPerPylon);
      result = result * 31 + Double.hashCode(this.maxPylonMassKg);
      result = result * 31 + this.sweepFrames.hashCode();
      result = result * 31 + this.stations.hashCode();
      result = result * 31 + this.rackAdapters.hashCode();
      result = result * 31 + this.nativeWeaponIds.hashCode();
      result = result * 31 + Integer.hashCode(this.oneSidedPosition);
      return result * 31 + (this.pylonAdapter == null ? 0 : this.pylonAdapter.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftPairView var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.name, var2.name)) {
         return false;
      } else if (!Intrinsics.areEqual(this.left, var2.left)) {
         return false;
      } else if (!Intrinsics.areEqual(this.right, var2.right)) {
         return false;
      } else if (!Intrinsics.areEqual(this.allowed, var2.allowed)) {
         return false;
      } else if (!Intrinsics.areEqual(this.groups, var2.groups)) {
         return false;
      } else if (this.maxWeaponsPerPylon != var2.maxWeaponsPerPylon) {
         return false;
      } else if (Double.compare(this.maxPylonMassKg, var2.maxPylonMassKg) != 0) {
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
         return this.oneSidedPosition != var2.oneSidedPosition ? false : Intrinsics.areEqual(this.pylonAdapter, var2.pylonAdapter);
      }
   }

   @Override
   public boolean getInternal() {
      return AircraftMountView.DefaultImpls.getInternal(this);
   }

   @Override
   public boolean getQuantitySelectable() {
      return AircraftMountView.DefaultImpls.getQuantitySelectable(this);
   }

   @Nullable
   @Override
   public String getMirror() {
      return AircraftMountView.DefaultImpls.getMirror(this);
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
