package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.api.vehicle.render.AfterburnerStyles;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AfterburnerPlumes {
   @NotNull
   public static final AfterburnerPlumes INSTANCE = new AfterburnerPlumes();
   public static final double CHAMBER_IGNITE_TICKS = 3.0;
   public static final double CHAMBER_COOL_TICKS = 10.0;
   public static final double PLUME_EXTEND_TICKS = 6.0;
   public static final double PLUME_RETRACT_TICKS = 6.0;
   public static final double CHAMBER_PLUME_THRESHOLD = 0.35;
   public static final double FLAT_CAVITY_THRESHOLD = 0.08;
   public static final double FLAT_DISC_OFFSET = 0.015;
   private static final double IGNITION_TICKS = 5.0;
   private static final int MAX_PLUMES = 128;
   public static final int RADIAL_SEGMENTS = 12;
   private static final int SHEATH_BANDS = 24;
   private static final int CORE_BANDS = 8;
   public static final float DIAMOND_V_OFFSET = 2.0F;
   public static final float DIAMOND_CORE_V_OFFSET = 4.0F;
   public static final float DIAMOND_WAIST_V = 2.38F;
   @NotNull
   private static final double[] DIAMOND_KNOTS;
   private static final int MAX_VOL_QUADS = 16000;
   private static final int VOL_QUAD_FLOATS = 36;
   private static final int MAX_SMOKE_QUADS = 1024;
   private static final int SMOKE_QUAD_FLOATS = 20;
   private static final int FULL_BRIGHT = 15728880;
   @NotNull
   private static final double[] COS_RING;
   @NotNull
   private static final double[] SIN_RING;
   @NotNull
   private static final HashMap<Long, AfterburnerPlumes.Plume> plumes;
   @NotNull
   private static final ArrayList<AfterburnerPlumes.Plume> orderedScratch;
   @Nullable
   private static Object level;
   @NotNull
   private static final float[] volQuads;
   private static int volQuadCount;
   @NotNull
   private static final float[] smokeQuads;
   private static int smokeQuadCount;
   @NotNull
   private static final Comparator<AfterburnerPlumes.Plume> DIST_DESC;
   @JvmField
   @NotNull
   public static final float[] DEFAULT_PALETTE;
   @Nullable
   private static ShaderInstance shader;
   @Nullable
   private static ShaderInstance afterburnerShader;

   private AfterburnerPlumes() {
   }

   @JvmStatic
   @NotNull
   public static final Pair<Double, Double> advanceStaging$superbwarfare(boolean active, double dtTicks, double chamberGlow, double plumeIntensity) {
      double dt = !Double.isInfinite(dtTicks) && !Double.isNaN(dtTicks) ? RangesKt.coerceIn(dtTicks, 0.0, 4.0) : 0.0;
      double chamber = RangesKt.coerceIn(chamberGlow, 0.0, 1.0);
      double plume = RangesKt.coerceIn(plumeIntensity, 0.0, 1.0);
      if (active) {
         chamber = Math.min(1.0, chamber + dt / 3.0);
         if (chamber >= 0.35) {
            plume = Math.min(1.0, plume + dt / 6.0);
         }
      } else {
         plume = Math.max(0.0, plume - dt / 6.0);
         double coolRate = plume > 0.25 ? 0.5 : 1.0;
         chamber = Math.max(0.0, chamber - dt * coolRate / 10.0);
      }

      return TuplesKt.to(chamber, plume);
   }

   @JvmStatic
   public static final boolean isRecessedCavity$superbwarfare(double cavityDepth) {
      return Double.isInfinite(cavityDepth) || Double.isNaN(cavityDepth) || cavityDepth < 0.0 || cavityDepth >= 0.08;
   }

   @JvmStatic
   @NotNull
   public static final AfterburnerPlumes.ChamberSpan chamberSpan$superbwarfare(double inset, double radius, double cavityDepth) {
      double a = !Double.isInfinite(inset) && !Double.isNaN(inset) ? RangesKt.coerceIn(inset, 0.0, 1.0) : 0.0;
      double r = RangesKt.coerceIn(radius, 0.1, 1.5);
      if (!isRecessedCavity$superbwarfare(cavityDepth)) {
         double s = a + 0.015;
         return new AfterburnerPlumes.ChamberSpan(s, s, true);
      } else {
         double var10000;
         if (a > 0.02) {
            var10000 = a;
         } else {
            double var12 = 0.08;
            Double var15 = cavityDepth;
            double it = var15.doubleValue();
            int $i$a$_takeIf_AfterburnerPlumes$chamberSpan$end$1 = 0;
            Double var24 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var15 : null;
            double var14 = var24 != null ? var24 : r * 0.55;
            it = r * 0.85;
            var14 = Math.min(var14, it);
            var10000 = Math.max(var12, var14);
         }

         double end = var10000;
         return new AfterburnerPlumes.ChamberSpan(0.0, end, false);
      }
   }

   @JvmStatic
   public static final int diamondCountForTier$superbwarfare(int tier, @Nullable Integer styleDiamonds) {
      return tier == 0
         ? 0
         : (tier == 1 ? 3 : (tier == 2 ? 5 : (tier == 3 ? 6 : (tier >= 4 ? 7 : RangesKt.coerceIn(styleDiamonds != null ? styleDiamonds : 5, 0, 7)))));
   }

   @JvmStatic
   public static final double daylightScale$superbwarfare(float skyDarken) {
      double sky = !Float.isInfinite(skyDarken) && !Float.isNaN(skyDarken) ? RangesKt.coerceIn(skyDarken, 0.2, 1.0) : 1.0;
      double dayFactor = (sky - 0.2) / 0.8;
      return 1.0 - 0.42 * dayFactor;
   }

   @JvmStatic
   public static final double sheathRadiusAt$superbwarfare(double radius, double t, double spread) {
      double u = RangesKt.coerceIn(t, 0.0, 1.0);
      double swell = u < 0.08 ? 0.88 + 0.08 * (u / 0.08) : 0.96 * Math.pow(RangesKt.coerceAtLeast(1.0 - (u - 0.08) / 0.92, 0.0), 0.82);
      double widening = RangesKt.coerceIn(spread, 0.0, 0.8) * 0.28 * u * (1.0 - u);
      return radius * Math.max(0.035, swell + widening);
   }

   @JvmStatic
   public static final double thrusterWaveFactor$superbwarfare(double t, int diamondCount, double time, double seed) {
      double u = RangesKt.coerceIn(t, 0.0, 1.0);
      double envelope = RangesKt.coerceAtLeast(Math.sin(Math.PI * u), 0.0) * (1.0 - 0.45 * u);
      double cells = diamondCount > 0 ? Math.sin(u * diamondCount * 2.0 * Math.PI) * 0.065 : 0.0;
      double stream = Math.sin(u * 20.0 - time * 3.8 + seed) * 0.055 + Math.sin(u * 34.0 - time * 6.4 + seed * 1.3) * 0.028;
      return 1.0 + envelope * (cells + stream);
   }

   @JvmStatic
   @NotNull
   public static final double[] diamondCenters$superbwarfare(double radius, double length, int count, double regularity, double time, double seed) {
      if (count > 0 && !(length <= radius * 0.8)) {
         double first = radius * 0.82;
         double maxEnd = length * 0.84;
         double usable = RangesKt.coerceAtLeast(maxEnd - first, 0.0);
         int gaps = Math.max(1, count - 1);
         double baseStep = RangesKt.coerceIn(usable / gaps, radius * 0.95, radius * 1.62) * (1.0 + 0.03 * (1.0 - regularity) * Math.sin(time * 0.9 + seed));
         double[] out = new double[count];
         int written = 0;
         double cursor = first;

         for (int n = 0; n < count; n++) {
            double vib = radius * (0.018 + 0.045 * (1.0 - regularity)) * Math.sin(time * 6.5 + n * 2.1 + seed);
            double c = cursor + vib;
            if (c > length * 0.88) {
               break;
            }

            out[written++] = c;
            cursor += baseStep * Math.pow(0.95, n);
         }

         double[] var10000;
         if (written == count) {
            var10000 = out;
         } else {
            var10000 = Arrays.copyOf(out, written);
            Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
         }

         return var10000;
      } else {
         return new double[0];
      }
   }

   @JvmStatic
   public static final double shockCellModulation$superbwarfare(double sPastLip, @NotNull double[] centers, double radius) {
      Intrinsics.checkNotNullParameter(centers, "centers");
      if (centers.length != 0 && !(radius <= 0.0)) {
         double nearest = Double.POSITIVE_INFINITY;
         int halfCell = 0;

         for (int var8 = centers.length; halfCell < var8; halfCell++) {
            double c = centers[halfCell];
            double d = Math.abs(sPastLip - c);
            if (d < nearest) {
               nearest = d;
            }
         }

         double halfCellx = radius * 0.56;
         double proximity = 1.0 - RangesKt.coerceIn(nearest / halfCellx, 0.0, 1.0);
         return 0.66 + 0.42 * proximity * proximity;
      } else {
         return 1.0;
      }
   }

   @JvmStatic
   @NotNull
   public static final Pair<Double, Double> diamondDimensions$superbwarfare(double radius, double sheathRadius, double step, double crisp, int index) {
      double rawWaist = radius * (0.74 - 0.03 * crisp) * RangesKt.coerceAtLeast(1.0 - 0.065 * index, 0.45);
      double waist = RangesKt.coerceAtLeast(Math.min(rawWaist, sheathRadius * 0.88), radius * 0.14);
      double totalLen = RangesKt.coerceAtLeast(Math.min(step * 0.92, waist * 1.72), radius * 0.28);
      return TuplesKt.to(waist, totalLen);
   }

   @JvmStatic
   public static final double diamondProfile$superbwarfare(double u) {
      if (!(u <= 0.0) && !(u >= 1.0)) {
         double var10000;
         if (u < 0.38) {
            double t = u / 0.38;
            var10000 = 0.02 + 0.98 * (Math.pow(t, 0.95) * 0.44 + Math.pow(Math.sin(t * Math.PI * 0.5), 1.05) * 0.56);
         } else {
            double t = (u - 0.38) / 0.62;
            var10000 = 0.02 + 0.98 * (Math.pow(1.0 - t, 1.25) * 0.44 + Math.pow(Math.cos(t * Math.PI * 0.5), 1.25) * 0.56);
         }

         return var10000;
      } else {
         return 0.02;
      }
   }

   @JvmStatic
   public static final void submit(
      int entityId, int outlet, double x, double y, double z, double dx, double dy, double dz, double nozzleRadius, boolean active, double time
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, null, 0.0, 1.0);
   }

   @JvmStatic
   public static final void submit(
      int entityId,
      int outlet,
      double x,
      double y,
      double z,
      double dx,
      double dy,
      double dz,
      double nozzleRadius,
      boolean active,
      double time,
      @Nullable float[] palette,
      double throttle,
      double hazeScale
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, 0.0);
   }

   @JvmStatic
   public static final void submit(
      int entityId,
      int outlet,
      double x,
      double y,
      double z,
      double dx,
      double dy,
      double dz,
      double nozzleRadius,
      boolean active,
      double time,
      @Nullable float[] palette,
      double throttle,
      double hazeScale,
      double exitInset
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, exitInset, -1);
   }

   @JvmStatic
   public static final void submit(
      int entityId,
      int outlet,
      double x,
      double y,
      double z,
      double dx,
      double dy,
      double dz,
      double nozzleRadius,
      boolean active,
      double time,
      @Nullable float[] palette,
      double throttle,
      double hazeScale,
      double exitInset,
      int eraTier
   ) {
      submit(entityId, outlet, x, y, z, dx, dy, dz, nozzleRadius, active, time, palette, throttle, hazeScale, exitInset, eraTier, -1.0);
   }

   @JvmStatic
   public static final void submit(
      int entityId,
      int outlet,
      double x,
      double y,
      double z,
      double dx,
      double dy,
      double dz,
      double nozzleRadius,
      boolean active,
      double time,
      @Nullable float[] palette,
      double throttle,
      double hazeScale,
      double exitInset,
      int eraTier,
      double cavityDepth
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != level) {
         plumes.clear();
         level = mc.level;
      }

      double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (length > 1.0E-6
         && !Double.isInfinite(x)
         && !Double.isNaN(x)
         && !Double.isInfinite(y)
         && !Double.isNaN(y)
         && !Double.isInfinite(z)
         && !Double.isNaN(z)) {
         long key = (long)entityId << 8 | outlet & 255L;
         AfterburnerPlumes.Plume var10000 = plumes.get(key);
         if (var10000 == null) {
            AfterburnerPlumes $this$submit_u24lambda_u242 = INSTANCE;
            int $i$a$_run_AfterburnerPlumes$submit$plume$1 = 0;
            if (plumes.size() >= 128) {
               return;
            }

            AfterburnerPlumes.Plume var39 = new AfterburnerPlumes.Plume();
            int $i$a$_also_AfterburnerPlumes$submit$plume$1$1 = 0;
            Long thrust = key;
            plumes.put(thrust, var39);
            var10000 = var39;
         }

         AfterburnerPlumes.Plume plume = var10000;
         plume.setX(x);
         plume.setY(y);
         plume.setZ(z);
         plume.setDx(dx / length);
         plume.setDy(dy / length);
         plume.setDz(dz / length);
         plume.setRadius(RangesKt.coerceIn(nozzleRadius, 0.1, 1.5));
         plume.setInset(!Double.isInfinite(exitInset) && !Double.isNaN(exitInset) ? RangesKt.coerceIn(exitInset, 0.0, 1.0) : 0.0);
         plume.setCavityDepth(!Double.isInfinite(cavityDepth) && !Double.isNaN(cavityDepth) ? cavityDepth : -1.0);
         if (active && !plume.getActive() && plume.getIntensity() < 0.35) {
            plume.setIgnitedAt(time);
         }

         plume.setActive(active);
         double step = Double.isNaN(plume.getClock()) ? 0.0 : RangesKt.coerceIn(time - plume.getClock(), 0.0, 4.0);
         plume.setClock(time);
         Pair var50 = advanceStaging$superbwarfare(active, step, plume.getChamberGlow(), plume.getIntensity());
         double nextChamber = ((Number)var50.component1()).doubleValue();
         double nextPlume = ((Number)var50.component2()).doubleValue();
         plume.setChamberGlow(nextChamber);
         plume.setIntensity(nextPlume);
         plume.setTier((0 <= eraTier ? eraTier < 5 : false) ? eraTier : -1);
         plume.palette(palette, plume.getTier());
         plume.setHazeScale(!Double.isInfinite(hazeScale) && !Double.isNaN(hazeScale) ? RangesKt.coerceIn(hazeScale, 0.0, 2.0) : 1.0);
         double thrust = !Double.isInfinite(throttle) && !Double.isNaN(throttle) ? RangesKt.coerceIn(throttle, 0.0, 1.0) : 0.0;
         plume.setThrottle(thrust);
         double suppression = Math.max(plume.getIntensity(), plume.getChamberGlow() * 0.4);
         plume.setHazeTarget((0.25 + 0.75 * thrust) * Math.pow(1.0 - suppression, 2.0));
         plume.setHaze(plume.getHaze() + (plume.getHazeTarget() - plume.getHaze()) * Math.min(1.0, step / 8.0));
         plume.setSeenAt(time);
         double glowStrength = Math.max(plume.getIntensity(), plume.getChamberGlow() * 0.45);
         if (glowStrength > 0.02) {
            double back = plume.getInset() + plume.getRadius() * (0.6 + 2.4 * plume.getIntensity());
            FxLights.sustain(
               key | 4683743612465315840L,
               x + plume.getDx() * back,
               y + plume.getDy() * back,
               z + plume.getDz() * back,
               2.5 + 6.0 * glowStrength,
               15.0 * glowStrength,
               1.25,
               1.0F,
               0.52F,
               0.24F
            );
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onRender_1(@NotNull RenderLevelStageEvent event) {
      INSTANCE.onRender(event);
   }

   public final void onRender(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_PARTICLES)) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel world = mc.level;
            if (world != level) {
               plumes.clear();
               level = world;
            } else if (!plumes.isEmpty()) {
               double time = (double)world.getGameTime() + event.getPartialTick();
               plumes.values().removeIf(_a0 -> AfterburnerPlumes.onRender$lambda$3(time, (AfterburnerPlumes.Plume)_a0));
               Vec3 cam = event.getCamera().getPosition();
               volQuadCount = 0;
               smokeQuadCount = 0;
               AfterburnerPlumes.HeatHaze var10000 = AfterburnerPlumes.HeatHaze.INSTANCE;
               Intrinsics.checkNotNull(mc);
               Collection var10003 = plumes.values();
               Intrinsics.checkNotNullExpressionValue(var10003, "<get-values>(...)");
               var10000.render(mc, event, var10003, time);
               orderedScratch.clear();

               for (Object var18 : plumes.values()) {
                  Intrinsics.checkNotNullExpressionValue(var18, "next(...)");
                  AfterburnerPlumes.Plume p = (AfterburnerPlumes.Plume)var18;
                  if (p.getIntensity() > 0.005 || p.getChamberGlow() > 0.01 || time - p.getIgnitedAt() < 5.0) {
                     double dx = p.getX() - cam.x;
                     double dy = p.getY() - cam.y;
                     double dz = p.getZ() - cam.z;
                     p.setCamDistSq(dx * dx + dy * dy + dz * dz);
                     orderedScratch.add(p);
                  }
               }

               if (!orderedScratch.isEmpty()) {
                  CollectionsKt.sortWith(orderedScratch, DIST_DESC);
                  TextureAtlasSprite[] soot = BlastSprites.INSTANCE.sootFrames();
                  double dayScale = daylightScale$superbwarfare(world.getSkyDarken(event.getPartialTick()));
                  int k = 0;

                  for (int var17 = orderedScratch.size(); k < var17; k++) {
                     Object var10001 = orderedScratch.get(k);
                     Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                     this.emit((AfterburnerPlumes.Plume)var10001, time, cam.x, cam.y, cam.z, soot, dayScale);
                  }

                  if (smokeQuadCount > 0) {
                     this.drawSmoke(mc, event);
                  }

                  if (volQuadCount > 0) {
                     this.drawVolumetric(mc, event);
                  }
               }
            }
         }
      }
   }

   private final void emit(AfterburnerPlumes.Plume p, double time, double cx, double cy, double cz, TextureAtlasSprite[] soot, double dayScale) {
      double r = p.getRadius();
      double i = p.getIntensity();
      double chamber = p.getChamberGlow();
      double ox = p.getX() - cx;
      double oy = p.getY() - cy;
      double oz = p.getZ() - cz;
      double dx = p.getDx();
      double dy = p.getDy();
      double dz = p.getDz();
      double rx = 0.0;
      double ry = 0.0;
      double rz = 0.0;
      if (Math.abs(dy) < 0.92) {
         rx = dz;
         ry = 0.0;
         rz = -dx;
      } else {
         rx = 0.0;
         ry = -dz;
         rz = dy;
      }

      double rl = RangesKt.coerceAtLeast(Math.sqrt(rx * rx + ry * ry + rz * rz), 1.0E-6);
      rx /= rl;
      ry /= rl;
      rz /= rl;
      double ux = dy * rz - dz * ry;
      double uy = dz * rx - dx * rz;
      double uz = dx * ry - dy * rx;
      double a = p.getInset();
      AfterburnerStyles.Style st = p.getTier() >= 0 ? AfterburnerStyles.of(p.getTier(), Math.max(i, 0.05), p.getThrottle()) : null;
      double rag = st != null ? st.getRaggedness() : 0.05;
      double crisp = st != null ? st.getDiamondCrispness() : 0.72;
      double regular = st != null ? st.getDiamondRegularity() : 0.78;
      double gain = st != null ? st.getBodyGain() : 1.0;
      double smoke = st != null ? st.getSmoke() : 0.0;
      double sinceIgnition = time - p.getIgnitedAt();
      double ignition = (0.0 <= sinceIgnition ? sinceIgnition <= 5.0 : false) ? 1.0 - sinceIgnition / 5.0 : 0.0;
      double flicker = 1.0
         + (st != null ? st.getFlicker() : 0.7) * (0.032 * Math.sin(time * 2.9 + p.getSeed()) + 0.024 * Math.sin(time * 5.7 + p.getSeed() * 1.7))
         + (st != null ? st.getLengthNoise() : 0.0) * (0.55 * Math.sin(time * 11.3 + p.getSeed() * 2.1) + 0.35 * Math.sin(time * 17.9 + p.getSeed() * 0.3));
      double baseLenFactor = p.getTier() >= 3 ? 12.2 : (p.getTier() == 2 ? 12.8 : (p.getTier() == 1 ? 11.6 : (p.getTier() == 0 ? 10.6 : 12.2)));
      double length = r * baseLenFactor * (0.28 + 0.72 * i) * (1.0 + 0.16 * ignition) * flicker * (st != null ? st.getLengthScale() : 1.0);
      float[] pal = p.getPalette();
      boolean modernBlue = p.getTier() >= 3;
      int dCount = diamondCountForTier$superbwarfare(p.getTier(), st != null ? st.getDiamonds() : null);
      double chamberDay = 0.78 + 0.22 * dayScale;
      double coreDay = 0.64 + 0.36 * dayScale;
      double diamondDay = 0.68 + 0.32 * dayScale;
      double sheathAlphaDay = 0.55 + 0.45 * dayScale;
      if (smoke > 0.5 && i > 0.05 && soot != null && soot.length != 0) {
         this.emitT0Smoke(p, time, ox, oy, oz, a, length, r, i, smoke, soot);
      }

      if (chamber > 0.01) {
         AfterburnerPlumes.ChamberSpan span = chamberSpan$superbwarfare(a, r, p.getCavityDepth());
         double ember = this.smooth(chamber) * chamberDay;
         double heat = 0.45 + 0.55 * i;
         double chR = RangesKt.coerceIn(1.0 * ember, 0.0, 1.0);
         double chG = RangesKt.coerceIn((0.3 + 0.42 * heat) * ember, 0.0, 1.0);
         double chB = RangesKt.coerceIn((0.06 + 0.24 * heat) * ember, 0.0, 1.0);
         if (span.getFlatDisc()) {
            emitDisc$default(
               this,
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               rx,
               ry,
               rz,
               ux,
               uy,
               uz,
               span.getStartS(),
               r * 0.86,
               chR * 1.05,
               chG * 0.92,
               chB * 0.85,
               0.22 * ember,
               0.0F,
               262144,
               null
            );
            this.emitRing(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               rx,
               ry,
               rz,
               ux,
               uy,
               uz,
               span.getStartS() + 0.004,
               r * 0.42,
               r * 0.74,
               1.0 * ember,
               (0.68 + 0.22 * heat) * ember,
               (0.3 + 0.25 * heat) * ember,
               0.06 * ember
            );
         } else {
            double linerLen = Math.max(0.08, span.getEndS() - span.getStartS());
            this.emitFrustum(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               rx,
               ry,
               rz,
               ux,
               uy,
               uz,
               span.getStartS(),
               span.getStartS() + linerLen,
               r * 0.84,
               r * 0.92,
               0.3F,
               0.55F,
               chR * 0.85,
               chG * 0.65,
               chB * 0.45,
               0.16 * ember,
               chR * 0.95,
               chG * 0.8,
               chB * 0.62,
               0.08 * ember,
               0.45
            );
            double ringS = span.getStartS() + linerLen * 0.35;
            emitDisc$default(
               this, ox, oy, oz, dx, dy, dz, rx, ry, rz, ux, uy, uz, ringS, r * 0.78, chR * 0.95, chG * 0.75, chB * 0.55, 0.14 * ember, 0.0F, 262144, null
            );
            this.emitRing(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               rx,
               ry,
               rz,
               ux,
               uy,
               uz,
               ringS + 0.015,
               r * 0.36,
               r * 0.68,
               1.0 * ember,
               (0.72 + 0.2 * heat) * ember,
               (0.34 + 0.25 * heat) * ember,
               0.04 * ember
            );
         }
      }

      if (ignition > 0.01) {
         double burstStart = Math.max(0.0, a - r * 0.05);
         double burstLen = r * (1.5 + 2.2 * (1.0 - ignition));
         double burstRad = r * (0.95 + 0.55 * (1.0 - ignition));
         double bGain = ignition * 0.74 * (0.72 + 0.28 * dayScale);
         this.emitFrustum(
            ox,
            oy,
            oz,
            dx,
            dy,
            dz,
            rx,
            ry,
            rz,
            ux,
            uy,
            uz,
            burstStart,
            burstStart + burstLen,
            r * 0.86,
            burstRad,
            0.08F,
            0.88F,
            1.0 * bGain,
            0.72 * bGain,
            0.36 * bGain,
            0.02 * bGain,
            0.95 * bGain,
            0.44 * bGain,
            0.16 * bGain,
            0.0,
            0.22
         );
      }

      if (!(i <= 0.005)) {
         double ringLevel = RangesKt.coerceIn((i - 0.35) / 0.5, 0.0, 1.0);
         double[] centers = ringLevel > 0.01 && dCount > 0 ? diamondCenters$superbwarfare(r, length, dCount, regular, time, p.getSeed()) : new double[0];
         double sheathStart = Math.max(0.0, a - r * 0.15);
         double sheathEnd = a + length;
         double sheathSpan = Math.max(0.05, sheathEnd - sheathStart);
         double spread = st != null ? st.getSpread() : 0.0;
         double sheathGain = (modernBlue ? 0.38 : 0.36) * i * gain * dayScale;
         double shR0 = modernBlue ? pal[3] * 0.72 + 0.1 : pal[3];
         double shG0 = modernBlue ? pal[4] * 0.78 + 0.06 : pal[4];
         double shB0 = modernBlue ? Math.min(1.0, pal[5] * 1.15 + 0.14) : pal[5];
         double shR1 = modernBlue ? pal[6] * 0.76 + 0.14 : pal[6];
         double shG1 = modernBlue ? pal[7] * 0.68 + 0.08 : pal[7];
         double shB1 = modernBlue ? Math.min(1.0, pal[8] * 1.05 + 0.18) : pal[8];
         double dayAlphaBoost = 0.032 + 0.024 * RangesKt.coerceIn((1.0 - dayScale) / 0.42, 0.0, 1.0);

         for (int b = 0; b < 24; b++) {
            double t0 = (double)b / 24;
            double t1 = (double)(b + 1) / 24;
            double s0 = sheathStart + sheathSpan * t0;
            double s1 = sheathStart + sheathSpan * t1;
            double jitter0 = (1.0 + rag * 0.35 * Math.sin(time * 5.6 + b * 1.7 + p.getSeed()))
               * thrusterWaveFactor$superbwarfare(t0, dCount, time, p.getSeed());
            double jitter1 = (1.0 + rag * 0.35 * Math.sin(time * 5.6 + (b + 1) * 1.7 + p.getSeed()))
               * thrusterWaveFactor$superbwarfare(t1, dCount, time, p.getSeed());
            double rad0 = sheathRadiusAt$superbwarfare(r, t0, spread) * jitter0;
            double rad1 = sheathRadiusAt$superbwarfare(r, t1, spread) * jitter1;
            double cell0 = centers.length != 0 ? shockCellModulation$superbwarfare(s0 - a, centers, r) : 1.0;
            double cell1 = centers.length != 0 ? shockCellModulation$superbwarfare(s1 - a, centers, r) : 1.0;
            double f0 = Math.pow(1.0 - t0, 1.05) * sheathGain * cell0;
            double f1 = Math.pow(1.0 - t1, 1.05) * sheathGain * cell1;
            double w0 = 1.0 - t0;
            double w1 = 1.0 - t1;
            double r0 = (shR1 + (shR0 - shR1) * w0) * f0;
            double g0 = (shG1 + (shG0 - shG1) * w0) * f0;
            double b0 = (shB1 + (shB0 - shB1) * w0) * f0;
            double r1 = (shR1 + (shR0 - shR1) * w1) * f1;
            double g1 = (shG1 + (shG0 - shG1) * w1) * f1;
            double b1 = (shB1 + (shB0 - shB1) * w1) * f1;
            double a0 = RangesKt.coerceIn(dayAlphaBoost * Math.pow(1.0 - t0, 1.3) * i, 0.0, 0.075);
            double a1 = RangesKt.coerceIn(dayAlphaBoost * Math.pow(1.0 - t1, 1.3) * i, 0.0, 0.075);
            this.emitFrustum(ox, oy, oz, dx, dy, dz, rx, ry, rz, ux, uy, uz, s0, s1, rad0, rad1, (float)t0, (float)t1, r0, g0, b0, a0, r1, g1, b1, a1, 0.05);
         }

         double coreStart = Math.max(0.0, a - r * 0.1);
         boolean hasDiamonds = centers.length != 0;
         double dmDay = 0.5 + 0.5 * RangesKt.coerceIn((dayScale - 0.58) / 0.42, 0.0, 1.0);
         double coreLen = hasDiamonds ? length * 0.74 : length * 0.54;
         double coreR = modernBlue ? 0.88 : pal[0];
         double coreG = modernBlue ? 0.44 : pal[1] * 0.78;
         double coreB = modernBlue ? 0.32 : pal[2] * 0.55;
         double coreGain = (hasDiamonds ? 0.19 : 0.54) * i * gain * (hasDiamonds ? dmDay : coreDay);
         double coreBaseRadius = hasDiamonds ? 0.38 : 0.52;

         for (int b = 0; b < 8; b++) {
            double t0 = (double)b / 8;
            double t1 = (double)(b + 1) / 8;
            double s0 = coreStart + coreLen * t0;
            double s1 = coreStart + coreLen * t1;
            double corePulse0 = 1.0 + 0.04 * Math.sin(t0 * 18.0 - time * 4.5 + p.getSeed());
            double corePulse1 = 1.0 + 0.04 * Math.sin(t1 * 18.0 - time * 4.5 + p.getSeed());
            double rad0 = r * (coreBaseRadius * Math.pow(1.0 - t0, 1.05) + 0.035) * flicker * corePulse0;
            double rad1 = r * (coreBaseRadius * Math.pow(1.0 - t1, 1.05) + 0.035) * flicker * corePulse1;
            double f0 = Math.pow(1.0 - t0, 1.25) * coreGain;
            double f1 = Math.pow(1.0 - t1, 1.25) * coreGain;
            this.emitFrustum(
               ox,
               oy,
               oz,
               dx,
               dy,
               dz,
               rx,
               ry,
               rz,
               ux,
               uy,
               uz,
               s0,
               s1,
               rad0,
               rad1,
               (float)(0.04 + 0.9 * t0),
               (float)(0.04 + 0.9 * t1),
               coreR * f0,
               coreG * f0,
               coreB * f0,
               0.012 * f0,
               coreR * f1,
               coreG * f1,
               coreB * f1,
               0.012 * f1,
               0.0
            );
         }

         if (centers.length != 0) {
            double haloR = modernBlue ? 0.76 + 0.24 * pal[9] : 0.65 + 0.35 * pal[9];
            double haloG = modernBlue ? 0.3192 + 0.24 * pal[10] : 0.312 + 0.35 * pal[10];
            double haloB = modernBlue ? 0.16720000000000002 + 0.24 * pal[11] : 0.09100000000000001 + 0.35 * pal[11];
            double hotR = 1.0;
            double hotG = modernBlue ? 0.88 : 0.91;
            double hotB = modernBlue ? 0.76 : 0.62;
            double[] knots = DIAMOND_KNOTS;
            int n = 0;

            for (int var213 = centers.length; n < var213; n += 1) {
               double c = centers[n];
               double step = n + 1 < centers.length
                  ? RangesKt.coerceAtLeast(centers[n + 1] - c, r * 0.75)
                  : (n > 0 ? RangesKt.coerceAtLeast(c - centers[n - 1], r * 0.75) : r * 1.2);
               double frac = RangesKt.coerceIn(c / length, 0.0, 1.0);
               double decay = RangesKt.coerceAtLeast(1.0 - 0.105 * n, 0.24) * (1.0 - frac * 0.34);
               double shimmer = 0.96
                  + 0.04 * Math.sin(time * 8.4 + n * 2.3 + p.getSeed() * 0.7)
                  - 0.12 * (1.0 - regular) * (0.5 - 0.5 * Math.sin(time * 4.7 + n * 1.9 + p.getSeed()));
               double kHalo = (0.36 + 0.17 * crisp) * ringLevel * decay * shimmer * dmDay;
               double kHot = (0.4 + 0.2 * crisp) * ringLevel * decay * shimmer * dmDay;
               double sheathR = sheathRadiusAt$superbwarfare(r, frac, spread);
               Pair var154 = diamondDimensions$superbwarfare(r, sheathR, step, crisp, n);
               double waist = ((Number)var154.component1()).doubleValue();
               double totalLen = ((Number)var154.component2()).doubleValue();
               double sStart = a + c - totalLen * 0.38;
               int j = 0;

               for (int var162 = knots.length - 1; j < var162; j += 1) {
                  double u0 = knots[j];
                  double u1 = knots[j + 1];
                  double rad0 = waist * diamondProfile$superbwarfare(u0);
                  double rad1 = waist * diamondProfile$superbwarfare(u1);
                  double g0 = 0.35 + 0.65 * Math.pow(RangesKt.coerceAtLeast(Math.sin(u0 * Math.PI), 0.0), 0.65);
                  double g1 = 0.35 + 0.65 * Math.pow(RangesKt.coerceAtLeast(Math.sin(u1 * Math.PI), 0.0), 0.65);
                  this.emitFrustum(
                     ox,
                     oy,
                     oz,
                     dx,
                     dy,
                     dz,
                     rx,
                     ry,
                     rz,
                     ux,
                     uy,
                     uz,
                     sStart + totalLen * u0,
                     sStart + totalLen * u1,
                     rad0,
                     rad1,
                     2.0F + (float)u0,
                     2.0F + (float)u1,
                     haloR * kHalo * g0,
                     haloG * kHalo * g0,
                     haloB * kHalo * g0,
                     0.032 * kHalo * g0,
                     haloR * kHalo * g1,
                     haloG * kHalo * g1,
                     haloB * kHalo * g1,
                     0.032 * kHalo * g1,
                     0.0
                  );
               }

               double cLen = totalLen * 0.64;
               double cStart = a + c - cLen * 0.38;
               double cWaist = waist * 0.58;
               int jx = 0;

               for (int var168 = knots.length - 1; jx < var168; jx += 1) {
                  double u0 = knots[jx];
                  double u1 = knots[jx + 1];
                  double rad0 = cWaist * diamondProfile$superbwarfare(u0);
                  double rad1 = cWaist * diamondProfile$superbwarfare(u1);
                  double g0 = 0.42 + 0.58 * Math.pow(RangesKt.coerceAtLeast(Math.sin(u0 * Math.PI), 0.0), 0.65);
                  double g1 = 0.42 + 0.58 * Math.pow(RangesKt.coerceAtLeast(Math.sin(u1 * Math.PI), 0.0), 0.65);
                  this.emitFrustum(
                     ox,
                     oy,
                     oz,
                     dx,
                     dy,
                     dz,
                     rx,
                     ry,
                     rz,
                     ux,
                     uy,
                     uz,
                     cStart + cLen * u0,
                     cStart + cLen * u1,
                     rad0,
                     rad1,
                     4.0F + (float)u0,
                     4.0F + (float)u1,
                     hotR * kHot * g0,
                     hotG * kHot * g0,
                     hotB * kHot * g0,
                     0.024 * kHot * g0,
                     hotR * kHot * g1,
                     hotG * kHot * g1,
                     hotB * kHot * g1,
                     0.024 * kHot * g1,
                     0.0
                  );
               }

               this.emitDisc(
                  ox,
                  oy,
                  oz,
                  dx,
                  dy,
                  dz,
                  rx,
                  ry,
                  rz,
                  ux,
                  uy,
                  uz,
                  a + c,
                  waist * 0.78,
                  hotR * kHot * 0.4,
                  hotG * kHot * 0.34,
                  hotB * kHot * 0.26,
                  0.014 * kHot,
                  2.38F
               );
            }
         }
      }
   }

   private final void emitFrustum(
      double ox,
      double oy,
      double oz,
      double dx,
      double dy,
      double dz,
      double rx,
      double ry,
      double rz,
      double ux,
      double uy,
      double uz,
      double s0,
      double s1,
      double rad0,
      double rad1,
      float v0,
      float v1,
      double r0,
      double g0,
      double b0,
      double a0,
      double r1,
      double g1,
      double b1,
      double a1,
      double facingBias
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r0 + g0 + b0 + a0 + r1 + g1 + b1 + a1 < 0.004)) {
            double len = RangesKt.coerceAtLeast(s1 - s0, 1.0E-4);
            double slope = (rad0 - rad1) / len;
            double invNormLen = 1.0 / Math.sqrt(1.0 + slope * slope);
            double ax = ox + dx * s0;
            double ay = oy + dy * s0;
            double az = oz + dz * s0;
            double bx = ox + dx * s1;
            double by = oy + dy * s1;
            double bz = oz + dz * s1;
            float fr0 = RangesKt.coerceIn((float)r0, 0.0F, 1.0F);
            float fg0 = RangesKt.coerceIn((float)g0, 0.0F, 1.0F);
            float fb0 = RangesKt.coerceIn((float)b0, 0.0F, 1.0F);
            float fa0 = RangesKt.coerceIn((float)a0, 0.0F, 1.0F);
            float fr1 = RangesKt.coerceIn((float)r1, 0.0F, 1.0F);
            float fg1 = RangesKt.coerceIn((float)g1, 0.0F, 1.0F);
            float fb1 = RangesKt.coerceIn((float)b1, 0.0F, 1.0F);
            float fa1 = RangesKt.coerceIn((float)a1, 0.0F, 1.0F);
            float[] q = volQuads;

            for (int k = 0; k < 12; k++) {
               double c0 = COS_RING[k];
               double sn0 = SIN_RING[k];
               double c1 = COS_RING[k + 1];
               double sn1 = SIN_RING[k + 1];
               double nx0 = rx * c0 + ux * sn0;
               double ny0 = ry * c0 + uy * sn0;
               double nz0 = rz * c0 + uz * sn0;
               double nx1 = rx * c1 + ux * sn1;
               double ny1 = ry * c1 + uy * sn1;
               double nz1 = rz * c1 + uz * sn1;
               double snx0 = (nx0 + dx * slope) * invNormLen;
               double sny0 = (ny0 + dy * slope) * invNormLen;
               double snz0 = (nz0 + dz * slope) * invNormLen;
               double snx1 = (nx1 + dx * slope) * invNormLen;
               double sny1 = (ny1 + dy * slope) * invNormLen;
               double snz1 = (nz1 + dz * slope) * invNormLen;
               double x00 = ax + nx0 * rad0;
               double y00 = ay + ny0 * rad0;
               double z00 = az + nz0 * rad0;
               double x01 = ax + nx1 * rad0;
               double y01 = ay + ny1 * rad0;
               double z01 = az + nz1 * rad0;
               double x11 = bx + nx1 * rad1;
               double y11 = by + ny1 * rad1;
               double z11 = bz + nz1 * rad1;
               double x10 = bx + nx0 * rad1;
               double y10 = by + ny0 * rad1;
               double z10 = bz + nz0 * rad1;
               float u00 = this.fresnelUv(x00, y00, z00, snx0, sny0, snz0, facingBias);
               float u01 = this.fresnelUv(x01, y01, z01, snx1, sny1, snz1, facingBias);
               float u11 = this.fresnelUv(x11, y11, z11, snx1, sny1, snz1, facingBias);
               float u10 = this.fresnelUv(x10, y10, z10, snx0, sny0, snz0, facingBias);
               int o = volQuadCount * 36;
               this.putVolVertex(q, o, x00, y00, z00, u00, v0, fr0, fg0, fb0, fa0);
               this.putVolVertex(q, o + 9, x01, y01, z01, u01, v0, fr0, fg0, fb0, fa0);
               this.putVolVertex(q, o + 18, x11, y11, z11, u11, v1, fr1, fg1, fb1, fa1);
               this.putVolVertex(q, o + 27, x10, y10, z10, u10, v1, fr1, fg1, fb1, fa1);
               int var142 = volQuadCount++;
            }
         }
      }
   }

   private final void emitDisc(
      double ox,
      double oy,
      double oz,
      double dx,
      double dy,
      double dz,
      double rx,
      double ry,
      double rz,
      double ux,
      double uy,
      double uz,
      double s,
      double radius,
      double r,
      double g,
      double b,
      double a,
      float vCoord
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r + g + b + a < 0.004)) {
            double cx = ox + dx * s;
            double cy = oy + dy * s;
            double cz = oz + dz * s;
            float fr = RangesKt.coerceIn((float)r, 0.0F, 1.0F);
            float fg = RangesKt.coerceIn((float)g, 0.0F, 1.0F);
            float fb = RangesKt.coerceIn((float)b, 0.0F, 1.0F);
            float fa = RangesKt.coerceIn((float)a, 0.0F, 1.0F);
            float[] q = volQuads;
            double innerR = radius * 0.04;

            for (int k = 0; k < 12; k++) {
               double c0 = COS_RING[k];
               double sn0 = SIN_RING[k];
               double c1 = COS_RING[k + 1];
               double sn1 = SIN_RING[k + 1];
               double nx0 = rx * c0 + ux * sn0;
               double ny0 = ry * c0 + uy * sn0;
               double nz0 = rz * c0 + uz * sn0;
               double nx1 = rx * c1 + ux * sn1;
               double ny1 = ry * c1 + uy * sn1;
               double nz1 = rz * c1 + uz * sn1;
               int o = volQuadCount * 36;
               this.putVolVertex(q, o, cx + nx0 * innerR, cy + ny0 * innerR, cz + nz0 * innerR, 0.5F, vCoord, fr, fg, fb, fa);
               this.putVolVertex(q, o + 9, cx + nx1 * innerR, cy + ny1 * innerR, cz + nz1 * innerR, 0.5F, vCoord, fr, fg, fb, fa);
               this.putVolVertex(q, o + 18, cx + nx1 * radius, cy + ny1 * radius, cz + nz1 * radius, 0.0F, vCoord, fr * 0.3F, fg * 0.2F, fb * 0.1F, 0.0F);
               this.putVolVertex(q, o + 27, cx + nx0 * radius, cy + ny0 * radius, cz + nz0 * radius, 0.0F, vCoord, fr * 0.3F, fg * 0.2F, fb * 0.1F, 0.0F);
               int var73 = volQuadCount++;
            }
         }
      }
   }

   // $VF: synthetic method
   static void emitDisc$default(
      AfterburnerPlumes var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      double var25,
      double var27,
      double var29,
      double var31,
      double var33,
      double var35,
      float var37,
      int var38,
      Object var39
   ) {
      if ((var38 & 262144) != 0) {
         var37 = 0.35F;
      }

      var0.emitDisc(var1, var3, var5, var7, var9, var11, var13, var15, var17, var19, var21, var23, var25, var27, var29, var31, var33, var35, var37);
   }

   private final void emitRing(
      double ox,
      double oy,
      double oz,
      double dx,
      double dy,
      double dz,
      double rx,
      double ry,
      double rz,
      double ux,
      double uy,
      double uz,
      double s,
      double innerRadius,
      double outerRadius,
      double r,
      double g,
      double b,
      double a
   ) {
      if (volQuadCount + 12 <= 16000) {
         if (!(r + g + b + a < 0.004)) {
            double cx = ox + dx * s;
            double cy = oy + dy * s;
            double cz = oz + dz * s;
            float fr = RangesKt.coerceIn((float)r, 0.0F, 1.0F);
            float fg = RangesKt.coerceIn((float)g, 0.0F, 1.0F);
            float fb = RangesKt.coerceIn((float)b, 0.0F, 1.0F);
            float fa = RangesKt.coerceIn((float)a, 0.0F, 1.0F);
            float[] q = volQuads;

            for (int k = 0; k < 12; k++) {
               double c0 = COS_RING[k];
               double sn0 = SIN_RING[k];
               double c1 = COS_RING[k + 1];
               double sn1 = SIN_RING[k + 1];
               double nx0 = rx * c0 + ux * sn0;
               double ny0 = ry * c0 + uy * sn0;
               double nz0 = rz * c0 + uz * sn0;
               double nx1 = rx * c1 + ux * sn1;
               double ny1 = ry * c1 + uy * sn1;
               double nz1 = rz * c1 + uz * sn1;
               int o = volQuadCount * 36;
               this.putVolVertex(q, o, cx + nx0 * innerRadius, cy + ny0 * innerRadius, cz + nz0 * innerRadius, 0.02F, 0.35F, fr, fg, fb, fa);
               this.putVolVertex(q, o + 9, cx + nx1 * innerRadius, cy + ny1 * innerRadius, cz + nz1 * innerRadius, 0.02F, 0.35F, fr, fg, fb, fa);
               this.putVolVertex(q, o + 18, cx + nx1 * outerRadius, cy + ny1 * outerRadius, cz + nz1 * outerRadius, 0.98F, 0.35F, fr, fg, fb, fa);
               this.putVolVertex(q, o + 27, cx + nx0 * outerRadius, cy + ny0 * outerRadius, cz + nz0 * outerRadius, 0.98F, 0.35F, fr, fg, fb, fa);
               int var72 = volQuadCount++;
            }
         }
      }
   }

   private final float fresnelUv(double vx, double vy, double vz, double nx, double ny, double nz, double bias) {
      double inv = 1.0 / RangesKt.coerceAtLeast(Math.sqrt(vx * vx + vy * vy + vz * vz), 1.0E-6);
      double ndotv = RangesKt.coerceIn(Math.abs((nx * -vx + ny * -vy + nz * -vz) * inv), 0.0, 1.0);
      return RangesKt.coerceIn((float)(0.5 * (bias + (1.0 - bias) * ndotv)), 0.0F, 0.5F);
   }

   private final void putVolVertex(float[] q, int o, double x, double y, double z, float u, float v, float r, float g, float b, float a) {
      q[o] = (float)x;
      q[o + 1] = (float)y;
      q[o + 2] = (float)z;
      q[o + 3] = u;
      q[o + 4] = v;
      q[o + 5] = r;
      q[o + 6] = g;
      q[o + 7] = b;
      q[o + 8] = a;
   }

   private final void emitT0Smoke(
      AfterburnerPlumes.Plume p,
      double time,
      double ox,
      double oy,
      double oz,
      double a,
      double length,
      double r,
      double i,
      double smoke,
      TextureAtlasSprite[] soot
   ) {
      double vx = -ox;
      double vy = -oy;
      double vz = -oz;
      double vl = RangesKt.coerceAtLeast(Math.sqrt(vx * vx + vy * vy + vz * vz), 1.0E-6);
      double sx = p.getDy() * vz - p.getDz() * vy;
      double sy = p.getDz() * vx - p.getDx() * vz;
      double sz = p.getDx() * vy - p.getDy() * vx;
      double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
      if (!(sl <= 1.0E-4 * vl)) {
         sx /= sl;
         sy /= sl;
         sz /= sl;
         double alongView = Math.abs((p.getDx() * vx + p.getDy() * vy + p.getDz() * vz) / vl);
         double side = RangesKt.coerceIn(1.0 - alongView * alongView, 0.0, 1.0);
         if (!(side <= 0.04)) {
            int puffs = 5;
            double drift = (time / 10.0 + p.getSeed() * 0.37) % 1.0;

            for (int k = 0; k < puffs; k++) {
               if (smokeQuadCount >= 1024) {
                  return;
               }

               double phase = ((double)k / puffs + drift) % 1.0;
               double centre = a + length * (0.65 + 1.15 * phase);
               double half = length * 0.22;
               double w0 = r * 1.35 * (0.75 + 1.25 * phase);
               double w1 = w0 * 1.12;
               double cover = (smoke - 0.5) * 0.55 * Math.pow(1.0 - phase, 1.25) * Math.min(1.0, phase * 5.0) * i * side;
               if (!(cover < 0.005)) {
                  double grey = 0.08 * cover;
                  double s0 = centre - half;
                  double s1 = centre + half;
                  double ax = ox + p.getDx() * s0;
                  double ay = oy + p.getDy() * s0;
                  double az = oz + p.getDz() * s0;
                  double bx = ox + p.getDx() * s1;
                  double by = oy + p.getDy() * s1;
                  double bz = oz + p.getDz() * s1;
                  TextureAtlasSprite sprite = soot[(k + (int)(time * 0.35)) % soot.length];
                  int o = smokeQuadCount * 20;
                  float[] q = smokeQuads;
                  q[o] = (float)(ax - sx * w0);
                  q[o + 1] = (float)(ay - sy * w0);
                  q[o + 2] = (float)(az - sz * w0);
                  q[o + 3] = (float)(ax + sx * w0);
                  q[o + 4] = (float)(ay + sy * w0);
                  q[o + 5] = (float)(az + sz * w0);
                  q[o + 6] = (float)(bx + sx * w1);
                  q[o + 7] = (float)(by + sy * w1);
                  q[o + 8] = (float)(bz + sz * w1);
                  q[o + 9] = (float)(bx - sx * w1);
                  q[o + 10] = (float)(by - sy * w1);
                  q[o + 11] = (float)(bz - sz * w1);
                  q[o + 12] = RangesKt.coerceIn((float)grey, 0.0F, 1.0F);
                  q[o + 13] = RangesKt.coerceIn((float)(grey * 0.95), 0.0F, 1.0F);
                  q[o + 14] = RangesKt.coerceIn((float)(grey * 0.9), 0.0F, 1.0F);
                  q[o + 15] = RangesKt.coerceIn((float)cover, 0.0F, 1.0F);
                  q[o + 16] = sprite.getU0();
                  q[o + 17] = sprite.getU1();
                  q[o + 18] = sprite.getV0();
                  q[o + 19] = sprite.getV1();
                  int var78 = smokeQuadCount++;
               }
            }
         }
      }
   }

   private final double smooth(double x) {
      double t = RangesKt.coerceIn(x, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   private final void drawVolumetric(Minecraft mc, RenderLevelStageEvent event) {
      if (afterburnerShader != null) {
         ShaderInstance program = afterburnerShader;
         PoseStack modelView = RenderSystem.getModelViewStack();
         modelView.pushPose();
         modelView.mulPoseMatrix(event.getPoseStack().last().pose());
         RenderSystem.applyModelViewMatrix();
         RenderSystem.setShader(() -> AfterburnerPlumes.drawVolumetric$lambda$6(program));
         program.safeGetUniform("GlowBoost").set(FxLights.glowBoost(mc.getFrameTime()));
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.depthMask(false);
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         BufferBuilder builder = Tesselator.getInstance().getBuilder();
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         float[] q = volQuads;
         int n = 0;

         for (int var8 = volQuadCount; n < var8; n++) {
            int base = n * 36;

            for (int v = 0; v < 4; v++) {
               int b = base + v * 9;
               builder.vertex(q[b], q[b + 1], q[b + 2]).uv(q[b + 3], q[b + 4]).color(q[b + 5], q[b + 6], q[b + 7], q[b + 8]).endVertex();
            }
         }

         BufferUploader.drawWithShader(builder.end());
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
      }
   }

   private final void drawSmoke(Minecraft mc, RenderLevelStageEvent event) {
      ShaderInstance var10000 = BlastEffects.getShader();
      if (var10000 != null) {
         ShaderInstance program = var10000;
         PoseStack modelView = RenderSystem.getModelViewStack();
         modelView.pushPose();
         modelView.mulPoseMatrix(event.getPoseStack().last().pose());
         RenderSystem.applyModelViewMatrix();
         mc.gameRenderer.lightTexture().turnOnLightLayer();
         RenderSystem.setShader(() -> AfterburnerPlumes.drawSmoke$lambda$7(program));
         program.safeGetUniform("GlowBoost").set(1.0F);
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.depthMask(false);
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         BufferBuilder builder = Tesselator.getInstance().getBuilder();
         builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
         float[] q = smokeQuads;
         int n = 0;

         for (int var8 = smokeQuadCount; n < var8; n++) {
            int o = n * 20;
            float r = q[o + 12];
            float g = q[o + 13];
            float b = q[o + 14];
            float a = q[o + 15];
            float u0 = q[o + 16];
            float u1 = q[o + 17];
            float v0 = q[o + 18];
            float v1 = q[o + 19];
            builder.vertex(q[o], q[o + 1], q[o + 2]).uv(u1, v1).color(r, g, b, a).uv2(15728880).endVertex();
            builder.vertex(q[o + 3], q[o + 4], q[o + 5]).uv(u1, v0).color(r, g, b, a).uv2(15728880).endVertex();
            builder.vertex(q[o + 6], q[o + 7], q[o + 8]).uv(u0, v0).color(r, g, b, a).uv2(15728880).endVertex();
            builder.vertex(q[o + 9], q[o + 10], q[o + 11]).uv(u0, v1).color(r, g, b, a).uv2(15728880).endVertex();
         }

         BufferUploader.drawWithShader(builder.end());
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         mc.gameRenderer.lightTexture().turnOffLightLayer();
         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
      }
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

   @Nullable
   public static final ShaderInstance getAfterburnerShader() {
      return afterburnerShader;
   }

   public static final void setAfterburnerShader(@Nullable ShaderInstance value) {
      afterburnerShader = value;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getAfterburnerShader$annotations() {
   }

   private static final boolean onRender$lambda$3(double $time, AfterburnerPlumes.Plume it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $time - it.getSeenAt() > 3.0;
   }

   private static final boolean onRender$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final int DIST_DESC$lambda$5(AfterburnerPlumes.Plume a, AfterburnerPlumes.Plume b) {
      return Double.compare(b.getCamDistSq(), a.getCamDistSq());
   }

   private static final ShaderInstance drawVolumetric$lambda$6(ShaderInstance $program) {
      Intrinsics.checkNotNullParameter($program, "$program");
      return $program;
   }

   private static final ShaderInstance drawSmoke$lambda$7(ShaderInstance $program) {
      Intrinsics.checkNotNullParameter($program, "$program");
      return $program;
   }

   static {
      double[] var0 = new double[]{0.0, 0.19, 0.38, 0.68, 1.0};
      DIAMOND_KNOTS = var0;
      int var3 = 0;

      double[] var1;
      for (var1 = new double[13]; var3 < 13; var3++) {
         var1[var3] = Math.cos(var3 * 2.0 * Math.PI / 12);
      }

      COS_RING = var1;
      int var4 = 0;

      for (var1 = new double[13]; var4 < 13; var4++) {
         var1[var4] = Math.sin(var4 * 2.0 * Math.PI / 12);
      }

      SIN_RING = var1;
      plumes = new HashMap<>();
      orderedScratch = new ArrayList<>(128);
      volQuads = new float[576000];
      smokeQuads = new float[20480];
      DIST_DESC = AfterburnerPlumes::DIST_DESC$lambda$5;
      float[] var5 = new float[]{0.95F, 0.78F, 0.5F, 1.0F, 0.7F, 0.32F, 1.0F, 0.36F, 0.1F, 1.0F, 0.76F, 0.46F};
      DEFAULT_PALETTE = var5;
   }

      public static final class ChamberSpan {
      private final double startS;
      private final double endS;
      private final boolean flatDisc;

      public ChamberSpan(double startS, double endS, boolean flatDisc) {
         this.startS = startS;
         this.endS = endS;
         this.flatDisc = flatDisc;
      }

      public final double getStartS() {
         return this.startS;
      }

      public final double getEndS() {
         return this.endS;
      }

      public final boolean getFlatDisc() {
         return this.flatDisc;
      }

      public final double component1() {
         return this.startS;
      }

      public final double component2() {
         return this.endS;
      }

      public final boolean component3() {
         return this.flatDisc;
      }

      @NotNull
      public final AfterburnerPlumes.ChamberSpan copy(double startS, double endS, boolean flatDisc) {
         return new AfterburnerPlumes.ChamberSpan(startS, endS, flatDisc);
      }

      // $VF: synthetic method
      public static AfterburnerPlumes.ChamberSpan copy$default(
         AfterburnerPlumes.ChamberSpan var0, double var1, double var3, boolean var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.startS;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.endS;
         }

         if ((var6 & 4) != 0) {
            var5 = var0.flatDisc;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "ChamberSpan(startS=" + this.startS + ", endS=" + this.endS + ", flatDisc=" + this.flatDisc + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.startS);
         result = result * 31 + Double.hashCode(this.endS);
         return result * 31 + Boolean.hashCode(this.flatDisc);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AfterburnerPlumes.ChamberSpan var2)) {
            return false;
         } else if (Double.compare(this.startS, var2.startS) != 0) {
            return false;
         } else {
            return Double.compare(this.endS, var2.endS) != 0 ? false : this.flatDisc == var2.flatDisc;
         }
      }
   }

         private static final class HeatHaze {
      @NotNull
      public static final AfterburnerPlumes.HeatHaze INSTANCE = new AfterburnerPlumes.HeatHaze();
      @Nullable
      private static TextureTarget copy;
      @NotNull
      private static final float[] q = new float[12288];
      private static int n;

      public final void render(@NotNull Minecraft mc, @NotNull RenderLevelStageEvent event, @NotNull Collection<AfterburnerPlumes.Plume> plumes, double time) {
         Intrinsics.checkNotNullParameter(mc, "mc");
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(plumes, "plumes");
         ShaderInstance var10000 = AfterburnerPlumes.getShader();
         if (var10000 != null) {
            ShaderInstance program = var10000;
            n = 0;
            Vec3 cam = event.getCamera().getPosition();
            double lx = event.getCamera().getLeftVector().x();
            double ly = event.getCamera().getLeftVector().y();
            double lz = event.getCamera().getLeftVector().z();
            double ux = event.getCamera().getUpVector().x();
            double uy = event.getCamera().getUpVector().y();
            double uz = event.getCamera().getUpVector().z();

            for (AfterburnerPlumes.Plume p : plumes) {
               double h = p.getHaze() * p.getHazeScale();
               if (!(h < 0.02)) {
                  double ox = p.getX() - cam.x;
                  double oy = p.getY() - cam.y;
                  double oz = p.getZ() - cam.z;
                  double dist2 = ox * ox + oy * oy + oz * oz;
                  if (!(dist2 > 25600.0)) {
                     double r = p.getRadius();
                     double vl = RangesKt.coerceAtLeast(Math.sqrt(dist2), 1.0E-6);
                     double sx = p.getDy() * -oz - p.getDz() * -oy;
                     double sy = p.getDz() * -ox - p.getDx() * -oz;
                     double sz = p.getDx() * -oy - p.getDy() * -ox;
                     double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                     double along = Math.abs((p.getDx() * -ox + p.getDy() * -oy + p.getDz() * -oz) / vl);
                     double side = RangesKt.coerceIn(1.0 - along * along, 0.0, 1.0);
                     if (sl > 1.0E-4 * vl && side > 0.02) {
                        sx /= sl;
                        sy /= sl;
                        sz /= sl;
                        double length = r * 10.0 + p.getInset();
                        int pieces = 4;

                        for (int k = 0; k < pieces; k++) {
                           double s0 = length * k / pieces;
                           double s1 = length * (k + 1) / pieces;
                           double w0 = r * (0.85 + 1.1 * k / pieces);
                           double w1 = r * (0.85 + 1.1 * (k + 1) / pieces);
                           double a0 = h * side * (1.0 - (double)k / pieces);
                           double a1 = h * side * (1.0 - (double)(k + 1) / pieces);
                           double ax = ox + p.getDx() * s0;
                           double ay = oy + p.getDy() * s0;
                           double az = oz + p.getDz() * s0;
                           double bx = ox + p.getDx() * s1;
                           double by = oy + p.getDy() * s1;
                           double bz = oz + p.getDz() * s1;
                           this.add(
                              ax - sx * w0,
                              ay - sy * w0,
                              az - sz * w0,
                              0.0F,
                              (float)k / pieces,
                              a0,
                              ax + sx * w0,
                              ay + sy * w0,
                              az + sz * w0,
                              1.0F,
                              (float)k / pieces,
                              a0,
                              bx + sx * w1,
                              by + sy * w1,
                              bz + sz * w1,
                              1.0F,
                              (k + 1.0F) / pieces,
                              a1,
                              bx - sx * w1,
                              by - sy * w1,
                              bz - sz * w1,
                              0.0F,
                              (k + 1.0F) / pieces,
                              a1
                           );
                        }
                     }

                     double back = 1.0 - side;
                     if (back > 0.02) {
                        double s = r * 1.6;
                        double c = p.getInset() + r * 0.5;
                        double cx = ox + p.getDx() * c;
                        double cy = oy + p.getDy() * c;
                        double cz = oz + p.getDz() * c;
                        double a = h * back;
                        this.add(
                           cx - (lx + ux) * s,
                           cy - (ly + uy) * s,
                           cz - (lz + uz) * s,
                           0.0F,
                           0.0F,
                           a,
                           cx - (lx - ux) * s,
                           cy - (ly - uy) * s,
                           cz - (lz - uz) * s,
                           0.0F,
                           1.0F,
                           a,
                           cx + (lx + ux) * s,
                           cy + (ly + uy) * s,
                           cz + (lz + uz) * s,
                           1.0F,
                           1.0F,
                           a,
                           cx + (lx - ux) * s,
                           cy + (ly - uy) * s,
                           cz + (lz - uz) * s,
                           1.0F,
                           0.0F,
                           a
                        );
                     }
                  }
               }
            }

            if (n != 0) {
               TextureTarget var98 = null;
               RenderTarget main;
               int w;
               int hgt;
               label93: {
                  main = mc.getMainRenderTarget();
                  w = main.width;
                  hgt = main.height;
                  if (copy != null) {
                     TextureTarget var80 = copy;
                     int $i$a$_takeIf_AfterburnerPlumes$HeatHaze$render$target$1 = 0;
                     var98 = var80.width == w && var80.height == hgt ? var80 : null;
                     if ((var80.width == w && var80.height == hgt ? var80 : null) != null) {
                        break label93;
                     }
                  }

                  AfterburnerPlumes.HeatHaze $this$render_u24lambda_u242 = this;
                  int $i$a$_run_AfterburnerPlumes$HeatHaze$render$target$2 = 0;
                  if (copy != null) {
                     copy.destroyBuffers();
                  } else {
                     var10000 = null;
                  }

                  TextureTarget v = new TextureTarget(w, hgt, false, Minecraft.ON_OSX);
                  int $i$a$_also_AfterburnerPlumes$HeatHaze$render$target$2$1 = 0;
                  v.setFilterMode(9729);
                  copy = v;
                  var98 = v;
               }

               TextureTarget target = var98;
               GlStateManager._glBindFramebuffer(36008, main.frameBufferId);
               GlStateManager._glBindFramebuffer(36009, target.frameBufferId);
               GlStateManager._glBlitFrameBuffer(0, 0, w, hgt, 0, 0, w, hgt, 16384, 9728);
               main.bindWrite(false);
               PoseStack modelView = RenderSystem.getModelViewStack();
               modelView.pushPose();
               modelView.mulPoseMatrix(event.getPoseStack().last().pose());
               RenderSystem.applyModelViewMatrix();
               RenderSystem.setShader(() -> AfterburnerPlumes.HeatHaze.render$lambda$3(program));
               RenderSystem.setShaderTexture(0, target.getColorTextureId());
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.depthMask(false);
               RenderSystem.enableDepthTest();
               RenderSystem.disableCull();
               BufferBuilder builder = Tesselator.getInstance().getBuilder();
               builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
               int k = 0;

               for (int var82 = n; k < var82; k++) {
                  int o = k * 24;

                  for (int v = 0; v < 4; v++) {
                     int b = o + v * 6;
                     builder.vertex(q[b], q[b + 1], q[b + 2])
                        .uv(q[b + 3], q[b + 4])
                        .color(1.0F, 1.0F, 1.0F, RangesKt.coerceIn(q[b + 5], 0.0F, 1.0F))
                        .endVertex();
                  }
               }

               BufferUploader.drawWithShader(builder.end());
               RenderSystem.enableCull();
               RenderSystem.depthMask(true);
               RenderSystem.disableBlend();
               modelView.popPose();
               RenderSystem.applyModelViewMatrix();
            }
         }
      }

      private final void add(
         double x0,
         double y0,
         double z0,
         float u0,
         float v0,
         double a0,
         double x1,
         double y1,
         double z1,
         float u1,
         float v1,
         double a1,
         double x2,
         double y2,
         double z2,
         float u2,
         float v2,
         double a2,
         double x3,
         double y3,
         double z3,
         float u3,
         float v3,
         double a3
      ) {
         if ((n + 1) * 24 <= q.length) {
            int o = n * 24;
            this.vertex(o, x0, y0, z0, u0, v0, a0);
            this.vertex(o + 6, x1, y1, z1, u1, v1, a1);
            this.vertex(o + 12, x2, y2, z2, u2, v2, a2);
            this.vertex(o + 18, x3, y3, z3, u3, v3, a3);
            int var42 = n++;
         }
      }

      private final void vertex(int b, double x, double y, double z, float u, float v, double alpha) {
         q[b] = (float)x;
         q[b + 1] = (float)y;
         q[b + 2] = (float)z;
         q[b + 3] = u;
         q[b + 4] = v;
         q[b + 5] = (float)alpha;
      }

      private static final ShaderInstance render$lambda$3(ShaderInstance $program) {
         Intrinsics.checkNotNullParameter($program, "$program");
         return $program;
      }
   }

      private static final class Plume {
      private double x;
      private double y;
      private double z;
      private double dx;
      private double dy;
      private double dz = -1.0;
      private double radius = 0.4;
      private double inset;
      private double cavityDepth = -1.0;
      private boolean active;
      private double intensity;
      private double chamberGlow;
      private double clock = Double.NaN;
      private double ignitedAt = -1.0E9;
      private double seenAt;
      private final double seed = Math.random() * 1000.0;
      @NotNull
      private float[] palette = AfterburnerPlumes.DEFAULT_PALETTE;
      @Nullable
      private float[] paletteSource;
      private int paletteTier = -1;
      private int tier = -1;
      private double throttle = 1.0;
      private double haze;
      private double hazeTarget;
      private double hazeScale = 1.0;
      private double camDistSq;

      public Plume() {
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

      public final double getDx() {
         return this.dx;
      }

      public final void setDx(double var1) {
         this.dx = var1;
      }

      public final double getDy() {
         return this.dy;
      }

      public final void setDy(double var1) {
         this.dy = var1;
      }

      public final double getDz() {
         return this.dz;
      }

      public final void setDz(double var1) {
         this.dz = var1;
      }

      public final double getRadius() {
         return this.radius;
      }

      public final void setRadius(double var1) {
         this.radius = var1;
      }

      public final double getInset() {
         return this.inset;
      }

      public final void setInset(double var1) {
         this.inset = var1;
      }

      public final double getCavityDepth() {
         return this.cavityDepth;
      }

      public final void setCavityDepth(double var1) {
         this.cavityDepth = var1;
      }

      public final boolean getActive() {
         return this.active;
      }

      public final void setActive(boolean var1) {
         this.active = var1;
      }

      public final double getIntensity() {
         return this.intensity;
      }

      public final void setIntensity(double var1) {
         this.intensity = var1;
      }

      public final double getChamberGlow() {
         return this.chamberGlow;
      }

      public final void setChamberGlow(double var1) {
         this.chamberGlow = var1;
      }

      public final double getClock() {
         return this.clock;
      }

      public final void setClock(double var1) {
         this.clock = var1;
      }

      public final double getIgnitedAt() {
         return this.ignitedAt;
      }

      public final void setIgnitedAt(double var1) {
         this.ignitedAt = var1;
      }

      public final double getSeenAt() {
         return this.seenAt;
      }

      public final void setSeenAt(double var1) {
         this.seenAt = var1;
      }

      public final double getSeed() {
         return this.seed;
      }

      @NotNull
      public final float[] getPalette() {
         return this.palette;
      }

      public final void setPalette(@NotNull float[] var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.palette = var1;
      }

      public final int getTier() {
         return this.tier;
      }

      public final void setTier(int var1) {
         this.tier = var1;
      }

      public final double getThrottle() {
         return this.throttle;
      }

      public final void setThrottle(double var1) {
         this.throttle = var1;
      }

      public final double getHaze() {
         return this.haze;
      }

      public final void setHaze(double var1) {
         this.haze = var1;
      }

      public final double getHazeTarget() {
         return this.hazeTarget;
      }

      public final void setHazeTarget(double var1) {
         this.hazeTarget = var1;
      }

      public final double getHazeScale() {
         return this.hazeScale;
      }

      public final void setHazeScale(double var1) {
         this.hazeScale = var1;
      }

      public final double getCamDistSq() {
         return this.camDistSq;
      }

      public final void setCamDistSq(double var1) {
         this.camDistSq = var1;
      }

      public final void palette(@Nullable float[] source, int tier) {
         if (source != this.paletteSource || tier != this.paletteTier) {
            this.paletteSource = source;
            this.paletteTier = tier;
            float[] own = source != null && source.length >= 12 ? source : AfterburnerPlumes.DEFAULT_PALETTE;
            this.palette = tier < 0 ? own : AfterburnerStyles.blend(own, AfterburnerPlumes.DEFAULT_PALETTE, AfterburnerStyles.of(tier, 1.0, 1.0));
         }
      }
   }
}
