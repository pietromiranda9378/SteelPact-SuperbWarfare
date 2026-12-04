package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudHealth
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.NoSuchElementException
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.joml.Vector4d

internal object NativeVehicleModuleHudLayout {
   public fun sample(vehicle: VehicleEntity, partial: Float): List<VehicleModuleHudMarker> {
      var var10000: VehicleModuleHudKind
      switch (NativeVehicleModuleHudLayout.WhenMappings.$EnumSwitchMapping$0[vehicle.computed().getEngineType().ordinal()]) {
         case 1:
            var10000 = VehicleModuleHudKind.TRACK
            break
         case 2:
         case 3:
         case 4:
            var10000 = VehicleModuleHudKind.WHEEL
            break
         default:
            var10000 = null
      }

      val runningGear: VehicleModuleHudKind = var10000
      var `$this$map$iv`: java.lang.Iterable = vehicle.getObb()
      var `destination$iv$iv`: java.util.Collection = ArrayList()
      var sections: Int = 0

      for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
         val `$this$map$ivx`: Int = sections++
         if (`$this$map$ivx` < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         run label153@{
            val `$i$f$map`: OBBInfo = first as OBBInfo
            var var92: Pair
            switch (NativeVehicleModuleHudLayout.WhenMappings.$EnumSwitchMapping$1[((OBBInfo)item$iv$iv$iv).getPart().ordinal()]) {
               case 1:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.ENGINE,
                     VehicleModuleHudHealth(vehicle.getMainEngineHealth(), vehicle.getEngineMaxHealth(), vehicle.getMainEngineDamaged())
                  )
                  break
               case 2:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.ENGINE,
                     VehicleModuleHudHealth(vehicle.getSubEngineHealth(), vehicle.getEngineMaxHealth(), vehicle.getSubEngineDamaged())
                  )
                  break
               case 3:
                  var92 = TuplesKt.to(
                     VehicleModuleHudKind.WEAPON,
                     VehicleModuleHudHealth(vehicle.getTurretHealth(), vehicle.getTurretMaxHealth(), vehicle.getTurretDamaged())
                  )
                  break
               case 4:
                  if (runningGear == null) {
                     var91 = null
                     return@label153
                  }

                  var92 = TuplesKt.to(
                     runningGear, VehicleModuleHudHealth(vehicle.getLeftWheelHealth(), vehicle.getWheelMaxHealth(), vehicle.getLeftWheelDamaged())
                  )
                  break
               case 5:
                  if (runningGear == null) {
                     var91 = null
                     return@label153
                  }

                  var92 = TuplesKt.to(
                     runningGear, VehicleModuleHudHealth(vehicle.getRightWheelHealth(), vehicle.getWheelMaxHealth(), vehicle.getRightWheelDamaged())
                  )
                  break
               default:
                  var91 = null
                  return@label153
            }

            val kind: VehicleModuleHudKind = var92.component1() as VehicleModuleHudKind
            val it: VehicleModuleHudHealth = var92.component2() as VehicleModuleHudHealth
            val var24: Vec3 = `$i$f$map`.getPosition()
            val world: Vector4d = vehicle.transformPosition(vehicle.getTransformFromString(`$i$f$map`.getTransform(), partial), var24.x, var24.y, var24.z)
            val var26: Vec3 = vehicle.worldToVehicleLocal(Vec3(world.x, world.y, world.z), partial)
            var minZ: Double = -var26.z * 16
            var maxZ: Double = -var26.z * 16
            if (kind === VehicleModuleHudKind.TRACK) {
               val id: Quaterniond = vehicle.getRotationFromString(`$i$f$map`.getRotation(), partial)

               for (int corner = 0; corner < 8; corner++) {
                  val offset: Vector3d = Vector3d(
                        if ((corner and 1) == 0) -`$i$f$map`.getSize().x else `$i$f$map`.getSize().x,
                        if ((corner and 2) == 0) -`$i$f$map`.getSize().y else `$i$f$map`.getSize().y,
                        if ((corner and 4) == 0) -`$i$f$map`.getSize().z else `$i$f$map`.getSize().z
                     )
                     .rotate(id as Quaterniondc)
                  val point: Vec3 = vehicle.worldToVehicleLocal(Vec3(world.x + offset.x, world.y + offset.y, world.z + offset.z), partial)
                  minZ = Math.min(minZ, -point.z * 16.toDouble())
                  maxZ = Math.max(maxZ, -point.z * 16.toDouble())
               }
            }

            var91 = VehicleModuleHudMarker(
               if (kind === VehicleModuleHudKind.TRACK) "native_${`$i$f$map`.getPart()}" else "native_${`$i$f$map`.getPart()}_$`$this$map$ivx`",
               kind,
               var26.x * 16,
               -var26.z * 16,
               it,
               minZ,
               maxZ,
               null,
               128,
               null
            )
         }

         if (var91 != null) {
            `destination$iv$iv`.add(var91)
         }
      }

      `$this$map$iv` = `destination$iv$iv` as java.util.List
      val `destination$iv$ivx`: java.util.Map = LinkedHashMap()

      for (Object element$iv$iv : $this$mapIndexedNotNull$iv) {
         val var57: Any = (var50 as VehicleModuleHudMarker).getId()
         val `value$iv$iv$iv`: Any = `destination$iv$ivx`.get(var57)
         if (`value$iv$iv$iv` == null) {
            val var65: Any = ArrayList()
            `destination$iv$ivx`.put(var57, var65)
            var10000 = (VehicleModuleHudKind)var65
         } else {
            var10000 = (VehicleModuleHudKind)`value$iv$iv$iv`
         }

         (var10000 as java.util.List).add(var50)
      }

      `$this$map$iv` = `destination$iv$ivx`.values()
      `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$mapIndexedNotNull$iv) {
         val var54: java.util.List = var51 as java.util.List
         val var58: VehicleModuleHudMarker = CollectionsKt.first(var51 as java.util.List) as VehicleModuleHudMarker
         val var94: VehicleModuleHudMarker
         if (var54.size() == 1) {
            var94 = var58
         } else {
            val var59: java.lang.Iterable = var54
            val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var54, 10))

            for (Object item$iv$ivx : var59) {
               `destination$iv$ivxx`.add((`item$iv$ivx` as VehicleModuleHudMarker).getModelX())
            }

            val var10003: Double = CollectionsKt.averageOfDouble(`destination$iv$ivxx` as java.util.List)
            var var67: java.util.Iterator = var54.iterator()
            if (!var67.hasNext()) {
               throw NoSuchElementException()
            }

            var var85: Double = (var67.next() as VehicleModuleHudMarker).getModelMinZ()

            while (var67.hasNext()) {
               var85 = Math.min(var85, (var67.next() as VehicleModuleHudMarker).getModelMinZ())
            }

            var67 = var54.iterator()
            if (!var67.hasNext()) {
               throw NoSuchElementException()
            }

            var85 = (var67.next() as VehicleModuleHudMarker).getModelMaxZ()

            while (var67.hasNext()) {
               var85 = Math.max(var85, (var67.next() as VehicleModuleHudMarker).getModelMaxZ())
            }

            var94 = VehicleModuleHudMarker.copy$default(var58, null, null, var10003, 0.0, null, var85, var85, null, 155, null)
         }

         `destination$iv$iv`.add(var94)
      }

      return `destination$iv$iv` as MutableList<VehicleModuleHudMarker>
   }
}
