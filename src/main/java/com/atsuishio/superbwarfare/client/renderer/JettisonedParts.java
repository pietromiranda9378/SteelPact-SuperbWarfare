package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndTintGetter;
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
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class JettisonedParts {
   @NotNull
   public static final JettisonedParts INSTANCE = new JettisonedParts();
   private static final int MAX_PARTS = 48;
   @NotNull
   private static final ArrayList<JettisonedParts.Part> parts = new ArrayList<>();
   @Nullable
   private static Object world;
   @NotNull
   private static final AircraftDebrisMotion.Surface surface = JettisonedParts::surface$lambda$1;

   private JettisonedParts() {
   }

   @JvmStatic
   public static final void spawn(
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      @NotNull Quaternionf orientation,
      @NotNull Vec3 spin,
      @NotNull Vec3 halfExtents,
      int lifeTicks,
      @NotNull JettisonedParts.Visual visual
   ) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      Intrinsics.checkNotNullParameter(orientation, "orientation");
      Intrinsics.checkNotNullParameter(spin, "spin");
      Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
      Intrinsics.checkNotNullParameter(visual, "visual");
      if (INSTANCE.finite(position) && INSTANCE.finite(velocity) && INSTANCE.finite(spin) && INSTANCE.finite(halfExtents) && lifeTicks > 0) {
         INSTANCE.syncWorld();
         if (parts.size() >= 48) {
            parts.remove(0);
         }

         Quaternionf var10004 = new Quaternionf((Quaternionfc)orientation).normalize();
         Intrinsics.checkNotNullExpressionValue(var10004, "normalize(...)");
         AircraftDebrisMotion motion = new AircraftDebrisMotion(
            position,
            velocity,
            var10004,
            spin,
            Math.random() * Math.PI * 2,
            0.024516625,
            0,
            halfExtents,
            WreckDebrisPhysics.Rest.FUSELAGE,
            0.65,
            0.0,
            0,
            0,
            7168,
            null
         );
         AircraftDebrisMotion.placeOn$default(motion, surface, 0, 2, null);
         parts.add(new JettisonedParts.Part(motion, visual, RangesKt.coerceIn(halfExtents.length(), 0.25, 16.0), lifeTicks));
      }
   }

   @JvmStatic
   public static final int count() {
      return parts.size();
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private final void syncWorld() {
      ClientLevel level = Minecraft.getInstance().level;
      if (world != level) {
         parts.clear();
         world = level;
      }
   }

   private final BlockHitResult clip(Vec3 start, Vec3 end) {
      ClientLevel var3 = Minecraft.getInstance().level;
      if (var3 != null) {
         BlockHitResult var4 = var3.clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, (Entity)Minecraft.getInstance().player));
         if (var4 != null) {
            int $i$a$_takeUnless_JettisonedParts$clip$1 = 0;
            return var4.getType() != Type.MISS ? var4 : null;
         }
      }

      return null;
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.syncWorld();
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel level = mc.level;
            if (!mc.isPaused() && !parts.isEmpty()) {
               parts.removeIf(JettisonedParts::tick$lambda$3);
               Iterator var10000 = parts.iterator();
               Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
               Iterator var4 = var10000;

               while (var4.hasNext()) {
                  var10000 = (Iterator)var4.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  JettisonedParts.Part part = (JettisonedParts.Part)var10000;
                  AircraftDebrisMotion motion = part.getMotion();
                  motion.tick(JettisonedParts::tick$lambda$5, surface);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_ENTITIES) && !parts.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel level = mc.level;
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = mc.renderBuffers().bufferSource();
            PoseStack pose = event.getPoseStack();
            Iterator var10000 = parts.iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            Iterator var7 = var10000;

            while (var7.hasNext()) {
               var10000 = (Iterator)var7.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               JettisonedParts.Part part = (JettisonedParts.Part)var10000;
               AircraftDebrisMotion motion = part.getMotion();
               Vec3 position = motion.getPreviousPosition().lerp(motion.getPosition(), event.getPartialTick());
               if (!(position.distanceToSqr(camera) > 262144.0) && event.getFrustum().isVisible(new AABB(position, position).inflate(part.getRadius()))) {
                  int light = LevelRenderer.getLightColor(
                     (BlockAndTintGetter)level, BlockPos.containing((Position)position.add(0.0, part.getRadius() * 0.5, 0.0))
                  );
                  pose.pushPose();

                  try {
                     pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z);
                     pose.mulPose(
                        new Quaternionf((Quaternionfc)motion.getPreviousOrientation()).slerp((Quaternionfc)motion.getOrientation(), event.getPartialTick())
                     );
                     JettisonedParts.Visual var16 = part.getVisual();
                     Intrinsics.checkNotNull(pose);
                     Intrinsics.checkNotNull(buffers);
                     var16.render(pose, (MultiBufferSource)buffers, light);
                  } finally {
                     pose.popPose();
                  }
               }
            }

            buffers.endBatch();
         }
      }
   }

   private static final Double surface$lambda$1(Vec3 from, double depth) {
      Intrinsics.checkNotNullParameter(from, "from");
      return AircraftDebrisContact.INSTANCE
         .surface(from, depth, (Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult>)(new Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
            public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               return ((JettisonedParts)this.receiver).clip(p0, p1);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2) {
               return this.invoke((Vec3)p1, (Vec3)p2);
            }
         }));
   }

   private static final boolean tick$lambda$2(ClientLevel $level, JettisonedParts.Part it) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getMotion().getAge() >= it.getLife() || it.getMotion().getPosition().y < $level.getMinBuildHeight() - 32;
   }

   private static final boolean tick$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final AircraftDebrisMotion.Contact tick$lambda$5$lambda$4(Vec3 start, Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return AircraftDebrisContact.INSTANCE
         .relaxedSweep(start, end, 1.0, (Function2<? super Vec3, ? super Vec3, ? extends BlockHitResult>)(new Function2<Vec3, Vec3, BlockHitResult>(INSTANCE) {
            public final BlockHitResult invoke(Vec3 p0, Vec3 p1) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               return ((JettisonedParts)this.receiver).clip(p0, p1);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2) {
               return this.invoke((Vec3)p1, (Vec3)p2);
            }
         }));
   }

   private static final AircraftDebrisMotion.Contact tick$lambda$5(AircraftDebrisMotion $motion, Vec3 from, Vec3 to) {
      Intrinsics.checkNotNullParameter($motion, "$motion");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return $motion.sweep(from, to, JettisonedParts::tick$lambda$5$lambda$4);
   }

      private static final class Part {
      @NotNull
      private final AircraftDebrisMotion motion;
      @NotNull
      private final JettisonedParts.Visual visual;
      private final double radius;
      private final int life;

      public Part(@NotNull AircraftDebrisMotion motion, @NotNull JettisonedParts.Visual visual, double radius, int life) {
         super();
         Intrinsics.checkNotNullParameter(motion, "motion");
         Intrinsics.checkNotNullParameter(visual, "visual");
         this.motion = motion;
         this.visual = visual;
         this.radius = radius;
         this.life = life;
      }

      @NotNull
      public final AircraftDebrisMotion getMotion() {
         return this.motion;
      }

      @NotNull
      public final JettisonedParts.Visual getVisual() {
         return this.visual;
      }

      public final double getRadius() {
         return this.radius;
      }

      public final int getLife() {
         return this.life;
      }
   }

      public interface Visual {
      void render(@NotNull PoseStack var1, @NotNull MultiBufferSource var2, int var3);
   }
}
