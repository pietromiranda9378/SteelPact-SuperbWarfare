package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleDiagnostics
import com.atsuishio.superbwarfare.client.ClientChassisPresentationTelemetry
import com.atsuishio.superbwarfare.client.FarTerrainClient
import com.atsuishio.superbwarfare.client.FarVehicleClient
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera
import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects
import com.atsuishio.superbwarfare.client.renderer.AircraftSurfaceSmoke
import com.atsuishio.superbwarfare.client.renderer.AircraftWreckFire
import com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer
import com.atsuishio.superbwarfare.client.renderer.FriendlyVehicleMarker
import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener
import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleLightSampling
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderBackendContext
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderBackendHost
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import java.util.IdentityHashMap
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3f
import org.joml.Matrix3fc
import org.joml.Matrix4f
import org.joml.Matrix4fc
import software.bernie.geckolib.cache.object.BakedGeoModel
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer
import software.bernie.geckolib.util.RenderUtils

public abstract class VehicleRenderer<T> : GeoEntityRenderer<T> where T : VehicleEntity, T : GeoAnimatable {
   private final val vehicleRenderBackendHost: VehicleRenderBackendHost
   private final var currentRenderEntity: VehicleEntity?
   private final var currentRenderFrame: com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer.RenderFrame?
   private final var currentChassisPresentation: VehicleChassisPresentation?
   private final var currentBackendPass: com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer.BackendPass?
   private final val dogTagModels: IdentityHashMap<Any, Boolean>

   open fun VehicleRenderer(renderManager: Context, model: GeoModel<T>) {
      super(renderManager, model)
      this.vehicleRenderBackendHost = VehicleRenderBackendHost(renderManager)
      this.dogTagModels = new IdentityHashMap<>()
   }

   public open fun getRenderType(vehicle: Any, texture: ResourceLocation, bufferSource: MultiBufferSource?, partialTick: Float): RenderType? {
      return RenderType.entityTranslucent(this.getTextureLocation((T)vehicle))
   }

   protected open fun getSkyLightLevel(vehicle: Any, pos: BlockPos): Int {
      val level: Level = vehicle.level()
      val var4: Int = FarTerrainClient.lightOverride(LightLayer.SKY, pos)
      if (var4 != null) {
         return var4.toInt()
      } else {
         val var10000: Int = VehicleLightSampling.INSTANCE
            .skyLightOverride(pos.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight(), level.dimensionType().hasSkyLight())
         val var7: Int = var10000 ?: super.m_114508_(vehicle, pos)
         return if (var7 < 15
               && level.dimensionType().hasSkyLight()
               && level.hasChunk(pos.getX() shr 4, pos.getZ() shr 4)
               && pos.getY() >= level.getHeight(Types.WORLD_SURFACE, pos.getX(), pos.getZ()))
            15
            else
            var7
      }
   }

   protected open fun getBlockLightLevel(vehicle: Any, pos: BlockPos): Int {
      val level: Level = vehicle.level()
      if (vehicle.isOnFire()) {
         return 15
      } else {
         val var4: Int = FarTerrainClient.lightOverride(LightLayer.BLOCK, pos)
         if (var4 != null) {
            return var4.toInt()
         } else {
            val var10000: Int = VehicleLightSampling.INSTANCE
               .blockLightOverride(pos.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight(), vehicle.isOnFire())
            return var10000 ?: super.m_6086_(vehicle, pos)
         }
      }
   }

   public open fun render(entityIn: Any, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      run label20@{
         FarVehicleRenderer.INSTANCE.markDrawn(entityIn)
         AircraftSurfaceSmoke.INSTANCE.observe(entityIn)
         AircraftWreckFire.INSTANCE.observe(entityIn)
         AircraftCountermeasureEffects.INSTANCE.observe(entityIn)
         val previousEntity: VehicleEntity = this.currentRenderEntity
         val previousFrame: VehicleRenderer.RenderFrame = this.currentRenderFrame
         val previousPresentation: VehicleChassisPresentation = this.currentChassisPresentation
         this.currentRenderEntity = entityIn
         val backendId: ResourceLocation = VehicleResource.getDefault(entityIn).getModel().getGeometryBackend()
         poseStack.pushPose()
         val presentation: VehicleChassisPresentation = FarVehicleClient.INSTANCE
            .renderPresentation(entityIn, partialTicks, entityIn.resolveChassisPresentation(partialTicks))
         this.currentChassisPresentation = presentation
         val chassisOffset: Vec3 = presentation.getAnchor().subtract(entityIn.getLegacyInterpolatedPosition(partialTicks))
         val resolvedEntityYaw: Float = presentation.getChassisYawDegrees()
         poseStack.translate(chassisOffset.x, chassisOffset.y, chassisOffset.z)
         var var10000: VehicleRenderer = this
         val var10001: VehicleRenderer.RenderFrame
         if (backendId != null) {
            val entryPose: Pose = poseStack.last()
            var10001 = VehicleRenderer.RenderFrame(
               entityIn, backendId, presentation, resolvedEntityYaw, Matrix4f(entryPose.pose() as Matrix4fc), Matrix3f(entryPose.normal() as Matrix3fc)
            )
            var10000 = this
         } else {
            var10001 = null
         }

         var10000.currentRenderFrame = var10001
         val farFog: FarVehicleRenderer.VehicleFog = FarVehicleRenderer.INSTANCE.beginVehicleFog(entityIn, bufferIn)

         try {
            ClientChassisPresentationTelemetry.recordRender(entityIn, presentation, partialTicks)
            FriendlyVehicleMarker.INSTANCE.render(entityIn, poseStack, bufferIn)
            FarVehicleDiagnostics.lighting(entityIn, packedLightIn)
            this.vehicleAxis((T)entityIn, poseStack, resolvedEntityYaw, partialTicks)
            super.m_7392_(entityIn, resolvedEntityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
         } catch (var19: java.lang.Throwable) {
            poseStack.popPose()
            this.currentRenderFrame = previousFrame
            this.currentChassisPresentation = previousPresentation
            this.currentRenderEntity = previousEntity
            FarVehicleRenderer.INSTANCE.endVehicleFog(farFog)
         }

         poseStack.popPose()
         this.currentRenderFrame = previousFrame
         this.currentChassisPresentation = previousPresentation
         this.currentRenderEntity = previousEntity
         FarVehicleRenderer.INSTANCE.endVehicleFog(farFog)
      }
   }

   public open fun actuallyRender(
      poseStack: PoseStack,
      animatable: Any,
      model: BakedGeoModel,
      renderType: RenderType?,
      bufferSource: MultiBufferSource,
      buffer: VertexConsumer?,
      isReRender: Boolean,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float
   ) {
      val var10000: VehicleRenderer.RenderFrame
      if (this.currentRenderFrame != null) {
         val preVehicleAxisPose: VehicleRenderer.RenderFrame = this.currentRenderFrame
         var10000 = if (this.currentRenderFrame.getVehicle() === animatable) preVehicleAxisPose else null
      } else {
         var10000 = null
      }

      run label73@{
         if (var10000 != null) {
            var32 = var10000.getBackendId()
            if (var32 != null) {
               return@label73
            }
         }

         var32 = if (this.currentRenderEntity === animatable) null else VehicleResource.getDefault(animatable).getModel().getGeometryBackend()
      }

      label48@
      if (var32 == null) {
         val var30: VehicleRenderer.BackendPass = this.currentBackendPass
         this.currentBackendPass = null

         try {
            super.actuallyRender(
               poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
            )
         } catch (var23: java.lang.Throwable) {
            this.currentBackendPass = var30
         }

         this.currentBackendPass = var30
      } else {
         run label158@{
            run label67@{
               if (var10000 != null) {
                  var33 = var10000.getPreVehicleAxisPose()
                  if (var33 != null) {
                     return@label67
                  }
               }

               var33 = Matrix4f(poseStack.last().pose() as Matrix4fc)
            }

            run label62@{
               if (var10000 != null) {
                  var34 = var10000.getPreVehicleAxisNormal()
                  if (var34 != null) {
                     return@label62
                  }
               }

               var34 = Matrix3f(poseStack.last().normal() as Matrix3fc)
            }

            run label57@{
               if (var10000 != null) {
                  var35 = var10000.getChassisPresentation()
                  if (var35 != null) {
                     return@label57
                  }
               }

               var35 = animatable.resolveChassisPresentation(partialTick)
            }

            val backendPass: VehicleRenderer.BackendPass = VehicleRenderer.BackendPass(
               VehicleRenderBackendContext(
                  var32,
                  animatable,
                  var35,
                  var35.getChassisYawDegrees(),
                  partialTick,
                  poseStack,
                  Matrix4f(var33 as Matrix4fc),
                  Matrix3f(var34 as Matrix3fc),
                  bufferSource,
                  model,
                  renderType,
                  buffer,
                  this.getTextureLocation((T)animatable),
                  isReRender,
                  packedLight,
                  packedOverlay
               ),
               false,
               false,
               6,
               null
            )
            val previousPass: VehicleRenderer.BackendPass = this.currentBackendPass
            this.currentBackendPass = backendPass

            try {
               super.actuallyRender(
                  poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
               )
            } catch (var24: java.lang.Throwable) {
               this.currentBackendPass = previousPass
            }

            this.currentBackendPass = previousPass
         }
      }
   }

   public open fun renderRecursively(
      poseStack: PoseStack,
      animatable: Any,
      bone: GeoBone,
      renderType: RenderType?,
      bufferSource: MultiBufferSource,
      bufferIn: VertexConsumer?,
      isReRender: Boolean,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int,
      red: Float,
      green: Float,
      blue: Float,
      alpha: Float
   ) {
      val backendPass: VehicleRenderer.BackendPass = this.currentBackendPass
      if (this.currentBackendPass != null) {
         if (!this.currentBackendPass.getAttempted()) {
            backendPass.setAttempted(true)
            backendPass.setHandled(this.vehicleRenderBackendHost.render(backendPass.getContext()))
            label32@
            if (backendPass.getHandled()) {
               var var10000: java.util.List = this.getRenderLayers()
               if (var10000.isEmpty()) {
                  val name: java.util.Map = this.dogTagModels
                  val `key$iv`: Any = backendPass.getContext().getNativeModel()
                  val `value$iv`: Any = name.get(`key$iv`)
                  if (`value$iv` == null) {
                     val var10001: java.util.List = backendPass.getContext().getNativeModel().topLevelBones()
                     val `answer$iv`: Any = this.hasDogTag(var10001)
                     name.put(`key$iv`, `answer$iv`)
                     var10000 = (java.util.List)`answer$iv`
                  } else {
                     var10000 = (java.util.List)`value$iv`
                  }

                  if (!var10000 as java.lang.Boolean) {
                     break@label32
                  }
               }

               val var10003: java.util.List = backendPass.getContext().getNativeModel().topLevelBones()
               this.renderNativeBoneLifecycleOnly(
                  poseStack,
                  (T)animatable,
                  var10003,
                  backendPass.getContext().getNativeRenderType(),
                  bufferSource,
                  backendPass.getContext().getNativeVertexConsumer(),
                  backendPass.getContext().isReRender(),
                  backendPass.getContext().getPartialTick(),
                  packedLight,
                  backendPass.getContext().getPackedOverlay()
               )
            }
         }

         if (backendPass.getHandled()) {
            return
         }
      }

      val var22: java.lang.String = bone.getName()
      if (StringsKt.endsWith$default(var22, "_dogTag", false, 2, null)) {
         bone.setHidden(true)
         VehicleDogTagRenderer.INSTANCE.render(poseStack, animatable, bone, bufferSource, packedLight, this.getTextureLocation((T)animatable))
      }

      super.renderRecursively(
         poseStack, animatable, bone, renderType, bufferSource, bufferIn, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
      )
   }

   private fun hasDogTag(bones: Iterable<GeoBone>): Boolean {
      var var9: Boolean
      if (bones is java.util.Collection && (bones as java.util.Collection).isEmpty()) {
         var9 = false
      } else {
         val var4: java.util.Iterator = bones.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var9 = false
               break
            }

            run label24@{
               val it: GeoBone = var4.next() as GeoBone
               val var10000: java.lang.String = it.getName()
               if (!StringsKt.endsWith$default(var10000, "_dogTag", false, 2, null)) {
                  val var10001: java.util.List = it.getChildBones()
                  if (!this.hasDogTag(var10001)) {
                     var9 = false
                     return@label24
                  }
               }

               var9 = true
            }

            if (var9) {
               var9 = true
               break
            }
         }
      }

      return var9
   }

   private fun renderNativeBoneLifecycleOnly(
      poseStack: PoseStack,
      animatable: Any,
      bones: Iterable<GeoBone>,
      renderType: RenderType?,
      bufferSource: MultiBufferSource,
      buffer: VertexConsumer?,
      isReRender: Boolean,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int
   ) {
      for (GeoBone bone : bones) {
         poseStack.pushPose()
         val var10000: java.lang.String = bone.getName()
         if (StringsKt.endsWith$default(var10000, "_dogTag", false, 2, null)) {
            bone.setHidden(true)
            VehicleDogTagRenderer.INSTANCE.render(poseStack, animatable, bone, bufferSource, packedLight, this.getTextureLocation((T)animatable))
         }

         RenderUtils.prepMatrixForBone(poseStack, bone as CoreGeoBone)
         if (!isReRender) {
            this.applyRenderLayersForBone(
               poseStack, animatable as GeoAnimatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay
            )
         }

         if (!bone.isHidingChildren()) {
            val var10003: java.util.List = bone.getChildBones()
            this.renderNativeBoneLifecycleOnly(
               poseStack, (T)animatable, var10003, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay
            )
         }

         poseStack.popPose()
      }
   }

   public open fun vehicleAxis(entityIn: Any, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      var root: Vec3
      var var10000: VehiclePoseSnapshot
      root = Vec3(0.0, entityIn.getRotateOffsetHeight(), 0.0)
      label33@
      if (!entityIn.getFlightStrategyOwnsAttitudeThisTick() && entityIn.resolveVehiclePoseProvider() != null) {
         if (this.currentChassisPresentation != null) {
            var10000 = this.currentChassisPresentation.getPose()
            if (var10000 != null) {
               break@label33
            }
         }

         var10000 = entityIn.getVehiclePoseSnapshot(partialTicks)
      } else {
         var10000 = null
      }

      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw), root.x.toFloat(), root.y.toFloat(), root.z.toFloat())
      poseStack.rotateAround(
         Axis.XP.rotationDegrees(if (var10000 != null) var10000.getBasePitchDegrees() else entityIn.getPitch(partialTicks)),
         root.x.toFloat(),
         root.y.toFloat(),
         root.z.toFloat()
      )
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(if (var10000 != null) var10000.getBaseRollDegrees() else entityIn.getRoll(partialTicks)),
         root.x.toFloat(),
         root.y.toFloat(),
         root.z.toFloat()
      )
      if (var10000 != null && !var10000.isExtensionIdentity()) {
         poseStack.translate(0.0, var10000.getVerticalOffset(), 0.0)
         poseStack.rotateAround(Axis.XP.rotationDegrees(var10000.getPitchDegrees()), root.x.toFloat(), root.y.toFloat(), root.z.toFloat())
         poseStack.rotateAround(Axis.ZP.rotationDegrees(var10000.getRollDegrees()), root.x.toFloat(), root.y.toFloat(), root.z.toFloat())
      }
   }

   public open fun shouldRender(vehicle: Any, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      if (PilotNoseCamera.hidesAirframe(vehicle)) {
         return false
      } else if (!vehicle.shouldRender(pCamX, pCamY, pCamZ)) {
         return false
      } else if (vehicle.noCulling) {
         return true
      } else {
         var aabb: AABB = vehicle.getBoundingBoxForCulling().inflate(5.0)
         if (aabb.hasNaN() || aabb.getSize() == 0.0) {
            aabb = AABB(vehicle.getX() - 8.0, vehicle.getY() - 6.0, vehicle.getZ() - 8.0, vehicle.getX() + 8.0, vehicle.getY() + 6.0, vehicle.getZ() + 8.0)
         }

         return pCamera.isVisible(aabb)
      }
   }

   public open fun getTextureLocation(animatable: Any): ResourceLocation {
      val aircraft: Boolean = animatable.getVehicleType() === VehicleType.AIRPLANE || animatable.getVehicleType() === VehicleType.HELICOPTER
      val darkWreck: Boolean = animatable.isWreck() && (!aircraft || animatable.getSympatheticDetonated())
      val explicitWreckTexture: ResourceLocation = if (darkWreck && !aircraft) VehicleResource.getDefault(animatable).getModel().getWreckTexture() else null
      var var10000: ResourceLocation = explicitWreckTexture
      if (explicitWreckTexture == null) {
         var10000 = super.m_5478_(animatable)
      }

      if (ClientEventHandler.activeThermalImaging) {
         return SmartTextureBrightener.getSmartBrightenedTexture(var10000, 3.0F)
      } else if (darkWreck && explicitWreckTexture == null) {
         if (animatable.getVehicleType() != VehicleType.AIRPLANE && animatable.getVehicleType() != VehicleType.HELICOPTER) {
            val var9: TextureBrightnessHandler = TextureBrightnessHandler.INSTANCE
            var10000 = var9.getBrightenedTexture(var10000, 0.3F)
         } else if (animatable.getSympatheticDetonated()) {
            val var7: TextureBrightnessHandler = TextureBrightnessHandler.INSTANCE
            var10000 = var7.getBrightenedTexture(var10000, 0.7F)
         } else {
            var10000 = var10000
         }

         return var10000
      } else {
         return var10000
      }
   }

   private data class BackendPass(context: VehicleRenderBackendContext, attempted: Boolean = false, handled: Boolean = false) {
      public final val context: VehicleRenderBackendContext

      public final var attempted: Boolean
         internal set

      public final var handled: Boolean
         internal set

      init {
         this.context = context
         this.attempted = attempted
         this.handled = handled
      }

      public operator fun component1(): VehicleRenderBackendContext {
         return this.context
      }

      public operator fun component2(): Boolean {
         return this.attempted
      }

      public operator fun component3(): Boolean {
         return this.handled
      }

      public fun copy(context: VehicleRenderBackendContext = this.context, attempted: Boolean = this.attempted, handled: Boolean = this.handled): com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer.BackendPass {
         return VehicleRenderer.BackendPass(context, attempted, handled)
      }

      public override fun toString(): String {
         return "BackendPass(context=${this.context}, attempted=${this.attempted}, handled=${this.handled})"
      }

      public override fun hashCode(): Int {
         return (this.context.hashCode() * 31 + java.lang.Boolean.hashCode(this.attempted)) * 31 + java.lang.Boolean.hashCode(this.handled)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleRenderer.BackendPass) {
            return false
         } else {
            val var2: VehicleRenderer.BackendPass = other as VehicleRenderer.BackendPass
            if (!(this.context == (other as VehicleRenderer.BackendPass).context)) {
               return false
            } else if (this.attempted != var2.attempted) {
               return false
            } else {
               return this.handled == var2.handled
            }
         }
      }
   }

   private data class RenderFrame(vehicle: VehicleEntity,
      backendId: ResourceLocation,
      chassisPresentation: VehicleChassisPresentation,
      entityYaw: Float,
      preVehicleAxisPose: Matrix4f,
      preVehicleAxisNormal: Matrix3f
   ) {
      public final val vehicle: VehicleEntity
      public final val backendId: ResourceLocation
      public final val chassisPresentation: VehicleChassisPresentation
      public final val entityYaw: Float
      public final val preVehicleAxisPose: Matrix4f
      public final val preVehicleAxisNormal: Matrix3f

      init {
         this.vehicle = vehicle
         this.backendId = backendId
         this.chassisPresentation = chassisPresentation
         this.entityYaw = entityYaw
         this.preVehicleAxisPose = preVehicleAxisPose
         this.preVehicleAxisNormal = preVehicleAxisNormal
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): ResourceLocation {
         return this.backendId
      }

      public operator fun component3(): VehicleChassisPresentation {
         return this.chassisPresentation
      }

      public operator fun component4(): Float {
         return this.entityYaw
      }

      public operator fun component5(): Matrix4f {
         return this.preVehicleAxisPose
      }

      public operator fun component6(): Matrix3f {
         return this.preVehicleAxisNormal
      }

      public fun copy(
         vehicle: VehicleEntity = this.vehicle,
         backendId: ResourceLocation = this.backendId,
         chassisPresentation: VehicleChassisPresentation = this.chassisPresentation,
         entityYaw: Float = this.entityYaw,
         preVehicleAxisPose: Matrix4f = this.preVehicleAxisPose,
         preVehicleAxisNormal: Matrix3f = this.preVehicleAxisNormal
      ): com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer.RenderFrame {
         return VehicleRenderer.RenderFrame(vehicle, backendId, chassisPresentation, entityYaw, preVehicleAxisPose, preVehicleAxisNormal)
      }

      public override fun toString(): String {
         return "RenderFrame(vehicle=${this.vehicle}, backendId=${this.backendId}, chassisPresentation=${this.chassisPresentation}, entityYaw=${this.entityYaw}, preVehicleAxisPose=${this.preVehicleAxisPose}, preVehicleAxisNormal=${this.preVehicleAxisNormal})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((this.vehicle.hashCode() * 31 + this.backendId.hashCode()) * 31 + this.chassisPresentation.hashCode()) * 31
                              + java.lang.Float.hashCode(this.entityYaw)
                        )
                        * 31
                     + this.preVehicleAxisPose.hashCode()
               )
               * 31
            + this.preVehicleAxisNormal.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleRenderer.RenderFrame) {
            return false
         } else {
            val var2: VehicleRenderer.RenderFrame = other as VehicleRenderer.RenderFrame
            if (!(this.vehicle == (other as VehicleRenderer.RenderFrame).vehicle)) {
               return false
            } else if (!(this.backendId == var2.backendId)) {
               return false
            } else if (!(this.chassisPresentation == var2.chassisPresentation)) {
               return false
            } else if (java.lang.Float.compare(this.entityYaw, var2.entityYaw) != 0) {
               return false
            } else if (!(this.preVehicleAxisPose == var2.preVehicleAxisPose)) {
               return false
            } else {
               return this.preVehicleAxisNormal == var2.preVehicleAxisNormal
            }
         }
      }
   }
}
