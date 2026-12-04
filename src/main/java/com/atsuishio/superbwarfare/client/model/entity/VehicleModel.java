package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfile;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearSide;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearTrackEvaluator;
import com.atsuishio.superbwarfare.client.renderer.vehicle.TrackRenderMode;
import com.atsuishio.superbwarfare.client.renderer.vehicle.TrackRenderProfile;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.resource.ModelResource;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class VehicleModel<T extends VehicleEntity & GeoAnimatable> extends GeoModel<T> {
   @NotNull
   public static final VehicleModel.Companion Companion = new VehicleModel.Companion(null);
   private float leftWheelRot;
   private float rightWheelRot;
   private float leftTrack;
   private float rightTrack;
   private float turretYRot;
   private float turretXRot;
   private float barrelPitch;
   private float recoilShake;
   private float passengerWeaponStationYaw;
   private float passengerWeaponStationPitchRadians;
   private boolean nativeTurretHidden;
   private float rudderRotation;
   private int runningGearTrackAnimationLength = 1;
   @Nullable
   private RunningGearProfile runningGearProfile;
   @NotNull
   private final float[] profiledTrackPose = new float[4];
   private boolean hideForTurretControllerWhileZooming;
   private boolean hideForPassengerWeaponStationControllerWhileZooming;
   @NotNull
   private final ResourceOnceLogger LOGGER = new ResourceOnceLogger();
   @Nullable
   private ResourceLocation modelCache;
   @Nullable
   private ResourceLocation textureCache;
   @NotNull
   private final Map<List<String>, List<Pair<String, VehicleModel.TransformContext<T>>>> transformsByBoneSet = new LinkedHashMap<>();
   @NotNull
   private final IdentityHashMap<Object, Pair<Integer, List<Pair<String, VehicleModel.TransformContext<T>>>>> transformsByFirstBone = new IdentityHashMap<>();
   @NotNull
   private float[] trackPoseCacheLeft = new float[0];
   @NotNull
   private float[] trackPoseCacheRight = new float[0];
   @Nullable
   private Object trackPoseCacheProfile;
   @NotNull
   private static final Pattern TRACK_PATTERN;
   @NotNull
   private static final Pattern WHEEL_PATTERN;

   protected final float getLeftWheelRot() {
      return this.leftWheelRot;
   }

   protected final void setLeftWheelRot(float var1) {
      this.leftWheelRot = <set-?>;
   }

   protected final float getRightWheelRot() {
      return this.rightWheelRot;
   }

   protected final void setRightWheelRot(float var1) {
      this.rightWheelRot = <set-?>;
   }

   protected final float getLeftTrack() {
      return this.leftTrack;
   }

   protected final void setLeftTrack(float var1) {
      this.leftTrack = <set-?>;
   }

   protected final float getRightTrack() {
      return this.rightTrack;
   }

   protected final void setRightTrack(float var1) {
      this.rightTrack = <set-?>;
   }

   protected final float getTurretYRot() {
      return this.turretYRot;
   }

   protected final void setTurretYRot(float var1) {
      this.turretYRot = <set-?>;
   }

   protected final float getTurretXRot() {
      return this.turretXRot;
   }

   protected final void setTurretXRot(float var1) {
      this.turretXRot = <set-?>;
   }

   protected final float getBarrelPitch() {
      return this.barrelPitch;
   }

   protected final void setBarrelPitch(float var1) {
      this.barrelPitch = <set-?>;
   }

   protected final float getRecoilShake() {
      return this.recoilShake;
   }

   protected final void setRecoilShake(float var1) {
      this.recoilShake = <set-?>;
   }

   protected final float getPassengerWeaponStationYaw() {
      return this.passengerWeaponStationYaw;
   }

   protected final void setPassengerWeaponStationYaw(float var1) {
      this.passengerWeaponStationYaw = <set-?>;
   }

   protected final float getPassengerWeaponStationPitchRadians() {
      return this.passengerWeaponStationPitchRadians;
   }

   protected final void setPassengerWeaponStationPitchRadians(float var1) {
      this.passengerWeaponStationPitchRadians = <set-?>;
   }

   protected final boolean getNativeTurretHidden() {
      return this.nativeTurretHidden;
   }

   protected final void setNativeTurretHidden(boolean var1) {
      this.nativeTurretHidden = <set-?>;
   }

   protected final float getRudderRotation() {
      return this.rudderRotation;
   }

   protected final void setRudderRotation(float var1) {
      this.rudderRotation = <set-?>;
   }

   protected final int getRunningGearTrackAnimationLength() {
      return this.runningGearTrackAnimationLength;
   }

   protected final void setRunningGearTrackAnimationLength(int var1) {
      this.runningGearTrackAnimationLength = <set-?>;
   }

   @Nullable
   protected final RunningGearProfile getRunningGearProfile() {
      return this.runningGearProfile;
   }

   protected final void setRunningGearProfile(@Nullable RunningGearProfile var1) {
      this.runningGearProfile = <set-?>;
   }

   protected final boolean getHideForTurretControllerWhileZooming() {
      return this.hideForTurretControllerWhileZooming;
   }

   protected final void setHideForTurretControllerWhileZooming(boolean var1) {
      this.hideForTurretControllerWhileZooming = <set-?>;
   }

   protected final boolean getHideForPassengerWeaponStationControllerWhileZooming() {
      return this.hideForPassengerWeaponStationControllerWhileZooming;
   }

   protected final void setHideForPassengerWeaponStationControllerWhileZooming(boolean var1) {
      this.hideForPassengerWeaponStationControllerWhileZooming = <set-?>;
   }

   @Nullable
   public ResourceLocation getAnimationResource(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return Companion.getDefault((T)vehicle).getModel().animation;
   }

   @Nullable
   protected final ResourceLocation getModelCache() {
      return this.modelCache;
   }

   protected final void setModelCache(@Nullable ResourceLocation var1) {
      this.modelCache = <set-?>;
   }

   @Nullable
   public ResourceLocation getModelResource(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (RenderHelper.isInGui()) {
         return Companion.getDefault((T)vehicle).getModel().model;
      } else {
         int lodLevel = this.getLODLevel((T)vehicle);
         ResourceLocation lodModel = Companion.getDefault((T)vehicle).getModel().getLODModel(lodLevel);
         if (lodModel == null) {
            if (this.modelCache != null) {
               return this.modelCache;
            } else {
               this.LOGGER.log(vehicle, VehicleModel::getModelResource$lambda$0);
               ResourceLocation loc = Mod.Companion.loc("geo/" + EntityType.getKey(vehicle.getType()).getPath() + ".geo.json");
               this.modelCache = loc;
               return loc;
            }
         } else {
            this.modelCache = lodModel;
            return lodModel;
         }
      }
   }

   @Nullable
   public final ResourceLocation getPreciseModelResource(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return Companion.getDefault((T)vehicle).getModel().model;
   }

   @Nullable
   protected final ResourceLocation getTextureCache() {
      return this.textureCache;
   }

   protected final void setTextureCache(@Nullable ResourceLocation var1) {
      this.textureCache = <set-?>;
   }

   @Nullable
   public ResourceLocation getTextureResource(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (RenderHelper.isInGui()) {
         return Companion.getDefault((T)vehicle).getModel().texture;
      } else {
         int lodLevel = this.getLODLevel((T)vehicle);
         ResourceLocation lodTexture = Companion.getDefault((T)vehicle).getModel().getLODTexture(lodLevel);
         if (lodTexture == null) {
            if (this.textureCache != null) {
               return this.textureCache;
            } else {
               this.LOGGER.log(vehicle, VehicleModel::getTextureResource$lambda$1);
               ResourceLocation loc = Mod.Companion.loc("textures/entity/" + EntityType.getKey(vehicle.getType()).getPath() + ".png");
               this.textureCache = loc;
               return loc;
            }
         } else {
            this.textureCache = lodTexture;
            return lodTexture;
         }
      }
   }

   @Nullable
   public final ResourceLocation getPreciseTextureResource(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return Companion.getDefault((T)vehicle).getModel().texture;
   }

   public final int getLODLevel(@NotNull T vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      DefaultVehicleResource defaultData = Companion.getDefault((T)vehicle);
      ModelResource model = defaultData.getModel();
      if (defaultData.lodDistance != null && !defaultData.lodDistance.list.isEmpty() && model.hasLOD()) {
         Player player = (Player)Minecraft.getInstance().player;
         if (player != null && !player.isScoping()) {
            double distance = player.position().distanceTo(vehicle.position());
            int i = 0;

            for (int var8 = defaultData.lodDistance.list.size(); i < var8; i++) {
               if (distance <= defaultData.lodDistance.list.get(i).doubleValue()) {
                  return i;
               }
            }

            return Integer.MAX_VALUE;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   @Nullable
   public VehicleModel.TransformContext<T> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      if (Intrinsics.areEqual(boneName, "root")) {
         return VehicleModel::collectTransform$lambda$2;
      } else if (Intrinsics.areEqual(boneName, "passengerWeaponStation")) {
         return VehicleModel::collectTransform$lambda$3;
      } else if (Intrinsics.areEqual(boneName, "laser")) {
         return VehicleModel::collectTransform$lambda$4;
      } else {
         switch (boneName.hashCode()) {
            case -1737151343:
               if (boneName.equals("passengerWeaponStationYaw")) {
                  return VehicleModel::collectTransform$lambda$8;
               }
               break;
            case -1396219994:
               if (boneName.equals("barrel")) {
                  return VehicleModel::collectTransform$lambda$7;
               }
               break;
            case -862424848:
               if (boneName.equals("turret")) {
                  return VehicleModel::collectTransform$lambda$6;
               }
               break;
            case 3016401:
               if (boneName.equals("base")) {
                  return VehicleModel::collectTransform$lambda$5;
               }
               break;
            case 1331764450:
               if (boneName.equals("passengerWeaponStationPitch")) {
                  return VehicleModel::collectTransform$lambda$9;
               }
         }

         Matcher trackMatcher = TRACK_PATTERN.matcher(boneName);
         if (trackMatcher.matches()) {
            boolean isRot = Intrinsics.areEqual(trackMatcher.group("type"), "Rot");
            boolean isL = Intrinsics.areEqual(trackMatcher.group("direction"), "L");
            String var10000 = trackMatcher.group("id");
            Intrinsics.checkNotNullExpressionValue(var10000, "group(...)");
            int index = Integer.parseInt(var10000);
            return isRot ? VehicleModel::collectTransform$lambda$10 : VehicleModel::collectTransform$lambda$11;
         } else {
            Matcher wheelMatcher = WHEEL_PATTERN.matcher(boneName);
            if (wheelMatcher.matches()) {
               boolean isL = Intrinsics.areEqual(wheelMatcher.group("direction"), "L");
               return StringsKt.endsWith$default(boneName, "Turn", false, 2, null)
                  ? VehicleModel::collectTransform$lambda$12
                  : VehicleModel::collectTransform$lambda$13;
            } else {
               return null;
            }
         }
      }
   }

   public void setCustomAnimations(@NotNull T vehicle, long instanceId, @NotNull AnimationState<T> animationState) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(animationState, "animationState");
      Collection registered = this.getAnimationProcessor().getRegisteredBones();
      Intrinsics.checkNotNull(registered);
      CoreGeoBone first = (CoreGeoBone)CollectionsKt.firstOrNull(registered);
      Pair var73;
      if (first != null) {
         var73 = this.transformsByFirstBone.get(first);
         if (var73 != null) {
            Pair partialTick = var73;
            int $i$a$-takeIf-VehicleModel$setCustomAnimations$cachedSet$1 = 0;
            var73 = ((Number)partialTick.getFirst()).intValue() == registered.size() ? partialTick : null;
         } else {
            var73 = null;
         }
      } else {
         var73 = null;
      }

      Pair cachedSet;
      label191: {
         cachedSet = var73;
         if (cachedSet != null) {
            var74 = (List)cachedSet.getSecond();
            if (var74 != null) {
               break label191;
            }
         }

         Map parts = this.transformsByBoneSet;
         Iterable $this$map$iv = registered;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            CoreGeoBone hideTypedBvpRoot = (CoreGeoBone)item$iv$iv;
            int $i$a$-map-VehicleModel$setCustomAnimations$transforms$1 = 0;
            destination$iv$iv.add(hideTypedBvpRoot.getName());
         }

         List var37 = (List)destination$iv$iv;
         $i$f$map = 0;
         Object value$iv = parts.get(var37);
         if (value$iv != null) {
            var73 = (Pair)value$iv;
         } else {
            int $i$a$-getOrPut-VehicleModel$setCustomAnimations$transforms$2 = 0;
            List var44 = CollectionsKt.createListBuilder();
            List $this$setCustomAnimations_u24lambda_u2418_u24lambda_u2417 = var44;
            int $i$a$-buildList-VehicleModel$setCustomAnimations$transforms$2$1 = 0;
            Collection var75 = this.getAnimationProcessor().getRegisteredBones();
            Intrinsics.checkNotNullExpressionValue(var75, "getRegisteredBones(...)");
            Iterable $this$forEach$iv = var75;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               CoreGeoBone bone = (CoreGeoBone)element$iv;
               int $i$a$-forEach-VehicleModel$setCustomAnimations$transforms$2$1$1 = 0;
               String name = bone.getName();

               try {
                  Intrinsics.checkNotNull(name);
                  VehicleModel.TransformContext transform = this.collectTransform(name);
                  if (transform != null) {
                     $this$setCustomAnimations_u24lambda_u2418_u24lambda_u2417.add(TuplesKt.to(name, transform));
                  }
               } catch (Exception var33) {
                  Mod.LOGGER.error("failed to collect transform for vehicle {} bone {}:", vehicle, name, var33);
               }
            }

            Object answer$iv = CollectionsKt.build(var44);
            parts.put(var37, answer$iv);
            var73 = (Pair)answer$iv;
         }

         var74 = (List)var73;
      }

      List transforms = var74;
      if (first != null && cachedSet == null) {
         this.transformsByFirstBone.put(first, TuplesKt.to(registered.size(), transforms));
      }

      float partialTick = animationState.getPartialTick();
      VehicleRenderPartSnapshot parts = VehicleRenderPartSnapshot.Companion.capture(vehicle, partialTick);
      RunningGearRenderState runningGear = RunningGearRenderState.Companion.capture(vehicle, partialTick);
      this.runningGearProfile = RunningGearProfiles.resolve(vehicle);
      this.leftWheelRot = runningGear.getLeftWheelRotation();
      this.rightWheelRot = runningGear.getRightWheelRotation();
      this.leftTrack = runningGear.getLeftTrackPhase();
      this.rightTrack = runningGear.getRightTrackPhase();
      this.turretYRot = parts.getTurretWorldYawDegrees();
      this.turretXRot = parts.getTurretPitchDegrees();
      this.barrelPitch = parts.getBarrelPitchDegrees();
      this.recoilShake = parts.getRecoilShake();
      this.passengerWeaponStationYaw = parts.getStationYawRelativeToTurretDegrees();
      this.passengerWeaponStationPitchRadians = parts.getStationPitchRadians();
      this.nativeTurretHidden = parts.getTurretHiddenByVehicleState();
      this.rudderRotation = runningGear.getRudderRotation();
      this.runningGearTrackAnimationLength = runningGear.getTrackAnimationLength();
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer localPlayer = minecraft.player;
      int turretSeat = vehicle.getTurretControllerIndex();
      Integer var49 = turretSeat;
      int it = var49.intValue();
      int $i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1 = 0;
      Integer var77 = it >= 0 ? var49 : null;
      int var78;
      if ((it >= 0 ? var49 : null) != null) {
         $i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1 = var77.intValue();
         int $i$a$-let-VehicleModel$setCustomAnimations$turretWeapon$2 = 0;
         var78 = vehicle.getSelectedWeapon($i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1);
      } else {
         var78 = -1;
      }

      VehicleAimReticleProfileProvider reticleProvider;
      label150: {
         int turretWeapon = var78;
         reticleProvider = vehicle instanceof VehicleAimReticleProfileProvider ? (VehicleAimReticleProfileProvider)vehicle : null;
         if (reticleProvider != null) {
            VehicleAimReticleRole var53 = reticleProvider.getVehicleAimReticleRole(turretSeat, turretWeapon);
            if (var53 != null) {
               var79 = var53.getOpticalCameraPolicy();
               break label150;
            }
         }

         var79 = null;
      }

      VehicleAimOpticalCameraPolicy turretOpticalPolicy = var79;
      boolean hideTypedBvpRoot = reticleProvider != null
         ? turretOpticalPolicy == VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
         : this.hideForTurretControllerWhileZooming();
      $i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1 = vehicle.getPassengerWeaponStationControllerIndex();
      Integer var62 = $i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1;
      int itx = var62.intValue();
      int $i$a$-takeIf-VehicleModel$setCustomAnimations$stationWeapon$1 = 0;
      Integer var80 = itx >= 0 ? var62 : null;
      int var81;
      if ((itx >= 0 ? var62 : null) != null) {
         $i$a$-takeIf-VehicleModel$setCustomAnimations$stationWeapon$1 = var80.intValue();
         int $i$a$-let-VehicleModel$setCustomAnimations$stationWeapon$2 = 0;
         var81 = vehicle.getSelectedWeapon($i$a$-takeIf-VehicleModel$setCustomAnimations$stationWeapon$1);
      } else {
         var81 = -1;
      }

      label144: {
         int stationWeapon = var81;
         if (reticleProvider != null) {
            VehicleAimReticleRole var63 = reticleProvider.getVehicleAimReticleRole($i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1, stationWeapon);
            if (var63 != null) {
               var82 = var63.getOpticalCameraPolicy();
               break label144;
            }
         }

         var82 = null;
      }

      VehicleAimOpticalCameraPolicy stationOpticalPolicy = var82;
      boolean hideTypedBvpStation = reticleProvider != null
         ? stationOpticalPolicy == VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
         : this.hideForPassengerWeaponStationControllerWhileZooming();
      this.hideForTurretControllerWhileZooming = ClientEventHandler.zoomVehicle
         && minecraft.options.getCameraType() == CameraType.FIRST_PERSON
         && vehicle.getNthEntity(turretSeat) == localPlayer
         && hideTypedBvpRoot;
      this.hideForPassengerWeaponStationControllerWhileZooming = ClientEventHandler.zoomVehicle
         && minecraft.options.getCameraType() == CameraType.FIRST_PERSON
         && vehicle.getNthEntity($i$a$-takeIf-VehicleModel$setCustomAnimations$turretWeapon$1) == localPlayer
         && hideTypedBvpStation;
      Iterable $this$forEach$iv = transforms;
      $i$a$-takeIf-VehicleModel$setCustomAnimations$stationWeapon$1 = 0;

      for (Object element$iv : $this$forEach$iv) {
         Pair var27 = (Pair)element$iv;
         int $i$a$-forEach-VehicleModel$setCustomAnimations$1 = 0;
         String name = (String)var27.component1();
         VehicleModel.TransformContext transform = (VehicleModel.TransformContext)var27.component2();
         CoreGeoBone bone = this.getAnimationProcessor().getBone(name);
         if (bone != null) {
            transform.transform(bone, (T)vehicle, animationState);
         }
      }
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   public boolean hideForPassengerWeaponStationControllerWhileZooming() {
      return this.hideForTurretControllerWhileZooming();
   }

   public float getBoneRotX(float t) {
      return t;
   }

   public float getBoneMoveY(float t) {
      return t;
   }

   public float getBoneMoveZ(float t) {
      return t;
   }

   public float getTrackDistance() {
      return 2.0F;
   }

   private final boolean profiledTrackPoseInto(boolean left, int index) {
      if (this.runningGearProfile != null) {
         TrackRenderProfile var10000 = this.runningGearProfile.getTrackRender();
         if (var10000 != null) {
            TrackRenderProfile track = var10000;
            if (track.getMode() != TrackRenderMode.LINKS) {
               return false;
            }

            RunningGearSide side = left ? RunningGearSide.LEFT : RunningGearSide.RIGHT;
            float phase = RunningGearTrackEvaluator.normalizePhase(left ? this.leftTrack : this.rightTrack, this.runningGearTrackAnimationLength)
               * track.side(side).getDirection();
            if (this.trackPoseCacheProfile != track) {
               ArraysKt.fill$default(this.trackPoseCacheLeft, Float.NaN, 0, 0, 6, null);
               ArraysKt.fill$default(this.trackPoseCacheRight, Float.NaN, 0, 0, 6, null);
               this.trackPoseCacheProfile = track;
            }

            float[] cache = left ? this.trackPoseCacheLeft : this.trackPoseCacheRight;
            int base = index * 5;
            if (index >= 0 && base + 4 < cache.length && cache[base] == phase) {
               System.arraycopy(cache, base + 1, this.profiledTrackPose, 0, 4);
               return true;
            }

            RunningGearTrackEvaluator.linkPoseInto(track, side, index, phase, this.profiledTrackPose, 0);
            if (0 <= index ? index < 4096 : false) {
               if (base + 4 >= cache.length) {
                  int var9 = 0;
                  int var10 = Math.max(base + 5, cache.length * 2);

                  float[] var11;
                  for (var11 = new float[var10]; var9 < var10; var9++) {
                     var11[var9] = Float.NaN;
                  }

                  System.arraycopy(cache, 0, var11, 0, cache.length);
                  cache = var11;
                  if (left) {
                     this.trackPoseCacheLeft = var11;
                  } else {
                     this.trackPoseCacheRight = var11;
                  }
               }

               cache[base] = phase;
               System.arraycopy(this.profiledTrackPose, 0, cache, base + 1, 4);
            }

            return true;
         }
      }

      return false;
   }

   protected final float wrap(float value, int range) {
      return (value % range + range) % range;
   }

   private static final void getModelResource$lambda$0(VehicleEntity $vehicle, Logger logger) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(logger, "logger");
      logger.error("failed to load model for {}!", $vehicle);
   }

   private static final void getTextureResource$lambda$1(VehicleEntity $vehicle, Logger logger) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(logger, "logger");
      logger.error("failed to load texture for {}!", $vehicle);
   }

   private static final void collectTransform$lambda$2(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.hideForTurretControllerWhileZooming);
   }

   private static final void collectTransform$lambda$3(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.hideForPassengerWeaponStationControllerWhileZooming);
   }

   private static final void collectTransform$lambda$4(CoreGeoBone bone, VehicleEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setScaleZ(10 * vehicle.getLaserLength());
      float scale = RangesKt.coerceAtMost(Mth.lerp(state.getPartialTick(), vehicle.getLaserScaleO(), vehicle.getLaserScale()), 1.2F);
      bone.setScaleX(scale);
      bone.setScaleY(scale);
   }

   private static final void collectTransform$lambda$5(VehicleModel this$0, CoreGeoBone bone, VehicleEntity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      float a = vehicle.getYawWhileShoot();
      float r = (Mth.abs(a) - 90.0F) / 90.0F;
      float r2 = Mth.abs(a) <= 90.0F ? a / 90.0F : (a < 0.0F ? -(180.0F + a) / 90.0F : (180.0F - a) / 90.0F);
      bone.setPosX(r2 * this$0.recoilShake * 0.5F);
      bone.setPosZ(r * this$0.recoilShake * 1.0F);
      bone.setRotX(r * this$0.recoilShake * (float) (Math.PI / 180.0));
      bone.setRotZ(r2 * this$0.recoilShake * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$6(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotY(this$0.turretYRot * (float) (Math.PI / 180.0));
      CoreGeoBone turretLaser = this$0.getAnimationProcessor().getBone("turretLaser");
      if (turretLaser != null) {
         turretLaser.setRotY(bone.getRotY());
      }

      bone.setHidden(this$0.nativeTurretHidden);
   }

   private static final void collectTransform$lambda$7(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotX(this$0.barrelPitch * (float) (Math.PI / 180.0));
      CoreGeoBone barrelLaser = this$0.getAnimationProcessor().getBone("barrelLaser");
      if (barrelLaser != null) {
         barrelLaser.setRotX(bone.getRotX());
      }
   }

   private static final void collectTransform$lambda$8(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotY(this$0.passengerWeaponStationYaw * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$9(VehicleModel this$0, CoreGeoBone bone, VehicleEntity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotX(this$0.passengerWeaponStationPitchRadians);
   }

   private static final void collectTransform$lambda$10(
      VehicleModel this$0, boolean $isL, int $index, CoreGeoBone bone, VehicleEntity var4, AnimationState var5
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var4, "<unused var>");
      Intrinsics.checkNotNullParameter(var5, "<unused var>");
      boolean hasProfile = this$0.profiledTrackPoseInto($isL, $index);
      float trackPhase = $isL ? this$0.leftTrack : this$0.rightTrack;
      bone.setRotX(
         hasProfile
            ? this$0.profiledTrackPose[2] * (float) (Math.PI / 180.0)
            : -this$0.getBoneRotX(this$0.wrap(trackPhase + this$0.getTrackDistance() * $index, this$0.runningGearTrackAnimationLength))
               * (float) (Math.PI / 180.0)
      );
      bone.setScaleZ(hasProfile ? this$0.profiledTrackPose[3] : 1.0F);
   }

   private static final void collectTransform$lambda$11(
      VehicleModel this$0, boolean $isL, int $index, CoreGeoBone bone, VehicleEntity var4, AnimationState var5
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var4, "<unused var>");
      Intrinsics.checkNotNullParameter(var5, "<unused var>");
      if (this$0.profiledTrackPoseInto($isL, $index)) {
         bone.setPosY(this$0.profiledTrackPose[0]);
         bone.setPosZ(this$0.profiledTrackPose[1]);
      } else {
         float trackPhase = $isL ? this$0.leftTrack : this$0.rightTrack;
         float t = this$0.wrap(trackPhase + this$0.getTrackDistance() * $index, this$0.runningGearTrackAnimationLength);
         bone.setPosY(this$0.getBoneMoveY(t));
         bone.setPosZ(this$0.getBoneMoveZ(t));
      }
   }

   private static final void collectTransform$lambda$12(boolean $isL, VehicleModel this$0, CoreGeoBone bone, VehicleEntity var3, AnimationState var4) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      Intrinsics.checkNotNullParameter(var4, "<unused var>");
      bone.setRotX(1.5F * ($isL ? this$0.leftWheelRot : this$0.rightWheelRot));
      bone.setRotY(this$0.rudderRotation);
   }

   private static final void collectTransform$lambda$13(boolean $isL, VehicleModel this$0, CoreGeoBone bone, VehicleEntity var3, AnimationState var4) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      Intrinsics.checkNotNullParameter(var4, "<unused var>");
      bone.setRotX(1.5F * ($isL ? this$0.leftWheelRot : this$0.rightWheelRot));
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getAnimationResource(GeoAnimatable p0) {
      return this.getAnimationResource((T)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getModelResource(GeoAnimatable p0) {
      return this.getModelResource((T)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureResource(GeoAnimatable p0) {
      return this.getTextureResource((T)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void setCustomAnimations(GeoAnimatable p0, long p1, AnimationState p2) {
      this.setCustomAnimations((T)p0, p1, p2);
   }

   static {
      Pattern var10000 = Pattern.compile("^track(?<type>Mov|Rot)(?<direction>[LR])(?<id>\\d+)$");
      Intrinsics.checkNotNullExpressionValue(var10000, "compile(...)");
      TRACK_PATTERN = var10000;
      var10000 = Pattern.compile("^wheel(?<direction>[LR]).*$");
      Intrinsics.checkNotNullExpressionValue(var10000, "compile(...)");
      WHEEL_PATTERN = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      private final <T extends VehicleEntity & GeoAnimatable> DefaultVehicleResource getDefault(T vehicle) {
         DefaultVehicleResource var10000 = VehicleResource.getDefault(vehicle);
         Intrinsics.checkNotNullExpressionValue(var10000, "getDefault(...)");
         return var10000;
      }

      @NotNull
      public final Pattern getTRACK_PATTERN() {
         return VehicleModel.TRACK_PATTERN;
      }

      @NotNull
      public final Pattern getWHEEL_PATTERN() {
         return VehicleModel.WHEEL_PATTERN;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public interface TransformContext<T extends VehicleEntity & GeoAnimatable> {
      void transform(@NotNull CoreGeoBone var1, @NotNull T var2, @NotNull AnimationState<T> var3);
   }
}
