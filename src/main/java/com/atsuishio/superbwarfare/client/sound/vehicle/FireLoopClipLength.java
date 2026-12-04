package com.atsuishio.superbwarfare.client.sound.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.mojang.blaze3d.audio.OggAudioStream;
import java.io.Closeable;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FireLoopClipLength {
   @NotNull
   public static final FireLoopClipLength INSTANCE = new FireLoopClipLength();
   @NotNull
   private static final HashMap<ResourceLocation, Double> cache = new HashMap<>();

   private FireLoopClipLength() {
   }

   @Nullable
   public final Double millis(@Nullable SoundEvent sound) {
      if (sound == null) {
         return null;
      } else {
         Map $this$getOrPut$iv = cache;
         Object key$iv = sound.getLocation();
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(key$iv);
         Object var12;
         if (value$iv == null) {
            int $i$a$_getOrPut_FireLoopClipLength$millis$1 = 0;
            var12 = INSTANCE;
            ResourceLocation var10001 = sound.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            Object answer$iv = ((FireLoopClipLength)var12).measure(var10001);
            $this$getOrPut$iv.put(key$iv, answer$iv);
            var12 = answer$iv;
         } else {
            var12 = value$iv;
         }

         Object var8 = var12;
         double it = ((Number)var8).doubleValue();
         int $i$a$_takeIf_FireLoopClipLength$millis$2 = 0;
         return (Double)(!Double.isInfinite(it) && !Double.isNaN(it) ? var8 : null);
      }
   }

   public final void clear() {
      cache.clear();
   }

   private final double measure(ResourceLocation id) {
      Minecraft mc = Minecraft.getInstance();
      FireLoopClipLength var3 = this;

      FireLoopClipLength $this$measure_u24lambda_u244;
      try {
         $this$measure_u24lambda_u244 = var3;
         int $i$a$_runCatching_FireLoopClipLength$measure$1 = 0;
         WeighedSoundEvents var10000 = mc.getSoundManager().getSoundEvent(id);
         Sound sound = var10000 != null ? var10000.getSound(RandomSource.create()) : null;
         double var39;
         if (sound != null && sound != SoundManager.EMPTY_SOUND) {
            var var7 = mc.getResourceManager().open(sound.getPath());
            Throwable var8 = null;

            double var37;
            try {
               InputStream input = var7;
               int $i$a$_use_FireLoopClipLength$measure$1$1 = 0;
               var var12 = (Closeable & OggAudioStream)(new OggAudioStream(input));
               Throwable var13 = null;

               double var38;
               try {
                  OggAudioStream stream = (OggAudioStream)var12;
                  int $i$a$_use_FireLoopClipLength$measure$1$1$1 = 0;
                  AudioFormat var40 = stream.getFormat();
                  Intrinsics.checkNotNullExpressionValue(var40, "getFormat(...)");
                  AudioFormat format = var40;
                  int bytes = stream.readAll().remaining();
                  var38 = 1000.0 * bytes / ((double)format.getFrameSize() * format.getSampleRate()) / sound.getPitch().sample(RandomSource.create());
               } catch (Throwable var29) {
                  var13 = var29;
                  throw var29;
               } finally {
                  CloseableKt.closeFinally(var12, var13);
               }

               var37 = var38;
            } catch (Throwable var31) {
               var8 = var31;
               throw var31;
            } finally {
               CloseableKt.closeFinally(var7, var8);
            }

            var39 = var37;
         } else {
            var39 = Double.NaN;
         }

         $this$measure_u24lambda_u244 = (FireLoopClipLength)((Object)(var39));
      } catch (Throwable var33) {
         $this$measure_u24lambda_u244 = (FireLoopClipLength)((Object)(ResultKt.createFailure(var33)));
      }

      Throwable var41 = (($this$measure_u24lambda_u244) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$measure_u24lambda_u244)).exception : null);
      if (var41 == null) {
         var41 = $this$measure_u24lambda_u244;
      } else {
         $this$measure_u24lambda_u244 = var41;
         int $i$a$_getOrElse_FireLoopClipLength$measure$2 = 0;
         Mod.LOGGER.debug("Fire loop: could not measure {}: {}", id, $this$measure_u24lambda_u244.toString());
         var41 = Double.NaN;
      }

      return ((Number)var41).doubleValue();
   }
}
