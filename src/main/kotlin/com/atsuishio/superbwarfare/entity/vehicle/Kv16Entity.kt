package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.weapon.ShotResult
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

public class Kv16Entity(type: EntityType<Kv16Entity>, world: Level) : GeoVehicleEntity(type, world) {
   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val level: Level = if (living != null) living.level() else null
      val pos: Vec3 = if (level is ServerLevel) this.getShootPos(living as Entity, 1.0F) else null
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (result.isAccepted() && level is ServerLevel && pos != null) {
         val var10000: ServerLevel = level as ServerLevel
         val var10001: SimpleParticleType = ParticleTypes.CLOUD
         ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.002, true)
      }

      return result
   }
}
