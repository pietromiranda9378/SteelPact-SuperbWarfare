package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FarEffectsClient {
   @NotNull
   public static final FarEffectsClient INSTANCE = new FarEffectsClient();
   private static final Set<Particle> particles = Collections.newSetFromMap(new IdentityHashMap<>());
   private static final Set<Particle> retainedParticles = Collections.newSetFromMap(new IdentityHashMap<>());
   private static final Set<Particle> terrainImpacts = Collections.newSetFromMap(new IdentityHashMap<>());
   private static long lastDiagnostic = Long.MIN_VALUE;
   @Nullable
   private static UUID captureSession;
   private static int projectileCaptures;
   private static int particleCaptures;
   private static long lastCaptureNanos;
   @Nullable
   private static Pair<Integer, Integer> pendingCapture;
   private static long frameCounter;
   private static long viewFrame = -1L;
   private static double viewX;
   private static double viewZ;
   private static int viewDistance = 2;
   private static boolean viewEnabled;
   @NotNull
   private static final HashMap<ParticleRenderType, ArrayList<Particle>> buckets = new HashMap<>();
   @NotNull
   private static final ArrayList<ParticleRenderType> order = new ArrayList<>();
   @JvmField
   public static boolean cullParticles = true;
   @JvmField
   public static long drawnParticles;
   @JvmField
   public static long culledParticles;

   private FarEffectsClient() {
   }

   @JvmOverloads
   public final void retainParticle(@NotNull Particle particle, boolean terrainImpact) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      if (particles.size() < 2048 && retainedParticles.size() < 2048) {
         retainedParticles.add(particle);
         if (terrainImpact) {
            terrainImpacts.add(particle);
         }

         AABB box = particle.getBoundingBox();
         Intrinsics.checkNotNull(box);
         if (outsideNative$default(this, this.centerX(box), this.centerZ(box), 0.0, terrainImpact, 4, null)) {
            particles.add(particle);
         }
      }
   }

   // $VF: synthetic method
   public static void retainParticle$default(FarEffectsClient var0, Particle var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.retainParticle(var1, var2);
   }

   @SubscribeEvent
   public static void __sub_capture_1(@NotNull RenderTickEvent event) {
      INSTANCE.capture(event);
   }

   public final void capture(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (pendingCapture != null) {
            Pair counts = pendingCapture;
            pendingCapture = null;
            Minecraft mc = Minecraft.getInstance();
            UUID var10000 = EliteDiagnostics.clientSessionId();
            if (var10000 != null) {
               UUID session = var10000;
               if (Intrinsics.areEqual(session, captureSession)
                  && EliteDiagnostics.isClientEnabled()
                  && mc.screen == null
                  && Boolean.getBoolean("bvp.diagnostics.scenarios")) {
                  String kind = ((Number)counts.getSecond()).intValue() > 0 ? "particles" : "projectile";
                  if (Intrinsics.areEqual(kind, "particles")) {
                     int filename = particleCaptures++;
                  } else {
                     int var7 = projectileCaptures++;
                  }

                  String filename = "far-fx-" + session + "-" + kind + "-" + (projectileCaptures + particleCaptures) + ".png";
                  lastCaptureNanos = System.nanoTime();
                  Screenshot.grab(mc.gameDirectory, filename, mc.getMainRenderTarget(), _a0 -> FarEffectsClient.capture$lambda$0(mc, filename, counts, _a0));
               }
            }
         }
      }
   }

   private final double centerX(AABB box) {
      return (box.minX + box.maxX) * 0.5;
   }

   private final double centerZ(AABB box) {
      return (box.minZ + box.maxZ) * 0.5;
   }

   @JvmStatic
   public static final void clear() {
      particles.clear();
      retainedParticles.clear();
      terrainImpacts.clear();
      lastDiagnostic = Long.MIN_VALUE;
   }

   @JvmStatic
   public static final int renderRadius() {
      return Math.max(FarTerrainClient.renderRadius(), ClientProjectileTerrainImpacts.projectionRadius());
   }

   private final boolean outsideNative(double x, double z, double halfWidth, boolean terrainImpact) {
      if (viewFrame != frameCounter) {
         this.refreshView();
      }

      double dx = x - viewX;
      double dz = z - viewZ;
      return FarTerrainPolicy.INSTANCE.deferNative(dx * dx + dz * dz, viewDistance, halfWidth, viewEnabled || terrainImpact, false);
   }

   // $VF: synthetic method
   static boolean outsideNative$default(FarEffectsClient var0, double var1, double var3, double var5, boolean var7, int var8, Object var9) {
      if ((var8 & 4) != 0) {
         var5 = 0.0;
      }

      if ((var8 & 8) != 0) {
         var7 = false;
      }

      return var0.outsideNative(var1, var3, var5, var7);
   }

   private final void refreshView() {
      Minecraft mc = Minecraft.getInstance();
      Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
      viewX = camera.x;
      viewZ = camera.z;
      viewDistance = mc.options.getEffectiveRenderDistance();
      viewEnabled = (Boolean)FarVehicleRenderConfig.ENABLED.get();
      viewFrame = frameCounter;
   }

   @SubscribeEvent
   public static void __sub_view_2(@NotNull RenderLevelStageEvent event) {
      INSTANCE.view(event);
   }

   public final void view(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_SKY)) {
         int var2 = (int)(frameCounter++);
      }
   }

   @SubscribeEvent
   public static void __sub_tickView_3(@NotNull ClientTickEvent event) {
      INSTANCE.tickView(event);
   }

   public final void tickView(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         int var2 = (int)(frameCounter++);
      }
   }

   @JvmStatic
   public static final boolean deferProjectile(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity instanceof FarProjectileAccess
         && INSTANCE.outsideNative(
            entity.getX(),
            entity.getZ(),
            Math.max((double)entity.getBbWidth(), entity.getDeltaMovement().length()),
            ClientProjectileTerrainImpacts.projectionRadius() > 0
         );
   }

   @JvmStatic
   public static final boolean deferParticle(@NotNull Particle particle) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      AABB box = particle.getBoundingBox();
      FarEffectsClient var10000 = INSTANCE;
      Intrinsics.checkNotNull(box);
      double x = var10000.centerX(box);
      double z = INSTANCE.centerZ(box);
      if (!outsideNative$default(INSTANCE, x, z, 0.0, terrainImpacts.contains(particle), 4, null)) {
         return false;
      } else {
         if (particles.size() < 2048) {
            Vec3 origin = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            if (FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, x, z, FarTerrainClient.renderRadius()) || retainedParticles.contains(particle)) {
               particles.add(particle);
            }
         }

         return true;
      }
   }

   @JvmStatic
   @Nullable
   public static final Integer light(@NotNull Particle particle) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      if (terrainImpacts.contains(particle)) {
         return 15728880;
      } else if (!particles.contains(particle)) {
         return null;
      } else {
         BlockPos pos = BlockPos.containing((Position)particle.getBoundingBox().getCenter());
         LightLayer var10000 = LightLayer.SKY;
         Intrinsics.checkNotNull(pos);
         return FarTerrainClient.lightOverride(var10000, pos) != null ? LevelRenderer.getLightColor(FarTerrainClient.INSTANCE, pos) : null;
      }
   }

   @SubscribeEvent
   public static void __sub_pruneRetained_4(@NotNull ClientTickEvent event) {
      INSTANCE.pruneRetained(event);
   }

   public final void pruneRetained(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Set var10000 = retainedParticles;
         Intrinsics.checkNotNullExpressionValue(retainedParticles, "retainedParticles");
         if (!var10000.isEmpty()) {
            retainedParticles.removeIf(_a0 -> FarEffectsClient.pruneRetained$lambda$1((Particle)_a0));
            terrainImpacts.removeIf(_a0 -> FarEffectsClient.pruneRetained$lambda$3((Particle)_a0));
         }
      }
   }

   private final int collect(Vec3 origin, FrustumIntersection planes, float partialTick) {
      for (Object var10000 : buckets.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         ArrayList bucket = (ArrayList)var10000;
         bucket.clear();
      }

      order.clear();
      if (particles.isEmpty()) {
         return 0;
      } else {
         int radius = FarTerrainClient.renderRadius();
         Iterator iterator = particles.iterator();

         while (iterator.hasNext()) {
            Particle particle = (Particle)iterator.next();
            if (!particle.isAlive()) {
               iterator.remove();
            } else {
               AABB box = particle.getBoundingBox();
               Intrinsics.checkNotNull(box);
               double x = this.centerX(box);
               double z = this.centerZ(box);
               if (outsideNative$default(this, x, z, 0.0, terrainImpacts.contains(particle), 4, null)
                  && (FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, x, z, radius) || retainedParticles.contains(particle))) {
                  ParticleRenderType type = particle.getRenderType();
                  if (!Intrinsics.areEqual(type, ParticleRenderType.NO_RENDER)) {
                     if (cullParticles) {
                        Intrinsics.checkNotNull(particle);
                        if (!this.inView(particle, planes, origin, partialTick)) {
                           int var20 = (int)(culledParticles++);
                           continue;
                        }
                     }

                     Map $this$getOrPut$iv = buckets;
                     int $i$f$getOrPut = 0;
                     Object value$iv = $this$getOrPut$iv.get(type);
                     Object var22;
                     if (value$iv == null) {
                        int $i$a$_getOrPut_FarEffectsClient$collect$bucket$1 = 0;
                        Object answer$iv = new ArrayList();
                        $this$getOrPut$iv.put(type, answer$iv);
                        var22 = answer$iv;
                     } else {
                        var22 = value$iv;
                     }

                     ArrayList bucket = (ArrayList)var22;
                     if (bucket.isEmpty()) {
                        order.add(type);
                     }

                     bucket.add(particle);
                  }
               } else {
                  iterator.remove();
               }
            }
         }

         return particles.size();
      }
   }

   @NotNull
   public final FarEffectsClient.Frame frame() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return new FarEffectsClient.Frame(CollectionsKt.emptyList(), false);
      } else {
         ClientLevel level = mc.level;
         Vec3 origin = mc.gameRenderer.getMainCamera().getPosition();
         int radius = renderRadius();
         Object projectiles = null;

         for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof FarProjectileAccess
               && !entity.isRemoved()
               && !ClientProjectileTerrainImpacts.hidden(entity)
               && deferProjectile(entity)
               && FarTerrainPolicy.INSTANCE.inside(origin.x, origin.z, entity.getX(), entity.getZ(), radius)) {
               List var10000 = (List)projectiles;
               if ((List)projectiles == null) {
                  ArrayList var8 = new ArrayList();
                  int $i$a$_also_FarEffectsClient$frame$1 = 0;
                  projectiles = var8;
                  var10000 = var8;
               }

               var10000.add(entity);
            }
         }

         List var19;
         label48: {
            var19 = (List)projectiles;
            if ((List)projectiles != null) {
               List found = var19;
               int $i$a$_let_FarEffectsClient$frame$drawn$1 = 0;
               if (found.size() > 512) {
                  Iterable<Entity> $this$sortedBy$iv = found;
                  int $i$f$sortedBy = 0;
                  var19 = CollectionsKt.take(CollectionsKt.sortedWith($this$sortedBy$iv, java.util.Comparator.comparingDouble(it -> it.distanceToSqr(origin))), 512);
               } else {
                  int $i$a$_also_FarEffectsClient$frame$drawn$1$2 = 0;
                  int $i$f$sortBy = 0;
                  if (found.size() > 1) {
                     CollectionsKt.sortWith((List<Entity>)found, java.util.Comparator.comparingDouble(it -> it.distanceToSqr(origin)));
                  }

                  var19 = found;
               }

               if (var19 != null) {
                  break label48;
               }
            }

            var19 = CollectionsKt.emptyList();
         }

         List drawn = var19;
         Set var10003 = particles;
         Intrinsics.checkNotNullExpressionValue(particles, "particles");
         return new FarEffectsClient.Frame(drawn, !var10003.isEmpty());
      }
   }

   private final boolean inView(Particle particle, FrustumIntersection planes, Vec3 origin, float partialTick) {
      if (!particle.shouldCull()) {
         return true;
      } else {
         AABB box = particle.getBoundingBox();
         double dx = box.maxX - box.minX;
         double dy = box.maxY - box.minY;
         double dz = box.maxZ - box.minZ;
         double radius = 0.5 * Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (particle instanceof SingleQuadParticle) {
            radius += ((SingleQuadParticle)particle).getQuadSize(partialTick) * 1.5;
         }

         Intrinsics.checkNotNull(box);
         return planes.testSphere(
            (float)(this.centerX(box) - origin.x), (float)((box.minY + box.maxY) * 0.5 - origin.y), (float)(this.centerZ(box) - origin.z), (float)radius
         );
      }
   }

   public final void render(@NotNull FarEffectsClient.Frame frame, @NotNull RenderLevelStageEvent event, @NotNull Matrix4f projection) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(projection, "projection");
      Minecraft mc = Minecraft.getInstance();
      Camera camera = event.getCamera();
      Vec3 origin = camera.getPosition();
      BufferSource buffers = mc.renderBuffers().bufferSource();
      int projectileDraws = 0;

      for (Entity entity : frame.getProjectiles()) {
         if (!ClientProjectileTerrainImpacts.hidden(entity)) {
            EntityRenderer renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
            Vec3 position = entity.getPosition(event.getPartialTick());
            event.getPoseStack().pushPose();

            try {
               event.getPoseStack().translate(position.x - origin.x, position.y - origin.y, position.z - origin.z);
               renderer.render(
                  entity,
                  entity.getYRot(),
                  event.getPartialTick(),
                  event.getPoseStack(),
                  (MultiBufferSource)buffers,
                  renderer.getPackedLightCoords(entity, event.getPartialTick())
               );
               projectileDraws++;
            } finally {
               event.getPoseStack().popPose();
            }
         }
      }

      buffers.endBatch();
      FrustumIntersection planes = new FrustumIntersection((Matrix4fc)new Matrix4f((Matrix4fc)projection).mul((Matrix4fc)event.getPoseStack().last().pose()));
      int var10000;
      if (frame.getParticles()) {
         Intrinsics.checkNotNull(origin);
         var10000 = this.collect(origin, planes, event.getPartialTick());
      } else {
         var10000 = 0;
      }

      int admitted = var10000;
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      mc.gameRenderer.lightTexture().turnOnLightLayer();
      RenderSystem.enableDepthTest();

      try {
         modelView.mulPoseMatrix(event.getPoseStack().last().pose());
         RenderSystem.applyModelViewMatrix();
         Iterator var41 = order.iterator();
         Intrinsics.checkNotNullExpressionValue(var41, "iterator(...)");
         Iterator var35 = var41;

         while (var35.hasNext()) {
            Object var42 = var35.next();
            Intrinsics.checkNotNullExpressionValue(var42, "next(...)");
            ParticleRenderType type = (ParticleRenderType)var42;
            ArrayList group = (ArrayList)MapsKt.getValue(buckets, type);
            RenderSystem.setShader(GameRenderer::getParticleShader);
            Tesselator tessellator = Tesselator.getInstance();
            type.begin(tessellator.getBuilder(), mc.textureManager);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);

            try {
               if (EliteDiagnostics.isClientEnabled()
                  && (lastDiagnostic == Long.MIN_VALUE || (mc.level != null ? mc.level.getGameTime() : 0L) - lastDiagnostic >= 20L)) {
                  Vec3 point = ((Particle)CollectionsKt.first(group)).getBoundingBox().getCenter();
                  Vector4f clip = new Vector4f((float)(point.x - origin.x), (float)(point.y - origin.y), (float)(point.z - origin.z), 1.0F)
                     .mul((Matrix4fc)RenderSystem.getModelViewMatrix())
                     .mul((Matrix4fc)RenderSystem.getProjectionMatrix());
                  long var43 = mc.level != null ? mc.level.getGameTime() : 0L;
                  Object[] var18 = new Object[24];
                  var18[0] = "type";
                  var18[1] = type.toString();
                  var18[2] = "count";
                  var18[3] = group.size();
                  var18[4] = "position";
                  var18[5] = point;
                  var18[6] = "camera";
                  var18[7] = origin;
                  var18[8] = "clip";
                  Float[] var19 = new Float[]{clip.x, clip.y, clip.z, clip.w};
                  var18[9] = CollectionsKt.listOf(var19);
                  var18[10] = "fog_start";
                  var18[11] = RenderSystem.getShaderFogStart();
                  var18[12] = "fog_end";
                  var18[13] = RenderSystem.getShaderFogEnd();
                  var18[14] = "shader_color";
                  float[] var10005 = RenderSystem.getShaderColor();
                  Intrinsics.checkNotNullExpressionValue(var10005, "getShaderColor(...)");
                  var18[15] = ArraysKt.toList(var10005);
                  var18[16] = "depth_test";
                  var18[17] = GL11.glIsEnabled(2929);
                  var18[18] = "depth_function";
                  var18[19] = GL11.glGetInteger(2932);
                  var18[20] = "cull";
                  var18[21] = GL11.glIsEnabled(2884);
                  var18[22] = "framebuffer";
                  var18[23] = GL11.glGetInteger(36006);
                  EliteDiagnostics.recordClient(var43, "far_effect", "PARTICLE_STATE", var18);
               }

               Iterator var44 = group.iterator();
               Intrinsics.checkNotNullExpressionValue(var44, "iterator(...)");
               Iterator var39 = var44;

               while (var39.hasNext()) {
                  Object var45 = var39.next();
                  Intrinsics.checkNotNullExpressionValue(var45, "next(...)");
                  Particle particle = (Particle)var45;
                  particle.render((VertexConsumer)tessellator.getBuilder(), camera, event.getPartialTick());
               }

               drawnParticles = drawnParticles + group.size();
            } finally {
               type.end(tessellator);
            }
         }
      } finally {
         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
         mc.gameRenderer.lightTexture().turnOffLightLayer();
      }

      if (mc.level != null) {
         long var36 = mc.level.getGameTime();
         if (EliteDiagnostics.isClientEnabled() && Boolean.getBoolean("bvp.diagnostics.scenarios")) {
            UUID session = EliteDiagnostics.clientSessionId();
            if (!Intrinsics.areEqual(captureSession, session)) {
               captureSession = session;
               projectileCaptures = 0;
               particleCaptures = 0;
               lastCaptureNanos = 0L;
            }

            if (System.nanoTime() - lastCaptureNanos >= 150000000L
               && (admitted > 0 && particleCaptures < 3 || admitted == 0 && projectileDraws > 0 && projectileCaptures < 3)) {
               pendingCapture = TuplesKt.to(projectileDraws, admitted);
            }
         }

         if (var36 - lastDiagnostic >= 20L || lastDiagnostic == Long.MIN_VALUE) {
            lastDiagnostic = var36;
            Object[] var38 = new Object[]{
               "projectiles",
               projectileDraws,
               "particles",
               admitted,
               "pending_projectiles",
               frame.getProjectiles().size() - projectileDraws,
               "pending_particles",
               particles.size() - admitted
            };
            EliteDiagnostics.recordClient(var36, "far_effect", "RENDERED", var38);
         }
      }
   }

   @JvmOverloads
   public final void retainParticle(@NotNull Particle particle) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      retainParticle$default(this, particle, false, 2, null);
   }

   private static final void capture$lambda$0(Minecraft $mc, String $filename, Pair $counts, Component it) {
      Intrinsics.checkNotNullParameter($filename, "$filename");
      Intrinsics.checkNotNullParameter($counts, "$counts");
      long var10000 = $mc.level != null ? $mc.level.getGameTime() : 0L;
      Object[] var4 = new Object[]{"filename", $filename, "projectiles", $counts.getFirst(), "particles", $counts.getSecond(), "result", it.getString()};
      EliteDiagnostics.recordClient(var10000, "far_effect", "FRAMEBUFFER_RESULT", var4);
   }

   private static final boolean pruneRetained$lambda$1(Particle it) {
      return !it.isAlive();
   }

   private static final boolean pruneRetained$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean pruneRetained$lambda$3(Particle it) {
      return !it.isAlive();
   }

   private static final boolean pruneRetained$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class Frame {
      @NotNull
      private final List<Entity> projectiles;
      private final boolean particles;

      public Frame(@NotNull List<? extends Entity> projectiles, boolean particles) {
         super();
         Intrinsics.checkNotNullParameter(projectiles, "projectiles");
         this.projectiles = (List<Entity>)(Object)(List<Entity>)(Object)(projectiles);
         this.particles = particles;
      }

      @NotNull
      public final List<Entity> getProjectiles() {
         return this.projectiles;
      }

      public final boolean getParticles() {
         return this.particles;
      }

      public final boolean isEmpty() {
         return this.projectiles.isEmpty() && !this.particles;
      }

      @NotNull
      public final List<Entity> component1() {
         return this.projectiles;
      }

      public final boolean component2() {
         return this.particles;
      }

      @NotNull
      public final FarEffectsClient.Frame copy(@NotNull List<? extends Entity> projectiles, boolean particles) {
         Intrinsics.checkNotNullParameter(projectiles, "projectiles");
         return new FarEffectsClient.Frame(projectiles, particles);
      }

      // $VF: synthetic method
      public static FarEffectsClient.Frame copy$default(FarEffectsClient.Frame var0, List var1, boolean var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.projectiles;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.particles;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Frame(projectiles=" + this.projectiles + ", particles=" + this.particles + ")";
      }

      @Override
      public int hashCode() {
         int result = this.projectiles.hashCode();
         return result * 31 + Boolean.hashCode(this.particles);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarEffectsClient.Frame var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.projectiles, var2.projectiles) ? false : this.particles == var2.particles;
         }
      }
   }
}
