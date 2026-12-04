package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.LinkedHashMap
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftSurfaceSmoke {
   private final val seen: LinkedHashMap<VehicleEntity, Long> = LinkedHashMap()
   private final var level: Any?
   private final var tick: Long
   private final var nextObserveDiagnostic: Long
   private final var nextEmitDiagnostic: Long

   private fun damaged(vehicle: VehicleEntity, id: ResourceLocation): Boolean {
      if (!FarVehicleCopies.isCopy(vehicle)) {
         return AircraftSurfaceModules.damaged(vehicle, id)
      } else {
         val index: FarVehiclePresentation = FarVehicleCopies.frame(vehicle)
         if (index != null) {
            val var5: FarVehicleSnapshot = index.getSnapshot()
            if (var5 != null) {
               val var6: java.util.Map = var5.getVisualData()
               if (var6 != null) {
                  val var7: java.lang.String = var6.get("sbw_surface_damage") as java.lang.String
                  if (var7 != null) {
                     val var8: Int = StringsKt.toIntOrNull(var7)
                     if (var8 != null) {
                        val bits: Int = var8
                        val var9: Int = AircraftSurfaceModules.ids.indexOf(id)
                        return var9 >= 0 && (bits and 1 shl var9) != 0
                     }
                  }
               }
            }
         }

         return false
      }
   }

   public fun observe(vehicle: VehicleEntity) {
      AircraftDamageEffects.INSTANCE.observe(vehicle)
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val gameTime: Long = var10000.getGameTime()
         if (vehicle.getVehicleType() === VehicleType.AIRPLANE && EliteDiagnostics.isClientEnabled() && gameTime >= nextObserveDiagnostic) {
            nextObserveDiagnostic = gameTime + 20
            EliteDiagnostics.recordClient(
               gameTime,
               "aircraft_surface_smoke",
               "OBSERVED",
               "vehicle",
               vehicle.getUUID(),
               "same_level",
               vehicle.level() === Minecraft.getInstance().level,
               "fixed_wing",
               vehicle.isFixedWingFlightVehicle(),
               "copy",
               FarVehicleCopies.isCopy(vehicle),
               "left",
               this.damaged(vehicle, AircraftSurfaceModules.WING_LEFT),
               "right",
               this.damaged(vehicle, AircraftSurfaceModules.WING_RIGHT),
               "module_count",
               vehicle.computed().getAircraftSurfaceModules().size(),
               "module_snapshot",
               vehicle.getEntityData().get(VehicleEntity.MODULE_STATE_SNAPSHOT),
               "client_clock",
               tick
            )
         }

         if (vehicle.level() === Minecraft.getInstance().level && vehicle.isFixedWingFlightVehicle()) {
            if (this.damaged(vehicle, AircraftSurfaceModules.WING_LEFT) || this.damaged(vehicle, AircraftSurfaceModules.WING_RIGHT)) {
               if (seen.size() >= 64 && !seen.containsKey(vehicle)) {
                  val var5: LinkedHashMap = seen
                  val var10001: java.util.Set = seen.keySet()
                  var5.remove(CollectionsKt.first(var10001))
               }

               seen.put(vehicle, tick)
            }
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (level != mc.level) {
            seen.clear()
            level = mc.level
            tick = 0L
            nextObserveDiagnostic = 0L
            nextEmitDiagnostic = 0L
         }

         if (mc.level != null && !mc.isPaused()) {
            var remaining: Int = tick++
            if (tick % 20L == 0L && EliteDiagnostics.isClientEnabled()) {
               val var10000: ClientLevel = mc.level
               EliteDiagnostics.recordClient(var10000.getGameTime(), "aircraft_surface_smoke", "TICK", "seen", seen.size(), "client_clock", tick)
            }

            seen.entrySet().removeIf(AircraftSurfaceSmoke::tick$lambda$1)
            if (tick % 4L == 0L) {
               remaining = 32

               for (ClientLevel var17 : seen.keySet()) {
                  val vehicle: VehicleEntity = var17 as VehicleEntity

                  for (ResourceLocation id : CollectionsKt.listOf(new ResourceLocation[]{AircraftSurfaceModules.WING_LEFT, AircraftSurfaceModules.WING_RIGHT})) {
                     if (remaining <= 0) {
                        return
                     }

                     if (this.damaged(vehicle, var15)) {
                        val point: Vec3 = AircraftSurfaceModules.INSTANCE.smokeEmissionPosition(vehicle, var15, 1.0F)
                        val particle: Particle = if (point != null)
                           mc.particleEngine.createParticle(ParticleTypes.LARGE_SMOKE as ParticleOptions, point.x, point.y, point.z, 0.0, 0.035, 0.0)
                           else
                           null
                        if (EliteDiagnostics.isClientEnabled()) {
                           var17 = mc.level
                           if (var17.getGameTime() >= nextEmitDiagnostic) {
                              var17 = mc.level
                              nextEmitDiagnostic = var17.getGameTime() + 20
                              var17 = mc.level
                              EliteDiagnostics.recordClient(
                                 var17.getGameTime(),
                                 "aircraft_surface_smoke",
                                 "EMIT",
                                 "vehicle",
                                 vehicle.getUUID(),
                                 "surface",
                                 var15,
                                 "point",
                                 point,
                                 "created",
                                 particle != null
                              )
                           }
                        }

                        if (point != null) {
                           remaining--
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   fun `tick$lambda$0`(it: Entry): Boolean {
      if (!(it.getKey() as VehicleEntity).isRemoved() && !(it.getKey() as VehicleEntity).isWreck()) {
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
