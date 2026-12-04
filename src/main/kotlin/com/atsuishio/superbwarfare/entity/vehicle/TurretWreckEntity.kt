package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.loot.WreckageLootData
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import kotlin.random.Random
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.Direction.Axis
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.entity.vehicle.Minecart
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector4d

public open class TurretWreckEntity(type: EntityType<TurretWreckEntity>, level: Level) : Entity(type, level) {
   public open var quaternionX: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(QUATERNION_X, this, $$delegatedProperties[0]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION_X, this, $$delegatedProperties[0], var1)
      }


   public open var quaternionY: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(QUATERNION_Y, this, $$delegatedProperties[1]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION_Y, this, $$delegatedProperties[1], var1)
      }


   public open var quaternionZ: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(QUATERNION_Z, this, $$delegatedProperties[2]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION_Z, this, $$delegatedProperties[2], var1)
      }


   public open var quaternionW: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(QUATERNION_W, this, $$delegatedProperties[3]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION_W, this, $$delegatedProperties[3], var1)
      }


   public open var vehicleName: String
      public open get() {
         return EntityUtilKt.getValue(VEHICLE_NAME, this, $$delegatedProperties[4])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(VEHICLE_NAME, this, $$delegatedProperties[4], var1)
      }


   public open var health: Float
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(HEALTH, this, $$delegatedProperties[5]).floatValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(HEALTH, this, $$delegatedProperties[5], var1)
      }


   public open var wreckVisualId: String
      public open get() {
         return EntityUtilKt.getValue(WRECK_VISUAL_ID, this, $$delegatedProperties[6])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(WRECK_VISUAL_ID, this, $$delegatedProperties[6], var1)
      }


   public open var crushPolicyId: String
      public open get() {
         return EntityUtilKt.getValue(CRUSH_POLICY_ID, this, $$delegatedProperties[7])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(CRUSH_POLICY_ID, this, $$delegatedProperties[7], var1)
      }


   public open var qxO: Float
      internal final set

   public open var qyO: Float
      internal final set

   public open var qzO: Float
      internal final set

   public open var qwO: Float = 1.0F
      internal final set

   public open var supportByVehicle: Boolean
      internal final set

   public open var lastTickSpeed: Double
      internal final set

   public open var lastTickVerticalSpeed: Double
      internal final set

   public open var collisionCoolDown: Int
      internal final set

   public open var lastDamageSource: DamageSource?
      public open get() {
         if (this.level().getGameTime() - this.getLastDamageStamp() > 40L) {
            this.setLastDamageSource(null)
         }

         return this.lastDamageSource
      }

      internal final set

   public open var lastDamageStamp: Long
      internal final set

   @JvmStatic
   fun `getQuaternionX$delegate`(var0: TurretWreckEntity): Any {
      return QUATERNION_X
   }

   @JvmStatic
   fun `getQuaternionY$delegate`(var0: TurretWreckEntity): Any {
      return QUATERNION_Y
   }

   @JvmStatic
   fun `getQuaternionZ$delegate`(var0: TurretWreckEntity): Any {
      return QUATERNION_Z
   }

   @JvmStatic
   fun `getQuaternionW$delegate`(var0: TurretWreckEntity): Any {
      return QUATERNION_W
   }

   @JvmStatic
   fun `getVehicleName$delegate`(var0: TurretWreckEntity): Any {
      return VEHICLE_NAME
   }

   @JvmStatic
   fun `getHealth$delegate`(var0: TurretWreckEntity): Any {
      return HEALTH
   }

   @JvmStatic
   fun `getWreckVisualId$delegate`(var0: TurretWreckEntity): Any {
      return WRECK_VISUAL_ID
   }

   @JvmStatic
   fun `getCrushPolicyId$delegate`(var0: TurretWreckEntity): Any {
      return CRUSH_POLICY_ID
   }

   public open fun canBeCollidedWith(): Boolean {
      return true
   }

   public open fun canCollideWith(pEntity: Entity): Boolean {
      return true
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      val amountx: Float = DAMAGE_MODIFIER.compute(source, amount)
      this.entityData.set(HEALTH, (this.entityData.get(HEALTH) as java.lang.Number).floatValue() - amountx)
      if (this.level() is ServerLevel) {
         val var10000: Level = this.level()
         val serverLevel: ServerLevel = var10000 as ServerLevel
         (var10000 as ServerLevel)
            .playSound(null, BlockPos.containing(this.position() as Position), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         var var10001: Any = ModParticleTypes.FIRE_STAR.get()
         ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.2, false)
         var10001 = ParticleTypes.SMOKE
         ParticleTool.sendParticle(
            serverLevel, var10001 as ParticleOptions, this.position().x, this.getEyeY(), this.position().z, 2, 0.0, 0.0, 0.0, 0.01, false
         )
         this.setLastDamageSource(source)
         this.setLastDamageStamp(this.level().getGameTime())
      }

      return super.hurt(source, amountx)
   }

   protected open fun defineSynchedData() {
      this.entityData.define(QUATERNION_X, 0.0F)
      this.entityData.define(QUATERNION_Y, 0.0F)
      this.entityData.define(QUATERNION_Z, 0.0F)
      this.entityData.define(QUATERNION_W, 1.0F)
      this.entityData.define(VEHICLE_NAME, "GunMu")
      this.entityData.define(HEALTH, 100.0F)
      this.entityData.define(WRECK_VISUAL_ID, "")
      this.entityData.define(CRUSH_POLICY_ID, "")
   }

   protected open fun readAdditionalSaveData(compound: CompoundTag) {
      this.entityData.set(QUATERNION_X, compound.getFloat("Qx"))
      this.entityData.set(QUATERNION_Y, compound.getFloat("Qy"))
      this.entityData.set(QUATERNION_Z, compound.getFloat("Qz"))
      this.entityData.set(QUATERNION_W, compound.getFloat("Qw"))
      this.entityData.set(VEHICLE_NAME, compound.getString("VehicleName"))
      this.entityData.set(HEALTH, compound.getFloat("Health"))
      this.entityData.set(WRECK_VISUAL_ID, compound.getString("WreckVisualId"))
      this.entityData.set(CRUSH_POLICY_ID, compound.getString("CrushPolicyId"))
   }

   protected open fun addAdditionalSaveData(compound: CompoundTag) {
      var var10002: Any = this.entityData.get(QUATERNION_X)
      compound.putFloat("Qx", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(QUATERNION_Y)
      compound.putFloat("Qy", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(QUATERNION_Z)
      compound.putFloat("Qz", (var10002 as java.lang.Number).floatValue())
      var10002 = this.entityData.get(QUATERNION_W)
      compound.putFloat("Qw", (var10002 as java.lang.Number).floatValue())
      compound.putString("VehicleName", this.entityData.get(VEHICLE_NAME) as java.lang.String)
      var10002 = this.entityData.get(HEALTH)
      compound.putFloat("Health", (var10002 as java.lang.Number).floatValue())
      compound.putString("WreckVisualId", this.entityData.get(WRECK_VISUAL_ID) as java.lang.String)
      compound.putString("CrushPolicyId", this.entityData.get(CRUSH_POLICY_ID) as java.lang.String)
   }

   public open fun baseTick() {
      this.setQxO(this.getQuaternionX())
      this.setQyO(this.getQuaternionY())
      this.setQzO(this.getQuaternionZ())
      this.setQwO(this.getQuaternionW())
      this.setLastTickSpeed(Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.04, this.getDeltaMovement().z).length())
      this.setLastTickVerticalSpeed(this.getDeltaMovement().y + 0.04)
      if (this.getCollisionCoolDown() > 0) {
         this.setCollisionCoolDown(this.getCollisionCoolDown() + -1)
      }

      super.baseTick()
      val var10001: MoverType = MoverType.SELF
      val var10002: Vec3 = this.getDeltaMovement()
      this.move(var10001, var10002)
      var var6: Float = 0.98F
      if (!this.onGround() && !this.getSupportByVehicle()) {
         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateX(0.015F + 0.002F * this.getDeltaMovement().y.toFloat()) as Quaternionfc))
      } else {
         val variation: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         var6 = this.level().getBlockState(variation).getFriction(this.level() as LevelReader, variation, this) * 0.98F
         var rot: Float = 0.6F
         if (this.getUpVec(1.0F).y < 0.0) {
            rot = -0.6F
         }

         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateX(rot * this.getFrontVec(1.0F).y.toFloat()) as Quaternionfc))
         this.setQuaternion(Quaterniond(this.getQuaternion(1.0F).rotateZ(rot * this.getRightVec(1.0F).y.toFloat()) as Quaternionfc))
         this.setSupportByVehicle(false)
      }

      if (this.level().isClientSide) {
         val var7: Float = 2 * (this.random.nextFloat() - 0.5F)
         val var8: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         this.emitClientParticle(2, var8 as ParticleOptions, 0.7F, 0.35F, 0.01F)
         val var9: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
         this.emitClientParticle(5, var9 as ParticleOptions, 0.7F, 0.35F, 0.005F)
         this.emitClientParticle(
            3, CustomCloudOption(1.0F, 0.1F, 0.0F, (int)(240.toFloat() + 40.toFloat() * var7), 2.5F + 0.5F * var7, -0.07F, true, true), 0.85F, 0.35F, 0.01F
         )
         this.emitClientParticle(
            4, CustomCloudOption(1.0F, 0.35F, 0.0F, (int)(80.toFloat() + 40.toFloat() * var7), 1.5F + 0.5F * var7, -0.07F, false, true), 0.85F, 0.3F, 0.01F
         )
      }

      if (this.tickCount % 15 == 0) {
         this.level().playSound(null, this.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(var6.toDouble(), 0.98, var6.toDouble()).add(0.0, -0.04, 0.0))
      this.setHealth(this.getHealth() - 0.05F)
      if (this.getHealth() <= 0.0F) {
         this.discard()
         CustomExplosion.Builder(this).attacker(null).radius(0.0F).damage(0.0F).withParticleType(ParticleTool.ParticleType.SMALL).keepBlock().explode()
         this.generateWreckageLoot()
      }

      if (!this.level().isClientSide) {
         val var10000: ResourceLocation = ResourceLocation.tryParse(this.getCrushPolicyId())
         if (var10000 != null) {
            VehicleDestructionContexts.applyCrushPolicy(this, var10000)
         }
      }

      this.crushEntities()
   }

   public open fun generateWreckageLoot() {
      val var10000: WreckageLootData = WreckageLootDataManager.INSTANCE.getLootData(ResourceLocation(this.getVehicleName()))
      if (var10000 != null) {
         if (!var10000.getPools().isEmpty()) {
            val `$this$forEach$iv`: java.lang.Iterable
            for (Object element$iv : $this$forEach$iv) {
               val pool: WreckageLootData.Pool = `element$iv` as WreckageLootData.Pool
               val type: WreckageLootData.Pool.Type = (`element$iv` as WreckageLootData.Pool).getType()
               if (type != WreckageLootData.Pool.Type.VEHICLE_ONLY && type != WreckageLootData.Pool.Type.COMPLETE && !pool.getEntries().isEmpty()) {
                  val source: java.lang.String = pool.getSource()
                  if (!(source == "@Default")) {
                     val var32: DamageSource = this.getLastDamageSource()
                     if (var32 == null) {
                        continue
                     }

                     val var33: ResourceLocation = ResourceLocation.tryParse(source)
                     if (var33 == null) {
                        continue
                     }

                     if (!var32.is(ResourceKey.create(Registries.DAMAGE_TYPE, var33))) {
                        continue
                     }
                  } else {
                     val var34: DamageSource = this.getLastDamageSource()
                     if (var34 != null && var34.is(ModDamageTypes.REPAIR_TOOL)) {
                        continue
                     }
                  }

                  val var30: Int = pool.getRolls()

                  for (int var31 = 0; var31 < var30; var31++) {
                     val `$this$forEach$ivx`: java.lang.Iterable
                     for (Object element$ivx : $this$forEach$ivx) {
                        val entry: WreckageLootData.Entry = `element$ivx` as WreckageLootData.Entry
                        val random: Double = Random.Default.nextDouble()
                        val var36: Double
                        if (type === WreckageLootData.Pool.Type.DEFAULT) {
                           val var35: Double = entry.getChance()
                           val var10001: Any = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get()
                           var36 = var35 * (var10001 as java.lang.Number).doubleValue()
                        } else {
                           var36 = entry.getChance()
                        }

                        if (!(random > var36)) {
                           val var37: Item = ForgeRegistries.ITEMS.getValue(ResourceLocation(entry.getName())) as Item
                           if (var37 != null) {
                              val entity: ItemEntity = ItemEntity(
                                 this.level(), this.getX(), this.getY() + 1, this.getZ(), ItemStack(var37 as ItemLike, entry.getCount())
                              )
                              entity.setPickUpDelay(10)
                              this.level().addFreshEntity(entity as Entity)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public open fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, speed: Float, count: Int) {
      for (int var7 = 0; var7 < count; var7++) {
         val randomX: Float = 2 * (this.random.nextFloat() - 0.5F)
         val randomY: Float = 2 * (this.random.nextFloat() - 0.5F)
         val randomZ: Float = 2 * (this.random.nextFloat() - 0.5F)
         level.addParticle(
            particleOptions,
            pos.x + (randomPos * randomX).toDouble(),
            pos.y + (randomPos * randomY).toDouble(),
            pos.z + (randomPos * randomZ).toDouble(),
            (randomX * speed).toDouble(),
            (randomY * speed).toDouble(),
            (randomZ * speed).toDouble()
         )
      }
   }

   private fun emitClientParticle(intervalTicks: Int, particleOptions: ParticleOptions, heightScale: Float, spreadScale: Float, speed: Float) {
      if ((this.tickCount + (this.getId() and Integer.MAX_VALUE)) % intervalTicks == 0) {
         val var10002: Vec3 = Vec3(this.getX(), this.getY() + heightScale * this.getBbHeight(), this.getZ())
         val var10003: Float = spreadScale * this.getBbWidth()
         val var10004: Level = this.level()
         this.addRandomParticle(particleOptions, var10002, var10003, var10004, speed, 1)
      }
   }

   private fun lerpRotationToTarget(targetRotation: Quaternionf, lerpFactor: Float) {
      val currentRotation: Quaternionf = this.getQuaternion(1.0F)
      currentRotation.slerp(targetRotation as Quaternionfc, lerpFactor)
      this.setQuaternion(Quaterniond(currentRotation as Quaternionfc))
   }

   public open fun setQuaternion0(quaternion: Quaterniond) {
      this.setQxO(quaternion.x.toFloat())
      this.setQyO(quaternion.y.toFloat())
      this.setQzO(quaternion.z.toFloat())
      this.setQwO(quaternion.w.toFloat())
   }

   public open fun setQuaternion(quaternion: Quaterniond) {
      this.setQuaternionX(quaternion.x.toFloat())
      this.setQuaternionY(quaternion.y.toFloat())
      this.setQuaternionZ(quaternion.z.toFloat())
      this.setQuaternionW(quaternion.w.toFloat())
   }

   public open fun getQuaternion(tickDelta: Float): Quaternionf {
      return Quaternionf(
         Mth.lerp(tickDelta, this.getQxO(), this.getQuaternionX()),
         Mth.lerp(tickDelta, this.getQyO(), this.getQuaternionY()),
         Mth.lerp(tickDelta, this.getQzO(), this.getQuaternionZ()),
         Mth.lerp(tickDelta, this.getQwO(), this.getQuaternionW())
      )
   }

   public open fun getWreckTransform(partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         Mth.lerp(partialTicks.toDouble(), this.xo, this.getX()),
         Mth.lerp(partialTicks.toDouble(), this.yo + 0.6, this.getY() + 0.6),
         Mth.lerp(partialTicks.toDouble(), this.zo, this.getZ())
      )
      transform.rotate(this.getQuaternion(partialTicks) as Quaternionfc)
      return transform
   }

   public open fun getUpVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getWreckTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, 0.0, 1.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun getFrontVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getWreckTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun getRightVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getWreckTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, -1.0, 0.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun transformPosition(transform: Matrix4d, x: Double, y: Double, z: Double): Vector4d {
      val var10000: Vector4d = transform.transform(Vector4d(x, y, z, 1.0))
      return var10000
   }

   public open fun move(movementType: MoverType, movement: Vec3) {
      super.move(movementType, movement)
      if (!(this.getLastTickSpeed() < 0.3) && this.getCollisionCoolDown() <= 0) {
         if (this.verticalCollision && Mth.abs(this.getLastTickVerticalSpeed().toFloat()) > 0.4) {
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
            }

            val var10001: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounceVertical(var10001)
         }

         if (this.horizontalCollision) {
            val var3: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
            this.bounceHorizontal(var3)
            if (!this.level().isClientSide) {
               this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
            }
         }
      }
   }

   public fun bounceHorizontal(direction: Direction) {
      val var10000: Axis = direction.getAxis()
      switch (var10000 == null ? -1 : TurretWreckEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         case 1:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.99, 0.99))
            break
         case 2:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.8))
         default:
      }
   }

   public fun bounceVertical(direction: Direction) {
      this.setCollisionCoolDown(4)
      if (direction.getAxis() === Axis.Y) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, -0.8, 0.9))
      }
   }

   public fun crushEntities() {
      if (!this.isRemoved()) {
         val vec3: Vec3 = this.getDeltaMovement()
         val `$this$filter$iv`: java.util.List = this.level()
            .getEntities(EntityTypeTest.forClass(Entity.class), this.getBoundingBox().move(vec3), TurretWreckEntity::crushEntities$lambda$6)
         val var19: java.lang.Iterable = `$this$filter$iv`
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : var19) {
            var var29: Boolean
            val entity: Entity = f as Entity
            label80:
            if ((f as Entity).isAlive()) {
               val var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
               if (entity !is VehicleEntity
                  && entity !is Boat
                  && entity !is Minecart
                  && (entity !is TurretWreckEntity || (entity as TurretWreckEntity).tickCount <= 5)
                  && (entity !is LivingEntity || entity is Player && (entity as Player).isSpectator())) {
                  val var28: Any = VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
                  if (!CollectionsKt.contains(var28 as java.lang.Iterable, var10000.toString())) {
                     var29 = false
                     break label80
                  }
               }

               var29 = true
            } else {
               var29 = false
            }

            if (var29) {
               `destination$iv$iv`.add(f)
            }
         }

         for (Entity entityx : CollectionsKt.toList((java.util.List)destination$iv$iv)) {
            val entitySize: Double = entityx.getBoundingBox().getSize()
            val var22: Double = this.getBoundingBox().getSize()
            val v0: Vec3 = vec3.subtract(entityx.getDeltaMovement())
            val var10001: Vec3 = this.position().vectorTo(entityx.position())
            if (VectorToolKt.angleTo(v0, var10001) > 90.0) {
               return
            }

            if (this.getDeltaMovement().lengthSqr() < 0.09) {
               return
            }

            if (entityx !is LivingEntity || !(entityx as LivingEntity).hasEffect(ModMobEffects.STRIKE_PROTECTION.get() as MobEffect)) {
               val var24: Double
               val var26: Double
               if (entityx is VehicleEntity) {
                  var24 = Mth.clamp((double)((entityx as VehicleEntity).getMass() / 3.toFloat()), 0.25, 4.0)
                  var26 = Mth.clamp((double)(3.toFloat() / (entityx as VehicleEntity).getMass()), 0.25, 4.0)
               } else {
                  var24 = Mth.clamp(entitySize / var22, 0.25, 4.0)
                  var26 = Mth.clamp(var22 / entitySize, 0.25, 4.0)
               }

               val length: Float = v0.length().toFloat()
               val velAdd: Vec3 = v0.normalize().scale(0.8 * length.toDouble())
               if (!(length <= 0.3)) {
                  this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
                  val var30: RegistryAccess = this.level().registryAccess()
                  DamageHandlerKt.forceHurt(
                     entityx,
                     ModDamageTypes.causeVehicleStrikeDamage(var30, this, this),
                     (float)(var26 * 80.toDouble() * (Mth.abs(length).toDouble() - 0.3) * (Mth.abs(length).toDouble() - 0.3))
                  )
                  this.pushNew((double)-0.3F * var24 * velAdd.x, (double)-0.3F * var24 * velAdd.y, (double)-0.3F * var24 * velAdd.z)
                  if (entityx is VehicleEntity) {
                     val vec31: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                     (entityx as VehicleEntity).pushNew(var26 * vec31.x, var26 * vec31.y, var26 * vec31.z)
                  } else {
                     val var27: Vec3 = this.getDeltaMovement().normalize().scale(velAdd.length())
                     entityx.push(var26 * var27.x, var26 * var27.y, var26 * var27.z)
                  }
               }
            }
         }
      }
   }

   public open fun pushNew(pX: Double, pY: Double, pZ: Double) {
      this.setDeltaMovement(this.getDeltaMovement().add(pX, pY, pZ))
   }

   @JvmStatic
   fun `crushEntities$lambda$5`(`this$0`: TurretWreckEntity, entity: Entity): Boolean {
      if (entity != `this$0`) {
         if (entity.getVehicle() == null) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `crushEntities$lambda$6`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      QUATERNION_X = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      QUATERNION_Y = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      QUATERNION_Z = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      QUATERNION_W = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING)
      VEHICLE_NAME = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING)
      WRECK_VISUAL_ID = var10000
      var10000 = SynchedEntityData.defineId(TurretWreckEntity.class, EntityDataSerializers.STRING)
      CRUSH_POLICY_ID = var10000
      val var8: DamageModifier = DamageModifier.Companion
         .createDefaultModifier()
         .multiply(0.02F, ModDamageTypes.CUSTOM_EXPLOSION)
         .multiply(0.02F, ModDamageTypes.MINE)
         .multiply(0.02F, ModDamageTypes.PROJECTILE_EXPLOSION)
      val var10002: ResourceKey = DamageTypes.EXPLOSION
      DAMAGE_MODIFIER = var8.multiply(0.02F, var10002)
   }

   public companion object {
      public final val QUATERNION_X: EntityDataAccessor<Float>
      public final val QUATERNION_Y: EntityDataAccessor<Float>
      public final val QUATERNION_Z: EntityDataAccessor<Float>
      public final val QUATERNION_W: EntityDataAccessor<Float>
      public final val VEHICLE_NAME: EntityDataAccessor<String>
      public final val HEALTH: EntityDataAccessor<Float>
      public final val WRECK_VISUAL_ID: EntityDataAccessor<String>
      public final val CRUSH_POLICY_ID: EntityDataAccessor<String>
      private final val DAMAGE_MODIFIER: DamageModifier
      private const val LARGE_SMOKE_INTERVAL_TICKS: Int
      private const val CAMPFIRE_SMOKE_INTERVAL_TICKS: Int
      private const val HOT_CLOUD_INTERVAL_TICKS: Int
      private const val DARK_CLOUD_INTERVAL_TICKS: Int
   }
}
