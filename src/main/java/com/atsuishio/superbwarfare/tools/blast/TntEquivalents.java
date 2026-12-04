package com.atsuishio.superbwarfare.tools.blast;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TntEquivalents {
   @NotNull
   public static final TntEquivalents INSTANCE = new TntEquivalents();
   @NotNull
   public static final String NBT_KEY = "SbwTntEquivalentKg";

   private TntEquivalents() {
   }

   @JvmStatic
   public static final double sanitize(double kg) {
      return !Double.isInfinite(kg) && !Double.isNaN(kg) && kg > 0.0 ? RangesKt.coerceAtMost(kg, 100000.0) : 0.0;
   }

   @JvmStatic
   public static final void set(@NotNull Entity entity, double kg) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      entity.getPersistentData().putDouble("SbwTntEquivalentKg", sanitize(kg));
      FastThrowableProjectile var10000 = entity instanceof FastThrowableProjectile ? (FastThrowableProjectile)entity : null;
      if ((entity instanceof FastThrowableProjectile ? (FastThrowableProjectile)entity : null) != null) {
         var10000.farQueryRadiusChanged$superbwarfare();
      }
   }

   @JvmStatic
   @Nullable
   public static final Double explicit(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      CompoundTag data = entity.getPersistentData();
      return data.contains("SbwTntEquivalentKg", 99) ? sanitize(data.getDouble("SbwTntEquivalentKg")) : null;
   }

   @JvmStatic
   public static final double resolve(@Nullable Entity entity) {
      if (entity == null) {
         return 0.0;
      } else {
         Double var10000 = explicit(entity);
         double var1;
         if (var10000 != null) {
            var1 = var10000;
         } else {
            Double var2 = TntDefaults.forEntity(entity);
            var1 = var2 != null ? var2 : 0.0;
         }

         return var1;
      }
   }

   @JvmStatic
   public static final void copy(@NotNull Entity from, @NotNull Entity to) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Double var10000 = explicit(from);
      if (var10000 != null) {
         double it = var10000.doubleValue();
         int $i$a$-let-TntEquivalents$copy$1 = 0;
         set(to, it);
      }
   }

   @JvmStatic
   public static final void stamp(@NotNull Entity entity, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(data, "data");
      set(entity, data.get(GunProp.TNT_EQUIVALENT_KG).doubleValue());
   }
}
