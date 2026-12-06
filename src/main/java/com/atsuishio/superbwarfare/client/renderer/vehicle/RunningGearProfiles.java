package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.ArrayIteratorKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RunningGearProfiles {
   @NotNull
   public static final RunningGearProfiles INSTANCE = new RunningGearProfiles();
   @NotNull
   private static final WeakHashMap<RunningGearResource, RunningGearProfiles.Cached> cache = new WeakHashMap<>();

   private RunningGearProfiles() {
   }

   @JvmStatic
   @Nullable
   public static final RunningGearResource resourceIdentity(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      DefaultVehicleResource var10000 = CustomData.VEHICLE_RESOURCE.get(VehicleResource.getRegistryId(vehicle.getType()));
      return var10000 != null ? var10000.getRunningGear() : null;
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   @Nullable
   public static final RunningGearProfile resolve(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      RunningGearResource var10000 = VehicleResource.getDefault(vehicle).getRunningGear();
      if (var10000 == null) {
         return null;
      } else {
         RunningGearResource raw = var10000;
         boolean shouldLogError = false;
         WeakHashMap var4 = cache;
         RunningGearProfiles.Cached var13;
         synchronized (var4) {
            int $i$a$_synchronized_RunningGearProfiles$resolve$cached$1 = 0;
            RunningGearProfiles.Cached var12 = cache.get(raw);
            if (var12 == null) {
               RunningGearProfiles.Cached var6 = INSTANCE.validate(raw);
               int $i$a$_also_RunningGearProfiles$resolve$cached$1$value$1 = 0;
               cache.put(raw, var6);
               var12 = var6;
            }

            RunningGearProfiles.Cached value = var12;
            shouldLogError = value.getError() != null && !value.getErrorLogged();
            value.setErrorLogged(value.getErrorLogged() || shouldLogError);
            var13 = value;
         }

         RunningGearProfiles.Cached cached = var13;
         if (shouldLogError) {
            Mod.LOGGER.warn("Ignoring invalid running-gear client profile for {}: {}", VehicleResource.getRegistryId(vehicle.getType()), cached.getError());
         }

         return cached.getProfile();
      }
   }

   private final RunningGearProfiles.Cached validate(RunningGearResource raw) {
      RunningGearProfiles.Cached kind;
      try {
         List var34 = null;
         RunningGearProfiles exception = this;
         String leftWheels = raw.getType();
         String name$iv = "Type";
         int $i$f$enumValue = 0;

         Enum var23;
         try {
            String steering = exception.requireName(leftWheels, name$iv);
            Locale var29 = Locale.ROOT;
            Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
            String var30 = steering.toUpperCase(var29);
            Intrinsics.checkNotNullExpressionValue(var30, "toUpperCase(...)");
            var23 = RunningGearKind.valueOf(var30);
         } catch (IllegalArgumentException var14) {
            throw new IllegalArgumentException(name$iv + " has unsupported value " + leftWheels);
         }

         RunningGearKind kindx = (RunningGearKind)var23;
         if (raw.getRoadWheelCount() <= 0) {
            int $i$a$_require_RunningGearProfiles$validate$1 = 0;
            leftWheels = "RoadWheelCount must be positive";
            throw new IllegalArgumentException(leftWheels.toString());
         }

         RunningGearResource.WheelBones wheelBones = raw.getWheelBones();
         String[] var10001 = wheelBones.getLeft();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLeft(...)");
         List leftWheelsx = this.validateNames(var10001, "WheelBones.Left");
         var10001 = wheelBones.getRight();
         Intrinsics.checkNotNullExpressionValue(var10001, "getRight(...)");
         List rightWheels = this.validateNames(var10001, "WheelBones.Right");
         if (leftWheelsx.isEmpty() || rightWheels.isEmpty()) {
            int $i$a$_require_RunningGearProfiles$validate$2 = 0;
            String var26 = "both wheel-bone lists must be non-empty";
            throw new IllegalArgumentException(var26.toString());
         }

         RunningGearResource.TrackRender var31 = raw.getTrackRender();
         TrackRenderProfile var32;
         if (var31 != null) {
            RunningGearResource.TrackRender p0 = var31;
            int $i$a$_let_RunningGearProfiles$validate$track$1 = 0;
            var32 = this.validateTrack(p0);
         } else {
            var32 = null;
         }

         TrackRenderProfile track = var32;
         if (kindx == RunningGearKind.TRACKED != (track != null)) {
            int $i$a$_require_RunningGearProfiles$validate$3 = 0;
            String var27 = "TRACKED profiles require TrackRender and WHEELED profiles must omit it";
            throw new IllegalArgumentException(var27.toString());
         }

         label82: {
            RunningGearResource.SteeringRig var33 = raw.getSteering();
            if (var33 != null) {
               RunningGearResource.SteeringRig it = var33;
               int $i$a$_let_RunningGearProfiles$validate$steering$1 = 0;
               if (kindx != RunningGearKind.WHEELED) {
                  int $i$a$_require_RunningGearProfiles$validate$steering$1$1 = 0;
                  String var28 = "Steering requires WHEELED running gear";
                  throw new IllegalArgumentException(var28.toString());
               }

               var34 = INSTANCE.validateSteering(it, leftWheelsx, rightWheels);
               if (var34 != null) {
                  break label82;
               }
            }

            var34 = CollectionsKt.emptyList();
         }

         List steering = var34;
         kind = new RunningGearProfiles.Cached(new RunningGearProfile(leftWheelsx, rightWheels, track, steering), null, false, 4, null);
      } catch (IllegalArgumentException var15) {
         RunningGearProfiles.Cached var10000;
         String var10003 = var15.getMessage();
         if (var10003 == null) {
            var10003 = var15.getClass().getSimpleName();
         }

         var10000 = new RunningGearProfiles.Cached(null, var10003, false, 4, null);
         kind = var10000;
      }

      return kind;
   }

   private final List<WheelSteeringProfile> validateSteering(RunningGearResource.SteeringRig raw, List<String> leftWheels, List<String> rightWheels) {
      Integer var10000 = raw.getSchema();
      byte wheels = 1;
      if (var10000 == null || var10000 != wheels) {
         int $i$a$_require_RunningGearProfiles$validateSteering$1 = 0;
         String var30 = "Steering.Schema must be 1";
         throw new IllegalArgumentException(var30.toString());
      } else {
         RunningGearResource.SteeringWheel[] var52 = raw.getWheels();
         if (var52 == null) {
            int $i$a$_requireNotNull_RunningGearProfiles$validateSteering$wheels$1 = 0;
            String var34 = "Steering.Wheels is required";
            throw new IllegalArgumentException(var34.toString());
         } else {
            RunningGearResource.SteeringWheel[] wheelsx = var52;
            int wheelNames = wheelsx.length;
            if (1 <= wheelNames ? wheelNames >= 17 : true) {
               int $i$a$_require_RunningGearProfiles$validateSteering$2 = 0;
               String var32 = "Steering.Wheels must contain 1..16 entries";
               throw new IllegalArgumentException(var32.toString());
            } else {
               Set wheelNamesx = CollectionsKt.toSet(CollectionsKt.plus(leftWheels, rightWheels));
               if (wheelNamesx.size() != leftWheels.size() + rightWheels.size()) {
                  int $i$a$_require_RunningGearProfiles$validateSteering$3 = 0;
                  String var36 = "Steering requires distinct WheelBones identities";
                  throw new IllegalArgumentException(var36.toString());
               } else {
                  HashSet steeringNames = new HashSet();
                  HashSet assignedWheels = new HashSet();
                  int $i$f$map = 0;
                  RunningGearResource.SteeringWheel[] $this$mapTo$iv$iv = wheelsx;
                  var destination$iv$iv = new ArrayList(wheelsx.length);
                  int $i$f$mapTo = 0;
                  int var14 = 0;

                  for (int var15 = wheelsx.length; var14 < var15; var14++) {
                     Object item$iv$iv = $this$mapTo$iv$iv[var14];
                     int $i$a$_map_RunningGearProfiles$validateSteering$profiles$1 = 0;
                     if (item$iv$iv == null) {
                        int $i$a$_requireNotNull_RunningGearProfiles$validateSteering$profiles$1$wheel$1 = 0;
                        String var38 = "Steering.Wheels cannot contain null";
                        throw new IllegalArgumentException(var38.toString());
                     }

                     String steeringBone = INSTANCE.requireName(((RunningGearResource.SteeringWheel)item$iv$iv).getSteeringBone(), "SteeringBone");
                     String wheelBone = INSTANCE.requireName(((RunningGearResource.SteeringWheel)item$iv$iv).getWheelBone(), "WheelBone");
                     if (steeringBone.length() > 96 || wheelBone.length() > 96) {
                        int $i$a$_require_RunningGearProfiles$validateSteering$profiles$1$1 = 0;
                        String var44 = "steering bone name too long";
                        throw new IllegalArgumentException(var44.toString());
                     }

                     if (!wheelNamesx.contains(wheelBone) || !assignedWheels.add(wheelBone)) {
                        int $i$a$_require_RunningGearProfiles$validateSteering$profiles$1$2 = 0;
                        String var42 = "Steering.WheelBone must identify one distinct declared spin bone";
                        throw new IllegalArgumentException(var42.toString());
                     }

                     if (wheelNamesx.contains(steeringBone) || !steeringNames.add(steeringBone)) {
                        int $i$a$_require_RunningGearProfiles$validateSteering$profiles$1$3 = 0;
                        String var40 = "SteeringBone must be distinct from every spin bone and other steering parent";
                        throw new IllegalArgumentException(var40.toString());
                     }

                     Float var53 = ((RunningGearResource.SteeringWheel)item$iv$iv).getMaxAngleDegrees();
                     if (var53 == null) {
                        int $i$a$_requireNotNull_RunningGearProfiles$validateSteering$profiles$1$maximum$1 = 0;
                        String var47 = "MaxAngleDegrees is required";
                        throw new IllegalArgumentException(var47.toString());
                     }

                     float maximum = var53.floatValue();
                     if (Float.isInfinite(maximum) || Float.isNaN(maximum) || !(maximum > 0.0F) || !(maximum <= 90.0F)) {
                        int $i$a$_require_RunningGearProfiles$validateSteering$profiles$1$4 = 0;
                        String var45 = "MaxAngleDegrees must be finite and in (0,90]";
                        throw new IllegalArgumentException(var45.toString());
                     }

                     var10000 = ((RunningGearResource.SteeringWheel)item$iv$iv).getSign();
                     if (var10000 == null) {
                        int $i$a$_requireNotNull_RunningGearProfiles$validateSteering$profiles$1$sign$1 = 0;
                        String var50 = "Sign is required";
                        throw new IllegalArgumentException(var50.toString());
                     }

                     int sign = var10000.intValue();
                     if (sign != -1 && sign != 1) {
                        int $i$a$_require_RunningGearProfiles$validateSteering$profiles$1$5 = 0;
                        String var48 = "Sign must be -1 or 1";
                        throw new IllegalArgumentException(var48.toString());
                     }

                     destination$iv$iv.add(new WheelSteeringProfile(steeringBone, wheelBone, maximum, sign));
                  }

                  List profiles = (List)destination$iv$iv;
                  List var55 = List.copyOf(profiles);
                  Intrinsics.checkNotNullExpressionValue(var55, "copyOf(...)");
                  return var55;
               }
            }
         }
      }
   }

   private final TrackRenderProfile validateTrack(RunningGearResource.TrackRender raw) {
      RunningGearProfiles linkFit = this;
      String evaluationLayout = raw.getMode();
      String name$iv = "TrackRender.Mode";
      int $i$f$enumValue = 0;

      Enum var60;
      try {
         String topPath = linkFit.requireName(evaluationLayout, name$iv);
         Locale var10000 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         String var88 = topPath.toUpperCase(var10000);
         Intrinsics.checkNotNullExpressionValue(var88, "toUpperCase(...)");
         var60 = TrackRenderMode.valueOf(var88);
      } catch (IllegalArgumentException var38) {
         throw new IllegalArgumentException(name$iv + " has unsupported value " + evaluationLayout);
      }

      TrackRenderMode mode = (TrackRenderMode)var60;
      RunningGearProfiles var40 = this;
      name$iv = raw.getLinkFit();
      String name$ivx = "TrackRender.LinkFit";
      int $i$f$enumValuex = 0;

      Enum var67;
      try {
         String explicitSidePath = var40.requireName(name$iv, name$ivx);
         Locale var89 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         String var90 = explicitSidePath.toUpperCase(var89);
         Intrinsics.checkNotNullExpressionValue(var90, "toUpperCase(...)");
         var67 = TrackLinkFit.valueOf(var90);
      } catch (IllegalArgumentException var37) {
         throw new IllegalArgumentException(name$ivx + " has unsupported value " + name$iv);
      }

      TrackLinkFit linkFitx = (TrackLinkFit)var67;
      if (raw.getLinkCount() <= 0) {
         int $i$a$_require_RunningGearProfiles$validateTrack$1 = 0;
         name$iv = "TrackRender.LinkCount must be positive";
         throw new IllegalArgumentException(name$iv.toString());
      } else {
         this.requireFinitePositive(raw.getPhaseDistance(), "TrackRender.PhaseDistance");
         float var41 = raw.getTravelScale();
         if (Float.isInfinite(var41) || Float.isNaN(var41) || !(raw.getTravelScale() >= 0.0F)) {
            int $i$a$_require_RunningGearProfiles$validateTrack$2 = 0;
            name$iv = "TrackRender.TravelScale must be finite and non-negative";
            throw new IllegalArgumentException(name$iv.toString());
         } else {
            boolean var91;
            label201: {
               float var42 = raw.getLinkHalfThickness();
               if (!Float.isInfinite(var42) && !Float.isNaN(var42)) {
                  float var43 = raw.getLinkHalfThickness();
                  if (0.0F <= var43 ? var43 <= 64.0F : false) {
                     var91 = true;
                     break label201;
                  }
               }

               var91 = false;
            }

            if (!var91) {
               int $i$a$_require_RunningGearProfiles$validateTrack$3 = 0;
               name$iv = "TrackRender.LinkHalfThickness must be finite and between zero and 64 model units";
               throw new IllegalArgumentException(name$iv.toString());
            } else if (linkFitx == TrackLinkFit.RIGID_PATH
               && (raw.getTravelScale() != 1.0F || !(Math.abs(raw.getPhaseDistance() * raw.getLinkCount() - 100.0F) < 0.001F))) {
               int $i$a$_require_RunningGearProfiles$validateTrack$4 = 0;
               name$iv = "Rigid track links require unit travel scale and one complete closed-path phase cycle";
               throw new IllegalArgumentException(name$iv.toString());
            } else {
               RunningGearResource.TrackBounds var10001 = raw.getEvaluationLayout();
               if (var10001 == null) {
                  $i$f$enumValue = 0;
                  String var59 = "TrackRender.EvaluationLayout is required";
                  throw new IllegalArgumentException(var59.toString());
               } else {
                  TrackBoundsProfile evaluationLayoutx = this.validateBounds(var10001, "TrackRender.EvaluationLayout");
                  LinkedHashMap sides = new LinkedHashMap(2);
                  Iterator var56 = ArrayIteratorKt.iterator(raw.getSides());

                  while (var56.hasNext()) {
                     RunningGearResource.TrackSide rawSide = (RunningGearResource.TrackSide)var56.next();
                     if (rawSide == null) {
                        int $i$a$_requireNotNull_RunningGearProfiles$validateTrack$side$1 = 0;
                        String var71 = "TrackRender.Sides cannot contain null";
                        throw new IllegalArgumentException(var71.toString());
                     }

                     TrackSideProfile side = this.validateSide(rawSide, mode);
                     if (sides.put(side.getSide(), side) != null) {
                        int $i$a$_require_RunningGearProfiles$validateTrack$5 = 0;
                        String var74 = "TrackRender.Sides must contain exactly LEFT and RIGHT";
                        throw new IllegalArgumentException(var74.toString());
                     }
                  }

                  if (sides.size() != 2) {
                     int $i$a$_require_RunningGearProfiles$validateTrack$6 = 0;
                     String var66 = "TrackRender.Sides must contain exactly LEFT and RIGHT";
                     throw new IllegalArgumentException(var66.toString());
                  } else {
                     TrackRenderMode var100 = null;
                     Object var97 = null;
                     int var101 = 0;
                     Collection var92 = sides.values();
                     Intrinsics.checkNotNullExpressionValue(var92, "<get-values>(...)");
                     var $this$count$iv = var92;
                     int $i$f$count = 0;
                     int _explicitSideCount;
                     if (((Collection)$this$count$iv).isEmpty()) {
                        _explicitSideCount = 0;
                     } else {
                        int count$iv = 0;

                        for (Object element$iv : $this$count$iv) {
                           TrackSideProfile it = (TrackSideProfile)element$iv;
                           int $i$a$_count_RunningGearProfiles$validateTrack$explicitSidePathCount$1 = 0;
                           if (it.getPath() != null) {
                              if (++count$iv < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        _explicitSideCount = count$iv;
                     }

                     $i$f$enumValue = _explicitSideCount;
                     RunningGearResource.TrackPath var94 = raw.getPath();
                     TrackPathProfile var95;
                     if (var94 != null) {
                        RunningGearResource.TrackPath it = var94;
                        int $i$a$_let_RunningGearProfiles$validateTrack$topPath$1 = 0;
                        var95 = validatePath$default(INSTANCE, it, null, 2, null);
                     } else {
                        var95 = null;
                     }

                     TrackPathProfile topPath = var95;
                     Collection var96 = sides.values();
                     Intrinsics.checkNotNullExpressionValue(var96, "<get-values>(...)");
                     Iterable $this$firstOrNull$iv = var96;
                     int $i$f$firstOrNull = 0;
                     Iterator var82 = $this$firstOrNull$iv.iterator();

                     while (true) {
                        if (var82.hasNext()) {
                           Object element$ivx = var82.next();
                           TrackSideProfile it = (TrackSideProfile)element$ivx;
                           int $i$a$_firstOrNull_RunningGearProfiles$validateTrack$explicitSidePath$1 = 0;
                           if (it.getPath() == null) {
                              continue;
                           }

                           var97 = element$ivx;
                           break;
                        }

                        var97 = null;
                        break;
                     }

                     TrackPathProfile explicitSidePath = (TrackSideProfile)var97 != null ? ((TrackSideProfile)var97).getPath() : null;
                     TrackPathProfile var98 = topPath;
                     if (topPath == null) {
                        var98 = explicitSidePath;
                        if (explicitSidePath == null) {
                           throw new IllegalArgumentException("TrackRender.Path is required");
                        }
                     }

                     TrackPathProfile path = var98;
                     if ($i$f$enumValue == 1) {
                        TrackPathProfile var99 = topPath;
                        if (topPath == null) {
                           var99 = explicitSidePath;
                           Intrinsics.checkNotNull(explicitSidePath);
                        }

                        TrackPathProfile fillPath = var99;

                        for (RunningGearSide sideKey : RunningGearSide.getEntries()) {
                           TrackSideProfile sideProfile = (TrackSideProfile)sides.get(sideKey);
                           if (sideProfile != null && sideProfile.getPath() == null) {
                              sides.put(sideKey, TrackSideProfile.copy$default(sideProfile, null, 0, null, null, null, null, null, null, fillPath, 255, null));
                           }
                        }
                     }

                     TrackAutoProfile var102;
                     float var10002;
                     float var10003;
                     TrackBoundsProfile var10004;
                     Map var10005;
                     TrackPathProfile var10006;
                     float var10007;
                     TrackLinkFit var10008;
                     label154: {
                        var100 = mode;
                        var101 = raw.getLinkCount();
                        var10002 = raw.getPhaseDistance();
                        var10003 = raw.getTravelScale();
                        var10004 = evaluationLayoutx;
                        var10005 = sides;
                        var10006 = path;
                        var10007 = raw.getLinkHalfThickness();
                        var10008 = linkFitx;
                        RunningGearResource.TrackAuto var10009 = raw.getAuto();
                        if (var10009 != null) {
                           RunningGearResource.TrackAuto var86 = var10009;
                           float var24 = var10007;
                           Map var22 = var10005;
                           float var20 = var10003;
                           float var19 = var10002;
                           int var18 = var101;
                           int $i$a$_let_RunningGearProfiles$validateTrack$7 = 0;
                           TrackAutoProfile var26 = this.validateAuto(var86);
                           var100 = mode;
                           var101 = var18;
                           var10002 = var19;
                           var10003 = var20;
                           var10004 = evaluationLayoutx;
                           var10005 = var22;
                           var10006 = path;
                           var10007 = var24;
                           var10008 = linkFitx;
                           var102 = var26;
                           if (var26 != null) {
                              break label154;
                           }
                        }

                        var102 = TrackAutoProfile.DEFAULT;
                     }

                     TrackAutoProfile var27 = var102;
                     TrackLinkFit var28 = var10008;
                     float var29 = var10007;
                     TrackPathProfile var30 = var10006;
                     Map var31 = var10005;
                     TrackBoundsProfile var32 = var10004;
                     float var33 = var10003;
                     float var34 = var10002;
                     int var35 = var101;
                     TrackRenderMode var36 = var100;
                     return new TrackRenderProfile(var36, var35, var34, var33, var32, var31, var30, var29, var28, var27);
                  }
               }
            }
         }
      }
   }

   private final TrackAutoProfile validateAuto(RunningGearResource.TrackAuto raw) {
      float radii = raw.getOffsetX();
      if (Float.isInfinite(radii) || Float.isNaN(radii) || !(Math.abs(raw.getOffsetX()) <= 64.0F)) {
         int $i$a$_require_RunningGearProfiles$validateAuto$1 = 0;
         String var31 = "TrackRender.Auto.OffsetX must be finite, |x| <= 64";
         throw new IllegalArgumentException(var31.toString());
      } else {
         radii = raw.getOffsetY();
         if (Float.isInfinite(radii) || Float.isNaN(radii) || !(Math.abs(raw.getOffsetY()) <= 64.0F)) {
            int $i$a$_require_RunningGearProfiles$validateAuto$2 = 0;
            String var29 = "TrackRender.Auto.OffsetY must be finite, |y| <= 64";
            throw new IllegalArgumentException(var29.toString());
         } else {
            radii = raw.getFarLinksBlocks();
            if (Float.isInfinite(radii) || Float.isNaN(radii) || !(raw.getFarLinksBlocks() >= 0.0F)) {
               int $i$a$_require_RunningGearProfiles$validateAuto$3 = 0;
               String var27 = "TrackRender.Auto.FarLinksBlocks must be >= 0";
               throw new IllegalArgumentException(var27.toString());
            } else {
               boolean var41 = false;
               LinkedHashMap radiix = new LinkedHashMap();
               Map var10000 = raw.getRadii();
               Intrinsics.checkNotNullExpressionValue(var10000, "getRadii(...)");

               for (Entry var4 : (java.util.Set<Entry>)(java.util.Set)var10000.entrySet()) {
                  boolean var40 = false;
                  String name;
                  Float value;
                  label84: {
                     name = (String)var4.getKey();
                     value = (Float)var4.getValue();
                     this.requireName(name, "TrackRender.Auto.Radii bone");
                     if (value != null) {
                        float var7 = value;
                        if (!Float.isInfinite(var7) && !Float.isNaN(var7) && value > 0.0F && value <= 256.0F) {
                           var40 = true;
                           break label84;
                        }
                     }

                     var40 = false;
                  }

                  if (!var40) {
                     int $i$a$_require_RunningGearProfiles$validateAuto$4 = 0;
                     String var34 = "TrackRender.Auto.Radii." + name + " must be in (0,256]";
                     throw new IllegalArgumentException(var34.toString());
                  }

                  radiix.put(name, value);
               }

               RunningGearResource.WheelBones order;
               float var10001;
               float var10002;
               Map var10003;
               List var10004;
               label70: {
                  order = raw.getOrder();
                  var41 = raw.isEnabled();
                  var10001 = raw.getOffsetX();
                  var10002 = raw.getOffsetY();
                  var10003 = Map.copyOf(radiix);
                  Intrinsics.checkNotNullExpressionValue(var10003, "copyOf(...)");
                  if (order != null) {
                     Map var12 = var10003;
                     float var11 = var10002;
                     float var10 = var10001;
                     boolean var9 = var41;
                     int $i$a$_let_RunningGearProfiles$validateAuto$5 = 0;
                     RunningGearProfiles var42 = INSTANCE;
                     String[] var44 = order.getLeft();
                     Intrinsics.checkNotNullExpressionValue(var44, "getLeft(...)");
                     List var13 = var42.validateNames(var44, "TrackRender.Auto.Order.Left");
                     var41 = var9;
                     var10001 = var10;
                     var10002 = var11;
                     var10003 = var12;
                     var10004 = var13;
                     if (var13 != null) {
                        break label70;
                     }
                  }

                  var10004 = CollectionsKt.emptyList();
               }

               List var10005;
               label65: {
                  if (order != null) {
                     List var39 = var10004;
                     Map var38 = var10003;
                     float var37 = var10002;
                     float var36 = var10001;
                     boolean var35 = var41;
                     int $i$a$_let_RunningGearProfiles$validateAuto$6 = 0;
                     RunningGearProfiles var43 = INSTANCE;
                     String[] var45 = order.getRight();
                     Intrinsics.checkNotNullExpressionValue(var45, "getRight(...)");
                     List var14 = var43.validateNames(var45, "TrackRender.Auto.Order.Right");
                     var41 = var35;
                     var10001 = var36;
                     var10002 = var37;
                     var10003 = var38;
                     var10004 = var39;
                     var10005 = var14;
                     if (var14 != null) {
                        break label65;
                     }
                  }

                  var10005 = CollectionsKt.emptyList();
               }

               float var15 = raw.getFarLinksBlocks();
               List var16 = var10005;
               List var17 = var10004;
               Map var18 = var10003;
               float var19 = var10002;
               float var20 = var10001;
               boolean var21 = var41;
               return new TrackAutoProfile(var21, var20, var19, var18, var17, var16, var15);
            }
         }
      }
   }

   private final TrackSideProfile validateSide(RunningGearResource.TrackSide raw, TrackRenderMode mode) {
      String sideName = raw.getSide();
      String var46;
      if (sideName != null) {
         Locale var10000 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         var46 = sideName.toUpperCase(var10000);
         Intrinsics.checkNotNullExpressionValue(var46, "toUpperCase(...)");
      } else {
         var46 = null;
      }

      String movePrefix = var46;
      if (movePrefix != null) {
         RunningGearSide var47 = null;
         label141: {
            label140: {
               switch (movePrefix.hashCode()) {
                  case 76:
                     if (!movePrefix.equals("L")) {
                        throw new IllegalArgumentException("invalid TrackRender side " + sideName);
                     }
                     break label140;
                  case 82:
                     if (!movePrefix.equals("R")) {
                        throw new IllegalArgumentException("invalid TrackRender side " + sideName);
                     }
                     break;
                  case 2332679:
                     if (!movePrefix.equals("LEFT")) {
                        throw new IllegalArgumentException("invalid TrackRender side " + sideName);
                     }
                     break label140;
                  case 77974012:
                     if (!movePrefix.equals("RIGHT")) {
                        throw new IllegalArgumentException("invalid TrackRender side " + sideName);
                     }
                     break;
                  default:
                     throw new IllegalArgumentException("invalid TrackRender side " + sideName);
               }

               var47 = RunningGearSide.RIGHT;
               break label141;
            }

            var47 = RunningGearSide.LEFT;
         }

         RunningGearSide side = var47;
         if (raw.getDirection() != -1 && raw.getDirection() != 1) {
            int $i$a$_require_RunningGearProfiles$validateSide$1 = 0;
            String var43 = "TrackRender side " + raw.getSide() + " Direction must be -1 or 1";
            throw new IllegalArgumentException(var43.toString());
         } else {
            boolean var48 = false;
            label116: {
               this.validateBounds(raw, "TrackRender side " + raw.getSide());
               float var32 = raw.getXCenter();
               if (!Float.isInfinite(var32) && !Float.isNaN(var32)) {
                  float var33 = raw.getYBottom();
                  if (!Float.isInfinite(var33) && !Float.isNaN(var33)) {
                     float var34 = raw.getYTop();
                     if (!Float.isInfinite(var34) && !Float.isNaN(var34)) {
                        var48 = true;
                        break label116;
                     }
                  }
               }

               var48 = false;
            }

            if (!var48) {
               int $i$a$_require_RunningGearProfiles$validateSide$2 = 0;
               String var41 = "TrackRender side " + raw.getSide() + " coordinates must be finite";
               throw new IllegalArgumentException(var41.toString());
            } else if (!(raw.getYTop() > raw.getYBottom())) {
               int $i$a$_require_RunningGearProfiles$validateSide$3 = 0;
               String var39 = "TrackRender side " + raw.getSide() + " YTop must exceed YBottom";
               throw new IllegalArgumentException(var39.toString());
            } else {
               float[] var49 = raw.getRoadCenters();
               Intrinsics.checkNotNullExpressionValue(var49, "getRoadCenters(...)");
               float[] $this$forEach$iv = var49;
               int $i$f$forEach = 0;
               int var7 = 0;

               for (int var8 = $this$forEach$iv.length; var7 < var8; var7++) {
                  float element$iv = $this$forEach$iv[var7];
                  int $i$a$_forEach_RunningGearProfiles$validateSide$4 = 0;
                  if (Float.isInfinite(element$iv) || Float.isNaN(element$iv)) {
                     int $i$a$_require_RunningGearProfiles$validateSide$4$1 = 0;
                     String var45 = "TrackRender side " + raw.getSide() + " RoadCenters must be finite";
                     throw new IllegalArgumentException(var45.toString());
                  }
               }

               if (mode == TrackRenderMode.LINKS) {
                  var46 = this.requireName(raw.getLinkMovePrefix(), "TrackRender side " + raw.getSide() + " LinkMovePrefix");
               } else {
                  var46 = raw.getLinkMovePrefix();
                  if (var46 == null) {
                     var46 = "";
                  }
               }

               movePrefix = var46;
               if (mode == TrackRenderMode.LINKS) {
                  var46 = this.requireName(raw.getLinkRotationPrefix(), "TrackRender side " + raw.getSide() + " LinkRotationPrefix");
               } else {
                  var46 = raw.getLinkRotationPrefix();
                  if (var46 == null) {
                     var46 = "";
                  }
               }

               String rotationPrefix = var46;
               RunningGearSide var52 = side;
               int var10001 = raw.getDirection();
               String var10002 = this.requireName(raw.getTrackBone(), "TrackRender side " + raw.getSide() + " TrackBone");
               String var10003 = this.requireName(raw.getBrokenBone(), "TrackRender side " + raw.getSide() + " BrokenBone");
               String var10004 = this.requireName(raw.getFallbackBone(), "TrackRender side " + raw.getSide() + " FallbackBone");
               String var10005 = movePrefix;
               String var10006 = rotationPrefix;
               String var10007 = raw.getLegacyFramePrefix();
               if (var10007 == null) {
                  var10007 = "";
               }

               RunningGearResource.TrackPath var10008 = raw.getPath();
               TrackPathProfile var53;
               if (var10008 != null) {
                  RunningGearResource.TrackPath var44 = var10008;
                  String var21 = var10007;
                  String var18 = var10004;
                  String var17 = var10003;
                  String var16 = var10002;
                  int var15 = var10001;
                  int $i$a$_let_RunningGearProfiles$validateSide$5 = 0;
                  TrackPathProfile var22 = INSTANCE.validatePath(var44, "TrackRender side " + raw.getSide() + " Path");
                  var52 = side;
                  var10001 = var15;
                  var10002 = var16;
                  var10003 = var17;
                  var10004 = var18;
                  var10005 = movePrefix;
                  var10006 = rotationPrefix;
                  var10007 = var21;
                  var53 = var22;
               } else {
                  var53 = null;
               }

               TrackPathProfile var23 = var53;
               String var24 = var10007;
               String var25 = var10006;
               String var26 = var10005;
               String var27 = var10004;
               String var28 = var10003;
               String var29 = var10002;
               int var30 = var10001;
               RunningGearSide var31 = var52;
               return new TrackSideProfile(var31, var30, var29, var28, var27, var26, var25, var24, var23);
            }
         }
      } else {
         throw new IllegalArgumentException("invalid TrackRender side " + sideName);
      }
   }

   private final TrackBoundsProfile validateBounds(RunningGearResource.TrackBounds raw, String name) {
      float var3 = raw.getYCenter();
      if (Float.isInfinite(var3) || Float.isNaN(var3)) {
         int $i$a$_require_RunningGearProfiles$validateBounds$1 = 0;
         String var9 = name + " YCenter must be finite";
         throw new IllegalArgumentException(var9.toString());
      } else {
         boolean var10000;
         label38: {
            this.requireFinitePositive(raw.getRadius(), name + " Radius");
            var3 = raw.getZRear();
            if (!Float.isInfinite(var3) && !Float.isNaN(var3)) {
               var3 = raw.getZFront();
               if (!Float.isInfinite(var3) && !Float.isNaN(var3) && raw.getZFront() > raw.getZRear()) {
                  var10000 = true;
                  break label38;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            int $i$a$_require_RunningGearProfiles$validateBounds$2 = 0;
            String var7 = name + " ZFront must be finite and exceed ZRear";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return new TrackBoundsProfile(raw.getYCenter(), raw.getRadius(), raw.getZRear(), raw.getZFront());
         }
      }
   }

   private final TrackPathProfile validatePath(RunningGearResource.TrackPath raw, String namePrefix) {
      boolean var10000;
      label64: {
         float var3 = raw.getSourceYMin();
         if (!Float.isInfinite(var3) && !Float.isNaN(var3)) {
            var3 = raw.getSourceYMax();
            if (!Float.isInfinite(var3) && !Float.isNaN(var3) && raw.getSourceYMax() > raw.getSourceYMin()) {
               var10000 = true;
               break label64;
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         int $i$a$_require_RunningGearProfiles$validatePath$1 = 0;
         String var10 = namePrefix + " source Y range is invalid";
         throw new IllegalArgumentException(var10.toString());
      } else {
         label47: {
            float var6 = raw.getSourceZMin();
            if (!Float.isInfinite(var6) && !Float.isNaN(var6)) {
               var6 = raw.getSourceZMax();
               if (!Float.isInfinite(var6) && !Float.isNaN(var6) && raw.getSourceZMax() > raw.getSourceZMin()) {
                  var10000 = true;
                  break label47;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            int $i$a$_require_RunningGearProfiles$validatePath$2 = 0;
            String var8 = namePrefix + " source Z range is invalid";
            throw new IllegalArgumentException(var8.toString());
         } else {
            float var10002 = raw.getSourceYMin();
            float var10003 = raw.getSourceYMax();
            float var10004 = raw.getSourceZMin();
            float var10005 = raw.getSourceZMax();
            float[][] var10007 = raw.getMoveY();
            Intrinsics.checkNotNullExpressionValue(var10007, "getMoveY(...)");
            List var10006 = this.validateCurve(var10007, namePrefix + ".MoveY");
            float[][] var10008 = raw.getMoveZ();
            Intrinsics.checkNotNullExpressionValue(var10008, "getMoveZ(...)");
            List var12 = this.validateCurve(var10008, namePrefix + ".MoveZ");
            float[][] var10009 = raw.getRotationX();
            Intrinsics.checkNotNullExpressionValue(var10009, "getRotationX(...)");
            return new TrackPathProfile(var10002, var10003, var10004, var10005, var10006, var12, this.validateCurve(var10009, namePrefix + ".RotationX"));
         }
      }
   }

   // $VF: synthetic method
   static TrackPathProfile validatePath$default(RunningGearProfiles var0, RunningGearResource.TrackPath var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = "TrackRender.Path";
      }

      return var0.validatePath(var1, var2);
   }

   private final List<TrackPathKeyframe> validateCurve(float[][] raw, String name) {
      if (((Object[])raw).length < 2) {
         int $i$a$_require_RunningGearProfiles$validateCurve$1 = 0;
         String var22 = name + " must contain at least two keyframes";
         throw new IllegalArgumentException(var22.toString());
      } else {
         Object[] $this$mapIndexed$iv = (Object[])raw;
         int $i$f$mapIndexed = 0;
         Object[] $this$mapIndexedTo$iv$iv = $this$mapIndexed$iv;
         var destination$iv$iv = new ArrayList($this$mapIndexed$iv.length);
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;
         int var10 = 0;

         for (int var11 = $this$mapIndexed$iv.length; var10 < var11; var10++) {
            Object item$iv$iv = $this$mapIndexedTo$iv$iv[var10];
            int var10001 = index$iv$iv++;
            float[] rawValues = (float[])item$iv$iv;
            int index = var10001;
            int $i$a$_mapIndexed_RunningGearProfiles$validateCurve$points$1 = 0;
            if (rawValues == null) {
               int $i$a$_requireNotNull_RunningGearProfiles$validateCurve$points$1$values$1 = 0;
               String var30 = name + " keyframe " + index + " must be [finite phase, finite value]";
               throw new IllegalArgumentException(var30.toString());
            }

            boolean var10000;
            label83: {
               if (rawValues.length == 2) {
                  float var16 = rawValues[0];
                  if (!Float.isInfinite(var16) && !Float.isNaN(var16)) {
                     var16 = rawValues[1];
                     if (!Float.isInfinite(var16) && !Float.isNaN(var16)) {
                        var10000 = true;
                        break label83;
                     }
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               int $i$a$_require_RunningGearProfiles$validateCurve$points$1$1 = 0;
               String var31 = name + " keyframe " + index + " must be [finite phase, finite value]";
               throw new IllegalArgumentException(var31.toString());
            }

            destination$iv$iv.add(new TrackPathKeyframe(rawValues[0], rawValues[1]));
         }

         List points = (List)destination$iv$iv;
         if (!(((TrackPathKeyframe)CollectionsKt.first(points)).getPhase() <= 0.0F) || !(((TrackPathKeyframe)CollectionsKt.last(points)).getPhase() >= 100.0F)) {
            $i$f$mapIndexed = 0;
            String var25 = name + " must cover phase 0 through 100";
            throw new IllegalArgumentException(var25.toString());
         } else {
            int indexx = 1;

            for (int var23 = points.size(); indexx < var23; indexx++) {
               if (!(((TrackPathKeyframe)points.get(indexx)).getPhase() > ((TrackPathKeyframe)points.get(indexx - 1)).getPhase())) {
                  int $i$a$_require_RunningGearProfiles$validateCurve$3 = 0;
                  String var27 = name + " phases must be strictly increasing";
                  throw new IllegalArgumentException(var27.toString());
               }
            }

            return points;
         }
      }
   }

   // $VF: synthetic method
   private final <T extends Enum<T>> T enumValue(String value, String name) {
      int $i$f$enumValue = 0;

      try {
         String var4 = this.requireName(value, name);
         Locale var10000 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         String var8 = var4.toUpperCase(var10000);
         Intrinsics.checkNotNullExpressionValue(var8, "toUpperCase(...)");
         var4 = var8;
         Intrinsics.reifiedOperationMarker(5, "T");
         return Enum.valueOf(null, var4);
      } catch (IllegalArgumentException var6) {
         throw new IllegalArgumentException(name + " has unsupported value " + value);
      }
   }

   private final List<String> validateNames(String[] values, String name) {
      int $i$f$mapIndexed = 0;
      String[] $this$mapIndexedTo$iv$iv = values;
      var destination$iv$iv = new ArrayList(values.length);
      int $i$f$mapIndexedTo = 0;
      int index$iv$iv = 0;
      int var9 = 0;

      for (int var10 = values.length; var9 < var10; var9++) {
         Object item$iv$iv = $this$mapIndexedTo$iv$iv[var9];
         int index = index$iv$iv++;
         int $i$a$_mapIndexed_RunningGearProfiles$validateNames$1 = 0;
         destination$iv$iv.add(INSTANCE.requireName((String)item$iv$iv, name + "[" + index + "]"));
      }

      return (List<String>)destination$iv$iv;
   }

   private final String requireName(String value, String name) {
      CharSequence var3 = value;
      if (var3 == null || StringsKt.isBlank(var3)) {
         int $i$a$_require_RunningGearProfiles$requireName$1 = 0;
         String var5 = name + " must be non-empty";
         throw new IllegalArgumentException(var5.toString());
      } else {
         return value;
      }
   }

   private final void requireFinitePositive(float value, String name) {
      if (Float.isInfinite(value) || Float.isNaN(value) || !(value > 0.0F)) {
         int $i$a$_require_RunningGearProfiles$requireFinitePositive$1 = 0;
         String var5 = name + " must be finite and positive";
         throw new IllegalArgumentException(var5.toString());
      }
   }

      private static final class Cached {
      @Nullable
      private final RunningGearProfile profile;
      @Nullable
      private final String error;
      private boolean errorLogged;

      public Cached(@Nullable RunningGearProfile profile, @Nullable String error, boolean errorLogged) {
         this.profile = profile;
         this.error = error;
         this.errorLogged = errorLogged;
      }

      // $VF: synthetic method
      public Cached(RunningGearProfile var1, String var2, boolean var3, int var4, DefaultConstructorMarker var5) {
      this(var1, var2, ((var4 & 4) != 0 ? (false) : var3));
   }

      @Nullable
      public final RunningGearProfile getProfile() {
         return this.profile;
      }

      @Nullable
      public final String getError() {
         return this.error;
      }

      public final boolean getErrorLogged() {
         return this.errorLogged;
      }

      public final void setErrorLogged(boolean var1) {
         this.errorLogged = var1;
      }

      @Nullable
      public final RunningGearProfile component1() {
         return this.profile;
      }

      @Nullable
      public final String component2() {
         return this.error;
      }

      public final boolean component3() {
         return this.errorLogged;
      }

      @NotNull
      public final RunningGearProfiles.Cached copy(@Nullable RunningGearProfile profile, @Nullable String error, boolean errorLogged) {
         return new RunningGearProfiles.Cached(profile, error, errorLogged);
      }

      // $VF: synthetic method
      public static RunningGearProfiles.Cached copy$default(
         RunningGearProfiles.Cached var0, RunningGearProfile var1, String var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.profile;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.error;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.errorLogged;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Cached(profile=" + this.profile + ", error=" + this.error + ", errorLogged=" + this.errorLogged + ")";
      }

      @Override
      public int hashCode() {
         int result = this.profile == null ? 0 : this.profile.hashCode();
         result = result * 31 + (this.error == null ? 0 : this.error.hashCode());
         return result * 31 + Boolean.hashCode(this.errorLogged);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RunningGearProfiles.Cached var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.profile, var2.profile)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.error, var2.error) ? false : this.errorLogged == var2.errorLogged;
         }
      }
   }
}
