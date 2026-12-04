package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public class LavAdEntity(type: EntityType<LavAdEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public final var barrelSpin: Float
      internal set

   public final var barrelSpinO: Float
      internal set

   private final var barrelSpinSpeed: Float

   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(LavAdEntity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.level().isClientSide) {
         val var10000: GunData = this.getGunData(0, 0)
         this.barrelSpinSpeed = if ((if (var10000 != null && var10000.shootTimer != null) var10000.shootTimer.get() else 0) > 0)
            Math.min(this.barrelSpinSpeed + 0.25F, 1.0F)
            else
            Math.max(this.barrelSpinSpeed - 0.06F, 0.0F)
         this.barrelSpinO = this.barrelSpin
         this.barrelSpin = this.barrelSpin + 0.8F * this.barrelSpinSpeed
         if (this.barrelSpin > (Math.PI * 2).toFloat()) {
            this.barrelSpin -= (Math.PI * 2).toFloat()
            this.barrelSpinO -= (Math.PI * 2).toFloat()
         }
      }
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: LavAdEntity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.15F) * damage
   }

   private companion object {
      public const val BARREL_SPIN_PER_TICK: Float
      public const val FULL_TURN: Float
   }
}
