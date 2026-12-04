package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum DisplayPageKind {
   PFD(false, false, false, null, false, false, 63, null),
   RADAR(true, false, false, null, false, false, 62, null),
   RADAR_PPI(true, false, false, null, false, true, 30, null),
   STORES(false, false, true, null, false, false, 59, null),
   RWR(false, true, false, null, false, false, 61, null),
   EW(false, true, false, null, false, false, 61, null),
   ENG(false, false, false, null, false, false, 63, null),
   HSI(false, true, false, null, false, false, 61, null),
   HELI_PFD(false, false, false, null, false, false, 63, null),
   ROTOR(false, false, false, null, false, false, 63, null),
   SENSOR(false, false, false, null, true, false, 47, null),
   EADI(false, false, false, AirlinerDisplayPainter.Page.EADI, false, false, 55, null),
   EHSI(false, false, false, AirlinerDisplayPainter.Page.EHSI, false, false, 55, null),
   EICAS_UPPER(false, false, false, AirlinerDisplayPainter.Page.EICAS_UPPER, false, false, 55, null),
   EICAS_LOWER(false, false, false, AirlinerDisplayPainter.Page.EICAS_LOWER, false, false, 55, null);

   @NotNull
   public static final DisplayPageKind.Companion Companion = new DisplayPageKind.Companion(null);
   private final boolean usesRadar;
   private final boolean usesRwr;
   private final boolean usesStores;
   @Nullable
   private final AirlinerDisplayPainter.Page airliner;
   private final boolean sensor;
   private final boolean full360Radar;
   @NotNull
   private static final Map<String, DisplayPageKind> BY_NAME;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private DisplayPageKind(boolean usesRadar, boolean usesRwr, boolean usesStores, AirlinerDisplayPainter.Page airliner, boolean sensor, boolean full360Radar) {
      this.usesRadar = usesRadar;
      this.usesRwr = usesRwr;
      this.usesStores = usesStores;
      this.airliner = airliner;
      this.sensor = sensor;
      this.full360Radar = full360Radar;
   }

   // $VF: synthetic method
   DisplayPageKind(
      boolean var3, boolean var4, boolean var5, AirlinerDisplayPainter.Page var6, boolean var7, boolean var8, int var9, DefaultConstructorMarker var10
   ) {
      if ((var9 & 1) != 0) {
         var3 = false;
      }

      if ((var9 & 2) != 0) {
         var4 = false;
      }

      if ((var9 & 4) != 0) {
         var5 = false;
      }

      if ((var9 & 8) != 0) {
         var6 = null;
      }

      if ((var9 & 16) != 0) {
         var7 = false;
      }

      if ((var9 & 32) != 0) {
         var8 = false;
      }

      this(var3, var4, var5, var6, var7, var8);
   }

   public final boolean getUsesRadar() {
      return this.usesRadar;
   }

   public final boolean getUsesRwr() {
      return this.usesRwr;
   }

   public final boolean getUsesStores() {
      return this.usesStores;
   }

   @Nullable
   public final AirlinerDisplayPainter.Page getAirliner() {
      return this.airliner;
   }

   public final boolean getSensor() {
      return this.sensor;
   }

   public final boolean getFull360Radar() {
      return this.full360Radar;
   }

   @NotNull
   public static EnumEntries<DisplayPageKind> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final DisplayPageKind[] $values() {
      return new DisplayPageKind[]{PFD, RADAR, RADAR_PPI, STORES, RWR, EW, ENG, HSI, HELI_PFD, ROTOR, SENSOR, EADI, EHSI, EICAS_UPPER, EICAS_LOWER};
   }

   @JvmStatic
   @NotNull
   public static final DisplayPageKind of(@Nullable String raw) {
      return Companion.of(raw);
   }

   @JvmStatic
   @Nullable
   public static final DisplayPageKind parseOrNull(@Nullable String raw) {
      return Companion.parseOrNull(raw);
   }

   static {
      Iterable $this$associateBy$iv = (Iterable)getEntries();
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         DisplayPageKind it = (DisplayPageKind)element$iv$iv;
         int $i$a$_associateBy_DisplayPageKind$Companion$BY_NAME$1 = 0;
         destination$iv$iv.put(it.name(), element$iv$iv);
      }

      BY_NAME = destination$iv$iv;
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final DisplayPageKind of(@Nullable String raw) {
         if (raw != null) {
            String var10000 = StringsKt.trim(raw).toString();
            if (var10000 != null) {
               var10000 = var10000.toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
               if (var10000 != null) {
                  String var2 = var10000;
                  Map var3 = DisplayPageKind.BY_NAME;
                  int $i$a$_let_DisplayPageKind$Companion$of$1 = 0;
                  DisplayPageKind var7 = (DisplayPageKind)var3.get(var2);
                  if (var7 != null) {
                     return var7;
                  }
               }
            }
         }

         return DisplayPageKind.PFD;
      }

      @JvmStatic
      @Nullable
      public final DisplayPageKind parseOrNull(@Nullable String raw) {
         if (raw != null) {
            String var10000 = StringsKt.trim(raw).toString();
            if (var10000 != null) {
               var10000 = var10000.toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
               if (var10000 != null) {
                  String var2 = var10000;
                  Map var3 = DisplayPageKind.BY_NAME;
                  int $i$a$_let_DisplayPageKind$Companion$parseOrNull$1 = 0;
                  return (DisplayPageKind)var3.get(var2);
               }
            }
         }

         return null;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
