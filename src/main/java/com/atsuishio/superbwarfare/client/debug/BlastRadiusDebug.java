package com.atsuishio.superbwarfare.client.debug;

import com.atsuishio.superbwarfare.tools.blast.BlastModel;
import com.atsuishio.superbwarfare.tools.blast.BlastParameters;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class BlastRadiusDebug {
   @NotNull
   public static final BlastRadiusDebug INSTANCE = new BlastRadiusDebug();
   private static final int SHOW_TICKS = 160;
   private static final int SEGMENTS = 48;
   private static volatile boolean enabled;
   @NotNull
   private static final ArrayList<BlastRadiusDebug.Blast> blasts = new ArrayList<>();

   private BlastRadiusDebug() {
   }

   public final boolean getEnabled() {
      return enabled;
   }

   private final boolean isAuthorized(Minecraft mc) {
      if (mc.hasSingleplayerServer() && mc.isLocalServer()) {
         return true;
      } else if (mc.player == null) {
         return false;
      } else {
         LocalPlayer player = mc.player;
         return player.hasPermissions(2);
      }
   }

   // $VF: synthetic method
   static boolean isAuthorized$default(BlastRadiusDebug var0, Minecraft var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = Minecraft.getInstance();
      }

      return var0.isAuthorized(var1);
   }

   @SubscribeEvent
   public static void __sub_onRegisterClientCommands_1(@NotNull RegisterClientCommandsEvent event) {
      INSTANCE.onRegisterClientCommands(event);
   }

   public final void onRegisterClientCommands(@NotNull RegisterClientCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("blastradius")
                     .requires(BlastRadiusDebug::onRegisterClientCommands$lambda$0))
                  .executes(BlastRadiusDebug::onRegisterClientCommands$lambda$1))
               .then(
                  Commands.argument("state", (ArgumentType)StringArgumentType.word())
                     .suggests(BlastRadiusDebug::onRegisterClientCommands$lambda$2)
                     .executes(BlastRadiusDebug::onRegisterClientCommands$lambda$3)
               )
         );
   }

   // $VF: Extended synchronized range to monitorexit
   private final void toggle(boolean on) {
      Minecraft mc = Minecraft.getInstance();
      if (on) {
         Intrinsics.checkNotNull(mc);
         if (!this.isAuthorized(mc)) {
            enabled = false;
            ArrayList var7 = blasts;
            synchronized (var7) {
               int $i$a$_synchronized_BlastRadiusDebug$toggle$1 = 0;
               blasts.clear();
               Unit var10 = Unit.INSTANCE;
            }

            if (mc.player != null) {
               mc.player
                  .displayClientMessage(
                     (Component)Component.literal("Blast radius display requires operator permission (level 2) on multiplayer servers."), false
                  );
            }

            return;
         }
      }

      enabled = on;
      if (!on) {
         ArrayList var3 = blasts;
         synchronized (var3) {
            int $i$a$_synchronized_BlastRadiusDebug$toggle$2 = 0;
            blasts.clear();
            Unit var8 = Unit.INSTANCE;
         }
      }

      if (mc.player != null) {
         mc.player
            .displayClientMessage(
               (Component)Component.literal(
                  on ? "Blast radius display ON: detonations show the inner (fireball) radius in red, infantry radius in orange" : "Blast radius display OFF"
               ),
               false
            );
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void record(@NotNull Vec3 position, double fireballRadius) {
      Intrinsics.checkNotNullParameter(position, "position");
      if (enabled) {
         Minecraft mc = Minecraft.getInstance();
         BlastRadiusDebug var10000 = INSTANCE;
         Intrinsics.checkNotNull(mc);
         if (!var10000.isAuthorized(mc)) {
            enabled = false;
            ArrayList var16 = blasts;
            synchronized (var16) {
               int $i$a$_synchronized_BlastRadiusDebug$record$1 = 0;
               blasts.clear();
               Unit var18 = Unit.INSTANCE;
            }
         } else if (mc.level != null) {
            ClientLevel level = mc.level;
            BlastParameters p = BlastParameters.DEFAULT;
            double severe = fireballRadius * p.getSevereK() / p.getFireballK();
            double kg = BlastModel.chargeForRadius(fireballRadius, p.getFireballK());
            ArrayList var11 = blasts;
            synchronized (var11) {
               int $i$a$_synchronized_BlastRadiusDebug$record$2 = 0;
               boolean var19 = blasts.add(new BlastRadiusDebug.Blast(position, fireballRadius, severe, level.getGameTime() + 160));
            }

            if (mc.player != null) {
               LocalPlayer player = mc.player;
               if (player.position().distanceTo(position) < 512.0) {
                  String var20 = "Blast %.1f kg TNT: inner radius %.1f m, infantry radius %.1f m (%.0f m away)";
                  Object[] var13 = new Object[]{kg, fireballRadius, severe, player.position().distanceTo(position)};
                  String var10001 = String.format(var20, Arrays.copyOf(var13, var13.length));
                  Intrinsics.checkNotNullExpressionValue(var10001, "format(...)");
                  player.displayClientMessage((Component)Component.literal(var10001), false);
               }
            }
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @SubscribeEvent
   public static void __sub_onRender_2(@NotNull RenderLevelStageEvent event) {
      INSTANCE.onRender(event);
   }

   public final void onRender(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_PARTICLES) && enabled) {
         Minecraft mc = Minecraft.getInstance();
         Intrinsics.checkNotNull(mc);
         if (!this.isAuthorized(mc)) {
            enabled = false;
            ArrayList var15 = blasts;
            synchronized (var15) {
               int $i$a$_synchronized_BlastRadiusDebug$onRender$1 = 0;
               blasts.clear();
               Unit var16 = Unit.INSTANCE;
            }
         } else if (mc.level != null) {
            ClientLevel level = mc.level;
            long now = level.getGameTime();
            ArrayList _blastsLock = blasts;
            List var10000;
            synchronized (_blastsLock) {
               int $i$a$_synchronized_BlastRadiusDebug$onRender$list$1 = 0;
               blasts.removeIf(_a0 -> BlastRadiusDebug.onRender$lambda$11$lambda$9(now, (BlastRadiusDebug.Blast)_a0));
               List var18 = CollectionsKt.toList(blasts);
               var10000 = var18;
            }

            List list = var10000;
            if (!list.isEmpty()) {
               Vec3 camera = event.getCamera().getPosition();
               PoseStack var20 = event.getPoseStack();
               Intrinsics.checkNotNullExpressionValue(var20, "getPoseStack(...)");
               PoseStack pose = var20;
               BufferSource buffers = mc.renderBuffers().bufferSource();
               VertexConsumer lines = buffers.getBuffer(RenderType.lines());

               for (BlastRadiusDebug.Blast b : (java.lang.Iterable<BlastRadiusDebug.Blast>)(list)) {
                  pose.pushPose();
                  pose.translate(b.getPosition().x - camera.x, b.getPosition().y - camera.y, b.getPosition().z - camera.z);
                  Intrinsics.checkNotNull(lines);
                  this.sphere(lines, pose, (float)b.getFireball(), 1.0F, 0.15F, 0.1F, 1.0F);
                  this.sphere(lines, pose, (float)b.getSevere(), 1.0F, 0.6F, 0.1F, 0.45F);
                  pose.popPose();
               }

               buffers.endBatch(RenderType.lines());
            }
         }
      }
   }

   private final void sphere(VertexConsumer c, PoseStack pose, float r, float red, float green, float blue, float alpha) {
      Matrix4f m = pose.last().pose();
      Matrix3f n = pose.last().normal();
      sphere$ring(c, m, red, green, blue, alpha, n, _a0 -> BlastRadiusDebug.sphere$lambda$12(r, _a0));
      sphere$ring(c, m, red, green, blue, alpha, n, _a0 -> BlastRadiusDebug.sphere$lambda$13(r, _a0));
      sphere$ring(c, m, red, green, blue, alpha, n, _a0 -> BlastRadiusDebug.sphere$lambda$14(r, _a0));
      double[] var11 = new double[]{-0.6, -0.3, 0.3, 0.6};
      double[] var10 = var11;
      int var17 = 0;

      for (int var12 = var11.length; var17 < var12; var17++) {
         double lat = var10[var17];
         float y = (float)(r * Math.sin(lat * Math.PI / 2 * 1.0));
         float rr = (float)(r * Math.cos(lat * Math.PI / 2));
         sphere$ring(c, m, red, green, blue, alpha, n, _a0 -> BlastRadiusDebug.sphere$lambda$15(rr, y, _a0));
      }
   }

   private static final boolean onRegisterClientCommands$lambda$0(CommandSourceStack it) {
      return isAuthorized$default(INSTANCE, null, 1, null);
   }

   private static final int onRegisterClientCommands$lambda$1(CommandContext it) {
      INSTANCE.toggle(!enabled);
      return 1;
   }

   private static final CompletableFuture onRegisterClientCommands$lambda$2(CommandContext var0, SuggestionsBuilder b) {
      return b.suggest("on").suggest("off").buildFuture();
   }

   private static final int onRegisterClientCommands$lambda$3(CommandContext ctx) {
      INSTANCE.toggle(StringsKt.equals(StringArgumentType.getString(ctx, "state"), "on", true));
      return 1;
   }

   private static final boolean onRender$lambda$11$lambda$9(long $now, BlastRadiusDebug.Blast it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getUntil() < $now;
   }

   private static final boolean onRender$lambda$11$lambda$10(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final void sphere$ring(
      VertexConsumer $c,
      Matrix4f m,
      float $red,
      float $green,
      float $blue,
      float $alpha,
      Matrix3f n,
      Function1<? super Double, Triple<Float, Float, Float>> point
   ) {
      for (int i = 0; i < 48; i++) {
         Triple a = (Triple)point.invoke((Math.PI * 2) * i / 48);
         Triple b = (Triple)point.invoke((Math.PI * 2) * (i + 1) / 48);
         float dx = ((Number)b.getFirst()).floatValue() - ((Number)a.getFirst()).floatValue();
         float dy = ((Number)b.getSecond()).floatValue() - ((Number)a.getSecond()).floatValue();
         float dz = ((Number)b.getThird()).floatValue() - ((Number)a.getThird()).floatValue();
         float len = RangesKt.coerceAtLeast((float)Math.sqrt(dx * dx + dy * dy + dz * dz), 1.0E-6F);
         $c.vertex(m, ((Number)a.getFirst()).floatValue(), ((Number)a.getSecond()).floatValue(), ((Number)a.getThird()).floatValue())
            .color($red, $green, $blue, $alpha)
            .normal(n, dx / len, dy / len, dz / len)
            .endVertex();
         $c.vertex(m, ((Number)b.getFirst()).floatValue(), ((Number)b.getSecond()).floatValue(), ((Number)b.getThird()).floatValue())
            .color($red, $green, $blue, $alpha)
            .normal(n, dx / len, dy / len, dz / len)
            .endVertex();
      }
   }

   private static final Triple sphere$lambda$12(float $r, double t) {
      return new Triple((float)($r * Math.cos(t)), 0.0F, (float)($r * Math.sin(t)));
   }

   private static final Triple sphere$lambda$13(float $r, double t) {
      return new Triple((float)($r * Math.cos(t)), (float)($r * Math.sin(t)), 0.0F);
   }

   private static final Triple sphere$lambda$14(float $r, double t) {
      return new Triple(0.0F, (float)($r * Math.cos(t)), (float)($r * Math.sin(t)));
   }

   private static final Triple sphere$lambda$15(float $rr, float $y, double t) {
      return new Triple((float)($rr * Math.cos(t)), $y, (float)($rr * Math.sin(t)));
   }

      private static final class Blast {
      @NotNull
      private final Vec3 position;
      private final double fireball;
      private final double severe;
      private final long until;

      public Blast(@NotNull Vec3 position, double fireball, double severe, long until) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         this.position = position;
         this.fireball = fireball;
         this.severe = severe;
         this.until = until;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final double getFireball() {
         return this.fireball;
      }

      public final double getSevere() {
         return this.severe;
      }

      public final long getUntil() {
         return this.until;
      }
   }
}
