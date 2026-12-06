package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftHelmetSightClient {
   @NotNull
   public static final AircraftHelmetSightClient INSTANCE = new AircraftHelmetSightClient();
   private static final int GREEN = -12779676;
   private static final int DIM = -1331650400;
   private static final double RESEND_DEGREES = 0.25;
   private static final int KEEPALIVE_TICKS = 6;
   @Nullable
   private static AircraftHelmetSightClient.Cue latest;
   private static int latestAge = 1073741823;
   @Nullable
   private static Vec3 lastSent;
   private static int ticksSinceSend = 1073741823;
   @Nullable
   private static VehicleEntity reporting;

   private AircraftHelmetSightClient() {
   }

   private final Double limit(VehicleEntity vehicle, AircraftSeekView seek) {
      if ((seek != null ? seek.getActiveAam() : false) && Intrinsics.areEqual(seek.getCategory(), "AIR_TO_AIR")) {
         String var10000 = AircraftStoreWeapons.INSTANCE.mountId(seek.getWeaponId());
         if (var10000 == null) {
            return null;
         } else {
            String mount = var10000;
            JsonObject var5 = AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, mount);
            if (var5 == null) {
               return null;
            } else {
               JsonObject store = var5;
               return AircraftHelmetSight.limit(AircraftArmamentManager.definition(vehicle), store);
            }
         }
      } else {
         return null;
      }
   }

   private final AircraftHelmetSightClient.Cue sample(VehicleEntity vehicle, AircraftSeekView seek, float partial) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return null;
      } else {
         LocalPlayer player = mc.player;
         if (mc.options.getCameraType() != CameraType.FIRST_PERSON || mc.cameraEntity != player) {
            return null;
         } else if (!VehicleFreeCameraController.isActive((Player)player)) {
            return null;
         } else if (!AircraftArmamentClient.isPodActive(vehicle) && !AircraftTvClient.activeFor(vehicle)) {
            Double var10000 = this.limit(vehicle, seek);
            if (var10000 == null) {
               return null;
            } else {
               double limit = var10000;
               Vector3f look = mc.gameRenderer.getMainCamera().getLookVector();
               Vec3 view = new Vec3(look);
               double transform = view.x;
               if (!Double.isInfinite(transform) && !Double.isNaN(transform)) {
                  transform = view.y;
                  if (!Double.isInfinite(transform) && !Double.isNaN(transform)) {
                     transform = view.z;
                     if (!Double.isInfinite(transform) && !Double.isNaN(transform) && !(view.lengthSqr() < 0.5)) {
                        Matrix4d transformx = vehicle.getVehicleTransform(partial);
                        Vector3d n = transformx.transformDirection(new Vector3d(0.0, 0.0, 1.0)).normalize();
                        double off = AircraftHelmetSight.angleDegrees(new Vec3(n.x, n.y, n.z), view);
                        if (off < 2.0) {
                           return null;
                        }

                        Vector3d l = new Matrix4d((Matrix4dc)transformx).invert().transformDirection(new Vector3d(view.x, view.y, view.z)).normalize();
                        Vec3 var10003 = view.normalize();
                        Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
                        return new AircraftHelmetSightClient.Cue(vehicle, var10003, new Vec3(l.x, l.y, l.z), off, limit);
                     }
                  }
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         VehicleEntity vehicle = AircraftArmamentClient.INSTANCE.operatedVehicle$superbwarfare();
         AircraftHelmetSightClient.Cue var10000;
         if (latest != null) {
            AircraftHelmetSightClient.Cue var6 = latest;
            int $i$a$_takeIf_AircraftHelmetSightClient$tick$cue$1 = 0;
            var10000 = vehicle != null && var6.getVehicle() == vehicle && var6.getWithin() && latestAge <= 2 && mc.screen == null && !mc.isPaused()
               ? var6
               : null;
         } else {
            var10000 = null;
         }

         AircraftHelmetSightClient.Cue cue = var10000;
         int moved = ticksSinceSend++;
         moved = latestAge++;
         if (reporting != null && reporting != vehicle) {
            reporting = null;
            lastSent = null;
         }

         if (vehicle == null) {
            latest = null;
         } else {
            if (cue != null) {
               boolean var23;
               if (lastSent != null) {
                  Vec3 it = lastSent;
                  int $i$a$_let_AircraftHelmetSightClient$tick$moved$1 = 0;
                  var23 = AircraftHelmetSight.angleDegrees(it, cue.getLocal()) > 0.25;
               } else {
                  var23 = true;
               }

               boolean movedx = var23;
               if (ticksSinceSend >= 2L && (movedx || ticksSinceSend >= 6)) {
                  AircraftArmamentClient var24 = AircraftArmamentClient.INSTANCE;
                  JsonObject var20 = new JsonObject();
                  String var16 = "HELMET";
                  AircraftArmamentClient var15 = var24;
                  int $i$a$_apply_AircraftHelmetSightClient$tick$1 = 0;
                  JsonArray var22 = new JsonArray();
                  String var11 = "Direction";
                  int $i$a$_apply_AircraftHelmetSightClient$tick$1$1 = 0;
                  var22.add(cue.getLocal().x);
                  var22.add(cue.getLocal().y);
                  var22.add(cue.getLocal().z);
                  Unit var14 = Unit.INSTANCE;
                  var20.add(var11, (JsonElement)var22);
                  Unit var17 = Unit.INSTANCE;
                  if (var15.request(var16, var20)) {
                     lastSent = cue.getLocal();
                     ticksSinceSend = 0;
                     reporting = vehicle;
                  }
               }
            } else if (reporting == vehicle) {
               AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "HELMET", null, 2, null);
               reporting = null;
               lastSent = null;
               ticksSinceSend = 0;
            }
         }
      }
   }

   @Nullable
   public final AircraftSeekerHud.Search render(
      @NotNull GuiGraphics graphics, @NotNull VehicleEntity vehicle, @Nullable AircraftSeekView seek, float partial, int width, int height
   ) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftHelmetSightClient.Cue cue = this.sample(vehicle, seek, partial);
      latest = cue;
      latestAge = 0;
      if (cue == null) {
         return null;
      } else {
         Minecraft mc = Minecraft.getInstance();
         Camera camera = mc.gameRenderer.getMainCamera();
         Vec3 forward = new Vec3(camera.getLookVector());
         Vec3 up = new Vec3(camera.getUpVector());
         Vec3 var10000 = camera.getPosition().add(forward.scale(100.0));
         Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
         Vec3 centre = VectorToolKt.worldToScreen(var10000);
         if (!(centre.z <= 0.01)) {
            double a = centre.x;
            if (!Double.isInfinite(a) && !Double.isNaN(a)) {
               a = centre.y;
               if (!Double.isInfinite(a) && !Double.isNaN(a)) {
                  a = Math.toRadians(4.0);
                  var10000 = camera.getPosition().add(forward.scale(Math.cos(a) * 100.0)).add(up.scale(Math.sin(a) * 100.0));
                  Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
                  Vec3 edge = VectorToolKt.worldToScreen(var10000);
                  Double previous = Math.hypot(edge.x - centre.x, edge.y - centre.y);
                  double it = previous.doubleValue();
                  int $i$a$_takeIf_AircraftHelmetSightClient$render$radius$1 = 0;
                  Double var35 = !Double.isInfinite(it) && !Double.isNaN(it) ? previous : null;
                  if (var35 != null) {
                     double radius = RangesKt.coerceIn((double)((double)(var35)), (double)((double)(4.0)), (double)((double)(height * 0.25)));
                     int color = cue.getWithin() ? -12779676 : -1331650400;
                     graphics.enableScissor(0, 0, width, height);

                     try {
                        Vec3 previousx = null;

                        for (int i = 0; i < 65; i++) {
                           double angle = i * Math.PI * 2 / 64;
                           Vec3 point = new Vec3(centre.x + Math.cos(angle) * radius, centre.y - Math.sin(angle) * radius, 1.0);
                           if (previousx != null) {
                              int $i$a$_let_AircraftHelmetSightClient$render$1 = 0;
                              AircraftSeekerHud.INSTANCE.line$superbwarfare(graphics, previousx, point, width, height, color);
                           }

                           previousx = point;
                        }

                        graphics.fill((int)centre.x, (int)centre.y, (int)centre.x + 1, (int)centre.y + 1, color);
                        String label = cue.getWithin() ? "HMS" : "HMS LIMIT";
                        graphics.drawCenteredString(mc.font, label, (int)centre.x, (int)(centre.y + radius) + 4, color);
                     } finally {
                        graphics.disableScissor();
                     }

                     return cue.getWithin() ? new AircraftSeekerHud.Search(centre.x, centre.y, radius) : null;
                  }

                  return null;
               }
            }
         }

         return null;
      }
   }

   public final void reset() {
      latest = null;
      latestAge = 1073741823;
      lastSent = null;
      reporting = null;
      ticksSinceSend = 1073741823;
   }

      public static final class Cue {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final Vec3 view;
      @NotNull
      private final Vec3 local;
      private final double offDegrees;
      private final double limit;

      public Cue(@NotNull VehicleEntity vehicle, @NotNull Vec3 view, @NotNull Vec3 local, double offDegrees, double limit) {
         super();
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(view, "view");
         Intrinsics.checkNotNullParameter(local, "local");
         this.vehicle = vehicle;
         this.view = view;
         this.local = local;
         this.offDegrees = offDegrees;
         this.limit = limit;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final Vec3 getView() {
         return this.view;
      }

      @NotNull
      public final Vec3 getLocal() {
         return this.local;
      }

      public final double getOffDegrees() {
         return this.offDegrees;
      }

      public final double getLimit() {
         return this.limit;
      }

      public final boolean getWithin() {
         return this.offDegrees <= this.limit;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      @NotNull
      public final Vec3 component2() {
         return this.view;
      }

      @NotNull
      public final Vec3 component3() {
         return this.local;
      }

      public final double component4() {
         return this.offDegrees;
      }

      public final double component5() {
         return this.limit;
      }

      @NotNull
      public final AircraftHelmetSightClient.Cue copy(@NotNull VehicleEntity vehicle, @NotNull Vec3 view, @NotNull Vec3 local, double offDegrees, double limit) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(view, "view");
         Intrinsics.checkNotNullParameter(local, "local");
         return new AircraftHelmetSightClient.Cue(vehicle, view, local, offDegrees, limit);
      }

      // $VF: synthetic method
      public static AircraftHelmetSightClient.Cue copy$default(
         AircraftHelmetSightClient.Cue var0, VehicleEntity var1, Vec3 var2, Vec3 var3, double var4, double var6, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.view;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.local;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.offDegrees;
         }

         if ((var8 & 16) != 0) {
            var6 = var0.limit;
         }

         return var0.copy(var1, var2, var3, var4, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Cue(vehicle="
            + this.vehicle
            + ", view="
            + this.view
            + ", local="
            + this.local
            + ", offDegrees="
            + this.offDegrees
            + ", limit="
            + this.limit
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + this.view.hashCode();
         result = result * 31 + this.local.hashCode();
         result = result * 31 + Double.hashCode(this.offDegrees);
         return result * 31 + Double.hashCode(this.limit);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftHelmetSightClient.Cue var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.view, var2.view)) {
            return false;
         } else if (!Intrinsics.areEqual(this.local, var2.local)) {
            return false;
         } else {
            return Double.compare(this.offDegrees, var2.offDegrees) != 0 ? false : Double.compare(this.limit, var2.limit) == 0;
         }
      }
   }
}
