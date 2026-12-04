package com.atsuishio.superbwarfare.client.flightdisplay

import java.util.LinkedHashMap
import java.util.Locale
import kotlin.enums.EnumEntries

internal enum class DisplayTheme(metric: Boolean,
   cyrillic: Boolean = false,
   french: Boolean = false,
   swedish: Boolean = false,
   chinese: Boolean = false,
   helicopter: Boolean = false,
   spo15: Boolean = false,
   engineCount: Int = 2,
   radarHeader: String = "CRM",
   storesHeader: String = "SMS",
   ewHeader: String = "RWR",
   speedUnit: String = "KT",
   altUnit: String = "FT",
   rangeUnit: String = "NM"
) {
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
   BOMBER_4ENG(false, false, false, false, false, false, false, 4, "APQ", "SMS", "ALQ-161", null, null, null, 14462, null)
   public final val metric: Boolean
   public final val cyrillic: Boolean
   public final val french: Boolean
   public final val swedish: Boolean
   public final val chinese: Boolean
   public final val helicopter: Boolean
   public final val spo15: Boolean
   public final val engineCount: Int
   public final val radarHeader: String
   public final val storesHeader: String
   public final val ewHeader: String
   public final val speedUnit: String
   public final val altUnit: String
   public final val rangeUnit: String
   @JvmStatic
   public DisplayTheme.Companion Companion = DisplayTheme.Companion(null);
   @JvmStatic
   private java.util.Map<String, DisplayTheme> BY_NAME

   init {
      this.metric = metric
      this.cyrillic = cyrillic
      this.french = french
      this.swedish = swedish
      this.chinese = chinese
      this.helicopter = helicopter
      this.spo15 = spo15
      this.engineCount = engineCount
      this.radarHeader = radarHeader
      this.storesHeader = storesHeader
      this.ewHeader = ewHeader
      this.speedUnit = speedUnit
      this.altUnit = altUnit
      this.rangeUnit = rangeUnit
   }

   public fun formatSpeed(speedKmh: Double): Double {
      return if (this.metric) speedKmh else speedKmh / 1.852
   }

   public fun formatAlt(altBlocks: Double): Double {
      return if (this.metric) altBlocks * 10.0 else altBlocks * 32.8084
   }

   public fun formatRadarAlt(raltBlocks: Double): Double {
      return if (this.metric) raltBlocks else raltBlocks * 3.28084
   }

   @JvmStatic
   fun getEntries(): EnumEntries<DisplayTheme> {
      return $ENTRIES
   }

   @JvmStatic
   fun {
      val `$this$associateBy$iv`: java.lang.Iterable = getEntries() as java.lang.Iterable
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(
         (MapsKt.mapCapacity(10)).coerceAtLeast(16)
      )

      for (Object element$iv$iv : $this$associateBy$iv) {
         `destination$iv$iv`.put((`element$iv$iv` as DisplayTheme).name(), `element$iv$iv`)
      }

      BY_NAME = `destination$iv$iv`
   }

      public companion object {
      private final val BY_NAME: Map<String, DisplayTheme>

      public fun parseOrNull(raw: String?): DisplayTheme? {
         if (raw != null) {
            var var10000: String = (raw).trim().toString()
            if (var10000 != null) {
               var10000 = var10000.toUpperCase(Locale.ROOT)
               if (var10000 != null) {
                  val var3: DisplayTheme = DisplayTheme.access$getBY_NAME$cp().get(var10000) as DisplayTheme
                  if (var3 != null) {
                     return var3
                  }

                  switch (var10000.hashCode()) {
                     case -2024844418:
                        if (var10000.equals("MD_11F")) {
                           return DisplayTheme.AIRLINER_3ENG
                        }
                        break
                     case -1843155202:
                        if (var10000.equals("SOVIET")) {
                           return DisplayTheme.RU_CRT_MONO
                        }
                        break
                     case -1836278292:
                        if (var10000.equals("SWEDEN")) {
                           return DisplayTheme.SE_SAAB
                        }
                        break
                     case -1090048133:
                        if (var10000.equals("SWEDISH")) {
                           return DisplayTheme.SE_SAAB
                        }
                        break
                     case 2155:
                        if (var10000.equals("CN")) {
                           return DisplayTheme.CN_PLAAF
                        }
                        break
                     case 2224:
                        if (var10000.equals("EU")) {
                           return DisplayTheme.EU_EURO
                        }
                        break
                     case 2252:
                        if (var10000.equals("FR")) {
                           return DisplayTheme.FR_THALES
                        }
                        break
                     case 2627:
                        if (var10000.equals("RU")) {
                           return DisplayTheme.RU_CRT_MONO
                        }
                        break
                     case 2642:
                        if (var10000.equals("SE")) {
                           return DisplayTheme.SE_SAAB
                        }
                        break
                     case 2710:
                        if (var10000.equals("UK")) {
                           return DisplayTheme.EU_EURO
                        }
                        break
                     case 2718:
                        if (var10000.equals("US")) {
                           return DisplayTheme.US_LEGACY
                        }
                        break
                     case 65011:
                        if (var10000.equals("B1B")) {
                           return DisplayTheme.BOMBER_4ENG
                        }
                        break
                     case 84336:
                        if (var10000.equals("USN")) {
                           return DisplayTheme.US_NAVY
                        }
                        break
                     case 1588139:
                        if (var10000.equals("3ENG")) {
                           return DisplayTheme.AIRLINER_3ENG
                        }
                        break
                     case 1617930:
                        if (var10000.equals("4ENG")) {
                           return DisplayTheme.BOMBER_4ENG
                        }
                        break
                     case 2059086:
                        if (var10000.equals("B_1B")) {
                           return DisplayTheme.BOMBER_4ENG
                        }
                        break
                     case 2139885:
                        if (var10000.equals("EURO")) {
                           return DisplayTheme.EU_EURO
                        }
                        break
                     case 2360823:
                        if (var10000.equals("MD11")) {
                           return DisplayTheme.AIRLINER_3ENG
                        }
                        break
                     case 2614083:
                        if (var10000.equals("USAF")) {
                           return DisplayTheme.US_LEGACY
                        }
                        break
                     case 2614653:
                        if (var10000.equals("USSR")) {
                           return DisplayTheme.RU_CRT_MONO
                        }
                        break
                     case 64093495:
                        if (var10000.equals("CHINA")) {
                           return DisplayTheme.CN_PLAAF
                        }
                        break
                     case 76210346:
                        if (var10000.equals("PLAAF")) {
                           return DisplayTheme.CN_PLAAF
                        }
                        break
                     case 101843956:
                        if (var10000.equals("AIRLINER")) {
                           return DisplayTheme.AIRLINER_2ENG
                        }
                        break
                     case 620613787:
                        if (var10000.equals("RU_MODERN")) {
                           return DisplayTheme.RU_MFI_COLOR
                        }
                        break
                     case 2081782811:
                        if (var10000.equals("FRANCE")) {
                           return DisplayTheme.FR_THALES
                        }
                        break
                     case 2081901978:
                        if (var10000.equals("FRENCH")) {
                           return DisplayTheme.FR_THALES
                        }
                        break
                     case 2089002567:
                        if (var10000.equals("RU_COLOR")) {
                           return DisplayTheme.RU_MFI_COLOR
                        }
                     default:
                  }

                  return null
               }
            }
         }

         return null
      }

      public fun resolve(explicitTheme: String?, vehicleId: String, isHelicopter: Boolean = false): DisplayTheme {
         val name: DisplayTheme = this.parseOrNull(explicitTheme)
         if (name != null) {
            return name
         } else {
            val var10000: String = StringsKt.substringAfter$default(vehicleId, ':', null, 2, null).toLowerCase(Locale.ROOT)
            if ((var10000).contains("md_11")) {
               return DisplayTheme.AIRLINER_3ENG
            } else if ((var10000).contains("757")) {
               return DisplayTheme.AIRLINER_2ENG
            } else if (!(var10000).contains("b_1b") && !(var10000).contains("b_52")) {
               val heli: Boolean = isHelicopter || (var10000).startsWith("heli_")
               val bare: String = StringsKt.removePrefix(var10000, "heli_")
               if (heli) {
                  return if (!(bare).startsWith("mi_") && !(bare).startsWith("ka_"))
                     (
                        if (!(bare).startsWith("tiger")
                              && !(bare).startsWith("aw")
                              && !(bare).startsWith("wildcat")
                              && !(bare).startsWith("lynx")
                              && !(bare).startsWith("nh"))
                           (if ((bare).startsWith("z_")) DisplayTheme.CN_PLAAF else DisplayTheme.HELI_US)
                           else
                           DisplayTheme.HELI_EU
                     )
                     else
                     DisplayTheme.HELI_RU
               } else {
                  return if ((bare).startsWith("su_30")
                        || (bare).startsWith("su_34")
                        || (bare).startsWith("su_35")
                        || (bare).startsWith("su_57")
                        || (bare).startsWith("mig_29kub")
                        || (bare).startsWith("mig_35")
                        || (bare).startsWith("mig_31bm"))
                     DisplayTheme.RU_MFI_COLOR
                     else
                     (
                        if ((bare).startsWith("su_27")
                              || (bare).startsWith("su_33")
                              || (bare).startsWith("mig_29"))
                           DisplayTheme.RU_SEI31
                           else
                           (
                              if (!(bare).startsWith("mig_")
                                    && !(bare).startsWith("su_")
                                    && !(bare).startsWith("yak_")
                                    && !(bare).startsWith("tu_")
                                    && !(bare).startsWith("il_")
                                    && !(bare).startsWith("an_"))
                                 (
                                    if ((bare).startsWith("j_29")
                                          || (bare).startsWith("j_32")
                                          || (bare).startsWith("j_35")
                                          || (bare).startsWith("ja_37")
                                          || (bare).startsWith("jas_39")
                                          || (bare).contains("gripen")
                                          || (bare).contains("viggen"))
                                       DisplayTheme.SE_SAAB
                                       else
                                       (
                                          if ((!(bare).startsWith("j_") || bare == "j_26")
                                                && !(bare).startsWith("fc_")
                                                && !(bare).startsWith("jf_")
                                                && !(bare).startsWith("q_")
                                                && !(bare).startsWith("h_"))
                                             (
                                                if (!(bare).contains("mirage")
                                                      && !(bare).contains("rafale")
                                                      && !(bare).contains("etendard")
                                                      && !(bare).contains("ouragan")
                                                      && !(bare).contains("vautour")
                                                      && !(bare).contains("mystere"))
                                                   (
                                                      if (!(bare).contains("typhoon")
                                                            && !(bare).contains("eurofighter")
                                                            && !(bare).contains("tornado")
                                                            && !(bare).contains("harrier"))
                                                         (
                                                            if ((bare).startsWith("a_10"))
                                                               DisplayTheme.US_A10
                                                               else
                                                               (
                                                                  if (!(bare).startsWith("fa_18")
                                                                        && !(bare).startsWith("ea_18")
                                                                        && !(bare).startsWith("f_14"))
                                                                     (
                                                                        if (!(bare).startsWith("f_22")
                                                                              && !(bare).startsWith("f_35")
                                                                              && !(bare).startsWith("f_15ex")
                                                                              && !(bare).startsWith("b_21"))
                                                                           DisplayTheme.US_LEGACY
                                                                           else
                                                                           DisplayTheme.US_5THGEN
                                                                     )
                                                                     else
                                                                     DisplayTheme.US_NAVY
                                                               )
                                                         )
                                                         else
                                                         DisplayTheme.EU_EURO
                                                   )
                                                   else
                                                   DisplayTheme.FR_THALES
                                             )
                                             else
                                             DisplayTheme.CN_PLAAF
                                       )
                                 )
                                 else
                                 DisplayTheme.RU_CRT_MONO
                           )
                     )
               }
            } else {
               return DisplayTheme.BOMBER_4ENG
            }
         }
      }
   }
}
