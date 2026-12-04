package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleHandoff
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.FarVehicleFrameMessage
import java.util.HashMap
import java.util.HashSet
import java.util.UUID
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FarVehicleClient {
   public final val store: FarVehicleStore = FarVehicleStore()
   private final val handoff: FarVehicleHandoff = FarVehicleHandoff()
   private final var level: ClientLevel?
   private final var clock: Long
   private final val copies: HashMap<Int, com.atsuishio.superbwarfare.client.FarVehicleClient.Copy> = HashMap()
   private final val unsupportedTypes: HashSet<String> = HashSet()

   public fun time(partialTick: Float = 0.0F): Double {
      return clock.toDouble() + partialTick
   }

   public fun renderBounds(vehicle: VehicleEntity, partialTick: Float): AABB {
      val var10000: AABB = vehicle.getBoundingBox()
         .move(this.renderPresentation(vehicle, partialTick, vehicle.resolveChassisPresentation(partialTick)).getAnchor().subtract(vehicle.position()))
      return var10000
   }

   public fun clear() {
      FarEffectsClient.clear()
      FarTerrainClient.clear()

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         FarVehicleCopies.INSTANCE.remove((`element$iv` as FarVehicleClient.Copy).getEntity())
      }

      copies.clear()
      unsupportedTypes.clear()
      store.clear()
      handoff.clear()
      level = null
      clock = 0L
   }

   public fun currentLevel(): ClientLevel? {
      val current: ClientLevel = Minecraft.getInstance().level
      if (current != level) {
         this.clear()
         level = current
      }

      return current
   }

   public fun renderPresentation(vehicle: VehicleEntity, partialTick: Float, presentation: VehicleChassisPresentation): VehicleChassisPresentation {
      if (this.currentLevel() == null) {
         return presentation
      } else {
         val player: LocalPlayer = Minecraft.getInstance().player
         if (FarVehicleRenderConfig.ENABLED.get() as java.lang.Boolean && (player == null || !vehicle.hasPassenger(player as Entity))) {
            var copy: Boolean
            var renderTick: Double
            var var19: FarVehicleHandoff.ClockOverlap
            copy = FarVehicleCopies.isCopy(vehicle)
            renderTick = this.time(partialTick)
            label49@
            if (!copy
               && presentation.getMode() === VehicleChassisPresentation.Mode.LEGACY
               && vehicle.resolveVehicleFlightStrategy() == null
               && vehicle.getVehiclePositionInterpolationSteps() > 0) {
               val var9: FarVehicleStore.Entry = store.get(vehicle.getId())
               if (var9 != null) {
                  val var10: FarVehicleStore.Entry = if (var9.getCurrent().getUuid() == vehicle.getUUID().toString()
                        && var9.getCurrent().getType() == BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString()
                        && var9.getCurrent().getOverrideData() == vehicle.getOverride()
                        && renderTick >= var9.getReceivedTick()
                        && renderTick - var9.getReceivedTick() <= 2.0 * var9.getInterval())
                     var9
                     else
                     null
                  if (var10 != null) {
                     val segment: FarVehicleStore.Entry = FarVehicleStore.Companion.segment(var10, renderTick)
                     val a: Float = FarVehicleStore.Companion.alpha(segment, renderTick)
                     val from: FarVehicleSnapshot = segment.getPrevious()
                     val to: FarVehicleSnapshot = segment.getCurrent()
                     var19 = FarVehicleHandoff.ClockOverlap(
                        Vec3(
                           Mth.lerp(a.toDouble(), from.getX(), to.getX()),
                           Mth.lerp(a.toDouble(), from.getY(), to.getY()),
                           Mth.lerp(a.toDouble(), from.getZ(), to.getZ())
                        ),
                        Mth.rotLerp(a, from.getYaw(), to.getYaw()),
                        Vec3(var10.getCurrent().getX(), var10.getCurrent().getY(), var10.getCurrent().getZ()),
                        vehicle.getVehiclePositionTarget()
                     )
                     break@label49
                  }
               }

               var19 = null
            } else {
               var19 = null
            }

            val var20: FarVehicleHandoff = handoff
            val var21: UUID = vehicle.getUUID()
            return var20.sample(
               var21, "${vehicle.getId()}:${vehicle.getType().getDescriptionId()}:${vehicle.getOverride()}", copy, renderTick, presentation, var19
            )
         } else {
            val var10000: FarVehicleHandoff = handoff
            val var10001: UUID = vehicle.getUUID()
            var10000.forget(var10001)
            return presentation
         }
      }
   }

   public fun receive(message: FarVehicleFrameMessage) {
      val var10000: ClientLevel = this.currentLevel()
      if (var10000 != null) {
         if (message.getDimension() == var10000.dimension().location().toString()) {
            if (FarTerrainClient.INSTANCE.acceptFrame(message.getTerrainToken(), message.getTerrainRevision())) {
               if (store.accept(
                  message.getSession(),
                  message.getSequence(),
                  message.getServerTick(),
                  message.getInterval(),
                  message.getRange(),
                  message.getPartIndex(),
                  message.getPartCount(),
                  message.getVehicles(),
                  clock
               )) {
                  FarTerrainClient.INSTANCE.frameCommitted(message.getTerrainRevision())
                  this.prune()
                  EliteDiagnostics.recordClient(
                     var10000.getGameTime(),
                     "far_render",
                     "FRAME_COMMITTED",
                     "sequence",
                     message.getSequence(),
                     "vehicles",
                     store.values().size(),
                     "range",
                     store.getRangeBlocks(),
                     "server_tick",
                     message.getServerTick(),
                     "receipt_tick",
                     clock,
                     "interval",
                     message.getInterval()
                  )
               }
            }
         }
      }
   }

   private fun prune() {
      val iterator: java.util.Iterator = copies.entrySet().iterator()

      while (iterator.hasNext()) {
         val var2: Entry = iterator.next() as Entry
         val id: Int = (var2.getKey() as java.lang.Number).toInt()
         val copy: FarVehicleClient.Copy = var2.getValue() as FarVehicleClient.Copy
         if (!unsupportedTypes.contains(copy.getIdentity().getType())) {
            var var6: Boolean
            run label23@{
               val var10000: FarVehicleStore.Entry = store.get(id)
               if (var10000 != null) {
                  val var5: FarVehicleSnapshot = var10000.getCurrent()
                  if (var5 != null) {
                     var6 = var5.sameIdentity(copy.getIdentity())
                     return@label23
                  }
               }

               var6 = false
            }

            if (var6) {
               continue
            }
         }

         FarVehicleCopies.INSTANCE.remove(copy.getEntity())
         iterator.remove()
      }
   }

   public fun shouldUseRenderCopy(vehicle: VehicleEntity): Boolean {
      val var10000: ClientLevel = this.currentLevel()
      if (var10000 == null) {
         return false
      } else if (vehicle.level() === var10000
         && !FarVehicleCopies.isCopy(vehicle)
         && FarVehicleRenderConfig.ENABLED.get() as java.lang.Boolean
         && FarTerrainClient.ready()) {
         val var12: FarVehicleStore.Entry = store.get(vehicle.getId())
         if (var12 != null) {
            val var13: FarVehicleSnapshot = var12.getCurrent()
            if (var13 != null) {
               val matching: Boolean = !unsupportedTypes.contains(var13.getType())
                  && var13.getUuid() == vehicle.getStringUUID()
                  && var13.getType() == BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString()
                  && var13.getOverrideData() == vehicle.getOverride()
               val chunk: ChunkPos = vehicle.chunkPosition()
               var var14: FarVehicleClient = this
               val var10001: Boolean = var10000.getChunkSource().getChunkNow(chunk.x, chunk.z) != null
               val var10002: Boolean = vehicle.isAlwaysTicking()
               val var10003: LocalPlayer = Minecraft.getInstance().player
               val var15: Boolean
               if (var10003 != null) {
                  val var11: Boolean = vehicle.hasPassenger(var10003 as Entity)
                  var14 = this
                  var15 = var11
               } else {
                  var15 = false
               }

               return var14.useRenderCopy$superbwarfare(var10001, var10002, var15, matching)
            }
         }

         return false
      } else {
         return false
      }
   }

   internal fun useRenderCopy(nativeChunkAvailable: Boolean, alwaysTicking: Boolean, localPassenger: Boolean, matchingSnapshot: Boolean): Boolean {
      return matchingSnapshot && !nativeChunkAvailable && !alwaysTicking && !localPassenger
   }

   public fun resolve(entry: com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore.Entry, partialTick: Float): VehicleEntity? {
      val var10000: ClientLevel = this.currentLevel()
      if (var10000 == null) {
         return null
      } else {
         val snapshot: FarVehicleSnapshot = entry.getCurrent()
         if (unsupportedTypes.contains(snapshot.getType())) {
            return null
         } else {
            val real: Entity = var10000.getEntity(snapshot.getId())
            if (real != null) {
               if (real !is VehicleEntity || !((real as VehicleEntity).getUUID().toString() == snapshot.getUuid())) {
                  val var17: FarVehicleClient.Copy = copies.remove(snapshot.getId())
                  if (var17 != null) {
                     FarVehicleCopies.INSTANCE.remove(var17.getEntity())
                  }

                  return null
               }

               if (!this.shouldUseRenderCopy(real as VehicleEntity)) {
                  val var16: FarVehicleClient.Copy = copies.remove(snapshot.getId())
                  if (var16 != null) {
                     FarVehicleCopies.INSTANCE.remove(var16.getEntity())
                  }

                  return real as VehicleEntity
               }
            }

            var copy: FarVehicleClient.Copy = copies.get(snapshot.getId())
            if (copy != null && !copy.getIdentity().sameIdentity(snapshot)) {
               FarVehicleCopies.INSTANCE.remove(copy.getEntity())
               copies.remove(snapshot.getId())
               copy = null
            }

            if (copy == null) {
               val var14: EntityType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation(snapshot.getType())).orElse(null) as EntityType
               if (var14 == null) {
                  return null
               }

               val var10: Entity = var14.create(var10000 as Level)
               val var15: VehicleEntity = var10 as? VehicleEntity
               if ((var10 as? VehicleEntity) == null) {
                  return null
               }

               var15.setId(snapshot.getId())
               var15.setUUID(UUID.fromString(snapshot.getUuid()))
               var15.setOverride(snapshot.getOverrideData())
               FarVehicleCopies.INSTANCE.register(var15)
               copy = FarVehicleClient.Copy(snapshot, var15)
               copies.put(snapshot.getId(), copy)
            }

            FarVehicleCopies.INSTANCE.apply(copy.getEntity(), entry, this.time(partialTick))
            return copy.getEntity()
         }
      }
   }

   public fun renderFailed(type: String) {
      if (unsupportedTypes.size() < 256) {
         unsupportedTypes.add(type)
      }

      EliteDiagnostics.recordClient(if (level != null) level.getGameTime() else clock, "far_render", "RENDER_FAILED", "type", type)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && this.currentLevel() != null && !Minecraft.getInstance().isPaused()) {
         val var2: Int = clock++
         FarTerrainClient.INSTANCE.tick()
         store.expire(clock)
         this.prune()
      }
   }

   @SubscribeEvent
   public fun logout(event: LoggingOut) {
      this.clear()
   }

   private data class Copy(identity: FarVehicleSnapshot, entity: VehicleEntity) {
      public final val identity: FarVehicleSnapshot
      public final val entity: VehicleEntity

      init {
         this.identity = identity
         this.entity = entity
      }

      public operator fun component1(): FarVehicleSnapshot {
         return this.identity
      }

      public operator fun component2(): VehicleEntity {
         return this.entity
      }

      public fun copy(identity: FarVehicleSnapshot = this.identity, entity: VehicleEntity = this.entity): com.atsuishio.superbwarfare.client.FarVehicleClient.Copy {
         return FarVehicleClient.Copy(identity, entity)
      }

      public override fun toString(): String {
         return "Copy(identity=${this.identity}, entity=${this.entity})"
      }

      public override fun hashCode(): Int {
         return this.identity.hashCode() * 31 + this.entity.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FarVehicleClient.Copy) {
            return false
         } else {
            val var2: FarVehicleClient.Copy = other as FarVehicleClient.Copy
            if (!(this.identity == (other as FarVehicleClient.Copy).identity)) {
               return false
            } else {
               return this.entity == var2.entity
            }
         }
      }
   }
}
