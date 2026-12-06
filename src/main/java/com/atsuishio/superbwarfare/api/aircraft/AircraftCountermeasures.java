package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge;
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class AircraftCountermeasures {
   @NotNull
   public static final AircraftCountermeasures.Companion Companion = new AircraftCountermeasures.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private AircraftCountermeasureState state;
   private int sentLevels;
   private int threat;
   private boolean rwrSearchActive;
   private long nextWarningAt;
   private boolean unlimited;
   private long unlimitedCheckedAt;
   @Nullable
   private UUID lastPilotId;
   @NotNull
   private final Lazy aircraftEntity$delegate;
   @Nullable
   private AircraftCountermeasureDefinition cachedDefinition;
   private int cachedEcmPods;
   private int cachedExtraFlares;
   private int cachedExtraChaff;
   private long cachedPodRefreshAt;
   private long cachedLoadoutRevision;
   private int lastWireLevels;
   private int lastWireTimers;
   @NotNull
   private AircraftCountermeasures.Program program;
   private int chaffBurstSeq;
   private int flareBurstSeq;
   private boolean prevFlarePressed;
   private boolean prevChaffPressed;
   private int salvoFlaresLeft;
   private int salvoChaffLeft;
   private long nextSalvoFlareAt;
   private long nextSalvoChaffAt;
   private long periodicFlareUntil;
   private long periodicChaffUntil;
   private long nextPeriodicFlareAt;
   private long nextPeriodicChaffAt;
   private boolean crewFlareHeld;
   private boolean crewChaffHeld;
   private long crewInputTick;
   @Nullable
   private Vec3 prevVelocity;
   private int sentEcmLevel;
   private double sentRotorDoppler;
   private long electronicSentAt;
   private int ffaThreatIncoming;
   @NotNull
   private String lastSentRwrJson;
   @NotNull
   private final KinematicCountermeasureState kinematic;
   private int flaresLeft;
   private int chaffLeft;
   private int sentKinematicLevels;
   private long levelsSentAt;
   private double sentHeat;
   private double sentG;
   private long signatureSentAt;
   public static final int CHAFF_INPUT_BIT = 512;
   public static final int DECOY_INPUT_BIT = 64;
   @NotNull
   public static final String CYCLE_PROGRAM_ACTION = "superbwarfare:cycle_cm_program";
   public static final int LEVEL_REFRESH_TICKS = 10;
   public static final int SIGNATURE_REFRESH_TICKS = 20;
   public static final double HELI_ROTOR_DOPPLER_FLOOR = 0.3;
   private static final long SALVO_SPACING_TICKS = 3L;
   private static final long PERIODIC_INTERVAL_TICKS = 10L;
   private static final long PERIODIC_DURATION_TICKS = 80L;
   private static final int MAX_RWR_SYNC_THREATS = 24;
   @NotNull
   private static final AircraftCountermeasureDefinition legacyFlares = new AircraftCountermeasureDefinition(true, false, true, false, 4, 12, new net.minecraft.world.phys.Vec3(-1.0, -0.2, 0.6), new net.minecraft.world.phys.Vec3(1.0, -0.2, 0.6), 0.7, 60, 0, 0, 0);

   public AircraftCountermeasures(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.state = new AircraftCountermeasureState();
      this.sentLevels = -1;
      this.unlimitedCheckedAt = Long.MIN_VALUE;
      this.aircraftEntity$delegate = LazyKt.lazy(LazyThreadSafetyMode.NONE, () -> AircraftCountermeasures.aircraftEntity_delegate$lambda$0(this));
      this.cachedPodRefreshAt = Long.MIN_VALUE;
      this.cachedLoadoutRevision = Long.MIN_VALUE;
      this.lastWireLevels = Integer.MIN_VALUE;
      this.lastWireTimers = Integer.MIN_VALUE;
      this.program = AircraftCountermeasures.Program.SINGLE;
      this.crewInputTick = Long.MIN_VALUE;
      this.sentEcmLevel = -1;
      this.sentRotorDoppler = Double.NaN;
      this.electronicSentAt = Long.MIN_VALUE;
      this.lastSentRwrJson = "";
      this.kinematic = new KinematicCountermeasureState();
      this.flaresLeft = -1;
      this.chaffLeft = -1;
      this.sentKinematicLevels = -1;
      this.levelsSentAt = Long.MIN_VALUE;
      this.sentHeat = Double.NaN;
      this.signatureSentAt = Long.MIN_VALUE;
   }

   private final boolean getAircraftEntity() {
      Lazy var1 = this.aircraftEntity$delegate;
      return (Boolean)var1.getValue();
   }

   public final void cycleProgram(@NotNull ServerPlayer player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (this.getAircraftEntity() && !this.vehicle.isRemoved() && !this.vehicle.isWreck() && this.vehicle.isAlive()) {
         if (player.getVehicle() == this.vehicle && !player.isSpectator()) {
            this.program = this.program.next();
            this.salvoFlaresLeft = 0;
            this.salvoChaffLeft = 0;
            this.periodicFlareUntil = 0L;
            this.periodicChaffUntil = 0L;
            UnmodifiableIterator var10000 = this.vehicle.passengers.iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            UnmodifiableIterator var2 = var10000;

            while (var2.hasNext()) {
               Entity passenger = (Entity)var2.next();
               if (passenger instanceof ServerPlayer) {
                  ((ServerPlayer)passenger).displayClientMessage((Component)Component.literal("CM Program: " + this.program.getDisplayName()), true);
                  ((ServerPlayer)passenger).playNotifySound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.35F, 1.35F);
               }
            }
         }
      }
   }

   public final void acceptCrewInput(long now, boolean flareHeld, boolean chaffHeld) {
      if (this.getAircraftEntity()) {
         this.crewFlareHeld = flareHeld;
         this.crewChaffHeld = chaffHeld;
         this.crewInputTick = now;
      }
   }

   public final void tick() {
      Level var3 = this.vehicle.level();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         long now = level.getGameTime();
         boolean intact = !this.vehicle.isRemoved() && !this.vehicle.isWreck() && this.vehicle.isAlive();
         boolean radarEmitting = intact && AircraftMobileRadar.isRadarEmitting(this.vehicle);
         if (!this.getAircraftEntity()) {
            int rawIncoming = intact ? IncomingMissileWarning.flags(this.vehicle) : 0;
            boolean strict = CountermeasureConfig.strictWarningHardware();
            int incoming = IncomingMissileWarning.filterByHardware(rawIncoming, radarEmitting, false, strict);
            this.publishIfChanged(AircraftCountermeasureWire.INSTANCE.pack(0, 0, 0, false, incoming, radarEmitting), 0);
         } else {
            long loadoutRev = AircraftArmamentManager.INSTANCE.equipmentRevision$superbwarfare(this.vehicle);
            if (now - this.cachedPodRefreshAt >= 20L || this.cachedLoadoutRevision != loadoutRev) {
               this.cachedDefinition = Companion.definition(this.vehicle);
               if (intact) {
                  this.cachedEcmPods = AircraftArmamentManager.INSTANCE.ecmPodCount$superbwarfare(this.vehicle);
                  Pair bonus = AircraftArmamentManager.INSTANCE.dispenserPodBonuses$superbwarfare(this.vehicle);
                  if (this.flaresLeft >= 0 && ((Number)bonus.getFirst()).intValue() > this.cachedExtraFlares) {
                     this.flaresLeft = RangesKt.coerceAtMost(this.flaresLeft + (((Number)bonus.getFirst()).intValue() - this.cachedExtraFlares), 2000);
                  }

                  if (this.chaffLeft >= 0 && ((Number)bonus.getSecond()).intValue() > this.cachedExtraChaff) {
                     this.chaffLeft = RangesKt.coerceAtMost(this.chaffLeft + (((Number)bonus.getSecond()).intValue() - this.cachedExtraChaff), 2000);
                  }

                  this.cachedExtraFlares = ((Number)bonus.getFirst()).intValue();
                  this.cachedExtraChaff = ((Number)bonus.getSecond()).intValue();
               } else {
                  this.cachedEcmPods = 0;
                  this.cachedExtraFlares = 0;
                  this.cachedExtraChaff = 0;
               }

               this.cachedPodRefreshAt = now;
               this.cachedLoadoutRevision = loadoutRev;
            }

            AircraftCountermeasureDefinition definition = this.cachedDefinition;
            int ecmPods = intact ? this.cachedEcmPods : 0;
            boolean strict = CountermeasureConfig.strictWarningHardware();
            boolean hasRwr = (definition != null ? definition.getRadarWarningReceiver() : false) || radarEmitting;
            boolean hasMaw = definition != null ? definition.getMissileApproachWarning() : false;
            if (definition != null && intact) {
               Entity var38 = this.vehicle.getNthEntity(0);
               ServerPlayer pilot = var38 instanceof ServerPlayer ? (ServerPlayer)var38 : null;
               boolean pilotControlled = (pilot != null ? pilot.isAlive() : false) && !pilot.isSpectator() && pilot.getVehicle() == this.vehicle;
               ImmutableList var58 = this.vehicle.passengers;
               Intrinsics.checkNotNullExpressionValue(this.vehicle.passengers, "passengers");
               Iterable $this$any$iv = (Iterable)var58;
               int $i$f$any = 0;
               boolean var59;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var59 = false;
               } else {
                  Iterator var47 = $this$any$iv.iterator();

                  while (true) {
                     if (!var47.hasNext()) {
                        var59 = false;
                        break;
                     }

                     Object element$iv = var47.next();
                     Entity it = (Entity)element$iv;
                     int $i$a$_any_AircraftCountermeasures$tick$crewControlled$1 = 0;
                     if (it instanceof ServerPlayer && ((ServerPlayer)it).isAlive() && !((ServerPlayer)it).isSpectator()) {
                        var59 = true;
                        break;
                     }
                  }
               }

               boolean crewControlled = var59;
               UUID pilotId = pilot != null ? pilot.getUUID() : null;
               if (now - this.unlimitedCheckedAt >= 20L || !Intrinsics.areEqual(pilotId, this.lastPilotId)) {
                  this.unlimited = Companion.hasUnlimitedSupply(this.vehicle, (Player)pilot);
                  this.unlimitedCheckedAt = now;
                  this.lastPilotId = pilotId;
               }

               if (crewControlled && (hasRwr || hasMaw || !strict)) {
                  if (now % 5L == 0L) {
                     this.pollFfaThreats(now, hasRwr, hasMaw, strict);
                  }
               } else {
                  this.threat = 0;
                  this.rwrSearchActive = false;
                  this.ffaThreatIncoming = 0;
                  this.clearRwrClientIfNeeded();
               }

               $i$f$any = IncomingMissileWarning.flags(this.vehicle);
               int incoming = IncomingMissileWarning.filterByHardware($i$f$any, hasRwr, hasMaw, strict) | this.ffaThreatIncoming;
               boolean crewLeaseValid = now - this.crewInputTick <= 25L;
               boolean rawFlareInput = pilotControlled && this.vehicle.decoyInputDown() || crewLeaseValid && this.crewFlareHeld;
               boolean rawChaffInput = pilotControlled && (this.vehicle.getVehicleFlightControlBits() & 512) != 0 || crewLeaseValid && this.crewChaffHeld;
               boolean flareEdge = rawFlareInput && !this.prevFlarePressed;
               boolean chaffEdge = rawChaffInput && !this.prevChaffPressed;
               this.prevFlarePressed = rawFlareInput;
               this.prevChaffPressed = rawChaffInput;
               boolean wantFlares = rawFlareInput;
               boolean wantChaff = rawChaffInput;

               wantChaff = switch (this.program) {
                  case SINGLE -> {
                     yield wantChaff;
                  }
                  case SALVO_3 -> {
                     if (flareEdge) {
                        this.salvoFlaresLeft = 3;
                        this.nextSalvoFlareAt = now;
                     }

                     if (chaffEdge) {
                        this.salvoChaffLeft = 3;
                        this.nextSalvoChaffAt = now;
                     }

                     if (this.salvoFlaresLeft > 0 && now >= this.nextSalvoFlareAt) {
                        wantFlares = true;
                     }

                     if (this.salvoChaffLeft > 0 && now >= this.nextSalvoChaffAt) {
                        yield true;
                     }
                     yield wantChaff;
                  }
                  case PERIODIC_AUTO -> {
                     if (flareEdge) {
                        this.periodicFlareUntil = now < this.periodicFlareUntil ? 0L : now + 80L;
                        this.nextPeriodicFlareAt = now;
                     }

                     if (chaffEdge) {
                        this.periodicChaffUntil = now < this.periodicChaffUntil ? 0L : now + 80L;
                        this.nextPeriodicChaffAt = now;
                     }

                     if (now < this.periodicFlareUntil && now >= this.nextPeriodicFlareAt) {
                        wantFlares = true;
                     }

                     if (now < this.periodicChaffUntil && now >= this.nextPeriodicChaffAt) {
                        yield true;
                     }
                     yield wantChaff;
                  }
                  case MIXED_FLARE_CHAFF -> {
                     boolean either = rawFlareInput || rawChaffInput;
                     wantFlares = either;
                     yield either;
                  }
                  default -> throw new NoWhenBranchMatchedException();
               };

               boolean flaresEnabled = definition.getFlares() || this.cachedExtraFlares > 0;
               boolean chaffEnabled = definition.getChaff() || this.cachedExtraChaff > 0;
               if (CountermeasureConfig.kinematic()) {
                  this.kinematicTick(
                     level, now, definition, flaresEnabled, chaffEnabled, crewControlled, wantFlares, wantChaff, incoming, ecmPods, radarEmitting
                  );
               } else {
                  Item flareItem = (Item)ModItems.FLARE_AMMUNITION.get();
                  Intrinsics.checkNotNullExpressionValue(flareItem, "get(...)");
                  Item chaffItem = (Item)ModItems.CHAFF_AMMUNITION.get();
                  Intrinsics.checkNotNullExpressionValue(chaffItem, "get(...)");
                  AircraftCountermeasureState.Output output = this.state
                     .tick(
                        now,
                        wantFlares && this.countItem(flareItem) >= 2,
                        wantChaff && this.countItem(chaffItem) >= 1,
                        flaresEnabled,
                        chaffEnabled,
                        definition.getFlaresPerSecond(),
                        definition.getFlaresPerBurst(),
                        definition.getChaffReleaseTicks(),
                        ecmPods
                     );
                  boolean chaffStarted = output.getChaffStarted();
                  if (output.getFlarePairs() > 0) {
                     if (this.launchPair(level, definition)) {
                        this.consumeItem(flareItem, 2);
                        this.onFlaresReleased(now);
                     } else {
                        this.state.abortPair();
                        output = this.state
                           .tick(
                              now,
                              false,
                              false,
                              flaresEnabled,
                              chaffEnabled,
                              definition.getFlaresPerSecond(),
                              definition.getFlaresPerBurst(),
                              definition.getChaffReleaseTicks(),
                              ecmPods
                           );
                     }
                  }

                  if (chaffStarted) {
                     this.consumeItem(chaffItem, 1);
                     this.onChaffReleased(level, now);
                  }

                  int guidanceChaff = this.guidanceLevel(level, output.getChaffLevel(), output.getChaffQuarters());
                  int levels = output.getFlareLevel() | guidanceChaff << 8;
                  if (this.sentLevels != levels) {
                     AircraftFfaBridge.INSTANCE.levels(this.vehicle, guidanceChaff, output.getFlareLevel());
                     this.sentLevels = levels;
                  }

                  this.warnCrew(crewControlled, now, incoming, hasRwr);
                  this.publishIfChanged(
                     AircraftCountermeasureWire.INSTANCE
                        .pack(output.getFlareLevel(), output.getChaffLevel(), this.threat, output.getChaffEmitting(), incoming, radarEmitting),
                     AircraftCountermeasureWire.INSTANCE
                        .packTimers(output.getFlareCooldown(), output.getChaffCooldown(), this.program.getCode(), this.chaffBurstSeq, this.flareBurstSeq)
                  );
                  this.vehicle.setDecoyReady(flaresEnabled && output.getFlareCooldown() == 0 && this.countItem(flareItem) >= 2);
                  this.vehicle.setDecoyReloadCoolDown(output.getFlareCooldown());
               }
            } else {
               boolean var57 = false;
               int passive = this.guidanceLevel(level, ecmPods / 4, ecmPods % 4);
               if (this.sentLevels != passive << 8) {
                  AircraftFfaBridge.INSTANCE.levels(this.vehicle, passive, 0);
               }

               this.sentLevels = passive << 8;
               if (intact && CountermeasureConfig.kinematic()) {
                  this.pushSignature(now);
                  this.pushElectronicState(now, ecmPods);
               }

               label418: {
                  if (intact) {
                     ImmutableList var55 = this.vehicle.passengers;
                     Intrinsics.checkNotNullExpressionValue(this.vehicle.passengers, "passengers");
                     Iterable $this$any$ivx = (Iterable)var55;
                     int $i$f$anyx = 0;
                     boolean var56;
                     if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                        var56 = false;
                     } else {
                        Iterator rawIncoming = $this$any$ivx.iterator();

                        while (true) {
                           if (!rawIncoming.hasNext()) {
                              var56 = false;
                              break;
                           }

                           Object element$iv = rawIncoming.next();
                           Entity it = (Entity)element$iv;
                           int $i$a$_any_AircraftCountermeasures$tick$occupied$1 = 0;
                           if (it instanceof ServerPlayer && ((ServerPlayer)it).isAlive() && !((ServerPlayer)it).isSpectator()) {
                              var56 = true;
                              break;
                           }
                        }
                     }

                     if (var56) {
                        var57 = true;
                        break label418;
                     }
                  }

                  var57 = false;
               }

               boolean occupied = var57;
               if (occupied && (hasRwr || hasMaw || !strict) && now % 5L == 0L) {
                  this.pollFfaThreats(now, hasRwr, hasMaw, strict);
               } else if (!occupied) {
                  this.threat = 0;
                  this.rwrSearchActive = false;
                  this.ffaThreatIncoming = 0;
                  this.clearRwrClientIfNeeded();
               }

               int rawIncoming = intact ? IncomingMissileWarning.flags(this.vehicle) : 0;
               int incoming = IncomingMissileWarning.filterByHardware(rawIncoming, hasRwr, hasMaw, strict) | this.ffaThreatIncoming;
               this.publishIfChanged(AircraftCountermeasureWire.INSTANCE.pack(0, 0, this.threat, false, incoming, radarEmitting), 0);
            }
         }
      }
   }

   private final void onFlaresReleased(long now) {
      this.flareBurstSeq = this.flareBurstSeq + 1 & 3;
      if (this.program == AircraftCountermeasures.Program.SALVO_3 && this.salvoFlaresLeft > 0) {
         int var3 = this.salvoFlaresLeft;
         this.salvoFlaresLeft = var3 + -1;
         this.nextSalvoFlareAt = now + 3L;
      }

      if (this.program == AircraftCountermeasures.Program.PERIODIC_AUTO && now < this.periodicFlareUntil) {
         this.nextPeriodicFlareAt = now + 10L;
      }
   }

   private final void onChaffReleased(ServerLevel level, long now) {
      this.chaffBurstSeq = this.chaffBurstSeq + 1 & 3;
      float pitch = 1.55F + level.random.nextFloat() * 0.18F;
      level.playSound(null, this.vehicle, (SoundEvent)ModSounds.DECOY_RELEASE.get(), this.vehicle.getSoundSource(), 0.75F, pitch);
      if (this.program == AircraftCountermeasures.Program.SALVO_3 && this.salvoChaffLeft > 0) {
         int var5 = this.salvoChaffLeft;
         this.salvoChaffLeft = var5 + -1;
         this.nextSalvoChaffAt = now + 3L;
      }

      if (this.program == AircraftCountermeasures.Program.PERIODIC_AUTO && now < this.periodicChaffUntil) {
         this.nextPeriodicChaffAt = now + 10L;
      }
   }

   private final void publishIfChanged(int levels, int timers) {
      if (levels != this.lastWireLevels || timers != this.lastWireTimers) {
         this.vehicle.publishAircraftCountermeasures$superbwarfare(levels, timers);
         this.lastWireLevels = levels;
         this.lastWireTimers = timers;
      }
   }

   private final void warnCrew(boolean crewControlled, long now, int incoming, boolean hasRwr) {
      if (crewControlled && hasRwr) {
         int effectiveTier = this.threat >= 2 ? 3 : (this.threat == 1 ? 2 : (this.rwrSearchActive && incoming == 0 ? 1 : 0));
         if (effectiveTier == 0) {
            this.nextWarningAt = now;
         } else if (effectiveTier >= 3 || incoming == 0) {
            if (now >= this.nextWarningAt) {
               AircraftCountermeasures.ToneSpec var7 = switch (effectiveTier) {
                  case 2 -> {
                     Object var17 = ModSounds.LOCKED_WARNING.get();
                     Intrinsics.checkNotNullExpressionValue(var17, "get(...)");
                     yield new AircraftCountermeasures.ToneSpec((SoundEvent)var17, 0.36F, 1.0F, 14L);
                  }
                  case 3 -> {
                     Object var16 = ModSounds.MISSILE_LOCKED.get();
                     Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
                     yield new AircraftCountermeasures.ToneSpec((SoundEvent)var16, 0.45F, 1.15F, 8L);
                  }
                  default -> {
                     Object var10002 = ModSounds.LOCKING_WARNING.get();
                     Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
                     yield new AircraftCountermeasures.ToneSpec((SoundEvent)var10002, 0.22F, 0.92F, 32L);
                  }
               };
               SoundEvent sound = var7.component1();
               float volume = var7.component2();
               float pitch = var7.component3();
               long cadence = var7.component4();
               UnmodifiableIterator var15 = this.vehicle.passengers.iterator();
               Intrinsics.checkNotNullExpressionValue(var15, "iterator(...)");
               UnmodifiableIterator var13 = var15;

               while (var13.hasNext()) {
                  Entity passenger = (Entity)var13.next();
                  if (passenger instanceof ServerPlayer && ((ServerPlayer)passenger).isAlive() && !((ServerPlayer)passenger).isSpectator()) {
                     ((ServerPlayer)passenger).playNotifySound(sound, SoundSource.PLAYERS, volume, pitch);
                  }
               }

               this.nextWarningAt = now + cadence;
            }
         }
      } else {
         this.nextWarningAt = now;
      }
   }

   private final void pollFfaThreats(long now, boolean hasRwr, boolean hasMaw, boolean strict) {
      List rawThreats = AircraftFfaBridge.INSTANCE.activeThreats(this.vehicle);
      int observedThreat = 0;
      boolean searchPaint = false;
      int incomingFlags = 0;
      JsonArray rwrEntries = new JsonArray();

      for (CompoundTag tag : (java.lang.Iterable<CompoundTag>)(rawThreats)) {
         String kind = tag.getString("Kind");
         String mode = tag.getString("Mode");
         boolean pitbull = tag.getBoolean("ActivePitbull");
         boolean isIrMissile = Intrinsics.areEqual(kind, "MISSILE") && (Intrinsics.areEqual(mode, "INFRARED") || Intrinsics.areEqual(mode, "GROUND_INFRARED"));
         boolean isRadarMissile = Intrinsics.areEqual(kind, "MISSILE") && !isIrMissile;
         boolean isRadarLock = Intrinsics.areEqual(kind, "RADAR_LOCK");
         boolean isRadarSearch = Intrinsics.areEqual(kind, "RADAR_SEARCH");
         boolean allowed = !strict ? true : (isIrMissile ? hasMaw : (!isRadarMissile && !isRadarLock && !isRadarSearch ? hasRwr : hasRwr));
         if (allowed) {
            if (isIrMissile) {
               incomingFlags = incomingFlags | 1 | 4;
            } else if (isRadarMissile) {
               observedThreat = Math.max(observedThreat, 2);
               incomingFlags |= 1;
               if (!Intrinsics.areEqual(mode, "ANTI_RADIATION")) {
                  incomingFlags |= 8;
               }
            } else if (isRadarLock) {
               observedThreat = Math.max(observedThreat, 1);
            } else if (isRadarSearch) {
               searchPaint = true;
            }

            if (rwrEntries.size() < 24) {
               JsonObject var21 = new JsonObject();
               int $i$a$_apply_AircraftCountermeasures$pollFfaThreats$1 = 0;
               var21.addProperty("Kind", kind);
               var21.addProperty("Mode", mode);
               var21.addProperty("ActivePitbull", pitbull);
               var21.addProperty("X", tag.getDouble("SourceX"));
               var21.addProperty("Y", tag.getDouble("SourceY"));
               var21.addProperty("Z", tag.getDouble("SourceZ"));
               var21.addProperty("Distance", tag.getDouble("Distance"));
               var21.addProperty("EntityId", tag.getInt("EntityId"));
               if (tag.contains("Range")) {
                  var21.addProperty("Range", tag.getInt("Range"));
               }

               rwrEntries.add((JsonElement)var21);
            }
         }
      }

      if (rawThreats.isEmpty() && (hasRwr || !strict)) {
         int legacyThreat = AircraftFfaBridge.INSTANCE.threatLevel(this.vehicle);
         if (legacyThreat > observedThreat) {
            observedThreat = legacyThreat;
         }
      }

      if (observedThreat > this.threat) {
         this.nextWarningAt = now;
      }

      this.threat = observedThreat;
      this.rwrSearchActive = searchPaint;
      this.ffaThreatIncoming = incomingFlags;
      String var10000 = rwrEntries.toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String serialized = var10000;
      if (!Intrinsics.areEqual(serialized, this.lastSentRwrJson)) {
         this.lastSentRwrJson = serialized;
         JsonObject var28 = new JsonObject();
         int $i$a$_apply_AircraftCountermeasures$pollFfaThreats$payload$1 = 0;
         var28.addProperty("Vehicle", this.vehicle.getUUID().toString());
         var28.addProperty("EntityId", this.vehicle.getId());
         var28.add("RwrThreats", (JsonElement)rwrEntries);
         JsonObject payload = var28;
         UnmodifiableIterator var32 = this.vehicle.passengers.iterator();
         Intrinsics.checkNotNullExpressionValue(var32, "iterator(...)");
         UnmodifiableIterator var29 = var32;

         while (var29.hasNext()) {
            Entity passenger = (Entity)var29.next();
            if (passenger instanceof ServerPlayer && ((ServerPlayer)passenger).isAlive() && !((ServerPlayer)passenger).isSpectator()) {
               AircraftArmamentNetwork.send((ServerPlayer)passenger, payload);
            }
         }
      }
   }

   private final void clearRwrClientIfNeeded() {
      if (this.lastSentRwrJson.length() != 0 && !Intrinsics.areEqual(this.lastSentRwrJson, "[]")) {
         this.lastSentRwrJson = "[]";
         JsonObject var2 = new JsonObject();
         int $i$a$_apply_AircraftCountermeasures$clearRwrClientIfNeeded$payload$1 = 0;
         var2.addProperty("Vehicle", this.vehicle.getUUID().toString());
         var2.addProperty("EntityId", this.vehicle.getId());
         var2.add("RwrThreats", (JsonElement)(new JsonArray()));
         JsonObject payload = var2;
         UnmodifiableIterator var10000 = this.vehicle.passengers.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         UnmodifiableIterator var5 = var10000;

         while (var5.hasNext()) {
            Entity passenger = (Entity)var5.next();
            if (passenger instanceof ServerPlayer && ((ServerPlayer)passenger).isAlive() && !((ServerPlayer)passenger).isSpectator()) {
               AircraftArmamentNetwork.send((ServerPlayer)passenger, payload);
            }
         }
      }
   }

   private final void kinematicTick(
      ServerLevel level,
      long now,
      AircraftCountermeasureDefinition definition,
      boolean flaresEnabled,
      boolean chaffEnabled,
      boolean crewControlled,
      boolean wantFlares,
      boolean wantChaff,
      int incoming,
      int ecmPods,
      boolean radarEmitting
   ) {
      double share = CountermeasureConfig.splitChaffShare();
      AircraftCartridges.Counts capacity = AircraftCartridges.INSTANCE.capacity(definition, share, this.cachedExtraFlares, this.cachedExtraChaff);
      if (this.flaresLeft < 0 || this.chaffLeft < 0) {
         AircraftCartridges.Counts load = AircraftCartridges.INSTANCE.builtIn(definition, share);
         this.flaresLeft = RangesKt.coerceAtMost(load.getFlares() + this.cachedExtraFlares, capacity.getFlares());
         this.chaffLeft = RangesKt.coerceAtMost(load.getChaff() + this.cachedExtraChaff, capacity.getChaff());
      }

      this.flaresLeft = RangesKt.coerceIn(this.flaresLeft, 0, capacity.getFlares());
      this.chaffLeft = RangesKt.coerceIn(this.chaffLeft, 0, capacity.getChaff());
      KinematicCountermeasureState.Output output = this.kinematic
         .tick(
            now,
            wantFlares,
            wantChaff,
            flaresEnabled,
            chaffEnabled,
            definition.getFlaresPerSecond(),
            this.unlimited ? Integer.MAX_VALUE : this.flaresLeft,
            this.unlimited ? Integer.MAX_VALUE : this.chaffLeft,
            ecmPods
         );
      if (output.getFlares() > 0) {
         if (this.launchFlares(level, definition, output.getFlares())) {
            if (!this.unlimited) {
               this.flaresLeft = this.flaresLeft - output.getFlares();
            }

            this.onFlaresReleased(now);
         } else {
            this.kinematic.abortFlares();
         }
      }

      if (output.getChaff() > 0) {
         if (!this.unlimited) {
            this.chaffLeft = this.chaffLeft - output.getChaff();
         }

         this.onChaffReleased(level, now);
      }

      int guidanceChaff = this.guidanceLevel(level, output.getChaffLevel(), output.getChaffQuarters());
      int levels = output.getFlareLevel() | guidanceChaff << 8;
      if (this.sentKinematicLevels != levels || now - this.levelsSentAt >= 10L) {
         AircraftFfaBridge.INSTANCE.timedLevels(this.vehicle, guidanceChaff, output.getFlareLevel(), 20);
         this.sentKinematicLevels = levels;
         this.levelsSentAt = now;
      }

      this.pushSignature(now);
      this.pushElectronicState(now, ecmPods);
      this.warnCrew(crewControlled, now, incoming, definition.getRadarWarningReceiver() || radarEmitting);
      int shownFlares = this.unlimited ? 2047 : this.flaresLeft;
      int shownChaff = this.unlimited ? 2047 : this.chaffLeft;
      this.publishIfChanged(
         AircraftCountermeasureWire.INSTANCE
            .pack(output.getFlareLevel(), output.getChaffLevel(), this.threat, output.getChaffEmitting(), incoming, radarEmitting),
         AircraftCountermeasureWire.INSTANCE.packCounts(shownFlares, shownChaff, this.program.getCode(), this.chaffBurstSeq, this.flareBurstSeq)
      );
      this.vehicle.setDecoyReady(flaresEnabled && (this.unlimited || this.flaresLeft > 0));
      this.vehicle.setDecoyReloadCoolDown(0);
   }

   @Nullable
   public final AircraftCartridges.Counts currentCartridges$superbwarfare() {
      if (!this.getAircraftEntity()) {
         return null;
      } else {
         AircraftCountermeasureDefinition var10000 = this.cachedDefinition;
         if (this.cachedDefinition == null) {
            var10000 = Companion.definition(this.vehicle);
            if (var10000 == null) {
               return null;
            }
         }

         AircraftCountermeasureDefinition def = var10000;
         double share = CountermeasureConfig.splitChaffShare();
         AircraftCartridges.Counts cap = AircraftCartridges.INSTANCE.capacity(def, share, this.cachedExtraFlares, this.cachedExtraChaff);
         int curFlares = this.flaresLeft >= 0
            ? RangesKt.coerceIn(this.flaresLeft, 0, cap.getFlares())
            : RangesKt.coerceAtMost(AircraftCartridges.INSTANCE.builtIn(def, share).getFlares() + this.cachedExtraFlares, cap.getFlares());
         int curChaff = this.chaffLeft >= 0
            ? RangesKt.coerceIn(this.chaffLeft, 0, cap.getChaff())
            : RangesKt.coerceAtMost(AircraftCartridges.INSTANCE.builtIn(def, share).getChaff() + this.cachedExtraChaff, cap.getChaff());
         return new AircraftCartridges.Counts(curFlares, curChaff);
      }
   }

   @Nullable
   public final AircraftCartridges.Counts cartridgeCapacity$superbwarfare() {
      if (!this.getAircraftEntity()) {
         return null;
      } else {
         AircraftCountermeasureDefinition var10000 = this.cachedDefinition;
         if (this.cachedDefinition == null) {
            var10000 = Companion.definition(this.vehicle);
            if (var10000 == null) {
               return null;
            }
         }

         AircraftCountermeasureDefinition def = var10000;
         return AircraftCartridges.INSTANCE.capacity(def, CountermeasureConfig.splitChaffShare(), this.cachedExtraFlares, this.cachedExtraChaff);
      }
   }

   public final void rearmCartridges$superbwarfare(int addFlares, int addChaff) {
      if (this.getAircraftEntity()) {
         AircraftCountermeasureDefinition var10000 = this.cachedDefinition;
         if (this.cachedDefinition == null) {
            var10000 = Companion.definition(this.vehicle);
            if (var10000 == null) {
               return;
            }
         }

         AircraftCountermeasureDefinition def = var10000;
         Pair bonus = AircraftArmamentManager.INSTANCE.dispenserPodBonuses$superbwarfare(this.vehicle);
         this.cachedExtraFlares = ((Number)bonus.getFirst()).intValue();
         this.cachedExtraChaff = ((Number)bonus.getSecond()).intValue();
         double share = CountermeasureConfig.splitChaffShare();
         AircraftCartridges.Counts cap = AircraftCartridges.INSTANCE.capacity(def, share, this.cachedExtraFlares, this.cachedExtraChaff);
         if (this.flaresLeft < 0 || this.chaffLeft < 0) {
            AircraftCartridges.Counts base = AircraftCartridges.INSTANCE.builtIn(def, share);
            this.flaresLeft = RangesKt.coerceAtMost(base.getFlares() + this.cachedExtraFlares, cap.getFlares());
            this.chaffLeft = RangesKt.coerceAtMost(base.getChaff() + this.cachedExtraChaff, cap.getChaff());
         }

         this.flaresLeft = RangesKt.coerceIn(this.flaresLeft + RangesKt.coerceAtLeast(addFlares, 0), 0, cap.getFlares());
         this.chaffLeft = RangesKt.coerceIn(this.chaffLeft + RangesKt.coerceAtLeast(addChaff, 0), 0, cap.getChaff());
         this.lastWireTimers = Integer.MIN_VALUE;
      }
   }

   private final void refill(AircraftCartridges.Counts capacity) {
      Object var10000 = ModItems.FLARE_AMMUNITION.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      Item flareItem = (Item)var10000;
      var10000 = ModItems.CHAFF_AMMUNITION.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      Item chaffItem = (Item)var10000;
      int flareItems = AircraftCartridges.INSTANCE.flareItemsToLoad(this.flaresLeft, capacity.getFlares(), this.countItem(flareItem));
      if (flareItems > 0) {
         this.consumeItem(flareItem, flareItems);
         this.flaresLeft += flareItems;
      }

      int chaffItems = AircraftCartridges.INSTANCE.chaffItemsToLoad(this.chaffLeft, capacity.getChaff(), this.countItem(chaffItem));
      if (chaffItems > 0) {
         this.consumeItem(chaffItem, chaffItems);
         this.chaffLeft = Math.min(capacity.getChaff(), this.chaffLeft + chaffItems * 16);
      }
   }

   private final void pushSignature(long now) {
      boolean helicopter = this.vehicle.getVehicleType() == VehicleType.HELICOPTER;
      VehicleFlightInstrumentSnapshot snapshot = this.vehicle.getVehicleFlightInstrumentSnapshot(1.0F);
      AircraftCartridges var10000 = AircraftCartridges.INSTANCE;
      boolean var10002 = this.vehicle.engineRunning();
      FixedWingControlSurfaceSnapshot var10003 = snapshot.getControlSurfaces();
      double heat = var10000.heat(helicopter, var10002, var10003 != null ? var10003.getAfterburnerActive() : false, snapshot.getThrottle());
      double gLoad = this.computeGLoad(helicopter, snapshot.getFixedWingSignedLiftG());
      this.vehicle.setLastAircraftGLoad$superbwarfare(gLoad);
      if (AircraftCartridges.INSTANCE.signatureChanged(this.sentHeat, this.sentG, heat, gLoad) || now - this.signatureSentAt >= 20L) {
         AircraftFfaBridge.INSTANCE.signature(this.vehicle, heat, gLoad, 40);
         this.sentHeat = heat;
         this.sentG = gLoad;
         this.signatureSentAt = now;
      }
   }

   private final double computeGLoad(boolean helicopter, Double fixedWingG) {
      Vec3 vel = this.vehicle.getDeltaMovement();
      Vec3 prev = this.prevVelocity;
      this.prevVelocity = vel;
      if (!helicopter && fixedWingG != null) {
         double dv = fixedWingG;
         if (!Double.isInfinite(dv) && !Double.isNaN(dv)) {
            return fixedWingG;
         }
      }

      if (prev != null) {
         double var18 = vel.x;
         if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
            var18 = vel.y;
            if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
               var18 = vel.z;
               if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
                  Vec3 dv = vel.subtract(prev);
                  double scale = 1225.044;
                  double ax = dv.x * scale;
                  double ay = dv.y * scale + 9.80665;
                  double az = dv.z * scale;
                  double g = Math.sqrt(ax * ax + ay * ay + az * az) / 9.80665;
                  return !Double.isInfinite(g) && !Double.isNaN(g) ? RangesKt.coerceIn(g, 0.5, 6.0) : 1.0;
               }
            }
         }
      }

      return 1.0;
   }

   private final void pushElectronicState(long now, int ecmPods) {
      int level = RangesKt.coerceIn(ecmPods, 0, 3);
      double rotorFloor = this.vehicle.getVehicleType() == VehicleType.HELICOPTER && this.vehicle.engineRunning() ? 0.3 : 0.0;
      if (level != this.sentEcmLevel || rotorFloor != this.sentRotorDoppler || now - this.electronicSentAt >= 20L) {
         AircraftFfaBridge.INSTANCE.setElectronicState(this.vehicle, level, rotorFloor, 40);
         this.sentEcmLevel = level;
         this.sentRotorDoppler = rotorFloor;
         this.electronicSentAt = now;
      }
   }

   private final boolean launchFlares(ServerLevel level, AircraftCountermeasureDefinition definition, int count) {
      Matrix4d transform = this.vehicle.getVehicleTransform(1.0F);
      ArrayList launched = new ArrayList(2);
      Vec3[] $i$f$forEach = new Vec3[]{definition.getFlareLeftPos(), definition.getFlareRightPos()};
      Iterator pitch = CollectionsKt.take(CollectionsKt.listOf($i$f$forEach), count).iterator();
      int var22 = 0;

      while (pitch.hasNext()) {
         int index = var22++;
         Vec3 local = (Vec3)pitch.next();
         Vector3d position = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
         Vec3 localDir = Companion.ejectionLocalDirection(local, index);
         Vector3d direction = transform.transformDirection(new Vector3d(localDir.x, localDir.y, localDir.z)).normalize();
         FlareDecoyEntity flare = new FlareDecoyEntity((Level)level);
         flare.setCountermeasureLifetimeTicks(88);
         flare.setPos(position.x, position.y, position.z);
         flare.setDeltaMovement(this.vehicle.getDeltaMovement().add(new Vec3(direction.x, direction.y, direction.z).scale(definition.getFlareEjectionSpeed())));
         if (!level.addFreshEntity(flare)) {
            Iterable $this$forEach$iv = launched;
            int $i$f$forEachx = 0;

            for (Object element$iv : $this$forEach$iv) {
               FlareDecoyEntity it = (FlareDecoyEntity)element$iv;
               int $i$a$_forEach_AircraftCountermeasures$launchFlares$1 = 0;
               it.discard();
            }

            return false;
         }

         launched.add(flare);
      }

      Iterable $this$forEach$iv = launched;
      int $i$f$forEachx = 0;

      for (Object element$iv : $this$forEach$iv) {
         FlareDecoyEntity it = (FlareDecoyEntity)element$iv;
         int $i$a$_forEach_AircraftCountermeasures$launchFlares$2 = 0;
         AircraftFfaBridge.INSTANCE.registerFlare(it, this.vehicle);
      }

      float pitchx = 0.93F + level.random.nextFloat() * 0.14F;
      level.playSound(null, this.vehicle, (SoundEvent)ModSounds.AIRCRAFT_FLARE_RELEASE.get(), this.vehicle.getSoundSource(), 1.0F, pitchx);
      return true;
   }

   private final int guidanceLevel(ServerLevel level, int whole, int quarters) {
      return whole + (quarters > 0 && level.random.nextInt(4) < quarters ? 1 : 0);
   }

   private final boolean launchPair(ServerLevel level, AircraftCountermeasureDefinition definition) {
      Matrix4d transform = this.vehicle.getVehicleTransform(1.0F);
      ArrayList launched = new ArrayList(2);
      Vec3[] var6 = new Vec3[]{definition.getFlareLeftPos(), definition.getFlareRightPos()};
      Iterator pitch = CollectionsKt.listOf(var6).iterator();
      int var21 = 0;

      while (pitch.hasNext()) {
         int index = var21++;
         Vec3 local = (Vec3)pitch.next();
         Vector3d position = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
         Vec3 localDir = Companion.ejectionLocalDirection(local, index);
         Vector3d direction = transform.transformDirection(new Vector3d(localDir.x, localDir.y, localDir.z)).normalize();
         FlareDecoyEntity flare = new FlareDecoyEntity((Level)level);
         flare.setCountermeasureLifetimeTicks(40);
         flare.setPos(position.x, position.y, position.z);
         flare.setDeltaMovement(this.vehicle.getDeltaMovement().add(new Vec3(direction.x, direction.y, direction.z).scale(definition.getFlareEjectionSpeed())));
         if (!level.addFreshEntity(flare)) {
            Iterable $this$forEach$iv = launched;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               FlareDecoyEntity it = (FlareDecoyEntity)element$iv;
               int $i$a$_forEach_AircraftCountermeasures$launchPair$1 = 0;
               it.discard();
            }

            return false;
         }

         launched.add(flare);
      }

      Iterable var19 = launched;
      AircraftFfaBridge var22 = AircraftFfaBridge.INSTANCE;
      int $i$f$forEach = 0;

      for (Object element$iv : var19) {
         Entity p0 = (Entity)element$iv;
         int $i$a$_forEach_AircraftCountermeasures$launchPair$2 = 0;
         var22.registerFlare(p0);
      }

      float pitchx = 0.93F + level.random.nextFloat() * 0.14F;
      level.playSound(null, this.vehicle, (SoundEvent)ModSounds.AIRCRAFT_FLARE_RELEASE.get(), this.vehicle.getSoundSource(), 1.0F, pitchx);
      return true;
   }

   private final int countItem(Item item) {
      if (this.unlimited) {
         return Integer.MAX_VALUE;
      } else {
         int total = 0;
         int slot = 0;

         for (int var4 = this.vehicle.getInventory().getSlots(); slot < var4; slot++) {
            ItemStack var10000 = this.vehicle.getInventory().getStackInSlot(slot);
            Intrinsics.checkNotNullExpressionValue(var10000, "getStackInSlot(...)");
            ItemStack stack = var10000;
            if (stack.is(item)) {
               total += stack.getCount();
            }
         }

         return total;
      }
   }

   private final void consumeItem(Item item, int amount) {
      if (!this.unlimited) {
         if (this.countItem(item) < amount) {
            String var7 = "Failed requirement.";
            throw new IllegalArgumentException(var7.toString());
         } else {
            int remaining = amount;
            int slot = 0;

            for (int var5 = this.vehicle.getInventory().getSlots(); slot < var5; slot++) {
               ItemStack var10000 = this.vehicle.getInventory().getStackInSlot(slot);
               Intrinsics.checkNotNullExpressionValue(var10000, "getStackInSlot(...)");
               ItemStack stack = var10000;
               if (stack.is(item)) {
                  remaining -= this.vehicle.getInventory().extractItem(slot, remaining, false).getCount();
                  if (remaining == 0) {
                     break;
                  }
               }
            }

            if (remaining != 0) {
               String var8 = "Check failed.";
               throw new IllegalStateException(var8.toString());
            }
         }
      }
   }

   public final void save(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      CompoundTag var2 = new CompoundTag();
      String var6 = "AircraftCountermeasures";
      int $i$a$_apply_AircraftCountermeasures$save$1 = 0;
      var2.putLong("FlareReadyAt", this.state.getFlareReadyAt());
      var2.putLong("ChaffReadyAt", this.state.getChaffReadyAt());
      var2.putInt("BurstUsed", this.state.burstExpenditure());
      var2.putInt("CmProgram", this.program.getCode());
      if (this.flaresLeft >= 0 && this.chaffLeft >= 0) {
         var2.putInt("FlareCartridges", this.flaresLeft);
         var2.putInt("ChaffCartridges", this.chaffLeft);
      }

      Unit var7 = Unit.INSTANCE;
      tag.put(var6, (Tag)var2);
   }

   public final void load(@NotNull CompoundTag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      CompoundTag saved = tag.getCompound("AircraftCountermeasures");
      this.state.restore(this.vehicle.level().getGameTime(), saved.getLong("FlareReadyAt"), saved.getLong("ChaffReadyAt"), saved.getInt("BurstUsed"));
      this.kinematic.restore(this.vehicle.level().getGameTime());
      if (saved.contains("CmProgram", 99)) {
         this.program = AircraftCountermeasures.Program.Companion.fromCode(saved.getInt("CmProgram"));
      }

      if (saved.contains("FlareCartridges", 99) && saved.contains("ChaffCartridges", 99)) {
         this.flaresLeft = RangesKt.coerceIn(saved.getInt("FlareCartridges"), 0, 2000);
         this.chaffLeft = RangesKt.coerceIn(saved.getInt("ChaffCartridges"), 0, 2000);
      }
   }

   private static final boolean aircraftEntity_delegate$lambda$0(AircraftCountermeasures this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return Companion.isAircraft(this$0.vehicle);
   }

   @JvmStatic
   @NotNull
   public static final Vec3 ejectionLocalDirection(@NotNull Vec3 local, int index) {
      return Companion.ejectionLocalDirection(local, index);
   }

   @JvmStatic
   public static final boolean hasUnlimitedSupply(@NotNull VehicleEntity vehicle, @Nullable Player pilot) {
      return Companion.hasUnlimitedSupply(vehicle, pilot);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final Vec3 ejectionLocalDirection(@NotNull Vec3 local, int index) {
         Intrinsics.checkNotNullParameter(local, "local");
         double side = Math.abs(local.x) > 1.0E-4 ? Math.signum(local.x) : (index == 0 ? 1.0 : -1.0);
         Vec3 var10000 = new Vec3(side, -0.25, -0.35).normalize();
         Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
         return var10000;
      }

      @JvmStatic
      public final boolean hasUnlimitedSupply(@NotNull VehicleEntity vehicle, @Nullable Player pilot) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle) || pilot != null && InventoryTool.hasCreativeAmmoBox((Entity)pilot);
      }

      public final boolean isAircraft(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER || vehicle.isFixedWingFlightVehicle();
      }

      @Nullable
      public final AircraftCountermeasureDefinition definition(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         if (vehicle.getVehicleType() != VehicleType.AIRPLANE && vehicle.getVehicleType() != VehicleType.HELICOPTER && !vehicle.isFixedWingFlightVehicle()) {
            return null;
         } else {
            DefaultVehicleData data = vehicle.computed();
            AircraftCountermeasureDefinition var10000 = data.getCountermeasures();
            if (var10000 == null) {
               AircraftCountermeasureDefinition var3 = AircraftCountermeasures.legacyFlares;
               int $i$a$_takeIf_AircraftCountermeasures$Companion$definition$1 = 0;
               var10000 = data.getHasDecoy() ? var3 : null;
            }

            return var10000;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Program {
      SINGLE(0, "1x", "Single"),
      SALVO_3(1, "3x", "Salvo 3"),
      PERIODIC_AUTO(2, "AUTO", "Periodic Auto"),
      MIXED_FLARE_CHAFF(3, "F+C", "Mixed Flare+Chaff");

      @NotNull
      public static final AircraftCountermeasures.Program.Companion Companion = new AircraftCountermeasures.Program.Companion(null);
      private final int code;
      @NotNull
      private final String shortLabel;
      @NotNull
      private final String displayName;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Program(int code, String shortLabel, String displayName) {
         this.code = code;
         this.shortLabel = shortLabel;
         this.displayName = displayName;
      }

      public final int getCode() {
         return this.code;
      }

      @NotNull
      public final String getShortLabel() {
         return this.shortLabel;
      }

      @NotNull
      public final String getDisplayName() {
         return this.displayName;
      }

      @NotNull
      public final AircraftCountermeasures.Program next() {
         return Companion.fromCode(this.code + 1 & 3);
      }

      @NotNull
      public static EnumEntries<AircraftCountermeasures.Program> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftCountermeasures.Program[] $values() {
         return new AircraftCountermeasures.Program[]{SINGLE, SALVO_3, PERIODIC_AUTO, MIXED_FLARE_CHAFF};
      }

      @JvmStatic
      @NotNull
      public static final AircraftCountermeasures.Program fromCode(int code) {
         return Companion.fromCode(code);
      }

                  public static final class Companion {
         private Companion() {
         }

         @JvmStatic
         @NotNull
         public final AircraftCountermeasures.Program fromCode(int code) {
            Iterable $this$firstOrNull$iv = (Iterable)AircraftCountermeasures.Program.getEntries();
            int $i$f$firstOrNull = 0;
            Iterator var4 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var4.hasNext()) {
                  Object element$iv = var4.next();
                  AircraftCountermeasures.Program it = (AircraftCountermeasures.Program)element$iv;
                  int $i$a$_firstOrNull_AircraftCountermeasures$Program$Companion$fromCode$1 = 0;
                  if (it.getCode() != (code & 3)) {
                     continue;
                  }

                  var10000 = (AircraftCountermeasures.Program)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            var10000 = var10000;
            if (var10000 == null) {
               var10000 = AircraftCountermeasures.Program.SINGLE;
            }

            return ((Program)var10000);
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      private static final class ToneSpec {
      @NotNull
      private final SoundEvent sound;
      private final float volume;
      private final float pitch;
      private final long cadence;

      public ToneSpec(@NotNull SoundEvent sound, float volume, float pitch, long cadence) {
         super();
         Intrinsics.checkNotNullParameter(sound, "sound");
         this.sound = sound;
         this.volume = volume;
         this.pitch = pitch;
         this.cadence = cadence;
      }

      @NotNull
      public final SoundEvent getSound() {
         return this.sound;
      }

      public final float getVolume() {
         return this.volume;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final long getCadence() {
         return this.cadence;
      }

      @NotNull
      public final SoundEvent component1() {
         return this.sound;
      }

      public final float component2() {
         return this.volume;
      }

      public final float component3() {
         return this.pitch;
      }

      public final long component4() {
         return this.cadence;
      }

      @NotNull
      public final AircraftCountermeasures.ToneSpec copy(@NotNull SoundEvent sound, float volume, float pitch, long cadence) {
         Intrinsics.checkNotNullParameter(sound, "sound");
         return new AircraftCountermeasures.ToneSpec(sound, volume, pitch, cadence);
      }

      // $VF: synthetic method
      public static AircraftCountermeasures.ToneSpec copy$default(
         AircraftCountermeasures.ToneSpec var0, SoundEvent var1, float var2, float var3, long var4, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.sound;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.volume;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.pitch;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.cadence;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "ToneSpec(sound=" + this.sound + ", volume=" + this.volume + ", pitch=" + this.pitch + ", cadence=" + this.cadence + ")";
      }

      @Override
      public int hashCode() {
         int result = this.sound.hashCode();
         result = result * 31 + Float.hashCode(this.volume);
         result = result * 31 + Float.hashCode(this.pitch);
         return result * 31 + Long.hashCode(this.cadence);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftCountermeasures.ToneSpec var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.sound, var2.sound)) {
            return false;
         } else if (Float.compare(this.volume, var2.volume) != 0) {
            return false;
         } else {
            return Float.compare(this.pitch, var2.pitch) != 0 ? false : this.cadence == var2.cadence;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[AircraftCountermeasures.Program.values().length];

         try {
            var0[AircraftCountermeasures.Program.SINGLE.ordinal()] = 1;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[AircraftCountermeasures.Program.SALVO_3.ordinal()] = 2;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AircraftCountermeasures.Program.PERIODIC_AUTO.ordinal()] = 3;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AircraftCountermeasures.Program.MIXED_FLARE_CHAFF.ordinal()] = 4;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
