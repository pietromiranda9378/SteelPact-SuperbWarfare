package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.tools.OBB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface ProjectileCollisionTarget {
   boolean usesDetailedProjectileCollision();

   @Nullable
   ProjectileCollisionTarget.Hit clipProjectile(Vec3 var1, Vec3 var2);

   public record Hit(Vec3 point, OBB.Part part) {
   }
}
