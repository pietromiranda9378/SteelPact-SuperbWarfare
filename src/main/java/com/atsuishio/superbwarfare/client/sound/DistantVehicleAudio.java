package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController;
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class DistantVehicleAudio {
   @NotNull
   public static final DistantVehicleAudio INSTANCE = new DistantVehicleAudio();
   @NotNull
   private static final LinkedHashMap<UUID, DistantVehicleAudio.EngineLoop> loops = new LinkedHashMap<>();
   @NotNull
   private static final LinkedHashMap<String, Function<VehicleEntity, SoundEvent>> providers = new LinkedHashMap<>();
   @Nullable
   private static Object level;

   private DistantVehicleAudio() {
   }

   @JvmStatic
   public static final void registerEngineProvider(@NotNull String id, @NotNull Function<VehicleEntity, SoundEvent> provider) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(provider, "provider");
      providers.put(id, provider);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (level != mc.level) {
            Collection var10000 = loops.values();
            Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
            Iterable world = var10000;
            SoundManager eye = mc.getSoundManager();
            int $i$f$forEach = 0;

            for (Object element$iv : world) {
               SoundInstance p0 = (SoundInstance)element$iv;
               int $i$a$_forEach_DistantVehicleAudio$tick$1 = 0;
               eye.stop(p0);
            }

            loops.clear();
            level = mc.level;
         }

         if (mc.level != null) {
            ClientLevel world = mc.level;
            if (!mc.isPaused()) {
               Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
               HashSet wanted = new HashSet();
               Sequence var25 = SequencesKt.filter(CollectionsKt.asSequence(FarVehicleClient.INSTANCE.getStore().values()), _a0 -> DistantVehicleAudio.tick$lambda$0(eye, _a0));
               int $i$f$sortedBy = 0;

               for (FarVehicleStore.Entry entry : SequencesKt.toList(SequencesKt.take(SequencesKt.sortedWith((Sequence<FarVehicleStore.Entry>)var25, java.util.Comparator.comparingDouble(it -> it.getCurrent().distanceSquared(eye.x, eye.y, eye.z))), 12))) {
                  VehicleEntity var42 = FarVehicleClient.INSTANCE.resolve(entry, 1.0F);
                  if (var42 != null) {
                     VehicleEntity vehicle = var42;
                     boolean var43;
                     if (mc.player != null) {
                        Entity p0 = (Entity)mc.player;
                        int $i$a$_let_DistantVehicleAudio$tick$2 = 0;
                        var43 = vehicle.hasPassenger(p0);
                     } else {
                        var43 = false;
                     }

                     if (!var43) {
                        VehicleAudioProfiles.Layer authored = VehicleAudioController.distantLayer(vehicle);
                        if (authored != null) {
                           UUID var44 = vehicle.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var44, "getUUID(...)");
                           if (VehicleAudioController.voices(var44)) {
                              continue;
                           }
                        }

                        boolean jet = vehicle.getVehicleType() == VehicleType.AIRPLANE;
                        SoundEvent var45;
                        if (authored != null) {
                           var45 = SoundEvent.createVariableRangeEvent(authored.getLoop());
                        } else if (jet) {
                           VehicleFlightStrategy ground = vehicle.resolveVehicleFlightStrategy();
                           FixedWingFlightStrategy var46 = ground instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)ground : null;
                           if ((ground instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)ground : null) == null) {
                              continue;
                           }

                           FixedWingFlightStrategy strategy = var46;
                           if (strategy.getHandling().getPropellerPowerReferenceSpeedMps() > 0.0) {
                              continue;
                           }

                           var45 = (SoundEvent)ModSounds.DISTANT_JET_ENGINE.get();
                        } else {
                           VehicleType[] var32 = new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.HELICOPTER};
                           if (!CollectionsKt.contains(SetsKt.setOf(var32), vehicle.getVehicleType()) || vehicle.position().distanceToSqr(eye) > 262144.0) {
                              continue;
                           }

                           Collection var47 = providers.values();
                           Intrinsics.checkNotNullExpressionValue(var47, "<get-values>(...)");
                           Iterator var35 = var47.iterator();

                           while (true) {
                              if (!var35.hasNext()) {
                                 var45 = null;
                                 break;
                              }

                              Function it = (Function)var35.next();
                              int $i$a$_firstNotNullOfOrNull_DistantVehicleAudio$tick$sound$1 = 0;
                              SoundEvent var37 = (SoundEvent)it.apply(vehicle);
                              if (var37 != null) {
                                 var45 = var37;
                                 break;
                              }
                           }

                           if (var45 == null) {
                              var45 = vehicle.getEngineSound();
                              if (var45 == null) {
                                 continue;
                              }
                           }
                        }

                        SoundEvent sound = var45;
                        wanted.add(vehicle.getUUID());
                        DistantVehicleAudio.EngineLoop old = loops.get(vehicle.getUUID());
                        if (old != null && !old.isStopped()) {
                           old.setVehicle(vehicle);
                        } else {
                           Intrinsics.checkNotNull(sound);
                           DistantVehicleAudio.EngineLoop block = new DistantVehicleAudio.EngineLoop(
                              vehicle, sound, jet, authored != null ? authored.getRange() : null
                           );
                           int $i$a$_also_DistantVehicleAudio$tick$3 = 0;
                           loops.put(vehicle.getUUID(), block);
                           mc.getSoundManager().play((SoundInstance)block);
                        }

                        if (jet
                           && world.getGameTime() % 4L == 0L
                           && vehicle.getDeltaMovement().lengthSqr() > 2.25
                           && vehicle.position().distanceToSqr(eye) < 16384.0) {
                           BlockPos block = vehicle.blockPosition();
                           if (world.hasChunkAt(block)) {
                              int groundx = world.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, block.getX(), block.getZ());
                              double var39 = vehicle.getY() - groundx;
                              if (1.0 <= var39 ? var39 <= 18.0 : false) {
                                 BlockState state = world.getBlockState(new BlockPos(block.getX(), groundx - 1, block.getZ()));
                                 if (!state.isAir()) {
                                    byte var41 = 3;

                                    for (int var18 = 0; var18 < var41; var18++) {
                                       int $i$a$_repeat_DistantVehicleAudio$tick$4 = 0;
                                       world.addParticle(
                                          (ParticleOptions)(new BlockParticleOption(ParticleTypes.BLOCK, state)),
                                          vehicle.getX() + (var18 - 1) * 1.2,
                                          groundx + 0.06,
                                          vehicle.getZ(),
                                          (var18 - 1) * 0.07,
                                          0.06,
                                          0.0
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               loops.entrySet().removeIf(_a0 -> DistantVehicleAudio.tick$lambda$6(wanted, mc, (Entry)_a0));
            }
         }
      }
   }

   private static final boolean tick$lambda$0(Vec3 $eye, FarVehicleStore.Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return !it.getCurrent().getWreck() && it.getCurrent().getPower() > 0.01F && it.getCurrent().distanceSquared($eye.x, $eye.y, $eye.z) <= 2560000.0;
   }

   private static final boolean tick$lambda$6(HashSet $wanted, Minecraft $mc, Entry var2) {
      Intrinsics.checkNotNullParameter($wanted, "$wanted");
      Intrinsics.checkNotNullParameter(var2, "<destruct>");
      Object var10000 = var2.getKey();
      Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
      UUID id = (UUID)var10000;
      var10000 = var2.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      DistantVehicleAudio.EngineLoop sound = (DistantVehicleAudio.EngineLoop)var10000;
      boolean var6;
      if (!$wanted.contains(id)) {
         $mc.getSoundManager().stop((SoundInstance)sound);
         var6 = true;
      } else {
         var6 = false;
      }

      return var6;
   }

   private static final boolean tick$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class EngineLoop extends AbstractTickableSoundInstance implements DopplerSound, VehicleAudioMix.Tagged {
      @NotNull
      private VehicleEntity vehicle;
      private final boolean jet;
      @Nullable
      private final Float authoredRange;

      public EngineLoop(@NotNull VehicleEntity vehicle, @NotNull SoundEvent sound, boolean jet, @Nullable Float authoredRange) {
         super(sound, SoundSource.NEUTRAL, RandomSource.create());
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(sound, "sound");
         this.vehicle = vehicle;
         this.jet = jet;
         this.authoredRange = authoredRange;
         super.looping = true;
         super.delay = 0;
         super.attenuation = Attenuation.NONE;
         super.volume = 0.0F;
      }

      // $VF: synthetic method
      public EngineLoop(VehicleEntity var1, SoundEvent var2, boolean var3, Float var4, int var5, DefaultConstructorMarker var6) {
      this(var1, var2, var3, ((var5 & 8) != 0 ? (null) : var4));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final void setVehicle(@NotNull VehicleEntity var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.vehicle = var1;
      }

      public final boolean getJet() {
         return this.jet;
      }

      @Nullable
      public final Float getAuthoredRange() {
         return this.authoredRange;
      }

      @Nullable
      @Override
      public VehicleAudioMix.Category vehicleMixCategory() {
         return VehicleAudioMix.engineOf(this.vehicle);
      }

      @Nullable
      @Override
      public Vec3 dopplerVelocity() {
         Vec3 moved = SpatialDoppler.entityVelocity(this.vehicle);
         return moved.lengthSqr() > 1.0E-8 ? moved : this.vehicle.getDeltaMovement();
      }

      public boolean canStartSilent() {
         return true;
      }

      public void tick() {
         Minecraft mc = Minecraft.getInstance();
         if (this.vehicle.level() == mc.level && !this.vehicle.isRemoved() && !this.vehicle.isWreck()) {
            super.x = this.vehicle.getX();
            super.y = this.vehicle.getY();
            super.z = this.vehicle.getZ();
            Vec3 offset = this.vehicle.position().subtract(mc.gameRenderer.getMainCamera().getPosition());
            double distance = offset.length();
            double speed = this.vehicle.getDeltaMovement().length();
            double nearFade = RangesKt.coerceIn((distance - 64) / 96, 0.0, 1.0);
            double rangeFade = RangesKt.coerceIn(1 - distance / (this.jet ? 1600 : 512), 0.0, 1.0);
            double flyby = this.jet && speed > 1.5 ? 0.35 * RangesKt.coerceIn(1 - distance / 128, 0.0, 1.0) : 0.0;
            super.volume = this.authoredRange != null
               ? (float)(SpatialAudioPlayer.gainAt(distance, this.authoredRange.floatValue()) * 0.85)
               : (float)((this.jet ? 0.24 : 0.16) * nearFade * rangeFade * rangeFade + flyby);
            super.pitch = (float)(0.75 + Math.min(0.3, speed * 0.08));
         } else {
            this.stop();
         }
      }
   }
}
