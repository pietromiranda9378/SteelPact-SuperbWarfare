package com.atsuishio.superbwarfare.client.weapon;

import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.api.vehicle.weapon.ResolvedVehicleWeaponSchedule;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleProfile;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleProviders;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.GunsTool;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class HighRateAmmoHud {
   @NotNull
   public static final HighRateAmmoHud INSTANCE = new HighRateAmmoHud();
   @NotNull
   private static final HashMap<HighRateAmmoHud.Channel, HighRateAmmoCountdown> entries = new HashMap<>();
   @Nullable
   private static Player pilot;
   @Nullable
   private static Entity mount;
   private static int seat = -1;
   private static int hotbar = -1;
   private static int primary = -1;
   private static int secondary = -1;
   private static long frame = System.nanoTime();

   private HighRateAmmoHud() {
   }

   @SubscribeEvent
   @JvmStatic
   public static final void renderStart(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         frame = System.nanoTime();
         if (!entries.isEmpty()) {
            INSTANCE.syncContext();
         }
      }
   }

   private final void syncContext() {
      LocalPlayer player;
      Entity riding;
      VehicleEntity vehicle;
      int index;
      int var8;
      label55: {
         player = Minecraft.getInstance().player;
         riding = player != null ? player.getVehicle() : null;
         vehicle = riding instanceof VehicleEntity ? (VehicleEntity)riding : null;
         index = vehicle != null ? vehicle.getSeatIndex((Entity)player) : -1;
         if (player != null) {
            Inventory var10000 = player.getInventory();
            if (var10000 != null) {
               var8 = var10000.selected;
               break label55;
            }
         }

         var8 = -1;
      }

      int slot = var8;
      if (index >= 0) {
         Intrinsics.checkNotNull(vehicle);
         var8 = vehicle.getPrimaryWeaponIndex(index);
      } else {
         var8 = -1;
      }

      int first = var8;
      if (index >= 0) {
         Intrinsics.checkNotNull(vehicle);
         Integer var10 = vehicle.getSecondaryWeaponIndex(index);
         var8 = var10 != null ? var10 : -1;
      } else {
         var8 = -1;
      }

      int second = var8;
      if (player != pilot || riding != mount || index != seat || slot != hotbar || first != primary || second != secondary) {
         entries.clear();
         pilot = (Player)player;
         mount = riding;
         seat = index;
         hotbar = slot;
         primary = first;
         secondary = second;
      }
   }

   private final int read(HighRateAmmoHud.Channel channel, Object id, GunData gun, int raw, boolean reset, Function0<Long> rate) {
      if (entries.isEmpty()) {
         this.syncContext();
      }

      Map $this$getOrPut$iv = entries;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(channel);
      Object var10000;
      if (value$iv == null) {
         int $i$a$_getOrPut_HighRateAmmoHud$read$digits$1 = 0;
         Object answer$iv = new HighRateAmmoCountdown();
         $this$getOrPut$iv.put(channel, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      HighRateAmmoCountdown digits = (HighRateAmmoCountdown)var10000;
      return digits.readFeed(id, gun.selectedFireMode.get(), gun.selectedAmmoType.get(), raw, frame, reset, rate);
   }

   public final int hand(@NotNull GunData data, int raw) {
      Intrinsics.checkNotNullParameter(data, "data");
      UUID var10000 = GunsTool.INSTANCE.getGunUUID(data.stack);
      if (var10000 == null) {
         return raw;
      } else {
         UUID id = var10000;
         return this.read(new HighRateAmmoHud.Channel(null, null, data.useBackpackAmmo()), id, data, raw, data.reloading(), () -> HighRateAmmoHud.hand$lambda$0(data));
      }
   }

   public final long handRate(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return (long)data.get(GunProp.RPM).intValue() + ClientEventHandler.customRpm;
   }

   public final int selected(@NotNull VehicleEntity vehicle, @Nullable Player player) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GunData var10000 = vehicle.getGunData((Entity)player);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gun = var10000;
         int raw = vehicle.getAmmo(gun);
         return player == null ? raw : vehicle$default(this, vehicle, player, gun, raw, null, false, 48, null);
      }
   }

   public final int vehicle(
      @NotNull VehicleEntity vehicle, @NotNull Player player, @NotNull GunData gun, int raw, @Nullable List<String> group, boolean reloading
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(gun, "gun");
      if (gun.vehicleWeaponIdentity == null) {
         return raw;
      } else {
         String name = gun.vehicleWeaponIdentity;
         if (GunData.selectedAmmoConsumer$default(gun, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.ENERGY) {
            return raw;
         } else {
            List var10000 = group;
            if (group == null) {
               var10000 = AircraftGunPodGroups.INSTANCE.isAlias(name) ? AircraftGunPodGroups.INSTANCE.members(vehicle, name) : null;
            }

            List members = var10000;
            HighRateAmmoHud.Channel channel = new HighRateAmmoHud.Channel(name, members, gun.useBackpackAmmo());
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            return this.read(channel, var10002, gun, raw, reloading, () -> HighRateAmmoHud.vehicle$lambda$1(vehicle, player, members, name, gun));
         }
      }
   }

   // $VF: synthetic method
   public static int vehicle$default(
      HighRateAmmoHud var0, VehicleEntity var1, Player var2, GunData var3, int var4, List var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 16) != 0) {
         var5 = null;
      }

      if ((var7 & 32) != 0) {
         var6 = var3.reloading();
      }

      return var0.vehicle(var1, var2, var3, var4, var5, var6);
   }

   private static final long hand$lambda$0(GunData $data) {
      Intrinsics.checkNotNullParameter($data, "$data");
      return HighRateAmmoCountdown.Companion.debitRate(INSTANCE.handRate($data), $data.get(GunProp.AMMO_COST_PER_SHOOT).intValue());
   }

   private static final long vehicle$lambda$1$rate(List<String> names, VehicleEntity $vehicle, Player $player, String member) {
      int index = names.indexOf(member);
      VehicleWeaponScheduleProfile var6;
      if (index >= 0) {
         ResolvedVehicleWeaponSchedule var10000 = VehicleWeaponScheduleProviders.INSTANCE.resolve$superbwarfare($vehicle, (LivingEntity)$player, index);
         var6 = var10000 != null ? var10000.getProfile() : null;
      } else {
         var6 = null;
      }

      VehicleWeaponScheduleProfile profile = var6;
      long var7;
      if (profile != null) {
         var7 = profile.getEventRpm();
      } else {
         GunData var8 = $vehicle.getGunData(member);
         var7 = var8 != null ? var8.get(GunProp.RPM).intValue() : 0L;
      }

      return var7;
   }

   private static final long vehicle$lambda$1(VehicleEntity $vehicle, Player $player, List $members, String $name, GunData $gun) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter($gun, "$gun");
      List names = $vehicle.getWeaponIds($vehicle.getSeatIndex((Entity)$player));
      long var10000;
      if ($members == null) {
         var10000 = HighRateAmmoCountdown.Companion
            .debitRate(vehicle$lambda$1$rate(names, $vehicle, $player, $name), $gun.get(GunProp.AMMO_COST_PER_SHOOT).intValue());
      } else {
         long total = 0L;
         boolean highRate = false;

         for (String member : (java.lang.Iterable<String>)($members)) {
            long rpm = vehicle$lambda$1$rate(names, $vehicle, $player, member);
            if (rpm > 1800L) {
               highRate = true;
            }

            GunData var14 = $vehicle.getGunData(member);
            int cost = var14 != null ? var14.get(GunProp.AMMO_COST_PER_SHOOT).intValue() : 0;
            total += HighRateAmmoCountdown.Companion.unitsPerMinute(rpm, cost);
         }

         var10000 = highRate ? total : 0L;
      }

      return var10000;
   }

      private static final class Channel {
      @Nullable
      private final String weapon;
      @Nullable
      private final List<String> group;
      private final boolean reserve;

      public Channel(@Nullable String weapon, @Nullable List<String> group, boolean reserve) {
         this.weapon = weapon;
         this.group = group;
         this.reserve = reserve;
      }

      @Nullable
      public final String getWeapon() {
         return this.weapon;
      }

      @Nullable
      public final List<String> getGroup() {
         return this.group;
      }

      public final boolean getReserve() {
         return this.reserve;
      }

      @Nullable
      public final String component1() {
         return this.weapon;
      }

      @Nullable
      public final List<String> component2() {
         return this.group;
      }

      public final boolean component3() {
         return this.reserve;
      }

      @NotNull
      public final HighRateAmmoHud.Channel copy(@Nullable String weapon, @Nullable List<String> group, boolean reserve) {
         return new HighRateAmmoHud.Channel(weapon, group, reserve);
      }

      // $VF: synthetic method
      public static HighRateAmmoHud.Channel copy$default(HighRateAmmoHud.Channel var0, String var1, List var2, boolean var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.weapon;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.group;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.reserve;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Channel(weapon=" + this.weapon + ", group=" + this.group + ", reserve=" + this.reserve + ")";
      }

      @Override
      public int hashCode() {
         int result = this.weapon == null ? 0 : this.weapon.hashCode();
         result = result * 31 + (this.group == null ? 0 : this.group.hashCode());
         return result * 31 + Boolean.hashCode(this.reserve);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HighRateAmmoHud.Channel var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.weapon, var2.weapon)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.group, var2.group) ? false : this.reserve == var2.reserve;
         }
      }
   }
}
