package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ProjectileVisualRenderer {
   @Nullable
   ProjectileVisualSeed begin(
      @NotNull UUID var1,
      @Nullable Entity var2,
      @Nullable ResolvedProjectileProfile var3,
      long var4,
      int var6,
      int var7,
      @NotNull Vec3 var8,
      @NotNull Vec3 var9,
      @NotNull Vec3 var10,
      @NotNull ProjectileVisualStyle var11
   );

   void advance(@NotNull UUID var1, @NotNull Vec3 var2, @NotNull Vec3 var3, @NotNull Vec3 var4);

   void end(@NotNull UUID var1);

   void clear();
}
