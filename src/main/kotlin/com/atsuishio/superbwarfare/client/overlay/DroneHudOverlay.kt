package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object DroneHudOverlay : CommonOverlay("drone_hud") {
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame.png")
   private final val CROSSHAIR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png")
   private final val DRONE_FOV: ResourceLocation = Mod.Companion.loc("textures/overlay/drone/drone_fov.png")
   private final val DRONE_FOV_MOVE: ResourceLocation = Mod.Companion.loc("textures/overlay/drone/drone_fov_move.png")
   private final val INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/spyglass/indicator.png")

   public final val maxDistance: Int
      public final get() {
         val var10000: ClientPacketListener = MinecraftUtil.getMc().getConnection()
         return (if (var10000 != null) var10000.serverSimulationDistance else 16) * 16
      }


   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
      val stack: ItemStack = `$this$render`.getPlayer().getMainHandItem()
      poseStack.pushPose()
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.setShader(DroneHudOverlay::render$lambda$0)
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      val firstPerson: Boolean = Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON
         || Minecraft.getInstance().options.getCameraType() === CameraType.THIRD_PERSON_BACK
      if (stack.is(ModItems.MONITOR.get() as Item) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
         if (firstPerson) {
            `$this$render`.getGuiGraphics()
               .blit(CROSSHAIR, `$this$render`.getScreenWidth() / 2 - 16, `$this$render`.getScreenHeight() / 2 - 16, 0.0F, 0.0F, 32, 32, 32, 32)
            `$this$render`.getGuiGraphics()
               .blit(DRONE_FOV, `$this$render`.getScreenWidth() / 2 + 100, `$this$render`.getScreenHeight() / 2 - 64, 0.0F, 0.0F, 64, 129, 64, 129)
            RenderHelper.preciseBlit(
               `$this$render`.getGuiGraphics(),
               DRONE_FOV_MOVE,
               (float)`$this$render`.getScreenWidth() / 2.toFloat() + 100.toFloat(),
               (float)((double)((float)`$this$render`.getScreenHeight() / 2.0F - 64.toFloat()) - (ClientEventHandler.droneFovLerp - 1.toDouble()) * 23.8),
               0.0F,
               0.0F,
               64.0F,
               129.0F,
               64.0F,
               129.0F
            )
            `$this$render`.getGuiGraphics()
               .drawString(
                  `$this$render`.getMc().font,
                  Component.literal(FormatTool.format1D(ClientEventHandler.droneFovLerp, "x")) as Component,
                  `$this$render`.getScreenWidth() / 2 + 144,
                  `$this$render`.getScreenHeight() / 2 + 56 - (int)((ClientEventHandler.droneFovLerp - 1.toDouble()) * 23.8),
                  -1,
                  false
               )
            var var10000: Level = `$this$render`.getPlayer().level()
            val var10001: java.lang.String = stack.getOrCreateTag().getString("LinkedDrone")
            val team: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
            if (team != null) {
               var pos: Boolean = false
               val point: Double = `$this$render`.getPlayer().position().subtract(team.position()).horizontalDistance()
               val targetY: Double = `$this$render`.getCameraPos()
                  .distanceTo(
                     team.level()
                        .clip(
                           ClipContext(
                              `$this$render`.getCameraPos(),
                              `$this$render`.getCameraPos().add(team.getViewVector(1.0F).scale(512.0)),
                              Block.OUTLINE,
                              Fluid.NONE,
                              team
                           )
                        )
                        .getLocation()
                  )
               var targetZ: Double = 0.0
               val posx: Entity = TraceTool.droneFindLookingEntity(team, `$this$render`.getCameraPos(), 512.0, `$this$render`.getPartialTick())
               if (posx != null) {
                  pos = true
                  targetZ = team.distanceTo(posx)
               }

               var tags: Int = -1
               if (point > this.getMaxDistance() - 48) {
                  `$this$render`.getGuiGraphics()
                     .drawString(
                        `$this$render`.getMc().font,
                        Component.translatable("tips.superbwarfare.drone.warning") as Component,
                        `$this$render`.getScreenWidth() / 2 - 18,
                        `$this$render`.getScreenHeight() / 2 - 47,
                        -65536,
                        false
                     )
                  tags = -65536
               }

               val var48: GuiGraphics = `$this$render`.getGuiGraphics()
               val var55: Font = `$this$render`.getMc().font
               var var10002: MutableComponent = Component.translatable("tips.superbwarfare.drone.distance")
               var var10003: MutableComponent = Component.literal(FormatTool.format1D(point, "m"))
               var48.drawString(
                  var55,
                  MinecraftUtil.plus(var10002, var10003 as Component) as Component,
                  `$this$render`.getScreenWidth() / 2 + 10,
                  `$this$render`.getScreenHeight() / 2 + 33,
                  tags,
                  false
               )
               val var49: GuiGraphics = `$this$render`.getGuiGraphics()
               val var56: Font = `$this$render`.getMc().font
               var10002 = Component.translatable("tips.superbwarfare.drone.health")
               var10003 = Component.literal(
                  "${FormatTool.format1D$default(team.getHealth().toDouble(), null, 2, null)} / ${FormatTool.format1D$default(
                     team.getMaxHealth().toDouble(), null, 2, null
                  )}"
               )
               var49.drawString(
                  var56,
                  MinecraftUtil.plus(var10002, var10003 as Component) as Component,
                  `$this$render`.getScreenWidth() / 2 - 77,
                  `$this$render`.getScreenHeight() / 2 + 33,
                  -1,
                  false
               )
               if (!team.getEntityData().get(DroneEntity.IS_KAMIKAZE) as java.lang.Boolean) {
                  val var50: GuiGraphics = `$this$render`.getGuiGraphics()
                  val var57: Font = `$this$render`.getMc().font
                  var10002 = Component.translatable("tips.superbwarfare.drone.ammo")
                  var10003 = Component.literal("${team.getAmmo()} / ${team.getEntityData().get(DroneEntity.MAX_AMMO)}")
                  var50.drawString(
                     var57,
                     MinecraftUtil.plus(var10002, var10003 as Component) as Component,
                     `$this$render`.getScreenWidth() / 2 + 12,
                     `$this$render`.getScreenHeight() / 2 - 37,
                     -1,
                     false
                  )
               } else {
                  `$this$render`.getGuiGraphics()
                     .drawString(
                        `$this$render`.getMc().font,
                        Component.translatable("tips.superbwarfare.drone.kamikaze") as Component,
                        `$this$render`.getScreenWidth() / 2 + 12,
                        `$this$render`.getScreenHeight() / 2 - 37,
                        -65536,
                        false
                     )
               }

               if (pos) {
                  val var51: GuiGraphics = `$this$render`.getGuiGraphics()
                  val var58: Font = `$this$render`.getMc().font
                  var10002 = Component.translatable("tips.superbwarfare.drone.range")
                  val var64: java.lang.String = FormatTool.format1D(targetZ, "m ")
                  var51.drawString(
                     var58,
                     var10002.append(Component.literal("$var64${posx.getDisplayName().getString()}") as Component) as Component,
                     `$this$render`.getScreenWidth() / 2 + 12,
                     `$this$render`.getScreenHeight() / 2 - 28,
                     tags,
                     false
                  )
               } else if (targetY > 500.0) {
                  `$this$render`.getGuiGraphics()
                     .drawString(
                        `$this$render`.getMc().font,
                        Component.translatable("tips.superbwarfare.drone.range").append(Component.literal("---m") as Component) as Component,
                        `$this$render`.getScreenWidth() / 2 + 12,
                        `$this$render`.getScreenHeight() / 2 - 28,
                        tags,
                        false
                     )
               } else {
                  `$this$render`.getGuiGraphics()
                     .drawString(
                        `$this$render`.getMc().font,
                        Component.translatable("tips.superbwarfare.drone.range").append(Component.literal(FormatTool.format1D(targetY, "m")) as Component) as Component,
                        `$this$render`.getScreenWidth() / 2 + 12,
                        `$this$render`.getScreenHeight() / 2 - 28,
                        tags,
                        false
                     )
               }

               for (Entity e : SeekTool.seekLivingEntities(entity, 256.0, 30.0)) {
                  val posF: Vec3 = VectorToolKt.worldToScreen(
                     Vec3(
                        Mth.lerp((double)`$this$render`.getPartialTick(), tag.xo, tag.getX()),
                        Mth.lerp((double)`$this$render`.getPartialTick(), tag.yo + tag.getEyeHeight().toDouble(), tag.getEyeY()),
                        Mth.lerp((double)`$this$render`.getPartialTick(), tag.zo, tag.getZ())
                     )
                  )
                  poseStack.pushPose()
                  RenderHelper.blit(poseStack, FRAME, posF.x.toFloat() - 12.toFloat(), posF.y.toFloat() - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                  poseStack.popPose()
               }
            }

            val var26: ItemStack = `$this$render`.getPlayer().getOffhandItem()
            if (MinecraftUtil.is(var26, ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR)) {
               val xf: BlockPos = FiringParametersItemKt.getFiringParameters(var26).pos()
               val var32: Double = xf.getX()
               val var34: Double = xf.getY()
               val var35: Double = xf.getZ()
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader(DroneHudOverlay::render$lambda$1)
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               val var36: Vec3 = Vec3(var32, var34, var35)
               if (VectorToolKt.canSee(var36)) {
                  val var37: Vec3 = VectorToolKt.worldToScreen(var36)
                  val var39: Float = var37.x.toFloat()
                  val var41: Float = var37.y.toFloat()
                  RenderHelper.preciseBlit(
                     `$this$render`.getGuiGraphics(),
                     INDICATOR,
                     Mth.clamp(var39 - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenWidth() - 12)),
                     Mth.clamp(var41 - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenHeight() - 12)),
                     0.0F,
                     0.0F,
                     12.0F,
                     12.0F,
                     12.0F,
                     12.0F
                  )
               }

               if (var26.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                  val var38: ListTag = var26.getOrCreateTag().getList("Cannons", 10)
                  var var40: Int = 0

                  for (int var42 = ((java.util.Collection)tags).size(); m < var42; m++) {
                     val var43: CompoundTag = var38.getCompound(var40)
                     var10000 = `$this$render`.getPlayer().level()
                     val var44: Entity = EntityFindUtil.findEntity(var10000, var43.getString("UUID"))
                     if (var44 != null) {
                        val var53: Vec3 = var44.position()
                        if (VectorToolKt.canSee(var53)) {
                           val var46: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(var44, `$this$render`.getPartialTick()))
                           val var47: Float = var46.x.toFloat()
                           val yf: Float = var46.y.toFloat()
                           RenderHelper.preciseBlit(
                              `$this$render`.getGuiGraphics(),
                              IFFOverlay.INSTANCE.getFRIENDLY_ARTILLERY(),
                              Mth.clamp(var47 - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenWidth() - 12)),
                              Mth.clamp(yf - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenHeight() - 12)),
                              0.0F,
                              0.0F,
                              12.0F,
                              12.0F,
                              12.0F,
                              12.0F
                           )
                        }
                     }
                  }
               }
            }
         } else {
            val var54: Vec3 = `$this$render`.getPlayer().position()
            if (VectorToolKt.canSee(var54)) {
               var var25: Entity = `$this$render`.getPlayer() as Entity
               if (`$this$render`.getPlayer().getVehicle() != null) {
                  var25 = `$this$render`.getPlayer().getVehicle()
               }

               val var30: Vec3 = VectorToolKt.worldToScreen(VectorTool.lerpGetEntityBoundingBoxCenter(var25, `$this$render`.getPartialTick()))
               val var31: Float = var30.x.toFloat()
               val var33: Float = var30.y.toFloat()
               RenderHelper.preciseBlit(
                  `$this$render`.getGuiGraphics(),
                  IFFOverlay.INSTANCE.getFRIENDLY_INDICATOR(),
                  Mth.clamp(var31 - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenWidth() - 12)),
                  Mth.clamp(var33 - 6.toFloat(), 0.0F, (float)(`$this$render`.getScreenHeight() - 12)),
                  0.0F,
                  0.0F,
                  12.0F,
                  12.0F,
                  12.0F,
                  12.0F
               )
            }
         }
      }

      RenderSystem.depthMask(true)
      RenderSystem.defaultBlendFunc()
      RenderSystem.enableDepthTest()
      RenderSystem.disableBlend()
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
      poseStack.popPose()
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }

   @JvmStatic
   fun `render$lambda$1`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }
}
