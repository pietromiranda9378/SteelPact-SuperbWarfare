package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState
import com.atsuishio.superbwarfare.client.FarEffectsClient
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles
import com.atsuishio.superbwarfare.client.particle.ChaffBurstParticle
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModParticleTypes
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Vector3d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftCountermeasureEffects {
   private final val seen: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects.Seen> = LinkedHashMap()
   private final var level: Any?
   private final var budgetTick: Long = java.lang.Long.MIN_VALUE
   private final var budget: Int
   private const val TICK_BUDGET: Int = 320

   private fun admit(cost: Int): Boolean {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 == null) {
         return false
      } else {
         if (level != var10000) {
            seen.clear()
            level = var10000
            budgetTick = java.lang.Long.MIN_VALUE
         }

         if (budgetTick != var10000.getGameTime()) {
            budgetTick = var10000.getGameTime()
            budget = 320
         }

         if (budget < cost) {
            return false
         } else {
            budget -= cost
            return true
         }
      }
   }

   public fun flareTrail(flare: FlareDecoyEntity) {
      val mc: Minecraft = Minecraft.getInstance()
      val previous: Vec3 = Vec3(flare.xo, flare.yo, flare.zo)
      val point: Vec3 = flare.position()
      if (!(previous.distanceToSqr(point) > 256.0)) {
         val distSqr: Double = point.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())
         val brightness: Float = RangesKt.coerceIn(KinematicCountermeasureState.Companion.flareBrightness(flare.tickCount).toFloat(), 0.15F, 1.0F)
         val samples: Int = if (distSqr < 25600.0) 4 else (if (distSqr < 302500.0) 2 else 1)
         if (this.admit((if (distSqr < 25600.0) 4 else (if (distSqr < 302500.0) 2 else 1)) + 1)) {
            val flameDiameter: Float = 0.85F + 0.55F * brightness

            for (int smokeSize = 0; smokeSize < samples; smokeSize++) {
               val t: Double = smokeSize.toDouble() / samples
               val var10000: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
               val var10001: Vec3 = previous.lerp(point, t)
               var10000.fire(var10001, flameDiameter, false)
            }

            val var16: Float = 1.25F + RangesKt.coerceAtMost(flare.tickCount, 40) / 40.0F * 0.9F
            val smokeDrift: Vec3 = Vec3(0.0, 0.008, 0.0)
            val var17: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
            val var18: ParticleOptions = CustomCloudOption(0.95F, 0.94F, 0.9F, 52, var16, 0.0F, false, false)
            AircraftCombatParticles.emit$default(var17, var18, point, smokeDrift, null, 8, null)
         }
      }
   }

   public fun observe(vehicle: VehicleEntity) {
      val mc: Minecraft = Minecraft.getInstance()
      if (level != mc.level) {
         seen.clear()
         level = mc.level
         budgetTick = java.lang.Long.MIN_VALUE
      }

      if (vehicle.level() === mc.level && !vehicle.isWreck()) {
         if (vehicle.isChaffEmitting()) {
            if (mc.level != null) {
               val now: Long = mc.level.getGameTime()
               val old: AircraftCountermeasureEffects.Seen = seen.get(vehicle.getUUID())
               if (old != null) {
                  old.setVehicle(vehicle)
                  old.setObserved(now)
               } else {
                  if (seen.size() >= 48) {
                     val var10000: LinkedHashMap = seen
                     val var10001: java.util.Set = seen.keySet()
                     var10000.remove(CollectionsKt.first(var10001))
                  }

                  seen.put(vehicle.getUUID(), AircraftCountermeasureEffects.Seen(vehicle, now, 0, 0L, 12, null))
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level == null) {
            seen.clear()
            level = null
         } else if (!mc.isPaused()) {
            val var10000: ClientLevel = mc.level
            val now: Long = var10000.getGameTime()
            if (level != mc.level) {
               seen.clear()
               level = mc.level
               budgetTick = java.lang.Long.MIN_VALUE
            }

            seen.entrySet().removeIf(AircraftCountermeasureEffects::tick$lambda$2)

            for (Object var11 : seen.values()) {
               val value: AircraftCountermeasureEffects.Seen = var11 as AircraftCountermeasureEffects.Seen
               val vehicle: VehicleEntity = (var11 as AircraftCountermeasureEffects.Seen).getVehicle()
               val seq: Int = vehicle.getChaffBurstSeq()
               if (value.getLastChaffSeq() != seq || vehicle.getCountermeasureCartridges() == null && now >= value.getNextSustainedBurst()) {
                  value.setLastChaffSeq(seq)
                  value.setNextSustainedBurst(now + 8L)
                  this.spawnChaffBurst(mc, vehicle, RangesKt.coerceIn.toFloat()(vehicle.getChaffLevel(), 0, 12) / 12.0F)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun onFarCountermeasures(vehicle: VehicleEntity, previous: String?, current: String) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null && !mc.isPaused()) {
         val cur: java.util.List = StringsKt.split$default(current, new char[]{','}, false, 0, 6, null)
         if (cur.size() >= 5) {
            val var14: java.util.List = if (previous != null) StringsKt.split$default(previous, new char[]{','}, false, 0, 6, null) else null
            val var15: Int = StringsKt.toIntOrNull(cur.get(0) as java.lang.String)
            if (var15 != null) {
               val var12: Int = var15
               val var16: Int = StringsKt.toIntOrNull(cur.get(1) as java.lang.String)
               if (var16 != null) {
                  var curChaffSeq: Int
                  var chaffStrength: Float
                  run label54@{
                     curChaffSeq = var16
                     val var17: Int = StringsKt.toIntOrNull(cur.get(4) as java.lang.String)
                     chaffStrength = RangesKt.coerceIn((var17 ?: 4).toInt(), 1, 12) / 12.0F
                     if (var14 != null) {
                        val var18: java.lang.String = CollectionsKt.getOrNull(var14, 0) as java.lang.String
                        if (var18 != null) {
                           var19 = StringsKt.toIntOrNull(var18)
                           return@label54
                        }
                     }

                     var19 = null
                  }

                  run label49@{
                     if (var14 != null) {
                        val var20: java.lang.String = CollectionsKt.getOrNull(var14, 1) as java.lang.String
                        if (var20 != null) {
                           var21 = StringsKt.toIntOrNull(var20)
                           return@label49
                        }
                     }

                     var21 = null
                  }

                  if (var19 != null && var12 != var19) {
                     INSTANCE.spawnFarFlareBurst(vehicle)
                  }

                  if (var21 != null && curChaffSeq != var21) {
                     val var22: AircraftCountermeasureEffects = INSTANCE
                     var22.spawnChaffBurst(mc, vehicle, chaffStrength)
                  }
               }
            }
         }
      }
   }

   private fun spawnFarFlareBurst(vehicle: VehicleEntity) {
      val var10000: AircraftCountermeasureDefinition = AircraftCountermeasures.Companion.definition(vehicle)
      if (var10000 != null) {
         val transform: Matrix4d = vehicle.getVehicleTransform(1.0F)
         val var4: java.util.Iterator = CollectionsKt.listOf(new Vec3[]{var10000.getFlareLeftPos(), var10000.getFlareRightPos()}).iterator()
         var var12: Int = 0

         while (var4.hasNext()) {
            val index: Int = var12++
            val local: Vec3 = var4.next() as Vec3
            if (!this.admit(4)) {
               break
            }

            val point: Vector3d = transform.transformPosition(Vector3d(local.x, local.y, local.z))
            val localDir: Vec3 = AircraftCountermeasures.Companion.ejectionLocalDirection(local, index)
            val worldDir: Vector3d = transform.transformDirection(Vector3d(localDir.x, localDir.y, localDir.z)).normalize()
            val drift: Vec3 = vehicle.getDeltaMovement().scale(0.35).add(worldDir.x * 0.45, worldDir.y * 0.45 - 0.05, worldDir.z * 0.45)
            val var13: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
            var var10001: ParticleOptions = CustomCloudOption(1.0F, 0.9F, 0.55F, 22, 3.2F, 0.0F, true, true)
            var var10002: Vec3 = Vec3(point.x, point.y, point.z)
            AircraftCombatParticles.emit$default(var13, var10001, var10002, drift, null, 8, null)
            val var14: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
            var10001 = CustomCloudOption(0.95F, 0.94F, 0.9F, 44, 2.4F, 0.0F, false, false)
            var10002 = Vec3(point.x - worldDir.x * 0.4, point.y - worldDir.y * 0.4, point.z - worldDir.z * 0.4)
            val var10003: Vec3 = drift.scale(0.4)
            AircraftCombatParticles.emit$default(var14, var10001, var10002, var10003, null, 8, null)
         }
      }
   }

   private fun spawnChaffBurst(mc: Minecraft, vehicle: VehicleEntity, strength: Float) {
      val var10000: AircraftCountermeasureDefinition = AircraftCountermeasures.Companion.definition(vehicle)
      if (var10000 != null) {
         val transform: Matrix4d = vehicle.getVehicleTransform(1.0F)
         val var6: java.util.Iterator = CollectionsKt.listOf(new Vec3[]{var10000.getFlareLeftPos(), var10000.getFlareRightPos()}).iterator()
         var var24: Int = 0

         while (var6.hasNext()) {
            val index: Int = var24++
            val local: Vec3 = var6.next() as Vec3
            if (!this.admit(4)) {
               break
            }

            val point: Vector3d = transform.transformPosition(Vector3d(local.x, local.y, local.z))
            val localDir: Vec3 = AircraftCountermeasures.Companion.ejectionLocalDirection(local, index)
            val worldDir: Vector3d = transform.transformDirection(Vector3d(localDir.x, localDir.y, localDir.z)).normalize()
            val drift: Vec3 = vehicle.getDeltaMovement().scale(0.22).add(Vec3(worldDir.x, worldDir.y, worldDir.z).scale(0.38))
            val var16: Particle = mc.particleEngine
               .createParticle(ModParticleTypes.CHAFF_BURST.get() as ParticleOptions, point.x, point.y, point.z, drift.x, drift.y, drift.z)
            val foil: ChaffBurstParticle = var16 as? ChaffBurstParticle
            if ((var16 as? ChaffBurstParticle) != null) {
               foil.setStrength(strength)
               FarEffectsClient.retainParticle$default(FarEffectsClient.INSTANCE, foil as Particle, false, 2, null)
            }

            val var25: Byte = 3

            for (int var17 = 0; var17 < var25; var17++) {
               val puffPos: Vec3 = Vec3(
                  point.x + worldDir.x * (0.65 + var17 * 0.55), point.y + worldDir.y * (0.65 + var17 * 0.55), point.z + worldDir.z * (0.65 + var17 * 0.55)
               )
               val puffMotion: Vec3 = drift.scale(0.55 + var17.toDouble() * 0.15)
               val var26: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
               val var10001: ParticleOptions = CustomCloudOption(0.78F, 0.8F, 0.84F, 34 + var17 * 6, 2.1F + strength * 2.2F, 0.0F, false, false)
               AircraftCombatParticles.emit$default(var26, var10001, puffPos, puffMotion, null, 8, null)
            }
         }
      }
   }

   @JvmStatic
   fun `tick$lambda$1`(`$now`: Long, var2: Entry): Boolean {
      val var10000: Any = var2.getValue()
      return (var10000 as AircraftCountermeasureEffects.Seen).getVehicle().isRemoved()
         || (var10000 as AircraftCountermeasureEffects.Seen).getVehicle().isWreck()
         || !(var10000 as AircraftCountermeasureEffects.Seen).getVehicle().isChaffEmitting()
         || `$now` - (var10000 as AircraftCountermeasureEffects.Seen).getObserved() > 4L
   }

   @JvmStatic
   fun `tick$lambda$2`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private data class Seen(vehicle: VehicleEntity, observed: Long, lastChaffSeq: Int = -1, nextSustainedBurst: Long = 0L) {
      public final var vehicle: VehicleEntity
         internal set

      public final var observed: Long
         internal set

      public final var lastChaffSeq: Int
         internal set

      public final var nextSustainedBurst: Long
         internal set

      init {
         this.vehicle = vehicle
         this.observed = observed
         this.lastChaffSeq = lastChaffSeq
         this.nextSustainedBurst = nextSustainedBurst
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): Long {
         return this.observed
      }

      public operator fun component3(): Int {
         return this.lastChaffSeq
      }

      public operator fun component4(): Long {
         return this.nextSustainedBurst
      }

      public fun copy(
         vehicle: VehicleEntity = this.vehicle,
         observed: Long = this.observed,
         lastChaffSeq: Int = this.lastChaffSeq,
         nextSustainedBurst: Long = this.nextSustainedBurst
      ): com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects.Seen {
         return AircraftCountermeasureEffects.Seen(vehicle, observed, lastChaffSeq, nextSustainedBurst)
      }

      public override fun toString(): String {
         return "Seen(vehicle=${this.vehicle}, observed=${this.observed}, lastChaffSeq=${this.lastChaffSeq}, nextSustainedBurst=${this.nextSustainedBurst})"
      }

      public override fun hashCode(): Int {
         return ((this.vehicle.hashCode() * 31 + java.lang.Long.hashCode(this.observed)) * 31 + Integer.hashCode(this.lastChaffSeq)) * 31
            + java.lang.Long.hashCode(this.nextSustainedBurst)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftCountermeasureEffects.Seen) {
            return false
         } else {
            val var2: AircraftCountermeasureEffects.Seen = other as AircraftCountermeasureEffects.Seen
            if (!(this.vehicle == (other as AircraftCountermeasureEffects.Seen).vehicle)) {
               return false
            } else if (this.observed != var2.observed) {
               return false
            } else if (this.lastChaffSeq != var2.lastChaffSeq) {
               return false
            } else {
               return this.nextSustainedBurst == var2.nextSustainedBurst
            }
         }
      }
   }
}
