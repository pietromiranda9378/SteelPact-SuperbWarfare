package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftTvGuidance {
   @NotNull
   public static final AircraftTvGuidance INSTANCE = new AircraftTvGuidance();
   @NotNull
   public static final String OPERATOR = "BvpTvOperator";
   @NotNull
   public static final String AIRCRAFT = "BvpTvAircraft";
   @NotNull
   private static final String POINT = "BvpTvPoint";
   @NotNull
   private static final String TRACK = "BvpTvTrack";
   @NotNull
   private static final String TRACK_OFFSET = "BvpTvTrackOffset";
   @NotNull
   private static final String DIRECTION = "BvpTvCameraDirection";
   @NotNull
   private static final String COMMAND_TICK = "BvpTvCameraTick";
   public static final double RANGE = 2048.0;
   public static final double GIMBAL_DEGREES = 45.0;
   private static final double SERVER_SLACK_DEGREES = 5.0;
   @NotNull
   private static final WeakHashMap<Entity, UUID> operators = new WeakHashMap<>();

   private AircraftTvGuidance() {
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final Vec3 clampToSeekerBox(@NotNull Vec3 nose, @NotNull Vec3 line, double limitDegrees) {
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(line, "line");
      if (!(nose.lengthSqr() < 1.0E-12) && !(line.lengthSqr() < 1.0E-12) && !Double.isInfinite(limitDegrees) && !Double.isNaN(limitDegrees)) {
         Vec3 forward = nose.normalize();
         Vec3 unit = line.normalize();
         Vec3 reference = Math.abs(forward.y) < 0.9999 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
         Vec3 right = forward.cross(reference).normalize();
         Vec3 up = right.cross(forward).normalize();
         double x = unit.dot(right);
         double y = unit.dot(up);
         double z = unit.dot(forward);
         double limit = Math.toRadians(RangesKt.coerceIn(limitDegrees, 0.0, 89.0));
         double yaw = Math.atan2(x, z);
         double pitch = Math.atan2(y, Math.hypot(x, z));
         if (Math.abs(yaw) <= limit && Math.abs(pitch) <= limit) {
            Intrinsics.checkNotNull(unit);
            return unit;
         } else {
            double clampedYaw = RangesKt.coerceIn(yaw, -limit, limit);
            double clampedPitch = RangesKt.coerceIn(pitch, -limit, limit);
            Vec3 var10000 = right.scale(Math.sin(clampedYaw))
               .add(forward.scale(Math.cos(clampedYaw)))
               .scale(Math.cos(clampedPitch))
               .add(up.scale(Math.sin(clampedPitch)))
               .normalize();
            Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
            return var10000;
         }
      } else {
         return line;
      }
   }

   // $VF: synthetic method
   public static Vec3 clampToSeekerBox$default(Vec3 var0, Vec3 var1, double var2, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var2 = 45.0;
      }

      return clampToSeekerBox(var0, var1, var2);
   }

   public final boolean isTv(@NotNull Entity munition) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      return munition.getPersistentData().hasUUID("BvpTvOperator");
   }

   public final boolean hasOperators() {
      return !operators.isEmpty();
   }

   @Nullable
   public final UUID operatorOf(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      UUID var10000;
      if (operators.isEmpty()) {
         var10000 = null;
      } else {
         var10000 = operators.get(entity);
         if (var10000 != null) {
            UUID var2 = var10000;
            int $i$a$_takeIf_AircraftTvGuidance$operatorOf$1 = 0;
            var10000 = !entity.isRemoved() ? var2 : null;
         } else {
            var10000 = null;
         }
      }

      return var10000;
   }

   @NotNull
   public final List<Entity> activeMunitions() {
      if (operators.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         ArrayList live = new ArrayList(operators.size());
         Iterator it = operators.entrySet().iterator();

         while (it.hasNext()) {
            Entity entity = (Entity)((Entry)it.next()).getKey();
            if (entity.isRemoved()) {
               it.remove();
            } else if (entity.level() instanceof ServerLevel) {
               live.add(entity);
            }
         }

         return live;
      }
   }

   public final void attach(
      @NotNull Entity munition, @NotNull VehicleEntity aircraft, @NotNull ServerPlayer operator, @Nullable Entity track, @Nullable Vec3 point
   ) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(operator, "operator");
      CompoundTag data = munition.getPersistentData();
      data.putUUID("BvpTvOperator", operator.getUUID());
      operators.put(munition, operator.getUUID());
      data.putUUID("BvpTvAircraft", aircraft.getUUID());
      VehicleEntity vehicle = track instanceof VehicleEntity ? (VehicleEntity)track : null;
      if (vehicle != null) {
         Vec3 var10003 = vehicle.getBoundingBox().getCenter();
         Intrinsics.checkNotNullExpressionValue(var10003, "getCenter(...)");
         this.setTrack(munition, vehicle, var10003);
      } else {
         Vec3 var13;
         label33: {
            if (track != null) {
               AABB var10000 = track.getBoundingBox();
               if (var10000 != null) {
                  var13 = var10000.getCenter();
                  if (var13 != null) {
                     break label33;
                  }
               }
            }

            var13 = point;
         }

         if (var13 != null) {
            Vec3 it = var13;
            int $i$a$_let_AircraftTvGuidance$attach$1 = 0;
            INSTANCE.setPoint(munition, it);
         }
      }

      Level var8 = munition.level();
      ServerLevel var14 = var8 instanceof ServerLevel ? (ServerLevel)var8 : null;
      if ((var8 instanceof ServerLevel ? (ServerLevel)var8 : null) != null) {
         ServerLevel it = var14;
         int $i$a$_let_AircraftTvGuidance$attach$2 = 0;
         FarTerrainServer.INSTANCE.ensureTvMunitionChunks(it, munition);
      }
   }

   // $VF: synthetic method
   public static void attach$default(AircraftTvGuidance var0, Entity var1, VehicleEntity var2, ServerPlayer var3, Entity var4, Vec3 var5, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var4 = null;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      var0.attach(var1, var2, var3, var4, var5);
   }

   public final void openView(@NotNull Entity munition, @NotNull VehicleEntity aircraft, @NotNull ServerPlayer operator) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(operator, "operator");
      JsonObject var4 = new JsonObject();
      int $i$a$_apply_AircraftTvGuidance$openView$1 = 0;
      var4.addProperty("Vehicle", aircraft.getUUID().toString());
      var4.addProperty("EntityId", aircraft.getId());
      var4.addProperty("Dimension", aircraft.level().dimension().location().toString());
      var4.addProperty("TvMunition", munition.getId());
      Vec3 var10000 = aimPoint(munition);
      if (var10000 != null) {
         Vec3 p = var10000;
         int $i$a$_let_AircraftTvGuidance$openView$1$1 = 0;
         JsonArray var9 = new JsonArray();
         String var11 = "TvPoint";
         int $i$a$_apply_AircraftTvGuidance$openView$1$1$1 = 0;
         var9.add(p.x);
         var9.add(p.y);
         var9.add(p.z);
         Unit var14 = Unit.INSTANCE;
         var4.add(var11, (JsonElement)var9);
      }

      AircraftArmamentNetwork.send(operator, var4);
   }

   public final void command(@NotNull ServerPlayer player, @NotNull VehicleEntity aircraft, @NotNull JsonObject body) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(body, "body");
      ServerLevel level = player.serverLevel();
      Entity var10000 = level.getEntity(body.get("Entity").getAsInt());
      if (var10000 != null) {
         Entity munition = var10000;
         CompoundTag data = munition.getPersistentData();
         if (!munition.isRemoved()
            && data.hasUUID("BvpTvOperator")
            && Intrinsics.areEqual(data.getUUID("BvpTvOperator"), player.getUUID())
            && data.hasUUID("BvpTvAircraft")
            && Intrinsics.areEqual(data.getUUID("BvpTvAircraft"), aircraft.getUUID())) {
            JsonElement var30 = body.get("Release");
            if (var30 != null ? var30.getAsBoolean() : false) {
               data.remove("BvpTvCameraDirection");
               data.remove("BvpTvCameraTick");
            } else {
               Vec3 var31 = AircraftArmamentRegistry.INSTANCE.vector(body.get("Direction"));
               if (var31 == null) {
                  int $i$a$_requireNotNull_AircraftTvGuidance$command$direction$1 = 0;
                  String var25 = "Invalid seeker direction.";
                  throw new IllegalArgumentException(var25.toString());
               } else {
                  Vec3 direction = var31;
                  double heading = direction.lengthSqr();
                  if (0.98 <= heading ? !(heading <= 1.02) : true) {
                     int $i$a$_require_AircraftTvGuidance$command$1 = 0;
                     String var23 = "Invalid seeker direction.";
                     throw new IllegalArgumentException(var23.toString());
                  } else {
                     Vec3 var33 = null;
                     Vec3 var36 = null;
                     label123: {
                        Vec3 poweredTv = munition.getDeltaMovement();
                        int $i$a$_takeIf_AircraftTvGuidance$command$heading$1 = 0;
                        Vec3 var32 = poweredTv.lengthSqr() > 1.0E-6 ? poweredTv : null;
                        if (var32 != null) {
                           var33 = var32.normalize();
                           if (var33 != null) {
                              break label123;
                           }
                        }

                        var33 = munition.getLookAngle();
                     }

                     Vec3 headingx = var33;
                     Intrinsics.checkNotNull(headingx);
                     Vec3 var10001 = direction.normalize();
                     Intrinsics.checkNotNullExpressionValue(var10001, "normalize(...)");
                     Vec3 line = clampToSeekerBox(headingx, var10001, 50.0);
                     boolean poweredTv = munition instanceof WireGuideMissileEntity;
                     if (poweredTv) {
                        data.put("BvpTvCameraDirection", (Tag)this.write(line));
                        data.putLong("BvpTvCameraTick", level.getGameTime());
                     }

                     label117: {
                        double slack = 12.0 + munition.getDeltaMovement().length() * 7.0;
                        Vec3 var34 = AircraftArmamentRegistry.INSTANCE.vector(body.get("Origin"));
                        if (var34 != null) {
                           boolean var35 = false;
                           Vec3 vehicle;
                           label109: {
                              vehicle = var34;
                              int $i$a$_takeIf_AircraftTvGuidance$command$origin$1 = 0;
                              double var19 = vehicle.x;
                              if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                                 var19 = vehicle.y;
                                 if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                                    var19 = vehicle.z;
                                    if (!Double.isInfinite(var19) && !Double.isNaN(var19) && vehicle.distanceToSqr(munition.position()) <= slack * slack) {
                                       var35 = true;
                                       break label109;
                                    }
                                 }
                              }

                              var35 = false;
                           }

                           var36 = var35 ? vehicle : null;
                           if ((var35 ? vehicle : null) != null) {
                              break label117;
                           }
                        }

                        var36 = munition.position();
                     }

                     Vec3 origin = var36;
                     VehicleLaserRangefinder var37 = VehicleLaserRangefinder.INSTANCE;
                     Intrinsics.checkNotNull(level);
                     Intrinsics.checkNotNull(origin);
                     VehicleLaserRangefinder.LaserReturn laser = var37.measureReturn(level, munition, origin, line, 2048.0);
                     if (laser == null) {
                        Vec3 var10002 = origin.add(line.scale(2048.0));
                        Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
                        this.setPoint(munition, var10002);
                     } else {
                        Vec3 point = origin.add(line.scale(laser.getDistance()));
                        VehicleEntity vehiclex = laser.getVehicle();
                        if (vehiclex != null && vehiclex.isAlive() && !vehiclex.isWreck()) {
                           Intrinsics.checkNotNull(point);
                           this.setTrack(munition, vehiclex, point);
                        } else {
                           Intrinsics.checkNotNull(point);
                           this.setPoint(munition, point);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 steeringDirection(@NotNull Entity munition) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      CompoundTag data = munition.getPersistentData();
      if (data.contains("BvpTvCameraDirection", 10) && data.contains("BvpTvCameraTick", 4)) {
         long var2 = munition.level().getGameTime() - data.getLong("BvpTvCameraTick");
         if (0L <= var2 ? var2 < 21L : false) {
            AircraftTvGuidance var10000 = INSTANCE;
            CompoundTag var10001 = data.getCompound("BvpTvCameraDirection");
            Intrinsics.checkNotNullExpressionValue(var10001, "getCompound(...)");
            Vec3 var8 = var10000.read(var10001);
            if (var8 != null) {
               int $i$a$_takeIf_AircraftTvGuidance$steeringDirection$1 = 0;
               Vec3 var3 = var8.lengthSqr() > 1.0E-9 ? var8 : null;
               if (var3 != null) {
                  $i$a$_takeIf_AircraftTvGuidance$steeringDirection$1 = 0;
                  return var3.normalize();
               }
            }
         }
      }

      Vec3 var10 = aimPoint(munition);
      if (var10 != null) {
         var10 = var10.subtract(munition.position());
         if (var10 != null) {
            Vec3 it = var10;
            int $i$a$_takeIf_AircraftTvGuidance$steeringDirection$3 = 0;
            var10 = it.lengthSqr() > 1.0E-9 ? it : null;
            if (var10 != null) {
               return var10.normalize();
            }
         }
      }

      return null;
   }

   @JvmStatic
   @Nullable
   public static final Vec3 aimPoint(@NotNull Entity munition) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      CompoundTag data = munition.getPersistentData();
      Level vehicle = munition.level();
      ServerLevel level = vehicle instanceof ServerLevel ? (ServerLevel)vehicle : null;
      if (level != null && data.hasUUID("BvpTvTrack") && data.contains("BvpTvTrackOffset", 10)) {
         Entity var4 = level.getEntity(data.getUUID("BvpTvTrack"));
         VehicleEntity vehiclex = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
         if (vehiclex != null && vehiclex.isAlive() && !vehiclex.isRemoved() && !vehiclex.isWreck()) {
            AircraftDesignationData.Companion var10000 = AircraftDesignationData.Companion;
            AircraftTvGuidance var10002 = INSTANCE;
            CompoundTag var10003 = data.getCompound("BvpTvTrackOffset");
            Intrinsics.checkNotNullExpressionValue(var10003, "getCompound(...)");
            Vec3 var10 = var10002.read(var10003);
            if (var10 == null) {
               var10002 = INSTANCE;
               Intrinsics.checkNotNull(data);
               return var10002.point(data);
            }

            Vec3 var8 = var10000.worldPoint$superbwarfare(vehiclex, var10);
            if (var8 != null) {
               int $i$a$_let_AircraftTvGuidance$aimPoint$1 = 0;
               return var8;
            }
         }
      }

      AircraftTvGuidance var9 = INSTANCE;
      Intrinsics.checkNotNull(data);
      return var9.point(data);
   }

   @Nullable
   public final UUID trackedVehicle(@NotNull Entity munition) {
      Intrinsics.checkNotNullParameter(munition, "munition");
      CompoundTag data = munition.getPersistentData();
      return data.hasUUID("BvpTvTrack") ? data.getUUID("BvpTvTrack") : null;
   }

   private final void setPoint(Entity munition, Vec3 point) {
      CompoundTag data = munition.getPersistentData();
      data.remove("BvpTvTrack");
      data.remove("BvpTvTrackOffset");
      data.put("BvpTvPoint", (Tag)this.write(point));
   }

   private final void setTrack(Entity munition, VehicleEntity vehicle, Vec3 point) {
      CompoundTag data = munition.getPersistentData();
      Vec3 var10000 = AircraftDesignationData.Companion.localPoint$superbwarfare(vehicle, point);
      if (var10000 == null) {
         this.setPoint(munition, point);
      } else {
         Vec3 offset = var10000;
         data.putUUID("BvpTvTrack", vehicle.getUUID());
         data.put("BvpTvTrackOffset", (Tag)this.write(offset));
         data.put("BvpTvPoint", (Tag)this.write(point));
      }
   }

   private final Vec3 point(CompoundTag data) {
      Vec3 var10000;
      if (data.contains("BvpTvPoint", 10)) {
         CompoundTag var10001 = data.getCompound("BvpTvPoint");
         Intrinsics.checkNotNullExpressionValue(var10001, "getCompound(...)");
         var10000 = this.read(var10001);
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private final CompoundTag write(Vec3 v) {
      CompoundTag var2 = new CompoundTag();
      int $i$a$_apply_AircraftTvGuidance$write$1 = 0;
      var2.putDouble("X", v.x);
      var2.putDouble("Y", v.y);
      var2.putDouble("Z", v.z);
      return var2;
   }

   private final Vec3 read(CompoundTag tag) {
      Vec3 var2 = new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
      int $i$a$_takeIf_AircraftTvGuidance$read$1 = 0;
      double var5 = var2.x;
      if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
         var5 = var2.y;
         if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
            var5 = var2.z;
            if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
               return true ? var2 : null;
            }
         }
      }

      return false ? var2 : null;
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final Vec3 clampToSeekerBox(@NotNull Vec3 nose, @NotNull Vec3 line) {
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(line, "line");
      return clampToSeekerBox$default(nose, line, 0.0, 4, null);
   }
}
