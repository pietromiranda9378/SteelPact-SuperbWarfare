package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.audio.FireLoopFarCue
import com.atsuishio.superbwarfare.api.audio.SpatialAudio
import com.atsuishio.superbwarfare.data.gun.FireLoopInfo
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.diagnostics.VehicleWeaponAudioDiagnostics
import java.util.HashMap
import java.util.LinkedHashMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

internal class VehicleGunAudioService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   private final val fireLoopFarCues: HashMap<ResourceLocation, Long>

   init {
      this.vehicle = vehicle
      this.fireLoopFarCues = new HashMap<>()
   }

   public fun play(living: LivingEntity?, weaponName: String) {
      val var10000: GunData = this.vehicle.getGunData(weaponName)
      if (var10000 != null) {
         this.play(living, var10000, this.vehicle.getShootPos(weaponName, 1.0F))
      }
   }

   public fun play(living: LivingEntity?, seatIndex: Int) {
      val var10000: GunData = this.vehicle.getGunData(seatIndex)
      if (var10000 != null) {
         this.play(living, var10000, this.vehicle.getShootPos(living as Entity, 1.0F))
      }
   }

   public fun play(living: LivingEntity?, gunData: GunData?, pos: Vec3?) {
      val weaponHeat: Level = this.vehicle.level()
      val var10000: ServerLevel = weaponHeat as? ServerLevel
      if ((weaponHeat as? ServerLevel) != null) {
         if (gunData != null) {
            val soundInfo: SoundInfo = gunData.get(GunProp.SOUND_INFO)
            val var28: FireLoopInfo = soundInfo.getFireLoop()
            if (var28 != null) {
               VehicleWeaponAudioDiagnostics.recordServer(
                  this.vehicle,
                  living,
                  gunData,
                  "VEHICLE_FIRE_3P",
                  VehicleWeaponAudioDiagnostics.Disposition.FALLBACK_SUPPRESSED,
                  soundInfo.fire3P,
                  "fire_loop"
               )
               if (pos != null) {
                  val var10001: Entity = this.vehicle
                  val var33: java.lang.Float = soundInfo.volume
                  val var34: Float = var33.floatValue()
                  val var38: Boolean = !java.lang.Float.isInfinite(var34) && !java.lang.Float.isNaN(var34) && var34 > 0.0F
                  FireLoopFarCue.shot(
                     var10000, var10001, var28, pos, if ((if (var38) var33 else null) != null) if (var38) var33 else null else 1.0F, this.fireLoopFarCues
                  )
               }
            } else {
               val var29: Int = Math.round.toInt()(gunData.heat.get())
               val pitch: Float = if (var29 <= 60) 1.0F else (float)(1 - 0.011 * Math.abs(60 - var29))
               val var30: Entity
               if (living == null || living.getVehicle() === this.vehicle && living.getVehicle() != null) {
                  var30 = (if (living != null && gunData.item.nativeFireSoundOwnsListener(gunData, living as Entity)) living else null) as Entity
               } else {
                  var30 = null
               }

               val soundRadius: Double = gunData.get(GunProp.SOUND_RADIUS).doubleValue()
               val fire3P: SoundEvent = soundInfo.fire3P
               val fire3PFar: SoundEvent = soundInfo.fire3PFar
               val fire3PVeryFar: SoundEvent = soundInfo.getFire3PVeryFar()
               val soundsByLocation: LinkedHashMap = LinkedHashMap()
               play$addSound(
                  soundsByLocation, this, living, gunData, fire3P, (float)(soundRadius * 0.4F.toDouble() * soundInfo.fire3PGain.toDouble()), "VEHICLE_FIRE_3P"
               )
               play$addSound(
                  soundsByLocation, this, living, gunData, fire3PFar, (float)(soundRadius * 0.7F.toDouble() * soundInfo.fire3PFarGain.toDouble()), "VEHICLE_FIRE_FAR"
               )
               play$addSound(
                  soundsByLocation,
                  this,
                  living,
                  gunData,
                  fire3PVeryFar,
                  (float)(soundRadius * soundInfo.getFire3PVeryFarGain().toDouble()),
                  "VEHICLE_FIRE_VERY_FAR"
               )
               if (pos != null) {
                  for (Object var41 : soundsByLocation.values()) {
                     var sound: SoundEvent
                     var v: Float
                     var var22: java.lang.String
                     var var42: LivingEntity
                     label107: {
                        val var19: Triple = var41 as Triple
                        sound = (var41 as Triple).component1() as SoundEvent
                        v = ((var41 as Triple).component2() as java.lang.Number).floatValue()
                        var22 = var19.component3() as java.lang.String
                        var42 = var30 as LivingEntity
                        if (var30 as LivingEntity != null) {
                           var42 = var42.getUUID()
                           if (var42 != null) {
                              break label107
                           }
                        }

                        var42 = "<none>"
                     }

                     VehicleWeaponAudioDiagnostics.recordServer(
                        this.vehicle, living, gunData, var22, VehicleWeaponAudioDiagnostics.Disposition.PLAYED, sound, "radius=$v pitch=$pitch listener=$var42"
                     )
                  }

                  val var35: SpatialAudio.Cue = SpatialAudio.weaponCue(
                     soundInfo.getFire1P(),
                     fire3P,
                     fire3PFar,
                     fire3PVeryFar,
                     (float)(soundRadius * 0.4F.toDouble() * soundInfo.fire3PGain.toDouble()),
                     (float)(soundRadius * 0.7F.toDouble() * soundInfo.fire3PFarGain.toDouble()),
                     (float)(soundRadius * soundInfo.getFire3PVeryFarGain().toDouble())
                  )
                  val var37: java.lang.Float = soundInfo.volume
                  val var39: Float = var37.floatValue()
                  val var27: Boolean = !java.lang.Float.isInfinite(var39) && !java.lang.Float.isNaN(var39) && var39 > 0.0F
                  val var10003: Float = if ((if (var27) var37 else null) != null) if (var27) var37 else null else 1.0F
                  val var10005: Entity = this.vehicle
                  var var10006: LivingEntity = living
                  if (living == null) {
                     var10006 = this.vehicle.getControllingPassenger()
                  }

                  SpatialAudio.emit$default(
                     var10000,
                     pos,
                     var35,
                     var10003,
                     pitch,
                     var10005,
                     var10006 as Entity,
                     SpatialAudio.Category.WEAPON,
                     gunData.vehicleWeaponIdentity,
                     0.0,
                     512,
                     null
                  )
               }
            }
         }
      }
   }

   @JvmStatic
   fun `play$addSound`(
      soundsByLocation: LinkedHashMap<ResourceLocation, Triple<SoundEvent, java.lang.Float, java.lang.String>>,
      `this$0`: VehicleGunAudioService,
      `$living`: LivingEntity,
      `$gunData`: GunData,
      sound: SoundEvent,
      radius: Float,
      channel: java.lang.String
   ) {
      if (sound != null) {
         val existing: Triple = soundsByLocation.get(sound.getLocation()) as Triple
         if (existing == null) {
            soundsByLocation.put(sound.getLocation(), Triple(sound, radius, channel))
         } else if (radius > (existing.getSecond() as java.lang.Number).floatValue()) {
            VehicleWeaponAudioDiagnostics.recordServer(
               `this$0`.vehicle,
               `$living`,
               `$gunData`,
               existing.getThird() as java.lang.String,
               VehicleWeaponAudioDiagnostics.Disposition.DUPLICATE_SUPPRESSED,
               existing.getFirst() as SoundEvent,
               "same_event_as=$channel kept_radius=$radius suppressed_radius=${existing.getSecond()}"
            )
            soundsByLocation.put(sound.getLocation(), Triple(sound, radius, channel))
         } else {
            VehicleWeaponAudioDiagnostics.recordServer(
               `this$0`.vehicle,
               `$living`,
               `$gunData`,
               channel,
               VehicleWeaponAudioDiagnostics.Disposition.DUPLICATE_SUPPRESSED,
               sound,
               "same_event_as=${existing.getThird()} kept_radius=${existing.getSecond()} suppressed_radius=$radius"
            )
         }
      }
   }
}
