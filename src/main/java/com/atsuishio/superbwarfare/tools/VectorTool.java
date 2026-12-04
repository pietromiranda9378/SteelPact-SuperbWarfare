package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.math.Axis;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class VectorTool {
   @NotNull
   public static final VectorTool INSTANCE = new VectorTool();

   private VectorTool() {
   }

   @JvmStatic
   public static final double calculateAngle(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return VectorToolKt.angleTo(start, end);
   }

   @JvmStatic
   public static final float calculateY(float x) {
      return x < -90.0F ? -(x + 180.0F) / 90.0F : (x <= 90.0F ? x / 90.0F : (180.0F - x) / 90.0F);
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotations(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Quaternionf yawRot = Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()));
      Quaternionf pitchRot = Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()));
      Quaternionf rollRot = Axis.ZP.rotationDegrees(Mth.rotLerp(partialTicks, entity.getPrevRoll(), entity.getRoll()));
      Quaterniond var10000 = new Quaterniond((Quaternionfc)yawRot)
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)pitchRot)))
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)rollRot)));
      Intrinsics.checkNotNullExpressionValue(var10000, "mul(...)");
      return var10000;
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotationsYaw(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new Quaterniond((Quaternionfc)Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotationsTurret(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Quaternionf turretYawRot = Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, entity.getTurretYRotO(), entity.getTurretYRot()));
      Quaternionf turretPitchRot = Axis.XP.rotationDegrees(entity.getTurretCustomPitch());
      Quaterniond var4 = combineRotations(partialTicks, entity)
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)turretPitchRot)))
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)turretYawRot)));
      Intrinsics.checkNotNullExpressionValue(var4, "mul(...)");
      return var4;
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotationsBarrel(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Quaternionf turretPitchRot = Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.getTurretXRotO(), entity.getTurretXRot()));
      Quaterniond var3 = combineRotationsTurret(partialTicks, entity).mul((Quaterniondc)(new Quaterniond((Quaternionfc)turretPitchRot)));
      Intrinsics.checkNotNullExpressionValue(var3, "mul(...)");
      return var3;
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotationsPassengerWeaponStation(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      boolean hullParented = entity.isHullParentedPassengerWeaponStation();
      float stationYaw = Mth.rotLerp(partialTicks, entity.getGunYRotO(), entity.getGunYRot());
      Quaternionf passengerWeaponStationYawRot = Axis.YP
         .rotationDegrees(Mth.wrapDegrees(hullParented ? stationYaw : stationYaw - Mth.rotLerp(partialTicks, entity.getTurretYRotO(), entity.getTurretYRot())));
      Quaterniond var5 = (hullParented ? combineRotations(partialTicks, entity) : combineRotationsTurret(partialTicks, entity))
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)passengerWeaponStationYawRot)));
      Intrinsics.checkNotNullExpressionValue(var5, "mul(...)");
      return var5;
   }

   @JvmStatic
   @NotNull
   public static final Quaterniond combineRotationsPassengerWeaponStationBarrel(float partialTicks, @NotNull VehicleEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      float barrelPitch = Mth.clamp(
         -Mth.lerp(partialTicks, entity.getGunXRotO(), entity.getGunXRot()), entity.getPassengerWeaponMinPitch(), entity.getPassengerWeaponMaxPitch()
      );
      Quaternionf passengerWeaponStationPitchRot = Axis.XP.rotationDegrees(-barrelPitch);
      Quaterniond var4 = combineRotationsPassengerWeaponStation(partialTicks, entity)
         .mul((Quaterniondc)(new Quaterniond((Quaternionfc)passengerWeaponStationPitchRot)));
      Intrinsics.checkNotNullExpressionValue(var4, "mul(...)");
      return var4;
   }

   @JvmStatic
   public static final boolean isInLiquid(@NotNull Level level, @NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(position, "position");
      BlockPos blockPos = BlockPos.containing((Position)position);
      FluidState fluidState = level.getFluidState(blockPos);
      if (fluidState.isEmpty()) {
         return false;
      } else {
         float fluidHeight = fluidState.getHeight((BlockGetter)level, blockPos);
         double yOffset = position.y - blockPos.getY();
         return yOffset < fluidHeight;
      }
   }

   @NotNull
   public final Vec3 calculateReflection(@NotNull Vec3 v1, @NotNull Vec3 v0) {
      Intrinsics.checkNotNullParameter(v1, "v1");
      Intrinsics.checkNotNullParameter(v0, "v0");
      double dot = v1.dot(v0);
      return VectorToolKt.minus(v1, VectorToolKt.times(v0, 2 * dot));
   }

   @JvmStatic
   @NotNull
   public static final Vec3 lerpGetEntityBoundingBoxCenter(@NotNull Entity entity, float partialTick) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new Vec3(
         Mth.lerp(partialTick, entity.xo, entity.getX()),
         Mth.lerp(partialTick, entity.yo + entity.getBbHeight() / 2, entity.getY() + entity.getBbHeight() / 2),
         Mth.lerp(partialTick, entity.zo, entity.getZ())
      );
   }

   @JvmStatic
   public static final boolean checkNoClip(@NotNull Vec3 pos1, @NotNull Vec3 pos2, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(pos1, "pos1");
      Intrinsics.checkNotNullParameter(pos2, "pos2");
      Intrinsics.checkNotNullParameter(level, "level");
      boolean check1 = level.clip(new ClipContext(pos1, pos1.add(pos1.vectorTo(pos2).normalize().scale(128.0)), Block.VISUAL, Fluid.ANY, null)).getType()
         != Type.BLOCK;
      boolean check2 = level.clip(new ClipContext(pos2, pos2.add(pos2.vectorTo(pos1).normalize().scale(128.0)), Block.VISUAL, Fluid.ANY, null)).getType()
         != Type.BLOCK;
      return check1 && check2;
   }
}
