package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AircraftMountView {
   @NotNull
   String getId();

   @NotNull
   String getName();

   @NotNull
   List<Vec3> getPositions();

   @NotNull
   List<String> getAllowed();

   @NotNull
   Map<String, List<String>> getGroups();

   int getMaxWeaponsPerPylon();

   double getMaxPylonMassKg();

   boolean getInternal();

   boolean getQuantitySelectable();

   @NotNull
   List<AircraftMountSweep> getSweepFrames();

   @NotNull
   List<List<AircraftStoreAttachment.Station>> getStations();

   @NotNull
   Map<String, AircraftStoreAttachment.RackAdapter> getRackAdapters();

   @Nullable
   AircraftStoreAttachment.PylonAdapter getPylonAdapter();

   @NotNull
   Map<String, List<String>> getNativeWeaponIds();

   int getOneSidedPosition();

   @Nullable
   String getMirror();

   @NotNull
   Vec3 position(int var1, double var2);

   @NotNull
   Vec3 positionAtFraction(int var1, double var2);

   @NotNull
   List<Integer> storePositions(@Nullable AircraftStoreView var1);

      public static final class DefaultImpls {
      public static boolean getInternal(@NotNull AircraftMountView $this) {
         return false;
      }

      public static boolean getQuantitySelectable(@NotNull AircraftMountView $this) {
         return $this.getInternal();
      }

      @NotNull
      public static List<AircraftMountSweep> getSweepFrames(@NotNull AircraftMountView $this) {
         return CollectionsKt.emptyList();
      }

      @NotNull
      public static List<List<AircraftStoreAttachment.Station>> getStations(@NotNull AircraftMountView $this) {
         return CollectionsKt.emptyList();
      }

      @NotNull
      public static Map<String, AircraftStoreAttachment.RackAdapter> getRackAdapters(@NotNull AircraftMountView $this) {
         return MapsKt.emptyMap();
      }

      @Nullable
      public static AircraftStoreAttachment.PylonAdapter getPylonAdapter(@NotNull AircraftMountView $this) {
         return null;
      }

      @NotNull
      public static Map<String, List<String>> getNativeWeaponIds(@NotNull AircraftMountView $this) {
         return MapsKt.emptyMap();
      }

      public static int getOneSidedPosition(@NotNull AircraftMountView $this) {
         return 0;
      }

      @Nullable
      public static String getMirror(@NotNull AircraftMountView $this) {
         return null;
      }

      @NotNull
      public static Vec3 position(@NotNull AircraftMountView $this, int index, double speed) {
         AircraftMountSweep var10000 = (AircraftMountSweep)CollectionsKt.getOrNull($this.getSweepFrames(), index);
         if (var10000 != null) {
            Vec3 var4 = var10000.position($this.getPositions().get(index), speed);
            if (var4 != null) {
               return var4;
            }
         }

         return $this.getPositions().get(index);
      }

      @NotNull
      public static Vec3 positionAtFraction(@NotNull AircraftMountView $this, int index, double fraction) {
         AircraftMountSweep var10000 = (AircraftMountSweep)CollectionsKt.getOrNull($this.getSweepFrames(), index);
         if (var10000 != null) {
            Vec3 var4 = var10000.positionAtFraction($this.getPositions().get(index), fraction);
            if (var4 != null) {
               return var4;
            }
         }

         return $this.getPositions().get(index);
      }

      @NotNull
      public static List<Integer> storePositions(@NotNull AircraftMountView $this, @Nullable AircraftStoreView store) {
         return $this.getPositions().size() == 2 && (store != null ? store.getOneSided() : false)
            ? CollectionsKt.listOf($this.getOneSidedPosition())
            : CollectionsKt.toList((Iterable)CollectionsKt.getIndices($this.getPositions()));
      }
   }
}
