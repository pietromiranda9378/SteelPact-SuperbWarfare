package com.atsuishio.superbwarfare.client.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind
import java.util.ArrayList

public object VehicleWeaponHudMetadata {
   public fun kind(
      stationKind: PassengerWeaponStationWeaponKind?,
      hullDamageClass: ProjectileHullDamageClass?,
      projectileType: String?,
      authoredKind: WeaponSystemKind? = null,
      caliberMm: Double? = null
   ): VehicleWeaponHudKind {
      if (projectileType == "superbwarfare:gun_grenade") {
         return VehicleWeaponHudKind.GRENADE_LAUNCHER
      } else if (authoredKind != null) {
         var var9: VehicleWeaponHudKind
         switch (VehicleWeaponHudMetadata.WhenMappings.$EnumSwitchMapping$0[authoredKind.ordinal()]) {
            case 1:
               var9 = VehicleWeaponHudKind.AUTOCANNON
               break
            case 2:
               var9 = VehicleWeaponHudKind.TANK_CANNON
               break
            case 3:
               var9 = VehicleWeaponHudKind.HMG
               break
            case 4:
               var9 = VehicleWeaponHudKind.LMG
               break
            case 5:
               var9 = VehicleWeaponHudKind.ATGM
               break
            case 6:
               var9 = VehicleWeaponHudKind.UNKNOWN
               break
            default:
               throw NoWhenBranchMatchedException()
         }

         return var9
      } else {
         switch (stationKind == null ? -1 : VehicleWeaponHudMetadata.WhenMappings.$EnumSwitchMapping$1[stationKind.ordinal()]) {
            case 1:
               return VehicleWeaponHudKind.HMG
            case 2:
               return VehicleWeaponHudKind.AUTOCANNON
            case 3:
               return VehicleWeaponHudKind.TANK_CANNON
            default:
               if (projectileType != null) {
                  switch (projectileType.hashCode()) {
                     case -416645863:
                        if (projectileType.equals("superbwarfare:cannon_shell")) {
                           return VehicleWeaponHudKind.TANK_CANNON
                        }
                        break
                     case 485477716:
                        if (projectileType.equals("superbwarfare:projectile")) {
                           if (caliberMm != null) {
                              val var7: Double = caliberMm
                              if (!java.lang.Double.isInfinite(var7) && !java.lang.Double.isNaN(var7) && !(caliberMm <= 0.0)) {
                                 return if (caliberMm < 12.0) VehicleWeaponHudKind.LMG else VehicleWeaponHudKind.HMG
                              }
                           }

                           return VehicleWeaponHudKind.UNKNOWN
                        }
                        break
                     case 531073297:
                        if (projectileType.equals("superbwarfare:small_cannon_shell")) {
                           return VehicleWeaponHudKind.AUTOCANNON
                        }
                     default:
                  }
               }

               return if (hullDamageClass === ProjectileHullDamageClass.ATGM) VehicleWeaponHudKind.ATGM else VehicleWeaponHudKind.UNKNOWN
         }
      }
   }

   public fun equippedIndices(names: List<String>, available: (String) -> Boolean): List<Int> {
      val `$this$filter$iv`: java.lang.Iterable = CollectionsKt.getIndices(names) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         val it: Int = (`element$iv$iv` as java.lang.Number).intValue()
         if (!StringsKt.isBlank(names.get(it) as java.lang.CharSequence) && available.invoke(names.get(it)) as java.lang.Boolean) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      return `destination$iv$iv` as MutableList<Int>
   }

   public fun supportsAmmoCycle(selectableAmmoCount: Int): Boolean {
      return selectableAmmoCount > 1
   }

   public fun groupReloadTicks(feeds: List<Pair<Int, Int>>): Int {
      val `$this$any$iv`: java.lang.Iterable = feeds
      var var10000: Boolean
      if (feeds is java.util.Collection && (feeds as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val `$i$f$filter`: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!`$i$f$filter`.hasNext()) {
               var10000 = false
               break
            }

            val `destination$iv$iv`: Pair = `$i$f$filter`.next() as Pair
            if ((`destination$iv$iv`.component1() as java.lang.Number).intValue() > 0 && (`destination$iv$iv`.component2() as java.lang.Number).intValue() <= 0
               )
             {
               var10000 = true
               break
            }
         }
      }

      if (var10000) {
         return 0
      } else {
         var var13: java.lang.Iterable = feeds
         var var17: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(feeds, 10))

         for (Object item$iv$iv : $this$map$iv) {
            var17.add(((var23 as Pair).getSecond() as java.lang.Number).intValue())
         }

         var13 = var17 as java.util.List
         var17 = ArrayList()

         for (Object element$iv$iv : $this$map$iv) {
            if ((var24 as java.lang.Number).intValue() > 0) {
               var17.add(var24)
            }
         }

         val var27: Int = CollectionsKt.minOrNull(var17 as java.util.List) as Int
         return var27 ?: 0
      }
   }
}
