package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.Window;
import kotlin.jvm.JvmName;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector3i;
import org.joml.Vector4d;

public final class VectorToolKt {
   @NotNull
   public static final Vec3 plus(@NotNull Vec3 $this$plus, @NotNull Vec3 other) {
      Intrinsics.checkNotNullParameter($this$plus, "<this>");
      Intrinsics.checkNotNullParameter(other, "other");
      Vec3 var10000 = $this$plus.add(other);
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   @NotNull
   public static final Vec3 minus(@NotNull Vec3 $this$minus, @NotNull Vec3 other) {
      Intrinsics.checkNotNullParameter($this$minus, "<this>");
      Intrinsics.checkNotNullParameter(other, "other");
      Vec3 var10000 = $this$minus.subtract(other);
      Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
      return var10000;
   }

   @NotNull
   public static final Vec3 times(@NotNull Vec3 $this$times, double factor) {
      Intrinsics.checkNotNullParameter($this$times, "<this>");
      Vec3 var10000 = $this$times.scale(factor);
      Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
      return var10000;
   }

   @NotNull
   public static final Vec3 div(@NotNull Vec3 $this$div, double factor) {
      Intrinsics.checkNotNullParameter($this$div, "<this>");
      Vec3 var10000 = $this$div.scale(1 / factor);
      Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
      return var10000;
   }

   @NotNull
   public static final Vec3 unaryMinus(@NotNull Vec3 $this$unaryMinus) {
      Intrinsics.checkNotNullParameter($this$unaryMinus, "<this>");
      Vec3 var10000 = $this$unaryMinus.reverse();
      Intrinsics.checkNotNullExpressionValue(var10000, "reverse(...)");
      return var10000;
   }

   @NotNull
   public static final Vector3d toVector3d(@NotNull Vec3 $this$toVector3d) {
      Intrinsics.checkNotNullParameter($this$toVector3d, "<this>");
      return new Vector3d($this$toVector3d.x, $this$toVector3d.y, $this$toVector3d.z);
   }

   @NotNull
   public static final Vector3i toVector3i(@NotNull Vec3 $this$toVector3i) {
      Intrinsics.checkNotNullParameter($this$toVector3i, "<this>");
      return new Vector3i((int)$this$toVector3i.x, (int)$this$toVector3i.y, (int)$this$toVector3i.z);
   }

   @NotNull
   public static final BlockPos toBlockPos(@NotNull Vec3 $this$toBlockPos) {
      Intrinsics.checkNotNullParameter($this$toBlockPos, "<this>");
      return new BlockPos((int)$this$toBlockPos.x, (int)$this$toBlockPos.y, (int)$this$toBlockPos.z);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Vec3 worldToScreen(@NotNull Vec3 $this$worldToScreen) {
      Intrinsics.checkNotNullParameter($this$worldToScreen, "<this>");
      Window window = MinecraftUtil.getMc().getWindow();
      Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
      Vector4d worldPosRel = new Vector4d((Vector3fc)camera.getPosition().reverse().add($this$worldToScreen).toVector3f(), 1.0);
      worldPosRel.mul((Matrix4fc)ClientEventHandler.modelViewMatrix);
      worldPosRel.mul((Matrix4fc)ClientEventHandler.projectionMatrix);
      double depth = worldPosRel.w;
      if (depth != 0.0) {
         worldPosRel.div(depth);
      }

      return new Vec3(window.getGuiScaledWidth() * (0.5F + worldPosRel.x * 0.5F), window.getGuiScaledHeight() * (0.5F - worldPosRel.y * 0.5F), depth);
   }

   @OnlyIn(Dist.CLIENT)
   @JvmName(name = "canSee")
   public static final boolean canSee(@NotNull Vec3 $this$canBeSeen) {
      Intrinsics.checkNotNullParameter($this$canBeSeen, "<this>");
      Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
      Vec3 cameraPos = camera.getPosition();
      Vec3 viewVec = new Vec3(camera.getLookVector());
      Vec3 v1 = cameraPos.vectorTo($this$canBeSeen);
      Intrinsics.checkNotNull(v1);
      return angleTo(v1, viewVec) < ClientEventHandler.fov;
   }

   public static final double angleTo(@NotNull Vec3 $this$angleTo, @NotNull Vec3 other) {
      Intrinsics.checkNotNullParameter($this$angleTo, "<this>");
      Intrinsics.checkNotNullParameter(other, "other");
      double dot = $this$angleTo.dot(other);
      if (dot == 0.0) {
         return 90.0;
      } else {
         double thisLengthSq = $this$angleTo.lengthSqr();
         double otherLengthSq = other.lengthSqr();
         return thisLengthSq > 0.0 && otherLengthSq > 0.0
            ? Math.toDegrees(Math.acos(RangesKt.coerceIn(dot / Math.sqrt(thisLengthSq * otherLengthSq), -1.0, 1.0)))
            : 0.0;
      }
   }

   @NotNull
   public static final Vec3 randomPos(@NotNull Vec3 $this$randomPos, int radius) {
      Intrinsics.checkNotNullParameter($this$randomPos, "<this>");
      Vec3 var10001 = new Vec3(Math.random() * radius, 0.0, 0.0).yRot((float)(360 * Math.random()) * (float) (Math.PI / 180.0));
      Intrinsics.checkNotNullExpressionValue(var10001, "yRot(...)");
      return plus($this$randomPos, var10001);
   }

   @NotNull
   public static final Vec3 toVec3(@NotNull Vector3f $this$toVec3) {
      Intrinsics.checkNotNullParameter($this$toVec3, "<this>");
      return new Vec3($this$toVec3.x, $this$toVec3.y, $this$toVec3.z);
   }

   @NotNull
   public static final Vec3 toVec3(@NotNull Vector3d $this$toVec3) {
      Intrinsics.checkNotNullParameter($this$toVec3, "<this>");
      return new Vec3($this$toVec3.x, $this$toVec3.y, $this$toVec3.z);
   }

   @NotNull
   public static final Vec3 toVec3(@NotNull Vector3i $this$toVec3) {
      Intrinsics.checkNotNullParameter($this$toVec3, "<this>");
      return new Vec3($this$toVec3.x, $this$toVec3.y, $this$toVec3.z);
   }

   @NotNull
   public static final Vec2 plus(@NotNull Vec2 $this$plus, @NotNull Vec2 other) {
      Intrinsics.checkNotNullParameter($this$plus, "<this>");
      Intrinsics.checkNotNullParameter(other, "other");
      Vec2 var10000 = $this$plus.add(other);
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   @NotNull
   public static final Vec2 times(@NotNull Vec2 $this$times, float factor) {
      Intrinsics.checkNotNullParameter($this$times, "<this>");
      Vec2 var10000 = $this$times.scale(factor);
      Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
      return var10000;
   }

   @NotNull
   public static final Vec2 div(@NotNull Vec2 $this$div, float factor) {
      Intrinsics.checkNotNullParameter($this$div, "<this>");
      Vec2 var10000 = $this$div.scale(1 / factor);
      Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
      return var10000;
   }

   @NotNull
   public static final Vec2 unaryMinus(@NotNull Vec2 $this$unaryMinus) {
      Intrinsics.checkNotNullParameter($this$unaryMinus, "<this>");
      Vec2 var10000 = $this$unaryMinus.negated();
      Intrinsics.checkNotNullExpressionValue(var10000, "negated(...)");
      return var10000;
   }
}
