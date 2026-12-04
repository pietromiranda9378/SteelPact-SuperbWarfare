package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.api.vehicle.flight.BaseHelicopterPower
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterLevers
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID
import java.util.WeakHashMap
import net.minecraft.world.entity.Entity

public object BaseHelicopterLevers {
   private final val states: WeakHashMap<VehicleEntity, com.atsuishio.superbwarfare.entity.vehicle.utils.BaseHelicopterLevers.State> = WeakHashMap()

   private fun state(vehicle: VehicleEntity): com.atsuishio.superbwarfare.entity.vehicle.utils.BaseHelicopterLevers.State {
      if (vehicle.level().isClientSide) {
         throw IllegalStateException("Base helicopter levers are server side".toString())
      } else {
         val `$this$getOrPut$iv`: java.util.Map = states
         val `value$iv`: Any = states.get(vehicle)
         val var10000: Any
         if (`value$iv` == null) {
            val var8: Any = BaseHelicopterLevers.State()
            `$this$getOrPut$iv`.put(vehicle, var8)
            var10000 = var8
         } else {
            var10000 = `value$iv`
         }

         return var10000 as BaseHelicopterLevers.State
      }
   }

   @JvmStatic
   public fun move(vehicle: VehicleEntity, pilot: Entity): Double {
      val state: BaseHelicopterLevers.State = INSTANCE.state(vehicle)
      val tick: Long = vehicle.level().getGameTime()
      if (!(state.getPilot() == pilot.getUUID()) || state.getLastTick() != tick - 1L) {
         if (vehicle.onGround()) {
            state.getLevers().parkOnTheGround()
         } else {
            state.getLevers().takeOverInTheAir()
         }

         state.setPilot(pilot.getUUID())
      }

      state.setLastTick(tick)
      state.getLevers().move(vehicle.downInputDown(), vehicle.sprintInputDown(), vehicle.forwardInputDown(), vehicle.backInputDown())
      return state.getLevers().throttle()
   }

   @JvmStatic
   public fun power(vehicle: VehicleEntity, engineInfo: Helicopter, power: Float): Float {
      val levers: HelicopterLevers = INSTANCE.state(vehicle).getLevers()
      return BaseHelicopterPower.step.toFloat()(
         power.toDouble(),
         BaseHelicopterPower.target(
            levers.throttle(),
            levers.collective(),
            vehicle.onGround(),
            engineInfo.getLiftSpeed().toDouble(),
            vehicle.computed().getGravity(),
            vehicle.getUpVec(1.0F).y
         ),
         engineInfo.getIncrement().toDouble(),
         engineInfo.getDecrement().toDouble()
      )
   }

   @JvmStatic
   public fun levers(vehicle: VehicleEntity): HelicopterLevers? {
      val var10000: BaseHelicopterLevers.State = states.get(vehicle)
      return if (var10000 != null) var10000.getLevers() else null
   }

   private class State {
      public final val levers: HelicopterLevers = HelicopterLevers()

      public final var pilot: UUID?
         internal set

      public final var lastTick: Long = java.lang.Long.MIN_VALUE
         internal set
   }
}
