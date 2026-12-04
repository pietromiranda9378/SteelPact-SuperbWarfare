package com.atsuishio.superbwarfare.perk.damage;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class FairMeans extends Perk {
   @NotNull
   public static final FairMeans INSTANCE = new FairMeans();

   private FairMeans() {
      super("fair_means", Perk.Type.DAMAGE);
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      CompoundTag var10000 = ((GunData)modifier.getData()).perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
         int $i$a$-with-FairMeans$modifyProperty$1 = 0;
         if (tag.getBoolean("FairMeans")) {
            GunProp var5 = GunProp.DAMAGE;
            modifier.set(var5, modifier.get(var5).doubleValue() * (1.5 + 0.225 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE)));
         } else {
            GunProp var6 = GunProp.DAMAGE;
            modifier.set(var6, modifier.get(var6).doubleValue() * (0.2 + 0.04 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE)));
         }
      }
   }

   @Override
   public void onHurtEntity(float damage, @NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity target, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(source, "source");
      CompoundTag var10000 = data.perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         if (data.get(GunProp.BYPASSES_ARMOR).doubleValue() > 0.0) {
            if (source.is(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)) {
               tag.putBoolean("FairMeans", !tag.getBoolean("FairMeans"));
            }
         } else if (source.is(ModTags.DamageTypes.PROJECTILE)) {
            tag.putBoolean("FairMeans", !tag.getBoolean("FairMeans"));
         }
      }
   }
}
