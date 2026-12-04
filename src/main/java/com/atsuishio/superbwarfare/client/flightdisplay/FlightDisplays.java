package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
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
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FlightDisplays {
   @NotNull
   public static final FlightDisplays INSTANCE = new FlightDisplays();
   @NotNull
   private static final Logger LOGGER = Mod.LOGGER;
   private static int loggedRender;
   @NotNull
   private static final ResourceLocation HOUSING_TEXTURE = Mod.Companion.loc("textures/misc/flight_display_housing.png");
   private static final int SUPERSAMPLE = 1;
   private static final double MAX_RENDER_DISTANCE_SQ = 9216.0;
   private static final double DETAIL_DISTANCE_SQ = 1024.0;
   private static final double OTHER_AIRCRAFT_DETAIL_DISTANCE_SQ = 256.0;
   private static final double STATIC_OTHER_AIRCRAFT_DETAIL_DISTANCE_SQ = 100.0;
   private static final double CRT_DETAIL_DISTANCE_SQ = 100.0;
   public static final long LIVE_REPAINT_NANOS = 50000000L;
   public static final int MAX_LIVE_SLOTS = 8;
   public static final int MAX_STILL_SLOTS = 12;
   private static final double BEZEL = 0.12;
   private static final float FACE = 0.006F;
   private static int controlVehicleId = -1;
   private static int controlSeat = -1;
   @NotNull
   private static final HashMap<Integer, Integer> displayPageIndex = new HashMap<>();
   private static int radarRangeStep;
   private static boolean radarModeTws;
   @NotNull
   private static final ArrayList<FlightDisplays.LiveSlot> liveSlots = new ArrayList<>(8);
   @NotNull
   private static final HashMap<FlightDisplays.RenderSpec, FlightDisplays.LiveSlot> liveSpecToSlot = new HashMap<>();
   @NotNull
   private static final ArrayList<FlightDisplays.StillSlot> stillSlots = new ArrayList<>(12);
   @NotNull
   private static final HashMap<FlightDisplays.RenderSpec, FlightDisplays.StillSlot> stillSpecToSlot = new HashMap<>();
   @NotNull
   private static final LinkedHashSet<FlightDisplays.RenderSpec> stillRequested = new LinkedHashSet<>();
   private static long stillClock;
   private static int liveVehicleId = -1;
   private static int liveSeat = -1;
   private static boolean failed;
   private static boolean loggedFirstLive;
   private static int paintsLogged;
   private static boolean tickLogged;
   private static long lastLivePaint;
   @NotNull
   private static final IdentityFitCache<DefaultVehicleResource.FlightDisplaysResource.Display, FlightDisplays.CachedDisplayGeometry> geometryCache = new IdentityFitCache<>(
      FlightDisplays::geometryCache$lambda$9
   );
   @NotNull
   private static final ArrayList<FlightDisplays.DrawItem> drawPool = new ArrayList<>(16);
   @NotNull
   private static final ArrayList<ResourceLocation> texGroupOrder = new ArrayList<>(12);
   @NotNull
   private static final HashMap<ResourceLocation, ArrayList<FlightDisplays.DrawItem>> texGroupItems = new HashMap<>();
   @NotNull
   private static final Vector3f scratchNormal = new Vector3f();
   private static final int CRT_GRID = 6;
   private static final float CRT_BARREL = 0.075F;
   private static final float CRT_FILL = 0.965F;
   private static final float CRT_BULGE = 0.05F;
   @NotNull
   private static final float[][] BLOOM_OFFSETS;
   @Nullable
   private static Object planformSource;
   @Nullable
   private static double[][] planformCache;

   private FlightDisplays() {
   }

   public final boolean isAirlinerId$superbwarfare(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      String var10000 = StringsKt.substringAfter$default(id, ':', null, 2, null).toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
      String name = var10000;
      return StringsKt.contains$default(name, "757", false, 2, null) || StringsKt.contains$default(name, "md_11", false, 2, null);
   }

   public final int quantizeAspect$superbwarfare(float aspect) {
      return !Float.isInfinite(aspect) && !Float.isNaN(aspect) && !(Math.abs(aspect - 1.0F) <= 0.08F)
         ? RangesKt.coerceIn(MathKt.roundToInt(RangesKt.coerceIn(aspect, 0.45F, 2.2F) * 20.0F), 9, 44)
         : 20;
   }

   @NotNull
   public final FlightDisplays.AspectTransform aspectTransform$superbwarfare(int aspectBucket) {
      float aspect = aspectBucket / 20.0F;
      if (Math.abs(aspect - 1.0F) <= 0.08F) {
         return new FlightDisplays.AspectTransform(1.0F, 1.0F, 0.0F, 0.0F);
      } else {
         float scaleX = aspect > 1.0F ? RangesKt.coerceIn(1.0F / aspect, 0.45F, 1.0F) : 1.0F;
         float scaleY = aspect < 1.0F ? RangesKt.coerceIn(aspect, 0.45F, 1.0F) : 1.0F;
         float half = 256.0F;
         return new FlightDisplays.AspectTransform(scaleX, scaleY, half * (1.0F - scaleX), half * (1.0F - scaleY));
      }
   }

   @Nullable
   public final Double activeRadarRangeOverride$superbwarfare() {
      int var1 = RadarDisplayState.Companion.getSELECTABLE_SCALES().length;
      int var2 = radarRangeStep;
      return (1 <= var2 ? var2 <= var1 : false) ? RadarDisplayState.Companion.getSELECTABLE_SCALES()[radarRangeStep - 1] : null;
   }

   @NotNull
   public final String activeRadarMode$superbwarfare() {
      return radarModeTws ? "TWS" : "RWS";
   }

   public final void resetInteractiveState$superbwarfare() {
      controlVehicleId = -1;
      controlSeat = -1;
      displayPageIndex.clear();
      radarRangeStep = 0;
      radarModeTws = false;
   }

   @NotNull
   public final List<DisplayPageKind> resolveDisplayPages$superbwarfare(
      @NotNull DefaultVehicleResource.FlightDisplaysResource.Display display, @NotNull DisplayTheme theme, boolean isAirliner
   ) {
      Intrinsics.checkNotNullParameter(display, "display");
      Intrinsics.checkNotNullParameter(theme, "theme");
      if (StringsKt.equals(display.kind, "SENSOR", true)) {
         return CollectionsKt.listOf(DisplayPageKind.SENSOR);
      } else {
         List var36;
         if (display.pages != null) {
            Object[] $this$mapNotNull$iv = display.pages;
            int $i$f$mapNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            Object[] $this$forEach$iv$iv$iv = $this$mapNotNull$iv;
            int $i$f$forEach = 0;
            int element$iv$iv = 0;

            for (int it = $this$mapNotNull$iv.length; element$iv$iv < it; element$iv$iv++) {
               Object element$iv$iv$iv = $this$forEach$iv$iv$iv[element$iv$iv];
               int $i$a$-forEach-ArraysKt___ArraysKt$mapNotNullTo$1$iv$iv = 0;
               int $i$a$-mapNotNull-FlightDisplays$resolveDisplayPages$authored$1 = 0;
               DisplayPageKind var10000 = DisplayPageKind.Companion.parseOrNull((String)element$iv$iv$iv);
               if (var10000 != null) {
                  Object it$iv$iv = var10000;
                  int $i$a$-let-ArraysKt___ArraysKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            var $this$filter$iv = (Iterable & List)destination$iv$iv;
            int $i$f$filter = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               DisplayPageKind itx = (DisplayPageKind)element$iv$ivx;
               int $i$a$-filter-FlightDisplays$resolveDisplayPages$authored$2 = 0;
               if (!itx.getSensor()) {
                  destination$iv$ivx.add(element$iv$ivx);
               }
            }

            var36 = CollectionsKt.distinct((Iterable & List)destination$iv$ivx);
         } else {
            var36 = null;
         }

         List authored = var36;
         Collection rawDefault = authored;
         if (rawDefault != null && !rawDefault.isEmpty()) {
            return authored;
         } else {
            DisplayPageKind var37 = DisplayPageKind.Companion.parseOrNull(display.defaultPage);
            if (var37 == null) {
               var37 = DisplayPageKind.Companion.of(display.kind);
            }

            DisplayPageKind rawDefaultx = var37;
            DisplayPageKind primary = rawDefaultx == DisplayPageKind.PFD && theme.getHelicopter() ? DisplayPageKind.HELI_PFD : rawDefaultx;
            if (isAirliner || primary.getAirliner() != null) {
               DisplayPageKind[] var28 = new DisplayPageKind[]{
                  DisplayPageKind.EADI, DisplayPageKind.EHSI, DisplayPageKind.EICAS_UPPER, DisplayPageKind.EICAS_LOWER
               };
               var36 = CollectionsKt.listOf(var28);
            } else if (theme.getHelicopter()) {
               DisplayPageKind[] var26 = new DisplayPageKind[]{
                  DisplayPageKind.HELI_PFD, DisplayPageKind.RADAR_PPI, DisplayPageKind.STORES, DisplayPageKind.RWR, DisplayPageKind.ROTOR, DisplayPageKind.HSI
               };
               var36 = CollectionsKt.listOf(var26);
            } else {
               DisplayPageKind[] var27 = new DisplayPageKind[]{
                  DisplayPageKind.PFD, DisplayPageKind.RADAR, DisplayPageKind.STORES, DisplayPageKind.RWR, DisplayPageKind.ENG, DisplayPageKind.HSI
               };
               var36 = CollectionsKt.listOf(var27);
            }

            List defaults = var36;
            LinkedHashSet out = new LinkedHashSet();
            out.add(primary);
            out.addAll(defaults);
            return CollectionsKt.toList(out);
         }
      }
   }

   @NotNull
   public final DisplayPageKind activePageKind$superbwarfare(
      int displayIndex,
      @NotNull DefaultVehicleResource.FlightDisplaysResource.Display display,
      @NotNull DisplayTheme theme,
      boolean isAirliner,
      boolean liveOverrides
   ) {
      Intrinsics.checkNotNullParameter(display, "display");
      Intrinsics.checkNotNullParameter(theme, "theme");
      List pages = this.resolveDisplayPages$superbwarfare(display, theme, isAirliner);
      if (pages.size() <= 1) {
         return (DisplayPageKind)CollectionsKt.first(pages);
      } else {
         int var10000;
         if (display.defaultPage != null) {
            String def = display.defaultPage;
            int $i$a$-let-FlightDisplays$activePageKind$defaultIdx$1 = 0;
            DisplayPageKind target = DisplayPageKind.Companion.parseOrNull(def);
            var10000 = target != null ? RangesKt.coerceAtLeast(pages.indexOf(target), 0) : 0;
         } else {
            var10000 = 0;
         }

         int defaultIdx = var10000;
         if (!liveOverrides) {
            return (DisplayPageKind)pages.get(defaultIdx);
         } else {
            Integer var12 = displayPageIndex.get(displayIndex);
            int idx = var12 != null ? var12 : defaultIdx;
            return (DisplayPageKind)pages.get((idx % pages.size() + pages.size()) % pages.size());
         }
      }
   }

   @NotNull
   public final List<Integer> sideDisplayIndices$superbwarfare(
      @NotNull DefaultVehicleResource.FlightDisplaysResource.Display[] displays, int seat, boolean leftSide
   ) {
      Intrinsics.checkNotNullParameter(displays, "displays");
      Iterable $this$filter$iv = (Iterable)ArraysKt.getIndices(displays);
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         int i = ((Number)element$iv$iv).intValue();
         int $i$a$-filter-FlightDisplays$sideDisplayIndices$candidates$1 = 0;
         DefaultVehicleResource.FlightDisplaysResource.Display d = displays[i];
         if (d.seat == seat && !StringsKt.equals(d.kind, "SENSOR", true)) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List candidates = (List)destination$iv$iv;
      if (candidates.isEmpty()) {
         return CollectionsKt.emptyList();
      } else if (candidates.size() == 1) {
         return candidates;
      } else {
         Iterable $this$filter$ivx = candidates;
         int $i$f$filterx = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTox = 0;

         for (Object element$iv$ivx : $this$filter$ivx) {
            double var34;
            label84: {
               int it = ((Number)element$iv$ivx).intValue();
               int $i$a$-filter-FlightDisplays$sideDisplayIndices$left$1 = 0;
               if (displays[it].center != null) {
                  Double var10000 = ArraysKt.getOrNull(displays[it].center, 0);
                  if (var10000 != null) {
                     var34 = var10000;
                     break label84;
                  }
               }

               var34 = 0.0;
            }

            if (var34 > 0.03) {
               destination$iv$ivx.add(element$iv$ivx);
            }
         }

         List left = (List)destination$iv$ivx;
         Iterable $this$filter$ivxx = candidates;
         int $i$f$filterxx = 0;
         var destination$iv$ivxx = new ArrayList();
         int $i$f$filterToxx = 0;

         for (Object element$iv$ivx : $this$filter$ivxx) {
            double var36;
            label74: {
               int it = ((Number)element$iv$ivx).intValue();
               int $i$a$-filter-FlightDisplays$sideDisplayIndices$right$1 = 0;
               if (displays[it].center != null) {
                  Double var35 = ArraysKt.getOrNull(displays[it].center, 0);
                  if (var35 != null) {
                     var36 = var35;
                     break label74;
                  }
               }

               var36 = 0.0;
            }

            if (var36 < -0.03) {
               destination$iv$ivxx.add(element$iv$ivx);
            }
         }

         List right = (List)destination$iv$ivxx;
         List chosen = leftSide ? left : right;
         if (!chosen.isEmpty()) {
            return chosen;
         } else {
            int mid = candidates.size() / 2;
            return leftSide ? candidates.subList(0, RangesKt.coerceAtLeast(mid, 1)) : candidates.subList(mid, candidates.size());
         }
      }
   }

   @Nullable
   public final DisplayPageKind cycleMfdSide$superbwarfare(
      @NotNull DefaultVehicleResource.FlightDisplaysResource.Display[] displays, int seat, @NotNull String vehicleId, boolean isHelicopter, boolean leftSide
   ) {
      Intrinsics.checkNotNullParameter(displays, "displays");
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      List indices = this.sideDisplayIndices$superbwarfare(displays, seat, leftSide);
      if (indices.isEmpty()) {
         return null;
      } else {
         boolean isAirliner = this.isAirlinerId$superbwarfare(vehicleId);
         DisplayPageKind lastKind = null;
         Iterator var9 = indices.iterator();

         while (var9.hasNext()) {
            int idx = ((Number)var9.next()).intValue();
            DefaultVehicleResource.FlightDisplaysResource.Display d = displays[idx];
            DisplayTheme theme = DisplayTheme.Companion.resolve(d.theme, vehicleId, isHelicopter);
            List pages = this.resolveDisplayPages$superbwarfare(d, theme, isAirliner);
            if (pages.size() > 1) {
               Integer var10000 = displayPageIndex.get(idx);
               int var22;
               if (var10000 != null) {
                  var22 = var10000;
               } else {
                  label29: {
                     if (d.defaultPage != null) {
                        String def = d.defaultPage;
                        int $i$a$-let-FlightDisplays$cycleMfdSide$current$1 = 0;
                        DisplayPageKind var23 = DisplayPageKind.Companion.parseOrNull(def);
                        Integer var24;
                        if (var23 != null) {
                           DisplayPageKind it = var23;
                           int $i$a$-let-FlightDisplays$cycleMfdSide$current$1$1 = 0;
                           var24 = RangesKt.coerceAtLeast(pages.indexOf(it), 0);
                        } else {
                           var24 = null;
                        }

                        if (var24 != null) {
                           var22 = var24;
                           break label29;
                        }
                     }

                     var22 = 0;
                  }
               }

               int current = var22;
               int next = (current + 1) % pages.size();
               Integer var16 = idx;
               Integer var17 = next;
               displayPageIndex.put(var16, var17);
               lastKind = (DisplayPageKind)pages.get(next);
            }
         }

         lastLivePaint = 0L;
         return lastKind;
      }
   }

   @NotNull
   public final String cycleRadarSetting$superbwarfare(boolean toggleMode) {
      if (toggleMode) {
         radarModeTws = !radarModeTws;
      } else {
         radarRangeStep = (radarRangeStep + 1) % (RadarDisplayState.Companion.getSELECTABLE_SCALES().length + 1);
      }

      String var6;
      label20: {
         lastLivePaint = 0L;
         Double var10000 = this.activeRadarRangeOverride$superbwarfare();
         if (var10000 != null) {
            double it = var10000.doubleValue();
            int $i$a$-let-FlightDisplays$cycleRadarSetting$rangeLabel$1 = 0;
            var6 = MathKt.roundToInt(it) + "m";
            if (var6 != null) {
               break label20;
            }
         }

         var6 = "AUTO";
      }

      String rangeLabel = var6;
      return rangeLabel + " " + this.activeRadarMode$superbwarfare();
   }

   @SubscribeEvent
   public final void onClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         Entity seat = player != null ? player.getVehicle() : null;
         VehicleEntity vehicle = seat instanceof VehicleEntity ? (VehicleEntity)seat : null;
         if (vehicle != null && mc.screen == null && !vehicle.isWreck()) {
            int seatx = FlightDisplayState.Companion.crewSeat(vehicle);
            if (controlVehicleId != vehicle.getId() || controlSeat != seatx) {
               this.resetInteractiveState$superbwarfare();
               controlVehicleId = vehicle.getId();
               controlSeat = seatx;
            }

            DefaultVehicleResource.FlightDisplaysResource resource = this.displays(vehicle);
            DefaultVehicleResource.FlightDisplaysResource.Display[] list = resource != null ? resource.displays : null;
            String vid = VehicleResource.getDefault(vehicle).getId().toString();
            boolean isHeli = vehicle.getVehicleType() == VehicleType.HELICOPTER;
            DisplayTheme theme = DisplayTheme.Companion.resolve(null, vid, isHeli);
            boolean cycledLeft = false;

            while (ModKeyMappings.MFD_CYCLE_LEFT.consumeClick()) {
               cycledLeft = true;
            }

            if (cycledLeft && list != null && list.length != 0) {
               DisplayPageKind next = this.cycleMfdSide$superbwarfare(list, seatx, vid, isHeli, true);
               if (next != null) {
                  String prefix = theme.getCyrillic() ? "Л-МФИ" : "L-MFD";
                  player.displayClientMessage((Component)Component.literal(prefix + ": " + next.name()), true);
               }
            }

            boolean cycledRight = false;

            while (ModKeyMappings.MFD_CYCLE_RIGHT.consumeClick()) {
               cycledRight = true;
            }

            if (cycledRight && list != null && list.length != 0) {
               DisplayPageKind next = this.cycleMfdSide$superbwarfare(list, seatx, vid, isHeli, false);
               if (next != null) {
                  String prefix = theme.getCyrillic() ? "П-МФИ" : "R-MFD";
                  player.displayClientMessage((Component)Component.literal(prefix + ": " + next.name()), true);
               }
            }

            boolean cycledRadar = false;

            while (ModKeyMappings.RADAR_CYCLE_RANGE.consumeClick()) {
               cycledRadar = true;
            }

            if (cycledRadar) {
               String label = this.cycleRadarSetting$superbwarfare(Screen.hasShiftDown());
               String prefix = theme.getCyrillic() ? "РЛС" : "RADAR";
               player.displayClientMessage((Component)Component.literal(prefix + ": " + label), true);
            }
         } else {
            while (ModKeyMappings.MFD_CYCLE_LEFT.consumeClick()) {
            }

            while (ModKeyMappings.MFD_CYCLE_RIGHT.consumeClick()) {
            }

            while (ModKeyMappings.RADAR_CYCLE_RANGE.consumeClick()) {
            }
         }
      }
   }

   private final void disposeTarget(RenderTarget target, ResourceLocation location) {
      RenderSystem.assertOnRenderThread();

      try {
         Minecraft.getInstance().textureManager.release(location);
      } finally {
         target.destroyBuffers();
      }
   }

   public final void resetResources() {
      List oldLive = CollectionsKt.toList(liveSlots);
      List oldStill = CollectionsKt.toList(stillSlots);
      liveSlots.clear();
      liveSpecToSlot.clear();
      stillSlots.clear();
      stillSpecToSlot.clear();
      stillRequested.clear();
      stillClock = 0L;
      liveVehicleId = -1;
      liveSeat = -1;
      failed = false;
      lastLivePaint = 0L;
      planformSource = null;
      planformCache = null;
      geometryCache.clear();
      this.resetInteractiveState$superbwarfare();
      AirlinerDisplayPainter.INSTANCE.resetState();

      for (FlightDisplays.LiveSlot slot : oldLive) {
         this.disposeTarget(slot.getTarget(), slot.getTexture());
      }

      for (FlightDisplays.StillSlot slot : oldStill) {
         this.disposeTarget(slot.getTarget(), slot.getTexture());
      }
   }

   private final FlightDisplays.LiveSlot acquireLiveSlot(int slotIndex) {
      while (liveSlots.size() <= slotIndex) {
         int i = liveSlots.size();
         ResourceLocation loc = Mod.Companion.loc("dynamic/flight_display_live_slot_" + i);
         liveSlots.add(new FlightDisplays.LiveSlot(i, loc, this.create(loc)));
      }

      Object var10000 = liveSlots.get(slotIndex);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (FlightDisplays.LiveSlot)var10000;
   }

   private final FlightDisplays.StillSlot prepareStillSlot(FlightDisplays.RenderSpec spec) {
      FlightDisplays.StillSlot slot = stillSpecToSlot.get(spec);
      if (slot != null) {
         int $i$a$-let-FlightDisplays$prepareStillSlot$1 = 0;
         stillClock++;
         slot.setLastUsed(stillClock);
         return slot;
      } else {
         FlightDisplays.StillSlot var10000;
         if (stillSlots.size() < 12) {
            int i = stillSlots.size();
            ResourceLocation loc = Mod.Companion.loc("dynamic/flight_display_still_slot_" + i);
            FlightDisplays.StillSlot var5 = new FlightDisplays.StillSlot(i, loc, this.create(loc), null, 0L, 24, null);
            int $i$a$-also-FlightDisplays$prepareStillSlot$slot$1 = 0;
            stillSlots.add(var5);
            var10000 = var5;
         } else {
            Iterable $this$minBy$iv = stillSlots;
            int $i$f$minByOrThrow = 0;
            Iterator iterator$iv = $this$minBy$iv.iterator();
            if (!iterator$iv.hasNext()) {
               throw new NoSuchElementException();
            }

            Object minElem$iv = iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               var10000 = (FlightDisplays.StillSlot)minElem$iv;
            } else {
               FlightDisplays.StillSlot it = (FlightDisplays.StillSlot)minElem$iv;
               int $i$a$-minByOrThrow-FlightDisplays$prepareStillSlot$slot$2 = 0;
               long minValue$iv = it.getLastUsed();

               do {
                  Object e$iv = iterator$iv.next();
                  FlightDisplays.StillSlot itx = (FlightDisplays.StillSlot)e$iv;
                  int $i$a$-minByOrThrow-FlightDisplays$prepareStillSlot$slot$2x = 0;
                  long v$iv = itx.getLastUsed();
                  if (minValue$iv > v$iv) {
                     minElem$iv = e$iv;
                     minValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               var10000 = (FlightDisplays.StillSlot)minElem$iv;
            }

            Object var15 = var10000;
            FlightDisplays.StillSlot evicted = (FlightDisplays.StillSlot)var15;
            int $i$a$-also-FlightDisplays$prepareStillSlot$slot$3 = 0;
            FlightDisplays.RenderSpec var28 = evicted.getSpec();
            if (var28 != null) {
               minElem$iv = var28;
               int $i$a$-let-FlightDisplays$prepareStillSlot$slot$3$1 = 0;
               stillSpecToSlot.remove(minElem$iv);
            }

            var10000 = (FlightDisplays.StillSlot)var15;
         }

         slot = var10000;
         slot.setSpec(spec);
         stillClock++;
         slot.setLastUsed(stillClock);
         stillSpecToSlot.put(spec, slot);
         return slot;
      }
   }

   private final FlightDisplays.RenderSpec specFor(
      int displayIndex,
      DefaultVehicleResource.FlightDisplaysResource.Display display,
      FlightDisplays.CachedDisplayGeometry geom,
      String vehicleId,
      boolean isHelicopter,
      boolean isAirliner,
      boolean liveOverrides
   ) {
      DisplayTheme theme = DisplayTheme.Companion.resolve(display.theme, vehicleId, isHelicopter);
      DisplayPageKind kind = this.activePageKind$superbwarfare(displayIndex, display, theme, isAirliner, liveOverrides);
      DisplayPalette palette = DisplayPalette.Companion.of(display.style, isAirliner || kind.getAirliner() != null);
      return new FlightDisplays.RenderSpec(kind, palette, theme, geom.getAspectBucket(), isAirliner);
   }

   @SubscribeEvent
   public final void onRenderTick(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START && !AircraftSensorRenderPass.active()) {
         AircraftSensorDisplay.INSTANCE.renderTick(event.renderTickTime);
         if (!failed) {
            if (!tickLogged) {
               tickLogged = true;
               LOGGER.info("Flight displays: render tick hook active");
            }

            try {
               CockpitGauges.INSTANCE.renderTick(event.renderTickTime);
            } catch (Throwable var31) {
               LOGGER.error("Cockpit gauges failed", var31);
            }

            try {
               Annunciator.INSTANCE.renderTick(event.renderTickTime);
            } catch (Throwable var30) {
               LOGGER.error("Annunciator panels failed", var30);
            }

            HeadUpDisplay.INSTANCE.renderTick(event.renderTickTime);
            if (!stillRequested.isEmpty()) {
               List pending = CollectionsKt.toList(stillRequested);
               stillRequested.clear();

               for (FlightDisplays.RenderSpec spec : pending) {
                  if (!stillSpecToSlot.containsKey(spec)) {
                     try {
                        FlightDisplays.StillSlot slot = this.prepareStillSlot(spec);
                        this.paint(slot.getTarget(), spec, FlightDisplayState.STILL, RadarDisplayState.STILL, StoresDisplayState.STILL, RwrDisplayState.STILL);
                     } catch (Throwable var29) {
                        failed = true;
                        LOGGER.error("Flight display still image failed; displays disabled for this session", var29);
                        return;
                     }
                  }
               }
            }

            if (BvpSettingsConfig.instrumentsStatic()) {
               liveVehicleId = -1;
            } else {
               Minecraft mc = Minecraft.getInstance();
               if (mc.options.getCameraType() == CameraType.FIRST_PERSON && mc.screen == null) {
                  if (mc.player != null) {
                     LocalPlayer player = mc.player;
                     Entity list = player.getVehicle();
                     VehicleEntity var10000 = list instanceof VehicleEntity ? (VehicleEntity)list : null;
                     if ((list instanceof VehicleEntity ? (VehicleEntity)list : null) == null) {
                        FlightDisplays $this$onRenderTick_u24lambda_u2415 = this;
                        int $i$a$-run-FlightDisplays$onRenderTick$vehicle$1 = 0;
                        liveVehicleId = -1;
                     } else {
                        VehicleEntity vehicle = var10000;
                        DefaultVehicleResource.FlightDisplaysResource var74 = this.displays(vehicle);
                        if (var74 == null) {
                           FlightDisplays $this$onRenderTick_u24lambda_u2416 = this;
                           int $i$a$-run-FlightDisplays$onRenderTick$resource$1 = 0;
                           liveVehicleId = -1;
                        } else {
                           DefaultVehicleResource.FlightDisplaysResource resource = var74;
                           DefaultVehicleResource.FlightDisplaysResource.Display[] listx = resource.displays;
                           if (listx != null && listx.length != 0 && !vehicle.isWreck() && !Intrinsics.areEqual(resource.still, true)) {
                              int seat = FlightDisplayState.Companion.crewSeat(vehicle);
                              if (controlVehicleId != vehicle.getId() || controlSeat != seat) {
                                 this.resetInteractiveState$superbwarfare();
                                 controlVehicleId = vehicle.getId();
                                 controlSeat = seat;
                              }

                              String vid = VehicleResource.getDefault(vehicle).getId().toString();
                              boolean isAirliner = this.isAirlinerId$superbwarfare(vid);
                              boolean isHeli = vehicle.getVehicleType() == VehicleType.HELICOPTER;
                              LinkedHashSet specs = new LinkedHashSet();
                              int i = 0;

                              for (int var13 = listx.length; i < var13; i++) {
                                 DefaultVehicleResource.FlightDisplaysResource.Display d = listx[i];
                                 if (d.seat == seat && !StringsKt.equals(d.kind, "SENSOR", true)) {
                                    IdentityFitCache var75 = geometryCache;
                                    Intrinsics.checkNotNull(d);
                                    FlightDisplays.CachedDisplayGeometry var76 = (FlightDisplays.CachedDisplayGeometry)var75.get(d);
                                    if (var76 != null) {
                                       FlightDisplays.CachedDisplayGeometry geom = var76;
                                       specs.add(this.specFor(i, d, geom, vid, isHeli, isAirliner, true));
                                       if (specs.size() >= 8) {
                                          break;
                                       }
                                    }
                                 }
                              }

                              if (specs.isEmpty()) {
                                 liveVehicleId = -1;
                              } else {
                                 long now = System.nanoTime();
                                 if (liveVehicleId != vehicle.getId()
                                    || liveSeat != seat
                                    || !Intrinsics.areEqual(specs, liveSpecToSlot.keySet())
                                    || now - lastLivePaint >= 50000000L) {
                                    lastLivePaint = now;
                                    FlightDisplayState var77 = FlightDisplayState.Companion.sample(vehicle, event.renderTickTime);
                                    if (var77 != null) {
                                       FlightDisplayState state = var77;
                                       if (isAirliner) {
                                          var $this$any$iv = specs;
                                          int $i$f$any = 0;
                                          boolean var78;
                                          if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                                             var78 = false;
                                          } else {
                                             label342: {
                                                for (Object element$iv : $this$any$iv) {
                                                   FlightDisplays.RenderSpec it = (FlightDisplays.RenderSpec)element$iv;
                                                   int $i$a$-any-FlightDisplays$onRenderTick$1 = 0;
                                                   if (it.getKind().getAirliner() != null) {
                                                      var78 = true;
                                                      break label342;
                                                   }
                                                }

                                                var78 = false;
                                             }
                                          }

                                          if (var78) {
                                             AirlinerFailures.INSTANCE.update(vehicle);
                                          }
                                       }

                                       var $this$any$ivx = specs;
                                       int $i$f$anyx = 0;
                                       boolean var79;
                                       if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                                          var79 = false;
                                       } else {
                                          label343: {
                                             for (Object element$ivx : $this$any$ivx) {
                                                FlightDisplays.RenderSpec it = (FlightDisplays.RenderSpec)element$ivx;
                                                int $i$a$-any-FlightDisplays$onRenderTick$needsBScope$1 = 0;
                                                if (it.getKind() == DisplayPageKind.RADAR) {
                                                   var79 = true;
                                                   break label343;
                                                }
                                             }

                                             var79 = false;
                                          }
                                       }

                                       boolean needsBScope = var79;
                                       var $this$any$ivxx = specs;
                                       int $i$f$anyxx = 0;
                                       boolean var80;
                                       if ($this$any$ivxx instanceof Collection && ((Collection)$this$any$ivxx).isEmpty()) {
                                          var80 = false;
                                       } else {
                                          label344: {
                                             for (Object element$ivxx : $this$any$ivxx) {
                                                FlightDisplays.RenderSpec it = (FlightDisplays.RenderSpec)element$ivxx;
                                                int $i$a$-any-FlightDisplays$onRenderTick$needsPpi$1 = 0;
                                                if (it.getKind() == DisplayPageKind.RADAR_PPI) {
                                                   var80 = true;
                                                   break label344;
                                                }
                                             }

                                             var80 = false;
                                          }
                                       }

                                       boolean needsPpi = var80;
                                       Double rangeOvr = this.activeRadarRangeOverride$superbwarfare();
                                       String modeOvr = this.activeRadarMode$superbwarfare();
                                       RadarDisplayState radarBScope = needsBScope
                                          ? RadarDisplayState.Companion.sample(vehicle, event.renderTickTime, rangeOvr, modeOvr, false)
                                          : RadarDisplayState.STILL;
                                       RadarDisplayState radarPpi = needsPpi
                                          ? RadarDisplayState.Companion.sample(vehicle, event.renderTickTime, rangeOvr, modeOvr, true)
                                          : RadarDisplayState.STILL;
                                       var $this$any$ivxxx = specs;
                                       int $i$f$anyxxx = 0;
                                       boolean var81;
                                       if ($this$any$ivxxx instanceof Collection && ((Collection)$this$any$ivxxx).isEmpty()) {
                                          var81 = false;
                                       } else {
                                          Iterator $i$f$anyxxxx = $this$any$ivxxx.iterator();

                                          while (true) {
                                             if (!$i$f$anyxxxx.hasNext()) {
                                                var81 = false;
                                                break;
                                             }

                                             Object element$ivxxx = $i$f$anyxxxx.next();
                                             FlightDisplays.RenderSpec it = (FlightDisplays.RenderSpec)element$ivxxx;
                                             int $i$a$-any-FlightDisplays$onRenderTick$stores$1 = 0;
                                             if (it.getKind().getUsesStores()) {
                                                var81 = true;
                                                break;
                                             }
                                          }
                                       }

                                       StoresDisplayState stores = var81
                                          ? StoresDisplayState.Companion.sample(vehicle, this.planform(resource))
                                          : StoresDisplayState.STILL;
                                       var $this$any$ivxxxx = specs;
                                       int $i$f$anyxxxx = 0;
                                       boolean var82;
                                       if ($this$any$ivxxxx instanceof Collection && ((Collection)$this$any$ivxxxx).isEmpty()) {
                                          var82 = false;
                                       } else {
                                          Iterator var68 = $this$any$ivxxxx.iterator();

                                          while (true) {
                                             if (!var68.hasNext()) {
                                                var82 = false;
                                                break;
                                             }

                                             Object element$ivxxx = var68.next();
                                             FlightDisplays.RenderSpec it = (FlightDisplays.RenderSpec)element$ivxxx;
                                             int $i$a$-any-FlightDisplays$onRenderTick$rwr$1 = 0;
                                             if (it.getKind().getUsesRwr()) {
                                                var82 = true;
                                                break;
                                             }
                                          }
                                       }

                                       RwrDisplayState rwr = var82 ? RwrDisplayState.Companion.sample(vehicle, event.renderTickTime) : RwrDisplayState.STILL;

                                       try {
                                          liveSpecToSlot.clear();
                                          $i$f$anyxxx = 0;
                                          Iterator var83 = specs.iterator();
                                          Intrinsics.checkNotNullExpressionValue(var83, "iterator(...)");
                                          Iterator var67 = var83;

                                          while (var67.hasNext()) {
                                             var10000 = (VehicleEntity)var67.next();
                                             Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                                             FlightDisplays.RenderSpec specx = (FlightDisplays.RenderSpec)var10000;
                                             FlightDisplays.LiveSlot slot = this.acquireLiveSlot($i$f$anyxxx++);
                                             RadarDisplayState radar = specx.getKind().getFull360Radar() ? radarPpi : radarBScope;
                                             this.paint(slot.getTarget(), specx, state, radar, stores, rwr);
                                             liveSpecToSlot.put(specx, slot);
                                          }

                                          liveVehicleId = vehicle.getId();
                                          liveSeat = seat;
                                          if (!loggedFirstLive) {
                                             loggedFirstLive = true;
                                             LOGGER.info("Live flight displays active for {}: {} slots", vid, liveSpecToSlot.size());
                                          }
                                       } catch (Throwable var32) {
                                          failed = true;
                                          LOGGER.error("Flight display rendering failed; displays disabled for this session", var32);
                                       }
                                    }
                                 }
                              }
                           } else {
                              liveVehicleId = -1;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      if (!vehicle.isWreck()) {
         Minecraft mc = Minecraft.getInstance();
         Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
         double distanceSq = vehicle.position().distanceToSqr(camera);
         if (!(distanceSq > 9216.0)) {
            CanopyGlass.INSTANCE.render(vehicle, poseStack, buffers, packedLight);
            boolean riding = (mc.player != null ? mc.player.getVehicle() : null) == vehicle;
            boolean lean = BvpSettingsConfig.instrumentsStatic();
            if (!(distanceSq > (riding ? 1024.0 : (lean ? 100.0 : 256.0)))) {
               CockpitGauges.INSTANCE.render(vehicle, poseStack, buffers, packedLight);
               Annunciator.INSTANCE.render(vehicle, poseStack, buffers, packedLight);
               HeadUpDisplay.INSTANCE.render(vehicle, poseStack, buffers);
               if (!failed) {
                  boolean crtDetail = riding && !lean && distanceSq <= 100.0;
                  DefaultVehicleResource.FlightDisplaysResource var10000 = INSTANCE.displays(vehicle);
                  if (var10000 != null) {
                     DefaultVehicleResource.FlightDisplaysResource resource = var10000;
                     if (resource.displays != null) {
                        DefaultVehicleResource.FlightDisplaysResource.Display[] list = resource.displays;
                        if (list.length != 0) {
                           String vid = VehicleResource.getDefault(vehicle).getId().toString();
                           boolean isAirliner = INSTANCE.isAirlinerId$superbwarfare(vid);
                           boolean isHeli = vehicle.getVehicleType() == VehicleType.HELICOPTER;
                           boolean isLive = liveVehicleId == vehicle.getId() && riding;
                           Pose pose = poseStack.last();
                           Matrix4f matrix = pose.pose();
                           Matrix3f normalMatrix = pose.normal();
                           int drawCount = 0;
                           boolean anyHousing = false;
                           boolean anyCrt = false;
                           int i = 0;

                           for (int k = list.length; i < k; i++) {
                              DefaultVehicleResource.FlightDisplaysResource.Display display = list[i];
                              IdentityFitCache var81 = geometryCache;
                              Intrinsics.checkNotNull(display);
                              FlightDisplays.CachedDisplayGeometry var82 = (FlightDisplays.CachedDisplayGeometry)var81.get(display);
                              if (var82 != null) {
                                 FlightDisplays.CachedDisplayGeometry geom = var82;
                                 boolean isSensor = StringsKt.equals(display.kind, "SENSOR", true);
                                 ResourceLocation texture = null;
                                 boolean useCrt = false;
                                 boolean drawHousing = false;
                                 if (isSensor) {
                                    texture = AircraftSensorDisplay.INSTANCE.texture(vehicle, display.seat);
                                    useCrt = false;
                                    drawHousing = false;
                                 } else {
                                    FlightDisplays.RenderSpec spec;
                                    spec = INSTANCE.specFor(i, display, geom, vid, isHeli, isAirliner, isLive && display.seat == liveSeat);
                                    label270:
                                    if (isLive && display.seat == liveSeat) {
                                       FlightDisplays.LiveSlot var85 = liveSpecToSlot.get(spec);
                                       if (var85 != null) {
                                          var84 = var85.getTexture();
                                          if (var84 != null) {
                                             break label270;
                                          }
                                       }

                                       FlightDisplays.StillSlot var86 = stillSpecToSlot.get(spec);
                                       if (var86 != null) {
                                          FlightDisplays.StillSlot var80 = var86;
                                          int $i$a$-also-FlightDisplays$render$1 = 0;
                                          stillClock++;
                                          var80.setLastUsed(stillClock);
                                          var84 = var80.getTexture();
                                       } else {
                                          var84 = null;
                                       }
                                    } else {
                                       label351: {
                                          FlightDisplays.StillSlot var83 = stillSpecToSlot.get(spec);
                                          if (var83 != null) {
                                             FlightDisplays.StillSlot var33 = var83;
                                             int $i$a$-also-FlightDisplays$render$2 = 0;
                                             stillClock++;
                                             var33.setLastUsed(stillClock);
                                             var84 = var33.getTexture();
                                             if (var84 != null) {
                                                break label351;
                                             }
                                          }

                                          FlightDisplays $this$render_u24lambda_u2424 = INSTANCE;
                                          int $i$a$-run-FlightDisplays$render$3 = 0;
                                          stillRequested.add(spec);
                                          var84 = null;
                                       }
                                    }

                                    texture = var84;
                                    useCrt = spec.getPalette().getCrt() && crtDetail && texture != null;
                                    drawHousing = !Intrinsics.areEqual(display.housing, false);
                                 }

                                 if (drawHousing || texture != null) {
                                    if (drawCount >= drawPool.size()) {
                                       drawPool.add(new FlightDisplays.DrawItem(null, null, false, false, 15, null));
                                    }

                                    var10000 = drawPool.get(drawCount++);
                                    Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                    FlightDisplays.DrawItem item = (FlightDisplays.DrawItem)var10000;
                                    item.setGeom(geom);
                                    item.setTexture(texture);
                                    item.setDrawHousing(drawHousing);
                                    item.setCrt(useCrt);
                                    if (drawHousing) {
                                       anyHousing = true;
                                    }

                                    if (useCrt) {
                                       anyCrt = true;
                                    }
                                 }
                              }
                           }

                           if (drawCount != 0) {
                              if (anyHousing) {
                                 VertexConsumer housingConsumer = buffers.getBuffer(RenderType.entityCutoutNoCull(HOUSING_TEXTURE));
                                 int kx = 0;

                                 for (int var51 = drawCount; kx < var51; kx++) {
                                    var10000 = drawPool.get(kx);
                                    Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                    FlightDisplays.DrawItem itemx = (FlightDisplays.DrawItem)var10000;
                                    if (itemx.getDrawHousing()) {
                                       FlightDisplays.CachedDisplayGeometry var89 = itemx.getGeom();
                                       Intrinsics.checkNotNull(var89);
                                       FlightDisplays.HousingMesh mesh = var89.housing(!lean);
                                       FlightDisplays var90 = INSTANCE;
                                       Intrinsics.checkNotNull(housingConsumer);
                                       Intrinsics.checkNotNull(matrix);
                                       Intrinsics.checkNotNull(normalMatrix);
                                       var90.emitHousingMesh(housingConsumer, matrix, normalMatrix, mesh, packedLight);
                                    }
                                 }
                              }

                              texGroupOrder.clear();
                              i = 0;

                              for (int var46 = drawCount; i < var46; i++) {
                                 var10000 = drawPool.get(i);
                                 Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                 FlightDisplays.DrawItem itemx = (FlightDisplays.DrawItem)var10000;
                                 ResourceLocation var92 = itemx.getTexture();
                                 if (var92 != null) {
                                    ResourceLocation tex = var92;
                                    ArrayList group = texGroupItems.get(tex);
                                    if (group == null) {
                                       group = new ArrayList(4);
                                       texGroupItems.put(tex, group);
                                    }

                                    if (group.isEmpty()) {
                                       texGroupOrder.add(tex);
                                    }

                                    group.add(itemx);
                                 }
                              }

                              i = 0;

                              for (int var47 = texGroupOrder.size(); i < var47; i++) {
                                 var10000 = texGroupOrder.get(i);
                                 Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                 ResourceLocation texx = (ResourceLocation)var10000;
                                 var10000 = texGroupItems.get(texx);
                                 Intrinsics.checkNotNull(var10000);
                                 ArrayList groupx = (ArrayList)var10000;
                                 VertexConsumer consumer = buffers.getBuffer(RenderType.text(texx));
                                 int m = 0;

                                 for (int var70 = groupx.size(); m < var70; m++) {
                                    var10000 = (DefaultVehicleResource.FlightDisplaysResource)groupx.get(m);
                                    Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                    FlightDisplays.DrawItem itemx = (FlightDisplays.DrawItem)var10000;
                                    FlightDisplays.CachedDisplayGeometry var96 = itemx.getGeom();
                                    Intrinsics.checkNotNull(var96);
                                    FlightDisplays.CachedDisplayGeometry geomx = var96;
                                    if (itemx.getCrt()) {
                                       FlightDisplays.CrtMesh crt = geomx.crtMesh();
                                       FlightDisplays var97 = INSTANCE;
                                       Intrinsics.checkNotNull(consumer);
                                       Intrinsics.checkNotNull(matrix);
                                       var97.emitCrtGlassAndRaster(consumer, matrix, crt);
                                    } else {
                                       FlightDisplays var98 = INSTANCE;
                                       Intrinsics.checkNotNull(consumer);
                                       Intrinsics.checkNotNull(matrix);
                                       var98.emitFlatScreen(consumer, matrix, geomx.getFlatScreenVerts());
                                    }
                                 }
                              }

                              if (anyCrt) {
                                 i = 0;

                                 for (int var48 = texGroupOrder.size(); i < var48; i++) {
                                    var10000 = texGroupOrder.get(i);
                                    Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                    ResourceLocation texx = (ResourceLocation)var10000;
                                    var10000 = texGroupItems.get(texx);
                                    Intrinsics.checkNotNull(var10000);
                                    ArrayList groupx = (ArrayList)var10000;
                                    boolean hasCrtInGroup = false;
                                    int m = 0;

                                    for (int var71 = groupx.size(); m < var71; m++) {
                                       if (((FlightDisplays.DrawItem)groupx.get(m)).getCrt()) {
                                          hasCrtInGroup = true;
                                          break;
                                       }
                                    }

                                    if (hasCrtInGroup) {
                                       VertexConsumer glow = buffers.getBuffer(RenderType.eyes(texx));
                                       int mx = 0;

                                       for (int var75 = groupx.size(); mx < var75; mx++) {
                                          var10000 = (DefaultVehicleResource.FlightDisplaysResource)groupx.get(mx);
                                          Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                          FlightDisplays.DrawItem itemx = (FlightDisplays.DrawItem)var10000;
                                          if (itemx.getCrt()) {
                                             FlightDisplays var102 = INSTANCE;
                                             Intrinsics.checkNotNull(glow);
                                             Intrinsics.checkNotNull(matrix);
                                             FlightDisplays.CachedDisplayGeometry var10003 = itemx.getGeom();
                                             Intrinsics.checkNotNull(var10003);
                                             var102.emitCrtBloom(glow, matrix, var10003.crtMesh());
                                          }
                                       }
                                    }
                                 }

                                 VertexConsumer sheen = buffers.getBuffer(RenderType.lightning());
                                 int kx = 0;

                                 for (int var55 = drawCount; kx < var55; kx++) {
                                    var10000 = drawPool.get(kx);
                                    Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                                    FlightDisplays.DrawItem itemx = (FlightDisplays.DrawItem)var10000;
                                    if (itemx.getCrt()) {
                                       FlightDisplays var104 = INSTANCE;
                                       Intrinsics.checkNotNull(sheen);
                                       Intrinsics.checkNotNull(matrix);
                                       FlightDisplays.CachedDisplayGeometry var106 = itemx.getGeom();
                                       Intrinsics.checkNotNull(var106);
                                       var104.emitCrtSheen(sheen, matrix, var106.crtMesh());
                                    }
                                 }
                              }

                              i = 0;

                              for (int var50 = texGroupOrder.size(); i < var50; i++) {
                                 ArrayList var105 = texGroupItems.get(texGroupOrder.get(i));
                                 if (var105 != null) {
                                    var105.clear();
                                 }
                              }

                              texGroupOrder.clear();
                              if (loggedRender < 4 && (loggedRender == 0 || isLive)) {
                                 i = loggedRender++;
                                 LOGGER.info("Flight display drawn: vehicle {} live {} displays {} poseDet {}", vid, isLive, list.length, matrix.determinant());
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final DefaultVehicleResource.FlightDisplaysResource displays(VehicleEntity vehicle) {
      DefaultVehicleResource.FlightDisplaysResource var10000 = VehicleResource.getDefault(vehicle).getFlightDisplays();
      if (var10000 == null) {
         return null;
      } else {
         DefaultVehicleResource.FlightDisplaysResource resource = var10000;
         int $i$a$-takeIf-FlightDisplays$displays$1 = 0;
         return Intrinsics.areEqual(resource.frame, "VEHICLE_LOCAL_BLOCKS") ? resource : null;
      }
   }

   private final float[] buildFlatScreen(FlightDisplays.Quad q) {
      float lift = 0.0015F;
      float h = q.getHalf();
      float v = q.getHalfHeight();
      float[][] out = new float[4][];
      float[] off = new float[]{-h, v, 0.0F, 1.0F};
      out[0] = off;
      off = new float[]{-h, -v, 0.0F, 0.0F};
      out[1] = off;
      off = new float[]{h, -v, 1.0F, 0.0F};
      out[2] = off;
      off = new float[]{h, v, 1.0F, 1.0F};
      out[3] = off;
      float[][] corners = out;
      float[] outx = new float[40];
      int offx = 0;

      for (int i = 0; i < 4; i++) {
         float[] c = corners[i];
         Vector3f p = q.point(c[0], c[1], -lift);
         outx[offx++] = p.x;
         outx[offx++] = p.y;
         outx[offx++] = p.z;
         outx[offx++] = c[2];
         outx[offx++] = c[3];
      }

      for (int i = 3; -1 < i; i--) {
         float[] c = corners[i];
         Vector3f p = q.point(c[0], c[1], -lift);
         outx[offx++] = p.x;
         outx[offx++] = p.y;
         outx[offx++] = p.z;
         outx[offx++] = c[2];
         outx[offx++] = c[3];
      }

      return outx;
   }

   private final void emitFlatScreen(VertexConsumer consumer, Matrix4f matrix, float[] verts) {
      for (int i = 0; i < verts.length; i += 5) {
         consumer.vertex(matrix, verts[i], verts[i + 1], verts[i + 2]).color(255, 255, 255, 255).uv(verts[i + 3], verts[i + 4]).uv2(15728880).endVertex();
      }
   }

   private final float dome(FlightDisplays.Quad q, float sx, float sy) {
      return Math.min(q.getHalf(), q.getHalfHeight()) * 0.05F * (1.0F - RangesKt.coerceAtMost((sx * sx + sy * sy) / 2.0F, 1.0F));
   }

   private final Vector3f crtPoint(FlightDisplays.Quad q, float tx, float ty, float lift) {
      float f = (1.0F - 0.075F * (tx * tx + ty * ty)) / 0.925F * 0.965F;
      float sx = tx * f;
      float sy = ty * f;
      return q.point(sx * q.getHalf(), sy * q.getHalfHeight(), -(lift + this.dome(q, sx, sy)));
   }

   private final FlightDisplays.CrtMesh buildCrtMesh(FlightDisplays.Quad q) {
      int n = 6;
      int cells = n * n;
      int verts = cells * 8;
      float[] glassPos = new float[verts * 3];
      float[] rasterPos = new float[verts * 3];
      float[] rasterUv = new float[verts * 2];
      float[] bloomPos = new float[verts * 3];
      float[] sheenPos = new float[verts * 3];
      float[] sheenAlpha = new float[verts];
      int rasterGrid = 0;
      int bloomGrid = n + 1;

      Vector3f[][] sheenGrid;
      for (sheenGrid = new Vector3f[bloomGrid][]; rasterGrid < bloomGrid; rasterGrid++) {
         int sheenA = rasterGrid;
         int vIdx = 0;
         int cornerDi = n + 1;

         Vector3f[] cornerDj;
         for (cornerDj = new Vector3f[cornerDi]; vIdx < cornerDi; vIdx++) {
            float tx = -1.0F + 2.0F * sheenA / n;
            float ty = -1.0F + 2.0F * vIdx / n;
            cornerDj[vIdx] = q.point(tx * q.getHalf(), ty * q.getHalfHeight(), -(0.001F + INSTANCE.dome(q, tx, ty)));
         }

         sheenGrid[rasterGrid] = cornerDj;
      }

      Vector3f[][] glassGrid = sheenGrid;
      bloomGrid = 0;
      int var38 = n + 1;

      Vector3f[][] var41;
      for (var41 = new Vector3f[var38][]; bloomGrid < var38; bloomGrid++) {
         int var45 = bloomGrid;
         int var50 = 0;
         int var55 = n + 1;

         Vector3f[] order;
         for (order = new Vector3f[var55]; var50 < var55; var50++) {
            order[var50] = INSTANCE.crtPoint(q, -1.0F + 2.0F * var45 / n, -1.0F + 2.0F * var50 / n, 0.0016F);
         }

         var41[bloomGrid] = order;
      }

      Vector3f[][] rasterGridx = var41;
      int var39 = 0;
      int var42 = n + 1;

      Vector3f[][] var46;
      for (var46 = new Vector3f[var42][]; var39 < var42; var39++) {
         int var51 = var39;
         int var56 = 0;
         int var61 = n + 1;

         Vector3f[] var66;
         for (var66 = new Vector3f[var61]; var56 < var61; var56++) {
            var66[var56] = INSTANCE.crtPoint(q, -1.0F + 2.0F * var51 / n, -1.0F + 2.0F * var56 / n, 0.0018F);
         }

         var46[var39] = var66;
      }

      Vector3f[][] bloomGridx = var46;
      int var43 = 0;
      int var47 = n + 1;

      Vector3f[][] var52;
      for (var52 = new Vector3f[var47][]; var43 < var47; var43++) {
         int var57 = var43;
         int var62 = 0;
         int var67 = n + 1;

         Vector3f[] var71;
         for (var71 = new Vector3f[var67]; var62 < var67; var62++) {
            float tx = -1.0F + 2.0F * var57 / n;
            float ty = -1.0F + 2.0F * var62 / n;
            var71[var62] = q.point(tx * q.getHalf(), ty * q.getHalfHeight(), -(0.0028F + INSTANCE.dome(q, tx, ty)));
         }

         var52[var43] = var71;
      }

      sheenGrid = var52;
      int var48 = 0;
      int var53 = n + 1;

      float[][] var58;
      for (var58 = new float[var53][]; var48 < var53; var48++) {
         int var63 = var48;
         int var68 = 0;
         int var72 = n + 1;

         float[] var22;
         for (var22 = new float[var72]; var68 < var72; var68++) {
            float tx = -1.0F + 2.0F * var63 / n;
            float ty = -1.0F + 2.0F * var68 / n;
            float spot = (float)Math.exp(-((tx + 0.35F) * (tx + 0.35F) + (ty - 0.5F) * (ty - 0.5F)) / 0.12F);
            float rim = RangesKt.coerceIn((tx * tx + ty * ty) / 2.0F, 0.0F, 1.0F);
            var22[var68] = RangesKt.coerceIn(0.1F * spot + 0.035F * rim * rim, 0.0F, 1.0F);
         }

         var58[var48] = var22;
      }

      float[][] sheenA = var58;
      int vIdx = 0;
      int[] var59 = new int[]{0, 0, 1, 1};
      int[] cornerDi = var59;
      int[] order = new int[]{0, 1, 1, 0};
      int[] cornerDj = order;
      int[] var69 = new int[]{0, 1, 2, 3, 3, 2, 1, 0};
      order = var69;

      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            int var74 = 0;

            for (int var75 = order.length; var74 < var75; var74++) {
               int k = order[var74];
               int gi = i + cornerDi[k];
               int gj = j + cornerDj[k];
               int p3 = vIdx * 3;
               int p2 = vIdx * 2;
               Vector3f gp = glassGrid[gi][gj];
               glassPos[p3] = gp.x;
               glassPos[p3 + 1] = gp.y;
               glassPos[p3 + 2] = gp.z;
               Vector3f rp = rasterGridx[gi][gj];
               rasterPos[p3] = rp.x;
               rasterPos[p3 + 1] = rp.y;
               rasterPos[p3 + 2] = rp.z;
               rasterUv[p2] = (float)gi / n;
               rasterUv[p2 + 1] = (float)gj / n;
               Vector3f bp = bloomGridx[gi][gj];
               bloomPos[p3] = bp.x;
               bloomPos[p3 + 1] = bp.y;
               bloomPos[p3 + 2] = bp.z;
               Vector3f sp = sheenGrid[gi][gj];
               sheenPos[p3] = sp.x;
               sheenPos[p3 + 1] = sp.y;
               sheenPos[p3 + 2] = sp.z;
               sheenAlpha[vIdx] = sheenA[gi][gj];
               vIdx++;
            }
         }
      }

      return new FlightDisplays.CrtMesh(verts, glassPos, rasterPos, rasterUv, bloomPos, sheenPos, sheenAlpha);
   }

   private final void emitCrtGlassAndRaster(VertexConsumer consumer, Matrix4f matrix, FlightDisplays.CrtMesh m) {
      for (int i = 0; i < m.getVertexCount(); i++) {
         int p3 = i * 3;
         consumer.vertex(matrix, m.getGlassPos()[p3], m.getGlassPos()[p3 + 1], m.getGlassPos()[p3 + 2])
            .color(6, 8, 7, 255)
            .uv(0.5F, 0.5F)
            .uv2(15728880)
            .endVertex();
      }

      for (int var7 = 0; var7 < m.getVertexCount(); var7++) {
         int p3 = var7 * 3;
         int p2 = var7 * 2;
         consumer.vertex(matrix, m.getRasterPos()[p3], m.getRasterPos()[p3 + 1], m.getRasterPos()[p3 + 2])
            .color(255, 255, 255, 255)
            .uv(m.getRasterUv()[p2], m.getRasterUv()[p2 + 1])
            .uv2(15728880)
            .endVertex();
      }
   }

   private final void emitCrtBloom(VertexConsumer glow, Matrix4f matrix, FlightDisplays.CrtMesh m) {
      float[][] var4 = BLOOM_OFFSETS;
      int var5 = 0;

      for (int var6 = ((Object[])var4).length; var5 < var6; var5++) {
         float[] ring = var4[var5];
         float dx = ring[0];
         float dy = ring[1];
         int level = (int)ring[2];

         for (int i = 0; i < m.getVertexCount(); i++) {
            int p3 = i * 3;
            int p2 = i * 2;
            glow.vertex(matrix, m.getBloomPos()[p3], m.getBloomPos()[p3 + 1], m.getBloomPos()[p3 + 2])
               .color(level, level, level, 255)
               .uv(m.getRasterUv()[p2] + dx, m.getRasterUv()[p2 + 1] + dy)
               .overlayCoords(OverlayTexture.NO_OVERLAY)
               .uv2(15728880)
               .normal(0.0F, 1.0F, 0.0F)
               .endVertex();
         }
      }
   }

   private final void emitCrtSheen(VertexConsumer sheen, Matrix4f matrix, FlightDisplays.CrtMesh m) {
      for (int i = 0; i < m.getVertexCount(); i++) {
         int p3 = i * 3;
         sheen.vertex(matrix, m.getSheenPos()[p3], m.getSheenPos()[p3 + 1], m.getSheenPos()[p3 + 2])
            .color(0.85F, 0.92F, 1.0F, m.getSheenAlpha()[i])
            .endVertex();
      }
   }

   private final FlightDisplays.HousingMesh buildHousingMesh(FlightDisplays.Quad q, boolean buttons) {
      FlightDisplays.HousingBuilder b = new FlightDisplays.HousingBuilder();
      float hx = q.getHalf();
      float hy = q.getHalfHeight();
      float ref = Math.min(hx, hy);
      float bezel = ref * 2.0F * 0.12F;
      float ox = hx + bezel;
      float oy = hy + bezel;
      float d = q.getDepth();
      float f = -0.006F;
      Vector3f n = new Vector3f((Vector3fc)q.getNormal());
      FlightDisplays.HousingBuilder.box$default(b, q, -ox, -oy, ox, oy, 0.0F, d, 0.12F, false, 256, null);
      b.rect(q, -ox, hy, ox, oy, f, n, 0.13F);
      b.rect(q, -ox, -oy, ox, -hy, f, n, 0.13F);
      b.rect(q, -ox, -hy, -hx, hy, f, n, 0.13F);
      b.rect(q, hx, -hy, ox, hy, f, n, 0.13F);
      b.box(q, -ox, -oy, ox, oy, f, 0.0F, 0.12F, false);
      Vector3f var10001 = q.point(-hx, hy, f);
      Vector3f var10002 = q.point(hx, hy, f);
      Vector3f var10003 = q.point(hx, hy, 0.0F);
      Vector3f var10004 = q.point(-hx, hy, 0.0F);
      Vector3f var10005 = new Vector3f((Vector3fc)q.getUp()).negate();
      Intrinsics.checkNotNullExpressionValue(var10005, "negate(...)");
      b.quad(var10001, var10002, var10003, var10004, var10005, 0.08F);
      b.quad(q.point(-hx, -hy, 0.0F), q.point(hx, -hy, 0.0F), q.point(hx, -hy, f), q.point(-hx, -hy, f), new Vector3f((Vector3fc)q.getUp()), 0.08F);
      b.quad(q.point(-hx, -hy, f), q.point(-hx, hy, f), q.point(-hx, hy, 0.0F), q.point(-hx, -hy, 0.0F), new Vector3f((Vector3fc)q.getRight()), 0.08F);
      var10001 = q.point(hx, -hy, 0.0F);
      var10002 = q.point(hx, hy, 0.0F);
      var10003 = q.point(hx, hy, f);
      var10004 = q.point(hx, -hy, f);
      var10005 = new Vector3f((Vector3fc)q.getRight()).negate();
      Intrinsics.checkNotNullExpressionValue(var10005, "negate(...)");
      b.quad(var10001, var10002, var10003, var10004, var10005, 0.08F);
      if (buttons) {
         float stripX = (ox + hx) / 2.0F;
         float stripY = (oy + hy) / 2.0F;
         float bw = ref * 0.16F;
         float bh = ref * 0.1F;
         float proud = 0.01F;

         for (int k = 0; k < 5; k++) {
            float x = -hx + 2.0F * hx * (k + 1) / 6.0F;
            FlightDisplays.HousingBuilder.box$default(b, q, x - bw / 2, stripY - bh / 2, x + bw / 2, stripY + bh / 2, -proud, -0.006F, 0.2F, false, 256, null);
            FlightDisplays.HousingBuilder.box$default(b, q, x - bw / 2, -stripY - bh / 2, x + bw / 2, -stripY + bh / 2, -proud, -0.006F, 0.2F, false, 256, null);
         }

         for (int k = 0; k < 6; k++) {
            float y = hy - 2.0F * hy * (k + 1) / 7.0F;
            FlightDisplays.HousingBuilder.box$default(b, q, stripX - bh / 2, y - bw / 2, stripX + bh / 2, y + bw / 2, -proud, -0.006F, 0.2F, false, 256, null);
            FlightDisplays.HousingBuilder.box$default(b, q, -stripX - bh / 2, y - bw / 2, -stripX + bh / 2, y + bw / 2, -proud, -0.006F, 0.2F, false, 256, null);
         }

         float rk = ref * 0.09F;
         float[] var20 = new float[]{-1.0F, 1.0F};
         float[] var32 = var20;
         int var33 = 0;

         for (int var21 = var20.length; var33 < var21; var33++) {
            float sx = var32[var33];
            float[] var24 = new float[]{-1.0F, 1.0F};
            float[] var23 = var24;
            int var34 = 0;

            for (int var25 = var24.length; var34 < var25; var34++) {
               float sy = var23[var34];
               float cx = sx * stripX;
               float cy = sy * stripY;
               FlightDisplays.HousingBuilder.box$default(
                  b, q, cx - rk, cy - rk * 1.6F, cx + rk, cy + rk * 1.6F, -proud - 0.002F, -0.006F, 0.17F, false, 256, null
               );
            }
         }
      }

      return b.build();
   }

   private final void emitHousingMesh(VertexConsumer consumer, Matrix4f matrix, Matrix3f normalMatrix, FlightDisplays.HousingMesh mesh, int light) {
      Vector3f n = scratchNormal;

      for (int i = 0; i < mesh.getVertexCount(); i++) {
         int p3 = i * 3;
         int p2 = i * 2;
         n.set(mesh.getNorm()[p3], mesh.getNorm()[p3 + 1], mesh.getNorm()[p3 + 2]);
         normalMatrix.transform(n);
         int g = mesh.getShade()[i];
         consumer.vertex(matrix, mesh.getPos()[p3], mesh.getPos()[p3 + 1], mesh.getPos()[p3 + 2])
            .color(g, g, g, 255)
            .uv(mesh.getUv()[p2], mesh.getUv()[p2 + 1])
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(n.x, n.y, n.z)
            .endVertex();
      }
   }

   private final RenderTarget create(ResourceLocation location) {
      int size = 512;
      TextureTarget target = new TextureTarget(size, size, false, Minecraft.ON_OSX);
      target.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      target.setFilterMode(9729);
      Minecraft.getInstance().textureManager.register(location, new FlightDisplays.TargetTexture((RenderTarget)target));
      return (RenderTarget)target;
   }

   private final double[][] planform(DefaultVehicleResource.FlightDisplaysResource resource) {
      if (planformSource != resource) {
         planformSource = resource;
         double[][] var26;
         if (resource.planform == null) {
            var26 = null;
         } else {
            Object[] $this$filter$iv = (Object[])resource.planform;
            int $i$f$filter = 0;
            Object[] thisCollection$iv = $this$filter$iv;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;
            int var7 = 0;

            for (int var8 = $this$filter$iv.length; var7 < var8; var7++) {
               Object element$iv$iv;
               label52: {
                  element$iv$iv = thisCollection$iv[var7];
                  double[] it = (double[])element$iv$iv;
                  int $i$a$-filter-FlightDisplays$planform$1 = 0;
                  if (it.length >= 4) {
                     Intrinsics.checkNotNull(it);
                     double[] $this$all$iv = it;
                     int $i$f$all = 0;
                     int var14 = 0;
                     int var15 = it.length;

                     while (true) {
                        if (var14 >= var15) {
                           var10000 = true;
                           break;
                        }

                        double element$iv = $this$all$iv[var14];
                        int $i$a$-all-FlightDisplays$planform$1$1 = 0;
                        if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                           var10000 = false;
                           break;
                        }

                        var14++;
                     }

                     if (var10000) {
                        var25 = true;
                        break label52;
                     }
                  }

                  var25 = false;
               }

               if (var25) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            var $this$toTypedArray$iv = (Collection & List)destination$iv$iv;
            $i$f$filter = 0;
            var26 = $this$toTypedArray$iv.toArray(new double[0][]);
         }

         planformCache = var26;
      }

      return planformCache;
   }

   private final void paint(
      RenderTarget target, FlightDisplays.RenderSpec spec, FlightDisplayState state, RadarDisplayState radar, StoresDisplayState stores, RwrDisplayState rwr
   ) {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.assertOnRenderThread();
      float size = 512.0F;
      RenderSystem.backupProjectionMatrix();
      PoseStack modelView = RenderSystem.getModelViewStack();
      modelView.pushPose();
      boolean previousScissor = GL11.glIsEnabled(3089);

      try {
         target.clear(Minecraft.ON_OSX);
         target.bindWrite(true);
         RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, size, size, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
         modelView.setIdentity();
         modelView.translate(0.0F, 0.0F, -2000.0F);
         RenderSystem.applyModelViewMatrix();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
         GuiGraphics graphics = new GuiGraphics(mc, buffers);
         graphics.fill(0, 0, 512, 512, spec.getPalette().getBackground());
         FlightDisplays.AspectTransform tf = this.aspectTransform$superbwarfare(spec.getAspectBucket());
         boolean aspectScaled = tf.getScaleX() != 1.0F || tf.getScaleY() != 1.0F;
         if (aspectScaled) {
            graphics.pose().pushPose();
            graphics.pose().translate(size / 2.0F, size / 2.0F, 0.0F);
            graphics.pose().scale(tf.getScaleX(), tf.getScaleY(), 1.0F);
            graphics.pose().translate(-size / 2.0F, -size / 2.0F, 0.0F);
            DisplayDraw.INSTANCE.setScissorTransform(tf.getScaleX(), tf.getScaleY(), tf.getOffsetX(), tf.getOffsetY());
         }

         try {
            switch (spec.getKind()) {
               case EADI:
               case EHSI:
               case EICAS_UPPER:
               case EICAS_LOWER:
                  AirlinerDisplayPainter var10000 = AirlinerDisplayPainter.INSTANCE;
                  AirlinerDisplayPainter.Page var10002 = spec.getKind().getAirliner();
                  Intrinsics.checkNotNull(var10002);
                  var10000.paint(graphics, var10002, state, 1, spec.getPalette(), spec.getAirlinerFailures(), spec.getTheme().getEngineCount());
                  break;
               case RADAR:
                  RadarDisplayPainter.INSTANCE.paint(graphics, radar, 1, spec.getPalette(), spec.getTheme());
                  break;
               case RADAR_PPI:
                  RadarDisplayPainter.INSTANCE.paintPpi(graphics, radar, 1, spec.getPalette(), spec.getTheme());
                  break;
               case STORES:
                  StoresDisplayPainter.INSTANCE.paint(graphics, stores, 1, spec.getPalette(), spec.getTheme());
                  break;
               case RWR:
                  AvionicsPagesPainter.INSTANCE.paintRwr(graphics, rwr, spec.getPalette(), spec.getTheme(), false);
                  break;
               case EW:
                  AvionicsPagesPainter.INSTANCE.paintRwr(graphics, rwr, spec.getPalette(), spec.getTheme(), true);
                  break;
               case HELI_PFD:
                  AvionicsPagesPainter.INSTANCE.paintHeliPfd(graphics, state, 1, spec.getPalette(), spec.getTheme());
                  break;
               case ENG:
                  AvionicsPagesPainter.INSTANCE.paintEngine(graphics, state, spec.getPalette(), spec.getTheme());
                  break;
               case ROTOR:
                  AvionicsPagesPainter.INSTANCE.paintRotor(graphics, state, spec.getPalette(), spec.getTheme());
                  break;
               case HSI:
                  AvionicsPagesPainter.INSTANCE.paintHsi(graphics, state, rwr, 1, spec.getPalette(), spec.getTheme());
                  break;
               default:
                  PrimaryFlightDisplayPainter.INSTANCE.paint(graphics, state, 1, spec.getPalette(), spec.getTheme());
            }
         } finally {
            if (aspectScaled) {
               graphics.pose().popPose();
               DisplayDraw.INSTANCE.resetScissorTransform();
            }
         }

         graphics.flush();
         if (paintsLogged < 3) {
            int px = paintsLogged++;
            ByteBuffer pxx = BufferUtils.createByteBuffer(4);
            GL11.glReadPixels(256, 384, 1, 1, 6408, 5121, pxx);
            LOGGER.info(
               "Flight display painted: texture id {} centre-top pixel rgba {} {} {} {}",
               target.getColorTextureId(),
               pxx.get(0) & 255,
               pxx.get(1) & 255,
               pxx.get(2) & 255,
               pxx.get(3) & 255
            );
         }
      } finally {
         DisplayDraw.INSTANCE.resetScissorTransform();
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

   private static final FlightDisplays.CachedDisplayGeometry geometryCache$lambda$9(DefaultVehicleResource.FlightDisplaysResource.Display it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return FlightDisplays.CachedDisplayGeometry.Companion.build(it);
   }

   static {
      float[][] var0 = new float[8][];
      float[] var1 = new float[]{0.004F, 0.0F, 46.0F};
      var0[0] = var1;
      var1 = new float[]{-0.004F, 0.0F, 46.0F};
      var0[1] = var1;
      var1 = new float[]{0.0F, 0.004F, 46.0F};
      var0[2] = var1;
      var1 = new float[]{0.0F, -0.004F, 46.0F};
      var0[3] = var1;
      var1 = new float[]{0.01F, 0.0F, 22.0F};
      var0[4] = var1;
      var1 = new float[]{-0.01F, 0.0F, 22.0F};
      var0[5] = var1;
      var1 = new float[]{0.0F, 0.01F, 22.0F};
      var0[6] = var1;
      var1 = new float[]{0.0F, -0.01F, 22.0F};
      var0[7] = var1;
      BLOOM_OFFSETS = var0;
   }

      public static final class AspectTransform {
      private final float scaleX;
      private final float scaleY;
      private final float offsetX;
      private final float offsetY;

      public AspectTransform(float scaleX, float scaleY, float offsetX, float offsetY) {
         this.scaleX = scaleX;
         this.scaleY = scaleY;
         this.offsetX = offsetX;
         this.offsetY = offsetY;
      }

      public final float getScaleX() {
         return this.scaleX;
      }

      public final float getScaleY() {
         return this.scaleY;
      }

      public final float getOffsetX() {
         return this.offsetX;
      }

      public final float getOffsetY() {
         return this.offsetY;
      }

      public final float component1() {
         return this.scaleX;
      }

      public final float component2() {
         return this.scaleY;
      }

      public final float component3() {
         return this.offsetX;
      }

      public final float component4() {
         return this.offsetY;
      }

      @NotNull
      public final FlightDisplays.AspectTransform copy(float scaleX, float scaleY, float offsetX, float offsetY) {
         return new FlightDisplays.AspectTransform(scaleX, scaleY, offsetX, offsetY);
      }

      // $VF: synthetic method
      public static FlightDisplays.AspectTransform copy$default(
         FlightDisplays.AspectTransform var0, float var1, float var2, float var3, float var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.scaleX;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.scaleY;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.offsetX;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.offsetY;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "AspectTransform(scaleX=" + this.scaleX + ", scaleY=" + this.scaleY + ", offsetX=" + this.offsetX + ", offsetY=" + this.offsetY + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.scaleX);
         result = result * 31 + Float.hashCode(this.scaleY);
         result = result * 31 + Float.hashCode(this.offsetX);
         return result * 31 + Float.hashCode(this.offsetY);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightDisplays.AspectTransform var2)) {
            return false;
         } else if (Float.compare(this.scaleX, var2.scaleX) != 0) {
            return false;
         } else if (Float.compare(this.scaleY, var2.scaleY) != 0) {
            return false;
         } else {
            return Float.compare(this.offsetX, var2.offsetX) != 0 ? false : Float.compare(this.offsetY, var2.offsetY) == 0;
         }
      }
   }

         public static final class CachedDisplayGeometry {
      @NotNull
      public static final FlightDisplays.CachedDisplayGeometry.Companion Companion = new FlightDisplays.CachedDisplayGeometry.Companion(null);
      @NotNull
      private final FlightDisplays.Quad quad;
      private final int aspectBucket;
      @NotNull
      private final float[] flatScreenVerts;
      @NotNull
      private final FlightDisplays.HousingMesh housingFull;
      @NotNull
      private final FlightDisplays.HousingMesh housingLean;
      @Nullable
      private FlightDisplays.CrtMesh crtCached;

      public CachedDisplayGeometry(
         @NotNull FlightDisplays.Quad quad,
         int aspectBucket,
         @NotNull float[] flatScreenVerts,
         @NotNull FlightDisplays.HousingMesh housingFull,
         @NotNull FlightDisplays.HousingMesh housingLean
      ) {
         Intrinsics.checkNotNullParameter(quad, "quad");
         Intrinsics.checkNotNullParameter(flatScreenVerts, "flatScreenVerts");
         Intrinsics.checkNotNullParameter(housingFull, "housingFull");
         Intrinsics.checkNotNullParameter(housingLean, "housingLean");
         super();
         this.quad = quad;
         this.aspectBucket = aspectBucket;
         this.flatScreenVerts = flatScreenVerts;
         this.housingFull = housingFull;
         this.housingLean = housingLean;
      }

      @NotNull
      public final FlightDisplays.Quad getQuad() {
         return this.quad;
      }

      public final int getAspectBucket() {
         return this.aspectBucket;
      }

      @NotNull
      public final float[] getFlatScreenVerts() {
         return this.flatScreenVerts;
      }

      @NotNull
      public final FlightDisplays.HousingMesh housing(boolean buttons) {
         return buttons ? this.housingFull : this.housingLean;
      }

      @NotNull
      public final FlightDisplays.CrtMesh crtMesh() {
         FlightDisplays.CrtMesh var10000 = this.crtCached;
         if (this.crtCached == null) {
            FlightDisplays.CrtMesh var1 = FlightDisplays.INSTANCE.buildCrtMesh(this.quad);
            int $i$a$-also-FlightDisplays$CachedDisplayGeometry$crtMesh$1 = 0;
            this.crtCached = var1;
            var10000 = var1;
         }

         return var10000;
      }

            public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final FlightDisplays.CachedDisplayGeometry build(@NotNull DefaultVehicleResource.FlightDisplaysResource.Display d) {
            Intrinsics.checkNotNullParameter(d, "d");
            FlightDisplays.Quad var10000 = FlightDisplays.Quad.Companion.of(d);
            if (var10000 == null) {
               return null;
            } else {
               FlightDisplays.Quad q = var10000;
               int aspectBucket = FlightDisplays.INSTANCE.quantizeAspect$superbwarfare(q.getHalf() / q.getHalfHeight());
               float[] flat = FlightDisplays.INSTANCE.buildFlatScreen(q);
               FlightDisplays.HousingMesh full = FlightDisplays.INSTANCE.buildHousingMesh(q, true);
               FlightDisplays.HousingMesh lean = FlightDisplays.INSTANCE.buildHousingMesh(q, false);
               return new FlightDisplays.CachedDisplayGeometry(q, aspectBucket, flat, full, lean);
            }
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class CrtMesh {
      private final int vertexCount;
      @NotNull
      private final float[] glassPos;
      @NotNull
      private final float[] rasterPos;
      @NotNull
      private final float[] rasterUv;
      @NotNull
      private final float[] bloomPos;
      @NotNull
      private final float[] sheenPos;
      @NotNull
      private final float[] sheenAlpha;

      public CrtMesh(
         int vertexCount,
         @NotNull float[] glassPos,
         @NotNull float[] rasterPos,
         @NotNull float[] rasterUv,
         @NotNull float[] bloomPos,
         @NotNull float[] sheenPos,
         @NotNull float[] sheenAlpha
      ) {
         Intrinsics.checkNotNullParameter(glassPos, "glassPos");
         Intrinsics.checkNotNullParameter(rasterPos, "rasterPos");
         Intrinsics.checkNotNullParameter(rasterUv, "rasterUv");
         Intrinsics.checkNotNullParameter(bloomPos, "bloomPos");
         Intrinsics.checkNotNullParameter(sheenPos, "sheenPos");
         Intrinsics.checkNotNullParameter(sheenAlpha, "sheenAlpha");
         super();
         this.vertexCount = vertexCount;
         this.glassPos = glassPos;
         this.rasterPos = rasterPos;
         this.rasterUv = rasterUv;
         this.bloomPos = bloomPos;
         this.sheenPos = sheenPos;
         this.sheenAlpha = sheenAlpha;
      }

      public final int getVertexCount() {
         return this.vertexCount;
      }

      @NotNull
      public final float[] getGlassPos() {
         return this.glassPos;
      }

      @NotNull
      public final float[] getRasterPos() {
         return this.rasterPos;
      }

      @NotNull
      public final float[] getRasterUv() {
         return this.rasterUv;
      }

      @NotNull
      public final float[] getBloomPos() {
         return this.bloomPos;
      }

      @NotNull
      public final float[] getSheenPos() {
         return this.sheenPos;
      }

      @NotNull
      public final float[] getSheenAlpha() {
         return this.sheenAlpha;
      }
   }

      private static final class DrawItem {
      @Nullable
      private FlightDisplays.CachedDisplayGeometry geom;
      @Nullable
      private ResourceLocation texture;
      private boolean drawHousing;
      private boolean crt;

      public DrawItem(@Nullable FlightDisplays.CachedDisplayGeometry geom, @Nullable ResourceLocation texture, boolean drawHousing, boolean crt) {
         this.geom = geom;
         this.texture = texture;
         this.drawHousing = drawHousing;
         this.crt = crt;
      }

      // $VF: synthetic method
      public DrawItem(FlightDisplays.CachedDisplayGeometry var1, ResourceLocation var2, boolean var3, boolean var4, int var5, DefaultConstructorMarker var6) {
         if ((var5 & 1) != 0) {
            var1 = null;
         }

         if ((var5 & 2) != 0) {
            var2 = null;
         }

         if ((var5 & 4) != 0) {
            var3 = false;
         }

         if ((var5 & 8) != 0) {
            var4 = false;
         }

         this(var1, var2, var3, var4);
      }

      @Nullable
      public final FlightDisplays.CachedDisplayGeometry getGeom() {
         return this.geom;
      }

      public final void setGeom(@Nullable FlightDisplays.CachedDisplayGeometry var1) {
         this.geom = <set-?>;
      }

      @Nullable
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      public final void setTexture(@Nullable ResourceLocation var1) {
         this.texture = <set-?>;
      }

      public final boolean getDrawHousing() {
         return this.drawHousing;
      }

      public final void setDrawHousing(boolean var1) {
         this.drawHousing = <set-?>;
      }

      public final boolean getCrt() {
         return this.crt;
      }

      public final void setCrt(boolean var1) {
         this.crt = <set-?>;
      }

      public DrawItem() {
         this(null, null, false, false, 15, null);
      }
   }

      private static final class HousingBuilder {
      private int count;
      @NotNull
      private float[] pos = new float[3072];
      @NotNull
      private float[] norm = new float[3072];
      @NotNull
      private float[] uv = new float[2048];
      @NotNull
      private int[] shade = new int[1024];

      public HousingBuilder() {
      }

      private final void ensure(int extra) {
         int need = this.count + extra;
         if (need > this.shade.length) {
            int cap = this.shade.length;

            while (cap < need) {
               cap *= 2;
            }

            float[] var10001 = Arrays.copyOf(this.pos, cap * 3);
            Intrinsics.checkNotNullExpressionValue(var10001, "copyOf(...)");
            this.pos = var10001;
            var10001 = Arrays.copyOf(this.norm, cap * 3);
            Intrinsics.checkNotNullExpressionValue(var10001, "copyOf(...)");
            this.norm = var10001;
            var10001 = Arrays.copyOf(this.uv, cap * 2);
            Intrinsics.checkNotNullExpressionValue(var10001, "copyOf(...)");
            this.uv = var10001;
            int[] var6 = Arrays.copyOf(this.shade, cap);
            Intrinsics.checkNotNullExpressionValue(var6, "copyOf(...)");
            this.shade = var6;
         }
      }

      public final void quad(@NotNull Vector3f a, @NotNull Vector3f b, @NotNull Vector3f c, @NotNull Vector3f d, @NotNull Vector3f normal, float grey) {
         Intrinsics.checkNotNullParameter(a, "a");
         Intrinsics.checkNotNullParameter(b, "b");
         Intrinsics.checkNotNullParameter(c, "c");
         Intrinsics.checkNotNullParameter(d, "d");
         Intrinsics.checkNotNullParameter(normal, "normal");
         this.ensure(4);
         int g = RangesKt.coerceIn((int)(grey * 255 / 0.2F), 0, 255);
         Vector3f[] uvs = new Vector3f[]{a, b, c, d};
         Vector3f[] pts = uvs;
         float[] k = new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F};
         float[] uvsx = k;

         for (int kx = 0; kx < 4; kx++) {
            Vector3f p = pts[kx];
            int p3 = this.count * 3;
            int p2 = this.count * 2;
            this.pos[p3] = p.x;
            this.pos[p3 + 1] = p.y;
            this.pos[p3 + 2] = p.z;
            this.norm[p3] = normal.x;
            this.norm[p3 + 1] = normal.y;
            this.norm[p3 + 2] = normal.z;
            this.uv[p2] = uvsx[kx * 2];
            this.uv[p2 + 1] = uvsx[kx * 2 + 1];
            this.shade[this.count] = g;
            int var14 = this.count++;
         }
      }

      public final void rect(@NotNull FlightDisplays.Quad q, float x0, float y0, float x1, float y1, float back, @NotNull Vector3f n, float grey) {
         Intrinsics.checkNotNullParameter(q, "q");
         Intrinsics.checkNotNullParameter(n, "n");
         this.quad(q.point(x0, y1, back), q.point(x0, y0, back), q.point(x1, y0, back), q.point(x1, y1, back), n, grey);
      }

      public final void box(@NotNull FlightDisplays.Quad q, float x0, float y0, float x1, float y1, float front, float back, float grey, boolean frontFace) {
         Intrinsics.checkNotNullParameter(q, "q");
         Vector3f[] b = new Vector3f[]{q.point(x0, y1, front), q.point(x1, y1, front), q.point(x1, y0, front), q.point(x0, y0, front)};
         Vector3f[] var12 = new Vector3f[]{q.point(x0, y1, back), q.point(x1, y1, back), q.point(x1, y0, back), q.point(x0, y0, back)};
         if (frontFace) {
            this.quad(b[0], b[3], b[2], b[1], new Vector3f((Vector3fc)q.getNormal()), grey);
         }

         Vector3f var10001 = var12[0];
         Vector3f var10002 = var12[1];
         Vector3f var10003 = var12[2];
         Vector3f var10004 = var12[3];
         Vector3f var10005 = new Vector3f((Vector3fc)q.getNormal()).negate();
         Intrinsics.checkNotNullExpressionValue(var10005, "negate(...)");
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.8F);
         this.quad(b[0], b[1], var12[1], var12[0], new Vector3f((Vector3fc)q.getUp()), grey);
         var10001 = b[3];
         var10002 = var12[3];
         var10003 = var12[2];
         var10004 = b[2];
         var10005 = new Vector3f((Vector3fc)q.getUp()).negate();
         Intrinsics.checkNotNullExpressionValue(var10005, "negate(...)");
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.85F);
         this.quad(b[1], b[2], var12[2], var12[1], new Vector3f((Vector3fc)q.getRight()), grey * 0.9F);
         var10001 = b[0];
         var10002 = var12[0];
         var10003 = var12[3];
         var10004 = b[3];
         var10005 = new Vector3f((Vector3fc)q.getRight()).negate();
         Intrinsics.checkNotNullExpressionValue(var10005, "negate(...)");
         this.quad(var10001, var10002, var10003, var10004, var10005, grey * 0.9F);
      }

      // $VF: synthetic method
      public static void box$default(
         FlightDisplays.HousingBuilder var0,
         FlightDisplays.Quad var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         float var8,
         boolean var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 256) != 0) {
            var9 = true;
         }

         var0.box(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      @NotNull
      public final FlightDisplays.HousingMesh build() {
         int var10002 = this.count;
         float[] var10003 = Arrays.copyOf(this.pos, this.count * 3);
         Intrinsics.checkNotNullExpressionValue(var10003, "copyOf(...)");
         float[] var10004 = Arrays.copyOf(this.norm, this.count * 3);
         Intrinsics.checkNotNullExpressionValue(var10004, "copyOf(...)");
         float[] var10005 = Arrays.copyOf(this.uv, this.count * 2);
         Intrinsics.checkNotNullExpressionValue(var10005, "copyOf(...)");
         int[] var10006 = Arrays.copyOf(this.shade, this.count);
         Intrinsics.checkNotNullExpressionValue(var10006, "copyOf(...)");
         return new FlightDisplays.HousingMesh(var10002, var10003, var10004, var10005, var10006);
      }
   }

      public static final class HousingMesh {
      private final int vertexCount;
      @NotNull
      private final float[] pos;
      @NotNull
      private final float[] norm;
      @NotNull
      private final float[] uv;
      @NotNull
      private final int[] shade;

      public HousingMesh(int vertexCount, @NotNull float[] pos, @NotNull float[] norm, @NotNull float[] uv, @NotNull int[] shade) {
         Intrinsics.checkNotNullParameter(pos, "pos");
         Intrinsics.checkNotNullParameter(norm, "norm");
         Intrinsics.checkNotNullParameter(uv, "uv");
         Intrinsics.checkNotNullParameter(shade, "shade");
         super();
         this.vertexCount = vertexCount;
         this.pos = pos;
         this.norm = norm;
         this.uv = uv;
         this.shade = shade;
      }

      public final int getVertexCount() {
         return this.vertexCount;
      }

      @NotNull
      public final float[] getPos() {
         return this.pos;
      }

      @NotNull
      public final float[] getNorm() {
         return this.norm;
      }

      @NotNull
      public final float[] getUv() {
         return this.uv;
      }

      @NotNull
      public final int[] getShade() {
         return this.shade;
      }
   }

      private static final class LiveSlot {
      private final int index;
      @NotNull
      private final ResourceLocation texture;
      @NotNull
      private final RenderTarget target;

      public LiveSlot(int index, @NotNull ResourceLocation texture, @NotNull RenderTarget target) {
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(target, "target");
         super();
         this.index = index;
         this.texture = texture;
         this.target = target;
      }

      public final int getIndex() {
         return this.index;
      }

      @NotNull
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      @NotNull
      public final RenderTarget getTarget() {
         return this.target;
      }
   }

      public static enum Page {
      PFD_LCD(false, DisplayPalette.LCD, false, null, 12, null),
      PFD_CRT(false, DisplayPalette.CRT, false, null, 12, null),
      RADAR_LCD(true, DisplayPalette.LCD, false, null, 12, null),
      RADAR_CRT(true, DisplayPalette.CRT, false, null, 12, null),
      STORES_LCD(false, DisplayPalette.LCD, true, null, 8, null),
      STORES_CRT(false, DisplayPalette.CRT, true, null, 8, null),
      EADI_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EADI, 4, null),
      EADI_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EADI, 4, null),
      EHSI_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EHSI, 4, null),
      EHSI_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EHSI, 4, null),
      EICAS_UPPER_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EICAS_UPPER, 4, null),
      EICAS_UPPER_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EICAS_UPPER, 4, null),
      EICAS_LOWER_LCD(false, DisplayPalette.LCD, false, AirlinerDisplayPainter.Page.EICAS_LOWER, 4, null),
      EICAS_LOWER_CRT(false, DisplayPalette.CRT_COLOR, false, AirlinerDisplayPainter.Page.EICAS_LOWER, 4, null);

      @NotNull
      public static final FlightDisplays.Page.Companion Companion = new FlightDisplays.Page.Companion(null);
      private final boolean radar;
      @NotNull
      private final DisplayPalette palette;
      private final boolean stores;
      @Nullable
      private final AirlinerDisplayPainter.Page airliner;
      @NotNull
      private final ResourceLocation liveTexture;
      @NotNull
      private final ResourceLocation stillTexture;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      private Page(boolean radar, DisplayPalette palette, boolean stores, AirlinerDisplayPainter.Page airliner) {
         this.radar = radar;
         this.palette = palette;
         this.stores = stores;
         this.airliner = airliner;
         Mod.Companion var10001 = Mod.Companion;
         String var10002 = this.name().toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10002, "toLowerCase(...)");
         this.liveTexture = var10001.loc("dynamic/flight_display_live_" + var10002);
         var10001 = Mod.Companion;
         var10002 = this.name().toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10002, "toLowerCase(...)");
         this.stillTexture = var10001.loc("dynamic/flight_display_still_" + var10002);
      }

      // $VF: synthetic method
      Page(boolean var3, DisplayPalette var4, boolean var5, AirlinerDisplayPainter.Page var6, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 4) != 0) {
            var5 = false;
         }

         if ((var7 & 8) != 0) {
            var6 = null;
         }

         this(var3, var4, var5, var6);
      }

      public final boolean getRadar() {
         return this.radar;
      }

      @NotNull
      public final DisplayPalette getPalette() {
         return this.palette;
      }

      public final boolean getStores() {
         return this.stores;
      }

      @Nullable
      public final AirlinerDisplayPainter.Page getAirliner() {
         return this.airliner;
      }

      @NotNull
      public final ResourceLocation getLiveTexture() {
         return this.liveTexture;
      }

      @NotNull
      public final ResourceLocation getStillTexture() {
         return this.stillTexture;
      }

      @NotNull
      public static EnumEntries<FlightDisplays.Page> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final FlightDisplays.Page[] $values() {
         return new FlightDisplays.Page[]{
            PFD_LCD,
            PFD_CRT,
            RADAR_LCD,
            RADAR_CRT,
            STORES_LCD,
            STORES_CRT,
            EADI_LCD,
            EADI_CRT,
            EHSI_LCD,
            EHSI_CRT,
            EICAS_UPPER_LCD,
            EICAS_UPPER_CRT,
            EICAS_LOWER_LCD,
            EICAS_LOWER_CRT
         };
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final FlightDisplays.Page of(@NotNull DefaultVehicleResource.FlightDisplaysResource.Display d) {
            Intrinsics.checkNotNullParameter(d, "d");
            boolean crt = DisplayPalette.Companion.of$default(DisplayPalette.Companion, d.style, false, 2, null).getCrt();
            return StringsKt.equals(d.kind, "EADI", true)
               ? (crt ? FlightDisplays.Page.EADI_CRT : FlightDisplays.Page.EADI_LCD)
               : (
                  StringsKt.equals(d.kind, "EHSI", true)
                     ? (crt ? FlightDisplays.Page.EHSI_CRT : FlightDisplays.Page.EHSI_LCD)
                     : (
                        StringsKt.equals(d.kind, "EICAS_UPPER", true)
                           ? (crt ? FlightDisplays.Page.EICAS_UPPER_CRT : FlightDisplays.Page.EICAS_UPPER_LCD)
                           : (
                              StringsKt.equals(d.kind, "EICAS_LOWER", true)
                                 ? (crt ? FlightDisplays.Page.EICAS_LOWER_CRT : FlightDisplays.Page.EICAS_LOWER_LCD)
                                 : (
                                    !StringsKt.equals(d.kind, "RADAR", true) && !StringsKt.equals(d.kind, "RADAR_PPI", true)
                                       ? (
                                          StringsKt.equals(d.kind, "STORES", true)
                                             ? (crt ? FlightDisplays.Page.STORES_CRT : FlightDisplays.Page.STORES_LCD)
                                             : (crt ? FlightDisplays.Page.PFD_CRT : FlightDisplays.Page.PFD_LCD)
                                       )
                                       : (crt ? FlightDisplays.Page.RADAR_CRT : FlightDisplays.Page.RADAR_LCD)
                                 )
                           )
                     )
               );
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Quad {
      @NotNull
      public static final FlightDisplays.Quad.Companion Companion = new FlightDisplays.Quad.Companion(null);
      @NotNull
      private final Vector3f centre;
      @NotNull
      private final Vector3f normal;
      @NotNull
      private final Vector3f up;
      @NotNull
      private final Vector3f right;
      private final float half;
      private final float halfHeight;
      private final float depth;

      public Quad(@NotNull Vector3f centre, @NotNull Vector3f normal, @NotNull Vector3f up, @NotNull Vector3f right, float half, float halfHeight, float depth) {
         Intrinsics.checkNotNullParameter(centre, "centre");
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(up, "up");
         Intrinsics.checkNotNullParameter(right, "right");
         super();
         this.centre = centre;
         this.normal = normal;
         this.up = up;
         this.right = right;
         this.half = half;
         this.halfHeight = halfHeight;
         this.depth = depth;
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

      public final float getHalf() {
         return this.half;
      }

      public final float getHalfHeight() {
         return this.halfHeight;
      }

      public final float getDepth() {
         return this.depth;
      }

      @NotNull
      public final Vector3f point(float sx, float sy, float back) {
         Vector3f var10000 = new Vector3f((Vector3fc)this.centre)
            .add((Vector3fc)new Vector3f((Vector3fc)this.right).mul(sx))
            .add((Vector3fc)new Vector3f((Vector3fc)this.up).mul(sy))
            .sub((Vector3fc)new Vector3f((Vector3fc)this.normal).mul(back));
         Intrinsics.checkNotNullExpressionValue(var10000, "sub(...)");
         return var10000;
      }

                  public static final class Companion {
         private Companion() {
         }

         @Nullable
         public final FlightDisplays.Quad of(@NotNull DefaultVehicleResource.FlightDisplaysResource.Display d) {
            Intrinsics.checkNotNullParameter(d, "d");
            Vector3f var10000 = this.vec(d.center);
            if (var10000 == null) {
               return null;
            } else {
               Vector3f c = var10000;
               var10000 = this.vec(d.normal);
               if (var10000 != null) {
                  Vector3f var6 = var10000;
                  int $i$a$-takeIf-FlightDisplays$Quad$Companion$of$n$1 = 0;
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
                        $i$a$-takeIf-FlightDisplays$Quad$Companion$of$n$1 = 0;
                        var10000 = var6.lengthSquared() > 1.0E-6F ? var6 : null;
                        if (var10000 != null) {
                           var10000 = var10000.normalize();
                           if (var10000 != null) {
                              u = var10000;
                              if (d.width > 0.01 && d.width < 2.0) {
                                 label65: {
                                    if (d.height != null) {
                                       Double var9 = d.height;
                                       double it = var9.doubleValue();
                                       int $i$a$-takeIf-FlightDisplays$Quad$Companion$of$height$1 = 0;
                                       Double var24 = !Double.isInfinite(it) && !Double.isNaN(it) ? var9 : null;
                                       if (var24 != null) {
                                          var25 = var24;
                                          break label65;
                                       }
                                    }

                                    var25 = d.width;
                                 }

                                 double height = var25;
                                 if (height > 0.01 && height < 2.0) {
                                    Vector3f r = new Vector3f((Vector3fc)u).cross((Vector3fc)n).normalize();
                                    Intrinsics.checkNotNull(r);
                                    return new FlightDisplays.Quad(
                                       c, n, u, r, (float)(d.width / 2), (float)(height / 2), RangesKt.coerceIn((float)d.depth, 0.005F, 0.2F)
                                    );
                                 }

                                 return null;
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
                  int $i$a$-takeIf-FlightDisplays$Quad$Companion$vec$1 = 0;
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
                        int $i$a$-all-FlightDisplays$Quad$Companion$vec$1$1 = 0;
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
                  int $i$a$-let-FlightDisplays$Quad$Companion$vec$2 = 0;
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

      public static final class RenderSpec {
      @NotNull
      private final DisplayPageKind kind;
      @NotNull
      private final DisplayPalette palette;
      @NotNull
      private final DisplayTheme theme;
      private final int aspectBucket;
      private final boolean airlinerFailures;

      public RenderSpec(@NotNull DisplayPageKind kind, @NotNull DisplayPalette palette, @NotNull DisplayTheme theme, int aspectBucket, boolean airlinerFailures) {
         Intrinsics.checkNotNullParameter(kind, "kind");
         Intrinsics.checkNotNullParameter(palette, "palette");
         Intrinsics.checkNotNullParameter(theme, "theme");
         super();
         this.kind = kind;
         this.palette = palette;
         this.theme = theme;
         this.aspectBucket = aspectBucket;
         this.airlinerFailures = airlinerFailures;
      }

      // $VF: synthetic method
      public RenderSpec(DisplayPageKind var1, DisplayPalette var2, DisplayTheme var3, int var4, boolean var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 8) != 0) {
            var4 = 20;
         }

         if ((var6 & 16) != 0) {
            var5 = false;
         }

         this(var1, var2, var3, var4, var5);
      }

      @NotNull
      public final DisplayPageKind getKind() {
         return this.kind;
      }

      @NotNull
      public final DisplayPalette getPalette() {
         return this.palette;
      }

      @NotNull
      public final DisplayTheme getTheme() {
         return this.theme;
      }

      public final int getAspectBucket() {
         return this.aspectBucket;
      }

      public final boolean getAirlinerFailures() {
         return this.airlinerFailures;
      }

      @NotNull
      public final DisplayPageKind component1() {
         return this.kind;
      }

      @NotNull
      public final DisplayPalette component2() {
         return this.palette;
      }

      @NotNull
      public final DisplayTheme component3() {
         return this.theme;
      }

      public final int component4() {
         return this.aspectBucket;
      }

      public final boolean component5() {
         return this.airlinerFailures;
      }

      @NotNull
      public final FlightDisplays.RenderSpec copy(
         @NotNull DisplayPageKind kind, @NotNull DisplayPalette palette, @NotNull DisplayTheme theme, int aspectBucket, boolean airlinerFailures
      ) {
         Intrinsics.checkNotNullParameter(kind, "kind");
         Intrinsics.checkNotNullParameter(palette, "palette");
         Intrinsics.checkNotNullParameter(theme, "theme");
         return new FlightDisplays.RenderSpec(kind, palette, theme, aspectBucket, airlinerFailures);
      }

      // $VF: synthetic method
      public static FlightDisplays.RenderSpec copy$default(
         FlightDisplays.RenderSpec var0, DisplayPageKind var1, DisplayPalette var2, DisplayTheme var3, int var4, boolean var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.kind;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.palette;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.theme;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.aspectBucket;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.airlinerFailures;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "RenderSpec(kind="
            + this.kind
            + ", palette="
            + this.palette
            + ", theme="
            + this.theme
            + ", aspectBucket="
            + this.aspectBucket
            + ", airlinerFailures="
            + this.airlinerFailures
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.kind.hashCode();
         result = result * 31 + this.palette.hashCode();
         result = result * 31 + this.theme.hashCode();
         result = result * 31 + Integer.hashCode(this.aspectBucket);
         return result * 31 + Boolean.hashCode(this.airlinerFailures);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightDisplays.RenderSpec var2)) {
            return false;
         } else if (this.kind != var2.kind) {
            return false;
         } else if (!Intrinsics.areEqual(this.palette, var2.palette)) {
            return false;
         } else if (this.theme != var2.theme) {
            return false;
         } else {
            return this.aspectBucket != var2.aspectBucket ? false : this.airlinerFailures == var2.airlinerFailures;
         }
      }
   }

      private static final class StillSlot {
      private final int index;
      @NotNull
      private final ResourceLocation texture;
      @NotNull
      private final RenderTarget target;
      @Nullable
      private FlightDisplays.RenderSpec spec;
      private long lastUsed;

      public StillSlot(int index, @NotNull ResourceLocation texture, @NotNull RenderTarget target, @Nullable FlightDisplays.RenderSpec spec, long lastUsed) {
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(target, "target");
         super();
         this.index = index;
         this.texture = texture;
         this.target = target;
         this.spec = spec;
         this.lastUsed = lastUsed;
      }

      // $VF: synthetic method
      public StillSlot(int var1, ResourceLocation var2, RenderTarget var3, FlightDisplays.RenderSpec var4, long var5, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 8) != 0) {
            var4 = null;
         }

         if ((var7 & 16) != 0) {
            var5 = 0L;
         }

         this(var1, var2, var3, var4, var5);
      }

      public final int getIndex() {
         return this.index;
      }

      @NotNull
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      @NotNull
      public final RenderTarget getTarget() {
         return this.target;
      }

      @Nullable
      public final FlightDisplays.RenderSpec getSpec() {
         return this.spec;
      }

      public final void setSpec(@Nullable FlightDisplays.RenderSpec var1) {
         this.spec = <set-?>;
      }

      public final long getLastUsed() {
         return this.lastUsed;
      }

      public final void setLastUsed(long var1) {
         this.lastUsed = <set-?>;
      }
   }

      private static final class TargetTexture extends AbstractTexture {
      @NotNull
      private final RenderTarget target;

      public TargetTexture(@NotNull RenderTarget target) {
         Intrinsics.checkNotNullParameter(target, "target");
         super();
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
         int[] var0 = new int[DisplayPageKind.values().length];

         try {
            var0[DisplayPageKind.EADI.ordinal()] = 1;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[DisplayPageKind.EHSI.ordinal()] = 2;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[DisplayPageKind.EICAS_UPPER.ordinal()] = 3;
         } catch (NoSuchFieldError var12) {
         }

         try {
            var0[DisplayPageKind.EICAS_LOWER.ordinal()] = 4;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[DisplayPageKind.RADAR.ordinal()] = 5;
         } catch (NoSuchFieldError var10) {
         }

         try {
            var0[DisplayPageKind.RADAR_PPI.ordinal()] = 6;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[DisplayPageKind.STORES.ordinal()] = 7;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[DisplayPageKind.RWR.ordinal()] = 8;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[DisplayPageKind.EW.ordinal()] = 9;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[DisplayPageKind.HELI_PFD.ordinal()] = 10;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[DisplayPageKind.ENG.ordinal()] = 11;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[DisplayPageKind.ROTOR.ordinal()] = 12;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[DisplayPageKind.HSI.ordinal()] = 13;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
