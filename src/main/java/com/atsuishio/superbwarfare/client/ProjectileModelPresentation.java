package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ProjectileModelPresentation {
   @NotNull
   public static final ProjectileModelPresentation INSTANCE = new ProjectileModelPresentation();

   private ProjectileModelPresentation() {
   }

   public final boolean hidden(@NotNull FlightRoundClientSample sample) {
      Intrinsics.checkNotNullParameter(sample, "sample");
      return sample.getStatus() == FlightRoundSampleStatus.WAITING || sample.getStatus() == FlightRoundSampleStatus.ENDED;
   }

   public final boolean apply(@NotNull PoseStack stack, @NotNull Vec3 dispatcherPosition, @NotNull FlightRoundClientSample sample) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(dispatcherPosition, "dispatcherPosition");
      Intrinsics.checkNotNullParameter(sample, "sample");
      if (sample.getStatus() == FlightRoundSampleStatus.UNOWNED) {
         return false;
      } else {
         if (sample.getStatus() == FlightRoundSampleStatus.ACTIVE) {
            Vec3 offset = sample.getPosition().subtract(dispatcherPosition);
            stack.translate(offset.x, offset.y, offset.z);
         }

         return true;
      }
   }
}
