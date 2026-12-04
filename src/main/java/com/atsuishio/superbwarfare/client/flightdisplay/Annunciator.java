package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.opengl.GL11;

public final class Annunciator {
   @NotNull
   public static final Annunciator INSTANCE = new Annunciator();
   @NotNull
   private static final Logger LOGGER = Mod.LOGGER;
   @NotNull
   private static final ResourceLocation ATLAS = Mod.Companion.loc("dynamic/annunciator_captions");
   @NotNull
   private static final ResourceLocation CASE_TEXTURE = Mod.Companion.loc("textures/misc/flight_display_housing.png");
   public static final int COLS = 16;
   public static final int ROWS = 16;
   public static final int MAX_CAPTIONS = 255;
   private static final int CELL_W = 128;
   private static final int CELL_H = 64;
   private static final int SIZE_W = 2048;
   private static final int SIZE_H = 1024;
   private static final int WHITE_CELL = 0;
   private static final float GAP = 0.0025F;
   private static final float MARGIN = 0.004F;
   private static final float PROUD = 0.004F;
   @Nullable
   private static RenderTarget atlas;
   @NotNull
   private static final HashMap<String, Integer> cells = new HashMap<>();
   @NotNull
   private static final LinkedHashSet<String> pending = new LinkedHashSet<>();
   @NotNull
   private static final IdentityFitCache<DefaultVehicleResource.CockpitGaugesResource, Annunciator.ParsedPanels> panelCache = new IdentityFitCache<>(
      Annunciator::panelCache$lambda$5
   );
   private static boolean whitePainted;
   private static boolean whiteRequested;
   private static boolean failed;
   private static int liveVehicleId = -1;
   private static int liveSeat = -1;
   @NotNull
   private static Set<? extends Annunciator.Condition> lit = SetsKt.emptySet();
   private static long lastEvaluated;

   private Annunciator() {
   }

   public final void resetResources() {
      panelCache.clear();
      cells.clear();
      pending.clear();
      RenderTarget old = atlas;
      atlas = null;
      whitePainted = false;
      whiteRequested = false;
      failed = false;
      liveVehicleId = -1;
      liveSeat = -1;
      lit = SetsKt.emptySet();
      lastEvaluated = 0L;
      if (old != null) {
         RenderSystem.assertOnRenderThread();

         try {
            Minecraft.getInstance().textureManager.release(ATLAS);
         } finally {
            old.destroyBuffers();
         }
      }
   }

   public final void renderTick(float partialTick) {
      if (!failed) {
         if (!pending.isEmpty() || whiteRequested && !whitePainted) {
            try {
               RenderTarget var10000 = atlas;
               if (atlas == null) {
                  RenderTarget seat = this.create();
                  int $i$a$_also_Annunciator$renderTick$target$1 = 0;
                  atlas = seat;
                  var10000 = seat;
               }

               RenderTarget target = var10000;
               this.paint(target, Annunciator::renderTick$lambda$9);
            } catch (Throwable var19) {
               failed = true;
               LOGGER.error("Annunciator panels failed; disabled for this session", var19);
               return;
            }
         }

         if (BvpSettingsConfig.instrumentsStatic()) {
            liveVehicleId = -1;
            liveSeat = -1;
         } else {
            Minecraft mc = Minecraft.getInstance();
            Entity now = mc.player != null ? mc.player.getVehicle() : null;
            VehicleEntity var45 = now instanceof VehicleEntity ? (VehicleEntity)now : null;
            if ((now instanceof VehicleEntity ? (VehicleEntity)now : null) == null) {
               Annunciator $this$renderTick_u24lambda_u2410 = this;
               int $i$a$_run_Annunciator$renderTick$vehicle$1 = 0;
               liveVehicleId = -1;
               liveSeat = -1;
            } else {
               VehicleEntity vehicle = var45;
               int seat = FlightDisplayState.Companion.crewSeat(vehicle);
               long nowx = System.nanoTime();
               if (liveVehicleId != vehicle.getId() || liveSeat != seat || nowx - lastEvaluated >= 50000000L) {
                  lastEvaluated = nowx;
                  Iterable $this$filter$iv = this.panels(vehicle);
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : $this$filter$iv) {
                     Annunciator.Panel it = (Annunciator.Panel)element$iv$iv;
                     int $i$a$_filter_Annunciator$renderTick$panels$1 = 0;
                     if (it.getSeat() == seat) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  List panels = (List)destination$iv$iv;
                  if (!panels.isEmpty() && !vehicle.isWreck()) {
                     Iterable $this$flatMap$iv = panels;
                     int $i$f$flatMap = 0;
                     var destination$iv$ivx = new ArrayList();
                     int $i$f$flatMapTo = 0;

                     for (Object element$iv$ivx : $this$flatMap$iv) {
                        Annunciator.Panel it = (Annunciator.Panel)element$iv$ivx;
                        int $i$a$_flatMap_Annunciator$renderTick$wanted$1 = 0;
                        Iterable list$iv$iv = it.getLamps();
                        CollectionsKt.addAll(destination$iv$ivx, list$iv$iv);
                     }

                     var var27 = (Iterable & List)destination$iv$ivx;
                     $i$f$flatMap = 0;
                     var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var27, 10));
                     $i$f$flatMapTo = 0;

                     for (Object item$iv$iv : var27) {
                        Annunciator.Lamp var43 = (Annunciator.Lamp)item$iv$iv;
                        int $i$a$_map_Annunciator$renderTick$wanted$2 = 0;
                        destination$iv$ivxx.add(var43.getCondition());
                     }

                     Set wanted = CollectionsKt.toSet((Iterable & List)destination$iv$ivxx);
                     FlightDisplayState var46 = FlightDisplayState.Companion.sample(vehicle, partialTick);
                     if (var46 == null) {
                        Annunciator $this$renderTick_u24lambda_u2414 = this;
                        $i$f$flatMapTo = 0;
                        liveVehicleId = -1;
                        liveSeat = -1;
                     } else {
                        FlightDisplayState state = var46;
                        RwrDisplayState rwr = !wanted.contains(Annunciator.Condition.RWR_LOCK) && !wanted.contains(Annunciator.Condition.MISSILE_LAUNCH)
                           ? RwrDisplayState.STILL
                           : RwrDisplayState.Companion.sample(vehicle, partialTick);
                        lit = this.evaluate(state, rwr);
                        liveVehicleId = vehicle.getId();
                        liveSeat = seat;
                     }
                  } else {
                     liveVehicleId = -1;
                     liveSeat = -1;
                  }
               }
            }
         }
      }
   }

   private final Set<Annunciator.Condition> evaluate(FlightDisplayState s, RwrDisplayState rwr) {
      boolean var18 = false;
      boolean var21 = false;
      HashSet out = new HashSet();
      Annunciator.Condition var10001 = Annunciator.Condition.LOW_FUEL;
      Double var10002 = s.getFuel();
      evaluate$on(out, var10001, (var10002 != null ? var10002 : 1.0) < 0.15);
      evaluate$on(out, Annunciator.Condition.ENGINE_OUT, !s.getEngineRunning());
      evaluate$on(out, Annunciator.Condition.ENGINE_RUN, s.getEngineRunning());
      evaluate$on(out, Annunciator.Condition.DAMAGE, s.getHealth() < 0.5);
      evaluate$on(out, Annunciator.Condition.FIRE, s.getHealth() < 0.25);
      evaluate$on(out, Annunciator.Condition.RWR_LOCK, rwr.getLocked());
      evaluate$on(out, Annunciator.Condition.MISSILE_LAUNCH, rwr.getLaunch());
      Double gear = s.getGear();
      if (gear != null) {
         evaluate$on(out, Annunciator.Condition.GEAR_DOWN, gear >= 0.99);
         evaluate$on(out, Annunciator.Condition.GEAR_UP, gear <= 0.01);
         evaluate$on(out, Annunciator.Condition.GEAR_TRANSIT, gear > 0.01 && gear < 0.99);
      }

      label137: {
         var10001 = Annunciator.Condition.STALL;
         var10002 = s.getAngleOfAttack();
         evaluate$on(out, var10001, (var10002 != null ? var10002 : 0.0) > 18.0 && s.getSpeedKmh() > 60.0);
         var10001 = Annunciator.Condition.OVER_G;
         var10002 = s.getLiftG();
         evaluate$on(out, var10001, Math.abs(var10002 != null ? var10002 : 1.0) > 8.0);
         var10001 = Annunciator.Condition.OVERSPEED;
         var10002 = s.getMach();
         evaluate$on(out, var10001, (var10002 != null ? var10002 : 0.0) > 1.9);
         var10001 = Annunciator.Condition.LOW_ALT;
         var10002 = s.getRadarAltitude();
         if ((var10002 != null ? var10002 : 1000.0) < 60.0 && s.getSpeedKmh() > 60.0) {
            var10002 = s.getGear();
            if ((var10002 != null ? var10002 : 1.0) < 0.99) {
               var18 = true;
               break label137;
            }
         }

         var18 = false;
      }

      evaluate$on(out, var10001, var18);
      evaluate$on(out, Annunciator.Condition.AFTERBURNER, s.getAfterburner());
      evaluate$on(out, Annunciator.Condition.AIRBRAKE, s.getAirbrake() > 0.3);
      Double rotor = s.getRotorRpm();
      if (rotor != null && s.getEngineRunning()) {
         evaluate$on(out, Annunciator.Condition.ROTOR_RPM_LOW, rotor < 0.9);
         evaluate$on(out, Annunciator.Condition.ROTOR_RPM_HIGH, rotor > 1.1);
      }

      label126: {
         var10001 = Annunciator.Condition.TORQUE_HIGH;
         var10002 = s.getTorque();
         evaluate$on(out, var10001, (var10002 != null ? var10002 : 0.0) > 1.0);
         var10001 = Annunciator.Condition.AMMO_LOW;
         if (s.getAmmo() != null) {
            Integer var20 = s.getAmmo();
            int var6 = Integer.MAX_VALUE;
            if ((var20 == null || var20 != var6) && s.getAmmo() < 50) {
               var21 = true;
               break label126;
            }
         }

         var21 = false;
      }

      evaluate$on(out, var10001, var21);
      return out;
   }

   private final boolean isLit(Annunciator.Panel panel, Annunciator.Lamp lamp, Set<? extends Annunciator.Condition> live, boolean blink) {
      boolean on = switch (lamp.getCondition()) {
         case NONE -> false;
         case MASTER_CAUTION -> {
            var $this$any$iv = panel.getLamps();
            int $i$f$any = 0;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               yield false;
            } else {
               for (Object element$iv : $this$any$iv) {
                  Annunciator.Lamp it = (Annunciator.Lamp)element$iv;
                  int $i$a$_any_Annunciator$isLit$on$1 = 0;
                  if (it.getColour() == Annunciator.Colour.AMBER
                     && it.getCondition() != Annunciator.Condition.MASTER_CAUTION
                     && it.getCondition() != Annunciator.Condition.MASTER_WARNING
                     && live.contains(it.getCondition())) {
                     yield true;
                  }
               }

               yield false;
            }
         }
         case MASTER_WARNING -> {
            var $this$any$iv = panel.getLamps();
            int $i$f$any = 0;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               yield false;
            } else {
               for (Object element$iv : $this$any$iv) {
                  Annunciator.Lamp it = (Annunciator.Lamp)element$iv;
                  int $i$a$_any_Annunciator$isLit$on$2 = 0;
                  if (it.getColour() == Annunciator.Colour.RED
                     && it.getCondition() != Annunciator.Condition.MASTER_CAUTION
                     && it.getCondition() != Annunciator.Condition.MASTER_WARNING
                     && live.contains(it.getCondition())) {
                     yield true;
                  }
               }

               yield false;
            }
         }
         default -> live.contains(lamp.getCondition());
      };
      return on && (!lamp.getCondition().getFlash() || blink);
   }

   private final Annunciator.ParsedPanels parsed(VehicleEntity vehicle) {
      DefaultVehicleResource.CockpitGaugesResource var10000 = VehicleResource.getDefault(vehicle).getCockpitGauges();
      if (var10000 == null) {
         return null;
      } else {
         DefaultVehicleResource.CockpitGaugesResource resource = var10000;
         return panelCache.get(resource);
      }
   }

   private final List<Annunciator.Panel> panels(VehicleEntity vehicle) {
      Annunciator.ParsedPanels var10000 = this.parsed(vehicle);
      if (var10000 != null) {
         List var2 = var10000.getPanels();
         if (var2 != null) {
            return var2;
         }
      }

      return CollectionsKt.emptyList();
   }

   public final boolean hasGearLamp$superbwarfare(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Annunciator.ParsedPanels var10000 = this.parsed(vehicle);
      return var10000 != null ? var10000.getHasGearLamp() : false;
   }

   public final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      if (!failed) {
         List panels = this.panels(vehicle);
         if (!panels.isEmpty()) {
            Pose pose = poseStack.last();
            VertexConsumer caseConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(CASE_TEXTURE));

            for (Annunciator.Panel panel : (java.util.List<Annunciator.Panel>)(panels)) {
               Intrinsics.checkNotNull(caseConsumer);
               Intrinsics.checkNotNull(pose);
               this.housing(caseConsumer, pose, panel, packedLight);
            }

            if (!whitePainted) {
               whiteRequested = true;
            } else {
               Set var32;
               label75: {
                  if (liveVehicleId == vehicle.getId()) {
                     LocalPlayer var10000 = Minecraft.getInstance().player;
                     if ((var10000 != null ? var10000.getVehicle() : null) == vehicle) {
                        var32 = lit;
                        break label75;
                     }
                  }

                  var32 = SetsKt.emptySet();
               }

               Set live = var32;
               boolean blink = System.currentTimeMillis() / 300L % 2L == 0L;
               VertexConsumer faces = buffers.getBuffer(RenderType.text(ATLAS));

               for (Annunciator.Panel panel : (java.util.List<Annunciator.Panel>)(panels)) {
                  int rows = (panel.getLamps().size() + panel.getColumns() - 1) / panel.getColumns();
                  float lw = (2 * panel.getHalfW() - 0.008F - (panel.getColumns() - 1) * 0.0025F) / panel.getColumns();
                  float lh = (2 * panel.getHalfH() - 0.008F - (rows - 1) * 0.0025F) / rows;
                  Iterator var16 = panel.getLamps().iterator();
                  int var17 = 0;

                  while (var16.hasNext()) {
                     int i = var17++;
                     Annunciator.Lamp lamp = (Annunciator.Lamp)var16.next();
                     int col = i % panel.getColumns();
                     int row = i / panel.getColumns();
                     float x = -panel.getHalfW() + 0.004F + col * (lw + 0.0025F) + lw / 2;
                     float y = panel.getHalfH() - 0.004F - row * (lh + 0.0025F) - lh / 2;
                     boolean on = this.isLit(panel, lamp, panel.getSeat() == liveSeat ? live : SetsKt.emptySet(), blink);
                     Integer var33 = cells.get(lamp.getText());
                     if (var33 == null) {
                        Annunciator $this$render_u24lambda_u2417 = this;
                        int $i$a$_run_Annunciator$render$cell$1 = 0;
                        if (cells.size() < 255) {
                           int index = cells.size() + 1;
                           Integer var29 = index;
                           cells.put(lamp.getText(), var29);
                           pending.add(lamp.getText());
                        }

                        var33 = null;
                     }

                     Integer cell = var33;
                     Intrinsics.checkNotNull(faces);
                     Matrix4f var10002 = pose.pose();
                     Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
                     this.quad(faces, var10002, panel, x, y, lw / 2, lh / 2, 0.004F, 0, on ? lamp.getColour().getLit() : lamp.getColour().getDark());
                     if (cell != null) {
                        var10002 = pose.pose();
                        Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
                        this.quad(faces, var10002, panel, x, y, lw / 2, lh / 2, 0.0046F, cell, on ? -15724536 : -7697792);
                     }
                  }
               }
            }
         }
      }
   }

   private final void quad(
      VertexConsumer consumer, Matrix4f matrix, Annunciator.Panel p, float cx, float cy, float hw, float hh, float lift, int cell, int argb
   ) {
      float u0 = (float)(cell % 16) / 16;
      float v0 = (float)(cell / 16) / 16;
      float du = 0.0625F;
      float dv = 0.0625F;
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      float[][] var19 = new float[4][];
      float[] var20 = new float[]{-hw, -hh};
      var19[0] = var20;
      var20 = new float[]{hw, -hh};
      var19[1] = var20;
      var20 = new float[]{hw, hh};
      var19[2] = var20;
      var20 = new float[]{-hw, hh};
      var19[3] = var20;
      float[][] corners = var19;
      int var23 = 0;

      for (int var28 = ((Object[])var19).length; var23 < var28; var23++) {
         float[] c = corners[var23];
         quad$emit(cx, cy, p, lift, u0, hw, du, v0, hh, dv, consumer, matrix, r, g, b, c);
      }

      var19 = (float[][])ArraysKt.reversedArray((Object[])corners);
      int var29 = 0;

      for (int var30 = ((Object[])var19).length; var29 < var30; var29++) {
         float[] c = var19[var29];
         quad$emit(cx, cy, p, lift, u0, hw, du, v0, hh, dv, consumer, matrix, r, g, b, c);
      }
   }

   private final void housing(VertexConsumer consumer, Pose pose, Annunciator.Panel p, int light) {
      float w = p.getHalfW();
      float h = p.getHalfH();
      float d = p.getDepth();
      this.box(consumer, pose, p, -w, -h, w, h, -0.001F, d, light);
   }

   private final void box(VertexConsumer consumer, Pose pose, Annunciator.Panel p, float x0, float y0, float x1, float y1, float front, float back, int light) {
      Vector3f n = p.getNormal();
      this.quad(
         consumer,
         pose,
         p.point(x0, y0, front),
         p.point(x1, y0, front),
         p.point(x1, y1, front),
         p.point(x0, y1, front),
         new Vector3f((Vector3fc)n),
         light,
         0.07F
      );
      Vector3f var10003 = p.point(x0, y1, back);
      Vector3f var10004 = p.point(x1, y1, back);
      Vector3f var10005 = p.point(x1, y0, back);
      Vector3f var10006 = p.point(x0, y0, back);
      Vector3f var10007 = new Vector3f((Vector3fc)n).negate();
      Intrinsics.checkNotNullExpressionValue(var10007, "negate(...)");
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.06F);
      this.quad(
         consumer,
         pose,
         p.point(x0, y1, front),
         p.point(x1, y1, front),
         p.point(x1, y1, back),
         p.point(x0, y1, back),
         new Vector3f((Vector3fc)p.getUp()),
         light,
         0.09F
      );
      var10003 = p.point(x1, y0, front);
      var10004 = p.point(x0, y0, front);
      var10005 = p.point(x0, y0, back);
      var10006 = p.point(x1, y0, back);
      var10007 = new Vector3f((Vector3fc)p.getUp()).negate();
      Intrinsics.checkNotNullExpressionValue(var10007, "negate(...)");
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.05F);
      this.quad(
         consumer,
         pose,
         p.point(x1, y1, front),
         p.point(x1, y0, front),
         p.point(x1, y0, back),
         p.point(x1, y1, back),
         new Vector3f((Vector3fc)p.getRight()),
         light,
         0.08F
      );
      var10003 = p.point(x0, y0, front);
      var10004 = p.point(x0, y1, front);
      var10005 = p.point(x0, y1, back);
      var10006 = p.point(x0, y0, back);
      var10007 = new Vector3f((Vector3fc)p.getRight()).negate();
      Intrinsics.checkNotNullExpressionValue(var10007, "negate(...)");
      this.quad(consumer, pose, var10003, var10004, var10005, var10006, var10007, light, 0.08F);
   }

   private final void quad(VertexConsumer consumer, Pose pose, Vector3f a, Vector3f b, Vector3f c, Vector3f e, Vector3f normal, int light, float grey) {
      Vector3f n = pose.normal().transform(new Vector3f((Vector3fc)normal).normalize());
      float[][] g = new float[4][];
      float[] var13 = new float[]{0.0F, 0.0F};
      g[0] = var13;
      var13 = new float[]{0.0F, 1.0F};
      g[1] = var13;
      var13 = new float[]{1.0F, 1.0F};
      g[2] = var13;
      var13 = new float[]{1.0F, 0.0F};
      g[3] = var13;
      float[][] uv = g;
      int gx = RangesKt.coerceIn((int)(grey * 255 / 0.2F), 0, 255);
      Vector3f[] var14 = new Vector3f[]{a, b, c, e};
      Vector3f[] var22 = var14;
      int var23 = 0;

      for (int var15 = var14.length; var23 < var15; var23++) {
         Vector3f p = var22[var23];
         consumer.vertex(pose.pose(), p.x, p.y, p.z)
            .color(gx, gx, gx, 255)
            .uv(uv[var23][0], uv[var23][1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex();
      }
   }

   private final void caption(GuiGraphics g, String text) {
      CharSequence var10000 = text;
      char[] font = new char[]{'|'};
      Iterable $this$map$iv = StringsKt.split(var10000, font, false, 0);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         String k = (String)item$iv$iv;
         int $i$a$_map_Annunciator$caption$lines$1 = 0;
         destination$iv$iv.add(StringsKt.trim(k).toString());
      }

      var var15 = (Iterable & List)destination$iv$iv;
      $i$f$map = 0;
      destination$iv$iv = new ArrayList();
      $i$f$mapTo = 0;

      for (Object element$iv$iv : var15) {
         String it = (String)element$iv$iv;
         int $i$a$_filter_Annunciator$caption$lines$2 = 0;
         if (it.length() > 0) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List lines = CollectionsKt.take((Iterable & List)destination$iv$iv, 2);
      if (!lines.isEmpty()) {
         Font fontx = DisplayDraw.INSTANCE.getFont();
         Iterator var20 = lines.iterator();
         if (!var20.hasNext()) {
            throw new NoSuchElementException();
         } else {
            String it = (String)var20.next();
            int $i$a$_maxOf_Annunciator$caption$widest$1 = 0;
            $i$f$mapTo = fontx.width(it);

            while (var20.hasNext()) {
               String itx = (String)var20.next();
               int $i$a$_maxOf_Annunciator$caption$widest$1x = 0;
               $i$a$_maxOf_Annunciator$caption$widest$1 = fontx.width(itx);
               if ($i$f$mapTo < $i$a$_maxOf_Annunciator$caption$widest$1) {
                  $i$f$mapTo = $i$a$_maxOf_Annunciator$caption$widest$1;
               }
            }

            $i$f$map = RangesKt.coerceAtLeast($i$f$mapTo, 1);
            float scale = Math.min(2.6F, Math.min(118.0F / $i$f$map, 56.0F / (lines.size() * 11.0F)));
            float step = 11.0F * scale;
            float y0 = 32.0F - (lines.size() - 1) * step / 2;
            Iterator var30 = lines.iterator();
            int var33 = 0;

            while (var30.hasNext()) {
               int k = var33++;
               String line = (String)var30.next();
               DisplayDraw.INSTANCE.text(g, line, 64.0F, y0 + k * step, scale, -1, DisplayDraw.Align.CENTER);
            }
         }
      }
   }

   private final RenderTarget create() {
      TextureTarget target = new TextureTarget(2048, 1024, false, Minecraft.ON_OSX);
      target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      target.setFilterMode(9729);
      target.clear(Minecraft.ON_OSX);
      Minecraft.getInstance().textureManager.register(ATLAS, new Annunciator.TargetTexture((RenderTarget)target));
      return (RenderTarget)target;
   }

   private final void cell(GuiGraphics g, int index, Function0<Unit> body) {
      int $i$f$cell = 0;
      int x = index % 16 * 128;
      int y = index / 16 * 64;
      RenderSystem.enableScissor(x, 1024 - y - 64, 128, 64);
      g.pose().pushPose();
      g.pose().translate(x, y, 0.0F);
      body.invoke();
      g.flush();
      g.pose().popPose();
      RenderSystem.disableScissor();
   }

   private final void paint(RenderTarget target, Function1<? super GuiGraphics, Unit> body) {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.assertOnRenderThread();
      RenderSystem.backupProjectionMatrix();
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      boolean previousScissor = GL11.glIsEnabled(3089);

      try {
         target.bindWrite(true);
         RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, 2048.0F, 1024.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
         modelView.setIdentity();
         modelView.translate(0.0F, 0.0F, -2000.0F);
         RenderSystem.applyModelViewMatrix();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
         GuiGraphics graphics = new GuiGraphics(mc, buffers);
         body.invoke(graphics);
         graphics.flush();
      } finally {
         RenderSystem.disableScissor();
         if (previousScissor) {
            GL11.glEnable(3089);
         }

         modelView.popPose();
         RenderSystem.applyModelViewMatrix();
         RenderSystem.restoreProjectionMatrix();
         RenderSystem.enableDepthTest();
         mc.getMainRenderTarget().bindWrite(true);
      }
   }

   private static final Annunciator.ParsedPanels panelCache$lambda$5(DefaultVehicleResource.CockpitGaugesResource resource) {
      Intrinsics.checkNotNullParameter(resource, "resource");
      Annunciator.ParsedPanels var10000;
      if (!Intrinsics.areEqual(resource.frame, "VEHICLE_LOCAL_BLOCKS")) {
         var10000 = new Annunciator.ParsedPanels(CollectionsKt.emptyList(), false);
      } else {
         Object[] $this$orEmpty$iv = resource.gauges;
         int $i$f$orEmpty = 0;
         Annunciator.Panel.Companion var41 = $this$orEmpty$iv;
         if ($this$orEmpty$iv == null) {
            var41 = new DefaultVehicleResource.CockpitGaugesResource.Gauge[0];
         }

         $this$orEmpty$iv = var41;
         $i$f$orEmpty = 0;
         Object $i$f$any = $this$orEmpty$iv;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;
         int p = 0;

         for (int var8 = $this$orEmpty$iv.length; p < var8; p++) {
            Object element$iv$iv = ((Object[])$i$f$any)[p];
            int $i$a$_filter_Annunciator$panelCache$1$list$1 = 0;
            if (StringsKt.equals("ANNUNCIATOR", ((DefaultVehicleResource.CockpitGaugesResource.Gauge)element$iv$iv).kind, true)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$orEmpty$iv = (Iterable & List)destination$iv$iv;
         $i$f$orEmpty = 0;
         destination$iv$iv = new ArrayList();
         $i$f$filterTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$orEmpty$iv) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            DefaultVehicleResource.CockpitGaugesResource.Gauge g = (DefaultVehicleResource.CockpitGaugesResource.Gauge)element$iv$iv$iv;
            int $i$a$_mapNotNull_Annunciator$panelCache$1$list$2 = 0;
            var41 = Annunciator.Panel.Companion;
            Intrinsics.checkNotNull(g);
            Annunciator.Panel var43 = var41.of(g);
            Annunciator.Panel var44;
            if (var43 != null) {
               Annunciator.Panel var15 = var43;
               int $i$a$_also_Annunciator$panelCache$1$list$2$1 = 0;
               var15.setSeat(g.seat);
               var44 = var15;
            } else {
               var44 = null;
            }

            if (var44 != null) {
               Object it$iv$iv = var44;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List list = (List)destination$iv$iv;
         var $this$any$iv = list;
         int $i$f$anyx = 0;
         boolean var46;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var46 = false;
         } else {
            Iterator var28 = $this$any$iv.iterator();

            while (true) {
               if (!var28.hasNext()) {
                  var46 = false;
                  break;
               }

               Object element$iv = var28.next();
               Annunciator.Panel px = (Annunciator.Panel)element$iv;
               $i$f$forEach = 0;
               var $this$any$ivx = px.getLamps();
               int $i$f$anyxx = 0;
               boolean var45;
               if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                  var45 = false;
               } else {
                  Iterator var37 = $this$any$ivx.iterator();

                  while (true) {
                     if (!var37.hasNext()) {
                        var45 = false;
                        break;
                     }

                     Object element$ivx = var37.next();
                     Annunciator.Lamp it = (Annunciator.Lamp)element$ivx;
                     int $i$a$_any_Annunciator$panelCache$1$gear$1$1 = 0;
                     if (it.getCondition() == Annunciator.Condition.GEAR_DOWN
                        || it.getCondition() == Annunciator.Condition.GEAR_UP
                        || it.getCondition() == Annunciator.Condition.GEAR_TRANSIT) {
                        var45 = true;
                        break;
                     }
                  }
               }

               if (var45) {
                  var46 = true;
                  break;
               }
            }
         }

         boolean gear = var46;
         var10000 = new Annunciator.ParsedPanels(list, gear);
      }

      return var10000;
   }

   private static final Unit renderTick$lambda$9(GuiGraphics g) {
      Intrinsics.checkNotNullParameter(g, "g");
      if (!whitePainted) {
         Annunciator this_$iv = INSTANCE;
         int index$iv = 0;
         int $i$f$cell = 0;
         int x$iv = index$iv % 16 * 128;
         int y$iv = index$iv / 16 * 64;
         RenderSystem.enableScissor(x$iv, 1024 - y$iv - 64, 128, 64);
         g.pose().pushPose();
         g.pose().translate(x$iv, y$iv, 0.0F);
         int $i$a$_cell_Annunciator$renderTick$1$1 = 0;
         g.fill(0, 0, 128, 64, -1);
         g.flush();
         g.pose().popPose();
         RenderSystem.disableScissor();
         whitePainted = true;
         whiteRequested = false;
      }

      Iterator var10000 = pending.iterator();
      Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
      Iterator var9 = var10000;

      while (var9.hasNext()) {
         var10000 = (Iterator)var9.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         String text = (String)var10000;
         Integer var16 = cells.get(text);
         if (var16 != null) {
            int var11 = var16;
            Annunciator var12 = INSTANCE;
            boolean var13 = false;
            int var14 = var11 % 16 * 128;
            int y$iv = var11 / 16 * 64;
            RenderSystem.enableScissor(var14, 1024 - y$iv - 64, 128, 64);
            g.pose().pushPose();
            g.pose().translate(var14, y$iv, 0.0F);
            boolean var8 = false;
            INSTANCE.caption(g, text);
            g.flush();
            g.pose().popPose();
            RenderSystem.disableScissor();
         }
      }

      pending.clear();
      return Unit.INSTANCE;
   }

   private static final void evaluate$on(HashSet<Annunciator.Condition> out, Annunciator.Condition c, boolean v) {
      if (v) {
         out.add(c);
      }
   }

   private static final void quad$emit(
      float $cx,
      float $cy,
      Annunciator.Panel $p,
      float $lift,
      float u0,
      float $hw,
      float du,
      float v0,
      float $hh,
      float dv,
      VertexConsumer $consumer,
      Matrix4f $matrix,
      int r,
      int g,
      int b,
      float[] c
   ) {
      float x = $cx + c[0];
      float y = $cy + c[1];
      Vector3f q = $p.point(x, y, -$lift);
      float tu = u0 + (c[0] / $hw * 0.5F + 0.5F) * du;
      float tv = 1.0F - (v0 + (0.5F - c[1] / $hh * 0.5F) * dv);
      $consumer.vertex($matrix, q.x, q.y, q.z).color(r, g, b, 255).uv(tu, tv).uv2(15728880).endVertex();
   }

      private static enum Colour {
      AMBER(-19420, -12964334),
      RED(-1033686, -12970990),
      GREEN(-11739046, -15451624),
      WHITE(-855320, -13750740),
      BLUE(-10836225, -15457222);

      @NotNull
      public static final Annunciator.Colour.Companion Companion = new Annunciator.Colour.Companion(null);
      private final int lit;
      private final int dark;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Colour(int lit, int dark) {
         this.lit = lit;
         this.dark = dark;
      }

      public final int getLit() {
         return this.lit;
      }

      public final int getDark() {
         return this.dark;
      }

      @NotNull
      public static EnumEntries<Annunciator.Colour> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final Annunciator.Colour[] $values() {
         return new Annunciator.Colour[]{AMBER, RED, GREEN, WHITE, BLUE};
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final Annunciator.Colour of(@Nullable String name) {
            String var10000;
            if (name != null) {
               var10000 = name.toLowerCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
            } else {
               var10000 = null;
            }

            String var2 = var10000;
            if (var2 != null) {
               switch (var2.hashCode()) {
                  case 112785:
                     if (var2.equals("red")) {
                        return Annunciator.Colour.RED;
                     }
                     break;
                  case 3027034:
                     if (var2.equals("blue")) {
                        return Annunciator.Colour.BLUE;
                     }
                     break;
                  case 98619139:
                     if (var2.equals("green")) {
                        return Annunciator.Colour.GREEN;
                     }
                     break;
                  case 113101865:
                     if (var2.equals("white")) {
                        return Annunciator.Colour.WHITE;
                     }
               }
            }

            return Annunciator.Colour.AMBER;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

         public static enum Condition {
      NONE(false, 1, null),
      MASTER_CAUTION(false, 1, null),
      MASTER_WARNING(false, 1, null),
      LOW_FUEL(false, 1, null),
      ENGINE_OUT(false, 1, null),
      DAMAGE(false, 1, null),
      FIRE(true),
      RWR_LOCK(false, 1, null),
      MISSILE_LAUNCH(true),
      GEAR_DOWN(false, 1, null),
      GEAR_UP(false, 1, null),
      GEAR_TRANSIT(false, 1, null),
      STALL(true),
      OVER_G(false, 1, null),
      OVERSPEED(false, 1, null),
      LOW_ALT(false, 1, null),
      AFTERBURNER(false, 1, null),
      AIRBRAKE(false, 1, null),
      ROTOR_RPM_LOW(false, 1, null),
      ROTOR_RPM_HIGH(false, 1, null),
      TORQUE_HIGH(false, 1, null),
      AMMO_LOW(false, 1, null),
      ENGINE_RUN(false, 1, null);

      @NotNull
      public static final Annunciator.Condition.Companion Companion = new Annunciator.Condition.Companion(null);
      private final boolean flash;
      @NotNull
      private static final Map<String, Annunciator.Condition> byName;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Condition(boolean flash) {
         this.flash = flash;
      }

      // $VF: synthetic method
      Condition(boolean var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 1) != 0) {
            var3 = false;
         }

         this(var3);
      }

      public final boolean getFlash() {
         return this.flash;
      }

      @NotNull
      public static EnumEntries<Annunciator.Condition> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final Annunciator.Condition[] $values() {
         return new Annunciator.Condition[]{
            NONE,
            MASTER_CAUTION,
            MASTER_WARNING,
            LOW_FUEL,
            ENGINE_OUT,
            DAMAGE,
            FIRE,
            RWR_LOCK,
            MISSILE_LAUNCH,
            GEAR_DOWN,
            GEAR_UP,
            GEAR_TRANSIT,
            STALL,
            OVER_G,
            OVERSPEED,
            LOW_ALT,
            AFTERBURNER,
            AIRBRAKE,
            ROTOR_RPM_LOW,
            ROTOR_RPM_HIGH,
            TORQUE_HIGH,
            AMMO_LOW,
            ENGINE_RUN
         };
      }

      static {
         Object[] $this$associateBy$iv = values();
         int $i$f$associateBy = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity($this$associateBy$iv.length), 16);
         Object $this$associateByTo$iv$iv = $this$associateBy$iv;
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateByTo = 0;
         int var6 = 0;

         for (int var7 = $this$associateBy$iv.length; var6 < var7; var6++) {
            Object element$iv$iv = ((Object[])$this$associateByTo$iv$iv)[var6];
            int $i$a$_associateBy_Annunciator$Condition$Companion$byName$1 = 0;
            destination$iv$iv.put(((Annunciator.Condition)element$iv$iv).name(), element$iv$iv);
         }

         byName = destination$iv$iv;
      }

                  public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final Annunciator.Condition of(@Nullable String name) {
            if (name != null) {
               String var10000 = name.toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
               if (var10000 != null) {
                  String var2 = var10000;
                  Map var3 = Annunciator.Condition.byName;
                  int $i$a$_let_Annunciator$Condition$Companion$of$1 = 0;
                  Annunciator.Condition var6 = (Annunciator.Condition)var3.get(var2);
                  if (var6 != null) {
                     return var6;
                  }
               }
            }

            return Annunciator.Condition.NONE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      private static final class Lamp {
      @NotNull
      private final String text;
      @NotNull
      private final Annunciator.Condition condition;
      @NotNull
      private final Annunciator.Colour colour;

      public Lamp(@NotNull String text, @NotNull Annunciator.Condition condition, @NotNull Annunciator.Colour colour) {
         super();
         Intrinsics.checkNotNullParameter(text, "text");
         Intrinsics.checkNotNullParameter(condition, "condition");
         Intrinsics.checkNotNullParameter(colour, "colour");
         this.text = text;
         this.condition = condition;
         this.colour = colour;
      }

      @NotNull
      public final String getText() {
         return this.text;
      }

      @NotNull
      public final Annunciator.Condition getCondition() {
         return this.condition;
      }

      @NotNull
      public final Annunciator.Colour getColour() {
         return this.colour;
      }
   }

      private static final class Panel {
      @NotNull
      public static final Annunciator.Panel.Companion Companion = new Annunciator.Panel.Companion(null);
      @NotNull
      private final Vector3f centre;
      @NotNull
      private final Vector3f normal;
      @NotNull
      private final Vector3f up;
      @NotNull
      private final Vector3f right;
      private final float halfW;
      private final float halfH;
      private final float depth;
      private final int columns;
      @NotNull
      private final List<Annunciator.Lamp> lamps;
      private int seat;

      public Panel(
         @NotNull Vector3f centre,
         @NotNull Vector3f normal,
         @NotNull Vector3f up,
         @NotNull Vector3f right,
         float halfW,
         float halfH,
         float depth,
         int columns,
         @NotNull List<Annunciator.Lamp> lamps
      ) {
         super();
         Intrinsics.checkNotNullParameter(centre, "centre");
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(up, "up");
         Intrinsics.checkNotNullParameter(right, "right");
         Intrinsics.checkNotNullParameter(lamps, "lamps");
         this.centre = centre;
         this.normal = normal;
         this.up = up;
         this.right = right;
         this.halfW = halfW;
         this.halfH = halfH;
         this.depth = depth;
         this.columns = columns;
         this.lamps = lamps;
      }

      @NotNull
      public final Vector3f getCentre() {
         return this.centre;
      }

      @NotNull
      public final Vector3f getNormal() {
         return this.normal;
      }

      @NotNull
      public final Vector3f getUp() {
         return this.up;
      }

      @NotNull
      public final Vector3f getRight() {
         return this.right;
      }

      public final float getHalfW() {
         return this.halfW;
      }

      public final float getHalfH() {
         return this.halfH;
      }

      public final float getDepth() {
         return this.depth;
      }

      public final int getColumns() {
         return this.columns;
      }

      @NotNull
      public final List<Annunciator.Lamp> getLamps() {
         return this.lamps;
      }

      public final int getSeat() {
         return this.seat;
      }

      public final void setSeat(int var1) {
         this.seat = var1;
      }

      @NotNull
      public final Vector3f point(float x, float y, float back) {
         Vector3f var10000 = new Vector3f((Vector3fc)this.centre)
            .add((Vector3fc)new Vector3f((Vector3fc)this.right).mul(x))
            .add((Vector3fc)new Vector3f((Vector3fc)this.up).mul(y))
            .sub((Vector3fc)new Vector3f((Vector3fc)this.normal).mul(back));
         Intrinsics.checkNotNullExpressionValue(var10000, "sub(...)");
         return var10000;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final Annunciator.Panel of(@NotNull DefaultVehicleResource.CockpitGaugesResource.Gauge d) {
            Intrinsics.checkNotNullParameter(d, "d");
            Vector3f var10000 = this.vec(d.center);
            if (var10000 == null) {
               return null;
            } else {
               Vector3f c = var10000;
               var10000 = this.vec(d.normal);
               if (var10000 != null) {
                  Vector3f var6 = var10000;
                  int $i$a$_takeIf_Annunciator$Panel$Companion$of$n$1 = 0;
                  var10000 = var6.lengthSquared() > 1.0E-6F ? var6 : null;
                  if (var10000 != null) {
                     var10000 = var10000.normalize();
                     if (var10000 != null) {
                        Vector3f n = var10000;
                        var10000 = this.vec(d.up);
                        if (var10000 == null) {
                           return null;
                        }

                        Vector3f u = var10000;
                        var6 = u.sub((Vector3fc)new Vector3f((Vector3fc)n).mul(u.dot((Vector3fc)n)));
                        $i$a$_takeIf_Annunciator$Panel$Companion$of$n$1 = 0;
                        var10000 = var6.lengthSquared() > 1.0E-6F ? var6 : null;
                        if (var10000 != null) {
                           var10000 = var10000.normalize();
                           if (var10000 != null) {
                              u = var10000;
                              double w = d.width != null ? d.width : d.diameter;
                              double h = d.height != null ? d.height : d.diameter;
                              if (w > 0.01 && w < 1.0 && h > 0.01 && h < 1.0) {
                                 Object[] $this$orEmpty$iv = d.lamps;
                                 int $i$f$orEmpty = 0;
                                 var10000 = $this$orEmpty$iv;
                                 if ($this$orEmpty$iv == null) {
                                    var10000 = new DefaultVehicleResource.CockpitGaugesResource.Lamp[0];
                                 }

                                 $this$orEmpty$iv = ArraysKt.filterNotNull(var10000);
                                 $i$f$orEmpty = 0;
                                 var destination$iv$iv = new ArrayList();
                                 int $i$f$filterTo = 0;

                                 for (Object element$iv$iv : $this$orEmpty$iv) {
                                    DefaultVehicleResource.CockpitGaugesResource.Lamp it = (DefaultVehicleResource.CockpitGaugesResource.Lamp)element$iv$iv;
                                    int $i$a$_filter_Annunciator$Panel$Companion$of$lamps$1 = 0;
                                    CharSequence var19 = it.text;
                                    if (var19 != null && !StringsKt.isBlank(var19)) {
                                       destination$iv$iv.add(element$iv$iv);
                                    }
                                 }

                                 $this$orEmpty$iv = (Iterable & List)destination$iv$iv;
                                 $i$f$orEmpty = 0;
                                 destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$orEmpty$iv, 10));
                                 $i$f$filterTo = 0;

                                 for (Object item$iv$iv : $this$orEmpty$iv) {
                                    DefaultVehicleResource.CockpitGaugesResource.Lamp var33 = (DefaultVehicleResource.CockpitGaugesResource.Lamp)item$iv$iv;
                                    int $i$a$_map_Annunciator$Panel$Companion$of$lamps$2 = 0;
                                    String var10002 = var33.text;
                                    Intrinsics.checkNotNullExpressionValue(var33.text, "text");
                                    destination$iv$iv.add(
                                       new Annunciator.Lamp(
                                          StringsKt.trim(var10002).toString(),
                                          Annunciator.Condition.Companion.of(var33.condition),
                                          Annunciator.Colour.Companion.of(var33.colour)
                                       )
                                    );
                                 }

                                 List lamps = (List)destination$iv$iv;
                                 if (lamps.isEmpty()) {
                                    return null;
                                 }

                                 $this$orEmpty$iv = new Vector3f((Vector3fc)u).cross((Vector3fc)n).normalize();
                                 Intrinsics.checkNotNull($this$orEmpty$iv);
                                 return new Annunciator.Panel(
                                    c,
                                    n,
                                    u,
                                    $this$orEmpty$iv,
                                    (float)(w / 2),
                                    (float)(h / 2),
                                    RangesKt.coerceIn((float)d.depth, 0.004F, 0.1F),
                                    RangesKt.coerceIn(d.columns != null ? d.columns : 3, 1, 8),
                                    lamps
                                 );
                              }

                              return null;
                           }
                        }

                        return null;
                     }
                  }
               }

               return null;
            }
         }

         private final Vector3f vec(double[] a) {
            if (a != null) {
               boolean var18;
               label47: {
                  int $i$a$_takeIf_Annunciator$Panel$Companion$vec$1 = 0;
                  if (a.length == 3) {
                     double[] $this$all$iv = a;
                     int $i$f$all = 0;
                     int var8 = 0;
                     int var9 = a.length;

                     while (true) {
                        if (var8 >= var9) {
                           var18 = true;
                           break;
                        }

                        double element$iv = $this$all$iv[var8];
                        int $i$a$_all_Annunciator$Panel$Companion$vec$1$1 = 0;
                        if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                           var18 = false;
                           break;
                        }

                        var8++;
                     }

                     if (var18) {
                        var18 = true;
                        break label47;
                     }
                  }

                  var18 = false;
               }

               double[] var2 = var18 ? a : null;
               if (var2 != null) {
                  int $i$a$_let_Annunciator$Panel$Companion$vec$2 = 0;
                  return new Vector3f(-((float)var2[0]), (float)var2[1], -((float)var2[2]));
               }
            }

            return null;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      private static final class ParsedPanels {
      @NotNull
      private final List<Annunciator.Panel> panels;
      private final boolean hasGearLamp;

      public ParsedPanels(@NotNull List<Annunciator.Panel> panels, boolean hasGearLamp) {
         super();
         Intrinsics.checkNotNullParameter(panels, "panels");
         this.panels = panels;
         this.hasGearLamp = hasGearLamp;
      }

      @NotNull
      public final List<Annunciator.Panel> getPanels() {
         return this.panels;
      }

      public final boolean getHasGearLamp() {
         return this.hasGearLamp;
      }
   }

      private static final class TargetTexture extends AbstractTexture {
      @NotNull
      private final RenderTarget target;

      public TargetTexture(@NotNull RenderTarget target) {
         super();
         Intrinsics.checkNotNullParameter(target, "target");
         this.target = target;
      }

      public int getId() {
         return this.target.getColorTextureId();
      }

      public void load(@NotNull ResourceManager manager) {
         Intrinsics.checkNotNullParameter(manager, "manager");
      }

      public void releaseId() {
      }

      public void setFilter(boolean blur, boolean mipmap) {
         GlStateManager._bindTexture(this.getId());
         GlStateManager._texParameter(3553, 10241, 9729);
         GlStateManager._texParameter(3553, 10240, 9729);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Annunciator.Condition.values().length];

         try {
            var0[Annunciator.Condition.NONE.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Annunciator.Condition.MASTER_CAUTION.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Annunciator.Condition.MASTER_WARNING.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
