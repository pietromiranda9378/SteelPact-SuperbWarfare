package com.atsuishio.superbwarfare.client.sound

import com.atsuishio.superbwarfare.api.weapon.AudioPlaybackRegistry
import com.atsuishio.superbwarfare.api.weapon.ReloadPlaybackWindow
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.VehicleReloadSoundMessage
import java.util.UUID
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehicleReloadSounds {
   private final val instances: AudioPlaybackRegistry<com.atsuishio.superbwarfare.client.sound.VehicleReloadSounds.ReloadSound> =
      AudioPlaybackRegistry(VehicleReloadSounds::instances$lambda$0)

   public fun handle(message: VehicleReloadSoundMessage) {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (minecraft.level != null) {
         val level: ClientLevel = minecraft.level
         if (minecraft.level.dimension().location() == message.getDimension()) {
            if (message.getStop()) {
               instances.stop(message.getCycleId())
               this.trace(message, "CLIENT_STOP_RECEIVED")
            } else {
               val started: Entity = level.getEntity(message.getVehicleId())
               val var10000: VehicleEntity = started as? VehicleEntity
               if ((started as? VehicleEntity) != null) {
                  if (var10000.getUUID() == message.getVehicleUuid() && message.getRemainingTicks() > 0) {
                     val sound: ObjectRef = ObjectRef()
                     if (instances.start(message.getCycleId(), VehicleReloadSounds::handle$lambda$2)) {
                        val var8: VehicleReloadSounds.ReloadSound = sound.element as VehicleReloadSounds.ReloadSound
                        if (sound.element as VehicleReloadSounds.ReloadSound != null) {
                           var8.reconcile(false)
                        }
                     } else {
                        this.trace(message, "CLIENT_DUPLICATE_SUPPRESSED")
                     }
                  }
               }
            }
         }
      }
   }

   private fun trace(message: VehicleReloadSoundMessage, event: String) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         EliteDiagnostics.recordClient(
            var10000.getGameTime(),
            "reload_playback",
            event,
            "entity_uuid",
            message.getVehicleUuid(),
            "weapon",
            message.getWeaponIdentity(),
            "cycle",
            message.getCycleId(),
            "revision",
            message.getReloadRevision(),
            "remaining_ticks",
            message.getRemainingTicks(),
            "local_only",
            message.getLocalOnly()
         )
      }
   }

   public fun detachListener(vehicleUuid: UUID) {
      instances.stopMatching(VehicleReloadSounds::detachListener$lambda$3)
   }

   public fun clear() {
      instances.clear()
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && !Minecraft.getInstance().isPaused()) {
         instances.forEachActive(VehicleReloadSounds::tick$lambda$4)
      }
   }

   @SubscribeEvent
   public fun sourceReady(event: PlaySoundSourceEvent) {
      val var3: SoundInstance = event.getSound()
      val var10000: VehicleReloadSounds.ReloadSound = var3 as? VehicleReloadSounds.ReloadSound
      if ((var3 as? VehicleReloadSounds.ReloadSound) != null) {
         if (!var10000.playbackAllowed()) {
            event.getChannel().stop()
         }
      }
   }

   @SubscribeEvent
   public fun streamReady(event: PlayStreamingSourceEvent) {
      val var3: SoundInstance = event.getSound()
      val var10000: VehicleReloadSounds.ReloadSound = var3 as? VehicleReloadSounds.ReloadSound
      if ((var3 as? VehicleReloadSounds.ReloadSound) != null) {
         if (!var10000.playbackAllowed()) {
            event.getChannel().stop()
         }
      }
   }

   @JvmStatic
   fun `instances$lambda$0`(it: VehicleReloadSounds.ReloadSound): Unit {
      it.cancelPlayback()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `handle$lambda$2`(`$message`: VehicleReloadSoundMessage, `$vehicle`: VehicleEntity, `$sound`: ObjectRef): VehicleReloadSounds.ReloadSound {
      val var3: VehicleReloadSounds.ReloadSound = VehicleReloadSounds.ReloadSound(`$message`, `$vehicle`)
      `$sound`.element = var3
      return var3
   }

   @JvmStatic
   fun `detachListener$lambda$3`(`$vehicleUuid`: UUID, it: VehicleReloadSounds.ReloadSound): Boolean {
      return it.getOrigin().getVehicleUuid() == `$vehicleUuid` && it.getOrigin().getLocalOnly()
   }

   @JvmStatic
   fun `tick$lambda$4`(it: VehicleReloadSounds.ReloadSound): Unit {
      it.reconcile(true)
      return Unit.INSTANCE
   }

   public class ReloadSound(origin: VehicleReloadSoundMessage, vehicle: VehicleEntity) : AbstractTickableSoundInstance(
            SoundEvent.createVariableRangeEvent(origin.getSoundEvent()), SoundSource.PLAYERS, RandomSource.create()
         ),
      AttributedVehicleSound {
      public final val origin: VehicleReloadSoundMessage
      private final val vehicle: VehicleEntity
      private final var remaining: Int
      private final var cancelled: Boolean
      private final var played: Boolean

      init {
         this.origin = origin
         this.vehicle = vehicle
         this.remaining = this.origin.getRemainingTicks()
         this.looping = false
         this.delay = 0
         this.volume = if (this.origin.getLocalOnly()) 3.0F else 2.0F
         this.pitch = 1.0F
         this.relative = this.origin.getLocalOnly()
         this.attenuation = if (this.origin.getLocalOnly()) Attenuation.NONE else Attenuation.LINEAR
         this.updatePosition()
      }

      public override fun eliteSourceEntity(): UUID {
         return this.origin.getVehicleUuid()
      }

      public override fun eliteWeapon(): String {
         return this.origin.getWeaponIdentity()
      }

      public override fun eliteChannel(): String {
         return "reload"
      }

      public override fun eliteCycle(): UUID {
         return this.origin.getCycleId()
      }

      public override fun eliteReloadRevision(): Int {
         return this.origin.getReloadRevision()
      }

      public fun playbackAllowed(): Boolean {
         return !this.cancelled
      }

      public open fun canPlaySound(): Boolean {
         return this.playbackAllowed()
      }

      public fun cancelPlayback() {
         if (!this.cancelled) {
            this.cancelled = true
            this.remaining = 0
            this.stop()
            Minecraft.getInstance().getSoundManager().stop(this as SoundInstance)
            VehicleReloadSounds.access$trace(VehicleReloadSounds.INSTANCE, this.origin, "CLIENT_CANCELLED")
         }
      }

      private fun updatePosition() {
         this.x = if (this.origin.getLocalOnly()) 0.0 else this.vehicle.getX()
         this.y = if (this.origin.getLocalOnly()) 0.0 else this.vehicle.getY()
         this.z = if (this.origin.getLocalOnly()) 0.0 else this.vehicle.getZ()
      }

      public fun reconcile(advanceClock: Boolean) {
         if (!this.cancelled) {
            val client: Minecraft = Minecraft.getInstance()
            if (advanceClock) {
               this.remaining += -1
            }

            val var8: GunData = this.vehicle.getGunData(this.origin.getWeaponIdentity())
            val revision: Int = if (var8 != null && var8.reload != null) var8.reload.soundCycleRevision() else 0
            val decision: ReloadPlaybackWindow.Decision = ReloadPlaybackWindow.INSTANCE
               .evaluate(
                  this.origin.getReloadRevision(),
                  revision,
                  var8 != null && var8.reloading(),
                  if (var8 != null && var8.reload != null) var8.reload.time() else 0,
                  this.remaining,
                  var8 != null
                     && !this.vehicle.isRemoved()
                     && client.level === this.vehicle.level()
                     && (!this.origin.getLocalOnly() || (if (client.player != null) client.player.getVehicle() else null) === this.vehicle)
               )
            val active: Boolean = decision === ReloadPlaybackWindow.Decision.PLAY
            if (decision === ReloadPlaybackWindow.Decision.STOP) {
               this.cancelPlayback()
               VehicleReloadSounds.access$getInstances$p().retire(this.origin.getCycleId())
               VehicleReloadSounds.access$trace(VehicleReloadSounds.INSTANCE, this.origin, "CLIENT_FINISHED")
            } else {
               if (active && !this.played) {
                  this.played = true
                  client.getSoundManager().play(this as SoundInstance)
                  VehicleReloadSounds.access$trace(VehicleReloadSounds.INSTANCE, this.origin, "CLIENT_START")
               }

               if (this.played && EliteDiagnostics.isClientEnabled()) {
                  EliteDiagnostics.recordClient(
                     this.vehicle.level().getGameTime(),
                     "reload_playback",
                     "CLIENT_STATE",
                     "entity_uuid",
                     this.origin.getVehicleUuid(),
                     "weapon",
                     this.origin.getWeaponIdentity(),
                     "cycle",
                     this.origin.getCycleId(),
                     "revision",
                     revision,
                     "reloading",
                     active,
                     "remaining_ticks",
                     if (var8 != null && var8.reload != null) var8.reload.time() else null,
                     "engine_active",
                     client.getSoundManager().isActive(this as SoundInstance)
                  )
               }

               this.updatePosition()
            }
         }
      }

      public open fun tick() {
         if (!this.cancelled) {
            this.updatePosition()
         }
      }
   }
}
