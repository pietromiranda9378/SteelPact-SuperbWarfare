package com.atsuishio.superbwarfare.client.sound.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound;
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix;
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehicleAudioController {
   @NotNull
   public static final VehicleAudioController INSTANCE = new VehicleAudioController();
   private static final int MAX_VEHICLES = 12;
   private static final float LOOP_FADE_OUT_TICKS = 8.0F;
   private static final int TURRET_SETTLE_TICKS = 3;
   private static final int SPEED_SPAN = 4;
   private static final long FLYBY_QUIET_TICKS = 70L;
   private static final int HISTORY = 100;
   private static final float CREATE_GAIN = 0.004F;
   private static final float KEEP_GAIN = 0.002F;
   private static final int OFF_HOLD_TICKS = 30;
   private static final long IGNITION_QUIET_TICKS = 25L;
   public static final float BURNER_RISE_RATE = 0.4F;
   public static final float BURNER_FALL_RATE = 0.22F;
   private static final float MAX_VOICE_LEVEL = 1.45F;
   private static final float JET_WEP_GAIN = 1.3F;
   private static final float JET_DRY_BOOST_TRIM = 0.68F;
   private static final float JET_DRY_IDLE_TRIM = 0.8F;
   @NotNull
   private static final LinkedHashMap<UUID, VehicleAudioController.State> states = new LinkedHashMap<>();
   private static boolean firstStartLogged;
   private static long clock;

   private VehicleAudioController() {
   }

   private final ResourceLocation typeId(VehicleEntity vehicle) {
      return ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
   }

   private final VehicleAudioProfiles.Profile profile(VehicleEntity vehicle) {
      return VehicleAudioProfiles.forType(this.typeId(vehicle));
   }

   @JvmStatic
   public static final boolean ownsEngine(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      VehicleAudioProfiles.Profile var10000 = INSTANCE.profile(vehicle);
      return (var10000 != null ? var10000.getEngine() : null) != null;
   }

   @JvmStatic
   public static final boolean ownsTurret(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      VehicleAudioProfiles.Profile var10000 = INSTANCE.profile(vehicle);
      return (var10000 != null ? var10000.getTurret() : null) != null;
   }

   @JvmStatic
   public static final boolean voices(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return states.containsKey(id);
   }

   @JvmStatic
   @Nullable
   public static final VehicleAudioProfiles.Layer distantLayer(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      VehicleAudioProfiles.Profile var10000 = INSTANCE.profile(vehicle);
      return var10000 != null ? var10000.getDistant() : null;
   }

   public final void clear() {
      Minecraft mc = Minecraft.getInstance();

      for (Object var10000 : states.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         VehicleAudioController.State state = (VehicleAudioController.State)var10000;
         Intrinsics.checkNotNull(mc);
         this.release(mc, state, true);
      }

      states.clear();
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
         LocalPlayer player = mc.player;
         if (level != null && player != null) {
            if (!mc.isPaused() && VehicleAudioProfiles.count() != 0) {
               Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
               clock++;
               long now = clock;
               ArrayList candidates = new ArrayList();

               for (Entity entity : level.entitiesForRendering()) {
                  VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
                  if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null) {
                     VehicleEntity vehicle = var10000;
                     if (!vehicle.isRemoved()) {
                        VehicleAudioProfiles.Profile var32 = this.profile(vehicle);
                        if (var32 != null) {
                           VehicleAudioProfiles.Profile profile = var32;
                           float reach = profile.getReach() + 16.0F;
                           double d2 = vehicle.position().distanceToSqr(camera);
                           boolean crew = player.getRootVehicle() == vehicle;
                           if (crew || d2 <= (double)reach * reach) {
                              candidates.add(TuplesKt.to(vehicle, crew ? -1.0 : d2));
                           }
                        }
                     }
                  }
               }

               List $this$sortBy$iv = candidates;
               int $i$f$sortBy = 0;
               if ($this$sortBy$iv.size() > 1) {
                  CollectionsKt.sortWith((List<Pair<?, Double>>)$this$sortBy$iv, java.util.Comparator.comparingDouble(it -> ((Number)it.getSecond()).doubleValue()));
               }

               Iterator var22 = CollectionsKt.take(candidates, 12).iterator();

               while (var22.hasNext()) {
                  VehicleEntity vehicle = (VehicleEntity)((Pair)var22.next()).component1();
                  VehicleAudioProfiles.Profile var33 = this.profile(vehicle);
                  if (var33 != null) {
                     VehicleAudioController.State var35 = null;
                     label126: {
                        VehicleAudioProfiles.Profile profile = var33;
                        VehicleAudioController.State var34 = states.get(vehicle.getUUID());
                        if (var34 != null) {
                           VehicleAudioController.State var29 = var34;
                           int $i$a$_takeIf_VehicleAudioController$tick$state$1 = 0;
                           var35 = var29.getVehicle() == vehicle && var29.getProfile() == profile ? var29 : null;
                           if (var35 != null) {
                              break label126;
                           }
                        }

                        VehicleAudioController.State var30 = new VehicleAudioController.State(vehicle, profile);
                        int $i$a$_also_VehicleAudioController$tick$state$2 = 0;
                        VehicleAudioController.State var36 = states.remove(vehicle.getUUID());
                        if (var36 != null) {
                           VehicleAudioController.State it = var36;
                           int $i$a$_let_VehicleAudioController$tick$state$2$1 = 0;
                           VehicleAudioController var37 = INSTANCE;
                           Intrinsics.checkNotNull(mc);
                           var37.release(mc, it, true);
                        }

                        states.put(vehicle.getUUID(), var30);
                        var35 = var30;
                     }

                     VehicleAudioController.State state = var35;
                     state.setSeen(now);
                     Intrinsics.checkNotNull(mc);
                     Intrinsics.checkNotNull(camera);
                     this.update(mc, state, camera, now);
                  }
               }

               Iterator iterator = states.values().iterator();

               while (iterator.hasNext()) {
                  Object var38 = iterator.next();
                  Intrinsics.checkNotNullExpressionValue(var38, "next(...)");
                  VehicleAudioController.State state = (VehicleAudioController.State)var38;
                  if (state.getSeen() != now) {
                     Intrinsics.checkNotNull(mc);
                     this.release(mc, state, false);
                     iterator.remove();
                  }
               }
            }
         } else {
            if (!states.isEmpty()) {
               this.clear();
            }
         }
      }
   }

   private final boolean engineOn(VehicleEntity vehicle) {
      return !vehicle.isWreck() && !(vehicle.getHealth() <= 0.0F) ? vehicle.getNthEntity(0) != null || vehicle.engineRunning() : false;
   }

   private final float load(VehicleEntity vehicle) {
      if (vehicle.isFixedWingFlightVehicle()) {
         return RangesKt.coerceIn((float)vehicle.getVehicleFlightInstrumentSnapshot(1.0F).getThrottle(), 0.0F, 1.0F);
      } else {
         DefaultVehicleData computed = vehicle.computed();
         if ((computed != null ? computed.getEngineType() : null) == EngineType.HELICOPTER) {
            return RangesKt.coerceIn(vehicle.helicopterEngineLoad(), 0.0F, 1.0F);
         } else {
            float speed = (float)vehicle.getDeltaMovement().horizontalDistance();
            float input = !vehicle.forwardInputDown() && !vehicle.backInputDown() ? 0.0F : 0.55F;
            return Math.max(input, RangesKt.coerceIn(speed / 0.5F, 0.0F, 1.0F));
         }
      }
   }

   private final boolean afterburner(VehicleEntity vehicle) {
      if (vehicle.isFixedWingFlightVehicle()) {
         FixedWingControlSurfaceSnapshot var10000 = vehicle.getVehicleFlightInstrumentSnapshot(1.0F).getControlSurfaces();
         if (var10000 != null ? var10000.getAfterburnerActive() : false) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final float spool(float rpm, float target, float upSeconds, float downSeconds) {
      float seconds = target > rpm ? upSeconds : downSeconds;
      if (seconds <= 0.0F) {
         return target;
      } else {
         float step = 1.0F / (seconds * 20.0F);
         return Math.abs(target - rpm) <= step * 1.0001F ? target : rpm + RangesKt.coerceIn(target - rpm, -step, step);
      }
   }

   @JvmStatic
   public static final int propagationLag(int samples, @NotNull Function1<? super Integer, Double> distances) {
      Intrinsics.checkNotNullParameter(distances, "distances");

      for (int k = 0; k < samples; k++) {
         if (((Number)distances.invoke(k)).doubleValue() <= (k + 0.5) * 17.165) {
            return k;
         }
      }

      return RangesKt.coerceAtLeast(samples - 1, 0);
   }

   @JvmStatic
   public static final boolean ignitionDue(boolean lit, boolean wasLit, long now, long quietUntil) {
      return lit && !wasLit && now >= quietUntil;
   }

   @JvmStatic
   public static final float burnerPitch(float level) {
      return 0.9F + 0.1F * RangesKt.coerceIn(level, 0.0F, 1.0F);
   }

   @JvmStatic
   public static final float smoothstepEdge$superbwarfare(float edge0, float edge1, float x) {
      if (!Float.isInfinite(x) && !Float.isNaN(x) && edge0 != edge1) {
         float t = RangesKt.coerceIn((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
         return t * t * (3.0F - 2.0F * t);
      } else {
         return x >= edge1 ? 1.0F : 0.0F;
      }
   }

   @JvmStatic
   @NotNull
   public static final VehicleAudioController.JetAspectGains jetAspectGains(float cosAspect) {
      float c = !Float.isInfinite(cosAspect) && !Float.isNaN(cosAspect) ? RangesKt.coerceIn(cosAspect, -1.0F, 1.0F) : 0.0F;
      float behind = smoothstepEdge$superbwarfare(-0.15F, -0.85F, c);
      float front = smoothstepEdge$superbwarfare(-0.35F, 0.65F, c);
      float abGain = Mth.lerp(front, 1.0F, 0.335F) * (1.0F + 0.45F * behind);
      float intakeGain = (1.0F + 0.4F * front) * (1.0F - 0.22F * behind);
      float boostGain = Mth.lerp(front, 1.0F, 0.5F) * (1.0F + 0.25F * behind);
      return new VehicleAudioController.JetAspectGains(behind, front, abGain, intakeGain, boostGain);
   }

   @JvmStatic
   public static final float jetCompressorPitch(float rpm, @NotNull float[] authoredRange) {
      Intrinsics.checkNotNullParameter(authoredRange, "authoredRange");
      float r = RangesKt.coerceIn(rpm, 0.0F, 1.0F);
      float lo = RangesKt.coerceIn(Math.min(authoredRange[0], 0.65F), 0.55F, 0.85F);
      float hi = RangesKt.coerceIn(Math.max(authoredRange[1], 1.18F), 1.05F, 1.35F);
      return Mth.lerp(r, lo, hi);
   }

   @JvmStatic
   public static final float stepBurnerLevel(float current, boolean lit) {
      float cur = !Float.isInfinite(current) && !Float.isNaN(current) ? RangesKt.coerceIn(current, 0.0F, 1.0F) : 0.0F;
      float target = lit ? 1.0F : 0.0F;
      return RangesKt.coerceIn(cur + (target - cur) * (target > cur ? 0.4F : 0.22F), 0.0F, 1.0F);
   }

   private final float smoothstep(float a, float b, float x) {
      if (b <= a) {
         return x >= b ? 1.0F : 0.0F;
      } else {
         float t = RangesKt.coerceIn((x - a) / (b - a), 0.0F, 1.0F);
         return t * t * (3 - 2 * t);
      }
   }

   private final float lerp(float t, float[] range) {
      return Mth.lerp(t, range[0], range[1]);
   }

   private final float aspectCosine(VehicleEntity vehicle, double sx, double sy, double sz, Vec3 camera) {
      double rx = camera.x - sx;
      double ry = camera.y - sy;
      double rz = camera.z - sz;
      double dist = Math.sqrt(rx * rx + ry * ry + rz * rz);
      if (!Double.isInfinite(dist) && !Double.isNaN(dist) && !(dist < 1.0E-4)) {
         Vector3d fwd = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0));
         double fl = Math.sqrt(fwd.x * fwd.x + fwd.y * fwd.y + fwd.z * fwd.z);
         return !Double.isInfinite(fl) && !Double.isNaN(fl) && !(fl < 1.0E-4)
            ? RangesKt.coerceIn((float)((rx * fwd.x + ry * fwd.y + rz * fwd.z) / (dist * fl)), -1.0F, 1.0F)
            : 0.0F;
      } else {
         return 0.0F;
      }
   }

   private final void update(Minecraft mc, VehicleAudioController.State state, Vec3 camera, long now) {
      VehicleEntity vehicle = state.getVehicle();
      VehicleAudioProfiles.Profile profile = state.getProfile();
      boolean crew = (mc.player != null ? mc.player.getRootVehicle() : null) == vehicle;
      boolean firstPersonCockpit = crew && mc.options.getCameraType().isFirstPerson();
      boolean rawOn = this.engineOn(vehicle);
      state.setOffTicks(rawOn ? 0 : state.getOffTicks() + 1);
      boolean on = rawOn || state.getRunning() && state.getOffTicks() < 30 && !vehicle.isWreck() && vehicle.getHealth() > 0.0F;
      VehicleAudioProfiles.Engine engine = profile.getEngine();
      state.setRpm(
         spool(state.getRpm(), on ? this.load(vehicle) : 0.0F, engine != null ? engine.getSpoolUp() : 0.0F, engine != null ? engine.getSpoolDown() : 0.0F)
      );
      state.record(
         vehicle.getX(),
         vehicle.getY() + vehicle.getBbHeight() * 0.4,
         vehicle.getZ(),
         state.getRpm(),
         on && profile.getAfterburner() != null && this.afterburner(vehicle)
      );
      int lag = crew ? 0 : propagationLag(state.getFilled(), _a0 -> VehicleAudioController.update$lambda$4(state, camera, _a0));
      int at = state.ago(lag);
      double sx = state.getHx()[at];
      double sy = state.getHy()[at];
      double sz = state.getHz()[at];
      state.setSx(sx);
      state.setSy(sy);
      state.setSz(sz);
      double it = sx - camera.x;
      int $i$a$_let_VehicleAudioController$update$cameraDistance$1 = 0;
      double var10000 = it * it;
      it = sy - camera.y;
      double var52 = var10000;
      $i$a$_let_VehicleAudioController$update$cameraDistance$1 = 0;
      double var54 = it * it;
      var10000 = var52 + var54;
      it = sz - camera.z;
      var52 = var10000;
      $i$a$_let_VehicleAudioController$update$cameraDistance$1 = 0;
      var54 = it * it;
      double cameraDistance = Math.sqrt(var52 + var54);
      double distance = firstPersonCockpit ? 0.0 : cameraDistance;
      float rpm = state.getHrpm()[at];
      boolean burnerNow = state.getHburner()[at];
      long heard = now - lag;
      boolean isJet = vehicle.isFixedWingFlightVehicle() && (profile.getAfterburner() != null || profile.getBoost() != null);
      VehicleAudioController.JetAspectGains jetAspect = isJet && !firstPersonCockpit ? jetAspectGains(this.aspectCosine(vehicle, sx, sy, sz, camera)) : null;
      if (engine != null) {
         int $i$a$_let_VehicleAudioController$update$1 = 0;
         float cockpitGain = engine.getInteriorVolume() > 0.0F ? RangesKt.coerceIn(engine.getInteriorVolume(), 0.42F, 0.48F) : 0.0F;
         float gain = firstPersonCockpit ? cockpitGain : (float)(SpatialAudioPlayer.gainAt(distance, engine.getRange()) * engine.getVolume());
         if (!state.getKnown()) {
            state.setKnown(true);
            state.setRunning(on);
            state.setBurnerHeard(burnerNow);
            state.setStartTick(Long.MIN_VALUE);
         } else if (on && !state.getRunning()) {
            state.setRunning(true);
            state.setStartTick(now);
            state.setReleaseAt(Long.MIN_VALUE);
            ResourceLocation var117 = engine.getStart();
            if (var117 != null) {
               ResourceLocation itx = var117;
               int $i$a$_let_VehicleAudioController$update$1$1 = 0;
               oneShot$default(INSTANCE, mc, itx, vehicle, gain, lag, 0.0F, null, crew, sx, sy, sz, 96, null);
            } else {
               Object var118 = null;
            }

            if (!firstStartLogged) {
               firstStartLogged = true;
               Mod.LOGGER.info("Vehicle audio: engine start voiced for {} ({} profiles)", INSTANCE.typeId(vehicle), VehicleAudioProfiles.count());
            }
         } else if (!on && state.getRunning()) {
            state.setRunning(false);
            ResourceLocation var115 = engine.getStop();
            if (var115 != null) {
               ResourceLocation itx = var115;
               int $i$a$_let_VehicleAudioController$update$1$2 = 0;
               oneShot$default(INSTANCE, mc, itx, vehicle, gain, lag, 0.0F, null, crew, sx, sy, sz, 96, null);
            } else {
               Object var116 = null;
            }

            state.setReleaseAt(now + lag);
            state.setStopTick(now);
         }

         if (!state.getRunning() && state.getReleaseAt() != Long.MIN_VALUE && now >= state.getReleaseAt()) {
            state.setReleaseAt(Long.MIN_VALUE);
            VehicleAudioController.Voice[] voice = new VehicleAudioController.Voice[]{
               state.getIdle(),
               state.getDrive(),
               state.getBoost(),
               state.getAfterburner(),
               state.getAfterburnerBody(),
               state.getDistant(),
               state.getRotor(),
               state.getInterior()
            };

            for (VehicleAudioController.Voice voicex : CollectionsKt.listOfNotNull(voice)) {
               voicex.release();
            }

            state.setIdle(null);
            state.setDrive(null);
            state.setBoost(null);
            state.setAfterburner(null);
            state.setAfterburnerBody(null);
            state.setDistant(null);
            state.setRotor(null);
            state.setInterior(null);
            state.setBurnerLevel(0.0F);
            state.setBurnerHeard(false);
         }

         if (state.getRunning() || state.getReleaseAt() != Long.MIN_VALUE) {
            float startTicks = engine.getStartSeconds() * 20.0F;
            float intro = state.getStartTick() != Long.MIN_VALUE && engine.getStart() != null && heard >= state.getStopTick()
               ? RangesKt.coerceIn(((float)(heard - state.getStartTick()) - 0.6F * startTicks) / RangesKt.coerceAtLeast(0.4F * startTicks, 1.0F), 0.0F, 1.0F)
               : 1.0F;
            VehicleAudioProfiles.Layer far = profile.getDistant();
            float farWeight = far != null && !crew ? INSTANCE.smoothstep(far.getNear() * 0.5F, far.getNear() * 1.5F, (float)distance) : 0.0F;
            float nearShare = 1.0F - 0.75F * farWeight;
            boolean hasDrive = engine.getDrive() != null;
            VehicleAudioProfiles.Layer var119 = profile.getAfterburner();
            if (var119 != null) {
               VehicleAudioProfiles.Layer ab = var119;
               int $i$a$_let_VehicleAudioController$update$1$3 = 0;
               state.setBurnerLevel(stepBurnerLevel(state.getBurnerLevel(), burnerNow && state.getRunning()));
               if (state.getRunning() && ignitionDue(burnerNow, state.getBurnerHeard(), now, state.getIgnitionQuietUntil())) {
                  state.setIgnitionQuietUntil(now + 25L);
                  ResourceLocation var120 = ab.getStart();
                  if (var120 != null) {
                     ResourceLocation itx = var120;
                     int $i$a$_let_VehicleAudioController$update$1$3$1 = 0;
                     float startGain = firstPersonCockpit
                        ? cockpitGain * 1.05F
                        : RangesKt.coerceAtMost(
                           (float)SpatialAudioPlayer.gainAt(distance, ab.getRange()) * (jetAspect != null ? jetAspect.getAfterburnerGain() : 1.0F) * 1.3F,
                           1.45F
                        );
                     oneShot$default(INSTANCE, mc, itx, vehicle, startGain, 0, 0.0F, null, crew, sx, sy, sz, 96, null);
                  } else {
                     Object var121 = null;
                  }
               }

               state.setBurnerHeard(burnerNow);
            } else {
               Object var122 = null;
            }

            ResourceLocation var123 = engine.getIdle();
            if (var123 != null) {
               ResourceLocation sound = var123;
               int $i$a$_let_VehicleAudioController$update$1$4 = 0;
               float idleShare = hasDrive ? Mth.lerp(rpm, 1.0F, 0.35F) : 1.0F;
               float duck = 1.0F - 0.62F * state.getBurnerLevel();
               float dryTrim = isJet && profile.getAfterburner() != null ? 0.8F : 1.0F;
               float aspectMul = jetAspect != null ? jetAspect.getIntakeGain() : 1.0F;
               float pitch = isJet ? jetCompressorPitch(rpm, engine.getIdlePitch()) : INSTANCE.lerp(rpm, engine.getIdlePitch());
               state.setIdle(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getIdle(),
                     sound,
                     gain * idleShare * INSTANCE.lerp(rpm, engine.getIdleVolume()) * nearShare * intro * duck * dryTrim * aspectMul,
                     pitch
                  )
               );
            } else {
               Object var124 = null;
            }

            ResourceLocation var125 = engine.getDrive();
            if (var125 != null) {
               ResourceLocation sound = var125;
               int $i$a$_let_VehicleAudioController$update$1$5 = 0;
               state.setDrive(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getDrive(),
                     sound,
                     gain * INSTANCE.lerp(rpm, engine.getDriveVolume()) * nearShare * intro,
                     INSTANCE.lerp(rpm, engine.getDrivePitch())
                  )
               );
            } else {
               Object var126 = null;
            }

            VehicleAudioProfiles.Layer var127 = profile.getBoost();
            if (var127 != null) {
               VehicleAudioProfiles.Layer b = var127;
               int $i$a$_let_VehicleAudioController$update$1$6 = 0;
               boolean lit = profile.getAfterburner() == null && INSTANCE.afterburner(vehicle);
               float wanted = Math.max(lit ? 1.0F : 0.0F, INSTANCE.smoothstep(b.getFrom(), 1.0F, rpm));
               state.setBoostLevel(state.getBoostLevel() + (wanted - state.getBoostLevel()) * 0.08F);
               float base = firstPersonCockpit ? cockpitGain * 0.68F : (float)SpatialAudioPlayer.gainAt(distance, b.getRange());
               float under = 1.0F - 0.25F * state.getBurnerLevel();
               float dryTrim = profile.getAfterburner() != null ? 0.68F : 1.0F;
               float aspectMul = jetAspect != null ? jetAspect.getBoostGain() : 1.0F;
               state.setBoost(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getBoost(),
                     b.getLoop(),
                     base * INSTANCE.lerp(rpm, b.getVolume()) * state.getBoostLevel() * intro * under * dryTrim * aspectMul,
                     INSTANCE.lerp(rpm, b.getPitch())
                  )
               );
            } else {
               Object var128 = null;
            }

            VehicleAudioProfiles.Layer var129 = profile.getAfterburner();
            if (var129 != null) {
               VehicleAudioProfiles.Layer ab = var129;
               int $i$a$_let_VehicleAudioController$update$1$7 = 0;
               float base = firstPersonCockpit
                  ? cockpitGain * 0.92F
                  : (float)SpatialAudioPlayer.gainAt(distance, ab.getRange()) * (jetAspect != null ? jetAspect.getAfterburnerGain() : 1.0F) * 1.3F;
               state.setAfterburner(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getAfterburner(),
                     ab.getLoop(),
                     base * INSTANCE.lerp(rpm, ab.getVolume()) * state.getBurnerLevel() * intro,
                     INSTANCE.lerp(rpm, ab.getPitch()) * burnerPitch(state.getBurnerLevel())
                  )
               );
            } else {
               Object var130 = null;
            }

            VehicleAudioProfiles.Layer var131 = profile.getAfterburnerBody();
            if (var131 != null) {
               VehicleAudioProfiles.Layer body = var131;
               int $i$a$_let_VehicleAudioController$update$1$8 = 0;
               float base = firstPersonCockpit
                  ? cockpitGain * 1.15F
                  : (float)SpatialAudioPlayer.gainAt(distance, body.getRange()) * (jetAspect != null ? jetAspect.getAfterburnerGain() : 1.0F) * 1.3F;
               state.setAfterburnerBody(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getAfterburnerBody(),
                     body.getLoop(),
                     base * INSTANCE.lerp(rpm, body.getVolume()) * state.getBurnerLevel() * intro,
                     INSTANCE.lerp(rpm, body.getPitch()) * burnerPitch(state.getBurnerLevel())
                  )
               );
            } else {
               Object var132 = null;
            }

            if (far != null) {
               int $i$a$_let_VehicleAudioController$update$1$9 = 0;
               state.setDistant(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getDistant(),
                     far.getLoop(),
                     (float)SpatialAudioPlayer.gainAt(distance, far.getRange()) * INSTANCE.lerp(rpm, far.getVolume()) * farWeight * intro,
                     INSTANCE.lerp(rpm, far.getPitch())
                  )
               );
            } else {
               Object var133 = null;
            }

            VehicleAudioProfiles.Layer var134 = profile.getRotor();
            if (var134 != null) {
               VehicleAudioProfiles.Layer r = var134;
               int $i$a$_let_VehicleAudioController$update$1$10 = 0;
               float base = firstPersonCockpit ? cockpitGain : (float)SpatialAudioPlayer.gainAt(distance, r.getRange());
               state.setRotor(
                  INSTANCE.layer(mc, state, state.getRotor(), r.getLoop(), base * INSTANCE.lerp(rpm, r.getVolume()) * intro, INSTANCE.lerp(rpm, r.getPitch()))
               );
            } else {
               Object var135 = null;
            }

            VehicleAudioProfiles.Layer var136 = profile.getInterior();
            if (var136 != null) {
               VehicleAudioProfiles.Layer i = var136;
               int $i$a$_let_VehicleAudioController$update$1$11 = 0;
               state.setInterior(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getInterior(),
                     i.getLoop(),
                     firstPersonCockpit ? INSTANCE.lerp(rpm, i.getVolume()) * intro : 0.0F,
                     INSTANCE.lerp(rpm, i.getPitch())
                  )
               );
            } else {
               Object var137 = null;
            }
         }
      } else {
         Object var138 = null;
      }

      if (profile.getAirflow() != null || profile.getFlyby() != null) {
         this.whoosh(mc, state, camera, now, at, lag, distance, crew);
      }

      VehicleAudioProfiles.Tracks var139 = profile.getTracks();
      if (var139 != null) {
         VehicleAudioProfiles.Tracks tracks = var139;
         int $i$a$_let_VehicleAudioController$update$2 = 0;
         float speed = (float)vehicle.getDeltaMovement().horizontalDistance();
         float norm = RangesKt.coerceIn(speed / tracks.getFullSpeed(), 0.0F, 1.0F);
         if (norm > 0.03F && !vehicle.isWreck()) {
            float gainx = firstPersonCockpit ? tracks.getVolume() * 0.8F : (float)(SpatialAudioPlayer.gainAt(distance, tracks.getRange()) * tracks.getVolume());
            VehicleAudioController.Voice var142 = INSTANCE.alive(state.getTracks());
            if (var142 == null) {
               VehicleAudioController.Voice var77 = INSTANCE.loop(mc, tracks.getLoop(), state);
               int $i$a$_also_VehicleAudioController$update$2$v$1 = 0;
               state.setTracks(var77);
               var142 = var77;
            }

            VehicleAudioController.Voice v = var142;
            v.target(gainx * norm, 0.85F + 0.3F * norm);
         } else {
            VehicleAudioController.Voice var140 = state.getTracks();
            if (var140 != null) {
               var140.release();
            } else {
               Object var141 = null;
            }

            state.setTracks(null);
         }
      } else {
         Object var143 = null;
      }

      VehicleAudioProfiles.Turret var144 = profile.getTurret();
      if (var144 != null) {
         VehicleAudioProfiles.Turret turret = var144;
         int $i$a$_let_VehicleAudioController$update$3 = 0;
         float rate = Math.max(
            Math.abs(Mth.wrapDegrees(vehicle.getTurretYRot() - state.getLastYaw())), Math.abs(vehicle.getTurretXRot() - state.getLastPitch())
         );
         state.setLastYaw(vehicle.getTurretYRot());
         state.setLastPitch(vehicle.getTurretXRot());
         float norm = RangesKt.coerceIn(rate * 20.0F / turret.getFullRate(), 0.0F, 1.0F);
         float gainx = firstPersonCockpit ? turret.getVolume() : (float)(SpatialAudioPlayer.gainAt(distance, turret.getRange()) * turret.getVolume());
         if (norm > 0.04F && !vehicle.isWreck()) {
            state.setTurretStill(0);
            VehicleAudioController.Voice voice = INSTANCE.alive(state.getTurret());
            if (voice == null) {
               ResourceLocation var149 = turret.getStart();
               if (var149 != null) {
                  ResourceLocation itx = var149;
                  int $i$a$_let_VehicleAudioController$update$3$1 = 0;
                  oneShot$default(INSTANCE, mc, itx, vehicle, gainx, lag, 0.0F, null, crew, sx, sy, sz, 96, null);
               } else {
                  Object var150 = null;
               }

               state.setTurret(INSTANCE.loop(mc, turret.getLoop(), state));
            }

            VehicleAudioController.Voice var151 = state.getTurret();
            if (var151 != null) {
               var151.target(gainx * (0.45F + 0.55F * norm), 0.92F + 0.16F * norm);
            } else {
               Object var152 = null;
            }
         } else if (state.getTurret() != null) {
            state.setTurretStill(state.getTurretStill() + 1);
            if (state.getTurretStill() >= 3) {
               VehicleAudioController.Voice var145 = state.getTurret();
               if (var145 != null) {
                  var145.release();
               } else {
                  Object var146 = null;
               }

               state.setTurret(null);
               ResourceLocation var147 = turret.getStop();
               if (var147 != null) {
                  ResourceLocation itx = var147;
                  int $i$a$_let_VehicleAudioController$update$3$2 = 0;
                  oneShot$default(INSTANCE, mc, itx, vehicle, gainx, lag, 0.0F, null, crew, sx, sy, sz, 96, null);
               } else {
                  Object var148 = null;
               }
            }
         }
      } else {
         Object var153 = null;
      }

      for (VehicleAudioController.Voice voicex : state.voices()) {
         voicex.place(sx, sy, sz);
      }
   }

   private final VehicleAudioController.Voice layer(
      Minecraft mc, VehicleAudioController.State state, VehicleAudioController.Voice current, ResourceLocation sound, float gain, float pitch
   ) {
      VehicleAudioController.Voice alive = this.alive(current);
      if ((alive != null || !(gain < 0.004F)) && (alive == null || !(gain < 0.002F))) {
         VehicleAudioController.Voice var10000 = alive;
         if (alive == null) {
            var10000 = this.loop(mc, sound, state);
         }

         VehicleAudioController.Voice voice = var10000;
         voice.target(gain, pitch);
         return voice;
      } else {
         if (current != null) {
            current.release();
         }

         return null;
      }
   }

   private final VehicleAudioController.Voice alive(VehicleAudioController.Voice $this$alive) {
      VehicleAudioController.Voice var10000;
      if ($this$alive != null) {
         int $i$a$_takeIf_VehicleAudioController$alive$1 = 0;
         var10000 = !$this$alive.isStopped() && !$this$alive.getReleasing() ? $this$alive : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private final void release(Minecraft mc, VehicleAudioController.State state, boolean hard) {
      for (VehicleAudioController.Voice voice : state.voices()) {
         if (hard) {
            voice.stopNow();
            mc.getSoundManager().stop((SoundInstance)voice);
         } else {
            voice.release();
         }
      }

      state.setIdle(null);
      state.setDrive(null);
      state.setBoost(null);
      state.setAfterburner(null);
      state.setAfterburnerBody(null);
      state.setAirflow(null);
      state.setDistant(null);
      state.setRotor(null);
      state.setInterior(null);
      state.setTracks(null);
      state.setTurret(null);
   }

   private final VehicleAudioController.Voice loop(Minecraft mc, ResourceLocation sound, VehicleAudioController.State state) {
      SoundEvent var10002 = SoundEvent.createVariableRangeEvent(sound);
      Intrinsics.checkNotNullExpressionValue(var10002, "createVariableRangeEvent(...)");
      VehicleAudioController.Voice var4 = new VehicleAudioController.Voice(var10002, state.getVehicle(), true, 0.0F, false, null, 32, null);
      int $i$a$_also_VehicleAudioController$loop$1 = 0;
      var4.place(state.getSx(), state.getSy(), state.getSz());
      var4.snap();
      mc.getSoundManager().play((SoundInstance)var4);
      return var4;
   }

   private final void oneShot(
      Minecraft mc,
      ResourceLocation sound,
      VehicleEntity vehicle,
      float gain,
      int lag,
      float pitch,
      VehicleAudioMix.Category mix,
      boolean rideVehicle,
      double x,
      double y,
      double z
   ) {
      if (!(gain < 0.01F)) {
         SoundEvent var10002 = SoundEvent.createVariableRangeEvent(sound);
         Intrinsics.checkNotNullExpressionValue(var10002, "createVariableRangeEvent(...)");
         VehicleAudioController.Voice voice = new VehicleAudioController.Voice(var10002, vehicle, false, RangesKt.coerceIn(gain, 0.0F, 1.45F), rideVehicle, mix);
         if (!rideVehicle) {
            voice.place(x, y, z);
            voice.snap();
         }

         voice.pitchNow(pitch);
         if (lag > 0) {
            mc.getSoundManager().playDelayed((SoundInstance)voice, lag);
         } else {
            mc.getSoundManager().play((SoundInstance)voice);
         }
      }
   }

   // $VF: synthetic method
   static void oneShot$default(
      VehicleAudioController var0,
      Minecraft var1,
      ResourceLocation var2,
      VehicleEntity var3,
      float var4,
      int var5,
      float var6,
      VehicleAudioMix.Category var7,
      boolean var8,
      double var9,
      double var11,
      double var13,
      int var15,
      Object var16
   ) {
      if ((var15 & 32) != 0) {
         var6 = 1.0F;
      }

      if ((var15 & 64) != 0) {
         var7 = null;
      }

      if ((var15 & 128) != 0) {
         var8 = true;
      }

      if ((var15 & 256) != 0) {
         var9 = var3.getX();
      }

      if ((var15 & 512) != 0) {
         var11 = var3.getY() + var3.getBbHeight() * 0.4;
      }

      if ((var15 & 1024) != 0) {
         var13 = var3.getZ();
      }

      var0.oneShot(var1, var2, var3, var4, var5, var6, var7, var8, var9, var11, var13);
   }

   private final void whoosh(Minecraft mc, VehicleAudioController.State state, Vec3 camera, long now, int at, int lag, double distance, boolean crew) {
      VehicleAudioProfiles.Profile profile = state.getProfile();
      int span = RangesKt.coerceAtMost(4, state.getFilled() - 1 - lag);
      if (span >= 1) {
         int back = state.ago(lag + span);
         double vx = (state.getHx()[at] - state.getHx()[back]) / span;
         double vy = (state.getHy()[at] - state.getHy()[back]) / span;
         double vz = (state.getHz()[at] - state.getHz()[back]) / span;
         float speed = (float)Math.sqrt(vx * vx + vy * vy + vz * vz);
         VehicleAudioProfiles.Layer var10000 = profile.getAirflow();
         if (var10000 != null) {
            VehicleAudioProfiles.Layer a = var10000;
            int $i$a$_let_VehicleAudioController$whoosh$1 = 0;
            float norm = a.getFullSpeed() > 0.0F ? INSTANCE.smoothstep(0.06F, 1.0F, speed / a.getFullSpeed()) : 0.0F;
            float var59;
            if (crew) {
               VehicleAudioProfiles.Engine var58 = profile.getEngine();
               var59 = (var58 != null ? var58.getInteriorVolume() : 0.5F) * 1.2F;
            } else {
               var59 = (float)SpatialAudioPlayer.gainAt(distance, a.getRange());
            }

            float base = var59;
            state.setAirflow(
               INSTANCE.layer(
                  mc,
                  state,
                  state.getAirflow(),
                  a.getLoop(),
                  state.getVehicle().isRemoved() ? 0.0F : base * INSTANCE.lerp(norm, a.getVolume()) * norm,
                  INSTANCE.lerp(norm, a.getPitch())
               )
            );
         }

         var10000 = profile.getFlyby();
         if (var10000 != null) {
            VehicleAudioProfiles.Layer fly = var10000;
            ResourceLocation var61 = fly.getStart();
            if (var61 != null) {
               ResourceLocation sound = var61;
               if (!crew && now >= state.getFlybyQuietUntil()) {
                  Vec3 var63 = null;
                  label63: {
                     if (mc.player != null) {
                        Entity var62 = mc.player.getRootVehicle();
                        if (var62 != null) {
                           var63 = var62.getDeltaMovement();
                           if (var63 != null) {
                              break label63;
                           }
                        }
                     }

                     var63 = Vec3.ZERO;
                  }

                  Vec3 listener = var63;
                  double rx = state.getHx()[at] - camera.x;
                  double ry = state.getHy()[at] - camera.y;
                  double rz = state.getHz()[at] - camera.z;
                  double ux = vx - listener.x;
                  double uy = vy - listener.y;
                  double uz = vz - listener.z;
                  double u2 = ux * ux + uy * uy + uz * uz;
                  double relative = Math.sqrt(u2);
                  if (!(relative < fly.getFullSpeed()) && !(u2 < 1.0E-6)) {
                     double closest = -(rx * ux + ry * uy + rz * uz) / u2;
                     if (!(closest < 0.0) && !(closest > fly.getLead() * 20.0F)) {
                        double mx = rx + ux * closest;
                        double my = ry + uy * closest;
                        double mz = rz + uz * closest;
                        double miss = Math.sqrt(mx * mx + my * my + mz * mz);
                        if (!(miss > fly.getRange())) {
                           state.setFlybyQuietUntil(now + 70L);
                           double near = RangesKt.coerceIn(1.0 - miss / fly.getRange(), 0.0, 1.0);
                           double fast = RangesKt.coerceIn(relative / (fly.getFullSpeed() * 3.0), 0.0, 1.0);
                           float gain = (float)(Math.pow(near, 0.6) * (0.55 + 0.45 * fast)) * fly.getVolume()[1];
                           oneShot$default(
                              this,
                              mc,
                              sound,
                              state.getVehicle(),
                              gain,
                              0,
                              this.lerp((float)fast, fly.getPitch()),
                              VehicleAudioMix.Category.AIRCRAFT_EFFECTS,
                              false,
                              0.0,
                              0.0,
                              0.0,
                              1920,
                              null
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static final double update$lambda$4(VehicleAudioController.State $state, Vec3 $camera, int k) {
      Intrinsics.checkNotNullParameter($state, "$state");
      Intrinsics.checkNotNullParameter($camera, "$camera");
      int i = $state.ago(k);
      double dx = $state.getHx()[i] - $camera.x;
      double dy = $state.getHy()[i] - $camera.y;
      double dz = $state.getHz()[i] - $camera.z;
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

      public static final class JetAspectGains {
      private final float behindFactor;
      private final float frontFactor;
      private final float afterburnerGain;
      private final float intakeGain;
      private final float boostGain;

      public JetAspectGains(float behindFactor, float frontFactor, float afterburnerGain, float intakeGain, float boostGain) {
         this.behindFactor = behindFactor;
         this.frontFactor = frontFactor;
         this.afterburnerGain = afterburnerGain;
         this.intakeGain = intakeGain;
         this.boostGain = boostGain;
      }

      public final float getBehindFactor() {
         return this.behindFactor;
      }

      public final float getFrontFactor() {
         return this.frontFactor;
      }

      public final float getAfterburnerGain() {
         return this.afterburnerGain;
      }

      public final float getIntakeGain() {
         return this.intakeGain;
      }

      public final float getBoostGain() {
         return this.boostGain;
      }

      public final float component1() {
         return this.behindFactor;
      }

      public final float component2() {
         return this.frontFactor;
      }

      public final float component3() {
         return this.afterburnerGain;
      }

      public final float component4() {
         return this.intakeGain;
      }

      public final float component5() {
         return this.boostGain;
      }

      @NotNull
      public final VehicleAudioController.JetAspectGains copy(float behindFactor, float frontFactor, float afterburnerGain, float intakeGain, float boostGain) {
         return new VehicleAudioController.JetAspectGains(behindFactor, frontFactor, afterburnerGain, intakeGain, boostGain);
      }

      // $VF: synthetic method
      public static VehicleAudioController.JetAspectGains copy$default(
         VehicleAudioController.JetAspectGains var0, float var1, float var2, float var3, float var4, float var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.behindFactor;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.frontFactor;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.afterburnerGain;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.intakeGain;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.boostGain;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "JetAspectGains(behindFactor="
            + this.behindFactor
            + ", frontFactor="
            + this.frontFactor
            + ", afterburnerGain="
            + this.afterburnerGain
            + ", intakeGain="
            + this.intakeGain
            + ", boostGain="
            + this.boostGain
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.behindFactor);
         result = result * 31 + Float.hashCode(this.frontFactor);
         result = result * 31 + Float.hashCode(this.afterburnerGain);
         result = result * 31 + Float.hashCode(this.intakeGain);
         return result * 31 + Float.hashCode(this.boostGain);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioController.JetAspectGains var2)) {
            return false;
         } else if (Float.compare(this.behindFactor, var2.behindFactor) != 0) {
            return false;
         } else if (Float.compare(this.frontFactor, var2.frontFactor) != 0) {
            return false;
         } else if (Float.compare(this.afterburnerGain, var2.afterburnerGain) != 0) {
            return false;
         } else {
            return Float.compare(this.intakeGain, var2.intakeGain) != 0 ? false : Float.compare(this.boostGain, var2.boostGain) == 0;
         }
      }
   }

      private static final class State {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final VehicleAudioProfiles.Profile profile;
      private boolean known;
      private boolean running;
      private long startTick;
      private long releaseAt;
      private long stopTick;
      private int offTicks;
      private double sx;
      private double sy;
      private double sz;
      private float rpm;
      private float boostLevel;
      private float burnerLevel;
      private boolean burnerHeard;
      private long ignitionQuietUntil;
      @Nullable
      private VehicleAudioController.Voice idle;
      @Nullable
      private VehicleAudioController.Voice drive;
      @Nullable
      private VehicleAudioController.Voice boost;
      @Nullable
      private VehicleAudioController.Voice afterburner;
      @Nullable
      private VehicleAudioController.Voice afterburnerBody;
      @Nullable
      private VehicleAudioController.Voice airflow;
      private long flybyQuietUntil;
      @Nullable
      private VehicleAudioController.Voice distant;
      @Nullable
      private VehicleAudioController.Voice rotor;
      @Nullable
      private VehicleAudioController.Voice interior;
      @Nullable
      private VehicleAudioController.Voice tracks;
      @Nullable
      private VehicleAudioController.Voice turret;
      private int turretStill;
      private float lastYaw;
      private float lastPitch;
      private long seen;
      @NotNull
      private final double[] hx;
      @NotNull
      private final double[] hy;
      @NotNull
      private final double[] hz;
      @NotNull
      private final float[] hrpm;
      @NotNull
      private final boolean[] hburner;
      private int head;
      private int filled;

      public State(@NotNull VehicleEntity vehicle, @NotNull VehicleAudioProfiles.Profile profile) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(profile, "profile");
         this.vehicle = vehicle;
         this.profile = profile;
         this.startTick = Long.MIN_VALUE;
         this.releaseAt = Long.MIN_VALUE;
         this.stopTick = Long.MIN_VALUE;
         this.sx = this.vehicle.getX();
         this.sy = this.vehicle.getY();
         this.sz = this.vehicle.getZ();
         this.ignitionQuietUntil = Long.MIN_VALUE;
         this.flybyQuietUntil = Long.MIN_VALUE;
         this.lastYaw = this.vehicle.getTurretYRot();
         this.lastPitch = this.vehicle.getTurretXRot();
         this.hx = new double[100];
         this.hy = new double[100];
         this.hz = new double[100];
         this.hrpm = new float[100];
         this.hburner = new boolean[100];
         this.head = -1;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final VehicleAudioProfiles.Profile getProfile() {
         return this.profile;
      }

      public final boolean getKnown() {
         return this.known;
      }

      public final void setKnown(boolean var1) {
         this.known = var1;
      }

      public final boolean getRunning() {
         return this.running;
      }

      public final void setRunning(boolean var1) {
         this.running = var1;
      }

      public final long getStartTick() {
         return this.startTick;
      }

      public final void setStartTick(long var1) {
         this.startTick = var1;
      }

      public final long getReleaseAt() {
         return this.releaseAt;
      }

      public final void setReleaseAt(long var1) {
         this.releaseAt = var1;
      }

      public final long getStopTick() {
         return this.stopTick;
      }

      public final void setStopTick(long var1) {
         this.stopTick = var1;
      }

      public final int getOffTicks() {
         return this.offTicks;
      }

      public final void setOffTicks(int var1) {
         this.offTicks = var1;
      }

      public final double getSx() {
         return this.sx;
      }

      public final void setSx(double var1) {
         this.sx = var1;
      }

      public final double getSy() {
         return this.sy;
      }

      public final void setSy(double var1) {
         this.sy = var1;
      }

      public final double getSz() {
         return this.sz;
      }

      public final void setSz(double var1) {
         this.sz = var1;
      }

      public final float getRpm() {
         return this.rpm;
      }

      public final void setRpm(float var1) {
         this.rpm = var1;
      }

      public final float getBoostLevel() {
         return this.boostLevel;
      }

      public final void setBoostLevel(float var1) {
         this.boostLevel = var1;
      }

      public final float getBurnerLevel() {
         return this.burnerLevel;
      }

      public final void setBurnerLevel(float var1) {
         this.burnerLevel = var1;
      }

      public final boolean getBurnerHeard() {
         return this.burnerHeard;
      }

      public final void setBurnerHeard(boolean var1) {
         this.burnerHeard = var1;
      }

      public final long getIgnitionQuietUntil() {
         return this.ignitionQuietUntil;
      }

      public final void setIgnitionQuietUntil(long var1) {
         this.ignitionQuietUntil = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getIdle() {
         return this.idle;
      }

      public final void setIdle(@Nullable VehicleAudioController.Voice var1) {
         this.idle = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getDrive() {
         return this.drive;
      }

      public final void setDrive(@Nullable VehicleAudioController.Voice var1) {
         this.drive = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getBoost() {
         return this.boost;
      }

      public final void setBoost(@Nullable VehicleAudioController.Voice var1) {
         this.boost = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getAfterburner() {
         return this.afterburner;
      }

      public final void setAfterburner(@Nullable VehicleAudioController.Voice var1) {
         this.afterburner = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getAfterburnerBody() {
         return this.afterburnerBody;
      }

      public final void setAfterburnerBody(@Nullable VehicleAudioController.Voice var1) {
         this.afterburnerBody = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getAirflow() {
         return this.airflow;
      }

      public final void setAirflow(@Nullable VehicleAudioController.Voice var1) {
         this.airflow = var1;
      }

      public final long getFlybyQuietUntil() {
         return this.flybyQuietUntil;
      }

      public final void setFlybyQuietUntil(long var1) {
         this.flybyQuietUntil = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getDistant() {
         return this.distant;
      }

      public final void setDistant(@Nullable VehicleAudioController.Voice var1) {
         this.distant = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getRotor() {
         return this.rotor;
      }

      public final void setRotor(@Nullable VehicleAudioController.Voice var1) {
         this.rotor = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getInterior() {
         return this.interior;
      }

      public final void setInterior(@Nullable VehicleAudioController.Voice var1) {
         this.interior = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getTracks() {
         return this.tracks;
      }

      public final void setTracks(@Nullable VehicleAudioController.Voice var1) {
         this.tracks = var1;
      }

      @Nullable
      public final VehicleAudioController.Voice getTurret() {
         return this.turret;
      }

      public final void setTurret(@Nullable VehicleAudioController.Voice var1) {
         this.turret = var1;
      }

      public final int getTurretStill() {
         return this.turretStill;
      }

      public final void setTurretStill(int var1) {
         this.turretStill = var1;
      }

      public final float getLastYaw() {
         return this.lastYaw;
      }

      public final void setLastYaw(float var1) {
         this.lastYaw = var1;
      }

      public final float getLastPitch() {
         return this.lastPitch;
      }

      public final void setLastPitch(float var1) {
         this.lastPitch = var1;
      }

      public final long getSeen() {
         return this.seen;
      }

      public final void setSeen(long var1) {
         this.seen = var1;
      }

      @NotNull
      public final double[] getHx() {
         return this.hx;
      }

      @NotNull
      public final double[] getHy() {
         return this.hy;
      }

      @NotNull
      public final double[] getHz() {
         return this.hz;
      }

      @NotNull
      public final float[] getHrpm() {
         return this.hrpm;
      }

      @NotNull
      public final boolean[] getHburner() {
         return this.hburner;
      }

      public final int getHead() {
         return this.head;
      }

      public final void setHead(int var1) {
         this.head = var1;
      }

      public final int getFilled() {
         return this.filled;
      }

      public final void setFilled(int var1) {
         this.filled = var1;
      }

      public final void record(double x, double y, double z, float value, boolean burner) {
         this.head = (this.head + 1) % 100;
         this.hx[this.head] = x;
         this.hy[this.head] = y;
         this.hz[this.head] = z;
         this.hrpm[this.head] = value;
         this.hburner[this.head] = burner;
         if (this.filled < 100) {
            int var9 = this.filled++;
         }
      }

      public final int ago(int ticks) {
         return (this.head - ticks + 100) % 100;
      }

      @NotNull
      public final List<VehicleAudioController.Voice> voices() {
         VehicleAudioController.Voice[] var1 = new VehicleAudioController.Voice[]{
            this.idle,
            this.drive,
            this.boost,
            this.afterburner,
            this.afterburnerBody,
            this.airflow,
            this.distant,
            this.rotor,
            this.interior,
            this.tracks,
            this.turret
         };
         return CollectionsKt.listOfNotNull(var1);
      }
   }

      private static final class Voice extends AbstractTickableSoundInstance implements DopplerSound, AttributedVehicleSound, VehicleAudioMix.Tagged {
      @NotNull
      private final VehicleEntity vehicle;
      private final boolean rideVehicle;
      @Nullable
      private final VehicleAudioMix.Category mix;
      private float targetVolume;
      private float targetPitch;
      private double px;
      private double py;
      private double pz;
      private boolean releasing;

      public Voice(
         @NotNull SoundEvent event,
         @NotNull VehicleEntity vehicle,
         boolean loop,
         float level,
         boolean rideVehicle,
         @Nullable VehicleAudioMix.Category mixCategory
      ) {
         super(event, SoundSource.NEUTRAL, RandomSource.create());
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         this.vehicle = vehicle;
         this.rideVehicle = rideVehicle;
         VehicleAudioMix.Category var10001 = mixCategory;
         if (mixCategory == null) {
            var10001 = VehicleAudioMix.engineOf(this.vehicle);
         }

         this.mix = var10001;
         this.targetVolume = level;
         this.targetPitch = 1.0F;
         this.px = this.vehicle.getX();
         this.py = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4;
         this.pz = this.vehicle.getZ();
         super.looping = loop;
         super.delay = 0;
         super.attenuation = Attenuation.NONE;
         super.volume = level;
         this.follow();
      }

      // $VF: synthetic method
      public Voice(
         SoundEvent var1, VehicleEntity var2, boolean var3, float var4, boolean var5, VehicleAudioMix.Category var6, int var7, DefaultConstructorMarker var8
      ) {
      this(var1, var2, var3, var4, var5, ((var7 & 32) != 0 ? (null) : var6));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @Nullable
      @Override
      public VehicleAudioMix.Category vehicleMixCategory() {
         return this.mix;
      }

      public final boolean getReleasing() {
         return this.releasing;
      }

      public final void target(float level, float pitch) {
         this.targetVolume = RangesKt.coerceIn(level, 0.0F, 1.45F);
         this.targetPitch = RangesKt.coerceIn(pitch, 0.5F, 2.0F);
      }

      public final void place(double x, double y, double z) {
         this.px = x;
         this.py = y;
         this.pz = z;
      }

      public final void pitchNow(float value) {
         super.pitch = RangesKt.coerceIn(value, 0.5F, 2.0F);
         this.targetPitch = super.pitch;
      }

      public final void snap() {
         this.follow();
      }

      public final void release() {
         this.releasing = true;
      }

      public final void stopNow() {
         this.stop();
      }

      private final void follow() {
         if (this.rideVehicle) {
            super.x = this.vehicle.getX();
            super.y = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4;
            super.z = this.vehicle.getZ();
         } else {
            super.x = this.px;
            super.y = this.py;
            super.z = this.pz;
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
               if (this.releasing) {
                  super.volume = super.volume - Math.max(super.volume / 8.0F, 0.02F);
                  if (super.volume <= 0.001F) {
                     super.volume = 0.0F;
                     this.stop();
                  }
               } else {
                  super.volume = super.volume + (this.targetVolume - super.volume) * 0.35F;
                  super.pitch = super.pitch + (this.targetPitch - super.pitch) * 0.25F;
               }
            }
         }
      }

      @Nullable
      @Override
      public Vec3 dopplerVelocity() {
         LocalPlayer player = Minecraft.getInstance().player;
         return player != null && player.getRootVehicle() == this.vehicle ? null : SpatialDoppler.entityVelocity(this.vehicle);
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
         return "vehicle_audio";
      }
   }
}
