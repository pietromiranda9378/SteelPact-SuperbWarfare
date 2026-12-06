package com.atsuishio.superbwarfare.client.animation.entity;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation;
import com.maydaymemory.mae.basic.Animation;
import com.maydaymemory.mae.basic.DummyPose;
import com.maydaymemory.mae.basic.Keyframe;
import com.maydaymemory.mae.basic.Pose;
import com.maydaymemory.mae.control.runner.AnimationContext;
import com.maydaymemory.mae.control.runner.AnimationRunner;
import com.maydaymemory.mae.control.runner.IAnimationContext;
import java.util.HashMap;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BasicEntityContext<T extends Entity> {
   @NotNull
   private final T entity;
   @NotNull
   private final HashMap<String, BedrockAnimation> animations;
   private float partialTick;
   @Nullable
   private AnimationRunner animationRunner;

   public BasicEntityContext(@NotNull T entity, @NotNull ResourceLocation location) {
      super();
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(location, "location");
      this.entity = (T)entity;
      this.animations = new HashMap<>();
      List ani = BedrockModelLoader.getAnimations(location);
      Intrinsics.checkNotNull(ani);

      for (BedrockAnimation entry : (java.lang.Iterable<BedrockAnimation>)(ani)) {
         this.animations.put(entry.getName(), entry);
      }
   }

   @NotNull
   public final T getEntity() {
      return this.entity;
   }

   @NotNull
   public final HashMap<String, BedrockAnimation> getAnimations() {
      return this.animations;
   }

   public final float getPartialTick() {
      return this.partialTick;
   }

   public final void setPartialTick(float var1) {
      this.partialTick = var1;
   }

   public final void tick() {
      if (this.animationRunner != null) {
         AnimationRunner var10000 = this.animationRunner;
         Intrinsics.checkNotNull(this.animationRunner);
         var10000.tick();
         var10000 = this.animationRunner;
         Intrinsics.checkNotNull(this.animationRunner);
         Iterable namedSounds = var10000.clip("sound_effects");
         if (namedSounds != null) {
            this.processSounds(namedSounds);
         }
      }
   }

   public final void processSounds(@NotNull Iterable<? extends Keyframe<ResourceLocation>> sounds) {
      Intrinsics.checkNotNullParameter(sounds, "sounds");

      for (Keyframe keyframe : sounds) {
         ResourceLocation soundLocation = (ResourceLocation)keyframe.getValue();
         SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(soundLocation);
         this.entity.level().playSound(null, this.entity.getX(), this.entity.getY(), this.entity.getZ(), soundEvent, this.entity.getSoundSource(), 1.0F, 1.0F);
      }
   }

   public final void playAnimation(@Nullable String animationName, @NotNull AnimationPlayType type) {
      Intrinsics.checkNotNullParameter(type, "type");
      BedrockAnimation animation = this.animations.get(animationName);
      if (animation != null) {
         this.animationRunner = new AnimationRunner((Animation)animation, (IAnimationContext)(new AnimationContext(animation.getSpecifiedEndTimeS())));
         AnimationRunner var10000 = this.animationRunner;
         Intrinsics.checkNotNull(this.animationRunner);
         var10000.setState(type.state());
      }
   }

   @NotNull
   public final Pose getPose() {
      if (this.animationRunner != null) {
         Pose var10000 = this.animationRunner.evaluate();
         if (var10000 != null) {
            return var10000;
         }
      }

      DummyPose var1 = DummyPose.INSTANCE;
      Intrinsics.checkNotNullExpressionValue(DummyPose.INSTANCE, "INSTANCE");
      return (Pose)var1;
   }
}
