package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSurface;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftTerrainContactQuery {
   @NotNull
   public static final AircraftTerrainContactQuery INSTANCE = new AircraftTerrainContactQuery();
   private static final double GEAR_FLOOR_TOLERANCE_BLOCKS = 0.15;
   private static final double GEAR_EMBEDDED_LIFT_BLOCKS = 0.5;
   private static final double GEAR_REST_TOLERANCE_BLOCKS = 1.0E-4;

   private AircraftTerrainContactQuery() {
   }

   @NotNull
   public final AircraftTerrainMotionSolver.Query resolve(
      @NotNull FixedWingContactSweep.Body body,
      @NotNull OBB box,
      boolean gear,
      @NotNull Vec3 movement,
      @NotNull AABB obstacle,
      @NotNull FixedWingContactSweep.Contact raw,
      @NotNull List<? extends AABB> terrain,
      @NotNull FixedWingContactSurface.Budget budget
   ) {
      Intrinsics.checkNotNullParameter(body, "body");
      Intrinsics.checkNotNullParameter(box, "box");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(obstacle, "obstacle");
      Intrinsics.checkNotNullParameter(raw, "raw");
      Intrinsics.checkNotNullParameter(terrain, "terrain");
      Intrinsics.checkNotNullParameter(budget, "budget");
      if (gear && box.extents().lengthSquared() == 0.0) {
         Vec3 point = body.getBounds().getCenter().add(movement.scale(raw.getFraction()));
         double[] minimum = new double[]{point.x, point.y, point.z};
         double[] coordinates = minimum;
         double[] maximum = new double[]{obstacle.minX, obstacle.minY, obstacle.minZ};
         minimum = maximum;
         double[] normal = new double[]{obstacle.maxX, obstacle.maxY, obstacle.maxZ};
         maximum = normal;
         Vec3 normalx = null;
         double speed = 0.0;

         for (int axis = 0; axis < 3; axis++) {
            Boolean[] admitted = new Boolean[]{false, true};

            for (boolean positive : CollectionsKt.listOf(admitted)) {
               double plane = positive ? maximum[axis] : minimum[axis];
               if (!(Math.abs(coordinates[axis] - plane) > 1.0E-6)) {
                  double sign = positive ? 1.0 : -1.0;
                  Vec3 candidate = new Vec3(axis == 0 ? sign : 0.0, axis == 1 ? sign : 0.0, axis == 2 ? sign : 0.0);
                  double closing = -movement.dot(candidate);
                  if (!(closing <= 1.0E-9) && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(candidate, box)) {
                     boolean exposed = true;

                     for (AABB neighbor : terrain) {
                        if (neighbor != obstacle) {
                           budget.setRemaining(budget.getRemaining() + -1);
                           if (budget.getRemaining() < 0) {
                              return new AircraftTerrainMotionSolver.Query(null, true, false);
                           }

                           double[] high = new double[]{neighbor.minX, neighbor.minY, neighbor.minZ};
                           double[] low = high;
                           double[] crosses = new double[]{neighbor.maxX, neighbor.maxY, neighbor.maxZ};
                           double[] highx = crosses;
                           boolean crossesx = positive
                              ? high[axis] <= plane + 1.0E-7 && crosses[axis] > plane + 1.0E-7
                              : crosses[axis] >= plane - 1.0E-7 && high[axis] < plane - 1.0E-7;
                           if (crossesx) {
                              Iterable $this$all$iv = (Iterable)(new IntRange(0, 2));
                              int $i$f$all = 0;
                              boolean var10000;
                              if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                                 var10000 = true;
                              } else {
                                 Iterator var34 = $this$all$iv.iterator();

                                 while (true) {
                                    if (!var34.hasNext()) {
                                       var10000 = true;
                                       break;
                                    }

                                    int element$iv = ((IntIterator)var34).nextInt();
                                    int $i$a$_all_AircraftTerrainContactQuery$resolve$1 = 0;
                                    if (element$iv != axis
                                       && (!(coordinates[element$iv] > low[element$iv] + 1.0E-7) || !(coordinates[element$iv] < highx[element$iv] - 1.0E-7))) {
                                       var10000 = false;
                                       break;
                                    }
                                 }
                              }

                              if (var10000) {
                                 exposed = false;
                                 break;
                              }
                           }
                        }
                     }

                     if (exposed && closing > speed) {
                        normalx = candidate;
                        speed = closing;
                     }
                  }
               }
            }
         }

         if (normalx != null) {
            return new AircraftTerrainMotionSolver.Query(FixedWingContactSweep.Contact.copy$default(raw, 0.0, normalx, false, 0.0, 13, null), true, true);
         }

         if (!raw.getInitiallyOverlapping()) {
            return new AircraftTerrainMotionSolver.Query(null, true, true);
         }
      }

      if (gear && box.extents().lengthSquared() == 0.0 && raw.getInitiallyOverlapping()) {
         Vec3 point = body.getBounds().getCenter();
         double depth = obstacle.maxY - point.y;
         boolean exposed = (0.0 <= depth ? depth <= 0.5 : false)
            && movement.y <= 0.0
            && (depth > 1.0E-7 || movement.y < -1.0E-9)
            && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(new Vec3(0.0, 1.0, 0.0), box);
         if (exposed) {
            for (AABB neighborx : terrain) {
               if (neighborx != obstacle) {
                  budget.setRemaining(budget.getRemaining() + -1);
                  if (budget.getRemaining() < 0) {
                     return new AircraftTerrainMotionSolver.Query(null, true, false);
                  }

                  if (point.x >= neighborx.minX
                     && point.x <= neighborx.maxX
                     && point.z >= neighborx.minZ
                     && point.z <= neighborx.maxZ
                     && neighborx.minY <= obstacle.maxY + 1.0E-7
                     && neighborx.maxY > obstacle.maxY + 1.0E-7) {
                     exposed = false;
                     break;
                  }
               }
            }
         }

         return new AircraftTerrainMotionSolver.Query(
            exposed ? FixedWingContactSweep.Contact.copy$default(raw, 0.0, new Vec3(0.0, 1.0, 0.0), false, depth, 5, null) : null, true, true
         );
      } else {
         double floorDepth = obstacle.maxY - body.getBounds().minY;
         boolean embeddedGearFloor = gear
            && raw.getInitiallyOverlapping()
            && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(new Vec3(0.0, 1.0, 0.0), box)
            && ((-1.0E-7 <= floorDepth ? floorDepth <= 0.15 : false) || raw.getNormal().y > 0.5 && (-1.0E-7 <= floorDepth ? floorDepth <= 0.5 : false));
         FixedWingContactSurface.Result surface = FixedWingContactSurface.INSTANCE
            .resolve(body, movement, obstacle, raw, terrain, budget, gear, embeddedGearFloor);
         Vec3 var56 = surface.getNormal();
         if (var56 == null) {
            return new AircraftTerrainMotionSolver.Query(null, gear, surface.getComplete());
         } else {
            Vec3 normal = var56;
            boolean lifted = embeddedGearFloor && normal.y > 0.5;
            double depth = lifted ? RangesKt.coerceAtLeast(floorDepth, 0.0) : raw.getPenetrationDepth();
            boolean leavingShallowFloor = lifted && floorDepth <= 1.0E-4 && movement.dot(normal) >= -1.0E-9;
            boolean admitted = (!gear || AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(normal, box))
               && !leavingShallowFloor
               && (depth > 1.0E-7 || movement.dot(normal) < -1.0E-9);
            return new AircraftTerrainMotionSolver.Query(
               admitted ? FixedWingContactSweep.Contact.copy$default(raw, 0.0, normal, false, depth, 5, null) : null, gear, surface.getComplete()
            );
         }
      }
   }

   public final boolean preferred(
      @NotNull FixedWingContactSweep.Contact contact, boolean gear, @Nullable FixedWingContactSweep.Contact previous, boolean previousGear
   ) {
      Intrinsics.checkNotNullParameter(contact, "contact");
      return previous == null
         || contact.getFraction() < previous.getFraction() - 1.0E-8
         || Math.abs(contact.getFraction() - previous.getFraction()) <= 1.0E-8 && !gear && previousGear;
   }
}
