package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.ControllerBuilder
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.core.object.PlayState

public class SodayoPickUpHmgEntity(type: EntityType<SodayoPickUpHmgEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(SodayoPickUpHmgEntity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }

   public override fun registerControllers(data: ControllerRegistrar) {
      val var4: ControllerBuilder = ControllerBuilder(this as GeoAnimatable, data)
      ControllerBuilder.invoke$default(var4, "machineGun", 0, SodayoPickUpHmgEntity::registerControllers$lambda$2$lambda$1, 1, null)
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: SodayoPickUpHmgEntity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.25F) * damage
   }

   @JvmStatic
   fun `registerControllers$lambda$2$lambda$1`(`this$0`: SodayoPickUpHmgEntity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(2, 0) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.hmg.fire")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.hmg.idle")
   }
}
