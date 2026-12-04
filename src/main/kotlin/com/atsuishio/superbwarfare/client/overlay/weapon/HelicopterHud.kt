package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.gui.overlay.ForgeGui

@OnlyIn(Dist.CLIENT)
public object HelicopterHud {
   public const val ID: String = "@Helicopter"
   private final val HELI_BASE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_base.png")
   private final val ROLL_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png")
   public final val HELI_POWER_RULER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power_ruler.png")
   public final val HELI_POWER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_power.png")
   private final val HELI_VY_MOVE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_vy_move.png")
   private final val SPEED_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/speed_frame.png")
   private final val CROSSHAIR_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/crosshair_ind.png")
   private final val HELI_DRIVER_ANGLE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/heli_driver_angle.png")
   private final val LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/land/line.png")
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   public final val CROSSHAIR_3P: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera_2.png")
   public final val RING: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/rex_circle.png")
   public final val BLOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/misc/block_white.png")
   private final var scopeScale: Float = 1.0F
   private final var lerpVy: Float = 1.0F
   private final var lerpPower: Float
   private final var mouseX: Float
   private final var mouseY: Float

   public fun render(vehicle: VehicleEntity, player: Player, gui: ForgeGui, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      val mc: Minecraft = gui.getMinecraft()
      val poseStack: PoseStack = guiGraphics.pose()
      val data: GunData = vehicle.getGunData(vehicle.getSeatIndex(player as Entity))
      if (data == null) {
         scopeScale = 0.7F
      } else {
         val color: Int = vehicle.getHudColor()
         if (AircraftArmamentClient.isSightActive(vehicle)) {
            val var14: Font = mc.font
            VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, data, var14, screenWidth, screenHeight, color)
         } else {
            if (vehicle.getSeatIndex(player as Entity) == vehicle.computed().getTurretControllerIndex()
               && vehicle.hasTurret()
               && ClientEventHandler.zoomVehicle) {
               val var10003: GunData = vehicle.getGunData(player as Entity)
               var var10004: Font = mc.font
               VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, var10003, var10004, screenWidth, screenHeight, color)
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader(HelicopterHud::render$lambda$0)
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               RenderHelper.blit(
                  poseStack,
                  COMPASS,
                  screenWidth.toFloat() / 2.toFloat() - 128.toFloat(),
                  10.0F,
                  128.toFloat() - 1.4222223F * VehicleVecUtils.getYRotFromVector.toFloat()(Vec3(mc.gameRenderer.getMainCamera().getLookVector())),
                  0.0F,
                  256.0F,
                  16.0F,
                  512.0F,
                  16.0F,
                  color
               )
               RenderHelper.blit(poseStack, ROLL_IND, screenWidth.toFloat() / 2.0F - 8.toFloat(), 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color)
               RenderHelper.blit(
                  poseStack, LINE, screenWidth.toFloat() / 2.0F - 64.toFloat(), (screenHeight - 56).toFloat(), 0.0F, 0.0F, 128.0F, 1.0F, 128.0F, 1.0F, color
               )
               guiGraphics.drawString(
                  mc.font,
                  Component.literal(FormatTool.format0D(vehicle.getAbsoluteSpeed() * 72.toDouble(), " km/h")) as Component,
                  screenWidth / 2 + 160,
                  screenHeight / 2 - 48,
                  color,
                  false
               )
               guiGraphics.drawString(
                  Minecraft.getInstance().font,
                  Component.literal(FormatTool.format0D(vehicle.getY(), " m")) as Component,
                  screenWidth / 2 + 160,
                  screenHeight / 2 - 39,
                  color,
                  false
               )
               var10004 = mc.font
               VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var10004)
            }
         }
      }
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }
}
