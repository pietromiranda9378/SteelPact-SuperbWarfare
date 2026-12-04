package com.atsuishio.superbwarfare.client.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponHudMetadata {
   @NotNull
   public static final VehicleWeaponHudMetadata INSTANCE = new VehicleWeaponHudMetadata();

   private VehicleWeaponHudMetadata() {
   }

   @NotNull
   public final VehicleWeaponHudKind kind(
      @Nullable PassengerWeaponStationWeaponKind stationKind,
      @Nullable ProjectileHullDamageClass hullDamageClass,
      @Nullable String projectileType,
      @Nullable WeaponSystemKind authoredKind,
      @Nullable Double caliberMm
   ) {
      if (Intrinsics.areEqual(projectileType, "superbwarfare:gun_grenade")) {
         return VehicleWeaponHudKind.GRENADE_LAUNCHER;
      } else if (authoredKind != null) {
         return switch (authoredKind) {
            case AUTOCANNON -> VehicleWeaponHudKind.AUTOCANNON;
            case TANK_CANNON -> VehicleWeaponHudKind.TANK_CANNON;
            case HMG -> VehicleWeaponHudKind.HMG;
            case LMG -> VehicleWeaponHudKind.LMG;
            case ATGM -> VehicleWeaponHudKind.ATGM;
            case UNKNOWN -> VehicleWeaponHudKind.UNKNOWN;
            default -> throw new NoWhenBranchMatchedException();
         };
      } else {
         switch (stationKind == null ? -1 : VehicleWeaponHudMetadata.WhenMappings.$EnumSwitchMapping$1[((Enum<?>)stationKind).ordinal()]) {
            case 1:
               return VehicleWeaponHudKind.HMG;
            case 2:
               return VehicleWeaponHudKind.AUTOCANNON;
            case 3:
               return VehicleWeaponHudKind.TANK_CANNON;
            default:
               if (projectileType != null) {
                  switch (projectileType.hashCode()) {
                     case -416645863:
                        if (projectileType.equals("superbwarfare:cannon_shell")) {
                           return VehicleWeaponHudKind.TANK_CANNON;
                        }
                        break;
                     case 485477716:
                        if (projectileType.equals("superbwarfare:projectile")) {
                           if (caliberMm != null) {
                              double var7 = caliberMm;
                              if (!Double.isInfinite(var7) && !Double.isNaN(var7) && !(caliberMm <= 0.0)) {
                                 return caliberMm < 12.0 ? VehicleWeaponHudKind.LMG : VehicleWeaponHudKind.HMG;
                              }
                           }

                           return VehicleWeaponHudKind.UNKNOWN;
                        }
                        break;
                     case 531073297:
                        if (projectileType.equals("superbwarfare:small_cannon_shell")) {
                           return VehicleWeaponHudKind.AUTOCANNON;
                        }
                  }
               }

               return hullDamageClass == ProjectileHullDamageClass.ATGM ? VehicleWeaponHudKind.ATGM : VehicleWeaponHudKind.UNKNOWN;
         }
      }
   }

   // $VF: synthetic method
   public static VehicleWeaponHudKind kind$default(
      VehicleWeaponHudMetadata var0,
      PassengerWeaponStationWeaponKind var1,
      ProjectileHullDamageClass var2,
      String var3,
      WeaponSystemKind var4,
      Double var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = null;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.kind(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final List<Integer> equippedIndices(@NotNull List<String> names, @NotNull Function1<? super String, Boolean> available) {
      Intrinsics.checkNotNullParameter(names, "names");
      Intrinsics.checkNotNullParameter(available, "available");
      Iterable $this$filter$iv = (Iterable)CollectionsKt.getIndices(names);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         int it = ((Number)element$iv$iv).intValue();
         int $i$a$_filter_VehicleWeaponHudMetadata$equippedIndices$1 = 0;
         if (!StringsKt.isBlank((CharSequence)names.get(it)) && (Boolean)available.invoke(names.get(it))) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return (List<Integer>)destination$iv$iv;
   }

   public final boolean supportsAmmoCycle(int selectableAmmoCount) {
      return selectableAmmoCount > 1;
   }

   public final int groupReloadTicks(@NotNull List<Pair<Integer, Integer>> feeds) {
      Intrinsics.checkNotNullParameter(feeds, "feeds");
      var $this$any$iv = feeds;
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         Iterator $i$f$filter = $this$any$iv.iterator();

         while (true) {
            if (!$i$f$filter.hasNext()) {
               var10000 = false;
               break;
            }

            Object element$iv = $i$f$filter.next();
            Pair destination$iv$iv = (Pair)element$iv;
            int $i$a$_any_VehicleWeaponHudMetadata$groupReloadTicks$1 = 0;
            int ammo = ((Number)destination$iv$iv.component1()).intValue();
            int reload = ((Number)destination$iv$iv.component2()).intValue();
            if (ammo > 0 && reload <= 0) {
               var10000 = true;
               break;
            }
         }
      }

      if (var10000) {
         return 0;
      } else {
         Iterable $this$map$iv = feeds;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            Pair it = (Pair)item$iv$iv;
            int $i$a$_map_VehicleWeaponHudMetadata$groupReloadTicks$2 = 0;
            destination$iv$iv.add(((Number)it.getSecond()).intValue());
         }

         var $this$filter$iv = (Iterable & List)destination$iv$iv;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            int it = ((Number)element$iv$iv).intValue();
            int $i$a$_filter_VehicleWeaponHudMetadata$groupReloadTicks$3 = 0;
            if (it > 0) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         Integer var27 = (Integer)CollectionsKt.minOrNull((Iterable & List)destination$iv$iv);
         return var27 != null ? var27 : 0;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[WeaponSystemKind.values().length];

         try {
            var0[WeaponSystemKind.AUTOCANNON.ordinal()] = 1;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[WeaponSystemKind.TANK_CANNON.ordinal()] = 2;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[WeaponSystemKind.HMG.ordinal()] = 3;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[WeaponSystemKind.LMG.ordinal()] = 4;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[WeaponSystemKind.ATGM.ordinal()] = 5;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[WeaponSystemKind.UNKNOWN.ordinal()] = 6;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[PassengerWeaponStationWeaponKind.values().length];

         try {
            var0[PassengerWeaponStationWeaponKind.HEAVY_MACHINE_GUN.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[PassengerWeaponStationWeaponKind.AUTOCANNON.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[PassengerWeaponStationWeaponKind.LOW_PRESSURE_CANNON.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
