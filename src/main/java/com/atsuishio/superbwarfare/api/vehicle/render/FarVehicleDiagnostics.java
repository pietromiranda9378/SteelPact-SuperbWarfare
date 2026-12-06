package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.client.renderer.FarTerrainMeshes;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehicleDiagnostics {
   @NotNull
   public static final FarVehicleDiagnostics INSTANCE = new FarVehicleDiagnostics();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> lastModelTick = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Double> lastSampleTick = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> lastLightTick = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, String> lastVisibility = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> lastTerrainWait = new WeakHashMap<>();
   private static long visibilityTick = Long.MIN_VALUE;
   private static int visibilityEvents;
   @Nullable
   private static UUID session;
   private static long lastPassTick = Long.MIN_VALUE;

   private FarVehicleDiagnostics() {
   }

   public final void terrainWait(@NotNull VehicleEntity vehicle, @NotNull Vec3 camera, @NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      if (EliteDiagnostics.isClientEnabled()) {
         this.refreshSession();
         long tick = vehicle.level().getGameTime();
         Long var10000 = lastTerrainWait.get(vehicle);
         boolean var35;
         if (var10000 != null) {
            long it = var10000.longValue();
            int $i$a$_let_FarVehicleDiagnostics$terrainWait$1 = 0;
            long count$iv = tick - it;
            var35 = 0L <= count$iv ? count$iv < 20L : false;
         } else {
            var35 = false;
         }

         if (!var35) {
            Long sections = tick;
            lastTerrainWait.put(vehicle, sections);
            Set chunks = FarTerrainPolicy.INSTANCE.renderCoverage(camera.x, camera.z, bounds.minX, bounds.minZ, bounds.maxX, bounds.maxZ);
            Set sectionsx = FarTerrainClient.INSTANCE.sections(camera, bounds);
            Entity var36 = vehicle;
            Object[] var24 = new Object[20];
            var24[0] = "required_chunks";
            var24[1] = chunks.size();
            var24[2] = "over_chunk_budget";
            var24[3] = chunks.size() > 2048;
            var24[4] = "missing_terrain";
            var $this$count$iv = chunks;
            byte var21 = 5;
            String var19 = "CLIENT_TERRAIN_WAIT";
            String var18 = "far_render";
            Entity var17 = var36;
            int $i$f$count = 0;
            int var37;
            if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
               var37 = 0;
            } else {
               int count$iv = 0;

               for (Object element$iv : $this$count$iv) {
                  long it = ((Number)element$iv).longValue();
                  int $i$a$_count_FarVehicleDiagnostics$terrainWait$2 = 0;
                  if (!FarTerrainClient.contains(it)) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var37 = count$iv;
            }

            int var22 = var37;
            var24[var21] = var22;
            var24[6] = "pending_mesh_sections";
            $this$count$iv = sectionsx;
            var21 = 7;
            $i$f$count = 0;
            int var38;
            if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
               var38 = 0;
            } else {
               int count$iv = 0;

               for (Object element$ivx : $this$count$iv) {
                  FarTerrainVisibility.Section it = (FarTerrainVisibility.Section)element$ivx;
                  int $i$a$_count_FarVehicleDiagnostics$terrainWait$3 = 0;
                  if (!FarTerrainMeshes.ready(it)) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var38 = count$iv;
            }

            var22 = var38;
            var24[var21] = var22;
            var24[8] = "camera_x";
            var24[9] = camera.x;
            var24[10] = "camera_y";
            var24[11] = camera.y;
            var24[12] = "camera_z";
            var24[13] = camera.z;
            var24[14] = "vehicle_x";
            var24[15] = vehicle.getX();
            var24[16] = "vehicle_y";
            var24[17] = vehicle.getY();
            var24[18] = "vehicle_z";
            var24[19] = vehicle.getZ();
            EliteDiagnostics.record(var17, var18, var19, var24);
         }
      }
   }

   public final void visibility(@NotNull VehicleEntity vehicle, @NotNull String reason) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (EliteDiagnostics.isClientEnabled()) {
         this.refreshSession();
         if (!Intrinsics.areEqual(lastVisibility.get(vehicle), reason)) {
            long tick = vehicle.level().getGameTime();
            if (tick != visibilityTick) {
               visibilityTick = tick;
               visibilityEvents = 0;
            }

            if (visibilityEvents < 64) {
               int var5 = visibilityEvents++;
               lastVisibility.put(vehicle, reason);
               Entity var10000 = vehicle;
               Object[] var6 = new Object[]{
                  "reason",
                  reason,
                  "copy",
                  FarVehicleCopies.isCopy(vehicle),
                  "presentation_tick",
                  FarVehicleClient.time$default(FarVehicleClient.INSTANCE, 0.0F, 1, null)
               };
               EliteDiagnostics.record(var10000, "far_render", "VISIBILITY_CHANGED", var6);
            }
         }
      }
   }

   @JvmStatic
   public static final void lighting(@NotNull VehicleEntity vehicle, int packedLight) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (EliteDiagnostics.isClientEnabled()) {
         INSTANCE.refreshSession();
         long tick = vehicle.level().getGameTime();
         Long var10000 = lastLightTick.get(vehicle);
         boolean var11;
         if (var10000 != null) {
            long it = var10000.longValue();
            int $i$a$_let_FarVehicleDiagnostics$lighting$1 = 0;
            long var9 = tick - it;
            var11 = 0L <= var9 ? var9 < 20L : false;
         } else {
            var11 = false;
         }

         if (!var11) {
            Long var5 = tick;
            lastLightTick.put(vehicle, var5);
            Entity var12 = vehicle;
            Object[] var4 = new Object[]{
               "copy",
               FarVehicleCopies.isCopy(vehicle),
               "block_light",
               packedLight >> 4 & 15,
               "sky_light",
               packedLight >> 20 & 15,
               "terrain_light",
               FarTerrainClient.contains(ChunkPos.asLong(vehicle.blockPosition())),
               "fog_start",
               RenderSystem.getShaderFogStart(),
               "fog_end",
               RenderSystem.getShaderFogEnd()
            };
            EliteDiagnostics.record(var12, "far_render", "LIGHT_SAMPLE", var4);
         }
      }
   }

   @JvmStatic
   public static final void modelRendered(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (EliteDiagnostics.isClientEnabled()) {
         INSTANCE.refreshSession();
         long tick = vehicle.level().getGameTime();
         Long previous = lastModelTick.get(vehicle);
         if (previous != null) {
            long var4 = tick - previous;
            if (0L <= var4 ? var4 < 20L : false) {
               return;
            }
         }

         Long var5 = tick;
         lastModelTick.put(vehicle, var5);
         Entity var10000 = vehicle;
         Object[] var6 = new Object[]{
            "copy", FarVehicleCopies.isCopy(vehicle), "x", vehicle.getX(), "y", vehicle.getY(), "z", vehicle.getZ(), "wreck", vehicle.isWreck()
         };
         EliteDiagnostics.record(var10000, "far_render", "MODEL_DRAWN", var6);
      }
   }

   @JvmStatic
   public static final void modelRendered(@NotNull VehicleEntity vehicle, float partialTick, @NotNull Vec3 anchor, float fade) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      modelRendered(vehicle);
      if (EliteDiagnostics.isClientEnabled() && Boolean.getBoolean("bvp.diagnostics.scenarios")) {
         double tick = (double)vehicle.level().getGameTime() + partialTick;
         double presentationTick = FarVehicleClient.INSTANCE.time(partialTick);
         Double previous = lastSampleTick.get(vehicle);
         if (previous == null || !(presentationTick >= previous) || !(presentationTick - previous < 0.25)) {
            Object var36 = null;
            Object var34 = null;
            Object var32 = null;
            Object var30 = null;
            Object var38 = null;
            Object var28 = null;
            Double segment = presentationTick;
            lastSampleTick.put(vehicle, segment);
            FarVehicleStore.Entry var10000 = FarVehicleClient.INSTANCE.getStore().get(vehicle.getId());
            if (var10000 != null) {
               FarVehicleStore.Entry var11 = var10000;
               int $i$a$_takeIf_FarVehicleDiagnostics$modelRendered$entry$1 = 0;
               var10000 = Intrinsics.areEqual(var11.getCurrent().getUuid(), vehicle.getStringUUID())
                     && Intrinsics.areEqual(var11.getCurrent().getType(), vehicle.getEncodeId())
                     && Intrinsics.areEqual(var11.getCurrent().getOverrideData(), vehicle.getOverride())
                     && FarVehicleClient.INSTANCE.currentLevel() == vehicle.level()
                  ? var11
                  : null;
            } else {
               var10000 = null;
            }

            FarVehicleStore.Entry entry = var10000;
            if (entry != null) {
               int $i$a$_let_FarVehicleDiagnostics$modelRendered$segment$1 = 0;
               var10000 = FarVehicleStore.Companion.segment(entry, presentationTick);
            } else {
               var10000 = null;
            }

            FarVehicleStore.Entry segmentx = var10000;
            Entity var26 = vehicle;
            String var10001 = "far_render";
            String var10002 = "MODEL_SAMPLE";
            Object[] var22 = new Object[38];
            var22[0] = "copy";
            var22[1] = FarVehicleCopies.isCopy(vehicle);
            var22[2] = "render_tick";
            var22[3] = tick;
            var22[4] = "partial_tick";
            var22[5] = partialTick;
            var22[6] = "x";
            var22[7] = anchor.x;
            var22[8] = "y";
            var22[9] = anchor.y;
            var22[10] = "z";
            var22[11] = anchor.z;
            var22[12] = "fade";
            var22[13] = fade;
            var22[14] = "presentation_tick";
            var22[15] = presentationTick;
            var22[16] = "receipt_tick";
            var22[17] = entry != null ? entry.getReceivedTick() : null;
            var22[18] = "interval";
            var22[19] = entry != null ? entry.getInterval() : null;
            var22[20] = "alpha";
            Object[] var10003 = var22;
            byte var10004 = 21;
            Float var10005;
            if (segmentx != null) {
               byte var19 = 21;
               String var17 = "MODEL_SAMPLE";
               String var16 = "far_render";
               Entity var15 = var26;
               int $i$a$_let_FarVehicleDiagnostics$modelRendered$1 = 0;
               Float var20 = FarVehicleStore.Companion.alpha(segmentx, presentationTick);
               var26 = var15;
               var10001 = var16;
               var10002 = var17;
               var10003 = var22;
               var10004 = var19;
               var10005 = var20;
            } else {
               var10005 = null;
            }

            label108: {
               var10003[var10004] = var10005;
               var22[22] = "segment_start_tick";
               var22[23] = segmentx != null ? segmentx.getStartTick() : null;
               var22[24] = "segment_end_tick";
               var22[25] = segmentx != null ? segmentx.getEndTick() : null;
               var22[26] = "previous_x";
               if (segmentx != null) {
                  FarVehicleSnapshot var27 = segmentx.getPrevious();
                  if (var27 != null) {
                     var28 = var27.getX();
                     break label108;
                  }
               }

               var28 = null;
            }

            label103: {
               var22[27] = var28;
               var22[28] = "previous_y";
               if (segmentx != null) {
                  FarVehicleSnapshot var29 = segmentx.getPrevious();
                  if (var29 != null) {
                     var30 = var29.getY();
                     break label103;
                  }
               }

               var30 = null;
            }

            label98: {
               var22[29] = var30;
               var22[30] = "previous_z";
               if (segmentx != null) {
                  FarVehicleSnapshot var31 = segmentx.getPrevious();
                  if (var31 != null) {
                     var32 = var31.getZ();
                     break label98;
                  }
               }

               var32 = null;
            }

            label93: {
               var22[31] = var32;
               var22[32] = "current_x";
               if (segmentx != null) {
                  FarVehicleSnapshot var33 = segmentx.getCurrent();
                  if (var33 != null) {
                     var34 = var33.getX();
                     break label93;
                  }
               }

               var34 = null;
            }

            label88: {
               var22[33] = var34;
               var22[34] = "current_y";
               if (segmentx != null) {
                  FarVehicleSnapshot var35 = segmentx.getCurrent();
                  if (var35 != null) {
                     var36 = var35.getY();
                     break label88;
                  }
               }

               var36 = null;
            }

            label83: {
               var22[35] = var36;
               var22[36] = "current_z";
               if (segmentx != null) {
                  FarVehicleSnapshot var37 = segmentx.getCurrent();
                  if (var37 != null) {
                     var38 = var37.getZ();
                     break label83;
                  }
               }

               var38 = null;
            }

            var22[37] = var38;
            EliteDiagnostics.record(var26, var10001, var10002, var22);
         }
      }
   }

   @JvmOverloads
   public final void renderPass(long tick, int cached, int requested, int copies, int range, @NotNull String gate, int terrainWaiting) {
      Intrinsics.checkNotNullParameter(gate, "gate");
      if (EliteDiagnostics.isClientEnabled()) {
         this.refreshSession();
         if (lastPassTick != Long.MIN_VALUE) {
            long var9 = tick - lastPassTick;
            if (0L <= var9 ? var9 < 20L : false) {
               return;
            }
         }

         lastPassTick = tick;
         Object[] var11 = new Object[]{
            "cached", cached, "requested", requested, "copies", copies, "range", range, "gate", gate, "terrain_waiting", terrainWaiting
         };
         EliteDiagnostics.recordClient(tick, "far_render", "RENDER_PASS", var11);
      }
   }

   // $VF: synthetic method
   public static void renderPass$default(
      FarVehicleDiagnostics var0, long var1, int var3, int var4, int var5, int var6, String var7, int var8, int var9, Object var10
   ) {
      if ((var9 & 32) != 0) {
         var7 = "DRAW_ATTEMPTED";
      }

      if ((var9 & 64) != 0) {
         var8 = 0;
      }

      var0.renderPass(var1, var3, var4, var5, var6, var7, var8);
   }

   private final void refreshSession() {
      UUID current = EliteDiagnostics.clientSessionId();
      if (!Intrinsics.areEqual(current, session)) {
         session = current;
         lastModelTick.clear();
         lastSampleTick.clear();
         lastLightTick.clear();
         lastVisibility.clear();
         lastTerrainWait.clear();
         visibilityTick = Long.MIN_VALUE;
         visibilityEvents = 0;
         lastPassTick = Long.MIN_VALUE;
      }
   }

   @JvmOverloads
   public final void renderPass(long tick, int cached, int requested, int copies, int range, @NotNull String gate) {
      Intrinsics.checkNotNullParameter(gate, "gate");
      renderPass$default(this, tick, cached, requested, copies, range, gate, 0, 64, null);
   }

   @JvmOverloads
   public final void renderPass(long tick, int cached, int requested, int copies, int range) {
      renderPass$default(this, tick, cached, requested, copies, range, null, 0, 96, null);
   }
}
