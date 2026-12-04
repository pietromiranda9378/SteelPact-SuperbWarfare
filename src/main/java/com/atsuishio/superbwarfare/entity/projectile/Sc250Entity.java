package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Sc250Entity extends AerialBombEntity implements BasicGeoProjectileEntity {
   public Sc250Entity(@NotNull EntityType<? extends Sc250Entity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      super.noCulling = true;
      this.setExplosionRadiusValue(20.0F);
      this.setExplosionDamageValue(500.0F);
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getSC_250_MODEL();
   }

   @Nullable
   @Override
   public ResourceLocation getAnimation() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimation(this);
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this);
   }

   @Nullable
   @Override
   public ResourceLocation getEmissiveTexture() {
      return BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this);
   }

   @Override
   public int getHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this);
   }

   @Override
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }
}
