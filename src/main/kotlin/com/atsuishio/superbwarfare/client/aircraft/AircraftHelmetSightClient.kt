package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerHud.Search
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector3d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftHelmetSightClient {
   private const val GREEN: Int = -12779676
   private const val DIM: Int = -1331650400
   private const val RESEND_DEGREES: Double = 0.25
   private const val KEEPALIVE_TICKS: Int = 6
   private final var latest: com.atsuishio.superbwarfare.client.aircraft.AircraftHelmetSightClient.Cue?
   private final var latestAge: Int = 1073741823
   private final var lastSent: Vec3?
   private final var ticksSinceSend: Int = 1073741823
   private final var reporting: VehicleEntity?

   private fun limit(vehicle: VehicleEntity, seek: AircraftSeekView?): Double? {
      if (seek != null && seek.getActiveAam() && seek.getCategory() == "AIR_TO_AIR") {
         val var10000: java.lang.String = AircraftStoreWeapons.INSTANCE.mountId(seek.getWeaponId())
         label19@
         if (var10000 == null) {
            return null
         } else {
            val var5: JsonObject = AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, var10000)
            return if (var5 == null) null else AircraftHelmetSight.limit(AircraftArmamentManager.definition(vehicle), var5)
         }
      } else {
         return null
      }
   }

   private fun sample(vehicle: VehicleEntity, seek: AircraftSeekView?, partial: Float): com.atsuishio.superbwarfare.client.aircraft.AircraftHelmetSightClient.Cue? {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player == null) {
         return null
      } else {
         val player: LocalPlayer = mc.player
         if (mc.options.getCameraType() != CameraType.FIRST_PERSON || mc.cameraEntity != player) {
            return null
         } else if (!VehicleFreeCameraController.isActive(player as Player)) {
            return null
         } else if (!AircraftArmamentClient.isPodActive(vehicle) && !AircraftTvClient.activeFor(vehicle)) {
            val var10000: java.lang.Double = this.limit(vehicle, seek)
            if (var10000 == null) {
               return null
            } else {
               val limit: Double = var10000
               val view: Vec3 = Vec3(mc.gameRenderer.getMainCamera().getLookVector())
               var transform: Double = view.x
               if (!java.lang.Double.isInfinite(view.x) && !java.lang.Double.isNaN(transform)) {
                  transform = view.y
                  if (!java.lang.Double.isInfinite(view.y) && !java.lang.Double.isNaN(transform)) {
                     transform = view.z
                     if (!java.lang.Double.isInfinite(view.z) && !java.lang.Double.isNaN(transform) && !(view.lengthSqr() < 0.5)) {
                        val var17: Matrix4d = vehicle.getVehicleTransform(partial)
                        val n: Vector3d = var17.transformDirection(Vector3d(0.0, 0.0, 1.0)).normalize()
                        val off: Double = AircraftHelmetSight.angleDegrees(Vec3(n.x, n.y, n.z), view)
                        if (off < 2.0) {
                           return null
                        }

                        val l: Vector3d = Matrix4d(var17 as Matrix4dc).invert().transformDirection(Vector3d(view.x, view.y, view.z)).normalize()
                        val var10003: Vec3 = view.normalize()
                        return AircraftHelmetSightClient.Cue(vehicle, var10003, Vec3(l.x, l.y, l.z), off, limit)
                     }
                  }
               }

               return null
            }
         } else {
            return null
         }
      }
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         val vehicle: VehicleEntity = AircraftArmamentClient.INSTANCE.operatedVehicle$superbwarfare()
         val var10000: AircraftHelmetSightClient.Cue
         if (latest != null) {
            val var6: AircraftHelmetSightClient.Cue = latest
            var10000 = if (vehicle != null && latest.getVehicle() === vehicle && var6.getWithin() && latestAge <= 2 && mc.screen == null && !mc.isPaused())
               latest
               else
               null
         } else {
            var10000 = null
         }

         var moved: Int = ticksSinceSend++
         moved = latestAge++
         if (reporting != null && reporting != vehicle) {
            reporting = null
            lastSent = null
         }

         if (vehicle == null) {
            latest = null
         } else {
            if (var10000 != null) {
               if (ticksSinceSend >= 2L && (lastSent == null || AircraftHelmetSight.angleDegrees(lastSent, var10000.getLocal()) > 0.25 || ticksSinceSend >= 6)) {
                  val var24: AircraftArmamentClient = AircraftArmamentClient.INSTANCE
                  val var20: JsonObject = JsonObject()
                  val var22: JsonArray = JsonArray()
                  var22.add(var10000.getLocal().x)
                  var22.add(var10000.getLocal().y)
                  var22.add(var10000.getLocal().z)
                  var20.add("Direction", var22 as JsonElement)
                  if (var24.request("HELMET", var20)) {
                     lastSent = var10000.getLocal()
                     ticksSinceSend = 0
                     reporting = vehicle
                  }
               }
            } else if (reporting === vehicle) {
               AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "HELMET", null, 2, null)
               reporting = null
               lastSent = null
               ticksSinceSend = 0
            }
         }
      }
   }

   public fun render(graphics: GuiGraphics, vehicle: VehicleEntity, seek: AircraftSeekView?, partial: Float, width: Int, height: Int): Search? {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc_w "graphics"
      // 004: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 007: aload 2
      // 008: ldc_w "vehicle"
      // 00b: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 00e: aload 0
      // 00f: aload 2
      // 010: aload 3
      // 011: fload 4
      // 013: invokespecial com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient.sample (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;Lcom/atsuishio/superbwarfare/client/aircraft/AircraftSeekView;F)Lcom/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient$Cue
      // 016: astore 7
      // 018: aload 7
      // 01a: putstatic com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient.latest Lcom/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient$Cue
      // 01d: bipush 0
      // 01e: putstatic com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient.latestAge I
      // 021: aload 7
      // 023: dup
      // 024: ifnonnull 02a
      // 027: pop
      // 028: aconst_null
      // 029: areturn
      // 02a: pop
      // 02b: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 02e: astore 8
      // 030: aload 8
      // 032: getfield net/minecraft/client/Minecraft.gameRenderer Lnet/minecraft/client/renderer/GameRenderer
      // 035: invokevirtual net/minecraft/client/renderer/GameRenderer.getMainCamera ()Lnet/minecraft/client/Camera
      // 038: astore 9
      // 03a: new net/minecraft/world/phys/Vec3
      // 03d: dup
      // 03e: aload 9
      // 040: invokevirtual net/minecraft/client/Camera.getLookVector ()Lorg/joml/Vector3f
      // 043: invokespecial net/minecraft/world/phys/Vec3.<init> (Lorg/joml/Vector3f;)V
      // 046: astore 10
      // 048: new net/minecraft/world/phys/Vec3
      // 04b: dup
      // 04c: aload 9
      // 04e: invokevirtual net/minecraft/client/Camera.getUpVector ()Lorg/joml/Vector3f
      // 051: invokespecial net/minecraft/world/phys/Vec3.<init> (Lorg/joml/Vector3f;)V
      // 054: astore 11
      // 056: aload 9
      // 058: invokevirtual net/minecraft/client/Camera.getPosition ()Lnet/minecraft/world/phys/Vec3
      // 05b: aload 10
      // 05d: ldc2_w 100.0
      // 060: invokevirtual net/minecraft/world/phys/Vec3.scale (D)Lnet/minecraft/world/phys/Vec3
      // 063: invokevirtual net/minecraft/world/phys/Vec3.add (Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 066: dup
      // 067: ldc_w "add(...)"
      // 06a: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 06d: invokestatic com/atsuishio/superbwarfare/tools/VectorToolKt.worldToScreen (Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 070: astore 12
      // 072: aload 12
      // 074: getfield net/minecraft/world/phys/Vec3.z D
      // 077: ldc2_w 0.01
      // 07a: dcmpg
      // 07b: ifle 0bc
      // 07e: aload 12
      // 080: getfield net/minecraft/world/phys/Vec3.x D
      // 083: dstore 13
      // 085: dload 13
      // 087: invokestatic java/lang/Double.isInfinite (D)Z
      // 08a: ifne 099
      // 08d: dload 13
      // 08f: invokestatic java/lang/Double.isNaN (D)Z
      // 092: ifne 099
      // 095: bipush 1
      // 096: goto 09a
      // 099: bipush 0
      // 09a: ifeq 0bc
      // 09d: aload 12
      // 09f: getfield net/minecraft/world/phys/Vec3.y D
      // 0a2: dstore 13
      // 0a4: dload 13
      // 0a6: invokestatic java/lang/Double.isInfinite (D)Z
      // 0a9: ifne 0b8
      // 0ac: dload 13
      // 0ae: invokestatic java/lang/Double.isNaN (D)Z
      // 0b1: ifne 0b8
      // 0b4: bipush 1
      // 0b5: goto 0b9
      // 0b8: bipush 0
      // 0b9: ifne 0be
      // 0bc: aconst_null
      // 0bd: areturn
      // 0be: ldc2_w 4.0
      // 0c1: invokestatic java/lang/Math.toRadians (D)D
      // 0c4: dstore 13
      // 0c6: aload 9
      // 0c8: invokevirtual net/minecraft/client/Camera.getPosition ()Lnet/minecraft/world/phys/Vec3
      // 0cb: aload 10
      // 0cd: dload 13
      // 0cf: invokestatic java/lang/Math.cos (D)D
      // 0d2: ldc2_w 100.0
      // 0d5: dmul
      // 0d6: invokevirtual net/minecraft/world/phys/Vec3.scale (D)Lnet/minecraft/world/phys/Vec3
      // 0d9: invokevirtual net/minecraft/world/phys/Vec3.add (Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 0dc: aload 11
      // 0de: dload 13
      // 0e0: invokestatic java/lang/Math.sin (D)D
      // 0e3: ldc2_w 100.0
      // 0e6: dmul
      // 0e7: invokevirtual net/minecraft/world/phys/Vec3.scale (D)Lnet/minecraft/world/phys/Vec3
      // 0ea: invokevirtual net/minecraft/world/phys/Vec3.add (Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 0ed: dup
      // 0ee: ldc_w "add(...)"
      // 0f1: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 0f4: invokestatic com/atsuishio/superbwarfare/tools/VectorToolKt.worldToScreen (Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3
      // 0f7: astore 15
      // 0f9: aload 15
      // 0fb: getfield net/minecraft/world/phys/Vec3.x D
      // 0fe: aload 12
      // 100: getfield net/minecraft/world/phys/Vec3.x D
      // 103: dsub
      // 104: aload 15
      // 106: getfield net/minecraft/world/phys/Vec3.y D
      // 109: aload 12
      // 10b: getfield net/minecraft/world/phys/Vec3.y D
      // 10e: dsub
      // 10f: invokestatic java/lang/Math.hypot (DD)D
      // 112: invokestatic java/lang/Double.valueOf (D)Ljava/lang/Double
      // 115: astore 19
      // 117: aload 19
      // 119: checkcast java/lang/Number
      // 11c: invokevirtual java/lang/Number.doubleValue ()D
      // 11f: dstore 20
      // 121: bipush 0
      // 122: istore 22
      // 124: dload 20
      // 126: dstore 23
      // 128: dload 23
      // 12a: invokestatic java/lang/Double.isInfinite (D)Z
      // 12d: ifne 13c
      // 130: dload 23
      // 132: invokestatic java/lang/Double.isNaN (D)Z
      // 135: ifne 13c
      // 138: bipush 1
      // 139: goto 13d
      // 13c: bipush 0
      // 13d: nop
      // 13e: ifeq 146
      // 141: aload 19
      // 143: goto 147
      // 146: aconst_null
      // 147: dup
      // 148: ifnull 15e
      // 14b: invokevirtual java/lang/Double.doubleValue ()D
      // 14e: ldc2_w 4.0
      // 151: iload 6
      // 153: i2d
      // 154: ldc2_w 0.25
      // 157: dmul
      // 158: invokestatic kotlin/ranges/RangesKt.coerceIn (DDD)D
      // 15b: goto 161
      // 15e: pop
      // 15f: aconst_null
      // 160: areturn
      // 161: dstore 16
      // 163: aload 7
      // 165: invokevirtual com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient$Cue.getWithin ()Z
      // 168: ifeq 170
      // 16b: ldc -12779676
      // 16d: goto 172
      // 170: ldc -1331650400
      // 172: istore 18
      // 174: aload 1
      // 175: bipush 0
      // 176: bipush 0
      // 177: iload 5
      // 179: iload 6
      // 17b: invokevirtual net/minecraft/client/gui/GuiGraphics.enableScissor (IIII)V
      // 17e: nop
      // 17f: aconst_null
      // 180: astore 19
      // 182: bipush 0
      // 183: istore 20
      // 185: iload 20
      // 187: bipush 65
      // 189: if_icmpge 1ed
      // 18c: iload 20
      // 18e: i2d
      // 18f: ldc2_w 3.141592653589793
      // 192: dmul
      // 193: bipush 2
      // 194: i2d
      // 195: dmul
      // 196: bipush 64
      // 198: i2d
      // 199: ddiv
      // 19a: dstore 21
      // 19c: new net/minecraft/world/phys/Vec3
      // 19f: dup
      // 1a0: aload 12
      // 1a2: getfield net/minecraft/world/phys/Vec3.x D
      // 1a5: dload 21
      // 1a7: invokestatic java/lang/Math.cos (D)D
      // 1aa: dload 16
      // 1ac: dmul
      // 1ad: dadd
      // 1ae: aload 12
      // 1b0: getfield net/minecraft/world/phys/Vec3.y D
      // 1b3: dload 21
      // 1b5: invokestatic java/lang/Math.sin (D)D
      // 1b8: dload 16
      // 1ba: dmul
      // 1bb: dsub
      // 1bc: dconst_1
      // 1bd: invokespecial net/minecraft/world/phys/Vec3.<init> (DDD)V
      // 1c0: astore 23
      // 1c2: aload 19
      // 1c4: dup
      // 1c5: ifnull 1e1
      // 1c8: astore 25
      // 1ca: bipush 0
      // 1cb: istore 26
      // 1cd: getstatic com/atsuishio/superbwarfare/client/aircraft/AircraftSeekerHud.INSTANCE Lcom/atsuishio/superbwarfare/client/aircraft/AircraftSeekerHud
      // 1d0: aload 1
      // 1d1: aload 25
      // 1d3: aload 23
      // 1d5: iload 5
      // 1d7: iload 6
      // 1d9: iload 18
      // 1db: invokevirtual com/atsuishio/superbwarfare/client/aircraft/AircraftSeekerHud.line$superbwarfare (Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;III)V
      // 1de: goto 1e3
      // 1e1: pop
      // 1e2: nop
      // 1e3: aload 23
      // 1e5: astore 19
      // 1e7: iinc 20 1
      // 1ea: goto 185
      // 1ed: aload 1
      // 1ee: aload 12
      // 1f0: getfield net/minecraft/world/phys/Vec3.x D
      // 1f3: d2i
      // 1f4: aload 12
      // 1f6: getfield net/minecraft/world/phys/Vec3.y D
      // 1f9: d2i
      // 1fa: aload 12
      // 1fc: getfield net/minecraft/world/phys/Vec3.x D
      // 1ff: d2i
      // 200: bipush 1
      // 201: iadd
      // 202: aload 12
      // 204: getfield net/minecraft/world/phys/Vec3.y D
      // 207: d2i
      // 208: bipush 1
      // 209: iadd
      // 20a: iload 18
      // 20c: invokevirtual net/minecraft/client/gui/GuiGraphics.fill (IIIII)V
      // 20f: aload 7
      // 211: invokevirtual com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient$Cue.getWithin ()Z
      // 214: ifeq 21d
      // 217: ldc_w "HMS"
      // 21a: goto 220
      // 21d: ldc_w "HMS LIMIT"
      // 220: astore 20
      // 222: aload 1
      // 223: aload 8
      // 225: getfield net/minecraft/client/Minecraft.font Lnet/minecraft/client/gui/Font
      // 228: aload 20
      // 22a: aload 12
      // 22c: getfield net/minecraft/world/phys/Vec3.x D
      // 22f: d2i
      // 230: aload 12
      // 232: getfield net/minecraft/world/phys/Vec3.y D
      // 235: dload 16
      // 237: dadd
      // 238: d2i
      // 239: bipush 4
      // 23a: iadd
      // 23b: iload 18
      // 23d: invokevirtual net/minecraft/client/gui/GuiGraphics.drawCenteredString (Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V
      // 240: aload 1
      // 241: invokevirtual net/minecraft/client/gui/GuiGraphics.disableScissor ()V
      // 244: goto 250
      // 247: astore 19
      // 249: aload 1
      // 24a: invokevirtual net/minecraft/client/gui/GuiGraphics.disableScissor ()V
      // 24d: aload 19
      // 24f: athrow
      // 250: aload 7
      // 252: invokevirtual com/atsuishio/superbwarfare/client/aircraft/AircraftHelmetSightClient$Cue.getWithin ()Z
      // 255: ifeq 26e
      // 258: new com/atsuishio/superbwarfare/client/aircraft/AircraftSeekerHud$Search
      // 25b: dup
      // 25c: aload 12
      // 25e: getfield net/minecraft/world/phys/Vec3.x D
      // 261: aload 12
      // 263: getfield net/minecraft/world/phys/Vec3.y D
      // 266: dload 16
      // 268: invokespecial com/atsuishio/superbwarfare/client/aircraft/AircraftSeekerHud$Search.<init> (DDD)V
      // 26b: goto 26f
      // 26e: aconst_null
      // 26f: areturn
   }

   public fun reset() {
      latest = null
      latestAge = 1073741823
      lastSent = null
      reporting = null
      ticksSinceSend = 1073741823
   }

   public data class Cue(vehicle: VehicleEntity, view: Vec3, local: Vec3, offDegrees: Double, limit: Double) {
      public final val vehicle: VehicleEntity
      public final val view: Vec3
      public final val local: Vec3
      public final val offDegrees: Double
      public final val limit: Double

      public final val within: Boolean
         public final get() {
            return this.offDegrees <= this.limit
         }


      init {
         this.vehicle = vehicle
         this.view = view
         this.local = local
         this.offDegrees = offDegrees
         this.limit = limit
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): Vec3 {
         return this.view
      }

      public operator fun component3(): Vec3 {
         return this.local
      }

      public operator fun component4(): Double {
         return this.offDegrees
      }

      public operator fun component5(): Double {
         return this.limit
      }

      public fun copy(
         vehicle: VehicleEntity = this.vehicle,
         view: Vec3 = this.view,
         local: Vec3 = this.local,
         offDegrees: Double = this.offDegrees,
         limit: Double = this.limit
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftHelmetSightClient.Cue {
         return AircraftHelmetSightClient.Cue(vehicle, view, local, offDegrees, limit)
      }

      public override fun toString(): String {
         return "Cue(vehicle=${this.vehicle}, view=${this.view}, local=${this.local}, offDegrees=${this.offDegrees}, limit=${this.limit})"
      }

      public override fun hashCode(): Int {
         return (((this.vehicle.hashCode() * 31 + this.view.hashCode()) * 31 + this.local.hashCode()) * 31 + java.lang.Double.hashCode(this.offDegrees)) * 31
            + java.lang.Double.hashCode(this.limit)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftHelmetSightClient.Cue) {
            return false
         } else {
            val var2: AircraftHelmetSightClient.Cue = other as AircraftHelmetSightClient.Cue
            if (!(this.vehicle == (other as AircraftHelmetSightClient.Cue).vehicle)) {
               return false
            } else if (!(this.view == var2.view)) {
               return false
            } else if (!(this.local == var2.local)) {
               return false
            } else if (java.lang.Double.compare(this.offDegrees, var2.offDegrees) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.limit, var2.limit) == 0
            }
         }
      }
   }
}
