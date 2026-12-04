package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ClientTerrainImpact {
   @NotNull
   private final ClientLevel level;
   @NotNull
   private final UUID id;
   @NotNull
   private final BlockHitResult hit;
   @NotNull
   private final BlockState state;
   @NotNull
   private final Vec3 incoming;
   @Nullable
   private final Entity projectile;
   @Nullable
   private final ResolvedProjectileProfile profile;
   @NotNull
   private final ProjectileTerrainPayload payload;

   public ClientTerrainImpact(
      @NotNull ClientLevel level,
      @NotNull UUID id,
      @NotNull BlockHitResult hit,
      @NotNull BlockState state,
      @NotNull Vec3 incoming,
      @Nullable Entity projectile,
      @Nullable ResolvedProjectileProfile profile,
      @NotNull ProjectileTerrainPayload payload
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      Intrinsics.checkNotNullParameter(payload, "payload");
      super();
      this.level = level;
      this.id = id;
      this.hit = hit;
      this.state = state;
      this.incoming = incoming;
      this.projectile = projectile;
      this.profile = profile;
      this.payload = payload;
   }

   @NotNull
   public final ClientLevel getLevel() {
      return this.level;
   }

   @NotNull
   public final UUID getId() {
      return this.id;
   }

   @NotNull
   public final BlockHitResult getHit() {
      return this.hit;
   }

   @NotNull
   public final BlockState getState() {
      return this.state;
   }

   @NotNull
   public final Vec3 getIncoming() {
      return this.incoming;
   }

   @Nullable
   public final Entity getProjectile() {
      return this.projectile;
   }

   @Nullable
   public final ResolvedProjectileProfile getProfile() {
      return this.profile;
   }

   @NotNull
   public final ProjectileTerrainPayload getPayload() {
      return this.payload;
   }

   @NotNull
   public final ClientLevel component1() {
      return this.level;
   }

   @NotNull
   public final UUID component2() {
      return this.id;
   }

   @NotNull
   public final BlockHitResult component3() {
      return this.hit;
   }

   @NotNull
   public final BlockState component4() {
      return this.state;
   }

   @NotNull
   public final Vec3 component5() {
      return this.incoming;
   }

   @Nullable
   public final Entity component6() {
      return this.projectile;
   }

   @Nullable
   public final ResolvedProjectileProfile component7() {
      return this.profile;
   }

   @NotNull
   public final ProjectileTerrainPayload component8() {
      return this.payload;
   }

   @NotNull
   public final ClientTerrainImpact copy(
      @NotNull ClientLevel level,
      @NotNull UUID id,
      @NotNull BlockHitResult hit,
      @NotNull BlockState state,
      @NotNull Vec3 incoming,
      @Nullable Entity projectile,
      @Nullable ResolvedProjectileProfile profile,
      @NotNull ProjectileTerrainPayload payload
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      Intrinsics.checkNotNullParameter(payload, "payload");
      return new ClientTerrainImpact(level, id, hit, state, incoming, projectile, profile, payload);
   }

   // $VF: synthetic method
   public static ClientTerrainImpact copy$default(
      ClientTerrainImpact var0,
      ClientLevel var1,
      UUID var2,
      BlockHitResult var3,
      BlockState var4,
      Vec3 var5,
      Entity var6,
      ResolvedProjectileProfile var7,
      ProjectileTerrainPayload var8,
      int var9,
      Object var10
   ) {
      if ((var9 & 1) != 0) {
         var1 = var0.level;
      }

      if ((var9 & 2) != 0) {
         var2 = var0.id;
      }

      if ((var9 & 4) != 0) {
         var3 = var0.hit;
      }

      if ((var9 & 8) != 0) {
         var4 = var0.state;
      }

      if ((var9 & 16) != 0) {
         var5 = var0.incoming;
      }

      if ((var9 & 32) != 0) {
         var6 = var0.projectile;
      }

      if ((var9 & 64) != 0) {
         var7 = var0.profile;
      }

      if ((var9 & 128) != 0) {
         var8 = var0.payload;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientTerrainImpact(level="
         + this.level
         + ", id="
         + this.id
         + ", hit="
         + this.hit
         + ", state="
         + this.state
         + ", incoming="
         + this.incoming
         + ", projectile="
         + this.projectile
         + ", profile="
         + this.profile
         + ", payload="
         + this.payload
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.level.hashCode();
      result = result * 31 + this.id.hashCode();
      result = result * 31 + this.hit.hashCode();
      result = result * 31 + this.state.hashCode();
      result = result * 31 + this.incoming.hashCode();
      result = result * 31 + (this.projectile == null ? 0 : this.projectile.hashCode());
      result = result * 31 + (this.profile == null ? 0 : this.profile.hashCode());
      return result * 31 + this.payload.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientTerrainImpact var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.level, var2.level)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.hit, var2.hit)) {
         return false;
      } else if (!Intrinsics.areEqual(this.state, var2.state)) {
         return false;
      } else if (!Intrinsics.areEqual(this.incoming, var2.incoming)) {
         return false;
      } else if (!Intrinsics.areEqual(this.projectile, var2.projectile)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.profile, var2.profile) ? false : Intrinsics.areEqual(this.payload, var2.payload);
      }
   }
}
