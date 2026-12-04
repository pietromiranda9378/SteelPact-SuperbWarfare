package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.VehicleCcipPresentation
import com.atsuishio.superbwarfare.client.overlay.AircraftHudRouting
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Math

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object OldAircraftHud {
   public const val ID: String = "@OldAircraft"
   private final var lerpVy: Float = 1.0F
   private final var diffY: Float
   private final var diffX: Float

   public final var bombHitPosX: Double
      internal set

   public final var bombHitPosY: Double
      internal set

   private final val BOMB_SCOPE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope.png")
   private final val BOMB_SCOPE_PITCH: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope_pitch.png")
   private final val HUD_BASE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/old_aircraft_gun.png")
   private final val CROSSHAIR_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png")
   private final val BOMB_RING: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png")
   private final var mouseX: Float
   private final var mouseY: Float
   private final var dis: Double = 512.0

   @SubscribeEvent
   public fun onOldAircraftHudClientTick(event: ClientTickEvent) {
      if (event.phase != Phase.START) {
         val var10000: LocalPlayer = MinecraftUtil.getLocalPlayer()
         if (var10000 != null) {
            val vehicle: Entity = var10000.getVehicle()
            if (vehicle is VehicleEntity) {
               if ((vehicle as VehicleEntity).computed().getHudType() == "@OldAircraft") {
                  if (!(vehicle as VehicleEntity).isFixedWingFlightVehicle() && (vehicle as VehicleEntity).getVehicleType() != VehicleType.AIRPLANE) {
                     val shootPos: Vec3 = (vehicle as VehicleEntity).getShootPosForHud(var10000 as Entity, 1.0F)
                     dis = shootPos.distanceTo(
                        var10000.level()
                           .clip(
                              ClipContext(
                                 shootPos,
                                 shootPos.add((vehicle as VehicleEntity).getShootDirectionForHud(var10000 as Entity, 1.0F).scale(512.0)),
                                 Block.VISUAL,
                                 Fluid.NONE,
                                 var10000 as Entity
                              )
                           )
                           .getLocation()
                     )
                     val lookingEntity: Entity = (vehicle as VehicleEntity).getPlayerLookAtEntityOnVehicle(var10000 as Entity, 512.0, 1.0F)
                     if (lookingEntity != null) {
                        dis = shootPos.distanceTo(lookingEntity.position())
                     }
                  }
               }
            }
         }
      }
   }

   public fun render(vehicle: VehicleEntity, player: Player, gui: ForgeGui, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (player === vehicle.getFirstPassenger()) {
         if (!vehicle.isFixedWingFlightVehicle() && vehicle.getVehicleType() != VehicleType.AIRPLANE) {
            val cameraPos: Vec3 = MinecraftUtil.getMc().gameRenderer.getMainCamera().getPosition()
            val poseStack: PoseStack = guiGraphics.pose()
            val var10000: GunData = vehicle.getGunData(player as Entity)
            if (var10000 != null) {
               poseStack.pushPose()
               val bomb: Boolean = var10000.get(GunProp.CROSSHAIR) == "@AirBomb"
               val color: Int = vehicle.getHudColor()
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader(OldAircraftHud::render$lambda$0)
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               lerpVy = Mth.lerp.toFloat()((0.021F * partialTick).toDouble(), lerpVy.toDouble(), vehicle.getDeltaMovement().y() * 20.toDouble())
               diffY = Mth.lerp.toFloat()(partialTick.toDouble(), diffY.toDouble(), ClientMouseHandler.lerpSpeedX)
               diffX = Mth.lerp.toFloat()(partialTick.toDouble(), diffX.toDouble(), ClientMouseHandler.lerpSpeedY)
               val shootPos: Vec3 = vehicle.getShootPosForHud(player as Entity, partialTick)
               val pos: Vec3 = cameraPos.add(vehicle.getViewVector(partialTick).scale(512.0))
               var posCross: Vec3 = shootPos.add(vehicle.getShootDirectionForHud(player as Entity, partialTick).scale(dis))
               if (bomb) {
                  val p: Vec3 = ClientEventHandler.bombHitPosO
                  val pCross: Vec3 = ClientEventHandler.bombHitPos
                  posCross = Vec3(
                     Mth.lerp(partialTick.toDouble(), ClientEventHandler.bombHitPosO.x, ClientEventHandler.bombHitPos.x),
                     Mth.lerp(partialTick.toDouble(), p.y, pCross.y),
                     Mth.lerp(partialTick.toDouble(), p.z, pCross.z)
                  )
               }

               val var27: Vec3 = VectorToolKt.worldToScreen(pos)
               val var28: Vec3 = VectorToolKt.worldToScreen(posCross)
               if (bomb && VehicleCcipPresentation.impactIndicatorsEnabled() && ClientEventHandler.zoomVehicle) {
                  if (VectorToolKt.canSee(posCross)) {
                     val var31: Float = Math.min(screenWidth, screenHeight)
                     val var33: Float = Math.min(screenWidth.toFloat() / var31, screenHeight.toFloat() / var31)
                     val var35: Int = Mth.floor(var31 * var33)
                     val var36: Int = Mth.floor(var31 * var33)
                     val var38: Float = screenWidth.toFloat() / 2
                     val var39: Float = screenHeight.toFloat() / 2
                     poseStack.pushPose()
                     poseStack.translate(var38, var39, 0.0F)
                     guiGraphics.drawString(MinecraftUtil.getMc().font, vehicle.thirdPersonAmmoComponent(var10000, player), 25, -11, 1, false)
                     poseStack.popPose()
                     RenderHelper.preciseBlit(
                        guiGraphics,
                        BOMB_SCOPE,
                        var38 - 1.5F * var35.toFloat(),
                        var39 - 1.5F * var36.toFloat(),
                        0.0F,
                        0.0F,
                        (3 * var35).toFloat(),
                        (3 * var36).toFloat(),
                        (3 * var35).toFloat(),
                        (3 * var36).toFloat()
                     )
                     poseStack.pushPose()
                     poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var38, var39, 0.0F)
                     RenderHelper.preciseBlit(
                        guiGraphics,
                        BOMB_SCOPE_PITCH,
                        var38 - 1.5F * var35.toFloat(),
                        var39 - 1.5F * var36.toFloat() - 4.toFloat() * vehicle.getPitch(partialTick),
                        0.0F,
                        0.0F,
                        (3 * var35).toFloat(),
                        (3 * var36).toFloat(),
                        (3 * var35).toFloat(),
                        (3 * var36).toFloat()
                     )
                     VehicleHudOverlay.renderKillIndicatorDynamic(
                        guiGraphics,
                        var38 - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                        var39 - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                     )
                     poseStack.popPose()
                     return
                  }
               }

               poseStack.pushPose()
               if ((MinecraftUtil.getMc().options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) && VectorToolKt.canSee(pos)) {
                  val var29: Float = var27.x.toFloat()
                  val y: Float = var27.y.toFloat()
                  RenderSystem.disableDepthTest()
                  RenderSystem.depthMask(false)
                  RenderSystem.enableBlend()
                  RenderSystem.setShader(OldAircraftHud::render$lambda$1)
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                  RenderHelper.blit(poseStack, HUD_BASE, var29 - 24.toFloat(), y - 18.toFloat(), 0.0F, 0.0F, 48.0F, 48.0F, 48.0F, 48.0F, color)
                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics,
                     var29 - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                     y - 1.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                  )
               }

               poseStack.pushPose()
               if (!AircraftHudRouting.INSTANCE.isAircraft(vehicle) && (!bomb || VehicleCcipPresentation.impactIndicatorsEnabled())) {
                  if (VectorToolKt.canSee(posCross)) {
                     val var30: Float = var28.x.toFloat()
                     val var32: Float = var28.y.toFloat()
                     var var34: Float = var30
                     var yCross: Float = var32
                     if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                        bombHitPosX = Mth.lerp(0.25 * partialTick.toDouble(), bombHitPosX, var30.toDouble())
                        bombHitPosY = Mth.lerp(0.25 * partialTick.toDouble(), bombHitPosY, var32.toDouble())
                        var34 = bombHitPosX.toFloat()
                        yCross = bombHitPosY.toFloat()
                     }

                     if (MinecraftUtil.getMc().options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                        var var37: ResourceLocation = CROSSHAIR_3P
                        var size: Float = 16.0F
                        if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                           var37 = BOMB_RING
                           size = 24.0F
                        } else {
                           mouseX = Mth.lerp(0.1F * partialTick, mouseX, ClientMouseHandler.lerpSpeedX.toFloat())
                           mouseY = Mth.lerp(0.1F * partialTick, mouseY, ClientMouseHandler.lerpSpeedY.toFloat())
                           RenderHelper.preciseBlit(
                              guiGraphics, BOMB_RING, var34 - 8.toFloat() + mouseX, yCross - 8.toFloat() + mouseY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F
                           )
                        }

                        poseStack.pushPose()
                        poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), var34, yCross, 0.0F)
                        poseStack.pushPose()
                        poseStack.translate(var34, yCross, 0.0F)
                        poseStack.scale(0.75F, 0.75F, 1.0F)
                        guiGraphics.drawString(
                           MinecraftUtil.getMc().font,
                           vehicle.thirdPersonAmmoComponent(var10000, player),
                           25,
                           -9,
                           Mth.hsvToRgb(0.0F, vehicle.getWeaponHeat(player as LivingEntity).toFloat() / 100.0F, 1.0F),
                           false
                        )
                        if (vehicle.hasDecoy()) {
                           if (vehicle.getDecoyReady()) {
                              guiGraphics.drawString(
                                 Minecraft.getInstance().font,
                                 Component.translatable("tips.superbwarfare.flare.ready")
                                    .append(Component.literal(" [${ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()}]") as Component) as Component,
                                 25,
                                 1,
                                 -1,
                                 false
                              )
                           } else {
                              guiGraphics.drawString(
                                 Minecraft.getInstance().font,
                                 Component.translatable("tips.superbwarfare.flare.reloading") as Component,
                                 25,
                                 1,
                                 16711680,
                                 false
                              )
                           }
                        }

                        poseStack.popPose()
                        if (var10000.get(GunProp.CROSSHAIR) == "@AirBomb") {
                           RenderHelper.preciseBlit(guiGraphics, var37, var34 - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size)
                        } else {
                           RenderHelper.preciseBlit(guiGraphics, var37, var34 - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size)
                        }

                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           guiGraphics,
                           var34 - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                           yCross - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                        )
                        poseStack.popPose()
                     }
                  }
               }

               poseStack.popPose()
               poseStack.popPose()
            }
         } else {
            AircraftHud.INSTANCE.render(vehicle, player, gui, guiGraphics, partialTick, screenWidth, screenHeight)
         }
      }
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
