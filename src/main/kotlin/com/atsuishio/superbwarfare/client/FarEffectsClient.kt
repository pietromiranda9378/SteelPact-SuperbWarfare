package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import java.util.ArrayList
import java.util.Collections
import java.util.HashMap
import java.util.IdentityHashMap
import java.util.UUID
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.Screenshot
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.LightLayer
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.FrustumIntersection
import org.joml.Matrix4f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FarEffectsClient {
   private final val particles: MutableSet<Particle> = Collections.newSetFromMap(IdentityHashMap())
   private final val retainedParticles: MutableSet<Particle> = Collections.newSetFromMap(IdentityHashMap())
   private final val terrainImpacts: MutableSet<Particle> = Collections.newSetFromMap(IdentityHashMap())
   private final var lastDiagnostic: Long = java.lang.Long.MIN_VALUE
   private final var captureSession: UUID?
   private final var projectileCaptures: Int
   private final var particleCaptures: Int
   private final var lastCaptureNanos: Long
   private final var pendingCapture: Pair<Int, Int>?
   private final var frameCounter: Long
   private final var viewFrame: Long = -1L
   private final var viewX: Double
   private final var viewZ: Double
   private final var viewDistance: Int = 2
   private final var viewEnabled: Boolean
   private final val buckets: HashMap<ParticleRenderType, ArrayList<Particle>> = HashMap()
   private final val order: ArrayList<ParticleRenderType> = ArrayList()

   public final var cullParticles: Boolean = true
      private set

   public final var drawnParticles: Long
      private set

   public final var culledParticles: Long
      private set

   @JvmOverloads
   public fun retainParticle(particle: Particle, terrainImpact: Boolean = false) {
      if (particles.size() < 2048 && retainedParticles.size() < 2048) {
         retainedParticles.add(particle)
         if (terrainImpact) {
            terrainImpacts.add(particle)
         }

         val box: AABB = particle.getBoundingBox()
         if (outsideNative$default(this, this.centerX(box), this.centerZ(box), 0.0, terrainImpact, 4, null)) {
            particles.add(particle)
         }
      }
   }

   @SubscribeEvent
   public fun capture(event: RenderTickEvent) {
      if (event.phase === Phase.END) {
         if (pendingCapture != null) {
            val counts: Pair = pendingCapture
            pendingCapture = null
            val mc: Minecraft = Minecraft.getInstance()
            val var10000: UUID = EliteDiagnostics.clientSessionId()
            if (var10000 != null) {
               if (var10000 == captureSession
                  && EliteDiagnostics.isClientEnabled()
                  && mc.screen == null
                  && java.lang.Boolean.getBoolean("bvp.diagnostics.scenarios")) {
                  val kind: java.lang.String = if ((counts.getSecond() as java.lang.Number).toInt() > 0) "particles" else "projectile"
                  if (kind == "particles") {
                     val filename: Int = particleCaptures++
                  } else {
                     val var7: Int = projectileCaptures++
                  }

                  val var8: java.lang.String = "far-fx-$var10000-$kind-${projectileCaptures + particleCaptures}.png"
                  lastCaptureNanos = System.nanoTime()
                  Screenshot.grab(mc.gameDirectory, var8, mc.getMainRenderTarget(), FarEffectsClient::capture$lambda$0)
               }
            }
         }
      }
   }

   private fun centerX(box: AABB): Double {
      return (box.minX + box.maxX) * 0.5
   }

   private fun centerZ(box: AABB): Double {
      return (box.minZ + box.maxZ) * 0.5
   }

   @JvmStatic
   public fun clear() {
      particles.clear()
      retainedParticles.clear()
      terrainImpacts.clear()
      lastDiagnostic = java.lang.Long.MIN_VALUE
   }

   @JvmStatic
   public fun renderRadius(): Int {
      return Math.max(FarTerrainClient.renderRadius(), ClientProjectileTerrainImpacts.projectionRadius())
   }

   private fun outsideNative(x: Double, z: Double, halfWidth: Double = 0.0, terrainImpact: Boolean = false): Boolean {
      if (viewFrame != frameCounter) {
         this.refreshView()
      }

      return FarTerrainPolicy.INSTANCE
         .deferNative((x - viewX) * (x - viewX) + (z - viewZ) * (z - viewZ), viewDistance, halfWidth, viewEnabled || terrainImpact, false)
   }

   private fun refreshView() {
      val mc: Minecraft = Minecraft.getInstance()
      val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
      viewX = camera.x
      viewZ = camera.z
      viewDistance = mc.options.getEffectiveRenderDistance()
      viewEnabled = FarVehicleRenderConfig.ENABLED.get() as java.lang.Boolean
      viewFrame = frameCounter
   }

   @SubscribeEvent
   public fun view(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_SKY) {
         val var2: Int = frameCounter++
      }
   }

   @SubscribeEvent
   public fun tickView(event: ClientTickEvent) {
      if (event.phase === Phase.START) {
         val var2: Int = frameCounter++
      }
   }

   @JvmStatic
   public fun deferProjectile(entity: Entity): Boolean {
      return entity is FarProjectileAccess
         && INSTANCE.outsideNative(
            entity.getX(),
            entity.getZ(),
            Math.max(entity.getBbWidth().toDouble(), entity.getDeltaMovement().length()),
            ClientProjectileTerrainImpacts.projectionRadius() > 0
         )
   }

   @JvmStatic
   public fun deferParticle(particle: Particle): Boolean {
      val box: AABB = particle.getBoundingBox()
      val var10000: FarEffectsClient = INSTANCE
      val x: Double = var10000.centerX(box)
      val z: Double = INSTANCE.centerZ(box)
      if (!outsideNative$default(INSTANCE, x, z, 0.0, terrainImpacts.contains(particle), 4, null)) {
         return false
      } else {
         if (particles.size() < 2048) {
            val origin: Vec3 = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
            if (FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, x, z, FarTerrainClient.renderRadius()) || retainedParticles.contains(particle)) {
               particles.add(particle)
            }
         }

         return true
      }
   }

   @JvmStatic
   public fun light(particle: Particle): Int? {
      if (terrainImpacts.contains(particle)) {
         return 15728880
      } else if (!particles.contains(particle)) {
         return null
      } else {
         val pos: BlockPos = BlockPos.containing(particle.getBoundingBox().getCenter() as Position)
         val var10000: LightLayer = LightLayer.SKY
         return if (FarTerrainClient.lightOverride(var10000, pos) != null) LevelRenderer.getLightColor(FarTerrainClient.INSTANCE, pos) else null
      }
   }

   @SubscribeEvent
   public fun pruneRetained(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val var10000: java.util.Set = retainedParticles
         if (!var10000.isEmpty()) {
            retainedParticles.removeIf(FarEffectsClient::pruneRetained$lambda$2)
            terrainImpacts.removeIf(FarEffectsClient::pruneRetained$lambda$4)
         }
      }
   }

   private fun collect(origin: Vec3, planes: FrustumIntersection, partialTick: Float): Int {
      for (Object var10000 : buckets.values()) {
         (var10000 as ArrayList).clear()
      }

      order.clear()
      if (particles.isEmpty()) {
         return 0
      } else {
         val var18: Int = FarTerrainClient.renderRadius()
         val var19: java.util.Iterator = particles.iterator()

         while (iterator.hasNext()) {
            val particle: Particle = var19.next() as Particle
            if (!particle.isAlive()) {
               var19.remove()
            } else {
               val box: AABB = particle.getBoundingBox()
               val x: Double = this.centerX(box)
               val z: Double = this.centerZ(box)
               if (outsideNative$default(this, x, z, 0.0, terrainImpacts.contains(particle), 4, null)
                  && (FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, x, z, var18) || retainedParticles.contains(particle))) {
                  val type: ParticleRenderType = particle.getRenderType()
                  if (!(type == ParticleRenderType.NO_RENDER)) {
                     if (cullParticles) {
                        if (!this.inView(particle, planes, origin, partialTick)) {
                           val var20: Int = culledParticles++
                           continue
                        }
                     }

                     val `$this$getOrPut$iv`: java.util.Map = buckets
                     val `value$iv`: Any = buckets.get(type)
                     val var22: Any
                     if (`value$iv` == null) {
                        val var21: Any = ArrayList()
                        `$this$getOrPut$iv`.put(type, var21)
                        var22 = var21
                     } else {
                        var22 = `value$iv`
                     }

                     val bucket: ArrayList = var22 as ArrayList
                     if ((var22 as ArrayList).isEmpty()) {
                        order.add(type)
                     }

                     bucket.add(particle)
                  }
               } else {
                  var19.remove()
               }
            }
         }

         return particles.size()
      }
   }

   public fun frame(): com.atsuishio.superbwarfare.client.FarEffectsClient.Frame {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level == null) {
         return FarEffectsClient.Frame(CollectionsKt.emptyList(), false)
      } else {
         val level: ClientLevel = mc.level
         val origin: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val radius: Int = renderRadius()
         var projectiles: Any = null

         for (Entity entity : level.entitiesForRendering()) {
            if (entity is FarProjectileAccess
               && !entity.isRemoved()
               && !ClientProjectileTerrainImpacts.hidden(entity)
               && deferProjectile(entity)
               && FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, entity.getX(), entity.getZ(), radius)) {
               var var10000: java.util.List = projectiles as java.util.List
               if (projectiles as java.util.List == null) {
                  val var8: ArrayList = ArrayList()
                  projectiles = var8
                  var10000 = var8
               }

               var10000.add(entity)
            }
         }

         var var19: java.util.List
         run label48@{
            var19 = projectiles as java.util.List
            if (projectiles as java.util.List != null) {
               if (var19.size() > 512) {
                  var19 = CollectionsKt.take(CollectionsKt.sortedWith(var19, new FarEffectsClient$frame$lambda$10$$inlined$sortedBy$1(origin)), 512)
               } else {
                  if (var19.size() > 1) {
                     CollectionsKt.sortWith(var19, new FarEffectsClient$frame$lambda$10$lambda$9$$inlined$sortBy$1(origin))
                  }

                  var19 = var19
               }

               if (var19 != null) {
                  return@label48
               }
            }

            var19 = CollectionsKt.emptyList()
         }

         val var10003: java.util.Set = particles
         return FarEffectsClient.Frame(var19, !var10003.isEmpty())
      }
   }

   private fun inView(particle: Particle, planes: FrustumIntersection, origin: Vec3, partialTick: Float): Boolean {
      if (!particle.shouldCull()) {
         return true
      } else {
         val box: AABB = particle.getBoundingBox()
         var radius: Double = 0.5
            * Math.sqrt(
               (box.maxX - box.minX) * (box.maxX - box.minX) + (box.maxY - box.minY) * (box.maxY - box.minY) + (box.maxZ - box.minZ) * (box.maxZ - box.minZ)
            )
         if (particle is SingleQuadParticle) {
            radius += (particle as SingleQuadParticle).getQuadSize(partialTick) * 1.5
         }

         return planes.testSphere(
            (float)(this.centerX(box) - origin.x), (float)((box.minY + box.maxY) * 0.5 - origin.y), (float)(this.centerZ(box) - origin.z), radius.toFloat()
         )
      }
   }

   public fun render(frame: com.atsuishio.superbwarfare.client.FarEffectsClient.Frame, event: RenderLevelStageEvent, projection: Matrix4f) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index -1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:64)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:70)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:266)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:361)
      //   at java.base/java.util.ArrayList.remove(ArrayList.java:504)
      //   at org.jetbrains.java.decompiler.util.collections.ListStack.pop(ListStack.java:31)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.<init>(InvocationExprent.java:163)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processBlock(ExprProcessor.java:490)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:134)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc_w "frame"
      // 004: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 007: aload 2
      // 008: ldc "event"
      // 00a: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 00d: aload 3
      // 00e: ldc_w "projection"
      // 011: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 014: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 017: astore 4
      // 019: aload 2
      // 01a: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getCamera ()Lnet/minecraft/client/Camera
      // 01d: astore 5
      // 01f: aload 5
      // 021: invokevirtual net/minecraft/client/Camera.getPosition ()Lnet/minecraft/world/phys/Vec3
      // 024: astore 6
      // 026: aload 4
      // 028: invokevirtual net/minecraft/client/Minecraft.renderBuffers ()Lnet/minecraft/client/renderer/RenderBuffers
      // 02b: invokevirtual net/minecraft/client/renderer/RenderBuffers.bufferSource ()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource
      // 02e: astore 7
      // 030: bipush 0
      // 031: istore 8
      // 033: aload 1
      // 034: invokevirtual com/atsuishio/superbwarfare/client/FarEffectsClient$Frame.getProjectiles ()Ljava/util/List
      // 037: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 03c: astore 9
      // 03e: aload 9
      // 040: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 045: ifeq 0e4
      // 048: aload 9
      // 04a: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 04f: checkcast net/minecraft/world/entity/Entity
      // 052: astore 10
      // 054: aload 10
      // 056: invokestatic com/atsuishio/superbwarfare/client/ClientProjectileTerrainImpacts.hidden (Lnet/minecraft/world/entity/Entity;)Z
      // 059: ifne 03e
      // 05c: aload 4
      // 05e: invokevirtual net/minecraft/client/Minecraft.getEntityRenderDispatcher ()Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher
      // 061: aload 10
      // 063: invokevirtual net/minecraft/client/renderer/entity/EntityRenderDispatcher.getRenderer (Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer
      // 066: astore 11
      // 068: aload 10
      // 06a: aload 2
      // 06b: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 06e: invokevirtual net/minecraft/world/entity/Entity.getPosition (F)Lnet/minecraft/world/phys/Vec3
      // 071: astore 12
      // 073: aload 2
      // 074: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 077: invokevirtual com/mojang/blaze3d/vertex/PoseStack.pushPose ()V
      // 07a: nop
      // 07b: aload 2
      // 07c: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 07f: aload 12
      // 081: getfield net/minecraft/world/phys/Vec3.x D
      // 084: aload 6
      // 086: getfield net/minecraft/world/phys/Vec3.x D
      // 089: dsub
      // 08a: aload 12
      // 08c: getfield net/minecraft/world/phys/Vec3.y D
      // 08f: aload 6
      // 091: getfield net/minecraft/world/phys/Vec3.y D
      // 094: dsub
      // 095: aload 12
      // 097: getfield net/minecraft/world/phys/Vec3.z D
      // 09a: aload 6
      // 09c: getfield net/minecraft/world/phys/Vec3.z D
      // 09f: dsub
      // 0a0: invokevirtual com/mojang/blaze3d/vertex/PoseStack.translate (DDD)V
      // 0a3: aload 11
      // 0a5: aload 10
      // 0a7: aload 10
      // 0a9: invokevirtual net/minecraft/world/entity/Entity.getYRot ()F
      // 0ac: aload 2
      // 0ad: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 0b0: aload 2
      // 0b1: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0b4: aload 7
      // 0b6: checkcast net/minecraft/client/renderer/MultiBufferSource
      // 0b9: aload 11
      // 0bb: aload 10
      // 0bd: aload 2
      // 0be: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 0c1: invokevirtual net/minecraft/client/renderer/entity/EntityRenderer.getPackedLightCoords (Lnet/minecraft/world/entity/Entity;F)I
      // 0c4: invokevirtual net/minecraft/client/renderer/entity/EntityRenderer.render (Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V
      // 0c7: iload 8
      // 0c9: iinc 8 1
      // 0cc: istore 13
      // 0ce: aload 2
      // 0cf: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0d2: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 0d5: goto 03e
      // 0d8: astore 14
      // 0da: aload 2
      // 0db: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0de: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 0e1: aload 14
      // 0e3: athrow
      // 0e4: aload 7
      // 0e6: invokevirtual net/minecraft/client/renderer/MultiBufferSource$BufferSource.endBatch ()V
      // 0e9: new org/joml/FrustumIntersection
      // 0ec: dup
      // 0ed: new org/joml/Matrix4f
      // 0f0: dup
      // 0f1: aload 3
      // 0f2: checkcast org/joml/Matrix4fc
      // 0f5: invokespecial org/joml/Matrix4f.<init> (Lorg/joml/Matrix4fc;)V
      // 0f8: aload 2
      // 0f9: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 0fc: invokevirtual com/mojang/blaze3d/vertex/PoseStack.last ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose
      // 0ff: invokevirtual com/mojang/blaze3d/vertex/PoseStack$Pose.pose ()Lorg/joml/Matrix4f
      // 102: checkcast org/joml/Matrix4fc
      // 105: invokevirtual org/joml/Matrix4f.mul (Lorg/joml/Matrix4fc;)Lorg/joml/Matrix4f
      // 108: checkcast org/joml/Matrix4fc
      // 10b: invokespecial org/joml/FrustumIntersection.<init> (Lorg/joml/Matrix4fc;)V
      // 10e: astore 9
      // 110: aload 1
      // 111: invokevirtual com/atsuishio/superbwarfare/client/FarEffectsClient$Frame.getParticles ()Z
      // 114: ifeq 12b
      // 117: aload 0
      // 118: aload 6
      // 11a: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 11d: aload 6
      // 11f: aload 9
      // 121: aload 2
      // 122: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 125: invokespecial com/atsuishio/superbwarfare/client/FarEffectsClient.collect (Lnet/minecraft/world/phys/Vec3;Lorg/joml/FrustumIntersection;F)I
      // 128: goto 12c
      // 12b: bipush 0
      // 12c: istore 10
      // 12e: invokestatic com/mojang/blaze3d/systems/RenderSystem.getModelViewStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 131: astore 11
      // 133: aload 11
      // 135: invokevirtual com/mojang/blaze3d/vertex/PoseStack.pushPose ()V
      // 138: aload 4
      // 13a: getfield net/minecraft/client/Minecraft.gameRenderer Lnet/minecraft/client/renderer/GameRenderer
      // 13d: invokevirtual net/minecraft/client/renderer/GameRenderer.lightTexture ()Lnet/minecraft/client/renderer/LightTexture
      // 140: invokevirtual net/minecraft/client/renderer/LightTexture.turnOnLightLayer ()V
      // 143: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableDepthTest ()V
      // 146: nop
      // 147: aload 11
      // 149: aload 2
      // 14a: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPoseStack ()Lcom/mojang/blaze3d/vertex/PoseStack
      // 14d: invokevirtual com/mojang/blaze3d/vertex/PoseStack.last ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose
      // 150: invokevirtual com/mojang/blaze3d/vertex/PoseStack$Pose.pose ()Lorg/joml/Matrix4f
      // 153: invokevirtual com/mojang/blaze3d/vertex/PoseStack.mulPoseMatrix (Lorg/joml/Matrix4f;)V
      // 156: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 159: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.order Ljava/util/ArrayList
      // 15c: invokevirtual java/util/ArrayList.iterator ()Ljava/util/Iterator
      // 15f: dup
      // 160: ldc_w "iterator(...)"
      // 163: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 166: astore 12
      // 168: aload 12
      // 16a: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 16f: ifeq 3e7
      // 172: aload 12
      // 174: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 179: dup
      // 17a: ldc_w "next(...)"
      // 17d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 180: checkcast net/minecraft/client/particle/ParticleRenderType
      // 183: astore 13
      // 185: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.buckets Ljava/util/HashMap
      // 188: checkcast java/util/Map
      // 18b: aload 13
      // 18d: invokestatic kotlin/collections/MapsKt.getValue (Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Object
      // 190: checkcast java/util/ArrayList
      // 193: astore 14
      // 195: invokedynamic get ()Ljava/util/function/Supplier; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, net/minecraft/client/renderer/GameRenderer.getParticleShader ()Lnet/minecraft/client/renderer/ShaderInstance;, ()Lnet/minecraft/client/renderer/ShaderInstance; ]
      // 19a: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShader (Ljava/util/function/Supplier;)V
      // 19d: invokestatic com/mojang/blaze3d/vertex/Tesselator.getInstance ()Lcom/mojang/blaze3d/vertex/Tesselator
      // 1a0: astore 15
      // 1a2: aload 13
      // 1a4: aload 15
      // 1a6: invokevirtual com/mojang/blaze3d/vertex/Tesselator.getBuilder ()Lcom/mojang/blaze3d/vertex/BufferBuilder
      // 1a9: aload 4
      // 1ab: getfield net/minecraft/client/Minecraft.textureManager Lnet/minecraft/client/renderer/texture/TextureManager
      // 1ae: invokeinterface net/minecraft/client/particle/ParticleRenderType.begin (Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/client/renderer/texture/TextureManager;)V 3
      // 1b3: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableBlend ()V
      // 1b6: invokestatic com/mojang/blaze3d/systems/RenderSystem.defaultBlendFunc ()V
      // 1b9: bipush 0
      // 1ba: invokestatic com/mojang/blaze3d/systems/RenderSystem.depthMask (Z)V
      // 1bd: nop
      // 1be: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.isClientEnabled ()Z
      // 1c1: ifeq 37f
      // 1c4: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastDiagnostic J
      // 1c7: ldc2_w -9223372036854775808
      // 1ca: lcmp
      // 1cb: ifeq 1ea
      // 1ce: aload 4
      // 1d0: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 1d3: dup
      // 1d4: ifnull 1dd
      // 1d7: invokevirtual net/minecraft/client/multiplayer/ClientLevel.getGameTime ()J
      // 1da: goto 1df
      // 1dd: pop
      // 1de: lconst_0
      // 1df: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastDiagnostic J
      // 1e2: lsub
      // 1e3: ldc2_w 20
      // 1e6: lcmp
      // 1e7: iflt 37f
      // 1ea: aload 14
      // 1ec: checkcast java/util/List
      // 1ef: invokestatic kotlin/collections/CollectionsKt.first (Ljava/util/List;)Ljava/lang/Object
      // 1f2: checkcast net/minecraft/client/particle/Particle
      // 1f5: invokevirtual net/minecraft/client/particle/Particle.getBoundingBox ()Lnet/minecraft/world/phys/AABB
      // 1f8: invokevirtual net/minecraft/world/phys/AABB.getCenter ()Lnet/minecraft/world/phys/Vec3
      // 1fb: astore 16
      // 1fd: new org/joml/Vector4f
      // 200: dup
      // 201: aload 16
      // 203: getfield net/minecraft/world/phys/Vec3.x D
      // 206: aload 6
      // 208: getfield net/minecraft/world/phys/Vec3.x D
      // 20b: dsub
      // 20c: d2f
      // 20d: aload 16
      // 20f: getfield net/minecraft/world/phys/Vec3.y D
      // 212: aload 6
      // 214: getfield net/minecraft/world/phys/Vec3.y D
      // 217: dsub
      // 218: d2f
      // 219: aload 16
      // 21b: getfield net/minecraft/world/phys/Vec3.z D
      // 21e: aload 6
      // 220: getfield net/minecraft/world/phys/Vec3.z D
      // 223: dsub
      // 224: d2f
      // 225: fconst_1
      // 226: invokespecial org/joml/Vector4f.<init> (FFFF)V
      // 229: invokestatic com/mojang/blaze3d/systems/RenderSystem.getModelViewMatrix ()Lorg/joml/Matrix4f
      // 22c: checkcast org/joml/Matrix4fc
      // 22f: invokevirtual org/joml/Vector4f.mul (Lorg/joml/Matrix4fc;)Lorg/joml/Vector4f
      // 232: invokestatic com/mojang/blaze3d/systems/RenderSystem.getProjectionMatrix ()Lorg/joml/Matrix4f
      // 235: checkcast org/joml/Matrix4fc
      // 238: invokevirtual org/joml/Vector4f.mul (Lorg/joml/Matrix4fc;)Lorg/joml/Vector4f
      // 23b: astore 17
      // 23d: aload 4
      // 23f: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 242: dup
      // 243: ifnull 24c
      // 246: invokevirtual net/minecraft/client/multiplayer/ClientLevel.getGameTime ()J
      // 249: goto 24e
      // 24c: pop
      // 24d: lconst_0
      // 24e: ldc_w "far_effect"
      // 251: ldc_w "PARTICLE_STATE"
      // 254: bipush 24
      // 256: anewarray 4
      // 259: astore 18
      // 25b: aload 18
      // 25d: bipush 0
      // 25e: ldc_w "type"
      // 261: aastore
      // 262: aload 18
      // 264: bipush 1
      // 265: aload 13
      // 267: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 26a: aastore
      // 26b: aload 18
      // 26d: bipush 2
      // 26e: ldc_w "count"
      // 271: aastore
      // 272: aload 18
      // 274: bipush 3
      // 275: aload 14
      // 277: invokevirtual java/util/ArrayList.size ()I
      // 27a: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 27d: aastore
      // 27e: aload 18
      // 280: bipush 4
      // 281: ldc_w "position"
      // 284: aastore
      // 285: aload 18
      // 287: bipush 5
      // 288: aload 16
      // 28a: aastore
      // 28b: aload 18
      // 28d: bipush 6
      // 28f: ldc_w "camera"
      // 292: aastore
      // 293: aload 18
      // 295: bipush 7
      // 297: aload 6
      // 299: aastore
      // 29a: aload 18
      // 29c: bipush 8
      // 29e: ldc_w "clip"
      // 2a1: aastore
      // 2a2: aload 18
      // 2a4: bipush 9
      // 2a6: bipush 4
      // 2a7: anewarray 963
      // 2aa: astore 19
      // 2ac: aload 19
      // 2ae: bipush 0
      // 2af: aload 17
      // 2b1: getfield org/joml/Vector4f.x F
      // 2b4: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2b7: aastore
      // 2b8: aload 19
      // 2ba: bipush 1
      // 2bb: aload 17
      // 2bd: getfield org/joml/Vector4f.y F
      // 2c0: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2c3: aastore
      // 2c4: aload 19
      // 2c6: bipush 2
      // 2c7: aload 17
      // 2c9: getfield org/joml/Vector4f.z F
      // 2cc: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2cf: aastore
      // 2d0: aload 19
      // 2d2: bipush 3
      // 2d3: aload 17
      // 2d5: getfield org/joml/Vector4f.w F
      // 2d8: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2db: aastore
      // 2dc: aload 19
      // 2de: invokestatic kotlin/collections/CollectionsKt.listOf ([Ljava/lang/Object;)Ljava/util/List
      // 2e1: aastore
      // 2e2: aload 18
      // 2e4: bipush 10
      // 2e6: ldc_w "fog_start"
      // 2e9: aastore
      // 2ea: aload 18
      // 2ec: bipush 11
      // 2ee: invokestatic com/mojang/blaze3d/systems/RenderSystem.getShaderFogStart ()F
      // 2f1: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 2f4: aastore
      // 2f5: aload 18
      // 2f7: bipush 12
      // 2f9: ldc_w "fog_end"
      // 2fc: aastore
      // 2fd: aload 18
      // 2ff: bipush 13
      // 301: invokestatic com/mojang/blaze3d/systems/RenderSystem.getShaderFogEnd ()F
      // 304: invokestatic java/lang/Float.valueOf (F)Ljava/lang/Float
      // 307: aastore
      // 308: aload 18
      // 30a: bipush 14
      // 30c: ldc_w "shader_color"
      // 30f: aastore
      // 310: aload 18
      // 312: bipush 15
      // 314: invokestatic com/mojang/blaze3d/systems/RenderSystem.getShaderColor ()[F
      // 317: dup
      // 318: ldc_w "getShaderColor(...)"
      // 31b: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 31e: invokestatic kotlin/collections/ArraysKt.toList ([F)Ljava/util/List
      // 321: aastore
      // 322: aload 18
      // 324: bipush 16
      // 326: ldc_w "depth_test"
      // 329: aastore
      // 32a: aload 18
      // 32c: bipush 17
      // 32e: sipush 2929
      // 331: invokestatic org/lwjgl/opengl/GL11.glIsEnabled (I)Z
      // 334: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean
      // 337: aastore
      // 338: aload 18
      // 33a: bipush 18
      // 33c: ldc_w "depth_function"
      // 33f: aastore
      // 340: aload 18
      // 342: bipush 19
      // 344: sipush 2932
      // 347: invokestatic org/lwjgl/opengl/GL11.glGetInteger (I)I
      // 34a: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 34d: aastore
      // 34e: aload 18
      // 350: bipush 20
      // 352: ldc_w "cull"
      // 355: aastore
      // 356: aload 18
      // 358: bipush 21
      // 35a: sipush 2884
      // 35d: invokestatic org/lwjgl/opengl/GL11.glIsEnabled (I)Z
      // 360: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean
      // 363: aastore
      // 364: aload 18
      // 366: bipush 22
      // 368: ldc_w "framebuffer"
      // 36b: aastore
      // 36c: aload 18
      // 36e: bipush 23
      // 370: ldc_w 36006
      // 373: invokestatic org/lwjgl/opengl/GL11.glGetInteger (I)I
      // 376: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 379: aastore
      // 37a: aload 18
      // 37c: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.recordClient (JLjava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V
      // 37f: aload 14
      // 381: invokevirtual java/util/ArrayList.iterator ()Ljava/util/Iterator
      // 384: dup
      // 385: ldc_w "iterator(...)"
      // 388: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 38b: astore 16
      // 38d: aload 16
      // 38f: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 394: ifeq 3c0
      // 397: aload 16
      // 399: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 39e: dup
      // 39f: ldc_w "next(...)"
      // 3a2: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 3a5: checkcast net/minecraft/client/particle/Particle
      // 3a8: astore 17
      // 3aa: aload 17
      // 3ac: aload 15
      // 3ae: invokevirtual com/mojang/blaze3d/vertex/Tesselator.getBuilder ()Lcom/mojang/blaze3d/vertex/BufferBuilder
      // 3b1: checkcast com/mojang/blaze3d/vertex/VertexConsumer
      // 3b4: aload 5
      // 3b6: aload 2
      // 3b7: invokevirtual net/minecraftforge/client/event/RenderLevelStageEvent.getPartialTick ()F
      // 3ba: invokevirtual net/minecraft/client/particle/Particle.render (Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V
      // 3bd: goto 38d
      // 3c0: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.drawnParticles J
      // 3c3: aload 14
      // 3c5: invokevirtual java/util/ArrayList.size ()I
      // 3c8: i2l
      // 3c9: ladd
      // 3ca: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.drawnParticles J
      // 3cd: aload 13
      // 3cf: aload 15
      // 3d1: invokeinterface net/minecraft/client/particle/ParticleRenderType.end (Lcom/mojang/blaze3d/vertex/Tesselator;)V 2
      // 3d6: goto 168
      // 3d9: astore 16
      // 3db: aload 13
      // 3dd: aload 15
      // 3df: invokeinterface net/minecraft/client/particle/ParticleRenderType.end (Lcom/mojang/blaze3d/vertex/Tesselator;)V 2
      // 3e4: aload 16
      // 3e6: athrow
      // 3e7: aload 11
      // 3e9: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 3ec: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 3ef: bipush 1
      // 3f0: invokestatic com/mojang/blaze3d/systems/RenderSystem.depthMask (Z)V
      // 3f3: invokestatic com/mojang/blaze3d/systems/RenderSystem.disableBlend ()V
      // 3f6: aload 4
      // 3f8: getfield net/minecraft/client/Minecraft.gameRenderer Lnet/minecraft/client/renderer/GameRenderer
      // 3fb: invokevirtual net/minecraft/client/renderer/GameRenderer.lightTexture ()Lnet/minecraft/client/renderer/LightTexture
      // 3fe: invokevirtual net/minecraft/client/renderer/LightTexture.turnOffLightLayer ()V
      // 401: goto 423
      // 404: astore 12
      // 406: aload 11
      // 408: invokevirtual com/mojang/blaze3d/vertex/PoseStack.popPose ()V
      // 40b: invokestatic com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix ()V
      // 40e: bipush 1
      // 40f: invokestatic com/mojang/blaze3d/systems/RenderSystem.depthMask (Z)V
      // 412: invokestatic com/mojang/blaze3d/systems/RenderSystem.disableBlend ()V
      // 415: aload 4
      // 417: getfield net/minecraft/client/Minecraft.gameRenderer Lnet/minecraft/client/renderer/GameRenderer
      // 41a: invokevirtual net/minecraft/client/renderer/GameRenderer.lightTexture ()Lnet/minecraft/client/renderer/LightTexture
      // 41d: invokevirtual net/minecraft/client/renderer/LightTexture.turnOffLightLayer ()V
      // 420: aload 12
      // 422: athrow
      // 423: aload 4
      // 425: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 428: dup
      // 429: ifnull 432
      // 42c: invokevirtual net/minecraft/client/multiplayer/ClientLevel.getGameTime ()J
      // 42f: goto 434
      // 432: pop
      // 433: return
      // 434: lstore 12
      // 436: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.isClientEnabled ()Z
      // 439: ifeq 4a0
      // 43c: ldc "bvp.diagnostics.scenarios"
      // 43e: invokestatic java/lang/Boolean.getBoolean (Ljava/lang/String;)Z
      // 441: ifeq 4a0
      // 444: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.clientSessionId ()Ljava/util/UUID
      // 447: astore 14
      // 449: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.captureSession Ljava/util/UUID
      // 44c: aload 14
      // 44e: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 451: ifne 465
      // 454: aload 14
      // 456: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.captureSession Ljava/util/UUID
      // 459: bipush 0
      // 45a: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.projectileCaptures I
      // 45d: bipush 0
      // 45e: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.particleCaptures I
      // 461: lconst_0
      // 462: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastCaptureNanos J
      // 465: invokestatic java/lang/System.nanoTime ()J
      // 468: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastCaptureNanos J
      // 46b: lsub
      // 46c: ldc2_w 150000000
      // 46f: lcmp
      // 470: iflt 4a0
      // 473: iload 10
      // 475: ifle 47f
      // 478: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.particleCaptures I
      // 47b: bipush 3
      // 47c: if_icmplt 490
      // 47f: iload 10
      // 481: ifne 4a0
      // 484: iload 8
      // 486: ifle 4a0
      // 489: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.projectileCaptures I
      // 48c: bipush 3
      // 48d: if_icmpge 4a0
      // 490: iload 8
      // 492: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 495: iload 10
      // 497: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 49a: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair
      // 49d: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.pendingCapture Lkotlin/Pair
      // 4a0: lload 12
      // 4a2: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastDiagnostic J
      // 4a5: lsub
      // 4a6: ldc2_w 20
      // 4a9: lcmp
      // 4aa: ifge 4b7
      // 4ad: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastDiagnostic J
      // 4b0: ldc2_w -9223372036854775808
      // 4b3: lcmp
      // 4b4: ifne 525
      // 4b7: lload 12
      // 4b9: putstatic com/atsuishio/superbwarfare/client/FarEffectsClient.lastDiagnostic J
      // 4bc: lload 12
      // 4be: ldc_w "far_effect"
      // 4c1: ldc_w "RENDERED"
      // 4c4: bipush 8
      // 4c6: anewarray 4
      // 4c9: astore 14
      // 4cb: aload 14
      // 4cd: bipush 0
      // 4ce: ldc_w "projectiles"
      // 4d1: aastore
      // 4d2: aload 14
      // 4d4: bipush 1
      // 4d5: iload 8
      // 4d7: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 4da: aastore
      // 4db: aload 14
      // 4dd: bipush 2
      // 4de: ldc_w "particles"
      // 4e1: aastore
      // 4e2: aload 14
      // 4e4: bipush 3
      // 4e5: iload 10
      // 4e7: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 4ea: aastore
      // 4eb: aload 14
      // 4ed: bipush 4
      // 4ee: ldc_w "pending_projectiles"
      // 4f1: aastore
      // 4f2: aload 14
      // 4f4: bipush 5
      // 4f5: aload 1
      // 4f6: invokevirtual com/atsuishio/superbwarfare/client/FarEffectsClient$Frame.getProjectiles ()Ljava/util/List
      // 4f9: invokeinterface java/util/List.size ()I 1
      // 4fe: iload 8
      // 500: isub
      // 501: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 504: aastore
      // 505: aload 14
      // 507: bipush 6
      // 509: ldc_w "pending_particles"
      // 50c: aastore
      // 50d: aload 14
      // 50f: bipush 7
      // 511: getstatic com/atsuishio/superbwarfare/client/FarEffectsClient.particles Ljava/util/Set
      // 514: invokeinterface java/util/Set.size ()I 1
      // 519: iload 10
      // 51b: isub
      // 51c: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 51f: aastore
      // 520: aload 14
      // 522: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.recordClient (JLjava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V
      // 525: return
   }

   @JvmOverloads
   fun retainParticle(particle: Particle) {
      retainParticle$default(this, particle, false, 2, null)
   }

   @JvmStatic
   fun `capture$lambda$0`(`$mc`: Minecraft, `$filename`: java.lang.String, `$counts`: Pair, it: Component) {
      EliteDiagnostics.recordClient(
         if (`$mc`.level != null) `$mc`.level.getGameTime() else 0L,
         "far_effect",
         "FRAMEBUFFER_RESULT",
         "filename",
         `$filename`,
         "projectiles",
         `$counts`.getFirst(),
         "particles",
         `$counts`.getSecond(),
         "result",
         it.getString()
      )
   }

   @JvmStatic
   fun `pruneRetained$lambda$1`(it: Particle): Boolean {
      return !it.isAlive()
   }

   @JvmStatic
   fun `pruneRetained$lambda$2`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `pruneRetained$lambda$3`(it: Particle): Boolean {
      return !it.isAlive()
   }

   @JvmStatic
   fun `pruneRetained$lambda$4`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   public data class Frame(projectiles: List<Entity>, particles: Boolean) {
      public final val projectiles: List<Entity>
      public final val particles: Boolean

      init {
         this.projectiles = projectiles
         this.particles = particles
      }

      public fun isEmpty(): Boolean {
         return this.projectiles.isEmpty() && !this.particles
      }

      public operator fun component1(): List<Entity> {
         return this.projectiles
      }

      public operator fun component2(): Boolean {
         return this.particles
      }

      public fun copy(projectiles: List<Entity> = this.projectiles, particles: Boolean = this.particles): com.atsuishio.superbwarfare.client.FarEffectsClient.Frame {
         return FarEffectsClient.Frame(projectiles, particles)
      }

      public override fun toString(): String {
         return "Frame(projectiles=${this.projectiles}, particles=${this.particles})"
      }

      public override fun hashCode(): Int {
         return this.projectiles.hashCode() * 31 + java.lang.Boolean.hashCode(this.particles)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FarEffectsClient.Frame) {
            return false
         } else {
            val var2: FarEffectsClient.Frame = other as FarEffectsClient.Frame
            if (!(this.projectiles == (other as FarEffectsClient.Frame).projectiles)) {
               return false
            } else {
               return this.particles == var2.particles
            }
         }
      }
   }
}
