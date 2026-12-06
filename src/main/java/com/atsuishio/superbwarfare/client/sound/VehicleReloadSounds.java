package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.api.weapon.AudioPlaybackRegistry;
import com.atsuishio.superbwarfare.api.weapon.ReloadPlaybackWindow;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.VehicleReloadSoundMessage;
import java.util.UUID;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehicleReloadSounds {
   @NotNull
   public static final VehicleReloadSounds INSTANCE = new VehicleReloadSounds();
   @NotNull
   private static final AudioPlaybackRegistry<VehicleReloadSounds.ReloadSound> instances = new AudioPlaybackRegistry<>(VehicleReloadSounds::instances$lambda$0);

   private VehicleReloadSounds() {
   }

   public final void handle(@NotNull VehicleReloadSoundMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         ClientLevel level = minecraft.level;
         if (Intrinsics.areEqual(level.dimension().location(), message.getDimension())) {
            if (message.getStop()) {
               instances.stop(message.getCycleId());
               this.trace(message, "CLIENT_STOP_RECEIVED");
            } else {
               Entity started = level.getEntity(message.getVehicleId());
               VehicleEntity var10000 = started instanceof VehicleEntity ? (VehicleEntity)started : null;
               if ((started instanceof VehicleEntity ? (VehicleEntity)started : null) != null) {
                  VehicleEntity vehicle = var10000;
                  if (Intrinsics.areEqual(vehicle.getUUID(), message.getVehicleUuid()) && message.getRemainingTicks() > 0) {
                     ObjectRef sound = new ObjectRef();
                     boolean startedx = instances.start(message.getCycleId(), () -> VehicleReloadSounds.handle$lambda$2(message, vehicle, sound));
                     if (startedx) {
                        VehicleReloadSounds.ReloadSound var8 = (VehicleReloadSounds.ReloadSound)sound.element;
                        if ((VehicleReloadSounds.ReloadSound)sound.element != null) {
                           var8.reconcile(false);
                        }
                     } else {
                        this.trace(message, "CLIENT_DUPLICATE_SUPPRESSED");
                     }
                  }
               }
            }
         }
      }
   }

   private final void trace(VehicleReloadSoundMessage message, String event) {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         long var5 = level.getGameTime();
         Object[] var4 = new Object[]{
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
         };
         EliteDiagnostics.recordClient(var5, "reload_playback", event, var4);
      }
   }

   public final void detachListener(@NotNull UUID vehicleUuid) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      instances.stopMatching(_a0 -> VehicleReloadSounds.detachListener$lambda$3(vehicleUuid, _a0));
   }

   public final void clear() {
      instances.clear();
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !Minecraft.getInstance().isPaused()) {
         instances.forEachActive(VehicleReloadSounds::tick$lambda$4);
      }
   }

   @SubscribeEvent
   public static void __sub_sourceReady_2(@NotNull PlaySoundSourceEvent event) {
      INSTANCE.sourceReady(event);
   }

   public final void sourceReady(@NotNull PlaySoundSourceEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      SoundInstance var3 = event.getSound();
      VehicleReloadSounds.ReloadSound var10000 = var3 instanceof VehicleReloadSounds.ReloadSound ? (VehicleReloadSounds.ReloadSound)var3 : null;
      if ((var3 instanceof VehicleReloadSounds.ReloadSound ? (VehicleReloadSounds.ReloadSound)var3 : null) != null) {
         VehicleReloadSounds.ReloadSound reload = var10000;
         if (!reload.playbackAllowed()) {
            event.getChannel().stop();
         }
      }
   }

   @SubscribeEvent
   public static void __sub_streamReady_3(@NotNull PlayStreamingSourceEvent event) {
      INSTANCE.streamReady(event);
   }

   public final void streamReady(@NotNull PlayStreamingSourceEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      SoundInstance var3 = event.getSound();
      VehicleReloadSounds.ReloadSound var10000 = var3 instanceof VehicleReloadSounds.ReloadSound ? (VehicleReloadSounds.ReloadSound)var3 : null;
      if ((var3 instanceof VehicleReloadSounds.ReloadSound ? (VehicleReloadSounds.ReloadSound)var3 : null) != null) {
         VehicleReloadSounds.ReloadSound reload = var10000;
         if (!reload.playbackAllowed()) {
            event.getChannel().stop();
         }
      }
   }

   private static final Unit instances$lambda$0(VehicleReloadSounds.ReloadSound it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.cancelPlayback();
      return Unit.INSTANCE;
   }

   private static final VehicleReloadSounds.ReloadSound handle$lambda$2(VehicleReloadSoundMessage $message, VehicleEntity $vehicle, ObjectRef $sound) {
      Intrinsics.checkNotNullParameter($message, "$message");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($sound, "$sound");
      VehicleReloadSounds.ReloadSound var3 = new VehicleReloadSounds.ReloadSound($message, $vehicle);
      int $i$a$_also_VehicleReloadSounds$handle$started$1$1 = 0;
      $sound.element = var3;
      return var3;
   }

   private static final boolean detachListener$lambda$3(UUID $vehicleUuid, VehicleReloadSounds.ReloadSound it) {
      Intrinsics.checkNotNullParameter($vehicleUuid, "$vehicleUuid");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(it.getOrigin().getVehicleUuid(), $vehicleUuid) && it.getOrigin().getLocalOnly();
   }

   private static final Unit tick$lambda$4(VehicleReloadSounds.ReloadSound it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.reconcile(true);
      return Unit.INSTANCE;
   }

      public static final class ReloadSound extends AbstractTickableSoundInstance implements AttributedVehicleSound {
      @NotNull
      private final VehicleReloadSoundMessage origin;
      @NotNull
      private final VehicleEntity vehicle;
      private int remaining;
      private volatile boolean cancelled;
      private boolean played;

      public ReloadSound(@NotNull VehicleReloadSoundMessage origin, @NotNull VehicleEntity vehicle) {
         super(SoundEvent.createVariableRangeEvent(origin.getSoundEvent()), SoundSource.PLAYERS, RandomSource.create());
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         this.origin = origin;
         this.vehicle = vehicle;
         this.remaining = this.origin.getRemainingTicks();
         super.looping = false;
         super.delay = 0;
         super.volume = this.origin.getLocalOnly() ? 3.0F : 2.0F;
         super.pitch = 1.0F;
         super.relative = this.origin.getLocalOnly();
         super.attenuation = this.origin.getLocalOnly() ? Attenuation.NONE : Attenuation.LINEAR;
         this.updatePosition();
      }

      @NotNull
      public final VehicleReloadSoundMessage getOrigin() {
         return this.origin;
      }

      @NotNull
      @Override
      public UUID eliteSourceEntity() {
         return this.origin.getVehicleUuid();
      }

      @NotNull
      @Override
      public String eliteWeapon() {
         return this.origin.getWeaponIdentity();
      }

      @NotNull
      @Override
      public String eliteChannel() {
         return "reload";
      }

      @NotNull
      @Override
      public UUID eliteCycle() {
         return this.origin.getCycleId();
      }

      @Override
      public int eliteReloadRevision() {
         return this.origin.getReloadRevision();
      }

      public final boolean playbackAllowed() {
         return !this.cancelled;
      }

      public boolean canPlaySound() {
         return this.playbackAllowed();
      }

      public final void cancelPlayback() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.remaining = 0;
            this.stop();
            Minecraft.getInstance().getSoundManager().stop((SoundInstance)this);
            VehicleReloadSounds.INSTANCE.trace(this.origin, "CLIENT_CANCELLED");
         }
      }

      private final void updatePosition() {
         super.x = this.origin.getLocalOnly() ? 0.0 : this.vehicle.getX();
         super.y = this.origin.getLocalOnly() ? 0.0 : this.vehicle.getY();
         super.z = this.origin.getLocalOnly() ? 0.0 : this.vehicle.getZ();
      }

      public final void reconcile(boolean advanceClock) {
         if (!this.cancelled) {
            Minecraft client = Minecraft.getInstance();
            if (advanceClock) {
               int data = this.remaining;
               this.remaining = data + -1;
            }

            GunData data = this.vehicle.getGunData(this.origin.getWeaponIdentity());
            int revision = data != null && data.reload != null ? data.reload.soundCycleRevision() : 0;
            ReloadPlaybackWindow.Decision decision = ReloadPlaybackWindow.INSTANCE
               .evaluate(
                  this.origin.getReloadRevision(),
                  revision,
                  data != null ? data.reloading() : false,
                  data != null && data.reload != null ? data.reload.time() : 0,
                  this.remaining,
                  data != null
                     && !this.vehicle.isRemoved()
                     && client.level == this.vehicle.level()
                     && (!this.origin.getLocalOnly() || (client.player != null ? client.player.getVehicle() : null) == this.vehicle)
               );
            boolean active = decision == ReloadPlaybackWindow.Decision.PLAY;
            if (decision == ReloadPlaybackWindow.Decision.STOP) {
               this.cancelPlayback();
               VehicleReloadSounds.instances.retire(this.origin.getCycleId());
               VehicleReloadSounds.INSTANCE.trace(this.origin, "CLIENT_FINISHED");
            } else {
               if (active && !this.played) {
                  this.played = true;
                  client.getSoundManager().play((SoundInstance)this);
                  VehicleReloadSounds.INSTANCE.trace(this.origin, "CLIENT_START");
               }

               if (this.played && EliteDiagnostics.isClientEnabled()) {
                  long var10000 = this.vehicle.level().getGameTime();
                  Object[] var7 = new Object[]{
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
                     data != null && data.reload != null ? data.reload.time() : null,
                     "engine_active",
                     client.getSoundManager().isActive((SoundInstance)this)
                  };
                  EliteDiagnostics.recordClient(var10000, "reload_playback", "CLIENT_STATE", var7);
               }

               this.updatePosition();
            }
         }
      }

      public void tick() {
         if (!this.cancelled) {
            this.updatePosition();
         }
      }
   }
}
