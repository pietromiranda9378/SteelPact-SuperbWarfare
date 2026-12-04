package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.Collection;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleImpactModel {
   @NotNull
   public static final VehicleImpactModel INSTANCE = new VehicleImpactModel();
   public static final double RESTITUTION = 0.15;
   public static final double HARMLESS_SPEED_MPS = 3.0;
   public static final double GROUND_TOUGHNESS = 150.0;
   public static final double AIRCRAFT_TOUGHNESS = 100.0;
   public static final double HEAVY_CAP_MIN = 0.3;
   public static final double WING_HULL_FACTOR = 0.5;
   public static final double WING_SHEAR_FRACTION = 0.4;
   public static final double GEAR_FACTOR = 0.15;
   public static final double GEAR_CAP = 0.5;
   public static final double MAX_GROUND_DELTA = 1.0;
   public static final double MAX_AIRCRAFT_DELTA = 2.5;
   public static final double SEPARATION_SPEED = 0.1;

   private VehicleImpactModel() {
   }

   @NotNull
   public final VehicleImpactModel.Outcome resolve(
      @NotNull VehicleImpactModel.Body a, @NotNull VehicleImpactModel.Body b, @NotNull Vec3 normal, double overlapDepth
   ) {
      Intrinsics.checkNotNullParameter(a, "a");
      Intrinsics.checkNotNullParameter(b, "b");
      Intrinsics.checkNotNullParameter(normal, "normal");
      Vec3 n = normal.normalize();
      double mA = this.safeMass(a.getMass());
      double mB = this.safeMass(b.getMass());
      double inverseSum = 1.0 / mA + 1.0 / mB;
      double closing = -a.getVelocity().subtract(b.getVelocity()).dot(n);
      double impulse = closing > 0.0 ? 1.15 * closing / inverseSum : 0.0;
      if (overlapDepth > 0.0) {
         double separating = Math.max(closing, 0.0) * 0.15 - Math.min(closing, 0.0);
         double wanted = Math.min(0.1, overlapDepth) - separating;
         if (wanted > 0.0) {
            impulse += wanted / inverseSum;
         }
      }

      impulse = Math.min(impulse, Math.min(this.cap(a.getAircraft()) * mA, this.cap(b.getAircraft()) * mB));
      Vec3 deltaA = impulse > 0.0 ? n.scale(impulse / mA) : Vec3.ZERO;
      Vec3 deltaB = impulse > 0.0 ? n.scale(-impulse / mB) : Vec3.ZERO;
      double speed = Math.max(closing, 0.0) * 20.0 - 3.0;
      if (speed <= 0.0) {
         Intrinsics.checkNotNull(deltaA);
         Intrinsics.checkNotNull(deltaB);
         return new VehicleImpactModel.Outcome(deltaA, deltaB, closing, 0.0, 0.0, false, false, false, false, false, false, 1536, null);
      } else {
         double reduced = mA * mB / (mA + mB);
         double energy = 0.5 * reduced * speed * speed * 0.9775;
         double rawA = energy * (mB / (mA + mB)) / (this.toughness(a) * mA);
         double rawB = energy * (mA / (mA + mB)) / (this.toughness(b) * mB);
         double capA = this.heavyCap(mA, mB);
         double capB = this.heavyCap(mB, mA);
         VehicleImpactModel.ZoneDamage var33 = this.zoneDamage(a, Math.min(rawA, capA));
         double damageA = var33.component1();
         boolean lethalA = var33.component2();
         boolean shearA = var33.component3();
         VehicleImpactModel.ZoneDamage var38 = this.zoneDamage(b, Math.min(rawB, capB));
         double damageB = var38.component1();
         boolean lethalB = var38.component2();
         boolean shearB = var38.component3();
         Intrinsics.checkNotNull(deltaA);
         Intrinsics.checkNotNull(deltaB);
         return new VehicleImpactModel.Outcome(
            deltaA,
            deltaB,
            closing,
            damageA,
            damageB,
            lethalA && Double.isInfinite(capA),
            lethalB && Double.isInfinite(capB),
            shearA && Double.isInfinite(capA),
            shearB && Double.isInfinite(capB),
            !Double.isInfinite(capA) && !Double.isNaN(capA),
            !Double.isInfinite(capB) && !Double.isNaN(capB)
         );
      }
   }

   // $VF: synthetic method
   public static VehicleImpactModel.Outcome resolve$default(
      VehicleImpactModel var0, VehicleImpactModel.Body var1, VehicleImpactModel.Body var2, Vec3 var3, double var4, int var6, Object var7
   ) {
      if ((var6 & 8) != 0) {
         var4 = 0.0;
      }

      return var0.resolve(var1, var2, var3, var4);
   }

   public final double heavyCap(double own, double other) {
      double ratio = other / own;
      if (ratio >= 0.5) {
         return Double.POSITIVE_INFINITY;
      } else {
         double t = RangesKt.coerceIn((ratio - 0.1) / 0.4, 0.0, 1.0);
         return 0.3 + 0.7 * t;
      }
   }

   private final VehicleImpactModel.ZoneDamage zoneDamage(VehicleImpactModel.Body body, double raw) {
      if (!(raw <= 0.0) && !Double.isInfinite(raw) && !Double.isNaN(raw)) {
         Collection hull = body.getZones();
         Object var10000;
         if (hull.isEmpty()) {
            int $i$a$_ifEmpty_VehicleImpactModel$zoneDamage$zones$1 = 0;
            var10000 = SetsKt.setOf(VehicleImpactModel.Zone.BODY);
         } else {
            var10000 = hull;
         }

         Set zones = (Set)var10000;
         if (zones.contains(VehicleImpactModel.Zone.BODY)) {
            var10000 = new VehicleImpactModel.ZoneDamage(raw, raw >= 1.0, false);
         } else if (zones.contains(VehicleImpactModel.Zone.WING)) {
            double hullx = raw * 0.5;
            var10000 = new VehicleImpactModel.ZoneDamage(hullx, hullx >= 1.0, body.getAircraft() && raw >= 0.4);
         } else {
            var10000 = new VehicleImpactModel.ZoneDamage(Math.min(raw * 0.15, 0.5), false, false);
         }

         return var10000;
      } else {
         return new VehicleImpactModel.ZoneDamage(0.0, false, false);
      }
   }

   private final double toughness(VehicleImpactModel.Body body) {
      return body.getAircraft() ? 100.0 : 150.0;
   }

   private final double safeMass(double mass) {
      return !Double.isInfinite(mass) && !Double.isNaN(mass) && mass > 0.0 ? RangesKt.coerceAtLeast(mass, 0.05) : 1.0;
   }

   private final double cap(boolean aircraft) {
      return aircraft ? 2.5 : 1.0;
   }

      public static final class Body {
      private final double mass;
      @NotNull
      private final Vec3 velocity;
      private final boolean aircraft;
      @NotNull
      private final Set<VehicleImpactModel.Zone> zones;

      public Body(double mass, @NotNull Vec3 velocity, boolean aircraft, @NotNull Set<? extends VehicleImpactModel.Zone> zones) {
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(zones, "zones");
         super();
         this.mass = mass;
         this.velocity = velocity;
         this.aircraft = aircraft;
         this.zones = zones;
      }

      // $VF: synthetic method
      public Body(double var1, Vec3 var3, boolean var4, Set var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 8) != 0) {
            var5 = SetsKt.setOf(VehicleImpactModel.Zone.BODY);
         }

         this(var1, var3, var4, var5);
      }

      public final double getMass() {
         return this.mass;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final boolean getAircraft() {
         return this.aircraft;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> getZones() {
         return this.zones;
      }

      public final double component1() {
         return this.mass;
      }

      @NotNull
      public final Vec3 component2() {
         return this.velocity;
      }

      public final boolean component3() {
         return this.aircraft;
      }

      @NotNull
      public final Set<VehicleImpactModel.Zone> component4() {
         return this.zones;
      }

      @NotNull
      public final VehicleImpactModel.Body copy(double mass, @NotNull Vec3 velocity, boolean aircraft, @NotNull Set<? extends VehicleImpactModel.Zone> zones) {
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(zones, "zones");
         return new VehicleImpactModel.Body(mass, velocity, aircraft, zones);
      }

      // $VF: synthetic method
      public static VehicleImpactModel.Body copy$default(VehicleImpactModel.Body var0, double var1, Vec3 var3, boolean var4, Set var5, int var6, Object var7) {
         if ((var6 & 1) != 0) {
            var1 = var0.mass;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.velocity;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.aircraft;
         }

         if ((var6 & 8) != 0) {
            var5 = var0.zones;
         }

         return var0.copy(var1, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Body(mass=" + this.mass + ", velocity=" + this.velocity + ", aircraft=" + this.aircraft + ", zones=" + this.zones + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.mass);
         result = result * 31 + this.velocity.hashCode();
         result = result * 31 + Boolean.hashCode(this.aircraft);
         return result * 31 + this.zones.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleImpactModel.Body var2)) {
            return false;
         } else if (Double.compare(this.mass, var2.mass) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
            return false;
         } else {
            return this.aircraft != var2.aircraft ? false : Intrinsics.areEqual(this.zones, var2.zones);
         }
      }
   }

      public static final class Outcome {
      @NotNull
      private final Vec3 deltaA;
      @NotNull
      private final Vec3 deltaB;
      private final double closingSpeed;
      private final double damageA;
      private final double damageB;
      private final boolean lethalA;
      private final boolean lethalB;
      private final boolean shearA;
      private final boolean shearB;
      private final boolean protectedA;
      private final boolean protectedB;

      public Outcome(
         @NotNull Vec3 deltaA,
         @NotNull Vec3 deltaB,
         double closingSpeed,
         double damageA,
         double damageB,
         boolean lethalA,
         boolean lethalB,
         boolean shearA,
         boolean shearB,
         boolean protectedA,
         boolean protectedB
      ) {
         Intrinsics.checkNotNullParameter(deltaA, "deltaA");
         Intrinsics.checkNotNullParameter(deltaB, "deltaB");
         super();
         this.deltaA = deltaA;
         this.deltaB = deltaB;
         this.closingSpeed = closingSpeed;
         this.damageA = damageA;
         this.damageB = damageB;
         this.lethalA = lethalA;
         this.lethalB = lethalB;
         this.shearA = shearA;
         this.shearB = shearB;
         this.protectedA = protectedA;
         this.protectedB = protectedB;
      }

      // $VF: synthetic method
      public Outcome(
         Vec3 var1,
         Vec3 var2,
         double var3,
         double var5,
         double var7,
         boolean var9,
         boolean var10,
         boolean var11,
         boolean var12,
         boolean var13,
         boolean var14,
         int var15,
         DefaultConstructorMarker var16
      ) {
         if ((var15 & 512) != 0) {
            var13 = false;
         }

         if ((var15 & 1024) != 0) {
            var14 = false;
         }

         this(var1, var2, var3, var5, var7, var9, var10, var11, var12, var13, var14);
      }

      @NotNull
      public final Vec3 getDeltaA() {
         return this.deltaA;
      }

      @NotNull
      public final Vec3 getDeltaB() {
         return this.deltaB;
      }

      public final double getClosingSpeed() {
         return this.closingSpeed;
      }

      public final double getDamageA() {
         return this.damageA;
      }

      public final double getDamageB() {
         return this.damageB;
      }

      public final boolean getLethalA() {
         return this.lethalA;
      }

      public final boolean getLethalB() {
         return this.lethalB;
      }

      public final boolean getShearA() {
         return this.shearA;
      }

      public final boolean getShearB() {
         return this.shearB;
      }

      public final boolean getProtectedA() {
         return this.protectedA;
      }

      public final boolean getProtectedB() {
         return this.protectedB;
      }

      public final boolean getDamages() {
         return this.damageA > 0.0 || this.damageB > 0.0;
      }

      @NotNull
      public final Vec3 component1() {
         return this.deltaA;
      }

      @NotNull
      public final Vec3 component2() {
         return this.deltaB;
      }

      public final double component3() {
         return this.closingSpeed;
      }

      public final double component4() {
         return this.damageA;
      }

      public final double component5() {
         return this.damageB;
      }

      public final boolean component6() {
         return this.lethalA;
      }

      public final boolean component7() {
         return this.lethalB;
      }

      public final boolean component8() {
         return this.shearA;
      }

      public final boolean component9() {
         return this.shearB;
      }

      public final boolean component10() {
         return this.protectedA;
      }

      public final boolean component11() {
         return this.protectedB;
      }

      @NotNull
      public final VehicleImpactModel.Outcome copy(
         @NotNull Vec3 deltaA,
         @NotNull Vec3 deltaB,
         double closingSpeed,
         double damageA,
         double damageB,
         boolean lethalA,
         boolean lethalB,
         boolean shearA,
         boolean shearB,
         boolean protectedA,
         boolean protectedB
      ) {
         Intrinsics.checkNotNullParameter(deltaA, "deltaA");
         Intrinsics.checkNotNullParameter(deltaB, "deltaB");
         return new VehicleImpactModel.Outcome(deltaA, deltaB, closingSpeed, damageA, damageB, lethalA, lethalB, shearA, shearB, protectedA, protectedB);
      }

      // $VF: synthetic method
      public static VehicleImpactModel.Outcome copy$default(
         VehicleImpactModel.Outcome var0,
         Vec3 var1,
         Vec3 var2,
         double var3,
         double var5,
         double var7,
         boolean var9,
         boolean var10,
         boolean var11,
         boolean var12,
         boolean var13,
         boolean var14,
         int var15,
         Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.deltaA;
         }

         if ((var15 & 2) != 0) {
            var2 = var0.deltaB;
         }

         if ((var15 & 4) != 0) {
            var3 = var0.closingSpeed;
         }

         if ((var15 & 8) != 0) {
            var5 = var0.damageA;
         }

         if ((var15 & 16) != 0) {
            var7 = var0.damageB;
         }

         if ((var15 & 32) != 0) {
            var9 = var0.lethalA;
         }

         if ((var15 & 64) != 0) {
            var10 = var0.lethalB;
         }

         if ((var15 & 128) != 0) {
            var11 = var0.shearA;
         }

         if ((var15 & 256) != 0) {
            var12 = var0.shearB;
         }

         if ((var15 & 512) != 0) {
            var13 = var0.protectedA;
         }

         if ((var15 & 1024) != 0) {
            var14 = var0.protectedB;
         }

         return var0.copy(var1, var2, var3, var5, var7, var9, var10, var11, var12, var13, var14);
      }

      @NotNull
      @Override
      public String toString() {
         return "Outcome(deltaA="
            + this.deltaA
            + ", deltaB="
            + this.deltaB
            + ", closingSpeed="
            + this.closingSpeed
            + ", damageA="
            + this.damageA
            + ", damageB="
            + this.damageB
            + ", lethalA="
            + this.lethalA
            + ", lethalB="
            + this.lethalB
            + ", shearA="
            + this.shearA
            + ", shearB="
            + this.shearB
            + ", protectedA="
            + this.protectedA
            + ", protectedB="
            + this.protectedB
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.deltaA.hashCode();
         result = result * 31 + this.deltaB.hashCode();
         result = result * 31 + Double.hashCode(this.closingSpeed);
         result = result * 31 + Double.hashCode(this.damageA);
         result = result * 31 + Double.hashCode(this.damageB);
         result = result * 31 + Boolean.hashCode(this.lethalA);
         result = result * 31 + Boolean.hashCode(this.lethalB);
         result = result * 31 + Boolean.hashCode(this.shearA);
         result = result * 31 + Boolean.hashCode(this.shearB);
         result = result * 31 + Boolean.hashCode(this.protectedA);
         return result * 31 + Boolean.hashCode(this.protectedB);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleImpactModel.Outcome var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.deltaA, var2.deltaA)) {
            return false;
         } else if (!Intrinsics.areEqual(this.deltaB, var2.deltaB)) {
            return false;
         } else if (Double.compare(this.closingSpeed, var2.closingSpeed) != 0) {
            return false;
         } else if (Double.compare(this.damageA, var2.damageA) != 0) {
            return false;
         } else if (Double.compare(this.damageB, var2.damageB) != 0) {
            return false;
         } else if (this.lethalA != var2.lethalA) {
            return false;
         } else if (this.lethalB != var2.lethalB) {
            return false;
         } else if (this.shearA != var2.shearA) {
            return false;
         } else if (this.shearB != var2.shearB) {
            return false;
         } else {
            return this.protectedA != var2.protectedA ? false : this.protectedB == var2.protectedB;
         }
      }
   }

      public static enum Zone {
      BODY,
      WING,
      GEAR;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<VehicleImpactModel.Zone> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleImpactModel.Zone[] $values() {
         return new VehicleImpactModel.Zone[]{BODY, WING, GEAR};
      }
   }

      private static final class ZoneDamage {
      private final double fraction;
      private final boolean lethal;
      private final boolean shear;

      public ZoneDamage(double fraction, boolean lethal, boolean shear) {
         this.fraction = fraction;
         this.lethal = lethal;
         this.shear = shear;
      }

      public final double getFraction() {
         return this.fraction;
      }

      public final boolean getLethal() {
         return this.lethal;
      }

      public final boolean getShear() {
         return this.shear;
      }

      public final double component1() {
         return this.fraction;
      }

      public final boolean component2() {
         return this.lethal;
      }

      public final boolean component3() {
         return this.shear;
      }

      @NotNull
      public final VehicleImpactModel.ZoneDamage copy(double fraction, boolean lethal, boolean shear) {
         return new VehicleImpactModel.ZoneDamage(fraction, lethal, shear);
      }

      // $VF: synthetic method
      public static VehicleImpactModel.ZoneDamage copy$default(
         VehicleImpactModel.ZoneDamage var0, double var1, boolean var3, boolean var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.fraction;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.lethal;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.shear;
         }

         return var0.copy(var1, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "ZoneDamage(fraction=" + this.fraction + ", lethal=" + this.lethal + ", shear=" + this.shear + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.fraction);
         result = result * 31 + Boolean.hashCode(this.lethal);
         return result * 31 + Boolean.hashCode(this.shear);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleImpactModel.ZoneDamage var2)) {
            return false;
         } else if (Double.compare(this.fraction, var2.fraction) != 0) {
            return false;
         } else {
            return this.lethal != var2.lethal ? false : this.shear == var2.shear;
         }
      }
   }
}
