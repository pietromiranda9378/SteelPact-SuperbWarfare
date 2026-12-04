package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStorePerformanceText {
   @NotNull
   public static final AircraftStorePerformanceText INSTANCE = new AircraftStorePerformanceText();
   private static final double STANDARD_GRAVITY = 9.80665;
   private static final double TICKS = 20.0;

   private AircraftStorePerformanceText() {
   }

   @NotNull
   public final List<AircraftStorePerformanceText.Line> lines(@NotNull AircraftStorePerformance.Stats stats) {
      Intrinsics.checkNotNullParameter(stats, "stats");
      AircraftStorePerformanceText.Line[] var2 = new AircraftStorePerformanceText.Line[]{
         this.line("Turn rate", stats.getTurnRateDegreesPerSecond(), AircraftStorePerformanceText::lines$lambda$0),
         this.line("Explosive mass", stats.getExplosiveKgTnt(), AircraftStorePerformanceText::lines$lambda$1),
         this.line("Acceleration", stats.getAccelerationBlocksPerTickSquared(), AircraftStorePerformanceText::lines$lambda$2),
         null
      };
      AircraftStorePerformanceText.Line[] var10000 = var2;
      byte var10001 = 3;
      Double var10002 = stats.getTopSpeedMach();
      AircraftStorePerformanceText.Line var21;
      if (var10002 != null) {
         double it = var10002.doubleValue();
         byte var8 = 3;
         int $i$a$-let-AircraftStorePerformanceText$lines$4 = 0;
         AircraftStorePerformanceText.Line var9 = new AircraftStorePerformanceText.Line(
            "Top speed", "Mach " + INSTANCE.number(it), true, "tips.superbwarfare.aircraft_store.top_speed_mach"
         );
         var10000 = var2;
         var10001 = var8;
         var21 = var9;
      } else {
         var21 = this.line("Top speed", stats.getTopSpeedBlocksPerTick(), AircraftStorePerformanceText::lines$lambda$4);
      }

      var10000[var10001] = var21;
      Collection var18 = CollectionsKt.listOf(var2);
      var2 = new AircraftStorePerformanceText.Line[2];
      AircraftStorePerformanceText.Line[] var19 = var2;
      byte var22 = 0;
      Double var10003 = stats.getMaxLoadFactorG();
      AircraftStorePerformanceText.Line var24;
      if (var10003 != null) {
         double it = var10003.doubleValue();
         byte var15 = 0;
         Collection var7 = var18;
         int $i$a$-let-AircraftStorePerformanceText$lines$6 = 0;
         AircraftStorePerformanceText.Line var10 = new AircraftStorePerformanceText.Line(
            "Max load", INSTANCE.number(it) + " G", true, "tips.superbwarfare.aircraft_store.max_load"
         );
         var18 = var7;
         var19 = var2;
         var22 = var15;
         var24 = var10;
      } else {
         var24 = null;
      }

      var19[var22] = var24;
      AircraftStorePerformanceText.Line[] var20 = var2;
      byte var23 = 1;
      var10003 = stats.getMotorBurnSeconds();
      AircraftStorePerformanceText.Line var26;
      if (var10003 != null) {
         double var12 = var10003.doubleValue();
         byte var16 = 1;
         Collection var14 = var18;
         int $i$a$-let-AircraftStorePerformanceText$lines$7 = 0;
         AircraftStorePerformanceText.Line var17 = new AircraftStorePerformanceText.Line(
            "Motor burn", INSTANCE.number(var12) + " s", true, "tips.superbwarfare.aircraft_store.motor_burn"
         );
         var18 = var14;
         var20 = var2;
         var23 = var16;
         var26 = var17;
      } else {
         var26 = null;
      }

      var20[var23] = var26;
      return CollectionsKt.plus(var18, CollectionsKt.listOfNotNull(var2));
   }

   private final AircraftStorePerformanceText.Line line(String label, AircraftStorePerformance.Figure figure, Function1<? super Double, String> format) {
      Double var10000 = figure.getValue();
      AircraftStorePerformanceText.Line var7;
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-AircraftStorePerformanceText$line$1 = 0;
         var7 = new AircraftStorePerformanceText.Line(label, (String)format.invoke(it), true, null, 8, null);
      } else {
         var7 = new AircraftStorePerformanceText.Line;
         String var10003 = figure.getReason();
         if (var10003 == null) {
            var10003 = "Unknown";
         }

         var7./* $VF: Unable to resugar constructor */<init>(label, var10003, false, null, 8, null);
      }

      return var7;
   }

   @NotNull
   public final String number(double value) {
      String var10000;
      if (value >= 100.0) {
         Locale var4 = Locale.ROOT;
         String var5 = "%.0f";
         Object[] var6 = new Object[]{value};
         var10000 = String.format(var4, var5, Arrays.copyOf(var6, var6.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      } else if (value >= 10.0) {
         Locale var7 = Locale.ROOT;
         String var9 = "%.1f";
         Object[] var11 = new Object[]{value};
         var10000 = String.format(var7, var9, Arrays.copyOf(var11, var11.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         var10000 = StringsKt.removeSuffix(var10000, ".0");
      } else {
         Locale var8 = Locale.ROOT;
         String var10 = "%.2f";
         Object[] var12 = new Object[]{value};
         var10000 = String.format(var8, var10, Arrays.copyOf(var12, var12.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         char[] var3 = new char[]{'0'};
         var10000 = StringsKt.removeSuffix(StringsKt.trimEnd(var10000, var3), ".");
      }

      return var10000;
   }

   private static final String lines$lambda$0(double it) {
      return INSTANCE.number(it) + "°/s";
   }

   private static final String lines$lambda$1(double it) {
      return INSTANCE.number(it) + " kg TNT";
   }

   private static final String lines$lambda$2(double it) {
      double metresPerSecondSquared = it * 20.0 * 20.0;
      return INSTANCE.number(metresPerSecondSquared) + " m/s² (" + INSTANCE.number(metresPerSecondSquared / 9.80665) + " g)";
   }

   private static final String lines$lambda$4(double it) {
      return INSTANCE.number(it * 20.0) + " m/s (" + INSTANCE.number(it * 20.0 * 3.6) + " km/h)";
   }

         public static final class Line {
      @NotNull
      private final String label;
      @NotNull
      private final String value;
      private final boolean known;
      @Nullable
      private final String langKey;

      public Line(@NotNull String label, @NotNull String value, boolean known, @Nullable String langKey) {
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(value, "value");
         super();
         this.label = label;
         this.value = value;
         this.known = known;
         this.langKey = langKey;
      }

      // $VF: synthetic method
      public Line(String var1, String var2, boolean var3, String var4, int var5, DefaultConstructorMarker var6) {
         if ((var5 & 8) != 0) {
            var4 = null;
         }

         this(var1, var2, var3, var4);
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final String getValue() {
         return this.value;
      }

      public final boolean getKnown() {
         return this.known;
      }

      @Nullable
      public final String getLangKey() {
         return this.langKey;
      }

      @NotNull
      @Override
      public String toString() {
         return this.label + ": " + this.value;
      }

      @NotNull
      public final Component component() {
         if (this.langKey != null) {
            String it = this.langKey;
            int $i$a$-let-AircraftStorePerformanceText$Line$component$1 = 0;
            Object[] var3 = new Object[]{this.value};
            MutableComponent var10000 = Component.translatable(it, var3);
            if (var10000 != null) {
               return (Component)var10000;
            }
         }

         MutableComponent var4 = Component.literal(this.toString());
         Intrinsics.checkNotNullExpressionValue(var4, "literal(...)");
         return (Component)var4;
      }

      @NotNull
      public final String component1() {
         return this.label;
      }

      @NotNull
      public final String component2() {
         return this.value;
      }

      public final boolean component3() {
         return this.known;
      }

      @Nullable
      public final String component4() {
         return this.langKey;
      }

      @NotNull
      public final AircraftStorePerformanceText.Line copy(@NotNull String label, @NotNull String value, boolean known, @Nullable String langKey) {
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(value, "value");
         return new AircraftStorePerformanceText.Line(label, value, known, langKey);
      }

      // $VF: synthetic method
      public static AircraftStorePerformanceText.Line copy$default(
         AircraftStorePerformanceText.Line var0, String var1, String var2, boolean var3, String var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.label;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.value;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.known;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.langKey;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @Override
      public int hashCode() {
         int result = this.label.hashCode();
         result = result * 31 + this.value.hashCode();
         result = result * 31 + Boolean.hashCode(this.known);
         return result * 31 + (this.langKey == null ? 0 : this.langKey.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStorePerformanceText.Line var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.label, var2.label)) {
            return false;
         } else if (!Intrinsics.areEqual(this.value, var2.value)) {
            return false;
         } else {
            return this.known != var2.known ? false : Intrinsics.areEqual(this.langKey, var2.langKey);
         }
      }
   }
}
