package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.network.message.receive.RicochetTracerMessage;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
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

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class RicochetTracers {
   @NotNull
   public static final RicochetTracers INSTANCE = new RicochetTracers();
   public static final int LIFE_TICKS = 40;
   private static final int MAX_TRACERS = 256;
   @NotNull
   private static final ArrayList<RicochetTracers.Tracer> tracers = new ArrayList<>();
   @Nullable
   private static Object world;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/projectile.png");
   @NotNull
   private static final Lazy RENDER_TYPE$delegate = LazyKt.lazy(RicochetTracers::RENDER_TYPE_delegate$lambda$0);

   private RicochetTracers() {
   }

   private final RenderType getRENDER_TYPE() {
      Lazy var1 = RENDER_TYPE$delegate;
      Object var10000 = var1.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "getValue(...)");
      return (RenderType)var10000;
   }

   @JvmStatic
   public static final void spawn(@NotNull RicochetTracerMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      tracers.clear();
   }

   @JvmStatic
   public static final int count() {
      return tracers.size();
   }

   private final void syncWorld() {
      ClientLevel level = Minecraft.getInstance().level;
      if (world != level) {
         tracers.clear();
         world = level;
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.syncWorld();
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            ClientLevel level = mc.level;
            if (!mc.isPaused() && !tracers.isEmpty()) {
               Iterator var10000 = tracers.iterator();
               Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
               Iterator var4 = var10000;

               while (var4.hasNext()) {
                  RicochetTracers.Tracer t = (RicochetTracers.Tracer)var4.next();
                  Intrinsics.checkNotNullExpressionValue(t, "next(...)");
                  t.setPrevious(t.getPosition());
                  Vec3 next = t.getPosition().add(t.getVelocity());
                  BlockHitResult hit = level.clip(new ClipContext(t.getPosition(), next, Block.COLLIDER, Fluid.NONE, (Entity)mc.player));
                  if (hit.getType() != Type.MISS) {
                     t.setPosition(hit.getLocation());
                     t.setDead(true);
                  } else {
                     t.setPosition(next);
                  }

                  t.setVelocity(t.getVelocity().add(0.0, -t.getGravity(), 0.0));
                  int var8 = t.getAge();
                  t.setAge(var8 + 1);
               }

               tracers.removeIf(_a0 -> RicochetTracers.tick$lambda$1(level, (RicochetTracers.Tracer)_a0));
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_render_2(@NotNull RenderLevelStageEvent event) {
      INSTANCE.render(event);
   }

   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_ENTITIES) && !tracers.isEmpty()) {
         BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getPROJECTILE_MODEL());
         if (var10000 != null) {
            BedrockModel model = var10000;
            Minecraft mc = Minecraft.getInstance();
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = mc.renderBuffers().bufferSource();
            PoseStack pose = event.getPoseStack();
            VertexConsumer consumer = buffers.getBuffer(this.getRENDER_TYPE());
            Iterator var16 = tracers.iterator();
            Intrinsics.checkNotNullExpressionValue(var16, "iterator(...)");
            Iterator var8 = var16;

            while (var8.hasNext()) {
               RicochetTracers.Tracer t = (RicochetTracers.Tracer)var8.next();
               Intrinsics.checkNotNullExpressionValue(t, "next(...)");
               Vec3 position = t.getPrevious().lerp(t.getPosition(), event.getPartialTick());
               if (!(position.distanceToSqr(camera) > 262144.0) && event.getFrustum().isVisible(new AABB(position, position).inflate(2.0))) {
                  double speed = t.getVelocity().length();
                  if (!(speed < 1.0E-4)) {
                     pose.pushPose();

                     try {
                        pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z);
                        pose.mulPose(Axis.YP.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(t.getVelocity())));
                        pose.mulPose(Axis.XP.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(t.getVelocity()))));
                        pose.scale(t.getWidth(), t.getWidth(), (float)(0.7 * speed));
                        model.renderToBuffer(pose, consumer, 15728880, OverlayTexture.NO_OVERLAY, t.getRed(), t.getGreen(), t.getBlue(), 1.0F);
                     } finally {
                        pose.popPose();
                     }
                  }
               }
            }

            buffers.endBatch(this.getRENDER_TYPE());
         }
      }
   }

   private static final RenderType RENDER_TYPE_delegate$lambda$0() {
      return RenderType.energySwirl(TEXTURE, 15.0F, 15.0F);
   }

   private static final boolean tick$lambda$1(ClientLevel $level, RicochetTracers.Tracer it) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getDead() && it.getAge() > 1 || it.getAge() >= 40 || it.getPosition().y < $level.getMinBuildHeight() - 32;
   }

   private static final boolean tick$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Tracer {
      @NotNull
      private Vec3 position;
      @NotNull
      private Vec3 velocity;
      private final float red;
      private final float green;
      private final float blue;
      private final float width;
      private final double gravity;
      @NotNull
      private Vec3 previous;
      private int age;
      private boolean dead;

      public Tracer(@NotNull Vec3 position, @NotNull Vec3 velocity, float red, float green, float blue, float width, double gravity) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         this.position = position;
         this.velocity = velocity;
         this.red = red;
         this.green = green;
         this.blue = blue;
         this.width = width;
         this.gravity = gravity;
         this.previous = this.position;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.position = var1;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final void setVelocity(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.velocity = var1;
      }

      public final float getRed() {
         return this.red;
      }

      public final float getGreen() {
         return this.green;
      }

      public final float getBlue() {
         return this.blue;
      }

      public final float getWidth() {
         return this.width;
      }

      public final double getGravity() {
         return this.gravity;
      }

      @NotNull
      public final Vec3 getPrevious() {
         return this.previous;
      }

      public final void setPrevious(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.previous = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      public final boolean getDead() {
         return this.dead;
      }

      public final void setDead(boolean var1) {
         this.dead = var1;
      }
   }
}
