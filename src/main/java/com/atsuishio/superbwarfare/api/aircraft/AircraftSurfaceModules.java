package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceModuleInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceTransform;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftSurfaceModules {
   @NotNull
   public static final AircraftSurfaceModules INSTANCE = new AircraftSurfaceModules();
   @JvmField
   @NotNull
   public static final ResourceLocation WING_LEFT = new ResourceLocation("superbwarfare", "wing_left");
   @JvmField
   @NotNull
   public static final ResourceLocation WING_RIGHT = new ResourceLocation("superbwarfare", "wing_right");
   @JvmField
   @NotNull
   public static final ResourceLocation ELEVATOR_LEFT = new ResourceLocation("superbwarfare", "elevator_left");
   @JvmField
   @NotNull
   public static final ResourceLocation ELEVATOR_RIGHT = new ResourceLocation("superbwarfare", "elevator_right");
   @JvmField
   @NotNull
   public static final ResourceLocation RUDDER = new ResourceLocation("superbwarfare", "rudder");
   @JvmField
   @NotNull
   public static final List<ResourceLocation> ids;
   public static final double WING_FRACTION = 0.4;
   @NotNull
   private static final Map<String, Double> fractions;
   @NotNull
   private static final WeakHashMap<DefaultVehicleData, Double> discoveryRadii;

   private AircraftSurfaceModules() {
   }

   @JvmStatic
   @NotNull
   public static final List<ResourceLocation> ids() {
      return ids;
   }

   private final List<AircraftSurfaceModuleInfo> presentModules(VehicleEntity vehicle) {
      int detached = AircraftWreckBreakup.mask(vehicle);
      List modules = vehicle.computed().getAircraftSurfaceModules();
      if (detached == 0) {
         return modules;
      } else {
         Iterable $this$filterNot$iv = modules;
         int $i$f$filterNot = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterNotTo = 0;

         for (Object element$iv$iv : $this$filterNot$iv) {
            AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv$iv;
            int $i$a$_filterNot_AircraftSurfaceModules$presentModules$1 = 0;
            if ((!Intrinsics.areEqual(it.getId(), WING_LEFT.toString()) || (detached & 1) == 0)
               && (!Intrinsics.areEqual(it.getId(), WING_RIGHT.toString()) || (detached & 2) == 0)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         return (List<AircraftSurfaceModuleInfo>)destination$iv$iv;
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleModuleState state(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      return vehicle.getVehicleModuleState(id);
   }

   @JvmStatic
   public static final boolean damaged(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleState var10000 = state(vehicle, id);
      return var10000 != null ? var10000.getDestroyed() : false;
   }

   @JvmStatic
   public static final boolean aileronDead(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleState var10000 = state(vehicle, id);
      if (var10000 == null) {
         return false;
      } else {
         VehicleModuleState state = var10000;
         return state.getDestroyed() || state.getMaxHealth() > 0.0F && state.getHealth() <= state.getMaxHealth() * 0.25;
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 smokePosition(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      Iterable $this$firstOrNull$iv = vehicle.computed().getAircraftSurfaceModules();
      int $i$f$firstOrNull = 0;
      Iterator point = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (point.hasNext()) {
            Object element$iv = point.next();
            AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
            int $i$a$_firstOrNull_AircraftSurfaceModules$smokePosition$entry$1 = 0;
            if (!Intrinsics.areEqual(it.getId(), id.toString())) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = (AircraftSurfaceModuleInfo)var10000;
      if ((AircraftSurfaceModuleInfo)var10000 == null) {
         return null;
      } else {
         AircraftSurfaceModuleInfo entry = (AircraftSurfaceModuleInfo)var10000;
         Iterable $this$maxByOrNull$iv = entry.getHitboxes();
         int $i$f$maxByOrNull = 0;
         Iterator iterator$iv = $this$maxByOrNull$iv.iterator();
         if (!iterator$iv.hasNext()) {
            var10000 = null;
         } else {
            Object maxElem$iv = iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               var10000 = maxElem$iv;
            } else {
               AircraftSurfaceBox it = (AircraftSurfaceBox)maxElem$iv;
               int $i$a$_maxByOrNull_AircraftSurfaceModules$smokePosition$box$1 = 0;
               double maxValue$iv = (it.getMax().x - it.getMin().x) * (it.getMax().y - it.getMin().y) * (it.getMax().z - it.getMin().z);

               do {
                  Object e$iv = iterator$iv.next();
                  AircraftSurfaceBox itx = (AircraftSurfaceBox)e$iv;
                  int $i$a$_maxByOrNull_AircraftSurfaceModules$smokePosition$box$1x = 0;
                  double v$iv = (itx.getMax().x - itx.getMin().x) * (itx.getMax().y - itx.getMin().y) * (itx.getMax().z - itx.getMin().z);
                  if (Double.compare(maxValue$iv, v$iv) < 0) {
                     maxElem$iv = e$iv;
                     maxValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               var10000 = maxElem$iv;
            }
         }

         var10000 = (AircraftSurfaceBox)var10000;
         if ((AircraftSurfaceBox)var10000 == null) {
            return null;
         } else {
            AircraftSurfaceBox box = (AircraftSurfaceBox)var10000;
            Vec3 center = box.getMin().add(box.getMax()).scale(0.5);
            Matrix4d matrix = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partialTick))
               .mul((Matrix4dc)INSTANCE.boneMatrices$superbwarfare(vehicle, partialTick).invoke(box.getBone()));
            Vector3d pointx = matrix.transformPosition(new Vector3d(center.x, center.y, center.z));
            return new Vec3(pointx.x, pointx.y, pointx.z);
         }
      }
   }

   @Nullable
   public final Vec3 smokeEmissionPosition(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      if (!Intrinsics.areEqual(id, WING_LEFT) && !Intrinsics.areEqual(id, WING_RIGHT)) {
         return null;
      } else {
         Iterable $this$firstOrNull$iv = vehicle.computed().getAircraftSurfaceModules();
         int $i$f$firstOrNull = 0;
         Iterator $i$f$maxByOrNull = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if ($i$f$maxByOrNull.hasNext()) {
               Object element$iv = $i$f$maxByOrNull.next();
               AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
               int $i$a$_firstOrNull_AircraftSurfaceModules$smokeEmissionPosition$entry$1 = 0;
               if (!Intrinsics.areEqual(it.getId(), id.toString())) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = (AircraftSurfaceModuleInfo)var10000;
         if ((AircraftSurfaceModuleInfo)var10000 == null) {
            return null;
         } else {
            AircraftSurfaceModuleInfo entry = (AircraftSurfaceModuleInfo)var10000;
            Iterable $this$maxByOrNull$iv = entry.getHitboxes();
            int $i$f$maxByOrNullx = 0;
            Iterator iterator$iv = $this$maxByOrNull$iv.iterator();
            if (!iterator$iv.hasNext()) {
               var10000 = null;
            } else {
               Object maxElem$iv = iterator$iv.next();
               if (!iterator$iv.hasNext()) {
                  var10000 = maxElem$iv;
               } else {
                  AircraftSurfaceBox it = (AircraftSurfaceBox)maxElem$iv;
                  int $i$a$_maxByOrNull_AircraftSurfaceModules$smokeEmissionPosition$box$1 = 0;
                  double maxValue$iv = Math.abs((it.getMin().x + it.getMax().x) * 0.5);

                  do {
                     Object e$iv = iterator$iv.next();
                     AircraftSurfaceBox itx = (AircraftSurfaceBox)e$iv;
                     int $i$a$_maxByOrNull_AircraftSurfaceModules$smokeEmissionPosition$box$1x = 0;
                     double v$iv = Math.abs((itx.getMin().x + itx.getMax().x) * 0.5);
                     if (Double.compare(maxValue$iv, v$iv) < 0) {
                        maxElem$iv = e$iv;
                        maxValue$iv = v$iv;
                     }
                  } while (iterator$iv.hasNext());

                  var10000 = maxElem$iv;
               }
            }

            var10000 = (AircraftSurfaceBox)var10000;
            if ((AircraftSurfaceBox)var10000 == null) {
               return null;
            } else {
               AircraftSurfaceBox box = (AircraftSurfaceBox)var10000;
               Vector3d local = new Vector3d((box.getMin().x + box.getMax().x) * 0.5, box.getMax().y + 0.15, (box.getMin().z + box.getMax().z) * 0.5);
               Vector3d point = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partialTick))
                  .mul((Matrix4dc)this.boneMatrices$superbwarfare(vehicle, partialTick).invoke(box.getBone()))
                  .transformPosition(local);
               return new Vec3(point.x, point.y, point.z);
            }
         }
      }
   }

   @Nullable
   public final Vec3 wreckFirePosition(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      if (!Intrinsics.areEqual(id, WING_LEFT) && !Intrinsics.areEqual(id, WING_RIGHT)) {
         return null;
      } else {
         Iterable $this$firstOrNull$iv = vehicle.computed().getAircraftSurfaceModules();
         int $i$f$firstOrNull = 0;
         Iterator $i$f$minByOrNull = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if ($i$f$minByOrNull.hasNext()) {
               Object element$iv = $i$f$minByOrNull.next();
               AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
               int $i$a$_firstOrNull_AircraftSurfaceModules$wreckFirePosition$entry$1 = 0;
               if (!Intrinsics.areEqual(it.getId(), id.toString())) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = (AircraftSurfaceModuleInfo)var10000;
         if ((AircraftSurfaceModuleInfo)var10000 == null) {
            return null;
         } else {
            AircraftSurfaceModuleInfo entry = (AircraftSurfaceModuleInfo)var10000;
            Iterable $this$minByOrNull$iv = entry.getHitboxes();
            int $i$f$minByOrNullx = 0;
            Iterator iterator$iv = $this$minByOrNull$iv.iterator();
            if (!iterator$iv.hasNext()) {
               var10000 = null;
            } else {
               Object minElem$iv = iterator$iv.next();
               if (!iterator$iv.hasNext()) {
                  var10000 = minElem$iv;
               } else {
                  AircraftSurfaceBox it = (AircraftSurfaceBox)minElem$iv;
                  int $i$a$_minByOrNull_AircraftSurfaceModules$wreckFirePosition$box$1 = 0;
                  double minValue$iv = Math.abs((it.getMin().x + it.getMax().x) * 0.5);

                  do {
                     Object e$iv = iterator$iv.next();
                     AircraftSurfaceBox itx = (AircraftSurfaceBox)e$iv;
                     int $i$a$_minByOrNull_AircraftSurfaceModules$wreckFirePosition$box$1x = 0;
                     double v$iv = Math.abs((itx.getMin().x + itx.getMax().x) * 0.5);
                     if (Double.compare(minValue$iv, v$iv) > 0) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                     }
                  } while (iterator$iv.hasNext());

                  var10000 = minElem$iv;
               }
            }

            var10000 = (AircraftSurfaceBox)var10000;
            if ((AircraftSurfaceBox)var10000 == null) {
               return null;
            } else {
               AircraftSurfaceBox box = (AircraftSurfaceBox)var10000;
               Vector3d local = new Vector3d((box.getMin().x + box.getMax().x) * 0.5, box.getMax().y + 0.15, (box.getMin().z + box.getMax().z) * 0.5);
               Vector3d point = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partialTick))
                  .mul((Matrix4dc)this.boneMatrices$superbwarfare(vehicle, partialTick).invoke(box.getBone()))
                  .transformPosition(local);
               return new Vec3(point.x, point.y, point.z);
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleModuleDefinition definition(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      if (!AircraftProjectileHitPolicy.appliesTo(vehicle.getVehicleType())) {
         return null;
      } else {
         VehicleModuleDefinition entry = AircraftDamageSections.definition(vehicle, id);
         if (entry != null) {
            int $i$a$_let_AircraftSurfaceModules$definition$1 = 0;
            return entry;
         } else {
            Iterable $this$firstOrNull$iv = vehicle.computed().getAircraftSurfaceModules();
            int $i$f$firstOrNull = 0;
            Iterator var5 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var5.hasNext()) {
                  Object element$iv = var5.next();
                  AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
                  int $i$a$_firstOrNull_AircraftSurfaceModules$definition$entry$1 = 0;
                  if (!Intrinsics.areEqual(it.getId(), id.toString())) {
                     continue;
                  }

                  var10000 = element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            var10000 = (AircraftSurfaceModuleInfo)var10000;
            if ((AircraftSurfaceModuleInfo)var10000 == null) {
               return null;
            } else {
               AircraftSurfaceModuleInfo entryx = (AircraftSurfaceModuleInfo)var10000;
               return new VehicleModuleDefinition(id, (float)(vehicle.getMaxHealth() * entryx.getMaxHealthFraction()), null, 4, null);
            }
         }
      }
   }

   @JvmStatic
   public static final void validate(@NotNull DefaultVehicleData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (data.getAircraftSurfaceModules().size() > 5) {
         String var29 = "Failed requirement.";
         throw new IllegalArgumentException(var29.toString());
      } else {
         Iterable $this$map$iv = data.getAircraftSurfaceModules();
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftSurfaceModuleInfo element$iv = (AircraftSurfaceModuleInfo)item$iv$iv;
            int $i$a$_map_AircraftSurfaceModules$validate$1 = 0;
            destination$iv$iv.add(element$iv.getId());
         }

         if (CollectionsKt.distinct((Iterable & List)destination$iv$iv).size() != data.getAircraftSurfaceModules().size()) {
            String var28 = "Failed requirement.";
            throw new IllegalArgumentException(var28.toString());
         } else if (data.getAircraftSurfaceTransforms().size() > 64) {
            String var27 = "Failed requirement.";
            throw new IllegalArgumentException(var27.toString());
         } else {
            for (Entry var25 : data.getAircraftSurfaceTransforms().entrySet()) {
               String bone;
               boolean var10000;
               label264: {
                  bone = (String)var25.getKey();
                  pose = (AircraftSurfaceTransform)var25.getValue();
                  if (pose.getNativeChannel() != null) {
                     String[] var36 = new String[]{"ELEVATOR_LEFT", "ELEVATOR_RIGHT", "RUDDER"};
                     if (!CollectionsKt.contains(SetsKt.setOf(var36), pose.getNativeChannel())) {
                        var10000 = false;
                        break label264;
                     }
                  }

                  var10000 = true;
               }

               if (!var10000) {
                  String var56 = "Failed requirement.";
                  throw new IllegalArgumentException(var56.toString());
               }

               CharSequence var37 = bone;
               if (!new Regex("[A-Za-z][A-Za-z0-9_]{0,63}").matches(var37) || Intrinsics.areEqual(bone, "hull")) {
                  String var55 = "Failed requirement.";
                  throw new IllegalArgumentException(var55.toString());
               }

               if (!INSTANCE.finite(pose.getPivot())
                  || !INSTANCE.finite(pose.getAxis())
                  || !(pose.getAxis().lengthSqr() > 0.99)
                  || !(pose.getAxis().lengthSqr() < 1.01)) {
                  String var54 = "Failed requirement.";
                  throw new IllegalArgumentException(var54.toString());
               }

               label297: {
                  if (INSTANCE.finite(pose.getControlWeights())) {
                     Double[] var38 = new Double[]{pose.getControlWeights().x, pose.getControlWeights().y, pose.getControlWeights().z};
                     var $this$all$iv = CollectionsKt.listOf(var38);
                     int $i$f$all = 0;
                     if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                        var10000 = true;
                     } else {
                        label441: {
                           for (Object element$iv : $this$all$iv) {
                              double it = ((Number)element$iv).doubleValue();
                              int $i$a$_all_AircraftSurfaceModules$validate$2 = 0;
                              if (!(Math.abs(it) <= 1.0)) {
                                 var10000 = false;
                                 break label441;
                              }
                           }

                           var10000 = true;
                        }
                     }

                     if (var10000) {
                        var10000 = true;
                        break label297;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  String var53 = "Failed requirement.";
                  throw new IllegalArgumentException(var53.toString());
               }

               label309: {
                  double var40 = pose.getMaxDeflectionDegrees();
                  if (!Double.isInfinite(var40) && !Double.isNaN(var40)) {
                     double var41 = pose.getMaxDeflectionDegrees();
                     if (0.0 <= var41 ? var41 <= 90.0 : false) {
                        var10000 = true;
                        break label309;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  String var52 = "Failed requirement.";
                  throw new IllegalArgumentException(var52.toString());
               }

               if (pose.getAngleSign() != 1.0 && pose.getAngleSign() != -1.0) {
                  String var51 = "Failed requirement.";
                  throw new IllegalArgumentException(var51.toString());
               }

               label437: {
                  label328:
                  if (!pose.getSpeedSchedule().isEmpty()) {
                     $i$f$mapTo = pose.getSpeedSchedule().size();
                     if (2 <= $i$f$mapTo ? $i$f$mapTo < 17 : false) {
                        var $this$all$ivx = pose.getSpeedSchedule();
                        int $i$f$allx = 0;
                        if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                           var10000 = true;
                        } else {
                           Iterator var60 = $this$all$ivx.iterator();

                           while (true) {
                              if (!var60.hasNext()) {
                                 var10000 = true;
                                 break;
                              }

                              label373: {
                                 Object element$ivx = var60.next();
                                 List it = (List)element$ivx;
                                 int $i$a$_all_AircraftSurfaceModules$validate$3 = 0;
                                 if (it.size() == 2) {
                                    var $this$all$ivxx = it;
                                    int $i$f$allxx = 0;
                                    if ($this$all$ivxx instanceof Collection && ((Collection)$this$all$ivxx).isEmpty()) {
                                       var10000 = true;
                                    } else {
                                       Iterator var13 = $this$all$ivxx.iterator();

                                       while (true) {
                                          if (!var13.hasNext()) {
                                             var10000 = true;
                                             break;
                                          }

                                          Object element$ivxx = var13.next();
                                          double p0 = ((Number)element$ivxx).doubleValue();
                                          int $i$a$_all_AircraftSurfaceModules$validate$3$1 = 0;
                                          if (Double.isInfinite(p0) || Double.isNaN(p0)) {
                                             var10000 = false;
                                             break;
                                          }
                                       }
                                    }

                                    if (var10000 && ((Number)it.get(0)).doubleValue() >= 0.0) {
                                       double var20 = ((Number)it.get(1)).doubleValue();
                                       if (0.0 <= var20 ? var20 <= 1.0 : false) {
                                          var10000 = true;
                                          break label373;
                                       }
                                    }
                                 }

                                 var10000 = false;
                              }

                              if (!var10000) {
                                 var10000 = false;
                                 break;
                              }
                           }
                        }

                        if (var10000) {
                           var $this$all$ivxxx = CollectionsKt.zipWithNext(pose.getSpeedSchedule());
                           $i$f$allx = 0;
                           if ($this$all$ivxxx instanceof Collection && ((Collection)$this$all$ivxxx).isEmpty()) {
                              var10000 = true;
                           } else {
                              label449: {
                                 for (Object element$ivx : $this$all$ivxxx) {
                                    Pair var70 = (Pair)element$ivx;
                                    int $i$a$_all_AircraftSurfaceModules$validate$4 = 0;
                                    List a = (List)var70.component1();
                                    List b = (List)var70.component2();
                                    if (!(((Number)b.get(0)).doubleValue() > ((Number)a.get(0)).doubleValue())) {
                                       var10000 = false;
                                       break label449;
                                    }
                                 }

                                 var10000 = true;
                              }
                           }

                           if (var10000) {
                              break label328;
                           }
                        }
                     }

                     var10000 = false;
                     break label437;
                  }

                  var10000 = true;
               }

               if (!var10000) {
                  String var50 = "Failed requirement.";
                  throw new IllegalArgumentException(var50.toString());
               }

               String parent = pose.getParent();
               String[] var62 = new String[]{bone};
               Set seen = SetsKt.mutableSetOf(var62);

               while (!Intrinsics.areEqual(parent, "hull")) {
                  if (!seen.add(parent) || seen.size() > 8) {
                     String var67 = "Failed requirement.";
                     throw new IllegalArgumentException(var67.toString());
                  }

                  Object var83 = data.getAircraftSurfaceTransforms().get(parent);
                  if (var83 == null) {
                     String var66 = "Required value was null.";
                     throw new IllegalArgumentException(var66.toString());
                  }

                  parent = ((AircraftSurfaceTransform)var83).getParent();
               }
            }

            for (AircraftSurfaceModuleInfo entry : data.getAircraftSurfaceModules()) {
               if (!fractions.containsKey(entry.getId()) || !(entry.getMaxHealthFraction() > 0.0) || !(entry.getMaxHealthFraction() <= 1.0)) {
                  String var35 = "Failed requirement.";
                  throw new IllegalArgumentException(var35.toString());
               }

               int var30 = entry.getHitboxes().size();
               if (1 <= var30 ? var30 >= 257 : true) {
                  String var34 = "Failed requirement.";
                  throw new IllegalArgumentException(var34.toString());
               }

               for (AircraftSurfaceBox box : entry.getHitboxes()) {
                  if (!Intrinsics.areEqual(box.getBone(), "hull") && !data.getAircraftSurfaceTransforms().containsKey(box.getBone())) {
                     String var58 = "Failed requirement.";
                     throw new IllegalArgumentException(var58.toString());
                  }

                  if (!INSTANCE.finite(box.getMin())
                     || !INSTANCE.finite(box.getMax())
                     || !(box.getMin().x < box.getMax().x)
                     || !(box.getMin().y < box.getMax().y)
                     || !(box.getMin().z < box.getMax().z)) {
                     String var57 = "Failed requirement.";
                     throw new IllegalArgumentException(var57.toString());
                  }
               }
            }
         }
      }
   }

   private final boolean finite(Vec3 p) {
      double var2 = p.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = p.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = p.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   @JvmStatic
   public static final void repairOnGround(@NotNull VehicleEntity vehicle, float amount) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && vehicle.onGround() && !vehicle.isWreck() && !Float.isInfinite(amount) && !Float.isNaN(amount) && !(amount <= 0.0F)) {
         AircraftDamageLayout layout = AircraftDamageSections.layout(vehicle);
         INSTANCE.repairPass$superbwarfare(
            AircraftTailMount.repairOrder(layout, CollectionsKt.plus(ids, AircraftDamageSections.moduleIds(vehicle))),
            amount,
            _a0 -> AircraftSurfaceModules.repairOnGround$lambda$14(vehicle, _a0),
            _a0 -> AircraftSurfaceModules.repairOnGround$lambda$16(layout, vehicle, _a0),
            (_a0, _a1) -> AircraftSurfaceModules.repairOnGround$lambda$17(vehicle, _a0, _a1)
         );
      }
   }

   public final void repairPass$superbwarfare(
      @NotNull List<? extends ResourceLocation> order,
      double amount,
      @NotNull Function1<? super ResourceLocation, VehicleModuleState> state,
      @NotNull Function1<? super ResourceLocation, Boolean> held,
      @NotNull Function2<? super ResourceLocation, ? super Double, Unit> setHealth
   ) {
      Intrinsics.checkNotNullParameter(order, "order");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(held, "held");
      Intrinsics.checkNotNullParameter(setHealth, "setHealth");

      for (ResourceLocation id : order) {
         VehicleModuleState var10000 = (VehicleModuleState)state.invoke(id);
         if (var10000 != null) {
            VehicleModuleState current = var10000;
            if (!(Boolean)held.invoke(id)) {
               setHealth.invoke(id, Math.min((double)current.getMaxHealth(), current.getHealth() + amount));
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final AABB discoveryBounds(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      DefaultVehicleData data = vehicle.computed();
      double mesh = vehicle.detailedProjectileRadius();
      if (data.getAircraftSurfaceModules().isEmpty() && mesh <= 0.0) {
         return null;
      } else {
         WeakHashMap var6 = discoveryRadii;
         Double var39;
         synchronized (var6) {
            int $i$a$_synchronized_AircraftSurfaceModules$discoveryBounds$radius$1 = 0;
            Map $this$getOrPut$iv = discoveryRadii;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(data);
            Object var56;
            if (value$iv != null) {
               var56 = (Double)value$iv;
            } else {
               int $i$a$_getOrPut_AircraftSurfaceModules$discoveryBounds$radius$1$1 = 0;
               Iterable $this$flatMap$iv = data.getAircraftSurfaceModules();
               int $i$f$flatMap = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$flatMapTo = 0;

               for (Object element$iv$iv : $this$flatMap$iv) {
                  AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv$iv;
                  int $i$a$_flatMap_AircraftSurfaceModules$discoveryBounds$radius$1$1$surfaces$1 = 0;
                  Iterable list$iv$iv = it.getHitboxes();
                  CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
               }

               Iterator var40 = ((List)destination$iv$iv).iterator();
               if (!var40.hasNext()) {
                  var56 = null;
               } else {
                  AircraftSurfaceBox box = (AircraftSurfaceBox)var40.next();
                  int $i$a$_maxOfOrNull_AircraftSurfaceModules$discoveryBounds$radius$1$1$surfaces$2 = 0;
                  double r = Math.sqrt(
                     Math.max(box.getMin().x * box.getMin().x, box.getMax().x * box.getMax().x)
                        + Math.max(box.getMin().y * box.getMin().y, box.getMax().y * box.getMax().y)
                        + Math.max(box.getMin().z * box.getMin().z, box.getMax().z * box.getMax().z)
                  );
                  String bone = box.getBone();

                  while (!Intrinsics.areEqual(bone, "hull")) {
                     var56 = data.getAircraftSurfaceTransforms().get(bone);
                     if (var56 == null) {
                        String var48 = "Required value was null.";
                        throw new IllegalArgumentException(var48.toString());
                     }

                     AircraftSurfaceTransform pose = (AircraftSurfaceTransform)var56;
                     r += 2 * pose.getPivot().length();
                     bone = pose.getParent();
                  }

                  double var23 = r;

                  while (var40.hasNext()) {
                     AircraftSurfaceBox boxx = (AircraftSurfaceBox)var40.next();
                     int $i$a$_maxOfOrNull_AircraftSurfaceModules$discoveryBounds$radius$1$1$surfaces$2x = 0;
                     double rx = Math.sqrt(
                        Math.max(boxx.getMin().x * boxx.getMin().x, boxx.getMax().x * boxx.getMax().x)
                           + Math.max(boxx.getMin().y * boxx.getMin().y, boxx.getMax().y * boxx.getMax().y)
                           + Math.max(boxx.getMin().z * boxx.getMin().z, boxx.getMax().z * boxx.getMax().z)
                     );
                     String bonex = boxx.getBone();

                     while (!Intrinsics.areEqual(bonex, "hull")) {
                        var56 = data.getAircraftSurfaceTransforms().get(bonex);
                        if (var56 == null) {
                           String var29 = "Required value was null.";
                           throw new IllegalArgumentException(var29.toString());
                        }

                        AircraftSurfaceTransform pose = (AircraftSurfaceTransform)var56;
                        rx += 2 * pose.getPivot().length();
                        bonex = pose.getParent();
                     }

                     var23 = Math.max(var23, rx);
                  }

                  var56 = var23;
               }

               double surfaces = var56 != null ? var56 : 0.0;
               Iterator var41 = data.getObb().iterator();
               if (!var41.hasNext()) {
                  var56 = null;
               } else {
                  OBBInfo it = (OBBInfo)var41.next();
                  int $i$a$_maxOfOrNull_AircraftSurfaceModules$discoveryBounds$radius$1$1$1 = 0;
                  double var52 = it.getPosition().length() + it.getSize().length();

                  while (var41.hasNext()) {
                     OBBInfo itx = (OBBInfo)var41.next();
                     int $i$a$_maxOfOrNull_AircraftSurfaceModules$discoveryBounds$radius$1$1$1x = 0;
                     double var33 = itx.getPosition().length() + itx.getSize().length();
                     var52 = Math.max(var52, var33);
                  }

                  var56 = var52;
               }

               double var35 = var56 != null ? var56 : 0.0;
               Object answer$iv = Math.max(surfaces, Math.max(mesh, var35));
               $this$getOrPut$iv.put(data, answer$iv);
               var56 = (Double)answer$iv;
            }

            var39 = var56;
         }

         Vector3d center = vehicle.getVehicleTransform(1.0F).transformPosition(new Vector3d());
         return new AABB(center.x - var39, center.y - var39, center.z - var39, center.x + var39, center.y + var39, center.z + var39);
      }
   }

   @JvmStatic
   @Nullable
   public static final ProjectileCollisionTarget.Hit clipProjectile(@NotNull VehicleEntity vehicle, @NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      ProjectileCollisionTarget.Hit hull = ProjectileHitSelection.nearestObb(vehicle.getOBBs(), start, end, 0.0);
      return INSTANCE.clipGeometry$superbwarfare(
         INSTANCE.presentModules(vehicle),
         new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(1.0F)),
         INSTANCE.boneMatrices$superbwarfare(vehicle, 1.0F),
         hull,
         start,
         end
      );
   }

   @Nullable
   public final ProjectileCollisionTarget.Hit clipGeometry$superbwarfare(
      @NotNull List<AircraftSurfaceModuleInfo> modules,
      @NotNull Matrix4d frame,
      @NotNull Function1<? super String, ? extends Matrix4d> poses,
      @Nullable ProjectileCollisionTarget.Hit hull,
      @NotNull Vec3 start,
      @NotNull Vec3 end
   ) {
      Intrinsics.checkNotNullParameter(modules, "modules");
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(poses, "poses");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Matrix4d inverse = new Matrix4d((Matrix4dc)frame).invert();
      AircraftSurfaceModules.SurfaceContact var10000 = this.nearestContact$superbwarfare(
         modules, clipGeometry$local(inverse, start), clipGeometry$local(inverse, end), _a0 -> AircraftSurfaceModules.clipGeometry$lambda$23(poses, _a0)
      );
      if (var10000 == null) {
         return hull;
      } else {
         AircraftSurfaceModules.SurfaceContact contact = var10000;
         Vec3 world = start.lerp(end, contact.getFraction());
         return hull != null && start.distanceToSqr(hull.point()) <= start.distanceToSqr(world)
            ? hull
            : new ProjectileCollisionTarget.Hit(world, OBB.Part.BODY);
      }
   }

   @Nullable
   public final ResourceLocation nearest(
      @NotNull List<AircraftSurfaceModuleInfo> modules,
      @NotNull Vec3 start,
      @NotNull Vec3 end,
      @NotNull Function1<? super String, ? extends Matrix4d> inversePose
   ) {
      Intrinsics.checkNotNullParameter(modules, "modules");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(inversePose, "inversePose");
      AircraftSurfaceModules.SurfaceContact var10000 = this.nearestContact$superbwarfare(modules, start, end, inversePose);
      return var10000 != null ? var10000.getId() : null;
   }

   // $VF: synthetic method
   public static ResourceLocation nearest$default(AircraftSurfaceModules var0, List var1, Vec3 var2, Vec3 var3, Function1 var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = AircraftSurfaceModules::nearest$lambda$24;
      }

      return var0.nearest(var1, var2, var3, var4);
   }

   @Nullable
   public final AircraftSurfaceModules.SurfaceContact nearestContact$superbwarfare(
      @NotNull List<AircraftSurfaceModuleInfo> modules,
      @NotNull Vec3 start,
      @NotNull Vec3 end,
      @NotNull Function1<? super String, ? extends Matrix4d> inversePose
   ) {
      Intrinsics.checkNotNullParameter(modules, "modules");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(inversePose, "inversePose");
      if (this.finite(start) && this.finite(end)) {
         ResourceLocation nearest = null;
         double distance = 0.0;
         distance = Double.POSITIVE_INFINITY;
         HashMap segments = new HashMap();

         for (AircraftSurfaceModuleInfo entry : modules) {
            for (AircraftSurfaceBox box : entry.getHitboxes()) {
               Map from = segments;
               Object key$iv = box.getBone();
               int $i$f$getOrPut = 0;
               Object value$iv = from.get(key$iv);
               Object var10000;
               if (value$iv == null) {
                  int $i$a$_getOrPut_AircraftSurfaceModules$nearestContact$2 = 0;
                  Matrix4d inverse = (Matrix4d)inversePose.invoke(box.getBone());
                  Object answer$iv = TuplesKt.to(nearestContact$lambda$27$local$26(inverse, start), nearestContact$lambda$27$local$26(inverse, end));
                  from.put(key$iv, answer$iv);
                  var10000 = answer$iv;
               } else {
                  var10000 = value$iv;
               }

               Pair var11 = (Pair)var10000;
               Vec3 fromx = (Vec3)var11.component1();
               key$iv = (Vec3)var11.component2();
               AABB bounds = new AABB(box.getMin(), box.getMax());
               if (bounds.contains(fromx)) {
                  var10000 = fromx;
               } else {
                  var10000 = (Vec3)bounds.clip(fromx, (Vec3)key$iv).orElse(null);
                  if (var10000 == null) {
                     continue;
                  }
               }

               value$iv = var10000;
               double d = fromx.distanceToSqr((Vec3)value$iv);
               if (d < distance) {
                  distance = d;
                  nearest = new ResourceLocation(entry.getId());
               }
            }
         }

         AircraftSurfaceModules.SurfaceContact var29;
         if (nearest != null) {
            int $i$a$_let_AircraftSurfaceModules$nearestContact$3 = 0;
            var29 = new AircraftSurfaceModules.SurfaceContact(
               nearest, start.distanceToSqr(end) > 1.0E-16 ? Math.sqrt(distance / start.distanceToSqr(end)) : 0.0
            );
         } else {
            var29 = null;
         }

         return var29;
      } else {
         return null;
      }
   }

   // $VF: synthetic method
   public static AircraftSurfaceModules.SurfaceContact nearestContact$superbwarfare$default(
      AircraftSurfaceModules var0, List var1, Vec3 var2, Vec3 var3, Function1 var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = AircraftSurfaceModules::nearestContact$lambda$25;
      }

      return var0.nearestContact$superbwarfare(var1, var2, var3, var4);
   }

   @NotNull
   public final Matrix4d pose$superbwarfare(@NotNull AircraftSurfaceTransform p, @NotNull Vec3 controls, double speed) {
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(controls, "controls");
      double input = p.getSpeedSchedule().isEmpty()
         ? RangesKt.coerceIn(p.getControlWeights().dot(controls), -1.0, 1.0)
         : this.sample(p.getSpeedSchedule(), speed) * p.getAngleSign();
      double angle = Math.toRadians(input * p.getMaxDeflectionDegrees());
      Matrix4d var10000 = new Matrix4d()
         .translate(p.getPivot().x, p.getPivot().y, p.getPivot().z)
         .rotate(angle, p.getAxis().x, p.getAxis().y, p.getAxis().z)
         .translate(-p.getPivot().x, -p.getPivot().y, -p.getPivot().z);
      Intrinsics.checkNotNullExpressionValue(var10000, "translate(...)");
      return var10000;
   }

   private final double sample(List<? extends List<Double>> points, double speed) {
      if (speed <= ((Number)((List)CollectionsKt.first(points)).get(0)).doubleValue()) {
         return ((Number)((List)CollectionsKt.first(points)).get(1)).doubleValue();
      } else {
         for (Pair var5 : CollectionsKt.zipWithNext(points)) {
            List a = (List)var5.component1();
            List b = (List)var5.component2();
            if (speed <= ((Number)b.get(0)).doubleValue()) {
               return ((Number)a.get(1)).doubleValue()
                  + (((Number)b.get(1)).doubleValue() - ((Number)a.get(1)).doubleValue())
                     * (speed - ((Number)a.get(0)).doubleValue())
                     / (((Number)b.get(0)).doubleValue() - ((Number)a.get(0)).doubleValue());
            }
         }

         return ((Number)((List)CollectionsKt.last(points)).get(1)).doubleValue();
      }
   }

   @NotNull
   public final Function1<String, Matrix4d> boneMatrices$superbwarfare(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      DefaultVehicleData data = vehicle.computed();
      VehicleFlightInstrumentSnapshot flight = vehicle.getVehicleFlightPresentationSnapshot(partialTick);
      FixedWingControlSurfaceSnapshot c = flight.getControlSurfaces();
      Vec3 controls = new Vec3(c != null ? c.getElevator() : 0.0, c != null ? c.getAileron() : 0.0, c != null ? c.getRudder() : 0.0);
      Pair[] var8 = new Pair[]{TuplesKt.to("hull", new Matrix4d())};
      HashMap matrices = MapsKt.hashMapOf(var8);
      return (Function1<String, Matrix4d>)(new Function1<String, Matrix4d>(matrices, data, partialTick, vehicle, controls, flight) {
         // $VF: synthetic field
         final HashMap<String, Matrix4d> $matrices;
         // $VF: synthetic field
         final DefaultVehicleData $data;
         // $VF: synthetic field
         final float $partialTick;
         // $VF: synthetic field
         final VehicleEntity $vehicle;
         // $VF: synthetic field
         final Vec3 $controls;
         // $VF: synthetic field
         final VehicleFlightInstrumentSnapshot $flight;

         {
            this.$matrices = $matrices;
            this.$data = $data;
            this.$partialTick = $partialTick;
            this.$vehicle = $vehicle;
            this.$controls = $controls;
            this.$flight = $flight;
         }

         public final Matrix4d invoke(String p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            return AircraftSurfaceModules.boneMatrices$matrix(this.$matrices, this.$data, this.$partialTick, this.$vehicle, this.$controls, this.$flight, p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            return this.invoke((String)p1);
         }
      });
   }

   @JvmStatic
   public static final void applyAcceptedHit(@NotNull VehicleEntity vehicle, @NotNull Vec3 start, @NotNull Vec3 hit, @NotNull Vec3 incoming, float damage) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      if (!vehicle.level().isClientSide && !Float.isInfinite(damage) && !Float.isNaN(damage) && !(damage <= 0.0F) && INSTANCE.finite(incoming)) {
         ResourceLocation id = INSTANCE.contactModule(vehicle, start, hit, incoming);
         Float var17;
         if (id != null) {
            int $i$a$_let_AircraftSurfaceModules$applyAcceptedHit$before$1 = 0;
            VehicleModuleState var10000 = state(vehicle, id);
            var17 = var10000 != null ? var10000.getHealth() : null;
         } else {
            var17 = null;
         }

         Float before = var17;
         if (id != null) {
            damageWing(vehicle, id, damage, "hit");
         }

         Level var18 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var18, "level(...)");
         if (EliteDiagnostics.isEnabled(var18)) {
            Entity var19 = vehicle;
            String var10001 = "aircraft_surface";
            String var10002 = "CONTACT";
            Object[] var7 = new Object[]{"surface", id, "start", start, "hit", hit, "damage", damage, "health_before", before, "health_after", null};
            Object[] var10003 = var7;
            byte var10004 = 11;
            Float var10005;
            if (id != null) {
               byte var15 = 11;
               String var13 = "CONTACT";
               String var12 = "aircraft_surface";
               Entity var11 = var19;
               int $i$a$_let_AircraftSurfaceModules$applyAcceptedHit$1 = 0;
               VehicleModuleState var20 = state(vehicle, id);
               Float var16 = var20 != null ? var20.getHealth() : null;
               var19 = var11;
               var10001 = var12;
               var10002 = var13;
               var10003 = var7;
               var10004 = var15;
               var10005 = var16;
            } else {
               var10005 = null;
            }

            var10003[var10004] = var10005;
            EliteDiagnostics.record(var19, var10001, var10002, var7);
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final List<ResourceLocation> contactSections(@NotNull VehicleEntity vehicle, @NotNull Vec3 hit, @NotNull Vec3 incoming) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      if (vehicle.usesAircraftHitMesh() && INSTANCE.finite(hit) && !(incoming.lengthSqr() < 1.0E-12)) {
         Vec3 reach = incoming.normalize().scale(0.25);
         Vec3 var10001 = hit.subtract(reach);
         Intrinsics.checkNotNullExpressionValue(var10001, "subtract(...)");
         Vec3 var10002 = hit.add(reach);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         return vehicle.aircraftHitModules(var10001, var10002);
      } else {
         return CollectionsKt.emptyList();
      }
   }

   @JvmStatic
   public static final void damageWing(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id, double damage, @NotNull String cause) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(cause, "cause");
      if (!vehicle.level().isClientSide && !Double.isInfinite(damage) && !Double.isNaN(damage) && !(damage <= 0.0)) {
         if (Intrinsics.areEqual(id, WING_LEFT) || Intrinsics.areEqual(id, WING_RIGHT)) {
            int side = Intrinsics.areEqual(id, WING_LEFT) ? 1 : 2;
            if ((AircraftWreckBreakup.mask(vehicle) & side) == 0) {
               VehicleModuleState var10000 = state(vehicle, id);
               if (var10000 != null) {
                  float before = var10000.getHealth();
                  vehicle.damageVehicleModule(id, damage);
                  var10000 = state(vehicle, id);
                  if (var10000 != null) {
                     VehicleModuleState after = var10000;
                     boolean aileron = !INSTANCE.aileronDeadAt(before, after.getMaxHealth()) && aileronDead(vehicle, id);
                     boolean off = after.getDestroyed() || after.getHealth() <= 0.0F;
                     if (off && !vehicle.isWreck()) {
                        AircraftWreckBreakup.detach$default(AircraftWreckBreakup.INSTANCE, vehicle, side, null, 4, null);
                     }

                     Locale var10002 = Locale.ROOT;
                     Object[] var10 = new Object[]{
                        id.getPath(), cause, damage, before, after.getHealth(), after.getMaxHealth(), aileron ? " AILERON_DEAD" : "", off ? " WING_OFF" : ""
                     };
                     String var12 = String.format(var10002, "wing=%s via=%s damage=%.1f wing_hp=%.1f->%.1f/%.0f%s%s", var10);
                     Intrinsics.checkNotNullExpressionValue(var12, "format(...)");
                     AircraftDamageLog.event(vehicle, "WING", var12, !aileron && !off && damage < 10.0);
                  }
               }
            }
         }
      }
   }

   private final boolean aileronDeadAt(float health, float max) {
      return max > 0.0F && health <= max * 0.25;
   }

   @JvmStatic
   public static final void applyBlast(@NotNull VehicleEntity vehicle, @NotNull Vec3 center, double hullDamage, double share) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      if (!vehicle.level().isClientSide && hullDamage > 0.0 && !vehicle.isWreck()) {
         DefaultVehicleData data = vehicle.computed();
         if (data.getAircraftDamageLayout() == null) {
            Matrix4d inverse = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(1.0F)).invert();
            Vector3d local = inverse.transformPosition(new Vector3d(center.x, center.y, center.z));
            ResourceLocation best = null;
            double bestDistance = Double.POSITIVE_INFINITY;

            for (AircraftSurfaceModuleInfo entry : INSTANCE.presentModules(vehicle)) {
               ResourceLocation id = new ResourceLocation(entry.getId());
               if (Intrinsics.areEqual(id, WING_LEFT) || Intrinsics.areEqual(id, WING_RIGHT)) {
                  for (AircraftSurfaceBox box : entry.getHitboxes()) {
                     double dx = Math.max(box.getMin().x - local.x, Math.max(0.0, local.x - box.getMax().x));
                     double dy = Math.max(box.getMin().y - local.y, Math.max(0.0, local.y - box.getMax().y));
                     double dz = Math.max(box.getMin().z - local.z, Math.max(0.0, local.z - box.getMax().z));
                     double d = dx * dx + dy * dy + dz * dz;
                     if (d < bestDistance) {
                        bestDistance = d;
                        best = id;
                     }
                  }
               }
            }

            if (best != null && !data.getAircraftSurfaceModules().isEmpty()) {
               damageWing(vehicle, best, hullDamage * share, "blast");
            }
         }
      }
   }

   // $VF: synthetic method
   public static void applyBlast$default(VehicleEntity var0, Vec3 var1, double var2, double var4, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var4 = 0.6;
      }

      applyBlast(var0, var1, var2, var4);
   }

   @JvmStatic
   @NotNull
   public static final List<OBB> debugHitboxes(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      List modules = INSTANCE.presentModules(vehicle);
      if (modules.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         Matrix4d frame = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partialTick));
         Function1 poses = INSTANCE.boneMatrices$superbwarfare(vehicle, partialTick);
         Iterable $this$flatMap$iv = modules;
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$iv) {
            AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv$iv;
            int $i$a$_flatMap_AircraftSurfaceModules$debugHitboxes$1 = 0;
            Iterable list$iv$iv = it.getHitboxes();
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         $this$flatMap$iv = (Iterable & List)destination$iv$iv;
         $i$f$flatMap = 0;
         destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$flatMap$iv, 10));
         $i$f$flatMapTo = 0;

         for (Object item$iv$iv : $this$flatMap$iv) {
            AircraftSurfaceBox var25 = (AircraftSurfaceBox)item$iv$iv;
            int $i$a$_map_AircraftSurfaceModules$debugHitboxes$2 = 0;
            Matrix4d transform = new Matrix4d((Matrix4dc)frame).mul((Matrix4dc)poses.invoke(var25.getBone()));
            Vec3 center = var25.getMin().add(var25.getMax()).scale(0.5);
            Vec3 half = var25.getMax().subtract(var25.getMin()).scale(0.5);
            Vector3d var10002 = transform.transformPosition(new Vector3d(center.x, center.y, center.z));
            Intrinsics.checkNotNullExpressionValue(var10002, "transformPosition(...)");
            Vector3d var10003 = new Vector3d(half.x, half.y, half.z);
            Quaterniond var10004 = transform.getNormalizedRotation(new Quaterniond());
            Intrinsics.checkNotNullExpressionValue(var10004, "getNormalizedRotation(...)");
            destination$iv$iv.add(new OBB(var10002, var10003, var10004, OBB.Part.BODY));
         }

         return (List<OBB>)destination$iv$iv;
      }
   }

   @Nullable
   public final ResourceLocation contactModule(@NotNull VehicleEntity vehicle, @NotNull Vec3 start, @NotNull Vec3 hit, @NotNull Vec3 incoming) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      if (this.finite(start) && this.finite(hit) && this.finite(incoming)) {
         DefaultVehicleData data = vehicle.computed();
         if (data.getAircraftSurfaceModules().isEmpty()) {
            return null;
         } else {
            Matrix4d worldInverse = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(1.0F)).invert();
            Vec3 from = contactModule$local$34(worldInverse, start);
            Vec3 var10001 = hit.add(incoming.normalize().scale(0.05));
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            Vec3 to = contactModule$local$34(worldInverse, var10001);
            Function1 matrix = this.boneMatrices$superbwarfare(vehicle, 1.0F);
            HashMap inverse = new HashMap();
            return this.nearest(this.presentModules(vehicle), from, to, _a0 -> AircraftSurfaceModules.contactModule$lambda$36(inverse, matrix, _a0));
         }
      } else {
         return null;
      }
   }

   private static final VehicleModuleState repairOnGround$lambda$14(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return state($vehicle, it);
   }

   private static final boolean repairOnGround$lambda$16$lambda$15(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftDamageSections.gone($vehicle, it);
   }

   private static final boolean repairOnGround$lambda$16(AircraftDamageLayout $layout, VehicleEntity $vehicle, ResourceLocation id) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      return $layout != null && AircraftTailMount.heldBy($layout, id, _a0 -> AircraftSurfaceModules.repairOnGround$lambda$16$lambda$15(vehicle, _a0)) != null;
   }

   private static final Unit repairOnGround$lambda$17(VehicleEntity $vehicle, ResourceLocation id, double health) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      $vehicle.setVehicleModuleHealth(id, health);
      return Unit.INSTANCE;
   }

   private static final Vec3 clipGeometry$local(Matrix4d inverse, Vec3 p) {
      Vector3d v = inverse.transformPosition(new Vector3d(p.x, p.y, p.z));
      return new Vec3(v.x, v.y, v.z);
   }

   private static final Matrix4d clipGeometry$lambda$23(Function1 $poses, String it) {
      Intrinsics.checkNotNullParameter($poses, "$poses");
      Intrinsics.checkNotNullParameter(it, "it");
      Matrix4d var10000 = new Matrix4d((Matrix4dc)$poses.invoke(it)).invert();
      Intrinsics.checkNotNullExpressionValue(var10000, "invert(...)");
      return var10000;
   }

   private static final Matrix4d nearest$lambda$24(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new Matrix4d();
   }

   private static final Matrix4d nearestContact$lambda$25(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new Matrix4d();
   }

   private static final Vec3 nearestContact$lambda$27$local$26(Matrix4d inverse, Vec3 p) {
      Vector3d v = inverse.transformPosition(new Vector3d(p.x, p.y, p.z));
      return new Vec3(v.x, v.y, v.z);
   }

   private static final Matrix4d boneMatrices$matrix(
      HashMap<String, Matrix4d> matrices,
      DefaultVehicleData data,
      float $partialTick,
      VehicleEntity $vehicle,
      Vec3 controls,
      VehicleFlightInstrumentSnapshot flight,
      String bone
   ) {
      Map $this$getOrPut$iv = matrices;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(bone);
      Object var19;
      if (value$iv == null) {
         int $i$a$_getOrPut_AircraftSurfaceModules$boneMatrices$matrix$1 = 0;
         var19 = data.getAircraftSurfaceTransforms().get(bone);
         if (var19 == null) {
            String var16 = "Required value was null.";
            throw new IllegalArgumentException(var16.toString());
         }

         AircraftSurfaceTransform p;
         label35: {
            p = (AircraftSurfaceTransform)var19;
            String delta = p.getNativeChannel();
            if (delta != null) {
               switch (delta.hashCode()) {
                  case -1866784272:
                     if (delta.equals("RUDDER")) {
                        var19 = RangesKt.coerceIn(Mth.lerp($partialTick, $vehicle.getFlap3RotO(), $vehicle.getFlap3Rot()), -20.0, 20.0);
                        break label35;
                     }
                     break;
                  case 461048683:
                     if (delta.equals("ELEVATOR_RIGHT")) {
                        var19 = (double)Mth.lerp($partialTick, $vehicle.getFlap2RRotO(), $vehicle.getFlap2RRot());
                        break label35;
                     }
                     break;
                  case 1677257912:
                     if (delta.equals("ELEVATOR_LEFT")) {
                        var19 = (double)Mth.lerp($partialTick, $vehicle.getFlap2LRotO(), $vehicle.getFlap2LRot());
                        break label35;
                     }
               }
            }

            var19 = null;
         }

         Double nativeAngle = (Double)var19;
         Matrix4d delta = nativeAngle == null
            ? INSTANCE.pose$superbwarfare(p, controls, flight.getMotion().length())
            : new Matrix4d()
               .translate(p.getPivot().x, p.getPivot().y, p.getPivot().z)
               .rotate(Math.toRadians(nativeAngle), p.getAxis().x, p.getAxis().y, p.getAxis().z)
               .translate(-p.getPivot().x, -p.getPivot().y, -p.getPivot().z);
         var19 = new Matrix4d((Matrix4dc)boneMatrices$matrix(matrices, data, $partialTick, $vehicle, controls, flight, p.getParent())).mul((Matrix4dc)delta);
         Intrinsics.checkNotNullExpressionValue(var19, "mul(...)");
         Object answer$iv = var19;
         $this$getOrPut$iv.put(bone, answer$iv);
         var19 = answer$iv;
      } else {
         var19 = value$iv;
      }

      return (Matrix4d)var19;
   }

   private static final Vec3 contactModule$local$34(Matrix4d worldInverse, Vec3 p) {
      Vector3d v = worldInverse.transformPosition(new Vector3d(p.x, p.y, p.z));
      return new Vec3(v.x, v.y, v.z);
   }

   private static final Matrix4d contactModule$lambda$36(HashMap $inverse, Function1 $matrix, String bone) {
      Intrinsics.checkNotNullParameter($inverse, "$inverse");
      Intrinsics.checkNotNullParameter($matrix, "$matrix");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Map $this$getOrPut$iv = $inverse;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(bone);
      Object var8;
      if (value$iv == null) {
         int $i$a$_getOrPut_AircraftSurfaceModules$contactModule$1$1 = 0;
         var8 = ((Matrix4d)$matrix.invoke(bone)).invert(new Matrix4d());
         Intrinsics.checkNotNullExpressionValue(var8, "invert(...)");
         Object answer$iv = var8;
         $this$getOrPut$iv.put(bone, answer$iv);
         var8 = answer$iv;
      } else {
         var8 = value$iv;
      }

      return (Matrix4d)var8;
   }

   static {
      ResourceLocation[] $this$associate$iv = new ResourceLocation[]{WING_LEFT, WING_RIGHT, ELEVATOR_LEFT, ELEVATOR_RIGHT, RUDDER};
      ids = CollectionsKt.listOf($this$associate$iv);
      Iterable $this$associate$ivx = ids;
      int $i$f$associate = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$ivx, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateTo = 0;

      for (Object element$iv$iv : $this$associate$ivx) {
         ResourceLocation it = (ResourceLocation)element$iv$iv;
         int $i$a$_associate_AircraftSurfaceModules$fractions$1 = 0;
         Pair var12 = TuplesKt.to(it.toString(), !Intrinsics.areEqual(it, WING_LEFT) && !Intrinsics.areEqual(it, WING_RIGHT) ? 0.15 : 0.4);
         destination$iv$iv.put(var12.getFirst(), var12.getSecond());
      }

      fractions = destination$iv$iv;
      discoveryRadii = new WeakHashMap<>();
   }

      public static final class SurfaceContact {
      @NotNull
      private final ResourceLocation id;
      private final double fraction;

      public SurfaceContact(@NotNull ResourceLocation id, double fraction) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         this.id = id;
         this.fraction = fraction;
      }

      @NotNull
      public final ResourceLocation getId() {
         return this.id;
      }

      public final double getFraction() {
         return this.fraction;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.id;
      }

      public final double component2() {
         return this.fraction;
      }

      @NotNull
      public final AircraftSurfaceModules.SurfaceContact copy(@NotNull ResourceLocation id, double fraction) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new AircraftSurfaceModules.SurfaceContact(id, fraction);
      }

      // $VF: synthetic method
      public static AircraftSurfaceModules.SurfaceContact copy$default(
         AircraftSurfaceModules.SurfaceContact var0, ResourceLocation var1, double var2, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.fraction;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "SurfaceContact(id=" + this.id + ", fraction=" + this.fraction + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         return result * 31 + Double.hashCode(this.fraction);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSurfaceModules.SurfaceContact var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.id, var2.id) ? false : Double.compare(this.fraction, var2.fraction) == 0;
         }
      }
   }
}
