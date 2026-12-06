package com.atsuishio.superbwarfare.client.aircraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutHotbar {
   @NotNull
   public static final AircraftLoadoutHotbar INSTANCE = new AircraftLoadoutHotbar();
   public static final int SLOT_SIZE = 18;
   public static final int FRAME_PAD = 3;
   public static final int BAR_HEIGHT = 24;
   public static final int BAY_DIVIDER_WIDTH = 6;
   public static final int BOTTOM_MARGIN = 20;
   public static final int HOTBAR_TOP_FROM_BOTTOM = 44;
   public static final int PAGING_ARROW_WIDTH = 14;
   public static final int PAGING_ARROW_GAP = 3;
   public static final double CENTERLINE_EPSILON = 0.15;
   @NotNull
   private static final Set<String> SINGLE_ITEM_CATEGORIES;

   private AircraftLoadoutHotbar() {
   }

   @NotNull
   public final List<AircraftLoadoutHotbar.Station> externalStations(@NotNull AircraftDefinitionView definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Iterable $this$filterNot$iv = definition.getMounts();
      int $i$f$filterNot = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterNotTo = 0;

      for (Object element$iv$iv : $this$filterNot$iv) {
         AircraftMountView it = (AircraftMountView)element$iv$iv;
         int $i$a$_filterNot_AircraftLoadoutHotbar$externalStations$1 = 0;
         if (!it.getInternal()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filterNot$iv = (List)destination$iv$iv;
      $i$f$filterNot = 0;
      destination$iv$iv = new ArrayList();
      $i$f$filterNotTo = 0;

      for (Object element$iv$ivx : $this$filterNot$iv) {
         AircraftMountView mount = (AircraftMountView)element$iv$ivx;
         int $i$a$_flatMap_AircraftLoadoutHotbar$externalStations$2 = 0;
         Iterable $this$mapIndexed$iv = mount.getPositions();
         int $i$f$mapIndexed = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var19 = index$iv$iv++;
            if (var19 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            Vec3 pos = (Vec3)item$iv$iv;
            int $i$a$_mapIndexed_AircraftLoadoutHotbar$externalStations$2$1 = 0;
            destination$iv$ivx.add(new Triple(mount, var19, pos));
         }

         var list$iv$iv = (List)destination$iv$ivx;
         CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
      }

      var var10000 = (List)destination$iv$iv;
      $this$filterNot$iv = CollectionsKt.sortedWith(
         (Iterable<Triple<AircraftMountView, Integer, Vec3>>)var10000,
         (a, b) -> {
            int c = Double.compare(((Vec3)b.getThird()).x, ((Vec3)a.getThird()).x);
            if (c != 0) return c;
            c = Double.compare(((Vec3)b.getThird()).z, ((Vec3)a.getThird()).z);
            if (c != 0) return c;
            c = ((AircraftMountView)a.getFirst()).getId().compareTo(((AircraftMountView)b.getFirst()).getId());
            return c != 0 ? c : Integer.compare(((Number)a.getSecond()).intValue(), ((Number)b.getSecond()).intValue());
         }
      );
      $i$f$filterNot = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filterNot$iv, 10));
      $i$f$filterNotTo = 0;
      int index$iv$iv = 0;

      for (Object item$iv$iv : $this$filterNot$iv) {
         int var44 = index$iv$iv++;
         if (var44 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Triple var45 = (Triple)item$iv$iv;
         int $i$a$_mapIndexed_AircraftLoadoutHotbar$externalStations$7 = 0;
         AircraftMountView mount = (AircraftMountView)var45.component1();
         int posIndex = ((Number)var45.component2()).intValue();
         Vec3 pos = (Vec3)var45.component3();
         destination$iv$iv.add(new AircraftLoadoutHotbar.Station(mount, pos, var44 + 1, posIndex));
      }

      return (List<AircraftLoadoutHotbar.Station>)destination$iv$iv;
   }

   @NotNull
   public final List<AircraftLoadoutHotbar.Station> internalStations(@NotNull AircraftDefinitionView definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Iterable $this$filter$iv = definition.getMounts();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftMountView it = (AircraftMountView)element$iv$iv;
         int $i$a$_filter_AircraftLoadoutHotbar$internalStations$1 = 0;
         if (it.getInternal()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList();
      $i$f$filterTo = 0;

      for (Object element$iv$ivx : $this$filter$iv) {
         AircraftMountView mount = (AircraftMountView)element$iv$ivx;
         int $i$a$_flatMap_AircraftLoadoutHotbar$internalStations$2 = 0;
         Iterable $this$mapIndexed$iv = mount.getPositions();
         int $i$f$mapIndexed = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var19 = index$iv$iv++;
            if (var19 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            Vec3 pos = (Vec3)item$iv$iv;
            int $i$a$_mapIndexed_AircraftLoadoutHotbar$internalStations$2$1 = 0;
            destination$iv$ivx.add(new Triple(mount, var19, pos));
         }

         var list$iv$iv = (List)destination$iv$ivx;
         CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
      }

      var var10000 = (List)destination$iv$iv;
      $this$filter$iv = CollectionsKt.sortedWith(
         (Iterable<Triple<AircraftMountView, Integer, Vec3>>)var10000,
         (a, b) -> {
            int c = Double.compare(((Vec3)b.getThird()).x, ((Vec3)a.getThird()).x);
            if (c != 0) return c;
            c = Double.compare(((Vec3)b.getThird()).z, ((Vec3)a.getThird()).z);
            if (c != 0) return c;
            c = ((AircraftMountView)a.getFirst()).getId().compareTo(((AircraftMountView)b.getFirst()).getId());
            return c != 0 ? c : Integer.compare(((Number)a.getSecond()).intValue(), ((Number)b.getSecond()).intValue());
         }
      );
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
      $i$f$filterTo = 0;
      int index$iv$iv = 0;

      for (Object item$iv$iv : $this$filter$iv) {
         int var44 = index$iv$iv++;
         if (var44 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Triple var45 = (Triple)item$iv$iv;
         int $i$a$_mapIndexed_AircraftLoadoutHotbar$internalStations$7 = 0;
         AircraftMountView mount = (AircraftMountView)var45.component1();
         int posIndex = ((Number)var45.component2()).intValue();
         Vec3 pos = (Vec3)var45.component3();
         destination$iv$iv.add(new AircraftLoadoutHotbar.Station(mount, pos, var44 + 1, posIndex));
      }

      return (List<AircraftLoadoutHotbar.Station>)destination$iv$iv;
   }

   public final int perPylonCopies(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftMountView mount, @NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      Integer var10000 = state.getCounts().get(mount.getId());
      int var8;
      if (var10000 != null) {
         var8 = var10000;
      } else {
         Integer var9 = store.getFixedRackCount();
         var8 = var9 != null ? var9 : 1;
      }

      int raw = var8;
      int max = state.maxCopies(mount, store);
      if (1 <= raw ? raw > max : true) {
         int $i$a$_require_AircraftLoadoutHotbar$perPylonCopies$1 = 0;
         String var7 = "Copy count " + raw + " on " + mount.getName() + " is outside 1.." + max + " for " + store.getName();
         throw new IllegalArgumentException(var7.toString());
      } else {
         return raw;
      }
   }

   public final int perPylonCount(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftMountView mount, @NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      if (SINGLE_ITEM_CATEGORIES.contains(store.getCategory())) {
         return 1;
      } else {
         int copies = this.perPylonCopies(state, mount, store);
         Integer var10000 = store.getCapacity();
         return RangesKt.coerceAtLeast(var10000 != null ? var10000 : 1, 1) * copies;
      }
   }

   public final double perPylonMassKg(@NotNull AircraftArmamentSnapshot state, @NotNull AircraftMountView mount, @NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      int copies = this.perPylonCopies(state, mount, store);
      Double var10000 = store.getSelectionMassKg();
      double var5;
      if (var10000 != null) {
         var5 = var10000;
      } else {
         Integer var10001 = store.getCapacity();
         var5 = store.getMassKg() * (var10001 != null ? var10001 : 1) * copies + store.getRackMassKg();
      }

      return var5;
   }

   @NotNull
   public final ResourceLocation resolveIconItem(@NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(store, "store");
      ResourceLocation var10000 = store.getAmmoItem();
      if (var10000 != null) {
         ResourceLocation it = var10000;
         int $i$a$_let_AircraftLoadoutHotbar$resolveIconItem$1 = 0;
         return it;
      } else {
         var10000 = store.getItem();
         if (var10000 != null) {
            ResourceLocation it = var10000;
            int $i$a$_let_AircraftLoadoutHotbar$resolveIconItem$2 = 0;
            return it;
         } else {
            return this.fallbackIconForCategory(store.getCategory(), store.getMassKg(), store.getName(), store.getId());
         }
      }
   }

   @NotNull
   public final ResourceLocation fallbackIconForCategory(@NotNull String category, double massKg, @NotNull String name, @NotNull String id) {
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(id, "id");
      switch (category.hashCode()) {
         case -1499952900:
            if (!category.equals("LASER_GUIDED")) {
               return new ResourceLocation("superbwarfare", "light_armament_module");
            }
            break;
         case -1194581675:
            if (category.equals("ECM_POD")) {
               return new ResourceLocation("superbwarfare", "chaff_ammunition");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case -1150626692:
            if (!category.equals("COMMAND_GUIDED")) {
               return new ResourceLocation("superbwarfare", "light_armament_module");
            }
            break;
         case -912900581:
            if (category.equals("AIR_TO_AIR")) {
               return massKg >= 250.0
                  ? new ResourceLocation("superbwarfare", "large_air_to_air_missile")
                  : (
                     massKg >= 130.0
                        ? new ResourceLocation("superbwarfare", "medium_air_to_air_missile")
                        : new ResourceLocation("superbwarfare", "small_air_to_air_missile")
                  );
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case -778408493:
            if (category.equals("FUEL_TANK")) {
               return new ResourceLocation("superbwarfare", "cell");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case -682735377:
            if (category.equals("GUN_TURRET")) {
               return new ResourceLocation("superbwarfare", "small_autocannon_shell");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case -308208906:
            if (!category.equals("AIR_TO_GROUND")) {
               return new ResourceLocation("superbwarfare", "light_armament_module");
            }
            break;
         case 2044578:
            if (category.equals("BOMB")) {
               return massKg >= 1000.0
                  ? new ResourceLocation("superbwarfare", "large_freefall_bomb")
                  : (
                     massKg >= 400.0
                        ? new ResourceLocation("superbwarfare", "medium_freefall_bomb")
                        : new ResourceLocation("superbwarfare", "small_freefall_bomb")
                  );
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 327883716:
            if (category.equals("ANTI_RADIATION")) {
               return new ResourceLocation("superbwarfare", "large_air_to_ground_missile");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 626485945:
            if (!category.equals("MISSILE_LAUNCHER")) {
               return new ResourceLocation("superbwarfare", "light_armament_module");
            }
            break;
         case 714151482:
            if (category.equals("ROCKET_POD")) {
               return new ResourceLocation("superbwarfare", "small_unguided_rocket");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 859725131:
            if (category.equals("VISUAL_ONLY")) {
               return !StringsKt.contains(name, "tank", true) && !StringsKt.contains(id, "tank", true) && !StringsKt.contains(name, "fuel", true)
                  ? new ResourceLocation("superbwarfare", "light_armament_module")
                  : new ResourceLocation("superbwarfare", "cell");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 1046754540:
            if (category.equals("ELECTRONIC_SUPPORT")) {
               return new ResourceLocation("superbwarfare", "seeker");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 1096673926:
            if (category.equals("GUN_POD")) {
               return new ResourceLocation("superbwarfare", "small_autocannon_shell");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 1407399287:
            if (category.equals("TARGETING_POD")) {
               return new ResourceLocation("minecraft", "spyglass");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         case 1996486869:
            if (category.equals("CRUISE")) {
               return massKg >= 1000.0
                  ? new ResourceLocation("superbwarfare", "large_cruise_missile")
                  : new ResourceLocation("superbwarfare", "cruise_missile");
            }

            return new ResourceLocation("superbwarfare", "light_armament_module");
         default:
            return new ResourceLocation("superbwarfare", "light_armament_module");
      }

      return massKg >= 450.0
         ? new ResourceLocation("superbwarfare", "large_air_to_ground_missile")
         : (
            massKg >= 120.0
               ? new ResourceLocation("superbwarfare", "medium_air_to_ground_missile")
               : new ResourceLocation("superbwarfare", "small_air_to_ground_missile")
         );
   }

   // $VF: synthetic method
   public static ResourceLocation fallbackIconForCategory$default(
      AircraftLoadoutHotbar var0, String var1, double var2, String var4, String var5, int var6, Object var7
   ) {
      if ((var6 & 2) != 0) {
         var2 = 0.0;
      }

      if ((var6 & 4) != 0) {
         var4 = "";
      }

      if ((var6 & 8) != 0) {
         var5 = "";
      }

      return var0.fallbackIconForCategory(var1, var2, var4, var5);
   }

   @NotNull
   public final String shortType(@NotNull AircraftStoreView store) {
      Intrinsics.checkNotNullParameter(store, "store");
      String var2 = store.getCategory();
      switch (var2.hashCode()) {
         case -1499952900:
            if (var2.equals("LASER_GUIDED")) {
               return "AGM";
            }
            break;
         case -1194581675:
            if (var2.equals("ECM_POD")) {
               return "ECM Pod";
            }
            break;
         case -1150626692:
            if (var2.equals("COMMAND_GUIDED")) {
               return "AGM";
            }
            break;
         case -912900581:
            if (var2.equals("AIR_TO_AIR")) {
               return "AAM";
            }
            break;
         case -778408493:
            if (var2.equals("FUEL_TANK")) {
               return "Fuel Tank";
            }
            break;
         case -682735377:
            if (var2.equals("GUN_TURRET")) {
               return "Gun Turret";
            }
            break;
         case -308208906:
            if (var2.equals("AIR_TO_GROUND")) {
               return "AGM";
            }
            break;
         case 2044578:
            if (var2.equals("BOMB")) {
               ResourceLocation var4 = store.getAmmoItem();
               String var5 = var4 != null ? var4.getPath() : null;
               if (var5 == null) {
                  var5 = "";
               }

               String path = var5;
               return StringsKt.contains(path, "extra_small", false)
                     || StringsKt.contains(path, "tiny", false)
                     || StringsKt.contains(path, "small", false)
                  ? "Small Bomb"
                  : (
                     StringsKt.contains(path, "medium", false)
                        ? "Medium Bomb"
                        : (
                           StringsKt.contains(path, "large", false)
                              ? "Large Bomb"
                              : (
                                 !StringsKt.contains(path, "huge", false) && !StringsKt.contains(path, "massive", false)
                                    ? (
                                       store.getMassKg() > 0.0 && store.getMassKg() <= 350.0
                                          ? "Small Bomb"
                                          : (
                                             store.getMassKg() > 350.0 && store.getMassKg() <= 700.0
                                                ? "Medium Bomb"
                                                : (
                                                   store.getMassKg() > 700.0 && store.getMassKg() <= 1600.0
                                                      ? "Large Bomb"
                                                      : (store.getMassKg() > 1600.0 ? "Heavy Bomb" : "Bomb")
                                                )
                                          )
                                    )
                                    : "Heavy Bomb"
                              )
                        )
                  );
            }
            break;
         case 327883716:
            if (var2.equals("ANTI_RADIATION")) {
               return "ARM";
            }
            break;
         case 626485945:
            if (var2.equals("MISSILE_LAUNCHER")) {
               return "AGM";
            }
            break;
         case 714151482:
            if (var2.equals("ROCKET_POD")) {
               return "Rocket";
            }
            break;
         case 859725131:
            if (var2.equals("VISUAL_ONLY")) {
               return !StringsKt.contains(store.getName(), "tank", true) && !StringsKt.contains(store.getId(), "tank", true) ? "Store" : "Drop Tank";
            }
            break;
         case 1046754540:
            if (var2.equals("ELECTRONIC_SUPPORT")) {
               return "ESM Pod";
            }
            break;
         case 1096673926:
            if (var2.equals("GUN_POD")) {
               return "Gun Pod";
            }
            break;
         case 1407399287:
            if (var2.equals("TARGETING_POD")) {
               return "Targeting Pod";
            }
            break;
         case 1996486869:
            if (var2.equals("CRUISE")) {
               return "Cruise Missile";
            }
      }

      return store.getCategoryLabel();
   }

   @NotNull
   public final List<AircraftLoadoutHotbar.Slot> slots(@NotNull AircraftArmamentSnapshot state) {
      Intrinsics.checkNotNullParameter(state, "state");
      List ordered = CollectionsKt.plus(this.externalStations(state.getDefinition()), this.internalStations(state.getDefinition()));
      Iterable $this$map$iv = ordered;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         String var30 = null;
         AircraftLoadoutHotbar.Station station = (AircraftLoadoutHotbar.Station)item$iv$iv;
         int $i$a$_map_AircraftLoadoutHotbar$slots$1 = 0;
         AircraftStoreView chosen = state.getStores().get(state.getSelections().get(station.getMount().getId()));
         AircraftStoreView var10000;
         if (chosen != null) {
            int $i$a$_takeIf_AircraftLoadoutHotbar$slots$1$store$1 = 0;
            var10000 = station.getMount().storePositions(chosen).contains(station.getPositionIndex()) ? chosen : null;
         } else {
            var10000 = null;
         }

         AircraftStoreView store = var10000;
         int count = store != null ? INSTANCE.perPylonCount(state, station.getMount(), store) : 0;
         String badgeText = store != null ? String.valueOf(count) : null;
         ResourceLocation var29;
         if (store != null) {
            AircraftLoadoutHotbar var18 = INSTANCE;
            int $i$a$_let_AircraftLoadoutHotbar$slots$1$iconItem$1 = 0;
            var29 = var18.resolveIconItem(store);
         } else {
            var29 = null;
         }

         ResourceLocation iconItem;
         label53: {
            iconItem = var29;
            if (store != null) {
               AircraftLoadoutHotbar var27 = INSTANCE;
               int $i$a$_let_AircraftLoadoutHotbar$slots$1$shortVal$1 = 0;
               var30 = var27.shortType(store);
               if (var30 != null) {
                  break label53;
               }
            }

            var30 = "";
         }

         String shortVal = var30;
         double massKg = store != null ? INSTANCE.perPylonMassKg(state, station.getMount(), store) : 0.0;
         boolean supportsShift = !station.getInternal() && station.getMount().getMirror() != null;
         destination$iv$iv.add(new AircraftLoadoutHotbar.Slot(station, store, count, badgeText, iconItem, shortVal, massKg, supportsShift));
      }

      return (List<AircraftLoadoutHotbar.Slot>)destination$iv$iv;
   }

   @NotNull
   public final String summaryLine(@NotNull AircraftLoadoutHotbar.Slot slot) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      AircraftStoreView var10000 = slot.getStore();
      if (var10000 == null) {
         return "Empty";
      } else {
         AircraftStoreView store = var10000;
         return slot.getCount() + "× " + slot.getShortType() + " (" + store.getName() + ")";
      }
   }

   @NotNull
   public final AircraftLoadoutHotbar.WingMass wingMass(@NotNull AircraftArmamentSnapshot state) {
      Intrinsics.checkNotNullParameter(state, "state");
      double leftKg = 0.0;
      double rightKg = 0.0;
      double centerKg = 0.0;
      boolean hasMirror = false;
      boolean hasAsymmetricSingle = false;

      for (AircraftMountView mount : state.getDefinition().getMounts()) {
         if (!mount.getInternal() && mount.getMirror() != null) {
            hasMirror = true;
         }

         if (!mount.getInternal() && mount.getPositions().size() == 1 && Math.abs(mount.getPositions().get(0).x) > 0.15) {
            hasAsymmetricSingle = true;
         }

         AircraftStoreView var10000 = state.getStores().get(state.getSelections().get(mount.getId()));
         if (var10000 != null) {
            AircraftStoreView store = var10000;
            double perPosMass = this.perPylonMassKg(state, mount, store);
            Iterator var15 = mount.storePositions(store).iterator();

            while (var15.hasNext()) {
               int posIndex = ((Number)var15.next()).intValue();
               double x = mount.getPositions().get(posIndex).x;
               if (x > 0.15) {
                  leftKg += perPosMass;
               } else if (x < -0.15) {
                  rightKg += perPosMass;
               } else {
                  centerKg += perPosMass;
               }
            }
         }
      }

      boolean showBalance = hasMirror || hasAsymmetricSingle || Math.abs(leftKg - rightKg) > 0.5;
      return new AircraftLoadoutHotbar.WingMass(leftKg, rightKg, centerKg, hasMirror, showBalance);
   }

   @Nullable
   public final AircraftLoadoutHotbar.BarLayout layout(@NotNull List<AircraftLoadoutHotbar.Slot> slots, int screenWidth, int screenHeight, int requestedPage) {
      Intrinsics.checkNotNullParameter(slots, "slots");
      if (slots.isEmpty()) {
         return null;
      } else {
         int barY = RangesKt.coerceAtLeast(screenHeight - 44, 52);
         int maxBarWidth = RangesKt.coerceAtLeast(screenWidth - 16, 24);
         var $this$any$iv = slots;
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            label142: {
               for (Object element$iv : $this$any$iv) {
                  AircraftLoadoutHotbar.Slot it = (AircraftLoadoutHotbar.Slot)element$iv;
                  int $i$a$_any_AircraftLoadoutHotbar$layout$hasDivider$1 = 0;
                  if (!it.getStation().getInternal()) {
                     var10000 = true;
                     break label142;
                  }
               }

               var10000 = false;
            }
         }

         label112: {
            if (var10000) {
               $this$any$iv = slots;
               $i$f$any = 0;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var10000 = false;
               } else {
                  Iterator var27 = $this$any$iv.iterator();

                  while (true) {
                     if (!var27.hasNext()) {
                        var10000 = false;
                        break;
                     }

                     Object element$ivx = var27.next();
                     AircraftLoadoutHotbar.Slot it = (AircraftLoadoutHotbar.Slot)element$ivx;
                     int $i$a$_any_AircraftLoadoutHotbar$layout$hasDivider$2 = 0;
                     if (it.getStation().getInternal()) {
                        var10000 = true;
                        break;
                     }
                  }
               }

               if (var10000) {
                  var10000 = true;
                  break label112;
               }
            }

            var10000 = false;
         }

         boolean hasDivider = var10000;
         int fullWidth = slots.size() * 18 + (hasDivider ? 6 : 0) + 6;
         if (fullWidth <= maxBarWidth) {
            $i$f$any = (screenWidth - fullWidth) / 2;
            Pair var29 = this.positionRow(slots, $i$f$any, barY, hasDivider);
            List positioned = (List)var29.component1();
            Integer dividerX = (Integer)var29.component2();
            return new AircraftLoadoutHotbar.BarLayout($i$f$any, barY, fullWidth, 24, positioned, dividerX, 0, 1, null, null);
         } else {
            $i$f$any = 17;
            int usableSlotWidth = RangesKt.coerceAtLeast(screenWidth - 16 - $i$f$any * 2 - 6 - 6, 18);
            int perPage = RangesKt.coerceAtLeast(usableSlotWidth / 18, 1);
            int pageCount = (slots.size() + perPage - 1) / perPage;
            int page = RangesKt.coerceIn(requestedPage, 0, pageCount - 1);
            List visible = CollectionsKt.take(CollectionsKt.drop(slots, page * perPage), perPage);
            var $this$any$ivx = visible;
            int $i$f$anyx = 0;
            if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
               var10000 = false;
            } else {
               label144: {
                  for (Object element$ivx : $this$any$ivx) {
                     AircraftLoadoutHotbar.Slot it = (AircraftLoadoutHotbar.Slot)element$ivx;
                     int $i$a$_any_AircraftLoadoutHotbar$layout$pageHasDivider$1 = 0;
                     if (!it.getStation().getInternal()) {
                        var10000 = true;
                        break label144;
                     }
                  }

                  var10000 = false;
               }
            }

            label82: {
               if (var10000) {
                  $this$any$ivx = visible;
                  $i$f$anyx = 0;
                  if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                     var10000 = false;
                  } else {
                     Iterator var42 = $this$any$ivx.iterator();

                     while (true) {
                        if (!var42.hasNext()) {
                           var10000 = false;
                           break;
                        }

                        Object element$ivxx = var42.next();
                        AircraftLoadoutHotbar.Slot it = (AircraftLoadoutHotbar.Slot)element$ivxx;
                        int $i$a$_any_AircraftLoadoutHotbar$layout$pageHasDivider$2 = 0;
                        if (it.getStation().getInternal()) {
                           var10000 = true;
                           break;
                        }
                     }
                  }

                  if (var10000) {
                     var10000 = true;
                     break label82;
                  }
               }

               var10000 = false;
            }

            boolean pageHasDivider = var10000;
            int barWidth = visible.size() * 18 + (pageHasDivider ? 6 : 0) + 6;
            $i$f$anyx = (screenWidth - barWidth) / 2;
            Pair var43 = this.positionRow(visible, $i$f$anyx, barY, pageHasDivider);
            List positioned = (List)var43.component1();
            Integer dividerX = (Integer)var43.component2();
            return new AircraftLoadoutHotbar.BarLayout(
               $i$f$anyx, barY, barWidth, 24, positioned, dividerX, page, pageCount, $i$f$anyx - $i$f$any, $i$f$anyx + barWidth + 3
            );
         }
      }
   }

   // $VF: synthetic method
   public static AircraftLoadoutHotbar.BarLayout layout$default(AircraftLoadoutHotbar var0, List var1, int var2, int var3, int var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = 0;
      }

      return var0.layout(var1, var2, var3, var4);
   }

   private final Pair<List<AircraftLoadoutHotbar.PositionedSlot>, Integer> positionRow(
      List<AircraftLoadoutHotbar.Slot> slots, int barX, int barY, boolean insertDivider
   ) {
      ArrayList positioned = new ArrayList(slots.size());
      int cursorX = barX + 3;
      int slotY = barY + 3;
      Integer dividerX = null;
      boolean seenExternal = false;

      for (AircraftLoadoutHotbar.Slot slot : slots) {
         if (!slot.getStation().getInternal()) {
            seenExternal = true;
         } else if (insertDivider && seenExternal && dividerX == null) {
            dividerX = cursorX + 3 - 1;
            cursorX += 6;
         }

         positioned.add(new AircraftLoadoutHotbar.PositionedSlot(slot, cursorX, slotY, 18));
         cursorX += 18;
      }

      return TuplesKt.to(positioned, dividerX);
   }

   static {
      String[] var0 = new String[]{"GUN_POD", "GUN_TURRET", "TARGETING_POD", "ECM_POD", "ELECTRONIC_SUPPORT", "FUEL_TANK", "VISUAL_ONLY"};
      SINGLE_ITEM_CATEGORIES = SetsKt.setOf(var0);
   }

      public static final class BarLayout {
      private final int x;
      private final int y;
      private final int width;
      private final int height;
      @NotNull
      private final List<AircraftLoadoutHotbar.PositionedSlot> slots;
      @Nullable
      private final Integer dividerX;
      private final int page;
      private final int pageCount;
      @Nullable
      private final Integer prevArrowX;
      @Nullable
      private final Integer nextArrowX;

      public BarLayout(
         int x,
         int y,
         int width,
         int height,
         @NotNull List<AircraftLoadoutHotbar.PositionedSlot> slots,
         @Nullable Integer dividerX,
         int page,
         int pageCount,
         @Nullable Integer prevArrowX,
         @Nullable Integer nextArrowX
      ) {
         super();
         Intrinsics.checkNotNullParameter(slots, "slots");
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.slots = slots;
         this.dividerX = dividerX;
         this.page = page;
         this.pageCount = pageCount;
         this.prevArrowX = prevArrowX;
         this.nextArrowX = nextArrowX;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      @NotNull
      public final List<AircraftLoadoutHotbar.PositionedSlot> getSlots() {
         return this.slots;
      }

      @Nullable
      public final Integer getDividerX() {
         return this.dividerX;
      }

      public final int getPage() {
         return this.page;
      }

      public final int getPageCount() {
         return this.pageCount;
      }

      @Nullable
      public final Integer getPrevArrowX() {
         return this.prevArrowX;
      }

      @Nullable
      public final Integer getNextArrowX() {
         return this.nextArrowX;
      }

      public final int component1() {
         return this.x;
      }

      public final int component2() {
         return this.y;
      }

      public final int component3() {
         return this.width;
      }

      public final int component4() {
         return this.height;
      }

      @NotNull
      public final List<AircraftLoadoutHotbar.PositionedSlot> component5() {
         return this.slots;
      }

      @Nullable
      public final Integer component6() {
         return this.dividerX;
      }

      public final int component7() {
         return this.page;
      }

      public final int component8() {
         return this.pageCount;
      }

      @Nullable
      public final Integer component9() {
         return this.prevArrowX;
      }

      @Nullable
      public final Integer component10() {
         return this.nextArrowX;
      }

      @NotNull
      public final AircraftLoadoutHotbar.BarLayout copy(
         int x,
         int y,
         int width,
         int height,
         @NotNull List<AircraftLoadoutHotbar.PositionedSlot> slots,
         @Nullable Integer dividerX,
         int page,
         int pageCount,
         @Nullable Integer prevArrowX,
         @Nullable Integer nextArrowX
      ) {
         Intrinsics.checkNotNullParameter(slots, "slots");
         return new AircraftLoadoutHotbar.BarLayout(x, y, width, height, slots, dividerX, page, pageCount, prevArrowX, nextArrowX);
      }

      // $VF: synthetic method
      public static AircraftLoadoutHotbar.BarLayout copy$default(
         AircraftLoadoutHotbar.BarLayout var0,
         int var1,
         int var2,
         int var3,
         int var4,
         List var5,
         Integer var6,
         int var7,
         int var8,
         Integer var9,
         Integer var10,
         int var11,
         Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var11 & 2) != 0) {
            var2 = var0.y;
         }

         if ((var11 & 4) != 0) {
            var3 = var0.width;
         }

         if ((var11 & 8) != 0) {
            var4 = var0.height;
         }

         if ((var11 & 16) != 0) {
            var5 = var0.slots;
         }

         if ((var11 & 32) != 0) {
            var6 = var0.dividerX;
         }

         if ((var11 & 64) != 0) {
            var7 = var0.page;
         }

         if ((var11 & 128) != 0) {
            var8 = var0.pageCount;
         }

         if ((var11 & 256) != 0) {
            var9 = var0.prevArrowX;
         }

         if ((var11 & 512) != 0) {
            var10 = var0.nextArrowX;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "BarLayout(x="
            + this.x
            + ", y="
            + this.y
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", slots="
            + this.slots
            + ", dividerX="
            + this.dividerX
            + ", page="
            + this.page
            + ", pageCount="
            + this.pageCount
            + ", prevArrowX="
            + this.prevArrowX
            + ", nextArrowX="
            + this.nextArrowX
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.x);
         result = result * 31 + Integer.hashCode(this.y);
         result = result * 31 + Integer.hashCode(this.width);
         result = result * 31 + Integer.hashCode(this.height);
         result = result * 31 + this.slots.hashCode();
         result = result * 31 + (this.dividerX == null ? 0 : this.dividerX.hashCode());
         result = result * 31 + Integer.hashCode(this.page);
         result = result * 31 + Integer.hashCode(this.pageCount);
         result = result * 31 + (this.prevArrowX == null ? 0 : this.prevArrowX.hashCode());
         return result * 31 + (this.nextArrowX == null ? 0 : this.nextArrowX.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutHotbar.BarLayout var2)) {
            return false;
         } else if (this.x != var2.x) {
            return false;
         } else if (this.y != var2.y) {
            return false;
         } else if (this.width != var2.width) {
            return false;
         } else if (this.height != var2.height) {
            return false;
         } else if (!Intrinsics.areEqual(this.slots, var2.slots)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dividerX, var2.dividerX)) {
            return false;
         } else if (this.page != var2.page) {
            return false;
         } else if (this.pageCount != var2.pageCount) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.prevArrowX, var2.prevArrowX) ? false : Intrinsics.areEqual(this.nextArrowX, var2.nextArrowX);
         }
      }
   }

      public static final class PositionedSlot {
      @NotNull
      private final AircraftLoadoutHotbar.Slot slot;
      private final int x;
      private final int y;
      private final int size;

      public PositionedSlot(@NotNull AircraftLoadoutHotbar.Slot slot, int x, int y, int size) {
         super();
         Intrinsics.checkNotNullParameter(slot, "slot");
         this.slot = slot;
         this.x = x;
         this.y = y;
         this.size = size;
      }

      // $VF: synthetic method
      public PositionedSlot(AircraftLoadoutHotbar.Slot var1, int var2, int var3, int var4, int var5, DefaultConstructorMarker var6) {
      this(var1, var2, var3, ((var5 & 8) != 0 ? (18) : var4));
   }

      @NotNull
      public final AircraftLoadoutHotbar.Slot getSlot() {
         return this.slot;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public final int getSize() {
         return this.size;
      }

      public final boolean contains(double px, double py) {
         return px >= this.x && py >= this.y && px < this.x + this.size && py < this.y + this.size;
      }

      @NotNull
      public final AircraftLoadoutHotbar.Slot component1() {
         return this.slot;
      }

      public final int component2() {
         return this.x;
      }

      public final int component3() {
         return this.y;
      }

      public final int component4() {
         return this.size;
      }

      @NotNull
      public final AircraftLoadoutHotbar.PositionedSlot copy(@NotNull AircraftLoadoutHotbar.Slot slot, int x, int y, int size) {
         Intrinsics.checkNotNullParameter(slot, "slot");
         return new AircraftLoadoutHotbar.PositionedSlot(slot, x, y, size);
      }

      // $VF: synthetic method
      public static AircraftLoadoutHotbar.PositionedSlot copy$default(
         AircraftLoadoutHotbar.PositionedSlot var0, AircraftLoadoutHotbar.Slot var1, int var2, int var3, int var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.slot;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.x;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.y;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.size;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "PositionedSlot(slot=" + this.slot + ", x=" + this.x + ", y=" + this.y + ", size=" + this.size + ")";
      }

      @Override
      public int hashCode() {
         int result = this.slot.hashCode();
         result = result * 31 + Integer.hashCode(this.x);
         result = result * 31 + Integer.hashCode(this.y);
         return result * 31 + Integer.hashCode(this.size);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutHotbar.PositionedSlot var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.slot, var2.slot)) {
            return false;
         } else if (this.x != var2.x) {
            return false;
         } else {
            return this.y != var2.y ? false : this.size == var2.size;
         }
      }
   }

      public static final class Slot {
      @NotNull
      private final AircraftLoadoutHotbar.Station station;
      @Nullable
      private final AircraftStoreView store;
      private final int count;
      @Nullable
      private final String badgeText;
      @Nullable
      private final ResourceLocation iconItem;
      @NotNull
      private final String shortType;
      private final double massKg;
      private final boolean supportsSingleWingShift;

      public Slot(
         @NotNull AircraftLoadoutHotbar.Station station,
         @Nullable AircraftStoreView store,
         int count,
         @Nullable String badgeText,
         @Nullable ResourceLocation iconItem,
         @NotNull String shortType,
         double massKg,
         boolean supportsSingleWingShift
      ) {
         super();
         Intrinsics.checkNotNullParameter(station, "station");
         Intrinsics.checkNotNullParameter(shortType, "shortType");
         this.station = station;
         this.store = store;
         this.count = count;
         this.badgeText = badgeText;
         this.iconItem = iconItem;
         this.shortType = shortType;
         this.massKg = massKg;
         this.supportsSingleWingShift = supportsSingleWingShift;
      }

      @NotNull
      public final AircraftLoadoutHotbar.Station getStation() {
         return this.station;
      }

      @Nullable
      public final AircraftStoreView getStore() {
         return this.store;
      }

      public final int getCount() {
         return this.count;
      }

      @Nullable
      public final String getBadgeText() {
         return this.badgeText;
      }

      @Nullable
      public final ResourceLocation getIconItem() {
         return this.iconItem;
      }

      @NotNull
      public final String getShortType() {
         return this.shortType;
      }

      public final double getMassKg() {
         return this.massKg;
      }

      public final boolean getSupportsSingleWingShift() {
         return this.supportsSingleWingShift;
      }

      public final boolean getOccupied() {
         return this.store != null;
      }

      @NotNull
      public final AircraftMountView getMount() {
         return this.station.getMount();
      }

      @NotNull
      public final AircraftLoadoutHotbar.Station component1() {
         return this.station;
      }

      @Nullable
      public final AircraftStoreView component2() {
         return this.store;
      }

      public final int component3() {
         return this.count;
      }

      @Nullable
      public final String component4() {
         return this.badgeText;
      }

      @Nullable
      public final ResourceLocation component5() {
         return this.iconItem;
      }

      @NotNull
      public final String component6() {
         return this.shortType;
      }

      public final double component7() {
         return this.massKg;
      }

      public final boolean component8() {
         return this.supportsSingleWingShift;
      }

      @NotNull
      public final AircraftLoadoutHotbar.Slot copy(
         @NotNull AircraftLoadoutHotbar.Station station,
         @Nullable AircraftStoreView store,
         int count,
         @Nullable String badgeText,
         @Nullable ResourceLocation iconItem,
         @NotNull String shortType,
         double massKg,
         boolean supportsSingleWingShift
      ) {
         Intrinsics.checkNotNullParameter(station, "station");
         Intrinsics.checkNotNullParameter(shortType, "shortType");
         return new AircraftLoadoutHotbar.Slot(station, store, count, badgeText, iconItem, shortType, massKg, supportsSingleWingShift);
      }

      // $VF: synthetic method
      public static AircraftLoadoutHotbar.Slot copy$default(
         AircraftLoadoutHotbar.Slot var0,
         AircraftLoadoutHotbar.Station var1,
         AircraftStoreView var2,
         int var3,
         String var4,
         ResourceLocation var5,
         String var6,
         double var7,
         boolean var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.station;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.store;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.count;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.badgeText;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.iconItem;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.shortType;
         }

         if ((var10 & 64) != 0) {
            var7 = var0.massKg;
         }

         if ((var10 & 128) != 0) {
            var9 = var0.supportsSingleWingShift;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "Slot(station="
            + this.station
            + ", store="
            + this.store
            + ", count="
            + this.count
            + ", badgeText="
            + this.badgeText
            + ", iconItem="
            + this.iconItem
            + ", shortType="
            + this.shortType
            + ", massKg="
            + this.massKg
            + ", supportsSingleWingShift="
            + this.supportsSingleWingShift
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.station.hashCode();
         result = result * 31 + (this.store == null ? 0 : this.store.hashCode());
         result = result * 31 + Integer.hashCode(this.count);
         result = result * 31 + (this.badgeText == null ? 0 : this.badgeText.hashCode());
         result = result * 31 + (this.iconItem == null ? 0 : this.iconItem.hashCode());
         result = result * 31 + this.shortType.hashCode();
         result = result * 31 + Double.hashCode(this.massKg);
         return result * 31 + Boolean.hashCode(this.supportsSingleWingShift);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutHotbar.Slot var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.station, var2.station)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else if (this.count != var2.count) {
            return false;
         } else if (!Intrinsics.areEqual(this.badgeText, var2.badgeText)) {
            return false;
         } else if (!Intrinsics.areEqual(this.iconItem, var2.iconItem)) {
            return false;
         } else if (!Intrinsics.areEqual(this.shortType, var2.shortType)) {
            return false;
         } else {
            return Double.compare(this.massKg, var2.massKg) != 0 ? false : this.supportsSingleWingShift == var2.supportsSingleWingShift;
         }
      }
   }

      public static final class Station {
      @NotNull
      private final AircraftMountView mount;
      @NotNull
      private final Vec3 position;
      private final int number;
      private final int positionIndex;

      public Station(@NotNull AircraftMountView mount, @NotNull Vec3 position, int number, int positionIndex) {
         super();
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(position, "position");
         this.mount = mount;
         this.position = position;
         this.number = number;
         this.positionIndex = positionIndex;
      }

      @NotNull
      public final AircraftMountView getMount() {
         return this.mount;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final int getNumber() {
         return this.number;
      }

      public final int getPositionIndex() {
         return this.positionIndex;
      }

      public final boolean getInternal() {
         return this.mount.getInternal();
      }

      @NotNull
      public final String getBadgeLabel() {
         return this.getInternal() ? "B" + this.number : String.valueOf(this.number);
      }

      @NotNull
      public final AircraftMountView component1() {
         return this.mount;
      }

      @NotNull
      public final Vec3 component2() {
         return this.position;
      }

      public final int component3() {
         return this.number;
      }

      public final int component4() {
         return this.positionIndex;
      }

      @NotNull
      public final AircraftLoadoutHotbar.Station copy(@NotNull AircraftMountView mount, @NotNull Vec3 position, int number, int positionIndex) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(position, "position");
         return new AircraftLoadoutHotbar.Station(mount, position, number, positionIndex);
      }

      // $VF: synthetic method
      public static AircraftLoadoutHotbar.Station copy$default(
         AircraftLoadoutHotbar.Station var0, AircraftMountView var1, Vec3 var2, int var3, int var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.mount;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.position;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.number;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.positionIndex;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Station(mount=" + this.mount + ", position=" + this.position + ", number=" + this.number + ", positionIndex=" + this.positionIndex + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mount.hashCode();
         result = result * 31 + this.position.hashCode();
         result = result * 31 + Integer.hashCode(this.number);
         return result * 31 + Integer.hashCode(this.positionIndex);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutHotbar.Station var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mount, var2.mount)) {
            return false;
         } else if (!Intrinsics.areEqual(this.position, var2.position)) {
            return false;
         } else {
            return this.number != var2.number ? false : this.positionIndex == var2.positionIndex;
         }
      }
   }

      public static final class WingMass {
      private final double leftKg;
      private final double rightKg;
      private final double centerKg;
      private final boolean hasMirrorMounts;
      private final boolean showBalance;

      public WingMass(double leftKg, double rightKg, double centerKg, boolean hasMirrorMounts, boolean showBalance) {
         this.leftKg = leftKg;
         this.rightKg = rightKg;
         this.centerKg = centerKg;
         this.hasMirrorMounts = hasMirrorMounts;
         this.showBalance = showBalance;
      }

      public final double getLeftKg() {
         return this.leftKg;
      }

      public final double getRightKg() {
         return this.rightKg;
      }

      public final double getCenterKg() {
         return this.centerKg;
      }

      public final boolean getHasMirrorMounts() {
         return this.hasMirrorMounts;
      }

      public final boolean getShowBalance() {
         return this.showBalance;
      }

      public final double component1() {
         return this.leftKg;
      }

      public final double component2() {
         return this.rightKg;
      }

      public final double component3() {
         return this.centerKg;
      }

      public final boolean component4() {
         return this.hasMirrorMounts;
      }

      public final boolean component5() {
         return this.showBalance;
      }

      @NotNull
      public final AircraftLoadoutHotbar.WingMass copy(double leftKg, double rightKg, double centerKg, boolean hasMirrorMounts, boolean showBalance) {
         return new AircraftLoadoutHotbar.WingMass(leftKg, rightKg, centerKg, hasMirrorMounts, showBalance);
      }

      // $VF: synthetic method
      public static AircraftLoadoutHotbar.WingMass copy$default(
         AircraftLoadoutHotbar.WingMass var0, double var1, double var3, double var5, boolean var7, boolean var8, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.leftKg;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.rightKg;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.centerKg;
         }

         if ((var9 & 8) != 0) {
            var7 = var0.hasMirrorMounts;
         }

         if ((var9 & 16) != 0) {
            var8 = var0.showBalance;
         }

         return var0.copy(var1, var3, var5, var7, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "WingMass(leftKg="
            + this.leftKg
            + ", rightKg="
            + this.rightKg
            + ", centerKg="
            + this.centerKg
            + ", hasMirrorMounts="
            + this.hasMirrorMounts
            + ", showBalance="
            + this.showBalance
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.leftKg);
         result = result * 31 + Double.hashCode(this.rightKg);
         result = result * 31 + Double.hashCode(this.centerKg);
         result = result * 31 + Boolean.hashCode(this.hasMirrorMounts);
         return result * 31 + Boolean.hashCode(this.showBalance);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutHotbar.WingMass var2)) {
            return false;
         } else if (Double.compare(this.leftKg, var2.leftKg) != 0) {
            return false;
         } else if (Double.compare(this.rightKg, var2.rightKg) != 0) {
            return false;
         } else if (Double.compare(this.centerKg, var2.centerKg) != 0) {
            return false;
         } else {
            return this.hasMirrorMounts != var2.hasMirrorMounts ? false : this.showBalance == var2.showBalance;
         }
      }
   }
}
