package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.layer.vehicle.DroneLayer
import com.atsuishio.superbwarfare.client.model.entity.DroneModel
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import kotlin.jvm.functions.Function1
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.renderer.GeoEntityRenderer
import software.bernie.geckolib.renderer.GeoRenderer

public class DroneRenderer(renderManager: Context) : GeoEntityRenderer(renderManager, DroneModel()) {
   private final var entityNameCache: String = ""
   private final var entityCache: Entity?
   private final var attachedTick: Int = Integer.MAX_VALUE

   init {
      this.addRenderLayer(DroneLayer(this as GeoRenderer<DroneEntity>))
      this.f_114477_ = 0.2F
   }

   public open fun getRenderType(animatable: DroneEntity, texture: ResourceLocation?, bufferSource: MultiBufferSource?, partialTick: Float): RenderType {
      val var10000: RenderType = RenderType.entityTranslucent(this.m_5478_(animatable))
      return var10000
   }

   public open fun render(entityIn: DroneEntity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      poseStack.pushPose()
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityIn.getYaw(partialTicks)))
      poseStack.mulPose(Axis.XP.rotationDegrees(entityIn.getBodyPitch(partialTicks)))
      poseStack.mulPose(Axis.ZP.rotationDegrees(entityIn.getRoll(partialTicks)))
      super.m_7392_(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
      var flag: Boolean = true
      val player: LocalPlayer = MinecraftUtil.getLocalPlayer()
      if (player != null
         && (
            MinecraftUtil.getMc().options.getCameraType() === CameraType.FIRST_PERSON
               || MinecraftUtil.getMc().options.getCameraType() === CameraType.THIRD_PERSON_BACK
         )) {
         val stack: ItemStack = player.getMainHandItem()
         val tag: CompoundTag = stack.getTag()
         if (tag != null
            && stack.is(ModItems.MONITOR.get() as Item)
            && tag.getBoolean("Using")
            && tag.getBoolean("Linked")
            && entityIn.getUUID().toString() == tag.getString("LinkedDrone")) {
            flag = false
         }
      }

      if (flag) {
         this.renderAttachments(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn)
      }

      poseStack.popPose()
   }

   private fun renderAttachments(entity: DroneEntity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val data: SynchedEntityData = entity.getEntityData()
      val attached: java.lang.String = data.get(DroneEntity.DISPLAY_ENTITY) as java.lang.String
      if (attached.length() != 0) {
         val var23: Entity
         if (this.entityNameCache == attached && this.entityCache != null) {
            var23 = this.entityCache
         } else {
            var23 = EntityType.byString(attached).map(DroneRenderer::renderAttachments$lambda$1).orElse(null)
            if (var23 == null) {
               return
            }

            val displayData: CompoundTag = data.get(DroneEntity.DISPLAY_ENTITY_TAG) as CompoundTag
            if (!displayData.isEmpty()) {
               var23.load(displayData)
            }

            this.entityNameCache = attached
            this.entityCache = var23
            this.attachedTick = entity.tickCount
         }

         val var24: java.util.List = data.get(DroneEntity.DISPLAY_DATA) as java.util.List
         var23.tickCount = if ((var24.get(11) as java.lang.Number).floatValue() >= 0.0F)
            (int)(var24.get(11) as java.lang.Number).floatValue()
            else
            entity.tickCount - this.attachedTick
         val scale: FloatArray = new float[]{
            (var24.get(0) as java.lang.Number).floatValue(), (var24.get(1) as java.lang.Number).floatValue(), (var24.get(2) as java.lang.Number).floatValue()
         }
         val var25: FloatArray = new float[]{
            (var24.get(3) as java.lang.Number).floatValue(), (var24.get(4) as java.lang.Number).floatValue(), (var24.get(5) as java.lang.Number).floatValue()
         }
         val var26: FloatArray = new float[]{
            (var24.get(6) as java.lang.Number).floatValue(), (var24.get(7) as java.lang.Number).floatValue(), (var24.get(8) as java.lang.Number).floatValue()
         }
         val var27: java.lang.Float = var24.get(9) as java.lang.Float
         val yLength: java.lang.Float = var24.get(10) as java.lang.Float
         var i: Int = 0

         for (int var17 = entity.getAmmo(); i < var17; i++) {
            var var28: Float
            var var29: Float
            label65: {
               val var10000: Int = data.get(DroneEntity.MAX_AMMO) as Int
               if (var10000 != null) {
                  if (var10000 == 1) {
                     var28 = 0.0F
                     var29 = 0.0F
                     break label65
                  }
               }

               var28 = var27 / 2 * (if (i % 2 == 0) 1 else -1)
               val var30: Int = (data.get(DroneEntity.MAX_AMMO) as java.lang.Number).intValue() / 2
               val row: Int = i / 2
               if (var30 < 2) {
                  var29 = 0.0F
               } else {
                  var29 = -yLength / 2 + yLength / var30 * row
               }
            }

            poseStack.pushPose()
            poseStack.translate(var28 + var25[0], var25[1], var29 + var25[2])
            poseStack.scale(scale[0], scale[1], scale[2])
            poseStack.mulPose(Axis.YP.rotationDegrees(var26[2]))
            poseStack.mulPose(Axis.XP.rotationDegrees(var26[0]))
            poseStack.mulPose(Axis.ZP.rotationDegrees(var26[1]))
            this.f_114476_.render(var23, 0.0, 0.0, 0.0, entityYaw, partialTicks, poseStack, buffer, packedLight)
            poseStack.popPose()
         }
      }
   }

   @JvmStatic
   fun `renderAttachments$lambda$0`(`$entity`: DroneEntity, type: EntityType): Entity {
      return type.create(`$entity`.level())
   }

   @JvmStatic
   fun `renderAttachments$lambda$1`(`$tmp0`: Function1, p0: Any): Entity {
      return `$tmp0`.invoke(p0) as Entity
   }
}
