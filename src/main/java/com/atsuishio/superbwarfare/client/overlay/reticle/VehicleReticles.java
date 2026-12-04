package com.atsuishio.superbwarfare.client.overlay.reticle;

import com.atsuishio.superbwarfare.api.vehicle.VehicleDataChecks;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class VehicleReticles {
   @NotNull
   public static final VehicleReticles INSTANCE = new VehicleReticles();
   @NotNull
   public static final String ROOT = "vehicle_reticles";
   @NotNull
   public static final String FAMILY_DIR = "vehicle_reticles/families";
   @NotNull
   public static final String ASSIGNMENTS = "vehicle_reticles/assignments.json";
   @NotNull
   private static final Set<String> MANAGED_NAMESPACES;
   @NotNull
   private static final Set<VehicleType> FLIGHT_HUD_TYPES;
   @Nullable
   private static volatile VehicleReticles.Loaded loaded;
   @NotNull
   private static final ResourceOnceLogger logger = new ResourceOnceLogger();

   private VehicleReticles() {
   }

   @NotNull
   public final Set<String> getMANAGED_NAMESPACES() {
      return MANAGED_NAMESPACES;
   }

   @NotNull
   public final Set<VehicleType> getFLIGHT_HUD_TYPES() {
      return FLIGHT_HUD_TYPES;
   }

   @SubscribeEvent
   public final void register(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((PreparableReloadListener)(VehicleReticles::register$lambda$1));
   }

   @SubscribeEvent
   public final void setup(@NotNull FMLClientSetupEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      this.registerCoverageCheck((Function0<VehicleReticles.Loaded>)(new Function0<VehicleReticles.Loaded>(this) {
         public final VehicleReticles.Loaded invoke() {
            return ((VehicleReticles)this.receiver).current();
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke() {
            return this.invoke();
         }
      }), (Function1<? super String, Boolean>)(new Function1<String, Boolean>(this) {
         public final Boolean invoke(String p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            return ((VehicleReticles)this.receiver).isRegisteredEntity(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            return this.invoke((String)p1);
         }
      }));
   }

   public final void registerCoverageCheck(@NotNull Function0<VehicleReticles.Loaded> state, @NotNull Function1<? super String, Boolean> registered) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(registered, "registered");
      VehicleDataChecks.register(VehicleReticles::registerCoverageCheck$lambda$2);
   }

   private final boolean isRegisteredEntity(String id) {
      return BuiltInRegistries.ENTITY_TYPE.containsKey(new ResourceLocation(id));
   }

   @NotNull
   public final VehicleReticles.Loaded load(@NotNull ResourceManager manager, @NotNull Function1<? super String, Boolean> registered) {
      Intrinsics.checkNotNullParameter(manager, "manager");
      Intrinsics.checkNotNullParameter(registered, "registered");
      Map var10000 = manager.listResources("vehicle_reticles", VehicleReticles::load$lambda$3);
      Intrinsics.checkNotNullExpressionValue(var10000, "listResources(...)");
      SortedMap all = MapsKt.toSortedMap(var10000);

      for (ResourceLocation location : all.keySet()) {
         String var22 = location.getPath();
         Intrinsics.checkNotNullExpressionValue(var22, "getPath(...)");
         if (!StringsKt.startsWith$default(var22, "vehicle_reticles/families/", false, 2, null)
            && !Intrinsics.areEqual(location.getPath(), "vehicle_reticles/assignments.json")) {
            throw new IllegalStateException(
               "Unknown vehicle reticle file "
                  + location
                  + ": families go in <namespace>:vehicle_reticles/families/<id>.json, assignments in <namespace>:vehicle_reticles/assignments.json"
            );
         }
      }

      LinkedHashMap families = new LinkedHashMap();

      for (Entry var6 : all.entrySet()) {
         ResourceLocation locationx = (ResourceLocation)var6.getKey();
         Resource resource = (Resource)var6.getValue();
         String var23 = locationx.getPath();
         Intrinsics.checkNotNullExpressionValue(var23, "getPath(...)");
         if (StringsKt.startsWith$default(var23, "vehicle_reticles/families/", false, 2, null)) {
            Intrinsics.checkNotNull(locationx);
            VehicleReticleFamily family = this.parse(locationx, VehicleReticles::load$lambda$4);
            String var24 = locationx.getPath();
            Intrinsics.checkNotNullExpressionValue(var24, "getPath(...)");
            String fileId = StringsKt.removeSuffix(StringsKt.substringAfterLast$default(var24, '/', null, 2, null), ".json");
            if (!Intrinsics.areEqual(family.getId(), fileId)) {
               throw new IllegalStateException("Vehicle reticle family " + locationx + " declares '" + family.getId() + "'");
            }

            if (families.put(family.getId(), family) != null) {
               throw new IllegalStateException("Vehicle reticle family '" + family.getId() + "' is defined twice (again in " + locationx + ")");
            }
         }
      }

      if (families.isEmpty()) {
         throw new IllegalStateException("No vehicle reticle families under vehicle_reticles/families");
      } else {
         HashMap assignments = new HashMap();

         for (Entry var18 : all.entrySet()) {
            ResourceLocation locationx = (ResourceLocation)var18.getKey();
            Resource resource = (Resource)var18.getValue();
            if (Intrinsics.areEqual(locationx.getPath(), "vehicle_reticles/assignments.json")) {
               Intrinsics.checkNotNull(locationx);

               for (VehicleReticleAssignment entry : (List)this.parse(locationx, VehicleReticles::load$lambda$6)) {
                  String namespace = StringsKt.substringBefore$default(entry.getVehicleId(), ':', null, 2, null);
                  if (!Intrinsics.areEqual(namespace, locationx.getNamespace())) {
                     throw new IllegalStateException(locationx + " assigns " + entry.getVehicleId() + ": each mod lists only its own vehicles");
                  }

                  if (!(Boolean)registered.invoke(entry.getVehicleId())) {
                     throw new IllegalStateException(locationx + " assigns " + entry.getVehicleId() + ", which is not a registered entity type");
                  }

                  assignments.put(entry.getVehicleId(), entry);
               }
            }
         }

         return new VehicleReticles.Loaded(families, assignments);
      }
   }

   private final <T> T parse(ResourceLocation location, Function0<? extends T> read) {
      try {
         return (T)read.invoke();
      } catch (VehicleReticleFormatException var5) {
         throw new IllegalStateException("Vehicle reticle file " + location + " is invalid: " + var5.getMessage(), var5);
      }
   }

   @NotNull
   public final VehicleReticles.Loaded current() {
      return loaded;
   }

   @NotNull
   public final VehicleReticles.Choice choose(@NotNull VehicleReticles.Loaded state, @NotNull ResourceLocation vehicleId, int seat, @Nullable String weapon) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      if (!MANAGED_NAMESPACES.contains(vehicleId.getNamespace())) {
         return VehicleReticles.Choice.Authored.INSTANCE;
      } else {
         String var10002 = weapon;
         if (weapon == null) {
            var10002 = "<none named>";
         }

         String station = vehicleId + " seat " + seat + " weapon " + var10002;
         if (weapon == null) {
            return new VehicleReticles.Choice.Unassigned(station);
         } else {
            String var10001 = vehicleId.toString();
            Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
            ReticleSight var10000 = state.resolve(var10001, seat, weapon);
            if (var10000 == null) {
               return new VehicleReticles.Choice.Unassigned(station);
            } else {
               ReticleSight sight = var10000;
               return new VehicleReticles.Choice.Family((VehicleReticleFamily)MapsKt.getValue(state.getFamilies(), sight.getFamily()), sight);
            }
         }
      }
   }

   @NotNull
   public final VehicleReticles.Choice choose(@NotNull ResourceLocation vehicleId, int seat, @Nullable String weapon) {
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      return this.choose(this.current(), vehicleId, seat, weapon);
   }

   @NotNull
   public final List<String> coverageProblems(
      @NotNull VehicleReticles.Loaded state, @NotNull Collection<VehicleReticles.ArmedVehicle> vehicles, @NotNull Function1<? super String, Boolean> registered
   ) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      Intrinsics.checkNotNullParameter(registered, "registered");
      ArrayList problems = new ArrayList();
      Iterable $this$filter$iv = vehicles;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         VehicleReticles.ArmedVehicle it = (VehicleReticles.ArmedVehicle)element$iv$iv;
         int $i$a$_filter_VehicleReticles$coverageProblems$inScope$1 = 0;
         if (MANAGED_NAMESPACES.contains(StringsKt.substringBefore$default(it.getId(), ':', null, 2, null))
            && (Boolean)registered.invoke(it.getId())
            && !FLIGHT_HUD_TYPES.contains(it.getType())) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10)), 16);
      Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$ivx : $this$filter$iv) {
         VehicleReticles.ArmedVehicle var44 = (VehicleReticles.ArmedVehicle)element$iv$ivx;
         int $i$a$_associateBy_VehicleReticles$coverageProblems$inScope$2 = 0;
         destination$iv$ivx.put(var44.getId(), element$iv$ivx);
      }

      Map inScope = destination$iv$ivx;
      Iterable $this$sortedBy$iv = destination$iv$ivx.values();
      capacity$iv = 0;

      for (VehicleReticles.ArmedVehicle vehicle : CollectionsKt.sortedWith($this$sortedBy$iv, new VehicleReticles$coverageProblems$$inlined$sortedBy$1())) {
         Iterator var26 = vehicle.getSeats().iterator();
         int var29 = 0;

         while (var26.hasNext()) {
            $i$f$filterTo = var29++;
            List weapons = (List)var26.next();

            for (String weapon : weapons) {
               if (state.resolve(vehicle.getId(), $i$f$filterTo, weapon) == null) {
                  problems.add(vehicle.getId() + " (" + vehicle.getType() + ") seat " + $i$f$filterTo + " weapon '" + weapon + "' has no reticle family");
               }
            }
         }
      }

      Iterable $this$sortedBy$ivx = state.getAssignments().values();
      capacity$iv = 0;

      for (VehicleReticleAssignment assignment : CollectionsKt.sortedWith($this$sortedBy$ivx, new VehicleReticles$coverageProblems$$inlined$sortedBy$2())) {
         VehicleReticles.ArmedVehicle vehicle = (VehicleReticles.ArmedVehicle)inScope.get(assignment.getVehicleId());
         if (vehicle == null) {
            problems.add(assignment.getVehicleId() + " has a reticle assignment but no loaded vehicle data of a type that aims through the vehicle sight");
         } else {
            for (VehicleReticleSeat seat : assignment.getSeats().values()) {
               List weapons = (List)CollectionsKt.getOrNull(vehicle.getSeats(), seat.getSeat());
               Collection var39 = weapons;
               if (var39 == null || var39.isEmpty()) {
                  problems.add(assignment.getVehicleId() + " assigns seat " + seat.getSeat() + ", which has no weapon");
               } else {
                  for (String name : SetsKt.minus(seat.getWeapons().keySet(), CollectionsKt.toSet(weapons))) {
                     problems.add(assignment.getVehicleId() + " seat " + seat.getSeat() + " assigns weapon '" + name + "', which that seat does not have");
                  }
               }
            }
         }
      }

      return problems;
   }

   private final void checkCoverage(
      VehicleReticles.Loaded state, Collection<VehicleReticles.ArmedVehicle> vehicles, Function1<? super String, Boolean> registered
   ) {
      List problems = this.coverageProblems(state, vehicles, registered);
      if (!problems.isEmpty()) {
         String shown = CollectionsKt.joinToString$default(CollectionsKt.take(problems, 40), "\n  ", null, null, 0, null, null, 62, null);
         String more = problems.size() > 40 ? "\n  ... and " + (problems.size() - 40) + " more" : "";
         throw new IllegalStateException(
            "Vehicle reticles do not cover the vehicle data ("
               + problems.size()
               + " problem(s)); every armed seat needs a family in <namespace>:vehicle_reticles/assignments.json:\n  "
               + shown
               + more
         );
      }
   }

   @NotNull
   public final List<VehicleReticles.ArmedVehicle> armedVehicles(@NotNull Map<String, ?> map) {
      Intrinsics.checkNotNullParameter(map, "map");
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(map.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : map.entrySet()) {
         int $i$a$_map_VehicleReticles$armedVehicles$1 = 0;
         String id = (String)item$iv$iv.getKey();
         Object data = item$iv$iv.getValue();
         DefaultVehicleData var10000 = data instanceof DefaultVehicleData ? (DefaultVehicleData)data : null;
         if ((data instanceof DefaultVehicleData ? (DefaultVehicleData)data : null) == null) {
            String var31;
            label26: {
               var30 = new IllegalStateException;
               if (data != null) {
                  Class var10003 = data.getClass();
                  if (var10003 != null) {
                     var31 = var10003.getName();
                     break label26;
                  }
               }

               var31 = null;
            }

            var30./* $VF: Unable to resugar constructor */<init>("Vehicle data entry " + id + " is " + var31 + ", not DefaultVehicleData");
            throw var30;
         }

         DefaultVehicleData vehicle = var10000;
         Iterable $this$map$iv = vehicle.seats();
         VehicleType var15 = vehicle.getType();
         int $i$f$mapx = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTox = 0;

         for (Object item$iv$ivx : $this$map$iv) {
            SeatInfo it = (SeatInfo)item$iv$ivx;
            int $i$a$_map_VehicleReticles$armedVehicles$1$1 = 0;
            destination$iv$ivx.add(CollectionsKt.toList(it.weapons()));
         }

         List var24 = (List)destination$iv$ivx;
         destination$iv$iv.add(new VehicleReticles.ArmedVehicle(id, var15, var24));
      }

      return (List<VehicleReticles.ArmedVehicle>)destination$iv$iv;
   }

   private final List<VehicleReticles.ArmedVehicle> loadedVehicleData() {
      DataLoader.GeneralData var10000 = DataLoader.INSTANCE.getLOADED_DATA().get("sbw/vehicles");
      if (var10000 == null) {
         throw new IllegalStateException("The vehicle data loader sbw/vehicles is not registered");
      } else {
         DataLoader.GeneralData data = var10000;
         HashMap map = data.getDataMap();
         return map.isEmpty() ? null : this.armedVehicles(map);
      }
   }

   public final void reportUnassigned(@NotNull String station) {
      Intrinsics.checkNotNullParameter(station, "station");
      logger.log("unassigned:" + station, VehicleReticles::reportUnassigned$lambda$13);
   }

   public final void reportMissingRange(@NotNull String detail) {
      Intrinsics.checkNotNullParameter(detail, "detail");
      logger.log("fcs-range:" + detail, VehicleReticles::reportMissingRange$lambda$14);
   }

   private static final void register$lambda$1(ResourceManager manager) {
      VehicleReticles var10000 = INSTANCE;
      Intrinsics.checkNotNull(manager);
      VehicleReticles.Loaded state = var10000.load(manager, (Function1<? super String, Boolean>)(new Function1<String, Boolean>(INSTANCE) {
         public final Boolean invoke(String p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            return ((VehicleReticles)this.receiver).isRegisteredEntity(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            return this.invoke((String)p1);
         }
      }));
      loaded = state;
      List var4 = INSTANCE.loadedVehicleData();
      if (var4 != null) {
         List it = var4;
         int $i$a$_let_VehicleReticles$register$1$1 = 0;
         INSTANCE.checkCoverage(state, it, (Function1<? super String, Boolean>)(new Function1<String, Boolean>(INSTANCE) {
            public final Boolean invoke(String p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               return ((VehicleReticles)this.receiver).isRegisteredEntity(p0);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1) {
               return this.invoke((String)p1);
            }
         }));
      }
   }

   private static final void registerCoverageCheck$lambda$2(Function0 $state, Function1 $registered, Map map) {
      Intrinsics.checkNotNullParameter($state, "$state");
      Intrinsics.checkNotNullParameter($registered, "$registered");
      Intrinsics.checkNotNullParameter(map, "map");
      INSTANCE.checkCoverage((VehicleReticles.Loaded)$state.invoke(), INSTANCE.armedVehicles(map), $registered);
   }

   private static final boolean load$lambda$3(ResourceLocation it) {
      String var10000 = it.getPath();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
      return StringsKt.endsWith$default(var10000, ".json", false, 2, null);
   }

   private static final VehicleReticleFamily load$lambda$4(Resource $resource) {
      var var1 = $resource.openAsReader();
      VehicleReticleSpec var2 = VehicleReticleSpec.INSTANCE;
      Throwable var3 = null;

      VehicleReticleFamily var10;
      try {
         Reader p0 = var1;
         int $i$a$_use_VehicleReticles$load$family$1$1 = 0;
         var10 = var2.parseFamily(p0);
      } catch (Throwable var8) {
         var3 = var8;
         throw var8;
      } finally {
         CloseableKt.closeFinally(var1, var3);
      }

      return var10;
   }

   private static final List load$lambda$6(Resource $resource, LinkedHashMap $families) {
      Intrinsics.checkNotNullParameter($families, "$families");
      var var2 = $resource.openAsReader();
      Throwable var3 = null;

      List var10;
      try {
         BufferedReader it = var2;
         int $i$a$_use_VehicleReticles$load$entries$1$1 = 0;
         VehicleReticleSpec var10000 = VehicleReticleSpec.INSTANCE;
         Intrinsics.checkNotNull(it);
         Reader var10001 = it;
         Set var10002 = $families.keySet();
         Intrinsics.checkNotNullExpressionValue(var10002, "<get-keys>(...)");
         var10 = var10000.parseAssignments(var10001, var10002);
      } catch (Throwable var8) {
         var3 = var8;
         throw var8;
      } finally {
         CloseableKt.closeFinally(var2, var3);
      }

      return var10;
   }

   private static final void reportUnassigned$lambda$13(String $station, Logger it) {
      Intrinsics.checkNotNullParameter($station, "$station");
      Intrinsics.checkNotNullParameter(it, "it");
      it.error("[SBW] {} has no reticle family in {}; its sight shows the NO RETICLE marker", $station, "vehicle_reticles/assignments.json");
   }

   private static final void reportMissingRange$lambda$14(String $detail, Logger it) {
      Intrinsics.checkNotNullParameter($detail, "$detail");
      Intrinsics.checkNotNullParameter(it, "it");
      it.error("[SBW] Laser rangefinder SOLUTION without a usable range ({}); the sight shows ????", $detail);
   }

   static {
      String[] var0 = new String[]{"superbwarfare", "berts_vehicle_pack"};
      MANAGED_NAMESPACES = SetsKt.setOf(var0);
      VehicleType[] var1 = new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER};
      FLIGHT_HUD_TYPES = SetsKt.setOf(var1);
   }

      public static final class ArmedVehicle {
      @NotNull
      private final String id;
      @NotNull
      private final VehicleType type;
      @NotNull
      private final List<List<String>> seats;

      public ArmedVehicle(@NotNull String id, @NotNull VehicleType type, @NotNull List<? extends List<String>> seats) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(seats, "seats");
         super();
         this.id = id;
         this.type = type;
         this.seats = seats;
      }

      @NotNull
      public final String getId() {
         return this.id;
      }

      @NotNull
      public final VehicleType getType() {
         return this.type;
      }

      @NotNull
      public final List<List<String>> getSeats() {
         return this.seats;
      }

      @NotNull
      public final String component1() {
         return this.id;
      }

      @NotNull
      public final VehicleType component2() {
         return this.type;
      }

      @NotNull
      public final List<List<String>> component3() {
         return this.seats;
      }

      @NotNull
      public final VehicleReticles.ArmedVehicle copy(@NotNull String id, @NotNull VehicleType type, @NotNull List<? extends List<String>> seats) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(seats, "seats");
         return new VehicleReticles.ArmedVehicle(id, type, seats);
      }

      // $VF: synthetic method
      public static VehicleReticles.ArmedVehicle copy$default(
         VehicleReticles.ArmedVehicle var0, String var1, VehicleType var2, List var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.type;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.seats;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "ArmedVehicle(id=" + this.id + ", type=" + this.type + ", seats=" + this.seats + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + this.type.hashCode();
         return result * 31 + this.seats.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleReticles.ArmedVehicle var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else {
            return this.type != var2.type ? false : Intrinsics.areEqual(this.seats, var2.seats);
         }
      }
   }

      public sealed interface Choice permits VehicleReticles.Choice.Authored, VehicleReticles.Choice.Family, VehicleReticles.Choice.Unassigned {
            public static final class Authored implements VehicleReticles.Choice {
         @NotNull
         public static final VehicleReticles.Choice.Authored INSTANCE = new VehicleReticles.Choice.Authored();

         private Authored() {
         }
      }

            public static final class Family implements VehicleReticles.Choice {
         @NotNull
         private final VehicleReticleFamily family;
         @NotNull
         private final ReticleSight sight;

         public Family(@NotNull VehicleReticleFamily family, @NotNull ReticleSight sight) {
            Intrinsics.checkNotNullParameter(family, "family");
            Intrinsics.checkNotNullParameter(sight, "sight");
            super();
            this.family = family;
            this.sight = sight;
         }

         @NotNull
         public final VehicleReticleFamily getFamily() {
            return this.family;
         }

         @NotNull
         public final ReticleSight getSight() {
            return this.sight;
         }

         @NotNull
         public final VehicleReticleFamily component1() {
            return this.family;
         }

         @NotNull
         public final ReticleSight component2() {
            return this.sight;
         }

         @NotNull
         public final VehicleReticles.Choice.Family copy(@NotNull VehicleReticleFamily family, @NotNull ReticleSight sight) {
            Intrinsics.checkNotNullParameter(family, "family");
            Intrinsics.checkNotNullParameter(sight, "sight");
            return new VehicleReticles.Choice.Family(family, sight);
         }

         // $VF: synthetic method
         public static VehicleReticles.Choice.Family copy$default(
            VehicleReticles.Choice.Family var0, VehicleReticleFamily var1, ReticleSight var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.family;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.sight;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "Family(family=" + this.family + ", sight=" + this.sight + ")";
         }

         @Override
         public int hashCode() {
            int result = this.family.hashCode();
            return result * 31 + this.sight.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof VehicleReticles.Choice.Family var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.family, var2.family) ? false : Intrinsics.areEqual(this.sight, var2.sight);
            }
         }
      }

            public static final class Unassigned implements VehicleReticles.Choice {
         @NotNull
         private final String station;

         public Unassigned(@NotNull String station) {
            Intrinsics.checkNotNullParameter(station, "station");
            super();
            this.station = station;
         }

         @NotNull
         public final String getStation() {
            return this.station;
         }

         @NotNull
         public final String component1() {
            return this.station;
         }

         @NotNull
         public final VehicleReticles.Choice.Unassigned copy(@NotNull String station) {
            Intrinsics.checkNotNullParameter(station, "station");
            return new VehicleReticles.Choice.Unassigned(station);
         }

         // $VF: synthetic method
         public static VehicleReticles.Choice.Unassigned copy$default(VehicleReticles.Choice.Unassigned var0, String var1, int var2, Object var3) {
            if ((var2 & 1) != 0) {
               var1 = var0.station;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Unassigned(station=" + this.station + ")";
         }

         @Override
         public int hashCode() {
            return this.station.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof VehicleReticles.Choice.Unassigned var2) ? false : Intrinsics.areEqual(this.station, var2.station);
            }
         }
      }
   }

      public static final class Loaded {
      @NotNull
      private final Map<String, VehicleReticleFamily> families;
      @NotNull
      private final Map<String, VehicleReticleAssignment> assignments;

      public Loaded(@NotNull Map<String, VehicleReticleFamily> families, @NotNull Map<String, VehicleReticleAssignment> assignments) {
         Intrinsics.checkNotNullParameter(families, "families");
         Intrinsics.checkNotNullParameter(assignments, "assignments");
         super();
         this.families = families;
         this.assignments = assignments;
      }

      @NotNull
      public final Map<String, VehicleReticleFamily> getFamilies() {
         return this.families;
      }

      @NotNull
      public final Map<String, VehicleReticleAssignment> getAssignments() {
         return this.assignments;
      }

      @Nullable
      public final ReticleSight resolve(@NotNull String vehicleId, int seat, @NotNull String weapon) {
         Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
         Intrinsics.checkNotNullParameter(weapon, "weapon");
         VehicleReticleAssignment var10000 = this.assignments.get(vehicleId);
         return var10000 != null ? var10000.resolve(seat, weapon) : null;
      }

      @NotNull
      public final Map<String, VehicleReticleFamily> component1() {
         return this.families;
      }

      @NotNull
      public final Map<String, VehicleReticleAssignment> component2() {
         return this.assignments;
      }

      @NotNull
      public final VehicleReticles.Loaded copy(@NotNull Map<String, VehicleReticleFamily> families, @NotNull Map<String, VehicleReticleAssignment> assignments) {
         Intrinsics.checkNotNullParameter(families, "families");
         Intrinsics.checkNotNullParameter(assignments, "assignments");
         return new VehicleReticles.Loaded(families, assignments);
      }

      // $VF: synthetic method
      public static VehicleReticles.Loaded copy$default(VehicleReticles.Loaded var0, Map var1, Map var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.families;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.assignments;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Loaded(families=" + this.families + ", assignments=" + this.assignments + ")";
      }

      @Override
      public int hashCode() {
         int result = this.families.hashCode();
         return result * 31 + this.assignments.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleReticles.Loaded var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.families, var2.families) ? false : Intrinsics.areEqual(this.assignments, var2.assignments);
         }
      }
   }
}
