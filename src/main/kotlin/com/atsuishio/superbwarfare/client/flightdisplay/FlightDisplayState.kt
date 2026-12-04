package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.client.overlay.weapon.FixedWingHudMetrics
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonElement
import java.util.Arrays
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraftforge.energy.IEnergyStorage
import org.joml.Quaterniond
import org.joml.Vector3d

public data class FlightDisplayState(pitchUp: Double,
   rollRight: Double,
   heading: Double,
   speedKmh: Double,
   altitude: Double,
   verticalSpeed: Double,
   mach: Double?,
   throttle: Double?,
   liftG: Double?,
   angleOfAttack: Double? = ...,
   pathUp: Double? = ...,
   pathRight: Double? = ...,
   rotorRpm: Double? = ...,
   torque: Double? = ...,
   fuel: Double? = ...,
   radarAltitude: Double? = ...,
   yawRate: Double = ...,
   engineRunning: Boolean = ...,
   afterburner: Boolean = ...,
   airbrake: Double = ...,
   gear: Double? = ...,
   health: Double = ...,
   dayTime: Long? = ...,
   ammo: Int? = ...,
   pose: DoubleArray? = ...,
   wingSweep: Double? = ...,
   wingSweepDegrees: Double? = ...,
   wingSweepSwept: Boolean = ...,
   isHelicopter: Boolean = ...,
   hoverMode: Boolean = ...,
   velRightMps: Double? = ...,
   velForwardMps: Double? = ...
) {
   public final val pitchUp: Double
   public final val rollRight: Double
   public final val heading: Double
   public final val speedKmh: Double
   public final val altitude: Double
   public final val verticalSpeed: Double
   public final val mach: Double?
   public final val throttle: Double?
   public final val liftG: Double?
   public final val angleOfAttack: Double?
   public final val pathUp: Double?
   public final val pathRight: Double?
   public final val rotorRpm: Double?
   public final val torque: Double?
   public final val fuel: Double?
   public final val radarAltitude: Double?
   public final val yawRate: Double
   public final val engineRunning: Boolean
   public final val afterburner: Boolean
   public final val airbrake: Double
   public final val gear: Double?
   public final val health: Double
   public final val dayTime: Long?
   public final val ammo: Int?
   public final val pose: DoubleArray?
   public final val wingSweep: Double?
   public final val wingSweepDegrees: Double?
   public final val wingSweepSwept: Boolean
   public final val isHelicopter: Boolean
   public final val hoverMode: Boolean
   public final val velRightMps: Double?
   public final val velForwardMps: Double?

   init {
      this.pitchUp = pitchUp
      this.rollRight = rollRight
      this.heading = heading
      this.speedKmh = speedKmh
      this.altitude = altitude
      this.verticalSpeed = verticalSpeed
      this.mach = mach
      this.throttle = throttle
      this.liftG = liftG
      this.angleOfAttack = angleOfAttack
      this.pathUp = pathUp
      this.pathRight = pathRight
      this.rotorRpm = rotorRpm
      this.torque = torque
      this.fuel = fuel
      this.radarAltitude = radarAltitude
      this.yawRate = yawRate
      this.engineRunning = engineRunning
      this.afterburner = afterburner
      this.airbrake = airbrake
      this.gear = gear
      this.health = health
      this.dayTime = dayTime
      this.ammo = ammo
      this.pose = pose
      this.wingSweep = wingSweep
      this.wingSweepDegrees = wingSweepDegrees
      this.wingSweepSwept = wingSweepSwept
      this.isHelicopter = isHelicopter
      this.hoverMode = hoverMode
      this.velRightMps = velRightMps
      this.velForwardMps = velForwardMps
   }

   public operator fun component1(): Double {
      return this.pitchUp
   }

   public operator fun component2(): Double {
      return this.rollRight
   }

   public operator fun component3(): Double {
      return this.heading
   }

   public operator fun component4(): Double {
      return this.speedKmh
   }

   public operator fun component5(): Double {
      return this.altitude
   }

   public operator fun component6(): Double {
      return this.verticalSpeed
   }

   public operator fun component7(): Double? {
      return this.mach
   }

   public operator fun component8(): Double? {
      return this.throttle
   }

   public operator fun component9(): Double? {
      return this.liftG
   }

   public operator fun component10(): Double? {
      return this.angleOfAttack
   }

   public operator fun component11(): Double? {
      return this.pathUp
   }

   public operator fun component12(): Double? {
      return this.pathRight
   }

   public operator fun component13(): Double? {
      return this.rotorRpm
   }

   public operator fun component14(): Double? {
      return this.torque
   }

   public operator fun component15(): Double? {
      return this.fuel
   }

   public operator fun component16(): Double? {
      return this.radarAltitude
   }

   public operator fun component17(): Double {
      return this.yawRate
   }

   public operator fun component18(): Boolean {
      return this.engineRunning
   }

   public operator fun component19(): Boolean {
      return this.afterburner
   }

   public operator fun component20(): Double {
      return this.airbrake
   }

   public operator fun component21(): Double? {
      return this.gear
   }

   public operator fun component22(): Double {
      return this.health
   }

   public operator fun component23(): Long? {
      return this.dayTime
   }

   public operator fun component24(): Int? {
      return this.ammo
   }

   public operator fun component25(): DoubleArray? {
      return this.pose
   }

   public operator fun component26(): Double? {
      return this.wingSweep
   }

   public operator fun component27(): Double? {
      return this.wingSweepDegrees
   }

   public operator fun component28(): Boolean {
      return this.wingSweepSwept
   }

   public operator fun component29(): Boolean {
      return this.isHelicopter
   }

   public operator fun component30(): Boolean {
      return this.hoverMode
   }

   public operator fun component31(): Double? {
      return this.velRightMps
   }

   public operator fun component32(): Double? {
      return this.velForwardMps
   }

   public fun copy(
      pitchUp: Double = ...,
      rollRight: Double = ...,
      heading: Double = ...,
      speedKmh: Double = ...,
      altitude: Double = ...,
      verticalSpeed: Double = ...,
      mach: Double? = ...,
      throttle: Double? = ...,
      liftG: Double? = ...,
      angleOfAttack: Double? = ...,
      pathUp: Double? = ...,
      pathRight: Double? = ...,
      rotorRpm: Double? = ...,
      torque: Double? = ...,
      fuel: Double? = ...,
      radarAltitude: Double? = ...,
      yawRate: Double = ...,
      engineRunning: Boolean = ...,
      afterburner: Boolean = ...,
      airbrake: Double = ...,
      gear: Double? = ...,
      health: Double = ...,
      dayTime: Long? = ...,
      ammo: Int? = ...,
      pose: DoubleArray? = ...,
      wingSweep: Double? = ...,
      wingSweepDegrees: Double? = ...,
      wingSweepSwept: Boolean = ...,
      isHelicopter: Boolean = ...,
      hoverMode: Boolean = ...,
      velRightMps: Double? = ...,
      velForwardMps: Double? = ...
   ): FlightDisplayState {
      return FlightDisplayState(
         pitchUp,
         rollRight,
         heading,
         speedKmh,
         altitude,
         verticalSpeed,
         mach,
         throttle,
         liftG,
         angleOfAttack,
         pathUp,
         pathRight,
         rotorRpm,
         torque,
         fuel,
         radarAltitude,
         yawRate,
         engineRunning,
         afterburner,
         airbrake,
         gear,
         health,
         dayTime,
         ammo,
         pose,
         wingSweep,
         wingSweepDegrees,
         wingSweepSwept,
         isHelicopter,
         hoverMode,
         velRightMps,
         velForwardMps
      )
   }

   public override fun toString(): String {
      return "FlightDisplayState(pitchUp=${this.pitchUp}, rollRight=${this.rollRight}, heading=${this.heading}, speedKmh=${this.speedKmh}, altitude=${this.altitude}, verticalSpeed=${this.verticalSpeed}, mach=${this.mach}, throttle=${this.throttle}, liftG=${this.liftG}, angleOfAttack=${this.angleOfAttack}, pathUp=${this.pathUp}, pathRight=${this.pathRight}, rotorRpm=${this.rotorRpm}, torque=${this.torque}, fuel=${this.fuel}, radarAltitude=${this.radarAltitude}, yawRate=${this.yawRate}, engineRunning=${this.engineRunning}, afterburner=${this.afterburner}, airbrake=${this.airbrake}, gear=${this.gear}, health=${this.health}, dayTime=${this.dayTime}, ammo=${this.ammo}, pose=${Arrays.toString(
         this.pose
      )}, wingSweep=${this.wingSweep}, wingSweepDegrees=${this.wingSweepDegrees}, wingSweepSwept=${this.wingSweepSwept}, isHelicopter=${this.isHelicopter}, hoverMode=${this.hoverMode}, velRightMps=${this.velRightMps}, velForwardMps=${this.velForwardMps})"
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
                                                                                                                                                                                                                                                                                    java.lang.Double.hashCode(
                                                                                                                                                                                                                                                                                             this.pitchUp
                                                                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                                                                          * 31
                                                                                                                                                                                                                                                                                       + java.lang.Double.hashCode(
                                                                                                                                                                                                                                                                                          this.rollRight
                                                                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                                                                 * 31
                                                                                                                                                                                                                                                                              + java.lang.Double.hashCode(
                                                                                                                                                                                                                                                                                 this.heading
                                                                                                                                                                                                                                                                              )
                                                                                                                                                                                                                                                                        )
                                                                                                                                                                                                                                                                        * 31
                                                                                                                                                                                                                                                                     + java.lang.Double.hashCode(
                                                                                                                                                                                                                                                                        this.speedKmh
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                               * 31
                                                                                                                                                                                                                                                            + java.lang.Double.hashCode(
                                                                                                                                                                                                                                                               this.altitude
                                                                                                                                                                                                                                                            )
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                      * 31
                                                                                                                                                                                                                                                   + java.lang.Double.hashCode(
                                                                                                                                                                                                                                                      this.verticalSpeed
                                                                                                                                                                                                                                                   )
                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                             * 31
                                                                                                                                                                                                                                          + (
                                                                                                                                                                                                                                             if (this.mach
                                                                                                                                                                                                                                                   == null)
                                                                                                                                                                                                                                                0
                                                                                                                                                                                                                                                else
                                                                                                                                                                                                                                                this.mach
                                                                                                                                                                                                                                                   .hashCode()
                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                    * 31
                                                                                                                                                                                                                                 + (
                                                                                                                                                                                                                                    if (this.throttle
                                                                                                                                                                                                                                          == null)
                                                                                                                                                                                                                                       0
                                                                                                                                                                                                                                       else
                                                                                                                                                                                                                                       this.throttle
                                                                                                                                                                                                                                          .hashCode()
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                           * 31
                                                                                                                                                                                                                        + (
                                                                                                                                                                                                                           if (this.liftG
                                                                                                                                                                                                                                 == null)
                                                                                                                                                                                                                              0
                                                                                                                                                                                                                              else
                                                                                                                                                                                                                              this.liftG
                                                                                                                                                                                                                                 .hashCode()
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                  * 31
                                                                                                                                                                                                               + (
                                                                                                                                                                                                                  if (this.angleOfAttack
                                                                                                                                                                                                                        == null)
                                                                                                                                                                                                                     0
                                                                                                                                                                                                                     else
                                                                                                                                                                                                                     this.angleOfAttack
                                                                                                                                                                                                                        .hashCode()
                                                                                                                                                                                                               )
                                                                                                                                                                                                         )
                                                                                                                                                                                                         * 31
                                                                                                                                                                                                      + (
                                                                                                                                                                                                         if (this.pathUp
                                                                                                                                                                                                               == null)
                                                                                                                                                                                                            0
                                                                                                                                                                                                            else
                                                                                                                                                                                                            this.pathUp
                                                                                                                                                                                                               .hashCode()
                                                                                                                                                                                                      )
                                                                                                                                                                                                )
                                                                                                                                                                                                * 31
                                                                                                                                                                                             + (
                                                                                                                                                                                                if (this.pathRight
                                                                                                                                                                                                      == null)
                                                                                                                                                                                                   0
                                                                                                                                                                                                   else
                                                                                                                                                                                                   this.pathRight
                                                                                                                                                                                                      .hashCode()
                                                                                                                                                                                             )
                                                                                                                                                                                       )
                                                                                                                                                                                       * 31
                                                                                                                                                                                    + (
                                                                                                                                                                                       if (this.rotorRpm
                                                                                                                                                                                             == null)
                                                                                                                                                                                          0
                                                                                                                                                                                          else
                                                                                                                                                                                          this.rotorRpm
                                                                                                                                                                                             .hashCode()
                                                                                                                                                                                    )
                                                                                                                                                                              )
                                                                                                                                                                              * 31
                                                                                                                                                                           + (
                                                                                                                                                                              if (this.torque
                                                                                                                                                                                    == null)
                                                                                                                                                                                 0
                                                                                                                                                                                 else
                                                                                                                                                                                 this.torque
                                                                                                                                                                                    .hashCode()
                                                                                                                                                                           )
                                                                                                                                                                     )
                                                                                                                                                                     * 31
                                                                                                                                                                  + (
                                                                                                                                                                     if (this.fuel
                                                                                                                                                                           == null)
                                                                                                                                                                        0
                                                                                                                                                                        else
                                                                                                                                                                        this.fuel
                                                                                                                                                                           .hashCode()
                                                                                                                                                                  )
                                                                                                                                                            )
                                                                                                                                                            * 31
                                                                                                                                                         + (
                                                                                                                                                            if (this.radarAltitude
                                                                                                                                                                  == null)
                                                                                                                                                               0
                                                                                                                                                               else
                                                                                                                                                               this.radarAltitude
                                                                                                                                                                  .hashCode()
                                                                                                                                                         )
                                                                                                                                                   )
                                                                                                                                                   * 31
                                                                                                                                                + java.lang.Double.hashCode(
                                                                                                                                                   this.yawRate
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                          * 31
                                                                                                                                       + java.lang.Boolean.hashCode(
                                                                                                                                          this.engineRunning
                                                                                                                                       )
                                                                                                                                 )
                                                                                                                                 * 31
                                                                                                                              + java.lang.Boolean.hashCode(
                                                                                                                                 this.afterburner
                                                                                                                              )
                                                                                                                        )
                                                                                                                        * 31
                                                                                                                     + java.lang.Double.hashCode(this.airbrake)
                                                                                                               )
                                                                                                               * 31
                                                                                                            + (
                                                                                                               if (this.gear == null)
                                                                                                                  0
                                                                                                                  else
                                                                                                                  this.gear.hashCode()
                                                                                                            )
                                                                                                      )
                                                                                                      * 31
                                                                                                   + java.lang.Double.hashCode(this.health)
                                                                                             )
                                                                                             * 31
                                                                                          + (if (this.dayTime == null) 0 else this.dayTime.hashCode())
                                                                                    )
                                                                                    * 31
                                                                                 + (if (this.ammo == null) 0 else this.ammo.hashCode())
                                                                           )
                                                                           * 31
                                                                        + (if (this.pose == null) 0 else Arrays.hashCode(this.pose))
                                                                  )
                                                                  * 31
                                                               + (if (this.wingSweep == null) 0 else this.wingSweep.hashCode())
                                                         )
                                                         * 31
                                                      + (if (this.wingSweepDegrees == null) 0 else this.wingSweepDegrees.hashCode())
                                                )
                                                * 31
                                             + java.lang.Boolean.hashCode(this.wingSweepSwept)
                                       )
                                       * 31
                                    + java.lang.Boolean.hashCode(this.isHelicopter)
                              )
                              * 31
                           + java.lang.Boolean.hashCode(this.hoverMode)
                     )
                     * 31
                  + (if (this.velRightMps == null) 0 else this.velRightMps.hashCode())
            )
            * 31
         + (if (this.velForwardMps == null) 0 else this.velForwardMps.hashCode())
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is FlightDisplayState) {
         return false
      } else {
         val var2: FlightDisplayState = other as FlightDisplayState
         if (java.lang.Double.compare(this.pitchUp, (other as FlightDisplayState).pitchUp) != 0) {
            return false
         } else if (java.lang.Double.compare(this.rollRight, var2.rollRight) != 0) {
            return false
         } else if (java.lang.Double.compare(this.heading, var2.heading) != 0) {
            return false
         } else if (java.lang.Double.compare(this.speedKmh, var2.speedKmh) != 0) {
            return false
         } else if (java.lang.Double.compare(this.altitude, var2.altitude) != 0) {
            return false
         } else if (java.lang.Double.compare(this.verticalSpeed, var2.verticalSpeed) != 0) {
            return false
         } else if (!(this.mach == var2.mach)) {
            return false
         } else if (!(this.throttle == var2.throttle)) {
            return false
         } else if (!(this.liftG == var2.liftG)) {
            return false
         } else if (!(this.angleOfAttack == var2.angleOfAttack)) {
            return false
         } else if (!(this.pathUp == var2.pathUp)) {
            return false
         } else if (!(this.pathRight == var2.pathRight)) {
            return false
         } else if (!(this.rotorRpm == var2.rotorRpm)) {
            return false
         } else if (!(this.torque == var2.torque)) {
            return false
         } else if (!(this.fuel == var2.fuel)) {
            return false
         } else if (!(this.radarAltitude == var2.radarAltitude)) {
            return false
         } else if (java.lang.Double.compare(this.yawRate, var2.yawRate) != 0) {
            return false
         } else if (this.engineRunning != var2.engineRunning) {
            return false
         } else if (this.afterburner != var2.afterburner) {
            return false
         } else if (java.lang.Double.compare(this.airbrake, var2.airbrake) != 0) {
            return false
         } else if (!(this.gear == var2.gear)) {
            return false
         } else if (java.lang.Double.compare(this.health, var2.health) != 0) {
            return false
         } else if (!(this.dayTime == var2.dayTime)) {
            return false
         } else if (!(this.ammo == var2.ammo)) {
            return false
         } else if (!(this.pose == var2.pose)) {
            return false
         } else if (!(this.wingSweep == var2.wingSweep)) {
            return false
         } else if (!(this.wingSweepDegrees == var2.wingSweepDegrees)) {
            return false
         } else if (this.wingSweepSwept != var2.wingSweepSwept) {
            return false
         } else if (this.isHelicopter != var2.isHelicopter) {
            return false
         } else if (this.hoverMode != var2.hoverMode) {
            return false
         } else if (!(this.velRightMps == var2.velRightMps)) {
            return false
         } else {
            return this.velForwardMps == var2.velForwardMps
         }
      }
   }

      public companion object {
      public final val STILL: FlightDisplayState
      private final var smoothedVs: Double
      private final var smoothedFor: Int
      private final var smoothedAtNanos: Long

      public fun crewSeat(vehicle: VehicleEntity): Int {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         if (var10000 == null) {
            return -1
         } else {
            return if (var10000.getVehicle() === vehicle) vehicle.getSeatIndex(var10000 as Entity) else -1
         }
      }

      public fun sample(vehicle: VehicleEntity, partialTick: Float): FlightDisplayState? {
         val fixedWing: Boolean = vehicle.isFixedWingFlightVehicle()
         val isHelicopter: Boolean = vehicle.getVehicleType() === VehicleType.HELICOPTER
         val var10000: FixedWingFlightStrategy
         if (fixedWing) {
            val snapshot: VehicleFlightStrategy = vehicle.resolveVehicleFlightStrategy()
            var10000 = snapshot as? FixedWingFlightStrategy
         } else {
            var10000 = null
         }

         val var129: VehicleFlightInstrumentSnapshot = if (var10000 != null && !java.lang.Float.isInfinite(partialTick) && !java.lang.Float.isNaN(partialTick))
            FixedWingHudMetrics.INSTANCE.acceptedSnapshot(vehicle.getVehicleFlightPresentationSnapshot(partialTick))
            else
            null
         if (java.lang.Float.isInfinite(partialTick) || java.lang.Float.isNaN(partialTick)) {
            return null
         } else {
            val stampedFlight: Boolean = vehicle.stampedFlightPresentationTime(partialTick) != null
            val resolvedBody: Boolean = fixedWing || stampedFlight
            val pitch: java.lang.Float = if (fixedWing || stampedFlight)
               vehicle.getResolvedChassisYaw(partialTick)
               else
               FixedWingHudMetrics.INSTANCE.angle(vehicle.yRotO, vehicle.getYRot(), partialTick)
            if (pitch != null) {
               val yaw: Float = pitch
               val roll: java.lang.Float = if (resolvedBody)
                  vehicle.getPitch(partialTick)
                  else
                  FixedWingHudMetrics.INSTANCE.angle(vehicle.xRotO, vehicle.getXRot(), partialTick)
               if (roll != null) {
                  val var130: Float = roll
                  val attitude: java.lang.Float = if (resolvedBody)
                     vehicle.getRoll(partialTick)
                     else
                     FixedWingHudMetrics.INSTANCE.angle(vehicle.getPrevRoll(), vehicle.getRoll(), partialTick)
                  if (attitude == null) {
                     return null
                  } else {
                     val var131: Float = attitude
                     if (!java.lang.Float.isInfinite(yaw)
                        && !java.lang.Float.isNaN(yaw)
                        && !java.lang.Float.isInfinite(var130)
                        && !java.lang.Float.isNaN(var130)
                        && !java.lang.Float.isInfinite(var131)
                        && !java.lang.Float.isNaN(var131)) {
                        val var132: DoubleArray = this.attitude$superbwarfare(yaw.toDouble(), var130.toDouble(), var131.toDouble())
                        val var290: Double
                        if (fixedWing) {
                           val y: java.lang.Double = FixedWingHudMetrics.INSTANCE.speedKmh(var129)
                           var290 = y ?: vehicle.getAbsoluteSpeed() * 72.0
                        } else {
                           val var16: java.lang.Double = vehicle.getAbsoluteSpeed()
                           val rawVs: Double = var16.doubleValue()
                           val var133: java.lang.Double = if (!java.lang.Double.isInfinite(rawVs) && !java.lang.Double.isNaN(rawVs)) var16 else null
                           val var134: Double = var133 ?: 0.0
                           val var18: java.lang.Double = vehicle.getDeltaMovement().length()
                           val itx: Double = var18.doubleValue()
                           val var136: java.lang.Double = if (!java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx)) var18 else null
                           var290 = Math.max(var134, var136 ?: 0.0) * 72.0
                        }

                        val var135: Double = if (stampedFlight)
                           vehicle.getResolvedChassisWorldY(partialTick)
                           else
                           Mth.lerp(partialTick.toDouble(), vehicle.yo, vehicle.getY())
                        val var20: java.lang.Double = vehicle.getDeltaMovement().y * 20.0
                        var var142: Double = var20.doubleValue()
                        val var140: java.lang.Double = if (!java.lang.Double.isInfinite(var142) && !java.lang.Double.isNaN(var142)) var20 else null
                        val var138: Double = var140 ?: 0.0
                        val var141: Long = System.nanoTime()
                        if (FlightDisplayState.access$getSmoothedFor$cp() == vehicle.getId() && FlightDisplayState.access$getSmoothedAtNanos$cp() != 0L) {
                           var142 = (var141 - FlightDisplayState.access$getSmoothedAtNanos$cp()) * 1.0E-9
                           FlightDisplayState.access$setSmoothedAtNanos$cp(var141)
                           if (var142 > 1.0) {
                              FlightDisplayState.access$setSmoothedVs$cp(var138)
                           } else if (var142 > 0.0) {
                              FlightDisplayState.access$setSmoothedVs$cp(
                                 FlightDisplayState.access$getSmoothedVs$cp()
                                    + (var138 - FlightDisplayState.access$getSmoothedVs$cp()) * RangesKt.coerceIn(1.0 - Math.exp(-var142 / 0.25), 0.0, 1.0)
                              )
                           }
                        } else {
                           FlightDisplayState.access$setSmoothedFor$cp(vehicle.getId())
                           FlightDisplayState.access$setSmoothedVs$cp(var138)
                           FlightDisplayState.access$setSmoothedAtNanos$cp(var141)
                        }

                        val var144: java.lang.Double = if (var10000 != null)
                           FixedWingHudMetrics.INSTANCE
                              .mach(var129, var135, vehicle.level().getSeaLevel().toDouble(), var10000.getHandling().getSimulationLengthScale())
                           else
                           var290 / 3.6 / 340.3
                        val var291: VehicleFlightInstrumentSnapshot
                        if (!fixedWing) {
                           val var146: VehicleFlightInstrumentSnapshot = vehicle.getVehicleFlightPresentationSnapshot(partialTick)
                           var291 = if (var146.getSequence() != 0) var146 else null
                        } else {
                           var291 = null
                        }

                        val var292: java.lang.Double
                        if (fixedWing) {
                           var292 = if (var129 != null) var129.getThrottle() else null
                        } else {
                           label784: {
                              if (var291 != null) {
                                 val pathUp: java.lang.Double = var291.getThrottle()
                                 val itx: Double = pathUp.doubleValue()
                                 val aoa: java.lang.Double = if (!java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx)) pathUp else null
                                 if (aoa != null) {
                                    var293 = aoa
                                    break label784
                                 }
                              }

                              var293 = vehicle.getPower()
                           }

                           var292 = var293
                        }

                        val var294: java.lang.Double
                        if (var292 != null) {
                           val itx: Double = var292.doubleValue()
                           var294 = if (!java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx)) var292 else null
                        } else {
                           var294 = null
                        }

                        var var10001: Vec3
                        label742: {
                           var295 = if (fixedWing)
                              !vehicle.isWreck() && (vehicle.engineRunning() || vehicle.getFirstPassenger() != null || (var294 ?: 0.0) > 0.001 || var290 > 5.0)
                              else
                              !vehicle.isWreck() && (vehicle.engineRunning() || (if (var291 != null) var291.getRotorLift() else 0.0) > 0.05)
                           if (var129 != null) {
                              val var154: Vec3 = var129.getMotion()
                              var10001 = var154
                              if (var154 != null) {
                                 break label742
                              }
                           }

                           var10001 = vehicle.getDeltaMovement()
                        }

                        var var151: Vec3
                        label737: {
                           var151 = vehicle.worldDirectionToVehicleLocal(var10001, partialTick)
                           if (var151.z > 0.05) {
                              var var155: Double = var151.x
                              if (!java.lang.Double.isInfinite(var151.x) && !java.lang.Double.isNaN(var155)) {
                                 var155 = var151.y
                                 if (!java.lang.Double.isInfinite(var151.y) && !java.lang.Double.isNaN(var155)) {
                                    var297 = true
                                    break label737
                                 }
                              }
                           }

                           var297 = false
                        }

                        var var157: java.lang.Double
                        var var159: java.lang.Double
                        var var160: java.lang.Double
                        label720: {
                           var157 = if (var297) Math.toDegrees(Math.atan2(-var151.y, var151.z)) else null
                           var159 = if (var297) Math.toDegrees(Math.atan2(var151.y, Math.sqrt(var151.x * var151.x + var151.z * var151.z))) else null
                           var160 = if (var297) Math.toDegrees(Math.atan2(-var151.x, var151.z)) else null
                           if (var291 != null) {
                              val ground: java.lang.Double = var291.getRotorLift()
                              val itx: Double = ground.doubleValue()
                              val level: java.lang.Double = if (!java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx)) ground else null
                              if (level != null) {
                                 var298 = RangesKt.coerceIn(level, 0.0, 1.25)
                                 break label720
                              }
                           }

                           var298 = null
                        }

                        label709:
                        if (var291 != null) {
                           var surfaces: Double = var291.getCollective()
                           if (!java.lang.Double.isInfinite(surfaces) && !java.lang.Double.isNaN(surfaces)) {
                              surfaces = var291.getRotorLift()
                              if (!java.lang.Double.isInfinite(surfaces) && !java.lang.Double.isNaN(surfaces)) {
                                 var299 = RangesKt.coerceIn(var291.getCollective() * (0.35 + 0.8 * var291.getRotorLift()), 0.0, 1.25)
                                 break label709
                              }
                           }

                           var299 = null
                        } else {
                           var299 = if (fixedWing && var294 != null) if (var295) RangesKt.coerceIn(var294 * 1.05, 0.0, 1.25) else 0.0 else null
                        }

                        var var164: FixedWingControlSurfaceSnapshot
                        var var165: Level
                        var var166: Int
                        label688: {
                           var164 = if (var129 != null) var129.getControlSurfaces() else null
                           var165 = vehicle.level()
                           var166 = var165.getHeight(Types.MOTION_BLOCKING, Mth.floor(vehicle.getX()), Mth.floor(vehicle.getZ()))
                           val var167: IEnergyStorage = if (vehicle.hasEnergyStorage()) vehicle.getEnergyStorage() else null
                           if (var167 != null) {
                              val var168: IEnergyStorage = if (var167.getMaxEnergyStored() > 0) var167 else null
                              if (var168 != null) {
                                 var300 = if (!vehicle.isOperationalPowerLimited() && var168.getEnergyStored() <= 0)
                                    1.0
                                    else
                                    var168.getEnergyStored().toDouble() / var168.getMaxEnergyStored().toDouble()
                                 break label688
                              }
                           }

                           var300 = null
                        }

                        label925: {
                           if (!vehicle.hasFixedWingLandingGear()) {
                              val gear: JsonElement = vehicle.computed().getEngineInfo().get("HasGear")
                              if ((gear == null || !gear.isJsonPrimitive() || !gear.getAsJsonPrimitive().isBoolean() || !gear.getAsBoolean())
                                 && (!isHelicopter || !Annunciator.INSTANCE.hasGearLamp$superbwarfare(vehicle))) {
                                 var302 = false
                                 break label925
                              }
                           }

                           var302 = true
                        }

                        val var303: java.lang.Double
                        if (var302) {
                           val var173: java.lang.Double = vehicle.getSynchedGearRot().toDouble()
                           val var177: Double = var173.doubleValue()
                           val hoverMode: java.lang.Double = if (!java.lang.Double.isInfinite(var177) && !java.lang.Double.isNaN(var177)) var173 else null
                           var303 = 1.0 - (if (hoverMode != null) RangesKt.coerceIn(hoverMode, 0.0, 1.0) else 0.0)
                        } else {
                           var303 = null
                        }

                        val var171: Boolean = isHelicopter && vehicle.getHoverMode()
                        val var176: java.lang.Double
                        val var179: java.lang.Double
                        if (isHelicopter) {
                           val maxHealth: Double = Math.toRadians(yaw.toDouble())
                           val ammo: Double = -Math.sin(maxHealth)
                           val sweepFraction: Double = Math.cos(maxHealth)
                           val it: Double = -Math.cos(maxHealth)
                           val itx: Double = -Math.sin(maxHealth)
                           val var52: Vec3 = vehicle.getDeltaMovement()
                           var itxx: java.lang.Double = (var52.x * ammo + var52.z * sweepFraction) * 20.0
                           var itxxx: Double = itxx.doubleValue()
                           var176 = if (!java.lang.Double.isInfinite(itxxx) && !java.lang.Double.isNaN(itxxx)) itxx else null
                           itxx = (var52.x * it + var52.z * itx) * 20.0
                           itxxx = itxx.doubleValue()
                           var179 = if (!java.lang.Double.isInfinite(itxxx) && !java.lang.Double.isNaN(itxxx)) itxx else null
                        } else {
                           var176 = null
                           var179 = null
                        }

                        val var180: Float = vehicle.getMaxHealth()
                        val var182: LocalPlayer = Minecraft.getInstance().player
                        val var181: LocalPlayer = if (var182 != null) (if (var182.getVehicle() === vehicle) var182 else null) else null
                        val var305: Int
                        if (var181 != null) {
                           val var185: Int = HighRateAmmoHud.INSTANCE.selected(vehicle, var181 as Player)
                           var305 = if (var185.intValue() >= 0) var185 else null
                        } else {
                           var305 = null
                        }

                        val var184: FixedWingSweepProfile = vehicle.fixedWingSweepProfile()
                        val var307: java.lang.Double
                        if (var184 != null) {
                           val var210: java.lang.Double = vehicle.wingSweep(partialTick).toDouble()
                           val var51: Double = var210.doubleValue()
                           val var306: java.lang.Double = if (!java.lang.Double.isInfinite(var51) && !java.lang.Double.isNaN(var51)) var210 else null
                           var307 = if (var306 != null) RangesKt.coerceIn(var306, 0.0, 1.0) else 0.0
                        } else {
                           var307 = null
                        }

                        val var308: java.lang.Double
                        if (var184 != null && var307 != null) {
                           val var191: java.lang.Double = var184.angleDegrees(var307)
                           val itx: Double = var191.doubleValue()
                           var308 = if (!java.lang.Double.isInfinite(itx) && !java.lang.Double.isNaN(itx)) var191 else null
                        } else {
                           var308 = null
                        }

                        val var309: Double = var132[0]
                        val var313: Double = var132[1]
                        var var10002: Double = Mth.positiveModulo(var132[2] + 180.0, 360.0)
                        var var201: java.lang.Double = var290
                        var var211: Double = var201.doubleValue()
                        var var192: java.lang.Double = if (!java.lang.Double.isInfinite(var211) && !java.lang.Double.isNaN(var211)) var201 else null
                        var var10003: Double = var192 ?: 0.0
                        var201 = FlightDisplayState.access$getSmoothedVs$cp()
                        var211 = var201.doubleValue()
                        val var71: Boolean = !java.lang.Double.isInfinite(var211) && !java.lang.Double.isNaN(var211)
                        var var310: Double = var309
                        var var314: Double = var313
                        var10002 = var10002
                        var10003 = var10003
                        var var10004: Double = var135
                        var var10005: Double = if ((if (var71) var201 else null) != null) if (var71) var201 else null else 0.0
                        var var10006: java.lang.Double
                        if (var144 != null) {
                           val var203: Double = var144.doubleValue()
                           val var73: Boolean = !java.lang.Double.isInfinite(var203) && !java.lang.Double.isNaN(var203)
                           var310 = var309
                           var314 = var313
                           var10002 = var10002
                           var10003 = var10003
                           var10004 = var135
                           var10006 = if (var73) var144 else null
                        } else {
                           var10006 = null
                        }

                        var var10007: java.lang.Double = var294
                        var var10008: java.lang.Double = FixedWingHudMetrics.INSTANCE.signedLiftG(var129)
                        var var10009: java.lang.Double
                        if (var157 != null) {
                           val var204: Double = var157.doubleValue()
                           val var76: Boolean = !java.lang.Double.isInfinite(var204) && !java.lang.Double.isNaN(var204)
                           var10007 = var294
                           var10009 = if (var76) var157 else null
                        } else {
                           var10009 = null
                        }

                        var var10010: java.lang.Double
                        if (var159 != null) {
                           val var205: Double = var159.doubleValue()
                           var10010 = if (!java.lang.Double.isInfinite(var205) && !java.lang.Double.isNaN(var205)) var159 else null
                        } else {
                           var10010 = null
                        }

                        var var10011: java.lang.Double
                        if (var160 != null) {
                           val var206: Double = var160.doubleValue()
                           var10011 = if (!java.lang.Double.isInfinite(var206) && !java.lang.Double.isNaN(var206)) var160 else null
                        } else {
                           var10011 = null
                        }

                        var var10012: java.lang.Double
                        var var10013: java.lang.Double
                        var var10014: java.lang.Double
                        label574: {
                           var10012 = var298
                           var10013 = var299
                           if (var300 != null) {
                              var211 = var300.doubleValue()
                              val var81: Boolean = !java.lang.Double.isInfinite(var211) && !java.lang.Double.isNaN(var211)
                              var10012 = var298
                              var10013 = var299
                              var192 = if (var81) var300 else null
                              if ((if (var81) var300 else null) != null) {
                                 var10014 = RangesKt.coerceIn(var192, 0.0, 1.0)
                                 break label574
                              }
                           }

                           var10014 = null
                        }

                        var var331: java.lang.Double
                        var var10016: Double
                        var var10017: Boolean
                        var var10018: Boolean
                        var var10019: Double
                        label551: {
                           var201 = var135 - var166.toDouble()
                           var211 = var201.doubleValue()
                           var192 = if (!java.lang.Double.isInfinite(var211) && !java.lang.Double.isNaN(var211)) var201 else null
                           var331 = if (var192 != null) RangesKt.coerceAtLeast(var192, 0.0) else null
                           var201 = Mth.wrapDegrees.toDouble()(vehicle.getYRot() - vehicle.yRotO) * 20.0
                           var211 = var201.doubleValue()
                           val var83: Boolean = !java.lang.Double.isInfinite(var211) && !java.lang.Double.isNaN(var211)
                           var311 = var310
                           var315 = var314
                           var10002 = var10002
                           var10003 = var10003
                           var10004 = var10004
                           var10005 = var10005
                           var10006 = var10006
                           var10007 = var10007
                           var10008 = var10008
                           var10009 = var10009
                           var10010 = var10010
                           var10011 = var10011
                           var10012 = var10012
                           var10013 = var10013
                           var10014 = var10014
                           var331 = var331
                           var10016 = if ((if (var83) var201 else null) != null) if (var83) var201 else null else 0.0
                           var10017 = var295
                           var10018 = var164 != null && var164.getAfterburnerActive()
                           if (var164 != null) {
                              val var227: java.lang.Double = var164.getAirbrake().toDouble()
                              val var231: Double = var227.doubleValue()
                              val var87: Boolean = !java.lang.Double.isInfinite(var231) && !java.lang.Double.isNaN(var231)
                              var311 = var310
                              var315 = var314
                              var10002 = var10002
                              var10003 = var10003
                              var10004 = var10004
                              var10005 = var10005
                              var10006 = var10006
                              var10007 = var10007
                              var10008 = var10008
                              var10009 = var10009
                              var10010 = var10010
                              var10011 = var10011
                              var10012 = var10012
                              var10013 = var10013
                              var10014 = var10014
                              var331 = var331
                              var10017 = var295
                              val var221: java.lang.Double = if (var87) var227 else null
                              if ((if (var87) var227 else null) != null) {
                                 var10019 = RangesKt.coerceIn(var221, 0.0, 1.0)
                                 break label551
                              }
                           }

                           var10019 = 0.0
                        }

                        return FlightDisplayState(
                           var311,
                           var315,
                           var10002,
                           var10003,
                           var10004,
                           var10005,
                           var10006,
                           var10007,
                           var10008,
                           var10009,
                           var10010,
                           var10011,
                           var10012,
                           var10013,
                           var10014,
                           var331,
                           var10016,
                           var10017,
                           var10018,
                           var10019,
                           var303,
                           if (AircraftDamageSections.segmented(vehicle))
                              AircraftDamageSections.weakestFuselage(vehicle)
                              else
                              (if (var180 > 0.0F) RangesKt.coerceIn((double)(vehicle.getHealth() / var180), 0.0, 1.0) else 1.0),
                           var165.getDayTime() % 24000L,
                           var305,
                           new double[]{yaw, var130, var131},
                           var307,
                           var308,
                           var184 != null && vehicle.isWingSweepSwept(),
                           isHelicopter,
                           var171,
                           var179,
                           var176
                        )
                     } else {
                        return null
                     }
                  }
               } else {
                  return null
               }
            } else {
               return null
            }
         }
      }

      public fun orientation(yaw: Double, pitch: Double, roll: Double): Quaterniond {
         val var10000: Quaterniond = Quaterniond().rotateY(Math.toRadians(-yaw)).rotateX(Math.toRadians(pitch)).rotateZ(Math.toRadians(roll))
         return var10000
      }

      internal fun attitude(yaw: Double, pitch: Double, roll: Double): DoubleArray {
         val q: Quaterniond = this.orientation(yaw, pitch, roll)
         val forward: Vector3d = q.transform(Vector3d(0.0, 0.0, 1.0))
         val left: Vector3d = q.transform(Vector3d(1.0, 0.0, 0.0))
         val up: Vector3d = q.transform(Vector3d(0.0, 1.0, 0.0))
         val pitchUp: Double = Math.toDegrees(Math.asin(RangesKt.coerceIn(forward.y, -1.0, 1.0)))
         val vertical: Boolean = Math.abs(forward.y) > 0.9995
         return new double[]{
            pitchUp, if (vertical) roll else Math.toDegrees(Math.atan2(left.y, up.y)), if (vertical) yaw else Math.toDegrees(Math.atan2(-forward.x, forward.z))
         }
      }
   }
}
