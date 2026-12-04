package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public final class FixedWingJoystickRing {
   @NotNull
   public static final FixedWingJoystickRing INSTANCE = new FixedWingJoystickRing();
   public static final int SEGMENTS = 96;
   public static final float OUTER_RADIUS = 6.5F;
   public static final float STROKE_WIDTH = 0.75F;
   private static final float FEATHER = 0.5F;
   private static final float PIXEL_CENTER = 0.5F;
   @NotNull
   private static final float[] radii;
   @NotNull
   private static final int[] coverage;
   @NotNull
   private static final float[] circle;

   private FixedWingJoystickRing() {
   }

   public final void emit(@NotNull Matrix4f pose, @NotNull VertexConsumer buffer, int color) {
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      int red = color >>> 16 & 0xFF;
      int green = color >>> 8 & 0xFF;
      int blue = color & 0xFF;
      int alpha = color >>> 24 & 0xFF;

      for (int band = 0; band < 3; band++) {
         float inner = radii[band];
         float outer = radii[band + 1];
         int innerAlpha = alpha * coverage[band];
         int outerAlpha = alpha * coverage[band + 1];

         for (int i = 0; i < 96; i++) {
            int a = i * 2;
            int b = a + 2;
            this.vertex(buffer, pose, 0.5F + circle[a] * inner, 0.5F + circle[a + 1] * inner, red, green, blue, innerAlpha);
            this.vertex(buffer, pose, 0.5F + circle[b] * inner, 0.5F + circle[b + 1] * inner, red, green, blue, innerAlpha);
            this.vertex(buffer, pose, 0.5F + circle[b] * outer, 0.5F + circle[b + 1] * outer, red, green, blue, outerAlpha);
            this.vertex(buffer, pose, 0.5F + circle[a] * outer, 0.5F + circle[a + 1] * outer, red, green, blue, outerAlpha);
         }
      }
   }

   private final void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, int red, int green, int blue, int alpha) {
      buffer.vertex(pose.m00() * x + pose.m10() * y + pose.m30(), pose.m01() * x + pose.m11() * y + pose.m31(), pose.m02() * x + pose.m12() * y + pose.m32())
         .color(red, green, blue, alpha)
         .endVertex();
   }

   static {
      float[] var0 = new float[]{5.25F, 5.75F, 6.0F, 6.5F};
      radii = var0;
      int[] var6 = new int[]{0, 1, 1, 0};
      coverage = var6;
      var0 = new float[194];
      float[] points = var0;
      int $i$a$_also_FixedWingJoystickRing$circle$1 = 0;

      for (int i = 0; i < 96; i++) {
         double angle = i * 0.06544984694978735;
         points[i * 2] = (float)Math.cos(angle);
         points[i * 2 + 1] = (float)Math.sin(angle);
      }

      points[192] = points[0];
      points[193] = points[1];
      circle = var0;
   }
}
