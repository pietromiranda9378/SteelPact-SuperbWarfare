package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Mk82Entity extends AerialBombEntity implements BasicGeoProjectileEntity {
   @Nullable
   private final BasicProjectileAnimationInstance<?> anim;

   public Mk82Entity(@NotNull EntityType<? extends Mk82Entity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.anim = this.level().isClientSide ? new BasicProjectileAnimationInstance((Entity)this, false, 2, null) : null;
      super.noCulling = true;
      this.setExplosionRadiusValue(22.0F);
      this.setExplosionDamageValue(650.0F);
   }

   @Nullable
   public final BasicProjectileAnimationInstance<?> getAnim() {
      return this.anim;
   }

   @Override
   public float getMaxHealth() {
      return 50.0F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return (ResourceLocation)BedrockModelLoader.INSTANCE.getMK_82_MA().getFirst();
   }

   @NotNull
   @Override
   public ResourceLocation getAnimation() {
      return (ResourceLocation)BedrockModelLoader.INSTANCE.getMK_82_MA().getSecond();
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return this.anim;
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
