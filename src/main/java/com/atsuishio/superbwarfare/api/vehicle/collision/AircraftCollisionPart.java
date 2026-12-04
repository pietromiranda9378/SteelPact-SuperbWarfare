package com.atsuishio.superbwarfare.api.vehicle.collision;

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

public final class AircraftCollisionPart {
   @NotNull
   private final AircraftCollisionRole role;
   private final boolean active;
   @NotNull
   private final Vec3 center;
   @NotNull
   private final Vec3 halfExtents;
   private final int wingSide;
   private final boolean onSection;
   @NotNull
   private final Quaterniond orientation;
   @NotNull
   private final List<Vec3> worldVertices;
   @NotNull
   private final AABB worldBounds;

   public AircraftCollisionPart(
      @NotNull AircraftCollisionRole role,
      boolean active,
      @NotNull Vec3 center,
      @NotNull Vec3 halfExtents,
      @NotNull Quaterniond rotation,
      int wingSide,
      boolean onSection
   ) {
      Intrinsics.checkNotNullParameter(role, "role");
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(halfExtents, "halfExtents");
      Intrinsics.checkNotNullParameter(rotation, "rotation");
      super();
      this.role = role;
      this.active = active;
      this.center = center;
      this.halfExtents = halfExtents;
      this.wingSide = wingSide;
      this.onSection = onSection;
      this.orientation = new Quaterniond((Quaterniondc)rotation);
      Iterable $this$map$iv = (Iterable)(new IntRange(0, 7));
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;
      Iterator it = $this$map$iv.iterator();

      while (it.hasNext()) {
         int item$iv$iv = ((IntIterator)it).nextInt();
         int $i$a$_map_AircraftCollisionPart$worldVertices$1 = 0;
         Vector3d local = new Vector3d(
            (item$iv$iv & 1) == 0 ? -this.halfExtents.x : this.halfExtents.x,
            (item$iv$iv & 2) == 0 ? -this.halfExtents.y : this.halfExtents.y,
            (item$iv$iv & 4) == 0 ? -this.halfExtents.z : this.halfExtents.z
         );
         this.orientation.transform(local);
         destination$iv$iv.add(new Vec3(local.x + this.center.x, local.y + this.center.y, local.z + this.center.z));
      }

      List var10001 = Collections.unmodifiableList((List)destination$iv$iv);
      Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableList(...)");
      this.worldVertices = var10001;
      Iterable var8 = this.worldVertices;
      Iterator var50 = var8.iterator();
      if (!var50.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 itx = (Vec3)var50.next();
         int $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
         double var67 = itx.x;

         while (var50.hasNext()) {
            Vec3 itxx = (Vec3)var50.next();
            int $i$a$_minOf_AircraftCollisionPart$worldBounds$1x = 0;
            double bits = itxx.x;
            var67 = Math.min(var67, bits);
         }

         var8 = this.worldVertices;
         Iterator var51 = var8.iterator();
         if (!var51.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 itxx = (Vec3)var51.next();
            $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
            double var68 = itxx.y;

            while (var51.hasNext()) {
               Vec3 itxxx = (Vec3)var51.next();
               int $i$a$_minOf_AircraftCollisionPart$worldBounds$2 = 0;
               double var85 = itxxx.y;
               var68 = Math.min(var68, var85);
            }

            var8 = this.worldVertices;
            Iterator var52 = var8.iterator();
            if (!var52.hasNext()) {
               throw new NoSuchElementException();
            } else {
               Vec3 itxxx = (Vec3)var52.next();
               $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
               double var69 = itxxx.z;

               while (var52.hasNext()) {
                  Vec3 itxxxx = (Vec3)var52.next();
                  int $i$a$_minOf_AircraftCollisionPart$worldBounds$3 = 0;
                  double var86 = itxxxx.z;
                  var69 = Math.min(var69, var86);
               }

               var8 = this.worldVertices;
               Iterator var53 = var8.iterator();
               if (!var53.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  Vec3 itxxxx = (Vec3)var53.next();
                  $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
                  double var70 = itxxxx.x;

                  while (var53.hasNext()) {
                     Vec3 itxxxxx = (Vec3)var53.next();
                     int $i$a$_maxOf_AircraftCollisionPart$worldBounds$4 = 0;
                     double var87 = itxxxxx.x;
                     var70 = Math.max(var70, var87);
                  }

                  var8 = this.worldVertices;
                  Iterator var54 = var8.iterator();
                  if (!var54.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     Vec3 itxxxxx = (Vec3)var54.next();
                     $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
                     double var71 = itxxxxx.y;

                     while (var54.hasNext()) {
                        Vec3 itxxxxxx = (Vec3)var54.next();
                        int $i$a$_maxOf_AircraftCollisionPart$worldBounds$5 = 0;
                        double var88 = itxxxxxx.y;
                        var71 = Math.max(var71, var88);
                     }

                     var8 = this.worldVertices;
                     Iterator var55 = var8.iterator();
                     if (!var55.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        Vec3 itxxxxxx = (Vec3)var55.next();
                        $i$a$_minOf_AircraftCollisionPart$worldBounds$1 = 0;
                        double var72 = itxxxxxx.z;

                        while (var55.hasNext()) {
                           Vec3 itxxxxxxx = (Vec3)var55.next();
                           int $i$a$_maxOf_AircraftCollisionPart$worldBounds$6 = 0;
                           double var89 = itxxxxxxx.z;
                           var72 = Math.max(var72, var89);
                        }

                        this.worldBounds = new AABB(var67, var68, var69, var70, var71, var72);
                     }
                  }
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public AircraftCollisionPart(
      AircraftCollisionRole var1, boolean var2, Vec3 var3, Vec3 var4, Quaterniond var5, int var6, boolean var7, int var8, DefaultConstructorMarker var9
   ) {
      if ((var8 & 32) != 0) {
         var6 = 0;
      }

      if ((var8 & 64) != 0) {
         var7 = false;
      }

      this(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   public final AircraftCollisionRole getRole() {
      return this.role;
   }

   public final boolean getActive() {
      return this.active;
   }

   public final int getWingSide() {
      return this.wingSide;
   }

   public final boolean getOnSection() {
      return this.onSection;
   }

   @NotNull
   public final List<Vec3> getWorldVertices() {
      return this.worldVertices;
   }

   @NotNull
   public final AABB getWorldBounds() {
      return this.worldBounds;
   }

   @NotNull
   public final OBB toObb$superbwarfare() {
      return new OBB(
         new Vector3d(this.center.x, this.center.y, this.center.z),
         new Vector3d(this.halfExtents.x, this.halfExtents.y, this.halfExtents.z),
         new Quaterniond((Quaterniondc)this.orientation),
         OBB.Part.BODY
      );
   }

   @NotNull
   public final OBBInfo toTerrainInfo$superbwarfare() {
      OBBInfo var1 = new OBBInfo();
      int $i$a$_apply_AircraftCollisionPart$toTerrainInfo$1 = 0;
      var1.setSize(this.halfExtents);
      var1.setLandingGear(this.role == AircraftCollisionRole.LANDING_GEAR);
      var1.getOBB().center.set(this.center.x, this.center.y, this.center.z);
      var1.getOBB().updateRotation(this.orientation);
      return var1;
   }

   @Nullable
   public final Vec3 clip$superbwarfare(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      OBB box = this.toObb$superbwarfare();
      return box.contains(start)
         ? start
         : box.clip(new Vector3d(start.x, start.y, start.z), new Vector3d(end.x, end.y, end.z)).map(AircraftCollisionPart::clip$lambda$9).orElse(null);
   }

   private static final Vec3 clip$lambda$8(Vector3d it) {
      return new Vec3(it.x, it.y, it.z);
   }

   private static final Vec3 clip$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Vec3)$tmp0.invoke(p0);
   }
}
