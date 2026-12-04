package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules
import java.util.ArrayList
import java.util.Comparator
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.Map.Entry
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentHashMap.KeySetView
import kotlin.enums.EnumEntries
import kotlin.jvm.functions.Function3
import net.minecraft.world.phys.Vec3
import org.apache.logging.log4j.Logger

internal object AircraftLoadoutZonePlanner {
   private final val loggedPlannerBugs: MutableSet<String>
   private final val SINGLE_ITEM_CATEGORIES: Set<String> =
      SetsKt.setOf(new java.lang.String[]{"GUN_POD", "GUN_TURRET", "TARGETING_POD", "ECM_POD", "ELECTRONIC_SUPPORT", "FUEL_TANK", "VISUAL_ONLY"})
      private final val WING_KEYWORDS: List<String> =
      CollectionsKt.listOf(new java.lang.String[]{"wingtip", "wing", "stub", "outboard", "outer_wing", "mid_wing", "inner_wing"})
      private final val FUSELAGE_KEYWORDS: List<String> =
      CollectionsKt.listOf(
         new java.lang.String[]{
            "intake", "cheek", "nacelle", "tunnel", "conformal", "cft", "fuselage", "belly", "ventral", "chin", "turret", "sniper", "hts", "centre", "center"
         }
      )
      private final val NON_FUSELAGE_NEAR_HINTS: List<String> =
      CollectionsKt.listOf(new java.lang.String[]{"wing", "tip", "pylon", "outboard", "inboard", "mid", "inner", "outer", "stub", "glove", "rail"})

   public fun zoneOf(mount: AircraftMountView): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone {
      if (mount.getInternal()) {
         return AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY
      } else {
         val `$i$f$none`: java.util.Iterator = mount.getPositions().iterator()
         val var10000: java.lang.Double
         if (!`$i$f$none`.hasNext()) {
            var10000 = null
         } else {
            var it: Double = Math.abs((`$i$f$none`.next() as Vec3).x)

            while ($i$f$none.hasNext()) {
               it = Math.max(it, Math.abs((`$i$f$none`.next() as Vec3).x))
            }

            var10000 = it
         }

         val maxAbsX: Double = var10000 ?: 0.0
         if (maxAbsX <= 0.35) {
            return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE
         } else {
            val `$this$none$iv`: java.lang.String = "${mount.getId()} ${mount.getName()}"
            val var32: Locale = Locale.ROOT
            val var33: java.lang.String = `$this$none$iv`.toLowerCase(var32)
            val text: java.lang.String = var33
            val var15: java.lang.Iterable = WING_KEYWORDS
            var var34: Boolean
            if (WING_KEYWORDS is java.util.Collection && WING_KEYWORDS.isEmpty()) {
               var34 = false
            } else {
               val var21: java.util.Iterator = var15.iterator()

               while (true) {
                  if (!var21.hasNext()) {
                     var34 = false
                     break
                  }

                  if (StringsKt.contains$default(text, var21.next() as java.lang.String, false, 2, null)) {
                     var34 = true
                     break
                  }
               }
            }

            if (var34) {
               return AircraftLoadoutZonePlanner.LoadoutZone.WINGS
            } else {
               val `$this$any$ivx`: java.lang.Iterable = FUSELAGE_KEYWORDS
               var var35: Boolean
               if (FUSELAGE_KEYWORDS is java.util.Collection && FUSELAGE_KEYWORDS.isEmpty()) {
                  var35 = false
               } else {
                  val var22: java.util.Iterator = `$this$any$ivx`.iterator()

                  while (true) {
                     if (!var22.hasNext()) {
                        var35 = false
                        break
                     }

                     if (StringsKt.contains$default(text, var22.next() as java.lang.String, false, 2, null)) {
                        var35 = true
                        break
                     }
                  }
               }

               if (var35) {
                  return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE
               } else {
                  if (maxAbsX <= 1.25) {
                     val var17: java.lang.Iterable = NON_FUSELAGE_NEAR_HINTS
                     var var36: Boolean
                     if (NON_FUSELAGE_NEAR_HINTS is java.util.Collection && NON_FUSELAGE_NEAR_HINTS.isEmpty()) {
                        var36 = true
                     } else {
                        val var23: java.util.Iterator = var17.iterator()

                        while (true) {
                           if (!var23.hasNext()) {
                              var36 = true
                              break
                           }

                           if (StringsKt.contains$default(text, var23.next() as java.lang.String, false, 2, null)) {
                              var36 = false
                              break
                           }
                        }
                     }

                     if (var36) {
                        return AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE
                     }
                  }

                  return AircraftLoadoutZonePlanner.LoadoutZone.WINGS
               }
            }
         }
      }
   }

   public fun mountsInZone(definition: AircraftDefinitionView, zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone): List<
         AircraftMountView
      > {
      val `$this$filter$iv`: java.lang.Iterable = definition.getMounts()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (INSTANCE.zoneOf(`element$iv$iv` as AircraftMountView) === zone) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      return `destination$iv$iv` as MutableList<AircraftMountView>
   }

   public fun hasZone(definition: AircraftDefinitionView, zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone): Boolean {
      val `$this$any$iv`: java.lang.Iterable = definition.getMounts()
      val var10000: Boolean
      if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         for (Object element$iv : $this$any$iv) {
            if (INSTANCE.zoneOf(`element$iv` as AircraftMountView) === zone) {
               return true
            }
         }

         var10000 = false
      }

      return var10000
   }

   public fun zoneMassKg(state: AircraftArmamentSnapshot, zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone): Double {
      var total: Double = 0.0

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         val var10000: AircraftStoreView = state.getStores().get(state.getSelections().get(mount.getId()))
         if (var10000 != null) {
            total += AircraftLoadoutHotbar.INSTANCE.perPylonMassKg(state, mount, var10000) * mount.storePositions(var10000).size()
         }
      }

      return total
   }

   public fun zoneLoadedMunitions(state: AircraftArmamentSnapshot, zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone): Int {
      var total: Int = 0

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         val var10000: AircraftStoreView = state.getStores().get(state.getSelections().get(mount.getId()))
         if (var10000 != null) {
            total += this.mountMunitionCount(state, mount, var10000, state.getCounts().get(mount.getId()))
         }
      }

      return total
   }

   public fun allowedStoresInZone(state: AircraftArmamentSnapshot, zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone): List<
         AircraftStoreView
      > {
      val seen: LinkedHashSet = LinkedHashSet()
      val result: ArrayList = ArrayList()

      for (AircraftMountView mount : this.mountsInZone(state.getDefinition(), zone)) {
         for (java.lang.String storeId : mount.getAllowed()) {
            if (seen.add(storeId)) {
               val var10000: AircraftStoreView = state.getStores().get(storeId)
               if (var10000 != null) {
                  result.add(var10000)
               }
            }
         }
      }

      return result
   }

   public fun mountMunitionCount(state: AircraftArmamentSnapshot, mount: AircraftMountView, store: AircraftStoreView, copiesRaw: Int?): Int {
      val positions: Int = mount.storePositions(store).size()
      if (SINGLE_ITEM_CATEGORIES.contains(store.getCategory())) {
         return positions
      } else {
         val max: Int = state.maxCopies(mount, store)
         val var10000: Int
         if (copiesRaw != null) {
            var10000 = copiesRaw
         } else {
            val var11: Int = store.getFixedRackCount()
            var10000 = (var11 ?: 1).toInt()
         }

         if (1 > var10000 || var10000 > max) {
            throw IllegalArgumentException(("Copy count $var10000 exceeds the limit of $max on ${mount.getName()}").toString())
         } else {
            val var12: Int = store.getCapacity()
            return RangesKt.coerceAtLeast(var12 ?: 1, 1) * var10000 * positions
         }
      }
   }

   public fun <T> findAffordableCap(steps: List<T>, refusalReason: (T) -> String?): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.AffordableCap {
      if (steps.isEmpty()) {
         return AircraftLoadoutZonePlanner.AffordableCap(-1, null)
      } else {
         val firstRefusal: java.lang.String = refusalReason.invoke(steps.get(0)) as java.lang.String
         if (firstRefusal != null) {
            return AircraftLoadoutZonePlanner.AffordableCap(-1, firstRefusal)
         } else {
            var lo: Int = 0
            var hi: Int = CollectionsKt.getLastIndex(steps)
            var lastOk: Int = 0

            while (lo <= hi) {
               val nextReason: Int = lo + hi ushr 1
               if (refusalReason.invoke(steps.get(lo + hi ushr 1)) == null) {
                  lastOk = nextReason
                  lo = nextReason + 1
               } else {
                  hi = nextReason - 1
               }
            }

            return AircraftLoadoutZonePlanner.AffordableCap(
               lastOk, if (lastOk < CollectionsKt.getLastIndex(steps)) refusalReason.invoke(steps.get(lastOk + 1)) as java.lang.String else null
            )
         }
      }
   }

   public fun bayCountRefusalReason(
      state: AircraftArmamentSnapshot,
      mount: AircraftMountView,
      store: AircraftStoreView,
      targetCount: Int,
      affordabilityError: (Map<String, String>, Map<String, Int>) -> String?
   ): String? {
      if (mount.getInternal() && mount.getQuantitySelectable()) {
         val max: Int = state.maxCopies(mount, store)
         if (targetCount < 1) {
            return "Minimum count on ${mount.getName()} is 1 (use Empty to remove)"
         } else if (targetCount > max) {
            return "$targetCount exceeds the limit of $max on ${mount.getName()}"
         } else {
            val counts: java.util.Map = MapsKt.plus(state.getCounts(), TuplesKt.to(mount.getId(), targetCount))
            var var8: java.lang.String = CollectionsKt.firstOrNull(state.loadoutErrors(state.getSelections(), counts)) as java.lang.String
            label18:
            if (var8 != null) {
               return var8
            } else {
               var8 = affordabilityError.invoke(state.getSelections(), counts) as java.lang.String
               return var8 ?: null
            }
         }
      } else {
         return "${mount.getName()} does not support quantity adjustments"
      }
   }

   public fun planStationEdit(
      state: AircraftArmamentSnapshot,
      mount: AircraftMountView,
      store: AircraftStoreView?,
      shiftDown: Boolean,
      planChange: (Map<String, String>, String, String?) -> Map<String, String> = (
            Function3<java.util.Map<java.lang.String, ? extends java.lang.String>, java.lang.String, java.lang.String, java.util.Map<java.lang.String, ? extends java.lang.String>>(
               state.getDefinition().getLoadoutRules()
            ) {
               {
                  super(
                     3,
                     receiver,
                     AircraftLoadoutRules::class.java,
                     "planChange",
                     "planChange(Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)Ljava/util/Map;",
                     0
                  )
               }

               public final java.util.Map<java.lang.String, java.lang.String> invoke(
                  java.util.Map<java.lang.String, java.lang.String> p0, java.lang.String p1, java.lang.String p2
               ) {
                  return (this.receiver as AircraftLoadoutRules).planChange(p0, p1, p2)
               }
            }
         ) as Function3
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposalResult {
      val mirror: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(
         state, state.getSelections(), mount.getId(), if (store != null) store.getId() else null, planChange
      )
      if (mirror !is AircraftLoadoutZonePlanner.RuleChange.Ok) {
         if (mirror is AircraftLoadoutZonePlanner.RuleChange.Refused) {
            return AircraftLoadoutZonePlanner.StationProposalResult.Refused((mirror as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason())
         } else {
            throw NoWhenBranchMatchedException()
         }
      } else {
         val single: java.util.Map = (mirror as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
         var var10000: AircraftMountView
         if (!mount.getInternal() && mount.getMirror() != null) {
            val counts: java.util.Iterator = state.getDefinition().getMounts().iterator()

            while (true) {
               if (!counts.hasNext()) {
                  var38 = null
                  break
               }

               val mRes: Any = counts.next()
               if ((mRes as AircraftMountView).getId() == mount.getMirror() && !(mRes as AircraftMountView).getInternal()) {
                  var38 = mRes
                  break
               }
            }

            var10000 = var38 as AircraftMountView
         } else {
            var10000 = null
         }

         val var25: AircraftLoadoutZonePlanner.MirrorOutcome
         val var27: java.util.Map
         if (var10000 == null) {
            var25 = AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror.INSTANCE
            var27 = single
         } else if (shiftDown) {
            var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice("Shift held: fitting this wing only", true)
            var27 = single
         } else if (store == null) {
            if (state.getSelections().get(var10000.getId()) == null
               || !(state.getSelections().get(var10000.getId()) == state.getSelections().get(mount.getId()))) {
               var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice("${var10000.getName()} holds a different store", false)
               var27 = single
            } else {
               val var31: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(state, single, var10000.getId(), null, planChange)
               if (var31 is AircraftLoadoutZonePlanner.RuleChange.Ok) {
                  if ((var31 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices().get(mount.getId()) == null) {
                     var25 = AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(var10000, (var31 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices())
                     var27 = (var31 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
                  } else {
                     var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                        var10000, "${var10000.getName()} conflicts with emptying ${mount.getName()}"
                     )
                     var27 = single
                  }
               } else {
                  if (var31 !is AircraftLoadoutZonePlanner.RuleChange.Refused) {
                     throw NoWhenBranchMatchedException()
                  }

                  var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                     var10000, (var31 as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason()
                  )
                  var27 = single
               }
            }
         } else if (store.getOneSided()) {
            var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice("${store.getName()} fits one side only", false)
            var27 = single
         } else if (!var10000.getAllowed().contains(store.getId())) {
            var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(var10000, "${var10000.getName()} cannot carry this store")
            var27 = single
         } else {
            val var29: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(state, single, var10000.getId(), store.getId(), planChange)
            if (var29 is AircraftLoadoutZonePlanner.RuleChange.Ok) {
               if ((var29 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices().get(mount.getId()) == store.getId()) {
                  var25 = AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(var10000, (var29 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices())
                  var27 = (var29 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
               } else {
                  var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(var10000, "${var10000.getName()} conflicts with ${mount.getName()}")
                  var27 = single
               }
            } else {
               if (var29 !is AircraftLoadoutZonePlanner.RuleChange.Refused) {
                  throw NoWhenBranchMatchedException()
               }

               var25 = AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(
                  var10000, (var29 as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason()
               )
               var27 = single
            }
         }

         val var30: LinkedHashMap = LinkedHashMap()

         for (Entry var33 : var27.entrySet()) {
            val var34: java.lang.String = var33.getKey() as java.lang.String
            val chosen: java.lang.String = var33.getValue() as java.lang.String
            val var19: java.util.Iterator = state.getDefinition().getMounts().iterator()

            while (true) {
               if (!var19.hasNext()) {
                  var39 = null
                  break
               }

               val `element$iv`: Any = var19.next()
               if ((`element$iv` as AircraftMountView).getId() == var34) {
                  var39 = `element$iv`
                  break
               }
            }

            var10000 = var39 as AircraftMountView
            if (var39 as AircraftMountView == null) {
               return AircraftLoadoutZonePlanner.StationProposalResult.Refused("Unknown station $var34")
            }

            val var41: AircraftStoreView = state.getStores().get(chosen)
            if (var41 == null) {
               return AircraftLoadoutZonePlanner.StationProposalResult.Refused("Required equipment ($chosen) is unavailable")
            }

            if (!var10000.getAllowed().contains(chosen)) {
               return AircraftLoadoutZonePlanner.StationProposalResult.Refused("${var41.getName()} is not approved for ${var10000.getName()}")
            }

            val var35: Int = state.maxCopies(var10000, var41)
            val var43: Int
            if (state.getSelections().get(var34) == chosen) {
               val var42: Int = state.getCounts().get(var34)
               if (var42 != null) {
                  var43 = var42
               } else {
                  val var44: Int = var41.getFixedRackCount()
                  var43 = (var44 ?: 1).toInt()
               }
            } else if (var10000.getInternal()) {
               var43 = 1
            } else {
               val var45: Int = var41.getFixedRackCount()
               var43 = (var45 ?: 1).toInt()
            }

            if (1 > var43 || var43 > var35) {
               return AircraftLoadoutZonePlanner.StationProposalResult.Refused("$var43 exceeds the limit of $var35 on ${var10000.getName()}")
            }

            var30.put(var34, var43)
         }

         return AircraftLoadoutZonePlanner.StationProposalResult.Planned(AircraftLoadoutZonePlanner.StationProposal(var27, var30, var25))
      }
   }

   public fun sliderOptions(
      state: AircraftArmamentSnapshot,
      zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone,
      planChange: (Map<String, String>, String, String?) -> Map<String, String> = (
            Function3<java.util.Map<java.lang.String, ? extends java.lang.String>, java.lang.String, java.lang.String, java.util.Map<java.lang.String, ? extends java.lang.String>>(
               state.getDefinition().getLoadoutRules()
            ) {
               {
                  super(
                     3,
                     receiver,
                     AircraftLoadoutRules::class.java,
                     "planChange",
                     "planChange(Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)Ljava/util/Map;",
                     0
                  )
               }

               public final java.util.Map<java.lang.String, java.lang.String> invoke(
                  java.util.Map<java.lang.String, java.lang.String> p0, java.lang.String p1, java.lang.String p2
               ) {
                  return (this.receiver as AircraftLoadoutRules).planChange(p0, p1, p2)
               }
            }
         ) as Function3
   ): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderOption> {
      val zoneMounts: java.util.List = this.mountsInZone(state.getDefinition(), zone)
      if (zoneMounts.isEmpty()) {
         return CollectionsKt.emptyList()
      } else {
         val `$this$map$iv`: java.lang.Iterable = this.allowedStoresInZone(state, zone)
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(INSTANCE.buildSliderOption(state, zone, zoneMounts, `item$iv$iv` as AircraftStoreView, planChange))
         }

         return `destination$iv$iv` as MutableList<AircraftLoadoutZonePlanner.SliderOption>
      }
   }

   public fun buildSliderOption(
      state: AircraftArmamentSnapshot,
      zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone,
      zoneMounts: List<AircraftMountView>,
      store: AircraftStoreView,
      planChange: (Map<String, String>, String, String?) -> Map<String, String> = (
            Function3<java.util.Map<java.lang.String, ? extends java.lang.String>, java.lang.String, java.lang.String, java.util.Map<java.lang.String, ? extends java.lang.String>>(
               state.getDefinition().getLoadoutRules()
            ) {
               {
                  super(
                     3,
                     receiver,
                     AircraftLoadoutRules::class.java,
                     "planChange",
                     "planChange(Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)Ljava/util/Map;",
                     0
                  )
               }

               public final java.util.Map<java.lang.String, java.lang.String> invoke(
                  java.util.Map<java.lang.String, java.lang.String> p0, java.lang.String p1, java.lang.String p2
               ) {
                  return (this.receiver as AircraftLoadoutRules).planChange(p0, p1, p2)
               }
            }
         ) as Function3
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderOption {
      val tab: AircraftLoadoutTab = AircraftLoadoutTab.Companion.of(store)
      val subTab: AircraftTargetingSubTab = AircraftTargetingSubTab.Companion.of(store)
      val var10000: java.lang.Double = store.getSelectionMassKg()
      val var161: Double
      if (var10000 != null) {
         var161 = var10000
      } else {
         val var10001: Int = store.getCapacity()
         var161 = store.getMassKg() * (var10001 ?: 1) + store.getRackMassKg()
      }

      val isTurret: Boolean = store.getCategory() == "GUN_TURRET"
      val currentlyHolding: java.lang.Iterable = zoneMounts
      val currentTotal: java.util.Collection = HashSet()

      for (Object item$iv : currentlyHolding) {
         currentTotal.add((baseChoices as AircraftMountView).getId())
      }

      val zoneMountIds: HashSet = currentTotal as HashSet
      val var57: java.lang.Iterable = zoneMounts
      var var65: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (state.getSelections().get((baseAffected as AircraftMountView).getId()) == store.getId()) {
            var65.add(baseAffected)
         }
      }

      val var56: java.util.List = var65 as java.util.List
      val var60: java.lang.Iterable = var65 as java.util.List
      var var62: Int = 0

      for (Object var71 : var60) {
         var62 += INSTANCE.mountMunitionCount(state, var71 as AircraftMountView, store, state.getCounts().get((var71 as AircraftMountView).getId()))
      }

      val var58: Int = var62
      val var63: java.lang.Iterable = var56
      var65 = LinkedHashSet()

      for (Object item$iv : var63) {
         var65.add((var80 as AircraftMountView).getId())
      }

      val var61: LinkedHashSet = var65 as LinkedHashSet
      val `$this$filter$ivx`: java.util.Map = state.getSelections()
      val `destination$iv$ivx`: java.util.Map = LinkedHashMap()

      for (Entry element$iv$ivx : $this$filter$ivx.entrySet()) {
         if (!zoneMountIds.contains(`element$iv$ivx`.getKey() as java.lang.String) || !(`element$iv$ivx`.getValue() as java.lang.String == store.getId())) {
            `destination$iv$ivx`.put(`element$iv$ivx`.getKey(), `element$iv$ivx`.getValue())
         }
      }

      val var64: java.util.Map = `destination$iv$ivx`
      var var69: java.util.Map = state.getSelections()
      var var74: java.util.Map = state.getCounts()
      var var78: Int = var62
      var var82: java.util.Set = var61
      var var85: java.lang.String = null
      if (!isTurret && !var56.isEmpty()) {
         val var90: java.lang.Iterable = var56
         val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var56, 10))

         for (Object item$iv$iv : var90) {
            `destination$iv$ivxx`.add((orderedSteps as AircraftMountView).getId())
         }

         val var88: AircraftLoadoutZonePlanner.PlanOutcome = this.clearMountsIfSafe(
            state, `destination$iv$ivxx` as MutableList<java.lang.String>, `destination$iv$ivx`, planChange
         )
         if (var88 is AircraftLoadoutZonePlanner.PlanOutcome.Planned) {
            var69 = (var88 as AircraftLoadoutZonePlanner.PlanOutcome.Planned).getChoices()
            var74 = (var88 as AircraftLoadoutZonePlanner.PlanOutcome.Planned).getCounts()
            var78 = 0
            var82 = SetsKt.emptySet()
         } else {
            if (var88 !is AircraftLoadoutZonePlanner.PlanOutcome.Refused) {
               throw NoWhenBranchMatchedException()
            }

            var85 = (var88 as AircraftLoadoutZonePlanner.PlanOutcome.Refused).getReason()
         }
      }

      val var89: LinkedHashMap = LinkedHashMap()
      var89.put(var78, AircraftLoadoutZonePlanner.SliderStep(var78, var69, var74, var82))
      var89.putIfAbsent(var62, AircraftLoadoutZonePlanner.SliderStep(var62, state.getSelections(), state.getCounts(), var61))
      val var93: java.lang.Iterable = var56
      val var96: java.util.Collection = HashSet()

      for (Object item$iv : var93) {
         var96.add((var104 as AircraftMountView).getId())
      }

      val var91: java.util.List = this.buildLoadUnits(zone, zoneMounts, store, var96 as MutableSet<java.lang.String>)
      var var95: java.util.Map = var69
      var var97: java.util.Map = var74
      var var100: Int = 0
      var var103: java.lang.String = null
      var var105: java.lang.String = null

      for (AircraftLoadoutZonePlanner.LoadUnit unit : units) {
         val blockedReason: java.lang.Iterable = var110.getMounts()
         var var162: Boolean
         if (blockedReason is java.util.Collection && (blockedReason as java.util.Collection).isEmpty()) {
            var162 = false
         } else {
            val copyLadder: java.util.Iterator = blockedReason.iterator()

            while (true) {
               if (!copyLadder.hasNext()) {
                  var162 = false
                  break
               }

               val it: java.lang.String = var95.get((copyLadder.next() as AircraftMountView).getId()) as java.lang.String
               if (it != null && !(it == store.getId()) && !isTurret) {
                  var162 = true
                  break
               }
            }
         }

         if (var162) {
            var100++
         } else {
            val var120: java.lang.Iterable = var110.getMounts()
            var var163: Boolean
            if (var120 is java.util.Collection && (var120 as java.util.Collection).isEmpty()) {
               var163 = true
            } else {
               val var128: java.util.Iterator = var120.iterator()

               while (true) {
                  if (!var128.hasNext()) {
                     var163 = true
                     break
                  }

                  if (!(var128.next() as AircraftMountView).getQuantitySelectable()) {
                     var163 = false
                     break
                  }
               }
            }

            val var133: java.util.Iterator = var110.getMounts().iterator()
            val var164: java.lang.Comparable
            if (!var133.hasNext()) {
               var164 = null
            } else {
               var var139: java.lang.Comparable = state.maxCopies(var133.next() as AircraftMountView, store)

               while (var133.hasNext()) {
                  val var145: java.lang.Comparable = state.maxCopies(var133.next() as AircraftMountView, store)
                  if (var139.compareTo(var145) > 0) {
                     var139 = var145
                  }
               }

               var164 = var139
            }

            val var121: Int = if (var164 as Int != null) var164 as Int else 1
            val var165: java.util.List
            if (var163) {
               var165 = CollectionsKt.toList((IntRange(1, var121)) as java.lang.Iterable)
            } else {
               val var166: Int = store.getFixedRackCount()
               var165 = CollectionsKt.listOf(Integer.valueOf((var166 ?: 1).toInt()))
            }

            var var130: java.util.Map = var95
            var var135: java.util.Map = var97
            var var140: Boolean = false
            val var146: java.util.Iterator = var165.iterator()

            while (true) {
               if (var146.hasNext()) {
                  val applied: AircraftLoadoutZonePlanner.PlanOutcome = this.applyUnitStep(
                     state, var130, var135, var110.getMounts(), store, (var146.next() as java.lang.Number).intValue(), var64, isTurret, planChange
                  )
                  if (applied is AircraftLoadoutZonePlanner.PlanOutcome.Planned) {
                     var130 = (applied as AircraftLoadoutZonePlanner.PlanOutcome.Planned).getChoices()
                     var135 = (applied as AircraftLoadoutZonePlanner.PlanOutcome.Planned).getCounts()
                     var140 = true
                     val affected: java.lang.Iterable = zoneMounts
                     var `$this$mapTo$iv`: Int = 0

                     for (Object $i$f$mapTo : affected) {
                        `$this$mapTo$iv` += if (var130.get((`$i$f$mapTo` as AircraftMountView).getId()) == store.getId())
                           INSTANCE.mountMunitionCount(
                              state, `$i$f$mapTo` as AircraftMountView, store, var135.get((`$i$f$mapTo` as AircraftMountView).getId()) as Int
                           )
                           else
                           0
                     }

                     val `$this$filter$ivxx`: java.lang.Iterable = zoneMounts
                     val `destination$iv$ivxx`: java.util.Collection = ArrayList()

                     for (Object element$iv$ivxx : $this$filter$ivxx) {
                        if (var130.get((`element$iv$ivxx` as AircraftMountView).getId()) == store.getId()) {
                           `destination$iv$ivxx`.add(`element$iv$ivxx`)
                        }
                     }

                     val var150: java.lang.Iterable = `destination$iv$ivxx` as java.util.List
                     val `destination$ivx`: java.util.Collection = LinkedHashSet()

                     for (Object item$iv : var150) {
                        `destination$ivx`.add((var157 as AircraftMountView).getId())
                     }

                     val var167: AircraftLoadoutZonePlanner.SliderStep = var89.putIfAbsent(
                        `$this$mapTo$iv`, AircraftLoadoutZonePlanner.SliderStep(`$this$mapTo$iv`, var130, var135, `destination$ivx` as LinkedHashSet)
                     )
                     continue
                  }

                  if (applied !is AircraftLoadoutZonePlanner.PlanOutcome.Refused) {
                     throw NoWhenBranchMatchedException()
                  }

                  if (var103 == null) {
                     var103 = (applied as AircraftLoadoutZonePlanner.PlanOutcome.Refused).getReason()
                  }

                  var105 = (applied as AircraftLoadoutZonePlanner.PlanOutcome.Refused).getReason()
               }

               if (var140) {
                  var95 = var130
                  var97 = var135
               }
               break
            }
         }
      }

      val var168: java.util.Collection = var89.values()
      val var108: java.util.List = CollectionsKt.sortedWith(var168, new AircraftLoadoutZonePlanner$buildSliderOption$$inlined$sortedBy$1())
      var var122: Int = 0
      val var127: java.util.Iterator = var108.iterator()

      while (true) {
         if (!var127.hasNext()) {
            var169 = -1
            break
         }

         if ((var127.next() as AircraftLoadoutZonePlanner.SliderStep).getTotal() == var58) {
            var169 = var122
            break
         }

         var122++
      }

      val var112: Int = RangesKt.coerceAtLeast(var169, 0)
      val var170: AircraftLoadoutZonePlanner.SliderStep = CollectionsKt.lastOrNull(var108) as AircraftLoadoutZonePlanner.SliderStep
      val var115: Int = if (var170 != null) var170.getTotal() else var58
      val var119: java.lang.String
      val var124: java.lang.String
      if (var108.size() <= 1) {
         var var171: java.lang.String
         if (isTurret) {
            var171 = "Fixed turret station · select individual slot to swap"
         } else if (var91.isEmpty()) {
            var171 = "No station in ${zone.getLabel()} accepts ${store.getName()}"
         } else {
            var171 = var103
            if (var103 == null) {
               if (var100 > 0) {
                  var171 = "Every station that takes this is holding another store"
               } else {
                  var171 = var85
                  if (var85 == null) {
                     var171 = "Cannot adjust ${store.getName()} in ${zone.getLabel()}"
                  }
               }
            }
         }

         var119 = var171
         var124 = null
      } else {
         var119 = null
         var var172: java.lang.String = var105
         if (var105 == null) {
            var172 = if (var100 > 0) "Other compatible stations are holding another store" else null
         }

         var124 = var172
      }

      return AircraftLoadoutZonePlanner.SliderOption(store, tab, subTab, var58, var112, var108, var115, var161, isTurret, var119, var124)
   }

   public fun planClearZone(
      state: AircraftArmamentSnapshot,
      zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone,
      planChange: (Map<String, String>, String, String?) -> Map<String, String> = (
            Function3<java.util.Map<java.lang.String, ? extends java.lang.String>, java.lang.String, java.lang.String, java.util.Map<java.lang.String, ? extends java.lang.String>>(
               state.getDefinition().getLoadoutRules()
            ) {
               {
                  super(
                     3,
                     receiver,
                     AircraftLoadoutRules::class.java,
                     "planChange",
                     "planChange(Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)Ljava/util/Map;",
                     0
                  )
               }

               public final java.util.Map<java.lang.String, java.lang.String> invoke(
                  java.util.Map<java.lang.String, java.lang.String> p0, java.lang.String p1, java.lang.String p2
               ) {
                  return (this.receiver as AircraftLoadoutRules).planChange(p0, p1, p2)
               }
            }
         ) as Function3
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.ClearZoneResult {
      val zoneMounts: java.util.List = this.mountsInZone(state.getDefinition(), zone)
      val clearable: java.lang.Iterable = zoneMounts
      val choices: java.util.Collection = HashSet()

      for (Object item$iv : clearable) {
         choices.add((`$this$mapNotNull$iv` as AircraftMountView).getId())
      }

      val zoneIds: HashSet = choices as HashSet
      val var39: java.lang.Iterable = zoneMounts
      val var49: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         val var10000: java.lang.String = state.getSelections().get((`destination$iv$iv` as AircraftMountView).getId())
         val var61: Boolean
         if (var10000 == null) {
            var61 = false
         } else {
            val var62: AircraftStoreView = state.getStores().get(var10000)
            var61 = !((if (var62 != null) var62.getCategory() else null) == "GUN_TURRET")
         }

         if (var61) {
            var49.add(`destination$iv$iv`)
         }
      }

      val var38: java.util.List = var49 as java.util.List
      if ((var49 as java.util.List).isEmpty()) {
         return AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty.INSTANCE
      } else {
         var var41: java.util.Map = state.getSelections()

         for (AircraftMountView mount : clearable) {
            if (var41.containsKey(var45.getId())) {
               val var50: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(state, var41, var45.getId(), null, planChange)
               if (var50 !is AircraftLoadoutZonePlanner.RuleChange.Ok) {
                  if (var50 is AircraftLoadoutZonePlanner.RuleChange.Refused) {
                     return AircraftLoadoutZonePlanner.ClearZoneResult.Refused((var50 as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason())
                  }

                  throw NoWhenBranchMatchedException()
               }

               var41 = (var50 as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
            }
         }

         val var46: AircraftLoadoutZonePlanner.CountsResult = this.normalizeCounts(state, var41, state.getCounts())
         if (var46 is AircraftLoadoutZonePlanner.CountsResult.Ok) {
            val var44: java.util.Map = (var46 as AircraftLoadoutZonePlanner.CountsResult.Ok).getCounts()
            val var47: java.lang.String = CollectionsKt.firstOrNull(state.loadoutErrors(var41, var44)) as java.lang.String
            if (var47 != null) {
               return AircraftLoadoutZonePlanner.ClearZoneResult.Refused(var47)
            } else {
               val var51: java.lang.Iterable = state.getDefinition().getMounts()
               val `destination$iv$ivx`: java.util.Collection = ArrayList()

               for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                  val mountx: AircraftMountView = `element$iv$iv$iv` as AircraftMountView
                  val var63: AircraftLoadoutZonePlanner.OutsideChange
                  if (zoneIds.contains((`element$iv$iv$iv` as AircraftMountView).getId())) {
                     var63 = null
                  } else {
                     val before: java.lang.String = state.getSelections().get(mountx.getId())
                     val after: java.lang.String = var41.get(mountx.getId()) as java.lang.String
                     if (before == after) {
                        var63 = null
                     } else {
                        var var64: AircraftMountView = mountx
                        val var10001: AircraftStoreView
                        if (before != null) {
                           var10001 = state.getStores().get(before)
                           var64 = mountx
                        } else {
                           var10001 = null
                        }

                        var63 = AircraftLoadoutZonePlanner.OutsideChange(var64, var10001, if (after != null) state.getStores().get(after) else null)
                     }
                  }

                  if (var63 != null) {
                     `destination$iv$ivx`.add(var63)
                  }
               }

               return AircraftLoadoutZonePlanner.ClearZoneResult.Planned(
                  var41, var44, `destination$iv$ivx` as MutableList<AircraftLoadoutZonePlanner.OutsideChange>
               )
            }
         } else if (var46 is AircraftLoadoutZonePlanner.CountsResult.Refused) {
            return AircraftLoadoutZonePlanner.ClearZoneResult.Refused((var46 as AircraftLoadoutZonePlanner.CountsResult.Refused).getReason())
         } else {
            throw NoWhenBranchMatchedException()
         }
      }
   }

   private fun invokePlanChange(
      state: AircraftArmamentSnapshot,
      current: Map<String, String>,
      mountId: String,
      storeId: String?,
      planChange: (Map<String, String>, String, String?) -> Map<String, String>
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.RuleChange {
      var var6: AircraftLoadoutZonePlanner.RuleChange
      try {
         var6 = AircraftLoadoutZonePlanner.RuleChange.Ok(planChange.invoke(current, mountId, storeId) as MutableMap<java.lang.String, java.lang.String>)
      } catch (var16: IllegalArgumentException) {
         val it: java.util.Iterator = state.getDefinition().getMounts().iterator()

         var var22: Any
         while (true) {
            if (!it.hasNext()) {
               var22 = null
               break
            }

            val var12: Any = it.next()
            if ((var12 as AircraftMountView).getId() == mountId) {
               var22 = (AircraftMountView)var12
               break
            }
         }

         label55: {
            var22 = var22
            if (var22 != null) {
               var22 = var22.getName()
               if (var22 != null) {
                  break label55
               }
            }

            var22 = mountId
         }

         label50: {
            val var25: java.lang.String = var16.getMessage()
            if (var25 != null) {
               var26 = if (!StringsKt.isBlank(var25)) var25 else null
               if (var26 != null) {
                  break label50
               }
            }

            var26 = "Loadout rule refused change on $var22"
         }

         var6 = AircraftLoadoutZonePlanner.RuleChange.Refused(var26)
      } catch (var17: Exception) {
         val var10000: java.lang.String = state.getDefinition().getName()
         var var10002: java.lang.String = storeId
         if (storeId == null) {
            var10002 = "<empty>"
         }

         if (loggedPlannerBugs.add("$var10000|$mountId|$var10002")) {
            val var21: Logger = Mod.LOGGER
            var10002 = state.getDefinition().getName()
            var var10004: java.lang.String = storeId
            if (storeId == null) {
               var10004 = "<empty>"
            }

            var21.error("Aircraft loadout planner failed for aircraft '{}' mount '{}' store '{}'", var10002, mountId, var10004, var17)
         }

         var6 = AircraftLoadoutZonePlanner.RuleChange.Refused("Planner error, see log")
      }

      return var6
   }

   private fun buildLoadUnits(
      zone: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone,
      zoneMounts: List<AircraftMountView>,
      store: AircraftStoreView,
      loadedIds: Set<String>
   ): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadUnit> {
      val visited: java.lang.Iterable = zoneMounts
      val mount: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(zoneMounts, 10)), 16))

      for (Object element$iv$iv : $this$associateBy$iv) {
         mount.put((wasLoaded as AircraftMountView).getId(), wasLoaded)
      }

      val byId: java.util.Map = mount
      val var28: HashSet = HashSet()
      val var29: ArrayList = ArrayList()
      val var30: Boolean = zone === AircraftLoadoutZonePlanner.LoadoutZone.WINGS && store.getCategory() == "AIR_TO_AIR"

      for (AircraftMountView mountx : zoneMounts) {
         if (!var28.contains(mountx.getId()) && mountx.getAllowed().contains(store.getId())) {
            var var10000: AircraftMountView
            if (!mountx.getInternal() && !store.getOneSided() && mountx.getMirror() != null) {
               var10000 = byId.get(mountx.getMirror()) as AircraftMountView
               var10000 = if (var10000 == null)
                  null
                  else
                  (
                     if (!var28.contains(var10000.getId()) && var10000.getMirror() == mountx.getId() && var10000.getAllowed().contains(store.getId()))
                        var10000
                        else
                        null
                  )
            } else {
               var10000 = null
            }

            val var79: java.util.List
            if (var10000 != null) {
               var28.add(mountx.getId())
               var28.add(var10000.getId())
               var79 = CollectionsKt.listOf(new AircraftMountView[]{mountx, var10000})
            } else {
               var28.add(mountx.getId())
               var79 = CollectionsKt.listOf(mountx)
            }

            val var46: java.lang.Iterable = var79
            var var80: Boolean
            if (var79 is java.util.Collection && (var79 as java.util.Collection).isEmpty()) {
               var80 = false
            } else {
               val avgZ: java.util.Iterator = var46.iterator()

               while (true) {
                  if (!avgZ.hasNext()) {
                     var80 = false
                     break
                  }

                  if (loadedIds.contains((avgZ.next() as AircraftMountView).getId())) {
                     var80 = true
                     break
                  }
               }
            }

            var var50: java.lang.Iterable = var79
            var `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$flatMap$iv) {
               CollectionsKt.addAll(`destination$iv$ivx`, (`$i$f$mapTo` as AircraftMountView).getPositions())
            }

            var50 = `destination$iv$ivx` as java.util.List
            `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivx` as java.util.List, 10))

            for (Object item$iv$iv : $this$flatMap$iv) {
               `destination$iv$ivx`.add(Math.abs((var65 as Vec3).x))
            }

            val var47: Double = CollectionsKt.averageOfDouble(`destination$iv$ivx` as java.util.List)
            var `$this$flatMap$ivx`: java.lang.Iterable = var79
            var `destination$iv$ivxx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$flatMap$ivx) {
               CollectionsKt.addAll(`destination$iv$ivxx`, (var73 as AircraftMountView).getPositions())
            }

            `$this$flatMap$ivx` = `destination$iv$ivxx` as java.util.List
            `destination$iv$ivxx` = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivxx` as java.util.List, 10))

            for (Object item$iv$iv : $this$flatMap$ivx) {
               `destination$iv$ivxx`.add((var74 as Vec3).z)
            }

            var29.add(
               AircraftLoadoutZonePlanner.LoadUnit(
                  var79,
                  var80,
                  var47,
                  CollectionsKt.averageOfDouble(`destination$iv$ivxx` as java.util.List),
                  (CollectionsKt.first(var79) as AircraftMountView).getId()
               )
            )
         }
      }

      val var34: Comparator = new AircraftLoadoutZonePlanner$buildLoadUnits$$inlined$compareByDescending$1()
      return CollectionsKt.sortedWith(
         var29,
         if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY)
            new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$2(
               new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$1(
                  new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$1(var34)
               )
            )
            else
            (
               if (var30)
                  new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$3(
                     new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$3(
                        new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$2(var34)
                     )
                  )
                  else
                  new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$5(
                     new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenByDescending$4(
                        new AircraftLoadoutZonePlanner$buildLoadUnits$lambda$52$$inlined$thenBy$4(var34)
                     )
                  )
            )
      )
   }

   private fun clearMountsIfSafe(
      state: AircraftArmamentSnapshot,
      mountIds: List<String>,
      protected: Map<String, String>,
      planChange: (Map<String, String>, String, String?) -> Map<String, String>
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.PlanOutcome {
      label42: {
         var choices: java.util.Map = state.getSelections()

         for (java.lang.String id : mountIds) {
            if (choices.containsKey(norm)) {
               val it: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(state, choices, norm, null, planChange)
               if (it !is AircraftLoadoutZonePlanner.RuleChange.Ok) {
                  if (it is AircraftLoadoutZonePlanner.RuleChange.Refused) {
                     return AircraftLoadoutZonePlanner.PlanOutcome.Refused((it as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason())
                  }

                  throw NoWhenBranchMatchedException()
               }

               choices = (it as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
            }
         }

         val var11: java.lang.String = this.protectedConflictReason(state, var3, choices)
         if (var11 != null) {
            return AircraftLoadoutZonePlanner.PlanOutcome.Refused(var11)
         } else {
            val var13: AircraftLoadoutZonePlanner.CountsResult = this.normalizeCounts(state, choices, state.getCounts())
            if (var13 is AircraftLoadoutZonePlanner.CountsResult.Ok) {
               val var12: java.util.Map = (var13 as AircraftLoadoutZonePlanner.CountsResult.Ok).getCounts()
               val var14: java.lang.String = CollectionsKt.firstOrNull(state.loadoutErrors(choices, var12)) as java.lang.String
               return if (var14 != null)
                  AircraftLoadoutZonePlanner.PlanOutcome.Refused(var14)
                  else
                  AircraftLoadoutZonePlanner.PlanOutcome.Planned(choices, var12)
            } else if (var13 is AircraftLoadoutZonePlanner.CountsResult.Refused) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused((var13 as AircraftLoadoutZonePlanner.CountsResult.Refused).getReason())
            } else {
               throw NoWhenBranchMatchedException()
            }
         }
      }
   }

   private fun applyUnitStep(
      state: AircraftArmamentSnapshot,
      currentChoices: Map<String, String>,
      currentCounts: Map<String, Int>,
      mounts: List<AircraftMountView>,
      store: AircraftStoreView,
      copies: Int,
      protected: Map<String, String>,
      isTurret: Boolean,
      planChange: (Map<String, String>, String, String?) -> Map<String, String>
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.PlanOutcome {
      var var26: java.util.Map = currentChoices

      for (AircraftMountView m : mounts) {
         val it: AircraftLoadoutZonePlanner.RuleChange = this.invokePlanChange(state, var26, `$this$firstOrNull$iv`.getId(), store.getId(), planChange)
         if (it !is AircraftLoadoutZonePlanner.RuleChange.Ok) {
            if (it is AircraftLoadoutZonePlanner.RuleChange.Refused) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused((it as AircraftLoadoutZonePlanner.RuleChange.Refused).getReason())
            }

            throw NoWhenBranchMatchedException()
         }

         var26 = (it as AircraftLoadoutZonePlanner.RuleChange.Ok).getChoices()
      }

      val it: java.util.Iterator = mounts.iterator()

      var var10000: Any
      while (true) {
         if (it.hasNext()) {
            val var15: Any = it.next()
            if (var26.get((var15 as AircraftMountView).getId()) == store.getId()) {
               continue
            }

            var10000 = (AircraftStoreView)var15
            break
         }

         var10000 = null
         break
      }

      val var27: AircraftMountView = var10000 as AircraftMountView
      if (var10000 as AircraftMountView != null) {
         return AircraftLoadoutZonePlanner.PlanOutcome.Refused("Loadout rules prevent keeping ${store.getName()} on ${var27.getName()}")
      } else {
         if (!isTurret) {
            val var28: java.lang.String = this.protectedConflictReason(state, var7, var26)
            if (var28 != null) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused(var28)
            }
         }

         val var29: LinkedHashMap = LinkedHashMap()

         for (Entry var34 : var26.entrySet()) {
            val var35: java.lang.String = var34.getKey() as java.lang.String
            val var38: java.lang.String = var34.getValue() as java.lang.String
            val kept: java.util.Iterator = state.getDefinition().getMounts().iterator()

            while (true) {
               if (!kept.hasNext()) {
                  var10000 = null
                  break
               }

               val `$i$f$any`: Any = kept.next()
               if ((`$i$f$any` as AircraftMountView).getId() == var35) {
                  var10000 = `$i$f$any`
                  break
               }
            }

            var10000 = var10000 as AircraftMountView
            if (var10000 as AircraftMountView == null) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused("Unknown station $var35")
            }

            var10000 = state.getStores().get(var38)
            if (var10000 == null) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused("Store $var38 is unavailable for ${((AircraftMountView)var10000).getName()}")
            }

            if (!((AircraftMountView)var10000).getAllowed().contains(var38)) {
               return AircraftLoadoutZonePlanner.PlanOutcome.Refused("${var10000.getName()} is not approved for ${((AircraftMountView)var10000).getName()}")
            }

            val var42: Int = state.maxCopies((AircraftMountView)var10000, var10000)
            val var44: java.lang.Iterable = mounts
            var var53: Boolean
            if (mounts is java.util.Collection && (mounts as java.util.Collection).isEmpty()) {
               var53 = false
            } else {
               val var48: java.util.Iterator = var44.iterator()

               while (true) {
                  if (!var48.hasNext()) {
                     var53 = false
                     break
                  }

                  if ((var48.next() as AircraftMountView).getId() == var35) {
                     var53 = true
                     break
                  }
               }
            }

            val var54: Int
            if (var53) {
               if (1 > copies || copies > var42) {
                  return AircraftLoadoutZonePlanner.PlanOutcome.Refused("$copies exceeds the limit of $var42 on ${((AircraftMountView)var10000).getName()}")
               }

               var54 = copies
            } else {
               val var55: Int = currentCounts.get(var35) as Int
               val var56: Int
               if (var55 != null) {
                  var56 = var55
               } else {
                  val var57: Int = state.getCounts().get(var35)
                  if (var57 != null) {
                     var56 = var57
                  } else if (((AircraftMountView)var10000).getInternal()) {
                     var56 = 1
                  } else {
                     val var58: Int = var10000.getFixedRackCount()
                     var56 = (var58 ?: 1).toInt()
                  }
               }

               if (1 > var56 || var56 > var42) {
                  return AircraftLoadoutZonePlanner.PlanOutcome.Refused("$var56 exceeds the limit of $var42 on ${((AircraftMountView)var10000).getName()}")
               }

               var54 = var56
            }

            var29.put(var35, var54)
         }

         val var32: java.lang.String = CollectionsKt.firstOrNull(state.loadoutErrors(var26, var29)) as java.lang.String
         return if (var32 != null)
            AircraftLoadoutZonePlanner.PlanOutcome.Refused(var32)
            else
            AircraftLoadoutZonePlanner.PlanOutcome.Planned(var26, var29)
      }
   }

   private fun protectedConflictReason(state: AircraftArmamentSnapshot, protected: Map<String, String>, proposed: Map<String, String>): String? {
      for (Entry var5 : protected.entrySet()) {
         val id: java.lang.String = var5.getKey() as java.lang.String
         val expectedStoreId: java.lang.String = var5.getValue() as java.lang.String
         if (!(proposed.get(id) == expectedStoreId)) {
            val var12: java.util.Iterator = state.getDefinition().getMounts().iterator()

            var var10000: Any
            while (true) {
               if (var12.hasNext()) {
                  val `element$iv`: Any = var12.next()
                  if (!((`element$iv` as AircraftMountView).getId() == id)) {
                     continue
                  }

                  var10000 = (AircraftMountView)`element$iv`
                  break
               }

               var10000 = null
               break
            }

            label29: {
               var10000 = var10000
               if (var10000 != null) {
                  var10000 = var10000.getName()
                  if (var10000 != null) {
                     break label29
                  }
               }

               var10000 = id
            }

            label24: {
               val var18: AircraftStoreView = state.getStores().get(expectedStoreId)
               if (var18 != null) {
                  var19 = var18.getName()
                  if (var19 != null) {
                     break label24
                  }
               }

               var19 = expectedStoreId
            }

            return "Would change $var10000, which holds $var19"
         }
      }

      return null
   }

   private fun normalizeCounts(state: AircraftArmamentSnapshot, choices: Map<String, String>, sourceCounts: Map<String, Int>): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.CountsResult {
      val out: LinkedHashMap = LinkedHashMap()

      for (Entry var6 : choices.entrySet()) {
         val id: java.lang.String = var6.getKey() as java.lang.String
         val chosen: java.lang.String = var6.getValue() as java.lang.String
         val var13: java.util.Iterator = state.getDefinition().getMounts().iterator()

         var var10000: Any
         while (true) {
            if (!var13.hasNext()) {
               var10000 = null
               break
            }

            val `element$iv`: Any = var13.next()
            if ((`element$iv` as AircraftMountView).getId() == id) {
               var10000 = (AircraftStoreView)`element$iv`
               break
            }
         }

         var10000 = var10000 as AircraftMountView
         if (var10000 as AircraftMountView == null) {
            return AircraftLoadoutZonePlanner.CountsResult.Refused("Unknown station $id")
         }

         var10000 = state.getStores().get(chosen)
         if (var10000 == null) {
            return AircraftLoadoutZonePlanner.CountsResult.Refused("Store $chosen is unavailable for ${((AircraftMountView)var10000).getName()}")
         }

         if (!((AircraftMountView)var10000).getAllowed().contains(chosen)) {
            return AircraftLoadoutZonePlanner.CountsResult.Refused("${var10000.getName()} is not approved for ${((AircraftMountView)var10000).getName()}")
         }

         val var17: Int = state.maxCopies((AircraftMountView)var10000, var10000)
         val var22: Int = sourceCounts.get(id) as Int
         val var23: Int
         if (var22 != null) {
            var23 = var22
         } else if (((AircraftMountView)var10000).getInternal()) {
            var23 = 1
         } else {
            val var24: Int = var10000.getFixedRackCount()
            var23 = (var24 ?: 1).toInt()
         }

         if (1 > var23 || var23 > var17) {
            return AircraftLoadoutZonePlanner.CountsResult.Refused("$var23 exceeds the limit of $var17 on ${((AircraftMountView)var10000).getName()}")
         }

         out.put(id, var23)
      }

      return AircraftLoadoutZonePlanner.CountsResult.Ok(out)
   }

   @JvmStatic
   fun {
      val var10000: KeySetView = ConcurrentHashMap.newKeySet()
      loggedPlannerBugs = var10000
   }

   public data class AffordableCap(maxIndex: Int, blockedReason: String?) {
      public final val maxIndex: Int
      public final val blockedReason: String?

      init {
         this.maxIndex = maxIndex
         this.blockedReason = blockedReason
      }

      public operator fun component1(): Int {
         return this.maxIndex
      }

      public operator fun component2(): String? {
         return this.blockedReason
      }

      public fun copy(maxIndex: Int = this.maxIndex, blockedReason: String? = this.blockedReason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.AffordableCap {
         return AircraftLoadoutZonePlanner.AffordableCap(maxIndex, blockedReason)
      }

      public override fun toString(): String {
         return "AffordableCap(maxIndex=${this.maxIndex}, blockedReason=${this.blockedReason})"
      }

      public override fun hashCode(): Int {
         return Integer.hashCode(this.maxIndex) * 31 + (if (this.blockedReason == null) 0 else this.blockedReason.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.AffordableCap) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.AffordableCap = other as AircraftLoadoutZonePlanner.AffordableCap
            if (this.maxIndex != (other as AircraftLoadoutZonePlanner.AffordableCap).maxIndex) {
               return false
            } else {
               return this.blockedReason == var2.blockedReason
            }
         }
      }
   }

   public sealed class ClearZoneResult protected constructor() {
      public object AlreadyEmpty : AircraftLoadoutZonePlanner.ClearZoneResult()

      public data class Planned(choices: Map<String, String>,
         counts: Map<String, Int>,
         outsideChanges: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.OutsideChange>
      ) : AircraftLoadoutZonePlanner.ClearZoneResult() {
         public final val choices: Map<String, String>
         public final val counts: Map<String, Int>
         public final val outsideChanges: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.OutsideChange>

         init {
            this.choices = choices
            this.counts = counts
            this.outsideChanges = outsideChanges
         }

         public operator fun component1(): Map<String, String> {
            return this.choices
         }

         public operator fun component2(): Map<String, Int> {
            return this.counts
         }

         public operator fun component3(): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.OutsideChange> {
            return this.outsideChanges
         }

         public fun copy(
            choices: Map<String, String> = this.choices,
            counts: Map<String, Int> = this.counts,
            outsideChanges: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.OutsideChange> = this.outsideChanges
         ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.ClearZoneResult.Planned {
            return AircraftLoadoutZonePlanner.ClearZoneResult.Planned(choices, counts, outsideChanges)
         }

         public override fun toString(): String {
            return "Planned(choices=${this.choices}, counts=${this.counts}, outsideChanges=${this.outsideChanges})"
         }

         public override fun hashCode(): Int {
            return (this.choices.hashCode() * 31 + this.counts.hashCode()) * 31 + this.outsideChanges.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.ClearZoneResult.Planned) {
               return false
            } else {
               val var2: AircraftLoadoutZonePlanner.ClearZoneResult.Planned = other as AircraftLoadoutZonePlanner.ClearZoneResult.Planned
               if (!(this.choices == (other as AircraftLoadoutZonePlanner.ClearZoneResult.Planned).choices)) {
                  return false
               } else if (!(this.counts == var2.counts)) {
                  return false
               } else {
                  return this.outsideChanges == var2.outsideChanges
               }
            }
         }
      }

      public data class Refused(reason: String) : AircraftLoadoutZonePlanner.ClearZoneResult() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.ClearZoneResult.Refused {
            return AircraftLoadoutZonePlanner.ClearZoneResult.Refused(reason)
         }

         public override fun toString(): String {
            return "Refused(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.ClearZoneResult.Refused) {
               return false
            } else {
               return this.reason == (other as AircraftLoadoutZonePlanner.ClearZoneResult.Refused).reason
            }
         }
      }
   }

   private sealed class CountsResult protected constructor() {
      public data class Ok(counts: Map<String, Int>) : AircraftLoadoutZonePlanner.CountsResult() {
         public final val counts: Map<String, Int>

         init {
            this.counts = counts
         }

         public operator fun component1(): Map<String, Int> {
            return this.counts
         }

         public fun copy(counts: Map<String, Int> = this.counts): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.CountsResult.Ok {
            return AircraftLoadoutZonePlanner.CountsResult.Ok(counts)
         }

         public override fun toString(): String {
            return "Ok(counts=${this.counts})"
         }

         public override fun hashCode(): Int {
            return this.counts.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.CountsResult.Ok) {
               return false
            } else {
               return this.counts == (other as AircraftLoadoutZonePlanner.CountsResult.Ok).counts
            }
         }
      }

      public data class Refused(reason: String) : AircraftLoadoutZonePlanner.CountsResult() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.CountsResult.Refused {
            return AircraftLoadoutZonePlanner.CountsResult.Refused(reason)
         }

         public override fun toString(): String {
            return "Refused(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.CountsResult.Refused) {
               return false
            } else {
               return this.reason == (other as AircraftLoadoutZonePlanner.CountsResult.Refused).reason
            }
         }
      }
   }

   private data class LoadUnit(mounts: List<AircraftMountView>, priorityWasLoaded: Boolean, radialX: Double, zCoord: Double, idKey: String) {
      public final val mounts: List<AircraftMountView>
      public final val priorityWasLoaded: Boolean
      public final val radialX: Double
      public final val zCoord: Double
      public final val idKey: String

      init {
         this.mounts = mounts
         this.priorityWasLoaded = priorityWasLoaded
         this.radialX = radialX
         this.zCoord = zCoord
         this.idKey = idKey
      }

      public operator fun component1(): List<AircraftMountView> {
         return this.mounts
      }

      public operator fun component2(): Boolean {
         return this.priorityWasLoaded
      }

      public operator fun component3(): Double {
         return this.radialX
      }

      public operator fun component4(): Double {
         return this.zCoord
      }

      public operator fun component5(): String {
         return this.idKey
      }

      public fun copy(
         mounts: List<AircraftMountView> = this.mounts,
         priorityWasLoaded: Boolean = this.priorityWasLoaded,
         radialX: Double = this.radialX,
         zCoord: Double = this.zCoord,
         idKey: String = this.idKey
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadUnit {
         return AircraftLoadoutZonePlanner.LoadUnit(mounts, priorityWasLoaded, radialX, zCoord, idKey)
      }

      public override fun toString(): String {
         return "LoadUnit(mounts=${this.mounts}, priorityWasLoaded=${this.priorityWasLoaded}, radialX=${this.radialX}, zCoord=${this.zCoord}, idKey=${this.idKey})"
      }

      public override fun hashCode(): Int {
         return (
                  ((this.mounts.hashCode() * 31 + java.lang.Boolean.hashCode(this.priorityWasLoaded)) * 31 + java.lang.Double.hashCode(this.radialX)) * 31
                     + java.lang.Double.hashCode(this.zCoord)
               )
               * 31
            + this.idKey.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.LoadUnit) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.LoadUnit = other as AircraftLoadoutZonePlanner.LoadUnit
            if (!(this.mounts == (other as AircraftLoadoutZonePlanner.LoadUnit).mounts)) {
               return false
            } else if (this.priorityWasLoaded != var2.priorityWasLoaded) {
               return false
            } else if (java.lang.Double.compare(this.radialX, var2.radialX) != 0) {
               return false
            } else if (java.lang.Double.compare(this.zCoord, var2.zCoord) != 0) {
               return false
            } else {
               return this.idKey == var2.idKey
            }
         }
      }
   }

   public enum class LoadoutZone(label: String) {
      WINGS("Wings"),
      FUSELAGE("Fuselage"),
      BOMB_BAY("Bomb Bay")
      public final val label: String

      init {
         this.label = label;
      }

      @JvmStatic
      fun getEntries(): EnumEntries<AircraftLoadoutZonePlanner.LoadoutZone> {
         return $ENTRIES
      }
   }

   public sealed class MirrorOutcome protected constructor() {
      public data class BothSides(mirror: AircraftMountView, choices: Map<String, String>) : AircraftLoadoutZonePlanner.MirrorOutcome() {
         public final val mirror: AircraftMountView
         public final val choices: Map<String, String>

         init {
            this.mirror = mirror
            this.choices = choices
         }

         public operator fun component1(): AircraftMountView {
            return this.mirror
         }

         public operator fun component2(): Map<String, String> {
            return this.choices
         }

         public fun copy(mirror: AircraftMountView = this.mirror, choices: Map<String, String> = this.choices): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome.BothSides {
            return AircraftLoadoutZonePlanner.MirrorOutcome.BothSides(mirror, choices)
         }

         public override fun toString(): String {
            return "BothSides(mirror=${this.mirror}, choices=${this.choices})"
         }

         public override fun hashCode(): Int {
            return this.mirror.hashCode() * 31 + this.choices.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.MirrorOutcome.BothSides) {
               return false
            } else {
               val var2: AircraftLoadoutZonePlanner.MirrorOutcome.BothSides = other as AircraftLoadoutZonePlanner.MirrorOutcome.BothSides
               if (!(this.mirror == (other as AircraftLoadoutZonePlanner.MirrorOutcome.BothSides).mirror)) {
                  return false
               } else {
                  return this.choices == var2.choices
               }
            }
         }
      }

      public object NoMirror : AircraftLoadoutZonePlanner.MirrorOutcome()

      public data class OneSideByChoice(reason: String, shiftHeld: Boolean) : AircraftLoadoutZonePlanner.MirrorOutcome() {
         public final val reason: String
         public final val shiftHeld: Boolean

         init {
            this.reason = reason
            this.shiftHeld = shiftHeld
         }

         public operator fun component1(): String {
            return this.reason
         }

         public operator fun component2(): Boolean {
            return this.shiftHeld
         }

         public fun copy(reason: String = this.reason, shiftHeld: Boolean = this.shiftHeld): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice {
            return AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice(reason, shiftHeld)
         }

         public override fun toString(): String {
            return "OneSideByChoice(reason=${this.reason}, shiftHeld=${this.shiftHeld})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode() * 31 + java.lang.Boolean.hashCode(this.shiftHeld)
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice) {
               return false
            } else {
               val var2: AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice = other as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice
               if (!(this.reason == (other as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice).reason)) {
                  return false
               } else {
                  return this.shiftHeld == var2.shiftHeld
               }
            }
         }
      }

      public data class OneSideForced(mirror: AircraftMountView, reason: String) : AircraftLoadoutZonePlanner.MirrorOutcome() {
         public final val mirror: AircraftMountView
         public final val reason: String

         init {
            this.mirror = mirror
            this.reason = reason
         }

         public operator fun component1(): AircraftMountView {
            return this.mirror
         }

         public operator fun component2(): String {
            return this.reason
         }

         public fun copy(mirror: AircraftMountView = this.mirror, reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced {
            return AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced(mirror, reason)
         }

         public override fun toString(): String {
            return "OneSideForced(mirror=${this.mirror}, reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.mirror.hashCode() * 31 + this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced) {
               return false
            } else {
               val var2: AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced = other as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced
               if (!(this.mirror == (other as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced).mirror)) {
                  return false
               } else {
                  return this.reason == var2.reason
               }
            }
         }
      }
   }

   public data class OutsideChange(mount: AircraftMountView, oldStore: AircraftStoreView?, newStore: AircraftStoreView?) {
      public final val mount: AircraftMountView
      public final val oldStore: AircraftStoreView?
      public final val newStore: AircraftStoreView?

      init {
         this.mount = mount
         this.oldStore = oldStore
         this.newStore = newStore
      }

      public fun describe(): String {
         var var1: java.lang.String
         if (this.newStore == null) {
            label14: {
               if (this.oldStore != null) {
                  var1 = this.oldStore.getName()
                  if (var1 != null) {
                     break label14
                  }
               }

               var1 = "equipment"
            }

            var1 = "Also removes $var1 from ${this.mount.getName()}"
         } else {
            var1 = "Also fits ${this.newStore.getName()} on ${this.mount.getName()}"
         }

         return var1
      }

      public operator fun component1(): AircraftMountView {
         return this.mount
      }

      public operator fun component2(): AircraftStoreView? {
         return this.oldStore
      }

      public operator fun component3(): AircraftStoreView? {
         return this.newStore
      }

      public fun copy(mount: AircraftMountView = this.mount, oldStore: AircraftStoreView? = this.oldStore, newStore: AircraftStoreView? = this.newStore): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.OutsideChange {
         return AircraftLoadoutZonePlanner.OutsideChange(mount, oldStore, newStore)
      }

      public override fun toString(): String {
         return "OutsideChange(mount=${this.mount}, oldStore=${this.oldStore}, newStore=${this.newStore})"
      }

      public override fun hashCode(): Int {
         return (this.mount.hashCode() * 31 + (if (this.oldStore == null) 0 else this.oldStore.hashCode())) * 31
            + (if (this.newStore == null) 0 else this.newStore.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.OutsideChange) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.OutsideChange = other as AircraftLoadoutZonePlanner.OutsideChange
            if (!(this.mount == (other as AircraftLoadoutZonePlanner.OutsideChange).mount)) {
               return false
            } else if (!(this.oldStore == var2.oldStore)) {
               return false
            } else {
               return this.newStore == var2.newStore
            }
         }
      }
   }

   public sealed class PlanOutcome protected constructor() {
      public data class Planned(choices: Map<String, String>, counts: Map<String, Int>) : AircraftLoadoutZonePlanner.PlanOutcome() {
         public final val choices: Map<String, String>
         public final val counts: Map<String, Int>

         init {
            this.choices = choices
            this.counts = counts
         }

         public operator fun component1(): Map<String, String> {
            return this.choices
         }

         public operator fun component2(): Map<String, Int> {
            return this.counts
         }

         public fun copy(choices: Map<String, String> = this.choices, counts: Map<String, Int> = this.counts): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.PlanOutcome.Planned {
            return AircraftLoadoutZonePlanner.PlanOutcome.Planned(choices, counts)
         }

         public override fun toString(): String {
            return "Planned(choices=${this.choices}, counts=${this.counts})"
         }

         public override fun hashCode(): Int {
            return this.choices.hashCode() * 31 + this.counts.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.PlanOutcome.Planned) {
               return false
            } else {
               val var2: AircraftLoadoutZonePlanner.PlanOutcome.Planned = other as AircraftLoadoutZonePlanner.PlanOutcome.Planned
               if (!(this.choices == (other as AircraftLoadoutZonePlanner.PlanOutcome.Planned).choices)) {
                  return false
               } else {
                  return this.counts == var2.counts
               }
            }
         }
      }

      public data class Refused(reason: String) : AircraftLoadoutZonePlanner.PlanOutcome() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.PlanOutcome.Refused {
            return AircraftLoadoutZonePlanner.PlanOutcome.Refused(reason)
         }

         public override fun toString(): String {
            return "Refused(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.PlanOutcome.Refused) {
               return false
            } else {
               return this.reason == (other as AircraftLoadoutZonePlanner.PlanOutcome.Refused).reason
            }
         }
      }
   }

   private sealed class RuleChange protected constructor() {
      public data class Ok(choices: Map<String, String>) : AircraftLoadoutZonePlanner.RuleChange() {
         public final val choices: Map<String, String>

         init {
            this.choices = choices
         }

         public operator fun component1(): Map<String, String> {
            return this.choices
         }

         public fun copy(choices: Map<String, String> = this.choices): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.RuleChange.Ok {
            return AircraftLoadoutZonePlanner.RuleChange.Ok(choices)
         }

         public override fun toString(): String {
            return "Ok(choices=${this.choices})"
         }

         public override fun hashCode(): Int {
            return this.choices.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.RuleChange.Ok) {
               return false
            } else {
               return this.choices == (other as AircraftLoadoutZonePlanner.RuleChange.Ok).choices
            }
         }
      }

      public data class Refused(reason: String) : AircraftLoadoutZonePlanner.RuleChange() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.RuleChange.Refused {
            return AircraftLoadoutZonePlanner.RuleChange.Refused(reason)
         }

         public override fun toString(): String {
            return "Refused(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.RuleChange.Refused) {
               return false
            } else {
               return this.reason == (other as AircraftLoadoutZonePlanner.RuleChange.Refused).reason
            }
         }
      }
   }

   public data class SliderOption(store: AircraftStoreView,
      tab: AircraftLoadoutTab,
      subTab: AircraftTargetingSubTab,
      currentTotal: Int,
      currentStepIndex: Int,
      steps: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep>,
      maxTotal: Int,
      perUnitMassKg: Double,
      lockedTurret: Boolean,
      blockedReason: String? = null,
      limitReason: String? = null
   ) {
      public final val store: AircraftStoreView
      public final val tab: AircraftLoadoutTab
      public final val subTab: AircraftTargetingSubTab
      public final val currentTotal: Int
      public final val currentStepIndex: Int
      public final val steps: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep>
      public final val maxTotal: Int
      public final val perUnitMassKg: Double
      public final val lockedTurret: Boolean
      public final val blockedReason: String?
      public final val limitReason: String?

      public final val canAdjust: Boolean
         public final get() {
            return this.steps.size() > 1
         }


      init {
         this.store = store
         this.tab = tab
         this.subTab = subTab
         this.currentTotal = currentTotal
         this.currentStepIndex = currentStepIndex
         this.steps = steps
         this.maxTotal = maxTotal
         this.perUnitMassKg = perUnitMassKg
         this.lockedTurret = lockedTurret
         this.blockedReason = blockedReason
         this.limitReason = limitReason
      }

      public operator fun component1(): AircraftStoreView {
         return this.store
      }

      public operator fun component2(): AircraftLoadoutTab {
         return this.tab
      }

      public operator fun component3(): AircraftTargetingSubTab {
         return this.subTab
      }

      public operator fun component4(): Int {
         return this.currentTotal
      }

      public operator fun component5(): Int {
         return this.currentStepIndex
      }

      public operator fun component6(): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep> {
         return this.steps
      }

      public operator fun component7(): Int {
         return this.maxTotal
      }

      public operator fun component8(): Double {
         return this.perUnitMassKg
      }

      public operator fun component9(): Boolean {
         return this.lockedTurret
      }

      public operator fun component10(): String? {
         return this.blockedReason
      }

      public operator fun component11(): String? {
         return this.limitReason
      }

      public fun copy(
         store: AircraftStoreView = this.store,
         tab: AircraftLoadoutTab = this.tab,
         subTab: AircraftTargetingSubTab = this.subTab,
         currentTotal: Int = this.currentTotal,
         currentStepIndex: Int = this.currentStepIndex,
         steps: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep> = this.steps,
         maxTotal: Int = this.maxTotal,
         perUnitMassKg: Double = this.perUnitMassKg,
         lockedTurret: Boolean = this.lockedTurret,
         blockedReason: String? = this.blockedReason,
         limitReason: String? = this.limitReason
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderOption {
         return AircraftLoadoutZonePlanner.SliderOption(
            store, tab, subTab, currentTotal, currentStepIndex, steps, maxTotal, perUnitMassKg, lockedTurret, blockedReason, limitReason
         )
      }

      public override fun toString(): String {
         return "SliderOption(store=${this.store}, tab=${this.tab}, subTab=${this.subTab}, currentTotal=${this.currentTotal}, currentStepIndex=${this.currentStepIndex}, steps=${this.steps}, maxTotal=${this.maxTotal}, perUnitMassKg=${this.perUnitMassKg}, lockedTurret=${this.lockedTurret}, blockedReason=${this.blockedReason}, limitReason=${this.limitReason})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        ((this.store.hashCode() * 31 + this.tab.hashCode()) * 31 + this.subTab.hashCode()) * 31
                                                                           + Integer.hashCode(this.currentTotal)
                                                                     )
                                                                     * 31
                                                                  + Integer.hashCode(this.currentStepIndex)
                                                            )
                                                            * 31
                                                         + this.steps.hashCode()
                                                   )
                                                   * 31
                                                + Integer.hashCode(this.maxTotal)
                                          )
                                          * 31
                                       + java.lang.Double.hashCode(this.perUnitMassKg)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.lockedTurret)
                        )
                        * 31
                     + (if (this.blockedReason == null) 0 else this.blockedReason.hashCode())
               )
               * 31
            + (if (this.limitReason == null) 0 else this.limitReason.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.SliderOption) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.SliderOption = other as AircraftLoadoutZonePlanner.SliderOption
            if (!(this.store == (other as AircraftLoadoutZonePlanner.SliderOption).store)) {
               return false
            } else if (this.tab != var2.tab) {
               return false
            } else if (this.subTab != var2.subTab) {
               return false
            } else if (this.currentTotal != var2.currentTotal) {
               return false
            } else if (this.currentStepIndex != var2.currentStepIndex) {
               return false
            } else if (!(this.steps == var2.steps)) {
               return false
            } else if (this.maxTotal != var2.maxTotal) {
               return false
            } else if (java.lang.Double.compare(this.perUnitMassKg, var2.perUnitMassKg) != 0) {
               return false
            } else if (this.lockedTurret != var2.lockedTurret) {
               return false
            } else if (!(this.blockedReason == var2.blockedReason)) {
               return false
            } else {
               return this.limitReason == var2.limitReason
            }
         }
      }
   }

   public data class SliderStep(total: Int, choices: Map<String, String>, counts: Map<String, Int>, affectedMounts: Set<String>) {
      public final val total: Int
      public final val choices: Map<String, String>
      public final val counts: Map<String, Int>
      public final val affectedMounts: Set<String>

      init {
         this.total = total
         this.choices = choices
         this.counts = counts
         this.affectedMounts = affectedMounts
      }

      public operator fun component1(): Int {
         return this.total
      }

      public operator fun component2(): Map<String, String> {
         return this.choices
      }

      public operator fun component3(): Map<String, Int> {
         return this.counts
      }

      public operator fun component4(): Set<String> {
         return this.affectedMounts
      }

      public fun copy(
         total: Int = this.total,
         choices: Map<String, String> = this.choices,
         counts: Map<String, Int> = this.counts,
         affectedMounts: Set<String> = this.affectedMounts
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep {
         return AircraftLoadoutZonePlanner.SliderStep(total, choices, counts, affectedMounts)
      }

      public override fun toString(): String {
         return "SliderStep(total=${this.total}, choices=${this.choices}, counts=${this.counts}, affectedMounts=${this.affectedMounts})"
      }

      public override fun hashCode(): Int {
         return ((Integer.hashCode(this.total) * 31 + this.choices.hashCode()) * 31 + this.counts.hashCode()) * 31 + this.affectedMounts.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.SliderStep) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.SliderStep = other as AircraftLoadoutZonePlanner.SliderStep
            if (this.total != (other as AircraftLoadoutZonePlanner.SliderStep).total) {
               return false
            } else if (!(this.choices == var2.choices)) {
               return false
            } else if (!(this.counts == var2.counts)) {
               return false
            } else {
               return this.affectedMounts == var2.affectedMounts
            }
         }
      }
   }

   public data class StationProposal(choices: Map<String, String>,
      counts: Map<String, Int>,
      mirrorOutcome: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome
   ) {
      public final val choices: Map<String, String>
      public final val counts: Map<String, Int>
      public final val mirrorOutcome: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome

      init {
         this.choices = choices
         this.counts = counts
         this.mirrorOutcome = mirrorOutcome
      }

      public operator fun component1(): Map<String, String> {
         return this.choices
      }

      public operator fun component2(): Map<String, Int> {
         return this.counts
      }

      public operator fun component3(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome {
         return this.mirrorOutcome
      }

      public fun copy(
         choices: Map<String, String> = this.choices,
         counts: Map<String, Int> = this.counts,
         mirrorOutcome: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.MirrorOutcome = this.mirrorOutcome
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal {
         return AircraftLoadoutZonePlanner.StationProposal(choices, counts, mirrorOutcome)
      }

      public override fun toString(): String {
         return "StationProposal(choices=${this.choices}, counts=${this.counts}, mirrorOutcome=${this.mirrorOutcome})"
      }

      public override fun hashCode(): Int {
         return (this.choices.hashCode() * 31 + this.counts.hashCode()) * 31 + this.mirrorOutcome.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutZonePlanner.StationProposal) {
            return false
         } else {
            val var2: AircraftLoadoutZonePlanner.StationProposal = other as AircraftLoadoutZonePlanner.StationProposal
            if (!(this.choices == (other as AircraftLoadoutZonePlanner.StationProposal).choices)) {
               return false
            } else if (!(this.counts == var2.counts)) {
               return false
            } else {
               return this.mirrorOutcome == var2.mirrorOutcome
            }
         }
      }
   }

   public sealed class StationProposalResult protected constructor() {
      public data class Planned(proposal: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal) : AircraftLoadoutZonePlanner.StationProposalResult() {
         public final val proposal: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal

         init {
            this.proposal = proposal
         }

         public operator fun component1(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal {
            return this.proposal
         }

         public fun copy(proposal: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal = this.proposal): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposalResult.Planned {
            return AircraftLoadoutZonePlanner.StationProposalResult.Planned(proposal)
         }

         public override fun toString(): String {
            return "Planned(proposal=${this.proposal})"
         }

         public override fun hashCode(): Int {
            return this.proposal.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.StationProposalResult.Planned) {
               return false
            } else {
               return this.proposal == (other as AircraftLoadoutZonePlanner.StationProposalResult.Planned).proposal
            }
         }
      }

      public data class Refused(reason: String) : AircraftLoadoutZonePlanner.StationProposalResult() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposalResult.Refused {
            return AircraftLoadoutZonePlanner.StationProposalResult.Refused(reason)
         }

         public override fun toString(): String {
            return "Refused(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftLoadoutZonePlanner.StationProposalResult.Refused) {
               return false
            } else {
               return this.reason == (other as AircraftLoadoutZonePlanner.StationProposalResult.Refused).reason
            }
         }
      }
   }
}
