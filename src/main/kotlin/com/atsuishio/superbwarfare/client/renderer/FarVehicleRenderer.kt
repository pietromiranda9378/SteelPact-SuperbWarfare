package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleDiagnostics
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.client.FarEffectsClient
import com.atsuishio.superbwarfare.client.FarTerrainClient
import com.atsuishio.superbwarfare.client.FarVehicleClient
import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexSorting
import java.util.ArrayList
import java.util.Collections
import java.util.IdentityHashMap
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.MultiBufferSource.BufferSource
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.material.FogType
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FarVehicleRenderer {
   private final val logger: Logger = LoggerFactory.getLogger(FarVehicleRenderer.class)
   private final val drawn: MutableSet<VehicleEntity> = Collections.newSetFromMap(IdentityHashMap())
   private final var rendering: Boolean
   private final var activeVanillaFogStart: Float = java.lang.Float.NaN

   @JvmStatic
   public fun beginSensorPass(): Runnable {
      val var10000: java.util.Set = drawn
      val previous: java.util.List = CollectionsKt.toList(var10000)
      val wasRendering: Boolean = rendering
      val fog: Float = activeVanillaFogStart
      drawn.clear()
      return FarVehicleRenderer::beginSensorPass$lambda$0
   }

   @JvmStatic
   public fun vanillaFogStartForVehicle(): Float {
      return activeVanillaFogStart
   }

   public fun beginVehicleFog(vehicle: VehicleEntity, source: MultiBufferSource): com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer.VehicleFog? {
      if (!rendering && FarVehicleRenderConfig.ENABLED.get() as java.lang.Boolean && FarTerrainClient.ready()) {
         val mc: Minecraft = Minecraft.getInstance()
         if (vehicle.level() === mc.level
            && source === mc.renderBuffers().bufferSource()
            && source is BufferSource
            && mc.gameRenderer.getMainCamera().getFluidInCamera() === FogType.NONE
            && (mc.player == null || !mc.player.hasEffect(MobEffects.BLINDNESS))
            && (mc.player == null || !mc.player.hasEffect(MobEffects.DARKNESS))) {
            val old: FarVehicleRenderer.VehicleFog = FarVehicleRenderer.VehicleFog(
               RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), source as BufferSource
            )
            (source as BufferSource).endBatch()
            val range: Int = FarTerrainClient.renderRadius()
            RenderSystem.setShaderFogStart(Math.max(old.getStart(), range.toFloat()))
            RenderSystem.setShaderFogEnd(Math.max(old.getEnd(), range.toFloat() + 512.0F))
            activeVanillaFogStart = old.getStart()
            return old
         } else {
            return null
         }
      } else {
         return null
      }
   }

   public fun endVehicleFog(state: com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer.VehicleFog?) {
      if (state != null) {
         run label29@{
            activeVanillaFogStart = java.lang.Float.NaN

            try {
               state.getBuffers().endBatch()
            } catch (var3: java.lang.Throwable) {
               RenderSystem.setShaderFogStart(state.getStart())
               RenderSystem.setShaderFogEnd(state.getEnd())
            }

            RenderSystem.setShaderFogStart(state.getStart())
            RenderSystem.setShaderFogEnd(state.getEnd())
         }
      }
   }

   public fun markDrawn(vehicle: VehicleEntity) {
      if (!rendering) {
         drawn.add(vehicle)
         FarVehicleDiagnostics.INSTANCE.visibility(vehicle, "DRAWN_NATIVE")
      }
   }

   @SubscribeEvent
   public fun start(event: RenderTickEvent) {
      if (event.phase === Phase.START) {
         drawn.clear()
      }
   }

   @SubscribeEvent
   public fun render(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            val vehicleLevel: ClientLevel = if (FarVehicleRenderConfig.ENABLED.get()) FarVehicleClient.INSTANCE.currentLevel() else null
            val vehicles: Boolean = vehicleLevel === level && FarTerrainClient.ready()
            if (!vehicles && ClientProjectileTerrainImpacts.projectionRadius() == 0) {
               if (vehicleLevel != null) {
                  FarVehicleDiagnostics.renderPass$default(
                     FarVehicleDiagnostics.INSTANCE,
                     level.getGameTime(),
                     FarVehicleClient.INSTANCE.getStore().values().size(),
                     0,
                     0,
                     FarTerrainClient.radius(),
                     "SESSION_PENDING",
                     0,
                     64,
                     null
                  )
               }
            } else {
               val camera: Camera = event.getCamera()
               if (camera.getFluidInCamera() === FogType.NONE
                  && (mc.player == null || !mc.player.hasEffect(MobEffects.BLINDNESS))
                  && (mc.player == null || !mc.player.hasEffect(MobEffects.DARKNESS))) {
                  val range: Int = FarEffectsClient.renderRadius()
                  val origin: Vec3 = camera.getPosition()
                  val var10000: java.util.List = if (!vehicles)
                     CollectionsKt.emptyList()
                     else
                     SequencesKt.toList(
                        SequencesKt.sortedWith(
                           CollectionsKt.asSequence(FarVehicleClient.INSTANCE.getStore().values()), new FarVehicleRenderer$render$$inlined$sortedBy$1(origin)
                        )
                     )
                  val var71: FarEffectsClient.Frame = FarEffectsClient.INSTANCE.frame()
                  if (var10000.isEmpty() && var71.isEmpty()) {
                     if (vehicles) {
                        FarTerrainClient.INSTANCE.prioritize(CollectionsKt.emptyList())
                     }

                     FarVehicleDiagnostics.renderPass$default(FarVehicleDiagnostics.INSTANCE, level.getGameTime(), 0, 0, 0, range, "EMPTY_FRAME", 0, 64, null)
                  } else {
                     run label669@{
                        val oldProjection: java.lang.Iterable = var10000
                        val projection: java.util.Collection = ArrayList()

                        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                           val visible: FarVehicleStore.Entry = count as FarVehicleStore.Entry

                           var vehicle: Triple
                           try {
                              run label190@{
                                 val var97: VehicleEntity = FarVehicleClient.INSTANCE.resolve(visible, event.getPartialTick())
                                 if (var97 != null) {
                                    val var98: VehicleEntity = if (!drawn.contains(var97)) var97 else null
                                    if (var98 != null) {
                                       var99 = Triple(visible, var98, FarVehicleClient.INSTANCE.renderBounds(var98, event.getPartialTick()))
                                       return@label190
                                    }
                                 }

                                 var99 = null
                              }

                              vehicle = var99
                           } catch (var44: RuntimeException) {
                              FarVehicleClient.INSTANCE.renderFailed((count as FarVehicleStore.Entry).getCurrent().getType())
                              logger.warn(
                                 "Disabling far rendering for vehicle type {} until reload", (count as FarVehicleStore.Entry).getCurrent().getType(), var44
                              )
                              vehicle = null
                           }

                           if (vehicle != null) {
                              projection.add(vehicle)
                           }
                        }

                        val var72: java.util.List = projection as java.util.List
                        val var73: Matrix4f = Matrix4f(RenderSystem.getProjectionMatrix() as Matrix4fc)
                        val var74: Frustum = Frustum(event.getPoseStack().last().pose(), var73)
                        var74.prepare(origin.x, origin.y, origin.z)
                        if (vehicles) {
                           FarTerrainClient.INSTANCE.prioritize(CollectionsKt.emptyList())
                        }

                        val sorting: VertexSorting = RenderSystem.getVertexSorting()
                        val var75: Matrix4f = var73
                        val var76: Float = RenderSystem.getShaderFogStart()
                        val oldFogEnd: Float = RenderSystem.getShaderFogEnd()
                        val var77: Float = activeVanillaFogStart
                        val var78: BufferSource = mc.renderBuffers().bufferSource()
                        var78.endBatch()
                        var var79: Int = 0
                        var copyCount: Int = 0
                        rendering = true
                        activeVanillaFogStart = var76

                        try {
                           RenderSystem.setProjectionMatrix(var75, sorting)
                           RenderSystem.setShaderFogStart(Math.max(var76, range.toFloat()))
                           RenderSystem.setShaderFogEnd(Math.max(oldFogEnd, range.toFloat() + 512.0F))
                           val var82: java.lang.Iterable = var72
                           val `destination$iv$ivx`: java.util.Collection = ArrayList()

                           for (Object element$iv$iv : $this$filter$iv) {
                              val var94: Triple = renderer as Triple
                              val entry: FarVehicleStore.Entry = (renderer as Triple).component1() as FarVehicleStore.Entry
                              val vehiclex: VehicleEntity = (renderer as Triple).component2() as VehicleEntity
                              val bounds: AABB = var94.component3() as AABB

                              var renderer: Boolean
                              try {
                                 val var100: Boolean
                                 if (!drawn.contains(vehiclex) && !vehiclex.isRemoved() && !vehiclex.isInvisible() && var74.isVisible(bounds.inflate(16.0))) {
                                    val var96: EntityRenderer = mc.getEntityRenderDispatcher().getRenderer(vehiclex)
                                    var100 = FarVehicleCopies.isCopy(vehiclex)
                                       || var96 is VehicleRenderer
                                       || FarTerrainClient.deferNative(vehiclex)
                                       || !var96.shouldRender(vehiclex, event.getFrustum(), origin.x, origin.y, origin.z)
                                 } else {
                                    var100 = false
                                 }

                                 renderer = var100
                              } catch (var42: RuntimeException) {
                                 FarVehicleClient.INSTANCE.renderFailed(entry.getCurrent().getType())
                                 logger.warn("Disabling far rendering for vehicle type {} until reload", entry.getCurrent().getType(), var42)
                                 renderer = false
                              }

                              if (renderer) {
                                 `destination$iv$ivx`.add(renderer)
                              }
                           }

                           val var10001: java.util.Collection = `destination$iv$ivx` as java.util.List
                           val var10002: Any = FarVehicleRenderConfig.MAX_VEHICLES.get()

                           for (Triple var86 : this.drawOrder$superbwarfare(
                              var10001, ((java.lang.Number)var10002).toInt(), FarVehicleRenderer::render$lambda$6
                           )) {
                              val var89: FarVehicleStore.Entry = var86.component1() as FarVehicleStore.Entry
                              val var91: VehicleEntity = var86.component2() as VehicleEntity

                              try {
                                 val var92: Vec3 = var91.getLegacyInterpolatedPosition(event.getPartialTick())
                                 val var93: EntityRenderer = mc.getEntityRenderDispatcher().getRenderer(var91)
                                 val var95: Int = var93.getPackedLightCoords(var91, event.getPartialTick())
                                 event.getPoseStack().pushPose()

                                 try {
                                    event.getPoseStack().translate(var92.x - origin.x, var92.y - origin.y, var92.z - origin.z)
                                    var93.render(
                                       var91,
                                       var91.getYaw(event.getPartialTick()),
                                       event.getPartialTick(),
                                       event.getPoseStack(),
                                       var78 as MultiBufferSource,
                                       var95
                                    )
                                    var79++
                                    FarVehicleDiagnostics.INSTANCE.visibility(var91, "DRAWN_FAR")
                                    if (FarVehicleCopies.isCopy(var91)) {
                                       copyCount++
                                    }
                                 } catch (var40: java.lang.Throwable) {
                                    event.getPoseStack().popPose()
                                 }

                                 event.getPoseStack().popPose()
                              } catch (var41: RuntimeException) {
                                 FarVehicleClient.INSTANCE.renderFailed(var89.getCurrent().getType())
                                 logger.warn("Disabling far rendering for vehicle type {} until reload", var89.getCurrent().getType(), var41)
                              }
                           }

                           FarEffectsClient.INSTANCE.render(var71, event, var75)
                        } catch (var43: java.lang.Throwable) {
                           try {
                              var78.endBatch()
                           } catch (var38: java.lang.Throwable) {
                              RenderSystem.setProjectionMatrix(var73, sorting)
                              RenderSystem.setShaderFogStart(var76)
                              RenderSystem.setShaderFogEnd(oldFogEnd)
                              activeVanillaFogStart = var77
                              rendering = false
                              FarVehicleDiagnostics.INSTANCE.renderPass(level.getGameTime(), var10000.size(), var79, copyCount, range, "DRAW_ATTEMPTED", 0)
                           }

                           RenderSystem.setProjectionMatrix(var73, sorting)
                           RenderSystem.setShaderFogStart(var76)
                           RenderSystem.setShaderFogEnd(oldFogEnd)
                           activeVanillaFogStart = var77
                           rendering = false
                           FarVehicleDiagnostics.INSTANCE.renderPass(level.getGameTime(), var10000.size(), var79, copyCount, range, "DRAW_ATTEMPTED", 0)
                        }

                        try {
                           var78.endBatch()
                        } catch (var39: java.lang.Throwable) {
                           RenderSystem.setProjectionMatrix(var73, sorting)
                           RenderSystem.setShaderFogStart(var76)
                           RenderSystem.setShaderFogEnd(oldFogEnd)
                           activeVanillaFogStart = var77
                           rendering = false
                           FarVehicleDiagnostics.INSTANCE.renderPass(level.getGameTime(), var10000.size(), var79, copyCount, range, "DRAW_ATTEMPTED", 0)
                        }

                        RenderSystem.setProjectionMatrix(var73, sorting)
                        RenderSystem.setShaderFogStart(var76)
                        RenderSystem.setShaderFogEnd(oldFogEnd)
                        activeVanillaFogStart = var77
                        rendering = false
                        FarVehicleDiagnostics.INSTANCE.renderPass(level.getGameTime(), var10000.size(), var79, copyCount, range, "DRAW_ATTEMPTED", 0)
                     }
                  }
               }
            }
         }
      }
   }

   internal fun <T> drawOrder(visible: Collection<T>, limit: Int, distanceSquared: (T) -> Double): List<T> {
      return CollectionsKt.asReversed(
         CollectionsKt.take(
            CollectionsKt.sortedWith(visible, new FarVehicleRenderer$drawOrder$$inlined$sortedBy$1(distanceSquared)), RangesKt.coerceAtLeast(limit, 0)
         )
      )
   }

   internal fun extendedProjection(original: Matrix4f, far: Float): Matrix4f? {
      val near: Float = original.m32() / (original.m22() - 1.0F)
      return if (!java.lang.Float.isInfinite(near)
            && !java.lang.Float.isNaN(near)
            && !(near <= 0.0F)
            && !java.lang.Float.isInfinite(far)
            && !java.lang.Float.isNaN(far)
            && !(far <= near))
         Matrix4f(original as Matrix4fc).m22(-(far + near) / (far - near)).m32(-(2.0F * far * near) / (far - near))
         else
         null
   }

   @JvmStatic
   fun `beginSensorPass$lambda$0`(`$previous`: java.util.List, `$wasRendering`: Boolean, `$fog`: Float) {
      drawn.clear()
      drawn.addAll(`$previous`)
      rendering = `$wasRendering`
      activeVanillaFogStart = `$fog`
   }

   @JvmStatic
   fun `render$lambda$6`(`$origin`: Vec3, it: Triple): Double {
      return (it.getThird() as AABB).getCenter().distanceToSqr(`$origin`)
   }

   public data class VehicleFog(start: Float, end: Float, buffers: BufferSource) {
      public final val start: Float
      public final val end: Float
      public final val buffers: BufferSource

      init {
         this.start = start
         this.end = end
         this.buffers = buffers
      }

      public operator fun component1(): Float {
         return this.start
      }

      public operator fun component2(): Float {
         return this.end
      }

      public operator fun component3(): BufferSource {
         return this.buffers
      }

      public fun copy(start: Float = this.start, end: Float = this.end, buffers: BufferSource = this.buffers): com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer.VehicleFog {
         return FarVehicleRenderer.VehicleFog(start, end, buffers)
      }

      public override fun toString(): String {
         return "VehicleFog(start=${this.start}, end=${this.end}, buffers=${this.buffers})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Float.hashCode(this.start) * 31 + java.lang.Float.hashCode(this.end)) * 31 + this.buffers.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FarVehicleRenderer.VehicleFog) {
            return false
         } else {
            val var2: FarVehicleRenderer.VehicleFog = other as FarVehicleRenderer.VehicleFog
            if (java.lang.Float.compare(this.start, (other as FarVehicleRenderer.VehicleFog).start) != 0) {
               return false
            } else if (java.lang.Float.compare(this.end, var2.end) != 0) {
               return false
            } else {
               return this.buffers == var2.buffers
            }
         }
      }
   }
}
