package com.atsuishio.superbwarfare.perk.ammo;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class PhasePenetratingBullet extends AmmoPerk {
   @NotNull
   public static final PhasePenetratingBullet INSTANCE = new PhasePenetratingBullet();

   private PhasePenetratingBullet() {
      super(new AmmoPerk.Builder("phase_penetrating_bullet", Perk.Type.AMMO).speedRate(1.1).rgb(255, 255, 255));
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$-with-PhasePenetratingBullet$modifyProperty$1 = 0;
      GunProp var4 = GunProp.DAMAGE;
      modifier.set(var4, modifier.get(var4).doubleValue() * (0.2 + 0.04 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE)));
   }

   @Override
   public void modifyProjectile(@NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(entity, "entity");
      super.modifyProjectile(data, instance, entity);
      if (entity instanceof ProjectileEntity) {
         ((ProjectileEntity)entity).setPenetrating(true);
      }
   }
}
