package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionRole;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class VehicleEntityContacts {
   @NotNull
   public static final VehicleEntityContacts INSTANCE = new VehicleEntityContacts();

   private VehicleEntityContacts() {
   }

   @NotNull
   public final List<VehicleEntityContacts.Part> parts(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof VehicleEntity) {
         AircraftCollisionSnapshot bounds = ((VehicleEntity)entity).getAircraftCollisionSnapshot(1.0F);
         if (bounds != null) {
            int $i$a$_let_VehicleEntityContacts$parts$1 = 0;
            Iterable $this$filter$iv = bounds.getParts();
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               AircraftCollisionPart it = (AircraftCollisionPart)element$iv$iv;
               int $i$a$_filter_VehicleEntityContacts$parts$1$1 = 0;
               if (it.getActive()) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            $this$filter$iv = (Iterable & List)destination$iv$iv;
            $i$f$filter = 0;
            destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
            $i$f$filterTo = 0;

            for (Object item$iv$iv : $this$filter$iv) {
               AircraftCollisionPart var30 = (AircraftCollisionPart)item$iv$iv;
               int $i$a$_map_VehicleEntityContacts$parts$1$2 = 0;
               destination$iv$iv.add(
                  new VehicleEntityContacts.Part(
                     var30.toObb$superbwarfare(),
                     var30.getRole() == AircraftCollisionRole.FUSELAGE,
                     var30.getRole() == AircraftCollisionRole.LANDING_GEAR
                        ? VehicleImpactModel.Zone.GEAR
                        : (var30.getWingSide() != 0 ? VehicleImpactModel.Zone.WING : VehicleImpactModel.Zone.BODY)
                  )
               );
            }

            return (List<VehicleEntityContacts.Part>)destination$iv$iv;
         }
      }

      if (entity instanceof OBBEntity && !((OBBEntity)entity).enableAABB()) {
         Iterable $this$map$iv = ((OBBEntity)entity).getOBBs();
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            OBB it = (OBB)item$iv$iv;
            int $i$a$_map_VehicleEntityContacts$parts$2 = 0;
            destination$iv$iv.add(new VehicleEntityContacts.Part(it, true, null, 4, null));
         }

         return (List<VehicleEntityContacts.Part>)destination$iv$iv;
      } else {
         AABB bounds = entity.getBoundingBox();
         OBB.Companion var10004 = OBB.Companion;
         Vec3 var10005 = bounds.getCenter();
         Intrinsics.checkNotNullExpressionValue(var10005, "getCenter(...)");
         Vector3d var32 = var10004.vec3ToVector3d(var10005);
         Vector3d var33 = new Vector3d(bounds.getXsize(), bounds.getYsize(), bounds.getZsize()).mul(0.5);
         Intrinsics.checkNotNullExpressionValue(var33, "mul(...)");
         return CollectionsKt.listOf(new VehicleEntityContacts.Part(new OBB(var32, var33, new Quaterniond(), OBB.Part.BODY), true, null, 4, null));
      }
   }

   @Nullable
   public final VehicleEntityContacts.Contact find(@NotNull VehicleEntity vehicle, @NotNull Entity other, @NotNull Vec3 movement) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(other, "other");
      Intrinsics.checkNotNullParameter(movement, "movement");
      return this.find(this.parts(vehicle), this.parts(other), movement);
   }

   @Nullable
   public final VehicleEntityContacts.Contact find(
      @NotNull List<VehicleEntityContacts.Part> own, @NotNull List<VehicleEntityContacts.Part> other, @NotNull Vec3 movement
   ) {
      Intrinsics.checkNotNullParameter(own, "own");
      Intrinsics.checkNotNullParameter(other, "other");
      Intrinsics.checkNotNullParameter(movement, "movement");
      VehicleEntityContacts.Contact nearest = null;

      for (VehicleEntityContacts.Part first : own) {
         for (VehicleEntityContacts.Part second : other) {
            FixedWingContactSweep.Contact var10000 = this.sweep(first.getBox(), second.getBox(), movement);
            if (var10000 != null) {
               FixedWingContactSweep.Contact hit = var10000;
               if (nearest == null || hit.getFraction() < nearest.getFraction() - 1.0E-8) {
                  nearest = new VehicleEntityContacts.Contact(hit.getFraction(), first.getBody(), second.getBody());
               } else if (Math.abs(hit.getFraction() - nearest.getFraction()) <= 1.0E-8) {
                  nearest = VehicleEntityContacts.Contact.copy$default(
                     nearest, 0.0, nearest.getOwnBody() || first.getBody(), nearest.getOtherBody() || second.getBody(), 1, null
                  );
               }
            }
         }
      }

      return nearest;
   }

   @Nullable
   public final VehicleEntityContacts.Impact impact(
      @NotNull List<VehicleEntityContacts.Part> own, @NotNull List<VehicleEntityContacts.Part> other, @NotNull Vec3 relativeMovement
   ) {
      Intrinsics.checkNotNullParameter(own, "own");
      Intrinsics.checkNotNullParameter(other, "other");
      Intrinsics.checkNotNullParameter(relativeMovement, "relativeMovement");
      double overlapDepth = -1.0;
      Vec3 overlapNormal = Vec3.ZERO;
      HashSet overlapOwn = new HashSet();
      HashSet overlapOther = new HashSet();
      double fraction = Double.POSITIVE_INFINITY;
      Vec3 sweepNormal = Vec3.ZERO;
      HashSet sweepOwn = new HashSet();
      HashSet sweepOther = new HashSet();

      for (VehicleEntityContacts.Part first : own) {
         for (VehicleEntityContacts.Part second : other) {
            FixedWingContactSweep.Contact var10000 = this.sweep(first.getBox(), second.getBox(), relativeMovement);
            if (var10000 != null) {
               FixedWingContactSweep.Contact hit = var10000;
               if (hit.getInitiallyOverlapping()) {
                  overlapOwn.add(first.getZone());
                  overlapOther.add(second.getZone());
                  if (hit.getPenetrationDepth() > overlapDepth) {
                     overlapDepth = hit.getPenetrationDepth();
                     overlapNormal = hit.getNormal();
                  }
               } else if (hit.getFraction() < fraction - 1.0E-8) {
                  fraction = hit.getFraction();
                  sweepNormal = hit.getNormal();
                  sweepOwn.clear();
                  sweepOther.clear();
                  sweepOwn.add(first.getZone());
                  sweepOther.add(second.getZone());
               } else if (Math.abs(hit.getFraction() - fraction) <= 1.0E-8) {
                  sweepOwn.add(first.getZone());
                  sweepOther.add(second.getZone());
               }
            }
         }
      }

      if (overlapDepth >= 0.0 && overlapNormal.lengthSqr() > 1.0E-12) {
         Intrinsics.checkNotNull(overlapNormal);
         return new VehicleEntityContacts.Impact(0.0, overlapNormal, RangesKt.coerceAtLeast(overlapDepth, 1.0E-4), overlapOwn, overlapOther);
      } else if (!Double.isInfinite(fraction) && !Double.isNaN(fraction) && sweepNormal.lengthSqr() > 1.0E-12) {
         Intrinsics.checkNotNull(sweepNormal);
         return new VehicleEntityContacts.Impact(fraction, sweepNormal, 0.0, sweepOwn, sweepOther);
      } else {
         return null;
      }
   }

   @Nullable
   public final FixedWingContactSweep.Contact sweep(@NotNull OBB first, @NotNull OBB second, @NotNull Vec3 movement) {
      Intrinsics.checkNotNullParameter(first, "first");
      Intrinsics.checkNotNullParameter(second, "second");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Quaterniond inverse = new Quaterniond((Quaterniondc)second.rotation()).conjugate();
      Vector3d center = inverse.transform(new Vector3d((Vector3dc)first.center).sub((Vector3dc)second.center));
      Quaterniond rotation = new Quaterniond((Quaterniondc)inverse).mul((Quaterniondc)first.rotation());
      Intrinsics.checkNotNull(center);
      Vector3d var10003 = new Vector3d((Vector3dc)first.extents());
      Intrinsics.checkNotNull(rotation);
      OBB relative = new OBB(center, var10003, rotation, OBB.Part.BODY);
      Vector3d localMotion = inverse.transform(new Vector3d(movement.x, movement.y, movement.z));
      Vector3d extents = second.extents();
      FixedWingContactSweep.Contact var10000 = new FixedWingContactSweep.Body(relative)
         .sweep(new Vec3(localMotion.x, localMotion.y, localMotion.z), new AABB(-extents.x, -extents.y, -extents.z, extents.x, extents.y, extents.z));
      if (var10000 == null) {
         return null;
      } else {
         FixedWingContactSweep.Contact hit = var10000;
         Vector3d normal = second.rotation().transform(new Vector3d(hit.getNormal().x, hit.getNormal().y, hit.getNormal().z));
         return FixedWingContactSweep.Contact.copy$default(hit, 0.0, new Vec3(normal.x, normal.y, normal.z), false, 0.0, 13, null);
      }
   }

      public static final class Contact {
      private final double fraction;
      private final boolean ownBody;
      private final boolean otherBody;

      public Contact(double fraction, boolean ownBody, boolean otherBody) {
         this.fraction = fraction;
         this.ownBody = ownBody;
         this.otherBody = otherBody;
      }

      public final double getFraction() {
         return this.fraction;
      }

      public final boolean getOwnBody() {
         return this.ownBody;
      }

      public final boolean getOtherBody() {
         return this.otherBody;
      }

      public final double component1() {
         return this.fraction;
      }

      public final boolean component2() {
         return this.ownBody;
      }

      public final boolean component3() {
         return this.otherBody;
      }

      @NotNull
      public final VehicleEntityContacts.Contact copy(double fraction, boolean ownBody, boolean otherBody) {
         return new VehicleEntityContacts.Contact(fraction, ownBody, otherBody);
      }

      // $VF: synthetic method
      public static VehicleEntityContacts.Contact copy$default(
         VehicleEntityContacts.Contact var0, double var1, boolean var3, boolean var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.fraction;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.ownBody;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.otherBody;
         }

         return var0.copy(var1, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contact(fraction=" + this.fraction + ", ownBody=" + this.ownBody + ", otherBody=" + this.otherBody + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.fraction);
         result = result * 31 + Boolean.hashCode(this.ownBody);
         return result * 31 + Boolean.hashCode(this.otherBody);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleEntityContacts.Contact var2)) {
            return false;
         } else if (Double.compare(this.fraction, var2.fraction) != 0) {
            return false;
         } else {
            return this.ownBody != var2.ownBody ? false : this.otherBody == var2.otherBody;
         }
      }
   }

      public static final class Impact {
      private final double fraction;
      @NotNull
      private final Vec3 normal;
      private final double depth;
      @NotNull
      private final Set<VehicleImpactModel.Zone> ownZones;
      @NotNull
      private final Set<VehicleImpactModel.Zone> otherZones;

      public Impact(
         double fraction,
         @NotNull Vec3 normal,
         double depth,
         @NotNull Set<? extends VehicleImpactModel.Zone> ownZones,
         @NotNull Set<? extends VehicleImpactModel.Zone> otherZones
      ) {
         super();
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(ownZones, "ownZones");
         Intrinsics.checkNotNullParameter(otherZones, "otherZones");
         this.fraction = fraction;
         this.normal = normal;
         this.depth = depth;
         this.ownZones = (Set<Zone>)(Object)(Set<Zone>)(Object)(ownZones);
         this.otherZones = (Set<Zone>)(Object)(Set<Zone>)(Object)(otherZones);
      }

      public final double getFraction() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 getNormal() {
         return this.normal;
      }

      public final double getDepth() {
         return this.depth;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> getOwnZones() {
         return this.ownZones;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> getOtherZones() {
         return this.otherZones;
      }

      public final double component1() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 component2() {
         return this.normal;
      }

      public final double component3() {
         return this.depth;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> component4() {
         return this.ownZones;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> component5() {
         return this.otherZones;
      }

      @NotNull
      public final VehicleEntityContacts.Impact copy(
         double fraction,
         @NotNull Vec3 normal,
         double depth,
         @NotNull Set<? extends VehicleImpactModel.Zone> ownZones,
         @NotNull Set<? extends VehicleImpactModel.Zone> otherZones
      ) {
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(ownZones, "ownZones");
         Intrinsics.checkNotNullParameter(otherZones, "otherZones");
         return new VehicleEntityContacts.Impact(fraction, normal, depth, ownZones, otherZones);
      }

      // $VF: synthetic method
      public static VehicleEntityContacts.Impact copy$default(
         VehicleEntityContacts.Impact var0, double var1, Vec3 var3, double var4, Set var6, Set var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.fraction;
         }

         if ((var8 & 2) != 0) {
            var3 = var0.normal;
         }

         if ((var8 & 4) != 0) {
            var4 = var0.depth;
         }

         if ((var8 & 8) != 0) {
            var6 = var0.ownZones;
         }

         if ((var8 & 16) != 0) {
            var7 = var0.otherZones;
         }

         return var0.copy(var1, var3, var4, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Impact(fraction="
            + this.fraction
            + ", normal="
            + this.normal
            + ", depth="
            + this.depth
            + ", ownZones="
            + this.ownZones
            + ", otherZones="
            + this.otherZones
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.fraction);
         result = result * 31 + this.normal.hashCode();
         result = result * 31 + Double.hashCode(this.depth);
         result = result * 31 + this.ownZones.hashCode();
         return result * 31 + this.otherZones.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleEntityContacts.Impact var2)) {
            return false;
         } else if (Double.compare(this.fraction, var2.fraction) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.normal, var2.normal)) {
            return false;
         } else if (Double.compare(this.depth, var2.depth) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ownZones, var2.ownZones) ? false : Intrinsics.areEqual(this.otherZones, var2.otherZones);
         }
      }
   }

      public static final class Part {
      @NotNull
      private final OBB box;
      private final boolean body;
      @NotNull
      private final VehicleImpactModel.Zone zone;

      public Part(@NotNull OBB box, boolean body, @NotNull VehicleImpactModel.Zone zone) {
         super();
         Intrinsics.checkNotNullParameter(box, "box");
         Intrinsics.checkNotNullParameter(zone, "zone");
         this.box = box;
         this.body = body;
         this.zone = zone;
      }

      // $VF: synthetic method
      public Part(OBB var1, boolean var2, VehicleImpactModel.Zone var3, int var4, DefaultConstructorMarker var5) {
      this(var1, var2, ((var4 & 4) != 0 ? (VehicleImpactModel.Zone.BODY) : var3));
   }

      @NotNull
      public final OBB getBox() {
         return this.box;
      }

      public final boolean getBody() {
         return this.body;
      }

      @NotNull
      public final VehicleImpactModel.Zone getZone() {
         return this.zone;
      }

      @NotNull
      public final OBB component1() {
         return this.box;
      }

      public final boolean component2() {
         return this.body;
      }

      @NotNull
      public final VehicleImpactModel.Zone component3() {
         return this.zone;
      }

      @NotNull
      public final VehicleEntityContacts.Part copy(@NotNull OBB box, boolean body, @NotNull VehicleImpactModel.Zone zone) {
         Intrinsics.checkNotNullParameter(box, "box");
         Intrinsics.checkNotNullParameter(zone, "zone");
         return new VehicleEntityContacts.Part(box, body, zone);
      }

      // $VF: synthetic method
      public static VehicleEntityContacts.Part copy$default(
         VehicleEntityContacts.Part var0, OBB var1, boolean var2, VehicleImpactModel.Zone var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.box;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.body;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.zone;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Part(box=" + this.box + ", body=" + this.body + ", zone=" + this.zone + ")";
      }

      @Override
      public int hashCode() {
         int result = this.box.hashCode();
         result = result * 31 + Boolean.hashCode(this.body);
         return result * 31 + this.zone.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleEntityContacts.Part var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.box, var2.box)) {
            return false;
         } else {
            return this.body != var2.body ? false : this.zone == var2.zone;
         }
      }
   }
}
