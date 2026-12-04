package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

public class SodayoPickUpEntity(type: EntityType<SodayoPickUpEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(SodayoPickUpEntity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: SodayoPickUpEntity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.25F) * damage
   }
}
