package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftDefinitionView {
   @NotNull
   private final String name;
   @NotNull
   private final List<String> builtIn;
   @NotNull
   private final List<AircraftPairView> pairs;
   @Nullable
   private final AircraftPodView pod;
   @NotNull
   private final Map<String, List<String>> neutralGroups;
   @NotNull
   private final List<AircraftSingleView> singles;
   private final double maxPayloadKg;
   private final int maxWeaponsPerPylon;
   @NotNull
   private final AircraftLoadoutRules loadoutRules;
   @NotNull
   private final List<AircraftMountView> mounts;

   @JvmOverloads
   public AircraftDefinitionView(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups,
      @NotNull List<AircraftSingleView> singles,
      double maxPayloadKg,
      int maxWeaponsPerPylon,
      @NotNull AircraftLoadoutRules loadoutRules
   ) {
      super();
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
      Intrinsics.checkNotNullParameter(singles, "singles");
      Intrinsics.checkNotNullParameter(loadoutRules, "loadoutRules");
      this.name = name;
      this.builtIn = builtIn;
      this.pairs = pairs;
      this.pod = pod;
      this.neutralGroups = neutralGroups;
      this.singles = singles;
      this.maxPayloadKg = maxPayloadKg;
      this.maxWeaponsPerPylon = maxWeaponsPerPylon;
      this.loadoutRules = loadoutRules;
      List var10001 = Collections.unmodifiableList(CollectionsKt.plus(this.pairs, this.singles));
      Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableList(...)");
      this.mounts = var10001;
   }

   // $VF: synthetic method
   public AircraftDefinitionView(
      String var1,
      List var2,
      List var3,
      AircraftPodView var4,
      Map var5,
      List var6,
      double var7,
      int var9,
      AircraftLoadoutRules var10,
      int var11,
      DefaultConstructorMarker var12
   ) {
      if ((var11 & 32) != 0) {
         var6 = CollectionsKt.emptyList();
      }

      if ((var11 & 64) != 0) {
         var7 = 0.0;
      }

      if ((var11 & 128) != 0) {
         var9 = 1;
      }

      if ((var11 & 256) != 0) {
         var10 = AircraftLoadoutRules.EMPTY;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var9, var10);
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   @NotNull
   public final List<String> getBuiltIn() {
      return this.builtIn;
   }

   @NotNull
   public final List<AircraftPairView> getPairs() {
      return this.pairs;
   }

   @Nullable
   public final AircraftPodView getPod() {
      return this.pod;
   }

   @NotNull
   public final Map<String, List<String>> getNeutralGroups() {
      return this.neutralGroups;
   }

   @NotNull
   public final List<AircraftSingleView> getSingles() {
      return this.singles;
   }

   public final double getMaxPayloadKg() {
      return this.maxPayloadKg;
   }

   public final int getMaxWeaponsPerPylon() {
      return this.maxWeaponsPerPylon;
   }

   @NotNull
   public final AircraftLoadoutRules getLoadoutRules() {
      return this.loadoutRules;
   }

   @NotNull
   public final List<AircraftMountView> getMounts() {
      return this.mounts;
   }

   @NotNull
   public final String component1() {
      return this.name;
   }

   @NotNull
   public final List<String> component2() {
      return this.builtIn;
   }

   @NotNull
   public final List<AircraftPairView> component3() {
      return this.pairs;
   }

   @Nullable
   public final AircraftPodView component4() {
      return this.pod;
   }

   @NotNull
   public final Map<String, List<String>> component5() {
      return this.neutralGroups;
   }

   @NotNull
   public final List<AircraftSingleView> component6() {
      return this.singles;
   }

   public final double component7() {
      return this.maxPayloadKg;
   }

   public final int component8() {
      return this.maxWeaponsPerPylon;
   }

   @NotNull
   public final AircraftLoadoutRules component9() {
      return this.loadoutRules;
   }

   @NotNull
   public final AircraftDefinitionView copy(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups,
      @NotNull List<AircraftSingleView> singles,
      double maxPayloadKg,
      int maxWeaponsPerPylon,
      @NotNull AircraftLoadoutRules loadoutRules
   ) {
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
      Intrinsics.checkNotNullParameter(singles, "singles");
      Intrinsics.checkNotNullParameter(loadoutRules, "loadoutRules");
      return new AircraftDefinitionView(name, builtIn, pairs, pod, neutralGroups, singles, maxPayloadKg, maxWeaponsPerPylon, loadoutRules);
   }

   // $VF: synthetic method
   public static AircraftDefinitionView copy$default(
      AircraftDefinitionView var0,
      String var1,
      List var2,
      List var3,
      AircraftPodView var4,
      Map var5,
      List var6,
      double var7,
      int var9,
      AircraftLoadoutRules var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 1) != 0) {
         var1 = var0.name;
      }

      if ((var11 & 2) != 0) {
         var2 = var0.builtIn;
      }

      if ((var11 & 4) != 0) {
         var3 = var0.pairs;
      }

      if ((var11 & 8) != 0) {
         var4 = var0.pod;
      }

      if ((var11 & 16) != 0) {
         var5 = var0.neutralGroups;
      }

      if ((var11 & 32) != 0) {
         var6 = var0.singles;
      }

      if ((var11 & 64) != 0) {
         var7 = var0.maxPayloadKg;
      }

      if ((var11 & 128) != 0) {
         var9 = var0.maxWeaponsPerPylon;
      }

      if ((var11 & 256) != 0) {
         var10 = var0.loadoutRules;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var10);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftDefinitionView(name="
         + this.name
         + ", builtIn="
         + this.builtIn
         + ", pairs="
         + this.pairs
         + ", pod="
         + this.pod
         + ", neutralGroups="
         + this.neutralGroups
         + ", singles="
         + this.singles
         + ", maxPayloadKg="
         + this.maxPayloadKg
         + ", maxWeaponsPerPylon="
         + this.maxWeaponsPerPylon
         + ", loadoutRules="
         + this.loadoutRules
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.name.hashCode();
      result = result * 31 + this.builtIn.hashCode();
      result = result * 31 + this.pairs.hashCode();
      result = result * 31 + (this.pod == null ? 0 : this.pod.hashCode());
      result = result * 31 + this.neutralGroups.hashCode();
      result = result * 31 + this.singles.hashCode();
      result = result * 31 + Double.hashCode(this.maxPayloadKg);
      result = result * 31 + Integer.hashCode(this.maxWeaponsPerPylon);
      return result * 31 + this.loadoutRules.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftDefinitionView var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.name, var2.name)) {
         return false;
      } else if (!Intrinsics.areEqual(this.builtIn, var2.builtIn)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pairs, var2.pairs)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pod, var2.pod)) {
         return false;
      } else if (!Intrinsics.areEqual(this.neutralGroups, var2.neutralGroups)) {
         return false;
      } else if (!Intrinsics.areEqual(this.singles, var2.singles)) {
         return false;
      } else if (Double.compare(this.maxPayloadKg, var2.maxPayloadKg) != 0) {
         return false;
      } else {
         return this.maxWeaponsPerPylon != var2.maxWeaponsPerPylon ? false : Intrinsics.areEqual(this.loadoutRules, var2.loadoutRules);
      }
   }

   @JvmOverloads
   public AircraftDefinitionView(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups,
      @NotNull List<AircraftSingleView> singles,
      double maxPayloadKg,
      int maxWeaponsPerPylon
   ) {
      this(name, builtIn, pairs, pod, neutralGroups, singles, maxPayloadKg, maxWeaponsPerPylon, null, 256, null);
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
      Intrinsics.checkNotNullParameter(singles, "singles");
   }

   @JvmOverloads
   public AircraftDefinitionView(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups,
      @NotNull List<AircraftSingleView> singles,
      double maxPayloadKg
   ) {
      this(name, builtIn, pairs, pod, neutralGroups, singles, maxPayloadKg, 0, null, 384, null);
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
      Intrinsics.checkNotNullParameter(singles, "singles");
   }

   @JvmOverloads
   public AircraftDefinitionView(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups,
      @NotNull List<AircraftSingleView> singles
   ) {
      this(name, builtIn, pairs, pod, neutralGroups, singles, 0.0, 0, null, 448, null);
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
      Intrinsics.checkNotNullParameter(singles, "singles");
   }

   @JvmOverloads
   public AircraftDefinitionView(
      @NotNull String name,
      @NotNull List<String> builtIn,
      @NotNull List<AircraftPairView> pairs,
      @Nullable AircraftPodView pod,
      @NotNull Map<String, ? extends List<String>> neutralGroups
   ) {
      this(name, builtIn, pairs, pod, neutralGroups, null, 0.0, 0, null, 480, null);
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(builtIn, "builtIn");
      Intrinsics.checkNotNullParameter(pairs, "pairs");
      Intrinsics.checkNotNullParameter(neutralGroups, "neutralGroups");
   }
}
