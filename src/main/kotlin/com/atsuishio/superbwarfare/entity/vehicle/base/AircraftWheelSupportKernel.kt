package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel
import java.util.ArrayList
import java.util.LinkedHashMap
import kotlin.jvm.functions.Function3
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector3d

internal class AircraftWheelSupportKernel(query: (List<OBBInfo>, Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Probe
) {
   private final val query: (List<OBBInfo>, Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Probe

   init {
      this.query = query
   }

   private fun floor(wheel: Wheel, reach: Double = 0.003): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Floor {
      val down: Vec3 = Vec3(0.0, -reach - 0.003, 0.0)
      val sample: AircraftWheelSupportKernel.Probe = this.query.invoke(CollectionsKt.listOf(wheel.terrainInfo()), down, Vec3(0.0, 0.003, 0.0)) as AircraftWheelSupportKernel.Probe
      val hit: FixedWingContactSweep.Contact = sample.getContact()
      return AircraftWheelSupportKernel.Floor(
         if (sample.getComplete() && hit != null && hit.getNormal().y > 0.5 && hit.getPenetrationDepth() <= 1.0E-6)
            wheel.getWorld().add(0.0, 0.003 + down.y * hit.getFraction(), 0.0)
            else
            null,
         sample.getComplete()
      )
   }

   public fun contacts(samples: List<Wheel>): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts {
      var var22: Boolean = true
      val `$this$mapNotNull$iv`: java.lang.Iterable = samples
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val wheel: AircraftWheelGeometry.Wheel = `element$iv$iv$iv` as AircraftWheelGeometry.Wheel
         val result: AircraftWheelSupportKernel.Floor = floor$default(this, `element$iv$iv$iv` as AircraftWheelGeometry.Wheel, 0.0, 2, null)
         var22 = var22 && result.getComplete()
         val var10000: Vec3 = result.getPoint()
         val var23: AircraftWheelSupportKernel.Contact = if (var10000 != null) AircraftWheelSupportKernel.Contact(wheel, var10000) else null
         if (var23 != null) {
            `destination$iv$iv`.add(var23)
         }
      }

      return AircraftWheelSupportKernel.Contacts(`destination$iv$iv` as MutableList<AircraftWheelSupportKernel.Contact>, var22)
   }

   public fun plan(
      data: AircraftTerrainContact,
      frame: Matrix4d,
      roll: Double,
      weight: Double,
      captureGap: Double = 0.0,
      bonePose: ((String) -> Matrix4d)? = null
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Plan {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Trying to make ternary but have no SSA-Form! How is this possible?
      //   at org.jetbrains.java.decompiler.modules.decompiler.SimplifyExprentsHelper.buildIff(SimplifyExprentsHelper.java:1073)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SimplifyExprentsHelper.simplifyStackVarsStatement(SimplifyExprentsHelper.java:74)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SimplifyExprentsHelper.simplifyStackVarsStatement(SimplifyExprentsHelper.java:71)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SimplifyExprentsHelper.simplifyStackVarsStatement(SimplifyExprentsHelper.java:71)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SimplifyExprentsHelper.simplifyStackVarsStatement(SimplifyExprentsHelper.java:71)
      //   at org.jetbrains.java.decompiler.modules.decompiler.EliminateLoopsHelper.eliminateLoops(EliminateLoopsHelper.java:24)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc "data"
      // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 006: aload 2
      // 007: ldc "frame"
      // 009: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 00c: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 00f: aload 1
      // 010: aload 2
      // 011: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.sample (Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;)Ljava/util/List
      // 014: astore 10
      // 016: aload 0
      // 017: aload 10
      // 019: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.contacts (Ljava/util/List;)Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts
      // 01c: astore 11
      // 01e: new com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Plan
      // 021: dup
      // 022: aload 2
      // 023: dconst_0
      // 024: aload 11
      // 026: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Plan.<init> (Lorg/joml/Matrix4d;DLcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts;)V
      // 029: astore 12
      // 02b: aload 11
      // 02d: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getComplete ()Z
      // 030: ifeq 045
      // 033: dload 5
      // 035: dconst_0
      // 036: dcmpg
      // 037: ifle 045
      // 03a: dload 3
      // 03b: invokestatic java/lang/Math.abs (D)D
      // 03e: ldc2_w 15.0
      // 041: dcmpl
      // 042: ifle 048
      // 045: aload 12
      // 047: areturn
      // 048: aload 11
      // 04a: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 04d: invokeinterface java/util/List.isEmpty ()Z 1
      // 052: ifeq 336
      // 055: dload 7
      // 057: dconst_0
      // 058: dcmpl
      // 059: ifle 336
      // 05c: aload 10
      // 05e: checkcast java/lang/Iterable
      // 061: astore 14
      // 063: bipush 0
      // 064: istore 15
      // 066: aload 14
      // 068: astore 16
      // 06a: new java/util/ArrayList
      // 06d: dup
      // 06e: aload 14
      // 070: bipush 10
      // 072: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 075: invokespecial java/util/ArrayList.<init> (I)V
      // 078: checkcast java/util/Collection
      // 07b: astore 17
      // 07d: bipush 0
      // 07e: istore 18
      // 080: aload 16
      // 082: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 087: astore 19
      // 089: aload 19
      // 08b: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 090: ifeq 0ca
      // 093: aload 19
      // 095: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 09a: astore 20
      // 09c: aload 17
      // 09e: aload 20
      // 0a0: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 0a3: astore 21
      // 0a5: astore 36
      // 0a7: bipush 0
      // 0a8: istore 22
      // 0aa: aload 21
      // 0ac: aload 0
      // 0ad: aload 21
      // 0af: dload 7
      // 0b1: dconst_0
      // 0b2: ldc2_w 0.15
      // 0b5: invokestatic kotlin/ranges/RangesKt.coerceIn (DDD)D
      // 0b8: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.floor (Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel;D)Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor
      // 0bb: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair
      // 0be: aload 36
      // 0c0: swap
      // 0c1: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 0c6: pop
      // 0c7: goto 089
      // 0ca: aload 17
      // 0cc: checkcast java/util/List
      // 0cf: nop
      // 0d0: astore 13
      // 0d2: aload 13
      // 0d4: checkcast java/lang/Iterable
      // 0d7: astore 14
      // 0d9: bipush 0
      // 0da: istore 15
      // 0dc: aload 14
      // 0de: instanceof java/util/Collection
      // 0e1: ifeq 0f5
      // 0e4: aload 14
      // 0e6: checkcast java/util/Collection
      // 0e9: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 0ee: ifeq 0f5
      // 0f1: bipush 0
      // 0f2: goto 136
      // 0f5: aload 14
      // 0f7: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 0fc: astore 16
      // 0fe: aload 16
      // 100: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 105: ifeq 135
      // 108: aload 16
      // 10a: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 10f: astore 17
      // 111: aload 17
      // 113: checkcast kotlin/Pair
      // 116: astore 18
      // 118: bipush 0
      // 119: istore 19
      // 11b: aload 18
      // 11d: invokevirtual kotlin/Pair.getSecond ()Ljava/lang/Object
      // 120: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor
      // 123: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getComplete ()Z
      // 126: ifne 12d
      // 129: bipush 1
      // 12a: goto 12e
      // 12d: bipush 0
      // 12e: ifeq 0fe
      // 131: bipush 1
      // 132: goto 136
      // 135: bipush 0
      // 136: ifeq 13c
      // 139: aload 12
      // 13b: areturn
      // 13c: aload 13
      // 13e: checkcast java/lang/Iterable
      // 141: astore 17
      // 143: bipush 0
      // 144: istore 18
      // 146: aload 17
      // 148: astore 19
      // 14a: new java/util/ArrayList
      // 14d: dup
      // 14e: invokespecial java/util/ArrayList.<init> ()V
      // 151: checkcast java/util/Collection
      // 154: astore 20
      // 156: bipush 0
      // 157: istore 21
      // 159: aload 19
      // 15b: astore 22
      // 15d: bipush 0
      // 15e: istore 23
      // 160: aload 22
      // 162: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 167: astore 24
      // 169: aload 24
      // 16b: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 170: ifeq 1e0
      // 173: aload 24
      // 175: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 17a: astore 25
      // 17c: aload 25
      // 17e: astore 26
      // 180: bipush 0
      // 181: istore 27
      // 183: aload 26
      // 185: checkcast kotlin/Pair
      // 188: astore 28
      // 18a: bipush 0
      // 18b: istore 29
      // 18d: aload 28
      // 18f: invokevirtual kotlin/Pair.component1 ()Ljava/lang/Object
      // 192: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 195: astore 30
      // 197: aload 28
      // 199: invokevirtual kotlin/Pair.component2 ()Ljava/lang/Object
      // 19c: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor
      // 19f: astore 31
      // 1a1: aload 31
      // 1a3: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 1a6: dup
      // 1a7: ifnull 1c3
      // 1aa: astore 32
      // 1ac: bipush 0
      // 1ad: istore 33
      // 1af: aload 30
      // 1b1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getWorld ()Lnet/minecraft/world/phys/Vec3
      // 1b4: getfield net/minecraft/world/phys/Vec3.y D
      // 1b7: aload 32
      // 1b9: getfield net/minecraft/world/phys/Vec3.y D
      // 1bc: dsub
      // 1bd: invokestatic java/lang/Double.valueOf (D)Ljava/lang/Double
      // 1c0: goto 1c5
      // 1c3: pop
      // 1c4: aconst_null
      // 1c5: dup
      // 1c6: ifnull 1db
      // 1c9: astore 34
      // 1cb: bipush 0
      // 1cc: istore 35
      // 1ce: aload 20
      // 1d0: aload 34
      // 1d2: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 1d7: pop
      // 1d8: goto 1dc
      // 1db: pop
      // 1dc: nop
      // 1dd: goto 169
      // 1e0: nop
      // 1e1: aload 20
      // 1e3: checkcast java/util/List
      // 1e6: nop
      // 1e7: checkcast java/lang/Iterable
      // 1ea: astore 17
      // 1ec: nop
      // 1ed: bipush 0
      // 1ee: istore 18
      // 1f0: aload 17
      // 1f2: astore 19
      // 1f4: new java/util/ArrayList
      // 1f7: dup
      // 1f8: invokespecial java/util/ArrayList.<init> ()V
      // 1fb: checkcast java/util/Collection
      // 1fe: astore 20
      // 200: bipush 0
      // 201: istore 21
      // 203: aload 19
      // 205: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 20a: astore 22
      // 20c: aload 22
      // 20e: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 213: ifeq 25a
      // 216: aload 22
      // 218: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 21d: astore 23
      // 21f: aload 23
      // 221: checkcast java/lang/Number
      // 224: invokevirtual java/lang/Number.doubleValue ()D
      // 227: dstore 24
      // 229: bipush 0
      // 22a: istore 26
      // 22c: dconst_0
      // 22d: dload 24
      // 22f: dcmpg
      // 230: ifgt 249
      // 233: dload 24
      // 235: dload 7
      // 237: ldc2_w 0.15
      // 23a: invokestatic kotlin/ranges/RangesKt.coerceAtMost (DD)D
      // 23d: dcmpg
      // 23e: ifgt 245
      // 241: bipush 1
      // 242: goto 24a
      // 245: bipush 0
      // 246: goto 24a
      // 249: bipush 0
      // 24a: ifeq 20c
      // 24d: aload 20
      // 24f: aload 23
      // 251: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 256: pop
      // 257: goto 20c
      // 25a: aload 20
      // 25c: checkcast java/util/List
      // 25f: nop
      // 260: checkcast java/lang/Iterable
      // 263: invokestatic kotlin/collections/CollectionsKt.minOrNull (Ljava/lang/Iterable;)Ljava/lang/Double
      // 266: dup
      // 267: ifnull 270
      // 26a: invokevirtual java/lang/Double.doubleValue ()D
      // 26d: goto 274
      // 270: pop
      // 271: aload 12
      // 273: areturn
      // 274: dstore 14
      // 276: new net/minecraft/world/phys/Vec3
      // 279: dup
      // 27a: dconst_0
      // 27b: dload 14
      // 27d: dneg
      // 27e: dconst_0
      // 27f: invokespecial net/minecraft/world/phys/Vec3.<init> (DDD)V
      // 282: astore 16
      // 284: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot.Companion Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot$Companion
      // 287: aload 1
      // 288: aload 2
      // 289: fconst_0
      // 28a: bipush 0
      // 28b: bipush 0
      // 28c: aload 9
      // 28e: aconst_null
      // 28f: aconst_null
      // 290: sipush 216
      // 293: aconst_null
      // 294: invokestatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot$Companion.create$default (Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot$Companion;Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;FIZLkotlin/jvm/functions/Function1;Ljava/util/List;Ljava/util/List;ILjava/lang/Object;)Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot
      // 297: invokevirtual com/atsuishio/superbwarfare/api/vehicle/collision/AircraftCollisionSnapshot.terrainInfos$superbwarfare ()Ljava/util/List
      // 29a: astore 17
      // 29c: aload 0
      // 29d: getfield com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.query Lkotlin/jvm/functions/Function3
      // 2a0: aload 17
      // 2a2: aload 16
      // 2a4: getstatic net/minecraft/world/phys/Vec3.ZERO Lnet/minecraft/world/phys/Vec3
      // 2a7: dup
      // 2a8: ldc_w "ZERO"
      // 2ab: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 2ae: invokeinterface kotlin/jvm/functions/Function3.invoke (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 4
      // 2b3: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Probe
      // 2b6: astore 18
      // 2b8: aload 18
      // 2ba: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Probe.getComplete ()Z
      // 2bd: ifeq 305
      // 2c0: aload 18
      // 2c2: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Probe.getBodyOverlap ()Z
      // 2c5: ifne 305
      // 2c8: aload 18
      // 2ca: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Probe.getContact ()Lcom/atsuishio/superbwarfare/api/vehicle/flight/FixedWingContactSweep$Contact
      // 2cd: dup
      // 2ce: ifnull 300
      // 2d1: astore 21
      // 2d3: bipush 0
      // 2d4: istore 22
      // 2d6: aload 21
      // 2d8: invokevirtual com/atsuishio/superbwarfare/api/vehicle/flight/FixedWingContactSweep$Contact.getFraction ()D
      // 2db: ldc2_w 0.999999
      // 2de: dcmpg
      // 2df: iflt 2ee
      // 2e2: aload 21
      // 2e4: invokevirtual com/atsuishio/superbwarfare/api/vehicle/flight/FixedWingContactSweep$Contact.getPenetrationDepth ()D
      // 2e7: ldc2_w 1.0E-6
      // 2ea: dcmpl
      // 2eb: ifle 2f2
      // 2ee: bipush 1
      // 2ef: goto 2f3
      // 2f2: bipush 0
      // 2f3: nop
      // 2f4: bipush 1
      // 2f5: if_icmpne 2fc
      // 2f8: bipush 1
      // 2f9: goto 302
      // 2fc: bipush 0
      // 2fd: goto 302
      // 300: pop
      // 301: bipush 0
      // 302: ifeq 308
      // 305: aload 12
      // 307: areturn
      // 308: new org/joml/Matrix4d
      // 30b: dup
      // 30c: invokespecial org/joml/Matrix4d.<init> ()V
      // 30f: dconst_0
      // 310: dload 14
      // 312: dneg
      // 313: dconst_0
      // 314: invokevirtual org/joml/Matrix4d.translation (DDD)Lorg/joml/Matrix4d
      // 317: aload 2
      // 318: checkcast org/joml/Matrix4dc
      // 31b: invokevirtual org/joml/Matrix4d.mul (Lorg/joml/Matrix4dc;)Lorg/joml/Matrix4d
      // 31e: astore 19
      // 320: aload 0
      // 321: aload 1
      // 322: aload 19
      // 324: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 327: aload 19
      // 329: dload 3
      // 32a: dload 5
      // 32c: dconst_0
      // 32d: aload 9
      // 32f: bipush 16
      // 331: aconst_null
      // 332: invokestatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.plan$default (Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel;Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;DDDLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Plan
      // 335: areturn
      // 336: aload 11
      // 338: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 33b: checkcast java/lang/Iterable
      // 33e: astore 14
      // 340: bipush 0
      // 341: istore 15
      // 343: aload 14
      // 345: astore 16
      // 347: new java/util/ArrayList
      // 34a: dup
      // 34b: invokespecial java/util/ArrayList.<init> ()V
      // 34e: checkcast java/util/Collection
      // 351: astore 17
      // 353: bipush 0
      // 354: istore 18
      // 356: aload 16
      // 358: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 35d: astore 19
      // 35f: aload 19
      // 361: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 366: ifeq 39f
      // 369: aload 19
      // 36b: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 370: astore 20
      // 372: aload 20
      // 374: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 377: astore 21
      // 379: bipush 0
      // 37a: istore 22
      // 37c: aload 21
      // 37e: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 381: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 384: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 387: if_acmpne 38e
      // 38a: bipush 1
      // 38b: goto 38f
      // 38e: bipush 0
      // 38f: ifeq 35f
      // 392: aload 17
      // 394: aload 20
      // 396: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 39b: pop
      // 39c: goto 35f
      // 39f: aload 17
      // 3a1: checkcast java/util/List
      // 3a4: nop
      // 3a5: checkcast java/util/Collection
      // 3a8: astore 14
      // 3aa: aload 14
      // 3ac: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 3b1: ifeq 3bf
      // 3b4: bipush 0
      // 3b5: istore 15
      // 3b7: aload 11
      // 3b9: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 3bc: goto 3c1
      // 3bf: aload 14
      // 3c1: checkcast java/util/List
      // 3c4: astore 13
      // 3c6: nop
      // 3c7: aload 10
      // 3c9: checkcast java/lang/Iterable
      // 3cc: astore 15
      // 3ce: bipush 0
      // 3cf: istore 16
      // 3d1: aload 15
      // 3d3: instanceof java/util/Collection
      // 3d6: ifeq 3ea
      // 3d9: aload 15
      // 3db: checkcast java/util/Collection
      // 3de: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 3e3: ifeq 3ea
      // 3e6: bipush 0
      // 3e7: goto 428
      // 3ea: aload 15
      // 3ec: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 3f1: astore 17
      // 3f3: aload 17
      // 3f5: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 3fa: ifeq 427
      // 3fd: aload 17
      // 3ff: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 404: astore 18
      // 406: aload 18
      // 408: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 40b: astore 19
      // 40d: bipush 0
      // 40e: istore 20
      // 410: aload 19
      // 412: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 415: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.NOSE Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 418: if_acmpne 41f
      // 41b: bipush 1
      // 41c: goto 420
      // 41f: bipush 0
      // 420: ifeq 3f3
      // 423: bipush 1
      // 424: goto 428
      // 427: bipush 0
      // 428: ifeq 431
      // 42b: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.NOSE Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 42e: goto 49e
      // 431: aload 10
      // 433: checkcast java/lang/Iterable
      // 436: astore 15
      // 438: bipush 0
      // 439: istore 16
      // 43b: aload 15
      // 43d: instanceof java/util/Collection
      // 440: ifeq 454
      // 443: aload 15
      // 445: checkcast java/util/Collection
      // 448: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 44d: ifeq 454
      // 450: bipush 0
      // 451: goto 492
      // 454: aload 15
      // 456: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 45b: astore 17
      // 45d: aload 17
      // 45f: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 464: ifeq 491
      // 467: aload 17
      // 469: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 46e: astore 18
      // 470: aload 18
      // 472: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 475: astore 19
      // 477: bipush 0
      // 478: istore 20
      // 47a: aload 19
      // 47c: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 47f: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.TAIL Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 482: if_acmpne 489
      // 485: bipush 1
      // 486: goto 48a
      // 489: bipush 0
      // 48a: ifeq 45d
      // 48d: bipush 1
      // 48e: goto 492
      // 491: bipush 0
      // 492: ifeq 49b
      // 495: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.TAIL Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 498: goto 49e
      // 49b: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 49e: astore 14
      // 4a0: aload 13
      // 4a2: invokeinterface java/util/List.isEmpty ()Z 1
      // 4a7: ifeq 4ad
      // 4aa: aload 12
      // 4ac: areturn
      // 4ad: aload 14
      // 4af: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 4b2: if_acmpeq 58b
      // 4b5: aload 11
      // 4b7: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 4ba: checkcast java/lang/Iterable
      // 4bd: astore 15
      // 4bf: bipush 0
      // 4c0: istore 16
      // 4c2: aload 15
      // 4c4: instanceof java/util/Collection
      // 4c7: ifeq 4db
      // 4ca: aload 15
      // 4cc: checkcast java/util/Collection
      // 4cf: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 4d4: ifeq 4db
      // 4d7: bipush 0
      // 4d8: goto 51c
      // 4db: aload 15
      // 4dd: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 4e2: astore 17
      // 4e4: aload 17
      // 4e6: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 4eb: ifeq 51b
      // 4ee: aload 17
      // 4f0: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 4f5: astore 18
      // 4f7: aload 18
      // 4f9: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 4fc: astore 19
      // 4fe: bipush 0
      // 4ff: istore 20
      // 501: aload 19
      // 503: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 506: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 509: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 50c: if_acmpne 513
      // 50f: bipush 1
      // 510: goto 514
      // 513: bipush 0
      // 514: ifeq 4e4
      // 517: bipush 1
      // 518: goto 51c
      // 51b: bipush 0
      // 51c: ifeq 58b
      // 51f: aload 11
      // 521: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 524: checkcast java/lang/Iterable
      // 527: astore 15
      // 529: bipush 0
      // 52a: istore 16
      // 52c: aload 15
      // 52e: instanceof java/util/Collection
      // 531: ifeq 545
      // 534: aload 15
      // 536: checkcast java/util/Collection
      // 539: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 53e: ifeq 545
      // 541: bipush 0
      // 542: goto 585
      // 545: aload 15
      // 547: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 54c: astore 17
      // 54e: aload 17
      // 550: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 555: ifeq 584
      // 558: aload 17
      // 55a: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 55f: astore 18
      // 561: aload 18
      // 563: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 566: astore 19
      // 568: bipush 0
      // 569: istore 20
      // 56b: aload 19
      // 56d: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 570: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 573: aload 14
      // 575: if_acmpne 57c
      // 578: bipush 1
      // 579: goto 57d
      // 57c: bipush 0
      // 57d: ifeq 54e
      // 580: bipush 1
      // 581: goto 585
      // 584: bipush 0
      // 585: ifeq 58b
      // 588: aload 12
      // 58a: areturn
      // 58b: aload 11
      // 58d: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 590: checkcast java/lang/Iterable
      // 593: astore 16
      // 595: bipush 0
      // 596: istore 17
      // 598: aload 16
      // 59a: astore 18
      // 59c: new java/util/ArrayList
      // 59f: dup
      // 5a0: aload 16
      // 5a2: bipush 10
      // 5a4: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 5a7: invokespecial java/util/ArrayList.<init> (I)V
      // 5aa: checkcast java/util/Collection
      // 5ad: astore 19
      // 5af: bipush 0
      // 5b0: istore 20
      // 5b2: aload 18
      // 5b4: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 5b9: astore 21
      // 5bb: aload 21
      // 5bd: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 5c2: ifeq 5f0
      // 5c5: aload 21
      // 5c7: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 5cc: astore 22
      // 5ce: aload 19
      // 5d0: aload 22
      // 5d2: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 5d5: astore 23
      // 5d7: astore 36
      // 5d9: bipush 0
      // 5da: istore 24
      // 5dc: aload 23
      // 5de: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 5e1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 5e4: aload 36
      // 5e6: swap
      // 5e7: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 5ec: pop
      // 5ed: goto 5bb
      // 5f0: aload 19
      // 5f2: checkcast java/util/List
      // 5f5: nop
      // 5f6: checkcast java/lang/Iterable
      // 5f9: invokestatic kotlin/collections/CollectionsKt.toSet (Ljava/lang/Iterable;)Ljava/util/Set
      // 5fc: astore 15
      // 5fe: aload 11
      // 600: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 603: checkcast java/lang/Iterable
      // 606: astore 17
      // 608: bipush 0
      // 609: istore 18
      // 60b: aload 17
      // 60d: instanceof java/util/Collection
      // 610: ifeq 624
      // 613: aload 17
      // 615: checkcast java/util/Collection
      // 618: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 61d: ifeq 624
      // 620: bipush 0
      // 621: goto 665
      // 624: aload 17
      // 626: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 62b: astore 19
      // 62d: aload 19
      // 62f: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 634: ifeq 664
      // 637: aload 19
      // 639: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 63e: astore 20
      // 640: aload 20
      // 642: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 645: astore 21
      // 647: bipush 0
      // 648: istore 22
      // 64a: aload 21
      // 64c: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 64f: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getGroup ()Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 652: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 655: if_acmpne 65c
      // 658: bipush 1
      // 659: goto 65d
      // 65c: bipush 0
      // 65d: ifeq 62d
      // 660: bipush 1
      // 661: goto 665
      // 664: bipush 0
      // 665: ifeq 66d
      // 668: aload 14
      // 66a: goto 670
      // 66d: getstatic com/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup.MAIN Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup
      // 670: astore 16
      // 672: aload 10
      // 674: checkcast java/lang/Iterable
      // 677: astore 19
      // 679: bipush 0
      // 67a: istore 20
      // 67c: aload 19
      // 67e: astore 21
      // 680: new java/util/ArrayList
      // 683: dup
      // 684: invokespecial java/util/ArrayList.<init> ()V
      // 687: checkcast java/util/Collection
      // 68a: astore 22
      // 68c: bipush 0
      // 68d: istore 23
      // 68f: aload 21
      // 691: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 696: astore 24
      // 698: aload 24
      // 69a: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 69f: ifeq 6d9
      // 6a2: aload 24
      // 6a4: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 6a9: astore 25
      // 6ab: aload 25
      // 6ad: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 6b0: astore 26
      // 6b2: bipush 0
      // 6b3: istore 27
      // 6b5: aload 15
      // 6b7: aload 26
      // 6b9: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 6bc: invokeinterface java/util/Set.contains (Ljava/lang/Object;)Z 2
      // 6c1: ifne 6c8
      // 6c4: bipush 1
      // 6c5: goto 6c9
      // 6c8: bipush 0
      // 6c9: ifeq 698
      // 6cc: aload 22
      // 6ce: aload 25
      // 6d0: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 6d5: pop
      // 6d6: goto 698
      // 6d9: aload 22
      // 6db: checkcast java/util/List
      // 6de: nop
      // 6df: checkcast java/lang/Iterable
      // 6e2: new com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$plan$$inlined$compareBy$1
      // 6e5: dup
      // 6e6: aload 16
      // 6e8: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$plan$$inlined$compareBy$1.<init> (Lcom/atsuishio/superbwarfare/api/vehicle/collision/AircraftWheelContactGroup;)V
      // 6eb: checkcast java/util/Comparator
      // 6ee: astore 19
      // 6f0: new com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$plan$$inlined$thenBy$1
      // 6f3: dup
      // 6f4: aload 19
      // 6f6: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$plan$$inlined$thenBy$1.<init> (Ljava/util/Comparator;)V
      // 6f9: checkcast java/util/Comparator
      // 6fc: invokestatic kotlin/collections/CollectionsKt.minWithOrNull (Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/lang/Object
      // 6ff: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 702: dup
      // 703: ifnonnull 70a
      // 706: pop
      // 707: aload 12
      // 709: areturn
      // 70a: astore 17
      // 70c: aload 0
      // 70d: aload 17
      // 70f: aload 17
      // 711: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getWorld ()Lnet/minecraft/world/phys/Vec3
      // 714: getfield net/minecraft/world/phys/Vec3.y D
      // 717: aload 13
      // 719: invokestatic kotlin/collections/CollectionsKt.first (Ljava/util/List;)Ljava/lang/Object
      // 71c: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 71f: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 722: getfield net/minecraft/world/phys/Vec3.y D
      // 725: dsub
      // 726: invokestatic java/lang/Math.abs (D)D
      // 729: dconst_1
      // 72a: dadd
      // 72b: ldc2_w 16.0
      // 72e: invokestatic kotlin/ranges/RangesKt.coerceAtMost (DD)D
      // 731: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.floor (Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel;D)Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor
      // 734: astore 18
      // 736: aload 18
      // 738: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getComplete ()Z
      // 73b: ifeq 746
      // 73e: aload 18
      // 740: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 743: ifnonnull 749
      // 746: aload 12
      // 748: areturn
      // 749: aload 13
      // 74b: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 750: astore 19
      // 752: aload 19
      // 754: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 759: ifeq a37
      // 75c: aload 19
      // 75e: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 763: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 766: astore 20
      // 768: aconst_null
      // 769: astore 21
      // 76b: aload 20
      // 76d: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 770: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getLocalSupport ()Lnet/minecraft/world/phys/Vec3
      // 773: astore 21
      // 775: dconst_0
      // 776: dstore 37
      // 778: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 77b: aload 2
      // 77c: aload 21
      // 77e: aload 17
      // 780: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getLocalSupport ()Lnet/minecraft/world/phys/Vec3
      // 783: aload 18
      // 785: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 788: getfield net/minecraft/world/phys/Vec3.y D
      // 78b: dload 3
      // 78c: dload 5
      // 78e: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.settleDelta (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;DDD)D
      // 791: dstore 37
      // 793: dload 37
      // 795: invokestatic java/lang/Math.abs (D)D
      // 798: ldc2_w 1.0E-7
      // 79b: dcmpg
      // 79c: ifle 752
      // 79f: aload 20
      // 7a1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 7a4: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getDefinition ()Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftWheelContact
      // 7a7: invokevirtual com/atsuishio/superbwarfare/data/vehicle/subdata/AircraftWheelContact.getBounds ()Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainBox
      // 7aa: ifnull 8f2
      // 7ad: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 7b0: aload 2
      // 7b1: aload 21
      // 7b3: dload 3
      // 7b4: dload 37
      // 7b6: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.pitchAround (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;DD)Lorg/joml/Matrix4d
      // 7b9: astore 23
      // 7bb: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 7be: aload 1
      // 7bf: aload 23
      // 7c1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.sample (Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;)Ljava/util/List
      // 7c4: checkcast java/lang/Iterable
      // 7c7: astore 25
      // 7c9: bipush 0
      // 7ca: istore 26
      // 7cc: aload 25
      // 7ce: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 7d3: astore 27
      // 7d5: aload 27
      // 7d7: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 7dc: ifeq 80a
      // 7df: aload 27
      // 7e1: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 7e6: astore 28
      // 7e8: aload 28
      // 7ea: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 7ed: astore 29
      // 7ef: bipush 0
      // 7f0: istore 30
      // 7f2: aload 29
      // 7f4: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 7f7: aload 20
      // 7f9: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 7fc: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 7ff: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 802: ifeq 7d5
      // 805: aload 28
      // 807: goto 815
      // 80a: new java/util/NoSuchElementException
      // 80d: dup
      // 80e: ldc_w "Collection contains no element matching the predicate."
      // 811: invokespecial java/util/NoSuchElementException.<init> (Ljava/lang/String;)V
      // 814: athrow
      // 815: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 818: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getLocalSupport ()Lnet/minecraft/world/phys/Vec3
      // 81b: astore 24
      // 81d: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 820: aload 2
      // 821: aload 24
      // 823: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.transform (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 826: getfield net/minecraft/world/phys/Vec3.y D
      // 829: aload 20
      // 82b: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 82e: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getWorld ()Lnet/minecraft/world/phys/Vec3
      // 831: getfield net/minecraft/world/phys/Vec3.y D
      // 834: dsub
      // 835: dstore 25
      // 837: dload 25
      // 839: ldc2_w 1.0E-8
      // 83c: dcmpl
      // 83d: ifle 8c7
      // 840: aload 24
      // 842: aload 21
      // 844: invokevirtual net/minecraft/world/phys/Vec3.distanceToSqr (Lnet/minecraft/world/phys/Vec3;)D
      // 847: ldc2_w 1.0E-12
      // 84a: dcmpl
      // 84b: ifle 8c7
      // 84e: dconst_0
      // 84f: dstore 39
      // 851: dconst_0
      // 852: dstore 41
      // 854: dconst_1
      // 855: dstore 41
      // 857: bipush 30
      // 859: istore 29
      // 85b: bipush 0
      // 85c: istore 30
      // 85e: iload 30
      // 860: iload 29
      // 862: if_icmpge 8b6
      // 865: iload 30
      // 867: istore 31
      // 869: bipush 0
      // 86a: istore 32
      // 86c: dload 39
      // 86e: dload 41
      // 870: dadd
      // 871: ldc2_w 0.5
      // 874: dmul
      // 875: dstore 33
      // 877: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 87a: aload 2
      // 87b: aload 21
      // 87d: dload 3
      // 87e: dload 37
      // 880: dload 33
      // 882: dmul
      // 883: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.pitchAround (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;DD)Lorg/joml/Matrix4d
      // 886: astore 35
      // 888: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 88b: aload 35
      // 88d: aload 24
      // 88f: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.transform (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 892: getfield net/minecraft/world/phys/Vec3.y D
      // 895: aload 20
      // 897: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 89a: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getWorld ()Lnet/minecraft/world/phys/Vec3
      // 89d: getfield net/minecraft/world/phys/Vec3.y D
      // 8a0: dcmpl
      // 8a1: ifle 8ab
      // 8a4: dload 33
      // 8a6: dstore 39
      // 8a8: goto 8af
      // 8ab: dload 33
      // 8ad: dstore 41
      // 8af: nop
      // 8b0: iinc 30 1
      // 8b3: goto 85e
      // 8b6: dload 37
      // 8b8: dload 39
      // 8ba: dload 41
      // 8bc: dadd
      // 8bd: ldc2_w 0.5
      // 8c0: dmul
      // 8c1: dmul
      // 8c2: dstore 37
      // 8c4: goto 8e6
      // 8c7: aload 24
      // 8c9: astore 21
      // 8cb: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 8ce: aload 2
      // 8cf: aload 21
      // 8d1: aload 17
      // 8d3: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getLocalSupport ()Lnet/minecraft/world/phys/Vec3
      // 8d6: aload 18
      // 8d8: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Floor.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 8db: getfield net/minecraft/world/phys/Vec3.y D
      // 8de: dload 3
      // 8df: dload 5
      // 8e1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.settleDelta (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;DDD)D
      // 8e4: dstore 37
      // 8e6: dload 37
      // 8e8: invokestatic java/lang/Math.abs (D)D
      // 8eb: ldc2_w 1.0E-7
      // 8ee: dcmpg
      // 8ef: ifle 752
      // 8f2: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 8f5: aload 2
      // 8f6: aload 21
      // 8f8: dload 3
      // 8f9: dload 37
      // 8fb: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.pitchAround (Lorg/joml/Matrix4d;Lnet/minecraft/world/phys/Vec3;DD)Lorg/joml/Matrix4d
      // 8fe: astore 23
      // 900: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // 903: aload 1
      // 904: aload 23
      // 906: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.sample (Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;)Ljava/util/List
      // 909: checkcast java/lang/Iterable
      // 90c: astore 25
      // 90e: bipush 0
      // 90f: istore 26
      // 911: aload 25
      // 913: bipush 10
      // 915: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 918: invokestatic kotlin/collections/MapsKt.mapCapacity (I)I
      // 91b: bipush 16
      // 91d: invokestatic kotlin/ranges/RangesKt.coerceAtLeast (II)I
      // 920: istore 27
      // 922: aload 25
      // 924: astore 28
      // 926: new java/util/LinkedHashMap
      // 929: dup
      // 92a: iload 27
      // 92c: invokespecial java/util/LinkedHashMap.<init> (I)V
      // 92f: checkcast java/util/Map
      // 932: astore 29
      // 934: bipush 0
      // 935: istore 30
      // 937: aload 28
      // 939: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 93e: astore 31
      // 940: aload 31
      // 942: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 947: ifeq 974
      // 94a: aload 31
      // 94c: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 951: astore 32
      // 953: aload 29
      // 955: aload 32
      // 957: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 95a: astore 33
      // 95c: astore 36
      // 95e: bipush 0
      // 95f: istore 34
      // 961: aload 33
      // 963: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 966: aload 36
      // 968: swap
      // 969: aload 32
      // 96b: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 970: pop
      // 971: goto 940
      // 974: aload 29
      // 976: nop
      // 977: astore 24
      // 979: aload 11
      // 97b: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getRows ()Ljava/util/List
      // 97e: checkcast java/lang/Iterable
      // 981: astore 25
      // 983: bipush 0
      // 984: istore 26
      // 986: aload 25
      // 988: instanceof java/util/Collection
      // 98b: ifeq 99f
      // 98e: aload 25
      // 990: checkcast java/util/Collection
      // 993: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 998: ifeq 99f
      // 99b: bipush 0
      // 99c: goto 9f8
      // 99f: aload 25
      // 9a1: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 9a6: astore 27
      // 9a8: aload 27
      // 9aa: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 9af: ifeq 9f7
      // 9b2: aload 27
      // 9b4: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 9b9: astore 28
      // 9bb: aload 28
      // 9bd: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact
      // 9c0: astore 29
      // 9c2: bipush 0
      // 9c3: istore 30
      // 9c5: aload 24
      // 9c7: aload 29
      // 9c9: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getWheel ()Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 9cc: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getId ()Ljava/lang/String
      // 9cf: invokestatic kotlin/collections/MapsKt.getValue (Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Object
      // 9d2: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel
      // 9d5: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry$Wheel.getWorld ()Lnet/minecraft/world/phys/Vec3
      // 9d8: getfield net/minecraft/world/phys/Vec3.y D
      // 9db: aload 29
      // 9dd: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contact.getPoint ()Lnet/minecraft/world/phys/Vec3
      // 9e0: getfield net/minecraft/world/phys/Vec3.y D
      // 9e3: ldc2_w 1.0E-6
      // 9e6: dsub
      // 9e7: dcmpg
      // 9e8: ifge 9ef
      // 9eb: bipush 1
      // 9ec: goto 9f0
      // 9ef: bipush 0
      // 9f0: ifeq 9a8
      // 9f3: bipush 1
      // 9f4: goto 9f8
      // 9f7: bipush 0
      // 9f8: ifne 752
      // 9fb: aload 0
      // 9fc: aload 1
      // 9fd: aload 2
      // 9fe: aload 23
      // a00: aload 10
      // a02: aload 21
      // a04: dload 3
      // a05: dload 37
      // a07: aload 9
      // a09: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.clearSettlingPath (Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;Lorg/joml/Matrix4d;Ljava/util/List;Lnet/minecraft/world/phys/Vec3;DDLkotlin/jvm/functions/Function1;)Z
      // a0c: ifeq 752
      // a0f: aload 0
      // a10: getstatic com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.INSTANCE Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry
      // a13: aload 1
      // a14: aload 23
      // a16: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelGeometry.sample (Lcom/atsuishio/superbwarfare/data/vehicle/subdata/AircraftTerrainContact;Lorg/joml/Matrix4d;)Ljava/util/List
      // a19: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel.contacts (Ljava/util/List;)Lcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts
      // a1c: astore 25
      // a1e: aload 25
      // a20: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts.getComplete ()Z
      // a23: ifne a29
      // a26: aload 12
      // a28: areturn
      // a29: new com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Plan
      // a2c: dup
      // a2d: aload 23
      // a2f: dload 37
      // a31: aload 25
      // a33: invokespecial com/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Plan.<init> (Lorg/joml/Matrix4d;DLcom/atsuishio/superbwarfare/entity/vehicle/base/AircraftWheelSupportKernel$Contacts;)V
      // a36: areturn
      // a37: aload 12
      // a39: areturn
   }

   private fun clearSettlingPath(
      data: AircraftTerrainContact,
      frame: Matrix4d,
      next: Matrix4d,
      samples: List<Wheel>,
      anchor: Vec3,
      roll: Double,
      delta: Double,
      bonePose: ((String) -> Matrix4d)?
   ): Boolean {
      val midpoint: Matrix4d = AircraftWheelGeometry.INSTANCE.pitchAround(frame, anchor, roll, delta * 0.5)
      val clearance: java.lang.Iterable = AircraftCollisionSnapshot.Companion.create$default(
            AircraftCollisionSnapshot.Companion, data, midpoint, 0.0F, 0, false, bonePose, null, null, 216, null
         )
         .terrainInfos$superbwarfare()
      val wheel: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filterNot$iv) {
         if (!(`$i$f$map` as OBBInfo).getLandingGear()) {
            wheel.add(`$i$f$map`)
         }
      }

      for (Pair var31 : CollectionsKt.zip((java.util.List)destination$iv$iv, data.bodyVolumes())) {
         val `$this$associateBy$iv`: OBBInfo = var31.component1() as OBBInfo
         val var36: AircraftTerrainBox = var31.component2() as AircraftTerrainBox
         var var41: Vec3 = var36.getMinimum().add(var36.getMaximum()).scale(0.5)
         if (!(var36.getBone() == "hull")) {
            if (bonePose == null) {
               throw IllegalArgumentException("Required value was null.".toString())
            }

            val var45: Vector3d = (bonePose.invoke(var36.getBone()) as Matrix4d).transformPosition(Vector3d(var41.x, var41.y, var41.z))
            var41 = Vec3(var45.x, var45.y, var45.z)
         }

         val var52: Double = 2.0
            * (var41.distanceTo(anchor) + var36.getMaximum().subtract(var36.getMinimum()).length() * 0.5)
            * Math.sin(Math.toRadians(Math.abs(delta)) * 0.25)
         `$this$associateBy$iv`.getOBB().extents().add(var52, var52, var52)
      }

      var var10000: Function3 = this.query
      var var10002: Vec3 = Vec3.ZERO
      var var10003: Vec3 = Vec3.ZERO
      val var30: AircraftWheelSupportKernel.Probe = var10000.invoke(wheel as java.util.List, var10002, var10003) as AircraftWheelSupportKernel.Probe
      if (var30.getComplete() && !var30.getBodyOverlap() && var30.getContact() == null) {
         val var33: java.lang.Iterable = AircraftWheelGeometry.INSTANCE.sample(data, next)
         val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var33, 10)), 16)
         )

         for (Object element$iv$ivx : $this$associateBy$iv) {
            `destination$iv$ivx`.put((`element$iv$ivx` as AircraftWheelGeometry.Wheel).getId(), `element$iv$ivx`)
         }

         val var32: java.util.Map = `destination$iv$ivx`
         if (data.hasWheelVolumes()) {
            for (Matrix4d pose : CollectionsKt.listOf(new Matrix4d[]{midpoint, next})) {
               var10000 = this.query
               val var47: java.lang.Iterable = AircraftWheelGeometry.INSTANCE.sample(data, var39)
               val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var47, 10))

               for (Object item$iv$iv : var47) {
                  `destination$iv$ivxx`.add((var62 as AircraftWheelGeometry.Wheel).terrainInfo())
               }

               val var10001: java.util.List = `destination$iv$ivxx` as java.util.List
               var10002 = Vec3.ZERO
               var10003 = Vec3.ZERO
               val var43: AircraftWheelSupportKernel.Probe = var10000.invoke(var10001, var10002, var10003) as AircraftWheelSupportKernel.Probe
               if (!var43.getComplete() || var43.getBodyOverlap()) {
                  return false
               }

               val var64: FixedWingContactSweep.Contact = var43.getContact()
               if (var64 != null && var64.getPenetrationDepth() > 1.0E-6) {
                  return false
               }
            }
         }

         val var35: java.util.Iterator = samples.iterator()

         while (true) {
            if (!var35.hasNext()) {
               return true
            }

            val var40: AircraftWheelGeometry.Wheel = var35.next() as AircraftWheelGeometry.Wheel
            val var44: Vec3 = (MapsKt.getValue(var32, var40.getId()) as AircraftWheelGeometry.Wheel).getWorld().subtract(var40.getWorld())
            if (!(var44.lengthSqr() <= 1.0E-14)) {
               var10000 = this.query
               val var69: java.util.List = CollectionsKt.listOf(AircraftWheelGeometry.INSTANCE.pointInfo(var40.getWorld(), var40.getOrientation()))
               var10003 = Vec3.ZERO
               val var48: AircraftWheelSupportKernel.Probe = var10000.invoke(var69, var44, var10003) as AircraftWheelSupportKernel.Probe
               if (!var48.getComplete()) {
                  break
               }

               val var67: FixedWingContactSweep.Contact = var48.getContact()
               if (var67 != null && (var67.getFraction() < 0.999999 || var67.getPenetrationDepth() > 1.0E-6)) {
                  break
               }
            }
         }

         return false
      } else {
         return false
      }
   }

   private companion object {
      public const val CONTACT_EPSILON: Double
   }

   public data class Contact(wheel: Wheel, point: Vec3) {
      public final val wheel: Wheel
      public final val point: Vec3

      init {
         this.wheel = wheel
         this.point = point
      }

      public operator fun component1(): Wheel {
         return this.wheel
      }

      public operator fun component2(): Vec3 {
         return this.point
      }

      public fun copy(wheel: Wheel = this.wheel, point: Vec3 = this.point): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact {
         return AircraftWheelSupportKernel.Contact(wheel, point)
      }

      public override fun toString(): String {
         return "Contact(wheel=${this.wheel}, point=${this.point})"
      }

      public override fun hashCode(): Int {
         return this.wheel.hashCode() * 31 + this.point.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelSupportKernel.Contact) {
            return false
         } else {
            val var2: AircraftWheelSupportKernel.Contact = other as AircraftWheelSupportKernel.Contact
            if (!(this.wheel == (other as AircraftWheelSupportKernel.Contact).wheel)) {
               return false
            } else {
               return this.point == var2.point
            }
         }
      }
   }

   public data class Contacts(rows: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact>, complete: Boolean) {
      public final val rows: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact>
      public final val complete: Boolean

      init {
         this.rows = rows
         this.complete = complete
      }

      public operator fun component1(): List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact> {
         return this.rows
      }

      public operator fun component2(): Boolean {
         return this.complete
      }

      public fun copy(
         rows: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact> = this.rows,
         complete: Boolean = this.complete
      ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts {
         return AircraftWheelSupportKernel.Contacts(rows, complete)
      }

      public override fun toString(): String {
         return "Contacts(rows=${this.rows}, complete=${this.complete})"
      }

      public override fun hashCode(): Int {
         return this.rows.hashCode() * 31 + java.lang.Boolean.hashCode(this.complete)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelSupportKernel.Contacts) {
            return false
         } else {
            val var2: AircraftWheelSupportKernel.Contacts = other as AircraftWheelSupportKernel.Contacts
            if (!(this.rows == (other as AircraftWheelSupportKernel.Contacts).rows)) {
               return false
            } else {
               return this.complete == var2.complete
            }
         }
      }
   }

   private data class Floor(point: Vec3?, complete: Boolean) {
      public final val point: Vec3?
      public final val complete: Boolean

      init {
         this.point = point
         this.complete = complete
      }

      public operator fun component1(): Vec3? {
         return this.point
      }

      public operator fun component2(): Boolean {
         return this.complete
      }

      public fun copy(point: Vec3? = this.point, complete: Boolean = this.complete): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Floor {
         return AircraftWheelSupportKernel.Floor(point, complete)
      }

      public override fun toString(): String {
         return "Floor(point=${this.point}, complete=${this.complete})"
      }

      public override fun hashCode(): Int {
         return (if (this.point == null) 0 else this.point.hashCode()) * 31 + java.lang.Boolean.hashCode(this.complete)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelSupportKernel.Floor) {
            return false
         } else {
            val var2: AircraftWheelSupportKernel.Floor = other as AircraftWheelSupportKernel.Floor
            if (!(this.point == (other as AircraftWheelSupportKernel.Floor).point)) {
               return false
            } else {
               return this.complete == var2.complete
            }
         }
      }
   }

   public data class Plan(frame: Matrix4d, deltaPitch: Double, contacts: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts) {
      public final val frame: Matrix4d
      public final val deltaPitch: Double
      public final val contacts: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts

      init {
         this.frame = frame
         this.deltaPitch = deltaPitch
         this.contacts = contacts
      }

      public operator fun component1(): Matrix4d {
         return this.frame
      }

      public operator fun component2(): Double {
         return this.deltaPitch
      }

      public operator fun component3(): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts {
         return this.contacts
      }

      public fun copy(
         frame: Matrix4d = this.frame,
         deltaPitch: Double = this.deltaPitch,
         contacts: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contacts = this.contacts
      ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Plan {
         return AircraftWheelSupportKernel.Plan(frame, deltaPitch, contacts)
      }

      public override fun toString(): String {
         return "Plan(frame=${this.frame}, deltaPitch=${this.deltaPitch}, contacts=${this.contacts})"
      }

      public override fun hashCode(): Int {
         return (this.frame.hashCode() * 31 + java.lang.Double.hashCode(this.deltaPitch)) * 31 + this.contacts.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelSupportKernel.Plan) {
            return false
         } else {
            val var2: AircraftWheelSupportKernel.Plan = other as AircraftWheelSupportKernel.Plan
            if (!(this.frame == (other as AircraftWheelSupportKernel.Plan).frame)) {
               return false
            } else if (java.lang.Double.compare(this.deltaPitch, var2.deltaPitch) != 0) {
               return false
            } else {
               return this.contacts == var2.contacts
            }
         }
      }
   }

   public data class Probe(contact: FixedWingContactSweep.Contact?, complete: Boolean, bodyOverlap: Boolean = false) {
      public final val contact: FixedWingContactSweep.Contact?
      public final val complete: Boolean
      public final val bodyOverlap: Boolean

      init {
         this.contact = contact
         this.complete = complete
         this.bodyOverlap = bodyOverlap
      }

      public operator fun component1(): FixedWingContactSweep.Contact? {
         return this.contact
      }

      public operator fun component2(): Boolean {
         return this.complete
      }

      public operator fun component3(): Boolean {
         return this.bodyOverlap
      }

      public fun copy(contact: FixedWingContactSweep.Contact? = this.contact, complete: Boolean = this.complete, bodyOverlap: Boolean = this.bodyOverlap): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Probe {
         return AircraftWheelSupportKernel.Probe(contact, complete, bodyOverlap)
      }

      public override fun toString(): String {
         return "Probe(contact=${this.contact}, complete=${this.complete}, bodyOverlap=${this.bodyOverlap})"
      }

      public override fun hashCode(): Int {
         return ((if (this.contact == null) 0 else this.contact.hashCode()) * 31 + java.lang.Boolean.hashCode(this.complete)) * 31
            + java.lang.Boolean.hashCode(this.bodyOverlap)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelSupportKernel.Probe) {
            return false
         } else {
            val var2: AircraftWheelSupportKernel.Probe = other as AircraftWheelSupportKernel.Probe
            if (!(this.contact == (other as AircraftWheelSupportKernel.Probe).contact)) {
               return false
            } else if (this.complete != var2.complete) {
               return false
            } else {
               return this.bodyOverlap == var2.bodyOverlap
            }
         }
      }
   }
}
