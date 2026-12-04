package com.atsuishio.superbwarfare.client;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileVisualSeed {
   @NotNull
   private final Vec3 previous;
   @NotNull
   private final Vec3 position;
   @NotNull
   private final Vec3 velocity;

   public ProjectileVisualSeed(@NotNull Vec3 previous, @NotNull Vec3 position, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      super();
      this.previous = previous;
      this.position = position;
      this.velocity = velocity;
   }

   @NotNull
   public final Vec3 getPrevious() {
      return this.previous;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getVelocity() {
      return this.velocity;
   }

   @NotNull
   public final Vec3 component1() {
      return this.previous;
   }

   @NotNull
   public final Vec3 component2() {
      return this.position;
   }

   @NotNull
   public final Vec3 component3() {
      return this.velocity;
   }

   @NotNull
   public final ProjectileVisualSeed copy(@NotNull Vec3 previous, @NotNull Vec3 position, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      return new ProjectileVisualSeed(previous, position, velocity);
   }

   // $VF: synthetic method
   public static ProjectileVisualSeed copy$default(ProjectileVisualSeed var0, Vec3 var1, Vec3 var2, Vec3 var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.previous;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.position;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.velocity;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileVisualSeed(previous=" + this.previous + ", position=" + this.position + ", velocity=" + this.velocity + ")";
   }

   @Override
   public int hashCode() {
      int result = this.previous.hashCode();
      result = result * 31 + this.position.hashCode();
      return result * 31 + this.velocity.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileVisualSeed var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.previous, var2.previous)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.position, var2.position) ? false : Intrinsics.areEqual(this.velocity, var2.velocity);
      }
   }
}
