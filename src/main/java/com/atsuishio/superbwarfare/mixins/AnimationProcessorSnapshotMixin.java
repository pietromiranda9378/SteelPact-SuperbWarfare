package com.atsuishio.superbwarfare.mixins;

import com.google.common.collect.MapMaker;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.state.BoneSnapshot;

@Mixin(value = AnimationProcessor.class, remap = false)
public class AnimationProcessorSnapshotMixin {
   @Unique
   private int sbw$boneRevision;
   @Unique
   private final Map<Map<String, BoneSnapshot>, int[]> sbw$completeSnapshots = new MapMaker().weakKeys().makeMap();

   @Inject(method = {"registerGeoBone", "setActiveModel"}, at = @At("HEAD"))
   private void sbw$bonesChanged(CallbackInfo ci) {
      this.sbw$boneRevision++;
   }

   @Inject(method = "updateBoneSnapshots", at = @At("HEAD"), cancellable = true)
   private void sbw$skipCompleteSnapshots(Map<String, BoneSnapshot> snapshots, CallbackInfoReturnable<Map<String, BoneSnapshot>> cir) {
      int[] complete = this.sbw$completeSnapshots.get(snapshots);
      if (complete != null && complete[0] == this.sbw$boneRevision && snapshots.size() >= complete[1]) {
         cir.setReturnValue(snapshots);
      }
   }

   @Inject(method = "updateBoneSnapshots", at = @At("RETURN"))
   private void sbw$markComplete(Map<String, BoneSnapshot> snapshots, CallbackInfoReturnable<Map<String, BoneSnapshot>> cir) {
      int[] complete = this.sbw$completeSnapshots.computeIfAbsent(snapshots, key -> new int[2]);
      complete[0] = this.sbw$boneRevision;
      complete[1] = snapshots.size();
   }
}
