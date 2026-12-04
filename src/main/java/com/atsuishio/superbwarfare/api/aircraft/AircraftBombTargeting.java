package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftBombTargeting {
   @NotNull
   public static final AircraftBombTargeting INSTANCE = new AircraftBombTargeting();
   @NotNull
   private static final String LEGACY_KEY = "BvpBombGpsTarget";
   @NotNull
   private static final String KEY = "BvpGpsWaypoints";
   public static final int MAX_SLOTS = 32;

   private AircraftBombTargeting() {
   }

   @JvmStatic
   public static final boolean isGpsStore(@Nullable JsonObject store) {
      if (store == null) {
         return false;
      } else {
         String var2;
         label35: {
            JsonObject var10000 = store.getAsJsonObject("Bomb");
            if (var10000 != null) {
               JsonElement var1 = var10000.get("Mode");
               if (var1 != null) {
                  var2 = var1.getAsString();
                  break label35;
               }
            }

            var2 = null;
         }

         if (Intrinsics.areEqual(var2, "GPS")) {
            return true;
         } else {
            JsonElement var3 = store.get("Category");
            return Intrinsics.areEqual(var3 != null ? var3.getAsString() : null, "CRUISE") && store.has("Flight") && !store.has("Guidance");
         }
      }
   }

   @JvmStatic
   public static final int gpsCapacity(@NotNull Entity aircraft) {
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return 0;
      } else {
         VehicleEntity vehicle = var10000;
         JsonObject var7 = AircraftArmamentManager.definition(vehicle);
         if (var7 == null) {
            return 0;
         } else {
            JsonObject definition = var7;
            int total = 0;

            for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
               JsonElement var8 = mount.get("Id");
               if (var8 != null) {
                  String var9 = var8.getAsString();
                  if (var9 != null) {
                     String id = var9;
                     if (isGpsStore(AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, id))) {
                        total += AircraftArmamentManager.INSTANCE.mountRemaining$superbwarfare(vehicle, id);
                     }
                  }
               }
            }

            return RangesKt.coerceIn(total, 0, 32);
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final List<BlockPos> gpsSlots(@NotNull Entity aircraft) {
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return CollectionsKt.emptyList();
      } else {
         VehicleEntity vehicle = var10000;
         List stored = INSTANCE.read(vehicle);
         int size = Math.max(gpsCapacity(vehicle), 0);
         ArrayList var4 = new ArrayList(size);

         for (int var5 = 0; var5 < size; var5++) {
            int $i$a$_List_AircraftBombTargeting$gpsSlots$1 = 0;
            var4.add((BlockPos)CollectionsKt.getOrNull(stored, var5));
         }

         return var4;
      }
   }

   @JvmStatic
   public static final boolean setGpsTarget(@NotNull ServerPlayer player, @NotNull Entity aircraft, int slot, @NotNull BlockPos target) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(target, "target");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (INSTANCE.operator(player, vehicle) && AircraftArmamentManager.definition(vehicle) != null) {
            int slots = player.serverLevel().getMinBuildHeight();
            int var6 = player.serverLevel().getMaxBuildHeight();
            int var7 = target.getY();
            if ((slots <= var7 ? var7 < var6 : false) && Math.abs(target.getX()) <= 30000000 && Math.abs(target.getZ()) <= 30000000) {
               if (0 <= slot ? slot >= Math.max(1, gpsCapacity(vehicle)) : true) {
                  return false;
               }

               List slotsx = CollectionsKt.toMutableList(INSTANCE.read(vehicle));

               while (slotsx.size() <= slot) {
                  slotsx.add(null);
               }

               slotsx.set(slot, target);
               INSTANCE.write(vehicle, slotsx);
               return true;
            }
         }

         return false;
      }
   }

   @JvmStatic
   public static final void setDiagnosticGpsTarget(@NotNull VehicleEntity aircraft, @NotNull BlockPos target) {
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(target, "target");
      if (!Boolean.getBoolean("bvp.diagnostics.scenarios")) {
         String var2 = "Check failed.";
         throw new IllegalStateException(var2.toString());
      } else {
         INSTANCE.write(aircraft, CollectionsKt.listOf(target));
      }
   }

   @JvmStatic
   public static final boolean setGpsTarget(@NotNull ServerPlayer player, @NotNull Entity aircraft, @NotNull BlockPos target) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      Intrinsics.checkNotNullParameter(target, "target");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return false;
      } else {
         int var12 = 0;
         VehicleEntity vehicle = var10000;
         List $this$indexOfFirst$iv = gpsSlots(vehicle);
         int $i$f$indexOfFirst = 0;
         int index$iv = 0;
         Iterator var8 = $this$indexOfFirst$iv.iterator();

         while (true) {
            if (!var8.hasNext()) {
               var12 = -1;
               break;
            }

            Object item$iv = var8.next();
            BlockPos it = (BlockPos)item$iv;
            int $i$a$_indexOfFirst_AircraftBombTargeting$setGpsTarget$free$1 = 0;
            if (it == null) {
               var12 = index$iv;
               break;
            }

            index$iv++;
         }

         int free = var12;
         return setGpsTarget(player, aircraft, free >= 0 ? free : 0, target);
      }
   }

   @JvmStatic
   public static final boolean clearGpsTarget(@NotNull ServerPlayer player, @NotNull Entity aircraft, int slot) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (!INSTANCE.operator(player, vehicle)) {
            return false;
         } else {
            List slots = CollectionsKt.toMutableList(INSTANCE.read(vehicle));
            if (0 <= slot ? slot >= slots.size() : true) {
               return false;
            } else {
               slots.set(slot, null);
               INSTANCE.write(vehicle, slots);
               return true;
            }
         }
      }
   }

   @JvmStatic
   public static final boolean clearGpsTarget(@NotNull ServerPlayer player, @NotNull Entity aircraft) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(aircraft, "aircraft");
      VehicleEntity var10000 = aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null;
      if ((aircraft instanceof VehicleEntity ? (VehicleEntity)aircraft : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (!INSTANCE.operator(player, vehicle)) {
            return false;
         } else {
            INSTANCE.write(vehicle, CollectionsKt.emptyList());
            return true;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 gpsTarget(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Iterable $this$firstOrNull$iv = CollectionsKt.take(INSTANCE.read(vehicle), gpsCapacity(vehicle));
      int $i$f$firstOrNull = 0;
      Iterator var3 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var3.hasNext()) {
            Object element$iv = var3.next();
            BlockPos it = (BlockPos)element$iv;
            int $i$a$_firstOrNull_AircraftBombTargeting$gpsTarget$1 = 0;
            if (it == null) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      return (BlockPos)var10000 != null ? ((BlockPos)var10000).getCenter() : null;
   }

   @JvmStatic
   @Nullable
   public static final Vec3 gpsTargetWithin(@NotNull VehicleEntity vehicle, @NotNull Vec3 origin, double range) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Level level = vehicle.level();
      Iterator var5 = CollectionsKt.take(INSTANCE.read(vehicle), gpsCapacity(vehicle)).iterator();

      Vec3 var15;
      while (true) {
         if (!var5.hasNext()) {
            var15 = null;
            break;
         }

         label51: {
            BlockPos pos = (BlockPos)var5.next();
            int $i$a$_firstNotNullOfOrNull_AircraftBombTargeting$gpsTargetWithin$1 = 0;
            if (pos != null) {
               int $i$a$_takeIf_AircraftBombTargeting$gpsTargetWithin$1$1 = 0;
               BlockPos var10000 = pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight() ? pos : null;
               if (var10000 != null) {
                  var15 = var10000.getCenter();
                  if (var15 != null) {
                     Vec3 it = var15;
                     int $i$a$_takeIf_AircraftBombTargeting$gpsTargetWithin$1$2 = 0;
                     var15 = Math.abs(it.x) <= 2.99999E7 && Math.abs(it.z) <= 2.99999E7 && it.subtract(origin).horizontalDistance() <= range + 1.0 ? it : null;
                     break label51;
                  }
               }
            }

            var15 = null;
         }

         Vec3 var12 = var15;
         if (var12 != null) {
            var15 = var12;
            break;
         }
      }

      return var15;
   }

   @JvmStatic
   @NotNull
   public static final List<BlockPos> storedWaypoints$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return INSTANCE.read(vehicle);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 usedWaypoint(@NotNull List<? extends BlockPos> before, @NotNull List<? extends BlockPos> after) {
      Intrinsics.checkNotNullParameter(before, "before");
      Intrinsics.checkNotNullParameter(after, "after");
      Iterable $this$firstOrNull$iv = (Iterable)CollectionsKt.getIndices(before);
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (!var4.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var4.next();
         int it = ((Number)element$iv).intValue();
         int $i$a$_firstOrNull_AircraftBombTargeting$usedWaypoint$1 = 0;
         if (before.get(it) != null && !Intrinsics.areEqual(before.get(it), CollectionsKt.getOrNull(after, it))) {
            var10000 = (Vec3)element$iv;
            break;
         }
      }

      var10000 = (Integer)var10000;
      if ((Integer)var10000 != null) {
         $i$f$firstOrNull = ((Number)var10000).intValue();
         int $i$a$_let_AircraftBombTargeting$usedWaypoint$2 = 0;
         BlockPos var11 = (BlockPos)before.get($i$f$firstOrNull);
         var10000 = var11 != null ? var11.getCenter() : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   @JvmStatic
   public static final void consumeGpsTarget(@NotNull VehicleEntity vehicle, @Nullable Vec3 used) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (used != null) {
         List slots = CollectionsKt.toMutableList(INSTANCE.read(vehicle));
         int $i$f$indexOfFirst = 0;
         int index$iv = 0;
         Iterator var7 = slots.iterator();

         int var10000;
         while (true) {
            if (!var7.hasNext()) {
               var10000 = -1;
               break;
            }

            Object item$iv = var7.next();
            BlockPos it = (BlockPos)item$iv;
            int $i$a$_indexOfFirst_AircraftBombTargeting$consumeGpsTarget$index$1 = 0;
            if (it != null && Intrinsics.areEqual(it.getCenter(), used)) {
               var10000 = index$iv;
               break;
            }

            index$iv++;
         }

         int index = var10000;
         if (index >= 0) {
            slots.remove(index);
            INSTANCE.write(vehicle, slots);
         }
      }
   }

   private final boolean operator(ServerPlayer player, VehicleEntity vehicle) {
      return player.getVehicle() == vehicle
         && vehicle.getSeatIndex((Entity)player) == 0
         && player.level() == vehicle.level()
         && player.isAlive()
         && !player.isSpectator()
         && vehicle.isAlive()
         && !vehicle.isWreck();
   }

   private final List<BlockPos> read(VehicleEntity vehicle) {
      CompoundTag data = vehicle.getPersistentData();
      if (data.contains("BvpBombGpsTarget")) {
         BlockPos legacy = BlockPos.of(data.getLong("BvpBombGpsTarget"));
         data.remove("BvpBombGpsTarget");
         Collection var10002 = CollectionsKt.listOf(legacy);
         Intrinsics.checkNotNull(data);
         this.write(vehicle, CollectionsKt.plus(var10002, CollectionsKt.drop(this.readList(data), 1)));
      }

      Intrinsics.checkNotNull(data);
      return this.readList(data);
   }

   private final List<BlockPos> readList(CompoundTag data) {
      if (!data.contains("BvpGpsWaypoints", 9)) {
         return CollectionsKt.emptyList();
      } else {
         ListTag list = data.getList("BvpGpsWaypoints", 10);
         int var3 = Math.min(list.size(), 32);
         ArrayList var4 = new ArrayList(var3);

         for (int var5 = 0; var5 < var3; var5++) {
            int $i$a$_List_AircraftBombTargeting$readList$1 = 0;
            CompoundTag entry = list.getCompound(var5);
            var4.add(entry.contains("Pos", 4) ? BlockPos.of(entry.getLong("Pos")) : null);
         }

         return var4;
      }
   }

   private final void write(VehicleEntity vehicle, List<? extends BlockPos> slots) {
      List var10000;
      label39: {
         List $this$dropLastWhile$iv = CollectionsKt.take(slots, 32);
         int $i$f$dropLastWhile = 0;
         if (!$this$dropLastWhile$iv.isEmpty()) {
            ListIterator iterator$iv = $this$dropLastWhile$iv.listIterator($this$dropLastWhile$iv.size());

            while (iterator$iv.hasPrevious()) {
               BlockPos it = (BlockPos)iterator$iv.previous();
               int $i$a$_dropLastWhile_AircraftBombTargeting$write$trimmed$1 = 0;
               if (it != null) {
                  var10000 = CollectionsKt.take($this$dropLastWhile$iv, iterator$iv.nextIndex() + 1);
                  break label39;
               }
            }
         }

         var10000 = CollectionsKt.emptyList();
      }

      List trimmed = var10000;
      if (trimmed.isEmpty()) {
         vehicle.getPersistentData().remove("BvpGpsWaypoints");
      } else {
         ListTag list = new ListTag();

         for (BlockPos pos : (java.util.List<BlockPos>)(trimmed)) {
            CompoundTag var14 = new CompoundTag();
            int $i$a$_also_AircraftBombTargeting$write$1 = 0;
            if (pos != null) {
               var14.putLong("Pos", pos.asLong());
            }

            list.add(var14);
         }

         vehicle.getPersistentData().put("BvpGpsWaypoints", (Tag)list);
      }
   }
}
