package com.atsuishio.superbwarfare.perk.ammo;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class APBullet extends AmmoPerk {
   @NotNull
   public static final APBullet INSTANCE = new APBullet();

   private APBullet() {
      super(new AmmoPerk.Builder("ap_bullet", Perk.Type.AMMO).bypassArmorRate(0.4).damageRate(0.9).speedRate(1.2).slug().rgb(230, 70, 35));
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$_with_APBullet$modifyProperty$1 = 0;
      GunProp var4 = GunProp.BYPASSES_ARMOR;
      modifier.set(var4, modifier.get(var4).doubleValue() + RangesKt.coerceAtLeast(0.0, 0.05 * (((GunData)modifier.getData()).perk.getLevel(INSTANCE) - 1)));
   }
}
