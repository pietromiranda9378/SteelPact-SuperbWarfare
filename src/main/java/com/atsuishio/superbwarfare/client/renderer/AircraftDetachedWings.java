package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.client.particle.AircraftCombatParticles;
import com.atsuishio.superbwarfare.compat.voxy.ClientDebrisTerrain;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftDetachedWings {
   @NotNull
   public static final AircraftDetachedWings INSTANCE = new AircraftDetachedWings();
   @NotNull
   private static final LinkedHashMap<AircraftDetachedWings.Key, AircraftDetachedWings.Part> pieces = new LinkedHashMap<>();
   @NotNull
   private static final LinkedHashMap<AircraftDetachedWings.Key, Long> observed = new LinkedHashMap<>();
   @Nullable
   private static Object world;
   private static long clock;
   private static long lastRenderDiagnostic = Long.MIN_VALUE;
   @NotNull
   private static final Random random = new Random();
   private static final double SIBLING_OVERLAP = 0.1;
   private static final double SAMPLE_PROBE = 1.25;
   private static final int SECTION_SIDES = 32;
   private static final int TURRET_SIDE = -1;
   private static final long TURRET_CAPTURE_WINDOW = 40L;
   private static final double TURRET_GRAVITY = 0.04;
   private static final double TURRET_DRAG = 0.98;
   @NotNull
   private static final AircraftDebrisMotion.Surface surface = AircraftDetachedWings::surface$lambda$5;

   private AircraftDetachedWings() {
   }

   @JvmStatic
   public static final void clear() {
      pieces.clear();
      observed.clear();
      world = Minecraft.getInstance().level;
      clock = 0L;
      lastRenderDiagnostic = Long.MIN_VALUE;
      ClientDebrisTerrain.INSTANCE.clear();
   }

   private final void syncWorld() {
      if (world != Minecraft.getInstance().level) {
         clear();
      }
   }

   @JvmStatic
   public static final boolean needsCapture(@NotNull VehicleEntity vehicle, int side) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      INSTANCE.syncWorld();
      if (side >= 32) {
         Map var3 = observed;
         UUID var6 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var6, "getUUID(...)");
         return !var3.containsKey(new AircraftDetachedWings.Key(var6, side, 0L));
      } else if (side >= 4) {
         if (vehicle.getAircraftWreckImpactTime() >= 0L && vehicle.level().getGameTime() - vehicle.getAircraftWreckImpactTime() < 200L) {
            AircraftDetachedWings var4 = INSTANCE;
            UUID var10001 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            if (!var4.hasCapturedFuselage(var10001, side, vehicle.getAircraftWreckImpactTime())) {
               return true;
            }
         }

         return false;
      } else {
         if (vehicle.getAircraftWreckStart() >= 0L && vehicle.getAircraftWreckWings() >= 0 && (AircraftWreckBreakup.mask(vehicle) & side) != 0) {
            Map var2 = observed;
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            if (!var2.containsKey(new AircraftDetachedWings.Key(var10002, side, vehicle.getAircraftWreckStart()))) {
               return true;
            }
         }

         return false;
      }
   }

   private final boolean hasCapturedFuselage(UUID id, int side, long impactTime) {
      Set var10000 = observed.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
      var $this$any$iv = var10000;
      int $i$f$any = 0;
      boolean var21;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var21 = false;
      } else {
         Iterator var7 = $this$any$iv.iterator();

         while (true) {
            if (!var7.hasNext()) {
               var21 = false;
               break;
            }

            label81: {
               Object element$iv = var7.next();
               AircraftDetachedWings.Key it = (AircraftDetachedWings.Key)element$iv;
               int $i$a$_any_AircraftDetachedWings$hasCapturedFuselage$1 = 0;
               if (Intrinsics.areEqual(it.getId(), id) && it.getSide() == side) {
                  long var11 = it.getStarted();
                  if (0L <= var11 ? var11 <= impactTime : false) {
                     var20 = true;
                     break label81;
                  }
               }

               var20 = false;
            }

            if (var20) {
               var21 = true;
               break;
            }
         }
      }

      if (!var21) {
         var10000 = pieces.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
         $this$any$iv = var10000;
         $i$f$any = 0;
         boolean var24;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var24 = false;
         } else {
            Iterator var15 = $this$any$iv.iterator();

            while (true) {
               if (!var15.hasNext()) {
                  var24 = false;
                  break;
               }

               label63: {
                  Object element$iv = var15.next();
                  AircraftDetachedWings.Key it = (AircraftDetachedWings.Key)element$iv;
                  int $i$a$_any_AircraftDetachedWings$hasCapturedFuselage$2 = 0;
                  if (Intrinsics.areEqual(it.getId(), id) && it.getSide() == side) {
                     long var19 = it.getStarted();
                     if (0L <= var19 ? var19 <= impactTime : false) {
                        var23 = true;
                        break label63;
                     }
                  }

                  var23 = false;
               }

               if (var23) {
                  var24 = true;
                  break;
               }
            }
         }

         if (!var24) {
            return false;
         }
      }

      return true;
   }

   @JvmStatic
   public static final boolean needsTurretCapture(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      INSTANCE.syncWorld();
      if (vehicle.isWreck() && vehicle.getSympatheticDetonated() && vehicle.getAircraftWreckStart() >= 0L) {
         long var1 = vehicle.level().getGameTime() - vehicle.getAircraftWreckStart();
         if (-20L <= var1 ? var1 < 41L : false) {
            Map var3 = observed;
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            if (!var3.containsKey(new AircraftDetachedWings.Key(var10002, -1, vehicle.getAircraftWreckStart()))) {
               return true;
            }
         }
      }

      return false;
   }

   @JvmStatic
   public static final void launchTurret(
      @NotNull VehicleEntity vehicle,
      @NotNull Vec3 center,
      @NotNull Quaternionf orientation,
      @NotNull Vec3 halfExtents,
      @NotNull AircraftDetachedWings.Visual visual
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(orientation, "orientation");
      Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
      Intrinsics.checkNotNullParameter(visual, "visual");
      if (needsTurretCapture(vehicle)) {
         UUID var10002 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         AircraftDetachedWings.Key key = new AircraftDetachedWings.Key(var10002, -1, vehicle.getAircraftWreckStart());
         observed.put(key, clock);
         if (observed.size() > 512) {
            LinkedHashMap var10000 = observed;
            Set var10001 = observed.keySet();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
            var10000.remove(CollectionsKt.first(var10001));
         }

         if (pieces.size() >= 64) {
            LinkedHashMap var21 = pieces;
            Set var24 = pieces.keySet();
            Intrinsics.checkNotNullExpressionValue(var24, "<get-keys>(...)");
            var21.remove(CollectionsKt.first(var24));
         }

         Vec3 spin;
         boolean var22;
         label70: {
            spin = new Vec3(vehicle.getAircraftWreckMotionX(), vehicle.getAircraftWreckMotionY(), vehicle.getAircraftWreckMotionZ());
            int $i$a$_takeIf_AircraftDetachedWings$launchTurret$launch$1 = 0;
            double groundLife = spin.x;
            if (!Double.isInfinite(groundLife) && !Double.isNaN(groundLife)) {
               groundLife = spin.y;
               if (!Double.isInfinite(groundLife) && !Double.isNaN(groundLife)) {
                  groundLife = spin.z;
                  if (!Double.isInfinite(groundLife) && !Double.isNaN(groundLife) && spin.lengthSqr() < 10000.0) {
                     var22 = true;
                     break label70;
                  }
               }
            }

            var22 = false;
         }

         Vec3 var23 = var22 ? spin : null;
         if ((var22 ? spin : null) == null) {
            var23 = new Vec3(0.0, 0.6, 0.0);
         }

         Vec3 launch = var23;
         Random seeded = new Random(vehicle.getUUID().getLeastSignificantBits());
         spin = new Vec3(0.015 + seeded.nextDouble() * 0.03, seeded.nextDouble() * 0.04 - 0.02, seeded.nextDouble() * 0.03 - 0.015);
         Integer var18 = vehicle.computed().getDestroyInfo().getWreckLifetimeTicks();
         int it = var18.intValue();
         int $i$a$_takeIf_AircraftDetachedWings$launchTurret$hullLife$1 = 0;
         int hullLife = (it > 0 ? var18 : null) != null ? it > 0 ? var18 : null : 400;
         int elapsed = (int)RangesKt.coerceAtLeast(vehicle.level().getGameTime() - vehicle.getAircraftWreckStart(), 0L);
         int groundLife = RangesKt.coerceIn(hullLife - elapsed, 100, 6000);
         AircraftDebrisMotion var25 = new AircraftDebrisMotion(
            center,
            launch,
            orientation,
            spin,
            seeded.nextDouble() * Math.PI * 2,
            0.04,
            0,
            halfExtents,
            WreckDebrisPhysics.Rest.FUSELAGE,
            0.55,
            0.98,
            groundLife,
            groundLife + 400
         );
         double var10004 = RangesKt.coerceIn(halfExtents.length(), 0.25, 48.0);
         UUID var10006 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10006, "getUUID(...)");
         AircraftDetachedWings.Part part = new AircraftDetachedWings.Part(var25, visual, var10004, halfExtents, var10006, false);
         AircraftDebrisMotion.placeOn$default(part.getMotion(), surface, 0, 2, null);
         pieces.put(key, part);
      }
   }

   private final BlockHitResult clip(Vec3 start, Vec3 end) {
      BlockHitResult var3 = ClientDebrisTerrain.INSTANCE.clip(new ClipContext(start, end, Block.COLLIDER, Fluid.ANY, (Entity)Minecraft.getInstance().player));
      int $i$a$_takeUnless_AircraftDetachedWings$clip$1 = 0;
      return var3.getType() != Type.MISS ? var3 : null;
   }

   @JvmStatic
   public static final void capture(
      @NotNull VehicleEntity vehicle,
      int side,
      @NotNull Vec3 center,
      @NotNull Quaternionf orientation,
      @NotNull Vec3 halfExtents,
      @NotNull AircraftDetachedWings.Visual visual
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(orientation, "orientation");
      Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
      Intrinsics.checkNotNullParameter(visual, "visual");
      if (needsCapture(vehicle, side)) {
         boolean fuselage = 4 <= side ? side < 32 : false;
         UUID var10002 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         AircraftDetachedWings.Key key = new AircraftDetachedWings.Key(
            var10002, side, side >= 32 ? 0L : (fuselage ? vehicle.getAircraftWreckImpactTime() : vehicle.getAircraftWreckStart())
         );
         observed.put(key, clock);
         if (observed.size() > 512) {
            LinkedHashMap var10000 = observed;
            Set var10001 = observed.keySet();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
            var10000.remove(CollectionsKt.first(var10001));
         }

         if (pieces.size() >= 64) {
            LinkedHashMap var38 = pieces;
            Set var46 = pieces.keySet();
            Intrinsics.checkNotNullExpressionValue(var46, "<get-keys>(...)");
            var38.remove(CollectionsKt.first(var46));
         }

         Vec3 var10;
         boolean var39;
         label117: {
            var10 = new Vec3(vehicle.getAircraftWreckMotionX(), vehicle.getAircraftWreckMotionY(), vehicle.getAircraftWreckMotionZ());
            int $i$a$_takeIf_AircraftDetachedWings$capture$stored$1 = 0;
            double elapsed = var10.x;
            if (!Double.isInfinite(elapsed) && !Double.isNaN(elapsed)) {
               elapsed = var10.y;
               if (!Double.isInfinite(elapsed) && !Double.isNaN(elapsed)) {
                  elapsed = var10.z;
                  if (!Double.isInfinite(elapsed) && !Double.isNaN(elapsed) && var10.lengthSqr() < 10000.0) {
                     var39 = true;
                     break label117;
                  }
               }
            }

            var39 = false;
         }

         Vec3 var40 = var39 ? var10 : null;
         if ((var39 ? var10 : null) == null) {
            var40 = vehicle.getDeltaMovement();
         }

         Vec3 stored;
         label96: {
            stored = var40;
            VehicleFlightStrategy var29 = vehicle.resolveVehicleFlightStrategy();
            FixedWingFlightStrategy friction = var29 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var29 : null;
            if (friction != null) {
               FixedWingHandlingProfile var30 = friction.getHandling();
               if (var30 != null) {
                  var41 = RangesKt.coerceAtLeast(var30.getGravityMps2() / 400.0, 0.024516625);
                  break label96;
               }
            }

            var41 = 0.024516625;
         }

         double gravity = var41;
         double friction = fuselage ? 0.55 : 0.65;
         long elapsed = vehicle.getAircraftWreckImpactTime() >= 0L
            ? RangesKt.coerceAtLeast(vehicle.level().getGameTime() - vehicle.getAircraftWreckImpactTime(), 0L)
            : 0L;
         WreckDebrisPhysics var42 = WreckDebrisPhysics.INSTANCE;
         Intrinsics.checkNotNull(stored);
         Vec3 inherited = var42.lateCaptureVelocity(stored, elapsed, friction, gravity);
         Vec3 it = center.subtract(vehicle.getBoundingBox().getCenter());
         int $i$a$_let_AircraftDetachedWings$capture$away$1 = 0;
         Vec3 away = new Vec3(it.x, it.y * 0.3, it.z);
         Vec3 outward = away.lengthSqr() > 1.0E-6 ? away.normalize() : new Vec3(random.nextDouble() - 0.5, 0.0, random.nextDouble() - 0.5).normalize();
         Vector3d rawForward = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0));
         Vec3 var43;
         if (rawForward.lengthSquared() > 1.0E-6) {
            var43 = new Vec3(rawForward.x, rawForward.y, rawForward.z);
         } else {
            Vector3f itx = vehicle.getForwardDirection();
            int $i$a$_let_AircraftDetachedWings$capture$forward$1 = 0;
            var43 = new Vec3(itx.x, itx.y, itx.z);
         }

         Vec3 forward = var43;
         Vec3 rawImpulse = outward.scale(0.1 * (0.7 + random.nextDouble() * 0.6));
         WreckDebrisPhysics var44 = WreckDebrisPhysics.INSTANCE;
         Intrinsics.checkNotNull(rawImpulse);
         Vec3 impulse = var44.rearSectionImpulse(side, rawImpulse, inherited, forward);
         Vec3 motion = inherited.add(impulse).add(0.0, 0.02 + random.nextDouble() * 0.02, 0.0);
         Vec3 spin = new Vec3(
            random.nextDouble() * 0.06 - 0.03, random.nextDouble() * 0.04 - 0.02, (side == 1 ? -1 : 1) * (0.025 + random.nextDouble() * 0.045)
         );
         double radius = RangesKt.coerceIn(halfExtents.length(), 0.25, 48.0);
         Intrinsics.checkNotNull(motion);
         AircraftDebrisMotion var47 = new AircraftDebrisMotion(
            center,
            motion,
            orientation,
            spin,
            random.nextDouble() * Math.PI * 2,
            gravity,
            0,
            halfExtents,
            fuselage ? WreckDebrisPhysics.Rest.FUSELAGE : WreckDebrisPhysics.Rest.WING,
            friction,
            0.0,
            0,
            0,
            7168,
            null
         );
         UUID var10006 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10006, "getUUID(...)");
         AircraftDetachedWings.Part part = new AircraftDetachedWings.Part(var47, visual, radius, halfExtents, var10006, fuselage);
         AircraftDebrisMotion.placeOn$default(part.getMotion(), surface, 0, 2, null);
         pieces.put(key, part);
         if (EliteDiagnostics.isClientEnabled()) {
            long var45 = vehicle.level().getGameTime();
            Object[] var27 = new Object[]{
               "vehicle",
               vehicle.getUUID(),
               "part",
               side,
               "wreck_speed",
               stored.length(),
               "initial_speed",
               motion.length(),
               "elapsed",
               elapsed,
               "half_x",
               halfExtents.x,
               "half_y",
               halfExtents.y,
               "half_z",
               halfExtents.z
            };
            EliteDiagnostics.recordClient(var45, "aircraft_debris", "CAPTURE", var27);
         }
      }
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.syncWorld();
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel level = mc.level;
            if (!mc.isPaused()) {
               int terrain = clock++;
               ClientDebrisTerrain terrainx = ClientDebrisTerrain.INSTANCE;
               terrainx.tick();
               int emissions = 0;
               int scrapes = 0;
               Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
               boolean diagnostics = EliteDiagnostics.isClientEnabled();
               pieces.entrySet().removeIf(AircraftDetachedWings::tick$lambda$10);

               for (Entry owners : pieces.entrySet()) {
                  AircraftDetachedWings.Key key = (AircraftDetachedWings.Key)owners.getKey();
                  AircraftDetachedWings.Part part = (AircraftDetachedWings.Part)owners.getValue();
                  AircraftDebrisMotion motion = part.getMotion();
                  if (!motion.getGrounded()) {
                     terrainx.prefetch(motion.getPosition());
                     Vec3 var10001 = motion.getPosition().add(motion.getVelocity().scale(12.0)).add(0.0, -2.0, 0.0);
                     Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                     terrainx.prefetch(var10001);
                  }

                  motion.tick(AircraftDetachedWings::tick$lambda$12, surface);
                  if (diagnostics && clock % 4L == 0L) {
                     long var10000 = level.getGameTime();
                     Object[] it = new Object[]{
                        "vehicle",
                        key.getId(),
                        "part",
                        key.getSide(),
                        "age",
                        motion.getAge(),
                        "x",
                        motion.getPosition().x,
                        "y",
                        motion.getPosition().y,
                        "z",
                        motion.getPosition().z,
                        "vx",
                        motion.getVelocity().x,
                        "vy",
                        motion.getVelocity().y,
                        "vz",
                        motion.getVelocity().z,
                        "grounded",
                        motion.getGrounded(),
                        "impacted",
                        motion.getImpacted(),
                        "bounces",
                        motion.getBounces(),
                        "slide",
                        motion.getSlideDistance(),
                        "penetration",
                        motion.getMaxPenetration(),
                        "pinned",
                        motion.getPinnedTicks()
                     };
                     EliteDiagnostics.recordClient(var10000, "aircraft_debris", "STEP", it);
                  }

                  if (diagnostics && !part.getReported() && motion.getRestAge() >= 0) {
                     part.setReported(true);
                     int up = WreckDebrisPhysics.INSTANCE.verticalAxis(motion.getOrientation(), new Vec3(0.0, 1.0, 0.0));
                     long var101 = level.getGameTime();
                     Object[] var15 = new Object[]{
                        "vehicle",
                        key.getId(),
                        "part",
                        key.getSide(),
                        "rest_age",
                        motion.getRestAge(),
                        "slide",
                        motion.getSlideDistance(),
                        "penetration",
                        motion.getMaxPenetration(),
                        "pinned",
                        motion.getPinnedTicks(),
                        "up_axis",
                        up,
                        "fuselage",
                        part.getFuselage()
                     };
                     EliteDiagnostics.recordClient(var101, "aircraft_debris", "REST", var15);
                  }

                  Vec3 scrape = motion.getScrapePoint();
                  if (scrape != null
                     && motion.getGrounded()
                     && scrapes < 72
                     && motion.getVelocity().horizontalDistance() > 0.02
                     && scrape.distanceToSqr(camera) < 1048576.0) {
                     scrapes += AircraftCombatParticles.INSTANCE
                        .scrape(motion.getPreviousScrapePoint(), scrape, motion.getVelocity(), motion.getScrapeRadius(), Math.min(8, 72 - scrapes), clock);
                  }

                  if (emissions < 62 && motion.getPosition().distanceToSqr(camera) < 2.6843545E8F) {
                     float fire = WreckDebrisPhysics.INSTANCE.flameStrength(motion.getGroundedTicks(), key.getId().hashCode());
                     Vector3f up = motion.getOrientation().conjugate(new Quaternionf()).transform(new Vector3f(0.0F, 1.0F, 0.0F));
                     Vec3 extents = part.getHalfExtents();
                     Vec3 direction = new Vec3(up.x, up.y, up.z);
                     double reach = Math.min(
                        Math.abs(direction.x) > 1.0E-6 ? extents.x / Math.abs(direction.x) : Double.POSITIVE_INFINITY,
                        Math.min(
                           Math.abs(direction.y) > 1.0E-6 ? extents.y / Math.abs(direction.y) : Double.POSITIVE_INFINITY,
                           Math.abs(direction.z) > 1.0E-6 ? extents.z / Math.abs(direction.z) : Double.POSITIVE_INFINITY
                        )
                     );
                     Vec3 exposed = motion.getPosition().add(0.0, RangesKt.coerceAtLeast(reach, 0.0) + 0.08, 0.0);
                     int lod = key.getSide() == -1 ? AircraftWreckFire.smokeLod(motion.getPosition().distanceToSqr(camera)) : 1;
                     if (clock % (3L * lod) == 0L && fire > 0.0F) {
                        AircraftCombatParticles var102 = AircraftCombatParticles.INSTANCE;
                        Intrinsics.checkNotNull(exposed);
                        var102.wreckFlame(exposed, fire);
                        emissions++;
                     }

                     if (clock % (2L * lod) == 0L) {
                        AircraftCombatParticles var103 = AircraftCombatParticles.INSTANCE;
                        Vec3 var118 = exposed.add(0.0, 0.12, 0.0);
                        Intrinsics.checkNotNullExpressionValue(var118, "add(...)");
                        var103.wreckSmoke(var118, (motion.getGrounded() ? 1.5F : 2.2F) * AircraftWreckFire.smokeLodScale(lod));
                        emissions++;
                     }
                  }
               }

               Collection var104 = pieces.values();
               Intrinsics.checkNotNullExpressionValue(var104, "<get-values>(...)");
               Iterable $this$filter$iv = var104;
               int $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : $this$filter$iv) {
                  AircraftDetachedWings.Part it = (AircraftDetachedWings.Part)element$iv$iv;
                  int $i$a$_filter_AircraftDetachedWings$tick$fragments$1 = 0;
                  if (it.getFuselage()) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               List fragments = (List)destination$iv$iv;
               Map var105;
               if (fragments.isEmpty()) {
                  var105 = MapsKt.emptyMap();
               } else {
                  Iterable $this$map$iv = fragments;
                  int $i$f$map = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                  int $i$f$mapTo = 0;

                  for (Object item$iv$iv : $this$map$iv) {
                     AircraftDetachedWings.Part var79 = (AircraftDetachedWings.Part)item$iv$iv;
                     int $i$a$_map_AircraftDetachedWings$tick$owners$ids$1 = 0;
                     destination$iv$ivx.add(var79.getOwner());
                  }

                  Set ids = CollectionsKt.toSet((Iterable & List)destination$iv$ivx);
                  Iterable var106 = level.entitiesForRendering();
                  Intrinsics.checkNotNullExpressionValue(var106, "entitiesForRendering(...)");
                  Iterable $this$filterIsInstance$iv = var106;
                  $i$f$filterTo = 0;
                  var destination$iv$ivxx = new ArrayList();
                  int $i$f$filterIsInstanceTo = 0;

                  for (Object element$iv$ivx : $this$filterIsInstance$iv) {
                     if (element$iv$ivx instanceof VehicleEntity) {
                        destination$iv$ivxx.add(element$iv$ivx);
                     }
                  }

                  $this$filterIsInstance$iv = (Iterable & List)destination$iv$ivxx;
                  $i$f$filterTo = 0;
                  var destination$iv$ivxxx = new ArrayList();
                  $i$f$filterIsInstanceTo = 0;

                  for (Object element$iv$ivxx : $this$filterIsInstance$iv) {
                     VehicleEntity it = (VehicleEntity)element$iv$ivxx;
                     int $i$a$_filter_AircraftDetachedWings$tick$owners$nativeVal$1 = 0;
                     if (ids.contains(it.getUUID())) {
                        destination$iv$ivxxx.add(element$iv$ivxx);
                     }
                  }

                  $this$filterIsInstance$iv = (Iterable & List)destination$iv$ivxxx;
                  $i$f$filterTo = 0;
                  int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$filterIsInstance$iv, 10)), 16);
                  Map destination$iv$ivxxxx = new LinkedHashMap(capacity$iv);
                  int $i$f$associateByTo = 0;

                  for (Object element$iv$ivxxx : $this$filterIsInstance$iv) {
                     VehicleEntity var92 = (VehicleEntity)element$iv$ivxxx;
                     int $i$a$_associateBy_AircraftDetachedWings$tick$owners$nativeVal$2 = 0;
                     destination$iv$ivxxxx.put(var92.getUUID(), element$iv$ivxxx);
                  }

                  Map nativeVal = destination$iv$ivxxxx;
                  $this$filterIsInstance$iv = ids;
                  $i$f$filterTo = 0;
                  LinkedHashMap result$iv = new LinkedHashMap(
                     RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$filterIsInstance$iv, 10)), 16)
                  );
                  $i$f$filterIsInstanceTo = 0;

                  for (Object element$iv$ivxxx : $this$filterIsInstance$iv) {
                     Map var107 = result$iv;
                     UUID var88 = (UUID)element$iv$ivxxx;
                     Map var25 = var107;
                     int $i$a$_associateWith_AircraftDetachedWings$tick$owners$1 = 0;
                     VehicleEntity var108 = (VehicleEntity)nativeVal.get(var88);
                     if (var108 == null) {
                        var108 = FarVehicleCopies.INSTANCE.find(var88);
                     }

                     VehicleEntity var27 = var108;
                     var25.put(element$iv$ivxxx, var27);
                  }

                  var105 = result$iv;
               }

               Map owners = var105;
               HashSet separated = new HashSet();
               byte var37 = 4;

               for (int var45 = 0; var45 < var37; var45++) {
                  int $i$a$_repeat_AircraftDetachedWings$tick$3 = 0;
                  int i = 0;

                  for (int var71 = fragments.size(); i < var71; i++) {
                     var104 = (Collection)fragments.get(i);
                     Intrinsics.checkNotNullExpressionValue(var104, "get(...)");
                     AircraftDetachedWings.Part a = (AircraftDetachedWings.Part)var104;

                     for (int j = 0; j < i; j++) {
                        var104 = (Collection)fragments.get(j);
                        Intrinsics.checkNotNullExpressionValue(var104, "get(...)");
                        AircraftDetachedWings.Part b = (AircraftDetachedWings.Part)var104;
                        if (Intrinsics.areEqual(a.getOwner(), b.getOwner())) {
                           Vec3 var111 = AircraftDebrisContact.INSTANCE
                              .separation(
                                 a.getMotion().getPosition(),
                                 a.getMotion().getOrientation(),
                                 a.getHalfExtents(),
                                 b.getMotion().getPosition(),
                                 b.getMotion().getOrientation(),
                                 b.getHalfExtents(),
                                 0.1
                              );
                           if (var111 != null) {
                              Vec3 correction = var111;
                              Vec3 normal = correction.normalize();
                              Vec3 va = a.getMotion().getVelocity();
                              Vec3 vb = b.getMotion().getVelocity();
                              Vec3 var10002 = correction.scale(0.5);
                              Intrinsics.checkNotNullExpressionValue(var10002, "scale(...)");
                              Intrinsics.checkNotNull(normal);
                              tick$push(separated, a, var10002, normal, vb, 0.5);
                              var10002 = correction.scale(-0.5);
                              Intrinsics.checkNotNullExpressionValue(var10002, "scale(...)");
                              Vec3 var10003 = normal.scale(-1.0);
                              Intrinsics.checkNotNullExpressionValue(var10003, "scale(...)");
                              tick$push(separated, b, var10002, var10003, va, 0.5);
                           }
                        }
                     }

                     VehicleEntity vehicle = (VehicleEntity)owners.get(a.getOwner());
                     if (vehicle != null && vehicle.getAircraftWreckImpactTime() >= 0L) {
                        label168: {
                           AircraftTerrainContact var112 = vehicle.computed().getAircraftTerrainContact();
                           if (var112 != null) {
                              List var113 = var112.getWreckSections();
                              if (var113 != null) {
                                 var114 = (AircraftTerrainBox)CollectionsKt.getOrNull(var113, 1);
                                 break label168;
                              }
                           }

                           var114 = null;
                        }

                        AircraftTerrainBox section = var114;
                        if (section != null) {
                           Matrix4d frame = vehicle.getVehicleTransform(1.0F);
                           Vec3 local = section.getMinimum().add(section.getMaximum()).scale(0.5);
                           Vector3d point = frame.transformPosition(new Vector3d(local.x, local.y, local.z));
                           AircraftDebrisContact var115 = AircraftDebrisContact.INSTANCE;
                           Vec3 var119 = a.getMotion().getPosition();
                           Quaternionf var121 = a.getMotion().getOrientation();
                           Vec3 var122 = a.getHalfExtents();
                           Vec3 var10004 = new Vec3(point.x, point.y, point.z);
                           Quaternionf var10005 = new Quaternionf((Quaterniondc)frame.getNormalizedRotation(new Quaterniond()));
                           Vec3 var10006 = section.getMaximum().subtract(section.getMinimum()).scale(0.5);
                           Intrinsics.checkNotNullExpressionValue(var10006, "scale(...)");
                           Vec3 correction = var115.separation(var119, var121, var122, var10004, var10005, var10006, 0.1);
                           if (correction != null) {
                              var122 = correction.normalize();
                              Intrinsics.checkNotNullExpressionValue(var122, "normalize(...)");
                              var10004 = vehicle.getDeltaMovement();
                              Intrinsics.checkNotNullExpressionValue(var10004, "getDeltaMovement(...)");
                              tick$push(separated, a, correction, var122, var10004, 1.0);
                           }
                        }
                     }
                  }
               }

               Iterator var116 = separated.iterator();
               Intrinsics.checkNotNullExpressionValue(var116, "iterator(...)");
               Iterator var38 = var116;

               while (var38.hasNext()) {
                  var104 = (Collection)var38.next();
                  Intrinsics.checkNotNullExpressionValue(var104, "next(...)");
                  AircraftDetachedWings.Part partx = (AircraftDetachedWings.Part)var104;
                  if (partx.getMotion().getImpacted()) {
                     AircraftDebrisMotion.depenetrate$default(partx.getMotion(), surface, 0, 2, null);
                  }
               }

               pieces.entrySet().removeIf(AircraftDetachedWings::tick$lambda$20);
            }
         }
      }
   }

   @SubscribeEvent
   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_ENTITIES) && !pieces.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Vec3 camera = event.getCamera().getPosition();
         BufferSource buffers = mc.renderBuffers().bufferSource();
         PoseStack pose = event.getPoseStack();
         float oldStart = RenderSystem.getShaderFogStart();
         float oldEnd = RenderSystem.getShaderFogEnd();
         Matrix4f originalProjection = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
         Matrix4f projection = new Matrix4f((Matrix4fc)originalProjection);
         float near = originalProjection.m32() / (originalProjection.m22() - 1);
         float far = 20000.0F;
         projection.m22(-(far + near) / (far - near)).m32(-2 * far * near / (far - near));
         Frustum frustum = new Frustum(event.getPoseStack().last().pose(), projection);
         frustum.prepare(camera.x, camera.y, camera.z);
         buffers.endBatch();
         int drawn = 0;
         int distant = 0;

         try {
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.setShaderFogStart(18000.0F);
            RenderSystem.setShaderFogEnd(far);

            for (AircraftDetachedWings.Visual var10000 : pieces.values()) {
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               AircraftDetachedWings.Part part = (AircraftDetachedWings.Part)var10000;
               AircraftDebrisMotion motion = part.getMotion();
               Vec3 position = motion.getPreviousPosition().lerp(motion.getPosition(), event.getPartialTick());
               if (!(position.distanceToSqr(camera) > 2.6843545E8F)) {
                  AABB bounds = new AABB(position, position).inflate(part.getRadius());
                  if (frustum.isVisible(bounds)) {
                     pose.pushPose();

                     try {
                        pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z);
                        pose.mulPose(
                           new Quaternionf((Quaternionfc)motion.getPreviousOrientation()).slerp((Quaternionfc)motion.getOrientation(), event.getPartialTick())
                        );
                        var10000 = part.getVisual();
                        Intrinsics.checkNotNull(pose);
                        Intrinsics.checkNotNull(buffers);
                        var10000.render(pose, (MultiBufferSource)buffers, motion.getImpacted());
                        drawn++;
                        double normalRange = mc.options.getEffectiveRenderDistance() * 16.0;
                        if (position.distanceToSqr(camera) > normalRange * normalRange) {
                           distant++;
                        }
                     } finally {
                        pose.popPose();
                     }
                  }
               }
            }

            buffers.endBatch();
         } finally {
            RenderSystem.setProjectionMatrix(originalProjection, VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.setShaderFogStart(oldStart);
            RenderSystem.setShaderFogEnd(oldEnd);
         }

         if (mc.level != null) {
            long gameTime = mc.level.getGameTime();
            if (gameTime != lastRenderDiagnostic && gameTime % 20L == 0L && EliteDiagnostics.isClientEnabled()) {
               lastRenderDiagnostic = gameTime;
               Object[] var29 = new Object[]{"retained", pieces.size(), "drawn", drawn, "beyond_view_range", distant};
               EliteDiagnostics.recordClient(gameTime, "aircraft_debris", "RENDER", var29);
            }
         }
      }
   }

   private static final Double surface$lambda$5(Vec3 from, double depth) {
      Intrinsics.checkNotNullParameter(from, "from");
      return AircraftDebrisContact.INSTANCE
         .surface(from, depth, (Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult>)(new Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
            public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               return ((AircraftDetachedWings)this.receiver).clip(p0, p1);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2) {
               return this.invoke((Vec3)p1, (Vec3)p2);
            }
         }));
   }

   private static final boolean tick$lambda$9(ClientLevel $level, boolean $diagnostics, Entry var2) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(var2, "<destruct>");
      Object var10000 = var2.getKey();
      Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
      AircraftDetachedWings.Key key = (AircraftDetachedWings.Key)var10000;
      var10000 = var2.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      AircraftDetachedWings.Part part = (AircraftDetachedWings.Part)var10000;
      boolean remove = part.getMotion().getExpired() || part.getMotion().getPosition().y < $level.getMinBuildHeight() - 32;
      if (remove && $diagnostics) {
         long var8 = $level.getGameTime();
         Object[] var6 = new Object[]{"vehicle", key.getId(), "part", key.getSide(), "age", part.getMotion().getAge()};
         EliteDiagnostics.recordClient(var8, "aircraft_debris", "REMOVE", var6);
      }

      return remove;
   }

   private static final boolean tick$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final AircraftDebrisMotion.Contact tick$lambda$12$lambda$11(Vec3 start, Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return AircraftDebrisContact.INSTANCE
         .relaxedSweep(
            start, end, 1.25, (Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult>)(new Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
               public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  Intrinsics.checkNotNullParameter(p1, "p1");
                  return ((AircraftDetachedWings)this.receiver).clip(p0, p1);
               }

               // $VF: synthetic method
               // $VF: bridge method
               public Object invoke(Object p1, Object p2) {
                  return this.invoke((Vec3)p1, (Vec3)p2);
               }
            })
         );
   }

   private static final AircraftDebrisMotion.Contact tick$lambda$12(AircraftDebrisMotion $motion, Vec3 from, Vec3 to) {
      Intrinsics.checkNotNullParameter($motion, "$motion");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return $motion.sweep(from, to, AircraftDetachedWings::tick$lambda$12$lambda$11);
   }

   private static final void tick$push(
      HashSet<AircraftDetachedWings.Part> separated,
      AircraftDetachedWings.Part part,
      Vec3 correction,
      Vec3 normal,
      Vec3 referenceVelocity,
      double velocityShare
   ) {
      double length = correction.length();
      AircraftDebrisMotion var10000 = part.getMotion();
      Vec3 var9 = length > 0.4 ? correction.scale(0.4 / length) : correction;
      Intrinsics.checkNotNull(var9);
      var10000.separate(var9, normal, referenceVelocity, velocityShare);
      separated.add(part);
   }

   // $VF: synthetic method
   static void tick$push$default(HashSet var0, AircraftDetachedWings.Part var1, Vec3 var2, Vec3 var3, Vec3 var4, double var5, int var7, Object var8) {
      if ((var7 & 16) != 0) {
         var4 = Vec3.ZERO;
      }

      if ((var7 & 32) != 0) {
         var5 = 1.0;
      }

      tick$push(var0, var1, var2, var3, var4, var5);
   }

   private static final boolean tick$lambda$19(boolean $diagnostics, ClientLevel $level, Entry var2) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(var2, "<destruct>");
      Object var10000 = var2.getKey();
      Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
      AircraftDetachedWings.Key key = (AircraftDetachedWings.Key)var10000;
      var10000 = var2.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      AircraftDetachedWings.Part part = (AircraftDetachedWings.Part)var10000;
      if (part.getMotion().getExpired() && $diagnostics) {
         long var7 = $level.getGameTime();
         Object[] var5 = new Object[]{"vehicle", key.getId(), "part", key.getSide(), "age", part.getMotion().getAge()};
         EliteDiagnostics.recordClient(var7, "aircraft_debris", "REMOVE", var5);
      }

      return part.getMotion().getExpired();
   }

   private static final boolean tick$lambda$20(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Key {
      @NotNull
      private final UUID id;
      private final int side;
      private final long started;

      public Key(@NotNull UUID id, int side, long started) {
         Intrinsics.checkNotNullParameter(id, "id");
         super();
         this.id = id;
         this.side = side;
         this.started = started;
      }

      @NotNull
      public final UUID getId() {
         return this.id;
      }

      public final int getSide() {
         return this.side;
      }

      public final long getStarted() {
         return this.started;
      }

      @NotNull
      public final UUID component1() {
         return this.id;
      }

      public final int component2() {
         return this.side;
      }

      public final long component3() {
         return this.started;
      }

      @NotNull
      public final AircraftDetachedWings.Key copy(@NotNull UUID id, int side, long started) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new AircraftDetachedWings.Key(id, side, started);
      }

      // $VF: synthetic method
      public static AircraftDetachedWings.Key copy$default(AircraftDetachedWings.Key var0, UUID var1, int var2, long var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.side;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.started;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Key(id=" + this.id + ", side=" + this.side + ", started=" + this.started + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + Integer.hashCode(this.side);
         return result * 31 + Long.hashCode(this.started);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDetachedWings.Key var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else {
            return this.side != var2.side ? false : this.started == var2.started;
         }
      }
   }

      private static final class Part {
      @NotNull
      private final AircraftDebrisMotion motion;
      @NotNull
      private final AircraftDetachedWings.Visual visual;
      private final double radius;
      @NotNull
      private final Vec3 halfExtents;
      @NotNull
      private final UUID owner;
      private final boolean fuselage;
      private boolean reported;

      public Part(
         @NotNull AircraftDebrisMotion motion,
         @NotNull AircraftDetachedWings.Visual visual,
         double radius,
         @NotNull Vec3 halfExtents,
         @NotNull UUID owner,
         boolean fuselage
      ) {
         Intrinsics.checkNotNullParameter(motion, "motion");
         Intrinsics.checkNotNullParameter(visual, "visual");
         Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
         Intrinsics.checkNotNullParameter(owner, "owner");
         super();
         this.motion = motion;
         this.visual = visual;
         this.radius = radius;
         this.halfExtents = halfExtents;
         this.owner = owner;
         this.fuselage = fuselage;
      }

      @NotNull
      public final AircraftDebrisMotion getMotion() {
         return this.motion;
      }

      @NotNull
      public final AircraftDetachedWings.Visual getVisual() {
         return this.visual;
      }

      public final double getRadius() {
         return this.radius;
      }

      @NotNull
      public final Vec3 getHalfExtents() {
         return this.halfExtents;
      }

      @NotNull
      public final UUID getOwner() {
         return this.owner;
      }

      public final boolean getFuselage() {
         return this.fuselage;
      }

      public final boolean getReported() {
         return this.reported;
      }

      public final void setReported(boolean var1) {
         this.reported = value;
      }

      @NotNull
      public final AircraftDebrisMotion component1() {
         return this.motion;
      }

      @NotNull
      public final AircraftDetachedWings.Visual component2() {
         return this.visual;
      }

      public final double component3() {
         return this.radius;
      }

      @NotNull
      public final Vec3 component4() {
         return this.halfExtents;
      }

      @NotNull
      public final UUID component5() {
         return this.owner;
      }

      public final boolean component6() {
         return this.fuselage;
      }

      @NotNull
      public final AircraftDetachedWings.Part copy(
         @NotNull AircraftDebrisMotion motion,
         @NotNull AircraftDetachedWings.Visual visual,
         double radius,
         @NotNull Vec3 halfExtents,
         @NotNull UUID owner,
         boolean fuselage
      ) {
         Intrinsics.checkNotNullParameter(motion, "motion");
         Intrinsics.checkNotNullParameter(visual, "visual");
         Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
         Intrinsics.checkNotNullParameter(owner, "owner");
         return new AircraftDetachedWings.Part(motion, visual, radius, halfExtents, owner, fuselage);
      }

      // $VF: synthetic method
      public static AircraftDetachedWings.Part copy$default(
         AircraftDetachedWings.Part var0,
         AircraftDebrisMotion var1,
         AircraftDetachedWings.Visual var2,
         double var3,
         Vec3 var5,
         UUID var6,
         boolean var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.motion;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.visual;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.radius;
         }

         if ((var8 & 8) != 0) {
            var5 = var0.halfExtents;
         }

         if ((var8 & 16) != 0) {
            var6 = var0.owner;
         }

         if ((var8 & 32) != 0) {
            var7 = var0.fuselage;
         }

         return var0.copy(var1, var2, var3, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Part(motion="
            + this.motion
            + ", visual="
            + this.visual
            + ", radius="
            + this.radius
            + ", halfExtents="
            + this.halfExtents
            + ", owner="
            + this.owner
            + ", fuselage="
            + this.fuselage
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.motion.hashCode();
         result = result * 31 + this.visual.hashCode();
         result = result * 31 + Double.hashCode(this.radius);
         result = result * 31 + this.halfExtents.hashCode();
         result = result * 31 + this.owner.hashCode();
         return result * 31 + Boolean.hashCode(this.fuselage);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDetachedWings.Part var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.motion, var2.motion)) {
            return false;
         } else if (!Intrinsics.areEqual(this.visual, var2.visual)) {
            return false;
         } else if (Double.compare(this.radius, var2.radius) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.halfExtents, var2.halfExtents)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.owner, var2.owner) ? false : this.fuselage == var2.fuselage;
         }
      }
   }

      public interface Visual {
      void render(@NotNull PoseStack var1, @NotNull MultiBufferSource var2, boolean var3);
   }
}
