package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPredictor;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent.Post;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftBombHud {
   @NotNull
   public static final AircraftBombHud INSTANCE = new AircraftBombHud();
   private static final int MAX_LEAD_TICKS = 20;
   @Nullable
   private static VehicleEntity vehicle;
   @Nullable
   private static String weapon;
   @Nullable
   private static Vec3 point;
   @Nullable
   private static Vec3 previousPoint;
   @Nullable
   private static Vec3 trackerBase;
   private static int trackerAge;

   private AircraftBombHud() {
   }

   private final String selectedBomb(VehicleEntity current) {
      String[] $this$firstOrNull$iv = new String[]{current.getGunName(0), null};
      String[] var10000 = $this$firstOrNull$iv;
      byte var10001 = 1;
      Integer var10002 = current.getSecondaryWeaponIndex(0);
      String var19;
      if (var10002 != null) {
         int element$iv = var10002.intValue();
         byte var11 = 1;
         int $i$a$_let_AircraftBombHud$selectedBomb$1 = 0;
         String var12 = current.getGunName(0, element$iv);
         var10000 = $this$firstOrNull$iv;
         var10001 = var11;
         var19 = var12;
      } else {
         var19 = null;
      }

      var10000[var10001] = var19;
      Sequence $this$firstOrNull$ivx = SequencesKt.filterNotNull(SequencesKt.sequenceOf($this$firstOrNull$iv));
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$ivx.iterator();

      while (true) {
         if (var4.hasNext()) {
            Object element$iv = var4.next();
            String id = (String)element$iv;
            int $i$a$_firstOrNull_AircraftBombHud$selectedBomb$2 = 0;
            String var17 = AircraftStoreWeapons.INSTANCE.mountId(id);
            boolean var18;
            if (var17 != null) {
               String mount = var17;
               int $i$a$_let_AircraftBombHud$selectedBomb$2$1 = 0;
               var18 = AircraftBombPredictor.isFreeFall(AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(current, mount));
            } else {
               var18 = false;
            }

            var10000 = null;
            if (!var18) {
               continue;
            }

            return (String)element$iv;
         }

         break;
      }

      return null;
   }

   private final void reset() {
      point = null;
      previousPoint = null;
      trackerBase = null;
      trackerAge = 0;
   }

   private final AircraftBombPredictor.Release release(Minecraft mc, VehicleEntity current) {
      Vec3 base = current.getPositionCodec().decode(0L, 0L, 0L);
      if (!Intrinsics.areEqual(base, trackerBase)) {
         trackerBase = base;
         trackerAge = 0;
      } else {
         int snapshot = trackerAge++;
      }

      VehicleFlightInstrumentSnapshot snapshot = current.getVehicleFlightInstrumentSnapshot(1.0F);
      Vec3 motion = current.resolveVehicleFlightStrategy() != null && snapshot.getSequence() != VehicleFlightInstrumentSnapshot.EMPTY.getSequence()
         ? snapshot.getMotion()
         : current.getDeltaMovement();
      double latencyMs = motion.x;
      if (!Double.isInfinite(latencyMs) && !Double.isNaN(latencyMs)) {
         latencyMs = motion.y;
         if (!Double.isInfinite(latencyMs) && !Double.isNaN(latencyMs)) {
            latencyMs = motion.z;
            if (!Double.isInfinite(latencyMs) && !Double.isNaN(latencyMs) && !(base.distanceToSqr(current.position()) > 4096.0)) {
               int var17;
               label46: {
                  if (mc.player != null) {
                     Object var16 = null;
                     label43: {
                        LocalPlayer it = mc.player;
                        int $i$a$_let_AircraftBombHud$release$latencyMs$1 = 0;
                        ClientPacketListener var10000 = mc.getConnection();
                        if (var10000 != null) {
                           PlayerInfo var15 = var10000.getPlayerInfo(it.getUUID());
                           if (var15 != null) {
                              var16 = var15.getLatency();
                              break label43;
                           }
                        }

                        var16 = null;
                     }

                     if (var16 != null) {
                        var17 = ((Number)var16).intValue();
                        break label46;
                     }
                  }

                  var17 = 0;
               }

               int latencyMsx = var17;
               int roundTrip = (int)Math.round(RangesKt.coerceAtLeast(latencyMsx, 0) / 50.0);
               int lead = RangesKt.coerceIn(trackerAge + roundTrip, 0, 20);
               Vec3 var18 = base.add(motion.scale(lead));
               Intrinsics.checkNotNullExpressionValue(var18, "add(...)");
               Intrinsics.checkNotNull(motion);
               return new AircraftBombPredictor.Release(var18, motion);
            }
         }
      }

      Vec3 var10002 = current.position();
      Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
      Intrinsics.checkNotNull(motion);
      return new AircraftBombPredictor.Release(var10002, motion);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (!mc.isPaused()) {
            Entity selected = mc.player != null ? mc.player.getVehicle() : null;
            VehicleEntity current = selected instanceof VehicleEntity ? (VehicleEntity)selected : null;
            String var10000;
            if (current != null) {
               int $i$a$_let_AircraftBombHud$tick$selected$1 = 0;
               var10000 = this.selectedBomb(current);
            } else {
               var10000 = null;
            }

            String selectedx = var10000;
            if (current != vehicle || !Intrinsics.areEqual(selectedx, weapon)) {
               this.reset();
               vehicle = current;
               weapon = selectedx;
            }

            if (current != null && selectedx != null) {
               boolean var11;
               if (mc.player != null) {
                  Entity p0 = (Entity)mc.player;
                  int $i$a$_let_AircraftBombHud$tick$1 = 0;
                  var11 = current.getSeatIndex(p0) == 0;
               } else {
                  var11 = false;
               }

               if (var11) {
                  Intrinsics.checkNotNull(mc);
                  Vec3 next = AircraftBombPredictor.predictImpact(current, selectedx, this.release(mc, current));
                  previousPoint = next != null && point != null ? point : next;
                  point = next;
                  return;
               }
            }

            this.reset();
         }
      }
   }

   @SubscribeEvent
   public static void __sub_render_2(@NotNull Post event) {
      INSTANCE.render(event);
   }

   public final void render(@NotNull Post event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Minecraft mc = Minecraft.getInstance();
      Entity from = mc.player != null ? mc.player.getVehicle() : null;
      VehicleEntity var10000 = from instanceof VehicleEntity ? (VehicleEntity)from : null;
      if ((from instanceof VehicleEntity ? (VehicleEntity)from : null) != null) {
         VehicleEntity current = var10000;
         if (current == vehicle && Intrinsics.areEqual(this.selectedBomb(current), weapon) && !mc.options.hideGui && mc.screen == null) {
            if (point != null) {
               Vec3 to = point;
               Vec3 var26 = previousPoint;
               if (previousPoint == null) {
                  var26 = to;
               }

               Vec3 fromx = var26;
               double partial = RangesKt.coerceIn(event.getPartialTick(), 0.0, 1.0);
               Vec3 var27 = fromx.lerp(to, partial);
               Intrinsics.checkNotNullExpressionValue(var27, "lerp(...)");
               Vec3 center = VectorToolKt.worldToScreen(var27);
               int width = mc.getWindow().getGuiScaledWidth();
               int height = mc.getWindow().getGuiScaledHeight();
               if (!(center.z <= 0.0)) {
                  double g = center.x;
                  if (!Double.isInfinite(g) && !Double.isNaN(g)) {
                     g = center.y;
                     if (!Double.isInfinite(g) && !Double.isNaN(g)) {
                        g = width;
                        double matrix = center.x;
                        if (0.0 <= matrix ? matrix <= g : false) {
                           g = height;
                           matrix = center.y;
                           if (0.0 <= matrix ? matrix <= g : false) {
                              GuiGraphics gx = event.getGuiGraphics();
                              VertexConsumer buffer = gx.bufferSource().getBuffer(RenderType.gui());
                              Matrix4f matrixx = gx.pose().last().pose();

                              for (int i = 0; i < 64; i++) {
                                 double a = i * Math.PI / 32;
                                 double b = (i + 1) * Math.PI / 32;
                                 render$vertex(buffer, matrixx, center.x + Math.cos(a) * 14.8, center.y + Math.sin(a) * 14.8);
                                 render$vertex(buffer, matrixx, center.x + Math.cos(b) * 14.8, center.y + Math.sin(b) * 14.8);
                                 render$vertex(buffer, matrixx, center.x + Math.cos(b) * 16.0, center.y + Math.sin(b) * 16.0);
                                 render$vertex(buffer, matrixx, center.x + Math.cos(a) * 16.0, center.y + Math.sin(a) * 16.0);
                              }

                              render$quad(buffer, matrixx, center.x - 5.0, center.y - 0.6, center.x + 5.0, center.y + 0.6);
                              render$quad(buffer, matrixx, center.x - 0.6, center.y - 5.0, center.x + 0.6, center.y - 0.6);
                              render$quad(buffer, matrixx, center.x - 0.6, center.y + 0.6, center.x + 0.6, center.y + 5.0);
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static final void render$vertex(VertexConsumer buffer, Matrix4f matrix, double x, double y) {
      buffer.vertex(matrix, (float)x, (float)y, 0.0F).color(255, 255, 255, 230).endVertex();
   }

   private static final void render$quad(VertexConsumer buffer, Matrix4f matrix, double x0, double y0, double x1, double y1) {
      render$vertex(buffer, matrix, x0, y0);
      render$vertex(buffer, matrix, x0, y1);
      render$vertex(buffer, matrix, x1, y1);
      render$vertex(buffer, matrix, x1, y0);
   }
}
