package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGuidanceLabels;
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutAccess;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance;
import com.atsuishio.superbwarfare.client.camera.AircraftCameraPivot;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class AircraftLoadoutScreen extends Screen {
   @NotNull
   private static final AircraftLoadoutScreen.Companion Companion = new AircraftLoadoutScreen.Companion(null);
   @NotNull
   private AircraftArmamentSnapshot state;
   @NotNull
   private final ArrayList<AircraftLoadoutScreen.Hit> hits;
   @NotNull
   private final ArrayList<AircraftLoadoutScreen.SliderRegion> sliderRegions;
   @Nullable
   private AircraftLoadoutScreen.BaySliderRegion baySliderRegion;
   private final CameraType oldView;
   private final float heading;
   @Nullable
   private String selectedMount;
   @Nullable
   private AircraftLoadoutTab tab;
   @Nullable
   private AircraftTargetingSubTab subTab;
   private int page;
   @Nullable
   private AircraftLoadoutZonePlanner.LoadoutZone activeZone;
   @Nullable
   private AircraftLoadoutTab zoneTab;
   @Nullable
   private AircraftTargetingSubTab zoneSubTab;
   private int zoneScroll;
   @Nullable
   private int[] zoneListBounds;
   @Nullable
   private AircraftLoadoutScreen.ActiveZoneDrag activeZoneDrag;
   @Nullable
   private AircraftLoadoutScreen.ActiveBayDrag activeBayDrag;
   @Nullable
   private String hoveredSliderStoreId;
   @NotNull
   private Set<String> hoveredSliderMounts;
   @Nullable
   private Pair<Long, ? extends AircraftLoadoutZonePlanner.LoadoutZone> cachedZoneOptionsKey;
   @NotNull
   private List<AircraftLoadoutZonePlanner.SliderOption> cachedZoneOptions;
   @Nullable
   private Map<String, String> pendingPreviewSelections;
   @Nullable
   private Map<String, Integer> pendingPreviewCounts;
   @Nullable
   private AircraftLoadoutScreen.Orbit orbit;
   @Nullable
   private Integer orbitDragButton;
   private double orbitZoom;
   @NotNull
   private final ArrayList<int[]> uiPanelBounds;
   private int hotbarPage;
   private boolean presetsOpen;
   @Nullable
   private EditBox nameInput;
   private boolean pending;
   private int pendingTicks;
   private int screenTicks;
   @Nullable
   private AircraftLoadoutScreen.Notice notice;
   @Nullable
   private List<? extends Component> hovered;
   @Nullable
   private String hoverStatus;
   @Nullable
   private String nextHoverStatus;
   @Nullable
   private AircraftLoadoutFraming.Fit cachedFit;
   @Nullable
   private List<? extends Object> cachedFitKey;
   @Nullable
   private Map<String, AircraftLoadoutCost.Rack> frameFitted;
   @Nullable
   private Boolean frameExempt;
   @NotNull
   private final HashMap<String, Integer> frameOwned;
   @Deprecated
   public static final int MAX_TERRAIN_LIFTS = 3;
   @Deprecated
   public static final int MAX_TERRAIN_CLIMB_BLOCKS = 8;
   @Deprecated
   public static final double EYE_BLOCK_CLEARANCE = 0.2;
   @Deprecated
   public static final double NEAR_PLANE_HALF = 0.1;
   @Deprecated
   public static final int TAB_HEIGHT = 14;
   @Deprecated
   public static final int SUB_TAB_HEIGHT = 13;
   @Deprecated
   public static final float ORBIT_DEGREES_PER_PIXEL = 0.5F;
   @Deprecated
   public static final float BOMB_BAY_DEFAULT_YAW_OFFSET = 42.0F;
   @Deprecated
   public static final int SLIDER_ROW_HEIGHT = 34;
   @Deprecated
   public static final int SLIDER_ROW_GAP = 3;
   @Deprecated
   public static final int INFO_NOTICE_TICKS = 60;
   @Deprecated
   public static final int ERROR_NOTICE_TICKS = 160;
   @Deprecated
   public static final int PENDING_REASK_TICKS = 100;
   @Deprecated
   public static final int PENDING_TIMEOUT_TICKS = 200;
   private static final int BUTTON_TEXT = -1185828;
   private static final int OCCUPIED_STATION_TEXT = -11141291;
   private static final int BOMB_BAY_CYAN = -14498466;
   private static final int BOMB_BAY_CYAN_BRIGHT = -11870592;
   private static final int ZONE_AMBER = -1919379;

   public AircraftLoadoutScreen(@NotNull AircraftArmamentSnapshot state) {
      super((Component)Component.literal("Aircraft loadout"));
      Intrinsics.checkNotNullParameter(state, "state");
      this.state = state;
      this.hits = new ArrayList<>();
      this.sliderRegions = new ArrayList<>();
      this.oldView = Minecraft.getInstance().options.getCameraType();
      LocalPlayer var10001 = Minecraft.getInstance().player;
      Entity var2 = var10001 != null ? var10001.getVehicle() : null;
      this.heading = (var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null) != null
         ? (var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null).getYaw(1.0F)
         : 0.0F;
      this.hoveredSliderMounts = SetsKt.emptySet();
      this.cachedZoneOptions = CollectionsKt.emptyList();
      this.orbitZoom = 1.0;
      this.uiPanelBounds = new ArrayList<>();
      this.frameOwned = new HashMap<>();
   }

   @NotNull
   public final UUID getVehicleId() {
      return this.state.getVehicle();
   }

   public final void notify(@NotNull String text, boolean error) {
      Intrinsics.checkNotNullParameter(text, "text");
      String clean = StringsKt.trim(text).toString();
      if (clean.length() != 0) {
         int duration = error ? 160 : 60;
         this.notice = new AircraftLoadoutScreen.Notice(clean, error, this.screenTicks + duration, false);
      }
   }

   // $VF: synthetic method
   public static void notify$default(AircraftLoadoutScreen var0, String var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.notify(var1, var2);
   }

   private final List<AircraftLoadoutHotbar.Station> stations() {
      return AircraftLoadoutHotbar.INSTANCE.externalStations(this.state.getDefinition());
   }

   private final void resetOrbit() {
      if (this.orbit != null || !(Math.abs(this.orbitZoom - 1.0) < 0.001)) {
         this.orbit = null;
         this.orbitZoom = 1.0;
         this.cachedFitKey = null;
      }
   }

   private final int activeLeftInset() {
      if (this.presetsOpen || this.nameInput != null) {
         return 0;
      } else if (this.selectedMount == null) {
         return this.activeZone != null ? 8 + RangesKt.coerceAtMost(Math.min(246, Math.max(188, (int)(super.width * 0.44))), super.width - 16) : 0;
      } else {
         Iterable $this$firstOrNull$iv = this.state.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator var4 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var4.hasNext()) {
               Object element$iv = var4.next();
               AircraftMountView it = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutScreen$activeLeftInset$mount$1 = 0;
               if (!Intrinsics.areEqual(it.getId(), this.selectedMount)) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         AircraftMountView mount = (AircraftMountView)var10000;
         return (mount != null ? mount.getInternal() : false) ? 12 + Math.min(204, super.width - 16) : 0;
      }
   }

   private final void selectStation(String mountId) {
      this.selectedMount = mountId;
      this.tab = null;
      this.subTab = null;
      this.page = 0;
      this.presetsOpen = false;
      this.activeZoneDrag = null;
      this.activeBayDrag = null;
      this.cachedFitKey = null;
      this.publishHologramState();
   }

   private final void openZone(AircraftLoadoutZonePlanner.LoadoutZone zone) {
      AircraftLoadoutZonePlanner.LoadoutZone next = this.activeZone == zone ? null : zone;
      this.activeZone = next;
      this.selectedMount = null;
      this.presetsOpen = false;
      if (this.nameInput != null) {
         EditBox it = this.nameInput;
         int $i$a$_let_AircraftLoadoutScreen$openZone$1 = 0;
         this.removeWidget((GuiEventListener)it);
         this.nameInput = null;
      }

      this.zoneTab = null;
      this.zoneSubTab = null;
      this.zoneScroll = 0;
      this.activeZoneDrag = null;
      this.activeBayDrag = null;
      this.cachedFitKey = null;
      this.publishHologramState();
   }

   private final List<AircraftLoadoutZonePlanner.SliderOption> zoneOptions(AircraftLoadoutZonePlanner.LoadoutZone zone) {
      Pair key = TuplesKt.to(this.state.getRevision(), zone);
      if (Intrinsics.areEqual(this.cachedZoneOptionsKey, key)) {
         return this.cachedZoneOptions;
      } else {
         List built = AircraftLoadoutZonePlanner.sliderOptions$default(AircraftLoadoutZonePlanner.INSTANCE, this.state, zone, null, 4, null);
         this.cachedZoneOptionsKey = key;
         this.cachedZoneOptions = built;
         return built;
      }
   }

   private final boolean isBombBayModeActive() {
      if (this.presetsOpen || this.nameInput != null) {
         return false;
      } else if (this.activeZone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) {
         return true;
      } else {
         Iterable $this$firstOrNull$iv = this.state.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator var4 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var4.hasNext()) {
               Object element$iv = var4.next();
               AircraftMountView it = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutScreen$isBombBayModeActive$mount$1 = 0;
               if (!Intrinsics.areEqual(it.getId(), this.selectedMount)) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         AircraftMountView mount = (AircraftMountView)var10000;
         return mount != null ? mount.getInternal() : false;
      }
   }

   private final void publishHologramState() {
      boolean bombBay = this.isBombBayModeActive();
      AircraftLoadoutScreen.ActiveZoneDrag zoneDrag = this.activeZoneDrag;
      AircraftLoadoutScreen.ActiveBayDrag bayDrag = this.activeBayDrag;
      Iterable $this$firstOrNull$iv = this.state.getDefinition().getMounts();
      int $i$f$firstOrNull = 0;
      Iterator focusStore = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (focusStore.hasNext()) {
            Object element$iv = focusStore.next();
            AircraftMountView it = (AircraftMountView)element$iv;
            int $i$a$_firstOrNull_AircraftLoadoutScreen$publishHologramState$selMount$1 = 0;
            if (!Intrinsics.areEqual(it.getId(), this.selectedMount)) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      AircraftMountView selMount = (AircraftMountView)var10000;
      Map previewSel = null;
      Map previewCnt = null;
      String focusStorex = null;
      Set focusMounts = null;
      Map var14;
      Map var16;
      String var18;
      if (zoneDrag != null) {
         AircraftLoadoutZonePlanner.SliderStep step = zoneDrag.getOption()
            .getSteps()
            .get(RangesKt.coerceIn(zoneDrag.getStepIndex(), 0, CollectionsKt.getLastIndex(zoneDrag.getOption().getSteps())));
         var14 = step.getChoices();
         var16 = step.getCounts();
         var18 = zoneDrag.getStoreId();
         focusMounts = step.getAffectedMounts();
      } else if (bayDrag != null) {
         var14 = this.state.getSelections();
         var16 = MapsKt.plus(this.state.getCounts(), TuplesKt.to(bayDrag.getMount().getId(), bayDrag.getCopies()));
         var18 = bayDrag.getStore().getId();
         focusMounts = SetsKt.setOf(bayDrag.getMount().getId());
      } else if (this.pending && this.pendingPreviewSelections != null && this.pendingPreviewCounts != null) {
         var10000 = this.pendingPreviewSelections;
         Intrinsics.checkNotNull(this.pendingPreviewSelections);
         var14 = (Map)var10000;
         var10000 = this.pendingPreviewCounts;
         Intrinsics.checkNotNull(this.pendingPreviewCounts);
         var16 = (Map)var10000;
         var18 = this.hoveredSliderStoreId;
         focusMounts = this.hoveredSliderMounts;
      } else {
         var14 = this.state.getSelections();
         var16 = this.state.getCounts();
         var10000 = this.hoveredSliderStoreId;
         if (this.hoveredSliderStoreId == null) {
            if (selMount != null) {
               int $i$a$_let_AircraftLoadoutScreen$publishHologramState$1 = 0;
               var10000 = this.state.getSelections().get(selMount.getId());
            } else {
               var10000 = null;
            }
         }

         var18 = (String)var10000;
         if (!this.hoveredSliderMounts.isEmpty()) {
            var10000 = this.hoveredSliderMounts;
         } else {
            label68: {
               if (selMount != null) {
                  int $i$a$_let_AircraftLoadoutScreen$publishHologramState$2 = 0;
                  var10000 = SetsKt.setOf(selMount.getId());
                  if (var10000 != null) {
                     break label68;
                  }
               }

               var10000 = SetsKt.emptySet();
            }
         }

         focusMounts = (Set)var10000;
      }

      AircraftLoadoutHologramState.publish(
         this.state.getVehicle(), bombBay, this.activeZone != null ? this.activeZone.name() : null, var18, focusMounts, var14, var16
      );
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
      if (this.nameInput != null) {
         EditBox it = this.nameInput;
         int $i$a$_let_AircraftLoadoutScreen$init$1 = 0;
         it.setX(super.width / 2 - 80);
         it.setY(64);
         EditBox var10000 = (EditBox)this.addRenderableWidget(it);
      }

      this.publishHologramState();
   }

   public void removed() {
      Minecraft.getInstance().options.setCameraType(this.oldView);
      AircraftLoadoutHologramState.clear();
      AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "CLOSE", null, 2, null);
      super.removed();
   }

   public final void accept(@NotNull AircraftArmamentSnapshot next) {
      Intrinsics.checkNotNullParameter(next, "next");
      if (!Intrinsics.areEqual(next.getVehicle(), this.state.getVehicle())) {
         Mod.LOGGER
            .error("AircraftLoadoutScreen for vehicle {} received snapshot for unrelated vehicle {}; ignoring.", this.state.getVehicle(), next.getVehicle());
         this.notify("Received loadout reply for another aircraft (" + next.getVehicle() + "); ignored.", true);
      } else {
         this.state = next;
         this.pending = false;
         this.pendingTicks = 0;
         this.pendingPreviewSelections = null;
         this.pendingPreviewCounts = null;
         this.cachedZoneOptionsKey = null;
         this.frameFitted = null;
         this.frameExempt = null;
         this.frameOwned.clear();
         this.publishHologramState();
      }
   }

   @Nullable
   public final Vec2 cameraRotation(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftLoadoutFraming.Fit var10000 = this.cameraFit(vehicle, partial);
      Vec2 var5;
      if (var10000 != null) {
         AircraftLoadoutFraming.Fit it = var10000;
         int $i$a$_let_AircraftLoadoutScreen$cameraRotation$1 = 0;
         var5 = new Vec2(it.getYaw(), it.getPitch());
      } else {
         var5 = null;
      }

      return var5;
   }

   @Nullable
   public final Vec3 cameraPosition(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftLoadoutFraming.Fit var10000 = this.cameraFit(vehicle, partial);
      return var10000 != null ? var10000.getPosition() : null;
   }

   private final AircraftLoadoutFraming.Fit cameraFit(VehicleEntity vehicle, float partial) {
      if (Intrinsics.areEqual(vehicle.getUUID(), this.state.getVehicle()) && !Float.isInfinite(partial) && !Float.isNaN(partial)) {
         double fov = ((Number)Minecraft.getInstance().options.fov().get()).intValue();
         double sweep = AircraftMountPresentation.sweepFraction(vehicle, partial);
         boolean bombBayView = this.isBombBayModeActive();
         int leftInset = this.activeLeftInset();
         Object[] speed = new Object[11];
         speed[0] = vehicle.tickCount;
         speed[1] = partial;
         speed[2] = super.width;
         speed[3] = super.height;
         speed[4] = fov;
         speed[5] = this.state.getRevision();
         Object var10002 = this.orbit;
         if (this.orbit == null) {
            var10002 = Unit.INSTANCE;
         }

         speed[6] = var10002;
         speed[7] = this.orbitZoom;
         speed[8] = leftInset;
         speed[9] = bombBayView;
         speed[10] = !Double.isInfinite(sweep) && !Double.isNaN(sweep) ? sweep : -1.0;
         List key = CollectionsKt.listOf(speed);
         if (Intrinsics.areEqual(key, this.cachedFitKey)) {
            return this.cachedFit;
         } else {
            Vec3 var80 = null;
            double speedx = !Double.isInfinite(sweep) && !Double.isNaN(sweep) ? 0.0 : AircraftMountPresentation.speed(vehicle, partial);
            Iterable $this$filter$iv = this.state.getDefinition().getMounts();
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               AircraftMountView it = (AircraftMountView)element$iv$iv;
               int $i$a$_filter_AircraftLoadoutScreen$cameraFit$mountLocals$1 = 0;
               if (bombBayView || !it.getInternal()) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            $this$filter$iv = (List)destination$iv$iv;
            $i$f$filter = 0;
            destination$iv$iv = new ArrayList();
            $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               AircraftMountView mount = (AircraftMountView)element$iv$ivx;
               int $i$a$_flatMap_AircraftLoadoutScreen$cameraFit$mountLocals$2 = 0;
               Iterable $this$map$iv = (Iterable)CollectionsKt.getIndices(mount.getPositions());
               int $i$f$map = 0;
               var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;
               Iterator lift = $this$map$iv.iterator();

               while (lift.hasNext()) {
                  int item$iv$iv = ((IntIterator)lift).nextInt();
                  int $i$a$_map_AircraftLoadoutScreen$cameraFit$mountLocals$2$1 = 0;
                  destination$iv$ivx.add(
                     !Double.isInfinite(sweep) && !Double.isNaN(sweep) ? mount.positionAtFraction(item$iv$iv, sweep) : mount.position(item$iv$iv, speedx)
                  );
               }

               var list$iv$iv = (List)destination$iv$ivx;
               CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
            }

            List mountLocals = (List)destination$iv$iv;
            AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
            List var79 = var10000 != null ? var10000.bodyVolumes() : null;
            if (var79 == null) {
               var79 = CollectionsKt.emptyList();
            }

            Iterable var40 = var79;
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var40, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : var40) {
               AircraftTerrainBox var64 = (AircraftTerrainBox)item$iv$iv;
               int $i$a$_map_AircraftLoadoutScreen$cameraFit$localBoxes$1 = 0;
               destination$iv$ivx.add(new AircraftLoadoutFraming.LocalBox(var64.getMinimum(), var64.getMaximum(), var64.getWingSide()));
            }

            label119: {
               $this$filter$iv = (List)destination$iv$ivx;
               AircraftTerrainContact var42 = vehicle.computed().getAircraftTerrainContact();
               if (var42 != null) {
                  AircraftTerrainBox var45 = var42.getFuselage();
                  if (var45 != null) {
                     int $i$a$_let_AircraftLoadoutScreen$cameraFit$fuselageLocal$1 = 0;
                     Vec3 var49 = var45.getMinimum().add(var45.getMaximum()).scale(0.5);
                     if (var49 != null) {
                        var80 = var49;
                        break label119;
                     }
                  }
               }

               var80 = new Vec3(0.0, vehicle.getBbHeight() * 0.5, 0.0);
            }

            Vec3 fuselageLocal = var80;
            AircraftLoadoutFraming.WingTarget targetSpec = AircraftLoadoutFraming.INSTANCE
               .wingTarget(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT, mountLocals, (List<AircraftLoadoutFraming.LocalBox>)(List)$this$filter$iv, fuselageLocal);
            Matrix4d transform = vehicle.getVehicleTransform(partial);
            Vec3 center = AircraftCameraPivot.INSTANCE.center(vehicle, partial);
            Iterable $this$map$iv = targetSpec.getLocalPoints();
            int $i$f$mapx = 0;
            var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTox = 0;

            for (Object item$iv$iv : $this$map$iv) {
               Vec3 var75 = (Vec3)item$iv$iv;
               int $i$a$_map_AircraftLoadoutScreen$cameraFit$world$1 = 0;
               destination$iv$ivxx.add(cameraFit$toWorld(transform, var75));
            }

            List world = (List)destination$iv$ivxx;
            int bayRows = 0;
            AircraftLoadoutScreen.Orbit currentOrbit = this.orbit;
            float defaultYawOffset = bombBayView ? 42.0F : AircraftLoadoutFraming.INSTANCE.viewYawOffset(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT);
            float targetYaw = this.heading + (currentOrbit != null ? currentOrbit.getYawOffset() : defaultYawOffset);
            AircraftLoadoutFraming.Fit var81;
            if (currentOrbit != null) {
               var81 = AircraftLoadoutFraming.INSTANCE
                  .fit(center, world, targetYaw, super.width, super.height, fov, bayRows, currentOrbit.getPitch(), leftInset, this.orbitZoom);
            } else {
               double groundY = Mth.lerp(partial, vehicle.yo, vehicle.getY());
               AircraftLoadoutFraming.Fit ground = AircraftLoadoutFraming.INSTANCE
                  .fitFromGround(center, world, targetYaw, super.width, super.height, fov, bayRows, groundY, leftInset, this.orbitZoom);

               for (int lift = 1; lift < 4; lift++) {
                  Double var82 = this.obstructionTop(vehicle, ground.getPosition());
                  if (var82 == null) {
                     break;
                  }

                  groundY = var82;
                  ground = AircraftLoadoutFraming.INSTANCE
                     .fitFromGround(center, world, targetYaw, super.width, super.height, fov, bayRows, groundY, leftInset, this.orbitZoom);
               }

               var81 = ground;
            }

            AircraftLoadoutFraming.Fit targetFit = var81;
            AircraftLoadoutFraming.Fit fit = AircraftLoadoutFraming.INSTANCE.unobstructed(center, targetFit, 0.2, _a0 -> AircraftLoadoutScreen.cameraFit$lambda$14(this, vehicle, center, _a0));
            this.cachedFit = fit;
            this.cachedFitKey = key;
            return fit;
         }
      } else {
         return null;
      }
   }

   private final Double blockedDistance(VehicleEntity vehicle, Vec3 center, Vec3 eye) {
      Level level = vehicle.level();
      Double nearest = null;

      for (int corner = 0; corner < 8; corner++) {
         Vec3 nudge = new Vec3((corner & 1) == 0 ? -0.1 : 0.1, (corner & 2) == 0 ? -0.1 : 0.1, (corner & 4) == 0 ? -0.1 : 0.1);
         Vec3 from = center.add(nudge);
         BlockHitResult hit = level.clip(new ClipContext(from, eye.add(nudge), Block.VISUAL, Fluid.NONE, vehicle));
         if (hit.getType() != Type.MISS) {
            double var10 = nearest != null ? nearest : Double.MAX_VALUE;
            double var12 = hit.getLocation().distanceTo(from);
            nearest = Math.min(var10, var12);
         }
      }

      return nearest;
   }

   private final Double obstructionTop(VehicleEntity vehicle, Vec3 eye) {
      Level level = vehicle.level();
      BlockPos pos = BlockPos.containing(eye.x, eye.y, eye.z);
      Intrinsics.checkNotNull(pos);
      if (!obstructionTop$solid(level, pos)) {
         return null;
      } else {
         for (int climbed = 0; climbed++ < 8; pos = pos.above()) {
            Intrinsics.checkNotNull(pos);
            if (!obstructionTop$solid(level, pos)) {
               break;
            }
         }

         return (double)pos.getY();
      }
   }

   private final String notEditableReason() {
      if (this.pending) {
         return "Still fitting the last change";
      } else {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         Entity var2 = var10000 != null ? var10000.getVehicle() : null;
         VehicleEntity vehicle = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
         return vehicle != null && AircraftLoadoutAccess.canRefit(vehicle) ? null : "Stop on the ground to change equipment";
      }
   }

   private final boolean editable() {
      return this.notEditableReason() == null;
   }

   private final boolean submit(String operation, Map<String, String> choices, Map<String, Integer> counts, String name) {
      String body = this.notEditableReason();
      if (body != null) {
         int $i$a$_let_AircraftLoadoutScreen$submit$1 = 0;
         this.notify(body, true);
         return false;
      } else {
         JsonObject sent = new JsonObject();
         int $i$a$_apply_AircraftLoadoutScreen$submit$body$1 = 0;
         sent.addProperty("Revision", this.state.getRevision());
         if (name != null) {
            int $i$a$_let_AircraftLoadoutScreen$submit$body$1$1 = 0;
            sent.addProperty("Name", name);
         }

         if (Intrinsics.areEqual(operation, "APPLY") || Intrinsics.areEqual(operation, "SAVE_PRESET")) {
            JsonObject var11 = new JsonObject();
            JsonObject $this$submit_u24lambda_u2422_u24lambda_u2421 = var11;
            String var12 = "Selections";
            int $i$a$_apply_AircraftLoadoutScreen$submit$body$1$2 = 0;
            int $i$f$forEach = 0;

            for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)choices.entrySet()) {
               int $i$a$_forEach_AircraftLoadoutScreen$submit$body$1$2$1 = 0;
               String k = (String)element$iv.getKey();
               String v = (String)element$iv.getValue();
               $this$submit_u24lambda_u2422_u24lambda_u2421.addProperty(k, v);
            }

            Unit var22 = Unit.INSTANCE;
            sent.add(var12, (JsonElement)var11);
            var11 = new JsonObject();
            $this$submit_u24lambda_u2422_u24lambda_u2421 = var11;
            var12 = "Counts";
            $i$a$_apply_AircraftLoadoutScreen$submit$body$1$2 = 0;
            $i$f$forEach = 0;
            LinkedHashMap result$iv = new LinkedHashMap();

            for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)counts.entrySet()) {
               String it = (String)entry$iv.getKey();
               int $i$a$_filterKeys_AircraftLoadoutScreen$submit$body$1$3$1 = 0;
               if (choices.containsKey(it)) {
                  result$iv.put(entry$iv.getKey(), entry$iv.getValue());
               }
            }

            Map $this$forEach$iv = result$iv;
            $i$f$forEach = 0;

            for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
               int $i$a$_forEach_AircraftLoadoutScreen$submit$body$1$3$2 = 0;
               String k = (String)element$iv.getKey();
               int v = ((Number)element$iv.getValue()).intValue();
               $this$submit_u24lambda_u2422_u24lambda_u2421.addProperty(k, v);
            }

            var22 = Unit.INSTANCE;
            sent.add(var12, (JsonElement)var11);
         }

         boolean sentx = AircraftArmamentClient.INSTANCE.request(operation, sent);
         if (!sentx) {
            this.notify("Could not send loadout change to the server", true);
            return false;
         } else {
            this.pending = true;
            this.pendingTicks = 0;
            if (Intrinsics.areEqual(operation, "APPLY")) {
               this.pendingPreviewSelections = choices;
               this.pendingPreviewCounts = counts;
               this.publishHologramState();
            }

            return true;
         }
      }
   }

   // $VF: synthetic method
   static boolean submit$default(AircraftLoadoutScreen var0, String var1, Map var2, Map var3, String var4, int var5, Object var6) {
      if ((var5 & 2) != 0) {
         var2 = var0.state.getSelections();
      }

      if ((var5 & 4) != 0) {
         var3 = var0.state.getCounts();
      }

      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.submit(var1, var2, var3, var4);
   }

   private final boolean fits(AircraftMountView mount, AircraftStoreView store, int count, Map<String, String> choices, Map<String, Integer> counts) {
      return (1 <= count ? count <= this.state.maxCopies(mount, store) : false) && this.state.loadoutErrors(choices, counts).isEmpty();
   }

   private final List<Component> companionLines(AircraftMountView mount, AircraftLoadoutZonePlanner.StationProposal proposal) {
      List var3 = CollectionsKt.createListBuilder();
      List $this$companionLines_u24lambda_u2423 = var3;
      int $i$a$_buildList_AircraftLoadoutScreen$companionLines$1 = 0;

      for (AircraftMountView station : this.state.getDefinition().getMounts()) {
         if (!Intrinsics.areEqual(station.getId(), mount.getId())
            && !Intrinsics.areEqual(proposal.getChoices().get(station.getId()), this.state.getSelections().get(station.getId()))) {
            AircraftStoreView fitted = this.state.getStores().get(proposal.getChoices().get(station.getId()));
            MutableComponent var10001 = Component.literal(
                  fitted == null ? "Removes " + station.getName() : "Also fits " + fitted.getName() + " on " + station.getName()
               )
               .withStyle(ChatFormatting.AQUA);
            Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
            $this$companionLines_u24lambda_u2423.add(var10001);
         }
      }

      return CollectionsKt.build(var3);
   }

   private final String ammoOf(String storeId) {
      String var4;
      if (storeId != null) {
         int $i$a$_let_AircraftLoadoutScreen$ammoOf$1 = 0;
         AircraftStoreView var10000 = this.state.getStores().get(storeId);
         var4 = var10000 != null ? var10000.getReleaseAmmoId() : null;
      } else {
         var4 = null;
      }

      return var4;
   }

   private final List<AircraftStorePerformanceText.Line> performanceLines(AircraftStoreView store) {
      AircraftStorePerformance.Stats var10000 = store.getPerformanceStats();
      List var6;
      if (var10000 != null) {
         AircraftStorePerformance.Stats var2 = var10000;
         AircraftStorePerformanceText var3 = AircraftStorePerformanceText.INSTANCE;
         int $i$a$_let_AircraftLoadoutScreen$performanceLines$1 = 0;
         var6 = var3.lines(var2);
      } else {
         var6 = null;
      }

      if (var6 == null) {
         var6 = CollectionsKt.emptyList();
      }

      return var6;
   }

   private final List<Component> helmetLines(AircraftStoreView store) {
      Double var10000 = store.getHelmetLimitDegrees();
      if (var10000 != null) {
         double missile = var10000;
         AircraftHelmetSight.Sight sight = this.state.getHelmetSight();
         MutableComponent[] var5 = new MutableComponent[]{
            Component.literal("Can helmet lock · ±" + (int)missile + "° off boresight").withStyle(ChatFormatting.GREEN),
            sight != null
               ? Component.literal("Helmet sight: " + sight.getName() + " (±" + (int)Math.min(missile, sight.getMaxOffBoresightDegrees()) + "°)")
                  .withStyle(ChatFormatting.GREEN)
               : Component.literal("This aircraft has no helmet sight").withStyle(ChatFormatting.GRAY)
         };
         return CollectionsKt.listOf(var5);
      } else {
         return CollectionsKt.emptyList();
      }
   }

   private final Item ammoItem(String ammo) {
      ResourceLocation var2 = ResourceLocation.tryParse(ammo);
      if (var2 != null) {
         int $i$a$_let_AircraftLoadoutScreen$ammoItem$1 = 0;
         Item var3 = (Item)ForgeRegistries.ITEMS.getValue(var2);
         if (var3 != null) {
            $i$a$_let_AircraftLoadoutScreen$ammoItem$1 = 0;
            return !Intrinsics.areEqual(var3, Items.AIR) ? var3 : null;
         }
      }

      return null;
   }

   private final String ammoName(String ammo) {
      Item var10000 = this.ammoItem(ammo);
      if (var10000 != null) {
         Component var2 = var10000.getDescription();
         if (var2 != null) {
            String var3 = var2.getString();
            if (var3 != null) {
               return var3;
            }
         }
      }

      return ammo;
   }

   private final int owned(String ammo) {
      Map $this$getOrPut$iv = this.frameOwned;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(ammo);
      Object var22;
      if (value$iv == null) {
         Object var18 = null;
         label33: {
            int $i$a$_getOrPut_AircraftLoadoutScreen$owned$1 = 0;
            LocalPlayer _mcPlayer = Minecraft.getInstance().player;
            if (_mcPlayer != null) {
               Inventory var17 = _mcPlayer.getInventory();
               if (var17 != null) {
                  Inventory inventory = var17;
                  Item var19 = this.ammoItem(ammo);
                  if (var19 == null) {
                     var18 = 0;
                     break label33;
                  }

                  Item item = var19;
                  NonNullList var20 = inventory.items;
                  Intrinsics.checkNotNullExpressionValue(inventory.items, "items");
                  Collection var21 = (Collection)var20;
                  NonNullList var10001 = inventory.offhand;
                  Intrinsics.checkNotNullExpressionValue(inventory.offhand, "offhand");
                  Iterable var8 = CollectionsKt.plus(var21, (Iterable)var10001);
                  int var9 = 0;

                  for (Object var11 : var8) {
                     ItemStack it = (ItemStack)var11;
                     int $i$a$_sumOfInt_AircraftLoadoutScreen$owned$1$1 = 0;
                     int var15 = it.is(item) ? it.getCount() : 0;
                     var9 += var15;
                  }

                  var18 = var9;
                  break label33;
               }
            }

            var18 = 0;
         }

         Object answer$iv = var18;
         $this$getOrPut$iv.put(ammo, answer$iv);
         var22 = (LocalPlayer)answer$iv;
      } else {
         var22 = (LocalPlayer)value$iv;
      }

      return ((Number)var22).intValue();
   }

   private final boolean ammoExempt() {
      boolean var10000;
      if (this.frameExempt != null) {
         var10000 = this.frameExempt;
      } else {
         AircraftLoadoutScreen $this$ammoExempt_u24lambda_u2431 = this;
         int $i$a$_run_AircraftLoadoutScreen$ammoExempt$1 = 0;
         LocalPlayer player = Minecraft.getInstance().player;
         boolean var4 = $this$ammoExempt_u24lambda_u2431.state.getAmmoExempt()
            || player != null && (player.isCreative() || InventoryTool.hasCreativeAmmoBox((Entity)player));
         int $i$a$_also_AircraftLoadoutScreen$ammoExempt$1$1 = 0;
         $this$ammoExempt_u24lambda_u2431.frameExempt = var4;
         var10000 = var4;
      }

      return var10000;
   }

   private final AircraftLoadoutCost.Rack rack(AircraftMountView mount, String storeId, int copies, int fired, Integer paid) {
      Map var10000 = this.state.getStores();
      if (storeId == null) {
         return null;
      } else {
         AircraftStoreView var9 = (AircraftStoreView)var10000.get(storeId);
         if (var9 == null) {
            return null;
         } else {
            AircraftStoreView store = var9;
            Integer var10 = store.getCapacity();
            int capacity = AircraftLoadoutCost.rounds(var10 != null ? var10 : 1, mount.getPositions().size(), RangesKt.coerceAtLeast(copies, 1));
            int rounds = RangesKt.coerceIn(capacity - fired, 0, capacity);
            return new AircraftLoadoutCost.Rack(store.getId(), this.ammoOf(store.getId()), rounds, RangesKt.coerceIn(paid != null ? paid : rounds, 0, rounds));
         }
      }
   }

   // $VF: synthetic method
   static AircraftLoadoutCost.Rack rack$default(
      AircraftLoadoutScreen var0, AircraftMountView var1, String var2, int var3, int var4, Integer var5, int var6, Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = 0;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.rack(var1, var2, var3, var4, var5);
   }

   private final Map<String, AircraftLoadoutCost.Rack> fittedRacks() {
      Map var10000 = this.frameFitted;
      if (this.frameFitted == null) {
         AircraftLoadoutScreen $this$fittedRacks_u24lambda_u2435 = this;
         int $i$a$_run_AircraftLoadoutScreen$fittedRacks$1 = 0;
         Iterable $this$mapNotNull$iv = $this$fittedRacks_u24lambda_u2435.state.getDefinition().getMounts();
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            AircraftMountView mount = (AircraftMountView)element$iv$iv$iv;
            int $i$a$_mapNotNull_AircraftLoadoutScreen$fittedRacks$1$1 = 0;
            String var10002 = $this$fittedRacks_u24lambda_u2435.state.getSelections().get(mount.getId());
            Integer var10003 = $this$fittedRacks_u24lambda_u2435.state.getCounts().get(mount.getId());
            int var23 = var10003 != null ? var10003 : 1;
            Integer var10004 = $this$fittedRacks_u24lambda_u2435.state.getFired().get(mount.getId());
            int var24 = var10004 != null ? var10004 : 0;
            Integer var10005 = $this$fittedRacks_u24lambda_u2435.state.getPaid().get(mount.getId());
            AircraftLoadoutCost.Rack var16 = $this$fittedRacks_u24lambda_u2435.rack(mount, var10002, var23, var24, var10005 != null ? var10005 : 0);
            Pair var22;
            if (var16 != null) {
               int $i$a$_let_AircraftLoadoutScreen$fittedRacks$1$1$1 = 0;
               var22 = TuplesKt.to(mount.getId(), var16);
            } else {
               var22 = null;
            }

            if (var22 != null) {
               Object it$iv$iv = var22;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         Map var21 = MapsKt.toMap((List)destination$iv$iv);
         int $i$a$_also_AircraftLoadoutScreen$fittedRacks$1$2 = 0;
         $this$fittedRacks_u24lambda_u2435.frameFitted = var21;
         var10000 = var21;
      }

      return var10000;
   }

   private final AircraftLoadoutScreen.Quote quote(Map<String, String> choices, Map<String, Integer> counts) {
      Iterable $this$mapNotNull$iv = this.state.getDefinition().getMounts();
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         AircraftMountView mount = (AircraftMountView)element$iv$iv$iv;
         int $i$a$_mapNotNull_AircraftLoadoutScreen$quote$next$1 = 0;
         String var10002 = (String)choices.get(mount.getId());
         Integer var10003 = (Integer)counts.get(mount.getId());
         AircraftLoadoutCost.Rack var10000 = rack$default(this, mount, var10002, var10003 != null ? var10003 : 1, 0, null, 24, null);
         Pair var22;
         if (var10000 != null) {
            AircraftLoadoutCost.Rack it = var10000;
            int $i$a$_let_AircraftLoadoutScreen$quote$next$1$1 = 0;
            var22 = TuplesKt.to(mount.getId(), it);
         } else {
            var22 = null;
         }

         if (var22 != null) {
            Object it$iv$iv = var22;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      Map next = MapsKt.toMap((List)destination$iv$iv);
      AircraftLoadoutCost.Plan plan = AircraftLoadoutCost.plan(this.fittedRacks(), next, false);
      return new AircraftLoadoutScreen.Quote(
         plan, AircraftLoadoutCost.shortfalls(plan.getNet(), (Function1<? super String, Integer>)(new Function1<String, Integer>() {
            public final Integer invoke(String p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               return AircraftLoadoutScreen.this.owned(p0);
            }

         })), this.ammoExempt()
      );
   }

   private final AircraftLoadoutScreen.Quote presetQuote(String name) {
      Map var10000 = this.state.getPresetCosts().get(name);
      if (var10000 == null) {
         return null;
      } else {
         Map net = var10000;
         return new AircraftLoadoutScreen.Quote(
            new AircraftLoadoutCost.Plan(MapsKt.emptyMap(), net),
            AircraftLoadoutCost.shortfalls(net, (Function1<? super String, Integer>)(new Function1<String, Integer>() {
               public final Integer invoke(String p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return AircraftLoadoutScreen.this.owned(p0);
               }

            })),
            this.ammoExempt()
         );
      }
   }

   private final List<Component> quoteLines(AircraftLoadoutScreen.Quote quote) {
      List var10000;
      if (quote.getPlan().getNet().isEmpty()) {
         var10000 = CollectionsKt.listOf(Component.literal("No ammunition change").withStyle(ChatFormatting.GRAY));
      } else if (quote.getExempt()) {
         var10000 = CollectionsKt.listOf(Component.literal("Creative supply: no ammunition cost").withStyle(ChatFormatting.AQUA));
      } else {
         List var2 = CollectionsKt.createListBuilder();
         int $i$a$_buildList_AircraftLoadoutScreen$quoteLines$1 = 0;
         Map var5 = quote.getPlan().getCharges();
         int $i$a$_takeIf_AircraftLoadoutScreen$quoteLines$1$1 = 0;
         Map var13 = !var5.isEmpty() ? var5 : null;
         if (var13 != null) {
            Map it = var13;
            $i$a$_takeIf_AircraftLoadoutScreen$quoteLines$1$1 = 0;
            MutableComponent var10001 = Component.literal(
                  "Cost: " + AircraftLoadoutCost.list(it, (Function1<? super String, String>)(new Function1<String, String>() {
                     public final String invoke(String p0) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        return AircraftLoadoutScreen.this.ammoName(p0);
                     }

                  }))
               )
               .withStyle(ChatFormatting.YELLOW);
            Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
            var2.add(var10001);
         }

         var5 = quote.getPlan().getRefunds();
         $i$a$_takeIf_AircraftLoadoutScreen$quoteLines$1$1 = 0;
         Map var14 = !var5.isEmpty() ? var5 : null;
         if (var14 != null) {
            Map it = var14;
            $i$a$_takeIf_AircraftLoadoutScreen$quoteLines$1$1 = 0;
            MutableComponent var15 = Component.literal(
                  "Refund: " + AircraftLoadoutCost.list(it, (Function1<? super String, String>)(new Function1<String, String>() {
                     public final String invoke(String p0) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        return AircraftLoadoutScreen.this.ammoName(p0);
                     }

                  }))
               )
               .withStyle(ChatFormatting.AQUA);
            Intrinsics.checkNotNullExpressionValue(var15, "withStyle(...)");
            var2.add(var15);
         }

         if (!quote.getMissing().isEmpty()) {
            MutableComponent var16 = Component.literal(
                  AircraftLoadoutCost.describe(quote.getMissing(), (Function1<? super String, String>)(new Function1<String, String>() {
                     public final String invoke(String p0) {
                        Intrinsics.checkNotNullParameter(p0, "p0");
                        return AircraftLoadoutScreen.this.ammoName(p0);
                     }

                  }))
               )
               .withStyle(ChatFormatting.RED);
            Intrinsics.checkNotNullExpressionValue(var16, "withStyle(...)");
            var2.add(var16);
         }

         var10000 = CollectionsKt.build(var2);
      }

      return var10000;
   }

   private final String quoteStatus(AircraftLoadoutScreen.Quote quote) {
      return quote.getPlan().getNet().isEmpty()
         ? "No ammunition change"
         : (
            quote.getExempt()
               ? "Creative supply: no ammunition cost"
               : (
                  !quote.getMissing().isEmpty()
                     ? AircraftLoadoutCost.describe(quote.getMissing(), (Function1<? super String, String>)(new Function1<String, String>() {
                        public final String invoke(String p0) {
                           Intrinsics.checkNotNullParameter(p0, "p0");
                           return AircraftLoadoutScreen.this.ammoName(p0);
                        }

                     }))
                     : AircraftLoadoutCost.summary(quote.getPlan().getNet(), (Function1<? super String, String>)(new Function1<String, String>() {
                        public final String invoke(String p0) {
                           Intrinsics.checkNotNullParameter(p0, "p0");
                           return AircraftLoadoutScreen.this.ammoName(p0);
                        }

                     }))
               )
         );
   }

   private final String stepRefusalReason(AircraftLoadoutZonePlanner.SliderStep step) {
      String q = (String)CollectionsKt.firstOrNull(this.state.loadoutErrors(step.getChoices(), step.getCounts()));
      if (q != null) {
         int $i$a$_let_AircraftLoadoutScreen$stepRefusalReason$1 = 0;
         return q;
      } else {
         AircraftLoadoutScreen.Quote qx = this.quote(step.getChoices(), step.getCounts());
         return !qx.getAffordable() ? this.quoteStatus(qx) : null;
      }
   }

   private final AircraftLoadoutZonePlanner.AffordableCap zoneSliderCap(AircraftLoadoutZonePlanner.SliderOption option) {
      return AircraftLoadoutZonePlanner.INSTANCE
         .findAffordableCap(
            option.getSteps(),
            (Function1<? super AircraftLoadoutZonePlanner.SliderStep, String>)(new Function1<AircraftLoadoutZonePlanner.SliderStep, String>() {
               public final String invoke(AircraftLoadoutZonePlanner.SliderStep p0) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return AircraftLoadoutScreen.this.stepRefusalReason(p0);
               }

            })
         );
   }

   private final String bayCountRefusal(AircraftMountView mount, AircraftStoreView store, int copies) {
      return AircraftLoadoutZonePlanner.INSTANCE.bayCountRefusalReason(this.state, mount, store, copies, (_a0, _a1) -> AircraftLoadoutScreen.bayCountRefusal$lambda$44(this, _a0, _a1));
   }

   private final AircraftLoadoutZonePlanner.AffordableCap baySliderCap(AircraftMountView mount, AircraftStoreView store, int maxCopies) {
      List ladder = CollectionsKt.toList((Iterable)(new IntRange(1, RangesKt.coerceAtLeast(maxCopies, 1))));
      return AircraftLoadoutZonePlanner.INSTANCE.findAffordableCap(ladder, _a0 -> AircraftLoadoutScreen.baySliderCap$lambda$45(this, mount, store, ((Number)_a0).intValue()));
   }

   private final void hover(int mx, int my, int x, int y, int w, int h, AircraftLoadoutScreen.Quote quote, String title) {
      if (quote != null && (x <= mx ? mx < x + w : false) && (y <= my ? my < y + h : false)) {
         this.hovered = CollectionsKt.plus(CollectionsKt.listOf(Component.literal(title)), this.quoteLines(quote));
         this.nextHoverStatus = this.quoteStatus(quote);
      }
   }

   private final void choose(AircraftMountView mount, AircraftStoreView store) {
      String next = this.notEditableReason();
      if (next != null) {
         int $i$a$_let_AircraftLoadoutScreen$choose$1 = 0;
         this.notify(next, true);
      } else {
         if (store == null) {
            var $this$any$iv = mount.getAllowed();
            int $i$f$any = 0;
            boolean var17;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var17 = false;
            } else {
               label78: {
                  for (Object element$iv : $this$any$iv) {
                     String it = (String)element$iv;
                     int $i$a$_any_AircraftLoadoutScreen$choose$2 = 0;
                     AircraftStoreView var10000 = this.state.getStores().get(it);
                     if (Intrinsics.areEqual(var10000 != null ? var10000.getCategory() : null, "GUN_TURRET")) {
                        var17 = true;
                        break label78;
                     }
                  }

                  var17 = false;
               }
            }

            if (var17) {
               this.notify("The turret always carries one of its fits", true);
               return;
            }
         }

         AircraftLoadoutZonePlanner.StationProposalResult res = AircraftLoadoutZonePlanner.planStationEdit$default(
            AircraftLoadoutZonePlanner.INSTANCE, this.state, mount, store, Screen.hasShiftDown(), null, 16, null
         );
         if (res instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned) {
            AircraftLoadoutZonePlanner.StationProposal var10 = ((AircraftLoadoutZonePlanner.StationProposalResult.Planned)res).getProposal();
            String var12 = (String)CollectionsKt.firstOrNull(this.state.loadoutErrors(var10.getChoices(), var10.getCounts()));
            if (var12 != null) {
               int $i$a$_let_AircraftLoadoutScreen$choose$3 = 0;
               this.notify(var12, true);
            } else {
               AircraftLoadoutScreen.Quote q = this.quote(var10.getChoices(), var10.getCounts());
               if (!q.getAffordable()) {
                  this.notify(this.quoteStatus(q), true);
               } else if (!Intrinsics.areEqual(var10.getChoices(), this.state.getSelections())
                  || !Intrinsics.areEqual(var10.getCounts(), this.state.getCounts())) {
                  if (submit$default(this, "APPLY", var10.getChoices(), var10.getCounts(), null, 8, null)) {
                     AircraftLoadoutZonePlanner.MirrorOutcome outcome = var10.getMirrorOutcome();
                     if (outcome instanceof AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced) {
                        this.notify("Fits this side only: " + ((AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced)outcome).getReason(), false);
                     }
                  }
               }
            }
         } else if (res instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused) {
            this.notify(((AircraftLoadoutZonePlanner.StationProposalResult.Refused)res).getReason(), true);
         } else {
            throw new NoWhenBranchMatchedException();
         }
      }
   }

   private final void applySliderStep(AircraftLoadoutZonePlanner.SliderStep step) {
      if (!Intrinsics.areEqual(step.getChoices(), this.state.getSelections()) || !Intrinsics.areEqual(step.getCounts(), this.state.getCounts())) {
         String q = this.notEditableReason();
         if (q != null) {
            int $i$a$_let_AircraftLoadoutScreen$applySliderStep$1 = 0;
            this.notify(q, true);
         } else {
            q = (String)CollectionsKt.firstOrNull(this.state.loadoutErrors(step.getChoices(), step.getCounts()));
            if (q != null) {
               int $i$a$_let_AircraftLoadoutScreen$applySliderStep$2 = 0;
               this.notify(q, true);
            } else {
               AircraftLoadoutScreen.Quote qx = this.quote(step.getChoices(), step.getCounts());
               if (!qx.getAffordable()) {
                  this.notify(this.quoteStatus(qx), true);
               } else {
                  submit$default(this, "APPLY", step.getChoices(), step.getCounts(), null, 8, null);
               }
            }
         }
      }
   }

   private final int selectionCount(AircraftMountView mount, AircraftStoreView store) {
      int var10000;
      if (!mount.getQuantitySelectable() && Intrinsics.areEqual(this.state.getSelections().get(mount.getId()), store.getId())) {
         Integer var4 = this.state.getCounts().get(mount.getId());
         if (var4 != null) {
            var10000 = var4;
         } else {
            var4 = store.getFixedRackCount();
            var10000 = var4 != null ? var4 : 1;
         }
      } else if (mount.getInternal()) {
         var10000 = 1;
      } else {
         Integer var3 = store.getFixedRackCount();
         var10000 = var3 != null ? var3 : 1;
      }

      return var10000;
   }

   private final void setBayCount(AircraftMountView mount, int targetCount) {
      if (mount.getInternal() && mount.getQuantitySelectable()) {
         AircraftStoreView var10000 = this.state.getStores().get(this.state.getSelections().get(mount.getId()));
         if (var10000 == null) {
            AircraftLoadoutScreen $this$setBayCount_u24lambda_u2451 = this;
            int $i$a$_run_AircraftLoadoutScreen$setBayCount$store$1 = 0;
            $this$setBayCount_u24lambda_u2451.notify("Select a store for " + mount.getName() + " first", true);
         } else {
            AircraftStoreView store = var10000;
            Integer var12 = this.state.getCounts().get(mount.getId());
            int current = var12 != null ? var12 : 1;
            if (targetCount != current) {
               String counts = this.notEditableReason();
               if (counts != null) {
                  int $i$a$_let_AircraftLoadoutScreen$setBayCount$1 = 0;
                  this.notify(counts, true);
               } else {
                  counts = this.bayCountRefusal(mount, store, targetCount);
                  if (counts != null) {
                     int $i$a$_let_AircraftLoadoutScreen$setBayCount$2 = 0;
                     this.notify(counts, true);
                  } else {
                     Map countsx = MapsKt.plus(this.state.getCounts(), TuplesKt.to(mount.getId(), targetCount));
                     submit$default(this, "APPLY", this.state.getSelections(), countsx, null, 8, null);
                  }
               }
            }
         }
      } else {
         this.notify(mount.getName() + " does not support quantity adjustments", true);
      }
   }

   private final void changeBayCount(AircraftMountView mount, int delta) {
      Integer var10002 = this.state.getCounts().get(mount.getId());
      this.setBayCount(mount, (var10002 != null ? var10002 : 1) + delta);
   }

   private final void savePrompt() {
      this.presetsOpen = false;
      this.selectedMount = null;
      this.activeZone = null;
      this.activeZoneDrag = null;
      this.activeBayDrag = null;
      this.publishHologramState();
      if (this.nameInput == null) {
         Sequence $this$first$iv = SequencesKt.generateSequence(1, AircraftLoadoutScreen::savePrompt$lambda$54);
         int $i$f$first = 0;

         for (Object element$iv : kotlin.sequences.SequencesKt.asIterable($this$first$iv)) {
            int it = ((Number)element$iv).intValue();
            int $i$a$_first_AircraftLoadoutScreen$savePrompt$next$2 = 0;
            if (!this.state.getPresets().containsKey(String.valueOf(it))) {
               int next = ((Number)element$iv).intValue();
               GuiEventListener var9 = this.addRenderableWidget((new EditBox(super.font, super.width / 2 - 80, 64, 160, 20, (Component)Component.literal("Preset name")))
               );
               var var10 = (EditBox & GuiEventListener)var9;
               boolean var11 = false;
               var10.setMaxLength(32);
               var10.setValue(String.valueOf(next));
               this.setFocused((GuiEventListener)var10);
               this.nameInput = (EditBox)var9;
               return;
            }
         }

         throw new NoSuchElementException("Sequence contains no element matching the predicate.");
      }
   }

   private final void saveNamed() {
      if (this.nameInput != null) {
         EditBox input = this.nameInput;
         String var10000 = input.getValue();
         Intrinsics.checkNotNullExpressionValue(var10000, "getValue(...)");
         String name = StringsKt.trim(var10000).toString();
         if (StringsKt.isBlank(name)) {
            this.notify("Type a preset name", true);
         } else {
            String var3 = this.notEditableReason();
            if (var3 != null) {
               int $i$a$_let_AircraftLoadoutScreen$saveNamed$1 = 0;
               this.notify(var3, true);
            } else {
               if (submit$default(this, "SAVE_PRESET", null, null, name, 6, null)) {
                  this.removeWidget((GuiEventListener)input);
                  this.nameInput = null;
               }
            }
         }
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.nameInput == null && AircraftArmamentKeys.OPEN.matches(keyCode, scanCode)) {
         this.onClose();
         return true;
      } else if (keyCode == 256) {
         if (this.nameInput != null) {
            EditBox var10001 = this.nameInput;
            Intrinsics.checkNotNull(this.nameInput);
            this.removeWidget((GuiEventListener)var10001);
            this.nameInput = null;
         } else if (this.presetsOpen) {
            this.presetsOpen = false;
         } else if (this.selectedMount != null) {
            this.selectedMount = null;
            this.activeBayDrag = null;
            this.cachedFitKey = null;
            this.publishHologramState();
         } else if (this.activeZone != null) {
            this.openZone(null);
         } else {
            this.onClose();
         }

         return true;
      } else if (this.nameInput == null || keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      } else {
         this.saveNamed();
         return true;
      }
   }

   private final boolean isInsideUiPanel(double x, double y) {
      var $this$any$iv = this.uiPanelBounds;
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         Iterator var7 = $this$any$iv.iterator();

         while (true) {
            if (!var7.hasNext()) {
               var10000 = false;
               break;
            }

            Object element$iv = var7.next();
            int[] b = (int[])element$iv;
            int $i$a$_any_AircraftLoadoutScreen$isInsideUiPanel$1 = 0;
            if (x >= b[0] && y >= b[1] && x < b[0] + b[2] && y < b[1] + b[3]) {
               var10000 = true;
               break;
            }
         }
      }

      return var10000;
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (this.notice != null) {
         AircraftLoadoutScreen.Notice it = this.notice;
         int $i$a$_takeIf_AircraftLoadoutScreen$mouseClicked$1 = 0;
         AircraftLoadoutScreen.Notice var10000 = it.getError() ? it : null;
         if (var10000 != null) {
            AircraftLoadoutScreen.Notice n = var10000;
            $i$a$_takeIf_AircraftLoadoutScreen$mouseClicked$1 = 0;
            if (this.screenTicks >= n.getExpiresAtTick()) {
               this.notice = null;
            } else {
               n.setClickedAfter(true);
            }
         }
      }

      if (button == 1) {
         this.orbitDragButton = button;
         return true;
      } else if (super.mouseClicked(x, y, button)) {
         return true;
      } else if (button != 0) {
         return false;
      } else {
         AircraftLoadoutScreen.BaySliderRegion var6 = this.baySliderRegion;
         if (var6 != null) {
            int $i$a$_takeIf_AircraftLoadoutScreen$mouseClicked$3 = 0;
            AircraftLoadoutScreen.BaySliderRegion $this$firstOrNull$iv = var6.contains(x, y) ? var6 : null;
            if ($this$firstOrNull$iv != null) {
               $i$a$_takeIf_AircraftLoadoutScreen$mouseClicked$3 = 0;
               String var47 = this.notEditableReason();
               if (var47 != null) {
                  String it = var47;
                  int $i$a$_let_AircraftLoadoutScreen$mouseClicked$4$1 = 0;
                  this.notify(it, true);
                  return true;
               }

               int requested = $this$firstOrNull$iv.copiesFor(x);
               AircraftLoadoutZonePlanner.AffordableCap cap = this.baySliderCap(
                  $this$firstOrNull$iv.getMount(), $this$firstOrNull$iv.getStore(), $this$firstOrNull$iv.getMaxCopies()
               );
               if (cap.getMaxIndex() < 0) {
                  String var50 = cap.getBlockedReason();
                  if (var50 == null) {
                     var50 = "Cannot adjust " + $this$firstOrNull$iv.getMount().getName();
                  }

                  this.notify(var50, true);
                  return true;
               }

               int maxAllowed = cap.getMaxIndex() + 1;
               int capped = RangesKt.coerceAtMost(requested, maxAllowed);
               if (requested > maxAllowed) {
                  var47 = this.bayCountRefusal($this$firstOrNull$iv.getMount(), $this$firstOrNull$iv.getStore(), requested);
                  if (var47 == null) {
                     var47 = cap.getBlockedReason();
                     if (var47 == null) {
                        var47 = "Limit reached on " + $this$firstOrNull$iv.getMount().getName();
                     }
                  }

                  String reason = var47;
                  this.notify(reason, true);
               }

               this.activeBayDrag = new AircraftLoadoutScreen.ActiveBayDrag(
                  $this$firstOrNull$iv.getMount(),
                  $this$firstOrNull$iv.getStore(),
                  $this$firstOrNull$iv.getMaxCopies(),
                  $this$firstOrNull$iv.getTrackX(),
                  $this$firstOrNull$iv.getTrackW(),
                  capped
               );
               this.publishHologramState();
               return true;
            }
         }

         Iterable $this$firstOrNull$iv = this.sliderRegions;
         int $i$f$firstOrNull = 0;
         Iterator var22 = $this$firstOrNull$iv.iterator();

         Object var43;
         while (true) {
            if (var22.hasNext()) {
               Object element$iv = var22.next();
               AircraftLoadoutScreen.SliderRegion it = (AircraftLoadoutScreen.SliderRegion)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutScreen$mouseClicked$5 = 0;
               if (!it.contains(x, y)) {
                  continue;
               }

               var43 = element$iv;
               break;
            }

            var43 = null;
            break;
         }

         AircraftLoadoutScreen.SliderRegion var16 = (AircraftLoadoutScreen.SliderRegion)var43;
         if (var16 != null) {
            int $i$a$_let_AircraftLoadoutScreen$mouseClicked$6 = 0;
            var43 = this.notEditableReason();
            if (var43 != null) {
               String it = (String)var43;
               int $i$a$_let_AircraftLoadoutScreen$mouseClicked$6$1 = 0;
               this.notify(it, true);
               return true;
            } else if (!var16.getOption().getCanAdjust()) {
               String var49 = var16.getOption().getBlockedReason();
               if (var49 == null) {
                  var49 = "Cannot adjust " + var16.getOption().getStore().getName();
               }

               this.notify(var49, true);
               return true;
            } else {
               int requestedIdx = var16.stepIndexFor(x);
               AircraftLoadoutZonePlanner.AffordableCap capx = this.zoneSliderCap(var16.getOption());
               if (capx.getMaxIndex() < 0) {
                  String var10001 = capx.getBlockedReason();
                  if (var10001 == null) {
                     var10001 = "Cannot change " + var16.getOption().getStore().getName();
                  }

                  this.notify(var10001, true);
                  return true;
               } else {
                  int cappedIdx = RangesKt.coerceAtMost(requestedIdx, capx.getMaxIndex());
                  if (requestedIdx > capx.getMaxIndex()) {
                     var43 = this.stepRefusalReason(var16.getOption().getSteps().get(requestedIdx));
                     if (var43 == null) {
                        var43 = capx.getBlockedReason();
                        if (var43 == null) {
                           var43 = "Cannot fit that many " + var16.getOption().getStore().getName();
                        }
                     }

                     String reason = (String)var43;
                     this.notify(reason, true);
                  }

                  this.activeZoneDrag = new AircraftLoadoutScreen.ActiveZoneDrag(
                     var16.getStoreId(), var16.getOption(), var16.getTrackX(), var16.getTrackW(), cappedIdx
                  );
                  this.publishHologramState();
                  return true;
               }
            }
         } else {
            $this$firstOrNull$iv = CollectionsKt.asReversedMutable(this.hits);
            $i$f$firstOrNull = 0;
            var22 = $this$firstOrNull$iv.iterator();

            while (true) {
               if (var22.hasNext()) {
                  Object element$iv = var22.next();
                  AircraftLoadoutScreen.Hit it = (AircraftLoadoutScreen.Hit)element$iv;
                  int $i$a$_firstOrNull_AircraftLoadoutScreen$mouseClicked$7 = 0;
                  if (!it.contains(x, y)) {
                     continue;
                  }

                  var43 = element$iv;
                  break;
               }

               var43 = null;
               break;
            }

            AircraftLoadoutScreen.Hit var17 = (AircraftLoadoutScreen.Hit)var43;
            if (var17 != null) {
               int $i$a$_let_AircraftLoadoutScreen$mouseClicked$8 = 0;
               var17.getAction().invoke();
               return true;
            } else if (!this.isInsideUiPanel(x, y)) {
               this.orbitDragButton = button;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (this.orbitDragButton != null && this.orbitDragButton == button) {
         this.orbitDragButton = null;
         return true;
      } else {
         if (button == 0) {
            AircraftLoadoutScreen.ActiveZoneDrag var6 = this.activeZoneDrag;
            if (var6 != null) {
               int $i$a$_let_AircraftLoadoutScreen$mouseReleased$1 = 0;
               this.activeZoneDrag = null;
               AircraftLoadoutZonePlanner.SliderStep chosenStep = var6.getOption()
                  .getSteps()
                  .get(RangesKt.coerceIn(var6.getStepIndex(), 0, CollectionsKt.getLastIndex(var6.getOption().getSteps())));
               if (!Intrinsics.areEqual(chosenStep.getChoices(), this.state.getSelections())
                  || !Intrinsics.areEqual(chosenStep.getCounts(), this.state.getCounts())) {
                  this.applySliderStep(chosenStep);
               }

               this.publishHologramState();
               return true;
            }

            AircraftLoadoutScreen.ActiveBayDrag var10 = this.activeBayDrag;
            if (var10 != null) {
               int $i$a$_let_AircraftLoadoutScreen$mouseReleased$2 = 0;
               this.activeBayDrag = null;
               int var10000 = var10.getCopies();
               Integer var10001 = this.state.getCounts().get(var10.getMount().getId());
               if (var10001 == null) {
                  var10001 = 1;
               }

               if (!(var10001 instanceof Integer) || var10000 != var10001.intValue()) {
                  this.setBayCount(var10.getMount(), var10.getCopies());
               }

               this.publishHologramState();
               return true;
            }
         }

         return super.mouseReleased(x, y, button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (button == 0) {
         AircraftLoadoutScreen.ActiveZoneDrag defaultYaw = this.activeZoneDrag;
         if (defaultYaw != null) {
            int $i$a$_let_AircraftLoadoutScreen$mouseDragged$1 = 0;
            double frac = RangesKt.coerceIn((x - defaultYaw.getTrackX()) / RangesKt.coerceAtLeast(defaultYaw.getTrackW(), 1), 0.0, 1.0);
            int requestedIdx = RangesKt.coerceIn(
               MathKt.roundToInt(frac * (defaultYaw.getOption().getSteps().size() - 1)), 0, CollectionsKt.getLastIndex(defaultYaw.getOption().getSteps())
            );
            AircraftLoadoutZonePlanner.AffordableCap cap = this.zoneSliderCap(defaultYaw.getOption());
            if (cap.getMaxIndex() < 0) {
               String var31 = cap.getBlockedReason();
               if (var31 == null) {
                  var31 = "Cannot change " + defaultYaw.getOption().getStore().getName();
               }

               this.notify(var31, true);
               return true;
            }

            int nextIdx = RangesKt.coerceAtMost(requestedIdx, cap.getMaxIndex());
            if (requestedIdx > cap.getMaxIndex()) {
               String var30 = this.stepRefusalReason(defaultYaw.getOption().getSteps().get(requestedIdx));
               if (var30 == null) {
                  var30 = cap.getBlockedReason();
                  if (var30 == null) {
                     var30 = "Cannot fit that many " + defaultYaw.getOption().getStore().getName();
                  }
               }

               String reason = var30;
               this.notify(reason, true);
            }

            if (nextIdx != defaultYaw.getStepIndex()) {
               defaultYaw.setStepIndex(nextIdx);
               this.publishHologramState();
            }

            return true;
         }

         AircraftLoadoutScreen.ActiveBayDrag var21 = this.activeBayDrag;
         if (var21 != null) {
            int $i$a$_let_AircraftLoadoutScreen$mouseDragged$2 = 0;
            double fracx = RangesKt.coerceIn((x - var21.getTrackX()) / RangesKt.coerceAtLeast(var21.getTrackW(), 1), 0.0, 1.0);
            int requestedCopies = RangesKt.coerceIn(1 + MathKt.roundToInt(fracx * (var21.getMaxCopies() - 1)), 1, var21.getMaxCopies());
            AircraftLoadoutZonePlanner.AffordableCap capx = this.baySliderCap(var21.getMount(), var21.getStore(), var21.getMaxCopies());
            if (capx.getMaxIndex() < 0) {
               String var10001 = capx.getBlockedReason();
               if (var10001 == null) {
                  var10001 = "Cannot adjust " + var21.getMount().getName();
               }

               this.notify(var10001, true);
               return true;
            }

            int maxAllowed = capx.getMaxIndex() + 1;
            int nextCopies = RangesKt.coerceAtMost(requestedCopies, maxAllowed);
            if (requestedCopies > maxAllowed) {
               String var29 = this.bayCountRefusal(var21.getMount(), var21.getStore(), requestedCopies);
               if (var29 == null) {
                  var29 = capx.getBlockedReason();
                  if (var29 == null) {
                     var29 = "Limit reached on " + var21.getMount().getName();
                  }
               }

               String reason = var29;
               this.notify(reason, true);
            }

            if (nextCopies != var21.getCopies()) {
               var21.setCopies(nextCopies);
               this.publishHologramState();
            }

            return true;
         }
      }

      if (this.orbitDragButton != null && this.orbitDragButton == button) {
         float defaultYawx = this.isBombBayModeActive() ? 42.0F : AircraftLoadoutFraming.INSTANCE.viewYawOffset(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT);
         AircraftLoadoutScreen.Orbit var10000 = this.orbit;
         if (this.orbit == null) {
            var10000 = new AircraftLoadoutScreen.Orbit(defaultYawx, this.cachedFit != null ? this.cachedFit.getPitch() : 12.0F);
         }

         AircraftLoadoutScreen.Orbit from = var10000;
         this.orbit = new AircraftLoadoutScreen.Orbit(
            Mth.wrapDegrees(from.getYawOffset() + (float)dx * 0.5F), RangesKt.coerceIn(from.getPitch() + (float)dy * 0.5F, -60.0F, 85.0F)
         );
         return true;
      } else {
         return super.mouseDragged(x, y, button, dx, dy);
      }
   }

   public boolean mouseScrolled(double x, double y, double delta) {
      int[] bounds = this.zoneListBounds;
      if (bounds != null && x >= bounds[0] && x < bounds[0] + bounds[2] && y >= bounds[1] && y < bounds[1] + bounds[3]) {
         int step = delta > 0.0 ? -1 : 1;
         this.zoneScroll = RangesKt.coerceIn(this.zoneScroll + step, 0, bounds[4]);
         return true;
      } else if (!this.isInsideUiPanel(x, y) && delta != 0.0) {
         this.orbitZoom = RangesKt.coerceIn(this.orbitZoom * (delta > 0.0 ? 0.9 : 1.11), 0.45, 1.65);
         this.cachedFitKey = null;
         return true;
      } else {
         return super.mouseScrolled(x, y, delta);
      }
   }

   public void tick() {
      int vehicle = this.screenTicks++;
      if (this.notice != null) {
         AircraftLoadoutScreen.Notice n = this.notice;
         int $i$a$_let_AircraftLoadoutScreen$tick$1 = 0;
         if (this.screenTicks >= n.getExpiresAtTick() && (!n.getError() || n.getClickedAfter())) {
            this.notice = null;
         }
      }

      LocalPlayer var10000 = Minecraft.getInstance().player;
      Entity var2 = var10000 != null ? var10000.getVehicle() : null;
      VehicleEntity vehiclex = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
      if (vehiclex == null || !Intrinsics.areEqual(vehiclex.getUUID(), this.state.getVehicle()) || vehiclex.isRemoved() || vehiclex.isWreck()) {
         this.onClose();
      } else if (AircraftLoadoutAccess.inMotion(vehiclex)) {
         var10000 = Minecraft.getInstance().player;
         if (var10000 != null) {
            var10000.displayClientMessage((Component)Component.literal("Pylon menu inaccessible while vehicle is in motion"), true);
         }

         this.onClose();
      } else {
         if (this.pending) {
            int var6 = this.pendingTicks++;
            if (this.pendingTicks == 100) {
               AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "OPEN", null, 2, null);
               this.notify("No answer from the server yet, asking again", false);
            } else if (this.pendingTicks >= 200) {
               this.pending = false;
               this.pendingTicks = 0;
               this.pendingPreviewSelections = null;
               this.pendingPreviewCounts = null;
               this.publishHologramState();
               this.notify("The server did not answer. The change may not have been applied.", true);
            }
         }

         if (this.nameInput != null) {
            this.nameInput.tick();
         }
      }
   }

   private final Item resolveItem(ResourceLocation id) {
      Item var10000 = (Item)ForgeRegistries.ITEMS.getValue(id);
      if (var10000 != null) {
         Item var2 = var10000;
         int $i$a$_takeIf_AircraftLoadoutScreen$resolveItem$1 = 0;
         var10000 = !Intrinsics.areEqual(var2, Items.AIR) ? var2 : null;
         if (var10000 != null) {
            return var10000;
         }
      }

      return Items.PAPER;
   }

   private final void button(
      GuiGraphics g,
      String text,
      int x,
      int y,
      int w,
      int mx,
      int my,
      boolean enabled,
      int textColor,
      int h,
      Function0<Unit> disabledAction,
      Function0<Unit> action
   ) {
      boolean over = (x <= mx ? mx < x + w : false) && (y <= my ? my < y + h : false);
      g.fill(x, y, x + w, y + h, over && enabled ? -582590866 : -870899413);
      g.drawCenteredString(
         super.font, super.font.plainSubstrByWidth(text, w - 4), x + w / 2, y + (h - super.font.lineHeight + 1) / 2, enabled ? textColor : -8945269
      );
      if (enabled) {
         this.hits.add(new AircraftLoadoutScreen.Hit(x, y, w, h, action));
      } else if (disabledAction != null) {
         this.hits.add(new AircraftLoadoutScreen.Hit(x, y, w, h, disabledAction));
      }
   }

   // $VF: synthetic method
   static void button$default(
      AircraftLoadoutScreen var0,
      GuiGraphics var1,
      String var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      boolean var8,
      int var9,
      int var10,
      Function0 var11,
      Function0 var12,
      int var13,
      Object var14
   ) {
      if ((var13 & 128) != 0) {
         var8 = true;
      }

      if ((var13 & 256) != 0) {
         var9 = BUTTON_TEXT;
      }

      if ((var13 & 512) != 0) {
         var10 = 20;
      }

      if ((var13 & 1024) != 0) {
         var11 = null;
      }

      var0.button(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
   }

   private final void zonePillButton(
      GuiGraphics g, AircraftLoadoutZonePlanner.LoadoutZone zone, int x, int y, int w, int mx, int my, boolean hasMounts, int loadedCount
   ) {
      boolean active = this.activeZone == zone && this.selectedMount == null && !this.presetsOpen && this.nameInput == null;
      boolean over = (x <= mx ? mx < x + w : false) && (y <= my ? my < y + 20 : false);
      int accent = zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? BOMB_BAY_CYAN : ZONE_AMBER;
      int bg = !hasMounts
         ? -2012145632
         : (
            active
               ? (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -435144156 : -432197092)
               : (
                  over
                     ? (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -585678294 : -583909555)
                     : (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -871486948 : -870899413)
               )
         );
      int border = !hasMounts
         ? 1429422421
         : (active ? accent : (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -1155349154 : (over ? -863000646 : -2008786838)));
      g.fill(x, y, x + w, y + 20, border);
      g.fill(x + 1, y + 1, x + w - 1, y + 19, bg);
      if (active) {
         g.fill(x + 1, y + 17, x + w - 1, y + 19, accent);
      }

      String label = hasMounts && loadedCount > 0 ? zone.getLabel() + " (" + loadedCount + ")" : zone.getLabel();
      int textColor = !hasMounts
         ? -10063750
         : (
            active
               ? (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? BOMB_BAY_CYAN_BRIGHT : -7000)
               : (zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -4458544 : BUTTON_TEXT)
         );
      g.drawCenteredString(super.font, super.font.plainSubstrByWidth(label, w - 6), x + w / 2, y + (20 - super.font.lineHeight + 1) / 2, textColor);
      if (hasMounts) {
         this.hits.add(new AircraftLoadoutScreen.Hit(x, y, w, 20, () -> AircraftLoadoutScreen.zonePillButton$lambda$75(this, zone)));
         if (over) {
            String hint = switch (zone) {
               case BOMB_BAY -> "Open internal Bomb Bay munition sliders + live 3D hologram";
               case WINGS -> "Open Wing pylon munition sliders (loads symmetrically)";
               case FUSELAGE -> "Open Fuselage & centerline munition sliders";
               default -> throw new NoWhenBranchMatchedException();
            };
            this.nextHoverStatus = hint;
         }
      } else {
         this.hits.add(new AircraftLoadoutScreen.Hit(x, y, w, 20, () -> AircraftLoadoutScreen.zonePillButton$lambda$76(this, zone)));
         if (over) {
            MutableComponent[] var18 = new MutableComponent[]{Component.literal(zone.getLabel() + " unavailable").withStyle(ChatFormatting.YELLOW), null};
            String var10003 = this.state.getDefinition().getName();
            String var10004 = zone.getLabel().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(var10004, "toLowerCase(...)");
            var18[1] = Component.literal(var10003 + " has no " + var10004 + " stations.").withStyle(ChatFormatting.GRAY);
            this.hovered = CollectionsKt.listOf(var18);
         }
      }
   }

   private final void drawBorderedBox(GuiGraphics g, int x, int y, int w, int h, int fill, int border) {
      g.fill(x, y, x + w, y + h, border);
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
   }

   private final void inventoryPanel(GuiGraphics g, int x, int y, int w, int h) {
      g.fill(x, y, x + w, y + h, -13158601);
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -11184811);
      g.fill(x + 1, y + 1, x + w - 2, y + h - 2, -1);
      g.fill(x + 3, y + 3, x + w - 3, y + h - 3, -3750202);
   }

   private final void inventorySlot(GuiGraphics g, int x, int y, boolean selected) {
      g.fill(x, y, x + 18, y + 18, -1);
      g.fill(x, y, x + 17, y + 17, -13158601);
      g.fill(x + 1, y + 1, x + 17, y + 17, selected ? -5728156 : -7631989);
   }

   private final void drawSlotOutline(GuiGraphics g, int x, int y, int size, int color) {
      g.fill(RenderType.guiOverlay(), x, y, x + size, y + 1, color);
      g.fill(RenderType.guiOverlay(), x, y + size - 1, x + size, y + size, color);
      g.fill(RenderType.guiOverlay(), x, y, x + 1, y + size, color);
      g.fill(RenderType.guiOverlay(), x + size - 1, y, x + size, y + size, color);
   }

   private final void renderHotbar(GuiGraphics g, AircraftLoadoutHotbar.BarLayout bar, int mx, int my) {
      this.inventoryPanel(g, bar.getX(), bar.getY(), bar.getWidth(), bar.getHeight());
      Integer var10000 = bar.getDividerX();
      if (var10000 != null) {
         int dx = var10000.intValue();
         int $i$a$_let_AircraftLoadoutScreen$renderHotbar$1 = 0;
         g.fill(dx, bar.getY() + 4, dx + 1, bar.getY() + bar.getHeight() - 4, -11184811);
         g.fill(dx + 1, bar.getY() + 4, dx + 2, bar.getY() + bar.getHeight() - 4, -1);
      }

      var10000 = bar.getPrevArrowX();
      if (var10000 != null) {
         int px = var10000.intValue();
         int $i$a$_let_AircraftLoadoutScreen$renderHotbar$2 = 0;
         button$default(
            this,
            g,
            "<",
            px,
            bar.getY() + 2,
            14,
            mx,
            my,
            bar.getPage() > 0,
            0,
            bar.getHeight() - 4,
            null,
            () -> AircraftLoadoutScreen.renderHotbar$lambda$79$lambda$78(this, bar),
            1280,
            null
         );
      }

      var10000 = bar.getNextArrowX();
      if (var10000 != null) {
         int nx = var10000.intValue();
         int $i$a$_let_AircraftLoadoutScreen$renderHotbar$3 = 0;
         button$default(
            this,
            g,
            ">",
            nx,
            bar.getY() + 2,
            14,
            mx,
            my,
            bar.getPage() + 1 < bar.getPageCount(),
            0,
            bar.getHeight() - 4,
            null,
            () -> AircraftLoadoutScreen.renderHotbar$lambda$81$lambda$80(this, bar),
            1280,
            null
         );
      }

      for (AircraftLoadoutHotbar.PositionedSlot placed : bar.getSlots()) {
         boolean var28 = false;
         boolean inActiveZone;
         AircraftLoadoutHotbar.Slot slot;
         boolean isSelected;
         label135: {
            slot = placed.getSlot();
            isSelected = Intrinsics.areEqual(this.selectedMount, slot.getMount().getId());
            inActiveZone = this.activeZone != null && AircraftLoadoutZonePlanner.INSTANCE.zoneOf(slot.getMount()) == this.activeZone;
            int title = placed.getX();
            if (mx < placed.getX() + placed.getSize() ? title <= mx : false) {
               title = placed.getY();
               if (my < placed.getY() + placed.getSize() ? title <= my : false) {
                  var28 = true;
                  break label135;
               }
            }

            var28 = false;
         }

         boolean over = var28;
         this.inventorySlot(g, placed.getX(), placed.getY(), isSelected);
         if (slot.getStore() != null && slot.getIconItem() != null) {
            ItemStack stack = new ItemStack((ItemLike)this.resolveItem(slot.getIconItem()));
            g.renderItem(stack, placed.getX() + 1, placed.getY() + 1);
            g.renderItemDecorations(super.font, stack, placed.getX() + 1, placed.getY() + 1, slot.getBadgeText());
         } else {
            String label = slot.getStation().getBadgeLabel();
            g.drawString(
               super.font,
               label,
               placed.getX() + (placed.getSize() - super.font.width(label)) / 2,
               placed.getY() + (placed.getSize() - super.font.lineHeight) / 2 + 1,
               -11250604,
               false
            );
         }

         if (isSelected) {
            this.drawSlotOutline(g, placed.getX(), placed.getY(), placed.getSize(), -10133);
            this.drawSlotOutline(g, placed.getX() + 1, placed.getY() + 1, placed.getSize() - 2, -1426063361);
         } else if (inActiveZone) {
            int tint = this.activeZone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY ? -1153909256 : -1998408083;
            this.drawSlotOutline(g, placed.getX(), placed.getY(), placed.getSize(), tint);
         }

         if (over) {
            g.fill(
               RenderType.guiOverlay(),
               placed.getX() + 1,
               placed.getY() + 1,
               placed.getX() + placed.getSize() - 1,
               placed.getY() + placed.getSize() - 1,
               1627389951
            );
            String title = slot.getStation().getInternal()
               ? slot.getMount().getName() + " · Internal Bay"
               : "Station #" + slot.getStation().getNumber() + " · " + slot.getMount().getName();
            ArrayList lines = new ArrayList();
            lines.add(Component.literal(title));
            if (slot.getStore() == null) {
               lines.add(Component.literal("Empty").withStyle(ChatFormatting.GRAY));
            } else {
               lines.add(Component.literal(AircraftLoadoutHotbar.INSTANCE.summaryLine(slot)).withStyle(ChatFormatting.GREEN));
               String massLine = slot.getMount().getPositions().size() == 2 && !slot.getStore().getOneSided()
                  ? MathKt.roundToInt(slot.getMassKg()) + " kg per pylon · " + MathKt.roundToInt(slot.getMassKg() * 2) + " kg pair"
                  : MathKt.roundToInt(slot.getMassKg()) + " kg";
               lines.add(Component.literal(massLine).withStyle(ChatFormatting.AQUA));
               if (Intrinsics.areEqual(slot.getStore().getCategory(), "GUN_POD")) {
                  var10000 = slot.getStore().getCapacity();
                  if ((var10000 != null ? var10000 : 0) > 1) {
                     lines.add(Component.literal(slot.getStore().getCapacity() + " rounds · reloads from aircraft inventory").withStyle(ChatFormatting.GRAY));
                  }
               }

               var10000 = this.state.getFired().get(slot.getMount().getId());
               int expended = var10000 != null ? var10000 : 0;
               if (expended > 0) {
                  lines.add(Component.literal(expended + " expended · refits full on edit").withStyle(ChatFormatting.YELLOW));
               }
            }

            lines.add(
               Component.literal(
                     slot.getSupportsSingleWingShift() ? "Click to edit this pylon · Shift+Click: single wing" : "Click to edit this station individually"
                  )
                  .withStyle(ChatFormatting.DARK_GRAY)
            );
            this.hovered = lines;
            this.nextHoverStatus = slot.getStation().getInternal()
               ? slot.getMount().getName() + ": " + AircraftLoadoutHotbar.INSTANCE.summaryLine(slot)
               : "Station #" + slot.getStation().getNumber() + ": " + AircraftLoadoutHotbar.INSTANCE.summaryLine(slot);
         }

         this.hits
            .add(new AircraftLoadoutScreen.Hit(placed.getX(), placed.getY(), placed.getSize(), placed.getSize(), () -> AircraftLoadoutScreen.renderHotbar$lambda$82(this, slot)));
      }
   }

   private final int renderZoneDrawer(GuiGraphics g, AircraftLoadoutZonePlanner.LoadoutZone zone, AircraftLoadoutHotbar.BarLayout barLayout, int mx, int my) {
      boolean isBay = zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY;
      int accent = isBay ? BOMB_BAY_CYAN : ZONE_AMBER;
      int drawerX = 8;
      int drawerY = 54;
      int drawerW = RangesKt.coerceAtMost(Math.min(246, Math.max(188, (int)(super.width * 0.44))), super.width - 16);
      int drawerMaxBottom = barLayout != null ? barLayout.getY() - 6 : super.height - 18;
      int drawerH = RangesKt.coerceAtLeast(drawerMaxBottom - drawerY, 120);
      Collection cy = this.uiPanelBounds;
      int[] zoneMounts = new int[]{drawerX, drawerY, drawerW, drawerH};
      cy.add(zoneMounts);
      this.drawBorderedBox(g, drawerX, drawerY, drawerW, drawerH, -502393311, isBay ? -870136482 : -1148554680);
      int cyx = drawerY + 1;
      g.fill(drawerX + 1, cyx, drawerX + drawerW - 1, cyx + 21, isBay ? -871550178 : -870636496);
      List zoneMountsx = AircraftLoadoutZonePlanner.INSTANCE.mountsInZone(this.state.getDefinition(), zone);
      int zoneMass = MathKt.roundToInt(AircraftLoadoutZonePlanner.INSTANCE.zoneMassKg(this.state, zone));
      String var10000;
      if (isBay) {
         var10000 = zoneMountsx.size() == 1 ? "bay" : "bays";
      } else {
         Iterable headerTitle = zoneMountsx;
         int clearRes = 0;

         for (Object clearRefused : headerTitle) {
            AircraftMountView clearQuote = (AircraftMountView)clearRefused;
            int $i$a$_sumOfInt_AircraftLoadoutScreen$renderZoneDrawer$unitWord$posCount$1 = 0;
            int var64 = clearQuote.getPositions().size();
            clearRes += var64;
         }

         var10000 = clearRes == 1 ? "station" : "stations";
      }

      String unitWord = var10000;
      int var157;
      if (isBay) {
         var157 = zoneMountsx.size();
      } else {
         Iterable var72 = zoneMountsx;
         int var74 = 0;

         for (Object var78 : var72) {
            AircraftMountView var80 = (AircraftMountView)var78;
            int $i$a$_sumOfInt_AircraftLoadoutScreen$renderZoneDrawer$countDisplay$1 = 0;
            int var155 = var80.getPositions().size();
            var74 += var155;
         }

         var157 = var74;
      }

      int countDisplay = var157;
      String headerTitle = zone.getLabel();
      g.drawString(super.font, headerTitle, drawerX + 7, cyx + 6, isBay ? BOMB_BAY_CYAN_BRIGHT : ZONE_AMBER, true);
      AircraftLoadoutZonePlanner.ClearZoneResult clearRes = AircraftLoadoutZonePlanner.planClearZone$default(
         AircraftLoadoutZonePlanner.INSTANCE, this.state, zone, null, 4, null
      );
      AircraftLoadoutZonePlanner.ClearZoneResult.Planned clearPlanned = clearRes instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Planned
         ? (AircraftLoadoutZonePlanner.ClearZoneResult.Planned)clearRes
         : null;
      AircraftLoadoutZonePlanner.ClearZoneResult.Refused clearRefused = clearRes instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Refused
         ? (AircraftLoadoutZonePlanner.ClearZoneResult.Refused)clearRes
         : null;
      AircraftLoadoutScreen.Quote var158;
      if (clearPlanned != null) {
         int $i$a$_let_AircraftLoadoutScreen$renderZoneDrawer$clearQuote$1 = 0;
         var158 = this.quote(clearPlanned.getChoices(), clearPlanned.getCounts());
      } else {
         var158 = null;
      }

      AircraftLoadoutScreen.Quote clearQuote = var158;
      List var159 = clearPlanned != null ? clearPlanned.getOutsideChanges() : null;
      if (var159 == null) {
         var159 = CollectionsKt.emptyList();
      }

      List outside = var159;
      String clearLabel = !outside.isEmpty() ? "Clear +" + outside.size() : "Clear";
      String subtitle = countDisplay + " " + unitWord + " · " + zoneMass + " kg";
      int closeW = 16;
      int clearW = Math.max(36, super.font.width(clearLabel) + 8);
      int closeX = drawerX + drawerW - closeW - 4;
      int clearX = closeX - clearW - 3;
      int subX = drawerX + 11 + super.font.width(headerTitle);
      int subAvail = clearX - subX - 4;
      if (subAvail > 24) {
         g.drawString(super.font, super.font.plainSubstrByWidth(subtitle, subAvail), subX, cyx + 6, -6310968, false);
      }

      boolean canClear = this.editable() && clearPlanned != null && (clearQuote != null ? clearQuote.getAffordable() : false);
      button$default(
         this,
         g,
         clearLabel,
         clearX,
         cyx + 3,
         clearW,
         mx,
         my,
         canClear,
         0,
         15,
         () -> AircraftLoadoutScreen.renderZoneDrawer$lambda$88(this, clearRes, zone, clearQuote),
         () -> AircraftLoadoutScreen.renderZoneDrawer$lambda$90(clearPlanned, this, outside),
         256,
         null
      );
      if (clearX <= mx ? mx < clearX + clearW : false) {
         int allOptions = cyx + 3;
         if (my < cyx + 18 ? allOptions <= my : false) {
            if (clearPlanned != null && clearQuote != null) {
               Collection var10001 = CollectionsKt.listOf(Component.literal("Clear all " + zone.getLabel() + " munitions"));
               Iterable var86 = outside;
               Collection var156 = var10001;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var86, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : var86) {
                  AircraftLoadoutZonePlanner.OutsideChange presentSubTabs = (AircraftLoadoutZonePlanner.OutsideChange)item$iv$iv;
                  int $i$a$_map_AircraftLoadoutScreen$renderZoneDrawer$3 = 0;
                  destination$iv$iv.add(Component.literal(presentSubTabs.describe()).withStyle(ChatFormatting.AQUA));
               }

               List var65 = (List)destination$iv$iv;
               this.hovered = CollectionsKt.plus(CollectionsKt.plus(var156, var65), this.quoteLines(clearQuote));
               this.nextHoverStatus = this.quoteStatus(clearQuote);
            } else if (clearRefused != null) {
               MutableComponent[] var85 = new MutableComponent[]{
                  Component.literal("Cannot clear " + zone.getLabel()).withStyle(ChatFormatting.RED),
                  Component.literal(clearRefused.getReason()).withStyle(ChatFormatting.RED)
               };
               this.hovered = CollectionsKt.listOf(var85);
               this.nextHoverStatus = clearRefused.getReason();
            } else {
               this.hovered = CollectionsKt.listOf(Component.literal(zone.getLabel() + " already empty").withStyle(ChatFormatting.GRAY));
            }
         }
      }

      button$default(this, g, "×", closeX, cyx + 3, closeW, mx, my, true, 0, 15, null, () -> AircraftLoadoutScreen.renderZoneDrawer$lambda$92(this), 1280, null);
      int var67 = cyx + 22;
      if (isBay) {
         g.fill(drawerX + 1, var67, drawerX + drawerW - 1, var67 + 13, -1727386085);
         g.drawString(
            super.font,
            super.font.plainSubstrByWidth("● Green X-Ray Bomb Bay · Drag aircraft · Scroll zoom", drawerW - 12),
            drawerX + 6,
            var67 + 3,
            -7934036,
            false
         );
         var67 += 14;
      }

      List allOptions = this.zoneOptions(zone);
      Iterable $this$map$iv = allOptions;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftLoadoutZonePlanner.SliderOption filtered = (AircraftLoadoutZonePlanner.SliderOption)item$iv$iv;
         int $i$a$_map_AircraftLoadoutScreen$renderZoneDrawer$allStores$1 = 0;
         destination$iv$iv.add(filtered.getStore());
      }

      List allStores = (List)destination$iv$iv;
      Iterable $this$firstOrNull$iv = allOptions;
      int $i$f$firstOrNull = 0;
      Iterator var99 = $this$firstOrNull$iv.iterator();
      AircraftLoadoutZonePlanner.SliderOption _optFound;

      while (true) {
         if (var99.hasNext()) {
            Object element$iv = var99.next();
            AircraftLoadoutZonePlanner.SliderOption it = (AircraftLoadoutZonePlanner.SliderOption)element$iv;
            int $i$a$_firstOrNull_AircraftLoadoutScreen$renderZoneDrawer$loadedStore$1 = 0;
            if (it.getCurrentTotal() <= 0) {
               continue;
            }

            _optFound = (AircraftLoadoutZonePlanner.SliderOption)element$iv;
            break;
         }
         _optFound = null;
         break;
      }
      AircraftStoreView loadedStore = _optFound != null ? _optFound.getStore() : null;
      AircraftLoadoutTab shownTab = AircraftLoadoutTab.Companion.choose(allStores, this.zoneTab, loadedStore);
      List presentTabs = AircraftLoadoutTab.Companion.present(allStores);
      if (!presentTabs.isEmpty()) {
         int var68 = var67 + 3;
         int tx = drawerX + 6;
         $i$f$mapTo = drawerX + drawerW - 6;

         for (AircraftLoadoutTab t : (java.lang.Iterable<AircraftLoadoutTab>)(presentTabs)) {
            int tw = super.font.width(t.getLabel()) + 10;
            if (tx + tw > $i$f$mapTo && tx > drawerX + 6) {
               var68 += 16;
               tx = drawerX + 6;
            }

            boolean active = t == shownTab;
            boolean over = (tx <= mx ? mx < tx + tw : false) && (var68 <= my ? my < var68 + 14 : false);
            int tabBg = active ? (isBay ? -300400037 : -298044896) : (over ? -584632249 : -1156177877);
            g.fill(tx, var68, tx + tw, var68 + 14, tabBg);
            if (active) {
               g.fill(tx, var68 + 14 - 2, tx + tw, var68 + 14, accent);
            }

            g.drawCenteredString(super.font, t.getLabel(), tx + tw / 2, var68 + 3, active ? -1 : -4667692);
            if (!active) {
               this.hits.add(new AircraftLoadoutScreen.Hit(tx, var68, tw, 14, () -> AircraftLoadoutScreen.renderZoneDrawer$lambda$95(this, t)));
            }

            tx += tw + 2;
         }

         var67 = var68 + 17;
      }

      Iterable $this$filter$iv = allOptions;
      int $i$f$filter = 0;
      var destination$iv$ivx = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftLoadoutZonePlanner.SliderOption it = (AircraftLoadoutZonePlanner.SliderOption)element$iv$iv;
         int $i$a$_filter_AircraftLoadoutScreen$renderZoneDrawer$tabOptions$1 = 0;
         if (it.getTab() == shownTab) {
            destination$iv$ivx.add(element$iv$iv);
         }
      }

      Object _elem_2494 = destination$iv$ivx;
      Iterable $this$map$ivx = (Iterable)_elem_2494;
      int $i$f$mapx = 0;
      var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
      int $i$f$mapTox = 0;

      for (Object item$iv$iv : $this$map$ivx) {
         AircraftLoadoutZonePlanner.SliderOption var139 = (AircraftLoadoutZonePlanner.SliderOption)item$iv$iv;
         int $i$a$_map_AircraftLoadoutScreen$renderZoneDrawer$tabStores$1 = 0;
         destination$iv$ivxx.add(var139.getStore());
      }

      List tabStores = (List)destination$iv$ivxx;
      List presentSubTabs = AircraftTargetingSubTab.Companion.present(tabStores);
      AircraftTargetingSubTab shownSubTab = AircraftTargetingSubTab.Companion.choose$default(
         AircraftTargetingSubTab.Companion, tabStores, this.zoneSubTab, null, 4, null
      );
      if (!presentSubTabs.isEmpty()) {
         g.fill(drawerX + 5, var67, drawerX + drawerW - 5, var67 + 1, 1146515589);
         int var69 = var67 + 3;
         int sx = drawerX + 6;
         $i$f$filterTo = drawerX + drawerW - 6;

         for (AircraftTargetingSubTab st : (java.lang.Iterable<AircraftTargetingSubTab>)(presentSubTabs)) {
            int sw = super.font.width(st.getLabel()) + 10;
            if (sx + sw > $i$f$filterTo && sx > drawerX + 6) {
               var69 += 15;
               sx = drawerX + 6;
            }

            boolean activex = st == shownSubTab;
            boolean overx = (sx <= mx ? mx < sx + sw : false) && (var69 <= my ? my < var69 + 13 : false);
            int pillBorder = activex ? st.getAccentColor() : (overx ? -1719955292 : 1429949532);
            int pillFill = activex ? -300406728 : (overx ? -870437829 : -1441785564);
            this.drawBorderedBox(g, sx, var69, sw, 13, pillFill, pillBorder);
            g.drawCenteredString(super.font, st.getLabel(), sx + sw / 2, var69 + 2, activex ? st.getAccentColor() : -3615520);
            if (!activex) {
               this.hits.add(new AircraftLoadoutScreen.Hit(sx, var69, sw, 13, () -> AircraftLoadoutScreen.renderZoneDrawer$lambda$98(this, st)));
            }

            sx += sw + 2;
         }

         var67 = var69 + 17;
      }

      g.fill(drawerX + 4, var67, drawerX + drawerW - 4, var67 + 1, 1432386964);
      int var70 = var67 + 4;
      Iterable $this$filter$ivx = destination$iv$iv;
      $i$f$mapTox = 0;
      var destination$iv$ivxxx = new ArrayList();
      int $i$f$filterTox = 0;

      for (Object element$iv$ivx : $this$filter$ivx) {
         AircraftLoadoutZonePlanner.SliderOption it = (AircraftLoadoutZonePlanner.SliderOption)element$iv$ivx;
         int $i$a$_filter_AircraftLoadoutScreen$renderZoneDrawer$filtered$1 = 0;
         if (AircraftTargetingSubTab.Companion.matches(it.getStore(), shownSubTab)) {
            destination$iv$ivxxx.add(element$iv$ivx);
         }
      }

      var var161 = (List)destination$iv$ivxxx;
      List _sortedOptList = CollectionsKt.sortedWith((Iterable<AircraftLoadoutZonePlanner.SliderOption>)var161, ((Comparator<AircraftLoadoutZonePlanner.SliderOption>)(_a, _b) -> kotlin.comparisons.ComparisonsKt.compareValues(_b.getCurrentTotal() > 0, _a.getCurrentTotal() > 0)).thenComparing((_a, _b) -> kotlin.comparisons.ComparisonsKt.compareValues(_a.getStore().getName(), _b.getStore().getName())));
      $i$f$filterTo = var70;
      $i$f$mapTox = drawerY + drawerH - 5;
      int listAvailH = RangesKt.coerceAtLeast($i$f$mapTox - var70, 34);
      int rowStride = 37;
      $i$f$filterTox = RangesKt.coerceAtLeast((listAvailH + 3) / rowStride, 1);
      int maxScroll = RangesKt.coerceAtLeast(_sortedOptList.size() - $i$f$filterTox, 0);
      this.zoneScroll = RangesKt.coerceIn(this.zoneScroll, 0, maxScroll);
      int[] var147 = new int[]{drawerX, var70, drawerW, listAvailH, maxScroll};
      this.zoneListBounds = var147;
      boolean needsScrollbar = maxScroll > 0;
      int cardW = drawerW - 12 - (needsScrollbar ? 8 : 0);
      int cardX = drawerX + 6;
      if (_sortedOptList.isEmpty()) {
         g.drawCenteredString(super.font, "No munitions in this filter", drawerX + drawerW / 2, var70 + 14, -7562584);
      } else {
         List shown = CollectionsKt.take(CollectionsKt.drop(_sortedOptList, this.zoneScroll), $i$f$filterTox);
         Iterable $this$forEachIndexed$iv = shown;
         int $i$f$forEachIndexed = 0;
         int index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var58 = index$iv++;
            if (var58 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            AircraftLoadoutZonePlanner.SliderOption option = (AircraftLoadoutZonePlanner.SliderOption)item$iv;
            int $i$a$_forEachIndexed_AircraftLoadoutScreen$renderZoneDrawer$7 = 0;
            int ry = $i$f$filterTo + var58 * rowStride;
            this.renderSliderRow(g, zone, option, cardX, ry, cardW, mx, my);
         }
      }

      if (needsScrollbar) {
         int sbX = drawerX + drawerW - 10;
         g.fill(sbX, $i$f$filterTo, sbX + 5, $i$f$filterTo + listAvailH, -2012737512);
         int thumbH = Math.max(14, MathKt.roundToInt((double)listAvailH * $i$f$filterTox / destination$iv$ivx.size()));
         int thumbY = $i$f$filterTo + MathKt.roundToInt((double)(listAvailH - thumbH) * this.zoneScroll / maxScroll);
         g.fill(sbX + 1, thumbY, sbX + 4, thumbY + thumbH, isBay ? BOMB_BAY_CYAN : ZONE_AMBER);
      }

      return drawerX + drawerW;
   }

   private final void renderSliderRow(
      GuiGraphics g, AircraftLoadoutZonePlanner.LoadoutZone zone, AircraftLoadoutZonePlanner.SliderOption option, int x, int y, int w, int mx, int my
   ) {
      boolean isBay = zone == AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY;
      AircraftLoadoutScreen.ActiveZoneDrag var10000;
      if (this.activeZoneDrag != null) {
         AircraftLoadoutScreen.ActiveZoneDrag activeStep = this.activeZoneDrag;
         int $i$a$_takeIf_AircraftLoadoutScreen$renderSliderRow$drag$1 = 0;
         var10000 = Intrinsics.areEqual(activeStep.getStoreId(), option.getStore().getId()) ? activeStep : null;
      } else {
         var10000 = null;
      }

      AircraftLoadoutScreen.ActiveZoneDrag drag = var10000;
      int activeIdx = drag != null ? drag.getStepIndex() : option.getCurrentStepIndex();
      AircraftLoadoutZonePlanner.SliderStep activeStep = option.getSteps().get(RangesKt.coerceIn(activeIdx, 0, CollectionsKt.getLastIndex(option.getSteps())));
      int displayTotal = activeStep.getTotal();
      boolean overCard = (x <= mx ? mx < x + w : false) && (y <= my ? my < y + 34 : false);
      if (overCard || drag != null) {
         this.hoveredSliderStoreId = option.getStore().getId();
         this.hoveredSliderMounts = activeStep.getAffectedMounts();
      }

      int borderCol = drag != null ? -10133 : (displayTotal > 0 ? (isBay ? -870136482 : -1152721280) : (overCard ? -1434806610 : 1714109002));
      int bgCol = drag != null ? -585487040 : (displayTotal > 0 ? (isBay ? -871485923 : -871160288) : (overCard ? -870767309 : -1441719772));
      this.drawBorderedBox(g, x, y, w, 34, bgCol, borderCol);
      Item iconItem = this.resolveItem(AircraftLoadoutHotbar.INSTANCE.resolveIconItem(option.getStore()));
      g.renderItem(new ItemStack((ItemLike)iconItem), x + 3, y + 2);
      String countText = displayTotal + " / " + option.getMaxTotal();
      int countW = super.font.width(countText);
      int countColor = drag != null ? -8090 : (displayTotal > 0 ? OCCUPIED_STATION_TEXT : (option.getMaxTotal() == 0 ? -9734267 : -6641482));
      g.drawString(super.font, countText, x + w - countW - 5, y + 5, countColor, false);
      String schemeLabel = option.getSubTab().getLabel();
      int schemeW = super.font.width(schemeLabel) + 6;
      int schemeX = x + w - countW - schemeW - 9;
      int nameX = x + 22;
      int nameMaxW = RangesKt.coerceAtLeast(schemeX - nameX - 4, 24);
      if (schemeX > nameX + 28) {
         g.fill(schemeX, y + 3, schemeX + schemeW, y + 14, -1442048736);
         g.drawString(super.font, schemeLabel, schemeX + 3, y + 5, option.getSubTab().getAccentColor(), false);
      }

      g.drawString(
         super.font, super.font.plainSubstrByWidth(option.getStore().getName(), nameMaxW), nameX, y + 5, displayTotal <= 0 && !overCard ? -3089691 : -1, false
      );
      int ctrlY = y + 19;
      int ctrlH = 12;
      int btnW = 14;
      int minusX = x + 4;
      int plusX = x + w - btnW - 4;
      int trackX = minusX + btnW + 5;
      int trackW = RangesKt.coerceAtLeast(plusX - 5 - trackX, 28);
      if (!option.getCanAdjust()) {
         String var80 = option.getBlockedReason();
         if (var80 == null) {
            var80 = "Cannot adjust " + option.getStore().getName();
         }

         String reason = var80;
         g.drawCenteredString(super.font, super.font.plainSubstrByWidth(reason, w - 12), x + w / 2, ctrlY + 2, -8681064);
         this.hits.add(new AircraftLoadoutScreen.Hit(x, ctrlY, w, ctrlH, () -> AircraftLoadoutScreen.renderSliderRow$lambda$104(this, reason)));
      } else {
         boolean var81 = false;
         int prevIdx = RangesKt.coerceAtLeast(option.getCurrentStepIndex() - 1, 0);
         int nextIdx = RangesKt.coerceAtMost(option.getCurrentStepIndex() + 1, CollectionsKt.getLastIndex(option.getSteps()));
         AircraftLoadoutZonePlanner.SliderStep prevStep = option.getSteps().get(prevIdx);
         AircraftLoadoutZonePlanner.SliderStep nextStep = option.getSteps().get(nextIdx);
         AircraftLoadoutScreen.Quote prevQuote = prevIdx != option.getCurrentStepIndex() ? this.quote(prevStep.getChoices(), prevStep.getCounts()) : null;
         AircraftLoadoutScreen.Quote nextQuote = nextIdx != option.getCurrentStepIndex() ? this.quote(nextStep.getChoices(), nextStep.getCounts()) : null;
         boolean canMinus = this.editable() && option.getCurrentStepIndex() > 0 && (prevQuote != null ? prevQuote.getAffordable() : false);
         boolean canPlus = this.editable()
            && option.getCurrentStepIndex() < CollectionsKt.getLastIndex(option.getSteps())
            && (nextQuote != null ? nextQuote.getAffordable() : false);
         button$default(
            this,
            g,
            "−",
            minusX,
            ctrlY,
            btnW,
            mx,
            my,
            canMinus,
            0,
            ctrlH,
            () -> AircraftLoadoutScreen.renderSliderRow$lambda$106(this, option, prevStep),
            () -> AircraftLoadoutScreen.renderSliderRow$lambda$107(this, prevStep),
            256,
            null
         );
         button$default(
            this,
            g,
            "+",
            plusX,
            ctrlY,
            btnW,
            mx,
            my,
            canPlus,
            0,
            ctrlH,
            () -> AircraftLoadoutScreen.renderSliderRow$lambda$109(this, option, nextStep),
            () -> AircraftLoadoutScreen.renderSliderRow$lambda$110(this, nextStep),
            256,
            null
         );
         AircraftLoadoutZonePlanner.AffordableCap cap = this.zoneSliderCap(option);
         int maxAffordableIdx = RangesKt.coerceAtLeast(cap.getMaxIndex(), 0);
         int grooveY = ctrlY + 4;
         int grooveH = 4;
         g.fill(trackX, grooveY, trackX + trackW, grooveY + grooveH, -16183272);
         if (cap.getMaxIndex() < CollectionsKt.getLastIndex(option.getSteps()) && option.getSteps().size() > 1) {
            int capX = cap.getMaxIndex() < 0
               ? trackX
               : trackX + MathKt.roundToInt((double)trackW * maxAffordableIdx / CollectionsKt.getLastIndex(option.getSteps()));
            g.fill(capX, grooveY, trackX + trackW, grooveY + grooveH, -2006246115);
         }

         double ratio = option.getSteps().size() <= 1 ? 0.0 : (double)activeIdx / CollectionsKt.getLastIndex(option.getSteps());
         int fillW = MathKt.roundToInt(trackW * ratio);
         if (fillW > 0) {
            int fillColor = drag != null ? -10133 : (isBay ? -14498466 : -13315175);
            g.fill(trackX, grooveY, trackX + fillW, grooveY + grooveH, fillColor);
         }

         int i = option.getSteps().size();
         if (3 <= i ? i < 15 : false) {
            i = 1;

            for (int overTrack = CollectionsKt.getLastIndex(option.getSteps()); i < overTrack; i++) {
               int tx = trackX + MathKt.roundToInt((double)trackW * i / CollectionsKt.getLastIndex(option.getSteps()));
               g.fill(tx, grooveY - 1, tx + 1, grooveY + grooveH + 1, 1430741109);
            }
         }

         label304: {
            i = trackX + fillW;
            int var77 = trackX - 3;
            if (mx < trackX + trackW + 3 ? var77 <= mx : false) {
               var77 = ctrlY - 2;
               if (my < ctrlY + ctrlH + 2 ? var77 <= my : false) {
                  var81 = true;
                  break label304;
               }
            }

            var81 = false;
         }

         boolean overTrack = var81;
         int knobColor = drag != null ? -1 : (overTrack ? -6769 : (displayTotal > 0 ? (isBay ? BOMB_BAY_CYAN_BRIGHT : -5770288) : -6311228));
         g.fill(i - 3, ctrlY + 1, i + 3, ctrlY + ctrlH - 1, -16117221);
         g.fill(i - 2, ctrlY + 2, i + 2, ctrlY + ctrlH - 2, knobColor);
         this.sliderRegions.add(new AircraftLoadoutScreen.SliderRegion(option.getStore().getId(), option, trackX, ctrlY, trackW, ctrlH));
         if ((minusX <= mx ? mx < minusX + btnW : false) && (ctrlY <= my ? my < ctrlY + ctrlH : false) && prevQuote != null) {
            this.hovered = CollectionsKt.plus(
               CollectionsKt.listOf(Component.literal("Decrease " + option.getStore().getName() + " to " + prevStep.getTotal())), this.quoteLines(prevQuote)
            );
            this.nextHoverStatus = this.quoteStatus(prevQuote);
            return;
         }

         if ((plusX <= mx ? mx < plusX + btnW : false) && (ctrlY <= my ? my < ctrlY + ctrlH : false) && nextQuote != null) {
            this.hovered = CollectionsKt.plus(
               CollectionsKt.listOf(Component.literal("Increase " + option.getStore().getName() + " to " + nextStep.getTotal())), this.quoteLines(nextQuote)
            );
            this.nextHoverStatus = this.quoteStatus(nextQuote);
            return;
         }
      }

      if (overCard) {
         AircraftLoadoutZonePlanner.SliderStep var82;
         if (drag != null) {
            var82 = activeStep;
         } else {
            var82 = (AircraftLoadoutZonePlanner.SliderStep)CollectionsKt.getOrNull(
               option.getSteps(), RangesKt.coerceAtMost(option.getCurrentStepIndex() + 1, CollectionsKt.getLastIndex(option.getSteps()))
            );
            if (var82 == null) {
               var82 = activeStep;
            }
         }

         AircraftLoadoutZonePlanner.SliderStep targetStep = var82;
         AircraftLoadoutScreen.Quote q = this.quote(targetStep.getChoices(), targetStep.getCounts());
         String ammo = this.ammoOf(option.getStore().getId());
         ArrayList lines = new ArrayList();
         lines.add(Component.literal(option.getStore().getName()));
         lines.add(Component.literal(option.getStore().getCategoryLabel() + " · " + option.getSubTab().getLabel()).withStyle(ChatFormatting.GREEN));
         lines.add(Component.literal(AircraftGuidanceLabels.INSTANCE.description(option.getStore().getGuidanceMode())).withStyle(ChatFormatting.GREEN));
         lines.add(
            Component.literal(
                  MathKt.roundToInt(option.getPerUnitMassKg()) + " kg each · loaded " + displayTotal + " / " + option.getMaxTotal() + " in " + zone.getLabel()
               )
               .withStyle(ChatFormatting.AQUA)
         );
         String var83 = option.getBlockedReason();
         if (var83 != null) {
            String it = var83;
            int $i$a$_let_AircraftLoadoutScreen$renderSliderRow$6 = 0;
            lines.add(Component.literal(it).withStyle(ChatFormatting.RED));
         } else {
            var10000 = null;
         }

         String var85 = option.getLimitReason();
         if (var85 != null) {
            String it = var85;
            int $i$a$_let_AircraftLoadoutScreen$renderSliderRow$7 = 0;
            lines.add(Component.literal("Limit: " + it).withStyle(ChatFormatting.YELLOW));
         } else {
            var10000 = null;
         }

         CollectionsKt.addAll(lines, this.helmetLines(option.getStore()));
         Collection var59 = lines;
         Iterable $this$map$iv = this.performanceLines(option.getStore());
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftStorePerformanceText.Line var72 = (AircraftStorePerformanceText.Line)item$iv$iv;
            int $i$a$_map_AircraftLoadoutScreen$renderSliderRow$8 = 0;
            destination$iv$iv.add(var72.component().copy().withStyle(var72.getKnown() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
         }

         $this$map$iv = (List)destination$iv$iv;
         CollectionsKt.addAll(var59, $this$map$iv);
         if (ammo != null) {
            lines.add(Component.literal("Inventory: " + this.owned(ammo) + " × " + this.ammoName(ammo)).withStyle(ChatFormatting.GRAY));
         } else if (Intrinsics.areEqual(option.getStore().getCategory(), "GUN_POD")
            || Intrinsics.areEqual(option.getStore().getCategory(), "ROCKET_POD")
            || Intrinsics.areEqual(option.getStore().getCategory(), "MISSILE_LAUNCHER")) {
            lines.add(Component.literal("Pod ammunition reloads from the aircraft inventory").withStyle(ChatFormatting.GRAY));
         }

         if (drag != null) {
            CollectionsKt.addAll(lines, this.quoteLines(q));
            this.nextHoverStatus = "Release to set " + option.getStore().getName() + ": " + displayTotal + " · " + this.quoteStatus(q);
         } else {
            if (option.getCanAdjust()) {
               lines.add(Component.literal("Drag slider or click − / + to adjust").withStyle(ChatFormatting.DARK_GRAY));
            }

            this.nextHoverStatus = option.getStore().getName() + " (" + option.getSubTab().getLabel() + "): " + displayTotal + " / " + option.getMaxTotal();
         }

         this.hovered = lines;
      }
   }

   public void render(@NotNull GuiGraphics g, int mx, int my, float partial) {
      Intrinsics.checkNotNullParameter(g, "g");
      this.hits.clear();
      this.uiPanelBounds.clear();
      this.sliderRegions.clear();
      this.baySliderRegion = null;
      this.zoneListBounds = null;
      this.hovered = null;
      this.hoveredSliderStoreId = null;
      this.hoveredSliderMounts = SetsKt.emptySet();
      this.frameFitted = null;
      this.frameExempt = null;
      this.frameOwned.clear();
      this.hoverStatus = this.nextHoverStatus;
      this.nextHoverStatus = null;
      LocalPlayer hasFuselage = Minecraft.getInstance().player;
      Entity hasWings = hasFuselage != null ? hasFuselage.getVehicle() : null;
      VehicleEntity wingMass = hasWings instanceof VehicleEntity ? (VehicleEntity)hasWings : null;
      if (wingMass != null) {
         AircraftLoadoutHotbar.WingMass wingMassx = AircraftLoadoutHotbar.INSTANCE.wingMass(this.state);
         boolean hasWingsx = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.WINGS);
         boolean hasFuselagex = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE);
         boolean hasBombBay = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY);
         Collection nameEnd = this.uiPanelBounds;
         int[] payloadKg = new int[]{0, 0, super.width, 48};
         nameEnd.add(payloadKg);
         g.fill(0, 0, super.width, 48, -1257236189);
         g.fill(0, 47, super.width, 48, 1715164523);
         g.drawString(super.font, this.state.getDefinition().getName(), 10, 7, ZONE_AMBER);
         int nameEndx = 10 + super.font.width(this.state.getDefinition().getName());
         double payloadKgx = AircraftArmamentSnapshot.payloadKg$default(this.state, null, null, 3, null);
         double maxPayloadKg = this.state.getDefinition().getMaxPayloadKg();
         String weight = maxPayloadKg > 0.0
            ? "Payload: " + MathKt.roundToInt(payloadKgx) + " / " + MathKt.roundToInt(maxPayloadKg) + " kg"
            : "Payload: " + MathKt.roundToInt(payloadKgx) + " kg";
         boolean overMax = maxPayloadKg > 0.0 && payloadKgx > maxPayloadKg + 1.0E-6;
         int weightX = super.width - super.font.width(weight) - 10;
         g.drawString(super.font, weight, weightX, 7, overMax ? -43691 : -1);
         AircraftLoadoutRules.SideMassStatus sideStatus = AircraftArmamentSnapshot.sideMassStatus$default(this.state, null, null, 3, null);
         if (wingMassx.getShowBalance() || sideStatus != null) {
            double var10000;
            if (sideStatus != null) {
               double saveW = sideStatus.getLeftKg();
               var10000 = saveW;
            } else {
               var10000 = wingMassx.getLeftKg();
            }

            int leftDisplay = MathKt.roundToInt(var10000);
            if (sideStatus != null) {
               double loadW = sideStatus.getRightKg();
               var10000 = loadW;
            } else {
               var10000 = wingMassx.getRightKg();
            }

            int rightDisplay = MathKt.roundToInt(var10000);
            String balance = "L: " + leftDisplay + " kg | R: " + rightDisplay + " kg";
            String sep = "  ·  ";
            int balanceX = weightX - super.font.width(balance) - super.font.width(sep);
            if (balanceX > nameEndx + 8) {
               int var328;
               if (sideStatus != null && !sideStatus.getBalanced()) {
                  var328 = -43691;
               } else {
                  if (sideStatus != null) {
                     double wingCount = sideStatus.getLeftKg();
                     var10000 = wingCount;
                  } else {
                     var10000 = wingMassx.getLeftKg();
                  }

                  double var10001;
                  if (sideStatus != null) {
                     double var134 = sideStatus.getRightKg();
                     var10001 = var134;
                  } else {
                     var10001 = wingMassx.getRightKg();
                  }

                  double var135 = var10000 - var10001;
                  var328 = Math.abs(var135) > 0.5 ? -13210 : -4667180;
               }

               int balanceColor = var328;
               g.drawString(super.font, balance, balanceX, 7, balanceColor);
               g.drawString(super.font, sep, balanceX + super.font.width(balance), 7, -8943463);
            }
         }

         boolean compact = super.width < 480;
         int saveW = compact ? 42 : 66;
         int loadW = compact ? 42 : 66;
         int closeW = compact ? 40 : 48;
         int resetW = compact ? 44 : 66;
         int bx = 10;


         button$default(
            this,
            g,
            compact ? "Save" : "Save preset",
            bx,
            23,
            saveW,
            mx,
            my,
            !this.pending,
            0,
            0,
            () -> AircraftLoadoutScreen.render$lambda$114(this),
            () -> AircraftLoadoutScreen.render$lambda$115(this),
            768,
            null
         );
         bx += saveW + 4;
         button$default(
            this,
            g,
            compact ? "Load" : "Load preset",
            bx,
            23,
            loadW,
            mx,
            my,
            !this.pending,
            0,
            0,
            () -> AircraftLoadoutScreen.render$lambda$116(this),
            () -> AircraftLoadoutScreen.render$lambda$117(this),
            768,
            null
         );
         bx += loadW + 6;
         g.fill(bx, 25, bx + 1, 41, 1716940933);
         bx += 6;
         int wingCount = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.WINGS);
         int fusCount = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE);
         int bayCount = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY);
         int wingW = compact ? 56 : 74;
         int fusW = compact ? 62 : 80;
         int bayW = compact ? 66 : 86;
         this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.WINGS, bx, 23, wingW, mx, my, hasWingsx, wingCount);
         bx += wingW + 4;
         this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE, bx, 23, fusW, mx, my, hasFuselagex, fusCount);
         bx += fusW + 4;
         if (hasBombBay) {
            this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY, bx, 23, bayW, mx, my, true, bayCount);
            bx += bayW + 4;
         }

         int closeX = super.width - closeW - 10;
         if ((this.orbit != null || Math.abs(this.orbitZoom - 1.0) > 0.001) && bx + resetW + 4 < closeX) {
            button$default(
               this,
               g,
               compact ? "Reset" : "Reset view",
               closeX - resetW - 4,
               23,
               resetW,
               mx,
               my,
               false,
               0,
               0,
               null,
               () -> AircraftLoadoutScreen.render$lambda$118(this),
               1920,
               null
            );
         }

         button$default(this, g, "Close", closeX, 23, closeW, mx, my, false, 0, 0, null, () -> AircraftLoadoutScreen.render$lambda$119(this), 1920, null);
         int topBarHits = this.hits.size();
         List hotbarSlots = AircraftLoadoutHotbar.INSTANCE.slots(this.state);
         AircraftLoadoutHotbar.BarLayout barLayout = AircraftLoadoutHotbar.INSTANCE.layout(hotbarSlots, super.width, super.height, this.hotbarPage);
         int var359;
         if (barLayout != null) {
            int leftViewportClearance = barLayout.getPage();
            var359 = leftViewportClearance;
         } else {
            var359 = 0;
         }

         this.hotbarPage = var359;
         int leftViewportClearance = 2;
         AircraftLoadoutZonePlanner.LoadoutZone currentZone = this.activeZone;
         if (currentZone != null && this.selectedMount == null && !this.presetsOpen && this.nameInput == null) {
            leftViewportClearance = this.renderZoneDrawer(g, currentZone, barLayout, mx, my) + 8;
         }

         Matrix4d transform = wingMass.getVehicleTransform(partial);
         List stations = this.stations();
         Iterable $this$filter$iv = stations;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            AircraftLoadoutHotbar.Station st = (AircraftLoadoutHotbar.Station)element$iv$iv;
            int $i$a$_filter_AircraftLoadoutScreen$render$occupiedStations$1 = 0;
            AircraftStoreView var329 = this.state.getStores().get(this.state.getSelections().get(st.getMount().getId()));
            boolean var330;
            if (var329 == null) {
               var330 = false;
            } else {
               AircraftStoreView store = var329;
               var330 = st.getMount().storePositions(store).contains(st.getPositionIndex())
                  && (store.getNativePayloadModel() || this.state.storePresent(st.getMount(), st.getPositionIndex()));
            }

            if (var330) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$filter$iv = (List)destination$iv$iv;
         var destination$iv = new HashSet();
         int $i$f$mapTo = 0;

         for (Object item$iv : $this$filter$iv) {
            AircraftLoadoutHotbar.Station var163 = (AircraftLoadoutHotbar.Station)item$iv;
            int $i$a$_mapTo_AircraftLoadoutScreen$render$occupiedStations$2 = 0;
            String var115 = String.valueOf(var163.getNumber());
            destination$iv.add(var115);
         }

         HashSet occupiedStations = (HashSet)destination$iv;
         if (this.selectedMount == null && !this.presetsOpen && this.nameInput == null) {
            ArrayList anchors = new ArrayList();
            double stationSweep = AircraftMountPresentation.sweepFraction(wingMass, partial);
            double stationSpeed = !Double.isInfinite(stationSweep) && !Double.isNaN(stationSweep) ? 0.0 : AircraftMountPresentation.speed(wingMass, partial);

            for (AircraftLoadoutHotbar.Station station : (java.lang.Iterable<AircraftLoadoutHotbar.Station>)(stations)) {
               AircraftMountView mount = station.getMount();
               Vec3 local = !Double.isInfinite(stationSweep) && !Double.isNaN(stationSweep)
                  ? mount.positionAtFraction(station.getPositionIndex(), stationSweep)
                  : mount.position(station.getPositionIndex(), stationSpeed);
               Vector3d world = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
               Vec3 p = VectorToolKt.worldToScreen(new Vec3(world.x, world.y, world.z));
               if (!(p.z <= 0.0)) {
                  double lineH = p.x;
                  if (!Double.isInfinite(lineH) && !Double.isNaN(lineH)) {
                     lineH = p.y;
                     if (!Double.isInfinite(lineH)
                        && !Double.isNaN(lineH)
                        && !(p.x < leftViewportClearance - 4.0)
                        && !(p.x > super.width + 12.0)
                        && !(p.y < 36.0)
                        && !(p.y > super.height + 12.0)) {
                        anchors.add(new AircraftLoadoutLayout.Anchor(mount.getId(), String.valueOf(station.getNumber()), (int)p.x, (int)p.y));
                     }
                  }
               }
            }

            for (Object _pl : AircraftLoadoutLayout.place$default(
               AircraftLoadoutLayout.INSTANCE, anchors, super.width, super.height, 0, 0, leftViewportClearance, 16, null
            )) {
               AircraftLoadoutLayout.Placement placement = (AircraftLoadoutLayout.Placement)_pl;
               AircraftLoadoutLayout.Anchor anchor = placement.getAnchor();
               int px = placement.getX();
               int py = placement.getY();
               g.vLine(anchor.getX(), Math.min(anchor.getY(), py), Math.max(anchor.getY(), py), -1719749691);
               int center = px + 10;
               g.hLine(Math.min(anchor.getX(), center), Math.max(anchor.getX(), center), py, -1719749691);
               button$default(
                  this,
                  g,
                  anchor.getName(),
                  px,
                  py,
                  20,
                  mx,
                  my,
                  false,
                  occupiedStations.contains(anchor.getName()) ? OCCUPIED_STATION_TEXT : BUTTON_TEXT,
                  14,
                  null,
                  () -> AircraftLoadoutScreen.render$lambda$122(this, anchor),
                  1152,
                  null
               );
            }
         }

         if (this.presetsOpen) {
            while (this.hits.size() > topBarHits) {
               this.hits.remove(CollectionsKt.getLastIndex(this.hits));
            }

            List names = CollectionsKt.sorted(this.state.getPresets().keySet());
            if (names.isEmpty()) {
               g.drawString(super.font, "No saved presets", 104, 53, -1);
            }

            $i$f$filter = RangesKt.coerceAtLeast((super.height - 90) / 21, 1);
            this.page = RangesKt.coerceIn(this.page, 0, RangesKt.coerceAtLeast(names.size() - 1, 0) / $i$f$filter);
            Iterable $this$forEachIndexed$iv = CollectionsKt.take(CollectionsKt.drop(names, this.page * $i$f$filter), $i$f$filter);
            int $i$f$forEachIndexed = 0;
            $i$f$filterTo = 0;

            for (Object item$iv : $this$forEachIndexed$iv) {
               int var180 = $i$f$filterTo++;
               if (var180 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               String name = (String)item$iv;
               int px = RangesKt.coerceAtMost(104, super.width - 160);
               int py = 50 + var180 * 21;
               AircraftLoadoutScreen.Quote quote = this.presetQuote(name);
               button$default(
                  this,
                  g,
                  name,
                  px,
                  py,
                  150,
                  mx,
                  my,
                  this.editable() && (quote != null ? quote.getAffordable() : true),
                  0,
                  0,
                  () -> AircraftLoadoutScreen.render$lambda$127$lambda$125(this, quote, name),
                  () -> AircraftLoadoutScreen.render$lambda$127$lambda$126(this, name),
                  768,
                  null
               );
               this.hover(mx, my, px, py, 150, 20, quote, "Preset " + name);
            }

            button$default(
               this,
               g,
               "<",
               RangesKt.coerceAtMost(104, super.width - 160),
               super.height - 35,
               25,
               mx,
               my,
               this.page > 0,
               0,
               0,
               null,
               () -> AircraftLoadoutScreen.render$lambda$128(this),
               1792,
               null
            );
            button$default(
               this,
               g,
               ">",
               RangesKt.coerceAtMost(134, super.width - 130),
               super.height - 35,
               25,
               mx,
               my,
               (this.page + 1) * $i$f$filter < names.size(),
               0,
               0,
               null,
               () -> AircraftLoadoutScreen.render$lambda$129(this),
               1792,
               null
            );
         }

         $this$filter$iv = null;
         Iterable $this$firstOrNull$iv = this.state.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator var160 = $this$firstOrNull$iv.iterator();

         Object var332;
         while (true) {
            if (var160.hasNext()) {
               Object element$iv = var160.next();
               AircraftMountView it = (AircraftMountView)element$iv;
               int $i$a$_firstOrNull_AircraftLoadoutScreen$render$11 = 0;
               if (!Intrinsics.areEqual(it.getId(), this.selectedMount)) {
                  continue;
               }

               var332 = (Integer)element$iv;
               break;
            }

            var332 = null;
            break;
         }

         AircraftMountView var145 = (AircraftMountView)var332;
         if (var145 != null) {
            Object store = null;
            Object emptyNext = null;
            Object var363 = null;
            AircraftMountView mount = var145;
            $i$f$filterTo = 0;

            while (this.hits.size() > topBarHits) {
               this.hits.remove(CollectionsKt.getLastIndex(this.hits));
            }

            int pw = Math.min(204, super.width - 16);
            int x = var145.getInternal() ? 12 : (super.width - pw) / 2;
            Iterable $this$mapNotNull$iv = var145.getAllowed();
            int $i$f$mapNotNull = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               String it = (String)element$iv$iv$iv;
               int $i$a$_mapNotNull_AircraftLoadoutScreen$render$12$allOptions$1 = 0;
               var332 = this.state.getStores().get(it);
               if (var332 != null) {
                  Object it$iv$iv = var332;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$ivx.add(it$iv$iv);
               }
            }

            List allOptions = (List)destination$iv$ivx;
            AircraftStoreView fittedStore = this.state.getStores().get(this.state.getSelections().get(var145.getId()));
            AircraftLoadoutTab shownTab = AircraftLoadoutTab.Companion.choose(allOptions, this.tab, fittedStore);
            Iterable $this$filter$ivx = allOptions;
            $i$f$mapNotNullTo = 0;
            var destination$iv$ivxx = new ArrayList();
            int $i$f$filterTox = 0;

            for (Object element$iv$iv : $this$filter$ivx) {
               AircraftStoreView it = (AircraftStoreView)element$iv$iv;
               int $i$a$_filter_AircraftLoadoutScreen$render$12$tabFilteredOptions$1 = 0;
               if (AircraftLoadoutTab.Companion.of(it) == shownTab) {
                  destination$iv$ivxx.add(element$iv$iv);
               }
            }

            List tabFilteredOptions = (List)destination$iv$ivxx;
            List presentSubTabs = AircraftTargetingSubTab.Companion.present(tabFilteredOptions);
            AircraftTargetingSubTab shownSubTab = AircraftTargetingSubTab.Companion.choose(tabFilteredOptions, this.subTab, fittedStore);
            ArrayList tabPlaces = new ArrayList();
            $i$f$forEach = x;
            $i$f$filterTox = 0;

            for (AircraftLoadoutTab t : (List<AircraftLoadoutTab>)(List)AircraftLoadoutTab.Companion.present(allOptions)) {
               int tw = super.font.width(t.getLabel()) + 10;
               if ($i$f$forEach + tw > x + pw && $i$f$forEach > x) {
                  $i$f$filterTox++;
                  $i$f$forEach = x;
               }

               tabPlaces.add(new TabPlace(t, $i$f$forEach, $i$f$filterTox, tw));
               $i$f$forEach += tw + 2;
            }

            int tabTop = 56;
            int y = tabTop + (tabPlaces.isEmpty() ? 0 : ($i$f$filterTox + 1) * 14);
            ArrayList subPlaces = new ArrayList();
            int subX = x + 6;
            int subRow = 0;

            for (AircraftTargetingSubTab stx : (java.lang.Iterable<AircraftTargetingSubTab>)(presentSubTabs)) {
               int sw = super.font.width(stx.getLabel()) + 8;
               if (subX + sw > x + pw - 6 && subX > x + 6) {
                  subRow++;
                  subX = x + 6;
               }

               subPlaces.add(new SubPlace(stx, subX, subRow, sw));
               subX += sw + 2;
            }

            int subAreaH = subPlaces.isEmpty() ? 0 : (subRow + 1) * 15 + 3;
            boolean bayControls = var145.getInternal() && var145.getQuantitySelectable();
            int columns = RangesKt.coerceIn((pw - 14) / 18, 1, 10);
            int controlHeight = 14;
            int controlGap = 4;
            int footerHeight = controlHeight + 13 + (bayControls ? controlHeight + 16 + controlGap : 0);
            int pickerMaxY = barLayout != null ? barLayout.getY() - 6 : super.height - 12;
            int gridTopOffset = 19 + subAreaH;
            int rows = RangesKt.coerceIn((pickerMaxY - y - gridTopOffset - footerHeight) / 18, 1, 6);
            int perPage = columns * rows;
            Iterable $this$filter$ivxx = tabFilteredOptions;
            int $i$f$filterx = 0;
            var destination$iv$ivxxx = new ArrayList();
            int $i$f$filterToxx = 0;

            for (Object element$iv$ivx : $this$filter$ivxx) {
               AircraftStoreView it = (AircraftStoreView)element$iv$ivx;
               int $i$a$_filter_AircraftLoadoutScreen$render$12$options$1 = 0;
               if (AircraftTargetingSubTab.Companion.matches(it, shownSubTab)) {
                  destination$iv$ivxxx.add(element$iv$ivx);
               }
            }

            List options = (List)destination$iv$ivxxx;
            this.page = RangesKt.coerceIn(this.page, 0, RangesKt.coerceAtLeast(options.size() - 1, 0) / perPage);
            int panelH = rows * 18 + gridTopOffset + footerHeight;
            Collection var256 = this.uiPanelBounds;
            int[] subTop = new int[]{x, tabTop, pw, y + panelH - tabTop};
            var256.add(subTop);
            this.inventoryPanel(g, x, y, pw, panelH);
            var332 = tabPlaces.iterator();
            Intrinsics.checkNotNullExpressionValue(var332, "iterator(...)");
            Iterator var257 = (Iterator)var332;

            while (var257.hasNext()) {
               var332 = var257.next();
               Intrinsics.checkNotNullExpressionValue(var332, "next(...)");
               TabPlace place = (TabPlace)var332;
               int ty = tabTop + place.getRow() * 14;
               boolean active = place.getTab() == shownTab;
               int var276 = place.getX();
               boolean over = (mx < place.getX() + place.getW() ? var276 <= mx : false) && (ty <= my ? my < ty + 14 - 1 : false);
               g.fill(
                  place.getX(),
                  ty,
                  place.getX() + place.getW(),
                  ty + 14 - 1 + (active && place.getRow() == $i$f$filterTox ? 3 : 0),
                  active ? -3750202 : (over ? -6250336 : -7631989)
               );
               g.drawString(super.font, place.getTab().getLabel(), place.getX() + 5, ty + 3, active ? -12566464 : -1513240, false);
               if (!active) {
                  this.hits.add(new AircraftLoadoutScreen.Hit(place.getX(), ty, place.getW(), 13, () -> AircraftLoadoutScreen.render$lambda$154$lambda$134(this, place)));
               }
            }

            if (var145.getInternal()) {
               var332 = var145.getName() + " · Hologram";
            } else {
               Iterable $this$filter$ivxxx = stations;
               int $i$f$filterxx = 0;
               var destination$iv$ivxxxx = new ArrayList();
               int $i$f$filterToxxx = 0;

               for (Object element$iv$ivxx : $this$filter$ivxxx) {
                  AircraftLoadoutHotbar.Station it = (AircraftLoadoutHotbar.Station)element$iv$ivxx;
                  int $i$a$_filter_AircraftLoadoutScreen$render$12$stationTitle$1 = 0;
                  if (Intrinsics.areEqual(it.getMount().getId(), mount.getId())) {
                     destination$iv$ivxxxx.add(element$iv$ivxx);
                  }
               }

               var332 = CollectionsKt.joinToString((List)destination$iv$ivxxxx, " / ", "", "", -1, "...", AircraftLoadoutScreen::render$lambda$154$lambda$136)
                  + (mount.getPositions().size() > 1 ? " · paired stations" : "");
            }

            String stationTitle = (String)var332;
            g.drawString(super.font, super.font.plainSubstrByWidth(stationTitle, pw - 12), x + 6, y + 6, -12566464, false);
            int subTopx = y + 18;
            var332 = subPlaces.iterator();
            Intrinsics.checkNotNullExpressionValue(var332, "iterator(...)");
            Iterator var264 = (Iterator)var332;

            while (var264.hasNext()) {
               var332 = var264.next();
               Intrinsics.checkNotNullExpressionValue(var332, "next(...)");
               SubPlace sp = (SubPlace)var332;
               int sy = subTopx + sp.getRow() * 15;
               boolean active = sp.getSt() == shownSubTab;
               int bg = sp.getX();
               boolean over = (mx < sp.getX() + sp.getW() ? bg <= mx : false) && (sy <= my ? my < sy + 13 : false);
               bg = active ? -14734022 : (over ? -8682096 : -10853522);
               this.drawBorderedBox(g, sp.getX(), sy, sp.getW(), 13, bg, active ? sp.getSt().getAccentColor() : -12696243);
               g.drawCenteredString(super.font, sp.getSt().getLabel(), sp.getX() + sp.getW() / 2, sy + 2, active ? sp.getSt().getAccentColor() : -985864);
               if (!active) {
                  this.hits.add(new AircraftLoadoutScreen.Hit(sp.getX(), sy, sp.getW(), 13, () -> AircraftLoadoutScreen.render$lambda$154$lambda$137(this, sp)));
               }
            }

            int gridY = y + gridTopOffset;

            for (int var268 = 0; var268 < perPage; var268++) {
               int $i$a$_repeat_AircraftLoadoutScreen$render$12$3 = 0;
               this.inventorySlot(g, x + 7 + var268 % columns * 18, gridY + var268 / columns * 18, false);
            }

            Iterable $this$forEachIndexed$iv = CollectionsKt.take(CollectionsKt.drop(options, this.page * perPage), perPage);
            int $i$f$forEachIndexed = 0;
            int index$iv = 0;

            for (Object item$iv : $this$forEachIndexed$iv) {
               int var291 = index$iv++;
               if (var291 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               int ix;
               int iy;
               int count;
               AircraftLoadoutZonePlanner.StationProposal next;
               String planRefusal;
               AircraftStoreView var293;
               label962: {
                  var293 = (AircraftStoreView)item$iv;
                  int $i$a$_forEachIndexed_AircraftLoadoutScreen$render$12$4 = 0;
                  ix = x + 7 + var291 % columns * 18;
                  iy = gridY + var291 / columns * 18;
                  count = this.selectionCount(mount, var293);
                  AircraftLoadoutZonePlanner.StationProposalResult result = AircraftLoadoutZonePlanner.planStationEdit$default(
                     AircraftLoadoutZonePlanner.INSTANCE, this.state, mount, var293, Screen.hasShiftDown(), null, 16, null
                  );
                  next = (
                           result instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned
                              ? (AircraftLoadoutZonePlanner.StationProposalResult.Planned)result
                              : null
                        )
                        != null
                     ? (result instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned
                           ? (AircraftLoadoutZonePlanner.StationProposalResult.Planned)result
                           : null)
                        .getProposal()
                     : null;
                  planRefusal = (
                           result instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused
                              ? (AircraftLoadoutZonePlanner.StationProposalResult.Refused)result
                              : null
                        )
                        != null
                     ? (result instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused
                           ? (AircraftLoadoutZonePlanner.StationProposalResult.Refused)result
                           : null)
                        .getReason()
                     : null;
                  if (next != null) {
                     var332 = next.getChoices();
                     if (var332 != null) {
                        break label962;
                     }
                  }

                  var332 = MapsKt.plus(this.state.getSelections(), TuplesKt.to(mount.getId(), var293.getId()));
               }

               Map choices;
               label967: {
                  choices = (Map)var332;
                  if (next != null) {
                     var332 = next.getCounts();
                     if (var332 != null) {
                        break label967;
                     }
                  }

                  var332 = MapsKt.plus(this.state.getCounts(), TuplesKt.to(mount.getId(), count));
               }

               Map counts = (Map)var332;
               boolean fits = next != null && this.fits(mount, var293, count, choices, counts);
               String ammo = this.ammoOf(var293.getId());
               AircraftLoadoutScreen.Quote quote = this.quote(choices, counts);
               var332 = var293.getCapacity();
               int rounds = AircraftLoadoutCost.rounds(var332 != null ? ((Number)var332).intValue() : 1, mount.getPositions().size(), count);
               this.inventorySlot(g, ix, iy, Intrinsics.areEqual(this.state.getSelections().get(mount.getId()), var293.getId()));
               Item item = this.resolveItem(AircraftLoadoutHotbar.INSTANCE.resolveIconItem(var293));
               g.renderItem(new ItemStack((ItemLike)item), ix + 1, iy + 1);
               if (!fits || !quote.getAffordable()) {
                  g.fill(RenderType.guiOverlay(), ix + 1, iy + 1, ix + 17, iy + 17, -1725947872);
               }

               if (ammo != null) {
                  g.renderItemDecorations(super.font, new ItemStack((ItemLike)item), ix + 1, iy + 1, (quote.getAffordable() ? "" : "§c") + rounds);
               }

               if ((ix <= mx ? mx < ix + 18 : false) && (iy <= my ? my < iy + 18 : false)) {
                  Collection var360 = null;
                  g.fill(RenderType.guiOverlay(), ix + 1, iy + 1, ix + 17, iy + 17, 1627389951);
                  AircraftLoadoutZonePlanner.MirrorOutcome mo = next != null ? next.getMirrorOutcome() : null;
                  if (mo instanceof AircraftLoadoutZonePlanner.MirrorOutcome.BothSides) {
                     var332 = CollectionsKt.listOf(Component.literal("Hold Shift to fit this wing only").withStyle(ChatFormatting.GRAY));
                  } else if (mo instanceof AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice) {
                     var332 = ((AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice)mo).getShiftHeld()
                        ? CollectionsKt.listOf(Component.literal("Shift held: fitting this wing only").withStyle(ChatFormatting.YELLOW))
                        : CollectionsKt.emptyList();
                  } else if (mo instanceof AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced) {
                     var332 = CollectionsKt.listOf(
                        Component.literal("Fits this side only: " + ((AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced)mo).getReason())
                           .withStyle(ChatFormatting.YELLOW)
                     );
                  } else {
                     if (!Intrinsics.areEqual(mo, AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror.INSTANCE) && mo != null) {
                        throw new NoWhenBranchMatchedException();
                     }

                     var332 = CollectionsKt.emptyList();
                  }

                  List mirrorHint = (List)var332;
                  String schemeTag = AircraftTargetingSubTab.Companion.of(var293).getLabel();
                  var332 = this;
                  MutableComponent[] fillW = new MutableComponent[]{
                     Component.literal(var293.getName()),
                     Component.literal(var293.getCategoryLabel() + " · " + schemeTag).withStyle(ChatFormatting.GREEN),
                     Component.literal(AircraftGuidanceLabels.INSTANCE.description(var293.getGuidanceMode())).withStyle(ChatFormatting.GREEN),
                     null
                  };
                  Double var10003 = var293.getSelectionMassKg();
                  double var370;
                  if (var10003 != null) {
                     var370 = var10003;
                  } else {
                     Integer var10004 = var293.getCapacity();
                     var370 = var293.getMassKg() * (var10004 != null ? var10004 : 1) * count + var293.getRackMassKg();
                  }

                  List var10002;
                  label1251: {
                     fillW[3] = Component.literal((int)var370 + " kg" + (count > 1 ? " · " + count + " munitions" : "")).withStyle(ChatFormatting.GREEN);
                     var360 = CollectionsKt.listOf(fillW);
                     if (next != null) {
                        Collection var102 = var360;
                        int $i$a$_let_AircraftLoadoutScreen$render$12$4$1 = 0;
                        List var105 = this.companionLines(mount, next);
                        var332 = this;
                        var360 = var102;
                        var10002 = var105;
                        if (var105 != null) {
                           break label1251;
                        }
                     }

                     String var366 = planRefusal;
                     if (planRefusal == null) {
                        var366 = "Invalid equipment combination";
                     }

                     var10002 = CollectionsKt.listOf(Component.literal(var366).withStyle(ChatFormatting.RED));
                  }

                  Collection var361 = CollectionsKt.plus(CollectionsKt.plus(CollectionsKt.plus(var360, var10002), mirrorHint), this.helmetLines(var293));
                  Iterable var321 = this.performanceLines(var293);
                  Collection var323 = var361;
                  AircraftLoadoutScreen var103 = (AircraftLoadoutScreen)var332;
                  int $i$f$map = 0;
                  var destination$iv$ivxxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var321, 10));
                  int $i$f$mapTox = 0;

                  for (Object item$iv$iv : var321) {
                     AircraftStorePerformanceText.Line it = (AircraftStorePerformanceText.Line)item$iv$iv;
                     int $i$a$_map_AircraftLoadoutScreen$render$12$4$2 = 0;
                     destination$iv$ivxxxx.add(it.component().copy().withStyle(it.getKnown() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
                  }

                  List var325 = (List)destination$iv$ivxxxx;
                  Collection var362 = CollectionsKt.plus(var323, var325);
                  if (fits) {
                     var10002 = CollectionsKt.emptyList();
                  } else {
                     String var368 = (String)CollectionsKt.firstOrNull(this.state.loadoutErrors(choices, counts));
                     if (var368 == null) {
                        var368 = planRefusal;
                        if (planRefusal == null) {
                           var368 = "Payload or station limit exceeded";
                        }
                     }

                     var10002 = CollectionsKt.listOf(Component.literal(var368).withStyle(ChatFormatting.RED));
                  }

                  var103.hovered = CollectionsKt.plus(
                     CollectionsKt.plus(
                        CollectionsKt.plus(var362, var10002),
                        ammo != null
                           ? CollectionsKt.listOf(
                              Component.literal("Munitions: " + rounds + " × " + this.ammoName(ammo) + " · you have " + this.owned(ammo))
                                 .withStyle(ChatFormatting.GRAY)
                           )
                           : (
                              !Intrinsics.areEqual(var293.getCategory(), "GUN_POD")
                                    && !Intrinsics.areEqual(var293.getCategory(), "ROCKET_POD")
                                    && !Intrinsics.areEqual(var293.getCategory(), "MISSILE_LAUNCHER")
                                 ? CollectionsKt.emptyList()
                                 : CollectionsKt.listOf(Component.literal("Pod ammunition reloads from the aircraft inventory").withStyle(ChatFormatting.GRAY))
                           )
                     ),
                     this.quoteLines(quote)
                  );
                  this.nextHoverStatus = this.quoteStatus(quote);
               }

               AircraftStoreView _store = (AircraftStoreView)store;
               this.hits.add(new AircraftLoadoutScreen.Hit(ix, iy, 18, 18, () -> AircraftLoadoutScreen.render$lambda$154$lambda$142$lambda$141(this, mount, _store)));
            }

            String emptyRefusal;
            label949: {
               $i$f$filterToxx = gridY + 18 * rows + 6;
               AircraftLoadoutZonePlanner.StationProposalResult emptyRes = AircraftLoadoutZonePlanner.planStationEdit$default(
                  AircraftLoadoutZonePlanner.INSTANCE, this.state, mount, null, Screen.hasShiftDown(), null, 16, null
               );
               emptyNext = (
                        emptyRes instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned
                           ? (AircraftLoadoutZonePlanner.StationProposalResult.Planned)emptyRes
                           : null
                     )
                     != null
                  ? (emptyRes instanceof AircraftLoadoutZonePlanner.StationProposalResult.Planned
                        ? (AircraftLoadoutZonePlanner.StationProposalResult.Planned)emptyRes
                        : null)
                     .getProposal()
                  : null;
               emptyRefusal = (
                        emptyRes instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused
                           ? (AircraftLoadoutZonePlanner.StationProposalResult.Refused)emptyRes
                           : null
                     )
                     != null
                  ? (emptyRes instanceof AircraftLoadoutZonePlanner.StationProposalResult.Refused
                        ? (AircraftLoadoutZonePlanner.StationProposalResult.Refused)emptyRes
                        : null)
                     .getReason()
                  : null;
               if (emptyNext != null) {
                  var363 = ((AircraftLoadoutZonePlanner.StationProposal)emptyNext).getChoices();
                  if (var363 != null) {
                     break label949;
                  }
               }

               var363 = MapsKt.minus(this.state.getSelections(), mount.getId());
            }

            Map var369;
            label944: {
               if (emptyNext != null) {
                  var369 = ((AircraftLoadoutZonePlanner.StationProposal)emptyNext).getCounts();
                  if (var369 != null) {
                     break label944;
                  }
               }

               var369 = MapsKt.minus(this.state.getCounts(), mount.getId());
            }

            AircraftLoadoutScreen.Quote emptyQuote = this.quote((Map<String, String>)var363, var369);
            var $this$any$iv = mount.getAllowed();
            int $i$f$any = 0;
            boolean var346;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var346 = false;
            } else {
               label1358: {
                  for (Object element$iv : $this$any$iv) {
                     String it = (String)element$iv;
                     int $i$a$_any_AircraftLoadoutScreen$render$12$turret$1 = 0;
                     var332 = this.state.getStores().get(it);
                     if (Intrinsics.areEqual(var332 != null ? ((AircraftStoreView)var332).getCategory() : null, "GUN_TURRET")) {
                        var346 = true;
                        break label1358;
                     }
                  }

                  var346 = false;
               }
            }

            boolean turret = var346;
            button$default(
               this,
               g,
               "Empty",
               x + 6,
               $i$f$filterToxx,
               48,
               mx,
               my,
               this.editable()
                  && !turret
                  && emptyNext != null
                  && this.state.loadoutErrors(((AircraftLoadoutZonePlanner.StationProposal)emptyNext).getChoices(), ((AircraftLoadoutZonePlanner.StationProposal)emptyNext).getCounts()).isEmpty()
                  && emptyQuote.getAffordable(),
               0,
               controlHeight,
               () -> AircraftLoadoutScreen.render$lambda$154$lambda$144(this, mount),
               () -> AircraftLoadoutScreen.render$lambda$154$lambda$145(this, mount),
               256,
               null
            );
            this.hover(
               mx, my, x + 6, $i$f$filterToxx, 48, controlHeight, emptyQuote, turret ? "The turret always carries one of its fits" : "Empty this station"
            );
            int var295 = x + 6;
            if ((mx < x + 54 ? var295 <= mx : false) && ($i$f$filterToxx <= my ? my < $i$f$filterToxx + controlHeight : false)) {
               if (emptyNext != null) {
                  List var364 = this.hovered;
                  if (this.hovered == null) {
                     var364 = CollectionsKt.emptyList();
                  }

                  this.hovered = CollectionsKt.plus(var364, this.companionLines(mount, ((AircraftLoadoutZonePlanner.StationProposal)emptyNext)));
               } else if (emptyRefusal != null) {
                  List var365 = this.hovered;
                  if (this.hovered == null) {
                     var365 = CollectionsKt.emptyList();
                  }

                  this.hovered = CollectionsKt.plus(var365, Component.literal(emptyRefusal).withStyle(ChatFormatting.RED));
               }
            }

            button$default(
               this,
               g,
               "<",
               x + 58,
               $i$f$filterToxx,
               20,
               mx,
               my,
               this.page > 0,
               0,
               controlHeight,
               null,
               () -> AircraftLoadoutScreen.render$lambda$154$lambda$146(this),
               1280,
               null
            );
            button$default(
               this,
               g,
               ">",
               x + 82,
               $i$f$filterToxx,
               20,
               mx,
               my,
               (this.page + 1) * perPage < options.size(),
               0,
               controlHeight,
               null,
               () -> AircraftLoadoutScreen.render$lambda$154$lambda$147(this),
               1280,
               null
            );
            button$default(
               this,
               g,
               "Done",
               x + pw - 48,
               $i$f$filterToxx,
               42,
               mx,
               my,
               false,
               0,
               controlHeight,
               null,
               () -> AircraftLoadoutScreen.render$lambda$154$lambda$148(this),
               1408,
               null
            );
            if (bayControls) {
               int var351 = 0;
               Object var349 = null;
               int maxCopies;
               label912: {
                  store = this.state.getStores().get(this.state.getSelections().get(mount.getId()));
                  var332 = this.state.getCounts().get(mount.getId());
                  $i$f$any = var332 != null ? ((Number)var332).intValue() : 1;
                  maxCopies = store != null ? this.state.maxCopies(mount, (AircraftStoreView)store) : 1;
                  if (this.activeBayDrag != null) {
                     AircraftLoadoutScreen.ActiveBayDrag var306 = this.activeBayDrag;
                     int $i$a$_takeIf_AircraftLoadoutScreen$render$12$displayCopies$1 = 0;
                     AircraftLoadoutScreen.ActiveBayDrag var348 = Intrinsics.areEqual(var306.getMount().getId(), mount.getId()) ? var306 : null;
                     if (var348 != null) {
                        var349 = var348.getCopies();
                        break label912;
                     }
                  }

                  var349 = $i$f$any;
               }

               int displayCopies;
               int countY;
               label906: {
                  displayCopies = ((Number)var349).intValue();
                  countY = $i$f$filterToxx + controlHeight + controlGap;
                  if (store != null) {
                     var332 = ((AircraftStoreView)store).getCapacity();
                     if (var332 != null) {
                        var351 = ((Number)var332).intValue();
                        break label906;
                     }
                  }

                  var351 = 1;
               }

               int cap = var351;
               String label = store == null ? "Select a store above" : "Bay load: " + displayCopies * cap + " / " + maxCopies * cap;
               g.drawString(super.font, label, x + 7, countY + 2, -13619152, false);
               int sliderY = countY + 13;
               AircraftLoadoutScreen.Quote less = store != null && $i$f$any > 1
                  ? this.quote(this.state.getSelections(), MapsKt.plus(this.state.getCounts(), TuplesKt.to(mount.getId(), $i$f$any - 1)))
                  : null;
               AircraftLoadoutScreen.Quote more = store != null && $i$f$any < maxCopies
                  ? this.quote(this.state.getSelections(), MapsKt.plus(this.state.getCounts(), TuplesKt.to(mount.getId(), $i$f$any + 1)))
                  : null;
               String lessRefusal = store != null ? this.bayCountRefusal(mount, (AircraftStoreView)store, $i$f$any - 1) : "Select a store for " + mount.getName() + " first";
               String moreRefusal = store != null ? this.bayCountRefusal(mount, (AircraftStoreView)store, $i$f$any + 1) : "Select a store for " + mount.getName() + " first";
               button$default(
                  this,
                  g,
                  "−",
                  x + 6,
                  sliderY,
                  18,
                  mx,
                  my,
                  this.editable() && lessRefusal == null,
                  0,
                  controlHeight,
                  () -> AircraftLoadoutScreen.render$lambda$154$lambda$150(this, mount),
                  () -> AircraftLoadoutScreen.render$lambda$154$lambda$151(this, mount),
                  256,
                  null
               );
               this.hover(mx, my, x + 6, sliderY, 18, controlHeight, less, "One fewer in this bay");
               button$default(
                  this,
                  g,
                  "+",
                  x + pw - 24,
                  sliderY,
                  18,
                  mx,
                  my,
                  this.editable() && moreRefusal == null,
                  0,
                  controlHeight,
                  () -> AircraftLoadoutScreen.render$lambda$154$lambda$152(this, mount),
                  () -> AircraftLoadoutScreen.render$lambda$154$lambda$153(this, mount),
                  256,
                  null
               );
               if (more != null) {
                  this.hover(mx, my, x + pw - 24, sliderY, 18, controlHeight, more, "One more in this bay");
               } else if (moreRefusal != null) {
                  int var314 = x + pw - 24;
                  if ((mx < x + pw - 6 ? var314 <= mx : false) && (sliderY <= my ? my < sliderY + controlHeight : false)) {
                     this.hovered = CollectionsKt.listOf(Component.literal(moreRefusal).withStyle(ChatFormatting.RED));
                     this.nextHoverStatus = moreRefusal;
                  }
               }

               int trackX = x + 28;
               int trackW = RangesKt.coerceAtLeast(pw - 56, 24);
               int grooveY = sliderY + 5;
               g.fill(trackX, grooveY, trackX + trackW, grooveY + 4, -13945536);
               if (store != null && maxCopies > 1) {
                  AircraftLoadoutZonePlanner.AffordableCap bayCap = this.baySliderCap(mount, ((AircraftStoreView)store), maxCopies);
                  if (bayCap.getMaxIndex() < maxCopies - 1) {
                     int capX = bayCap.getMaxIndex() < 0 ? trackX : trackX + MathKt.roundToInt((double)trackW * bayCap.getMaxIndex() / (maxCopies - 1));
                     g.fill(capX, grooveY, trackX + trackW, grooveY + 4, -2006246115);
                  }

                  double frac = (double)(displayCopies - 1) / (maxCopies - 1);
                  int fillWx = MathKt.roundToInt(trackW * frac);
                  if (fillWx > 0) {
                     g.fill(trackX, grooveY, trackX + fillWx, grooveY + 4, BOMB_BAY_CYAN);
                  }

                  int knobX = trackX + fillWx;
                  g.fill(knobX - 3, sliderY + 1, knobX + 3, sliderY + controlHeight - 1, -15195088);
                  g.fill(knobX - 2, sliderY + 2, knobX + 2, sliderY + controlHeight - 2, BOMB_BAY_CYAN_BRIGHT);
                  this.baySliderRegion = new AircraftLoadoutScreen.BaySliderRegion(mount, ((AircraftStoreView)store), maxCopies, trackX, sliderY, trackW, controlHeight);
               }
            }
         } else {
            var332 = null;
         }

         boolean hotbarVisible = barLayout != null
            && this.nameInput == null
            && !this.presetsOpen
            && ($this$filter$iv == null || ((Number)$this$filter$iv).intValue() <= barLayout.getY() - 2);
         if (hotbarVisible) {
            Collection var149 = this.uiPanelBounds;
            int[] var156 = new int[4];
            Intrinsics.checkNotNull(barLayout);
            var156[0] = barLayout.getX();
            var156[1] = barLayout.getY();
            var156[2] = barLayout.getWidth();
            var156[3] = barLayout.getHeight();
            var149.add(var156);
            this.renderHotbar(g, barLayout, mx, my);
         }

         String shiftCue = wingMassx.getHasMirrorMounts() ? " · Shift+Click: 1 wing" : "";
         String zoneCue = hasBombBay ? "Wings / Fuselage / Bomb Bay" : "Wings / Fuselage";
         String var353;
         if (this.pending) {
            var353 = "Fitting equipment…";
         } else if (!this.editable()) {
            var353 = "Stop on the ground to change equipment";
         } else if (this.hoverStatus != null) {
            var353 = this.hoverStatus;
            Intrinsics.checkNotNull(this.hoverStatus);
         } else {
            var353 = this.ammoExempt()
               ? zoneCue + " · Click pylon # · Drag aircraft to orbit · Scroll to zoom" + shiftCue + " · Creative"
               : zoneCue + " · Click pylon # · Drag aircraft to orbit · Scroll to zoom" + shiftCue;
         }

         String status = var353;
         g.drawCenteredString(super.font, super.font.plainSubstrByWidth(status, super.width - 16), super.width / 2, super.height - 13, ZONE_AMBER);
         EditBox var169 = this.nameInput;
         if (var169 != null) {
            int $i$a$_let_AircraftLoadoutScreen$render$13 = 0;
            this.hits.clear();
            g.fill(super.width / 2 - 88, 51, super.width / 2 + 88, 112, -266656205);
            g.drawString(super.font, "Preset name", super.width / 2 - 80, 53, -1);
            button$default(
               this,
               g,
               "Save",
               super.width / 2 - 30,
               88,
               60,
               mx,
               my,
               this.editable(),
               0,
               0,
               () -> AircraftLoadoutScreen.render$lambda$157$lambda$155(this),
               () -> AircraftLoadoutScreen.render$lambda$157$lambda$156(this),
               768,
               null
            );
         } else {
            var332 = null;
         }

         AircraftLoadoutScreen.Notice var170 = this.notice;
         if (var170 != null) {
            int $i$a$_let_AircraftLoadoutScreen$render$14 = 0;
            int maxNoticeW = RangesKt.coerceAtLeast(super.width - 28, 80);
            List lines = super.font.split((FormattedText)Component.literal(var170.getText()), maxNoticeW);
            Intrinsics.checkNotNull(lines);
            if (!lines.isEmpty()) {
               Iterator var207 = lines.iterator();
               if (!var207.hasNext()) {
                  throw new NoSuchElementException();
               }

               FormattedCharSequence it = (FormattedCharSequence)var207.next();
               int $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1 = 0;
               int var211 = super.font.width(it);

               while (var207.hasNext()) {
                  FormattedCharSequence itx = (FormattedCharSequence)var207.next();
                  int $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1x = 0;
                  $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1 = super.font.width(itx);
                  if (var211 < $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1) {
                     var211 = $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1;
                  }
               }

               int boxW = RangesKt.coerceAtMost(var211 + 14, super.width - 12);
               int lineH = super.font.lineHeight + 2;
               int boxH = lines.size() * lineH + 6;
               int var355;
               if (hotbarVisible) {
                  Intrinsics.checkNotNull(barLayout);
                  var355 = barLayout.getY() - 4;
               } else {
                  var355 = super.height - 16;
               }

               $i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1 = var355;
               int boxY = RangesKt.coerceAtLeast($i$a$_maxOf_AircraftLoadoutScreen$render$14$widest$1 - boxH, 52);
               int boxX = (super.width - boxW) / 2;
               int border = var170.getError() ? -570469035 : -1148410694;
               int fill = var170.getError() ? -299168238 : -300803034;
               int textColor = var170.getError() ? -43691 : -1;
               this.drawBorderedBox(g, boxX, boxY, boxW, boxH, fill, border);
               Iterable $this$forEachIndexed$iv = lines;
               int $i$f$forEachIndexed = 0;
               int index$iv = 0;

               for (Object item$iv : $this$forEachIndexed$iv) {
                  int var250 = index$iv++;
                  if (var250 < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }

                  FormattedCharSequence var251 = (FormattedCharSequence)item$iv;
                  int $i$a$_forEachIndexed_AircraftLoadoutScreen$render$14$1 = 0;
                  int ly = boxY + 4 + var250 * lineH;
                  int lx = boxX + (boxW - super.font.width(var251)) / 2;
                  g.drawString(super.font, var251, lx, ly, textColor, true);
               }
            }
         } else {
            var332 = null;
         }

         this.publishHologramState();
         super.render(g, mx, my, partial);
         List var171 = this.hovered;
         if (var171 != null) {
            int $i$a$_let_AircraftLoadoutScreen$render$15 = 0;
            g.renderComponentTooltip(super.font, var171, mx, my);
         } else {
            var332 = null;
         }
      }
   }

   private static final Vec3 cameraFit$toWorld(Matrix4d transform, Vec3 local) {
      Vector3d it = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
      int $i$a$_let_AircraftLoadoutScreen$cameraFit$toWorld$1 = 0;
      return new Vec3(it.x, it.y, it.z);
   }

   private static final Double cameraFit$lambda$14(AircraftLoadoutScreen this$0, VehicleEntity $vehicle, Vec3 $center, Vec3 eye) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($center, "$center");
      Intrinsics.checkNotNullParameter(eye, "eye");
      return this$0.blockedDistance($vehicle, $center, eye);
   }

   private static final boolean obstructionTop$solid(Level level, BlockPos pos) {
      return !level.getBlockState(pos).getCollisionShape((BlockGetter)level, pos).isEmpty();
   }

   private static final String bayCountRefusal$lambda$44(AircraftLoadoutScreen this$0, Map choices, Map counts) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(counts, "counts");
      AircraftLoadoutScreen.Quote q = this$0.quote(choices, counts);
      return q.getAffordable() ? null : this$0.quoteStatus(q);
   }

   private static final String baySliderCap$lambda$45(AircraftLoadoutScreen this$0, AircraftMountView $mount, AircraftStoreView $store, int c) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      Intrinsics.checkNotNullParameter($store, "$store");
      return this$0.bayCountRefusal($mount, $store, c);
   }

   private static final Integer savePrompt$lambda$54(int it) {
      return it + 1;
   }

   private static final Unit zonePillButton$lambda$75(AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.LoadoutZone $zone) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($zone, "$zone");
      this$0.openZone($zone);
      return Unit.INSTANCE;
   }

   private static final Unit zonePillButton$lambda$76(AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.LoadoutZone $zone) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($zone, "$zone");
      String var10001 = this$0.state.getDefinition().getName();
      String var10002 = $zone.getLabel().toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10002, "toLowerCase(...)");
      this$0.notify(var10001 + " has no " + var10002 + " stations.", true);
      return Unit.INSTANCE;
   }

   private static final Unit renderHotbar$lambda$79$lambda$78(AircraftLoadoutScreen this$0, AircraftLoadoutHotbar.BarLayout $bar) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($bar, "$bar");
      this$0.hotbarPage = RangesKt.coerceAtLeast($bar.getPage() - 1, 0);
      return Unit.INSTANCE;
   }

   private static final Unit renderHotbar$lambda$81$lambda$80(AircraftLoadoutScreen this$0, AircraftLoadoutHotbar.BarLayout $bar) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($bar, "$bar");
      this$0.hotbarPage = RangesKt.coerceAtMost($bar.getPage() + 1, $bar.getPageCount() - 1);
      return Unit.INSTANCE;
   }

   private static final Unit renderHotbar$lambda$82(AircraftLoadoutScreen this$0, AircraftLoadoutHotbar.Slot $slot) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($slot, "$slot");
      this$0.selectStation($slot.getMount().getId());
      return Unit.INSTANCE;
   }

   private static final Unit renderZoneDrawer$lambda$88(
      AircraftLoadoutScreen this$0,
      AircraftLoadoutZonePlanner.ClearZoneResult $clearRes,
      AircraftLoadoutZonePlanner.LoadoutZone $zone,
      AircraftLoadoutScreen.Quote $clearQuote
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($clearRes, "$clearRes");
      Intrinsics.checkNotNullParameter($zone, "$zone");
      String var10000 = this$0.notEditableReason();
      if (var10000 == null) {
         if (Intrinsics.areEqual($clearRes, AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty.INSTANCE)) {
            var10000 = $zone.getLabel() + " is already empty";
         } else if ($clearRes instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Refused) {
            var10000 = ((AircraftLoadoutZonePlanner.ClearZoneResult.Refused)$clearRes).getReason();
         } else {
            label37: {
               if (!($clearRes instanceof AircraftLoadoutZonePlanner.ClearZoneResult.Planned)) {
                  throw new NoWhenBranchMatchedException();
               }

               if ($clearQuote != null) {
                  int $i$a$_takeIf_AircraftLoadoutScreen$renderZoneDrawer$1$reason$1 = 0;
                  AircraftLoadoutScreen.Quote var11 = !$clearQuote.getAffordable() ? $clearQuote : null;
                  if (var11 != null) {
                     AircraftLoadoutScreen.Quote p0 = var11;
                     int $i$a$_let_AircraftLoadoutScreen$renderZoneDrawer$1$reason$2 = 0;
                     var10000 = this$0.quoteStatus(p0);
                     if (var10000 != null) {
                        break label37;
                     }
                  }
               }

               var10000 = "Cannot clear " + $zone.getLabel();
            }
         }
      }

      String reason = var10000;
      this$0.notify(reason, true);
      return Unit.INSTANCE;
   }

   private static final CharSequence renderZoneDrawer$lambda$90$lambda$89(AircraftLoadoutZonePlanner.OutsideChange it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.describe();
   }

   private static final Unit renderZoneDrawer$lambda$90(
      AircraftLoadoutZonePlanner.ClearZoneResult.Planned $clearPlanned, AircraftLoadoutScreen this$0, List $outside
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($outside, "$outside");
      if ($clearPlanned != null && submit$default(this$0, "APPLY", $clearPlanned.getChoices(), $clearPlanned.getCounts(), null, 8, null) && !$outside.isEmpty()
         )
       {
         this$0.notify(
            CollectionsKt.joinToString($outside, "; ", "", "", -1, "...", AircraftLoadoutScreen::renderZoneDrawer$lambda$90$lambda$89),
            false
         );
      }

      return Unit.INSTANCE;
   }

   private static final Unit renderZoneDrawer$lambda$92(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.openZone(null);
      return Unit.INSTANCE;
   }

   private static final Unit renderZoneDrawer$lambda$95(AircraftLoadoutScreen this$0, AircraftLoadoutTab $t) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($t, "$t");
      this$0.zoneTab = $t;
      this$0.zoneSubTab = null;
      this$0.zoneScroll = 0;
      return Unit.INSTANCE;
   }

   private static final Unit renderZoneDrawer$lambda$98(AircraftLoadoutScreen this$0, AircraftTargetingSubTab $st) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($st, "$st");
      this$0.zoneSubTab = $st;
      this$0.zoneScroll = 0;
      return Unit.INSTANCE;
   }

   private static final Unit renderSliderRow$lambda$104(AircraftLoadoutScreen this$0, String $reason) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($reason, "$reason");
      String var10001 = this$0.notEditableReason();
      if (var10001 == null) {
         var10001 = $reason;
      }

      this$0.notify(var10001, true);
      return Unit.INSTANCE;
   }

   private static final Unit renderSliderRow$lambda$106(
      AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.SliderOption $option, AircraftLoadoutZonePlanner.SliderStep $prevStep
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($option, "$option");
      Intrinsics.checkNotNullParameter($prevStep, "$prevStep");
      String var10000 = this$0.notEditableReason();
      if (var10000 != null) {
         String it = var10000;
         int $i$a$_let_AircraftLoadoutScreen$renderSliderRow$2$1 = 0;
         this$0.notify(it, true);
      } else if ($option.getCurrentStepIndex() == 0) {
         this$0.notify("Already at 0 for " + $option.getStore().getName(), true);
      } else {
         this$0.applySliderStep($prevStep);
      }

      return Unit.INSTANCE;
   }

   private static final Unit renderSliderRow$lambda$107(AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.SliderStep $prevStep) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($prevStep, "$prevStep");
      this$0.applySliderStep($prevStep);
      return Unit.INSTANCE;
   }

   private static final Unit renderSliderRow$lambda$109(
      AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.SliderOption $option, AircraftLoadoutZonePlanner.SliderStep $nextStep
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($option, "$option");
      Intrinsics.checkNotNullParameter($nextStep, "$nextStep");
      String var10000 = this$0.notEditableReason();
      if (var10000 != null) {
         String it = var10000;
         int $i$a$_let_AircraftLoadoutScreen$renderSliderRow$4$1 = 0;
         this$0.notify(it, true);
      } else if ($option.getCurrentStepIndex() >= CollectionsKt.getLastIndex($option.getSteps())) {
         String var10001 = $option.getLimitReason();
         if (var10001 == null) {
            var10001 = "Already at maximum (" + $option.getMaxTotal() + ") for " + $option.getStore().getName();
         }

         this$0.notify(var10001, true);
      } else {
         this$0.applySliderStep($nextStep);
      }

      return Unit.INSTANCE;
   }

   private static final Unit renderSliderRow$lambda$110(AircraftLoadoutScreen this$0, AircraftLoadoutZonePlanner.SliderStep $nextStep) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($nextStep, "$nextStep");
      this$0.applySliderStep($nextStep);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$114(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.notify("Still fitting the last change", true);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$115(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.savePrompt();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$116(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.notify("Still fitting the last change", true);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$117(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.presetsOpen = !this$0.presetsOpen;
      this$0.selectedMount = null;
      this$0.activeZone = null;
      this$0.publishHologramState();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$118(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.resetOrbit();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$119(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.onClose();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$122(AircraftLoadoutScreen this$0, AircraftLoadoutLayout.Anchor $anchor) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($anchor, "$anchor");
      this$0.selectStation($anchor.getId());
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$127$lambda$125(AircraftLoadoutScreen this$0, AircraftLoadoutScreen.Quote $quote, String $name) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($name, "$name");
      String var10000 = this$0.notEditableReason();
      if (var10000 == null) {
         label26: {
            if ($quote != null) {
               int $i$a$_takeIf_AircraftLoadoutScreen$render$8$1$reason$1 = 0;
               AircraftLoadoutScreen.Quote var8 = !$quote.getAffordable() ? $quote : null;
               if (var8 != null) {
                  AircraftLoadoutScreen.Quote p0 = var8;
                  $i$a$_takeIf_AircraftLoadoutScreen$render$8$1$reason$1 = 0;
                  var10000 = this$0.quoteStatus(p0);
                  break label26;
               }
            }

            var10000 = null;
         }

         if (var10000 == null) {
            var10000 = "Cannot load preset " + $name;
         }
      }

      String reason = var10000;
      this$0.notify(reason, true);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$127$lambda$126(AircraftLoadoutScreen this$0, String $name) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($name, "$name");
      if (submit$default(this$0, "LOAD_PRESET", null, null, $name, 6, null)) {
         this$0.presetsOpen = false;
      }

      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$128(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var1 = this$0.page;
      this$0.page = var1 + -1;
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$129(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var1 = this$0.page++;
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$134(AircraftLoadoutScreen this$0, TabPlace $place) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($place, "$place");
      this$0.tab = $place.getTab();
      this$0.subTab = null;
      this$0.page = 0;
      return Unit.INSTANCE;
   }

   private static final CharSequence render$lambda$154$lambda$136(AircraftLoadoutHotbar.Station it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return String.valueOf(it.getNumber());
   }

   private static final Unit render$lambda$154$lambda$137(AircraftLoadoutScreen this$0, SubPlace $sp) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($sp, "$sp");
      this$0.subTab = $sp.getSt();
      this$0.page = 0;
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$142$lambda$141(AircraftLoadoutScreen this$0, AircraftMountView $mount, AircraftStoreView $store) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      Intrinsics.checkNotNullParameter($store, "$store");
      this$0.choose($mount, $store);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$144(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.choose($mount, null);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$145(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.choose($mount, null);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$146(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var1 = this$0.page;
      this$0.page = var1 + -1;
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$147(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var1 = this$0.page++;
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$148(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.selectedMount = null;
      this$0.activeBayDrag = null;
      this$0.cachedFitKey = null;
      this$0.publishHologramState();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$150(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.changeBayCount($mount, -1);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$151(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.changeBayCount($mount, -1);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$152(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.changeBayCount($mount, 1);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$154$lambda$153(AircraftLoadoutScreen this$0, AircraftMountView $mount) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($mount, "$mount");
      this$0.changeBayCount($mount, 1);
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$157$lambda$155(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.saveNamed();
      return Unit.INSTANCE;
   }

   private static final Unit render$lambda$157$lambda$156(AircraftLoadoutScreen this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.saveNamed();
      return Unit.INSTANCE;
   }

      private static final class ActiveBayDrag {
      @NotNull
      private final AircraftMountView mount;
      @NotNull
      private final AircraftStoreView store;
      private final int maxCopies;
      private final int trackX;
      private final int trackW;
      private int copies;

      public ActiveBayDrag(@NotNull AircraftMountView mount, @NotNull AircraftStoreView store, int maxCopies, int trackX, int trackW, int copies) {
         super();
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(store, "store");
         this.mount = mount;
         this.store = store;
         this.maxCopies = maxCopies;
         this.trackX = trackX;
         this.trackW = trackW;
         this.copies = copies;
      }

      @NotNull
      public final AircraftMountView getMount() {
         return this.mount;
      }

      @NotNull
      public final AircraftStoreView getStore() {
         return this.store;
      }

      public final int getMaxCopies() {
         return this.maxCopies;
      }

      public final int getTrackX() {
         return this.trackX;
      }

      public final int getTrackW() {
         return this.trackW;
      }

      public final int getCopies() {
         return this.copies;
      }

      public final void setCopies(int var1) {
         this.copies = var1;
      }

      @NotNull
      public final AircraftMountView component1() {
         return this.mount;
      }

      @NotNull
      public final AircraftStoreView component2() {
         return this.store;
      }

      public final int component3() {
         return this.maxCopies;
      }

      public final int component4() {
         return this.trackX;
      }

      public final int component5() {
         return this.trackW;
      }

      public final int component6() {
         return this.copies;
      }

      @NotNull
      public final AircraftLoadoutScreen.ActiveBayDrag copy(
         @NotNull AircraftMountView mount, @NotNull AircraftStoreView store, int maxCopies, int trackX, int trackW, int copies
      ) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(store, "store");
         return new AircraftLoadoutScreen.ActiveBayDrag(mount, store, maxCopies, trackX, trackW, copies);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.ActiveBayDrag copy$default(
         AircraftLoadoutScreen.ActiveBayDrag var0,
         AircraftMountView var1,
         AircraftStoreView var2,
         int var3,
         int var4,
         int var5,
         int var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.mount;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.store;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.maxCopies;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.trackX;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.trackW;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.copies;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "ActiveBayDrag(mount="
            + this.mount
            + ", store="
            + this.store
            + ", maxCopies="
            + this.maxCopies
            + ", trackX="
            + this.trackX
            + ", trackW="
            + this.trackW
            + ", copies="
            + this.copies
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mount.hashCode();
         result = result * 31 + this.store.hashCode();
         result = result * 31 + Integer.hashCode(this.maxCopies);
         result = result * 31 + Integer.hashCode(this.trackX);
         result = result * 31 + Integer.hashCode(this.trackW);
         return result * 31 + Integer.hashCode(this.copies);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.ActiveBayDrag var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mount, var2.mount)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else if (this.maxCopies != var2.maxCopies) {
            return false;
         } else if (this.trackX != var2.trackX) {
            return false;
         } else {
            return this.trackW != var2.trackW ? false : this.copies == var2.copies;
         }
      }
   }

      private static final class ActiveZoneDrag {
      @NotNull
      private final String storeId;
      @NotNull
      private final AircraftLoadoutZonePlanner.SliderOption option;
      private final int trackX;
      private final int trackW;
      private int stepIndex;

      public ActiveZoneDrag(@NotNull String storeId, @NotNull AircraftLoadoutZonePlanner.SliderOption option, int trackX, int trackW, int stepIndex) {
         super();
         Intrinsics.checkNotNullParameter(storeId, "storeId");
         Intrinsics.checkNotNullParameter(option, "option");
         this.storeId = storeId;
         this.option = option;
         this.trackX = trackX;
         this.trackW = trackW;
         this.stepIndex = stepIndex;
      }

      @NotNull
      public final String getStoreId() {
         return this.storeId;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderOption getOption() {
         return this.option;
      }

      public final int getTrackX() {
         return this.trackX;
      }

      public final int getTrackW() {
         return this.trackW;
      }

      public final int getStepIndex() {
         return this.stepIndex;
      }

      public final void setStepIndex(int var1) {
         this.stepIndex = var1;
      }

      @NotNull
      public final String component1() {
         return this.storeId;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderOption component2() {
         return this.option;
      }

      public final int component3() {
         return this.trackX;
      }

      public final int component4() {
         return this.trackW;
      }

      public final int component5() {
         return this.stepIndex;
      }

      @NotNull
      public final AircraftLoadoutScreen.ActiveZoneDrag copy(
         @NotNull String storeId, @NotNull AircraftLoadoutZonePlanner.SliderOption option, int trackX, int trackW, int stepIndex
      ) {
         Intrinsics.checkNotNullParameter(storeId, "storeId");
         Intrinsics.checkNotNullParameter(option, "option");
         return new AircraftLoadoutScreen.ActiveZoneDrag(storeId, option, trackX, trackW, stepIndex);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.ActiveZoneDrag copy$default(
         AircraftLoadoutScreen.ActiveZoneDrag var0,
         String var1,
         AircraftLoadoutZonePlanner.SliderOption var2,
         int var3,
         int var4,
         int var5,
         int var6,
         Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.storeId;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.option;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.trackX;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.trackW;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.stepIndex;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "ActiveZoneDrag(storeId="
            + this.storeId
            + ", option="
            + this.option
            + ", trackX="
            + this.trackX
            + ", trackW="
            + this.trackW
            + ", stepIndex="
            + this.stepIndex
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.storeId.hashCode();
         result = result * 31 + this.option.hashCode();
         result = result * 31 + Integer.hashCode(this.trackX);
         result = result * 31 + Integer.hashCode(this.trackW);
         return result * 31 + Integer.hashCode(this.stepIndex);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.ActiveZoneDrag var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.storeId, var2.storeId)) {
            return false;
         } else if (!Intrinsics.areEqual(this.option, var2.option)) {
            return false;
         } else if (this.trackX != var2.trackX) {
            return false;
         } else {
            return this.trackW != var2.trackW ? false : this.stepIndex == var2.stepIndex;
         }
      }
   }

      private static final class BaySliderRegion {
      @NotNull
      private final AircraftMountView mount;
      @NotNull
      private final AircraftStoreView store;
      private final int maxCopies;
      private final int trackX;
      private final int trackY;
      private final int trackW;
      private final int trackH;

      public BaySliderRegion(@NotNull AircraftMountView mount, @NotNull AircraftStoreView store, int maxCopies, int trackX, int trackY, int trackW, int trackH) {
         super();
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(store, "store");
         this.mount = mount;
         this.store = store;
         this.maxCopies = maxCopies;
         this.trackX = trackX;
         this.trackY = trackY;
         this.trackW = trackW;
         this.trackH = trackH;
      }

      @NotNull
      public final AircraftMountView getMount() {
         return this.mount;
      }

      @NotNull
      public final AircraftStoreView getStore() {
         return this.store;
      }

      public final int getMaxCopies() {
         return this.maxCopies;
      }

      public final int getTrackX() {
         return this.trackX;
      }

      public final int getTrackY() {
         return this.trackY;
      }

      public final int getTrackW() {
         return this.trackW;
      }

      public final int getTrackH() {
         return this.trackH;
      }

      public final boolean contains(double px, double py) {
         return px >= this.trackX - 3 && py >= this.trackY - 3 && px < this.trackX + this.trackW + 3 && py < this.trackY + this.trackH + 3;
      }

      public final int copiesFor(double px) {
         if (this.maxCopies <= 1) {
            return 1;
         } else {
            double frac = RangesKt.coerceIn((px - this.trackX) / RangesKt.coerceAtLeast(this.trackW, 1), 0.0, 1.0);
            return RangesKt.coerceIn(1 + MathKt.roundToInt(frac * (this.maxCopies - 1)), 1, this.maxCopies);
         }
      }

      @NotNull
      public final AircraftMountView component1() {
         return this.mount;
      }

      @NotNull
      public final AircraftStoreView component2() {
         return this.store;
      }

      public final int component3() {
         return this.maxCopies;
      }

      public final int component4() {
         return this.trackX;
      }

      public final int component5() {
         return this.trackY;
      }

      public final int component6() {
         return this.trackW;
      }

      public final int component7() {
         return this.trackH;
      }

      @NotNull
      public final AircraftLoadoutScreen.BaySliderRegion copy(
         @NotNull AircraftMountView mount, @NotNull AircraftStoreView store, int maxCopies, int trackX, int trackY, int trackW, int trackH
      ) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(store, "store");
         return new AircraftLoadoutScreen.BaySliderRegion(mount, store, maxCopies, trackX, trackY, trackW, trackH);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.BaySliderRegion copy$default(
         AircraftLoadoutScreen.BaySliderRegion var0,
         AircraftMountView var1,
         AircraftStoreView var2,
         int var3,
         int var4,
         int var5,
         int var6,
         int var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.mount;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.store;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.maxCopies;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.trackX;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.trackY;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.trackW;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.trackH;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "BaySliderRegion(mount="
            + this.mount
            + ", store="
            + this.store
            + ", maxCopies="
            + this.maxCopies
            + ", trackX="
            + this.trackX
            + ", trackY="
            + this.trackY
            + ", trackW="
            + this.trackW
            + ", trackH="
            + this.trackH
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.mount.hashCode();
         result = result * 31 + this.store.hashCode();
         result = result * 31 + Integer.hashCode(this.maxCopies);
         result = result * 31 + Integer.hashCode(this.trackX);
         result = result * 31 + Integer.hashCode(this.trackY);
         result = result * 31 + Integer.hashCode(this.trackW);
         return result * 31 + Integer.hashCode(this.trackH);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.BaySliderRegion var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.mount, var2.mount)) {
            return false;
         } else if (!Intrinsics.areEqual(this.store, var2.store)) {
            return false;
         } else if (this.maxCopies != var2.maxCopies) {
            return false;
         } else if (this.trackX != var2.trackX) {
            return false;
         } else if (this.trackY != var2.trackY) {
            return false;
         } else {
            return this.trackW != var2.trackW ? false : this.trackH == var2.trackH;
         }
      }
   }

      private static final class Companion {
      private Companion() {
      }

      public final int getBUTTON_TEXT() {
         return AircraftLoadoutScreen.BUTTON_TEXT;
      }

      public final int getOCCUPIED_STATION_TEXT() {
         return AircraftLoadoutScreen.OCCUPIED_STATION_TEXT;
      }

      public final int getBOMB_BAY_CYAN() {
         return AircraftLoadoutScreen.BOMB_BAY_CYAN;
      }

      public final int getBOMB_BAY_CYAN_BRIGHT() {
         return AircraftLoadoutScreen.BOMB_BAY_CYAN_BRIGHT;
      }

      public final int getZONE_AMBER() {
         return AircraftLoadoutScreen.ZONE_AMBER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class Hit {
      private final int x;
      private final int y;
      private final int w;
      private final int h;
      @NotNull
      private final Function0<Unit> action;

      public Hit(int x, int y, int w, int h, @NotNull Function0<Unit> action) {
         super();
         Intrinsics.checkNotNullParameter(action, "action");
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.action = action;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public final int getW() {
         return this.w;
      }

      public final int getH() {
         return this.h;
      }

      @NotNull
      public final Function0<Unit> getAction() {
         return this.action;
      }

      public final boolean contains(double px, double py) {
         return px >= this.x && py >= this.y && px < this.x + this.w && py < this.y + this.h;
      }

      public final int component1() {
         return this.x;
      }

      public final int component2() {
         return this.y;
      }

      public final int component3() {
         return this.w;
      }

      public final int component4() {
         return this.h;
      }

      @NotNull
      public final Function0<Unit> component5() {
         return this.action;
      }

      @NotNull
      public final AircraftLoadoutScreen.Hit copy(int x, int y, int w, int h, @NotNull Function0<Unit> action) {
         Intrinsics.checkNotNullParameter(action, "action");
         return new AircraftLoadoutScreen.Hit(x, y, w, h, action);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.Hit copy$default(
         AircraftLoadoutScreen.Hit var0, int var1, int var2, int var3, int var4, Function0 var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.y;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.w;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.h;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.action;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Hit(x=" + this.x + ", y=" + this.y + ", w=" + this.w + ", h=" + this.h + ", action=" + this.action + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.x);
         result = result * 31 + Integer.hashCode(this.y);
         result = result * 31 + Integer.hashCode(this.w);
         result = result * 31 + Integer.hashCode(this.h);
         return result * 31 + this.action.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.Hit var2)) {
            return false;
         } else if (this.x != var2.x) {
            return false;
         } else if (this.y != var2.y) {
            return false;
         } else if (this.w != var2.w) {
            return false;
         } else {
            return this.h != var2.h ? false : Intrinsics.areEqual(this.action, var2.action);
         }
      }
   }

      private static final class Notice {
      @NotNull
      private final String text;
      private final boolean error;
      private final int expiresAtTick;
      private boolean clickedAfter;

      public Notice(@NotNull String text, boolean error, int expiresAtTick, boolean clickedAfter) {
         super();
         Intrinsics.checkNotNullParameter(text, "text");
         this.text = text;
         this.error = error;
         this.expiresAtTick = expiresAtTick;
         this.clickedAfter = clickedAfter;
      }

      // $VF: synthetic method
      public Notice(String var1, boolean var2, int var3, boolean var4, int var5, DefaultConstructorMarker var6) {
      this(var1, var2, var3, ((var5 & 8) != 0 ? (false) : var4));
   }

      @NotNull
      public final String getText() {
         return this.text;
      }

      public final boolean getError() {
         return this.error;
      }

      public final int getExpiresAtTick() {
         return this.expiresAtTick;
      }

      public final boolean getClickedAfter() {
         return this.clickedAfter;
      }

      public final void setClickedAfter(boolean var1) {
         this.clickedAfter = var1;
      }

      @NotNull
      public final String component1() {
         return this.text;
      }

      public final boolean component2() {
         return this.error;
      }

      public final int component3() {
         return this.expiresAtTick;
      }

      public final boolean component4() {
         return this.clickedAfter;
      }

      @NotNull
      public final AircraftLoadoutScreen.Notice copy(@NotNull String text, boolean error, int expiresAtTick, boolean clickedAfter) {
         Intrinsics.checkNotNullParameter(text, "text");
         return new AircraftLoadoutScreen.Notice(text, error, expiresAtTick, clickedAfter);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.Notice copy$default(
         AircraftLoadoutScreen.Notice var0, String var1, boolean var2, int var3, boolean var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.text;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.error;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.expiresAtTick;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.clickedAfter;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Notice(text=" + this.text + ", error=" + this.error + ", expiresAtTick=" + this.expiresAtTick + ", clickedAfter=" + this.clickedAfter + ")";
      }

      @Override
      public int hashCode() {
         int result = this.text.hashCode();
         result = result * 31 + Boolean.hashCode(this.error);
         result = result * 31 + Integer.hashCode(this.expiresAtTick);
         return result * 31 + Boolean.hashCode(this.clickedAfter);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.Notice var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.text, var2.text)) {
            return false;
         } else if (this.error != var2.error) {
            return false;
         } else {
            return this.expiresAtTick != var2.expiresAtTick ? false : this.clickedAfter == var2.clickedAfter;
         }
      }
   }

      private static final class Orbit {
      private final float yawOffset;
      private final float pitch;

      public Orbit(float yawOffset, float pitch) {
         this.yawOffset = yawOffset;
         this.pitch = pitch;
      }

      public final float getYawOffset() {
         return this.yawOffset;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final float component1() {
         return this.yawOffset;
      }

      public final float component2() {
         return this.pitch;
      }

      @NotNull
      public final AircraftLoadoutScreen.Orbit copy(float yawOffset, float pitch) {
         return new AircraftLoadoutScreen.Orbit(yawOffset, pitch);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.Orbit copy$default(AircraftLoadoutScreen.Orbit var0, float var1, float var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.yawOffset;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.pitch;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Orbit(yawOffset=" + this.yawOffset + ", pitch=" + this.pitch + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.yawOffset);
         return result * 31 + Float.hashCode(this.pitch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.Orbit var2)) {
            return false;
         } else {
            return Float.compare(this.yawOffset, var2.yawOffset) != 0 ? false : Float.compare(this.pitch, var2.pitch) == 0;
         }
      }
   }

      private static final class Quote {
      @NotNull
      private final AircraftLoadoutCost.Plan plan;
      @NotNull
      private final List<AircraftLoadoutCost.Shortfall> missing;
      private final boolean exempt;

      public Quote(@NotNull AircraftLoadoutCost.Plan plan, @NotNull List<AircraftLoadoutCost.Shortfall> missing, boolean exempt) {
         super();
         Intrinsics.checkNotNullParameter(plan, "plan");
         Intrinsics.checkNotNullParameter(missing, "missing");
         this.plan = plan;
         this.missing = missing;
         this.exempt = exempt;
      }

      @NotNull
      public final AircraftLoadoutCost.Plan getPlan() {
         return this.plan;
      }

      @NotNull
      public final List<AircraftLoadoutCost.Shortfall> getMissing() {
         return this.missing;
      }

      public final boolean getExempt() {
         return this.exempt;
      }

      public final boolean getAffordable() {
         return this.exempt || this.missing.isEmpty();
      }

      @NotNull
      public final AircraftLoadoutCost.Plan component1() {
         return this.plan;
      }

      @NotNull
      public final List<AircraftLoadoutCost.Shortfall> component2() {
         return this.missing;
      }

      public final boolean component3() {
         return this.exempt;
      }

      @NotNull
      public final AircraftLoadoutScreen.Quote copy(
         @NotNull AircraftLoadoutCost.Plan plan, @NotNull List<AircraftLoadoutCost.Shortfall> missing, boolean exempt
      ) {
         Intrinsics.checkNotNullParameter(plan, "plan");
         Intrinsics.checkNotNullParameter(missing, "missing");
         return new AircraftLoadoutScreen.Quote(plan, missing, exempt);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.Quote copy$default(
         AircraftLoadoutScreen.Quote var0, AircraftLoadoutCost.Plan var1, List var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.plan;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.missing;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.exempt;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Quote(plan=" + this.plan + ", missing=" + this.missing + ", exempt=" + this.exempt + ")";
      }

      @Override
      public int hashCode() {
         int result = this.plan.hashCode();
         result = result * 31 + this.missing.hashCode();
         return result * 31 + Boolean.hashCode(this.exempt);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.Quote var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.plan, var2.plan)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.missing, var2.missing) ? false : this.exempt == var2.exempt;
         }
      }
   }

      private static final class SliderRegion {
      @NotNull
      private final String storeId;
      @NotNull
      private final AircraftLoadoutZonePlanner.SliderOption option;
      private final int trackX;
      private final int trackY;
      private final int trackW;
      private final int trackH;

      public SliderRegion(@NotNull String storeId, @NotNull AircraftLoadoutZonePlanner.SliderOption option, int trackX, int trackY, int trackW, int trackH) {
         super();
         Intrinsics.checkNotNullParameter(storeId, "storeId");
         Intrinsics.checkNotNullParameter(option, "option");
         this.storeId = storeId;
         this.option = option;
         this.trackX = trackX;
         this.trackY = trackY;
         this.trackW = trackW;
         this.trackH = trackH;
      }

      @NotNull
      public final String getStoreId() {
         return this.storeId;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderOption getOption() {
         return this.option;
      }

      public final int getTrackX() {
         return this.trackX;
      }

      public final int getTrackY() {
         return this.trackY;
      }

      public final int getTrackW() {
         return this.trackW;
      }

      public final int getTrackH() {
         return this.trackH;
      }

      public final boolean contains(double px, double py) {
         return px >= this.trackX - 3 && py >= this.trackY - 3 && px < this.trackX + this.trackW + 3 && py < this.trackY + this.trackH + 3;
      }

      public final int stepIndexFor(double px) {
         if (this.option.getSteps().size() <= 1) {
            return 0;
         } else {
            double frac = RangesKt.coerceIn((px - this.trackX) / RangesKt.coerceAtLeast(this.trackW, 1), 0.0, 1.0);
            return RangesKt.coerceIn(MathKt.roundToInt(frac * (this.option.getSteps().size() - 1)), 0, CollectionsKt.getLastIndex(this.option.getSteps()));
         }
      }

      @NotNull
      public final String component1() {
         return this.storeId;
      }

      @NotNull
      public final AircraftLoadoutZonePlanner.SliderOption component2() {
         return this.option;
      }

      public final int component3() {
         return this.trackX;
      }

      public final int component4() {
         return this.trackY;
      }

      public final int component5() {
         return this.trackW;
      }

      public final int component6() {
         return this.trackH;
      }

      @NotNull
      public final AircraftLoadoutScreen.SliderRegion copy(
         @NotNull String storeId, @NotNull AircraftLoadoutZonePlanner.SliderOption option, int trackX, int trackY, int trackW, int trackH
      ) {
         Intrinsics.checkNotNullParameter(storeId, "storeId");
         Intrinsics.checkNotNullParameter(option, "option");
         return new AircraftLoadoutScreen.SliderRegion(storeId, option, trackX, trackY, trackW, trackH);
      }

      // $VF: synthetic method
      public static AircraftLoadoutScreen.SliderRegion copy$default(
         AircraftLoadoutScreen.SliderRegion var0,
         String var1,
         AircraftLoadoutZonePlanner.SliderOption var2,
         int var3,
         int var4,
         int var5,
         int var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.storeId;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.option;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.trackX;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.trackY;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.trackW;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.trackH;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "SliderRegion(storeId="
            + this.storeId
            + ", option="
            + this.option
            + ", trackX="
            + this.trackX
            + ", trackY="
            + this.trackY
            + ", trackW="
            + this.trackW
            + ", trackH="
            + this.trackH
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.storeId.hashCode();
         result = result * 31 + this.option.hashCode();
         result = result * 31 + Integer.hashCode(this.trackX);
         result = result * 31 + Integer.hashCode(this.trackY);
         result = result * 31 + Integer.hashCode(this.trackW);
         return result * 31 + Integer.hashCode(this.trackH);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutScreen.SliderRegion var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.storeId, var2.storeId)) {
            return false;
         } else if (!Intrinsics.areEqual(this.option, var2.option)) {
            return false;
         } else if (this.trackX != var2.trackX) {
            return false;
         } else if (this.trackY != var2.trackY) {
            return false;
         } else {
            return this.trackW != var2.trackW ? false : this.trackH == var2.trackH;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[AircraftLoadoutZonePlanner.LoadoutZone.values().length];

         try {
            var0[AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AircraftLoadoutZonePlanner.LoadoutZone.WINGS.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }

   private static final class SubPlace {
            private final AircraftTargetingSubTab st;
            private final int x;
            private final int row;
            private final int w;

            public SubPlace(AircraftTargetingSubTab st, int x, int row, int w) {
               super();
               Intrinsics.checkNotNullParameter(st, "st");
               this.st = st;
               this.x = x;
               this.row = row;
               this.w = w;
            }

            public final AircraftTargetingSubTab getSt() {
               return this.st;
            }

            public final int getX() {
               return this.x;
            }

            public final int getRow() {
               return this.row;
            }

            public final int getW() {
               return this.w;
            }

            public final AircraftTargetingSubTab component1() {
               return this.st;
            }

            public final int component2() {
               return this.x;
            }

            public final int component3() {
               return this.row;
            }

            public final int component4() {
               return this.w;
            }

            public final SubPlace copy(AircraftTargetingSubTab st, int x, int row, int w) {
               Intrinsics.checkNotNullParameter(st, "st");
               return new SubPlace(st, x, row, w);
            }

            // $VF: synthetic method
            public static SubPlace copy$default(SubPlace var0, AircraftTargetingSubTab var1, int var2, int var3, int var4, int var5, Object var6) {
               if ((var5 & 1) != 0) {
                  var1 = var0.st;
               }

               if ((var5 & 2) != 0) {
                  var2 = var0.x;
               }

               if ((var5 & 4) != 0) {
                  var3 = var0.row;
               }

               if ((var5 & 8) != 0) {
                  var4 = var0.w;
               }

               return var0.copy(var1, var2, var3, var4);
            }

            @Override
            public String toString() {
               return "SubPlace(st=" + this.st + ", x=" + this.x + ", row=" + this.row + ", w=" + this.w + ")";
            }

            @Override
            public int hashCode() {
               int result = this.st.hashCode();
               result = result * 31 + Integer.hashCode(this.x);
               result = result * 31 + Integer.hashCode(this.row);
               return result * 31 + Integer.hashCode(this.w);
            }

            @Override
            public boolean equals(Object other) {
               if (this == other) {
                  return true;
               } else if (!(other instanceof SubPlace var2)) {
                  return false;
               } else if (this.st != var2.st) {
                  return false;
               } else if (this.x != var2.x) {
                  return false;
               } else {
                  return this.row != var2.row ? false : this.w == var2.w;
               }
            }
         }


   private static final class TabPlace {
            private final AircraftLoadoutTab tab;
            private final int x;
            private final int row;
            private final int w;

            public TabPlace(AircraftLoadoutTab tab, int x, int row, int w) {
               super();
               Intrinsics.checkNotNullParameter(tab, "tab");
               this.tab = tab;
               this.x = x;
               this.row = row;
               this.w = w;
            }

            public final AircraftLoadoutTab getTab() {
               return this.tab;
            }

            public final int getX() {
               return this.x;
            }

            public final int getRow() {
               return this.row;
            }

            public final int getW() {
               return this.w;
            }

            public final AircraftLoadoutTab component1() {
               return this.tab;
            }

            public final int component2() {
               return this.x;
            }

            public final int component3() {
               return this.row;
            }

            public final int component4() {
               return this.w;
            }

            public final TabPlace copy(AircraftLoadoutTab tab, int x, int row, int w) {
               Intrinsics.checkNotNullParameter(tab, "tab");
               return new TabPlace(tab, x, row, w);
            }

            // $VF: synthetic method
            public static TabPlace copy$default(TabPlace var0, AircraftLoadoutTab var1, int var2, int var3, int var4, int var5, Object var6) {
               if ((var5 & 1) != 0) {
                  var1 = var0.tab;
               }

               if ((var5 & 2) != 0) {
                  var2 = var0.x;
               }

               if ((var5 & 4) != 0) {
                  var3 = var0.row;
               }

               if ((var5 & 8) != 0) {
                  var4 = var0.w;
               }

               return var0.copy(var1, var2, var3, var4);
            }

            @Override
            public String toString() {
               return "TabPlace(tab=" + this.tab + ", x=" + this.x + ", row=" + this.row + ", w=" + this.w + ")";
            }

            @Override
            public int hashCode() {
               int result = this.tab.hashCode();
               result = result * 31 + Integer.hashCode(this.x);
               result = result * 31 + Integer.hashCode(this.row);
               return result * 31 + Integer.hashCode(this.w);
            }

            @Override
            public boolean equals(Object other) {
               if (this == other) {
                  return true;
               } else if (!(other instanceof TabPlace var2)) {
                  return false;
               } else if (this.tab != var2.tab) {
                  return false;
               } else if (this.x != var2.x) {
                  return false;
               } else {
                  return this.row != var2.row ? false : this.w == var2.w;
               }
            }
         }

}
