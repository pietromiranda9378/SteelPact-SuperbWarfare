package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.entity.ControllerBuilder
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.tools.ParticleTool
import java.util.UUID
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.core.object.PlayState

public class M1A2Entity(type: EntityType<M1A2Entity>, world: Level) : GeoVehicleEntity(type, world) {
   public open val customTurretMinPitch: Float
      public open get() {
         return if (Mth.abs(this.getTurretYRot()) > 135.0F) RangesKt.coerceAtMost((Mth.abs(this.getTurretYRot()) - 135.toFloat()) * 0.4F, 7.0F) else 0.0F
      }


   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(M1A2Entity::getDamageModifier$lambda$0)
   }

   public override fun registerControllers(data: ControllerRegistrar) {
      val var4: ControllerBuilder = ControllerBuilder(this as GeoAnimatable, data)
      ControllerBuilder.invoke$default(var4, "cannon", 0, M1A2Entity::registerControllers$lambda$4$lambda$1, 1, null)
      ControllerBuilder.invoke$default(var4, "coax", 0, M1A2Entity::registerControllers$lambda$4$lambda$2, 1, null)
      ControllerBuilder.invoke$default(var4, "passengerWeaponStation", 0, M1A2Entity::registerControllers$lambda$4$lambda$3, 1, null)
   }

   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val level: Level = if (living != null) living.level() else null
      val emitMuzzle: Boolean = level is ServerLevel && living == this.getFirstPassenger() && this.getWeaponIndex(0) == 0
      val direction: Vec3 = if (emitMuzzle) this.getShootVec(living as Entity, 1.0F) else null
      val position: Vec3 = if (emitMuzzle) this.getShootPos(living as Entity, 1.0F) else null
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (result.isAccepted() && level is ServerLevel && direction != null && position != null) {
         ParticleTool.spawnBigCannonMuzzleParticles(direction, position, level as ServerLevel, this)
      }

      return result
   }

   public override fun getTurretMaxHealth(): Float {
      return 100.0F
   }

   public override fun getWheelMaxHealth(): Float {
      return 100.0F
   }

   public override fun getEngineMaxHealth(): Float {
      return 150.0F
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: M1A2Entity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.3F) * damage
   }

   @JvmStatic
   fun `registerControllers$lambda$4$lambda$1`(`this$0`: M1A2Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(0, 0) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.t_90a.fire")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.t_90a.idle")
   }

   @JvmStatic
   fun `registerControllers$lambda$4$lambda$2`(`this$0`: M1A2Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(0, 1) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.t_90a.fire_coax")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.t_90a.idle_coax")
   }

   @JvmStatic
   fun `registerControllers$lambda$4$lambda$3`(`this$0`: M1A2Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(1, 0) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.t_90a.fire_weapon_station")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.t_90a.idle_weapon_station")
   }
}
