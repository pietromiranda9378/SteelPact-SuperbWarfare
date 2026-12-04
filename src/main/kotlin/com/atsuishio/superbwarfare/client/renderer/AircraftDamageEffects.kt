package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.WeakHashMap
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector3d
import org.joml.Vector3f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftDamageEffects {
   private const val FLAME_TICKS: Long = 100L
   private final val LEAK: DustParticleOptions = DustParticleOptions(Vector3f(0.8F, 0.82F, 0.84F), 1.3F)
   private final val seen: LinkedHashMap<VehicleEntity, Long> = LinkedHashMap()
   private final val engineDied: WeakHashMap<VehicleEntity, MutableMap<Int, Long>> = WeakHashMap()
   private final var tick: Long

   public fun observe(vehicle: VehicleEntity) {
      if (vehicle.level() === Minecraft.getInstance().level && AircraftDamageSections.segmented(vehicle)) {
         if (seen.size() >= 32 && !seen.containsKey(vehicle)) {
            val var10000: LinkedHashMap = seen
            val var10001: java.util.Set = seen.keySet()
            var10000.remove(CollectionsKt.first(var10001))
         }

         seen.put(vehicle, tick)
      }
   }

   internal fun smokeBand(fraction: Double): Pair<ParticleOptions, Int>? {
      return if (fraction > 0.6)
         null
         else
         (
            if (fraction > 0.4)
               TuplesKt.to(ParticleTypes.SMOKE, 3)
               else
               (
                  if (fraction > 0.2)
                     TuplesKt.to(ParticleTypes.LARGE_SMOKE, 2)
                     else
                     (if (fraction > 0.0) TuplesKt.to(ParticleTypes.CAMPFIRE_COSY_SMOKE, 1) else TuplesKt.to(ParticleTypes.SMOKE, 6))
               )
         )
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null && !mc.isPaused()) {
            var budget: Int = tick++
            seen.entrySet().removeIf(AircraftDamageEffects::tick$lambda$1)
            budget = 48

            for (Object var10000 : seen.keySet()) {
               val vehicle: VehicleEntity = var10000 as VehicleEntity
               var10000 = AircraftDamageSections.layout(var10000 as VehicleEntity)
               if (var10000 != null) {
                  val frame: Matrix4d = Matrix4d(vehicle.getVehicleTransform(1.0F) as Matrix4dc)
                  budget = budget - this.engines(mc, vehicle, (AircraftDamageLayout)var10000, frame, budget)
                  if (budget <= 0) {
                     return
                  }

                  budget = budget - this.leaks(mc, vehicle, (AircraftDamageLayout)var10000, frame, budget)
                  if (budget <= 0) {
                     return
                  }
               }
            }
         }
      }
   }

   private fun world(frame: Matrix4d, local: Vec3): Vec3 {
      val point: Vector3d = frame.transformPosition(Vector3d(local.x, local.y, local.z))
      return Vec3(point.x, point.y, point.z)
   }

   private fun engines(mc: Minecraft, vehicle: VehicleEntity, layout: AircraftDamageLayout, frame: Matrix4d, budget: Int): Int {
      var used: Int = 0
      val `$this$getOrPut$iv`: java.util.Map = engineDied
      val index: Any = engineDied.get(vehicle)
      var var10000: Any
      if (index == null) {
         val var25: Any = HashMap()
         `$this$getOrPut$iv`.put(vehicle, var25)
         var10000 = (ClientLevel)var25
      } else {
         var10000 = (ClientLevel)index
      }

      val died: java.util.Map = var10000 as java.util.Map
      val var22: java.util.Iterator = layout.getEngines().iterator()
      var var23: Int = 0

      while (var22.hasNext()) {
         val var24: Int = var23++
         val var26: AircraftDamageEngine = var22.next() as AircraftDamageEngine
         if (used >= budget) {
            break
         }

         val fraction: Double = AircraftDamageSections.engineFraction(vehicle, var24)
         val point: Vec3 = this.world(frame, var26.getExhaust())
         if (fraction <= 0.0) {
            val `key$iv`: Any = var24
            val `value$ivx`: Any = died.get(`key$iv`)
            if (`value$ivx` == null) {
               val var29: Any = tick
               died.put(`key$iv`, var29)
               var10000 = var29
            } else {
               var10000 = `value$ivx`
            }

            if (tick - (var10000 as java.lang.Number).longValue() < 100L) {
               val period: Vector3d = frame.transformDirection(Vector3d(var26.getDirection().x, var26.getDirection().y, var26.getDirection().z))
               var10000 = mc.level
               var10000.addParticle(ParticleTypes.FLAME as ParticleOptions, point.x, point.y, point.z, period.x * 0.35, period.y * 0.35, period.z * 0.35)
               var10000 = mc.level
               var10000.addParticle(ParticleTypes.LAVA as ParticleOptions, point.x, point.y, point.z, 0.0, 0.0, 0.0)
               used += 2
            }
         } else {
            died.remove(var24)
         }

         val var33: Pair = this.smokeBand$superbwarfare(fraction)
         if (var33 != null) {
            val particle: ParticleOptions = var33.component1() as ParticleOptions
            if (tick % (var33.component2() as java.lang.Number).intValue() == 0L) {
               var10000 = mc.level
               var10000.addAlwaysVisibleParticle(particle, true, point.x, point.y, point.z, 0.0, 0.01, 0.0)
               used++
            }
         }
      }

      return used
   }

   private fun leaks(mc: Minecraft, vehicle: VehicleEntity, layout: AircraftDamageLayout, frame: Matrix4d, budget: Int): Int {
      if (tick % 2L != 0L) {
         return 0
      } else {
         var used: Int = 0

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            if (used >= budget) {
               break
            }

            val point: java.util.Iterator = (CollectionsKt.getIndices(surface.getSections()) as java.lang.Iterable).iterator()

            while (true) {
               var var10000: Any
               if (point.hasNext()) {
                  val `element$iv`: Any = point.next()
                  if (!AircraftDamageSections.gone(vehicle, AircraftDamageSections.moduleId(surface.getId(), (`element$iv` as java.lang.Number).intValue()))) {
                     continue
                  }

                  var10000 = (Integer)`element$iv`
               } else {
                  var10000 = null
               }

               var10000 = var10000
               if (var10000 != null) {
                  val brokenFrom: Int = var10000
                  if (brokenFrom != 0) {
                     val stump: AircraftTerrainBox = surface.getSections().get(brokenFrom - 1)
                     val var17: Vec3 = stump.getMinimum().add(stump.getMaximum()).scale(0.5)
                     val var19: Vec3 = this.world(
                        frame,
                        if (surface.getKind() == "RUDDER")
                           Vec3(var17.x, stump.getMaximum().y, var17.z)
                           else
                           (
                              if (surface.getKind() == "TAIL")
                                 Vec3(var17.x, var17.y, stump.getMinimum().z)
                                 else
                                 (if (var17.x >= 0.0) Vec3(stump.getMaximum().x, var17.y, var17.z) else Vec3(stump.getMinimum().x, var17.y, var17.z))
                           )
                     )
                     val var21: ClientLevel = mc.level
                     var21.addAlwaysVisibleParticle(LEAK as ParticleOptions, true, var19.x, var19.y, var19.z, 0.0, 0.0, 0.0)
                     used++
                  }
               }
               break
            }
         }

         return used
      }
   }

   @JvmStatic
   fun `tick$lambda$0`(it: Entry): Boolean {
      if (!(it.getKey() as VehicleEntity).isRemoved()) {
         val var10000: Long = tick
         val var10001: Any = it.getValue()
         if (var10000 - (var10001 as java.lang.Number).longValue() <= 20L) {
            return false
         }
      }

      return true
   }

   @JvmStatic
   fun `tick$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }
}
