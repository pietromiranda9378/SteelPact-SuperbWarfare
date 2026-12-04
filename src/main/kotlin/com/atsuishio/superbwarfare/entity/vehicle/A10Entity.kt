package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.init.ModParticleTypes
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public class A10Entity(type: EntityType<A10Entity>, world: Level) : GeoVehicleEntity(type, world) {
   public final var barrelRoll: Float
      internal set

   public final var prevBarrelRoll: Float
      internal set

   private final var barrelSpinSpeed: Float

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.level().isClientSide) {
         var var10000: GunData = this.getGunData("Cannon")
         if (var10000 == null) {
            var10000 = this.getGunData(0, 0)
         }

         this.barrelSpinSpeed = if ((if (var10000 != null && var10000.shootTimer != null) var10000.shootTimer.get() else 0) > 0)
            Math.min(this.barrelSpinSpeed + 0.2857143F, 1.0F)
            else
            Math.max(this.barrelSpinSpeed - 0.055555556F, 0.0F)
         this.prevBarrelRoll = this.barrelRoll
         this.barrelRoll = this.barrelRoll + 0.62F * this.barrelSpinSpeed
         if (this.barrelRoll > (Math.PI * 2).toFloat()) {
            this.barrelRoll -= (Math.PI * 2).toFloat()
            this.prevBarrelRoll -= (Math.PI * 2).toFloat()
         }
      }
   }

   public override fun onEngine1Damaged(pos: Vec3) {
      if (this.level().isClientSide) {
         val random: Float = 2 * (this.random.nextFloat() - 0.5F)
         var var10001: Any = ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001 as ParticleOptions
         var var10004: Level = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 5)
         var10001 = ParticleTypes.LARGE_SMOKE
         var10001 = var10001 as ParticleOptions
         var10004 = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1)
         var10001 = CustomCloudOption(1.0F, 0.25F, 0.0F, (240 + 40 * random).toInt(), 2.5F + 0.5F * random, -0.07F, true, true)
         var10004 = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 1.5F, 1)
      }
   }

   public override fun onEngine2Damaged(pos: Vec3) {
      if (this.level().isClientSide) {
         val random: Float = 2 * (this.random.nextFloat() - 0.5F)
         var var10001: Any = ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001 as ParticleOptions
         var var10004: Level = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 5)
         var10001 = ParticleTypes.LARGE_SMOKE
         var10001 = var10001 as ParticleOptions
         var10004 = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1)
         var10001 = CustomCloudOption(1.0F, 0.25F, 0.0F, (240 + 40 * random).toInt(), 2.5F + 0.5F * random, -0.07F, true, true)
         var10004 = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 1.5F, 1)
      }
   }

   private companion object {
      public const val BARREL_SPIN_PER_TICK: Float
      public const val SPIN_UP_TICKS: Float
      public const val SPIN_DOWN_TICKS: Float
      public const val FULL_TURN: Float
   }
}
