package com.atsuishio.superbwarfare.client.overlay.reticle

import com.atsuishio.superbwarfare.api.vehicle.VehicleDataChecks
import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import java.io.BufferedReader
import java.io.Closeable
import java.io.Reader
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.SortedMap
import java.util.Map.Entry
import kotlin.jvm.functions.Function0
import kotlin.jvm.functions.Function1
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus
import org.apache.logging.log4j.Logger

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object VehicleReticles {
   public const val ROOT: String = "vehicle_reticles"
   public const val FAMILY_DIR: String = "vehicle_reticles/families"
   public const val ASSIGNMENTS: String = "vehicle_reticles/assignments.json"
   public final val MANAGED_NAMESPACES: Set<String> = SetsKt.setOf(new java.lang.String[]{"superbwarfare", "berts_vehicle_pack"})
   public final val FLIGHT_HUD_TYPES: Set<VehicleType> = SetsKt.setOf(new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER})
   private final var loaded: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded?
   private final val logger: ResourceOnceLogger = ResourceOnceLogger()

   @SubscribeEvent
   public fun register(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((VehicleReticles::register$lambda$1) as PreparableReloadListener)
   }

   @SubscribeEvent
   public fun setup(event: FMLClientSetupEvent) {
      this.registerCoverageCheck(
         (
            Function0<VehicleReticles.Loaded>(this) {
               {
                  super(
                     0,
                     receiver,
                     VehicleReticles::class.java,
                     "current",
                     "current()Lcom/atsuishio/superbwarfare/client/overlay/reticle/VehicleReticles$Loaded;",
                     0
                  )
               }

               public final VehicleReticles.Loaded invoke() {
                  return (this.receiver as VehicleReticles).current()
               }
            }
         ) as () -> VehicleReticles.Loaded,
         (Function1<java.lang.String, java.lang.Boolean>(this) {
            {
               super(1, receiver, VehicleReticles::class.java, "isRegisteredEntity", "isRegisteredEntity(Ljava/lang/String;)Z", 0)
            }

            public final java.lang.Boolean invoke(java.lang.String p0) {
               return VehicleReticles.access$isRegisteredEntity(this.receiver as VehicleReticles, p0)
            }
         }) as (java.lang.String?) -> java.lang.Boolean
      )
   }

   public fun registerCoverageCheck(state: () -> com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded, registered: (String) -> Boolean) {
      VehicleDataChecks.register(VehicleReticles::registerCoverageCheck$lambda$2)
   }

   private fun isRegisteredEntity(id: String): Boolean {
      return BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation(id))
   }

   public fun load(manager: ResourceManager, registered: (String) -> Boolean): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded {
      val var10000: java.util.Map = manager.listResources("vehicle_reticles", VehicleReticles::load$lambda$3)
      val all: SortedMap = MapsKt.toSortedMap(var10000)

      for (ResourceLocation location : all.keySet()) {
         val var22: java.lang.String = assignments.getPath()
         if (!StringsKt.startsWith$default(var22, "vehicle_reticles/families/", false, 2, null)
            && !(assignments.getPath() == "vehicle_reticles/assignments.json")) {
            throw IllegalStateException(
               "Unknown vehicle reticle file $assignments: families go in <namespace>:vehicle_reticles/families/<id>.json, assignments in <namespace>:vehicle_reticles/assignments.json"
            )
         }
      }

      val var14: LinkedHashMap = LinkedHashMap()

      for (Entry var6 : all.entrySet()) {
         val locationx: ResourceLocation = var6.getKey() as ResourceLocation
         val locationxx: Resource = var6.getValue() as Resource
         val var23: java.lang.String = locationx.getPath()
         if (StringsKt.startsWith$default(var23, "vehicle_reticles/families/", false, 2, null)) {
            val resource: VehicleReticleFamily = this.parse(locationx, VehicleReticles::load$lambda$4)
            val var24: java.lang.String = locationx.getPath()
            if (!(resource.getId() == StringsKt.removeSuffix(StringsKt.substringAfterLast$default(var24, '/', null, 2, null), ".json"))) {
               throw IllegalStateException("Vehicle reticle family $locationx declares '${resource.getId()}'")
            }

            if (var14.put(resource.getId(), resource) != null) {
               throw IllegalStateException("Vehicle reticle family '${resource.getId()}' is defined twice (again in $locationx)")
            }
         }
      }

      if (var14.isEmpty()) {
         throw IllegalStateException("No vehicle reticle families under vehicle_reticles/families")
      } else {
         val var16: HashMap = HashMap()

         for (Entry var18 : all.entrySet()) {
            val locationx: ResourceLocation = var18.getKey() as ResourceLocation
            val var20: Resource = var18.getValue() as Resource
            if (locationx.getPath() == "vehicle_reticles/assignments.json") {
               for (VehicleReticleAssignment entry : (java.util.List)this.parse(locationx, VehicleReticles::load$lambda$6)) {
                  if (!(StringsKt.substringBefore$default(entry.getVehicleId(), ':', null, 2, null) == locationx.getNamespace())) {
                     throw IllegalStateException("$locationx assigns ${entry.getVehicleId()}: each mod lists only its own vehicles")
                  }

                  if (!registered.invoke(entry.getVehicleId()) as java.lang.Boolean) {
                     throw IllegalStateException("$locationx assigns ${entry.getVehicleId()}, which is not a registered entity type")
                  }

                  var16.put(entry.getVehicleId(), entry)
               }
            }
         }

         return VehicleReticles.Loaded(var14, var16)
      }
   }

   private fun <T> parse(location: ResourceLocation, read: () -> T): T {
      try {
         return (T)read.invoke()
      } catch (var5: VehicleReticleFormatException) {
         throw IllegalStateException("Vehicle reticle file $location is invalid: ${var5.getMessage()}", var5)
      }
   }

   public fun current(): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded {
      if (loaded == null) {
         throw IllegalStateException("Vehicle reticles were asked for before the client resources finished loading")
      } else {
         return loaded
      }
   }

   public fun choose(state: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded, vehicleId: ResourceLocation, seat: Int, weapon: String?): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Choice {
      if (!MANAGED_NAMESPACES.contains(vehicleId.getNamespace())) {
         return VehicleReticles.Choice.Authored.INSTANCE
      } else {
         var var10002: java.lang.String = weapon
         if (weapon == null) {
            var10002 = "<none named>"
         }

         val station: java.lang.String = "$vehicleId seat $seat weapon $var10002"
         label15@
         if (weapon == null) {
            return VehicleReticles.Choice.Unassigned(station)
         } else {
            val var10001: java.lang.String = vehicleId.toString()
            val var10000: ReticleSight = state.resolve(var10001, seat, weapon)
            return if (var10000 == null)
               VehicleReticles.Choice.Unassigned(station)
               else
               VehicleReticles.Choice.Family(MapsKt.getValue(state.getFamilies(), var10000.getFamily()) as VehicleReticleFamily, var10000)
         }
      }
   }

   public fun choose(vehicleId: ResourceLocation, seat: Int, weapon: String?): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Choice {
      return this.choose(this.current(), vehicleId, seat, weapon)
   }

   public fun coverageProblems(
      state: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded,
      vehicles: Collection<com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.ArmedVehicle>,
      registered: (String) -> Boolean
   ): List<String> {
      val problems: ArrayList = ArrayList()
      var `$this$associateBy$iv`: java.lang.Iterable = vehicles
      val `$this$associateByTo$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (MANAGED_NAMESPACES.contains(StringsKt.substringBefore$default((`element$iv$iv` as VehicleReticles.ArmedVehicle).getId(), ':', null, 2, null))
            && registered.invoke((`element$iv$iv` as VehicleReticles.ArmedVehicle).getId()) as java.lang.Boolean
            && !FLIGHT_HUD_TYPES.contains((`element$iv$iv` as VehicleReticles.ArmedVehicle).getType())) {
            `$this$associateByTo$iv$iv`.add(`element$iv$iv`)
         }
      }

      `$this$associateBy$iv` = `$this$associateByTo$iv$iv` as java.util.List
      val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`$this$associateByTo$iv$iv` as java.util.List, 10)), 16)
      )

      for (Object element$iv$ivx : $this$filter$iv) {
         `destination$iv$ivx`.put((`element$iv$ivx` as VehicleReticles.ArmedVehicle).getId(), `element$iv$ivx`)
      }

      val inScope: java.util.Map = `destination$iv$ivx`

      for (VehicleReticles.ArmedVehicle vehicle : CollectionsKt.sortedWith(
         destination$iv$ivx.values(), new VehicleReticles$coverageProblems$$inlined$sortedBy$1()
      )) {
         val var26: java.util.Iterator = var22.getSeats().iterator()
         var var29: Int = 0

         while (var26.hasNext()) {
            val var32: Int = var29++

            val var35: java.util.List
            for (java.lang.String weapon : var35) {
               if (state.resolve(var22.getId(), var32, var42) == null) {
                  problems.add("${var22.getId()} (${var22.getType()}) seat $var32 weapon '$var42' has no reticle family")
               }
            }
         }
      }

      for (VehicleReticleAssignment assignment : CollectionsKt.sortedWith(
         state.getAssignments().values(), new VehicleReticles$coverageProblems$$inlined$sortedBy$2()
      )) {
         val var28: VehicleReticles.ArmedVehicle = inScope.get(var24.getVehicleId()) as VehicleReticles.ArmedVehicle
         if (var28 == null) {
            problems.add("${var24.getVehicleId()} has a reticle assignment but no loaded vehicle data of a type that aims through the vehicle sight")
         } else {
            for (VehicleReticleSeat seat : assignment.getSeats().values()) {
               val var36: java.util.List = CollectionsKt.getOrNull(var28.getSeats(), var33.getSeat()) as java.util.List
               if (var36 == null || var36.isEmpty()) {
                  problems.add("${var24.getVehicleId()} assigns seat ${var33.getSeat()}, which has no weapon")
               } else {
                  for (java.lang.String name : SetsKt.minus(seat.getWeapons().keySet(), CollectionsKt.toSet(weapons))) {
                     problems.add("${var24.getVehicleId()} seat ${var33.getSeat()} assigns weapon '$var43', which that seat does not have")
                  }
               }
            }
         }
      }

      return problems
   }

   private fun checkCoverage(
      state: com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded,
      vehicles: Collection<com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.ArmedVehicle>,
      registered: (String) -> Boolean
   ) {
      val problems: java.util.List = this.coverageProblems(state, vehicles, registered)
      if (!problems.isEmpty()) {
         throw IllegalStateException(
            "Vehicle reticles do not cover the vehicle data (${problems.size()} problem(s)); every armed seat needs a family in <namespace>:vehicle_reticles/assignments.json:\n  ${CollectionsKt.joinToString$default(
               CollectionsKt.take(problems, 40), "\n  ", null, null, 0, null, null, 62, null
            )}${if (problems.size() > 40) "\n  ... and ${problems.size() - 40} more" else ""}"
         )
      }
   }

   public fun armedVehicles(map: Map<String, *>): List<com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.ArmedVehicle> {
      val `destination$iv$iv`: java.util.Collection = ArrayList(map.size())

      for (Entry item$iv$iv : map.entrySet()) {
         val id: java.lang.String = `item$iv$iv`.getKey() as java.lang.String
         val data: Any = `item$iv$iv`.getValue()
         val var10000: DefaultVehicleData = data as? DefaultVehicleData
         if ((data as? DefaultVehicleData) == null) {
            var var31: java.lang.String
            run label26@{
               var30 = new IllegalStateException
               if (data != null) {
                  val var10003: Class = data.getClass()
                  if (var10003 != null) {
                     var31 = var10003.getName()
                     return@label26
                  }
               }

               var31 = null
            }

            var30./* $VF: Unable to resugar constructor */<init>("Vehicle data entry $id is $var31, not DefaultVehicleData")
            throw var30
         }

         val `$this$map$iv`: java.lang.Iterable = var10000.seats()
         val var15: VehicleType = var10000.getType()
         val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (Object item$iv$ivx : $this$map$iv) {
            `destination$iv$ivx`.add(CollectionsKt.toList((`item$iv$ivx` as SeatInfo).weapons()))
         }

         `destination$iv$iv`.add(VehicleReticles.ArmedVehicle(id, var15, `destination$iv$ivx` as MutableList<MutableList<java.lang.String>>))
      }

      return `destination$iv$iv` as MutableList<VehicleReticles.ArmedVehicle>
   }

   private fun loadedVehicleData(): List<com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.ArmedVehicle>? {
      val var10000: DataLoader.GeneralData = DataLoader.INSTANCE.getLOADED_DATA().get("sbw/vehicles")
      if (var10000 == null) {
         throw IllegalStateException("The vehicle data loader sbw/vehicles is not registered")
      } else {
         val map: HashMap = var10000.getDataMap()
         return if (map.isEmpty()) null else this.armedVehicles(map)
      }
   }

   public fun reportUnassigned(station: String) {
      logger.log("unassigned:$station", VehicleReticles::reportUnassigned$lambda$13)
   }

   public fun reportMissingRange(detail: String) {
      logger.log("fcs-range:$detail", VehicleReticles::reportMissingRange$lambda$14)
   }

   @JvmStatic
   fun `register$lambda$1`(manager: ResourceManager) {
      val var10000: VehicleReticles = INSTANCE
      val state: VehicleReticles.Loaded = var10000.load(manager, (Function1<java.lang.String, java.lang.Boolean>(INSTANCE) {
         {
            super(1, receiver, VehicleReticles::class.java, "isRegisteredEntity", "isRegisteredEntity(Ljava/lang/String;)Z", 0)
         }

         public final java.lang.Boolean invoke(java.lang.String p0) {
            return VehicleReticles.access$isRegisteredEntity(this.receiver as VehicleReticles, p0)
         }
      }) as (java.lang.String?) -> java.lang.Boolean)
      loaded = state
      val var4: java.util.List = INSTANCE.loadedVehicleData()
      if (var4 != null) {
         INSTANCE.checkCoverage(state, var4, (Function1<java.lang.String, java.lang.Boolean>(INSTANCE) {
            {
               super(1, receiver, VehicleReticles::class.java, "isRegisteredEntity", "isRegisteredEntity(Ljava/lang/String;)Z", 0)
            }

            public final java.lang.Boolean invoke(java.lang.String p0) {
               return VehicleReticles.access$isRegisteredEntity(this.receiver as VehicleReticles, p0)
            }
         }) as (java.lang.String?) -> java.lang.Boolean)
      }
   }

   @JvmStatic
   fun `registerCoverageCheck$lambda$2`(`$state`: Function0, `$registered`: Function1, map: java.util.Map) {
      INSTANCE.checkCoverage(`$state`.invoke() as VehicleReticles.Loaded, INSTANCE.armedVehicles(map), `$registered`)
   }

   @JvmStatic
   fun `load$lambda$3`(it: ResourceLocation): Boolean {
      val var10000: java.lang.String = it.getPath()
      return StringsKt.endsWith$default(var10000, ".json", false, 2, null)
   }

   @JvmStatic
   fun `load$lambda$4`(`$resource`: Resource): VehicleReticleFamily {
      run label19@{
         val var1: Closeable = `$resource`.openAsReader()
         val var2: VehicleReticleSpec = VehicleReticleSpec.INSTANCE
         var var3: java.lang.Throwable = null

         try {
            try {
               val var10: VehicleReticleFamily = var2.parseFamily(var1 as Reader)
            } catch (var6: java.lang.Throwable) {
               var3 = var6
               throw var6
            }
         } catch (var7: java.lang.Throwable) {
            CloseableKt.closeFinally(var1, var3)
         }

         CloseableKt.closeFinally(var1, null)
      }
   }

   @JvmStatic
   fun `load$lambda$6`(`$resource`: Resource, `$families`: LinkedHashMap): java.util.List {
      run label19@{
         val var2: Closeable = `$resource`.openAsReader()
         var var3: java.lang.Throwable = null

         try {
            try {
               val it: BufferedReader = var2 as BufferedReader
               val var10000: VehicleReticleSpec = VehicleReticleSpec.INSTANCE
               val var10001: Reader = it
               val var10002: java.util.Set = `$families`.keySet()
               val var10: java.util.List = var10000.parseAssignments(var10001, var10002)
            } catch (var6: java.lang.Throwable) {
               var3 = var6
               throw var6
            }
         } catch (var7: java.lang.Throwable) {
            CloseableKt.closeFinally(var2, var3)
         }

         CloseableKt.closeFinally(var2, null)
      }
   }

   @JvmStatic
   fun `reportUnassigned$lambda$13`(`$station`: java.lang.String, it: Logger) {
      it.error("[SBW] {} has no reticle family in {}; its sight shows the NO RETICLE marker", `$station`, "vehicle_reticles/assignments.json")
   }

   @JvmStatic
   fun `reportMissingRange$lambda$14`(`$detail`: java.lang.String, it: Logger) {
      it.error("[SBW] Laser rangefinder SOLUTION without a usable range ({}); the sight shows ????", `$detail`)
   }

   public data class ArmedVehicle(id: String, type: VehicleType, seats: List<List<String>>) {
      public final val id: String
      public final val type: VehicleType
      public final val seats: List<List<String>>

      init {
         this.id = id
         this.type = type
         this.seats = seats
      }

      public operator fun component1(): String {
         return this.id
      }

      public operator fun component2(): VehicleType {
         return this.type
      }

      public operator fun component3(): List<List<String>> {
         return this.seats
      }

      public fun copy(id: String = this.id, type: VehicleType = this.type, seats: List<List<String>> = this.seats): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.ArmedVehicle {
         return VehicleReticles.ArmedVehicle(id, type, seats)
      }

      public override fun toString(): String {
         return "ArmedVehicle(id=${this.id}, type=${this.type}, seats=${this.seats})"
      }

      public override fun hashCode(): Int {
         return (this.id.hashCode() * 31 + this.type.hashCode()) * 31 + this.seats.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleReticles.ArmedVehicle) {
            return false
         } else {
            val var2: VehicleReticles.ArmedVehicle = other as VehicleReticles.ArmedVehicle
            if (!(this.id == (other as VehicleReticles.ArmedVehicle).id)) {
               return false
            } else if (this.type != var2.type) {
               return false
            } else {
               return this.seats == var2.seats
            }
         }
      }
   }

   public sealed interface Choice {
      public object Authored : VehicleReticles.Choice

      public data class Family(family: VehicleReticleFamily, sight: ReticleSight) : VehicleReticles.Choice {
         public final val family: VehicleReticleFamily
         public final val sight: ReticleSight

         init {
            this.family = family
            this.sight = sight
         }

         public operator fun component1(): VehicleReticleFamily {
            return this.family
         }

         public operator fun component2(): ReticleSight {
            return this.sight
         }

         public fun copy(family: VehicleReticleFamily = this.family, sight: ReticleSight = this.sight): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Choice.Family {
            return VehicleReticles.Choice.Family(family, sight)
         }

         public override fun toString(): String {
            return "Family(family=${this.family}, sight=${this.sight})"
         }

         public override fun hashCode(): Int {
            return this.family.hashCode() * 31 + this.sight.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is VehicleReticles.Choice.Family) {
               return false
            } else {
               val var2: VehicleReticles.Choice.Family = other as VehicleReticles.Choice.Family
               if (!(this.family == (other as VehicleReticles.Choice.Family).family)) {
                  return false
               } else {
                  return this.sight == var2.sight
               }
            }
         }
      }

      public data class Unassigned(station: String) : VehicleReticles.Choice {
         public final val station: String

         init {
            this.station = station
         }

         public operator fun component1(): String {
            return this.station
         }

         public fun copy(station: String = this.station): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Choice.Unassigned {
            return VehicleReticles.Choice.Unassigned(station)
         }

         public override fun toString(): String {
            return "Unassigned(station=${this.station})"
         }

         public override fun hashCode(): Int {
            return this.station.hashCode()
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (other !is VehicleReticles.Choice.Unassigned) {
               return false
            } else {
               return this.station == (other as VehicleReticles.Choice.Unassigned).station
            }
         }
      }
   }

   public data class Loaded(families: Map<String, VehicleReticleFamily>, assignments: Map<String, VehicleReticleAssignment>) {
      public final val families: Map<String, VehicleReticleFamily>
      public final val assignments: Map<String, VehicleReticleAssignment>

      init {
         this.families = families
         this.assignments = assignments
      }

      public fun resolve(vehicleId: String, seat: Int, weapon: String): ReticleSight? {
         val var10000: VehicleReticleAssignment = this.assignments.get(vehicleId)
         return if (var10000 != null) var10000.resolve(seat, weapon) else null
      }

      public operator fun component1(): Map<String, VehicleReticleFamily> {
         return this.families
      }

      public operator fun component2(): Map<String, VehicleReticleAssignment> {
         return this.assignments
      }

      public fun copy(families: Map<String, VehicleReticleFamily> = this.families, assignments: Map<String, VehicleReticleAssignment> = this.assignments): com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles.Loaded {
         return VehicleReticles.Loaded(families, assignments)
      }

      public override fun toString(): String {
         return "Loaded(families=${this.families}, assignments=${this.assignments})"
      }

      public override fun hashCode(): Int {
         return this.families.hashCode() * 31 + this.assignments.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleReticles.Loaded) {
            return false
         } else {
            val var2: VehicleReticles.Loaded = other as VehicleReticles.Loaded
            if (!(this.families == (other as VehicleReticles.Loaded).families)) {
               return false
            } else {
               return this.assignments == var2.assignments
            }
         }
      }
   }
}
