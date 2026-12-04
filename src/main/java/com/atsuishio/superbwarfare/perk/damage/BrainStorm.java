package com.atsuishio.superbwarfare.perk.damage;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.perk.Perk;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class BrainStorm extends Perk {
   @NotNull
   public static final BrainStorm INSTANCE = new BrainStorm();

   private BrainStorm() {
      super("brain_storm", Perk.Type.DAMAGE);
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$-with-BrainStorm$modifyProperty$1 = 0;
      GunProp var4 = GunProp.HEADSHOT;
      modifier.set(var4, modifier.get(var4).doubleValue() + 0.25 * ((GunData)modifier.getData()).perk.getLevel(INSTANCE));
   }
}
