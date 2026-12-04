package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftDamageSections {
   @NotNull
   public static final AircraftDamageSections INSTANCE = new AircraftDamageSections();
   @NotNull
   private static final String PREFIX = "sec_";
   @NotNull
   private static final String FUSELAGE = "fuselage";
   @NotNull
   private static final String ENGINE = "engine";
   public static final int FUSELAGE_SEGMENTS = 3;
   @NotNull
   private static final double[] WING_SHARES;
   @NotNull
   private static final double[] ROTORCRAFT_WING_SHARES;
   @NotNull
   private static final double[] SURFACE_SHARES;
   private static final double ENGINE_SHARE = 0.4;
   private static final double BOMBER_ENGINE_SHARE = 0.15;
   private static final double FUSELAGE_SHARE = 1.0;
   public static final double FUSELAGE_TRANSFER = 0.5;
   public static final double TAIL_TRANSFER = 0.4;
   public static final double ENGINE_TRANSFER = 0.25;
   @NotNull
   private static final Regex FAR_MODULE = new Regex("sec_[a-z0-9_]{1,48}");
   private static final double MOUNT_MARGIN = 0.15;
   private static final double PYLON_DROP = 1.2;
   public static final double MIN_SPLASH = 1.0;
   public static final double MAX_SPLASH = 8.0;
   public static final double MISSILE_BREAK_REACH = 3.0;
   public static final double FORCE_BREAK_MIN_TNT_KG = 3.0;
   @NotNull
   private static final int[] FUSELAGE_OF_WRECK;
   public static final double KILL_BREAK_CHANCE = 0.3;
   @NotNull
   private static final String KILL_ROLLED = "SbwAircraftKillBreakRolled";
   public static final double VIOLENT_IMPACT = 35.0;
   public static final double MODERATE_IMPACT = 12.0;
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> spinClock = new WeakHashMap<>();
   private static final double ENGINE_OUT_YAW_PER_BLOCK = 6.0;
   private static final double ELEVATOR_ROLL_COUPLING = 18.0;
   private static final double WING_SECTION_LIFT = 0.03;
   private static final double WING_SECTION_ROLL = 1.5;

   private AircraftDamageSections() {
   }

   private final double transfer(AircraftDamageEngine engine) {
      return this.engineTransfer$superbwarfare(engine.getRole());
   }

   public final double engineTransfer$superbwarfare(@NotNull String role) {
      Intrinsics.checkNotNullParameter(role, "role");
      return Intrinsics.areEqual(role, "TAIL_ROTOR") ? 0.4 : 0.25;
   }

   @JvmStatic
   public static final double transfer(@NotNull AircraftDamageSurface surface) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      return Intrinsics.areEqual(surface.getKind(), "WING") ? 0.5 : 0.4;
   }

   private final int fuselageOf(AircraftDamageSurface surface) {
      return Intrinsics.areEqual(surface.getKind(), "WING") ? 1 : 2;
   }

   private final int fuselageOf(VehicleEntity vehicle, AircraftDamageEngine engine) {
      double z = (engine.getMinimum().z + engine.getMaximum().z) / 2.0;
      AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
      if (var10000 != null) {
         List var22 = var10000.getWreckSections();
         if (var22 != null) {
            List boxes = var22;
            Iterable $this$minByOrNull$iv = (Iterable)CollectionsKt.getIndices(boxes);
            int $i$f$minByOrNull = 0;
            Iterator iterator$iv = $this$minByOrNull$iv.iterator();
            Object var23;
            if (!iterator$iv.hasNext()) {
               var23 = null;
            } else {
               Object minElem$iv = iterator$iv.next();
               if (!iterator$iv.hasNext()) {
                  var23 = (Integer)minElem$iv;
               } else {
                  int i = ((Number)minElem$iv).intValue();
                  int $i$a$_minByOrNull_AircraftDamageSections$fuselageOf$nearest$1 = 0;
                  AircraftTerrainBox b = (AircraftTerrainBox)boxes.get(i);
                  double minValue$iv = Math.max(b.getMinimum().z - z, Math.max(0.0, z - b.getMaximum().z));

                  do {
                     Object e$iv = iterator$iv.next();
                     $i$a$_minByOrNull_AircraftDamageSections$fuselageOf$nearest$1 = ((Number)e$iv).intValue();
                     int $i$a$_minByOrNull_AircraftDamageSections$fuselageOf$nearest$1x = 0;
                     AircraftTerrainBox bx = (AircraftTerrainBox)boxes.get($i$a$_minByOrNull_AircraftDamageSections$fuselageOf$nearest$1);
                     double v$iv = Math.max(bx.getMinimum().z - z, Math.max(0.0, z - bx.getMaximum().z));
                     if (Double.compare(minValue$iv, v$iv) > 0) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                     }
                  } while (iterator$iv.hasNext());

                  var23 = (Integer)minElem$iv;
               }
            }

            var23 = var23;
            if (var23 != null) {
               int nearest = var23;
               return FUSELAGE_OF_WRECK[RangesKt.coerceAtMost(nearest, 3)];
            }

            return 1;
         }
      }

      return 1;
   }

   private final double damageEngine(VehicleEntity vehicle, AircraftDamageLayout layout, int index, double amount, DamageSource source) {
      ResourceLocation id = moduleId("engine", index);
      boolean wasAlive = !gone(vehicle, id);
      double absorbed = this.absorbInto(vehicle, id, amount);
      if (wasAlive && gone(vehicle, id)) {
         AircraftDamageEngine var10003 = (AircraftDamageEngine)CollectionsKt.getOrNull(layout.getEngines(), index);
         AircraftDamageLog.event$default(vehicle, "ENGINE_OUT", "engine=" + index + " role=" + (var10003 != null ? var10003.getRole() : null), false, 8, null);
      }

      AircraftDamageEngine var10000 = (AircraftDamageEngine)CollectionsKt.getOrNull(layout.getEngines(), index);
      if (var10000 == null) {
         return 0.0;
      } else {
         AircraftDamageEngine engine = var10000;
         double share = this.transfer(engine);
         return share > 0.0 ? damageFuselage(vehicle, this.fuselageOf(vehicle, engine), absorbed * share, source) : 0.0;
      }
   }

   @JvmStatic
   @NotNull
   public static final ResourceLocation moduleId(@NotNull String part, int index) {
      Intrinsics.checkNotNullParameter(part, "part");
      return new ResourceLocation("superbwarfare", "sec_" + part + "_" + index);
   }

   @JvmStatic
   @Nullable
   public static final AircraftDamageLayout layout(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return vehicle.computed().getAircraftDamageLayout();
   }

   @JvmStatic
   public static final boolean segmented(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return layout(vehicle) != null;
   }

   private final Pair<String, Integer> split(ResourceLocation id) {
      if (Intrinsics.areEqual(id.getNamespace(), "superbwarfare")) {
         String var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith(var10000, "sec_", false)) {
            var10000 = id.getPath();
            Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
            int cut = StringsKt.lastIndexOf$default(var10000, '_', 0, false, 6, null);
            var10000 = id.getPath();
            Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
            String var5 = var10000;
            int var6 = cut + 1;
            var10000 = var5.substring(var6);
            Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
            Integer var11 = StringsKt.toIntOrNull(var10000);
            if (var11 != null) {
               int index = var11;
               var10000 = id.getPath();
               Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
               String var4 = var10000;
               byte var7 = 4;
               var10000 = var4.substring(var7, cut);
               Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
               return TuplesKt.to(var10000, index);
            }

            return null;
         }
      }

      return null;
   }

   @JvmStatic
   @Nullable
   public static final String brokenModules(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (layout(vehicle) == null) {
         return null;
      } else {
         Iterable $this$filter$iv = moduleIds(vehicle);
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            ResourceLocation it = (ResourceLocation)element$iv$iv;
            int $i$a$_filter_AircraftDamageSections$brokenModules$1 = 0;
            if (gone(vehicle, it)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         return CollectionsKt.joinToString$default(
            (Iterable & List)destination$iv$iv, ",", null, null, 0, null, AircraftDamageSections::brokenModules$lambda$2, 30, null
         );
      }
   }

   @JvmStatic
   @NotNull
   public static final String farModuleSnapshot(@NotNull String broken) {
      Intrinsics.checkNotNullParameter(broken, "broken");
      CharSequence var10000 = broken;
      char[] $this$filter$iv = new char[]{','};
      Iterable $this$filter$ivx = StringsKt.split$default(var10000, $this$filter$iv, false, 0, 6, null);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$ivx) {
         String it = (String)element$iv$iv;
         int $i$a$_filter_AircraftDamageSections$farModuleSnapshot$1 = 0;
         if (FAR_MODULE.matches(it)) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return CollectionsKt.joinToString$default(
         CollectionsKt.sorted(CollectionsKt.take(CollectionsKt.distinct((Iterable & List)destination$iv$iv), 128)),
         ";",
         null,
         null,
         0,
         null,
         AircraftDamageSections::farModuleSnapshot$lambda$4,
         30,
         null
      );
   }

   @JvmStatic
   @NotNull
   public static final List<ResourceLocation> moduleIds(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         AircraftDamageLayout layout = var10000;
         Iterable $this$map$iv = (Iterable)RangesKt.until(0, 3);
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;
         Iterator var7 = $this$map$iv.iterator();

         while (var7.hasNext()) {
            int item$iv$iv = ((IntIterator)var7).nextInt();
            int $i$a$_map_AircraftDamageSections$moduleIds$1 = 0;
            destination$iv$iv.add(moduleId("fuselage", item$iv$iv));
         }

         var var39 = (Collection & List)destination$iv$iv;
         $this$map$iv = (Iterable)CollectionsKt.getIndices(layout.getEngines());
         Collection var21 = var39;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         $i$f$mapTo = 0;
         var7 = $this$map$iv.iterator();

         while (var7.hasNext()) {
            int item$iv$iv = ((IntIterator)var7).nextInt();
            int $i$a$_map_AircraftDamageSections$moduleIds$2 = 0;
            destination$iv$iv.add(moduleId("engine", item$iv$iv));
         }

         Collection var40 = CollectionsKt.plus(var21, (Iterable & List)destination$iv$iv);
         $this$map$iv = layout.getSurfaces();
         var21 = var40;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$iv : $this$map$iv) {
            AircraftDamageSurface s = (AircraftDamageSurface)element$iv$iv;
            int $i$a$_flatMap_AircraftDamageSections$moduleIds$3 = 0;
            Iterable $this$map$ivx = (Iterable)CollectionsKt.getIndices(s.getSections());
            int $i$f$mapx = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
            int $i$f$mapTox = 0;
            Iterator var16 = $this$map$ivx.iterator();

            while (var16.hasNext()) {
               int item$iv$iv = ((IntIterator)var16).nextInt();
               int $i$a$_map_AircraftDamageSections$moduleIds$3$1 = 0;
               destination$iv$ivx.add(moduleId(s.getId(), item$iv$iv));
            }

            var list$iv$iv = (Iterable & List)destination$iv$ivx;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         return CollectionsKt.plus(var21, (Iterable & List)destination$iv$iv);
      }
   }

   private final Double share(AircraftDamageLayout layout, String part, int index, boolean rotorcraft) {
      Double var10000;
      if (Intrinsics.areEqual(part, "fuselage")) {
         var10000 = (0 <= index ? index < 3 : false) ? 1.0 : null;
      } else if (Intrinsics.areEqual(part, "engine")) {
         var10000 = (0 <= index ? index < layout.getEngines().size() : false) ? layout.getBomber() ? 0.15 : 0.4 : null;
      } else {
         Object var16 = null;
         Iterable $this$firstOrNull$iv = layout.getSurfaces();
         int $i$f$firstOrNull = 0;
         Iterator it = $this$firstOrNull$iv.iterator();

         while (true) {
            if (!it.hasNext()) {
               var16 = null;
               break;
            }

            Object element$iv = it.next();
            AircraftDamageSurface itx = (AircraftDamageSurface)element$iv;
            int $i$a$_firstOrNull_AircraftDamageSections$share$1 = 0;
            if (Intrinsics.areEqual(itx.getId(), part)) {
               var16 = element$iv;
               break;
            }
         }

         AircraftDamageSurface var17 = (AircraftDamageSurface)var16;
         if ((AircraftDamageSurface)var16 != null) {
            AircraftDamageSurface var12 = var17;
            int $i$a$_takeIf_AircraftDamageSections$share$2 = 0;
            AircraftDamageSurface var18 = (0 <= index ? index < var12.getSections().size() : false) ? var12 : null;
            if (var18 != null) {
               AircraftDamageSurface itx = var18;
               $i$a$_takeIf_AircraftDamageSections$share$2 = 0;
               return ArraysKt.getOrNull(
                  Intrinsics.areEqual(itx.getKind(), "WING") ? (rotorcraft ? ROTORCRAFT_WING_SHARES : WING_SHARES) : SURFACE_SHARES, index
               );
            }
         }

         var10000 = null;
      }

      return var10000;
   }

   // $VF: synthetic method
   static Double share$default(AircraftDamageSections var0, AircraftDamageLayout var1, String var2, int var3, boolean var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = false;
      }

      return var0.share(var1, var2, var3, var4);
   }

   @JvmStatic
   @Nullable
   public static final VehicleModuleDefinition definition(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         AircraftDamageLayout layout = var10000;
         Pair var8 = INSTANCE.split(id);
         if (var8 == null) {
            return null;
         } else {
            Pair var3 = var8;
            String part = (String)var3.component1();
            int index = ((Number)var3.component2()).intValue();
            Double var9 = INSTANCE.share(layout, part, index, vehicle.getVehicleType() == VehicleType.HELICOPTER);
            if (var9 != null) {
               double fraction = var9;
               return new VehicleModuleDefinition(id, (float)(vehicle.getMaxHealth() * fraction), null, 4, null);
            } else {
               return null;
            }
         }
      }
   }

   @JvmStatic
   public static final boolean gone(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleState var10000 = vehicle.getVehicleModuleState(id);
      return var10000 != null ? var10000.getDestroyed() : false;
   }

   private final boolean gone(VehicleEntity vehicle, AircraftDamageSurface surface, int index) {
      return gone(vehicle, moduleId(surface.getId(), index));
   }

   private final void destroy(VehicleEntity vehicle, ResourceLocation id) {
      VehicleModuleState var10000 = vehicle.getVehicleModuleState(id);
      if (var10000 != null) {
         VehicleModuleState state = var10000;
         if (!state.getDestroyed()) {
            vehicle.damageVehicleModule(id, state.getMaxHealth() * 2.0 + 1.0);
            vehicle.refreshSectionCollision$superbwarfare();
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleModuleState writeModuleState(
      @NotNull VehicleEntity vehicle,
      @NotNull ResourceLocation id,
      double health,
      boolean destroyed,
      @NotNull Function3<? super ResourceLocation, ? super Double, ? super Boolean, VehicleModuleState> write
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(write, "write");
      return vehicle.level().isClientSide
         ? (VehicleModuleState)write.invoke(id, health, destroyed)
         : AircraftTailMount.INSTANCE
            .write(
               layout(vehicle),
               id,
               health,
               destroyed,
               _a0 -> AircraftDamageSections.writeModuleState$lambda$12(vehicle, _a0),
               (_a0, _a1) -> AircraftDamageSections.writeModuleState$lambda$13(write, id, _a0, _a1),
               _a0 -> AircraftDamageSections.writeModuleState$lambda$14(vehicle, _a0),
               _a0 -> AircraftDamageSections.writeModuleState$lambda$15(vehicle, _a0)
            );
   }

   private final void reportTailMount(VehicleEntity vehicle, AircraftTailMount.Event event) {
      if (event instanceof AircraftTailMount.Event.Carried) {
         AircraftDamageLog.event$default(
            vehicle,
            "TAIL_CARRIED",
            "carrier="
               + ((AircraftTailMount.Event.Carried)event).getCarrier().getPath()
               + " elevators="
               + CollectionsKt.joinToString$default(
                  ((AircraftTailMount.Event.Carried)event).getElevators(),
                  ",",
                  null,
                  null,
                  0,
                  null,
                  AircraftDamageSections::reportTailMount$lambda$16,
                  30,
                  null
               ),
            false,
            8,
            null
         );
      } else {
         if (!(event instanceof AircraftTailMount.Event.Refused)) {
            throw new NoWhenBranchMatchedException();
         }

         Mod.LOGGER
            .error(
               "[Aircraft Damage] TAIL_MOUNT_REFUSED aircraft={} module={} asked health={} destroyed={}: its carrier {} is broken, so it stays broken at 0. Repair the fin section first.",
               ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()),
               ((AircraftTailMount.Event.Refused)event).getModule().getPath(),
               ((AircraftTailMount.Event.Refused)event).getHealth(),
               ((AircraftTailMount.Event.Refused)event).getDestroyed(),
               ((AircraftTailMount.Event.Refused)event).getCarrier().getPath()
            );
      }
   }

   @JvmStatic
   public static final void enforceTailMount(@NotNull VehicleEntity vehicle, @NotNull String cause) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(cause, "cause");
      if (!vehicle.level().isClientSide) {
         AircraftDamageLayout var10000 = layout(vehicle);
         if (var10000 != null) {
            AircraftDamageLayout layout = var10000;
            List elevators = AircraftTailMount.owed(layout, _a0 -> AircraftDamageSections.enforceTailMount$lambda$17(vehicle, _a0));
            if (!elevators.isEmpty()) {
               Iterable $this$forEach$iv = elevators;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  ResourceLocation it = (ResourceLocation)element$iv;
                  int $i$a$_forEach_AircraftDamageSections$enforceTailMount$1 = 0;
                  INSTANCE.destroy(vehicle, it);
               }

               AircraftDamageLog.event$default(
                  vehicle,
                  "TAIL_CARRIED",
                  "cause="
                     + cause
                     + " elevators="
                     + CollectionsKt.joinToString$default(elevators, ",", null, null, 0, null, AircraftDamageSections::enforceTailMount$lambda$19, 30, null),
                  false,
                  8,
                  null
               );
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final List<AircraftTerrainBox> goneBoxes(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         AircraftDamageLayout layout = var10000;
         Iterable $this$flatMap$iv = layout.getSurfaces();
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$iv) {
            AircraftDamageSurface s = (AircraftDamageSurface)element$iv$iv;
            int $i$a$_flatMap_AircraftDamageSections$goneBoxes$1 = 0;
            Iterable $this$filterIndexed$iv = s.getSections();
            int $i$f$filterIndexed = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$filterIndexedTo = 0;
            int $i$f$forEachIndexed = 0;
            int index$iv$iv$iv = 0;

            for (Object item$iv$iv$iv : $this$filterIndexed$iv) {
               int var21 = index$iv$iv$iv++;
               if (var21 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$filterIndexedTo$1$iv$iv = 0;
               int $i$a$_filterIndexed_AircraftDamageSections$goneBoxes$1$1 = 0;
               if (INSTANCE.gone(vehicle, s, var21)) {
                  destination$iv$ivx.add(item$iv$iv$iv);
               }
            }

            var list$iv$iv = (Iterable & List)destination$iv$ivx;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         return (List<AircraftTerrainBox>)destination$iv$iv;
      }
   }

   @JvmStatic
   @NotNull
   public static final List<AircraftTerrainBox> surfaceBoxes(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 != null) {
         List var11 = var10000.getSurfaces();
         if (var11 != null) {
            Iterable $this$flatMap$iv = var11;
            int $i$f$flatMap = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$flatMapTo = 0;

            for (Object element$iv$iv : $this$flatMap$iv) {
               AircraftDamageSurface it = (AircraftDamageSurface)element$iv$iv;
               int $i$a$_flatMap_AircraftDamageSections$surfaceBoxes$1 = 0;
               Iterable list$iv$iv = it.getSections();
               CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
            }

            return (List<AircraftTerrainBox>)destination$iv$iv;
         }
      }

      return CollectionsKt.emptyList();
   }

   @JvmStatic
   public static final boolean onBrokenSection(@NotNull VehicleEntity vehicle, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(point, "point");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return false;
      } else {
         AircraftDamageLayout layout = var10000;

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            Iterator var5 = surface.getSections().iterator();
            int var6 = 0;

            while (var5.hasNext()) {
               int index = var6++;
               AircraftTerrainBox box = (AircraftTerrainBox)var5.next();
               if (!Intrinsics.areEqual(surface.getKind(), "WING")) {
                  break;
               }

               if (INSTANCE.gone(vehicle, surface, index)) {
                  Vec3 min = box.getMinimum();
                  Vec3 max = box.getMaximum();
                  double var11 = min.x - 0.15;
                  double var13 = max.x + 0.15;
                  double var15 = point.x;
                  if (var11 <= var15 ? var15 <= var13 : false) {
                     var11 = min.z - 0.15;
                     var13 = max.z + 0.15;
                     var15 = point.z;
                     if (var11 <= var15 ? var15 <= var13 : false) {
                        var11 = min.y - 1.2;
                        var13 = max.y + 0.15;
                        var15 = point.y;
                        if (var11 <= var15 ? var15 <= var13 : false) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   @JvmStatic
   public static final void tear(@NotNull VehicleEntity vehicle, @NotNull AircraftDamageSurface surface, int index) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(surface, "surface");
      int outer = index;
      int var4 = CollectionsKt.getLastIndex(surface.getSections());
      if (index <= var4) {
         while (true) {
            INSTANCE.destroy(vehicle, moduleId(surface.getId(), outer));
            if (outer == var4) {
               break;
            }

            outer++;
         }
      }

      if (Intrinsics.areEqual(surface.getKind(), "WING") && index <= 1) {
         AircraftWreckBreakup.detach$default(AircraftWreckBreakup.INSTANCE, vehicle, Intrinsics.areEqual(surface.getId(), "wing_left") ? 1 : 2, null, 4, null);
      }
   }

   @JvmStatic
   public static final double fraction(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      Pair var10000 = INSTANCE.split(id);
      if (Intrinsics.areEqual(var10000 != null ? (String)var10000.getFirst() : null, "fuselage")) {
         return gone(vehicle, id) ? 0.0 : fuselageFraction(vehicle);
      } else {
         VehicleModuleState var3 = vehicle.getVehicleModuleState(id);
         if (var3 == null) {
            return 1.0;
         } else {
            VehicleModuleState state = var3;
            return state.getDestroyed() ? 0.0 : (state.getMaxHealth() > 0.0F ? RangesKt.coerceIn(state.getHealth() / state.getMaxHealth(), 0.0, 1.0) : 1.0);
         }
      }
   }

   @JvmStatic
   public static final double fuselageFraction(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return vehicle.getMaxHealth() > 0.0F ? RangesKt.coerceIn(vehicle.getHealth() / vehicle.getMaxHealth(), 0.0, 1.0) : 1.0;
   }

   @JvmStatic
   public static final double weakestFuselage(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return fuselageFraction(vehicle);
   }

   @JvmStatic
   public static final double damageFuselage(@NotNull VehicleEntity vehicle, int segment, double amount, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      if (vehicle.level().isClientSide || vehicle.isWreck() || !(amount > 0.0) || Double.isInfinite(amount) || Double.isNaN(amount)) {
         return 0.0;
      } else if (!vehicle.acceptsDamageSource(source)) {
         return 0.0;
      } else {
         float before = vehicle.getHealth();
         if (amount >= before) {
            VehicleModuleState var10000 = vehicle.getVehicleModuleState(moduleId("fuselage", RangesKt.coerceIn(segment, 0, 2)));
            if (var10000 != null) {
               VehicleModuleState it = var10000;
               int $i$a$_let_AircraftDamageSections$damageFuselage$1 = 0;
               vehicle.damageVehicleModule(it.getId(), it.getMaxHealth() * 2.0 + 1.0);
            }

            checkFuselage(vehicle, source);
            return before;
         } else {
            float var6 = (float)amount;
            ResolvedVehicleModulePolicy var7 = ResolvedVehicleModulePolicy.SKIP_NATIVE;
            vehicle.applyResolvedDamage(new ResolvedVehicleDamageRequest(source, var6, var7, null, false, false, 40, null));
            return before - vehicle.getHealth();
         }
      }
   }

   @JvmStatic
   public static final void checkFuselage(@NotNull VehicleEntity vehicle, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      if (!vehicle.level().isClientSide && !vehicle.isWreck()) {
         Iterable $this$firstOrNull$iv = (Iterable)RangesKt.until(0, 3);
         int $i$f$firstOrNull = 0;
         Iterator index = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (index.hasNext()) {
               Object element$iv = index.next();
               int it = ((Number)element$iv).intValue();
               int $i$a$_firstOrNull_AircraftDamageSections$checkFuselage$broken$1 = 0;
               if (!gone(vehicle, moduleId("fuselage", it))) {
                  continue;
               }

               var10000 = (Integer)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         var10000 = var10000;
         if (var10000 != null) {
            int broken = var10000;
            AircraftDamageLayout var18 = layout(vehicle);
            if (var18 != null) {
               AircraftDamageLayout layout = var18;
               if (broken >= 1) {
                  for (AircraftDamageSurface surface : layout.getSurfaces()) {
                     if (!Intrinsics.areEqual(surface.getKind(), "WING")) {
                        int indexx = 0;

                        for (int var16 = surface.getSections().size(); indexx < var16; indexx++) {
                           INSTANCE.destroy(vehicle, moduleId(surface.getId(), indexx));
                        }
                     }
                  }
               }

               for (int indexx = broken; indexx < 3; indexx++) {
                  INSTANCE.destroy(vehicle, moduleId("fuselage", indexx));
               }

               Vec3 var10001 = vehicle.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
               AircraftWreckBreakup.recordMomentum(vehicle, var10001);
               float var12 = vehicle.getMaxHealth();
               ResolvedVehicleModulePolicy var14 = ResolvedVehicleModulePolicy.SKIP_NATIVE;
               vehicle.applyResolvedDamage(new ResolvedVehicleDamageRequest(source, var12, var14, null, false, true, 24, null));
               if (vehicle.getAircraftWreckImpactTime() < 0L) {
                  vehicle.setAircraftWreckImpactTime(vehicle.level().getGameTime());
               }

               AircraftDamageLog.event$default(vehicle, "FUSELAGE_BREAK", "segment=" + broken, false, 8, null);
            }
         }
      }
   }

   @NotNull
   public final List<AircraftDamageSections.BlastTarget> blastTargets$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull Vec3 center) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         Object var49 = null;
         AircraftDamageLayout layout = var10000;
         Vector3d local = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(1.0F)).invert().transformPosition(new Vector3d(center.x, center.y, center.z));
         ArrayList out = new ArrayList();

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            Iterator $i$f$sortedBy = surface.getSections().iterator();
            int index = 0;

            while ($i$f$sortedBy.hasNext()) {
               int indexx = index++;
               AircraftTerrainBox box = (AircraftTerrainBox)$i$f$sortedBy.next();
               ResourceLocation id = moduleId(surface.getId(), indexx);
               if (!gone(vehicle, id)) {
                  out.add(new AircraftDamageSections.BlastTarget(id, blastTargets$distance(local, box.getMinimum(), box.getMaximum())));
               }
            }
         }

         Object fuselage = null;
         AircraftTerrainContact var46 = vehicle.computed().getAircraftTerrainContact();
         if (var46 != null) {
            List var47 = var46.getWreckSections();
            if (var47 != null) {
               Iterable $this$forEachIndexed$iv = var47;
               int $i$f$forEachIndexed = 0;
               int index$iv = 0;

               for (Object item$iv : $this$forEachIndexed$iv) {
                  int var14 = index$iv++;
                  if (var14 < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }

                  AircraftTerrainBox box = (AircraftTerrainBox)item$iv;
                  int $i$a$_forEachIndexed_AircraftDamageSections$blastTargets$1 = 0;
                  double d = blastTargets$distance(local, box.getMinimum(), box.getMaximum());
                  if (fuselage == null || d < ((AircraftDamageSections.BlastTarget)fuselage).getDistance()) {
                     fuselage = new AircraftDamageSections.BlastTarget(moduleId("fuselage", FUSELAGE_OF_WRECK[RangesKt.coerceAtMost(var14, 3)]), d);
                  }
               }
            }
         }

         Collection var26;
         label106: {
            var26 = out;
            if (fuselage != null) {
               int $i$a$_let_AircraftDamageSections$blastTargets$2 = 0;
               var49 = AircraftDamageSections.BlastTarget.copy$default(
                  (AircraftDamageSections.BlastTarget)fuselage, null, ((AircraftDamageSections.BlastTarget)fuselage).getDistance() + 0.01, 1, null
               );
               if (var49 != null) {
                  break label106;
               }
            }

            ResourceLocation var50 = moduleId("fuselage", 1);
            Iterable var36 = out;
            ResourceLocation var21 = var50;
            Iterator var40 = var36.iterator();
            Double var51;
            if (!var40.hasNext()) {
               var51 = null;
            } else {
               AircraftDamageSections.BlastTarget it = (AircraftDamageSections.BlastTarget)var40.next();
               int $i$a$_minOfOrNull_AircraftDamageSections$blastTargets$3 = 0;
               double var43 = it.getDistance();

               while (var40.hasNext()) {
                  AircraftDamageSections.BlastTarget itx = (AircraftDamageSections.BlastTarget)var40.next();
                  int $i$a$_minOfOrNull_AircraftDamageSections$blastTargets$3x = 0;
                  double var19 = itx.getDistance();
                  var43 = Math.min(var43, var19);
               }

               var51 = var43;
            }

            double var22 = var51 != null ? var51 : 0.0;
            var49 = new AircraftDamageSections.BlastTarget(var21, var22);
         }

         var26.add(var49);
         Iterator var27 = layout.getEngines().iterator();
         int $i$f$sortedBy = 0;

         while (var27.hasNext()) {
            int index = $i$f$sortedBy++;
            AircraftDamageEngine engine = (AircraftDamageEngine)var27.next();
            ResourceLocation id = moduleId("engine", index);
            if (!gone(vehicle, id)) {
               out.add(new AircraftDamageSections.BlastTarget(id, blastTargets$distance(local, engine.getMinimum(), engine.getMaximum())));
            }
         }

         Iterable $this$sortedBy$iv = out;
         $i$f$sortedBy = 0;
         return CollectionsKt.sortedWith($this$sortedBy$iv, new AircraftDamageSections$blastTargets$$inlined$sortedBy$1());
      }
   }

   @JvmStatic
   @Nullable
   public static final Double distanceTo(@NotNull VehicleEntity vehicle, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(point, "point");
      AircraftDamageSections.BlastTarget var10000 = (AircraftDamageSections.BlastTarget)CollectionsKt.firstOrNull(
         INSTANCE.blastTargets$superbwarfare(vehicle, point)
      );
      return var10000 != null ? var10000.getDistance() : null;
   }

   @JvmStatic
   public static final double splashRadius(double severeRadius) {
      return !Double.isInfinite(severeRadius) && !Double.isNaN(severeRadius) ? RangesKt.coerceIn(severeRadius, 1.0, 8.0) : 1.0;
   }

   @NotNull
   public final Map<ResourceLocation, Double> splash$superbwarfare(
      @NotNull List<AircraftDamageSections.BlastTarget> targets, double total, double radius, @NotNull Set<? extends ResourceLocation> struck
   ) {
      Intrinsics.checkNotNullParameter(targets, "targets");
      Intrinsics.checkNotNullParameter(struck, "struck");
      if (!targets.isEmpty() && total > 0.0 && !Double.isInfinite(total) && !Double.isNaN(total)) {
         Iterator var10 = targets.iterator();
         if (!var10.hasNext()) {
            throw new NoSuchElementException();
         } else {
            AircraftDamageSections.BlastTarget it = (AircraftDamageSections.BlastTarget)var10.next();
            int $i$a$_minOf_AircraftDamageSections$splash$nearest$1 = 0;
            double $i$f$associate = it.getDistance();

            while (var10.hasNext()) {
               AircraftDamageSections.BlastTarget itx = (AircraftDamageSections.BlastTarget)var10.next();
               int $i$a$_minOf_AircraftDamageSections$splash$nearest$1x = 0;
               double destination$iv$iv = itx.getDistance();
               $i$f$associate = Math.min($i$f$associate, destination$iv$iv);
            }

            double nearest = $i$f$associate;
            double r = radius > 0.0 && !Double.isInfinite(radius) && !Double.isNaN(radius) ? radius : 1.0;
            Iterable $this$associate$iv = targets;
            int $i$f$associatex = 0;
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
            Map destination$iv$iv = new LinkedHashMap(capacity$iv);
            int $i$f$associateTo = 0;

            for (Object element$iv$iv : $this$associate$iv) {
               AircraftDamageSections.BlastTarget itx = (AircraftDamageSections.BlastTarget)element$iv$iv;
               int $i$a$_associate_AircraftDamageSections$splash$weights$1 = 0;
               double it$iv$iv = RangesKt.coerceAtLeast(1.0 - (itx.getDistance() - nearest) / r, 0.0);
               ResourceLocation var25 = itx.getId();
               int $i$a$_let_AircraftDamageSections$splash$weights$1$1 = 0;
               Pair var27 = TuplesKt.to(var25, it$iv$iv * it$iv$iv);
               destination$iv$iv.put(var27.getFirst(), var27.getSecond());
            }

            double sum = CollectionsKt.sumOfDouble(destination$iv$iv.values());
            if (!(sum > 0.0)) {
               return MapsKt.emptyMap();
            } else {
               int $i$f$filter = 0;
               Map destination$iv$ivx = new LinkedHashMap();
               int $i$f$filterTo = 0;

               for (Entry element$iv$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)destination$iv$iv.entrySet()) {
                  int $i$a$_filter_AircraftDamageSections$splash$1 = 0;
                  if (((Number)element$iv$iv.getValue()).doubleValue() > 0.0 && !struck.contains(element$iv$iv.getKey())) {
                     destination$iv$ivx.put(element$iv$iv.getKey(), element$iv$iv.getValue());
                  }
               }

               $i$f$filter = 0;
               Map destination$iv$ivxx = new LinkedHashMap(MapsKt.mapCapacity(destination$iv$ivx.size()));
               $i$f$filterTo = 0;
               Iterable $this$associateByTo$iv$iv$iv = destination$iv$ivx.entrySet();
               int $i$f$associateByTo = 0;

               for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
                  Entry var49 = (Entry)element$iv$iv$iv;
                  int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
                  Object var10001 = var49.getKey();
                  Entry var51 = (Entry)element$iv$iv$iv;
                  Object var29 = var10001;
                  int $i$a$_mapValues_AircraftDamageSections$splash$2 = 0;
                  Double var30 = total * ((Number)var51.getValue()).doubleValue() / sum;
                  destination$iv$ivxx.put(var29, var30);
               }

               return destination$iv$ivxx;
            }
         }
      } else {
         return MapsKt.emptyMap();
      }
   }

   // $VF: synthetic method
   public static Map splash$superbwarfare$default(AircraftDamageSections var0, List var1, double var2, double var4, Set var6, int var7, Object var8) {
      if ((var7 & 8) != 0) {
         var6 = SetsKt.emptySet();
      }

      return var0.splash$superbwarfare(var1, var2, var4, var6);
   }

   @JvmStatic
   @JvmOverloads
   public static final double blast(
      @NotNull VehicleEntity vehicle,
      @NotNull Vec3 center,
      double total,
      double severeRadius,
      @NotNull DamageSource source,
      @NotNull Set<? extends ResourceLocation> struck
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(struck, "struck");
      if (!vehicle.level().isClientSide && !vehicle.isWreck()) {
         float before = vehicle.getHealth();
         Map shares = INSTANCE.splash$superbwarfare(INSTANCE.blastTargets$superbwarfare(vehicle, center), total, splashRadius(severeRadius), struck);
         double dealt = 0.0;

         for (Entry var13 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)shares.entrySet()) {
            ResourceLocation id = (ResourceLocation)var13.getKey();
            double amount = ((Number)var13.getValue()).doubleValue();
            if (vehicle.isWreck()) {
               break;
            }

            dealt += INSTANCE.sectionBlast(vehicle, id, amount, source);
         }

         if (!shares.isEmpty()) {
            Locale var10002 = Locale.ROOT;
            Object[] var18 = new Object[]{
               total,
               splashRadius(severeRadius),
               CollectionsKt.joinToString$default(shares.entrySet(), ",", null, null, 0, null, AircraftDamageSections::blast$lambda$34, 30, null),
               before,
               vehicle.getHealth()
            };
            String var17 = String.format(var10002, "total=%.1f radius=%.1f modules=%s hull=%.1f->%.1f", var18);
            Intrinsics.checkNotNullExpressionValue(var17, "format(...)");
            AircraftDamageLog.event(vehicle, "BLAST", var17, total < 10.0);
         }

         return dealt;
      } else {
         return 0.0;
      }
   }

   // $VF: synthetic method
   public static double blast$default(VehicleEntity var0, Vec3 var1, double var2, double var4, DamageSource var6, Set var7, int var8, Object var9) {
      if ((var8 & 32) != 0) {
         var7 = SetsKt.emptySet();
      }

      return blast(var0, var1, var2, var4, var6, var7);
   }

   @JvmStatic
   @JvmOverloads
   public static final double missileBlast(
      @NotNull VehicleEntity vehicle,
      @NotNull Vec3 center,
      double hull,
      double severeRadius,
      @NotNull DamageSource source,
      double secondSection,
      double tntEquivalent
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(source, "source");
      if (!vehicle.level().isClientSide && !vehicle.isWreck() && hull > 0.0 && !Double.isInfinite(hull) && !Double.isNaN(hull)) {
         double before = vehicle.getHealth();
         List targets = INSTANCE.blastTargets$superbwarfare(vehicle, center);
         Iterator $i$f$firstOrNull = targets.iterator();

         Integer var35;
         while (true) {
            if (!$i$f$firstOrNull.hasNext()) {
               var35 = null;
               break;
            }

            label98: {
               AircraftDamageSections.BlastTarget target = (AircraftDamageSections.BlastTarget)$i$f$firstOrNull.next();
               int $i$a$_firstNotNullOfOrNull_AircraftDamageSections$missileBlast$segment$1 = 0;
               Pair var10000 = INSTANCE.split(target.getId());
               if (var10000 != null) {
                  Pair t = var10000;
                  int $i$a$_takeIf_AircraftDamageSections$missileBlast$segment$1$1 = 0;
                  Pair var33 = Intrinsics.areEqual(t.getFirst(), "fuselage") ? t : null;
                  if (var33 != null) {
                     var35 = (Integer)var33.getSecond();
                     break label98;
                  }
               }

               var35 = null;
            }

            Integer var27 = var35;
            if (var27 != null) {
               var35 = var27;
               break;
            }
         }

         int segment = var35 != null ? var35 : 1;
         blast$default(vehicle, center, hull, severeRadius, source, null, 32, null);
         if (secondSection >= 0.0) {
            Object var37 = null;
            Iterable $this$firstOrNull$iv = targets;
            int $i$f$firstOrNullx = 0;

            label84: {
               for (Object element$iv : $this$firstOrNull$iv) {
                  AircraftDamageSections.BlastTarget t = (AircraftDamageSections.BlastTarget)element$iv;
                  int $i$a$_firstOrNull_AircraftDamageSections$missileBlast$nearestSurface$1 = 0;
                  Pair var36 = INSTANCE.split(t.getId());
                  String it = var36 != null ? (String)var36.getFirst() : null;
                  int $i$a$_let_AircraftDamageSections$missileBlast$nearestSurface$1$1 = 0;
                  if (!Intrinsics.areEqual(it, "fuselage") && !Intrinsics.areEqual(it, "engine")) {
                     var37 = element$iv;
                     break label84;
                  }
               }

               var37 = null;
            }

            AircraftDamageSections.BlastTarget nearestSurface = (AircraftDamageSections.BlastTarget)var37;
            double var38;
            if (nearestSurface != null) {
               VehicleModuleState state = vehicle.getVehicleModuleState(nearestSurface.getId());
               var38 = state != null && !state.getDestroyed() ? state.getHealth() : 0.0;
            } else {
               var38 = Double.POSITIVE_INFINITY;
            }

            double nearestRemainingHp = var38;
            if (shouldForceStructuralBreak$superbwarfare(tntEquivalent, nearestRemainingHp)) {
               INSTANCE.breakNearest$superbwarfare(vehicle, targets, Math.max(splashRadius(severeRadius), 3.0), secondSection);
            }
         }

         double shortVal = hull - (before - vehicle.getHealth());
         if (!vehicle.isWreck() && shortVal > 1.0E-6) {
            damageFuselage(vehicle, segment, shortVal, source);
         }

         return vehicle.isWreck() ? before : before - vehicle.getHealth();
      } else {
         return 0.0;
      }
   }

   // $VF: synthetic method
   public static double missileBlast$default(
      VehicleEntity var0, Vec3 var1, double var2, double var4, DamageSource var6, double var7, double var9, int var11, Object var12
   ) {
      if ((var11 & 32) != 0) {
         var7 = -1.0;
      }

      if ((var11 & 64) != 0) {
         var9 = -1.0;
      }

      return missileBlast(var0, var1, var2, var4, var6, var7, var9);
   }

   @JvmStatic
   public static final boolean shouldForceStructuralBreak$superbwarfare(double tntEquivalent, double nearestRemainingHp) {
      return !Double.isInfinite(tntEquivalent) && !Double.isNaN(tntEquivalent) && tntEquivalent >= 3.0 || nearestRemainingHp <= 0.0;
   }

   public final void breakNearest$superbwarfare(
      @NotNull VehicleEntity vehicle, @NotNull List<AircraftDamageSections.BlastTarget> targets, double reach, double second
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(targets, "targets");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 != null) {
         AircraftDamageLayout layout = var10000;
         Iterable $this$firstOrNull$iv = targets;
         int $i$f$firstOrNull = 0;
         Iterator surface = $this$firstOrNull$iv.iterator();

         while (true) {
            if (surface.hasNext()) {
               Object element$iv = surface.next();
               AircraftDamageSections.BlastTarget t = (AircraftDamageSections.BlastTarget)element$iv;
               int $i$a$_firstOrNull_AircraftDamageSections$breakNearest$nearest$1 = 0;
               Pair var30 = INSTANCE.split(t.getId());
               String it = var30 != null ? (String)var30.getFirst() : null;
               int $i$a$_let_AircraftDamageSections$breakNearest$nearest$1$1 = 0;
               if (Intrinsics.areEqual(it, "fuselage") || Intrinsics.areEqual(it, "engine")) {
                  continue;
               }

               var10000 = (AircraftDamageLayout)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         AircraftDamageSections.BlastTarget var31 = (AircraftDamageSections.BlastTarget)var10000;
         if ((AircraftDamageSections.BlastTarget)var10000 != null) {
            AircraftDamageSections.BlastTarget nearest = var31;
            if (!(nearest.getDistance() > reach)) {
               Pair var32 = this.split(nearest.getId());
               if (var32 != null) {
                  Pair var9 = var32;
                  String part = (String)var9.component1();
                  $i$f$firstOrNull = ((Number)var9.component2()).intValue();
                  Iterable $this$firstOrNull$ivx = layout.getSurfaces();
                  int $i$f$firstOrNullx = 0;
                  Iterator var27 = $this$firstOrNull$ivx.iterator();

                  while (true) {
                     if (var27.hasNext()) {
                        Object element$iv = var27.next();
                        AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
                        int $i$a$_firstOrNull_AircraftDamageSections$breakNearest$surface$1 = 0;
                        if (!Intrinsics.areEqual(it.getId(), part)) {
                           continue;
                        }

                        var10000 = (AircraftDamageLayout)element$iv;
                        break;
                     }

                     var10000 = null;
                     break;
                  }

                  AircraftDamageSurface var34 = (AircraftDamageSurface)var10000;
                  if ((AircraftDamageSurface)var10000 != null) {
                     AircraftDamageSurface surfacex = var34;
                     int first = $i$f$firstOrNull > 0 && vehicle.level().random.nextDouble() < second ? $i$f$firstOrNull - 1 : $i$f$firstOrNull;
                     tear(vehicle, surfacex, first);
                     Locale var10002 = Locale.ROOT;
                     Object[] var26 = new Object[]{part, first, $i$f$firstOrNull, nearest.getDistance()};
                     String var35 = String.format(var10002, "surface=%s from=%d nearest=%d distance=%.1f", var26);
                     Intrinsics.checkNotNullExpressionValue(var35, "format(...)");
                     AircraftDamageLog.event$default(vehicle, "MISSILE_BREAK", var35, false, 8, null);
                  }
               }
            }
         }
      }
   }

   private final double sectionBlast(VehicleEntity vehicle, ResourceLocation id, double amount, DamageSource source) {
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return 0.0;
      } else {
         AircraftDamageLayout layout = var10000;
         Pair var18 = this.split(id);
         if (var18 == null) {
            return 0.0;
         } else {
            Pair var7 = var18;
            String part = (String)var7.component1();
            int index = ((Number)var7.component2()).intValue();
            if (Intrinsics.areEqual(part, "fuselage")) {
               return damageFuselage(vehicle, index, amount, source);
            } else if (Intrinsics.areEqual(part, "engine")) {
               VehicleModuleState var10001 = vehicle.getVehicleModuleState(id);
               return RangesKt.coerceAtMost(amount, var10001 != null ? var10001.getHealth() : 0.0) + this.damageEngine(vehicle, layout, index, amount, source);
            } else {
               Iterable $this$firstOrNull$iv = layout.getSurfaces();
               int $i$f$firstOrNull = 0;
               Iterator var14 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (var14.hasNext()) {
                     Object element$iv = var14.next();
                     AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
                     int $i$a$_firstOrNull_AircraftDamageSections$sectionBlast$surface$1 = 0;
                     if (!Intrinsics.areEqual(it.getId(), part)) {
                        continue;
                     }

                     var10000 = (AircraftDamageLayout)element$iv;
                     break;
                  }

                  var10000 = null;
                  break;
               }

               AircraftDamageSurface var20 = (AircraftDamageSurface)var10000;
               if ((AircraftDamageSurface)var10000 == null) {
                  return 0.0;
               } else {
                  AircraftDamageSurface surface = var20;
                  double absorbed = this.absorbInto(vehicle, id, amount);
                  if (gone(vehicle, id)) {
                     tear(vehicle, surface, index);
                  }

                  return absorbed + damageFuselage(vehicle, this.fuselageOf(surface), absorbed * transfer(surface), source);
               }
            }
         }
      }
   }

   private final double absorbInto(VehicleEntity vehicle, ResourceLocation id, double amount) {
      VehicleModuleState var10000 = vehicle.getVehicleModuleState(id);
      if (var10000 != null) {
         VehicleModuleState var7 = var10000;
         int $i$a$_takeIf_AircraftDamageSections$absorbInto$before$1 = 0;
         var10000 = !var7.getDestroyed() ? var7 : null;
         if (var10000 != null) {
            double before = var10000.getHealth();
            vehicle.damageVehicleModule(id, amount);
            return Math.min(amount, before);
         }
      }

      return 0.0;
   }

   @JvmStatic
   @NotNull
   public static final float[] debugColour(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      Pair var10000 = INSTANCE.split(id);
      if (var10000 == null) {
         return new float[]{1.0F, 1.0F, 1.0F};
      } else {
         Pair var1 = var10000;
         String part = (String)var1.component1();
         int index = ((Number)var1.component2()).intValue();
         float shade = 1.0F - 0.2F * index;
         float[] var11;
         if (StringsKt.startsWith(part, "wing", false)) {
            float[] var5 = new float[]{0.0F, 0.85F * shade, 1.0F * shade};
            var11 = var5;
         } else if (StringsKt.startsWith(part, "elevator", false)) {
            float[] var6 = new float[]{1.0F * shade, 0.85F * shade, 0.0F};
            var11 = var6;
         } else if (StringsKt.startsWith(part, "rudder", false)) {
            float[] var7 = new float[]{1.0F * shade, 0.0F, 1.0F * shade};
            var11 = var7;
         } else if (Intrinsics.areEqual(part, "tail")) {
            float[] var8 = new float[]{0.0F, 1.0F * shade, 0.2F};
            var11 = var8;
         } else if (Intrinsics.areEqual(part, "engine")) {
            float[] var9 = new float[]{1.0F, 0.1F, 0.1F};
            var11 = var9;
         } else {
            float[] var10 = new float[]{0.55F + 0.2F * index, 0.55F + 0.2F * index, 0.55F + 0.2F * index};
            var11 = var10;
         }

         return var11;
      }
   }

   @JvmStatic
   @NotNull
   public static final List<AircraftDamageSections.DebugBox> debugBoxes(@NotNull VehicleEntity vehicle, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         AircraftDamageLayout layout = var10000;
         Matrix4d frame = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(partialTick));
         Quaterniond rotation = frame.getNormalizedRotation(new Quaterniond());
         ArrayList out = new ArrayList();

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            Iterator $this$forEach$iv = surface.getSections().iterator();
            int $i$f$forEach = 0;

            while ($this$forEach$iv.hasNext()) {
               int index = $i$f$forEach++;
               AircraftTerrainBox box = (AircraftTerrainBox)$this$forEach$iv.next();
               if (!INSTANCE.gone(vehicle, surface, index)) {
                  float shade = 1.0F - 0.22F * index;
                  String var13 = surface.getKind();
                  switch (var13.hashCode()) {
                     case -1866784272:
                        if (var13.equals("RUDDER")) {
                           out.add(debugBoxes$make(frame, rotation, box.getMinimum(), box.getMaximum(), 1.0F * shade, 0.0F, 1.0F * shade));
                           continue;
                        }
                        break;
                     case 2664459:
                        if (var13.equals("WING")) {
                           out.add(debugBoxes$make(frame, rotation, box.getMinimum(), box.getMaximum(), 0.0F, 0.85F * shade, 1.0F * shade));
                           continue;
                        }
                        break;
                     case 782485742:
                        if (var13.equals("ELEVATOR")) {
                           out.add(debugBoxes$make(frame, rotation, box.getMinimum(), box.getMaximum(), 1.0F * shade, 0.85F * shade, 0.0F));
                           continue;
                        }
                  }

                  out.add(debugBoxes$make(frame, rotation, box.getMinimum(), box.getMaximum(), 0.0F, 1.0F * shade, 0.2F));
               }
            }
         }

         AircraftTerrainContact var26 = vehicle.computed().getAircraftTerrainContact();
         if (var26 != null) {
            List var27 = var26.getWreckSections();
            if (var27 != null) {
               Iterable $this$forEach$iv = var27;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  AircraftTerrainBox it = (AircraftTerrainBox)element$iv;
                  int $i$a$_forEach_AircraftDamageSections$debugBoxes$1 = 0;
                  out.add(debugBoxes$make(frame, rotation, it.getMinimum(), it.getMaximum(), 0.75F, 0.75F, 0.75F));
               }
            }
         }

         for (AircraftDamageEngine engine : layout.getEngines()) {
            Collection var17 = out;
            AircraftDamageSections.DebugBox it = debugBoxes$make(frame, rotation, engine.getMinimum(), engine.getMaximum(), 1.0F, 0.1F, 0.1F);
            int $i$a$_let_AircraftDamageSections$debugBoxes$2 = 0;
            AircraftDamageSections.DebugBox var19 = new AircraftDamageSections.DebugBox(it.box, it.red, it.green, it.blue, true);
            var17.add(var19);
         }

         return out;
      }
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation damage(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation id, double amount, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(source, "source");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         AircraftDamageLayout layout = var10000;
         if (!vehicle.level().isClientSide && !vehicle.isWreck() && amount > 0.0) {
            Pair var28 = INSTANCE.split(id);
            if (var28 == null) {
               return null;
            } else {
               Pair var6 = var28;
               String part = (String)var6.component1();
               int index = ((Number)var6.component2()).intValue();
               if (Intrinsics.areEqual(part, "fuselage")) {
                  damageFuselage(vehicle, index, amount, source);
                  return id;
               } else if (Intrinsics.areEqual(part, "engine")) {
                  INSTANCE.damageEngine(vehicle, layout, index, amount, source);
                  return id;
               } else {
                  Iterable $this$firstOrNull$iv = layout.getSurfaces();
                  int $i$f$firstOrNull = 0;
                  Iterator module = $this$firstOrNull$iv.iterator();

                  while (true) {
                     if (module.hasNext()) {
                        Object element$iv = module.next();
                        AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
                        int $i$a$_firstOrNull_AircraftDamageSections$damage$surface$1 = 0;
                        if (!Intrinsics.areEqual(it.getId(), part)) {
                           continue;
                        }

                        var10000 = (AircraftDamageLayout)element$iv;
                        break;
                     }

                     var10000 = null;
                     break;
                  }

                  AircraftDamageSurface var30 = (AircraftDamageSurface)var10000;
                  if ((AircraftDamageSurface)var10000 == null) {
                     return null;
                  } else {
                     AircraftDamageSurface surface = var30;
                     int last = CollectionsKt.getLastIndex(surface.getSections());
                     int rootCount = Intrinsics.areEqual(surface.getKind(), "WING") ? 2 : 1;
                     int var31;
                     if (index < rootCount) {
                        var31 = index;
                     } else {
                        Iterable $this$firstOrNull$ivx = (Iterable)RangesKt.downTo(last, rootCount);
                        int $i$f$firstOrNullx = 0;

                        label80: {
                           for (Object element$iv : $this$firstOrNull$ivx) {
                              int it = ((Number)element$iv).intValue();
                              int $i$a$_firstOrNull_AircraftDamageSections$damage$target$1 = 0;
                              if (!INSTANCE.gone(vehicle, surface, it)) {
                                 var10000 = (AircraftDamageLayout)element$iv;
                                 break label80;
                              }
                           }

                           var10000 = null;
                        }

                        var31 = (Integer)var10000 != null ? (Integer)var10000 : index;
                     }

                     $i$f$firstOrNull = var31;
                     ResourceLocation modulex = moduleId(part, $i$f$firstOrNull);
                     double absorbed = INSTANCE.absorbInto(vehicle, modulex, amount);
                     if (gone(vehicle, modulex) && $i$f$firstOrNull < rootCount) {
                        int outer = $i$f$firstOrNull + 1;
                        if (outer <= last) {
                           while (true) {
                              INSTANCE.destroy(vehicle, moduleId(part, outer));
                              if (outer == last) {
                                 break;
                              }

                              outer++;
                           }
                        }

                        if (Intrinsics.areEqual(surface.getKind(), "WING")) {
                           AircraftWreckBreakup.detach$default(
                              AircraftWreckBreakup.INSTANCE, vehicle, Intrinsics.areEqual(part, "wing_left") ? 1 : 2, null, 4, null
                           );
                        }
                     }

                     damageFuselage(vehicle, INSTANCE.fuselageOf(surface), absorbed * transfer(surface), source);
                     return modulex;
                  }
               }
            }
         } else {
            return null;
         }
      }
   }

   @JvmStatic
   public static final void onWingDetached(@NotNull VehicleEntity vehicle, int sides) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 != null) {
         AircraftDamageLayout layout = var10000;
         Pair[] var4 = new Pair[]{TuplesKt.to(1, "wing_left"), TuplesKt.to(2, "wing_right")};

         for (Pair var15 : CollectionsKt.listOf(var4)) {
            int bit = ((Number)var15.component1()).intValue();
            String name = (String)var15.component2();
            if ((sides & bit) != 0) {
               Iterable $this$firstOrNull$iv = layout.getSurfaces();
               int $i$f$firstOrNull = 0;
               Iterator var11 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (!var11.hasNext()) {
                     var10000 = null;
                     break;
                  }

                  Object element$iv = var11.next();
                  AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
                  int $i$a$_firstOrNull_AircraftDamageSections$onWingDetached$surface$1 = 0;
                  if (Intrinsics.areEqual(it.getId(), name)) {
                     var10000 = (AircraftDamageLayout)element$iv;
                     break;
                  }
               }

               AircraftDamageSurface var19 = (AircraftDamageSurface)var10000;
               if ((AircraftDamageSurface)var10000 != null) {
                  AircraftDamageSurface surface = var19;
                  boolean keepRoot = surface.getSections().size() > 1 && INSTANCE.gone(vehicle, surface, 1);
                  int index = 0;

                  for (int var17 = surface.getSections().size(); index < var17; index++) {
                     if (index > 0 || !keepRoot) {
                        INSTANCE.destroy(vehicle, moduleId(name, index));
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean onKilled(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return false;
      } else {
         AircraftDamageLayout layout = var10000;
         if (!vehicle.level().isClientSide && !vehicle.getPersistentData().getBoolean("SbwAircraftKillBreakRolled")) {
            vehicle.getPersistentData().putBoolean("SbwAircraftKillBreakRolled", true);
            RandomSource random = vehicle.level().random;
            ArrayList broke = new ArrayList();

            for (AircraftDamageSurface surface : layout.getSurfaces()) {
               int index = 0;

               for (int var7 = surface.getSections().size(); index < var7; index++) {
                  if (!INSTANCE.gone(vehicle, surface, index) && !(random.nextDouble() >= 0.3)) {
                     tear(vehicle, surface, index);
                     broke.add(surface.getId() + "_" + index);
                  }
               }
            }

            VehicleEntity var13 = vehicle;
            String var10001 = "KILL_BREAK";
            CharSequence var11 = CollectionsKt.joinToString$default(broke, ",", null, null, 0, null, null, 62, null);
            Object var10002;
            if (var11.length() == 0) {
               String var9 = "KILL_BREAK";
               int $i$a$_ifEmpty_AircraftDamageSections$onKilled$1 = 0;
               String var10 = "none";
               var13 = vehicle;
               var10001 = var9;
               var10002 = var10;
            } else {
               var10002 = var11;
            }

            AircraftDamageLog.event$default(var13, var10001, "broke=" + var10002, false, 8, null);
            return true;
         } else {
            return false;
         }
      }
   }

   @JvmStatic
   public static final void clearKillRoll(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      vehicle.getPersistentData().remove("SbwAircraftKillBreakRolled");
   }

   @JvmStatic
   public static final void onCrash(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 != null) {
         AircraftDamageLayout layout = var10000;

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            int index = 0;

            for (int var5 = surface.getSections().size(); index < var5; index++) {
               INSTANCE.destroy(vehicle, moduleId(surface.getId(), index));
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final AircraftDamageSections.EngineBand band(double fraction) {
      return fraction > 0.8
         ? new AircraftDamageSections.EngineBand(1.0, 1.0)
         : (
            fraction > 0.6
               ? new AircraftDamageSections.EngineBand(0.8, 0.5)
               : (
                  fraction > 0.4
                     ? new AircraftDamageSections.EngineBand(0.6, 0.25)
                     : (
                        fraction > 0.2
                           ? new AircraftDamageSections.EngineBand(0.4, 0.0)
                           : (fraction > 0.0 ? new AircraftDamageSections.EngineBand(0.2, 0.0) : new AircraftDamageSections.EngineBand(0.0, 0.0))
                     )
               )
         );
   }

   @JvmStatic
   public static final double engineFraction(@NotNull VehicleEntity vehicle, int index) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      VehicleModuleState var10000 = vehicle.getVehicleModuleState(moduleId("engine", index));
      if (var10000 == null) {
         return 1.0;
      } else {
         VehicleModuleState state = var10000;
         return state.getDestroyed() ? 0.0 : (state.getMaxHealth() > 0.0F ? state.getHealth() / state.getMaxHealth() : 1.0);
      }
   }

   public final int severed$superbwarfare(@NotNull AircraftDamageSurface surface, @NotNull Function1<? super ResourceLocation, Boolean> gone) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      Intrinsics.checkNotNullParameter(gone, "gone");
      Iterable $this$firstOrNull$iv = (Iterable)CollectionsKt.getIndices(surface.getSections());
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var6.hasNext()) {
            Object element$iv = var6.next();
            int it = ((Number)element$iv).intValue();
            int $i$a$_firstOrNull_AircraftDamageSections$severed$first$1 = 0;
            if (!(Boolean)gone.invoke(moduleId(surface.getId(), it))) {
               continue;
            }

            var10000 = (Integer)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = var10000;
      if (var10000 != null) {
         int first = var10000;
         return surface.getSections().size() - first;
      } else {
         return 0;
      }
   }

   private final int severed(VehicleEntity vehicle, AircraftDamageSurface surface) {
      return this.severed$superbwarfare(surface, _a0 -> AircraftDamageSections.severed$lambda$51(vehicle, _a0));
   }

   public final double elevatorSide$superbwarfare(
      @NotNull AircraftDamageLayout layout, @NotNull String id, @NotNull Function1<? super ResourceLocation, Boolean> gone
   ) {
      Intrinsics.checkNotNullParameter(layout, "layout");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(gone, "gone");
      Iterable $this$firstOrNull$iv = layout.getSurfaces();
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (!var6.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var6.next();
         AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
         int $i$a$_firstOrNull_AircraftDamageSections$elevatorSide$1 = 0;
         if (Intrinsics.areEqual(it.getKind(), "ELEVATOR") && Intrinsics.areEqual(it.getId(), id)) {
            var10000 = element$iv;
            break;
         }
      }

      var10000 = (AircraftDamageSurface)var10000;
      double var13;
      if ((AircraftDamageSurface)var10000 != null) {
         AircraftDamageSurface it = (AircraftDamageSurface)var10000;
         int $i$a$_let_AircraftDamageSections$elevatorSide$2 = 0;
         var13 = INSTANCE.elevatorAuthority$superbwarfare(INSTANCE.severed$superbwarfare(it, gone));
      } else {
         var13 = 1.0;
      }

      return var13;
   }

   private final double pitchOf(double left, double right) {
      return (left + right) / 2.0;
   }

   public final double pitchAuthority$superbwarfare(@NotNull AircraftDamageLayout layout, @NotNull Function1<? super ResourceLocation, Boolean> gone) {
      Intrinsics.checkNotNullParameter(layout, "layout");
      Intrinsics.checkNotNullParameter(gone, "gone");
      return this.pitchOf(this.elevatorSide$superbwarfare(layout, "elevator_left", gone), this.elevatorSide$superbwarfare(layout, "elevator_right", gone));
   }

   public final double elevatorAuthority$superbwarfare(int lost) {
      return switch (lost) {
         case 0 -> 1.0;
         case 1 -> 0.3333333333333333;
         default -> 0.0;
      };
   }

   public final double rudderAuthority$superbwarfare(int lost) {
      return RangesKt.coerceAtLeast(1.0 - lost / 3.0, 0.0);
   }

   public final double yawWander$superbwarfare(int lost) {
      return switch (lost) {
         case 0 -> 0.0;
         case 1 -> 1.5;
         case 2 -> 4.0;
         default -> 14.0;
      };
   }

   @NotNull
   public final AircraftDamageSections.WingEffect wingEffect$superbwarfare(int lost) {
      return switch (lost) {
         case 0 -> new AircraftDamageSections.WingEffect(1.0, 0.0);
         case 1 -> new AircraftDamageSections.WingEffect(0.85, 3.0);
         case 2 -> new AircraftDamageSections.WingEffect(0.4, 35.0);
         default -> new AircraftDamageSections.WingEffect(0.5, 0.0);
      };
   }

   @JvmStatic
   @Nullable
   public static final AircraftDamageSections.Flight flight(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         AircraftDamageLayout layout = var10000;
         AircraftDamageSections.WingEffect left = INSTANCE.wingEffect$superbwarfare(flight$lost(layout, vehicle, "wing_left"));
         AircraftDamageSections.WingEffect right = INSTANCE.wingEffect$superbwarfare(flight$lost(layout, vehicle, "wing_right"));
         double leftElevator = INSTANCE.elevatorSide$superbwarfare(layout, "elevator_left", _a0 -> AircraftDamageSections.flight$lambda$56(vehicle, _a0));
         double rightElevator = INSTANCE.elevatorSide$superbwarfare(layout, "elevator_right", _a0 -> AircraftDamageSections.flight$lambda$57(vehicle, _a0));
         Iterable $this$filter$iv = layout.getSurfaces();
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            AircraftDamageSurface it = (AircraftDamageSurface)element$iv$iv;
            int $i$a$_filter_AircraftDamageSections$flight$rudders$1 = 0;
            if (Intrinsics.areEqual(it.getKind(), "RUDDER")) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List rudders = (List)destination$iv$iv;
         Iterable $this$map$iv = rudders;
         int $i$f$map = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftDamageSurface var57 = (AircraftDamageSurface)item$iv$iv;
            int $i$a$_map_AircraftDamageSections$flight$ruddersLost$1 = 0;
            destination$iv$ivx.add(INSTANCE.severed(vehicle, var57));
         }

         List ruddersLost = (List)destination$iv$ivx;
         double var103;
         if (rudders.isEmpty()) {
            var103 = 1.0;
         } else {
            Iterable var44 = ruddersLost;
            double var47 = 0.0;

            for (Object var55 : var44) {
               int var58 = ((Number)var55).intValue();
               int $i$a$_sumOfDouble_AircraftDamageSections$flight$yawAuthority$1 = 0;
               double var39 = INSTANCE.rudderAuthority$superbwarfare(var58);
               var47 += var39;
            }

            var103 = var47 / rudders.size();
         }

         double yawAuthority = var103;
         double var104;
         if (rudders.isEmpty()) {
            var104 = 0.0;
         } else {
            Iterable var49 = ruddersLost;
            double var53 = 0.0;

            for (Object var61 : var49) {
               int it = ((Number)var61).intValue();
               int $i$a$_sumOfDouble_AircraftDamageSections$flight$wander$1 = 0;
               double var99 = INSTANCE.yawWander$superbwarfare(it);
               var53 += var99;
            }

            var104 = var53 / rudders.size();
         }

         double yawBias;
         label131: {
            double wander = var104;
            long tick = vehicle.level().getGameTime();
            double seed = vehicle.getUUID().getLeastSignificantBits() & 1023L;
            double seconds = tick / 20.0;
            yawBias = wander * (0.65 * Math.sin(seconds * 0.9 + seed) + 0.35 * Math.sin(seconds * 2.3 + seed * 2.0));
            if (!rudders.isEmpty()) {
               var $this$all$iv = ruddersLost;
               int $i$f$all = 0;
               boolean var105;
               if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                  var105 = true;
               } else {
                  label174: {
                     for (Object element$iv : $this$all$iv) {
                        int it = ((Number)element$iv).intValue();
                        int $i$a$_all_AircraftDamageSections$flight$1 = 0;
                        if (it < 3) {
                           var105 = false;
                           break label174;
                        }
                     }

                     var105 = true;
                  }
               }

               if (var105) {
                  Map $this$getOrPut$iv = spinClock;
                  int $i$f$getOrPut = 0;
                  Object value$iv = $this$getOrPut$iv.get(vehicle);
                  if (value$iv == null) {
                     int $i$a$_getOrPut_AircraftDamageSections$flight$since$1 = 0;
                     Object answer$iv = tick;
                     $this$getOrPut$iv.put(vehicle, answer$iv);
                     var10000 = (AircraftDamageLayout)answer$iv;
                  } else {
                     var10000 = (AircraftDamageLayout)value$iv;
                  }

                  Long since = (Long)var10000;
                  double spinUp = ((tick - since) / 20.0 - (20.0 + seed % 40.0)) / 20.0;
                  yawBias += RangesKt.coerceIn(spinUp, 0.0, 1.0) * 70.0 * ((int)seed % 2 == 0 ? 1.0 : -1.0);
                  break label131;
               }
            }

            spinClock.remove(vehicle);
         }

         double thrust = 1.0;
         double afterburner = 1.0;
         Iterable $this$filter$ivx = CollectionsKt.withIndex(layout.getEngines());
         int $i$f$filterx = 0;
         var destination$iv$ivxx = new ArrayList();
         int $i$f$filterTox = 0;

         for (Object element$iv$ivx : $this$filter$ivx) {
            IndexedValue it = (IndexedValue)element$iv$ivx;
            int $i$a$_filter_AircraftDamageSections$flight$thrusters$1 = 0;
            if (Intrinsics.areEqual(((AircraftDamageEngine)it.getValue()).getRole(), "THRUST")) {
               destination$iv$ivxx.add(element$iv$ivx);
            }
         }

         List thrusters = (List)destination$iv$ivxx;
         if (!thrusters.isEmpty()) {
            Iterable $this$map$ivx = thrusters;
            int $i$f$mapx = 0;
            var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
            int $i$f$mapTox = 0;

            for (Object item$iv$iv : $this$map$ivx) {
               IndexedValue var97 = (IndexedValue)item$iv$iv;
               int $i$a$_map_AircraftDamageSections$flight$bands$1 = 0;
               destination$iv$ivxxx.add(band(engineFraction(vehicle, var97.getIndex())));
            }

            List bands = (List)destination$iv$ivxxx;
            Iterable var77 = bands;
            double var79 = 0.0;

            for (Object var87 : var77) {
               AircraftDamageSections.EngineBand var90 = (AircraftDamageSections.EngineBand)var87;
               int $i$a$_sumOfDouble_AircraftDamageSections$flight$2 = 0;
               double var100 = var90.getCap();
               var79 += var100;
            }

            thrust = var79 / bands.size();
            Iterable var78 = bands;
            double var80 = 0.0;

            for (Object var88 : var78) {
               AircraftDamageSections.EngineBand var91 = (AircraftDamageSections.EngineBand)var88;
               int $i$a$_sumOfDouble_AircraftDamageSections$flight$3 = 0;
               double var101 = var91.getAfterburner();
               var80 += var101;
            }

            afterburner = var80 / bands.size();
            Iterable var81 = (Iterable)CollectionsKt.getIndices(thrusters);
            double var85 = 0.0;
            Iterator var92 = var81.iterator();

            while (var92.hasNext()) {
               int var96 = ((IntIterator)var92).nextInt();
               int $i$a$_sumOfDouble_AircraftDamageSections$flight$deficit$1 = 0;
               double var102 = (1.0 - ((AircraftDamageSections.EngineBand)bands.get(var96)).getCap())
                  * ((AircraftDamageEngine)((IndexedValue)thrusters.get(var96)).getValue()).getExhaust().x;
               var85 += var102;
            }

            yawBias += RangesKt.coerceIn(var85 / bands.size(), -3.0, 3.0) * 6.0;
         }

         return new AircraftDamageSections.Flight(
            left.getRollAuthority() * right.getRollAuthority(),
            left.getRollBias() - right.getRollBias(),
            INSTANCE.pitchOf(leftElevator, rightElevator),
            yawAuthority,
            yawBias,
            (leftElevator - rightElevator) * 18.0,
            thrust,
            afterburner,
            flight$lost(layout, vehicle, "wing_left"),
            flight$lost(layout, vehicle, "wing_right")
         );
      }
   }

   @JvmStatic
   @Nullable
   public static final AircraftDamageSections.Rotorcraft rotorcraft(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = layout(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         AircraftDamageLayout layout = var10000;
         Iterable $this$filter$iv = CollectionsKt.withIndex(layout.getEngines());
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            IndexedValue it = (IndexedValue)element$iv$iv;
            int $i$a$_filter_AircraftDamageSections$rotorcraft$rotors$1 = 0;
            if (Intrinsics.areEqual(((AircraftDamageEngine)it.getValue()).getRole(), "ROTOR")) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List rotors = (List)destination$iv$iv;
         Iterable $this$filter$ivx = CollectionsKt.withIndex(layout.getEngines());
         int $i$f$filterx = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTox = 0;

         for (Object element$iv$ivx : $this$filter$ivx) {
            IndexedValue it = (IndexedValue)element$iv$ivx;
            int $i$a$_filter_AircraftDamageSections$rotorcraft$shafts$1 = 0;
            if (Intrinsics.areEqual(((AircraftDamageEngine)it.getValue()).getRole(), "TURBOSHAFT")) {
               destination$iv$ivx.add(element$iv$ivx);
            }
         }

         List shafts = (List)destination$iv$ivx;
         double var89;
         if (shafts.isEmpty()) {
            var89 = 1.0;
         } else {
            Iterable var36 = shafts;
            double var39 = 0.0;

            for (Object var49 : var36) {
               IndexedValue var54 = (IndexedValue)var49;
               int $i$a$_sumOfDouble_AircraftDamageSections$rotorcraft$power$1 = 0;
               double var31 = band(engineFraction(vehicle, var54.getIndex())).getCap();
               var39 += var31;
            }

            var89 = var39 / shafts.size();
         }

         double power = var89;
         double var90;
         if (rotors.isEmpty()) {
            var90 = 1.0;
         } else {
            Iterable var41 = rotors;
            double var44 = 0.0;

            for (Object var59 : var41) {
               IndexedValue rollBias = (IndexedValue)var59;
               int $i$a$_sumOfDouble_AircraftDamageSections$rotorcraft$rotor$1 = 0;
               double var88 = band(engineFraction(vehicle, rollBias.getIndex())).getCap();
               var44 += var88;
            }

            var90 = var44 / rotors.size();
         }

         double rotor = var90;
         Iterable $this$filter$ivxx = layout.getSurfaces();
         int $i$f$filterxx = 0;
         var destination$iv$ivxx = new ArrayList();
         int $i$f$filterToxx = 0;

         for (Object element$iv$ivxx : $this$filter$ivxx) {
            AircraftDamageSurface it = (AircraftDamageSurface)element$iv$ivxx;
            int $i$a$_filter_AircraftDamageSections$rotorcraft$wingLost$1 = 0;
            if (Intrinsics.areEqual(it.getKind(), "WING")) {
               destination$iv$ivxx.add(element$iv$ivxx);
            }
         }

         $this$filter$ivxx = (Iterable & List)destination$iv$ivxx;
         $i$f$filterxx = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$filter$ivxx, 10)), 16);
         Map destination$iv$ivxxx = new LinkedHashMap(capacity$iv);
         int $i$f$associateTo = 0;

         for (Object element$iv$ivxxx : $this$filter$ivxx) {
            AircraftDamageSurface s = (AircraftDamageSurface)element$iv$ivxxx;
            int $i$a$_associate_AircraftDamageSections$rotorcraft$wingLost$2 = 0;
            Iterable sign = (Iterable)CollectionsKt.getIndices(s.getSections());
            String element$iv = s.getId();
            int $i$f$count = 0;
            int var91;
            if (sign instanceof Collection && ((Collection)sign).isEmpty()) {
               var91 = 0;
            } else {
               int count$iv = 0;
               Iterator var24 = sign.iterator();

               while (var24.hasNext()) {
                  int element$ivx = ((IntIterator)var24).nextInt();
                  int $i$a$_count_AircraftDamageSections$rotorcraft$wingLost$2$1 = 0;
                  if (INSTANCE.gone(vehicle, s, element$ivx)) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var91 = count$iv;
            }

            int var28 = var91;
            Pair var73 = TuplesKt.to(element$iv, var28);
            destination$iv$ivxxx.put(var73.getFirst(), var73.getSecond());
         }

         Integer var92 = (Integer)destination$iv$ivxxx.get("wing_left");
         int leftLost = var92 != null ? var92 : 0;
         Integer var93 = (Integer)destination$iv$ivxxx.get("wing_right");
         $i$f$filterxx = var93 != null ? var93 : 0;
         double lift = power * rotor * (1.0 - 0.03 * (leftLost + $i$f$filterxx));
         double rollBias = 1.5 * (leftLost - $i$f$filterxx);
         Iterable $this$firstOrNull$iv = layout.getSurfaces();
         int $i$f$firstOrNull = 0;
         Iterator var74 = $this$firstOrNull$iv.iterator();

         while (true) {
            if (var74.hasNext()) {
               Object element$iv = var74.next();
               AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
               int $i$a$_firstOrNull_AircraftDamageSections$rotorcraft$tail$1 = 0;
               if (!Intrinsics.areEqual(it.getKind(), "TAIL")) {
                  continue;
               }

               var10000 = (AircraftDamageLayout)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         AircraftDamageSurface tail = (AircraftDamageSurface)var10000;
         int var95;
         if (tail != null) {
            int $i$a$_let_AircraftDamageSections$rotorcraft$tailLost$1 = 0;
            var95 = INSTANCE.severed(vehicle, tail);
         } else {
            var95 = 0;
         }

         int tailLost = var95;
         Iterable $this$firstOrNull$ivx = CollectionsKt.withIndex(layout.getEngines());
         int $i$f$firstOrNullx = 0;
         Iterator var81 = $this$firstOrNull$ivx.iterator();

         while (true) {
            if (var81.hasNext()) {
               Object element$iv = var81.next();
               IndexedValue it = (IndexedValue)element$iv;
               int $i$a$_firstOrNull_AircraftDamageSections$rotorcraft$tailEngine$1 = 0;
               if (!Intrinsics.areEqual(((AircraftDamageEngine)it.getValue()).getRole(), "TAIL_ROTOR")) {
                  continue;
               }

               var10000 = (AircraftDamageLayout)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         IndexedValue tailEngine = (IndexedValue)var10000;
         double var97;
         if (tailEngine != null) {
            int $i$a$_let_AircraftDamageSections$rotorcraft$tailPower$1 = 0;
            var97 = band(engineFraction(vehicle, tailEngine.getIndex())).getCap();
         } else {
            var97 = 1.0;
         }

         double tailPower = var97;
         double sign = (vehicle.getUUID().getLeastSignificantBits() & 1L) == 0L ? 1.0 : -1.0;
         if (layout.getCoaxial()) {
            return new AircraftDamageSections.Rotorcraft(lift, 1.0 - 0.2 * tailLost, 0.0, 1.0 - 0.25 * tailLost, power, rotor, rollBias);
         } else {
            return tailLost <= 0 && !(tailPower <= 0.0)
               ? new AircraftDamageSections.Rotorcraft(lift, tailPower, 0.0, 1.0, power, rotor, rollBias)
               : new AircraftDamageSections.Rotorcraft(lift, 0.0, 120.0 * sign * lift, 0.35, power, rotor, rollBias);
         }
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final double blast(@NotNull VehicleEntity vehicle, @NotNull Vec3 center, double total, double severeRadius, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(source, "source");
      return blast$default(vehicle, center, total, severeRadius, source, null, 32, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final double missileBlast(
      @NotNull VehicleEntity vehicle, @NotNull Vec3 center, double hull, double severeRadius, @NotNull DamageSource source, double secondSection
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(source, "source");
      return missileBlast$default(vehicle, center, hull, severeRadius, source, secondSection, 0.0, 64, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final double missileBlast(@NotNull VehicleEntity vehicle, @NotNull Vec3 center, double hull, double severeRadius, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(source, "source");
      return missileBlast$default(vehicle, center, hull, severeRadius, source, 0.0, 0.0, 96, null);
   }

   private static final CharSequence brokenModules$lambda$2(ResourceLocation it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var10000 = it.getPath();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
      return var10000;
   }

   private static final CharSequence farModuleSnapshot$lambda$4(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return "superbwarfare:" + it + ",1.0,0.0,1";
   }

   private static final boolean writeModuleState$lambda$12(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return gone($vehicle, it);
   }

   private static final VehicleModuleState writeModuleState$lambda$13(Function3 $write, ResourceLocation $id, double h, boolean d) {
      Intrinsics.checkNotNullParameter($write, "$write");
      Intrinsics.checkNotNullParameter($id, "$id");
      return (VehicleModuleState)$write.invoke($id, h, d);
   }

   private static final Unit writeModuleState$lambda$14(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      INSTANCE.destroy($vehicle, it);
      return Unit.INSTANCE;
   }

   private static final Unit writeModuleState$lambda$15(VehicleEntity $vehicle, AircraftTailMount.Event it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      INSTANCE.reportTailMount($vehicle, it);
      return Unit.INSTANCE;
   }

   private static final CharSequence reportTailMount$lambda$16(ResourceLocation it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var10000 = it.getPath();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
      return var10000;
   }

   private static final boolean enforceTailMount$lambda$17(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return gone($vehicle, it);
   }

   private static final CharSequence enforceTailMount$lambda$19(ResourceLocation it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var10000 = it.getPath();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
      return var10000;
   }

   private static final double blastTargets$distance(Vector3d local, Vec3 min, Vec3 max) {
      double dx = Math.max(min.x - local.x, Math.max(0.0, local.x - max.x));
      double dy = Math.max(min.y - local.y, Math.max(0.0, local.y - max.y));
      double dz = Math.max(min.z - local.z, Math.max(0.0, local.z - max.z));
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private static final CharSequence blast$lambda$34(Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      String var1 = "%s:%.0f";
      Locale var2 = Locale.ROOT;
      Object[] var3 = new Object[]{((ResourceLocation)it.getKey()).getPath(), it.getValue()};
      String var10000 = String.format(var2, var1, Arrays.copyOf(var3, var3.length));
      Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      return var10000;
   }

   private static final AircraftDamageSections.DebugBox debugBoxes$make(Matrix4d frame, Quaterniond rotation, Vec3 min, Vec3 max, float r, float g, float b) {
      Vec3 c = min.add(max).scale(0.5);
      Vec3 h = max.subtract(min).scale(0.5);
      Vector3d var10004 = frame.transformPosition(new Vector3d(c.x, c.y, c.z));
      Intrinsics.checkNotNullExpressionValue(var10004, "transformPosition(...)");
      Vector3d var10005 = new Vector3d(h.x, h.y, h.z);
      Intrinsics.checkNotNull(rotation);
      return new AircraftDamageSections.DebugBox(new OBB(var10004, var10005, rotation, OBB.Part.BODY), r, g, b, false, 16, null);
   }

   private static final boolean severed$lambda$51(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return gone($vehicle, it);
   }

   private static final int flight$lost(AircraftDamageLayout layout, VehicleEntity $vehicle, String id) {
      Iterable $this$firstOrNull$iv = layout.getSurfaces();
      int $i$f$firstOrNull = 0;
      Iterator it = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (it.hasNext()) {
            Object element$iv = it.next();
            AircraftDamageSurface itx = (AircraftDamageSurface)element$iv;
            int $i$a$_firstOrNull_AircraftDamageSections$flight$lost$1 = 0;
            if (!Intrinsics.areEqual(itx.getId(), id)) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = (AircraftDamageSurface)var10000;
      int var12;
      if ((AircraftDamageSurface)var10000 != null) {
         AircraftDamageSurface itx = (AircraftDamageSurface)var10000;
         int $i$a$_let_AircraftDamageSections$flight$lost$2 = 0;
         var12 = INSTANCE.severed($vehicle, itx);
      } else {
         var12 = 0;
      }

      return var12;
   }

   private static final boolean flight$lambda$56(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return gone($vehicle, it);
   }

   private static final boolean flight$lambda$57(VehicleEntity $vehicle, ResourceLocation it) {
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter(it, "it");
      return gone($vehicle, it);
   }

   static {
      double[] var0 = new double[]{0.5, 0.5, 0.25, 0.25};
      WING_SHARES = var0;
      var0 = new double[]{0.3, 0.2};
      ROTORCRAFT_WING_SHARES = var0;
      var0 = new double[]{0.5, 0.35, 0.2};
      SURFACE_SHARES = var0;
      int[] var3 = new int[]{0, 1, 1, 2};
      FUSELAGE_OF_WRECK = var3;
   }

      public static final class BlastTarget {
      @NotNull
      private final ResourceLocation id;
      private final double distance;

      public BlastTarget(@NotNull ResourceLocation id, double distance) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         this.id = id;
         this.distance = distance;
      }

      @NotNull
      public final ResourceLocation getId() {
         return this.id;
      }

      public final double getDistance() {
         return this.distance;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.id;
      }

      public final double component2() {
         return this.distance;
      }

      @NotNull
      public final AircraftDamageSections.BlastTarget copy(@NotNull ResourceLocation id, double distance) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new AircraftDamageSections.BlastTarget(id, distance);
      }

      // $VF: synthetic method
      public static AircraftDamageSections.BlastTarget copy$default(
         AircraftDamageSections.BlastTarget var0, ResourceLocation var1, double var2, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.distance;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "BlastTarget(id=" + this.id + ", distance=" + this.distance + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         return result * 31 + Double.hashCode(this.distance);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDamageSections.BlastTarget var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.id, var2.id) ? false : Double.compare(this.distance, var2.distance) == 0;
         }
      }
   }

      public static final class DebugBox {
      @JvmField
      @NotNull
      public final OBB box;
      @JvmField
      public final float red;
      @JvmField
      public final float green;
      @JvmField
      public final float blue;
      @JvmField
      public final boolean engine;

      public DebugBox(@NotNull OBB box, float red, float green, float blue, boolean engine) {
         super();
         Intrinsics.checkNotNullParameter(box, "box");
         this.box = box;
         this.red = red;
         this.green = green;
         this.blue = blue;
         this.engine = engine;
      }

      // $VF: synthetic method
      public DebugBox(OBB var1, float var2, float var3, float var4, boolean var5, int var6, DefaultConstructorMarker var7) {
      this(var1, var2, var3, var4, ((var6 & 16) != 0 ? (false) : var5));
   }
   }

      public static final class EngineBand {
      private final double cap;
      private final double afterburner;

      public EngineBand(double cap, double afterburner) {
         this.cap = cap;
         this.afterburner = afterburner;
      }

      public final double getCap() {
         return this.cap;
      }

      public final double getAfterburner() {
         return this.afterburner;
      }

      public final double component1() {
         return this.cap;
      }

      public final double component2() {
         return this.afterburner;
      }

      @NotNull
      public final AircraftDamageSections.EngineBand copy(double cap, double afterburner) {
         return new AircraftDamageSections.EngineBand(cap, afterburner);
      }

      // $VF: synthetic method
      public static AircraftDamageSections.EngineBand copy$default(AircraftDamageSections.EngineBand var0, double var1, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.cap;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.afterburner;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "EngineBand(cap=" + this.cap + ", afterburner=" + this.afterburner + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.cap);
         return result * 31 + Double.hashCode(this.afterburner);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDamageSections.EngineBand var2)) {
            return false;
         } else {
            return Double.compare(this.cap, var2.cap) != 0 ? false : Double.compare(this.afterburner, var2.afterburner) == 0;
         }
      }
   }

      public static final class Flight {
      private final double rollAuthority;
      private final double rollBias;
      private final double pitchAuthority;
      private final double yawAuthority;
      private final double yawBias;
      private final double elevatorRollCoupling;
      private final double thrust;
      private final double afterburner;
      private final int leftWingOutLost;
      private final int rightWingOutLost;

      public Flight(
         double rollAuthority,
         double rollBias,
         double pitchAuthority,
         double yawAuthority,
         double yawBias,
         double elevatorRollCoupling,
         double thrust,
         double afterburner,
         int leftWingOutLost,
         int rightWingOutLost
      ) {
         this.rollAuthority = rollAuthority;
         this.rollBias = rollBias;
         this.pitchAuthority = pitchAuthority;
         this.yawAuthority = yawAuthority;
         this.yawBias = yawBias;
         this.elevatorRollCoupling = elevatorRollCoupling;
         this.thrust = thrust;
         this.afterburner = afterburner;
         this.leftWingOutLost = leftWingOutLost;
         this.rightWingOutLost = rightWingOutLost;
      }

      public final double getRollAuthority() {
         return this.rollAuthority;
      }

      public final double getRollBias() {
         return this.rollBias;
      }

      public final double getPitchAuthority() {
         return this.pitchAuthority;
      }

      public final double getYawAuthority() {
         return this.yawAuthority;
      }

      public final double getYawBias() {
         return this.yawBias;
      }

      public final double getElevatorRollCoupling() {
         return this.elevatorRollCoupling;
      }

      public final double getThrust() {
         return this.thrust;
      }

      public final double getAfterburner() {
         return this.afterburner;
      }

      public final int getLeftWingOutLost() {
         return this.leftWingOutLost;
      }

      public final int getRightWingOutLost() {
         return this.rightWingOutLost;
      }

      public final double component1() {
         return this.rollAuthority;
      }

      public final double component2() {
         return this.rollBias;
      }

      public final double component3() {
         return this.pitchAuthority;
      }

      public final double component4() {
         return this.yawAuthority;
      }

      public final double component5() {
         return this.yawBias;
      }

      public final double component6() {
         return this.elevatorRollCoupling;
      }

      public final double component7() {
         return this.thrust;
      }

      public final double component8() {
         return this.afterburner;
      }

      public final int component9() {
         return this.leftWingOutLost;
      }

      public final int component10() {
         return this.rightWingOutLost;
      }

      @NotNull
      public final AircraftDamageSections.Flight copy(
         double rollAuthority,
         double rollBias,
         double pitchAuthority,
         double yawAuthority,
         double yawBias,
         double elevatorRollCoupling,
         double thrust,
         double afterburner,
         int leftWingOutLost,
         int rightWingOutLost
      ) {
         return new AircraftDamageSections.Flight(
            rollAuthority, rollBias, pitchAuthority, yawAuthority, yawBias, elevatorRollCoupling, thrust, afterburner, leftWingOutLost, rightWingOutLost
         );
      }

      // $VF: synthetic method
      public static AircraftDamageSections.Flight copy$default(
         AircraftDamageSections.Flight var0,
         double var1,
         double var3,
         double var5,
         double var7,
         double var9,
         double var11,
         double var13,
         double var15,
         int var17,
         int var18,
         int var19,
         Object var20
      ) {
         if ((var19 & 1) != 0) {
            var1 = var0.rollAuthority;
         }

         if ((var19 & 2) != 0) {
            var3 = var0.rollBias;
         }

         if ((var19 & 4) != 0) {
            var5 = var0.pitchAuthority;
         }

         if ((var19 & 8) != 0) {
            var7 = var0.yawAuthority;
         }

         if ((var19 & 16) != 0) {
            var9 = var0.yawBias;
         }

         if ((var19 & 32) != 0) {
            var11 = var0.elevatorRollCoupling;
         }

         if ((var19 & 64) != 0) {
            var13 = var0.thrust;
         }

         if ((var19 & 128) != 0) {
            var15 = var0.afterburner;
         }

         if ((var19 & 256) != 0) {
            var17 = var0.leftWingOutLost;
         }

         if ((var19 & 512) != 0) {
            var18 = var0.rightWingOutLost;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13, var15, var17, var18);
      }

      @NotNull
      @Override
      public String toString() {
         return "Flight(rollAuthority="
            + this.rollAuthority
            + ", rollBias="
            + this.rollBias
            + ", pitchAuthority="
            + this.pitchAuthority
            + ", yawAuthority="
            + this.yawAuthority
            + ", yawBias="
            + this.yawBias
            + ", elevatorRollCoupling="
            + this.elevatorRollCoupling
            + ", thrust="
            + this.thrust
            + ", afterburner="
            + this.afterburner
            + ", leftWingOutLost="
            + this.leftWingOutLost
            + ", rightWingOutLost="
            + this.rightWingOutLost
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.rollAuthority);
         result = result * 31 + Double.hashCode(this.rollBias);
         result = result * 31 + Double.hashCode(this.pitchAuthority);
         result = result * 31 + Double.hashCode(this.yawAuthority);
         result = result * 31 + Double.hashCode(this.yawBias);
         result = result * 31 + Double.hashCode(this.elevatorRollCoupling);
         result = result * 31 + Double.hashCode(this.thrust);
         result = result * 31 + Double.hashCode(this.afterburner);
         result = result * 31 + Integer.hashCode(this.leftWingOutLost);
         return result * 31 + Integer.hashCode(this.rightWingOutLost);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDamageSections.Flight var2)) {
            return false;
         } else if (Double.compare(this.rollAuthority, var2.rollAuthority) != 0) {
            return false;
         } else if (Double.compare(this.rollBias, var2.rollBias) != 0) {
            return false;
         } else if (Double.compare(this.pitchAuthority, var2.pitchAuthority) != 0) {
            return false;
         } else if (Double.compare(this.yawAuthority, var2.yawAuthority) != 0) {
            return false;
         } else if (Double.compare(this.yawBias, var2.yawBias) != 0) {
            return false;
         } else if (Double.compare(this.elevatorRollCoupling, var2.elevatorRollCoupling) != 0) {
            return false;
         } else if (Double.compare(this.thrust, var2.thrust) != 0) {
            return false;
         } else if (Double.compare(this.afterburner, var2.afterburner) != 0) {
            return false;
         } else {
            return this.leftWingOutLost != var2.leftWingOutLost ? false : this.rightWingOutLost == var2.rightWingOutLost;
         }
      }
   }

      public static final class Rotorcraft {
      private final double lift;
      private final double yawAuthority;
      private final double spinDegreesPerSecond;
      private final double control;
      private final double power;
      private final double rotor;
      private final double rollBiasDegreesPerSecond;

      public Rotorcraft(
         double lift, double yawAuthority, double spinDegreesPerSecond, double control, double power, double rotor, double rollBiasDegreesPerSecond
      ) {
         this.lift = lift;
         this.yawAuthority = yawAuthority;
         this.spinDegreesPerSecond = spinDegreesPerSecond;
         this.control = control;
         this.power = power;
         this.rotor = rotor;
         this.rollBiasDegreesPerSecond = rollBiasDegreesPerSecond;
      }

      // $VF: synthetic method
      public Rotorcraft(double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15, DefaultConstructorMarker var16) {
      this(var1, var3, var5, var7, ((var15 & 16) != 0 ? (var1) : var9), ((var15 & 32) != 0 ? (1.0) : var11), ((var15 & 64) != 0 ? (0.0) : var13));
   }

      public final double getLift() {
         return this.lift;
      }

      public final double getYawAuthority() {
         return this.yawAuthority;
      }

      public final double getSpinDegreesPerSecond() {
         return this.spinDegreesPerSecond;
      }

      public final double getControl() {
         return this.control;
      }

      public final double getPower() {
         return this.power;
      }

      public final double getRotor() {
         return this.rotor;
      }

      public final double getRollBiasDegreesPerSecond() {
         return this.rollBiasDegreesPerSecond;
      }

      public final double component1() {
         return this.lift;
      }

      public final double component2() {
         return this.yawAuthority;
      }

      public final double component3() {
         return this.spinDegreesPerSecond;
      }

      public final double component4() {
         return this.control;
      }

      public final double component5() {
         return this.power;
      }

      public final double component6() {
         return this.rotor;
      }

      public final double component7() {
         return this.rollBiasDegreesPerSecond;
      }

      @NotNull
      public final AircraftDamageSections.Rotorcraft copy(
         double lift, double yawAuthority, double spinDegreesPerSecond, double control, double power, double rotor, double rollBiasDegreesPerSecond
      ) {
         return new AircraftDamageSections.Rotorcraft(lift, yawAuthority, spinDegreesPerSecond, control, power, rotor, rollBiasDegreesPerSecond);
      }

      // $VF: synthetic method
      public static AircraftDamageSections.Rotorcraft copy$default(
         AircraftDamageSections.Rotorcraft var0,
         double var1,
         double var3,
         double var5,
         double var7,
         double var9,
         double var11,
         double var13,
         int var15,
         Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.lift;
         }

         if ((var15 & 2) != 0) {
            var3 = var0.yawAuthority;
         }

         if ((var15 & 4) != 0) {
            var5 = var0.spinDegreesPerSecond;
         }

         if ((var15 & 8) != 0) {
            var7 = var0.control;
         }

         if ((var15 & 16) != 0) {
            var9 = var0.power;
         }

         if ((var15 & 32) != 0) {
            var11 = var0.rotor;
         }

         if ((var15 & 64) != 0) {
            var13 = var0.rollBiasDegreesPerSecond;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var13);
      }

      @NotNull
      @Override
      public String toString() {
         return "Rotorcraft(lift="
            + this.lift
            + ", yawAuthority="
            + this.yawAuthority
            + ", spinDegreesPerSecond="
            + this.spinDegreesPerSecond
            + ", control="
            + this.control
            + ", power="
            + this.power
            + ", rotor="
            + this.rotor
            + ", rollBiasDegreesPerSecond="
            + this.rollBiasDegreesPerSecond
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.lift);
         result = result * 31 + Double.hashCode(this.yawAuthority);
         result = result * 31 + Double.hashCode(this.spinDegreesPerSecond);
         result = result * 31 + Double.hashCode(this.control);
         result = result * 31 + Double.hashCode(this.power);
         result = result * 31 + Double.hashCode(this.rotor);
         return result * 31 + Double.hashCode(this.rollBiasDegreesPerSecond);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDamageSections.Rotorcraft var2)) {
            return false;
         } else if (Double.compare(this.lift, var2.lift) != 0) {
            return false;
         } else if (Double.compare(this.yawAuthority, var2.yawAuthority) != 0) {
            return false;
         } else if (Double.compare(this.spinDegreesPerSecond, var2.spinDegreesPerSecond) != 0) {
            return false;
         } else if (Double.compare(this.control, var2.control) != 0) {
            return false;
         } else if (Double.compare(this.power, var2.power) != 0) {
            return false;
         } else {
            return Double.compare(this.rotor, var2.rotor) != 0 ? false : Double.compare(this.rollBiasDegreesPerSecond, var2.rollBiasDegreesPerSecond) == 0;
         }
      }
   }

      public static final class WingEffect {
      private final double rollAuthority;
      private final double rollBias;

      public WingEffect(double rollAuthority, double rollBias) {
         this.rollAuthority = rollAuthority;
         this.rollBias = rollBias;
      }

      public final double getRollAuthority() {
         return this.rollAuthority;
      }

      public final double getRollBias() {
         return this.rollBias;
      }

      public final double component1() {
         return this.rollAuthority;
      }

      public final double component2() {
         return this.rollBias;
      }

      @NotNull
      public final AircraftDamageSections.WingEffect copy(double rollAuthority, double rollBias) {
         return new AircraftDamageSections.WingEffect(rollAuthority, rollBias);
      }

      // $VF: synthetic method
      public static AircraftDamageSections.WingEffect copy$default(AircraftDamageSections.WingEffect var0, double var1, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.rollAuthority;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.rollBias;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "WingEffect(rollAuthority=" + this.rollAuthority + ", rollBias=" + this.rollBias + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.rollAuthority);
         return result * 31 + Double.hashCode(this.rollBias);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDamageSections.WingEffect var2)) {
            return false;
         } else {
            return Double.compare(this.rollAuthority, var2.rollAuthority) != 0 ? false : Double.compare(this.rollBias, var2.rollBias) == 0;
         }
      }
   }
}
