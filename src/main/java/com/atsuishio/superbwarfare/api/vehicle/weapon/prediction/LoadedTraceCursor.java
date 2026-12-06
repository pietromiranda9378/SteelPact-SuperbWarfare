package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LoadedTraceCursor {
   @NotNull
   private final Vec3 start;
   @NotNull
   private final Vec3 end;
   @NotNull
   private final NominalBlockCollisionModel collisionModel;
   private final boolean detectLiquid;
   private final boolean rejectContextSensitive;
   private final int blockX;
   private final int blockY;
   private final int blockZ;
   private final int signX;
   private final int signY;
   private final int signZ;
   private final double stepX;
   private final double stepY;
   private final double stepZ;
   private final double nextX;
   private final double nextY;
   private final double nextZ;
   private final boolean initialCellPending;

   public LoadedTraceCursor(
      @NotNull Vec3 start,
      @NotNull Vec3 end,
      @NotNull NominalBlockCollisionModel collisionModel,
      boolean detectLiquid,
      boolean rejectContextSensitive,
      int blockX,
      int blockY,
      int blockZ,
      int signX,
      int signY,
      int signZ,
      double stepX,
      double stepY,
      double stepZ,
      double nextX,
      double nextY,
      double nextZ,
      boolean initialCellPending
   ) {
      super();
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(collisionModel, "collisionModel");
      this.start = start;
      this.end = end;
      this.collisionModel = collisionModel;
      this.detectLiquid = detectLiquid;
      this.rejectContextSensitive = rejectContextSensitive;
      this.blockX = blockX;
      this.blockY = blockY;
      this.blockZ = blockZ;
      this.signX = signX;
      this.signY = signY;
      this.signZ = signZ;
      this.stepX = stepX;
      this.stepY = stepY;
      this.stepZ = stepZ;
      this.nextX = nextX;
      this.nextY = nextY;
      this.nextZ = nextZ;
      this.initialCellPending = initialCellPending;
   }

   @NotNull
   public final Vec3 getStart() {
      return this.start;
   }

   @NotNull
   public final Vec3 getEnd() {
      return this.end;
   }

   @NotNull
   public final NominalBlockCollisionModel getCollisionModel() {
      return this.collisionModel;
   }

   public final boolean getDetectLiquid() {
      return this.detectLiquid;
   }

   public final boolean getRejectContextSensitive() {
      return this.rejectContextSensitive;
   }

   public final int getBlockX() {
      return this.blockX;
   }

   public final int getBlockY() {
      return this.blockY;
   }

   public final int getBlockZ() {
      return this.blockZ;
   }

   public final int getSignX() {
      return this.signX;
   }

   public final int getSignY() {
      return this.signY;
   }

   public final int getSignZ() {
      return this.signZ;
   }

   public final double getStepX() {
      return this.stepX;
   }

   public final double getStepY() {
      return this.stepY;
   }

   public final double getStepZ() {
      return this.stepZ;
   }

   public final double getNextX() {
      return this.nextX;
   }

   public final double getNextY() {
      return this.nextY;
   }

   public final double getNextZ() {
      return this.nextZ;
   }

   public final boolean getInitialCellPending() {
      return this.initialCellPending;
   }

   @NotNull
   public final Vec3 component1() {
      return this.start;
   }

   @NotNull
   public final Vec3 component2() {
      return this.end;
   }

   @NotNull
   public final NominalBlockCollisionModel component3() {
      return this.collisionModel;
   }

   public final boolean component4() {
      return this.detectLiquid;
   }

   public final boolean component5() {
      return this.rejectContextSensitive;
   }

   public final int component6() {
      return this.blockX;
   }

   public final int component7() {
      return this.blockY;
   }

   public final int component8() {
      return this.blockZ;
   }

   public final int component9() {
      return this.signX;
   }

   public final int component10() {
      return this.signY;
   }

   public final int component11() {
      return this.signZ;
   }

   public final double component12() {
      return this.stepX;
   }

   public final double component13() {
      return this.stepY;
   }

   public final double component14() {
      return this.stepZ;
   }

   public final double component15() {
      return this.nextX;
   }

   public final double component16() {
      return this.nextY;
   }

   public final double component17() {
      return this.nextZ;
   }

   public final boolean component18() {
      return this.initialCellPending;
   }

   @NotNull
   public final LoadedTraceCursor copy(
      @NotNull Vec3 start,
      @NotNull Vec3 end,
      @NotNull NominalBlockCollisionModel collisionModel,
      boolean detectLiquid,
      boolean rejectContextSensitive,
      int blockX,
      int blockY,
      int blockZ,
      int signX,
      int signY,
      int signZ,
      double stepX,
      double stepY,
      double stepZ,
      double nextX,
      double nextY,
      double nextZ,
      boolean initialCellPending
   ) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(collisionModel, "collisionModel");
      return new LoadedTraceCursor(
         start,
         end,
         collisionModel,
         detectLiquid,
         rejectContextSensitive,
         blockX,
         blockY,
         blockZ,
         signX,
         signY,
         signZ,
         stepX,
         stepY,
         stepZ,
         nextX,
         nextY,
         nextZ,
         initialCellPending
      );
   }

   // $VF: synthetic method
   public static LoadedTraceCursor copy$default(
      LoadedTraceCursor var0,
      Vec3 var1,
      Vec3 var2,
      NominalBlockCollisionModel var3,
      boolean var4,
      boolean var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22,
      boolean var24,
      int var25,
      Object var26
   ) {
      if ((var25 & 1) != 0) {
         var1 = var0.start;
      }

      if ((var25 & 2) != 0) {
         var2 = var0.end;
      }

      if ((var25 & 4) != 0) {
         var3 = var0.collisionModel;
      }

      if ((var25 & 8) != 0) {
         var4 = var0.detectLiquid;
      }

      if ((var25 & 16) != 0) {
         var5 = var0.rejectContextSensitive;
      }

      if ((var25 & 32) != 0) {
         var6 = var0.blockX;
      }

      if ((var25 & 64) != 0) {
         var7 = var0.blockY;
      }

      if ((var25 & 128) != 0) {
         var8 = var0.blockZ;
      }

      if ((var25 & 256) != 0) {
         var9 = var0.signX;
      }

      if ((var25 & 512) != 0) {
         var10 = var0.signY;
      }

      if ((var25 & 1024) != 0) {
         var11 = var0.signZ;
      }

      if ((var25 & 2048) != 0) {
         var12 = var0.stepX;
      }

      if ((var25 & 4096) != 0) {
         var14 = var0.stepY;
      }

      if ((var25 & 8192) != 0) {
         var16 = var0.stepZ;
      }

      if ((var25 & 16384) != 0) {
         var18 = var0.nextX;
      }

      if ((var25 & 32768) != 0) {
         var20 = var0.nextY;
      }

      if ((var25 & 65536) != 0) {
         var22 = var0.nextZ;
      }

      if ((var25 & 131072) != 0) {
         var24 = var0.initialCellPending;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var14, var16, var18, var20, var22, var24);
   }

   @NotNull
   @Override
   public String toString() {
      return "LoadedTraceCursor(start="
         + this.start
         + ", end="
         + this.end
         + ", collisionModel="
         + this.collisionModel
         + ", detectLiquid="
         + this.detectLiquid
         + ", rejectContextSensitive="
         + this.rejectContextSensitive
         + ", blockX="
         + this.blockX
         + ", blockY="
         + this.blockY
         + ", blockZ="
         + this.blockZ
         + ", signX="
         + this.signX
         + ", signY="
         + this.signY
         + ", signZ="
         + this.signZ
         + ", stepX="
         + this.stepX
         + ", stepY="
         + this.stepY
         + ", stepZ="
         + this.stepZ
         + ", nextX="
         + this.nextX
         + ", nextY="
         + this.nextY
         + ", nextZ="
         + this.nextZ
         + ", initialCellPending="
         + this.initialCellPending
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.start.hashCode();
      result = result * 31 + this.end.hashCode();
      result = result * 31 + this.collisionModel.hashCode();
      result = result * 31 + Boolean.hashCode(this.detectLiquid);
      result = result * 31 + Boolean.hashCode(this.rejectContextSensitive);
      result = result * 31 + Integer.hashCode(this.blockX);
      result = result * 31 + Integer.hashCode(this.blockY);
      result = result * 31 + Integer.hashCode(this.blockZ);
      result = result * 31 + Integer.hashCode(this.signX);
      result = result * 31 + Integer.hashCode(this.signY);
      result = result * 31 + Integer.hashCode(this.signZ);
      result = result * 31 + Double.hashCode(this.stepX);
      result = result * 31 + Double.hashCode(this.stepY);
      result = result * 31 + Double.hashCode(this.stepZ);
      result = result * 31 + Double.hashCode(this.nextX);
      result = result * 31 + Double.hashCode(this.nextY);
      result = result * 31 + Double.hashCode(this.nextZ);
      return result * 31 + Boolean.hashCode(this.initialCellPending);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LoadedTraceCursor var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.start, var2.start)) {
         return false;
      } else if (!Intrinsics.areEqual(this.end, var2.end)) {
         return false;
      } else if (this.collisionModel != var2.collisionModel) {
         return false;
      } else if (this.detectLiquid != var2.detectLiquid) {
         return false;
      } else if (this.rejectContextSensitive != var2.rejectContextSensitive) {
         return false;
      } else if (this.blockX != var2.blockX) {
         return false;
      } else if (this.blockY != var2.blockY) {
         return false;
      } else if (this.blockZ != var2.blockZ) {
         return false;
      } else if (this.signX != var2.signX) {
         return false;
      } else if (this.signY != var2.signY) {
         return false;
      } else if (this.signZ != var2.signZ) {
         return false;
      } else if (Double.compare(this.stepX, var2.stepX) != 0) {
         return false;
      } else if (Double.compare(this.stepY, var2.stepY) != 0) {
         return false;
      } else if (Double.compare(this.stepZ, var2.stepZ) != 0) {
         return false;
      } else if (Double.compare(this.nextX, var2.nextX) != 0) {
         return false;
      } else if (Double.compare(this.nextY, var2.nextY) != 0) {
         return false;
      } else {
         return Double.compare(this.nextZ, var2.nextZ) != 0 ? false : this.initialCellPending == var2.initialCellPending;
      }
   }
}
