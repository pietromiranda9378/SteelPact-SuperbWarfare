package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.ControllerBuilder
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.core.object.PlayState

public class Plz05Entity(type: EntityType<Plz05Entity>, world: Level) : ArtilleryEntity(type, world) {
   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(Plz05Entity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.getNthEntity(this.getTurretControllerIndex()) == null) {
         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007) {
            this.setShootVec(this.getViewVec(this, 1.0F).toVector3f())
            if (VectorToolKt.angleTo(VectorToolKt.toVec3(this.getShootVec()), this.getShootVec("Main", 1.0F)) < 0.1) {
               this.setLockTurret(true)
            }
         }
      } else {
         this.setLockTurret(false)
      }
   }

   public override fun registerControllers(data: ControllerRegistrar) {
      val var4: ControllerBuilder = ControllerBuilder(this as GeoAnimatable, data)
      ControllerBuilder.invoke$default(var4, "shoot", 0, Plz05Entity::registerControllers$lambda$3$lambda$1, 1, null)
      var4.invoke("lockTurret", 10, Plz05Entity::registerControllers$lambda$3$lambda$2)
   }

   public override fun canBind(): Boolean {
      return true
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: Plz05Entity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.3F) * damage
   }

   @JvmStatic
   fun `registerControllers$lambda$3$lambda$1`(`this$0`: Plz05Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(1, 0) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.plz_05.shoot")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.plz_05.idle")
   }

   @JvmStatic
   fun `registerControllers$lambda$3$lambda$2`(`this$0`: Plz05Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getLockTurret())
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.plz_05.lock_turret")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.plz_05.idle")
   }
}
