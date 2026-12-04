package com.atsuishio.superbwarfare.perk.functional;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.Perk;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class PowerfulCooler extends Perk {
   @NotNull
   public static final PowerfulCooler INSTANCE = new PowerfulCooler();

   private PowerfulCooler() {
      super("powerful_cooler", Perk.Type.FUNCTIONAL);
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$-with-PowerfulCooler$modifyProperty$1 = 0;
      GunProp var4 = GunProp.NATURAL_COOLDOWN;
      modifier.set(var4, modifier.get(var4).doubleValue() * (1 + 0.05 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE)));
      var4 = GunProp.HEAT_PER_SHOOT;
      modifier.set(var4, modifier.get(var4).doubleValue() * (1 - 0.02 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE)));
   }
}
