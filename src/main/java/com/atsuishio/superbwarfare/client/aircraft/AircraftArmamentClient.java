package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLaunchers;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSightPolicy;
import com.atsuishio.superbwarfare.client.VehicleActionInputClient;
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay;
import com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState;
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping;
import com.atsuishio.superbwarfare.client.renderer.FriendlyVehicleMarker;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.client.event.InputEvent.MouseScrollingEvent;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftArmamentClient {
   @NotNull
   public static final AircraftArmamentClient INSTANCE = new AircraftArmamentClient();
   @NotNull
   private static final AircraftArmamentStateCache cache = new AircraftArmamentStateCache();
   @Nullable
   private static Object level;
   @Nullable
   private static VehicleEntity podVehicle;
   @Nullable
   private static CameraType previousView;
   @Nullable
   private static UUID exitPending;
   @NotNull
   private static final AircraftPodViewState monitorView = new AircraftPodViewState();
   @NotNull
   private static final AircraftPodStabilizer aim = new AircraftPodStabilizer();
   private static double podZoom = 1.0;
   private static boolean podStabilized;
   private static boolean stabilizePending;
   private static int stillFrames;
   private static long lastDesignateMs;
   private static long holdId;
   private static long holdStartNanos;
   @Nullable
   private static UUID holdVehicle;
   private static final long HOLD_NANOS = 250000000L;
   private static int podMark;
   private static long stabilizeRequest;
   @Nullable
   private static Entity lockTargetEntity;
   @Nullable
   private static String selectedPair;
   @Nullable
   private static UUID selectedOwner;
   private static final long REJECT_LOG_INTERVAL_NANOS = 5000000000L;
   @NotNull
   private static final HashMap<String, Long> lastRejectLogNanos = new HashMap<>();
   private static double sightZoom = 4.0;
   private static boolean sightWasActive;
   @Nullable
   private static VehicleEntity sightVehicle;
   private static long sightExitTick = -4611686018427387904L;
   private static boolean commandWasActive;
   private static final int STABILIZE_SETTLE_FRAMES = 6;
   private static final long STABILIZE_MIN_INTERVAL_MS = 100L;
   private static long lastStabilizeMs;
   private static boolean podSlewedSinceDesignate;

   private AircraftArmamentClient() {
   }

   private final VehicleEntity pilot() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return null;
      } else {
         LocalPlayer player = mc.player;
         Entity it = player.getVehicle();
         VehicleEntity var10000 = it instanceof VehicleEntity ? (VehicleEntity)it : null;
         if ((it instanceof VehicleEntity ? (VehicleEntity)it : null) == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            int $i$a$_takeIf_AircraftArmamentClient$pilot$1 = 0;
            if (player.isAlive() && !player.isSpectator() && !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.level() == mc.level) {
               boolean var11 = false;
               label73: {
                  int seat = vehicle.getSeatIndex((Entity)player);
                  int $i$a$_let_AircraftArmamentClient$pilot$1$1 = 0;
                  label50:
                  if (seat != 0 || vehicle.getNthEntity(0) != player) {
                     if (seat > 0) {
                        UUID var9 = vehicle.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var9, "getUUID(...)");
                        JsonObject var10 = getState(var9);
                        if (AircraftMissileLaunchers.isWeaponSeat(var10 != null ? var10.getAsJsonObject("Definition") : null, seat)
                           || seat == vehicle.sightSeatIndex()) {
                           break label50;
                        }
                     }

                     var11 = false;
                     break label73;
                  }

                  var11 = true;
               }

               if (var11) {
                  return true ? vehicle : null;
               }
            }

            return false ? vehicle : null;
         }
      }
   }

   @Nullable
   public final VehicleEntity operatedVehicle$superbwarfare() {
      return this.pilot();
   }

   private final boolean seatedPilot(VehicleEntity vehicle) {
      LocalPlayer var10000 = Minecraft.getInstance().player;
      boolean var4;
      if (var10000 != null) {
         LocalPlayer it = var10000;
         int $i$a$_let_AircraftArmamentClient$seatedPilot$1 = 0;
         var4 = vehicle.getSeatIndex((Entity)it) == 0;
      } else {
         var4 = false;
      }

      return var4;
   }

   public final boolean controlsActive() {
      if (Minecraft.getInstance().screen == null && Minecraft.getInstance().isWindowActive()) {
         VehicleEntity var10000 = this.pilot();
         boolean var3;
         if (var10000 != null) {
            VehicleEntity it = var10000;
            int $i$a$_let_AircraftArmamentClient$controlsActive$1 = 0;
            var3 = getVehicleSnapshot(it) != null;
         } else {
            var3 = false;
         }

         if (var3) {
            return true;
         }
      }

      return false;
   }

   public final boolean legacyStoreControlsActive() {
      if (this.controlsActive()) {
         VehicleEntity var10000 = this.pilot();
         if (var10000 != null ? !var10000.usesGroundVehicleWeaponScheme() : false) {
            return true;
         }
      }

      return false;
   }

   public final boolean rearmControlsActive() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen == null && mc.isWindowActive()) {
         VehicleEntity var10000 = this.pilot();
         if (var10000 == null) {
            return false;
         } else {
            VehicleEntity vehicle = var10000;
            return this.seatedPilot(vehicle) && AircraftCountermeasures.Companion.isAircraft(vehicle);
         }
      } else {
         return false;
      }
   }

   private final boolean sightServerOn(VehicleEntity vehicle) {
      UUID var10000 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
      JsonObject var4 = getState(var10000);
      if (var4 != null) {
         JsonElement var5 = var4.get("SightActive");
         if (var5 != null) {
            JsonElement it = var5;
            int $i$a$_let_AircraftArmamentClient$sightServerOn$1 = 0;
            return it.isJsonPrimitive() && it.getAsJsonPrimitive().isBoolean() && it.getAsBoolean();
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean isSightActive(@Nullable VehicleEntity vehicle) {
      if (vehicle != null && INSTANCE.pilot() == vehicle && vehicle.sightSeatIndex() >= 0 && INSTANCE.sightServerOn(vehicle)) {
         Minecraft mc = Minecraft.getInstance();
         return mc.options.getCameraType() == CameraType.FIRST_PERSON
            && !(mc.screen instanceof AircraftLoadoutScreen)
            && !VehicleFreeCameraController.hasPresentation((Player)mc.player, vehicle)
            && !AircraftTvClient.activeFor(vehicle);
      } else {
         return false;
      }
   }

   @JvmStatic
   @Nullable
   public static final Double sightMagnification(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return isSightActive(vehicle)
         ? RangesKt.coerceIn(sightZoom, 2.0, RangesKt.coerceAtLeast(AircraftSightPolicy.zoomLimit(vehicle.sightMaxZoom()), 2.0))
         : null;
   }

   private final void sightTick(VehicleEntity vehicle) {
      Minecraft mc = Minecraft.getInstance();
      if (sightVehicle != null) {
         VehicleEntity var5 = sightVehicle;
         int $i$a$_takeIf_AircraftArmamentClient$sightTick$1 = 0;
         VehicleEntity var10000 = var5 != vehicle ? var5 : null;
         if ((var5 != vehicle ? var5 : null) != null) {
            var10000.clientSightSeat = -1;
         }
      }

      sightVehicle = vehicle;
      boolean active = isSightActive(vehicle);
      if (vehicle != null) {
         vehicle.clientSightSeat = active ? vehicle.sightSeatIndex() : -1;
      }

      if (active && !sightWasActive) {
         if (mc.player != null) {
            LocalPlayer it = mc.player;
            int $i$a$_let_AircraftArmamentClient$sightTick$2 = 0;
            if (vehicle != null) {
               vehicle.alignRiderLookToHull((Entity)it);
            }
         }
      }

      sightWasActive = active;
      if (vehicle != null && !active && this.sightServerOn(vehicle) && mc.screen == null) {
         long now = vehicle.level().getGameTime();
         if (now - sightExitTick >= 10L) {
            sightExitTick = now;
            JsonObject var12 = new JsonObject();
            String var10 = "SIGHT";
            int $i$a$_apply_AircraftArmamentClient$sightTick$3 = 0;
            var12.addProperty("Active", false);
            Unit var11 = Unit.INSTANCE;
            this.request(var10, var12);
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final JsonObject getState(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftArmamentStateCache.Entry var10000 = cache.get(id);
      return var10000 != null ? var10000.getJson() : null;
   }

   @JvmStatic
   @Nullable
   public static final AircraftArmamentSnapshot getSnapshot(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftArmamentStateCache.Entry var10000 = cache.get(id);
      return var10000 != null ? var10000.getSnapshot() : null;
   }

   @JvmStatic
   @Nullable
   public static final AircraftArmamentSnapshot getVehicleSnapshot(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftArmamentStateCache var10000 = cache;
      UUID var10001 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
      AircraftArmamentStateCache.Entry var4 = var10000.get(var10001);
      if (var4 != null) {
         AircraftArmamentSnapshot var5 = var4.getSnapshot();
         if (var5 != null) {
            AircraftArmamentSnapshot var1 = var5;
            int $i$a$_takeIf_AircraftArmamentClient$getVehicleSnapshot$1 = 0;
            return level == vehicle.level() && var1.getEntityId() == vehicle.getId() ? var1 : null;
         }
      }

      return null;
   }

   @JvmStatic
   @NotNull
   public static final Set<String> getAllStoreBones(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftArmamentStateCache.Entry var10000 = cache.get(id);
      if (var10000 != null) {
         Set var1 = var10000.getAllBones();
         if (var1 != null) {
            return var1;
         }
      }

      return SetsKt.emptySet();
   }

   @JvmStatic
   @NotNull
   public static final Set<String> getVisibleStoreBones(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftArmamentStateCache.Entry var10000 = cache.get(id);
      if (var10000 != null) {
         Set var1 = var10000.getVisibleBones();
         if (var1 != null) {
            return var1;
         }
      }

      return SetsKt.emptySet();
   }

   @JvmStatic
   public static final long getCatalogueRevision(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      AircraftArmamentStateCache.Entry var10000 = cache.get(id);
      return var10000 != null ? var10000.getCatalogueRevision() : -1L;
   }

   @JvmStatic
   public static final void receive(@NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(json, "json");
      Minecraft mc = Minecraft.getInstance();
      if (!mc.isSameThread()) {
         JsonObject copied = json.deepCopy();
         mc.execute(() -> AircraftArmamentClient.receive$lambda$9(copied));
      } else if (mc.level != null) {
         INSTANCE.syncLevel();
         AircraftTargetReach.install();
         if (json.has("RwrThreats")) {
            Entity var32 = mc.player != null ? mc.player.getVehicle() : null;
            VehicleEntity var99 = var32 instanceof VehicleEntity ? (VehicleEntity)var32 : null;
            if ((var32 instanceof VehicleEntity ? (VehicleEntity)var32 : null) != null) {
               VehicleEntity vehicle = var99;
               JsonElement var100 = json.get("Vehicle");
               if (Intrinsics.areEqual(var100 != null ? var100.getAsString() : null, vehicle.getUUID().toString())) {
                  JsonElement var101 = json.get("EntityId");
                  if (var101 != null ? var101.getAsInt() == vehicle.getId() : false) {
                     RwrDisplayState.Companion.receiveServerThreats(vehicle, json);
                     return;
                  }
               }
            }
         } else if (json.has("Rearm")) {
            Entity var31 = mc.player != null ? mc.player.getVehicle() : null;
            VehicleEntity var96 = var31 instanceof VehicleEntity ? (VehicleEntity)var31 : null;
            if ((var31 instanceof VehicleEntity ? (VehicleEntity)var31 : null) != null) {
               VehicleEntity vehicle = var96;
               JsonElement var97 = json.get("Vehicle");
               if (Intrinsics.areEqual(var97 != null ? var97.getAsString() : null, vehicle.getUUID().toString())) {
                  JsonElement var98 = json.get("EntityId");
                  if (var98 != null ? var98.getAsInt() == vehicle.getId() : false) {
                     AircraftRearmClient.receive(json);
                     return;
                  }
               }
            }
         } else if (json.has("SensorFeed")) {
            VehicleEntity var93 = INSTANCE.pilot();
            if (var93 != null) {
               VehicleEntity vehicle = var93;
               JsonElement var94 = json.get("Vehicle");
               if (Intrinsics.areEqual(var94 != null ? var94.getAsString() : null, vehicle.getUUID().toString())) {
                  JsonElement var95 = json.get("EntityId");
                  if (var95 != null ? var95.getAsInt() == vehicle.getId() : false) {
                     AircraftSensorDisplay.INSTANCE.receive(json, vehicle);
                     return;
                  }
               }
            }
         } else if (json.has("StabilizePoint")) {
            VehicleEntity var88 = INSTANCE.pilot();
            if (var88 != null) {
               VehicleEntity vehicle = var88;
               if (isPodActive(vehicle)) {
                  JsonElement var89 = json.get("Vehicle");
                  if (Intrinsics.areEqual(var89 != null ? var89.getAsString() : null, vehicle.getUUID().toString())) {
                     JsonElement var90 = json.get("EntityId");
                     if (var90 != null ? var90.getAsInt() == vehicle.getId() : false) {
                        JsonElement var91 = json.get("StabilizeRequest");
                        if (var91 != null ? var91.getAsLong() == stabilizeRequest : false) {
                           Vec3 var92 = AircraftArmamentRegistry.INSTANCE.vector(json.get("StabilizePoint"));
                           if (var92 == null) {
                              return;
                           }

                           Vec3 point = var92;
                           aim.designate(point);
                           podStabilized = true;
                           return;
                        }
                     }
                  }
               }
            }
         } else if (json.has("TvMunition")) {
            VehicleEntity var85 = INSTANCE.pilot();
            if (var85 != null) {
               VehicleEntity vehicle = var85;
               JsonElement var86 = json.get("Vehicle");
               if (Intrinsics.areEqual(var86 != null ? var86.getAsString() : null, vehicle.getUUID().toString())) {
                  JsonElement var87 = json.get("EntityId");
                  if (var87 != null ? var87.getAsInt() == vehicle.getId() : false) {
                     monitorView.exit();
                     INSTANCE.leavePod();
                     AircraftTvClient.INSTANCE.begin(json, vehicle);
                     return;
                  }
               }
            }
         } else {
            List var69 = null;
            boolean previousEntry;
            try {
               JsonElement var63 = json.get("Open");
               boolean var64;
               if (var63 == null) {
                  var64 = false;
               } else {
                  JsonElement it = var63;
                  int $i$a$_let_AircraftArmamentClient$receive$open$1 = 0;
                  if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isBoolean()) {
                     String state = "Failed requirement.";
                     throw new IllegalArgumentException(state.toString());
                  }

                  var64 = it.getAsBoolean();
               }

               previousEntry = var64;
            } catch (RuntimeException var22) {
               AircraftArmamentClient var10000 = INSTANCE;
               String var10002 = var22.getMessage();
               if (var10002 == null) {
                  var10002 = var22.getClass().getSimpleName();
               }

               var10002 = "invalid Open flag: " + var10002;
               Intrinsics.checkNotNull(mc);
               var10000.logRejectedReply(null, var10002, mc);
               return;
            }

            VehicleEntity var65 = INSTANCE.pilot();
            AircraftArmamentStateCache.Entry var67;
            if (var65 != null) {
               VehicleEntity it = var65;
               int $i$a$_let_AircraftArmamentClient$receive$previousEntry$1 = 0;
               AircraftArmamentStateCache var66 = cache;
               UUID var10001 = it.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               var67 = var66.get(var10001);
            } else {
               var67 = null;
            }

            long previousPointRevision;
            label443: {
               AircraftArmamentStateCache.Entry previousEntryx = var67;
               previousPointRevision = previousEntryx != null ? previousEntryx.getPointRevision() : -1L;
               if (previousEntryx != null) {
                  AircraftArmamentSnapshot var68 = previousEntryx.getSnapshot();
                  if (var68 != null) {
                     var69 = var68.getDesignationMarks();
                     break label443;
                  }
               }

               var69 = null;
            }

            if (var69 == null) {
               var69 = CollectionsKt.emptyList();
            }

            List previousMarks = var69;
            AircraftArmamentStateCache.ReceiveResult received = cache.receiveResult(json);
            if (received instanceof AircraftArmamentStateCache.ReceiveResult.Accepted) {
               AircraftArmamentStateCache.Entry entry = ((AircraftArmamentStateCache.ReceiveResult.Accepted)received).getEntry();
               AircraftArmamentSnapshot var38 = entry.getSnapshot();
               var65 = INSTANCE.pilot();
               if (var65 != null) {
                  VehicleEntity vehicle = var65;
                  if (Intrinsics.areEqual(vehicle.getUUID(), var38.getVehicle()) && vehicle.getId() == var38.getEntityId()) {
                     AircraftSeekView seek = var38.getSeek();
                     if (!Intrinsics.areEqual(lockTargetEntity != null ? lockTargetEntity.getUUID() : null, seek != null ? seek.getTarget() : null)
                        || (lockTargetEntity != null ? lockTargetEntity.isRemoved() : false)) {
                        label424: {
                           if (seek != null) {
                              UUID var72 = seek.getTarget();
                              if (var72 != null) {
                                 UUID id = var72;
                                 int $i$a$_let_AircraftArmamentClient$receive$2 = 0;
                                 if (mc.level != null) {
                                    Iterable var74 = mc.level.entitiesForRendering();
                                    if (var74 != null) {
                                       Iterable $this$firstOrNull$iv = var74;
                                       int $i$f$firstOrNull = 0;
                                       Iterator element$iv = $this$firstOrNull$iv.iterator();

                                       while (true) {
                                          if (element$iv.hasNext()) {
                                             Object element$ivx = element$iv.next();
                                             Entity it = (Entity)element$ivx;
                                             int $i$a$_firstOrNull_AircraftArmamentClient$receive$2$1 = 0;
                                             if (!Intrinsics.areEqual(it.getUUID(), id)) {
                                                continue;
                                             }

                                             var65 = (VehicleEntity)element$ivx;
                                             break;
                                          }

                                          var65 = null;
                                          break;
                                       }

                                       var65 = var65;
                                       break label424;
                                    }
                                 }

                                 var65 = null;
                                 break label424;
                              }
                           }

                           var65 = null;
                        }

                        lockTargetEntity = var65;
                     }

                     JsonElement var76 = json.get("Track");
                     boolean var77;
                     if (var76 != null) {
                        JsonElement it = var76;
                        int $i$a$_let_AircraftArmamentClient$receive$track$1 = 0;
                        var77 = it.isJsonPrimitive() && it.getAsJsonPrimitive().isBoolean() && it.getAsBoolean();
                     } else {
                        var77 = false;
                     }

                     boolean track = var77;
                     List marks = var38.getDesignationMarks();
                     Object designate = null;
                     if (entry.getPointRevision() > previousPointRevision) {
                        if (!track) {
                           Integer var78 = AircraftDesignationMark.Companion.designated(previousMarks, marks);
                           if (var78 != null) {
                              int it = var78.intValue();
                              int $i$a$_let_AircraftArmamentClient$receive$3 = 0;
                              podSlewedSinceDesignate = false;
                              podMark = it;
                              designate = it;
                           }
                        }

                        podMark = RangesKt.coerceIn(podMark, 0, RangesKt.coerceAtLeast(marks.size() - 1, 0));
                        if (track && !podSlewedSinceDesignate) {
                           AircraftDesignationMark var79 = (AircraftDesignationMark)CollectionsKt.getOrNull(marks, podMark);
                           boolean var80;
                           if (var79 != null) {
                              AircraftDesignationMark var44 = var79;
                              AircraftArmamentClient var49 = INSTANCE;
                              int $i$a$_let_AircraftArmamentClient$receive$4 = 0;
                              var80 = !var49.followedLocally(var44);
                           } else {
                              var80 = false;
                           }

                           if (var80) {
                              designate = podMark;
                           }
                        }
                     }

                     if (designate != null) {
                        int it = ((Number)designate).intValue();
                        int $i$a$_let_AircraftArmamentClient$receive$5 = 0;
                        AircraftDesignationMark var81 = (AircraftDesignationMark)CollectionsKt.getOrNull(marks, it);
                        if (var81 != null) {
                           AircraftDesignationMark var53 = var81;
                           int $i$a$_takeIf_AircraftArmamentClient$receive$6 = 0;
                           AircraftDesignationMark var82 = isPodActive(vehicle) ? var53 : null;
                           if (var82 != null) {
                              AircraftDesignationMark itx = var82;
                              $i$a$_takeIf_AircraftArmamentClient$receive$6 = 0;
                              aim.designate(itx.getPosition());
                              podStabilized = true;
                              int var62 = (int)(stabilizeRequest++);
                           }
                        }
                     }

                     if (!Intrinsics.areEqual(selectedOwner, var38.getVehicle())) {
                        selectedOwner = var38.getVehicle();
                        selectedPair = null;
                     }

                     var $this$none$iv = var38.getDefinition().getMounts();
                     int $i$f$none = 0;
                     boolean var83;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var83 = true;
                     } else {
                        Iterator var50 = $this$none$iv.iterator();

                        while (true) {
                           if (!var50.hasNext()) {
                              var83 = true;
                              break;
                           }

                           Object element$iv = var50.next();
                           AircraftMountView it = (AircraftMountView)element$iv;
                           int $i$a$_none_AircraftArmamentClient$receive$8 = 0;
                           if (Intrinsics.areEqual(it.getId(), selectedPair)) {
                              var83 = false;
                              break;
                           }
                        }
                     }

                     if (var83) {
                        AircraftMountView var84 = (AircraftMountView)CollectionsKt.firstOrNull(var38.getDefinition().getMounts());
                        selectedPair = var84 != null ? var84.getId() : null;
                     }

                     if (!var38.getPodActive()) {
                        if (Intrinsics.areEqual(exitPending, var38.getVehicle())) {
                           exitPending = null;
                        }

                        monitorView.exit();
                        INSTANCE.leavePod();
                     }

                     Screen var46 = mc.screen;
                     AircraftLoadoutScreen openScreen = var46 instanceof AircraftLoadoutScreen ? (AircraftLoadoutScreen)var46 : null;
                     if (json.has("Definition")) {
                        if (openScreen != null) {
                           openScreen.accept(var38);
                        }
                     }

                     if (previousEntry) {
                        if (openScreen == null) {
                           monitorView.exit();
                           INSTANCE.leavePod();
                           AircraftLoadoutScreen screen = new AircraftLoadoutScreen(var38);
                           mc.setScreen(screen);
                           if (!StringsKt.isBlank(var38.getMessage())) {
                              screen.notify(var38.getMessage(), var38.getMessageError());
                           }
                        } else if (!StringsKt.isBlank(var38.getMessage())) {
                           openScreen.notify(var38.getMessage(), var38.getMessageError());
                        }
                     } else if (!StringsKt.isBlank(var38.getMessage()) && json.has("Definition")) {
                        if (openScreen != null) {
                           openScreen.notify(var38.getMessage(), var38.getMessageError());
                        } else if (mc.player != null) {
                           mc.player.displayClientMessage((Component)Component.literal(var38.getMessage()), true);
                        }
                     }
                  }
               }
            } else if (received instanceof AircraftArmamentStateCache.ReceiveResult.Stale) {
               Mod.LOGGER
                  .debug(
                     "Ignored stale aircraft armament snapshot for {}: {}",
                     ((AircraftArmamentStateCache.ReceiveResult.Stale)received).getVehicle(),
                     ((AircraftArmamentStateCache.ReceiveResult.Stale)received).getReason()
                  );
            } else if (received instanceof AircraftArmamentStateCache.ReceiveResult.Rejected) {
               AircraftArmamentClient var70 = INSTANCE;
               UUID var102 = ((AircraftArmamentStateCache.ReceiveResult.Rejected)received).getVehicle();
               String var104 = ((AircraftArmamentStateCache.ReceiveResult.Rejected)received).getReason();
               Intrinsics.checkNotNull(mc);
               var70.logRejectedReply(var102, var104, mc);
            } else {
               throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private final void logRejectedReply(UUID vehicleId, String reason, Minecraft mc) {
      long now = System.nanoTime();
      Long last = lastRejectLogNanos.get(reason);
      if (last == null || now - last >= 5000000000L) {
         Long var8 = now;
         lastRejectLogNanos.put(reason, var8);
         Object var10002 = vehicleId;
         if (vehicleId == null) {
            var10002 = "unknown";
         }

         Mod.LOGGER.error("Rejected aircraft armament snapshot for {}: {}", var10002, reason);
      }

      Screen var9 = mc.screen;
      AircraftLoadoutScreen var10000 = var9 instanceof AircraftLoadoutScreen ? (AircraftLoadoutScreen)var9 : null;
      if ((var9 instanceof AircraftLoadoutScreen ? (AircraftLoadoutScreen)var9 : null) != null) {
         AircraftLoadoutScreen screen = var10000;
         if (vehicleId == null || Intrinsics.areEqual(screen.getVehicleId(), vehicleId)) {
            screen.notify("Server reply rejected: " + reason + ". Loadout may be out of sync, reopen the menu.", true);
         }
      }
   }

   private final boolean followedLocally(AircraftDesignationMark mark) {
      Integer var10000 = mark.getEntityId();
      Entity var5;
      if (var10000 != null) {
         int it = var10000.intValue();
         int $i$a$_let_AircraftArmamentClient$followedLocally$1 = 0;
         ClientLevel var4 = Minecraft.getInstance().level;
         var5 = var4 != null ? var4.getEntity(it) : null;
      } else {
         var5 = null;
      }

      return var5 != null;
   }

   private final void commitHold(boolean add) {
      if (holdVehicle != null) {
         JsonObject var2 = new JsonObject();
         String var6 = "DESIGNATE_COMMIT";
         int $i$a$_apply_AircraftArmamentClient$commitHold$1 = 0;
         var2.addProperty("Hold", holdId);
         var2.addProperty("Mode", add ? "Add" : "Primary");
         Unit var7 = Unit.INSTANCE;
         this.request(var6, var2);
         holdVehicle = null;
      }
   }

   private final void updateHold() {
      if (holdVehicle != null) {
         UUID id = holdVehicle;
         VehicleEntity var10000 = this.pilot();
         if (!Intrinsics.areEqual(var10000 != null ? var10000.getUUID() : null, id)) {
            holdVehicle = null;
         } else {
            if (System.nanoTime() - holdStartNanos >= 250000000L) {
               this.commitHold(true);
            } else if (!this.controlsActive()) {
               this.commitHold(false);
            }
         }
      }
   }

   private final void release(Key key) {
      if (holdVehicle != null && Intrinsics.areEqual(AircraftArmamentKeys.DESIGNATE.getKey(), key)) {
         this.commitHold(System.nanoTime() - holdStartNanos >= 250000000L);
      }
   }

   public final boolean request(@NotNull String operation, @NotNull JsonObject payload) {
      Intrinsics.checkNotNullParameter(operation, "operation");
      Intrinsics.checkNotNullParameter(payload, "payload");
      VehicleEntity var10000 = this.pilot();
      if (var10000 == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (payload.toString().length() > 16384) {
            LocalPlayer var4 = Minecraft.getInstance().player;
            if (var4 != null) {
               var4.displayClientMessage((Component)Component.literal("Aircraft request exceeds its safe size limit"), true);
            }

            return false;
         } else {
            UUID var10001 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            return AircraftArmamentNetwork.request(operation, var10001, payload);
         }
      }
   }

   // $VF: synthetic method
   public static boolean request$default(AircraftArmamentClient var0, String var1, JsonObject var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = new JsonObject();
      }

      return var0.request(var1, var2);
   }

   public final int podManualMask() {
      if (this.controlsActive() && Minecraft.getInstance().mouseHandler.isMouseGrabbed()) {
         int mask = 0;
         int index = 0;

         for (int var3 = AircraftArmamentKeys.flightMappings.length; index < var3; index++) {
            VehicleKeyMapping mapping = AircraftArmamentKeys.flightMappings[index];
            if (mapping.isDown() && mapping.isConflictContextAndModifierActive()) {
               mask |= 1 << index;
            }
         }

         return mask;
      } else {
         return 0;
      }
   }

   @NotNull
   public final Vec2 legacyPodAxes(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return AircraftPodAim.Companion.legacyAxes(this.podManualMask(), vehicle.getMouseSensitivity());
   }

   @JvmStatic
   public static final boolean isPodActive(@Nullable VehicleEntity vehicle) {
      if (vehicle != null
         && podVehicle == vehicle
         && INSTANCE.pilot() == vehicle
         && !Intrinsics.areEqual(exitPending, vehicle.getUUID())
         && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
         && !VehicleFreeCameraController.hasPresentation((Player)Minecraft.getInstance().player, vehicle)) {
         AircraftArmamentSnapshot var10000 = getVehicleSnapshot(vehicle);
         boolean var3;
         if (var10000 == null) {
            var3 = false;
         } else {
            AircraftArmamentSnapshot it = var10000;
            int $i$a$_let_AircraftArmamentClient$isPodActive$1 = 0;
            var3 = it.getPodActive() && it.getDefinition().getPod() != null;
         }

         if (var3) {
            return true;
         }
      }

      return false;
   }

   private final void leavePod() {
      Minecraft mc = Minecraft.getInstance();
      if (podVehicle != null) {
         VehicleEntity vehicle = podVehicle;
         int $i$a$_let_AircraftArmamentClient$leavePod$1 = 0;
         AircraftArmamentSnapshot var10000 = getVehicleSnapshot(vehicle);
         if (var10000 != null) {
            AircraftDefinitionView var13 = var10000.getDefinition();
            if (var13 != null) {
               AircraftPodView var14 = var13.getPod();
               if (var14 != null) {
                  AircraftPodView pod = var14;
                  int $i$a$_let_AircraftArmamentClient$leavePod$1$1 = 0;
                  Vec3 var15 = INSTANCE.podOrigin(vehicle, mc.getFrameTime());
                  if (var15 != null) {
                     Vec3 origin = var15;
                     int $i$a$_let_AircraftArmamentClient$leavePod$1$1$1 = 0;
                     AircraftSensorDisplay.INSTANCE
                        .rememberPodLine(vehicle, aim.direction(pod, vehicle.getVehicleTransform(mc.getFrameTime()), origin), mc.getFrameTime());
                  }
               }
            }
         }
      }

      boolean leavingActivePod = podVehicle != null;
      if (podVehicle != null && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
         if (previousView != null) {
            CameraType var10 = previousView;
            Options var11 = mc.options;
            int $i$a$_let_AircraftArmamentClient$leavePod$2 = 0;
            var11.setCameraType(var10);
         }
      }

      podVehicle = null;
      previousView = null;
      aim.reset();
      podZoom = 1.0;
      podStabilized = false;
      int var3 = (int)(stabilizeRequest++);
      stabilizePending = false;
      if (leavingActivePod) {
         FixedWingDynamicCamera.INSTANCE.reset();
      }
   }

   private final void syncLevel() {
      ClientLevel current = Minecraft.getInstance().level;
      if (level != current) {
         FriendlyVehicleMarker.INSTANCE.clear();
         AircraftLoadoutHologramState.clear();
         this.leavePod();
         cache.clear();
         level = current;
         monitorView.sync(null);
         selectedOwner = null;
         selectedPair = null;
         exitPending = null;
         lastRejectLogNanos.clear();
         AircraftSeekerHud.INSTANCE.reset();
         lockTargetEntity = null;
         AircraftRearmClient.clear();
      }
   }

   private final void manualCommand(VehicleEntity vehicle, AircraftArmamentSnapshot state) {
      Minecraft mc = Minecraft.getInstance();
      if (vehicle != null && state != null && this.controlsActive() && !mc.isPaused()) {
         var $this$none$iv = state.getSelections().values();
         int $i$f$none = 0;
         boolean var17;
         if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
            var17 = true;
         } else {
            label69: {
               for (Object element$iv : $this$none$iv) {
                  String it = (String)element$iv;
                  int $i$a$_none_AircraftArmamentClient$manualCommand$1 = 0;
                  AircraftStoreView var10000 = state.getStores().get(it);
                  if (Intrinsics.areEqual(var10000 != null ? var10000.getGuidanceMode() : null, "MCLOS")) {
                     var17 = false;
                     break label69;
                  }
               }

               var17 = true;
            }
         }

         if (!var17) {
            if (vehicle.level().getGameTime() % 2L != 0L) {
               return;
            }

            int yaw = manualCommand$held(AircraftArmamentKeys.COMMAND_RIGHT) - manualCommand$held(AircraftArmamentKeys.COMMAND_LEFT);
            $i$f$none = manualCommand$held(AircraftArmamentKeys.COMMAND_UP) - manualCommand$held(AircraftArmamentKeys.COMMAND_DOWN);
            if (yaw != 0 || $i$f$none != 0 || commandWasActive) {
               JsonObject var15 = new JsonObject();
               String var11 = "COMMAND";
               int $i$a$_apply_AircraftArmamentClient$manualCommand$2 = 0;
               var15.addProperty("Yaw", yaw);
               var15.addProperty("Pitch", $i$f$none);
               Unit var12 = Unit.INSTANCE;
               this.request(var11, var15);
            }

            commandWasActive = yaw != 0 || $i$f$none != 0;
            return;
         }
      }

      commandWasActive = false;
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.syncLevel();
         Minecraft mc = Minecraft.getInstance();
         this.updateHold();
         VehicleEntity vehicle = this.pilot();
         AircraftArmamentSnapshot var10000;
         if (vehicle != null) {
            int $i$a$_let_AircraftArmamentClient$tick$state$1 = 0;
            var10000 = getVehicleSnapshot(vehicle);
         } else {
            var10000 = null;
         }

         AircraftArmamentSnapshot state = var10000;
         this.sightTick(vehicle);
         this.manualCommand(vehicle, state);
         ResourceLocation jettisonAction = new ResourceLocation("superbwarfare:jettison_stores");
         if (vehicle != null && this.seatedPilot(vehicle) && mc.screen == null && mc.isWindowActive()) {
            boolean held = ModKeyMappings.AIRCRAFT_JETTISON_STORES.isDown() && ModKeyMappings.AIRCRAFT_JETTISON_STORES.isConflictContextAndModifierActive();
            VehicleActionInputClient.sync$default(vehicle, jettisonAction, held, null, 8, null);
         } else {
            VehicleActionInputClient.clear(jettisonAction);
         }

         if (vehicle == null) {
            lockTargetEntity = null;
         }

         AircraftSeekerSounds.INSTANCE.update(vehicle != null && mc.screen == null && mc.isWindowActive() ? (state != null ? state.getSeek() : null) : null);
         boolean monitor = vehicle != null && AircraftSensorDisplay.has(vehicle);
         AircraftPodViewState var26 = monitorView;
         VehicleEntity var10001;
         if (vehicle != null) {
            boolean var29 = false;
            AircraftPodViewState var12;
            label134: {
               var12 = monitorView;
               int $i$a$_takeIf_AircraftArmamentClient$tick$1 = 0;
               if (monitor) {
                  Object var28 = null;
                  label131: {
                     if (state != null) {
                        AircraftDefinitionView var27 = state.getDefinition();
                        if (var27 != null) {
                           var28 = var27.getPod();
                           break label131;
                        }
                     }

                     var28 = null;
                  }

                  if (var28 != null) {
                     var29 = true;
                     break label134;
                  }
               }

               var29 = false;
            }

            boolean var13 = var29;
            var26 = var12;
            var10001 = var13 ? vehicle : null;
         } else {
            var10001 = null;
         }

         var26.sync(var10001);
         if (!monitor || monitorView.getRequested() && !AircraftTvClient.activeFor(vehicle)) {
            if (vehicle != null
               && (state != null ? state.getPodActive() : false)
               && !Intrinsics.areEqual(exitPending, vehicle.getUUID())
               && VehicleFreeCameraController.hasPresentation((Player)mc.player, vehicle)) {
               exitPending = vehicle.getUUID();
               this.leavePod();
               if (monitor) {
                  monitorView.exit();
                  exitPending = null;
               } else {
                  JsonObject var18 = new JsonObject();
                  String var24 = "POD";
                  int $i$a$_apply_AircraftArmamentClient$tick$2 = 0;
                  var18.addProperty("Active", false);
                  Unit var25 = Unit.INSTANCE;
                  this.request(var24, var18);
               }
            } else if (vehicle != null
               && (state != null ? state.getPodActive() : false)
               && state.getDefinition().getPod() != null
               && !Intrinsics.areEqual(exitPending, vehicle.getUUID())) {
               if (podVehicle != null && podVehicle != vehicle) {
                  this.leavePod();
               }

               if (podVehicle == null) {
                  previousView = mc.options.getCameraType();
                  podVehicle = vehicle;
                  mc.options.setCameraType(CameraType.FIRST_PERSON);
                  AircraftPodView pod = state.getDefinition().getPod();
                  Vec3 var30 = cameraPosition(vehicle, 1.0F);
                  if (var30 == null) {
                     var30 = vehicle.position();
                  }

                  Vec3 origin = var30;
                  AircraftPodStabilizer var31 = aim;
                  Matrix4d var10002 = vehicle.getVehicleTransform(1.0F);
                  Intrinsics.checkNotNull(origin);
                  var31.begin(pod, var10002, origin);
                  podMark = 0;
                  podSlewedSinceDesignate = false;
                  Vec3 var32 = state.getPoint();
                  if (var32 != null) {
                     Vec3 it = var32;
                     int $i$a$_let_AircraftArmamentClient$tick$3 = 0;
                     aim.designate(it);
                     podStabilized = true;
                  } else {
                     AircraftArmamentClient $this$tick_u24lambda_u2433 = this;
                     int $i$a$_run_AircraftArmamentClient$tick$4 = 0;
                     stabilizePending = true;
                     stillFrames = 0;
                  }
               } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
                  exitPending = vehicle.getUUID();
                  this.leavePod();
                  if (monitor) {
                     monitorView.exit();
                     exitPending = null;
                  } else {
                     JsonObject var17 = new JsonObject();
                     String var23 = "POD";
                     int $i$a$_apply_AircraftArmamentClient$tick$5 = 0;
                     var17.addProperty("Active", false);
                     Unit var14 = Unit.INSTANCE;
                     this.request(var23, var17);
                  }
               }
            } else {
               this.leavePod();
            }
         } else {
            this.leavePod();
         }
      }
   }

   @SubscribeEvent
   public static void __sub_renderTick_2(@NotNull RenderTickEvent event) {
      INSTANCE.renderTick(event);
   }

   public final void renderTick(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         if (podVehicle != null) {
            VehicleEntity vehicle = podVehicle;
            if (isPodActive(vehicle)) {
               Minecraft mc = Minecraft.getInstance();
               if (mc.screen == null && mc.isWindowActive() && mc.mouseHandler.isMouseGrabbed()) {
                  AircraftArmamentSnapshot var10000 = getVehicleSnapshot(vehicle);
                  if (var10000 != null) {
                     AircraftArmamentSnapshot snapshot = var10000;
                     AircraftPodView var12 = snapshot.getDefinition().getPod();
                     if (var12 != null) {
                        AircraftPodView pod = var12;
                        Vec3 var13 = cameraPosition(vehicle, event.renderTickTime);
                        if (var13 != null) {
                           Vec3 origin = var13;
                           if (!podSlewedSinceDesignate) {
                              AircraftDesignationMark var14 = (AircraftDesignationMark)CollectionsKt.getOrNull(snapshot.getDesignationMarks(), podMark);
                              if (var14 != null) {
                                 AircraftDesignationMark var8 = var14;
                                 int $i$a$_takeIf_AircraftArmamentClient$renderTick$1 = 0;
                                 AircraftDesignationMark var15 = this.followedLocally(var8) ? var8 : null;
                                 if (var15 != null) {
                                    AircraftDesignationMark it = var15;
                                    $i$a$_takeIf_AircraftArmamentClient$renderTick$1 = 0;
                                    aim.designate(it.display((Level)mc.level, event.renderTickTime));
                                 }
                              }
                           }

                           boolean moved = aim.sample(
                              mc.mouseHandler.xpos(),
                              mc.mouseHandler.ypos(),
                              RangesKt.coerceIn(vehicle.getMouseSensitivity(), 0.01, 2.0),
                              podZoom,
                              pod,
                              vehicle.getVehicleTransform(event.renderTickTime),
                              origin
                           );
                           if (moved) {
                              stabilizePending = true;
                              stillFrames = 0;
                              podSlewedSinceDesignate = true;
                           } else if (stabilizePending) {
                              stillFrames++;
                              if (stillFrames >= 6
                                 && System.currentTimeMillis() - lastDesignateMs > 400L
                                 && System.currentTimeMillis() - lastStabilizeMs >= 100L) {
                                 stabilizePending = false;
                                 lastStabilizeMs = System.currentTimeMillis();
                                 this.requestStabilize(vehicle, event.renderTickTime);
                              }
                           }
                        }
                     }
                  }
               } else {
                  aim.resetCursor();
               }
            }
         }
      }
   }

   private final void requestStabilize(VehicleEntity vehicle, float partial) {
      int var3 = (int)(stabilizeRequest++);
      JsonObject var17 = new JsonObject();
      String var15 = "STABILIZE";
      int $i$a$_apply_AircraftArmamentClient$requestStabilize$1 = 0;
      var17.addProperty("Pod", true);
      var17.addProperty("StabilizeRequest", stabilizeRequest);
      Vec3 var10000 = INSTANCE.podDirection(vehicle, partial);
      if (var10000 != null) {
         Vec3 direction = var10000;
         int $i$a$_let_AircraftArmamentClient$requestStabilize$1$1 = 0;
         JsonArray var8 = new JsonArray();
         String var10 = "Direction";
         int $i$a$_apply_AircraftArmamentClient$requestStabilize$1$1$1 = 0;
         var8.add(direction.x);
         var8.add(direction.y);
         var8.add(direction.z);
         Unit var13 = Unit.INSTANCE;
         var17.add(var10, (JsonElement)var8);
      }

      var10000 = cameraPosition(vehicle, partial);
      if (var10000 != null) {
         Vec3 origin = var10000;
         int $i$a$_let_AircraftArmamentClient$requestStabilize$1$2 = 0;
         JsonArray var20 = new JsonArray();
         String var21 = "Origin";
         int $i$a$_apply_AircraftArmamentClient$requestStabilize$1$2$1 = 0;
         var20.add(origin.x);
         var20.add(origin.y);
         var20.add(origin.z);
         Unit var23 = Unit.INSTANCE;
         var17.add(var21, (JsonElement)var20);
      }

      Unit var16 = Unit.INSTANCE;
      this.request(var15, var17);
   }

   private final boolean boundKeyMatches(VehicleKeyMapping mapping, Key key) {
      return !Intrinsics.areEqual(key, InputConstants.UNKNOWN)
         && Intrinsics.areEqual(mapping.getKey(), key)
         && (mapping.getKeyModifier() == KeyModifier.NONE || mapping.getKeyModifier().isActive(null));
   }

   private final void press(Key key, int action) {
      if (action == 1) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.screen == null && mc.isWindowActive()) {
            LocalPlayer player = mc.player;
            Entity vehicle = player != null ? player.getVehicle() : null;
            VehicleEntity ridden = vehicle instanceof VehicleEntity ? (VehicleEntity)vehicle : null;
            if (ridden != null
               && player.isAlive()
               && !player.isSpectator()
               && !ridden.isRemoved()
               && !ridden.isWreck()
               && ridden.level() == mc.level
               && !this.seatedPilot(ridden)) {
               if (this.boundKeyMatches(AircraftArmamentKeys.OPEN, key) && getVehicleSnapshot(ridden) != null) {
                  player.displayClientMessage((Component)Component.literal("Only the pilot can change the loadout"), true);
                  return;
               }

               if (this.boundKeyMatches(AircraftArmamentKeys.REARM, key)
                  && (getVehicleSnapshot(ridden) != null || AircraftCountermeasures.Companion.isAircraft(ridden))) {
                  player.displayClientMessage((Component)Component.literal("Only the pilot can re-arm"), true);
                  return;
               }
            }

            VehicleEntity var10000 = this.pilot();
            if (var10000 != null) {
               VehicleEntity vehiclex = var10000;
               if (AircraftArmamentKeys.REARM.isActiveAndMatches(key)) {
                  if (this.seatedPilot(vehiclex)) {
                     JsonObject pairs = new JsonObject();
                     String var27 = "REARM";
                     int $i$a$_apply_AircraftArmamentClient$press$1 = 0;
                     JsonObject var78 = pairs;
                     String var10001 = "KeyLabel";
                     CharSequence var10 = AircraftArmamentKeys.REARM.getTranslatedKeyMessage().getString();
                     Object var10002;
                     if (StringsKt.isBlank(var10)) {
                        String monitor = "KeyLabel";
                        int $i$a$_ifBlank_AircraftArmamentClient$press$1$1 = 0;
                        String var14 = "F";
                        var78 = pairs;
                        var10001 = monitor;
                        var10002 = var14;
                     } else {
                        var10002 = var10;
                     }

                     var78.addProperty(var10001, (String)var10002);
                     Unit var28 = Unit.INSTANCE;
                     this.request(var27, pairs);
                  }
               } else if (AircraftArmamentKeys.OPEN.isActiveAndMatches(key)) {
                  if (this.seatedPilot(vehiclex)) {
                     request$default(this, "OPEN", null, 2, null);
                  }
               } else if (AircraftArmamentKeys.POD.isActiveAndMatches(key) && AircraftTvClient.activeFor(vehiclex)) {
                  AircraftTvClient.INSTANCE.end();
               } else if (!AircraftTvClient.activeFor(vehiclex)) {
                  if (AircraftArmamentKeys.POD.isActiveAndMatches(key) && vehiclex.sightSeatIndex() >= 0) {
                     Object var81 = null;
                     label253: {
                        AircraftArmamentSnapshot var79 = getVehicleSnapshot(vehiclex);
                        if (var79 != null) {
                           AircraftDefinitionView var80 = var79.getDefinition();
                           if (var80 != null) {
                              var81 = var80.getPod();
                              break label253;
                           }
                        }

                        var81 = null;
                     }

                     if (var81 == null) {
                        JsonObject var35 = new JsonObject();
                        String var73 = "SIGHT";
                        int $i$a$_apply_AircraftArmamentClient$press$2 = 0;
                        var35.addProperty("Active", !INSTANCE.sightServerOn(vehiclex));
                        Unit var77 = Unit.INSTANCE;
                        this.request(var73, var35);
                        return;
                     }
                  }

                  if (AircraftArmamentKeys.POD.isActiveAndMatches(key)) {
                     if (AircraftSensorDisplay.has(vehiclex)) {
                        monitorView.sync(vehiclex);
                        if (monitorView.getRequested()) {
                           monitorView.exit();
                           this.leavePod();
                        } else {
                           monitorView.enter();
                           exitPending = null;
                           JsonObject var30 = new JsonObject();
                           String var69 = "POD";
                           int $i$a$_apply_AircraftArmamentClient$press$3 = 0;
                           var30.addProperty("Active", true);
                           Unit var74 = Unit.INSTANCE;
                           this.request(var69, var30);
                        }
                     } else {
                        boolean active = isPodActive(vehiclex);
                        if (active) {
                           exitPending = vehiclex.getUUID();
                           this.leavePod();
                        }

                        JsonObject $this$indexOfFirst$iv = new JsonObject();
                        String var70 = "POD";
                        int $i$a$_apply_AircraftArmamentClient$press$4 = 0;
                        $this$indexOfFirst$iv.addProperty("Active", !active);
                        Unit var75 = Unit.INSTANCE;
                        this.request(var70, $this$indexOfFirst$iv);
                     }
                  } else if (AircraftArmamentKeys.DESIGNATE.isActiveAndMatches(key)) {
                     lastDesignateMs = System.currentTimeMillis();
                     this.commitHold(false);
                     int var32 = (int)(holdId++);
                     JsonObject var36 = new JsonObject();
                     String var71 = "DESIGNATE";
                     int $i$a$_apply_AircraftArmamentClient$press$sent$1 = 0;
                     var36.addProperty("Hold", holdId);
                     AircraftSensorDisplay.View monitor = isPodActive(vehiclex) ? null : AircraftSensorDisplay.INSTANCE.podView(vehiclex, mc.getFrameTime());
                     boolean active = isPodActive(vehiclex) || monitor != null;
                     var36.addProperty("Pod", active);
                     if (active) {
                        Vec3 var82 = null;
                        label209: {
                           if (monitor != null) {
                              var82 = monitor.getLook();
                              if (var82 != null) {
                                 break label209;
                              }
                           }

                           var82 = INSTANCE.podDirection(vehiclex, mc.getFrameTime());
                        }

                        if (var82 != null) {
                           Vec3 direction = var82;
                           int $i$a$_let_AircraftArmamentClient$press$sent$1$1 = 0;
                           JsonArray var15 = new JsonArray();
                           String it = "Direction";
                           int $i$a$_apply_AircraftArmamentClient$press$sent$1$1$1 = 0;
                           var15.add(direction.x);
                           var15.add(direction.y);
                           var15.add(direction.z);
                           Unit var20 = Unit.INSTANCE;
                           var36.add(it, (JsonElement)var15);
                        }
                     }

                     if (active) {
                        Vec3 var83 = null;
                        label200: {
                           if (monitor != null) {
                              var83 = monitor.getEye();
                              if (var83 != null) {
                                 break label200;
                              }
                           }

                           var83 = cameraPosition(vehiclex, mc.getFrameTime());
                        }

                        if (var83 != null) {
                           Vec3 origin = var83;
                           int $i$a$_let_AircraftArmamentClient$press$sent$1$2 = 0;
                           JsonArray var60 = new JsonArray();
                           String var64 = "Origin";
                           int $i$a$_apply_AircraftArmamentClient$press$sent$1$2$1 = 0;
                           var60.add(origin.x);
                           var60.add(origin.y);
                           var60.add(origin.z);
                           Unit var66 = Unit.INSTANCE;
                           var36.add(var64, (JsonElement)var60);
                        }
                     }

                     if (!active) {
                        boolean firstPerson = mc.options.getCameraType() == CameraType.FIRST_PERSON;
                        Vec3 var85;
                        if (firstPerson) {
                           Pair var84 = INSTANCE.presentedView();
                           var85 = var84 != null ? (Vec3)var84.getFirst() : null;
                        } else {
                           var85 = INSTANCE.laserNose(vehiclex, mc.getFrameTime());
                        }

                        Vec3 origin = var85;
                        Vec3 var87;
                        if (isSightActive(vehiclex)) {
                           Pair var86 = INSTANCE.presentedView();
                           var87 = var86 != null ? (Vec3)var86.getSecond() : null;
                        } else {
                           var87 = null;
                        }

                        if (var87 == null) {
                           if (origin != null) {
                              int $i$a$_let_AircraftArmamentClient$press$sent$1$look$1 = 0;
                              var87 = FixedWingGunSight.INSTANCE.laserRay(vehiclex, origin);
                           } else {
                              var87 = null;
                           }

                           if (var87 == null) {
                              if (firstPerson) {
                                 Pair var88 = INSTANCE.presentedView();
                                 var87 = var88 != null ? (Vec3)var88.getSecond() : null;
                              } else {
                                 var87 = null;
                              }
                           }
                        }

                        Vec3 look = var87;
                        if (origin != null && look != null) {
                           var36.addProperty("Camera", true);
                           JsonArray var56 = new JsonArray();
                           String var23 = "Origin";
                           int $i$a$_apply_AircraftArmamentClient$press$sent$1$3 = 0;
                           var56.add(origin.x);
                           var56.add(origin.y);
                           var56.add(origin.z);
                           Unit var25 = Unit.INSTANCE;
                           var36.add(var23, (JsonElement)var56);
                           var56 = new JsonArray();
                           var23 = "Direction";
                           $i$a$_apply_AircraftArmamentClient$press$sent$1$3 = 0;
                           var56.add(look.x);
                           var56.add(look.y);
                           var56.add(look.z);
                           var25 = Unit.INSTANCE;
                           var36.add(var23, (JsonElement)var56);
                        }
                     }

                     Unit var76 = Unit.INSTANCE;
                     boolean sent = this.request(var71, var36);
                     if (sent) {
                        holdVehicle = vehiclex.getUUID();
                        holdStartNanos = System.nanoTime();
                     }
                  } else if (AircraftArmamentKeys.STABILIZE.isActiveAndMatches(key) && isPodActive(vehiclex)) {
                     stabilizePending = false;
                     this.requestStabilize(vehiclex, mc.getFrameTime());
                  } else if (AircraftArmamentKeys.CLEAR.isActiveAndMatches(key)) {
                     request$default(this, "CLEAR_POINT", null, 2, null);
                  } else if (AircraftArmamentKeys.CLEAR_EXTRA.isActiveAndMatches(key)) {
                     request$default(this, "CLEAR_EXTRA_POINTS", null, 2, null);
                  } else if (!vehiclex.usesGroundVehicleWeaponScheme() && AircraftArmamentKeys.CYCLE.isActiveAndMatches(key)) {
                     List var92 = null;
                     label234: {
                        AircraftArmamentSnapshot var90 = getVehicleSnapshot(vehiclex);
                        if (var90 != null) {
                           AircraftDefinitionView var91 = var90.getDefinition();
                           if (var91 != null) {
                              var92 = var91.getMounts();
                              break label234;
                           }
                        }

                        var92 = null;
                     }

                     if (var92 == null) {
                        var92 = CollectionsKt.emptyList();
                     }

                     List pairs = var92;
                     if (!pairs.isEmpty()) {
                        int var93 = 0;
                        int $i$f$indexOfFirst = 0;
                        int index$iv = 0;
                        Iterator var47 = pairs.iterator();

                        while (true) {
                           if (!var47.hasNext()) {
                              var93 = -1;
                              break;
                           }

                           Object item$iv = var47.next();
                           AircraftMountView it = (AircraftMountView)item$iv;
                           int $i$a$_indexOfFirst_AircraftArmamentClient$press$5 = 0;
                           if (Intrinsics.areEqual(it.getId(), selectedPair)) {
                              var93 = index$iv;
                              break;
                           }

                           index$iv++;
                        }

                        int var72 = var93;
                        selectedPair = ((AircraftMountView)pairs.get((var72 + 1) % pairs.size())).getId();
                     }
                  } else if (!vehiclex.usesGroundVehicleWeaponScheme() && AircraftArmamentKeys.FIRE.isActiveAndMatches(key)) {
                     if (selectedPair != null) {
                        String pair = selectedPair;
                        int $i$a$_let_AircraftArmamentClient$press$6 = 0;
                        AircraftArmamentClient var89 = INSTANCE;
                        JsonObject var46 = new JsonObject();
                        String var52 = "FIRE";
                        AircraftArmamentClient var58 = var89;
                        int $i$a$_apply_AircraftArmamentClient$press$6$1 = 0;
                        var46.addProperty("Pair", pair);
                        Unit var63 = Unit.INSTANCE;
                        var58.request(var52, var46);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_key_3(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      INSTANCE.key(event);
   }

   public final void key(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key key = InputConstants.getKey(event.getKey(), event.getScanCode());
      if (event.getAction() == 0) {
         Intrinsics.checkNotNull(key);
         this.release(key);
      } else {
         Intrinsics.checkNotNull(key);
         this.press(key, event.getAction());
      }
   }

   @SubscribeEvent
   public static void __sub_mouse_4(@NotNull Pre event) {
      INSTANCE.mouse(event);
   }

   public final void mouse(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key button = Type.MOUSE.getOrCreate(event.getButton());
      if (event.getAction() == 0) {
         Intrinsics.checkNotNull(button);
         this.release(button);
      } else {
         Intrinsics.checkNotNull(button);
         this.press(button, event.getAction());
      }

      if (this.controlsActive()) {
         VehicleKeyMapping var10000 = AircraftArmamentKeys.DESIGNATE;
         Key var10001 = Type.MOUSE.getOrCreate(event.getButton());
         Intrinsics.checkNotNullExpressionValue(var10001, "getOrCreate(...)");
         if (var10000.isActiveAndMatches(var10001)) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void __sub_scroll_5(@NotNull MouseScrollingEvent event) {
      INSTANCE.scroll(event);
   }

   public final void scroll(@NotNull MouseScrollingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (this.controlsActive() && AircraftTvClient.INSTANCE.scroll(event.getScrollDelta())) {
         event.setCanceled(true);
      } else {
         VehicleEntity var10000 = this.pilot();
         if (var10000 != null) {
            VehicleEntity pod = var10000;
            int $i$a$_takeIf_AircraftArmamentClient$scroll$sighted$1 = 0;
            var10000 = isSightActive(pod) ? pod : null;
         } else {
            var10000 = null;
         }

         VehicleEntity sighted = var10000;
         if (sighted != null && this.controlsActive()) {
            double limit = AircraftSightPolicy.zoomLimit(sighted.sightMaxZoom());
            sightZoom = RangesKt.coerceIn(sightZoom * Math.pow(1.25, event.getScrollDelta()), 2.0, RangesKt.coerceAtLeast(limit, 2.0));
            event.setCanceled(true);
         } else if (podVehicle != null) {
            VehicleEntity vehicle = podVehicle;
            if (isPodActive(vehicle) && this.controlsActive()) {
               AircraftArmamentSnapshot var10 = getVehicleSnapshot(vehicle);
               if (var10 != null) {
                  AircraftDefinitionView var11 = var10.getDefinition();
                  if (var11 != null) {
                     AircraftPodView var12 = var11.getPod();
                     if (var12 != null) {
                        AircraftPodView pod = var12;
                        podZoom = RangesKt.coerceIn(podZoom * Math.pow(1.25, event.getScrollDelta()), 1.0, pod.getMaxZoom());
                        event.setCanceled(true);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private final Vec3 laserNose(VehicleEntity vehicle, float partial) {
      if (Float.isInfinite(partial) || Float.isNaN(partial)) {
         return null;
      } else {
         Vector3d p = vehicle.getVehicleTransform(partial).transformPosition(new Vector3d(0.0, vehicle.getBbHeight() * 0.5, 1.0));
         Vec3 var4 = new Vec3(p.x, p.y, p.z);
         int $i$a$_takeIf_AircraftArmamentClient$laserNose$1 = 0;
         double var7 = var4.x;
         if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
            var7 = var4.y;
            if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
               var7 = var4.z;
               if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
                  return true ? var4 : null;
               }
            }
         }

         return false ? var4 : null;
      }
   }

   private final Pair<Vec3, Vec3> presentedView() {
      Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (!camera.isInitialized()) {
         return null;
      } else {
         Vec3 origin = camera.getPosition();
         Vector3f it = camera.getLookVector();
         int $i$a$_let_AircraftArmamentClient$presentedView$look$1 = 0;
         Vec3 look = new Vec3(it.x(), it.y(), it.z());
         double length = look.length();
         double var8 = origin.x;
         if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
            double var9 = origin.y;
            if (!Double.isInfinite(var9) && !Double.isNaN(var9)) {
               double var10 = origin.z;
               if (!Double.isInfinite(var10) && !Double.isNaN(var10) && !Double.isInfinite(length) && !Double.isNaN(length) && !(length < 1.0E-6)) {
                  return TuplesKt.to(origin, look.scale(1.0 / length));
               }
            }
         }

         return null;
      }
   }

   @JvmStatic
   @Nullable
   public static final Double podMagnification(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return AircraftTvClient.activeFor(vehicle) ? AircraftTvClient.magnification() : (isPodActive(vehicle) ? Double.valueOf(podZoom) : sightMagnification(vehicle));
   }

   @JvmStatic
   public static final boolean sensorView(@Nullable VehicleEntity vehicle) {
      return isPodActive(vehicle) || AircraftTvClient.activeFor(vehicle) || isSightActive(vehicle);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 cameraPosition(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Screen var3 = Minecraft.getInstance().screen;
      AircraftLoadoutScreen var2 = var3 instanceof AircraftLoadoutScreen ? (AircraftLoadoutScreen)var3 : null;
      if (var2 != null) {
         Vec3 var9 = var2.cameraPosition(vehicle, partial);
         if (var9 != null) {
            int $i$a$_let_AircraftArmamentClient$cameraPosition$1 = 0;
            return var9;
         }
      }

      Vec3 var7 = AircraftTvClient.cameraPosition(vehicle, partial);
      if (var7 != null) {
         int $i$a$_let_AircraftArmamentClient$cameraPosition$2 = 0;
         return var7;
      } else {
         if (!Float.isInfinite(partial) && !Float.isNaN(partial) && isSightActive(vehicle)) {
            Vec3 var8 = vehicle.sightEyePosition(partial);
            if (var8 != null) {
               int $i$a$_let_AircraftArmamentClient$cameraPosition$3 = 0;
               return var8;
            }
         }

         return isPodActive(vehicle) && !Float.isInfinite(partial) && !Float.isNaN(partial) ? INSTANCE.podOrigin(vehicle, partial) : null;
      }
   }

   @Nullable
   public final Vec3 podOrigin(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (Float.isInfinite(partial) || Float.isNaN(partial)) {
         return null;
      } else {
         AircraftArmamentSnapshot var10000 = getVehicleSnapshot(vehicle);
         if (var10000 == null) {
            return null;
         } else {
            AircraftArmamentSnapshot snapshot = var10000;
            AircraftPodView var14 = snapshot.getDefinition().getPod();
            if (var14 == null) {
               return null;
            } else {
               AircraftPodView pod = var14;
               Vec3 point = this.podPoint(vehicle, snapshot, pod, partial);
               Vector4d position = vehicle.transformPosition(vehicle.getVehicleTransform(partial), point.x, point.y, point.z);
               Vec3 var7 = new Vec3(position.x, position.y, position.z);
               int $i$a$_takeIf_AircraftArmamentClient$podOrigin$1 = 0;
               double var10 = var7.x;
               if (!Double.isInfinite(var10) && !Double.isNaN(var10)) {
                  var10 = var7.y;
                  if (!Double.isInfinite(var10) && !Double.isNaN(var10)) {
                     var10 = var7.z;
                     if (!Double.isInfinite(var10) && !Double.isNaN(var10)) {
                        return true ? var7 : null;
                     }
                  }
               }

               return false ? var7 : null;
            }
         }
      }
   }

   private final Vec3 podPoint(VehicleEntity vehicle, AircraftArmamentSnapshot snapshot, AircraftPodView pod, float partial) {
      String var10000 = pod.getMount();
      if (var10000 != null) {
         String id = var10000;
         int $i$a$_let_AircraftArmamentClient$podPoint$mount$1 = 0;
         Iterable $this$firstOrNull$iv = snapshot.getDefinition().getMounts();
         int $i$f$firstOrNull = 0;
         Iterator var13 = $this$firstOrNull$iv.iterator();

         AircraftMountView _mntFound = null;
         while (true) {
            if (!var13.hasNext()) {
               _mntFound = null;
               break;
            }

            Object element$iv = var13.next();
            AircraftMountView it = (AircraftMountView)element$iv;
            int $i$a$_firstOrNull_AircraftArmamentClient$podPoint$mount$1$1 = 0;
            if (Intrinsics.areEqual(it.getId(), id)) {
               _mntFound = it;
               break;
            }
         }

         AircraftMountView var21 = _mntFound;
         if (var21 != null) {
            AircraftMountView mount = var21;
            if (!mount.getSweepFrames().isEmpty()) {
               int index = mount.getPositions().size();
               int sweep = pod.getMountPosition();
               if (0 <= sweep ? sweep < index : false) {
                  index = pod.getMountPosition();
                  double sweepx = AircraftMountPresentation.sweepFraction(vehicle, partial);
                  Vec3 swept = !Double.isInfinite(sweepx) && !Double.isNaN(sweepx)
                     ? mount.positionAtFraction(index, sweepx)
                     : mount.position(index, AircraftMountPresentation.speed(vehicle, partial));
                  Vec3 var22 = pod.getPosition().add(swept.subtract(mount.getPositions().get(index)));
                  Intrinsics.checkNotNullExpressionValue(var22, "add(...)");
                  return var22;
               }
            }

            return pod.getPosition();
         }
      }

      return pod.getPosition();
   }

   @JvmStatic
   @Nullable
   public static final Vec2 cameraRotation(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Screen var3 = Minecraft.getInstance().screen;
      AircraftLoadoutScreen direction = var3 instanceof AircraftLoadoutScreen ? (AircraftLoadoutScreen)var3 : null;
      if (direction != null) {
         Vec2 var10 = direction.cameraRotation(vehicle, partial);
         if (var10 != null) {
            int $i$a$_let_AircraftArmamentClient$cameraRotation$1 = 0;
            return var10;
         }
      }

      Vec2 var7 = AircraftTvClient.cameraRotation(vehicle);
      if (var7 != null) {
         int $i$a$_let_AircraftArmamentClient$cameraRotation$2 = 0;
         return var7;
      } else {
         if (!Float.isInfinite(partial) && !Float.isNaN(partial) && isSightActive(vehicle)) {
            LocalPlayer var8 = Minecraft.getInstance().player;
            if (var8 != null) {
               int $i$a$_let_AircraftArmamentClient$cameraRotation$3 = 0;
               return new Vec2(var8.getViewYRot(partial), var8.getViewXRot(partial));
            }
         }

         Vec3 var10000 = INSTANCE.podDirection(vehicle, partial);
         if (var10000 == null) {
            return null;
         } else {
            Vec3 directionx = var10000;
            return new Vec2(
               (float)Math.toDegrees(Math.atan2(-directionx.x, directionx.z)),
               (float)Math.toDegrees(Math.atan2(-directionx.y, Math.hypot(directionx.x, directionx.z)))
            );
         }
      }
   }

   private final Vec3 podDirection(VehicleEntity vehicle, float partial) {
      if (isPodActive(vehicle) && !Float.isInfinite(partial) && !Float.isNaN(partial)) {
         AircraftArmamentSnapshot var10000 = getVehicleSnapshot(vehicle);
         if (var10000 != null) {
            AircraftDefinitionView var4 = var10000.getDefinition();
            if (var4 != null) {
               AircraftPodView var5 = var4.getPod();
               if (var5 != null) {
                  AircraftPodView pod = var5;
                  AircraftPodStabilizer var6 = aim;
                  Matrix4d var10002 = vehicle.getVehicleTransform(partial);
                  Vec3 var10003 = cameraPosition(vehicle, partial);
                  if (var10003 == null) {
                     return null;
                  }

                  return var6.direction(pod, var10002, var10003);
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_cameraRoll_6(@NotNull ComputeCameraAngles event) {
      INSTANCE.cameraRoll(event);
   }

   public final void cameraRoll(@NotNull ComputeCameraAngles event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (isPodActive(podVehicle)
         || AircraftTvClient.active()
         || isSightActive(this.pilot())
         || Minecraft.getInstance().screen instanceof AircraftLoadoutScreen) {
         event.setRoll(0.0F);
      }
   }

   public final void renderHud(@NotNull GuiGraphics graphics, float partial, int width, int height) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Minecraft mc = Minecraft.getInstance();
      if (!mc.options.hideGui && mc.screen == null && !Float.isInfinite(partial) && !Float.isNaN(partial)) {
         VehicleEntity var10000 = this.pilot();
         if (var10000 != null) {
            VehicleEntity vehicle = var10000;
            AircraftRearmClient.renderHud(graphics, vehicle, width, height);
            AircraftArmamentSnapshot var35 = getVehicleSnapshot(vehicle);
            if (var35 != null) {
               AircraftArmamentSnapshot state = var35;
               int color = -14995;
               AircraftDesignationHud var36 = AircraftDesignationHud.INSTANCE;
               Iterable helmet = state.getDesignationMarks();
               AircraftDesignationHud var19 = var36;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(helmet, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : helmet) {
                  AircraftDesignationMark var16 = (AircraftDesignationMark)item$iv$iv;
                  int $i$a$_map_AircraftArmamentClient$renderHud$1 = 0;
                  destination$iv$iv.add(var16.display((Level)mc.level, partial));
               }

               List var21 = (List)destination$iv$iv;
               var19.render(graphics, var21, width, height);
               if (AircraftTvClient.activeFor(vehicle)) {
                  AircraftTvClient.INSTANCE.renderHud(graphics, width, height);
               } else {
                  if (isPodActive(vehicle)) {
                     com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.drawTvFrame(graphics, width, height, 0.0F, 0.0F);
                     Locale $this$mapTo$iv$iv = Locale.ROOT;
                     String var26 = "%.1fx";
                     Object[] var29 = new Object[]{podZoom};
                     String var37 = String.format($this$mapTo$iv$iv, var26, Arrays.copyOf(var29, var29.length));
                     Intrinsics.checkNotNullExpressionValue(var37, "format(...)");
                     String zoom = var37;
                     graphics.drawCenteredString(
                        mc.font,
                        "TARGETING POD  "
                           + zoom
                           + "  |  ["
                           + AircraftArmamentKeys.DESIGNATE.getTranslatedKeyMessage().getString()
                           + "] Designate, hold: add point",
                        width / 2,
                        24,
                        color
                     );
                     graphics.drawCenteredString(
                        mc.font, "STAB  [" + AircraftArmamentKeys.STABILIZE.getTranslatedKeyMessage().getString() + "] Re-measure", width / 2, 36, color
                     );
                     graphics.fill(width / 2 - 5, height / 2, width / 2 + 6, height / 2 + 1, color);
                     graphics.fill(width / 2, height / 2 - 5, width / 2 + 1, height / 2 + 6, color);
                  }

                  if (isSightActive(vehicle)) {
                     if (com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.isDigitalScreenGunner(vehicle)) {
                        com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.drawTvFrame(graphics, width, height, 0.0F, 0.0F);
                     } else {
                        com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.drawVignette(graphics, width, height, 0.0F, 0.0F);
                     }
                     Locale var25 = Locale.ROOT;
                     String var27 = "%.1fx";
                     Object[] var30 = new Object[1];
                     Double var10002 = sightMagnification(vehicle);
                     var30[0] = var10002 != null ? var10002 : 1.0;
                     String var38 = String.format(var25, var27, Arrays.copyOf(var30, var30.length));
                     Intrinsics.checkNotNullExpressionValue(var38, "format(...)");
                     String zoom = var38;
                     graphics.drawCenteredString(
                        mc.font,
                        "TARGETING SIGHT  "
                           + zoom
                           + "  |  ["
                           + AircraftArmamentKeys.DESIGNATE.getTranslatedKeyMessage().getString()
                           + "] Designate, hold: add point  |  ["
                           + AircraftArmamentKeys.POD.getTranslatedKeyMessage().getString()
                           + "] Leave",
                        width / 2,
                        24,
                        color
                     );
                  }

                  AircraftSeekerHud.Search helmetx = AircraftHelmetSightClient.INSTANCE.render(graphics, vehicle, state.getSeek(), partial, width, height);
                  AircraftSeekView var39 = state.getSeek();
                  if (var39 != null) {
                     Vec3 var42 = null;
                     AircraftSeekView seek = var39;
                     $i$f$mapTo = 0;
                     Entity var40;
                     if (lockTargetEntity == null) {
                        var40 = null;
                     } else {
                        Entity var32 = lockTargetEntity;
                        int $i$a$_takeIf_AircraftArmamentClient$renderHud$2$target$1 = 0;
                        var40 = !var32.isRemoved() && Intrinsics.areEqual(var32.getUUID(), seek.getTarget()) ? var32 : null;
                     }

                     label58: {
                        Entity target = var40;
                        if (target != null) {
                           Vec3 var41 = target.getPosition(partial);
                           if (var41 != null) {
                              var42 = var41.add(0.0, target.getBbHeight() * 0.5, 0.0);
                              if (var42 != null) {
                                 break label58;
                              }
                           }
                        }

                        var42 = seek.getPosition();
                     }

                     Vec3 displayPoint = var42;
                     AircraftSeekerHud.INSTANCE.render(graphics, vehicle, seek, displayPoint, partial, width, height, helmetx);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_unload_7(@NotNull Unload event) {
      INSTANCE.unload(event);
   }

   public final void unload(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel() == level) {
         this.reset();
      }
   }

   @SubscribeEvent
   public static void __sub_logout_8(@NotNull LoggingOut event) {
      INSTANCE.logout(event);
   }

   public final void logout(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      this.reset();
      AircraftArmamentNetwork.resetClient();
   }

   private final void reset() {
      FriendlyVehicleMarker.INSTANCE.clear();
      AircraftLoadoutHologramState.clear();
      AircraftSeekerHud.INSTANCE.reset();
      AircraftRearmClient.clear();
      this.leavePod();
      AircraftTvClient.INSTANCE.end();
      cache.clear();
      level = null;
      selectedOwner = null;
      selectedPair = null;
      exitPending = null;
      lastRejectLogNanos.clear();
   }

   private static final void receive$lambda$9(JsonObject $copied) {
      Intrinsics.checkNotNull($copied);
      receive($copied);
   }

   private static final int manualCommand$held(VehicleKeyMapping key) {
      return key.isDown() && key.isConflictContextAndModifierActive() ? 1 : 0;
   }
}
