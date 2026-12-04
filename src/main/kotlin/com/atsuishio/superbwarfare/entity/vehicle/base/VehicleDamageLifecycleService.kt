package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileHits
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy
import com.atsuishio.superbwarfare.api.vehicle.damage.LightPlatformProjectileDamage
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSimulationPolicy
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts
import com.atsuishio.superbwarfare.world.phys.ProjectileContact
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.scores.Team

internal class VehicleDamageLifecycleService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   private final val transaction: VehicleDamageTransaction<DamageSource, VehicleDestructionContext>

   init {
      this.vehicle = vehicle
      this.transaction = new VehicleDamageTransaction<>(VehicleDamageAccess<DamageSource, VehicleDestructionContext>(this) {
         {
            this.this$0 = `$receiver`
         }

         @Override
         public boolean isServerAuthority() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).level() is ServerLevel
         }

         @Override
         public boolean isWreck() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).isWreck()
         }

         @Override
         public boolean isAlive() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).isAlive()
         }

         @Override
         public float getHealth() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).getHealth()
         }

         @Override
         public float getMaxHealth() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).getMaxHealth()
         }

         public boolean acceptsSource(DamageSource source) {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).acceptsDamageSource(source)
         }

         public void reportDebug(DamageSource source, float amount) {
            VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).reportDamageDebug$superbwarfare(source, amount)
         }

         public float computeAfterModifiers(DamageSource source, float amount) {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).computeVehicleDamageAfterModifiers(source, amount)
         }

         public void commit(DamageSource source, float amount, ResolvedVehicleModulePolicy modulePolicy, boolean feedback) {
            VehicleDamageLifecycleService.access$commit(this.this$0, source, amount, modulePolicy, feedback)
         }

         public boolean invokeVanillaHurt(DamageSource source, float amount) {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).invokeVanillaHurt$superbwarfare(source, amount)
         }

         public VehicleDestructionContext defaultDestructionContext() {
            return VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).defaultDestructionContext()
         }

         public void destroy(VehicleDestructionContext context) {
            VehicleDamageLifecycleService.access$getVehicle$p(this.this$0).destroy(context)
         }
      })
   }

   public fun acceptsSource(source: DamageSource): Boolean {
      if (source.is(ModTags.DamageTypes.VEHICLE_IMMUNE)) {
         return false
      } else {
         if (DamageTypeTool.isGunDamage(source) && source.getEntity() != null) {
            val var10000: Entity = source.getEntity()
            if (var10000.getVehicle() === this.vehicle) {
               return false
            }
         }

         val lastDriver: Entity = this.vehicle.getLastDriver()
         if (source.getEntity() != null && lastDriver != null && SeekTool.IS_FRIENDLY.test(lastDriver, source.getEntity()) && lastDriver.getTeam() != null) {
            var var3: Entity = source.getEntity()
            if (var3.getTeam() != null) {
               var3 = source.getEntity()
               if (var3.getTeam() === lastDriver.getTeam()) {
                  var3 = source.getEntity()
                  val var6: Team = var3.getTeam()
                  if (!var6.isAllowFriendlyFire() && source.getEntity() === lastDriver && !source.is(ModDamageTypes.VEHICLE_STRIKE)) {
                     return false
                  }
               }
            }
         }

         return true
      }
   }

   public fun hurt(source: DamageSource, amount: Float): Boolean {
      if (ExternalMunitionBlasts.ownsVehicleDamage(source)) {
         return false
      } else {
         val observer: VehicleHitObserver.Listener = VehicleHitObserver.getListener()
         val before: Float = this.vehicle.getHealth()
         val var10000: java.lang.Boolean = AircraftMissileHits.handle(this.vehicle, source)
         val var6: Boolean
         if (var10000 != null) {
            var6 = var10000
         } else {
            var var7: java.lang.Boolean = LightPlatformProjectileDamage.handleNativeDamage(this.vehicle, source)
            if (var7 != null) {
               var6 = var7
            } else {
               var7 = AircraftProjectileDamage.handleNativeDamage(this.vehicle, source)
               var6 = var7 ?: this.transaction.hurt(source, amount)
            }
         }

         if (observer != null) {
            observer.hit(this.vehicle, source, amount, before - this.vehicle.getHealth())
         }

         return var6
      }
   }

   public fun applyResolved(request: ResolvedVehicleDamageRequest): ResolvedVehicleDamageResult {
      return this.transaction
         .applyResolved(
            request.getSource(), request.getAmount(), request.getLethal(), request.getModulePolicy(), request.getFeedback(), request.getDestructionContext()
         )
   }

   public fun computeAfterModifiers(source: DamageSource, amount: Float): Float {
      return if (source.is(ModTags.DamageTypes.BYPASSES_VEHICLE)) amount else this.vehicle.getDamageModifier().compute(source, amount)
   }

   private fun commit(source: DamageSource, amount: Float, modulePolicy: ResolvedVehicleModulePolicy, feedback: Boolean) {
      this.vehicle.setCrash(source.is(ModDamageTypes.VEHICLE_STRIKE))
      if (source.getEntity() != null) {
         val var10000: VehicleEntity = this.vehicle
         val var10001: Entity = source.getEntity()
         var10000.setLastAttackerUUID(var10001.getStringUUID())
      }

      val projectile: Entity = source.getDirectEntity()
      val suppressNativeModuleDamage: Boolean = projectile is ProjectileImpactDamagePolicy
         && (projectile as ProjectileImpactDamagePolicy).suppressesNativeVehicleModuleDamage()
      var appliedPart: OBB.Part = OBB.Part.EMPTY
      val leftBefore: Float = this.vehicle.getLeftWheelHealth()
      val rightBefore: Float = this.vehicle.getRightWheelHealth()
      if (modulePolicy === ResolvedVehicleModulePolicy.APPLY_NATIVE && !suppressNativeModuleDamage && projectile is Projectile) {
         val var15: ProjectileContact = OBBHitter.Companion.getInstance(projectile).sbw$getProjectileContact()
         val part: OBB.Part = if (var15 != null)
            var15.partFor(this.vehicle.getUUID(), this.vehicle.level().getGameTime(), source.is(DamageTypeTags.IS_EXPLOSION))
            else
            null
         var var16: OBB.Part = part
         if (part == null) {
            var16 = OBB.Part.EMPTY
         }

         appliedPart = var16
         if (part != null) {
            switch (VehicleDamageLifecycleService.WhenMappings.$EnumSwitchMapping$0[part.ordinal()]) {
               case 1:
                  this.vehicle.setTurretHealth(RangesKt.coerceAtLeast(this.vehicle.getTurretHealth() - amount, 0.0F))
                  break
               case 2:
                  this.vehicle.setLeftWheelHealth(RangesKt.coerceAtLeast(this.vehicle.getLeftWheelHealth() - amount, 0.0F))
                  break
               case 3:
                  this.vehicle.setRightWheelHealth(RangesKt.coerceAtLeast(this.vehicle.getRightWheelHealth() - amount, 0.0F))
                  break
               case 4:
                  this.vehicle.setMainEngineHealth(RangesKt.coerceAtLeast(this.vehicle.getMainEngineHealth() - amount, 0.0F))
                  break
               case 5:
                  this.vehicle.setSubEngineHealth(RangesKt.coerceAtLeast(this.vehicle.getSubEngineHealth() - amount, 0.0F))
               default:
            }
         }
      }

      this.vehicle.setLastDamageSource(source)
      this.vehicle.setLastDamageStamp(this.vehicle.level().getGameTime())
      val var13: Float = this.vehicle.getHealth()
      this.vehicle.onHurt(amount, source.getEntity(), feedback)
      if (feedback && var13 > 0.0F && !this.vehicle.isWreck()) {
         this.vehicle.sendHitFeedback(source, var13 - this.vehicle.getHealth(), var13 > 0.0F && this.vehicle.getHealth() <= 0.0F)
      }

      FarVehicleSimulationPolicy.INSTANCE.wakeAfterDamage(this.vehicle, amount)
      val var17: Level = this.vehicle.level()
      if (EliteDiagnostics.isEnabled(var17)) {
         val var18: Entity = this.vehicle
         val var14: Array<Any> = new Object[26]
         var14[0] = "source"
         var14[1] = source.getMsgId()
         var14[2] = "owner"
         var var10005: Entity = source.getEntity()
         var14[3] = if (var10005 != null) var10005.getUUID() else null
         var14[4] = "direct_entity"
         var10005 = source.getDirectEntity()
         var14[5] = if (var10005 != null) var10005.getUUID() else null
         var14[6] = "requested_damage"
         var14[7] = amount
         var14[8] = "health_before"
         var14[9] = var13
         var14[10] = "health_after"
         var14[11] = this.vehicle.getHealth()
         var14[12] = "contact_part"
         var14[13] = appliedPart
         var14[14] = "left_track_before"
         var14[15] = leftBefore
         var14[16] = "left_track_after"
         var14[17] = this.vehicle.getLeftWheelHealth()
         var14[18] = "right_track_before"
         var14[19] = rightBefore
         var14[20] = "right_track_after"
         var14[21] = this.vehicle.getRightWheelHealth()
         var14[22] = "module_policy"
         var14[23] = modulePolicy
         var14[24] = "native_modules_suppressed"
         var14[25] = suppressNativeModuleDamage
         EliteDiagnostics.record(var18, "damage", "hull_commit", var14)
      }
   }
}
