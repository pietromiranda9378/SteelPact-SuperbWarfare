package com.atsuishio.superbwarfare.client.weapon

import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.api.vehicle.weapon.ResolvedVehicleWeaponSchedule
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleProfile
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleProviders
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.GunsTool
import java.util.HashMap
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
internal object HighRateAmmoHud {
   private final val entries: HashMap<com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud.Channel, HighRateAmmoCountdown> = HashMap()
   private final var pilot: Player?
   private final var mount: Entity?
   private final var seat: Int = -1
   private final var hotbar: Int = -1
   private final var primary: Int = -1
   private final var secondary: Int = -1
   private final var frame: Long = System.nanoTime()

   @SubscribeEvent
   @JvmStatic
   public fun renderStart(event: RenderTickEvent) {
      if (event.phase === Phase.START) {
         frame = System.nanoTime()
         if (!entries.isEmpty()) {
            INSTANCE.syncContext()
         }
      }
   }

   private fun syncContext() {
      var player: LocalPlayer
      var riding: Entity
      var vehicle: VehicleEntity
      var index: Int
      var var8: Int
      label55: {
         player = Minecraft.getInstance().player
         riding = if (player != null) player.getVehicle() else null
         vehicle = riding as? VehicleEntity
         index = if ((riding as? VehicleEntity) != null) (riding as? VehicleEntity).getSeatIndex(player as Entity) else -1
         if (player != null) {
            val var10000: Inventory = player.getInventory()
            if (var10000 != null) {
               var8 = var10000.selected
               break label55
            }
         }

         var8 = -1
      }

      if (index >= 0) {
         var8 = vehicle.getPrimaryWeaponIndex(index)
      } else {
         var8 = -1
      }

      if (index >= 0) {
         val var10: Int = vehicle.getSecondaryWeaponIndex(index)
         var8 = (var10 ?: -1).toInt()
      } else {
         var8 = -1
      }

      if (player != pilot || riding != mount || index != seat || var8 != hotbar || var8 != primary || var8 != secondary) {
         entries.clear()
         pilot = player as Player
         mount = riding
         seat = index
         hotbar = var8
         primary = var8
         secondary = var8
      }
   }

   private fun read(
      channel: com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud.Channel,
      id: Any,
      gun: GunData,
      raw: Int,
      reset: Boolean,
      rate: () -> Long
   ): Int {
      if (entries.isEmpty()) {
         this.syncContext()
      }

      val `$this$getOrPut$iv`: java.util.Map = entries
      val `value$iv`: Any = entries.get(channel)
      val var10000: Any
      if (`value$iv` == null) {
         val var12: Any = HighRateAmmoCountdown()
         `$this$getOrPut$iv`.put(channel, var12)
         var10000 = var12
      } else {
         var10000 = `value$iv`
      }

      return (var10000 as HighRateAmmoCountdown).readFeed(id, gun.selectedFireMode.get(), gun.selectedAmmoType.get(), raw, frame, reset, rate)
   }

   public fun hand(data: GunData, raw: Int): Int {
      val var10000: UUID = GunsTool.INSTANCE.getGunUUID(data.stack)
      return if (var10000 == null)
         raw
         else
         this.read(HighRateAmmoHud.Channel(null, null, data.useBackpackAmmo()), var10000, data, raw, data.reloading(), HighRateAmmoHud::hand$lambda$0)
   }

   public fun handRate(data: GunData): Long {
      return data.get(GunProp.RPM).intValue().toLong() + ClientEventHandler.customRpm
   }

   public fun selected(vehicle: VehicleEntity, player: Player?): Int {
      val var10000: GunData = vehicle.getGunData(player as Entity)
      if (var10000 == null) {
         return 0
      } else {
         val raw: Int = vehicle.getAmmo(var10000)
         return if (player == null) raw else vehicle$default(this, vehicle, player, var10000, raw, null, false, 48, null)
      }
   }

   public fun vehicle(vehicle: VehicleEntity, player: Player, gun: GunData, raw: Int, group: List<String>? = null, reloading: Boolean = gun.reloading()): Int {
      if (gun.vehicleWeaponIdentity == null) {
         return raw
      } else {
         val name: java.lang.String = gun.vehicleWeaponIdentity
         if (GunData.selectedAmmoConsumer$default(gun, null, 1, null).getType() === AmmoConsumer.AmmoConsumeType.ENERGY) {
            return raw
         } else {
            var var10000: java.util.List = group
            if (group == null) {
               var10000 = if (AircraftGunPodGroups.INSTANCE.isAlias(name)) AircraftGunPodGroups.INSTANCE.members(vehicle, name) else null
            }

            val channel: HighRateAmmoHud.Channel = HighRateAmmoHud.Channel(name, var10000, gun.useBackpackAmmo())
            val var10002: UUID = vehicle.getUUID()
            return this.read(channel, var10002, gun, raw, reloading, HighRateAmmoHud::vehicle$lambda$1)
         }
      }
   }

   @JvmStatic
   fun `hand$lambda$0`(`$data`: GunData): Long {
      return HighRateAmmoCountdown.Companion.debitRate(INSTANCE.handRate(`$data`), `$data`.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
   }

   @JvmStatic
   fun `vehicle$lambda$1$rate`(names: MutableList<java.lang.String>, `$vehicle`: VehicleEntity, `$player`: Player, member: java.lang.String): Long {
      val index: Int = names.indexOf(member)
      val var6: VehicleWeaponScheduleProfile
      if (index >= 0) {
         val var10000: ResolvedVehicleWeaponSchedule = VehicleWeaponScheduleProviders.INSTANCE
            .resolve$superbwarfare(`$vehicle`, `$player` as LivingEntity, index)
         var6 = if (var10000 != null) var10000.getProfile() else null
      } else {
         var6 = null
      }

      val var7: Long
      if (var6 != null) {
         var7 = var6.getEventRpm()
      } else {
         val var8: GunData = `$vehicle`.getGunData(member)
         var7 = if (var8 != null) var8.get(GunProp.RPM).intValue() else 0L
      }

      return var7
   }

   @JvmStatic
   fun `vehicle$lambda$1`(`$vehicle`: VehicleEntity, `$player`: Player, `$members`: java.util.List, `$name`: java.lang.String, `$gun`: GunData): Long {
      val names: java.util.List = `$vehicle`.getWeaponIds(`$vehicle`.getSeatIndex(`$player` as Entity))
      val var10000: Long
      if (`$members` == null) {
         var10000 = HighRateAmmoCountdown.Companion
            .debitRate(vehicle$lambda$1$rate(names, `$vehicle`, `$player`, `$name`), `$gun`.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
      } else {
         var total: Long = 0L
         var highRate: Boolean = false

         for (java.lang.String member : $members) {
            val rpm: Long = vehicle$lambda$1$rate(names, `$vehicle`, `$player`, member)
            if (rpm > 1800L) {
               highRate = true
            }

            val var14: GunData = `$vehicle`.getGunData(member)
            total += HighRateAmmoCountdown.Companion.unitsPerMinute(rpm, if (var14 != null) var14.get(GunProp.AMMO_COST_PER_SHOOT).intValue() else 0)
         }

         var10000 = if (highRate) total else 0L
      }

      return var10000
   }

   private data class Channel(weapon: String?, group: List<String>?, reserve: Boolean) {
      public final val weapon: String?
      public final val group: List<String>?
      public final val reserve: Boolean

      init {
         this.weapon = weapon
         this.group = group
         this.reserve = reserve
      }

      public operator fun component1(): String? {
         return this.weapon
      }

      public operator fun component2(): List<String>? {
         return this.group
      }

      public operator fun component3(): Boolean {
         return this.reserve
      }

      public fun copy(weapon: String? = this.weapon, group: List<String>? = this.group, reserve: Boolean = this.reserve): com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud.Channel {
         return HighRateAmmoHud.Channel(weapon, group, reserve)
      }

      public override fun toString(): String {
         return "Channel(weapon=${this.weapon}, group=${this.group}, reserve=${this.reserve})"
      }

      public override fun hashCode(): Int {
         return ((if (this.weapon == null) 0 else this.weapon.hashCode()) * 31 + (if (this.group == null) 0 else this.group.hashCode())) * 31
            + java.lang.Boolean.hashCode(this.reserve)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is HighRateAmmoHud.Channel) {
            return false
         } else {
            val var2: HighRateAmmoHud.Channel = other as HighRateAmmoHud.Channel
            if (!(this.weapon == (other as HighRateAmmoHud.Channel).weapon)) {
               return false
            } else if (!(this.group == var2.group)) {
               return false
            } else {
               return this.reserve == var2.reserve
            }
         }
      }
   }
}
