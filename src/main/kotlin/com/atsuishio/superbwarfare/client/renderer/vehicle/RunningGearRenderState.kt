package com.atsuishio.superbwarfare.client.renderer.vehicle

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.util.Mth

@Serializable
public data class RunningGearRenderState(leftWheelRotation: Float,
   rightWheelRotation: Float,
   leftTrackPhase: Float,
   rightTrackPhase: Float,
   rudderRotation: Float,
   trackAnimationLength: Int
) {
   public final val leftWheelRotation: Float
   public final val rightWheelRotation: Float
   public final val leftTrackPhase: Float
   public final val rightTrackPhase: Float
   public final val rudderRotation: Float
   public final val trackAnimationLength: Int

   init {
      this.leftWheelRotation = leftWheelRotation
      this.rightWheelRotation = rightWheelRotation
      this.leftTrackPhase = leftTrackPhase
      this.rightTrackPhase = rightTrackPhase
      this.rudderRotation = rudderRotation
      this.trackAnimationLength = trackAnimationLength
   }

   public operator fun component1(): Float {
      return this.leftWheelRotation
   }

   public operator fun component2(): Float {
      return this.rightWheelRotation
   }

   public operator fun component3(): Float {
      return this.leftTrackPhase
   }

   public operator fun component4(): Float {
      return this.rightTrackPhase
   }

   public operator fun component5(): Float {
      return this.rudderRotation
   }

   public operator fun component6(): Int {
      return this.trackAnimationLength
   }

   public fun copy(
      leftWheelRotation: Float = this.leftWheelRotation,
      rightWheelRotation: Float = this.rightWheelRotation,
      leftTrackPhase: Float = this.leftTrackPhase,
      rightTrackPhase: Float = this.rightTrackPhase,
      rudderRotation: Float = this.rudderRotation,
      trackAnimationLength: Int = this.trackAnimationLength
   ): RunningGearRenderState {
      return RunningGearRenderState(leftWheelRotation, rightWheelRotation, leftTrackPhase, rightTrackPhase, rudderRotation, trackAnimationLength)
   }

   public override fun toString(): String {
      return "RunningGearRenderState(leftWheelRotation=${this.leftWheelRotation}, rightWheelRotation=${this.rightWheelRotation}, leftTrackPhase=${this.leftTrackPhase}, rightTrackPhase=${this.rightTrackPhase}, rudderRotation=${this.rudderRotation}, trackAnimationLength=${this.trackAnimationLength})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (java.lang.Float.hashCode(this.leftWheelRotation) * 31 + java.lang.Float.hashCode(this.rightWheelRotation)) * 31
                                    + java.lang.Float.hashCode(this.leftTrackPhase)
                              )
                              * 31
                           + java.lang.Float.hashCode(this.rightTrackPhase)
                     )
                     * 31
                  + java.lang.Float.hashCode(this.rudderRotation)
            )
            * 31
         + Integer.hashCode(this.trackAnimationLength)
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is RunningGearRenderState) {
         return false
      } else {
         val var2: RunningGearRenderState = other as RunningGearRenderState
         if (java.lang.Float.compare(this.leftWheelRotation, (other as RunningGearRenderState).leftWheelRotation) != 0) {
            return false
         } else if (java.lang.Float.compare(this.rightWheelRotation, var2.rightWheelRotation) != 0) {
            return false
         } else if (java.lang.Float.compare(this.leftTrackPhase, var2.leftTrackPhase) != 0) {
            return false
         } else if (java.lang.Float.compare(this.rightTrackPhase, var2.rightTrackPhase) != 0) {
            return false
         } else if (java.lang.Float.compare(this.rudderRotation, var2.rudderRotation) != 0) {
            return false
         } else {
            return this.trackAnimationLength == var2.trackAnimationLength
         }
      }
   }

   public companion object {
      public fun capture(vehicle: VehicleEntity, partialTick: Float): RunningGearRenderState {
         val var10000: FarVehiclePresentation = FarVehicleCopies.frame(vehicle)
         return if (var10000 != null)
            var10000.getSnapshot().getRunningGear()
            else
            RunningGearRenderState(
               Mth.lerp(partialTick, vehicle.getLeftWheelRotO(), vehicle.getLeftWheelRot()),
               Mth.lerp(partialTick, vehicle.getRightWheelRotO(), vehicle.getRightWheelRot()),
               Mth.lerp(partialTick, vehicle.getLeftTrackO(), vehicle.getLeftTrack()),
               Mth.lerp(partialTick, vehicle.getRightTrackO(), vehicle.getRightTrack()),
               Mth.lerp(partialTick, vehicle.getRudderRotO(), vehicle.getRudderRot()),
               vehicle.getTrackAnimationLength()
            )
      }

      public fun serializer(): KSerializer<RunningGearRenderState> {
         return RunningGearRenderState.$serializer.INSTANCE as KSerializer<RunningGearRenderState>
      }
   }
}
