package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.functions.Function5;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileVisualFlights {
   @NotNull
   public static final ProjectileVisualFlights.Companion Companion = new ProjectileVisualFlights.Companion(null);
   @NotNull
   private final LinkedHashMap<UUID, ProjectileVisualFlights.Flight> active = new LinkedHashMap<>();
   @NotNull
   private final LinkedHashSet<UUID> launches = new LinkedHashSet<>();
   @NotNull
   private static final double[] REJOIN;
   public static final int MAX_FLIGHTS = 32768;
   public static final int MAX_LAUNCHES = 8192;

   public final boolean contains(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.active.containsKey(id);
   }

   public final boolean room(boolean transferred) {
      return this.active.size() < 32768 && (transferred || this.launches.size() < 8192);
   }

   public final boolean reserveTransfer(@NotNull Function1<? super UUID, Boolean> canYield, @NotNull Function1<? super UUID, Unit> end) {
      Intrinsics.checkNotNullParameter(canYield, "canYield");
      Intrinsics.checkNotNullParameter(end, "end");
      if (this.room(true)) {
         return true;
      } else {
         int var3 = Math.min(32, this.launches.size());

         for (int var4 = 0; var4 < var3; var4++) {
            int $i$a$_repeat_ProjectileVisualFlights$reserveTransfer$1 = 0;
            UUID id = (UUID)CollectionsKt.first(this.launches);
            this.launches.remove(id);
            if ((Boolean)canYield.invoke(id)) {
               this.active.remove(id);
               end.invoke(id);
               return true;
            }

            this.launches.add(id);
         }

         return false;
      }
   }

   public final void add(@NotNull ProjectileVisualFlights.Flight flight) {
      Intrinsics.checkNotNullParameter(flight, "flight");
      if (!this.room(flight.getTransferred()) || this.active.putIfAbsent(flight.getId(), flight) != null) {
         String var2 = "Check failed.";
         throw new IllegalStateException(var2.toString());
      } else {
         if (!flight.getTransferred()) {
            this.launches.add(flight.getId());
         }
      }
   }

   public final boolean contact(@NotNull UUID id, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(point, "point");
      ProjectileVisualFlights.Flight var10000 = this.active.get(id);
      if (var10000 == null) {
         return false;
      } else {
         ProjectileVisualFlights.Flight flight = var10000;
         flight.setContact(point);
         return true;
      }
   }

   public final void tick(
      int floor,
      @NotNull Function2<? super Vec3, ? super Vec3, Boolean> gap,
      @NotNull Function5<? super UUID, ? super Vec3, ? super Vec3, ? super Integer, ? super Boolean, Unit> sweep,
      @NotNull Function4<? super UUID, ? super Vec3, ? super Vec3, ? super Vec3, Unit> advance,
      @NotNull Function1<? super UUID, Unit> end
   ) {
      Intrinsics.checkNotNullParameter(gap, "gap");
      Intrinsics.checkNotNullParameter(sweep, "sweep");
      Intrinsics.checkNotNullParameter(advance, "advance");
      Intrinsics.checkNotNullParameter(end, "end");
      double floorY = floor;
      Iterator iterator = this.active.values().iterator();

      while (iterator.hasNext()) {
         ProjectileVisualFlights.Flight f;
         LoadedProjectileFlight var10000 = (LoadedProjectileFlight)iterator.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         f = (ProjectileVisualFlights.Flight)var10000;
         Vec3 previous = f.getPosition();
         label74:
         if (!(previous.y < floorY)) {
            if (f.getContact() != null) {
               var10000 = f.getContact();
               Intrinsics.checkNotNull(var10000);
               if (((Vec3)var10000).y < floorY) {
                  break label74;
               }
            }

            Vec3 displayedVelocity = f.getVelocity();
            if (f.getContact() == null) {
               Vec3 startVelocity = f.getVelocity();
               Vec3 motion = f.displacement();
               Vec3 next = previous.add(motion);
               var10000 = LoadedProjectileFlight.INSTANCE;
               Intrinsics.checkNotNull(next);
               Vec3 floorPoint = var10000.floorPoint(previous, next, floor);
               if (f.getMayExtend()) {
                  Vec3 var10002 = floorPoint;
                  if (floorPoint == null) {
                     var10002 = next;
                  }

                  if ((Boolean)gap.invoke(previous, var10002)) {
                     f.setRemaining(12000);
                     f.setMayExtend(false);
                  }
               }

               if (f.getTerrain()) {
                  UUID var10001 = f.getId();
                  Vec3 var10003 = floorPoint;
                  if (floorPoint == null) {
                     var10003 = next;
                  }

                  sweep.invoke(var10001, previous, var10003, f.getRemaining(), f.getFast());
               }

               Vec3 var19 = f.getContact();
               if (var19 == null) {
                  var19 = floorPoint;
                  if (floorPoint == null) {
                     var19 = next;
                  }
               }

               f.setPosition(var19);
               if (floorPoint != null) {
                  f.setRemaining(1);
               }

               f.setVelocity(
                  f.getFast()
                     ? NominalProjectileMotion.afterFastThrowableAirStep(f.getVelocity(), f.getGravity())
                     : NominalProjectileMotion.afterStep(f.getVelocity(), f.getGravity())
               );
               Vec3 var18;
               if (motion == startVelocity) {
                  var18 = f.getVelocity();
               } else {
                  var18 = f.getVelocity().add(motion.subtract(startVelocity));
                  Intrinsics.checkNotNullExpressionValue(var18, "add(...)");
               }

               displayedVelocity = var18;
            } else {
               Vec3 var20 = f.getContact();
               Intrinsics.checkNotNull(var20);
               f.setPosition(var20);
            }

            advance.invoke(f.getId(), previous, f.getPosition(), displayedVelocity);
            f.setRemaining(f.getRemaining() + -1);
            if (f.getRemaining() > 0 && f.getContact() == null) {
               continue;
            }

            iterator.remove();
            if (!f.getTransferred()) {
               this.launches.remove(f.getId());
            }

            end.invoke(f.getId());
            continue;
         }

         iterator.remove();
         if (!f.getTransferred()) {
            this.launches.remove(f.getId());
         }

         end.invoke(f.getId());
      }
   }

   public final void clear() {
      this.active.clear();
      this.launches.clear();
   }

   static {
      double[] var0 = new double[]{0.9453125, 0.6796875, 0.3203125, 0.0546875};
      REJOIN = var0;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Flight {
      @NotNull
      private final UUID id;
      private final boolean fast;
      private final double gravity;
      private int remaining;
      private final boolean terrain;
      private final boolean transferred;
      private boolean mayExtend;
      @NotNull
      private Vec3 position;
      @NotNull
      private Vec3 velocity;
      @Nullable
      private Vec3 contact;
      @Nullable
      private Vec3 offset;
      private int rejoinStep;

      public Flight(
         @NotNull UUID id,
         @NotNull ProjectileVisualSeed seed,
         boolean fast,
         double gravity,
         int remaining,
         boolean terrain,
         boolean transferred,
         boolean mayExtend
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(seed, "seed");
         super();
         this.id = id;
         this.fast = fast;
         this.gravity = gravity;
         this.remaining = remaining;
         this.terrain = terrain;
         this.transferred = transferred;
         this.mayExtend = mayExtend;
         this.position = seed.getPosition();
         this.velocity = seed.getVelocity();
         Vec3 var10001;
         if (!this.transferred) {
            var10001 = null;
         } else {
            double dx = seed.getPosition().x - seed.getPrevious().x - this.velocity.x;
            double dy = seed.getPosition().y - seed.getPrevious().y - this.velocity.y;
            double dz = seed.getPosition().z - seed.getPrevious().z - this.velocity.z;
            double tolerance = Math.max(0.001, Math.max(Math.abs(this.gravity) * 1.01, this.velocity.length() * 0.01));
            var10001 = dx * dx + dy * dy + dz * dz <= tolerance * tolerance ? null : new Vec3(dx, dy, dz);
         }

         this.offset = var10001;
      }

      // $VF: synthetic method
      public Flight(
         UUID var1,
         ProjectileVisualSeed var2,
         boolean var3,
         double var4,
         int var6,
         boolean var7,
         boolean var8,
         boolean var9,
         int var10,
         DefaultConstructorMarker var11
      ) {
         if ((var10 & 128) != 0) {
            var9 = false;
         }

         this(var1, var2, var3, var4, var6, var7, var8, var9);
      }

      @NotNull
      public final UUID getId() {
         return this.id;
      }

      public final boolean getFast() {
         return this.fast;
      }

      public final double getGravity() {
         return this.gravity;
      }

      public final int getRemaining() {
         return this.remaining;
      }

      public final void setRemaining(int var1) {
         this.remaining = <set-?>;
      }

      public final boolean getTerrain() {
         return this.terrain;
      }

      public final boolean getTransferred() {
         return this.transferred;
      }

      public final boolean getMayExtend() {
         return this.mayExtend;
      }

      public final void setMayExtend(boolean var1) {
         this.mayExtend = <set-?>;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.position = <set-?>;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final void setVelocity(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.velocity = <set-?>;
      }

      @Nullable
      public final Vec3 getContact() {
         return this.contact;
      }

      public final void setContact(@Nullable Vec3 var1) {
         this.contact = <set-?>;
      }

      @NotNull
      public final Vec3 displacement() {
         if (this.offset == null) {
            return this.velocity;
         } else {
            Vec3 correction = this.offset;
            double[] var10000 = ProjectileVisualFlights.REJOIN;
            int var4 = this.rejoinStep++;
            double weight = var10000[var4];
            if (this.rejoinStep == ProjectileVisualFlights.REJOIN.length) {
               this.offset = null;
            }

            Vec3 var5 = this.velocity.add(correction.scale(weight));
            Intrinsics.checkNotNullExpressionValue(var5, "add(...)");
            return var5;
         }
      }
   }
}
