package com.atsuishio.superbwarfare.perk.ammo;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class IncendiaryBullet extends AmmoPerk {
   @NotNull
   public static final IncendiaryBullet INSTANCE = new IncendiaryBullet();

   private IncendiaryBullet() {
      super(
         new AmmoPerk.Builder("incendiary_bullet", Perk.Type.AMMO)
            .bypassArmorRate(-0.4)
            .damageRate(0.7)
            .speedRate(0.75)
            .slug()
            .rgb(230, 131, 65)
            .mobEffect((Supplier<MobEffect>)ModMobEffects.BURN)
      );
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$_with_IncendiaryBullet$modifyProperty$1 = 0;
      modifier.set(GunProp.VELOCITY, ((GunData)modifier.getData()).isShotgun() ? 4.5 : modifier.get(GunProp.VELOCITY).doubleValue());
   }

   @Override
   public int getEffectDuration(@NotNull PerkInstance instance) {
      Intrinsics.checkNotNullParameter(instance, "instance");
      return 60 + 20 * instance.level();
   }

   @Override
   public void modifyProjectile(@NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(entity, "entity");
      super.modifyProjectile(data, instance, entity);
      if (entity instanceof ProjectileEntity) {
         ((ProjectileEntity)entity).fireBullet(instance.level(), data.isShotgun());
      }
   }
}
