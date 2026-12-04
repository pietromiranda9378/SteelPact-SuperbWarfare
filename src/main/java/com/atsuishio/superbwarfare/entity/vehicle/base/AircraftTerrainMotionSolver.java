package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.Iterator;
import kotlin.collections.ArraysKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftTerrainMotionSolver {
   @NotNull
   public static final AircraftTerrainMotionSolver INSTANCE = new AircraftTerrainMotionSolver();
   public static final double MAX_GEAR_STEP_BLOCKS = 1.0;
   private static final double SUPPORT_EPSILON = 1.0E-6;
   private static final double ROLL_TOUCHDOWN_BLOCKS_PER_TICK = 0.15;
   private static final double STEP_CLIMB_TOLERANCE_BLOCKS_PER_TICK = 0.1;
   private static final double GEAR_WALL_STOP_BLOCKS_PER_TICK = 0.25;
   private static final double GEAR_WALL_SPEED_RETENTION = 0.5;

   private AircraftTerrainMotionSolver() {
   }

   public final boolean acceptsGearContact(@NotNull Vec3 normal, @NotNull OBB box) {
      Intrinsics.checkNotNullParameter(normal, "normal");
      Intrinsics.checkNotNullParameter(box, "box");
      if (normal.y <= 0.5) {
         return true;
      } else {
         Vector3d up = box.getAxes()[1];
         return normal.x * up.x + normal.y * up.y + normal.z * up.z >= 0.7071067811865476;
      }
   }

   @NotNull
   public final Vec3 gearSupportReach(@NotNull OBB body, @NotNull OBB gear, @NotNull Vec3 direction) {
      Intrinsics.checkNotNullParameter(body, "body");
      Intrinsics.checkNotNullParameter(gear, "gear");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Vec3 horizontal = new Vec3(direction.x, 0.0, direction.z);
      if (horizontal.lengthSqr() < 1.0E-12) {
         Vec3 var6 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         return var6;
      } else {
         Vec3 unit = horizontal.normalize();
         Vec3 var10000 = unit.scale(Math.max(0.0, gearSupportReach$leading(unit, body) - gearSupportReach$leading(unit, gear)) + 4.0E-6);
         Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
         return var10000;
      }
   }

   @NotNull
   public final AircraftTerrainMotionSolver.Result resolve(
      @NotNull Vec3 requested,
      @NotNull Vec3 incoming,
      boolean previouslyGearSupported,
      @NotNull Vec3 gearSupportReach,
      @NotNull Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> query
   ) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      Intrinsics.checkNotNullParameter(gearSupportReach, "gearSupportReach");
      Intrinsics.checkNotNullParameter(query, "query");
      AircraftTerrainMotionSolver.Result direct = this.sweep(requested, incoming, previouslyGearSupported, query);
      if (!direct.getComplete()) {
         return direct;
      } else {
         boolean touchdown = !previouslyGearSupported && direct.getGearGroundContact() && direct.getGearImpactSpeedBlocksPerTick() <= 0.15;
         if (!previouslyGearSupported && !touchdown) {
            return direct;
         } else if (!(requested.y > 0.1) && !(incoming.y > 0.1)) {
            AircraftTerrainMotionSolver.Result impact = touchdown ? direct : null;
            Vec3 horizontal = new Vec3(requested.x, 0.0, requested.z);
            boolean climbing = requested.y > 0.0 || incoming.y > 0.0;
            double lowest = climbing ? direct.getMovement().y - 1.0E-6 : Double.NEGATIVE_INFINITY;
            if ((direct.getHorizontal() || !direct.getGearGroundContact() && !climbing) && horizontal.add(gearSupportReach).lengthSqr() > 1.0E-12) {
               Vec3 rise = new Vec3(0.0, 1.000001, 0.0);
               Vec3 var10002 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               AircraftTerrainMotionSolver.Query up = (AircraftTerrainMotionSolver.Query)query.invoke(rise, var10002);
               FixedWingContactSweep.Contact upContact = up.getContact();
               if (up.getComplete() && (upContact == null || up.getGear() && upContact.getNormal().y > 0.5)) {
                  if (horizontal.lengthSqr() > 1.0E-12) {
                     AircraftTerrainMotionSolver.Result support = this.stepAt(horizontal, incoming, direct, rise, impact, query);
                     if (support != null) {
                        int $i$a$-takeIf-AircraftTerrainMotionSolver$resolve$1 = 0;
                        AircraftTerrainMotionSolver.Result contact = support.getMovement().y >= lowest ? support : null;
                        if (contact != null) {
                           $i$a$-takeIf-AircraftTerrainMotionSolver$resolve$1 = 0;
                           return contact;
                        }
                     }
                  }

                  AircraftTerrainMotionSolver.Result var23 = this.aheadStep(horizontal, incoming, direct, rise, gearSupportReach, impact, query);
                  if (var23 != null) {
                     int $i$a$-takeIf-AircraftTerrainMotionSolver$resolve$3 = 0;
                     AircraftTerrainMotionSolver.Result var25 = var23.getMovement().y >= lowest ? var23 : null;
                     if (var25 != null) {
                        $i$a$-takeIf-AircraftTerrainMotionSolver$resolve$3 = 0;
                        return var25;
                     }
                  }
               }
            }

            if (previouslyGearSupported && !climbing) {
               if (!direct.getBodyContact() && !direct.getHorizontal() && (!direct.getGearGroundContact() || horizontal.lengthSqr() > 1.0E-12)) {
                  double distance = 1.000001 + direct.getMovement().y;
                  if (distance > 1.0E-6) {
                     Vec3 down = new Vec3(0.0, -distance, 0.0);
                     AircraftTerrainMotionSolver.Query support = (AircraftTerrainMotionSolver.Query)query.invoke(down, direct.getMovement());
                     FixedWingContactSweep.Contact contact = support.getContact();
                     if (support.getComplete()
                        && support.getGear()
                        && contact != null
                        && contact.getNormal().y > 0.5
                        && contact.getPenetrationDepth() <= 1.0E-6) {
                        Vec3 followed = direct.getMovement().add(down.scale(contact.getFraction()));
                        Intrinsics.checkNotNull(followed);
                        return supported$default(this, followed, direct.getVelocity(), followed.y - direct.getMovement().y, false, null, false, 56, null);
                     }

                     if (direct.getGearGroundContact()) {
                        return AircraftTerrainMotionSolver.Result.copy$default(
                           direct, null, null, false, false, false, false, false, 0.0, false, null, false, 0.0, 0.0, false, 15355, null
                        );
                     }
                  }
               }

               return direct;
            } else {
               return direct;
            }
         } else {
            return direct;
         }
      }
   }

   // $VF: synthetic method
   public static AircraftTerrainMotionSolver.Result resolve$default(
      AircraftTerrainMotionSolver var0, Vec3 var1, Vec3 var2, boolean var3, Vec3 var4, Function2 var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = false;
      }

      if ((var6 & 8) != 0) {
         var4 = Vec3.ZERO;
      }

      return var0.resolve(var1, var2, var3, var4, var5);
   }

   private final AircraftTerrainMotionSolver.Result stepAt(
      Vec3 horizontal,
      Vec3 incoming,
      AircraftTerrainMotionSolver.Result direct,
      Vec3 rise,
      AircraftTerrainMotionSolver.Result impact,
      Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> query
   ) {
      AircraftTerrainMotionSolver.Query across = (AircraftTerrainMotionSolver.Query)query.invoke(horizontal, rise);
      if (across.getComplete() && across.getContact() == null) {
         Vec3 down = new Vec3(0.0, -2.000002, 0.0);
         Vec3 var10002 = rise.add(horizontal);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         AircraftTerrainMotionSolver.Query support = (AircraftTerrainMotionSolver.Query)query.invoke(down, var10002);
         FixedWingContactSweep.Contact var10000 = support.getContact();
         if (var10000 == null) {
            return null;
         } else {
            FixedWingContactSweep.Contact contact = var10000;
            if (support.getComplete() && support.getGear() && !(contact.getNormal().y <= 0.5) && !(contact.getPenetrationDepth() > 1.0E-6)) {
               double height = rise.y + down.y * contact.getFraction();
               if (-1.000001 <= height ? !(height <= 1.000001) : true) {
                  return null;
               } else {
                  Vec3 stepped = new Vec3(horizontal.x, height, horizontal.z);
                  return this.supported(stepped, incoming, stepped.y - direct.getMovement().y, direct.getHorizontal() || height > 1.0E-6, impact, true);
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private final AircraftTerrainMotionSolver.Result aheadStep(
      Vec3 horizontal,
      Vec3 incoming,
      AircraftTerrainMotionSolver.Result direct,
      Vec3 rise,
      Vec3 gearSupportReach,
      AircraftTerrainMotionSolver.Result impact,
      Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> query
   ) {
      if (gearSupportReach.lengthSqr() <= 1.0E-12) {
         return null;
      } else {
         Vec3 supportDestination = horizontal.add(gearSupportReach);
         Intrinsics.checkNotNull(supportDestination);
         AircraftTerrainMotionSolver.Query across = (AircraftTerrainMotionSolver.Query)query.invoke(supportDestination, rise);
         if (!direct.getBodyContact() && direct.getHorizontal() && across.getComplete() && across.getContact() != null && !across.getGear()) {
            Vec3 var10005 = supportDestination.scale(across.getContact().getFraction());
            Intrinsics.checkNotNullExpressionValue(var10005, "scale(...)");
            AircraftTerrainMotionSolver.Result destination = this.partialStepImpact(horizontal, incoming, direct, rise, var10005, query);
            if (destination != null) {
               int $i$a$-let-AircraftTerrainMotionSolver$aheadStep$1 = 0;
               return destination;
            }
         }

         if (across.getComplete() && across.getContact() == null) {
            Vec3 destination = rise.add(supportDestination);
            Vec3 down = new Vec3(0.0, -2.000002, 0.0);
            Intrinsics.checkNotNull(destination);
            AircraftTerrainMotionSolver.Query support = (AircraftTerrainMotionSolver.Query)query.invoke(down, destination);
            FixedWingContactSweep.Contact var10000 = support.getContact();
            if (var10000 == null) {
               return null;
            } else {
               FixedWingContactSweep.Contact contact = var10000;
               if (support.getComplete() && support.getGear() && !(contact.getNormal().y <= 0.5) && !(contact.getPenetrationDepth() > 1.0E-6)) {
                  double height = destination.y + down.y * contact.getFraction();
                  Vec3 stepped = new Vec3(horizontal.x, height, horizontal.z);
                  Vec3 var10001 = new Vec3(0.0, height - rise.y, 0.0);
                  Vec3 var10002 = rise.add(horizontal);
                  Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
                  AircraftTerrainMotionSolver.Query actualDescent = (AircraftTerrainMotionSolver.Query)query.invoke(var10001, var10002);
                  FixedWingContactSweep.Contact actualContact = actualDescent.getContact();
                  return (-1.0 <= height ? height <= 1.000001 : false)
                        && actualDescent.getComplete()
                        && (actualContact == null || actualDescent.getGear() && actualContact.getNormal().y > 0.5 && actualContact.getFraction() >= 0.999999)
                     ? this.supported(stepped, incoming, stepped.y - direct.getMovement().y, direct.getHorizontal() || height > 1.0E-6, impact, true)
                     : null;
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      }
   }

   private final AircraftTerrainMotionSolver.Result partialStepImpact(
      Vec3 horizontal,
      Vec3 incoming,
      AircraftTerrainMotionSolver.Result direct,
      Vec3 rise,
      Vec3 raisedContact,
      Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> query
   ) {
      Vec3 down = new Vec3(0.0, -2.000002, 0.0);
      Double var10000 = partialStepImpact$supportHeight(query, down, rise, raisedContact);
      if (var10000 == null) {
         return null;
      } else {
         double height = var10000;
         Vec3 offset = new Vec3(0.0, height + 1.0E-6, 0.0);
         AircraftTerrainMotionSolver.Result stepped = this.sweep(horizontal, incoming, true, AircraftTerrainMotionSolver::partialStepImpact$lambda$7);
         if (stepped.getComplete()
            && (stepped.getBodyContact() || !(stepped.getMovement().subtract(horizontal).lengthSqr() > 1.0E-12))
            && !(stepped.getMovement().dot(horizontal) <= direct.getMovement().dot(horizontal) + 1.0E-6)) {
            var10000 = partialStepImpact$supportHeight(query, down, rise, stepped.getMovement());
            if (var10000 != null) {
               double finalHeight = var10000;
               if (Math.abs(finalHeight - height) > 1.0E-6) {
                  return null;
               } else {
                  Vec3 var10001 = stepped.getMovement().add(0.0, height, 0.0);
                  Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                  return AircraftTerrainMotionSolver.Result.copy$default(
                     stepped,
                     var10001,
                     new Vec3(stepped.getVelocity().x, 0.0, stepped.getVelocity().z),
                     true,
                     false,
                     true,
                     false,
                     true,
                     0.0,
                     false,
                     null,
                     true,
                     0.0,
                     height - direct.getMovement().y,
                     true,
                     936,
                     null
                  );
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private final AircraftTerrainMotionSolver.Result supported(
      Vec3 movement, Vec3 incoming, double adjustment, boolean stepped, AircraftTerrainMotionSolver.Result impact, boolean climb
   ) {
      AircraftTerrainMotionSolver.Result var10000;
      Vec3 var10003;
      FixedWingImpactModel.Damage var10011;
      label20: {
         var10000 = new AircraftTerrainMotionSolver.Result;
         var10003 = new Vec3(incoming.x, climb ? Math.max(0.0, incoming.y) : 0.0, incoming.z);
         if (impact != null) {
            var10011 = impact.getDamage();
            if (var10011 != null) {
               break label20;
            }
         }

         var10011 = new FixedWingImpactModel.Damage(0.0, false);
      }

      var10000./* $VF: Unable to resugar constructor */<init>(
         movement,
         var10003,
         true,
         false,
         true,
         false,
         true,
         0.0,
         true,
         var10011,
         true,
         impact != null ? impact.getGearImpactSpeedBlocksPerTick() : 0.0,
         adjustment,
         stepped
      );
      return var10000;
   }

   // $VF: synthetic method
   static AircraftTerrainMotionSolver.Result supported$default(
      AircraftTerrainMotionSolver var0,
      Vec3 var1,
      Vec3 var2,
      double var3,
      boolean var5,
      AircraftTerrainMotionSolver.Result var6,
      boolean var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 8) != 0) {
         var5 = false;
      }

      if ((var8 & 16) != 0) {
         var6 = null;
      }

      if ((var8 & 32) != 0) {
         var7 = false;
      }

      return var0.supported(var1, var2, var3, var5, var6, var7);
   }

   private final AircraftTerrainMotionSolver.Result sweep(
      Vec3 requested, Vec3 incoming, boolean groundRoll, Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> query
   ) {
      Vec3 velocity = incoming;
      Vec3 admitted = Vec3.ZERO;
      Vec3 remaining = requested;
      boolean below = false;
      boolean horizontal = false;
      boolean vertical = false;
      boolean bodyContact = false;
      boolean gearContact = false;
      boolean gearGroundContact = false;
      double gearImpactSpeedBlocksPerTick = 0.0;
      double gearStrikeSpeedSquared = 0.0;
      double normalSpeedSquared = 0.0;
      boolean complete = true;

      for (int iteration = 0; iteration < 4; iteration++) {
         Intrinsics.checkNotNull(admitted);
         AircraftTerrainMotionSolver.Query sample = (AircraftTerrainMotionSolver.Query)query.invoke(remaining, admitted);
         if (!sample.getComplete()) {
            complete = false;
            break;
         }

         FixedWingContactSweep.Contact contact = sample.getContact();
         if (contact == null) {
            admitted = admitted.add(remaining);
            break;
         }

         Vec3 normal = contact.getNormal();
         double into = remaining.dot(normal);
         if (contact.getInitiallyOverlapping() && contact.getPenetrationDepth() > 1.0E-7) {
            admitted = admitted.add(normal.scale(RangesKt.coerceAtMost(contact.getPenetrationDepth() + 1.0E-7, 0.5)));
         }

         admitted = admitted.add(remaining.scale(contact.getFraction()));
         remaining = remaining.scale(1.0 - contact.getFraction());
         if (into < 0.0) {
            remaining = remaining.subtract(normal.scale(remaining.dot(normal)));
         }

         boolean wheelFace = sample.getGear() && Math.abs(normal.y) <= 0.5;
         double velocityInto = velocity.dot(normal);
         if (velocityInto < 0.0) {
            double kept = wheelFace && -velocityInto > 0.25 ? velocityInto * 0.5 : 0.0;
            velocity = velocity.subtract(normal.scale(velocityInto - kept));
         }

         below = below || normal.y > 0.5;
         horizontal = horizontal || Math.abs(normal.x) > 0.5 || Math.abs(normal.z) > 0.5;
         vertical = vertical || Math.abs(normal.y) > 0.5;
         if (sample.getGear()) {
            gearContact = true;
            if (normal.y > 0.5) {
               gearGroundContact = true;
               gearImpactSpeedBlocksPerTick = Math.max(gearImpactSpeedBlocksPerTick, Math.max(0.0, -incoming.dot(normal)));
            } else {
               double speed = Math.max(0.0, -incoming.dot(normal)) * 20.0;
               gearStrikeSpeedSquared = Math.max(gearStrikeSpeedSquared, speed * speed);
            }
         } else {
            bodyContact = true;
            double speed = Math.max(0.0, -incoming.dot(normal)) * 20.0;
            normalSpeedSquared = Math.max(normalSpeedSquared, speed * speed);
         }

         if (remaining.lengthSqr() < 1.0E-14 && contact.getPenetrationDepth() <= 1.0E-7) {
            break;
         }
      }

      double totalSquared = incoming.lengthSqr() * 400.0;
      FixedWingImpactModel.Damage damage = new FixedWingImpactModel.Damage(0.0, false);
      if (bodyContact) {
         damage = FixedWingImpactModel.INSTANCE
            .evaluate(RangesKt.coerceAtMost(normalSpeedSquared, totalSquared), totalSquared, false, groundRoll || gearGroundContact);
      }

      if (gearGroundContact) {
         double sink = gearImpactSpeedBlocksPerTick * 20.0;
         damage = FixedWingImpactModel.INSTANCE
            .strongest(
               damage,
               FixedWingImpactModel.evaluate$default(
                  FixedWingImpactModel.INSTANCE, RangesKt.coerceAtMost(sink * sink, totalSquared), totalSquared, true, false, 8, null
               )
            );
      }

      if (gearStrikeSpeedSquared > 0.0) {
         damage = FixedWingImpactModel.INSTANCE
            .strongest(damage, FixedWingImpactModel.INSTANCE.gearStrike(RangesKt.coerceAtMost(gearStrikeSpeedSquared, totalSquared)));
      }

      Intrinsics.checkNotNull(admitted);
      Vec3 var35 = complete ? velocity : Vec3.ZERO;
      Intrinsics.checkNotNull(var35);
      return new AircraftTerrainMotionSolver.Result(
         admitted,
         var35,
         below,
         horizontal,
         vertical,
         bodyContact,
         gearContact,
         normalSpeedSquared,
         complete,
         damage,
         gearGroundContact,
         gearImpactSpeedBlocksPerTick,
         0.0,
         false,
         12288,
         null
      );
   }

   private static final double gearSupportReach$leading(Vec3 unit, OBB box) {
      Vector3d[] axes = box.getAxes();
      double[] var4 = new double[]{box.extents().x, box.extents().y, box.extents().z};
      double[] extents = var4;
      double var10000 = box.center.x * unit.x + box.center.z * unit.z;
      Iterable var17 = (Iterable)ArraysKt.getIndices(axes);
      double var11 = var10000;
      double var5 = 0.0;
      Iterator var7 = var17.iterator();

      while (var7.hasNext()) {
         int var8 = ((IntIterator)var7).nextInt();
         int $i$a$-sumOfDouble-AircraftTerrainMotionSolver$gearSupportReach$leading$1 = 0;
         double var15 = Math.abs(axes[var8].x * unit.x + axes[var8].z * unit.z) * extents[var8];
         var5 += var15;
      }

      return var11 + var5;
   }

   private static final Double partialStepImpact$supportHeight(
      Function2<? super Vec3, ? super Vec3, AircraftTerrainMotionSolver.Query> $query, Vec3 down, Vec3 $rise, Vec3 destination
   ) {
      Vec3 var10002 = $rise.add(destination.x, 0.0, destination.z);
      Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
      AircraftTerrainMotionSolver.Query sample = (AircraftTerrainMotionSolver.Query)$query.invoke(down, var10002);
      FixedWingContactSweep.Contact var10000 = sample.getContact();
      if (var10000 == null) {
         return null;
      } else {
         FixedWingContactSweep.Contact contact = var10000;
         if (sample.getComplete() && sample.getGear() && !(contact.getNormal().y <= 0.5) && !(contact.getPenetrationDepth() > 1.0E-6)) {
            Double var6 = $rise.y + down.y * contact.getFraction();
            double it = var6.doubleValue();
            int $i$a$-takeIf-AircraftTerrainMotionSolver$partialStepImpact$supportHeight$1 = 0;
            return it > 1.0E-6 && it <= 1.000001 ? var6 : null;
         } else {
            return null;
         }
      }
   }

   private static final AircraftTerrainMotionSolver.Query partialStepImpact$lambda$7(Function2 $query, Vec3 $offset, Vec3 movement, Vec3 admitted) {
      Intrinsics.checkNotNullParameter($query, "$query");
      Intrinsics.checkNotNullParameter($offset, "$offset");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(admitted, "admitted");
      Vec3 var10002 = $offset.add(admitted);
      Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
      return (AircraftTerrainMotionSolver.Query)$query.invoke(movement, var10002);
   }

      public static final class Query {
      @Nullable
      private final FixedWingContactSweep.Contact contact;
      private final boolean gear;
      private final boolean complete;

      public Query(@Nullable FixedWingContactSweep.Contact contact, boolean gear, boolean complete) {
         this.contact = contact;
         this.gear = gear;
         this.complete = complete;
      }

      @Nullable
      public final FixedWingContactSweep.Contact getContact() {
         return this.contact;
      }

      public final boolean getGear() {
         return this.gear;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      @Nullable
      public final FixedWingContactSweep.Contact component1() {
         return this.contact;
      }

      public final boolean component2() {
         return this.gear;
      }

      public final boolean component3() {
         return this.complete;
      }

      @NotNull
      public final AircraftTerrainMotionSolver.Query copy(@Nullable FixedWingContactSweep.Contact contact, boolean gear, boolean complete) {
         return new AircraftTerrainMotionSolver.Query(contact, gear, complete);
      }

      // $VF: synthetic method
      public static AircraftTerrainMotionSolver.Query copy$default(
         AircraftTerrainMotionSolver.Query var0, FixedWingContactSweep.Contact var1, boolean var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.contact;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.gear;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.complete;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Query(contact=" + this.contact + ", gear=" + this.gear + ", complete=" + this.complete + ")";
      }

      @Override
      public int hashCode() {
         int result = this.contact == null ? 0 : this.contact.hashCode();
         result = result * 31 + Boolean.hashCode(this.gear);
         return result * 31 + Boolean.hashCode(this.complete);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftTerrainMotionSolver.Query var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.contact, var2.contact)) {
            return false;
         } else {
            return this.gear != var2.gear ? false : this.complete == var2.complete;
         }
      }
   }

      public static final class Result {
      @NotNull
      private final Vec3 movement;
      @NotNull
      private final Vec3 velocity;
      private final boolean below;
      private final boolean horizontal;
      private final boolean vertical;
      private final boolean bodyContact;
      private final boolean gearContact;
      private final double normalSpeedSquared;
      private final boolean complete;
      @NotNull
      private final FixedWingImpactModel.Damage damage;
      private final boolean gearGroundContact;
      private final double gearImpactSpeedBlocksPerTick;
      private final double supportAdjustmentBlocks;
      private final boolean gearStepUsed;

      public Result(
         @NotNull Vec3 movement,
         @NotNull Vec3 velocity,
         boolean below,
         boolean horizontal,
         boolean vertical,
         boolean bodyContact,
         boolean gearContact,
         double normalSpeedSquared,
         boolean complete,
         @NotNull FixedWingImpactModel.Damage damage,
         boolean gearGroundContact,
         double gearImpactSpeedBlocksPerTick,
         double supportAdjustmentBlocks,
         boolean gearStepUsed
      ) {
         Intrinsics.checkNotNullParameter(movement, "movement");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(damage, "damage");
         super();
         this.movement = movement;
         this.velocity = velocity;
         this.below = below;
         this.horizontal = horizontal;
         this.vertical = vertical;
         this.bodyContact = bodyContact;
         this.gearContact = gearContact;
         this.normalSpeedSquared = normalSpeedSquared;
         this.complete = complete;
         this.damage = damage;
         this.gearGroundContact = gearGroundContact;
         this.gearImpactSpeedBlocksPerTick = gearImpactSpeedBlocksPerTick;
         this.supportAdjustmentBlocks = supportAdjustmentBlocks;
         this.gearStepUsed = gearStepUsed;
      }

      // $VF: synthetic method
      public Result(
         Vec3 var1,
         Vec3 var2,
         boolean var3,
         boolean var4,
         boolean var5,
         boolean var6,
         boolean var7,
         double var8,
         boolean var10,
         FixedWingImpactModel.Damage var11,
         boolean var12,
         double var13,
         double var15,
         boolean var17,
         int var18,
         DefaultConstructorMarker var19
      ) {
         if ((var18 & 4096) != 0) {
            var15 = 0.0;
         }

         if ((var18 & 8192) != 0) {
            var17 = false;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12, var13, var15, var17);
      }

      @NotNull
      public final Vec3 getMovement() {
         return this.movement;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final boolean getBelow() {
         return this.below;
      }

      public final boolean getHorizontal() {
         return this.horizontal;
      }

      public final boolean getVertical() {
         return this.vertical;
      }

      public final boolean getBodyContact() {
         return this.bodyContact;
      }

      public final boolean getGearContact() {
         return this.gearContact;
      }

      public final double getNormalSpeedSquared() {
         return this.normalSpeedSquared;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      @NotNull
      public final FixedWingImpactModel.Damage getDamage() {
         return this.damage;
      }

      public final boolean getGearGroundContact() {
         return this.gearGroundContact;
      }

      public final double getGearImpactSpeedBlocksPerTick() {
         return this.gearImpactSpeedBlocksPerTick;
      }

      public final double getSupportAdjustmentBlocks() {
         return this.supportAdjustmentBlocks;
      }

      public final boolean getGearStepUsed() {
         return this.gearStepUsed;
      }

      @NotNull
      public final Vec3 component1() {
         return this.movement;
      }

      @NotNull
      public final Vec3 component2() {
         return this.velocity;
      }

      public final boolean component3() {
         return this.below;
      }

      public final boolean component4() {
         return this.horizontal;
      }

      public final boolean component5() {
         return this.vertical;
      }

      public final boolean component6() {
         return this.bodyContact;
      }

      public final boolean component7() {
         return this.gearContact;
      }

      public final double component8() {
         return this.normalSpeedSquared;
      }

      public final boolean component9() {
         return this.complete;
      }

      @NotNull
      public final FixedWingImpactModel.Damage component10() {
         return this.damage;
      }

      public final boolean component11() {
         return this.gearGroundContact;
      }

      public final double component12() {
         return this.gearImpactSpeedBlocksPerTick;
      }

      public final double component13() {
         return this.supportAdjustmentBlocks;
      }

      public final boolean component14() {
         return this.gearStepUsed;
      }

      @NotNull
      public final AircraftTerrainMotionSolver.Result copy(
         @NotNull Vec3 movement,
         @NotNull Vec3 velocity,
         boolean below,
         boolean horizontal,
         boolean vertical,
         boolean bodyContact,
         boolean gearContact,
         double normalSpeedSquared,
         boolean complete,
         @NotNull FixedWingImpactModel.Damage damage,
         boolean gearGroundContact,
         double gearImpactSpeedBlocksPerTick,
         double supportAdjustmentBlocks,
         boolean gearStepUsed
      ) {
         Intrinsics.checkNotNullParameter(movement, "movement");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(damage, "damage");
         return new AircraftTerrainMotionSolver.Result(
            movement,
            velocity,
            below,
            horizontal,
            vertical,
            bodyContact,
            gearContact,
            normalSpeedSquared,
            complete,
            damage,
            gearGroundContact,
            gearImpactSpeedBlocksPerTick,
            supportAdjustmentBlocks,
            gearStepUsed
         );
      }

      // $VF: synthetic method
      public static AircraftTerrainMotionSolver.Result copy$default(
         AircraftTerrainMotionSolver.Result var0,
         Vec3 var1,
         Vec3 var2,
         boolean var3,
         boolean var4,
         boolean var5,
         boolean var6,
         boolean var7,
         double var8,
         boolean var10,
         FixedWingImpactModel.Damage var11,
         boolean var12,
         double var13,
         double var15,
         boolean var17,
         int var18,
         Object var19
      ) {
         if ((var18 & 1) != 0) {
            var1 = var0.movement;
         }

         if ((var18 & 2) != 0) {
            var2 = var0.velocity;
         }

         if ((var18 & 4) != 0) {
            var3 = var0.below;
         }

         if ((var18 & 8) != 0) {
            var4 = var0.horizontal;
         }

         if ((var18 & 16) != 0) {
            var5 = var0.vertical;
         }

         if ((var18 & 32) != 0) {
            var6 = var0.bodyContact;
         }

         if ((var18 & 64) != 0) {
            var7 = var0.gearContact;
         }

         if ((var18 & 128) != 0) {
            var8 = var0.normalSpeedSquared;
         }

         if ((var18 & 256) != 0) {
            var10 = var0.complete;
         }

         if ((var18 & 512) != 0) {
            var11 = var0.damage;
         }

         if ((var18 & 1024) != 0) {
            var12 = var0.gearGroundContact;
         }

         if ((var18 & 2048) != 0) {
            var13 = var0.gearImpactSpeedBlocksPerTick;
         }

         if ((var18 & 4096) != 0) {
            var15 = var0.supportAdjustmentBlocks;
         }

         if ((var18 & 8192) != 0) {
            var17 = var0.gearStepUsed;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var10, var11, var12, var13, var15, var17);
      }

      @NotNull
      @Override
      public String toString() {
         return "Result(movement="
            + this.movement
            + ", velocity="
            + this.velocity
            + ", below="
            + this.below
            + ", horizontal="
            + this.horizontal
            + ", vertical="
            + this.vertical
            + ", bodyContact="
            + this.bodyContact
            + ", gearContact="
            + this.gearContact
            + ", normalSpeedSquared="
            + this.normalSpeedSquared
            + ", complete="
            + this.complete
            + ", damage="
            + this.damage
            + ", gearGroundContact="
            + this.gearGroundContact
            + ", gearImpactSpeedBlocksPerTick="
            + this.gearImpactSpeedBlocksPerTick
            + ", supportAdjustmentBlocks="
            + this.supportAdjustmentBlocks
            + ", gearStepUsed="
            + this.gearStepUsed
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.movement.hashCode();
         result = result * 31 + this.velocity.hashCode();
         result = result * 31 + Boolean.hashCode(this.below);
         result = result * 31 + Boolean.hashCode(this.horizontal);
         result = result * 31 + Boolean.hashCode(this.vertical);
         result = result * 31 + Boolean.hashCode(this.bodyContact);
         result = result * 31 + Boolean.hashCode(this.gearContact);
         result = result * 31 + Double.hashCode(this.normalSpeedSquared);
         result = result * 31 + Boolean.hashCode(this.complete);
         result = result * 31 + this.damage.hashCode();
         result = result * 31 + Boolean.hashCode(this.gearGroundContact);
         result = result * 31 + Double.hashCode(this.gearImpactSpeedBlocksPerTick);
         result = result * 31 + Double.hashCode(this.supportAdjustmentBlocks);
         return result * 31 + Boolean.hashCode(this.gearStepUsed);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftTerrainMotionSolver.Result var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.movement, var2.movement)) {
            return false;
         } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
            return false;
         } else if (this.below != var2.below) {
            return false;
         } else if (this.horizontal != var2.horizontal) {
            return false;
         } else if (this.vertical != var2.vertical) {
            return false;
         } else if (this.bodyContact != var2.bodyContact) {
            return false;
         } else if (this.gearContact != var2.gearContact) {
            return false;
         } else if (Double.compare(this.normalSpeedSquared, var2.normalSpeedSquared) != 0) {
            return false;
         } else if (this.complete != var2.complete) {
            return false;
         } else if (!Intrinsics.areEqual(this.damage, var2.damage)) {
            return false;
         } else if (this.gearGroundContact != var2.gearGroundContact) {
            return false;
         } else if (Double.compare(this.gearImpactSpeedBlocksPerTick, var2.gearImpactSpeedBlocksPerTick) != 0) {
            return false;
         } else {
            return Double.compare(this.supportAdjustmentBlocks, var2.supportAdjustmentBlocks) != 0 ? false : this.gearStepUsed == var2.gearStepUsed;
         }
      }
   }
}
