package com.atsuishio.superbwarfare.client.sound.vehicle;

import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix;
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.data.gun.FireLoopInfo;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehicleFireLoopAudio {
   @NotNull
   public static final VehicleFireLoopAudio INSTANCE = new VehicleFireLoopAudio();
   private static final float LOOP_FADE_TICKS = 2.0F;
   private static final float MIN_AUDIBLE = 0.004F;
   @NotNull
   private static final WeakHashMap<DefaultVehicleData, Map<FireLoopChannel<ResourceLocation>, VehicleFireLoopAudio.LoopChannel>> loopChannels = new WeakHashMap<>();
   @NotNull
   private static final HashMap<Pair<UUID, FireLoopChannel<ResourceLocation>>, VehicleFireLoopAudio.Burst> bursts = new HashMap<>();
   private static long clock;

   private VehicleFireLoopAudio() {
   }

   private final Map<FireLoopChannel<ResourceLocation>, VehicleFireLoopAudio.LoopChannel> loopChannelsOf(VehicleEntity vehicle) {
      Map $this$getOrPut$iv = loopChannels;
      Object key$iv = vehicle.computed();
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(key$iv);
      Object var65;
      if (value$iv == null) {
         int $i$a$_getOrPut_VehicleFireLoopAudio$loopChannelsOf$1 = 0;
         HashMap seats = new HashMap();
         Iterable $this$forEachIndexed$iv = vehicle.computed().seats();
         int $i$f$forEachIndexed = 0;
         int index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int destination$iv$iv = index$iv++;
            if (destination$iv$iv < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            SeatInfo $i$f$mapValuesTo = (SeatInfo)item$iv;
            int index = destination$iv$iv;
            int $i$a$_forEachIndexed_VehicleFireLoopAudio$loopChannelsOf$1$1 = 0;

            for (String weapon : $i$f$mapValuesTo.weapons()) {
               seats.putIfAbsent(weapon, index);
            }
         }

         HashMap infos = new HashMap();
         ArrayList weapons = new ArrayList();

         for (Entry var47 : (java.util.Set<Entry>)(java.util.Set)vehicle.getGunDataMap().entrySet()) {
            String name = (String)var47.getKey();
            GunData data = (GunData)var47.getValue();
            var65 = data.get(GunProp.SOUND_INFO).getFireLoop();
            if (var65 != null) {
               FireLoopInfo info = (FireLoopInfo)var65;
               var _loop = info.getLoop();
               if (_loop != null) {
                  ResourceLocation var62 = _loop.getLocation();
                  if (var62 != null) {
                     ResourceLocation loop = var62;
                     infos.put(name, info);
                     Collection var56 = weapons;
                     Integer var10003 = (Integer)seats.get(name);
                     var56.add(new Triple(name, var10003 != null ? var10003 : -1, loop));
                  }
               }
            }
         }

         Map $this$mapValues$iv = FireLoopChannelState.Companion.channels(weapons);
         int $i$f$mapValues = 0;
         Map destination$iv$iv = new LinkedHashMap(MapsKt.mapCapacity($this$mapValues$iv.size()));
         int $i$f$mapValuesTo = 0;
         Iterable $this$associateByTo$iv$iv$iv = $this$mapValues$iv.entrySet();
         int $i$f$associateByTo = 0;

         for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
            Entry it$iv$iv = (Entry)element$iv$iv$iv;
            int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
            Object var10001 = it$iv$iv.getKey();
            Entry var22 = (Entry)element$iv$iv$iv;
            Object var23 = var10001;
            int $i$a$_mapValues_VehicleFireLoopAudio$loopChannelsOf$1$2 = 0;
            List names = (List)var22.getValue();
            FireLoopInfo var63 = (FireLoopInfo)MapsKt.getValue(infos, CollectionsKt.first(names));
            Iterable $this$associateWith$iv = names;
            FireLoopInfo var28 = var63;
            int $i$f$associateWith = 0;
            LinkedHashMap result$iv = new LinkedHashMap(
               RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
            );
            int $i$f$associateWithTo = 0;

            for (Object element$iv$iv : $this$associateWith$iv) {
               Map var64 = result$iv;
               String it = (String)element$iv$iv;
               Map var37 = var64;
               int $i$a$_associateWith_VehicleFireLoopAudio$loopChannelsOf$1$2$1 = 0;
               Integer var39 = ((FireLoopInfo)MapsKt.getValue(infos, it)).getHoldTicks();
               var37.put(element$iv$iv, var39);
            }

            Map var41 = result$iv;
            VehicleFireLoopAudio.LoopChannel var40 = new VehicleFireLoopAudio.LoopChannel(var28, var41);
            destination$iv$iv.put(var23, var40);
         }

         $this$getOrPut$iv.put(key$iv, destination$iv$iv);
         var65 = destination$iv$iv;
      } else {
         var65 = (SoundEvent)value$iv;
      }

      return (Map<FireLoopChannel<ResourceLocation>, VehicleFireLoopAudio.LoopChannel>)var65;
   }

   public final void clear() {
      for (Object var10000 : bursts.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         VehicleFireLoopAudio.Burst burst = (VehicleFireLoopAudio.Burst)var10000;
         this.stop(burst);
      }

      bursts.clear();
      loopChannels.clear();
      FireLoopClipLength.INSTANCE.clear();
   }

   private final void stop(VehicleFireLoopAudio.Burst burst) {
      VehicleFireLoopAudio.Voice var10000 = burst.getNear();
      if (var10000 != null) {
         var10000.stopNow();
      }

      var10000 = burst.getFar();
      if (var10000 != null) {
         var10000.stopNow();
      }

      burst.setNear(null);
      burst.setFar(null);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level != null && mc.player != null) {
            if (!mc.isPaused()) {
               clock++;
               long now = clock;

               for (Entity entity : level.entitiesForRendering()) {
                  VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
                  if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null) {
                     VehicleEntity vehicle = var10000;
                     if (!vehicle.isRemoved()) {
                        for (Entry var10 : (java.util.Set<Entry>)(java.util.Set)this.loopChannelsOf(vehicle).entrySet()) {
                           VehicleFireLoopAudio.Burst var27 = null;
                           label93: {
                              FireLoopChannel id = (FireLoopChannel)var10.getKey();
                              VehicleFireLoopAudio.LoopChannel channel = (VehicleFireLoopAudio.LoopChannel)var10.getValue();
                              Pair key = TuplesKt.to(vehicle.getUUID(), id);
                              VehicleFireLoopAudio.Burst var26 = bursts.get(key);
                              if (var26 != null) {
                                 VehicleFireLoopAudio.Burst var15 = var26;
                                 int $i$a$_takeIf_VehicleFireLoopAudio$tick$burst$1 = 0;
                                 var27 = var15.getVehicle() == vehicle ? var15 : null;
                                 if (var27 != null) {
                                    break label93;
                                 }
                              }

                              VehicleFireLoopAudio.Burst var24 = new VehicleFireLoopAudio.Burst(vehicle, channel);
                              int $i$a$_also_VehicleFireLoopAudio$tick$burst$2 = 0;
                              VehicleFireLoopAudio.Burst var28 = bursts.remove(key);
                              if (var28 != null) {
                                 VehicleFireLoopAudio.Burst var18 = var28;
                                 VehicleFireLoopAudio var19 = INSTANCE;
                                 int $i$a$_let_VehicleFireLoopAudio$tick$burst$2$1 = 0;
                                 var19.stop(var18);
                              }

                              bursts.put(key, var24);
                              var27 = var24;
                           }

                           VehicleFireLoopAudio.Burst burst = var27;
                           burst.setSeen(now);
                           Intrinsics.checkNotNull(mc);
                           this.update(mc, burst, now);
                        }
                     }
                  }
               }

               Iterator iterator = bursts.values().iterator();

               while (iterator.hasNext()) {
                  Object var29 = iterator.next();
                  Intrinsics.checkNotNullExpressionValue(var29, "next(...)");
                  VehicleFireLoopAudio.Burst burst = (VehicleFireLoopAudio.Burst)var29;
                  if (burst.getSeen() != now) {
                     this.stop(burst);
                     iterator.remove();
                  }
               }
            }
         } else {
            if (!bursts.isEmpty()) {
               this.clear();
            }
         }
      }
   }

   private final void update(Minecraft mc, VehicleFireLoopAudio.Burst burst, long now) {
      VehicleEntity vehicle = burst.getVehicle();
      FireLoopInfo info = burst.getInfo();
      boolean firing = burst.getState().read(_a0 -> VehicleFireLoopAudio.update$lambda$6(vehicle, _a0));
      if (firing || burst.getState().getActive() || burst.getNear() != null) {
         Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
         boolean crew = (mc.player != null ? mc.player.getRootVehicle() : null) == vehicle;
         double distance = crew ? 0.0 : camera.distanceTo(vehicle.position());
         int lag = crew ? 0 : (int)(distance / 17.165);
         boolean firstPersonView = crew && (mc.options.getCameraType().isFirstPerson() || ClientEventHandler.zoomVehicle);
         float gain = crew
            ? RangesKt.coerceAtMost(info.getVolume(), 1.0F)
            : RangesKt.coerceAtMost((float)(SpatialAudioPlayer.gainAt(distance, info.getMaxRange()) * info.getVolume()), 1.0F);
         double[] var10000;
         if (crew) {
            double[] farWeight = new double[]{1.0, 0.0, 0.0};
            var10000 = farWeight;
         } else {
            var10000 = SpatialAudioPlayer.bandWeights(distance, info.getNearRange(), info.getFarRange(), info.getMaxRange());
         }

         double[] weights = var10000;
         float farWeight = info.getLoopFar() == null ? 0.0F : (float)(weights[1] + weights[2]);
         float nearGain = gain * (1.0F - farWeight);
         float farGain = gain * farWeight;
         SoundEvent var31;
         if (firstPersonView) {
            var31 = info.getStart1P();
            if (var31 == null) {
               var31 = info.getStart();
            }
         } else {
            var31 = info.getStart();
         }

         SoundEvent start = var31;
         FireLoopTimeline.Companion var32 = FireLoopTimeline.Companion;
         int var10001 = info.getStartTicks();
         Double var10002 = FireLoopClipLength.INSTANCE.millis(start);
         if (var10002 != null) {
            double it = var10002.doubleValue();
            int var27 = var10001;
            FireLoopTimeline.Companion var26 = var32;
            int $i$a$_let_VehicleFireLoopAudio$update$join$1 = 0;
            double var38;
            if (crew) {
               var38 = 1.0;
            } else {
               VehicleFireLoopAudio var39 = INSTANCE;
               Intrinsics.checkNotNull(camera);
               var38 = var39.dopplerFactor(camera, vehicle);
            }

            Double var28 = it / var38;
            var32 = var26;
            var10001 = var27;
            var10002 = var28;
         } else {
            var10002 = null;
         }

         int join = var32.joinTicks(var10001, var10002);

         for (FireLoopTimeline.Cue cue : burst.getState().cues(firing, now, lag, join)) {
            if (EliteDiagnostics.isClientEnabled()) {
               Entity var33 = vehicle;
               String var41 = "FIRE_LOOP_" + cue;
               Object[] var30 = new Object[8];
               var30[0] = "seat";
               var30[1] = vehicle.getSeatIndex((Entity)mc.player);
               var30[2] = "loop";
               SoundEvent var10005 = info.getLoop();
               var30[3] = var10005 != null ? var10005.getLocation() : null;
               var30[4] = "crew";
               var30[5] = crew;
               var30[6] = "lag";
               var30[7] = lag;
               EliteDiagnostics.record(var33, "audio", var41, var30);
            }

            switch (cue) {
               case START:
                  this.play(mc, start, vehicle, nearGain, lag, firstPersonView);
                  break;
               case LOOP:
                  SoundEvent var10003;
                  if (firstPersonView) {
                     var10003 = info.getLoop1P();
                     if (var10003 == null) {
                        var10003 = info.getLoop();
                     }
                  } else {
                     var10003 = info.getLoop();
                  }

                  burst.setNear(this.loop(mc, var10003, vehicle, nearGain, lag, firstPersonView));
                  if (!crew) {
                     burst.setFar(this.loop(mc, info.getLoopFar(), vehicle, farGain, lag, false));
                  }
                  break;
               case STOP:
                  VehicleFireLoopAudio.Voice var34 = burst.getNear();
                  if (var34 != null) {
                     var34.release();
                  }

                  VehicleFireLoopAudio.Voice var35 = burst.getFar();
                  if (var35 != null) {
                     var35.release();
                  }

                  burst.setNear(null);
                  burst.setFar(null);
                  SoundEvent var42;
                  if (firstPersonView) {
                     var42 = info.getTail1P();
                     if (var42 == null) {
                        var42 = info.getTail();
                     }
                  } else {
                     var42 = info.getTail();
                  }

                  this.play(mc, var42, vehicle, nearGain, lag, firstPersonView);
                  this.play(mc, info.getTailFar(), vehicle, farGain, lag, false);
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }

         VehicleFireLoopAudio.Voice var36 = burst.getNear();
         if (var36 != null) {
            var36.target(nearGain, lag);
         }

         VehicleFireLoopAudio.Voice var37 = burst.getFar();
         if (var37 != null) {
            var37.target(farGain, lag);
         }
      }
   }

   private final VehicleFireLoopAudio.Voice loop(Minecraft mc, SoundEvent sound, VehicleEntity vehicle, float gain, int lag, boolean relative) {
      if (sound == null) {
         return null;
      } else {
         VehicleFireLoopAudio.Voice var7 = new VehicleFireLoopAudio.Voice(sound, vehicle, true, RangesKt.coerceIn(gain, 0.0F, 1.0F), lag, relative);
         int $i$a$_also_VehicleFireLoopAudio$loop$1 = 0;
         mc.getSoundManager().play((SoundInstance)var7);
         return var7;
      }
   }

   private final double dopplerFactor(Vec3 listener, VehicleEntity vehicle) {
      Vec3 toListener = listener.subtract(vehicle.position());
      double distance = toListener.length();
      if (distance < 0.001) {
         return 1.0;
      } else {
         Vec3 var10000 = SpatialDoppler.relativeVelocity(SpatialDoppler.entityVelocity(vehicle), SpatialDoppler.listenerVelocity());
         if (var10000 == null) {
            return 1.0;
         } else {
            Vec3 relative = var10000;
            double approach = relative.dot(toListener) / distance;
            return RangesKt.coerceIn(343.29999999999995 / (343.29999999999995 - approach), 1.0, 4.0);
         }
      }
   }

   private final void play(Minecraft mc, SoundEvent sound, VehicleEntity vehicle, float gain, int lag, boolean relative) {
      if (sound != null) {
         if (!(gain < 0.004F)) {
            mc.getSoundManager().play((SoundInstance)(new VehicleFireLoopAudio.Voice(sound, vehicle, false, gain, lag, relative)));
         }
      }
   }

   private static final int update$lambda$6(VehicleEntity $vehicle, String name) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(name, "name");
      GunData var10000 = $vehicle.getGunData(name);
      return var10000 != null && var10000.shootTimer != null ? var10000.shootTimer.get() : 0;
   }

      private static final class Burst {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final VehicleFireLoopAudio.LoopChannel channel;
      @NotNull
      private final FireLoopInfo info;
      @NotNull
      private final FireLoopChannelState state;
      @Nullable
      private VehicleFireLoopAudio.Voice near;
      @Nullable
      private VehicleFireLoopAudio.Voice far;
      private long seen;

      public Burst(@NotNull VehicleEntity vehicle, @NotNull VehicleFireLoopAudio.LoopChannel channel) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(channel, "channel");
         this.vehicle = vehicle;
         this.channel = channel;
         this.info = this.channel.getInfo();
         this.state = new FireLoopChannelState(this.channel.getHoldTicks(), this.info.getStartTicks());
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final VehicleFireLoopAudio.LoopChannel getChannel() {
         return this.channel;
      }

      @NotNull
      public final FireLoopInfo getInfo() {
         return this.info;
      }

      @NotNull
      public final FireLoopChannelState getState() {
         return this.state;
      }

      @Nullable
      public final VehicleFireLoopAudio.Voice getNear() {
         return this.near;
      }

      public final void setNear(@Nullable VehicleFireLoopAudio.Voice var1) {
         this.near = var1;
      }

      @Nullable
      public final VehicleFireLoopAudio.Voice getFar() {
         return this.far;
      }

      public final void setFar(@Nullable VehicleFireLoopAudio.Voice var1) {
         this.far = var1;
      }

      public final long getSeen() {
         return this.seen;
      }

      public final void setSeen(long var1) {
         this.seen = var1;
      }
   }

      private static final class LoopChannel {
      @NotNull
      private final FireLoopInfo info;
      @NotNull
      private final Map<String, Integer> holdTicks;

      public LoopChannel(@NotNull FireLoopInfo info, @NotNull Map<String, Integer> holdTicks) {
         super();
         Intrinsics.checkNotNullParameter(info, "info");
         Intrinsics.checkNotNullParameter(holdTicks, "holdTicks");
         this.info = info;
         this.holdTicks = holdTicks;
      }

      @NotNull
      public final FireLoopInfo getInfo() {
         return this.info;
      }

      @NotNull
      public final Map<String, Integer> getHoldTicks() {
         return this.holdTicks;
      }
   }

      private static final class Voice extends AbstractTickableSoundInstance implements DopplerSound, AttributedVehicleSound, VehicleAudioMix.Tagged {
      @NotNull
      private final VehicleEntity vehicle;
      private int lag;
      private float targetVolume;
      private float releaseStep;

      public Voice(@NotNull SoundEvent event, @NotNull VehicleEntity vehicle, boolean loop, float level, int lag, boolean relative) {
         super(event, SoundSource.BLOCKS, RandomSource.create());
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         this.vehicle = vehicle;
         this.lag = lag;
         this.targetVolume = level;
         super.looping = loop;
         super.delay = 0;
         super.relative = relative;
         super.attenuation = Attenuation.NONE;
         super.volume = level;
         this.follow();
      }

      public final void target(float level, int lag) {
         this.targetVolume = RangesKt.coerceIn(level, 0.0F, 1.0F);
         this.lag = lag;
      }

      public final void release() {
         this.releaseStep = Math.max(super.volume / 2.0F, 0.01F);
      }

      public final void stopNow() {
         this.stop();
      }

      private final void follow() {
         if (super.relative) {
            super.x = 0.0;
            super.y = 0.0;
            super.z = 0.0;
         } else {
            Vec3 motion = this.vehicle.getDeltaMovement();
            super.x = this.vehicle.getX() - motion.x * this.lag;
            super.y = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4 - motion.y * this.lag;
            super.z = this.vehicle.getZ() - motion.z * this.lag;
         }
      }

      public boolean canStartSilent() {
         return true;
      }

      public void tick() {
         if (this.vehicle.isRemoved()) {
            this.stop();
         } else {
            this.follow();
            if (super.looping) {
               if (this.releaseStep > 0.0F) {
                  super.volume = super.volume - this.releaseStep;
                  if (super.volume <= 0.001F) {
                     super.volume = 0.0F;
                     this.stop();
                  }
               } else {
                  super.volume = super.volume + (this.targetVolume - super.volume) * 0.6F;
               }
            }
         }
      }

      @Nullable
      @Override
      public Vec3 dopplerVelocity() {
         return super.relative ? null : SpatialDoppler.entityVelocity(this.vehicle);
      }

      @Nullable
      @Override
      public VehicleAudioMix.Category vehicleMixCategory() {
         return VehicleAudioMix.weaponsOf(this.vehicle);
      }

      @NotNull
      @Override
      public UUID eliteSourceEntity() {
         UUID var10000 = this.vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         return var10000;
      }

      @NotNull
      @Override
      public String eliteChannel() {
         return "fire_loop";
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[FireLoopTimeline.Cue.values().length];

         try {
            var0[FireLoopTimeline.Cue.START.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[FireLoopTimeline.Cue.LOOP.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[FireLoopTimeline.Cue.STOP.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
