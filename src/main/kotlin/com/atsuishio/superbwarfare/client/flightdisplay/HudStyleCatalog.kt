package com.atsuishio.superbwarfare.client.flightdisplay

import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Locale
import kotlin.enums.EnumEntries

public object HudStyleCatalog {
   @JvmStatic
   public fun isGunsight(style: String?): Boolean {
      return HudStyleCatalog.GunsightStyle.Companion.find(style) != null
   }

   @JvmStatic
   public fun isCockpitHud(style: String?): Boolean {
      return HudStyleCatalog.CockpitHudStyle.Companion.find(style) != null
   }

   @JvmStatic
   public fun isKnownStyle(style: String?): Boolean {
      if (style != null) {
         var var10000: java.lang.String = StringsKt.trim(style).toString()
         if (var10000 != null) {
            var10000 = var10000.toUpperCase(Locale.ROOT)
            if (var10000 != null) {
               return var10000 == "HUD"
                  || HudStyleCatalog.GunsightStyle.Companion.find(var10000) != null
                  || HudStyleCatalog.CockpitHudStyle.Companion.find(var10000) != null
            }
         }
      }

      return false
   }

   @JvmStatic
   public fun defaultRgb(style: String?): Int {
      val var10000: HudStyleCatalog.GunsightStyle = HudStyleCatalog.GunsightStyle.Companion.find(style)
      label11:
      if (var10000 != null) {
         return var10000.getDefaultRgb()
      } else {
         val var5: HudStyleCatalog.CockpitHudStyle = HudStyleCatalog.CockpitHudStyle.Companion.find(style)
         return if (var5 != null) var5.getDefaultRgb() else 5046122
      }
   }

      public enum class CockpitHudStyle(defaultRgb: Int, displayName: String, nationEra: String, helicopter: Boolean = false) {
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
      HUD_HELI_EU(4651624, "TopOwl / Z-10K Rotorcraft HUD", "Europe/China Helicopter (Tiger HAC-UHT/Z-10K/Z-19W/Z-20F)", true)
      public final val defaultRgb: Int
      public final val displayName: String
      public final val nationEra: String
      public final val helicopter: Boolean
      @JvmStatic
      public HudStyleCatalog.CockpitHudStyle.Companion Companion = HudStyleCatalog.CockpitHudStyle.Companion(null);
      @JvmStatic
      private java.util.Map<java.lang.String, HudStyleCatalog.CockpitHudStyle> BY_NAME

      init {
         this.defaultRgb = defaultRgb
         this.displayName = displayName
         this.nationEra = nationEra
         this.helicopter = helicopter
      }

      @JvmStatic
      fun getEntries(): EnumEntries<HudStyleCatalog.CockpitHudStyle> {
         return $ENTRIES
      }

      @JvmStatic
      fun {
         val `$this$associateBy$iv`: Array<Any> = values()
         val `destination$iv$iv`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(`$this$associateBy$iv`.length), 16))

         for (Object element$iv$iv : $this$associateBy$iv) {
            `destination$iv$iv`.put(((HudStyleCatalog.CockpitHudStyle)`element$iv$iv`).name(), `element$iv$iv`)
         }

         BY_NAME = `destination$iv$iv`
      }

            public companion object {
         private final val BY_NAME: Map<String, com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.CockpitHudStyle>

         public fun find(style: String?): com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.CockpitHudStyle? {
            if (style != null) {
               var var10000: java.lang.String = StringsKt.trim(style).toString()
               if (var10000 != null) {
                  var10000 = var10000.toUpperCase(Locale.ROOT)
                  if (var10000 != null) {
                     return HudStyleCatalog.CockpitHudStyle.access$getBY_NAME$cp().get(var10000) as HudStyleCatalog.CockpitHudStyle
                  }
               }
            }

            return null
         }
      }
   }

      public enum class GunsightStyle(gyro: Boolean, defaultRgb: Int, displayName: String, nationEra: String) {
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
      HELI_Z9(false, 16761920, "Chinese Z-9W / Z-11WA Optical", "China Helicopter (Z-9)")
      public final val gyro: Boolean
      public final val defaultRgb: Int
      public final val displayName: String
      public final val nationEra: String
      @JvmStatic
      public HudStyleCatalog.GunsightStyle.Companion Companion = HudStyleCatalog.GunsightStyle.Companion(null);
      @JvmStatic
      private java.util.Map<java.lang.String, HudStyleCatalog.GunsightStyle> BY_NAME
      @JvmStatic
      private java.util.List<HudStyleCatalog.GunsightStyle> SPECIFIC

      init {
         this.gyro = gyro
         this.defaultRgb = defaultRgb
         this.displayName = displayName
         this.nationEra = nationEra
      }

      @JvmStatic
      fun getEntries(): EnumEntries<HudStyleCatalog.GunsightStyle> {
         return $ENTRIES
      }

      @JvmStatic
      fun {
         var `$this$filterNot$iv`: Array<Any> = values()
         val `$i$f$filterNotTo`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(`$this$filterNot$iv`.length), 16))

         for (Object element$iv$iv : $this$associateBy$iv) {
            `$i$f$filterNotTo`.put(((HudStyleCatalog.GunsightStyle)it).name(), it)
         }

         BY_NAME = `$i$f$filterNotTo`
         `$this$filterNot$iv` = values()
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$associateBy$iv) {
            if (var19 != REFLECTOR && var19 != REVI && var19 != GYRO) {
               `destination$iv$ivx`.add(var19)
            }
         }

         SPECIFIC = `destination$iv$ivx` as MutableList<HudStyleCatalog.GunsightStyle>
      }

            public companion object {
         private final val BY_NAME: Map<String, com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.GunsightStyle>
         public final val SPECIFIC: List<com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.GunsightStyle>

         public fun find(style: String?): com.atsuishio.superbwarfare.client.flightdisplay.HudStyleCatalog.GunsightStyle? {
            if (style != null) {
               var var10000: java.lang.String = StringsKt.trim(style).toString()
               if (var10000 != null) {
                  var10000 = var10000.toUpperCase(Locale.ROOT)
                  if (var10000 != null) {
                     return HudStyleCatalog.GunsightStyle.access$getBY_NAME$cp().get(var10000) as HudStyleCatalog.GunsightStyle
                  }
               }
            }

            return null
         }
      }
   }
}
