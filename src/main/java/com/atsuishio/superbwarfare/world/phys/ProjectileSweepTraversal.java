package com.atsuishio.superbwarfare.world.phys;

import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentationOutcome;
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult;

import java.util.function.Predicate;

public final class ProjectileSweepTraversal {
    private ProjectileSweepTraversal() {
    }

    public static boolean stops(ProjectileImpactResult result) {
        return result.consumesProjectile()
            || result.getDisposition() == ProjectileImpactDisposition.BLOCK
            || result.getDisposition() == ProjectileImpactDisposition.CONSUME
            || result.getPresentationOutcome() == ProjectileImpactPresentationOutcome.RICOCHET;
    }

    public static <T> void visit(Iterable<T> contacts, Predicate<T> continuesAfter, Runnable terminal) {
        for (T contact : contacts) {
            if (!continuesAfter.test(contact)) {
                return;
            }
        }
        terminal.run();
    }
}
