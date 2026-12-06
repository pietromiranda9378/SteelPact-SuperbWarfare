package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public final class AircraftTerminalAccess {
   @NotNull
   public static final AircraftTerminalAccess INSTANCE = new AircraftTerminalAccess();

   private AircraftTerminalAccess() {
   }

   @JvmStatic
   public static final boolean canOpen(@NotNull Player player, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
      if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (player.getVehicle() != vehicle || vehicle.getSeatIndex((Entity)player) != 0 || vehicle.isWreck() || vehicle.getHealth() <= 0.0F) {
            return false;
         } else {
            return radarRange(player, entity) > 0 ? true : gpsCapable(entity);
         }
      }
   }

   @JvmStatic
   public static final boolean gpsCapable(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
      if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         JsonObject var10 = AircraftArmamentManager.definition(vehicle);
         if (var10 == null) {
            return false;
         } else {
            JsonObject definition = var10;
            var $this$any$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
            int $i$f$any = 0;
            boolean var18;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var18 = false;
            } else {
               Iterator var5 = $this$any$iv.iterator();

               while (true) {
                  boolean var17 = false;
                  String var14 = null;
                  if (!var5.hasNext()) {
                     var18 = false;
                     break;
                  }

                  JsonObject store;
                  label53: {
                     Object element$iv = var5.next();
                     JsonObject mount = (JsonObject)element$iv;
                     int $i$a$_any_AircraftTerminalAccess$gpsCapable$1 = 0;
                     AircraftArmamentManager var11 = AircraftArmamentManager.INSTANCE;
                     String var10002 = mount.get("Id").getAsString();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getAsString(...)");
                     store = var11.equippedStore$superbwarfare(vehicle, var10002);
                     if (store != null) {
                        JsonObject var12 = store.getAsJsonObject("Bomb");
                        if (var12 != null) {
                           JsonElement var13 = var12.get("Mode");
                           if (var13 != null) {
                              var14 = var13.getAsString();
                              break label53;
                           }
                        }
                     }

                     var14 = null;
                  }

                  label47: {
                     if (!Intrinsics.areEqual(var14, "GPS")) {
                        String var16 = null;
                        label44: {
                           if (store != null) {
                              JsonElement var15 = store.get("Category");
                              if (var15 != null) {
                                 var16 = var15.getAsString();
                                 break label44;
                              }
                           }

                           var16 = null;
                        }

                        if (!Intrinsics.areEqual(var16, "CRUISE")) {
                           var17 = false;
                           break label47;
                        }
                     }

                     var17 = true;
                  }

                  if (var17) {
                     var18 = true;
                     break;
                  }
               }
            }

            return var18;
         }
      }
   }

   @JvmStatic
   public static final int radarRange(@NotNull Player player, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
      if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) == null) {
         return 0;
      } else {
         VehicleEntity vehicle = var10000;
         if (player.getVehicle() == vehicle && vehicle.getSeatIndex((Entity)player) == 0 && !vehicle.isWreck() && !(vehicle.getHealth() <= 0.0F)) {
            JsonObject var7 = AircraftArmamentManager.definition(vehicle);
            if (var7 != null) {
               JsonObject var8 = var7.getAsJsonObject("Radar");
               if (var8 != null) {
                  JsonObject radar = var8;
                  JsonElement var9 = radar.get("Enabled");
                  if (var9 != null ? !var9.getAsBoolean() : true) {
                     return 0;
                  }

                  JsonElement var10 = radar.get("Range");
                  Integer var4 = var10 != null ? var10.getAsInt() : 500;
                  int it = var4.intValue();
                  int $i$a$_takeIf_AircraftTerminalAccess$radarRange$1 = 0;
                  return ((16 <= it ? it < 5001 : false) ? var4 : null) != null ? (16 <= it ? it < 5001 : false) ? var4 : null : 0;
               }
            }

            return 0;
         } else {
            return 0;
         }
      }
   }
}
