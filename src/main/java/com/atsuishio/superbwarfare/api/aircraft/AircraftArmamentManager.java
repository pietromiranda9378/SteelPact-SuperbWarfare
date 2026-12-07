package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.api.weapon.ShotStatus;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.StringToObject;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleWeaponRuntimeKt;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.atsuishio.superbwarfare.network.message.send.AircraftArmamentRequestMessage;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.MapMaker;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.event.entity.player.PlayerEvent.StopTracking;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.items.wrapper.PlayerOffhandInvWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector4d;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftArmamentManager {
   @NotNull
   public static final AircraftArmamentManager INSTANCE = new AircraftArmamentManager();
   @NotNull
   public static final String EQUIPMENT = "BvpAircraftArmament";
   @NotNull
   private static final String PRESETS = "BvpAircraftPresets";
   @NotNull
   private static final String PAID = "Paid";
   private static final long HOLD_COMMIT_TICKS = 200L;
   @NotNull
   private static final WeakHashMap<ServerPlayer, AircraftArmamentManager.Lease> leases = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<Connection, Long> sequences = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Set<ServerPlayer>> watchers = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<ServerPlayer, LinkedHashMap<UUID, AircraftArmamentManager.VisualReceipt>> farReceipts = new WeakHashMap<>();
   @NotNull
   private static final Map<VehicleEntity, AircraftArmamentManager.GroupCache> groupCache;
   private static long nextEpoch = 1L;
   private static long nextSeekRevision = 1L;
   private static long lastRequestFailureLog;
   private static long lastRequestDropLog;
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> lastJettisonTick = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, AircraftArmamentManager.SelectionMemo> selectionMemo = new WeakHashMap<>();
   @NotNull
   private static final CompoundTag NOTHING_FITTED = new CompoundTag();
   @NotNull
   private static final Map<JsonObject, AircraftArmamentManager.PodChannelMemo> podChannelMemo;
   @NotNull
   private static final String PRESETS_SEEDED = "BvpAircraftPresetsSeeded";
   @NotNull
   private static final Set<String> EDITING;
   @NotNull
   public static final String LASER_POINT = "BvpLaserPoint";
   @NotNull
   public static final String DESIGNATED_AIRCRAFT = "SbwDesignatedAircraft";
   @NotNull
   private static final String HELMET = "HELMET";
   private static final int TRACK_PUBLISH_TICKS = 5;
   private static final double TRACK_PUBLISH_MOVE_SQR = 0.25;

   private AircraftArmamentManager() {
   }

   public final void diagnosticRequest$superbwarfare(
      @NotNull ServerPlayer player,
      @NotNull VehicleEntity vehicle,
      @NotNull String operation,
      @NotNull JsonObject body,
      boolean staleEpoch,
      boolean wrongDimension
   ) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(operation, "operation");
      Intrinsics.checkNotNullParameter(body, "body");
      if (!Boolean.getBoolean("bvp.diagnostics.scenarios")) {
         String var12 = "Check failed.";
         throw new IllegalStateException(var12.toString());
      } else {
         Connection connection = player.connection.connection;
         Long previousSequence = sequences.get(connection);

         try {
            AircraftArmamentRequestMessage var10001;
            UUID var10003 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
            ResourceLocation var9 = wrongDimension ? new ResourceLocation("minecraft:the_nether") : vehicle.level().dimension().location();
            Intrinsics.checkNotNull(var9);
            long var10005;
            if (staleEpoch) {
               var10005 = -1L;
            } else {
               AircraftArmamentManager.Lease var13 = leases.get(player);
               var10005 = var13 != null ? var13.getEpoch() : 0L;
            }

            long var10006 = (previousSequence != null ? previousSequence : 0L) + 1L;
            String var10008 = body.toString();
            Intrinsics.checkNotNullExpressionValue(var10008, "toString(...)");
            var10001 = new AircraftArmamentRequestMessage(var10003, var9, var10005, var10006, operation, var10008);
            handle(player, var10001, body);
         } finally {
            if (previousSequence == null) {
               sequences.remove(connection);
            } else {
               sequences.put(connection, previousSequence);
            }
         }
      }
   }

   // $VF: synthetic method
   public static void diagnosticRequest$superbwarfare$default(
      AircraftArmamentManager var0, ServerPlayer var1, VehicleEntity var2, String var3, JsonObject var4, boolean var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 16) != 0) {
         var5 = false;
      }

      if ((var7 & 32) != 0) {
         var6 = false;
      }

      var0.diagnosticRequest$superbwarfare(var1, var2, var3, var4, var5, var6);
   }

   @JvmStatic
   @Nullable
   public static final JsonObject definition(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var4;
      if (vehicle.level().isClientSide) {
         UUID var10000 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         var4 = AircraftArmamentClient.getState(var10000);
         var4 = var4 != null ? var4.getAsJsonObject("Definition") : null;
      } else {
         var4 = AircraftArmamentRegistry.INSTANCE.getAircraft().get(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()));
         if (var4 != null) {
            JsonObject it = var4;
            int $i$a$_let_AircraftArmamentManager$definition$1 = 0;
            var4 = INSTANCE.fixedWing(vehicle) ? AircraftTargetingPods.INSTANCE.withUniversalStores(it, AircraftArmamentRegistry.INSTANCE.getStores()) : it;
         } else {
            var4 = null;
         }
      }

      return var4;
   }

   private final boolean fixedWing(VehicleEntity vehicle) {
      return vehicle.isFixedWingFlightVehicle() || vehicle.getVehicleType() == VehicleType.AIRPLANE;
   }

   @JvmStatic
   @Nullable
   public static final JsonObject pod(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         JsonObject def = var10000;
         if (vehicle.level().isClientSide) {
            return def.getAsJsonObject("Pod");
         } else {
            JsonObject chosen = INSTANCE.selection(vehicle);
            return AircraftTargetingPods.INSTANCE
               .effective(def, _a0 -> AircraftArmamentManager.pod$lambda$1(chosen, _a0), AircraftArmamentManager::pod$lambda$2, _a0 -> AircraftArmamentManager.pod$lambda$3(vehicle, _a0));
         }
      }
   }

   public final int ecmPodCount$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         return 0;
      } else {
         JsonObject var10000 = definition(vehicle);
         if (var10000 == null) {
            return 0;
         } else {
            JsonObject def = var10000;
            JsonObject chosen = this.selection(vehicle);
            return chosen.size() == 0
               ? 0
               : AircraftEcmPods.INSTANCE
                  .count(
                     def,
                     _a0 -> AircraftArmamentManager.ecmPodCount$lambda$4(chosen, _a0),
                     AircraftArmamentManager::ecmPodCount$lambda$5,
                     _a0 -> AircraftArmamentManager.ecmPodCount$lambda$6(vehicle, _a0)
                  );
         }
      }
   }

   @NotNull
   public final Pair<Integer, Integer> dispenserPodBonuses$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         return TuplesKt.to(0, 0);
      } else {
         JsonObject var10000 = definition(vehicle);
         if (var10000 == null) {
            return TuplesKt.to(0, 0);
         } else {
            JsonObject def = var10000;
            JsonObject chosen = this.selection(vehicle);
            return chosen.size() == 0
               ? TuplesKt.to(0, 0)
               : AircraftEcmPods.INSTANCE
                  .extraCartridges(
                     def,
                     _a0 -> AircraftArmamentManager.dispenserPodBonuses$lambda$7(chosen, _a0),
                     AircraftArmamentManager::dispenserPodBonuses$lambda$8,
                     _a0 -> AircraftArmamentManager.dispenserPodBonuses$lambda$9(vehicle, _a0)
                  );
         }
      }
   }

   @JvmStatic
   public static final double externalFuelLitres(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return 0.0;
      } else {
         JsonObject def = var10000;
         JsonObject chosen = INSTANCE.selection(vehicle);
         return chosen.size() == 0
            ? 0.0
            : AircraftExternalFuelTanks.carriedLitres(
               def,
               _a0 -> AircraftArmamentManager.externalFuelLitres$lambda$10(chosen, _a0),
               AircraftArmamentManager::externalFuelLitres$lambda$11,
               _a0 -> AircraftArmamentManager.externalFuelLitres$lambda$12(vehicle, _a0)
            );
      }
   }

   @NotNull
   public final Pair<String, List<String>> selectJettisonMounts$superbwarfare(
      @NotNull JsonObject definition, @NotNull Map<String, String> selections, @NotNull Function1<? super String, JsonObject> storeLookup
   ) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(storeLookup, "storeLookup");
      ArrayList tanks = new ArrayList();
      ArrayList otherExternal = new ArrayList();

      for (JsonObject mount : this.mounts(definition)) {
         JsonElement var10000 = mount.get("Internal");
         if (var10000 != null ? !var10000.getAsBoolean() : true) {
            String id = mount.get("Id").getAsString();
            String var15 = (String)selections.get(id);
            if (var15 != null) {
               String storeId = var15;
               JsonObject var16 = (JsonObject)storeLookup.invoke(storeId);
               if (var16 != null) {
                  JsonObject store = var16;
                  var10000 = store.get("Category");
                  if (var10000 != null) {
                     JsonElement var12 = var10000;
                     int $i$a$_takeIf_AircraftArmamentManager$selectJettisonMounts$category$1 = 0;
                     var10000 = var12.isJsonPrimitive() && var12.getAsJsonPrimitive().isString() ? var12 : null;
                     if (var10000 != null) {
                        String var19 = var10000.getAsString();
                        if (var19 != null) {
                           String category = var19;
                           if (!Intrinsics.areEqual(category, "GUN_TURRET")) {
                              if (Intrinsics.areEqual(category, "FUEL_TANK")) {
                                 tanks.add(id);
                              } else {
                                 otherExternal.add(id);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return !tanks.isEmpty()
         ? TuplesKt.to("FUEL_TANKS", tanks)
         : (!otherExternal.isEmpty() ? TuplesKt.to("EXTERNAL_STORES", otherExternal) : TuplesKt.to("NONE", CollectionsKt.emptyList()));
   }

   @JvmStatic
   public static final int jettisonStores(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!INSTANCE.pilot(player, vehicle)) {
         return 0;
      } else {
         JsonObject var10000 = definition(vehicle);
         if (var10000 == null) {
            return 0;
         } else {
            JsonObject def = var10000;
            long now = player.serverLevel().getGameTime();
            Long var32 = lastJettisonTick.get(vehicle);
            long prev = var32 != null ? var32 : -4611686018427387904L;
            if (now - prev < 10L) {
               return 0;
            } else {
               JsonObject chosen = INSTANCE.selection(vehicle);
               Set var33 = chosen.entrySet();
               Intrinsics.checkNotNullExpressionValue(var33, "entrySet(...)");
               Iterable $this$associate$iv = var33;
               int $i$f$associate = 0;
               int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
               Map destination$iv$iv = new LinkedHashMap(capacity$iv);
               int $i$f$associateTo = 0;

               for (Object element$iv$iv : $this$associate$iv) {
                  Entry it = (Entry)element$iv$iv;
                  int $i$a$_associate_AircraftArmamentManager$jettisonStores$selMap$1 = 0;
                  Pair var29 = TuplesKt.to(it.getKey(), ((JsonElement)it.getValue()).getAsString());
                  destination$iv$iv.put(var29.getFirst(), var29.getSecond());
               }

               Pair var20 = INSTANCE.selectJettisonMounts$superbwarfare(def, destination$iv$iv, AircraftArmamentManager::jettisonStores$lambda$15);
               String kind = (String)var20.component1();
               List toDrop = (List)var20.component2();
               if (toDrop.isEmpty()) {
                  player.displayClientMessage((Component)Component.literal("No external tanks or stores to jettison."), true);
                  return 0;
               } else {
                  Long var23 = now;
                  lastJettisonTick.put(vehicle, var23);
                  CompoundTag state = INSTANCE.equipment(vehicle);
                  CompoundTag selTag = state.getCompound("Selections");
                  CompoundTag countsTag = state.getCompound("Counts");
                  CompoundTag firedTag = state.getCompound("Fired");
                  CompoundTag paidTag = state.getCompound("Paid");

                  for (String mountId : (java.lang.Iterable<String>)(toDrop)) {
                     selTag.remove(mountId);
                     countsTag.remove(mountId);
                     firedTag.remove(mountId);
                     paidTag.remove(mountId);
                  }

                  state.put("Selections", (Tag)selTag);
                  state.put("Counts", (Tag)countsTag);
                  state.put("Fired", (Tag)firedTag);
                  state.put("Paid", (Tag)paidTag);
                  state.remove("GroupCursor");
                  state.putLong("Revision", state.getLong("Revision") + 1L);
                  selectionMemo.remove(vehicle);
                  if (pod(vehicle) == null) {
                     AircraftArmamentManager.Lease var34 = leases.get(player);
                     if (var34 != null) {
                        var34.setPod(false);
                     }
                  }

                  AircraftMissileLauncher.INSTANCE.clear(vehicle);
                  AircraftRocketPodOrder.INSTANCE.clear(vehicle);
                  selectGuns$default(INSTANCE, vehicle, null, 2, null);
                  vehicle.setChanged();
                  vehicle.level()
                     .playSound(null, vehicle.getX(), vehicle.getY(), vehicle.getZ(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.NEUTRAL, 1.0F, 0.75F);
                  INSTANCE.publish(vehicle);
                  String label = Intrinsics.areEqual(kind, "FUEL_TANKS") ? "drop tank" : "external store";
                  String plural = toDrop.size() == 1 ? "" : "s";
                  player.displayClientMessage((Component)Component.literal("Jettisoned " + toDrop.size() + " " + label + " station" + plural + "."), true);
                  return toDrop.size();
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 resolveLocalLaunchPoint$superbwarfare(
      @NotNull JsonObject mount,
      @NotNull JsonObject store,
      @Nullable String storeId,
      int copies,
      int used,
      boolean hasVariableSweep,
      double wingSweepFraction,
      double speed
   ) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
      AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
      JsonElement var10002 = store.get("Capacity");
      int capacity = RangesKt.coerceAtLeast(var10000.mountCapacity(mount, var10002 != null ? var10002.getAsInt() : 1) * copies, 1);
      int safeUsed = RangesKt.coerceIn(used, 0, capacity - 1);
      int posIndex = safeUsed % positions.size();
      Vec3 neutralMount = AircraftPylonRacks.INSTANCE.launchPosition(mount, store, copies, safeUsed, storeId);
      Vec3 sweptMount = hasVariableSweep
         ? AircraftMountSweep.Companion.positionAtFraction(mount, posIndex, neutralMount, wingSweepFraction)
         : AircraftMountSweep.Companion.position(mount, posIndex, neutralMount, speed);
      Vec3 offset = AircraftPylonRacks.INSTANCE.launchOffset(mount, store, copies, safeUsed, storeId);
      Vec3 var18 = sweptMount.add(offset);
      Intrinsics.checkNotNullExpressionValue(var18, "add(...)");
      return var18;
   }

   @JvmStatic
   @Nullable
   public static final Vec3 activeLaunchPosition(@NotNull VehicleEntity vehicle, @NotNull String gunName, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(gunName, "gunName");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(gunName);
      if (var10000 == null) {
         return null;
      } else {
         String key = var10000;
         JsonObject var34 = definition(vehicle);
         if (var34 == null) {
            return null;
         } else {
            List var37 = null;
            JsonObject def = var34;
            AircraftWeaponGroups.Group var35 = INSTANCE.groupFor$superbwarfare(vehicle, gunName);
            AircraftWeaponGroups.Group var36;
            if (var35 != null) {
               AircraftWeaponGroups.Group cursor = var35;
               int $i$a$_takeIf_AircraftArmamentManager$activeLaunchPosition$group$1 = 0;
               var36 = Intrinsics.areEqual(cursor.getRepresentative(), gunName) ? cursor : null;
            } else {
               var36 = null;
            }

            label128: {
               AircraftWeaponGroups.Group group = var36;
               if (group != null) {
                  var37 = group.getMounts();
                  if (var37 != null) {
                     break label128;
                  }
               }

               var37 = CollectionsKt.listOf(key);
            }

            List candidateMounts = var37;
            int cursor = vehicle.level().isClientSide ? 0 : INSTANCE.equipment(vehicle).getCompound("GroupCursor").getInt(gunName);
            List ordered = AircraftWeaponGroups.INSTANCE.orderedLiveMounts(candidateMounts, cursor, _a0 -> AircraftArmamentManager.activeLaunchPosition$lambda$17(vehicle, _a0));
            var10000 = (String)CollectionsKt.firstOrNull(ordered);
            if (var10000 == null) {
               var10000 = (String)CollectionsKt.firstOrNull(candidateMounts);
               if (var10000 == null) {
                  return null;
               }
            }

            String activeMountId = var10000;
            Iterable $this$firstOrNull$iv = INSTANCE.mounts(def);
            int $i$f$firstOrNull = 0;
            Iterator usedRaw = $this$firstOrNull$iv.iterator();

            Object _mountFound = null;
            while (true) {
               if (usedRaw.hasNext()) {
                  Object element$iv = usedRaw.next();
                  JsonObject it = (JsonObject)element$iv;
                  int $i$a$_firstOrNull_AircraftArmamentManager$activeLaunchPosition$mountObj$1 = 0;
                  if (!Intrinsics.areEqual(it.get("Id").getAsString(), activeMountId)) {
                     continue;
                  }

                  _mountFound = element$iv;
                  break;
               }

               _mountFound = null;
               break;
            }

            JsonObject var40 = (JsonObject)_mountFound;
            if (var40 == null) {
               return null;
            } else {
               JsonObject mountObj = var40;
               var10000 = INSTANCE.equippedStoreId$superbwarfare(vehicle, activeMountId);
               if (var10000 == null) {
                  return null;
               } else {
                  String storeId = var10000;
                  JsonObject var42 = INSTANCE.equippedStore$superbwarfare(vehicle, activeMountId);
                  if (var42 == null) {
                     return null;
                  } else {
                     Object store = null;
                     int var47 = 0;
                     store = var42;
                     $i$f$firstOrNull = INSTANCE.rackCount(vehicle, activeMountId);
                     label111:
                     if (vehicle.level().isClientSide) {
                        UUID var43 = vehicle.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var43, "getUUID(...)");
                        JsonObject var44 = AircraftArmamentClient.getState(var43);
                        if (var44 != null) {
                           JsonObject var45 = var44.getAsJsonObject("Fired");
                           if (var45 != null) {
                              JsonElement var46 = var45.get(activeMountId);
                              if (var46 != null) {
                                 var47 = var46.getAsInt();
                                 break label111;
                              }
                           }
                        }

                        var47 = 0;
                     } else {
                        var47 = INSTANCE.equipment(vehicle).getCompound("Fired").getInt(activeMountId);
                     }

                     int usedRawx = var47;
                     int cap = RangesKt.coerceAtLeast(INSTANCE.mountCapacity$superbwarfare(vehicle, activeMountId), 1);
                     int used = RangesKt.coerceIn(usedRawx, 0, cap - 1);

                     while (
                        used < cap - 1
                           && AircraftWreckBreakup.detachedAt(
                              vehicle, AircraftPylonRacks.INSTANCE.launchPosition(mountObj, ((JsonObject)store), $i$f$firstOrNull, used, storeId)
                           )
                     ) {
                        used++;
                     }

                     Vec3 local = INSTANCE.resolveLocalLaunchPoint$superbwarfare(
                        mountObj,
                        ((JsonObject)store),
                        storeId,
                        $i$f$firstOrNull,
                        used,
                        vehicle.hasVariableWingSweep(),
                        vehicle.getSynchedWingSweep(),
                        vehicle.getDeltaMovement().length()
                     );
                     Vector4d world = vehicle.transformPosition(vehicle.getVehicleTransform(partialTick), local.x, local.y, local.z);
                     Vec3 var19 = new Vec3(world.x, world.y, world.z);
                     int $i$a$_takeIf_AircraftArmamentManager$activeLaunchPosition$1 = 0;
                     double var22 = var19.x;
                     if (!Double.isInfinite(var22) && !Double.isNaN(var22)) {
                        var22 = var19.y;
                        if (!Double.isInfinite(var22) && !Double.isNaN(var22)) {
                           var22 = var19.z;
                           if (!Double.isInfinite(var22) && !Double.isNaN(var22)) {
                              return true ? var19 : null;
                           }
                        }
                     }

                     return false ? var19 : null;
                  }
               }
            }
         }
      }
   }

   public final long equipmentRevision$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return AircraftArmamentRegistry.INSTANCE.getRevision() * 31L + this.equipment(vehicle).getLong("Revision");
   }

   @NotNull
   public final CompoundTag equipmentTag$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return this.equipment(vehicle);
   }

   public final void publishFromRearm$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      selectionMemo.remove(vehicle);
      AircraftMissileLauncher.INSTANCE.clear(vehicle);
      AircraftRocketPodOrder.INSTANCE.clear(vehicle);
      this.publish(vehicle);
   }

   private final CompoundTag equipment(VehicleEntity vehicle) {
      CompoundTag root = vehicle.getPersistentData();
      if (!root.contains("BvpAircraftArmament", 10)) {
         root.put("BvpAircraftArmament", (Tag)(new CompoundTag()));
      }

      CompoundTag var10000 = root.getCompound("BvpAircraftArmament");
      Intrinsics.checkNotNullExpressionValue(var10000, "getCompound(...)");
      return var10000;
   }

   private final List<JsonObject> mounts(JsonObject def) {
      return AircraftArmamentRegistry.INSTANCE.mounts(def);
   }

   private final JsonObject selection(VehicleEntity vehicle) {
      if (!vehicle.level().isClientSide) {
         CompoundTag state = this.equipment(vehicle);
         JsonObject definition = definition(vehicle);
         if (!state.contains("Selections", 10) && (definition != null ? !definition.has("DefaultSelections") : true)) {
            return new JsonObject();
         } else {
            CompoundTag nbt = state.contains("Selections", 10) ? state.getCompound("Selections") : NOTHING_FITTED;
            int hash = nbt.hashCode();
            AircraftArmamentManager.SelectionMemo var14 = selectionMemo.get(vehicle);
            if (var14 != null) {
               AircraftArmamentManager.SelectionMemo memo = var14;
               int $i$a$_let_AircraftArmamentManager$selection$1 = 0;
               if (memo.getTag() == nbt
                  && memo.getHash() == hash
                  && memo.getCatalogue() == AircraftArmamentRegistry.INSTANCE.getRevision()
                  && memo.getDefinition() == definition) {
                  return memo.getJson();
               }
            }

            Intrinsics.checkNotNull(nbt);
            JsonObject var6 = this.computeSelection(nbt, definition);
            int $i$a$_also_AircraftArmamentManager$selection$2 = 0;
            selectionMemo.put(vehicle, new AircraftArmamentManager.SelectionMemo(nbt, hash, AircraftArmamentRegistry.INSTANCE.getRevision(), definition, var6));
            return var6;
         }
      } else {
         UUID var10000 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         JsonObject state = AircraftArmamentClient.getState(var10000);
         if (state != null) {
            JsonObject definition = state.getAsJsonObject("Selections");
            if (definition != null) {
               return definition;
            }
         }

         return new JsonObject();
      }
   }

   private final JsonObject computeSelection(CompoundTag nbt, JsonObject definition) {
      Map var24;
      label48: {
         if (definition != null) {
            int $i$a$_let_AircraftArmamentManager$computeSelection$available$1 = 0;
            List var10000 = this.mounts(definition);
            if (var10000 != null) {
               Iterable $this$associateBy$iv = var10000;
               $i$a$_let_AircraftArmamentManager$computeSelection$available$1 = 0;
               int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
               Map destination$iv$iv = new LinkedHashMap(capacity$iv);
               int $i$f$associateByTo = 0;

               for (Object element$iv$iv : $this$associateBy$iv) {
                  JsonObject it = (JsonObject)element$iv$iv;
                  int $i$a$_associateBy_AircraftArmamentManager$computeSelection$available$2 = 0;
                  destination$iv$iv.put(it.get("Id").getAsString(), element$iv$iv);
               }

               var24 = destination$iv$iv;
               break label48;
            }
         }

         var24 = MapsKt.emptyMap();
      }

      Map available = var24;
      JsonObject j = new JsonObject();

      for (String key : nbt.getAllKeys()) {
         JsonObject var25 = (JsonObject)available.get(key);
         if (var25 != null) {
            JsonObject pair = var25;
            String var10002 = nbt.getString(key);
            Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
            if (this.allowed(pair, var10002)) {
               j.addProperty(key, nbt.getString(key));
            }
         }
      }

      if (definition != null) {
         for (Entry var19 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)AircraftGunTurrets.INSTANCE.defaults(definition).entrySet()) {
            String station = (String)var19.getKey();
            String fit = (String)var19.getValue();
            if (!nbt.contains(station)) {
               j.addProperty(station, fit);
            }
         }
      }

      return j;
   }

   @JvmStatic
   public static final boolean guidedStoreWeapon(@NotNull VehicleEntity vehicle, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponName);
      if (var10000 == null) {
         return false;
      } else {
         String mount = var10000;
         JsonObject var6 = INSTANCE.equippedStore$superbwarfare(vehicle, mount);
         if (var6 == null) {
            return false;
         } else {
            JsonObject store = var6;
            JsonElement var7 = store.get("Category");
            String it = var7 != null ? var7.getAsString() : null;
            int $i$a$_let_AircraftArmamentManager$guidedStoreWeapon$1 = 0;
            return Intrinsics.areEqual(it, "LASER_GUIDED")
               || Intrinsics.areEqual(it, "COMMAND_GUIDED")
               || store.has("Guidance")
               || store.has("CommandGuidance");
         }
      }
   }

   @JvmStatic
   public static final boolean crewSharedStoreWeapon(@NotNull VehicleEntity vehicle, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponName);
      if (var10000 == null) {
         return false;
      } else {
         String mount = var10000;
         JsonObject var6 = INSTANCE.equippedStore$superbwarfare(vehicle, mount);
         if (var6 != null) {
            JsonElement var7 = var6.get("CrewShared");
            if (var7 != null) {
               JsonElement var3 = var7;
               int $i$a$_takeIf_AircraftArmamentManager$crewSharedStoreWeapon$1 = 0;
               JsonElement var8 = var3.isJsonPrimitive() ? var3 : null;
               if (var8 != null) {
                  return var8.getAsBoolean();
               }
            }
         }

         return false;
      }
   }

   @JvmStatic
   public static final boolean storeWeapon(@NotNull VehicleEntity vehicle, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponName);
      if (var10000 == null) {
         return false;
      } else {
         String mount = var10000;
         return INSTANCE.equippedStore$superbwarfare(vehicle, mount) != null;
      }
   }

   @Nullable
   public final String equippedStoreId$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String mount) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(mount, "mount");
      JsonElement var10000 = this.selection(vehicle).get(mount);
      return var10000 != null ? var10000.getAsString() : null;
   }

   @Nullable
   public final JsonObject equippedStore$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String mount) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(mount, "mount");
      JsonElement var10000 = this.selection(vehicle).get(mount);
      if (var10000 != null) {
         String var4 = var10000.getAsString();
         if (var4 != null) {
            String id = var4;
            JsonObject var8;
            if (vehicle.level().isClientSide) {
               UUID var5 = vehicle.getUUID();
               Intrinsics.checkNotNullExpressionValue(var5, "getUUID(...)");
               JsonObject var6 = AircraftArmamentClient.getState(var5);
               if (var6 != null) {
                  JsonObject var7 = var6.getAsJsonObject("Stores");
                  if (var7 != null) {
                     return var7.getAsJsonObject(id);
                  }
               }

               var8 = null;
            } else {
               var8 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
            }

            return var8;
         }
      }

      return null;
   }

   public final boolean antiRadiationReceiverAvailable$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull JsonObject missile) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(missile, "missile");
      if (!missile.has("AntiRadiation")) {
         return true;
      } else {
         JsonObject var10000 = definition(vehicle);
         List var31;
         if (var10000 != null) {
            JsonObject p0 = var10000;
            int $i$a$_let_AircraftArmamentManager$antiRadiationReceiverAvailable$receivers$1 = 0;
            var31 = this.mounts(p0);
         } else {
            var31 = null;
         }

         if (var31 == null) {
            var31 = CollectionsKt.emptyList();
         }

         Iterable $this$mapNotNull$iv = var31;
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            JsonObject mount = (JsonObject)element$iv$iv$iv;
            int $i$a$_mapNotNull_AircraftArmamentManager$antiRadiationReceiverAvailable$receivers$2 = 0;
            String key = mount.get("Id").getAsString();
            AircraftArmamentManager var32 = INSTANCE;
            Intrinsics.checkNotNull(key);
            var10000 = var32.equippedStore$superbwarfare(vehicle, key);
            if (var10000 == null) {
               var10000 = null;
            } else {
               JsonObject store = var10000;
               JsonElement var34 = store.get("Category");
               if (Intrinsics.areEqual(var34 != null ? var34.getAsString() : null, "ELECTRONIC_SUPPORT")
                  && INSTANCE.mountRemaining$superbwarfare(vehicle, key) > 0) {
                  int $i$a$_takeIf_AircraftArmamentManager$antiRadiationReceiverAvailable$receivers$2$1 = 0;
                  var $this$any$iv = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
                  int $i$f$any = 0;
                  boolean var36;
                  if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                     var36 = false;
                  } else {
                     label91: {
                        for (Object element$iv : $this$any$iv) {
                           Vec3 point = (Vec3)element$iv;
                           int $i$a$_any_AircraftArmamentManager$antiRadiationReceiverAvailable$receivers$2$1$1 = 0;
                           if (!AircraftWreckBreakup.detachedAt(vehicle, point)) {
                              var36 = true;
                              break label91;
                           }
                        }

                        var36 = false;
                     }
                  }

                  var10000 = var36 ? store : null;
               } else {
                  var10000 = null;
               }
            }

            if (var10000 != null) {
               Object it$iv$iv = var10000;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List receivers = (List)destination$iv$iv;
         return AircraftAntiRadiation.receiverSupported(missile, receivers);
      }
   }

   private final int rackCount(VehicleEntity vehicle, String mount) {
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return 1;
      } else {
         JsonObject def = var10000;
         Iterable $this$firstOrNull$iv = this.mounts(def);
         int $i$f$firstOrNull = 0;
         Iterator var8 = $this$firstOrNull$iv.iterator();

         while (true) {
            if (var8.hasNext()) {
               Object element$iv = var8.next();
               JsonObject it = (JsonObject)element$iv;
               int $i$a$_firstOrNull_AircraftArmamentManager$rackCount$hardpoint$1 = 0;
               if (!Intrinsics.areEqual(it.get("Id").getAsString(), mount)) {
                  continue;
               }

               var10000 = (JsonObject)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = var10000;
         if (var10000 == null) {
            return 1;
         } else {
            JsonObject hardpoint = var10000;
            var10000 = this.equippedStore$superbwarfare(vehicle, mount);
            if (var10000 == null) {
               return 1;
            } else {
               int var20 = 0;
               JsonObject store;
               store = var10000;
               label31:
               if (vehicle.level().isClientSide) {
                  UUID var19 = vehicle.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var19, "getUUID(...)");
                  JsonObject var13 = AircraftArmamentClient.getState(var19);
                  if (var13 != null) {
                     JsonObject var14 = var13.getAsJsonObject("Counts");
                     if (var14 != null) {
                        JsonElement var15 = var14.get(mount);
                        if (var15 != null) {
                           var20 = var15.getAsInt();
                           break label31;
                        }
                     }
                  }

                  var20 = 1;
               } else {
                  var20 = RangesKt.coerceAtLeast(this.equipment(vehicle).getCompound("Counts").getInt(mount), 1);
               }

               int count = var20;
               return RangesKt.coerceIn(count, 1, AircraftPylonRacks.INSTANCE.maxCopies(def, hardpoint, store));
            }
         }
      }
   }

   public final int mountCapacity$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String mount) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(mount, "mount");
      JsonObject var10000 = definition(vehicle);
      if (var10000 != null) {
         JsonObject p0 = var10000;
         int $i$a$_let_AircraftArmamentManager$mountCapacity$pair$1 = 0;
         List var13 = this.mounts(p0);
         if (var13 != null) {
            Iterable $this$firstOrNull$iv = var13;
            $i$a$_let_AircraftArmamentManager$mountCapacity$pair$1 = 0;
            Iterator var7 = $this$firstOrNull$iv.iterator();

            while (true) {
               if (!var7.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = var7.next();
               JsonObject it = (JsonObject)element$iv;
               int $i$a$_firstOrNull_AircraftArmamentManager$mountCapacity$pair$2 = 0;
               if (Intrinsics.areEqual(it.get("Id").getAsString(), mount)) {
                  var10000 = (JsonObject)element$iv;
                  break;
               }
            }

            var10000 = var10000;
            if (var10000 != null) {
               JsonObject pair = var10000;
               var10000 = this.equippedStore$superbwarfare(vehicle, mount);
               if (var10000 == null) {
                  return 0;
               }

               JsonObject store = var10000;
               AircraftArmamentRegistry var17 = AircraftArmamentRegistry.INSTANCE;
               JsonElement var10002 = store.get("Capacity");
               return var17.mountCapacity(pair, var10002 != null ? var10002.getAsInt() : 1) * this.rackCount(vehicle, mount);
            }
         }
      }

      return 0;
   }

   public final int mountRemaining$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String mount) {
      int var7;
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(mount, "mount");
      label21:
      if (vehicle.level().isClientSide) {
         UUID var10000 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         JsonObject var4 = AircraftArmamentClient.getState(var10000);
         if (var4 != null) {
            JsonObject var5 = var4.getAsJsonObject("Fired");
            if (var5 != null) {
               JsonElement var6 = var5.get(mount);
               if (var6 != null) {
                  var7 = var6.getAsInt();
                  break label21;
               }
            }
         }

         var7 = 0;
      } else {
         var7 = this.equipment(vehicle).getCompound("Fired").getInt(mount);
      }

      int used = var7;
      return this.mountLost(vehicle, mount) ? 0 : RangesKt.coerceAtLeast(this.mountCapacity$superbwarfare(vehicle, mount) - used, 0);
   }

   private final boolean rotorcraft(VehicleEntity vehicle) {
      return vehicle.getVehicleType() == VehicleType.HELICOPTER;
   }

   private final boolean mountLost(VehicleEntity vehicle, String mount) {
      if (!this.rotorcraft(vehicle)) {
         return false;
      } else {
         JsonObject var10000 = definition(vehicle);
         if (var10000 != null) {
            JsonObject p0 = var10000;
            int $i$a$_let_AircraftArmamentManager$mountLost$pair$1 = 0;
            List var18 = this.mounts(p0);
            if (var18 != null) {
               Iterable $this$firstOrNull$iv = var18;
               $i$a$_let_AircraftArmamentManager$mountLost$pair$1 = 0;
               Iterator var9 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (!var9.hasNext()) {
                     var10000 = null;
                     break;
                  }

                  Object element$iv = var9.next();
                  JsonObject it = (JsonObject)element$iv;
                  int $i$a$_firstOrNull_AircraftArmamentManager$mountLost$pair$2 = 0;
                  if (Intrinsics.areEqual(it.get("Id").getAsString(), mount)) {
                     var10000 = (JsonObject)element$iv;
                     break;
                  }
               }

               var10000 = var10000;
               if (var10000 != null) {
                  JsonObject pair = var10000;
                  var $this$all$iv = AircraftArmamentRegistry.INSTANCE.mountPositions(pair);
                  int $i$f$all = 0;
                  boolean var21;
                  if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                     var21 = true;
                  } else {
                     Iterator var6 = $this$all$iv.iterator();

                     while (true) {
                        if (!var6.hasNext()) {
                           var21 = true;
                           break;
                        }

                        Vec3 it = (Vec3)var6.next();
                        int $i$a$_all_AircraftArmamentManager$mountLost$1 = 0;
                        if (!AircraftDamageSections.onBrokenSection(vehicle, it)) {
                           var21 = false;
                           break;
                        }
                     }
                  }

                  return var21;
               }
            }
         }

         return false;
      }
   }

   private final boolean channelLost(VehicleEntity vehicle, String channel) {
      if (!this.rotorcraft(vehicle)) {
         return false;
      } else {
         ArrayList var12;
         label51: {
            GunData var10000 = vehicle.getGunDataMap().get(channel);
            if (var10000 != null) {
               ShootPos var11 = var10000.get(GunProp.SHOOT_POS);
               if (var11 != null) {
                  var12 = var11.getPositions();
                  break label51;
               }
            }

            var12 = null;
         }

         ArrayList positions = var12;
         Collection $this$all$iv = positions;
         if ($this$all$iv != null && !$this$all$iv.isEmpty()) {
            var $this$all$ivx = positions;
            int $i$f$all = 0;
            boolean var13;
            if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
               var13 = true;
            } else {
               Iterator var6 = $this$all$ivx.iterator();

               while (true) {
                  if (!var6.hasNext()) {
                     var13 = true;
                     break;
                  }

                  Object element$iv = var6.next();
                  Vec3 it = (Vec3)element$iv;
                  int $i$a$_all_AircraftArmamentManager$channelLost$1 = 0;
                  if (!AircraftDamageSections.onBrokenSection(vehicle, it)) {
                     var13 = false;
                     break;
                  }
               }
            }

            if (var13) {
               return true;
            }
         }

         return false;
      }
   }

   private final boolean ammoExempt(ServerPlayer player, VehicleEntity vehicle) {
      return AircraftLoadoutCost.exempt(
         player.isCreative(), InventoryTool.hasCreativeAmmoBox((Entity)player), InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle)
      );
   }

   private final int liveRounds(VehicleEntity vehicle, JsonObject pair, JsonObject store, int copies, int fired, String storeId) {
      AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
      JsonElement var10002 = store.get("Capacity");
      int capacity = var10000.mountCapacity(pair, var10002 != null ? var10002.getAsInt() : 1) * copies;
      return AircraftWreckBreakup.mask(vehicle) == 0 && !this.rotorcraft(vehicle)
         ? AircraftLoadoutCost.attached(capacity, fired, AircraftArmamentManager::liveRounds$lambda$36)
         : AircraftLoadoutCost.attached(capacity, fired, _a0 -> AircraftArmamentManager.liveRounds$lambda$37(vehicle, storeId, pair, store, copies, _a0));
   }

   // $VF: synthetic method
   static int liveRounds$default(
      AircraftArmamentManager var0, VehicleEntity var1, JsonObject var2, JsonObject var3, int var4, int var5, String var6, int var7, Object var8
   ) {
      if ((var7 & 32) != 0) {
         var6 = null;
      }

      return var0.liveRounds(var1, var2, var3, var4, var5, var6);
   }

   private final Map<String, AircraftLoadoutCost.Rack> fittedRacks(VehicleEntity vehicle) {
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonObject def = var10000;
         JsonObject chosen = this.selection(vehicle);
         CompoundTag state = this.equipment(vehicle);
         CompoundTag fired = state.getCompound("Fired");
         CompoundTag paid = state.getCompound("Paid");
         Iterable $this$mapNotNull$iv = this.mounts(def);
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            Object var28 = null;
            label29: {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               JsonObject pair = (JsonObject)element$iv$iv$iv;
               int $i$a$_mapNotNull_AircraftArmamentManager$fittedRacks$1 = 0;
               String key = pair.get("Id").getAsString();
               JsonElement var26 = chosen.get(key);
               if (var26 != null) {
                  String var27 = var26.getAsString();
                  if (var27 != null) {
                     String id = var27;
                     var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                     if (var10000 == null) {
                        var28 = null;
                     } else {
                        JsonObject store = var10000;
                        AircraftArmamentManager var30 = INSTANCE;
                        AircraftArmamentManager var10004 = INSTANCE;
                        Intrinsics.checkNotNull(key);
                        int rounds = var30.liveRounds(vehicle, pair, store, var10004.rackCount(vehicle, key), fired.getInt(key), id);
                        var28 = TuplesKt.to(
                           key, new AircraftLoadoutCost.Rack(id, AircraftLoadoutCost.ammoId(store), rounds, RangesKt.coerceIn(paid.getInt(key), 0, rounds))
                        );
                     }
                     break label29;
                  }
               }

               var28 = null;
            }

            if (var28 != null) {
               Object it$iv$iv = var28;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         return MapsKt.toMap((List)destination$iv$iv);
      }
   }

   private final Map<String, AircraftLoadoutCost.Rack> plannedRacks(VehicleEntity vehicle, CompoundTag validated) {
      JsonObject var10001 = definition(vehicle);
      Intrinsics.checkNotNull(var10001);
      Iterable $this$associateBy$iv = this.mounts(var10001);
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         JsonObject element$iv$ivx = (JsonObject)element$iv$iv;
         int $i$a$_associateBy_AircraftArmamentManager$plannedRacks$available$1 = 0;
         destination$iv$iv.put(element$iv$ivx.get("Id").getAsString(), element$iv$iv);
      }

      Map available = destination$iv$iv;
      CompoundTag chosen = validated.getCompound("Selections");
      CompoundTag counts = validated.getCompound("Counts");
      Set var10000 = chosen.getAllKeys();
      Intrinsics.checkNotNullExpressionValue(var10000, "getAllKeys(...)");
      Iterable $this$associateWith$iv = var10000;
      int $i$f$associateWith = 0;
      LinkedHashMap result$iv = new LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
      );
      int $i$f$associateWithTo = 0;

      for (Object element$iv$iv : $this$associateWith$iv) {
         Map var28 = result$iv;
         String var27 = (String)element$iv$iv;
         Map var17 = var28;
         int $i$a$_associateWith_AircraftArmamentManager$plannedRacks$1 = 0;
         String id = chosen.getString(var27);
         JsonObject store = (JsonObject)MapsKt.getValue(AircraftArmamentRegistry.INSTANCE.getStores(), new ResourceLocation(id));
         Intrinsics.checkNotNull(id);
         AircraftLoadoutCost.Rack var19 = new AircraftLoadoutCost.Rack(id, AircraftLoadoutCost.ammoId(store), INSTANCE.liveRounds(vehicle, (JsonObject)MapsKt.getValue(available, var27), store, RangesKt.coerceAtLeast(counts.getInt(var27), 1), 0, id), INSTANCE.liveRounds(vehicle, (JsonObject)MapsKt.getValue(available, var27), store, RangesKt.coerceAtLeast(counts.getInt(var27), 1), 0, id));
         var17.put(element$iv$iv, var19);
      }

      return result$iv;
   }

   private final AircraftLoadoutCost.Plan loadoutPlan(
      ServerPlayer player, VehicleEntity vehicle, CompoundTag validated, Map<String, AircraftLoadoutCost.Rack> fitted, boolean exempt
   ) {
      return AircraftLoadoutCost.plan(fitted, this.plannedRacks(vehicle, validated), exempt);
   }

   // $VF: synthetic method
   static AircraftLoadoutCost.Plan loadoutPlan$default(
      AircraftArmamentManager var0, ServerPlayer var1, VehicleEntity var2, CompoundTag var3, Map var4, boolean var5, int var6, Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = var0.fittedRacks(var2);
      }

      if ((var6 & 16) != 0) {
         var5 = var0.ammoExempt(var1, var2);
      }

      return var0.loadoutPlan(var1, var2, var3, var4, var5);
   }

   private final String ammoName(String id) {
      ResourceLocation key = ResourceLocation.tryParse(id);
      if (key != null) {
         IForgeRegistry $this$filterTo$iv$iv = ForgeRegistries.ITEMS;
         int $i$a$_takeIf_AircraftArmamentManager$ammoName$item$1 = 0;
         ResourceLocation $this$filter$iv = $this$filterTo$iv$iv.containsKey(key) ? key : null;
         if ($this$filter$iv != null) {
            IForgeRegistry destination$iv$iv = ForgeRegistries.ITEMS;
            int $i$a$_let_AircraftArmamentManager$ammoName$item$2 = 0;
            Item $i$f$filter = (Item)destination$iv$iv.getValue($this$filter$iv);
            if ($i$f$filter != null) {
               String var13 = $i$f$filter.getDescriptionId();
               String var10000;
               if (Language.getInstance().has(var13)) {
                  var10000 = Language.getInstance().getOrDefault(var13);
                  Intrinsics.checkNotNullExpressionValue(var10000, "getOrDefault(...)");
               } else {
                  CharSequence var20 = StringsKt.substringAfter(id, ':', id);
                  char[] var14 = new char[]{'_', '/'};
                  Iterable $this$filter$ivx = StringsKt.split(var20, var14, false, 0);
                  int $i$f$filterx = 0;
                  var destination$iv$ivx = new ArrayList();
                  $i$a$_takeIf_AircraftArmamentManager$ammoName$item$1 = 0;

                  for (Object element$iv$iv : $this$filter$ivx) {
                     String it = (String)element$iv$iv;
                     int $i$a$_filter_AircraftArmamentManager$ammoName$1 = 0;
                     if (it.length() > 0) {
                        destination$iv$ivx.add(element$iv$iv);
                     }
                  }

                  var10000 = CollectionsKt.joinToString((List)destination$iv$ivx, " ", "", "", -1, "...", AircraftArmamentManager::ammoName$lambda$45);
               }

               return var10000;
            }
         }
      }

      return id;
   }

   private final void settle(ServerPlayer player, AircraftLoadoutCost.Plan plan) {
      if (!plan.getNet().isEmpty()) {
         LinkedHashMap items = new LinkedHashMap();

         for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)plan.getNet().entrySet()) {
            String id;
            int delta;
            Item var10000;
            label47: {
               id = (String)var5.getKey();
               delta = ((Number)var5.getValue()).intValue();
               ResourceLocation var9 = ResourceLocation.tryParse(id);
               if (var9 != null) {
                  IForgeRegistry var12 = ForgeRegistries.ITEMS;
                  int $i$a$_takeIf_AircraftArmamentManager$settle$item$1 = 0;
                  ResourceLocation var10 = var12.containsKey(var9) ? var9 : null;
                  if (var10 != null) {
                     IForgeRegistry it = ForgeRegistries.ITEMS;
                     int $i$a$_let_AircraftArmamentManager$settle$item$2 = 0;
                     Item var11 = (Item)it.getValue(var10);
                     if (var11 != null) {
                        $i$a$_takeIf_AircraftArmamentManager$settle$item$1 = 0;
                        var10000 = !Intrinsics.areEqual(var11, Items.AIR) ? var11 : null;
                        break label47;
                     }
                  }
               }

               var10000 = null;
            }

            Item item = var10000;
            if (item == null) {
               if (delta >= 0) {
                  int $i$a$_require_AircraftArmamentManager$settle$1 = 0;
                  String var19 = "Unknown store ammunition: " + id;
                  throw new IllegalArgumentException(var19.toString());
               }
            } else {
               items.merge(item, delta, (_m0, _m1) -> ((Number)_m0).intValue() + ((Number)_m1).intValue());
            }
         }

         IItemHandlerModifiable[] var17 = new IItemHandlerModifiable[]{
            new PlayerMainInvWrapper(player.getInventory()), new PlayerOffhandInvWrapper(player.getInventory())
         };
         CombinedInvWrapper inventory = new CombinedInvWrapper(var17);
         AircraftLoadoutCost.settle((IItemHandler)inventory, items, AircraftArmamentManager::settle$lambda$51, (_a0, _a1) -> AircraftArmamentManager.settle$lambda$52(player, _a0, _a1));
      }
   }

   @NotNull
   public final List<String> nativeWeapons$superbwarfare(@NotNull JsonObject pair, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(pair, "pair");
      JsonElement var14;
      if (storeId != null) {
         int $i$a$_let_AircraftArmamentManager$nativeWeapons$mapped$1 = 0;
         JsonObject var10000 = pair.getAsJsonObject("NativeWeaponIds");
         var14 = var10000 != null ? var10000.get(storeId) : null;
      } else {
         var14 = null;
      }

      JsonElement mapped = var14;
      List var16;
      if (mapped != null ? mapped.isJsonArray() : false) {
         JsonArray var15 = mapped.getAsJsonArray();
         Intrinsics.checkNotNullExpressionValue(var15, "getAsJsonArray(...)");
         Iterable $this$map$iv = (Iterable)var15;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            JsonElement it = (JsonElement)item$iv$iv;
            int $i$a$_map_AircraftArmamentManager$nativeWeapons$1 = 0;
            destination$iv$iv.add(it.getAsString());
         }

         var16 = (List)destination$iv$iv;
      } else {
         String var17 = null;
         label36: {
            if (mapped != null) {
               var17 = mapped.getAsString();
               if (var17 != null) {
                  break label36;
               }
            }

            var14 = pair.get("WeaponId");
            var17 = var14 != null ? var14.getAsString() : null;
         }

         var16 = CollectionsKt.listOfNotNull(var17);
      }

      return var16;
   }

   private final List<AircraftWeaponGroups.Group> fittedGroups(VehicleEntity vehicle) {
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         long var33 = 0L;
         JsonObject def;
         def = var10000;
         label91:
         if (vehicle.level().isClientSide) {
            UUID var30 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var30, "getUUID(...)");
            var10000 = AircraftArmamentClient.getState(var30);
            if (var10000 != null) {
               JsonElement var32 = var10000.get("Revision");
               if (var32 != null) {
                  var33 = var32.getAsLong();
                  break label91;
               }
            }

            var33 = 0L;
         } else {
            var33 = this.equipment(vehicle).getLong("Revision");
         }

         long revision = var33;
         AircraftArmamentManager.GroupCache previous = groupCache.get(vehicle);
         if ((previous != null ? previous.getTick() == vehicle.tickCount : false)
            && previous.getRevision() == revision
            && previous.getCatalogue() == AircraftArmamentRegistry.INSTANCE.getRevision()
            && previous.getDefinition() == def) {
            return previous.getGroups();
         } else {
            JsonObject chosen = this.selection(vehicle);
            if (vehicle.level().isClientSide) {
               UUID var34 = vehicle.getUUID();
               Intrinsics.checkNotNullExpressionValue(var34, "getUUID(...)");
               var10000 = AircraftArmamentClient.getState(var34);
               var10000 = var10000 != null ? var10000.getAsJsonObject("Stores") : null;
            } else {
               var10000 = null;
            }

            JsonObject clientStores = var10000;
            Iterable $this$mapNotNull$iv = this.mounts(def);
            int $i$f$mapNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               Object var39 = null;
               label82: {
                  int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                  JsonObject mount = (JsonObject)element$iv$iv$iv;
                  int $i$a$_mapNotNull_AircraftArmamentManager$fittedGroups$fitted$1 = 0;
                  String key = mount.get("Id").getAsString();
                  JsonElement var37 = chosen.get(key);
                  if (var37 != null) {
                     String var38 = var37.getAsString();
                     if (var38 != null) {
                        String storeId = var38;
                        var10000 = vehicle.level().isClientSide
                           ? (clientStores != null ? clientStores.getAsJsonObject(storeId) : null)
                           : AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
                        if (var10000 == null) {
                           var39 = null;
                        } else {
                           JsonObject store = var10000;
                           JsonElement var41 = store.get("Category");
                           if (var41 != null) {
                              String var42 = var41.getAsString();
                              if (var42 != null) {
                                 String category = var42;
                                 String[] var26 = new String[]{
                                    "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "LASER_GUIDED", "COMMAND_GUIDED", "CRUISE", "BOMB"
                                 };
                                 if (SetsKt.setOf(var26).contains(category) && !AircraftStoreWeapons.INSTANCE.launchable$superbwarfare(store)) {
                                    var39 = null;
                                 } else {
                                    Intrinsics.checkNotNull(key);
                                    var39 = new AircraftWeaponGroups.Mount(key, storeId, category, INSTANCE.nativeWeapons$superbwarfare(mount, storeId), storeId);
                                 }
                                 break label82;
                              }
                           }

                           var39 = null;
                        }
                        break label82;
                     }
                  }

                  var39 = null;
               }

               if (var39 != null) {
                  Object it$iv$iv = var39;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List fitted = (List)destination$iv$iv;
            List result = AircraftWeaponGroups.INSTANCE.groups(fitted);
            groupCache.put(
               vehicle, new AircraftArmamentManager.GroupCache(vehicle.tickCount, revision, AircraftArmamentRegistry.INSTANCE.getRevision(), def, result)
            );
            return result;
         }
      }
   }

   @Nullable
   public final AircraftWeaponGroups.Group groupFor$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      Iterable $this$firstOrNull$iv = this.fittedGroups(vehicle);
      int $i$f$firstOrNull = 0;
      Iterator var5 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (!var5.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var5.next();
         AircraftWeaponGroups.Group it = (AircraftWeaponGroups.Group)element$iv;
         int $i$a$_firstOrNull_AircraftArmamentManager$groupFor$1 = 0;
         if (Intrinsics.areEqual(weapon, it.getRepresentative()) || it.getMembers().contains(weapon)) {
            var10000 = element$iv;
            break;
         }
      }

      return (AircraftWeaponGroups.Group)var10000;
   }

   @JvmStatic
   @Nullable
   public static final List<String> groupMembers(@NotNull VehicleEntity vehicle, @NotNull String representative) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(representative, "representative");
      Iterable $this$firstOrNull$iv = INSTANCE.fittedGroups(vehicle);
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var4.hasNext()) {
            Object element$iv = var4.next();
            AircraftWeaponGroups.Group it = (AircraftWeaponGroups.Group)element$iv;
            int $i$a$_firstOrNull_AircraftArmamentManager$groupMembers$1 = 0;
            if (!Intrinsics.areEqual(it.getRepresentative(), representative)) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      return (AircraftWeaponGroups.Group)var10000 != null ? ((AircraftWeaponGroups.Group)var10000).getMembers() : null;
   }

   @NotNull
   public final List<String> gunPodAliases$superbwarfare(@NotNull VehicleEntity vehicle, int seat, @NotNull List<String> nativeVal) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(nativeVal, "nativeVal");
      Iterable $this$map$iv = this.fittedGroups(vehicle);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$map$iv) {
         AircraftWeaponGroups.Group it = (AircraftWeaponGroups.Group)element$iv$iv;
         int $i$a$_filter_AircraftArmamentManager$gunPodAliases$1 = 0;
         if (Intrinsics.areEqual(it.getCategory(), "GUN_POD") && (seat == 0 || !it.getMembers().isEmpty() && nativeVal.containsAll(it.getMembers()))) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$map$iv = (List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftWeaponGroups.Group var20 = (AircraftWeaponGroups.Group)item$iv$iv;
         int $i$a$_map_AircraftArmamentManager$gunPodAliases$2 = 0;
         destination$iv$iv.add(var20.getRepresentative());
      }

      return (List<String>)destination$iv$iv;
   }

   @NotNull
   public final List<String> gunPodChannels$superbwarfare(@NotNull VehicleEntity vehicle, boolean equippedOnly) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         JsonObject def = var10000;
         JsonObject chosen = equippedOnly ? this.selection(vehicle) : null;
         if (vehicle.level().isClientSide) {
            UUID var50 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var50, "getUUID(...)");
            var10000 = AircraftArmamentClient.getState(var50);
            var10000 = var10000 != null ? var10000.getAsJsonObject("Stores") : null;
         } else {
            var10000 = null;
         }

         JsonObject clientStores = var10000;
         Object source = vehicle.level().isClientSide ? clientStores : AircraftArmamentRegistry.INSTANCE.getStores();
         if (!equippedOnly) {
            AircraftArmamentManager.PodChannelMemo $this$flatMap$iv = podChannelMemo.get(def);
            if ($this$flatMap$iv != null) {
               int $i$a$_takeIf_AircraftArmamentManager$gunPodChannels$1 = 0;
               AircraftArmamentManager.PodChannelMemo it = $this$flatMap$iv.getStores() == source ? $this$flatMap$iv : null;
               if (it != null) {
                  $i$a$_takeIf_AircraftArmamentManager$gunPodChannels$1 = 0;
                  return it.getChannels();
               }
            }
         }

         Iterable $this$flatMap$iv = this.mounts(def);
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$iv) {
            JsonObject mount = (JsonObject)element$iv$iv;
            int $i$a$_flatMap_AircraftArmamentManager$gunPodChannels$3 = 0;
            List var54;
            if (equippedOnly) {
               String var56 = null;
               label90: {
                  if (chosen != null) {
                     JsonElement var55 = chosen.get(mount.get("Id").getAsString());
                     if (var55 != null) {
                        var56 = var55.getAsString();
                        break label90;
                     }
                  }

                  var56 = null;
               }

               var54 = CollectionsKt.listOfNotNull(var56);
            } else {
               JsonArray var53 = mount.getAsJsonArray("AllowedStores");
               if (var53 == null) {
                  var54 = CollectionsKt.emptyList();
               } else {
                  Iterable $this$map$iv = (Iterable)var53;
                  int $i$f$map = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                  int $i$f$mapTo = 0;

                  for (Object item$iv$iv : $this$map$iv) {
                     JsonElement store = (JsonElement)item$iv$iv;
                     int $i$a$_map_AircraftArmamentManager$gunPodChannels$3$ids$1 = 0;
                     destination$iv$ivx.add(store.getAsString());
                  }

                  var54 = (List)destination$iv$ivx;
               }
            }

            List ids = var54;
            Iterable $this$filter$iv = ids;
            int $i$f$filter = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               String var58 = null;
               label109: {
                  String id = (String)element$iv$ivx;
                  int $i$a$_filter_AircraftArmamentManager$gunPodChannels$3$1 = 0;
                  JsonObject store = vehicle.level().isClientSide
                     ? (clientStores != null ? clientStores.getAsJsonObject(id) : null)
                     : AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                  if (store != null) {
                     JsonElement var57 = store.get("Category");
                     if (var57 != null) {
                        var58 = var57.getAsString();
                        break label109;
                     }
                  }

                  var58 = null;
               }

               if (Intrinsics.areEqual(var58, "GUN_POD")) {
                  destination$iv$ivx.add(element$iv$ivx);
               }
            }

            $this$filter$iv = (List)destination$iv$ivx;
            $i$f$filter = 0;
            destination$iv$ivx = new ArrayList();
            $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               String it = (String)element$iv$ivx;
               int $i$a$_flatMap_AircraftArmamentManager$gunPodChannels$3$2 = 0;
               Iterable list$iv$iv = INSTANCE.nativeWeapons$superbwarfare(mount, it);
               CollectionsKt.addAll(destination$iv$ivx, list$iv$iv);
            }

            var list$iv$iv = (List)destination$iv$ivx;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         List var31 = CollectionsKt.distinct((List)destination$iv$iv);
         int $i$a$_also_AircraftArmamentManager$gunPodChannels$4 = 0;
         if (!equippedOnly) {
            podChannelMemo.put(def, new AircraftArmamentManager.PodChannelMemo(source, var31));
         }

         return var31;
      }
   }

   @NotNull
   public final List<String> rocketPodChannels$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         JsonObject def = var10000;
         JsonObject chosen = this.selection(vehicle);
         Iterable $this$flatMap$iv = this.mounts(def);
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$iv) {
            Iterable var18 = null;
            label48: {
               JsonObject mount = (JsonObject)element$iv$iv;
               int $i$a$_flatMap_AircraftArmamentManager$rocketPodChannels$1 = 0;
               JsonElement var16 = chosen.get(mount.get("Id").getAsString());
               if (var16 != null) {
                  String var17 = var16.getAsString();
                  if (var17 != null) {
                     String var24 = null;
                     String id;
                     id = var17;
                     label42:
                     if (vehicle.level().isClientSide) {
                        UUID var20 = vehicle.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var20, "getUUID(...)");
                        var10000 = AircraftArmamentClient.getState(var20);
                        if (var10000 != null) {
                           var10000 = var10000.getAsJsonObject("Stores");
                           if (var10000 != null) {
                              var10000 = var10000.getAsJsonObject(id);
                              break label42;
                           }
                        }

                        var10000 = null;
                     } else {
                        var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                     }

                     label36: {
                        JsonObject store = var10000;
                        if (store != null) {
                           JsonElement var23 = store.get("Category");
                           if (var23 != null) {
                              var24 = var23.getAsString();
                              break label36;
                           }
                        }

                        var24 = null;
                     }

                     var18 = Intrinsics.areEqual(var24, "ROCKET_POD") ? INSTANCE.nativeWeapons$superbwarfare(mount, id) : CollectionsKt.emptyList();
                     break label48;
                  }
               }

               var18 = CollectionsKt.emptyList();
            }

            Iterable list$iv$iv = var18;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         return CollectionsKt.distinct((List)destination$iv$iv);
      }
   }

   @JvmStatic
   public static final boolean selectableWeapon(@NotNull VehicleEntity vehicle, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      if (definition(vehicle) == null) {
         return allowsWeapon(vehicle, weapon);
      } else {
         AircraftWeaponGroups.Group group = INSTANCE.groupFor$superbwarfare(vehicle, weapon);
         if (group != null) {
            return Intrinsics.areEqual(group.getRepresentative(), weapon);
         } else {
            return !AircraftGunPodGroups.INSTANCE.isAlias(weapon) && AircraftStoreWeapons.INSTANCE.mountId(weapon) == null
               ? allowsWeapon(vehicle, weapon)
               : false;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final AircraftWeaponPresentation weaponPresentation(@NotNull VehicleEntity vehicle, @NotNull String weaponId) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Iterable $this$firstOrNull$iv = INSTANCE.fittedGroups(vehicle);
      int $i$f$firstOrNull = 0;
      Iterator ammo = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (ammo.hasNext()) {
            Object element$iv = ammo.next();
            AircraftWeaponGroups.Group it = (AircraftWeaponGroups.Group)element$iv;
            int $i$a$_firstOrNull_AircraftArmamentManager$weaponPresentation$group$1 = 0;
            if (!Intrinsics.areEqual(it.getRepresentative(), weaponId)) {
               continue;
            }

            var10000 = (JsonElement)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = (AircraftWeaponGroups.Group)var10000;
      if ((AircraftWeaponGroups.Group)var10000 == null) {
         return null;
      } else {
         AircraftWeaponGroups.Group group = (AircraftWeaponGroups.Group)var10000;
         if (Intrinsics.areEqual(group.getCategory(), "GUN_POD")) {
            return AircraftGunPodGroups.INSTANCE.presentation(vehicle, weaponId);
         } else {
            String key = (String)CollectionsKt.first(group.getMounts());
            var10000 = INSTANCE.equippedStore$superbwarfare(vehicle, key);
            if (var10000 == null) {
               return null;
            } else {
               JsonObject store = (JsonObject)var10000;
               JsonElement _catEl = store.get("Category"); String var20 = _catEl != null ? _catEl.getAsString() : null;
               if (var20 != null) {
                  String var55 = null;
                  label140: {
                     switch (var20.hashCode()) {
                        case -1499952900:
                           if (!var20.equals("LASER_GUIDED")) {
                              return null;
                           }
                           break;
                        case -1150626692:
                           if (!var20.equals("COMMAND_GUIDED")) {
                              return null;
                           }
                           break;
                        case -912900581:
                           if (!var20.equals("AIR_TO_AIR")) {
                              return null;
                           }

                           var55 = "AAM";
                           break label140;
                        case -308208906:
                           if (!var20.equals("AIR_TO_GROUND")) {
                              return null;
                           }
                           break;
                        case 2044578:
                           if (!var20.equals("BOMB")) {
                              return null;
                           }

                           var55 = "BMB";
                           break label140;
                        case 327883716:
                           if (!var20.equals("ANTI_RADIATION")) {
                              return null;
                           }
                           break;
                        case 714151482:
                           if (!var20.equals("ROCKET_POD")) {
                              return null;
                           }

                           var55 = "RKT";
                           break label140;
                        case 1096673926:
                           if (!var20.equals("GUN_POD")) {
                              return null;
                           }

                           var55 = "CNN";
                           break label140;
                        case 1996486869:
                           if (var20.equals("CRUISE")) {
                              var55 = "AGM";
                              break label140;
                           }

                           return null;
                        default:
                           return null;
                     }

                     var55 = "AGM";
                  }

                  String category = var55;
                  int var59;
                  if (Intrinsics.areEqual(category, "RKT")) {
                     Iterable $this$filterNot$iv = group.getMembers();
                     int $i$f$filterNot = 0;
                     var destination$iv$iv = new ArrayList();
                     int $i$f$filterNotTo = 0;

                     for (Object element$iv$iv : $this$filterNot$iv) {
                        String it = (String)element$iv$iv;
                        int $i$a$_filterNot_AircraftArmamentManager$weaponPresentation$ammo$1 = 0;
                        if (!INSTANCE.channelLost(vehicle, it)) {
                           destination$iv$iv.add(element$iv$iv);
                        }
                     }

                     $this$filterNot$iv = (List)destination$iv$iv;
                     $i$f$filterNot = 0;

                     for (Object var35 : $this$filterNot$iv) {
                        String var39 = (String)var35;
                        int $i$a$_sumOfInt_AircraftArmamentManager$weaponPresentation$ammo$2 = 0;
                        GunData var56 = vehicle.getGunDataMap().get(var39);
                        int var17 = var56 != null && var56.ammo != null ? var56.ammo.get() : 0;
                        $i$f$filterNot += var17;
                     }

                     var59 = $i$f$filterNot;
                  } else {
                     Iterable var24 = group.getMounts();
                     int var28 = 0;

                     for (Object var36 : var24) {
                        String var40 = (String)var36;
                        int $i$a$_sumOfInt_AircraftArmamentManager$weaponPresentation$ammo$3 = 0;
                        int var49 = INSTANCE.mountRemaining$superbwarfare(vehicle, var40);
                        var28 += var49;
                     }

                     var59 = var28;
                  }

                  int ammox = var59;
                  int var61;
                  if (Intrinsics.areEqual(category, "RKT")) {
                     Iterable var29 = group.getMembers();
                     int var33 = 0;

                     for (Object var41 : var29) {
                        String var45 = (String)var41;
                        int $i$a$_sumOfInt_AircraftArmamentManager$weaponPresentation$capacity$1 = 0;
                        GunData var60 = vehicle.getGunDataMap().get(var45);
                        int var50 = var60 != null ? var60.get(GunProp.MAGAZINE).intValue() : 0;
                        var33 += var50;
                     }

                     var61 = var33;
                  } else {
                     Iterable var30 = group.getMounts();
                     int var34 = 0;

                     for (Object var42 : var30) {
                        String var46 = (String)var42;
                        int $i$a$_sumOfInt_AircraftArmamentManager$weaponPresentation$capacity$2 = 0;
                        int var51 = INSTANCE.mountCapacity$superbwarfare(vehicle, var46);
                        var34 += var51;
                     }

                     var61 = var34;
                  }

                  int capacity = var61;
                  String var10003 = store.get("Name").getAsString();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getAsString(...)");
                  return new AircraftWeaponPresentation(
                     category, var10003, ammox, capacity, AircraftGuidanceLabels.INSTANCE.shortLabel(AircraftGuidanceLabels.INSTANCE.mode(store))
                  );
               } else {
                  return null;
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final JsonObject storeForWeapon(@NotNull VehicleEntity vehicle, @NotNull String weaponId) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Iterable $this$firstOrNull$iv = INSTANCE.fittedGroups(vehicle);
      int $i$f$firstOrNull = 0;
      Iterator var5 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var5.hasNext()) {
            Object element$iv = var5.next();
            AircraftWeaponGroups.Group it = (AircraftWeaponGroups.Group)element$iv;
            int $i$a$_firstOrNull_AircraftArmamentManager$storeForWeapon$group$1 = 0;
            if (!Intrinsics.areEqual(it.getRepresentative(), weaponId)) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      label20: {
         AircraftWeaponGroups.Group group = (AircraftWeaponGroups.Group)var10000;
         if (group != null) {
            var10000 = group.getMounts();
            if (var10000 != null) {
               var10000 = (String)CollectionsKt.firstOrNull((List)var10000);
               if (var10000 != null) {
                  break label20;
               }
            }
         }

         var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponId);
         if (var10000 == null) {
            return null;
         }
      }

      String mountId = (String)var10000;
      return INSTANCE.equippedStore$superbwarfare(vehicle, mountId);
   }

   private final void selectGuns(VehicleEntity vehicle, Iterable<Integer> seats) {
      JsonObject var10000 = definition(vehicle);
      if (var10000 != null) {
         JsonArray var23 = var10000.getAsJsonArray("BuiltInWeapons");
         if (var23 != null) {
            Iterable $this$map$iv = (Iterable)var23;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonElement it = (JsonElement)item$iv$iv;
               int $i$a$_map_AircraftArmamentManager$selectGuns$builtIn$1 = 0;
               destination$iv$iv.add(it.getAsString());
            }

            List builtIn = (List)destination$iv$iv;
            Iterator var4 = seats.iterator();

            while (var4.hasNext()) {
               int seat = ((Number)var4.next()).intValue();
               if (seat >= 0 && seat < vehicle.getMaxPassengers()) {
                  int var24 = 0;
                  List $this$indexOfFirst$iv = vehicle.getWeaponIds(seat);
                  $i$f$map = 0;
                  int index$iv = 0;
                  Iterator var19 = $this$indexOfFirst$iv.iterator();

                  while (true) {
                     if (!var19.hasNext()) {
                        var24 = -1;
                        break;
                     }

                     Object item$iv = var19.next();
                     String it = (String)item$iv;
                     int $i$a$_indexOfFirst_AircraftArmamentManager$selectGuns$index$1 = 0;
                     if (builtIn.contains(it) && vehicle.getGunData(it) != null) {
                        var24 = index$iv;
                        break;
                     }

                     index$iv++;
                  }

                  int index = var24;
                  if (index >= 0) {
                     vehicle.setWeaponIndex(seat, index);
                  }
               }
            }

            return;
         }
      }
   }

   // $VF: synthetic method
   static void selectGuns$default(AircraftArmamentManager var0, VehicleEntity var1, Iterable var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = (Iterable)RangesKt.until(0, var1.getMaxPassengers());
      }

      var0.selectGuns(var1, var2);
   }

   @JvmStatic
   @Nullable
   public static final ShotResult tryFireStore(@NotNull VehicleEntity vehicle, @Nullable LivingEntity controller, @NotNull String weaponId) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponId);
      if (var10000 == null) {
         return null;
      } else {
         String key = var10000;
         ServerPlayer player = controller instanceof ServerPlayer ? (ServerPlayer)controller : null;
         int seatIndex = player != null ? INSTANCE.effectiveSeat(player, vehicle) : -1;
         if (player != null
            && seatIndex >= 0
            && INSTANCE.operator(player, vehicle)
            && vehicle.isVehicleActionFireAllowed()
            && vehicle.seatWeaponAuthorized(seatIndex, weaponId)) {
               List var24 = null;
            AircraftWeaponGroups.Group var22 = INSTANCE.groupFor$superbwarfare(vehicle, weaponId);
            AircraftWeaponGroups.Group var23;
            if (var22 != null) {
               AircraftWeaponGroups.Group cursors = var22;
               int $i$a$_takeIf_AircraftArmamentManager$tryFireStore$group$1 = 0;
               var23 = Intrinsics.areEqual(cursors.getRepresentative(), weaponId) ? cursors : null;
            } else {
               var23 = null;
            }

            AircraftWeaponGroups.Group group;
            label53: {
               group = var23;
               if (group != null) {
                  var24 = group.getMounts();
                  if (var24 != null) {
                     break label53;
                  }
               }

               var24 = CollectionsKt.listOf(key);
            }

            List mounts = var24;
            CompoundTag cursors = INSTANCE.equipment(vehicle).getCompound("GroupCursor");

            for (String mount : AircraftWeaponGroups.INSTANCE
               .orderedLiveMounts((List<String>)mounts, cursors.getInt(weaponId), _a0 -> AircraftArmamentManager.tryFireStore$lambda$78(vehicle, (String)_a0))) {
               try {
                  AircraftArmamentManager var25 = INSTANCE;
                  JsonObject var12 = new JsonObject();
                  AircraftArmamentManager var15 = var25;
                  int $i$a$_apply_AircraftArmamentManager$tryFireStore$1 = 0;
                  var12.addProperty("Pair", mount);
                  Unit var18 = Unit.INSTANCE;
                  var15.fire(player, vehicle, var12);
                  if (group != null) {
                     cursors.putInt(weaponId, (mounts.indexOf(mount) + 1) % mounts.size());
                     INSTANCE.equipment(vehicle).put("GroupCursor", (Tag)cursors);
                  }

                  INSTANCE.publish(vehicle);
                  return new ShotResult(ShotStatus.ACCEPTED, ShotRejectionReason.NONE, weaponId, null, null, null, CollectionsKt.emptyList());
               } catch (IllegalArgumentException var19) {
               }
            }

            return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, weaponId);
         } else {
            return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponId);
         }
      }
   }

   private final boolean allowed(JsonObject pair, String id) {
      JsonArray var10000 = pair.getAsJsonArray("AllowedStores");
      boolean var10;
      if (var10000 != null) {
         Iterable $this$any$iv = (Iterable)var10000;
         int $i$f$any = 0;
         boolean var9;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var9 = false;
         } else {
            Iterator var5 = $this$any$iv.iterator();

            while (true) {
               if (!var5.hasNext()) {
                  var9 = false;
                  break;
               }

               Object element$iv = var5.next();
               JsonElement it = (JsonElement)element$iv;
               int $i$a$_any_AircraftArmamentManager$allowed$1 = 0;
               if (Intrinsics.areEqual(it.getAsString(), id)) {
                  var9 = true;
                  break;
               }
            }
         }

         var10 = var9;
      } else {
         var10 = false;
      }

      return var10 && AircraftArmamentRegistry.INSTANCE.getStores().containsKey(ResourceLocation.tryParse(id));
   }

   @JvmStatic
   public static final boolean allowsWeapon(@NotNull VehicleEntity vehicle, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (AircraftGunPodGroups.INSTANCE.isAlias(weaponName)) {
         return !AircraftGunPodGroups.INSTANCE.loaded(vehicle, weaponName).isEmpty();
      } else if (AircraftStoreWeapons.INSTANCE.mountId(weaponName) != null) {
         List var93 = groupMembers(vehicle, weaponName);
         if (var93 == null) {
            return false;
         } else {
            List members = var93;
            var $this$any$iv = members;
            int $i$f$any = 0;
            boolean var94;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var94 = false;
            } else {
               Iterator var42 = $this$any$iv.iterator();

               while (true) {
                  if (!var42.hasNext()) {
                     var94 = false;
                     break;
                  }

                  Object element$iv = var42.next();
                  String it = (String)element$iv;
                  int $i$a$_any_AircraftArmamentManager$allowsWeapon$1 = 0;
                  if (AircraftStoreWeapons.INSTANCE.available(vehicle, it)) {
                     var94 = true;
                     break;
                  }
               }
            }

            return var94;
         }
      } else {
         JsonObject var10000 = definition(vehicle);
         if (var10000 == null) {
            return true;
         } else {
            JsonObject def = var10000;
            JsonArray var68 = def.getAsJsonArray("SuspendedWeapons");
            boolean var70;
            if (var68 != null) {
               Iterable $this$none$iv = (Iterable)var68;
               int $i$f$none = 0;
               boolean var69;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var69 = true;
               } else {
                  Iterator element$iv = $this$none$iv.iterator();

                  while (true) {
                     if (!element$iv.hasNext()) {
                        var69 = true;
                        break;
                     }

                     Object element$ivx = element$iv.next();
                     JsonElement it = (JsonElement)element$ivx;
                     int $i$a$_none_AircraftArmamentManager$allowsWeapon$2 = 0;
                     if (Intrinsics.areEqual(it.getAsString(), weaponName)) {
                        var69 = false;
                        break;
                     }
                  }
               }

               var70 = !var69;
            } else {
               var70 = false;
            }

            if (!var70) {
               return true;
            } else {
               JsonObject chosen = INSTANCE.selection(vehicle);
               var $this$any$iv = INSTANCE.mounts(def);
               int $i$f$any = 0;
               Object var92;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var92 = false;
               } else {
                  for (Object element$iv : $this$any$iv) {
                     boolean var91 = false;
                     label251: {
                        JsonObject pair = (JsonObject)element$iv;
                        int $i$a$_any_AircraftArmamentManager$allowsWeapon$3 = 0;
                        AircraftArmamentManager var71 = INSTANCE;
                        JsonElement var10002 = chosen.get(pair.get("Id").getAsString());
                        if (var71.nativeWeapons$superbwarfare(pair, var10002 != null ? var10002.getAsString() : null).contains(weaponName)) {
                           var $this$none$iv = AircraftArmamentRegistry.INSTANCE.mountPositions(pair);
                           int $i$f$none = 0;
                           boolean var72;
                           if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                              var72 = true;
                           } else {
                              Iterator var12 = $this$none$iv.iterator();

                              while (true) {
                                 if (!var12.hasNext()) {
                                    var72 = true;
                                    break;
                                 }

                                 Object element$ivx = var12.next();
                                 Vec3 it = (Vec3)element$ivx;
                                 int $i$a$_none_AircraftArmamentManager$allowsWeapon$3$1 = 0;
                                 if (AircraftWreckBreakup.detachedAt(vehicle, it)) {
                                    var72 = false;
                                    break;
                                 }
                              }
                           }

                           if (var72) {
                              boolean var75 = false;
                              label237: {
                                 JsonElement var73 = chosen.get(pair.get("Id").getAsString());
                                 if (var73 != null) {
                                    String var74 = var73.getAsString();
                                    if (var74 != null) {
                                       boolean var90 = false;
                                       Object var87 = null;
                                       ResourceLocation var88 = null;
                                       String var82 = null;
                                       String id;
                                       id = var74;
                                       int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2 = 0;
                                       label233:
                                       if (vehicle.level().isClientSide) {
                                          UUID var76 = vehicle.getUUID();
                                          Intrinsics.checkNotNullExpressionValue(var76, "getUUID(...)");
                                          JsonObject var52 = AircraftArmamentClient.getState(var76);
                                          if (var52 != null) {
                                             JsonObject gunProfile = var52.getAsJsonObject("Stores");
                                             if (gunProfile != null) {
                                                var10000 = gunProfile.getAsJsonObject(id);
                                                break label233;
                                             }
                                          }

                                          var10000 = null;
                                       } else {
                                          var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                                       }

                                       JsonObject store = var10000;
                                       boolean var80;
                                       if (vehicle.level().isClientSide) {
                                          JsonArray var78 = pair.getAsJsonArray("AllowedStores");
                                          if (var78 != null) {
                                             Iterable $this$any$ivx = (Iterable)var78;
                                             int $i$f$anyx = 0;
                                             boolean var79;
                                             if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                                                var79 = false;
                                             } else {
                                                Iterator var20 = $this$any$ivx.iterator();

                                                while (true) {
                                                   if (!var20.hasNext()) {
                                                      var79 = false;
                                                      break;
                                                   }

                                                   Object element$ivx = var20.next();
                                                   JsonElement it = (JsonElement)element$ivx;
                                                   int $i$a$_any_AircraftArmamentManager$allowsWeapon$3$2$compatible$1 = 0;
                                                   if (Intrinsics.areEqual(it.getAsString(), id)) {
                                                      var79 = true;
                                                      break;
                                                   }
                                                }
                                             }

                                             var80 = var79;
                                          } else {
                                             var80 = false;
                                          }
                                       } else {
                                          var80 = INSTANCE.allowed(pair, id);
                                       }

                                       boolean compatible;
                                       label214: {
                                          compatible = var80;
                                          if (store != null) {
                                             JsonElement var81 = store.get("GunProfile");
                                             if (var81 != null) {
                                                var82 = var81.getAsString();
                                                break label214;
                                             }
                                          }

                                          var82 = null;
                                       }

                                       String gunProfile;
                                       label209: {
                                          gunProfile = var82;
                                          if (gunProfile != null) {
                                             int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$1 = 0;
                                             DefaultGunData var56 = CustomData.GUN_DATA.get(gunProfile);
                                             if (var56 != null) {
                                                int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2 = 0;
                                                Set var24 = SetsKt.createSetBuilder();
                                                Set $this$allowsWeapon_u24lambda_u2493_u24lambda_u2492_u24lambda_u2491_u24lambda_u2490 = var24;
                                                int $i$a$_buildSet_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2$1 = 0;
                                                ResourceLocation var83 = ProjectileFactoryKt.resolvedProfileId(var56.projectile.value);
                                                if (var83 != null) {
                                                   ResourceLocation p0 = var83;
                                                   int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2$1$1 = 0;
                                                   var24.add(p0);
                                                }

                                                for (StringToObject entry : var56.getAmmoConsumers()) {
                                                   StringToObject var84 = ((AmmoConsumer)entry.value).getProjectile();
                                                   if (var84 != null) {
                                                      ProjectileInfo var85 = (ProjectileInfo)var84.value;
                                                      if ((ProjectileInfo)var84.value != null) {
                                                         ResourceLocation var86 = ProjectileFactoryKt.resolvedProfileId(var85);
                                                         if (var86 != null) {
                                                            ResourceLocation p0 = var86;
                                                            int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2$1$2 = 0;
                                                            $this$allowsWeapon_u24lambda_u2493_u24lambda_u2492_u24lambda_u2491_u24lambda_u2490.add(p0);
                                                         }
                                                      }
                                                   }

                                                   JsonObject var64 = ((AmmoConsumer)entry.value).getOverride();
                                                   if (var64 != null) {
                                                      JsonObject var65 = var64.getAsJsonObject("Projectile");
                                                      if (var65 != null) {
                                                         JsonElement var33 = var65.get("Profile");
                                                         if (var33 != null) {
                                                            String var34 = var33.getAsString();
                                                            if (var34 != null) {
                                                               int $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2$1$3 = 0;
                                                               ResourceLocation var66 = ResourceLocation.tryParse(var34);
                                                               if (var66 != null) {
                                                                  $i$a$_let_AircraftArmamentManager$allowsWeapon$3$2$expectedProjectiles$2$1$3 = 0;
                                                                  $this$allowsWeapon_u24lambda_u2493_u24lambda_u2492_u24lambda_u2491_u24lambda_u2490.add(var66);
                                                               }
                                                            }
                                                         }
                                                      }
                                                   }
                                                }

                                                Set var58 = SetsKt.build(var24);
                                                if (var58 != null) {
                                                   var87 = var58;
                                                   break label209;
                                                }
                                             }
                                          }

                                          var87 = SetsKt.emptySet();
                                       }

                                       Set expectedProjectiles;
                                       label197: {
                                          expectedProjectiles = ((Set)var87);
                                          GunData var59 = vehicle.getGunData(weaponName);
                                          if (var59 != null) {
                                             ProjectileInfo var61 = var59.get(GunProp.PROJECTILE);
                                             if (var61 != null) {
                                                var88 = ProjectileFactoryKt.resolvedProfileId(var61);
                                                break label197;
                                             }
                                          }

                                          var88 = null;
                                       }

                                       label191: {
                                          ResourceLocation actualProjectile = var88;
                                          if (compatible && store != null) {
                                             String[] var60 = new String[]{
                                                "LASER_GUIDED",
                                                "COMMAND_GUIDED",
                                                "AIR_TO_AIR",
                                                "AIR_TO_GROUND",
                                                "ANTI_RADIATION",
                                                "BOMB",
                                                "CRUISE",
                                                "VISUAL_ONLY",
                                                "TARGETING_POD",
                                                "ELECTRONIC_SUPPORT",
                                                "ECM_POD",
                                                "FUEL_TANK"
                                             };
                                             Iterable var89 = SetsKt.setOf(var60);
                                             JsonElement var10001 = store.get("Category");
                                             if (!CollectionsKt.contains(var89, var10001 != null ? var10001.getAsString() : null)
                                                && (
                                                   vehicle.level().isClientSide
                                                      || gunProfile == null
                                                      || actualProjectile != null && expectedProjectiles.contains(actualProjectile)
                                                )) {
                                                var90 = true;
                                                break label191;
                                             }
                                          }

                                          var90 = false;
                                       }

                                       var75 = var90;
                                       break label237;
                                    }
                                 }

                                 var75 = false;
                              }

                              if (var75) {
                                 var91 = true;
                                 break label251;
                              }
                           }
                        }

                        var91 = false;
                     }

                     if (var91) {
                        return true;
                     }
                  }

                  var92 = false;
               }
            }
         }
      }
      return false;
   }

   @JvmStatic
   public static final int weaponSelectionRevision(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      int var10000;
      if (definition(vehicle) == null) {
         var10000 = 0;
      } else {
         long var10001;
         var10000 = INSTANCE.selection(vehicle).hashCode() + (int)AircraftArmamentRegistry.INSTANCE.getRevision();
         label18:
         if (vehicle.level().isClientSide) {
            UUID var2 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var2, "getUUID(...)");
            JsonObject var3 = AircraftArmamentClient.getState(var2);
            if (var3 != null) {
               JsonElement var4 = var3.get("Revision");
               if (var4 != null) {
                  var10001 = var4.getAsLong();
                  break label18;
               }
            }

            var10001 = 0L;
         } else {
            var10001 = INSTANCE.equipment(vehicle).getLong("Revision");
         }

         var10000 += (int)var10001;
      }

      return var10000;
   }

   private final JsonObject base(VehicleEntity vehicle) {
      JsonObject var2 = new JsonObject();
      int $i$a$_also_AircraftArmamentManager$base$1 = 0;
      var2.addProperty("Vehicle", vehicle.getUUID().toString());
      var2.addProperty("EntityId", vehicle.getId());
      var2.addProperty("Dimension", vehicle.level().dimension().location().toString());
      return var2;
   }

   private final JsonArray pointJson(Vec3 p) {
      JsonArray var2 = new JsonArray();
      int $i$a$_also_AircraftArmamentManager$pointJson$1 = 0;
      var2.add(p.x);
      var2.add(p.y);
      var2.add(p.z);
      return var2;
   }

   public final void addMotorSummaries$superbwarfare(@NotNull JsonObject stores, int budget) {
      Intrinsics.checkNotNullParameter(stores, "stores");
      int left = budget;

      for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)stores.entrySet()) {
         Intrinsics.checkNotNull(var5);
         JsonElement value = (JsonElement)var5.getValue();
         JsonObject store = value.getAsJsonObject();
         if (store.has("Guidance")) {
            JsonObject var10000 = store.getAsJsonObject("Flight");
            if (var10000 != null ? !var10000.has("PhysicalMotor") : true) {
               MissileMotorTable var9 = MissileMotorTable.INSTANCE;
               Intrinsics.checkNotNull(store);
               MissileMotorTable.Entry var10 = var9.resolve(store);
               if (var10 != null) {
                  var10000 = var10.summary();
                  if (var10000 != null) {
                     JsonObject summary = var10000;
                     left -= summary.toString().length() + 12 + 4;
                     if (left < 0) {
                        return;
                     }

                     store.add("MotorSummary", (JsonElement)summary);
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final JsonObject snapshot(@NotNull VehicleEntity vehicle) {
      Object var55 = null;
      JsonObject var1;
      JsonObject var56;
      label89: {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         var1 = INSTANCE.base(vehicle);
         int $i$a$_also_AircraftArmamentManager$snapshot$1 = 0;
         var1.addProperty("Revision", INSTANCE.equipment(vehicle).getLong("Revision"));
         var1.addProperty("CatalogueRevision", AircraftArmamentRegistry.INSTANCE.getRevision());
         var1.add("Selections", (JsonElement)INSTANCE.selection(vehicle).deepCopy());
         var56 = definition(vehicle);
         if (var56 != null) {
            var56 = var56.deepCopy();
            if (var56 != null) {
               break label89;
            }
         }

         var56 = new JsonObject();
      }

      JsonObject used = var56;
      String var6 = "Definition";
      int $i$a$_also_AircraftArmamentManager$snapshot$1$1 = 0;
      if (!used.has("Pod")) {
         JsonObject var10000 = pod(vehicle);
         if (var10000 != null) {
            JsonObject it = var10000;
            int $i$a$_let_AircraftArmamentManager$snapshot$1$1$1 = 0;
            used.add("Pod", (JsonElement)it);
         }
      }

      Unit var11 = Unit.INSTANCE;
      var1.add(var6, (JsonElement)used);
      used = new JsonObject();
      JsonObject stores = used;
      var6 = "Counts";
      $i$a$_also_AircraftArmamentManager$snapshot$1$1 = 0;

      for (Entry var37 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)INSTANCE.selection(vehicle).entrySet()) {
         Intrinsics.checkNotNull(var37);
         String key = (String)var37.getKey();
         AircraftArmamentManager var57 = INSTANCE;
         Intrinsics.checkNotNull(key);
         stores.addProperty(key, var57.rackCount(vehicle, key));
      }

      var11 = Unit.INSTANCE;
      var1.add(var6, (JsonElement)used);
      CompoundTag usedx = INSTANCE.equipment(vehicle).getCompound("Fired");
      stores = new JsonObject();
      JsonObject var34 = stores;
      var6 = "Fired";
      int $i$a$_also_AircraftArmamentManager$snapshot$1$3 = 0;
      JsonObject var51 = definition(vehicle);
      if (var51 != null) {
         JsonObject def = var51;
         int $i$a$_let_AircraftArmamentManager$snapshot$1$3$1 = 0;
         Iterable $this$forEach$iv = INSTANCE.mounts(def);
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            JsonObject mount = (JsonObject)element$iv;
            int $i$a$_forEach_AircraftArmamentManager$snapshot$1$3$1$1 = 0;
            String key = mount.get("Id").getAsString();
            if (usedx.contains(key)) {
               var34.addProperty(key, RangesKt.coerceIn(usedx.getInt(key), 0, 20000));
            }
         }
      }

      var11 = Unit.INSTANCE;
      var1.add(var6, (JsonElement)stores);
      stores = new JsonObject();
      var51 = definition(vehicle);
      if (var51 != null) {
         JsonObject def = var51;
         int $i$a$_let_AircraftArmamentManager$snapshot$1$4 = 0;
         Iterable $this$forEach$iv = INSTANCE.mounts(def);
         int $i$f$forEach = 0;

         for (Object element$ivx : $this$forEach$iv) {
            JsonObject pair = (JsonObject)element$ivx;
            int $i$a$_forEach_AircraftArmamentManager$snapshot$1$4$1 = 0;
            JsonArray var53 = pair.getAsJsonArray("AllowedStores");
            if (var53 != null) {
               Iterable $this$forEach$ivx = (Iterable)var53;
               int $i$f$forEachx = 0;

               for (Object element$ivxx : $this$forEach$ivx) {
                  JsonElement id = (JsonElement)element$ivxx;
                  int $i$a$_forEach_AircraftArmamentManager$snapshot$1$4$1$1 = 0;
                  var51 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id.getAsString()));
                  if (var51 != null) {
                     JsonObject it = var51;
                     int $i$a$_let_AircraftArmamentManager$snapshot$1$4$1$1$1 = 0;
                     stores.add(id.getAsString(), (JsonElement)it.deepCopy());
                  }
               }
            }
         }
      }

      int var59;
      label52: {
         JsonObject var10003 = definition(vehicle);
         if (var10003 != null) {
            String var58 = var10003.toString();
            if (var58 != null) {
               var59 = var58.length();
               break label52;
            }
         }

         var59 = 0;
      }

      INSTANCE.addMotorSummaries$superbwarfare(stores, 524288 - var59 - stores.toString().length());
      var1.add("Stores", (JsonElement)stores);
      INSTANCE.addDesignation(var1, vehicle);
      var1.addProperty("Open", false);
      return var1;
   }

   private final void addDesignation(JsonObject out, VehicleEntity vehicle) {
      Level p = vehicle.level();
      ServerLevel level = p instanceof ServerLevel ? (ServerLevel)p : null;
      AircraftDesignationData.Point var25;
      if (level != null) {
         int $i$a$_let_AircraftArmamentManager$addDesignation$p$1 = 0;
         AircraftDesignationData var10000 = AircraftDesignationData.Companion.get(level);
         UUID var10001 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         var25 = var10000.get(var10001);
      } else {
         var25 = null;
      }

      AircraftDesignationData.Point _desigPt = var25;
      label61: {
         if (_desigPt != null) {
            Vec3 var26 = _desigPt.getPosition();
            if (var26 != null) {
               Vec3 it = var26;
               int $i$a$_let_AircraftArmamentManager$addDesignation$1 = 0;
               out.add("Point", (JsonElement)INSTANCE.pointJson(it));
               break label61;
            }
         }

         out.addProperty("ClearPoint", true);
      }

      out.addProperty("PointRevision", _desigPt != null ? _desigPt.getRevision() : 0L);
      if (level != null && _desigPt != null && _desigPt.getPosition() != null) {
         JsonArray var5 = new JsonArray();
         JsonArray marks = var5;
         String var19 = "Marks";
         int $i$a$_also_AircraftArmamentManager$addDesignation$2 = 0;

         for (AircraftDesignationData.Mark mark : _desigPt.getMarks()) {
            JsonObject var10 = new JsonObject();
            int $i$a$_also_AircraftArmamentManager$addDesignation$2$1 = 0;
            var10.add("P", (JsonElement)INSTANCE.pointJson(mark.getPosition()));
            UUID var27 = mark.getTarget();
            Entity var28;
            if (var27 != null) {
               UUID it = var27;
               int $i$a$_let_AircraftArmamentManager$addDesignation$2$1$painted$1 = 0;
               var28 = level.getEntity(it);
            } else {
               var28 = null;
            }

            Entity var16 = var28;
            VehicleEntity painted = var16 instanceof VehicleEntity ? (VehicleEntity)var16 : null;
            if (painted != null && mark.getOffset() != null && painted.isAlive() && !painted.isRemoved()) {
               var10.addProperty("E", painted.getId());
               var10.add("O", (JsonElement)INSTANCE.pointJson(mark.getOffset()));
            }

            marks.add((JsonElement)var10);
         }

         Unit var20 = Unit.INSTANCE;
         out.add(var19, (JsonElement)var5);
      }
   }

   private final CompoundTag presets(ServerPlayer player, VehicleEntity vehicle) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains("BvpAircraftPresets", 10)) {
         root.put("BvpAircraftPresets", (Tag)(new CompoundTag()));
      }

      CompoundTag all = root.getCompound("BvpAircraftPresets");
      ResourceLocation typeLoc = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
      String type = String.valueOf(typeLoc);
      if (!all.contains(type, 10)) {
         all.put(type, (Tag)(new CompoundTag()));
      }

      CompoundTag saved = all.getCompound(type);
      if (typeLoc != null) {
         if (!root.contains("BvpAircraftPresetsSeeded", 10)) {
            root.put("BvpAircraftPresetsSeeded", (Tag)(new CompoundTag()));
         }

         CompoundTag seeded = root.getCompound("BvpAircraftPresetsSeeded");
         if (!seeded.getBoolean(type)) {
            JsonObject def = definition(vehicle);
            Map defaults = AircraftDefaultPresets.presetsFor(typeLoc);
            if (def != null && !defaults.isEmpty()) {
               for (String presetName : AircraftDefaultPresets.INSTANCE.getORDERED_NAMES()) {
                  Map var10000 = (Map)defaults.get(presetName);
                  if (var10000 != null) {
                     Map selections = var10000;
                     if (!saved.contains(presetName, 10) && saved.getAllKeys().size() < 16) {
                        saved.put(presetName, (Tag)AircraftDefaultPresets.INSTANCE.toPresetCompound$superbwarfare(def, selections));
                     }
                  }
               }

               seeded.putBoolean(type, true);
            }
         }
      }

      Intrinsics.checkNotNull(saved);
      return saved;
   }

   private final void reply(ServerPlayer player, AircraftArmamentManager.Lease lease, boolean open, String message, boolean error) {
      JsonObject out = snapshot(lease.getVehicle());
      out.addProperty("Epoch", lease.getEpoch());
      out.addProperty("PodActive", lease.getPod());
      out.addProperty("SightActive", sightActive(lease.getVehicle(), lease.getSightSeat()));
      out.addProperty("Open", open);
      out.addProperty("Message", message);
      out.addProperty("MessageError", error);
      if (!lease.getSeek().has("Revision")) {
         this.updateSeeker(player, lease, false);
      }

      JsonObject saved;
      CompoundTag nbt;
      Map var72;
      label113: {
         out.add("Seek", (JsonElement)lease.getSeek().deepCopy());
         saved = new JsonObject();
         nbt = this.presets(player, lease.getVehicle());
         JsonObject var10000 = definition(lease.getVehicle());
         if (var10000 != null) {
            JsonObject p0 = var10000;
            int $i$a$_let_AircraftArmamentManager$reply$available$1 = 0;
            List var71 = this.mounts(p0);
            if (var71 != null) {
               Iterable $this$associateBy$iv = var71;
               int $i$f$associateBy = 0;
               $i$a$_let_AircraftArmamentManager$reply$available$1 = RangesKt.coerceAtLeast(
                  MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16
               );
               Map destination$iv$iv = new LinkedHashMap($i$a$_let_AircraftArmamentManager$reply$available$1);
               int $i$f$associateByTo = 0;

               for (Object element$iv$iv : $this$associateBy$iv) {
                  JsonObject choices = (JsonObject)element$iv$iv;
                  int $i$a$_associateBy_AircraftArmamentManager$reply$available$2 = 0;
                  destination$iv$iv.put(choices.get("Id").getAsString(), element$iv$iv);
               }

               var72 = destination$iv$iv;
               break label113;
            }
         }

         var72 = null;
      }

      if (var72 == null) {
         var72 = MapsKt.emptyMap();
      }

      Map available = var72;
      boolean oldPreset = false;

      for (String name : nbt.getAllKeys()) {
         CompoundTag preset = nbt.getCompound(name);
         CompoundTag choices = preset.contains("Selections", 10) ? preset.getCompound("Selections") : preset;
         JsonObject costs = new JsonObject();
         JsonObject var54 = costs;
         int $i$a$_also_AircraftArmamentManager$reply$1 = 0;

         for (String pair : choices.getAllKeys()) {
            JsonObject mount = (JsonObject)available.get(pair);
            if (mount != null) {
               AircraftArmamentManager var73 = INSTANCE;
               String var10002 = choices.getString(pair);
               Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
               if (var73.allowed(mount, var10002)) {
                  var54.addProperty(pair, choices.getString(pair));
                  continue;
               }
            }

            oldPreset = true;
         }

         Unit var39 = Unit.INSTANCE;
         saved.add(name, (JsonElement)costs);
      }

      if (oldPreset && StringsKt.isBlank(message)) {
         out.addProperty("Message", "Some saved presets need refitting after station changes.");
      }

      out.add("Presets", (JsonElement)saved);
      boolean exempt = this.ammoExempt(player, lease.getVehicle());
      out.addProperty("AmmoExempt", exempt);
      CompoundTag paid = this.equipment(lease.getVehicle()).getCompound("Paid");
      JsonObject var46 = new JsonObject();
      JsonObject var50 = var46;
      String var38 = "Paid";
      int $i$a$_also_AircraftArmamentManager$reply$2 = 0;

      for (String key : paid.getAllKeys()) {
         if (available.containsKey(key)) {
            var50.addProperty(key, paid.getInt(key));
         }
      }

      Unit var69 = Unit.INSTANCE;
      out.add(var38, (JsonElement)var46);
      if (!exempt && !available.isEmpty()) {
         Map fitted = this.fittedRacks(lease.getVehicle());
         var50 = new JsonObject();
         JsonObject var53 = var50;
         var38 = "PresetCosts";
         int $i$a$_also_AircraftArmamentManager$reply$3 = 0;
         Iterator var59 = nbt.getAllKeys().iterator();

         label77:
         while (true) {
            AircraftLoadoutCost.Plan var22;
            String name;
            while (true) {
               if (!var59.hasNext()) {
                  var69 = Unit.INSTANCE;
                  out.add(var38, (JsonElement)var50);
                  break label77;
               }

               name = (String)var59.next();
               AircraftArmamentManager var74 = INSTANCE;
               CompoundTag var10001 = nbt.getCompound(name);
               Intrinsics.checkNotNullExpressionValue(var10001, "getCompound(...)");
               Pair var63 = var74.presetRequest(var10001);
               JsonObject choices = (JsonObject)var63.component1();
               JsonObject counts = (JsonObject)var63.component2();

               try {
                  var22 = INSTANCE.loadoutPlan(
                     player, lease.getVehicle(), INSTANCE.validateSelections(lease.getVehicle(), choices, counts, true), fitted, false
                  );
                  break;
               } catch (RuntimeException var40) {
               }
            }

            JsonObject var67 = new JsonObject();
            JsonObject j = var67;
            int $i$a$_also_AircraftArmamentManager$reply$3$1 = 0;
            Map $this$forEach$iv = var22.getNet();
            int $i$f$forEach = 0;

            for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
               int $i$a$_forEach_AircraftArmamentManager$reply$3$1$1 = 0;
               String ammo = (String)element$iv.getKey();
               int delta = ((Number)element$iv.getValue()).intValue();
               j.addProperty(ammo, delta);
            }

            Unit var36 = Unit.INSTANCE;
            var53.add(name, (JsonElement)var67);
         }
      }

      AircraftArmamentNetwork.send(player, out);
   }

   // $VF: synthetic method
   static void reply$default(
      AircraftArmamentManager var0, ServerPlayer var1, AircraftArmamentManager.Lease var2, boolean var3, String var4, boolean var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = false;
      }

      if ((var6 & 8) != 0) {
         var4 = "";
      }

      if ((var6 & 16) != 0) {
         var5 = false;
      }

      var0.reply(var1, var2, var3, var4, var5);
   }

   private final Pair<JsonObject, JsonObject> presetRequest(CompoundTag stored) {
      CompoundTag n = stored.contains("Selections", 10) ? stored.getCompound("Selections") : stored;
      JsonObject counts = new JsonObject();
      JsonObject j = counts;
      int $i$a$_also_AircraftArmamentManager$presetRequest$choices$1 = 0;

      for (String k : n.getAllKeys()) {
         j.addProperty(k, n.getString(k));
      }

      j = new JsonObject();
      JsonObject jx = j;
      int $i$a$_also_AircraftArmamentManager$presetRequest$counts$1 = 0;
      CompoundTag c = stored.getCompound("Counts");

      for (String k : c.getAllKeys()) {
         jx.addProperty(k, c.getInt(k));
      }

      return TuplesKt.to(counts, j);
   }

   private final String fittedMessage(String done, AircraftLoadoutCost.Plan plan) {
      return plan.getNet().isEmpty()
         ? done + "."
         : StringsKt.take(done + " · " + AircraftLoadoutCost.summary(plan.getNet(), (Function1<? super String, String>)(new Function1<String, String>() {
            public final String invoke(String p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               return AircraftArmamentManager.INSTANCE.ammoName(p0);
            }

         })), 240);
   }

   private final void publish(VehicleEntity vehicle) {
      JsonObject out = snapshot(vehicle);

      for (ServerPlayer player : this.recipients(vehicle)) {
         AircraftArmamentManager.Lease lease = leases.get(player);
         if ((lease != null ? lease.getVehicle() : null) == vehicle) {
            reply$default(this, player, lease, false, null, false, 28, null);
         } else {
            AircraftArmamentNetwork.send(player, out);
         }
      }
   }

   private final Set<ServerPlayer> recipients(VehicleEntity vehicle) {
      Set $this$filterTo$iv = SetsKt.createSetBuilder();
      Set $this$recipients_u24lambda_u24122 = $this$filterTo$iv;
      int $i$a$_buildSet_AircraftArmamentManager$recipients$1 = 0;
      Set var10001 = watchers.get(vehicle);
      $this$filterTo$iv.addAll(var10001 != null ? var10001 : SetsKt.emptySet());
      ImmutableList var10000 = vehicle.passengers;
      Intrinsics.checkNotNullExpressionValue(vehicle.passengers, "passengers");
      Iterable $this$filterIsInstance$iv = (Iterable)var10000;
      int $i$f$filterIsInstance = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterIsInstanceTo = 0;

      for (Object element$iv$iv : $this$filterIsInstance$iv) {
         if (element$iv$iv instanceof ServerPlayer) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filterIsInstance$iv = (List)destination$iv$iv;
      $i$f$filterIsInstance = 0;

      for (Object element$iv : $this$filterIsInstance$iv) {
         ServerPlayer p0 = (ServerPlayer)element$iv;
         int $i$a$_forEach_AircraftArmamentManager$recipients$1$1 = 0;
         $this$recipients_u24lambda_u24122.add(p0);
      }

      Level var19 = vehicle.level();
      ServerLevel var31 = var19 instanceof ServerLevel ? (ServerLevel)var19 : null;
      if ((var19 instanceof ServerLevel ? (ServerLevel)var19 : null) != null) {
         List var32 = var31.players();
         if (var32 != null) {
            Iterable $this$filterTo$ivx = var32;
            int $i$f$filterTo = 0;

            for (Object element$iv : $this$filterTo$ivx) {
               ServerPlayer it = (ServerPlayer)element$iv;
               int $i$a$_filterTo_AircraftArmamentManager$recipients$1$2 = 0;
               FarTerrainServer var33 = FarTerrainServer.INSTANCE;
               Intrinsics.checkNotNull(it);
               if (var33.selected(it, vehicle)) {
                  $this$recipients_u24lambda_u24122.add(element$iv);
               }
            }
         }
      }

      Iterable var13 = SetsKt.build($this$filterTo$iv);
      var var14 = new LinkedHashSet();
      $i$a$_buildSet_AircraftArmamentManager$recipients$1 = 0;

      for (Object element$ivx : var13) {
         ServerPlayer it = (ServerPlayer)element$ivx;
         int $i$a$_filterTo_AircraftArmamentManager$recipients$2 = 0;
         if (it.level() == vehicle.level() && it.connection.connection.isConnected()) {
            var14.add(element$ivx);
         }
      }

      return (Set<ServerPlayer>)var14;
   }

   public final void publishFarIfChanged(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (definition(vehicle) != null) {
         int var10002 = vehicle.getId();
         ResourceLocation var10003 = vehicle.level().dimension().location();
         Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
         AircraftArmamentManager.VisualReceipt stamp = new AircraftArmamentManager.VisualReceipt(
            var10002, var10003, AircraftArmamentRegistry.INSTANCE.getRevision(), this.equipment(vehicle).getLong("Revision")
         );
         Map $this$getOrPut$iv = farReceipts;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(player);
         Object var10000;
         if (value$iv == null) {
            int $i$a$_getOrPut_AircraftArmamentManager$publishFarIfChanged$sent$1 = 0;
            Object answer$iv = new LinkedHashMap();
            $this$getOrPut$iv.put(player, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         LinkedHashMap sent = (LinkedHashMap)var10000;
         if (!Intrinsics.areEqual(sent.get(vehicle.getUUID()), stamp)) {
            AircraftArmamentManager.Lease lease = leases.get(player);
            if ((lease != null ? lease.getVehicle() : null) == vehicle) {
               reply$default(this, player, lease, false, null, false, 28, null);
            } else {
               AircraftArmamentNetwork.send(player, snapshot(vehicle));
            }

            sent.put(vehicle.getUUID(), stamp);

            while (sent.size() > 256) {
               Set var10001 = sent.keySet();
               Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
               sent.remove(CollectionsKt.first(var10001));
            }
         }
      }
   }

   private final boolean pilot(ServerPlayer player, VehicleEntity vehicle) {
      return this.seated(player, vehicle, 0);
   }

   @JvmStatic
   public static final boolean sightActive(@NotNull VehicleEntity vehicle, int seat) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && seat >= 0) {
         boolean active = false;

         for (Entry var4 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)leases.entrySet()) {
            ServerPlayer player = (ServerPlayer)var4.getKey();
            AircraftArmamentManager.Lease lease = (AircraftArmamentManager.Lease)var4.getValue();
            if (lease.getVehicle() == vehicle && lease.getSight()) {
               int current;
               boolean var8;
               int var10001;
               label32: {
                  current = player.getVehicle() == vehicle ? vehicle.getSeatIndex((Entity)player) : -1;
                  var10001 = lease.getSightSeat();
                  if (current >= 0) {
                     AircraftArmamentManager var10003 = INSTANCE;
                     Intrinsics.checkNotNull(player);
                     if (var10003.seated(player, vehicle, current)) {
                        var8 = true;
                        break label32;
                     }
                  }

                  var8 = false;
               }

               if (!AircraftSightPolicy.stillActive(true, var10001, current, var8, vehicle.sightSeatIndex())) {
                  lease.setSight(false);
                  lease.setSightSeat(-1);
               } else if (current == seat) {
                  active = true;
               }
            }
         }

         return active;
      } else {
         return false;
      }
   }

   private final int effectiveSeat(ServerPlayer player, VehicleEntity vehicle) {
      int seat = vehicle.getSeatIndex((Entity)player);
      if (seat >= 0) {
         return seat;
      } else {
         return VehicleExternalDriver.Companion.operator(vehicle) == player ? 0 : -1;
      }
   }

   private final boolean operator(ServerPlayer player, VehicleEntity vehicle) {
      var $this$any$iv = AircraftMissileLaunchers.weaponSeats(definition(vehicle));
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         Iterator var5 = $this$any$iv.iterator();

         while (true) {
            if (!var5.hasNext()) {
               var10000 = false;
               break;
            }

            Object element$iv = var5.next();
            int it = ((Number)element$iv).intValue();
            int $i$a$_any_AircraftArmamentManager$operator$1 = 0;
            if (INSTANCE.seated(player, vehicle, it)) {
               var10000 = true;
               break;
            }
         }
      }

      return var10000
         || VehicleExternalDriver.Companion.operator(vehicle) == player
            && player.getVehicle() == vehicle
            && player.isAlive()
            && !player.isSpectator()
            && vehicle.isAlive()
            && !vehicle.isWreck();
   }

   private final boolean seated(ServerPlayer player, VehicleEntity vehicle, int seat) {
      return player.getVehicle() == vehicle
         && this.effectiveSeat(player, vehicle) == seat
         && player.isAlive()
         && !player.isSpectator()
         && vehicle.isAlive()
         && !vehicle.isWreck();
   }

   private final void logDroppedRequest(ServerPlayer player, String operation, String reason) {
      long now = System.nanoTime();
      if (lastRequestDropLog == 0L || now - lastRequestDropLog >= 10000000000L) {
         lastRequestDropLog = now;
         Mod.LOGGER
            .warn("Dropped aircraft armament request {} from player {}: {} (repeats suppressed for 10 s)", operation, player.getGameProfile().getName(), reason);
      }
   }

   @JvmStatic
   public static final void handle(@NotNull ServerPlayer player, @NotNull AircraftArmamentRequestMessage request, @NotNull JsonObject body) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(request, "request");
      Intrinsics.checkNotNullParameter(body, "body");
      long var10000 = request.getSequence();
      Long var10001 = sequences.get(player.connection.connection);
      if (var10000 <= (var10001 != null ? var10001 : 0L)) {
         INSTANCE.logDroppedRequest(player, request.getOperation(), "stale sequence " + request.getSequence());
      } else {
         sequences.put(player.connection.connection, request.getSequence());
         if (!Intrinsics.areEqual(request.getDimension(), player.level().dimension().location())) {
            INSTANCE.logDroppedRequest(player, request.getOperation(), "wrong dimension " + request.getDimension());
         } else {
            Entity now = player.serverLevel().getEntity(request.getVehicle());
            VehicleEntity var67 = now instanceof VehicleEntity ? (VehicleEntity)now : null;
            if ((now instanceof VehicleEntity ? (VehicleEntity)now : null) == null) {
               AircraftArmamentManager $this$handle_u24lambda_u24126 = INSTANCE;
               int $i$a$_run_AircraftArmamentManager$handle$vehicle$1 = 0;
               $this$handle_u24lambda_u24126.logDroppedRequest(player, request.getOperation(), "unknown vehicle " + request.getVehicle());
            } else {
               VehicleEntity vehicle = var67;
               if (Intrinsics.areEqual(request.getOperation(), "REARM")) {
                  if (INSTANCE.pilot(player, vehicle)) {
                     AircraftRearmManager.handleRequest(player, vehicle, body);
                  } else {
                     INSTANCE.logDroppedRequest(player, request.getOperation(), "not seated in pilot seat");
                  }
               } else if (definition(vehicle) == null) {
                  INSTANCE.logDroppedRequest(player, request.getOperation(), "vehicle " + request.getVehicle() + " has no armament definition");
               } else if (INSTANCE.pilot(player, vehicle)
                  || !EDITING.contains(request.getOperation())
                     && (
                        INSTANCE.operator(player, vehicle)
                           || Intrinsics.areEqual(request.getOperation(), "SIGHT") && INSTANCE.seated(player, vehicle, vehicle.sightSeatIndex())
                     )) {
                  AircraftArmamentManager.Lease lease = leases.get(player);
                  if (lease == null || lease.getVehicle() != vehicle || lease.getCatalogue() != AircraftArmamentRegistry.INSTANCE.getRevision()) {
                     long var24 = (long)(nextEpoch++);
                     lease = new AircraftArmamentManager.Lease(
                        vehicle,
                        var24,
                        AircraftArmamentRegistry.INSTANCE.getRevision(),
                        false,
                        null,
                        0L,
                        false,
                        0,
                        null,
                        null,
                        0L,
                        false,
                        0L,
                        false,
                        null,
                        null,
                        null,
                        0L,
                        262136,
                        null
                     );
                     leases.put(player, lease);
                  }

                  if (Intrinsics.areEqual(request.getOperation(), "OPEN")) {
                     long nowx = player.serverLevel().getGameTime();
                     var10001 = lease.getLast().get("open");
                     if (nowx - (var10001 != null ? var10001 : -4611686018427387904L) >= 10L) {
                        Long var9 = nowx;
                        lease.getLast().put("open", var9);
                        if (AircraftLoadoutAccess.inMotion(vehicle)) {
                           reply$default(INSTANCE, player, lease, false, "Pylon menu inaccessible while vehicle is in motion", true, 4, null);
                        } else {
                           AircraftRearmManager.cancelIfActive(vehicle, "Re-arm cancelled.");
                           lease.setPod(false);
                           lease.setSight(false);
                           lease.setSightSeat(-1);
                           reply$default(INSTANCE, player, lease, true, null, false, 24, null);
                        }
                     }
                  } else if (Intrinsics.areEqual(request.getOperation(), "CLOSE")) {
                     AircraftLoadoutSnapshots.INSTANCE.record(player, vehicle, INSTANCE.equipment(vehicle));
                     if (AircraftLoadoutAccess.canRefit(vehicle)) {
                        AircraftRearmManager.onLoadoutConfigured(vehicle);
                     }
                  } else if (Intrinsics.areEqual(request.getOperation(), "HELMET")) {
                     INSTANCE.helmetReport(player, vehicle, lease, request, body);
                  } else if (request.getEpoch() != lease.getEpoch()) {
                     reply$default(INSTANCE, player, lease, false, "Controls refreshed; try again.", true, 4, null);
                  } else {
                     String var68 = null;
                     long _gameNow = player.serverLevel().getGameTime();
                     label403: {
                        label402: {
                           
                           String interval = request.getOperation();
                           switch (interval.hashCode()) {
                              case -1507297310:
                                 if (interval.equals("DESIGNATE_COMMIT")) {
                                    var68 = "commit";
                                    break label403;
                                 }
                                 break;
                              case 2690:
                                 if (interval.equals("TV")) {
                                    var68 = "tv";
                                    break label403;
                                 }
                                 break;
                              case 2158134:
                                 if (interval.equals("FIRE")) {
                                    var68 = "fire";
                                    break label403;
                                 }
                                 break;
                              case 2541176:
                                 if (interval.equals("SEEK")) {
                                    var68 = "seek";
                                    break label403;
                                 }
                                 break;
                              case 78897533:
                                 if (interval.equals("SIGHT")) {
                                    var68 = "sight";
                                    break label403;
                                 }
                                 break;
                              case 153257972:
                                 if (interval.equals("DESIGNATE")) {
                                    break label402;
                                 }
                                 break;
                              case 189790255:
                                 if (interval.equals("STABILIZE")) {
                                    var68 = "stabilize";
                                    break label403;
                                 }
                                 break;
                              case 1399603428:
                                 if (interval.equals("CLEAR_EXTRA_POINTS")) {
                                    break label402;
                                 }
                                 break;
                              case 1668377387:
                                 if (interval.equals("COMMAND")) {
                                    var68 = "command";
                                    break label403;
                                 }
                                 break;
                              case 1823369438:
                                 if (interval.equals("CLEAR_POINT")) {
                                    break label402;
                                 }
                           }

                           var68 = "edit";
                           break label403;
                        }

                        var68 = "point";
                     }

                     String bucket;
                     label386: {
                        label385: {
                           bucket = var68;
                           switch (bucket.hashCode()) {
                              case -1354815177:
                                 if (bucket.equals("commit")) {
                                    break label385;
                                 }
                                 break;
                              case 3714:
                                 if (bucket.equals("tv")) {
                                    break label385;
                                 }
                                 break;
                              case 3108362:
                                 if (bucket.equals("edit")) {
                                    var10000 = 5L;
                                    break label386;
                                 }
                           }

                           var10000 = 2L;
                           break label386;
                        }

                        var10000 = 0L;
                     }

                     long interval = var10000;
                     var10001 = lease.getLast().get(bucket);
                     if (_gameNow - (var10001 != null ? var10001 : -4611686018427387904L) < interval) {
                        if (Intrinsics.areEqual(bucket, "edit")) {
                           reply$default(INSTANCE, player, lease, false, "Please wait briefly before another change.", true, 4, null);
                        }
                     } else {
                        Long nowx = _gameNow;
                        lease.getLast().put(bucket, nowx);

                        try {
                           String e = request.getOperation();
                           switch (e.hashCode()) {
                              case -1507297310:
                                 if (!e.equals("DESIGNATE_COMMIT")) {
                                    break;
                                 }

                                 AircraftArmamentManager.PendingHold var79 = lease.getHold();
                                 if (var79 != null) {
                                    AircraftArmamentManager.PendingHold var58 = var79;
                                    int $i$a$_takeIf_AircraftArmamentManager$handle$hold$1 = 0;
                                    JsonElement var65 = body.get("Hold");
                                    AircraftArmamentManager.PendingHold var80 = (var65 != null ? var58.getId() == var65.getAsLong() : false)
                                          && _gameNow - var58.getTick() <= 200L
                                       ? var58
                                       : null;
                                    if (var80 != null) {
                                       AircraftArmamentManager.PendingHold hold = var80;
                                       JsonElement var87 = body.get("Mode");
                                       if (var87 != null) {
                                          String var88 = var87.getAsString();
                                          if (var88 != null) {
                                             String var61 = var88;
                                             int $i$a$_takeIf_AircraftArmamentManager$handle$6 = 0;
                                             boolean var21 = Intrinsics.areEqual(var61, "Primary") || Intrinsics.areEqual(var61, "Add");
                                             String var89 = var21 ? var61 : null;
                                             if ((var21 ? var61 : null) != null) {
                                                hold.setMode(var89);
                                                INSTANCE.settleHold(player, vehicle, lease);
                                                break;
                                             }
                                          }
                                       }

                                       throw new IllegalArgumentException("Invalid designation mode.");
                                    }
                                 }

                                 return;
                              case -583128060:
                                 if (e.equals("JETTISON")) {
                                    if (!INSTANCE.pilot(player, vehicle)) {
                                       int $i$a$_require_AircraftArmamentManager$handle$10 = 0;
                                       String var46 = "Only the pilot can jettison stores.";
                                       throw new IllegalArgumentException(var46.toString());
                                    }

                                    jettisonStores(player, vehicle);
                                 }
                                 break;
                              case 2690:
                                 if (e.equals("TV")) {
                                    AircraftTvGuidance.INSTANCE.command(player, vehicle, body);
                                 }
                                 break;
                              case 79397:
                                 if (e.equals("POD")) {
                                    boolean active = body.get("Active").getAsBoolean();
                                    if (active && pod(vehicle) == null) {
                                       int $i$a$_require_AircraftArmamentManager$handle$4 = 0;
                                       String var51 = "No targeting pod: fit one on a pylon.";
                                       throw new IllegalArgumentException(var51.toString());
                                    }

                                    lease.setPod(active);
                                    long var48 = lease.getDesignationGeneration();
                                    lease.setDesignationGeneration(var48 + 1L);
                                    var48 = lease.getStabilizeGeneration();
                                    lease.setStabilizeGeneration(var48 + 1L);
                                    lease.setHold(null);
                                    reply$default(INSTANCE, player, lease, false, null, false, 28, null);
                                 }
                                 break;
                              case 2158134:
                                 if (e.equals("FIRE")) {
                                    if (vehicle.usesGroundVehicleWeaponScheme()) {
                                       int $i$a$_require_AircraftArmamentManager$handle$9 = 0;
                                       String var44 = "Use the selected vehicle weapon slot to fire.";
                                       throw new IllegalArgumentException(var44.toString());
                                    }

                                    INSTANCE.fire(player, vehicle, body);
                                    INSTANCE.publish(vehicle);
                                 }
                                 break;
                              case 39250008:
                                 if (e.equals("LOAD_PRESET")) {
                                    String name = INSTANCE.presetName(body);
                                    CompoundTag saved = INSTANCE.presets(player, vehicle);
                                    if (!saved.contains(name, 10)) {
                                       int $i$a$_require_AircraftArmamentManager$handle$3 = 0;
                                       String var57 = "Preset not found.";
                                       throw new IllegalArgumentException(var57.toString());
                                    }

                                    AircraftArmamentManager var78 = INSTANCE;
                                    CompoundTag var86 = saved.getCompound(name);
                                    Intrinsics.checkNotNullExpressionValue(var86, "getCompound(...)");
                                    Pair var47 = var78.presetRequest(var86);
                                    JsonObject choices = (JsonObject)var47.component1();
                                    JsonObject counts = (JsonObject)var47.component2();
                                    JsonObject var17 = new JsonObject();
                                    int $i$a$_also_AircraftArmamentManager$handle$applyBody$1 = 0;
                                    var17.addProperty("Revision", INSTANCE.equipment(vehicle).getLong("Revision"));
                                    var17.add("Selections", (JsonElement)choices);
                                    var17.add("Counts", (JsonElement)counts);
                                    AircraftLoadoutCost.Plan plan = INSTANCE.apply(player, vehicle, var17, true);
                                    if (pod(vehicle) == null) {
                                       lease.setPod(false);
                                    }

                                    INSTANCE.publish(vehicle);
                                    reply$default(INSTANCE, player, lease, false, INSTANCE.fittedMessage("Preset equipped", plan), false, 20, null);
                                 }
                                 break;
                              case 62491470:
                                 if (e.equals("APPLY")) {
                                    AircraftLoadoutCost.Plan plan = apply$default(INSTANCE, player, vehicle, body, false, 8, null);
                                    if (pod(vehicle) == null) {
                                       lease.setPod(false);
                                    }

                                    INSTANCE.publish(vehicle);
                                    reply$default(INSTANCE, player, lease, false, INSTANCE.fittedMessage("Armament equipped", plan), false, 20, null);
                                 }
                                 break;
                              case 78897533:
                                 if (e.equals("SIGHT")) {
                                    JsonElement var77 = body.get("Active");
                                    boolean active = var77 != null ? var77.getAsBoolean() : false;
                                    int seat = vehicle.getSeatIndex((Entity)player);
                                    if (active
                                       && !AircraftSightPolicy.mayEnter(
                                          seat, vehicle.sightSeatIndex(), AircraftMissileLaunchers.weaponSeats(definition(vehicle))
                                       )) {
                                       int $i$a$_require_AircraftArmamentManager$handle$5 = 0;
                                       String var54 = "No targeting sight at this seat.";
                                       throw new IllegalArgumentException(var54.toString());
                                    }

                                    lease.setSight(active);
                                    lease.setSightSeat(active ? seat : -1);
                                    long var52 = lease.getDesignationGeneration();
                                    lease.setDesignationGeneration(var52 + 1L);
                                    lease.setHold(null);
                                    reply$default(INSTANCE, player, lease, false, null, false, 28, null);
                                 }
                                 break;
                              case 153257972:
                                 if (e.equals("DESIGNATE")) {
                                    designateAsync$default(INSTANCE, player, vehicle, lease, body, false, 16, null);
                                 }
                                 break;
                              case 189790255:
                                 if (e.equals("STABILIZE")) {
                                    boolean var76 = false;
                                    label343: {
                                       if (lease.getPod()) {
                                          JsonElement var75 = body.get("Pod");
                                          if (var75 != null ? var75.getAsBoolean() : false) {
                                             var76 = true;
                                             break label343;
                                          }
                                       }

                                       var76 = false;
                                    }

                                    if (!var76) {
                                       int $i$a$_require_AircraftArmamentManager$handle$7 = 0;
                                       String var40 = "Activate the targeting pod first.";
                                       throw new IllegalArgumentException(var40.toString());
                                    }

                                    INSTANCE.designateAsync(player, vehicle, lease, body, true);
                                 }
                                 break;
                              case 1242686433:
                                 if (e.equals("SAVE_PRESET")) {
                                    String namex = INSTANCE.presetName(body);
                                    CompoundTag choices = validateSelections$default(
                                       INSTANCE, vehicle, body.getAsJsonObject("Selections"), body.getAsJsonObject("Counts"), false, 8, null
                                    );
                                    CompoundTag savedx = INSTANCE.presets(player, vehicle);
                                    if (!savedx.contains(namex) && savedx.getAllKeys().size() >= 16) {
                                       int $i$a$_require_AircraftArmamentManager$handle$1 = 0;
                                       String var59 = "Preset limit reached (16).";
                                       throw new IllegalArgumentException(var59.toString());
                                    }

                                    CompoundTag proposed = savedx.copy();
                                    proposed.put(namex, (Tag)choices);
                                    if (proposed.toString().length() > 8192) {
                                       int $i$a$_require_AircraftArmamentManager$handle$2 = 0;
                                       String var62 = "Preset storage is full; delete an unused preset.";
                                       throw new IllegalArgumentException(var62.toString());
                                    }

                                    savedx.put(namex, (Tag)choices);
                                    reply$default(INSTANCE, player, lease, false, "Preset saved.", false, 20, null);
                                 }
                                 break;
                              case 1310536691:
                                 if (e.equals("DELETE_PRESET")) {
                                    INSTANCE.presets(player, vehicle).remove(INSTANCE.presetName(body));
                                    reply$default(INSTANCE, player, lease, false, "Preset deleted.", false, 20, null);
                                 }
                                 break;
                              case 1399603428:
                                 if (e.equals("CLEAR_EXTRA_POINTS")) {
                                    lease.setHold(null);
                                    AircraftDesignationData.Companion var73 = AircraftDesignationData.Companion;
                                    ServerLevel var84 = player.serverLevel();
                                    Intrinsics.checkNotNullExpressionValue(var84, "serverLevel(...)");
                                    AircraftDesignationData var74 = var73.get(var84);
                                    UUID var85 = vehicle.getUUID();
                                    Intrinsics.checkNotNullExpressionValue(var85, "getUUID(...)");
                                    if (var74.clearExtras(var85)) {
                                       publishPoint$default(INSTANCE, vehicle, false, 2, null);
                                       reply$default(INSTANCE, player, lease, false, "Extra laser points cleared: munitions follow point 1.", false, 20, null);
                                    } else {
                                       reply$default(INSTANCE, player, lease, false, "No extra laser points to clear.", false, 20, null);
                                    }
                                 }
                                 break;
                              case 1668377387:
                                 if (e.equals("COMMAND")) {
                                    AircraftManualCommand.INSTANCE.accept(vehicle, player, body, _gameNow);
                                 }
                                 break;
                              case 1823369438:
                                 if (e.equals("CLEAR_POINT")) {
                                    long var12 = lease.getDesignationGeneration();
                                    lease.setDesignationGeneration(var12 + 1L);
                                    lease.setHold(null);
                                    AircraftDesignationData.Companion var71 = AircraftDesignationData.Companion;
                                    ServerLevel var82 = player.serverLevel();
                                    Intrinsics.checkNotNullExpressionValue(var82, "serverLevel(...)");
                                    AircraftDesignationData var72 = var71.get(var82);
                                    UUID var83 = vehicle.getUUID();
                                    Intrinsics.checkNotNullExpressionValue(var83, "getUUID(...)");
                                    if (!var72.put(var83, null, null)) {
                                       int $i$a$_require_AircraftArmamentManager$handle$8 = 0;
                                       String var37 = "Designation storage is full.";
                                       throw new IllegalArgumentException(var37.toString());
                                    }

                                    publishPoint$default(INSTANCE, vehicle, false, 2, null);
                                 }
                           }
                        } catch (IllegalArgumentException var22) {
                           Object var70 = null;
                           String var91;
                           label318: {
                              var70 = INSTANCE;
                              var91 = var22.getMessage();
                              if (var91 != null) {
                                 var91 = StringsKt.take(var91, 160);
                                 if (var91 != null) {
                                    break label318;
                                 }
                              }

                              var91 = "Invalid armament request.";
                           }

                           reply$default(((AircraftArmamentManager)var70), player, lease, false, var91, true, 4, null);
                        } catch (Exception var23) {
                           long nowxx = System.nanoTime();
                           if (lastRequestFailureLog == 0L || nowxx - lastRequestFailureLog >= 10000000000L) {
                              lastRequestFailureLog = nowxx;
                              Mod.LOGGER
                                 .warn(
                                    "Aircraft armament request {} failed for player {} (repeats suppressed for 10 s)",
                                    request.getOperation(),
                                    player.getGameProfile().getName(),
                                    var23
                                 );
                           }

                           reply$default(INSTANCE, player, lease, false, "Invalid armament request.", true, 4, null);
                        }
                     }
                  }
               } else {
                  INSTANCE.logDroppedRequest(player, request.getOperation(), "not authorized in current seat");
               }
            }
         }
      }
   }

   private final String presetName(JsonObject body) {
      boolean var15 = false;
      String var13;
      label48: {
         JsonElement var10000 = body.get("Name");
         if (var10000 != null) {
            var13 = var10000.getAsString();
            if (var13 != null) {
               var13 = StringsKt.trim(var13).toString();
               if (var13 != null) {
                  break label48;
               }
            }
         }

         var13 = "";
      }

      String name;
      label41: {
         name = var13;
         int $this$none$iv = name.length();
         if (1 <= $this$none$iv ? $this$none$iv < 33 : false) {
            boolean var14 = false;
            CharSequence $this$none$ivx = name;
            int $i$f$none = 0;
            int var5 = 0;

            while (true) {
               if (var5 >= $this$none$ivx.length()) {
                  var14 = true;
                  break;
               }

               char element$iv = $this$none$ivx.charAt(var5);
               int $i$a$_none_AircraftArmamentManager$presetName$1 = 0;
               if (Character.isISOControl(element$iv)) {
                  var14 = false;
                  break;
               }

               var5++;
            }

            if (var14) {
               var15 = true;
               break label41;
            }
         }

         var15 = false;
      }

      if (!var15) {
         int $i$a$_require_AircraftArmamentManager$presetName$2 = 0;
         String var11 = "Use a preset name of 1-32 characters.";
         throw new IllegalArgumentException(var11.toString());
      } else {
         return name;
      }
   }

   private final CompoundTag validateSelections(VehicleEntity vehicle, JsonObject choices, JsonObject rawCounts, boolean savedPreset) {
      if (choices == null || choices.size() > 32) {
         int $i$a$_require_AircraftArmamentManager$validateSelections$1 = 0;
         String var39 = "Invalid loadout.";
         throw new IllegalArgumentException(var39.toString());
      } else {
         CompoundTag counts = null;
         Object definition = null;
         boolean var134 = false;
         JsonObject var10001 = definition(vehicle);
         Intrinsics.checkNotNull(var10001);
         Iterable $this$associateBy$iv = this.mounts(var10001);
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;

         for (Object element$iv$iv : $this$associateBy$iv) {
            JsonObject massErrors = (JsonObject)element$iv$iv;
            int $i$a$_associateBy_AircraftArmamentManager$validateSelections$available$1 = 0;
            destination$iv$iv.put(massErrors.get("Id").getAsString(), element$iv$iv);
         }

         Map available = destination$iv$iv;
         CompoundTag nbt = new CompoundTag();
         AircraftGunTurrets var10000 = AircraftGunTurrets.INSTANCE;
         var10001 = definition(vehicle);
         Intrinsics.checkNotNull(var10001);
         Set turrets = var10000.defaults(var10001).keySet();

         for (Entry currentlySelected : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)choices.entrySet()) {
            Intrinsics.checkNotNull(currentlySelected);
            String key = (String)currentlySelected.getKey();
            JsonElement entry = (JsonElement)currentlySelected.getValue();
            JsonObject pair = (JsonObject)available.get(key);
            if (pair == null) {
               int $i$a$_require_AircraftArmamentManager$validateSelections$2 = 0;
               String var68 = "Unknown hardpoint: " + key;
               throw new IllegalArgumentException(var68.toString());
            }

            String id = entry.getAsString();
            Intrinsics.checkNotNull(id);
            if (id.length() <= 0 && turrets.contains(key)) {
               int $i$a$_require_AircraftArmamentManager$validateSelections$3 = 0;
               String var81 = pair.get("Name").getAsString() + " always carries one of its fits.";
               throw new IllegalArgumentException(var81.toString());
            }

            if (id.length() != 0) {
               if (!this.allowed(pair, id)) {
                  int $i$a$_require_AircraftArmamentManager$validateSelections$4 = 0;
                  String var79 = "Store is not approved for " + key + ".";
                  throw new IllegalArgumentException(var79.toString());
               }

               nbt.putString(key, id);
            }
         }

         for (String keyx : (java.lang.Iterable<String>)(turrets)) {
            if (!nbt.contains(keyx)) {
               $i$f$associateByTo = 0;
               String var50 = "Choose a fit for " + ((JsonObject)MapsKt.getValue(available, keyx)).get("Name").getAsString() + ".";
               throw new IllegalArgumentException(var50.toString());
            }
         }

         JsonObject currentlySelected;
         label290: {
            JsonObject var130 = definition(vehicle);
            Intrinsics.checkNotNull(var130);
            definition = var130;
            currentlySelected = this.selection(vehicle);
            AircraftArmamentRegistry var131 = AircraftArmamentRegistry.INSTANCE;
            Set var10002 = nbt.getAllKeys();
            Intrinsics.checkNotNullExpressionValue(var10002, "getAllKeys(...)");
            var131.validateMountConflicts(((JsonObject)definition), var10002);
            counts = new CompoundTag();
            if (rawCounts != null) {
               Set var132 = rawCounts.entrySet();
               Intrinsics.checkNotNullExpressionValue(var132, "entrySet(...)");
               var $this$all$iv = var132;
               int $i$f$all = 0;
               boolean var133;
               if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                  var133 = true;
               } else {
                  Iterator var62 = $this$all$iv.iterator();

                  while (true) {
                     if (!var62.hasNext()) {
                        var133 = true;
                        break;
                     }

                     Object element$iv = var62.next();
                     Entry it = (Entry)element$iv;
                     int $i$a$_all_AircraftArmamentManager$validateSelections$6 = 0;
                     if (!nbt.getAllKeys().contains(it.getKey())) {
                        var133 = false;
                        break;
                     }
                  }
               }

               if (!var133) {
                  var134 = false;
                  break label290;
               }
            }

            var134 = true;
         }

         if (!var134) {
            int $i$a$_require_AircraftArmamentManager$validateSelections$7 = 0;
            String var60 = "Count without equipped store.";
            throw new IllegalArgumentException(var60.toString());
         } else {
            for (String keyxx : nbt.getAllKeys()) {
               Integer var137 = null;
               JsonObject store;
               label272: {
                  JsonObject _storeObj = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(nbt.getString(keyxx)));
                  Intrinsics.checkNotNull(_storeObj);
                  store = _storeObj;
                  if (rawCounts != null) {
                     JsonElement var136 = rawCounts.get(keyxx);
                     if (var136 != null) {
                        JsonElement it = var136;
                        int $i$a$_let_AircraftArmamentManager$validateSelections$requestedCount$1 = 0;
                        if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
                           int $i$a$_require_AircraftArmamentManager$validateSelections$requestedCount$1$1 = 0;
                           String var107 = "Invalid rack quantity.";
                           throw new IllegalArgumentException(var107.toString());
                        }

                        var137 = it.getAsBigDecimal().intValueExact();
                        break label272;
                     }
                  }

                  var137 = null;
               }

               Integer requestedCount = var137;
               JsonElement var138 = store.get("FixedRackCount");
               Integer authoredCount = var138 != null ? var138.getAsInt() : null;
               int var139;
               if (savedPreset) {
                  int var93 = requestedCount != null ? requestedCount : (authoredCount != null ? authoredCount : 1);
                  int $i$a$_also_AircraftArmamentManager$validateSelections$count$1 = 0;
                  if (authoredCount != null && var93 != authoredCount) {
                     int $i$a$_require_AircraftArmamentManager$validateSelections$count$1$1 = 0;
                     String var112 = "Saved rack no longer matches its fixed store.";
                     throw new IllegalArgumentException(var112.toString());
                  }

                  var139 = var93;
               } else {
                  Object var154 = null;
                  AircraftPylonRacks var140 = AircraftPylonRacks.INSTANCE;
                  
                  String var157;
                  boolean var159;
                  int var10003;
                  label258: {
                     
                     JsonElement var153 = currentlySelected.get(keyxx);
                     var154 = var153 != null ? var153.getAsString() : null;
                     var157 = nbt.getString(keyxx);
                     Intrinsics.checkNotNullExpressionValue(var157, "getString(...)");
                     Intrinsics.checkNotNull(keyxx);
                     var10003 = this.rackCount(vehicle, keyxx);
                     JsonElement var10006 = ((JsonObject)MapsKt.getValue(available, keyxx)).get("Internal");
                     if (var10006 != null ? var10006.getAsBoolean() : false) {
                        JsonElement var158 = ((JsonObject)MapsKt.getValue(available, keyxx)).get("QuantitySelectable");
                        if (var158 != null ? var158.getAsBoolean() : true) {
                           var159 = true;
                           break label258;
                        }
                     }

                     var159 = false;
                  }

                  var139 = var140.selectionCopies((String)var154, var157, var10003, requestedCount, authoredCount, var159);
               }

               int count = var139;
               if (1 <= count ? count > AircraftPylonRacks.INSTANCE.maxCopies(((JsonObject)definition), (JsonObject)MapsKt.getValue(available, keyxx), store) : true) {
                  int $i$a$_require_AircraftArmamentManager$validateSelections$8 = 0;
                  String var99 = "Rack limit exceeded on " + keyxx + ".";
                  throw new IllegalArgumentException(var99.toString());
               }

               counts.putInt(keyxx, count);
            }

            CompoundTag var57 = new CompoundTag();
            int $i$a$_also_AircraftArmamentManager$validateSelections$validated$1 = 0;
            var57.put("Selections", (Tag)nbt);
            var57.put("Counts", (Tag)counts);
            if (available.isEmpty()) {
               return var57;
            } else {
               Set var141 = nbt.getAllKeys();
               Intrinsics.checkNotNullExpressionValue(var141, "getAllKeys(...)");
               Iterable $this$associateWith$iv = var141;
               $i$a$_also_AircraftArmamentManager$validateSelections$validated$1 = 0;
               LinkedHashMap result$iv = new LinkedHashMap(
                  RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
               );
               int $i$f$associateWithTo = 0;

               for (Object element$iv$iv : $this$associateWith$iv) {
                  Map var142 = result$iv;
                  String var113 = (String)element$iv$iv;
                  Map var32 = var142;
                  int $i$a$_associateWith_AircraftArmamentManager$validateSelections$selected$1 = 0;
                  JsonObject var34 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(nbt.getString(var113)));
                  Intrinsics.checkNotNull(var34);
                  var32.put(element$iv$iv, var34);
               }

               Map selected = result$iv;
               $this$associateWith$iv = selected.values();
               $i$a$_also_AircraftArmamentManager$validateSelections$validated$1 = 0;
               boolean var147;
               if ($this$associateWith$iv instanceof Collection && ((Collection)$this$associateWith$iv).isEmpty()) {
                  var147 = true;
               } else {
                  Iterator var85 = $this$associateWith$iv.iterator();

                  while (true) {
                     boolean var146 = false;
                     if (!var85.hasNext()) {
                        var147 = true;
                        break;
                     }

                     label230: {
                        Object element$iv = var85.next();
                        JsonObject it = (JsonObject)element$iv;
                        int $i$a$_all_AircraftArmamentManager$validateSelections$9 = 0;
                        if (!AircraftGunTurrets.isTurret(it)) {
                           JsonElement var144 = it.get("MassKg");
                           boolean var145;
                           if (var144 == null) {
                              var145 = false;
                           } else {
                              double mass = var144.getAsDouble();
                              int $i$a$_let_AircraftArmamentManager$validateSelections$9$1 = 0;
                              var145 = mass > 0.0 && !Double.isInfinite(mass) && !Double.isNaN(mass);
                           }

                           if (!var145) {
                              var146 = false;
                              break label230;
                           }
                        }

                        var146 = true;
                     }

                     if (!var146) {
                        var147 = false;
                        break;
                     }
                  }
               }

               if (!var147) {
                  $i$a$_also_AircraftArmamentManager$validateSelections$validated$1 = 0;
                  String var77 = "Store mass is not authored.";
                  throw new IllegalArgumentException(var77.toString());
               } else {
                  Set var148 = nbt.getAllKeys();
                  Intrinsics.checkNotNullExpressionValue(var148, "getAllKeys(...)");
                  Iterable $this$associateWith$ivx = var148;
                  int $i$f$associateWith = 0;
                  LinkedHashMap result$ivx = new LinkedHashMap(
                     RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$ivx, 10)), 16)
                  );
                  int $i$f$associateWithTox = 0;

                  for (Object element$iv$iv : $this$associateWith$ivx) {
                     Map var149 = result$ivx;
                     String var118 = (String)element$iv$iv;
                     Map var125 = var149;
                     int $i$a$_associateWith_AircraftArmamentManager$validateSelections$countsMap$1 = 0;
                     Integer var128 = counts.getInt(var118);
                     var125.put(element$iv$iv, var128);
                  }

                  Map countsMap = result$ivx;
                  List massErrors = AircraftArmamentRegistry.INSTANCE.validateLoadoutMass(((JsonObject)definition), selected, countsMap);
                  AircraftLoadoutRules var150 = AircraftArmamentRegistry.INSTANCE.loadoutRules(((JsonObject)definition));
                  Set var155 = nbt.getAllKeys();
                  Intrinsics.checkNotNullExpressionValue(var155, "getAllKeys(...)");
                  Iterable var91 = var155;
                  AircraftLoadoutRules var126 = var150;
                  $i$f$associateWithTo = 0;
                  LinkedHashMap result$ivxx = new LinkedHashMap(
                     RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var91, 10)), 16)
                  );
                  int $i$f$associateWithToxx = 0;

                  for (Object element$iv$iv : var91) {
                     Map var151 = result$ivxx;
                     String p0 = (String)element$iv$iv;
                     Map var33 = var151;
                     int $i$a$_associateWith_AircraftArmamentManager$validateSelections$ruleErrors$1 = 0;
                     String var35 = nbt.getString(p0);
                     var33.put(element$iv$iv, var35);
                  }

                  Map var127 = result$ivxx;
                  $i$f$associateWithTo = 0;
                  Map destination$iv$ivx = new LinkedHashMap(MapsKt.mapCapacity(selected.size()));
                  $i$f$associateWithToxx = 0;
                  Iterable $this$associateByTo$iv$iv$iv = selected.entrySet();
                  int $i$f$associateByTox = 0;

                  for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
                     Entry it$iv$iv = (Entry)element$iv$iv$iv;
                     int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
                     var10001 = (JsonObject)it$iv$iv.getKey();
                     Entry var28 = (Entry)element$iv$iv$iv;
                     Object var129 = var10001;
                     int $i$a$_mapValues_AircraftArmamentManager$validateSelections$ruleErrors$2 = 0;
                     String keyxx = (String)var28.getKey();
                     JsonObject storex = (JsonObject)var28.getValue();
                     Double var36 = AircraftArmamentRegistry.INSTANCE.selectionMassKg(storex, counts.getInt(keyxx))
                        * AircraftArmamentRegistry.INSTANCE.storePositions((JsonObject)MapsKt.getValue(available, keyxx), storex).size();
                     destination$iv$ivx.put(var129, var36);
                  }

                  List ruleErrors = var126.evaluate(var127, destination$iv$ivx);
                  List allErrors = CollectionsKt.plus(massErrors, ruleErrors);
                  if (!allErrors.isEmpty()) {
                     $i$f$associateWithTox = 0;
                     String var105 = CollectionsKt.joinToString(allErrors, " ", "", "", -1, "...", null);
                     throw new IllegalArgumentException(var105.toString());
                  } else {
                     return var57;
                  }
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static CompoundTag validateSelections$default(
      AircraftArmamentManager var0, VehicleEntity var1, JsonObject var2, JsonObject var3, boolean var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = false;
      }

      return var0.validateSelections(var1, var2, var3, var4);
   }

   private final AircraftLoadoutCost.Plan apply(ServerPlayer player, VehicleEntity vehicle, JsonObject body, boolean savedPreset) {
      if (!AircraftLoadoutAccess.canRefit(vehicle)) {
         int $i$a$_require_AircraftArmamentManager$apply$1 = 0;
         String var20 = "Stop the aircraft on the ground before fitting weapons.";
         throw new IllegalArgumentException(var20.toString());
      } else {
         CompoundTag state = this.equipment(vehicle);
         JsonElement var10000 = body.get("Revision");
         if (var10000 != null ? var10000.getAsLong() != state.getLong("Revision") : true) {
            int $i$a$_require_AircraftArmamentManager$apply$2 = 0;
            String var22 = "Loadout changed; reopen the editor.";
            throw new IllegalArgumentException(var22.toString());
         } else {
            CompoundTag choices = this.validateSelections(vehicle, body.getAsJsonObject("Selections"), body.getAsJsonObject("Counts"), savedPreset);
            AircraftLoadoutCost.Plan plan = loadoutPlan$default(this, player, vehicle, choices, null, false, 24, null);
            this.settle(player, plan);
            state.put("Selections", (Tag)choices.getCompound("Selections"));
            state.put("Counts", (Tag)choices.getCompound("Counts"));
            state.putLong("Revision", state.getLong("Revision") + 1L);
            CompoundTag var8 = new CompoundTag();
            CompoundTag paid = var8;
            String var17 = "Paid";
            int $i$a$_also_AircraftArmamentManager$apply$3 = 0;

            for (String key : choices.getCompound("Selections").getAllKeys()) {
               Intrinsics.checkNotNull(key);
               Integer var13 = plan.paid(key);
               int it = var13.intValue();
               int $i$a$_takeIf_AircraftArmamentManager$apply$3$1 = 0;
               Integer var25 = it > 0 ? var13 : null;
               if ((it > 0 ? var13 : null) != null) {
                  it = var25.intValue();
                  $i$a$_takeIf_AircraftArmamentManager$apply$3$1 = 0;
                  paid.putInt(key, it);
               }
            }

            Unit var18 = Unit.INSTANCE;
            state.put(var17, (Tag)var8);
            state.remove("Fired");
            state.remove("LastFire");
            state.remove("GroupCursor");
            AircraftMissileLauncher.INSTANCE.clear(vehicle);
            AircraftRocketPodOrder.INSTANCE.clear(vehicle);
            selectGuns$default(this, vehicle, null, 2, null);
            AircraftRearmManager.onLoadoutConfigured(vehicle);
            return plan;
         }
      }
   }

   // $VF: synthetic method
   static AircraftLoadoutCost.Plan apply$default(
      AircraftArmamentManager var0, ServerPlayer var1, VehicleEntity var2, JsonObject var3, boolean var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = false;
      }

      return var0.apply(var1, var2, var3, var4);
   }

   @JvmStatic
   public static final int equipDefaultPreset(@NotNull VehicleEntity vehicle, @NotNull String roleOrName) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(roleOrName, "roleOrName");
      JsonObject var10000 = definition(vehicle);
      if (var10000 == null) {
         return 0;
      } else {
         JsonObject def = var10000;
         ResourceLocation var12 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
         if (var12 == null) {
            return 0;
         } else {
            ResourceLocation typeLoc = var12;
            Map var13 = AircraftDefaultPresets.selectionsForRole(typeLoc, roleOrName);
            if (var13 == null) {
               return 0;
            } else {
               Map selections = var13;
               CompoundTag preset = AircraftDefaultPresets.INSTANCE.toPresetCompound$superbwarfare(def, selections);
               AircraftArmamentManager var6 = INSTANCE;

               Object $this$equipDefaultPreset_u24lambda_u24168;
               try {
                  int $i$a$_runCatching_AircraftArmamentManager$equipDefaultPreset$1 = 0;
                  CompoundTag var10002 = preset.getCompound("Selections");
                  Intrinsics.checkNotNullExpressionValue(var10002, "getCompound(...)");
                  CompoundTag var10003 = preset.getCompound("Counts");
                  Intrinsics.checkNotNullExpressionValue(var10003, "getCompound(...)");
                  $this$equipDefaultPreset_u24lambda_u24168 = ((Object)(var6.adminRestore$superbwarfare(vehicle, var10002, var10003)));
               } catch (Throwable var9) {
                  $this$equipDefaultPreset_u24lambda_u24168 = ((Object)(ResultKt.createFailure(var9)));
               }

               Integer var11 = 0;
               return ((Number)((($this$equipDefaultPreset_u24lambda_u24168) instanceof kotlin.Result.Failure) ? var11 : $this$equipDefaultPreset_u24lambda_u24168))
                  .intValue();
            }
         }
      }
   }

   @JvmStatic
   public static final void setExternalDesignation(@NotNull VehicleEntity vehicle, @Nullable Vec3 point, @Nullable VehicleEntity target) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Level var4 = vehicle.level();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) != null) {
         ServerLevel level = var10000;
         AircraftDesignationData var5 = AircraftDesignationData.Companion.get(level);
         UUID var10001 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         if (var5.put(var10001, point, target)) {
            publishPoint$default(INSTANCE, vehicle, false, 2, null);
         }
      }
   }

   // $VF: synthetic method
   public static void setExternalDesignation$default(VehicleEntity var0, Vec3 var1, VehicleEntity var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = null;
      }

      setExternalDesignation(var0, var1, var2);
   }

   public final int adminRestore$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull CompoundTag selections, @NotNull CompoundTag counts) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(counts, "counts");
      if (definition(vehicle) == null) {
         int $i$a$_requireNotNull_AircraftArmamentManager$adminRestore$1 = 0;
         String var12 = "This vehicle has no pylons.";
         throw new IllegalArgumentException(var12.toString());
      } else {
         JsonObject rackCounts = new JsonObject();
         JsonObject j = rackCounts;
         int $i$a$_also_AircraftArmamentManager$adminRestore$choices$1 = 0;

         for (String k : selections.getAllKeys()) {
            j.addProperty(k, selections.getString(k));
         }

         j = new JsonObject();
         JsonObject jx = j;
         int $i$a$_also_AircraftArmamentManager$adminRestore$rackCounts$1 = 0;

         for (String k : counts.getAllKeys()) {
            if (selections.contains(k)) {
               jx.addProperty(k, counts.getInt(k));
            }
         }

         CompoundTag validated = this.validateSelections(vehicle, rackCounts, j, true);
         CompoundTag state = this.equipment(vehicle);
         state.put("Selections", (Tag)validated.getCompound("Selections"));
         state.put("Counts", (Tag)validated.getCompound("Counts"));
         state.putLong("Revision", state.getLong("Revision") + 1L);
         state.remove("Paid");
         state.remove("Fired");
         state.remove("LastFire");
         state.remove("GroupCursor");
         AircraftMissileLauncher.INSTANCE.clear(vehicle);
         AircraftRocketPodOrder.INSTANCE.clear(vehicle);
         selectGuns$default(this, vehicle, null, 2, null);

         for (String weaponName : CollectionsKt.toList(vehicle.getGunDataMap().keySet())) {
            vehicle.modifyGunData(weaponName, AircraftArmamentManager::adminRestore$lambda$172);
         }

         vehicle.setChanged();
         AircraftRearmManager.onLoadoutConfigured(vehicle);
         this.publish(vehicle);
         return validated.getCompound("Selections").getAllKeys().size();
      }
   }

   private final void fire(ServerPlayer player, VehicleEntity vehicle, JsonObject body) {
      if (!vehicle.isVehicleActionFireAllowed()) {
         int $i$a$_require_AircraftArmamentManager$fire$1 = 0;
         String var35 = "Weapon systems cannot fire now.";
         throw new IllegalArgumentException(var35.toString());
      } else {
         JsonObject var10001 = definition(vehicle);
         Intrinsics.checkNotNull(var10001);
         Iterable $this$firstOrNull$iv = this.mounts(var10001);
         int $i$f$firstOrNull = 0;
         Iterator category = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (category.hasNext()) {
               Object element$iv = category.next();
               JsonObject it = (JsonObject)element$iv;
               int $i$a$_firstOrNull_AircraftArmamentManager$fire$pair$1 = 0;
               var10000 = it.get("Id").getAsString();
               JsonElement var84 = body.get("Pair");
               if (!Intrinsics.areEqual(var10000, var84 != null ? var84.getAsString() : null)) {
                  continue;
               }

               var10000 = (JsonElement)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         JsonObject pair = (JsonObject)var10000;
         if (pair == null) {
            $i$f$firstOrNull = 0;
            String var38 = "Choose a hardpoint.";
            throw new IllegalArgumentException(var38.toString());
         } else {
            JsonElement _selEl = this.selection(vehicle).get(pair.get("Id").getAsString()); String id = _selEl != null ? _selEl.getAsString() : null;
            if (id == null || !this.allowed(pair, id)) {
               int $i$a$_require_AircraftArmamentManager$fire$3 = 0;
               String var41 = "No store equipped.";
               throw new IllegalArgumentException(var41.toString());
            } else {
               var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(id));
               Intrinsics.checkNotNull(var10000);
               JsonObject store = (JsonObject)var10000;
               String categoryx = store.get("Category").getAsString();
               String[] var43 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE"};
               boolean guidedMissile = SetsKt.setOf(var43).contains(categoryx) && store.has("Guidance");
               boolean bomb = Intrinsics.areEqual(categoryx, "BOMB") && store.has("Bomb");
               boolean cruise = Intrinsics.areEqual(categoryx, "CRUISE") && store.has("Flight");
               if (Intrinsics.areEqual(categoryx, "TARGETING_POD")) {
                  int $i$a$_require_AircraftArmamentManager$fire$4 = 0;
                  String var54 = "A targeting pod is a sensor, not a weapon.";
                  throw new IllegalArgumentException(var54.toString());
               } else {
                  boolean var78 = false;
                  label204: {
                     String[] weapon = new String[]{"VISUAL_ONLY", "TARGETING_POD", "ELECTRONIC_SUPPORT", "ECM_POD", "FUEL_TANK"};
                     if (!SetsKt.setOf(weapon).contains(categoryx)) {
                        weapon = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "BOMB", "CRUISE"};
                        if (!SetsKt.setOf(weapon).contains(categoryx) || guidedMissile || bomb || cruise) {
                           var78 = true;
                           break label204;
                        }
                     }

                     var78 = false;
                  }

                  if (!var78) {
                     int $i$a$_require_AircraftArmamentManager$fire$5 = 0;
                     String var52 = "This store has no firing function.";
                     throw new IllegalArgumentException(var52.toString());
                  } else if (!VehicleWeaponRuntimeKt.permitsLandingGearShot(
                     AircraftMountGearInterlock.INSTANCE.required(pair), vehicle.getGearUp(), vehicle.getSynchedGearRot()
                  )) {
                     int $i$a$_require_AircraftArmamentManager$fire$6 = 0;
                     String var50 = "Retract the landing gear to release from " + pair.get("Name").getAsString() + ".";
                     throw new IllegalArgumentException(var50.toString());
                  } else {
                     String weapon = (String)CollectionsKt.singleOrNull(this.nativeWeapons$superbwarfare(pair, id));
                     String[] weaponId = new String[]{"LASER_GUIDED", "COMMAND_GUIDED"};
                     if (SetsKt.setOf(weaponId).contains(categoryx) || guidedMissile || bomb || cruise) {
                        String var81 = null;
                        String weaponIdx = "AircraftStore:" + pair.get("Id").getAsString();
                        int seat = AircraftMissileLaunchers.releasingSeat(definition(vehicle), this.effectiveSeat(player, vehicle));
                        String[] selectedGroup = new String[]{vehicle.getGunName(seat), null};
                        String[] var79 = selectedGroup;
                        byte var85 = 1;
                        Integer var10002 = vehicle.getSecondaryWeaponIndex(seat);
                        String var86;
                        if (var10002 != null) {
                           int key = var10002.intValue();
                           byte var31 = 1;
                           int $i$a$_let_AircraftArmamentManager$fire$equipped$1 = 0;
                           String var32 = vehicle.getGunName(seat, key);
                           var79 = selectedGroup;
                           var85 = var31;
                           var86 = var32;
                        } else {
                           var86 = null;
                        }

                        List equipped;
                        label186: {
                           var79[var85] = var86;
                           equipped = CollectionsKt.listOfNotNull(selectedGroup);
                           AircraftWeaponGroups.Group var80 = this.groupFor$superbwarfare(vehicle, weaponIdx);
                           if (var80 != null) {
                              var81 = var80.getRepresentative();
                              if (var81 != null) {
                                 break label186;
                              }
                           }

                           var81 = weaponIdx;
                        }

                        String selectedGroupx = var81;
                        if (!equipped.contains(selectedGroupx)) {
                           int $i$a$_require_AircraftArmamentManager$fire$9 = 0;
                           String var62 = "Select this store in a weapon slot first.";
                           throw new IllegalArgumentException(var62.toString());
                        } else {
                           boolean var82 = false;
                           if (guidedMissile) {
                              int lock = AircraftMissileLauncher.INSTANCE
                                 .update(vehicle, player, selectedGroupx, store, this.helmetLine(vehicle, player, selectedGroupx, store));
                              if (lock < 0) {
                                 int $i$a$_require_AircraftArmamentManager$fire$10 = 0;
                                 String var67 = "Compatible Fire From Above missile support is unavailable.";
                                 throw new IllegalArgumentException(var67.toString());
                              }

                              if (lock != 2) {
                                 int $i$a$_require_AircraftArmamentManager$fire$11 = 0;
                                 String var65 = "Hold the target in the seeker cone until locked.";
                                 throw new IllegalArgumentException(var65.toString());
                              }
                           }

                           Vec3 launchForward = guidedMissile ? this.helmetLaunchForward(vehicle, selectedGroupx, store) : null;
                           CompoundTag state = this.equipment(vehicle);
                           String key = pair.get("Id").getAsString();
                           CompoundTag fired = state.getCompound("Fired");

                           int used;
                           for (used = fired.getInt(key); used >= 0; used++) {
                              Intrinsics.checkNotNull(key);
                              if (used >= this.mountCapacity$superbwarfare(vehicle, key)
                                 || !AircraftWreckBreakup.detachedAt(
                                    vehicle, AircraftPylonRacks.INSTANCE.launchPosition(pair, store, this.rackCount(vehicle, key), used, id)
                                 )) {
                                 break;
                              }
                           }

                           label171: {
                              if (used >= 0) {
                                 Intrinsics.checkNotNull(key);
                                 if (used < this.mountCapacity$superbwarfare(vehicle, key)) {
                                    var82 = true;
                                    break label171;
                                 }
                              }

                              var82 = false;
                           }

                           if (!var82) {
                              int $i$a$_require_AircraftArmamentManager$fire$12 = 0;
                              String var70 = "Hardpoint is empty; refit on the ground.";
                              throw new IllegalArgumentException(var70.toString());
                           } else {
                              CompoundTag times = state.getCompound("LastFire");
                              long now = player.serverLevel().getGameTime();
                              if (times.contains(key) && now - times.getLong(key) < 2L) {
                                 int $i$a$_require_AircraftArmamentManager$fire$13 = 0;
                                 String var72 = "Launcher is cycling.";
                                 throw new IllegalArgumentException(var72.toString());
                              } else {
                                 int posIndex = used % AircraftArmamentRegistry.INSTANCE.mountPositions(pair).size();
                                 AircraftPylonRacks var83 = AircraftPylonRacks.INSTANCE;
                                 Intrinsics.checkNotNull(key);
                                 Vec3 neutralMount = var83.launchPosition(pair, store, this.rackCount(vehicle, key), used, id);
                                 Vec3 mount = vehicle.hasVariableWingSweep()
                                    ? AircraftMountSweep.Companion.positionAtFraction(pair, posIndex, neutralMount, vehicle.getSynchedWingSweep())
                                    : AircraftMountSweep.Companion.position(pair, posIndex, neutralMount, vehicle.getDeltaMovement().length());
                                 if (AircraftWreckBreakup.detachedAt(vehicle, mount)) {
                                    int $i$a$_require_AircraftArmamentManager$fire$14 = 0;
                                    String var73 = "This weapon station was detached with the wing.";
                                    throw new IllegalArgumentException(var73.toString());
                                 } else {
                                    Vec3 offset = AircraftPylonRacks.INSTANCE.launchOffset(pair, store, this.rackCount(vehicle, key), used, id);
                                    if (!AircraftSensorTelemetry.INSTANCE
                                       .launch(vehicle, player, selectedGroupx, store, () -> AircraftArmamentManager.fire$lambda$189(guidedMissile, vehicle, player, selectedGroupx, mount, store, offset, launchForward, bomb, cruise))) {
                                       int $i$a$_require_AircraftArmamentManager$fire$16 = 0;
                                       String var74 = "Munition release failed or launch conditions changed.";
                                       throw new IllegalArgumentException(var74.toString());
                                    } else {
                                       fired.putInt(key, used + 1);
                                       state.put("Fired", (Tag)fired);
                                       times.putLong(key, now);
                                       state.put("LastFire", (Tag)times);
                                       state.putLong("Revision", state.getLong("Revision") + 1L);
                                    }
                                 }
                              }
                           }
                        }
                     } else if (weapon == null) {
                        int $i$a$_require_AircraftArmamentManager$fire$7 = 0;
                        String var57 = "This store has no firing implementation yet.";
                        throw new IllegalArgumentException(var57.toString());
                     } else if (!vehicle.vehicleShootResult((LivingEntity)player, weapon).isAccepted()) {
                        int $i$a$_require_AircraftArmamentManager$fire$8 = 0;
                        String var55 = "Weapon cannot fire now.";
                        throw new IllegalArgumentException(var55.toString());
                     }
                  }
               }
            }
         }
      }
   }

   private final void designateAsync(ServerPlayer player, VehicleEntity vehicle, AircraftArmamentManager.Lease lease, JsonObject body, boolean stabilizeOnly) {
      if (!stabilizeOnly || !lease.getStabilizing()) {
         if (!stabilizeOnly && lease.getDesignating()) {
            int $i$a$_require_AircraftArmamentManager$designateAsync$1 = 0;
            String var30 = "Laser is measuring terrain; please wait.";
            throw new IllegalArgumentException(var30.toString());
         } else {
            boolean var82 = false;
            Vec3 var79 = null;
            Object var81 = null;
            long var66;
            if (stabilizeOnly) {
               JsonElement var10000 = body.get("StabilizeRequest");
               if (var10000 == null) {
                  int $i$a$_requireNotNull_AircraftArmamentManager$designateAsync$stabilizeRequest$1 = 0;
                  String var31 = "Missing stabilization request.";
                  throw new IllegalArgumentException(var31.toString());
               }

               var66 = var10000.getAsLong();
            } else {
               var66 = -1L;
            }

            long stabilizeRequest = var66;
            JsonElement var67 = body.get("Pod");
            boolean podMode = var67 != null ? var67.getAsBoolean() : false;
            Matrix4d transform = vehicle.getVehicleTransform(1.0F);
            Vec3 localPosition = null;
            Vec3 direction = null;
            double range = 0.0;
            if (podMode) {
               boolean var70 = false;
               if (!lease.getPod()) {
                  int $i$a$_require_AircraftArmamentManager$designateAsync$2 = 0;
                  String var39 = "Activate the targeting pod first.";
                  throw new IllegalArgumentException(var39.toString());
               }

               JsonObject var68 = pod(vehicle);
               if (var68 == null) {
                  throw new IllegalArgumentException("No targeting pod.");
               }

               JsonObject pod = var68;
               Vec3 var69 = AircraftArmamentRegistry.INSTANCE.vector(body.get("Direction"));
               if (var69 == null) {
                  throw new IllegalArgumentException("Invalid pod direction.");
               }

               Vec3 raw = var69;
               double clientOrigin = raw.lengthSqr();
               if (0.99 <= clientOrigin ? !(clientOrigin <= 1.01) : true) {
                  int $i$a$_require_AircraftArmamentManager$designateAsync$3 = 0;
                  String var46 = "Invalid pod direction.";
                  throw new IllegalArgumentException(var46.toString());
               }

               label297: {
                  direction = raw.normalize();
                  Vector3d local = new Matrix4d((Matrix4dc)transform).invert().transformDirection(new Vector3d(direction.x, direction.y, direction.z));
                  double yaw = Math.toDegrees(Math.atan2(-local.x, local.z));
                  double pitch = Math.toDegrees(Math.atan2(-local.y, Math.hypot(local.x, local.z)));
                  if (Math.abs(yaw) <= pod.get("YawLimit").getAsDouble() + 5.0) {
                     double hold = pod.get("PitchMin").getAsDouble() - 5.0;
                     if (pitch <= pod.get("PitchMax").getAsDouble() + 5.0 ? hold <= pitch : false) {
                        var70 = true;
                        break label297;
                     }
                  }

                  var70 = false;
               }

               if (!var70) {
                  int $i$a$_require_AircraftArmamentManager$designateAsync$4 = 0;
                  String var61 = "Target is outside pod limits.";
                  throw new IllegalArgumentException(var61.toString());
               }

               Vec3 var72;
               if (vehicle.hasVariableWingSweep()) {
                  AircraftTargetingPods var71 = AircraftTargetingPods.INSTANCE;
                  JsonObject var10001 = definition(vehicle);
                  Intrinsics.checkNotNull(var10001);
                  var72 = var71.sweptPositionAtFraction(var10001, pod, vehicle.getSynchedWingSweep());
                  Intrinsics.checkNotNull(var72);
               } else {
                  AircraftTargetingPods var73 = AircraftTargetingPods.INSTANCE;
                  JsonObject var87 = definition(vehicle);
                  Intrinsics.checkNotNull(var87);
                  var72 = var73.sweptPosition(var87, pod, vehicle.getDeltaMovement().length());
                  Intrinsics.checkNotNull(var72);
               }

               localPosition = var72;
               JsonElement var74 = pod.get("Range");
               range = RangesKt.coerceIn(var74 != null ? var74.getAsDouble() : 8192.0, 1.0, 8192.0);
            } else {
               Object var77 = null;
               label333: {
                  localPosition = new Vec3(0.0, vehicle.getBbHeight() * 0.5, 1.0);
                  Vector3d d = transform.transformDirection(new Vector3d(0.0, 0.0, 1.0)).normalize();
                  range = 8192.0;
                  JsonElement var75 = body.get("Camera");
                  Vec3 view = (var75 != null ? var75.getAsBoolean() : false) ? AircraftArmamentRegistry.INSTANCE.vector(body.get("Direction")) : null;
                  if (view != null) {
                     boolean var76 = false;
                     label325: {
                        int $i$a$_takeIf_AircraftArmamentManager$designateAsync$5 = 0;
                        double level = view.x;
                        if (!Double.isInfinite(level) && !Double.isNaN(level)) {
                           level = view.y;
                           if (!Double.isInfinite(level) && !Double.isNaN(level)) {
                              level = view.z;
                              if (!Double.isInfinite(level) && !Double.isNaN(level)) {
                                 level = view.lengthSqr();
                                 if (0.99 <= level ? level <= 1.01 : false) {
                                    var76 = true;
                                    break label325;
                                 }
                              }
                           }
                        }

                        var76 = false;
                     }

                     Vec3 var43 = var76 ? view : null;
                     if (var43 != null) {
                        Vec3 var47 = var43.normalize();
                        if (var47 != null) {
                           var77 = var47;
                           break label333;
                        }
                     }
                  }

                  var77 = new Vec3(d.x, d.y, d.z);
               }

               direction = ((Vec3)var77);
            }

            Vec3 serverOrigin;
            label291: {
               Vector3d o = transform.transformPosition(new Vector3d(localPosition.x, localPosition.y, localPosition.z));
               serverOrigin = new Vec3(o.x, o.y, o.z);
               if (!podMode) {
                  JsonElement var78 = body.get("Camera");
                  if (var78 != null ? !var78.getAsBoolean() : true) {
                     var79 = null;
                     break label291;
                  }
               }

               var79 = AircraftArmamentRegistry.INSTANCE.vector(body.get("Origin"));
            }

            label285: {
               Vec3 clientOriginx = var79;
               double slack = 6.0 + vehicle.getDeltaMovement().length() * 3.0;
               if (clientOriginx != null) {
                  boolean var80 = false;
                  label277: {
                     int $i$a$_takeIf_AircraftArmamentManager$designateAsync$origin$1 = 0;
                     double equipmentRevision = clientOriginx.x;
                     if (!Double.isInfinite(equipmentRevision) && !Double.isNaN(equipmentRevision)) {
                        equipmentRevision = clientOriginx.y;
                        if (!Double.isInfinite(equipmentRevision) && !Double.isNaN(equipmentRevision)) {
                           equipmentRevision = clientOriginx.z;
                           if (!Double.isInfinite(equipmentRevision)
                              && !Double.isNaN(equipmentRevision)
                              && (podMode ? clientOriginx.distanceToSqr(serverOrigin) : vehicle.getBoundingBox().distanceToSqr(clientOriginx)) <= slack * slack
                              )
                            {
                              var80 = true;
                              break label277;
                           }
                        }
                     }

                     var80 = false;
                  }

                  var81 = var80 ? clientOriginx : null;
                  if ((var80 ? clientOriginx : null) != null) {
                     break label285;
                  }
               }

               var81 = serverOrigin;
            }

            Vec3 origin;
            label251: {
               origin = ((Vec3)var81);
               double var54 = origin.x;
               if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                  var54 = origin.y;
                  if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                     var54 = origin.z;
                     if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                        var54 = direction.lengthSqr();
                        if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                           var82 = true;
                           break label251;
                        }
                     }
                  }
               }

               var82 = false;
            }

            if (!var82) {
               String var60 = "Failed requirement.";
               throw new IllegalArgumentException(var60.toString());
            } else {
               ServerLevel level = player.serverLevel();
               AircraftArmamentManager.PendingHold var83;
               if (stabilizeOnly) {
                  var83 = null;
               } else {
                  JsonElement var84 = body.get("Hold");
                  if (var84 != null) {
                     long it = var84.getAsLong();
                     int $i$a$_let_AircraftArmamentManager$designateAsync$hold$1 = 0;
                     var83 = new AircraftArmamentManager.PendingHold(it, level.getGameTime());
                  } else {
                     var83 = null;
                  }
               }

               AircraftArmamentManager.PendingHold hold = var83;
               if (stabilizeOnly) {
                  lease.setStabilizeGeneration(lease.getStabilizeGeneration() + 1L);
                  var66 = lease.getStabilizeGeneration();
               } else {
                  lease.setDesignationGeneration(lease.getDesignationGeneration() + 1L);
                  var66 = lease.getDesignationGeneration();
               }

               long generation = var66;
               long equipmentRevision = this.equipment(vehicle).getLong("Revision");
               if (!stabilizeOnly) {
                  lease.setHold(hold);
               }

               if (stabilizeOnly) {
                  lease.setStabilizing(true);
               } else {
                  lease.setDesignating(true);
               }

               CompletableFuture var27;
               try {
                  VehicleLaserRangefinder var86 = VehicleLaserRangefinder.INSTANCE;
                  Intrinsics.checkNotNull(level);
                  var27 = var86.measureReturnAsync(level, vehicle, origin, direction, range, !stabilizeOnly);
               } catch (Exception var29) {
                  if (stabilizeOnly) {
                     lease.setStabilizing(false);
                  } else {
                     lease.setDesignating(false);
                  }

                  throw var29;
               }

               final double _rng = range;
               final Vec3 _dir = direction;
               var27.whenComplete((_a0, _a1) -> AircraftArmamentManager.designateAsync$lambda$202(level, stabilizeOnly, lease, player, generation, vehicle, podMode, equipmentRevision, _rng, hold, origin, _dir, stabilizeRequest, (VehicleLaserRangefinder.LaserReturn)_a0, (Throwable)_a1));
            }
         }
      }
   }

   // $VF: synthetic method
   static void designateAsync$default(
      AircraftArmamentManager var0,
      ServerPlayer var1,
      VehicleEntity var2,
      AircraftArmamentManager.Lease var3,
      JsonObject var4,
      boolean var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = false;
      }

      var0.designateAsync(var1, var2, var3, var4, var5);
   }

   private final void settleHold(ServerPlayer player, VehicleEntity vehicle, AircraftArmamentManager.Lease lease) {
      AircraftArmamentManager.PendingHold var10000 = lease.getHold();
      if (var10000 != null) {
         AircraftArmamentManager.PendingHold hold = var10000;
         Vec3 var14 = hold.getPoint();
         if (var14 != null) {
            Vec3 point = var14;
            String var15 = hold.getMode();
            if (var15 != null) {
               String mode = var15;
               lease.setHold(null);
               AircraftDesignationData.Companion var16 = AircraftDesignationData.Companion;
               ServerLevel var10001 = player.serverLevel();
               Intrinsics.checkNotNullExpressionValue(var10001, "serverLevel(...)");
               AircraftDesignationData data = var16.get(var10001);
               VehicleEntity var17 = hold.getPainted();
               VehicleEntity var18;
               if (var17 != null) {
                  VehicleEntity number = var17;
                  int $i$a$_takeIf_AircraftArmamentManager$settleHold$painted$1 = 0;
                  var18 = !number.isRemoved() && number.isAlive() && number.level() == player.level() ? number : null;
               } else {
                  var18 = null;
               }

               VehicleEntity painted = var18;
               String tracking = painted != null ? " (tracking vehicle)" : "";
               if (Intrinsics.areEqual(mode, "Add")) {
                  UUID var20 = vehicle.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var20, "getUUID(...)");
                  Integer number = data.add(var20, point, painted);
                  if (number == null) {
                     reply$default(this, player, lease, false, "All 8 laser points are in use; clear the extra points first.", false, 20, null);
                  } else {
                     publishPoint$default(this, vehicle, false, 2, null);
                     reply$default(this, player, lease, false, "Laser point " + number + " designated" + tracking + ".", false, 20, null);
                  }
               } else {
                  UUID var19 = vehicle.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var19, "getUUID(...)");
                  if (!data.put(var19, point, painted)) {
                     reply$default(this, player, lease, false, "Designation storage is full.", false, 20, null);
                  } else {
                     publishPoint$default(this, vehicle, false, 2, null);
                     reply$default(this, player, lease, false, "Target designated" + tracking + ".", false, 20, null);
                  }
               }
            }
         }
      }
   }

   private final void publishPoint(VehicleEntity vehicle, boolean track) {
      JsonObject out = this.base(vehicle);
      if (track) {
         out.addProperty("Track", true);
      }

      this.addDesignation(out, vehicle);

      for (ServerPlayer player : this.recipients(vehicle)) {
         AircraftArmamentNetwork.send(player, out);
      }
   }

   // $VF: synthetic method
   static void publishPoint$default(AircraftArmamentManager var0, VehicleEntity var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.publishPoint(var1, var2);
   }

   @JvmStatic
   public static final void assignLaserPoint(@NotNull CompoundTag tag, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Level var3 = vehicle.level();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         AircraftDesignationData var10002 = AircraftDesignationData.Companion.get(level);
         UUID var10003 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
         tag.putLong("BvpLaserPoint", var10002.assign(var10003));
      }
   }

   @JvmStatic
   public static final void tagDesignatedGuidance(@NotNull CompoundTag tag, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      tag.putUUID("SbwDesignatedAircraft", vehicle.getUUID());
      assignLaserPoint(tag, vehicle);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 designatedTarget(@NotNull Entity missile) {
      Intrinsics.checkNotNullParameter(missile, "missile");
      CompoundTag tag = missile.getPersistentData();
      if (!tag.hasUUID("SbwDesignatedAircraft")) {
         return null;
      } else {
         Level var4 = missile.level();
         ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
         if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) == null) {
            return null;
         } else {
            ServerLevel level = var10000;
            AircraftDesignationData var5 = AircraftDesignationData.Companion.get(level);
            UUID var10001 = tag.getUUID("SbwDesignatedAircraft");
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            AircraftDesignationData.Point var3 = var5.get(var10001);
            return var3 != null ? var3.live(level, tag.getLong("BvpLaserPoint")) : null;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final AircraftArmamentManager.LaserDesignation laserDesignation(@NotNull Entity missile) {
      Intrinsics.checkNotNullParameter(missile, "missile");
      Vec3 var10000 = laserTarget(missile);
      if (var10000 == null) {
         return null;
      } else {
         Vec3 point = var10000;
         Level _missileLvl = missile.level();
         ServerLevel var27 = _missileLvl instanceof ServerLevel ? (ServerLevel)_missileLvl : null;
         if (var27 == null) {
            return new AircraftArmamentManager.LaserDesignation(point, null, null);
         } else {
            UUID designatorId = null;
            VehicleEntity var33 = null;
            VehicleEntity var28 = null;
            ServerLevel level;
            CompoundTag tag;
            label109: {
               level = var27;
               tag = missile.getPersistentData();
               designatorId = tag.hasUUID("BvpLaserAircraft") ? tag.getUUID("BvpLaserAircraft") : null;
               if (designatorId != null) {
                  int $i$a$_let_AircraftArmamentManager$laserDesignation$designator$1 = 0;
                  Entity paintedTarget = level.getEntity(designatorId);
                  VehicleEntity entry = paintedTarget instanceof VehicleEntity ? (VehicleEntity)paintedTarget : null;
                  if (entry != null) {
                     $i$a$_let_AircraftArmamentManager$laserDesignation$designator$1 = 0;
                     var28 = !entry.isRemoved() && entry.isAlive() && !entry.isWreck() ? entry : null;
                     break label109;
                  }
               }

               var28 = null;
            }

            VehicleEntity designator = var28;
            AircraftDesignationData.Point var29;
            if (designatorId != null) {
               int $i$a$_let_AircraftArmamentManager$laserDesignation$entry$1 = 0;
               var29 = AircraftDesignationData.Companion.get(level).get(designatorId);
            } else {
               var29 = null;
            }

            AircraftDesignationData.Point entry = var29;
            long pointId = tag.getLong("BvpLaserPoint");
            UUID var32 = null;
            label96:
            if (entry != null) {
               Iterable $this$firstOrNull$iv = entry.getExtras();
               int $i$f$firstOrNull = 0;
               Object _markFound = null;
               Iterator it = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (!it.hasNext()) {
                     _markFound = null;
                     break;
                  }

                  Object element$iv = it.next();
                  AircraftDesignationData.Mark itx = (AircraftDesignationData.Mark)element$iv;
                  int $i$a$_firstOrNull_AircraftArmamentManager$laserDesignation$paintedId$1 = 0;
                  if (itx.getId() == pointId && pointId != 0L) {
                     _markFound = element$iv;
                     break;
                  }
               }
               AircraftDesignationData.Mark var31 = (AircraftDesignationData.Mark)_markFound;
               if (var31 != null) {
                  var32 = var31.getTarget();
                  if (var32 != null) {
                     break label96;
                  }
               }

               var32 = entry.getTarget();
            } else {
               var32 = null;
            }

            label77: {
               UUID paintedId = var32;
               if (paintedId != null) {
                  int $i$a$_let_AircraftArmamentManager$laserDesignation$paintedTarget$1 = 0;
                  Entity var26 = level.getEntity(paintedId);
                  VehicleEntity var23 = var26 instanceof VehicleEntity ? (VehicleEntity)var26 : null;
                  if (var23 != null) {
                     $i$a$_let_AircraftArmamentManager$laserDesignation$paintedTarget$1 = 0;
                     var33 = !var23.isRemoved() && var23.isAlive() && !var23.isWreck() ? var23 : null;
                     break label77;
                  }
               }

               var33 = null;
            }

            VehicleEntity paintedTarget = var33;
            return new AircraftArmamentManager.LaserDesignation(point, designator, paintedTarget);
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 laserTarget(@NotNull Entity missile) {
      Intrinsics.checkNotNullParameter(missile, "missile");
      CompoundTag tag = missile.getPersistentData();
      if (!tag.hasUUID("BvpLaserAircraft")) {
         return null;
      } else {
         Level last = missile.level();
         ServerLevel var10000 = last instanceof ServerLevel ? (ServerLevel)last : null;
         if ((last instanceof ServerLevel ? (ServerLevel)last : null) == null) {
            return null;
         } else {
            ServerLevel level = var10000;
            if (!Intrinsics.areEqual(tag.getString("BvpLaserDimension"), level.dimension().location().toString())) {
               return null;
            } else {
               AircraftDesignationData var13 = AircraftDesignationData.Companion.get(level);
               UUID var10001 = tag.getUUID("BvpLaserAircraft");
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               AircraftDesignationData.Point point = var13.get(var10001);
               if (point != null) {
                  tag.putLong("BvpLaserRevision", point.getRevision());
                  Vec3 live = point.live(level, tag.getLong("BvpLaserPoint"));
                  if (live == null) {
                     tag.remove("BvpLaserLastPoint");
                     return null;
                  } else {
                     CompoundTag var5 = new CompoundTag();
                     String var9 = "BvpLaserLastPoint";
                     int $i$a$_also_AircraftArmamentManager$laserTarget$1 = 0;
                     var5.putDouble("X", live.x);
                     var5.putDouble("Y", live.y);
                     var5.putDouble("Z", live.z);
                     Unit var10 = Unit.INSTANCE;
                     tag.put(var9, (Tag)var5);
                     return live;
                  }
               } else if (!tag.contains("BvpLaserLastPoint", 10)) {
                  return null;
               } else {
                  CompoundTag lastx = tag.getCompound("BvpLaserLastPoint");
                  return new Vec3(lastx.getDouble("X"), lastx.getDouble("Y"), lastx.getDouble("Z"));
               }
            }
         }
      }
   }

   private final void updateSeeker(ServerPlayer player, AircraftArmamentManager.Lease lease, boolean send) {
      VehicleEntity vehicle = lease.getVehicle();
      Integer active = vehicle.getSeatIndex((Entity)player);
      int it = active.intValue();
      int $i$a$_takeIf_AircraftArmamentManager$updateSeeker$seat$1 = 0;
      int seat = (it >= 0 ? active : null) != null ? it >= 0 ? active : null : 0;
      String[] var37 = new String[]{vehicle.getGunName(seat), null};
      String[] var10000 = var37;
      byte var10001 = 1;
      Integer var10002 = vehicle.getSecondaryWeaponIndex(seat);
      String var126;
      if (var10002 != null) {
         int displayChannel = var10002.intValue();
         byte var33 = 1;
         int $i$a$_let_AircraftArmamentManager$updateSeeker$equipped$1 = 0;
         String var34 = vehicle.getGunName(seat, displayChannel);
         var10000 = var37;
         var10001 = var33;
         var126 = var34;
      } else {
         var126 = null;
      }

      var10000[var10001] = var126;
      List equipped = CollectionsKt.distinct(CollectionsKt.listOfNotNull(var37));
      Iterable $this$mapNotNull$iv = equipped;
      $i$a$_takeIf_AircraftArmamentManager$updateSeeker$seat$1 = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         String weapon = (String)element$iv$iv$iv;
         int $i$a$_mapNotNull_AircraftArmamentManager$updateSeeker$active$1 = 0;
         String var114 = AircraftStoreWeapons.INSTANCE.mountId(weapon);
         Pair var120;
         if (var114 == null) {
            var120 = null;
         } else {
            String mount = var114;
            JsonObject var115 = INSTANCE.equippedStore$superbwarfare(vehicle, mount);
            if (var115 == null) {
               var120 = null;
            } else {
               label336: {
                  List var118 = null;
                  JsonObject store;
                  label301: {
                     store = var115;
                     AircraftWeaponGroups.Group var116 = INSTANCE.groupFor$superbwarfare(vehicle, weapon);
                     if (var116 != null) {
                        AircraftWeaponGroups.Group var23 = var116;
                        int $i$a$_takeIf_AircraftArmamentManager$updateSeeker$active$1$members$1 = 0;
                        AircraftWeaponGroups.Group var117 = Intrinsics.areEqual(var23.getRepresentative(), weapon) ? var23 : null;
                        if (var117 != null) {
                           var118 = var117.getMounts();
                           if (var118 != null) {
                              break label301;
                           }
                        }
                     }

                     var118 = CollectionsKt.listOf(mount);
                  }

                  List members = var118;
                  if (store.has("Guidance")) {
                     var $this$none$iv = members;
                     int $i$f$none = 0;
                     boolean var119;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var119 = true;
                     } else {
                        label343: {
                           for (Object element$iv : $this$none$iv) {
                              String itx = (String)element$iv;
                              int $i$a$_none_AircraftArmamentManager$updateSeeker$active$1$1 = 0;
                              if (INSTANCE.mountRemaining$superbwarfare(vehicle, itx) > 0) {
                                 var119 = false;
                                 break label343;
                              }
                           }

                           var119 = true;
                        }
                     }

                     if (!var119) {
                        var120 = TuplesKt.to(weapon, store);
                        break label336;
                     }
                  }

                  var120 = null;
               }
            }
         }

         if (var120 != null) {
            Object it$iv$iv = var120;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      List activex = (List)destination$iv$iv;
      Iterable $this$map$iv = activex;
      int $i$f$map = 0;
      var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         Pair var82 = (Pair)item$iv$iv;
         int $i$a$_map_AircraftArmamentManager$updateSeeker$channels$1 = 0;
         destination$iv$ivx.add((String)var82.getFirst());
      }

      Set channels = CollectionsKt.toSet((List)destination$iv$ivx);
      Iterable $this$filter$iv = SetsKt.minus(lease.getSeekChannels(), channels);
      $i$f$map = 0;
      var destination$iv$ivxx = new ArrayList();
      $i$f$mapTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         String itx = (String)element$iv$iv;
         int $i$a$_filter_AircraftArmamentManager$updateSeeker$1 = 0;
         if (!INSTANCE.seekingElsewhere(vehicle, player, itx)) {
            destination$iv$ivxx.add(element$iv$iv);
         }
      }

      var var44 = (List)destination$iv$ivxx;
      $i$f$map = 0;

      for (Object element$ivx : var44) {
         String itx = (String)element$ivx;
         $i$f$forEach = 0;
         AircraftMissileLauncher.INSTANCE.clear(vehicle, itx);
      }

      lease.setSeekChannels(channels);
      String primaryWeapon = vehicle.getGunName(seat);
      Object display = activex;
      AircraftSeekerDisplayPolicy var32 = AircraftSeekerDisplayPolicy.INSTANCE;
      $i$f$mapNotNullTo = 0;
      var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault((Iterable)display, 10));
      int $i$f$mapTox = 0;

      for (Object item$iv$iv : (Iterable)display) {
         Object var121 = null;
         String weaponx;
         JsonObject storex;
         String var133;
         label254: {
            Pair var89 = (Pair)item$iv$iv;
            int $i$a$_map_AircraftArmamentManager$updateSeeker$displayChannel$1 = 0;
            weaponx = (String)var89.component1();
            storex = (JsonObject)var89.component2();
            // allocated below
            JsonElement var10003 = storex.get("Category");
            if (var10003 != null) {
               var133 = var10003.getAsString();
               if (var133 != null) {
                  break label254;
               }
            }

            var133 = "";
         }

         String var135;
         label249: {
            JsonObject var10004 = storex.getAsJsonObject("Guidance");
            if (var10004 != null) {
               JsonElement var134 = var10004.get("Mode");
               if (var134 != null) {
                  var135 = var134.getAsString();
                  if (var135 != null) {
                     break label249;
                  }
               }
            }

            var135 = "";
         }

         var121 = new AircraftSeekerDisplayPolicy.Channel(weaponx, var133, var135, Intrinsics.areEqual(weaponx, primaryWeapon) ? "PRIMARY" : "SECONDARY");
         destination$iv$ivxxx.add(var121);
      }

      AircraftSeekerDisplayPolicy.Channel displayChannel = var32.choose((List<AircraftSeekerDisplayPolicy.Channel>)destination$iv$ivxxx);
      display = null;
      JsonObject var59 = new JsonObject();
      $i$f$forEach = 0;
      var59.addProperty("WeaponId", "");
      var59.addProperty("Progress", 0);
      var59.addProperty("Ready", false);
      var59.addProperty("Status", "NO_TARGET");
      var59.addProperty("Category", "");
      var59.addProperty("GuidanceMode", "");
      var59.addProperty("Slot", "");
      var59.addProperty("ConeDegrees", 0);
      var59.addProperty("Range", 0);
      var59.addProperty("LockTicks", 0);
      JsonObject var54 = var59;

      for (Pair var65 : (java.lang.Iterable<Pair>)(activex)) {
         String weaponxx = (String)var65.component1();
         JsonObject storexx = (JsonObject)var65.component2();
         int itx = this.lockDriverSeat(vehicle, weaponxx);
         int $i$a$_let_AircraftArmamentManager$updateSeeker$status$1 = 0;
         int status = itx < 0 || itx == seat
            ? AircraftMissileLauncher.INSTANCE.update(vehicle, player, weaponxx, storexx, this.helmetLine(vehicle, player, weaponxx, storexx))
            : this.sharedLockStatus(AircraftMissileLauncher.INSTANCE.state(vehicle, weaponxx));
         if (displayChannel != null && Intrinsics.areEqual(weaponxx, displayChannel.getWeaponId())) {
            AircraftMissileLauncher.Guidance tuning = null;
            JsonObject var100 = null;
            String var127 = null;
            CompoundTag state = AircraftMissileLauncher.INSTANCE.state(vehicle, weaponxx);
            AircraftArmamentManager var99 = this;

            Object $this$updateSeeker_u24lambda_u24223;
            try {
               $this$updateSeeker_u24lambda_u24223 = var99;
               int $i$a$_runCatching_AircraftArmamentManager$updateSeeker$tuning$1 = 0;
               $this$updateSeeker_u24lambda_u24223 = (AircraftMissileLauncher.INSTANCE.guidance(storexx));
            } catch (Throwable var36) {
               $this$updateSeeker_u24lambda_u24223 = (ResultKt.createFailure(var36));
            }

            label229: {
               tuning = (AircraftMissileLauncher.Guidance)(
                  (($this$updateSeeker_u24lambda_u24223) instanceof kotlin.Result.Failure) ? null : $this$updateSeeker_u24lambda_u24223
               );
               var100 = new JsonObject();
               int $i$a$_apply_AircraftArmamentManager$updateSeeker$3 = 0;
               var100.addProperty("WeaponId", weaponxx);
               var100.addProperty("Category", displayChannel.getCategory());
               if (tuning != null) {
                  var127 = tuning.getMode();
                  if (var127 != null) {
                     break label229;
                  }
               }

               var127 = "";
            }

            var100.addProperty("GuidanceMode", var127);
            var100.addProperty("Slot", displayChannel.getSlot());
            Double var128 = AircraftMissileLauncher.INSTANCE.seekerDisplayCone(storexx, vehicle);
            double var129;
            if (var128 != null) {
               var129 = var128;
            } else {
               Double var130 = tuning != null ? tuning.getCone() : null;
               var129 = var130 != null ? var130 : 0.0;
            }

            var100.addProperty("ConeDegrees", var129);
            Double var122 = AircraftMissileLauncher.INSTANCE.seekerFovDegrees(storexx);
            if (var122 != null) {
               double itxx = var122.doubleValue();
               int $i$a$_let_AircraftArmamentManager$updateSeeker$3$1 = 0;
               var100.addProperty("FovDegrees", itxx);
            } else {
               var10000 = null;
            }

            var100.addProperty("Range", tuning != null ? tuning.getRange() : 0.0);
            var100.addProperty("LockTicks", tuning != null ? tuning.getLockTicks() : 0);
            var100.addProperty("Progress", RangesKt.coerceIn(state.getDouble("Progress"), 0.0, 1.0));
            var100.addProperty("Ready", status == 2);

            var100.addProperty("Status", switch (status) {
               case -1 -> "UNAVAILABLE";
               default -> "NO_TARGET";
               case 1 -> "ACQUIRING";
               case 2 -> "READY";
            });
            if (status > 0 && (state.hasUUID("TargetUUID") || Intrinsics.areEqual(state.getString("TargetType"), "BLOCK"))) {
               if (state.hasUUID("TargetUUID")) {
                  var100.addProperty("TargetUUID", state.getUUID("TargetUUID").toString());
               }

               if (Intrinsics.areEqual(state.getString("TargetType"), "BLOCK")) {
                  var100.addProperty("TargetType", "BLOCK");
                  var100.addProperty("TargetBlock", state.getLong("TargetBlock"));
               }

               var100.add(
                  "TargetPosition",
                  (JsonElement)INSTANCE.pointJson(new Vec3(state.getDouble("TargetX"), state.getDouble("TargetY"), state.getDouble("TargetZ")))
               );
            }

            var54 = var100;
         }
      }

      JsonArray var61 = new JsonArray();
      JsonArray var66 = var61;
      String var112 = "Reach";
      $i$f$forEach = 0;
      Iterator var80 = activex.iterator();

      while (var80.hasNext()) {
         JsonObject storexx = (JsonObject)((Pair)var80.next()).component2();

         Object var92;
         try {
            int $i$a$_runCatching_AircraftArmamentManager$updateSeeker$4$tuning$1 = 0;
            var92 = ((Object)(AircraftMissileLauncher.INSTANCE.guidance(storexx)));
         } catch (Throwable var35) {
            var92 = ((Object)(ResultKt.createFailure(var35)));
         }

         AircraftMissileLauncher.Guidance var124 = (AircraftMissileLauncher.Guidance)(((var92) instanceof kotlin.Result.Failure) ? null : var92);
         if (var124 != null) {
            AircraftMissileLauncher.Guidance tuning = var124;
            JsonObject var105 = new JsonObject();
            int $i$a$_apply_AircraftArmamentManager$updateSeeker$4$1 = 0;
            Double var132 = AircraftMissileLauncher.INSTANCE.seekerLockCone(storexx);
            var105.addProperty("Cone", var132 != null ? var132 : tuning.getCone());
            var105.addProperty("Range", tuning.getRange());
            var66.add((JsonElement)var105);
         }
      }

      Unit var113 = Unit.INSTANCE;
      var54.add(var112, (JsonElement)var61);
      String var125 = var54.toString();
      Intrinsics.checkNotNullExpressionValue(var125, "toString(...)");
      String fingerprint = var125;
      if (!Intrinsics.areEqual(fingerprint, lease.getSeekFingerprint()) && (!send || player.serverLevel().getGameTime() % 2L == 0L)) {
         lease.setSeekFingerprint(fingerprint);
         long var67 = (long)(nextSeekRevision++);
         lease.setSeekRevision(var67);
         var54.addProperty("Revision", lease.getSeekRevision());
         lease.setSeek(((JsonObject)var54));
         if (send) {
            JsonObject var68 = this.base(vehicle);
            $i$f$mapTox = 0;
            var68.add("Seek", (JsonElement)var54.deepCopy());
            AircraftArmamentNetwork.send(player, var68);
         }
      }
   }

   // $VF: synthetic method
   static void updateSeeker$default(AircraftArmamentManager var0, ServerPlayer var1, AircraftArmamentManager.Lease var2, boolean var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = true;
      }

      var0.updateSeeker(var1, var2, var3);
   }

   private final boolean seekingElsewhere(VehicleEntity vehicle, ServerPlayer player, String channel) {
      Map $this$any$iv = leases;
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv.isEmpty()) {
         var10000 = false;
      } else {
         Iterator var6 = $this$any$iv.entrySet().iterator();

         while (true) {
            if (!var6.hasNext()) {
               var10000 = false;
               break;
            }

            Entry element$iv = (Entry)var6.next();
            int $i$a$_any_AircraftArmamentManager$seekingElsewhere$1 = 0;
            ServerPlayer other = (ServerPlayer)element$iv.getKey();
            AircraftArmamentManager.Lease lease = (AircraftArmamentManager.Lease)element$iv.getValue();
            if (other != player
               && lease.getVehicle() == vehicle
               && lease.getSeekChannels().contains(channel)
               && other.getVehicle() == vehicle
               && other.isAlive()) {
               var10000 = true;
               break;
            }
         }
      }

      return var10000;
   }

   private final int lockDriverSeat(VehicleEntity vehicle, String channel) {
      List seats = CollectionsKt.sorted(
         CollectionsKt.distinct(CollectionsKt.plus(CollectionsKt.listOf(0), AircraftMissileLaunchers.weaponSeats(definition(vehicle))))
      );
      Iterable $this$firstOrNull$iv = seats;
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var6.hasNext()) {
            boolean var16 = false;
            Object element$iv;
            label41: {
               label40: {
                  element$iv = var6.next();
                  int seat = ((Number)element$iv).intValue();
                  int $i$a$_firstOrNull_AircraftArmamentManager$lockDriverSeat$1 = 0;
                  Entity var10 = vehicle.getNthEntity(seat);
                  ServerPlayer occupant = var10 instanceof ServerPlayer ? (ServerPlayer)var10 : null;
                  if (occupant != null && occupant.isAlive()) {
                     if (Intrinsics.areEqual(vehicle.getGunName(seat), channel)) {
                        break label40;
                     }

                     var10000 = vehicle.getSecondaryWeaponIndex(seat);
                     if (var10000 != null) {
                        int it = ((Number)var10000).intValue();
                        int $i$a$_let_AircraftArmamentManager$lockDriverSeat$1$1 = 0;
                        var10000 = vehicle.getGunName(seat, it);
                     } else {
                        var10000 = null;
                     }

                     if (Intrinsics.areEqual(var10000, channel)) {
                        break label40;
                     }
                  }

                  var16 = false;
                  break label41;
               }

               var16 = true;
            }

            if (!var16) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      return (Integer)var10000 != null ? (Integer)var10000 : -1;
   }

   private final void helmetReport(
      ServerPlayer player, VehicleEntity vehicle, AircraftArmamentManager.Lease lease, AircraftArmamentRequestMessage request, JsonObject body
   ) {
      if (request.getEpoch() == lease.getEpoch()) {
         long now = player.serverLevel().getGameTime();
         Long var10001 = lease.getLast().get("HELMET");
         if (now - (var10001 != null ? var10001 : -4611686018427387904L) >= 1L) {
            Long var10 = now;
            lease.getLast().put("HELMET", var10);
            if (AircraftHelmetSight.sight(definition(vehicle)) == null) {
               lease.setHelmet(null);
            } else {
               AircraftArmamentManager var16 = this;

               Object $this$helmetReport_u24lambda_u24233;
               try {
                  $this$helmetReport_u24lambda_u24233 = var16;
                  int $i$a$_runCatching_AircraftArmamentManager$helmetReport$direction$1 = 0;
                  $this$helmetReport_u24lambda_u24233 = (AircraftArmamentRegistry.INSTANCE.vector(body.get("Direction")));
               } catch (Throwable var15) {
                  $this$helmetReport_u24lambda_u24233 = (ResultKt.createFailure(var15));
               }

               Vec3 var9 = (Vec3)((($this$helmetReport_u24lambda_u24233) instanceof kotlin.Result.Failure) ? null : $this$helmetReport_u24lambda_u24233);
               Vec3 var22;
               if (var9 != null) {
                  boolean var10000 = false;
                  label82: {
                     int $i$a$_takeIf_AircraftArmamentManager$helmetReport$direction$2 = 0;
                     double var13 = var9.x;
                     if (!Double.isInfinite(var13) && !Double.isNaN(var13)) {
                        var13 = var9.y;
                        if (!Double.isInfinite(var13) && !Double.isNaN(var13)) {
                           var13 = var9.z;
                           if (!Double.isInfinite(var13) && !Double.isNaN(var13)) {
                              var13 = var9.lengthSqr();
                              if (0.98 <= var13 ? var13 <= 1.02 : false) {
                                 var10000 = true;
                                 break label82;
                              }
                           }
                        }
                     }

                     var10000 = false;
                  }

                  var22 = var10000 ? var9 : null;
               } else {
                  var22 = null;
               }

               Vec3 direction = var22;
               lease.setHelmet(direction != null ? direction.normalize() : null);
               lease.setHelmetTick(now);
            }
         }
      }
   }

   private final Vec3 nose(VehicleEntity vehicle) {
      Vector3d d = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0)).normalize();
      return new Vec3(d.x, d.y, d.z);
   }

   private final Vec3 heldTargetDirection(VehicleEntity vehicle, String channel) {
      CompoundTag state = AircraftMissileLauncher.INSTANCE.state(vehicle, channel);
      if (!state.hasUUID("TargetUUID")) {
         return null;
      } else {
         Level var6 = vehicle.level();
         ServerLevel var10000 = var6 instanceof ServerLevel ? (ServerLevel)var6 : null;
         if ((var6 instanceof ServerLevel ? (ServerLevel)var6 : null) == null) {
            return null;
         } else {
            Vec3 var16 = null;
            label40: {
               ServerLevel level = var10000;
               Entity var13 = level.getEntity(state.getUUID("TargetUUID"));
               if (var13 != null) {
                  Entity var8 = var13;
                  int $i$a$_takeIf_AircraftArmamentManager$heldTargetDirection$centre$1 = 0;
                  Entity var14 = var8.isAlive() ? var8 : null;
                  if (var14 != null) {
                     AABB var15 = var14.getBoundingBox();
                     if (var15 != null) {
                        var16 = var15.getCenter();
                        if (var16 != null) {
                           break label40;
                        }
                     }
                  }
               }

               var16 = new Vec3(state.getDouble("TargetX"), state.getDouble("TargetY"), state.getDouble("TargetZ"));
            }

            Vec3 centre = var16;
            Vec3 var11 = centre.subtract(vehicle.getBoundingBox().getCenter());
            int $i$a$_takeIf_AircraftArmamentManager$heldTargetDirection$1 = 0;
            return var11.lengthSqr() > 1.0E-6 ? var11 : null;
         }
      }
   }

   private final AircraftHelmetSight.Line helmetLine(VehicleEntity vehicle, ServerPlayer player, String channel, JsonObject store) {
      Double var10000 = AircraftHelmetSight.limit(definition(vehicle), store);
      if (var10000 != null) {
         double limit = var10000;
         AircraftArmamentManager local = this;

         Object $this$helmetLine_u24lambda_u24237;
         try {
            $this$helmetLine_u24lambda_u24237 = local;
            int $i$a$_runCatching_AircraftArmamentManager$helmetLine$cone$1 = 0;
            AircraftMissileLauncher.Guidance var23 = AircraftMissileLauncher.INSTANCE.guidance(store);
            $this$helmetLine_u24lambda_u24237 = (var23 != null ? var23.getCone() : null);
         } catch (Throwable var16) {
            $this$helmetLine_u24lambda_u24237 = (ResultKt.createFailure(var16));
         }

         var10000 = (Double)((($this$helmetLine_u24lambda_u24237) instanceof kotlin.Result.Failure) ? null : $this$helmetLine_u24lambda_u24237);
         if (var10000 != null) {
            Vec3 var28 = null;
            double cone = var10000;
            AircraftArmamentManager.Lease var25 = leases.get(player);
            AircraftArmamentManager.Lease var26;
            if (var25 != null) {
               var26 = var25.getVehicle() == vehicle ? var25 : null;
            } else {
               var26 = null;
            }

            label61: {
               AircraftArmamentManager.Lease lease = var26;
               if (lease != null) {
                  Vec3 var27 = lease.getHelmet();
                  if (var27 != null) {
                     Vec3 var21 = var27;
                     int $i$a$_takeIf_AircraftArmamentManager$helmetLine$local$1 = 0;
                     var28 = player.serverLevel().getGameTime() - lease.getHelmetTick() <= 10L ? var21 : null;
                     break label61;
                  }
               }

               var28 = null;
            }

            Vec3 localx = var28;
            Vec3 var29;
            if (localx != null) {
               int $i$a$_let_AircraftArmamentManager$helmetLine$view$1 = 0;
               Vector3d d = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(localx.x, localx.y, localx.z)).normalize();
               var29 = new Vec3(d.x, d.y, d.z);
            } else {
               var29 = null;
            }

            Vec3 view = var29;
            return AircraftHelmetSight.line(this.nose(vehicle), view, this.heldTargetDirection(vehicle, channel), limit, cone);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private final Vec3 helmetLaunchForward(VehicleEntity vehicle, String channel, JsonObject store) {
      Double var10000 = AircraftHelmetSight.limit(definition(vehicle), store);
      if (var10000 != null) {
         double limit = var10000;
         Vec3 var10 = this.heldTargetDirection(vehicle, channel);
         if (var10 == null) {
            return null;
         } else {
            Vec3 toTarget = var10;
            Vec3 var7 = toTarget.normalize();
            int $i$a$_takeIf_AircraftArmamentManager$helmetLaunchForward$1 = 0;
            Vec3 var11 = INSTANCE.nose(vehicle);
            Intrinsics.checkNotNull(var7);
            return AircraftHelmetSight.angleDegrees(var11, var7) <= limit ? var7 : null;
         }
      } else {
         return null;
      }
   }

   private final int sharedLockStatus(CompoundTag state) {
      double progress = state.getDouble("Progress");
      boolean target = state.hasUUID("TargetUUID") || Intrinsics.areEqual(state.getString("TargetType"), "BLOCK");
      return target && progress >= 1.0 ? 2 : (!target && !(progress > 0.0) ? 0 : 1);
   }

   private final void releaseSeekers(ServerPlayer player, AircraftArmamentManager.Lease lease) {
      Map $this$any$iv = leases;
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv.isEmpty()) {
         var10000 = false;
      } else {
         Iterator $this$filterTo$iv$iv = $this$any$iv.entrySet().iterator();

         while (true) {
            if (!$this$filterTo$iv$iv.hasNext()) {
               var10000 = false;
               break;
            }

            Entry element$iv = (Entry)$this$filterTo$iv$iv.next();
            int $i$a$_any_AircraftArmamentManager$releaseSeekers$shared$1 = 0;
            ServerPlayer other = (ServerPlayer)element$iv.getKey();
            AircraftArmamentManager.Lease l = (AircraftArmamentManager.Lease)element$iv.getValue();
            if (other != player && l.getVehicle() == lease.getVehicle()) {
               var10000 = true;
               break;
            }
         }
      }

      boolean shared = var10000;
      if (!shared) {
         AircraftMissileLauncher.INSTANCE.clear(lease.getVehicle());
      } else {
         Iterable $this$filter$iv = lease.getSeekChannels();
         $i$f$any = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            String it = (String)element$iv$iv;
            int $i$a$_filter_AircraftArmamentManager$releaseSeekers$1 = 0;
            if (!INSTANCE.seekingElsewhere(lease.getVehicle(), player, it)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         var var14 = (List)destination$iv$iv;
         $i$f$any = 0;

         for (Object element$iv : var14) {
            String it = (String)element$iv;
            int $i$a$_forEach_AircraftArmamentManager$releaseSeekers$2 = 0;
            AircraftMissileLauncher.INSTANCE.clear(lease.getVehicle(), it);
         }
      }
   }

   private final void followPaintedVehicle(VehicleEntity aircraft) {
      Level point = aircraft.level();
      ServerLevel var10000 = point instanceof ServerLevel ? (ServerLevel)point : null;
      if ((point instanceof ServerLevel ? (ServerLevel)point : null) != null) {
         ServerLevel level = var10000;
         AircraftDesignationData data = AircraftDesignationData.Companion.get(level);
         UUID var10001 = aircraft.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         AircraftDesignationData.Point var10 = data.get(var10001);
         if (var10 != null) {
            AircraftDesignationData.Point pointx = var10;
            boolean moved = false;

            for (AircraftDesignationData.Mark mark : pointx.getMarks()) {
               if (mark.getTarget() != null) {
                  Vec3 live = mark.live(level);
                  if (!(mark.getPosition().distanceToSqr(live) < 0.25)) {
                     var10001 = aircraft.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
                     if (data.follow(var10001, mark.getId(), live) != null) {
                        moved = true;
                     }
                  }
               }
            }

            if (moved) {
               this.publishPoint(aircraft, true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull PlayerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull PlayerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Player old = event.player;
         ServerPlayer var10000 = old instanceof ServerPlayer ? (ServerPlayer)old : null;
         if ((old instanceof ServerPlayer ? (ServerPlayer)old : null) != null) {
            ServerPlayer player = var10000;
            Entity var8 = player.getVehicle();
            VehicleEntity vehicle = var8 instanceof VehicleEntity ? (VehicleEntity)var8 : null;
            if (vehicle == null || definition(vehicle) == null || !this.pilot(player, vehicle) && !this.operator(player, vehicle)) {
               AircraftArmamentManager.Lease var12 = leases.get(player);
               if (var12 != null) {
                  AircraftArmamentManager.Lease it = var12;
                  int $i$a$_let_AircraftArmamentManager$tick$1 = 0;
                  INSTANCE.releaseSeekers(player, it);
               }

               leases.remove(player);
            } else {
               AircraftArmamentManager.Lease oldx = leases.get(player);
               if ((oldx != null ? oldx.getVehicle() : null) == vehicle && oldx.getCatalogue() == AircraftArmamentRegistry.INSTANCE.getRevision()) {
                  updateSeeker$default(this, player, oldx, false, 4, null);
                  if (player.tickCount % 5 == 0) {
                     this.followPaintedVehicle(vehicle);
                  }
               } else {
                  if (oldx != null) {
                     int $i$a$_let_AircraftArmamentManager$tick$2 = 0;
                     INSTANCE.releaseSeekers(player, oldx);
                  }

                  long it = (long)(nextEpoch++);
                  AircraftArmamentManager.Lease lease = new AircraftArmamentManager.Lease(
                     vehicle,
                     it,
                     AircraftArmamentRegistry.INSTANCE.getRevision(),
                     false,
                     null,
                     0L,
                     false,
                     0,
                     null,
                     null,
                     0L,
                     false,
                     0L,
                     false,
                     null,
                     null,
                     null,
                     0L,
                     262136,
                     null
                  );
                  leases.put(player, lease);
                  this.updateSeeker(player, lease, false);
                  reply$default(this, player, lease, false, null, false, 28, null);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_mounted_2(@NotNull EntityMountEvent event) {
      INSTANCE.mounted(event);
   }

   public final void mounted(@NotNull EntityMountEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var2 = event.getEntityMounting();
      ServerPlayer var10000 = var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null;
      if ((var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null) != null) {
         ServerPlayer player = var10000;
         int $i$a$_let_AircraftArmamentManager$mounted$1 = 0;
         AircraftArmamentManager.Lease var7 = leases.get(player);
         if (var7 != null) {
            AircraftArmamentManager.Lease it = var7;
            int $i$a$_let_AircraftArmamentManager$mounted$1$1 = 0;
            INSTANCE.releaseSeekers(player, it);
         }

         AircraftArmamentManager.Lease var8 = leases.remove(player);
      }
   }

   @SubscribeEvent
   public static void __sub_tracking_3(@NotNull StartTracking event) {
      INSTANCE.tracking(event);
   }

   public final void tracking(@NotNull StartTracking event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity stamp = event.getTarget();
      VehicleEntity var10000 = stamp instanceof VehicleEntity ? (VehicleEntity)stamp : null;
      if ((stamp instanceof VehicleEntity ? (VehicleEntity)stamp : null) != null) {
         VehicleEntity vehicle = var10000;
         Player sent = event.getEntity();
         ServerPlayer var18 = sent instanceof ServerPlayer ? (ServerPlayer)sent : null;
         if ((sent instanceof ServerPlayer ? (ServerPlayer)sent : null) != null) {
            ServerPlayer player = var18;
            if (definition(vehicle) != null) {
               Map $this$getOrPut$iv = watchers;
               int $i$f$getOrPut = 0;
               Object value$iv = $this$getOrPut$iv.get(vehicle);
               Object _trackSet;
               if (value$iv == null) {
                  int $i$a$_getOrPut_AircraftArmamentManager$tracking$1 = 0;
                  Object answer$iv = new LinkedHashSet();
                  $this$getOrPut$iv.put(vehicle, answer$iv);
                  _trackSet = answer$iv;
               } else {
                  _trackSet = value$iv;
               }

               ((Set)_trackSet).add(player);
               int var10002 = vehicle.getId();
               ResourceLocation var10003 = vehicle.level().dimension().location();
               Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
               AircraftArmamentManager.VisualReceipt stampx = new AircraftArmamentManager.VisualReceipt(
                  var10002, var10003, AircraftArmamentRegistry.INSTANCE.getRevision(), this.equipment(vehicle).getLong("Revision")
               );
               Map _farRecMap = farReceipts;
               Object value$ivx = _farRecMap.get(player);
               if (value$ivx == null) {
                  value$ivx = new LinkedHashMap();
                  _farRecMap.put(player, value$ivx);
               }
               LinkedHashMap sentx = (LinkedHashMap)value$ivx;
               if (Intrinsics.areEqual(sentx.get(vehicle.getUUID()), stampx)) {
                  return;
               }

               AircraftArmamentNetwork.send(player, snapshot(vehicle));
               sentx.put(vehicle.getUUID(), stampx);

               while (sentx.size() > 256) {
                  Set var10001 = sentx.keySet();
                  Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
                  sentx.remove(CollectionsKt.first(var10001));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_untracking_4(@NotNull StopTracking event) {
      INSTANCE.untracking(event);
   }

   public final void untracking(@NotNull StopTracking event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var3 = event.getTarget();
      VehicleEntity var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
      if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) != null) {
         VehicleEntity vehicle = var10000;
         Set var6 = watchers.get(vehicle);
         if (var6 != null) {
            Collection var5 = var6;
            Player var4 = event.getEntity();
            TypeIntrinsics.asMutableCollection(var5).remove(var4);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_logout_5(@NotNull PlayerLoggedOutEvent event) {
      INSTANCE.logout(event);
   }

   public final void logout(@NotNull PlayerLoggedOutEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player $i$f$forEach = event.getEntity();
      ServerPlayer var10000 = $i$f$forEach instanceof ServerPlayer ? (ServerPlayer)$i$f$forEach : null;
      if (($i$f$forEach instanceof ServerPlayer ? (ServerPlayer)$i$f$forEach : null) != null) {
         ServerPlayer player = var10000;
         AircraftArmamentManager.Lease var12 = leases.get(player);
         if (var12 != null) {
            AircraftArmamentManager.Lease it = var12;
            int $i$a$_let_AircraftArmamentManager$logout$1 = 0;
            INSTANCE.releaseSeekers(player, it);
         }

         leases.remove(player);
         sequences.remove(player.connection.connection);
         farReceipts.remove(player);
         Collection var13 = watchers.values();
         Intrinsics.checkNotNullExpressionValue(var13, "<get-values>(...)");
         Iterable $this$forEach$iv = var13;
         int $i$f$forEachx = 0;

         for (Object element$iv : $this$forEach$iv) {
            Set it = (Set)element$iv;
            int $i$a$_forEach_AircraftArmamentManager$logout$2 = 0;
            it.remove(player);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_dimensionChanged_6(@NotNull PlayerChangedDimensionEvent event) {
      INSTANCE.dimensionChanged(event);
   }

   public final void dimensionChanged(@NotNull PlayerChangedDimensionEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player var2 = event.getEntity();
      ServerPlayer var10000 = var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null;
      if ((var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null) != null) {
         ServerPlayer it = var10000;
         int $i$a$_let_AircraftArmamentManager$dimensionChanged$1 = 0;
         LinkedHashMap var5 = farReceipts.remove(it);
      }
   }

   @SubscribeEvent
   public static void __sub_clone_7(@NotNull Clone event) {
      INSTANCE.clone(event);
   }

   public final void clone(@NotNull Clone event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getOriginal().getPersistentData().contains("BvpAircraftPresets")) {
         event.getEntity().getPersistentData().put("BvpAircraftPresets", (Tag)event.getOriginal().getPersistentData().getCompound("BvpAircraftPresets").copy());
      }
   }

   @SubscribeEvent
   public static void __sub_stopped_8(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Collection var10000 = leases.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         AircraftArmamentManager.Lease it = (AircraftArmamentManager.Lease)element$iv;
         int $i$a$_forEach_AircraftArmamentManager$stopped$1 = 0;
         AircraftMissileLauncher.INSTANCE.clear(it.getVehicle());
      }

      leases.clear();
      sequences.clear();
      watchers.clear();
      farReceipts.clear();
      AircraftStoreWeapons.INSTANCE.clear();
      AircraftRearmManager.clearRuntime();
   }

   private static final String pod$lambda$1(JsonObject $chosen, String it) {
      Intrinsics.checkNotNullParameter($chosen, "$chosen");
      Intrinsics.checkNotNullParameter(it, "it");
      JsonElement var10000 = $chosen.get(it);
      return var10000 != null ? var10000.getAsString() : null;
   }

   private static final JsonObject pod$lambda$2(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final boolean pod$lambda$3(VehicleEntity $vehicle, Vec3 it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftWreckBreakup.detachedAt($vehicle, it);
   }

   private static final String ecmPodCount$lambda$4(JsonObject $chosen, String it) {
      Intrinsics.checkNotNullParameter($chosen, "$chosen");
      Intrinsics.checkNotNullParameter(it, "it");
      JsonElement var10000 = $chosen.get(it);
      return var10000 != null ? var10000.getAsString() : null;
   }

   private static final JsonObject ecmPodCount$lambda$5(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final boolean ecmPodCount$lambda$6(VehicleEntity $vehicle, Vec3 it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftWreckBreakup.detachedAt($vehicle, it);
   }

   private static final String dispenserPodBonuses$lambda$7(JsonObject $chosen, String it) {
      Intrinsics.checkNotNullParameter($chosen, "$chosen");
      Intrinsics.checkNotNullParameter(it, "it");
      JsonElement var10000 = $chosen.get(it);
      return var10000 != null ? var10000.getAsString() : null;
   }

   private static final JsonObject dispenserPodBonuses$lambda$8(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final boolean dispenserPodBonuses$lambda$9(VehicleEntity $vehicle, Vec3 it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftWreckBreakup.detachedAt($vehicle, it);
   }

   private static final String externalFuelLitres$lambda$10(JsonObject $chosen, String it) {
      Intrinsics.checkNotNullParameter($chosen, "$chosen");
      Intrinsics.checkNotNullParameter(it, "it");
      JsonElement var10000 = $chosen.get(it);
      return var10000 != null ? var10000.getAsString() : null;
   }

   private static final JsonObject externalFuelLitres$lambda$11(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final boolean externalFuelLitres$lambda$12(VehicleEntity $vehicle, Vec3 it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftWreckBreakup.detachedAt($vehicle, it);
   }

   private static final JsonObject jettisonStores$lambda$15(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final int activeLaunchPosition$lambda$17(VehicleEntity $vehicle, String it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.mountRemaining$superbwarfare($vehicle, it);
   }

   private static final boolean liveRounds$lambda$36(int it) {
      return false;
   }

   private static final boolean liveRounds$lambda$37(VehicleEntity $vehicle, String $storeId, JsonObject $pair, JsonObject $store, int $copies, int it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($pair, "$pair");
      Intrinsics.checkNotNullParameter($store, "$store");
      return AircraftWreckBreakup.detachedAt(
         $vehicle,
         $storeId != null
            ? AircraftPylonRacks.INSTANCE.launchPosition($pair, $store, $copies, it, $storeId)
            : AircraftPylonRacks.launchPosition$default(AircraftPylonRacks.INSTANCE, $pair, $store, $copies, it, null, 16, null)
      );
   }

   private static final CharSequence ammoName$lambda$45(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var7;
      if (it.length() > 0) {
         char p0 = it.charAt(0);
         int $i$a$_replaceFirstCharWithChar_AircraftArmamentManager$ammoName$2$1 = 0;
         p0 = Character.toUpperCase(p0);
         byte var4 = 1;
         var7 = it.substring(var4);
         Intrinsics.checkNotNullExpressionValue(var7, "substring(...)");
         String var6 = var7;
         var7 = p0 + var6;
      } else {
         var7 = it;
      }

      return var7;
   }

   private static final Integer settle$lambda$50(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

   private static final String settle$lambda$51(Item it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.ammoName(String.valueOf(ForgeRegistries.ITEMS.getKey(it)));
   }

   private static final Unit settle$lambda$52(ServerPlayer $player, Item item, int count) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(item, "item");
      InventoryTool.insertItem((Player)$player, new ItemStack((ItemLike)item), count);
      return Unit.INSTANCE;
   }

   private static final int tryFireStore$lambda$78(VehicleEntity $vehicle, String it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.mountRemaining$superbwarfare($vehicle, it);
   }

   private static final void adminRestore$lambda$172(GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      int magazine = data.get(GunProp.MAGAZINE).intValue();
      if (!data.useBackpackAmmo() && !data.meleeOnly() && data.ammo.get() < magazine) {
         data.resetStatus();
         data.ammo.set(magazine);
      }
   }

   private static final boolean fire$lambda$189(
      boolean $guidedMissile,
      VehicleEntity $vehicle,
      ServerPlayer $player,
      String $selectedGroup,
      Vec3 $mount,
      JsonObject $store,
      Vec3 $offset,
      Vec3 $launchForward,
      boolean $bomb,
      boolean $cruise
   ) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($selectedGroup, "$selectedGroup");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      Intrinsics.checkNotNullParameter($store, "$store");
      Intrinsics.checkNotNullParameter($offset, "$offset");
      return $guidedMissile
         ? AircraftMissileLauncher.INSTANCE.launch($vehicle, $player, $selectedGroup, $mount, $store, $offset, $launchForward)
         : (
            $bomb
               ? AircraftBombLauncher.launch($vehicle, $player, $mount, $store, $selectedGroup, $offset)
               : (
                  $cruise
                     ? AircraftCruiseLauncher.INSTANCE.launch($vehicle, $player, $mount, $store, $offset)
                     : AircraftLaserLauncher.launch($vehicle, $player, $mount, $store, $selectedGroup, $offset)
               )
         );
   }

   private static final void designateAsync$lambda$202$lambda$201(
      boolean $stabilizeOnly,
      AircraftArmamentManager.Lease $lease,
      ServerPlayer $player,
      long $generation,
      VehicleEntity $vehicle,
      ServerLevel $level,
      boolean $podMode,
      long $equipmentRevision,
      Throwable $error,
      Double $distance,
      double $range,
      AircraftArmamentManager.PendingHold $hold,
      Vec3 $origin,
      Vec3 $direction,
      VehicleLaserRangefinder.LaserReturn $laser,
      long $stabilizeRequest
   ) {
      Intrinsics.checkNotNullParameter($lease, "$lease");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($origin, "$origin");
      Intrinsics.checkNotNullParameter($direction, "$direction");
      if ($stabilizeOnly) {
         $lease.setStabilizing(false);
      } else {
         $lease.setDesignating(false);
      }

      long current = $stabilizeOnly ? $lease.getStabilizeGeneration() : $lease.getDesignationGeneration();
      if (leases.get($player) == $lease
         && $generation == current
         && $lease.getCatalogue() == AircraftArmamentRegistry.INSTANCE.getRevision()
         && (INSTANCE.pilot($player, $vehicle) || INSTANCE.operator($player, $vehicle))
         && $vehicle.level() == $level
         && $player.level() == $level
         && (!$podMode || $lease.getPod())
         && INSTANCE.equipment($vehicle).getLong("Revision") == $equipmentRevision) {
         if ($error == null && $distance != null) {
            double point = $distance;
            if (!Double.isInfinite(point) && !Double.isNaN(point) && RangesKt.rangeTo(0.0, $range).contains($distance)) {
               Vec3 pointx = $origin.add($direction.scale($distance));
               if ($stabilizeOnly) {
                  JsonObject var30 = INSTANCE.base($vehicle);
                  int $i$a$_also_AircraftArmamentManager$designateAsync$6$1$1 = 0;
                  AircraftArmamentManager var10002 = INSTANCE;
                  Intrinsics.checkNotNull(pointx);
                  var30.add("StabilizePoint", (JsonElement)var10002.pointJson(pointx));
                  var30.addProperty("StabilizeRequest", $stabilizeRequest);
                  AircraftArmamentNetwork.send($player, var30);
                  return;
               }

               VehicleEntity var32;
               label85: {
                  if ($laser != null) {
                     var32 = $laser.getVehicle();
                     if (var32 != null) {
                        VehicleEntity var25 = var32;
                        int $i$a$_takeIf_AircraftArmamentManager$designateAsync$6$1$painted$1 = 0;
                        var32 = !var25.isRemoved() && var25.isAlive() && var25.level() == $level ? var25 : null;
                        break label85;
                     }
                  }

                  var32 = null;
               }

               VehicleEntity painted = var32;
               if ($hold != null) {
                  if ($lease.getHold() != $hold) {
                     return;
                  }

                  $hold.setPoint(pointx);
                  $hold.setPainted(painted);
                  INSTANCE.settleHold($player, $vehicle, $lease);
                  return;
               }

               AircraftDesignationData.Companion var33 = AircraftDesignationData.Companion;
               Intrinsics.checkNotNull($level);
               AircraftDesignationData var34 = var33.get($level);
               UUID var10001 = $vehicle.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               if (!var34.put(var10001, pointx, painted)) {
                  reply$default(INSTANCE, $player, $lease, false, "Designation storage is full.", false, 20, null);
                  return;
               }

               publishPoint$default(INSTANCE, $vehicle, false, 2, null);
               reply$default(
                  INSTANCE, $player, $lease, false, painted != null ? "Target designated (tracking vehicle)." : "Target designated.", false, 20, null
               );
               return;
            }
         }

         if (!$stabilizeOnly) {
            reply$default(INSTANCE, $player, $lease, false, "No saved terrain return along this laser ray.", false, 20, null);
         }

         if ($hold != null && $lease.getHold() == $hold) {
            $lease.setHold(null);
         }
      }
   }

   private static final Unit designateAsync$lambda$202(
      ServerLevel $level,
      boolean $stabilizeOnly,
      AircraftArmamentManager.Lease $lease,
      ServerPlayer $player,
      long $generation,
      VehicleEntity $vehicle,
      boolean $podMode,
      long $equipmentRevision,
      double $range,
      AircraftArmamentManager.PendingHold $hold,
      Vec3 $origin,
      Vec3 $direction,
      long $stabilizeRequest,
      VehicleLaserRangefinder.LaserReturn laser,
      Throwable error
   ) {
      Intrinsics.checkNotNullParameter($lease, "$lease");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($origin, "$origin");
      Intrinsics.checkNotNullParameter($direction, "$direction");
      Double distance = laser != null ? laser.getDistance() : null;
      $level.getServer().execute(() -> AircraftArmamentManager.designateAsync$lambda$202$lambda$201($stabilizeOnly, $lease, $player, $generation, $vehicle, $level, $podMode, $equipmentRevision, error, distance, $range, $hold, $origin, $direction, laser, $stabilizeRequest));
      return Unit.INSTANCE;
   }

   private static final void designateAsync$lambda$203(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0, p1);
   }

   static {
      ConcurrentMap var10000 = new MapMaker().weakKeys().makeMap();
      Intrinsics.checkNotNullExpressionValue(var10000, "makeMap(...)");
      groupCache = var10000;
      var10000 = new MapMaker().weakKeys().makeMap();
      Intrinsics.checkNotNullExpressionValue(var10000, "makeMap(...)");
      podChannelMemo = var10000;
      String[] var0 = new String[]{"OPEN", "CLOSE", "APPLY", "SAVE_PRESET", "LOAD_PRESET", "DELETE_PRESET"};
      EDITING = SetsKt.setOf(var0);
   }

      private static final class GroupCache {
      private final int tick;
      private final long revision;
      private final long catalogue;
      @NotNull
      private final JsonObject definition;
      @NotNull
      private final List<AircraftWeaponGroups.Group> groups;

      public GroupCache(int tick, long revision, long catalogue, @NotNull JsonObject definition, @NotNull List<AircraftWeaponGroups.Group> groups) {
         super();
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(groups, "groups");
         this.tick = tick;
         this.revision = revision;
         this.catalogue = catalogue;
         this.definition = definition;
         this.groups = groups;
      }

      public final int getTick() {
         return this.tick;
      }

      public final long getRevision() {
         return this.revision;
      }

      public final long getCatalogue() {
         return this.catalogue;
      }

      @NotNull
      public final JsonObject getDefinition() {
         return this.definition;
      }

      @NotNull
      public final List<AircraftWeaponGroups.Group> getGroups() {
         return this.groups;
      }

      public final int component1() {
         return this.tick;
      }

      public final long component2() {
         return this.revision;
      }

      public final long component3() {
         return this.catalogue;
      }

      @NotNull
      public final JsonObject component4() {
         return this.definition;
      }

      @NotNull
      public final List<AircraftWeaponGroups.Group> component5() {
         return this.groups;
      }

      @NotNull
      public final AircraftArmamentManager.GroupCache copy(
         int tick, long revision, long catalogue, @NotNull JsonObject definition, @NotNull List<AircraftWeaponGroups.Group> groups
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(groups, "groups");
         return new AircraftArmamentManager.GroupCache(tick, revision, catalogue, definition, groups);
      }

      // $VF: synthetic method
      public static AircraftArmamentManager.GroupCache copy$default(
         AircraftArmamentManager.GroupCache var0, int var1, long var2, long var4, JsonObject var6, List var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.tick;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.revision;
         }

         if ((var8 & 4) != 0) {
            var4 = var0.catalogue;
         }

         if ((var8 & 8) != 0) {
            var6 = var0.definition;
         }

         if ((var8 & 16) != 0) {
            var7 = var0.groups;
         }

         return var0.copy(var1, var2, var4, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "GroupCache(tick="
            + this.tick
            + ", revision="
            + this.revision
            + ", catalogue="
            + this.catalogue
            + ", definition="
            + this.definition
            + ", groups="
            + this.groups
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.tick);
         result = result * 31 + Long.hashCode(this.revision);
         result = result * 31 + Long.hashCode(this.catalogue);
         result = result * 31 + this.definition.hashCode();
         return result * 31 + this.groups.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftArmamentManager.GroupCache var2)) {
            return false;
         } else if (this.tick != var2.tick) {
            return false;
         } else if (this.revision != var2.revision) {
            return false;
         } else if (this.catalogue != var2.catalogue) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.definition, var2.definition) ? false : Intrinsics.areEqual(this.groups, var2.groups);
         }
      }
   }

      public static final class LaserDesignation {
      @NotNull
      private final Vec3 point;
      @Nullable
      private final VehicleEntity designator;
      @Nullable
      private final VehicleEntity paintedTarget;

      public LaserDesignation(@NotNull Vec3 point, @Nullable VehicleEntity designator, @Nullable VehicleEntity paintedTarget) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         this.point = point;
         this.designator = designator;
         this.paintedTarget = paintedTarget;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @Nullable
      public final VehicleEntity getDesignator() {
         return this.designator;
      }

      @Nullable
      public final VehicleEntity getPaintedTarget() {
         return this.paintedTarget;
      }

      @NotNull
      public final Vec3 component1() {
         return this.point;
      }

      @Nullable
      public final VehicleEntity component2() {
         return this.designator;
      }

      @Nullable
      public final VehicleEntity component3() {
         return this.paintedTarget;
      }

      @NotNull
      public final AircraftArmamentManager.LaserDesignation copy(@NotNull Vec3 point, @Nullable VehicleEntity designator, @Nullable VehicleEntity paintedTarget) {
         Intrinsics.checkNotNullParameter(point, "point");
         return new AircraftArmamentManager.LaserDesignation(point, designator, paintedTarget);
      }

      // $VF: synthetic method
      public static AircraftArmamentManager.LaserDesignation copy$default(
         AircraftArmamentManager.LaserDesignation var0, Vec3 var1, VehicleEntity var2, VehicleEntity var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.designator;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.paintedTarget;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "LaserDesignation(point=" + this.point + ", designator=" + this.designator + ", paintedTarget=" + this.paintedTarget + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point.hashCode();
         result = result * 31 + (this.designator == null ? 0 : this.designator.hashCode());
         return result * 31 + (this.paintedTarget == null ? 0 : this.paintedTarget.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftArmamentManager.LaserDesignation var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.designator, var2.designator) ? false : Intrinsics.areEqual(this.paintedTarget, var2.paintedTarget);
         }
      }
   }

      private static final class Lease {
      @NotNull
      private final VehicleEntity vehicle;
      private final long epoch;
      private final long catalogue;
      private boolean pod;
      @NotNull
      private JsonObject seek;
      private long seekRevision;
      private boolean sight;
      private int sightSeat;
      @NotNull
      private String seekFingerprint;
      @NotNull
      private Set<String> seekChannels;
      private long designationGeneration;
      private boolean designating;
      private long stabilizeGeneration;
      private boolean stabilizing;
      @Nullable
      private AircraftArmamentManager.PendingHold hold;
      @NotNull
      private final Map<String, Long> last;
      @Nullable
      private Vec3 helmet;
      private long helmetTick;

      public Lease(
         @NotNull VehicleEntity vehicle,
         long epoch,
         long catalogue,
         boolean pod,
         @NotNull JsonObject seek,
         long seekRevision,
         boolean sight,
         int sightSeat,
         @NotNull String seekFingerprint,
         @NotNull Set<String> seekChannels,
         long designationGeneration,
         boolean designating,
         long stabilizeGeneration,
         boolean stabilizing,
         @Nullable AircraftArmamentManager.PendingHold hold,
         @NotNull Map<String, Long> last,
         @Nullable Vec3 helmet,
         long helmetTick
      ) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(seek, "seek");
         Intrinsics.checkNotNullParameter(seekFingerprint, "seekFingerprint");
         Intrinsics.checkNotNullParameter(seekChannels, "seekChannels");
         Intrinsics.checkNotNullParameter(last, "last");
         this.vehicle = vehicle;
         this.epoch = epoch;
         this.catalogue = catalogue;
         this.pod = pod;
         this.seek = seek;
         this.seekRevision = seekRevision;
         this.sight = sight;
         this.sightSeat = sightSeat;
         this.seekFingerprint = seekFingerprint;
         this.seekChannels = seekChannels;
         this.designationGeneration = designationGeneration;
         this.designating = designating;
         this.stabilizeGeneration = stabilizeGeneration;
         this.stabilizing = stabilizing;
         this.hold = hold;
         this.last = last;
         this.helmet = helmet;
         this.helmetTick = helmetTick;
      }

      // $VF: synthetic method
      public Lease(
         VehicleEntity var1,
         long var2,
         long var4,
         boolean var6,
         JsonObject var7,
         long var8,
         boolean var10,
         int var11,
         String var12,
         Set var13,
         long var14,
         boolean var16,
         long var17,
         boolean var19,
         AircraftArmamentManager.PendingHold var20,
         Map var21,
         Vec3 var22,
         long var23,
         int var25,
         DefaultConstructorMarker var26
      ) {
      this(var1, var2, var4, ((var25 & 8) != 0 ? (false) : var6), ((var25 & 16) != 0 ? (new JsonObject()) : var7), ((var25 & 32) != 0 ? (0L) : var8), ((var25 & 64) != 0 ? (false) : var10), ((var25 & 128) != 0 ? (-1) : var11), ((var25 & 256) != 0 ? ("") : var12), ((var25 & 512) != 0 ? (SetsKt.emptySet()) : var13), ((var25 & 1024) != 0 ? (0L) : var14), ((var25 & 2048) != 0 ? (false) : var16), ((var25 & 4096) != 0 ? (0L) : var17), ((var25 & 8192) != 0 ? (false) : var19), ((var25 & 16384) != 0 ? (null) : var20), ((var25 & 32768) != 0 ? (new LinkedHashMap()) : var21), ((var25 & 65536) != 0 ? (null) : var22), ((var25 & 131072) != 0 ? (-4611686018427387904L) : var23));
   }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final long getEpoch() {
         return this.epoch;
      }

      public final long getCatalogue() {
         return this.catalogue;
      }

      public final boolean getPod() {
         return this.pod;
      }

      public final void setPod(boolean var1) {
         this.pod = var1;
      }

      @NotNull
      public final JsonObject getSeek() {
         return this.seek;
      }

      public final void setSeek(@NotNull JsonObject var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.seek = var1;
      }

      public final long getSeekRevision() {
         return this.seekRevision;
      }

      public final void setSeekRevision(long var1) {
         this.seekRevision = var1;
      }

      public final boolean getSight() {
         return this.sight;
      }

      public final void setSight(boolean var1) {
         this.sight = var1;
      }

      public final int getSightSeat() {
         return this.sightSeat;
      }

      public final void setSightSeat(int var1) {
         this.sightSeat = var1;
      }

      @NotNull
      public final String getSeekFingerprint() {
         return this.seekFingerprint;
      }

      public final void setSeekFingerprint(@NotNull String var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.seekFingerprint = var1;
      }

      @NotNull
      public final Set<String> getSeekChannels() {
         return this.seekChannels;
      }

      public final void setSeekChannels(@NotNull Set<String> var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.seekChannels = var1;
      }

      public final long getDesignationGeneration() {
         return this.designationGeneration;
      }

      public final void setDesignationGeneration(long var1) {
         this.designationGeneration = var1;
      }

      public final boolean getDesignating() {
         return this.designating;
      }

      public final void setDesignating(boolean var1) {
         this.designating = var1;
      }

      public final long getStabilizeGeneration() {
         return this.stabilizeGeneration;
      }

      public final void setStabilizeGeneration(long var1) {
         this.stabilizeGeneration = var1;
      }

      public final boolean getStabilizing() {
         return this.stabilizing;
      }

      public final void setStabilizing(boolean var1) {
         this.stabilizing = var1;
      }

      @Nullable
      public final AircraftArmamentManager.PendingHold getHold() {
         return this.hold;
      }

      public final void setHold(@Nullable AircraftArmamentManager.PendingHold var1) {
         this.hold = var1;
      }

      @NotNull
      public final Map<String, Long> getLast() {
         return this.last;
      }

      @Nullable
      public final Vec3 getHelmet() {
         return this.helmet;
      }

      public final void setHelmet(@Nullable Vec3 var1) {
         this.helmet = var1;
      }

      public final long getHelmetTick() {
         return this.helmetTick;
      }

      public final void setHelmetTick(long var1) {
         this.helmetTick = var1;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      public final long component2() {
         return this.epoch;
      }

      public final long component3() {
         return this.catalogue;
      }

      public final boolean component4() {
         return this.pod;
      }

      @NotNull
      public final JsonObject component5() {
         return this.seek;
      }

      public final long component6() {
         return this.seekRevision;
      }

      public final boolean component7() {
         return this.sight;
      }

      public final int component8() {
         return this.sightSeat;
      }

      @NotNull
      public final String component9() {
         return this.seekFingerprint;
      }

      @NotNull
      public final Set<String> component10() {
         return this.seekChannels;
      }

      public final long component11() {
         return this.designationGeneration;
      }

      public final boolean component12() {
         return this.designating;
      }

      public final long component13() {
         return this.stabilizeGeneration;
      }

      public final boolean component14() {
         return this.stabilizing;
      }

      @Nullable
      public final AircraftArmamentManager.PendingHold component15() {
         return this.hold;
      }

      @NotNull
      public final Map<String, Long> component16() {
         return this.last;
      }

      @Nullable
      public final Vec3 component17() {
         return this.helmet;
      }

      public final long component18() {
         return this.helmetTick;
      }

      @NotNull
      public final AircraftArmamentManager.Lease copy(
         @NotNull VehicleEntity vehicle,
         long epoch,
         long catalogue,
         boolean pod,
         @NotNull JsonObject seek,
         long seekRevision,
         boolean sight,
         int sightSeat,
         @NotNull String seekFingerprint,
         @NotNull Set<String> seekChannels,
         long designationGeneration,
         boolean designating,
         long stabilizeGeneration,
         boolean stabilizing,
         @Nullable AircraftArmamentManager.PendingHold hold,
         @NotNull Map<String, Long> last,
         @Nullable Vec3 helmet,
         long helmetTick
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(seek, "seek");
         Intrinsics.checkNotNullParameter(seekFingerprint, "seekFingerprint");
         Intrinsics.checkNotNullParameter(seekChannels, "seekChannels");
         Intrinsics.checkNotNullParameter(last, "last");
         return new AircraftArmamentManager.Lease(
            vehicle,
            epoch,
            catalogue,
            pod,
            seek,
            seekRevision,
            sight,
            sightSeat,
            seekFingerprint,
            seekChannels,
            designationGeneration,
            designating,
            stabilizeGeneration,
            stabilizing,
            hold,
            last,
            helmet,
            helmetTick
         );
      }

      // $VF: synthetic method
      public static AircraftArmamentManager.Lease copy$default(
         AircraftArmamentManager.Lease var0,
         VehicleEntity var1,
         long var2,
         long var4,
         boolean var6,
         JsonObject var7,
         long var8,
         boolean var10,
         int var11,
         String var12,
         Set var13,
         long var14,
         boolean var16,
         long var17,
         boolean var19,
         AircraftArmamentManager.PendingHold var20,
         Map var21,
         Vec3 var22,
         long var23,
         int var25,
         Object var26
      ) {
         if ((var25 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var25 & 2) != 0) {
            var2 = var0.epoch;
         }

         if ((var25 & 4) != 0) {
            var4 = var0.catalogue;
         }

         if ((var25 & 8) != 0) {
            var6 = var0.pod;
         }

         if ((var25 & 16) != 0) {
            var7 = var0.seek;
         }

         if ((var25 & 32) != 0) {
            var8 = var0.seekRevision;
         }

         if ((var25 & 64) != 0) {
            var10 = var0.sight;
         }

         if ((var25 & 128) != 0) {
            var11 = var0.sightSeat;
         }

         if ((var25 & 256) != 0) {
            var12 = var0.seekFingerprint;
         }

         if ((var25 & 512) != 0) {
            var13 = var0.seekChannels;
         }

         if ((var25 & 1024) != 0) {
            var14 = var0.designationGeneration;
         }

         if ((var25 & 2048) != 0) {
            var16 = var0.designating;
         }

         if ((var25 & 4096) != 0) {
            var17 = var0.stabilizeGeneration;
         }

         if ((var25 & 8192) != 0) {
            var19 = var0.stabilizing;
         }

         if ((var25 & 16384) != 0) {
            var20 = var0.hold;
         }

         if ((var25 & 32768) != 0) {
            var21 = var0.last;
         }

         if ((var25 & 65536) != 0) {
            var22 = var0.helmet;
         }

         if ((var25 & 131072) != 0) {
            var23 = var0.helmetTick;
         }

         return var0.copy(var1, var2, var4, var6, var7, var8, var10, var11, var12, var13, var14, var16, var17, var19, var20, var21, var22, var23);
      }

      @NotNull
      @Override
      public String toString() {
         return "Lease(vehicle="
            + this.vehicle
            + ", epoch="
            + this.epoch
            + ", catalogue="
            + this.catalogue
            + ", pod="
            + this.pod
            + ", seek="
            + this.seek
            + ", seekRevision="
            + this.seekRevision
            + ", sight="
            + this.sight
            + ", sightSeat="
            + this.sightSeat
            + ", seekFingerprint="
            + this.seekFingerprint
            + ", seekChannels="
            + this.seekChannels
            + ", designationGeneration="
            + this.designationGeneration
            + ", designating="
            + this.designating
            + ", stabilizeGeneration="
            + this.stabilizeGeneration
            + ", stabilizing="
            + this.stabilizing
            + ", hold="
            + this.hold
            + ", last="
            + this.last
            + ", helmet="
            + this.helmet
            + ", helmetTick="
            + this.helmetTick
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + Long.hashCode(this.epoch);
         result = result * 31 + Long.hashCode(this.catalogue);
         result = result * 31 + Boolean.hashCode(this.pod);
         result = result * 31 + this.seek.hashCode();
         result = result * 31 + Long.hashCode(this.seekRevision);
         result = result * 31 + Boolean.hashCode(this.sight);
         result = result * 31 + Integer.hashCode(this.sightSeat);
         result = result * 31 + this.seekFingerprint.hashCode();
         result = result * 31 + this.seekChannels.hashCode();
         result = result * 31 + Long.hashCode(this.designationGeneration);
         result = result * 31 + Boolean.hashCode(this.designating);
         result = result * 31 + Long.hashCode(this.stabilizeGeneration);
         result = result * 31 + Boolean.hashCode(this.stabilizing);
         result = result * 31 + (this.hold == null ? 0 : this.hold.hashCode());
         result = result * 31 + this.last.hashCode();
         result = result * 31 + (this.helmet == null ? 0 : this.helmet.hashCode());
         return result * 31 + Long.hashCode(this.helmetTick);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftArmamentManager.Lease var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (this.epoch != var2.epoch) {
            return false;
         } else if (this.catalogue != var2.catalogue) {
            return false;
         } else if (this.pod != var2.pod) {
            return false;
         } else if (!Intrinsics.areEqual(this.seek, var2.seek)) {
            return false;
         } else if (this.seekRevision != var2.seekRevision) {
            return false;
         } else if (this.sight != var2.sight) {
            return false;
         } else if (this.sightSeat != var2.sightSeat) {
            return false;
         } else if (!Intrinsics.areEqual(this.seekFingerprint, var2.seekFingerprint)) {
            return false;
         } else if (!Intrinsics.areEqual(this.seekChannels, var2.seekChannels)) {
            return false;
         } else if (this.designationGeneration != var2.designationGeneration) {
            return false;
         } else if (this.designating != var2.designating) {
            return false;
         } else if (this.stabilizeGeneration != var2.stabilizeGeneration) {
            return false;
         } else if (this.stabilizing != var2.stabilizing) {
            return false;
         } else if (!Intrinsics.areEqual(this.hold, var2.hold)) {
            return false;
         } else if (!Intrinsics.areEqual(this.last, var2.last)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.helmet, var2.helmet) ? false : this.helmetTick == var2.helmetTick;
         }
      }
   }

      private static final class PendingHold {
      private final long id;
      private final long tick;
      @Nullable
      private String mode;
      @Nullable
      private Vec3 point;
      @Nullable
      private VehicleEntity painted;

      public PendingHold(long id, long tick) {
         this.id = id;
         this.tick = tick;
      }

      public final long getId() {
         return this.id;
      }

      public final long getTick() {
         return this.tick;
      }

      @Nullable
      public final String getMode() {
         return this.mode;
      }

      public final void setMode(@Nullable String var1) {
         this.mode = var1;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final void setPoint(@Nullable Vec3 var1) {
         this.point = var1;
      }

      @Nullable
      public final VehicleEntity getPainted() {
         return this.painted;
      }

      public final void setPainted(@Nullable VehicleEntity var1) {
         this.painted = var1;
      }
   }

      private static final class PodChannelMemo {
      @Nullable
      private final Object stores;
      @NotNull
      private final List<String> channels;

      public PodChannelMemo(@Nullable Object stores, @NotNull List<String> channels) {
         super();
         Intrinsics.checkNotNullParameter(channels, "channels");
         this.stores = stores;
         this.channels = channels;
      }

      @Nullable
      public final Object getStores() {
         return this.stores;
      }

      @NotNull
      public final List<String> getChannels() {
         return this.channels;
      }
   }

      private static final class SelectionMemo {
      @NotNull
      private final CompoundTag tag;
      private final int hash;
      private final long catalogue;
      @Nullable
      private final JsonObject definition;
      @NotNull
      private final JsonObject json;

      public SelectionMemo(@NotNull CompoundTag tag, int hash, long catalogue, @Nullable JsonObject definition, @NotNull JsonObject json) {
         super();
         Intrinsics.checkNotNullParameter(tag, "tag");
         Intrinsics.checkNotNullParameter(json, "json");
         this.tag = tag;
         this.hash = hash;
         this.catalogue = catalogue;
         this.definition = definition;
         this.json = json;
      }

      @NotNull
      public final CompoundTag getTag() {
         return this.tag;
      }

      public final int getHash() {
         return this.hash;
      }

      public final long getCatalogue() {
         return this.catalogue;
      }

      @Nullable
      public final JsonObject getDefinition() {
         return this.definition;
      }

      @NotNull
      public final JsonObject getJson() {
         return this.json;
      }
   }

      private static final class VisualReceipt {
      private final int entityId;
      @NotNull
      private final ResourceLocation dimension;
      private final long catalogue;
      private final long revision;

      public VisualReceipt(int entityId, @NotNull ResourceLocation dimension, long catalogue, long revision) {
         super();
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         this.entityId = entityId;
         this.dimension = dimension;
         this.catalogue = catalogue;
         this.revision = revision;
      }

      public final int getEntityId() {
         return this.entityId;
      }

      @NotNull
      public final ResourceLocation getDimension() {
         return this.dimension;
      }

      public final long getCatalogue() {
         return this.catalogue;
      }

      public final long getRevision() {
         return this.revision;
      }

      public final int component1() {
         return this.entityId;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.dimension;
      }

      public final long component3() {
         return this.catalogue;
      }

      public final long component4() {
         return this.revision;
      }

      @NotNull
      public final AircraftArmamentManager.VisualReceipt copy(int entityId, @NotNull ResourceLocation dimension, long catalogue, long revision) {
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         return new AircraftArmamentManager.VisualReceipt(entityId, dimension, catalogue, revision);
      }

      // $VF: synthetic method
      public static AircraftArmamentManager.VisualReceipt copy$default(
         AircraftArmamentManager.VisualReceipt var0, int var1, ResourceLocation var2, long var3, long var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.entityId;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.dimension;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.catalogue;
         }

         if ((var7 & 8) != 0) {
            var5 = var0.revision;
         }

         return var0.copy(var1, var2, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "VisualReceipt(entityId="
            + this.entityId
            + ", dimension="
            + this.dimension
            + ", catalogue="
            + this.catalogue
            + ", revision="
            + this.revision
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.entityId);
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + Long.hashCode(this.catalogue);
         return result * 31 + Long.hashCode(this.revision);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftArmamentManager.VisualReceipt var2)) {
            return false;
         } else if (this.entityId != var2.entityId) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else {
            return this.catalogue != var2.catalogue ? false : this.revision == var2.revision;
         }
      }
   }
}
