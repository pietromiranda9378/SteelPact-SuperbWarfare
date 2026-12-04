package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailKind
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import java.util.LinkedHashMap
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object RetainedProjectileModels {
   private const val MAX_REFERENCES: Int = 2048
   private const val MAX_REMOVED_WAIT_TICKS: Long = 400L
   private final val entries: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.RetainedProjectileModels.Entry> = LinkedHashMap()
   private final var world: ClientLevel?

   private fun sync(level: ClientLevel?) {
      if (world != level) {
         entries.clear()
         world = level
      }
   }

   private fun observe(entity: Entity, level: ClientLevel) {
      this.sync(level)
      var var10000: UUID = entity.getUUID()
      if (FlightRoundVisuals.clientSample(var10000, 1.0F).getStatus() === FlightRoundSampleStatus.UNOWNED) {
         var10000 = entity.getUUID()
         if (!FlightRoundVisuals.usesNativeClientPresentation(var10000)) {
            return
         }
      }

      val old: RetainedProjectileModels.Entry = entries.get(entity.getUUID())
      if (old != null) {
         old.setEntity(entity)
      } else {
         while (entries.size() >= 2048) {
            val var5: LinkedHashMap = entries
            val var10001: java.util.Set = entries.keySet()
            var5.remove(CollectionsKt.first(var10001))
         }

         entries.put(entity.getUUID(), RetainedProjectileModels.Entry(entity, null, false, 6, null))
      }
   }

   @SubscribeEvent
   public fun joined(event: EntityJoinLevelEvent) {
      val var3: Level = event.getLevel()
      val var10000: ClientLevel = var3 as? ClientLevel
      if ((var3 as? ClientLevel) != null) {
         val var10001: Entity = event.getEntity()
         this.observe(var10001, var10000)
      }
   }

   @SubscribeEvent
   public fun left(event: EntityLeaveLevelEvent) {
      val var3: Level = event.getLevel()
      val var10000: ClientLevel = var3 as? ClientLevel
      if ((var3 as? ClientLevel) != null) {
         val var10001: Entity = event.getEntity()
         this.observe(var10001, var10000)
         val var4: RetainedProjectileModels.Entry = entries.get(event.getEntity().getUUID())
         if (var4 != null) {
            var4.setRemovedAt(var10000.getGameTime())
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public fun render(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         val mc: Minecraft = Minecraft.getInstance()
         val level: ClientLevel = mc.level
         this.sync(mc.level)
         label148:
         if (level != null && !entries.isEmpty()) {
            val camera: Vec3 = event.getCamera().getPosition()
            val buffers: BufferSource = mc.renderBuffers().bufferSource()
            var drew: Boolean = false
            val iterator: java.util.Iterator = entries.entrySet().iterator()

            while (iterator.hasNext()) {
               var var10000: Any = iterator.next()
               var10000 = (var10000 as java.util.Map.Entry).getValue()
               val entry: RetainedProjectileModels.Entry = var10000 as RetainedProjectileModels.Entry
               val entity: Entity = (var10000 as RetainedProjectileModels.Entry).getEntity()
               if (entity.level() === level) {
                  var10000 = entry.getRemovedAt()
                  val var28: Boolean
                  if (var10000 != null) {
                     val particles: Long = level.getGameTime() - (var10000 as java.lang.Number).longValue()
                     var28 = 0L > particles || particles >= 401L
                  } else {
                     var28 = false
                  }

                  if (!var28) {
                     if (ClientProjectileTerrainImpacts.ended(entity)) {
                        iterator.remove()
                        continue
                     }

                     var10000 = entity.getUUID()
                     val sample: FlightRoundClientSample = FlightRoundVisuals.clientSample((UUID)var10000, event.getPartialTick())
                     if (entity is SmallRocketEntity && !entry.getBurstShown() && !ProjectileTrailProviders.suppressesNativeLaunchFx(entity)) {
                        var10000 = (entity as SmallRocketEntity).getUUID()
                        val var22: Boolean = FlightRoundVisuals.usesNativeClientPresentation((UUID)var10000)
                           && entity.tickCount == 3
                           && !(entity as SmallRocketEntity).isRemoved()
                        if (var22) {
                           val var10002: FlightRoundSampleStatus = FlightRoundSampleStatus.ACTIVE
                           val var10003: Vec3 = entity.position()
                           val var10004: Vec3 = (entity as SmallRocketEntity).getDeltaMovement()
                           var10000 = FlightRoundClientSample(var10002, var10003, var10004, 3.0)
                        } else {
                           var10000 = (entity as SmallRocketEntity).getUUID()
                           var10000 = FlightRoundVisuals.clientAgeSample((UUID)var10000, event.getPartialTick(), 3.0)
                        }

                        if (var22) {
                           val var36: FlightRoundSampleStatus = FlightRoundSampleStatus.ACTIVE
                           val var37: Vec3 = Vec3(entity.xo, entity.yo, entity.zo)
                           val var38: Vec3 = (entity as SmallRocketEntity).getDeltaMovement()
                           var10000 = FlightRoundClientSample(var36, var37, var38, 2.0)
                        } else {
                           var10000 = (entity as SmallRocketEntity).getUUID()
                           var10000 = FlightRoundVisuals.clientAgeSample((UUID)var10000, event.getPartialTick(), 2.0)
                        }

                        val var25: java.util.List = RocketLaunchCloud.INSTANCE
                           .particles((FlightRoundClientSample)var10000, (FlightRoundClientSample)var10000, RetainedProjectileModels::render$lambda$1)
                        if (!var25.isEmpty()) {
                           entry.setBurstShown(true)

                           for (RocketLaunchCloud.Particle particle : particles) {
                              level.addParticle(
                                 (if (particle.getCampfire()) ParticleTypes.CAMPFIRE_COSY_SMOKE else ParticleTypes.CLOUD) as ParticleOptions,
                                 true,
                                 particle.getPosition().x,
                                 particle.getPosition().y,
                                 particle.getPosition().z,
                                 particle.getVelocity().x,
                                 particle.getVelocity().y,
                                 particle.getVelocity().z
                              )
                           }
                        }
                     }

                     if (sample.getStatus() === FlightRoundSampleStatus.UNOWNED && entity is SmallRocketEntity) {
                        var10000 = (entity as SmallRocketEntity).getUUID()
                        if (FlightRoundVisuals.usesNativeClientPresentation((UUID)var10000)
                           && entity.tickCount < 3
                           && !(entity as SmallRocketEntity).isRemoved()) {
                           continue
                        }
                     }

                     if (sample.getStatus() != FlightRoundSampleStatus.ENDED && sample.getStatus() != FlightRoundSampleStatus.UNOWNED) {
                        if (entity is SmallRocketEntity) {
                           ProjectileTrailProviders.emit(entity as FastThrowableProjectile, ProjectileTrailKind.MEDIUM)
                        } else if (entity is MediumRocketEntity) {
                           ProjectileTrailProviders.emit(entity as FastThrowableProjectile, ProjectileTrailKind.LARGE)
                        }

                        if (sample.getStatus() === FlightRoundSampleStatus.ACTIVE && entity.isRemoved() && level.getEntity(entity.getId()) != entity) {
                           val var21: EntityRenderer = mc.getEntityRenderDispatcher().getRenderer(entity)
                           val var23: Vec3 = entity.getPosition(event.getPartialTick())
                           event.getPoseStack().pushPose()

                           try {
                              event.getPoseStack().translate(var23.x - camera.x, var23.y - camera.y, var23.z - camera.z)
                              var21.render(
                                 entity,
                                 entity.getYRot(),
                                 event.getPartialTick(),
                                 event.getPoseStack(),
                                 buffers as MultiBufferSource,
                                 var21.getPackedLightCoords(entity, event.getPartialTick())
                              )
                              drew = true
                           } catch (var19: java.lang.Throwable) {
                              event.getPoseStack().popPose()
                           }

                           event.getPoseStack().popPose()
                        }
                     } else {
                        iterator.remove()
                     }
                     continue
                  }
               }

               iterator.remove()
            }

            if (drew) {
               buffers.endBatch()
            }
         }
      }
   }

   @JvmStatic
   fun `render$lambda$1`(`$level`: ClientLevel): Double {
      return `$level`.random.nextGaussian()
   }

   private data class Entry(entity: Entity, removedAt: Long? = null, burstShown: Boolean = false) {
      public final var entity: Entity
         internal set

      public final var removedAt: Long?
         internal set

      public final var burstShown: Boolean
         internal set

      init {
         this.entity = entity
         this.removedAt = removedAt
         this.burstShown = burstShown
      }

      public operator fun component1(): Entity {
         return this.entity
      }

      public operator fun component2(): Long? {
         return this.removedAt
      }

      public operator fun component3(): Boolean {
         return this.burstShown
      }

      public fun copy(entity: Entity = this.entity, removedAt: Long? = this.removedAt, burstShown: Boolean = this.burstShown): com.atsuishio.superbwarfare.client.RetainedProjectileModels.Entry {
         return RetainedProjectileModels.Entry(entity, removedAt, burstShown)
      }

      public override fun toString(): String {
         return "Entry(entity=${this.entity}, removedAt=${this.removedAt}, burstShown=${this.burstShown})"
      }

      public override fun hashCode(): Int {
         return (this.entity.hashCode() * 31 + (if (this.removedAt == null) 0 else this.removedAt.hashCode())) * 31
            + java.lang.Boolean.hashCode(this.burstShown)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is RetainedProjectileModels.Entry) {
            return false
         } else {
            val var2: RetainedProjectileModels.Entry = other as RetainedProjectileModels.Entry
            if (!(this.entity == (other as RetainedProjectileModels.Entry).entity)) {
               return false
            } else if (!(this.removedAt == var2.removedAt)) {
               return false
            } else {
               return this.burstShown == var2.burstShown
            }
         }
      }
   }
}
