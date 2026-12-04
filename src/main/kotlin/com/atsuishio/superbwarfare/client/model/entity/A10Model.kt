package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.A10Entity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.util.Mth
import software.bernie.geckolib.core.animatable.model.CoreGeoBone
import software.bernie.geckolib.core.animation.AnimationState
import software.bernie.geckolib.core.state.BoneSnapshot

public class A10Model : VehicleModel<A10Entity> {
   public override fun collectTransform(boneName: String): TransformContext<A10Entity>? {
      switch (boneName.hashCode()) {
         case -1206803509:
            if (boneName.equals("missile1")) {
               return A10Model::collectTransform$lambda$14
            }
            break
         case -1206803508:
            if (boneName.equals("missile2")) {
               return A10Model::collectTransform$lambda$15
            }
            break
         case -1206803507:
            if (boneName.equals("missile3")) {
               return A10Model::collectTransform$lambda$16
            }
            break
         case -1206803506:
            if (boneName.equals("missile4")) {
               return A10Model::collectTransform$lambda$17
            }
            break
         case -791575039:
            if (boneName.equals("weiyiL")) {
               return A10Model::collectTransform$lambda$7
            }
            break
         case -791575033:
            if (boneName.equals("weiyiR")) {
               return A10Model::collectTransform$lambda$7
            }
            break
         case -787750207:
            if (boneName.equals("wingLB")) {
               return A10Model::collectTransform$lambda$5
            }
            break
         case -787750191:
            if (boneName.equals("wingLR")) {
               return A10Model::collectTransform$lambda$1
            }
            break
         case -787750021:
            if (boneName.equals("wingRB")) {
               return A10Model::collectTransform$lambda$6
            }
            break
         case -787750005:
            if (boneName.equals("wingRR")) {
               return A10Model::collectTransform$lambda$2
            }
            break
         case -613804039:
            if (boneName.equals("qianzhou2")) {
               return A10Model::collectTransform$lambda$9
            }
            break
         case 3168655:
            if (boneName.equals("gear")) {
               return A10Model::collectTransform$lambda$8
            }
            break
         case 3506402:
            if (boneName.equals("root")) {
               return A10Model::collectTransform$lambda$0
            }
            break
         case 93919695:
            if (boneName.equals("bomb1")) {
               return A10Model::collectTransform$lambda$11
            }
            break
         case 93919696:
            if (boneName.equals("bomb2")) {
               return A10Model::collectTransform$lambda$12
            }
            break
         case 93919697:
            if (boneName.equals("bomb3")) {
               return A10Model::collectTransform$lambda$13
            }
            break
         case 98228355:
            if (boneName.equals("gear2")) {
               return A10Model::collectTransform$lambda$8
            }
            break
         case 98228356:
            if (boneName.equals("gear3")) {
               return A10Model::collectTransform$lambda$8
            }
            break
         case 831030503:
            if (boneName.equals("maingun")) {
               return A10Model::collectTransform$lambda$10
            }
            break
         case 950031193:
            if (boneName.equals("qianzhou")) {
               return A10Model::collectTransform$lambda$9
            }
            break
         case 1349547905:
            if (boneName.equals("wingLR2")) {
               return A10Model::collectTransform$lambda$3
            }
            break
         case 1349553671:
            if (boneName.equals("wingRR2")) {
               return A10Model::collectTransform$lambda$4
            }
         default:
      }

      return null
   }

   public fun shouldHideBomb(vehicle: VehicleEntity, ammo: Int): Boolean {
      val var10000: GunData = vehicle.getGunData("Bomb")
      if (var10000 == null) {
         return false
      } else {
         return var10000.ammo.get() < ammo
      }
   }

   public fun shouldHideMissile(vehicle: VehicleEntity, ammo: Int): Boolean {
      val var10000: GunData = vehicle.getGunData("Missile")
      if (var10000 == null) {
         return false
      } else {
         return var10000.ammo.get() < ammo
      }
   }

   @JvmStatic
   fun `collectTransform$lambda$0`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.getHideForTurretControllerWhileZooming() && vehicle.getWeaponIndex(0) == 2)
   }

   @JvmStatic
   fun `collectTransform$lambda$1`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1LRotO(), vehicle.getFlap1LRot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$2`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1RRotO(), vehicle.getFlap1RRot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$3`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1L2RotO(), vehicle.getFlap1L2Rot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$4`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1R2RotO(), vehicle.getFlap1R2Rot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$5`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(Mth.lerp(state.getPartialTick(), vehicle.getFlap2LRotO(), vehicle.getFlap2LRot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$6`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(Mth.lerp(state.getPartialTick(), vehicle.getFlap2RRotO(), vehicle.getFlap2RRot()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$7`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotY(Mth.clamp(Mth.lerp(state.getPartialTick(), vehicle.getFlap3RotO(), vehicle.getFlap3Rot()), -20.0F, 20.0F) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$8`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotX(vehicle.gearRot(state.getPartialTick()) * (Math.PI / 180.0).toFloat())
   }

   @JvmStatic
   fun `collectTransform$lambda$9`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()))
   }

   @JvmStatic
   fun `collectTransform$lambda$10`(bone: CoreGeoBone, vehicle: A10Entity, state: AnimationState) {
      val var10000: BoneSnapshot = bone.getInitialSnapshot()
      bone.setRotZ(
         (if (var10000 != null) var10000.getRotZ() else 0.0F) + Mth.lerp(state.getPartialTick(), vehicle.getPrevBarrelRoll(), vehicle.getBarrelRoll())
      )
   }

   @JvmStatic
   fun `collectTransform$lambda$11`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideBomb(vehicle, 3))
   }

   @JvmStatic
   fun `collectTransform$lambda$12`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideBomb(vehicle, 2))
   }

   @JvmStatic
   fun `collectTransform$lambda$13`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideBomb(vehicle, 1))
   }

   @JvmStatic
   fun `collectTransform$lambda$14`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideMissile(vehicle, 4))
   }

   @JvmStatic
   fun `collectTransform$lambda$15`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideMissile(vehicle, 3))
   }

   @JvmStatic
   fun `collectTransform$lambda$16`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideMissile(vehicle, 2))
   }

   @JvmStatic
   fun `collectTransform$lambda$17`(`this$0`: A10Model, bone: CoreGeoBone, vehicle: A10Entity, var3: AnimationState) {
      bone.setHidden(`this$0`.shouldHideMissile(vehicle, 1))
   }
}
