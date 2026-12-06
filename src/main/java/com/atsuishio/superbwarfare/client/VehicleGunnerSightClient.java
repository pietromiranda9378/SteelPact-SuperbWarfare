package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehiclePassengerStationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.ArrayDeque;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleGunnerSightClient {
   @NotNull
   public static final VehicleGunnerSightClient INSTANCE = new VehicleGunnerSightClient();
   @Nullable
   private static VehicleGunnerSightClient.LeadHistory leadHistory;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final int MAX_LEAD_SAMPLES = 256;
   private static final double MIN_LEAD_SAMPLE_TICKS = 0.05;

   private VehicleGunnerSightClient() {
   }

   @Nullable
   public final VehicleGunnerSightClient.Sight frameSight(@NotNull VehicleEntity vehicle, @NotNull Player player, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Minecraft minecraft = Minecraft.getInstance();
      Camera camera = minecraft.gameRenderer.getMainCamera();
      boolean firstPerson = minecraft.options.getCameraType() == CameraType.FIRST_PERSON;
      Vec3 origin = firstPerson ? camera.getPosition() : vehicle.resolveGunnerSightOrigin((Entity)player, partialTicks, ClientEventHandler.zoomVehicle);
      Vec3 direction = firstPerson ? new Vec3(camera.getLookVector()) : player.getViewVector(partialTicks);
      Intrinsics.checkNotNull(origin);
      Intrinsics.checkNotNull(direction);
      return this.sight(vehicle, origin, direction);
   }

   @Nullable
   public final VehicleGunnerSightClient.Sight tickSight(@NotNull VehicleEntity vehicle, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Vec3 var10002 = vehicle.resolveGunnerSightOrigin((Entity)player, 1.0F, ClientEventHandler.zoomVehicle);
      Vec3 var10003 = player.getViewVector(1.0F);
      Intrinsics.checkNotNullExpressionValue(var10003, "getViewVector(...)");
      return this.sight(vehicle, var10002, var10003);
   }

   @Nullable
   public final Vec3 desiredBore(@NotNull VehicleEntity vehicle, @NotNull Player player, @NotNull Vec3 muzzle, @NotNull VehicleGunnerSightClient.Sight sight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(muzzle, "muzzle");
      Intrinsics.checkNotNullParameter(sight, "sight");
      VehicleGunnerSightClient.DesiredAim var10000 = this.desiredAim(vehicle, player, muzzle, sight, 1.0F);
      Vec3 var7;
      if (var10000 != null) {
         VehicleGunnerSightClient.DesiredAim it = var10000;
         int $i$a$_let_VehicleGunnerSightClient$desiredBore$1 = 0;
         var7 = INSTANCE.layBore(vehicle, muzzle, it.getPoint(), it.getFallback());
      } else {
         var7 = null;
      }

      return var7;
   }

   private final VehicleGunnerSightClient.DesiredAim desiredAim(
      VehicleEntity vehicle, Player player, Vec3 muzzle, VehicleGunnerSightClient.Sight sight, float partialTicks
   ) {
      Object var25 = null;
      Double var27 = 0.0;
      VehicleGeometricZeroDistanceClient.ActiveFcsView _fcsView = VehicleGeometricZeroDistanceClient.activeFcsState(player);
      VehicleGeometricZeroDistanceClient.ActiveFcsView var10000;
      if (_fcsView != null) {
         int $i$a$_takeIf_VehicleGunnerSightClient$desiredAim$fcs$1 = 0;
         var10000 = _fcsView.getStatus() == VehicleGeometricZeroWireStatus.SOLUTION ? _fcsView : null;
      } else {
         var10000 = null;
      }

      VehicleGeometricZeroDistanceClient.ActiveFcsView fcs;
      label76: {
         fcs = var10000;
         if (fcs != null) {
            Double var24 = fcs.getMeasuredRangeBlocks();
            if (var24 != null) {
               Double range = var24;
               double it = range.doubleValue();
               int $i$a$_takeIf_VehicleGunnerSightClient$desiredAim$lasedRange$1 = 0;
               var25 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? range : null;
               break label76;
            }
         }

         var25 = null;
      }

      Double lasedRange;
      label61: {
         lasedRange = (Double)var25;
         if (fcs != null) {
            Double var26 = fcs.getElevationOffsetDegrees();
            if (var26 != null) {
               Double var20 = var26;
               double it = var20.doubleValue();
               int $i$a$_takeIf_VehicleGunnerSightClient$desiredAim$elevation$1 = 0;
               var27 = !Double.isInfinite(it) && !Double.isNaN(it) ? var20 : null;
               break label61;
            }
         }

         var27 = null;
      }

      Double elevation = var27;
      if (lasedRange != null && elevation != null) {
         double range = VehicleSightConvergence.INSTANCE
            .turretConvergenceRange(vehicle, muzzle, sight.getOrigin(), sight.getDirection(), lasedRange, partialTicks);
         Vec3 target = sight.getOrigin().add(sight.getDirection().scale(range));
         Vec3 var28 = VehicleSightConvergence.INSTANCE.direction(muzzle, sight.getOrigin(), sight.getDirection(), range);
         if (var28 == null) {
            return null;
         } else {
            Vec3 bore = var28;
            Vec3 ballistic = VehicleSightConvergence.INSTANCE.elevate(bore, elevation);
            Vec3 var29 = muzzle.add(ballistic.scale(muzzle.distanceTo(target)));
            Intrinsics.checkNotNullExpressionValue(var29, "add(...)");
            return new VehicleGunnerSightClient.DesiredAim(var29, ballistic, Double.NaN);
         }
      } else {
         double range = VehicleSightConvergence.INSTANCE
            .turretConvergenceRange(vehicle, muzzle, sight.getOrigin(), sight.getDirection(), sight.getRange(), partialTicks);
         Vec3 var10002 = sight.getOrigin().add(sight.getDirection().scale(range));
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         return new VehicleGunnerSightClient.DesiredAim(var10002, sight.getDirection(), range);
      }
   }

   private final Vec3 layBore(VehicleEntity vehicle, Vec3 muzzle, Vec3 aimPoint, Vec3 fallback) {
      Vec3 var10000 = VehicleSightConvergence.INSTANCE.turretBoreThrough(vehicle, muzzle, aimPoint, 1.0F);
      if (var10000 == null) {
         var10000 = fallback.normalize();
         Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
      }

      return var10000;
   }

   @Nullable
   public final VehicleAimLead.Lead ledBore(
      @NotNull VehicleEntity vehicle,
      @NotNull Player player,
      @Nullable VehicleAimPresentationFrame frame,
      @NotNull VehicleGunnerSightClient.Sight sight,
      float partialTicks
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(sight, "sight");
      if (frame == null) {
         return null;
      } else {
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         boolean helicopterGunner = HelicopterTurretAim.gunner(vehicle.getVehicleType(), frame.getChannel(), seatIndex);
         if (frame.getChannel() == VehicleAimChannel.TURRET || helicopterGunner && frame.getChannel() == VehicleAimChannel.PASSENGER_WEAPON) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.options.getCameraType() != CameraType.FIRST_PERSON) {
               return null;
            } else if (vehicle.resolveVehicleFlightStrategy() != null && !helicopterGunner) {
               return null;
            } else {
               VehicleType type = vehicle.getVehicleType();
               if (helicopterGunner || type != VehicleType.AIRPLANE && type != VehicleType.HELICOPTER && type != VehicleType.BOAT) {
                  VehicleAimChannel channel = frame.getChannel();
                  int controllerSeat = channel == VehicleAimChannel.TURRET
                     ? vehicle.getTurretControllerIndex()
                     : vehicle.getPassengerWeaponStationControllerIndex();
                  if (seatIndex >= 0 && frame.getSeatIndex() == seatIndex && seatIndex == controllerSeat && vehicle.getNthEntity(controllerSeat) == player) {
                     boolean reloadStowed = channel == VehicleAimChannel.TURRET
                        && vehicle.isVehicleAimChannelReloadStowed(RangesKt.coerceAtLeast(frame.getSelectedWeaponIndex(), 0));
                     if ((channel != VehicleAimChannel.TURRET || !vehicle.isPassengerStationLocalAim(seatIndex, frame.getSelectedWeaponIndex()))
                        && !vehicle.isVehicleAimChannelStowed(channel)
                        && !reloadStowed) {
                        VehicleAimProfile var10000 = vehicle.getVehicleAimPresentationProfile((Entity)player, channel);
                        if (var10000 == null) {
                           return null;
                        } else {
                           VehicleAimProfile profile = var10000;
                           if (profile.getChannel() == channel && profile.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM) {
                              VehicleAttachmentSnapshot attachments = frame.getAttachments();
                              VehicleTransformSnapshot base = null;
                              VehicleTransformSnapshot turret = null;
                              VehicleTransformSnapshot barrel = null;
                              if (channel == VehicleAimChannel.TURRET) {
                                 VehicleTransformSnapshot var38 = attachments.transform("VehicleCustomPitch");
                                 if (var38 == null) {
                                    return null;
                                 }

                                 base = var38;
                                 VehicleTransformSnapshot var39 = attachments.transform("Turret");
                                 if (var39 == null) {
                                    return null;
                                 }

                                 turret = var39;
                                 VehicleTransformSnapshot var40 = attachments.transform("Barrel");
                                 if (var40 == null) {
                                    return null;
                                 }

                                 barrel = var40;
                              } else {
                                 if (!vehicle.isHullParentedPassengerWeaponStation()) {
                                    return null;
                                 }

                                 VehicleTransformSnapshot var41 = attachments.transform("Vehicle");
                                 if (var41 == null) {
                                    return null;
                                 }

                                 VehicleTransformSnapshot hull = var41;
                                 Vec3 var42 = vehicle.getPassengerWeaponStationPosition();
                                 if (var42 == null) {
                                    return null;
                                 }

                                 Vec3 pivot = var42;
                                 base = new VehicleTransformSnapshot(
                                    "WeaponStationBase",
                                    hull.getSequence(),
                                    hull.getServerTick(),
                                    VehiclePassengerStationFrame.base(hull.matrix(), pivot, vehicle.getPassengerWeaponStationBaseYawDegrees())
                                 );
                                 VehicleTransformSnapshot var43 = attachments.transform("WeaponStation");
                                 if (var43 == null) {
                                    return null;
                                 }

                                 turret = var43;
                                 VehicleTransformSnapshot var44 = attachments.transform("WeaponStationBarrel");
                                 if (var44 == null) {
                                    var44 = turret;
                                 }

                                 barrel = var44;
                              }

                              Vec3 var10001 = Vec3.ZERO;
                              Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                              Vec3 trunnionWorld = barrel.localToWorld(var10001);
                              Vec3 var10004 = Vec3.ZERO;
                              Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                              VehicleSightConvergence.TurretBoreGeometry geometry = new VehicleSightConvergence.TurretBoreGeometry(
                                 base.worldToLocal(turret.localToWorld(var10004)),
                                 turret.worldToLocal(trunnionWorld),
                                 barrel.worldToLocal(frame.getMuzzle().getPosition())
                              );
                              VehicleSightConvergence.BoreAngles var45 = VehicleAimLead.INSTANCE
                                 .angles(base.worldDirectionToLocal(barrel.localDirectionToWorld(new Vec3(0.0, 0.0, 1.0))));
                              if (var45 == null) {
                                 return null;
                              } else {
                                 VehicleSightConvergence.BoreAngles authoritative = var45;
                                 VehicleGunnerSightClient.DesiredAim var46 = this.desiredAim(
                                    vehicle, player, vehicle.getShootPos((Entity)player, partialTicks), sight, partialTicks
                                 );
                                 if (var46 == null) {
                                    return null;
                                 } else {
                                    int var50 = 0;
                                    VehicleGunnerSightClient.DesiredAim aim = var46;
                                    VehicleSightConvergence.BoreAngles var47 = VehicleSightConvergence.solveBoreAngles$default(
                                       VehicleSightConvergence.INSTANCE, geometry, base.worldToLocal(aim.getPoint()), 0.0, 4, null
                                    );
                                    if (var47 == null) {
                                       var47 = VehicleAimLead.INSTANCE.angles(base.worldDirectionToLocal(aim.getFallback()));
                                       if (var47 == null) {
                                          return null;
                                       }
                                    }

                                    VehicleSightConvergence.BoreAngles desired;
                                    label110: {
                                       desired = var47;
                                       ClientPacketListener var48 = minecraft.getConnection();
                                       if (var48 != null) {
                                          PlayerInfo var49 = var48.getPlayerInfo(player.getUUID());
                                          if (var49 != null) {
                                             var50 = var49.getLatency();
                                             break label110;
                                          }
                                       }

                                       var50 = 0;
                                    }

                                    int latencyMs = var50;
                                    double age = VehicleAimLead.INSTANCE.ageTicks(latencyMs);
                                    double yawRate = vehicle.resolveVehicleAimYawRateDegreesPerSecond(channel, profile.getYawRateDegreesPerSecond()) / 20.0;
                                    double pitchRate = vehicle.resolveVehicleAimPitchRateDegreesPerSecond(channel, profile.getPitchRateDegreesPerSecond())
                                       / 20.0;
                                    List commands = this.recentCommands(
                                       vehicle, seatIndex, frame.getSelectedWeaponIndex(), (double)vehicle.tickCount + partialTicks, age, base, desired
                                    );
                                    VehicleAimLead.Lead var51 = VehicleAimLead.INSTANCE
                                       .lead(
                                          geometry,
                                          authoritative,
                                          base.worldDirectionToLocal(frame.getMuzzle().getDirection()),
                                          commands,
                                          Math.abs(yawRate),
                                          Math.abs(pitchRate),
                                          new VehicleAimLead.Limits(profile.getMinYaw(), profile.getMaxYaw(), profile.getMinPitch(), profile.getMaxPitch()),
                                          aim.getRangeBlocks()
                                       );
                                    if (var51 == null) {
                                       return null;
                                    } else {
                                       VehicleAimLead.Lead lead = var51;
                                       Vec3 direction = base.localDirectionToWorld(lead.getDirection());
                                       if (direction.lengthSqr() <= 1.0E-12) {
                                          return null;
                                       } else {
                                          Vec3 var10002 = base.localToWorld(lead.getMuzzle());
                                          Vec3 var10003 = direction.normalize();
                                          Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
                                          return new VehicleAimLead.Lead(var10002, var10003, lead.getProgress(), lead.getLiveRangeBlocks());
                                       }
                                    }
                                 }
                              }
                           } else {
                              return null;
                           }
                        }
                     } else {
                        return null;
                     }
                  } else {
                     return null;
                  }
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      }
   }

   private final List<VehicleAimLead.Command> recentCommands(
      VehicleEntity vehicle, int seatIndex, int weaponIndex, double now, double age, VehicleTransformSnapshot base, VehicleSightConvergence.BoreAngles desired
   ) {
      VehicleGunnerSightClient.LeadHistory var10000;
      label73: {
         if (leadHistory != null) {
            VehicleGunnerSightClient.LeadHistory commands = leadHistory;
            int $i$a$_takeIf_VehicleGunnerSightClient$recentCommands$history$1 = 0;
            var10000 = commands.getVehicleId() == vehicle.getId()
                  && commands.getSeatIndex() == seatIndex
                  && commands.getWeaponIndex() == weaponIndex
                  && (commands.getTimes().isEmpty() || ((Number)commands.getTimes().last()).doubleValue() <= now + 1.0E-6)
               ? commands
               : null;
            if (var10000 != null) {
               break label73;
            }
         }

         VehicleGunnerSightClient.LeadHistory var19 = new VehicleGunnerSightClient.LeadHistory(vehicle.getId(), seatIndex, weaponIndex);
         int $i$a$_also_VehicleGunnerSightClient$recentCommands$history$2 = 0;
         leadHistory = var19;
         var10000 = var19;
      }

      VehicleGunnerSightClient.LeadHistory history = var10000;
      if (!((Collection)history.getTimes()).isEmpty() && ((Number)history.getTimes().last()).doubleValue() >= now - 0.05) {
         history.getTimes().removeLast();
         history.getBores().removeLast();
      }

      history.getTimes().addLast(now);
      history.getBores().addLast(base.localDirectionToWorld(desired.localDirection()));

      while (history.getTimes().size() > 256 || history.getTimes().size() > 1 && ((Number)history.getTimes().get(1)).doubleValue() <= now - 10.0) {
         history.getTimes().removeFirst();
         history.getBores().removeFirst();
      }

      double windowStart = now - age;
      ArrayList commands = new ArrayList(history.getTimes().size() + 1);
      int i = 1;

      for (int var22 = history.getTimes().size(); i < var22; i++) {
         double end = ((Number)history.getTimes().get(i)).doubleValue();
         if (!(end <= windowStart)) {
            VehicleSightConvergence.BoreAngles var23 = VehicleAimLead.INSTANCE.angles(base.worldDirectionToLocal((Vec3)history.getBores().get(i)));
            if (var23 != null) {
               VehicleSightConvergence.BoreAngles angles = var23;
               commands.add(new VehicleAimLead.Command(angles, end - Math.max(((Number)history.getTimes().get(i - 1)).doubleValue(), windowStart)));
            }
         }
      }

      commands.add(new VehicleAimLead.Command(desired, 0.0));
      return commands;
   }

   private final VehicleGunnerSightClient.Sight sight(VehicleEntity vehicle, Vec3 origin, Vec3 direction) {
      if (this.finite(origin) && this.finite(direction) && !(direction.lengthSqr() <= 1.0E-12)) {
         ClientLevel var10000 = Minecraft.getInstance().level;
         if (var10000 == null) {
            return null;
         } else {
            ClientLevel level = var10000;
            if (vehicle.level() != level) {
               return null;
            } else {
               Vec3 unit = direction.normalize();
               VehicleSightConvergence var8 = VehicleSightConvergence.INSTANCE;
               Level var10001 = (Level)level;
               Intrinsics.checkNotNull(unit);
               Iterable var10005 = level.entitiesForRendering();
               Intrinsics.checkNotNullExpressionValue(var10005, "entitiesForRendering(...)");
               double range = var8.measure(var10001, vehicle, origin, unit, var10005);
               return new VehicleGunnerSightClient.Sight(origin, unit, range);
            }
         }
      } else {
         return null;
      }
   }

   private final boolean finite(Vec3 value) {
      double var2 = value.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = value.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = value.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

      private static final class DesiredAim {
      @NotNull
      private final Vec3 point;
      @NotNull
      private final Vec3 fallback;
      private final double rangeBlocks;

      public DesiredAim(@NotNull Vec3 point, @NotNull Vec3 fallback, double rangeBlocks) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(fallback, "fallback");
         this.point = point;
         this.fallback = fallback;
         this.rangeBlocks = rangeBlocks;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final Vec3 getFallback() {
         return this.fallback;
      }

      public final double getRangeBlocks() {
         return this.rangeBlocks;
      }
   }

      private static final class LeadHistory {
      private final int vehicleId;
      private final int seatIndex;
      private final int weaponIndex;
      @NotNull
      private final ArrayDeque<Double> times;
      @NotNull
      private final ArrayDeque<Vec3> bores;

      public LeadHistory(int vehicleId, int seatIndex, int weaponIndex) {
         this.vehicleId = vehicleId;
         this.seatIndex = seatIndex;
         this.weaponIndex = weaponIndex;
         this.times = new ArrayDeque();
         this.bores = new ArrayDeque();
      }

      public final int getVehicleId() {
         return this.vehicleId;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getWeaponIndex() {
         return this.weaponIndex;
      }

      @NotNull
      public final ArrayDeque<Double> getTimes() {
         return this.times;
      }

      @NotNull
      public final ArrayDeque<Vec3> getBores() {
         return this.bores;
      }
   }

      public static final class Sight {
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final Vec3 direction;
      private final double range;

      public Sight(@NotNull Vec3 origin, @NotNull Vec3 direction, double range) {
         super();
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         this.origin = origin;
         this.direction = direction;
         this.range = range;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final Vec3 getDirection() {
         return this.direction;
      }

      public final double getRange() {
         return this.range;
      }

      @NotNull
      public final Vec3 getPoint() {
         Vec3 var10000 = this.origin.add(this.direction.scale(this.range));
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
         return var10000;
      }

      @NotNull
      public final Vec3 component1() {
         return this.origin;
      }

      @NotNull
      public final Vec3 component2() {
         return this.direction;
      }

      public final double component3() {
         return this.range;
      }

      @NotNull
      public final VehicleGunnerSightClient.Sight copy(@NotNull Vec3 origin, @NotNull Vec3 direction, double range) {
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         return new VehicleGunnerSightClient.Sight(origin, direction, range);
      }

      // $VF: synthetic method
      public static VehicleGunnerSightClient.Sight copy$default(VehicleGunnerSightClient.Sight var0, Vec3 var1, Vec3 var2, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.origin;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.direction;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.range;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Sight(origin=" + this.origin + ", direction=" + this.direction + ", range=" + this.range + ")";
      }

      @Override
      public int hashCode() {
         int result = this.origin.hashCode();
         result = result * 31 + this.direction.hashCode();
         return result * 31 + Double.hashCode(this.range);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleGunnerSightClient.Sight var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.origin, var2.origin)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.direction, var2.direction) ? false : Double.compare(this.range, var2.range) == 0;
         }
      }
   }
}
