package com.atsuishio.superbwarfare.client.sound

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleNativeLoopSoundLifecycle {
   private final val active: LinkedHashMap<
      com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Key,
      com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.ActiveLoop
   > = LinkedHashMap(32, 0.75F, true)
   private final var level: ClientLevel?
   private const val REGISTRATION_GRACE_TICKS: Long = 5L
   private const val UNSEEN_TTL_TICKS: Long = 2L
   private const val MAX_ACTIVE_LOOPS: Int = 256

   @JvmStatic
   public fun ensure(
      vehicle: VehicleEntity,
      channel: com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Channel,
      factory: () -> VehicleSoundInstance
   ) {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (minecraft.level == null) {
         val var14: VehicleNativeLoopSoundLifecycle = INSTANCE
         var14.clear(minecraft)
      } else {
         val currentLevel: ClientLevel = minecraft.level
         if (level != minecraft.level) {
            val var10000: VehicleNativeLoopSoundLifecycle = INSTANCE
            var10000.clear(minecraft)
            level = currentLevel
         }

         if (vehicle.level() === currentLevel && !vehicle.isRemoved()) {
            val now: Long = currentLevel.getGameTime()
            val var10002: UUID = vehicle.getUUID()
            val key: VehicleNativeLoopSoundLifecycle.Key = VehicleNativeLoopSoundLifecycle.Key(var10002, channel)
            val previous: VehicleNativeLoopSoundLifecycle.ActiveLoop = active.get(key)
            if (previous != null && previous.getVehicle() === vehicle && previous.getLevel() === currentLevel) {
               previous.setLastSeenGameTime(now)
               if (!previous.getSound().isStopped() && minecraft.getSoundManager().isActive(previous.getSound() as SoundInstance)) {
                  return
               }

               if (!previous.getSound().isStopped() && now < previous.getNextRetryGameTime()) {
                  return
               }
            }

            if (previous != null) {
               val var16: VehicleSoundInstance = previous.getSound()
               if (var16 != null) {
                  minecraft.getSoundManager().stop(var16 as SoundInstance)
               }
            }

            val sound: VehicleSoundInstance = factory.invoke() as VehicleSoundInstance
            minecraft.getSoundManager().play(sound as SoundInstance)
            active.put(key, VehicleNativeLoopSoundLifecycle.ActiveLoop(vehicle, currentLevel, sound, now, now + 5L))
            val var17: VehicleNativeLoopSoundLifecycle = INSTANCE
            var17.trim(minecraft)
         }
      }
   }

   @JvmStatic
   public fun tick() {
      val minecraft: Minecraft = Minecraft.getInstance()
      val currentLevel: ClientLevel = minecraft.level
      if (minecraft.level != null && level === minecraft.level) {
         val now: Long = minecraft.level.getGameTime()
         val iterator: java.util.Iterator = active.entrySet().iterator()

         while (iterator.hasNext()) {
            val var6: Any = (iterator.next() as Entry).getValue()
            val entry: VehicleNativeLoopSoundLifecycle.ActiveLoop = var6 as VehicleNativeLoopSoundLifecycle.ActiveLoop
            if ((var6 as VehicleNativeLoopSoundLifecycle.ActiveLoop).getVehicle().isRemoved()
               || (var6 as VehicleNativeLoopSoundLifecycle.ActiveLoop).getVehicle().level() != currentLevel
               || now - (var6 as VehicleNativeLoopSoundLifecycle.ActiveLoop).getLastSeenGameTime() > 2L) {
               minecraft.getSoundManager().stop(entry.getSound() as SoundInstance)
               iterator.remove()
            }
         }
      } else {
         val var10000: VehicleNativeLoopSoundLifecycle = INSTANCE
         var10000.clear(minecraft)
         level = currentLevel
      }
   }

   private fun trim(minecraft: Minecraft) {
      while (active.size() > 256) {
         val eldest: java.util.Iterator = active.entrySet().iterator()
         if (!eldest.hasNext()) {
            return
         }

         val var10000: Any = eldest.next()
         minecraft.getSoundManager().stop(((var10000 as Entry).getValue() as VehicleNativeLoopSoundLifecycle.ActiveLoop).getSound() as SoundInstance)
         eldest.remove()
      }
   }

   private fun clear(minecraft: Minecraft) {
      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         minecraft.getSoundManager().stop((`element$iv` as VehicleNativeLoopSoundLifecycle.ActiveLoop).getSound() as SoundInstance)
      }

      active.clear()
   }

   private data class ActiveLoop(val vehicle: VehicleEntity, val level: ClientLevel, val sound: VehicleSoundInstance, val lastSeenGameTime: Long, val nextRetryGameTime: Long) {
      public final val vehicle: VehicleEntity
      public final val level: ClientLevel
      public final val sound: VehicleSoundInstance

      public final var lastSeenGameTime: Long
         internal set

      public final val nextRetryGameTime: Long

      init {
         this.vehicle = vehicle
         this.level = level
         this.sound = sound
         this.lastSeenGameTime = lastSeenGameTime
         this.nextRetryGameTime = nextRetryGameTime
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): ClientLevel {
         return this.level
      }

      public operator fun component3(): VehicleSoundInstance {
         return this.sound
      }

      public operator fun component4(): Long {
         return this.lastSeenGameTime
      }

      public operator fun component5(): Long {
         return this.nextRetryGameTime
      }

      public fun copy(
         vehicle: VehicleEntity = this.vehicle,
         level: ClientLevel = this.level,
         sound: VehicleSoundInstance = this.sound,
         lastSeenGameTime: Long = this.lastSeenGameTime,
         nextRetryGameTime: Long = this.nextRetryGameTime
      ): com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.ActiveLoop {
         return VehicleNativeLoopSoundLifecycle.ActiveLoop(vehicle, level, sound, lastSeenGameTime, nextRetryGameTime)
      }

      public override fun toString(): String {
         return "ActiveLoop(vehicle=${this.vehicle}, level=${this.level}, sound=${this.sound}, lastSeenGameTime=${this.lastSeenGameTime}, nextRetryGameTime=${this.nextRetryGameTime})"
      }

      public override fun hashCode(): Int {
         return (((this.vehicle.hashCode() * 31 + this.level.hashCode()) * 31 + this.sound.hashCode()) * 31 + Long.hashCode(this.lastSeenGameTime))
               * 31
            + Long.hashCode(this.nextRetryGameTime)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleNativeLoopSoundLifecycle.ActiveLoop) {
            return false
         } else {
            val var2: VehicleNativeLoopSoundLifecycle.ActiveLoop = other as VehicleNativeLoopSoundLifecycle.ActiveLoop
            if (!(this.vehicle == (other as VehicleNativeLoopSoundLifecycle.ActiveLoop).vehicle)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.sound == var2.sound)) {
               return false
            } else if (this.lastSeenGameTime != var2.lastSeenGameTime) {
               return false
            } else {
               return this.nextRetryGameTime == var2.nextRetryGameTime
            }
         }
      }
   }

   public enum class Channel {
      ENGINE,
      TRACK,
      SWIM
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleNativeLoopSoundLifecycle.Channel> {
         return $ENTRIES;
      }
   }

   private data class Key(val vehicleUuid: UUID, val channel: com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Channel) {
      public final val vehicleUuid: UUID
      public final val channel: com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Channel

      init {
         this.vehicleUuid = vehicleUuid
         this.channel = channel
      }

      public operator fun component1(): UUID {
         return this.vehicleUuid
      }

      public operator fun component2(): com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Channel {
         return this.channel
      }

      public fun copy(
         vehicleUuid: UUID = this.vehicleUuid,
         channel: com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Channel = this.channel
      ): com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle.Key {
         return VehicleNativeLoopSoundLifecycle.Key(vehicleUuid, channel)
      }

      public override fun toString(): String {
         return "Key(vehicleUuid=${this.vehicleUuid}, channel=${this.channel})"
      }

      public override fun hashCode(): Int {
         return this.vehicleUuid.hashCode() * 31 + this.channel.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleNativeLoopSoundLifecycle.Key) {
            return false
         } else {
            val var2: VehicleNativeLoopSoundLifecycle.Key = other as VehicleNativeLoopSoundLifecycle.Key
            if (!(this.vehicleUuid == (other as VehicleNativeLoopSoundLifecycle.Key).vehicleUuid)) {
               return false
            } else {
               return this.channel === var2.channel
            }
         }
      }
   }
}
