package com.atsuishio.superbwarfare.api.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.FiredVisualMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PacketDistributor.PacketTarget;
import net.minecraftforge.network.PacketDistributor.TargetPoint;
import org.jetbrains.annotations.NotNull;

public final class FiredVisualRecords {
   @NotNull
   public static final FiredVisualRecords INSTANCE = new FiredVisualRecords();
   private static final double FALLBACK_TRACKING_RADIUS = 128.0;
   private static final UUID serverSessionId = UUID.randomUUID();
   @NotNull
   private static final AtomicLong nextSequence = new AtomicLong();

   private FiredVisualRecords() {
   }

   @JvmStatic
   public static final void publish(@NotNull ShootParameters parameters, @NotNull ShotResult result) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.isAccepted()) {
         ResourceLocation var12 = null;
         Entity shooter = parameters.shooter;
         Entity var10000 = parameters.ammoSupplier;
         if (parameters.ammoSupplier == null) {
            var10000 = shooter;
         }

         Entity source;
         ResourceLocation profileId;
         label68: {
            source = var10000;
            profileId = result.getProjectileProfileId();
            ResolvedProjectileProfile var10 = ProjectileProfiles.resolve(profileId);
            if (var10 != null) {
               ProjectileCombatDescriptor var11 = var10.getCombat();
               if (var11 != null) {
                  var12 = var11.getWeaponId();
                  if (var12 != null) {
                     break label68;
                  }
               }
            }

            var12 = ResourceLocation.tryParse(parameters.data.id);
         }

         ResourceLocation weaponId = var12;
         if (FiredVisualInterests.hasInterest(new FiredVisualInterestContext(weaponId, profileId))) {
            Vec3 var13 = result.getMuzzlePosition();
            if (var13 == null) {
               var13 = parameters.shootPosition;
            }

            Vec3 ballisticPosition = var13;
            Vec3 var14 = result.getDirection();
            if (var14 == null) {
               var14 = parameters.shootDirection;
            }

            Vec3 ballisticDirection = var14;
            FiredVisualRecord var15;
            UUID var10002 = serverSessionId;
            Intrinsics.checkNotNullExpressionValue(serverSessionId, "serverSessionId");
            long var10003 = nextSequence.incrementAndGet();
            int var10004 = source != null ? source.getId() : -1;
            UUID var10005 = source != null ? source.getUUID() : null;
            int var10006 = shooter != null ? shooter.getId() : -1;
            UUID var10007 = shooter != null ? shooter.getUUID() : null;
            List var10012 = result.getSpawnedProjectileIds();
            Vec3 var10013 = parameters.effectPosition();
            if (parameters.effectPosition() == null) {
               var10013 = ballisticPosition;
            }

            Vec3 var10014 = parameters.effectDirection();
            if (parameters.effectDirection() == null) {
               var10014 = ballisticDirection;
            }

            var15 = new FiredVisualRecord(
               var10002,
               var10003,
               var10004,
               var10005,
               var10006,
               var10007,
               weaponId,
               profileId,
               ballisticPosition,
               ballisticDirection,
               var10012,
               var10013,
               var10014,
               FiredVisualFrameReference.Companion.from(parameters.frameReference()),
               FlightRoundVisuals.INSTANCE.capture(source instanceof VehicleEntity ? (VehicleEntity)source : null, result.getSpawnedProjectileIds())
            );
            FiredVisualRecord record = var15;
            PacketTarget target = source != null
               ? PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> FiredVisualRecords.publish$lambda$0(source))
               : PacketDistributor.NEAR.with(() -> FiredVisualRecords.publish$lambda$1(ballisticPosition, parameters));
            Intrinsics.checkNotNull(target);
            MinecraftUtil.sendPacketTo(target, new FiredVisualMessage(record));
         }
      }
   }

   private static final Entity publish$lambda$0(Entity $source) {
      return $source;
   }

   private static final TargetPoint publish$lambda$1(Vec3 $ballisticPosition, ShootParameters $parameters) {
      Intrinsics.checkNotNullParameter($ballisticPosition, "$ballisticPosition");
      Intrinsics.checkNotNullParameter($parameters, "$parameters");
      return new TargetPoint($ballisticPosition.x, $ballisticPosition.y, $ballisticPosition.z, 128.0, $parameters.level.dimension());
   }
}
