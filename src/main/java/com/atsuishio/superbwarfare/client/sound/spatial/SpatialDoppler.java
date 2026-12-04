package com.atsuishio.superbwarfare.client.sound.spatial;

import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.mixins.ChannelAccessor;
import com.mojang.blaze3d.audio.Channel;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.openal.AL10;

public final class SpatialDoppler {
   @NotNull
   public static final SpatialDoppler INSTANCE = new SpatialDoppler();
   private static final double MAX_RELATIVE_BLOCKS_PER_SECOND = 188.81500000000003;
   private static final double SMOOTHING = 0.35;

   private SpatialDoppler() {
   }

   @JvmStatic
   public static final void apply(@NotNull Map<SoundInstance, ? extends ChannelHandle> channels) {
      Intrinsics.checkNotNullParameter(channels, "channels");
      if (!channels.isEmpty()) {
         Vec3 listener = listenerVelocity();

         for (Entry var3 : (java.util.Set<Entry>)(java.util.Set)channels.entrySet()) {
            SoundInstance instance = (SoundInstance)var3.getKey();
            ChannelHandle handle = (ChannelHandle)var3.getValue();
            if (instance instanceof DopplerSound) {
               Boolean ridden = (instance instanceof RiddenSound ? (RiddenSound)instance : null) != null
                  ? (instance instanceof RiddenSound ? (RiddenSound)instance : null).listenerRides()
                  : null;
               if (ridden != null) {
                  handle.execute(_a0 -> SpatialDoppler.apply$lambda$0(ridden, _a0));
                  if (ridden) {
                     continue;
                  }
               } else if (instance.isRelative()) {
                  continue;
               }

               Vec3 var10000 = ((DopplerSound)instance).dopplerVelocity();
               if (var10000 != null) {
                  Vec3 v = var10000;
                  var10000 = relativeVelocity(v, listener);
                  if (var10000 != null) {
                     Vec3 relative = var10000;
                     float fx = (float)relative.x;
                     float fy = (float)relative.y;
                     float fz = (float)relative.z;
                     handle.execute(_a0 -> SpatialDoppler.apply$lambda$1(fx, fy, fz, _a0));
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 relativeVelocity(@NotNull Vec3 source, @NotNull Vec3 listener) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(listener, "listener");
      Vec3 relative = source.subtract(listener).scale(20.0);
      double speed = relative.length();
      if (Double.isInfinite(speed) || Double.isNaN(speed)) {
         return null;
      } else {
         return speed > 188.81500000000003 ? relative.scale(188.81500000000003 / speed) : relative;
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 smoothed(@Nullable Vec3 previous, @NotNull Vec3 sample) {
      Intrinsics.checkNotNullParameter(sample, "sample");
      Vec3 var10000;
      if (previous == null) {
         var10000 = sample;
      } else {
         var10000 = previous.add(sample.subtract(previous).scale(0.35));
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      }

      return var10000;
   }

   @JvmStatic
   @NotNull
   public static final Vec3 listenerVelocity() {
      Entity var10000 = AircraftTvClient.viewedMunition();
      if (var10000 != null) {
         Entity it = var10000;
         int $i$a$_let_SpatialDoppler$listenerVelocity$1 = 0;
         return entityVelocity(it);
      } else {
         var10000 = Minecraft.getInstance().cameraEntity;
         if (var10000 == null) {
            Vec3 var5 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            return var5;
         } else {
            Entity camera = var10000;
            var10000 = camera.getRootVehicle();
            Intrinsics.checkNotNullExpressionValue(var10000, "getRootVehicle(...)");
            return entityVelocity(var10000);
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 entityVelocity(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
   }

   private static final void apply$lambda$0(Boolean $ridden, Channel channel) {
      Intrinsics.checkNotNull(channel, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.ChannelAccessor");
      int source = ((ChannelAccessor)channel).superbwarfare$source();
      AL10.alSourcei(source, 514, $ridden ? 1 : 0);
      if ($ridden) {
         AL10.alSource3f(source, 4102, 0.0F, 0.0F, 0.0F);
      }
   }

   private static final void apply$lambda$1(float $fx, float $fy, float $fz, Channel channel) {
      Intrinsics.checkNotNull(channel, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.ChannelAccessor");
      int source = ((ChannelAccessor)channel).superbwarfare$source();
      AL10.alSource3f(source, 4102, $fx, $fy, $fz);
   }
}
