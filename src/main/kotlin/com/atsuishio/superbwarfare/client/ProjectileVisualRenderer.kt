package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import java.util.UUID
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public interface ProjectileVisualRenderer {
   public abstract fun begin(
      id: UUID,
      nativeRound: Entity?,
      profile: ResolvedProjectileProfile?,
      shotSequence: Long,
      weight: Int,
      age: Int,
      previous: Vec3,
      position: Vec3,
      velocity: Vec3,
      style: ProjectileVisualStyle
   ): ProjectileVisualSeed? {
   }

   public abstract fun advance(id: UUID, previous: Vec3, position: Vec3, velocity: Vec3) {
   }

   public abstract fun end(id: UUID) {
   }

   public abstract fun clear() {
   }
}
