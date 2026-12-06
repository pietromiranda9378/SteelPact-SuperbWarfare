package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Iterator;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutSnapshots {
   @NotNull
   public static final AircraftLoadoutSnapshots INSTANCE = new AircraftLoadoutSnapshots();
   @NotNull
   public static final String KEY = "BvpAircraftReloadSnapshots";
   public static final int MAX_SNAPSHOTS = 32;

   private AircraftLoadoutSnapshots() {
   }

   private final CompoundTag all(ServerPlayer player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains("BvpAircraftReloadSnapshots", 10)) {
         root.put("BvpAircraftReloadSnapshots", (Tag)(new CompoundTag()));
      }

      CompoundTag var10000 = root.getCompound("BvpAircraftReloadSnapshots");
      Intrinsics.checkNotNullExpressionValue(var10000, "getCompound(...)");
      return var10000;
   }

   public final void record(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle, @NotNull CompoundTag equipment) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(equipment, "equipment");
      CompoundTag all = this.all(player);
      String var10000 = vehicle.getUUID().toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String key = var10000;
      all.remove(key);

      while (all.getAllKeys().size() >= 32) {
         Set var26 = all.getAllKeys();
         Intrinsics.checkNotNullExpressionValue(var26, "getAllKeys(...)");
         Iterable $this$minByOrNull$iv = var26;
         int $i$f$minByOrNull = 0;
         Iterator iterator$iv = $this$minByOrNull$iv.iterator();
         if (!iterator$iv.hasNext()) {
            var10000 = null;
         } else {
            Object minElem$iv = iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               var10000 = (String)minElem$iv;
            } else {
               String it = (String)minElem$iv;
               int $i$a$_minByOrNull_AircraftLoadoutSnapshots$record$oldest$1 = 0;
               long minValue$iv = all.getCompound(it).getLong("Time");

               do {
                  Object e$iv = iterator$iv.next();
                  String itx = (String)e$iv;
                  int $i$a$_minByOrNull_AircraftLoadoutSnapshots$record$oldest$1x = 0;
                  long v$iv = all.getCompound(itx).getLong("Time");
                  if (minValue$iv > v$iv) {
                     minElem$iv = e$iv;
                     minValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               var10000 = (String)minElem$iv;
            }
         }

         var10000 = var10000;
         if (var10000 == null) {
            break;
         }

         String oldest = var10000;
         all.remove(oldest);
      }

      CompoundTag var21 = new CompoundTag();
      int $i$a$_also_AircraftLoadoutSnapshots$record$1 = 0;
      var21.putString("Type", String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())));
      var21.putLong("Time", player.serverLevel().getGameTime());
      var21.put("Selections", (Tag)equipment.getCompound("Selections").copy());
      var21.put("Counts", (Tag)equipment.getCompound("Counts").copy());
      Unit var20 = Unit.INSTANCE;
      all.put(key, (Tag)var21);
   }

   @Nullable
   public final CompoundTag snapshot(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      CompoundTag var3 = this.all(player).getCompound(vehicle.getUUID().toString());
      int $i$a$_takeIf_AircraftLoadoutSnapshots$snapshot$1 = 0;
      return !var3.isEmpty() ? var3 : null;
   }

   @NotNull
   public final String restore(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      String name = vehicle.getDisplayName().getString();
      CompoundTag var10000 = this.snapshot(player, vehicle);
      if (var10000 == null) {
         int $i$a$_requireNotNull_AircraftLoadoutSnapshots$restore$saved$1 = 0;
         String var9 = "No saved loadout for this " + name + ": open the pylon menu (loadout editor) and close it once to save one.";
         throw new IllegalArgumentException(var9.toString());
      } else {
         CompoundTag saved = var10000;
         if (!Intrinsics.areEqual(saved.getString("Type"), String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())))) {
            int $i$a$_require_AircraftLoadoutSnapshots$restore$1 = 0;
            String var7 = "The saved loadout belongs to another aircraft type.";
            throw new IllegalArgumentException(var7.toString());
         } else {
            AircraftArmamentManager var10 = AircraftArmamentManager.INSTANCE;
            CompoundTag var10002 = saved.getCompound("Selections");
            Intrinsics.checkNotNullExpressionValue(var10002, "getCompound(...)");
            CompoundTag var10003 = saved.getCompound("Counts");
            Intrinsics.checkNotNullExpressionValue(var10003, "getCompound(...)");
            int stations = var10.adminRestore$superbwarfare(vehicle, var10002, var10003);
            return stations == 0
               ? name + " reset to its clean loadout and refilled."
               : name + " refitted to your last loadout (" + stations + " station" + (stations == 1 ? "" : "s") + ") and refilled.";
         }
      }
   }
}
