package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public final class FixedWingJoystickArc {
   @NotNull
   public static final FixedWingJoystickArc INSTANCE = new FixedWingJoystickArc();
   private static final int SEGMENTS = 128;
   @NotNull
   private static final Pair<Float, Float>[] circle;

   private FixedWingJoystickArc() {
   }

   public final float opacity(float x, float y, float edgeX, float edgeY) {
      float radius = (float)Math.hypot(x, y);
      if (radius <= 0.75F) {
         return 0.0F;
      } else {
         float proximity = RangesKt.coerceIn((radius - 0.75F) / 0.25F, 0.0F, 1.0F);
         float alignment = RangesKt.coerceIn(((x * edgeX + y * edgeY) / radius - 0.8F) / 0.2F, 0.0F, 1.0F);
         return proximity * proximity * (3.0F - 2.0F * proximity) * alignment * alignment;
      }
   }

   public final void emit(@NotNull Matrix4f pose, @NotNull VertexConsumer buffer, float radius, float x, float y) {
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      if (!((float)Math.hypot(x, y) <= 0.75F)) {
         for (int i = 0; i < 128; i++) {
            Pair a = circle[i];
            Pair b = circle[i + 1];
            int alphaA = (int)(160 * this.opacity(x, y, ((Number)a.getFirst()).floatValue(), ((Number)a.getSecond()).floatValue()));
            int alphaB = (int)(160 * this.opacity(x, y, ((Number)b.getFirst()).floatValue(), ((Number)b.getSecond()).floatValue()));
            if (alphaA != 0 || alphaB != 0) {
               buffer.vertex(pose, ((Number)a.getFirst()).floatValue() * (radius - 1.0F), ((Number)a.getSecond()).floatValue() * (radius - 1.0F), 0.0F)
                  .color(255, 173, 64, alphaA)
                  .endVertex();
               buffer.vertex(pose, ((Number)b.getFirst()).floatValue() * (radius - 1.0F), ((Number)b.getSecond()).floatValue() * (radius - 1.0F), 0.0F)
                  .color(255, 173, 64, alphaB)
                  .endVertex();
               buffer.vertex(pose, ((Number)b.getFirst()).floatValue() * radius, ((Number)b.getSecond()).floatValue() * radius, 0.0F)
                  .color(255, 173, 64, alphaB)
                  .endVertex();
               buffer.vertex(pose, ((Number)a.getFirst()).floatValue() * radius, ((Number)a.getSecond()).floatValue() * radius, 0.0F)
                  .color(255, 173, 64, alphaA)
                  .endVertex();
            }
         }
      }
   }

   static {
      int var0 = 0;

      Pair[] var1;
      for (var1 = new Pair[129]; var0 < 129; var0++) {
         double angle = var0 * 2.0 * Math.PI / 128;
         var1[var0] = TuplesKt.to((float)Math.cos(angle), (float)Math.sin(angle));
      }

      circle = var1;
   }
}
