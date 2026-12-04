package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.LavAdEntity
import net.minecraft.util.Mth
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.core.animation.AnimationState

public class LavAdModel : VehicleModel<LavAdEntity> {
   public override fun collectTransform(boneName: String): TransformContext<LavAdEntity>? {
      return if (boneName == "rot_barrel")
         LavAdModel::collectTransform$lambda$0
         else
         (if (boneName == "flare") LavAdModel::collectTransform$lambda$1 else super.collectTransform(boneName))
   }

   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   @JvmStatic
   fun `collectTransform$lambda$0`(bone: CoreGeoBone, vehicle: LavAdEntity, state: AnimationState) {
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getBarrelSpinO(), vehicle.getBarrelSpin()))
   }

   @JvmStatic
   fun `collectTransform$lambda$1`(bone: CoreGeoBone, vehicle: LavAdEntity, var2: AnimationState) {
      val gunData: GunData = vehicle.getGunData(0, 0)
      if (gunData != null) {
         bone.setHidden(gunData.shootTimer.get() <= 2)
      } else {
         bone.setHidden(true)
      }

      bone.setScaleX((float)(2.toDouble() + 0.8 * (Math.random() - 0.5)))
      bone.setScaleY((float)(2.toDouble() + 0.8 * (Math.random() - 0.5)))
      bone.setRotZ((float)(0.5 * (Math.random() - 0.5)))
   }
}
