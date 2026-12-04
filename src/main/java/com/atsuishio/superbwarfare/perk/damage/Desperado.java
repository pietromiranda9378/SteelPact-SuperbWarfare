package com.atsuishio.superbwarfare.perk.damage;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Desperado extends Perk {
   @NotNull
   public static final Desperado INSTANCE = new Desperado();

   private Desperado() {
      super("desperado", Perk.Type.DAMAGE);
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      CompoundTag var10000 = ((GunData)modifier.getData()).perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         if (tag.getInt("DesperadoTimePost") > 0) {
            GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
            int $i$a$_with_Desperado$modifyProperty$1 = 0;
            modifier.set(GunProp.RPM, (int)(modifier.get(GunProp.RPM).doubleValue() * (1.285 + 0.015 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE))));
         }
      }
   }

   @Override
   public void tick(@NotNull GunData data, @NotNull PerkInstance instance, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      data.perk.reduceCooldown(this, "DesperadoTime");
      data.perk.reduceCooldown(this, "DesperadoTimePost");
   }

   @Override
   public void onKill(@NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity target, @NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(source, "source");
      if (DamageTypeTool.isHeadshotDamage(source)) {
         CompoundTag var10000 = data.perk.getTag(this);
         if (var10000 != null) {
            var10000.putInt("DesperadoTime", 90 + instance.level() * 10);
         }
      }
   }

   @Override
   public void preReload(@NotNull GunData data, @NotNull PerkInstance instance, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      CompoundTag var10000 = data.perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         int time = tag.getInt("DesperadoTime");
         if (time > 0) {
            tag.remove("DesperadoTime");
            tag.putBoolean("Desperado", true);
         } else {
            tag.remove("Desperado");
         }
      }
   }

   @Override
   public void postReload(@NotNull GunData data, @NotNull PerkInstance instance, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      CompoundTag var10000 = data.perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         if (tag.getBoolean("Desperado")) {
            tag.putInt("DesperadoTimePost", 110 + instance.level() * 10);
         }
      }
   }
}
