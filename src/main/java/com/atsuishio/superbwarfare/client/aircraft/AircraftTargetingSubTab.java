package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftGuidanceLabels;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum AircraftTargetingSubTab {
   ALL("All", -1919379),
   ARH("ARH", -11088654),
   SARH("SARH", -8410881),
   IR("IR", -24765),
   ARM("ARM", -2522886),
   LASER("Laser", -9508937),
   TV("TV", -139193),
   SACLOS("SACLOS", -278748),
   MCLOS("MCLOS", -680437),
   GPS("GPS", -9967367),
   DUMB("Dumb", -2699326),
   DIRECT("Direct", -219739),
   POD("Pod", -3418655);

   @NotNull
   public static final AircraftTargetingSubTab.Companion Companion = new AircraftTargetingSubTab.Companion(null);
   @NotNull
   private final String label;
   private final int accentColor;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private AircraftTargetingSubTab(String label, int accentColor) {
      this.label = label;
      this.accentColor = accentColor;
   }

   @NotNull
   public final String getLabel() {
      return this.label;
   }

   public final int getAccentColor() {
      return this.accentColor;
   }

   @NotNull
   public static EnumEntries<AircraftTargetingSubTab> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final AircraftTargetingSubTab[] $values() {
      return new AircraftTargetingSubTab[]{ALL, ARH, SARH, IR, ARM, LASER, TV, SACLOS, MCLOS, GPS, DUMB, DIRECT, POD};
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final AircraftTargetingSubTab of(@NotNull AircraftStoreView store) {
         Intrinsics.checkNotNullParameter(store, "store");
         String var2 = AircraftGuidanceLabels.INSTANCE.shortLabel(store.getGuidanceMode());
         switch (var2.hashCode()) {
            case -1856647333:
               if (var2.equals("SACLOS")) {
                  return AircraftTargetingSubTab.SACLOS;
               }
               break;
            case 2345:
               if (var2.equals("IR")) {
                  return AircraftTargetingSubTab.IR;
               }
               break;
            case 2690:
               if (var2.equals("TV")) {
                  return AircraftTargetingSubTab.TV;
               }
               break;
            case 65079:
               if (var2.equals("ARH")) {
                  return AircraftTargetingSubTab.ARH;
               }
               break;
            case 65084:
               if (var2.equals("ARM")) {
                  return AircraftTargetingSubTab.ARM;
               }
               break;
            case 68518:
               if (var2.equals("F&F")) {
                  return AircraftTargetingSubTab.IR;
               }
               break;
            case 70794:
               if (var2.equals("GPS")) {
                  return AircraftTargetingSubTab.GPS;
               }
               break;
            case 83005:
               if (var2.equals("TGP")) {
                  return AircraftTargetingSubTab.POD;
               }
               break;
            case 2109926:
               if (var2.equals("DUMB")) {
                  return AircraftTargetingSubTab.DUMB;
               }
               break;
            case 2537732:
               if (var2.equals("SARH")) {
                  return AircraftTargetingSubTab.SARH;
               }
               break;
            case 72205995:
               if (var2.equals("LASER")) {
                  return AircraftTargetingSubTab.LASER;
               }
               break;
            case 73182682:
               if (var2.equals("MCLOS")) {
                  return AircraftTargetingSubTab.MCLOS;
               }
         }

         String var3 = store.getCategory();
         switch (var3.hashCode()) {
            case -1499952900:
               if (var3.equals("LASER_GUIDED")) {
                  return AircraftTargetingSubTab.LASER;
               }

               return AircraftTargetingSubTab.POD;
            case -1194581675:
               if (var3.equals("ECM_POD")) {
                  return AircraftTargetingSubTab.POD;
               }

               return AircraftTargetingSubTab.POD;
            case -1150626692:
               if (var3.equals("COMMAND_GUIDED")) {
                  return AircraftTargetingSubTab.SACLOS;
               }

               return AircraftTargetingSubTab.POD;
            case -912900581:
               if (!var3.equals("AIR_TO_AIR")) {
                  return AircraftTargetingSubTab.POD;
               }
               break;
            case -778408493:
               if (var3.equals("FUEL_TANK")) {
                  return AircraftTargetingSubTab.POD;
               }

               return AircraftTargetingSubTab.POD;
            case -682735377:
               if (var3.equals("GUN_TURRET")) {
                  return AircraftTargetingSubTab.DIRECT;
               }

               return AircraftTargetingSubTab.POD;
            case -308208906:
               if (!var3.equals("AIR_TO_GROUND")) {
                  return AircraftTargetingSubTab.POD;
               }
               break;
            case 2044578:
               if (var3.equals("BOMB")) {
                  return AircraftTargetingSubTab.DUMB;
               }

               return AircraftTargetingSubTab.POD;
            case 327883716:
               if (var3.equals("ANTI_RADIATION")) {
                  return AircraftTargetingSubTab.ARM;
               }

               return AircraftTargetingSubTab.POD;
            case 626485945:
               if (!var3.equals("MISSILE_LAUNCHER")) {
                  return AircraftTargetingSubTab.POD;
               }
               break;
            case 714151482:
               if (var3.equals("ROCKET_POD")) {
                  return AircraftTargetingSubTab.DUMB;
               }

               return AircraftTargetingSubTab.POD;
            case 859725131:
               if (var3.equals("VISUAL_ONLY")) {
                  return AircraftTargetingSubTab.POD;
               }

               return AircraftTargetingSubTab.POD;
            case 1046754540:
               if (var3.equals("ELECTRONIC_SUPPORT")) {
                  return AircraftTargetingSubTab.POD;
               }

               return AircraftTargetingSubTab.POD;
            case 1096673926:
               if (var3.equals("GUN_POD")) {
                  return AircraftTargetingSubTab.DIRECT;
               }

               return AircraftTargetingSubTab.POD;
            case 1407399287:
               if (var3.equals("TARGETING_POD")) {
                  return AircraftTargetingSubTab.POD;
               }

               return AircraftTargetingSubTab.POD;
            case 1996486869:
               if (var3.equals("CRUISE")) {
                  return AircraftTargetingSubTab.GPS;
               }

               return AircraftTargetingSubTab.POD;
            default:
               return AircraftTargetingSubTab.POD;
         }

         return store.getGuidedAirToAir() ? AircraftTargetingSubTab.DIRECT : AircraftTargetingSubTab.DUMB;
      }

      @NotNull
      public final List<AircraftTargetingSubTab> present(@NotNull List<AircraftStoreView> tabOptions) {
         Intrinsics.checkNotNullParameter(tabOptions, "tabOptions");
         Iterable $this$mapTo$iv = tabOptions;
         Collection destination$iv = new HashSet();
         int $i$f$mapTo = 0;

         for (Object item$iv : $this$mapTo$iv) {
            AircraftStoreView p0 = (AircraftStoreView)item$iv;
            int $i$a$_mapTo_AircraftTargetingSubTab$Companion$present$schemes$1 = 0;
            destination$iv.add(this.of(p0));
         }

         List schemes = CollectionsKt.sorted(destination$iv);
         return schemes.isEmpty()
            ? CollectionsKt.emptyList()
            : (schemes.size() == 1 ? schemes : CollectionsKt.plus(CollectionsKt.listOf(AircraftTargetingSubTab.ALL), schemes));
      }

      @Nullable
      public final AircraftTargetingSubTab choose(
         @NotNull List<AircraftStoreView> tabOptions, @Nullable AircraftTargetingSubTab requested, @Nullable AircraftStoreView fitted
      ) {
         Intrinsics.checkNotNullParameter(tabOptions, "tabOptions");
         List tabs = this.present(tabOptions);
         if (tabs.isEmpty()) {
            return null;
         } else if (requested != null && tabs.contains(requested)) {
            return requested;
         } else if (tabs.contains(AircraftTargetingSubTab.ALL)) {
            return AircraftTargetingSubTab.ALL;
         } else {
            if (fitted != null) {
               int $i$a$_let_AircraftTargetingSubTab$Companion$choose$1 = 0;
               AircraftTargetingSubTab var10000 = this.of(fitted);
               if (var10000 != null) {
                  AircraftTargetingSubTab p0 = var10000;
                  int $i$a$_takeIf_AircraftTargetingSubTab$Companion$choose$2 = 0;
                  var10000 = tabs.contains(p0) ? p0 : null;
                  if (var10000 != null) {
                     return var10000;
                  }
               }
            }

            return (AircraftTargetingSubTab)CollectionsKt.first(tabs);
         }
      }

      // $VF: synthetic method
      public static AircraftTargetingSubTab choose$default(
         AircraftTargetingSubTab.Companion var0, List var1, AircraftTargetingSubTab var2, AircraftStoreView var3, int var4, Object var5
      ) {
         if ((var4 & 4) != 0) {
            var3 = null;
         }

         return var0.choose(var1, var2, var3);
      }

      public final boolean matches(@NotNull AircraftStoreView store, @Nullable AircraftTargetingSubTab selected) {
         Intrinsics.checkNotNullParameter(store, "store");
         return selected == null || selected == AircraftTargetingSubTab.ALL || this.of(store) == selected;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
