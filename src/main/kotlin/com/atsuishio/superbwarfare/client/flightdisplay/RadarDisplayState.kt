package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftMobileRadar
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.client.FarVehicleClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.google.common.collect.ImmutableList
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.HashSet
import java.util.UUID
import kotlin.enums.EnumEntries
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3

public data class RadarDisplayState @JvmOverloads  public constructor(rangeScale: Double,
   heading: Double,
   sweep: Double,
   contacts: List<com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact>,
   live: Boolean,
   hasRadar: Boolean = true,
   emitting: Boolean = live,
   mode: String = "RWS",
   ppiSweepDeg: Double = 0.0,
   maxRange: Double = 2000.0
) {
   public final val rangeScale: Double
   public final val heading: Double
   public final val sweep: Double
   public final val contacts: List<com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact>
   public final val live: Boolean
   public final val hasRadar: Boolean
   public final val emitting: Boolean
   public final val mode: String
   public final val ppiSweepDeg: Double
   public final val maxRange: Double

   public final val status: com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Status
      public final get() {
         return if (!this.hasRadar)
            RadarDisplayState.Status.NO_RADAR
            else
            (if (this.emitting && this.live) RadarDisplayState.Status.ACTIVE else RadarDisplayState.Status.STANDBY)
      }


   init {
      this.rangeScale = rangeScale
      this.heading = heading
      this.sweep = sweep
      this.contacts = contacts
      this.live = live
      this.hasRadar = hasRadar
      this.emitting = emitting
      this.mode = mode
      this.ppiSweepDeg = ppiSweepDeg
      this.maxRange = maxRange
   }

   public operator fun component1(): Double {
      return this.rangeScale
   }

   public operator fun component2(): Double {
      return this.heading
   }

   public operator fun component3(): Double {
      return this.sweep
   }

   public operator fun component4(): List<com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact> {
      return this.contacts
   }

   public operator fun component5(): Boolean {
      return this.live
   }

   public operator fun component6(): Boolean {
      return this.hasRadar
   }

   public operator fun component7(): Boolean {
      return this.emitting
   }

   public operator fun component8(): String {
      return this.mode
   }

   public operator fun component9(): Double {
      return this.ppiSweepDeg
   }

   public operator fun component10(): Double {
      return this.maxRange
   }

   public fun copy(
      rangeScale: Double = this.rangeScale,
      heading: Double = this.heading,
      sweep: Double = this.sweep,
      contacts: List<com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact> = this.contacts,
      live: Boolean = this.live,
      hasRadar: Boolean = this.hasRadar,
      emitting: Boolean = this.emitting,
      mode: String = this.mode,
      ppiSweepDeg: Double = this.ppiSweepDeg,
      maxRange: Double = this.maxRange
   ): RadarDisplayState {
      return RadarDisplayState(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, ppiSweepDeg, maxRange)
   }

   public override fun toString(): String {
      return "RadarDisplayState(rangeScale=${this.rangeScale}, heading=${this.heading}, sweep=${this.sweep}, contacts=${this.contacts}, live=${this.live}, hasRadar=${this.hasRadar}, emitting=${this.emitting}, mode=${this.mode}, ppiSweepDeg=${this.ppiSweepDeg}, maxRange=${this.maxRange})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   (
                                                            (
                                                                     (java.lang.Double.hashCode(this.rangeScale) * 31 + java.lang.Double.hashCode(this.heading))
                                                                           * 31
                                                                        + java.lang.Double.hashCode(this.sweep)
                                                                  )
                                                                  * 31
                                                               + this.contacts.hashCode()
                                                         )
                                                         * 31
                                                      + java.lang.Boolean.hashCode(this.live)
                                                )
                                                * 31
                                             + java.lang.Boolean.hashCode(this.hasRadar)
                                       )
                                       * 31
                                    + java.lang.Boolean.hashCode(this.emitting)
                              )
                              * 31
                           + this.mode.hashCode()
                     )
                     * 31
                  + java.lang.Double.hashCode(this.ppiSweepDeg)
            )
            * 31
         + java.lang.Double.hashCode(this.maxRange)
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is RadarDisplayState) {
         return false
      } else {
         val var2: RadarDisplayState = other as RadarDisplayState
         if (java.lang.Double.compare(this.rangeScale, (other as RadarDisplayState).rangeScale) != 0) {
            return false
         } else if (java.lang.Double.compare(this.heading, var2.heading) != 0) {
            return false
         } else if (java.lang.Double.compare(this.sweep, var2.sweep) != 0) {
            return false
         } else if (!(this.contacts == var2.contacts)) {
            return false
         } else if (this.live != var2.live) {
            return false
         } else if (this.hasRadar != var2.hasRadar) {
            return false
         } else if (this.emitting != var2.emitting) {
            return false
         } else if (!(this.mode == var2.mode)) {
            return false
         } else if (java.lang.Double.compare(this.ppiSweepDeg, var2.ppiSweepDeg) != 0) {
            return false
         } else {
            return java.lang.Double.compare(this.maxRange, var2.maxRange) == 0
         }
      }
   }

   @JvmOverloads
   fun RadarDisplayState(
      rangeScale: Double,
      heading: Double,
      sweep: Double,
      contacts: MutableList<RadarDisplayState.Contact>,
      live: Boolean,
      hasRadar: Boolean,
      emitting: Boolean,
      mode: java.lang.String,
      ppiSweepDeg: Double
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, ppiSweepDeg, 0.0, 512, null)
   }

   @JvmOverloads
   fun RadarDisplayState(
      rangeScale: Double,
      heading: Double,
      sweep: Double,
      contacts: MutableList<RadarDisplayState.Contact>,
      live: Boolean,
      hasRadar: Boolean,
      emitting: Boolean,
      mode: java.lang.String
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, 0.0, 0.0, 768, null)
   }

   @JvmOverloads
   fun RadarDisplayState(
      rangeScale: Double, heading: Double, sweep: Double, contacts: MutableList<RadarDisplayState.Contact>, live: Boolean, hasRadar: Boolean, emitting: Boolean
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, null, 0.0, 0.0, 896, null)
   }

   @JvmOverloads
   fun RadarDisplayState(rangeScale: Double, heading: Double, sweep: Double, contacts: MutableList<RadarDisplayState.Contact>, live: Boolean, hasRadar: Boolean) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, false, null, 0.0, 0.0, 960, null)
   }

   @JvmOverloads
   fun RadarDisplayState(rangeScale: Double, heading: Double, sweep: Double, contacts: MutableList<RadarDisplayState.Contact>, live: Boolean) {
      this(rangeScale, heading, sweep, contacts, live, false, false, null, 0.0, 0.0, 992, null)
   }

      public companion object {
      public const val AZIMUTH_LIMIT: Double
      private const val DEFAULT_RANGE: Double
      public final val SELECTABLE_SCALES: DoubleArray
      private final val SCALES: DoubleArray
      public final val STILL: RadarDisplayState

      public fun resolveStatus(hasRadarDefinition: Boolean, isEmitting: Boolean, radarOffFlag: Boolean): com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Status {
         return if (!hasRadarDefinition)
            RadarDisplayState.Status.NO_RADAR
            else
            (if (isEmitting && !radarOffFlag) RadarDisplayState.Status.ACTIVE else RadarDisplayState.Status.STANDBY)
      }

      @JvmOverloads
      public fun sample(vehicle: VehicleEntity, partialTick: Float, rangeOverride: Double? = null, modeOverride: String = "RWS", full360: Boolean = false): RadarDisplayState {
         val level: Level = vehicle.level()
         val hasRadarDef: RadarDisplayState.Companion = this

         var radarOffFlag: RadarDisplayState.Companion
         try {
            radarOffFlag = hasRadarDef
            val var10000: JsonObject = AircraftArmamentManager.definition(vehicle)
            radarOffFlag = (RadarDisplayState.Companion)Result.constructor-impl(if (var10000 != null) var10000.getAsJsonObject("Radar") else null)
         } catch (var83: java.lang.Throwable) {
            radarOffFlag = (RadarDisplayState.Companion)Result.constructor-impl(ResultKt.createFailure(var83))
         }

         var radar: JsonObject
         var var137: Boolean
         run label427@{
            radar = (if (Result.isFailure-impl(radarOffFlag)) null else radarOffFlag) as JsonObject
            if (radar != null) {
               val var136: JsonElement = radar.get("Enabled")
               if (var136 != null) {
                  var137 = var136.getAsBoolean()
                  return@label427
               }
            }

            var137 = false
         }

         val var84: Boolean = var137 || AircraftMobileRadar.hasRadar(vehicle)
         val var87: RadarDisplayState.Companion = this

         var range: RadarDisplayState.Companion
         try {
            range = var87
            range = (RadarDisplayState.Companion)Result.constructor-impl(vehicle.getPersistentData().getBoolean("FfaRadarOff"))
         } catch (var82: java.lang.Throwable) {
            range = (RadarDisplayState.Companion)Result.constructor-impl(ResultKt.createFailure(var82))
         }

         run label416@{
            var89 = this.resolveStatus(var84, vehicle.isRadarEmitting(), (if (Result.isFailure-impl(range)) false else range) as java.lang.Boolean)
            if (radar != null) {
               val var138: JsonElement = radar.get("Range")
               if (var138 != null) {
                  val heading: java.lang.Double = var138.getAsDouble()
                  val it: Double = heading.toDouble()
                  val var139: java.lang.Double = if (it > 0.0 && !java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) heading else null
                  if (var139 != null) {
                     var140 = var139
                     return@label416
                  }
               }
            }

            var140 = 2000.0
         }

         val var92: Double = var140
         val `$this$firstOrNull$iv`: DoubleArray = RadarDisplayState.access$getSCALES$cp()
         var var95: Int = 0
         val time: Int = `$this$firstOrNull$iv`.length

         while (true) {
            if (var95 >= time) {
               var141 = null
               break
            }

            val var99: Double = `$this$firstOrNull$iv`[var95]
            if (`$this$firstOrNull$iv`[var95] >= var92) {
               var141 = var99
               break
            }

            var95++
         }

         val maxScale: Double = var141 ?: ArraysKt.last(RadarDisplayState.access$getSCALES$cp())
         val var96: java.lang.Float = vehicle.getResolvedChassisYaw(partialTick)
         val var97: Float = var96.toFloat()
         val var142: java.lang.Float = if (!java.lang.Float.isInfinite(var97) && !java.lang.Float.isNaN(var97)) var96 else null
         val yaw: Double = if (var142 != null) var142.toFloat() else Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot())
         val var94: Double = Mth.positiveModulo(yaw + 180.0, 360.0)
         val var98: Double = Util.getMillis() / 50.0
         val ppiSweepDeg: Double = var98 * 9.0 % 360.0
         if (var89 != RadarDisplayState.Status.ACTIVE) {
            return RadarDisplayState(
               if (rangeOverride != null) RangesKt.coerceIn(rangeOverride, 250.0, maxScale) else Math.min(1000.0, maxScale),
               var94,
               0.0,
               CollectionsKt.emptyList(),
               false,
               var89 != RadarDisplayState.Status.NO_RADAR,
               false,
               modeOverride,
               ppiSweepDeg,
               var92
            )
         } else {
            var ox: Double
            var oy: Double
            var oz: Double
            var lockedEntity: Entity
            run label380@{
               ox = Mth.lerp(partialTick.toDouble(), vehicle.xo, vehicle.getX())
               oy = Mth.lerp(partialTick.toDouble(), vehicle.yo, vehicle.getY())
               oz = Mth.lerp(partialTick.toDouble(), vehicle.zo, vehicle.getZ())
               lockedEntity = if (ClientEventHandler.lockOnVehicle) ClientEventHandler.lockingEntityVehicle else null
               val var143: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(vehicle)
               if (var143 != null) {
                  val var144: AircraftSeekView = var143.getSeek()
                  if (var144 != null) {
                     var145 = var144.getTarget()
                     return@label380
                  }
               }

               var145 = null
            }

            val seekLockedUuid: UUID = var145
            var var146: UUID = var145
            if (var145 == null) {
               var146 = if (lockedEntity != null) lockedEntity.getUUID() else null
            }

            var lockedUuid: UUID
            var out: ArrayList
            var seen: HashSet
            var self: LocalPlayer
            run label374@{
               lockedUuid = var146
               out = ArrayList()
               seen = HashSet()
               seen.add(vehicle.getUUID().toString())
               self = Minecraft.getInstance().player
               if (self != null) {
                  val var147: LocalPlayer = if (self.getVehicle() === vehicle) self else null
                  if (var147 != null) {
                     var148 = var147 as Entity
                     return@label374
                  }
               }

               var148 = vehicle.getFirstPassenger()
            }

            var selfCrew: Entity
            var azLimit: Double
            run label367@{
               selfCrew = var148
               azLimit = if (full360) 180.0 else 60.0
               val var149: ClientLevel = level as? ClientLevel
               if ((level as? ClientLevel) != null) {
                  var150 = var149.entitiesForRendering()
                  if (var150 != null) {
                     return@label367
                  }
               }

               var150 = CollectionsKt.emptyList()
            }

            for (Entity e : var150) {
               if (var104 != vehicle && !var104.isRemoved()) {
                  if (var104 is VehicleEntity) {
                     if (FarVehicleClient.INSTANCE.shouldUseRenderCopy(var104 as VehicleEntity)) {
                        continue
                     }

                     seen.add((var104 as VehicleEntity).getUUID().toString())
                  }

                  val var151: Entity
                  if (var104 is VehicleEntity && !(var104 as VehicleEntity).isWreck()) {
                     var151 = var104
                  } else {
                     if (var104 !is Player
                        || var104 === self
                        || (var104 as Player).getVehicle() != null
                        || (var104 as Player).isSpectator()
                        || (var104 as Player).onGround()) {
                        continue
                     }

                     var151 = var104
                  }

                  val dx: Double = var151.getX() - ox
                  val dz: Double = var151.getZ() - oz
                  val `$i$f$filter`: Double = Math.sqrt(dx * dx + dz * dz)
                  if (!(`$i$f$filter` > var92) && !(`$i$f$filter` < 4.0)) {
                     val it: Double = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw)
                     if (!(Math.abs(it) > azLimit)) {
                        val itx: Double = var151.getY() - oy
                        val itxx: Boolean = !var151.onGround()
                           && (
                              var151 !is VehicleEntity
                                 || (var151 as VehicleEntity).isFixedWingFlightVehicle()
                                 || (var151 as VehicleEntity).getY()
                                       - level.getHeight(Types.MOTION_BLOCKING, (var151 as VehicleEntity).getBlockX(), (var151 as VehicleEntity).getBlockZ())
                                    > 4.0
                           )
                        val var54: Vec3 = var151.getDeltaMovement().subtract(vehicle.getDeltaMovement())
                        out.add(
                           RadarDisplayState.Contact(
                              it,
                              `$i$f$filter`,
                              itx,
                              itxx,
                              var151 === lockedEntity || seekLockedUuid != null && var151.getUUID() == seekLockedUuid,
                              -(var54.x * dx + var54.z * dz) / `$i$f$filter` * 20.0 * 3.6,
                              this.isFriendly(vehicle, selfCrew, var151)
                           )
                        )
                     }
                  }
               }
            }

            if (FarVehicleClient.INSTANCE.currentLevel() === level) {
               for (FarVehicleStore.Entry entry : FarVehicleClient.INSTANCE.getStore().values()) {
                  val var106: FarVehicleSnapshot = var105.getCurrent()
                  if (!var106.getWreck() && seen.add(var106.getUuid())) {
                     val var108: Double = var106.getX() - ox
                     val var109: Double = var106.getZ() - oz
                     val var112: Double = Math.sqrt(var108 * var108 + var109 * var109)
                     if (!java.lang.Double.isInfinite(var112) && !java.lang.Double.isNaN(var112) && !(var112 > var92) && !(var112 < 4.0)) {
                        val var119: Double = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-var108, var109)) - yaw)
                        if (!(Math.abs(var119) > azLimit)) {
                           val var125: Double = var106.getY() - oy
                           val var135: Double = -(
                                 (var106.getMotionX() - vehicle.getDeltaMovement().x) * var108 + (var106.getMotionZ() - vehicle.getDeltaMovement().z) * var109
                              )
                              / var112
                              * 20.0
                              * 3.6
                           out.add(
                              RadarDisplayState.Contact(
                                 var119, var112, var125, !var106.getGrounded(), lockedUuid != null && var106.getUuid() == lockedUuid.toString(), var135, false
                              )
                           )
                        }
                     }
                  }
               }
            }

            var var107: Double
            run label468@{
               var107 = if (var98 % 40.0 / 20.0 < 1.0) -60.0 + var98 % 40.0 / 20.0 * 2 * 60.0 else 60.0 - (var98 % 40.0 / 20.0 - 1.0) * 2 * 60.0
               if (rangeOverride != null) {
                  val `$this$filter$iv`: Double = rangeOverride
                  if (!java.lang.Double.isInfinite(`$this$filter$iv`) && !java.lang.Double.isNaN(`$this$filter$iv`) && rangeOverride > 0.0) {
                     var154 = RangesKt.coerceIn(rangeOverride, 250.0, Math.max(maxScale, 4000.0))
                     return@label468
                  }
               }

               val `$i$f$filterTo`: java.util.Iterator = out.iterator()
               val var152: java.lang.Double
               if (!`$i$f$filterTo`.hasNext()) {
                  var152 = null
               } else {
                  var var126: Double = (`$i$f$filterTo`.next() as RadarDisplayState.Contact).getRange()

                  while ($i$f$filterTo.hasNext()) {
                     var126 = Math.max(var126, (`$i$f$filterTo`.next() as RadarDisplayState.Contact).getRange())
                  }

                  var152 = var126
               }

               val var110: Double = var152 ?: 0.0
               val `$this$firstOrNull$ivx`: DoubleArray = RadarDisplayState.access$getSCALES$cp()
               var var121: Int = 0
               val var123: Int = `$this$firstOrNull$ivx`.length

               while (true) {
                  if (var121 >= var123) {
                     var153 = null
                     break
                  }

                  val var127: Double = `$this$firstOrNull$ivx`[var121]
                  if (`$this$firstOrNull$ivx`[var121] >= Math.max(250.0, var110 * 1.3) && `$this$firstOrNull$ivx`[var121] <= maxScale) {
                     var153 = var127
                     break
                  }

                  var121++
               }

               var154 = var153 ?: maxScale
            }

            val scale: Double = var154
            val var111: java.lang.Iterable = out
            val var116: java.util.Collection = ArrayList()

            for (Object element$iv$iv : var111) {
               if ((var124 as RadarDisplayState.Contact).getRange() <= scale) {
                  var116.add(var124)
               }
            }

            return RadarDisplayState(
               scale, var94, var107, var116 as MutableList<RadarDisplayState.Contact>, true, true, true, modeOverride, ppiSweepDeg, var92
            )
         }
      }

      private fun isFriendly(selfVehicle: VehicleEntity, selfCrew: Entity?, target: Entity): Boolean {
         if (selfVehicle.getTeam() != null && target.isAlliedTo(selfVehicle)) {
            return true
         } else {
            if (selfCrew != null && selfCrew.getTeam() != null) {
               if (target.isAlliedTo(selfCrew)) {
                  return true
               }

               if (target is VehicleEntity) {
                  val var10000: ImmutableList = target.passengers
                  val `$this$any$iv`: java.lang.Iterable = var10000 as java.lang.Iterable
                  var var10: Boolean
                  if (var10000 as java.lang.Iterable is java.util.Collection && ((var10000 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
                     var10 = false
                  } else {
                     val var6: java.util.Iterator = `$this$any$iv`.iterator()

                     while (true) {
                        if (!var6.hasNext()) {
                           var10 = false
                           break
                        }

                        if ((var6.next() as Entity).isAlliedTo(selfCrew)) {
                           var10 = true
                           break
                        }
                     }
                  }

                  if (var10) {
                     return true
                  }
               }
            }

            return false
         }
      }

      @JvmOverloads
      fun sample(vehicle: VehicleEntity, partialTick: Float, rangeOverride: java.lang.Double?, modeOverride: java.lang.String): RadarDisplayState {
         return sample$default(this, vehicle, partialTick, rangeOverride, modeOverride, false, 16, null)
      }

      @JvmOverloads
      fun sample(vehicle: VehicleEntity, partialTick: Float, rangeOverride: java.lang.Double?): RadarDisplayState {
         return sample$default(this, vehicle, partialTick, rangeOverride, null, false, 24, null)
      }

      @JvmOverloads
      fun sample(vehicle: VehicleEntity, partialTick: Float): RadarDisplayState {
         return sample$default(this, vehicle, partialTick, null, null, false, 28, null)
      }
   }

   public data class Contact @JvmOverloads  public constructor(bearing: Double,
      range: Double,
      relativeAltitude: Double,
      air: Boolean,
      locked: Boolean,
      closing: Double,
      friendly: Boolean = false
   ) {
      public final val bearing: Double
      public final val range: Double
      public final val relativeAltitude: Double
      public final val air: Boolean
      public final val locked: Boolean
      public final val closing: Double
      public final val friendly: Boolean

      init {
         this.bearing = bearing
         this.range = range
         this.relativeAltitude = relativeAltitude
         this.air = air
         this.locked = locked
         this.closing = closing
         this.friendly = friendly
      }

      public operator fun component1(): Double {
         return this.bearing
      }

      public operator fun component2(): Double {
         return this.range
      }

      public operator fun component3(): Double {
         return this.relativeAltitude
      }

      public operator fun component4(): Boolean {
         return this.air
      }

      public operator fun component5(): Boolean {
         return this.locked
      }

      public operator fun component6(): Double {
         return this.closing
      }

      public operator fun component7(): Boolean {
         return this.friendly
      }

      public fun copy(
         bearing: Double = this.bearing,
         range: Double = this.range,
         relativeAltitude: Double = this.relativeAltitude,
         air: Boolean = this.air,
         locked: Boolean = this.locked,
         closing: Double = this.closing,
         friendly: Boolean = this.friendly
      ): com.atsuishio.superbwarfare.client.flightdisplay.RadarDisplayState.Contact {
         return RadarDisplayState.Contact(bearing, range, relativeAltitude, air, locked, closing, friendly)
      }

      public override fun toString(): String {
         return "Contact(bearing=${this.bearing}, range=${this.range}, relativeAltitude=${this.relativeAltitude}, air=${this.air}, locked=${this.locked}, closing=${this.closing}, friendly=${this.friendly})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (java.lang.Double.hashCode(this.bearing) * 31 + java.lang.Double.hashCode(this.range)) * 31
                                                + java.lang.Double.hashCode(this.relativeAltitude)
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.air)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.locked)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.closing)
               )
               * 31
            + java.lang.Boolean.hashCode(this.friendly)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is RadarDisplayState.Contact) {
            return false
         } else {
            val var2: RadarDisplayState.Contact = other as RadarDisplayState.Contact
            if (java.lang.Double.compare(this.bearing, (other as RadarDisplayState.Contact).bearing) != 0) {
               return false
            } else if (java.lang.Double.compare(this.range, var2.range) != 0) {
               return false
            } else if (java.lang.Double.compare(this.relativeAltitude, var2.relativeAltitude) != 0) {
               return false
            } else if (this.air != var2.air) {
               return false
            } else if (this.locked != var2.locked) {
               return false
            } else if (java.lang.Double.compare(this.closing, var2.closing) != 0) {
               return false
            } else {
               return this.friendly == var2.friendly
            }
         }
      }

      @JvmOverloads
      fun Contact(bearing: Double, range: Double, relativeAltitude: Double, air: Boolean, locked: Boolean, closing: Double) {
         this(bearing, range, relativeAltitude, air, locked, closing, false, 64, null)
      }
   }

   public enum class Status {
      NO_RADAR,
      STANDBY,
      ACTIVE
      @JvmStatic
      fun getEntries(): EnumEntries<RadarDisplayState.Status> {
         return $ENTRIES;
      }
   }
}
