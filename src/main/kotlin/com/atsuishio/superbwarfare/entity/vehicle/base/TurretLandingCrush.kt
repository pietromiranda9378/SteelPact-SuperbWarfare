package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.init.ModEntities
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries

@EventBusSubscriber(modid = "superbwarfare")
public object TurretLandingCrush {
   private const val GRAVITY: Double = 0.04
   private const val DRAG: Double = 0.98
   private const val MAX_TICKS: Int = 200
   private final val flights: ArrayList<com.atsuishio.superbwarfare.entity.vehicle.base.TurretLandingCrush.Flight> = ArrayList()

   public fun start(vehicle: VehicleEntity, position: Vec3, velocity: Vec3, policy: ResourceLocation) {
      val var7: Level = vehicle.level()
      val var10000: ServerLevel = var7 as? ServerLevel
      if ((var7 as? ServerLevel) != null) {
         val var10002: Any = ModEntities.TURRET_WRECK.get()
         val probe: TurretWreckEntity = TurretWreckEntity(var10002 as EntityType<TurretWreckEntity>, var10000 as Level)
         probe.setVehicleName(java.lang.String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())))
         probe.setPos(position.x, position.y, position.z)
         flights.add(TurretLandingCrush.Flight(var10000, probe, position, velocity, policy))
      }
   }

   @SubscribeEvent
   public fun tick(event: ServerTickEvent) {
      if (event.phase === Phase.END && !flights.isEmpty()) {
         flights.removeIf(TurretLandingCrush::tick$lambda$1)
      }
   }

   private fun step(flight: com.atsuishio.superbwarfare.entity.vehicle.base.TurretLandingCrush.Flight): Boolean {
      val from: Vec3 = flight.getPosition()
      val to: Vec3 = from.add(flight.getVelocity())
      val hit: BlockHitResult = flight.getLevel().clip(ClipContext(from, to, Block.COLLIDER, Fluid.ANY, null))
      val landed: Boolean = hit.getType() != Type.MISS && flight.getVelocity().y < 0.0
      val probe: TurretWreckEntity = flight.getProbe()
      flight.setPosition(if (hit.getType() === Type.MISS) to else hit.getLocation())
      probe.setPos(flight.getPosition().x, flight.getPosition().y, flight.getPosition().z)
      probe.setDeltaMovement(flight.getVelocity())
      probe.setLastTickVerticalSpeed(flight.getVelocity().y)
      probe.setOnGround(landed)
      VehicleDestructionContexts.applyCrushPolicy(probe, flight.getPolicy())
      flight.setVelocity(flight.getVelocity().multiply(0.98, 0.98, 0.98).add(0.0, -0.04, 0.0))
      if (!landed) {
         flight.setTicks(flight.getTicks() + 1)
         if (flight.getTicks() < 200) {
            return true
         }
      }

      return false
   }

   @SubscribeEvent
   public fun stopping(event: ServerStoppingEvent) {
      flights.removeIf(TurretLandingCrush::stopping$lambda$3)
   }

   @JvmStatic
   fun `tick$lambda$0`(`$event`: ServerTickEvent, flight: TurretLandingCrush.Flight): Boolean {
      if (!(flight.getLevel().getServer() == `$event`.getServer())) {
         return false
      } else {
         return !INSTANCE.step(flight)
      }
   }

   @JvmStatic
   fun `tick$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `stopping$lambda$2`(`$event`: ServerStoppingEvent, it: TurretLandingCrush.Flight): Boolean {
      return it.getLevel().getServer() == `$event`.getServer()
   }

   @JvmStatic
   fun `stopping$lambda$3`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private class Flight(level: ServerLevel, probe: TurretWreckEntity, position: Vec3, velocity: Vec3, policy: ResourceLocation) {
      public final val level: ServerLevel
      public final val probe: TurretWreckEntity

      public final var position: Vec3
         internal set

      public final var velocity: Vec3
         internal set

      public final val policy: ResourceLocation

      public final var ticks: Int
         internal set

      init {
         this.level = level
         this.probe = probe
         this.position = position
         this.velocity = velocity
         this.policy = policy
      }
   }
}
