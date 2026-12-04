package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfile
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearSide
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearTrackEvaluator
import com.atsuishio.superbwarfare.client.renderer.vehicle.TrackRenderMode
import com.atsuishio.superbwarfare.client.renderer.vehicle.TrackRenderProfile
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import java.util.ArrayList
import java.util.IdentityHashMap
import java.util.LinkedHashMap
import java.util.regex.Matcher
import java.util.regex.Pattern
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import org.apache.logging.log4j.Logger
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.model.GeoModel

public open class VehicleModel<T extends VehicleEntity & GeoAnimatable> : GeoModel<T> {
   protected final var leftWheelRot: Float
      internal set

   protected final var rightWheelRot: Float
      internal set

   protected final var leftTrack: Float
      internal set

   protected final var rightTrack: Float
      internal set

   protected final var turretYRot: Float
      internal set

   protected final var turretXRot: Float
      internal set

   protected final var barrelPitch: Float
      internal set

   protected final var recoilShake: Float
      internal set

   protected final var passengerWeaponStationYaw: Float
      internal set

   protected final var passengerWeaponStationPitchRadians: Float
      internal set

   protected final var nativeTurretHidden: Boolean
      internal set

   protected final var rudderRotation: Float
      internal set

   protected final var runningGearTrackAnimationLength: Int = 1
      internal set

   protected final var runningGearProfile: RunningGearProfile?
      internal set

   private final val profiledTrackPose: FloatArray = new float[4]

   protected final var hideForTurretControllerWhileZooming: Boolean
      internal set

   protected final var hideForPassengerWeaponStationControllerWhileZooming: Boolean
      internal set

   private final val LOGGER: ResourceOnceLogger = ResourceOnceLogger()

   protected final var modelCache: ResourceLocation?
      internal set

   protected final var textureCache: ResourceLocation?
      internal set

   private final val transformsByBoneSet: MutableMap<
      List<String>,
      List<Pair<String, com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext<Any>>>
   > = (LinkedHashMap()) as java.util.Map
   private final val transformsByFirstBone: IdentityHashMap<
      Any,
      Pair<Int, List<Pair<String, com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext<Any>>>>
   > = IdentityHashMap()
   private final var trackPoseCacheLeft: FloatArray = new float[0]
   private final var trackPoseCacheRight: FloatArray = new float[0]
   private final var trackPoseCacheProfile: Any?

   public open fun getAnimationResource(vehicle: Any): ResourceLocation? {
      return VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().animation
   }

   public open fun getModelResource(vehicle: Any): ResourceLocation? {
      if (RenderHelper.isInGui()) {
         return VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().model
      } else {
         val lodModel: ResourceLocation = VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().getLODModel(this.getLODLevel((T)vehicle))
         if (lodModel == null) {
            if (this.modelCache != null) {
               return this.modelCache
            } else {
               this.LOGGER.log(vehicle, VehicleModel::getModelResource$lambda$0)
               val loc: ResourceLocation = Mod.Companion.loc("geo/${EntityType.getKey(vehicle.getType()).getPath()}.geo.json")
               this.modelCache = loc
               return loc
            }
         } else {
            this.modelCache = lodModel
            return lodModel
         }
      }
   }

   public fun getPreciseModelResource(vehicle: Any): ResourceLocation? {
      return VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().model
   }

   public open fun getTextureResource(vehicle: Any): ResourceLocation? {
      if (RenderHelper.isInGui()) {
         return VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().texture
      } else {
         val lodTexture: ResourceLocation = VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().getLODTexture(this.getLODLevel((T)vehicle))
         if (lodTexture == null) {
            if (this.textureCache != null) {
               return this.textureCache
            } else {
               this.LOGGER.log(vehicle, VehicleModel::getTextureResource$lambda$1)
               val loc: ResourceLocation = Mod.Companion.loc("textures/entity/${EntityType.getKey(vehicle.getType()).getPath()}.png")
               this.textureCache = loc
               return loc
            }
         } else {
            this.textureCache = lodTexture
            return lodTexture
         }
      }
   }

   public fun getPreciseTextureResource(vehicle: Any): ResourceLocation? {
      return VehicleModel.Companion.access$getDefault(Companion, vehicle).getModel().texture
   }

   public fun getLODLevel(vehicle: Any): Int {
      val defaultData: DefaultVehicleResource = VehicleModel.Companion.access$getDefault(Companion, vehicle)
      if (defaultData.lodDistance != null && !defaultData.lodDistance.list.isEmpty() && defaultData.getModel().hasLOD()) {
         val player: Player = Minecraft.getInstance().player as Player
         if (player != null && !player.isScoping()) {
            val distance: Double = player.position().distanceTo(vehicle.position())
            var i: Int = 0

            for (int var8 = defaultData.lodDistance.list.size(); i < var8; i++) {
               if (distance <= defaultData.lodDistance.list.get(i).doubleValue()) {
                  return i
               }
            }

            return Integer.MAX_VALUE
         } else {
            return 0
         }
      } else {
         return 0
      }
   }

   public open fun collectTransform(boneName: String): com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext<Any>? {
      if (boneName == "root") {
         return VehicleModel::collectTransform$lambda$2
      } else if (boneName == "passengerWeaponStation") {
         return VehicleModel::collectTransform$lambda$3
      } else if (boneName == "laser") {
         return VehicleModel::collectTransform$lambda$4
      } else {
         switch (boneName.hashCode()) {
            case -1737151343:
               if (boneName.equals("passengerWeaponStationYaw")) {
                  return VehicleModel::collectTransform$lambda$8
               }
               break
            case -1396219994:
               if (boneName.equals("barrel")) {
                  return VehicleModel::collectTransform$lambda$7
               }
               break
            case -862424848:
               if (boneName.equals("turret")) {
                  return VehicleModel::collectTransform$lambda$6
               }
               break
            case 3016401:
               if (boneName.equals("base")) {
                  return VehicleModel::collectTransform$lambda$5
               }
               break
            case 1331764450:
               if (boneName.equals("passengerWeaponStationPitch")) {
                  return VehicleModel::collectTransform$lambda$9
               }
            default:
         }

         val trackMatcher: Matcher = TRACK_PATTERN.matcher(boneName)
         if (trackMatcher.matches()) {
            val var6: Boolean = trackMatcher.group("type") == "Rot"
            val var7: Boolean = trackMatcher.group("direction") == "L"
            val var10000: java.lang.String = trackMatcher.group("id")
            val index: Int = Integer.parseInt(var10000)
            return if (var6) VehicleModel::collectTransform$lambda$10 else VehicleModel::collectTransform$lambda$11
         } else {
            val wheelMatcher: Matcher = WHEEL_PATTERN.matcher(boneName)
            if (wheelMatcher.matches()) {
               val isL: Boolean = wheelMatcher.group("direction") == "L"
               return if (StringsKt.endsWith$default(boneName, "Turn", false, 2, null))
                  VehicleModel::collectTransform$lambda$12
                  else
                  VehicleModel::collectTransform$lambda$13
            } else {
               return null
            }
         }
      }
   }

   public open fun setCustomAnimations(vehicle: Any, instanceId: Long, animationState: AnimationState<Any>) {
      val registered: java.util.Collection = this.getAnimationProcessor().getRegisteredBones()
      val first: CoreGeoBone = CollectionsKt.firstOrNull(registered) as CoreGeoBone
      var var73: Pair
      if (first != null) {
         var73 = this.transformsByFirstBone.get(first)
         var73 = if (var73 != null) (if ((var73.getFirst() as java.lang.Number).intValue() == registered.size()) var73 else null) else null
      } else {
         var73 = null
      }

      label191: {
         if (var73 != null) {
            var74 = var73.getSecond() as java.util.List
            if (var74 != null) {
               break label191
            }
         }

         val parts: java.util.Map = this.transformsByBoneSet
         val var36: java.lang.Iterable = registered
         val turretSeat: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(registered, 10))

         for (Object item$iv$iv : $this$map$iv) {
            turretSeat.add((turretOpticalPolicy as CoreGeoBone).getName())
         }

         val var37: java.util.List = turretSeat as java.util.List
         val localPlayer: Any = parts.get(turretSeat as java.util.List)
         val var76: Any
         if (localPlayer != null) {
            var76 = localPlayer
         } else {
            val var44: java.util.List = CollectionsKt.createListBuilder()
            val var46: java.util.List = var44

            val var51: java.lang.Iterable
            for (Object element$iv : var51) {
               val `$i$f$forEach`: java.lang.String = (stationOpticalPolicy as CoreGeoBone).getName()

               try {
                  val var25: VehicleModel.TransformContext = this.collectTransform(`$i$f$forEach`)
                  if (var25 != null) {
                     var46.add(TuplesKt.to(`$i$f$forEach`, var25))
                  }
               } catch (var33: Exception) {
                  Mod.LOGGER.error("failed to collect transform for vehicle {} bone {}:", vehicle, `$i$f$forEach`, var33)
               }
            }

            val `element$iv`: Any = CollectionsKt.build(var44)
            parts.put(var37, `element$iv`)
            var76 = `element$iv`
         }

         var74 = var76 as java.util.List
      }

      if (first != null && var73 == null) {
         this.transformsByFirstBone.put(first, TuplesKt.to(registered.size(), var74))
      }

      var var40: Minecraft
      var var41: LocalPlayer
      var var43: Int
      var var47: VehicleAimReticleProfileProvider
      label150: {
         val var34: Float = animationState.getPartialTick()
         val var35: VehicleRenderPartSnapshot = VehicleRenderPartSnapshot.Companion.capture(vehicle, var34)
         val var38: RunningGearRenderState = RunningGearRenderState.Companion.capture(vehicle, var34)
         this.runningGearProfile = RunningGearProfiles.resolve(vehicle)
         this.leftWheelRot = var38.getLeftWheelRotation()
         this.rightWheelRot = var38.getRightWheelRotation()
         this.leftTrack = var38.getLeftTrackPhase()
         this.rightTrack = var38.getRightTrackPhase()
         this.turretYRot = var35.getTurretWorldYawDegrees()
         this.turretXRot = var35.getTurretPitchDegrees()
         this.barrelPitch = var35.getBarrelPitchDegrees()
         this.recoilShake = var35.getRecoilShake()
         this.passengerWeaponStationYaw = var35.getStationYawRelativeToTurretDegrees()
         this.passengerWeaponStationPitchRadians = var35.getStationPitchRadians()
         this.nativeTurretHidden = var35.getTurretHiddenByVehicleState()
         this.rudderRotation = var38.getRudderRotation()
         this.runningGearTrackAnimationLength = var38.getTrackAnimationLength()
         var40 = Minecraft.getInstance()
         var41 = var40.player
         var43 = vehicle.getTurretControllerIndex()
         val var49: Int = var43
         val var52: Int = var49.intValue()
         val var78: Int = if ((if (var52 >= 0) var49 else null) != null) vehicle.getSelectedWeapon((if (var52 >= 0) var49 else null).intValue()) else -1
         var47 = vehicle as? VehicleAimReticleProfileProvider
         if ((vehicle as? VehicleAimReticleProfileProvider) != null) {
            val var53: VehicleAimReticleRole = var47.getVehicleAimReticleRole(var43, var78)
            if (var53 != null) {
               var79 = var53.getOpticalCameraPolicy()
               break label150
            }
         }

         var79 = null
      }

      var var54: Boolean
      var var58: Int
      label144: {
         var54 = if (var47 != null) var79 === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT else this.hideForTurretControllerWhileZooming()
         var58 = vehicle.getPassengerWeaponStationControllerIndex()
         val var62: Int = var58
         val var65: Int = var62.intValue()
         val var81: Int = if ((if (var65 >= 0) var62 else null) != null) vehicle.getSelectedWeapon((if (var65 >= 0) var62 else null).intValue()) else -1
         if (var47 != null) {
            val var63: VehicleAimReticleRole = var47.getVehicleAimReticleRole(var58, var81)
            if (var63 != null) {
               var82 = var63.getOpticalCameraPolicy()
               break label144
            }
         }

         var82 = null
      }

      val var64: Boolean = if (var47 != null)
         var82 === VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
         else
         this.hideForPassengerWeaponStationControllerWhileZooming()
      this.hideForTurretControllerWhileZooming = ClientEventHandler.zoomVehicle
         && var40.options.getCameraType() === CameraType.FIRST_PERSON
         && vehicle.getNthEntity(var43) === var41
         && var54
      this.hideForPassengerWeaponStationControllerWhileZooming = ClientEventHandler.zoomVehicle
         && var40.options.getCameraType() === CameraType.FIRST_PERSON
         && vehicle.getNthEntity(var58) === var41
         && var64

      val var66: java.lang.Iterable
      for (Object element$iv : var66) {
         val name: java.lang.String = (var72 as Pair).component1() as java.lang.String
         val transform: VehicleModel.TransformContext = (var72 as Pair).component2() as VehicleModel.TransformContext
         val bone: CoreGeoBone = this.getAnimationProcessor().getBone(name)
         if (bone != null) {
            transform.transform(bone, (T)vehicle, animationState)
         }
      }
   }

   public open fun hideForTurretControllerWhileZooming(): Boolean {
      return false
   }

   public open fun hideForPassengerWeaponStationControllerWhileZooming(): Boolean {
      return this.hideForTurretControllerWhileZooming()
   }

   public open fun getBoneRotX(t: Float): Float {
      return t
   }

   public open fun getBoneMoveY(t: Float): Float {
      return t
   }

   public open fun getBoneMoveZ(t: Float): Float {
      return t
   }

   public open fun getTrackDistance(): Float {
      return 2.0F
   }

   private fun profiledTrackPoseInto(left: Boolean, index: Int): Boolean {
      if (this.runningGearProfile != null) {
         val var10000: TrackRenderProfile = this.runningGearProfile.getTrackRender()
         if (var10000 != null) {
            if (var10000.getMode() != TrackRenderMode.LINKS) {
               return false
            }

            val side: RunningGearSide = if (left) RunningGearSide.LEFT else RunningGearSide.RIGHT
            val phase: Float = RunningGearTrackEvaluator.normalizePhase(if (left) this.leftTrack else this.rightTrack, this.runningGearTrackAnimationLength)
               * var10000.side(side).getDirection()
            if (this.trackPoseCacheProfile != var10000) {
               ArraysKt.fill$default(this.trackPoseCacheLeft, java.lang.Float.NaN, 0, 0, 6, null)
               ArraysKt.fill$default(this.trackPoseCacheRight, java.lang.Float.NaN, 0, 0, 6, null)
               this.trackPoseCacheProfile = var10000
            }

            var cache: FloatArray = if (left) this.trackPoseCacheLeft else this.trackPoseCacheRight
            val base: Int = index * 5
            if (index >= 0 && index * 5 + 4 < cache.length && cache[index * 5] == phase) {
               System.arraycopy(cache, base + 1, this.profiledTrackPose, 0, 4)
               return true
            }

            RunningGearTrackEvaluator.linkPoseInto(var10000, side, index, phase, this.profiledTrackPose, 0)
            if (0 <= index && index < 4096) {
               if (base + 4 >= cache.length) {
                  var var9: Int = 0
                  val var10: Int = Math.max(base + 5, cache.length * 2)

                  val var11: FloatArray
                  for (var11 = new float[var10]; var9 < var10; var9++) {
                     var11[var9] = java.lang.Float.NaN
                  }

                  System.arraycopy(cache, 0, var11, 0, cache.length)
                  cache = var11
                  if (left) {
                     this.trackPoseCacheLeft = var11
                  } else {
                     this.trackPoseCacheRight = var11
                  }
               }

               cache[base] = phase
               System.arraycopy(this.profiledTrackPose, 0, cache, base + 1, 4)
            }

            return true
         }
      }

      return false
   }

   protected fun wrap(value: Float, range: Int): Float {
      return (value % range + range) % range
   }

   @JvmStatic
   fun `getModelResource$lambda$0`(`$vehicle`: VehicleEntity, logger: Logger) {
      logger.error("failed to load model for {}!", `$vehicle`)
   }

   @JvmStatic
   fun `getTextureResource$lambda$1`(`$vehicle`: VehicleEntity, logger: Logger) {
      logger.error("failed to load texture for {}!", `$vehicle`)
   }

   @JvmStatic
   fun `collectTransform$lambda$2`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setHidden(`this$0`.hideForTurretControllerWhileZooming)
   }

   @JvmStatic
   fun `collectTransform$lambda$3`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setHidden(`this$0`.hideForPassengerWeaponStationControllerWhileZooming)
   }

   @JvmStatic
   fun `collectTransform$lambda$4`(bone: CoreGeoBone, vehicle: VehicleEntity, state: AnimationState) {
      bone.setScaleZ(10.toFloat() * vehicle.getLaserLength())
      val scale: Float = RangesKt.coerceAtMost(Mth.lerp(state.getPartialTick(), vehicle.getLaserScaleO(), vehicle.getLaserScale()), 1.2F)
      bone.setScaleX(scale)
      bone.setScaleY(scale)
   }

   @JvmStatic
   fun `collectTransform$lambda$5`(`this$0`: VehicleModel, bone: CoreGeoBone, vehicle: VehicleEntity, var3: AnimationState) {
      val a: Float = vehicle.getYawWhileShoot()
      val r: Float = (Mth.abs(a) - 90.0F) / 90.0F
      val r2: Float = if (Mth.abs(a) <= 90.0F) a / 90.0F else (if (a < 0.0F) -(180.0F + a) / 90.0F else (180.0F - a) / 90.0F)
      bone.setPosX(r2 * `this$0`.recoilShake * 0.5F)
      bone.setPosZ(r * `this$0`.recoilShake * 1.0F)
      bone.setRotX(r * `this$0`.recoilShake * (Math.PI / 180.0).toFloat())
      bone.setRotZ(r2 * `this$0`.recoilShake * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$6`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setRotY(`this$0`.turretYRot * (Math.PI / 180.0).toFloat())
      val turretLaser: CoreGeoBone = `this$0`.getAnimationProcessor().getBone("turretLaser")
      if (turretLaser != null) {
         turretLaser.setRotY(bone.getRotY())
      }

      bone.setHidden(`this$0`.nativeTurretHidden)
   }

   @JvmStatic
   fun `collectTransform$lambda$7`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setRotX(`this$0`.barrelPitch * (Math.PI / 180.0).toFloat())
      val barrelLaser: CoreGeoBone = `this$0`.getAnimationProcessor().getBone("barrelLaser")
      if (barrelLaser != null) {
         barrelLaser.setRotX(bone.getRotX())
      }
   }

   @JvmStatic
   fun `collectTransform$lambda$8`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setRotY(`this$0`.passengerWeaponStationYaw * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$9`(`this$0`: VehicleModel, bone: CoreGeoBone, var2: VehicleEntity, var3: AnimationState) {
      bone.setRotX(`this$0`.passengerWeaponStationPitchRadians)
   }

   @JvmStatic
   fun `collectTransform$lambda$10`(`this$0`: VehicleModel, `$isL`: Boolean, `$index`: Int, bone: CoreGeoBone, var4: VehicleEntity, var5: AnimationState) {
      val hasProfile: Boolean = `this$0`.profiledTrackPoseInto(`$isL`, `$index`)
      bone.setRotX(
         if (hasProfile)
            `this$0`.profiledTrackPose[2] * (Math.PI / 180.0).toFloat()
            else
            -`this$0`.getBoneRotX(
                  `this$0`.wrap(
                     (if (`$isL`) `this$0`.leftTrack else `this$0`.rightTrack) + `this$0`.getTrackDistance() * (float)`$index`,
                     `this$0`.runningGearTrackAnimationLength
                  )
               )
               * (Math.PI / 180.0).toFloat()
      )
      bone.setScaleZ(if (hasProfile) `this$0`.profiledTrackPose[3] else 1.0F)
   }

   @JvmStatic
   fun `collectTransform$lambda$11`(`this$0`: VehicleModel, `$isL`: Boolean, `$index`: Int, bone: CoreGeoBone, var4: VehicleEntity, var5: AnimationState) {
      if (`this$0`.profiledTrackPoseInto(`$isL`, `$index`)) {
         bone.setPosY(`this$0`.profiledTrackPose[0])
         bone.setPosZ(`this$0`.profiledTrackPose[1])
      } else {
         val t: Float = `this$0`.wrap(
            (if (`$isL`) `this$0`.leftTrack else `this$0`.rightTrack) + `this$0`.getTrackDistance() * (float)`$index`, `this$0`.runningGearTrackAnimationLength
         )
         bone.setPosY(`this$0`.getBoneMoveY(t))
         bone.setPosZ(`this$0`.getBoneMoveZ(t))
      }
   }

   @JvmStatic
   fun `collectTransform$lambda$12`(`$isL`: Boolean, `this$0`: VehicleModel, bone: CoreGeoBone, var3: VehicleEntity, var4: AnimationState) {
      bone.setRotX(1.5F * (if (`$isL`) `this$0`.leftWheelRot else `this$0`.rightWheelRot))
      bone.setRotY(`this$0`.rudderRotation)
   }

   @JvmStatic
   fun `collectTransform$lambda$13`(`$isL`: Boolean, `this$0`: VehicleModel, bone: CoreGeoBone, var3: VehicleEntity, var4: AnimationState) {
      bone.setRotX(1.5F * (if (`$isL`) `this$0`.leftWheelRot else `this$0`.rightWheelRot))
   }

   @JvmStatic
   fun {
      var var10000: Pattern = Pattern.compile("^track(?<type>Mov|Rot)(?<direction>[LR])(?<id>\\d+)$")
      TRACK_PATTERN = var10000
      var10000 = Pattern.compile("^wheel(?<direction>[LR]).*$")
      WHEEL_PATTERN = var10000
   }

   public companion object {
      public final val TRACK_PATTERN: Pattern
      public final val WHEEL_PATTERN: Pattern

      private fun <T> getDefault(vehicle: T): DefaultVehicleResource where T : VehicleEntity, T : GeoAnimatable {
         val var10000: DefaultVehicleResource = VehicleResource.getDefault(vehicle)
         return var10000
      }
   }

   public fun interface TransformContext<T extends VehicleEntity & GeoAnimatable> {
      public abstract fun transform(bone: CoreGeoBone, vehicle: Any, animationState: AnimationState<Any>) {
      }
   }
}
