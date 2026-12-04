package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import java.util.UUID
import kotlin.jvm.functions.Function1
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Math

public class TowEntity(type: EntityType<TowEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public final var loaded: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOADED, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LOADED, this, $$delegatedProperties[0], var1)
      }


   public final var reloadCooldown: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1], var1)
      }


   protected override fun defineSynchedData() {
      super.defineSynchedData()
      val `$this$defineSynchedData_u24lambda_u240`: SynchedEntityData = this.entityData
      this.entityData.define(LOADED, false)
      `$this$defineSynchedData_u24lambda_u240`.define(RELOAD_COOLDOWN, 0)
   }

   @JvmStatic
   fun `getLoaded$delegate`(var0: TowEntity): Any {
      return LOADED
   }

   @JvmStatic
   fun `getReloadCooldown$delegate`(var0: TowEntity): Any {
      return RELOAD_COOLDOWN
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("State", this.getLoaded())
      compound.putInt("ReloadCoolDown", this.getReloadCooldown())
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.setLoaded(compound.getBoolean("State"))
      this.setReloadCooldown(compound.getInt("ReloadCoolDown"))
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val var10000: GunData = this.getGunData(0)
      if (var10000 == null) {
         return InteractionResult.SUCCESS
      } else {
         val coolDown: Int = Math.ceil.toInt()(20.0F / (this.vehicleWeaponRpm(0).toFloat() / 60.toFloat()))
         val stack: ItemStack = player.getMainHandItem()
         if (var10000.hasEnoughAmmoToShoot(player as Entity)) {
            this.setLoaded(true)
            return super.interact(player, hand)
         } else {
            if (!this.getLoaded()) {
               val var7: AmmoConsumer = GunData.selectedAmmoConsumer$default(var10000, null, 1, null)
               if (!var7.isAmmoItem(stack)) {
                  return super.interact(player, hand)
               }

               if (this.level() is ServerLevel && this.getReloadCooldown() == 0) {
                  this.modifyGunData(0, TowEntity::interact$lambda$1)
                  this.setLoaded(true)
                  VehicleReloadAudio.playOperatorCue(
                     player as Entity, ModSounds.TYPE_63_RELOAD.get() as SoundEvent, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
                  )
               } else {
                  player.displayClientMessage(
                     Component.literal(
                        "${FormatTool.format1DZ$default((double)(coolDown - this.getReloadCooldown()) / 20.toDouble(), null, 2, null)} / ${FormatTool.format1DZ$default(
                           coolDown.toDouble() / 20.toDouble(), null, 2, null
                        )}"
                     ) as Component,
                     true
                  )
               }
            } else {
               this.setLoaded(false)
            }

            return InteractionResult.SUCCESS
         }
      }
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      if (this.getReloadCooldown() > 0) {
         this.setReloadCooldown(this.getReloadCooldown() + -1)
      }
   }

   public override fun getRetrieveItems(): List<ItemStack> {
      val list: ArrayList = ArrayList()
      list.add(ItemStack(ModItems.TOW_DEPLOYER.get() as ItemLike))
      val data: GunData = this.getGunData(0)
      if (this.getLoaded() && data != null) {
         val stack: ItemStack = GunData.selectedAmmoConsumer$default(data, null, 1, null).stack().copyWithCount(data.withdrawAmmoCount())
         if (!stack.isEmpty()) {
            list.add(stack.copy())
         }
      }

      return list
   }

   public override fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val result: ShotResult = super.vehicleShootResult(living, uuid, targetPos)
      if (!result.isAccepted()) {
         return result
      } else {
         val barrelVector: Vec3 = this.getBarrelVector(1.0F)
         val pos: Vec3 = this.getShootPos(living as Entity, 1.0F).add(barrelVector.scale(-0.5))
         val ab: AABB = AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0))
         this.setReloadCooldown(Math.ceil.toInt()(20.0F / (this.vehicleWeaponRpm(0).toFloat() / 60.toFloat())))

         for (Entity entity : this.level().getEntities(EntityTypeTest.forClass(Entity.class), ab, TowEntity::vehicleShootResult$lambda$3)) {
            val var10001: RegistryAccess = entity.level().registryAccess()
            entity.hurt(ModDamageTypes.causeBurnDamage(var10001, living as Entity), 30.toFloat() - 2.toFloat() * entity.distanceTo(this))
            val force: Double = 4 - 0.7 * entity.distanceTo(this)
            entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
         }

         val var13: Level = this.level()
         if (var13 is ServerLevel) {
            val var10000: Vec3 = VectorToolKt.unaryMinus(barrelVector)
            ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, var13 as ServerLevel, this)
            ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, var13 as ServerLevel, this)
         }

         return result
      }
   }

   public override fun destroy() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val x: Double = this.getX()
         val y: Double = this.getY()
         val z: Double = this.getZ()
         val var10001: Vec3 = this.position()
         ParticleTool.spawnMiniExplosionParticles$default(level, var10001, false, 4, null)
         val mortar: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(ModItems.MORTAR_BARREL.get() as ItemLike))
         mortar.setPickUpDelay(10)
         (level as ServerLevel).addFreshEntity(mortar as Entity)
      }

      super.destroy()
      this.discard()
   }

   @JvmStatic
   fun `interact$lambda$1`(`$player`: Player, data: GunData) {
      GunData.reloadAmmo$default(data, `$player` as Entity, false, 2, null)
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$2`(`this$0`: TowEntity, target: Entity): Boolean {
      return target != `this$0` && target != `this$0`.getFirstPassenger() && target.getVehicle() == null
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$3`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.BOOLEAN)
      LOADED = var10000
      var10000 = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.INT)
      RELOAD_COOLDOWN = var10000
   }

   public companion object {
      public final val LOADED: EntityDataAccessor<Boolean>
      public final val RELOAD_COOLDOWN: EntityDataAccessor<Int>
   }
}
