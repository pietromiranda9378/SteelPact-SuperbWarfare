package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.entity.ControllerBuilder
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.tools.ParticleTool
import java.util.UUID
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.core.object.PlayState

public class Ju87Entity(type: EntityType<Ju87Entity>, world: Level) : GeoVehicleEntity(type, world) {
   public open var turretYRot: Float = 180.0F
      internal final set

   public open var turretYRotO: Float = 180.0F
      internal final set

   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val level: Level = if (living != null) living.level() else null
      val pos: Vec3 = if (level is ServerLevel && living == this.getFirstPassenger() && this.getWeaponIndex(0) == 0)
         this.getShootPos(living as Entity, 1.0F)
         else
         null
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (result.isAccepted() && level is ServerLevel && pos != null) {
         val var10000: ServerLevel = level as ServerLevel
         val var10001: SimpleParticleType = ParticleTypes.CLOUD
         ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.0, true)
      }

      return result
   }

   public override fun registerControllers(data: ControllerRegistrar) {
      val var4: ControllerBuilder = ControllerBuilder(this as GeoAnimatable, data)
      ControllerBuilder.invoke$default(var4, "machineGun", 0, Ju87Entity::registerControllers$lambda$1$lambda$0, 1, null)
   }

   @JvmStatic
   fun `registerControllers$lambda$1$lambda$0`(`this$0`: Ju87Entity, `$this_buildControllers`: ControllerBuilder, `$this$invoke`: AnimationState): PlayState {
      return if (`this$0`.getShootAnimationTimer(1, 0) > 0)
         `$this_buildControllers`.thenPlay(`$this$invoke`, "animation.mg_17.fire")
         else
         `$this_buildControllers`.thenLoop(`$this$invoke`, "animation.mg_17.idle")
   }
}
