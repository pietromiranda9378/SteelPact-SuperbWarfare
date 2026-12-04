package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualContinuationMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileVisualLaunchMessage
import java.util.UUID
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function4
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object ClientProjectileVisuals {
   private final var renderer: ProjectileVisualRenderer?
   private final var world: ClientLevel?
   private final val flights: ProjectileVisualFlights = ProjectileVisualFlights()
   private final var warnedAt: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun setRenderer(value: ProjectileVisualRenderer) {
      INSTANCE.reset()
      renderer = value
   }

   private fun reset() {
      flights.clear()
      if (renderer != null) {
         renderer.clear()
      }

      world = null
      warnedAt = java.lang.Long.MIN_VALUE
   }

   private fun attach(): ClientLevel? {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 == null) {
         return null
      } else {
         if (world != var10000) {
            this.reset()
            world = var10000
         }

         return var10000
      }
   }

   internal fun transfer(message: ProjectileVisualContinuationMessage) {
      val var10000: ClientLevel = this.attach()
      if (var10000 != null) {
         val var9: Entity = var10000.getEntity(message.getNativeId())
         if (var9 != null) {
            if (var9.getUUID() == message.getId()
               && !var9.isRemoved()
               && !ClientProjectileTerrainImpacts.INSTANCE.hasTerminal$superbwarfare(var9)
               && ((var9 as? SmoothedBallisticProjectile) == null || !(var9 as? SmoothedBallisticProjectile).clientImpactConfirmed())) {
               val bullet: ProjectileEntity = var9 as? ProjectileEntity
               val shell: SmallCannonShellEntity = var9 as? SmallCannonShellEntity
               if (bullet != null || (var9 as? SmallCannonShellEntity) != null) {
                  val profile: ResolvedProjectileProfile = ProjectileProfiles.resolve(var9)
                  val rgb: FloatArray = if (bullet != null) bullet.tracerRgb() else null
                  val style: ProjectileVisualStyle = ProjectileVisualStyle(
                     shell != null,
                     if (rgb != null) rgb[0] else 1.0F,
                     if (rgb != null) rgb[1] else 0.87058824F,
                     if (rgb != null) rgb[2] else 0.15294118F,
                     if (profile != null) profile.getRenderScale() else 1.0F,
                     ProjectileTrailProviders.suppressesNativeLaunchFx(var9)
                  )
                  val var10001: UUID = var9.getUUID()
                  val var10004: Long = ProjectileProfiles.shotSequence(var9)
                  val var10005: Int = AircraftRoundConsolidation.weight(var9)
                  val var10006: Int = var9.tickCount
                  val var10007: Vec3 = Vec3(var9.xo, var9.yo, var9.zo)
                  val var10008: Vec3 = var9.position()
                  val var10009: Vec3 = var9.getDeltaMovement()
                  val var10011: Float
                  if (bullet != null) {
                     var10011 = bullet.gravityPerTick()
                  } else {
                     var10011 = shell.getGravityValue()
                  }

                  this.begin(
                     var10001,
                     var9,
                     profile,
                     var10004,
                     var10005,
                     var10006,
                     var10007,
                     var10008,
                     var10009,
                     style,
                     var10011.toDouble(),
                     if (message.getFlight() == 1) 12000 else RangesKt.coerceAtLeast((message.getFlight() ushr 1) - var9.tickCount, 1),
                     message.getFlight() != 1 && (message.getFlight() and 1) != 0,
                     bullet == null || bullet.clipsClientVisualTerrain()
                  )
               }
            }
         }
      }
   }

   internal fun launch(message: ProjectileVisualLaunchMessage) {
      if (this.attach() != null) {
         val var10000: ResolvedProjectileProfile
         if (message.getProfileHandle() == 0) {
            var10000 = null
         } else {
            var10000 = ProjectileProfileTable.received(message.getProfileHandle())
            if (var10000 == null) {
               throw IllegalArgumentException(("Missing projectile visual profile handle ${message.getProfileHandle()} for ${message.getId()}").toString())
            }
         }

         this.begin(
            message.getId(),
            null,
            var10000,
            message.getShotSequence(),
            1,
            0,
            message.getPosition(),
            message.getPosition(),
            message.getVelocity(),
            ProjectileVisualStyle(
               message.getFast(),
               message.getRed(),
               message.getGreen(),
               message.getBlue(),
               if (var10000 != null) var10000.getRenderScale() else 1.0F,
               var10000 != null && var10000.getTrailMode() != ProjectileTrailMode.DEFAULT
            ),
            message.getGravity().toDouble(),
            message.getFlight() ushr 1,
            (message.getFlight() and 1) != 0,
            message.getClipsTerrain()
         )
      }
   }

   private fun begin(
      id: UUID,
      native: Entity?,
      profile: ResolvedProjectileProfile?,
      sequence: Long,
      weight: Int,
      age: Int,
      previous: Vec3,
      position: Vec3,
      velocity: Vec3,
      style: ProjectileVisualStyle,
      gravity: Double,
      lifetime: Int,
      mayExtend: Boolean,
      terrain: Boolean
   ) {
      if (!flights.contains(id)) {
         if (renderer != null) {
            val output: ProjectileVisualRenderer = renderer
            val saturated: Boolean = !flights.room(var2 != null)
            val var10000: ProjectileVisualSeed
            if (saturated && var2 == null) {
               var10000 = null
            } else {
               var10000 = output.begin(id, var2, profile, sequence, weight, age, previous, position, velocity, style)
               if (var10000 == null) {
                  return
               }
            }

            if (saturated
               && (var10000 == null || output !is ProjectileVisualBudget || !flights.reserveTransfer((Function1<UUID, java.lang.Boolean>(output) {
                  {
                     super(1, receiver, ProjectileVisualBudget::class.java, "canYield", "canYield(Ljava/util/UUID;)Z", 0)
                  }

                  public final java.lang.Boolean invoke(UUID p0) {
                     return (this.receiver as ProjectileVisualBudget).canYield(p0)
                  }
               }) as (UUID?) -> java.lang.Boolean, (Function1<UUID, Unit>(this) {
                  {
                     super(1, receiver, ClientProjectileVisuals::class.java, "end", "end(Ljava/util/UUID;)V", 0)
                  }

                  public final void invoke(UUID p0) {
                     ClientProjectileVisuals.access$end(this.receiver as ClientProjectileVisuals, p0)
                  }
               }) as (UUID?) -> Unit))) {
               if (var10000 != null) {
                  output.end(id)
               }

               val var24: ClientLevel = world
               val var22: Long = var24.getGameTime()
               if (warnedAt == java.lang.Long.MIN_VALUE || var22 - warnedAt >= 200L) {
                  Mod.LOGGER.warn("Projectile visual capacity reached at tick {} for {}", var22, id)
                  warnedAt = var22
               }
            } else {
               val var23: ProjectileVisualFlights = flights
               val var10001: ProjectileVisualFlights.Flight = new ProjectileVisualFlights.Flight
               if (var10000 == null) {
                  throw IllegalStateException("Required value was null.".toString())
               } else {
                  var10001./* $VF: Unable to resugar constructor */<init>(id, var10000, style.getFast(), gravity, lifetime, terrain, var2 != null, mayExtend)
                  var23.add(var10001)
               }
            }
         }
      }
   }

   private fun end(id: UUID) {
      ClientProjectileTerrainImpacts.INSTANCE.visualEnded$superbwarfare(id)
      if (renderer != null) {
         renderer.end(id)
      }
   }

   internal fun terrainContact(id: UUID, point: Vec3): Boolean {
      return flights.contact(id, point)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && !Minecraft.getInstance().isPaused()) {
         if (world != null) {
            val level: ClientLevel = world
            if (world != Minecraft.getInstance().level) {
               this.reset()
            } else if (renderer != null) {
               val output: ProjectileVisualRenderer = renderer
               flights.tick(
                  level.getMinBuildHeight(),
                  ClientProjectileVisuals::tick$lambda$1,
                  ClientProjectileVisuals::tick$lambda$2,
                  (
                     Function4<UUID, Vec3, Vec3, Vec3, Unit>(output) {
                        {
                           super(
                              4,
                              receiver,
                              ProjectileVisualRenderer::class.java,
                              "advance",
                              "advance(Ljava/util/UUID;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V",
                              0
                           )
                        }

                        public final void invoke(UUID p0, Vec3 p1, Vec3 p2, Vec3 p3) {
                           (this.receiver as ProjectileVisualRenderer).advance(p0, p1, p2, p3)
                        }
                     }
                  ) as (UUID?, Vec3?, Vec3?, Vec3?) -> Unit,
                  (Function1<UUID, Unit>(this) {
                     {
                        super(1, receiver, ClientProjectileVisuals::class.java, "end", "end(Ljava/util/UUID;)V", 0)
                     }

                     public final void invoke(UUID p0) {
                        ClientProjectileVisuals.access$end(this.receiver as ClientProjectileVisuals, p0)
                     }
                  }) as (UUID?) -> Unit
               )
            }
         }
      }
   }

   @SubscribeEvent
   public fun unloaded(event: Unload) {
      if (event.getLevel() === world) {
         this.reset()
      }
   }

   @SubscribeEvent
   public fun logout(event: LoggingOut) {
      this.reset()
   }

   @JvmStatic
   fun `tick$lambda$1`(`$level`: ClientLevel, from: Vec3, to: Vec3): Boolean {
      return ClientProjectileTerrainImpacts.INSTANCE.crossesGap$superbwarfare(`$level`, from, to)
   }

   @JvmStatic
   fun `tick$lambda$2`(`$level`: ClientLevel, id: UUID, from: Vec3, to: Vec3, ticks: Int, fast: Boolean): Unit {
      ClientProjectileTerrainImpacts.INSTANCE.visualStep$superbwarfare(`$level`, id, from, to, ticks, fast)
      return Unit.INSTANCE
   }
}
