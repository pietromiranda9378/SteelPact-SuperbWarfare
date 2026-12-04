package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class CanopyGlass {
   @NotNull
   public static final CanopyGlass INSTANCE = new CanopyGlass();
   private static final float BASE_ALPHA = 0.015F;
   private static final float EDGE_ALPHA = 0.07F;
   private static final float MAX_ALPHA = 0.1F;
   private static final int TINT_R = 205;
   private static final int TINT_G = 228;
   private static final int TINT_B = 240;
   private static final int VERTEX_FLOATS = 7;
   private static final int MAX_VERTICES = 300000;
   @NotNull
   private static final IdentityFitCache<DefaultVehicleResource.CanopyGlassResource, CanopyGlass.Mesh> cache = new IdentityFitCache<>(
      (Function1<? super DefaultVehicleResource.CanopyGlassResource, ? extends CanopyGlass.Mesh>)(
         new Function1<DefaultVehicleResource.CanopyGlassResource, CanopyGlass.Mesh>(INSTANCE) {
            public final CanopyGlass.Mesh invoke(DefaultVehicleResource.CanopyGlassResource p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               return ((CanopyGlass)this.receiver).buildMesh(p0);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1) {
               return this.invoke((DefaultVehicleResource.CanopyGlassResource)p1);
            }
         }
      )
   );
   private static boolean collecting;
   @NotNull
   private static float[] batch = new float[28672];
   private static int vertexCount;

   private CanopyGlass() {
   }

   public final void resetResources$superbwarfare() {
      cache.clear();
      collecting = false;
      vertexCount = 0;
   }

   @NotNull
   public final int[] tintOf$superbwarfare(@NotNull DefaultVehicleResource.CanopyGlassResource resource) {
      Intrinsics.checkNotNullParameter(resource, "resource");
      int[] t = resource.tint;
      if (t != null && t.length == 3) {
         int[] $this$all$iv = t;
         int $i$f$all = 0;
         int var5 = 0;

         boolean var10000;
         label33: {
            for (int var6 = t.length; var5 < var6; var5++) {
               int element$iv = $this$all$iv[var5];
               int $i$a$-all-CanopyGlass$tintOf$1 = 0;
               if (0 <= element$iv ? element$iv >= 256 : true) {
                  var10000 = false;
                  break label33;
               }
            }

            var10000 = true;
         }

         if (var10000) {
            return t;
         }
      }

      return new int[]{205, 228, 240};
   }

   private final CanopyGlass.Mesh mesh(DefaultVehicleResource.CanopyGlassResource resource) {
      return cache.get(resource);
   }

   private final CanopyGlass.Mesh buildMesh(DefaultVehicleResource.CanopyGlassResource resource) {
      if (!Intrinsics.areEqual(resource.frame, "VEHICLE_LOCAL_BLOCKS")) {
         return null;
      } else {
         double[] var10000 = switch (resource.schema) {
            case 1 -> {
               if (resource.triangles != null) {
                  double[] var6 = resource.triangles;
                  int $i$a$-takeIf-CanopyGlass$buildMesh$local$1 = 0;
                  yield var6.length >= 9 && var6.length % 9 == 0 ? var6 : null;
               } else {
                  yield null;
               }
            }
            case 2 -> this.dome(resource);
            default -> null;
         };

         if (var10000 == null) {
            return null;
         } else {
            double[] local = var10000;
            double[] $this$all$iv = local;
            int $i$f$all = 0;
            int var5 = 0;
            int var17 = local.length;

            boolean var19;
            while (true) {
               if (var5 >= var17) {
                  var19 = true;
                  break;
               }

               double element$iv = $this$all$iv[var5];
               int $i$a$-all-CanopyGlass$buildMesh$1 = 0;
               if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                  var19 = false;
                  break;
               }

               var5++;
            }

            if (!var19) {
               return null;
            } else {
               $i$f$all = 0;
               var5 = local.length;

               for (var18 = new float[var5]; $i$f$all < var5; $i$f$all++) {
                  var18[$i$f$all] = (float)($i$f$all % 3 == 1 ? local[$i$f$all] : -local[$i$f$all]);
               }

               float[] unique = this.uniqueTriangles$superbwarfare(var18);
               return new CanopyGlass.Mesh(unique, this.smoothNormals$superbwarfare(unique));
            }
         }
      }
   }

   private final double[] dome(DefaultVehicleResource.CanopyGlassResource r) {
      if (r.apex != null) {
         double[] out = r.apex;
         int $i$a$-takeIf-CanopyGlass$dome$apex$1 = 0;
         double[] var10000 = out.length == 3 ? out : null;
         if ((out.length == 3 ? out : null) != null) {
            double[] apex = var10000;
            if (r.spokes == null) {
               return null;
            }

            double[][] spokes = r.spokes;
            int n = r.rings;
            if (n >= 1 && ((Object[])spokes).length >= 3) {
               Object[] $this$any$iv = (Object[])spokes;
               int $i$f$any = 0;
               $i$a$-takeIf-CanopyGlass$dome$apex$1 = 0;

               label59: {
                  for (int j = $this$any$iv.length; $i$a$-takeIf-CanopyGlass$dome$apex$1 < j; $i$a$-takeIf-CanopyGlass$dome$apex$1++) {
                     Object element$iv = $this$any$iv[$i$a$-takeIf-CanopyGlass$dome$apex$1];
                     double[] it = (double[])element$iv;
                     int $i$a$-any-CanopyGlass$dome$1 = 0;
                     if (it.length != n * 3) {
                        var20 = true;
                        break label59;
                     }
                  }

                  var20 = false;
               }

               if (!var20) {
                  ArrayList outx = new ArrayList(((Object[])spokes).length * (6 * n - 3) * 3);
                  $i$f$any = 0;

                  for (int var16 = ((Object[])spokes).length; $i$f$any < var16; $i$f$any++) {
                     int jx = ($i$f$any + 1) % ((Object[])spokes).length;
                     dome$add(outx, apex, spokes, $i$f$any, -1);
                     dome$add(outx, apex, spokes, $i$f$any, 0);
                     dome$add(outx, apex, spokes, jx, 0);
                     int k = 0;

                     for (int var19 = n - 1; k < var19; k++) {
                        dome$add(outx, apex, spokes, $i$f$any, k);
                        dome$add(outx, apex, spokes, jx, k);
                        dome$add(outx, apex, spokes, jx, k + 1);
                        dome$add(outx, apex, spokes, $i$f$any, k);
                        dome$add(outx, apex, spokes, jx, k + 1);
                        dome$add(outx, apex, spokes, $i$f$any, k + 1);
                     }
                  }

                  return CollectionsKt.toDoubleArray(outx);
               }
            }

            return null;
         }
      }

      return null;
   }

   private final List<Integer> triangleKey(float[] p, int offset) {
      Iterable $this$map$iv = (Iterable)(new IntRange(0, 2));
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;
      Iterator var8 = $this$map$iv.iterator();

      while (var8.hasNext()) {
         int item$iv$iv = ((IntIterator)var8).nextInt();
         int corner = item$iv$iv;
         int $i$a$-map-CanopyGlass$triangleKey$1 = 0;
         Iterable $this$map$ivx = (Iterable)(new IntRange(0, 2));
         int $i$f$mapx = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
         int $i$f$mapTox = 0;
         Iterator var17 = $this$map$ivx.iterator();

         while (var17.hasNext()) {
            int item$iv$ivx = ((IntIterator)var17).nextInt();
            int $i$a$-map-CanopyGlass$triangleKey$1$1 = 0;
            float value = p[offset + corner * 3 + item$iv$ivx];
            destination$iv$ivx.add(value == 0.0F ? 0 : Float.floatToRawIntBits(value));
         }

         destination$iv$iv.add((List)destination$iv$ivx);
      }

      return CollectionsKt.flatten(CollectionsKt.sortedWith((Iterable & List)destination$iv$iv, CanopyGlass::triangleKey$lambda$6));
   }

   @NotNull
   public final float[] uniqueTriangles$superbwarfare(@NotNull float[] p) {
      Intrinsics.checkNotNullParameter(p, "p");
      if (p.length % 9 != 0) {
         String var8 = "Failed requirement.";
         throw new IllegalArgumentException(var8.toString());
      } else {
         HashSet seen = new HashSet();
         float[] out = new float[p.length];
         int size = 0;
         int var5 = p.length + -1;
         int offset = 0;
         int var7 = ProgressionUtilKt.getProgressionLastElement(0, var5, 9);
         if (offset <= var7) {
            while (true) {
               if (seen.add(this.triangleKey(p, offset))) {
                  ArraysKt.copyInto(p, out, size, offset, offset + 9);
                  size += 9;
               }

               if (offset == var7) {
                  break;
               }

               offset += 9;
            }
         }

         float[] var10000 = Arrays.copyOf(out, size);
         Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
         return var10000;
      }
   }

   @NotNull
   public final float[] smoothNormals$superbwarfare(@NotNull float[] p) {
      Intrinsics.checkNotNullParameter(p, "p");
      HashMap sums = new HashMap();
      HashSet admittedFaces = new HashSet();
      int faces = p.length / 9;

      for (int t = 0; t < faces; t++) {
         int o = t * 9;
         if (admittedFaces.add(this.triangleKey(p, o))) {
            Vector3f e1 = new Vector3f(p[o + 3] - p[o], p[o + 4] - p[o + 1], p[o + 5] - p[o + 2]);
            Vector3f e2 = new Vector3f(p[o + 6] - p[o], p[o + 7] - p[o + 1], p[o + 8] - p[o + 2]);
            Vector3f n = e1.cross((Vector3fc)e2);

            for (int c = 0; c < 3; c++) {
               Map $this$getOrPut$iv = sums;
               Object key$iv = smoothNormals$key(p, o + c * 3);
               int $i$f$getOrPut = 0;
               Object value$iv = $this$getOrPut$iv.get(key$iv);
               Object var10000;
               if (value$iv == null) {
                  int $i$a$-getOrPut-CanopyGlass$smoothNormals$1 = 0;
                  Object answer$iv = new Vector3f();
                  $this$getOrPut$iv.put(key$iv, answer$iv);
                  var10000 = answer$iv;
               } else {
                  var10000 = value$iv;
               }

               ((Vector3f)var10000).add((Vector3fc)n);
            }
         }
      }

      float[] out = new float[p.length];
      int v = 0;

      for (int var18 = p.length / 3; v < var18; v++) {
         Vector3f var21 = new Vector3f;
         Vector3f var10002 = (Vector3f)sums.get(smoothNormals$key(p, v * 3));
         if (var10002 == null) {
            var10002 = new Vector3f(0.0F, 1.0F, 0.0F);
         }

         var21./* $VF: Unable to resugar constructor */<init>((Vector3fc)var10002);
         Vector3f n = var21;
         if (n.lengthSquared() > 1.0E-12F) {
            n.normalize();
         } else {
            n.set(0.0F, 1.0F, 0.0F);
         }

         out[v * 3] = n.x;
         out[v * 3 + 1] = n.y;
         out[v * 3 + 2] = n.z;
      }

      return out;
   }

   public final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      if (collecting) {
         DefaultVehicleResource.CanopyGlassResource var10000 = VehicleResource.getDefault(vehicle).getCanopyGlass();
         if (var10000 != null) {
            DefaultVehicleResource.CanopyGlassResource resource = var10000;
            CanopyGlass.Mesh var26 = this.mesh(resource);
            if (var26 != null) {
               CanopyGlass.Mesh mesh = var26;
               int corners = mesh.getPoints().length / 3;
               if (vertexCount + corners <= 300000) {
                  this.ensure(vertexCount + corners);
                  Pose pose = poseStack.last();
                  Matrix4f matrix = pose.pose();
                  Matrix3f normalMatrix = pose.normal();
                  float light = this.brightness(packedLight);
                  int[] tint = this.tintOf$superbwarfare(resource);
                  float r = tint[0] / 255.0F * light;
                  float g = tint[1] / 255.0F * light;
                  float b = tint[2] / 255.0F * light;
                  float[] p = mesh.getPoints();
                  float[] nm = mesh.getNormals();
                  Vector4f pos = new Vector4f();
                  Vector3f nrm = new Vector3f();
                  int o = vertexCount * 7;

                  for (int v = 0; v < corners; v++) {
                     pos.set(p[v * 3], p[v * 3 + 1], p[v * 3 + 2], 1.0F);
                     matrix.transform(pos);
                     normalMatrix.transform(nrm.set(nm[v * 3], nm[v * 3 + 1], nm[v * 3 + 2]));
                     float len = RangesKt.coerceAtLeast((float)Math.sqrt(pos.x * pos.x + pos.y * pos.y + pos.z * pos.z), 1.0E-4F);
                     float nl = RangesKt.coerceAtLeast(nrm.length(), 1.0E-4F);
                     float facing = Math.abs((pos.x * nrm.x + pos.y * nrm.y + pos.z * nrm.z) / (len * nl));
                     float alpha = RangesKt.coerceIn(0.015F + 0.07F * (float)Math.pow(1.0F - facing, 3), 0.0F, 0.1F);
                     batch[o] = pos.x;
                     batch[o + 1] = pos.y;
                     batch[o + 2] = pos.z;
                     batch[o + 3] = r;
                     batch[o + 4] = g;
                     batch[o + 5] = b;
                     batch[o + 6] = alpha;
                     o += 7;
                  }

                  vertexCount += corners;
               }
            }
         }
      }
   }

   private final float brightness(int packedLight) {
      ClientLevel level = Minecraft.getInstance().level;
      float sky = LightTexture.sky(packedLight) * (level == null ? 1.0F : 1.0F - level.getSkyDarken() / 11.0F);
      float block = LightTexture.block(packedLight);
      return 0.3F + 0.7F * RangesKt.coerceIn(Math.max(sky, block) / 15.0F, 0.0F, 1.0F);
   }

   private final void ensure(int vertices) {
      if (vertices * 7 > batch.length) {
         float[] var10000 = Arrays.copyOf(batch, Math.max(vertices * 7, batch.length * 2));
         Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
         batch = var10000;
      }
   }

   @SubscribeEvent
   public final void onStage(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Stage var2 = event.getStage();
      if (Intrinsics.areEqual(var2, Stage.AFTER_SKY)) {
         collecting = true;
         vertexCount = 0;
      } else if (Intrinsics.areEqual(var2, Stage.AFTER_PARTICLES)) {
         collecting = false;
         if (vertexCount > 0) {
            this.draw();
         }

         vertexCount = 0;
      }
   }

   private final void draw() {
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      modelView.setIdentity();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setShader(CanopyGlass::draw$lambda$8);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      BufferBuilder builder = Tesselator.getInstance().getBuilder();
      builder.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      float[] q = batch;
      int v = 0;

      for (int var5 = vertexCount; v < var5; v++) {
         int o = v * 7;
         builder.vertex(q[o], q[o + 1], q[o + 2]).color(q[o + 3], q[o + 4], q[o + 5], q[o + 6]).endVertex();
      }

      BufferUploader.drawWithShader(builder.end());
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      modelView.popPose();
      RenderSystem.applyModelViewMatrix();
   }

   private static final void dome$add(ArrayList<Double> out, double[] apex, double[][] spokes, int s, int k) {
      if (k < 0) {
         out.add(apex[0]);
         out.add(apex[1]);
         out.add(apex[2]);
      } else {
         double[] a = spokes[s];
         out.add(a[k * 3]);
         out.add(a[k * 3 + 1]);
         out.add(a[k * 3 + 2]);
      }
   }

   private static final int triangleKey$lambda$6(List a, List b) {
      int result = 0;

      for (int axis = 0; axis < 3; axis++) {
         result = Intrinsics.compare(((Number)a.get(axis)).intValue(), ((Number)b.get(axis)).intValue());
         if (result != 0) {
            break;
         }
      }

      return result;
   }

   private static final long smoothNormals$key(float[] $p, int i) {
      long x = Math.round($p[i] * 2048.0);
      long y = Math.round($p[i + 1] * 2048.0);
      long z = Math.round($p[i + 2] * 2048.0);
      return x & 2097151L | (y & 2097151L) << 21 | (z & 2097151L) << 42;
   }

   private static final ShaderInstance draw$lambda$8() {
      return GameRenderer.getPositionColorShader();
   }

      private static final class Mesh {
      @NotNull
      private final float[] points;
      @NotNull
      private final float[] normals;

      public Mesh(@NotNull float[] points, @NotNull float[] normals) {
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(normals, "normals");
         super();
         this.points = points;
         this.normals = normals;
      }

      @NotNull
      public final float[] getPoints() {
         return this.points;
      }

      @NotNull
      public final float[] getNormals() {
         return this.normals;
      }
   }
}
