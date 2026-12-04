package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudHealth;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector4d;

public final class NativeVehicleModuleHudLayout {
   @NotNull
   public static final NativeVehicleModuleHudLayout INSTANCE = new NativeVehicleModuleHudLayout();

   private NativeVehicleModuleHudLayout() {
   }

   @NotNull
   public final List<VehicleModuleHudMarker> sample(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");

      VehicleModuleHudKind runningGear = switch (vehicle.computed().getEngineType()) {
         case TRACK -> VehicleModuleHudKind.TRACK;
         case WHEEL, TOM6, WHEELCHAIR -> VehicleModuleHudKind.WHEEL;
         default -> null;
      };
      Iterable $this$mapIndexedNotNull$iv = vehicle.getObb();
      int $i$f$mapIndexedNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapIndexedNotNullTo = 0;
      int $i$f$forEachIndexed = 0;
      int index$iv$iv$iv = 0;

      for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
         int $this$map$iv = index$iv$iv$iv++;
         if ($this$map$iv < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         VehicleModuleHudMarker var91;
         label153: {
            int $i$a$-forEachIndexed-CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$iv = 0;
            OBBInfo $i$f$map = (OBBInfo)item$iv$iv$iv;
            int $i$a$-mapIndexedNotNull-NativeVehicleModuleHudLayout$sample$1 = 0;
            Pair var92;
            switch ($i$f$map.getPart()) {
               case MAIN_ENGINE:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.ENGINE,
                     new VehicleModuleHudHealth(vehicle.getMainEngineHealth(), vehicle.getEngineMaxHealth(), vehicle.getMainEngineDamaged())
                  );
                  break;
               case SUB_ENGINE:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.ENGINE,
                     new VehicleModuleHudHealth(vehicle.getSubEngineHealth(), vehicle.getEngineMaxHealth(), vehicle.getSubEngineDamaged())
                  );
                  break;
               case TURRET:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.WEAPON,
                     new VehicleModuleHudHealth(vehicle.getTurretHealth(), vehicle.getTurretMaxHealth(), vehicle.getTurretDamaged())
                  );
                  break;
               case WHEEL_LEFT:
                  if (runningGear == null) {
                     var91 = null;
                     break label153;
                  }

                  var92 = TuplesKt.to(
                     runningGear, new VehicleModuleHudHealth(vehicle.getLeftWheelHealth(), vehicle.getWheelMaxHealth(), vehicle.getLeftWheelDamaged())
                  );
                  break;
               case WHEEL_RIGHT:
                  if (runningGear == null) {
                     var91 = null;
                     break label153;
                  }

                  var92 = TuplesKt.to(
                     runningGear, new VehicleModuleHudHealth(vehicle.getRightWheelHealth(), vehicle.getWheelMaxHealth(), vehicle.getRightWheelDamaged())
                  );
                  break;
               default:
                  var91 = null;
                  break label153;
            }

            Pair $i$f$mapTo = var92;
            VehicleModuleHudKind kind = (VehicleModuleHudKind)$i$f$mapTo.component1();
            VehicleModuleHudHealth health = (VehicleModuleHudHealth)$i$f$mapTo.component2();
            Vec3 p = $i$f$map.getPosition();
            Vector4d world = vehicle.transformPosition(vehicle.getTransformFromString($i$f$map.getTransform(), partial), p.x, p.y, p.z);
            Vec3 local = vehicle.worldToVehicleLocal(new Vec3(world.x, world.y, world.z), partial);
            double minZ = -local.z * 16;
            double maxZ = minZ;
            if (kind == VehicleModuleHudKind.TRACK) {
               Quaterniond rotation = vehicle.getRotationFromString($i$f$map.getRotation(), partial);

               for (int corner = 0; corner < 8; corner++) {
                  Vector3d offset = new Vector3d(
                        (corner & 1) == 0 ? -$i$f$map.getSize().x : $i$f$map.getSize().x,
                        (corner & 2) == 0 ? -$i$f$map.getSize().y : $i$f$map.getSize().y,
                        (corner & 4) == 0 ? -$i$f$map.getSize().z : $i$f$map.getSize().z
                     )
                     .rotate((Quaterniondc)rotation);
                  Vec3 point = vehicle.worldToVehicleLocal(new Vec3(world.x + offset.x, world.y + offset.y, world.z + offset.z), partial);
                  minZ = Math.min(minZ, -point.z * 16);
                  maxZ = Math.max(maxZ, -point.z * 16);
               }
            }

            String id = kind == VehicleModuleHudKind.TRACK ? "native_" + $i$f$map.getPart() : "native_" + $i$f$map.getPart() + "_" + $this$map$iv;
            var91 = new VehicleModuleHudMarker(id, kind, local.x * 16, -local.z * 16, health, minZ, maxZ, null, 128, null);
         }

         if (var91 != null) {
            Object it$iv$iv = var91;
            int $i$a$-let-CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      $this$mapIndexedNotNull$iv = (Iterable & List)destination$iv$iv;
      $i$f$mapIndexedNotNull = 0;
      Map destination$iv$ivx = new LinkedHashMap();
      $i$f$mapIndexedNotNullTo = 0;

      for (Object element$iv$iv : $this$mapIndexedNotNull$iv) {
         VehicleModuleHudMarker it = (VehicleModuleHudMarker)element$iv$iv;
         int $i$a$-groupBy-NativeVehicleModuleHudLayout$sample$2 = 0;
         Object key$iv$iv = it.getId();
         int $i$f$getOrPut = 0;
         Object value$iv$iv$iv = destination$iv$ivx.get(key$iv$iv);
         Object var93;
         if (value$iv$iv$iv == null) {
            int $i$a$-getOrPut-CollectionsKt___CollectionsKt$groupByTo$list$1$iv$iv = 0;
            Object answer$iv$iv$iv = new ArrayList();
            destination$iv$ivx.put(key$iv$iv, answer$iv$iv$iv);
            var93 = answer$iv$iv$iv;
         } else {
            var93 = value$iv$iv$iv;
         }

         List list$iv$iv = (List)var93;
         list$iv$iv.add(element$iv$iv);
      }

      $this$mapIndexedNotNull$iv = destination$iv$ivx.values();
      $i$f$mapIndexedNotNull = 0;
      var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexedNotNull$iv, 10));
      $i$f$mapIndexedNotNullTo = 0;

      for (Object item$iv$iv : $this$mapIndexedNotNull$iv) {
         List var54 = (List)item$iv$iv;
         int $i$a$-map-NativeVehicleModuleHudLayout$sample$3 = 0;
         VehicleModuleHudMarker first = (VehicleModuleHudMarker)CollectionsKt.first(var54);
         VehicleModuleHudMarker var94;
         if (var54.size() == 1) {
            var94 = first;
         } else {
            Iterable var59 = var54;
            Object var62 = null;
            Object var63 = null;
            int $i$f$map = 0;
            var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var59, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$ivx : var59) {
               VehicleModuleHudMarker var78 = (VehicleModuleHudMarker)item$iv$ivx;
               int $i$a$-map-NativeVehicleModuleHudLayout$sample$3$1 = 0;
               destination$iv$ivxxx.add(var78.getModelX());
            }

            List var81 = (List)destination$iv$ivxxx;
            double var10003 = CollectionsKt.averageOfDouble(var81);
            var59 = var54;
            Object var83 = null;
            double var28 = 0.0;
            double var30 = var10003;
            Iterator var67 = var59.iterator();
            if (!var67.hasNext()) {
               throw new NoSuchElementException();
            }

            VehicleModuleHudMarker it = (VehicleModuleHudMarker)var67.next();
            int $i$a$-minOf-NativeVehicleModuleHudLayout$sample$3$2 = 0;
            double var85 = it.getModelMinZ();

            while (var67.hasNext()) {
               VehicleModuleHudMarker itx = (VehicleModuleHudMarker)var67.next();
               int $i$a$-minOf-NativeVehicleModuleHudLayout$sample$3$2x = 0;
               double var87 = itx.getModelMinZ();
               var85 = Math.min(var85, var87);
            }

            var59 = var54;
            Iterator var68 = var59.iterator();
            if (!var68.hasNext()) {
               throw new NoSuchElementException();
            }

            it = (VehicleModuleHudMarker)var68.next();
            int $i$a$-maxOf-NativeVehicleModuleHudLayout$sample$3$3 = 0;
            var85 = it.getModelMaxZ();

            while (var68.hasNext()) {
               VehicleModuleHudMarker itx = (VehicleModuleHudMarker)var68.next();
               int $i$a$-maxOf-NativeVehicleModuleHudLayout$sample$3$3x = 0;
               double var88 = itx.getModelMaxZ();
               var85 = Math.max(var85, var88);
            }

            var94 = VehicleModuleHudMarker.copy$default(
               first, (String)var63, (VehicleModuleHudKind)var62, var30, var28, (VehicleModuleHudHealth)var83, var85, var85, null, 155, null
            );
         }

         destination$iv$ivxx.add(var94);
      }

      return (List<VehicleModuleHudMarker>)destination$iv$ivxx;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[EngineType.values().length];

         try {
            var0[EngineType.TRACK.ordinal()] = 1;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[EngineType.WHEEL.ordinal()] = 2;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[EngineType.TOM6.ordinal()] = 3;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[EngineType.WHEELCHAIR.ordinal()] = 4;
         } catch (NoSuchFieldError var7) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[OBB.Part.values().length];

         try {
            var0[OBB.Part.MAIN_ENGINE.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[OBB.Part.SUB_ENGINE.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[OBB.Part.TURRET.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[OBB.Part.WHEEL_LEFT.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[OBB.Part.WHEEL_RIGHT.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
