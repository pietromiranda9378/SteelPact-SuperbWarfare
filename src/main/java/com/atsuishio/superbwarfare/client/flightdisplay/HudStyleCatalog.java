package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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

public final class HudStyleCatalog {
   @NotNull
   public static final HudStyleCatalog INSTANCE = new HudStyleCatalog();

   private HudStyleCatalog() {
   }

   @JvmStatic
   public static final boolean isGunsight(@Nullable String style) {
      return HudStyleCatalog.GunsightStyle.Companion.find(style) != null;
   }

   @JvmStatic
   public static final boolean isCockpitHud(@Nullable String style) {
      return HudStyleCatalog.CockpitHudStyle.Companion.find(style) != null;
   }

   @JvmStatic
   public static final boolean isKnownStyle(@Nullable String style) {
      if (style != null) {
         String var10000 = StringsKt.trim(style).toString();
         if (var10000 != null) {
            var10000 = var10000.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
            if (var10000 != null) {
               String norm = var10000;
               return Intrinsics.areEqual(norm, "HUD")
                  || HudStyleCatalog.GunsightStyle.Companion.find(norm) != null
                  || HudStyleCatalog.CockpitHudStyle.Companion.find(norm) != null;
            }
         }
      }

      return false;
   }

   @JvmStatic
   public static final int defaultRgb(@Nullable String style) {
      HudStyleCatalog.GunsightStyle var10000 = HudStyleCatalog.GunsightStyle.Companion.find(style);
      if (var10000 != null) {
         HudStyleCatalog.GunsightStyle it = var10000;
         int $i$a$_let_HudStyleCatalog$defaultRgb$1 = 0;
         return it.getDefaultRgb();
      } else {
         HudStyleCatalog.CockpitHudStyle var5 = HudStyleCatalog.CockpitHudStyle.Companion.find(style);
         if (var5 != null) {
            HudStyleCatalog.CockpitHudStyle it = var5;
            int $i$a$_let_HudStyleCatalog$defaultRgb$2 = 0;
            return it.getDefaultRgb();
         } else {
            return 5046122;
         }
      }
   }

         public static enum CockpitHudStyle {
      HUD_US_EARLY(5046122, "AN/AVQ-7 / AVG-12 / KM 808", "USA/NATO 1970s (A-7D/F-14A/F-111F/Alpha Jet)", false, 8, null),
      HUD_US_LEGACY(4063074, "USAF Kaiser / Marconi WAR", "USA 1975-2000 (F-15A-E/F-16A-C/A-10A-C)", false, 8, null),
      HUD_US_NAVY(4128614, "USN AN/AVQ-28 / Sparrowhawk", "US Navy 1980-2020 (F/A-18A-E/EA-18G/F-14C-D)", false, 8, null),
      HUD_US_5THGEN(4652922, "BAE Wide Holographic / LiteHUD", "USA 2005+ (F-22A/F-15EX)", false, 8, null),
      HUD_UK_EURO(4390760, "BAE / Smiths Euro HUD", "UK/Europe (Harrier GR.7/Tornado/Typhoon)", false, 8, null),
      HUD_FRENCH(5177208, "Thomson-CSF / Thales VTH", "France (Mirage F1/Super Etendard/Mirage 2000/Rafale)", false, 8, null),
      HUD_SWEDISH(4783980, "Saab EP-12 / EP-17", "Sweden (JA37 Viggen/JAS 39 Gripen)", false, 8, null),
      HUD_RU_ILS31(3735410, "Soviet ILS-31 (ИЛС-31)", "USSR/Russia 1980s-90s (MiG-29/Su-24/27/30MKK/33/39/Yak-141)", false, 8, null),
      HUD_RU_IKSH(3997560, "Russian IKSh-1M / ShKS-57", "Russia 2005+ (MiG-29KUB/31BM/35/Su-30/34/35/57)", false, 8, null),
      HUD_CN_MODERN(4521838, "PLAAF Diffractive Wide HUD", "China (J-8/J-10A/J-11B/J-15D/J-16/J-20/FC-31)", false, 8, null),
      HUD_HELI_US(4520544, "IHADSS / ANVIS / M143", "USA/UK Helicopter (AH-1F-Z/AH-64D/Apache/RAH-66/MH-60/Wildcat)", true),
      HUD_HELI_RU(3866480, "Russian ILS-28M (ИЛС-28М)", "Russia Helicopter (Mi-28N)", true),
      HUD_HELI_EU(4651624, "TopOwl / Z-10K Rotorcraft HUD", "Europe/China Helicopter (Tiger HAC-UHT/Z-10K/Z-19W/Z-20F)", true);

      @NotNull
      public static final HudStyleCatalog.CockpitHudStyle.Companion Companion = new HudStyleCatalog.CockpitHudStyle.Companion(null);
      private final int defaultRgb;
      @NotNull
      private final String displayName;
      @NotNull
      private final String nationEra;
      private final boolean helicopter;
      @NotNull
      private static final Map<String, HudStyleCatalog.CockpitHudStyle> BY_NAME;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private CockpitHudStyle(int defaultRgb, String displayName, String nationEra, boolean helicopter) {
         this.defaultRgb = defaultRgb;
         this.displayName = displayName;
         this.nationEra = nationEra;
         this.helicopter = helicopter;
      }

      // $VF: synthetic method
      CockpitHudStyle(int var3, String var4, String var5, boolean var6, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 8) != 0) {
            var6 = false;
         }

         this(var3, var4, var5, var6);
      }

      public final int getDefaultRgb() {
         return this.defaultRgb;
      }

      @NotNull
      public final String getDisplayName() {
         return this.displayName;
      }

      @NotNull
      public final String getNationEra() {
         return this.nationEra;
      }

      public final boolean getHelicopter() {
         return this.helicopter;
      }

      @NotNull
      public static EnumEntries<HudStyleCatalog.CockpitHudStyle> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final HudStyleCatalog.CockpitHudStyle[] $values() {
         return new HudStyleCatalog.CockpitHudStyle[]{
            HUD_US_EARLY,
            HUD_US_LEGACY,
            HUD_US_NAVY,
            HUD_US_5THGEN,
            HUD_UK_EURO,
            HUD_FRENCH,
            HUD_SWEDISH,
            HUD_RU_ILS31,
            HUD_RU_IKSH,
            HUD_CN_MODERN,
            HUD_HELI_US,
            HUD_HELI_RU,
            HUD_HELI_EU
         };
      }

      static {
         Object[] $this$associateBy$iv = values();
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity($this$associateBy$iv.length), 16);
         Object $this$associateByTo$iv$iv = $this$associateBy$iv;
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;
         int var6 = 0;

         for (int var7 = $this$associateBy$iv.length; var6 < var7; var6++) {
            Object element$iv$iv = ((Object[])$this$associateByTo$iv$iv)[var6];
            int $i$a$_associateBy_HudStyleCatalog$CockpitHudStyle$Companion$BY_NAME$1 = 0;
            destination$iv$iv.put(((HudStyleCatalog.CockpitHudStyle)element$iv$iv).name(), element$iv$iv);
         }

         BY_NAME = destination$iv$iv;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final HudStyleCatalog.CockpitHudStyle find(@Nullable String style) {
            if (style != null) {
               String var10000 = StringsKt.trim(style).toString();
               if (var10000 != null) {
                  var10000 = var10000.toUpperCase(Locale.ROOT);
                  Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
                  if (var10000 != null) {
                     String var2 = var10000;
                     Map var3 = HudStyleCatalog.CockpitHudStyle.BY_NAME;
                     int $i$a$_let_HudStyleCatalog$CockpitHudStyle$Companion$find$1 = 0;
                     return (HudStyleCatalog.CockpitHudStyle)var3.get(var2);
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

         public static enum GunsightStyle {
      REFLECTOR(false, 16751164, "Generic Reflector", "Legacy"),
      REVI(false, 16042072, "Revi Reflector", "Germany WWII"),
      GYRO(true, 16751164, "Generic Gyro Sight", "Legacy"),
      REVI_C12(false, 16042072, "Revi C/12C", "Germany WWII (Ju 87)"),
      REVI_16B(false, 16042072, "Revi 16B", "Germany WWII (Ho 229)"),
      REVI_3B(false, 16755266, "Reflexsikte 3B", "Sweden WWII (J21A)"),
      SIKTE_4R(true, 16755266, "Reflexsikte 4R / Mk 7A", "Sweden 1950s (J29)"),
      SIKTE_S6(true, 16754752, "Saab Sikte S-6 / S-6B", "Sweden 1960s (J32/J35)"),
      US_MK8(false, 16751164, "USN Mk 8 Mod 6", "USA WWII (F8F-1)"),
      US_K14(true, 16751164, "Sperry K-14B / Mk 18", "USA WWII/Korea (P-51/F2H/F9F/Sabre)"),
      US_A4(true, 16750136, "A-4 / AN/APG-30 Radar Gyro", "USA 1950s (F-84F/F-86D/F-100/F3H/F-8)"),
      US_MG10(false, 16751164, "Hughes MG-10 Interceptor", "USA 1950s (F-102A)"),
      US_ASG14(true, 16747560, "AN/ASG-14 / ASG-22 / ASG-26 LCOS", "USA 1960s (F-104G/F-4B-E)"),
      US_NORSIGHT(true, 16749620, "Northrop Norsight Optical", "USA 1960s (F-5A)"),
      UK_MK2_GGS(true, 16750136, "RAF GGS Mk IIC", "UK WWII (Spitfire Griffon)"),
      UK_FERRANTI(true, 16750136, "Ferranti Mk 4E / Mk 8", "UK 1950s (Meteor F.8)"),
      FR_TYPE83(false, 16756800, "CSF / SFOM Type 83", "France/NATO 1950s (Ouragan/Vautour/G.91)"),
      FR_T100(true, 16756800, "Beauduin T-100 / CSF 95", "France 1950s (Super Mystere)"),
      FR_CSF97(true, 16756284, "CSF Type 97 Mirage LCOS", "France 1960s (Mirage IIIE/5)"),
      FR_CSF97_FIXED(false, 16756284, "CSF Type 97 Nav/Bomb", "France 1960s (Mirage IVA)"),
      RU_PBP1(false, 16748075, "PBP-1A / PBP-1B", "USSR WWII/Early Jet (Yak-9U/Il-10/Yak-15/MiG-9/Su-9)"),
      RU_PKI(false, 16748075, "PKI / K-10T Collimator", "USSR (Yak-3/MiG-25PD/Su-15TM)"),
      RU_ASP3N(true, 16748075, "ASP-3N / ASP-4N Gyro", "USSR/China 1950s (MiG-15/J-2/J-5)"),
      RU_ASP5N(true, 16748590, "ASP-5N / SH-1J / SM-3A", "USSR/China 1950s-60s (MiG-19/Q-5/J-7)"),
      RU_ASP_PFD21(true, 16758840, "ASP-PFD-21 Computing", "USSR 1960s-70s (MiG-21bis/Yak-38M)"),
      RU_ASP17(true, 16765002, "ASP-17ML / ASP-17BTs-8", "USSR 1970s-80s (MiG-23/27/Su-17/22/25)"),
      HELI_M73(false, 16565314, "US M73 / XM60 Reflex", "USA Helicopter (AH-1G/AH-6C)"),
      HELI_PKV(false, 16565314, "Soviet PKV Collimator", "USSR/PL Helicopter (Mi-4/Mi-8/Mi-17/Mi-24A-D/Mi-2)"),
      HELI_ASP17V(true, 16765002, "Soviet ASP-17V / VG-1", "USSR/Russia Helicopter (Mi-24P/Mi-35/Ka-29)"),
      HELI_Z9(false, 16761920, "Chinese Z-9W / Z-11WA Optical", "China Helicopter (Z-9)");

      @NotNull
      public static final HudStyleCatalog.GunsightStyle.Companion Companion = new HudStyleCatalog.GunsightStyle.Companion(null);
      private final boolean gyro;
      private final int defaultRgb;
      @NotNull
      private final String displayName;
      @NotNull
      private final String nationEra;
      @NotNull
      private static final Map<String, HudStyleCatalog.GunsightStyle> BY_NAME;
      @NotNull
      private static final List<HudStyleCatalog.GunsightStyle> SPECIFIC;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private GunsightStyle(boolean gyro, int defaultRgb, String displayName, String nationEra) {
         this.gyro = gyro;
         this.defaultRgb = defaultRgb;
         this.displayName = displayName;
         this.nationEra = nationEra;
      }

      public final boolean getGyro() {
         return this.gyro;
      }

      public final int getDefaultRgb() {
         return this.defaultRgb;
      }

      @NotNull
      public final String getDisplayName() {
         return this.displayName;
      }

      @NotNull
      public final String getNationEra() {
         return this.nationEra;
      }

      @NotNull
      public static EnumEntries<HudStyleCatalog.GunsightStyle> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final HudStyleCatalog.GunsightStyle[] $values() {
         return new HudStyleCatalog.GunsightStyle[]{
            REFLECTOR,
            REVI,
            GYRO,
            REVI_C12,
            REVI_16B,
            REVI_3B,
            SIKTE_4R,
            SIKTE_S6,
            US_MK8,
            US_K14,
            US_A4,
            US_MG10,
            US_ASG14,
            US_NORSIGHT,
            UK_MK2_GGS,
            UK_FERRANTI,
            FR_TYPE83,
            FR_T100,
            FR_CSF97,
            FR_CSF97_FIXED,
            RU_PBP1,
            RU_PKI,
            RU_ASP3N,
            RU_ASP5N,
            RU_ASP_PFD21,
            RU_ASP17,
            HELI_M73,
            HELI_PKV,
            HELI_ASP17V,
            HELI_Z9
         };
      }

      static {
         Object[] $this$associateBy$iv = values();
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity($this$associateBy$iv.length), 16);
         Collection destination$iv$iv = $this$associateBy$iv;
         Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;
         int var6 = 0;

         for (int element$iv$iv = $this$associateBy$iv.length; var6 < element$iv$iv; var6++) {
            Object element$iv$ivx = ((Object[])destination$iv$iv)[var6];
            int $i$a$_associateBy_HudStyleCatalog$GunsightStyle$Companion$BY_NAME$1 = 0;
            destination$iv$ivx.put(((HudStyleCatalog.GunsightStyle)element$iv$ivx).name(), element$iv$ivx);
         }

         BY_NAME = destination$iv$ivx;
         $this$associateBy$iv = values();
         $i$f$associateBy = 0;
         Object var14 = $this$associateBy$iv;
         destination$iv$iv = new ArrayList();
         int $i$f$filterNotTo = 0;
         $i$f$associateByTo = 0;

         for (int var18 = $this$associateBy$iv.length; $i$f$associateByTo < var18; $i$f$associateByTo++) {
            Object element$iv$iv = ((Object[])var14)[$i$f$associateByTo];
            int $i$a$_filterNot_HudStyleCatalog$GunsightStyle$Companion$SPECIFIC$1 = 0;
            if (element$iv$iv != REFLECTOR && element$iv$iv != REVI && element$iv$iv != GYRO) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         SPECIFIC = (List<HudStyleCatalog.GunsightStyle>)destination$iv$iv;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final HudStyleCatalog.GunsightStyle find(@Nullable String style) {
            if (style != null) {
               String var10000 = StringsKt.trim(style).toString();
               if (var10000 != null) {
                  var10000 = var10000.toUpperCase(Locale.ROOT);
                  Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
                  if (var10000 != null) {
                     String var2 = var10000;
                     Map var3 = HudStyleCatalog.GunsightStyle.BY_NAME;
                     int $i$a$_let_HudStyleCatalog$GunsightStyle$Companion$find$1 = 0;
                     return (HudStyleCatalog.GunsightStyle)var3.get(var2);
                  }
               }
            }

            return null;
         }

         @NotNull
         public final List<HudStyleCatalog.GunsightStyle> getSPECIFIC() {
            return HudStyleCatalog.GunsightStyle.SPECIFIC;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
