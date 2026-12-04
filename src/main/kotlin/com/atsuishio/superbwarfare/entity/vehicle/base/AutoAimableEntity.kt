package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.RoundManager
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.projectile.DestroyableProjectile
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import java.util.Locale
import java.util.Optional
import java.util.UUID
import kotlin.jvm.functions.Function1
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Team
import org.joml.Math

public open class AutoAimableEntity(type: EntityType<*>, world: Level) : GeoVehicleEntity(type, world), OwnableEntity {
   public open var changeTargetTimer: Int
      internal final set

   public open var targetUUID: String
      public open get() {
         return EntityUtilKt.getValue(TARGET_UUID, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TARGET_UUID, this, $$delegatedProperties[0], var1)
      }


   public open var optionalOwnerUUID: Optional<UUID>
      public open get() {
         return EntityUtilKt.getValue(OWNER_UUID, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(OWNER_UUID, this, $$delegatedProperties[1], var1)
      }


   public open var active: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(ACTIVE, this, $$delegatedProperties[2])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(ACTIVE, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getTargetUUID$delegate`(var0: AutoAimableEntity): Any {
      return TARGET_UUID
   }

   @JvmStatic
   fun `getOptionalOwnerUUID$delegate`(var0: AutoAimableEntity): Any {
      return OWNER_UUID
   }

   @JvmStatic
   fun `getActive$delegate`(var0: AutoAimableEntity): Any {
      return ACTIVE
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val stack: ItemStack = player.getMainHandItem()
      if (player.isCrouching() && !this.isWreck()) {
         if (player.level().isClientSide || !stack.is(ModTags.Items.TOOLS_CROWBAR) || this.getOwner() != null && player != this.getOwner()) {
            if (this.getOptionalOwnerUUID().isEmpty()) {
               this.setOwnerUUID(player.getUUID())
            }

            if (this.getOwner() === player) {
               this.setActive(!this.getActive())
               if (player is ServerPlayer) {
                  player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
               }

               val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
               return var10000
            } else {
               return InteractionResult.PASS
            }
         } else {
            val container: ItemStack = ContainerBlockItem.Companion.createInstance(this)
            if (!player.addItem(container)) {
               player.drop(container, false)
            }

            this.remove(RemovalReason.DISCARDED)
            this.discard()
            return InteractionResult.SUCCESS
         }
      } else {
         this.setTargetUUID("")
         return super.interact(player, hand)
      }
   }

   protected override fun defineSynchedData() {
      super.defineSynchedData()
      val `$this$defineSynchedData_u24lambda_u240`: SynchedEntityData = this.entityData
      this.entityData.define(TARGET_UUID, "")
      `$this$defineSynchedData_u24lambda_u240`.define(OWNER_UUID, Optional.empty())
      `$this$defineSynchedData_u24lambda_u240`.define(ACTIVE, false)
   }

   public open fun setOwnerUUID(pUuid: UUID?) {
      this.setOptionalOwnerUUID(Optional.ofNullable(pUuid))
   }

   public open fun getOwnerUUID(): UUID? {
      return this.getOptionalOwnerUUID().orElse(null)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("Active", this.getActive())
      if (this.getOptionalOwnerUUID().isPresent()) {
         compound.putUUID("Owner", this.getOptionalOwnerUUID().get())
      }
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.setActive(compound.getBoolean("Active"))
      var var7: UUID
      if (compound.hasUUID("Owner")) {
         var7 = compound.getUUID("Owner")
      } else {
         val s: java.lang.String = compound.getString("Owner")

         try {
            val exception: MinecraftServer = this.getServer()
            var7 = if (exception == null) UUID.fromString(s) else OldUsersConverter.convertMobOwnerIfNecessary(exception, s)
         } catch (var6: Exception) {
            Mod.LOGGER.error("Couldn't load owner UUID of {}: {}", this, var6)
            var7 = null
         }
      }

      if (var7 != null) {
         try {
            this.setOwnerUUID(var7)
         } catch (var5: java.lang.Throwable) {
         }
      }
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      this.autoAim()
      val var10000: LivingEntity = this.getOwner()
      val pTeam: Team = if (var10000 != null) var10000.getTeam() else null
      if (pTeam != null && pTeam is PlayerTeam && this.level() is ServerLevel) {
         this.level().getScoreboard().addPlayerToTeam(this.getStringUUID(), pTeam as PlayerTeam)
      }
   }

   public open fun autoAim() {
      if (!this.isWreck()) {
         if (this.getFirstPassenger() == null && this.getActive()) {
            val var10000: GunData = this.getGunData("Main")
            if (var10000 != null) {
               val var26: SeekInfo = this.data().compute().getSeekInfo()
               if (var26 != null) {
                  val maxSeekRange: Double = var26.getMaxSeekRange()
                  val minSeekRange: Double = var26.getMinSeekRange()
                  val changeTargetTime: Int = var26.getChangeTargetTime()
                  val seekIterative: Int = Math.max(1, var26.getSeekIterative())
                  val minTargetSize: Double = var26.getMinTargetSize()
                  if (this.hasOperationalPower(var26.getSeekEnergyCost())) {
                     val var27: java.lang.String = StringsKt.trim(var10000.get(GunProp.PROJECTILE).getItemId()).toString().toLowerCase(Locale.ROOT)
                     val rpm: Int = Math.ceil.toInt()(20.0F / (this.vehicleWeaponRpm("Main").toFloat() / 60.toFloat()))
                     if (var27 == "ray" && this.getChargeProgress() < 1.0F && this.getEnergy() > var10000.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                        this.setChargeProgress(Mth.clamp(this.getChargeProgress() + 1.0F / rpm.toFloat(), 0.0F, 1.0F))
                     }

                     val var23: Vec3 = this.getShootPos("Main", 1.0F)
                     if (this.getTargetUUID() == "" && this.tickCount % seekIterative == 0) {
                        val target: Entity = this.seekNearLivingEntity(
                           var23, this.getTurretMinPitch().toDouble(), this.getTurretMaxPitch().toDouble(), minSeekRange, maxSeekRange, minTargetSize
                        )
                        if (target != null) {
                           this.setTargetUUID(target.getStringUUID())
                           this.consumeOperationalPower(var26.getSeekEnergyCost())
                        }
                     }

                     label160: {
                        val var28: Level = this.level()
                        val var24: Entity = EntityFindUtil.findEntity(var28, this.getTargetUUID())
                        if (var24 != null && SeekTool.NOT_IN_SMOKE.test(var24)) {
                           if (SeekTool.IS_INVULNERABLE.test(var24) || VehicleVecUtils.getSubmergedHeight(var24) >= var24.getBbHeight()) {
                              break label160
                           }

                           val targetVehicle: Double = var24.distanceTo(this)
                           if (!(minSeekRange <= targetVehicle)
                              || !(targetVehicle <= maxSeekRange)
                              || var24 is LivingEntity && (var24 as LivingEntity).getHealth() <= 0.0F
                              || var24 is VehicleEntity && (var24 as VehicleEntity).isWreck()
                              || var24 === this
                              || var24 is TargetEntity
                              || var24 is Projectile && ((var24 as Projectile).onGround() || (var24 as Projectile).getDeltaMovement().lengthSqr() < 1.0E-4)) {
                              break label160
                           }

                           val var25: Entity = var24.getVehicle()
                           if (var25 != null) {
                              this.setTargetUUID(var25.getStringUUID())
                           }

                           if (!var24.isAlive()) {
                              this.setTargetUUID("")
                           }

                           val targetPos: Vec3 = var24.getBoundingBox().getCenter()
                           val targetVel: Vec3 = var24.getDeltaMovement()
                           val var29: Vec3
                           if (var27 == "ray") {
                              var29 = var23.vectorTo(targetPos).normalize()
                           } else {
                              val var10002: Vec3 = targetVel.scale(1.1 + (double)(this.random.nextFloat() * 0.2F))
                              var29 = RangeTool.calculateFiringSolution(
                                 var23, targetPos, var10002, this.getProjectileVelocity("Main").toDouble(), this.getProjectileGravity("Main").toDouble()
                              )
                           }

                           if (this.getLaserScale() == 0.0F) {
                              this.turretAutoAimFromVector(var29)
                              val var30: Vec3 = this.getShootVec("Main", 1.0F)
                              if (VectorTool.calculateAngle(var30, var29) < 1.0) {
                                 if (!this.checkNoClip(var24, var23) || var10000.overHeat.get()) {
                                    this.setChangeTargetTimer(this.getChangeTargetTimer() + 1)
                                 } else if (this.level() is ServerLevel) {
                                    if (var27 == "ray" && this.getChargeProgress() == 1.0F) {
                                       this.rayShoot(this.getOwner(), var24, var10000)
                                       this.setChangeTargetTimer(0)
                                    } else if (this.getAmmoCount("Main") > 0 && this.tickCount % rpm == 0) {
                                       this.vehicleShoot(this.getOwner(), "Main")
                                       this.setChangeTargetTimer(0)
                                    }
                                 }
                              }
                           }
                        } else {
                           this.setTargetUUID("")
                        }

                        if (this.getChangeTargetTimer() > changeTargetTime) {
                           this.setTargetUUID("")
                           this.setChangeTargetTimer(0)
                        }

                        return
                     }

                     this.setTargetUUID("")
                  }
               }
            }
         }
      }
   }

   public open fun basicEnemyFilter(entity: Entity): Boolean {
      if (entity is Projectile) {
         return false
      } else {
         val var10000: LivingEntity = this.getOwner()
         if (var10000 == null) {
            return false
         } else if (entity.getTeam() == null) {
            return false
         } else {
            return !entity.isAlliedTo(var10000 as Entity) && !entity.isAlliedTo(this) || TDMSavedData.Companion.enabledTDM(entity)
         }
      }
   }

   public open fun basicEnemyProjectileFilter(projectile: Projectile): Boolean {
      val var10000: LivingEntity = this.getOwner()
      if (var10000 == null) {
         return false
      } else {
         val var4: Entity = projectile.getOwner()
         if (var4 == null) {
            return false
         } else if (var4 === var10000) {
            return false
         } else {
            return !var4.isAlliedTo(var10000 as Entity) || var4.getTeam() != null && TDMSavedData.Companion.enabledTDM(var4)
         }
      }
   }

   public open fun seekNearLivingEntity(pos: Vec3, minAngle: Double, maxAngle: Double, minRange: Double, seekRange: Double, size: Double): Entity? {
      val box: AABB = AABB(pos, pos).inflate(seekRange)
      val target: java.util.List = this.level().getEntitiesOfClass(Entity.class, box, AutoAimableEntity::seekNearLivingEntity$lambda$4$lambda$2)
      var var10000: Level = this.level()
      RoundManager.addTargets(var10000, box, target, null, Entity::class.java)
      val var20: java.util.Iterator = CollectionsKt.sortedWith(target, new AutoAimableEntity$seekNearLivingEntity$$inlined$sortedBy$1(pos)).iterator()

      while (true) {
         if (!var20.hasNext()) {
            var10000 = null
            break
         }

         var var21: Any
         label54: {
            var21 = var20.next()
            val var22: Entity = var21 as Entity
            if ((var21 as Entity).distanceToSqr(this) > minRange * minRange && (var21 as Entity).distanceToSqr(this) <= seekRange * seekRange) {
               val var23: AutoAimableEntity.Companion = Companion
               if (var23.canAim(pos, var22, minAngle, maxAngle)
                  && VehicleVecUtils.getSubmergedHeight(var22) <= var22.getBbHeight()
                  && this.checkNoClip(var22, pos)
                  && (var22 !is Player || !(var22 as Player).isSpectator() && !(var22 as Player).isCreative())
                  && (
                     var22 is LivingEntity && var22 is Enemy && (var22 as LivingEntity).getHealth() > 0.0F
                        || this.isThreateningEntity(var22, size, pos)
                        || this.basicEnemyFilter(var22)
                  )
                  && SeekTool.NOT_IN_SMOKE.test(var22)
                  && !SeekTool.IN_BLACKLIST.test(var22)) {
                  var24 = true
                  break label54
               }
            }

            var24 = false
         }

         if (var24) {
            var10000 = (Level)var21
            break
         }
      }

      return var10000 as Entity
   }

   public open fun isThreateningEntity(target: Entity, size: Double, pos: Vec3): Boolean {
      if (target is SmallCannonShellEntity) {
         return false
      } else if (!target.onGround() && target is Projectile && ((target as Projectile).getBbWidth() >= size || (target as Projectile).getBbHeight() >= size)) {
         return this.checkNoClip(target, pos) && this.basicEnemyProjectileFilter(target as Projectile)
      } else {
         return false
      }
   }

   public open fun checkNoClip(target: Entity, pos: Vec3): Boolean {
      return this.level().clip(ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, this)).getType() != Type.BLOCK
   }

   public open fun rayShoot(living: LivingEntity?, target: Entity, gunData: GunData) {
      val var10000: Level = this.level()
      val serverLevel: ServerLevel = var10000 as ServerLevel
      var var10001: SimpleParticleType = ParticleTypes.END_ROD
      ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, target.getX(), target.getEyeY(), target.getZ(), 12, 0.0, 0.0, 0.0, 0.05, true)
      var10001 = ParticleTypes.LAVA
      ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, target.getX(), target.getEyeY(), target.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true)
      val pos: Vec3 = target.getBoundingBox().getCenter()
      this.setLaserLength(this.getShootPos("Main", 1.0F).distanceTo(pos).toFloat())
      val var7: RegistryAccess = this.level().registryAccess()
      DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserStaticDamage(var7, this, living as Entity), gunData.get(GunProp.DAMAGE).doubleValue().toFloat())
      target.invulnerableTime = 0
      if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
         this.findNearEntity(pos, gunData, living as Entity)
      }

      if (Math.random() < 0.25 && target is LivingEntity) {
         (target as LivingEntity).setRemainingFireTicks(40)
      }

      if (target is Projectile && target !is DestroyableProjectile) {
         this.causeAirExplode(pos)
         target.discard()
      }

      if (!target.isAlive()) {
         this.setTargetUUID("")
      }

      this.setLaserScale(gunData.get(GunProp.SHOOT_ANIMATION_TIME).intValue().toFloat())
      this.setChargeProgress(0.0F)
      this.playShootSound3p(living, "Main")
      this.consumeEnergy(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
   }

   public fun findNearEntity(vec: Vec3, gunData: GunData, shooter: Entity?) {
      val var6: Level = this.level()
      val var10000: ServerLevel = var6 as? ServerLevel
      if ((var6 as? ServerLevel) != null) {
         val serverLevel: ServerLevel = var10000
         val aoeDamage: Double = gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue()
         val range: Double = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue()

         for (Entity e : SeekTool.Builder(this)
            .withinRange(vec, range)
            .notItsVehicle()
            .baseFilter()
            .smokeFilter()
            .noVehicle()
            .differentTeam()
            .notFriendly()
            .build()) {
            val dis: Double = vec.distanceTo(e.getEyePosition())

            for (float i = 0.0F; i < dis; i += 0.2F) {
               val pos: Vec3 = vec.add(vec.vectorTo(e.getEyePosition()).normalize().scale(i.toDouble()))
               val var10001: SimpleParticleType = ParticleTypes.END_ROD
               ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true)
            }

            val var18: SimpleParticleType = ParticleTypes.LAVA
            ParticleTool.sendParticle(serverLevel, var18 as ParticleOptions, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true)
            val var19: RegistryAccess = this.level().registryAccess()
            DamageHandlerKt.forceHurt(
               e, ModDamageTypes.causeLaserDamage(var19, this, shooter), (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage)
            )
            if (shooter is ServerPlayer) {
               (shooter as ServerPlayer)
                  .connection
                  .send(
                     (
                        ClientboundSoundPacket(
                           Holder.direct(ModSounds.INDICATION.get()),
                           SoundSource.PLAYERS,
                           (shooter as ServerPlayer).getX(),
                           (shooter as ServerPlayer).getY(),
                           (shooter as ServerPlayer).getZ(),
                           1.0F,
                           1.0F,
                           (shooter as ServerPlayer).level().random.nextLong()
                        )
                     ) as Packet
                  )
               MinecraftUtil.sendPacket(shooter as Player, ClientIndicatorMessage(0, 5))
            }
         }
      }
   }

   private fun causeLaserExplode(vec3: Vec3, gunData: GunData, living: Entity?) {
      val radius: Float = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue().toFloat()
      val particleType: ParticleTool.ParticleType = if (radius <= 4.0F)
         ParticleTool.ParticleType.SMALL
         else
         (if (radius < 10.0F) ParticleTool.ParticleType.MEDIUM else (if (radius < 20.0) ParticleTool.ParticleType.HUGE else ParticleTool.ParticleType.GIANT))
      this.createCustomExplosion()
         .damage(gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue().toFloat())
         .radius(radius)
         .attacker(living)
         .position(vec3)
         .withParticleType(particleType)
         .tntEquivalent(gunData.get(GunProp.TNT_EQUIVALENT_KG).doubleValue())
         .explode()
   }

   private fun causeAirExplode(vec3: Vec3) {
      this.createCustomExplosion()
         .damage(5.0F)
         .radius(1.0F)
         .keepBlock()
         .attacker(this.getOwner() as Entity)
         .position(vec3)
         .withParticleType(ParticleTool.ParticleType.MEDIUM)
         .tntEquivalent(TntBlast.tableCharge("superbwarfare:auto_aimable#air_burst"))
         .explode()
   }

   @JvmStatic
   fun `seekNearLivingEntity$lambda$4$lambda$1`(it: Entity): Boolean {
      return true
   }

   @JvmStatic
   fun `seekNearLivingEntity$lambda$4$lambda$2`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.BOOLEAN)
      ACTIVE = var10000
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.STRING)
      TARGET_UUID = var10000
   }

   public companion object {
      public final val ACTIVE: EntityDataAccessor<Boolean>
      public final val OWNER_UUID: EntityDataAccessor<Optional<UUID>>
      public final val TARGET_UUID: EntityDataAccessor<String>

      public fun canAim(pos: Vec3, target: Entity, minAngle: Double, maxAngle: Double): Boolean {
         val toVec: Vec3 = pos.vectorTo(target.getBoundingBox().getCenter()).normalize()
         val targetAngle: Double = VehicleVecUtils.getXRotFromVector(toVec)
         return minAngle < targetAngle && targetAngle < maxAngle
      }
   }
}
