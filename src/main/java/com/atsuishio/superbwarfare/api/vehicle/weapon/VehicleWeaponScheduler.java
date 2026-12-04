package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponScheduler {
   @NotNull
   public static final VehicleWeaponScheduler.Companion Companion = new VehicleWeaponScheduler.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final VehicleWeaponTriggerIntents<VehicleWeaponScheduler.TriggerIntent, ResolvedVehicleWeaponSchedule> triggerIntents;
   @NotNull
   private final LinkedHashMap<String, VehicleWeaponScheduler.RuntimeState> states;
   @NotNull
   private final LinkedHashMap<VehicleWeaponScheduler.ScheduleKey, VehicleWeaponScheduler.ActiveTrigger> activeTriggers;
   @NotNull
   private final HashMap<VehicleWeaponScheduler.ScheduleKey, Integer> lastSeatHoldTicks;
   @NotNull
   private final HashMap<String, Integer> lastAcceptedTickByWeapon;
   @NotNull
   private final ArrayList<VehicleWeaponScheduleSnapshot> snapshotBuffer;
   @Nullable
   private ResolvedVehicleWeaponSchedule executingSchedule;
   @NotNull
   private String lastSyncedPayload;
   @NotNull
   private String clientPayload;
   @NotNull
   private List<VehicleWeaponScheduleSnapshot> clientSnapshots;
   private static final int SEAT_HOLD_MEMORY_TICKS = 40;
   @NotNull
   private static final Set<String> refusedBanks;

   public VehicleWeaponScheduler(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.triggerIntents = new VehicleWeaponTriggerIntents<>(_a0 -> VehicleWeaponScheduler.triggerIntents$lambda$1(this, _a0), (_a0, _a1) -> VehicleWeaponScheduler.triggerIntents$lambda$3(this, _a0, _a1));
      this.states = new LinkedHashMap<>();
      this.activeTriggers = new LinkedHashMap<>();
      this.lastSeatHoldTicks = new HashMap<>();
      this.lastAcceptedTickByWeapon = new HashMap<>();
      this.snapshotBuffer = new ArrayList<>();
      this.lastSyncedPayload = "";
      this.clientPayload = "";
      this.clientSnapshots = CollectionsKt.emptyList();
   }

   public final boolean hasSchedule(@NotNull LivingEntity controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return VehicleWeaponScheduleProviders.hasSchedule(this.vehicle, controller);
   }

   public final boolean updateTrigger(@NotNull LivingEntity controller, boolean held, @Nullable UUID targetEntityUuid, @Nullable Vec3 targetPos) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      ResolvedVehicleWeaponSchedule resolved = VehicleWeaponScheduleProviders.INSTANCE.resolve$superbwarfare(this.vehicle, controller);
      if (!held) {
         VehicleWeaponTriggerIntents var8 = this.triggerIntents;
         VehicleWeaponSlot var10 = VehicleWeaponSlot.PRIMARY;
         UUID var13 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var13, "getUUID(...)");
         var8.release(var10, var13);
         this.releaseIntentEdge(controller, resolved != null ? resolved.getSelection() : null, VehicleWeaponSlot.PRIMARY);
         return true;
      } else if (resolved == null) {
         VehicleWeaponTriggerIntents var6 = this.triggerIntents;
         VehicleWeaponSlot var9 = VehicleWeaponSlot.PRIMARY;
         UUID var11 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var11, "getUUID(...)");
         var6.release(var9, var11);
         VehicleEntity var7 = this.vehicle;
         String var12 = this.vehicle.getGunName(this.vehicle.getSeatIndex((Entity)controller));
         if (var12 == null) {
            var12 = "<selected>";
         }

         VehicleWeaponShotDiagnostics.recordBoundary(var7, controller, var12, VehicleWeaponShotDiagnostics.Boundary.SCHEDULER, "NO_RESOLVED_SELECTION");
         VehicleWeaponShotDiagnostics.record(
            this.vehicle, controller, "<selected>", ShotResult.Companion.rejected$default(ShotResult.Companion, ShotRejectionReason.NO_WEAPON, null, 2, null)
         );
         return false;
      } else {
         VehicleWeaponTriggerIntents var10000 = this.triggerIntents;
         VehicleWeaponSlot var10001 = VehicleWeaponSlot.PRIMARY;
         UUID var10002 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         var10000.retain(
            var10001, var10002, this.vehicle.getSeatIndex((Entity)controller), new VehicleWeaponScheduler.TriggerIntent(targetEntityUuid, targetPos)
         );
         return true;
      }
   }

   public final boolean updateSecondaryTrigger(@NotNull LivingEntity controller, boolean held) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      ResolvedVehicleWeaponSchedule resolved = this.resolveSecondary(controller);
      if (!held) {
         VehicleWeaponTriggerIntents var6 = this.triggerIntents;
         VehicleWeaponSlot var8 = VehicleWeaponSlot.SECONDARY;
         UUID var11 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var11, "getUUID(...)");
         var6.release(var8, var11);
         this.releaseIntentEdge(controller, resolved != null ? resolved.getSelection() : null, VehicleWeaponSlot.SECONDARY);
         return true;
      } else if (resolved == null) {
         VehicleWeaponTriggerIntents var4 = this.triggerIntents;
         VehicleWeaponSlot var7 = VehicleWeaponSlot.SECONDARY;
         UUID var9 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var9, "getUUID(...)");
         var4.release(var7, var9);
         VehicleEntity var5 = this.vehicle;
         String var10 = this.vehicle.getGunName(this.vehicle.getSeatIndex((Entity)controller));
         if (var10 == null) {
            var10 = "<secondary>";
         }

         VehicleWeaponShotDiagnostics.recordBoundary(var5, controller, var10, VehicleWeaponShotDiagnostics.Boundary.SCHEDULER, "NO_RESOLVED_SECONDARY");
         VehicleWeaponShotDiagnostics.record(
            this.vehicle, controller, "<secondary>", ShotResult.Companion.rejected$default(ShotResult.Companion, ShotRejectionReason.NO_WEAPON, null, 2, null)
         );
         return false;
      } else {
         VehicleWeaponTriggerIntents var10000 = this.triggerIntents;
         VehicleWeaponSlot var10001 = VehicleWeaponSlot.SECONDARY;
         UUID var10002 = controller.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         var10000.retain(var10001, var10002, this.vehicle.getSeatIndex((Entity)controller), new VehicleWeaponScheduler.TriggerIntent(null, null));
         return true;
      }
   }

   private final void releaseIntentEdge(LivingEntity controller, VehicleWeaponSelection selection, VehicleWeaponSlot slot) {
      if (selection != null) {
         int $i$a$_let_VehicleWeaponScheduler$releaseIntentEdge$1 = 0;
         this.releaseUnlessHeld(Companion.physicalWeapon$superbwarfare(this.scheduleKey(selection)));
      }

      for (Entry it : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)this.activeTriggers.entrySet()) {
         VehicleWeaponScheduler.ScheduleKey key = (VehicleWeaponScheduler.ScheduleKey)it.getKey();
         VehicleWeaponScheduler.ActiveTrigger trigger = (VehicleWeaponScheduler.ActiveTrigger)it.getValue();
         if (trigger.getSlot() == slot && Intrinsics.areEqual(trigger.getOrigin().getController().getUUID(), controller.getUUID())) {
            this.releaseUnlessHeld(Companion.physicalWeapon$superbwarfare(key));
         }
      }
   }

   private final void releaseUnlessHeld(String weapon) {
      boolean stillHeld = this.triggerIntents.anyHolding((_a0, _a1) -> VehicleWeaponScheduler.releaseUnlessHeld$lambda$6(weapon, _a0, _a1));
      if (!stillHeld) {
         VehicleWeaponScheduler.RuntimeState var10000 = this.states.get(weapon);
         if (var10000 != null) {
            var10000.releaseEdge();
         }
      }
   }

   public final void tick() {
      if (!this.vehicle.level().isClientSide) {
         int tick = this.vehicle.tickCount;
         this.refreshActiveTriggers();
         Set var10000 = this.states.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
         boolean removedStaleState = CollectionsKt.removeAll(var10000, _a0 -> VehicleWeaponScheduler.tick$lambda$7(this, _a0));

         for (Object var36 : this.activeTriggers.keySet()) {
            Intrinsics.checkNotNullExpressionValue(var36, "next(...)");
            VehicleWeaponScheduler.ScheduleKey key = (VehicleWeaponScheduler.ScheduleKey)var36;
            Integer $i$f$forEach = tick;
            this.lastSeatHoldTicks.put(key, $i$f$forEach);
         }

         this.lastSeatHoldTicks.entrySet().removeIf(_a0 -> VehicleWeaponScheduler.tick$lambda$9(tmp0, _a0));
         if (this.activeTriggers.isEmpty()) {
            Collection var37 = this.states.values();
            Intrinsics.checkNotNullExpressionValue(var37, "<get-values>(...)");
            var $this$all$iv = var37;
            int $i$f$all = 0;
            boolean var38;
            if (((Collection)$this$all$iv).isEmpty()) {
               var38 = true;
            } else {
               Iterator $this$forEach$iv = $this$all$iv.iterator();

               while (true) {
                  if (!$this$forEach$iv.hasNext()) {
                     var38 = true;
                     break;
                  }

                  Object element$iv = $this$forEach$iv.next();
                  VehicleWeaponScheduler.RuntimeState it = (VehicleWeaponScheduler.RuntimeState)element$iv;
                  int $i$a$_all_VehicleWeaponScheduler$tick$2 = 0;
                  if (!it.isStableIdle()) {
                     var38 = false;
                     break;
                  }
               }
            }

            if (var38) {
               if (removedStaleState) {
                  this.syncSnapshots();
               }

               return;
            }
         }

         var10000 = this.activeTriggers.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
         Iterable var17 = var10000;
         var destination$iv = new HashSet();
         int $i$f$mapTo = 0;

         for (Object item$iv : var17) {
            VehicleWeaponScheduler.ScheduleKey var9 = (VehicleWeaponScheduler.ScheduleKey)item$iv;
            int $i$a$_mapTo_VehicleWeaponScheduler$tick$held$1 = 0;
            VehicleWeaponScheduler.Companion var40 = Companion;
            Intrinsics.checkNotNull(var9);
            destination$iv.add(var40.physicalWeapon$superbwarfare(var9));
         }

         HashSet held = (HashSet)destination$iv;
         Map $this$forEach$iv = this.states;
         int $i$f$forEach = 0;

         for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
            int $i$a$_forEach_VehicleWeaponScheduler$tick$3 = 0;
            String weapon = (String)element$iv.getKey();
            VehicleWeaponScheduler.RuntimeState state = (VehicleWeaponScheduler.RuntimeState)element$iv.getValue();
            state.tick(tick, held.contains(weapon));
         }

         HashSet fired = new HashSet();
         Map $this$forEach$ivx = this.activeTriggers;
         $i$f$mapTo = 0;

         for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$forEach$ivx.entrySet()) {
            int $i$a$_forEach_VehicleWeaponScheduler$tick$4 = 0;
            VehicleWeaponScheduler.ScheduleKey key = (VehicleWeaponScheduler.ScheduleKey)element$iv.getKey();
            VehicleWeaponScheduler.ActiveTrigger trigger = (VehicleWeaponScheduler.ActiveTrigger)element$iv.getValue();
            if (Companion.admitsSharedAttempt$superbwarfare(fired, key)) {
               this.processTrigger(key, trigger, tick, fired);
            }
         }

         this.syncSnapshots();
      }
   }

   public final boolean holdsCurrentWeapon(int seatIndex, int weaponIndex) {
      if (!this.vehicle.level().isClientSide && seatIndex >= 0 && weaponIndex >= 0) {
         Entity var5 = this.vehicle.getNthEntity(seatIndex);
         LivingEntity var10000 = var5 instanceof LivingEntity ? (LivingEntity)var5 : null;
         if ((var5 instanceof LivingEntity ? (LivingEntity)var5 : null) == null) {
            return false;
         } else {
            LivingEntity controller = var10000;
            String var6 = this.vehicle.getGunName(seatIndex, weaponIndex);
            if (var6 == null) {
               return false;
            } else {
               String name = var6;
               VehicleWeaponTriggerIntents var7 = this.triggerIntents;
               UUID var10001 = controller.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               return var7.holds(var10001, seatIndex, (_a0, _a1) -> VehicleWeaponScheduler.holdsCurrentWeapon$lambda$15(seatIndex, weaponIndex, name, _a0, _a1));
            }
         }
      } else {
         return false;
      }
   }

   public final boolean isWeaponTriggerActive(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return this.vehicle.level().isClientSide ? false : this.triggerIntents.anyHolding((_a0, _a1) -> VehicleWeaponScheduler.isWeaponTriggerActive$lambda$17(this, weaponName, _a0, _a1));
   }

   public final boolean firedWeaponThisTick(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (!this.vehicle.level().isClientSide) {
         Integer var10000 = this.lastAcceptedTickByWeapon.get(weaponName);
         int var2 = this.vehicle.tickCount;
         if (var10000 != null && var10000 == var2) {
            return true;
         }
      }

      return false;
   }

   private final void refreshActiveTriggers() {
      this.activeTriggers.clear();

      for (VehicleWeaponSlot slot : VehicleWeaponSlot.getEntries()) {
         this.triggerIntents
            .refresh(
               slot,
               _a0 -> VehicleWeaponScheduler.refreshActiveTriggers$lambda$18(this, slot, _a0),
               (Function3<? super ResolvedVehicleWeaponSchedule, ? super VehicleWeaponScheduler.TriggerIntent, ? super VehicleWeaponSlot, Boolean>)(
                  new Function3<ResolvedVehicleWeaponSchedule, VehicleWeaponScheduler.TriggerIntent, VehicleWeaponSlot, Boolean>() {
                     public final Boolean invoke(ResolvedVehicleWeaponSchedule p0, VehicleWeaponScheduler.TriggerIntent p1, VehicleWeaponSlot p2) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        Intrinsics.checkNotNullParameter(p1, "p1");
                        Intrinsics.checkNotNullParameter(p2, "p2");
                        return ((VehicleWeaponScheduler)(this)).activate(p0, p1, p2);
                     }

                  }
               )
            );
      }
   }

   private final boolean activate(ResolvedVehicleWeaponSchedule anchor, VehicleWeaponScheduler.TriggerIntent intent, VehicleWeaponSlot slot) {
      ObjectRef refusal = new ObjectRef();
      refusal.element = "";
      List expanded = VehicleFixedGunBanks.INSTANCE.expand(anchor, slot == VehicleWeaponSlot.PRIMARY, _a0 -> VehicleWeaponScheduler.activate$lambda$19(refusal, _a0));
      if (expanded == null) {
         VehicleWeaponShotDiagnostics.recordBoundary(
            this.vehicle,
            anchor.getSelection().getController(),
            anchor.getSelection().getWeaponName(),
            VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
            "INVALID_FIXED_GUN_BANK: " + refusal.element
         );
         this.warnRefusedBank(anchor.getSelection(), (String)refusal.element);
         return false;
      } else {
         VehicleWeaponSelection origin = anchor.getSelection();
         DefaultVehicleData definition = this.vehicle.computed();
         List fixedBank = VehicleFixedGunBanks.INSTANCE.bankSnapshot(origin);

         for (ResolvedVehicleWeaponSchedule resolved : expanded) {
            VehicleWeaponScheduler.ScheduleKey key = this.scheduleKey(resolved.getSelection());
            if (!this.activeTriggers.containsKey(key)) {
               this.activeTriggers.put(key, new VehicleWeaponScheduler.ActiveTrigger(resolved, intent, origin, slot, definition, fixedBank));
               String weapon = Companion.physicalWeapon$superbwarfare(key);
               VehicleWeaponScheduler.RuntimeState state = this.states.get(weapon);
               if (state == null) {
                  this.states.put(weapon, new VehicleWeaponScheduler.RuntimeState(resolved.getProfile()));
               } else if (!state.matches(resolved.getProfile())) {
                  state.retarget(resolved.getProfile());
               }
            }
         }

         return true;
      }
   }

   private final void warnRefusedBank(VehicleWeaponSelection selection, String reason) {
      ResourceLocation type = EntityType.getKey(this.vehicle.getType());
      if (refusedBanks.add(type + "/" + selection.getSeatIndex() + "/" + selection.getWeaponName() + "/" + reason)) {
         Mod.LOGGER.warn("Fixed gun bank of {} seat {} weapon {} cannot fire: {}", type, selection.getSeatIndex(), selection.getWeaponName(), reason);
      }
   }

   private final boolean isCurrent(VehicleWeaponScheduler.ActiveTrigger trigger) {
      VehicleWeaponSelection selection = trigger.getResolved().getSelection();
      LivingEntity controller = selection.getController();
      VehicleWeaponSelection origin = trigger.getOrigin();
      if (controller.isAlive()
         && controller.getVehicle() == this.vehicle
         && this.vehicle.getSeatIndex((Entity)controller) == origin.getSeatIndex()
         && this.vehicle.computed() == trigger.getDefinition()
         && Intrinsics.areEqual(this.vehicle.getGunName(selection.getSeatIndex(), selection.getWeaponIndex()), selection.getWeaponName())) {
         Integer currentIndex = switch (trigger.getSlot()) {
            case PRIMARY -> this.vehicle.getSelectedWeapon(origin.getSeatIndex());
            case SECONDARY -> this.vehicle.getSecondaryWeaponIndex(origin.getSeatIndex());
            default -> throw new NoWhenBranchMatchedException();
         };
         int bank = origin.getWeaponIndex();
         if (currentIndex != null
            && currentIndex == bank
            && Intrinsics.areEqual(this.vehicle.getGunName(origin.getSeatIndex(), origin.getWeaponIndex()), origin.getWeaponName())) {
            List var8 = trigger.getFixedBank();
            if (var8 == null) {
               return selection.getWeaponIndex() == origin.getWeaponIndex();
            } else {
               List bankx = var8;
               return Intrinsics.areEqual(VehicleFixedGunBanks.INSTANCE.bankSnapshot(origin), bankx) && bankx.contains(selection.getWeaponName())
                  ? VehicleFixedGunBanks.INSTANCE.permitsEvent(selection, trigger.getResolved().getProfile())
                  : false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private final void processTrigger(VehicleWeaponScheduler.ScheduleKey key, VehicleWeaponScheduler.ActiveTrigger trigger, int tick, Set<String> fired) {
      VehicleWeaponScheduler.RuntimeState var10000 = this.states.get(Companion.physicalWeapon$superbwarfare(key));
      if (var10000 != null) {
         VehicleWeaponScheduler.RuntimeState state = var10000;
         int var6 = trigger.getResolved().getProfile().getMaxCatchUpEvents();

         for (int var7 = 0; var7 < var6; var7++) {
            int $i$a$_repeat_VehicleWeaponScheduler$processTrigger$1 = 0;
            if (!state.canAttempt()) {
               fired.add(Companion.physicalWeapon$superbwarfare(key));
               return;
            }

            state.consumeCredit();
            ShotResult result = this.execute(trigger);
            if (!result.isAccepted()) {
               state.recordRejected(result);
               if (result.getReason() != ShotRejectionReason.NO_WEAPON) {
                  fired.add(Companion.physicalWeapon$superbwarfare(key));
               }

               return;
            }

            fired.add(Companion.physicalWeapon$superbwarfare(key));
            this.notifyAcceptedShot(trigger, result, state, key, tick);
         }
      }
   }

   private final void notifyAcceptedShot(
      VehicleWeaponScheduler.ActiveTrigger trigger,
      ShotResult result,
      VehicleWeaponScheduler.RuntimeState state,
      VehicleWeaponScheduler.ScheduleKey key,
      int tick
   ) {
      Integer exception = tick;
      this.lastAcceptedTickByWeapon.put(Companion.physicalWeapon$superbwarfare(key), exception);
      boolean scheduledSoundDue = state.recordAccepted(tick);
      VehicleWeaponScheduleSnapshot snapshot = state.snapshot(key);

      try {
         trigger.getResolved()
            .getProvider()
            .onAcceptedShot(
               trigger.getResolved().getSelection(),
               result,
               snapshot,
               scheduledSoundDue,
               trigger.getResolved().getProfile().soundPitch(snapshot.getHeatFraction())
            );
      } catch (RuntimeException var9) {
         Mod.LOGGER
            .warn(
               "Vehicle weapon schedule provider {} failed after accepted shot on entity {}", trigger.getResolved().getProviderId(), this.vehicle.getId(), var9
            );
      }
   }

   public final boolean shouldEmitNativeSound() {
      if (this.executingSchedule != null) {
         VehicleWeaponScheduleProfile var10000 = this.executingSchedule.getProfile();
         if (var10000 != null) {
            return var10000.getEmitNativeSound();
         }
      }

      return true;
   }

   @Nullable
   public final Integer executingEventRpm(@NotNull String weapon) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      ResolvedVehicleWeaponSchedule var2 = this.executingSchedule;
      if (var2 != null) {
         int $i$a$_takeIf_VehicleWeaponScheduler$executingEventRpm$1 = 0;
         ResolvedVehicleWeaponSchedule var3 = Intrinsics.areEqual(var2.getSelection().getWeaponName(), weapon) ? var2 : null;
         if (var3 != null) {
            VehicleWeaponScheduleProfile var4 = var3.getProfile();
            if (var4 != null) {
               return var4.getEventRpm();
            }
         }
      }

      return null;
   }

   public final boolean permitsDirectAttempt(@NotNull LivingEntity controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return this.executingSchedule != null || !this.hasSchedule(controller);
   }

   @Nullable
   public final VehicleWeaponScheduleSnapshot snapshot(int seatIndex, int weaponIndex) {
      String var10000 = this.vehicle.getGunName(seatIndex, weaponIndex);
      if (var10000 == null) {
         return null;
      } else {
         String name = var10000;
         VehicleWeaponScheduler.ScheduleKey key = new VehicleWeaponScheduler.ScheduleKey(seatIndex, weaponIndex, name);
         VehicleWeaponScheduler.RuntimeState var5 = this.states.get(Companion.physicalWeapon$superbwarfare(key));
         return var5 != null ? var5.snapshot(key, this.seatHolds(key)) : null;
      }
   }

   private final boolean seatHolds(VehicleWeaponScheduler.ScheduleKey key) {
      if (this.activeTriggers.containsKey(key)) {
         return true;
      } else {
         VehicleWeaponScheduler.RuntimeState var10000 = this.states.get(Companion.physicalWeapon$superbwarfare(key));
         if (var10000 == null) {
            return false;
         } else {
            VehicleWeaponScheduler.RuntimeState state = var10000;
            return Companion.heldWithinGrace$superbwarfare(this.lastSeatHoldTicks.get(key), this.vehicle.tickCount, state.releaseGraceTicks());
         }
      }
   }

   @Nullable
   public final VehicleWeaponScheduleSnapshot clientSnapshot(@NotNull String payload, int seatIndex, int weaponIndex) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      if (!Intrinsics.areEqual(payload, this.clientPayload)) {
         this.clientPayload = payload;
         this.clientSnapshots = VehicleWeaponScheduleSnapshots.decode(payload);
      }

      Iterable $this$firstOrNull$iv = this.clientSnapshots;
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (!var6.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var6.next();
         VehicleWeaponScheduleSnapshot it = (VehicleWeaponScheduleSnapshot)element$iv;
         int $i$a$_firstOrNull_VehicleWeaponScheduler$clientSnapshot$1 = 0;
         if (it.getSeatIndex() == seatIndex && it.getWeaponIndex() == weaponIndex) {
            var10000 = element$iv;
            break;
         }
      }

      return (VehicleWeaponScheduleSnapshot)var10000;
   }

   private final ShotResult execute(VehicleWeaponScheduler.ActiveTrigger trigger) {
      if (!this.isCurrent(trigger)) {
         VehicleWeaponSelection selection = trigger.getResolved().getSelection();
         VehicleWeaponShotDiagnostics.recordBoundary(
            this.vehicle,
            selection.getController(),
            selection.getWeaponName(),
            VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
            "STALE_OR_UNSUPPORTED_TRIGGER_CONTEXT"
         );
         return ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, selection.getWeaponName());
      } else {
         ResolvedVehicleWeaponSchedule previous = this.executingSchedule;
         this.executingSchedule = trigger.getResolved();

         ShotResult var8;
         try {
            VehicleWeaponTarget target = VehicleWeaponTargetValidator.INSTANCE
               .sanitize(this.vehicle, trigger.getResolved().getSelection(), trigger.getIntent().getTargetEntityUuid(), trigger.getIntent().getTargetPos());
            VehicleWeaponSelection selection = trigger.getResolved().getSelection();
            var8 = AircraftRoundConsolidation.INSTANCE
               .withRequestedWeight(trigger.getResolved().getProfile().getRoundWeight(), () -> VehicleWeaponScheduler.execute$lambda$23(selection, this, target));
         } finally {
            this.executingSchedule = previous;
         }

         return var8;
      }
   }

   private final void syncSnapshots() {
      this.snapshotBuffer.clear();
      List var10000;
      if (this.states.isEmpty()) {
         var10000 = CollectionsKt.emptyList();
      } else {
         int payload = this.vehicle.getMaxPassengers();
         ArrayList var3 = new ArrayList(payload);

         for (int weapon = 0; weapon < payload; weapon++) {
            int $i$a$_List_VehicleWeaponScheduler$syncSnapshots$lists$1 = 0;
            var3.add(this.vehicle.getWeaponIds(weapon));
         }

         var10000 = var3;
      }

      List lists = var10000;

      for (Entry var13 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)this.states.entrySet()) {
         String weapon = (String)var13.getKey();
         VehicleWeaponScheduler.RuntimeState state = (VehicleWeaponScheduler.RuntimeState)var13.getValue();
         int seat = 0;

         for (int var15 = lists.size(); seat < var15; seat++) {
            int index = ((List)lists.get(seat)).indexOf(weapon);
            if (index >= 0) {
               VehicleWeaponScheduler.ScheduleKey key = new VehicleWeaponScheduler.ScheduleKey(seat, index, weapon);
               this.snapshotBuffer.add(state.snapshot(key, this.seatHolds(key)));
            }
         }
      }

      String payload = VehicleWeaponScheduleSnapshots.encode(this.snapshotBuffer);
      if (!Intrinsics.areEqual(payload, this.lastSyncedPayload)) {
         this.lastSyncedPayload = payload;
         this.vehicle.publishWeaponScheduleSnapshots(payload);
      }
   }

   private final LivingEntity findPassenger(UUID uuid) {
      UnmodifiableIterator var10000 = this.vehicle.passengers.iterator();
      Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
      UnmodifiableIterator var2 = var10000;

      while (var2.hasNext()) {
         Entity passenger = (Entity)var2.next();
         if (passenger instanceof LivingEntity
            && Intrinsics.areEqual(((LivingEntity)passenger).getUUID(), uuid)
            && ((LivingEntity)passenger).isAlive()
            && ((LivingEntity)passenger).getVehicle() == this.vehicle) {
            return (LivingEntity)passenger;
         }
      }

      return null;
   }

   private final ResolvedVehicleWeaponSchedule resolveSecondary(LivingEntity controller) {
      int seatIndex = this.vehicle.getSeatIndex((Entity)controller);
      Integer var10000 = this.vehicle.getSecondaryWeaponIndex(seatIndex);
      if (var10000 != null) {
         int secondaryIndex = var10000;
         return VehicleWeaponScheduleProviders.INSTANCE.resolve$superbwarfare(this.vehicle, controller, secondaryIndex);
      } else {
         return null;
      }
   }

   private final VehicleWeaponScheduler.ScheduleKey scheduleKey(VehicleWeaponSelection $this$scheduleKey) {
      return new VehicleWeaponScheduler.ScheduleKey($this$scheduleKey.getSeatIndex(), $this$scheduleKey.getWeaponIndex(), $this$scheduleKey.getWeaponName());
   }

   private static final Integer triggerIntents$lambda$1(VehicleWeaponScheduler this$0, UUID uuid) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      LivingEntity var10000 = this$0.findPassenger(uuid);
      Integer var4;
      if (var10000 != null) {
         LivingEntity it = var10000;
         int $i$a$_let_VehicleWeaponScheduler$triggerIntents$1$1 = 0;
         var4 = this$0.vehicle.getSeatIndex((Entity)it);
      } else {
         var4 = null;
      }

      return var4;
   }

   private static final ResolvedVehicleWeaponSchedule triggerIntents$lambda$3(VehicleWeaponScheduler this$0, UUID uuid, VehicleWeaponSlot slot) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      Intrinsics.checkNotNullParameter(slot, "slot");
      LivingEntity var10000 = this$0.findPassenger(uuid);
      ResolvedVehicleWeaponSchedule var5;
      if (var10000 != null) {
         LivingEntity controller = var10000;
         int $i$a$_let_VehicleWeaponScheduler$triggerIntents$2$1 = 0;
         switch (slot) {
            case PRIMARY:
               var5 = VehicleWeaponScheduleProviders.INSTANCE.resolve$superbwarfare(this$0.vehicle, controller);
               break;
            case SECONDARY:
               var5 = this$0.resolveSecondary(controller);
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      } else {
         var5 = null;
      }

      return var5;
   }

   private static final boolean releaseUnlessHeld$lambda$6(String $weapon, ResolvedVehicleWeaponSchedule anchor, VehicleWeaponSlot slot) {
      Intrinsics.checkNotNullParameter($weapon, "$weapon");
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      Intrinsics.checkNotNullParameter(slot, "slot");
      List var10000 = VehicleFixedGunBanks.expand$default(VehicleFixedGunBanks.INSTANCE, anchor, slot == VehicleWeaponSlot.PRIMARY, null, 4, null);
      boolean var10;
      if (var10000 != null) {
         var $this$any$iv = var10000;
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
               ResolvedVehicleWeaponSchedule it = (ResolvedVehicleWeaponSchedule)element$iv;
               int $i$a$_any_VehicleWeaponScheduler$releaseUnlessHeld$stillHeld$1$1 = 0;
               if (Intrinsics.areEqual(it.getSelection().getWeaponName(), $weapon)) {
                  var9 = true;
                  break;
               }
            }
         }

         var10 = var9;
      } else {
         var10 = false;
      }

      return var10;
   }

   private static final boolean tick$lambda$7(VehicleWeaponScheduler this$0, String it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.vehicle.getGunData(it) == null;
   }

   private static final boolean tick$lambda$8(int $tick, VehicleWeaponScheduler this$0, Entry var2) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(var2, "<destruct>");
      Object var10000 = var2.getKey();
      Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
      VehicleWeaponScheduler.ScheduleKey key = (VehicleWeaponScheduler.ScheduleKey)var10000;
      var10000 = var2.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      Integer at = (Integer)var10000;
      return $tick - at > 40 || !Intrinsics.areEqual(this$0.vehicle.getGunName(key.getSeatIndex(), key.getWeaponIndex()), key.getWeaponName());
   }

   private static final boolean tick$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean holdsCurrentWeapon$lambda$15(
      int $seatIndex, int $weaponIndex, String $name, ResolvedVehicleWeaponSchedule anchor, VehicleWeaponSlot slot
   ) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      Intrinsics.checkNotNullParameter(slot, "slot");
      List var10000 = VehicleFixedGunBanks.expand$default(VehicleFixedGunBanks.INSTANCE, anchor, slot == VehicleWeaponSlot.PRIMARY, null, 4, null);
      boolean var12;
      if (var10000 != null) {
         var $this$any$iv = var10000;
         int $i$f$any = 0;
         boolean var11;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var11 = false;
         } else {
            Iterator var7 = $this$any$iv.iterator();

            while (true) {
               if (!var7.hasNext()) {
                  var11 = false;
                  break;
               }

               Object element$iv = var7.next();
               ResolvedVehicleWeaponSchedule it = (ResolvedVehicleWeaponSchedule)element$iv;
               int $i$a$_any_VehicleWeaponScheduler$holdsCurrentWeapon$1$1 = 0;
               if (it.getSelection().getSeatIndex() == $seatIndex
                  && it.getSelection().getWeaponIndex() == $weaponIndex
                  && Intrinsics.areEqual(it.getSelection().getWeaponName(), $name)) {
                  var11 = true;
                  break;
               }
            }
         }

         var12 = var11;
      } else {
         var12 = false;
      }

      return var12;
   }

   private static final boolean isWeaponTriggerActive$lambda$17(
      VehicleWeaponScheduler this$0, String $weaponName, ResolvedVehicleWeaponSchedule anchor, VehicleWeaponSlot slot
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($weaponName, "$weaponName");
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      Intrinsics.checkNotNullParameter(slot, "slot");
      List var10000 = VehicleFixedGunBanks.expand$default(VehicleFixedGunBanks.INSTANCE, anchor, slot == VehicleWeaponSlot.PRIMARY, null, 4, null);
      boolean var11;
      if (var10000 != null) {
         var $this$any$iv = var10000;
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
               ResolvedVehicleWeaponSchedule it = (ResolvedVehicleWeaponSchedule)element$iv;
               int $i$a$_any_VehicleWeaponScheduler$isWeaponTriggerActive$1$1 = 0;
               if (Intrinsics.areEqual(Companion.physicalWeapon$superbwarfare(this$0.scheduleKey(it.getSelection())), $weaponName)) {
                  var10 = true;
                  break;
               }
            }
         }

         var11 = var10;
      } else {
         var11 = false;
      }

      return var11;
   }

   private static final Unit refreshActiveTriggers$lambda$18(VehicleWeaponScheduler this$0, VehicleWeaponSlot $slot, UUID uuid) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($slot, "$slot");
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      LivingEntity controller = this$0.findPassenger(uuid);
      if (controller != null) {
         VehicleEntity var10000 = this$0.vehicle;
         String var10002 = this$0.vehicle.getGunName(this$0.vehicle.getSeatIndex((Entity)controller));
         if (var10002 == null) {
            var10002 = $slot == VehicleWeaponSlot.PRIMARY ? "<selected>" : "<secondary>";
         }

         VehicleWeaponShotDiagnostics.recordBoundary(
            var10000,
            controller,
            var10002,
            VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
            $slot == VehicleWeaponSlot.PRIMARY ? "NO_RESOLVED_SELECTION" : "NO_RESOLVED_SECONDARY"
         );
         VehicleWeaponShotDiagnostics.record(
            this$0.vehicle,
            controller,
            $slot == VehicleWeaponSlot.PRIMARY ? "<selected>" : "<secondary>",
            ShotResult.Companion.rejected$default(ShotResult.Companion, ShotRejectionReason.NO_WEAPON, null, 2, null)
         );
      }

      return Unit.INSTANCE;
   }

   private static final Unit activate$lambda$19(ObjectRef $refusal, String it) {
      Intrinsics.checkNotNullParameter($refusal, "$refusal");
      Intrinsics.checkNotNullParameter(it, "it");
      $refusal.element = it;
      return Unit.INSTANCE;
   }

   private static final ShotResult execute$lambda$23(VehicleWeaponSelection $selection, VehicleWeaponScheduler this$0, VehicleWeaponTarget $target) {
      Intrinsics.checkNotNullParameter($selection, "$selection");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($target, "$target");
      return $selection.getWeaponIndex() == this$0.vehicle.getSelectedWeapon($selection.getSeatIndex())
         ? this$0.vehicle.vehicleShootResult($selection.getController(), $target.getEntityUuid(), $target.getPosition())
         : this$0.vehicle.vehicleShootResult($selection.getController(), $selection.getWeaponName(), $target.getEntityUuid(), $target.getPosition());
   }

   @JvmStatic
   @NotNull
   public static final String physicalWeapon$superbwarfare(@NotNull VehicleWeaponScheduler.ScheduleKey key) {
      return Companion.physicalWeapon$superbwarfare(key);
   }

   @JvmStatic
   public static final boolean admitsSharedAttempt$superbwarfare(@NotNull Set<String> fired, @NotNull VehicleWeaponScheduler.ScheduleKey candidate) {
      return Companion.admitsSharedAttempt$superbwarfare(fired, candidate);
   }

   @JvmStatic
   public static final boolean heldWithinGrace$superbwarfare(@Nullable Integer lastHeldTick, int tick, int grace) {
      return Companion.heldWithinGrace$superbwarfare(lastHeldTick, tick, grace);
   }

   static {
      KeySetView var10000 = ConcurrentHashMap.newKeySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "newKeySet(...)");
      refusedBanks = var10000;
   }

      private static final class ActiveTrigger {
      @NotNull
      private final ResolvedVehicleWeaponSchedule resolved;
      @NotNull
      private final VehicleWeaponScheduler.TriggerIntent intent;
      @NotNull
      private final VehicleWeaponSelection origin;
      @NotNull
      private final VehicleWeaponSlot slot;
      @NotNull
      private final DefaultVehicleData definition;
      @Nullable
      private final List<String> fixedBank;

      public ActiveTrigger(
         @NotNull ResolvedVehicleWeaponSchedule resolved,
         @NotNull VehicleWeaponScheduler.TriggerIntent intent,
         @NotNull VehicleWeaponSelection origin,
         @NotNull VehicleWeaponSlot slot,
         @NotNull DefaultVehicleData definition,
         @Nullable List<String> fixedBank
      ) {
         super();
         Intrinsics.checkNotNullParameter(resolved, "resolved");
         Intrinsics.checkNotNullParameter(intent, "intent");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(slot, "slot");
         Intrinsics.checkNotNullParameter(definition, "definition");
         this.resolved = resolved;
         this.intent = intent;
         this.origin = origin;
         this.slot = slot;
         this.definition = definition;
         this.fixedBank = fixedBank;
      }

      @NotNull
      public final ResolvedVehicleWeaponSchedule getResolved() {
         return this.resolved;
      }

      @NotNull
      public final VehicleWeaponScheduler.TriggerIntent getIntent() {
         return this.intent;
      }

      @NotNull
      public final VehicleWeaponSelection getOrigin() {
         return this.origin;
      }

      @NotNull
      public final VehicleWeaponSlot getSlot() {
         return this.slot;
      }

      @NotNull
      public final DefaultVehicleData getDefinition() {
         return this.definition;
      }

      @Nullable
      public final List<String> getFixedBank() {
         return this.fixedBank;
      }

      @NotNull
      public final ResolvedVehicleWeaponSchedule component1() {
         return this.resolved;
      }

      @NotNull
      public final VehicleWeaponScheduler.TriggerIntent component2() {
         return this.intent;
      }

      @NotNull
      public final VehicleWeaponSelection component3() {
         return this.origin;
      }

      @NotNull
      public final VehicleWeaponSlot component4() {
         return this.slot;
      }

      @NotNull
      public final DefaultVehicleData component5() {
         return this.definition;
      }

      @Nullable
      public final List<String> component6() {
         return this.fixedBank;
      }

      @NotNull
      public final VehicleWeaponScheduler.ActiveTrigger copy(
         @NotNull ResolvedVehicleWeaponSchedule resolved,
         @NotNull VehicleWeaponScheduler.TriggerIntent intent,
         @NotNull VehicleWeaponSelection origin,
         @NotNull VehicleWeaponSlot slot,
         @NotNull DefaultVehicleData definition,
         @Nullable List<String> fixedBank
      ) {
         Intrinsics.checkNotNullParameter(resolved, "resolved");
         Intrinsics.checkNotNullParameter(intent, "intent");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(slot, "slot");
         Intrinsics.checkNotNullParameter(definition, "definition");
         return new VehicleWeaponScheduler.ActiveTrigger(resolved, intent, origin, slot, definition, fixedBank);
      }

      // $VF: synthetic method
      public static VehicleWeaponScheduler.ActiveTrigger copy$default(
         VehicleWeaponScheduler.ActiveTrigger var0,
         ResolvedVehicleWeaponSchedule var1,
         VehicleWeaponScheduler.TriggerIntent var2,
         VehicleWeaponSelection var3,
         VehicleWeaponSlot var4,
         DefaultVehicleData var5,
         List var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.resolved;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.intent;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.origin;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.slot;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.definition;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.fixedBank;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "ActiveTrigger(resolved="
            + this.resolved
            + ", intent="
            + this.intent
            + ", origin="
            + this.origin
            + ", slot="
            + this.slot
            + ", definition="
            + this.definition
            + ", fixedBank="
            + this.fixedBank
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.resolved.hashCode();
         result = result * 31 + this.intent.hashCode();
         result = result * 31 + this.origin.hashCode();
         result = result * 31 + this.slot.hashCode();
         result = result * 31 + this.definition.hashCode();
         return result * 31 + (this.fixedBank == null ? 0 : this.fixedBank.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponScheduler.ActiveTrigger var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.resolved, var2.resolved)) {
            return false;
         } else if (!Intrinsics.areEqual(this.intent, var2.intent)) {
            return false;
         } else if (!Intrinsics.areEqual(this.origin, var2.origin)) {
            return false;
         } else if (this.slot != var2.slot) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.definition, var2.definition) ? false : Intrinsics.areEqual(this.fixedBank, var2.fixedBank);
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final String physicalWeapon$superbwarfare(@NotNull VehicleWeaponScheduler.ScheduleKey key) {
         Intrinsics.checkNotNullParameter(key, "key");
         return key.getWeaponName();
      }

      @JvmStatic
      public final boolean admitsSharedAttempt$superbwarfare(@NotNull Set<String> fired, @NotNull VehicleWeaponScheduler.ScheduleKey candidate) {
         Intrinsics.checkNotNullParameter(fired, "fired");
         Intrinsics.checkNotNullParameter(candidate, "candidate");
         return !fired.contains(this.physicalWeapon$superbwarfare(candidate));
      }

      @JvmStatic
      public final boolean heldWithinGrace$superbwarfare(@Nullable Integer lastHeldTick, int tick, int grace) {
         return lastHeldTick != null && tick - lastHeldTick <= grace;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class RuntimeState {
      @NotNull
      private VehicleWeaponScheduleProfile profile;
      @NotNull
      private final ArrayDeque<Integer> recentProjectileTicks;
      private int lastCreditTick;
      private int lastTriggerActivityTick;
      private int bulletsSinceSound;
      private boolean firstSoundAfterPress;
      private boolean rawTriggerHeld;
      private boolean triggerHeld;
      private double shotCredits;
      private int overheatTicks;
      private long acceptedSequence;
      private boolean acceptedOnCurrentPress;
      @NotNull
      private String lastDecision;
      private int spinUpStartedAt;
      private int spinUpRemaining;

      public RuntimeState(@NotNull VehicleWeaponScheduleProfile profile) {
         super();
         Intrinsics.checkNotNullParameter(profile, "profile");
         this.profile = profile;
         this.recentProjectileTicks = new ArrayDeque<>();
         this.lastCreditTick = Integer.MIN_VALUE;
         this.lastTriggerActivityTick = Integer.MIN_VALUE;
         this.firstSoundAfterPress = true;
         this.lastDecision = "idle";
         this.spinUpStartedAt = Integer.MIN_VALUE;
         this.spinUpRemaining = this.profile.getSpinUpTicks();
      }

      public final void releaseEdge() {
         this.rawTriggerHeld = false;
         this.resetSpinUp();
         if (!this.profile.getRepeatWhileHeld()) {
            this.releaseTrigger();
            this.lastTriggerActivityTick = Integer.MIN_VALUE;
         }
      }

      public final void tick(int tick, boolean held) {
         boolean continuouslyHeld = held && this.rawTriggerHeld;
         this.rawTriggerHeld = held;
         if (held) {
            this.lastTriggerActivityTick = tick;
         }

         this.tickOverheatCooldown();
         this.trimRecentProjectileTicks(tick);
         boolean wasSpunUp = this.spinUpRemaining == 0;
         this.updateSpinUp(tick, held && this.overheatTicks <= 0);
         this.advanceShotCredits(
            tick, continuouslyHeld && this.overheatTicks <= 0 && this.spinUpRemaining == 0 && (this.profile.getSpinUpTicks() == 0 || wasSpunUp)
         );
         boolean effectiveHeld = held || this.hasRecentTriggerActivity(tick);
         if (effectiveHeld && this.overheatTicks <= 0) {
            if (!this.triggerHeld) {
               this.firstSoundAfterPress = true;
               this.acceptedOnCurrentPress = false;
               this.lastDecision = "pressed";
            }

            this.triggerHeld = true;
         } else {
            this.decayHeatAfterRelease(tick);
            this.releaseTrigger();
         }
      }

      public final boolean canAttempt() {
         if (!this.rawTriggerHeld || !this.triggerHeld) {
            this.lastDecision = "reject_idle";
            return false;
         } else if (this.spinUpRemaining > 0) {
            this.lastDecision = "reject_spin_up";
            return false;
         } else if (this.shotCredits < 1.0) {
            this.lastDecision = "reject_cooldown";
            return false;
         } else if (!this.profile.getRepeatWhileHeld() && this.acceptedOnCurrentPress) {
            this.lastDecision = "reject_semi_held";
            return false;
         } else {
            return true;
         }
      }

      public final void consumeCredit() {
         this.shotCredits = Math.max(0.0, this.shotCredits - 1.0);
         this.lastDecision = "attempt";
      }

      public final void recordRejected(@NotNull ShotResult result) {
         Intrinsics.checkNotNullParameter(result, "result");
         if (result.getReason() == ShotRejectionReason.CANNOT_SHOOT) {
            this.shotCredits = Math.min(1.0, this.shotCredits + 1.0);
         }

         String var10001 = result.getReason().name().toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10001, "toLowerCase(...)");
         this.lastDecision = "reject_" + var10001;
      }

      public final boolean recordAccepted(int tick) {
         int firstShot = this.acceptedSequence++;
         this.acceptedOnCurrentPress = true;
         boolean firstShotx = this.firstSoundAfterPress;
         this.firstSoundAfterPress = false;
         this.bulletsSinceSound = this.bulletsSinceSound + this.profile.getRoundsPerEvent();
         this.recordProjectileHeat(tick);
         if (!firstShotx && this.bulletsSinceSound < this.profile.getSoundIntervalProjectiles()) {
            return false;
         } else {
            this.bulletsSinceSound = 0;
            return true;
         }
      }

      @NotNull
      public final VehicleWeaponScheduleSnapshot snapshot(@NotNull VehicleWeaponScheduler.ScheduleKey key) {
         Intrinsics.checkNotNullParameter(key, "key");
         return this.snapshot(key, true);
      }

      @NotNull
      public final VehicleWeaponScheduleSnapshot snapshot(@NotNull VehicleWeaponScheduler.ScheduleKey key, boolean seatHolding) {
         Intrinsics.checkNotNullParameter(key, "key");
         double heat = this.heatFraction();
         boolean held = this.triggerHeld && seatHolding;
         boolean spinning = held && this.overheatTicks <= 0;
         double spinFraction = this.profile.getSpinUpTicks() == 0
            ? 1.0
            : RangesKt.coerceIn(1.0 - (double)this.spinUpRemaining / this.profile.getSpinUpTicks(), 0.0, 1.0);
         return new VehicleWeaponScheduleSnapshot(
            this.profile.getId(),
            key.getSeatIndex(),
            key.getWeaponIndex(),
            held,
            spinning ? (int)(4 * spinFraction) : -1,
            spinning ? (int)(this.profile.getBulletRpm() * spinFraction) : 0,
            this.profile.getBulletRpm(),
            this.shotCredits,
            heat,
            this.overheatTicks,
            this.acceptedSequence,
            this.lastDecision
         );
      }

      private final void advanceShotCredits(int tick, boolean allowCatchUp) {
         if (this.lastCreditTick == Integer.MIN_VALUE) {
            this.lastCreditTick = tick;
            this.shotCredits = 1.0;
         } else {
            int elapsedTicks = Math.max(0, tick - this.lastCreditTick);
            double eventsPerTick = this.profile.getEventRpm() / 1200.0;
            double accrued = this.shotCredits + elapsedTicks * eventsPerTick;
            if (!allowCatchUp) {
               this.shotCredits = Math.min(1.0, accrued);
               this.lastCreditTick = tick;
            } else {
               this.shotCredits = Math.min((double)this.profile.getMaxCatchUpEvents(), Math.floor(accrued)) + (accrued - Math.floor(accrued));
               this.lastCreditTick = tick;
            }
         }
      }

      private final void resetSpinUp() {
         this.spinUpStartedAt = Integer.MIN_VALUE;
         this.spinUpRemaining = this.profile.getSpinUpTicks();
      }

      private final void updateSpinUp(int tick, boolean held) {
         if (!held) {
            this.resetSpinUp();
         } else {
            if (this.spinUpStartedAt == Integer.MIN_VALUE || tick < this.spinUpStartedAt) {
               this.spinUpStartedAt = tick;
            }

            this.spinUpRemaining = Math.max(0, this.profile.getSpinUpTicks() - Math.max(0, tick - this.spinUpStartedAt));
         }
      }

      private final void recordProjectileHeat(int tick) {
         VehicleWeaponHeatPolicy var10000 = this.profile.getHeatPolicy();
         if (var10000 != null) {
            VehicleWeaponHeatPolicy policy = var10000;
            this.trimRecentProjectileTicks(tick);
            int var3 = this.profile.getRoundsPerEvent();

            for (int var4 = 0; var4 < var3; var4++) {
               int $i$a$_repeat_VehicleWeaponScheduler$RuntimeState$recordProjectileHeat$1 = 0;
               this.recentProjectileTicks.addLast(tick);
            }

            this.lastDecision = "accepted";
            if (this.recentProjectileTicks.size() >= policy.getProjectileLimit()) {
               this.recentProjectileTicks.clear();
               this.overheatTicks = policy.getCooldownTicks();
               this.releaseTrigger();
               this.lastDecision = "overheat";
            }
         }
      }

      private final void trimRecentProjectileTicks(int tick) {
         VehicleWeaponHeatPolicy var10000 = this.profile.getHeatPolicy();
         if (var10000 != null) {
            VehicleWeaponHeatPolicy policy = var10000;

            while (!this.recentProjectileTicks.isEmpty()) {
               Object var10001 = CollectionsKt.first(this.recentProjectileTicks);
               Intrinsics.checkNotNullExpressionValue(var10001, "first(...)");
               if (tick - ((Number)var10001).intValue() <= policy.getWindowTicks()) {
                  break;
               }

               this.recentProjectileTicks.removeFirst();
            }
         }
      }

      private final void tickOverheatCooldown() {
         if (this.overheatTicks > 0) {
            int var1 = this.overheatTicks;
            this.overheatTicks = var1 + -1;
            if (this.overheatTicks <= 0) {
               this.overheatTicks = 0;
               this.recentProjectileTicks.clear();
               this.lastTriggerActivityTick = Integer.MIN_VALUE;
               this.firstSoundAfterPress = true;
               this.lastDecision = "cooled";
            }
         }
      }

      private final void decayHeatAfterRelease(int tick) {
         VehicleWeaponHeatPolicy var10000 = this.profile.getHeatPolicy();
         if (var10000 != null) {
            VehicleWeaponHeatPolicy policy = var10000;
            if (!this.recentProjectileTicks.isEmpty() && !this.hasRecentTriggerActivity(tick)) {
               if (tick % policy.getReleaseDecayTicks() == 0) {
                  this.recentProjectileTicks.removeFirst();
               }
            }
         }
      }

      private final void releaseTrigger() {
         if (this.triggerHeld) {
            this.lastDecision = "released";
         }

         this.triggerHeld = false;
      }

      private final double heatFraction() {
         if (this.overheatTicks > 0) {
            return 1.0;
         } else {
            VehicleWeaponHeatPolicy var10000 = this.profile.getHeatPolicy();
            if (var10000 != null) {
               int limit = var10000.getProjectileLimit();
               return RangesKt.coerceIn((double)this.recentProjectileTicks.size() / limit, 0.0, 1.0);
            } else {
               return 0.0;
            }
         }
      }

      private final boolean hasRecentTriggerActivity(int tick) {
         return this.lastTriggerActivityTick != Integer.MIN_VALUE && tick - this.lastTriggerActivityTick <= this.profile.getReleaseGraceTicks();
      }

      public final boolean isStableIdle() {
         return !this.rawTriggerHeld && !this.triggerHeld && this.overheatTicks == 0 && this.recentProjectileTicks.isEmpty();
      }

      public final boolean matches(@NotNull VehicleWeaponScheduleProfile profile) {
         Intrinsics.checkNotNullParameter(profile, "profile");
         return Intrinsics.areEqual(this.profile, profile);
      }

      public final int releaseGraceTicks() {
         return this.profile.getReleaseGraceTicks();
      }

      public final void retarget(@NotNull VehicleWeaponScheduleProfile next) {
         Intrinsics.checkNotNullParameter(next, "next");
         if (!Intrinsics.areEqual(next, this.profile)) {
            this.profile = next;
            this.shotCredits = Math.min(this.shotCredits, Math.max(1.0, (double)next.getMaxCatchUpEvents()));
         }
      }
   }

      public static final class ScheduleKey {
      private final int seatIndex;
      private final int weaponIndex;
      @NotNull
      private final String weaponName;

      public ScheduleKey(int seatIndex, int weaponIndex, @NotNull String weaponName) {
         super();
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         this.seatIndex = seatIndex;
         this.weaponIndex = weaponIndex;
         this.weaponName = weaponName;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getWeaponIndex() {
         return this.weaponIndex;
      }

      @NotNull
      public final String getWeaponName() {
         return this.weaponName;
      }

      public final int component1() {
         return this.seatIndex;
      }

      public final int component2() {
         return this.weaponIndex;
      }

      @NotNull
      public final String component3() {
         return this.weaponName;
      }

      @NotNull
      public final VehicleWeaponScheduler.ScheduleKey copy(int seatIndex, int weaponIndex, @NotNull String weaponName) {
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         return new VehicleWeaponScheduler.ScheduleKey(seatIndex, weaponIndex, weaponName);
      }

      // $VF: synthetic method
      public static VehicleWeaponScheduler.ScheduleKey copy$default(
         VehicleWeaponScheduler.ScheduleKey var0, int var1, int var2, String var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.seatIndex;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.weaponIndex;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.weaponName;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "ScheduleKey(seatIndex=" + this.seatIndex + ", weaponIndex=" + this.weaponIndex + ", weaponName=" + this.weaponName + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.weaponIndex);
         return result * 31 + this.weaponName.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponScheduler.ScheduleKey var2)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else {
            return this.weaponIndex != var2.weaponIndex ? false : Intrinsics.areEqual(this.weaponName, var2.weaponName);
         }
      }
   }

      private static final class TriggerIntent {
      @Nullable
      private final UUID targetEntityUuid;
      @Nullable
      private final Vec3 targetPos;

      public TriggerIntent(@Nullable UUID targetEntityUuid, @Nullable Vec3 targetPos) {
         this.targetEntityUuid = targetEntityUuid;
         this.targetPos = targetPos;
      }

      @Nullable
      public final UUID getTargetEntityUuid() {
         return this.targetEntityUuid;
      }

      @Nullable
      public final Vec3 getTargetPos() {
         return this.targetPos;
      }

      @Nullable
      public final UUID component1() {
         return this.targetEntityUuid;
      }

      @Nullable
      public final Vec3 component2() {
         return this.targetPos;
      }

      @NotNull
      public final VehicleWeaponScheduler.TriggerIntent copy(@Nullable UUID targetEntityUuid, @Nullable Vec3 targetPos) {
         return new VehicleWeaponScheduler.TriggerIntent(targetEntityUuid, targetPos);
      }

      // $VF: synthetic method
      public static VehicleWeaponScheduler.TriggerIntent copy$default(VehicleWeaponScheduler.TriggerIntent var0, UUID var1, Vec3 var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.targetEntityUuid;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.targetPos;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "TriggerIntent(targetEntityUuid=" + this.targetEntityUuid + ", targetPos=" + this.targetPos + ")";
      }

      @Override
      public int hashCode() {
         int result = this.targetEntityUuid == null ? 0 : this.targetEntityUuid.hashCode();
         return result * 31 + (this.targetPos == null ? 0 : this.targetPos.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponScheduler.TriggerIntent var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.targetEntityUuid, var2.targetEntityUuid) ? false : Intrinsics.areEqual(this.targetPos, var2.targetPos);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleWeaponSlot.values().length];

         try {
            var0[VehicleWeaponSlot.PRIMARY.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleWeaponSlot.SECONDARY.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
