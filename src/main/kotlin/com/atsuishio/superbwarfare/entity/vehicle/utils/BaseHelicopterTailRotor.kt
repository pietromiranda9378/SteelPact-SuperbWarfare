package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.api.vehicle.flight.TailRotorYaw
import com.atsuishio.superbwarfare.api.vehicle.flight.TailRotorYaw.Spec
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.WeakHashMap
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.phys.Vec3

public object BaseHelicopterTailRotor {
   public const val PEDAL_DEGREES_PER_TICK: Double = 2.0
   public const val RESPONSE_SECONDS: Double = 0.5
   public const val AT_SPEED_RATE_SHARE: Double = 0.35
   public const val FULL_SPEED_MPS: Double = 40.0
   public const val SLIP_MIN_MPS: Double = 1.0
   private final val TORQUE_SENSE: Map<String, Int> = MapsKt.mapOf(new Pair[]{TuplesKt.to("superbwarfare:ah_6", 1), TuplesKt.to("superbwarfare:mi_28", -1)})
   private final val states: WeakHashMap<VehicleEntity, com.atsuishio.superbwarfare.entity.vehicle.utils.BaseHelicopterTailRotor.State> = WeakHashMap()

   @JvmStatic
   public fun spec(typeId: String, yawSpeed: Float): Spec {
      val var10000: Int = TORQUE_SENSE.get(typeId)
      if (var10000 == null) {
         throw IllegalStateException("Base helicopter $typeId has no main rotor sense in BaseHelicopterTailRotor: its tail rotor cannot be modelled")
      } else {
         val sense: Int = var10000
         if (java.lang.Float.isInfinite(yawSpeed) || java.lang.Float.isNaN(yawSpeed) || !(yawSpeed > 0.0F)) {
            throw IllegalArgumentException(("Base helicopter $typeId: YawSpeed $yawSpeed is not above 0").toString())
         } else {
            return TailRotorYaw.Spec(40.0 * yawSpeed / 0.5, 40.0 * yawSpeed, 0.35, sense)
         }
      }
   }

   @JvmStatic
   public fun step(vehicle: VehicleEntity, engineInfo: Helicopter, direction: Int, tailLost: Boolean): Float {
      if (-1 > direction || direction >= 2) {
         throw IllegalArgumentException(("Helicopter pedal direction $direction is not -1, 0 or 1").toString())
      } else {
         var var10000: java.lang.String = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString()
         val tail: java.util.Map = states
         val `value$iv`: Any = states.get(vehicle)
         if (`value$iv` == null) {
            val vx: Any = BaseHelicopterTailRotor.State(TailRotorYaw(spec(var10000, engineInfo.getYawSpeed())))
            tail.put(vehicle, vx)
            var10000 = (java.lang.String)vx
         } else {
            var10000 = (java.lang.String)`value$iv`
         }

         val state: BaseHelicopterTailRotor.State = var10000 as BaseHelicopterTailRotor.State
         val var25: TailRotorYaw = (var10000 as BaseHelicopterTailRotor.State).getTail()
         val var26: Long = vehicle.level().getGameTime()
         if (state.getLastTick() != var26 - 1L) {
            var25.reset()
         }

         state.setLastTick(var26)
         val var27: Vec3 = vehicle.getDeltaMovement()
         val var28: Double = var27.x * 20.0
         val vz: Double = var27.z * 20.0
         val yaw: Double = Math.toRadians(vehicle.getYRot().toDouble())
         val forward: Double = var28 * -Math.sin(yaw) + vz * Math.cos(yaw)
         val side: Double = var28 * -Math.cos(yaw) + vz * -Math.sin(yaw)
         return (float)(
            var25.step(
                  direction.toDouble(),
                  TailRotorYaw.Air(
                     RangesKt.coerceIn(vehicle.getSynchedPropellerRot().toDouble() / 0.12, 0.0, 1.0),
                     if (tailLost) 0.0 else 1.0,
                     vehicle.onGround(),
                     RangesKt.coerceIn(forward / 40.0, 0.0, 1.0),
                     if (Math.hypot(forward, side) > 1.0) Math.toDegrees(Math.atan2(side, forward)) else 0.0,
                     0.0
                  ),
                  0.05
               )
               * 0.05
         )
      }
   }

   private class State(tail: TailRotorYaw) {
      public final val tail: TailRotorYaw

      public final var lastTick: Long
         internal set

      init {
         this.tail = tail
         this.lastTick = java.lang.Long.MIN_VALUE
      }
   }
}
