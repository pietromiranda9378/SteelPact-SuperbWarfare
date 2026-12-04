package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftPylonRacks {
   @NotNull
   public static final AircraftPylonRacks INSTANCE = new AircraftPylonRacks();
   public static final int MAX_COPIES = 12;
   public static final int MAX_BAY_COPIES = 512;
   @NotNull
   private static final Set<String> FIXED_RACK_CATEGORIES;
   @NotNull
   private static final Set<String> AUTHORED_FIXED_RACK_CATEGORIES;
   @NotNull
   private static final Set<String> MULTI_ROUND_FIXED_RACK_CATEGORIES;

   private AircraftPylonRacks() {
   }

   @NotNull
   public final Set<String> getFIXED_RACK_CATEGORIES() {
      return FIXED_RACK_CATEGORIES;
   }

   @NotNull
   public final Set<String> getAUTHORED_FIXED_RACK_CATEGORIES() {
      return AUTHORED_FIXED_RACK_CATEGORIES;
   }

   @NotNull
   public final Set<String> getMULTI_ROUND_FIXED_RACK_CATEGORIES() {
      return MULTI_ROUND_FIXED_RACK_CATEGORIES;
   }

   public final int fixedSelectionCopies(
      @Nullable String currentStore, @NotNull String chosenStore, int currentCopies, @Nullable Integer requestedCopies, @Nullable Integer authoredCopies
   ) {
      Intrinsics.checkNotNullParameter(chosenStore, "chosenStore");
      if (authoredCopies != null && !new IntRange(1, 12).contains(authoredCopies)) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      } else {
         int copies = authoredCopies != null ? authoredCopies : (Intrinsics.areEqual(currentStore, chosenStore) ? RangesKt.coerceAtLeast(currentCopies, 1) : 1);
         if (requestedCopies != null && requestedCopies != copies) {
            int $i$a$_require_AircraftPylonRacks$fixedSelectionCopies$1 = 0;
            String var9 = "Rack quantity cannot be edited.";
            throw new IllegalArgumentException(var9.toString());
         } else {
            return copies;
         }
      }
   }

   // $VF: synthetic method
   public static int fixedSelectionCopies$default(
      AircraftPylonRacks var0, String var1, String var2, int var3, Integer var4, Integer var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.fixedSelectionCopies(var1, var2, var3, var4, var5);
   }

   public final int selectionCopies(
      @Nullable String currentStore,
      @NotNull String chosenStore,
      int currentCopies,
      @Nullable Integer requestedCopies,
      @Nullable Integer authoredCopies,
      boolean internal
   ) {
      Intrinsics.checkNotNullParameter(chosenStore, "chosenStore");
      if (internal && authoredCopies == null) {
         int copies = requestedCopies != null ? requestedCopies : (Intrinsics.areEqual(currentStore, chosenStore) ? currentCopies : 1);
         if (1 <= copies ? copies >= 513 : true) {
            int $i$a$_require_AircraftPylonRacks$selectionCopies$1 = 0;
            String var9 = "Invalid internal bay quantity.";
            throw new IllegalArgumentException(var9.toString());
         } else {
            return copies;
         }
      } else {
         return this.fixedSelectionCopies(currentStore, chosenStore, currentCopies, requestedCopies, authoredCopies);
      }
   }

   // $VF: synthetic method
   public static int selectionCopies$default(
      AircraftPylonRacks var0, String var1, String var2, int var3, Integer var4, Integer var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 16) != 0) {
         var5 = null;
      }

      if ((var7 & 32) != 0) {
         var6 = false;
      }

      return var0.selectionCopies(var1, var2, var3, var4, var5, var6);
   }

   @JvmOverloads
   public final int maxCopies(
      int aircraftLimit,
      int mountLimit,
      int storeLimit,
      @NotNull String category,
      int capacity,
      double massKg,
      double maxPylonMassKg,
      boolean internal,
      double rackMassKg,
      @Nullable Double selectionMassKg,
      @Nullable Integer fixedRackCount
   ) {
      Intrinsics.checkNotNullParameter(category, "category");
      if (internal && fixedRackCount != null && AUTHORED_FIXED_RACK_CATEGORIES.contains(category)) {
         if (!new IntRange(1, 12).contains(fixedRackCount)) {
            String var25 = "Failed requirement.";
            throw new IllegalArgumentException(var25.toString());
         } else {
            return fixedRackCount;
         }
      } else {
         if (internal) {
            String[] rounds = new String[]{"BOMB", "CRUISE", "AIR_TO_AIR", "AIR_TO_GROUND", "LASER_GUIDED", "ANTI_RADIATION"};
            if (SetsKt.setOf(rounds).contains(category)) {
               int massCap = massKg > 0.0 && !Double.isInfinite(maxPylonMassKg) && !Double.isNaN(maxPylonMassKg)
                  ? RangesKt.coerceIn((int)(maxPylonMassKg / (massKg * RangesKt.coerceAtLeast(capacity, 1))), 1, 512)
                  : 1;
               return Math.min(massCap, RangesKt.coerceIn(mountLimit, 1, 512));
            }
         }

         if (fixedRackCount != null && AUTHORED_FIXED_RACK_CATEGORIES.contains(category)) {
            boolean var26;
            label116: {
               if (selectionMassKg != null) {
                  double var20 = selectionMassKg;
                  if (Double.isInfinite(var20) || Double.isNaN(var20) || !(selectionMassKg > 0.0)) {
                     var26 = false;
                     break label116;
                  }
               }

               var26 = true;
            }

            if (!var26) {
               String var24 = "Failed requirement.";
               throw new IllegalArgumentException(var24.toString());
            } else if (!new IntRange(1, 12).contains(fixedRackCount)) {
               String var23 = "Failed requirement.";
               throw new IllegalArgumentException(var23.toString());
            } else {
               return fixedRackCount;
            }
         } else if (!FIXED_RACK_CATEGORIES.contains(category)) {
            return 1;
         } else {
            boolean var10000;
            label117: {
               if (selectionMassKg != null) {
                  double var18 = selectionMassKg;
                  if (Double.isInfinite(var18) || Double.isNaN(var18) || !(selectionMassKg > 0.0)) {
                     var10000 = false;
                     break label117;
                  }
               }

               var10000 = true;
            }

            if (!var10000) {
               String var22 = "Failed requirement.";
               throw new IllegalArgumentException(var22.toString());
            } else {
               int rounds = RangesKt.coerceAtLeast(capacity, 1);
               int weaponLimit = RangesKt.coerceIn(Math.min(aircraftLimit, Math.min(mountLimit, storeLimit)), 1, 12);
               return RangesKt.coerceAtLeast(weaponLimit / rounds, 1);
            }
         }
      }
   }

   // $VF: synthetic method
   public static int maxCopies$default(
      AircraftPylonRacks var0,
      int var1,
      int var2,
      int var3,
      String var4,
      int var5,
      double var6,
      double var8,
      boolean var10,
      double var11,
      Double var13,
      Integer var14,
      int var15,
      Object var16
   ) {
      if ((var15 & 128) != 0) {
         var10 = false;
      }

      if ((var15 & 256) != 0) {
         var11 = 0.0;
      }

      if ((var15 & 512) != 0) {
         var13 = null;
      }

      if ((var15 & 1024) != 0) {
         var14 = null;
      }

      return var0.maxCopies(var1, var2, var3, var4, var5, var6, var8, var10, var11, var13, var14);
   }

   public final int maxCopies(@NotNull JsonObject definition, @NotNull JsonObject mount, @NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = mount.get("Internal");
      boolean isInternal = var10000 != null ? var10000.getAsBoolean() : false;
      int var7;
      if (isInternal) {
         var10000 = mount.get("MaxWeaponsPerPylon");
         if (var10000 != null) {
            var7 = var10000.getAsInt();
         } else {
            var10000 = definition.get("MaxWeaponsPerPylon");
            var7 = var10000 != null ? var10000.getAsInt() : 512;
         }
      } else {
         var10000 = mount.get("MaxWeaponsPerPylon");
         var7 = var10000 != null ? var10000.getAsInt() : 12;
      }

      int mountLimit = var7;
      JsonElement var10001 = definition.get("MaxWeaponsPerPylon");
      int var10 = var10001 != null ? var10001.getAsInt() : 1;
      JsonElement var10003 = store.get("MaxPerPylon");
      int var11 = var10003 != null ? var10003.getAsInt() : 1;
      String var10004 = store.get("Category").getAsString();
      Intrinsics.checkNotNullExpressionValue(var10004, "getAsString(...)");
      JsonElement var10005 = store.get("Capacity");
      int var12 = var10005 != null ? var10005.getAsInt() : 1;
      JsonElement var10006 = store.get("MassKg");
      double var13 = var10006 != null ? var10006.getAsDouble() : 0.0;
      JsonElement var10007 = mount.get("MaxPylonMassKg");
      double var14;
      if (var10007 != null) {
         var14 = var10007.getAsDouble();
      } else {
         var10007 = definition.get("MaxPylonMassKg");
         var14 = var10007 != null ? var10007.getAsDouble() : Double.POSITIVE_INFINITY;
      }

      JsonElement var10009 = store.get("RackMassKg");
      double var16 = var10009 != null ? var10009.getAsDouble() : 0.0;
      JsonElement var10010 = store.get("SelectionMassKg");
      Double var17 = var10010 != null ? var10010.getAsDouble() : null;
      JsonElement var10011 = store.get("FixedRackCount");
      return this.maxCopies(var10, mountLimit, var11, var10004, var12, var13, var14, isInternal, var16, var17, var10011 != null ? var10011.getAsInt() : null);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 offset(int copy, int copies, @NotNull Vec3 spacing, @Nullable Integer rackColumns) {
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      if ((1 <= copies ? copies >= 513 : true) || (0 <= copy ? copy >= copies : true)) {
         String var9 = "Failed requirement.";
         throw new IllegalArgumentException(var9.toString());
      } else if (rackColumns != null && !new IntRange(1, 12).contains(rackColumns)) {
         String var8 = "Failed requirement.";
         throw new IllegalArgumentException(var8.toString());
      } else if (copies == 3 && rackColumns == null) {
         return switch (copy) {
            case 0 -> new Vec3(-spacing.x * 0.5, 0.0, 0.0);
            case 1 -> new Vec3(spacing.x * 0.5, 0.0, 0.0);
            default -> new Vec3(0.0, -spacing.y, 0.0);
         };
      } else {
         int columns = Math.min(copies, rackColumns != null ? rackColumns : 3);
         int row = copy / columns;
         int rowSize = Math.min(columns, copies - row * columns);
         return new Vec3((copy % columns - (rowSize - 1) * 0.5) * spacing.x, -row * spacing.y, -row * spacing.z);
      }
   }

   // $VF: synthetic method
   public static Vec3 offset$default(AircraftPylonRacks var0, int var1, int var2, Vec3 var3, Integer var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.offset(var1, var2, var3, var4);
   }

   @NotNull
   public final Vec3 spacing(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      Vec3 var10000 = AircraftArmamentRegistry.INSTANCE.vector(store.get("RackSpacing"));
      if (var10000 == null) {
         var10000 = new Vec3(0.6, 0.4, 0.0);
      }

      return var10000;
   }

   private final String registeredId(JsonObject store) {
      Iterable $this$firstOrNull$iv = AircraftArmamentRegistry.INSTANCE.getStores().entrySet();
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var4.hasNext()) {
            Object element$iv = var4.next();
            Entry it = (Entry)element$iv;
            int $i$a$_firstOrNull_AircraftPylonRacks$registeredId$1 = 0;
            if (it.getValue() != store) {
               continue;
            }

            var10000 = (Entry)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = var10000;
      if (var10000 != null) {
         ResourceLocation var9 = (ResourceLocation)var10000.getKey();
         if (var9 != null) {
            return var9.toString();
         }
      }

      return null;
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftStoreAttachment var10000 = AircraftStoreAttachment.INSTANCE;
      List var10001 = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
      List var10002 = AircraftStoreAttachment.INSTANCE.stations(mount);
      boolean var10003 = mount.has("Left");
      JsonElement var10004 = mount.get("Internal");
      boolean var5 = var10004 != null ? var10004.getAsBoolean() : false;
      AircraftStoreAttachment.Anchors var10005 = AircraftStoreAttachment.INSTANCE.anchors(store);
      AircraftStoreAttachment.RackAdapter var10006 = AircraftStoreAttachment.adapter$default(
         AircraftStoreAttachment.INSTANCE, mount, store, storeId, null, 8, null
      );
      Vec3 var10008 = this.spacing(store);
      JsonElement var10009 = store.get("RackColumns");
      return var10000.layout(
         var10001,
         var10002,
         var10003,
         var5,
         var10005,
         var10006,
         copies,
         var10008,
         var10009 != null ? var10009.getAsInt() : null,
         storeId,
         AircraftStoreAttachment.prefersAdapter$default(AircraftStoreAttachment.INSTANCE, mount, store, storeId, null, 8, null),
         this.only(mount, store),
         AircraftStoreAttachment.pylonAdapter$default(AircraftStoreAttachment.INSTANCE, mount, null, null, 6, null)
      );
   }

   // $VF: synthetic method
   public static AircraftStoreAttachment.Layout layout$default(
      AircraftPylonRacks var0, JsonObject var1, JsonObject var2, int var3, String var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = var0.registeredId(var2);
      }

      return var0.layout(var1, var2, var3, var4);
   }

   @Nullable
   public final Integer only(@NotNull JsonObject mount, @NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      List var4 = AircraftArmamentRegistry.INSTANCE.storePositions(mount, store);
      int $i$a$_takeIf_AircraftPylonRacks$only$1 = 0;
      List var3 = var4.size() < AircraftArmamentRegistry.INSTANCE.mountPositions(mount).size() ? var4 : null;
      return var3 != null ? (Integer)CollectionsKt.single(var3) : null;
   }

   private final AircraftStoreAttachment.Placement placement(JsonObject mount, JsonObject store, int copies, int fired, String storeId) {
      List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
      JsonElement var10000 = store.get("Capacity");
      int capacity = var10000 != null ? var10000.getAsInt() : 1;
      if (0 <= fired ? fired >= capacity * positions.size() * copies : true) {
         String var16 = "Failed requirement.";
         throw new IllegalArgumentException(var16.toString());
      } else {
         boolean var21 = false;
         boolean isInternal;
         label101: {
            var10000 = mount.get("Internal");
            isInternal = var10000 != null ? var10000.getAsBoolean() : false;
            if (isInternal) {
               var $this$any$iv = AircraftStoreAttachment.INSTANCE.stations(mount);
               int $i$f$any = 0;
               boolean var20;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var20 = false;
               } else {
                  label102: {
                     for (Object element$iv : $this$any$iv) {
                        List it = (List)element$iv;
                        int $i$a$_any_AircraftPylonRacks$placement$hasInternalStations$1 = 0;
                        if (!it.isEmpty()) {
                           var20 = true;
                           break label102;
                        }
                     }

                     var20 = false;
                  }
               }

               if (var20 || AircraftStoreAttachment.adapter$default(AircraftStoreAttachment.INSTANCE, mount, store, storeId, null, 8, null) != null) {
                  var21 = true;
                  break label101;
               }
            }

            var21 = false;
         }

         boolean hasInternalStations = var21;
         int effectiveCopies = isInternal && !hasInternalStations ? 1 : copies;
         int slot = isInternal && !hasInternalStations
            ? fired % positions.size()
            : fired / positions.size() % effectiveCopies * positions.size() + fired % positions.size();
         return this.layout(mount, store, effectiveCopies, storeId).getPlacements().get(slot);
      }
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchPosition(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return this.placement(mount, store, copies, fired, storeId).getPoint();
   }

   // $VF: synthetic method
   public static Vec3 launchPosition$default(AircraftPylonRacks var0, JsonObject var1, JsonObject var2, int var3, int var4, String var5, int var6, Object var7) {
      if ((var6 & 16) != 0) {
         var5 = var0.registeredId(var2);
      }

      return var0.launchPosition(var1, var2, var3, var4, var5);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchOffset(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftStoreAttachment.Placement it = this.placement(mount, store, copies, fired, storeId);
      int $i$a$_let_AircraftPylonRacks$launchOffset$1 = 0;
      Vec3 var10000 = it.getLaunch().subtract(it.getPoint());
      Intrinsics.checkNotNullExpressionValue(var10000, "let(...)");
      return var10000;
   }

   // $VF: synthetic method
   public static Vec3 launchOffset$default(AircraftPylonRacks var0, JsonObject var1, JsonObject var2, int var3, int var4, String var5, int var6, Object var7) {
      if ((var6 & 16) != 0) {
         var5 = var0.registeredId(var2);
      }

      return var0.launchOffset(var1, var2, var3, var4, var5);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchPoint(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return this.placement(mount, store, copies, fired, storeId).getLaunch();
   }

   // $VF: synthetic method
   public static Vec3 launchPoint$default(AircraftPylonRacks var0, JsonObject var1, JsonObject var2, int var3, int var4, String var5, int var6, Object var7) {
      if ((var6 & 16) != 0) {
         var5 = var0.registeredId(var2);
      }

      return var0.launchPoint(var1, var2, var3, var4, var5);
   }

   @JvmOverloads
   public final int maxCopies(
      int aircraftLimit,
      int mountLimit,
      int storeLimit,
      @NotNull String category,
      int capacity,
      double massKg,
      double maxPylonMassKg,
      boolean internal,
      double rackMassKg,
      @Nullable Double selectionMassKg
   ) {
      Intrinsics.checkNotNullParameter(category, "category");
      return maxCopies$default(
         this, aircraftLimit, mountLimit, storeLimit, category, capacity, massKg, maxPylonMassKg, internal, rackMassKg, selectionMassKg, null, 1024, null
      );
   }

   @JvmOverloads
   public final int maxCopies(
      int aircraftLimit,
      int mountLimit,
      int storeLimit,
      @NotNull String category,
      int capacity,
      double massKg,
      double maxPylonMassKg,
      boolean internal,
      double rackMassKg
   ) {
      Intrinsics.checkNotNullParameter(category, "category");
      return maxCopies$default(
         this, aircraftLimit, mountLimit, storeLimit, category, capacity, massKg, maxPylonMassKg, internal, rackMassKg, null, null, 1536, null
      );
   }

   @JvmOverloads
   public final int maxCopies(
      int aircraftLimit, int mountLimit, int storeLimit, @NotNull String category, int capacity, double massKg, double maxPylonMassKg, boolean internal
   ) {
      Intrinsics.checkNotNullParameter(category, "category");
      return maxCopies$default(this, aircraftLimit, mountLimit, storeLimit, category, capacity, massKg, maxPylonMassKg, internal, 0.0, null, null, 1792, null);
   }

   @JvmOverloads
   public final int maxCopies(int aircraftLimit, int mountLimit, int storeLimit, @NotNull String category, int capacity, double massKg, double maxPylonMassKg) {
      Intrinsics.checkNotNullParameter(category, "category");
      return maxCopies$default(this, aircraftLimit, mountLimit, storeLimit, category, capacity, massKg, maxPylonMassKg, false, 0.0, null, null, 1920, null);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 offset(int copy, int copies, @NotNull Vec3 spacing) {
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return offset$default(this, copy, copies, spacing, null, 8, null);
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(@NotNull JsonObject mount, @NotNull JsonObject store, int copies) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return layout$default(this, mount, store, copies, null, 8, null);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchPosition(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launchPosition$default(this, mount, store, copies, fired, null, 16, null);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchOffset(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launchOffset$default(this, mount, store, copies, fired, null, 16, null);
   }

   @JvmOverloads
   @NotNull
   public final Vec3 launchPoint(@NotNull JsonObject mount, @NotNull JsonObject store, int copies, int fired) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return launchPoint$default(this, mount, store, copies, fired, null, 16, null);
   }

   static {
      String[] var0 = new String[]{"BOMB", "AIR_TO_AIR", "AIR_TO_GROUND", "LASER_GUIDED", "COMMAND_GUIDED"};
      FIXED_RACK_CATEGORIES = SetsKt.setOf(var0);
      Set var10000 = FIXED_RACK_CATEGORIES;
      var0 = new String[]{"ANTI_RADIATION", "CRUISE", "ROCKET_POD", "GUN_POD", "ECM_POD", "ELECTRONIC_SUPPORT"};
      AUTHORED_FIXED_RACK_CATEGORIES = SetsKt.plus(var10000, SetsKt.setOf(var0));
      var0 = new String[]{"ROCKET_POD", "GUN_POD", "LASER_GUIDED", "COMMAND_GUIDED"};
      MULTI_ROUND_FIXED_RACK_CATEGORIES = SetsKt.setOf(var0);
   }
}
