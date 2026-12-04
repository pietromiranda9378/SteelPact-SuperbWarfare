package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.ParticleTool
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Math
import org.joml.Vector4d

public open class Tom6Entity(type: EntityType<Tom6Entity>, world: Level) : GeoVehicleEntity(type, world) {
   public final val hasMelon: Boolean
      public final get() {
         val var10000: GunData = this.getWeaponData()
         return var10000 != null && var10000.hasEnoughAmmoToShoot(this)
      }


   public final val weaponData: GunData?
      public final get() {
         return this.getGunData("MelonBomb")
      }


   public final val melonExplosionDamage: Float
      public final get() {
         val var10000: GunData = this.getWeaponData()
         return if (var10000 != null) var10000.get(GunProp.EXPLOSION_DAMAGE).doubleValue().toFloat() else 0.0F
      }


   public final val melonExplosionRadius: Float
      public final get() {
         val var10000: GunData = this.getWeaponData()
         return if (var10000 != null) var10000.get(GunProp.EXPLOSION_RADIUS).doubleValue().toFloat() else 0.0F
      }


   public open val mouseSensitivity: Double
      public open get() {
         return if (VehicleFreeCameraController.isActive()) 0.3 else 0.0
      }


   public override fun computeProperties(data: VehicleData, rawData: DefaultVehicleData): DefaultVehicleData {
      if (this.getHasMelon()) {
         rawData.setDestroyInfo(
            DestroyInfo(
               rawData.getDestroyInfo().getCrashPassengers(),
               rawData.getDestroyInfo().getExplodePassengers(),
               rawData.getDestroyInfo().getExplodeBlocks(),
               this.getMelonExplosionDamage(),
               this.getMelonExplosionRadius(),
               ParticleTool.ParticleType.HUGE
            )
         )
      }

      val var10000: DefaultVehicleData = super.computeProperties(data, rawData)
      return var10000
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val var10000: GunData = this.getWeaponData()
      if (var10000 == null) {
         return super.interact(player, hand)
      } else if (this.getHasMelon()) {
         return super.interact(player, hand)
      } else {
         val stack: ItemStack = player.getMainHandItem()
         val var6: AmmoConsumer = GunData.selectedAmmoConsumer$default(var10000, null, 1, null)
         if (!var6.isAmmoItem(stack)) {
            return super.interact(player, hand)
         } else {
            val level: Level = this.level()
            if (level is ServerLevel) {
               this.modifyGunData("MelonBomb", Tom6Entity::interact$lambda$0)
               (level as ServerLevel).playSound(player, this.getOnPos(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F)
            }

            return InteractionResult.SUCCESS
         }
      }
   }

   protected override fun afterVehicleTick() {
      super.afterVehicleTick()
      val passenger: Entity = this.getFirstPassenger()
      if (this.upInputDown() && !this.onGround() && this.getHasMelon() && passenger is Player) {
         val worldPosition: Vector4d = this.transformPosition(this.getVehicleTransform(1.0F), 0.0, 0.3, 0.0)
         val var5: Level = this.level()
         val var10000: ServerLevel = var5 as? ServerLevel
         if ((var5 as? ServerLevel) == null) {
            return
         }

         this.modifyGunData("MelonBomb", Tom6Entity::afterVehicleTick$lambda$1)
         this.level().playSound(null, this.getOnPos(), SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 1.0F, 1.0F)
         this.setUpInputDown(false)
      }
   }

   public override fun engineRunning(): Boolean {
      return this.getFirstPassenger() != null && Math.abs(this.getDeltaMovement().length()) > 0.0
   }

   public override fun getEngineSoundVolume(): Float {
      return this.getDeltaMovement().length().toFloat()
   }

   public override fun getSensitivity(original: Double, zoom: Boolean, seatIndex: Int, isOnGround: Boolean): Double {
      return if (VehicleFreeCameraController.isActive()) 0.0 else 0.6
   }

   public override fun useAircraftCamera(seatIndex: Int): Boolean {
      return VehicleFreeCameraController.isActive() && !ClientEventHandler.zoom
   }

   @JvmStatic
   fun `interact$lambda$0`(`$player`: Player, data: GunData) {
      GunData.reloadAmmo$default(data, `$player` as Entity, false, 2, null)
   }

   @JvmStatic
   fun `afterVehicleTick$lambda$1`(`this$0`: Tom6Entity, `$passenger`: Entity, `$level`: ServerLevel, `$worldPosition`: Vector4d, data: GunData) {
      val var10003: Entity = `this$0`
      val var10006: Vec3 = Vec3(`$worldPosition`.x, `$worldPosition`.y, `$worldPosition`.z)
      val var10007: Vec3 = `this$0`.getDeltaMovement()
      data.shoot(
         ShootParameters(
            var10003, `$passenger`, `$level`, var10006, var10007, data, 0.0, false, null, null, false, null, null, null, null, null, null, 130048, null
         )
      )
   }
}
