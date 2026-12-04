package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public class Hpj11Entity(type: EntityType<Hpj11Entity>, world: Level) : AutoAimableEntity(type, world) {
   public final var barrelRoll: Float
      internal set

   public final var prevBarrelRoll: Float
      internal set

   private final var barrelSpinSpeed: Float

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.level().isClientSide) {
         val var10000: GunData = this.getGunData(0, 0)
         this.barrelSpinSpeed = if ((if (var10000 != null && var10000.shootTimer != null) var10000.shootTimer.get() else 0) > 0)
            Math.min(this.barrelSpinSpeed + 0.2857143F, 1.0F)
            else
            Math.max(this.barrelSpinSpeed - 0.055555556F, 0.0F)
         this.prevBarrelRoll = this.barrelRoll
         this.barrelRoll = this.barrelRoll + 0.42F * this.barrelSpinSpeed
         if (this.barrelRoll > (Math.PI * 2).toFloat()) {
            this.barrelRoll -= (Math.PI * 2).toFloat()
            this.prevBarrelRoll -= (Math.PI * 2).toFloat()
         }
      }
   }

   private companion object {
      public const val BARREL_SPIN_PER_TICK: Float
      public const val SPIN_UP_TICKS: Float
      public const val SPIN_DOWN_TICKS: Float
      public const val FULL_TURN: Float
   }
}
