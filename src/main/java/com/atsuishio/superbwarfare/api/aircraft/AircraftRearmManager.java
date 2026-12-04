package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.items.wrapper.PlayerOffhandInvWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftRearmManager {
   @NotNull
   public static final AircraftRearmManager INSTANCE = new AircraftRearmManager();
   @NotNull
   public static final String TAKEOFF_KEY = "BvpAircraftTakeoffLoadout";
   @NotNull
   private static final String PLAYER_AMMO_PREFIX = "player_ammo:";
   @NotNull
   private static final WeakHashMap<VehicleEntity, AircraftRearmManager.TrackState> states = new WeakHashMap<>();

   private AircraftRearmManager() {
   }

   private final AircraftRearmManager.TrackState state(VehicleEntity vehicle) {
      Map $this$getOrPut$iv = states;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(vehicle);
      Object var10000;
      if (value$iv == null) {
         int $i$a$-getOrPut-AircraftRearmManager$state$1 = 0;
         Object answer$iv = new AircraftRearmManager.TrackState();
         $this$getOrPut$iv.put(vehicle, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      return (AircraftRearmManager.TrackState)var10000;
   }

   @JvmStatic
   @Nullable
   public static final CompoundTag takeoffTag(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      CompoundTag root = vehicle.getPersistentData();
      if (!root.contains("BvpAircraftTakeoffLoadout", 10)) {
         return null;
      } else {
         CompoundTag tag = root.getCompound("BvpAircraftTakeoffLoadout");
         int $i$a$-takeIf-AircraftRearmManager$takeoffTag$1 = 0;
         return tag.getBoolean("Saved") ? tag : null;
      }
   }

   @JvmStatic
   public static final void captureTakeoffSnapshot(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         CompoundTag tag = new CompoundTag();
         tag.putBoolean("Saved", true);
         JsonObject def = AircraftArmamentManager.definition(vehicle);
         CompoundTag selOut = new CompoundTag();
         CompoundTag countsOut = new CompoundTag();
         if (def != null) {
            CompoundTag eq = AircraftArmamentManager.INSTANCE.equipmentTag$superbwarfare(vehicle);
            CompoundTag sel = eq.getCompound("Selections");
            CompoundTag counts = eq.getCompound("Counts");
            Iterable $this$associateBy$iv = AircraftArmamentRegistry.INSTANCE.mounts(def);
            int $i$f$associateBy = 0;
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            int $i$f$associateByTo = 0;

            for (Object element$iv$iv : $this$associateBy$iv) {
               JsonObject element$iv = (JsonObject)element$iv$iv;
               int $i$a$-associateBy-AircraftRearmManager$captureTakeoffSnapshot$available$1 = 0;
               destination$iv$iv.put(element$iv.get("Id").getAsString(), element$iv$iv);
            }

            Map available = destination$iv$iv;

            for (String mountId : sel.getAllKeys()) {
               JsonObject var10000 = (JsonObject)available.get(mountId);
               if (var10000 != null) {
                  JsonObject mount = var10000;
                  String storeId = sel.getString(mountId);
                  JsonArray var42 = mount.getAsJsonArray("AllowedStores");
                  boolean var44;
                  if (var42 != null) {
                     Iterable $this$any$iv = (Iterable)var42;
                     int $i$f$any = 0;
                     boolean var43;
                     if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                        var43 = false;
                     } else {
                        Iterator var39 = $this$any$iv.iterator();

                        while (true) {
                           if (!var39.hasNext()) {
                              var43 = false;
                              break;
                           }

                           Object element$iv = var39.next();
                           JsonElement it = (JsonElement)element$iv;
                           int $i$a$-any-AircraftRearmManager$captureTakeoffSnapshot$1 = 0;
                           if (Intrinsics.areEqual(it.getAsString(), storeId)) {
                              var43 = true;
                              break;
                           }
                        }
                     }

                     var44 = var43;
                  } else {
                     var44 = false;
                  }

                  if (var44) {
                     var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
                     if (var10000 != null) {
                        JsonObject store = var10000;
                        selOut.putString(mountId, storeId);
                        $i$f$associateByTo = AircraftPylonRacks.INSTANCE.maxCopies(def, mount, store);
                        countsOut.putInt(mountId, RangesKt.coerceIn(counts.getInt(mountId), 1, $i$f$associateByTo));
                     }
                  }
               }
            }

            for (Entry var30 : AircraftGunTurrets.INSTANCE.defaults(def).entrySet()) {
               String station = (String)var30.getKey();
               String defaultFit = (String)var30.getValue();
               if (!selOut.contains(station)) {
                  selOut.putString(station, defaultFit);
                  countsOut.putInt(station, 1);
               }
            }
         }

         tag.put("Selections", (Tag)selOut);
         tag.put("Counts", (Tag)countsOut);
         CompoundTag gunsOut = new CompoundTag();

         for (String weaponName : INSTANCE.activeGunChannelsFor(vehicle, def, selOut)) {
            GunData var46 = vehicle.getGunDataMap().get(weaponName);
            if (var46 != null) {
               GunData data = var46;
               if (!data.useBackpackAmmo() && !data.meleeOnly()) {
                  int mag = data.get(GunProp.MAGAZINE).intValue();
                  if (mag > 0) {
                     gunsOut.putInt(weaponName, mag);
                  }
               }
            }
         }

         tag.put("GunTargets", (Tag)gunsOut);
         AircraftCartridges.Counts cmCap = INSTANCE.targetCountermeasureCapacity(vehicle, def, selOut);
         tag.putInt("FlareTarget", cmCap.getFlares());
         tag.putInt("ChaffTarget", cmCap.getChaff());
         vehicle.getPersistentData().put("BvpAircraftTakeoffLoadout", (Tag)tag);
      }
   }

   @JvmStatic
   public static final void onLoadoutConfigured(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         AircraftRearmManager.TrackState st = INSTANCE.state(vehicle);
         st.setActive(null);
         st.setPartialConfirmPilot(null);
         st.setPartialConfirmUntil(Long.MIN_VALUE);
         captureTakeoffSnapshot(vehicle);
         st.setLastSentJson("");
      }
   }

   @JvmStatic
   public static final void cancelIfActive(@NotNull VehicleEntity vehicle, @Nullable String reason) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftRearmManager.TrackState var10000 = states.get(vehicle);
      if (var10000 != null) {
         AircraftRearmManager.TrackState st = var10000;
         AircraftRearmManager.ActiveRearm var11 = st.getActive();
         if (var11 != null) {
            AircraftRearmManager.ActiveRearm active = var11;
            st.setActive(null);
            long now = vehicle.level().getGameTime();
            CharSequence pilot = reason;
            if (pilot != null && !StringsKt.isBlank(pilot)) {
               st.setNoticeText(reason);
               st.setNoticeMissing("");
               st.setNoticeUntil(now + 80L);
            }

            st.setLastSentJson("");
            Level var8 = vehicle.level();
            Player var7 = (var8 instanceof ServerLevel ? (ServerLevel)var8 : null) != null
               ? (var8 instanceof ServerLevel ? (ServerLevel)var8 : null).getPlayerByUUID(active.getPilotId())
               : null;
            ServerPlayer pilotx = var7 instanceof ServerPlayer ? (ServerPlayer)var7 : null;
            if (pilotx != null && pilotx.getVehicle() == vehicle) {
               CharSequence var10 = reason;
               if (var10 != null && !StringsKt.isBlank(var10)) {
                  pilotx.displayClientMessage((Component)Component.literal(reason), true);
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void cancelIfActive$default(VehicleEntity var0, String var1, int var2, Object var3) {
      if ((var2 & 2) != 0) {
         var1 = null;
      }

      cancelIfActive(var0, var1);
   }

   @JvmStatic
   public static final void tickAircraft(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         Level var3 = vehicle.level();
         ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
         if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
            ServerLevel level = var10000;
            long now = level.getGameTime();
            AircraftRearmManager.TrackState st = INSTANCE.state(vehicle);
            if (vehicle.isAlive() && !vehicle.isWreck() && !vehicle.isRemoved()) {
               boolean onGround = vehicle.onGround();
               if (st.getWasOnGround() && !onGround) {
                  if (takeoffTag(vehicle) == null || !INSTANCE.hasAnyExpenditure(vehicle)) {
                     captureTakeoffSnapshot(vehicle);
                  }

                  if (st.getActive() != null) {
                     cancelIfActive(vehicle, "Re-arm cancelled — aircraft moved.");
                  }

                  st.setPartialConfirmPilot(null);
                  st.setPartialConfirmUntil(Long.MIN_VALUE);
               }

               st.setWasOnGround(onGround);
               ServerPlayer pilot = INSTANCE.seatedPilot(vehicle);
               boolean stopped = AircraftRearmPolicy.isStoppedOnGround(vehicle);
               AircraftRearmManager.ActiveRearm active = st.getActive();
               if (active != null) {
                  if (!stopped) {
                     cancelIfActive(vehicle, "Re-arm cancelled — aircraft moved.");
                     INSTANCE.syncToPilot(vehicle, pilot, st, now);
                  } else if (pilot != null && Intrinsics.areEqual(pilot.getUUID(), active.getPilotId())) {
                     int var10 = active.getTicksRemaining();
                     active.setTicksRemaining(var10 + -1);
                     if (active.getTicksRemaining() <= 0) {
                        st.setActive(null);
                        INSTANCE.finishRearm(pilot, vehicle, active.getPartial(), st, now);
                        INSTANCE.syncToPilot(vehicle, pilot, st, now);
                     } else {
                        if (active.getTicksRemaining() % 2 == 0) {
                           INSTANCE.syncToPilot(vehicle, pilot, st, now);
                        }
                     }
                  } else {
                     cancelIfActive(vehicle, "Re-arm cancelled.");
                  }
               } else if (pilot == null) {
                  st.setLastSentPilot(null);
                  st.setLastSentJson("");
               } else {
                  if (st.getPartialConfirmPilot() != null && now > st.getPartialConfirmUntil()) {
                     st.setPartialConfirmPilot(null);
                     st.setPartialConfirmUntil(Long.MIN_VALUE);
                  }

                  if (st.getNoticeText().length() > 0 && now > st.getNoticeUntil()) {
                     st.setNoticeText("");
                     st.setNoticeMissing("");
                  }

                  boolean pilotChanged = !Intrinsics.areEqual(st.getLastSentPilot(), pilot.getUUID());
                  if (pilotChanged || now - st.getLastCheckTick() >= 5L) {
                     st.setLastCheckTick(now);
                     INSTANCE.syncToPilot(vehicle, pilot, st, now);
                  }
               }
            } else {
               if (st.getActive() != null) {
                  cancelIfActive(vehicle, null);
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void handleRequest(@NotNull ServerPlayer player, @NotNull VehicleEntity vehicle, @NotNull JsonObject body) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(body, "body");
      if (AircraftCountermeasures.Companion.isAircraft(vehicle)) {
         if (INSTANCE.seatedPilot(vehicle) == player) {
            ServerLevel level;
            long now;
            AircraftRearmManager.TrackState st;
            String var10000;
            label85: {
               level = player.serverLevel();
               now = level.getGameTime();
               st = INSTANCE.state(vehicle);
               JsonElement takeoff = body.get("KeyLabel");
               if (takeoff != null) {
                  int $i$a$-takeIf-AircraftRearmManager$handleRequest$keyLabel$1 = 0;
                  JsonElement var9 = takeoff.isJsonPrimitive() && takeoff.getAsJsonPrimitive().isString() ? takeoff : null;
                  if (var9 != null) {
                     String demands = var9.getAsString();
                     if (demands != null) {
                        String exempt = StringsKt.trim(demands).toString();
                        if (exempt != null) {
                           var10000 = StringsKt.take(exempt, 16);
                           break label85;
                        }
                     }
                  }
               }

               var10000 = null;
            }

            if (var10000 == null) {
               var10000 = "";
            }

            CharSequence var17 = var10000;
            if (StringsKt.isBlank(var17)) {
               int $i$a$-ifBlank-AircraftRearmManager$handleRequest$keyLabel$2 = 0;
               var10000 = "F";
            } else {
               var10000 = var17;
            }

            String keyLabel = var10000;
            if (st.getActive() == null) {
               if (!AircraftRearmPolicy.isStoppedOnGround(vehicle)) {
                  String msg = "Land and come to a complete stop to re-arm.";
                  st.setNoticeText(msg);
                  st.setNoticeMissing("");
                  st.setNoticeUntil(now + 60L);
                  player.displayClientMessage((Component)Component.literal(msg), true);
                  INSTANCE.syncToPilot(vehicle, player, st, now);
               } else {
                  CompoundTag var30 = takeoffTag(vehicle);
                  if (var30 == null) {
                     AircraftRearmManager $this$handleRequest_u24lambda_u246 = INSTANCE;
                     int $i$a$-run-AircraftRearmManager$handleRequest$takeoff$1 = 0;
                     captureTakeoffSnapshot(vehicle);
                     var30 = takeoffTag(vehicle);
                     if (var30 == null) {
                        return;
                     }
                  }

                  CompoundTag takeoff = var30;
                  List demands = (List)INSTANCE.buildDemands(vehicle, takeoff).component1();
                  boolean exempt = INSTANCE.isExempt(player, vehicle);
                  Map available = exempt ? MapsKt.emptyMap() : INSTANCE.collectAvailableItems(player, vehicle, demands);
                  AircraftRearmPolicy.Plan plan = AircraftRearmPolicy.plan(demands, available, exempt);
                  switch (plan.getOutcome()) {
                     case UP_TO_DATE: {
                        String msg = "Aircraft munitions are already fully loaded.";
                        st.setNoticeText(msg);
                        st.setNoticeMissing("");
                        st.setNoticeUntil(now + 60L);
                        st.setPartialConfirmPilot(null);
                        player.displayClientMessage((Component)Component.literal(msg), true);
                        break;
                     }
                     case FULL:
                        st.setPartialConfirmPilot(null);
                        st.setPartialConfirmUntil(Long.MIN_VALUE);
                        st.setNoticeText("");
                        st.setNoticeMissing("");
                        UUID var31 = player.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var31, "getUUID(...)");
                        st.setActive(new AircraftRearmManager.ActiveRearm(var31, false, 300, keyLabel));
                        level.playSound(null, vehicle.getX(), vehicle.getY(), vehicle.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.45F, 1.35F);
                        break;
                     case NONE: {
                        st.setPartialConfirmPilot(null);
                        st.setPartialConfirmUntil(Long.MIN_VALUE);
                        String missingText = AircraftRearmPolicy.formatMissing(
                           plan.getShortfalls(), (Function1<? super String, String>)(new Function1<String, String>(INSTANCE) {
                              public final String invoke(String p0) {
                                 Intrinsics.checkNotNullParameter(p0, "p0");
                                 return ((AircraftRearmManager)this.receiver).describeAmmoKey(p0);
                              }

                              // $VF: synthetic method
                              // $VF: bridge method
                              public Object invoke(Object p1) {
                                 return this.invoke((String)p1);
                              }
                           })
                        );
                        String msg = "Re-arm requires: " + missingText;
                        st.setNoticeText(msg);
                        st.setNoticeMissing(missingText);
                        st.setNoticeUntil(now + 120L);
                        player.displayClientMessage((Component)Component.literal(StringsKt.take(msg, 220)), true);
                        if (msg.length() > 100) {
                           player.sendSystemMessage((Component)Component.literal(msg));
                        }
                        break;
                     }
                     case PARTIAL:
                        boolean alreadyConfirmed = Intrinsics.areEqual(st.getPartialConfirmPilot(), player.getUUID()) && now <= st.getPartialConfirmUntil();
                        if (alreadyConfirmed) {
                           st.setPartialConfirmPilot(null);
                           st.setPartialConfirmUntil(Long.MIN_VALUE);
                           st.setNoticeText("");
                           st.setNoticeMissing("");
                           UUID var10003 = player.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
                           st.setActive(new AircraftRearmManager.ActiveRearm(var10003, true, 300, keyLabel));
                           level.playSound(null, vehicle.getX(), vehicle.getY(), vehicle.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.45F, 1.25F);
                        } else {
                           String missingTextx = AircraftRearmPolicy.formatMissing(
                              plan.getShortfalls(), (Function1<? super String, String>)(new Function1<String, String>(INSTANCE) {
                                 public final String invoke(String p0) {
                                    Intrinsics.checkNotNullParameter(p0, "p0");
                                    return ((AircraftRearmManager)this.receiver).describeAmmoKey(p0);
                                 }

                                 // $VF: synthetic method
                                 // $VF: bridge method
                                 public Object invoke(Object p1) {
                                    return this.invoke((String)p1);
                                 }
                              })
                           );
                           String prompt = AircraftRearmPolicy.partialPromptMessage(keyLabel);
                           st.setPartialConfirmPilot(player.getUUID());
                           st.setPartialConfirmUntil(now + 200);
                           st.setNoticeText(prompt);
                           st.setNoticeMissing("Re-arm requires: " + missingTextx);
                           st.setNoticeUntil(st.getPartialConfirmUntil());
                           player.displayClientMessage((Component)Component.literal(prompt), true);
                           player.sendSystemMessage((Component)Component.literal("Re-arm requires: " + missingTextx));
                           player.sendSystemMessage((Component)Component.literal(prompt));
                        }
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }

                  st.setLastSentJson("");
                  INSTANCE.syncToPilot(vehicle, player, st, now);
               }
            }
         }
      }
   }

   private final void finishRearm(ServerPlayer player, VehicleEntity vehicle, boolean allowPartial, AircraftRearmManager.TrackState st, long now) {
      CompoundTag var10000 = takeoffTag(vehicle);
      if (var10000 != null) {
         CompoundTag takeoff = var10000;
         Pair var8 = this.buildDemands(vehicle, takeoff);
         List demands = (List)var8.component1();
         Map gunConsumers = (Map)var8.component2();
         boolean exempt = this.isExempt(player, vehicle);
         Map available = exempt ? MapsKt.emptyMap() : this.collectAvailableItems(player, vehicle, demands);
         AircraftRearmPolicy.Plan plan = AircraftRearmPolicy.plan(demands, available, exempt);
         if (!plan.getNeedsWork()) {
            st.setNoticeText("Re-arm complete.");
            st.setNoticeMissing("");
            st.setNoticeUntil(now + 60L);
         } else if (plan.getOutcome() != AircraftRearmPolicy.Outcome.NONE && (allowPartial || plan.getOutcome() != AircraftRearmPolicy.Outcome.PARTIAL)) {
            if (!exempt) {
               this.consumeItems(player, vehicle, plan.getItemsToConsume(), gunConsumers);
            }

            JsonObject def = AircraftArmamentManager.definition(vehicle);
            CompoundTag eq = AircraftArmamentManager.INSTANCE.equipmentTag$superbwarfare(vehicle);
            CompoundTag selTag = eq.getCompound("Selections");
            CompoundTag countsTag = eq.getCompound("Counts");
            CompoundTag firedTag = eq.getCompound("Fired");
            CompoundTag paidTag = eq.getCompound("Paid");
            CompoundTag takeoffSel = takeoff.getCompound("Selections");
            CompoundTag takeoffCounts = takeoff.getCompound("Counts");
            boolean armamentChanged = false;
            int addFlares = 0;
            int addChaff = 0;

            for (AircraftRearmPolicy.AllocatedLine alloc : plan.getAllocations()) {
               AircraftRearmPolicy.DemandLine line = alloc.getLine();
               switch (line.getKind()) {
                  case PYLON_STORE:
                     String mountId = line.getId();
                     String storeId = takeoffSel.getString(mountId);
                     int copies = RangesKt.coerceAtLeast(takeoffCounts.getInt(mountId), 1);
                     if (def == null) {
                        break;
                     }

                     int $i$a$-let-AircraftRearmManager$finishRearm$mount$1 = 0;
                     List store = AircraftArmamentRegistry.INSTANCE.mounts(def);
                     if (store == null) {
                        break;
                     }

                     Iterable currentlySame = store;
                     $i$a$-let-AircraftRearmManager$finishRearm$mount$1 = 0;
                     Iterator newRemaining = currentlySame.iterator();

                     while (true) {
                        if (newRemaining.hasNext()) {
                           Object element$iv = newRemaining.next();
                           JsonObject it = (JsonObject)element$iv;
                           int $i$a$-firstOrNull-AircraftRearmManager$finishRearm$mount$2 = 0;
                           if (!Intrinsics.areEqual(it.get("Id").getAsString(), mountId)) {
                              continue;
                           }

                           var10000 = (CompoundTag)element$iv;
                           break;
                        }

                        var10000 = null;
                        break;
                     }

                     JsonObject cap = (JsonObject)var10000;
                     if (cap != null) {
                        JsonObject var53 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
                        if (var53 != null) {
                           JsonObject storex = var53;
                           AircraftArmamentRegistry var54 = AircraftArmamentRegistry.INSTANCE;
                           JsonElement var10002 = storex.get("Capacity");
                           int capx = var54.mountCapacity(cap, var10002 != null ? var10002.getAsInt() : 1) * copies;
                           boolean currentlySamex = Intrinsics.areEqual(selTag.getString(mountId), storeId)
                              && RangesKt.coerceAtLeast(countsTag.getInt(mountId), 1) == copies;
                           $i$a$-let-AircraftRearmManager$finishRearm$mount$1 = currentlySamex
                              ? RangesKt.coerceIn(capx - firedTag.getInt(mountId), 0, capx)
                              : 0;
                           int newRemainingx = RangesKt.coerceIn($i$a$-let-AircraftRearmManager$finishRearm$mount$1 + alloc.getUnitsToRestore(), 0, capx);
                           if (newRemainingx > 0 || line.getFreePylonRestore()) {
                              selTag.putString(mountId, storeId);
                              countsTag.putInt(mountId, copies);
                              int newFired = RangesKt.coerceAtLeast(capx - newRemainingx, 0);
                              if (newFired == 0) {
                                 firedTag.remove(mountId);
                              } else {
                                 firedTag.putInt(mountId, newFired);
                              }

                              if (!exempt && alloc.getItemsToConsume() > 0) {
                                 int existingPaid = currentlySamex ? paidTag.getInt(mountId) : 0;
                                 paidTag.putInt(mountId, RangesKt.coerceIn(existingPaid + alloc.getUnitsToRestore(), 0, newRemainingx));
                              } else if (!currentlySamex) {
                                 paidTag.remove(mountId);
                              }

                              armamentChanged = true;
                           }
                        }
                     }
                     break;
                  case GUN_MAGAZINE:
                     String weaponName = line.getId();
                     vehicle.modifyGunData(weaponName, AircraftRearmManager::finishRearm$lambda$9);
                     break;
                  case FLARES:
                     addFlares += alloc.getUnitsToRestore();
                     break;
                  case CHAFF:
                     addChaff += alloc.getUnitsToRestore();
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }

            if (armamentChanged) {
               eq.put("Selections", (Tag)selTag);
               eq.put("Counts", (Tag)countsTag);
               eq.put("Fired", (Tag)firedTag);
               eq.put("Paid", (Tag)paidTag);
               eq.remove("LastFire");
               eq.remove("GroupCursor");
               eq.putLong("Revision", eq.getLong("Revision") + 1L);
               AircraftArmamentManager.INSTANCE.publishFromRearm$superbwarfare(vehicle);
            }

            if (addFlares > 0 || addChaff > 0) {
               vehicle.aircraftCountermeasuresAccess$superbwarfare().rearmCartridges$superbwarfare(addFlares, addChaff);
            }

            vehicle.setChanged();
            vehicle.level().playSound(null, vehicle.getX(), vehicle.getY(), vehicle.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.85F, 1.15F);
            String doneMsg = plan.getOutcome() == AircraftRearmPolicy.Outcome.PARTIAL ? "Partial re-arm complete." : "Re-arm complete.";
            st.setNoticeText(doneMsg);
            st.setNoticeMissing("");
            st.setNoticeUntil(now + 70L);
            st.setLastSentJson("");
            player.displayClientMessage((Component)Component.literal(doneMsg), true);
         } else {
            String missingText = AircraftRearmPolicy.formatMissing(
               plan.getShortfalls(), (Function1<? super String, String>)(new Function1<String, String>(this) {
                  public final String invoke(String p0) {
                     Intrinsics.checkNotNullParameter(p0, "p0");
                     return ((AircraftRearmManager)this.receiver).describeAmmoKey(p0);
                  }

                  // $VF: synthetic method
                  // $VF: bridge method
                  public Object invoke(Object p1) {
                     return this.invoke((String)p1);
                  }
               })
            );
            String msg = "Re-arm interrupted — missing: " + missingText;
            st.setNoticeText(msg);
            st.setNoticeMissing(missingText);
            st.setNoticeUntil(now + 100L);
            player.displayClientMessage((Component)Component.literal(StringsKt.take(msg, 220)), true);
         }
      }
   }

   private final void syncToPilot(VehicleEntity vehicle, ServerPlayer pilot, AircraftRearmManager.TrackState st, long now) {
      if (pilot != null) {
         boolean stopped = AircraftRearmPolicy.isStoppedOnGround(vehicle);
         AircraftRearmManager.ActiveRearm active = st.getActive();
         boolean var10000;
         if (stopped && active == null) {
            CompoundTag takeoff = takeoffTag(vehicle);
            var10000 = takeoff != null && !((Collection)this.buildDemands(vehicle, takeoff).getFirst()).isEmpty();
         } else {
            var10000 = false;
         }

         boolean needsRearm = var10000;
         boolean showPrompt = stopped && active == null && needsRearm;
         boolean partialPending = showPrompt && Intrinsics.areEqual(st.getPartialConfirmPilot(), pilot.getUUID()) && now <= st.getPartialConfirmUntil();
         boolean noticeActive = st.getNoticeText().length() > 0 && now <= st.getNoticeUntil();
         JsonObject serialized = new JsonObject();
         int $i$a$-apply-AircraftRearmManager$syncToPilot$payload$1 = 0;
         serialized.addProperty("Vehicle", vehicle.getUUID().toString());
         serialized.addProperty("EntityId", vehicle.getId());
         JsonObject var16 = new JsonObject();
         String var18 = "Rearm";
         int $i$a$-apply-AircraftRearmManager$syncToPilot$payload$1$1 = 0;
         var16.addProperty("ShowPrompt", showPrompt);
         var16.addProperty("Active", active != null);
         var16.addProperty("Partial", active != null ? active.getPartial() : false);
         var16.addProperty("TicksLeft", active != null ? active.getTicksRemaining() : 0);
         var16.addProperty("TotalTicks", 300);
         var16.addProperty("PartialPending", partialPending);
         var16.addProperty("Notice", noticeActive ? st.getNoticeText() : "");
         var16.addProperty("Missing", noticeActive ? st.getNoticeMissing() : "");
         Unit var21 = Unit.INSTANCE;
         serialized.add(var18, (JsonElement)var16);
         String var24 = serialized.toString();
         Intrinsics.checkNotNullExpressionValue(var24, "toString(...)");
         String serializedx = var24;
         if (!Intrinsics.areEqual(serializedx, st.getLastSentJson()) || !Intrinsics.areEqual(st.getLastSentPilot(), pilot.getUUID())) {
            st.setLastSentJson(serializedx);
            st.setLastSentPilot(pilot.getUUID());
            AircraftArmamentNetwork.send(pilot, serialized);
         }
      }
   }

   private final Pair<List<AircraftRearmPolicy.DemandLine>, Map<String, Pair<GunData, AmmoConsumer>>> buildDemands(VehicleEntity vehicle, CompoundTag takeoff) {
      ArrayList lines = new ArrayList();
      LinkedHashMap gunConsumers = new LinkedHashMap();
      JsonObject def = AircraftArmamentManager.definition(vehicle);
      if (def != null) {
         CompoundTag eq = AircraftArmamentManager.INSTANCE.equipmentTag$superbwarfare(vehicle);
         CompoundTag curSel = eq.getCompound("Selections");
         CompoundTag curCounts = eq.getCompound("Counts");
         CompoundTag curFired = eq.getCompound("Fired");
         CompoundTag takeoffSel = takeoff.getCompound("Selections");
         CompoundTag takeoffCounts = takeoff.getCompound("Counts");
         Iterable $this$associateBy$iv = AircraftArmamentRegistry.INSTANCE.mounts(def);
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;

         for (Object element$iv$iv : $this$associateBy$iv) {
            JsonObject currentlySame = (JsonObject)element$iv$iv;
            int $i$a$-associateBy-AircraftRearmManager$buildDemands$mountMap$1 = 0;
            destination$iv$iv.put(currentlySame.get("Id").getAsString(), element$iv$iv);
         }

         Map mountMap = destination$iv$iv;

         for (String mountId : takeoffSel.getAllKeys()) {
            JsonObject var10000 = (JsonObject)mountMap.get(mountId);
            if (var10000 != null) {
               JsonObject mount = var10000;
               String storeId = takeoffSel.getString(mountId);
               var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
               if (var10000 != null) {
                  JsonObject store = var10000;
                  $i$f$associateByTo = RangesKt.coerceAtLeast(takeoffCounts.getInt(mountId), 1);
                  List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
                  var $this$all$iv = positions;
                  int $i$f$all = 0;
                  boolean var66;
                  if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                     var66 = true;
                  } else {
                     Iterator var58 = $this$all$iv.iterator();

                     while (true) {
                        if (!var58.hasNext()) {
                           var66 = true;
                           break;
                        }

                        Object element$iv = var58.next();
                        Vec3 it = (Vec3)element$iv;
                        int $i$a$-all-AircraftRearmManager$buildDemands$1 = 0;
                        if (!AircraftWreckBreakup.detachedAt(vehicle, it)) {
                           var66 = false;
                           break;
                        }
                     }
                  }

                  if (!var66) {
                     AircraftArmamentRegistry var67 = AircraftArmamentRegistry.INSTANCE;
                     JsonElement var10002 = store.get("Capacity");
                     int cap = var67.mountCapacity(mount, var10002 != null ? var10002.getAsInt() : 1) * $i$f$associateByTo;
                     boolean currentlySame = Intrinsics.areEqual(curSel.getString(mountId), storeId)
                        && RangesKt.coerceAtLeast(curCounts.getInt(mountId), 1) == $i$f$associateByTo;
                     boolean isReleased = AircraftLoadoutCost.releasedStore(store);
                     if (isReleased) {
                        int curRem = currentlySame
                           ? AircraftLoadoutCost.attached(cap, curFired.getInt(mountId), AircraftRearmManager::buildDemands$lambda$14)
                           : 0;
                        int targetAttached = AircraftLoadoutCost.attached(cap, 0, AircraftRearmManager::buildDemands$lambda$15);
                        int missing = RangesKt.coerceAtLeast(targetAttached - curRem, 0);
                        if (missing > 0) {
                           Collection var68 = lines;
                           Intrinsics.checkNotNull(mountId);
                           var68.add(
                              new AircraftRearmPolicy.DemandLine(
                                 mountId, AircraftRearmPolicy.LineKind.PYLON_STORE, missing, AircraftLoadoutCost.ammoId(store), 1, 0, false, 96, null
                              )
                           );
                        }
                     } else if (!currentlySame) {
                        Collection var69 = lines;
                        Intrinsics.checkNotNull(mountId);
                        var69.add(new AircraftRearmPolicy.DemandLine(mountId, AircraftRearmPolicy.LineKind.PYLON_STORE, 0, null, 0, 0, true, 48, null));
                     }
                  }
               }
            }
         }
      }

      CompoundTag gunTargets = takeoff.getCompound("GunTargets");

      for (String weaponName : gunTargets.getAllKeys()) {
         GunData var70 = vehicle.getGunDataMap().get(weaponName);
         if (var70 != null) {
            GunData data = var70;
            if (!data.useBackpackAmmo() && !data.meleeOnly()) {
               int mag = data.get(GunProp.MAGAZINE).intValue();
               if (mag > 0) {
                  int target = RangesKt.coerceIn(gunTargets.getInt(weaponName), 1, mag);
                  int current = RangesKt.coerceIn(data.ammo.get(), 0, mag);
                  int missing = RangesKt.coerceAtLeast(target - current, 0);
                  if (missing > 0) {
                     AmmoConsumer consumer = GunData.selectedAmmoConsumer$default(data, null, 1, null);
                     if (!consumer.initialized()) {
                        consumer.init();
                     }

                     int loadAmount = RangesKt.coerceAtLeast(consumer.getLoadAmount(), 1);
                     int virtualUnits = RangesKt.coerceAtLeast(data.virtualAmmo.get(), 0);

                     String var71 = switch (consumer.getType()) {
                        case INFINITE, EMPTY -> null;
                        case ITEM -> {
                           ItemStack stack = consumer.stack();
                           if (!stack.isEmpty() && !Intrinsics.areEqual(stack.getItem(), Items.AIR)) {
                              ResourceLocation var73 = ForgeRegistries.ITEMS.getKey(stack.getItem());
                              yield var73 != null ? var73.toString() : null;
                           } else {
                              yield null;
                           }
                        }
                        case PLAYER_AMMO -> {
                           Ammo var72 = consumer.getPlayerAmmoType();
                           if (var72 != null) {
                              Ammo it = var72;
                              int $i$a$-let-AircraftRearmManager$buildDemands$key$1 = 0;
                              yield "player_ammo:" + it.name;
                           } else {
                              yield null;
                           }
                        }
                        default -> null;
                     };

                     String key = var71;
                     if (key != null && StringsKt.startsWith$default(key, "player_ammo:", false, 2, null)) {
                        gunConsumers.put(key, TuplesKt.to(data, consumer));
                     }

                     Collection var74 = lines;
                     Intrinsics.checkNotNull(weaponName);
                     var74.add(
                        new AircraftRearmPolicy.DemandLine(
                           weaponName, AircraftRearmPolicy.LineKind.GUN_MAGAZINE, missing, key, loadAmount, virtualUnits, false, 64, null
                        )
                     );
                  }
               }
            }
         }
      }

      if (CountermeasureConfig.kinematic()) {
         AircraftCountermeasures cm = vehicle.aircraftCountermeasuresAccess$superbwarfare();
         AircraftCartridges.Counts current = cm.currentCartridges$superbwarfare();
         if (current != null) {
            int targetFlares = RangesKt.coerceAtLeast(takeoff.getInt("FlareTarget"), 0);
            int targetChaff = RangesKt.coerceAtLeast(takeoff.getInt("ChaffTarget"), 0);
            int missingFlares = RangesKt.coerceAtLeast(targetFlares - current.getFlares(), 0);
            int missingChaff = RangesKt.coerceAtLeast(targetChaff - current.getChaff(), 0);
            if (missingFlares > 0) {
               ResourceLocation var75 = ForgeRegistries.ITEMS.getKey(ModItems.FLARE_AMMUNITION.get());
               String flareKey = var75 != null ? var75.toString() : null;
               lines.add(new AircraftRearmPolicy.DemandLine("flares", AircraftRearmPolicy.LineKind.FLARES, missingFlares, flareKey, 1, 0, false, 96, null));
            }

            if (missingChaff > 0) {
               ResourceLocation var76 = ForgeRegistries.ITEMS.getKey(ModItems.CHAFF_AMMUNITION.get());
               String chaffKey = var76 != null ? var76.toString() : null;
               lines.add(new AircraftRearmPolicy.DemandLine("chaff", AircraftRearmPolicy.LineKind.CHAFF, missingChaff, chaffKey, 16, 0, false, 96, null));
            }
         }
      }

      return TuplesKt.to(lines, gunConsumers);
   }

   private final boolean hasAnyExpenditure(VehicleEntity vehicle) {
      CompoundTag eq = AircraftArmamentManager.INSTANCE.equipmentTag$superbwarfare(vehicle);
      CompoundTag fired = eq.getCompound("Fired");
      Set var10000 = fired.getAllKeys();
      Intrinsics.checkNotNullExpressionValue(var10000, "getAllKeys(...)");
      var $this$any$iv = var10000;
      int $i$f$any = 0;
      boolean var19;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var19 = false;
      } else {
         label75: {
            for (Object element$iv : $this$any$iv) {
               String it = (String)element$iv;
               int $i$a$-any-AircraftRearmManager$hasAnyExpenditure$1 = 0;
               if (fired.getInt(it) > 0) {
                  var19 = true;
                  break label75;
               }
            }

            var19 = false;
         }
      }

      if (var19) {
         return true;
      } else {
         JsonObject def = AircraftArmamentManager.definition(vehicle);
         CompoundTag var10003 = eq.getCompound("Selections");
         Intrinsics.checkNotNullExpressionValue(var10003, "getCompound(...)");

         for (String weaponName : this.activeGunChannelsFor(vehicle, def, var10003)) {
            GunData var20 = vehicle.getGunDataMap().get(weaponName);
            if (var20 != null) {
               GunData data = var20;
               if (!data.useBackpackAmmo() && !data.meleeOnly()) {
                  int mag = data.get(GunProp.MAGAZINE).intValue();
                  if (mag > 0 && data.ammo.get() < mag) {
                     return true;
                  }
               }
            }
         }

         AircraftCountermeasures cm = vehicle.aircraftCountermeasuresAccess$superbwarfare();
         AircraftCartridges.Counts cur = cm.currentCartridges$superbwarfare();
         AircraftCartridges.Counts cap = cm.cartridgeCapacity$superbwarfare();
         return cur != null && cap != null && (cur.getFlares() < cap.getFlares() || cur.getChaff() < cap.getChaff());
      }
   }

   private final Set<String> activeGunChannelsFor(VehicleEntity vehicle, JsonObject def, CompoundTag selections) {
      LinkedHashSet out = new LinkedHashSet();
      if (def == null) {
         for (String name : vehicle.getGunDataMap().keySet()) {
            out.add(name);
         }

         return out;
      } else {
         JsonArray var10000 = def.getAsJsonArray("BuiltInWeapons");
         if (var10000 != null) {
            Iterable $this$forEach$iv = (Iterable)var10000;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               JsonElement it = (JsonElement)element$iv;
               int $i$a$-forEach-AircraftRearmManager$activeGunChannelsFor$1 = 0;
               out.add(it.getAsString());
            }
         }

         var10000 = def.getAsJsonArray("SuspendedWeapons");
         if (var10000 != null) {
            Iterable var22 = (Iterable)var10000;
            var destination$iv = new HashSet();
            int $i$f$mapTo = 0;

            for (Object item$iv : var22) {
               JsonElement var13 = (JsonElement)item$iv;
               int $i$a$-mapTo-AircraftRearmManager$activeGunChannelsFor$suspended$1 = 0;
               destination$iv.add(var13.getAsString());
            }

            var10000 = (HashSet & Set)destination$iv;
         } else {
            var10000 = SetsKt.emptySet();
         }

         Set suspended = var10000;

         for (String name : vehicle.getGunDataMap().keySet()) {
            if (!suspended.contains(name)) {
               out.add(name);
            }
         }

         for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(def)) {
            JsonElement var32 = mount.get("Id");
            if (var32 != null) {
               String var33 = var32.getAsString();
               if (var33 != null) {
                  String id = var33;
                  String var28 = selections.getString(id);
                  int $i$a$-takeIf-AircraftRearmManager$activeGunChannelsFor$storeId$1 = 0;
                  Intrinsics.checkNotNull(var28);
                  String var34 = !StringsKt.isBlank(var28) ? var28 : null;
                  if (var34 != null) {
                     String storeId = var34;
                     out.addAll(AircraftArmamentManager.INSTANCE.nativeWeapons$superbwarfare(mount, storeId));
                  }
               }
            }
         }

         return out;
      }
   }

   private final AircraftCartridges.Counts targetCountermeasureCapacity(VehicleEntity vehicle, JsonObject def, CompoundTag selections) {
      AircraftCountermeasureDefinition var10000 = AircraftCountermeasures.Companion.definition(vehicle);
      if (var10000 == null) {
         return new AircraftCartridges.Counts(0, 0);
      } else {
         AircraftCountermeasureDefinition cmDef = var10000;
         double share = CountermeasureConfig.splitChaffShare();
         Pair bonus = def != null
            ? AircraftEcmPods.INSTANCE
               .extraCartridges(
                  def,
                  AircraftRearmManager::targetCountermeasureCapacity$lambda$21,
                  AircraftRearmManager::targetCountermeasureCapacity$lambda$22,
                  AircraftRearmManager::targetCountermeasureCapacity$lambda$23
               )
            : TuplesKt.to(0, 0);
         return AircraftCartridges.INSTANCE.capacity(cmDef, share, ((Number)bonus.getFirst()).intValue(), ((Number)bonus.getSecond()).intValue());
      }
   }

   private final boolean isExempt(ServerPlayer player, VehicleEntity vehicle) {
      return AircraftLoadoutCost.exempt(
         player.isCreative(), InventoryTool.hasCreativeAmmoBox((Entity)player), InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle)
      );
   }

   private final IItemHandler playerInventory(ServerPlayer player) {
      IItemHandlerModifiable[] var2 = new IItemHandlerModifiable[]{
         new PlayerMainInvWrapper(player.getInventory()), new PlayerOffhandInvWrapper(player.getInventory())
      };
      return (IItemHandler)(new CombinedInvWrapper(var2));
   }

   private final Map<String, Integer> collectAvailableItems(ServerPlayer player, VehicleEntity vehicle, List<AircraftRearmPolicy.DemandLine> demands) {
      Iterable pInv = demands;
      var destination$iv = new LinkedHashSet();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv : pInv) {
         int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv = 0;
         AircraftRearmPolicy.DemandLine it = (AircraftRearmPolicy.DemandLine)element$iv$iv;
         int $i$a$-mapNotNullTo-AircraftRearmManager$collectAvailableItems$neededKeys$1 = 0;
         String var10000 = it.getAmmoItemId();
         if (var10000 != null) {
            Object it$iv = var10000;
            int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv = 0;
            destination$iv.add(it$iv);
         }
      }

      LinkedHashSet neededKeys = (LinkedHashSet)destination$iv;
      IItemHandler pInvx = this.playerInventory(player);
      VehicleContainerHandler vInv = vehicle.getInventory();
      LinkedHashMap out = new LinkedHashMap();
      Iterator var33 = neededKeys.iterator();
      Intrinsics.checkNotNullExpressionValue(var33, "iterator(...)");
      Iterator $this$forEach$iv$iv = var33;

      while ($this$forEach$iv$iv.hasNext()) {
         var33 = (Iterator)$this$forEach$iv$iv.next();
         Intrinsics.checkNotNullExpressionValue(var33, "next(...)");
         String key = (String)var33;
         if (StringsKt.startsWith$default(key, "player_ammo:", false, 2, null)) {
            String ammoName = StringsKt.removePrefix(key, "player_ammo:");
            Iterable $this$firstOrNull$iv = (Iterable)AircraftRearmManager.EntriesMappings.entries$0;
            int $i$f$firstOrNull = 0;
            Iterator var28 = $this$firstOrNull$iv.iterator();

            while (true) {
               if (!var28.hasNext()) {
                  var33 = null;
                  break;
               }

               Object element$iv = var28.next();
               Ammo it = (Ammo)element$iv;
               int $i$a$-firstOrNull-AircraftRearmManager$collectAvailableItems$ammoType$1 = 0;
               if (Intrinsics.areEqual(it.name, ammoName)) {
                  var33 = (Iterator)element$iv;
                  break;
               }
            }

            Ammo ammoType = (Ammo)var33;
            if (ammoType != null) {
               int direct = ammoType.get((Player)player);
               $i$f$firstOrNull = InventoryTool.countAmmoItem(pInvx, ammoType);
               int boxesV = InventoryTool.countAmmoItem((IItemHandler)vInv, ammoType);
               out.put(key, direct + $i$f$firstOrNull + boxesV);
            }
         } else {
            Item var35 = this.resolveItem(key);
            if (var35 != null) {
               Item item = var35;
               out.put(key, AircraftLoadoutCost.count((IItemHandler)vInv, item) + AircraftLoadoutCost.count(pInvx, item));
            }
         }
      }

      return out;
   }

   private final void consumeItems(
      ServerPlayer player, VehicleEntity vehicle, Map<String, Integer> itemsToConsume, Map<String, Pair<GunData, AmmoConsumer>> gunConsumers
   ) {
      IItemHandler pInv = this.playerInventory(player);
      VehicleContainerHandler vInv = vehicle.getInventory();

      for (Entry var8 : itemsToConsume.entrySet()) {
         String key = (String)var8.getKey();
         int amount = ((Number)var8.getValue()).intValue();
         if (amount > 0) {
            if (StringsKt.startsWith$default(key, "player_ammo:", false, 2, null)) {
               String ammoName = StringsKt.removePrefix(key, "player_ammo:");
               Iterable $this$firstOrNull$iv = (Iterable)AircraftRearmManager.EntriesMappings.entries$0;
               int $i$f$firstOrNull = 0;
               Iterator inPlayerBoxes = $this$firstOrNull$iv.iterator();

               Object var27;
               while (true) {
                  if (!inPlayerBoxes.hasNext()) {
                     var27 = null;
                     break;
                  }

                  Object element$iv = inPlayerBoxes.next();
                  Ammo it = (Ammo)element$iv;
                  int $i$a$-firstOrNull-AircraftRearmManager$consumeItems$ammoType$1 = 0;
                  if (Intrinsics.areEqual(it.name, ammoName)) {
                     var27 = element$iv;
                     break;
                  }
               }

               var27 = (Ammo)var27;
               if ((Ammo)var27 != null) {
                  Ammo ammoType = (Ammo)var27;
                  int rem = amount;
                  int inVeh = InventoryTool.countAmmoItem((IItemHandler)vInv, ammoType);
                  $i$f$firstOrNull = Math.min(amount, inVeh);
                  if ($i$f$firstOrNull > 0) {
                     InventoryTool.consumeAmmoItem((IItemHandler)vInv, ammoType, $i$f$firstOrNull);
                     rem = amount - $i$f$firstOrNull;
                  }

                  if (rem > 0) {
                     int direct = Math.min(rem, ammoType.get((Player)player));
                     if (direct > 0) {
                        ammoType.add((Player)player, -direct);
                        rem -= direct;
                     }
                  }

                  if (rem > 0) {
                     int inPlayerBoxesx = InventoryTool.countAmmoItem(pInv, ammoType);
                     int takeBoxes = Math.min(rem, inPlayerBoxesx);
                     if (takeBoxes > 0) {
                        InventoryTool.consumeAmmoItem(pInv, ammoType, takeBoxes);
                     }
                  }
               }
            } else {
               Item var10000 = this.resolveItem(key);
               if (var10000 != null) {
                  Item item = var10000;
                  int remaining = this.extractItem((IItemHandler)vInv, item, amount);
                  if (remaining > 0) {
                     this.extractItem(pInv, item, remaining);
                  }
               }
            }
         }
      }
   }

   private final int extractItem(IItemHandler handler, Item item, int amount) {
      int remaining = amount;
      int slot = 0;

      for (int var6 = handler.getSlots(); slot < var6 && remaining > 0; slot++) {
         if (handler.getStackInSlot(slot).is(item)) {
            ItemStack var10000 = handler.extractItem(slot, remaining, false);
            Intrinsics.checkNotNullExpressionValue(var10000, "extractItem(...)");
            ItemStack taken = var10000;
            if (!taken.isEmpty()) {
               remaining -= taken.getCount();
            }
         }
      }

      return RangesKt.coerceAtLeast(remaining, 0);
   }

   private final Item resolveItem(String key) {
      ResourceLocation var2 = ResourceLocation.tryParse(key);
      if (var2 != null) {
         IForgeRegistry var5 = ForgeRegistries.ITEMS;
         int $i$a$-takeIf-AircraftRearmManager$resolveItem$1 = 0;
         ResourceLocation var3 = var5.containsKey(var2) ? var2 : null;
         if (var3 != null) {
            IForgeRegistry it = ForgeRegistries.ITEMS;
            int $i$a$-let-AircraftRearmManager$resolveItem$2 = 0;
            Item var4 = (Item)it.getValue(var3);
            if (var4 != null) {
               $i$a$-takeIf-AircraftRearmManager$resolveItem$1 = 0;
               return !Intrinsics.areEqual(var4, Items.AIR) ? var4 : null;
            }
         }
      }

      return null;
   }

   private final String describeAmmoKey(String key) {
      if (StringsKt.startsWith$default(key, "player_ammo:", false, 2, null)) {
         String var13 = StringsKt.removePrefix(key, "player_ammo:");
         Locale var19 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         String var20 = var13.toLowerCase(var19);
         Intrinsics.checkNotNullExpressionValue(var20, "toLowerCase(...)");
         CharSequence var21 = var20;
         char[] var14 = new char[]{'_'};
         return CollectionsKt.joinToString$default(
               StringsKt.split$default(var21, var14, false, 0, 6, null), " ", null, null, 0, null, AircraftRearmManager::describeAmmoKey$lambda$31, 30, null
            )
            + " Ammo";
      } else {
         Item var10000 = this.resolveItem(key);
         if (var10000 == null) {
            return key;
         } else {
            Item item = var10000;
            String descId = item.getDescriptionId();
            String var17;
            if (Language.getInstance().has(descId)) {
               String $this$filter$iv = Language.getInstance().getOrDefault(descId);
               Intrinsics.checkNotNull($this$filter$iv);
               var17 = $this$filter$iv;
            } else {
               CharSequence var18 = StringsKt.substringAfter$default(key, ':', null, 2, null);
               char[] var15 = new char[]{'_', '/'};
               Iterable $this$filter$iv = StringsKt.split$default(var18, var15, false, 0, 6, null);
               int $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : $this$filter$iv) {
                  String it = (String)element$iv$iv;
                  int $i$a$-filter-AircraftRearmManager$describeAmmoKey$2 = 0;
                  if (it.length() > 0) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               var17 = CollectionsKt.joinToString$default(
                  (Iterable & List)destination$iv$iv, " ", null, null, 0, null, AircraftRearmManager::describeAmmoKey$lambda$34, 30, null
               );
            }

            return var17;
         }
      }
   }

   private final ServerPlayer seatedPilot(VehicleEntity vehicle) {
      Entity it = vehicle.getNthEntity(0);
      ServerPlayer var10000 = it instanceof ServerPlayer ? (ServerPlayer)it : null;
      if ((it instanceof ServerPlayer ? (ServerPlayer)it : null) == null) {
         return null;
      } else {
         ServerPlayer passenger = var10000;
         int $i$a$-takeIf-AircraftRearmManager$seatedPilot$1 = 0;
         return passenger.getVehicle() == vehicle && passenger.isAlive() && !passenger.isSpectator() ? passenger : null;
      }
   }

   @JvmStatic
   public static final void clearRuntime() {
      states.clear();
   }

   private static final void finishRearm$lambda$9(AircraftRearmPolicy.AllocatedLine $alloc, AircraftRearmPolicy.DemandLine $line, boolean $exempt, GunData data) {
      Intrinsics.checkNotNullParameter($alloc, "$alloc");
      Intrinsics.checkNotNullParameter($line, "$line");
      Intrinsics.checkNotNullParameter(data, "data");
      int mag = data.get(GunProp.MAGAZINE).intValue();
      int current = RangesKt.coerceIn(data.ammo.get(), 0, mag);
      int restored = RangesKt.coerceAtLeast($alloc.getUnitsToRestore(), 0);
      int freeVirtual = Math.min(restored, RangesKt.coerceAtLeast($line.getFreeVirtualUnits(), 0));
      if (!$exempt && freeVirtual > 0) {
         data.virtualAmmo.add(-freeVirtual);
      }

      if (!$exempt && $alloc.getItemsToConsume() > 0 && $line.getUnitsPerItem() > 1) {
         int fromItemsNeeded = RangesKt.coerceAtLeast(restored - freeVirtual, 0);
         int supplied = $alloc.getItemsToConsume() * $line.getUnitsPerItem();
         int leftover = RangesKt.coerceAtLeast(supplied - fromItemsNeeded, 0);
         if (leftover > 0) {
            data.virtualAmmo.add(leftover);
         }
      }

      data.resetStatus();
      data.ammo.set(RangesKt.coerceIn(current + restored, 0, mag));
   }

   private static final boolean buildDemands$lambda$14(VehicleEntity $vehicle, JsonObject $mount, JsonObject $store, int $copies, String $storeId, int it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      Intrinsics.checkNotNullParameter($store, "$store");
      return AircraftWreckBreakup.detachedAt($vehicle, AircraftPylonRacks.INSTANCE.launchPosition($mount, $store, $copies, it, $storeId));
   }

   private static final boolean buildDemands$lambda$15(VehicleEntity $vehicle, JsonObject $mount, JsonObject $store, int $copies, String $storeId, int it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      Intrinsics.checkNotNullParameter($store, "$store");
      return AircraftWreckBreakup.detachedAt($vehicle, AircraftPylonRacks.INSTANCE.launchPosition($mount, $store, $copies, it, $storeId));
   }

   private static final String targetCountermeasureCapacity$lambda$21(CompoundTag $selections, String it) {
      Intrinsics.checkNotNullParameter($selections, "$selections");
      Intrinsics.checkNotNullParameter(it, "it");
      String var2 = $selections.getString(it);
      int $i$a$-takeIf-AircraftRearmManager$targetCountermeasureCapacity$bonus$1$1 = 0;
      return !StringsKt.isBlank(var2) ? var2 : null;
   }

   private static final JsonObject targetCountermeasureCapacity$lambda$22(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(it));
   }

   private static final boolean targetCountermeasureCapacity$lambda$23(VehicleEntity $vehicle, Vec3 it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return AircraftWreckBreakup.detachedAt($vehicle, it);
   }

   private static final CharSequence describeAmmoKey$lambda$31(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var7;
      if (it.length() > 0) {
         char p0 = it.charAt(0);
         int $i$a$-replaceFirstCharWithChar-AircraftRearmManager$describeAmmoKey$1$1 = 0;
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

   private static final CharSequence describeAmmoKey$lambda$34(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var7;
      if (it.length() > 0) {
         char p0 = it.charAt(0);
         int $i$a$-replaceFirstCharWithChar-AircraftRearmManager$describeAmmoKey$3$1 = 0;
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

      private static final class ActiveRearm {
      @NotNull
      private final UUID pilotId;
      private final boolean partial;
      private int ticksRemaining;
      @NotNull
      private final String keyLabel;

      public ActiveRearm(@NotNull UUID pilotId, boolean partial, int ticksRemaining, @NotNull String keyLabel) {
         Intrinsics.checkNotNullParameter(pilotId, "pilotId");
         Intrinsics.checkNotNullParameter(keyLabel, "keyLabel");
         super();
         this.pilotId = pilotId;
         this.partial = partial;
         this.ticksRemaining = ticksRemaining;
         this.keyLabel = keyLabel;
      }

      @NotNull
      public final UUID getPilotId() {
         return this.pilotId;
      }

      public final boolean getPartial() {
         return this.partial;
      }

      public final int getTicksRemaining() {
         return this.ticksRemaining;
      }

      public final void setTicksRemaining(int var1) {
         this.ticksRemaining = <set-?>;
      }

      @NotNull
      public final String getKeyLabel() {
         return this.keyLabel;
      }
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }

      private static final class TrackState {
      private boolean wasOnGround = true;
      @Nullable
      private AircraftRearmManager.ActiveRearm active;
      @Nullable
      private UUID partialConfirmPilot;
      private long partialConfirmUntil = Long.MIN_VALUE;
      @NotNull
      private String noticeText = "";
      @NotNull
      private String noticeMissing = "";
      private long noticeUntil = Long.MIN_VALUE;
      @NotNull
      private String lastSentJson = "";
      @Nullable
      private UUID lastSentPilot;
      private long lastCheckTick = Long.MIN_VALUE;

      public TrackState() {
      }

      public final boolean getWasOnGround() {
         return this.wasOnGround;
      }

      public final void setWasOnGround(boolean var1) {
         this.wasOnGround = <set-?>;
      }

      @Nullable
      public final AircraftRearmManager.ActiveRearm getActive() {
         return this.active;
      }

      public final void setActive(@Nullable AircraftRearmManager.ActiveRearm var1) {
         this.active = <set-?>;
      }

      @Nullable
      public final UUID getPartialConfirmPilot() {
         return this.partialConfirmPilot;
      }

      public final void setPartialConfirmPilot(@Nullable UUID var1) {
         this.partialConfirmPilot = <set-?>;
      }

      public final long getPartialConfirmUntil() {
         return this.partialConfirmUntil;
      }

      public final void setPartialConfirmUntil(long var1) {
         this.partialConfirmUntil = <set-?>;
      }

      @NotNull
      public final String getNoticeText() {
         return this.noticeText;
      }

      public final void setNoticeText(@NotNull String var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.noticeText = <set-?>;
      }

      @NotNull
      public final String getNoticeMissing() {
         return this.noticeMissing;
      }

      public final void setNoticeMissing(@NotNull String var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.noticeMissing = <set-?>;
      }

      public final long getNoticeUntil() {
         return this.noticeUntil;
      }

      public final void setNoticeUntil(long var1) {
         this.noticeUntil = <set-?>;
      }

      @NotNull
      public final String getLastSentJson() {
         return this.lastSentJson;
      }

      public final void setLastSentJson(@NotNull String var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.lastSentJson = <set-?>;
      }

      @Nullable
      public final UUID getLastSentPilot() {
         return this.lastSentPilot;
      }

      public final void setLastSentPilot(@Nullable UUID var1) {
         this.lastSentPilot = <set-?>;
      }

      public final long getLastCheckTick() {
         return this.lastCheckTick;
      }

      public final void setLastCheckTick(long var1) {
         this.lastCheckTick = <set-?>;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$2;

      static {
         int[] var0 = new int[AircraftRearmPolicy.Outcome.values().length];

         try {
            var0[AircraftRearmPolicy.Outcome.UP_TO_DATE.ordinal()] = 1;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[AircraftRearmPolicy.Outcome.FULL.ordinal()] = 2;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[AircraftRearmPolicy.Outcome.NONE.ordinal()] = 3;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[AircraftRearmPolicy.Outcome.PARTIAL.ordinal()] = 4;
         } catch (NoSuchFieldError var10) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[AircraftRearmPolicy.LineKind.values().length];

         try {
            var0[AircraftRearmPolicy.LineKind.PYLON_STORE.ordinal()] = 1;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[AircraftRearmPolicy.LineKind.GUN_MAGAZINE.ordinal()] = 2;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[AircraftRearmPolicy.LineKind.FLARES.ordinal()] = 3;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[AircraftRearmPolicy.LineKind.CHAFF.ordinal()] = 4;
         } catch (NoSuchFieldError var6) {
         }

         $EnumSwitchMapping$1 = var0;
         var0 = new int[AmmoConsumer.AmmoConsumeType.values().length];

         try {
            var0[AmmoConsumer.AmmoConsumeType.INFINITE.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[AmmoConsumer.AmmoConsumeType.EMPTY.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AmmoConsumer.AmmoConsumeType.ITEM.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AmmoConsumer.AmmoConsumeType.PLAYER_AMMO.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$2 = var0;
      }
   }
}
