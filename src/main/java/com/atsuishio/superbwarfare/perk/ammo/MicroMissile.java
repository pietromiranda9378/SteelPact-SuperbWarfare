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

public final class MicroMissile extends AmmoPerk {
   @NotNull
   public static final MicroMissile INSTANCE = new MicroMissile();

   private MicroMissile() {
      super(new AmmoPerk.Builder("micro_missile", Perk.Type.AMMO).speedRate(1.2));
   }

   @Override
   public void modifyProjectile(@NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(entity, "entity");
      entity.setNoGravity(true);
      if (!entity.level().isClientSide) {
         Double var6 = TntBlast.tableCharge("superbwarfare:perk/micro_missile");
         double it = var6.doubleValue();
         int $i$a$_takeIf_MicroMissile$modifyProjectile$base$1 = 0;
         double base = (it > 0.0 ? var6 : null) != null ? it > 0.0 ? var6 : null : TntEquivalents.resolve(entity);
         TntEquivalents.set(entity, base * (0.8 + data.perk.getLevel(this) * 0.1));
      }
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      GunProp.Companion $this$modifyProperty_u24lambda_u241 = GunProp.Companion;
      int $i$a$_with_MicroMissile$modifyProperty$1 = 0;
      GunProp var4 = GunProp.EXPLOSION_DAMAGE;
      modifier.set(var4, modifier.get(var4).doubleValue() * (0.8 + ((GunData)modifier.getData()).perk.getLevel(INSTANCE) * 0.1));
      var4 = GunProp.EXPLOSION_RADIUS;
      modifier.set(var4, modifier.get(var4).doubleValue() * 0.5);
      modifier.set(GunProp.GRAVITY, 0.0);
   }
}
