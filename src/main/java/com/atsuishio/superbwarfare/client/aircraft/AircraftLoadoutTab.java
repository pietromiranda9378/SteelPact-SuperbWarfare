package com.atsuishio.superbwarfare.client.aircraft;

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

public enum AircraftLoadoutTab {
   AAM("AAM"),
   AGM("AGM"),
   ARM("ARM"),
   CRUISE("Cruise"),
   BOMBS("Bombs"),
   ROCKETS("Rockets"),
   GUNS("Guns"),
   PODS("Pods"),
   OTHER("Other");

   @NotNull
   public static final AircraftLoadoutTab.Companion Companion = new AircraftLoadoutTab.Companion(null);
   @NotNull
   private final String label;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private AircraftLoadoutTab(String label) {
      this.label = label;
   }

   @NotNull
   public final String getLabel() {
      return this.label;
   }

   @NotNull
   public static EnumEntries<AircraftLoadoutTab> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final AircraftLoadoutTab[] $values() {
      return new AircraftLoadoutTab[]{AAM, AGM, ARM, CRUISE, BOMBS, ROCKETS, GUNS, PODS, OTHER};
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final AircraftLoadoutTab of(@NotNull AircraftStoreView store) {
         Intrinsics.checkNotNullParameter(store, "store");
         String var2 = store.getCategory();
         switch (var2.hashCode()) {
            case -1499952900:
               if (var2.equals("LASER_GUIDED")) {
                  return AircraftLoadoutTab.AGM;
               }
               break;
            case -1194581675:
               if (var2.equals("ECM_POD")) {
                  return AircraftLoadoutTab.PODS;
               }
               break;
            case -1150626692:
               if (var2.equals("COMMAND_GUIDED")) {
                  return AircraftLoadoutTab.AGM;
               }
               break;
            case -912900581:
               if (var2.equals("AIR_TO_AIR")) {
                  return AircraftLoadoutTab.AAM;
               }
               break;
            case -682735377:
               if (var2.equals("GUN_TURRET")) {
                  return AircraftLoadoutTab.GUNS;
               }
               break;
            case -308208906:
               if (var2.equals("AIR_TO_GROUND")) {
                  return AircraftLoadoutTab.AGM;
               }
               break;
            case 2044578:
               if (var2.equals("BOMB")) {
                  return AircraftLoadoutTab.BOMBS;
               }
               break;
            case 327883716:
               if (var2.equals("ANTI_RADIATION")) {
                  return AircraftLoadoutTab.ARM;
               }
               break;
            case 626485945:
               if (var2.equals("MISSILE_LAUNCHER")) {
                  return AircraftLoadoutTab.AGM;
               }
               break;
            case 714151482:
               if (var2.equals("ROCKET_POD")) {
                  return AircraftLoadoutTab.ROCKETS;
               }
               break;
            case 1096673926:
               if (var2.equals("GUN_POD")) {
                  return AircraftLoadoutTab.GUNS;
               }
               break;
            case 1407399287:
               if (var2.equals("TARGETING_POD")) {
                  return AircraftLoadoutTab.PODS;
               }
               break;
            case 1996486869:
               if (var2.equals("CRUISE")) {
                  return AircraftLoadoutTab.CRUISE;
               }
         }

         return AircraftLoadoutTab.OTHER;
      }

      @NotNull
      public final List<AircraftLoadoutTab> present(@NotNull List<AircraftStoreView> options) {
         Intrinsics.checkNotNullParameter(options, "options");
         Iterable $this$mapTo$iv = options;
         Collection destination$iv = new HashSet();
         int $i$f$mapTo = 0;

         for (Object item$iv : $this$mapTo$iv) {
            AircraftStoreView p0 = (AircraftStoreView)item$iv;
            int $i$a$_mapTo_AircraftLoadoutTab$Companion$present$1 = 0;
            destination$iv.add(this.of(p0));
         }

         return CollectionsKt.sorted(destination$iv);
      }

      @Nullable
      public final AircraftLoadoutTab choose(
         @NotNull List<AircraftStoreView> options, @Nullable AircraftLoadoutTab requested, @Nullable AircraftStoreView fitted
      ) {
         Intrinsics.checkNotNullParameter(options, "options");
         List tabs = this.present(options);
         if (requested != null) {
            int $i$a$_takeIf_AircraftLoadoutTab$Companion$choose$1 = 0;
            AircraftLoadoutTab var10000 = tabs.contains(requested) ? requested : null;
            if (var10000 != null) {
               return var10000;
            }
         }

         AircraftLoadoutTab var13;
         label25: {
            if (fitted != null) {
               int $i$a$_let_AircraftLoadoutTab$Companion$choose$2 = 0;
               var13 = this.of(fitted);
               if (var13 != null) {
                  AircraftLoadoutTab var10 = var13;
                  $i$a$_let_AircraftLoadoutTab$Companion$choose$2 = 0;
                  var13 = tabs.contains(var10) ? var10 : null;
                  break label25;
               }
            }

            var13 = null;
         }

         if (var13 == null) {
            var13 = (AircraftLoadoutTab)CollectionsKt.firstOrNull(tabs);
         }

         return var13;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
