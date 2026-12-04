package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftAntiRadiation
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftEcmPods
import com.atsuishio.superbwarfare.api.aircraft.AircraftElectronicSupport
import com.atsuishio.superbwarfare.api.aircraft.AircraftExternalFuelTanks
import com.atsuishio.superbwarfare.api.aircraft.AircraftGuidanceLabels
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunTurrets
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules
import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep
import com.atsuishio.superbwarfare.api.aircraft.AircraftNativePayloadVisibility
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreModelForward
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight.Sight
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules.SideMassStatus
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.AdapterPlacement
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.Layout
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.Placement
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.Station
import com.atsuishio.superbwarfare.client.aircraft.AircraftTargetReach.Reach
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.Arrays
import java.util.Collections
import java.util.LinkedHashMap
import java.util.Locale
import java.util.UUID
import java.util.Map.Entry
import java.util.function.Function
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

public data class AircraftArmamentSnapshot(vehicle: UUID,
   entityId: Int,
   revision: Long,
   definition: AircraftDefinitionView,
   stores: Map<String, AircraftStoreView>,
   selections: Map<String, String>,
   presets: Map<String, Map<String, String>>,
   point: Vec3?,
   podActive: Boolean,
   message: String,
   fired: Map<String, Int> = MapsKt.emptyMap(),
   seekPair: String = "",
   seekStatus: Int = 0,
   seek: AircraftSeekView? = null,
   counts: Map<String, Int> = MapsKt.emptyMap(),
   marks: List<AircraftDesignationMark> = CollectionsKt.emptyList(),
   messageError: Boolean = false,
   ammoExempt: Boolean = false,
   paid: Map<String, Int> = MapsKt.emptyMap(),
   presetCosts: Map<String, Map<String, Int>> = MapsKt.emptyMap(),
   helmetSight: Sight? = null
) {
   public final val vehicle: UUID
   public final val entityId: Int
   public final val revision: Long
   public final val definition: AircraftDefinitionView
   public final val stores: Map<String, AircraftStoreView>
   public final val selections: Map<String, String>
   public final val presets: Map<String, Map<String, String>>
   public final val point: Vec3?
   public final val podActive: Boolean
   public final val message: String
   public final val fired: Map<String, Int>
   public final val seekPair: String
   public final val seekStatus: Int
   public final val seek: AircraftSeekView?
   public final val counts: Map<String, Int>
   public final val marks: List<AircraftDesignationMark>
   public final val messageError: Boolean
   public final val ammoExempt: Boolean
   public final val paid: Map<String, Int>
   public final val presetCosts: Map<String, Map<String, Int>>
   public final val helmetSight: Sight?

   public final val designationMarks: List<AircraftDesignationMark>
      public final get() {
         val var1: java.util.Collection = this.marks
         return (
            if (this.marks.isEmpty())
               CollectionsKt.listOfNotNull(if (this.point != null) AircraftDesignationMark(this.point, null, null, 6, null) else null)
               else
               var1
         ) as MutableList<AircraftDesignationMark>
      }


   private final val rackLayout: Map<String, Layout>
      private final get() {
         return this.rackLayout$delegate.getValue() as MutableMap<java.lang.String, AircraftStoreAttachment.Layout>
      }


   init {
      this.vehicle = vehicle
      this.entityId = entityId
      this.revision = revision
      this.definition = definition
      this.stores = stores
      this.selections = selections
      this.presets = presets
      this.point = point
      this.podActive = podActive
      this.message = message
      this.fired = fired
      this.seekPair = seekPair
      this.seekStatus = seekStatus
      this.seek = seek
      this.counts = counts
      this.marks = marks
      this.messageError = messageError
      this.ammoExempt = ammoExempt
      this.paid = paid
      this.presetCosts = presetCosts
      this.helmetSight = helmetSight
      this.rackLayout$delegate = LazyKt.lazy(AircraftArmamentSnapshot::rackLayout_delegate$lambda$6)
   }

   public fun payloadKg(choices: Map<String, String> = this.selections, quantities: Map<String, Int> = this.counts): Double {
      val var3: java.lang.Iterable = this.definition.getMounts()
      var var4: Double = 0.0

      for (Object var7 : var3) {
         val mount: AircraftMountView = var7 as AircraftMountView
         val var10000: AircraftStoreView = this.stores.get(choices.get((var7 as AircraftMountView).getId()))
         val var15: Double
         if (var10000 == null) {
            var15 = 0.0
         } else {
            val var10002: Int = quantities.get(mount.getId()) as Int
            val var16: Int
            if (var10002 != null) {
               var16 = var10002
            } else {
               val var17: Int = var10000.getFixedRackCount()
               var16 = (var17 ?: 1).toInt()
            }

            var15 = this.optionMassKg(var10000, var16) * mount.storePositions(var10000).size()
         }

         var4 += var15
      }

      return var4
   }

   private fun optionMassKg(store: AircraftStoreView, copies: Int): Double {
      val var10000: java.lang.Double = store.getSelectionMassKg()
      val var3: Double
      if (var10000 != null) {
         var3 = var10000
      } else {
         val var10001: Int = store.getCapacity()
         var3 = store.getMassKg() * (var10001 ?: 1) * copies + store.getRackMassKg()
      }

      return var3
   }

   private fun massPerMount(choices: Map<String, String>, quantities: Map<String, Int>): Map<String, Double> {
      val `$this$mapNotNull$iv`: java.lang.Iterable = this.definition.getMounts()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val mount: AircraftMountView = `element$iv$iv$iv` as AircraftMountView
         val var10000: AircraftStoreView = this.stores.get(choices.get((`element$iv$iv$iv` as AircraftMountView).getId()))
         val var19: Pair
         if (var10000 == null) {
            var19 = null
         } else {
            val var20: java.lang.String = mount.getId()
            val var10003: Int = quantities.get(mount.getId()) as Int
            val var21: Int
            if (var10003 != null) {
               var21 = var10003
            } else {
               val var22: Int = var10000.getFixedRackCount()
               var21 = (var22 ?: 1).toInt()
            }

            var19 = TuplesKt.to(var20, this.optionMassKg(var10000, var21) * mount.storePositions(var10000).size().toDouble())
         }

         if (var19 != null) {
            `destination$iv$iv`.add(var19)
         }
      }

      return MapsKt.toMap(`destination$iv$iv` as java.util.List)
   }

   public fun sideMassStatus(choices: Map<String, String> = this.selections, quantities: Map<String, Int> = this.counts): SideMassStatus? {
      return this.definition.getLoadoutRules().sideMassStatus(this.massPerMount(choices, quantities))
   }

   public fun massErrors(choices: Map<String, String> = this.selections, quantities: Map<String, Int> = this.counts): List<String> {
      val errors: ArrayList = ArrayList()
      var totalKg: Double = 0.0

      for (AircraftMountView mount : this.definition.getMounts()) {
         val var10000: AircraftStoreView = this.stores.get(choices.get(mount.getId()))
         if (var10000 != null) {
            if (!(var10000.getCategory() == "GUN_TURRET")) {
               val var23: Int = quantities.get(mount.getId()) as Int
               val var24: Int
               if (var23 != null) {
                  var24 = var23
               } else {
                  val var25: Int = var10000.getFixedRackCount()
                  var24 = (var25 ?: 1).toInt()
               }

               val perPylon: Double = this.optionMassKg(var10000, RangesKt.coerceAtLeast(var24, 1))
               val var12: Double = mount.getMaxPylonMassKg()
               if (!java.lang.Double.isInfinite(var12)
                  && !java.lang.Double.isNaN(var12)
                  && mount.getMaxPylonMassKg() > 0.0
                  && perPylon > mount.getMaxPylonMassKg() + 1.0E-6) {
                  val var21: java.util.Collection = errors
                  val var13: java.lang.String = "${mount.getName()} load (%.0f kg) exceeds %.0f kg pylon limit."
                  val var14: Locale = Locale.ROOT
                  val var15: Array<Any> = new Object[]{perPylon, mount.getMaxPylonMassKg()}
                  val var26: java.lang.String = java.lang.String.format(var14, var13, Arrays.copyOf(var15, var15.length))
                  var21.add(var26)
               }

               totalKg += perPylon * mount.storePositions(var10000).size()
            }
         }
      }

      if (this.definition.getMaxPayloadKg() > 0.0 && totalKg > this.definition.getMaxPayloadKg() + 1.0E-6) {
         val var16: java.util.Collection = errors
         val var19: Locale = Locale.ROOT
         val var20: Array<Any> = new Object[]{totalKg, this.definition.getMaxPayloadKg()}
         val var27: java.lang.String = java.lang.String.format(var19, "Total payload (%.0f kg) exceeds %.0f kg limit.", Arrays.copyOf(var20, var20.length))
         var16.add(var27)
      }

      return errors
   }

   public fun loadoutErrors(choices: Map<String, String> = this.selections, quantities: Map<String, Int> = this.counts): List<String> {
      return CollectionsKt.plus(
         this.massErrors(choices, quantities), this.definition.getLoadoutRules().evaluate(choices, this.massPerMount(choices, quantities))
      )
   }

   public fun maxCopies(mount: AircraftMountView, store: AircraftStoreView): Int {
      val var10000: AircraftPylonRacks = AircraftPylonRacks.INSTANCE
      val var10001: Int = this.definition.getMaxWeaponsPerPylon()
      val var10002: Int = mount.getMaxWeaponsPerPylon()
      val var10005: Int = store.getCapacity()
      return var10000.maxCopies(
         var10001,
         var10002,
         store.getMaxPerPylon(),
         store.getCategory(),
         var10005 ?: 1,
         store.getMassKg(),
         mount.getMaxPylonMassKg(),
         mount.getInternal(),
         store.getRackMassKg(),
         store.getSelectionMassKg(),
         store.getFixedRackCount()
      )
   }

   private fun sweepOffsets(mount: AircraftMountView, speed: Double): List<Vec3>? {
      val var10000: java.util.List
      if (mount.getSweepFrames().isEmpty()) {
         var10000 = null
      } else {
         val `$this$map$iv`: java.lang.Iterable = CollectionsKt.getIndices(mount.getPositions()) as java.lang.Iterable
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
         val var9: java.util.Iterator = `$this$map$iv`.iterator()

         while (var9.hasNext()) {
            val `item$iv$iv`: Int = (var9 as IntIterator).nextInt()
            `destination$iv$iv`.add(mount.position(`item$iv$iv`, speed).subtract(mount.getPositions().get(`item$iv$iv`)))
         }

         var10000 = `destination$iv$iv` as java.util.List
      }

      return var10000
   }

   private fun sweepOffsetsAtFraction(mount: AircraftMountView, fraction: Double): List<Vec3>? {
      val var10000: java.util.List
      if (mount.getSweepFrames().isEmpty()) {
         var10000 = null
      } else {
         val `$this$map$iv`: java.lang.Iterable = CollectionsKt.getIndices(mount.getPositions()) as java.lang.Iterable
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
         val var9: java.util.Iterator = `$this$map$iv`.iterator()

         while (var9.hasNext()) {
            val `item$iv$iv`: Int = (var9 as IntIterator).nextInt()
            `destination$iv$iv`.add(mount.positionAtFraction(`item$iv$iv`, fraction).subtract(mount.getPositions().get(`item$iv$iv`)))
         }

         var10000 = `destination$iv$iv` as java.util.List
      }

      return var10000
   }

   public fun rackPositions(mount: AircraftMountView): List<Vec3> {
      val var10000: AircraftStoreAttachment.Layout = this.getRackLayout().get(mount.getId())
      if (var10000 != null) {
         val var2: java.util.List = var10000.getPoints()
         if (var2 != null) {
            return var2
         }
      }

      return CollectionsKt.emptyList()
   }

   public fun rackPositions(mount: AircraftMountView, speed: Double): List<Vec3> {
      val `$this$map$iv`: java.lang.Iterable = this.rackPlacements(mount, speed)
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add((`item$iv$iv` as AircraftStoreAttachment.Placement).getPoint())
      }

      return `destination$iv$iv` as MutableList<Vec3>
   }

   public fun rackPositionsAtSweep(mount: AircraftMountView, fraction: Double): List<Vec3> {
      val `$this$map$iv`: java.lang.Iterable = this.rackPlacementsAtSweep(mount, fraction)
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add((`item$iv$iv` as AircraftStoreAttachment.Placement).getPoint())
      }

      return `destination$iv$iv` as MutableList<Vec3>
   }

   public fun rackPlacements(mount: AircraftMountView): List<Placement> {
      val var10000: AircraftStoreAttachment.Layout = this.getRackLayout().get(mount.getId())
      if (var10000 != null) {
         val var2: java.util.List = var10000.getPlacements()
         if (var2 != null) {
            return var2
         }
      }

      return CollectionsKt.emptyList()
   }

   public fun rackPlacements(mount: AircraftMountView, speed: Double): List<Placement> {
      val neutral: java.util.List = this.rackPlacements(mount)
      val var10000: java.util.List = this.sweepOffsets(mount, speed)
      if (var10000 == null) {
         return neutral
      } else {
         val offsets: java.util.List = var10000
         val `$this$mapIndexed$iv`: java.lang.Iterable = neutral
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(neutral, 10))
         var `index$iv$iv`: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            val var14: Int = `index$iv$iv`++
            if (var14 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val placement: AircraftStoreAttachment.Placement = `item$iv$iv` as AircraftStoreAttachment.Placement
            val var18: Int = (`item$iv$iv` as AircraftStoreAttachment.Placement).getPosition()
            val it: Int = var18.toInt()
            val var23: Boolean = 0 <= it && it < offsets.size()
            `destination$iv$iv`.add(
               placement.translated(offsets.get(if ((if (var23) var18 else null) != null) if (var23) var18 else null else var14 % offsets.size()) as Vec3)
            )
         }

         return `destination$iv$iv` as MutableList<AircraftStoreAttachment.Placement>
      }
   }

   public fun rackPlacementsAtSweep(mount: AircraftMountView, fraction: Double): List<Placement> {
      val neutral: java.util.List = this.rackPlacements(mount)
      val var10000: java.util.List = this.sweepOffsetsAtFraction(mount, fraction)
      if (var10000 == null) {
         return neutral
      } else {
         val offsets: java.util.List = var10000
         val `$this$mapIndexed$iv`: java.lang.Iterable = neutral
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(neutral, 10))
         var `index$iv$iv`: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            val var14: Int = `index$iv$iv`++
            if (var14 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val placement: AircraftStoreAttachment.Placement = `item$iv$iv` as AircraftStoreAttachment.Placement
            val var18: Int = (`item$iv$iv` as AircraftStoreAttachment.Placement).getPosition()
            val it: Int = var18.toInt()
            val var23: Boolean = 0 <= it && it < offsets.size()
            `destination$iv$iv`.add(
               placement.translated(offsets.get(if ((if (var23) var18 else null) != null) if (var23) var18 else null else var14 % offsets.size()) as Vec3)
            )
         }

         return `destination$iv$iv` as MutableList<AircraftStoreAttachment.Placement>
      }
   }

   public fun rackAdapters(mount: AircraftMountView): List<AdapterPlacement> {
      val var10000: AircraftStoreAttachment.Layout = this.getRackLayout().get(mount.getId())
      if (var10000 != null) {
         val var2: java.util.List = var10000.getAdapters()
         if (var2 != null) {
            return var2
         }
      }

      return CollectionsKt.emptyList()
   }

   public fun rackAdapters(mount: AircraftMountView, speed: Double): List<AdapterPlacement> {
      var var16: java.util.List
      run label24@{
         val var10000: AircraftStoreAttachment.Layout = this.getRackLayout().get(mount.getId())
         if (var10000 != null) {
            var16 = var10000.getAdapters()
            if (var16 != null) {
               return@label24
            }
         }

         var16 = CollectionsKt.emptyList()
      }

      var16 = this.sweepOffsets(mount, speed)
      if (var16 == null) {
         return var16
      } else {
         val offsets: java.util.List = var16
         val `$this$map$iv`: java.lang.Iterable = var16
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var16, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(
               (`item$iv$iv` as AircraftStoreAttachment.AdapterPlacement)
                  .translated(offsets.get((`item$iv$iv` as AircraftStoreAttachment.AdapterPlacement).getPosition()) as Vec3)
            )
         }

         return `destination$iv$iv` as MutableList<AircraftStoreAttachment.AdapterPlacement>
      }
   }

   public fun rackAdaptersAtSweep(mount: AircraftMountView, fraction: Double): List<AdapterPlacement> {
      var var16: java.util.List
      run label24@{
         val var10000: AircraftStoreAttachment.Layout = this.getRackLayout().get(mount.getId())
         if (var10000 != null) {
            var16 = var10000.getAdapters()
            if (var16 != null) {
               return@label24
            }
         }

         var16 = CollectionsKt.emptyList()
      }

      var16 = this.sweepOffsetsAtFraction(mount, fraction)
      if (var16 == null) {
         return var16
      } else {
         val offsets: java.util.List = var16
         val `$this$map$iv`: java.lang.Iterable = var16
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var16, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(
               (`item$iv$iv` as AircraftStoreAttachment.AdapterPlacement)
                  .translated(offsets.get((`item$iv$iv` as AircraftStoreAttachment.AdapterPlacement).getPosition()) as Vec3)
            )
         }

         return `destination$iv$iv` as MutableList<AircraftStoreAttachment.AdapterPlacement>
      }
   }

   public fun storePresent(mount: AircraftMountView, position: Int, nativeAmmo: Function<String, Int?>): Boolean {
      val var10000: AircraftStoreView = this.stores.get(this.selections.get(mount.getId()))
      if (var10000 == null) {
         return false
      } else if (!var10000.getNativePayloadModel()) {
         return this.storePresent(mount, position)
      } else {
         val var5: Int = mount.getPositions().size()
         val var10001: Int = this.counts.get(mount.getId())
         val var6: Int = (var10001 ?: 1).toInt()
         var var10003: java.util.List = mount.getNativeWeaponIds().get(var10000.getId())
         if (var10003 == null) {
            var10003 = CollectionsKt.emptyList()
         }

         return AircraftNativePayloadVisibility.present(var5, var6, position, var10003, nativeAmmo)
      }
   }

   public fun storePresent(mount: AircraftMountView, position: Int): Boolean {
      val var10000: AircraftStoreView = this.stores.get(this.selections.get(mount.getId()))
      if (var10000 == null) {
         return false
      } else if (var10000.getNativePayloadModel()) {
         return false
      } else if (!RELEASED_ONE_BY_ONE.contains(var10000.getCategory()) && !var10000.getGuidedAirToAir()) {
         return true
      } else {
         val var5: Int = var10000.getCapacity()
         val capacity: Int = (var5 ?: 1).toInt()
         val var6: Int = this.fired.get(mount.getId())
         val var7: Int = (var6 ?: 0).toInt()
         val var10001: Int = (capacity - 1) * mount.getPositions().size()
         val var10002: Int = this.counts.get(mount.getId())
         return var7 < var10001 * (var10002 ?: 1) + position + 1
      }
   }

   public fun visibleBones(): Set<String> {
      val var1: java.util.Set = SetsKt.createSetBuilder()
      val `$this$visibleBones_u24lambda_u2417`: java.util.Set = var1

      for (AircraftMountView mount : this.definition.getMounts()) {
         val var10000: java.util.List = mount.getGroups().get(this.selections.get(mount.getId()))
         if (var10000 != null) {
            `$this$visibleBones_u24lambda_u2417`.addAll(var10000)
         }
      }

      val var8: java.util.Set = Collections.unmodifiableSet(SetsKt.build(var1))
      return var8
   }

   public fun allStoreBones(): Set<String> {
      val var1: java.util.Set = SetsKt.createSetBuilder()
      val `$this$allStoreBones_u24lambda_u2420`: java.util.Set = var1

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         `$this$allStoreBones_u24lambda_u2420`.addAll(`element$iv` as java.util.Collection)
      }

      for (Object element$iv : $this$forEach$iv) {
         val `$this$forEach$ivx`: java.lang.Iterable
         for (Object element$ivx : $this$forEach$ivx) {
            `$this$allStoreBones_u24lambda_u2420`.addAll(`element$ivx` as java.util.Collection)
         }
      }

      val var10000: java.util.Set = Collections.unmodifiableSet(SetsKt.build(var1))
      return var10000
   }

   public operator fun component1(): UUID {
      return this.vehicle
   }

   public operator fun component2(): Int {
      return this.entityId
   }

   public operator fun component3(): Long {
      return this.revision
   }

   public operator fun component4(): AircraftDefinitionView {
      return this.definition
   }

   public operator fun component5(): Map<String, AircraftStoreView> {
      return this.stores
   }

   public operator fun component6(): Map<String, String> {
      return this.selections
   }

   public operator fun component7(): Map<String, Map<String, String>> {
      return this.presets
   }

   public operator fun component8(): Vec3? {
      return this.point
   }

   public operator fun component9(): Boolean {
      return this.podActive
   }

   public operator fun component10(): String {
      return this.message
   }

   public operator fun component11(): Map<String, Int> {
      return this.fired
   }

   public operator fun component12(): String {
      return this.seekPair
   }

   public operator fun component13(): Int {
      return this.seekStatus
   }

   public operator fun component14(): AircraftSeekView? {
      return this.seek
   }

   public operator fun component15(): Map<String, Int> {
      return this.counts
   }

   public operator fun component16(): List<AircraftDesignationMark> {
      return this.marks
   }

   public operator fun component17(): Boolean {
      return this.messageError
   }

   public operator fun component18(): Boolean {
      return this.ammoExempt
   }

   public operator fun component19(): Map<String, Int> {
      return this.paid
   }

   public operator fun component20(): Map<String, Map<String, Int>> {
      return this.presetCosts
   }

   public operator fun component21(): Sight? {
      return this.helmetSight
   }

   public fun copy(
      vehicle: UUID = this.vehicle,
      entityId: Int = this.entityId,
      revision: Long = this.revision,
      definition: AircraftDefinitionView = this.definition,
      stores: Map<String, AircraftStoreView> = this.stores,
      selections: Map<String, String> = this.selections,
      presets: Map<String, Map<String, String>> = this.presets,
      point: Vec3? = this.point,
      podActive: Boolean = this.podActive,
      message: String = this.message,
      fired: Map<String, Int> = this.fired,
      seekPair: String = this.seekPair,
      seekStatus: Int = this.seekStatus,
      seek: AircraftSeekView? = this.seek,
      counts: Map<String, Int> = this.counts,
      marks: List<AircraftDesignationMark> = this.marks,
      messageError: Boolean = this.messageError,
      ammoExempt: Boolean = this.ammoExempt,
      paid: Map<String, Int> = this.paid,
      presetCosts: Map<String, Map<String, Int>> = this.presetCosts,
      helmetSight: Sight? = this.helmetSight
   ): AircraftArmamentSnapshot {
      return AircraftArmamentSnapshot(
         vehicle,
         entityId,
         revision,
         definition,
         stores,
         selections,
         presets,
         point,
         podActive,
         message,
         fired,
         seekPair,
         seekStatus,
         seek,
         counts,
         marks,
         messageError,
         ammoExempt,
         paid,
         presetCosts,
         helmetSight
      )
   }

   public override fun toString(): String {
      return "AircraftArmamentSnapshot(vehicle=${this.vehicle}, entityId=${this.entityId}, revision=${this.revision}, definition=${this.definition}, stores=${this.stores}, selections=${this.selections}, presets=${this.presets}, point=${this.point}, podActive=${this.podActive}, message=${this.message}, fired=${this.fired}, seekPair=${this.seekPair}, seekStatus=${this.seekStatus}, seek=${this.seek}, counts=${this.counts}, marks=${this.marks}, messageError=${this.messageError}, ammoExempt=${this.ammoExempt}, paid=${this.paid}, presetCosts=${this.presetCosts}, helmetSight=${this.helmetSight})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   (
                                                            (
                                                                     (
                                                                              (
                                                                                       (
                                                                                                (
                                                                                                         (
                                                                                                                  (
                                                                                                                           (
                                                                                                                                    (
                                                                                                                                             (
                                                                                                                                                      (
                                                                                                                                                               (
                                                                                                                                                                        (
                                                                                                                                                                                 this.vehicle
                                                                                                                                                                                          .hashCode()
                                                                                                                                                                                       * 31
                                                                                                                                                                                    + Integer.hashCode(
                                                                                                                                                                                       this.entityId
                                                                                                                                                                                    )
                                                                                                                                                                              )
                                                                                                                                                                              * 31
                                                                                                                                                                           + java.lang.Long.hashCode(
                                                                                                                                                                              this.revision
                                                                                                                                                                           )
                                                                                                                                                                     )
                                                                                                                                                                     * 31
                                                                                                                                                                  + this.definition
                                                                                                                                                                     .hashCode()
                                                                                                                                                            )
                                                                                                                                                            * 31
                                                                                                                                                         + this.stores
                                                                                                                                                            .hashCode()
                                                                                                                                                   )
                                                                                                                                                   * 31
                                                                                                                                                + this.selections
                                                                                                                                                   .hashCode()
                                                                                                                                          )
                                                                                                                                          * 31
                                                                                                                                       + this.presets
                                                                                                                                          .hashCode()
                                                                                                                                 )
                                                                                                                                 * 31
                                                                                                                              + (
                                                                                                                                 if (this.point == null)
                                                                                                                                    0
                                                                                                                                    else
                                                                                                                                    this.point.hashCode()
                                                                                                                              )
                                                                                                                        )
                                                                                                                        * 31
                                                                                                                     + java.lang.Boolean.hashCode(
                                                                                                                        this.podActive
                                                                                                                     )
                                                                                                               )
                                                                                                               * 31
                                                                                                            + this.message.hashCode()
                                                                                                      )
                                                                                                      * 31
                                                                                                   + this.fired.hashCode()
                                                                                             )
                                                                                             * 31
                                                                                          + this.seekPair.hashCode()
                                                                                    )
                                                                                    * 31
                                                                                 + Integer.hashCode(this.seekStatus)
                                                                           )
                                                                           * 31
                                                                        + (if (this.seek == null) 0 else this.seek.hashCode())
                                                                  )
                                                                  * 31
                                                               + this.counts.hashCode()
                                                         )
                                                         * 31
                                                      + this.marks.hashCode()
                                                )
                                                * 31
                                             + java.lang.Boolean.hashCode(this.messageError)
                                       )
                                       * 31
                                    + java.lang.Boolean.hashCode(this.ammoExempt)
                              )
                              * 31
                           + this.paid.hashCode()
                     )
                     * 31
                  + this.presetCosts.hashCode()
            )
            * 31
         + (if (this.helmetSight == null) 0 else this.helmetSight.hashCode())
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is AircraftArmamentSnapshot) {
         return false
      } else {
         val var2: AircraftArmamentSnapshot = other as AircraftArmamentSnapshot
         if (!(this.vehicle == (other as AircraftArmamentSnapshot).vehicle)) {
            return false
         } else if (this.entityId != var2.entityId) {
            return false
         } else if (this.revision != var2.revision) {
            return false
         } else if (!(this.definition == var2.definition)) {
            return false
         } else if (!(this.stores == var2.stores)) {
            return false
         } else if (!(this.selections == var2.selections)) {
            return false
         } else if (!(this.presets == var2.presets)) {
            return false
         } else if (!(this.point == var2.point)) {
            return false
         } else if (this.podActive != var2.podActive) {
            return false
         } else if (!(this.message == var2.message)) {
            return false
         } else if (!(this.fired == var2.fired)) {
            return false
         } else if (!(this.seekPair == var2.seekPair)) {
            return false
         } else if (this.seekStatus != var2.seekStatus) {
            return false
         } else if (!(this.seek == var2.seek)) {
            return false
         } else if (!(this.counts == var2.counts)) {
            return false
         } else if (!(this.marks == var2.marks)) {
            return false
         } else if (this.messageError != var2.messageError) {
            return false
         } else if (this.ammoExempt != var2.ammoExempt) {
            return false
         } else if (!(this.paid == var2.paid)) {
            return false
         } else if (!(this.presetCosts == var2.presetCosts)) {
            return false
         } else {
            return this.helmetSight == var2.helmetSight
         }
      }
   }

   @JvmStatic
   fun `rackLayout_delegate$lambda$6`(`this$0`: AircraftArmamentSnapshot): java.util.Map {
      val `$this$associate$iv`: java.lang.Iterable = `this$0`.definition.getMounts()
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`$this$associate$iv`, 10)), 16)
      )

      for (Object element$iv$iv : $this$associate$iv) {
         val mount: AircraftMountView = `element$iv$iv` as AircraftMountView
         val store: AircraftStoreView = `this$0`.stores.get(`this$0`.selections.get((`element$iv$iv` as AircraftMountView).getId()))
         val var10000: Int
         if (store == null) {
            var10000 = 1
         } else {
            val var32: Int = `this$0`.counts.get(mount.getId())
            var10000 = RangesKt.coerceIn((var32 ?: 1).toInt(), 1, `this$0`.maxCopies(mount, store))
         }

         val var33: java.lang.String = mount.getId()
         val var10001: AircraftStoreAttachment.Layout
         if (store == null) {
            var10001 = AircraftStoreAttachment.Layout(CollectionsKt.emptyList(), CollectionsKt.emptyList())
         } else {
            val var34: AircraftStoreAttachment = AircraftStoreAttachment.INSTANCE
            val var10002: java.util.List = mount.getPositions()
            val var10003: java.util.List = mount.getStations()
            val var10004: Boolean = mount is AircraftPairView
            val var10005: Boolean = mount.getInternal()
            val var10006: AircraftStoreAttachment.Anchors = store.getAnchors()
            var var10007: AircraftStoreAttachment.RackAdapter = mount.getRackAdapters().get(store.getId())
            if (var10007 == null) {
               var10007 = store.getRackAdapter()
            }

            val var10009: Vec3 = store.getRackSpacing()
            val var10010: Int = store.getRackColumns()
            val var10011: java.lang.String = store.getId()
            val var10012: Boolean = mount.getRackAdapters().containsKey(store.getId()) || store.getPreferRackAdapter()
            val var14: java.util.List = mount.storePositions(store)
            val var30: Boolean = var14.size() < mount.getPositions().size()
            var10001 = var34.layout(
               var10002,
               var10003,
               var10004,
               var10005,
               var10006,
               var10007,
               var10000,
               var10009,
               var10010,
               var10011,
               var10012,
               if ((if (var30) var14 else null) != null) CollectionsKt.single(if (var30) var14 else null) as Int else null,
               mount.getPylonAdapter()
            )
         }

         val var31: Pair = TuplesKt.to(var33, var10001)
         `destination$iv$iv`.put(var31.getFirst(), var31.getSecond())
      }

      return `destination$iv$iv`
   }

      public companion object {
      private final val RELEASED_ONE_BY_ONE: Set<String>
      private final val categories: Set<String>

      public fun decode(json: JsonObject): AircraftArmamentSnapshot? {
         val var2: AircraftArmamentSnapshot.DecodeResult = this.decodeResult(json)
         return if ((var2 as? AircraftArmamentSnapshot.DecodeResult.Ok) != null) (var2 as? AircraftArmamentSnapshot.DecodeResult.Ok).getSnapshot() else null
      }

      public fun decodeResult(json: JsonObject): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot.DecodeResult {
         try {
            val var177: UUID = UUID.fromString(string$default(this, json, "Vehicle", 36, false, 8, null))
            val e: Int = this.integer(json, "EntityId", 0, Integer.MAX_VALUE)
            val var178: JsonElement = json.get("Revision")
            if (var178 == null) {
               throw IllegalStateException("revision".toString())
            } else if (!var178.isJsonPrimitive() || !var178.getAsJsonPrimitive().isNumber()) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               val raw: Long = var178.getAsBigDecimal().longValueExact()
               if (raw < 0L) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               } else {
                  val it: JsonObject = json.getAsJsonObject("Definition")
                  if (it == null) {
                     throw IllegalStateException("definition".toString())
                  } else {
                     val var181: JsonObject = it
                     if (this.integer(it, "Schema", 1, 1) != 1) {
                        throw IllegalArgumentException("Failed requirement.".toString())
                     } else {
                        var var649: AircraftHelmetSight.Sight
                        run label801@{
                           AircraftHelmetSight.INSTANCE.validateSight(it)
                           val var183: JsonElement = it.get("HelmetSight")
                           if (var183 != null) {
                              val var186: JsonElement = if (!var183.isJsonNull()) var183 else null
                              if (var186 != null) {
                                 val pairs: JsonObject = var186.getAsJsonObject()
                                 if (pairs != null) {
                                    val var10002: java.lang.String = pairs.get("Name").getAsString()
                                    var649 = AircraftHelmetSight.Sight(var10002, pairs.get("MaxOffBoresightDegrees").getAsDouble())
                                    return@label801
                                 }
                              }
                           }

                           var649 = null
                        }

                        val var184: java.util.Map = AircraftStoreAttachment.INSTANCE.sharedAdapters(it)
                        val var187: java.util.Map = AircraftStoreAttachment.INSTANCE.sharedPylonAdapters(it)
                        val singles: java.lang.Iterable = this.array(it, "Pairs", 32) as java.lang.Iterable
                        val rawStores: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(singles, 10))

                        for (Object item$iv$iv : $this$map$iv) {
                           val fired: JsonObject = (rawCounts as JsonElement).getAsJsonObject()
                           if (fired.has("Position")) {
                              throw IllegalArgumentException("Failed requirement.".toString())
                           }

                           val var650: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                           val rawPresets: java.util.List = var650.strings(fired, "AllowedStores", 256)
                           val hasMessageError: java.lang.Iterable = rawPresets
                           val messageError: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion

                           for (Object element$iv : hasMessageError) {
                              messageError.resource(presetCosts as java.lang.String)
                           }

                           val p0: java.util.List = rawPresets
                           val var286: java.util.Map = AircraftArmamentSnapshot.Companion.groups(fired, "StoreGroups")
                           val presets: java.lang.Iterable = var286.keySet()
                           var var651: Boolean
                           if (presets is java.util.Collection && (presets as java.util.Collection).isEmpty()) {
                              var651 = true
                           } else {
                              val var329: java.util.Iterator = presets.iterator()

                              while (true) {
                                 if (!var329.hasNext()) {
                                    var651 = true
                                    break
                                 }

                                 if (!p0.contains(var329.next() as java.lang.String)) {
                                    var651 = false
                                    break
                                 }
                              }
                           }

                           if (!var651) {
                              throw IllegalArgumentException("Failed requirement.".toString())
                           }

                           val var700: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, fired, "Id", 64, false, 8, null)
                           val var10003: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, fired, "Name", 96, false, 8, null)
                           val var10004: Vec3 = AircraftArmamentSnapshot.Companion.vector(fired.get("Left"), 4096.0)
                           val var10005: Vec3 = AircraftArmamentSnapshot.Companion.vector(fired.get("Right"), 4096.0)
                           val var10008: Int = AircraftArmamentSnapshot.Companion.optionalInteger(fired, "MaxWeaponsPerPylon", 12)
                           val var10009: Double = AircraftArmamentSnapshot.Companion
                              .number(
                                 fired,
                                 "MaxPylonMassKg",
                                 AircraftArmamentSnapshot.Companion.number(var181, "MaxPylonMassKg", java.lang.Double.POSITIVE_INFINITY, 0.1, 100000.0),
                                 0.1,
                                 100000.0
                              )
                           val var10010: java.util.List = AircraftMountSweep.Companion.decode(fired, 2)
                           val var10011: java.util.List = AircraftArmamentSnapshot.Companion.stations(fired, var184, var187)
                           val var10012: java.util.Map = AircraftStoreAttachment.INSTANCE.mountAdapters(fired, var184)
                           val var10013: java.util.Map = AircraftArmamentSnapshot.Companion.nativeWeaponIds(fired, p0)
                           val var10014: JsonElement = fired.get("OneSidedPosition")
                           rawStores.add(
                              AircraftPairView(
                                 var700,
                                 var10003,
                                 var10004,
                                 var10005,
                                 p0,
                                 var286,
                                 var10008,
                                 var10009,
                                 var10010,
                                 var10011,
                                 var10012,
                                 var10013,
                                 if ((if (var10014 != null) var10014.getAsString() else null) == "Left") 0 else 1,
                                 AircraftStoreAttachment.INSTANCE.pylonAdapter(fired, var187, var184)
                              )
                           )
                        }

                        val var190: java.util.List = rawStores as java.util.List
                        val `$this$map$ivx`: java.lang.Iterable = rawStores as java.util.List
                        var `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(rawStores as java.util.List, 10))

                        for (Object item$iv$iv : $this$map$ivx) {
                           `destination$iv$ivx`.add((var270 as AircraftPairView).getId())
                        }

                        if (CollectionsKt.distinct(`destination$iv$ivx` as java.util.List).size() != var190.size()) {
                           throw IllegalArgumentException("Failed requirement.".toString())
                        } else {
                           var `$this$map$ivxx`: java.lang.Iterable = this.array(var181, "Singles", 32) as java.lang.Iterable
                           var `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$ivxx`, 10))

                           for (Object item$iv$iv : $this$map$ivxx) {
                              val var289: JsonObject = (var246 as JsonElement).getAsJsonObject()
                              if (var289.has("Left") || var289.has("Right")) {
                                 throw IllegalArgumentException("Failed requirement.".toString())
                              }

                              val var652: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                              val var303: java.util.List = var652.strings(var289, "AllowedStores", 256)
                              val var341: java.lang.Iterable = var303
                              val var354: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion

                              for (Object element$iv : var341) {
                                 var354.resource(var378 as java.lang.String)
                              }

                              val allowedx: java.util.List = var303
                              val groupsx: java.util.Map = AircraftArmamentSnapshot.Companion.groups(var289, "StoreGroups")
                              val `$this$all$ivx`: java.lang.Iterable = groupsx.keySet()
                              var var653: Boolean
                              if (`$this$all$ivx` is java.util.Collection && (`$this$all$ivx` as java.util.Collection).isEmpty()) {
                                 var653 = true
                              } else {
                                 val var342: java.util.Iterator = `$this$all$ivx`.iterator()

                                 while (true) {
                                    if (!var342.hasNext()) {
                                       var653 = true
                                       break
                                    }

                                    if (!allowedx.contains(var342.next() as java.lang.String)) {
                                       var653 = false
                                       break
                                    }
                                 }
                              }

                              if (!var653) {
                                 throw IllegalArgumentException("Failed requirement.".toString())
                              }

                              val var654: JsonElement = var289.get("Internal")
                              val var319: Boolean = var654 != null && var654.getAsBoolean()
                              val var332: Int = if (var319)
                                 (
                                    if (var289.has("MaxWeaponsPerPylon") && !var289.get("MaxWeaponsPerPylon").isJsonNull())
                                       AircraftArmamentSnapshot.Companion.optionalInteger(var289, "MaxWeaponsPerPylon", 12)
                                       else
                                       (
                                          if (var181.has("MaxWeaponsPerPylon") && !var181.get("MaxWeaponsPerPylon").isJsonNull())
                                             AircraftArmamentSnapshot.Companion.optionalInteger(var181, "MaxWeaponsPerPylon", 12)
                                             else
                                             512
                                       )
                                 )
                                 else
                                 AircraftArmamentSnapshot.Companion.optionalInteger(var289, "MaxWeaponsPerPylon", 12)
                              val var655: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, var289, "Id", 64, false, 8, null)
                              val var10001: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, var289, "Name", 96, false, 8, null)
                              val var701: Vec3 = AircraftArmamentSnapshot.Companion.vector(var289.get("Position"), 128.0)
                              var var707: java.util.List = allowedx
                              var var711: java.util.Map = groupsx
                              var var716: Int = var332
                              val var10006: Double = AircraftArmamentSnapshot.Companion
                                 .number(
                                    var289,
                                    "MaxPylonMassKg",
                                    AircraftArmamentSnapshot.Companion.number(var181, "MaxPylonMassKg", java.lang.Double.POSITIVE_INFINITY, 0.1, 100000.0),
                                    0.1,
                                    100000.0
                                 )
                              var var10007: Boolean = var319
                              val var730: JsonElement = var289.get("QuantitySelectable")
                              val var731: Boolean = if (var730 != null) var730.getAsBoolean() else var319
                              val var735: java.util.List = AircraftMountSweep.Companion.decode(var289, 1)
                              val var739: java.util.List = AircraftArmamentSnapshot.Companion.stations(var289, var184, var187)
                              val var744: java.util.Map = AircraftStoreAttachment.INSTANCE.mountAdapters(var289, var184)
                              val var748: java.util.Map = AircraftArmamentSnapshot.Companion.nativeWeaponIds(var289, allowedx)
                              val var753: java.lang.String
                              if (var289.get("Mirror") != null) {
                                 val `$this$associate$iv`: java.lang.String = string$default(
                                    AircraftArmamentSnapshot.Companion, var289, "Mirror", 64, false, 8, null
                                 )
                                 var707 = allowedx
                                 var711 = groupsx
                                 var716 = var332
                                 var10007 = var319
                                 var753 = `$this$associate$iv`
                              } else {
                                 var753 = null
                              }

                              `destination$iv$ivxx`.add(
                                 AircraftSingleView(
                                    var655,
                                    var10001,
                                    var701,
                                    var707,
                                    var711,
                                    var716,
                                    var10006,
                                    var10007,
                                    var731,
                                    var735,
                                    var739,
                                    var744,
                                    var748,
                                    var753,
                                    AircraftStoreAttachment.INSTANCE.pylonAdapter(var289, var187, var184)
                                 )
                              )
                           }

                           val var191: java.util.List = `destination$iv$ivxx` as java.util.List
                           if (var190.size() + (`destination$iv$ivxx` as java.util.List).size() > 32) {
                              throw IllegalArgumentException("Failed requirement.".toString())
                           } else {
                              `$this$map$ivxx` = var190
                              `destination$iv$ivxx` = ArrayList(CollectionsKt.collectionSizeOrDefault(var190, 10))

                              for (Object item$iv$iv : $this$map$ivxx) {
                                 `destination$iv$ivxx`.add((var247 as AircraftPairView).getId())
                              }

                              val var656: java.util.Collection = `destination$iv$ivxx` as java.util.List
                              `$this$map$ivxx` = var191
                              `destination$iv$ivxx` = ArrayList(CollectionsKt.collectionSizeOrDefault(var191, 10))

                              for (Object item$iv$iv : $this$map$ivxx) {
                                 `destination$iv$ivxx`.add((var248 as AircraftSingleView).getId())
                              }

                              if (CollectionsKt.distinct(CollectionsKt.plus(var656, `destination$iv$ivxx` as java.util.List)).size()
                                 != var190.size() + var191.size()) {
                                 throw IllegalArgumentException("Failed requirement.".toString())
                              } else {
                                 run label890@{
                                    val var202: JsonElement = var181.get("Pod")
                                    if (var202 != null) {
                                       val var208: JsonElement = if (!var202.isJsonNull()) var202 else null
                                       if (var208 != null) {
                                          val var217: JsonObject = var208.getAsJsonObject()
                                          if (var217 != null) {
                                             val var261: Float = AircraftArmamentSnapshot.Companion.number(var217, "YawLimit", 170.0, 1.0, 180.0).toFloat()
                                             val var274: Float = AircraftArmamentSnapshot.Companion.number(var217, "PitchMin", -90.0, -90.0, 90.0).toFloat()
                                             val var290: Float = AircraftArmamentSnapshot.Companion.number(var217, "PitchMax", 20.0, -90.0, 90.0).toFloat()
                                             if (!(var274 < var290)) {
                                                throw IllegalArgumentException("Failed requirement.".toString())
                                             }

                                             val mountx: java.lang.String = if (var217.get("Mount") != null)
                                                string$default(AircraftArmamentSnapshot.Companion, var217, "Mount", 64, false, 8, null)
                                                else
                                                null
                                             var657 = AircraftPodView(
                                                AircraftArmamentSnapshot.Companion.vector(var217.get("Position"), 4096.0),
                                                var261,
                                                var274,
                                                var290,
                                                string$default(AircraftArmamentSnapshot.Companion, var217, "Source", 512, false, 8, null),
                                                AircraftArmamentSnapshot.Companion.number(var217, "MaxZoom", 24.0, 1.0, 64.0),
                                                AircraftArmamentSnapshot.Companion.number(var217, "Range", 8192.0, 1.0, 8192.0),
                                                mountx,
                                                if (mountx == null) 0 else AircraftArmamentSnapshot.Companion.integer(var217, "MountPosition", 0, 1)
                                             )
                                             return@label890
                                          }
                                       }
                                    }

                                    var657 = null
                                 }

                                 if (var657 != null) {
                                    val var203: java.lang.String = var657.getMount()
                                    if (var203 != null) {
                                       val mountx: java.lang.String = var203
                                       val var262: java.util.Iterator = var190.iterator()

                                       while (true) {
                                          if (var262.hasNext()) {
                                             val var275: Any = var262.next()
                                             if (!((var275 as AircraftPairView).getId() == mountx)) {
                                                continue
                                             }

                                             var649 = (AircraftHelmetSight.Sight)var275
                                             break
                                          }

                                          var649 = null
                                          break
                                       }

                                       run label944@{
                                          val var661: AircraftPairView = var649 as AircraftPairView
                                          if (var649 as AircraftPairView != null) {
                                             val var662: java.util.List = var661.getPositions()
                                             if (var662 != null) {
                                                var666 = var662.size()
                                                return@label944
                                             }
                                          }

                                          val var307: java.util.Iterator = var191.iterator()

                                          while (true) {
                                             if (!var307.hasNext()) {
                                                var649 = null
                                                break
                                             }

                                             val var321: Any = var307.next()
                                             if ((var321 as AircraftSingleView).getId() == mountx) {
                                                var649 = (AircraftHelmetSight.Sight)var321
                                                break
                                             }
                                          }

                                          val var664: AircraftSingleView = var649 as AircraftSingleView
                                          if (var649 as AircraftSingleView == null) {
                                             throw IllegalStateException("unknown pod station".toString())
                                          }

                                          val var665: java.util.List = var664.getPositions()
                                          if (var665 == null) {
                                             throw IllegalStateException("unknown pod station".toString())
                                          }

                                          var666 = var665.size()
                                       }

                                       if (var657.getMountPosition() >= var666) {
                                          throw IllegalArgumentException("Failed requirement.".toString())
                                       }
                                    }
                                 }

                                 val var667: java.lang.String = string$default(this, var181, "Name", 96, false, 8, null)
                                 val var690: java.util.List = this.strings(var181, "BuiltInWeapons", 64)
                                 val var209: java.util.List = Collections.unmodifiableList(var190)
                                 var var712: java.util.Map = this.groups(var181, "StoreGroups")
                                 val var210: java.util.List = Collections.unmodifiableList(var191)
                                 val var722: Double = this.number(var181, "MaxPayloadKg", 0.0, 0.0, 100000.0)
                                 val var726: Int = this.optionalInteger(var181, "MaxWeaponsPerPylon", 1)
                                 val var211: java.lang.Iterable = var190
                                 val var86: AircraftLoadoutRules.Companion = AircraftLoadoutRules.Companion
                                 `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(var211, 10))

                                 for (Object item$iv$iv : var211) {
                                    `destination$iv$ivx`.add((var277 as AircraftPairView).getId())
                                 }

                                 val var740: java.util.Collection = `destination$iv$ivx` as java.util.List
                                 val var212: java.lang.Iterable = var191
                                 `destination$iv$ivx` = ArrayList(CollectionsKt.collectionSizeOrDefault(var191, 10))

                                 for (Object item$iv$iv : var212) {
                                    `destination$iv$ivx`.add((var278 as AircraftSingleView).getId())
                                 }

                                 val var204: AircraftDefinitionView = AircraftDefinitionView(
                                    var667,
                                    var690,
                                    var209,
                                    var657,
                                    var712,
                                    var210,
                                    var722,
                                    var726,
                                    var86.parse(var181, CollectionsKt.toSet(CollectionsKt.plus(var740, `destination$iv$ivx` as java.util.List)))
                                 )
                                 val var221: JsonObject = json.getAsJsonObject("Stores")
                                 if (var221 == null) {
                                    throw IllegalStateException("stores".toString())
                                 } else if (var221.size() > 256) {
                                    throw IllegalArgumentException("Failed requirement.".toString())
                                 } else {
                                    val var228: java.util.Set = var221.entrySet()
                                    val var229: java.lang.Iterable = var228
                                    val `destination$iv$ivxxx`: java.util.Map = LinkedHashMap(
                                       RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var228, 10)), 16)
                                    )

                                    for (Object element$iv$iv : $this$associate$iv) {
                                       val var344: Entry = var322 as Entry
                                       val var364: java.lang.String = var344.getKey() as java.lang.String
                                       val var371: JsonElement = var344.getValue() as JsonElement
                                       val var668: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                       var668.resource(var364)
                                       val var379: JsonObject = var371.getAsJsonObject()
                                       val var669: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                       if (var669.integer(var379, "Schema", 1, 1) != 1) {
                                          throw IllegalArgumentException("Failed requirement.".toString())
                                       }

                                       AircraftStoreAttachment.INSTANCE.validateStore(var379)
                                       AircraftElectronicSupport.INSTANCE.validateStore(var379)
                                       AircraftEcmPods.INSTANCE.validateStore(var379)
                                       AircraftExternalFuelTanks.validateStore(var379)
                                       AircraftAntiRadiation.validateStore(var379)
                                       AircraftGunTurrets.INSTANCE.validateStore(var379)
                                       AircraftHelmetSight.INSTANCE.validateStore(var379)
                                       val var393: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, var379, "Category", 32, false, 8, null)
                                       if (!AircraftArmamentSnapshot.access$getCategories$cp().contains(var393)) {
                                          throw IllegalArgumentException(("unknown store category: $var393").toString())
                                       }

                                       var var404: java.lang.String
                                       var394 = AircraftArmamentSnapshot.Companion.optionalResource(var379, "AmmoItem")
                                       var404 = AircraftLoadoutCost.ammoId(var379)
                                       label758@
                                       if (var393 == "AIR_TO_AIR") {
                                          val var417: JsonObject = var379.getAsJsonObject("Guidance")
                                          if (var417 != null) {
                                             val var439: JsonElement = var417.get("HelmetOffBoresightDegrees")
                                             if (var439 != null) {
                                                val var475: JsonElement = if (!var439.isJsonNull()) var439 else null
                                                if (var475 != null) {
                                                   var670 = var475.getAsDouble()
                                                   break@label758
                                                }
                                             }
                                          }

                                          var670 = null
                                       } else {
                                          var670 = null
                                       }

                                       val var418: AircraftStorePerformance.Stats = AircraftStorePerformance.INSTANCE
                                          .of(var379, AircraftStorePerformance.LoadedProfiles.INSTANCE)
                                       var var671: java.lang.String = var364
                                       var var691: java.lang.String = var364
                                       var var703: java.lang.String = string$default(AircraftArmamentSnapshot.Companion, var379, "Name", 96, false, 8, null)
                                       var var708: java.lang.String = var393
                                       val var713: ResourceLocation = AircraftArmamentSnapshot.Companion.optionalResource(var379, "Item")
                                       var var718: ResourceLocation = AircraftArmamentSnapshot.Companion.optionalResource(var379, "Model")
                                       val var723: ResourceLocation = AircraftArmamentSnapshot.Companion.optionalResource(var379, "Texture")
                                       val var727: Double = AircraftArmamentSnapshot.Companion.number(var379, "Scale", 1.0, 0.001, 64.0)
                                       var var732: Int
                                       if (var379.get("Capacity") != null) {
                                          val itx: Int = AircraftArmamentSnapshot.Companion.integer(var379, "Capacity", 1, 100000)
                                          var671 = var364
                                          var691 = var364
                                          var708 = var393
                                          var732 = itx
                                       } else {
                                          var732 = null
                                       }

                                       var var736: Boolean
                                       var var745: Int
                                       var var750: Vec3
                                       run label742@{
                                          var736 = SetsKt.setOf(new java.lang.String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"}).contains(var393)
                                             && var379.has("Guidance")
                                          var741 = AircraftArmamentSnapshot.Companion.number(var379, "MassKg", 0.0, 0.0, 50000.0)
                                          var745 = AircraftArmamentSnapshot.Companion.optionalInteger(var379, "MaxPerPylon", 1)
                                          val var749: JsonElement = var379.get("RackSpacing")
                                          if (var749 != null) {
                                             val `$i$f$associateTo`: Vec3 = AircraftArmamentSnapshot.Companion.vector(var749, 8.0)
                                             var750 = `$i$f$associateTo`
                                             if (`$i$f$associateTo` != null) {
                                                return@label742
                                             }
                                          }

                                          var750 = Vec3(0.6, 0.4, 0.0)
                                       }

                                       var var754: Int = if (var379.get("FixedRackCount") != null)
                                          AircraftArmamentSnapshot.Companion.integer(var379, "FixedRackCount", 2, 12)
                                          else
                                          null
                                       var var757: java.lang.String = AircraftGuidanceLabels.INSTANCE.mode(var379)
                                       var var10015: ResourceLocation = var394
                                       var var10016: Int
                                       if (var379.get("RackColumns") != null) {
                                          val var62: Int = AircraftArmamentSnapshot.Companion.integer(var379, "RackColumns", 1, 12)
                                          var10015 = var394
                                          var10016 = var62
                                       } else {
                                          var10016 = null
                                       }

                                       var var763: java.lang.String
                                       var var10017: Double
                                       run label735@{
                                          var10017 = AircraftArmamentSnapshot.Companion.number(var379, "RackMassKg", 0.0, 0.0, 2000.0)
                                          val var10018: JsonElement = var379.get("ModelForward")
                                          if (var10018 != null) {
                                             var763 = var10018.getAsString()
                                             if (var763 != null) {
                                                if (!AircraftStoreModelForward.INSTANCE.getValues().contains(var763)) {
                                                   throw IllegalArgumentException("Failed requirement.".toString())
                                                }

                                                var763 = var763
                                                if (var763 != null) {
                                                   return@label735
                                                }
                                             }
                                          }

                                          var763 = "-Z"
                                       }

                                       var var765: Vec3
                                       run label727@{
                                          val var10019: JsonElement = var379.get("MountAnchor")
                                          if (var10019 != null) {
                                             val var68: Vec3 = AircraftArmamentSnapshot.Companion.vector(var10019, 8.0)
                                             var765 = var68
                                             if (var68 != null) {
                                                return@label727
                                             }
                                          }

                                          var765 = Vec3.ZERO
                                       }

                                       val var442: AircraftStoreAttachment.Anchors = AircraftStoreAttachment.INSTANCE.anchors(var379)
                                       val var69: Double = var442.getScale()
                                       if (!(0.001 <= var69) || !(var69 <= 64.0) || !(var442.getLaunchOffset().length() <= 8.0)) {
                                          throw IllegalArgumentException("Failed requirement.".toString())
                                       }

                                       var var672: java.lang.String = var671
                                       var var692: java.lang.String = var691
                                       var703 = var703
                                       var708 = var708
                                       var var714: ResourceLocation = var713
                                       var718 = var718
                                       var var724: ResourceLocation = var723
                                       var var728: Double = var727
                                       var732 = var732
                                       var736 = var736
                                       var var742: Double = var741
                                       var745 = var745
                                       var750 = var750
                                       var754 = var754
                                       var757 = var757
                                       var10015 = var10015
                                       var10016 = var10016
                                       var10017 = var10017
                                       var763 = var763
                                       var765 = var765
                                       var var10020: AircraftStoreAttachment.Anchors = var442
                                       val var10021: AircraftStoreAttachment.RackAdapter = AircraftStoreAttachment.INSTANCE.adapter(var379)
                                       val var10022: JsonElement = var379.get("PreferRackAdapter")
                                       val var768: Boolean = var10022 != null && var10022.getAsBoolean()
                                       val var10023: java.lang.Double
                                       if (var379.get("SelectionMassKg") != null) {
                                          val var74: java.lang.Double = AircraftArmamentSnapshot.Companion
                                             .number(var379, "SelectionMassKg", 0.0, 0.01, 50000.0)
                                          var672 = var671
                                          var692 = var691
                                          var703 = var703
                                          var708 = var708
                                          var714 = var713
                                          var718 = var718
                                          var724 = var723
                                          var728 = var727
                                          var732 = var732
                                          var736 = var736
                                          var742 = var741
                                          var745 = var745
                                          var750 = var750
                                          var754 = var754
                                          var757 = var757
                                          var10015 = var10015
                                          var10016 = var10016
                                          var10017 = var10017
                                          var763 = var763
                                          var765 = var765
                                          var10020 = var442
                                          var10023 = var74
                                       } else {
                                          var10023 = null
                                       }

                                       val var10024: JsonElement = var379.get("NativePayloadModel")
                                       val var345: Pair = TuplesKt.to(
                                          var672,
                                          AircraftStoreView(
                                             var692,
                                             var703,
                                             var708,
                                             var714,
                                             var718,
                                             var724,
                                             var728,
                                             var732,
                                             var736,
                                             var742,
                                             var745,
                                             var750,
                                             var754,
                                             var757,
                                             var10015,
                                             var10016,
                                             var10017,
                                             var763,
                                             var765,
                                             var10020,
                                             var10021,
                                             var768,
                                             var10023,
                                             var10024 != null && var10024.getAsBoolean(),
                                             AircraftArmamentRegistry.INSTANCE.oneSided(var379),
                                             AircraftStoreAttachment.INSTANCE.sideModel(var379),
                                             var404,
                                             var670,
                                             var418
                                          )
                                       )
                                       `destination$iv$ivxxx`.put(var345.getFirst(), var345.getSecond())
                                    }

                                    val var222: java.util.Map = `destination$iv$ivxxx`

                                    for (AircraftMountView mountx : definition.getMounts()) {
                                       for (java.lang.String idx : mountx.getAllowed()) {
                                          val var280: AircraftStoreView = var222.get(idx) as AircraftStoreView
                                          if (var280 != null && var280.getNativePayloadModel()) {
                                             run label707@{
                                                if (mountx.getPositions().size() == 1) {
                                                   val var281: java.util.List = mountx.getNativeWeaponIds().get(idx)
                                                   if (var281 != null && var281.size() == 1 && !mountx.getGroups().containsKey(idx)) {
                                                      var673 = true
                                                      return@label707
                                                   }
                                                }

                                                var673 = false
                                             }

                                             if (!var673) {
                                                throw IllegalArgumentException(
                                                   "NativePayloadModel needs one explicit native channel on a single dynamic-model mount".toString()
                                                )
                                             }
                                          }
                                       }
                                    }

                                    val var231: java.util.Map = this.selections(json.getAsJsonObject("Selections"), var204)
                                    val var255: JsonObject = json.getAsJsonObject("Counts")
                                    var var674: JsonObject = var255
                                    if (var255 == null) {
                                       var674 = JsonObject()
                                    }

                                    val var243: JsonObject = var674
                                    if (var674.size() > var231.size()) {
                                       throw IllegalArgumentException("Failed requirement.".toString())
                                    } else {
                                       val var266: java.util.Set = var674.entrySet()
                                       val `$this$associate$ivx`: java.lang.Iterable = var266
                                       val `destination$iv$ivxxxx`: java.util.Map = LinkedHashMap(
                                          RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var266, 10)), 16)
                                       )

                                       for (Object element$iv$iv : $this$associate$ivx) {
                                          val var372: Entry = var358 as Entry
                                          val var396: java.lang.String = var372.getKey() as java.lang.String
                                          val var421: java.util.Iterator = var204.getMounts().iterator()

                                          while (true) {
                                             if (!var421.hasNext()) {
                                                var649 = null
                                                break
                                             }

                                             val var431: Any = var421.next()
                                             if ((var431 as AircraftMountView).getId() == var396) {
                                                var649 = (AircraftHelmetSight.Sight)var431
                                                break
                                             }
                                          }

                                          val var676: AircraftMountView = var649 as AircraftMountView
                                          if (var649 as AircraftMountView == null) {
                                             throw IllegalStateException("unknown rack".toString())
                                          }

                                          val var677: AircraftStoreView = var222.get(var231.get(var396)) as AircraftStoreView
                                          if (var677 == null) {
                                             throw IllegalStateException("empty rack".toString())
                                          }

                                          val var678: AircraftPylonRacks = AircraftPylonRacks.INSTANCE
                                          val var693: Int = var204.getMaxWeaponsPerPylon()
                                          val var705: Int = var676.getMaxWeaponsPerPylon()
                                          val var720: Int = var677.getCapacity()
                                          val var406: Int = var678.maxCopies(
                                             var693,
                                             var705,
                                             var677.getMaxPerPylon(),
                                             var677.getCategory(),
                                             (var720 ?: 1).toInt(),
                                             var677.getMassKg(),
                                             var676.getMaxPylonMassKg(),
                                             var676.getInternal(),
                                             var677.getRackMassKg(),
                                             var677.getSelectionMassKg(),
                                             var677.getFixedRackCount()
                                          )
                                          val var694: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                          val var476: Pair = TuplesKt.to(var396, var694.integer(var243, var396, 1, var406))
                                          `destination$iv$ivxxxx`.put(var476.getFirst(), var476.getSecond())
                                       }

                                       val var284: JsonObject = json.getAsJsonObject("Fired")
                                       var var679: JsonObject = var284
                                       if (var284 == null) {
                                          var679 = JsonObject()
                                       }

                                       val var268: JsonObject = var679
                                       if (var679.size() > var204.getMounts().size()) {
                                          throw IllegalArgumentException("Failed requirement.".toString())
                                       } else {
                                          val var299: java.util.Set = var679.entrySet()
                                          val `$this$associate$ivxx`: java.lang.Iterable = var299
                                          val `destination$iv$ivxxxxx`: java.util.Map = LinkedHashMap(
                                             RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var299, 10)), 16)
                                          )

                                          for (Object element$iv$iv : $this$associate$ivxx) {
                                             val var397: Entry = var373 as Entry
                                             val var412: java.lang.String = var397.getKey() as java.lang.String
                                             val var422: java.lang.Iterable = var204.getMounts()
                                             var var680: Boolean
                                             if (var422 is java.util.Collection && (var422 as java.util.Collection).isEmpty()) {
                                                var680 = false
                                             } else {
                                                val var444: java.util.Iterator = var422.iterator()

                                                while (true) {
                                                   if (!var444.hasNext()) {
                                                      var680 = false
                                                      break
                                                   }

                                                   if ((var444.next() as AircraftMountView).getId() == var412) {
                                                      var680 = true
                                                      break
                                                   }
                                                }
                                             }

                                             if (!var680) {
                                                throw IllegalArgumentException("Failed requirement.".toString())
                                             }

                                             val var695: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                             val var398: Pair = TuplesKt.to(var412, var695.integer(var268, var412, 0, 20000))
                                             `destination$iv$ivxxxxx`.put(var398.getFirst(), var398.getSecond())
                                          }

                                          val var312: JsonObject = json.getAsJsonObject("Presets")
                                          var var681: JsonObject = var312
                                          if (var312 == null) {
                                             var681 = JsonObject()
                                          }

                                          if (var681.size() > 64) {
                                             throw IllegalArgumentException("Failed requirement.".toString())
                                          } else {
                                             val var325: java.util.Set = var681.entrySet()
                                             val `$this$associate$ivxxx`: java.lang.Iterable = var325
                                             val `destination$iv$ivxxxxxx`: java.util.Map = LinkedHashMap(
                                                RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var325, 10)), 16)
                                             )

                                             for (Object element$iv$iv : $this$associate$ivxxx) {
                                                val var413: Entry = var399 as Entry
                                                val var434: java.lang.String = var413.getKey() as java.lang.String
                                                val valuex: JsonElement = var413.getValue() as JsonElement
                                                if (StringsKt.isBlank(var434) || var434.length() > 32) {
                                                   throw IllegalArgumentException("Failed requirement.".toString())
                                                }

                                                val var414: Pair = TuplesKt.to(
                                                   var434, AircraftArmamentSnapshot.Companion.selections(valuex.getAsJsonObject(), var204)
                                                )
                                                `destination$iv$ivxxxxxx`.put(var414.getFirst(), var414.getSecond())
                                             }

                                             run label651@{
                                                if (json.get("Message") != null) {
                                                   val var349: java.lang.String = AircraftArmamentSnapshot.Companion.string(json, "Message", 512, true)
                                                   var682 = var349
                                                   if (var349 != null) {
                                                      return@label651
                                                   }
                                                }

                                                var682 = ""
                                             }

                                             val var339: Boolean = json.has("MessageError") && !json.get("MessageError").isJsonNull()
                                             if (!StringsKt.isBlank(var682) && !var339) {
                                                throw IllegalArgumentException("MessageError is required when Message is non-blank".toString())
                                             } else {
                                                var var360: Boolean
                                                run label637@{
                                                   var350 = var339 && this.boolean(json, "MessageError", false)
                                                   var360 = this.boolean(json, "AmmoExempt", false)
                                                   val var376: JsonElement = json.get("Paid")
                                                   if (var376 != null) {
                                                      val var382: JsonElement = if (!var376.isJsonNull()) var376 else null
                                                      if (var382 != null) {
                                                         if (!var382.isJsonObject()) {
                                                            throw IllegalArgumentException("Paid must be an object".toString())
                                                         }

                                                         val var446: JsonObject = var382.getAsJsonObject()
                                                         if (var446.size() > var204.getMounts().size()) {
                                                            throw IllegalArgumentException("Paid exceeds mount count".toString())
                                                         }

                                                         val var683: java.util.Set = var446.entrySet()
                                                         val `$this$associate$ivxxxx`: java.lang.Iterable = var683
                                                         val `destination$iv$ivxxxxxxx`: java.util.Map = LinkedHashMap(
                                                            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var683, 10)), 16)
                                                         )

                                                         for (Object element$iv$iv : $this$associate$ivxxxx) {
                                                            val var509: Entry = var493 as Entry
                                                            val keyx: java.lang.String = var509.getKey() as java.lang.String
                                                            val `$this$any$ivx`: java.lang.Iterable = var204.getMounts()
                                                            var var684: Boolean
                                                            if (`$this$any$ivx` is java.util.Collection && (`$this$any$ivx` as java.util.Collection).isEmpty()) {
                                                               var684 = false
                                                            } else {
                                                               val var539: java.util.Iterator = `$this$any$ivx`.iterator()

                                                               while (true) {
                                                                  if (!var539.hasNext()) {
                                                                     var684 = false
                                                                     break
                                                                  }

                                                                  if ((var539.next() as AircraftMountView).getId() == keyx) {
                                                                     var684 = true
                                                                     break
                                                                  }
                                                               }
                                                            }

                                                            if (!var684) {
                                                               throw IllegalArgumentException(("Unknown Paid mount: $keyx").toString())
                                                            }

                                                            val var696: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                                            val var510: Pair = TuplesKt.to(keyx, var696.integer(var446, keyx, 0, 2000000))
                                                            `destination$iv$ivxxxxxxx`.put(var510.getFirst(), var510.getSecond())
                                                         }

                                                         val var400: java.util.Map = Collections.unmodifiableMap(`destination$iv$ivxxxxxxx`)
                                                         var685 = var400
                                                         if (var400 != null) {
                                                            return@label637
                                                         }
                                                      }
                                                   }

                                                   var685 = MapsKt.emptyMap()
                                                }

                                                run label614@{
                                                   val var383: JsonElement = json.get("PresetCosts")
                                                   if (var383 != null) {
                                                      val var401: JsonElement = if (!var383.isJsonNull()) var383 else null
                                                      if (var401 != null) {
                                                         if (!var401.isJsonObject()) {
                                                            throw IllegalArgumentException("PresetCosts must be an object".toString())
                                                         }

                                                         val var455: JsonObject = var401.getAsJsonObject()
                                                         if (var455.size() > 64) {
                                                            throw IllegalArgumentException("PresetCosts exceeds preset limit".toString())
                                                         }

                                                         val var686: java.util.Set = var455.entrySet()
                                                         val `$this$associate$ivxxxx`: java.lang.Iterable = var686
                                                         val `destination$iv$ivxxxxxxx`: java.util.Map = LinkedHashMap(
                                                            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var686, 10)), 16)
                                                         )

                                                         for (Object element$iv$iv : $this$associate$ivxxxx) {
                                                            val var518: Entry = var501 as Entry
                                                            val var535: java.lang.String = var518.getKey() as java.lang.String
                                                            val var538: JsonElement = var518.getValue() as JsonElement
                                                            if (!var538.isJsonObject()) {
                                                               throw IllegalArgumentException(("PresetCosts entry '$var535' must be an object").toString())
                                                            }

                                                            val var549: JsonObject = var538.getAsJsonObject()
                                                            val var697: java.util.Set = var549.entrySet()
                                                            val var540: java.lang.Iterable = var697
                                                            val `destination$iv$ivxxxxxxxx`: java.util.Map = LinkedHashMap(
                                                               RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var697, 10)), 16)
                                                            )

                                                            for (Object element$iv$ivx : var540) {
                                                               val var596: Entry = `element$iv$ivx` as Entry
                                                               val ammoId: java.lang.String = var596.getKey() as java.lang.String
                                                               val var687: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                                               var687.resource(ammoId)
                                                               val var698: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                                                               val var597: Pair = TuplesKt.to(ammoId, var698.integer(var549, ammoId, -2000000, 2000000))
                                                               `destination$iv$ivxxxxxxxx`.put(var597.getFirst(), var597.getSecond())
                                                            }

                                                            val var519: Pair = TuplesKt.to(var535, Collections.unmodifiableMap(`destination$iv$ivxxxxxxxx`))
                                                            `destination$iv$ivxxxxxxx`.put(var519.getFirst(), var519.getSecond())
                                                         }

                                                         val var408: java.util.Map = Collections.unmodifiableMap(`destination$iv$ivxxxxxxx`)
                                                         var688 = var408
                                                         if (var408 != null) {
                                                            return@label614
                                                         }
                                                      }
                                                   }

                                                   var688 = MapsKt.emptyMap()
                                                }

                                                var var706: Long
                                                var var710: AircraftDefinitionView
                                                var var721: java.util.Map
                                                run label595@{
                                                   var689 = var177
                                                   var699 = e
                                                   var706 = raw
                                                   var710 = var204
                                                   var var384: java.util.Map = Collections.unmodifiableMap(var222)
                                                   var712 = var384
                                                   var721 = var231
                                                   var384 = Collections.unmodifiableMap(`destination$iv$ivxxxxxx`)
                                                   var725 = var384
                                                   val var386: JsonElement = json.get("Point")
                                                   if (var386 != null) {
                                                      val var87: Boolean = var386.isJsonNull()
                                                      var689 = var177
                                                      var699 = e
                                                      var706 = raw
                                                      var710 = var204
                                                      var712 = var384
                                                      var721 = var231
                                                      var725 = var384
                                                      val var402: JsonElement = if (!var87) var386 else null
                                                      if ((if (!var87) var386 else null) != null) {
                                                         val var632: Vec3 = AircraftArmamentSnapshot.Companion.vector(var402, 3.0E7)
                                                         var689 = var177
                                                         var699 = e
                                                         var706 = raw
                                                         var710 = var204
                                                         var712 = var384
                                                         var721 = var231
                                                         var725 = var384
                                                         var729 = var632
                                                         return@label595
                                                      }
                                                   }

                                                   var729 = null
                                                }

                                                var var734: Boolean
                                                var var738: java.lang.String
                                                var var747: java.lang.String
                                                run label584@{
                                                   var734 = this.boolean(json, "PodActive", false) && var657 != null
                                                   var738 = var682
                                                   val var387: java.util.Map = Collections.unmodifiableMap(`destination$iv$ivxxxxx`)
                                                   var743 = var387
                                                   if (json.get("SeekPair") != null) {
                                                      val var91: java.lang.String = AircraftArmamentSnapshot.Companion.string(json, "SeekPair", 48, true)
                                                      var738 = var682
                                                      var743 = var387
                                                      var747 = var91
                                                      if (var91 != null) {
                                                         return@label584
                                                      }
                                                   }

                                                   var747 = ""
                                                }

                                                val var752: Int = if (json.get("SeekStatus") != null)
                                                   AircraftArmamentSnapshot.Companion.integer(json, "SeekStatus", -1, 2)
                                                   else
                                                   0
                                                val var390: JsonObject = json.getAsJsonObject("Seek")
                                                val var756: AircraftSeekView = if (var390 != null) this.decodeSeek(var390) else null
                                                val var391: java.util.Map = Collections.unmodifiableMap(`destination$iv$ivxxxx`)
                                                return AircraftArmamentSnapshot.DecodeResult.Ok(
                                                   AircraftArmamentSnapshot(
                                                      var689,
                                                      var699,
                                                      var706,
                                                      var710,
                                                      var712,
                                                      var721,
                                                      var725,
                                                      var729,
                                                      var734,
                                                      var738,
                                                      var743,
                                                      var747,
                                                      var752,
                                                      var756,
                                                      var391,
                                                      AircraftDesignationMark.Companion.decode(json),
                                                      var350,
                                                      var360,
                                                      var685,
                                                      var688,
                                                      var649
                                                   )
                                                )
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         } catch (var176: RuntimeException) {
            var var10000: java.lang.String
            run label579@{
               val revision: java.lang.String = var176.getMessage()
               if (revision != null) {
                  val var6: java.lang.String = if (!StringsKt.isBlank(revision)) revision else null
                  var10000 = var6
                  if (var6 != null) {
                     return@label579
                  }
               }

               var10000 = var176.getClass().getSimpleName()
            }

            return AircraftArmamentSnapshot.DecodeResult.Invalid(var10000)
         }
      }

      private fun stations(mount: JsonObject, shared: Map<String, JsonObject> = MapsKt.emptyMap(), sharedPylons: Map<String, JsonObject> = MapsKt.emptyMap()): List<
            List<Station>
         > {
         AircraftStoreAttachment.INSTANCE.validateMount(mount, shared, sharedPylons)
         val `$this$map$iv`: java.lang.Iterable = AircraftStoreAttachment.INSTANCE.stations(mount)
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(Collections.unmodifiableList(`item$iv$iv` as java.util.List))
         }

         return `destination$iv$iv` as MutableList<MutableList<AircraftStoreAttachment.Station>>
      }

      private fun optionalInteger(json: JsonObject, key: String, default: Int): Int {
         return if (json.has(key)) this.integer(json, key, 1, 12) else var3
      }

      public fun decodeSeek(json: JsonObject): AircraftSeekView {
         var var10000: JsonElement = json.get("Revision")
         if (var10000 == null) {
            throw IllegalStateException("seek revision".toString())
         } else if (!var10000.isJsonPrimitive() || !var10000.getAsJsonPrimitive().isNumber()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            val status: Long = var10000.getAsBigDecimal().longValueExact()
            if (status < 0L) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               val target: java.lang.String = string$default(this, json, "Status", 32, false, 8, null)
               if (!SetsKt.setOf(new java.lang.String[]{"NO_TARGET", "ACQUIRING", "READY", "UNAVAILABLE"}).contains(target)) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               } else {
                  run label163@{
                     var10000 = json.get("TargetUUID")
                     var41 = if (var10000 != null && (if (!var10000.isJsonNull()) var10000 else null) != null)
                        UUID.fromString(string$default(AircraftArmamentSnapshot.Companion, json, "TargetUUID", 36, false, 8, null))
                        else
                        null
                     var10000 = json.get("TargetPosition")
                     if (var10000 != null) {
                        var10000 = if (!var10000.isJsonNull()) var10000 else null
                        if (var10000 != null) {
                           var44 = AircraftArmamentSnapshot.Companion.vector(var10000, 3.0E7)
                           return@label163
                        }
                     }

                     var44 = null
                  }

                  val var22: Boolean = this.boolean(json, "Ready", false)
                  val var24: Double = this.number(json, "Progress", 0.0, 0.0, 1.0)
                  val var29: java.lang.String = this.string(json, "WeaponId", 128, true)
                  var10000 = json.get("TargetType")
                  val var31: Boolean = (if (var10000 != null) var10000.getAsString() else null) == "BLOCK"
                  if (var44 != null && var41 == null && !var31) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  } else if (var41 != null && var44 == null) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  } else if ((var41 != null || var31) && StringsKt.isBlank(var29)) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  } else if (target == "READY" != var22) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  } else if (var22 && (var44 == null || !(target == "READY") || var24 != 1.0)) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  } else {
                     val category: java.lang.String = decodeSeek$optionalString(json, "Category")
                     val mode: java.lang.String = decodeSeek$optionalString(json, "GuidanceMode")
                     val slot: java.lang.String = decodeSeek$optionalString(json, "Slot")
                     if (category.length() != 0 && !AircraftArmamentSnapshot.access$getCategories$cp().contains(category)) {
                        throw IllegalArgumentException("Failed requirement.".toString())
                     } else if (!SetsKt.setOf(new java.lang.String[]{"", "INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "ANTI_RADIATION", "GROUND_INFRARED"})
                        .contains(mode)) {
                        throw IllegalArgumentException("Failed requirement.".toString())
                     } else if (!SetsKt.setOf(new java.lang.String[]{"", "PRIMARY", "SECONDARY"}).contains(slot)) {
                        throw IllegalArgumentException("Failed requirement.".toString())
                     } else {
                        return AircraftSeekView(
                           status,
                           var29,
                           var41,
                           var44,
                           var24,
                           var22,
                           target,
                           category,
                           mode,
                           this.number(json, "ConeDegrees", 0.0, 0.0, 120.0),
                           this.number(json, "Range", 0.0, 0.0, 5000.0),
                           if (json.has("LockTicks")) this.integer(json, "LockTicks", 0, 200) else 0,
                           slot,
                           this.decodeReach(json),
                           this.number(json, "FovDegrees", 0.0, 0.0, 90.0)
                        )
                     }
                  }
               }
            }
         }
      }

      private fun decodeReach(json: JsonObject): List<Reach> {
         var var10000: JsonElement = json.get("Reach")
         if (var10000 != null) {
            var10000 = if (!var10000.isJsonNull()) var10000 else null
            if (var10000 != null) {
               if (!var10000.isJsonArray() || var10000.getAsJsonArray().size() > 4) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var18: JsonArray = var10000.getAsJsonArray()
               val `$this$map$iv`: java.lang.Iterable = var18 as java.lang.Iterable
               val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var18 as java.lang.Iterable, 10))

               for (Object item$iv$iv : $this$map$iv) {
                  val it: JsonElement = `item$iv$iv` as JsonElement
                  if (!(`item$iv$iv` as JsonElement).isJsonObject()) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  }

                  val o: JsonObject = it.getAsJsonObject()
                  val var10002: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
                  `destination$iv$iv`.add(
                     AircraftTargetReach.Reach(
                        var10002.number(o, "Cone", 0.0, 0.0, 120.0), AircraftArmamentSnapshot.Companion.number(o, "Range", 0.0, 0.0, 5000.0)
                     )
                  )
               }

               return `destination$iv$iv` as MutableList<AircraftTargetReach.Reach>
            }
         }

         return CollectionsKt.emptyList()
      }

      private fun nativeWeaponIds(mount: JsonObject, allowed: List<String>): Map<String, List<String>> {
         val result: LinkedHashMap = LinkedHashMap()
         var var10000: JsonElement = mount.get("WeaponId")
         if (var10000 != null) {
            run label134@{
               if (var10000.isJsonPrimitive() && var10000.getAsJsonPrimitive().isString()) {
                  val fallback: Int = var10000.getAsString().length()
                  if (1 <= fallback && fallback < 129) {
                     var46 = true
                     return@label134
                  }
               }

               var46 = false
            }

            if (!var46) {
               throw IllegalArgumentException("Failed requirement.".toString())
            }

            val var30: java.util.List = Collections.singletonList(var10000.getAsString())

            val `$this$forEach$iv`: java.lang.Iterable
            for (Object element$iv : $this$forEach$iv) {
               result.put(`element$iv` as java.lang.String, var30)
            }
         }

         var10000 = mount.get("NativeWeaponIds")
         if (var10000 != null) {
            if (!var10000.isJsonObject() || var10000.getAsJsonObject().size() > 256) {
               throw IllegalArgumentException("Failed requirement.".toString())
            }

            for (Entry var31 : var10000.getAsJsonObject().entrySet()) {
               val var35: java.lang.String = var31.getKey() as java.lang.String
               val var36: JsonElement = var31.getValue() as JsonElement
               if (!allowed.contains(var35)) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var49: java.util.List
               if (var36.isJsonArray()) {
                  val var48: JsonArray = var36.getAsJsonArray()
                  var49 = CollectionsKt.toList(var48 as java.lang.Iterable)
               } else {
                  var49 = CollectionsKt.listOf(var36)
               }

               val var37: Int = var49.size()
               if (1 > var37 || var37 >= 33) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var38: java.util.Map = result
               val var41: java.lang.Iterable = var49
               val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var49, 10))

               for (Object item$iv$iv : $this$map$iv) {
                  var it: JsonElement
                  run label107@{
                     it = `item$iv$iv` as JsonElement
                     if ((`item$iv$iv` as JsonElement).isJsonPrimitive() && (`item$iv$iv` as JsonElement).getAsJsonPrimitive().isString()) {
                        val `$this$none$iv`: Int = it.getAsString().length()
                        if (1 <= `$this$none$iv` && `$this$none$iv` < 129) {
                           val var50: java.lang.String = it.getAsString()
                           val var44: java.lang.CharSequence = var50
                           var var24: Int = 0

                           while (true) {
                              if (var24 >= var44.length()) {
                                 var51 = true
                                 break
                              }

                              if (Character.isISOControl(var44.charAt(var24))) {
                                 var51 = false
                                 break
                              }

                              var24++
                           }

                           if (var51) {
                              var52 = true
                              return@label107
                           }
                        }
                     }

                     var52 = false
                  }

                  if (!var52) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  }

                  `destination$iv$iv`.add(it.getAsString())
               }

               var38.put(var35, Collections.unmodifiableList(`destination$iv$iv` as java.util.List))
            }
         }

         val var53: java.util.Map = Collections.unmodifiableMap(result)
         return var53
      }

      public fun selections(raw: JsonObject?, definition: AircraftDefinitionView): Map<String, String> {
         val result: LinkedHashMap = LinkedHashMap()
         if (raw == null) {
            val var21: java.util.Map = Collections.unmodifiableMap(result)
            return var21
         } else if (raw.size() > definition.getMounts().size()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            for (Entry var5 : raw.entrySet()) {
               val pairId: java.lang.String = var5.getKey() as java.lang.String
               val value: JsonElement = var5.getValue() as JsonElement
               val var12: java.util.Iterator = definition.getMounts().iterator()

               var var10000: Any
               while (true) {
                  if (!var12.hasNext()) {
                     var10000 = null
                     break
                  }

                  val `element$iv`: Any = var12.next()
                  if ((`element$iv` as AircraftMountView).getId() == pairId) {
                     var10000 = `element$iv`
                     break
                  }
               }

               var10000 = var10000 as AircraftMountView
               if (var10000 as AircraftMountView == null) {
                  throw IllegalStateException("unknown hardpoint".toString())
               }

               if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val id: java.lang.String = value.getAsString()
               if (!((AircraftMountView)var10000).getAllowed().contains(id)) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               result.put(pairId, id)
            }

            val var20: java.util.Map = Collections.unmodifiableMap(result)
            return var20
         }
      }

      public fun vector(value: JsonElement?, limit: Double): Vec3 {
         if (value != null) {
            val var10000: JsonArray = value.getAsJsonArray()
            if (var10000 != null) {
               if (var10000.size() != 3) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               var var10001: JsonElement = var10000.get(0)
               val x: Double = this.finiteNumber(var10001, -limit, limit)
               var10001 = var10000.get(1)
               val y: Double = this.finiteNumber(var10001, -limit, limit)
               var10001 = var10000.get(2)
               return Vec3(x, y, this.finiteNumber(var10001, -limit, limit))
            }
         }

         throw IllegalStateException("vector".toString())
      }

      private fun groups(json: JsonObject, key: String): Map<String, List<String>> {
         val var10000: JsonObject = json.getAsJsonObject(key)
         if (var10000 == null) {
            return MapsKt.emptyMap()
         } else if (var10000.size() > 256) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            var count: Int = 0
            val var22: java.util.Set = var10000.entrySet()
            val `$this$associate$iv`: java.lang.Iterable = var22
            val `destination$iv$iv`: java.util.Map = LinkedHashMap(
               RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var22, 10)), 16)
            )

            for (Object element$iv$iv : $this$associate$iv) {
               val var15: Entry = `element$iv$iv` as Entry
               val id: java.lang.String = var15.getKey() as java.lang.String
               val value: JsonElement = var15.getValue() as JsonElement
               val var23: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
               var23.resource(id)
               val var24: AircraftArmamentSnapshot.Companion = AircraftArmamentSnapshot.Companion
               val var10001: JsonArray = value.getAsJsonArray()
               val names: java.util.List = var24.strings(var10001, 128)
               count += names.size()
               if (count > 1024) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var21: Pair = TuplesKt.to(id, names)
               `destination$iv$iv`.put(var21.getFirst(), var21.getSecond())
            }

            val var25: java.util.Map = Collections.unmodifiableMap(`destination$iv$iv`)
            return var25
         }
      }

      private fun strings(json: JsonObject, key: String, cap: Int): List<String> {
         return this.strings(this.array(json, key, cap), cap)
      }

      private fun strings(array: JsonArray, cap: Int): List<String> {
         if (array.size() > cap) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            val `$this$map$iv`: java.lang.Iterable = array as java.lang.Iterable
            val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(array as java.lang.Iterable, 10))

            for (Object item$iv$iv : $this$map$iv) {
               val it: JsonElement = `item$iv$iv` as JsonElement
               if (!(`item$iv$iv` as JsonElement).isJsonPrimitive() || !(`item$iv$iv` as JsonElement).getAsJsonPrimitive().isString()) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               val var14: java.lang.String = it.getAsString()
               if (StringsKt.isBlank(var14) || var14.length() > 128) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               `destination$iv$iv`.add(var14)
            }

            val result: java.util.List = `destination$iv$iv` as java.util.List
            if (CollectionsKt.distinct(`destination$iv$iv` as java.util.List).size() != (`destination$iv$iv` as java.util.List).size()) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               val var10000: java.util.List = Collections.unmodifiableList(result)
               return var10000
            }
         }
      }

      private fun array(json: JsonObject, key: String, cap: Int): JsonArray {
         var var10000: JsonArray = json.getAsJsonArray(key)
         if (var10000 == null) {
            var10000 = JsonArray()
         }

         if (var10000.size() > cap) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            return var10000
         }
      }

      private fun resource(text: String): ResourceLocation {
         var var10000: ResourceLocation = ResourceLocation.tryParse(text)
         if (var10000 != null) {
            var10000 = if (text.length() <= 256) var10000 else null
            if (var10000 != null) {
               return var10000
            }
         }

         throw IllegalStateException("resource ID".toString())
      }

      private fun optionalResource(json: JsonObject, key: String): ResourceLocation? {
         val var10000: JsonElement = json.get(key)
         return if (var10000 != null && (if (!var10000.isJsonNull()) var10000 else null) != null)
            AircraftArmamentSnapshot.Companion.resource(string$default(AircraftArmamentSnapshot.Companion, json, key, 256, false, 8, null))
            else
            null
      }

      private fun string(json: JsonObject, key: String, cap: Int, empty: Boolean = false): String {
         val var10000: JsonElement = json.get(key)
         if (var10000 == null) {
            throw IllegalStateException(key.toString())
         } else if (!var10000.isJsonPrimitive() || !var10000.getAsJsonPrimitive().isString()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            var var6: java.lang.String
            run label36@{
               run label35@{
                  var6 = var10000.getAsString()
                  if (var6.length() <= cap) {
                     if (empty) {
                        return@label35
                     }

                     if (!StringsKt.isBlank(var6)) {
                        return@label35
                     }
                  }

                  var11 = false
                  return@label36
               }

               var11 = true
            }

            if (!var11) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               return var6
            }
         }
      }

      private fun boolean(json: JsonObject, key: String, fallback: Boolean): Boolean {
         val var10000: JsonElement = json.get(key)
         if (var10000 == null) {
            return fallback
         } else if (!var10000.isJsonPrimitive() || !var10000.getAsJsonPrimitive().isBoolean()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            return var10000.getAsBoolean()
         }
      }

      private fun integer(json: JsonObject, key: String, min: Int, max: Int): Int {
         val var10001: JsonElement = json.get(key)
         if (var10001 == null) {
            throw IllegalStateException(key.toString())
         } else {
            val number: Double = this.finiteNumber(var10001, min.toDouble(), max.toDouble())
            if (number != Math.floor(number)) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               return number.toInt()
            }
         }
      }

      private fun number(json: JsonObject, key: String, fallback: Double, min: Double, max: Double): Double {
         val var10000: JsonElement = json.get(key)
         return if (var10000 != null) AircraftArmamentSnapshot.Companion.finiteNumber(var10000, min, max) else fallback
      }

      private fun finiteNumber(value: JsonElement, min: Double, max: Double): Double {
         if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            val var6: Double = value.getAsDouble()
            if (java.lang.Double.isInfinite(var6) || java.lang.Double.isNaN(var6) || !(min <= var6) || !(var6 <= max)) {
               throw IllegalArgumentException("Failed requirement.".toString())
            } else {
               return var6
            }
         }
      }

      @JvmStatic
      fun `decodeSeek$optionalString`(`$json`: JsonObject, key: java.lang.String): java.lang.String {
         return if (`$json`.has(key)) AircraftArmamentSnapshot.Companion.string(`$json`, key, 32, true) else ""
      }
   }

   public sealed class DecodeResult protected constructor() {
      public data class Invalid(reason: String) : AircraftArmamentSnapshot.DecodeResult() {
         public final val reason: String

         init {
            this.reason = reason
         }

         public operator fun component1(): String {
            return this.reason
         }

         public fun copy(reason: String = this.reason): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot.DecodeResult.Invalid {
            return AircraftArmamentSnapshot.DecodeResult.Invalid(reason)
         }

         public override fun toString(): String {
            return "Invalid(reason=${this.reason})"
         }

         public override fun hashCode(): Int {
            return this.reason.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftArmamentSnapshot.DecodeResult.Invalid) {
               return false
            } else {
               return this.reason == (other as AircraftArmamentSnapshot.DecodeResult.Invalid).reason
            }
         }
      }

      public data class Ok(snapshot: AircraftArmamentSnapshot) : AircraftArmamentSnapshot.DecodeResult() {
         public final val snapshot: AircraftArmamentSnapshot

         init {
            this.snapshot = snapshot
         }

         public operator fun component1(): AircraftArmamentSnapshot {
            return this.snapshot
         }

         public fun copy(snapshot: AircraftArmamentSnapshot = this.snapshot): com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot.DecodeResult.Ok {
            return AircraftArmamentSnapshot.DecodeResult.Ok(snapshot)
         }

         public override fun toString(): String {
            return "Ok(snapshot=${this.snapshot})"
         }

         public override fun hashCode(): Int {
            return this.snapshot.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is AircraftArmamentSnapshot.DecodeResult.Ok) {
               return false
            } else {
               return this.snapshot == (other as AircraftArmamentSnapshot.DecodeResult.Ok).snapshot
            }
         }
      }
   }
}
