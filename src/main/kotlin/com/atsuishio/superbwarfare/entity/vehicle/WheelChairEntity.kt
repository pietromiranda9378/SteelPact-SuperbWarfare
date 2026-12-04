package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.advancement.CriteriaRegister
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.WaterAnimal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Math

public open class WheelChairEntity(type: EntityType<WheelChairEntity>, level: Level) : GeoVehicleEntity(type, level) {
   public open fun playerTouch(pPlayer: Player) {
      if (!(this.position().distanceTo(pPlayer.position()) > 1.4) && (pPlayer != this.getFirstPassenger() || !(pPlayer.position().y > this.position().y))) {
         if (!this.level().isClientSide && pPlayer.getY() < this.getY() + this.getBbHeight() && pPlayer.getY() + pPlayer.getBbHeight() > this.getY()) {
            val var10001: Vec3 = this.getDeltaMovement()
               .add(
                  Vec3(pPlayer.position().vectorTo(this.position()).toVector3f())
                     .scale(
                        0.5
                           * Math.min((double)(pPlayer.getBbWidth() * pPlayer.getBbHeight()) / (double)(this.getBbWidth() * this.getBbHeight()), 2.0)
                           * pPlayer.getDeltaMovement().length()
                     )
               )
            this.setDeltaMovement(var10001)
            this.setYRot(pPlayer.getYHeadRot())
         }
      }
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      this.attractEntity()
   }

   public open fun hasEnoughSpaceFor(pEntity: Entity): Boolean {
      return pEntity.getBbWidth() < this.getBbWidth()
   }

   public open fun attractEntity() {
      val list: java.util.List = this.level().getEntities(this, this.getBoundingBox().inflate(0.2, -0.01, 0.2))
      if (!list.isEmpty()) {
         val flag: Boolean = !this.level().isClientSide && this.getControllingPassenger() !is Player

         for (Entity entity : list) {
            if (!entity.hasPassenger(this) && flag && !entity.isPassenger()) {
               if (this.hasEnoughSpaceFor(entity) && (entity is LivingEntity || entity is MortarEntity) && entity !is WaterAnimal && entity !is Player) {
                  entity.startRiding(this)
               }
            }
         }
      }
   }

   protected override fun addPassenger(pPassenger: Entity) {
      super.addPassenger(pPassenger)
      if (pPassenger is ServerPlayer
         && (
            (pPassenger as ServerPlayer).getMainHandItem().getItem() == ModItems.ELECTRIC_BATON.get()
               || (pPassenger as ServerPlayer).getOffhandItem().getItem() == ModItems.ELECTRIC_BATON.get()
         )) {
         CriteriaRegister.INSTANCE.getOTTO_SPRINT().trigger(pPassenger as ServerPlayer)
      }
   }

   public override fun bounceHorizontal(direction: Direction) {
      for (Entity entity : this.getPassengers()) {
         if (entity != null && this.level() is ServerLevel) {
            entity.stopRiding()
            val speed: Double = this.getDeltaMovementO().length()
            if (speed > 0.4) {
               Mod.Companion.queueServerWork(1, WheelChairEntity::bounceHorizontal$lambda$0)
            }
         }
      }

      super.bounceHorizontal(direction)
   }

   @JvmStatic
   fun `bounceHorizontal$lambda$0`(`$entity`: Entity, `$dir`: Vec3, `$speed`: Double) {
      if (`$entity` is Player && (`$entity` as Player).level().isClientSide) {
         (`$entity` as Player).setDeltaMovement(`$dir`.normalize().scale(`$speed`))
      } else {
         `$entity`.setDeltaMovement(`$dir`.normalize().scale(`$speed`))
      }
   }
}
