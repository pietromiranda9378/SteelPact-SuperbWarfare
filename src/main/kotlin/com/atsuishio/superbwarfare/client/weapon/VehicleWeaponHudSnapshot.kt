package com.atsuishio.superbwarfare.client.weapon

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.api.aircraft.AircraftWeaponPresentation
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionInput
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemMetadata
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import java.util.ArrayList
import java.util.HashSet
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.registries.ForgeRegistries

@OnlyIn(Dist.CLIENT)
public data class VehicleWeaponHudSnapshot(seatIndex: Int, systems: List<VehicleWeaponHudSystem>, secondaryHoldProgress: Float?, ammoCycleKeyLabel: Component) {
   public final val seatIndex: Int
   public final val systems: List<VehicleWeaponHudSystem>
   public final val secondaryHoldProgress: Float?
   public final val ammoCycleKeyLabel: Component

   init {
      this.seatIndex = seatIndex
      this.systems = systems
      this.secondaryHoldProgress = secondaryHoldProgress
      this.ammoCycleKeyLabel = ammoCycleKeyLabel
   }

   public operator fun component1(): Int {
      return this.seatIndex
   }

   public operator fun component2(): List<VehicleWeaponHudSystem> {
      return this.systems
   }

   public operator fun component3(): Float? {
      return this.secondaryHoldProgress
   }

   public operator fun component4(): Component {
      return this.ammoCycleKeyLabel
   }

   public fun copy(
      seatIndex: Int = this.seatIndex,
      systems: List<VehicleWeaponHudSystem> = this.systems,
      secondaryHoldProgress: Float? = this.secondaryHoldProgress,
      ammoCycleKeyLabel: Component = this.ammoCycleKeyLabel
   ): VehicleWeaponHudSnapshot {
      return VehicleWeaponHudSnapshot(seatIndex, systems, secondaryHoldProgress, ammoCycleKeyLabel)
   }

   public override fun toString(): String {
      return "VehicleWeaponHudSnapshot(seatIndex=${this.seatIndex}, systems=${this.systems}, secondaryHoldProgress=${this.secondaryHoldProgress}, ammoCycleKeyLabel=${this.ammoCycleKeyLabel})"
   }

   public override fun hashCode(): Int {
      return (
               (Integer.hashCode(this.seatIndex) * 31 + this.systems.hashCode()) * 31
                  + (if (this.secondaryHoldProgress == null) 0 else this.secondaryHoldProgress.hashCode())
            )
            * 31
         + this.ammoCycleKeyLabel.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is VehicleWeaponHudSnapshot) {
         return false
      } else {
         val var2: VehicleWeaponHudSnapshot = other as VehicleWeaponHudSnapshot
         if (this.seatIndex != (other as VehicleWeaponHudSnapshot).seatIndex) {
            return false
         } else if (!(this.systems == var2.systems)) {
            return false
         } else if (!(this.secondaryHoldProgress == var2.secondaryHoldProgress)) {
            return false
         } else {
            return this.ammoCycleKeyLabel == var2.ammoCycleKeyLabel
         }
      }
   }

      public companion object {
      public fun capture(vehicle: VehicleEntity, player: Player): VehicleWeaponHudSnapshot? {
         val seat: Int = vehicle.getSeatIndex(player as Entity)
         if (vehicle.level().isClientSide
            && player.getVehicle() === vehicle
            && player.level() === vehicle.level()
            && player.isAlive()
            && !player.isSpectator()
            && !player.isRemoved()
            && !vehicle.isRemoved()
            && !vehicle.isWreck()
            && seat >= 0
            && vehicle.getNthEntity(seat) === player) {
            val names: java.util.List = vehicle.getWeaponIds(seat)
            val groupedAircraft: Boolean = AircraftArmamentManager.definition(vehicle) != null
            val bankTypes: java.util.Map = if (groupedAircraft && seat == 0) AircraftGunPodGroups.INSTANCE.pilotBankTypes(vehicle) else MapsKt.emptyMap()
            val indices: java.lang.Iterable = bankTypes.values()
            val primary: java.util.Collection = HashSet()

            for (Object element$iv : indices) {
               CollectionsKt.addAll(primary, CollectionsKt.drop(vehicleTypeId as java.util.List, 1))
            }

            val var90: java.util.List = VehicleWeaponHudMetadata.INSTANCE.equippedIndices(names, VehicleWeaponHudSnapshot.Companion::capture$lambda$1)
            val var91: Int = vehicle.getPrimaryWeaponIndex(seat)
            val var92: Int = vehicle.getSecondaryWeaponIndex(seat)
            val var93: PassengerWeaponStationBinding = vehicle.computed().getPassengerWeaponStationBinding()
            val var10000: ResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())
            val var94: java.lang.String = if (var10000 != null) var10000.toString() else null
            val var97: java.lang.Iterable = var90
            val `destination$iv$iv`: java.util.Collection = ArrayList()
            var `index$iv$iv$iv`: Int = 0

            for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
               val var24: Int = `index$iv$iv$iv`++
               if (var24 < 0) {
                  CollectionsKt.throwIndexOverflow()
               }

               val index: Int = (`item$iv$iv$iv` as java.lang.Number).toInt()
               val name: java.lang.String = names.get(index) as java.lang.String
               val var132: GunData = vehicle.getGunData(name)
               val var148: VehicleWeaponHudSystem
               if (var132 == null) {
                  var148 = null
               } else {
                  val displayNumber: Int = if (groupedAircraft) var24 + 1 else index + 1
                  val store: AircraftWeaponPresentation = AircraftArmamentManager.weaponPresentation(vehicle, name)
                  val var133: java.util.List = bankTypes.get(name) as java.util.List
                  val var134: java.util.List = if (var133 != null) (if (var133.size() > 1) var133 else null) else null
                  var var135: java.util.List = AircraftArmamentManager.groupMembers(vehicle, name)
                  if (var135 == null) {
                     var135 = var134
                  }

                  val var138: Int
                  if (var135 != null) {
                     val ammo: java.lang.Iterable = var135
                     val var42: VehicleWeaponHudMetadata = VehicleWeaponHudMetadata.INSTANCE
                     val `destination$iv$ivx`: java.util.Collection = ArrayList()

                     for (Object element$iv$iv$iv : ammo) {
                        val var136: GunData = vehicle.getGunData(`destination$iv$iv` as java.lang.String)
                        val var137: Pair = if (var136 != null) TuplesKt.to(var136.ammo.get(), var136.reload.time()) else null
                        if (var137 != null) {
                           `destination$iv$ivx`.add(var137)
                        }
                     }

                     var138 = var42.groupReloadTicks(`destination$iv$ivx` as MutableList<Pair<Integer, Integer>>)
                  } else {
                     var138 = RangesKt.coerceAtLeast(var132.reload.time(), 0)
                  }

                  if (store != null) {
                     var var156: Component
                     var var159: VehicleWeaponHudKind
                     var var161: Int
                     var var162: Boolean
                     var var10010: Boolean
                     run label218@{
                        var148 = new VehicleWeaponHudSystem
                        val var155: MutableComponent = Component.literal(store.getName())
                        var156 = var155 as Component
                        var159 = VehicleWeaponHudKind.UNKNOWN
                        var161 = if (AircraftGunPodGroups.INSTANCE.isAlias(name))
                           HighRateAmmoHud.vehicle$default(HighRateAmmoHud.INSTANCE, vehicle, player, var132, store.getAmmo(), null, var138 > 0, 16, null)
                           else
                           store.getAmmo()
                        var162 = index == var91
                        if (var92 != null) {
                           if (index == var92) {
                              var10010 = true
                              return@label218
                           }
                        }

                        var10010 = false
                     }

                     var148./* $VF: Unable to resugar constructor */<init>(
                        index,
                        name,
                        var156,
                        var159,
                        var161,
                        null,
                        false,
                        var162,
                        var10010,
                        false,
                        var138,
                        store.getCategory(),
                        displayNumber,
                        store.getGuidance(),
                        0,
                        16384,
                        null
                     )
                  } else {
                     var nominal: NominalBallisticsDescriptor
                     var var98: DefaultGunData
                     run label260@{
                        var98 = var132.getDefault()
                        nominal = var98.getNominalBallistics()
                        if (nominal != null) {
                           val var139: java.lang.String = nominal.getProjectileProfile()
                           if (var139 != null) {
                              val var141: DefaultProjectileProfile = CustomData.PROJECTILE_PROFILE.get(var139)
                              var140 = if (var141 != null) var141.getCombat() else null
                              return@label260
                           }
                        }

                        var140 = null
                     }

                     var var152: java.lang.String
                     run label255@{
                        if (var140 != null) {
                           val var10003: ResourceLocation = var140.getWeaponId()
                           if (var10003 != null) {
                              var152 = var10003.toString()
                              return@label255
                           }
                        }

                        var152 = null
                     }

                     var var100: WeaponSystemKind
                     run label250@{
                        var100 = WeaponSystemMetadata.Companion.resolve(var94, name, var152, VehicleWeaponHudSnapshot.Companion::capture$lambda$15$lambda$7)
                        if (var93 != null) {
                           val var142: PassengerWeaponStationBinding = if (var93.containsWeapon(name)) var93 else null
                           if (var142 != null) {
                              var143 = var142.getWeaponKind()
                              return@label250
                           }
                        }

                        var143 = null
                     }

                     run label244@{
                        if (var134 != null) {
                           val var112: java.lang.Iterable = var134
                           val it: VehicleWeaponHudAmmo.Companion = VehicleWeaponHudAmmo.Companion
                           val `destination$iv$ivx`: java.util.Collection = ArrayList()

                           for (Object element$iv$iv$ivx : var112) {
                              val var144: GunData = vehicle.getGunData(`element$iv$iv$ivx` as java.lang.String)
                              val var145: VehicleWeaponHudAmmo = if (var144 != null) capture$lambda$15$ammoOf(var144) else null
                              if (var145 != null) {
                                 `destination$iv$ivx`.add(var145)
                              }
                           }

                           var146 = it.combined(`destination$iv$ivx` as MutableList<VehicleWeaponHudAmmo>)
                           if (var146 != null) {
                              return@label244
                           }
                        }

                        var146 = capture$lambda$15$ammoOf(var132)
                     }

                     var var150: MutableComponent
                     var var10001: java.lang.String
                     run label233@{
                        var147 = index
                        var10001 = name
                        val var10002: java.lang.String = var98.getName()
                        if (var10002 != null) {
                           val var67: Boolean = !StringsKt.isBlank(var10002)
                           var147 = index
                           var10001 = name
                           val var149: java.lang.String = if (var67) var10002 else null
                           if ((if (var67) var10002 else null) != null) {
                              val var126: MutableComponent = Component.translatable(var149, new Object[]{""})
                              var147 = index
                              var10001 = name
                              var150 = var126
                              if (var126 != null) {
                                 return@label233
                              }
                           }
                        }

                        var150 = Component.literal(name)
                     }

                     val var151: Component = var150 as Component
                     val var153: VehicleWeaponHudKind = VehicleWeaponHudMetadata.INSTANCE
                        .kind(
                           var143,
                           if (var140 != null) var140.getHullDamageClass() else null,
                           if (nominal != null) nominal.getProjectileType() else null,
                           var100,
                           if (var140 != null) var140.getCaliberMm() else null
                        )
                     var var10004: Int = var146.getLoaded()
                     if (var10004 != null) {
                        val var106: Int = var10004.toInt()
                        var10004 = if (var132.useBackpackAmmo())
                           var106
                           else
                           HighRateAmmoHud.INSTANCE.vehicle(vehicle, player, var132, var106, var134, var138 > 0)
                     } else {
                        var10004 = null
                     }

                     var var10005: Int = var146.getReserve()
                     if (var10005 != null) {
                        val var107: Int = var10005.toInt()
                        var10005 = if (var132.useBackpackAmmo())
                           HighRateAmmoHud.INSTANCE.vehicle(vehicle, player, var132, var107, var134, var138 > 0)
                           else
                           var107
                     } else {
                        var10005 = null
                     }

                     var var10006: Boolean
                     var var10007: Boolean
                     var var10008: Boolean
                     run label225@{
                        var10006 = var146.getInfinite()
                        var10007 = index == var91
                        if (var92 != null) {
                           if (index == var92) {
                              var10008 = true
                              return@label225
                           }
                        }

                        var10008 = false
                     }

                     var148 = VehicleWeaponHudSystem(
                        var147,
                        var10001,
                        var151,
                        var153,
                        var10004,
                        var10005,
                        var10006,
                        var10007,
                        var10008,
                        VehicleWeaponHudMetadata.INSTANCE.supportsAmmoCycle(var132.get(GunProp.AMMO_CONSUMER).size()),
                        var138,
                        null,
                        displayNumber,
                        null,
                        if (var134 != null) var134.size() else 1,
                        10240,
                        null
                     )
                  }
               }

               if (var148 != null) {
                  `destination$iv$iv`.add(var148)
               }
            }

            val var96: java.util.List = `destination$iv$iv` as java.util.List
            val var157: java.lang.Float = VehicleWeaponSelectionInput.holdProgress(vehicle, player)
            val var160: MutableComponent = ModKeyMappings.VEHICLE_CYCLE_AMMO.getTranslatedKeyMessage().copy()
            return VehicleWeaponHudSnapshot(seat, var96, var157, var160 as Component)
         } else {
            return null
         }
      }

      @JvmStatic
      fun `capture$lambda$1`(`$twins`: HashSet, `$vehicle`: VehicleEntity, name: java.lang.String): Boolean {
         return !`$twins`.contains(name) && `$vehicle`.getGunData(name) != null && AircraftArmamentManager.selectableWeapon(`$vehicle`, name)
      }

      @JvmStatic
      fun `capture$lambda$15$lambda$7`(it: java.lang.String): WeaponSystemMetadata {
         return CustomData.WEAPON_SYSTEM_METADATA.get(it)
      }

      @JvmStatic
      fun `capture$lambda$15$ammoOf`(feed: GunData): VehicleWeaponHudAmmo {
         return VehicleWeaponHudAmmo.Companion
            .from(
               feed.get(GunProp.MAGAZINE).toInt(),
               feed.ammo.get(),
               feed.backupAmmoCount.get(),
               GunData.selectedAmmoConsumer$default(feed, null, 1, null).getType() === AmmoConsumer.AmmoConsumeType.INFINITE
            )
      }
   }
}
