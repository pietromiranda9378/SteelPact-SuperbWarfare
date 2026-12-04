package com.atsuishio.superbwarfare.tools;

import kotlin.jvm.JvmName;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4d;
import org.joml.Vector4d;

@JvmName(name = "CameraTool")
public final class CameraTool {
   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Vec3 maxZoom(@NotNull Vector4d $this$maxZoom, @NotNull Matrix4d transform) {
      Intrinsics.checkNotNullParameter($this$maxZoom, "<this>");
      Intrinsics.checkNotNullParameter(transform, "transform");
      return getMaxZoom(transform, $this$maxZoom);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public static final Vec3 getMaxZoom(@NotNull Matrix4d transform, @NotNull Vector4d maxCameraPos) {
      Intrinsics.checkNotNullParameter(transform, "transform");
      Intrinsics.checkNotNullParameter(maxCameraPos, "maxCameraPos");
      Vector4d vehiclePos = transform.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vec3 maxCameraPosVec3 = new Vec3(maxCameraPos.x, maxCameraPos.y, maxCameraPos.z);
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         return maxCameraPosVec3;
      } else {
         LocalPlayer player = var10000;
         Vec3 vehiclePosVec3 = new Vec3(vehiclePos.x, vehiclePos.y, vehiclePos.z);
         Vec3 toVec = vehiclePosVec3.vectorTo(maxCameraPosVec3);
         BlockHitResult hitResult = player.level()
            .clip(new ClipContext(vehiclePosVec3, vehiclePosVec3.add(toVec).add(toVec.normalize().scale(1.0)), Block.VISUAL, Fluid.NONE, (Entity)player));
         Vec3 var9;
         if (hitResult.getType() == Type.BLOCK) {
            Vec3 var8 = hitResult.getLocation().add(toVec.normalize().scale(-1.0));
            Intrinsics.checkNotNull(var8);
            var9 = var8;
         } else {
            var9 = maxCameraPosVec3;
         }

         return var9;
      }
   }
}
