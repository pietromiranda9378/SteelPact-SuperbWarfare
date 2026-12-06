package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.api.effect.MissilePresentation;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FxLights {
   @NotNull
   public static final FxLights INSTANCE = new FxLights();
   private static final int MAX_LIGHTS = 48;
   private static final int MAX_POOL_LIGHTS = 16;
   private static final int MAX_POOL_QUADS = 6000;
   private static final int MAX_POOL_RADIUS = 24;
   private static final double MAX_RADIUS = 48.0;
   @NotNull
   private static final Types SURFACE = Types.MOTION_BLOCKING;
   @NotNull
   private static final MutableBlockPos probe = new MutableBlockPos();
   @NotNull
   private static final FxLights.Light[] lights;
   private static int count;
   @Nullable
   private static Object level;
   private static volatile double now;
   private static volatile boolean enabled;
   private static long renderNanos;
   private static int lastLights;
   private static int lastPoolQuads;
   private static final double GLOW_NEAR = 48.0;
   private static final double GLOW_FULL = 96.0;
   private static final int GLOW_SEGMENTS = 8;
   private static final int INTERIOR_RADIUS = 12;
   private static final int MAX_INTERIOR_BUILDS = 2;
   private static final int MAX_INTERIOR_FACES = 2500;
   @NotNull
   private static final int[][] DIR;
   @NotNull
   private static BitSet occ;
   @NotNull
   private static final MutableBlockPos scanPos;
   @NotNull
   private static final float[] pq;
   @NotNull
   private static final float[] py;
   @NotNull
   private static final float[] pc;
   private static final int MAX_WALL_QUADS = 4000;
   @NotNull
   private static final int[] SIDE_X;
   @NotNull
   private static final int[] SIDE_Z;
   @NotNull
   private static final float[] wq;
   @NotNull
   private static final float[] wc;
   @NotNull
   private static int[] heights;
   private static final int HZ_SECTORS = 64;
   private static final double HZ_STEP = 0.5;
   private static final int HZ_MAX_STEPS = 64;
   @NotNull
   private static final float[] horizon;
   private static int hzSteps;
   private static double hzEye;
   public static final double ROCKET_NOZZLE_CALIBRES = 9.0;

   private FxLights() {
   }

   private final int top(Level world, int x, int z, int aboveY) {
      int top = world.getHeight(SURFACE, x, z);
      if (top <= aboveY) {
         return top;
      } else {
         int steps = 0;

         while (steps++ < 16 && world.getBlockState((BlockPos)probe.set(x, top - 1, z)).is(BlockTags.LEAVES)) {
            top--;

            while (steps++ < 32 && top > aboveY && world.getBlockState((BlockPos)probe.set(x, top - 1, z)).isAir()) {
               top--;
            }
         }

         return top;
      }
   }

   private final boolean fullTop(Level world, int x, int top, int z) {
      BlockState state = world.getBlockState((BlockPos)probe.set(x, top - 1, z));
      return state.isSolidRender((BlockGetter)world, (BlockPos)probe);
   }

   public static final boolean getEnabled() {
      return enabled;
   }

   public static final void setEnabled(boolean value) {
      enabled = value;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getEnabled$annotations() {
   }

   public static final long getRenderNanos() {
      return renderNanos;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getRenderNanos$annotations() {
   }

   public static final int getLastLights() {
      return lastLights;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getLastLights$annotations() {
   }

   public static final int getLastPoolQuads() {
      return lastPoolQuads;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getLastPoolQuads$annotations() {
   }

   private final double clock() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return now;
      } else {
         ClientLevel world = mc.level;
         if (world != level) {
            level = world;
            count = 0;
         }

         return Math.max(now, (double)world.getGameTime());
      }
   }

   private final FxLights.Light slot(long key, double t) {
      if (key != 0L) {
         int i = 0;

         for (int w = count; i < w; i++) {
            if (lights[i].getKey() == key) {
               return lights[i];
            }
         }
      }

      if (count < 48) {
         FxLights.Light[] var10000 = lights;
         int var13 = count++;
         return var10000[var13];
      } else {
         FxLights.Light weakest = null;
         double wx = Double.MAX_VALUE;
         int i = 0;

         for (int var9 = count; i < var9; i++) {
            double c = lights[i].current(t) * lights[i].getRadius();
            if (c < wx) {
               wx = c;
               weakest = lights[i];
            }
         }

         return weakest;
      }
   }

   @JvmStatic
   public static final float glowBoost(float partialTick) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return 1.15F;
      } else {
         ClientLevel world = mc.level;
         BlockPos pos = BlockPos.containing((Position)mc.gameRenderer.getMainCamera().getPosition());
         float sky = world.getBrightness(LightLayer.SKY, pos) / 15.0F * RangesKt.coerceIn(world.getSkyDarken(partialTick), 0.0F, 1.0F);
         float block = world.getBrightness(LightLayer.BLOCK, pos) / 15.0F * 0.8F;
         float dark = 1.0F - RangesKt.coerceIn(Math.max(sky, block), 0.0F, 1.0F);
         return 1.15F + 1.35F * dark;
      }
   }

   @JvmStatic
   public static final void flash(double x, double y, double z, double radius, double level, double ticks) {
      flash(x, y, z, radius, level, ticks, 1.0, 1.0F, 0.5F, 0.22F);
   }

   @JvmStatic
   public static final void flash(double x, double y, double z, double radius, double level, double ticks, double boost, float r, float g, float b) {
      if (!Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(z)
         && !Double.isNaN(z)
         && !(radius <= 0.0)
         && !(level <= 0.0)) {
         double t = INSTANCE.clock();
         int i = 0;

         for (int var20 = count; i < var20; i++) {
            FxLights.Light o = lights[i];
            if (o.getKey() == 0L && !(o.getLife() <= 0.0) && o.getBoost() == boost) {
               double dx = o.getX() - x;
               double dy = o.getY() - y;
               double dz = o.getZ() - z;
               if (dx * dx + dy * dy + dz * dz < 2.25) {
                  o.setRadius(Math.max(o.current(t) / Math.max(o.getLevel(), 0.001) * o.getRadius(), Math.min(radius, 48.0)));
                  o.setLevel(Math.max(o.current(t), Math.min(level, 15.0)));
                  o.setBorn(t);
                  o.setLife(Math.max(ticks, 0.5));
                  return;
               }
            }
         }

         FxLights.Light var10000 = INSTANCE.slot(0L, t);
         if (var10000 != null) {
            FxLights.Light l = var10000;
            l.setKey(0L);
            l.setX(x);
            l.setY(y);
            l.setZ(z);
            l.setRadius(Math.min(radius, 48.0));
            l.setLevel(Math.min(level, 15.0));
            l.setBorn(t);
            l.setLife(Math.max(ticks, 0.5));
            l.setSeen(t);
            l.setBoost(boost);
            l.setR(r);
            l.setG(g);
            l.setB(b);
            l.setFaceKey(Long.MIN_VALUE);
            l.setFaceCount(0);
         }
      }
   }

   @JvmStatic
   public static final void sustain(long key, double x, double y, double z, double radius, double level) {
      sustain(key, x, y, z, radius, level, 1.0, 1.0F, 0.5F, 0.22F);
   }

   @JvmStatic
   public static final void sustain(long key, double x, double y, double z, double radius, double level, double boost, float r, float g, float b) {
      if (!Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(z)
         && !Double.isNaN(z)
         && !(radius <= 0.0)
         && !(level <= 0.05)) {
         double t = INSTANCE.clock();
         FxLights.Light var10000 = INSTANCE.slot(key, t);
         if (var10000 != null) {
            FxLights.Light l = var10000;
            if (l.getKey() != key) {
               l.setFaceKey(Long.MIN_VALUE);
               l.setFaceCount(0);
            }

            l.setKey(key);
            l.setX(x);
            l.setY(y);
            l.setZ(z);
            l.setRadius(Math.min(radius, 48.0));
            l.setLevel(Math.min(level, 15.0));
            l.setLife(0.0);
            l.setSeen(t);
            l.setBoost(boost);
            l.setR(r);
            l.setG(g);
            l.setB(b);
         }
      }
   }

   @JvmStatic
   public static final int levelAt(double x, double y, double z) {
      if (count != 0 && enabled) {
         double t = now;
         double best = 0.0;
         int i = 0;

         for (int var11 = count; i < var11; i++) {
            FxLights.Light l = lights[i];
            double dx = x - l.getX();
            double dy = y - l.getY();
            double dz = z - l.getZ();
            double r2 = l.getRadius() * l.getRadius();
            double d2 = dx * dx + dy * dy + dz * dz;
            if (!(d2 >= r2)) {
               double f = 1.0 - Math.sqrt(d2 / r2);
               double v = l.current(t) * f * (2.0 - f);
               if (v > best) {
                  best = v;
               }
            }
         }

         return RangesKt.coerceIn((int)best, 0, 15);
      } else {
         return 0;
      }
   }

   @SubscribeEvent
   public static void __sub_onRender_1(@NotNull RenderLevelStageEvent event) {
      INSTANCE.onRender(event);
   }

   public final void onRender(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_TRANSLUCENT_BLOCKS)) {
         long started = System.nanoTime();

         try {
            this.renderGround(event);
            this.renderGlows(event);
         } finally {
            renderNanos = renderNanos + (System.nanoTime() - started);
         }
      }
   }

   private final void renderGround(RenderLevelStageEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel world = mc.level;
         now = (double)world.getGameTime() + event.getPartialTick();
         int n = 0;
         int i = 0;

         for (int order = count; i < order; i++) {
            if (lights[i].current(now) > 0.05) {
               if (n != i) {
                  FxLights.Light tmp = lights[n];
                  lights[n] = lights[i];
                  lights[i] = tmp;
               }

               n++;
            }
         }

         count = n;
         lastLights = count;
         lastPoolQuads = 0;
         if (count != 0 && enabled) {
            Vec3 cam = event.getCamera().getPosition();
            Iterable $this$sortedByDescending$iv = (Iterable)RangesKt.until(0, count);
            int $i$f$sortedByDescending = 0;
            List orderx = CollectionsKt.take(
               CollectionsKt.sortedWith(
                  (Iterable<Integer>)$this$sortedByDescending$iv,
                  java.util.Comparator.comparingDouble((Integer it) -> -(lights[it].current(now) * lights[it].getRadius() * lights[it].getBoost()))
               ),
               16
            );
            int quads = 0;
            $i$f$sortedByDescending = 0;
            int builds = 0;
            Matrix4f pose = event.getPoseStack().last().pose();
            Iterator builder = orderx.iterator();

            while (true) {
               FxLights.Light l;
               double r;
               double strength;
               int lby;
               while (true) {
                  if (!builder.hasNext()) {
                     lastPoolQuads = quads + $i$f$sortedByDescending;
                     if (quads + $i$f$sortedByDescending == 0) {
                        return;
                     }

                     BufferBuilder builderx = Tesselator.getInstance().getBuilder();
                     builderx.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
                     int q = 0;

                     for (int var83 = $i$f$sortedByDescending; q < var83; q++) {
                        int w = q * 16;

                        for (int v = 0; v < 4; v++) {
                           float a = wq[w + v * 4 + 3];
                           float over = Math.max(1.0F, a);
                           builderx.vertex(pose, wq[w + v * 4], wq[w + v * 4 + 1], wq[w + v * 4 + 2])
                              .color(
                                 Math.min(1.0F, wc[q * 3] * over),
                                 Math.min(1.0F, wc[q * 3 + 1] * over),
                                 Math.min(1.0F, wc[q * 3 + 2] * over),
                                 Math.min(1.0F, a)
                              )
                              .endVertex();
                        }
                     }

                     q = 0;

                     for (int var84 = quads; q < var84; q++) {
                        int o = q * 12;

                        for (int v = 0; v < 4; v++) {
                           float a = pq[o + v * 3 + 2];
                           float over = Math.max(1.0F, a);
                           builderx.vertex(pose, pq[o + v * 3], py[q], pq[o + v * 3 + 1])
                              .color(
                                 Math.min(1.0F, pc[q * 3] * over),
                                 Math.min(1.0F, pc[q * 3 + 1] * over),
                                 Math.min(1.0F, pc[q * 3 + 2] * over),
                                 Math.min(1.0F, a)
                              )
                              .endVertex();
                        }
                     }

                     RenderSystem.setShader(FxLights::renderGround$lambda$1);
                     RenderSystem.enableBlend();
                     RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
                     RenderSystem.depthMask(false);
                     RenderSystem.enableDepthTest();
                     RenderSystem.disableCull();
                     BufferUploader.drawWithShader(builderx.end());
                     RenderSystem.enableCull();
                     RenderSystem.depthMask(true);
                     RenderSystem.defaultBlendFunc();
                     RenderSystem.disableBlend();
                     return;
                  }

                  int ix = ((Number)builder.next()).intValue();
                  l = lights[ix];
                  double lv = l.current(now);
                  if (!(lv < 6.0) && !(l.getRadius() < 8.0)) {
                     r = Math.min(l.getRadius(), 24.0);
                     strength = RangesKt.coerceAtMost(lv / 15.0 * (lv / 15.0) * 0.32 * l.getBoost(), 1.6);
                     int lbx = (int)Math.floor(l.getX());
                     lby = (int)Math.floor(l.getY());
                     int lbz = (int)Math.floor(l.getZ());
                     long key = BlockPos.asLong(lbx, lby, lbz);
                     if (l.getFaceKey() == key) {
                        break;
                     }

                     FxLights.Light twin = null;
                     int j = 0;

                     for (int bz0 = count; j < bz0; j++) {
                        FxLights.Light o = lights[j];
                        if (o != l && o.getFaceKey() == key) {
                           twin = o;
                           break;
                        }
                     }

                     if (twin != null) {
                        l.setCovered(twin.getCovered());
                        l.setFaceCount(twin.getFaceCount());
                        if (l.getFaces().length < twin.getFaceCount() * 15) {
                           l.setFaces(new float[37500]);
                        }

                        System.arraycopy(twin.getFaces(), 0, l.getFaces(), 0, twin.getFaceCount() * 15);
                     } else {
                        if (builds >= 2) {
                           continue;
                        }

                        l.setCovered(this.top((Level)world, lbx, lbz, lby + 1) > lby + 1);
                        if (l.getCovered()) {
                           this.buildInterior(world, l, lbx, lby, lbz);
                           Integer.valueOf(builds++);
                        } else {
                           l.setFaceCount(0);
                        }
                     }

                     l.setFaceKey(key);
                     break;
                  }
               }

               if (l.getCovered()) {
                  double ri = Math.min(r, 12.0);
                  double si = RangesKt.coerceAtMost(strength * 1.25, 1.8);
                  float[] f = l.getFaces();
                  int k = 0;

                  for (int var100 = l.getFaceCount(); k < var100 && $i$f$sortedByDescending < 4000; k++) {
                     int o = k * 15;
                     float nx = f[o + 12];
                     float ny = f[o + 13];
                     float nz = f[o + 14];
                     int w = $i$f$sortedByDescending * 16;
                     float sum = 0.0F;

                     for (int v = 0; v < 4; v++) {
                        double vx = f[o + v * 3];
                        double vy = f[o + v * 3 + 1];
                        double vz = f[o + v * 3 + 2];
                        float a = this.interior(l, ri, si, vx, vy, vz, nx, ny, nz);
                        wq[w + v * 4] = (float)(vx - cam.x);
                        wq[w + v * 4 + 1] = (float)(vy - cam.y);
                        wq[w + v * 4 + 2] = (float)(vz - cam.z);
                        wq[w + v * 4 + 3] = a;
                        sum += a;
                     }

                     if (!(sum < 0.004F)) {
                        wc[$i$f$sortedByDescending * 3] = l.getR();
                        wc[$i$f$sortedByDescending * 3 + 1] = l.getG();
                        wc[$i$f$sortedByDescending * 3 + 2] = l.getB();
                        $i$f$sortedByDescending++;
                     }
                  }
               } else {
                  int bx0 = (int)Math.floor(l.getX() - r);
                  int bx1 = (int)Math.floor(l.getX() + r);
                  int bz0x = (int)Math.floor(l.getZ() - r);
                  int bz1 = (int)Math.floor(l.getZ() + r);
                  int gw = bx1 - bx0 + 3;
                  int gh = bz1 - bz0x + 3;
                  if (heights.length < gw * gh) {
                     heights = new int[gw * gh];
                  }

                  for (int gx = 0; gx < gw; gx++) {
                     for (int gz = 0; gz < gh; gz++) {
                        heights[gx * gh + gz] = this.top((Level)world, bx0 - 1 + gx, bz0x - 1 + gz, lby + 1);
                     }
                  }

                  this.buildHorizon(l, r, bx0, bz0x, gw, gh);
                  int bx = bx0;
                  if (bx0 <= bx1) {
                     while (true) {
                        int bz = bz0x;
                        if (bz0x <= bz1) {
                           while (quads < 6000) {
                              int topI = heights[(bx - bx0 + 1) * gh + bz - bz0x + 1];
                              double top = topI;
                              if (!(topI - l.getY() < r + 1) || !(l.getY() - topI < r + 1) || this.fullTop((Level)world, bx, topI, bz)) {
                                 for (int d = 0; d < 4 && $i$f$sortedByDescending < 4000; d++) {
                                    int dx = SIDE_X[d];
                                    int dz = SIDE_Z[d];
                                    int lower = heights[(bx - bx0 + 1 + dx) * gh + bz - bz0x + 1 + dz];
                                    if (lower < topI) {
                                       double fx = dx > 0 ? bx + 1.0 : (dx < 0 ? bx : 0.0);
                                       double fz = dz > 0 ? bz + 1.0 : (dz < 0 ? bz : 0.0);
                                       double facing = dx != 0 ? (l.getX() - fx) * dx : (l.getZ() - fz) * dz;
                                       if (!(facing <= 0.05)) {
                                          double y0 = Math.max((double)lower, l.getY() - r);
                                          double y1 = Math.min(top, l.getY() + r);
                                          if (!(y1 - y0 < 0.05)) {
                                             double ax = 0.0;
                                             double az = 0.0;
                                             double cx = 0.0;
                                             double cz = 0.0;
                                             if (dx != 0) {
                                                ax = fx;
                                                cx = fx;
                                                az = bz;
                                                cz = bz + 1.0;
                                             } else {
                                                az = fz;
                                                cz = fz;
                                                ax = bx;
                                                cx = bx + 1.0;
                                             }

                                             double ox = dx * 0.015;
                                             double oz = dz * 0.015;
                                             double midX = (ax + cx) * 0.5 + dx * 0.05;
                                             double midZ = (az + cz) * 0.5 + dz * 0.05;
                                             double ya = y0;

                                             while (ya < y1 - 1.0E-6 && $i$f$sortedByDescending < 4000) {
                                                double yb = Math.min(y1, Math.floor(ya) + 1.0);
                                                if (!this.occluded(l, midX, yb, midZ)) {
                                                   float w00 = this.wall(l, r, strength, ax, ya, az);
                                                   float w01 = this.wall(l, r, strength, ax, yb, az);
                                                   float w11 = this.wall(l, r, strength, cx, yb, cz);
                                                   float w10 = this.wall(l, r, strength, cx, ya, cz);
                                                   if (w00 + w01 + w11 + w10 >= 0.004F) {
                                                      int w = $i$f$sortedByDescending * 16;
                                                      wq[w] = (float)(ax + ox - cam.x);
                                                      wq[w + 1] = (float)(ya - cam.y);
                                                      wq[w + 2] = (float)(az + oz - cam.z);
                                                      wq[w + 3] = w00;
                                                      wq[w + 4] = (float)(ax + ox - cam.x);
                                                      wq[w + 5] = (float)(yb - cam.y);
                                                      wq[w + 6] = (float)(az + oz - cam.z);
                                                      wq[w + 7] = w01;
                                                      wq[w + 8] = (float)(cx + ox - cam.x);
                                                      wq[w + 9] = (float)(yb - cam.y);
                                                      wq[w + 10] = (float)(cz + oz - cam.z);
                                                      wq[w + 11] = w11;
                                                      wq[w + 12] = (float)(cx + ox - cam.x);
                                                      wq[w + 13] = (float)(ya - cam.y);
                                                      wq[w + 14] = (float)(cz + oz - cam.z);
                                                      wq[w + 15] = w10;
                                                      wc[$i$f$sortedByDescending * 3] = l.getR();
                                                      wc[$i$f$sortedByDescending * 3 + 1] = l.getG();
                                                      wc[$i$f$sortedByDescending * 3 + 2] = l.getB();
                                                      $i$f$sortedByDescending++;
                                                   }
                                                }

                                                ya = yb;
                                             }
                                          }
                                       }
                                    }
                                 }

                                 double dy = l.getY() - top;
                                 if (!(dy < -1.0) && !(dy > r) && !this.occluded(l, bx + 0.5, top, bz + 0.5)) {
                                    int o = quads * 12;
                                    pc[quads * 3] = l.getR();
                                    pc[quads * 3 + 1] = l.getG();
                                    pc[quads * 3 + 2] = l.getB();
                                    float a00 = this.pool(l, r, strength, bx, top, bz);
                                    float a10 = this.pool(l, r, strength, bx + 1.0, top, bz);
                                    float a11 = this.pool(l, r, strength, bx + 1.0, top, bz + 1.0);
                                    float a01 = this.pool(l, r, strength, bx, top, bz + 1.0);
                                    if (!(a00 + a10 + a11 + a01 < 0.004F)) {
                                       float yf = (float)(top + 0.015 - cam.y);
                                       float x0 = (float)(bx - cam.x);
                                       float x1 = (float)(bx + 1 - cam.x);
                                       float z0 = (float)(bz - cam.z);
                                       float z1 = (float)(bz + 1 - cam.z);
                                       pq[o] = x0;
                                       pq[o + 1] = z0;
                                       pq[o + 2] = a00;
                                       pq[o + 3] = x0;
                                       pq[o + 4] = z1;
                                       pq[o + 5] = a01;
                                       pq[o + 6] = x1;
                                       pq[o + 7] = z1;
                                       pq[o + 8] = a11;
                                       pq[o + 9] = x1;
                                       pq[o + 10] = z0;
                                       pq[o + 11] = a10;
                                       py[quads] = yf;
                                       quads++;
                                    }
                                 }
                              }

                              if (bz == bz1) {
                                 break;
                              }

                              bz++;
                           }
                        }

                        if (bx == bx1) {
                           break;
                        }

                        bx++;
                     }
                  }
               }
            }
         }
      }
   }

   private final void renderGlows(RenderLevelStageEvent event) {
      if (count != 0 && enabled) {
         Camera camera = event.getCamera();
         Vec3 cam = camera.getPosition();
         Vector3f left = camera.getLeftVector();
         Vector3f up = camera.getUpVector();
         Matrix4f pose = event.getPoseStack().last().pose();
         BufferBuilder builder = null;
         int i = 0;

         for (int var9 = count; i < var9; i++) {
            FxLights.Light l = lights[i];
            double lv = l.current(now);
            if (!(lv < 3.0)) {
               double dx = l.getX() - cam.x;
               double dy = l.getY() - cam.y;
               double dz = l.getZ() - cam.z;
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (!(dist < 48.0)) {
                  double fade = RangesKt.coerceIn((dist - 48.0) / 48.0, 0.0, 1.0);
                  float a = RangesKt.coerceAtMost((float)(lv / 15.0 * (lv / 15.0) * 0.55 * Math.min(l.getBoost(), 2.0) * fade), 1.0F);
                  if (!(a < 0.01F)) {
                     float size = (float)Math.max(l.getRadius() * 0.3 * (lv / 15.0), dist * 0.0013);
                     if (builder == null) {
                        builder = Tesselator.getInstance().getBuilder();
                        builder.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
                     }

                     float cx = (float)dx;
                     float cy = (float)dy;
                     float cz = (float)dz;
                     float over = Math.max(1.0F, a);
                     float r = Math.min(1.0F, l.getR() * over);
                     float g = Math.min(1.0F, l.getG() * over);
                     float b = Math.min(1.0F, l.getB() * over);

                     for (int k = 0; k < 8; k++) {
                        double a0 = k * (Math.PI / 4);
                        double a1 = (k + 1) * (Math.PI / 4);
                        float c0 = (float)Math.cos(a0) * size;
                        float s0 = (float)Math.sin(a0) * size;
                        float c1 = (float)Math.cos(a1) * size;
                        float s1 = (float)Math.sin(a1) * size;
                        builder.vertex(pose, cx, cy, cz).color(r, g, b, a).endVertex();
                        builder.vertex(pose, cx + left.x() * c0 + up.x() * s0, cy + left.y() * c0 + up.y() * s0, cz + left.z() * c0 + up.z() * s0)
                           .color(r, g, b, 0.0F)
                           .endVertex();
                        builder.vertex(pose, cx + left.x() * c1 + up.x() * s1, cy + left.y() * c1 + up.y() * s1, cz + left.z() * c1 + up.z() * s1)
                           .color(r, g, b, 0.0F)
                           .endVertex();
                     }
                  }
               }
            }
         }

         if (builder != null) {
            RenderSystem.setShader(FxLights::renderGlows$lambda$2);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            BufferUploader.drawWithShader(builder.end());
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      }
   }

   private final void buildInterior(ClientLevel world, FxLights.Light l, int lbx, int lby, int lbz) {
      int rr = 12;
      int n = rr * 2 + 3;
      int x0 = lbx - rr - 1;
      int y0 = lby - rr - 1;
      int z0 = lbz - rr - 1;
      occ.clear();

      for (int gx = 0; gx < n; gx++) {
         for (int gy = 0; gy < n; gy++) {
            int wy = y0 + gy;
            if (!world.isOutsideBuildHeight(wy)) {
               for (int gz = 0; gz < n; gz++) {
                  scanPos.set(x0 + gx, wy, z0 + gz);
                  BlockState state = world.getBlockState((BlockPos)scanPos);
                  if (!state.isAir() && state.isSolidRender((BlockGetter)world, (BlockPos)scanPos)) {
                     occ.set((gx * n + gy) * n + gz);
                  }
               }
            }
         }
      }

      double lx = l.getX();
      double ly = 0.0;
      ly = l.getY();
      double lz = l.getZ();
      FxLights $this$buildInterior_u24lambda_u243 = this;
      int $i$a$_run_FxLights$buildInterior$1 = 0;
      int gyx = lby - y0;
      int gx = lbx - x0;
      int gzx = lbz - z0;

      int steps;
      for (steps = 0; steps < 3 && gyx > 0 && occ.get((gx * n + gyx) * n + gzx); steps++) {
         gyx--;
      }

      if (steps > 0) {
         ly = y0 + gyx + 0.5;
      }

      if (l.getFaces().length < 37500) {
         l.setFaces(new float[37500]);
      }

      float[] f = l.getFaces();
      int count = 0;
      double r2 = (rr + 0.5) * (rr + 0.5);
      gx = 1;

      label88:
      for (int var74 = n - 1; gx < var74; gx++) {
         steps = 1;

         for (int var23 = n - 1; steps < var23; steps++) {
            int gzxx = 1;

            for (int var25 = n - 1; gzxx < var25; gzxx++) {
               if (occ.get((gx * n + steps) * n + gzxx)) {
                  int bx = x0 + gx;
                  int by = y0 + steps;
                  int bz = z0 + gzxx;
                  double cx = bx + 0.5 - lx;
                  double cy = by + 0.5 - ly;
                  double cz = bz + 0.5 - lz;
                  if (!(cx * cx + cy * cy + cz * cz > r2)) {
                     int[][] var35 = DIR;
                     int var36 = 0;

                     for (int var37 = ((Object[])var35).length; var36 < var37; var36++) {
                        int[] d = var35[var36];
                        int ax = gx + d[0];
                        int ay = steps + d[1];
                        int az = gzxx + d[2];
                        if (!occ.get((ax * n + ay) * n + az)) {
                           double fx = bx + 0.5 + d[0] * 0.5;
                           double fy = by + 0.5 + d[1] * 0.5;
                           double fz = bz + 0.5 + d[2] * 0.5;
                           if (!((lx - fx) * d[0] + (ly - fy) * d[1] + (lz - fz) * d[2] <= 0.05)
                              && this.clear(n, x0, y0, z0, lx, ly, lz, fx + d[0] * 0.05, fy + d[1] * 0.05, fz + d[2] * 0.05)) {
                              int o = count * 15;
                              double px = fx + d[0] * 0.015;
                              double py = fy + d[1] * 0.015;
                              double pz = fz + d[2] * 0.015;
                              double ux = 0.0;
                              double uy = 0.0;
                              double uz = 0.0;
                              double vx = 0.0;
                              double vy = 0.0;
                              double vz = 0.0;
                              if (d[0] != 0) {
                                 ux = 0.0;
                                 uy = 0.5;
                                 uz = 0.0;
                                 vx = 0.0;
                                 vy = 0.0;
                                 vz = 0.5;
                              } else if (d[1] != 0) {
                                 ux = 0.5;
                                 uy = 0.0;
                                 uz = 0.0;
                                 vx = 0.0;
                                 vy = 0.0;
                                 vz = 0.5;
                              } else {
                                 ux = 0.5;
                                 uy = 0.0;
                                 uz = 0.0;
                                 vx = 0.0;
                                 vy = 0.5;
                                 vz = 0.0;
                              }

                              f[o] = (float)(px - ux - vx);
                              f[o + 1] = (float)(py - uy - vy);
                              f[o + 2] = (float)(pz - uz - vz);
                              f[o + 3] = (float)(px + ux - vx);
                              f[o + 4] = (float)(py + uy - vy);
                              f[o + 5] = (float)(pz + uz - vz);
                              f[o + 6] = (float)(px + ux + vx);
                              f[o + 7] = (float)(py + uy + vy);
                              f[o + 8] = (float)(pz + uz + vz);
                              f[o + 9] = (float)(px - ux + vx);
                              f[o + 10] = (float)(py - uy + vy);
                              f[o + 11] = (float)(pz - uz + vz);
                              f[o + 12] = d[0];
                              f[o + 13] = d[1];
                              f[o + 14] = d[2];
                              if (++count >= 2500) {
                                 break label88;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      l.setFaceCount(count);
   }

   private final boolean clear(int n, int x0, int y0, int z0, double sx, double sy, double sz, double tx, double ty, double tz) {
      int ix = (int)Math.floor(sx);
      int iy = (int)Math.floor(sy);
      int iz = (int)Math.floor(sz);
      int ex = (int)Math.floor(tx);
      int ey = (int)Math.floor(ty);
      int ez = (int)Math.floor(tz);
      double dx = tx - sx;
      double dy = ty - sy;
      double dz = tz - sz;
      int stepX = dx > 0.0 ? 1 : -1;
      int stepY = dy > 0.0 ? 1 : -1;
      int stepZ = dz > 0.0 ? 1 : -1;
      double tdx = dx != 0.0 ? Math.abs(1.0 / dx) : Double.MAX_VALUE;
      double tdy = dy != 0.0 ? Math.abs(1.0 / dy) : Double.MAX_VALUE;
      double tdz = dz != 0.0 ? Math.abs(1.0 / dz) : Double.MAX_VALUE;
      double tmx = dx != 0.0 ? (dx > 0.0 ? ix + 1 - sx : sx - ix) * tdx : Double.MAX_VALUE;
      double tmy = dy != 0.0 ? (dy > 0.0 ? iy + 1 - sy : sy - iy) * tdy : Double.MAX_VALUE;
      double tmz = dz != 0.0 ? (dz > 0.0 ? iz + 1 - sz : sz - iz) * tdz : Double.MAX_VALUE;
      int guard = 0;

      while ((ix != ex || iy != ey || iz != ez) && guard++ < n * 3) {
         if (tmx < tmy && tmx < tmz) {
            ix += stepX;
            tmx += tdx;
         } else if (tmy < tmz) {
            iy += stepY;
            tmy += tdy;
         } else {
            iz += stepZ;
            tmz += tdz;
         }

         int gx = ix - x0;
         int gy = iy - y0;
         int gz = iz - z0;
         if (gx < 0 || gy < 0 || gz < 0 || gx >= n || gy >= n || gz >= n) {
            return true;
         }

         if (occ.get((gx * n + gy) * n + gz)) {
            return false;
         }
      }

      return true;
   }

   private final float interior(FxLights.Light l, double r, double strength, double x, double y, double z, float nx, float ny, float nz) {
      double dx = l.getX() - x;
      double dy = l.getY() - y;
      double dz = l.getZ() - z;
      double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
      double d = dist / r;
      if (d >= 1.0) {
         return 0.0F;
      } else {
         double fall = (1.0 - d) * (1.0 - d);
         double cos = dist > 1.0E-6 ? RangesKt.coerceIn((dx * nx + dy * ny + dz * nz) / dist, 0.0, 1.0) : 1.0;
         return (float)(strength * fall * (0.35 + 0.65 * cos));
      }
   }

   private final void buildHorizon(FxLights.Light l, double r, int bx0, int bz0, int gw, int gh) {
      hzSteps = Math.min(64, (int)Math.ceil(r / 0.5));
      int lx = (int)Math.floor(l.getX()) - bx0 + 1;
      int lz = (int)Math.floor(l.getZ()) - bz0 + 1;
      double under = (0 <= lx ? lx < gw : false) && (0 <= lz ? lz < gh : false) ? heights[lx * gh + lz] : l.getY();
      hzEye = Math.max(l.getY(), under + 0.25);

      for (int sct = 0; sct < 64; sct++) {
         double a = sct * 0.09817477042468103;
         double cx = Math.cos(a);
         double cz = Math.sin(a);
         float best = -1.0E9F;
         int k = 0;

         for (int var21 = hzSteps; k < var21; k++) {
            double d = (k + 1) * 0.5;
            int gx = (int)Math.floor(l.getX() + cx * d) - bx0 + 1;
            int gz = (int)Math.floor(l.getZ() + cz * d) - bz0 + 1;
            if ((0 <= gx ? gx < gw : false) && (0 <= gz ? gz < gh : false)) {
               float slope = (float)((heights[gx * gh + gz] - hzEye) / d);
               if (slope > best) {
                  best = slope;
               }
            }

            horizon[sct * 64 + k] = best;
         }
      }
   }

   private final boolean occluded(FxLights.Light l, double x, double y, double z) {
      double dx = x - l.getX();
      double dz = z - l.getZ();
      double d = Math.sqrt(dx * dx + dz * dz);
      int k = Math.min((int)Math.floor((d - 0.75) / 0.5) - 1, hzSteps - 1);
      if (k < 0) {
         return false;
      } else {
         double f = (Math.atan2(dz, dx) / (Math.PI * 2) * 64 + 64) % 64;
         int s0 = (int)Math.floor(f) % 64;
         int s1 = (s0 + 1) % 64;
         float hz = Math.min(horizon[s0 * 64 + k], horizon[s1 * 64 + k]);
         return (y - hzEye) / d < hz - 0.05;
      }
   }

   private final float wall(FxLights.Light l, double r, double strength, double x, double y, double z) {
      double dx = x - l.getX();
      double dy = y - l.getY();
      double dz = z - l.getZ();
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz) / r;
      if (d >= 1.0) {
         return 0.0F;
      } else {
         double f = 1.0 - d;
         return (float)(strength * 0.85 * f * f * f);
      }
   }

   @SubscribeEvent
   public static void __sub_onClientTick_2(@NotNull ClientTickEvent event) {
      INSTANCE.onClientTick(event);
   }

   public final void onClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel world = mc.level;
            Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();

            for (Entity entity : world.entitiesForRendering()) {
               if (entity instanceof Projectile) {
                  RocketMotorFlight rocket = (entity instanceof FastThrowableProjectile ? (FastThrowableProjectile)entity : null) != null
                     ? (entity instanceof FastThrowableProjectile ? (FastThrowableProjectile)entity : null).rocketMotorFlight()
                     : null;
                  if (rocket != null) {
                     double seconds = ((FastThrowableProjectile)entity).rocketFlightSeconds(1.0F);
                     if (rocket.burning(seconds - 0.05) && !(((FastThrowableProjectile)entity).distanceToSqr(cam) > 262144.0)) {
                        Vec3 var24;
                        label77: {
                           Vec3 key = ((FastThrowableProjectile)entity).getDeltaMovement();
                           int $i$a$_takeIf_FxLights$onClientTick$direction$1 = 0;
                           var24 = key.lengthSqr() > 1.0E-8 ? key : null;
                           if (var24 != null) {
                              var24 = var24.normalize();
                              if (var24 != null) {
                                 break label77;
                              }
                           }

                           var24 = rocket.getLaunchAxis();
                        }

                        Vec3 direction = var24;
                        Vec3 nozzle = ((FastThrowableProjectile)entity)
                           .position()
                           .add(0.0, ((FastThrowableProjectile)entity).getBbHeight() * 0.5, 0.0)
                           .subtract(direction.scale(9.0 * rocket.getMotor().getCaliberMetres()));
                        long key = 84662395338752L | ((FastThrowableProjectile)entity).getId();
                        if (seconds <= 0.1) {
                           motorBright(key, nozzle.x, nozzle.y, nozzle.z);
                        } else {
                           motor(key, nozzle.x, nozzle.y, nozzle.z);
                        }
                     }
                  } else if (MissilePresentation.isMissile(entity)
                     && !(((Projectile)entity).distanceToSqr(cam) > 262144.0)
                     && !(((Projectile)entity).getDeltaMovement().lengthSqr() < 0.09)
                     && (
                        !(entity instanceof WireGuideMissileEntity)
                           || !((WireGuideMissileEntity)entity).hasGuidedPropulsion()
                           || ((WireGuideMissileEntity)entity).isGuidedPropulsionThrusting()
                              && !((WireGuideMissileEntity)entity).suppressesGuidedPropulsionTrail()
                     )) {
                     FxLights key = this;

                     Object $this$onClientTick_u24lambda_u245;
                     try {
                        $this$onClientTick_u24lambda_u245 = key;
                        int $i$a$_runCatching_FxLights$onClientTick$nozzle$1 = 0;
                        $this$onClientTick_u24lambda_u245 = (FxLights)((Object)(MissilePresentation.nozzlePosition(entity, 1.0F)));
                     } catch (Throwable var15) {
                        $this$onClientTick_u24lambda_u245 = (FxLights)((Object)(ResultKt.createFailure(var15)));
                     }

                     Object var10000;
                     if ((($this$onClientTick_u24lambda_u245) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$onClientTick_u24lambda_u245)).exception : null) == null) {
                        var10000 = $this$onClientTick_u24lambda_u245;
                     } else {
                        int $i$a$_getOrElse_FxLights$onClientTick$nozzle$2 = 0;
                        var10000 = ((Projectile)entity).position().subtract(((Projectile)entity).getDeltaMovement().normalize().scale(0.6));
                     }

                     Vec3 nozzle = (Vec3)var10000;
                     long keyx = 84662395338752L | ((Projectile)entity).getId();
                     if (entity instanceof WireGuideMissileEntity && ((WireGuideMissileEntity)entity).hasGuidedPropulsion()) {
                        motorBright(keyx, nozzle.x, nozzle.y, nozzle.z);
                     } else {
                        motor(keyx, nozzle.x, nozzle.y, nozzle.z);
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void motor(long key, double x, double y, double z) {
      sustain(key, x, y, z, 5.0, 7.0, 0.5, 1.0F, 0.72F, 0.4F);
   }

   @JvmStatic
   public static final void motorBright(long key, double x, double y, double z) {
      sustain(key, x, y, z, 6.0, 8.0, 0.6, 1.0F, 0.84F, 0.58F);
   }

   private final float pool(FxLights.Light l, double r, double strength, double x, double y, double z) {
      double dx = x - l.getX();
      double dy = (y - l.getY()) * 1.5;
      double dz = z - l.getZ();
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz) / r;
      if (d >= 1.0) {
         return 0.0F;
      } else {
         double f = 1.0 - d;
         return (float)(strength * f * f * f);
      }
   }

   private static final ShaderInstance renderGround$lambda$1() {
      return GameRenderer.getPositionColorShader();
   }

   private static final ShaderInstance renderGlows$lambda$2() {
      return GameRenderer.getPositionColorShader();
   }

   // $VF: synthetic method
   public static final FxLights.Light[] access$getLights$p() {
      return lights;
   }

   // $VF: synthetic method
   public static final double access$getNow$p() {
      return now;
   }

   static {
      int var0 = 0;

      FxLights.Light[] var1;
      for (var1 = new FxLights.Light[48]; var0 < 48; var0++) {
         var1[var0] = new FxLights.Light();
      }

      lights = var1;
      enabled = true;
      int[][] var3 = new int[6][];
      int[] var6 = new int[]{1, 0, 0};
      var3[0] = var6;
      int[] var7 = new int[]{-1, 0, 0};
      var3[1] = var7;
      int[] var8 = new int[]{0, 1, 0};
      var3[2] = var8;
      int[] var9 = new int[]{0, -1, 0};
      var3[3] = var9;
      int[] var10 = new int[]{0, 0, 1};
      var3[4] = var10;
      int[] var11 = new int[]{0, 0, -1};
      var3[5] = var11;
      DIR = var3;
      occ = new BitSet();
      scanPos = new MutableBlockPos();
      pq = new float[72000];
      py = new float[6000];
      pc = new float[18000];
      int[] var4 = new int[]{1, -1, 0, 0};
      SIDE_X = var4;
      int[] var5 = new int[]{0, 0, 1, -1};
      SIDE_Z = var5;
      wq = new float[64000];
      wc = new float[12000];
      heights = new int[4096];
      horizon = new float[4096];
   }

      private static final class Light {
      private long key;
      private double x;
      private double y;
      private double z;
      private double radius;
      private double level;
      private double born;
      private double life;
      private double seen;
      private double boost = 1.0;
      private float r = 1.0F;
      private float g = 0.5F;
      private float b = 0.22F;
      private long faceKey = Long.MIN_VALUE;
      @NotNull
      private float[] faces = new float[0];
      private int faceCount;
      private boolean covered;

      public Light() {
      }

      public final long getKey() {
         return this.key;
      }

      public final void setKey(long var1) {
         this.key = var1;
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

      public final double getRadius() {
         return this.radius;
      }

      public final void setRadius(double var1) {
         this.radius = var1;
      }

      public final double getLevel() {
         return this.level;
      }

      public final void setLevel(double var1) {
         this.level = var1;
      }

      public final double getBorn() {
         return this.born;
      }

      public final void setBorn(double var1) {
         this.born = var1;
      }

      public final double getLife() {
         return this.life;
      }

      public final void setLife(double var1) {
         this.life = var1;
      }

      public final double getSeen() {
         return this.seen;
      }

      public final void setSeen(double var1) {
         this.seen = var1;
      }

      public final double getBoost() {
         return this.boost;
      }

      public final void setBoost(double var1) {
         this.boost = var1;
      }

      public final float getR() {
         return this.r;
      }

      public final void setR(float var1) {
         this.r = var1;
      }

      public final float getG() {
         return this.g;
      }

      public final void setG(float var1) {
         this.g = var1;
      }

      public final float getB() {
         return this.b;
      }

      public final void setB(float var1) {
         this.b = var1;
      }

      public final long getFaceKey() {
         return this.faceKey;
      }

      public final void setFaceKey(long var1) {
         this.faceKey = var1;
      }

      @NotNull
      public final float[] getFaces() {
         return this.faces;
      }

      public final void setFaces(@NotNull float[] var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.faces = var1;
      }

      public final int getFaceCount() {
         return this.faceCount;
      }

      public final void setFaceCount(int var1) {
         this.faceCount = var1;
      }

      public final boolean getCovered() {
         return this.covered;
      }

      public final void setCovered(boolean var1) {
         this.covered = var1;
      }

      public final double current(double now) {
         return this.life > 0.0 ? this.level * Math.max(0.0, 1.0 - (now - this.born) / this.life) : (now - this.seen <= 2.0 ? this.level : 0.0);
      }
   }
}
