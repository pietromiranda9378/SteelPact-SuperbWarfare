package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftCombatEffects {
   @NotNull
   public static final AircraftCombatEffects INSTANCE = new AircraftCombatEffects();

   private AircraftCombatEffects() {
   }

   @JvmStatic
   public static final boolean missileBurst(@NotNull Entity missile, @Nullable Entity target) {
      Intrinsics.checkNotNullParameter(missile, "missile");
      return INSTANCE.burst(missile, target instanceof VehicleEntity ? (VehicleEntity)target : null, ExplosionBurstMessage.Recipe.AIR_MISSILE);
   }

   @JvmStatic
   public static final boolean aircraftBreakup(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return INSTANCE.burst(vehicle, vehicle, ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP);
   }

   private final boolean burst(Entity source, VehicleEntity retained, ExplosionBurstMessage.Recipe recipe) {
      Level point = source.level();
      ServerLevel var10000 = point instanceof ServerLevel ? (ServerLevel)point : null;
      if ((point instanceof ServerLevel ? (ServerLevel)point : null) == null) {
         return false;
      } else {
         AircraftTerrainBox var19 = null;
         ServerLevel level;
         level = var10000;
         label94:
         if (recipe == ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP) {
            if (retained != null) {
               DefaultVehicleData var17 = retained.computed();
               if (var17 != null) {
                  AircraftTerrainContact var18 = var17.getAircraftTerrainContact();
                  if (var18 != null) {
                     var19 = var18.getFuselage();
                     break label94;
                  }
               }
            }

            var19 = null;
         } else {
            var19 = null;
         }

         AircraftTerrainBox fuselage = var19;
         Vec3 var20;
         if (fuselage != null && retained != null) {
            Vec3 local = fuselage.getMinimum().add(fuselage.getMaximum()).scale(0.5);
            Vector3d world = retained.getVehicleTransform(1.0F).transformPosition(new Vector3d(local.x, local.y, local.z));
            var20 = new Vec3(world.x, world.y, world.z);
         } else {
            var20 = source.getBoundingBox().getCenter();
         }

         Vec3 pointx = var20;
         double var12 = pointx.x;
         if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
            var12 = pointx.y;
            if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
               var12 = pointx.z;
               if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
                  Intrinsics.checkNotNull(pointx);
                  long var10005 = level.random.nextLong();
                  String var10006 = source.getStringUUID();
                  Intrinsics.checkNotNullExpressionValue(var10006, "getStringUUID(...)");
                  ExplosionBurstMessage message = new ExplosionBurstMessage(recipe, pointx, false, var10005, var10006);

                  for (ServerPlayer player : level.players()) {
                     FarTerrainServer var21 = FarTerrainServer.INSTANCE;
                     Intrinsics.checkNotNull(player);
                     int radius = var21.radius(player);
                     if (player.distanceToSqr(pointx) <= 262144.0
                        || radius > 0 && FarTerrainPolicy.INSTANCE.inside(player.getX(), player.getZ(), pointx.x, pointx.z, radius)
                        || retained != null && retained.level() == level && FarTerrainServer.INSTANCE.selected(player, retained)) {
                        MinecraftUtil.sendPacketTo((Player)player, message);
                     }
                  }

                  return true;
               }
            }
         }

         return false;
      }
   }
}
