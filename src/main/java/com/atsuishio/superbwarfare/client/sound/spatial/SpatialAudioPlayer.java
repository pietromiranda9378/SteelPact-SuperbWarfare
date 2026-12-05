package com.atsuishio.superbwarfare.client.sound.spatial;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.audio.ImpactCueLimiter;
import com.atsuishio.superbwarfare.api.audio.SpatialAudio;
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.message.receive.SpatialAudioMessage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SpatialAudioPlayer {
   @NotNull
   public static final SpatialAudioPlayer INSTANCE = new SpatialAudioPlayer();
   public static final double REFERENCE_DISTANCE = 6.0;
   public static final double SOUND_BLOCKS_PER_TICK = 17.165;
   private static final float MIN_AUDIBLE = 0.012F;
   public static final double VOICE_HALF_LIFE_SECONDS = 0.5;
   @NotNull
   private static final ArrayList<SpatialAudioPlayer.OneShot>[] active;
   @NotNull
   private static final HashMap<Long, Long> lastPlayed;
   @NotNull
   private static final ImpactCueLimiter impacts;

   private SpatialAudioPlayer() {
   }

   @JvmStatic
   public static final double gainAt(double distance, double maxRange) {
      double base = Math.sqrt(6.0 / Math.max(distance, 6.0));
      return base * (1.0 - INSTANCE.smoothstep(0.75 * maxRange, maxRange, distance));
   }

   @JvmStatic
   @NotNull
   public static final double[] bandWeights(double distance, double nearRange, double farRange, double maxRange) {
      double fade = 0.15 * maxRange;
      double near = 1.0 - INSTANCE.smoothstep(nearRange - fade / 2, nearRange + fade / 2, distance);
      double veryFar = INSTANCE.smoothstep(farRange - fade / 2, farRange + fade / 2, distance);
      double far = RangesKt.coerceAtLeast(1.0 - near - veryFar, 0.0);
      return new double[]{near, far, veryFar};
   }

   @JvmStatic
   @NotNull
   public static final double[] remap(@NotNull double[] weights, @NotNull boolean[] present) {
      Intrinsics.checkNotNullParameter(weights, "weights");
      Intrinsics.checkNotNullParameter(present, "present");
      double[] var10000 = Arrays.copyOf(weights, weights.length);
      Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
      double[] out = var10000;
      int[][] i = new int[3][];
      int[] target = new int[]{1, 2};
      i[0] = target;
      int[] var10002;
      if (weights[2] > weights[0]) {
         target = new int[]{2, 0};
         var10002 = target;
      } else {
         target = new int[]{0, 2};
         var10002 = target;
      }

      i[1] = var10002;
      target = new int[]{1, 0};
      i[2] = target;
      int[][] order = i;

      for (int ix = 0; ix < 3; ix++) {
         if (!present[ix] && out[ix] != 0.0) {
            Integer var18 = 0;
            int[] $this$firstOrNull$iv = order[ix];
            int $i$f$firstOrNull = 0;
            int var8 = 0;
            int var9 = $this$firstOrNull$iv.length;

            while (true) {
               if (var8 >= var9) {
                  var18 = null;
                  break;
               }

               int element$iv = $this$firstOrNull$iv[var8];
               int $i$a$_firstOrNull_SpatialAudioPlayer$remap$target$1 = 0;
               if (present[element$iv]) {
                  var18 = element$iv;
                  break;
               }

               var8++;
            }

            if (var18 != null) {
               int var17 = var18;
               out[var17] += out[ix];
               out[ix] = 0.0;
            }
         }
      }

      return out;
   }

   private final double smoothstep(double a, double b, double x) {
      if (b <= a) {
         return x >= b ? 1.0 : 0.0;
      } else {
         double t = RangesKt.coerceIn((x - a) / (b - a), 0.0, 1.0);
         return t * t * (3 - 2 * t);
      }
   }

   @JvmStatic
   public static final double voiceWeight(float level, double ageSeconds) {
      return level * Math.pow(0.5, Math.max(ageSeconds, 0.0) / 0.5);
   }

   public final void handle(@NotNull SpatialAudioMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         if (mc.player != null) {
            LocalPlayer player = mc.player;
            Vec3 pos = new Vec3(message.getX(), message.getY(), message.getZ());
            Entity source = message.getSourceId() >= 0 ? level.getEntity(message.getSourceId()) : null;
            boolean isOperator = message.getOperatorId() >= 0 && player.getId() == message.getOperatorId();
            boolean isCrew = source != null && player.getVehicle() != null && player.getRootVehicle() == source.getRootVehicle();
            List mix = (List)SpatialAudio.Category.getEntries();
            int camera = message.getCategory();
            Object var10000;
            if (0 <= camera ? camera < mix.size() : false) {
               var10000 = mix.get(camera);
            } else {
               int $i$a$_getOrElse_SpatialAudioPlayer$handle$category$1 = 0;
               var10000 = SpatialAudio.Category.WEAPON;
            }

            SpatialAudio.Category category = (SpatialAudio.Category)var10000;
            if (category == SpatialAudio.Category.WEAPON) {
               VehicleSettingsCategory var27 = VehicleSettingsCategory.Companion.fromWire(message.getVehicleCategory());
               if (var27 != null) {
                  int $i$a$_let_SpatialAudioPlayer$handle$mix$1 = 0;
                  var10000 = VehicleAudioMix.firing(var27);
               } else {
                  var10000 = null;
               }
            } else {
               var10000 = null;
            }

            VehicleAudioMix.Category mixx = (VehicleAudioMix.Category)var10000;
            if (!isOperator && !isCrew) {
               Vec3 camerax = mc.gameRenderer.getMainCamera().getPosition();
               double distance = camerax.distanceTo(pos);
               if (!(distance > message.getMaxRange())) {
                  double gain = gainAt(distance, message.getMaxRange()) * message.getGain();
                  if (!(gain < 0.012F)) {
                     ResourceLocation[] weights = new ResourceLocation[]{message.getNear(), message.getFar(), message.getVeryFar()};
                     ResourceLocation[] slots = weights;
                     var10000 = bandWeights(distance, message.getNearRange(), message.getFarRange(), message.getMaxRange());
                     int velocity = 0;
                     boolean[] delay = new boolean[3];

                     double[] var25;
                     for (var25 = (double[])var10000; velocity < 3; velocity++) {
                        delay[velocity] = slots[velocity] != null;
                     }

                     double[] weightsx = remap(var25, delay);
                     if (source != null) {
                        int $i$a$_let_SpatialAudioPlayer$handle$velocity$1 = 0;
                        var10000 = SpatialDoppler.entityVelocity(source);
                     } else {
                        var10000 = null;
                     }

                     Vec3 velocityx = (Vec3)var10000;
                     int delayx = (int)(distance / 17.165);

                     for (int i = 0; i < 3; i++) {
                        var10000 = slots[i];
                        if (slots[i] != null) {
                           ResourceLocation sound = (ResourceLocation)var10000;
                           float volume = (float)(gain * weightsx[i]);
                           if (!(volume < 0.012F)) {
                              int $i$f$queueClientWorkIfDelayed = 0;
                              if (delayx > 0) {
                                 final ClientLevel _lvl = level;
                                 final SpatialAudio.Category _cat = category;
                                 final ResourceLocation _snd = sound;
                                 final Vec3 _pos = pos;
                                 final float _vol = volume;
                                 final SpatialAudioMessage _msg = message;
                                 final Vec3 _vel = velocityx;
                                 final VehicleAudioMix.Category _mix = mixx;
                                 Mod.Companion.queueClientWork(
                                    delayx,
                                    () -> {
                                       if (Minecraft.getInstance().level == _lvl) {
                                          access$play(INSTANCE, _cat, _snd, _pos, _vol, _msg.getPitch(), _vel, false, _msg, _mix);
                                       }
                                    }
                                 );
                              } else {
                                 int $i$a$_queueClientWorkIfDelayed_SpatialAudioPlayer$handle$1 = 0;
                                 if (Minecraft.getInstance().level == level) {
                                    access$play(INSTANCE, category, sound, pos, volume, message.getPitch(), velocityx, false, message, mixx);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } else {
               boolean firstPersonView = mc.options.getCameraType().isFirstPerson() || ClientEventHandler.zoomVehicle;
               if (firstPersonView) {
                  var10000 = message.getFirstPerson();
                  if (var10000 == null) {
                     var10000 = message.getNear();
                     if (var10000 == null) {
                        var10000 = message.getFar();
                        if (var10000 == null) {
                           var10000 = message.getVeryFar();
                        }
                     }
                  }
               } else {
                  var10000 = message.getNear();
                  if (var10000 == null) {
                     var10000 = message.getFirstPerson();
                     if (var10000 == null) {
                        var10000 = message.getFar();
                        if (var10000 == null) {
                           var10000 = message.getVeryFar();
                        }
                     }
                  }
               }

               ResourceLocation interior = (ResourceLocation)var10000;
               if (interior != null) {
                  boolean relative = firstPersonView && message.getFirstPerson() != null;
                  this.play(category, interior, pos, RangesKt.coerceAtMost(message.getGain(), 1.0F), message.getPitch(), null, relative, message, mixx);
               }
            }
         }
      }
   }

   private final void play(
      SpatialAudio.Category category,
      ResourceLocation sound,
      Vec3 pos,
      float volume,
      float pitch,
      Vec3 velocity,
      boolean relative,
      SpatialAudioMessage message,
      VehicleAudioMix.Category mix
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         long key = (long)message.getSourceId() << 32 ^ sound.hashCode();
         long now = level.getGameTime();
         if (message.getSourceId() >= 0) {
            Long var10000 = lastPlayed.put(key, now);
            if (var10000 != null && var10000 == now) {
               return;
            }
         }

         if (lastPlayed.size() > 512) {
            lastPlayed.entrySet().removeIf(_a0 -> SpatialAudioPlayer.play$lambda$4(now, (Entry)_a0));
         }

         if (category != SpatialAudio.Category.EXPLOSION || message.getSourceId() >= 0 || impacts.admit(sound.hashCode(), pos.x, pos.y, pos.z, now)) {
            ArrayList voices = active[category.ordinal()];
            voices.removeIf(_a0 -> SpatialAudioPlayer.play$lambda$6((SpatialAudioPlayer.OneShot)_a0));
            if (voices.size() >= category.getCap()) {
               long nanos = System.nanoTime();
               Iterable $this$minByOrNull$iv = voices;
               int $i$f$minByOrNull = 0;
               Iterator iterator$iv = $this$minByOrNull$iv.iterator();
               Object var34;
               if (!iterator$iv.hasNext()) {
                  var34 = null;
               } else {
                  Object minElem$iv = iterator$iv.next();
                  if (!iterator$iv.hasNext()) {
                     var34 = minElem$iv;
                  } else {
                     SpatialAudioPlayer.OneShot it = (SpatialAudioPlayer.OneShot)minElem$iv;
                     int $i$a$_minByOrNull_SpatialAudioPlayer$play$weakest$1 = 0;
                     double minValue$iv = it.weight(nanos);

                     do {
                        Object e$iv = iterator$iv.next();
                        SpatialAudioPlayer.OneShot itx = (SpatialAudioPlayer.OneShot)e$iv;
                        int $i$a$_minByOrNull_SpatialAudioPlayer$play$weakest$1x = 0;
                        double v$iv = itx.weight(nanos);
                        if (Double.compare(minValue$iv, v$iv) > 0) {
                           minElem$iv = e$iv;
                           minValue$iv = v$iv;
                        }
                     } while (iterator$iv.hasNext());

                     var34 = minElem$iv;
                  }
               }

               var34 = (SpatialAudioPlayer.OneShot)var34;
               if ((SpatialAudioPlayer.OneShot)var34 == null) {
                  return;
               }

               SpatialAudioPlayer.OneShot weakest = (SpatialAudioPlayer.OneShot)var34;
               if (weakest.weight(nanos) >= volume) {
                  return;
               }

               weakest.cut();
               voices.remove(weakest);
            }

            SoundEvent var10002 = SoundEvent.createVariableRangeEvent(sound);
            Intrinsics.checkNotNullExpressionValue(var10002, "createVariableRangeEvent(...)");
            SpatialAudioPlayer.OneShot instance = new SpatialAudioPlayer.OneShot(var10002, volume, pitch, pos, velocity, relative, message, mix);
            voices.add(instance);
            mc.getSoundManager().play((SoundInstance)instance);
         }
      }
   }

   // $VF: synthetic method
   static void play$default(
      SpatialAudioPlayer var0,
      SpatialAudio.Category var1,
      ResourceLocation var2,
      Vec3 var3,
      float var4,
      float var5,
      Vec3 var6,
      boolean var7,
      SpatialAudioMessage var8,
      VehicleAudioMix.Category var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 256) != 0) {
         var9 = null;
      }

      var0.play(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public final void clear() {
      ArrayList[] var1 = active;
      int var2 = 0;

      for (int var3 = var1.length; var2 < var3; var2++) {
         ArrayList list = var1[var2];
         list.clear();
      }

      lastPlayed.clear();
      impacts.clear();
   }

   private static final boolean play$lambda$4(long $now, Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      Object var10001 = it.getValue();
      Intrinsics.checkNotNullExpressionValue(var10001, "<get-value>(...)");
      return $now - ((Number)var10001).longValue() > 40L;
   }

   private static final boolean play$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean play$lambda$6(SpatialAudioPlayer.OneShot it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.finished();
   }

   private static final boolean play$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   // $VF: synthetic method
   public static final void access$play(
      SpatialAudioPlayer $this,
      SpatialAudio.Category category,
      ResourceLocation sound,
      Vec3 pos,
      float volume,
      float pitch,
      Vec3 velocity,
      boolean relative,
      SpatialAudioMessage message,
      VehicleAudioMix.Category mix
   ) {
      $this.play(category, sound, pos, volume, pitch, velocity, relative, message, mix);
   }

   static {
      int var0 = 0;
      int var1 = SpatialAudio.Category.getEntries().size();

      ArrayList[] var2;
      for (var2 = new ArrayList[var1]; var0 < var1; var0++) {
         var2[var0] = new ArrayList();
      }

      active = var2;
      lastPlayed = new HashMap<>();
      impacts = new ImpactCueLimiter(2L, 8);
   }

      public static final class OneShot extends AbstractTickableSoundInstance implements DopplerSound, AttributedVehicleSound, VehicleAudioMix.Tagged {
      private final float level;
      @Nullable
      private final Vec3 velocity;
      @NotNull
      private final SpatialAudioMessage origin;
      @Nullable
      private final VehicleAudioMix.Category mix;
      private final long started;

      public OneShot(
         @NotNull SoundEvent event,
         float level,
         float pitch,
         @NotNull Vec3 pos,
         @Nullable Vec3 velocity,
         boolean relative,
         @NotNull SpatialAudioMessage origin,
         @Nullable VehicleAudioMix.Category mix
      ) {
         super(event, SoundSource.BLOCKS, RandomSource.create());
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(origin, "origin");
         this.level = level;
         this.velocity = velocity;
         this.origin = origin;
         this.mix = mix;
         this.started = System.nanoTime();
         super.volume = this.level;
         super.pitch = pitch;
         super.looping = false;
         super.delay = 0;
         super.relative = relative;
         super.attenuation = Attenuation.NONE;
         if (relative) {
            super.x = 0.0;
            super.y = 0.0;
            super.z = 0.0;
         } else {
            super.x = pos.x;
            super.y = pos.y;
            super.z = pos.z;
         }
      }

      // $VF: synthetic method
      public OneShot(
         SoundEvent var1,
         float var2,
         float var3,
         Vec3 var4,
         Vec3 var5,
         boolean var6,
         SpatialAudioMessage var7,
         VehicleAudioMix.Category var8,
         int var9,
         DefaultConstructorMarker var10
      ) {
      this(var1, var2, var3, var4, var5, var6, var7, ((var9 & 128) != 0 ? (null) : var8));
   }

      public final float getLevel() {
         return this.level;
      }

      @Nullable
      @Override
      public VehicleAudioMix.Category vehicleMixCategory() {
         return this.mix;
      }

      public void tick() {
      }

      @Nullable
      @Override
      public Vec3 dopplerVelocity() {
         return this.velocity;
      }

      @Nullable
      @Override
      public UUID eliteSourceEntity() {
         return null;
      }

      @Nullable
      @Override
      public String eliteWeapon() {
         return this.origin.getWeapon();
      }

      @NotNull
      @Override
      public String eliteChannel() {
         return "spatial";
      }

      public final void cut() {
         this.stop();
         Minecraft.getInstance().getSoundManager().stop((SoundInstance)this);
      }

      public final double weight(long nanos) {
         return SpatialAudioPlayer.voiceWeight(this.level, (nanos - this.started) / 1.0E9);
      }

      public final boolean finished() {
         return this.isStopped() || !Minecraft.getInstance().getSoundManager().isActive((SoundInstance)this) && System.nanoTime() - this.started > 250000000L;
      }
   }
}
