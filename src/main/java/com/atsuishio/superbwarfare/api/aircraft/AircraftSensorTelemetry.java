package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftSensorTelemetry {
   @NotNull
   public static final AircraftSensorTelemetry INSTANCE = new AircraftSensorTelemetry();
   @NotNull
   private static final Set<String> AUTONOMOUS;
   @NotNull
   private static final HashMap<UUID, AircraftSensorTelemetry.Track> tracks = new HashMap<>();
   @NotNull
   private static final ThreadLocal<List<Entity>> capture = new ThreadLocal<>();
   private static long sequence;

   private AircraftSensorTelemetry() {
   }

   @NotNull
   public final Set<String> getAUTONOMOUS$superbwarfare() {
      return AUTONOMOUS;
   }

   public final boolean launch(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull String channel, @NotNull JsonObject store, @NotNull Function0<Boolean> release
   ) {
      UUID var36 = null;
      String var34;
      label175: {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(channel, "channel");
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(release, "release");
         JsonObject var10000 = store.getAsJsonObject("Guidance");
         if (var10000 != null) {
            JsonElement var33 = var10000.get("Mode");
            if (var33 != null) {
               var34 = var33.getAsString();
               break label175;
            }
         }

         var34 = null;
      }

      label169: {
         String mode = var34;
         CompoundTag lock = CollectionsKt.contains(AUTONOMOUS, mode) ? AircraftMissileLauncher.INSTANCE.state(vehicle, channel) : null;
         if (lock != null) {
            int $i$a$_takeIf_AircraftSensorTelemetry$launch$target$1 = 0;
            CompoundTag var35 = lock.hasUUID("TargetUUID") ? lock : null;
            if (var35 != null) {
               var36 = var35.getUUID("TargetUUID");
               break label169;
            }
         }

         var36 = null;
      }

      UUID target = var36;
      boolean gps = AircraftBombTargeting.isGpsStore(store);
      List waypoints = gps ? AircraftBombTargeting.storedWaypoints$superbwarfare(vehicle) : CollectionsKt.emptyList();
      Vec3 point = gps ? AircraftBombTargeting.gpsTarget(vehicle) : null;
      if (target == null && point == null) {
         return (Boolean)release.invoke();
      } else {
         List previous = capture.get();
         ArrayList spawned = new ArrayList(2);
         capture.set(spawned);

         boolean missile;
         try {
            missile = (Boolean)release.invoke();
         } finally {
            capture.set(previous);
         }

         if (missile) {
            if (gps) {
               Vec3 var37 = AircraftBombTargeting.usedWaypoint(waypoints, AircraftBombTargeting.storedWaypoints$superbwarfare(vehicle));
               if (var37 == null) {
                  var37 = point;
               }

               point = var37;
            }

            Iterable $this$firstOrNull$iv = spawned;
            int $i$f$firstOrNull = 0;
            Iterator var19 = $this$firstOrNull$iv.iterator();

            Entity _foundM = null;
            while (true) {
               if (!var19.hasNext()) {
                  _foundM = null;
                  break;
               }

               Object element$iv = var19.next();
               Entity it = (Entity)element$iv;
               int $i$a$_firstOrNull_AircraftSensorTelemetry$launch$missile$1 = 0;
               if (it instanceof Projectile && ((Projectile)it).isAlive()) {
                  _foundM = it;
                  break;
               }
            }

            Entity var39 = _foundM;
            if (var39 == null) {
               $this$firstOrNull$iv = spawned;
               $i$f$firstOrNull = 0;
               var19 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (var19.hasNext()) {
                     Object element$iv = var19.next();
                     Entity it = (Entity)element$iv;
                     int $i$a$_firstOrNull_AircraftSensorTelemetry$launch$missile$2 = 0;
                     if (!it.isAlive()) {
                        continue;
                     }

                     _foundM = it;
                     break;
                  }

                  _foundM = null;
                  break;
               }

               var39 = _foundM;
            }

            Entity missilex = var39;
            if (missilex != null) {
               sequence++;
               AircraftSensorTelemetry.Track track = new AircraftSensorTelemetry.Track(player, vehicle, missilex, target, point, sequence);
               tracks.put(player.getUUID(), track);
               this.send(track, true);
            }
         }

         return missile;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_joined_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      List var10000 = capture.get();
      if (var10000 != null) {
         List list = var10000;
         Entity entity = event.getEntity();
         if (!event.getLevel().isClientSide
            && !event.isCanceled()
            && !event.loadedFromDisk()
            && !(entity instanceof Player)
            && !(entity instanceof VehicleEntity)
            && !(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrb)) {
            Intrinsics.checkNotNull(entity);
            list.add(entity);
         }
      }
   }

   private final void send(AircraftSensorTelemetry.Track track, boolean active) {
      ServerLevel level;
      Vec3 var25;
      label47: {
         level = track.getOperator().serverLevel();
         UUID var10000 = track.getTarget();
         if (var10000 != null) {
            UUID p0 = var10000;
            int $i$a$_let_AircraftSensorTelemetry$send$target$1 = 0;
            Entity var22 = level.getEntity(p0);
            if (var22 != null) {
               Entity var19 = var22;
               int $i$a$_takeIf_AircraftSensorTelemetry$send$target$2 = 0;
               Entity var23 = var19.isAlive() && !var19.isRemoved() ? var19 : null;
               if (var23 != null) {
                  AABB var24 = var23.getBoundingBox();
                  if (var24 != null) {
                     var25 = var24.getCenter();
                     if (var25 != null) {
                        break label47;
                     }
                  }
               }
            }
         }

         var25 = track.getTarget() == null ? track.getPoint() : null;
      }

      Vec3 target = var25;
      Entity missile = track.getMissile();
      Vec3 origin = missile.position();
      boolean visible = active && target != null;
      ServerPlayer var26 = track.getOperator();
      JsonObject var20 = new JsonObject();
      ServerPlayer var18 = var26;
      int $i$a$_apply_AircraftSensorTelemetry$send$1 = 0;
      var20.addProperty("Vehicle", track.getAircraft().getUUID().toString());
      var20.addProperty("EntityId", track.getAircraft().getId());
      var20.addProperty("Dimension", level.dimension().location().toString());
      JsonObject var11 = new JsonObject();
      String var13 = "SensorFeed";
      int $i$a$_apply_AircraftSensorTelemetry$send$1$1 = 0;
      var11.addProperty("Sequence", track.getSequence());
      var11.addProperty("Tick", level.getGameTime());
      var11.addProperty("Active", visible);
      var11.addProperty("Munition", missile.getId());
      var11.addProperty("MunitionUUID", missile.getUUID().toString());
      if (visible) {
         AircraftSensorTelemetry var10002 = INSTANCE;
         Intrinsics.checkNotNull(origin);
         var11.add("Origin", (JsonElement)var10002.vector(origin));
         var10002 = INSTANCE;
         Intrinsics.checkNotNull(target);
         var11.add("Target", (JsonElement)var10002.vector(target));
         Vec3 velocity = missile.getDeltaMovement();
         var10002 = INSTANCE;
         Intrinsics.checkNotNull(velocity);
         var11.add("Velocity", (JsonElement)var10002.vector(velocity));
      }

      Unit var17 = Unit.INSTANCE;
      var20.add(var13, (JsonElement)var11);
      AircraftArmamentNetwork.send(var18, var20);
   }

   private final JsonArray vector(Vec3 v) {
      JsonArray var2 = new JsonArray();
      int $i$a$_apply_AircraftSensorTelemetry$vector$1 = 0;
      var2.add(v.x);
      var2.add(v.y);
      var2.add(v.z);
      return var2;
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Iterator iterator = tracks.values().iterator();

         while (iterator.hasNext()) {
            Object var10000 = iterator.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            AircraftSensorTelemetry.Track track = (AircraftSensorTelemetry.Track)var10000;
            ServerPlayer player = track.getOperator();
            long now = player.serverLevel().getGameTime();
            boolean active = !player.hasDisconnected()
               && player.isAlive()
               && player.getVehicle() == track.getAircraft()
               && !track.getAircraft().isRemoved()
               && !track.getAircraft().isWreck()
               && track.getMissile().isAlive()
               && !track.getMissile().isRemoved()
               && track.getMissile().level() == player.level();
            if (!active) {
               if (!player.hasDisconnected()) {
                  this.send(track, false);
               }

               iterator.remove();
            } else if (now % 2L == 0L) {
               this.send(track, true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopped_3(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      tracks.clear();
      sequence = 0L;
      capture.remove();
   }

   static {
      String[] var0 = new String[]{"INFRARED", "GROUND_INFRARED", "ACTIVE_RADAR", "ACTIVE_SURFACE_RADAR", "ANTI_RADIATION"};
      AUTONOMOUS = SetsKt.setOf(var0);
   }

      private static final class Track {
      @NotNull
      private final ServerPlayer operator;
      @NotNull
      private final VehicleEntity aircraft;
      @NotNull
      private final Entity missile;
      @Nullable
      private final UUID target;
      @Nullable
      private final Vec3 point;
      private final long sequence;

      public Track(
         @NotNull ServerPlayer operator, @NotNull VehicleEntity aircraft, @NotNull Entity missile, @Nullable UUID target, @Nullable Vec3 point, long sequence
      ) {
         super();
         Intrinsics.checkNotNullParameter(operator, "operator");
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         Intrinsics.checkNotNullParameter(missile, "missile");
         this.operator = operator;
         this.aircraft = aircraft;
         this.missile = missile;
         this.target = target;
         this.point = point;
         this.sequence = sequence;
      }

      @NotNull
      public final ServerPlayer getOperator() {
         return this.operator;
      }

      @NotNull
      public final VehicleEntity getAircraft() {
         return this.aircraft;
      }

      @NotNull
      public final Entity getMissile() {
         return this.missile;
      }

      @Nullable
      public final UUID getTarget() {
         return this.target;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final long getSequence() {
         return this.sequence;
      }

      @NotNull
      public final ServerPlayer component1() {
         return this.operator;
      }

      @NotNull
      public final VehicleEntity component2() {
         return this.aircraft;
      }

      @NotNull
      public final Entity component3() {
         return this.missile;
      }

      @Nullable
      public final UUID component4() {
         return this.target;
      }

      @Nullable
      public final Vec3 component5() {
         return this.point;
      }

      public final long component6() {
         return this.sequence;
      }

      @NotNull
      public final AircraftSensorTelemetry.Track copy(
         @NotNull ServerPlayer operator, @NotNull VehicleEntity aircraft, @NotNull Entity missile, @Nullable UUID target, @Nullable Vec3 point, long sequence
      ) {
         Intrinsics.checkNotNullParameter(operator, "operator");
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         Intrinsics.checkNotNullParameter(missile, "missile");
         return new AircraftSensorTelemetry.Track(operator, aircraft, missile, target, point, sequence);
      }

      // $VF: synthetic method
      public static AircraftSensorTelemetry.Track copy$default(
         AircraftSensorTelemetry.Track var0, ServerPlayer var1, VehicleEntity var2, Entity var3, UUID var4, Vec3 var5, long var6, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.operator;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.aircraft;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.missile;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.target;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.point;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.sequence;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Track(operator="
            + this.operator
            + ", aircraft="
            + this.aircraft
            + ", missile="
            + this.missile
            + ", target="
            + this.target
            + ", point="
            + this.point
            + ", sequence="
            + this.sequence
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.operator.hashCode();
         result = result * 31 + this.aircraft.hashCode();
         result = result * 31 + this.missile.hashCode();
         result = result * 31 + (this.target == null ? 0 : this.target.hashCode());
         result = result * 31 + (this.point == null ? 0 : this.point.hashCode());
         return result * 31 + Long.hashCode(this.sequence);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSensorTelemetry.Track var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.operator, var2.operator)) {
            return false;
         } else if (!Intrinsics.areEqual(this.aircraft, var2.aircraft)) {
            return false;
         } else if (!Intrinsics.areEqual(this.missile, var2.missile)) {
            return false;
         } else if (!Intrinsics.areEqual(this.target, var2.target)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : this.sequence == var2.sequence;
         }
      }
   }
}
