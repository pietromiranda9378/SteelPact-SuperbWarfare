package com.atsuishio.superbwarfare.client.sound.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Profile
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import org.joml.Vector3d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehicleAudioController {
   private const val MAX_VEHICLES: Int = 12
   private const val LOOP_FADE_OUT_TICKS: Float = 8.0F
   private const val TURRET_SETTLE_TICKS: Int = 3
   private const val SPEED_SPAN: Int = 4
   private const val FLYBY_QUIET_TICKS: Long = 70L
   private const val HISTORY: Int = 100
   private const val CREATE_GAIN: Float = 0.004F
   private const val KEEP_GAIN: Float = 0.002F
   private const val OFF_HOLD_TICKS: Int = 30
   private const val IGNITION_QUIET_TICKS: Long = 25L
   internal const val BURNER_RISE_RATE: Float = 0.4F
   internal const val BURNER_FALL_RATE: Float = 0.22F
   private const val MAX_VOICE_LEVEL: Float = 1.45F
   private const val JET_WEP_GAIN: Float = 1.3F
   private const val JET_DRY_BOOST_TRIM: Float = 0.68F
   private const val JET_DRY_IDLE_TRIM: Float = 0.8F
   private final val states: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State> = LinkedHashMap()
   private final var firstStartLogged: Boolean
   private final var clock: Long

   private fun typeId(vehicle: VehicleEntity): ResourceLocation? {
      return ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())
   }

   private fun profile(vehicle: VehicleEntity): Profile? {
      return VehicleAudioProfiles.forType(this.typeId(vehicle))
   }

   @JvmStatic
   public fun ownsEngine(vehicle: VehicleEntity): Boolean {
      val var10000: VehicleAudioProfiles.Profile = INSTANCE.profile(vehicle)
      return (if (var10000 != null) var10000.getEngine() else null) != null
   }

   @JvmStatic
   public fun ownsTurret(vehicle: VehicleEntity): Boolean {
      val var10000: VehicleAudioProfiles.Profile = INSTANCE.profile(vehicle)
      return (if (var10000 != null) var10000.getTurret() else null) != null
   }

   @JvmStatic
   public fun voices(id: UUID): Boolean {
      return states.containsKey(id)
   }

   @JvmStatic
   public fun distantLayer(vehicle: VehicleEntity): Layer? {
      val var10000: VehicleAudioProfiles.Profile = INSTANCE.profile(vehicle)
      return if (var10000 != null) var10000.getDistant() else null
   }

   public fun clear() {
      val mc: Minecraft = Minecraft.getInstance()

      for (Object var10000 : states.values()) {
         val state: VehicleAudioController.State = var10000 as VehicleAudioController.State
         this.release(mc, state, true)
      }

      states.clear()
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         val level: ClientLevel = mc.level
         val player: LocalPlayer = mc.player
         if (mc.level != null && mc.player != null) {
            if (!mc.isPaused() && VehicleAudioProfiles.count() != 0) {
               val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
               clock++
               val now: Long = clock
               val candidates: ArrayList = ArrayList()

               for (Entity entity : level.entitiesForRendering()) {
                  val var10000: VehicleEntity = state as? VehicleEntity
                  if ((state as? VehicleEntity) != null) {
                     if (!var10000.isRemoved()) {
                        val var32: VehicleAudioProfiles.Profile = this.profile(var10000)
                        if (var32 != null) {
                           val state: Float = var32.getReach() + 16.0F
                           val d2: Double = var10000.position().distanceToSqr(camera)
                           val crew: Boolean = player.getRootVehicle() === var10000
                           if (crew || d2 <= state.toDouble() * state) {
                              candidates.add(TuplesKt.to(var10000, if (crew) -1.0 else d2))
                           }
                        }
                     }
                  }
               }

               val var21: java.util.List = candidates
               if (candidates.size() > 1) {
                  CollectionsKt.sortWith(var21, new VehicleAudioController$tick$$inlined$sortBy$1())
               }

               val var22: java.util.Iterator = CollectionsKt.take(candidates, 12).iterator()

               while (var22.hasNext()) {
                  val var26: VehicleEntity = (var22.next() as Pair).component1() as VehicleEntity
                  val var33: VehicleAudioProfiles.Profile = this.profile(var26)
                  if (var33 != null) {
                     run label126@{
                        val var34: VehicleAudioController.State = states.get(var26.getUUID())
                        if (var34 != null) {
                           var35 = if (var34.getVehicle() === var26 && var34.getProfile() === var33) var34 else null
                           if (var35 != null) {
                              return@label126
                           }
                        }

                        val var30: VehicleAudioController.State = VehicleAudioController.State(var26, var33)
                        val var36: VehicleAudioController.State = states.remove(var26.getUUID())
                        if (var36 != null) {
                           val var37: VehicleAudioController = INSTANCE
                           var37.release(mc, var36, true)
                        }

                        states.put(var26.getUUID(), var30)
                        var35 = var30
                     }

                     var35.setSeen(now)
                     this.update(mc, var35, camera, now)
                  }
               }

               val var23: java.util.Iterator = states.values().iterator()

               while (iterator.hasNext()) {
                  val var38: Any = var23.next()
                  val var25: VehicleAudioController.State = var38 as VehicleAudioController.State
                  if ((var38 as VehicleAudioController.State).getSeen() != now) {
                     this.release(mc, var25, false)
                     var23.remove()
                  }
               }
            }
         } else {
            if (!states.isEmpty()) {
               this.clear()
            }
         }
      }
   }

   private fun engineOn(vehicle: VehicleEntity): Boolean {
      if (!vehicle.isWreck() && !(vehicle.getHealth() <= 0.0F)) {
         return vehicle.getNthEntity(0) != null || vehicle.engineRunning()
      } else {
         return false
      }
   }

   private fun load(vehicle: VehicleEntity): Float {
      label25@
      if (vehicle.isFixedWingFlightVehicle()) {
         return RangesKt.coerceIn(vehicle.getVehicleFlightInstrumentSnapshot(1.0F).getThrottle().toFloat(), 0.0F, 1.0F)
      } else {
         val computed: DefaultVehicleData = vehicle.computed()
         return if ((if (computed != null) computed.getEngineType() else null) === EngineType.HELICOPTER)
            RangesKt.coerceIn(vehicle.helicopterEngineLoad(), 0.0F, 1.0F)
            else
            Math.max(
               if (!vehicle.forwardInputDown() && !vehicle.backInputDown()) 0.0F else 0.55F,
               RangesKt.coerceIn(vehicle.getDeltaMovement().horizontalDistance().toFloat() / 0.5F, 0.0F, 1.0F)
            )
      }
   }

   private fun afterburner(vehicle: VehicleEntity): Boolean {
      if (vehicle.isFixedWingFlightVehicle()) {
         val var10000: FixedWingControlSurfaceSnapshot = vehicle.getVehicleFlightInstrumentSnapshot(1.0F).getControlSurfaces()
         if (var10000 != null && var10000.getAfterburnerActive()) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   public fun spool(rpm: Float, target: Float, upSeconds: Float, downSeconds: Float): Float {
      val seconds: Float = if (target > rpm) upSeconds else downSeconds
      if ((if (target > rpm) upSeconds else downSeconds) <= 0.0F) {
         return target
      } else {
         return if (Math.abs(target - rpm) <= 1.0F / (seconds * 20.0F) * 1.0001F)
            target
            else
            rpm + RangesKt.coerceIn(target - rpm, -(1.0F / (seconds * 20.0F)), 1.0F / (seconds * 20.0F))
      }
   }

   @JvmStatic
   public fun propagationLag(samples: Int, distances: (Int) -> Double): Int {
      for (int k = 0; k < samples; k++) {
         if ((distances.invoke(k) as java.lang.Number).toDouble() <= (k + 0.5) * 17.165) {
            return k
         }
      }

      return RangesKt.coerceAtLeast(samples - 1, 0)
   }

   @JvmStatic
   public fun ignitionDue(lit: Boolean, wasLit: Boolean, now: Long, quietUntil: Long): Boolean {
      return lit && !wasLit && now >= quietUntil
   }

   @JvmStatic
   public fun burnerPitch(level: Float): Float {
      return 0.9F + 0.1F * RangesKt.coerceIn(level, 0.0F, 1.0F)
   }

   @JvmStatic
   internal fun smoothstepEdge(edge0: Float, edge1: Float, x: Float): Float {
      if (!java.lang.Float.isInfinite(x) && !java.lang.Float.isNaN(x) && edge0 != edge1) {
         val t: Float = RangesKt.coerceIn((x - edge0) / (edge1 - edge0), 0.0F, 1.0F)
         return t * t * (3.0F - 2.0F * t)
      } else {
         return if (x >= edge1) 1.0F else 0.0F
      }
   }

   @JvmStatic
   public fun jetAspectGains(cosAspect: Float): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.JetAspectGains {
      val c: Float = if (!java.lang.Float.isInfinite(cosAspect) && !java.lang.Float.isNaN(cosAspect)) RangesKt.coerceIn(cosAspect, -1.0F, 1.0F) else 0.0F
      val behind: Float = smoothstepEdge$superbwarfare(-0.15F, -0.85F, c)
      val front: Float = smoothstepEdge$superbwarfare(-0.35F, 0.65F, c)
      return VehicleAudioController.JetAspectGains(
         behind,
         front,
         Mth.lerp(front, 1.0F, 0.335F) * (1.0F + 0.45F * behind),
         (1.0F + 0.4F * front) * (1.0F - 0.22F * behind),
         Mth.lerp(front, 1.0F, 0.5F) * (1.0F + 0.25F * behind)
      )
   }

   @JvmStatic
   public fun jetCompressorPitch(rpm: Float, authoredRange: FloatArray): Float {
      return Mth.lerp(
         RangesKt.coerceIn(rpm, 0.0F, 1.0F),
         RangesKt.coerceIn(Math.min(authoredRange[0], 0.65F), 0.55F, 0.85F),
         RangesKt.coerceIn(Math.max(authoredRange[1], 1.18F), 1.05F, 1.35F)
      )
   }

   @JvmStatic
   public fun stepBurnerLevel(current: Float, lit: Boolean): Float {
      val cur: Float = if (!java.lang.Float.isInfinite(current) && !java.lang.Float.isNaN(current)) RangesKt.coerceIn(current, 0.0F, 1.0F) else 0.0F
      return RangesKt.coerceIn(cur + ((if (lit) 1.0F else 0.0F) - cur) * (if ((if (lit) 1.0F else 0.0F) > cur) 0.4F else 0.22F), 0.0F, 1.0F)
   }

   private fun smoothstep(a: Float, b: Float, x: Float): Float {
      if (b <= a) {
         return if (x >= b) 1.0F else 0.0F
      } else {
         val t: Float = RangesKt.coerceIn((x - a) / (b - a), 0.0F, 1.0F)
         return t * t * (3 - 2 * t)
      }
   }

   private fun lerp(t: Float, range: FloatArray): Float {
      return Mth.lerp(t, range[0], range[1])
   }

   private fun aspectCosine(vehicle: VehicleEntity, sx: Double, sy: Double, sz: Double, camera: Vec3): Float {
      val rx: Double = camera.x - sx
      val ry: Double = camera.y - sy
      val rz: Double = camera.z - sz
      val dist: Double = Math.sqrt(rx * rx + ry * ry + (camera.z - sz) * (camera.z - sz))
      if (!java.lang.Double.isInfinite(dist) && !java.lang.Double.isNaN(dist) && !(dist < 1.0E-4)) {
         val fwd: Vector3d = vehicle.getVehicleTransform(1.0F).transformDirection(Vector3d(0.0, 0.0, 1.0))
         val fl: Double = Math.sqrt(fwd.x * fwd.x + fwd.y * fwd.y + fwd.z * fwd.z)
         return if (!java.lang.Double.isInfinite(fl) && !java.lang.Double.isNaN(fl) && !(fl < 1.0E-4))
            RangesKt.coerceIn((float)((rx * fwd.x + ry * fwd.y + rz * fwd.z) / (dist * fl)), -1.0F, 1.0F)
            else
            0.0F
      } else {
         return 0.0F
      }
   }

   private fun update(mc: Minecraft, state: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State, camera: Vec3, now: Long) {
      val vehicle: VehicleEntity = state.getVehicle()
      val profile: VehicleAudioProfiles.Profile = state.getProfile()
      val crew: Boolean = (if (mc.player != null) mc.player.getRootVehicle() else null) === vehicle
      val firstPersonCockpit: Boolean = crew && mc.options.getCameraType().isFirstPerson()
      val rawOn: Boolean = this.engineOn(vehicle)
      state.setOffTicks(if (rawOn) 0 else state.getOffTicks() + 1)
      val on: Boolean = rawOn || state.getRunning() && state.getOffTicks() < 30 && !vehicle.isWreck() && vehicle.getHealth() > 0.0F
      val engine: VehicleAudioProfiles.Engine = profile.getEngine()
      state.setRpm(
         spool(
            state.getRpm(),
            if (on) this.load(vehicle) else 0.0F,
            if (engine != null) engine.getSpoolUp() else 0.0F,
            if (engine != null) engine.getSpoolDown() else 0.0F
         )
      )
      state.record(
         vehicle.getX(),
         vehicle.getY() + vehicle.getBbHeight().toDouble() * 0.4,
         vehicle.getZ(),
         state.getRpm(),
         on && profile.getAfterburner() != null && this.afterburner(vehicle)
      )
      val lag: Int = if (crew) 0 else propagationLag(state.getFilled(), VehicleAudioController::update$lambda$4)
      val at: Int = state.ago(lag)
      val sx: Double = state.getHx()[at]
      val sy: Double = state.getHy()[at]
      val sz: Double = state.getHz()[at]
      state.setSx(sx)
      state.setSy(sy)
      state.setSz(sz)
      val distance: Double = if (firstPersonCockpit)
         0.0
         else
         Math.sqrt((sx - camera.x) * (sx - camera.x) + (sy - camera.y) * (sy - camera.y) + (sz - camera.z) * (sz - camera.z))
      val rpm: Float = state.getHrpm()[at]
      val var60: Boolean = state.getHburner()[at]
      val heard: Long = now - lag
      val isJet: Boolean = vehicle.isFixedWingFlightVehicle() && (profile.getAfterburner() != null || profile.getBoost() != null)
      val jetAspect: VehicleAudioController.JetAspectGains = if (isJet && !firstPersonCockpit)
         jetAspectGains(this.aspectCosine(vehicle, sx, sy, sz, camera))
         else
         null
      if (engine != null) {
         val var35: Float = if (engine.getInteriorVolume() > 0.0F) RangesKt.coerceIn(engine.getInteriorVolume(), 0.42F, 0.48F) else 0.0F
         val rate: Float = if (firstPersonCockpit) var35 else (float)(SpatialAudioPlayer.gainAt(distance, engine.getRange().toDouble()) * engine.getVolume())
         if (!state.getKnown()) {
            state.setKnown(true)
            state.setRunning(on)
            state.setBurnerHeard(var60)
            state.setStartTick(java.lang.Long.MIN_VALUE)
         } else if (on && !state.getRunning()) {
            state.setRunning(true)
            state.setStartTick(now)
            state.setReleaseAt(java.lang.Long.MIN_VALUE)
            val var117: ResourceLocation = engine.getStart()
            if (var117 != null) {
               oneShot$default(INSTANCE, mc, var117, vehicle, rate, lag, 0.0F, null, crew, sx, sy, sz, 96, null)
            }

            if (!firstStartLogged) {
               firstStartLogged = true
               Mod.LOGGER.info("Vehicle audio: engine start voiced for {} ({} profiles)", INSTANCE.typeId(vehicle), VehicleAudioProfiles.count())
            }
         } else if (!on && state.getRunning()) {
            state.setRunning(false)
            val var115: ResourceLocation = engine.getStop()
            if (var115 != null) {
               oneShot$default(INSTANCE, mc, var115, vehicle, rate, lag, 0.0F, null, crew, sx, sy, sz, 96, null)
            }

            state.setReleaseAt(now + lag.toLong())
            state.setStopTick(now)
         }

         if (!state.getRunning() && state.getReleaseAt() != java.lang.Long.MIN_VALUE && now >= state.getReleaseAt()) {
            state.setReleaseAt(java.lang.Long.MIN_VALUE)

            for (VehicleAudioController.Voice voice : CollectionsKt.listOfNotNull(
               new VehicleAudioController.Voice[]{
                  state.getIdle(),
                  state.getDrive(),
                  state.getBoost(),
                  state.getAfterburner(),
                  state.getAfterburnerBody(),
                  state.getDistant(),
                  state.getRotor(),
                  state.getInterior()
               }
            )) {
               var75.release()
            }

            state.setIdle(null)
            state.setDrive(null)
            state.setBoost(null)
            state.setAfterburner(null)
            state.setAfterburnerBody(null)
            state.setDistant(null)
            state.setRotor(null)
            state.setInterior(null)
            state.setBurnerLevel(0.0F)
            state.setBurnerHeard(false)
         }

         if (state.getRunning() || state.getReleaseAt() != java.lang.Long.MIN_VALUE) {
            val var79: Float = engine.getStartSeconds() * 20.0F
            val var76: Float = if (state.getStartTick() != java.lang.Long.MIN_VALUE && engine.getStart() != null && heard >= state.getStopTick())
               RangesKt.coerceIn(((float)(heard - state.getStartTick()) - 0.6F * var79) / RangesKt.coerceAtLeast(0.4F * var79, 1.0F), 0.0F, 1.0F)
               else
               1.0F
            val var68: VehicleAudioProfiles.Layer = profile.getDistant()
            val var72: Float = if (var68 != null && !crew) INSTANCE.smoothstep(var68.getNear() * 0.5F, var68.getNear() * 1.5F, distance.toFloat()) else 0.0F
            val var41: Float = 1.0F - 0.75F * var72
            val it: Boolean = engine.getDrive() != null
            var var119: VehicleAudioProfiles.Layer = profile.getAfterburner()
            if (var119 != null) {
               state.setBurnerLevel(stepBurnerLevel(state.getBurnerLevel(), var60 && state.getRunning()))
               if (state.getRunning() && ignitionDue(var60, state.getBurnerHeard(), now, state.getIgnitionQuietUntil())) {
                  state.setIgnitionQuietUntil(now + 25L)
                  val var120: ResourceLocation = var119.getStart()
                  if (var120 != null) {
                     oneShot$default(
                        INSTANCE,
                        mc,
                        var120,
                        vehicle,
                        if (firstPersonCockpit)
                           var35 * 1.05F
                           else
                           RangesKt.coerceAtMost(
                              SpatialAudioPlayer.gainAt.toFloat()(distance, var119.getRange().toDouble())
                                 * (if (jetAspect != null) jetAspect.getAfterburnerGain() else 1.0F)
                                 * 1.3F,
                              1.45F
                           ),
                        0,
                        0.0F,
                        null,
                        crew,
                        sx,
                        sy,
                        sz,
                        96,
                        null
                     )
                  }
               }

               state.setBurnerHeard(var60)
            }

            val var123: ResourceLocation = engine.getIdle()
            if (var123 != null) {
               state.setIdle(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getIdle(),
                     var123,
                     rate
                        * (if (it) Mth.lerp(rpm, 1.0F, 0.35F) else 1.0F)
                        * INSTANCE.lerp(rpm, engine.getIdleVolume())
                        * var41
                        * var76
                        * (1.0F - 0.62F * state.getBurnerLevel())
                        * (if (isJet && profile.getAfterburner() != null) 0.8F else 1.0F)
                        * (if (jetAspect != null) jetAspect.getIntakeGain() else 1.0F),
                     if (isJet) jetCompressorPitch(rpm, engine.getIdlePitch()) else INSTANCE.lerp(rpm, engine.getIdlePitch())
                  )
               )
            }

            val var125: ResourceLocation = engine.getDrive()
            if (var125 != null) {
               state.setDrive(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getDrive(),
                     var125,
                     rate * INSTANCE.lerp(rpm, engine.getDriveVolume()) * var41 * var76,
                     INSTANCE.lerp(rpm, engine.getDrivePitch())
                  )
               )
            }

            var119 = profile.getBoost()
            if (var119 != null) {
               state.setBoostLevel(
                  state.getBoostLevel()
                     + (
                           Math.max(
                                 if (profile.getAfterburner() == null && INSTANCE.afterburner(vehicle)) 1.0F else 0.0F,
                                 INSTANCE.smoothstep(var119.getFrom(), 1.0F, rpm)
                              )
                              - state.getBoostLevel()
                        )
                        * 0.08F
               )
               state.setBoost(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getBoost(),
                     var119.getLoop(),
                     (if (firstPersonCockpit) var35 * 0.68F else SpatialAudioPlayer.gainAt.toFloat()(distance, var119.getRange().toDouble()))
                        * INSTANCE.lerp(rpm, var119.getVolume())
                        * state.getBoostLevel()
                        * var76
                        * (1.0F - 0.25F * state.getBurnerLevel())
                        * (if (profile.getAfterburner() != null) 0.68F else 1.0F)
                        * (if (jetAspect != null) jetAspect.getBoostGain() else 1.0F),
                     INSTANCE.lerp(rpm, var119.getPitch())
                  )
               )
            }

            var119 = profile.getAfterburner()
            if (var119 != null) {
               state.setAfterburner(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getAfterburner(),
                     var119.getLoop(),
                     (
                           if (firstPersonCockpit)
                              var35 * 0.92F
                              else
                              SpatialAudioPlayer.gainAt.toFloat()(distance, var119.getRange().toDouble())
                                 * (if (jetAspect != null) jetAspect.getAfterburnerGain() else 1.0F)
                                 * 1.3F
                        )
                        * INSTANCE.lerp(rpm, var119.getVolume())
                        * state.getBurnerLevel()
                        * var76,
                     INSTANCE.lerp(rpm, var119.getPitch()) * burnerPitch(state.getBurnerLevel())
                  )
               )
            }

            var119 = profile.getAfterburnerBody()
            if (var119 != null) {
               state.setAfterburnerBody(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getAfterburnerBody(),
                     var119.getLoop(),
                     (
                           if (firstPersonCockpit)
                              var35 * 1.15F
                              else
                              SpatialAudioPlayer.gainAt.toFloat()(distance, var119.getRange().toDouble())
                                 * (if (jetAspect != null) jetAspect.getAfterburnerGain() else 1.0F)
                                 * 1.3F
                        )
                        * INSTANCE.lerp(rpm, var119.getVolume())
                        * state.getBurnerLevel()
                        * var76,
                     INSTANCE.lerp(rpm, var119.getPitch()) * burnerPitch(state.getBurnerLevel())
                  )
               )
            }

            if (var68 != null) {
               state.setDistant(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getDistant(),
                     var68.getLoop(),
                     SpatialAudioPlayer.gainAt.toFloat()(distance, var68.getRange().toDouble()) * INSTANCE.lerp(rpm, var68.getVolume()) * var72 * var76,
                     INSTANCE.lerp(rpm, var68.getPitch())
                  )
               )
            }

            var119 = profile.getRotor()
            if (var119 != null) {
               state.setRotor(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getRotor(),
                     var119.getLoop(),
                     (if (firstPersonCockpit) var35 else SpatialAudioPlayer.gainAt.toFloat()(distance, var119.getRange().toDouble()))
                        * INSTANCE.lerp(rpm, var119.getVolume())
                        * var76,
                     INSTANCE.lerp(rpm, var119.getPitch())
                  )
               )
            }

            var119 = profile.getInterior()
            if (var119 != null) {
               state.setInterior(
                  INSTANCE.layer(
                     mc,
                     state,
                     state.getInterior(),
                     var119.getLoop(),
                     if (firstPersonCockpit) INSTANCE.lerp(rpm, var119.getVolume()) * var76 else 0.0F,
                     INSTANCE.lerp(rpm, var119.getPitch())
                  )
               )
            }
         }
      }

      if (profile.getAirflow() != null || profile.getFlyby() != null) {
         this.whoosh(mc, state, camera, now, at, lag, distance, crew)
      }

      val var139: VehicleAudioProfiles.Tracks = profile.getTracks()
      if (var139 != null) {
         val var69: Float = RangesKt.coerceIn(vehicle.getDeltaMovement().horizontalDistance().toFloat() / var139.getFullSpeed(), 0.0F, 1.0F)
         if (var69 > 0.03F && !vehicle.isWreck()) {
            val gainx: Float = if (firstPersonCockpit)
               var139.getVolume() * 0.8F
               else
               (float)(SpatialAudioPlayer.gainAt(distance, var139.getRange().toDouble()) * var139.getVolume())
            var var142: VehicleAudioController.Voice = INSTANCE.alive(state.getTracks())
            if (var142 == null) {
               val var77: VehicleAudioController.Voice = INSTANCE.loop(mc, var139.getLoop(), state)
               state.setTracks(var77)
               var142 = var77
            }

            var142.target(gainx * var69, 0.85F + 0.3F * var69)
         } else {
            val var140: VehicleAudioController.Voice = state.getTracks()
            if (var140 != null) {
               var140.release()
            }

            state.setTracks(null)
         }
      }

      val var144: VehicleAudioProfiles.Turret = profile.getTurret()
      if (var144 != null) {
         val var66: Float = Math.max(
            Math.abs(Mth.wrapDegrees(vehicle.getTurretYRot() - state.getLastYaw())), Math.abs(vehicle.getTurretXRot() - state.getLastPitch())
         )
         state.setLastYaw(vehicle.getTurretYRot())
         state.setLastPitch(vehicle.getTurretXRot())
         val var70: Float = RangesKt.coerceIn(var66 * 20.0F / var144.getFullRate(), 0.0F, 1.0F)
         val gainx: Float = if (firstPersonCockpit)
            var144.getVolume()
            else
            (float)(SpatialAudioPlayer.gainAt(distance, var144.getRange().toDouble()) * var144.getVolume())
         if (var70 > 0.04F && !vehicle.isWreck()) {
            state.setTurretStill(0)
            if (INSTANCE.alive(state.getTurret()) == null) {
               val var149: ResourceLocation = var144.getStart()
               if (var149 != null) {
                  oneShot$default(INSTANCE, mc, var149, vehicle, gainx, lag, 0.0F, null, crew, sx, sy, sz, 96, null)
               }

               state.setTurret(INSTANCE.loop(mc, var144.getLoop(), state))
            }

            val var151: VehicleAudioController.Voice = state.getTurret()
            if (var151 != null) {
               var151.target(gainx * (0.45F + 0.55F * var70), 0.92F + 0.16F * var70)
            }
         } else if (state.getTurret() != null) {
            state.setTurretStill(state.getTurretStill() + 1)
            if (state.getTurretStill() >= 3) {
               val var145: VehicleAudioController.Voice = state.getTurret()
               if (var145 != null) {
                  var145.release()
               }

               state.setTurret(null)
               val var147: ResourceLocation = var144.getStop()
               if (var147 != null) {
                  oneShot$default(INSTANCE, mc, var147, vehicle, gainx, lag, 0.0F, null, crew, sx, sy, sz, 96, null)
               }
            }
         }
      }

      for (VehicleAudioController.Voice voice : state.voices()) {
         voice.place(sx, sy, sz)
      }
   }

   private fun layer(
      mc: Minecraft,
      state: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State,
      current: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?,
      sound: ResourceLocation,
      gain: Float,
      pitch: Float
   ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice? {
      val alive: VehicleAudioController.Voice = this.alive(current)
      if ((alive != null || !(gain < 0.004F)) && (alive == null || !(gain < 0.002F))) {
         var var10000: VehicleAudioController.Voice = alive
         if (alive == null) {
            var10000 = this.loop(mc, sound, state)
         }

         var10000.target(gain, pitch)
         return var10000
      } else {
         if (current != null) {
            current.release()
         }

         return null
      }
   }

   private fun com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?.alive(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice? {
      return if (`$this$alive` != null) (if (!`$this$alive`.isStopped() && !`$this$alive`.getReleasing()) `$this$alive` else null) else null
   }

   private fun release(mc: Minecraft, state: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State, hard: Boolean) {
      for (VehicleAudioController.Voice voice : state.voices()) {
         if (hard) {
            voice.stopNow()
            mc.getSoundManager().stop(voice as SoundInstance)
         } else {
            voice.release()
         }
      }

      state.setIdle(null)
      state.setDrive(null)
      state.setBoost(null)
      state.setAfterburner(null)
      state.setAfterburnerBody(null)
      state.setAirflow(null)
      state.setDistant(null)
      state.setRotor(null)
      state.setInterior(null)
      state.setTracks(null)
      state.setTurret(null)
   }

   private fun loop(mc: Minecraft, sound: ResourceLocation, state: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice {
      val var10002: SoundEvent = SoundEvent.createVariableRangeEvent(sound)
      val var4: VehicleAudioController.Voice = VehicleAudioController.Voice(var10002, state.getVehicle(), true, 0.0F, false, null, 32, null)
      var4.place(state.getSx(), state.getSy(), state.getSz())
      var4.snap()
      mc.getSoundManager().play(var4 as SoundInstance)
      return var4
   }

   private fun oneShot(
      mc: Minecraft,
      sound: ResourceLocation,
      vehicle: VehicleEntity,
      gain: Float,
      lag: Int,
      pitch: Float = 1.0F,
      mix: Category? = null,
      rideVehicle: Boolean = true,
      x: Double = vehicle.getX(),
      y: Double = vehicle.getY() + vehicle.getBbHeight().toDouble() * 0.4,
      z: Double = vehicle.getZ()
   ) {
      if (!(gain < 0.01F)) {
         val var10002: SoundEvent = SoundEvent.createVariableRangeEvent(sound)
         val voice: VehicleAudioController.Voice = VehicleAudioController.Voice(
            var10002, vehicle, false, RangesKt.coerceIn(gain, 0.0F, 1.45F), rideVehicle, mix
         )
         if (!rideVehicle) {
            voice.place(x, y, z)
            voice.snap()
         }

         voice.pitchNow(pitch)
         if (lag > 0) {
            mc.getSoundManager().playDelayed(voice as SoundInstance, lag)
         } else {
            mc.getSoundManager().play(voice as SoundInstance)
         }
      }
   }

   private fun whoosh(
      mc: Minecraft,
      state: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.State,
      camera: Vec3,
      now: Long,
      at: Int,
      lag: Int,
      distance: Double,
      crew: Boolean
   ) {
      val profile: VehicleAudioProfiles.Profile = state.getProfile()
      val span: Int = RangesKt.coerceAtMost(4, state.getFilled() - 1 - lag)
      if (span >= 1) {
         val back: Int = state.ago(lag + span)
         val vx: Double = (state.getHx()[at] - state.getHx()[back]) / span
         val vy: Double = (state.getHy()[at] - state.getHy()[back]) / span
         val vz: Double = (state.getHz()[at] - state.getHz()[back]) / span
         val speed: Float = Math.sqrt(vx * vx + vy * vy + vz * vz).toFloat()
         var var10000: VehicleAudioProfiles.Layer = profile.getAirflow()
         if (var10000 != null) {
            val norm: Float = if (var10000.getFullSpeed() > 0.0F) INSTANCE.smoothstep(0.06F, 1.0F, speed / var10000.getFullSpeed()) else 0.0F
            val var59: Float
            if (crew) {
               val var58: VehicleAudioProfiles.Engine = profile.getEngine()
               var59 = (if (var58 != null) var58.getInteriorVolume() else 0.5F) * 1.2F
            } else {
               var59 = SpatialAudioPlayer.gainAt.toFloat()(distance, var10000.getRange().toDouble())
            }

            state.setAirflow(
               INSTANCE.layer(
                  mc,
                  state,
                  state.getAirflow(),
                  var10000.getLoop(),
                  if (state.getVehicle().isRemoved()) 0.0F else var59 * INSTANCE.lerp(norm, var10000.getVolume()) * norm,
                  INSTANCE.lerp(norm, var10000.getPitch())
               )
            )
         }

         var10000 = profile.getFlyby()
         if (var10000 != null) {
            val var61: ResourceLocation = var10000.getStart()
            if (var61 != null) {
               if (!crew && now >= state.getFlybyQuietUntil()) {
                  run label63@{
                     if (mc.player != null) {
                        val var62: Entity = mc.player.getRootVehicle()
                        if (var62 != null) {
                           var63 = var62.getDeltaMovement()
                           if (var63 != null) {
                              return@label63
                           }
                        }
                     }

                     var63 = Vec3.ZERO
                  }

                  val var56: Double = state.getHx()[at] - camera.x
                  val var57: Double = state.getHy()[at] - camera.y
                  val rz: Double = state.getHz()[at] - camera.z
                  val ux: Double = vx - var63.x
                  val uy: Double = vy - var63.y
                  val uz: Double = vz - var63.z
                  val u2: Double = ux * ux + uy * uy + (vz - var63.z) * (vz - var63.z)
                  val relative: Double = Math.sqrt(ux * ux + uy * uy + (vz - var63.z) * (vz - var63.z))
                  if (!(relative < var10000.getFullSpeed()) && !(u2 < 1.0E-6)) {
                     val closest: Double = -(var56 * ux + var57 * uy + rz * uz) / u2
                     if (!(-(var56 * ux + var57 * uy + rz * uz) / u2 < 0.0) && !(-(var56 * ux + var57 * uy + rz * uz) / u2 > var10000.getLead() * 20.0F)) {
                        val miss: Double = Math.sqrt(
                           (var56 + ux * closest) * (var56 + ux * closest)
                              + (var57 + uy * closest) * (var57 + uy * closest)
                              + (rz + uz * closest) * (rz + uz * closest)
                        )
                        if (!(miss > var10000.getRange())) {
                           state.setFlybyQuietUntil(now + 70L)
                           val near: Double = RangesKt.coerceIn(1.0 - miss / var10000.getRange().toDouble(), 0.0, 1.0)
                           val fast: Double = RangesKt.coerceIn(relative / (var10000.getFullSpeed().toDouble() * 3.0), 0.0, 1.0)
                           oneShot$default(
                              this,
                              mc,
                              var61,
                              state.getVehicle(),
                              (float)(Math.pow(near, 0.6) * (0.55 + 0.45 * fast)) * var10000.getVolume()[1],
                              0,
                              this.lerp(fast.toFloat(), var10000.getPitch()),
                              VehicleAudioMix.Category.AIRCRAFT_EFFECTS,
                              false,
                              0.0,
                              0.0,
                              0.0,
                              1920,
                              null
                           )
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   fun `update$lambda$4`(`$state`: VehicleAudioController.State, `$camera`: Vec3, k: Int): Double {
      val i: Int = `$state`.ago(k)
      val dx: Double = `$state`.getHx()[i] - `$camera`.x
      val dy: Double = `$state`.getHy()[i] - `$camera`.y
      val dz: Double = `$state`.getHz()[i] - `$camera`.z
      return Math.sqrt(dx * dx + dy * dy + dz * dz)
   }

   public data class JetAspectGains(behindFactor: Float, frontFactor: Float, afterburnerGain: Float, intakeGain: Float, boostGain: Float) {
      public final val behindFactor: Float
      public final val frontFactor: Float
      public final val afterburnerGain: Float
      public final val intakeGain: Float
      public final val boostGain: Float

      init {
         this.behindFactor = behindFactor
         this.frontFactor = frontFactor
         this.afterburnerGain = afterburnerGain
         this.intakeGain = intakeGain
         this.boostGain = boostGain
      }

      public operator fun component1(): Float {
         return this.behindFactor
      }

      public operator fun component2(): Float {
         return this.frontFactor
      }

      public operator fun component3(): Float {
         return this.afterburnerGain
      }

      public operator fun component4(): Float {
         return this.intakeGain
      }

      public operator fun component5(): Float {
         return this.boostGain
      }

      public fun copy(
         behindFactor: Float = this.behindFactor,
         frontFactor: Float = this.frontFactor,
         afterburnerGain: Float = this.afterburnerGain,
         intakeGain: Float = this.intakeGain,
         boostGain: Float = this.boostGain
      ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.JetAspectGains {
         return VehicleAudioController.JetAspectGains(behindFactor, frontFactor, afterburnerGain, intakeGain, boostGain)
      }

      public override fun toString(): String {
         return "JetAspectGains(behindFactor=${this.behindFactor}, frontFactor=${this.frontFactor}, afterburnerGain=${this.afterburnerGain}, intakeGain=${this.intakeGain}, boostGain=${this.boostGain})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (java.lang.Float.hashCode(this.behindFactor) * 31 + java.lang.Float.hashCode(this.frontFactor)) * 31
                              + java.lang.Float.hashCode(this.afterburnerGain)
                        )
                        * 31
                     + java.lang.Float.hashCode(this.intakeGain)
               )
               * 31
            + java.lang.Float.hashCode(this.boostGain)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioController.JetAspectGains) {
            return false
         } else {
            val var2: VehicleAudioController.JetAspectGains = other as VehicleAudioController.JetAspectGains
            if (java.lang.Float.compare(this.behindFactor, (other as VehicleAudioController.JetAspectGains).behindFactor) != 0) {
               return false
            } else if (java.lang.Float.compare(this.frontFactor, var2.frontFactor) != 0) {
               return false
            } else if (java.lang.Float.compare(this.afterburnerGain, var2.afterburnerGain) != 0) {
               return false
            } else if (java.lang.Float.compare(this.intakeGain, var2.intakeGain) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.boostGain, var2.boostGain) == 0
            }
         }
      }
   }

   private class State(vehicle: VehicleEntity, profile: Profile) {
      public final val vehicle: VehicleEntity
      public final val profile: Profile

      public final var known: Boolean
         internal set

      public final var running: Boolean
         internal set

      public final var startTick: Long
         internal set

      public final var releaseAt: Long
         internal set

      public final var stopTick: Long
         internal set

      public final var offTicks: Int
         internal set

      public final var sx: Double
         internal set

      public final var sy: Double
         internal set

      public final var sz: Double
         internal set

      public final var rpm: Float
         internal set

      public final var boostLevel: Float
         internal set

      public final var burnerLevel: Float
         internal set

      public final var burnerHeard: Boolean
         internal set

      public final var ignitionQuietUntil: Long
         internal set

      public final var idle: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var drive: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var boost: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var afterburner: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var afterburnerBody: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var airflow: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var flybyQuietUntil: Long
         internal set

      public final var distant: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var rotor: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var interior: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var tracks: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var turret: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice?
         internal set

      public final var turretStill: Int
         internal set

      public final var lastYaw: Float
         internal set

      public final var lastPitch: Float
         internal set

      public final var seen: Long
         internal set

      public final val hx: DoubleArray
      public final val hy: DoubleArray
      public final val hz: DoubleArray
      public final val hrpm: FloatArray
      public final val hburner: BooleanArray

      public final var head: Int
         internal set

      public final var filled: Int
         internal set

      init {
         this.vehicle = vehicle
         this.profile = profile
         this.startTick = java.lang.Long.MIN_VALUE
         this.releaseAt = java.lang.Long.MIN_VALUE
         this.stopTick = java.lang.Long.MIN_VALUE
         this.sx = this.vehicle.getX()
         this.sy = this.vehicle.getY()
         this.sz = this.vehicle.getZ()
         this.ignitionQuietUntil = java.lang.Long.MIN_VALUE
         this.flybyQuietUntil = java.lang.Long.MIN_VALUE
         this.lastYaw = this.vehicle.getTurretYRot()
         this.lastPitch = this.vehicle.getTurretXRot()
         this.hx = new double[100]
         this.hy = new double[100]
         this.hz = new double[100]
         this.hrpm = new float[100]
         this.hburner = new boolean[100]
         this.head = -1
      }

      public fun record(x: Double, y: Double, z: Double, value: Float, burner: Boolean) {
         this.head = (this.head + 1) % 100
         this.hx[this.head] = x
         this.hy[this.head] = y
         this.hz[this.head] = z
         this.hrpm[this.head] = value
         this.hburner[this.head] = burner
         if (this.filled < 100) {
            val var9: Int = this.filled++
         }
      }

      public fun ago(ticks: Int): Int {
         return (this.head - ticks + 100) % 100
      }

      public fun voices(): List<com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController.Voice> {
         return CollectionsKt.listOfNotNull(
            new VehicleAudioController.Voice[]{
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
            }
         )
      }
   }

   private class Voice(event: SoundEvent, vehicle: VehicleEntity, loop: Boolean, level: Float, rideVehicle: Boolean, mixCategory: Category? = null) : AbstractTickableSoundInstance(
            event, SoundSource.NEUTRAL, RandomSource.create()
         ),
      DopplerSound,
      AttributedVehicleSound,
      VehicleAudioMix.Tagged {
      public final val vehicle: VehicleEntity
      private final val rideVehicle: Boolean
      private final val mix: Category?
      private final var targetVolume: Float
      private final var targetPitch: Float
      private final var px: Double
      private final var py: Double
      private final var pz: Double

      public final var releasing: Boolean
         private set

      init {
         this.vehicle = vehicle
         this.rideVehicle = rideVehicle
         var var10001: VehicleAudioMix.Category = mixCategory
         if (mixCategory == null) {
            var10001 = VehicleAudioMix.engineOf(this.vehicle)
         }

         this.mix = var10001
         this.targetVolume = level
         this.targetPitch = 1.0F
         this.px = this.vehicle.getX()
         this.py = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4
         this.pz = this.vehicle.getZ()
         this.looping = loop
         this.delay = 0
         this.attenuation = Attenuation.NONE
         this.volume = level
         this.follow()
      }

      public override fun vehicleMixCategory(): Category? {
         return this.mix
      }

      public fun target(level: Float, pitch: Float) {
         this.targetVolume = RangesKt.coerceIn(level, 0.0F, 1.45F)
         this.targetPitch = RangesKt.coerceIn(pitch, 0.5F, 2.0F)
      }

      public fun place(x: Double, y: Double, z: Double) {
         this.px = x
         this.py = y
         this.pz = z
      }

      public fun pitchNow(value: Float) {
         this.pitch = RangesKt.coerceIn(value, 0.5F, 2.0F)
         this.targetPitch = this.pitch
      }

      public fun snap() {
         this.follow()
      }

      public fun release() {
         this.releasing = true
      }

      public fun stopNow() {
         this.stop()
      }

      private fun follow() {
         if (this.rideVehicle) {
            this.x = this.vehicle.getX()
            this.y = this.vehicle.getY() + this.vehicle.getBbHeight() * 0.4
            this.z = this.vehicle.getZ()
         } else {
            this.x = this.px
            this.y = this.py
            this.z = this.pz
         }
      }

      public open fun canStartSilent(): Boolean {
         return true
      }

      public open fun tick() {
         if (this.vehicle.isRemoved()) {
            this.stop()
         } else {
            this.follow()
            if (this.looping) {
               if (this.releasing) {
                  this.volume = this.volume - Math.max(this.volume / 8.0F, 0.02F)
                  if (this.volume <= 0.001F) {
                     this.volume = 0.0F
                     this.stop()
                  }
               } else {
                  this.volume = this.volume + (this.targetVolume - this.volume) * 0.35F
                  this.pitch = this.pitch + (this.targetPitch - this.pitch) * 0.25F
               }
            }
         }
      }

      public override fun dopplerVelocity(): Vec3? {
         val player: LocalPlayer = Minecraft.getInstance().player
         return if (player != null && player.getRootVehicle() === this.vehicle) null else SpatialDoppler.entityVelocity(this.vehicle)
      }

      public override fun eliteSourceEntity(): UUID {
         val var10000: UUID = this.vehicle.getUUID()
         return var10000
      }

      public override fun eliteChannel(): String {
         return "vehicle_audio"
      }
   }
}
