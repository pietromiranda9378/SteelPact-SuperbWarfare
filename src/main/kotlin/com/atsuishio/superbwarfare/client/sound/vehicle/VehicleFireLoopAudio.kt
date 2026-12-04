package com.atsuishio.superbwarfare.client.sound.vehicle

import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler
import com.atsuishio.superbwarfare.data.gun.FireLoopInfo
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.UUID
import java.util.WeakHashMap
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehicleFireLoopAudio {
   private const val LOOP_FADE_TICKS: Float = 2.0F
   private const val MIN_AUDIBLE: Float = 0.004F
   private final val loopChannels: WeakHashMap<
      DefaultVehicleData,
      Map<FireLoopChannel<ResourceLocation>, com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.LoopChannel>
   > = WeakHashMap()
   private final val bursts: HashMap<
      Pair<UUID, FireLoopChannel<ResourceLocation>>,
      com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Burst
   > = HashMap()
   private final var clock: Long

   private fun loopChannelsOf(vehicle: VehicleEntity): Map<
         FireLoopChannel<ResourceLocation>,
         com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.LoopChannel
      > {
      val `$this$getOrPut$iv`: java.util.Map = loopChannels
      val `key$iv`: Any = vehicle.computed()
      val `value$iv`: Any = `$this$getOrPut$iv`.get(`key$iv`)
      var var65: Any
      if (`value$iv` == null) {
         val seats: HashMap = HashMap()
         val infos: java.lang.Iterable = vehicle.computed().seats()
         var `$this$mapValues$iv`: Int = 0

         for (Object item$iv : $this$forEachIndexed$iv) {
            val `destination$iv$iv`: Int = `$this$mapValues$iv`++
            if (`destination$iv$iv` < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val `$i$f$mapValuesTo`: SeatInfo = `$this$mapValuesTo$iv$iv` as SeatInfo
            val `$this$associateByTo$iv$iv$iv`: Int = `destination$iv$iv`

            for (java.lang.String weapon : $i$f$mapValuesTo.weapons()) {
               seats.putIfAbsent(`element$iv$iv$iv`, `$this$associateByTo$iv$iv$iv`)
            }
         }

         val var43: HashMap = HashMap()
         val var44: ArrayList = ArrayList()

         for (Entry var47 : vehicle.getGunDataMap().entrySet()) {
            val var49: java.lang.String = var47.getKey() as java.lang.String
            var65 = (var47.getValue() as GunData).get(GunProp.SOUND_INFO).getFireLoop()
            if (var65 != null) {
               val var61: SoundEvent = var65.getLoop()
               if (var61 != null) {
                  val var62: ResourceLocation = var61.getLocation()
                  if (var62 != null) {
                     var43.put(var49, var65)
                     val var56: java.util.Collection = var44
                     val var10003: Int = seats.get(var49) as Int
                     var56.add(Triple(var49, Integer.valueOf((var10003 ?: -1).toInt()), var62))
                  }
               }
            }
         }

         val var51: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(FireLoopChannelState.Companion.channels(var44).size()))

         val var55: java.lang.Iterable
         for (Object element$iv$iv$iv : var55) {
            val var10001: Any = (var59 as Entry).getKey()
            val names: java.util.List = (var59 as Entry).getValue() as java.util.List
            var65 = MapsKt.getValue(var43, CollectionsKt.first(names)) as FireLoopInfo
            val `$this$associateWith$iv`: java.lang.Iterable = names
            val `result$iv`: LinkedHashMap = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(names, 10)), 16))

            for (Object element$iv$iv : $this$associateWith$iv) {
               `result$iv`.put(`element$iv$iv`, (MapsKt.getValue(var43, `element$iv$iv` as java.lang.String) as FireLoopInfo).getHoldTicks())
            }

            var51.put(var10001, VehicleFireLoopAudio.LoopChannel(var65, `result$iv`))
         }

         `$this$getOrPut$iv`.put(`key$iv`, var51)
         var65 = var51
      } else {
         var65 = (FireLoopInfo)`value$iv`
      }

      return var65 as MutableMap<FireLoopChannel<ResourceLocation>, VehicleFireLoopAudio.LoopChannel>
   }

   public fun clear() {
      for (Object var10000 : bursts.values()) {
         this.stop(var10000 as VehicleFireLoopAudio.Burst)
      }

      bursts.clear()
      loopChannels.clear()
      FireLoopClipLength.INSTANCE.clear()
   }

   private fun stop(burst: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Burst) {
      var var10000: VehicleFireLoopAudio.Voice = burst.getNear()
      if (var10000 != null) {
         var10000.stopNow()
      }

      var10000 = burst.getFar()
      if (var10000 != null) {
         var10000.stopNow()
      }

      burst.setNear(null)
      burst.setFar(null)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         val level: ClientLevel = mc.level
         if (mc.level != null && mc.player != null) {
            if (!mc.isPaused()) {
               clock++
               val now: Long = clock

               for (Entity entity : level.entitiesForRendering()) {
                  val var10000: VehicleEntity = burst as? VehicleEntity
                  if ((burst as? VehicleEntity) != null) {
                     val vehicle: VehicleEntity = var10000
                     if (!var10000.isRemoved()) {
                        for (Entry var10 : this.loopChannelsOf(var10000).entrySet()) {
                           run label93@{
                              val id: FireLoopChannel = var10.getKey() as FireLoopChannel
                              val channel: VehicleFireLoopAudio.LoopChannel = var10.getValue() as VehicleFireLoopAudio.LoopChannel
                              val key: Pair = TuplesKt.to(vehicle.getUUID(), id)
                              val var26: VehicleFireLoopAudio.Burst = bursts.get(key)
                              if (var26 != null) {
                                 var27 = if (var26.getVehicle() === vehicle) var26 else null
                                 if (var27 != null) {
                                    return@label93
                                 }
                              }

                              val var24: VehicleFireLoopAudio.Burst = VehicleFireLoopAudio.Burst(vehicle, channel)
                              val var28: VehicleFireLoopAudio.Burst = bursts.remove(key)
                              if (var28 != null) {
                                 INSTANCE.stop(var28)
                              }

                              bursts.put(key, var24)
                              var27 = var24
                           }

                           var27.setSeen(now)
                           this.update(mc, var27, now)
                        }
                     }
                  }
               }

               val var22: java.util.Iterator = bursts.values().iterator()

               while (iterator.hasNext()) {
                  val var29: Any = var22.next()
                  val var23: VehicleFireLoopAudio.Burst = var29 as VehicleFireLoopAudio.Burst
                  if ((var29 as VehicleFireLoopAudio.Burst).getSeen() != now) {
                     this.stop(var23)
                     var22.remove()
                  }
               }
            }
         } else {
            if (!bursts.isEmpty()) {
               this.clear()
            }
         }
      }
   }

   private fun update(mc: Minecraft, burst: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Burst, now: Long) {
      val vehicle: VehicleEntity = burst.getVehicle()
      val info: FireLoopInfo = burst.getInfo()
      val firing: Boolean = burst.getState().read(VehicleFireLoopAudio::update$lambda$6)
      if (firing || burst.getState().getActive() || burst.getNear() != null) {
         val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val crew: Boolean = (if (mc.player != null) mc.player.getRootVehicle() else null) === vehicle
         val distance: Double = if (crew) 0.0 else camera.distanceTo(vehicle.position())
         val lag: Int = if (crew) 0 else (distance / 17.165).toInt()
         val firstPersonView: Boolean = crew && (mc.options.getCameraType().isFirstPerson() || ClientEventHandler.zoomVehicle)
         val gain: Float = if (crew)
            RangesKt.coerceAtMost(info.getVolume(), 1.0F)
            else
            RangesKt.coerceAtMost((float)(SpatialAudioPlayer.gainAt(distance, info.getMaxRange().toDouble()) * info.getVolume().toDouble()), 1.0F)
         val var10000: DoubleArray = if (crew)
            new double[]{1.0, 0.0, 0.0}
            else
            SpatialAudioPlayer.bandWeights(distance, info.getNearRange().toDouble(), info.getFarRange().toDouble(), info.getMaxRange().toDouble())
         val var29: Float = if (info.getLoopFar() == null) 0.0F else (var10000[1] + var10000[2]).toFloat()
         val nearGain: Float = gain * (1.0F - var29)
         val farGain: Float = gain * var29
         var var31: SoundEvent
         if (firstPersonView) {
            var31 = info.getStart1P()
            if (var31 == null) {
               var31 = info.getStart()
            }
         } else {
            var31 = info.getStart()
         }

         val start: SoundEvent = var31
         val var32: FireLoopTimeline.Companion = FireLoopTimeline.Companion
         val var10001: Int = info.getStartTicks()
         var var10002: java.lang.Double = FireLoopClipLength.INSTANCE.millis(var31)
         if (var10002 != null) {
            val it: Double = var10002.toDouble()
            val var38: Double
            if (crew) {
               var38 = 1.0
            } else {
               val var39: VehicleFireLoopAudio = INSTANCE
               var38 = var39.dopplerFactor(camera, vehicle)
            }

            var10002 = it / var38
         } else {
            var10002 = null
         }

         for (FireLoopTimeline.Cue cue : burst.getState().cues(firing, now, lag, var32.joinTicks(var10001, var10002))) {
            if (EliteDiagnostics.isClientEnabled()) {
               val var33: Entity = vehicle
               val var41: java.lang.String = "FIRE_LOOP_$cue"
               val var30: Array<Any> = new Object[8]
               var30[0] = "seat"
               var30[1] = vehicle.getSeatIndex(mc.player as Entity)
               var30[2] = "loop"
               val var10005: SoundEvent = info.getLoop()
               var30[3] = if (var10005 != null) var10005.getLocation() else null
               var30[4] = "crew"
               var30[5] = crew
               var30[6] = "lag"
               var30[7] = lag
               EliteDiagnostics.record(var33, "audio", var41, var30)
            }

            switch (VehicleFireLoopAudio.WhenMappings.$EnumSwitchMapping$0[cue.ordinal()]) {
               case 1:
                  this.play(mc, start, vehicle, nearGain, lag, firstPersonView)
                  break
               case 2:
                  var var10003: SoundEvent
                  if (firstPersonView) {
                     var10003 = info.getLoop1P()
                     if (var10003 == null) {
                        var10003 = info.getLoop()
                     }
                  } else {
                     var10003 = info.getLoop()
                  }

                  burst.setNear(this.loop(mc, var10003, vehicle, nearGain, lag, firstPersonView))
                  if (!crew) {
                     burst.setFar(this.loop(mc, info.getLoopFar(), vehicle, farGain, lag, false))
                  }
                  break
               case 3:
                  val var34: VehicleFireLoopAudio.Voice = burst.getNear()
                  if (var34 != null) {
                     var34.release()
                  }

                  val var35: VehicleFireLoopAudio.Voice = burst.getFar()
                  if (var35 != null) {
                     var35.release()
                  }

                  burst.setNear(null)
                  burst.setFar(null)
                  var var42: SoundEvent
                  if (firstPersonView) {
                     var42 = info.getTail1P()
                     if (var42 == null) {
                        var42 = info.getTail()
                     }
                  } else {
                     var42 = info.getTail()
                  }

                  this.play(mc, var42, vehicle, nearGain, lag, firstPersonView)
                  this.play(mc, info.getTailFar(), vehicle, farGain, lag, false)
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }
         }

         val var36: VehicleFireLoopAudio.Voice = burst.getNear()
         if (var36 != null) {
            var36.target(nearGain, lag)
         }

         val var37: VehicleFireLoopAudio.Voice = burst.getFar()
         if (var37 != null) {
            var37.target(farGain, lag)
         }
      }
   }

   private fun loop(mc: Minecraft, sound: SoundEvent?, vehicle: VehicleEntity, gain: Float, lag: Int, relative: Boolean): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Voice? {
      if (sound == null) {
         return null
      } else {
         val var7: VehicleFireLoopAudio.Voice = VehicleFireLoopAudio.Voice(sound, vehicle, true, RangesKt.coerceIn(gain, 0.0F, 1.0F), lag, relative)
         mc.getSoundManager().play(var7 as SoundInstance)
         return var7
      }
   }

   private fun dopplerFactor(listener: Vec3, vehicle: VehicleEntity): Double {
      val toListener: Vec3 = listener.subtract(vehicle.position())
      val distance: Double = toListener.length()
      label11@
      if (distance < 0.001) {
         return 1.0
      } else {
         val var10000: Vec3 = SpatialDoppler.relativeVelocity(SpatialDoppler.entityVelocity(vehicle), SpatialDoppler.listenerVelocity())
         return if (var10000 == null) 1.0 else RangesKt.coerceIn(343.29999999999995 / (343.29999999999995 - var10000.dot(toListener) / distance), 1.0, 4.0)
      }
   }

   private fun play(mc: Minecraft, sound: SoundEvent?, vehicle: VehicleEntity, gain: Float, lag: Int, relative: Boolean) {
      if (sound != null) {
         if (!(gain < 0.004F)) {
            mc.getSoundManager().play((VehicleFireLoopAudio.Voice(sound, vehicle, false, gain, lag, relative)) as SoundInstance)
         }
      }
   }

   @JvmStatic
   fun `update$lambda$6`(`$vehicle`: VehicleEntity, name: java.lang.String): Int {
      val var10000: GunData = `$vehicle`.getGunData(name)
      return if (var10000 != null && var10000.shootTimer != null) var10000.shootTimer.get() else 0
   }

   private class Burst(vehicle: VehicleEntity, channel: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.LoopChannel) {
      public final val vehicle: VehicleEntity
      public final val channel: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.LoopChannel
      public final val info: FireLoopInfo
      public final val state: FireLoopChannelState

      public final var near: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Voice?
         internal set

      public final var far: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio.Voice?
         internal set

      public final var seen: Long
         internal set

      init {
         this.vehicle = vehicle
         this.channel = channel
         this.info = this.channel.getInfo()
         this.state = FireLoopChannelState(this.channel.getHoldTicks(), this.info.getStartTicks())
      }
   }

   private class LoopChannel(info: FireLoopInfo, holdTicks: Map<String, Int>) {
      public final val info: FireLoopInfo
      public final val holdTicks: Map<String, Int>

      init {
         this.info = info
         this.holdTicks = holdTicks
      }
   }

   private class Voice(event: SoundEvent, vehicle: VehicleEntity, loop: Boolean, level: Float, lag: Int, relative: Boolean) : AbstractTickableSoundInstance(
            event, SoundSource.BLOCKS, RandomSource.create()
         ),
      DopplerSound,
      AttributedVehicleSound,
      VehicleAudioMix.Tagged {
      private final val vehicle: VehicleEntity
      private final var lag: Int
      private final var targetVolume: Float
      private final var releaseStep: Float

      init {
         this.vehicle = vehicle
         this.lag = lag
         this.targetVolume = level
         this.looping = loop
         this.delay = 0
         this.relative = relative
         this.attenuation = Attenuation.NONE
         this.volume = level
         this.follow()
      }

      public fun target(level: Float, lag: Int) {
         this.targetVolume = RangesKt.coerceIn(level, 0.0F, 1.0F)
         this.lag = lag
      }

      public fun release() {
         this.releaseStep = Math.max(this.volume / 2.0F, 0.01F)
      }

      public fun stopNow() {
         this.stop()
      }

      private fun follow() {
         if (this.relative) {
            this.x = 0.0
            this.y = 0.0
            this.z = 0.0
         } else {
            val motion: Vec3 = this.vehicle.getDeltaMovement()
            this.x = this.vehicle.getX() - motion.x * this.lag
            this.y = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4 - motion.y * this.lag
            this.z = this.vehicle.getZ() - motion.z * this.lag
         }
      }

      public open fun canStartSilent(): Boolean {
         return true
      }

      public open fun tick() {
         if (this.vehicle.isRemoved()) {
            this.stop()
         } else {
            this.follow()
            if (this.looping) {
               if (this.releaseStep > 0.0F) {
                  this.volume = this.volume - this.releaseStep
                  if (this.volume <= 0.001F) {
                     this.volume = 0.0F
                     this.stop()
                  }
               } else {
                  this.volume = this.volume + (this.targetVolume - this.volume) * 0.6F
               }
            }
         }
      }

      public override fun dopplerVelocity(): Vec3? {
         return if (this.relative) null else SpatialDoppler.entityVelocity(this.vehicle)
      }

      public override fun vehicleMixCategory(): Category? {
         return VehicleAudioMix.weaponsOf(this.vehicle)
      }

      public override fun eliteSourceEntity(): UUID {
         val var10000: UUID = this.vehicle.getUUID()
         return var10000
      }

      public override fun eliteChannel(): String {
         return "fire_loop"
      }
   }
}
