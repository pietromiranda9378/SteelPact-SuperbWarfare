package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Kv16Entity extends GeoVehicleEntity {
   public Kv16Entity(@NotNull EntityType<Kv16Entity> type, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, world);
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      Level level = living != null ? living.level() : null;
      Vec3 pos = level instanceof ServerLevel ? this.getShootPos((Entity)living, 1.0F) : null;
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (result.isAccepted() && level instanceof ServerLevel && pos != null) {
         ServerLevel var10000 = (ServerLevel)level;
         SimpleParticleType var10001 = ParticleTypes.CLOUD;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
         ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.002, true);
      }

      return result;
   }
}
