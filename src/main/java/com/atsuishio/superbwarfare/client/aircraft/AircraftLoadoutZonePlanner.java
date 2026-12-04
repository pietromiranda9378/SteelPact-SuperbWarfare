package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.NoWhenBranchMatchedException;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutZonePlanner {
   @NotNull
   public static final AircraftLoadoutZonePlanner INSTANCE = new AircraftLoadoutZonePlanner();
   @NotNull
   private static final Set<String> loggedPlannerBugs;
   @NotNull
   private static final Set<String> SINGLE_ITEM_CATEGORIES;
   @NotNull
   private static final List<String> WING_KEYWORDS;
   @NotNull
   private static final List<String> FUSELAGE_KEYWORDS;
   @NotNull
   private static final List<String> NON_FUSELAGE_NEAR_HINTS;

   private AircraftLoadoutZonePlanner() {
   }

   @NotNull
   public final AircraftLoadoutZonePlanner.LoadoutZone zoneOf(@NotNull AircraftMountView mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      if (mount.getInternal()) {
         return AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY;
      } else {
         Iterator $i$f$none = mount.getPositions().iterator();
         Double var10000;
         if (!$i$f$none.hasNext()) {
            var10000 = null;
         } else {
            Vec3 it = (Vec3)$i$f$none.next();
            int $i$a$_maxOfOrNull_AircraftLoadoutZonePlanner$zoneOf$maxAbsX$1 = 0;
            double itx = Math.abs(it.x);

            while ($i$f$none.hasNext()) {
               Vec3 itxx = (Vec3)$i$f$none.next();
               int $i$a$_maxOfOrNull_AircraftLoadoutZonePlanner$zoneOf$maxAbsX$1x = 0;
               double var13 = Math.abs(itxx.x);
               itx = Math.max(itx, var13);
            }

            var10000 = itx;
         }

         double maxAbsX = var10000 != null ? var10000 : 0.0;
         if (maxAbsX <= 0.35) {
            return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE;
         } else {
            String $this$none$iv = mount.getId() + " " + mount.getName();
            Locale var32 = Locale.ROOT;
            Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
            String var33 = $this$none$iv.toLowerCase(var32);
            Intrinsics.checkNotNullExpressionValue(var33, "toLowerCase(...)");
            String text = var33;
            var $this$any$iv = WING_KEYWORDS;
            int $i$f$any = 0;
            boolean var34;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var34 = false;
            } else {
               Iterator var21 = $this$any$iv.iterator();

               while (true) {
                  if (!var21.hasNext()) {
                     var34 = false;
                     break;
                  }

                  Object element$iv = var21.next();
                  String it = (String)element$iv;
                  int $i$a$_any_AircraftLoadoutZonePlanner$zoneOf$1 = 0;
                  if (StringsKt.contains$default(text, it, false, 2, null)) {
                     var34 = true;
                     break;
                  }
               }
            }

            if (var34) {
               return AircraftLoadoutZonePlanner.LoadoutZone.WINGS;
            } else {
               var $this$any$ivx = FUSELAGE_KEYWORDS;
               int $i$f$anyx = 0;
               boolean var35;
               if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                  var35 = false;
               } else {
                  Iterator var22 = $this$any$ivx.iterator();

                  while (true) {
                     if (!var22.hasNext()) {
                        var35 = false;
                        break;
                     }

                     Object element$iv = var22.next();
                     String it = (String)element$iv;
                     int $i$a$_any_AircraftLoadoutZonePlanner$zoneOf$2 = 0;
                     if (StringsKt.contains$default(text, it, false, 2, null)) {
                        var35 = true;
                        break;
                     }
                  }
               }

               if (var35) {
                  return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE;
               } else {
                  if (maxAbsX <= 1.25) {
                     var $this$none$ivx = NON_FUSELAGE_NEAR_HINTS;
                     int $i$f$nonex = 0;
                     boolean var36;
                     if ($this$none$ivx instanceof Collection && ((Collection)$this$none$ivx).isEmpty()) {
                        var36 = true;
                     } else {
                        Iterator var23 = $this$none$ivx.iterator();

                        while (true) {
                           if (!var23.hasNext()) {
                              var36 = true;
                              break;
                           }

                           Object element$iv = var23.next();
                           String it = (String)element$iv;
                           int $i$a$_none_AircraftLoadoutZonePlanner$zoneOf$3 = 0;
                           if (StringsKt.contains$default(text, it, false, 2, null)) {
                              var36 = false;
                              break;
                           }
                        }
                     }

                     if (var36) {
                        return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE;
                     }
                  }

                  return AircraftLoadoutZonePlanner.LoadoutZone.WINGS;
               }
            }
         }
      }
   }

   @NotNull
   public final List<AircraftMountView> mountsInZone(@NotNull AircraftDefinitionView definition, @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(zone, "zone");
      Iterable $this$filter$iv = definition.getMounts();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftMountView it = (AircraftMountView)element$iv$iv;
         int $i$a$_filter_AircraftLoadoutZonePlanner$mountsInZone$1 = 0;
         if (INSTANCE.zoneOf(it) == zone) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return (List<AircraftMountView>)destination$iv$iv;
   }

   public final boolean hasZone(@NotNull AircraftDefinitionView definition, @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(zone, "zone");
      var $this$any$iv = definition.getMounts();
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         for (Object element$iv : $this$any$iv) {
            AircraftMountView it = (AircraftMountView)element$iv;
            int $i$a$_any_AircraftLoadoutZonePlanner$hasZone$1 = 0;
            if (INSTANCE.zoneOf(it) == zone) {
               return true;
            }
         }

         var10000 = false;
      }

      return var10000;
   }

   public final double zoneMassKg(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      double total = 0.0;

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         AircraftStoreView var10000 = state.getStores().get(state.getSelections().get(mount.getId()));
         if (var10000 != null) {
            AircraftStoreView store = var10000;
            total += AircraftLoadoutHotbar.INSTANCE.perPylonMassKg(state, mount, store) * mount.storePositions(store).size();
         }
      }

      return total;
   }

   public final int zoneLoadedMunitions(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      int total = 0;

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         AircraftStoreView var10000 = state.getStores().get(state.getSelections().get(mount.getId()));
         if (var10000 != null) {
            AircraftStoreView store = var10000;
            total += this.mountMunitionCount(state, mount, store, state.getCounts().get(mount.getId()));
         }
      }

      return total;
   }

   @NotNull
   public final List<AircraftStoreView> allowedStoresInZone(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      LinkedHashSet seen = new LinkedHashSet();
      ArrayList result = new ArrayList();

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         for (String storeId : mount.getAllowed()) {
            if (seen.add(storeId)) {
               AircraftStoreView var10000 = state.getStores().get(storeId);
               if (var10000 != null) {
                  AircraftStoreView p0 = var10000;
                  int $i$a$_let_AircraftLoadoutZonePlanner$allowedStoresInZone$1 = 0;
                  result.add(p0);
               }
            }
         }
      }

      return result;
   }

   public final int mountMunitionCount(
      @NotNull AircraftArmamentSnapshot state, @NotNull AircraftMountView mount, @NotNull AircraftStoreView store, @Nullable Integer copiesRaw
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      int positions = mount.storePositions(store).size();
      if (SINGLE_ITEM_CATEGORIES.contains(store.getCategory())) {
         return positions;
      } else {
         int max = state.maxCopies(mount, store);
         int var10000;
         if (copiesRaw != null) {
            var10000 = copiesRaw;
         } else {
            Integer var11 = store.getFixedRackCount();
            var10000 = var11 != null ? var11 : 1;
         }

         int copies = var10000;
         if (1 <= copies ? copies > max : true) {
            int $i$a$_require_AircraftLoadoutZonePlanner$mountMunitionCount$1 = 0;
            String var10 = "Copy count " + copies + " exceeds the limit of " + max + " on " + mount.getName();
            throw new IllegalArgumentException(var10.toString());
         } else {
            Integer var12 = store.getCapacity();
            int perCopy = RangesKt.coerceAtLeast(var12 != null ? var12 : 1, 1);
            return perCopy * copies * positions;
         }
      }
   }

   @NotNull
   public final <T> AircraftLoadoutZonePlanner.AffordableCap findAffordableCap(
      @NotNull List<? extends T> steps, @NotNull Function1<? super T, String> refusalReason
   ) {
      Intrinsics.checkNotNullParameter(steps, "steps");
      Intrinsics.checkNotNullParameter(refusalReason, "refusalReason");
      if (steps.isEmpty()) {
         return new AircraftLoadoutZonePlanner.AffordableCap(-1, null);
      } else {
         String firstRefusal = (String)refusalReason.invoke(steps.get(0));
         if (firstRefusal != null) {
            return new AircraftLoadoutZonePlanner.AffordableCap(-1, firstRefusal);
         } else {
            int lo = 0;
            int hi = CollectionsKt.getLastIndex(steps);
            int lastOk = 0;

            while (lo <= hi) {
               int mid = lo + hi >>> 1;
               if (refusalReason.invoke(steps.get(mid)) == null) {
                  lastOk = mid;
                  lo = mid + 1;
               } else {
                  hi = mid - 1;
               }
            }

            String nextReason = lastOk < CollectionsKt.getLastIndex(steps) ? (String)refusalReason.invoke(steps.get(lastOk + 1)) : null;
            return new AircraftLoadoutZonePlanner.AffordableCap(lastOk, nextReason);
         }
      }
   }

   @Nullable
   public final String bayCountRefusalReason(
      @NotNull AircraftArmamentSnapshot state,
      @NotNull AircraftMountView mount,
      @NotNull AircraftStoreView store,
      int targetCount,
      @NotNull Function2<? super Map<String, String>, ? super Map<String, Integer>, String> affordabilityError
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(affordabilityError, "affordabilityError");
      if (mount.getInternal() && mount.getQuantitySelectable()) {
         int max = state.maxCopies(mount, store);
         if (targetCount < 1) {
            return "Minimum count on " + mount.getName() + " is 1 (use Empty to remove)";
         } else if (targetCount > max) {
            return targetCount + " exceeds the limit of " + max + " on " + mount.getName();
         } else {
            Map counts = MapsKt.plus(state.getCounts(), TuplesKt.to(mount.getId(), targetCount));
            String var8 = (String)CollectionsKt.firstOrNull(state.loadoutErrors(state.getSelections(), counts));
            if (var8 != null) {
               int $i$a$_let_AircraftLoadoutZonePlanner$bayCountRefusalReason$1 = 0;
               return var8;
            } else {
               var8 = (String)affordabilityError.invoke(state.getSelections(), counts);
               if (var8 != null) {
                  int $i$a$_let_AircraftLoadoutZonePlanner$bayCountRefusalReason$2 = 0;
                  return var8;
               } else {
                  return null;
               }
            }
         }
      } else {
         return mount.getName() + " does not support quantity adjustments";
      }
   }

   @NotNull
   public final AircraftLoadoutZonePlanner.StationProposalResult planStationEdit(
      @NotNull AircraftArmamentSnapshot state,
      @NotNull AircraftMountView mount,
      @Nullable AircraftStoreView store,
      boolean shiftDown,
      @NotNull Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(planChange, "planChange");
      AircraftLoadoutZonePlanner.RuleChange res = this.invokePlanChange(
         state, state.getSelections(), mount.getId(), store != null ? store.getId() : null, planChange
      );
      if (!(res instanceof AircraftLoadoutZonePlanner.RuleChange.Ok)) {
         if (res instanceof AircraftLoadoutZonePlanner.RuleChange.Refused) {
            return new AircraftLoadoutZonePlanner.StationProposalResult.Refused(((AircraftLoadoutZonePlanner.RuleChange.Refused)res).getReason());
         } else {
            throw new NoWhenBranchMatchedException();
         }
      } else {
         Map single = ((AircraftLoadoutZonePlanner.RuleChange.Ok)res).getChoices();
         AircraftMountView var10000;
         if (!mount.getInternal() && mount.getMirror() != null) {
            Iterable $this$firstOrNull$iv = state.getDefinition().getMounts();
            int $i$f$firstOrNull = 0;
            Iterator counts = $this$firstOrNull$iv.iterator();

            while (true) {
               if (!counts.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = counts.next();
               AircraftMountView it = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$planStationEdit$mirror$1 = 0;
               if (Intrinsics.areEqual(it.getId(), mount.getMirror()) && !it.getInternal()) {
                  var10000 = (AircraftMountView)element$iv;
                  break;
               }
            }

            var10000 = var10000;
         } else {
            var10000 = null;
         }

         AircraftMountView mirror = var10000;
         AircraftLoadoutZonePlanner.MirrorOutcome mirrorOutcome = null;
         Map finalChoices = null;
         if (mirror == null) {
            mirrorOutcome = AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror.INSTANCE;
            finalChoices = single;
         } else if (shiftDown) {
            mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice("Shift held: fitting this wing only", true);
            finalChoices = single;
         } else if (store == null) {
            boolean mirrorMatches = state.getSelections().get(mirror.getId()) != null
               && Intrinsics.areEqual(state.getSelections().get(mirror.getId()), state.getSelections().get(mount.getId()));
            if (!mirrorMatches) {
               mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice(mirror.getName() + " holds a different store", false);
               finalChoices = single;
            } else {
               AircraftLoadoutZonePlanner.RuleChange mRes = this.invokePlanChange(state, single, mirror.getId(), null, planChange);
               if (mRes instanceof AircraftLoadoutZonePlanner.RuleChange.Ok) {
                  if (((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices().get(mount.getId()) == null) {
                     mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(
                        mirror, ((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices()
                     );
                     finalChoices = ((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices();
                  } else {
                     mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                        mirror, mirror.getName() + " conflicts with emptying " + mount.getName()
                     );
                     finalChoices = single;
                  }
               } else {
                  if (!(mRes instanceof AircraftLoadoutZonePlanner.RuleChange.Refused)) {
                     throw new NoWhenBranchMatchedException();
                  }

                  mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                     mirror, ((AircraftLoadoutZonePlanner.RuleChange.Refused)mRes).getReason()
                  );
                  finalChoices = single;
               }
            }
         } else if (store.getOneSided()) {
            mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice(store.getName() + " fits one side only", false);
            finalChoices = single;
         } else if (!mirror.getAllowed().contains(store.getId())) {
            mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(mirror, mirror.getName() + " cannot carry this store");
            finalChoices = single;
         } else {
            AircraftLoadoutZonePlanner.RuleChange mRes = this.invokePlanChange(state, single, mirror.getId(), store.getId(), planChange);
            if (mRes instanceof AircraftLoadoutZonePlanner.RuleChange.Ok) {
               if (Intrinsics.areEqual(((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices().get(mount.getId()), store.getId())) {
                  mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(mirror, ((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices());
                  finalChoices = ((AircraftLoadoutZonePlanner.RuleChange.Ok)mRes).getChoices();
               } else {
                  mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(mirror, mirror.getName() + " conflicts with " + mount.getName());
                  finalChoices = single;
               }
            } else {
               if (!(mRes instanceof AircraftLoadoutZonePlanner.RuleChange.Refused)) {
                  throw new NoWhenBranchMatchedException();
               }

               mirrorOutcome = new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                  mirror, ((AircraftLoadoutZonePlanner.RuleChange.Refused)mRes).getReason()
               );
               finalChoices = single;
            }
         }

         LinkedHashMap counts = new LinkedHashMap();

         for (Entry var33 : finalChoices.entrySet()) {
            String id = (String)var33.getKey();
            String chosen = (String)var33.getValue();
            Iterable $this$firstOrNull$iv = state.getDefinition().getMounts();
            int $i$f$firstOrNull = 0;
            Iterator var19 = $this$firstOrNull$iv.iterator();

            while (true) {
               if (!var19.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = var19.next();
               AircraftMountView it = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$planStationEdit$station$1 = 0;
               if (Intrinsics.areEqual(it.getId(), id)) {
                  var10000 = (AircraftMountView)element$iv;
                  break;
               }
            }

            var10000 = var10000;
            if (var10000 == null) {
               return new AircraftLoadoutZonePlanner.StationProposalResult.Refused("Unknown station " + id);
            }

            AircraftMountView station = var10000;
            AircraftStoreView var41 = state.getStores().get(chosen);
            if (var41 == null) {
               return new AircraftLoadoutZonePlanner.StationProposalResult.Refused("Required equipment (" + chosen + ") is unavailable");
            }

            AircraftStoreView fitted = var41;
            if (!station.getAllowed().contains(chosen)) {
               return new AircraftLoadoutZonePlanner.StationProposalResult.Refused(fitted.getName() + " is not approved for " + station.getName());
            }

            int max = state.maxCopies(station, fitted);
            int var43;
            if (Intrinsics.areEqual(state.getSelections().get(id), chosen)) {
               Integer var42 = state.getCounts().get(id);
               if (var42 != null) {
                  var43 = var42;
               } else {
                  Integer var44 = fitted.getFixedRackCount();
                  var43 = var44 != null ? var44 : 1;
               }
            } else if (station.getInternal()) {
               var43 = 1;
            } else {
               Integer var45 = fitted.getFixedRackCount();
               var43 = var45 != null ? var45 : 1;
            }

            $i$f$firstOrNull = var43;
            if (1 <= $i$f$firstOrNull ? $i$f$firstOrNull > max : true) {
               return new AircraftLoadoutZonePlanner.StationProposalResult.Refused(
                  $i$f$firstOrNull + " exceeds the limit of " + max + " on " + station.getName()
               );
            }

            Integer var37 = $i$f$firstOrNull;
            counts.put(id, var37);
         }

         return new AircraftLoadoutZonePlanner.StationProposalResult.Planned(
            new AircraftLoadoutZonePlanner.StationProposal(finalChoices, counts, mirrorOutcome)
         );
      }
   }

   // $VF: synthetic method
   public static AircraftLoadoutZonePlanner.StationProposalResult planStationEdit$default(
      AircraftLoadoutZonePlanner var0,
      AircraftArmamentSnapshot var1,
      AircraftMountView var2,
      AircraftStoreView var3,
      boolean var4,
      Function3 var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = (Function3)(
            new Function3<Map<String, ? extends String>, String, String, Map<String, ? extends String>>(var1.getDefinition().getLoadoutRules()) {
               public final Map<String, String> invoke(Map<String, String> p0, String p1, String p2) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  Intrinsics.checkNotNullParameter(p1, "p1");
                  return ((AircraftLoadoutRules)this.receiver).planChange(p0, p1, p2);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1, Object p2, Object p3) {
                  return this.invoke((Map<String, String>)p1, (String)p2, (String)p3);
               }
            }
         );
      }

      return var0.planStationEdit(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final List<AircraftLoadoutZonePlanner.SliderOption> sliderOptions(
      @NotNull AircraftArmamentSnapshot state,
      @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone,
      @NotNull Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      Intrinsics.checkNotNullParameter(planChange, "planChange");
      List zoneMounts = this.mountsInZone(state.getDefinition(), zone);
      if (zoneMounts.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         Iterable $this$map$iv = this.allowedStoresInZone(state, zone);
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftStoreView store = (AircraftStoreView)item$iv$iv;
            int $i$a$_map_AircraftLoadoutZonePlanner$sliderOptions$2 = 0;
            destination$iv$iv.add(INSTANCE.buildSliderOption(state, zone, zoneMounts, store, planChange));
         }

         return (List<AircraftLoadoutZonePlanner.SliderOption>)destination$iv$iv;
      }
   }

   // $VF: synthetic method
   public static List sliderOptions$default(
      AircraftLoadoutZonePlanner var0, AircraftArmamentSnapshot var1, AircraftLoadoutZonePlanner.LoadoutZone var2, Function3 var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = (Function3)(
            new Function3<Map<String, ? extends String>, String, String, Map<String, ? extends String>>(var1.getDefinition().getLoadoutRules()) {
               public final Map<String, String> invoke(Map<String, String> p0, String p1, String p2) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  Intrinsics.checkNotNullParameter(p1, "p1");
                  return ((AircraftLoadoutRules)this.receiver).planChange(p0, p1, p2);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1, Object p2, Object p3) {
                  return this.invoke((Map<String, String>)p1, (String)p2, (String)p3);
               }
            }
         );
      }

      return var0.sliderOptions(var1, var2, var3);
   }

   @NotNull
   public final AircraftLoadoutZonePlanner.SliderOption buildSliderOption(
      @NotNull AircraftArmamentSnapshot state,
      @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone,
      @NotNull List<? extends AircraftMountView> zoneMounts,
      @NotNull AircraftStoreView store,
      @NotNull Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      Intrinsics.checkNotNullParameter(zoneMounts, "zoneMounts");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(planChange, "planChange");
      AircraftLoadoutTab tab = AircraftLoadoutTab.Companion.of(store);
      AircraftTargetingSubTab subTab = AircraftTargetingSubTab.Companion.of(store);
      Double var10000 = store.getSelectionMassKg();
      double var161;
      if (var10000 != null) {
         var161 = var10000;
      } else {
         Integer var10001 = store.getCapacity();
         var161 = store.getMassKg() * (var10001 != null ? var10001 : 1) + store.getRackMassKg();
      }

      double perUnitMassKg = var161;
      boolean isTurret = Intrinsics.areEqual(store.getCategory(), "GUN_TURRET");
      Iterable currentlyHolding = zoneMounts;
      var destination$iv = new HashSet();
      int $i$f$mapTo = 0;

      for (Object item$iv : currentlyHolding) {
         AircraftMountView baseCounts = (AircraftMountView)item$iv;
         int $i$a$_mapTo_AircraftLoadoutZonePlanner$buildSliderOption$zoneMountIds$1 = 0;
         destination$iv.add(baseCounts.getId());
      }

      HashSet zoneMountIds = (HashSet)destination$iv;
      Iterable $this$filter$iv = zoneMounts;
      $i$f$mapTo = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftMountView it = (AircraftMountView)element$iv$iv;
         int $i$a$_filter_AircraftLoadoutZonePlanner$buildSliderOption$currentlyHolding$1 = 0;
         if (Intrinsics.areEqual(state.getSelections().get(it.getId()), store.getId())) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List currentlyHoldingx = (List)destination$iv$iv;
      Iterable var60 = currentlyHoldingx;
      int var62 = 0;

      for (Object var71 : var60) {
         AircraftMountView var76 = (AircraftMountView)var71;
         int $i$a$_sumOfInt_AircraftLoadoutZonePlanner$buildSliderOption$currentTotal$1 = 0;
         int var52 = INSTANCE.mountMunitionCount(state, var76, store, state.getCounts().get(var76.getId()));
         var62 += var52;
      }

      int currentTotal = var62;
      Iterable var63 = currentlyHoldingx;
      destination$iv$iv = new LinkedHashSet();
      $i$f$filterTo = 0;

      for (Object item$iv : var63) {
         AircraftMountView var83 = (AircraftMountView)item$iv;
         int $i$a$_mapTo_AircraftLoadoutZonePlanner$buildSliderOption$currentAffected$1 = 0;
         destination$iv$iv.add(var83.getId());
      }

      LinkedHashSet currentAffected = (LinkedHashSet)destination$iv$iv;
      Map $this$filter$ivx = state.getSelections();
      $i$f$filterTo = 0;
      Map destination$iv$ivx = new LinkedHashMap();
      int $i$f$filterTox = 0;

      for (Entry element$iv$ivx : $this$filter$ivx.entrySet()) {
         int $i$a$_filter_AircraftLoadoutZonePlanner$buildSliderOption$protectedMounts$1 = 0;
         String id = (String)element$iv$ivx.getKey();
         String chosen = (String)element$iv$ivx.getValue();
         if (!zoneMountIds.contains(id) || !Intrinsics.areEqual(chosen, store.getId())) {
            destination$iv$ivx.put(element$iv$ivx.getKey(), element$iv$ivx.getValue());
         }
      }

      Map protectedMounts = destination$iv$ivx;
      $this$filter$ivx = state.getSelections();
      Map baseCounts = state.getCounts();
      int baseTotal = var62;
      Set baseAffected = currentAffected;
      String clearRefusalReason = null;
      if (!isTurret && !currentlyHoldingx.isEmpty()) {
         Iterable var90 = currentlyHoldingx;
         int $i$f$map = 0;
         var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var90, 10));
         int $i$f$mapTox = 0;

         for (Object item$iv$iv : var90) {
            AircraftMountView currentIdx = (AircraftMountView)item$iv$iv;
            int $i$a$_map_AircraftLoadoutZonePlanner$buildSliderOption$cleared$1 = 0;
            destination$iv$ivxx.add(currentIdx.getId());
         }

         List var53 = (List)destination$iv$ivxx;
         AircraftLoadoutZonePlanner.PlanOutcome cleared = this.clearMountsIfSafe(state, var53, destination$iv$ivx, planChange);
         if (cleared instanceof AircraftLoadoutZonePlanner.PlanOutcome.Planned) {
            $this$filter$ivx = ((AircraftLoadoutZonePlanner.PlanOutcome.Planned)cleared).getChoices();
            baseCounts = ((AircraftLoadoutZonePlanner.PlanOutcome.Planned)cleared).getCounts();
            baseTotal = 0;
            baseAffected = SetsKt.emptySet();
         } else {
            if (!(cleared instanceof AircraftLoadoutZonePlanner.PlanOutcome.Refused)) {
               throw new NoWhenBranchMatchedException();
            }

            clearRefusalReason = ((AircraftLoadoutZonePlanner.PlanOutcome.Refused)cleared).getReason();
         }
      }

      LinkedHashMap stepsByTotal = new LinkedHashMap();
      Object workChoices = baseTotal;
      stepsByTotal.put(workChoices, new AircraftLoadoutZonePlanner.SliderStep(baseTotal, $this$filter$ivx, baseCounts, baseAffected));
      stepsByTotal.putIfAbsent(var62, new AircraftLoadoutZonePlanner.SliderStep(var62, state.getSelections(), state.getCounts(), currentAffected));
      Iterable var93 = currentlyHoldingx;
      var var96 = new HashSet();
      int $i$f$mapTox = 0;

      for (Object item$iv : var93) {
         AircraftMountView var106 = (AircraftMountView)item$iv;
         int $i$a$_mapTo_AircraftLoadoutZonePlanner$buildSliderOption$units$1 = 0;
         var96.add(var106.getId());
      }

      List units = this.buildLoadUnits(zone, zoneMounts, store, var96);
      workChoices = null;
      Object var95 = $this$filter$ivx;
      Map workCounts = baseCounts;
      $i$f$mapTox = 0;
      String firstRefusalReason = null;
      String topStopReason = null;

      for (AircraftLoadoutZonePlanner.LoadUnit unit : units) {
         var $this$any$iv = unit.getMounts();
         int $i$f$any = 0;
         boolean var162;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var162 = false;
         } else {
            Iterator copyLadder = $this$any$iv.iterator();

            while (true) {
               if (!copyLadder.hasNext()) {
                  var162 = false;
                  break;
               }

               Object element$iv = copyLadder.next();
               AircraftMountView m = (AircraftMountView)element$iv;
               int $i$a$_any_AircraftLoadoutZonePlanner$buildSliderOption$occupiedByOther$1 = 0;
               String chosen = (String)var95.get(m.getId());
               if (chosen != null && !Intrinsics.areEqual(chosen, store.getId()) && !isTurret) {
                  var162 = true;
                  break;
               }
            }
         }

         boolean occupiedByOther = var162;
         if (occupiedByOther) {
            $i$f$mapTox++;
         } else {
            var $this$all$iv = unit.getMounts();
            int $i$f$all = 0;
            boolean var163;
            if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
               var163 = true;
            } else {
               Iterator var128 = $this$all$iv.iterator();

               while (true) {
                  if (!var128.hasNext()) {
                     var163 = true;
                     break;
                  }

                  Object element$iv = var128.next();
                  AircraftMountView it = (AircraftMountView)element$iv;
                  int $i$a$_all_AircraftLoadoutZonePlanner$buildSliderOption$quantitySelectable$1 = 0;
                  if (!it.getQuantitySelectable()) {
                     var163 = false;
                     break;
                  }
               }
            }

            boolean quantitySelectable = var163;
            Iterator var133 = unit.getMounts().iterator();
            Comparable var164;
            if (!var133.hasNext()) {
               var164 = null;
            } else {
               AircraftMountView it = (AircraftMountView)var133.next();
               int $i$a$_minOfOrNull_AircraftLoadoutZonePlanner$buildSliderOption$maxCopies$1 = 0;
               Comparable var139 = state.maxCopies(it, store);

               while (var133.hasNext()) {
                  AircraftMountView itx = (AircraftMountView)var133.next();
                  int $i$a$_minOfOrNull_AircraftLoadoutZonePlanner$buildSliderOption$maxCopies$1x = 0;
                  Comparable var145 = state.maxCopies(itx, store);
                  if (var139.compareTo(var145) > 0) {
                     var139 = var145;
                  }
               }

               var164 = var139;
            }

            $i$f$any = (Integer)var164 != null ? (Integer)var164 : 1;
            List var165;
            if (quantitySelectable) {
               var165 = CollectionsKt.toList((Iterable)(new IntRange(1, $i$f$any)));
            } else {
               Integer var166 = store.getFixedRackCount();
               var165 = CollectionsKt.listOf(var166 != null ? var166 : 1);
            }

            List copyLadder = var165;
            Object unitLastValidChoices = null;
            unitLastValidChoices = var95;
            Object unitLastValidCounts = null;
            unitLastValidCounts = workCounts;
            boolean unitAdvanced = false;
            Iterator var146 = copyLadder.iterator();

            while (true) {
               if (var146.hasNext()) {
                  int copies = ((Number)var146.next()).intValue();
                  AircraftLoadoutZonePlanner.PlanOutcome applied = this.applyUnitStep(
                     state,
                     (Map<String, String>)unitLastValidChoices,
                     (Map<String, Integer>)unitLastValidCounts,
                     unit.getMounts(),
                     store,
                     copies,
                     protectedMounts,
                     isTurret,
                     planChange
                  );
                  if (applied instanceof AircraftLoadoutZonePlanner.PlanOutcome.Planned) {
                     unitLastValidChoices = ((AircraftLoadoutZonePlanner.PlanOutcome.Planned)applied).getChoices();
                     unitLastValidCounts = ((AircraftLoadoutZonePlanner.PlanOutcome.Planned)applied).getCounts();
                     unitAdvanced = true;
                     Iterable affected = zoneMounts;
                     int $this$mapTo$iv = 0;

                     for (Object $i$f$mapToxx : affected) {
                        AircraftMountView destination$iv$ivxx = (AircraftMountView)$i$f$mapToxx;
                        int $i$a$_sumOfInt_AircraftLoadoutZonePlanner$buildSliderOption$total$1 = 0;
                        int var160 = Intrinsics.areEqual(unitLastValidChoices.get(destination$iv$ivxx.getId()), store.getId())
                           ? INSTANCE.mountMunitionCount(state, destination$iv$ivxx, store, (Integer)unitLastValidCounts.get(destination$iv$ivxx.getId()))
                           : 0;
                        $this$mapTo$iv += var160;
                     }

                     Iterable $this$filter$ivxx = zoneMounts;
                     int $i$f$filter = 0;
                     var destination$iv$ivxx = new ArrayList();
                     int $i$f$filterToxx = 0;

                     for (Object element$iv$ivxx : $this$filter$ivxx) {
                        AircraftMountView it = (AircraftMountView)element$iv$ivxx;
                        int $i$a$_filter_AircraftLoadoutZonePlanner$buildSliderOption$affected$1 = 0;
                        if (Intrinsics.areEqual(unitLastValidChoices.get(it.getId()), store.getId())) {
                           destination$iv$ivxx.add(element$iv$ivxx);
                        }
                     }

                     var var150 = (Iterable & List)destination$iv$ivxx;
                     var destination$ivx = new LinkedHashSet();
                     int $i$f$mapToxx = 0;

                     for (Object item$iv : var150) {
                        AircraftMountView var158 = (AircraftMountView)item$iv;
                        int $i$a$_mapTo_AircraftLoadoutZonePlanner$buildSliderOption$affected$2 = 0;
                        destination$ivx.add(var158.getId());
                     }

                     LinkedHashSet affectedx = (LinkedHashSet)destination$ivx;
                     AircraftLoadoutZonePlanner.SliderStep var167 = stepsByTotal.putIfAbsent(
                        $this$mapTo$iv,
                        new AircraftLoadoutZonePlanner.SliderStep(
                           $this$mapTo$iv, (Map<String, String>)unitLastValidChoices, (Map<String, Integer>)unitLastValidCounts, affectedx
                        )
                     );
                     continue;
                  }

                  if (!(applied instanceof AircraftLoadoutZonePlanner.PlanOutcome.Refused)) {
                     throw new NoWhenBranchMatchedException();
                  }

                  if (firstRefusalReason == null) {
                     firstRefusalReason = ((AircraftLoadoutZonePlanner.PlanOutcome.Refused)applied).getReason();
                  }

                  topStopReason = ((AircraftLoadoutZonePlanner.PlanOutcome.Refused)applied).getReason();
               }

               if (unitAdvanced) {
                  var95 = (Map)unitLastValidChoices;
                  workCounts = (Map)unitLastValidCounts;
               }
               break;
            }
         }
      }

      Collection var168 = stepsByTotal.values();
      Intrinsics.checkNotNullExpressionValue(var168, "<get-values>(...)");
      Iterable $this$sortedBy$iv = var168;
      int $i$f$sortedBy = 0;
      List orderedSteps = CollectionsKt.sortedWith($this$sortedBy$iv, new AircraftLoadoutZonePlanner$buildSliderOption$$inlined$sortedBy$1());
      int $i$f$indexOfFirst = 0;
      int index$iv = 0;
      Iterator var127 = orderedSteps.iterator();

      while (true) {
         if (!var127.hasNext()) {
            var169 = -1;
            break;
         }

         Object item$iv = var127.next();
         AircraftLoadoutZonePlanner.SliderStep it = (AircraftLoadoutZonePlanner.SliderStep)item$iv;
         int $i$a$_indexOfFirst_AircraftLoadoutZonePlanner$buildSliderOption$currentIdx$1 = 0;
         if (it.getTotal() == currentTotal) {
            var169 = index$iv;
            break;
         }

         index$iv++;
      }

      int currentIdx = RangesKt.coerceAtLeast(var169, 0);
      AircraftLoadoutZonePlanner.SliderStep var170 = (AircraftLoadoutZonePlanner.SliderStep)CollectionsKt.lastOrNull(orderedSteps);
      $i$f$sortedBy = var170 != null ? var170.getTotal() : currentTotal;
      String blockedReason = null;
      String limitReason = null;
      String var119;
      String var124;
      if (orderedSteps.size() <= 1) {
         String var171;
         if (isTurret) {
            var171 = "Fixed turret station · select individual slot to swap";
         } else if (units.isEmpty()) {
            var171 = "No station in " + zone.getLabel() + " accepts " + store.getName();
         } else {
            var171 = firstRefusalReason;
            if (firstRefusalReason == null) {
               if ($i$f$mapTox > 0) {
                  var171 = "Every station that takes this is holding another store";
               } else {
                  var171 = clearRefusalReason;
                  if (clearRefusalReason == null) {
                     var171 = "Cannot adjust " + store.getName() + " in " + zone.getLabel();
                  }
               }
            }
         }

         var119 = var171;
         var124 = null;
      } else {
         var119 = null;
         String var172 = topStopReason;
         if (topStopReason == null) {
            var172 = $i$f$mapTox > 0 ? "Other compatible stations are holding another store" : null;
         }

         var124 = var172;
      }

      return new AircraftLoadoutZonePlanner.SliderOption(
         store, tab, subTab, currentTotal, currentIdx, orderedSteps, $i$f$sortedBy, perUnitMassKg, isTurret, var119, var124
      );
   }

   // $VF: synthetic method
   public static AircraftLoadoutZonePlanner.SliderOption buildSliderOption$default(
      AircraftLoadoutZonePlanner var0,
      AircraftArmamentSnapshot var1,
      AircraftLoadoutZonePlanner.LoadoutZone var2,
      List var3,
      AircraftStoreView var4,
      Function3 var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = (Function3)(
            new Function3<Map<String, ? extends String>, String, String, Map<String, ? extends String>>(var1.getDefinition().getLoadoutRules()) {
               public final Map<String, String> invoke(Map<String, String> p0, String p1, String p2) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  Intrinsics.checkNotNullParameter(p1, "p1");
                  return ((AircraftLoadoutRules)this.receiver).planChange(p0, p1, p2);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1, Object p2, Object p3) {
                  return this.invoke((Map<String, String>)p1, (String)p2, (String)p3);
               }
            }
         );
      }

      return var0.buildSliderOption(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final AircraftLoadoutZonePlanner.ClearZoneResult planClearZone(
      @NotNull AircraftArmamentSnapshot state,
      @NotNull AircraftLoadoutZonePlanner.LoadoutZone zone,
      @NotNull Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(zone, "zone");
      Intrinsics.checkNotNullParameter(planChange, "planChange");
      List zoneMounts = this.mountsInZone(state.getDefinition(), zone);
      Iterable clearable = zoneMounts;
      var destination$iv = new HashSet();
      int $i$f$mapTo = 0;

      for (Object item$iv : clearable) {
         AircraftMountView $i$f$mapNotNull = (AircraftMountView)item$iv;
         int $i$a$_mapTo_AircraftLoadoutZonePlanner$planClearZone$zoneIds$1 = 0;
         destination$iv.add($i$f$mapNotNull.getId());
      }

      HashSet zoneIds = (HashSet)destination$iv;
      Iterable $this$filter$iv = zoneMounts;
      $i$f$mapTo = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftMountView mount = (AircraftMountView)element$iv$iv;
         int $i$a$_filter_AircraftLoadoutZonePlanner$planClearZone$clearable$1 = 0;
         String var10000 = state.getSelections().get(mount.getId());
         boolean var61;
         if (var10000 == null) {
            var61 = false;
         } else {
            String storeId = var10000;
            AircraftStoreView var62 = state.getStores().get(storeId);
            var61 = !Intrinsics.areEqual(var62 != null ? var62.getCategory() : null, "GUN_TURRET");
         }

         if (var61) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List clearablex = (List)destination$iv$iv;
      if (clearablex.isEmpty()) {
         return AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty.INSTANCE;
      } else {
         $this$filter$iv = null;
         Object var41 = state.getSelections();

         for (AircraftMountView mountx : clearablex) {
            if (var41.containsKey(mountx.getId())) {
               AircraftLoadoutZonePlanner.RuleChange res = this.invokePlanChange(state, var41, mountx.getId(), null, planChange);
               if (!(res instanceof AircraftLoadoutZonePlanner.RuleChange.Ok)) {
                  if (res instanceof AircraftLoadoutZonePlanner.RuleChange.Refused) {
                     return new AircraftLoadoutZonePlanner.ClearZoneResult.Refused(((AircraftLoadoutZonePlanner.RuleChange.Refused)res).getReason());
                  }

                  throw new NoWhenBranchMatchedException();
               }

               var41 = ((AircraftLoadoutZonePlanner.RuleChange.Ok)res).getChoices();
            }
         }

         AircraftLoadoutZonePlanner.CountsResult norm = this.normalizeCounts(state, var41, state.getCounts());
         if (norm instanceof AircraftLoadoutZonePlanner.CountsResult.Ok) {
            Map var44 = ((AircraftLoadoutZonePlanner.CountsResult.Ok)norm).getCounts();
            String var47 = (String)CollectionsKt.firstOrNull(state.loadoutErrors(var41, var44));
            if (var47 != null) {
               int $i$a$_let_AircraftLoadoutZonePlanner$planClearZone$2 = 0;
               return new AircraftLoadoutZonePlanner.ClearZoneResult.Refused(var47);
            } else {
               Iterable $this$mapNotNull$iv = state.getDefinition().getMounts();
               $i$f$filterTo = 0;
               var destination$iv$ivx = new ArrayList();
               int $i$f$mapNotNullTo = 0;
               int $i$f$forEach = 0;

               for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                  int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                  AircraftMountView mountxx = (AircraftMountView)element$iv$iv$iv;
                  int $i$a$_mapNotNull_AircraftLoadoutZonePlanner$planClearZone$outsideChanges$1 = 0;
                  AircraftLoadoutZonePlanner.OutsideChange var63;
                  if (zoneIds.contains(mountxx.getId())) {
                     var63 = null;
                  } else {
                     String before = state.getSelections().get(mountxx.getId());
                     String after = (String)var41.get(mountxx.getId());
                     if (Intrinsics.areEqual(before, after)) {
                        var63 = null;
                     } else {
                        AircraftMountView var64 = mountxx;
                        AircraftStoreView var10001;
                        if (before != null) {
                           Map var26 = state.getStores();
                           int $i$a$_let_AircraftLoadoutZonePlanner$planClearZone$outsideChanges$1$1 = 0;
                           var10001 = (AircraftStoreView)var26.get(before);
                           var64 = mountxx;
                        } else {
                           var10001 = null;
                        }

                        AircraftStoreView var10002;
                        if (after != null) {
                           Map var59 = state.getStores();
                           AircraftStoreView var30 = var10001;
                           AircraftMountView var28 = var64;
                           int $i$a$_let_AircraftLoadoutZonePlanner$planClearZone$outsideChanges$1$2 = 0;
                           AircraftStoreView var31 = (AircraftStoreView)var59.get(after);
                           var64 = var28;
                           var10001 = var30;
                           var10002 = var31;
                        } else {
                           var10002 = null;
                        }

                        AircraftStoreView var35 = var10002;
                        AircraftStoreView var36 = var10001;
                        AircraftMountView var37 = var64;
                        var63 = new AircraftLoadoutZonePlanner.OutsideChange(var37, var36, var35);
                     }
                  }

                  if (var63 != null) {
                     Object it$iv$iv = var63;
                     int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                     destination$iv$ivx.add(it$iv$iv);
                  }
               }

               List outsideChanges = (List)destination$iv$ivx;
               return new AircraftLoadoutZonePlanner.ClearZoneResult.Planned(var41, var44, outsideChanges);
            }
         } else if (norm instanceof AircraftLoadoutZonePlanner.CountsResult.Refused) {
            return new AircraftLoadoutZonePlanner.ClearZoneResult.Refused(((AircraftLoadoutZonePlanner.CountsResult.Refused)norm).getReason());
         } else {
            throw new NoWhenBranchMatchedException();
         }
      }
   }

   // $VF: synthetic method
   public static AircraftLoadoutZonePlanner.ClearZoneResult planClearZone$default(
      AircraftLoadoutZonePlanner var0, AircraftArmamentSnapshot var1, AircraftLoadoutZonePlanner.LoadoutZone var2, Function3 var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = (Function3)(
            new Function3<Map<String, ? extends String>, String, String, Map<String, ? extends String>>(var1.getDefinition().getLoadoutRules()) {
               public final Map<String, String> invoke(Map<String, String> p0, String p1, String p2) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  Intrinsics.checkNotNullParameter(p1, "p1");
                  return ((AircraftLoadoutRules)this.receiver).planChange(p0, p1, p2);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1, Object p2, Object p3) {
                  return this.invoke((Map<String, String>)p1, (String)p2, (String)p3);
               }
            }
         );
      }

      return var0.planClearZone(var1, var2, var3);
   }

   private final AircraftLoadoutZonePlanner.RuleChange invokePlanChange(
      AircraftArmamentSnapshot state,
      Map<String, String> current,
      String mountId,
      String storeId,
      Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      AircraftLoadoutZonePlanner.RuleChange var6;
      try {
         var6 = new AircraftLoadoutZonePlanner.RuleChange.Ok((Map<String, String>)planChange.invoke(current, mountId, storeId));
      } catch (IllegalArgumentException var16) {
         Iterable $this$firstOrNull$iv = state.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator it = $this$firstOrNull$iv.iterator();

         Object var22;
         while (true) {
            if (!it.hasNext()) {
               var22 = null;
               break;
            }

            Object element$iv = it.next();
            AircraftMountView itx = (AircraftMountView)element$iv;
            int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$invokePlanChange$stationName$1 = 0;
            if (Intrinsics.areEqual(itx.getId(), mountId)) {
               var22 = (AircraftMountView)element$iv;
               break;
            }
         }

         label55: {
            var22 = var22;
            if (var22 != null) {
               var22 = var22.getName();
               if (var22 != null) {
                  break label55;
               }
            }

            var22 = mountId;
         }

         label50: {
            String stationName = (String)var22;
            String var25 = var16.getMessage();
            if (var25 != null) {
               String var19 = var25;
               int $i$a$_takeIf_AircraftLoadoutZonePlanner$invokePlanChange$1 = 0;
               var26 = !StringsKt.isBlank(var19) ? var19 : null;
               if (var26 != null) {
                  break label50;
               }
            }

            var26 = "Loadout rule refused change on " + stationName;
         }

         String var15 = var26;
         var6 = new AircraftLoadoutZonePlanner.RuleChange.Refused(var15);
      } catch (Exception var17) {
         String var10000 = state.getDefinition().getName();
         String var10002 = storeId;
         if (storeId == null) {
            var10002 = "<empty>";
         }

         String key = var10000 + "|" + mountId + "|" + var10002;
         if (loggedPlannerBugs.add(key)) {
            Logger var21 = Mod.LOGGER;
            var10002 = state.getDefinition().getName();
            String var10004 = storeId;
            if (storeId == null) {
               var10004 = "<empty>";
            }

            var21.error("Aircraft loadout planner failed for aircraft '{}' mount '{}' store '{}'", var10002, mountId, var10004, var17);
         }

         var6 = new AircraftLoadoutZonePlanner.RuleChange.Refused("Planner error, see log");
      }

      return var6;
   }

   private final List<AircraftLoadoutZonePlanner.LoadUnit> buildLoadUnits(
      AircraftLoadoutZonePlanner.LoadoutZone zone, List<? extends AircraftMountView> zoneMounts, AircraftStoreView store, Set<String> loadedIds
   ) {
      Iterable $this$associateBy$iv = zoneMounts;
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         AircraftMountView avgAbsX = (AircraftMountView)element$iv$iv;
         int $i$a$_associateBy_AircraftLoadoutZonePlanner$buildLoadUnits$byId$1 = 0;
         destination$iv$iv.put(avgAbsX.getId(), element$iv$iv);
      }

      Map byId = destination$iv$iv;
      HashSet visited = new HashSet();
      ArrayList units = new ArrayList();
      boolean outboardFirst = zone == AircraftLoadoutZonePlanner.LoadoutZone.WINGS && Intrinsics.areEqual(store.getCategory(), "AIR_TO_AIR");

      for (AircraftMountView mount : zoneMounts) {
         if (!visited.contains(mount.getId()) && mount.getAllowed().contains(store.getId())) {
            AircraftMountView var10000;
            if (!mount.getInternal() && !store.getOneSided() && mount.getMirror() != null) {
               var10000 = (AircraftMountView)byId.get(mount.getMirror());
               if (var10000 == null) {
                  var10000 = null;
               } else {
                  AircraftMountView var37 = var10000;
                  int $i$a$_takeIf_AircraftLoadoutZonePlanner$buildLoadUnits$mirror$1 = 0;
                  var10000 = !visited.contains(var37.getId())
                        && Intrinsics.areEqual(var37.getMirror(), mount.getId())
                        && var37.getAllowed().contains(store.getId())
                     ? var37
                     : null;
               }
            } else {
               var10000 = null;
            }

            AircraftMountView mirror = var10000;
            List var79;
            if (mirror != null) {
               visited.add(mount.getId());
               visited.add(mirror.getId());
               AircraftMountView[] var38 = new AircraftMountView[]{mount, mirror};
               var79 = CollectionsKt.listOf(var38);
            } else {
               visited.add(mount.getId());
               var79 = CollectionsKt.listOf(mount);
            }

            List group = var79;
            var $this$any$iv = group;
            int $i$f$any = 0;
            boolean var80;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var80 = false;
            } else {
               Iterator avgZ = $this$any$iv.iterator();

               while (true) {
                  if (!avgZ.hasNext()) {
                     var80 = false;
                     break;
                  }

                  Object element$iv = avgZ.next();
                  AircraftMountView it = (AircraftMountView)element$iv;
                  int $i$a$_any_AircraftLoadoutZonePlanner$buildLoadUnits$wasLoaded$1 = 0;
                  if (loadedIds.contains(it.getId())) {
                     var80 = true;
                     break;
                  }
               }
            }

            boolean wasLoaded = var80;
            Iterable $this$flatMap$iv = group;
            int $i$f$flatMap = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$flatMapTo = 0;

            for (Object element$iv$iv : $this$flatMap$iv) {
               AircraftMountView it = (AircraftMountView)element$iv$iv;
               int $i$a$_flatMap_AircraftLoadoutZonePlanner$buildLoadUnits$avgAbsX$1 = 0;
               Iterable list$iv$iv = it.getPositions();
               CollectionsKt.addAll(destination$iv$ivx, list$iv$iv);
            }

            $this$flatMap$iv = (Iterable & List)destination$iv$ivx;
            $i$f$flatMap = 0;
            destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$flatMap$iv, 10));
            $i$f$flatMapTo = 0;

            for (Object item$iv$iv : $this$flatMap$iv) {
               Vec3 var69 = (Vec3)item$iv$iv;
               int $i$a$_map_AircraftLoadoutZonePlanner$buildLoadUnits$avgAbsX$2 = 0;
               destination$iv$ivx.add(Math.abs(var69.x));
            }

            double avgAbsX = CollectionsKt.averageOfDouble((Iterable & List)destination$iv$ivx);
            Iterable $this$flatMap$ivx = group;
            int $i$f$flatMapx = 0;
            var destination$iv$ivxx = new ArrayList();
            int $i$f$flatMapTox = 0;

            for (Object element$iv$iv : $this$flatMap$ivx) {
               AircraftMountView it = (AircraftMountView)element$iv$iv;
               int $i$a$_flatMap_AircraftLoadoutZonePlanner$buildLoadUnits$avgZ$1 = 0;
               Iterable list$iv$iv = it.getPositions();
               CollectionsKt.addAll(destination$iv$ivxx, list$iv$iv);
            }

            $this$flatMap$ivx = (Iterable & List)destination$iv$ivxx;
            int $i$f$map = 0;
            destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$flatMap$ivx, 10));
            $i$f$flatMapTox = 0;

            for (Object item$iv$iv : $this$flatMap$ivx) {
               Vec3 var76 = (Vec3)item$iv$iv;
               int $i$a$_map_AircraftLoadoutZonePlanner$buildLoadUnits$avgZ$2 = 0;
               destination$iv$ivxx.add(var76.z);
            }

            double avgZ = CollectionsKt.averageOfDouble((Iterable & List)destination$iv$ivxx);
            units.add(new AircraftLoadoutZonePlanner.LoadUnit(group, wasLoaded, avgAbsX, avgZ, ((AircraftMountView)CollectionsKt.first(group)).getId()));
         }
      }

      Comparator base = new AircraftLoadoutZonePlanner$buildLoadUnits$$inlined$compareByDescending$1();
      int $i$a$_let_AircraftLoadoutZonePlanner$buildLoadUnits$comparator$2 = 0;
      Comparator var81;
      if (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) {
         Comparator var40 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$1(base);
         var40 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$1(var40);
         var81 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$2(var40);
      } else if (outboardFirst) {
         Comparator var42 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$2(base);
         var42 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$3(var42);
         var81 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$3(var42);
      } else {
         Comparator var44 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$4(base);
         var44 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$4(var44);
         var81 = new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$5(var44);
      }

      Comparator comparator = var81;
      return CollectionsKt.sortedWith(units, comparator);
   }

   private final AircraftLoadoutZonePlanner.PlanOutcome clearMountsIfSafe(
      AircraftArmamentSnapshot state,
      List<String> mountIds,
      Map<String, String> var3,
      Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Map choices = state.getSelections();

      for (String id : mountIds) {
         if (choices.containsKey(id)) {
            AircraftLoadoutZonePlanner.RuleChange res = this.invokePlanChange(state, choices, id, null, planChange);
            if (!(res instanceof AircraftLoadoutZonePlanner.RuleChange.Ok)) {
               if (res instanceof AircraftLoadoutZonePlanner.RuleChange.Refused) {
                  return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(((AircraftLoadoutZonePlanner.RuleChange.Refused)res).getReason());
               }

               throw new NoWhenBranchMatchedException();
            }

            choices = ((AircraftLoadoutZonePlanner.RuleChange.Ok)res).getChoices();
         }
      }

      String var11 = this.protectedConflictReason(state, protectedVal, choices);
      if (var11 != null) {
         int $i$a$_let_AircraftLoadoutZonePlanner$clearMountsIfSafe$1 = 0;
         return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(var11);
      } else {
         AircraftLoadoutZonePlanner.CountsResult norm = this.normalizeCounts(state, choices, state.getCounts());
         if (norm instanceof AircraftLoadoutZonePlanner.CountsResult.Ok) {
            Map var12 = ((AircraftLoadoutZonePlanner.CountsResult.Ok)norm).getCounts();
            String var14 = (String)CollectionsKt.firstOrNull(state.loadoutErrors(choices, var12));
            if (var14 != null) {
               int $i$a$_let_AircraftLoadoutZonePlanner$clearMountsIfSafe$2 = 0;
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(var14);
            } else {
               return new AircraftLoadoutZonePlanner.PlanOutcome.Planned(choices, var12);
            }
         } else if (norm instanceof AircraftLoadoutZonePlanner.CountsResult.Refused) {
            return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(((AircraftLoadoutZonePlanner.CountsResult.Refused)norm).getReason());
         } else {
            throw new NoWhenBranchMatchedException();
         }
      }
   }

   private final AircraftLoadoutZonePlanner.PlanOutcome applyUnitStep(
      AircraftArmamentSnapshot state,
      Map<String, String> currentChoices,
      Map<String, Integer> currentCounts,
      List<? extends AircraftMountView> mounts,
      AircraftStoreView store,
      int copies,
      Map<String, String> var7,
      boolean isTurret,
      Function3<? super Map<String, String>, ? super String, ? super String, ? extends Map<String, String>> planChange
   ) {
      Object choices = null;
      choices = currentChoices;

      for (AircraftMountView m : mounts) {
         AircraftLoadoutZonePlanner.RuleChange res = this.invokePlanChange(state, (Map<String, String>)choices, m.getId(), store.getId(), planChange);
         if (!(res instanceof AircraftLoadoutZonePlanner.RuleChange.Ok)) {
            if (res instanceof AircraftLoadoutZonePlanner.RuleChange.Refused) {
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(((AircraftLoadoutZonePlanner.RuleChange.Refused)res).getReason());
            }

            throw new NoWhenBranchMatchedException();
         }

         choices = ((AircraftLoadoutZonePlanner.RuleChange.Ok)res).getChoices();
      }

      Iterable $this$firstOrNull$iv = mounts;
      int $i$f$firstOrNull = 0;
      Iterator it = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (it.hasNext()) {
            Object element$iv = it.next();
            AircraftMountView itx = (AircraftMountView)element$iv;
            int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$applyUnitStep$1 = 0;
            if (Intrinsics.areEqual(choices.get(itx.getId()), store.getId())) {
               continue;
            }

            var10000 = (Integer)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      AircraftMountView var27 = (AircraftMountView)var10000;
      if (var27 != null) {
         int $i$a$_let_AircraftLoadoutZonePlanner$applyUnitStep$2 = 0;
         return new AircraftLoadoutZonePlanner.PlanOutcome.Refused("Loadout rules prevent keeping " + store.getName() + " on " + var27.getName());
      } else {
         if (!isTurret) {
            String var28 = this.protectedConflictReason(state, protectedVal, (Map<String, String>)choices);
            if (var28 != null) {
               int $i$a$_let_AircraftLoadoutZonePlanner$applyUnitStep$3 = 0;
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(var28);
            }
         }

         LinkedHashMap nextCounts = new LinkedHashMap();

         for (Entry var34 : choices.entrySet()) {
            String id = (String)var34.getKey();
            String chosen = (String)var34.getValue();
            Iterable $this$firstOrNull$ivx = state.getDefinition().getMounts();
            int $i$f$firstOrNullx = 0;
            Iterator kept = $this$firstOrNull$ivx.iterator();

            while (true) {
               if (!kept.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = kept.next();
               AircraftMountView itx = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$applyUnitStep$station$1 = 0;
               if (Intrinsics.areEqual(itx.getId(), id)) {
                  var10000 = element$iv;
                  break;
               }
            }

            var10000 = (AircraftMountView)var10000;
            if ((AircraftMountView)var10000 == null) {
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused("Unknown station " + id);
            }

            AircraftMountView station = (AircraftMountView)var10000;
            var10000 = state.getStores().get(chosen);
            if (var10000 == null) {
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused("Store " + chosen + " is unavailable for " + station.getName());
            }

            AircraftStoreView fitted = (AircraftStoreView)var10000;
            if (!station.getAllowed().contains(chosen)) {
               return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(fitted.getName() + " is not approved for " + station.getName());
            }

            int max = state.maxCopies(station, fitted);
            var $this$any$iv = mounts;
            int $i$f$any = 0;
            boolean var53;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var53 = false;
            } else {
               Iterator var48 = $this$any$iv.iterator();

               while (true) {
                  if (!var48.hasNext()) {
                     var53 = false;
                     break;
                  }

                  Object element$iv = var48.next();
                  AircraftMountView itx = (AircraftMountView)element$iv;
                  int $i$a$_any_AircraftLoadoutZonePlanner$applyUnitStep$count$1 = 0;
                  if (Intrinsics.areEqual(itx.getId(), id)) {
                     var53 = true;
                     break;
                  }
               }
            }

            int var54;
            if (var53) {
               if (1 <= copies ? copies > max : true) {
                  return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(copies + " exceeds the limit of " + max + " on " + station.getName());
               }

               var54 = copies;
            } else {
               var10000 = (Integer)currentCounts.get(id);
               if (var10000 != null) {
                  var54 = var10000;
               } else {
                  Integer var57 = state.getCounts().get(id);
                  if (var57 != null) {
                     var54 = var57;
                  } else if (station.getInternal()) {
                     var54 = 1;
                  } else {
                     var57 = fitted.getFixedRackCount();
                     var54 = var57 != null ? var57 : 1;
                  }
               }

               int keptx = var54;
               if (1 <= keptx ? keptx > max : true) {
                  return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(keptx + " exceeds the limit of " + max + " on " + station.getName());
               }

               var54 = keptx;
            }

            $i$f$firstOrNullx = var54;
            Integer var47 = $i$f$firstOrNullx;
            nextCounts.put(id, var47);
         }

         String var32 = (String)CollectionsKt.firstOrNull(state.loadoutErrors((Map<String, String>)choices, nextCounts));
         if (var32 != null) {
            int $i$a$_let_AircraftLoadoutZonePlanner$applyUnitStep$4 = 0;
            return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(var32);
         } else {
            return new AircraftLoadoutZonePlanner.PlanOutcome.Planned((Map<String, String>)choices, nextCounts);
         }
      }
   }

   private final String protectedConflictReason(AircraftArmamentSnapshot state, Map<String, String> var2, Map<String, String> proposed) {
      for (Entry var5 : protectedVal.entrySet()) {
         String id = (String)var5.getKey();
         String expectedStoreId = (String)var5.getValue();
         if (!Intrinsics.areEqual(proposed.get(id), expectedStoreId)) {
            Iterable $this$firstOrNull$iv = state.getDefinition().getMounts();
            int $i$f$firstOrNull = 0;
            Iterator var12 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var12.hasNext()) {
                  Object element$iv = var12.next();
                  AircraftMountView it = (AircraftMountView)element$iv;
                  int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$protectedConflictReason$stationName$1 = 0;
                  if (!Intrinsics.areEqual(it.getId(), id)) {
                     continue;
                  }

                  var10000 = (AircraftMountView)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            label29: {
               var10000 = var10000;
               if (var10000 != null) {
                  var10000 = var10000.getName();
                  if (var10000 != null) {
                     break label29;
                  }
               }

               var10000 = id;
            }

            String stationName;
            label24: {
               stationName = (String)var10000;
               AircraftStoreView var18 = state.getStores().get(expectedStoreId);
               if (var18 != null) {
                  var19 = var18.getName();
                  if (var19 != null) {
                     break label24;
                  }
               }

               var19 = expectedStoreId;
            }

            String storeName = var19;
            return "Would change " + stationName + ", which holds " + storeName;
         }
      }

      return null;
   }

   private final AircraftLoadoutZonePlanner.CountsResult normalizeCounts(
      AircraftArmamentSnapshot state, Map<String, String> choices, Map<String, Integer> sourceCounts
   ) {
      LinkedHashMap out = new LinkedHashMap();

      for (Entry var6 : choices.entrySet()) {
         String id = (String)var6.getKey();
         String chosen = (String)var6.getValue();
         Iterable $this$firstOrNull$iv = state.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator var13 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (!var13.hasNext()) {
               var10000 = null;
               break;
            }

            Object element$iv = var13.next();
            AircraftMountView it = (AircraftMountView)element$iv;
            int $i$a$_firstOrNull_AircraftLoadoutZonePlanner$normalizeCounts$station$1 = 0;
            if (Intrinsics.areEqual(it.getId(), id)) {
               var10000 = (Integer)element$iv;
               break;
            }
         }

         var10000 = (AircraftMountView)var10000;
         if ((AircraftMountView)var10000 == null) {
            return new AircraftLoadoutZonePlanner.CountsResult.Refused("Unknown station " + id);
         }

         AircraftMountView station = (AircraftMountView)var10000;
         var10000 = state.getStores().get(chosen);
         if (var10000 == null) {
            return new AircraftLoadoutZonePlanner.CountsResult.Refused("Store " + chosen + " is unavailable for " + station.getName());
         }

         AircraftStoreView fitted = (AircraftStoreView)var10000;
         if (!station.getAllowed().contains(chosen)) {
            return new AircraftLoadoutZonePlanner.CountsResult.Refused(fitted.getName() + " is not approved for " + station.getName());
         }

         int max = state.maxCopies(station, fitted);
         var10000 = (Integer)sourceCounts.get(id);
         int var23;
         if (var10000 != null) {
            var23 = var10000;
         } else if (station.getInternal()) {
            var23 = 1;
         } else {
            Integer var24 = fitted.getFixedRackCount();
            var23 = var24 != null ? var24 : 1;
         }

         $i$f$firstOrNull = var23;
         if (1 <= $i$f$firstOrNull ? $i$f$firstOrNull > max : true) {
            return new AircraftLoadoutZonePlanner.CountsResult.Refused($i$f$firstOrNull + " exceeds the limit of " + max + " on " + station.getName());
         }

         Integer var19 = $i$f$firstOrNull;
         out.put(id, var19);
      }

      return new AircraftLoadoutZonePlanner.CountsResult.Ok(out);
   }

   static {
      KeySetView var10000 = ConcurrentHashMap.newKeySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "newKeySet(...)");
      loggedPlannerBugs = var10000;
      String[] var0 = new String[]{"GUN_POD", "GUN_TURRET", "TARGETING_POD", "ECM_POD", "ELECTRONIC_SUPPORT", "FUEL_TANK", "VISUAL_ONLY"};
      SINGLE_ITEM_CATEGORIES = SetsKt.setOf(var0);
      var0 = new String[]{"wingtip", "wing", "stub", "outboard", "outer_wing", "mid_wing", "inner_wing"};
      WING_KEYWORDS = CollectionsKt.listOf(var0);
      var0 = new String[]{
         "intake", "cheek", "nacelle", "tunnel", "conformal", "cft", "fuselage", "belly", "ventral", "chin", "turret", "sniper", "hts", "centre", "center"
      };
      FUSELAGE_KEYWORDS = CollectionsKt.listOf(var0);
      var0 = new String[]{"wing", "tip", "pylon", "outboard", "inboard", "mid", "inner", "outer", "stub", "glove", "rail"};
      NON_FUSELAGE_NEAR_HINTS = CollectionsKt.listOf(var0);
   }

      public static final class AffordableCap {
      private final int maxIndex;
      @Nullable
      private final String blockedReason;

      public AffordableCap(int maxIndex, @Nullable String blockedReason) {
         this.maxIndex = maxIndex;
         this.blockedReason = blockedReason;
      }

      public final int getMaxIndex() {
         return this.maxIndex;
      }

      @Nullable
      public final String getBlockedReason() {
         return this.blockedReason;
      }

      public final int component1() {
         return this.maxIndex;
      }

      @Nullable
      public final String component2() {
         return this.blockedReason;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.AffordableCap copy(int maxIndex, @Nullable String blockedReason) {
         return new AircraftLoadoutZonePlanner.AffordableCap(maxIndex, blockedReason);
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.AffordableCap copy$default(
         AircraftLoadoutZonePlanner.AffordableCap var0, int var1, String var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.maxIndex;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.blockedReason;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "AffordableCap(maxIndex=" + this.maxIndex + ", blockedReason=" + this.blockedReason + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.maxIndex);
         return result * 31 + (this.blockedReason == null ? 0 : this.blockedReason.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.AffordableCap var2)) {
            return false;
         } else {
            return this.maxIndex != var2.maxIndex ? false : Intrinsics.areEqual(this.blockedReason, var2.blockedReason);
         }
      }
   }

      public abstract static sealed class ClearZoneResult
      permits AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty,
      AircraftLoadoutZonePlanner.ClearZoneResult.Planned,
      AircraftLoadoutZonePlanner.ClearZoneResult.Refused {
      private ClearZoneResult() {
      }

      // $VF: synthetic method
      public ClearZoneResult(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class AlreadyEmpty extends AircraftLoadoutZonePlanner.ClearZoneResult {
         @NotNull
         public static final AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty INSTANCE = new AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty();

         private AlreadyEmpty() {
            super(null);
         }
      }

            public static final class Planned extends AircraftLoadoutZonePlanner.ClearZoneResult {
         @NotNull
         private final Map<String, String> choices;
         @NotNull
         private final Map<String, Integer> counts;
         @NotNull
         private final List<AircraftLoadoutZonePlanner.OutsideChange> outsideChanges;

         public Planned(
            @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull List<AircraftLoadoutZonePlanner.OutsideChange> outsideChanges
         ) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            Intrinsics.checkNotNullParameter(counts, "counts");
            Intrinsics.checkNotNullParameter(outsideChanges, "outsideChanges");
            super(null);
            this.choices = choices;
            this.counts = counts;
            this.outsideChanges = outsideChanges;
         }

         @NotNull
         public final Map<String, String> getChoices() {
            return this.choices;
         }

         @NotNull
         public final Map<String, Integer> getCounts() {
            return this.counts;
         }

         @NotNull
         public final List<AircraftLoadoutZonePlanner.OutsideChange> getOutsideChanges() {
            return this.outsideChanges;
         }

         @NotNull
         public final Map<String, String> component1() {
            return this.choices;
         }

         @NotNull
         public final Map<String, Integer> component2() {
            return this.counts;
         }

         @NotNull
         public final List<AircraftLoadoutZonePlanner.OutsideChange> component3() {
            return this.outsideChanges;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.ClearZoneResult.Planned copy(
            @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull List<AircraftLoadoutZonePlanner.OutsideChange> outsideChanges
         ) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            Intrinsics.checkNotNullParameter(counts, "counts");
            Intrinsics.checkNotNullParameter(outsideChanges, "outsideChanges");
            return new AircraftLoadoutZonePlanner.ClearZoneResult.Planned(choices, counts, outsideChanges);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.ClearZoneResult.Planned copy$default(
            AircraftLoadoutZonePlanner.ClearZoneResult.Planned var0, Map var1, Map var2, List var3, int var4, Object var5
         ) {
            if ((var4 & 1) != 0) {
               var1 = var0.choices;
            }

            if ((var4 & 2) != 0) {
               var2 = var0.counts;
            }

            if ((var4 & 4) != 0) {
               var3 = var0.outsideChanges;
            }

            return var0.copy(var1, var2, var3);
         }

         @NotNull
         @Override
         public String toString() {
            return "Planned(choices=" + this.choices + ", counts=" + this.counts + ", outsideChanges=" + this.outsideChanges + ")";
         }

         @Override
         public int hashCode() {
            int result = this.choices.hashCode();
            result = result * 31 + this.counts.hashCode();
            return result * 31 + this.outsideChanges.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Planned var2)) {
               return false;
            } else if (!Intrinsics.areEqual(this.choices, var2.choices)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.counts, var2.counts) ? false : Intrinsics.areEqual(this.outsideChanges, var2.outsideChanges);
            }
         }
      }

            public static final class Refused extends AircraftLoadoutZonePlanner.ClearZoneResult {
         @NotNull
         private final String reason;

         public Refused(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.ClearZoneResult.Refused copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.ClearZoneResult.Refused(reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.ClearZoneResult.Refused copy$default(
            AircraftLoadoutZonePlanner.ClearZoneResult.Refused var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Refused(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Refused var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }

      private abstract static sealed class CountsResult permits AircraftLoadoutZonePlanner.CountsResult.Ok, AircraftLoadoutZonePlanner.CountsResult.Refused {
      private CountsResult() {
      }

      // $VF: synthetic method
      public CountsResult(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Ok extends AircraftLoadoutZonePlanner.CountsResult {
         @NotNull
         private final Map<String, Integer> counts;

         public Ok(@NotNull Map<String, Integer> counts) {
            Intrinsics.checkNotNullParameter(counts, "counts");
            super(null);
            this.counts = counts;
         }

         @NotNull
         public final Map<String, Integer> getCounts() {
            return this.counts;
         }

         @NotNull
         public final Map<String, Integer> component1() {
            return this.counts;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.CountsResult.Ok copy(@NotNull Map<String, Integer> counts) {
            Intrinsics.checkNotNullParameter(counts, "counts");
            return new AircraftLoadoutZonePlanner.CountsResult.Ok(counts);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.CountsResult.Ok copy$default(AircraftLoadoutZonePlanner.CountsResult.Ok var0, Map var1, int var2, Object var3) {
            if ((var2 & 1) != 0) {
               var1 = var0.counts;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Ok(counts=" + this.counts + ")";
         }

         @Override
         public int hashCode() {
            return this.counts.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.CountsResult.Ok var2) ? false : Intrinsics.areEqual(this.counts, var2.counts);
            }
         }
      }

            public static final class Refused extends AircraftLoadoutZonePlanner.CountsResult {
         @NotNull
         private final String reason;

         public Refused(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.CountsResult.Refused copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.CountsResult.Refused(reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.CountsResult.Refused copy$default(
            AircraftLoadoutZonePlanner.CountsResult.Refused var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Refused(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.CountsResult.Refused var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }

      private static final class LoadUnit {
      @NotNull
      private final List<AircraftMountView> mounts;
      private final boolean priorityWasLoaded;
      private final double radialX;
      private final double zCoord;
      @NotNull
      private final String idKey;

      public LoadUnit(@NotNull List<? extends AircraftMountView> mounts, boolean priorityWasLoaded, double radialX, double zCoord, @NotNull String idKey) {
         Intrinsics.checkNotNullParameter(mounts, "mounts");
         Intrinsics.checkNotNullParameter(idKey, "idKey");
         super();
         this.mounts = mounts;
         this.priorityWasLoaded = priorityWasLoaded;
         this.radialX = radialX;
         this.zCoord = zCoord;
         this.idKey = idKey;
      }

      @NotNull
      public final List<AircraftMountView> getMounts() {
         return this.mounts;
      }

      public final boolean getPriorityWasLoaded() {
         return this.priorityWasLoaded;
      }

      public final double getRadialX() {
         return this.radialX;
      }

      public final double getZCoord() {
         return this.zCoord;
      }

      @NotNull
      public final String getIdKey() {
         return this.idKey;
      }

      @NotNull
      public final List<AircraftMountView> component1() {
         return this.mounts;
      }

      public final boolean component2() {
         return this.priorityWasLoaded;
      }

      public final double component3() {
         return this.radialX;
      }

      public final double component4() {
         return this.zCoord;
      }

      @NotNull
      public final String component5() {
         return this.idKey;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.LoadUnit copy(
         @NotNull List<? extends AircraftMountView> mounts, boolean priorityWasLoaded, double radialX, double zCoord, @NotNull String idKey
      ) {
         Intrinsics.checkNotNullParameter(mounts, "mounts");
         Intrinsics.checkNotNullParameter(idKey, "idKey");
         return new AircraftLoadoutZonePlanner.LoadUnit(mounts, priorityWasLoaded, radialX, zCoord, idKey);
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.LoadUnit copy$default(
         AircraftLoadoutZonePlanner.LoadUnit var0, List var1, boolean var2, double var3, double var5, String var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.mounts;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.priorityWasLoaded;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.radialX;
         }

         if ((var8 & 8) != 0) {
            var5 = var0.zCoord;
         }

         if ((var8 & 16) != 0) {
            var7 = var0.idKey;
         }

         return var0.copy(var1, var2, var3, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "LoadUnit(mounts="
            + this.mounts
            + ", priorityWasLoaded="
            + this.priorityWasLoaded
            + ", radialX="
            + this.radialX
            + ", zCoord="
            + this.zCoord
            + ", idKey="
            + this.idKey
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mounts.hashCode();
         result = result * 31 + Boolean.hashCode(this.priorityWasLoaded);
         result = result * 31 + Double.hashCode(this.radialX);
         result = result * 31 + Double.hashCode(this.zCoord);
         return result * 31 + this.idKey.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.LoadUnit var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mounts, var2.mounts)) {
            return false;
         } else if (this.priorityWasLoaded != var2.priorityWasLoaded) {
            return false;
         } else if (Double.compare(this.radialX, var2.radialX) != 0) {
            return false;
         } else {
            return Double.compare(this.zCoord, var2.zCoord) != 0 ? false : Intrinsics.areEqual(this.idKey, var2.idKey);
         }
      }
   }

      public static enum LoadoutZone {
      WINGS("Wings"),
      FUSELAGE("Fuselage"),
      BOMB_BAY("Bomb Bay");

      @NotNull
      private final String label;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      private LoadoutZone(String label) {
         this.label = label;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public static EnumEntries<AircraftLoadoutZonePlanner.LoadoutZone> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftLoadoutZonePlanner.LoadoutZone[] $values() {
         return new AircraftLoadoutZonePlanner.LoadoutZone[]{WINGS, FUSELAGE, BOMB_BAY};
      }
   }

      public abstract static sealed class MirrorOutcome
      permits AircraftLoadoutZonePlanner.MirrorOutcome.BothSides,
      AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror,
      AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice,
      AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced {
      private MirrorOutcome() {
      }

      // $VF: synthetic method
      public MirrorOutcome(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class BothSides extends AircraftLoadoutZonePlanner.MirrorOutcome {
         @NotNull
         private final AircraftMountView mirror;
         @NotNull
         private final Map<String, String> choices;

         public BothSides(@NotNull AircraftMountView mirror, @NotNull Map<String, String> choices) {
            Intrinsics.checkNotNullParameter(mirror, "mirror");
            Intrinsics.checkNotNullParameter(choices, "choices");
            super(null);
            this.mirror = mirror;
            this.choices = choices;
         }

         @NotNull
         public final AircraftMountView getMirror() {
            return this.mirror;
         }

         @NotNull
         public final Map<String, String> getChoices() {
            return this.choices;
         }

         @NotNull
         public final AircraftMountView component1() {
            return this.mirror;
         }

         @NotNull
         public final Map<String, String> component2() {
            return this.choices;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.MirrorOutcome.BothSides copy(@NotNull AircraftMountView mirror, @NotNull Map<String, String> choices) {
            Intrinsics.checkNotNullParameter(mirror, "mirror");
            Intrinsics.checkNotNullParameter(choices, "choices");
            return new AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(mirror, choices);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.MirrorOutcome.BothSides copy$default(
            AircraftLoadoutZonePlanner.MirrorOutcome.BothSides var0, AircraftMountView var1, Map var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.mirror;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.choices;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "BothSides(mirror=" + this.mirror + ", choices=" + this.choices + ")";
         }

         @Override
         public int hashCode() {
            int result = this.mirror.hashCode();
            return result * 31 + this.choices.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftLoadoutZonePlanner.MirrorOutcome.BothSides var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.mirror, var2.mirror) ? false : Intrinsics.areEqual(this.choices, var2.choices);
            }
         }
      }

            public static final class NoMirror extends AircraftLoadoutZonePlanner.MirrorOutcome {
         @NotNull
         public static final AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror INSTANCE = new AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror();

         private NoMirror() {
            super(null);
         }
      }

            public static final class OneSideByChoice extends AircraftLoadoutZonePlanner.MirrorOutcome {
         @NotNull
         private final String reason;
         private final boolean shiftHeld;

         public OneSideByChoice(@NotNull String reason, boolean shiftHeld) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
            this.shiftHeld = shiftHeld;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         public final boolean getShiftHeld() {
            return this.shiftHeld;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         public final boolean component2() {
            return this.shiftHeld;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice copy(@NotNull String reason, boolean shiftHeld) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice(reason, shiftHeld);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice copy$default(
            AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice var0, String var1, boolean var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.reason;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.shiftHeld;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "OneSideByChoice(reason=" + this.reason + ", shiftHeld=" + this.shiftHeld + ")";
         }

         @Override
         public int hashCode() {
            int result = this.reason.hashCode();
            return result * 31 + Boolean.hashCode(this.shiftHeld);
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.reason, var2.reason) ? false : this.shiftHeld == var2.shiftHeld;
            }
         }
      }

            public static final class OneSideForced extends AircraftLoadoutZonePlanner.MirrorOutcome {
         @NotNull
         private final AircraftMountView mirror;
         @NotNull
         private final String reason;

         public OneSideForced(@NotNull AircraftMountView mirror, @NotNull String reason) {
            Intrinsics.checkNotNullParameter(mirror, "mirror");
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.mirror = mirror;
            this.reason = reason;
         }

         @NotNull
         public final AircraftMountView getMirror() {
            return this.mirror;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final AircraftMountView component1() {
            return this.mirror;
         }

         @NotNull
         public final String component2() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced copy(@NotNull AircraftMountView mirror, @NotNull String reason) {
            Intrinsics.checkNotNullParameter(mirror, "mirror");
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(mirror, reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced copy$default(
            AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced var0, AircraftMountView var1, String var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.mirror;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.reason;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "OneSideForced(mirror=" + this.mirror + ", reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            int result = this.mirror.hashCode();
            return result * 31 + this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.mirror, var2.mirror) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }

      public static final class OutsideChange {
      @NotNull
      private final AircraftMountView mount;
      @Nullable
      private final AircraftStoreView oldStore;
      @Nullable
      private final AircraftStoreView newStore;

      public OutsideChange(@NotNull AircraftMountView mount, @Nullable AircraftStoreView oldStore, @Nullable AircraftStoreView newStore) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         super();
         this.mount = mount;
         this.oldStore = oldStore;
         this.newStore = newStore;
      }

      @NotNull
      public final AircraftMountView getMount() {
         return this.mount;
      }

      @Nullable
      public final AircraftStoreView getOldStore() {
         return this.oldStore;
      }

      @Nullable
      public final AircraftStoreView getNewStore() {
         return this.newStore;
      }

      @NotNull
      public final String describe() {
         String var1;
         if (this.newStore == null) {
            label14: {
               if (this.oldStore != null) {
                  var1 = this.oldStore.getName();
                  if (var1 != null) {
                     break label14;
                  }
               }

               var1 = "equipment";
            }

            var1 = "Also removes " + var1 + " from " + this.mount.getName();
         } else {
            var1 = "Also fits " + this.newStore.getName() + " on " + this.mount.getName();
         }

         return var1;
      }

      @NotNull
      public final AircraftMountView component1() {
         return this.mount;
      }

      @Nullable
      public final AircraftStoreView component2() {
         return this.oldStore;
      }

      @Nullable
      public final AircraftStoreView component3() {
         return this.newStore;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.OutsideChange copy(
         @NotNull AircraftMountView mount, @Nullable AircraftStoreView oldStore, @Nullable AircraftStoreView newStore
      ) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         return new AircraftLoadoutZonePlanner.OutsideChange(mount, oldStore, newStore);
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.OutsideChange copy$default(
         AircraftLoadoutZonePlanner.OutsideChange var0, AircraftMountView var1, AircraftStoreView var2, AircraftStoreView var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.mount;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.oldStore;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.newStore;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "OutsideChange(mount=" + this.mount + ", oldStore=" + this.oldStore + ", newStore=" + this.newStore + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mount.hashCode();
         result = result * 31 + (this.oldStore == null ? 0 : this.oldStore.hashCode());
         return result * 31 + (this.newStore == null ? 0 : this.newStore.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.OutsideChange var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mount, var2.mount)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.oldStore, var2.oldStore) ? false : Intrinsics.areEqual(this.newStore, var2.newStore);
         }
      }
   }

      public abstract static sealed class PlanOutcome permits AircraftLoadoutZonePlanner.PlanOutcome.Planned, AircraftLoadoutZonePlanner.PlanOutcome.Refused {
      private PlanOutcome() {
      }

      // $VF: synthetic method
      public PlanOutcome(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Planned extends AircraftLoadoutZonePlanner.PlanOutcome {
         @NotNull
         private final Map<String, String> choices;
         @NotNull
         private final Map<String, Integer> counts;

         public Planned(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            Intrinsics.checkNotNullParameter(counts, "counts");
            super(null);
            this.choices = choices;
            this.counts = counts;
         }

         @NotNull
         public final Map<String, String> getChoices() {
            return this.choices;
         }

         @NotNull
         public final Map<String, Integer> getCounts() {
            return this.counts;
         }

         @NotNull
         public final Map<String, String> component1() {
            return this.choices;
         }

         @NotNull
         public final Map<String, Integer> component2() {
            return this.counts;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.PlanOutcome.Planned copy(@NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            Intrinsics.checkNotNullParameter(counts, "counts");
            return new AircraftLoadoutZonePlanner.PlanOutcome.Planned(choices, counts);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.PlanOutcome.Planned copy$default(
            AircraftLoadoutZonePlanner.PlanOutcome.Planned var0, Map var1, Map var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.choices;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.counts;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "Planned(choices=" + this.choices + ", counts=" + this.counts + ")";
         }

         @Override
         public int hashCode() {
            int result = this.choices.hashCode();
            return result * 31 + this.counts.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftLoadoutZonePlanner.PlanOutcome.Planned var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.choices, var2.choices) ? false : Intrinsics.areEqual(this.counts, var2.counts);
            }
         }
      }

            public static final class Refused extends AircraftLoadoutZonePlanner.PlanOutcome {
         @NotNull
         private final String reason;

         public Refused(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.PlanOutcome.Refused copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.PlanOutcome.Refused(reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.PlanOutcome.Refused copy$default(
            AircraftLoadoutZonePlanner.PlanOutcome.Refused var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Refused(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.PlanOutcome.Refused var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }

      private abstract static sealed class RuleChange permits AircraftLoadoutZonePlanner.RuleChange.Ok, AircraftLoadoutZonePlanner.RuleChange.Refused {
      private RuleChange() {
      }

      // $VF: synthetic method
      public RuleChange(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Ok extends AircraftLoadoutZonePlanner.RuleChange {
         @NotNull
         private final Map<String, String> choices;

         public Ok(@NotNull Map<String, String> choices) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            super(null);
            this.choices = choices;
         }

         @NotNull
         public final Map<String, String> getChoices() {
            return this.choices;
         }

         @NotNull
         public final Map<String, String> component1() {
            return this.choices;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.RuleChange.Ok copy(@NotNull Map<String, String> choices) {
            Intrinsics.checkNotNullParameter(choices, "choices");
            return new AircraftLoadoutZonePlanner.RuleChange.Ok(choices);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.RuleChange.Ok copy$default(AircraftLoadoutZonePlanner.RuleChange.Ok var0, Map var1, int var2, Object var3) {
            if ((var2 & 1) != 0) {
               var1 = var0.choices;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Ok(choices=" + this.choices + ")";
         }

         @Override
         public int hashCode() {
            return this.choices.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.RuleChange.Ok var2) ? false : Intrinsics.areEqual(this.choices, var2.choices);
            }
         }
      }

            public static final class Refused extends AircraftLoadoutZonePlanner.RuleChange {
         @NotNull
         private final String reason;

         public Refused(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.RuleChange.Refused copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.RuleChange.Refused(reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.RuleChange.Refused copy$default(
            AircraftLoadoutZonePlanner.RuleChange.Refused var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Refused(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.RuleChange.Refused var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }

      public static final class SliderOption {
      @NotNull
      private final AircraftStoreView store;
      @NotNull
      private final AircraftLoadoutTab tab;
      @NotNull
      private final AircraftTargetingSubTab subTab;
      private final int currentTotal;
      private final int currentStepIndex;
      @NotNull
      private final List<AircraftLoadoutZonePlanner.SliderStep> steps;
      private final int maxTotal;
      private final double perUnitMassKg;
      private final boolean lockedTurret;
      @Nullable
      private final String blockedReason;
      @Nullable
      private final String limitReason;

      public SliderOption(
         @NotNull AircraftStoreView store,
         @NotNull AircraftLoadoutTab tab,
         @NotNull AircraftTargetingSubTab subTab,
         int currentTotal,
         int currentStepIndex,
         @NotNull List<AircraftLoadoutZonePlanner.SliderStep> steps,
         int maxTotal,
         double perUnitMassKg,
         boolean lockedTurret,
         @Nullable String blockedReason,
         @Nullable String limitReason
      ) {
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(tab, "tab");
         Intrinsics.checkNotNullParameter(subTab, "subTab");
         Intrinsics.checkNotNullParameter(steps, "steps");
         super();
         this.store = store;
         this.tab = tab;
         this.subTab = subTab;
         this.currentTotal = currentTotal;
         this.currentStepIndex = currentStepIndex;
         this.steps = steps;
         this.maxTotal = maxTotal;
         this.perUnitMassKg = perUnitMassKg;
         this.lockedTurret = lockedTurret;
         this.blockedReason = blockedReason;
         this.limitReason = limitReason;
      }

      // $VF: synthetic method
      public SliderOption(
         AircraftStoreView var1,
         AircraftLoadoutTab var2,
         AircraftTargetingSubTab var3,
         int var4,
         int var5,
         List var6,
         int var7,
         double var8,
         boolean var10,
         String var11,
         String var12,
         int var13,
         DefaultConstructorMarker var14
      ) {
         if ((var13 & 512) != 0) {
            var11 = null;
         }

         if ((var13 & 1024) != 0) {
            var12 = null;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12);
      }

      @NotNull
      public final AircraftStoreView getStore() {
         return this.store;
      }

      @NotNull
      public final AircraftLoadoutTab getTab() {
         return this.tab;
      }

      @NotNull
      public final AircraftTargetingSubTab getSubTab() {
         return this.subTab;
      }

      public final int getCurrentTotal() {
         return this.currentTotal;
      }

      public final int getCurrentStepIndex() {
         return this.currentStepIndex;
      }

      @NotNull
      public final List<AircraftLoadoutZonePlanner.SliderStep> getSteps() {
         return this.steps;
      }

      public final int getMaxTotal() {
         return this.maxTotal;
      }

      public final double getPerUnitMassKg() {
         return this.perUnitMassKg;
      }

      public final boolean getLockedTurret() {
         return this.lockedTurret;
      }

      @Nullable
      public final String getBlockedReason() {
         return this.blockedReason;
      }

      @Nullable
      public final String getLimitReason() {
         return this.limitReason;
      }

      public final boolean getCanAdjust() {
         return this.steps.size() > 1;
      }

      @NotNull
      public final AircraftStoreView component1() {
         return this.store;
      }

      @NotNull
      public final AircraftLoadoutTab component2() {
         return this.tab;
      }

      @NotNull
      public final AircraftTargetingSubTab component3() {
         return this.subTab;
      }

      public final int component4() {
         return this.currentTotal;
      }

      public final int component5() {
         return this.currentStepIndex;
      }

      @NotNull
      public final List<AircraftLoadoutZonePlanner.SliderStep> component6() {
         return this.steps;
      }

      public final int component7() {
         return this.maxTotal;
      }

      public final double component8() {
         return this.perUnitMassKg;
      }

      public final boolean component9() {
         return this.lockedTurret;
      }

      @Nullable
      public final String component10() {
         return this.blockedReason;
      }

      @Nullable
      public final String component11() {
         return this.limitReason;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderOption copy(
         @NotNull AircraftStoreView store,
         @NotNull AircraftLoadoutTab tab,
         @NotNull AircraftTargetingSubTab subTab,
         int currentTotal,
         int currentStepIndex,
         @NotNull List<AircraftLoadoutZonePlanner.SliderStep> steps,
         int maxTotal,
         double perUnitMassKg,
         boolean lockedTurret,
         @Nullable String blockedReason,
         @Nullable String limitReason
      ) {
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(tab, "tab");
         Intrinsics.checkNotNullParameter(subTab, "subTab");
         Intrinsics.checkNotNullParameter(steps, "steps");
         return new AircraftLoadoutZonePlanner.SliderOption(
            store, tab, subTab, currentTotal, currentStepIndex, steps, maxTotal, perUnitMassKg, lockedTurret, blockedReason, limitReason
         );
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.SliderOption copy$default(
         AircraftLoadoutZonePlanner.SliderOption var0,
         AircraftStoreView var1,
         AircraftLoadoutTab var2,
         AircraftTargetingSubTab var3,
         int var4,
         int var5,
         List var6,
         int var7,
         double var8,
         boolean var10,
         String var11,
         String var12,
         int var13,
         Object var14
      ) {
         if ((var13 & 1) != 0) {
            var1 = var0.store;
         }

         if ((var13 & 2) != 0) {
            var2 = var0.tab;
         }

         if ((var13 & 4) != 0) {
            var3 = var0.subTab;
         }

         if ((var13 & 8) != 0) {
            var4 = var0.currentTotal;
         }

         if ((var13 & 16) != 0) {
            var5 = var0.currentStepIndex;
         }

         if ((var13 & 32) != 0) {
            var6 = var0.steps;
         }

         if ((var13 & 64) != 0) {
            var7 = var0.maxTotal;
         }

         if ((var13 & 128) != 0) {
            var8 = var0.perUnitMassKg;
         }

         if ((var13 & 256) != 0) {
            var10 = var0.lockedTurret;
         }

         if ((var13 & 512) != 0) {
            var11 = var0.blockedReason;
         }

         if ((var13 & 1024) != 0) {
            var12 = var0.limitReason;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12);
      }

      @NotNull
      @Override
      public String toString() {
         return "SliderOption(store="
            + this.store
            + ", tab="
            + this.tab
            + ", subTab="
            + this.subTab
            + ", currentTotal="
            + this.currentTotal
            + ", currentStepIndex="
            + this.currentStepIndex
            + ", steps="
            + this.steps
            + ", maxTotal="
            + this.maxTotal
            + ", perUnitMassKg="
            + this.perUnitMassKg
            + ", lockedTurret="
            + this.lockedTurret
            + ", blockedReason="
            + this.blockedReason
            + ", limitReason="
            + this.limitReason
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.store.hashCode();
         result = result * 31 + this.tab.hashCode();
         result = result * 31 + this.subTab.hashCode();
         result = result * 31 + Integer.hashCode(this.currentTotal);
         result = result * 31 + Integer.hashCode(this.currentStepIndex);
         result = result * 31 + this.steps.hashCode();
         result = result * 31 + Integer.hashCode(this.maxTotal);
         result = result * 31 + Double.hashCode(this.perUnitMassKg);
         result = result * 31 + Boolean.hashCode(this.lockedTurret);
         result = result * 31 + (this.blockedReason == null ? 0 : this.blockedReason.hashCode());
         return result * 31 + (this.limitReason == null ? 0 : this.limitReason.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.SliderOption var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else if (this.tab != var2.tab) {
            return false;
         } else if (this.subTab != var2.subTab) {
            return false;
         } else if (this.currentTotal != var2.currentTotal) {
            return false;
         } else if (this.currentStepIndex != var2.currentStepIndex) {
            return false;
         } else if (!Intrinsics.areEqual(this.steps, var2.steps)) {
            return false;
         } else if (this.maxTotal != var2.maxTotal) {
            return false;
         } else if (Double.compare(this.perUnitMassKg, var2.perUnitMassKg) != 0) {
            return false;
         } else if (this.lockedTurret != var2.lockedTurret) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.blockedReason, var2.blockedReason) ? false : Intrinsics.areEqual(this.limitReason, var2.limitReason);
         }
      }
   }

      public static final class SliderStep {
      private final int total;
      @NotNull
      private final Map<String, String> choices;
      @NotNull
      private final Map<String, Integer> counts;
      @NotNull
      private final Set<String> affectedMounts;

      public SliderStep(int total, @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull Set<String> affectedMounts) {
         Intrinsics.checkNotNullParameter(choices, "choices");
         Intrinsics.checkNotNullParameter(counts, "counts");
         Intrinsics.checkNotNullParameter(affectedMounts, "affectedMounts");
         super();
         this.total = total;
         this.choices = choices;
         this.counts = counts;
         this.affectedMounts = affectedMounts;
      }

      public final int getTotal() {
         return this.total;
      }

      @NotNull
      public final Map<String, String> getChoices() {
         return this.choices;
      }

      @NotNull
      public final Map<String, Integer> getCounts() {
         return this.counts;
      }

      @NotNull
      public final Set<String> getAffectedMounts() {
         return this.affectedMounts;
      }

      public final int component1() {
         return this.total;
      }

      @NotNull
      public final Map<String, String> component2() {
         return this.choices;
      }

      @NotNull
      public final Map<String, Integer> component3() {
         return this.counts;
      }

      @NotNull
      public final Set<String> component4() {
         return this.affectedMounts;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderStep copy(
         int total, @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull Set<String> affectedMounts
      ) {
         Intrinsics.checkNotNullParameter(choices, "choices");
         Intrinsics.checkNotNullParameter(counts, "counts");
         Intrinsics.checkNotNullParameter(affectedMounts, "affectedMounts");
         return new AircraftLoadoutZonePlanner.SliderStep(total, choices, counts, affectedMounts);
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.SliderStep copy$default(
         AircraftLoadoutZonePlanner.SliderStep var0, int var1, Map var2, Map var3, Set var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.total;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.choices;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.counts;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.affectedMounts;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "SliderStep(total=" + this.total + ", choices=" + this.choices + ", counts=" + this.counts + ", affectedMounts=" + this.affectedMounts + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.total);
         result = result * 31 + this.choices.hashCode();
         result = result * 31 + this.counts.hashCode();
         return result * 31 + this.affectedMounts.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.SliderStep var2)) {
            return false;
         } else if (this.total != var2.total) {
            return false;
         } else if (!Intrinsics.areEqual(this.choices, var2.choices)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.counts, var2.counts) ? false : Intrinsics.areEqual(this.affectedMounts, var2.affectedMounts);
         }
      }
   }

      public static final class StationProposal {
      @NotNull
      private final Map<String, String> choices;
      @NotNull
      private final Map<String, Integer> counts;
      @NotNull
      private final AircraftLoadoutZonePlanner.MirrorOutcome mirrorOutcome;

      public StationProposal(
         @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull AircraftLoadoutZonePlanner.MirrorOutcome mirrorOutcome
      ) {
         Intrinsics.checkNotNullParameter(choices, "choices");
         Intrinsics.checkNotNullParameter(counts, "counts");
         Intrinsics.checkNotNullParameter(mirrorOutcome, "mirrorOutcome");
         super();
         this.choices = choices;
         this.counts = counts;
         this.mirrorOutcome = mirrorOutcome;
      }

      @NotNull
      public final Map<String, String> getChoices() {
         return this.choices;
      }

      @NotNull
      public final Map<String, Integer> getCounts() {
         return this.counts;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.MirrorOutcome getMirrorOutcome() {
         return this.mirrorOutcome;
      }

      @NotNull
      public final Map<String, String> component1() {
         return this.choices;
      }

      @NotNull
      public final Map<String, Integer> component2() {
         return this.counts;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.MirrorOutcome component3() {
         return this.mirrorOutcome;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.StationProposal copy(
         @NotNull Map<String, String> choices, @NotNull Map<String, Integer> counts, @NotNull AircraftLoadoutZonePlanner.MirrorOutcome mirrorOutcome
      ) {
         Intrinsics.checkNotNullParameter(choices, "choices");
         Intrinsics.checkNotNullParameter(counts, "counts");
         Intrinsics.checkNotNullParameter(mirrorOutcome, "mirrorOutcome");
         return new AircraftLoadoutZonePlanner.StationProposal(choices, counts, mirrorOutcome);
      }

      // $VF: synthetic method
      public static AircraftLoadoutZonePlanner.StationProposal copy$default(
         AircraftLoadoutZonePlanner.StationProposal var0, Map var1, Map var2, AircraftLoadoutZonePlanner.MirrorOutcome var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.choices;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.counts;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.mirrorOutcome;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "StationProposal(choices=" + this.choices + ", counts=" + this.counts + ", mirrorOutcome=" + this.mirrorOutcome + ")";
      }

      @Override
      public int hashCode() {
         int result = this.choices.hashCode();
         result = result * 31 + this.counts.hashCode();
         return result * 31 + this.mirrorOutcome.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutZonePlanner.StationProposal var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.choices, var2.choices)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.counts, var2.counts) ? false : Intrinsics.areEqual(this.mirrorOutcome, var2.mirrorOutcome);
         }
      }
   }

      public abstract static sealed class StationProposalResult
      permits AircraftLoadoutZonePlanner.StationProposalResult.Planned,
      AircraftLoadoutZonePlanner.StationProposalResult.Refused {
      private StationProposalResult() {
      }

      // $VF: synthetic method
      public StationProposalResult(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Planned extends AircraftLoadoutZonePlanner.StationProposalResult {
         @NotNull
         private final AircraftLoadoutZonePlanner.StationProposal proposal;

         public Planned(@NotNull AircraftLoadoutZonePlanner.StationProposal proposal) {
            Intrinsics.checkNotNullParameter(proposal, "proposal");
            super(null);
            this.proposal = proposal;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.StationProposal getProposal() {
            return this.proposal;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.StationProposal component1() {
            return this.proposal;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.StationProposalResult.Planned copy(@NotNull AircraftLoadoutZonePlanner.StationProposal proposal) {
            Intrinsics.checkNotNullParameter(proposal, "proposal");
            return new AircraftLoadoutZonePlanner.StationProposalResult.Planned(proposal);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.StationProposalResult.Planned copy$default(
            AircraftLoadoutZonePlanner.StationProposalResult.Planned var0, AircraftLoadoutZonePlanner.StationProposal var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.proposal;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Planned(proposal=" + this.proposal + ")";
         }

         @Override
         public int hashCode() {
            return this.proposal.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned var2)
                  ? false
                  : Intrinsics.areEqual(this.proposal, var2.proposal);
            }
         }
      }

            public static final class Refused extends AircraftLoadoutZonePlanner.StationProposalResult {
         @NotNull
         private final String reason;

         public Refused(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            super(null);
            this.reason = reason;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @NotNull
         public final String component1() {
            return this.reason;
         }

         @NotNull
         public final AircraftLoadoutZonePlanner.StationProposalResult.Refused copy(@NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftLoadoutZonePlanner.StationProposalResult.Refused(reason);
         }

         // $VF: synthetic method
         public static AircraftLoadoutZonePlanner.StationProposalResult.Refused copy$default(
            AircraftLoadoutZonePlanner.StationProposalResult.Refused var0, String var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.reason;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Refused(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused var2) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }
}
