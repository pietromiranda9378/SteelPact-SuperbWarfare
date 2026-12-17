package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RwrDisplayState {
   @NotNull
   public static final RwrDisplayState.Companion Companion = new RwrDisplayState.Companion(null);
   @NotNull
   private final List<RwrDisplayState.Threat> threats;
   private final boolean locked;
   private final boolean launch;
   private final boolean live;
   @Nullable
   private final Integer flares;
   @Nullable
   private final Integer chaff;
   @NotNull
   private final String cmProgram;
   private final boolean ecmActive;
   @JvmField
   @NotNull
   public static final RwrDisplayState STILL = new RwrDisplayState(CollectionsKt.emptyList(), false, false, false, null, null, null, false, 240, null);
   private static final double AIR_RANGE = 3000.0;
   private static final double GROUND_RANGE = 1500.0;
   private static final double MISSILE_RANGE = 2000.0;
   private static final double NOSE_CONE_COS = 0.5;
   private static final double MISSILE_CONE_COS = 0.9;
   private static final int MAX_THREATS = 12;
   private static final double MIN_GROUND_BELOW = 8.0;
   @Nullable
   private static RwrDisplayState.Companion.ServerFeed serverFeed;
   @Nullable
   private static ClientLevel serverFeedLevel;
   private static final long SERVER_FEED_STALE_TICKS = 40L;

   @JvmOverloads
   public RwrDisplayState(
      @NotNull List<RwrDisplayState.Threat> threats,
      boolean locked,
      boolean launch,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff,
      @NotNull String cmProgram,
      boolean ecmActive
   ) {
      super();
      Intrinsics.checkNotNullParameter(threats, "threats");
      Intrinsics.checkNotNullParameter(cmProgram, "cmProgram");
      this.threats = threats;
      this.locked = locked;
      this.launch = launch;
      this.live = live;
      this.flares = flares;
      this.chaff = chaff;
      this.cmProgram = cmProgram;
      this.ecmActive = ecmActive;
   }

   // $VF: synthetic method
   public RwrDisplayState(
      List var1, boolean var2, boolean var3, boolean var4, Integer var5, Integer var6, String var7, boolean var8, int var9, DefaultConstructorMarker var10
   ) {
      this(var1, var2, var3, var4, ((var9 & 16) != 0 ? (null) : var5), ((var9 & 32) != 0 ? (null) : var6), ((var9 & 64) != 0 ? ("") : var7), ((var9 & 128) != 0 ? (false) : var8));
   }

   @NotNull
   public final List<RwrDisplayState.Threat> getThreats() {
      return this.threats;
   }

   public final boolean getLocked() {
      return this.locked;
   }

   public final boolean getLaunch() {
      return this.launch;
   }

   public final boolean getLive() {
      return this.live;
   }

   @Nullable
   public final Integer getFlares() {
      return this.flares;
   }

   @Nullable
   public final Integer getChaff() {
      return this.chaff;
   }

   @NotNull
   public final String getCmProgram() {
      return this.cmProgram;
   }

   public final boolean getEcmActive() {
      return this.ecmActive;
   }

   @NotNull
   public final List<RwrDisplayState.Threat> component1() {
      return this.threats;
   }

   public final boolean component2() {
      return this.locked;
   }

   public final boolean component3() {
      return this.launch;
   }

   public final boolean component4() {
      return this.live;
   }

   @Nullable
   public final Integer component5() {
      return this.flares;
   }

   @Nullable
   public final Integer component6() {
      return this.chaff;
   }

   @NotNull
   public final String component7() {
      return this.cmProgram;
   }

   public final boolean component8() {
      return this.ecmActive;
   }

   @NotNull
   public final RwrDisplayState copy(
      @NotNull List<RwrDisplayState.Threat> threats,
      boolean locked,
      boolean launch,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff,
      @NotNull String cmProgram,
      boolean ecmActive
   ) {
      Intrinsics.checkNotNullParameter(threats, "threats");
      Intrinsics.checkNotNullParameter(cmProgram, "cmProgram");
      return new RwrDisplayState(threats, locked, launch, live, flares, chaff, cmProgram, ecmActive);
   }

   // $VF: synthetic method
   public static RwrDisplayState copy$default(
      RwrDisplayState var0, List var1, boolean var2, boolean var3, boolean var4, Integer var5, Integer var6, String var7, boolean var8, int var9, Object var10
   ) {
      if ((var9 & 1) != 0) {
         var1 = var0.threats;
      }

      if ((var9 & 2) != 0) {
         var2 = var0.locked;
      }

      if ((var9 & 4) != 0) {
         var3 = var0.launch;
      }

      if ((var9 & 8) != 0) {
         var4 = var0.live;
      }

      if ((var9 & 16) != 0) {
         var5 = var0.flares;
      }

      if ((var9 & 32) != 0) {
         var6 = var0.chaff;
      }

      if ((var9 & 64) != 0) {
         var7 = var0.cmProgram;
      }

      if ((var9 & 128) != 0) {
         var8 = var0.ecmActive;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "RwrDisplayState(threats="
         + this.threats
         + ", locked="
         + this.locked
         + ", launch="
         + this.launch
         + ", live="
         + this.live
         + ", flares="
         + this.flares
         + ", chaff="
         + this.chaff
         + ", cmProgram="
         + this.cmProgram
         + ", ecmActive="
         + this.ecmActive
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.threats.hashCode();
      result = result * 31 + Boolean.hashCode(this.locked);
      result = result * 31 + Boolean.hashCode(this.launch);
      result = result * 31 + Boolean.hashCode(this.live);
      result = result * 31 + (this.flares == null ? 0 : this.flares.hashCode());
      result = result * 31 + (this.chaff == null ? 0 : this.chaff.hashCode());
      result = result * 31 + this.cmProgram.hashCode();
      return result * 31 + Boolean.hashCode(this.ecmActive);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RwrDisplayState var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.threats, var2.threats)) {
         return false;
      } else if (this.locked != var2.locked) {
         return false;
      } else if (this.launch != var2.launch) {
         return false;
      } else if (this.live != var2.live) {
         return false;
      } else if (!Intrinsics.areEqual(this.flares, var2.flares)) {
         return false;
      } else if (!Intrinsics.areEqual(this.chaff, var2.chaff)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.cmProgram, var2.cmProgram) ? false : this.ecmActive == var2.ecmActive;
      }
   }

   @JvmOverloads
   public RwrDisplayState(
      @NotNull List<RwrDisplayState.Threat> threats,
      boolean locked,
      boolean launch,
      boolean live,
      @Nullable Integer flares,
      @Nullable Integer chaff,
      @NotNull String cmProgram
   ) {
      this(threats, locked, launch, live, flares, chaff, cmProgram, false, 128, null);
      Intrinsics.checkNotNullParameter(threats, "threats");
      Intrinsics.checkNotNullParameter(cmProgram, "cmProgram");
   }

   @JvmOverloads
   public RwrDisplayState(
      @NotNull List<RwrDisplayState.Threat> threats, boolean locked, boolean launch, boolean live, @Nullable Integer flares, @Nullable Integer chaff
   ) {
      this(threats, locked, launch, live, flares, chaff, null, false, 192, null);
      Intrinsics.checkNotNullParameter(threats, "threats");
   }

   @JvmOverloads
   public RwrDisplayState(@NotNull List<RwrDisplayState.Threat> threats, boolean locked, boolean launch, boolean live, @Nullable Integer flares) {
      this(threats, locked, launch, live, flares, null, null, false, 224, null);
      Intrinsics.checkNotNullParameter(threats, "threats");
   }

   @JvmOverloads
   public RwrDisplayState(@NotNull List<RwrDisplayState.Threat> threats, boolean locked, boolean launch, boolean live) {
      this(threats, locked, launch, live, null, null, null, false, 240, null);
      Intrinsics.checkNotNullParameter(threats, "threats");
   }

   @JvmStatic
   public static final void receiveServerThreats(@NotNull VehicleEntity vehicle, @NotNull JsonObject json) {
      Companion.receiveServerThreats(vehicle, json);
   }

   @JvmStatic
   @NotNull
   public static final RwrDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
      return Companion.sample(vehicle, partialTick);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void receiveServerThreats(@NotNull VehicleEntity vehicle, @NotNull JsonObject json) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(json, "json");
         Level list = vehicle.level();
         ClientLevel var10000 = list instanceof ClientLevel ? (ClientLevel)list : null;
         if ((list instanceof ClientLevel ? (ClientLevel)list : null) != null) {
            ClientLevel level = var10000;
            JsonArray var28 = json.getAsJsonArray("RwrThreats");
            if (var28 != null) {
               JsonArray array = var28;
               ArrayList listx = new ArrayList(array.size());
               Iterator var29 = array.iterator();
               Intrinsics.checkNotNullExpressionValue(var29, "iterator(...)");
               Iterator var6 = var29;

               while (var6.hasNext()) {
                  JsonElement elem = (JsonElement)var6.next();
                  if (elem.isJsonObject()) {
                     JsonObject obj = elem.getAsJsonObject();
                     JsonElement var30 = obj.get("X");
                     if (var30 != null) {
                        double x = var30.getAsDouble();
                        JsonElement var31 = obj.get("Y");
                        if (var31 != null) {
                           double y = var31.getAsDouble();
                           JsonElement var32 = obj.get("Z");
                           if (var32 != null) {
                              double z = var32.getAsDouble();
                              if (!Double.isInfinite(x)
                                 && !Double.isNaN(x)
                                 && !Double.isInfinite(y)
                                 && !Double.isNaN(y)
                                 && !Double.isInfinite(z)
                                 && !Double.isNaN(z)) {
                                    String var34 = null;
                                    String var36 = null;
                                    double var41 = 0.0;
                                 label111: {
                                    JsonElement var33 = obj.get("Kind");
                                    if (var33 != null) {
                                       var34 = var33.getAsString();
                                       if (var34 != null) {
                                          break label111;
                                       }
                                    }

                                    var34 = "";
                                 }

                                 String kind;
                                 label106: {
                                    kind = var34;
                                    JsonElement var35 = obj.get("Mode");
                                    if (var35 != null) {
                                       var36 = var35.getAsString();
                                       if (var36 != null) {
                                          break label106;
                                       }
                                    }

                                    var36 = "";
                                 }

                                 String mode;
                                 boolean pitbull;
                                 int entityId;
                                 label100: {
                                    mode = var36;
                                    JsonElement var37 = obj.get("ActivePitbull");
                                    pitbull = var37 != null ? var37.getAsBoolean() : false;
                                    JsonElement var38 = obj.get("EntityId");
                                    entityId = var38 != null ? var38.getAsInt() : 0;
                                    JsonElement var39 = obj.get("Range");
                                    if (var39 != null) {
                                       Double var21 = var39.getAsDouble();
                                       double it = var21.doubleValue();
                                       int $i$a$_takeIf_RwrDisplayState$Companion$receiveServerThreats$range$1 = 0;
                                       Double var40 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var21 : null;
                                       if (var40 != null) {
                                          var41 = var40;
                                          break label100;
                                       }
                                    }

                                    var41 = 0.0;
                                 }

                                 double range = var41;
                                 listx.add(new RwrDisplayState.Companion.ServerThreat(kind, mode, pitbull, new Vec3(x, y, z), entityId, range));
                              }
                           }
                        }
                     }
                  }
               }

               RwrDisplayState.serverFeedLevel = level;
               RwrDisplayState.serverFeed = new RwrDisplayState.Companion.ServerFeed(vehicle.getId(), level.getGameTime(), listx);
            }
         }
      }

      public final boolean isGroundThreatBelow$superbwarfare(double offsetY) {
         return -offsetY >= 8.0;
      }

      @JvmStatic
      @NotNull
      public final RwrDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Level levelRef = vehicle.level();
         ClientLevel var10000 = levelRef instanceof ClientLevel ? (ClientLevel)levelRef : null;
         if (var10000 == null) {
            return RwrDisplayState.STILL;
         } else {
            Entity var102 = null;
            ClientLevel level;
            int flags;
            int lockLevel;
            Vec3 self;
            label457: {
               level = var10000;
               flags = vehicle.getIncomingMissileWarning();
               lockLevel = vehicle.getAircraftThreatLevel();
               self = vehicle.getPosition(partialTick);
               LocalPlayer var100 = Minecraft.getInstance().player;
               if (var100 != null) {
                  LocalPlayer seenEntityIds = var100;
                  int $i$a$_takeIf_RwrDisplayState$Companion$sample$selfCrew$1 = 0;
                  LocalPlayer var101 = seenEntityIds.getVehicle() == vehicle ? seenEntityIds : null;
                  if (var101 != null) {
                     var102 = (Entity)var101;
                     break label457;
                  }
               }

               var102 = vehicle.getFirstPassenger();
            }

            Entity selfCrew = var102;
            ArrayList candidates = new ArrayList();
            HashSet seen = new HashSet();
            HashSet seenEntityIds = new HashSet();
            seen.add(vehicle.getUUID().toString());
            seenEntityIds.add(vehicle.getId());
            RwrDisplayState.Companion.ServerFeed var103 = RwrDisplayState.serverFeed;
            RwrDisplayState.Companion.ServerFeed var105;
            if (var103 != null) {
               boolean var104 = false;
               RwrDisplayState.Companion.ServerFeed out;
               label449: {
                  out = var103;
                  int $i$a$_takeIf_RwrDisplayState$Companion$sample$feed$1 = 0;
                  if (RwrDisplayState.serverFeedLevel == level && out.getVehicleId() == vehicle.getId()) {
                     long ecmOn = level.getGameTime() - out.getReceivedAt();
                     if (0L <= ecmOn ? ecmOn < 41L : false) {
                        var104 = true;
                        break label449;
                     }
                  }

                  var104 = false;
               }

               var105 = var104 ? out : null;
            } else {
               var105 = null;
            }

            RwrDisplayState.Companion.ServerFeed feed = var105;
            boolean serverHasMissile = false;
            if (feed != null) {
               for (RwrDisplayState.Companion.ServerThreat st : feed.getThreats()) {
                  if (st.getEntityId() != 0) {
                     seenEntityIds.add(st.getEntityId());
                  }

                  Vec3 offset = st.getPos().subtract(self);
                  double distance = offset.length();
                  if (!Double.isInfinite(distance) && !Double.isNaN(distance) && !(distance < 1.0)) {
                     String e$iv = st.getKind();
                     Triple var106;
                     switch (e$iv.hashCode()) {
                        case 1190677793:
                           if (!e$iv.equals("RADAR_SEARCH")) {
                              continue;
                           }

                           boolean isGround = st.getEntityId() == 0 || this.isGroundThreatBelow$superbwarfare(offset.y);
                           double maxR = st.getRange() > 0.0 ? st.getRange() : (isGround ? 1500.0 : 3000.0);
                           var106 = new Triple(isGround ? RwrDisplayState.Type.GROUND : RwrDisplayState.Type.AIR, maxR, false);
                           break;
                        case 1787432198:
                           if (!e$iv.equals("MISSILE")) {
                              continue;
                           }

                           serverHasMissile = true;
                           var106 = new Triple(RwrDisplayState.Type.MISSILE, 2000.0, true);
                           break;
                        case 2088188644:
                           if (e$iv.equals("RADAR_LOCK")) {
                              boolean _isGroundLock = st.getEntityId() == 0 || this.isGroundThreatBelow$superbwarfare(offset.y);
                              double _maxRLock = st.getRange() > 0.0 ? st.getRange() : (_isGroundLock ? 1500.0 : 3000.0);
                              var106 = new Triple(_isGroundLock ? RwrDisplayState.Type.GROUND : RwrDisplayState.Type.AIR, _maxRLock, true);
                              break;
                           }
                        default:
                           continue;
                     }

                     Triple $i$f$mapTo = var106;
                     RwrDisplayState.Type type = (RwrDisplayState.Type)$i$f$mapTo.component1();
                     double normRange = ((Number)$i$f$mapTo.component2()).doubleValue();
                     boolean tracking = (Boolean)$i$f$mapTo.component3();
                     Intrinsics.checkNotNull(offset);
                     Vec3 local = vehicle.worldDirectionToVehicleLocal(offset, partialTick);
                     double bearing = Math.toDegrees(Math.atan2(-local.x, local.z));
                     double proximity = RangesKt.coerceIn(1.0 - distance / normRange, 0.05, 1.0);
                     candidates.add(new RwrDisplayState.Companion.Candidate(new RwrDisplayState.Threat(bearing, proximity, type, tracking), false));
                  }
               }
            }

            for (Entity e : level.entitiesForRendering()) {
               if (e != vehicle && !e.isRemoved() && e.isAlive()) {
                  if (seenEntityIds.contains(e.getId())) {
                     if (e instanceof VehicleEntity) {
                        seen.add(((VehicleEntity)e).getUUID().toString());
                     }
                  } else {
                     if (e instanceof VehicleEntity) {
                        if (FarVehicleClient.INSTANCE.shouldUseRenderCopy((VehicleEntity)e)) {
                           continue;
                        }

                        seen.add(((VehicleEntity)e).getUUID().toString());
                     }

                     Vec3 offset = e.getPosition(partialTick).subtract(self);
                     double distance = offset.length();
                     if (!(distance < 2.0)) {
                        Pair var109 = null;
                        label498: {
                           label394:
                           if (!(e instanceof MissileProjectile)) {
                              if (e instanceof Projectile) {
                                 String var107 = e.getClass().getSimpleName();
                                 Intrinsics.checkNotNullExpressionValue(var107, "getSimpleName(...)");
                                 if (StringsKt.contains(var107, "missile", true)) {
                                    break label394;
                                 }
                              }

                              if (e instanceof VehicleEntity
                                 && !((VehicleEntity)e).isWreck()
                                 && ((VehicleEntity)e).isRadarEmitting()
                                 && (
                                    ((VehicleEntity)e).isFixedWingFlightVehicle()
                                       || ((VehicleEntity)e).getVehicleType() == VehicleType.HELICOPTER && !((VehicleEntity)e).onGround()
                                 )) {
                                 if (distance > 3000.0 || ((VehicleEntity)e).getPassengers().isEmpty()) {
                                    continue;
                                 }

                                 VehicleEntity var10001 = (VehicleEntity)e;
                                 Vec3 var10002 = offset.reverse();
                                 Intrinsics.checkNotNullExpressionValue(var10002, "reverse(...)");
                                 if (!this.noseOn(var10001, var10002, distance, partialTick)) {
                                    continue;
                                 }

                                 var109 = TuplesKt.to(RwrDisplayState.Type.AIR, distance / 3000.0);
                                 break label498;
                              }

                              if (!(e instanceof VehicleEntity) || ((VehicleEntity)e).isWreck() || !((VehicleEntity)e).isRadarEmitting()) {
                                 continue;
                              }

                              List var108 = ((VehicleEntity)e).getPassengers();
                              Intrinsics.checkNotNullExpressionValue(var108, "getPassengers(...)");
                              if (var108.isEmpty() || !((VehicleEntity)e).onGround() || distance > 1500.0 || !this.isGroundThreatBelow$superbwarfare(offset.y)) {
                                 continue;
                              }

                              var109 = TuplesKt.to(RwrDisplayState.Type.GROUND, distance / 1500.0);
                              break label498;
                           }

                           if (distance > 2000.0) {
                              continue;
                           }

                           Vec3 velocity = ((Projectile)e).getDeltaMovement();
                           double speed = velocity.length();
                           if (speed < 0.5 || velocity.dot(offset) / (speed * distance) > -0.9) {
                              continue;
                           }

                           var109 = TuplesKt.to(RwrDisplayState.Type.MISSILE, distance / 2000.0);
                        }

                        Pair threat = var109;
                        Intrinsics.checkNotNull(offset);
                        Vec3 local = vehicle.worldDirectionToVehicleLocal(offset, partialTick);
                        double bearing = Math.toDegrees(Math.atan2(-local.x, local.z));
                        double proximity = RangesKt.coerceIn(1.0 - ((Number)threat.getSecond()).doubleValue(), 0.0, 1.0);
                        boolean friendly = e instanceof VehicleEntity && this.isSameTeam(vehicle, selfCrew, (VehicleEntity)e);
                        candidates.add(
                           new RwrDisplayState.Companion.Candidate(
                              new RwrDisplayState.Threat(
                                 bearing, proximity, (RwrDisplayState.Type)threat.getFirst(), threat.getFirst() == RwrDisplayState.Type.MISSILE
                              ),
                              friendly
                           )
                        );
                     }
                  }
               }
            }

            if (FarVehicleClient.INSTANCE.currentLevel() == level) {
               for (FarVehicleStore.Entry entry : FarVehicleClient.INSTANCE.getStore().values()) {
                  FarVehicleSnapshot snap = entry.getCurrent();
                  if (!snap.getWreck()
                     && snap.getOccupied()
                     && seen.add(snap.getUuid())
                     && !seenEntityIds.contains(snap.getId())
                     && FarVehicleCopies.isRadarEmitting(snap)) {
                     Vec3 offset = new Vec3(snap.getX() - self.x, snap.getY() - self.y, snap.getZ() - self.z);
                     double distance = offset.length();
                     if (!Double.isInfinite(distance) && !Double.isNaN(distance) && !(distance < 2.0)) {
                        Vec3 toUs = offset.reverse();
                        Pair var110;
                        if (!snap.getGrounded()) {
                           if (distance > 3000.0) {
                              continue;
                           }

                           Intrinsics.checkNotNull(toUs);
                           if (!this.farNoseOn(snap, toUs, distance)) {
                              continue;
                           }

                           var110 = TuplesKt.to(RwrDisplayState.Type.AIR, distance / 3000.0);
                        } else {
                           if (distance > 1500.0 || !this.isGroundThreatBelow$superbwarfare(offset.y)) {
                              continue;
                           }

                           var110 = TuplesKt.to(RwrDisplayState.Type.GROUND, distance / 1500.0);
                        }

                        Pair threat = var110;
                        Vec3 local = vehicle.worldDirectionToVehicleLocal(offset, partialTick);
                        double bearing = Math.toDegrees(Math.atan2(-local.x, local.z));
                        double proximity = RangesKt.coerceIn(1.0 - ((Number)threat.getSecond()).doubleValue(), 0.0, 1.0);
                        candidates.add(
                           new RwrDisplayState.Companion.Candidate(
                              new RwrDisplayState.Threat(bearing, proximity, (RwrDisplayState.Type)threat.getFirst(), false), false
                           )
                        );
                     }
                  }
               }
            }

            if (lockLevel > 0) {
               var $this$none$iv = candidates;
               int $i$f$none = 0;
               boolean var111;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var111 = true;
               } else {
                  Iterator var51 = $this$none$iv.iterator();

                  while (true) {
                     if (!var51.hasNext()) {
                        var111 = true;
                        break;
                     }

                     Object element$iv = var51.next();
                     RwrDisplayState.Companion.Candidate it = (RwrDisplayState.Companion.Candidate)element$iv;
                     int $i$a$_none_RwrDisplayState$Companion$sample$1 = 0;
                     if (it.getThreat().getType() != RwrDisplayState.Type.MISSILE && it.getThreat().getTracking()) {
                        var111 = false;
                        break;
                     }
                  }
               }

               if (var111) {
                  Iterable $this$filter$iv = candidates;
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : $this$filter$iv) {
                     RwrDisplayState.Companion.Candidate it = (RwrDisplayState.Companion.Candidate)element$iv$iv;
                     int $i$a$_filter_RwrDisplayState$Companion$sample$tracker$1 = 0;
                     if (it.getThreat().getType() != RwrDisplayState.Type.MISSILE && !it.getFriendly()) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  var var44 = (List)destination$iv$iv;
                  $i$f$filter = 0;
                  RwrDisplayState.Companion.Candidate tracker = null;
                  Iterator iterator$iv = var44.iterator();
                  if (!iterator$iv.hasNext()) {
                     tracker = null;
                  } else {
                     Object _acc$iv = iterator$iv.next();
                     if (!iterator$iv.hasNext()) {
                        tracker = (RwrDisplayState.Companion.Candidate)_acc$iv;
                     } else {
                        RwrDisplayState.Companion.Candidate it = (RwrDisplayState.Companion.Candidate)_acc$iv;
                        int $i$a$_maxByOrNull_RwrDisplayState$Companion$sample$tracker$2 = 0;
                        double maxValue$iv = it.getThreat().getProximity();

                        do {
                           Object e$iv = iterator$iv.next();
                           RwrDisplayState.Companion.Candidate itx = (RwrDisplayState.Companion.Candidate)e$iv;
                           int $i$a$_maxByOrNull_RwrDisplayState$Companion$sample$tracker$2x = 0;
                           double v$iv = itx.getThreat().getProximity();
                           if (Double.compare(maxValue$iv, v$iv) < 0) {
                              _acc$iv = e$iv;
                              maxValue$iv = v$iv;
                           }
                        } while (iterator$iv.hasNext());

                        tracker = (RwrDisplayState.Companion.Candidate)_acc$iv;
                     }
                  }
                  if (tracker != null) {
                     tracker.setThreat(RwrDisplayState.Threat.copy$default(tracker.getThreat(), 0.0, 0.0, null, true, 7, null));
                  }
               }
            }

            Iterable $this$map$iv = candidates;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               RwrDisplayState.Companion.Candidate var93 = (RwrDisplayState.Companion.Candidate)item$iv$iv;
               int $i$a$_map_RwrDisplayState$Companion$sample$out$1 = 0;
               destination$iv$iv.add(var93.getThreat());
            }

            var var113 = (List)destination$iv$iv;
            Comparator<RwrDisplayState.Threat> var46 = (a, b) -> Boolean.compare(b.getType() == RwrDisplayState.Type.MISSILE, a.getType() == RwrDisplayState.Type.MISSILE);
            List out = CollectionsKt.sortedWith((Iterable<RwrDisplayState.Threat>)var113, var46.thenComparingDouble((RwrDisplayState.Threat t) -> -t.getProximity()));
            Pair cm = vehicle.getCountermeasureCartridges();
            String prog = vehicle.getCountermeasureProgram().getShortLabel();
            boolean ecmOn = vehicle.isChaffEmitting() || vehicle.getChaffLevel() > 0;
            return new RwrDisplayState(
               CollectionsKt.take(out, 12),
               lockLevel > 0,
               (flags & 1) != 0 || serverHasMissile || lockLevel >= 2,
               true,
               cm != null ? (Integer)cm.getFirst() : null,
               cm != null ? (Integer)cm.getSecond() : null,
               prog,
               ecmOn
            );
         }
      }

      private final boolean isSameTeam(VehicleEntity selfVehicle, Entity selfCrew, VehicleEntity other) {
         if (com.atsuishio.superbwarfare.compat.SteelPactFactionBridge.areFriendly(selfCrew != null ? selfCrew : selfVehicle, other)) {
            return true;
         }
         if (selfVehicle.getTeam() != null && other.isAlliedTo(selfVehicle)) {
            return true;
         } else {
            if (selfCrew != null && selfCrew.getTeam() != null) {
               if (other.isAlliedTo(selfCrew)) {
                  return true;
               }

               ImmutableList var10000 = other.passengers;
               Intrinsics.checkNotNullExpressionValue(other.passengers, "passengers");
               Iterable $this$any$iv = (Iterable)var10000;
               int $i$f$any = 0;
               boolean var10;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var10 = false;
               } else {
                  Iterator var6 = $this$any$iv.iterator();

                  while (true) {
                     if (!var6.hasNext()) {
                        var10 = false;
                        break;
                     }

                     Object element$iv = var6.next();
                     Entity it = (Entity)element$iv;
                     int $i$a$_any_RwrDisplayState$Companion$isSameTeam$1 = 0;
                     if (it.isAlliedTo(selfCrew)) {
                        var10 = true;
                        break;
                     }
                  }
               }

               if (var10) {
                  return true;
               }
            }

            return false;
         }
      }

      private final boolean noseOn(VehicleEntity aircraft, Vec3 toTarget, double distance, float partialTick) {
         Vec3 local = aircraft.worldDirectionToVehicleLocal(toTarget, partialTick);
         return local.z / distance > 0.5;
      }

      private final boolean turretOn(VehicleEntity ground, Vec3 toTarget, double distance, float partialTick) {
         Vec3 look = ground.getViewVector(partialTick);
         double horizontal = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
         if (horizontal < 0.001) {
            return true;
         } else {
            double lookH = Math.sqrt(look.x * look.x + look.z * look.z);
            return lookH < 0.001 ? false : (look.x * toTarget.x + look.z * toTarget.z) / (lookH * horizontal) > 0.5 && distance > 0.0;
         }
      }

      private final boolean farNoseOn(FarVehicleSnapshot snap, Vec3 toTarget, double distance) {
         double yr = Math.toRadians(snap.getYaw());
         double pr = Math.toRadians(snap.getPitch());
         double cp = Math.cos(pr);
         double fx = -Math.sin(yr) * cp;
         double fy = -Math.sin(pr);
         double fz = Math.cos(yr) * cp;
         return (fx * toTarget.x + fy * toTarget.y + fz * toTarget.z) / distance > 0.5;
      }

      private final boolean farTurretOn(FarVehicleSnapshot snap, Vec3 toTarget, double distance) {
         double horizontal = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
         if (horizontal < 0.001) {
            return true;
         } else {
            double var10000;
            label33: {
               if (snap.getParts().getAimPresentationValid()) {
                  float rad = snap.getParts().getTurretWorldYawDegrees();
                  if (!Float.isInfinite(rad) && !Float.isNaN(rad)) {
                     var10000 = snap.getParts().getTurretWorldYawDegrees();
                     break label33;
                  }
               }

               var10000 = snap.getYaw();
            }

            double aimYaw = var10000;
            double rad = Math.toRadians(aimYaw);
            double lx = -Math.sin(rad);
            double lz = Math.cos(rad);
            return (lx * toTarget.x + lz * toTarget.z) / horizontal > 0.5 && distance > 0.0;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            private static final class Candidate {
         @NotNull
         private RwrDisplayState.Threat threat;
         private final boolean friendly;

         public Candidate(@NotNull RwrDisplayState.Threat threat, boolean friendly) {
            super();
            Intrinsics.checkNotNullParameter(threat, "threat");
            this.threat = threat;
            this.friendly = friendly;
         }

         @NotNull
         public final RwrDisplayState.Threat getThreat() {
            return this.threat;
         }

         public final void setThreat(@NotNull RwrDisplayState.Threat var1) {
            Intrinsics.checkNotNullParameter(var1, "value");
            this.threat = var1;
         }

         public final boolean getFriendly() {
            return this.friendly;
         }
      }

            private static final class ServerFeed {
         private final int vehicleId;
         private final long receivedAt;
         @NotNull
         private final List<RwrDisplayState.Companion.ServerThreat> threats;

         public ServerFeed(int vehicleId, long receivedAt, @NotNull List<RwrDisplayState.Companion.ServerThreat> threats) {
            super();
            Intrinsics.checkNotNullParameter(threats, "threats");
            this.vehicleId = vehicleId;
            this.receivedAt = receivedAt;
            this.threats = threats;
         }

         public final int getVehicleId() {
            return this.vehicleId;
         }

         public final long getReceivedAt() {
            return this.receivedAt;
         }

         @NotNull
         public final List<RwrDisplayState.Companion.ServerThreat> getThreats() {
            return this.threats;
         }

         public final int component1() {
            return this.vehicleId;
         }

         public final long component2() {
            return this.receivedAt;
         }

         @NotNull
         public final List<RwrDisplayState.Companion.ServerThreat> component3() {
            return this.threats;
         }

         @NotNull
         public final RwrDisplayState.Companion.ServerFeed copy(int vehicleId, long receivedAt, @NotNull List<RwrDisplayState.Companion.ServerThreat> threats) {
            Intrinsics.checkNotNullParameter(threats, "threats");
            return new RwrDisplayState.Companion.ServerFeed(vehicleId, receivedAt, threats);
         }

         // $VF: synthetic method
         public static RwrDisplayState.Companion.ServerFeed copy$default(
            RwrDisplayState.Companion.ServerFeed var0, int var1, long var2, List var4, int var5, Object var6
         ) {
            if ((var5 & 1) != 0) {
               var1 = var0.vehicleId;
            }

            if ((var5 & 2) != 0) {
               var2 = var0.receivedAt;
            }

            if ((var5 & 4) != 0) {
               var4 = var0.threats;
            }

            return var0.copy(var1, var2, var4);
         }

         @NotNull
         @Override
         public String toString() {
            return "ServerFeed(vehicleId=" + this.vehicleId + ", receivedAt=" + this.receivedAt + ", threats=" + this.threats + ")";
         }

         @Override
         public int hashCode() {
            int result = Integer.hashCode(this.vehicleId);
            result = result * 31 + Long.hashCode(this.receivedAt);
            return result * 31 + this.threats.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof RwrDisplayState.Companion.ServerFeed var2)) {
               return false;
            } else if (this.vehicleId != var2.vehicleId) {
               return false;
            } else {
               return this.receivedAt != var2.receivedAt ? false : Intrinsics.areEqual(this.threats, var2.threats);
            }
         }
      }

            private static final class ServerThreat {
         @NotNull
         private final String kind;
         @NotNull
         private final String mode;
         private final boolean pitbull;
         @NotNull
         private final Vec3 pos;
         private final int entityId;
         private final double range;

         public ServerThreat(@NotNull String kind, @NotNull String mode, boolean pitbull, @NotNull Vec3 pos, int entityId, double range) {
            super();
            Intrinsics.checkNotNullParameter(kind, "kind");
            Intrinsics.checkNotNullParameter(mode, "mode");
            Intrinsics.checkNotNullParameter(pos, "pos");
            this.kind = kind;
            this.mode = mode;
            this.pitbull = pitbull;
            this.pos = pos;
            this.entityId = entityId;
            this.range = range;
         }

         @NotNull
         public final String getKind() {
            return this.kind;
         }

         @NotNull
         public final String getMode() {
            return this.mode;
         }

         public final boolean getPitbull() {
            return this.pitbull;
         }

         @NotNull
         public final Vec3 getPos() {
            return this.pos;
         }

         public final int getEntityId() {
            return this.entityId;
         }

         public final double getRange() {
            return this.range;
         }

         @NotNull
         public final String component1() {
            return this.kind;
         }

         @NotNull
         public final String component2() {
            return this.mode;
         }

         public final boolean component3() {
            return this.pitbull;
         }

         @NotNull
         public final Vec3 component4() {
            return this.pos;
         }

         public final int component5() {
            return this.entityId;
         }

         public final double component6() {
            return this.range;
         }

         @NotNull
         public final RwrDisplayState.Companion.ServerThreat copy(
            @NotNull String kind, @NotNull String mode, boolean pitbull, @NotNull Vec3 pos, int entityId, double range
         ) {
            Intrinsics.checkNotNullParameter(kind, "kind");
            Intrinsics.checkNotNullParameter(mode, "mode");
            Intrinsics.checkNotNullParameter(pos, "pos");
            return new RwrDisplayState.Companion.ServerThreat(kind, mode, pitbull, pos, entityId, range);
         }

         // $VF: synthetic method
         public static RwrDisplayState.Companion.ServerThreat copy$default(
            RwrDisplayState.Companion.ServerThreat var0, String var1, String var2, boolean var3, Vec3 var4, int var5, double var6, int var8, Object var9
         ) {
            if ((var8 & 1) != 0) {
               var1 = var0.kind;
            }

            if ((var8 & 2) != 0) {
               var2 = var0.mode;
            }

            if ((var8 & 4) != 0) {
               var3 = var0.pitbull;
            }

            if ((var8 & 8) != 0) {
               var4 = var0.pos;
            }

            if ((var8 & 16) != 0) {
               var5 = var0.entityId;
            }

            if ((var8 & 32) != 0) {
               var6 = var0.range;
            }

            return var0.copy(var1, var2, var3, var4, var5, var6);
         }

         @NotNull
         @Override
         public String toString() {
            return "ServerThreat(kind="
               + this.kind
               + ", mode="
               + this.mode
               + ", pitbull="
               + this.pitbull
               + ", pos="
               + this.pos
               + ", entityId="
               + this.entityId
               + ", range="
               + this.range
               + ")";
         }

         @Override
         public int hashCode() {
            int result = this.kind.hashCode();
            result = result * 31 + this.mode.hashCode();
            result = result * 31 + Boolean.hashCode(this.pitbull);
            result = result * 31 + this.pos.hashCode();
            result = result * 31 + Integer.hashCode(this.entityId);
            return result * 31 + Double.hashCode(this.range);
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof RwrDisplayState.Companion.ServerThreat var2)) {
               return false;
            } else if (!Intrinsics.areEqual(this.kind, var2.kind)) {
               return false;
            } else if (!Intrinsics.areEqual(this.mode, var2.mode)) {
               return false;
            } else if (this.pitbull != var2.pitbull) {
               return false;
            } else if (!Intrinsics.areEqual(this.pos, var2.pos)) {
               return false;
            } else {
               return this.entityId != var2.entityId ? false : Double.compare(this.range, var2.range) == 0;
            }
         }
      }
   }

      public static final class Threat {
      private final double bearing;
      private final double proximity;
      @NotNull
      private final RwrDisplayState.Type type;
      private final boolean tracking;

      public Threat(double bearing, double proximity, @NotNull RwrDisplayState.Type type, boolean tracking) {
         super();
         Intrinsics.checkNotNullParameter(type, "type");
         this.bearing = bearing;
         this.proximity = proximity;
         this.type = type;
         this.tracking = tracking;
      }

      public final double getBearing() {
         return this.bearing;
      }

      public final double getProximity() {
         return this.proximity;
      }

      @NotNull
      public final RwrDisplayState.Type getType() {
         return this.type;
      }

      public final boolean getTracking() {
         return this.tracking;
      }

      public final double component1() {
         return this.bearing;
      }

      public final double component2() {
         return this.proximity;
      }

      @NotNull
      public final RwrDisplayState.Type component3() {
         return this.type;
      }

      public final boolean component4() {
         return this.tracking;
      }

      @NotNull
      public final RwrDisplayState.Threat copy(double bearing, double proximity, @NotNull RwrDisplayState.Type type, boolean tracking) {
         Intrinsics.checkNotNullParameter(type, "type");
         return new RwrDisplayState.Threat(bearing, proximity, type, tracking);
      }

      // $VF: synthetic method
      public static RwrDisplayState.Threat copy$default(
         RwrDisplayState.Threat var0, double var1, double var3, RwrDisplayState.Type var5, boolean var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.bearing;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.proximity;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.type;
         }

         if ((var7 & 8) != 0) {
            var6 = var0.tracking;
         }

         return var0.copy(var1, var3, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Threat(bearing=" + this.bearing + ", proximity=" + this.proximity + ", type=" + this.type + ", tracking=" + this.tracking + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.bearing);
         result = result * 31 + Double.hashCode(this.proximity);
         result = result * 31 + this.type.hashCode();
         return result * 31 + Boolean.hashCode(this.tracking);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RwrDisplayState.Threat var2)) {
            return false;
         } else if (Double.compare(this.bearing, var2.bearing) != 0) {
            return false;
         } else if (Double.compare(this.proximity, var2.proximity) != 0) {
            return false;
         } else {
            return this.type != var2.type ? false : this.tracking == var2.tracking;
         }
      }
   }

      public static enum Type {
      MISSILE,
      AIR,
      GROUND;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<RwrDisplayState.Type> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final RwrDisplayState.Type[] $values() {
         return new RwrDisplayState.Type[]{MISSILE, AIR, GROUND};
      }
   }
}
