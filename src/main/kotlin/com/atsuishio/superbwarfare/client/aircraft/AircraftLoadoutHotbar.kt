package com.atsuishio.superbwarfare.client.aircraft

import java.util.ArrayList
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

internal object AircraftLoadoutHotbar {
   public const val SLOT_SIZE: Int = 18
   public const val FRAME_PAD: Int = 3
   public const val BAR_HEIGHT: Int = 24
   public const val BAY_DIVIDER_WIDTH: Int = 6
   public const val BOTTOM_MARGIN: Int = 20
   public const val HOTBAR_TOP_FROM_BOTTOM: Int = 44
   public const val PAGING_ARROW_WIDTH: Int = 14
   public const val PAGING_ARROW_GAP: Int = 3
   public const val CENTERLINE_EPSILON: Double = 0.15
   private final val SINGLE_ITEM_CATEGORIES: Set<String> =
      SetsKt.setOf(new java.lang.String[]{"GUN_POD", "GUN_TURRET", "TARGETING_POD", "ECM_POD", "ELECTRONIC_SUPPORT", "FUEL_TANK", "VISUAL_ONLY"})

   public fun externalStations(definition: AircraftDefinitionView): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station> {
      var `$this$mapIndexed$iv`: java.lang.Iterable = definition.getMounts()
      var `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filterNot$iv) {
         if (!(`element$iv$iv` as AircraftMountView).getInternal()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      `$this$mapIndexed$iv` = `destination$iv$iv` as java.util.List
      `destination$iv$iv` = ArrayList()

      for (Object element$iv$ivx : $this$filterNot$iv) {
         val var40: AircraftMountView = `element$iv$ivx` as AircraftMountView
         val `$this$mapIndexed$ivx`: java.lang.Iterable = (`element$iv$ivx` as AircraftMountView).getPositions()
         val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$ivx`, 10))
         var pos: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$ivx) {
            val var19: Int = pos++
            if (var19 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            `destination$iv$ivx`.add(Triple(var40, var19, `item$iv$iv` as Vec3))
         }

         CollectionsKt.addAll(`destination$iv$iv`, `destination$iv$ivx` as java.util.List)
      }

      `$this$mapIndexed$iv` = CollectionsKt.sortedWith(
         `destination$iv$iv` as java.util.List,
         new AircraftLoadoutHotbar$externalStations$$inlined$thenBy$2(
            new AircraftLoadoutHotbar$externalStations$$inlined$thenBy$1(
               new AircraftLoadoutHotbar$externalStations$$inlined$thenByDescending$1(
                  new AircraftLoadoutHotbar$externalStations$$inlined$compareByDescending$1()
               )
            )
         )
      )
      `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$iv`, 10))
      var var37: Int = 0

      for (Object item$iv$iv : $this$filterNot$iv) {
         val var44: Int = var37++
         if (var44 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         `destination$iv$iv`.add(
            AircraftLoadoutHotbar.Station(
               (var42 as Triple).component1() as AircraftMountView,
               (var42 as Triple).component3() as Vec3,
               var44 + 1,
               ((var42 as Triple).component2() as java.lang.Number).toInt()
            )
         )
      }

      return `destination$iv$iv` as MutableList<AircraftLoadoutHotbar.Station>
   }

   public fun internalStations(definition: AircraftDefinitionView): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station> {
      var `$this$mapIndexed$iv`: java.lang.Iterable = definition.getMounts()
      var `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if ((`element$iv$iv` as AircraftMountView).getInternal()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      `$this$mapIndexed$iv` = `destination$iv$iv` as java.util.List
      `destination$iv$iv` = ArrayList()

      for (Object element$iv$ivx : $this$filter$iv) {
         val var40: AircraftMountView = `element$iv$ivx` as AircraftMountView
         val `$this$mapIndexed$ivx`: java.lang.Iterable = (`element$iv$ivx` as AircraftMountView).getPositions()
         val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$ivx`, 10))
         var pos: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$ivx) {
            val var19: Int = pos++
            if (var19 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            `destination$iv$ivx`.add(Triple(var40, var19, `item$iv$iv` as Vec3))
         }

         CollectionsKt.addAll(`destination$iv$iv`, `destination$iv$ivx` as java.util.List)
      }

      `$this$mapIndexed$iv` = CollectionsKt.sortedWith(
         `destination$iv$iv` as java.util.List,
         new AircraftLoadoutHotbar$internalStations$$inlined$thenBy$2(
            new AircraftLoadoutHotbar$internalStations$$inlined$thenBy$1(
               new AircraftLoadoutHotbar$internalStations$$inlined$thenByDescending$1(
                  new AircraftLoadoutHotbar$internalStations$$inlined$compareByDescending$1()
               )
            )
         )
      )
      `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$iv`, 10))
      var var37: Int = 0

      for (Object item$iv$iv : $this$filter$iv) {
         val var44: Int = var37++
         if (var44 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         `destination$iv$iv`.add(
            AircraftLoadoutHotbar.Station(
               (var42 as Triple).component1() as AircraftMountView,
               (var42 as Triple).component3() as Vec3,
               var44 + 1,
               ((var42 as Triple).component2() as java.lang.Number).toInt()
            )
         )
      }

      return `destination$iv$iv` as MutableList<AircraftLoadoutHotbar.Station>
   }

   public fun perPylonCopies(state: AircraftArmamentSnapshot, mount: AircraftMountView, store: AircraftStoreView): Int {
      val var10000: Int = state.getCounts().get(mount.getId())
      val var8: Int
      if (var10000 != null) {
         var8 = var10000
      } else {
         val var9: Int = store.getFixedRackCount()
         var8 = (var9 ?: 1).toInt()
      }

      val max: Int = state.maxCopies(mount, store)
      if (1 > var8 || var8 > max) {
         throw IllegalArgumentException(("Copy count $var8 on ${mount.getName()} is outside 1..$max for ${store.getName()}").toString())
      } else {
         return var8
      }
   }

   public fun perPylonCount(state: AircraftArmamentSnapshot, mount: AircraftMountView, store: AircraftStoreView): Int {
      if (SINGLE_ITEM_CATEGORIES.contains(store.getCategory())) {
         return 1
      } else {
         val copies: Int = this.perPylonCopies(state, mount, store)
         val var10000: Int = store.getCapacity()
         return RangesKt.coerceAtLeast(var10000 ?: 1, 1) * copies
      }
   }

   public fun perPylonMassKg(state: AircraftArmamentSnapshot, mount: AircraftMountView, store: AircraftStoreView): Double {
      val copies: Int = this.perPylonCopies(state, mount, store)
      val var10000: java.lang.Double = store.getSelectionMassKg()
      val var5: Double
      if (var10000 != null) {
         var5 = var10000
      } else {
         val var10001: Int = store.getCapacity()
         var5 = store.getMassKg() * (var10001 ?: 1) * copies + store.getRackMassKg()
      }

      return var5
   }

   public fun resolveIconItem(store: AircraftStoreView): ResourceLocation {
      var var10000: ResourceLocation = store.getAmmoItem()
      label11@
      if (var10000 != null) {
         return var10000
      } else {
         var10000 = store.getItem()
         return var10000 ?: this.fallbackIconForCategory(store.getCategory(), store.getMassKg(), store.getName(), store.getId())
      }
   }

   public fun fallbackIconForCategory(category: String, massKg: Double = 0.0, name: String = "", id: String = ""): ResourceLocation {
      switch (category.hashCode()) {
         case -1499952900:
            if (!category.equals("LASER_GUIDED")) {
               return ResourceLocation("superbwarfare", "light_armament_module")
            }
            break
         case -1194581675:
            if (category.equals("ECM_POD")) {
               return ResourceLocation("superbwarfare", "chaff_ammunition")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case -1150626692:
            if (!category.equals("COMMAND_GUIDED")) {
               return ResourceLocation("superbwarfare", "light_armament_module")
            }
            break
         case -912900581:
            if (category.equals("AIR_TO_AIR")) {
               return if (massKg >= 250.0)
                  ResourceLocation("superbwarfare", "large_air_to_air_missile")
                  else
                  (
                     if (massKg >= 130.0)
                        ResourceLocation("superbwarfare", "medium_air_to_air_missile")
                        else
                        ResourceLocation("superbwarfare", "small_air_to_air_missile")
                  )
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case -778408493:
            if (category.equals("FUEL_TANK")) {
               return ResourceLocation("superbwarfare", "cell")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case -682735377:
            if (category.equals("GUN_TURRET")) {
               return ResourceLocation("superbwarfare", "small_autocannon_shell")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case -308208906:
            if (!category.equals("AIR_TO_GROUND")) {
               return ResourceLocation("superbwarfare", "light_armament_module")
            }
            break
         case 2044578:
            if (category.equals("BOMB")) {
               return if (massKg >= 1000.0)
                  ResourceLocation("superbwarfare", "large_freefall_bomb")
                  else
                  (
                     if (massKg >= 400.0)
                        ResourceLocation("superbwarfare", "medium_freefall_bomb")
                        else
                        ResourceLocation("superbwarfare", "small_freefall_bomb")
                  )
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 327883716:
            if (category.equals("ANTI_RADIATION")) {
               return ResourceLocation("superbwarfare", "large_air_to_ground_missile")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 626485945:
            if (!category.equals("MISSILE_LAUNCHER")) {
               return ResourceLocation("superbwarfare", "light_armament_module")
            }
            break
         case 714151482:
            if (category.equals("ROCKET_POD")) {
               return ResourceLocation("superbwarfare", "small_unguided_rocket")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 859725131:
            if (category.equals("VISUAL_ONLY")) {
               return if (!StringsKt.contains(name, "tank", true) && !StringsKt.contains(id, "tank", true) && !StringsKt.contains(name, "fuel", true))
                  ResourceLocation("superbwarfare", "light_armament_module")
                  else
                  ResourceLocation("superbwarfare", "cell")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 1046754540:
            if (category.equals("ELECTRONIC_SUPPORT")) {
               return ResourceLocation("superbwarfare", "seeker")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 1096673926:
            if (category.equals("GUN_POD")) {
               return ResourceLocation("superbwarfare", "small_autocannon_shell")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 1407399287:
            if (category.equals("TARGETING_POD")) {
               return ResourceLocation("minecraft", "spyglass")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         case 1996486869:
            if (category.equals("CRUISE")) {
               return if (massKg >= 1000.0)
                  ResourceLocation("superbwarfare", "large_cruise_missile")
                  else
                  ResourceLocation("superbwarfare", "cruise_missile")
            }

            return ResourceLocation("superbwarfare", "light_armament_module")
         default:
            return ResourceLocation("superbwarfare", "light_armament_module")
      }

      return if (massKg >= 450.0)
         ResourceLocation("superbwarfare", "large_air_to_ground_missile")
         else
         (
            if (massKg >= 120.0)
               ResourceLocation("superbwarfare", "medium_air_to_ground_missile")
               else
               ResourceLocation("superbwarfare", "small_air_to_ground_missile")
         )
   }

   public fun shortType(store: AircraftStoreView): String {
      val var2: java.lang.String = store.getCategory()
      switch (var2.hashCode()) {
         case -1499952900:
            if (var2.equals("LASER_GUIDED")) {
               return "AGM"
            }
            break
         case -1194581675:
            if (var2.equals("ECM_POD")) {
               return "ECM Pod"
            }
            break
         case -1150626692:
            if (var2.equals("COMMAND_GUIDED")) {
               return "AGM"
            }
            break
         case -912900581:
            if (var2.equals("AIR_TO_AIR")) {
               return "AAM"
            }
            break
         case -778408493:
            if (var2.equals("FUEL_TANK")) {
               return "Fuel Tank"
            }
            break
         case -682735377:
            if (var2.equals("GUN_TURRET")) {
               return "Gun Turret"
            }
            break
         case -308208906:
            if (var2.equals("AIR_TO_GROUND")) {
               return "AGM"
            }
            break
         case 2044578:
            if (var2.equals("BOMB")) {
               val var4: ResourceLocation = store.getAmmoItem()
               var var5: java.lang.String = if (var4 != null) var4.getPath() else null
               if (var5 == null) {
                  var5 = ""
               }

               return if (StringsKt.contains$default(var5, "extra_small", false, 2, null)
                     || StringsKt.contains$default(var5, "tiny", false, 2, null)
                     || StringsKt.contains$default(var5, "small", false, 2, null))
                  "Small Bomb"
                  else
                  (
                     if (StringsKt.contains$default(var5, "medium", false, 2, null))
                        "Medium Bomb"
                        else
                        (
                           if (StringsKt.contains$default(var5, "large", false, 2, null))
                              "Large Bomb"
                              else
                              (
                                 if (!StringsKt.contains$default(var5, "huge", false, 2, null) && !StringsKt.contains$default(var5, "massive", false, 2, null))
                                    (
                                       if (store.getMassKg() > 0.0 && store.getMassKg() <= 350.0)
                                          "Small Bomb"
                                          else
                                          (
                                             if (store.getMassKg() > 350.0 && store.getMassKg() <= 700.0)
                                                "Medium Bomb"
                                                else
                                                (
                                                   if (store.getMassKg() > 700.0 && store.getMassKg() <= 1600.0)
                                                      "Large Bomb"
                                                      else
                                                      (if (store.getMassKg() > 1600.0) "Heavy Bomb" else "Bomb")
                                                )
                                          )
                                    )
                                    else
                                    "Heavy Bomb"
                              )
                        )
                  )
            }
            break
         case 327883716:
            if (var2.equals("ANTI_RADIATION")) {
               return "ARM"
            }
            break
         case 626485945:
            if (var2.equals("MISSILE_LAUNCHER")) {
               return "AGM"
            }
            break
         case 714151482:
            if (var2.equals("ROCKET_POD")) {
               return "Rocket"
            }
            break
         case 859725131:
            if (var2.equals("VISUAL_ONLY")) {
               return if (!StringsKt.contains(store.getName(), "tank", true) && !StringsKt.contains(store.getId(), "tank", true)) "Store" else "Drop Tank"
            }
            break
         case 1046754540:
            if (var2.equals("ELECTRONIC_SUPPORT")) {
               return "ESM Pod"
            }
            break
         case 1096673926:
            if (var2.equals("GUN_POD")) {
               return "Gun Pod"
            }
            break
         case 1407399287:
            if (var2.equals("TARGETING_POD")) {
               return "Targeting Pod"
            }
            break
         case 1996486869:
            if (var2.equals("CRUISE")) {
               return "Cruise Missile"
            }
         default:
      }

      return store.getCategoryLabel()
   }

   public fun slots(state: AircraftArmamentSnapshot): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot> {
      val `$this$map$iv`: java.lang.Iterable = CollectionsKt.plus(this.externalStations(state.getDefinition()), this.internalStations(state.getDefinition()))
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         var station: AircraftLoadoutHotbar.Station
         var count: Int
         var badgeText: java.lang.String
         var store: AircraftStoreView
         var var29: ResourceLocation
         run label53@{
            station = `item$iv$iv` as AircraftLoadoutHotbar.Station
            val chosen: AircraftStoreView = state.getStores()
               .get(state.getSelections().get((`item$iv$iv` as AircraftLoadoutHotbar.Station).getMount().getId()))
            store = if (chosen != null)
               (
                  if ((`item$iv$iv` as AircraftLoadoutHotbar.Station)
                        .getMount()
                        .storePositions(chosen)
                        .contains((`item$iv$iv` as AircraftLoadoutHotbar.Station).getPositionIndex()))
                     chosen
                     else
                     null
               )
               else
               null
            count = if (store != null) INSTANCE.perPylonCount(state, station.getMount(), store) else 0
            badgeText = if (store != null) java.lang.String.valueOf(count) else null
            var29 = if (store != null) INSTANCE.resolveIconItem(store) else null
            if (store != null) {
               var30 = INSTANCE.shortType(store)
               if (var30 != null) {
                  return@label53
               }
            }

            var30 = ""
         }

         `destination$iv$iv`.add(
            AircraftLoadoutHotbar.Slot(
               station,
               store,
               count,
               badgeText,
               var29,
               var30,
               if (store != null) INSTANCE.perPylonMassKg(state, station.getMount(), store) else 0.0,
               !station.getInternal() && station.getMount().getMirror() != null
            )
         )
      }

      return `destination$iv$iv` as MutableList<AircraftLoadoutHotbar.Slot>
   }

   public fun summaryLine(slot: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot): String {
      val var10000: AircraftStoreView = slot.getStore()
      return if (var10000 == null) "Empty" else "${slot.getCount()}× ${slot.getShortType()} (${var10000.getName()})"
   }

   public fun wingMass(state: AircraftArmamentSnapshot): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.WingMass {
      var leftKg: Double = 0.0
      var rightKg: Double = 0.0
      var centerKg: Double = 0.0
      var hasMirror: Boolean = false
      var hasAsymmetricSingle: Boolean = false

      for (AircraftMountView mount : state.getDefinition().getMounts()) {
         if (!mount.getInternal() && mount.getMirror() != null) {
            hasMirror = true
         }

         if (!mount.getInternal() && mount.getPositions().size() == 1 && Math.abs(mount.getPositions().get(0).x) > 0.15) {
            hasAsymmetricSingle = true
         }

         val var10000: AircraftStoreView = state.getStores().get(state.getSelections().get(mount.getId()))
         if (var10000 != null) {
            val perPosMass: Double = this.perPylonMassKg(state, mount, var10000)
            val var15: java.util.Iterator = mount.storePositions(var10000).iterator()

            while (var15.hasNext()) {
               val x: Double = mount.getPositions().get((var15.next() as java.lang.Number).toInt()).x
               if (x > 0.15) {
                  leftKg += perPosMass
               } else if (x < -0.15) {
                  rightKg += perPosMass
               } else {
                  centerKg += perPosMass
               }
            }
         }
      }

      return AircraftLoadoutHotbar.WingMass(leftKg, rightKg, centerKg, hasMirror, hasMirror || hasAsymmetricSingle || Math.abs(leftKg - rightKg) > 0.5)
   }

   public fun layout(
      slots: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot>,
      screenWidth: Int,
      screenHeight: Int,
      requestedPage: Int = 0
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.BarLayout? {
      if (slots.isEmpty()) {
         return null
      } else {
         val barY: Int = RangesKt.coerceAtLeast(screenHeight - 44, 52)
         val maxBarWidth: Int = RangesKt.coerceAtLeast(screenWidth - 16, 24)
         var fullWidth: java.lang.Iterable = slots
         var var10000: Boolean
         if (slots is java.util.Collection && (slots as java.util.Collection).isEmpty()) {
            var10000 = false
         } else {
            run label142@{
               for (Object element$iv : $this$any$iv) {
                  if (!(perPage as AircraftLoadoutHotbar.Slot).getStation().getInternal()) {
                     var10000 = true
                     return@label142
                  }
               }

               var10000 = false
            }
         }

         run label112@{
            if (var10000) {
               fullWidth = slots
               if (slots is java.util.Collection && (slots as java.util.Collection).isEmpty()) {
                  var10000 = false
               } else {
                  val var27: java.util.Iterator = fullWidth.iterator()

                  while (true) {
                     if (!var27.hasNext()) {
                        var10000 = false
                        break
                     }

                     if ((var27.next() as AircraftLoadoutHotbar.Slot).getStation().getInternal()) {
                        var10000 = true
                        break
                     }
                  }
               }

               if (var10000) {
                  var10000 = true
                  return@label112
               }
            }

            var10000 = false
         }

         val var23: Int = slots.size() * 18 + (if (var10000) 6 else 0) + 6
         if (var23 <= maxBarWidth) {
            val var29: Pair = this.positionRow(slots, (screenWidth - var23) / 2, barY, var10000)
            return AircraftLoadoutHotbar.BarLayout(
               (screenWidth - var23) / 2,
               barY,
               var23,
               24,
               var29.component1() as MutableList<AircraftLoadoutHotbar.PositionedSlot>,
               var29.component2() as Int,
               0,
               1,
               null,
               null
            )
         } else {
            val var31: Int = RangesKt.coerceAtLeast(RangesKt.coerceAtLeast(screenWidth - 16 - 17 * 2 - 6 - 6, 18) / 18, 1)
            val var34: Int = (slots.size() + var31 - 1) / var31
            val var37: Int = RangesKt.coerceIn(requestedPage, 0, var34 - 1)
            val visible: java.util.List = CollectionsKt.take(CollectionsKt.drop(slots, var37 * var31), var31)
            var `$this$any$ivx`: java.lang.Iterable = visible
            if (visible is java.util.Collection && (visible as java.util.Collection).isEmpty()) {
               var10000 = false
            } else {
               run label144@{
                  for (Object element$ivx : $this$any$ivx) {
                     if (!(`element$ivx` as AircraftLoadoutHotbar.Slot).getStation().getInternal()) {
                        var10000 = true
                        return@label144
                     }
                  }

                  var10000 = false
               }
            }

            run label82@{
               if (var10000) {
                  `$this$any$ivx` = visible
                  if (visible is java.util.Collection && (visible as java.util.Collection).isEmpty()) {
                     var10000 = false
                  } else {
                     val var42: java.util.Iterator = `$this$any$ivx`.iterator()

                     while (true) {
                        if (!var42.hasNext()) {
                           var10000 = false
                           break
                        }

                        if ((var42.next() as AircraftLoadoutHotbar.Slot).getStation().getInternal()) {
                           var10000 = true
                           break
                        }
                     }
                  }

                  if (var10000) {
                     var10000 = true
                     return@label82
                  }
               }

               var10000 = false
            }

            val var39: Int = visible.size() * 18 + (if (var10000) 6 else 0) + 6
            val var43: Pair = this.positionRow(visible, (screenWidth - var39) / 2, barY, var10000)
            return AircraftLoadoutHotbar.BarLayout(
               (screenWidth - var39) / 2,
               barY,
               var39,
               24,
               var43.component1() as MutableList<AircraftLoadoutHotbar.PositionedSlot>,
               var43.component2() as Int,
               var37,
               var34,
               (screenWidth - var39) / 2 - 17,
               (screenWidth - var39) / 2 + var39 + 3
            )
         }
      }
   }

   private fun positionRow(slots: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot>, barX: Int, barY: Int, insertDivider: Boolean): Pair<
         List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot>,
         Int?
      > {
      val positioned: ArrayList = ArrayList(slots.size())
      var cursorX: Int = barX + 3
      val slotY: Int = barY + 3
      var dividerX: Int = null
      var seenExternal: Boolean = false

      for (AircraftLoadoutHotbar.Slot slot : slots) {
         if (!slot.getStation().getInternal()) {
            seenExternal = true
         } else if (insertDivider && seenExternal && dividerX == null) {
            dividerX = cursorX + 3 - 1
            cursorX += 6
         }

         positioned.add(AircraftLoadoutHotbar.PositionedSlot(slot, cursorX, slotY, 18))
         cursorX += 18
      }

      return TuplesKt.to(positioned, dividerX)
   }

   public data class BarLayout(x: Int,
      y: Int,
      width: Int,
      height: Int,
      slots: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot>,
      dividerX: Int?,
      page: Int,
      pageCount: Int,
      prevArrowX: Int?,
      nextArrowX: Int?
   ) {
      public final val x: Int
      public final val y: Int
      public final val width: Int
      public final val height: Int
      public final val slots: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot>
      public final val dividerX: Int?
      public final val page: Int
      public final val pageCount: Int
      public final val prevArrowX: Int?
      public final val nextArrowX: Int?

      init {
         this.x = x
         this.y = y
         this.width = width
         this.height = height
         this.slots = slots
         this.dividerX = dividerX
         this.page = page
         this.pageCount = pageCount
         this.prevArrowX = prevArrowX
         this.nextArrowX = nextArrowX
      }

      public operator fun component1(): Int {
         return this.x
      }

      public operator fun component2(): Int {
         return this.y
      }

      public operator fun component3(): Int {
         return this.width
      }

      public operator fun component4(): Int {
         return this.height
      }

      public operator fun component5(): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot> {
         return this.slots
      }

      public operator fun component6(): Int? {
         return this.dividerX
      }

      public operator fun component7(): Int {
         return this.page
      }

      public operator fun component8(): Int {
         return this.pageCount
      }

      public operator fun component9(): Int? {
         return this.prevArrowX
      }

      public operator fun component10(): Int? {
         return this.nextArrowX
      }

      public fun copy(
         x: Int = this.x,
         y: Int = this.y,
         width: Int = this.width,
         height: Int = this.height,
         slots: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot> = this.slots,
         dividerX: Int? = this.dividerX,
         page: Int = this.page,
         pageCount: Int = this.pageCount,
         prevArrowX: Int? = this.prevArrowX,
         nextArrowX: Int? = this.nextArrowX
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.BarLayout {
         return AircraftLoadoutHotbar.BarLayout(x, y, width, height, slots, dividerX, page, pageCount, prevArrowX, nextArrowX)
      }

      public override fun toString(): String {
         return "BarLayout(x=${this.x}, y=${this.y}, width=${this.width}, height=${this.height}, slots=${this.slots}, dividerX=${this.dividerX}, page=${this.page}, pageCount=${this.pageCount}, prevArrowX=${this.prevArrowX}, nextArrowX=${this.nextArrowX})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               ((Integer.hashCode(this.x) * 31 + Integer.hashCode(this.y)) * 31 + Integer.hashCode(this.width))
                                                                     * 31
                                                                  + Integer.hashCode(this.height)
                                                            )
                                                            * 31
                                                         + this.slots.hashCode()
                                                   )
                                                   * 31
                                                + (if (this.dividerX == null) 0 else this.dividerX.hashCode())
                                          )
                                          * 31
                                       + Integer.hashCode(this.page)
                                 )
                                 * 31
                              + Integer.hashCode(this.pageCount)
                        )
                        * 31
                     + (if (this.prevArrowX == null) 0 else this.prevArrowX.hashCode())
               )
               * 31
            + (if (this.nextArrowX == null) 0 else this.nextArrowX.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutHotbar.BarLayout) {
            return false
         } else {
            val var2: AircraftLoadoutHotbar.BarLayout = other as AircraftLoadoutHotbar.BarLayout
            if (this.x != (other as AircraftLoadoutHotbar.BarLayout).x) {
               return false
            } else if (this.y != var2.y) {
               return false
            } else if (this.width != var2.width) {
               return false
            } else if (this.height != var2.height) {
               return false
            } else if (!(this.slots == var2.slots)) {
               return false
            } else if (!(this.dividerX == var2.dividerX)) {
               return false
            } else if (this.page != var2.page) {
               return false
            } else if (this.pageCount != var2.pageCount) {
               return false
            } else if (!(this.prevArrowX == var2.prevArrowX)) {
               return false
            } else {
               return this.nextArrowX == var2.nextArrowX
            }
         }
      }
   }

   public data class PositionedSlot(slot: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot, x: Int, y: Int, size: Int = 18) {
      public final val slot: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot
      public final val x: Int
      public final val y: Int
      public final val size: Int

      init {
         this.slot = slot
         this.x = x
         this.y = y
         this.size = size
      }

      public fun contains(px: Double, py: Double): Boolean {
         return px >= this.x && py >= this.y && px < this.x + this.size && py < this.y + this.size
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot {
         return this.slot
      }

      public operator fun component2(): Int {
         return this.x
      }

      public operator fun component3(): Int {
         return this.y
      }

      public operator fun component4(): Int {
         return this.size
      }

      public fun copy(
         slot: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot = this.slot,
         x: Int = this.x,
         y: Int = this.y,
         size: Int = this.size
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.PositionedSlot {
         return AircraftLoadoutHotbar.PositionedSlot(slot, x, y, size)
      }

      public override fun toString(): String {
         return "PositionedSlot(slot=${this.slot}, x=${this.x}, y=${this.y}, size=${this.size})"
      }

      public override fun hashCode(): Int {
         return ((this.slot.hashCode() * 31 + Integer.hashCode(this.x)) * 31 + Integer.hashCode(this.y)) * 31 + Integer.hashCode(this.size)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutHotbar.PositionedSlot) {
            return false
         } else {
            val var2: AircraftLoadoutHotbar.PositionedSlot = other as AircraftLoadoutHotbar.PositionedSlot
            if (!(this.slot == (other as AircraftLoadoutHotbar.PositionedSlot).slot)) {
               return false
            } else if (this.x != var2.x) {
               return false
            } else if (this.y != var2.y) {
               return false
            } else {
               return this.size == var2.size
            }
         }
      }
   }

   public data class Slot(station: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station,
      store: AircraftStoreView?,
      count: Int,
      badgeText: String?,
      iconItem: ResourceLocation?,
      shortType: String,
      massKg: Double,
      supportsSingleWingShift: Boolean
   ) {
      public final val station: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station
      public final val store: AircraftStoreView?
      public final val count: Int
      public final val badgeText: String?
      public final val iconItem: ResourceLocation?
      public final val shortType: String
      public final val massKg: Double
      public final val supportsSingleWingShift: Boolean

      public final val occupied: Boolean
         public final get() {
            return this.store != null
         }


      public final val mount: AircraftMountView
         public final get() {
            return this.station.getMount()
         }


      init {
         this.station = station
         this.store = store
         this.count = count
         this.badgeText = badgeText
         this.iconItem = iconItem
         this.shortType = shortType
         this.massKg = massKg
         this.supportsSingleWingShift = supportsSingleWingShift
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station {
         return this.station
      }

      public operator fun component2(): AircraftStoreView? {
         return this.store
      }

      public operator fun component3(): Int {
         return this.count
      }

      public operator fun component4(): String? {
         return this.badgeText
      }

      public operator fun component5(): ResourceLocation? {
         return this.iconItem
      }

      public operator fun component6(): String {
         return this.shortType
      }

      public operator fun component7(): Double {
         return this.massKg
      }

      public operator fun component8(): Boolean {
         return this.supportsSingleWingShift
      }

      public fun copy(
         station: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station = this.station,
         store: AircraftStoreView? = this.store,
         count: Int = this.count,
         badgeText: String? = this.badgeText,
         iconItem: ResourceLocation? = this.iconItem,
         shortType: String = this.shortType,
         massKg: Double = this.massKg,
         supportsSingleWingShift: Boolean = this.supportsSingleWingShift
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Slot {
         return AircraftLoadoutHotbar.Slot(station, store, count, badgeText, iconItem, shortType, massKg, supportsSingleWingShift)
      }

      public override fun toString(): String {
         return "Slot(station=${this.station}, store=${this.store}, count=${this.count}, badgeText=${this.badgeText}, iconItem=${this.iconItem}, shortType=${this.shortType}, massKg=${this.massKg}, supportsSingleWingShift=${this.supportsSingleWingShift})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (this.station.hashCode() * 31 + (if (this.store == null) 0 else this.store.hashCode())) * 31
                                                         + Integer.hashCode(this.count)
                                                   )
                                                   * 31
                                                + (if (this.badgeText == null) 0 else this.badgeText.hashCode())
                                          )
                                          * 31
                                       + (if (this.iconItem == null) 0 else this.iconItem.hashCode())
                                 )
                                 * 31
                              + this.shortType.hashCode()
                        )
                        * 31
                     + java.lang.Double.hashCode(this.massKg)
               )
               * 31
            + java.lang.Boolean.hashCode(this.supportsSingleWingShift)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutHotbar.Slot) {
            return false
         } else {
            val var2: AircraftLoadoutHotbar.Slot = other as AircraftLoadoutHotbar.Slot
            if (!(this.station == (other as AircraftLoadoutHotbar.Slot).station)) {
               return false
            } else if (!(this.store == var2.store)) {
               return false
            } else if (this.count != var2.count) {
               return false
            } else if (!(this.badgeText == var2.badgeText)) {
               return false
            } else if (!(this.iconItem == var2.iconItem)) {
               return false
            } else if (!(this.shortType == var2.shortType)) {
               return false
            } else if (java.lang.Double.compare(this.massKg, var2.massKg) != 0) {
               return false
            } else {
               return this.supportsSingleWingShift == var2.supportsSingleWingShift
            }
         }
      }
   }

   public data class Station(mount: AircraftMountView, position: Vec3, number: Int, positionIndex: Int) {
      public final val mount: AircraftMountView
      public final val position: Vec3
      public final val number: Int
      public final val positionIndex: Int

      public final val internal: Boolean
         public final get() {
            return this.mount.getInternal()
         }


      public final val badgeLabel: String
         public final get() {
            return if (this.getInternal()) "B${this.number}" else java.lang.String.valueOf(this.number)
         }


      init {
         this.mount = mount
         this.position = position
         this.number = number
         this.positionIndex = positionIndex
      }

      public operator fun component1(): AircraftMountView {
         return this.mount
      }

      public operator fun component2(): Vec3 {
         return this.position
      }

      public operator fun component3(): Int {
         return this.number
      }

      public operator fun component4(): Int {
         return this.positionIndex
      }

      public fun copy(mount: AircraftMountView = this.mount, position: Vec3 = this.position, number: Int = this.number, positionIndex: Int = this.positionIndex): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station {
         return AircraftLoadoutHotbar.Station(mount, position, number, positionIndex)
      }

      public override fun toString(): String {
         return "Station(mount=${this.mount}, position=${this.position}, number=${this.number}, positionIndex=${this.positionIndex})"
      }

      public override fun hashCode(): Int {
         return ((this.mount.hashCode() * 31 + this.position.hashCode()) * 31 + Integer.hashCode(this.number)) * 31 + Integer.hashCode(this.positionIndex)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutHotbar.Station) {
            return false
         } else {
            val var2: AircraftLoadoutHotbar.Station = other as AircraftLoadoutHotbar.Station
            if (!(this.mount == (other as AircraftLoadoutHotbar.Station).mount)) {
               return false
            } else if (!(this.position == var2.position)) {
               return false
            } else if (this.number != var2.number) {
               return false
            } else {
               return this.positionIndex == var2.positionIndex
            }
         }
      }
   }

   public data class WingMass(leftKg: Double, rightKg: Double, centerKg: Double, hasMirrorMounts: Boolean, showBalance: Boolean) {
      public final val leftKg: Double
      public final val rightKg: Double
      public final val centerKg: Double
      public final val hasMirrorMounts: Boolean
      public final val showBalance: Boolean

      init {
         this.leftKg = leftKg
         this.rightKg = rightKg
         this.centerKg = centerKg
         this.hasMirrorMounts = hasMirrorMounts
         this.showBalance = showBalance
      }

      public operator fun component1(): Double {
         return this.leftKg
      }

      public operator fun component2(): Double {
         return this.rightKg
      }

      public operator fun component3(): Double {
         return this.centerKg
      }

      public operator fun component4(): Boolean {
         return this.hasMirrorMounts
      }

      public operator fun component5(): Boolean {
         return this.showBalance
      }

      public fun copy(
         leftKg: Double = this.leftKg,
         rightKg: Double = this.rightKg,
         centerKg: Double = this.centerKg,
         hasMirrorMounts: Boolean = this.hasMirrorMounts,
         showBalance: Boolean = this.showBalance
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.WingMass {
         return AircraftLoadoutHotbar.WingMass(leftKg, rightKg, centerKg, hasMirrorMounts, showBalance)
      }

      public override fun toString(): String {
         return "WingMass(leftKg=${this.leftKg}, rightKg=${this.rightKg}, centerKg=${this.centerKg}, hasMirrorMounts=${this.hasMirrorMounts}, showBalance=${this.showBalance})"
      }

      public override fun hashCode(): Int {
         return (
                  ((java.lang.Double.hashCode(this.leftKg) * 31 + java.lang.Double.hashCode(this.rightKg)) * 31 + java.lang.Double.hashCode(this.centerKg))
                        * 31
                     + java.lang.Boolean.hashCode(this.hasMirrorMounts)
               )
               * 31
            + java.lang.Boolean.hashCode(this.showBalance)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutHotbar.WingMass) {
            return false
         } else {
            val var2: AircraftLoadoutHotbar.WingMass = other as AircraftLoadoutHotbar.WingMass
            if (java.lang.Double.compare(this.leftKg, (other as AircraftLoadoutHotbar.WingMass).leftKg) != 0) {
               return false
            } else if (java.lang.Double.compare(this.rightKg, var2.rightKg) != 0) {
               return false
            } else if (java.lang.Double.compare(this.centerKg, var2.centerKg) != 0) {
               return false
            } else if (this.hasMirrorMounts != var2.hasMirrorMounts) {
               return false
            } else {
               return this.showBalance == var2.showBalance
            }
         }
      }
   }
}
