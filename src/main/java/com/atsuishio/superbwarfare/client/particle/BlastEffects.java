package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.ClientTerrainImpact;
import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.config.server.BlastConfig;
import com.atsuishio.superbwarfare.diagnostics.ParticleProbe;
import com.atsuishio.superbwarfare.network.message.receive.FireballMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage;
import com.atsuishio.superbwarfare.tools.blast.BlastModel;
import com.atsuishio.superbwarfare.tools.blast.BlastVisuals;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class BlastEffects {
   @NotNull
   public static final BlastEffects INSTANCE = new BlastEffects();
   private static final int MAX_BLASTS = 64;
   private static final int MAX_QUADS = 40000;
   private static final int MAX_SHOCKWAVES = 16;
   private static final double GRAVITY = 0.04;
   private static final double EJECTA_GRAVITY = 0.04;
   private static final long LOG_INTERVAL_MS = 5000L;
   @Nullable
   private static ShaderInstance shader;
   @NotNull
   private static final ArrayList<BlastEffects.Blast> blasts = new ArrayList<>();
   @NotNull
   private static final ArrayList<BlastEffects.Shockwave> shockwaves = new ArrayList<>();
   @Nullable
   private static ClientLevel trackedLevel;
   private static long lastLogAt;
   private static long effectTicks;
   @NotNull
   private static final BlastEffects.QuadList quads = new BlastEffects.QuadList(40000);
   @NotNull
   private static final float[] FACE_SHADE;
   @NotNull
   private static final float[][] CUBE_NORMALS;
   @NotNull
   private static final float[][][] CUBE_FACES;
   private static final int FULL_BRIGHT = 15728880;

   private BlastEffects() {
   }

   @Nullable
   public static final ShaderInstance getShader() {
      return shader;
   }

   public static final void setShader(@Nullable ShaderInstance value) {
      shader = value;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getShader$annotations() {
   }

   @JvmStatic
   public static final void onFireball(@NotNull FireballMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      INSTANCE.fireball(message, null);
   }

   public final void onTerrainImpact$superbwarfare(@NotNull ClientTerrainImpact impact) {
      Intrinsics.checkNotNullParameter(impact, "impact");
      TntBlast.Plan var10000 = TntBlast.plan(impact.getPayload().getTntKg(), null);
      if (var10000 != null) {
         TntBlast.Plan plan = var10000;
         Vec3 at = impact.getHit().getLocation();
         long seed = impact.getId().getMostSignificantBits() ^ impact.getId().getLeastSignificantBits();
         if (BlastConfig.fireballVisible()) {
            Intrinsics.checkNotNull(at);
            this.fireball(new FireballMessage(at, RangesKt.coerceAtMost((float)plan.getRadii().getFireball(), 64.0F), seed), impact);
         }

         int budget = BlastConfig.shockwaveMaxParticles();
         if (plan.getProducesShockwave() && budget > 0) {
            Intrinsics.checkNotNull(at);
            onShockwave(
               new ShockwaveMessage(
                  at,
                  (float)plan.getRadii().getFireball(),
                  RangesKt.coerceAtMost((float)plan.getRadii().getModerate(), 512.0F),
                  BlastConfig.shockwaveDurationTicks(),
                  RangesKt.coerceAtMost(budget, 4000),
                  ~seed
               )
            );
         }
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private final void fireball(FireballMessage message, ClientTerrainImpact surface) {
      ClientLevel var10000 = this.level();
      if (var10000 != null) {
         ClientLevel level = var10000;
         if (message.valid()) {
            if (blasts.size() >= 64) {
               blasts.remove(0);
            }

            Object var16;

            ParticleStatus var19 = (ParticleStatus)Minecraft.getInstance().options.particles().get();
            double quality = switch (var16 == null ? -1 : BlastEffects.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)var16).ordinal()]) {
               case 1 -> 1.0;
               case 2 -> 0.6;
               default -> 0.35;
            };
            Vec3 p = message.getPosition();
            BlastEffects.Blast blast = new BlastEffects.Blast(level, p.x, p.y, p.z, message.getRadius(), message.getSeed(), effectTicks, quality, surface);
            blasts.add(blast);
            FxLights.flash(p.x, p.y + blast.getRadius() * 0.5, p.z, RangesKt.coerceIn(blast.getRadius() * 7.0, 12.0, 32.0), 15.0, 4.0, 2.0, 1.0F, 0.9F, 0.7F);
            FxLights.flash(
               p.x,
               p.y + blast.getRadius() * 0.5,
               p.z,
               Math.max(10.0, blast.getRadius() * 6.0),
               15.0,
               BlastVisuals.expansionTicks(blast.getKg()) + 12.0,
               1.4,
               1.0F,
               0.55F,
               0.22F
            );
            long clock = System.currentTimeMillis();
            if (clock - lastLogAt >= 5000L) {
               lastLogAt = clock;
               Logger var18 = Mod.LOGGER;
               String var10 = "%.1f";
               Object[] var11 = new Object[]{blast.getKg()};
               String var10002 = String.format(var10, Arrays.copyOf(var11, var11.length));
               Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
               var10 = "%.2f";
               var11 = new Object[]{blast.getRadius()};
               String var10003 = String.format(var10, Arrays.copyOf(var11, var11.length));
               Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
               var10 = "%.1f";
               var11 = new Object[]{BlastVisuals.expansionTicks(blast.getKg())};
               String var10004 = String.format(var10, Arrays.copyOf(var11, var11.length));
               Intrinsics.checkNotNullExpressionValue(var10004, "format(...)");
               var18.info(
                  "TNT blast presented: {} kg, fireball {} m, expansion {} ticks, {} fire / {} smoke / {} chunks{}{}",
                  var10002,
                  var10003,
                  var10004,
                  blast.getFire().length,
                  blast.getSmoke().length,
                  blast.getChunks().size(),
                  blast.getGroundBurst() ? ", ground burst" : "",
                  blast.getMushroom() ? ", mushroom cloud" : ""
               );
            }
         }
      }
   }

   @JvmStatic
   public static final void onShockwave(@NotNull ShockwaveMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      if (INSTANCE.level() != null) {
         if (message.valid()) {
            if (shockwaves.size() >= 16) {
               shockwaves.remove(0);
            }

            Vec3 p = message.getPosition();
            shockwaves.add(
               new BlastEffects.Shockwave(
                  p.x, p.y, p.z, message.getFromRadius(), message.getToRadius(), message.getDurationTicks(), effectTicks, message.getSeed()
               )
            );
            Logger var10000 = Mod.LOGGER;
            String var3 = "%.1f";
            Object[] var4 = new Object[]{message.getFromRadius()};
            String var10002 = String.format(var3, Arrays.copyOf(var4, var4.length));
            Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
            var3 = "%.1f";
            var4 = new Object[]{message.getToRadius()};
            String var10003 = String.format(var3, Arrays.copyOf(var4, var4.length));
            Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
            var10000.info("TNT shockwave presented: {} -> {} m, {} ticks", var10002, var10003, message.getDurationTicks());
         }
      }
   }

   private final ClientLevel level() {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != trackedLevel) {
         trackedLevel = level;
         blasts.clear();
         shockwaves.clear();
      }

      return level;
   }

   @SubscribeEvent
   public final void onClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         ClientLevel var10000 = this.level();
         if (var10000 != null) {
            ClientLevel level = var10000;
            if (!Minecraft.getInstance().isPaused()) {
               effectTicks++;
               long now = effectTicks;
               blasts.removeIf(_a0 -> BlastEffects.onClientTick$lambda$0(level, now, (BlastEffects.Blast)_a0));
               shockwaves.removeIf(_a0 -> BlastEffects.onClientTick$lambda$2(now, (BlastEffects.Shockwave)_a0));
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public final void onRender(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_PARTICLES)) {
         if (!ParticleProbe.hideBlasts) {
            ClientLevel var10000 = this.level();
            if (var10000 != null) {
               ClientLevel level = var10000;
               if (!blasts.isEmpty() || !shockwaves.isEmpty()) {
                  Minecraft mc = Minecraft.getInstance();
                  Camera camera = event.getCamera();
                  Vec3 cam = camera.getPosition();
                  double time = (double)effectTicks + event.getPartialTick();
                  Intrinsics.checkNotNull(mc);
                  PoseStack var10003 = event.getPoseStack();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getPoseStack(...)");
                  this.renderChunks(mc, level, var10003, cam.x, cam.y, cam.z, time, event.getPartialTick());
                  TextureAtlasSprite[] var16 = BlastSprites.INSTANCE.fireballFrames();
                  if (var16 != null) {
                     TextureAtlasSprite[] fire = var16;
                     TextureAtlasSprite[] var17 = BlastSprites.INSTANCE.sootFrames();
                     if (var17 != null) {
                        TextureAtlasSprite[] smoke = var17;
                        TextureAtlasSprite[] var18 = BlastSprites.INSTANCE.glowSprites();
                        if (var18 != null) {
                           TextureAtlasSprite[] glow = var18;
                           BlastEffects.Sprites sprites = new BlastEffects.Sprites(fire, smoke, glow[0], glow[1]);
                           quads.clear();
                           quads.setPuffs(sprites.getPuffs());
                           Iterator var19 = blasts.iterator();
                           Intrinsics.checkNotNullExpressionValue(var19, "iterator(...)");
                           Iterator var12 = var19;

                           while (var12.hasNext()) {
                              var10000 = (ClientLevel)var12.next();
                              Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                              BlastEffects.Blast blast = (BlastEffects.Blast)var10000;
                              blast.emit(quads, sprites, level, time, cam.x, cam.y, cam.z);
                           }

                           Iterator var21 = shockwaves.iterator();
                           Intrinsics.checkNotNullExpressionValue(var21, "iterator(...)");
                           var12 = var21;

                           while (var12.hasNext()) {
                              var10000 = (ClientLevel)var12.next();
                              Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                              BlastEffects.Shockwave wave = (BlastEffects.Shockwave)var10000;
                              wave.emit(quads, sprites, time, cam.x, cam.y, cam.z);
                           }

                           if (quads.getSize() != 0) {
                              PoseStack var10002 = event.getPoseStack();
                              Intrinsics.checkNotNullExpressionValue(var10002, "getPoseStack(...)");
                              Intrinsics.checkNotNull(camera);
                              this.drawQuads(mc, var10002, camera);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final void drawQuads(Minecraft mc, PoseStack poseStack, Camera camera) {
      if (shader != null) {
         ShaderInstance program = shader;
         quads.sortBackToFront();
         Vector3f left = camera.getLeftVector();
         Vector3f up = camera.getUpVector();
         PoseStack modelView = RenderSystem.getModelViewStack();
         modelView.pushPose();
         modelView.mulPoseMatrix(poseStack.last().pose());
         RenderSystem.applyModelViewMatrix();
         mc.gameRenderer.lightTexture().turnOnLightLayer();
         RenderSystem.setShader(() -> BlastEffects.drawQuads$lambda$4(program));
         program.safeGetUniform("GlowBoost").set(FxLights.glowBoost(Minecraft.getInstance().getFrameTime()));
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.depthMask(false);
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         float oldFogStart = RenderSystem.getShaderFogStart();
         float oldFogEnd = RenderSystem.getShaderFogEnd();
         float farRange = this.farRange();
         if (farRange > 0.0F) {
            RenderSystem.setShaderFogStart(Math.max(oldFogStart, farRange));
            RenderSystem.setShaderFogEnd(Math.max(oldFogEnd, farRange + 512.0F));
         }

         BufferBuilder var10000 = Tesselator.getInstance().getBuilder();
         Intrinsics.checkNotNullExpressionValue(var10000, "getBuilder(...)");
         BufferBuilder builder = var10000;
         builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
         quads.write(builder, left.x(), left.y(), left.z(), up.x(), up.y(), up.z());

         try {
            BufferUploader.drawWithShader(builder.end());
         } finally {
            RenderSystem.setShaderFogStart(oldFogStart);
            RenderSystem.setShaderFogEnd(oldFogEnd);
         }

         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         mc.gameRenderer.lightTexture().turnOffLightLayer();
         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
      }
   }

   private final float farRange() {
      BlastEffects var1 = this;

      Object $this$farRange_u24lambda_u245;
      try {
         $this$farRange_u24lambda_u245 = var1;
         int $i$a$_runCatching_BlastEffects$farRange$1 = 0;
         $this$farRange_u24lambda_u245 = (FarVehicleRenderConfig.ENABLED.get() && FarTerrainClient.ready() ? FarTerrainClient.renderRadius() : 0.0F);
      } catch (Throwable var4) {
         $this$farRange_u24lambda_u245 = (ResultKt.createFailure(var4));
      }

      Float var7 = 0.0F;
      return ((Number)((($this$farRange_u24lambda_u245) instanceof kotlin.Result.Failure) ? var7 : $this$farRange_u24lambda_u245)).floatValue();
   }

   private final void renderChunks(Minecraft mc, ClientLevel level, PoseStack poseStack, double cx, double cy, double cz, double time, float partial) {
      var $this$none$iv = blasts;
      int $i$f$none = 0;
      boolean var10000;
      if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
         var10000 = true;
      } else {
         label97: {
            for (Object element$iv : $this$none$iv) {
               BlastEffects.Blast it = (BlastEffects.Blast)element$iv;
               int $i$a$_none_BlastEffects$renderChunks$1 = 0;
               if (!it.getChunks().isEmpty()) {
                  var10000 = false;
                  break label97;
               }
            }

            var10000 = true;
         }
      }

      if (!var10000) {
         $this$none$iv = mc.renderBuffers().bufferSource();
         RenderType type = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
         VertexConsumer consumer = $this$none$iv.getBuffer(type);
         Quaternionf rotation = new Quaternionf();
         Vector3f corner = new Vector3f();
         Vector3f normal = new Vector3f();
         Iterator var50 = blasts.iterator();
         Intrinsics.checkNotNullExpressionValue(var50, "iterator(...)");
         Iterator var19 = var50;

         while (var19.hasNext()) {
            Object var51 = var19.next();
            Intrinsics.checkNotNullExpressionValue(var51, "next(...)");
            BlastEffects.Blast blast = (BlastEffects.Blast)var51;
            TextureAtlasSprite var52 = blast.getChunkSprite();
            if (var52 != null) {
               TextureAtlasSprite sprite = var52;
               Iterator var53 = blast.getChunks().iterator();
               Intrinsics.checkNotNullExpressionValue(var53, "iterator(...)");
               Iterator var22 = var53;

               while (var22.hasNext()) {
                  Object var54 = var22.next();
                  Intrinsics.checkNotNullExpressionValue(var54, "next(...)");
                  BlastEffects.Chunk chunk = (BlastEffects.Chunk)var54;
                  double scale = chunk.scale(time);
                  if (!(scale <= 0.0)) {
                     double x = chunk.getPx() + (chunk.getX() - chunk.getPx()) * partial;
                     double y = chunk.getPy() + (chunk.getY() - chunk.getPy()) * partial;
                     double z = chunk.getPz() + (chunk.getZ() - chunk.getPz()) * partial;
                     double angle = chunk.getAngle() + chunk.getSpin() * partial;
                     rotation.identity().rotateAxis((float)angle, chunk.getAx(), chunk.getAy(), chunk.getAz());
                     int light = LevelRenderer.getLightColor((BlockAndTintGetter)level, BlockPos.containing(x, y + 0.2, z));
                     float half = (float)(chunk.getSize() * scale * 0.5);
                     poseStack.pushPose();
                     poseStack.translate(x - cx, y - cy, z - cz);
                     poseStack.mulPose(rotation);
                     Pose pose = poseStack.last();

                     for (int face = 0; face < 6; face++) {
                        float[] n = CUBE_NORMALS[face];
                        normal.set(n[0], n[1], n[2]);
                        float shade = FACE_SHADE[face];

                        for (int v = 0; v < 4; v++) {
                           float[] c = CUBE_FACES[face][v];
                           corner.set(c[0] * half, c[1] * half, c[2] * half);

                           float u = sprite.getU((chunk.getU0() + switch (v) {
                              case 1, 2 -> chunk.getUvSpan();
                              default -> 0.0;
                           }) * 16.0);
                           float vv = sprite.getV((chunk.getV0() + (v >= 2 ? chunk.getUvSpan() : 0.0)) * 16.0);
                           consumer.vertex(pose.pose(), corner.x, corner.y, corner.z)
                              .color(blast.getChunkRed() * shade, blast.getChunkGreen() * shade, blast.getChunkBlue() * shade, 1.0F)
                              .uv(u, vv)
                              .overlayCoords(OverlayTexture.NO_OVERLAY)
                              .uv2(light)
                              .normal(pose.normal(), normal.x, normal.y, normal.z)
                              .endVertex();
                        }
                     }

                     poseStack.popPose();
                  }
               }
            }
         }

         $this$none$iv.endBatch(type);
      }
   }

   private final double smoothstep(double edge0, double edge1, double x) {
      double t = RangesKt.coerceIn((x - edge0) / (edge1 - edge0), 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   private final void fireColor(double temperature, double intensity, double[] out) {
      double t = RangesKt.coerceIn(temperature, 0.0, 2.0);
      if (t <= 1.0) {
         out[0] = 1.0;
         out[1] = 0.95 - 0.42 * t;
         out[2] = 0.75 - 0.62 * t;
      } else {
         double k = t - 1.0;
         out[0] = 1.0 - 0.45 * k;
         out[1] = 0.53 - 0.41 * k;
         out[2] = 0.13 - 0.1 * k;
      }

      out[0] *= intensity;
      out[1] *= intensity;
      out[2] *= intensity;
   }

   private static final boolean onClientTick$lambda$0(ClientLevel $level, long $now, BlastEffects.Blast it) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(it, "it");
      return !it.tick($level, $now);
   }

   private static final boolean onClientTick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean onClientTick$lambda$2(long $now, BlastEffects.Shockwave it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $now - it.getStart() > it.getDuration() + 1;
   }

   private static final boolean onClientTick$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final ShaderInstance drawQuads$lambda$4(ShaderInstance $program) {
      Intrinsics.checkNotNullParameter($program, "$program");
      return $program;
   }

   static {
      float[] var0 = new float[]{0.8F, 0.8F, 1.0F, 0.55F, 0.9F, 0.9F};
      FACE_SHADE = var0;
      float[][] var3 = new float[6][];
      float[] var1 = new float[]{1.0F, 0.0F, 0.0F};
      var3[0] = var1;
      var1 = new float[]{-1.0F, 0.0F, 0.0F};
      var3[1] = var1;
      var1 = new float[]{0.0F, 1.0F, 0.0F};
      var3[2] = var1;
      var1 = new float[]{0.0F, -1.0F, 0.0F};
      var3[3] = var1;
      var1 = new float[]{0.0F, 0.0F, 1.0F};
      var3[4] = var1;
      var1 = new float[]{0.0F, 0.0F, -1.0F};
      var3[5] = var1;
      CUBE_NORMALS = var3;
      float[][][] var4 = new float[6][][];
      float[][] var10 = new float[4][];
      float[] var2 = new float[]{1.0F, -1.0F, -1.0F};
      var10[0] = var2;
      var2 = new float[]{1.0F, 1.0F, -1.0F};
      var10[1] = var2;
      var2 = new float[]{1.0F, 1.0F, 1.0F};
      var10[2] = var2;
      var2 = new float[]{1.0F, -1.0F, 1.0F};
      var10[3] = var2;
      var4[0] = var10;
      float[][] var11 = new float[4][];
      var2 = new float[]{-1.0F, -1.0F, 1.0F};
      var11[0] = var2;
      var2 = new float[]{-1.0F, 1.0F, 1.0F};
      var11[1] = var2;
      var2 = new float[]{-1.0F, 1.0F, -1.0F};
      var11[2] = var2;
      var2 = new float[]{-1.0F, -1.0F, -1.0F};
      var11[3] = var2;
      var4[1] = var11;
      float[][] var12 = new float[4][];
      var2 = new float[]{-1.0F, 1.0F, -1.0F};
      var12[0] = var2;
      var2 = new float[]{-1.0F, 1.0F, 1.0F};
      var12[1] = var2;
      var2 = new float[]{1.0F, 1.0F, 1.0F};
      var12[2] = var2;
      var2 = new float[]{1.0F, 1.0F, -1.0F};
      var12[3] = var2;
      var4[2] = var12;
      float[][] var13 = new float[4][];
      var2 = new float[]{-1.0F, -1.0F, 1.0F};
      var13[0] = var2;
      var2 = new float[]{-1.0F, -1.0F, -1.0F};
      var13[1] = var2;
      var2 = new float[]{1.0F, -1.0F, -1.0F};
      var13[2] = var2;
      var2 = new float[]{1.0F, -1.0F, 1.0F};
      var13[3] = var2;
      var4[3] = var13;
      float[][] var14 = new float[4][];
      var2 = new float[]{1.0F, -1.0F, 1.0F};
      var14[0] = var2;
      var2 = new float[]{1.0F, 1.0F, 1.0F};
      var14[1] = var2;
      var2 = new float[]{-1.0F, 1.0F, 1.0F};
      var14[2] = var2;
      var2 = new float[]{-1.0F, -1.0F, 1.0F};
      var14[3] = var2;
      var4[4] = var14;
      float[][] var15 = new float[4][];
      var2 = new float[]{-1.0F, -1.0F, -1.0F};
      var15[0] = var2;
      var2 = new float[]{-1.0F, 1.0F, -1.0F};
      var15[1] = var2;
      var2 = new float[]{1.0F, 1.0F, -1.0F};
      var15[2] = var2;
      var2 = new float[]{1.0F, -1.0F, -1.0F};
      var15[3] = var2;
      var4[5] = var15;
      CUBE_FACES = var4;
   }

         public static final class Blast {
      private final double x;
      private final double y;
      private final double z;
      private final long start;
      private final double kg;
      private final double radius;
      private final double scale;
      private final boolean mushroom;
      private final double groundY;
      private final boolean groundBurst;
      @Nullable
      private final BlockState groundState;
      @Nullable
      private final TextureAtlasSprite chunkSprite;
      private float chunkRed;
      private float chunkGreen;
      private float chunkBlue;
      private final double dustR;
      private final double dustG;
      private final double dustB;
      private final int light;
      private final double end;
      @NotNull
      private final double[] fire;
      @NotNull
      private final double[] smoke;
      @NotNull
      private final double[] dust;
      @NotNull
      private final double[] cap;
      @NotNull
      private final double[] stem;
      @NotNull
      private final ArrayList<BlastEffects.Chunk> chunks;
      @NotNull
      private final double[] ejecta;
      @NotNull
      private final double[] color;

      @JvmOverloads
      public Blast(
         @NotNull ClientLevel level,
         double x,
         double y,
         double z,
         double fireballRadius,
         long seed,
         long start,
         double quality,
         @Nullable ClientTerrainImpact contact
      ) {
         super();
         Random random;
         double var67;
         label165: {
            Intrinsics.checkNotNullParameter(level, "level");
            this.x = x;
            this.y = y;
            this.z = z;
            this.start = start;
            this.kg = BlastVisuals.chargeFromFireballRadius(fireballRadius, com.atsuishio.superbwarfare.tools.blast.BlastParameters.Companion.getDEFAULT().getFireballK());
            this.radius = BlastVisuals.visualRadius(fireballRadius);
            this.scale = BlastVisuals.scale(this.kg);
            this.mushroom = BlastVisuals.producesMushroom(this.kg);
            this.chunkRed = 1.0F;
            this.chunkGreen = 1.0F;
            this.chunkBlue = 1.0F;
            this.end = this.start + BlastVisuals.totalTicks(this.kg);
            this.chunks = new ArrayList<>();
            this.color = new double[3];
            random = new Random(seed);
            if (contact != null) {
               BlockHitResult var10000 = contact.getHit();
               if (var10000 != null) {
                  Vec3 var66 = var10000.getLocation();
                  if (var66 != null) {
                     var67 = var66.y;
                     break label165;
                  }
               }
            }

            var67 = Double.NaN;
         }

         double surface = var67;
         BlockState state = contact != null ? contact.getState() : null;
         if (state == null) {
            int scanDepth = (int)(this.radius * 1.2 + 2.0);
            MutableBlockPos cursor = new MutableBlockPos();
            int dy = 0;
            if (dy <= scanDepth) {
               while (true) {
                  cursor.set(this.x, this.y - dy - 0.01, this.z);
                  BlockState candidate = level.getBlockState((BlockPos)cursor);
                  VoxelShape shape = candidate.getCollisionShape((BlockGetter)level, (BlockPos)cursor);
                  if (!candidate.isAir() && !shape.isEmpty()) {
                     surface = cursor.getY() + shape.max(Axis.Y);
                     state = candidate;
                     break;
                  }

                  if (!candidate.getFluidState().isEmpty() || dy == scanDepth) {
                     break;
                  }

                  dy++;
               }
            }
         }

         this.groundY = Double.isNaN(surface) ? this.y : surface;
         this.groundBurst = !Double.isNaN(surface) && this.y - surface <= Math.max(1.0, 0.6 * this.radius);
         this.groundState = this.groundBurst ? state : null;
         BlockPos lightAt = BlockPos.containing(this.x, this.y + 0.5, this.z);
         this.light = contact == null
            ? LevelRenderer.getLightColor((BlockAndTintGetter)level, lightAt)
            : LevelRenderer.getLightColor((BlockAndTintGetter)level, contact.getState(), lightAt);
         Minecraft mc = Minecraft.getInstance();
         BlastEffects.Blast var68 = this;
         TextureAtlasSprite var10001;
         if (this.groundState != null) {
            BlockState var44 = this.groundState;
            int $i$a$_let_BlastEffects$Blast$1 = 0;
            var10001 = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(var44);
            var68 = this;
         } else {
            var10001 = null;
         }

         var68.chunkSprite = var10001;
         if (this.groundState != null) {
            BlockPos var70 = null;
            label136: {
               if (contact != null) {
                  BlockHitResult var69 = contact.getHit();
                  if (var69 != null) {
                     var70 = var69.getBlockPos();
                     if (var70 != null) {
                        break label136;
                     }
                  }
               }

               var70 = BlockPos.containing(this.x, this.groundY - 0.5, this.z);
            }

            BlockPos material = var70;
            int tint = mc.getBlockColors().getColor(this.groundState, (BlockAndTintGetter)level, material, 0);
            if (tint != -1) {
               this.chunkRed = (tint >> 16 & 0xFF) / 255.0F;
               this.chunkGreen = (tint >> 8 & 0xFF) / 255.0F;
               this.chunkBlue = (tint & 0xFF) / 255.0F;
            }

            int map = this.groundState.getMapColor((BlockGetter)level, material).col;
            double mr = (map >> 16 & 0xFF) / 255.0;
            double mg = (map >> 8 & 0xFF) / 255.0;
            double mb = (map & 0xFF) / 255.0;
            this.dustR = 0.55 * mr + 0.24750000000000003;
            this.dustG = 0.55 * mg + 0.225;
            this.dustB = 0.55 * mb + 0.2025;
         } else {
            this.dustR = 0.5;
            this.dustG = 0.47;
            this.dustB = 0.43;
         }

         int nFire = RangesKt.coerceAtLeast((int)(BlastVisuals.firePuffCount(this.radius) * quality), 6);
         this.fire = new double[nFire * 8];

         for (int i = 0; i < nFire; i++) {
            int o = i * 8;
            Triple var50 = this.ballPoint(random, this.groundBurst);
            double ox = ((Number)var50.component1()).doubleValue();
            double oy = ((Number)var50.component2()).doubleValue();
            double oz = ((Number)var50.component3()).doubleValue();
            double reach = 0.25 + 0.75 * Math.cbrt(random.nextDouble());
            this.fire[o] = ox * reach;
            this.fire[o + 1] = oy * reach;
            this.fire[o + 2] = oz * reach;
            this.fire[o + 3] = 0.42 + 0.28 * random.nextDouble();
            this.fire[o + 4] = random.nextDouble() * 0.35 * BlastVisuals.expansionTicks(this.kg);
            this.fire[o + 5] = random.nextDouble() * 2 * Math.PI;
            this.fire[o + 6] = (random.nextDouble() - 0.5) * 0.08;
            this.fire[o + 7] = random.nextInt(8);
         }

         int nSmoke = RangesKt.coerceAtLeast((int)(BlastVisuals.smokePuffCount(this.radius) * quality), 6);
         this.smoke = new double[nSmoke * 8];

         for (int i = 0; i < nSmoke; i++) {
            int o = i * 8;
            Triple var55 = this.ballPoint(random, this.groundBurst);
            double ox = ((Number)var55.component1()).doubleValue();
            double oy = ((Number)var55.component2()).doubleValue();
            double oz = ((Number)var55.component3()).doubleValue();
            double reach = 0.55 * Math.cbrt(random.nextDouble());
            this.smoke[o] = ox * reach;
            this.smoke[o + 1] = Math.abs(oy) * reach * (this.groundBurst ? 1.0 : 0.8);
            this.smoke[o + 2] = oz * reach;
            this.smoke[o + 3] = 0.5 + 0.35 * random.nextDouble();
            this.smoke[o + 4] = BlastVisuals.expansionTicks(this.kg) + random.nextDouble() * BlastVisuals.fireHoldTicks(this.kg) * 1.5;
            this.smoke[o + 5] = random.nextDouble() * 2 * Math.PI;
            this.smoke[o + 6] = 0.7 + 0.6 * random.nextDouble();
            this.smoke[o + 7] = random.nextInt(6);
         }

         int nDust = this.groundBurst ? RangesKt.coerceAtLeast((int)(BlastVisuals.dustPuffCount(this.radius) * quality), 6) : 0;
         this.dust = new double[nDust * 4];

         for (int i = 0; i < nDust; i++) {
            int o = i * 4;
            this.dust[o] = (Math.PI * 2) * (i + random.nextDouble() * 0.6) / nDust;
            this.dust[o + 1] = 0.8 + 0.5 * random.nextDouble();
            this.dust[o + 2] = random.nextDouble() * 2 * Math.PI;
            this.dust[o + 3] = random.nextInt(6);
         }

         if (this.mushroom) {
            int nCap = RangesKt.coerceAtLeast((int)(Math.min(120.0, 40.0 + 3.0 * this.scale) * quality), 24);
            this.cap = new double[nCap * 5];

            for (int i = 0; i < nCap; i++) {
               int o = i * 5;
               this.cap[o] = (Math.PI * 2) * random.nextDouble();
               this.cap[o + 1] = (Math.PI * 2) * random.nextDouble();
               this.cap[o + 2] = i % 5 == 0 ? 0.45 : 1.0;
               this.cap[o + 3] = random.nextDouble() * 2 * Math.PI;
               this.cap[o + 4] = random.nextInt(6);
            }

            int nStem = RangesKt.coerceAtLeast((int)(Math.min(70.0, 20.0 + 2.0 * this.scale) * quality), 12);
            this.stem = new double[nStem * 4];

            for (int i = 0; i < nStem; i++) {
               int o = i * 4;
               this.stem[o] = (i + random.nextDouble()) / nStem;
               this.stem[o + 1] = (Math.PI * 2) * random.nextDouble();
               this.stem[o + 2] = random.nextDouble() * 2 * Math.PI;
               this.stem[o + 3] = random.nextInt(6);
            }
         } else {
            this.cap = new double[0];
            this.stem = new double[0];
         }

         int nEjecta = this.groundState != null ? RangesKt.coerceIn((int)(BlastVisuals.chunkCount(this.kg) / 3.0 * Math.max(0.5, quality)), 5, 16) : 0;
         this.ejecta = new double[nEjecta * 6];

         for (int i = 0; i < nEjecta; i++) {
            int o = i * 6;
            this.ejecta[o] = (Math.PI * 2) * (i + random.nextDouble() * 0.7) / nEjecta;
            this.ejecta[o + 1] = Math.toRadians(55.0 + 30.0 * random.nextDouble());
            this.ejecta[o + 2] = BlastVisuals.chunkSpeed(this.kg) / 20.0 * (0.6 + 0.6 * random.nextDouble());
            this.ejecta[o + 3] = this.radius * (0.18 + 0.14 * random.nextDouble());
            this.ejecta[o + 4] = random.nextDouble() * 2 * Math.PI;
            this.ejecta[o + 5] = random.nextInt(6);
         }
      }

      // $VF: synthetic method
      public Blast(
         ClientLevel var1,
         double var2,
         double var4,
         double var6,
         double var8,
         long var10,
         long var12,
         double var14,
         ClientTerrainImpact var16,
         int var17,
         DefaultConstructorMarker var18
      ) {
      this(var1, var2, var4, var6, var8, var10, var12, var14, ((var17 & 256) != 0 ? (null) : var16));
   }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getZ() {
         return this.z;
      }

      public final long getStart() {
         return this.start;
      }

      public final double getKg() {
         return this.kg;
      }

      public final double getRadius() {
         return this.radius;
      }

      public final boolean getMushroom() {
         return this.mushroom;
      }

      public final double getGroundY() {
         return this.groundY;
      }

      public final boolean getGroundBurst() {
         return this.groundBurst;
      }

      @Nullable
      public final TextureAtlasSprite getChunkSprite() {
         return this.chunkSprite;
      }

      public final float getChunkRed() {
         return this.chunkRed;
      }

      public final void setChunkRed(float var1) {
         this.chunkRed = var1;
      }

      public final float getChunkGreen() {
         return this.chunkGreen;
      }

      public final void setChunkGreen(float var1) {
         this.chunkGreen = var1;
      }

      public final float getChunkBlue() {
         return this.chunkBlue;
      }

      public final void setChunkBlue(float var1) {
         this.chunkBlue = var1;
      }

      @NotNull
      public final double[] getFire() {
         return this.fire;
      }

      @NotNull
      public final double[] getSmoke() {
         return this.smoke;
      }

      @NotNull
      public final ArrayList<BlastEffects.Chunk> getChunks() {
         return this.chunks;
      }

      private final Triple<Double, Double, Double> ballPoint(Random random, boolean upper) {
         double px;
         double py;
         double pz;
         double d;
         do {
            px = random.nextDouble() * 2 - 1;
            py = random.nextDouble() * 2 - 1;
            pz = random.nextDouble() * 2 - 1;
            d = px * px + py * py + pz * pz;
         } while (d > 1.0 || d < 1.0E-6);

         double n = Math.sqrt(d);
         return new Triple(px / n, upper ? Math.abs(py) / n : py / n, pz / n);
      }

      public final boolean tick(@NotNull ClientLevel level, long now) {
         Intrinsics.checkNotNullParameter(level, "level");
         MutableBlockPos cursor = new MutableBlockPos();
         Iterator var10000 = this.chunks.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var5 = var10000;

         while (var5.hasNext()) {
            var10000 = (Iterator)var5.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            BlastEffects.Chunk chunk = (BlastEffects.Chunk)var10000;
            chunk.setPx(chunk.getX());
            chunk.setPy(chunk.getY());
            chunk.setPz(chunk.getZ());
            if (chunk.getLandedAt() >= 0.0) {
               chunk.setSpin(0.0);
            } else {
               chunk.setAngle(chunk.getAngle() + chunk.getSpin());
               chunk.setVy(chunk.getVy() - 0.04);
               chunk.setVx(chunk.getVx() * 0.985);
               chunk.setVy(chunk.getVy() * 0.985);
               chunk.setVz(chunk.getVz() * 0.985);
               double nx = chunk.getX() + chunk.getVx();
               double ny = chunk.getY() + chunk.getVy();
               double nz = chunk.getZ() + chunk.getVz();
               cursor.set(nx, ny - chunk.getSize() * 0.4, nz);
               BlockState state = level.getBlockState((BlockPos)cursor);
               VoxelShape shape = state.getCollisionShape((BlockGetter)level, (BlockPos)cursor);
               if (chunk.getVy() < 0.0 && !shape.isEmpty()) {
                  chunk.setX(nx);
                  chunk.setZ(nz);
                  chunk.setY(cursor.getY() + shape.max(Axis.Y) + chunk.getSize() * 0.4);
                  chunk.setLandedAt(now);
               } else if (now - this.start > 200L) {
                  chunk.setLandedAt(now);
               } else {
                  chunk.setX(nx);
                  chunk.setY(ny);
                  chunk.setZ(nz);
               }
            }
         }

         return now <= this.end;
      }

      public final void emit(
         @NotNull BlastEffects.QuadList out, @NotNull BlastEffects.Sprites sprites, @NotNull ClientLevel level, double time, double cx, double cy, double cz
      ) {
         Intrinsics.checkNotNullParameter(out, "out");
         Intrinsics.checkNotNullParameter(sprites, "sprites");
         Intrinsics.checkNotNullParameter(level, "level");
         double age = time - this.start;
         if (!(age < 0.0)) {
            double ox = this.x - cx;
            double oy = this.y - cy;
            double oz = this.z - cz;
            double expansion = BlastVisuals.expansionTicks(this.kg);
            double hold = BlastVisuals.fireHoldTicks(this.kg);
            double fade = BlastVisuals.fireFadeTicks(this.kg);
            double flash = BlastVisuals.flashTicks(this.kg);
            double fireRadius = this.radius;
            if (age < flash) {
               double k = 1.0 - age / flash;
               out.add(ox, oy + 0.1 * this.radius, oz, fireRadius * 2.4 * (0.7 + 0.3 * k), 0.0, 1.6 * k, 1.45 * k, 1.1 * k, 0.0, sprites.getFlash(), 15728880);
            }

            double fireEnd = expansion + hold + fade;
            if (age < fireEnd + 2) {
               double burn = RangesKt.coerceIn((age - expansion - hold) / fade, 0.0, 1.0);
               double intensity = age < expansion + hold ? 1.0 : Math.pow(1.0 - burn, 1.3);
               double temperature = age < expansion ? 0.35 * age / expansion : (age < expansion + hold ? 0.35 + 0.65 * (age - expansion) / hold : 1.0 + burn);
               double rise = age > expansion ? 0.05 * this.radius * (age - expansion) / 20.0 * (1.0 + this.scale * 0.1) : 0.0;
               int count = this.fire.length / 8;

               for (int i = 0; i < count; i++) {
                  int o = i * 8;
                  double e = BlastVisuals.expansionAt(age - this.fire[o + 4], this.kg);
                  if (!(e <= 0.0)) {
                     double grow = 0.35 + 0.65 * e;
                     double px = ox + this.fire[o] * fireRadius * e;
                     double py = oy + this.fire[o + 1] * fireRadius * e + rise * (0.6 + 0.4 * this.fire[o + 1]);
                     double pz = oz + this.fire[o + 2] * fireRadius * e;
                     double half = this.fire[o + 3] * fireRadius * grow * (1.0 + 0.3 * burn);
                     BlastEffects.INSTANCE.fireColor(temperature + 0.25 * (1.0 - Math.abs(this.fire[o + 1])) * burn, 1.15 * intensity, this.color);
                     double cover = 0.35 * intensity * (1.0 - burn);
                     int frame = (int)(this.fire[o + 7] + burn * 3) % 8;
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        this.fire[o + 5] + this.fire[o + 6] * age,
                        this.color[0],
                        this.color[1],
                        this.color[2],
                        cover,
                        sprites.getFire()[frame],
                        15728880
                     );
                  }
               }
            }

            double smokeLife = BlastVisuals.smokeTicks(this.kg);
            BlastEffects.Blast $this$emit_u24lambda_u241 = this;
            int $i$a$_run_BlastEffects$Blast$emit$1 = 0;
            int count = $this$emit_u24lambda_u241.smoke.length / 8;

            for (int ix = 0; ix < count; ix++) {
               int o = ix * 8;
               double t = age - $this$emit_u24lambda_u241.smoke[o + 4];
               if (!(t <= 0.0) && !(t >= smokeLife)) {
                  double p = t / smokeLife;
                  double fadeIn = BlastEffects.INSTANCE.smoothstep(0.0, 12.0, t);
                  double fadeOut = 1.0 - BlastEffects.INSTANCE.smoothstep(0.35, 1.0, p);
                  double alpha = 0.6 * fadeIn * fadeOut;
                  if (!(alpha <= 0.01)) {
                     double seconds = t / 20.0;
                     double riseSpeed = (0.35 + 0.06 * $this$emit_u24lambda_u241.radius) * $this$emit_u24lambda_u241.smoke[o + 6];
                     double drift = 1.0 + 0.35 * (1.0 - Math.exp(-seconds / 3.0));
                     double px = ox + $this$emit_u24lambda_u241.smoke[o] * $this$emit_u24lambda_u241.radius * drift;
                     double py = oy + $this$emit_u24lambda_u241.smoke[o + 1] * $this$emit_u24lambda_u241.radius + riseSpeed * seconds * (1.0 - 0.4 * p);
                     double pz = oz + $this$emit_u24lambda_u241.smoke[o + 2] * $this$emit_u24lambda_u241.radius * drift;
                     double half = $this$emit_u24lambda_u241.smoke[o + 3] * $this$emit_u24lambda_u241.radius * (0.9 + 0.9 * (1.0 - Math.exp(-seconds / 4.0)));
                     double grey = 0.52 + 0.14 * p;
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        $this$emit_u24lambda_u241.smoke[o + 5] + 0.02 * seconds,
                        grey * alpha,
                        grey * 0.95 * alpha,
                        grey * 0.9 * alpha,
                        alpha,
                        sprites.getSmoke()[(int)$this$emit_u24lambda_u241.smoke[o + 7]],
                        $this$emit_u24lambda_u241.light
                     );
                  }
               }
            }

            if (this.ejecta.length != 0) {
               int countx = this.ejecta.length / 6;

               for (int ixx = 0; ixx < countx; ixx++) {
                  $i$a$_run_BlastEffects$Blast$emit$1 = ixx * 6;
                  double v = this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 2];
                  double vy = v * Math.sin(this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 1]);
                  double vh = v * Math.cos(this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 1]);
                  double flight = 2.0 * vy / 0.04;
                  double t = RangesKt.coerceAtMost(age, flight * 1.15);
                  if (!(age > flight * 1.6)) {
                     double h = RangesKt.coerceAtLeast(vy * t - 0.02 * t * t, 0.0);
                     double px = ox + Math.cos(this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1]) * (vh * t + this.radius * 0.2);
                     double pz = oz + Math.sin(this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1]) * (vh * t + this.radius * 0.2);
                     double py = this.groundY - cy + h + this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 3] * 0.5;
                     double p = RangesKt.coerceIn(age / (flight * 1.6), 0.0, 1.0);
                     double alpha = 0.7 * BlastEffects.INSTANCE.smoothstep(0.0, 0.05, p) * (1.0 - BlastEffects.INSTANCE.smoothstep(0.55, 1.0, p));
                     double half = this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 3] * (0.6 + 0.8 * p);
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 4],
                        this.dustR * 0.8 * alpha,
                        this.dustG * 0.8 * alpha,
                        this.dustB * 0.8 * alpha,
                        alpha,
                        sprites.getSmoke()[(int)this.ejecta[$i$a$_run_BlastEffects$Blast$emit$1 + 5]],
                        this.light
                     );
                  }
               }
            }

            if (this.dust.length != 0) {
               double life = BlastVisuals.dustTicks(this.kg);
               if (age < life) {
                  double p = age / life;
                  double outward = 1.0 - Math.pow(1.0 - BlastEffects.INSTANCE.smoothstep(0.0, 0.35, p), 2.0);
                  double alpha = 0.55 * BlastEffects.INSTANCE.smoothstep(0.0, 0.04, p) * (1.0 - BlastEffects.INSTANCE.smoothstep(0.45, 1.0, p));
                  int countx = this.dust.length / 4;

                  for (int ixxx = 0; ixxx < countx; ixxx++) {
                     int o = ixxx * 4;
                     double reach = this.radius * (0.6 + 1.8 * outward) * this.dust[o + 1];
                     double px = ox + Math.cos(this.dust[o]) * reach;
                     double pz = oz + Math.sin(this.dust[o]) * reach;
                     double py = this.groundY - cy + this.radius * 0.25 * (0.6 + outward);
                     double half = this.radius * (0.35 + 0.5 * outward);
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        this.dust[o + 2],
                        this.dustR * alpha,
                        this.dustG * alpha,
                        this.dustB * alpha,
                        alpha,
                        sprites.getSmoke()[(int)this.dust[o + 3]],
                        this.light
                     );
                  }
               }
            }

            if (this.mushroom && age > expansion) {
               double t = age - expansion;
               double life = BlastVisuals.mushroomTicks(this.kg);
               if (t < life) {
                  double rise = BlastVisuals.mushroomRiseAt(t, this.kg);
                  double fadeOut = 1.0 - BlastEffects.INSTANCE.smoothstep(0.65, 1.0, t / life);
                  double fadeIn = BlastEffects.INSTANCE.smoothstep(0.0, 6.0, t);
                  double capHeight = this.radius * (0.6 + 5.0 * rise);
                  double major = this.radius * (0.8 + 0.8 * rise);
                  double minor = this.radius * 0.55 * (1.0 + 0.45 * rise);
                  double roll = t / 20.0 * 0.6;
                  double glow = 1.0 - BlastEffects.INSTANCE.smoothstep(0.0, 40.0 + 2.0 * this.scale, t);
                  int countx = this.cap.length / 5;
                  double baseY = this.groundY - cy;

                  for (int ixxx = 0; ixxx < countx; ixxx++) {
                     int o = ixxx * 5;
                     double phi = this.cap[o];
                     double theta = this.cap[o + 1] + roll;
                     double ring = major * this.cap[o + 2] + minor * Math.cos(theta);
                     double px = ox + Math.cos(phi) * ring;
                     double pz = oz + Math.sin(phi) * ring;
                     double py = baseY + capHeight + minor * Math.sin(theta);
                     double half = minor * (0.8 + 0.25 * this.cap[o + 2]);
                     double top = 0.5 + 0.5 * Math.sin(theta);
                     double alpha = 0.8 * fadeIn * fadeOut;
                     double grey = (0.42 + 0.18 * top) * alpha;
                     BlastEffects.INSTANCE.fireColor(1.0 + (1.0 - glow), glow * 0.9, this.color);
                     out.add(
                        px,
                        py,
                        pz,
                        half,
                        this.cap[o + 3] + 0.01 * t,
                        grey + this.color[0] * 0.6,
                        grey * 0.93 + this.color[1] * 0.6,
                        grey * 0.86 + this.color[2] * 0.6,
                        alpha,
                        sprites.getSmoke()[(int)this.cap[o + 4]],
                        this.light
                     );
                  }

                  double stemTop = capHeight - minor * 0.4;
                  int stemCount = this.stem.length / 4;

                  for (int ixxx = 0; ixxx < stemCount; ixxx++) {
                     int o = ixxx * 4;
                     double f = this.stem[o];
                     double h = stemTop * f * RangesKt.coerceAtLeast(rise, 0.15);
                     double width = this.radius * (0.3 + 0.4 * (1.0 - f) * (1.0 - f));
                     double a = this.stem[o + 1] + t / 20.0 * 0.25;
                     double px = ox + Math.cos(a) * width * 0.6;
                     double pz = oz + Math.sin(a) * width * 0.6;
                     double alpha = 0.7 * fadeIn * fadeOut * BlastEffects.INSTANCE.smoothstep(0.0, 0.08, f + 0.05);
                     double tone = alpha * (0.85 + 0.15 * f);
                     out.add(
                        px,
                        baseY + h,
                        pz,
                        width,
                        this.stem[o + 2],
                        this.dustR * tone * 0.75,
                        this.dustG * tone * 0.75,
                        this.dustB * tone * 0.75,
                        alpha,
                        sprites.getSmoke()[(int)this.stem[o + 3]],
                        this.light
                     );
                  }
               }
            }
         }
      }

      @JvmOverloads
      public Blast(@NotNull ClientLevel level, double x, double y, double z, double fireballRadius, long seed, long start, double quality) {
         this(level, x, y, z, fireballRadius, seed, start, quality, null, 256, null);
         Intrinsics.checkNotNullParameter(level, "level");
      }
   }

      public static final class Chunk {
      private double x;
      private double y;
      private double z;
      private double vx;
      private double vy;
      private double vz;
      private final double size;
      private final float ax;
      private final float ay;
      private final float az;
      private double spin;
      private final double u0;
      private final double v0;
      private final double uvSpan;
      private double px;
      private double py;
      private double pz;
      private double angle;
      private double landedAt;
      private double restTicks;

      public Chunk(
         double x,
         double y,
         double z,
         double vx,
         double vy,
         double vz,
         double size,
         float ax,
         float ay,
         float az,
         double spin,
         double u0,
         double v0,
         double uvSpan
      ) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.vx = vx;
         this.vy = vy;
         this.vz = vz;
         this.size = size;
         this.ax = ax;
         this.ay = ay;
         this.az = az;
         this.spin = spin;
         this.u0 = u0;
         this.v0 = v0;
         this.uvSpan = uvSpan;
         this.px = this.x;
         this.py = this.y;
         this.pz = this.z;
         this.landedAt = -1.0;
         this.restTicks = 60.0;
      }

      public final double getX() {
         return this.x;
      }

      public final void setX(double var1) {
         this.x = var1;
      }

      public final double getY() {
         return this.y;
      }

      public final void setY(double var1) {
         this.y = var1;
      }

      public final double getZ() {
         return this.z;
      }

      public final void setZ(double var1) {
         this.z = var1;
      }

      public final double getVx() {
         return this.vx;
      }

      public final void setVx(double var1) {
         this.vx = var1;
      }

      public final double getVy() {
         return this.vy;
      }

      public final void setVy(double var1) {
         this.vy = var1;
      }

      public final double getVz() {
         return this.vz;
      }

      public final void setVz(double var1) {
         this.vz = var1;
      }

      public final double getSize() {
         return this.size;
      }

      public final float getAx() {
         return this.ax;
      }

      public final float getAy() {
         return this.ay;
      }

      public final float getAz() {
         return this.az;
      }

      public final double getSpin() {
         return this.spin;
      }

      public final void setSpin(double var1) {
         this.spin = var1;
      }

      public final double getU0() {
         return this.u0;
      }

      public final double getV0() {
         return this.v0;
      }

      public final double getUvSpan() {
         return this.uvSpan;
      }

      public final double getPx() {
         return this.px;
      }

      public final void setPx(double var1) {
         this.px = var1;
      }

      public final double getPy() {
         return this.py;
      }

      public final void setPy(double var1) {
         this.py = var1;
      }

      public final double getPz() {
         return this.pz;
      }

      public final void setPz(double var1) {
         this.pz = var1;
      }

      public final double getAngle() {
         return this.angle;
      }

      public final void setAngle(double var1) {
         this.angle = var1;
      }

      public final double getLandedAt() {
         return this.landedAt;
      }

      public final void setLandedAt(double var1) {
         this.landedAt = var1;
      }

      public final double getRestTicks() {
         return this.restTicks;
      }

      public final void setRestTicks(double var1) {
         this.restTicks = var1;
      }

      public final double scale(double time) {
         if (this.landedAt < 0.0) {
            return 1.0;
         } else {
            double since = time - this.landedAt;
            return since < this.restTicks ? 1.0 : RangesKt.coerceIn(1.0 - (since - this.restTicks) / 20.0, 0.0, 1.0);
         }
      }
   }

      public static final class QuadList {
      @NotNull
      public static final BlastEffects.QuadList.Companion Companion = new BlastEffects.QuadList.Companion(null);
      private final int capacity;
      @NotNull
      private final double[] data;
      @NotNull
      private final int[] lights;
      @NotNull
      private int[] order;
      @NotNull
      private final double[] depth;
      private int size;
      @NotNull
      private Set<? extends TextureAtlasSprite> puffs;
      @Nullable
      private TextureAtlasSprite lastSprite;
      private boolean lastPuff;
      @NotNull
      private long[] keys;
      private static final int STRIDE = 13;

      public QuadList(int capacity) {
         this.capacity = capacity;
         this.data = new double[this.capacity * 13];
         this.lights = new int[this.capacity];
         this.order = new int[this.capacity];
         this.depth = new double[this.capacity];
         this.puffs = SetsKt.emptySet();
         this.keys = new long[0];
      }

      public final int getSize() {
         return this.size;
      }

      @NotNull
      public final Set<TextureAtlasSprite> getPuffs() {
         return (Set<TextureAtlasSprite>)(Object)((Set<TextureAtlasSprite>)(Object)(this.puffs));
      }

      public final void setPuffs(@NotNull Set<? extends TextureAtlasSprite> value) {
         Intrinsics.checkNotNullParameter(value, "value");
         this.puffs = value;
         this.lastSprite = null;
      }

      public final void clear() {
         this.size = 0;
         this.lastSprite = null;
      }

      public final void add(
         double x, double y, double z, double half, double roll, double r, double g, double b, double cover, @NotNull TextureAtlasSprite sprite, int light
      ) {
         Intrinsics.checkNotNullParameter(sprite, "sprite");
         if (this.size < this.capacity && !(half <= 0.0)) {
            double a = RangesKt.coerceIn(cover, 0.0, 1.0);
            if (!(r + g + b + a < 0.004)) {
               int o = this.size * 13;
               this.data[o] = x;
               this.data[o + 1] = y;
               this.data[o + 2] = z;
               this.data[o + 4] = roll;
               if (sprite != this.lastSprite) {
                  this.lastSprite = sprite;
                  this.lastPuff = this.puffs.contains(sprite);
               }

               this.data[o + 3] = this.lastPuff ? half * 1.35 : half;
               this.data[o + 5] = Math.max(0.0, r);
               this.data[o + 6] = Math.max(0.0, g);
               this.data[o + 7] = Math.max(0.0, b);
               this.data[o + 8] = a;
               this.data[o + 9] = sprite.getU0();
               this.data[o + 10] = sprite.getU1();
               this.data[o + 11] = sprite.getV0();
               this.data[o + 12] = sprite.getV1();
               this.depth[this.size] = x * x + y * y + z * z;
               this.lights[this.size] = light;
               int var24 = this.size++;
            }
         }
      }

      public final void sortBackToFront() {
         if (this.order.length < this.size) {
            this.order = new int[this.capacity];
         }

         if (this.keys.length < this.size) {
            this.keys = new long[this.capacity];
         }

         int i = 0;

         for (int var2 = this.size; i < var2; i++) {
            long bits = Float.floatToRawIntBits((float)this.depth[i]) & 2147483647L;
            this.keys[i] = 2147483647L - bits << 32 | i;
         }

         Arrays.sort(this.keys, 0, this.size);
         i = 0;

         for (int var6 = this.size; i < var6; i++) {
            this.order[i] = (int)(this.keys[i] & 4294967295L);
         }
      }

      public final void write(@NotNull BufferBuilder builder, double lx, double ly, double lz, double ux, double uy, double uz) {
         Intrinsics.checkNotNullParameter(builder, "builder");
         int i = 0;

         for (int var15 = this.size; i < var15; i++) {
            int q = this.order[i];
            int o = q * 13;
            double x = this.data[o];
            double y = this.data[o + 1];
            double z = this.data[o + 2];
            double h = this.data[o + 3];
            double c = Math.cos(this.data[o + 4]) * h;
            double s = Math.sin(this.data[o + 4]) * h;
            double ax = lx * c + ux * s;
            double ay = ly * c + uy * s;
            double az = lz * c + uz * s;
            double bx = ux * c - lx * s;
            double by = uy * c - ly * s;
            double bz = uz * c - lz * s;
            float r = RangesKt.coerceAtMost((float)this.data[o + 5], 4.0F);
            float g = RangesKt.coerceAtMost((float)this.data[o + 6], 4.0F);
            float bl = RangesKt.coerceAtMost((float)this.data[o + 7], 4.0F);
            float a = (float)this.data[o + 8];
            float u0 = (float)this.data[o + 9];
            float u1 = (float)this.data[o + 10];
            float v0 = (float)this.data[o + 11];
            float v1 = (float)this.data[o + 12];
            int light = this.lights[q];
            builder.vertex(x - ax - bx, y - ay - by, z - az - bz)
               .uv(u1, v1)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex();
            builder.vertex(x - ax + bx, y - ay + by, z - az + bz)
               .uv(u1, v0)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex();
            builder.vertex(x + ax + bx, y + ay + by, z + az + bz)
               .uv(u0, v0)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex();
            builder.vertex(x + ax - bx, y + ay - by, z + az - bz)
               .uv(u0, v1)
               .color(RangesKt.coerceAtMost(r, 1.0F), RangesKt.coerceAtMost(g, 1.0F), RangesKt.coerceAtMost(bl, 1.0F), a)
               .uv2(light)
               .endVertex();
         }
      }

            public static final class Companion {
         private Companion() {
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Shockwave {
      private final double x;
      private final double y;
      private final double z;
      private final double from;
      private final double to;
      private final int duration;
      private final long start;
      private final double phase;

      public Shockwave(double x, double y, double z, double from, double to, int duration, long start, long seed) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.from = from;
         this.to = to;
         this.duration = duration;
         this.start = start;
         this.phase = new Random(seed).nextDouble() * 2 * Math.PI;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getZ() {
         return this.z;
      }

      public final double getFrom() {
         return this.from;
      }

      public final double getTo() {
         return this.to;
      }

      public final int getDuration() {
         return this.duration;
      }

      public final long getStart() {
         return this.start;
      }

      public final void emit(@NotNull BlastEffects.QuadList out, @NotNull BlastEffects.Sprites sprites, double time, double cx, double cy, double cz) {
         Intrinsics.checkNotNullParameter(out, "out");
         Intrinsics.checkNotNullParameter(sprites, "sprites");
         double age = time - this.start;
         if (!(age < 0.0) && !(age > this.duration)) {
            double p = age / this.duration;
            double r = BlastModel.shockwaveRadiusAt(p, this.from, this.to);
            double alpha = 0.22 * Math.pow(1.0 - p, 1.4);
            int segments = 40;

            for (int ring = 0; ring < 5; ring++) {
               double elevation = ring * (Math.PI / 2) / 5.0;
               double rr = r * Math.cos(elevation);
               double yy = r * Math.sin(elevation);
               int n = Math.max(6, (int)(segments * Math.cos(elevation)));

               for (int i = 0; i < n; i++) {
                  double a = this.phase + (Math.PI * 2) * i / n;
                  out.add(
                     this.x - cx + Math.cos(a) * rr,
                     this.y - cy + yy,
                     this.z - cz + Math.sin(a) * rr,
                     r * 0.22,
                     a,
                     0.8 * alpha,
                     0.8 * alpha,
                     0.82 * alpha,
                     alpha * 0.9,
                     sprites.getSmoke()[i % sprites.getSmoke().length],
                     15728880
                  );
               }
            }

            double dustAlpha = 0.45 * Math.pow(1.0 - p, 1.2);

            for (int i = 0; i < segments; i++) {
               double a = this.phase + (Math.PI * 2) * (i + 0.5) / segments;
               out.add(
                  this.x - cx + Math.cos(a) * r,
                  this.y - cy + r * 0.04,
                  this.z - cz + Math.sin(a) * r,
                  r * 0.12,
                  a,
                  0.45 * dustAlpha,
                  0.41 * dustAlpha,
                  0.37 * dustAlpha,
                  dustAlpha,
                  sprites.getSmoke()[i % sprites.getSmoke().length],
                  15728880
               );
            }
         }
      }
   }

         public static final class Sprites {
      @NotNull
      private final TextureAtlasSprite[] fire;
      @NotNull
      private final TextureAtlasSprite[] smoke;
      @NotNull
      private final TextureAtlasSprite flash;
      @NotNull
      private final TextureAtlasSprite ring;
      @NotNull
      private final Set<TextureAtlasSprite> puffs;

      public Sprites(
         @NotNull TextureAtlasSprite[] fire, @NotNull TextureAtlasSprite[] smoke, @NotNull TextureAtlasSprite flash, @NotNull TextureAtlasSprite ring
      ) {
         super();
         Intrinsics.checkNotNullParameter(fire, "fire");
         Intrinsics.checkNotNullParameter(smoke, "smoke");
         Intrinsics.checkNotNullParameter(flash, "flash");
         Intrinsics.checkNotNullParameter(ring, "ring");
         this.fire = fire;
         this.smoke = smoke;
         this.flash = flash;
         this.ring = ring;
         Set var5 = Collections.newSetFromMap(new IdentityHashMap());
         int $i$a$_also_BlastEffects$Sprites$puffs$1 = 0;
         Intrinsics.checkNotNull(var5);
         CollectionsKt.addAll(var5, this.fire);
         CollectionsKt.addAll(var5, this.smoke);
         Intrinsics.checkNotNullExpressionValue(var5, "also(...)");
         this.puffs = var5;
      }

      @NotNull
      public final TextureAtlasSprite[] getFire() {
         return this.fire;
      }

      @NotNull
      public final TextureAtlasSprite[] getSmoke() {
         return this.smoke;
      }

      @NotNull
      public final TextureAtlasSprite getFlash() {
         return this.flash;
      }

      @NotNull
      public final TextureAtlasSprite getRing() {
         return this.ring;
      }

      @NotNull
      public final Set<TextureAtlasSprite> getPuffs() {
         return this.puffs;
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ParticleStatus.values().length];

         try {
            var0[ParticleStatus.ALL.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ParticleStatus.DECREASED.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
