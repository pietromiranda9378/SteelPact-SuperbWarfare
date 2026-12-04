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

public enum DisplayTheme {
   US_LEGACY(false, false, false, false, false, false, false, 0, "CRM", "SMS", "ALR-56", null, null, null, 14590, null),
   US_NAVY(false, false, false, false, false, false, false, 0, "RDR", "SMS", "ALR-67", null, null, null, 14590, null),
   US_5THGEN(false, false, false, false, false, false, false, 0, "AESA", "SMS", "ALR-94", null, null, null, 14590, null),
   US_A10(false, false, false, false, false, false, false, 0, "TAD", "DSMS", "ALR-69", null, null, null, 14590, null),
   EU_EURO(false, false, false, false, false, false, false, 0, "CAPTOR", "SMS", "DASS", null, null, null, 14590, null),
   FR_THALES(true, false, true, false, false, false, false, 0, "VTB", "ARM", "SPECTRA", "KM/H", "M", "KM", 250, null),
   SE_SAAB(true, false, false, true, false, false, false, 0, "PS-46", "VAP", "BOW-21", "KM/H", "M", "KM", 246, null),
   RU_CRT_MONO(true, true, false, false, false, false, true, 0, "РЛС", "ВВ/ВЗ", "СПО-15", "КМ/Ч", "М", "КМ", 188, null),
   RU_SEI31(true, true, false, false, false, false, true, 0, "РЛС", "ВВ/ВЗ", "СПО-15", "КМ/Ч", "М", "КМ", 188, null),
   RU_MFI_COLOR(true, true, false, false, false, false, true, 0, "РЛС", "ВВ/ВЗ", "Л-150", "КМ/Ч", "М", "КМ", 188, null),
   CN_PLAAF(true, false, false, false, true, false, false, 0, "PLAAF", "SMS", "KJ-8602", "KM/H", "M", "KM", 238, null),
   HELI_US(false, false, false, false, false, true, false, 0, "FCR", "WPN", "ASE", null, null, null, 14558, null),
   HELI_RU(true, true, false, false, false, true, true, 0, "АРБАЛЕТ", "ВООР", "СПО-15", "КМ/Ч", "М", "КМ", 156, null),
   HELI_EU(false, false, false, false, false, true, false, 0, "RDR", "WPN", "EW", null, null, null, 14558, null),
   AIRLINER_2ENG(false, false, false, false, false, false, false, 2, "WXR", "CFG", "TCAS", null, null, null, 14462, null),
   AIRLINER_3ENG(false, false, false, false, false, false, false, 3, "WXR", "CFG", "TCAS", null, null, null, 14462, null),
   BOMBER_4ENG(false, false, false, false, false, false, false, 4, "APQ", "SMS", "ALQ-161", null, null, null, 14462, null);

   @NotNull
   public static final DisplayTheme.Companion Companion = new DisplayTheme.Companion(null);
   private final boolean metric;
   private final boolean cyrillic;
   private final boolean french;
   private final boolean swedish;
   private final boolean chinese;
   private final boolean helicopter;
   private final boolean spo15;
   private final int engineCount;
   @NotNull
   private final String radarHeader;
   @NotNull
   private final String storesHeader;
   @NotNull
   private final String ewHeader;
   @NotNull
   private final String speedUnit;
   @NotNull
   private final String altUnit;
   @NotNull
   private final String rangeUnit;
   @NotNull
   private static final Map<String, DisplayTheme> BY_NAME;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

   private DisplayTheme(
      boolean metric,
      boolean cyrillic,
      boolean french,
      boolean swedish,
      boolean chinese,
      boolean helicopter,
      boolean spo15,
      int engineCount,
      String radarHeader,
      String storesHeader,
      String ewHeader,
      String speedUnit,
      String altUnit,
      String rangeUnit
   ) {
      this.metric = metric;
      this.cyrillic = cyrillic;
      this.french = french;
      this.swedish = swedish;
      this.chinese = chinese;
      this.helicopter = helicopter;
      this.spo15 = spo15;
      this.engineCount = engineCount;
      this.radarHeader = radarHeader;
      this.storesHeader = storesHeader;
      this.ewHeader = ewHeader;
      this.speedUnit = speedUnit;
      this.altUnit = altUnit;
      this.rangeUnit = rangeUnit;
   }

   // $VF: synthetic method
   DisplayTheme(
      boolean var3,
      boolean var4,
      boolean var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9,
      int var10,
      String var11,
      String var12,
      String var13,
      String var14,
      String var15,
      String var16,
      int var17,
      DefaultConstructorMarker var18
   ) {
      if ((var17 & 2) != 0) {
         var4 = false;
      }

      if ((var17 & 4) != 0) {
         var5 = false;
      }

      if ((var17 & 8) != 0) {
         var6 = false;
      }

      if ((var17 & 16) != 0) {
         var7 = false;
      }

      if ((var17 & 32) != 0) {
         var8 = false;
      }

      if ((var17 & 64) != 0) {
         var9 = false;
      }

      if ((var17 & 128) != 0) {
         var10 = 2;
      }

      if ((var17 & 256) != 0) {
         var11 = "CRM";
      }

      if ((var17 & 512) != 0) {
         var12 = "SMS";
      }

      if ((var17 & 1024) != 0) {
         var13 = "RWR";
      }

      if ((var17 & 2048) != 0) {
         var14 = "KT";
      }

      if ((var17 & 4096) != 0) {
         var15 = "FT";
      }

      if ((var17 & 8192) != 0) {
         var16 = "NM";
      }

      this(var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   public final boolean getMetric() {
      return this.metric;
   }

   public final boolean getCyrillic() {
      return this.cyrillic;
   }

   public final boolean getFrench() {
      return this.french;
   }

   public final boolean getSwedish() {
      return this.swedish;
   }

   public final boolean getChinese() {
      return this.chinese;
   }

   public final boolean getHelicopter() {
      return this.helicopter;
   }

   public final boolean getSpo15() {
      return this.spo15;
   }

   public final int getEngineCount() {
      return this.engineCount;
   }

   @NotNull
   public final String getRadarHeader() {
      return this.radarHeader;
   }

   @NotNull
   public final String getStoresHeader() {
      return this.storesHeader;
   }

   @NotNull
   public final String getEwHeader() {
      return this.ewHeader;
   }

   @NotNull
   public final String getSpeedUnit() {
      return this.speedUnit;
   }

   @NotNull
   public final String getAltUnit() {
      return this.altUnit;
   }

   @NotNull
   public final String getRangeUnit() {
      return this.rangeUnit;
   }

   public final double formatSpeed(double speedKmh) {
      return this.metric ? speedKmh : speedKmh / 1.852;
   }

   public final double formatAlt(double altBlocks) {
      return this.metric ? altBlocks * 10.0 : altBlocks * 32.8084;
   }

   public final double formatRadarAlt(double raltBlocks) {
      return this.metric ? raltBlocks : raltBlocks * 3.28084;
   }

   @NotNull
   public static EnumEntries<DisplayTheme> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final DisplayTheme[] $values() {
      return new DisplayTheme[]{
         US_LEGACY,
         US_NAVY,
         US_5THGEN,
         US_A10,
         EU_EURO,
         FR_THALES,
         SE_SAAB,
         RU_CRT_MONO,
         RU_SEI31,
         RU_MFI_COLOR,
         CN_PLAAF,
         HELI_US,
         HELI_RU,
         HELI_EU,
         AIRLINER_2ENG,
         AIRLINER_3ENG,
         BOMBER_4ENG
      };
   }

   @JvmStatic
   @Nullable
   public static final DisplayTheme parseOrNull(@Nullable String raw) {
      return Companion.parseOrNull(raw);
   }

   @JvmStatic
   @NotNull
   public static final DisplayTheme resolve(@Nullable String explicitTheme, @NotNull String vehicleId, boolean isHelicopter) {
      return Companion.resolve(explicitTheme, vehicleId, isHelicopter);
   }

   static {
      Iterable $this$associateBy$iv = (Iterable)getEntries();
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         DisplayTheme it = (DisplayTheme)element$iv$iv;
         int $i$a$_associateBy_DisplayTheme$Companion$BY_NAME$1 = 0;
         destination$iv$iv.put(it.name(), element$iv$iv);
      }

      BY_NAME = destination$iv$iv;
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final DisplayTheme parseOrNull(@Nullable String raw) {
         if (raw != null) {
            String var10000 = StringsKt.trim(raw).toString();
            if (var10000 != null) {
               var10000 = var10000.toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
               if (var10000 != null) {
                  String key = var10000;
                  DisplayTheme var3 = DisplayTheme.BY_NAME.get(key);
                  if (var3 != null) {
                     int $i$a$_let_DisplayTheme$Companion$parseOrNull$1 = 0;
                     return var3;
                  }

                  switch (key.hashCode()) {
                     case -2024844418:
                        if (key.equals("MD_11F")) {
                           return DisplayTheme.AIRLINER_3ENG;
                        }
                        break;
                     case -1843155202:
                        if (key.equals("SOVIET")) {
                           return DisplayTheme.RU_CRT_MONO;
                        }
                        break;
                     case -1836278292:
                        if (key.equals("SWEDEN")) {
                           return DisplayTheme.SE_SAAB;
                        }
                        break;
                     case -1090048133:
                        if (key.equals("SWEDISH")) {
                           return DisplayTheme.SE_SAAB;
                        }
                        break;
                     case 2155:
                        if (key.equals("CN")) {
                           return DisplayTheme.CN_PLAAF;
                        }
                        break;
                     case 2224:
                        if (key.equals("EU")) {
                           return DisplayTheme.EU_EURO;
                        }
                        break;
                     case 2252:
                        if (key.equals("FR")) {
                           return DisplayTheme.FR_THALES;
                        }
                        break;
                     case 2627:
                        if (key.equals("RU")) {
                           return DisplayTheme.RU_CRT_MONO;
                        }
                        break;
                     case 2642:
                        if (key.equals("SE")) {
                           return DisplayTheme.SE_SAAB;
                        }
                        break;
                     case 2710:
                        if (key.equals("UK")) {
                           return DisplayTheme.EU_EURO;
                        }
                        break;
                     case 2718:
                        if (key.equals("US")) {
                           return DisplayTheme.US_LEGACY;
                        }
                        break;
                     case 65011:
                        if (key.equals("B1B")) {
                           return DisplayTheme.BOMBER_4ENG;
                        }
                        break;
                     case 84336:
                        if (key.equals("USN")) {
                           return DisplayTheme.US_NAVY;
                        }
                        break;
                     case 1588139:
                        if (key.equals("3ENG")) {
                           return DisplayTheme.AIRLINER_3ENG;
                        }
                        break;
                     case 1617930:
                        if (key.equals("4ENG")) {
                           return DisplayTheme.BOMBER_4ENG;
                        }
                        break;
                     case 2059086:
                        if (key.equals("B_1B")) {
                           return DisplayTheme.BOMBER_4ENG;
                        }
                        break;
                     case 2139885:
                        if (key.equals("EURO")) {
                           return DisplayTheme.EU_EURO;
                        }
                        break;
                     case 2360823:
                        if (key.equals("MD11")) {
                           return DisplayTheme.AIRLINER_3ENG;
                        }
                        break;
                     case 2614083:
                        if (key.equals("USAF")) {
                           return DisplayTheme.US_LEGACY;
                        }
                        break;
                     case 2614653:
                        if (key.equals("USSR")) {
                           return DisplayTheme.RU_CRT_MONO;
                        }
                        break;
                     case 64093495:
                        if (key.equals("CHINA")) {
                           return DisplayTheme.CN_PLAAF;
                        }
                        break;
                     case 76210346:
                        if (key.equals("PLAAF")) {
                           return DisplayTheme.CN_PLAAF;
                        }
                        break;
                     case 101843956:
                        if (key.equals("AIRLINER")) {
                           return DisplayTheme.AIRLINER_2ENG;
                        }
                        break;
                     case 620613787:
                        if (key.equals("RU_MODERN")) {
                           return DisplayTheme.RU_MFI_COLOR;
                        }
                        break;
                     case 2081782811:
                        if (key.equals("FRANCE")) {
                           return DisplayTheme.FR_THALES;
                        }
                        break;
                     case 2081901978:
                        if (key.equals("FRENCH")) {
                           return DisplayTheme.FR_THALES;
                        }
                        break;
                     case 2089002567:
                        if (key.equals("RU_COLOR")) {
                           return DisplayTheme.RU_MFI_COLOR;
                        }
                  }

                  return null;
               }
            }
         }

         return null;
      }

      @JvmStatic
      @NotNull
      public final DisplayTheme resolve(@Nullable String explicitTheme, @NotNull String vehicleId, boolean isHelicopter) {
         Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
         DisplayTheme name = this.parseOrNull(explicitTheme);
         if (name != null) {
            int $i$a$_let_DisplayTheme$Companion$resolve$1 = 0;
            return name;
         } else {
            String var10000 = StringsKt.substringAfter$default(vehicleId, ':', null, 2, null).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
            String namex = var10000;
            if (StringsKt.contains$default(namex, "md_11", false, 2, null)) {
               return DisplayTheme.AIRLINER_3ENG;
            } else if (StringsKt.contains$default(namex, "757", false, 2, null)) {
               return DisplayTheme.AIRLINER_2ENG;
            } else if (!StringsKt.contains$default(namex, "b_1b", false, 2, null) && !StringsKt.contains$default(namex, "b_52", false, 2, null)) {
               boolean heli = isHelicopter || StringsKt.startsWith$default(namex, "heli_", false, 2, null);
               String bare = StringsKt.removePrefix(namex, "heli_");
               if (heli) {
                  return !StringsKt.startsWith$default(bare, "mi_", false, 2, null) && !StringsKt.startsWith$default(bare, "ka_", false, 2, null)
                     ? (
                        !StringsKt.startsWith$default(bare, "tiger", false, 2, null)
                              && !StringsKt.startsWith$default(bare, "aw", false, 2, null)
                              && !StringsKt.startsWith$default(bare, "wildcat", false, 2, null)
                              && !StringsKt.startsWith$default(bare, "lynx", false, 2, null)
                              && !StringsKt.startsWith$default(bare, "nh", false, 2, null)
                           ? (StringsKt.startsWith$default(bare, "z_", false, 2, null) ? DisplayTheme.CN_PLAAF : DisplayTheme.HELI_US)
                           : DisplayTheme.HELI_EU
                     )
                     : DisplayTheme.HELI_RU;
               } else {
                  return StringsKt.startsWith$default(bare, "su_30", false, 2, null)
                        || StringsKt.startsWith$default(bare, "su_34", false, 2, null)
                        || StringsKt.startsWith$default(bare, "su_35", false, 2, null)
                        || StringsKt.startsWith$default(bare, "su_57", false, 2, null)
                        || StringsKt.startsWith$default(bare, "mig_29kub", false, 2, null)
                        || StringsKt.startsWith$default(bare, "mig_35", false, 2, null)
                        || StringsKt.startsWith$default(bare, "mig_31bm", false, 2, null)
                     ? DisplayTheme.RU_MFI_COLOR
                     : (
                        StringsKt.startsWith$default(bare, "su_27", false, 2, null)
                              || StringsKt.startsWith$default(bare, "su_33", false, 2, null)
                              || StringsKt.startsWith$default(bare, "mig_29", false, 2, null)
                           ? DisplayTheme.RU_SEI31
                           : (
                              !StringsKt.startsWith$default(bare, "mig_", false, 2, null)
                                    && !StringsKt.startsWith$default(bare, "su_", false, 2, null)
                                    && !StringsKt.startsWith$default(bare, "yak_", false, 2, null)
                                    && !StringsKt.startsWith$default(bare, "tu_", false, 2, null)
                                    && !StringsKt.startsWith$default(bare, "il_", false, 2, null)
                                    && !StringsKt.startsWith$default(bare, "an_", false, 2, null)
                                 ? (
                                    StringsKt.startsWith$default(bare, "j_29", false, 2, null)
                                          || StringsKt.startsWith$default(bare, "j_32", false, 2, null)
                                          || StringsKt.startsWith$default(bare, "j_35", false, 2, null)
                                          || StringsKt.startsWith$default(bare, "ja_37", false, 2, null)
                                          || StringsKt.startsWith$default(bare, "jas_39", false, 2, null)
                                          || StringsKt.contains$default(bare, "gripen", false, 2, null)
                                          || StringsKt.contains$default(bare, "viggen", false, 2, null)
                                       ? DisplayTheme.SE_SAAB
                                       : (
                                          (!StringsKt.startsWith$default(bare, "j_", false, 2, null) || Intrinsics.areEqual(bare, "j_26"))
                                                && !StringsKt.startsWith$default(bare, "fc_", false, 2, null)
                                                && !StringsKt.startsWith$default(bare, "jf_", false, 2, null)
                                                && !StringsKt.startsWith$default(bare, "q_", false, 2, null)
                                                && !StringsKt.startsWith$default(bare, "h_", false, 2, null)
                                             ? (
                                                !StringsKt.contains$default(bare, "mirage", false, 2, null)
                                                      && !StringsKt.contains$default(bare, "rafale", false, 2, null)
                                                      && !StringsKt.contains$default(bare, "etendard", false, 2, null)
                                                      && !StringsKt.contains$default(bare, "ouragan", false, 2, null)
                                                      && !StringsKt.contains$default(bare, "vautour", false, 2, null)
                                                      && !StringsKt.contains$default(bare, "mystere", false, 2, null)
                                                   ? (
                                                      !StringsKt.contains$default(bare, "typhoon", false, 2, null)
                                                            && !StringsKt.contains$default(bare, "eurofighter", false, 2, null)
                                                            && !StringsKt.contains$default(bare, "tornado", false, 2, null)
                                                            && !StringsKt.contains$default(bare, "harrier", false, 2, null)
                                                         ? (
                                                            StringsKt.startsWith$default(bare, "a_10", false, 2, null)
                                                               ? DisplayTheme.US_A10
                                                               : (
                                                                  !StringsKt.startsWith$default(bare, "fa_18", false, 2, null)
                                                                        && !StringsKt.startsWith$default(bare, "ea_18", false, 2, null)
                                                                        && !StringsKt.startsWith$default(bare, "f_14", false, 2, null)
                                                                     ? (
                                                                        !StringsKt.startsWith$default(bare, "f_22", false, 2, null)
                                                                              && !StringsKt.startsWith$default(bare, "f_35", false, 2, null)
                                                                              && !StringsKt.startsWith$default(bare, "f_15ex", false, 2, null)
                                                                              && !StringsKt.startsWith$default(bare, "b_21", false, 2, null)
                                                                           ? DisplayTheme.US_LEGACY
                                                                           : DisplayTheme.US_5THGEN
                                                                     )
                                                                     : DisplayTheme.US_NAVY
                                                               )
                                                         )
                                                         : DisplayTheme.EU_EURO
                                                   )
                                                   : DisplayTheme.FR_THALES
                                             )
                                             : DisplayTheme.CN_PLAAF
                                       )
                                 )
                                 : DisplayTheme.RU_CRT_MONO
                           )
                     );
               }
            } else {
               return DisplayTheme.BOMBER_4ENG;
            }
         }
      }

      // $VF: synthetic method
      public static DisplayTheme resolve$default(DisplayTheme.Companion var0, String var1, String var2, boolean var3, int var4, Object var5) {
         if ((var4 & 4) != 0) {
            var3 = false;
         }

         return var0.resolve(var1, var2, var3);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
