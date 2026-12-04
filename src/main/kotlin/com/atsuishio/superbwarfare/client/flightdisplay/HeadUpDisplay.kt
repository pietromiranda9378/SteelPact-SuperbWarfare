package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView
import com.atsuishio.superbwarfare.client.flightdisplay.CockpitHudPainter.TargetCue
import com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Alerts
import com.atsuishio.superbwarfare.client.flightdisplay.HudPainter.Frame
import com.atsuishio.superbwarfare.client.flightdisplay.HudRasterPolicy.Plan
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.HeadUpDisplayResource
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexSorting
import java.util.LinkedHashSet
import java.util.Locale
import java.util.NoSuchElementException
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.phys.Vec3
import org.apache.logging.log4j.Logger
import org.joml.Matrix4f
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import org.lwjgl.opengl.GL11

public object HeadUpDisplay {
   private final val LOGGER: Logger = Mod.LOGGER
   private final val LIVE_TEXTURE: ResourceLocation = Mod.Companion.loc("dynamic/head_up_display_live")
   private const val GRID: Int = 8
   private const val LIFT: Float = 0.0015F
   private const val MAX_STILLS: Int = 16
   private final var liveRaster: Plan?
   private final var liveCrop: FloatArray?
   private final var measuredLookRight: Double
   private final var measuredLookUp: Double
   private const val MAX_EYE_SHIFT: Double = 0.6
   private const val REFIT_DISTANCE: Double = 0.005
   private const val DEFAULT_RGB: Int = 5046122
   private const val SIGHT_RGB: Int = 16751164
   private const val GUNSIGHT_STROKE_WEIGHT: Float = 1.5F
   private final val combiners: IdentityFitCache<HeadUpDisplayResource, com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner> =
      IdentityFitCache(HeadUpDisplay::combiners$lambda$0)

   private final val stills: HudStillSlots<HeadUpDisplayResource, Pair<RenderTarget, ResourceLocation>> =
      HudStillSlots(16, HeadUpDisplay::stills$lambda$1, (Function1<Pair<? extends RenderTarget, ? extends ResourceLocation>, Unit>(INSTANCE) {
         {
            super(1, receiver, HeadUpDisplay::class.java, "disposeTarget", "disposeTarget(Lkotlin/Pair;)V", 0)
         }

         public final void invoke(Pair<? extends RenderTarget, ? extends ResourceLocation> p0) {
            HeadUpDisplay.access$disposeTarget(this.receiver as HeadUpDisplay, p0)
         }
      }) as Function1)

   private final val stillRequested: LinkedHashSet<HeadUpDisplayResource> = LinkedHashSet()
   private final var live: RenderTarget?
   private final var liveFor: HeadUpDisplayResource?
   private final var livePaintedCombiner: com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner?
   private final var liveVehicleId: Int = -1
   private final var failed: Boolean
   private final var logged: Boolean
   private final var liveFit: com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner?
   private final var liveFitFor: HeadUpDisplayResource?
   private final val liveFitEye: Vector3d = Vector3d()
   private final val measuredEye: Vector3d = Vector3d(java.lang.Double.NaN, java.lang.Double.NaN, java.lang.Double.NaN)
   private final var measuredFor: Int = -1

   private fun disposeTarget(entry: Pair<RenderTarget, ResourceLocation>) {
      label15: {
         RenderSystem.assertOnRenderThread()

         try {
            Minecraft.getInstance().textureManager.release(entry.getSecond() as ResourceLocation)
         } catch (var3: java.lang.Throwable) {
            (entry.getFirst() as RenderTarget).destroyBuffers()
         }

         (entry.getFirst() as RenderTarget).destroyBuffers()
      }
   }

   internal fun resetResources() {
      RenderSystem.assertOnRenderThread()
      stillRequested.clear()
      combiners.clear()
      stills.clear()
      if (live != null) {
         INSTANCE.disposeTarget(TuplesKt.to(live, LIVE_TEXTURE))
      }

      live = null
      liveRaster = null
      liveCrop = null
      liveFor = null
      livePaintedCombiner = null
      liveFitFor = null
      liveFit = null
      liveVehicleId = -1
      measuredFor = -1
      measuredEye.set(java.lang.Double.NaN, java.lang.Double.NaN, java.lang.Double.NaN)
      failed = false
   }

   private fun resources(vehicle: VehicleEntity): List<HeadUpDisplayResource> {
      val var10000: DefaultVehicleResource = VehicleResource.getDefault(vehicle)
      return HudSeats.of(var10000)
   }

   private fun combiner(r: HeadUpDisplayResource): com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner? {
      return combiners.get(r)
   }

   private fun liveCombiner(vehicle: VehicleEntity, r: HeadUpDisplayResource): com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner? {
      val mc: Minecraft = Minecraft.getInstance()
      val var10000: Vector3d = this.vec(r.eye)
      if (var10000 == null) {
         return this.combiner(r)
      } else {
         var eye: Vector3d = var10000
         if (mc.options.getCameraType().isFirstPerson()
            && measuredFor == vehicle.getId()
            && measuredEye.isFinite()
            && measuredEye.distance(var10000 as Vector3dc) < 0.6) {
            eye = Vector3d(measuredEye as Vector3dc)
         }

         if (eye === var10000) {
            return this.combiner(r)
         } else {
            if (liveFitFor != r || liveFit == null || liveFitEye.distance(eye as Vector3dc) > 0.005) {
               val var6: HeadUpDisplay.Combiner = this.fit(r, eye)
               if (var6 == null) {
                  return this.combiner(r)
               }

               liveFit = var6
               if (liveFitFor != r) {
                  LOGGER.info("Head-up display eye refit: camera {} blocks off the design eye", eye.distance(var10000 as Vector3dc))
               }

               liveFitFor = r
               liveFitEye.set(eye as Vector3dc)
            }

            return liveFit
         }
      }
   }

   public fun renderTick(partialTick: Float) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.failed Z
      // 003: ifeq 007
      // 006: return
      // 007: nop
      // 008: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stills Lcom/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots
      // 00b: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots.beginFrame ()V
      // 00e: nop
      // 00f: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stillRequested Ljava/util/LinkedHashSet
      // 012: checkcast java/lang/Iterable
      // 015: invokestatic kotlin/collections/CollectionsKt.toList (Ljava/lang/Iterable;)Ljava/util/List
      // 018: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 01d: astore 2
      // 01e: aload 2
      // 01f: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 024: ifeq 044
      // 027: aload 2
      // 028: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 02d: checkcast com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource
      // 030: astore 3
      // 031: aload 0
      // 032: aload 3
      // 033: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.combiner (Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource;)Lcom/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner
      // 036: ifnull 01e
      // 039: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stills Lcom/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots
      // 03c: aload 3
      // 03d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots.prepare (Ljava/lang/Object;)Ljava/lang/Object
      // 040: pop
      // 041: goto 01e
      // 044: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stills Lcom/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots
      // 047: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots.endPreparation ()V
      // 04a: goto 056
      // 04d: astore 2
      // 04e: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stills Lcom/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots
      // 051: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudStillSlots.endPreparation ()V
      // 054: aload 2
      // 055: athrow
      // 056: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.stillRequested Ljava/util/LinkedHashSet
      // 059: invokevirtual java/util/LinkedHashSet.clear ()V
      // 05c: invokestatic com/atsuishio/superbwarfare/config/client/BvpSettingsConfig.hudStatic ()Z
      // 05f: ifeq 067
      // 062: bipush -1
      // 063: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 066: return
      // 067: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 06a: getfield net/minecraft/client/Minecraft.player Lnet/minecraft/client/player/LocalPlayer
      // 06d: dup
      // 06e: ifnull 077
      // 071: invokevirtual net/minecraft/client/player/LocalPlayer.getVehicle ()Lnet/minecraft/world/entity/Entity
      // 074: goto 079
      // 077: pop
      // 078: aconst_null
      // 079: astore 4
      // 07b: aload 4
      // 07d: instanceof com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity
      // 080: ifeq 08b
      // 083: aload 4
      // 085: checkcast com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity
      // 088: goto 08c
      // 08b: aconst_null
      // 08c: dup
      // 08d: ifnonnull 09f
      // 090: pop
      // 091: aload 0
      // 092: checkcast com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay
      // 095: astore 5
      // 097: bipush 0
      // 098: istore 6
      // 09a: bipush -1
      // 09b: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 09e: return
      // 09f: astore 2
      // 0a0: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState.Companion Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState$Companion
      // 0a3: aload 2
      // 0a4: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState$Companion.crewSeat (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;)I
      // 0a7: istore 3
      // 0a8: iload 3
      // 0a9: aload 0
      // 0aa: aload 2
      // 0ab: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.resources (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;)Ljava/util/List
      // 0ae: invokestatic com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.liveFor (ILjava/util/List;)Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource
      // 0b1: dup
      // 0b2: ifnonnull 0c4
      // 0b5: pop
      // 0b6: aload 0
      // 0b7: checkcast com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay
      // 0ba: astore 7
      // 0bc: bipush 0
      // 0bd: istore 8
      // 0bf: bipush -1
      // 0c0: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 0c3: return
      // 0c4: astore 4
      // 0c6: aload 2
      // 0c7: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.isWreck ()Z
      // 0ca: ifeq 0d2
      // 0cd: bipush -1
      // 0ce: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 0d1: return
      // 0d2: aload 0
      // 0d3: aload 2
      // 0d4: aload 4
      // 0d6: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveCombiner (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource;)Lcom/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner
      // 0d9: dup
      // 0da: ifnonnull 0ec
      // 0dd: pop
      // 0de: aload 0
      // 0df: checkcast com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay
      // 0e2: astore 8
      // 0e4: bipush 0
      // 0e5: istore 9
      // 0e7: bipush -1
      // 0e8: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 0eb: return
      // 0ec: astore 5
      // 0ee: getstatic com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState.Companion Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState$Companion
      // 0f1: aload 2
      // 0f2: fload 1
      // 0f3: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState$Companion.sample (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;F)Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState
      // 0f6: dup
      // 0f7: ifnonnull 0fc
      // 0fa: pop
      // 0fb: return
      // 0fc: astore 6
      // 0fe: aload 2
      // 0ff: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getIncomingMissileWarning ()I
      // 102: istore 7
      // 104: new com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Alerts
      // 107: dup
      // 108: aload 2
      // 109: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getAircraftThreatLevel ()I
      // 10c: ifle 113
      // 10f: bipush 1
      // 110: goto 114
      // 113: bipush 0
      // 114: iload 7
      // 116: bipush 1
      // 117: iand
      // 118: ifeq 11f
      // 11b: bipush 1
      // 11c: goto 120
      // 11f: bipush 0
      // 120: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Alerts.<init> (ZZ)V
      // 123: astore 8
      // 125: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 128: astore 9
      // 12a: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy
      // 12d: aload 9
      // 12f: invokevirtual net/minecraft/client/Minecraft.getWindow ()Lcom/mojang/blaze3d/platform/Window
      // 132: invokevirtual com/mojang/blaze3d/platform/Window.getHeight ()I
      // 135: getstatic com/atsuishio/superbwarfare/event/ClientEventHandler.fov D
      // 138: aload 9
      // 13a: getfield net/minecraft/client/Minecraft.options Lnet/minecraft/client/Options
      // 13d: invokevirtual net/minecraft/client/Options.fov ()Lnet/minecraft/client/OptionInstance
      // 140: invokevirtual net/minecraft/client/OptionInstance.get ()Ljava/lang/Object
      // 143: checkcast java/lang/Number
      // 146: invokevirtual java/lang/Number.intValue ()I
      // 149: i2d
      // 14a: aload 5
      // 14c: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 14f: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getPxPerDeg ()F
      // 152: invokestatic com/mojang/blaze3d/systems/RenderSystem.maxSupportedTextureSize ()I
      // 155: aload 9
      // 157: invokevirtual net/minecraft/client/Minecraft.getWindow ()Lcom/mojang/blaze3d/platform/Window
      // 15a: invokevirtual com/mojang/blaze3d/platform/Window.getWidth ()I
      // 15d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy.plan (IDDFII)Lcom/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan
      // 160: astore 10
      // 162: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 165: ifnull 18f
      // 168: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 16b: dup
      // 16c: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 16f: getfield com/mojang/blaze3d/pipeline/RenderTarget.width I
      // 172: aload 10
      // 174: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan.getTargetSize ()I
      // 177: if_icmpge 18f
      // 17a: aload 0
      // 17b: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 17e: dup
      // 17f: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 182: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.LIVE_TEXTURE Lnet/minecraft/resources/ResourceLocation
      // 185: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair
      // 188: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.disposeTarget (Lkotlin/Pair;)V
      // 18b: aconst_null
      // 18c: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 18f: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 192: dup
      // 193: ifnonnull 1b7
      // 196: pop
      // 197: aload 0
      // 198: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.LIVE_TEXTURE Lnet/minecraft/resources/ResourceLocation
      // 19b: aload 10
      // 19d: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan.getTargetSize ()I
      // 1a0: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.createPixels (Lnet/minecraft/resources/ResourceLocation;I)Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 1a3: astore 13
      // 1a5: aload 13
      // 1a7: astore 14
      // 1a9: bipush 0
      // 1aa: istore 15
      // 1ac: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay
      // 1af: pop
      // 1b0: aload 14
      // 1b2: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.live Lcom/mojang/blaze3d/pipeline/RenderTarget
      // 1b5: aload 13
      // 1b7: astore 11
      // 1b9: aload 10
      // 1bb: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveRaster Lcom/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan
      // 1be: aload 10
      // 1c0: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan.getLogicalSpan ()F
      // 1c3: fstore 12
      // 1c5: aload 5
      // 1c7: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 1ca: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getBoreX ()F
      // 1cd: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.measuredFor I
      // 1d0: aload 2
      // 1d1: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getId ()I
      // 1d4: if_icmpne 1dd
      // 1d7: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.measuredLookRight D
      // 1da: goto 1de
      // 1dd: dconst_0
      // 1de: d2f
      // 1df: aload 5
      // 1e1: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 1e4: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getPxPerDeg ()F
      // 1e7: fmul
      // 1e8: fadd
      // 1e9: fstore 13
      // 1eb: aload 5
      // 1ed: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 1f0: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getBoreY ()F
      // 1f3: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.measuredFor I
      // 1f6: aload 2
      // 1f7: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getId ()I
      // 1fa: if_icmpne 203
      // 1fd: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.measuredLookUp D
      // 200: goto 204
      // 203: dconst_0
      // 204: d2f
      // 205: aload 5
      // 207: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 20a: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getPxPerDeg ()F
      // 20d: fmul
      // 20e: fsub
      // 20f: fstore 14
      // 211: bipush 3
      // 212: newarray 6
      // 214: astore 16
      // 216: aload 16
      // 218: bipush 0
      // 219: fload 12
      // 21b: ldc_w 512.0
      // 21e: fcmpg
      // 21f: ifge 22d
      // 222: fload 13
      // 224: fload 12
      // 226: bipush 2
      // 227: i2f
      // 228: fdiv
      // 229: fsub
      // 22a: goto 22e
      // 22d: fconst_0
      // 22e: fastore
      // 22f: aload 16
      // 231: bipush 1
      // 232: fload 12
      // 234: ldc_w 512.0
      // 237: fcmpg
      // 238: ifge 246
      // 23b: fload 14
      // 23d: fload 12
      // 23f: bipush 2
      // 240: i2f
      // 241: fdiv
      // 242: fsub
      // 243: goto 247
      // 246: fconst_0
      // 247: fastore
      // 248: aload 16
      // 24a: bipush 2
      // 24b: fload 12
      // 24d: fastore
      // 24e: aload 16
      // 250: astore 15
      // 252: aload 15
      // 254: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveCrop [F
      // 257: aload 0
      // 258: aload 11
      // 25a: aload 6
      // 25c: aload 5
      // 25e: aload 8
      // 260: aload 10
      // 262: aload 15
      // 264: aload 0
      // 265: aload 2
      // 266: fload 1
      // 267: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.sampleTargetCue (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;F)Lcom/atsuishio/superbwarfare/client/flightdisplay/CockpitHudPainter$TargetCue
      // 26a: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.paint (Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/atsuishio/superbwarfare/client/flightdisplay/FlightDisplayState;Lcom/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner;Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Alerts;Lcom/atsuishio/superbwarfare/client/flightdisplay/HudRasterPolicy$Plan;[FLcom/atsuishio/superbwarfare/client/flightdisplay/CockpitHudPainter$TargetCue;)V
      // 26d: aload 5
      // 26f: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.livePaintedCombiner Lcom/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner
      // 272: aload 4
      // 274: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveFor Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource
      // 277: aload 2
      // 278: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getId ()I
      // 27b: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.liveVehicleId I
      // 27e: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.logged Z
      // 281: ifne 2bb
      // 284: bipush 1
      // 285: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.logged Z
      // 288: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.LOGGER Lorg/apache/logging/log4j/Logger
      // 28b: ldc_w "Head-up display active for {}: {} deg/texel field"
      // 28e: aload 2
      // 28f: invokestatic com/atsuishio/superbwarfare/resource/vehicle/VehicleResource.getDefault (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;)Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource
      // 292: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource.getId ()Ljava/lang/String
      // 295: fconst_1
      // 296: aload 5
      // 298: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay$Combiner.getFrame ()Lcom/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame
      // 29b: invokevirtual com/atsuishio/superbwarfare/client/flightdisplay/HudPainter$Frame.getPxPerDeg ()F
      // 29e: fdiv
      // 29f: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2a2: invokeinterface org/apache/logging/log4j/Logger.info (Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V 4
      // 2a7: goto 2bb
      // 2aa: astore 2
      // 2ab: bipush 1
      // 2ac: putstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.failed Z
      // 2af: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HeadUpDisplay.LOGGER Lorg/apache/logging/log4j/Logger
      // 2b2: ldc_w "Head-up display failed; disabled for this session"
      // 2b5: aload 2
      // 2b6: invokeinterface org/apache/logging/log4j/Logger.error (Ljava/lang/String;Ljava/lang/Throwable;)V 3
      // 2bb: return
   }

   public fun render(vehicle: VehicleEntity, poseStack: PoseStack, buffers: MultiBufferSource) {
      if (!failed) {
         for (DefaultVehicleResource.HeadUpDisplayResource r : this.resources(vehicle)) {
            this.render(vehicle, r, poseStack, buffers)
         }
      }
   }

   private fun render(vehicle: VehicleEntity, r: HeadUpDisplayResource, poseStack: PoseStack, buffers: MultiBufferSource) {
      val mc: Minecraft = Minecraft.getInstance()
      val lean: Boolean = BvpSettingsConfig.hudStatic()
      if (!lean && (if (mc.player != null) mc.player.getVehicle() else null) === vehicle && FlightDisplayState.Companion.crewSeat(vehicle) == r.seat) {
         var var10001: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val isLive: Vec3 = vehicle.worldToVehicleLocal(var10001, mc.getFrameTime())
         measuredEye.set(isLive.x, isLive.y, isLive.z)
         measuredFor = vehicle.getId()
         val c: Vector3f = mc.gameRenderer.getMainCamera().getLookVector()
         var10001 = mc.gameRenderer.getMainCamera().getPosition().add(c.x.toDouble(), c.y.toDouble(), c.z.toDouble())
         val texture: Vec3 = vehicle.worldToVehicleLocal(var10001, mc.getFrameTime())
         val matrix: Double = texture.x - isLive.x
         val halo: Double = texture.y - isLive.y
         val var14: Double = texture.z - isLive.z
         measuredLookRight = Math.toDegrees(Math.atan2(-matrix, texture.z - isLive.z))
         measuredLookUp = Math.toDegrees(Math.atan2(halo, Math.sqrt(matrix * matrix + var14 * var14)))
      }

      val var19: Boolean = liveVehicleId == vehicle.getId() && liveFor === r && (if (mc.player != null) mc.player.getVehicle() else null) === vehicle
      var var10000: HeadUpDisplay.Combiner = if (var19) livePaintedCombiner else null
      if ((if (var19) livePaintedCombiner else null) == null) {
         var10000 = this.combiner(r)
         if (var10000 == null) {
            return
         }
      }

      label88: {
         val var20: HeadUpDisplay.Combiner = var10000
         val var28: ResourceLocation
         if (var19) {
            var28 = LIVE_TEXTURE
         } else {
            val var29: Pair = stills.lease(r)
            if (var29 == null) {
               break label88
            }

            var28 = var29.getSecond() as ResourceLocation
            if (var28 == null) {
               break label88
            }
         }

         val var22: Matrix4f = poseStack.last().pose()
         val glow: VertexConsumer = buffers.getBuffer(RenderType.eyes(var28))
         val var23: Float = if (var19) (if (liveRaster != null) liveRaster.getHaloUv() else 0.0035F) else 0.0035F
         if (!lean) {
            val var25: Array<Pair>
            for (Pair var16 : var25) {
               val dx: Float = (var16.component1() as java.lang.Number).floatValue()
               val dy: Float = (var16.component2() as java.lang.Number).floatValue()
               this.emit(glow, var22, var20, 40, dx, dy, if (var19) liveCrop else null)
            }
         }

         this.emit(glow, var22, var20, 255, 0.0F, 0.0F, if (var19) liveCrop else null)
         return
      }

      val var24: HeadUpDisplay = this
      stillRequested.add(r)
   }

   private fun emit(
      consumer: VertexConsumer,
      matrix: Matrix4f,
      c: com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner,
      level: Int,
      du: Float,
      dv: Float,
      crop: FloatArray? = null
   ) {
      for (int i = 0; i < 8; i++) {
         for (int j = 0; j < 8; j++) {
            val corners: Array<IntArray> = new int[][]{{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}}
            val var29: Array<IntArray> = new int[][]{{0, 1, 2, 3}, {3, 2, 1, 0}}
            val var25: Array<IntArray> = var29
            var var30: Int = 0

            for (int var32 = ((Object[])var29).length; var30 < var32; var30++) {
               for (int k : var25[var30]) {
                  val var18: Pair = TuplesKt.to(corners[k][0], corners[k][1])
                  val a: Int = (var18.component1() as java.lang.Number).intValue()
                  val var33: Int = (var18.component2() as java.lang.Number).intValue()
                  val var34: Vector3f = c.getPoints()[a][var33]
                  val uv: FloatArray = c.getUvs()[a][var33]
                  consumer.vertex(matrix, var34.x, var34.y, var34.z)
                     .color(level, level, level, 255)
                     .uv(
                        (if (crop == null) uv[0] else (uv[0] * 512.toFloat() - crop[0]) / crop[2]) + du,
                        (if (crop == null) uv[1] else 1.0F - ((1.0F - uv[1]) * 512.toFloat() - crop[1]) / crop[2]) + dv
                     )
                     .overlayCoords(OverlayTexture.NO_OVERLAY)
                     .uv2(15728880)
                     .normal(0.0F, 1.0F, 0.0F)
                     .endVertex()
               }
            }
         }
      }
   }

   private fun fit(r: HeadUpDisplayResource, eyeAt: Vector3d? = null): com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner? {
      var var10000: Vector3d = this.vec(r.center)
      if (var10000 == null) {
         return null
      } else {
         val centre: Vector3d = var10000
         var10000 = eyeAt
         if (eyeAt == null) {
            var10000 = this.vec(r.eye)
            if (var10000 == null) {
               return null
            }
         }

         val eye: Vector3d = var10000
         var10000 = this.vec(r.normal)
         if (var10000 != null) {
            var10000 = if (var10000.lengthSquared() > 1.0E-9) var10000 else null
            if (var10000 != null) {
               var10000 = var10000.normalize()
               if (var10000 != null) {
                  val n: Vector3d = var10000
                  var10000 = this.vec(r.up)
                  if (var10000 == null) {
                     return null
                  }

                  val local: Vector3d = Vector3d(var10000 as Vector3dc)
                     .sub(Vector3d(var10000 as Vector3dc).mul(var10000.dot(var10000 as Vector3dc)) as Vector3dc)
                  var10000 = if (local.lengthSquared() > 1.0E-9) local else null
                  if (var10000 != null) {
                     var10000 = var10000.normalize()
                     if (var10000 != null) {
                        val up: Vector3d = var10000
                        if (r.width > 0.01 && r.width < 1.0 && r.height > 0.01 && r.height < 1.0) {
                           val var40: Vector3d = Vector3d(var10000 as Vector3dc).cross(var10000 as Vector3dc).normalize()
                           var var42: Int = 0

                           val var44: Array<Array<Vector3d>>
                           for (var44 = new Vector3d[9][]; var42 < 9; var42++) {
                              val azMin: Int = var42
                              var var13: Int = 0

                              val azMax: Array<Vector3d>
                              for (azMax = new Vector3d[9]; var13 < 9; var13++) {
                                 azMax[var13] = Vector3d(centre as Vector3dc)
                                    .add(Vector3d(var40 as Vector3dc).mul((azMin.toDouble() / 8.toDouble() - 0.5) * r.width) as Vector3dc)
                                    .add(Vector3d(up as Vector3dc).mul((var13.toDouble() / 8.toDouble() - 0.5) * r.height) as Vector3dc)
                              }

                              var44[var42] = azMax
                           }

                           val var41: Array<Array<Vector3d>> = var44
                           var var45: Int = 0

                           val var47: Array<Array<DoubleArray>>
                           for (var47 = new double[9][][]; var45 < 9; var45++) {
                              val var49: Int = var45
                              var var50: Int = 0

                              val var15: Array<DoubleArray>
                              for (var15 = new double[9][]; var50 < 9; var50++) {
                                 val var17: Vector3d = Vector3d(var41[var49][var50] as Vector3dc).sub(eye as Vector3dc)
                                 if (var17.z <= 0.001) {
                                    return null
                                 }

                                 var15[var50] = new double[]{
                                    Math.toDegrees(Math.atan2(-var17.x, var17.z)),
                                    Math.toDegrees(Math.atan2(var17.y, Math.sqrt(var17.x * var17.x + var17.z * var17.z)))
                                 }
                              }

                              var47[var45] = var15
                           }

                           val var43: Array<Array<DoubleArray>> = var47
                           val var46: java.util.List = ArraysKt.flatten(var47 as Array<Array<Any>>)
                           val var52: java.util.Iterator = var46.iterator()
                           if (!var52.hasNext()) {
                              throw NoSuchElementException()
                           }

                           var var56: Double = (var52.next() as DoubleArray)[0]

                           while (var52.hasNext()) {
                              var56 = Math.min(var56, (var52.next() as DoubleArray)[0])
                           }

                           val var55: java.util.Iterator = var46.iterator()
                           if (!var55.hasNext()) {
                              throw NoSuchElementException()
                           }

                           var var60: Double = (var55.next() as DoubleArray)[0]

                           while (var55.hasNext()) {
                              var60 = Math.max(var60, (var55.next() as DoubleArray)[0])
                           }

                           val var59: java.util.Iterator = var46.iterator()
                           if (!var59.hasNext()) {
                              throw NoSuchElementException()
                           }

                           var var66: Double = (var59.next() as DoubleArray)[1]

                           while (var59.hasNext()) {
                              var66 = Math.min(var66, (var59.next() as DoubleArray)[1])
                           }

                           val var64: java.util.Iterator = var46.iterator()
                           if (!var64.hasNext()) {
                              throw NoSuchElementException()
                           }

                           var var71: Double = (var64.next() as DoubleArray)[1]

                           while (var64.hasNext()) {
                              var71 = Math.max(var71, (var64.next() as DoubleArray)[1])
                           }

                           var60 = Math.max(var60 - var56, var71 - var66) * 1.02
                           if (var60 > 0.5 && var60 < 120.0) {
                              val var68: Double = (var56 + var60) / 2
                              var71 = (var66 + var71) / 2
                              var var76: Int = 0

                              val frame: Array<Array<FloatArray>>
                              for (frame = new float[9][][]; var76 < 9; var76++) {
                                 val points: Int = var76
                                 var style: Int = 0

                                 val var32: Array<FloatArray>
                                 for (var32 = new float[9][]; style < 9; style++) {
                                    var32[style] = new float[]{
                                       (float)(0.5 + (var43[points][style][0] - var68) / var60), (float)(0.5 + (var43[points][style][1] - var71) / var60)
                                    }
                                 }

                                 frame[var76] = var32
                              }

                              val var78: HudPainter.Frame = HudPainter.Frame(
                                 512.0F / var60.toFloat(),
                                 (float)(512.0F * (0.5 - var68 / var60)),
                                 (float)(512.0F * (0.5 + var71 / var60)),
                                 (float)(512.0F * (0.5 + (var56 - var68) / var60)),
                                 (float)(512.0F * (0.5 - (var71 - var71) / var60)),
                                 (float)(512.0F * (0.5 + (var60 - var68) / var60)),
                                 (float)(512.0F * (0.5 - (var66 - var71) / var60)),
                                 null,
                                 null,
                                 384,
                                 null
                              )
                              var var79: Int = 0

                              val var81: Array<Array<Vector3f>>
                              for (var81 = new Vector3f[9][]; var79 < 9; var79++) {
                                 val var33: Int = var79
                                 var var82: Int = 0

                                 val var83: Array<Vector3f>
                                 for (var83 = new Vector3f[9]; var82 < 9; var82++) {
                                    val p: Vector3d = Vector3d(var41[var33][var82] as Vector3dc)
                                       .add(Vector3d(n as Vector3dc).mul(0.0015F) as Vector3dc)
                                    var83[var82] = Vector3f(-(p.x.toFloat()), p.y.toFloat(), -(p.z.toFloat()))
                                 }

                                 var81[var79] = var83
                              }

                              label120: {
                                 if (r.style != null) {
                                    val var91: java.lang.String = StringsKt.trim(r.style).toString()
                                    if (var91 != null) {
                                       var92 = var91.toUpperCase(Locale.ROOT)
                                       if (var92 != null) {
                                          break label120
                                       }
                                    }
                                 }

                                 var92 = "HUD"
                              }

                              if (!HudStyleCatalog.isKnownStyle(var92)) {
                                 throw IllegalArgumentException("Unknown HeadUpDisplay Style '$var92' (valid styles are declared in HudStyleCatalog)")
                              }

                              return HeadUpDisplay.Combiner(var81, frame, var78, if (r.color != null) r.color else HudStyleCatalog.defaultRgb(var92), var92)
                           }

                           return null
                        }

                        return null
                     }
                  }

                  return null
               }
            }
         }

         return null
      }
   }

   private fun sampleTargetCue(vehicle: VehicleEntity, partialTick: Float): TargetCue? {
      val var10000: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(vehicle)
      if (var10000 == null) {
         return null
      } else {
         val var17: AircraftSeekView = var10000.getSeek()
         if (var17 == null) {
            return null
         } else if (var17.getTarget() == null) {
            return null
         } else {
            val var18: Vec3 = var17.getPosition()
            if (var18 == null) {
               return null
            } else {
               val delta: Vec3 = var18.subtract(vehicle.getPosition(partialTick))
               val dist: Double = delta.length()
               if (!java.lang.Double.isInfinite(dist) && !java.lang.Double.isNaN(dist) && !(dist < 2.0)) {
                  val local: Vec3 = vehicle.worldDirectionToVehicleLocal(delta, partialTick)
                  if (local.z <= 0.1) {
                     return null
                  } else {
                     val az: Double = Math.toDegrees(Math.atan2(-local.x, local.z))
                     val el: Double = Math.toDegrees(Math.atan2(local.y, Math.sqrt(local.x * local.x + local.z * local.z)))
                     return if (!java.lang.Double.isInfinite(az)
                           && !java.lang.Double.isNaN(az)
                           && !java.lang.Double.isInfinite(el)
                           && !java.lang.Double.isNaN(el))
                        CockpitHudPainter.TargetCue(az, el, dist)
                        else
                        null
                  }
               } else {
                  return null
               }
            }
         }
      }
   }

   private fun vec(a: DoubleArray?): Vector3d? {
      if (a != null) {
         var var17: Boolean
         label47: {
            if (a.length == 3) {
               val `$this$all$iv`: DoubleArray = a
               var var7: Int = 0
               val var8: Int = a.length

               while (true) {
                  if (var7 >= var8) {
                     var17 = true
                     break
                  }

                  if (java.lang.Double.isInfinite(`$this$all$iv`[var7]) || java.lang.Double.isNaN(`$this$all$iv`[var7])) {
                     var17 = false
                     break
                  }

                  var7++
               }

               if (var17) {
                  var17 = true
                  break label47
               }
            }

            var17 = false
         }

         val var18: DoubleArray = if (var17) a else null
         if ((if (var17) a else null) != null) {
            return Vector3d(var18[0], var18[1], var18[2])
         }
      }

      return null
   }

   private fun create(location: ResourceLocation, scale: Int = 1): RenderTarget {
      return this.createPixels(location, 512 * scale)
   }

   private fun createPixels(location: ResourceLocation, pixels: Int): RenderTarget {
      val target: TextureTarget = TextureTarget(pixels, pixels, false, Minecraft.ON_OSX)
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F)
      target.setFilterMode(9729)
      GlStateManager._bindTexture(target.getColorTextureId())
      GL11.glTexParameteri(3553, 10242, 33069)
      GL11.glTexParameteri(3553, 10243, 33069)
      GL11.glTexParameterfv(3553, 4100, new float[]{0.0F, 0.0F, 0.0F, 0.0F})
      Minecraft.getInstance().textureManager.register(location, HeadUpDisplay.TargetTexture(target as RenderTarget))
      return target as RenderTarget
   }

   private fun paint(
      target: RenderTarget,
      state: FlightDisplayState,
      c: com.atsuishio.superbwarfare.client.flightdisplay.HeadUpDisplay.Combiner,
      alerts: Alerts,
      raster: Plan? = null,
      crop: FloatArray? = null,
      targetCue: TargetCue? = null
   ) {
      label100: {
         val mc: Minecraft = Minecraft.getInstance()
         RenderSystem.assertOnRenderThread()
         val size: Float = 512.0F
         RenderSystem.backupProjectionMatrix()
         val modelView: PoseStack = RenderSystem.getModelViewStack()
         modelView.pushPose()
         val previousScissor: Boolean = GL11.glIsEnabled(3089)

         try {
            var span: Float
            var graphics: GuiGraphics
            var f: HudPainter.Frame
            var var30: Float
            label94: {
               target.clear(Minecraft.ON_OSX)
               target.bindWrite(true)
               val left: Float = if (crop != null) crop[0] else 0.0F
               val top: Float = if (crop != null) crop[1] else 0.0F
               span = if (crop != null) crop[2] else size
               RenderSystem.setProjectionMatrix(
                  Matrix4f()
                     .setOrtho(left, left + (if (crop != null) crop[2] else size), top + (if (crop != null) crop[2] else size), top, 1000.0F, 3000.0F),
                  VertexSorting.ORTHOGRAPHIC_Z
               )
               modelView.setIdentity()
               modelView.translate(0.0F, 0.0F, -2000.0F)
               RenderSystem.applyModelViewMatrix()
               RenderSystem.disableDepthTest()
               RenderSystem.enableBlend()
               RenderSystem.defaultBlendFunc()
               graphics = GuiGraphics(mc, MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()))
               f = c.getFrame()
               if (raster != null) {
                  val gunsight: java.lang.Float = (float)(mc.getWindow().getGuiScale() / raster.getScreenPixelsPerTexel().toDouble())
                  val var28: Float = gunsight.floatValue()
                  val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(var28) && !java.lang.Float.isNaN(var28) && var28 > 0.0F) gunsight else null
                  if (var10000 != null) {
                     var30 = var10000
                     break label94
                  }
               }

               var30 = 0.0F
            }

            val gunsightStyle: HudStyleCatalog.GunsightStyle = HudStyleCatalog.GunsightStyle.Companion.find(c.getStyle())
            val cockpitHudStyle: HudStyleCatalog.CockpitHudStyle = HudStyleCatalog.CockpitHudStyle.Companion.find(c.getStyle())
            val var29: HudPainter.Frame = if (raster == null)
               f
               else
               HudPainter.Frame(
                  f.getPxPerDeg(),
                  f.getBoreX(),
                  f.getBoreY(),
                  f.getLeft(),
                  f.getTop(),
                  f.getRight(),
                  f.getBottom(),
                  HudPainter.StrokeStyle(
                     0.0F, raster.getStrokeTexels() * (if (gunsightStyle != null) 1.5F else 1.0F), target.width / span, var30, 0.0F, 16, null
                  ),
                  null,
                  256,
                  null
               )
            if (gunsightStyle != null) {
               GunsightPainter.INSTANCE
                  .paint(graphics, state, var29, c.getRgb(), gunsightStyle, state != FlightDisplayState.STILL, target.width, span, alerts.getLocked())
            } else if (cockpitHudStyle != null) {
               CockpitHudPainter.INSTANCE.paint(graphics, state, var29, alerts, c.getRgb(), cockpitHudStyle, targetCue)
            } else {
               HudPainter.paint$default(HudPainter.INSTANCE, graphics, state, var29, alerts, c.getRgb(), false, 32, null)
            }

            graphics.flush()
         } catch (var25: java.lang.Throwable) {
            RenderSystem.disableScissor()
            if (previousScissor) {
               GL11.glEnable(3089)
            }

            modelView.popPose()
            RenderSystem.applyModelViewMatrix()
            RenderSystem.restoreProjectionMatrix()
            RenderSystem.enableDepthTest()
            mc.getMainRenderTarget().bindWrite(true)
         }

         RenderSystem.disableScissor()
         if (previousScissor) {
            GL11.glEnable(3089)
         }

         modelView.popPose()
         RenderSystem.applyModelViewMatrix()
         RenderSystem.restoreProjectionMatrix()
         RenderSystem.enableDepthTest()
         mc.getMainRenderTarget().bindWrite(true)
      }
   }

   @JvmStatic
   fun `combiners$lambda$0`(it: DefaultVehicleResource.HeadUpDisplayResource): HeadUpDisplay.Combiner {
      return fit$default(INSTANCE, it, null, 2, null)
   }

   @JvmStatic
   fun `stills$lambda$1`(resource: DefaultVehicleResource.HeadUpDisplayResource, slot: Int): Pair {
      val location: ResourceLocation = Mod.Companion.loc("dynamic/head_up_display_still_$slot")
      val target: RenderTarget = create$default(INSTANCE, location, 0, 2, null)

      try {
         val var10000: HeadUpDisplay = INSTANCE
         val var10002: FlightDisplayState = FlightDisplayState.STILL
         val var10003: HeadUpDisplay.Combiner = INSTANCE.combiner(resource)
         if (var10003 == null) {
            throw IllegalStateException("Required value was null.".toString())
         } else {
            paint$default(var10000, target, var10002, var10003, HudPainter.Alerts(false, false), null, null, null, 112, null)
            return TuplesKt.to(target, location)
         }
      } catch (var6: java.lang.Throwable) {
         INSTANCE.disposeTarget(TuplesKt.to(target, location))
         throw var6
      }
   }

   private class Combiner(vararg points: Any, vararg uvs: Any, frame: Frame, rgb: Int, style: String) {
      public final val points: Array<Array<Vector3f>>
      public final val uvs: Array<Array<FloatArray>>
      public final val frame: Frame
      public final val rgb: Int
      public final val style: String

      init {
         this.points = points
         this.uvs = uvs
         this.frame = frame
         this.rgb = rgb
         this.style = style
      }
   }

   private class TargetTexture(target: RenderTarget) : AbstractTexture {
      private final val target: RenderTarget

      init {
         this.target = target
      }

      public open fun getId(): Int {
         return this.target.getColorTextureId()
      }

      public open fun load(manager: ResourceManager) {
      }

      public open fun releaseId() {
      }

      public open fun setFilter(blur: Boolean, mipmap: Boolean) {
         GlStateManager._bindTexture(this.getId())
         GlStateManager._texParameter(3553, 10241, 9729)
         GlStateManager._texParameter(3553, 10240, 9729)
      }
   }
}
