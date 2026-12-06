package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLauncher;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class GroundSamLauncher {
   @NotNull
   public static final GroundSamLauncher INSTANCE = new GroundSamLauncher();
   @NotNull
   public static final String CHANNEL_PREFIX = "ground_sam:";
   @NotNull
   private static final AircraftHitRules.MissileClass DEFAULT_HIT_CLASS = AircraftHitRules.MissileClass.SHORT;
   @NotNull
   private static volatile Map<ResourceLocation, GroundSamLauncher.Definition> definitions = MapsKt.emptyMap();
   private static volatile long revision;
   @NotNull
   private static final WeakHashMap<ServerPlayer, GroundSamLauncher.Engagement> active = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<ServerPlayer, Integer> lastStatus = new WeakHashMap<>();

   private GroundSamLauncher() {
   }

   @NotNull
   public final AircraftHitRules.MissileClass getDEFAULT_HIT_CLASS() {
      return DEFAULT_HIT_CLASS;
   }

   public final long getRevision() {
      return revision;
   }

   @Nullable
   public final GroundSamLauncher.Definition definition(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
      GroundSamLauncher.Definition var4;
      if (var10000 != null) {
         ResourceLocation it = var10000;
         int $i$a$_let_GroundSamLauncher$definition$1 = 0;
         var4 = definitions.get(it);
      } else {
         var4 = null;
      }

      return var4;
   }

   @JvmStatic
   @Nullable
   public static final Integer radarRange(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GroundSamLauncher.Definition var10000 = INSTANCE.definition(vehicle);
      return var10000 != null ? var10000.getRadarRange() : null;
   }

   private final JsonObject store(VehicleEntity vehicle, String weapon) {
      Object var6;
      if (weapon != null) {
         int $i$a$_let_GroundSamLauncher$store$1 = 0;
         GroundSamLauncher.Definition var10000 = INSTANCE.definition(vehicle);
         if (var10000 != null) {
            Map var5 = var10000.getWeapons();
            if (var5 != null) {
               return (JsonObject)var5.get(weapon);
            }
         }

         var6 = null;
      } else {
         var6 = null;
      }

      return (JsonObject)var6;
   }

   private final boolean refuses(JsonObject store) {
      JsonElement var10000 = store.get("WithoutLock");
      return Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "REFUSE");
   }

   @JvmStatic
   @Nullable
   public static final Boolean tryLaunch(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Entity store = parameters.ammoSupplier;
      VehicleEntity var10000 = store instanceof VehicleEntity ? (VehicleEntity)store : null;
      if ((store instanceof VehicleEntity ? (VehicleEntity)store : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         if (vehicle.level().isClientSide) {
            return null;
         } else if (parameters.data.vehicleWeaponIdentity == null) {
            return null;
         } else {
            String weapon = parameters.data.vehicleWeaponIdentity;
            JsonObject var9 = INSTANCE.store(vehicle, weapon);
            if (var9 == null) {
               return null;
            } else {
               JsonObject storex = var9;
               if (!AircraftMissileLauncher.INSTANCE.available()) {
                  return null;
               } else {
                  Entity status = parameters.shooter;
                  ServerPlayer var10 = status instanceof ServerPlayer ? (ServerPlayer)status : null;
                  if ((status instanceof ServerPlayer ? (ServerPlayer)status : null) == null) {
                     return null;
                  } else {
                     ServerPlayer player = var10;
                     String channel = "ground_sam:" + weapon;
                     int statusx = AircraftMissileLauncher.updateTowardSeeker$default(
                        AircraftMissileLauncher.INSTANCE, vehicle, player, channel, parameters.shootDirection, storex, false, 32, null
                     );
                     if (statusx == 2
                        && AircraftMissileLauncher.INSTANCE.launchAt(vehicle, player, channel, parameters.shootPosition, parameters.shootDirection, storex)) {
                        return true;
                     } else if (!INSTANCE.refuses(storex)) {
                        return null;
                     } else {
                        player.displayClientMessage((Component)Component.literal(INSTANCE.label(storex) + ": no lock").withStyle(ChatFormatting.RED), true);
                        return false;
                     }
                  }
               }
            }
         }
      }
   }

   private final String label(JsonObject store) {
      JsonElement var10000 = store.get("Name");
      if (var10000 != null) {
         String var2 = var10000.getAsString();
         if (var2 != null) {
            return var2;
         }
      }

      return "SAM";
   }

   private final void release(ServerPlayer player) {
      GroundSamLauncher.Engagement var10000 = active.remove(player);
      if (var10000 != null) {
         GroundSamLauncher.Engagement it = var10000;
         int $i$a$_let_GroundSamLauncher$release$1 = 0;
         AircraftMissileLauncher.INSTANCE.clear(it.getVehicle(), it.getChannel());
      }

      lastStatus.remove(player);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull PlayerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull PlayerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Player weapon = event.player;
         ServerPlayer var10000 = weapon instanceof ServerPlayer ? (ServerPlayer)weapon : null;
         if ((weapon instanceof ServerPlayer ? (ServerPlayer)weapon : null) != null) {
            ServerPlayer player = var10000;
            Entity var10 = player.getVehicle();
            VehicleEntity vehicle = var10 instanceof VehicleEntity ? (VehicleEntity)var10 : null;
            if (vehicle != null && !vehicle.isWreck() && !definitions.isEmpty()) {
               String weaponx = vehicle.getGunName(vehicle.getSeatIndex((Entity)player));
               JsonObject store = this.store(vehicle, weaponx);
               if (store != null && weaponx != null) {
                  String channel = "ground_sam:" + weaponx;
                  GroundSamLauncher.Engagement engagement = new GroundSamLauncher.Engagement(vehicle, channel);
                  GroundSamLauncher.Engagement previous = active.put(player, engagement);
                  if (previous != null && !Intrinsics.areEqual(previous, engagement)) {
                     AircraftMissileLauncher.INSTANCE.clear(previous.getVehicle(), previous.getChannel());
                  }

                  int status = AircraftMissileLauncher.updateTowardSeeker$default(
                     AircraftMissileLauncher.INSTANCE, vehicle, player, channel, vehicle.getShootVec(weaponx, 1.0F), store, false, 32, null
                  );
                  if (status >= 0) {
                     this.hud(player, vehicle, store, channel, status);
                  }
               } else {
                  if (active.containsKey(player)) {
                     this.release(player);
                  }
               }
            } else {
               if (active.containsKey(player)) {
                  this.release(player);
               }
            }
         }
      }
   }

   private final void hud(ServerPlayer player, VehicleEntity vehicle, JsonObject store, String channel, int status) {
      long now = player.serverLevel().getGameTime();
      Integer var10000 = lastStatus.put(player, status);
      boolean changed = var10000 == null || var10000 != status;
      boolean manual = !this.refuses(store);
      MutableComponent text = switch (status) {
         case 1 -> {
            double progress = RangesKt.coerceIn(AircraftMissileLauncher.INSTANCE.state(vehicle, channel).getDouble("Progress"), 0.0, 1.0);
            yield Component.literal(this.label(store) + ": ACQUIRING " + MathKt.roundToInt(progress * 100) + "%").withStyle(ChatFormatting.YELLOW);
         }
         case 2 -> {
            CompoundTag state = AircraftMissileLauncher.INSTANCE.state(vehicle, channel);
            double distance = vehicle.position().distanceTo(new Vec3(state.getDouble("TargetX"), state.getDouble("TargetY"), state.getDouble("TargetZ")));
            yield Component.literal(this.label(store) + ": LOCK " + MathKt.roundToInt(distance) + " m — FIRE").withStyle(ChatFormatting.GREEN);
         }
         default -> Component.literal(this.label(store) + ": SEARCH" + (manual ? " · manual guidance" : "")).withStyle(ChatFormatting.GRAY);
      };
      if (changed || now % 10L == 0L) {
         player.displayClientMessage((Component)text, true);
      }
      String tone = switch (status) {
         case 1 -> now % 6L == 0L ? "LockingSound" : null;
         case 2 -> !changed && now % 12L != 0L ? null : "LockedSound";
         default -> null;
      };
      if (tone != null) {
         String var24 = null;
         label54: {
            int $i$a$_let_GroundSamLauncher$hud$1 = 0;
            JsonElement var23 = store.get(tone);
            if (var23 != null) {
               var24 = var23.getAsString();
               if (var24 != null) {
                  break label54;
               }
            }

            var24 = Intrinsics.areEqual(tone, "LockingSound") ? "superbwarfare:javelin_locking" : "superbwarfare:javelin_locked";
         }

         String id = var24;
         ResourceLocation var25 = ResourceLocation.tryParse(id);
         if (var25 != null) {
            ResourceLocation it = var25;
            int $i$a$_let_GroundSamLauncher$hud$1$1 = 0;
            player.playNotifySound(SoundEvent.createVariableRangeEvent(it), SoundSource.PLAYERS, 1.0F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_loggedOut_2(@NotNull PlayerLoggedOutEvent event) {
      INSTANCE.loggedOut(event);
   }

   public final void loggedOut(@NotNull PlayerLoggedOutEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player var2 = event.getEntity();
      ServerPlayer var10000 = var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null;
      if ((var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null) != null) {
         ServerPlayer p0 = var10000;
         int $i$a$_let_GroundSamLauncher$loggedOut$1 = 0;
         this.release(p0);
      }
   }

   @SubscribeEvent
   public static void __sub_stopped_3(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      active.clear();
      lastStatus.clear();
   }

   @NotNull
   public final GroundSamLauncher.Definition parse$superbwarfare(@NotNull JsonObject obj) {
      Intrinsics.checkNotNullParameter(obj, "obj");
      JsonElement var10000 = obj.get("Schema");
      if (var10000 != null ? var10000.getAsInt() != 1 : true) {
         int $i$a$_require_GroundSamLauncher$parse$1 = 0;
         String var14 = "Schema must be 1";
         throw new IllegalArgumentException(var14.toString());
      } else {
         Integer var29 = null;
         label107: {
            JsonObject var27 = obj.getAsJsonObject("Radar");
            if (var27 != null) {
               var10000 = var27.get("Range");
               if (var10000 != null) {
                  var29 = var10000.getAsInt();
                  break label107;
               }
            }

            var29 = null;
         }

         Integer radar = var29;
         if (radar != null && !new IntRange(16, 4096).contains(radar)) {
            int $i$a$_require_GroundSamLauncher$parse$2 = 0;
            String var16 = "Radar.Range must be 16..4096";
            throw new IllegalArgumentException(var16.toString());
         } else {
            LinkedHashMap weapons = new LinkedHashMap();
            JsonObject var30 = obj.getAsJsonObject("Weapons");
            Set var31 = var30 != null ? var30.entrySet() : null;
            if (var31 == null) {
               var31 = SetsKt.emptySet();
            }

            for (Entry var5 : (java.lang.Iterable<Entry>)(var31)) {
               Intrinsics.checkNotNull(var5);
               String name = (String)var5.getKey();
               JsonElement value = (JsonElement)var5.getValue();
               JsonObject store = value.getAsJsonObject().deepCopy();
               AircraftMissileLauncher var32 = AircraftMissileLauncher.INSTANCE;
               Intrinsics.checkNotNull(store);
               if (var32.guidance(store) == null) {
                  int $i$a$_requireNotNull_GroundSamLauncher$parse$3 = 0;
                  String var26 = name + " has no Guidance";
                  throw new IllegalArgumentException(var26.toString());
               }

               String[] var9 = new String[]{null, "NATIVE", "REFUSE"};
               Set var33 = SetsKt.setOf(var9);
               JsonElement var10001 = store.get("WithoutLock");
               if (!var33.contains(var10001 != null ? var10001.getAsString() : null)) {
                  int $i$a$_require_GroundSamLauncher$parse$4 = 0;
                  String var24 = name + " WithoutLock must be NATIVE or REFUSE";
                  throw new IllegalArgumentException(var24.toString());
               }

               if (!store.has("AirHitClass")) {
                  store.addProperty("AirHitClass", DEFAULT_HIT_CLASS.name());
               }

               GroundSamLauncher var19 = this;

               Object $this$parse_u24lambda_u249;
               try {
                  $this$parse_u24lambda_u249 = var19;
                  int $i$a$_runCatching_GroundSamLauncher$parse$5 = 0;
                  String var34 = store.get("AirHitClass").getAsString();
                  Intrinsics.checkNotNullExpressionValue(var34, "getAsString(...)");
                  $this$parse_u24lambda_u249 = (AircraftHitRules.MissileClass.valueOf(var34));
               } catch (Throwable var12) {
                  $this$parse_u24lambda_u249 = (ResultKt.createFailure(var12));
               }

               if (((($this$parse_u24lambda_u249) instanceof kotlin.Result.Failure) ? null : $this$parse_u24lambda_u249) == null) {
                  int $i$a$_requireNotNull_GroundSamLauncher$parse$6 = 0;
                  $this$parse_u24lambda_u249 = name
                     + " AirHitClass must be one of "
                     + ArraysKt.joinToString(AircraftHitRules.MissileClass.values(), ", ", "", "", -1, "...", null);
                  throw new IllegalArgumentException($this$parse_u24lambda_u249.toString());
               }

               weapons.put(name, store);
            }

            if (weapons.isEmpty() && radar == null) {
               int $i$a$_require_GroundSamLauncher$parse$7 = 0;
               String var18 = "No weapons";
               throw new IllegalArgumentException(var18.toString());
            } else {
               return new GroundSamLauncher.Definition(radar, weapons);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_reload_4(@NotNull AddReloadListenerEvent event) {
      INSTANCE.reload(event);
   }

   public final void reload(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)(new GroundSamLauncher.Listener()));
   }

      public static final class Definition {
      @Nullable
      private final Integer radarRange;
      @NotNull
      private final Map<String, JsonObject> weapons;

      public Definition(@Nullable Integer radarRange, @NotNull Map<String, JsonObject> weapons) {
         super();
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         this.radarRange = radarRange;
         this.weapons = weapons;
      }

      @Nullable
      public final Integer getRadarRange() {
         return this.radarRange;
      }

      @NotNull
      public final Map<String, JsonObject> getWeapons() {
         return this.weapons;
      }

      @Nullable
      public final Integer component1() {
         return this.radarRange;
      }

      @NotNull
      public final Map<String, JsonObject> component2() {
         return this.weapons;
      }

      @NotNull
      public final GroundSamLauncher.Definition copy(@Nullable Integer radarRange, @NotNull Map<String, JsonObject> weapons) {
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         return new GroundSamLauncher.Definition(radarRange, weapons);
      }

      // $VF: synthetic method
      public static GroundSamLauncher.Definition copy$default(GroundSamLauncher.Definition var0, Integer var1, Map var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.radarRange;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.weapons;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Definition(radarRange=" + this.radarRange + ", weapons=" + this.weapons + ")";
      }

      @Override
      public int hashCode() {
         int result = this.radarRange == null ? 0 : this.radarRange.hashCode();
         return result * 31 + this.weapons.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GroundSamLauncher.Definition var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.radarRange, var2.radarRange) ? false : Intrinsics.areEqual(this.weapons, var2.weapons);
         }
      }
   }

      private static final class Engagement {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final String channel;

      public Engagement(@NotNull VehicleEntity vehicle, @NotNull String channel) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(channel, "channel");
         this.vehicle = vehicle;
         this.channel = channel;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final String getChannel() {
         return this.channel;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      @NotNull
      public final String component2() {
         return this.channel;
      }

      @NotNull
      public final GroundSamLauncher.Engagement copy(@NotNull VehicleEntity vehicle, @NotNull String channel) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(channel, "channel");
         return new GroundSamLauncher.Engagement(vehicle, channel);
      }

      // $VF: synthetic method
      public static GroundSamLauncher.Engagement copy$default(GroundSamLauncher.Engagement var0, VehicleEntity var1, String var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.channel;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Engagement(vehicle=" + this.vehicle + ", channel=" + this.channel + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         return result * 31 + this.channel.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GroundSamLauncher.Engagement var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.vehicle, var2.vehicle) ? false : Intrinsics.areEqual(this.channel, var2.channel);
         }
      }
   }

      private static final class Listener extends SimpleJsonResourceReloadListener {
      public Listener() {
         super(new Gson(), "sbw/ground_sams");
      }

      protected void apply(@NotNull Map<ResourceLocation, JsonElement> input, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(resources, "resources");
         Intrinsics.checkNotNullParameter(profiler, "profiler");
         LinkedHashMap loaded = new LinkedHashMap();

         for (Entry var6 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)input.entrySet()) {
            ResourceLocation id = (ResourceLocation)var6.getKey();
            JsonElement value = (JsonElement)var6.getValue();

            try {
               Map e = loaded;
               GroundSamLauncher var10000 = GroundSamLauncher.INSTANCE;
               JsonObject var10001 = value.getAsJsonObject();
               Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
               GroundSamLauncher.Definition var10 = var10000.parse$superbwarfare(var10001);
               e.put(id, var10);
            } catch (Exception var11) {
               Mod.LOGGER.error("Invalid ground SAM {}: {}", id, var11.getMessage());
            }
         }

         GroundSamLauncher.definitions = loaded;
         long var12 = GroundSamLauncher.INSTANCE.getRevision();
         GroundSamLauncher.revision = var12 + 1L;
      }

   }
}
