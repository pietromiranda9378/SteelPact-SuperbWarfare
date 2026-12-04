package com.atsuishio.superbwarfare.world.phys;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.tools.OBB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class ProjectileHitSelection {
    private ProjectileHitSelection() {
    }

    @Nullable
    public static ProjectileCollisionTarget.Hit nearestObb(Iterable<OBB> boxes, Vec3 start, Vec3 end, double inflation) {
        Nearest<OBB> nearest = new Nearest<>(start, Double.MAX_VALUE);
        Vector3d from = OBB.vec3ToVector3d(start);
        Vector3d to = OBB.vec3ToVector3d(end);

        for (OBB original : boxes) {
            OBB box = inflation == 0.0 ? original : original.inflate(inflation);
            Optional<Vector3d> clipped = box.clip(from, to);
            if (clipped.isPresent()) {
                nearest.consider(box, OBB.vector3dToVec3(clipped.get()), box.part);
            }
        }

        return nearest.target() == null ? null : new ProjectileCollisionTarget.Hit(nearest.point(), nearest.part());
    }

    public static <T> void sortFromStart(List<T> hits, Vec3 start, Function<T, Vec3> point) {
        hits.sort(Comparator.comparingDouble(hit -> start.distanceToSqr(point.apply(hit))));
    }

    public static final class Nearest<T> {
        private final Vec3 start;
        private double distanceSquared;
        @Nullable
        private T target;
        @Nullable
        private Vec3 point;
        @Nullable
        private OBB.Part part;

        public Nearest(Vec3 start, double maximumDistanceSquared) {
            this.start = start;
            this.distanceSquared = maximumDistanceSquared;
        }

        public void consider(T candidate, @Nullable Vec3 hitPoint, @Nullable OBB.Part hitPart) {
            if (hitPoint == null) {
                return;
            }
            double distance = this.start.distanceToSqr(hitPoint);
            if (Double.isFinite(distance)
                && distance <= this.distanceSquared
                && this.distanceSquared >= 0.0
                && (this.target == null || distance < this.distanceSquared)) {
                this.target = candidate;
                this.point = hitPoint;
                this.part = hitPart;
                this.distanceSquared = distance;
            }
        }

        @Nullable
        public T target() {
            return this.target;
        }

        @Nullable
        public Vec3 point() {
            return this.point;
        }

        @Nullable
        public OBB.Part part() {
            return this.part;
        }
    }
}
