package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot
import com.atsuishio.superbwarfare.client.aircraft.AircraftMountView
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView
import com.atsuishio.superbwarfare.client.aircraft.AircraftStoreView
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.Arrays
import java.util.HashSet
import net.minecraft.world.phys.Vec3

public data class StoresDisplayState @JvmOverloads  public constructor(vararg planform: Any,
   stations: List<com.atsuishio.superbwarfare.client.flightdisplay.StoresDisplayState.Station>,
   guns: List<String>,
   payloadKg: Double,
   live: Boolean,
   flares: Int? = null,
   chaff: Int? = null,
   cmProgram: String = ""
) {
   public final val planform: Array<DoubleArray>
   public final val stations: List<com.atsuishio.superbwarfare.client.flightdisplay.StoresDisplayState.Station>
   public final val guns: List<String>
   public final val payloadKg: Double
   public final val live: Boolean
   public final val flares: Int?
   public final val chaff: Int?
   public final val cmProgram: String

   init {
      this.planform = planform
      this.stations = stations
      this.guns = guns
      this.payloadKg = payloadKg
      this.live = live
      this.flares = flares
      this.chaff = chaff
      this.cmProgram = cmProgram
   }

   public override operator fun equals(other: Any?): Boolean {
      return this === other
   }

   public override fun hashCode(): Int {
      return System.identityHashCode(this)
   }

   public operator fun component1(): Array<DoubleArray> {
      return this.planform
   }

   public operator fun component2(): List<com.atsuishio.superbwarfare.client.flightdisplay.StoresDisplayState.Station> {
      return this.stations
   }

   public operator fun component3(): List<String> {
      return this.guns
   }

   public operator fun component4(): Double {
      return this.payloadKg
   }

   public operator fun component5(): Boolean {
      return this.live
   }

   public operator fun component6(): Int? {
      return this.flares
   }

   public operator fun component7(): Int? {
      return this.chaff
   }

   public operator fun component8(): String {
      return this.cmProgram
   }

   public fun copy(
      planform: Array<DoubleArray> = this.planform,
      stations: List<com.atsuishio.superbwarfare.client.flightdisplay.StoresDisplayState.Station> = this.stations,
      guns: List<String> = this.guns,
      payloadKg: Double = this.payloadKg,
      live: Boolean = this.live,
      flares: Int? = this.flares,
      chaff: Int? = this.chaff,
      cmProgram: String = this.cmProgram
   ): StoresDisplayState {
      return StoresDisplayState(planform, stations, guns, payloadKg, live, flares, chaff, cmProgram)
   }

   public override fun toString(): String {
      return "StoresDisplayState(planform=${Arrays.toString((Object[])this.planform)}, stations=${this.stations}, guns=${this.guns}, payloadKg=${this.payloadKg}, live=${this.live}, flares=${this.flares}, chaff=${this.chaff}, cmProgram=${this.cmProgram})"
   }

   @JvmOverloads
   fun StoresDisplayState(
      planform: Array<DoubleArray>,
      stations: MutableList<StoresDisplayState.Station>,
      guns: MutableList<java.lang.String>,
      payloadKg: Double,
      live: Boolean,
      flares: Int?,
      chaff: Int?
   ) {
      this(planform, stations, guns, payloadKg, live, flares, chaff, null, 128, null)
   }

   @JvmOverloads
   fun StoresDisplayState(
      planform: Array<DoubleArray>,
      stations: MutableList<StoresDisplayState.Station>,
      guns: MutableList<java.lang.String>,
      payloadKg: Double,
      live: Boolean,
      flares: Int?
   ) {
      this(planform, stations, guns, payloadKg, live, flares, null, null, 192, null)
   }

   @JvmOverloads
   fun StoresDisplayState(
      planform: Array<DoubleArray>, stations: MutableList<StoresDisplayState.Station>, guns: MutableList<java.lang.String>, payloadKg: Double, live: Boolean
   ) {
      this(planform, stations, guns, payloadKg, live, null, null, null, 224, null)
   }

      public companion object {
      public final val STILL: StoresDisplayState
      internal final val CONSUMABLE_CATEGORIES: Set<String>

      internal fun goneAtPosition(fired: Int, carryingIndex: Int, carryingCount: Int): Int {
         val slots: Int = RangesKt.coerceAtLeast(carryingCount, 1)
         return if (fired > carryingIndex) (fired - carryingIndex + slots - 1) / slots else 0
      }

      public fun sample(vehicle: VehicleEntity, planform: Array<DoubleArray>?): StoresDisplayState {
         val var10000: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(vehicle)
         if (var10000 == null) {
            val var128: StoresDisplayState = new StoresDisplayState
            var var129: Array<DoubleArray> = planform
            if (planform == null) {
               var129 = new double[0][]
            }

            var128./* $VF: Unable to resugar constructor */<init>(
               var129, CollectionsKt.emptyList(), CollectionsKt.emptyList(), 0.0, true, null, null, null, 224, null
            )
            return var128
         } else {
            val snap: AircraftArmamentSnapshot = var10000
            val selectedStoreIds: Int = FlightDisplayState.Companion.crewSeat(vehicle)
            val selectedNativeIds: Int = selectedStoreIds.intValue()
            val seat: Int = if ((if (selectedNativeIds >= 0) selectedStoreIds else null) != null) if (selectedNativeIds >= 0) selectedStoreIds else null else 0
            val var36: java.util.Set = SetsKt.createSetBuilder()
            val cm: Int = vehicle.getPrimaryWeaponIndex(seat)
            val itx: Int = cm.intValue()
            val var97: Int = if (itx >= 0) cm else null
            if ((if (itx >= 0) cm else null) != null) {
               val var98: java.lang.String = vehicle.getGunName(seat, var97.intValue())
               if (var98 != null) {
                  var36.add(var98)
               }
            }

            val var99: Int = vehicle.getSecondaryWeaponIndex(seat)
            if (var99 != null) {
               val itxx: Int = var99.intValue()
               val var100: Int = if (itxx >= 0) var99 else null
               if ((if (itxx >= 0) var99 else null) != null) {
                  val var101: java.lang.String = vehicle.getGunName(seat, var100.intValue())
                  if (var101 != null) {
                     var36.add(var101)
                  }
               }
            }

            val var102: java.lang.String = vehicle.getGunName(seat)
            if (var102 != null) {
               var36.add(var102)
            }

            val activeWeapons: java.util.Set = SetsKt.build(var36)
            val var37: HashSet = HashSet()
            val var38: HashSet = HashSet()
            val var103: AircraftSeekView = var10000.getSeek()
            if (var103 != null) {
               val var104: java.lang.String = var103.getWeaponId()
               if (var104 != null) {
                  val var105: java.lang.String = if (!StringsKt.isBlank(var104)) var104 else null
                  if (var105 != null) {
                     var37.add(var105)
                  }
               }
            }

            val var42: java.lang.String = var10000.getSeekPair()
            val var106: java.lang.String = if (!StringsKt.isBlank(var42)) var42 else null
            if (var106 != null) {
               val var107: java.lang.String = var10000.getSelections().get(var106)
               if (var107 != null) {
                  var37.add(var107)
               }
            }

            for (java.lang.String weapon : activeWeapons) {
               val var108: java.lang.String = AircraftStoreWeapons.INSTANCE.mountId(var43)
               if (var108 != null) {
                  val var109: java.lang.String = snap.getSelections().get(var108)
                  if (var109 != null) {
                     var37.add(var109)
                  }
               }

               if (AircraftGunPodGroups.INSTANCE.isAlias(var43)) {
                  var38.addAll(AircraftGunPodGroups.INSTANCE.members(vehicle, var43))
               } else {
                  var38.add(var43)
               }

               if (AircraftArmamentManager.groupMembers(vehicle, var43) != null) {
                  val var57: java.lang.Iterable
                  for (Object element$iv : var57) {
                     val var77: java.lang.String = var75 as java.lang.String
                     val var111: java.lang.String = AircraftStoreWeapons.INSTANCE.mountId(var75 as java.lang.String)
                     if (var111 != null) {
                        val var112: java.lang.String = snap.getSelections().get(var111)
                        if (var112 != null) {
                           var37.add(var112)
                        }
                     }

                     var38.add(var77)
                  }
               }
            }

            val var41: ArrayList = ArrayList()

            for (AircraftMountView mountx : snap.getDefinition().getMounts()) {
               val var58: AircraftStoreView = snap.getStores().get(snap.getSelections().get(mountx.getId()))
               val var113: Int
               if (var58 == null) {
                  var113 = 0
               } else {
                  val var114: Int = snap.getCounts().get(mountx.getId())
                  if (var114 != null) {
                     var113 = var114
                  } else {
                     val var115: Int = var58.getFixedRackCount()
                     var113 = (var115 ?: 1).toInt()
                  }
               }

               val var116: Int
               if (var58 == null) {
                  var116 = 0
               } else {
                  val var117: Int = var58.getCapacity()
                  var116 = (var117 ?: 1) * var113
               }

               val var74: Int = var116
               val var118: Int = snap.getFired().get(mountx.getId())
               val var76: Int = (var118 ?: 0).toInt()
               val var78: java.util.List = mountx.storePositions(var58)
               val var79: Int = RangesKt.coerceAtLeast(var78.size(), 1)
               var var119: java.util.List
               if (var58 != null) {
                  var119 = mountx.getNativeWeaponIds().get(var58.getId())
                  if (var119 == null) {
                     var119 = CollectionsKt.emptyList()
                  }
               } else {
                  var119 = CollectionsKt.emptyList()
               }

               label268: {
                  label383: {
                     if (var58 != null) {
                        if (var37.contains(var58.getId())) {
                           break label383
                        }

                        val var82: java.lang.Iterable = var119
                        var var120: Boolean
                        if (var119 is java.util.Collection && (var119 as java.util.Collection).isEmpty()) {
                           var120 = false
                        } else {
                           val `$this$mapNotNull$iv`: java.util.Iterator = var82.iterator()

                           while (true) {
                              if (!`$this$mapNotNull$iv`.hasNext()) {
                                 var120 = false
                                 break
                              }

                              if (var38.contains(`$this$mapNotNull$iv`.next() as java.lang.String)) {
                                 var120 = true
                                 break
                              }
                           }
                        }

                        if (var120) {
                           break label383
                        }
                     }

                     var121 = false
                     break label268
                  }

                  var121 = true
               }

               var var81: Boolean
               var var83: Boolean
               var81 = var121
               var83 = var58 != null && this.getCONSUMABLE_CATEGORIES$superbwarfare().contains(var58.getCategory())
               label289:
               if (var58 != null && SetsKt.setOf(new java.lang.String[]{"ROCKET_POD", "GUN_POD"}).contains(var58.getCategory()) && !var119.isEmpty()) {
                  val var87: java.lang.Iterable = var119
                  val var92: java.util.Collection = ArrayList()

                  for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                     val var123: GunData = vehicle.getGunDataMap().get(`element$iv$iv$iv` as java.lang.String)
                     val var125: Int = if (var123 != null && var123.ammo != null) var123.ammo.get() else null
                     if (var125 != null) {
                        var92.add(var125)
                     }
                  }

                  var122 = var92 as java.util.List
                  break label289
               } else {
                  var122 = CollectionsKt.emptyList()
               }

               val var85: java.util.List = var122
               val var88: java.util.Iterator = mountx.getPositions().iterator()
               var var90: Int = 0

               while (var88.hasNext()) {
                  val var91: Int = var90++
                  val var93: Vec3 = var88.next() as Vec3
                  val var94: Int = var78.indexOf(var91)
                  if (var94 < 0) {
                     var41.add(StoresDisplayState.Station(var93.x, var93.z, mountx.getName(), null, null, 0, false, mountx.getInternal(), false))
                  } else {
                     val var126: Int = if (var58 == null)
                        0
                        else
                        (
                           if (var85.size() == var79)
                              RangesKt.coerceAtLeast((var85.get(var94) as java.lang.Number).intValue(), 0)
                              else
                              (
                                 if (!var85.isEmpty())
                                    (RangesKt.coerceAtLeast(CollectionsKt.sumOfInt(var85), 0) + var79 - 1 - var94) / var79
                                    else
                                    (if (var83) RangesKt.coerceAtLeast(var74 - this.goneAtPosition$superbwarfare(var76, var94, var79), 0) else var74)
                              )
                        )
                     var41.add(
                        StoresDisplayState.Station(
                           var93.x,
                           var93.z,
                           mountx.getName(),
                           if (var58 != null) var58.getName() else null,
                           if (var58 != null) var58.getCategory() else null,
                           var126,
                           var58 != null && (!var83 || var126 > 0),
                           mountx.getInternal(),
                           var81
                        )
                     )
                  }
               }
            }

            val var45: Pair = vehicle.getCountermeasureCartridges()
            val var127: StoresDisplayState = new StoresDisplayState
            var var10002: Array<DoubleArray> = planform
            if (planform == null) {
               var10002 = new double[0][]
            }

            var127./* $VF: Unable to resugar constructor */<init>(
               var10002,
               var41,
               snap.getDefinition().getBuiltIn(),
               AircraftArmamentSnapshot.payloadKg$default(snap, null, null, 3, null),
               true,
               if (var45 != null) var45.getFirst() as Int else null,
               if (var45 != null) var45.getSecond() as Int else null,
               vehicle.getCountermeasureProgram().getShortLabel()
            )
            return var127
         }
      }
   }

   public data class Station(x: Double,
      z: Double,
      mount: String,
      store: String?,
      category: String?,
      remaining: Int,
      loaded: Boolean,
      internal: Boolean,
      selected: Boolean
   ) {
      public final val x: Double
      public final val z: Double
      public final val mount: String
      public final val store: String?
      public final val category: String?
      public final val remaining: Int
      public final val loaded: Boolean
      public final val internal: Boolean
      public final val selected: Boolean

      init {
         this.x = x
         this.z = z
         this.mount = mount
         this.store = store
         this.category = category
         this.remaining = remaining
         this.loaded = loaded
         this.internal = internal
         this.selected = selected
      }

      public operator fun component1(): Double {
         return this.x
      }

      public operator fun component2(): Double {
         return this.z
      }

      public operator fun component3(): String {
         return this.mount
      }

      public operator fun component4(): String? {
         return this.store
      }

      public operator fun component5(): String? {
         return this.category
      }

      public operator fun component6(): Int {
         return this.remaining
      }

      public operator fun component7(): Boolean {
         return this.loaded
      }

      public operator fun component8(): Boolean {
         return this.internal
      }

      public operator fun component9(): Boolean {
         return this.selected
      }

      public fun copy(
         x: Double = this.x,
         z: Double = this.z,
         mount: String = this.mount,
         store: String? = this.store,
         category: String? = this.category,
         remaining: Int = this.remaining,
         loaded: Boolean = this.loaded,
         internal: Boolean = this.internal,
         selected: Boolean = this.selected
      ): com.atsuishio.superbwarfare.client.flightdisplay.StoresDisplayState.Station {
         return StoresDisplayState.Station(x, z, mount, store, category, remaining, loaded, internal, selected)
      }

      public override fun toString(): String {
         return "Station(x=${this.x}, z=${this.z}, mount=${this.mount}, store=${this.store}, category=${this.category}, remaining=${this.remaining}, loaded=${this.loaded}, internal=${this.internal}, selected=${this.selected})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (java.lang.Double.hashCode(this.x) * 31 + java.lang.Double.hashCode(this.z)) * 31
                                                                  + this.mount.hashCode()
                                                            )
                                                            * 31
                                                         + (if (this.store == null) 0 else this.store.hashCode())
                                                   )
                                                   * 31
                                                + (if (this.category == null) 0 else this.category.hashCode())
                                          )
                                          * 31
                                       + Integer.hashCode(this.remaining)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.loaded)
                        )
                        * 31
                     + java.lang.Boolean.hashCode(this.internal)
               )
               * 31
            + java.lang.Boolean.hashCode(this.selected)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is StoresDisplayState.Station) {
            return false
         } else {
            val var2: StoresDisplayState.Station = other as StoresDisplayState.Station
            if (java.lang.Double.compare(this.x, (other as StoresDisplayState.Station).x) != 0) {
               return false
            } else if (java.lang.Double.compare(this.z, var2.z) != 0) {
               return false
            } else if (!(this.mount == var2.mount)) {
               return false
            } else if (!(this.store == var2.store)) {
               return false
            } else if (!(this.category == var2.category)) {
               return false
            } else if (this.remaining != var2.remaining) {
               return false
            } else if (this.loaded != var2.loaded) {
               return false
            } else if (this.internal != var2.internal) {
               return false
            } else {
               return this.selected == var2.selected
            }
         }
      }
   }
}
