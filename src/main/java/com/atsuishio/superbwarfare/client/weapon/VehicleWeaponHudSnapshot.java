package com.atsuishio.superbwarfare.client.weapon;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.api.aircraft.AircraftWeaponPresentation;
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionInput;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.ProjectileCombatData;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemMetadata;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleWeaponHudSnapshot {
   @NotNull
   public static final VehicleWeaponHudSnapshot.Companion Companion = new VehicleWeaponHudSnapshot.Companion(null);
   private final int seatIndex;
   @NotNull
   private final List<VehicleWeaponHudSystem> systems;
   @Nullable
   private final Float secondaryHoldProgress;
   @NotNull
   private final Component ammoCycleKeyLabel;

   public VehicleWeaponHudSnapshot(
      int seatIndex, @NotNull List<VehicleWeaponHudSystem> systems, @Nullable Float secondaryHoldProgress, @NotNull Component ammoCycleKeyLabel
   ) {
      super();
      Intrinsics.checkNotNullParameter(systems, "systems");
      Intrinsics.checkNotNullParameter(ammoCycleKeyLabel, "ammoCycleKeyLabel");
      this.seatIndex = seatIndex;
      this.systems = systems;
      this.secondaryHoldProgress = secondaryHoldProgress;
      this.ammoCycleKeyLabel = ammoCycleKeyLabel;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   @NotNull
   public final List<VehicleWeaponHudSystem> getSystems() {
      return this.systems;
   }

   @Nullable
   public final Float getSecondaryHoldProgress() {
      return this.secondaryHoldProgress;
   }

   @NotNull
   public final Component getAmmoCycleKeyLabel() {
      return this.ammoCycleKeyLabel;
   }

   public final int component1() {
      return this.seatIndex;
   }

   @NotNull
   public final List<VehicleWeaponHudSystem> component2() {
      return this.systems;
   }

   @Nullable
   public final Float component3() {
      return this.secondaryHoldProgress;
   }

   @NotNull
   public final Component component4() {
      return this.ammoCycleKeyLabel;
   }

   @NotNull
   public final VehicleWeaponHudSnapshot copy(
      int seatIndex, @NotNull List<VehicleWeaponHudSystem> systems, @Nullable Float secondaryHoldProgress, @NotNull Component ammoCycleKeyLabel
   ) {
      Intrinsics.checkNotNullParameter(systems, "systems");
      Intrinsics.checkNotNullParameter(ammoCycleKeyLabel, "ammoCycleKeyLabel");
      return new VehicleWeaponHudSnapshot(seatIndex, systems, secondaryHoldProgress, ammoCycleKeyLabel);
   }

   // $VF: synthetic method
   public static VehicleWeaponHudSnapshot copy$default(VehicleWeaponHudSnapshot var0, int var1, List var2, Float var3, Component var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.seatIndex;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.systems;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.secondaryHoldProgress;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.ammoCycleKeyLabel;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponHudSnapshot(seatIndex="
         + this.seatIndex
         + ", systems="
         + this.systems
         + ", secondaryHoldProgress="
         + this.secondaryHoldProgress
         + ", ammoCycleKeyLabel="
         + this.ammoCycleKeyLabel
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.seatIndex);
      result = result * 31 + this.systems.hashCode();
      result = result * 31 + (this.secondaryHoldProgress == null ? 0 : this.secondaryHoldProgress.hashCode());
      return result * 31 + this.ammoCycleKeyLabel.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponHudSnapshot var2)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (!Intrinsics.areEqual(this.systems, var2.systems)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.secondaryHoldProgress, var2.secondaryHoldProgress)
            ? false
            : Intrinsics.areEqual(this.ammoCycleKeyLabel, var2.ammoCycleKeyLabel);
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleWeaponHudSnapshot capture(@NotNull VehicleEntity vehicle, @NotNull Player player) {
      return Companion.capture(vehicle, player);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final VehicleWeaponHudSnapshot capture(@NotNull VehicleEntity vehicle, @NotNull Player player) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(player, "player");
         int seat = vehicle.getSeatIndex((Entity)player);
         if (vehicle.level().isClientSide
            && player.getVehicle() == vehicle
            && player.level() == vehicle.level()
            && player.isAlive()
            && !player.isSpectator()
            && !player.isRemoved()
            && !vehicle.isRemoved()
            && !vehicle.isWreck()
            && seat >= 0
            && vehicle.getNthEntity(seat) == player) {
            List names = vehicle.getWeaponIds(seat);
            boolean groupedAircraft = AircraftArmamentManager.definition(vehicle) != null;
            Map bankTypes = groupedAircraft && seat == 0 ? AircraftGunPodGroups.INSTANCE.pilotBankTypes(vehicle) : MapsKt.emptyMap();
            Iterable indices = bankTypes.values();
            var destination$iv = new HashSet();
            int $i$f$flatMapTo = 0;

            for (Object element$iv : indices) {
               List it = (List)element$iv;
               int $i$a$_flatMapTo_VehicleWeaponHudSnapshot$Companion$capture$twins$1 = 0;
               Iterable list$iv = CollectionsKt.drop(it, 1);
               CollectionsKt.addAll(destination$iv, list$iv);
            }

            HashSet twins = (HashSet)destination$iv;
            List indicesx = VehicleWeaponHudMetadata.INSTANCE.equippedIndices(names, _a0 -> VehicleWeaponHudSnapshot.Companion.capture$lambda$1(twins, vehicle, _a0));
            int primary = vehicle.getPrimaryWeaponIndex(seat);
            Integer secondary = vehicle.getSecondaryWeaponIndex(seat);
            PassengerWeaponStationBinding station = vehicle.computed().getPassengerWeaponStationBinding();
            ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
            String vehicleTypeId = var10000 != null ? var10000.toString() : null;
            Iterable $this$mapIndexedNotNull$iv = indicesx;
            int $i$f$mapIndexedNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapIndexedNotNullTo = 0;
            int $i$f$forEachIndexed = 0;
            int index$iv$iv$iv = 0;

            for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
               int var24 = index$iv$iv$iv++;
               if (var24 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$iv = 0;
               int index = ((Number)item$iv$iv$iv).intValue();
               int $i$a$_mapIndexedNotNull_VehicleWeaponHudSnapshot$Companion$capture$rows$1 = 0;
               String name = (String)names.get(index);
               GunData var132 = vehicle.getGunData(name);
               VehicleWeaponHudSystem var148;
               if (var132 == null) {
                  var148 = null;
               } else {
                  GunData gun = var132;
                  int displayNumber = groupedAircraft ? var24 + 1 : index + 1;
                  AircraftWeaponPresentation store = AircraftArmamentManager.weaponPresentation(vehicle, name);
                  List var133 = (List)bankTypes.get(name);
                  List var134;
                  if (var133 != null) {
                     List base = var133;
                     int $i$a$_takeIf_VehicleWeaponHudSnapshot$Companion$capture$rows$1$bank$1 = 0;
                     var134 = base.size() > 1 ? base : null;
                  } else {
                     var134 = null;
                  }

                  List bank = var134;
                  List var135 = AircraftArmamentManager.groupMembers(vehicle, name);
                  if (var135 == null) {
                     var135 = bank;
                  }

                  int var138;
                  if (var135 != null) {
                     List members = var135;
                     int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$reloadTicks$1 = 0;
                     Iterable ammo = members;
                     VehicleWeaponHudMetadata var42 = VehicleWeaponHudMetadata.INSTANCE;
                     int $i$f$mapNotNull = 0;
                     var destination$iv$ivx = new ArrayList();
                     int $i$f$mapNotNullTo = 0;
                     int $i$f$forEach = 0;

                     for (Object element$iv$iv$iv : ammo) {
                        int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                        String member = (String)element$iv$iv$iv;
                        int $i$a$_mapNotNull_VehicleWeaponHudSnapshot$Companion$capture$rows$1$reloadTicks$1$1 = 0;
                        GunData var136 = vehicle.getGunData(member);
                        Pair var137;
                        if (var136 != null) {
                           GunData it = var136;
                           int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$reloadTicks$1$1$1 = 0;
                           var137 = TuplesKt.to(it.ammo.get(), it.reload.time());
                        } else {
                           var137 = null;
                        }

                        if (var137 != null) {
                           Object it$iv$iv = var137;
                           int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                           destination$iv$ivx.add(it$iv$iv);
                        }
                     }

                     var138 = var42.groupReloadTicks((List<Pair<Integer, Integer>>)destination$iv$ivx);
                  } else {
                     var138 = RangesKt.coerceAtLeast(gun.reload.time(), 0);
                  }

                  int reloadTicks = var138;
                  if (store != null) {
                     MutableComponent var155 = Component.literal(store.getName());
                     Intrinsics.checkNotNullExpressionValue(var155, "literal(...)");
                     var148 = new VehicleWeaponHudSystem(
                        index,
                        name,
                        (Component)var155,
                        VehicleWeaponHudKind.UNKNOWN,
                        AircraftGunPodGroups.INSTANCE.isAlias(name)
                           ? HighRateAmmoHud.vehicle$default(HighRateAmmoHud.INSTANCE, vehicle, player, gun, store.getAmmo(), null, reloadTicks > 0, 16, null)
                           : store.getAmmo(),
                        null,
                        false,
                        index == primary,
                        secondary != null && index == secondary,
                        false,
                        reloadTicks,
                        store.getCategory(),
                        displayNumber,
                        store.getGuidance(),
                        0,
                        16384,
                        null
                     );
                  } else {
                     Object var140 = null;
                     Object var143 = null;
                     int var147 = 0;
                     Object var146 = null;
                     NominalBallisticsDescriptor nominal;
                     DefaultGunData base;
                     label260: {
                        base = gun.getDefault();
                        nominal = base.getNominalBallistics();
                        if (nominal != null) {
                           String var139 = nominal.getProjectileProfile();
                           if (var139 != null) {
                              String it = var139;
                              int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$combat$1 = 0;
                              DefaultProjectileProfile var141 = CustomData.PROJECTILE_PROFILE.get(it);
                              var140 = var141 != null ? var141.getCombat() : null;
                              break label260;
                           }
                        }

                        var140 = null;
                     }

                     ProjectileCombatData combat;
                     String var152;
                     label255: {
                        combat = ((ProjectileCombatData)var140);
                        if (combat != null) {
                           ResourceLocation var10003 = combat.getWeaponId();
                           if (var10003 != null) {
                              var152 = var10003.toString();
                              break label255;
                           }
                        }

                        var152 = null;
                     }

                     WeaponSystemKind authoredKind;
                     label250: {
                        authoredKind = WeaponSystemMetadata.Companion
                           .resolve(vehicleTypeId, name, var152, _a0 -> VehicleWeaponHudSnapshot.Companion.capture$lambda$15$lambda$7((String)_a0));
                        if (station != null) {
                           int $i$a$_takeIf_VehicleWeaponHudSnapshot$Companion$capture$rows$1$stationKind$1 = 0;
                           PassengerWeaponStationBinding var142 = station.containsWeapon(name) ? station : null;
                           if (var142 != null) {
                              var143 = var142.getWeaponKind();
                              break label250;
                           }
                        }

                        var143 = null;
                     }

                     PassengerWeaponStationWeaponKind stationKind;
                     label244: {
                        stationKind = ((PassengerWeaponStationWeaponKind)var143);
                        if (bank != null) {
                           int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$ammo$1 = 0;
                           Iterable var112 = bank;
                           VehicleWeaponHudAmmo.Companion it = VehicleWeaponHudAmmo.Companion;
                           int $i$f$mapNotNull = 0;
                           var destination$iv$ivx = new ArrayList();
                           int $i$f$mapNotNullTo = 0;
                           int $i$f$forEach = 0;

                           for (Object element$iv$iv$iv : var112) {
                              int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$ivx = 0;
                              String itx = (String)element$iv$iv$iv;
                              int $i$a$_mapNotNull_VehicleWeaponHudSnapshot$Companion$capture$rows$1$ammo$1$1 = 0;
                              GunData var144 = vehicle.getGunData(itx);
                              VehicleWeaponHudAmmo var145;
                              if (var144 != null) {
                                 GunData p0 = var144;
                                 int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$ammo$1$1$1 = 0;
                                 var145 = capture$lambda$15$ammoOf(p0);
                              } else {
                                 var145 = null;
                              }

                              if (var145 != null) {
                                 Object it$iv$iv = var145;
                                 int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                                 destination$iv$ivx.add(it$iv$iv);
                              }
                           }

                           var146 = it.combined((List<VehicleWeaponHudAmmo>)destination$iv$ivx);
                           if (var146 != null) {
                              break label244;
                           }
                        }

                        var146 = capture$lambda$15$ammoOf(gun);
                     }

                     VehicleWeaponHudAmmo ammo;
                     MutableComponent var150;
                     String var10001;
                     label233: {
                        ammo = ((VehicleWeaponHudAmmo)var146);
                        var147 = index;
                        var10001 = name;
                        String var10002 = base.getName();
                        if (var10002 != null) {
                           String var109 = var10002;
                           int $i$a$_takeIf_VehicleWeaponHudSnapshot$Companion$capture$rows$1$1 = 0;
                           boolean var67 = !StringsKt.isBlank(var109);
                           var147 = index;
                           var10001 = name;
                           String var149 = var67 ? var109 : null;
                           if ((var67 ? var109 : null) != null) {
                              String var114 = var149;
                              int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$2 = 0;
                              Object[] var117 = new Object[]{""};
                              MutableComponent var126 = Component.translatable(var114, var117);
                              var147 = index;
                              var10001 = name;
                              var150 = var126;
                              if (var126 != null) {
                                 break label233;
                              }
                           }
                        }

                        var150 = Component.literal(name);
                     }

                     MutableComponent var105 = var150;
                     Intrinsics.checkNotNull(var105);
                     Component var151 = (Component)var105;
                     VehicleWeaponHudKind var153 = VehicleWeaponHudMetadata.INSTANCE
                        .kind(
                           stationKind,
                           combat != null ? combat.getHullDamageClass() : null,
                           nominal != null ? nominal.getProjectileType() : null,
                           authoredKind,
                           combat != null ? combat.getCaliberMm() : null
                        );
                     Integer var10004 = ammo.getLoaded();
                     if (var10004 != null) {
                        int var106 = var10004.intValue();
                        VehicleWeaponHudKind var68 = var153;
                        Component var127 = var151;
                        String var65 = var10001;
                        int var66 = var147;
                        int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$3 = 0;
                        Integer var69 = gun.useBackpackAmmo() ? var106 : HighRateAmmoHud.INSTANCE.vehicle(vehicle, player, gun, var106, bank, reloadTicks > 0);
                        var147 = var66;
                        var10001 = var65;
                        var151 = var127;
                        var153 = var68;
                        var10004 = var69;
                     } else {
                        var10004 = null;
                     }

                     Integer var10005 = ammo.getReserve();
                     if (var10005 != null) {
                        int var107 = var10005.intValue();
                        Integer var130 = var10004;
                        VehicleWeaponHudKind var129 = var153;
                        Component var128 = var151;
                        String var124 = var10001;
                        int var125 = var147;
                        int $i$a$_let_VehicleWeaponHudSnapshot$Companion$capture$rows$1$4 = 0;
                        Integer var70 = gun.useBackpackAmmo() ? HighRateAmmoHud.INSTANCE.vehicle(vehicle, player, gun, var107, bank, reloadTicks > 0) : var107;
                        var147 = var125;
                        var10001 = var124;
                        var151 = var128;
                        var153 = var129;
                        var10004 = var130;
                        var10005 = var70;
                     } else {
                        var10005 = null;
                     }

                     boolean var10006 = ammo.getInfinite();
                     boolean var10007 = index == primary;
                     boolean var10008 = secondary != null && index == secondary;
                     boolean var10009 = VehicleWeaponHudMetadata.INSTANCE.supportsAmmoCycle(gun.get(GunProp.AMMO_CONSUMER).size());
                     int var10014 = bank != null ? bank.size() : 1;
                     Object var73 = null;
                     short var74 = 10240;
                     int var75 = var10014;
                     Object var76 = null;
                     Object var78 = null;
                     boolean var80 = var10009;
                     boolean var81 = var10008;
                     boolean var82 = var10007;
                     boolean var83 = var10006;
                     Integer var84 = var10005;
                     Integer var85 = var10004;
                     VehicleWeaponHudKind var86 = var153;
                     Component var87 = var151;
                     String var88 = var10001;
                     int var89 = var147;
                     var148 = new VehicleWeaponHudSystem(
                        var89,
                        var88,
                        var87,
                        var86,
                        var85,
                        var84,
                        var83,
                        var82,
                        var81,
                        var80,
                        reloadTicks,
                        (String)var78,
                        displayNumber,
                        (String)var76,
                        var75,
                        var74,
                        (DefaultConstructorMarker)var73
                     );
                  }
               }

               if (var148 != null) {
                  Object it$iv$iv = var148;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List rows = (List)destination$iv$iv;
            Float var157 = VehicleWeaponSelectionInput.holdProgress(vehicle, player);
            MutableComponent var160 = ModKeyMappings.VEHICLE_CYCLE_AMMO.getTranslatedKeyMessage().copy();
            Intrinsics.checkNotNullExpressionValue(var160, "copy(...)");
            return new VehicleWeaponHudSnapshot(seat, rows, var157, (Component)var160);
         } else {
            return null;
         }
      }

      private static final boolean capture$lambda$1(HashSet $twins, VehicleEntity $vehicle, String name) {
         Intrinsics.checkNotNullParameter($twins, "$twins");
         Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
         Intrinsics.checkNotNullParameter(name, "name");
         return !$twins.contains(name) && $vehicle.getGunData(name) != null && AircraftArmamentManager.selectableWeapon($vehicle, name);
      }

      private static final WeaponSystemMetadata capture$lambda$15$lambda$7(String it) {
         Intrinsics.checkNotNullParameter(it, "it");
         return CustomData.WEAPON_SYSTEM_METADATA.get(it);
      }

      private static final VehicleWeaponHudAmmo capture$lambda$15$ammoOf(GunData feed) {
         return VehicleWeaponHudAmmo.Companion
            .from(
               feed.get(GunProp.MAGAZINE).intValue(),
               feed.ammo.get(),
               feed.backupAmmoCount.get(),
               GunData.selectedAmmoConsumer$default(feed, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.INFINITE
            );
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
