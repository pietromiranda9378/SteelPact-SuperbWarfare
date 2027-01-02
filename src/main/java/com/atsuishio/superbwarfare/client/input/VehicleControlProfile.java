package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum VehicleControlProfile {
   LAND,
   PLANE,
   HELICOPTER,
   DRONE;

   @NotNull
   public static final VehicleControlProfile.Companion Companion = new VehicleControlProfile.Companion(null);
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   @NotNull
   public static EnumEntries<VehicleControlProfile> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final VehicleControlProfile[] $values() {
      return new VehicleControlProfile[]{LAND, PLANE, HELICOPTER, DRONE};
   }

   @JvmStatic
   @Nullable
   public static final VehicleControlProfile resolve(@NotNull Player player) {
      return Companion.resolve(player);
   }

   @JvmStatic
   @NotNull
   public static final VehicleControlProfile classify(@Nullable VehicleType type, boolean fixedWing) {
      return Companion.classify(type, fixedWing);
   }

   @JvmStatic
   public static final boolean controlsLinkedDrone(@NotNull Player player) {
      return Companion.controlsLinkedDrone(player);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final VehicleControlProfile resolve(@NotNull Player player) {
         Intrinsics.checkNotNullParameter(player, "player");
         if (player.isAlive() && !player.isSpectator()) {
            Entity var3 = player.getVehicle();
            VehicleEntity vehicle = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
            if (vehicle == null || vehicle.getSeatIndex((Entity)player) != 0) {
               return this.controlsLinkedDrone(player) ? VehicleControlProfile.DRONE : null;
            } else {
               return !vehicle.isRemoved() && !vehicle.isWreck() ? this.classify(vehicle.getVehicleType(), vehicle.isFixedWingFlightVehicle()) : null;
            }
         } else {
            return null;
         }
      }

      @JvmStatic
      @NotNull
      public final VehicleControlProfile classify(@Nullable VehicleType type, boolean fixedWing) {
         return !fixedWing && type != VehicleType.AIRPLANE
            ? (
               type == VehicleType.HELICOPTER
                  ? VehicleControlProfile.HELICOPTER
                  : (type == VehicleType.DRONE ? VehicleControlProfile.DRONE : VehicleControlProfile.LAND)
            )
            : VehicleControlProfile.PLANE;
      }

      @JvmStatic
      public final boolean controlsLinkedDrone(@NotNull Player player) {
         Intrinsics.checkNotNullParameter(player, "player");
         ItemStack stack = player.getMainHandItem();
         if (!stack.is((Item)ModItems.MONITOR.get())) {
            return false;
         } else {
            CompoundTag var10000 = stack.getTag();
            if (var10000 == null) {
               return false;
            } else {
               CompoundTag tag = var10000;
               if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
                  Level var5 = player.level();
                  Intrinsics.checkNotNullExpressionValue(var5, "level(...)");
                  String var10001 = tag.getString("LinkedDrone");
                  Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
                  DroneEntity var6 = EntityFindUtil.findDrone(var5, var10001);
                  if (var6 == null) {
                     return false;
                  } else {
                     DroneEntity drone = var6;
                     return !drone.isRemoved() && !drone.isWreck();
                  }
               } else {
                  return false;
               }
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
