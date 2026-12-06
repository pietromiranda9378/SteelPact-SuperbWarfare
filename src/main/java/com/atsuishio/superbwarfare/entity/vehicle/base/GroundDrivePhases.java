package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class GroundDrivePhases {
   @NotNull
   public static final GroundDrivePhases INSTANCE = new GroundDrivePhases();

   private GroundDrivePhases() {
   }

   public final <Controls, Steering, Drive> void execute(
      @NotNull Function0<? extends Controls> advanceControls,
      @NotNull Function1<? super Controls, Unit> commitControls,
      @NotNull Function0<Unit> consumePower,
      @NotNull Function0<? extends Steering> prepareSteering,
      @NotNull Function1<? super Steering, Unit> commitSteering,
      @NotNull Function0<Double> sampleLongitudinal,
      @NotNull Function2<? super Steering, ? super Double, ? extends Drive> finishDrive,
      @NotNull Function1<? super Drive, Unit> commitDrive,
      @NotNull Function0<Unit> applyThrust
   ) {
      Intrinsics.checkNotNullParameter(advanceControls, "advanceControls");
      Intrinsics.checkNotNullParameter(commitControls, "commitControls");
      Intrinsics.checkNotNullParameter(consumePower, "consumePower");
      Intrinsics.checkNotNullParameter(prepareSteering, "prepareSteering");
      Intrinsics.checkNotNullParameter(commitSteering, "commitSteering");
      Intrinsics.checkNotNullParameter(sampleLongitudinal, "sampleLongitudinal");
      Intrinsics.checkNotNullParameter(finishDrive, "finishDrive");
      Intrinsics.checkNotNullParameter(commitDrive, "commitDrive");
      Intrinsics.checkNotNullParameter(applyThrust, "applyThrust");
      int $i$f$execute = 0;
      ((kotlin.jvm.functions.Function1)commitControls).invoke(((kotlin.jvm.functions.Function0)advanceControls).invoke());
      ((kotlin.jvm.functions.Function0)consumePower).invoke();
      Object steering = ((kotlin.jvm.functions.Function0)prepareSteering).invoke();
      ((kotlin.jvm.functions.Function1)commitSteering).invoke(steering);
      double longitudinal = ((Number)sampleLongitudinal.invoke()).doubleValue();
      ((kotlin.jvm.functions.Function1)commitDrive).invoke(((kotlin.jvm.functions.Function2)finishDrive).invoke(steering, longitudinal));
      ((kotlin.jvm.functions.Function0)applyThrust).invoke();
   }
}
