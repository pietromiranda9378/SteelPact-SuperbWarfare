package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.Hpj11Entity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.client.CameraType
import net.minecraft.util.Mth
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.core.animation.AnimationState

public class Hpj11Model : VehicleModel<Hpj11Entity> {
   public override fun collectTransform(boneName: String): TransformContext<Hpj11Entity>? {
      switch (boneName.hashCode()) {
         case -1574304970:
            if (boneName.equals("paoguanroll")) {
               return Hpj11Model::collectTransform$lambda$2
            }
            break
         case -938586644:
            if (boneName.equals("radar2")) {
               return Hpj11Model::collectTransform$lambda$0
            }
            break
         case 112768:
            if (boneName.equals("rdr")) {
               return Hpj11Model::collectTransform$lambda$1
            }
            break
         case 3495858:
            if (boneName.equals("rdr2")) {
               return Hpj11Model::collectTransform$lambda$1
            }
            break
         case 97513422:
            if (boneName.equals("flare")) {
               return Hpj11Model::collectTransform$lambda$3
            }
         default:
      }

      return super.collectTransform(boneName)
   }

   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   @JvmStatic
   fun `collectTransform$lambda$0`(bone: CoreGeoBone, vehicle: Hpj11Entity, var2: AnimationState) {
      bone.setHidden(
         vehicle.getNthEntity(vehicle.getTurretControllerIndex()) === MinecraftUtil.getLocalPlayer()
            && (MinecraftUtil.getOptions().getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
      )
   }

   @JvmStatic
   fun `collectTransform$lambda$1`(`this$0`: Hpj11Model, bone: CoreGeoBone, var2: Hpj11Entity, var3: AnimationState) {
      bone.setRotX(`this$0`.getAnimationProcessor().getBone("barrel").getRotX())
   }

   @JvmStatic
   fun `collectTransform$lambda$2`(bone: CoreGeoBone, vehicle: Hpj11Entity, state: AnimationState) {
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getPrevBarrelRoll(), vehicle.getBarrelRoll()))
   }

   @JvmStatic
   fun `collectTransform$lambda$3`(bone: CoreGeoBone, vehicle: Hpj11Entity, var2: AnimationState) {
      val gunData: GunData = vehicle.getGunData(0)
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
