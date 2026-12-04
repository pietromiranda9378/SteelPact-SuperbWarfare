package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class AircraftDebrisMotion {
   @NotNull
   public static final AircraftDebrisMotion.Companion Companion = new AircraftDebrisMotion.Companion(null);
   @NotNull
   private final Vec3 spin;
   private final double phase;
   private final double gravity;
   private final int bounceLimit;
   @Nullable
   private final Vec3 halfExtents;
   @NotNull
   private final WreckDebrisPhysics.Rest rest;
   private final double friction;
   private final double airDrag;
   private final int groundLife;
   private final int maxAge;
   @NotNull
   private Vec3 previousPosition;
   @NotNull
   private Vec3 position;
   @NotNull
   private Vec3 velocity;
   @NotNull
   private Quaternionf previousOrientation;
   @NotNull
   private Quaternionf orientation;
   private boolean grounded;
   private int age;
   private int groundedTicks;
   private int bounces;
   private boolean impacted;
   @Nullable
   private Vec3 scrapePoint;
   @Nullable
   private Vec3 previousScrapePoint;
   private double scrapeRadius;
   private double slideDistance;
   private double maxPenetration;
   private int pinnedTicks;
   private int restAge;
   private float tipRate;
   private boolean rolling;
   @Nullable
   private Vec3 lastLean;
   private int quietTicks;
   @NotNull
   private final List<Vec3> supports;
   @NotNull
   private final List<Vec3> sweepSamples;
   public static final double BURIED = Double.NEGATIVE_INFINITY;

   public AircraftDebrisMotion(
      @NotNull Vec3 position,
      @NotNull Vec3 velocity,
      @NotNull Quaternionf orientation,
      @NotNull Vec3 spin,
      double phase,
      double gravity,
      int bounceLimit,
      @Nullable Vec3 halfExtents,
      @NotNull WreckDebrisPhysics.Rest rest,
      double friction,
      double airDrag,
      int groundLife,
      int maxAge
   ) {
      AircraftDebrisMotion var10000;
      List var10001;
      label20: {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(orientation, "orientation");
         Intrinsics.checkNotNullParameter(spin, "spin");
         Intrinsics.checkNotNullParameter(rest, "rest");
         super();
         this.spin = spin;
         this.phase = phase;
         this.gravity = gravity;
         this.bounceLimit = bounceLimit;
         this.halfExtents = halfExtents;
         this.rest = rest;
         this.friction = friction;
         this.airDrag = airDrag;
         this.groundLife = groundLife;
         this.maxAge = maxAge;
         this.previousPosition = position;
         this.position = position;
         this.velocity = velocity;
         this.previousOrientation = new Quaternionf((Quaternionfc)orientation);
         this.orientation = new Quaternionf((Quaternionfc)orientation);
         this.restAge = -1;
         var10000 = this;
         if (this.halfExtents != null) {
            Vec3 it = this.halfExtents;
            int $i$a$-let-AircraftDebrisMotion$supports$1 = 0;
            var10001 = Companion.samples(it, 2);
            var10000 = this;
            if (var10001 != null) {
               break label20;
            }
         }

         var10001 = CollectionsKt.listOf(Vec3.ZERO);
      }

      Iterable var10002;
      label15: {
         var10000.supports = var10001;
         var10000 = this;
         var10001 = CollectionsKt.listOf(Vec3.ZERO);
         if (this.halfExtents != null) {
            Vec3 var23 = this.halfExtents;
            Collection var21 = var10001;
            int $i$a$-let-AircraftDebrisMotion$sweepSamples$1 = 0;
            List var22 = Companion.samples(var23, 3);
            var10000 = this;
            var10001 = var21;
            if (var22 != null) {
               var10002 = var22;
               break label15;
            }
         }

         var10002 = CollectionsKt.emptyList();
      }

      var10000.sweepSamples = CollectionsKt.plus(var10001, var10002);
   }

   // $VF: synthetic method
   public AircraftDebrisMotion(
      Vec3 var1,
      Vec3 var2,
      Quaternionf var3,
      Vec3 var4,
      double var5,
      double var7,
      int var9,
      Vec3 var10,
      WreckDebrisPhysics.Rest var11,
      double var12,
      double var14,
      int var16,
      int var17,
      int var18,
      DefaultConstructorMarker var19
   ) {
      if ((var18 & 32) != 0) {
         var7 = 0.024516625;
      }

      if ((var18 & 64) != 0) {
         var9 = 0;
      }

      if ((var18 & 128) != 0) {
         var10 = null;
      }

      if ((var18 & 256) != 0) {
         var11 = WreckDebrisPhysics.Rest.ANY;
      }

      if ((var18 & 512) != 0) {
         var12 = 0.55;
      }

      if ((var18 & 1024) != 0) {
         var14 = 0.998;
      }

      if ((var18 & 2048) != 0) {
         var16 = 200;
      }

      if ((var18 & 4096) != 0) {
         var17 = 1200;
      }

      this(var1, var2, var3, var4, var5, var7, var9, var10, var11, var12, var14, var16, var17);
   }

   @NotNull
   public final Vec3 getPreviousPosition() {
      return this.previousPosition;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @NotNull
   public final Vec3 getVelocity() {
      return this.velocity;
   }

   @NotNull
   public final Quaternionf getPreviousOrientation() {
      return this.previousOrientation;
   }

   @NotNull
   public final Quaternionf getOrientation() {
      return this.orientation;
   }

   public final boolean getGrounded() {
      return this.grounded;
   }

   public final int getAge() {
      return this.age;
   }

   public final int getGroundedTicks() {
      return this.groundedTicks;
   }

   public final int getBounces() {
      return this.bounces;
   }

   public final boolean getImpacted() {
      return this.impacted;
   }

   @Nullable
   public final Vec3 getScrapePoint() {
      return this.scrapePoint;
   }

   @Nullable
   public final Vec3 getPreviousScrapePoint() {
      return this.previousScrapePoint;
   }

   public final double getScrapeRadius() {
      return this.scrapeRadius;
   }

   public final double getSlideDistance() {
      return this.slideDistance;
   }

   public final double getMaxPenetration() {
      return this.maxPenetration;
   }

   public final int getPinnedTicks() {
      return this.pinnedTicks;
   }

   public final int getRestAge() {
      return this.restAge;
   }

   public final boolean getExpired() {
      return this.groundedTicks >= this.groundLife || this.age >= this.maxAge;
   }

   @NotNull
   public final List<Vec3> getSupports() {
      return this.supports;
   }

   @NotNull
   public final List<Vec3> getSweepSamples() {
      return this.sweepSamples;
   }

   @NotNull
   public final Vec3 offset(@NotNull Vec3 local, @NotNull Quaternionf rotation) {
      Intrinsics.checkNotNullParameter(local, "local");
      Intrinsics.checkNotNullParameter(rotation, "rotation");
      Vector3f turned = rotation.transform(new Vector3f((float)local.x, (float)local.y, (float)local.z));
      return new Vec3(turned.x, turned.y, turned.z);
   }

   // $VF: synthetic method
   public static Vec3 offset$default(AircraftDebrisMotion var0, Vec3 var1, Quaternionf var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = var0.orientation;
      }

      return var0.offset(var1, var2);
   }

   @Nullable
   public final AircraftDebrisMotion.Contact sweep(
      @NotNull Vec3 from, @NotNull Vec3 to, @NotNull Function2<? super Vec3, ? super Vec3, AircraftDebrisMotion.Contact> cast
   ) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(cast, "cast");
      Iterable $this$mapNotNull$iv = this.sweepSamples;
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         Vec3 local = (Vec3)element$iv$iv$iv;
         int $i$a$-mapNotNull-AircraftDebrisMotion$sweep$1 = 0;
         Vec3 offset = offset$default(this, local, null, 2, null);
         Vec3 sampleFrom = from.add(offset);
         Vec3 sampleTo = to.add(offset);
         Intrinsics.checkNotNull(sampleFrom);
         Intrinsics.checkNotNull(sampleTo);
         AircraftDebrisMotion.Contact var10000 = (AircraftDebrisMotion.Contact)cast.invoke(sampleFrom, sampleTo);
         if (var10000 != null) {
            AircraftDebrisMotion.Contact it = var10000;
            int $i$a$-let-AircraftDebrisMotion$sweep$1$1 = 0;
            var10000 = new AircraftDebrisMotion.Contact;
            Vec3 var10002 = it.getPosition().subtract(offset);
            Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
            Vec3 var10003 = it.getNormal();
            Vec3 var10004 = it.getPoint();
            if (var10004 == null) {
               var10004 = it.getPosition();
            }

            var10000./* $VF: Unable to resugar constructor */<init>(var10002, var10003, var10004, it.fractionAlong(sampleFrom, sampleTo));
         } else {
            var10000 = null;
         }

         if (var10000 != null) {
            Object it$iv$iv = var10000;
            int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      $this$mapNotNull$iv = (Iterable & List)destination$iv$iv;
      $i$f$mapNotNull = 0;
      Iterator iterator$iv = $this$mapNotNull$iv.iterator();
      Object var36;
      if (!iterator$iv.hasNext()) {
         var36 = null;
      } else {
         destination$iv$iv = (Collection)iterator$iv.next();
         if (!iterator$iv.hasNext()) {
            var36 = destination$iv$iv;
         } else {
            AircraftDebrisMotion.Contact it = (AircraftDebrisMotion.Contact)destination$iv$iv;
            int $i$a$-minByOrNull-AircraftDebrisMotion$sweep$2 = 0;
            double minValue$iv = it.fractionAlong(from, to);

            do {
               Object e$iv = iterator$iv.next();
               AircraftDebrisMotion.Contact itx = (AircraftDebrisMotion.Contact)e$iv;
               int $i$a$-minByOrNull-AircraftDebrisMotion$sweep$2x = 0;
               double v$iv = itx.fractionAlong(from, to);
               if (Double.compare(minValue$iv, v$iv) > 0) {
                  destination$iv$iv = (Collection)e$iv;
                  minValue$iv = v$iv;
               }
            } while (iterator$iv.hasNext());

            var36 = destination$iv$iv;
         }
      }

      return (AircraftDebrisMotion.Contact)var36;
   }

   @JvmOverloads
   public final void separate(@NotNull Vec3 offset, @NotNull Vec3 normal, @NotNull Vec3 referenceVelocity, double velocityShare) {
      Intrinsics.checkNotNullParameter(offset, "offset");
      Intrinsics.checkNotNullParameter(normal, "normal");
      Intrinsics.checkNotNullParameter(referenceVelocity, "referenceVelocity");
      this.position = this.position.add(offset);
      double relInto = this.velocity.subtract(referenceVelocity).dot(normal);
      if (relInto < 0.0) {
         this.velocity = this.velocity.subtract(normal.scale(relInto * velocityShare));
      }

      this.quietTicks = 0;
   }

   // $VF: synthetic method
   public static void separate$default(AircraftDebrisMotion var0, Vec3 var1, Vec3 var2, Vec3 var3, double var4, int var6, Object var7) {
      if ((var6 & 4) != 0) {
         var3 = Vec3.ZERO;
      }

      if ((var6 & 8) != 0) {
         var4 = 1.0;
      }

      var0.separate(var1, var2, var3, var4);
   }

   public final void placeOn(@NotNull AircraftDebrisMotion.Surface surface, int climb) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      this.depenetrate(surface, climb);
      this.previousPosition = this.position;
   }

   // $VF: synthetic method
   public static void placeOn$default(AircraftDebrisMotion var0, AircraftDebrisMotion.Surface var1, int var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 4;
      }

      var0.placeOn(var1, var2);
   }

   public final void tick(
      @NotNull Function2<? super Vec3, ? super Vec3, AircraftDebrisMotion.Contact> collision, @Nullable AircraftDebrisMotion.Surface surface
   ) {
      Intrinsics.checkNotNullParameter(collision, "collision");
      this.previousPosition = this.position;
      this.previousOrientation.set((Quaternionfc)this.orientation);
      this.previousScrapePoint = this.scrapePoint;
      this.scrapePoint = null;
      int wasGrounded = this.age++;
      if (this.impacted) {
         wasGrounded = this.groundedTicks++;
      }

      boolean wasGroundedx = this.grounded;
      this.grounded = false;
      this.velocity = this.velocity.scale(this.airDrag);
      if (wasGroundedx) {
         this.velocity = WreckDebrisPhysics.INSTANCE.slide(this.velocity, this.friction, this.gravity);
      }

      this.velocity = this.velocity.add(0.0, -this.gravity, 0.0);
      Vec3 start = this.position;
      double requested = this.velocity.horizontalDistance();
      Vec3 groundNormal = null;
      Vec3 remaining = this.velocity;

      for (int sweep = 0; sweep < 3; sweep++) {
         Vec3 target = this.position.add(remaining);
         Vec3 var10001 = this.position;
         Intrinsics.checkNotNull(target);
         AircraftDebrisMotion.Contact contact = (AircraftDebrisMotion.Contact)collision.invoke(var10001, target);
         if (contact == null) {
            this.position = target;
            break;
         }

         this.impacted = true;
         Vec3 normal = contact.getNormal().normalize();
         double fraction = contact.fractionAlong(this.position, target);
         boolean floor = normal.y > 0.5;
         if (!floor && Math.abs(normal.y) < 0.5 && surface != null && (wasGroundedx || this.grounded)) {
            Intrinsics.checkNotNull(normal);
            Double rise = this.stepRise(contact, normal, surface);
            if (rise != null) {
               this.position = contact.getPosition().add(normal.scale(0.003)).add(0.0, rise, 0.0);
               this.velocity = this.velocity.scale(0.9);
               remaining = this.velocity.scale(1 - fraction);
               if (remaining.lengthSqr() < 1.0E-10) {
                  break;
               }
               continue;
            }
         }

         double into = this.velocity.dot(normal);
         this.position = contact.getPosition().add(normal.scale(floor ? -0.18 : 0.003));
         if (into < 0.0) {
            if (!floor || !wasGroundedx && !this.grounded) {
               WreckDebrisPhysics var50 = WreckDebrisPhysics.INSTANCE;
               Vec3 var10002 = this.velocity;
               Intrinsics.checkNotNull(normal);
               var10001 = var50.deflect(var10002, normal);
            } else {
               var10001 = this.velocity.subtract(normal.scale(into));
               Intrinsics.checkNotNullExpressionValue(var10001, "subtract(...)");
            }

            this.velocity = var10001;
         }

         if (floor) {
            this.grounded = true;
            groundNormal = normal;
            this.velocity = this.velocity.subtract(normal.scale(this.velocity.dot(normal)));
            if (this.velocity.lengthSqr() < 2.5E-5) {
               this.velocity = Vec3.ZERO;
            }
         }

         remaining = this.velocity.scale(1 - fraction);
         if (remaining.lengthSqr() < 1.0E-10) {
            break;
         }
      }

      double moved = this.position.subtract(start).horizontalDistance();
      if (this.grounded) {
         this.slideDistance += moved;
         if (requested > 0.05 && moved < requested * 0.2) {
            int var35 = this.pinnedTicks++;
         }
      }

      boolean turned = false;
      if (!this.grounded || groundNormal == null) {
         this.tipRate = 0.0F;
         this.lastLean = null;
         this.quietTicks = 0;
         double wobble = Math.sin(this.age * 0.071 + this.phase);
         this.orientation
            .rotateXYZ(
               (float)(this.spin.x * (1 + wobble * 0.45)),
               (float)(this.spin.y * (1 + Math.sin(this.age * 0.093 + this.phase) * 0.35)),
               (float)(this.spin.z * (1 - wobble * 0.35))
            )
            .normalize();
         turned = true;
      } else if (surface == null) {
         Iterator var39 = this.supports.iterator();
         if (!var39.hasNext()) {
            throw new NoSuchElementException();
         }

         Vec3 it = (Vec3)var39.next();
         int $i$a$-minOf-AircraftDebrisMotion$tick$before$1 = 0;
         double var18 = offset$default(this, it, null, 2, null).y;

         while (var39.hasNext()) {
            Vec3 itx = (Vec3)var39.next();
            int $i$a$-minOf-AircraftDebrisMotion$tick$before$1x = 0;
            double var22 = offset$default(this, itx, null, 2, null).y;
            var18 = Math.min(var18, var22);
         }

         this.orientation.set((Quaternionfc)WreckDebrisPhysics.INSTANCE.settle(this.orientation, groundNormal, 0.12F, this.halfExtents, this.rest));
         Iterable var14 = this.supports;
         double var26 = 0.0;
         Vec3 var25 = this.position;
         var39 = var14.iterator();
         if (!var39.hasNext()) {
            throw new NoSuchElementException();
         }

         it = (Vec3)var39.next();
         $i$a$-minOf-AircraftDebrisMotion$tick$before$1 = 0;
         var18 = offset$default(this, it, null, 2, null).y;

         while (var39.hasNext()) {
            Vec3 itx = (Vec3)var39.next();
            int $i$a$-minOf-AircraftDebrisMotion$tick$1 = 0;
            double var48 = offset$default(this, itx, null, 2, null).y;
            var18 = Math.min(var18, var48);
         }

         this.position = var25.add(var26, var18 - var18, 0.0);
         this.scrapePoint = this.position.add(0.0, var18 + 0.18, 0.0);
      } else {
         this.quietTicks = this.velocity.horizontalDistanceSqr() < 1.0E-8 && this.tipRate == 0.0F ? this.quietTicks + 1 : 0;
         if (this.quietTicks > 4 && this.restAge < 0) {
            this.restAge = this.age - 4;
         }

         if (this.quietTicks <= 4 || this.age % 8 == 0) {
            turned = this.restOnSupports(surface);
         }
      }

      if (surface != null && (turned || moved > 1.0E-4 || !this.grounded) && (this.impacted || this.nearTerrain(surface))) {
         depenetrate$default(this, surface, 0, 2, null);
      }
   }

   // $VF: synthetic method
   public static void tick$default(AircraftDebrisMotion var0, Function2 var1, AircraftDebrisMotion.Surface var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = null;
      }

      var0.tick(var1, var2);
   }

   private final boolean nearTerrain(AircraftDebrisMotion.Surface surface) {
      double reach = (this.halfExtents != null ? this.halfExtents.length() : 0.0) + 1.0;
      Vec3 var10001 = this.position.add(0.0, reach, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
      return surface.below(var10001, reach * 2 + 1.0) != null;
   }

   private final Double stepRise(AircraftDebrisMotion.Contact contact, Vec3 normal, AircraftDebrisMotion.Surface surface) {
      Vec3 var10000 = contact.getPoint();
      if (var10000 == null) {
         return null;
      } else {
         Vec3 point = var10000;
         Iterable column = this.supports;
         double var17 = contact.getPosition().y;
         Iterator top = column.iterator();
         if (!top.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 it = (Vec3)top.next();
            int $i$a$-minOf-AircraftDebrisMotion$stepRise$lowest$1 = 0;
            double var11 = offset$default(this, it, null, 2, null).y;

            while (top.hasNext()) {
               Vec3 itx = (Vec3)top.next();
               int $i$a$-minOf-AircraftDebrisMotion$stepRise$lowest$1x = 0;
               double var15 = offset$default(this, itx, null, 2, null).y;
               var11 = Math.min(var11, var15);
            }

            double lowest = var17 + var11;
            Vec3 columnx = point.subtract(normal.scale(0.08));
            Double var24 = surface.below(new Vec3(columnx.x, lowest + 0.18 + 1.05 + 0.05, columnx.z), 1.4500000000000002);
            if (var24 != null) {
               double topx = var24;
               if (Double.isInfinite(topx)) {
                  return null;
               } else {
                  double rise = topx - 0.18 - lowest;
                  return !(rise > 1.05) && !(rise < -0.05) ? RangesKt.coerceAtLeast(rise, 0.01) : null;
               }
            } else {
               return null;
            }
         }
      }
   }

   private final boolean restOnSupports(AircraftDebrisMotion.Surface surface) {
      Iterable $this$map$iv = this.supports;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         Vec3 patchX = (Vec3)item$iv$iv;
         int $i$a$-map-AircraftDebrisMotion$restOnSupports$offsets$1 = 0;
         destination$iv$iv.add(offset$default(this, patchX, null, 2, null));
      }

      List offsets = (List)destination$iv$iv;
      Iterator var42 = offsets.iterator();
      if (!var42.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 it = (Vec3)var42.next();
         int $i$a$-minOf-AircraftDebrisMotion$restOnSupports$low$1 = 0;
         double var48 = it.y;

         while (var42.hasNext()) {
            Vec3 itx = (Vec3)var42.next();
            int $i$a$-minOf-AircraftDebrisMotion$restOnSupports$low$1x = 0;
            double itxx = itx.y;
            var48 = Math.min(var48, itxx);
         }

         double low = var48;
         Iterable var44 = offsets;
         double var37 = this.position.y;
         Iterator var47 = var44.iterator();
         if (!var47.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 itx = (Vec3)var47.next();
            int $i$a$-maxOf-AircraftDebrisMotion$restOnSupports$top$1 = 0;
            double var54 = itx.y;

            while (var47.hasNext()) {
               Vec3 itxx = (Vec3)var47.next();
               int $i$a$-maxOf-AircraftDebrisMotion$restOnSupports$top$1x = 0;
               double var15 = itxx.y;
               var54 = Math.max(var54, var15);
            }

            double top = var37 + var54 + 0.3;
            double depth = top - (this.position.y + var48) + 1.05;
            ArrayList contacts = new ArrayList();
            double patchX = 0.0;
            double patchZ = 0.0;
            double patchY = Double.NEGATIVE_INFINITY;

            for (Vec3 o : offsets) {
               if (!(o.y > low + 1.05)) {
                  Double var10000 = surface.below(new Vec3(this.position.x + o.x, top, this.position.z + o.z), depth);
                  if (var10000 != null) {
                     double height = var10000;
                     if (!Double.isInfinite(height) && !(this.position.y + o.y - height > 0.06)) {
                        contacts.add(o);
                        patchX += o.x;
                        patchZ += o.z;
                        patchY = Math.max(patchY, height);
                     }
                  }
               }
            }

            if (contacts.isEmpty()) {
               this.scrapePoint = this.position.add(0.0, low + 0.18, 0.0);
               return false;
            } else {
               double centerX = patchX / contacts.size();
               double centerZ = patchZ / contacts.size();
               this.scrapePoint = new Vec3(this.position.x + centerX, patchY + 0.04, this.position.z + centerZ);
               Iterable up = contacts;
               Iterator delta = up.iterator();
               if (!delta.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  Vec3 itxx = (Vec3)delta.next();
                  int $i$a$-maxOf-AircraftDebrisMotion$restOnSupports$1 = 0;
                  double axis = Math.hypot(itxx.x - centerX, itxx.z - centerZ);

                  while (delta.hasNext()) {
                     Vec3 itxxx = (Vec3)delta.next();
                     int $i$a$-maxOf-AircraftDebrisMotion$restOnSupports$1x = 0;
                     double $i$f$maxByOrThrow = Math.hypot(itxxx.x - centerX, itxxx.z - centerZ);
                     axis = Math.max(axis, $i$f$maxByOrThrow);
                  }

                  this.scrapeRadius = RangesKt.coerceAtMost(axis, 3.0);
                  Vec3 upx = new Vec3(0.0, 1.0, 0.0);
                  if (!this.rolling && ArraysKt.contains(this.rest.getAxes(), WreckDebrisPhysics.INSTANCE.verticalAxis(this.orientation, upx))) {
                     Vec3 hint = this.velocity.horizontalDistanceSqr() > 1.0E-8 ? this.velocity : new Vec3(Math.cos(this.phase), 0.0, Math.sin(this.phase));
                     WreckDebrisPhysics.Overhang overhang = WreckDebrisPhysics.INSTANCE.overhang(contacts, 0.03, hint);
                     if (overhang == null) {
                        this.tipRate = 0.0F;
                        this.lastLean = null;
                        return false;
                     } else {
                        boolean var77;
                        if (this.lastLean != null) {
                           Vec3 itxxx = this.lastLean;
                           int $i$a$-let-AircraftDebrisMotion$restOnSupports$2 = 0;
                           var77 = itxxx.dot(overhang.getLean()) < 0.0;
                        } else {
                           var77 = false;
                        }

                        if (var77) {
                           this.tipRate = 0.0F;
                        }

                        this.lastLean = overhang.getLean();
                        this.tipRate = Math.min(this.tipRate + 0.008F, 0.1F);
                        Vec3 var78 = this.position.add(overhang.getPivot());
                        Intrinsics.checkNotNullExpressionValue(var78, "add(...)");
                        Vec3 var79 = upx.cross(overhang.getLean()).normalize();
                        Intrinsics.checkNotNullExpressionValue(var79, "normalize(...)");
                        this.topple(var78, var79, this.tipRate);
                        return true;
                     }
                  } else {
                     this.lastLean = null;
                     this.rolling = true;
                     Quaternionf deltax = WreckDebrisPhysics.INSTANCE
                        .restTarget(this.orientation, upx, this.halfExtents, this.rest)
                        .mul((Quaternionfc)new Quaternionf((Quaternionfc)this.orientation).conjugate());
                     if (deltax.w < 0.0F) {
                        deltax.set(-deltax.x, -deltax.y, -deltax.z, -deltax.w);
                     }

                     float angle = 2.0F * (float)Math.acos(RangesKt.coerceIn(deltax.w, -1.0F, 1.0F));
                     float sinHalf = (float)Math.sqrt(RangesKt.coerceAtLeast(1.0F - deltax.w * deltax.w, 0.0F));
                     if (!(angle < 0.001F) && !(sinHalf < 1.0E-6F)) {
                        Vec3 axisx = new Vec3(deltax.x / sinHalf, deltax.y / sinHalf, deltax.z / sinHalf);
                        Vec3 fall = axisx.cross(upx);
                        Iterable $this$maxBy$iv = contacts;
                        int $i$f$maxByOrThrow = 0;
                        Iterator iterator$iv = $this$maxBy$iv.iterator();
                        if (!iterator$iv.hasNext()) {
                           throw new NoSuchElementException();
                        } else {
                           Object maxElem$iv = iterator$iv.next();
                           Object var76;
                           if (!iterator$iv.hasNext()) {
                              var76 = maxElem$iv;
                           } else {
                              Vec3 itxxx = (Vec3)maxElem$iv;
                              int $i$a$-maxByOrThrow-AircraftDebrisMotion$restOnSupports$pivot$1 = 0;
                              double maxValue$iv = itxxx.x * fall.x + itxxx.z * fall.z;

                              do {
                                 Object e$iv = iterator$iv.next();
                                 Vec3 itxxxx = (Vec3)e$iv;
                                 int $i$a$-maxByOrThrow-AircraftDebrisMotion$restOnSupports$pivot$1x = 0;
                                 double v$iv = itxxxx.x * fall.x + itxxxx.z * fall.z;
                                 if (Double.compare(maxValue$iv, v$iv) < 0) {
                                    maxElem$iv = e$iv;
                                    maxValue$iv = v$iv;
                                 }
                              } while (iterator$iv.hasNext());

                              var76 = maxElem$iv;
                           }

                           Vec3 pivot = (Vec3)var76;
                           this.tipRate = Math.min(this.tipRate + 0.008F, 0.1F);
                           float turn = Math.min(angle, this.tipRate);
                           Vec3 var10001 = this.position.add(pivot);
                           Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                           Quaternionf var10002 = new Quaternionf().rotationAxis(turn, (float)axisx.x, (float)axisx.y, (float)axisx.z);
                           Intrinsics.checkNotNullExpressionValue(var10002, "rotationAxis(...)");
                           this.rotateAbout(var10001, var10002);
                           if (turn >= angle) {
                              this.rolling = false;
                              this.tipRate = 0.0F;
                           }

                           return true;
                        }
                     } else {
                        this.rolling = false;
                        this.tipRate = 0.0F;
                        return false;
                     }
                  }
               }
            }
         }
      }
   }

   private final void topple(Vec3 pivot, Vec3 axis, float rate) {
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Quaternionf step = new Quaternionf().rotationAxis(rate, (float)axis.x, (float)axis.y, (float)axis.z);
      int face = WreckDebrisPhysics.INSTANCE.verticalAxis(this.orientation, up);
      Vector3f local = new Vector3f(face == 0 ? 1.0F : 0.0F, face == 1 ? 1.0F : 0.0F, face == 2 ? 1.0F : 0.0F);
      Vector3f world = new Quaternionf((Quaternionfc)this.orientation).transform(new Vector3f((Vector3fc)local));
      if (world.y < 0.0F) {
         world.negate();
      }

      float before = (float)Math.acos(RangesKt.coerceIn(world.y, -1.0F, 1.0F));
      Quaternionf nudge = new Quaternionf().rotationAxis(rate * 0.05F, (float)axis.x, (float)axis.y, (float)axis.z);
      Vector3f it = new Quaternionf((Quaternionfc)nudge).mul((Quaternionfc)this.orientation).transform(new Vector3f((Vector3fc)local));
      int $i$a$-let-AircraftDebrisMotion$topple$approaching$1 = 0;
      boolean approaching = (float)Math.acos(RangesKt.coerceIn(Math.abs(it.y), 0.0F, 1.0F)) < before;
      if (ArraysKt.contains(this.rest.getAxes(), face) && approaching && before <= rate) {
         Quaternionf var10002 = new Quaternionf().rotationTo((Vector3fc)world, (Vector3fc)(new Vector3f(0.0F, 1.0F, 0.0F)));
         Intrinsics.checkNotNullExpressionValue(var10002, "rotationTo(...)");
         this.rotateAbout(pivot, var10002);
         this.tipRate = 0.0F;
         this.lastLean = null;
      } else {
         Intrinsics.checkNotNull(step);
         this.rotateAbout(pivot, step);
      }
   }

   private final void rotateAbout(Vec3 pivot, Quaternionf rotation) {
      Vec3 arm = this.position.subtract(pivot);
      Vector3f turned = new Quaternionf((Quaternionfc)rotation).transform(new Vector3f((float)arm.x, (float)arm.y, (float)arm.z));
      this.position = pivot.add(turned.x, turned.y, turned.z);
      this.orientation.set((Quaternionfc)new Quaternionf((Quaternionfc)rotation).mul((Quaternionfc)this.orientation)).normalize();
   }

   public final double depenetrate(@NotNull AircraftDebrisMotion.Surface surface, int climb) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      Iterable $this$map$iv = this.supports;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         Vec3 lift = (Vec3)item$iv$iv;
         int $i$a$-map-AircraftDebrisMotion$depenetrate$offsets$1 = 0;
         destination$iv$iv.add(offset$default(this, lift, null, 2, null));
      }

      List offsets = (List)destination$iv$iv;
      Iterator var22 = offsets.iterator();
      if (!var22.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Vec3 it = (Vec3)var22.next();
         int $i$a$-minOf-AircraftDebrisMotion$depenetrate$low$1 = 0;
         double var27 = it.y;

         while (var22.hasNext()) {
            Vec3 itx = (Vec3)var22.next();
            int $i$a$-minOf-AircraftDebrisMotion$depenetrate$low$1x = 0;
            double itxx = itx.y;
            var27 = Math.min(var27, itxx);
         }

         double low = var27;
         Iterator var26 = offsets.iterator();
         if (!var26.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 itx = (Vec3)var26.next();
            int $i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1 = 0;
            double var34 = itx.y;

            while (var26.hasNext()) {
               Vec3 itxx = (Vec3)var26.next();
               int $i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1x = 0;
               double o = itxx.y;
               var34 = Math.max(var34, o);
            }

            double high = var34;
            double limit = climb > 0 ? var34 - var27 + climb + 1.05 : 1.23;
            $i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1 = 0;
            int var35 = offsets.size();

            double[] var36;
            for (var36 = new double[var35]; $i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1 < var35; $i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1++) {
               var36[$i$a$-maxOf-AircraftDebrisMotion$depenetrate$high$1] = Double.NaN;
            }

            double[] heights = var36;
            double lift = 0.0;
            Iterator var37 = offsets.iterator();
            int var40 = 0;

            while (var37.hasNext()) {
               int index = var40++;
               Vec3 o = (Vec3)var37.next();
               if (!(o.y > low + 1.05)) {
                  Double height = null;
                  int raise = 0;
                  int var19 = RangesKt.coerceAtLeast(climb, 0);
                  if (raise <= var19) {
                     while (true) {
                        height = surface.below(
                           new Vec3(this.position.x + o.x, this.position.y + high + 0.3 + raise, this.position.z + o.z), high - low + 2.0 + raise
                        );
                        if (height == null || !Double.isInfinite(height) || raise == var19) {
                           break;
                        }

                        raise++;
                     }
                  }

                  if (height != null && !Double.isInfinite(height)) {
                     heights[index] = height;
                     double needed = height - 0.18 - (this.position.y + o.y);
                     if (needed > lift && needed <= limit) {
                        lift = needed;
                     }
                  }
               }
            }

            if (lift > 0.0) {
               this.position = this.position.add(0.0, lift, 0.0);
               if (this.velocity.y < 0.0) {
                  this.velocity = new Vec3(this.velocity.x, 0.0, this.velocity.z);
               }
            }

            int index = 0;

            for (int var41 = offsets.size(); index < var41; index++) {
               if (!Double.isNaN(heights[index])) {
                  this.maxPenetration = Math.max(this.maxPenetration, heights[index] - (this.position.y + ((Vec3)offsets.get(index)).y));
               }
            }

            return lift;
         }
      }
   }

   // $VF: synthetic method
   public static double depenetrate$default(AircraftDebrisMotion var0, AircraftDebrisMotion.Surface var1, int var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 0;
      }

      return var0.depenetrate(var1, var2);
   }

   @JvmOverloads
   public final void separate(@NotNull Vec3 offset, @NotNull Vec3 normal, @NotNull Vec3 referenceVelocity) {
      Intrinsics.checkNotNullParameter(offset, "offset");
      Intrinsics.checkNotNullParameter(normal, "normal");
      Intrinsics.checkNotNullParameter(referenceVelocity, "referenceVelocity");
      separate$default(this, offset, normal, referenceVelocity, 0.0, 8, null);
   }

   @JvmOverloads
   public final void separate(@NotNull Vec3 offset, @NotNull Vec3 normal) {
      Intrinsics.checkNotNullParameter(offset, "offset");
      Intrinsics.checkNotNullParameter(normal, "normal");
      separate$default(this, offset, normal, null, 0.0, 12, null);
   }

      public static final class Companion {
      private Companion() {
      }

      private final List<Vec3> samples(Vec3 half, int nonZero) {
         List var3 = CollectionsKt.createListBuilder();
         List $this$samples_u24lambda_u240 = var3;
         int $i$a$-buildList-AircraftDebrisMotion$Companion$samples$1 = 0;

         for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
               for (int k = -1; k < 2; k++) {
                  int count = (i != 0 ? 1 : 0) + (j != 0 ? 1 : 0) + (k != 0 ? 1 : 0);
                  if (count >= nonZero) {
                     $this$samples_u24lambda_u240.add(new Vec3(half.x * i, half.y * j, half.z * k));
                  }
               }
            }
         }

         return CollectionsKt.build(var3);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

         public static final class Contact {
      @NotNull
      private final Vec3 position;
      @NotNull
      private final Vec3 normal;
      @Nullable
      private final Vec3 point;
      @Nullable
      private final Double fraction;

      public Contact(@NotNull Vec3 position, @NotNull Vec3 normal, @Nullable Vec3 point, @Nullable Double fraction) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(normal, "normal");
         super();
         this.position = position;
         this.normal = normal;
         this.point = point;
         this.fraction = fraction;
      }

      // $VF: synthetic method
      public Contact(Vec3 var1, Vec3 var2, Vec3 var3, Double var4, int var5, DefaultConstructorMarker var6) {
         if ((var5 & 4) != 0) {
            var3 = null;
         }

         if ((var5 & 8) != 0) {
            var4 = null;
         }

         this(var1, var2, var3, var4);
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec3 getNormal() {
         return this.normal;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      @Nullable
      public final Double getFraction() {
         return this.fraction;
      }

      public final double fractionAlong(@NotNull Vec3 from, @NotNull Vec3 to) {
         Intrinsics.checkNotNullParameter(from, "from");
         Intrinsics.checkNotNullParameter(to, "to");
         Double delta = this.fraction;
         if (delta != null) {
            double it = delta.doubleValue();
            int $i$a$-takeIf-AircraftDebrisMotion$Contact$fractionAlong$1 = 0;
            Double var4 = !Double.isInfinite(it) && !Double.isNaN(it) ? delta : null;
            if (var4 != null) {
               it = var4.doubleValue();
               $i$a$-takeIf-AircraftDebrisMotion$Contact$fractionAlong$1 = 0;
               return RangesKt.coerceIn(it, 0.0, 1.0);
            }
         }

         Vec3 deltax = to.subtract(from);
         return deltax.lengthSqr() > 1.0E-18 ? RangesKt.coerceIn(this.position.subtract(from).dot(deltax) / deltax.lengthSqr(), 0.0, 1.0) : 0.0;
      }

      @NotNull
      public final Vec3 component1() {
         return this.position;
      }

      @NotNull
      public final Vec3 component2() {
         return this.normal;
      }

      @Nullable
      public final Vec3 component3() {
         return this.point;
      }

      @Nullable
      public final Double component4() {
         return this.fraction;
      }

      @NotNull
      public final AircraftDebrisMotion.Contact copy(@NotNull Vec3 position, @NotNull Vec3 normal, @Nullable Vec3 point, @Nullable Double fraction) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(normal, "normal");
         return new AircraftDebrisMotion.Contact(position, normal, point, fraction);
      }

      // $VF: synthetic method
      public static AircraftDebrisMotion.Contact copy$default(
         AircraftDebrisMotion.Contact var0, Vec3 var1, Vec3 var2, Vec3 var3, Double var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.normal;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.point;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.fraction;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contact(position=" + this.position + ", normal=" + this.normal + ", point=" + this.point + ", fraction=" + this.fraction + ")";
      }

      @Override
      public int hashCode() {
         int result = this.position.hashCode();
         result = result * 31 + this.normal.hashCode();
         result = result * 31 + (this.point == null ? 0 : this.point.hashCode());
         return result * 31 + (this.fraction == null ? 0 : this.fraction.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDebrisMotion.Contact var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.position, var2.position)) {
            return false;
         } else if (!Intrinsics.areEqual(this.normal, var2.normal)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : Intrinsics.areEqual(this.fraction, var2.fraction);
         }
      }
   }

      public interface Surface {
      @Nullable
      Double below(@NotNull Vec3 var1, double var2);
   }
}
