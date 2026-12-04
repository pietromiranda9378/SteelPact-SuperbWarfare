package com.atsuishio.superbwarfare.client.overlay;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftCountermeasureHud {
   @NotNull
   public static final AircraftCountermeasureHud INSTANCE = new AircraftCountermeasureHud();
   @NotNull
   public static final String RADAR_LOCK = "RADAR LOCK";
   @NotNull
   public static final String INCOMING = "INCOMING";
   public static final long CYCLE_MILLIS = 700L;
   public static final long FLASH_MILLIS = 500L;

   private AircraftCountermeasureHud() {
   }

   @NotNull
   public final List<AircraftCountermeasureHud.Row> rows(
      boolean flares,
      boolean chaff,
      int flareStock,
      int chaffStock,
      boolean unlimited,
      int flareCooldown,
      int chaffCooldown,
      boolean chaffActive,
      @NotNull String flareKey,
      @NotNull String chaffKey,
      boolean respondFlare,
      boolean respondChaff,
      int flareNeeded,
      int chaffNeeded
   ) {
      Intrinsics.checkNotNullParameter(flareKey, "flareKey");
      Intrinsics.checkNotNullParameter(chaffKey, "chaffKey");
      List var15 = CollectionsKt.createListBuilder();
      int $i$a$_buildList_AircraftCountermeasureHud$rows$1 = 0;
      if (flares) {
         var15.add(rows$lambda$2$row(unlimited, "FLARES", flareStock, flareNeeded, flareCooldown, false, flareKey, respondFlare));
      }

      if (chaff) {
         var15.add(rows$lambda$2$row(unlimited, "CHAFF", chaffStock, chaffNeeded, chaffCooldown, chaffActive, chaffKey, respondChaff));
      }

      return CollectionsKt.build(var15);
   }

   // $VF: synthetic method
   public static List rows$default(
      AircraftCountermeasureHud var0,
      boolean var1,
      boolean var2,
      int var3,
      int var4,
      boolean var5,
      int var6,
      int var7,
      boolean var8,
      String var9,
      String var10,
      boolean var11,
      boolean var12,
      int var13,
      int var14,
      int var15,
      Object var16
   ) {
      if ((var15 & 1024) != 0) {
         var11 = false;
      }

      if ((var15 & 2048) != 0) {
         var12 = false;
      }

      if ((var15 & 4096) != 0) {
         var13 = 2;
      }

      if ((var15 & 8192) != 0) {
         var14 = 1;
      }

      return var0.rows(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14);
   }

   public final boolean respondFlare(int flags) {
      return (flags & 6) != 0;
   }

   public final boolean respondChaff(int flags, int threat) {
      return (flags & 8) != 0 || threat >= 2;
   }

   public final boolean incoming(int flags, int threat) {
      return (flags & 1) != 0 || threat >= 2;
   }

   @Nullable
   public final String warning(boolean radarLock, boolean incoming, long elapsedMillis) {
      return radarLock && incoming
         ? (RangesKt.coerceAtLeast(elapsedMillis, 0L) / 700L % 2L == 0L ? "RADAR LOCK" : "INCOMING")
         : (incoming ? "INCOMING" : (radarLock ? "RADAR LOCK" : null));
   }

   public final boolean flashOn(long millis) {
      return Math.floorMod(millis, 500L) < 300L;
   }

   private static final AircraftCountermeasureHud.Row rows$lambda$2$row(
      boolean $unlimited, String label, int count, int needed, int ticks, boolean active, String key, boolean respond
   ) {
      String var10001 = $unlimited ? "∞" : String.valueOf(RangesKt.coerceAtLeast(count, 0));
      Integer var8 = ticks;
      int it = var8.intValue();
      String var15 = var10001;
      int $i$a$_takeIf_AircraftCountermeasureHud$rows$1$row$1 = 0;
      boolean var17 = it > 0;
      String var10000 = label;
      var10001 = var15;
      String var10002 = key;
      Integer var10003 = var17 ? var8 : null;
      String var29;
      if ((var17 ? var8 : null) != null) {
         it = var10003.intValue();
         $i$a$_takeIf_AircraftCountermeasureHud$rows$1$row$1 = 0;
         Locale var11 = Locale.ROOT;
         String var12 = "%.1fs";
         Object[] var13 = new Object[]{it / 20.0};
         var10000 = String.format(var11, var12, Arrays.copyOf(var13, var13.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         String var26 = var10000;
         var10000 = label;
         var10001 = var15;
         var10002 = key;
         var29 = var26;
      } else {
         var29 = null;
      }

      String var19 = active ? "ACTIVE" : (!$unlimited && count < needed ? "LOAD " + needed : "READY");
      String var20 = var29;
      String var21 = var10002;
      String var22 = var10001;
      String var23 = var10000;
      return new AircraftCountermeasureHud.Row(var23, var22, var21, var20, var19, respond);
   }

      public static final class Row {
      @NotNull
      private final String label;
      @NotNull
      private final String ammo;
      @NotNull
      private final String keyLabel;
      @Nullable
      private final String cooldown;
      @NotNull
      private final String status;
      private final boolean respond;

      public Row(@NotNull String label, @NotNull String ammo, @NotNull String keyLabel, @Nullable String cooldown, @NotNull String status, boolean respond) {
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(ammo, "ammo");
         Intrinsics.checkNotNullParameter(keyLabel, "keyLabel");
         Intrinsics.checkNotNullParameter(status, "status");
         super();
         this.label = label;
         this.ammo = ammo;
         this.keyLabel = keyLabel;
         this.cooldown = cooldown;
         this.status = status;
         this.respond = respond;
      }

      // $VF: synthetic method
      public Row(String var1, String var2, String var3, String var4, String var5, boolean var6, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 32) != 0) {
            var6 = false;
         }

         this(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final String getAmmo() {
         return this.ammo;
      }

      @NotNull
      public final String getKeyLabel() {
         return this.keyLabel;
      }

      @Nullable
      public final String getCooldown() {
         return this.cooldown;
      }

      @NotNull
      public final String getStatus() {
         return this.status;
      }

      public final boolean getRespond() {
         return this.respond;
      }

      public final boolean getReady() {
         return Intrinsics.areEqual(this.status, "READY") && this.cooldown == null;
      }

      @NotNull
      public final String component1() {
         return this.label;
      }

      @NotNull
      public final String component2() {
         return this.ammo;
      }

      @NotNull
      public final String component3() {
         return this.keyLabel;
      }

      @Nullable
      public final String component4() {
         return this.cooldown;
      }

      @NotNull
      public final String component5() {
         return this.status;
      }

      public final boolean component6() {
         return this.respond;
      }

      @NotNull
      public final AircraftCountermeasureHud.Row copy(
         @NotNull String label, @NotNull String ammo, @NotNull String keyLabel, @Nullable String cooldown, @NotNull String status, boolean respond
      ) {
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(ammo, "ammo");
         Intrinsics.checkNotNullParameter(keyLabel, "keyLabel");
         Intrinsics.checkNotNullParameter(status, "status");
         return new AircraftCountermeasureHud.Row(label, ammo, keyLabel, cooldown, status, respond);
      }

      // $VF: synthetic method
      public static AircraftCountermeasureHud.Row copy$default(
         AircraftCountermeasureHud.Row var0, String var1, String var2, String var3, String var4, String var5, boolean var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.label;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.ammo;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.keyLabel;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.cooldown;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.status;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.respond;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Row(label="
            + this.label
            + ", ammo="
            + this.ammo
            + ", keyLabel="
            + this.keyLabel
            + ", cooldown="
            + this.cooldown
            + ", status="
            + this.status
            + ", respond="
            + this.respond
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.label.hashCode();
         result = result * 31 + this.ammo.hashCode();
         result = result * 31 + this.keyLabel.hashCode();
         result = result * 31 + (this.cooldown == null ? 0 : this.cooldown.hashCode());
         result = result * 31 + this.status.hashCode();
         return result * 31 + Boolean.hashCode(this.respond);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftCountermeasureHud.Row var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.label, var2.label)) {
            return false;
         } else if (!Intrinsics.areEqual(this.ammo, var2.ammo)) {
            return false;
         } else if (!Intrinsics.areEqual(this.keyLabel, var2.keyLabel)) {
            return false;
         } else if (!Intrinsics.areEqual(this.cooldown, var2.cooldown)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.status, var2.status) ? false : this.respond == var2.respond;
         }
      }
   }
}
