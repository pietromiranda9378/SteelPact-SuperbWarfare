package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.mixins.FarTerrainEntityManagerAccessor;
import com.atsuishio.superbwarfare.mixins.FarTerrainServerLevelAccessor;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public final class NativeProjectileSweep {
    private NativeProjectileSweep() {
    }

    public static boolean ordinaryTarget(EntityAccess entry) {
        Class<?> type = entry.getClass();
        return type != ProjectileEntity.class && type != SmallCannonShellEntity.class;
    }

    public static boolean antiAirTarget(EntityAccess entry) {
        return entry instanceof Projectile && !(entry instanceof SmallCannonShellEntity);
    }

    public static boolean finishDryFluidUpdate(Entity entity) {
        Class<?> type = entity.getClass();
        return (type == SmallCannonShellEntity.class || type == ProjectileEntity.class)
            && entity.level() instanceof ServerLevel
            && !entity.isPassenger()
            && !entity.isInFluidType()
            && Float.isFinite(entity.fallDistance);
    }

    public static boolean bodiesAbsent(ServerLevel level, AABB bounds) {
        if (!localSectionsEmpty(level, bounds, false)) {
            return false;
        }
        if (!level.getPartEntities().isEmpty()) {
            for (PartEntity<?> part : level.getPartEntities()) {
                if (part.getBoundingBox().intersects(bounds)) {
                    return false;
                }
            }
        }
        return !ProjectileObbTargets.mayHaveProjectileCandidates(level, bounds);
    }

    public static boolean nativeAntiAirTargetsAbsent(ServerLevel level, AABB bounds) {
        return localSectionsEmpty(level, bounds, true);
    }

    private static boolean localSectionsEmpty(ServerLevel level, AABB bounds, boolean antiAir) {
        if (level instanceof FarTerrainServerLevelAccessor access
            && access.sbw$getEntityManager() instanceof FarTerrainEntityManagerAccessor sections) {
            EntitySectionStorage<?> storage = sections.sbw$sectionStorage();
            return localSectionsEmpty(storage, bounds, antiAir);
        }
        return false;
    }

    static boolean localSectionsEmpty(EntitySectionStorage<?> storage, AABB b, boolean antiAir) {
        if (b.minX < -3.0000016E7 || b.maxX > 3.0000016E7 || b.minZ < -3.0000016E7 || b.maxZ > 3.0000016E7 || b.minY < -8388592.0 || b.maxY > 8388592.0) {
            return false;
        }
        int y0 = SectionPos.posToSectionCoord(b.minY - 4.0);
        if (storage instanceof NativeProjectileSweep.Height height && y0 > height.sbw$highestCandidate(antiAir)) {
            return true;
        }
        int y1 = SectionPos.posToSectionCoord(b.maxY);
        int x0 = SectionPos.posToSectionCoord(b.minX - 2.0);
        int x1 = SectionPos.posToSectionCoord(b.maxX + 2.0);
        int z0 = SectionPos.posToSectionCoord(b.minZ - 2.0);
        int z1 = SectionPos.posToSectionCoord(b.maxZ + 2.0);
        long columns = (x1 - x0 + 1L) * (z1 - z0 + 1L);
        if (columns > 256L || columns * (y1 - y0 + 1L) > 512L) {
            return false;
        }
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    EntitySection<?> section = storage.getSection(SectionPos.asLong(x, y, z));
                    if (section != null
                        && section.getStatus().isAccessible()
                        && (section instanceof NativeProjectileSweep.Section counts ? counts.sbw$hasProjectileCandidate(antiAir) : !section.isEmpty())) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static BlockHitResult miss(Vec3 from, Vec3 to) {
        return BlockHitResult.miss(to, Direction.getNearest(from.x - to.x, from.y - to.y, from.z - to.z), BlockPos.containing(to));
    }

    public static HitResult throwableHit(Entity entity, Predicate<Entity> predicate) {
        if (entity.getClass() == SmallCannonShellEntity.class && entity.level() instanceof ServerLevel level && ProjectileCollisionQueries.inScope(level)) {
            Vec3 from = entity.position();
            Vec3 motion = entity.getDeltaMovement();
            Vec3 to = from.add(motion);
            if (!ProjectileClearTerrain.isClear(level, from, to)) {
                return ProjectileUtil.getHitResultOnMoveVector(entity, predicate);
            }
            AABB bounds = entity.getBoundingBox().expandTowards(motion).inflate(1.0);
            if (bodiesAbsent(level, bounds.inflate(8.0))) {
                OBBHitter.getInstance(entity).sbw$setProjectileContact(null);
                return miss(from, to);
            }
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, entity, from, to, bounds, predicate);
            return hit == null ? miss(from, to) : hit;
        }
        return ProjectileUtil.getHitResultOnMoveVector(entity, predicate);
    }

    public interface Height {
        void sbw$noteCandidateHeight(int sectionY, boolean hasCandidate, boolean antiAir);

        int sbw$highestCandidate(boolean antiAir);
    }

    public interface Section {
        void sbw$bindProjectileSection(NativeProjectileSweep.Height height, int sectionY);

        boolean sbw$hasProjectileCandidate(boolean antiAir);
    }
}
