package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance;
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionPhase;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera;
import com.atsuishio.superbwarfare.client.camera.TvCameraLook;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Locale;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftTvClient {
   @NotNull
   public static final AircraftTvClient INSTANCE = new AircraftTvClient();
   private static final double EYE_AHEAD = 0.35;
   private static final double MAX_ZOOM = 8.0;
   private static int munitionId = -1;
   @Nullable
   private static VehicleEntity owner;
   @Nullable
   private static Object level;
   private static double yaw;
   private static double pitch;
   private static double zoom = 1.0;
   @Nullable
   private static CameraType previousView;
   private static int missing;
   private static boolean seen;
   @Nullable
   private static Vec3 lastEye;
   @Nullable
   private static Vec3 previousHeading;
   @Nullable
   private static Vec3 currentHeading;

   private AircraftTvClient() {
   }

   @JvmStatic
   public static final boolean active() {
      return munitionId >= 0;
   }

   @JvmStatic
   public static final boolean activeFor(@Nullable VehicleEntity vehicle) {
      return active() && vehicle != null && owner == vehicle;
   }

   @JvmStatic
   @Nullable
   public static final Double magnification() {
      return active() ? zoom : null;
   }

   public final void begin(@NotNull JsonObject json, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(json, "json");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Minecraft mc = Minecraft.getInstance();
      JsonElement var10000 = json.get("TvMunition");
      if (var10000 != null) {
         Vec3 var17 = null;
         Vec3 var14 = null;
         int id = var10000.getAsInt();
         if (!active()) {
            previousView = mc.options.getCameraType();
         }

         label43: {
            munitionId = id;
            owner = vehicle;
            level = mc.level;
            missing = 0;
            seen = false;
            zoom = 1.0;
            VehicleFreeCameraController.clearForSensorView();
            ClientMouseHandler.resetFreeCameraSampling();
            previousHeading = null;
            currentHeading = null;
            Entity munition = mc.level != null ? mc.level.getEntity(id) : null;
            if (munition != null) {
               var14 = munition.position();
               if (var14 != null) {
                  break label43;
               }
            }

            var14 = mc.gameRenderer.getMainCamera().getPosition();
         }

         label38: {
            Vec3 start = var14;
            Vec3 point = AircraftArmamentRegistry.INSTANCE.vector(json.get("TvPoint"));
            if (point != null) {
               Vec3 var15 = point.subtract(start);
               if (var15 != null) {
                  Vec3 var9 = var15;
                  int $i$a$_takeIf_AircraftTvClient$begin$look$1 = 0;
                  Vec3 var16 = var9.lengthSqr() > 1.0 ? var9 : null;
                  if (var16 != null) {
                     var17 = var16.normalize();
                     if (var17 != null) {
                        break label38;
                     }
                  }
               }
            }

            Vector3f it = mc.gameRenderer.getMainCamera().getLookVector();
            int $i$a$_let_AircraftTvClient$begin$look$2 = 0;
            var17 = new Vec3(it.x(), it.y(), it.z());
         }

         Vec3 look = var17;
         yaw = Math.toDegrees(Math.atan2(-look.x, look.z));
         pitch = Math.toDegrees(Math.atan2(-look.y, Math.hypot(look.x, look.z)));
         mc.options.setCameraType(CameraType.FIRST_PERSON);
         FixedWingDynamicCamera.INSTANCE.reset();
      }
   }

   public final void end() {
      if (active()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level == level && (mc.player != null ? mc.player.getVehicle() : null) == owner) {
            AircraftArmamentClient var10000 = AircraftArmamentClient.INSTANCE;
            JsonObject var2 = new JsonObject();
            String var8 = "TV";
            AircraftArmamentClient var7 = var10000;
            int $i$a$_apply_AircraftTvClient$end$1 = 0;
            var2.addProperty("Entity", munitionId);
            var2.addProperty("Release", true);
            Unit var9 = Unit.INSTANCE;
            var7.request(var8, var2);
         }

         munitionId = -1;
         owner = null;
         lastEye = null;
         ClientMouseHandler.resetFreeCameraSampling();
         if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            if (previousView != null) {
               CameraType $this$end_u24lambda_u242 = previousView;
               Options var10 = mc.options;
               int $i$a$_let_AircraftTvClient$end$2 = 0;
               var10.setCameraType($this$end_u24lambda_u242);
            }
         }

         previousView = null;
         FixedWingDynamicCamera.INSTANCE.reset();
      }
   }

   private final Entity munition() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         Entity var4 = var10000.getEntity(munitionId);
         if (var4 != null) {
            Entity var1 = var4;
            int $i$a$_takeIf_AircraftTvClient$munition$1 = 0;
            return !var1.isRemoved() && !ClientProjectileTerrainImpacts.hidden(var1) ? var1 : null;
         }
      }

      return null;
   }

   @JvmStatic
   public static final boolean hidesInView(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return munitionId >= 0 && entity.getId() == munitionId && entity.level() == level;
   }

   @JvmStatic
   @Nullable
   public static final Entity viewedMunition() {
      return active() ? INSTANCE.munition() : null;
   }

   private final Vec3 rawHeading(Entity munition) {
      Vec3 var2 = munition.getDeltaMovement();
      int $i$a$_takeIf_AircraftTvClient$rawHeading$1 = 0;
      Vec3 var10000 = var2.lengthSqr() > 1.0E-4 ? var2 : null;
      if (var10000 != null) {
         var10000 = var10000.normalize();
         if (var10000 != null) {
            return var10000;
         }
      }

      Vec3 var5 = new Vec3(munition.getX() - munition.xo, munition.getY() - munition.yo, munition.getZ() - munition.zo);
      int $i$a$_takeIf_AircraftTvClient$rawHeading$2 = 0;
      Vec3 var8 = var5.lengthSqr() > 1.0E-4 ? var5 : null;
      var10000 = var8 != null ? var8.normalize() : null;
      if (var10000 == null) {
         var10000 = munition.getLookAngle();
         Intrinsics.checkNotNullExpressionValue(var10000, "getLookAngle(...)");
      }

      return var10000;
   }

   private final Vec3 heading(Entity munition) {
      Vec3 var10000 = currentHeading;
      if (currentHeading == null) {
         var10000 = this.rawHeading(munition);
      }

      return var10000;
   }

   private final Vec3 heading(Entity munition, float partial) {
      if (previousHeading == null) {
         return this.heading(munition);
      } else {
         Vec3 from = previousHeading;
         if (currentHeading == null) {
            return from;
         } else {
            Vec3 to = currentHeading;
            Vec3 mixed = from.lerp(to, RangesKt.coerceIn(partial, 0.0, 1.0));
            Vec3 var10000;
            if (mixed.lengthSqr() > 1.0E-6) {
               var10000 = mixed.normalize();
               Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
            } else {
               var10000 = to;
            }

            return var10000;
         }
      }
   }

   @JvmStatic
   public static final void applyMouseDelta(double yawDegrees, double pitchDegrees) {
      if (active() && !Double.isInfinite(yawDegrees) && !Double.isNaN(yawDegrees) && !Double.isInfinite(pitchDegrees) && !Double.isNaN(pitchDegrees)) {
         TvCameraLook.Angles next = TvCameraLook.INSTANCE.turn(yaw, pitch, yawDegrees, pitchDegrees, zoom);
         yaw = next.getYaw();
         pitch = next.getPitch();
         Entity var10000 = INSTANCE.munition();
         if (var10000 != null) {
            Entity var6 = var10000;
            AircraftTvClient var7 = INSTANCE;
            int $i$a$_let_AircraftTvClient$applyMouseDelta$1 = 0;
            var7.clampToGimbal(var6);
         }
      }
   }

   @NotNull
   public final Vec3 line() {
      double p = Math.toRadians(pitch);
      double y = Math.toRadians(yaw);
      return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
   }

   private final void clampToGimbal(Entity munition) {
      Vec3 los = this.line();
      Vec3 clamped = AircraftTvGuidance.clampToSeekerBox$default(this.heading(munition), los, 0.0, 4, null);
      if (!(clamped.distanceToSqr(los) < 1.0E-12)) {
         yaw = Math.toDegrees(Math.atan2(-clamped.x, clamped.z));
         pitch = Math.toDegrees(Math.atan2(-clamped.y, Math.hypot(clamped.x, clamped.z)));
      }
   }

   private final Vec3 safeEyePosition(Entity munition, float partial) {
      Level level = munition.level();
      Vec3 base = munition.getPosition(partial).add(0.0, munition.getBbHeight() * 0.5, 0.0);
      Vec3 dir = this.heading(munition, partial);
      TvCameraCollision var10000 = TvCameraCollision.INSTANCE;
      Intrinsics.checkNotNull(base);
      return var10000.resolveEye(base, dir, 0.35, (_a0, _a1) -> AircraftTvClient.safeEyePosition$lambda$7(level, munition, _a0, _a1), _a0 -> AircraftTvClient.safeEyePosition$lambda$8(level, _a0));
   }

   @JvmStatic
   @Nullable
   public static final Vec3 cameraPosition(@NotNull VehicleEntity vehicle, float partial) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!activeFor(vehicle)) {
         return null;
      } else {
         Entity var10000 = INSTANCE.munition();
         if (var10000 == null) {
            return lastEye;
         } else {
            Entity munition = var10000;
            Vec3 eye = INSTANCE.safeEyePosition(munition, partial);
            lastEye = eye;
            return eye;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec2 cameraRotation(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return activeFor(vehicle) ? new Vec2((float)yaw, (float)pitch) : null;
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && active()) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         VehicleEntity vehicle = owner;
         if (player != null
            && vehicle != null
            && mc.level == level
            && player.getVehicle() == vehicle
            && !vehicle.isRemoved()
            && !vehicle.isWreck()
            && player.isAlive()) {
            Entity munition = this.munition();
            if (munition == null) {
               TvLink var25 = TvLink.INSTANCE;
               boolean var10001 = seen;
               missing++;
               if (var25.lost(var10001, missing)) {
                  this.end();
               }
            } else {
               missing = 0;
               seen = true;
               Vec3 var10000 = currentHeading;
               if (currentHeading == null) {
                  var10000 = this.rawHeading(munition);
               }

               previousHeading = var10000;
               currentHeading = this.rawHeading(munition);
               this.clampToGimbal(munition);
               if (!mc.isPaused()) {
                  Vec3 eye = this.safeEyePosition(munition, 1.0F);
                  Vec3 los = this.line();
                  AircraftArmamentClient var24 = AircraftArmamentClient.INSTANCE;
                  JsonObject var8 = new JsonObject();
                  String var18 = "TV";
                  AircraftArmamentClient var17 = var24;
                  int $i$a$_apply_AircraftTvClient$tick$1 = 0;
                  var8.addProperty("Entity", munitionId);
                  JsonArray var11 = new JsonArray();
                  String var13 = "Origin";
                  int $i$a$_apply_AircraftTvClient$tick$1$1 = 0;
                  var11.add(eye.x);
                  var11.add(eye.y);
                  var11.add(eye.z);
                  Unit var16 = Unit.INSTANCE;
                  var8.add(var13, (JsonElement)var11);
                  var11 = new JsonArray();
                  var13 = "Direction";
                  $i$a$_apply_AircraftTvClient$tick$1$1 = 0;
                  var11.add(los.x);
                  var11.add(los.y);
                  var11.add(los.z);
                  var16 = Unit.INSTANCE;
                  var8.add(var13, (JsonElement)var11);
                  Unit var19 = Unit.INSTANCE;
                  var17.request(var18, var8);
               }
            }
         } else {
            this.end();
         }
      }
   }

   public final boolean scroll(double delta) {
      if (!active()) {
         return false;
      } else {
         zoom = RangesKt.coerceIn(zoom * Math.pow(1.25, delta), 1.0, 8.0);
         return true;
      }
   }

   @SubscribeEvent
   public static void __sub_hand_2(@NotNull RenderHandEvent event) {
      INSTANCE.hand(event);
   }

   public final void hand(@NotNull RenderHandEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void __sub_overlays_3(@NotNull Pre event) {
      INSTANCE.overlays(event);
   }

   public final void overlays(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active()) {
         ResourceLocation id = event.getOverlay().id();
         if (Intrinsics.areEqual(id, VanillaGuiOverlay.CROSSHAIR.id())
            || Intrinsics.areEqual(id.getNamespace(), "superbwarfare") && !Intrinsics.areEqual(id.getPath(), "aircraft_armament")) {
            event.setCanceled(true);
         }
      }
   }

   public final void renderHud(@NotNull GuiGraphics graphics, int width, int height) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      if (active()) {
         com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.drawTvFrame(graphics, width, height, 0.0F, 0.0F);
         Minecraft mc = Minecraft.getInstance();
         int color = -1513240;
         int cx = width / 2;
         int cy = height / 2;
         graphics.fill(cx - 22, cy, cx - 6, cy + 1, color);
         graphics.fill(cx + 7, cy, cx + 23, cy + 1, color);
         graphics.fill(cx, cy - 22, cx + 1, cy - 6, color);
         graphics.fill(cx, cy + 7, cx + 1, cy + 23, color);
         graphics.fill(cx - 40, cy - 30, cx - 30, cy - 29, color);
         graphics.fill(cx + 31, cy - 30, cx + 41, cy - 29, color);
         graphics.fill(cx - 40, cy + 30, cx - 30, cy + 31, color);
         graphics.fill(cx + 31, cy + 30, cx + 41, cy + 31, color);
         Entity munition = this.munition();
         String var10000;
         if (munition == null) {
            var10000 = "LINK LOST";
         } else {
            Locale it = Locale.ROOT;
            String var11 = "%.1fx";
            Object[] range = new Object[]{zoom};
            var10000 = String.format(it, var11, Arrays.copyOf(range, range.length));
            Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
            var10000 = "TV  " + var10000;
         }

         String status = var10000;
         graphics.drawCenteredString(mc.font, status, cx, 24, color);
         graphics.drawCenteredString(
            mc.font,
            "Mouse: look / guide  |  Scroll: zoom  |  [" + AircraftArmamentKeys.POD.getTranslatedKeyMessage().getString() + "] Leave (retain lock)",
            cx,
            36,
            color
         );
         if (munition != null) {
            net.minecraft.world.phys.Vec3 var29 = null;
            Vec3 var10001;
            label32: {
               int $i$a$_let_AircraftTvClient$renderHud$1 = 0;
               var29 = munition.position();
               if (mc.player != null) {
                  var10001 = mc.player.position();
                  if (var10001 != null) {
                     break label32;
                  }
               }

               var10001 = munition.position();
            }

            double range = var29.distanceTo(var10001);
            double speed = munition.getDeltaMovement().length() * 20.0 * 3.6;
            Font var31 = mc.font;
            Locale var16 = Locale.ROOT;
            String var17 = "%.0f km/h";
            Object[] var18 = new Object[]{speed};
            String var10002 = String.format(var16, var17, Arrays.copyOf(var18, var18.length));
            Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
            graphics.drawString(var31, var10002, cx - 120, cy + 50, color);
            Font var32 = mc.font;
            var16 = Locale.ROOT;
            var17 = "%.0f m from you";
            var18 = new Object[]{range};
            var10002 = String.format(var16, var17, Arrays.copyOf(var18, var18.length));
            Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
            graphics.drawString(var32, var10002, cx + 60, cy + 50, color);
            if (munition instanceof WireGuideMissileEntity && ((WireGuideMissileEntity)munition).hasPhysicalTvFlight()) {
               String phase = switch (((WireGuideMissileEntity)munition).guidedPropulsionPhase()) {
                  case EJECTION -> "RELEASE";
                  case THRUST -> "MOTOR";
                  default -> "GLIDE";
               };
               Font var33 = mc.font;
               Locale var25 = Locale.ROOT;
               String var27 = "%s  |  Fuel %.1f kg";
               Object[] var20 = new Object[]{phase, ((WireGuideMissileEntity)munition).tvFuelRemainingKg()};
               var10002 = String.format(var25, var27, Arrays.copyOf(var20, var20.length));
               Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
               graphics.drawCenteredString(var33, var10002, cx, cy + 66, color);
            }
         }
      }
   }

   private static final Double safeEyePosition$lambda$7(Level $level, Entity $munition, Vec3 start, Vec3 end) {
      Intrinsics.checkNotNullParameter($munition, "$munition");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      BlockHitResult hit = $level.clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, $munition));
      return hit.getType() != Type.MISS ? hit.getLocation().distanceTo(start) : null;
   }

   private static final boolean safeEyePosition$lambda$8(Level $level, Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      BlockPos pos = BlockPos.containing(point.x, point.y, point.z);
      VoxelShape shape = $level.getBlockState(pos).getCollisionShape((BlockGetter)$level, pos);
      return !shape.isEmpty() && shape.bounds().move(pos).inflate(0.05).contains(point);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[GuidedPropulsionPhase.values().length];

         try {
            var0[GuidedPropulsionPhase.EJECTION.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[GuidedPropulsionPhase.THRUST.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
