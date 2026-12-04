package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftCombatEffects
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.destruction.TurretEjectionPolicy
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import org.joml.Quaterniond

internal class VehicleDestructionLifecycleService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   public final var activeContext: VehicleDestructionContext?
      internal set

   private final var farDeathPublished: Boolean

   private final val aircraft: Boolean
      private final get() {
         return this.vehicle.getVehicleType() === VehicleType.AIRPLANE || this.vehicle.getVehicleType() === VehicleType.HELICOPTER
      }


   init {
      this.vehicle = vehicle
   }

   private fun publishFarDeath() {
      if (!this.farDeathPublished && !this.vehicle.level().isClientSide) {
         this.farDeathPublished = true
         if (this.vehicle.getAircraftWreckStart() < 0L) {
            this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime())
         }

         if (this.getAircraft()) {
            AircraftCombatEffects.aircraftBreakup(this.vehicle)
         } else if (this.vehicle.computed().getDestroyInfo().getDeathBurst() && this.vehicle.computed().getDeathChargeKg() <= 0.0) {
            ExplosionBurstMessage.Companion.sendFarDeath(this.vehicle)
         }
      }
   }

   public fun tickAfterVanilla() {
      val wasWreckAtTickStart: Boolean = this.vehicle.isWreck()
      if (!this.vehicle.level().isClientSide
         && !this.vehicle.isWreck()
         && AircraftWreckBreakup.mask(this.vehicle) != 0
         && (
            this.vehicle.isInFluidType()
               || this.vehicle.hasRecentFixedWingWorldContact() && this.vehicle.level().getGameTime() - this.vehicle.getAircraftWreckStart() >= 10L
         )) {
         this.vehicle.setCrash(true)
         val var10000: RegistryAccess = this.vehicle.level().registryAccess()
         val var10001: Entity = this.vehicle
         var var10002: Entity = this.vehicle.getLastDriver()
         if (var10002 == null) {
            var10002 = this.vehicle
         }

         this.vehicle
            .applyResolvedDamage(
               ResolvedVehicleDamageRequest(
                  ModDamageTypes.causeVehicleStrikeDamage(var10000, var10001, var10002),
                  this.vehicle.getMaxHealth(),
                  ResolvedVehicleModulePolicy.SKIP_NATIVE,
                  null,
                  false,
                  true,
                  24,
                  null
               )
            )
      }

      if (this.vehicle.level() is ServerLevel && this.vehicle.getHealth() <= 0.0F && !this.vehicle.isWreck()) {
         this.publishFarDeath()
         this.vehicle.setWreck(true)
         this.vehicle.destroy()
      }

      if (this.vehicle.isWreck()) {
         if (!this.vehicle.level().isClientSide && this.vehicle.getAircraftWreckStart() < 0L) {
            this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime())
         }

         val var7: Int = this.vehicle.computed().getDestroyInfo().getWreckLifetimeTicks()
         if (!this.vehicle.level().isClientSide
            && this.vehicle.level().getGameTime() - this.vehicle.getAircraftWreckStart() >= (if (var7 > 0 && !this.getAircraft()) var7 else 400L)) {
            this.vehicle.discard()
            this.vehicle.generateWreckageLoot()
         } else {
            if (this.getAircraft()) {
               AircraftWreckBreakup.INSTANCE.update(this.vehicle)
            }

            val aircraft: Boolean = this.vehicle.getVehicleType() === VehicleType.AIRPLANE || this.vehicle.getVehicleType() === VehicleType.HELICOPTER
            if (aircraft
               && (
                  this.vehicle.onGround()
                     || this.vehicle.isInFluidType()
                     || this.vehicle.hasRecentFixedWingWorldContact()
                     || this.vehicle.getAircraftWreckImpactTime() >= 0L
               )
               && !this.vehicle.getSympatheticDetonated()) {
               this.vehicle.setSympatheticDetonated(true)
               val wreckPopKg: DestroyInfo = this.vehicle.computed().getDestroyInfo()
               if (wreckPopKg.getExplodePassengers()) {
                  if (this.vehicle.getCrash() && wreckPopKg.getCrashPassengers()) {
                     this.vehicle.invokeCrashPassengers$superbwarfare()
                  } else {
                     this.vehicle.invokeExplodePassengers$superbwarfare()
                  }
               }

               this.vehicle.vehicleExplosion(wreckPopKg)
               this.vehicle.ejectPassengers()
            }

            if ((wasWreckAtTickStart || aircraft)
               && this.vehicle.getHealth() <= -this.vehicle.getMaxHealth()
               && (!aircraft || this.vehicle.getSympatheticDetonated())) {
               this.vehicle.discard()
               if (!this.vehicle.computed().getDestroyInfo().getDeathBurst()) {
                  this.vehicle.generateWreckageLoot()
                  return
               }

               this.vehicle
                  .createCustomExplosion()
                  .radius(0.0F)
                  .damage(0.0F)
                  .tntEquivalent(VehicleDestructionLifecycleServiceKt.wreckDisposalChargeKg$default(this.vehicle.computed().getDeathChargeKg(), false, 2, null))
                  .withParticleType(ParticleTool.ParticleType.SMALL)
                  .keepBlock()
                  .explode()
               this.vehicle.generateWreckageLoot()
            }

            if (!aircraft) {
               this.vehicle.ejectPassengers()
            }
         }
      }
   }

   public fun destroyBase() {
      var var10000: VehicleDestructionContext = this.activeContext
      if (this.activeContext == null) {
         var10000 = this.vehicle.defaultDestructionContext()
      }

      this.activeContext = var10000
      this.performDestruction(var10000)
   }

   public fun destroy(context: VehicleDestructionContext) {
      this.publishFarDeath()
      this.activeContext = context
      this.vehicle.setWreck(true)
      this.vehicle.destroy()
   }

   public fun vehicleExplosion(destroyInfo: DestroyInfo) {
      var var10000: VehicleDestructionContext = this.activeContext
      if (this.activeContext == null) {
         var10000 = this.vehicle.defaultDestructionContext()
      }

      this.performVehicleExplosion(destroyInfo, var10000)
   }

   public fun vehicleExplosion(destroyInfo: DestroyInfo, context: VehicleDestructionContext) {
      this.activeContext = context
      this.performVehicleExplosion(destroyInfo, context)
   }

   private fun performDestruction(context: VehicleDestructionContext) {
      this.publishFarDeath()
      this.vehicle.setWreck(true)
      val destroyInfo: DestroyInfo = this.vehicle.computed().getDestroyInfo()
      if (!this.getAircraft() && !destroyInfo.getNoWreck() && this.vehicle.getHealth() <= -this.vehicle.getMaxHealth()) {
         this.vehicle.setHealth(RangesKt.coerceAtMost(-this.vehicle.getMaxHealth() + 1.0F, 0.0F))
      }

      if (this.vehicle.getVehicleType() != VehicleType.AIRPLANE && this.vehicle.getVehicleType() != VehicleType.HELICOPTER) {
         if (destroyInfo.getExplodePassengers()) {
            if (this.vehicle.getCrash() && destroyInfo.getCrashPassengers()) {
               this.vehicle.invokeCrashPassengers$superbwarfare()
            } else {
               this.vehicle.invokeExplodePassengers$superbwarfare()
            }
         }

         this.vehicle.vehicleExplosion(destroyInfo)
      }

      val var10000: TurretEjectionPolicy = context.turretPolicy()
      var var4: Boolean
      switch (var10000 == null ? -1 : VehicleDestructionLifecycleService.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         case 1:
            var4 = destroyInfo.getSympatheticDetonation() && Math.random() < destroyInfo.getSympatheticDetonationChance()
            break
         case 2:
            var4 = false
            break
         case 3:
            var4 = true
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      if (this.vehicle.hasTurret() && this.vehicle.allowsTurretEjection() && var4 && !this.vehicle.getSympatheticDetonated()) {
         this.spawnTurretWreck(destroyInfo, context)
      }

      if (destroyInfo.getNoWreck() && !this.getAircraft()) {
         this.vehicle.discard()
      }
   }

   private fun spawnTurretWreck(destroyInfo: DestroyInfo, context: VehicleDestructionContext) {
      this.vehicle.setSympatheticDetonated(true)
      if (this.vehicle.getAircraftWreckStart() < 0L) {
         this.vehicle.setAircraftWreckStart(this.vehicle.level().getGameTime())
      }

      val nativeDirection: Vec3 = this.vehicle
         .getUpVec(1.0F)
         .add(this.vehicle.getDeltaMovement().add(Vec3(0.0, this.vehicle.computed().getGravity(), 0.0)))
      val nativeRandomScale: Double = (Math.random() - 0.5) * 0.4 + 1
      var var10000: Vec3 = context.turretImpulse()
      if (var10000 == null) {
         var10000 = Vec3(nativeDirection.x, nativeDirection.y, nativeDirection.z)
            .normalize()
            .add(
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare(),
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare(),
               this.vehicle.sampleTurretWreckImpulseNoise$superbwarfare()
            )
            .scale(destroyInfo.getSympatheticDetonationForce().toDouble() * nativeRandomScale)
      }

      var vehicleId: ResourceLocation
      run label24@{
         vehicleId = ForgeRegistries.ENTITY_TYPES.getKey(this.vehicle.getType())
         var10000 = this.vehicle.getTurretPos()
         if (var10000 != null) {
            var10000 = this.vehicle.position().add(var10000)
            if (var10000 != null) {
               return@label24
            }
         }

         var10000 = Vec3(this.vehicle.getX(), this.vehicle.getEyeY(), this.vehicle.getZ())
      }

      if (!VehicleDestructionContexts.cosmeticTurret(vehicleId)) {
         this.spawnTurretWreckEntity(var10000, var10000, vehicleId, context)
      } else {
         this.vehicle.setAircraftWreckMotionX(RangesKt.coerceIn(var10000.x, -99.0, 99.0).toFloat())
         this.vehicle.setAircraftWreckMotionY(RangesKt.coerceIn(var10000.y, -99.0, 99.0).toFloat())
         this.vehicle.setAircraftWreckMotionZ(RangesKt.coerceIn(var10000.z, -99.0, 99.0).toFloat())
         val var14: ResourceLocation = context.turretCrushPolicyId()
         if (var14 != null) {
            val var15: TurretLandingCrush = TurretLandingCrush.INSTANCE
            val var10001: VehicleEntity = this.vehicle
            var15.start(var10001, var10000, var10000, var14)
         }
      }
   }

   private fun spawnTurretWreckEntity(position: Vec3, launch: Vec3, vehicleId: ResourceLocation?, context: VehicleDestructionContext) {
      var var10002: Any = ModEntities.TURRET_WRECK.get()
      var10002 = var10002 as EntityType
      val var10003: Level = this.vehicle.level()
      val turretWreckEntity: TurretWreckEntity = TurretWreckEntity((EntityType<TurretWreckEntity>)var10002, var10003)
      turretWreckEntity.setPos(position.x, position.y, position.z)
      turretWreckEntity.setDeltaMovement(launch)
      val quaternion: Quaterniond = VectorTool.combineRotationsTurret(1.0F, this.vehicle)
      turretWreckEntity.setVehicleName(java.lang.String.valueOf(vehicleId))
      var var10001: ResourceLocation = context.wreckVisualId()
      if (var10001 == null) {
         var10001 = vehicleId
      }

      run label14@{
         turretWreckEntity.setWreckVisualId(java.lang.String.valueOf(var10001))
         var10001 = context.turretCrushPolicyId()
         if (var10001 != null) {
            var8 = var10001.toString()
            if (var8 != null) {
               return@label14
            }
         }

         var8 = ""
      }

      turretWreckEntity.setCrushPolicyId(var8)
      turretWreckEntity.setXRot(this.vehicle.getTurretPitch(1.0F))
      turretWreckEntity.setYRot(-(VehicleVecUtils.getYRotFromVector.toFloat()(this.vehicle.getBarrelVector(1.0F))))
      turretWreckEntity.setQuaternion0(quaternion)
      turretWreckEntity.setQuaternion(quaternion)
      this.vehicle.level().addFreshEntity(turretWreckEntity)
   }

   private fun performVehicleExplosion(destroyInfo: DestroyInfo, context: VehicleDestructionContext) {
      val radius: Float = destroyInfo.getExplosionRadius()
      val charge: Double = this.vehicle.computed().getDeathChargeKg()
      if (charge > 0.0 && TntBlast.active(charge)) {
         val var10001: ResourceLocation = context.explosionCauseId()
         Mod.Companion.queueServerWork(1, VehicleDestructionLifecycleService::performVehicleExplosion$lambda$1)
      } else if (!(radius <= 0.0F)) {
         Mod.Companion.queueServerWork(1, VehicleDestructionLifecycleService::performVehicleExplosion$lambda$3)
      }
   }

   @JvmStatic
   fun `performVehicleExplosion$lambda$1`(`this$0`: VehicleDestructionLifecycleService, `$context`: VehicleDestructionContext, `$kg`: Double) {
      val explosion: CustomExplosion.Builder = `this$0`.vehicle
         .createCustomExplosion(`$context`)
         .radius(0.0F)
         .damage(0.0F)
         .tntEquivalent(`$kg`)
         .withParticleType(ParticleTool.ParticleType.MINI)
         .emitFx(`$context`.emitExplosionFx())
         .explosionCause(`$context`.explosionCauseId())
         .explosionProfile(`$context`.explosionProfileId())
         .keepBlock()
      val var10000: Vec3 = `$context`.particlePosition()
      if (var10000 != null) {
         explosion.particlePosition(var10000)
      }

      Mod.LOGGER
         .info(
            "[Blast Damage] death explosion vehicle={} tnt_kg={} cause={}",
            ForgeRegistries.ENTITY_TYPES.getKey(`this$0`.vehicle.getType()),
            `$kg`,
            `$context`.explosionCauseId()
         )
      explosion.explode()
   }

   @JvmStatic
   fun `performVehicleExplosion$lambda$3`(
      `this$0`: VehicleDestructionLifecycleService, `$context`: VehicleDestructionContext, `$radius`: Float, `$destroyInfo`: DestroyInfo
   ) {
      val explosion: CustomExplosion.Builder = `this$0`.vehicle
         .createCustomExplosion(`$context`)
         .radius(`$radius`)
         .damage(`$destroyInfo`.getExplosionDamage())
         .withParticleType(`$destroyInfo`.getParticleType())
         .emitFx(`$context`.emitExplosionFx())
         .explosionCause(`$context`.explosionCauseId())
         .explosionProfile(`$context`.explosionProfileId())
         .keepBlock()
      val var10000: Vec3 = `$context`.particlePosition()
      if (var10000 != null) {
         explosion.particlePosition(var10000)
      }

      explosion.explode()
   }
}
