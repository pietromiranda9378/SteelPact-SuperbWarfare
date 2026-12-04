package com.atsuishio.superbwarfare.entity.vehicle.base

internal object GroundDrivePhases {
   public inline fun <Controls, Steering, Drive> execute(
      advanceControls: () -> Controls,
      commitControls: (Controls) -> Unit,
      consumePower: () -> Unit,
      prepareSteering: () -> Steering,
      commitSteering: (Steering) -> Unit,
      sampleLongitudinal: () -> Double,
      finishDrive: (Steering, Double) -> Drive,
      commitDrive: (Drive) -> Unit,
      applyThrust: () -> Unit
   ) {
      commitControls.invoke(advanceControls.invoke())
      consumePower.invoke()
      val steering: Any = prepareSteering.invoke()
      commitSteering.invoke(steering)
      commitDrive.invoke(finishDrive.invoke(steering, (sampleLongitudinal.invoke() as java.lang.Number).doubleValue()))
      applyThrust.invoke()
   }
}
