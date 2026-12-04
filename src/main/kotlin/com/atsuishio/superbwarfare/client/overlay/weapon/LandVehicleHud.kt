package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout.ScaledZone
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import kotlin.enums.EnumEntries
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.gui.overlay.ForgeGui
import org.joml.Math

@OnlyIn(Dist.CLIENT)
public object LandVehicleHud {
   public const val ID: String = "@Land"
   private final val COMPASS: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/compass.png")
   private final val ROLL_IND: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/helicopter/roll_ind.png")

   public final var lerpRecoil: Float
      internal set

   public fun render(vehicle: VehicleEntity, player: Player, gui: ForgeGui, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      val mc: Minecraft = gui.getMinecraft()
      if (vehicle.getSeatIndex(player as Entity) == vehicle.computed().getTurretControllerIndex()) {
         val poseStack: PoseStack = guiGraphics.pose()
         val color: Int = vehicle.getHudColor()
         poseStack.pushPose()
         val recoil: Float = Mth.lerp(partialTick, vehicle.getRecoilShakeO().toFloat(), vehicle.getRecoilShake().toFloat())
         lerpRecoil = Mth.lerp(0.1F * partialTick, lerpRecoil, recoil * (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())))
         poseStack.translate(lerpRecoil * 6.toFloat() + screenWidth.toFloat() * 0.025F * recoil, recoil * 3.toFloat() + screenHeight.toFloat() * 0.025F * recoil, 0.0F)
         poseStack.scale(1.toFloat() - recoil * 0.05F, 1.toFloat() - recoil * 0.05F, 1.0F)
         poseStack.rotateAround(
            Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 2.5F * lerpRecoil), screenWidth.toFloat() / 2.0F, screenHeight.toFloat() / 2.0F, 0.0F
         )
         RenderSystem.disableDepthTest()
         RenderSystem.depthMask(false)
         RenderSystem.enableBlend()
         RenderSystem.setShader(LandVehicleHud::render$lambda$0)
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         if (Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
            RenderHelper.blit(
               poseStack,
               COMPASS,
               screenWidth.toFloat() / 2.toFloat() - 128.toFloat(),
               10.0F,
               128.toFloat() + 1.4222223F * player.getYRot(),
               0.0F,
               256.0F,
               16.0F,
               512.0F,
               16.0F,
               color
            )
            RenderHelper.blit(poseStack, ROLL_IND, screenWidth.toFloat() / 2.0F - 8.toFloat(), 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color)
            val decoyZone: VehicleHudLayout.ScaledZone = VehicleHudLayout.scaled(screenWidth, screenHeight, mc.font.lineHeight).element("decoy")
            val var10004: Font = mc.font
            VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, var10004)
            if (vehicle.hasDecoy() && player === vehicle.getFirstPassenger()) {
               if (vehicle.getDecoyReady()) {
                  val prompt: java.lang.String = Component.translatable("tips.superbwarfare.smoke.ready")
                     .append(Component.literal(" [${ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()}]") as Component)
                     .getString()
                  val var10002: Font = mc.font
                  this.drawBoundedText(
                     guiGraphics, var10002, prompt, decoyZone, decoyZone.centerX, decoyZone.centerY, color, LandVehicleHud.TextAlignment.CENTER, false
                  )
               } else {
                  val var15: java.lang.String = Component.translatable("tips.superbwarfare.smoke.reloading").getString()
                  val var16: Font = mc.font
                  this.drawBoundedText(
                     guiGraphics, var16, var15, decoyZone, decoyZone.centerX, decoyZone.centerY, 16711680, LandVehicleHud.TextAlignment.CENTER, false
                  )
               }
            }
         }

         poseStack.popPose()
      }
   }

   private fun drawBoundedText(
      guiGraphics: GuiGraphics,
      font: Font,
      text: String,
      zone: ScaledZone,
      anchorX: Int,
      y: Int,
      color: Int,
      alignment: com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud.TextAlignment,
      shadow: Boolean = true
   ) {
      val boundedWidth: Int = RangesKt.coerceAtLeast(zone.maxTextWidth, 1)
      val var10000: java.lang.String = if (font.width(text) <= boundedWidth)
         text
         else
         "${font.plainSubstrByWidth(text, RangesKt.coerceAtLeast(boundedWidth - font.width("…"), 0))}…"
      val var16: Int = font.width(var10000)
      var var18: Int
      switch (LandVehicleHud.WhenMappings.$EnumSwitchMapping$0[alignment.ordinal()]) {
         case 1:
            var18 = 0
            break
         case 2:
            var18 = -var16 / 2
            break
         case 3:
            var18 = -var16
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      val boundedY: Int = RangesKt.coerceIn(y, zone.top, java.lang.Math.max(zone.top, zone.bottom - font.lineHeight))
      val pose: PoseStack = guiGraphics.pose()
      pose.pushPose()
      pose.translate(anchorX.toFloat(), boundedY.toFloat(), 0.0F)
      guiGraphics.drawString(font, var10000, var18, 0, color, shadow)
      pose.popPose()
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }

   private enum class TextAlignment {
      LEFT,
      CENTER,
      RIGHT
      @JvmStatic
      fun getEntries(): EnumEntries<LandVehicleHud.TextAlignment> {
         return $ENTRIES;
      }
   }
}
