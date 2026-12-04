package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import java.util.UUID
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

public data class ClientTerrainImpact(level: ClientLevel,
   id: UUID,
   hit: BlockHitResult,
   state: BlockState,
   incoming: Vec3,
   projectile: Entity?,
   profile: ResolvedProjectileProfile?,
   payload: ProjectileTerrainPayload
) {
   public final val level: ClientLevel
   public final val id: UUID
   public final val hit: BlockHitResult
   public final val state: BlockState
   public final val incoming: Vec3
   public final val projectile: Entity?
   public final val profile: ResolvedProjectileProfile?
   public final val payload: ProjectileTerrainPayload

   init {
      this.level = level
      this.id = id
      this.hit = hit
      this.state = state
      this.incoming = incoming
      this.projectile = projectile
      this.profile = profile
      this.payload = payload
   }

   public operator fun component1(): ClientLevel {
      return this.level
   }

   public operator fun component2(): UUID {
      return this.id
   }

   public operator fun component3(): BlockHitResult {
      return this.hit
   }

   public operator fun component4(): BlockState {
      return this.state
   }

   public operator fun component5(): Vec3 {
      return this.incoming
   }

   public operator fun component6(): Entity? {
      return this.projectile
   }

   public operator fun component7(): ResolvedProjectileProfile? {
      return this.profile
   }

   public operator fun component8(): ProjectileTerrainPayload {
      return this.payload
   }

   public fun copy(
      level: ClientLevel = this.level,
      id: UUID = this.id,
      hit: BlockHitResult = this.hit,
      state: BlockState = this.state,
      incoming: Vec3 = this.incoming,
      projectile: Entity? = this.projectile,
      profile: ResolvedProjectileProfile? = this.profile,
      payload: ProjectileTerrainPayload = this.payload
   ): ClientTerrainImpact {
      return ClientTerrainImpact(level, id, hit, state, incoming, projectile, profile, payload)
   }

   public override fun toString(): String {
      return "ClientTerrainImpact(level=${this.level}, id=${this.id}, hit=${this.hit}, state=${this.state}, incoming=${this.incoming}, projectile=${this.projectile}, profile=${this.profile}, payload=${this.payload})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (((this.level.hashCode() * 31 + this.id.hashCode()) * 31 + this.hit.hashCode()) * 31 + this.state.hashCode()) * 31
                                    + this.incoming.hashCode()
                              )
                              * 31
                           + (if (this.projectile == null) 0 else this.projectile.hashCode())
                     )
                     * 31
                  + (if (this.profile == null) 0 else this.profile.hashCode())
            )
            * 31
         + this.payload.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is ClientTerrainImpact) {
         return false
      } else {
         val var2: ClientTerrainImpact = other as ClientTerrainImpact
         if (!(this.level == (other as ClientTerrainImpact).level)) {
            return false
         } else if (!(this.id == var2.id)) {
            return false
         } else if (!(this.hit == var2.hit)) {
            return false
         } else if (!(this.state == var2.state)) {
            return false
         } else if (!(this.incoming == var2.incoming)) {
            return false
         } else if (!(this.projectile == var2.projectile)) {
            return false
         } else if (!(this.profile == var2.profile)) {
            return false
         } else {
            return this.payload == var2.payload
         }
      }
   }
}
