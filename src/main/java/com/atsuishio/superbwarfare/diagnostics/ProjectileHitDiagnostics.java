package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class ProjectileHitDiagnostics {
    @Nullable
    public static volatile ProjectileHitDiagnostics.Listener listener;

    private ProjectileHitDiagnostics() {
    }

    @Nullable
    public static ProjectileCollisionTarget.Hit query(
        Entity projectile,
        Entity target,
        String path,
        Vec3 start,
        Vec3 end,
        @Nullable ProjectileCollisionTarget.Hit hit
    ) {
        ProjectileHitDiagnostics.Listener observer = listener;
        if (observer != null) {
            observer.contact(projectile, target, path, hit);
        }

        if (EliteDiagnostics.isEnabled(target.level())) {
            EliteDiagnostics.record(
                target,
                "hitreg",
                "contact_query",
                "projectile",
                projectile.getUUID(),
                "projectile_type",
                projectile.getType(),
                "path",
                path,
                "start",
                start,
                "end",
                end,
                "velocity",
                projectile.getDeltaMovement(),
                "target_position",
                target.position(),
                "target_velocity",
                target.getDeltaMovement(),
                "target_yaw",
                target.getYRot(),
                "target_pitch",
                target.getXRot(),
                "hit",
                hit != null,
                "point",
                hit == null ? null : hit.point(),
                "part",
                hit == null ? null : hit.part()
            );
        }

        return hit;
    }

    public interface Listener {
        void contact(Entity projectile, Entity target, String path, @Nullable ProjectileCollisionTarget.Hit hit);
    }
}
