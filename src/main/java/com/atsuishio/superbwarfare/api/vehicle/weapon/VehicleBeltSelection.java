package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionResult;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class VehicleBeltSelection {
   @NotNull
   public static final VehicleBeltSelection INSTANCE = new VehicleBeltSelection();
   @NotNull
   public static final String SECONDARY_TAG = "SecondaryAmmoType";
   @NotNull
   private static final String SAVED_TAG = "SbwBeltChoices";
   public static final double STOPPED_SPEED = 0.05;
   @NotNull
   private static final WeakHashMap<ServerPlayer, String> lastSeat = new WeakHashMap<>();

   private VehicleBeltSelection() {
   }

   @JvmStatic
   @NotNull
   public static final List<VehicleBeltSelection.Belt> belts(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      List consumers = data.get(GunProp.AMMO_CONSUMER);
      Iterable $this$mapIndexedNotNull$iv = consumers;
      int $i$f$mapIndexedNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapIndexedNotNullTo = 0;
      int $i$f$forEachIndexed = 0;
      int index$iv$iv$iv = 0;

      for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
         int var13 = index$iv$iv$iv++;
         if (var13 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$iv = 0;
         AmmoConsumer consumer = (AmmoConsumer)item$iv$iv$iv;
         int $i$a$_mapIndexedNotNull_VehicleBeltSelection$belts$belted$1 = 0;
         VehicleBeltSelection.Belt var33 = INSTANCE.belt(var13, consumer);
         if (var33 != null) {
            Object it$iv$iv = var33;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      List belted = (List)destination$iv$iv;
      if (!belted.isEmpty()) {
         return belted;
      } else {
         String var34 = data.getDefault().getName();
         if (var34 != null) {
            String $i$f$map = var34;
            $i$f$mapIndexedNotNullTo = 0;
            var34 = !StringsKt.isBlank($i$f$map) ? $i$f$map : null;
         } else {
            var34 = null;
         }

         String fallback = var34;
         Iterable $this$map$iv = consumers;
         int $i$f$map = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            label58: {
               AmmoConsumer var30 = (AmmoConsumer)item$iv$iv;
               int $i$a$_map_VehicleBeltSelection$belts$1 = 0;
               JsonObject var36 = var30.getOverride();
               if (var36 != null) {
                  JsonElement var37 = var36.get("Name");
                  if (var37 != null) {
                     JsonElement var32 = var37;
                     int $i$a$_takeIf_VehicleBeltSelection$belts$1$1 = 0;
                     JsonElement var38 = var32.isJsonPrimitive() ? var32 : null;
                     if (var38 != null) {
                        var34 = var38.getAsString();
                        break label58;
                     }
                  }
               }

               var34 = null;
            }

            destination$iv$ivx.add(var34);
         }

         return singleShells((List<String>)destination$iv$ivx, fallback);
      }
   }

   @JvmStatic
   @NotNull
   public static final List<VehicleBeltSelection.Belt> singleShells(@NotNull List<String> names, @Nullable String fallback) {
      Intrinsics.checkNotNullParameter(names, "names");
      if (names.size() < 2) {
         return CollectionsKt.emptyList();
      } else {
         Iterable $this$mapIndexed$iv = names;
         int $i$f$mapIndexed = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int item$iv$ivx = index$iv$iv++;
            if (item$iv$ivx < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String var10000;
            label66: {
               String n = (String)item$iv$iv;
               int $i$a$_mapIndexed_VehicleBeltSelection$singleShells$base$1 = 0;
               if (n != null) {
                  int $i$a$_takeIf_VehicleBeltSelection$singleShells$base$1$1 = 0;
                  var10000 = !StringsKt.isBlank(n) ? n : null;
                  if (var10000 != null) {
                     break label66;
                  }
               }

               var10000 = fallback;
               if (fallback == null) {
                  var10000 = "Ammo " + (item$iv$ivx + 1);
               }
            }

            destination$iv$iv.add(var10000);
         }

         List base = (List)destination$iv$iv;
         Iterable $this$groupingBy$iv = base;
         int $i$f$groupingBy = 0;
         Map $this$filterValues$iv = GroupingKt.eachCount(new VehicleBeltSelection$singleShells$$inlined$groupingBy$1($this$groupingBy$iv));
         $i$f$groupingBy = 0;
         LinkedHashMap result$iv = new LinkedHashMap();

         for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$filterValues$iv.entrySet()) {
            int it = ((Number)entry$iv.getValue()).intValue();
            int $i$a$_filterValues_VehicleBeltSelection$singleShells$repeated$2 = 0;
            if (it > 1) {
               result$iv.put(entry$iv.getKey(), entry$iv.getValue());
            }
         }

         Set repeated = result$iv.keySet();
         Iterable $this$mapIndexed$ivx = base;
         $i$f$groupingBy = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$ivx, 10));
         index$iv$iv = 0;
         int index$iv$ivx = 0;

         for (Object item$iv$iv : $this$mapIndexed$ivx) {
            int var35 = index$iv$ivx++;
            if (var35 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String nx = (String)item$iv$iv;
            int $i$a$_mapIndexed_VehicleBeltSelection$singleShells$1 = 0;
            String name = repeated.contains(nx) ? nx + " #" + (var35 + 1) : nx;
            destination$iv$ivx.add(new VehicleBeltSelection.Belt(var35, name, CollectionsKt.listOf(new VehicleBeltSelection.BeltRound(1, nx, "INHERIT"))));
         }

         return (List<VehicleBeltSelection.Belt>)destination$iv$ivx;
      }
   }

   private final VehicleBeltSelection.Belt belt(int index, AmmoConsumer consumer) {
      JsonObject var10000 = consumer.getOverride();
      if (var10000 == null) {
         return null;
      } else {
         JsonObject override = var10000;
         var10000 = override.getAsJsonObject("ProjectileBelt");
         if (var10000 == null) {
            return null;
         } else {
            String var35 = null;
            JsonObject belt = var10000;
            JsonArray var26 = belt.getAsJsonArray("Rounds");
            List var32;
            if (var26 != null) {
               Iterable $this$mapNotNull$iv = (Iterable)var26;
               int $i$f$mapNotNull = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$mapNotNullTo = 0;
               int $i$f$forEach = 0;

               for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                  int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                  JsonElement e = (JsonElement)element$iv$iv$iv;
                  int $i$a$_mapNotNull_VehicleBeltSelection$belt$rounds$1 = 0;
                  var10000 = e instanceof JsonObject ? (JsonObject)e : null;
                  VehicleBeltSelection.BeltRound var28;
                  if ((e instanceof JsonObject ? (JsonObject)e : null) == null) {
                     var28 = null;
                  } else {
                     String var30 = null;
                     JsonObject r;
                     label102: {
                        r = var10000;
                        JsonElement var29 = r.get("DisplayLabel");
                        if (var29 != null) {
                           var30 = var29.getAsString();
                           if (var30 != null) {
                              break label102;
                           }
                        }

                        JsonElement var31 = r.get("Round");
                        var30 = var31 != null ? var31.getAsString() : null;
                        if (var30 == null) {
                           var30 = "?";
                        }
                     }

                     String label;
                     int var37;
                     String var38;
                     label76: {
                        label = var30;
                        // allocated below
                        JsonElement var10002 = r.get("Shots");
                        var37 = var10002 != null ? var10002.getAsInt() : 1;
                        JsonElement var10004 = r.get("Tracer");
                        if (var10004 != null) {
                           var38 = var10004.getAsString();
                           if (var38 != null) {
                              break label76;
                           }
                        }

                        var38 = "INHERIT";
                     }

                     var28 = new VehicleBeltSelection.BeltRound(var37, label, var38);
                  }

                  if (var28 != null) {
                     Object it$iv$iv = var28;
                     int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                     destination$iv$iv.add(it$iv$iv);
                  }
               }

               var32 = (List)destination$iv$iv;
            } else {
               var32 = CollectionsKt.emptyList();
            }

            List rounds;
            label103: {
               rounds = var32;
               JsonElement var33 = belt.get("Name");
               if (var33 != null) {
                  String var34 = var33.getAsString();
                  if (var34 != null) {
                     String $this$mapNotNullTo$iv$iv = var34;
                     int $i$a$_takeIf_VehicleBeltSelection$belt$name$1 = 0;
                     var35 = !StringsKt.isBlank($this$mapNotNullTo$iv$iv) ? $this$mapNotNullTo$iv$iv : null;
                     if (var35 != null) {
                        break label103;
                     }
                  }
               }

               JsonElement var36 = override.get("Name");
               var35 = var36 != null ? var36.getAsString() : null;
               if (var35 == null) {
                  var35 = "Belt " + (index + 1);
               }
            }

            String name = var35;
            return new VehicleBeltSelection.Belt(index, name, rounds);
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final String sequenceText(@NotNull List<VehicleBeltSelection.BeltRound> rounds) {
      Intrinsics.checkNotNullParameter(rounds, "rounds");
      return CollectionsKt.joinToString$default(rounds, ", ", null, null, 0, null, VehicleBeltSelection::sequenceText$lambda$11, 30, null);
   }

   @JvmStatic
   public static final boolean traced(@NotNull String tracer) {
      Intrinsics.checkNotNullParameter(tracer, "tracer");
      String[] var1 = new String[]{"NONE", "SUPPRESS", "INHERIT"};
      return !SetsKt.setOf(var1).contains(tracer);
   }

   @JvmStatic
   public static final boolean canEdit(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return stopped(vehicle.onGround(), vehicle.getDeltaMovement().x, vehicle.getDeltaMovement().y, vehicle.getDeltaMovement().z);
   }

   @JvmStatic
   public static final boolean stopped(boolean onGround, double dx, double dy, double dz) {
      return onGround && dx * dx + dz * dz <= 0.0025000000000000005 && Math.abs(dy) <= 0.2;
   }

   @JvmStatic
   @NotNull
   public static final List<String> beltGuns(@NotNull VehicleEntity vehicle, int seat) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Iterable $this$filter$iv = vehicle.getWeaponIds(seat);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         String name = (String)element$iv$iv;
         int $i$a$_filter_VehicleBeltSelection$beltGuns$1 = 0;
         GunData var10000 = vehicle.getGunData(name);
         boolean var13;
         if (var10000 != null) {
            GunData it = var10000;
            int $i$a$_let_VehicleBeltSelection$beltGuns$1$1 = 0;
            var13 = !belts(it).isEmpty();
         } else {
            var13 = false;
         }

         if (var13) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return (List<String>)destination$iv$iv;
   }

   @JvmStatic
   public static final int secondary(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.data().contains("SecondaryAmmoType") ? data.data().getInt("SecondaryAmmoType") : -1;
   }

   @JvmStatic
   public static final boolean configured(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return VehicleBeltSetupState.configured(data.data());
   }

   @JvmStatic
   @Nullable
   public static final Integer swapTarget(int selected, int secondary, int size) {
      return (0 <= secondary ? secondary < size : false) && secondary != selected ? secondary : null;
   }

   @JvmStatic
   public static final boolean swap(@NotNull VehicleEntity vehicle, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      int size = data.get(GunProp.AMMO_CONSUMER).size();
      int selected = data.selectedAmmoType.get();
      Integer var10000 = swapTarget(selected, secondary(data), size);
      if (var10000 != null) {
         int target = var10000;
         ReloadTransitionResult transition = data.changeAmmoConsumerWithResult(target, vehicle.getAmmoSupplier(), vehicle.vehicleReloadTransitionPolicy());
         if (Intrinsics.areEqual(transition.getPreviousAmmoConsumerIndex(), transition.getSelectedAmmoConsumerIndex())) {
            return false;
         } else {
            data.data().putInt("SecondaryAmmoType", selected);
            return true;
         }
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final boolean select(@NotNull ServerPlayer player, @NotNull String weapon, int primary, int secondary, boolean save) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      Entity data = player.getVehicle();
      VehicleEntity var10000 = data instanceof VehicleEntity ? (VehicleEntity)data : null;
      if ((data instanceof VehicleEntity ? (VehicleEntity)data : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         int seat = vehicle.getSeatIndex((Entity)player);
         if (canEdit(vehicle) && vehicle.getWeaponIds(seat).contains(weapon)) {
            GunData var20 = vehicle.getGunData(weapon);
            if (var20 == null) {
               return false;
            } else {
               GunData datax = var20;
               Iterable $this$map$iv = belts(datax);
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)item$iv$iv;
                  int $i$a$_map_VehicleBeltSelection$select$indices$1 = 0;
                  destination$iv$iv.add(it.getIndex());
               }

               Set indices = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
               if (indices.contains(primary) && (secondary == -1 || indices.contains(secondary))) {
                  INSTANCE.apply(vehicle, weapon, primary, secondary);
                  if (save) {
                     INSTANCE.save((Player)player, vehicle, seat, weapon, belts(datax));
                  }

                  return true;
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }
   }

   private final void apply(VehicleEntity vehicle, String weapon, int primary, int secondary) {
      vehicle.modifyGunData(weapon, _a0 -> VehicleBeltSelection.apply$lambda$15(primary, vehicle, secondary, _a0));
   }

   @JvmStatic
   @NotNull
   public static final String saveKey(@NotNull String vehicleType, int seat, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(vehicleType, "vehicleType");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      return vehicleType + "|" + seat + "|" + weapon;
   }

   private final String vehicleType(VehicleEntity vehicle) {
      return String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()));
   }

   private final CompoundTag savedRoot(Player player) {
      CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
      player.getPersistentData().put("PlayerPersisted", (Tag)persisted);
      if (!persisted.contains("SbwBeltChoices")) {
         persisted.put("SbwBeltChoices", (Tag)(new CompoundTag()));
      }

      CompoundTag var10000 = persisted.getCompound("SbwBeltChoices");
      Intrinsics.checkNotNullExpressionValue(var10000, "getCompound(...)");
      return var10000;
   }

   private final void save(Player player, VehicleEntity vehicle, int seat, String weapon, List<VehicleBeltSelection.Belt> belts) {
      GunData var10000 = vehicle.getGunData(weapon);
      if (var10000 != null) {
         GunData data = var10000;
         CompoundTag tag = new CompoundTag();
         Iterable $this$firstOrNull$iv = belts;
         int $i$f$firstOrNull = 0;
         Iterator var10 = $this$firstOrNull$iv.iterator();

         while (true) {
            if (var10.hasNext()) {
               Object element$iv = var10.next();
               VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)element$iv;
               int $i$a$_firstOrNull_VehicleBeltSelection$save$1 = 0;
               if (it.getIndex() != data.selectedAmmoType.get()) {
                  continue;
               }

               var10000 = (GunData)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         VehicleBeltSelection.Belt var25 = (VehicleBeltSelection.Belt)var10000;
         if ((VehicleBeltSelection.Belt)var10000 != null) {
            VehicleBeltSelection.Belt it = var25;
            int $i$a$_let_VehicleBeltSelection$save$2 = 0;
            tag.putString("Primary", it.getName());
         }

         $this$firstOrNull$iv = belts;
         $i$f$firstOrNull = 0;
         var10 = $this$firstOrNull$iv.iterator();

         while (true) {
            if (var10.hasNext()) {
               Object element$iv = var10.next();
               VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)element$iv;
               int $i$a$_firstOrNull_VehicleBeltSelection$save$3 = 0;
               if (it.getIndex() != secondary(data)) {
                  continue;
               }

               var10000 = (GunData)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         VehicleBeltSelection.Belt var27 = (VehicleBeltSelection.Belt)var10000;
         if ((VehicleBeltSelection.Belt)var10000 != null) {
            VehicleBeltSelection.Belt it = var27;
            int $i$a$_let_VehicleBeltSelection$save$4 = 0;
            tag.putString("Secondary", it.getName());
         }

         this.savedRoot(player).put(saveKey(this.vehicleType(vehicle), seat, weapon), (Tag)tag);
      }
   }

   private final void applySaved(ServerPlayer player, VehicleEntity vehicle, int seat) {
      CompoundTag root = this.savedRoot((Player)player);

      for (String weapon : vehicle.getWeaponIds(seat)) {
         CompoundTag tag = root.getCompound(saveKey(this.vehicleType(vehicle), seat, weapon));
         if (!tag.isEmpty()) {
            GunData var10000 = vehicle.getGunData(weapon);
            if (var10000 != null) {
               GunData data = var10000;
               List belts = belts(data);
               Iterable $this$firstOrNull$iv = belts;
               int $i$f$firstOrNull = 0;
               Iterator $i$f$firstOrNullx = $this$firstOrNull$iv.iterator();

               while (true) {
                  if ($i$f$firstOrNullx.hasNext()) {
                     Object element$iv = $i$f$firstOrNullx.next();
                     VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)element$iv;
                     int $i$a$_firstOrNull_VehicleBeltSelection$applySaved$primary$1 = 0;
                     if (!Intrinsics.areEqual(it.getName(), tag.getString("Primary"))) {
                        continue;
                     }

                     var10000 = (GunData)element$iv;
                     break;
                  }

                  var10000 = null;
                  break;
               }

               VehicleBeltSelection.Belt var25 = (VehicleBeltSelection.Belt)var10000;
               if ((VehicleBeltSelection.Belt)var10000 != null) {
                  int primary = var25.getIndex();
                  Iterable var19 = belts;
                  boolean var20 = false;
                  Iterator var21 = var19.iterator();

                  while (true) {
                     if (var21.hasNext()) {
                        Object element$iv = var21.next();
                        VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)element$iv;
                        int $i$a$_firstOrNull_VehicleBeltSelection$applySaved$secondary$1 = 0;
                        if (!Intrinsics.areEqual(it.getName(), tag.getString("Secondary"))) {
                           continue;
                        }

                        var10000 = (GunData)element$iv;
                        break;
                     }

                     var10000 = null;
                     break;
                  }

                  int secondary = (VehicleBeltSelection.Belt)var10000 != null ? ((VehicleBeltSelection.Belt)var10000).getIndex() : -1;
                  if (primary != data.selectedAmmoType.get() || secondary != secondary(data) || !configured(data)) {
                     this.apply(vehicle, weapon, primary, secondary);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public final void onPlayerTick(@NotNull PlayerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Player seat = event.player;
         ServerPlayer var10000 = seat instanceof ServerPlayer ? (ServerPlayer)seat : null;
         if ((seat instanceof ServerPlayer ? (ServerPlayer)seat : null) != null) {
            ServerPlayer player = var10000;
            if (player.tickCount % 10 == 0) {
               Entity var6 = player.getVehicle();
               VehicleEntity vehicle = var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null;
               int seatx = vehicle != null ? vehicle.getSeatIndex((Entity)player) : -1;
               String key = vehicle != null && seatx >= 0 ? vehicle.getUUID() + "|" + seatx : "";
               if (!Intrinsics.areEqual(lastSeat.put(player, key), key) && vehicle != null && seatx >= 0) {
                  this.applySaved(player, vehicle, seatx);
               }
            }
         }
      }
   }

   private static final CharSequence sequenceText$lambda$11(VehicleBeltSelection.BeltRound it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getShots() + "x " + it.getLabel() + (traced(it.getTracer()) ? " (tracer)" : "");
   }

   private static final void apply$lambda$15(int $primary, VehicleEntity $vehicle, int $secondary, GunData data) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      if (data.selectedAmmoType.get() != $primary) {
         data.changeAmmoConsumerWithResult($primary, $vehicle.getAmmoSupplier(), $vehicle.vehicleReloadTransitionPolicy());
         VehicleReloadAudio.cancel($vehicle, data.vehicleWeaponIdentity, "belt_selected");
      }

      if ($secondary != $primary && $secondary >= 0) {
         data.data().putInt("SecondaryAmmoType", $secondary);
      } else {
         data.data().remove("SecondaryAmmoType");
      }

      if (data.selectedAmmoType.get() == $primary) {
         VehicleBeltSetupState.confirm(data.data());
      }
   }

      public static final class Belt {
      private final int index;
      @NotNull
      private final String name;
      @NotNull
      private final List<VehicleBeltSelection.BeltRound> rounds;

      public Belt(int index, @NotNull String name, @NotNull List<VehicleBeltSelection.BeltRound> rounds) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(rounds, "rounds");
         this.index = index;
         this.name = name;
         this.rounds = rounds;
      }

      public final int getIndex() {
         return this.index;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      @NotNull
      public final List<VehicleBeltSelection.BeltRound> getRounds() {
         return this.rounds;
      }

      public final int component1() {
         return this.index;
      }

      @NotNull
      public final String component2() {
         return this.name;
      }

      @NotNull
      public final List<VehicleBeltSelection.BeltRound> component3() {
         return this.rounds;
      }

      @NotNull
      public final VehicleBeltSelection.Belt copy(int index, @NotNull String name, @NotNull List<VehicleBeltSelection.BeltRound> rounds) {
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(rounds, "rounds");
         return new VehicleBeltSelection.Belt(index, name, rounds);
      }

      // $VF: synthetic method
      public static VehicleBeltSelection.Belt copy$default(VehicleBeltSelection.Belt var0, int var1, String var2, List var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.index;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.name;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.rounds;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Belt(index=" + this.index + ", name=" + this.name + ", rounds=" + this.rounds + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.index);
         result = result * 31 + this.name.hashCode();
         return result * 31 + this.rounds.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleBeltSelection.Belt var2)) {
            return false;
         } else if (this.index != var2.index) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.name, var2.name) ? false : Intrinsics.areEqual(this.rounds, var2.rounds);
         }
      }
   }

      public static final class BeltRound {
      private final int shots;
      @NotNull
      private final String label;
      @NotNull
      private final String tracer;

      public BeltRound(int shots, @NotNull String label, @NotNull String tracer) {
         super();
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(tracer, "tracer");
         this.shots = shots;
         this.label = label;
         this.tracer = tracer;
      }

      public final int getShots() {
         return this.shots;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final String getTracer() {
         return this.tracer;
      }

      public final int component1() {
         return this.shots;
      }

      @NotNull
      public final String component2() {
         return this.label;
      }

      @NotNull
      public final String component3() {
         return this.tracer;
      }

      @NotNull
      public final VehicleBeltSelection.BeltRound copy(int shots, @NotNull String label, @NotNull String tracer) {
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(tracer, "tracer");
         return new VehicleBeltSelection.BeltRound(shots, label, tracer);
      }

      // $VF: synthetic method
      public static VehicleBeltSelection.BeltRound copy$default(VehicleBeltSelection.BeltRound var0, int var1, String var2, String var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.shots;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.label;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.tracer;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "BeltRound(shots=" + this.shots + ", label=" + this.label + ", tracer=" + this.tracer + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.shots);
         result = result * 31 + this.label.hashCode();
         return result * 31 + this.tracer.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleBeltSelection.BeltRound var2)) {
            return false;
         } else if (this.shots != var2.shots) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.label, var2.label) ? false : Intrinsics.areEqual(this.tracer, var2.tracer);
         }
      }
   }
}
