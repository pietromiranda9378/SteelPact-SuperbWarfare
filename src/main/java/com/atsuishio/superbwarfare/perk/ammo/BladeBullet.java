package com.atsuishio.superbwarfare.perk.ammo;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import java.util.function.Supplier;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.effect.MobEffect;
import org.jetbrains.annotations.NotNull;

public final class BladeBullet extends AmmoPerk {
   @NotNull
   public static final BladeBullet INSTANCE = new BladeBullet();

   private BladeBullet() {
      super(
         new AmmoPerk.Builder("blade_bullet", Perk.Type.AMMO)
            .damageRate(0.6)
            .speedRate(0.8)
            .rgb(180, 75, 136)
            .mobEffect((Supplier<MobEffect>)ModMobEffects.TRAUMA)
      );
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u240 = GunProp.Companion;
      int $i$a$-with-BladeBullet$modifyProperty$1 = 0;
      GunProp var4 = GunProp.BYPASSES_ARMOR;
      modifier.set(var4, modifier.get(var4).doubleValue() - RangesKt.coerceAtLeast(0.0, 1 - 0.05 * (((GunData)modifier.getData()).perk.getLevel(INSTANCE) - 1)));
   }

   @Override
   public int getEffectAmplifier(@NotNull PerkInstance instance) {
      Intrinsics.checkNotNullParameter(instance, "instance");
      return instance.level() / 2;
   }
}
