package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.flightdisplay.ThirdPersonFlightHud
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud
import com.atsuishio.superbwarfare.client.overlay.weapon.ArtilleryHud
import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterHud
import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHud
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud
import com.atsuishio.superbwarfare.client.overlay.weapon.OldAircraftHud
import com.atsuishio.superbwarfare.client.overlay.weapon.PlaneNoseHud
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MathTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object VehicleMainWeaponHudOverlay : CommonOverlay("vehicle_main_weapon_hud") {
   public const val EMPTY: String = "@Empty"
   private final var lerpLock: Float = 1.0F

   public final var lock: Boolean
      private set

   private final val FRAME_GREEN: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_green.png")
   private final val FRAME_TARGET: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target.png")
   private final val FRAME_TARGET_TRIANGLE: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png")
   private final val FRAME_LOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_lock.png")
   private final val IND_1: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind1.png")
   private final val IND_2: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind2.png")
   private final val IND_3: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind3.png")
   private final val IND_4: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind4.png")
   private final val SHOOT_INDICATOR: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_diamond.png")
   private final val BLOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/misc/block.png")

   public final var entities: List<Entity>?
      internal set

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && !ClientEventHandler.isEditing
   }

   @SubscribeEvent
   public fun onVehicleMainWeaponHudOverlayClientTick(event: ClientTickEvent) {
      if (event.phase != Phase.START) {
         val var10000: LocalPlayer = MinecraftUtil.getLocalPlayer()
         if (var10000 != null) {
            val vehicle: Entity = var10000.getVehicle()
            if (vehicle is VehicleEntity) {
               val var9: GunData = (vehicle as VehicleEntity).getGunData(var10000 as Entity)
               if (var9 != null) {
                  val var10: SeekWeaponInfo = var9.get(GunProp.SEEK_WEAPON_INFO)
                  if (var10 != null) {
                     val camera: Camera = MinecraftUtil.getMc().gameRenderer.getMainCamera()
                     var var11: Vec3 = (vehicle as VehicleEntity).getSeekPos(var10000 as Entity, 1.0F)
                     if (var11 == null) {
                        var11 = camera.getPosition()
                     }

                     entities = SeekTool.Builder(var10000 as Entity)
                        .withinRangeSeekWeapon(var10.getSeekRange(), var10.getMaxGuidedRange(), var10.getAffectedByStealthTarget(), var10.getCanGuidedByRadar())
                        .withinAngle(var11, (vehicle as VehicleEntity).getSeekVec(var10000 as Entity, 1.0F), var10.getSeekAngle())
                        .baseFilter()
                        .heightRange(var10.getMinTargetHeight(), var10.getMaxTargetHeight())
                        .sizeBiggerThan(var10.getMinTargetSize())
                        .smokeFilter()
                        .noVehicle()
                        .noClip()
                        .notFriendly()
                        .buildSeekWeapon(var10.getCanGuidedByRadar())
                  }
               }
            }
         }
      }
   }

   public override fun RenderContext.render() {
      val vehicle: Entity = `$this$render`.getPlayer().getVehicle()
      if (vehicle is VehicleEntity) {
         val aircraft: Boolean = AircraftHudRouting.INSTANCE.isAircraft(vehicle as VehicleEntity)
         val suiteHud: Boolean = aircraft
            && (
               HelicopterWtHud.render(
                     `$this$render`.getGuiGraphics(),
                     vehicle as VehicleEntity,
                     `$this$render`.getPlayer() as Player,
                     `$this$render`.getPartialTick(),
                     `$this$render`.getScreenWidth(),
                     `$this$render`.getScreenHeight()
                  )
                  || PlaneNoseHud.render(
                     `$this$render`.getGuiGraphics(),
                     vehicle as VehicleEntity,
                     `$this$render`.getPlayer() as Player,
                     `$this$render`.getPartialTick(),
                     `$this$render`.getScreenWidth(),
                     `$this$render`.getScreenHeight()
                  )
            )
         if (aircraft && !suiteHud) {
            ThirdPersonFlightHud.render(
               `$this$render`.getGuiGraphics(),
               vehicle as VehicleEntity,
               `$this$render`.getPartialTick(),
               `$this$render`.getScreenWidth(),
               `$this$render`.getScreenHeight()
            )
         }

         val type: java.lang.String = (vehicle as VehicleEntity).computed().getHudType()
         if (!(type == "@Empty")) {
            val gunData: GunData = (vehicle as VehicleEntity).getGunData(`$this$render`.getPlayer() as Entity)
            if (gunData != null || type == "@Aircraft") {
               val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
               poseStack.pushPose()
               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader(VehicleMainWeaponHudOverlay::render$lambda$0)
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               if (aircraft && !suiteHud && (!`$this$render`.isFirstPerson() || !(vehicle as VehicleEntity).isFixedWingFlightVehicle())) {
                  AircraftHud.INSTANCE
                     .renderFlightControls(
                        vehicle as VehicleEntity,
                        `$this$render`.getPlayer() as Player,
                        `$this$render`.getGuiGraphics(),
                        `$this$render`.getPartialTick(),
                        `$this$render`.getScreenWidth(),
                        `$this$render`.getScreenHeight()
                     )
               }

               if (!suiteHud && AircraftHudRouting.INSTANCE.legacyFlightHud(aircraft, `$this$render`.isFirstPerson())) {
                  switch (type.hashCode()) {
                     case -1585305545:
                        if (type.equals("@Helicopter")) {
                           HelicopterHud.INSTANCE
                              .render(
                                 vehicle as VehicleEntity,
                                 `$this$render`.getPlayer() as Player,
                                 `$this$render`.getGui(),
                                 `$this$render`.getGuiGraphics(),
                                 `$this$render`.getPartialTick(),
                                 `$this$render`.getScreenWidth(),
                                 `$this$render`.getScreenHeight()
                              )
                        }
                        break
                     case -1415139098:
                        if (type.equals("@Artillery")) {
                           ArtilleryHud.INSTANCE
                              .render(
                                 vehicle as VehicleEntity,
                                 `$this$render`.getPlayer() as Player,
                                 `$this$render`.getGui(),
                                 `$this$render`.getGuiGraphics(),
                                 `$this$render`.getPartialTick(),
                                 `$this$render`.getScreenWidth(),
                                 `$this$render`.getScreenHeight()
                              )
                        }
                        break
                     case -1283513859:
                        if (type.equals("@OldAircraft")) {
                           OldAircraftHud.INSTANCE
                              .render(
                                 vehicle as VehicleEntity,
                                 `$this$render`.getPlayer() as Player,
                                 `$this$render`.getGui(),
                                 `$this$render`.getGuiGraphics(),
                                 `$this$render`.getPartialTick(),
                                 `$this$render`.getScreenWidth(),
                                 `$this$render`.getScreenHeight()
                              )
                        }
                        break
                     case -337163402:
                        if (type.equals("@Aircraft")) {
                           AircraftHud.INSTANCE
                              .render(
                                 vehicle as VehicleEntity,
                                 `$this$render`.getPlayer() as Player,
                                 `$this$render`.getGui(),
                                 `$this$render`.getGuiGraphics(),
                                 `$this$render`.getPartialTick(),
                                 `$this$render`.getScreenWidth(),
                                 `$this$render`.getScreenHeight()
                              )
                        }
                        break
                     case 61466187:
                        if (type.equals("@Land")) {
                           LandVehicleHud.INSTANCE
                              .render(
                                 vehicle as VehicleEntity,
                                 `$this$render`.getPlayer() as Player,
                                 `$this$render`.getGui(),
                                 `$this$render`.getGuiGraphics(),
                                 `$this$render`.getPartialTick(),
                                 `$this$render`.getScreenWidth(),
                                 `$this$render`.getScreenHeight()
                              )
                        }
                     default:
                  }
               }

               val seekInfo: SeekWeaponInfo = if (gunData != null) gunData.get(GunProp.SEEK_WEAPON_INFO) else null
               if (seekInfo == null) {
                  poseStack.popPose()
               } else {
                  val seekTime: Int = seekInfo.getSeekTime()
                  if (seekInfo.getOnlyLockEntity() && entities != null) {
                     val var35: Entity = ClientEventHandler.lockingEntityVehicle
                     var var36: Entity = ClientEventHandler.nearestEntityVehicle
                     val var10000: java.util.List = entities

                     for (Entity e : var10000) {
                        if (!var38.getType().is(ModTags.EntityTypes.DECOY)) {
                           val var39: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(var38, `$this$render`.getPartialTick())
                           if (TraceTool.findLookDecoy(
                                    `$this$render`.getPlayer() as Player,
                                    `$this$render`.getCameraPos(),
                                    `$this$render`.getCameraPos().vectorTo(var39).normalize(),
                                    seekInfo.getSeekRange()
                                 )
                                 == null
                              && VectorToolKt.canSee(var39)
                              && !seekInfo.getOnlyLockBlock()) {
                              var var41: Vec3
                              var var42: Boolean
                              run label164@{
                                 var41 = VectorToolKt.worldToScreen(var39)
                                 var42 = ClientEventHandler.lockOnVehicle && var35 != null && var38.getId() == var35.getId()
                                 val var48: Int = var38.getId()
                                 val var10001: Int = if (ClientEventHandler.seekingEntityVehicle == null)
                                    (if (var36 != null) var36.getId() else null)
                                    else
                                    (if (ClientEventHandler.seekingEntityVehicle != null) ClientEventHandler.seekingEntityVehicle.getId() else null)
                                 if (var10001 != null) {
                                    if (var48 == var10001) {
                                       var49 = true
                                       return@label164
                                    }
                                 }

                                 var49 = false
                              }

                              poseStack.pushPose()
                              val x: Float = var41.x.toFloat()
                              val y: Float = var41.y.toFloat()
                              if (var42) {
                                 lock = true
                                 poseStack.pushPose()
                                 poseStack.translate(x, y, 0.0F)
                                 val var43: java.lang.String = "${var38.getDisplayName().getString()} [${FormatTool.format1D$default(
                                    var38.distanceTo.toDouble()(`$this$render`.getPlayer() as Entity), null, 2, null
                                 )}m]"
                                 `$this$render`.getGuiGraphics()
                                    .drawString(`$this$render`.getMc().font, var43, -`$this$render`.getMc().font.width(var43) / 2, -20, 16760191, false)
                                 poseStack.popPose()
                                 RenderHelper.blit(poseStack, FRAME_LOCK, x - 12.toFloat(), y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                                 var36 = var35
                                 if (seekInfo.getCalculateTrajectory()) {
                                    val var50: Vec3 = (vehicle as VehicleEntity)
                                       .getShootPos(`$this$render`.getPlayer() as Entity, `$this$render`.getPartialTick())
                                    val var51: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(var35, `$this$render`.getPartialTick())
                                    val var10002: Vec3 = var35.getDeltaMovement().scale(1.25)
                                    var point0: Vec3 = (vehicle as VehicleEntity)
                                       .getShootPos(`$this$render`.getPlayer() as Entity, `$this$render`.getPartialTick())
                                       .add(
                                          RangeTool.calculateFiringSolution(
                                                var50,
                                                var51,
                                                var10002,
                                                (vehicle as VehicleEntity).toDouble().getProjectileVelocity(`$this$render`.getPlayer() as Entity),
                                                (vehicle as VehicleEntity).toDouble().getProjectileGravity(`$this$render`.getPlayer() as Entity)
                                             )
                                             .normalize()
                                             .scale(
                                                (vehicle as VehicleEntity)
                                                   .getShootPos(`$this$render`.getPlayer() as Entity, `$this$render`.getPartialTick())
                                                   .distanceTo(VectorTool.lerpGetEntityBoundingBoxCenter(var35, `$this$render`.getPartialTick()))
                                             )
                                       )
                                    point0 = VectorToolKt.worldToScreen(point0)
                                    if (VectorToolKt.canSee(point0)) {
                                       poseStack.pushPose()
                                       val x0: Float = point0.x.toFloat()
                                       val y0: Float = point0.y.toFloat()
                                       val targetHudPos: Vec3 = Vec3(x, y, 0.0)
                                       val shootHudPos: Vec3 = Vec3(x0, y0, 0.0)
                                       RenderHelper.blit(
                                          poseStack, SHOOT_INDICATOR, x0 - 12.toFloat(), y0 - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F
                                       )
                                       poseStack.popPose()
                                       val dis: Double = targetHudPos.distanceTo(shootHudPos)

                                       for (double i = 3.0; i < dis - 3; i += 3.0) {
                                          val p0: Vec3 = targetHudPos.add(targetHudPos.vectorTo(shootHudPos).normalize().scale(i))
                                          RenderHelper.blit(
                                             poseStack, BLOCK, (p0.x - 0.5).toFloat(), (p0.y - 0.5).toFloat(), 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F
                                          )
                                       }
                                    }
                                 }
                              } else if (var49 && !lock) {
                                 lerpLock = Mth.lerp(`$this$render`.getPartialTick(), lerpLock, ClientEventHandler.seekingTimeVehicle.toFloat())
                                 val lockTime: Float = RangesKt.coerceIn((seekTime.toFloat() - lerpLock) * (20.0F / seekTime.toFloat()), 0.0F, 20.0F)
                                 if (ClientEventHandler.seekingTimeVehicle > 0) {
                                    RenderHelper.blit(poseStack, IND_1, x - 12.toFloat(), y - 12.toFloat() - lockTime, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                                    RenderHelper.blit(poseStack, IND_2, x - 12.toFloat(), y - 12.toFloat() + lockTime, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                                    RenderHelper.blit(poseStack, IND_3, x - 12.toFloat() - lockTime, y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                                    RenderHelper.blit(poseStack, IND_4, x - 12.toFloat() + lockTime, y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                                 }

                                 if (ClientEventHandler.seekingTimeVehicle == 0) {
                                    poseStack.pushPose()
                                    poseStack.translate(x, y, 0.0F)
                                    val str: java.lang.String = "[${ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString()}]"
                                    `$this$render`.getGuiGraphics()
                                       .drawString(`$this$render`.getMc().font, str, -`$this$render`.getMc().font.width(str) / 2, 10, 16760191, false)
                                    poseStack.popPose()
                                 }

                                 poseStack.pushPose()
                                 poseStack.translate(x, y, 0.0F)
                                 val var44: java.lang.String = "${var38.getDisplayName().getString()} [${FormatTool.format1D$default(
                                    var38.distanceTo.toDouble()(`$this$render`.getPlayer() as Entity), null, 2, null
                                 )}m]"
                                 `$this$render`.getGuiGraphics()
                                    .drawString(`$this$render`.getMc().font, var44, -`$this$render`.getMc().font.width(var44) / 2, -20, 16760191, false)
                                 poseStack.popPose()
                                 RenderHelper.blit(
                                    poseStack,
                                    if (ClientEventHandler.seekingTimeVehicle > 0) FRAME_TARGET else FRAME_TARGET_TRIANGLE,
                                    x - 12.toFloat(),
                                    y - 12.toFloat(),
                                    0.0F,
                                    0.0F,
                                    24.0F,
                                    24.0F,
                                    24.0F,
                                    24.0F,
                                    1.0F
                                 )
                              } else {
                                 RenderHelper.blit(poseStack, FRAME_GREEN, x - 12.toFloat(), y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                              }

                              poseStack.popPose()
                           }
                        }
                     }
                  } else {
                     val pos: Vec3 = ClientEventHandler.lockingPosVehicle
                     if (ClientEventHandler.lockingPosVehicle != null) {
                        val lockOnx: Boolean = ClientEventHandler.lockOnVehicle
                        val pointx: Vec3 = VectorToolKt.worldToScreen(ClientEventHandler.lockingPosVehicle)
                        if (VectorToolKt.canSee(pos)) {
                           poseStack.pushPose()
                           val x: Float = pointx.x.toFloat()
                           val y: Float = pointx.y.toFloat()
                           lerpLock = Mth.lerp(`$this$render`.getPartialTick(), lerpLock, ClientEventHandler.seekingTimeVehicle.toFloat())
                           val lockTimex: Float = RangesKt.coerceIn((seekTime.toFloat() - lerpLock) * (20.0F / seekTime.toFloat()), 0.0F, 20.0F)
                           if (ClientEventHandler.seekingTimeVehicle > 0 && !lockOnx) {
                              RenderHelper.blit(poseStack, IND_1, x - 12.toFloat(), y - 12.toFloat() - lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                              RenderHelper.blit(poseStack, IND_2, x - 12.toFloat(), y - 12.toFloat() + lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                              RenderHelper.blit(poseStack, IND_3, x - 12.toFloat() - lockTimex, y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                              RenderHelper.blit(poseStack, IND_4, x - 12.toFloat() + lockTimex, y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F)
                           }

                           if (ClientEventHandler.seekingTimeVehicle == 0) {
                              poseStack.pushPose()
                              poseStack.translate(x, y, 0.0F)
                              val string: java.lang.String = "[${ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString()}]"
                              `$this$render`.getGuiGraphics()
                                 .drawString(`$this$render`.getMc().font, string, -`$this$render`.getMc().font.width(string) / 2, 10, 16760191, false)
                              poseStack.popPose()
                           }

                           RenderHelper.blit(
                              poseStack, if (lockOnx) FRAME_LOCK else FRAME_TARGET, x - 12.toFloat(), y - 12.toFloat(), 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F
                           )
                           poseStack.popPose()
                        }
                     }
                  }

                  poseStack.popPose()
               }
            }
         }
      }
   }

   @JvmStatic
   public fun renderEnergyInfo(vehicle: VehicleEntity, guiGraphics: GuiGraphics, screenWidth: Int, screenHeight: Int, font: Font) {
      if (vehicle.isOperationalPowerLimited() && vehicle.hasEnergyStorage()) {
         if (vehicle.getEnergy() < 0.02 * vehicle.getMaxEnergy()) {
            guiGraphics.drawString(font, Component.literal("NO POWER!") as Component, screenWidth / 2 - 144, screenHeight / 2 + 14, -65536, false)
         } else if (vehicle.getEnergy() < 0.2 * vehicle.getMaxEnergy()) {
            guiGraphics.drawString(font, Component.literal("LOW POWER") as Component, screenWidth / 2 - 144, screenHeight / 2 + 14, 16739072, false)
         }
      }
   }

   @JvmStatic
   public fun renderWeaponInfoFirst(
      guiGraphics: GuiGraphics,
      vehicle: VehicleEntity,
      player: Player?,
      data: GunData,
      font: Font,
      screenWidth: Int,
      screenHeight: Int,
      color: Int
   ) {
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         val heat: Int = vehicle.getWeaponHeat(player as LivingEntity)
         val component: Component = vehicle.firstPersonAmmoComponent(data, player)
         guiGraphics.drawString(
            font,
            component,
            (screenWidth - font.width(component as FormattedText)) / 2,
            screenHeight - 65,
            MathTool.getGradientColor(color, 16711680, heat, 2),
            false
         )
      }
   }

   @JvmStatic
   public fun renderWeaponInfoThird(guiGraphics: GuiGraphics, vehicle: VehicleEntity, player: Player?, data: GunData, font: Font) {
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         if (vehicle.hasWeapon()) {
            guiGraphics.drawString(
               font,
               vehicle.thirdPersonAmmoComponent(data, player),
               30,
               -9,
               Mth.hsvToRgb(0.0F, vehicle.getWeaponHeat(player as LivingEntity).toFloat() / 100.0F, 1.0F),
               false
            )
         }
      }
   }

   @JvmStatic
   public fun renderWeaponInfoThirdAir(guiGraphics: GuiGraphics, vehicle: VehicleEntity, player: Player?, data: GunData, font: Font) {
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         if (vehicle.hasWeapon()) {
            val heat: Float = vehicle.getWeaponHeat(player as LivingEntity) / 100.0F
            val component: Component = vehicle.thirdPersonAmmoComponent(data, player)
            guiGraphics.drawString(font, component, -font.width(component as FormattedText) / 2, -9, Mth.hsvToRgb(0.0F, heat, 1.0F), false)
         }
      }
   }

   public fun getAroundPos(direction: Vec3, center: Vec3, radius: Double): Vec3 {
      val directionx: Vec3 = direction.normalize()
      val u: Vec3 = this.getRandomPerpendicular(directionx).normalize()
      val v: Vec3 = directionx.cross(u).normalize()
      val var10000: Vec3 = center.add(
         radius * (Math.cos(Math.PI * 2) * u.x + Math.sin(Math.PI * 2) * v.x),
         radius * (Math.cos(Math.PI * 2) * u.y + Math.sin(Math.PI * 2) * v.y),
         radius * (Math.cos(Math.PI * 2) * u.z + Math.sin(Math.PI * 2) * v.z)
      )
      return var10000
   }

   private fun getRandomPerpendicular(dir: Vec3): Vec3 {
      val candidate1: Vec3 = Vec3(dir.y, -dir.x, 0.0)
      return if (candidate1.lengthSqr() > 1.0E-4) candidate1 else Vec3(0.0, dir.z, -dir.y)
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }
}
