package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.UUID
import kotlin.jvm.functions.Function1
import net.minecraft.core.RegistryAccess
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

public class SodayoPickUpTowEntity(type: EntityType<SodayoPickUpTowEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public override fun getDamageModifier(): DamageModifier {
      return super.getDamageModifier().custom(SodayoPickUpTowEntity::getDamageModifier$lambda$0)
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.decoyInputDown()) {
         this.horn()
      }
   }

   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (!result.isAccepted()) {
         return result
      } else {
         val barrelVector: Vec3 = this.getBarrelVector(1.0F)
         val pos: Vec3 = this.getShootPos(living as Entity, 1.0F).add(barrelVector.scale(-0.5))

         for (Entity entity : this.level()
            .getEntities(
               EntityTypeTest.forClass(Entity.class),
               AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0)),
               SodayoPickUpTowEntity::vehicleShootResult$lambda$2
            )) {
            val var10001: RegistryAccess = entity.level().registryAccess()
            entity.hurt(ModDamageTypes.causeBurnDamage(var10001, living as Entity), 30.toFloat() - 2.toFloat() * entity.distanceTo(this))
            val force: Double = 4 - 0.7 * entity.distanceTo(this)
            entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
         }

         val var12: Level = this.level()
         if (var12 is ServerLevel) {
            val var10000: Vec3 = VectorToolKt.unaryMinus(barrelVector)
            ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, var12 as ServerLevel, this)
            ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, var12 as ServerLevel, this)
         }

         return result
      }
   }

   @JvmStatic
   fun `getDamageModifier$lambda$0`(`this$0`: SodayoPickUpTowEntity, source: DamageSource, damage: Float): Float {
      return `this$0`.getSourceAngle(source, 0.25F) * damage
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$1`(`this$0`: SodayoPickUpTowEntity, target: Entity): Boolean {
      return target != `this$0` && target != `this$0`.getFirstPassenger() && target.getVehicle() == null
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$2`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }
}
