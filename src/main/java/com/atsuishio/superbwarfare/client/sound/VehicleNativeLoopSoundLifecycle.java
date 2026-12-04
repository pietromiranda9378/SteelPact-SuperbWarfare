package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleNativeLoopSoundLifecycle {
   @NotNull
   public static final VehicleNativeLoopSoundLifecycle INSTANCE = new VehicleNativeLoopSoundLifecycle();
   @NotNull
   private static final LinkedHashMap<VehicleNativeLoopSoundLifecycle.Key, VehicleNativeLoopSoundLifecycle.ActiveLoop> active = new LinkedHashMap<>(
      32, 0.75F, true
   );
   @Nullable
   private static ClientLevel level;
   private static final long REGISTRATION_GRACE_TICKS = 5L;
   private static final long UNSEEN_TTL_TICKS = 2L;
   private static final int MAX_ACTIVE_LOOPS = 256;

   private VehicleNativeLoopSoundLifecycle() {
   }

   @JvmStatic
   public static final void ensure(
      @NotNull VehicleEntity vehicle, @NotNull VehicleNativeLoopSoundLifecycle.Channel channel, @NotNull Function0<? extends VehicleSoundInstance> factory
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(factory, "factory");
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         VehicleNativeLoopSoundLifecycle $this$ensure_u24lambda_u240 = INSTANCE;
         int $i$a$_run_VehicleNativeLoopSoundLifecycle$ensure$currentLevel$1 = 0;
         Intrinsics.checkNotNull(minecraft);
         $this$ensure_u24lambda_u240.clear(minecraft);
      } else {
         ClientLevel currentLevel = minecraft.level;
         if (level != currentLevel) {
            VehicleNativeLoopSoundLifecycle var10000 = INSTANCE;
            Intrinsics.checkNotNull(minecraft);
            var10000.clear(minecraft);
            level = currentLevel;
         }

         if (vehicle.level() == currentLevel && !vehicle.isRemoved()) {
            long now = currentLevel.getGameTime();
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            VehicleNativeLoopSoundLifecycle.Key key = new VehicleNativeLoopSoundLifecycle.Key(var10002, channel);
            VehicleNativeLoopSoundLifecycle.ActiveLoop previous = active.get(key);
            if (previous != null && previous.getVehicle() == vehicle && previous.getLevel() == currentLevel) {
               previous.setLastSeenGameTime(now);
               if (!previous.getSound().isStopped() && minecraft.getSoundManager().isActive((SoundInstance)previous.getSound())) {
                  return;
               }

               if (!previous.getSound().isStopped() && now < previous.getNextRetryGameTime()) {
                  return;
               }
            }

            if (previous != null) {
               VehicleSoundInstance var16 = previous.getSound();
               if (var16 != null) {
                  VehicleSoundInstance var10 = var16;
                  SoundManager var11 = minecraft.getSoundManager();
                  SoundInstance p0 = (SoundInstance)var10;
                  int $i$a$_let_VehicleNativeLoopSoundLifecycle$ensure$1 = 0;
                  var11.stop(p0);
               }
            }

            VehicleSoundInstance sound = (VehicleSoundInstance)factory.invoke();
            minecraft.getSoundManager().play((SoundInstance)sound);
            active.put(key, new VehicleNativeLoopSoundLifecycle.ActiveLoop(vehicle, currentLevel, sound, now, now + 5L));
            VehicleNativeLoopSoundLifecycle var17 = INSTANCE;
            Intrinsics.checkNotNull(minecraft);
            var17.trim(minecraft);
         }
      }
   }

   @JvmStatic
   public static final void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel currentLevel = minecraft.level;
      if (currentLevel != null && level == currentLevel) {
         long now = currentLevel.getGameTime();
         Iterator iterator = active.entrySet().iterator();

         while (iterator.hasNext()) {
            Object var6 = ((Entry)iterator.next()).getValue();
            Intrinsics.checkNotNullExpressionValue(var6, "<get-value>(...)");
            VehicleNativeLoopSoundLifecycle.ActiveLoop entry = (VehicleNativeLoopSoundLifecycle.ActiveLoop)var6;
            if (entry.getVehicle().isRemoved() || entry.getVehicle().level() != currentLevel || now - entry.getLastSeenGameTime() > 2L) {
               minecraft.getSoundManager().stop((SoundInstance)entry.getSound());
               iterator.remove();
            }
         }
      } else {
         VehicleNativeLoopSoundLifecycle var10000 = INSTANCE;
         Intrinsics.checkNotNull(minecraft);
         var10000.clear(minecraft);
         level = currentLevel;
      }
   }

   private final void trim(Minecraft minecraft) {
      while (active.size() > 256) {
         Iterator eldest = active.entrySet().iterator();
         if (!eldest.hasNext()) {
            return;
         }

         Object var10000 = eldest.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         Entry entry = (Entry)var10000;
         minecraft.getSoundManager().stop((SoundInstance)((VehicleNativeLoopSoundLifecycle.ActiveLoop)entry.getValue()).getSound());
         eldest.remove();
      }
   }

   private final void clear(Minecraft minecraft) {
      Collection var10000 = active.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         VehicleNativeLoopSoundLifecycle.ActiveLoop it = (VehicleNativeLoopSoundLifecycle.ActiveLoop)element$iv;
         int $i$a$_forEach_VehicleNativeLoopSoundLifecycle$clear$1 = 0;
         minecraft.getSoundManager().stop((SoundInstance)it.getSound());
      }

      active.clear();
   }

      private static final class ActiveLoop {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final ClientLevel level;
      @NotNull
      private final VehicleSoundInstance sound;
      private long lastSeenGameTime;
      private final long nextRetryGameTime;

      public ActiveLoop(
         @NotNull VehicleEntity vehicle, @NotNull ClientLevel level, @NotNull VehicleSoundInstance sound, long lastSeenGameTime, long nextRetryGameTime
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(sound, "sound");
         super();
         this.vehicle = vehicle;
         this.level = level;
         this.sound = sound;
         this.lastSeenGameTime = lastSeenGameTime;
         this.nextRetryGameTime = nextRetryGameTime;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final ClientLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final VehicleSoundInstance getSound() {
         return this.sound;
      }

      public final long getLastSeenGameTime() {
         return this.lastSeenGameTime;
      }

      public final void setLastSeenGameTime(long var1) {
         this.lastSeenGameTime = <set-?>;
      }

      public final long getNextRetryGameTime() {
         return this.nextRetryGameTime;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      @NotNull
      public final ClientLevel component2() {
         return this.level;
      }

      @NotNull
      public final VehicleSoundInstance component3() {
         return this.sound;
      }

      public final long component4() {
         return this.lastSeenGameTime;
      }

      public final long component5() {
         return this.nextRetryGameTime;
      }

      @NotNull
      public final VehicleNativeLoopSoundLifecycle.ActiveLoop copy(
         @NotNull VehicleEntity vehicle, @NotNull ClientLevel level, @NotNull VehicleSoundInstance sound, long lastSeenGameTime, long nextRetryGameTime
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(sound, "sound");
         return new VehicleNativeLoopSoundLifecycle.ActiveLoop(vehicle, level, sound, lastSeenGameTime, nextRetryGameTime);
      }

      // $VF: synthetic method
      public static VehicleNativeLoopSoundLifecycle.ActiveLoop copy$default(
         VehicleNativeLoopSoundLifecycle.ActiveLoop var0,
         VehicleEntity var1,
         ClientLevel var2,
         VehicleSoundInstance var3,
         long var4,
         long var6,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.sound;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.lastSeenGameTime;
         }

         if ((var8 & 16) != 0) {
            var6 = var0.nextRetryGameTime;
         }

         return var0.copy(var1, var2, var3, var4, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "ActiveLoop(vehicle="
            + this.vehicle
            + ", level="
            + this.level
            + ", sound="
            + this.sound
            + ", lastSeenGameTime="
            + this.lastSeenGameTime
            + ", nextRetryGameTime="
            + this.nextRetryGameTime
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.sound.hashCode();
         result = result * 31 + Long.hashCode(this.lastSeenGameTime);
         return result * 31 + Long.hashCode(this.nextRetryGameTime);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNativeLoopSoundLifecycle.ActiveLoop var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.sound, var2.sound)) {
            return false;
         } else {
            return this.lastSeenGameTime != var2.lastSeenGameTime ? false : this.nextRetryGameTime == var2.nextRetryGameTime;
         }
      }
   }

      public static enum Channel {
      ENGINE,
      TRACK,
      SWIM;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<VehicleNativeLoopSoundLifecycle.Channel> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleNativeLoopSoundLifecycle.Channel[] $values() {
         return new VehicleNativeLoopSoundLifecycle.Channel[]{ENGINE, TRACK, SWIM};
      }
   }

      private static final class Key {
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final VehicleNativeLoopSoundLifecycle.Channel channel;

      public Key(@NotNull UUID vehicleUuid, @NotNull VehicleNativeLoopSoundLifecycle.Channel channel) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(channel, "channel");
         super();
         this.vehicleUuid = vehicleUuid;
         this.channel = channel;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final VehicleNativeLoopSoundLifecycle.Channel getChannel() {
         return this.channel;
      }

      @NotNull
      public final UUID component1() {
         return this.vehicleUuid;
      }

      @NotNull
      public final VehicleNativeLoopSoundLifecycle.Channel component2() {
         return this.channel;
      }

      @NotNull
      public final VehicleNativeLoopSoundLifecycle.Key copy(@NotNull UUID vehicleUuid, @NotNull VehicleNativeLoopSoundLifecycle.Channel channel) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(channel, "channel");
         return new VehicleNativeLoopSoundLifecycle.Key(vehicleUuid, channel);
      }

      // $VF: synthetic method
      public static VehicleNativeLoopSoundLifecycle.Key copy$default(
         VehicleNativeLoopSoundLifecycle.Key var0, UUID var1, VehicleNativeLoopSoundLifecycle.Channel var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.vehicleUuid;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.channel;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Key(vehicleUuid=" + this.vehicleUuid + ", channel=" + this.channel + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicleUuid.hashCode();
         return result * 31 + this.channel.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNativeLoopSoundLifecycle.Key var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid) ? false : this.channel == var2.channel;
         }
      }
   }
}
