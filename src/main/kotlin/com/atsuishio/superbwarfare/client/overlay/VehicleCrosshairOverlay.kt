package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxySlot
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatEyeRule
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotResult
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotStatus
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.VehicleCcipPresentation
import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient
import com.atsuishio.superbwarfare.client.VehicleGunnerSightClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView
import com.atsuishio.superbwarfare.client.overlay.reticle.ReticleChannel
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleFamily
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleRenderer
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud
import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.Arrays
import java.util.HashMap
import java.util.Locale
import java.util.UUID
import kotlin.math.MathKt
import net.minecraft.client.Camera
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import org.apache.logging.log4j.Logger
import org.joml.Math
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector4d

@OnlyIn(Dist.CLIENT)
public object VehicleCrosshairOverlay : CommonOverlay("vehicle_crosshair") {
   private final val LOGGER: ResourceOnceLogger = ResourceOnceLogger()
   public final val CROSSHAIR_MAP: Map<String, ResourceLocation> =
      MapsKt.mapOf(
         new Pair[]{
            TuplesKt.to("@VehicleUsApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_apc.png")),
            TuplesKt.to("@VehicleUsTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_tank.png")),
            TuplesKt.to("@VehicleRuApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/ru_apc.png")),
            TuplesKt.to("@VehicleCnTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_tank.png")),
            TuplesKt.to("@VehicleCommonMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_missile.png")),
            TuplesKt.to("@VehicleCommonSeekMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_seek_missile.png")),
            TuplesKt.to("@VehicleCommonGun", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
            TuplesKt.to("@VehicleCommonGunDynamic", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
            TuplesKt.to("@VehicleCommonCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon.png")),
            TuplesKt.to("@VehicleCommonCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cross.png")),
            TuplesKt.to("@VehicleDynamicCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_dynamic_cross.png")),
            TuplesKt.to("@VehicleFixedPoint", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_fixed_point.png")),
            TuplesKt.to("@VehicleCnHpjZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_hpj_zooming.png")),
            TuplesKt.to("@VehicleCommonCannonZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon_zooming.png")),
            TuplesKt.to("@VehicleLaserCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/laser_cannon.png")),
            TuplesKt.to("@AirCraftCommon", Mod.Companion.loc("textures/overlay/vehicle/aircraft/common.png")),
            TuplesKt.to("@NoCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/empty.png"))
         }
      )
      private final var scopeScale: Float = 1.0F
   private const val THIRD_CROSS_CORE_GUI_PX: Float = 0.56F
   private const val THIRD_CROSS_GAP_GUI_PX: Float = 4.0F
   private const val THIRD_CROSS_REACH_GUI_PX: Float = 10.5F
   private const val THIRD_CROSS_CORE: Int = -1
   private const val THIRD_CROSS_EDGE: Int = 1881811498
   private final var lastBarrelEdgeAngle: Double?
   private const val EDGE_CHEVRON_ARM_PIXELS: Double = 7.0
   private const val EDGE_CHEVRON_HALF_ANGLE: Double = 0.7
   private final val EDGE_CHEVRON_SIDES: DoubleArray = new double[]{-1.0, 1.0}
   private final val EDGE_CHEVRON_STROKE_OFFSETS: DoubleArray = new double[]{-0.25, 0.0, 0.25}
   private final val EDGE_CHEVRON_COLOR: Int = -251676576
   private const val POD_CROSS_CORE_GUI_PX: Float = 0.7F
   private const val POD_CROSS_GAP_GUI_PX: Float = 2.5F
   private const val POD_CROSS_REACH_GUI_PX: Float = 9.0F
   private final val POD_CROSS_LAID: Int = -8323200
   private final val POD_CROSS_TRANSIT: Int = -18336
   private const val POD_CROSS_EDGE: Int = 1881811498
   private const val POD_CENTRE_TICK: Int = -1
   private final val HELICOPTER_BARREL_RETICLE: VehicleAimReticleProfile = VehicleAimReticleProfile(-251707328, -262609290, 5.0, 14, 12, 5)
   private const val AIM_STATE_MARKER_DISTANCE: Double = 160.0
   private const val CENTER_HOLD_PIXELS: Double = 1.0
   private final val CROSSHAIR_B_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/cannon/roll_ind_white.png")
   private const val CROSSHAIR_B_TEXTURE_SIZE: Int = 32
   private const val CROSSHAIR_B_HALF_SIZE: Int = 16
   private const val MAX_PHYSICAL_CROSSHAIR_RESOURCES: Int = 128
   private final var physicalCrosshairResourceManager: ResourceManager?
   private final val physicalCrosshairResourceCache: HashMap<String, Boolean> = HashMap()
   private final val CCIP_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/ccip.png")
   private final val CCIP_TANK_TEXTURE: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/crosshair/ccip_tank.png")
   private final val HUD_FRAME_DIRECTIONS: Set<String> = SetsKt.setOf(new java.lang.String[]{"Turret", "Barrel"})
   private final val GROUND_CCIP_TYPES: Set<VehicleType> =
      SetsKt.setOf(new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.ARTILLERY, VehicleType.DEFENSE})
      private const val CCIP_TEXTURE_SIZE: Int = 16
   private const val CCIP_HALF_SIZE: Int = 8
   private const val CCIP_RESPONSE_RATE: Double = 18.0
   private const val CCIP_MAX_DT_SECONDS: Double = 0.25
   private const val CCIP_LARGE_JUMP_PIXELS: Double = 96.0
   private const val CCIP_SNAP_EPSILON_PIXELS: Double = 0.25
   private final val ccipScreenSmoother: com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.CcipScreenSmoother =
      VehicleCrosshairOverlay.CcipScreenSmoother()

   public override fun shouldRender(): Boolean {
      val shouldRender: Boolean = super.shouldRender()
      if (!shouldRender) {
         this.resetScale()
         ccipScreenSmoother.reset()
         lastBarrelEdgeAngle = null
      }

      return shouldRender
   }

   public override fun RenderContext.render() {
      val entity: Entity = `$this$render`.getPlayer().getVehicle()
      if (entity !is VehicleEntity) {
         this.resetScale()
         ccipScreenSmoother.reset()
         lastBarrelEdgeAngle = null
      } else {
         var index: Int
         var weaponIndex: Int
         var aimReticleProfile: VehicleAimReticleProfile
         var var10000: VehicleAimReticleRole
         run label375@{
            index = (entity as VehicleEntity).getSeatIndex(`$this$render`.getPlayer() as Entity)
            weaponIndex = (entity as VehicleEntity).getPrimaryWeaponIndex(index)
            val reticleProvider: VehicleAimReticleProfileProvider = entity as? VehicleAimReticleProfileProvider
            aimReticleProfile = if ((entity as? VehicleAimReticleProfileProvider) != null)
               (entity as? VehicleAimReticleProfileProvider).getVehicleAimReticleProfile(index, weaponIndex)
               else
               null
            if (reticleProvider != null) {
               var10000 = reticleProvider.getVehicleAimReticleRole(index, weaponIndex)
               if (var10000 != null) {
                  return@label375
               }
            }

            var10000 = VehicleAimReticleRole.OTHER
         }

         val aircraft: Boolean = AircraftHudRouting.INSTANCE.isAircraft(entity as VehicleEntity)
         if (aircraft) {
            this.resetScale()
            ccipScreenSmoother.reset()
            if ((entity as VehicleEntity).getVehicleType() === VehicleType.HELICOPTER) {
               this.renderHelicopterBarrelCross(`$this$render`, entity as VehicleEntity, index)
            }

            VehicleHudOverlay.renderKillIndicator(
               `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
            )
         } else {
            val data: GunData = (entity as VehicleEntity).getGunData(index)
            val var62: VehicleReticles.Choice
            if (data == null) {
               var62 = null
            } else {
               val var63: VehicleReticles = VehicleReticles.INSTANCE
               val var10001: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey((entity as VehicleEntity).getType())
               var62 = var63.choose(var10001, index, (entity as VehicleEntity).getGunName(index, weaponIndex))
            }

            val familyStation: Boolean = var62 != null && var62 !is VehicleReticles.Choice.Authored
            val showCrosshairA: Boolean = (var10000.getShowsCameraCommandReticle() || var62 != null && var62 !is VehicleReticles.Choice.Authored) && !aircraft
            val cameraType: CameraType = Minecraft.getInstance().options.getCameraType()
            val hasAimStateMarker: Boolean = !aircraft
               && aimReticleProfile != null
               && (
                  cameraType === CameraType.FIRST_PERSON
                     || cameraType === CameraType.THIRD_PERSON_BACK
                     || cameraType === CameraType.THIRD_PERSON_FRONT
                     || !showCrosshairA
               )
            val barrelAim: VehicleCrosshairOverlay.BarrelAim = if (!aircraft
                  && aimReticleProfile != null
                  && (
                     cameraType === CameraType.FIRST_PERSON
                        || cameraType === CameraType.THIRD_PERSON_BACK
                        || cameraType === CameraType.THIRD_PERSON_FRONT
                        || !showCrosshairA
                  ))
               resolveBarrelAim$default(this, `$this$render`, entity as VehicleEntity, index, 0, false, 12, null)
               else
               VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
            val barrelReticle: VehicleCrosshairOverlay.BarrelReticle = if ((barrelAim as? VehicleCrosshairOverlay.BarrelAim.Projected) != null)
               (barrelAim as? VehicleCrosshairOverlay.BarrelAim.Projected).getReticle()
               else
               null
            if (data != null && var62 != null) {
               val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
               var crosshairPath: java.lang.String = data.get(GunProp.CROSSHAIR)
               if (ClientEventHandler.zoomVehicle && !(data.get(GunProp.CROSSHAIR_ZOOMING) == "@Empty")) {
                  crosshairPath = data.get(GunProp.CROSSHAIR_ZOOMING)
               }

               val hasBaseCrosshair: Boolean = showCrosshairA && (familyStation || !(crosshairPath == "@Empty"))
               if (!hasBaseCrosshair) {
                  this.renderCcipIndicator(`$this$render`, entity as VehicleEntity)
                  if (hasAimStateMarker) {
                     renderAimStateMarker$default(this, `$this$render`, entity as VehicleEntity, index, barrelReticle, false, 8, null)
                  }

                  VehicleHudOverlay.renderKillIndicator(
                     `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                  )
                  this.resetScale()
               } else {
                  val color: Int = data.get(GunProp.CROSSHAIR_COLOR).get()
                  val groundCameraCommandAtCenter: Boolean = showCrosshairA
                     && (entity as VehicleEntity).resolveVehicleFlightStrategy() == null
                     && CollectionsKt.contains(GROUND_CCIP_TYPES, (entity as VehicleEntity).getVehicleType())
                     && Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON
                  val barrelEdgeAngle: java.lang.Double = if (groundCameraCommandAtCenter) barrelAim.getEdgeAngle() else null
                  val reticleOnBarrel: Boolean = groundCameraCommandAtCenter && (barrelReticle != null || barrelEdgeAngle != null)
                  poseStack.pushPose()
                  if (!reticleOnBarrel) {
                     val scale: Float = Mth.lerp(
                        `$this$render`.getPartialTick(), (entity as VehicleEntity).toFloat().getRecoilShakeO(), (entity as VehicleEntity).toFloat().getRecoilShake()
                     )
                     poseStack.translate(
                        LandVehicleHud.INSTANCE.getLerpRecoil() * 6.toFloat() + (float)`$this$render`.getScreenWidth() * 0.025F * scale,
                        scale * 3.toFloat() + (float)`$this$render`.getScreenHeight() * 0.025F * scale,
                        0.0F
                     )
                     poseStack.scale(1.toFloat() - scale * 0.05F, 1.toFloat() - scale * 0.05F, 1.0F)
                     poseStack.rotateAround(
                        Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 4.toFloat() * LandVehicleHud.INSTANCE.getLerpRecoil()),
                        (float)`$this$render`.getScreenWidth() / 2.0F,
                        (float)`$this$render`.getScreenHeight() / 2.0F,
                        0.0F
                     )
                  }

                  var frameHudRay: VehicleCrosshairOverlay.HudRay
                  var var51: Float
                  run label304@{
                     RenderSystem.disableDepthTest()
                     RenderSystem.depthMask(false)
                     RenderSystem.enableBlend()
                     RenderSystem.setShader(VehicleCrosshairOverlay::render$lambda$0)
                     RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
                     scopeScale = Mth.lerp(`$this$render`.getPartialTick(), scopeScale, 1.0F)
                     var51 = scopeScale
                     frameHudRay = this.resolveFrameHudRay(`$this$render`, entity as VehicleEntity, index, weaponIndex, data)
                     if (frameHudRay != null) {
                        var64 = frameHudRay.getOrigin()
                        if (var64 != null) {
                           return@label304
                        }
                     }

                     var64 = (entity as VehicleEntity).getShootPosForHud(`$this$render`.getPlayer() as Entity, `$this$render`.getPartialTick())
                  }

                  run label299@{
                     if (frameHudRay != null) {
                        var65 = frameHudRay.getDirection()
                        if (var65 != null) {
                           return@label299
                        }
                     }

                     var65 = (entity as VehicleEntity).getShootDirectionForHud(`$this$render`.getPlayer() as Entity, `$this$render`.getPartialTick())
                  }

                  var dis: Double = var64.distanceTo(
                     `$this$render`.getPlayer()
                        .level()
                        .clip(ClipContext(var64, var64.add(var65.scale(512.0)), Block.OUTLINE, Fluid.NONE, `$this$render`.getPlayer() as Entity))
                        .getLocation()
                  )
                  val lookingEntity: Entity = (entity as VehicleEntity)
                     .getPlayerLookAtEntityOnVehicle(`$this$render`.getPlayer() as Entity, 512.0, `$this$render`.getPartialTick())
                  if (lookingEntity != null) {
                     dis = var64.distanceTo(lookingEntity.position())
                  }

                  val pos: Vec3 = var64.add(var65.scale(dis))
                  val p: Vec3 = VectorToolKt.worldToScreen(pos)
                  if (Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
                     poseStack.pushPose()
                     if (hasBaseCrosshair) {
                        val var53: ResourceLocation
                        if (var62 !is VehicleReticles.Choice.Authored) {
                           var53 = CROSSHAIR_MAP.get("@NoCross")
                        } else if (StringsKt.startsWith$default(crosshairPath, "@", false, 2, null)) {
                           var53 = CROSSHAIR_MAP.get(crosshairPath)
                        } else {
                           var53 = ResourceLocation.tryParse(crosshairPath)
                        }

                        if (var53 == null) {
                           if (!(crosshairPath == "@Custom")) {
                              LOGGER.log(crosshairPath, VehicleCrosshairOverlay::render$lambda$1)
                           }
                        } else {
                           val scaledMinWH: Float = Mth.floor(Math.min.toFloat()(`$this$render`.getScreenWidth(), `$this$render`.getScreenHeight()) * var51)
                           val centerW: Float = (`$this$render`.getScreenWidth() - scaledMinWH) / 2
                           val centerH: Float = (`$this$render`.getScreenHeight() - scaledMinWH) / 2
                           val x: Float = if (reticleOnBarrel && barrelReticle != null)
                              barrelReticle.getReticleX().toFloat()
                              else
                              (if (groundCameraCommandAtCenter) `$this$render`.getScreenWidth() / 2.0F else p.x.toFloat())
                           val y: Float = if (reticleOnBarrel && barrelReticle != null)
                              barrelReticle.getReticleY().toFloat()
                              else
                              (if (groundCameraCommandAtCenter) `$this$render`.getScreenHeight() / 2.0F else p.y.toFloat())
                           val commandPointVisible: Boolean = groundCameraCommandAtCenter || VectorToolKt.canSee(pos)
                           if (barrelEdgeAngle == null || !familyStation && crosshairPath == "@NoCross") {
                              if (var62 is VehicleReticles.Choice.Family && commandPointVisible) {
                                 this.drawSightReticle(
                                    `$this$render`,
                                    entity as VehicleEntity,
                                    (var62 as VehicleReticles.Choice.Family).getFamily(),
                                    x.toDouble(),
                                    y.toDouble(),
                                    if (reticleOnBarrel) (if (barrelReticle != null) barrelReticle.getSolutionElevationDegrees() else null) else null
                                 )
                                 VehicleHudOverlay.renderKillIndicator(
                                    `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                                 )
                              } else if (var62 is VehicleReticles.Choice.Unassigned && commandPointVisible) {
                                 VehicleReticles.INSTANCE.reportUnassigned((var62 as VehicleReticles.Choice.Unassigned).getStation())
                                 VehicleReticleRenderer.INSTANCE
                                    .drawUnassigned(`$this$render`.getGuiGraphics(), x, y, (var62 as VehicleReticles.Choice.Unassigned).getStation())
                                 VehicleHudOverlay.renderKillIndicator(
                                    `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                                 )
                              } else if (crosshairPath == "@VehicleDynamicCross" && commandPointVisible) {
                                 RenderHelper.blit(
                                    poseStack,
                                    var53,
                                    x - scaledMinWH / 2.toFloat(),
                                    y - scaledMinWH / 2.toFloat(),
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 )
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    `$this$render`.getGuiGraphics(),
                                    x - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                                    y - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                                 )
                                 RenderHelper.blit(
                                    poseStack,
                                    CROSSHAIR_MAP.get("@VehicleFixedPoint"),
                                    centerW,
                                    centerH,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 )
                              } else if ((
                                    crosshairPath == "@AirCraftCommon" || crosshairPath == "@VehicleLaserCannon" || crosshairPath == "@VehicleCommonGunDynamic"
                                 )
                                 && commandPointVisible) {
                                 RenderHelper.blit(
                                    poseStack,
                                    var53,
                                    x - scaledMinWH / 2.toFloat(),
                                    y - scaledMinWH / 2.toFloat(),
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 )
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    `$this$render`.getGuiGraphics(),
                                    x - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                                    y - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                                 )
                              } else if (crosshairPath == "@VehicleCnHpjZooming") {
                                 RenderHelper.blit(
                                    poseStack,
                                    CROSSHAIR_MAP.get("@VehicleDynamicCross"),
                                    x - scaledMinWH / 2.toFloat(),
                                    y - scaledMinWH / 2.toFloat(),
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 )
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    `$this$render`.getGuiGraphics(),
                                    x - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                                    y - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                                 )
                              } else if (crosshairPath == "@VehicleCommonCannonZooming") {
                                 val var68: Any = Minecraft.getInstance().options.fov().get()
                                 val var56: Float = 60.0F / (var68 as java.lang.Number).toFloat()
                                 val var60: Float = Math.min(`$this$render`.getScreenWidth(), `$this$render`.getScreenHeight())
                                 val var61: Float = Math.min((float)`$this$render`.getScreenWidth() / var60, (float)`$this$render`.getScreenHeight() / var60)
                                    * var56
                                 val i: Int = Mth.floor(var60 * var61)
                                 val j: Int = Mth.floor(var60 * var61)
                                 RenderHelper.preciseBlit(
                                    `$this$render`.getGuiGraphics(),
                                    var53,
                                    Mth.floor.toFloat()(x - i.toFloat() / 2.0F),
                                    Mth.floor.toFloat()(y - j.toFloat() / 2.0F),
                                    0.0F,
                                    0.0F,
                                    i.toFloat(),
                                    j.toFloat(),
                                    i.toFloat(),
                                    j.toFloat()
                                 )
                                 VehicleHudOverlay.renderKillIndicator(
                                    `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                                 )
                              } else {
                                 run label436@{
                                    if (crosshairPath == "@VehicleCommonSeekMissile" && data.get(GunProp.SEEK_WEAPON_INFO) != null) {
                                       val vec3: SeekWeaponInfo = data.get(GunProp.SEEK_WEAPON_INFO)
                                       if (vec3 != null && vec3.getOnlyLockBlock()) {
                                          var var55: Vec3 = ClientEventHandler.seekingPosVehicle
                                          if (ClientEventHandler.seekingTimeVehicle > 0) {
                                             var55 = ClientEventHandler.lockingPosVehicle
                                          }

                                          if (var55 != null) {
                                             val string: java.lang.String = MinecraftUtil.toFormattedString(var55)
                                             val width: Int = Minecraft.getInstance().font.width(string)
                                             RenderHelper.blit(
                                                poseStack, var53, centerW, centerH, 0.0F, 0.0F, scaledMinWH, scaledMinWH, scaledMinWH, scaledMinWH, color
                                             )
                                             `$this$render`.getGuiGraphics()
                                                .drawString(
                                                   Minecraft.getInstance().font,
                                                   string,
                                                   (float)`$this$render`.getScreenWidth() / 2.toFloat() - width.toFloat() / 2.toFloat(),
                                                   (float)`$this$render`.getScreenHeight() - 73.toFloat(),
                                                   color,
                                                   false
                                                )
                                          }
                                          return@label436
                                       }
                                    }

                                    RenderHelper.blit(
                                       poseStack,
                                       var53,
                                       x - scaledMinWH / 2.toFloat(),
                                       y - scaledMinWH / 2.toFloat(),
                                       0.0F,
                                       0.0F,
                                       scaledMinWH,
                                       scaledMinWH,
                                       scaledMinWH,
                                       scaledMinWH,
                                       color
                                    )
                                    VehicleHudOverlay.renderKillIndicator(
                                       `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                                    )
                                 }
                              }
                           } else {
                              this.drawBarrelEdgeChevron(`$this$render`, barrelEdgeAngle, barrelAim.getEdgeMargin())
                              if (crosshairPath == "@VehicleDynamicCross") {
                                 RenderHelper.blit(
                                    poseStack,
                                    CROSSHAIR_MAP.get("@VehicleFixedPoint"),
                                    centerW,
                                    centerH,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 )
                              }

                              VehicleHudOverlay.renderKillIndicator(
                                 `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
                              )
                           }
                        }
                     }

                     poseStack.popPose()
                  } else if (hasBaseCrosshair
                     && Minecraft.getInstance().options.getCameraType() === CameraType.THIRD_PERSON_BACK
                     && !ClientEventHandler.zoomVehicle
                     && VectorToolKt.canSee(pos)
                     && (
                        (entity as VehicleEntity).getVehicleType() != VehicleType.AIRPLANE
                              && (entity as VehicleEntity).getVehicleType() != VehicleType.HELICOPTER
                           || `$this$render`.getPlayer() != (entity as VehicleEntity).getFirstPassenger()
                     )) {
                     val x: Float = p.x.toFloat()
                     val y: Float = p.y.toFloat()
                     this.drawThirdPersonCross(`$this$render`.getGuiGraphics(), x, y)
                     VehicleHudOverlay.renderKillIndicatorDynamic(
                        `$this$render`.getGuiGraphics(),
                        x - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble())),
                        y - 7.5F + (float)(2.toDouble() * (Math.random() - 0.5F.toDouble()))
                     )
                     poseStack.pushPose()
                     poseStack.translate(x, y, 0.0F)
                     poseStack.scale(0.75F, 0.75F, 1.0F)
                     val var66: GuiGraphics = `$this$render`.getGuiGraphics()
                     val var67: VehicleEntity = entity as VehicleEntity
                     val var10002: Player = `$this$render`.getPlayer() as Player
                     val var10004: Font = `$this$render`.getMc().font
                     VehicleMainWeaponHudOverlay.renderWeaponInfoThird(var66, var67, var10002, data, var10004)
                     if (`$this$render`.getPlayer() === (entity as VehicleEntity).getFirstPassenger() && (entity as VehicleEntity).hasDecoy()) {
                        if ((entity as VehicleEntity).getDecoyReady()) {
                           `$this$render`.getGuiGraphics()
                              .drawString(
                                 Minecraft.getInstance().font,
                                 Component.translatable("tips.superbwarfare.smoke.ready")
                                    .append(Component.literal(" [${ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()}]") as Component) as Component,
                                 30,
                                 1,
                                 -1,
                                 false
                              )
                        } else {
                           `$this$render`.getGuiGraphics()
                              .drawString(
                                 Minecraft.getInstance().font,
                                 Component.translatable("tips.superbwarfare.smoke.reloading") as Component,
                                 30,
                                 1,
                                 16711680,
                                 false
                              )
                        }
                     }

                     poseStack.popPose()
                  }

                  poseStack.popPose()
                  this.renderCcipIndicator(`$this$render`, entity as VehicleEntity)
                  if (hasAimStateMarker) {
                     this.renderAimStateMarker(`$this$render`, entity as VehicleEntity, index, barrelReticle, !reticleOnBarrel)
                  }
               }
            } else {
               this.renderCcipIndicator(`$this$render`, entity as VehicleEntity)
               if (hasAimStateMarker) {
                  renderAimStateMarker$default(this, `$this$render`, entity as VehicleEntity, index, barrelReticle, false, 8, null)
               }

               VehicleHudOverlay.renderKillIndicator(
                  `$this$render`.getGuiGraphics(), (float)`$this$render`.getScreenWidth(), (float)`$this$render`.getScreenHeight()
               )
               this.resetScale()
            }
         }
      }
   }

   private fun resetScale() {
      scopeScale = 0.7F
   }

   private fun RenderContext.resolveFrameHudRay(entity: VehicleEntity, seatIndex: Int, weaponIndex: Int, data: GunData): com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.HudRay? {
      if (entity.resolveVehicleFlightStrategy() == null && CollectionsKt.contains(GROUND_CCIP_TYPES, entity.getVehicleType())) {
         val var10000: VehicleAimPresentationFrame = entity.resolveAimPresentationFrame(
            `$this$resolveFrameHudRay`.getPlayer() as Entity, `$this$resolveFrameHudRay`.getPartialTick()
         )
         if (var10000 == null) {
            return null
         } else if (var10000.getChannel() === VehicleAimChannel.TURRET
            && var10000.getSeatIndex() == seatIndex
            && var10000.getSelectedWeaponIndex() == weaponIndex) {
            var attachments: VehicleAttachmentSnapshot
            var shootPos: ShootPos
            run label142@{
               attachments = var10000.getAttachments()
               shootPos = data.get(GunProp.SHOOT_POS)
               val hudDirection: java.lang.String = shootPos.getHudOriginAttachment()
               if (hudDirection != null) {
                  val hudDirectionString: java.lang.String = if (!StringsKt.isBlank(hudDirection)) hudDirection else null
                  if (hudDirectionString != null) {
                     val var10002: Vec3 = Vec3.ZERO
                     val hudDirectionVec: Vec3 = attachments.point(hudDirectionString, var10002)
                     if (hudDirectionVec != null) {
                        var33 = hudDirectionVec
                        return@label142
                     }
                  }
               }

               var33 = attachments.point(VehicleSeatEyeRule.INSTANCE.legacyFrameName(shootPos.getTransform()), data.firePositionForHud())
               if (var33 == null) {
                  return null
               }
            }

            run label166@{
               val var22: StringOrVec3 = data.fireDirectionForHud()
               val var23: java.lang.String = if (var22 != null) var22.getString() else null
               val var24: Vec3 = if (var22 != null) var22.getVec3() else null
               val var25: java.lang.String = shootPos.getHudDirectionAttachment()
               if (var25 != null) {
                  val var29: java.lang.String = if (!StringsKt.isBlank(var25)) var25 else null
                  if (var29 != null) {
                     val var16: Vec3 = attachments.direction(var29, Vec3(0.0, 0.0, 1.0))
                     if (var16 != null) {
                        var34 = var16
                        return@label166
                     }
                  }
               }

               if (var22 != null) {
                  if (var23 != null) {
                     val var31: java.lang.String = if (HUD_FRAME_DIRECTIONS.contains(var23)) var23 else null
                     var34 = if (var31 != null) attachments.direction(var31, Vec3(0.0, 0.0, 1.0)) else null
                  } else {
                     var34 = if (var24 != null) attachments.direction(VehicleSeatEyeRule.INSTANCE.legacyFrameName(shootPos.getTransform()), var24) else null
                  }
               } else {
                  run label165@{
                     if (shootPos.getViewDirection() == null) {
                        val var30: java.lang.CharSequence = shootPos.getViewDirectionAttachment()
                        if (var30 == null || StringsKt.isBlank(var30)) {
                           var34 = var10000.getMuzzle().getDirection()
                           return@label165
                        }
                     }

                     var34 = null
                  }
               }

               if (var34 == null) {
                  return null
               }
            }

            var var26: Double = var33.x
            if (!java.lang.Double.isInfinite(var33.x) && !java.lang.Double.isNaN(var26)) {
               var26 = var33.y
               if (!java.lang.Double.isInfinite(var33.y) && !java.lang.Double.isNaN(var26)) {
                  var26 = var33.z
                  if (!java.lang.Double.isInfinite(var33.z) && !java.lang.Double.isNaN(var26) && this.finiteDirection(var34)) {
                     val var10003: Vec3 = var34.normalize()
                     return VehicleCrosshairOverlay.HudRay(var33, var10003)
                  }
               }
            }

            return null
         } else {
            return null
         }
      } else {
         return null
      }
   }

   private fun RenderContext.drawSightReticle(entity: VehicleEntity, family: VehicleReticleFamily, x: Double, y: Double, solutionElevationDegrees: Double?) {
      val minecraft: Minecraft = Minecraft.getInstance()
      val channel: ReticleChannel = if (ClientEventHandler.activeThermalImaging) ReticleChannel.THERMAL else ReticleChannel.DAY
      VehicleReticleRenderer.INSTANCE
         .draw(
            `$this$drawSightReticle`.getGuiGraphics(),
            family,
            channel,
            x,
            y,
            VehicleReticleGeometry.INSTANCE
               .pixelsPerUnit(
                  family.getScale(),
                  (double)`$this$drawSightReticle`.getScreenWidth(),
                  (double)`$this$drawSightReticle`.getScreenHeight(),
                  (double)(minecraft.options.fov().get() as java.lang.Number).toInt()
               ),
            minecraft.getWindow().getGuiScale(),
            this.sightRangeText(`$this$drawSightReticle`),
            this.sightZoomText(`$this$drawSightReticle`, entity),
            (double)`$this$drawSightReticle`.getScreenWidth() / 2.0,
            (double)`$this$drawSightReticle`.getScreenHeight() / 2.0,
            if (solutionElevationDegrees == null) 0.0 else VehicleReticleGeometry.INSTANCE.boreRiseUnits(family.getScale(), solutionElevationDegrees)
         )
   }

   private fun RenderContext.sightZoomText(entity: VehicleEntity): String {
      val var10000: Double
      if (!ClientEventHandler.zoomVehicle) {
         var10000 = 1.0
      } else {
         val var11: VehicleOpticalZoomView = VehicleOpticalZoomController.activeView(`$this$sightZoomText`.getPlayer() as Player)
         var10000 = if (var11 != null) var11.getMagnification() else entity.getDefaultZoom(`$this$sightZoomText`.getPlayer() as Entity)
      }

      if (java.lang.Double.isInfinite(var10000) || java.lang.Double.isNaN(var10000) || !(var10000 > 0.0)) {
         throw IllegalStateException(("sight magnification is $var10000").toString())
      } else {
         val var6: Locale = Locale.ROOT
         val var8: Array<Any> = new Object[]{var10000}
         val var12: java.lang.String = java.lang.String.format(var6, "%.1f", Arrays.copyOf(var8, var8.length))
         return var12
      }
   }

   private fun RenderContext.sightRangeText(): String {
      val var10000: VehicleGeometricZeroDistanceClient.ActiveFcsView = VehicleGeometricZeroDistanceClient.activeFcsState(
         `$this$sightRangeText`.getPlayer() as Player
      )
      if (var10000 == null) {
         return "----"
      } else if (var10000.getStatus() != VehicleGeometricZeroWireStatus.SOLUTION) {
         return "----"
      } else {
         val range: java.lang.Double = var10000.getMeasuredRangeBlocks()
         if (range != null) {
            val var4: Double = range
            if (!java.lang.Double.isInfinite(var4) && !java.lang.Double.isNaN(var4) && !(range < 0.0)) {
               val var5: Locale = Locale.ROOT
               val var7: Array<Any> = new Object[]{MathKt.roundToInt(range)}
               val var8: java.lang.String = java.lang.String.format(var5, "%04d", Arrays.copyOf(var7, var7.length))
               return var8
            }
         }

         VehicleReticles.INSTANCE.reportMissingRange("vehicle ${var10000.getVehicleId()} seat ${var10000.getSeatIndex()} range $range")
         return "????"
      }
   }

   private fun drawThirdPersonCross(guiGraphics: GuiGraphics, x: Float, y: Float) {
      val gap: java.lang.Float = Minecraft.getInstance().getWindow().getGuiScale().toFloat()
      val reach: Float = gap.toFloat()
      val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(reach) && !java.lang.Float.isNaN(reach) && reach > 0.0F) gap else null
      val scale: Float = var10000 ?: 1.0F
      val core: Int = RangesKt.coerceAtLeast(Math.round(scale * 0.56F), 1)
      val var15: Int = Math.round(scale * 4.0F)
      val var16: Int = Math.round(scale * 10.5F)
      val var17: Int = -(core / 2)
      val b: Int = -(core / 2) + core
      val pose: PoseStack = guiGraphics.pose()
      pose.pushPose()
      pose.translate(x, y, 0.0F)
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F)

      for (Pair var18 : CollectionsKt.listOf(new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, -1)})) {
         val edge: Int = (var18.component1() as java.lang.Number).toInt()
         val color: Int = (var18.component2() as java.lang.Number).toInt()
         guiGraphics.fill(var17 - edge, -var16 - edge, b + edge, -var15 + edge, color)
         guiGraphics.fill(var17 - edge, var15 - edge, b + edge, var16 + edge, color)
         guiGraphics.fill(-var16 - edge, var17 - edge, -var15 + edge, b + edge, color)
         guiGraphics.fill(var15 - edge, var17 - edge, var16 + edge, b + edge, color)
      }

      pose.popPose()
   }

   private fun RenderContext.drawBarrelEdgeChevron(angle: Double, margin: Int) {
      val var5: Pair = VehicleReticleEdge.edgePoint(
         angle, (double)`$this$drawBarrelEdgeChevron`.getScreenWidth(), (double)`$this$drawBarrelEdgeChevron`.getScreenHeight(), margin.toDouble()
      )
      val tipX: Double = (var5.component1() as java.lang.Number).toDouble()
      val tipY: Double = (var5.component2() as java.lang.Number).toDouble()
      val pointing: Double = -angle

      for (double side : EDGE_CHEVRON_SIDES) {
         val ux: Double = java.lang.Math.cos(pointing + java.lang.Math.PI + side * 0.7)
         val uy: Double = java.lang.Math.sin(pointing + java.lang.Math.PI + side * 0.7)

         for (double offset : EDGE_CHEVRON_STROKE_OFFSETS) {
            this.drawFineLine(
               `$this$drawBarrelEdgeChevron`,
               tipX + -uy * offset,
               tipY + ux * offset,
               tipX + ux * 7.0 + -uy * offset,
               tipY + uy * 7.0 + ux * offset,
               EDGE_CHEVRON_COLOR
            )
         }
      }
   }

   private fun RenderContext.renderAimStateMarker(
      entity: VehicleEntity,
      seatIndex: Int,
      reticle: com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.BarrelReticle? = resolveBarrelAim$default(
            this, `$this$renderAimStateMarker`, entity, seatIndex, 0, false, 12, null
         ),
      drawMarker: Boolean = true
   ) {
      if (reticle != null) {
         val projectedX: Double = reticle.getX()
         val projectedY: Double = reticle.getY()
         val margin: Int = reticle.getClampMargin()
         val x: Double = VehicleReticleEdge.markerCoordinate(projectedX, margin, `$this$renderAimStateMarker`.getScreenWidth())
         val y: Double = VehicleReticleEdge.markerCoordinate(projectedY, margin, `$this$renderAimStateMarker`.getScreenHeight())
         if (drawMarker
            && reticle.getImpactX() != null
            && reticle.getImpactY() != null
            && 0.0 <= projectedX
            && projectedX <= `$this$renderAimStateMarker`.getScreenWidth()
            && 0.0 <= projectedY
            && projectedY <= `$this$renderAimStateMarker`.getScreenHeight()) {
            val color: Int = if (reticle.getLocked()) -528416896 else -520112032
            `$this$renderAimStateMarker`.getGuiGraphics()
               .enableScissor(0, 0, `$this$renderAimStateMarker`.getScreenWidth(), `$this$renderAimStateMarker`.getScreenHeight())
            this.drawFineLine(`$this$renderAimStateMarker`, projectedX, projectedY, reticle.getImpactX(), reticle.getImpactY(), color)
            this.drawFineCircle(`$this$renderAimStateMarker`, reticle.getImpactX(), reticle.getImpactY(), 1.7, color, true)
            `$this$renderAimStateMarker`.getGuiGraphics().disableScissor()
         }

         if (drawMarker) {
            this.drawAimStateMarker(`$this$renderAimStateMarker`, x, y, reticle.getLocked(), entity)
         }
      }
   }

   private fun RenderContext.renderHelicopterBarrelCross(entity: VehicleEntity, seatIndex: Int) {
      if (seatIndex >= 0) {
         val sight: Boolean = AircraftArmamentClient.isSightActive(entity)
         var aim: VehicleCrosshairOverlay.BarrelAim = VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
         val ownChannel: VehicleAimChannel = if (seatIndex == entity.getTurretControllerIndex())
            VehicleAimChannel.TURRET
            else
            (if (seatIndex == entity.getPassengerWeaponStationControllerIndex()) VehicleAimChannel.PASSENGER_WEAPON else null)
         if (ownChannel != null && seatIndex > 0) {
            aim = resolveBarrelAim$default(
               this,
               `$this$renderHelicopterBarrelCross`,
               entity,
               seatIndex,
               0,
               sight
                  || Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON
                     && HelicopterTurretAim.gunner(entity.getVehicleType(), ownChannel, seatIndex),
               4,
               null
            )
         } else if (seatIndex == 0) {
            for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
               if (entity.aimProxyAvailable(centerY)) {
                  val var10000: VehicleAimProxySlot = entity.aimProxySlot(centerY)
                  if (var10000 != null) {
                     aim = this.resolveBarrelAim(`$this$renderHelicopterBarrelCross`, entity, var10000.getSeatIndex(), var10000.getWeaponIndex(), sight)
                     if (aim !is VehicleCrosshairOverlay.BarrelAim.NoBarrel) {
                        break
                     }
                  }
               }
            }
         }

         val var17: Float = `$this$renderHelicopterBarrelCross`.getScreenWidth() / 2.0F
         val var18: Float = `$this$renderHelicopterBarrelCross`.getScreenHeight() / 2.0F
         if (aim is VehicleCrosshairOverlay.BarrelAim.Projected) {
            val camera: VehicleCrosshairOverlay.BarrelReticle = (aim as VehicleCrosshairOverlay.BarrelAim.Projected).getReticle()
            val cameraLook: java.lang.Double = (aim as VehicleCrosshairOverlay.BarrelAim.Projected).getEdgeAngle()
            if (cameraLook != null) {
               this.drawBarrelEdgeChevron(`$this$renderHelicopterBarrelCross`, cameraLook, (aim as VehicleCrosshairOverlay.BarrelAim.Projected).getEdgeMargin())
            } else {
               this.drawPodCross(`$this$renderHelicopterBarrelCross`, camera.getReticleX().toFloat(), camera.getReticleY().toFloat(), camera.getLocked())
            }
         } else if (aim is VehicleCrosshairOverlay.BarrelAim.Behind) {
            this.drawBarrelEdgeChevron(
               `$this$renderHelicopterBarrelCross`,
               (aim as VehicleCrosshairOverlay.BarrelAim.Behind).getEdgeAngle(),
               (aim as VehicleCrosshairOverlay.BarrelAim.Behind).getEdgeMargin()
            )
         } else {
            if (!(aim == VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE)) {
               throw NoWhenBranchMatchedException()
            }

            if (sight) {
               this.drawPodCross(`$this$renderHelicopterBarrelCross`, var17, var18, true)
            } else if (seatIndex == 0 && HelicopterWtSuites.of(entity) == null) {
               val var19: Camera = Minecraft.getInstance().gameRenderer.getMainCamera()
               val var20: Vec3 = Vec3(var19.getLookVector())
               if (this.finiteDirection(var20)) {
                  val var22: FixedWingGunSight = FixedWingGunSight.INSTANCE
                  val var10002: Player = `$this$renderHelicopterBarrelCross`.getPlayer() as Player
                  val var10003: Float = `$this$renderHelicopterBarrelCross`.getPartialTick()
                  val var10004: Vec3 = var19.getPosition()
                  val var10005: Vec3 = entity.getViewVector(`$this$renderHelicopterBarrelCross`.getPartialTick())
                  val ballistic: FixedWingGunSight.Sight = var22.pilotBallisticSight(entity, var10002, var10003, var10004, var10005)
                  if (ballistic.getPoint().subtract(var19.getPosition()).dot(var20.normalize()) > 0.0) {
                     val screen: Vec3 = VectorToolKt.worldToScreen(ballistic.getPoint())
                     if (screen.z > 0.0) {
                        var var14: Double = screen.x
                        if (!java.lang.Double.isInfinite(screen.x) && !java.lang.Double.isNaN(var14)) {
                           var14 = screen.y
                           if (!java.lang.Double.isInfinite(screen.y) && !java.lang.Double.isNaN(var14)) {
                              this.drawPodCross(`$this$renderHelicopterBarrelCross`, screen.x.toFloat(), screen.y.toFloat(), ballistic.getGunSolved())
                           }
                        }
                     }
                  }
               }
            }
         }

         if (sight) {
            this.drawSightCentre(`$this$renderHelicopterBarrelCross`, var17, var18)
         }
      }
   }

   private fun RenderContext.drawPodCross(x: Float, y: Float, laid: Boolean) {
      val gap: java.lang.Float = Minecraft.getInstance().getWindow().getGuiScale().toFloat()
      val reach: Float = gap.toFloat()
      val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(reach) && !java.lang.Float.isNaN(reach) && reach > 0.0F) gap else null
      val scale: Float = var10000 ?: 1.0F
      val core: Int = RangesKt.coerceAtLeast(Math.round(scale * 0.7F), 1)
      val var17: Int = Math.round(scale * 2.5F)
      val var18: Int = Math.round(scale * 9.0F)
      val var19: Int = -(core / 2)
      val b: Int = -(core / 2) + core
      val pose: PoseStack = `$this$drawPodCross`.getGuiGraphics().pose()
      pose.pushPose()
      pose.translate(x, y, 0.0F)
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F)
      val coreColor: Int = if (laid) POD_CROSS_LAID else POD_CROSS_TRANSIT

      for (Pair var20 : CollectionsKt.listOf(new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, coreColor)})) {
         val edge: Int = (var20.component1() as java.lang.Number).toInt()
         val color: Int = (var20.component2() as java.lang.Number).toInt()
         `$this$drawPodCross`.getGuiGraphics().fill(var19 - edge, -var18 - edge, b + edge, -var17 + edge, color)
         `$this$drawPodCross`.getGuiGraphics().fill(var19 - edge, var17 - edge, b + edge, var18 + edge, color)
         `$this$drawPodCross`.getGuiGraphics().fill(-var18 - edge, var19 - edge, -var17 + edge, b + edge, color)
         `$this$drawPodCross`.getGuiGraphics().fill(var17 - edge, var19 - edge, var18 + edge, b + edge, color)
      }

      pose.popPose()
   }

   private fun RenderContext.drawSightCentre(x: Float, y: Float) {
      val near: java.lang.Float = Minecraft.getInstance().getWindow().getGuiScale().toFloat()
      val far: Float = near.toFloat()
      val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(far) && !java.lang.Float.isNaN(far) && far > 0.0F) near else null
      val scale: Float = var10000 ?: 1.0F
      val pose: PoseStack = `$this$drawSightCentre`.getGuiGraphics().pose()
      pose.pushPose()
      pose.translate(x, y, 0.0F)
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F)
      val var13: Int = Math.round(scale * 10.0F)
      val var14: Int = Math.round(scale * 14.0F)
      val var15: Int = Math.max(1, Math.round(scale * 0.5F))

      for (Pair var16 : CollectionsKt.listOf(new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, -1)})) {
         val edge: Int = (var16.component1() as java.lang.Number).toInt()
         val color: Int = (var16.component2() as java.lang.Number).toInt()
         `$this$drawSightCentre`.getGuiGraphics().fill(-var15 - edge, -var14 - edge, var15 + edge, -var13 + edge, color)
         `$this$drawSightCentre`.getGuiGraphics().fill(-var15 - edge, var13 - edge, var15 + edge, var14 + edge, color)
         `$this$drawSightCentre`.getGuiGraphics().fill(-var14 - edge, -var15 - edge, -var13 + edge, var15 + edge, color)
         `$this$drawSightCentre`.getGuiGraphics().fill(var13 - edge, -var15 - edge, var14 + edge, var15 + edge, color)
      }

      pose.popPose()
   }

   private fun RenderContext.resolveBarrelAim(entity: VehicleEntity, seatIndex: Int, proxyWeaponIndex: Int = -1, throughSight: Boolean = false): com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.BarrelAim {
      val provider: VehicleAimReticleProfileProvider = entity as? VehicleAimReticleProfileProvider
      val weaponIndex: Int = if (proxyWeaponIndex >= 0) proxyWeaponIndex else entity.getPrimaryWeaponIndex(seatIndex)
      val var10000: GunData = entity.getGunData(seatIndex, weaponIndex)
      if (var10000 == null) {
         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
      } else if (VehicleWeaponGuidance.isAtgm(var10000) && !var10000.getDefault().getBarrelMarker()) {
         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
      } else {
         run label511@{
            if (provider != null) {
               var103 = provider.getVehicleAimReticleProfile(seatIndex, weaponIndex)
               if (var103 != null) {
                  return@label511
               }
            }

            if (entity.getVehicleType() != VehicleType.HELICOPTER) {
               return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
            }

            var103 = HELICOPTER_BARREL_RETICLE
         }

         var aimProfile: VehicleAimProfile
         var frame: VehicleAimPresentationFrame
         run label512@{
            aimProfile = entity.resolveVehicleAimProfile(seatIndex, weaponIndex)
            frame = if (aimProfile != null)
               entity.resolveAimPresentationFrame(aimProfile.getChannel(), seatIndex, weaponIndex, `$this$resolveBarrelAim`.getPartialTick())
               else
               null
            if (frame != null) {
               var105 = frame.getMuzzle()
               if (var105 != null) {
                  return@label512
               }
            }

            if (proxyWeaponIndex >= 0) {
               val var106: java.lang.String = entity.getGunName(seatIndex, weaponIndex)
               var105 = if (var106 != null) entity.resolveMuzzleFrame(var106, `$this$resolveBarrelAim`.getPartialTick()) else null
            } else {
               if (entity.resolveVehicleFlightStrategy() == null && entity.getVehicleType() != VehicleType.HELICOPTER) {
                  return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
               }

               var105 = entity.resolveMuzzleFrame(`$this$resolveBarrelAim`.getPlayer() as Entity, `$this$resolveBarrelAim`.getPartialTick())
            }

            if (var105 == null) {
               return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
            }
         }

         val origin: Vec3 = var105.getPosition()
         val var59: Vec3 = var105.getDirection()
         if (!(var59.lengthSqr() < 1.0E-6)) {
            var actualDirection: Double = var59.x
            if (!java.lang.Double.isInfinite(var59.x) && !java.lang.Double.isNaN(actualDirection)) {
               actualDirection = var59.y
               if (!java.lang.Double.isInfinite(var59.y) && !java.lang.Double.isNaN(actualDirection)) {
                  actualDirection = var59.z
                  if (!java.lang.Double.isInfinite(var59.z) && !java.lang.Double.isNaN(actualDirection)) {
                     val var62: Vec3 = var59.normalize()
                     val camera: Camera = Minecraft.getInstance().gameRenderer.getMainCamera()
                     val var63: Vec3 = Vec3(camera.getLookVector())
                     if (!this.finiteDirection(var63)) {
                        return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
                     }

                     var zero: VehicleGeometricZeroDistanceClient.ActiveFcsView
                     var var64: VehicleGunnerSightClient.Sight
                     run label467@{
                        var64 = if (entity.resolveVehicleFlightStrategy() != null && !throughSight)
                           null
                           else
                           VehicleGunnerSightClient.INSTANCE
                              .frameSight(entity, `$this$resolveBarrelAim`.getPlayer() as Player, `$this$resolveBarrelAim`.getPartialTick())
                        zero = VehicleGeometricZeroDistanceClient.activeFcsState(`$this$resolveBarrelAim`.getPlayer() as Player)
                        if (zero != null) {
                           val zeroElevation: VehicleGeometricZeroDistanceClient.ActiveFcsView = if (zero.getStatus() === VehicleGeometricZeroWireStatus.SOLUTION)
                              zero
                              else
                              null
                           if (zeroElevation != null) {
                              var107 = zeroElevation.getMeasuredRangeBlocks()
                              return@label467
                           }
                        }

                        var107 = null
                     }

                     run label461@{
                        if (zero != null) {
                           val impact: VehicleGeometricZeroDistanceClient.ActiveFcsView = if (zero.getStatus() === VehicleGeometricZeroWireStatus.SOLUTION)
                              zero
                              else
                              null
                           if (impact != null) {
                              var108 = impact.getElevationOffsetDegrees()
                              return@label461
                           }
                        }

                        var108 = null
                     }

                     label454@
                     if (var64 != null && var107 != null) {
                        val var110: NominalShotSnapshot = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(
                              entity, `$this$resolveBarrelAim`.getPlayer() as Entity, `$this$resolveBarrelAim`.getPartialTick()
                           )
                           .getSnapshot()
                        if (var110 != null) {
                           val var111: NominalShotSnapshot = if (var110.getSelectedWeaponIndex() == weaponIndex) var110 else null
                           if (var111 != null) {
                              var109 = VehicleRangeBallistics.INSTANCE.atRangePlane(var111, var64.getOrigin(), var64.getDirection(), var107)
                              break@label454
                           }
                        }

                        var109 = null
                     } else {
                        var109 = null
                     }

                     var var67: Vec3
                     run label435@{
                        var67 = if (frame == null
                              || frame.getChannel() != VehicleAimChannel.TURRET
                                 && (
                                    frame.getChannel() != VehicleAimChannel.PASSENGER_WEAPON
                                       || !HelicopterTurretAim.gunner(entity.getVehicleType(), frame.getChannel(), seatIndex)
                                 ))
                           null
                           else
                           frame.getMuzzle().getPosition()
                        if (frame != null) {
                           val var71: java.lang.Float = frame.getLaidRangeBlocks()
                           val var74: Float = var71.toFloat()
                           val var112: java.lang.Float = if (!java.lang.Float.isInfinite(var74) && !java.lang.Float.isNaN(var74) && var74 > 0.0F)
                              var71
                              else
                              null
                           if (var112 != null) {
                              var113 = var112.toFloat().toDouble()
                              return@label435
                           }
                        }

                        var113 = null
                     }

                     run label418@{
                        val var114: Vec3 = if (var64 != null)
                           var64.getOrigin()
                              .add(
                                 var64.getDirection()
                                    .scale(
                                       if (var107 != null)
                                          resolveBarrelAim$laidRange(var64, var67, entity, `$this$resolveBarrelAim`, var107)
                                          else
                                          var113 ?: resolveBarrelAim$laidRange(var64, var67, entity, `$this$resolveBarrelAim`, var64.getRange())
                                    )
                              )
                           else
                           null
                        if (var114 != null) {
                           val var115: VehicleSightConvergence = VehicleSightConvergence.INSTANCE
                           var116 = var115.borePointNear(origin, var62, var114)
                           if (var116 != null) {
                              return@label418
                           }
                        }

                        var116 = origin.add(var62.scale(160.0))
                     }

                     if (var116.subtract(camera.getPosition()).dot(var63.normalize()) <= 0.0) {
                        return this.behindBarrelAim(`$this$resolveBarrelAim`, var116, var103.getClampMarginPixels())
                     }

                     val var72: Vec3 = VectorToolKt.worldToScreen(var116)
                     val var76: Double = var72.x
                     val var78: Double = var72.y
                     if (!java.lang.Double.isInfinite(var72.x)
                        && !java.lang.Double.isNaN(var76)
                        && !java.lang.Double.isInfinite(var78)
                        && !java.lang.Double.isNaN(var78)) {
                        if (var72.z <= 0.0) {
                           return this.behindBarrelAim(`$this$resolveBarrelAim`, var116, var103.getClampMarginPixels())
                        }

                        val lead: VehicleAimLead.Lead = if (var64 != null)
                           VehicleGunnerSightClient.INSTANCE
                              .ledBore(entity, `$this$resolveBarrelAim`.getPlayer() as Player, frame, var64, `$this$resolveBarrelAim`.getPartialTick())
                           else
                           null
                        label395@
                        if (var64 != null && lead != null) {
                           val var119: VehicleSightConvergence = VehicleSightConvergence.INSTANCE
                           val var10001: Vec3 = lead.getMuzzle()
                           val var10002: Vec3 = lead.getDirection()
                           val var131: Vec3 = var64.getOrigin()
                              .add(
                                 var64.getDirection()
                                    .scale(
                                       if (var107 != null)
                                          resolveBarrelAim$laidRange(var64, var67, entity, `$this$resolveBarrelAim`, var107.toDouble())
                                          else
                                          lead.pairedRange(var113)
                                    )
                              )
                           val commandDirection: Vec3 = var119.borePointNear(var10001, var10002, var131)
                           if (commandDirection != null) {
                              val var80: Vec3 = if (commandDirection.subtract(camera.getPosition()).dot(var63.normalize()) > 0.0) commandDirection else null
                              if (var80 != null) {
                                 val cameraOrigin: Vec3 = VectorToolKt.worldToScreen(var80)
                                 if (cameraOrigin != null) {
                                    run label379@{
                                       var var40: Double = cameraOrigin.x
                                       if (!java.lang.Double.isInfinite(cameraOrigin.x) && !java.lang.Double.isNaN(var40)) {
                                          var40 = cameraOrigin.y
                                          if (!java.lang.Double.isInfinite(cameraOrigin.y) && !java.lang.Double.isNaN(var40)) {
                                             var120 = true
                                             return@label379
                                          }
                                       }

                                       var120 = false
                                    }

                                    var118 = if (var120) cameraOrigin else null
                                    break@label395
                                 }
                              }
                           }

                           var118 = null
                        } else {
                           var118 = null
                        }

                        var121 = if (var64 != null)
                           VehicleSightConvergence.INSTANCE
                              .direction(
                                 origin,
                                 var64.getOrigin(),
                                 var64.getDirection(),
                                 resolveBarrelAim$laidRange(var64, var67, entity, `$this$resolveBarrelAim`, var64.getRange())
                              )
                           else
                           null
                        label368@
                        if (var121 == null) {
                           val var122: Vec3 = `$this$resolveBarrelAim`.getPlayer().getViewVector(`$this$resolveBarrelAim`.getPartialTick())
                           if (var122 != null) {
                              val var123: Vec3 = if (this.finiteDirection(var122)) var122 else null
                              if (var123 != null) {
                                 var121 = var123.normalize()
                                 break@label368
                              }
                           }

                           var121 = null
                        }

                        var var81: Boolean
                        run label355@{
                           var81 = var121 != null
                              && aimProfile != null
                              && java.lang.Math.toDegrees(java.lang.Math.acos(RangesKt.coerceIn(var62.dot(var121), -1.0, 1.0)))
                                 <= aimProfile.getLockToleranceDegrees()
                           val var82: Vec3 = camera.getPosition()
                           val cameraDirection: Vec3 = var63.normalize()
                           if (var109 != null) {
                              val var86: Vec3 = if (var109.subtract(var82).dot(cameraDirection) > 0.0) var109 else null
                              if (var86 != null) {
                                 val var90: Vec3 = VectorToolKt.worldToScreen(var86)
                                 if (var90 != null) {
                                    run label343@{
                                       var reticleY: Double = var90.x
                                       if (!java.lang.Double.isInfinite(var90.x) && !java.lang.Double.isNaN(reticleY)) {
                                          reticleY = var90.y
                                          if (!java.lang.Double.isInfinite(var90.y) && !java.lang.Double.isNaN(reticleY)) {
                                             var125 = true
                                             return@label343
                                          }
                                       }

                                       var125 = false
                                    }

                                    var124 = if (var125) var90 else null
                                    return@label355
                                 }
                              }
                           }

                           var124 = null
                        }

                        val var92: Boolean = frame != null
                           && !frame.getContinuityReprojected()
                           && frame.getAim().getLockedDiagnostic()
                           && (if (var107 != null) var124 != null else var81)
                           && java.lang.Math.hypot(
                                 (if (var124 != null) var124.x else var76) - (double)`$this$resolveBarrelAim`.getScreenWidth() / 2.0,
                                 (if (var124 != null) var124.y else var78) - (double)`$this$resolveBarrelAim`.getScreenHeight() / 2.0
                              )
                              <= var103.getCenterSnapPixels()
                        var var93: Double = (if (var124 != null) var124.x else var76) + (if (var118 != null) var118.x - var76 else 0.0)
                        val var127: Double = if (var124 != null) var124.y else var78
                        val var130: Double = if (var118 != null) var118.y - var78 else 0.0
                        var var96: Double = var127 + (if (var118 != null) var118.y - var78 else 0.0)
                        if (java.lang.Math.hypot(
                              var93 - (double)`$this$resolveBarrelAim`.getScreenWidth() / 2.0,
                              var127 + var130 - (double)`$this$resolveBarrelAim`.getScreenHeight() / 2.0
                           )
                           <= 1.0) {
                           var93 = `$this$resolveBarrelAim`.getScreenWidth() / 2.0
                           var96 = `$this$resolveBarrelAim`.getScreenHeight() / 2.0
                        }

                        val edgeAngle: java.lang.Double = VehicleReticleEdge.edgeAngle(
                           0.0,
                           0.0,
                           1.0,
                           var93,
                           var96,
                           (double)`$this$resolveBarrelAim`.getScreenWidth(),
                           (double)`$this$resolveBarrelAim`.getScreenHeight(),
                           lastBarrelEdgeAngle
                        )
                        if (edgeAngle != null) {
                           lastBarrelEdgeAngle = edgeAngle
                        }

                        val var128: java.lang.Double
                        if (var124 == null) {
                           var128 = null
                        } else {
                           var128 = var108
                           if (var108 == null) {
                              throw IllegalStateException(
                                 ("fire-control impact point without an elevation offset (vehicle ${entity.getId()} seat $seatIndex)").toString()
                              )
                           }
                        }

                        return VehicleCrosshairOverlay.BarrelAim.Projected(
                           VehicleCrosshairOverlay.BarrelReticle(
                              var76,
                              var78,
                              var92,
                              if (var124 != null) var124.x else null,
                              if (var124 != null) var124.y else null,
                              var103.getClampMarginPixels(),
                              var93,
                              var96,
                              var128
                           ),
                           edgeAngle
                        )
                     }

                     return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
                  }
               }
            }
         }

         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
      }
   }

   private fun RenderContext.behindBarrelAim(point: Vec3, margin: Int): com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.BarrelAim {
      if (ClientEventHandler.modelViewMatrix == null) {
         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
      } else {
         val view: Matrix4f = ClientEventHandler.modelViewMatrix
         if (ClientEventHandler.projectionMatrix == null) {
            return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
         } else {
            val projection: Matrix4f = ClientEventHandler.projectionMatrix
            val relative: Vec3 = point.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())
            val clip: Vector4d = Vector4d(relative.x, relative.y, relative.z, 1.0)
            clip.mul(view as Matrix4fc)
            clip.mul(projection as Matrix4fc)
            val right: Double = clip.x * `$this$behindBarrelAim`.getScreenWidth()
            val up: Double = clip.y * `$this$behindBarrelAim`.getScreenHeight()
            val forward: Double = clip.w * `$this$behindBarrelAim`.getScreenHeight() * projection.m11()
            if (!java.lang.Double.isInfinite(right)
               && !java.lang.Double.isNaN(right)
               && !java.lang.Double.isInfinite(up)
               && !java.lang.Double.isNaN(up)
               && !java.lang.Double.isInfinite(forward)
               && !java.lang.Double.isNaN(forward)) {
               val var10000: java.lang.Double = VehicleReticleEdge.edgeAngle(
                  right,
                  up,
                  forward,
                  java.lang.Double.NaN,
                  java.lang.Double.NaN,
                  (double)`$this$behindBarrelAim`.getScreenWidth(),
                  (double)`$this$behindBarrelAim`.getScreenHeight(),
                  lastBarrelEdgeAngle
               )
               if (var10000 != null) {
                  val angle: Double = var10000
                  lastBarrelEdgeAngle = angle
                  return VehicleCrosshairOverlay.BarrelAim.Behind(angle, margin)
               } else {
                  return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
               }
            } else {
               return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE
            }
         }
      }
   }

   private fun RenderContext.renderCcipIndicator(entity: VehicleEntity) {
      if (!VehicleCcipPresentation.impactIndicatorsEnabled()) {
         ccipScreenSmoother.reset()
      } else {
         val var10000: VehicleCcipPresentation.View = VehicleCcipPresentation.activeView(
            `$this$renderCcipIndicator`.getPlayer() as Player, `$this$renderCcipIndicator`.getPartialTick()
         )
         if (var10000 == null) {
            ccipScreenSmoother.reset()
         } else {
            val result: NominalShotResult = var10000.getResult()
            if (result.getStatus() != NominalShotStatus.IMPACT && result.getStatus() != NominalShotStatus.WATER_SURFACE_IMPACT) {
               ccipScreenSmoother.reset()
               VehicleCcipPresentation.reportProjection(
                  `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.NOT_EVALUATED
               )
            } else {
               val impact: Vec3 = VehicleCcipPresentation.presentationPoint()
               if (impact != null) {
                  var toPoint: Double = impact.x
                  if (!java.lang.Double.isInfinite(impact.x) && !java.lang.Double.isNaN(toPoint)) {
                     toPoint = impact.y
                     if (!java.lang.Double.isInfinite(impact.y) && !java.lang.Double.isNaN(toPoint)) {
                        toPoint = impact.z
                        if (!java.lang.Double.isInfinite(impact.z) && !java.lang.Double.isNaN(toPoint)) {
                           val var14: Vec3 = impact.subtract(`$this$renderCcipIndicator`.getCameraPos())
                           val look: Vec3 = Vec3(`$this$renderCcipIndicator`.getCamera().getLookVector())
                           if (!(look.lengthSqr() <= 1.0E-8) && !(var14.dot(look.normalize()) <= 0.0)) {
                              val projected: Vec3 = VectorToolKt.worldToScreen(impact)
                              var x: Double = projected.x
                              if (!java.lang.Double.isInfinite(projected.x) && !java.lang.Double.isNaN(x)) {
                                 x = projected.y
                                 if (!java.lang.Double.isInfinite(projected.y) && !java.lang.Double.isNaN(x)) {
                                    if (!(projected.x < 0.0)
                                       && !(projected.x >= `$this$renderCcipIndicator`.getScreenWidth())
                                       && !(projected.y < 0.0)
                                       && !(projected.y >= `$this$renderCcipIndicator`.getScreenHeight())) {
                                       if (!(projected.x < 8.0)
                                          && !(projected.x >= `$this$renderCcipIndicator`.getScreenWidth() - 8)
                                          && !(projected.y < 8.0)
                                          && !(projected.y >= `$this$renderCcipIndicator`.getScreenHeight() - 8)) {
                                          val var18: VehicleCrosshairOverlay.CcipScreenSmoother = ccipScreenSmoother
                                          val var10001: Level = entity.level()
                                          val var10002: UUID = `$this$renderCcipIndicator`.getPlayer().getUUID()
                                          val var10003: Int = entity.getId()
                                          val var10004: UUID = entity.getUUID()
                                          if (!var18.update(
                                             var10001,
                                             var10002,
                                             var10003,
                                             var10004,
                                             var10000.getSeatIndex(),
                                             var10000.getSelectedWeaponIndex(),
                                             var10000.getWeaponName(),
                                             result.getStatus(),
                                             projected.x,
                                             projected.y,
                                             RangesKt.coerceIn((double)`$this$renderCcipIndicator`.getMc().getDeltaFrameTime() / 20.0, 0.0, 0.25)
                                          )) {
                                             VehicleCcipPresentation.reportProjection(
                                                `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE
                                             )
                                             return
                                          }

                                          val var17: Int = MathKt.roundToInt(ccipScreenSmoother.getX())
                                          val y: Int = MathKt.roundToInt(ccipScreenSmoother.getY())
                                          if (8 <= var17
                                             && var17 < `$this$renderCcipIndicator`.getScreenWidth() - 8
                                             && 8 <= y
                                             && y < `$this$renderCcipIndicator`.getScreenHeight() - 8) {
                                             VehicleCcipPresentation.reportProjection(
                                                `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.VISIBLE
                                             )
                                             val texture: ResourceLocation = if (CollectionsKt.contains(GROUND_CCIP_TYPES, entity.getVehicleType()))
                                                CCIP_TANK_TEXTURE
                                                else
                                                CCIP_TEXTURE
                                             `$this$renderCcipIndicator`.getGuiGraphics().blit(texture, var17 - 8, y - 8, 0.0F, 0.0F, 16, 16, 16, 16)
                                             return
                                          }

                                          ccipScreenSmoother.reset()
                                          VehicleCcipPresentation.reportProjection(
                                             `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.MARGIN_CLIPPED
                                          )
                                          return
                                       }

                                       ccipScreenSmoother.reset()
                                       VehicleCcipPresentation.reportProjection(
                                          `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.MARGIN_CLIPPED
                                       )
                                       return
                                    }

                                    ccipScreenSmoother.reset()
                                    VehicleCcipPresentation.reportProjection(
                                       `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.OFFSCREEN
                                    )
                                    return
                                 }
                              }

                              ccipScreenSmoother.reset()
                              VehicleCcipPresentation.reportProjection(
                                 `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE
                              )
                              return
                           }

                           ccipScreenSmoother.reset()
                           VehicleCcipPresentation.reportProjection(
                              `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.BEHIND_CAMERA
                           )
                           return
                        }
                     }
                  }
               }

               ccipScreenSmoother.reset()
               VehicleCcipPresentation.reportProjection(
                  `$this$renderCcipIndicator`.getPlayer() as Player, VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE
               )
            }
         }
      }
   }

   private fun finiteDirection(direction: Vec3): Boolean {
      var var2: Double = direction.x
      if (!java.lang.Double.isInfinite(direction.x) && !java.lang.Double.isNaN(var2)) {
         var2 = direction.y
         if (!java.lang.Double.isInfinite(direction.y) && !java.lang.Double.isNaN(var2)) {
            var2 = direction.z
            if (!java.lang.Double.isInfinite(direction.z) && !java.lang.Double.isNaN(var2) && direction.lengthSqr() > 1.0E-8) {
               return true
            }
         }
      }

      return false
   }

   private fun RenderContext.drawAimStateMarker(x: Double, y: Double, locked: Boolean, entity: VehicleEntity) {
      val texture: ResourceLocation = this.resolvePhysicalCrosshairTexture(entity, locked)
      if (!(texture == CROSSHAIR_B_TEXTURE)) {
         val var10000: java.lang.String = texture.getPath()
         val var10001: java.lang.String = CROSSHAIR_B_TEXTURE.getPath()
         if (!(var10000 == "${StringsKt.removeSuffix(var10001, ".png")}_locked.png")) {
            RenderHelper.blit(
               `$this$drawAimStateMarker`.getGuiGraphics().pose(),
               texture,
               (float)(x - 16.toDouble()),
               (float)(y - 16.toDouble()),
               0.0F,
               0.0F,
               32.0F,
               32.0F,
               32.0F,
               32.0F,
               1.0F
            )
            return
         }
      }

      this.drawFineCircle(`$this$drawAimStateMarker`, x, y, 3.2, if (locked) -259981440 else -251676576, false)
   }

   private fun RenderContext.drawFineLine(x: Double, y: Double, endX: Double, endY: Double, color: Int) {
      val length: Double = java.lang.Math.hypot(endX - x, endY - y)
      if (!java.lang.Double.isInfinite(length)
         && !java.lang.Double.isNaN(length)
         && !(length > 4.0 * (`$this$drawFineLine`.getScreenWidth() + `$this$drawFineLine`.getScreenHeight()))) {
         val pose: PoseStack = `$this$drawFineLine`.getGuiGraphics().pose()
         pose.pushPose()
         pose.translate(x, y, 0.0)
         pose.mulPose(Axis.ZP.rotation(java.lang.Math.atan2(endY - y, endX - x).toFloat()))
         pose.scale(0.25F, 0.25F, 1.0F)
         `$this$drawFineLine`.getGuiGraphics().fill(0, -1, RangesKt.coerceAtLeast(MathKt.roundToInt(length * 4.toDouble()), 1), 1, color)
         pose.popPose()
      }
   }

   private fun RenderContext.drawFineCircle(x: Double, y: Double, radius: Double, color: Int, filled: Boolean) {
      if (filled) {
         val i: PoseStack = `$this$drawFineCircle`.getGuiGraphics().pose()
         i.pushPose()
         i.translate(x, y, 0.0)
         i.scale(0.25F, 0.25F, 1.0F)
         val a: Double = radius * 4
         var b: Int = -((radius * 4).toInt())
         val var14: Int = (radius * 4).toInt()
         if (b <= a.toInt()) {
            while (true) {
               val half: Int = MathKt.roundToInt(java.lang.Math.sqrt(RangesKt.coerceAtLeast(a * a - (b * b).toDouble(), 0.0)))
               `$this$drawFineCircle`.getGuiGraphics().fill(-half, b, half + 1, b + 1, color)
               if (b == var14) {
                  break
               }

               b++
            }
         }

         i.popPose()
      } else {
         for (int i = 0; i < 40; i++) {
            this.drawFineLine(
               `$this$drawFineCircle`,
               x + java.lang.Math.cos(var16.toDouble() * java.lang.Math.PI / 20.toDouble()) * radius,
               y + java.lang.Math.sin(var16.toDouble() * java.lang.Math.PI / 20.toDouble()) * radius,
               x + java.lang.Math.cos((var16 + 1).toDouble() * java.lang.Math.PI / 20.toDouble()) * radius,
               y + java.lang.Math.sin((var16 + 1).toDouble() * java.lang.Math.PI / 20.toDouble()) * radius,
               color
            )
         }
      }
   }

   private fun resolvePhysicalCrosshairTexture(entity: VehicleEntity, locked: Boolean): ResourceLocation {
      val manager: ResourceManager = Minecraft.getInstance().getResourceManager()
      if (manager != physicalCrosshairResourceManager) {
         physicalCrosshairResourceManager = manager
         physicalCrosshairResourceCache.clear()
      }

      var var10000: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
      if (ClientEventHandler.zoomVehicle) {
         val base: ResourceLocation = ResourceLocation(
            var10000.getNamespace(), "textures/overlay/vehicle/crosshair/${var10000.getPath()}_physical_zoom.png"
         )
         val var10: VehicleCrosshairOverlay = INSTANCE
         var10000 = if (var10.hasPhysicalCrosshairResource(manager, base)) base else null
      } else {
         var10000 = null
      }

      var10000 = var10000
      if (var10000 == null) {
         var10000 = CROSSHAIR_B_TEXTURE
      }

      if (!locked) {
         return var10000
      } else {
         val var10002: java.lang.String = var10000.getNamespace()
         val var10003: java.lang.String = var10000.getPath()
         val lockedTexture: ResourceLocation = ResourceLocation(var10002, "${StringsKt.removeSuffix(var10003, ".png")}_locked.png")
         return if (this.hasPhysicalCrosshairResource(manager, lockedTexture)) lockedTexture else var10000
      }
   }

   private fun hasPhysicalCrosshairResource(manager: ResourceManager, location: ResourceLocation): Boolean {
      val var10000: java.lang.String = location.toString()
      val present: java.lang.Boolean = physicalCrosshairResourceCache.get(var10000)
      if (present != null) {
         return present
      } else {
         if (physicalCrosshairResourceCache.size() >= 128) {
            val `$this$hasPhysicalCrosshairResource_u24lambda_u2434`: java.util.Iterator = physicalCrosshairResourceCache.entrySet().iterator()
            if (`$this$hasPhysicalCrosshairResource_u24lambda_u2434`.hasNext()) {
               `$this$hasPhysicalCrosshairResource_u24lambda_u2434`.next()
               `$this$hasPhysicalCrosshairResource_u24lambda_u2434`.remove()
            }
         }

         var var9: Boolean
         try {
            var9 = manager.getResource(location).isPresent()
         } catch (var8: RuntimeException) {
            var9 = false
         }

         physicalCrosshairResourceCache.put(var10000, var9)
         return var9
      }
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }

   @JvmStatic
   fun `render$lambda$1`(`$finalCrosshairPath`: java.lang.String, logger: Logger) {
      logger.error("Failed to load crosshair texture for {}", `$finalCrosshairPath`)
   }

   @JvmStatic
   fun `resolveBarrelAim$laidRange`(
      sight: VehicleGunnerSightClient.Sight, turretMuzzle: Vec3, `$entity`: VehicleEntity, `$this_resolveBarrelAim`: RenderContext, range: Double
   ): Double {
      return if (sight != null && turretMuzzle != null)
         VehicleSightConvergence.INSTANCE
            .turretConvergenceRange(`$entity`, turretMuzzle, sight.getOrigin(), sight.getDirection(), range, `$this_resolveBarrelAim`.getPartialTick())
         else
         range
   }

   private sealed class BarrelAim protected constructor() {
      public open val edgeAngle: Double?
         public open get() {
            return null
         }


      public open val edgeMargin: Int
         public open get() {
            return 0
         }


      public class Behind(edgeAngle: Double, edgeMargin: Int) : VehicleCrosshairOverlay.BarrelAim() {
         public open val edgeAngle: Double
         public open val edgeMargin: Int

         init {
            this.edgeAngle = edgeAngle
            this.edgeMargin = edgeMargin
         }
      }

      public object NoBarrel : VehicleCrosshairOverlay.BarrelAim()

      public class Projected(reticle: com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.BarrelReticle, edgeAngle: Double?) : VehicleCrosshairOverlay.BarrelAim() {
         public final val reticle: com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.BarrelReticle
         public open val edgeAngle: Double?

         public open val edgeMargin: Int
            public open get() {
               return this.reticle.getClampMargin()
            }


         init {
            this.reticle = reticle
            this.edgeAngle = edgeAngle
         }
      }
   }

   private class BarrelReticle(x: Double,
      y: Double,
      locked: Boolean,
      impactX: Double?,
      impactY: Double?,
      clampMargin: Int,
      reticleX: Double,
      reticleY: Double,
      solutionElevationDegrees: Double?
   ) {
      public final val x: Double
      public final val y: Double
      public final val locked: Boolean
      public final val impactX: Double?
      public final val impactY: Double?
      public final val clampMargin: Int
      public final val reticleX: Double
      public final val reticleY: Double
      public final val solutionElevationDegrees: Double?

      init {
         this.x = x
         this.y = y
         this.locked = locked
         this.impactX = impactX
         this.impactY = impactY
         this.clampMargin = clampMargin
         this.reticleX = reticleX
         this.reticleY = reticleY
         this.solutionElevationDegrees = solutionElevationDegrees
      }
   }

   private class CcipScreenSmoother {
      private final var levelReference: Any?
      private final var playerUuid: UUID?
      private final var vehicleId: Int
      private final var vehicleUuid: UUID?
      private final var seatIndex: Int = -1
      private final var selectedWeaponIndex: Int = -1
      private final var weaponName: String?
      private final var status: NominalShotStatus?
      private final var initialized: Boolean

      public final var x: Double
         private set

      public final var y: Double
         private set

      public fun reset() {
         this.levelReference = null
         this.playerUuid = null
         this.vehicleUuid = null
         this.weaponName = null
         this.status = null
         this.seatIndex = -1
         this.selectedWeaponIndex = -1
         this.vehicleId = 0
         this.initialized = false
         this.x = 0.0
         this.y = 0.0
      }

      public fun update(
         level: Any,
         nextPlayerUuid: UUID,
         nextVehicleId: Int,
         nextVehicleUuid: UUID,
         nextSeatIndex: Int,
         nextSelectedWeaponIndex: Int,
         nextWeaponName: String,
         nextStatus: NominalShotStatus,
         targetX: Double,
         targetY: Double,
         deltaSeconds: Double
      ): Boolean {
         if (!java.lang.Double.isInfinite(targetX)
            && !java.lang.Double.isNaN(targetX)
            && !java.lang.Double.isInfinite(targetY)
            && !java.lang.Double.isNaN(targetY)) {
            if (!this.initialized
               || this.levelReference != level
               || !(this.playerUuid == nextPlayerUuid)
               || this.vehicleId != nextVehicleId
               || !(this.vehicleUuid == nextVehicleUuid)
               || this.seatIndex != nextSeatIndex
               || this.selectedWeaponIndex != nextSelectedWeaponIndex
               || !(this.weaponName == nextWeaponName)
               || this.status != nextStatus) {
               this.levelReference = level
               this.playerUuid = nextPlayerUuid
               this.vehicleId = nextVehicleId
               this.vehicleUuid = nextVehicleUuid
               this.seatIndex = nextSeatIndex
               this.selectedWeaponIndex = nextSelectedWeaponIndex
               this.weaponName = nextWeaponName
               this.status = nextStatus
               this.x = targetX
               this.y = targetY
               this.initialized = true
               return true
            } else {
               val distance: Double = java.lang.Math.hypot(targetX - this.x, targetY - this.y)
               if (!java.lang.Double.isInfinite(distance) && !java.lang.Double.isNaN(distance) && !(distance >= 96.0)) {
                  val alpha: Double = RangesKt.coerceIn(1.0 - java.lang.Math.exp(-18.0 * RangesKt.coerceIn(deltaSeconds, 0.0, 0.25)), 0.0, 1.0)
                  this.x = this.x + (targetX - this.x) * alpha
                  this.y = this.y + (targetY - this.y) * alpha
                  if (java.lang.Math.hypot(targetX - this.x, targetY - this.y) <= 0.25) {
                     this.x = targetX
                     this.y = targetY
                  }

                  var var20: Double = this.x
                  if (!java.lang.Double.isInfinite(this.x) && !java.lang.Double.isNaN(var20)) {
                     var20 = this.y
                     if (!java.lang.Double.isInfinite(this.y) && !java.lang.Double.isNaN(var20)) {
                        return true
                     }
                  }

                  return false
               } else {
                  this.x = targetX
                  this.y = targetY
                  return true
               }
            }
         } else {
            this.reset()
            return false
         }
      }
   }

   private class HudRay(origin: Vec3, direction: Vec3) {
      public final val origin: Vec3
      public final val direction: Vec3

      init {
         this.origin = origin
         this.direction = direction
      }
   }
}
