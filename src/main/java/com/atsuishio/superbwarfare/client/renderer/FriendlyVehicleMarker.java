package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public final class FriendlyVehicleMarker {
   @NotNull
   public static final FriendlyVehicleMarker INSTANCE = new FriendlyVehicleMarker();
   private static final int SEGMENTS = 16;
   private static final float RADIUS = 0.3F;
   private static final float RIM = 0.07F;
   @Nullable
   private static Object level;
   private static long expires;
   @NotNull
   private static Set<UUID> friendly = SetsKt.emptySet();

   private FriendlyVehicleMarker() {
   }

   public final void clear() {
      level = null;
      expires = 0L;
      friendly = SetsKt.emptySet();
   }

   public final void receive(@NotNull String dimension, @NotNull List<String> ids) {
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(ids, "ids");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel current = var10000;
         if (Intrinsics.areEqual(current.dimension().location().toString(), dimension)) {
            Iterable $this$mapNotNull$iv = ids;
            int $i$f$mapNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               String it = (String)element$iv$iv$iv;
               int $i$a$_mapNotNull_FriendlyVehicleMarker$receive$1 = 0;
               FriendlyVehicleMarker var17 = INSTANCE;

               Object $this$receive_u24lambda_u241_u24lambda_u240;
               try {
                  int $i$a$_runCatching_FriendlyVehicleMarker$receive$1$1 = 0;
                  $this$receive_u24lambda_u241_u24lambda_u240 = Result.constructor-impl(UUID.fromString(it));
               } catch (Throwable var22) {
                  $this$receive_u24lambda_u241_u24lambda_u240 = Result.constructor-impl(ResultKt.createFailure(var22));
               }

               UUID var23 = (UUID)(Result.isFailure-impl($this$receive_u24lambda_u241_u24lambda_u240) ? null : $this$receive_u24lambda_u241_u24lambda_u240);
               if (var23 != null) {
                  Object it$iv$iv = var23;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            friendly = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
            level = current;
            expires = current.getGameTime() + 30;
         }
      }
   }

   public final void render(@NotNull VehicleEntity vehicle, @NotNull PoseStack poses, @NotNull MultiBufferSource buffers) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(poses, "poses");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      Minecraft mc = Minecraft.getInstance();
      if (!mc.options.hideGui
         && level == mc.level
         && vehicle.level() == level
         && vehicle.level().getGameTime() <= expires
         && friendly.contains(vehicle.getUUID())
         && !vehicle.isRemoved()
         && !vehicle.isWreck()
         && !(vehicle.getHealth() <= 0.0F)
         && !vehicle.isInvisible()
         && (mc.player != null ? mc.player.getVehicle() : null) != vehicle
         && buffers == mc.renderBuffers().bufferSource()) {
         double distance = mc.gameRenderer.getMainCamera().getPosition().distanceTo(vehicle.position());
         float size = (float)RangesKt.coerceIn(distance * 0.008, 0.35, 8.0);
         poses.pushPose();

         try {
            poses.translate(0.0, RangesKt.coerceIn(vehicle.getBoundingBox().maxY - vehicle.getY(), 0.7, 16.0) + size * 0.3F + 0.25, 0.0);
            poses.mulPose(mc.gameRenderer.getMainCamera().rotation());
            poses.scale(size, size, size);
            Matrix4f matrix = poses.last().pose();
            VertexConsumer consumer = ((BufferSource)buffers).getBuffer(RenderType.debugQuads());
            Intrinsics.checkNotNull(consumer);
            Intrinsics.checkNotNull(matrix);
            this.ring(consumer, matrix, 0.0F, 0.3F, 60, 150, 255, 255);
            this.ring(consumer, matrix, 0.3F, 0.37F, 20, 50, 120, 230);
         } finally {
            poses.popPose();
         }
      }
   }

   private final void ring(VertexConsumer consumer, Matrix4f matrix, float inner, float outer, int r, int g, int b, int a) {
      for (int i = 0; i < 16; i++) {
         float c0 = (float)Math.cos((Math.PI * 2) * i / 16);
         float s0 = (float)Math.sin((Math.PI * 2) * i / 16);
         float c1 = (float)Math.cos((Math.PI * 2) * (i + 1) / 16);
         float s1 = (float)Math.sin((Math.PI * 2) * (i + 1) / 16);
         consumer.vertex(matrix, c0 * inner, s0 * inner, 0.0F).color(r, g, b, a).endVertex();
         consumer.vertex(matrix, c0 * outer, s0 * outer, 0.0F).color(r, g, b, a).endVertex();
         consumer.vertex(matrix, c1 * outer, s1 * outer, 0.0F).color(r, g, b, a).endVertex();
         consumer.vertex(matrix, c1 * inner, s1 * inner, 0.0F).color(r, g, b, a).endVertex();
      }
   }
}
