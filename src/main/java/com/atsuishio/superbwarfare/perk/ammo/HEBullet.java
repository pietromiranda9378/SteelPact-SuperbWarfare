package com.atsuishio.superbwarfare.perk.ammo;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class HEBullet extends AmmoPerk {
   @NotNull
   public static final HEBullet INSTANCE = new HEBullet();

   private HEBullet() {
      super(new AmmoPerk.Builder("he_bullet", Perk.Type.AMMO).bypassArmorRate(-0.3).damageRate(0.5).speedRate(0.85).slug().rgb(240, 20, 10));
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$_with_HEBullet$modifyProperty$1 = 0;
      modifier.set(
         GunProp.EXPLOSION_DAMAGE, 0.9 * modifier.get(GunProp.DAMAGE).doubleValue() * 2 * (1 + 0.1 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE))
      );
      modifier.set(GunProp.EXPLOSION_RADIUS, 1.7 + 0.3 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE));
   }

   @Override
   public void modifyProjectile(@NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(entity, "entity");
      super.modifyProjectile(data, instance, entity);
      if (!entity.level().isClientSide) {
         TntEquivalents.set(entity, TntBlast.tableCharge("superbwarfare:perk/he_bullet"));
      }
   }
}
