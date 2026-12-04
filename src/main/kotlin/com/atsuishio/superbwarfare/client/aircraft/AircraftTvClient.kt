package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera
import com.atsuishio.superbwarfare.client.camera.TvCameraLook
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderHandEvent
import net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Vector3f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftTvClient {
   private const val EYE_AHEAD: Double = 0.35
   private const val MAX_ZOOM: Double = 8.0
   private final var munitionId: Int = -1
   private final var owner: VehicleEntity?
   private final var level: Any?
   private final var yaw: Double
   private final var pitch: Double
   private final var zoom: Double = 1.0
   private final var previousView: CameraType?
   private final var missing: Int
   private final var seen: Boolean
   private final var lastEye: Vec3?
   private final var previousHeading: Vec3?
   private final var currentHeading: Vec3?

   @JvmStatic
   public fun active(): Boolean {
      return munitionId >= 0
   }

   @JvmStatic
   public fun activeFor(vehicle: VehicleEntity?): Boolean {
      return active() && vehicle != null && owner === vehicle
   }

   @JvmStatic
   public fun magnification(): Double? {
      return if (active()) zoom else null
   }

   public fun begin(json: JsonObject, vehicle: VehicleEntity) {
      val mc: Minecraft = Minecraft.getInstance()
      val var10000: JsonElement = json.get("TvMunition")
      if (var10000 != null) {
         val id: Int = var10000.getAsInt()
         if (!active()) {
            previousView = mc.options.getCameraType()
         }

         run label43@{
            munitionId = id
            owner = vehicle
            level = mc.level
            missing = 0
            seen = false
            zoom = 1.0
            VehicleFreeCameraController.clearForSensorView()
            ClientMouseHandler.resetFreeCameraSampling()
            previousHeading = null
            currentHeading = null
            val munition: Entity = if (mc.level != null) mc.level.getEntity(id) else null
            if (munition != null) {
               var14 = munition.position()
               if (var14 != null) {
                  return@label43
               }
            }

            var14 = mc.gameRenderer.getMainCamera().getPosition()
         }

         run label38@{
            val point: Vec3 = AircraftArmamentRegistry.INSTANCE.vector(json.get("TvPoint"))
            if (point != null) {
               val var15: Vec3 = point.subtract(var14)
               if (var15 != null) {
                  val var16: Vec3 = if (var15.lengthSqr() > 1.0) var15 else null
                  if (var16 != null) {
                     var17 = var16.normalize()
                     if (var17 != null) {
                        return@label38
                     }
                  }
               }
            }

            val var13: Vector3f = mc.gameRenderer.getMainCamera().getLookVector()
            var17 = Vec3(var13.x(), var13.y(), var13.z())
         }

         yaw = Math.toDegrees(Math.atan2(-var17.x, var17.z))
         pitch = Math.toDegrees(Math.atan2(-var17.y, Math.hypot(var17.x, var17.z)))
         mc.options.setCameraType(CameraType.FIRST_PERSON)
         FixedWingDynamicCamera.INSTANCE.reset()
      }
   }

   public fun end() {
      if (active()) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level === level && (if (mc.player != null) mc.player.getVehicle() else null) === owner) {
            val var10000: AircraftArmamentClient = AircraftArmamentClient.INSTANCE
            val var2: JsonObject = JsonObject()
            var2.addProperty("Entity", munitionId)
            var2.addProperty("Release", true)
            var10000.request("TV", var2)
         }

         munitionId = -1
         owner = null
         lastEye = null
         ClientMouseHandler.resetFreeCameraSampling()
         if (mc.options.getCameraType() === CameraType.FIRST_PERSON) {
            if (previousView != null) {
               mc.options.setCameraType(previousView)
            }
         }

         previousView = null
         FixedWingDynamicCamera.INSTANCE.reset()
      }
   }

   private fun munition(): Entity? {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val var4: Entity = var10000.getEntity(munitionId)
         if (var4 != null) {
            return if (!var4.isRemoved() && !ClientProjectileTerrainImpacts.hidden(var4)) var4 else null
         }
      }

      return null
   }

   @JvmStatic
   public fun hidesInView(entity: Entity): Boolean {
      return munitionId >= 0 && entity.getId() == munitionId && entity.level() === level
   }

   @JvmStatic
   public fun viewedMunition(): Entity? {
      return if (active()) INSTANCE.munition() else null
   }

   private fun rawHeading(munition: Entity): Vec3 {
      val var2: Vec3 = munition.getDeltaMovement()
      var var10000: Vec3 = if (var2.lengthSqr() > 1.0E-4) var2 else null
      if (var10000 != null) {
         var10000 = var10000.normalize()
         if (var10000 != null) {
            return var10000
         }
      }

      val var5: Vec3 = Vec3(munition.getX() - munition.xo, munition.getY() - munition.yo, munition.getZ() - munition.zo)
      val var8: Vec3 = if (var5.lengthSqr() > 1.0E-4) var5 else null
      var10000 = if (var8 != null) var8.normalize() else null
      if (var10000 == null) {
         var10000 = munition.getLookAngle()
      }

      return var10000
   }

   private fun heading(munition: Entity): Vec3 {
      var var10000: Vec3 = currentHeading
      if (currentHeading == null) {
         var10000 = this.rawHeading(munition)
      }

      return var10000
   }

   private fun heading(munition: Entity, partial: Float): Vec3 {
      if (previousHeading == null) {
         return this.heading(munition)
      } else if (currentHeading == null) {
         return previousHeading
      } else {
         val to: Vec3 = currentHeading
         val mixed: Vec3 = previousHeading.lerp(currentHeading, RangesKt.coerceIn(partial.toDouble(), 0.0, 1.0))
         val var10000: Vec3
         if (mixed.lengthSqr() > 1.0E-6) {
            var10000 = mixed.normalize()
         } else {
            var10000 = to
         }

         return var10000
      }
   }

   @JvmStatic
   public fun applyMouseDelta(yawDegrees: Double, pitchDegrees: Double) {
      if (active()
         && !java.lang.Double.isInfinite(yawDegrees)
         && !java.lang.Double.isNaN(yawDegrees)
         && !java.lang.Double.isInfinite(pitchDegrees)
         && !java.lang.Double.isNaN(pitchDegrees)) {
         val next: TvCameraLook.Angles = TvCameraLook.INSTANCE.turn(yaw, pitch, yawDegrees, pitchDegrees, zoom)
         yaw = next.getYaw()
         pitch = next.getPitch()
         val var10000: Entity = INSTANCE.munition()
         if (var10000 != null) {
            INSTANCE.clampToGimbal(var10000)
         }
      }
   }

   public fun line(): Vec3 {
      val p: Double = Math.toRadians(pitch)
      val y: Double = Math.toRadians(yaw)
      return Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p))
   }

   private fun clampToGimbal(munition: Entity) {
      val los: Vec3 = this.line()
      val clamped: Vec3 = AircraftTvGuidance.clampToSeekerBox$default(this.heading(munition), los, 0.0, 4, null)
      if (!(clamped.distanceToSqr(los) < 1.0E-12)) {
         yaw = Math.toDegrees(Math.atan2(-clamped.x, clamped.z))
         pitch = Math.toDegrees(Math.atan2(-clamped.y, Math.hypot(clamped.x, clamped.z)))
      }
   }

   private fun safeEyePosition(munition: Entity, partial: Float): Vec3 {
      val level: Level = munition.level()
      val base: Vec3 = munition.getPosition(partial).add(0.0, munition.getBbHeight().toDouble() * 0.5, 0.0)
      val dir: Vec3 = this.heading(munition, partial)
      val var10000: TvCameraCollision = TvCameraCollision.INSTANCE
      return var10000.resolveEye(base, dir, 0.35, AircraftTvClient::safeEyePosition$lambda$7, AircraftTvClient::safeEyePosition$lambda$8)
   }

   @JvmStatic
   public fun cameraPosition(vehicle: VehicleEntity, partial: Float): Vec3? {
      if (!activeFor(vehicle)) {
         return null
      } else {
         val var10000: Entity = INSTANCE.munition()
         if (var10000 == null) {
            return lastEye
         } else {
            val eye: Vec3 = INSTANCE.safeEyePosition(var10000, partial)
            lastEye = eye
            return eye
         }
      }
   }

   @JvmStatic
   public fun cameraRotation(vehicle: VehicleEntity): Vec2? {
      return if (activeFor(vehicle)) Vec2(yaw.toFloat(), pitch.toFloat()) else null
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && active()) {
         val mc: Minecraft = Minecraft.getInstance()
         val player: LocalPlayer = mc.player
         val vehicle: VehicleEntity = owner
         if (mc.player != null
            && owner != null
            && mc.level === level
            && mc.player.getVehicle() === vehicle
            && !vehicle.isRemoved()
            && !vehicle.isWreck()
            && player.isAlive()) {
            val munition: Entity = this.munition()
            if (munition == null) {
               val var25: TvLink = TvLink.INSTANCE
               val var10001: Boolean = seen
               missing++
               if (var25.lost(var10001, missing)) {
                  this.end()
               }
            } else {
               missing = 0
               seen = true
               var var10000: Vec3 = currentHeading
               if (currentHeading == null) {
                  var10000 = this.rawHeading(munition)
               }

               previousHeading = var10000
               currentHeading = this.rawHeading(munition)
               this.clampToGimbal(munition)
               if (!mc.isPaused()) {
                  val eye: Vec3 = this.safeEyePosition(munition, 1.0F)
                  val los: Vec3 = this.line()
                  val var24: AircraftArmamentClient = AircraftArmamentClient.INSTANCE
                  val var8: JsonObject = JsonObject()
                  var8.addProperty("Entity", munitionId)
                  var var11: JsonArray = JsonArray()
                  var11.add(eye.x)
                  var11.add(eye.y)
                  var11.add(eye.z)
                  var8.add("Origin", var11 as JsonElement)
                  var11 = JsonArray()
                  var11.add(los.x)
                  var11.add(los.y)
                  var11.add(los.z)
                  var8.add("Direction", var11 as JsonElement)
                  var24.request("TV", var8)
               }
            }
         } else {
            this.end()
         }
      }
   }

   public fun scroll(delta: Double): Boolean {
      if (!active()) {
         return false
      } else {
         zoom = RangesKt.coerceIn(zoom * Math.pow(1.25, delta), 1.0, 8.0)
         return true
      }
   }

   @SubscribeEvent
   public fun hand(event: RenderHandEvent) {
      if (active()) {
         event.setCanceled(true)
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public fun overlays(event: Pre) {
      if (active()) {
         val id: ResourceLocation = event.getOverlay().id()
         if (id == VanillaGuiOverlay.CROSSHAIR.id() || id.getNamespace() == "superbwarfare" && !(id.getPath() == "aircraft_armament")) {
            event.setCanceled(true)
         }
      }
   }

   public fun renderHud(graphics: GuiGraphics, width: Int, height: Int) {
      if (active()) {
         val mc: Minecraft = Minecraft.getInstance()
         val cx: Int = width / 2
         val cy: Int = height / 2
         graphics.fill(cx - 22, height / 2, cx - 6, height / 2 + 1, -1513240)
         graphics.fill(cx + 7, cy, cx + 23, cy + 1, -1513240)
         graphics.fill(cx, cy - 22, cx + 1, cy - 6, -1513240)
         graphics.fill(cx, cy + 7, cx + 1, cy + 23, -1513240)
         graphics.fill(cx - 40, cy - 30, cx - 30, cy - 29, -1513240)
         graphics.fill(cx + 31, cy - 30, cx + 41, cy - 29, -1513240)
         graphics.fill(cx - 40, cy + 30, cx - 30, cy + 31, -1513240)
         graphics.fill(cx + 31, cy + 30, cx + 41, cy + 31, -1513240)
         val munition: Entity = this.munition()
         var var10000: java.lang.String
         if (munition == null) {
            var10000 = "LINK LOST"
         } else {
            val it: Locale = Locale.ROOT
            val range: Array<Any> = new Object[]{zoom}
            var10000 = java.lang.String.format(it, "%.1fx", Arrays.copyOf(range, range.length))
            var10000 = "TV  $var10000"
         }

         graphics.drawCenteredString(mc.font, var10000, cx, 24, -1513240)
         graphics.drawCenteredString(
            mc.font,
            "Mouse: look / guide  |  Scroll: zoom  |  [${AircraftArmamentKeys.POD.getTranslatedKeyMessage().getString()}] Leave (retain lock)",
            cx,
            36,
            -1513240
         )
         if (munition != null) {
            var var10001: Vec3
            run label32@{
               var29 = munition.position()
               if (mc.player != null) {
                  var10001 = mc.player.position()
                  if (var10001 != null) {
                     return@label32
                  }
               }

               var10001 = munition.position()
            }

            val var22: Double = var29.distanceTo(var10001)
            val speed: Double = munition.getDeltaMovement().length() * 20.0 * 3.6
            val var31: Font = mc.font
            var var16: Locale = Locale.ROOT
            var var18: Array<Any> = new Object[]{speed}
            var var10002: java.lang.String = java.lang.String.format(var16, "%.0f km/h", Arrays.copyOf(var18, var18.length))
            graphics.drawString(var31, var10002, cx - 120, cy + 50, -1513240)
            val var32: Font = mc.font
            var16 = Locale.ROOT
            var18 = new Object[]{var22}
            var10002 = java.lang.String.format(var16, "%.0f m from you", Arrays.copyOf(var18, var18.length))
            graphics.drawString(var32, var10002, cx + 60, cy + 50, -1513240)
            if (munition is WireGuideMissileEntity && (munition as WireGuideMissileEntity).hasPhysicalTvFlight()) {
               switch (AircraftTvClient.WhenMappings.$EnumSwitchMapping$0[((WireGuideMissileEntity)munition).guidedPropulsionPhase().ordinal()]) {
                  case 1:
                     var10000 = "RELEASE"
                     break
                  case 2:
                     var10000 = "MOTOR"
                     break
                  default:
                     var10000 = "GLIDE"
               }

               val var33: Font = mc.font
               val var25: Locale = Locale.ROOT
               val var20: Array<Any> = new Object[]{var10000, (munition as WireGuideMissileEntity).tvFuelRemainingKg()}
               var10002 = java.lang.String.format(var25, "%s  |  Fuel %.1f kg", Arrays.copyOf(var20, var20.length))
               graphics.drawCenteredString(var33, var10002, cx, cy + 66, -1513240)
            }
         }
      }
   }

   @JvmStatic
   fun `safeEyePosition$lambda$7`(`$level`: Level, `$munition`: Entity, start: Vec3, end: Vec3): java.lang.Double {
      val hit: BlockHitResult = `$level`.clip(ClipContext(start, end, Block.COLLIDER, Fluid.NONE, `$munition`))
      return if (hit.getType() != Type.MISS) hit.getLocation().distanceTo(start) else null
   }

   @JvmStatic
   fun `safeEyePosition$lambda$8`(`$level`: Level, point: Vec3): Boolean {
      val pos: BlockPos = BlockPos.containing(point.x, point.y, point.z)
      val shape: VoxelShape = `$level`.getBlockState(pos).getCollisionShape(`$level` as BlockGetter, pos)
      return !shape.isEmpty() && shape.bounds().move(pos).inflate(0.05).contains(point)
   }
}
