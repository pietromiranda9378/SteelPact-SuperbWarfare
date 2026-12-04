package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class GunShotPairing {
   @NotNull
   public static final GunShotPairing INSTANCE = new GunShotPairing();
   @NotNull
   private static final WeakHashMap<ServerLevel, LeadWindow<GunShotPairing.Stream>> worlds = new WeakHashMap<>();
   @NotNull
   private static final ThreadLocal<GunShotPairing.ScheduledRate> current = new ThreadLocal<>();
   @NotNull
   private static final WeakHashMap<ServerPlayer, GunShotPairing.Spin> heldSpin = new WeakHashMap<>();

   private GunShotPairing() {
   }

   public final <T> T withScheduledRate(@NotNull ShootParameters parameters, @Nullable Integer eventRpm, @NotNull Function0<? extends T> action) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Intrinsics.checkNotNullParameter(action, "action");
      if (eventRpm == null) {
         return (T)action.invoke();
      } else {
         GunShotPairing.ScheduledRate previous = current.get();
         current.set(new GunShotPairing.ScheduledRate(parameters, eventRpm));

         Object var5;
         try {
            var5 = action.invoke();
         } finally {
            if (previous == null) {
               current.remove();
            } else {
               current.set(previous);
            }
         }

         return (T)var5;
      }
   }

   private final ServerPlayer hand(ShootParameters parameters) {
      Entity var2 = parameters.shooter;
      ServerPlayer var10000 = var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null;
      if ((var2 instanceof ServerPlayer ? (ServerPlayer)var2 : null) != null) {
         ServerPlayer var5 = var10000;
         int $i$a$_takeIf_GunShotPairing$hand$1 = 0;
         var10000 = var5 == parameters.ammoSupplier && var5.getMainHandItem() == parameters.data.stack ? var5 : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private final int bonus(ServerPlayer player, GunData data) {
      GunShotPairing.Spin var3 = heldSpin.get(player);
      if (var3 != null) {
         int $i$a$_takeIf_GunShotPairing$bonus$1 = 0;
         GunShotPairing.Spin var4 = var3.getStack() == data.stack && var3.getMode() == data.selectedFireMode.get() ? var3 : null;
         if (var4 != null) {
            return var4.getBonus();
         }
      }

      return 0;
   }

   private final long rate(ShootParameters parameters) {
      GunShotPairing.ScheduledRate data = current.get();
      if (data != null) {
         int $i$a$_takeIf_GunShotPairing$rate$1 = 0;
         GunShotPairing.ScheduledRate player = data.getParameters() == parameters ? data : null;
         if (player != null) {
            $i$a$_takeIf_GunShotPairing$rate$1 = 0;
            return player.getEventRpm();
         }
      }

      GunData datax = parameters.data;
      ServerPlayer player = this.hand(parameters);
      return (long)datax.get(GunProp.RPM).intValue() + (player == null ? 0 : this.bonus(player, datax));
   }

   public final int nextHandheldBonus(int previous, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      int value = 0;
      value = previous;

      for (Perk.Type type : Perk.Type.getEntries()) {
         Iterator var6 = data.perk.getInstances(type).iterator();
         Comparable var10000;
         if (!var6.hasNext()) {
            var10000 = null;
         } else {
            PerkInstance it = (PerkInstance)var6.next();
            int $i$a$_maxOfOrNull_GunShotPairing$nextHandheldBonus$1 = 0;
            Comparable var11 = it.perk().getModifiedCustomRPM(value, data, it);

            while (var6.hasNext()) {
               PerkInstance itx = (PerkInstance)var6.next();
               int $i$a$_maxOfOrNull_GunShotPairing$nextHandheldBonus$1x = 0;
               Comparable var13 = itx.perk().getModifiedCustomRPM(value, data, itx);
               if (var11.compareTo(var13) < 0) {
                  var11 = var13;
               }
            }

            var10000 = var11;
         }

         value = (Integer)var10000 != null ? (Integer)var10000 : value;
      }

      return data.stack.is((Item)ModItems.DEVOTION.get()) ? RangesKt.coerceAtMost(value + 15, 500) : value;
   }

   public final void accepted(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      ServerPlayer var10000 = this.hand(parameters);
      if (var10000 != null) {
         ServerPlayer player = var10000;
         GunData data = parameters.data;
         int next = this.nextHandheldBonus(this.bonus(player, data), data);
         if (next != 0) {
            heldSpin.put(player, new GunShotPairing.Spin(data.stack, data.selectedFireMode.get(), next));
         } else {
            heldSpin.remove(player);
         }
      }
   }

   public final void release(@NotNull ServerPlayer player) {
      Intrinsics.checkNotNullParameter(player, "player");
      heldSpin.remove(player);
   }

   public final void checkReload(@NotNull ServerPlayer player, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(data, "data");
      GunShotPairing.Spin var10000 = heldSpin.get(player);
      if ((var10000 != null ? var10000.getStack() : null) == data.stack && (data.reload.normal() || data.reload.empty())) {
         this.release(player);
      }
   }

   public final int groupSize(long rpm) {
      return rpm <= 1800L ? 1 : (int)(rpm / 900L);
   }

   public final int groupSize(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      return this.groupSize(this.rate(parameters));
   }

   @NotNull
   public final GunShotPairing.Stream stream(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      GunData data = parameters.data;
      VehicleEntity var10000;
      if (data.item instanceof VehicleGun) {
         Entity name = parameters.ammoSupplier;
         var10000 = name instanceof VehicleEntity ? (VehicleEntity)name : null;
      } else {
         var10000 = null;
      }

      VehicleEntity mounted = var10000;
      String var7 = data.vehicleWeaponIdentity;
      if (data.vehicleWeaponIdentity == null) {
         var7 = parameters.frameReference() != null ? parameters.frameReference().getWeaponName() : null;
      }

      String name = var7;
      Object physicalGun = mounted != null && name != null ? mounted.getUUID() : data.stack;
      Intrinsics.checkNotNull(physicalGun);
      return new GunShotPairing.Stream(
         physicalGun, mounted != null ? name : null, parameters.shooter != null ? parameters.shooter.getUUID() : null, data.selectedFireMode.get()
      );
   }

   @NotNull
   public final LeadWindow<GunShotPairing.Stream> window(@NotNull ServerLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Map $this$getOrPut$iv = worlds;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(level);
      Object var10000;
      if (value$iv == null) {
         int $i$a$_getOrPut_GunShotPairing$window$1 = 0;
         Object answer$iv = new LeadWindow();
         $this$getOrPut$iv.put(level, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      Object var6 = var10000;
      LeadWindow it = (LeadWindow)var6;
      int $i$a$_also_GunShotPairing$window$2 = 0;
      it.advance(level.getGameTime());
      return (LeadWindow<GunShotPairing.Stream>)var6;
   }

   public final void closeIfOpen(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      LeadWindow var10000 = worlds.get(parameters.level);
      if (var10000 != null) {
         var10000.remember(this.stream(parameters), null);
      }
   }

   @JvmStatic
   @SubscribeEvent
   public static final void tick(@NotNull LevelTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Level var3 = event.level;
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         if (event.phase == Phase.END) {
            LeadWindow var4 = worlds.get(level);
            if (var4 != null) {
               LeadWindow window = var4;
               window.advance(level.getGameTime());
               if (window.getEmpty()) {
                  worlds.remove(level);
               }
            }
         }
      }
   }

   @JvmStatic
   @SubscribeEvent
   public static final void unload(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LevelAccessor var1 = event.getLevel();
      ServerLevel var10000 = var1 instanceof ServerLevel ? (ServerLevel)var1 : null;
      if ((var1 instanceof ServerLevel ? (ServerLevel)var1 : null) != null) {
         ServerLevel var5 = var10000;
         WeakHashMap var2 = worlds;
         int $i$a$_let_GunShotPairing$unload$1 = 0;
         LeadWindow var6 = (LeadWindow)var2.remove(var5);
      }
   }

      private static final class ScheduledRate {
      @NotNull
      private final ShootParameters parameters;
      private final int eventRpm;

      public ScheduledRate(@NotNull ShootParameters parameters, int eventRpm) {
         super();
         Intrinsics.checkNotNullParameter(parameters, "parameters");
         this.parameters = parameters;
         this.eventRpm = eventRpm;
      }

      @NotNull
      public final ShootParameters getParameters() {
         return this.parameters;
      }

      public final int getEventRpm() {
         return this.eventRpm;
      }

      @NotNull
      public final ShootParameters component1() {
         return this.parameters;
      }

      public final int component2() {
         return this.eventRpm;
      }

      @NotNull
      public final GunShotPairing.ScheduledRate copy(@NotNull ShootParameters parameters, int eventRpm) {
         Intrinsics.checkNotNullParameter(parameters, "parameters");
         return new GunShotPairing.ScheduledRate(parameters, eventRpm);
      }

      // $VF: synthetic method
      public static GunShotPairing.ScheduledRate copy$default(GunShotPairing.ScheduledRate var0, ShootParameters var1, int var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.parameters;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.eventRpm;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ScheduledRate(parameters=" + this.parameters + ", eventRpm=" + this.eventRpm + ")";
      }

      @Override
      public int hashCode() {
         int result = this.parameters.hashCode();
         return result * 31 + Integer.hashCode(this.eventRpm);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunShotPairing.ScheduledRate var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.parameters, var2.parameters) ? false : this.eventRpm == var2.eventRpm;
         }
      }
   }

      private static final class Spin {
      @NotNull
      private final ItemStack stack;
      private final int mode;
      private final int bonus;

      public Spin(@NotNull ItemStack stack, int mode, int bonus) {
         super();
         Intrinsics.checkNotNullParameter(stack, "stack");
         this.stack = stack;
         this.mode = mode;
         this.bonus = bonus;
      }

      @NotNull
      public final ItemStack getStack() {
         return this.stack;
      }

      public final int getMode() {
         return this.mode;
      }

      public final int getBonus() {
         return this.bonus;
      }

      @NotNull
      public final ItemStack component1() {
         return this.stack;
      }

      public final int component2() {
         return this.mode;
      }

      public final int component3() {
         return this.bonus;
      }

      @NotNull
      public final GunShotPairing.Spin copy(@NotNull ItemStack stack, int mode, int bonus) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         return new GunShotPairing.Spin(stack, mode, bonus);
      }

      // $VF: synthetic method
      public static GunShotPairing.Spin copy$default(GunShotPairing.Spin var0, ItemStack var1, int var2, int var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.stack;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.mode;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.bonus;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Spin(stack=" + this.stack + ", mode=" + this.mode + ", bonus=" + this.bonus + ")";
      }

      @Override
      public int hashCode() {
         int result = this.stack.hashCode();
         result = result * 31 + Integer.hashCode(this.mode);
         return result * 31 + Integer.hashCode(this.bonus);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunShotPairing.Spin var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stack, var2.stack)) {
            return false;
         } else {
            return this.mode != var2.mode ? false : this.bonus == var2.bonus;
         }
      }
   }

      public static final class Stream {
      @NotNull
      private final Object gun;
      @Nullable
      private final String station;
      @Nullable
      private final UUID controller;
      private final int mode;

      public Stream(@NotNull Object gun, @Nullable String station, @Nullable UUID controller, int mode) {
         super();
         Intrinsics.checkNotNullParameter(gun, "gun");
         this.gun = gun;
         this.station = station;
         this.controller = controller;
         this.mode = mode;
      }

      @NotNull
      public final Object getGun() {
         return this.gun;
      }

      @Nullable
      public final String getStation() {
         return this.station;
      }

      @Nullable
      public final UUID getController() {
         return this.controller;
      }

      public final int getMode() {
         return this.mode;
      }

      @NotNull
      public final Object component1() {
         return this.gun;
      }

      @Nullable
      public final String component2() {
         return this.station;
      }

      @Nullable
      public final UUID component3() {
         return this.controller;
      }

      public final int component4() {
         return this.mode;
      }

      @NotNull
      public final GunShotPairing.Stream copy(@NotNull Object gun, @Nullable String station, @Nullable UUID controller, int mode) {
         Intrinsics.checkNotNullParameter(gun, "gun");
         return new GunShotPairing.Stream(gun, station, controller, mode);
      }

      // $VF: synthetic method
      public static GunShotPairing.Stream copy$default(GunShotPairing.Stream var0, Object var1, String var2, UUID var3, int var4, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.gun;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.station;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.controller;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.mode;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Stream(gun=" + this.gun + ", station=" + this.station + ", controller=" + this.controller + ", mode=" + this.mode + ")";
      }

      @Override
      public int hashCode() {
         int result = this.gun.hashCode();
         result = result * 31 + (this.station == null ? 0 : this.station.hashCode());
         result = result * 31 + (this.controller == null ? 0 : this.controller.hashCode());
         return result * 31 + Integer.hashCode(this.mode);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunShotPairing.Stream var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.gun, var2.gun)) {
            return false;
         } else if (!Intrinsics.areEqual(this.station, var2.station)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.controller, var2.controller) ? false : this.mode == var2.mode;
         }
      }
   }
}
