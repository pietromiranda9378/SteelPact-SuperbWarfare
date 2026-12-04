package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleOperatorPose;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.curio.ParachuteItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
   @Shadow
   @Final
   public ModelPart leftArm;
   @Shadow
   @Final
   public ModelPart rightArm;
   @Shadow
   @Final
   public ModelPart leftLeg;
   @Shadow
   @Final
   public ModelPart rightLeg;
   @Shadow
   @Final
   public ModelPart body;
   @Shadow
   @Final
   public ModelPart head;
   @Shadow
   @Final
   public ModelPart hat;
   @Unique
   private final VehicleOperatorPose.State superbwarfare$operatorPose = new VehicleOperatorPose.State();
   @Unique
   private boolean superbwarfare$lowMountedPose;

   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
   private void restoreOperatorPose(
      LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, CallbackInfo ci
   ) {
      this.superbwarfare$operatorPose.restore(this.body, this.head, this.hat, this.leftArm, this.rightArm);
      if (this.superbwarfare$lowMountedPose) {
         this.body.y -= 10.0F;
         this.head.y -= 10.0F;
         this.hat.y -= 10.0F;
         this.leftArm.y -= 10.0F;
         this.rightArm.y -= 10.0F;
         this.leftLeg.y -= 10.0F;
         this.rightLeg.y -= 10.0F;
         this.superbwarfare$lowMountedPose = false;
      }
   }

   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
   private void setupAnim(
      LivingEntity livingEntity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci
   ) {
      if (ParachuteItem.isParachuteOpen(livingEntity)) {
         this.leftArm.xRot = (float) -Math.PI;
         this.rightArm.xRot = (float) -Math.PI;
         this.leftArm.yRot = (float) (-Math.PI / 12);
         this.rightArm.yRot = (float) (Math.PI / 12);
         this.leftLeg.xRot = 0.0F;
         this.rightLeg.xRot = 0.0F;
         this.leftLeg.yRot = 0.0F;
         this.rightLeg.yRot = 0.0F;
         this.body.xRot = 0.0F;
         this.body.yRot = 0.0F;
         this.body.zRot = 0.0F;
      }

      if (livingEntity.getVehicle() instanceof VehicleEntity vehicle) {
         int index = vehicle.getSeatIndex(livingEntity);
         List<SeatInfo> seats = vehicle.computed().seats();
         if (index >= seats.size() || index < 0) {
            return;
         }

         SeatInfo seat = seats.get(index);
         if (seat.pose.equals("Pilot")) {
            this.head.xRot = 0.0F;
            this.head.yRot = 0.0F;
            this.head.zRot = 0.0F;
            this.hat.xRot = 0.0F;
            this.hat.yRot = 0.0F;
            this.hat.zRot = 0.0F;
            this.rightArm.xRot = -0.9599311F;
            this.rightArm.yRot = (float) (-Math.PI / 12);
            this.rightArm.zRot = (float) (-Math.PI / 6);
         }

         if (seat.pose.equals("Tow")) {
            this.head.xRot = 0.0F;
            this.hat.xRot = 0.0F;
            this.leftArm.yRot = (float) (Math.PI / 4);
            this.leftArm.xRot = -2.0071287F;
            this.rightArm.yRot = 0.43633232F;
            this.rightArm.xRot = -2.0071287F;
         }

         if (seat.pose.equals("Climb")) {
            this.leftArm.xRot = (float) (-Math.PI * 5.0 / 8.0);
            this.rightArm.xRot = (float) (-Math.PI * 5.0 / 8.0);
         }

         if (seat.pose.equals("MountedLowSeated")) {
            this.body.y += 10.0F;
            this.head.y += 10.0F;
            this.hat.y += 10.0F;
            this.leftArm.y += 10.0F;
            this.rightArm.y += 10.0F;
            this.leftLeg.y += 10.0F;
            this.rightLeg.y += 10.0F;
            this.superbwarfare$lowMountedPose = true;
            this.leftLeg.xRot = this.rightLeg.xRot = (float) (-Math.PI / 2);
            this.leftLeg.yRot = 0.12F;
            this.rightLeg.yRot = -0.12F;
            this.leftLeg.zRot = this.rightLeg.zRot = 0.0F;
            this.leftArm.xRot = this.rightArm.xRot = (float) (-Math.PI / 3);
            this.leftArm.yRot = this.rightArm.yRot = this.leftArm.zRot = this.rightArm.zRot = 0.0F;
         }

         if (seat.pose.equals("Crouch")) {
            this.body.xRot = 0.5F;
            this.body.y = 3.2F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            this.rightArm.y = 5.2F;
            this.leftArm.y = 5.2F;
            this.rightLeg.xRot = 0.0F;
            this.leftLeg.xRot = 0.0F;
            this.rightLeg.yRot = 0.0F;
            this.leftLeg.yRot = 0.0F;
            this.rightLeg.zRot = 0.0F;
            this.leftLeg.zRot = 0.0F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 12.2F;
            this.leftLeg.y = 12.2F;
            this.head.y = 4.2F;
            this.hat.y = 4.2F;
         }

         if (seat.pose.equals("Stand")) {
            this.leftLeg.xRot = 0.0F;
            this.leftLeg.yRot = 0.0F;
            this.leftLeg.zRot = 0.0F;
            this.rightLeg.xRot = 0.0F;
            this.rightLeg.yRot = 0.0F;
            this.rightLeg.zRot = 0.0F;
         }

         if (seat.pose.equals("MachineGunStand")) {
            int x = -90;
            this.leftArm.xRot = x * (float) (Math.PI / 180.0);
            this.leftArm.yRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.rightArm.xRot = x * (float) (Math.PI / 180.0);
            this.rightArm.yRot = 0.0F;
            this.rightArm.zRot = 0.0F;
            this.leftLeg.xRot = 0.0F;
            this.leftLeg.yRot = 0.0F;
            this.leftLeg.zRot = 0.0F;
            this.rightLeg.xRot = 0.0F;
            this.rightLeg.yRot = 0.0F;
            this.rightLeg.zRot = 0.0F;
            VehicleOperatorPose.apply(
               livingEntity,
               vehicle,
               seat,
               ageInTicks - livingEntity.tickCount,
               this.body,
               this.head,
               this.hat,
               this.leftArm,
               this.rightArm,
               this.superbwarfare$operatorPose
            );
         }
      }

      if (livingEntity.getMainHandItem().getItem() instanceof GunItem && livingEntity.getPose() == Pose.SWIMMING && !livingEntity.isSwimming()) {
         this.hat.xRot = (livingEntity.getViewXRot(1.0F) - 90.0F) * (float) (Math.PI / 180.0);
         this.head.xRot = (livingEntity.getViewXRot(1.0F) - 90.0F) * (float) (Math.PI / 180.0);
         this.hat.yRot = 0.0F;
         this.head.yRot = 0.0F;
         this.leftArm.xRot = (-180.0F + livingEntity.getViewXRot(1.0F)) * (float) (Math.PI / 180.0);
         this.rightArm.xRot = (-180.0F + livingEntity.getViewXRot(1.0F)) * (float) (Math.PI / 180.0);
         this.leftArm.yRot = 0.0F;
         this.rightArm.yRot = 0.0F;
         this.leftArm.zRot = (float) (-Math.PI / 6);
         this.rightArm.zRot = 0.0F;
         this.rightArm.x = -3.0F;
         this.leftArm.x = 3.0F;
      }
   }
}
