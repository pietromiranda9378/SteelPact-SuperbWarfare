package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftBombPredictor {
   @NotNull
   public static final AircraftBombPredictor INSTANCE = new AircraftBombPredictor();
   public static final int MAX_FLIGHT_TICKS = 600;

   private AircraftBombPredictor() {
   }

   @Nullable
   public final Vec3 nextLaunchPosition$superbwarfare(
      @NotNull JsonObject mount, @NotNull JsonObject store, int totalCapacity, int remaining, @Nullable String storeId
   ) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
      JsonElement var10002 = store.get("Capacity");
      int perRack = var10000.mountCapacity(mount, var10002 != null ? var10002.getAsInt() : 1);
      if (totalCapacity > 0 && totalCapacity % perRack == 0) {
         int copies = totalCapacity / perRack;
         boolean var9;
         if (1 <= copies) {
            JsonElement var10001 = mount.get("Internal");
            var9 = copies <= ((var10001 != null ? var10001.getAsBoolean() : false) ? 512 : 12);
         } else {
            var9 = false;
         }

         if (!var9) {
            return null;
         } else if (1 <= remaining ? remaining > totalCapacity : true) {
            return null;
         } else {
            int fired = totalCapacity - remaining;
            return AircraftPylonRacks.INSTANCE.launchPoint(mount, store, copies, fired, storeId);
         }
      } else {
         return null;
      }
   }

   // $VF: synthetic method
   public static Vec3 nextLaunchPosition$superbwarfare$default(
      AircraftBombPredictor var0, JsonObject var1, JsonObject var2, int var3, int var4, String var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.nextLaunchPosition$superbwarfare(var1, var2, var3, var4, var5);
   }

   @JvmStatic
   public static final boolean isFreeFall(@Nullable JsonObject store) {
      String var1;
      label30: {
         if (store != null) {
            JsonElement var10000 = store.get("Category");
            if (var10000 != null) {
               var1 = var10000.getAsString();
               break label30;
            }
         }

         var1 = null;
      }

      if (Intrinsics.areEqual(var1, "BOMB")) {
         label22: {
            JsonObject var2 = store.getAsJsonObject("Bomb");
            if (var2 != null) {
               JsonElement var3 = var2.get("Mode");
               if (var3 != null) {
                  var1 = var3.getAsString();
                  break label22;
               }
            }

            var1 = null;
         }

         if (Intrinsics.areEqual(var1, "DUMB")) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final double entityGravity(@NotNull JsonObject bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      return bomb.get("Gravity").getAsFloat();
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Vec3 predictImpact(@NotNull VehicleEntity vehicle, @NotNull String weaponId, @Nullable AircraftBombPredictor.Release release) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      String var10000 = AircraftStoreWeapons.INSTANCE.mountId(weaponId);
      if (var10000 == null) {
         return null;
      } else {
         String key = var10000;
         JsonObject var48 = AircraftArmamentManager.definition(vehicle);
         if (var48 == null) {
            return null;
         } else {
            JsonObject def = var48;
            Iterable $this$firstOrNull$iv = AircraftArmamentRegistry.INSTANCE.mounts(def);
            int $i$f$firstOrNull = 0;
            Iterator remaining = $this$firstOrNull$iv.iterator();

            while (true) {
               if (remaining.hasNext()) {
                  Object element$iv = remaining.next();
                  JsonObject it = (JsonObject)element$iv;
                  int $i$a$_firstOrNull_AircraftBombPredictor$predictImpact$mount$1 = 0;
                  if (!Intrinsics.areEqual(it.get("Id").getAsString(), key)) {
                     continue;
                  }

                  var10000 = (String)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            JsonObject var50 = (JsonObject)var10000;
            if ((JsonObject)var10000 == null) {
               return null;
            } else {
               JsonObject mount = var50;
               JsonObject var51 = AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(vehicle, key);
               if (var51 == null) {
                  return null;
               } else {
                  JsonObject store = var51;
                  if (!isFreeFall(store)) {
                     return null;
                  } else {
                     JsonObject var52 = store.getAsJsonObject("Bomb");
                     if (var52 == null) {
                        return null;
                     } else {
                        JsonObject bomb = var52;
                        $i$f$firstOrNull = AircraftArmamentManager.INSTANCE.mountCapacity$superbwarfare(vehicle, key);
                        int remainingx = AircraftArmamentManager.INSTANCE.mountRemaining$superbwarfare(vehicle, key);
                        if (remainingx <= 0) {
                           return null;
                        } else {
                           Vec3 var53 = INSTANCE.nextLaunchPosition$superbwarfare(
                              mount, store, $i$f$firstOrNull, remainingx, AircraftArmamentManager.INSTANCE.equippedStoreId$superbwarfare(vehicle, key)
                           );
                           if (var53 == null) {
                              return null;
                           } else {
                              Vec3 var54 = null;
                              Vec3 neutral;
                              label176: {
                                 neutral = var53;
                                 if (release != null) {
                                    var54 = release.getMotion();
                                    if (var54 != null) {
                                       break label176;
                                    }
                                 }

                                 var54 = vehicle.getDeltaMovement();
                              }

                              Vec3 platformMotion = var54;
                              int posIndex = ($i$f$firstOrNull - remainingx) % AircraftArmamentRegistry.INSTANCE.mountPositions(mount).size();
                              Vec3 local = vehicle.hasVariableWingSweep()
                                 ? AircraftMountSweep.Companion.positionAtFraction(mount, posIndex, neutral, vehicle.getSynchedWingSweep())
                                 : AircraftMountSweep.Companion.position(mount, posIndex, neutral, platformMotion.length());
                              Vec3 origin = AircraftBombFlight.launchOrigin(vehicle, local);
                              if (release != null) {
                                 origin = origin.add(release.getPosition().subtract(vehicle.position()));
                              }

                              Intrinsics.checkNotNull(platformMotion);
                              Vec3 motion = AircraftBombFlight.initialMotion(platformMotion);

                              AircraftBombRetarder level;
                              try {
                                 AircraftBombRetarder.Configuration var55 = AircraftBombRetarder.Companion.resolveFromBomb(store, bomb);
                                 AircraftBombRetarder var56;
                                 if (var55 != null) {
                                    AircraftBombRetarder.Configuration drag = var55;
                                    AircraftBombRetarder.Companion var19 = AircraftBombRetarder.Companion;
                                    int $i$a$_let_AircraftBombPredictor$predictImpact$retarder$1 = 0;
                                    var56 = var19.start(drag);
                                 } else {
                                    var56 = null;
                                 }

                                 level = var56;
                              } catch (RuntimeException var33) {
                                 return null;
                              }

                              AircraftBombRetarder retarder = level;
                              Level levelx = vehicle.level();
                              double drag = level != null ? 0.0 : bomb.get("DragMultiplier").getAsDouble();
                              AircraftBombPredictor this_$iv = INSTANCE;
                              double gravity$iv = entityGravity(bomb);
                              int $i$f$trace$superbwarfare = 0;
                              double var24 = origin.x;
                              if (!Double.isInfinite(var24) && !Double.isNaN(var24)) {
                                 var24 = origin.y;
                                 if (!Double.isInfinite(var24) && !Double.isNaN(var24)) {
                                    var24 = origin.z;
                                    if (!Double.isInfinite(var24) && !Double.isNaN(var24)) {
                                       var24 = motion.x;
                                       if (!Double.isInfinite(var24) && !Double.isNaN(var24)) {
                                          var24 = motion.y;
                                          if (!Double.isInfinite(var24) && !Double.isNaN(var24)) {
                                             var24 = motion.z;
                                             if (!Double.isInfinite(var24)
                                                && !Double.isNaN(var24)
                                                && !Double.isInfinite(gravity$iv)
                                                && !Double.isNaN(gravity$iv)
                                                && !Double.isInfinite(drag)
                                                && !Double.isNaN(drag)) {
                                                Vec3 point$iv = origin;
                                                Vec3 velocity$iv = motion;

                                                for (int tick$iv = 0; tick$iv < 600; tick$iv++) {
                                                   Vec3 next$iv = point$iv.add(velocity$iv);
                                                   Intrinsics.checkNotNull(next$iv);
                                                   int $i$a$_trace$superbwarfare_AircraftBombPredictor$predictImpact$1 = 0;
                                                   Intrinsics.checkNotNull(levelx);
                                                   AircraftBombPredictor.Hit hit$iv = terrainSegment(levelx, point$iv, next$iv, vehicle);
                                                   if (hit$iv == AircraftBombPredictor.Hit.UNKNOWN) {
                                                      return null;
                                                   }

                                                   if (hit$iv.getPoint() != null) {
                                                      return hit$iv.getPoint();
                                                   }

                                                   point$iv = next$iv;
                                                   velocity$iv = AircraftBombFlight.afterPredictedAirStep(velocity$iv, gravity$iv, drag, retarder);
                                                }

                                                return null;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }

                              return null;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static Vec3 predictImpact$default(VehicleEntity var0, String var1, AircraftBombPredictor.Release var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = null;
      }

      return predictImpact(var0, var1, var2);
   }

   @JvmStatic
   @NotNull
   public static final AircraftBombPredictor.Hit terrainSegment(@NotNull Level level, @NotNull Vec3 from, @NotNull Vec3 to, @NotNull Entity source) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(source, "source");
      if (!level.hasChunkAt(BlockPos.containing((Position)to))) {
         return AircraftBombPredictor.Hit.UNKNOWN;
      } else {
         Block var5 = Block.COLLIDER;
         Fluid var6 = Fluid.NONE;
         BlockHitResult hit = level.clip(new ClipContext(from, to, source, var5, var6) {
            public VoxelShape getBlockShape(BlockState state, BlockGetter getter, BlockPos pos) {
               Intrinsics.checkNotNullParameter(state, "state");
               Intrinsics.checkNotNullParameter(getter, "getter");
               Intrinsics.checkNotNullParameter(pos, "pos");
               VoxelShape var10000 = Block.COLLIDER.get(state, getter, pos, CollisionContext.empty());
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               return var10000;
            }
         });
         return hit.getType() == Type.BLOCK
            ? new AircraftBombPredictor.Hit(hit.getLocation())
            : (to.y < level.getMinBuildHeight() ? AircraftBombPredictor.Hit.UNKNOWN : AircraftBombPredictor.Hit.NONE);
      }
   }

   @Nullable
   public final Vec3 trace$superbwarfare(
      @NotNull Vec3 origin,
      @NotNull Vec3 motion,
      double gravity,
      double drag,
      @Nullable AircraftBombRetarder retarder,
      @NotNull Function2<? super Vec3, ? super Vec3, AircraftBombPredictor.Hit> segment
   ) {
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(segment, "segment");
      int $i$f$trace$superbwarfare = 0;
      double point = origin.x;
      if (!Double.isInfinite(point) && !Double.isNaN(point)) {
         point = origin.y;
         if (!Double.isInfinite(point) && !Double.isNaN(point)) {
            point = origin.z;
            if (!Double.isInfinite(point) && !Double.isNaN(point)) {
               point = motion.x;
               if (!Double.isInfinite(point) && !Double.isNaN(point)) {
                  point = motion.y;
                  if (!Double.isInfinite(point) && !Double.isNaN(point)) {
                     point = motion.z;
                     if (!Double.isInfinite(point)
                        && !Double.isNaN(point)
                        && !Double.isInfinite(gravity)
                        && !Double.isNaN(gravity)
                        && !Double.isInfinite(drag)
                        && !Double.isNaN(drag)) {
                        Vec3 pointx = origin;
                        Vec3 velocity = motion;

                        for (int tick = 0; tick < 600; tick++) {
                           Vec3 next = pointx.add(velocity);
                           Intrinsics.checkNotNull(next);
                           AircraftBombPredictor.Hit hit = (AircraftBombPredictor.Hit)segment.invoke(pointx, next);
                           if (hit == AircraftBombPredictor.Hit.UNKNOWN) {
                              return null;
                           }

                           if (hit.getPoint() != null) {
                              return hit.getPoint();
                           }

                           pointx = next;
                           velocity = AircraftBombFlight.afterPredictedAirStep(velocity, gravity, drag, retarder);
                        }

                        return null;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   // $VF: synthetic method
   public static Vec3 trace$superbwarfare$default(
      AircraftBombPredictor $this,
      Vec3 origin,
      Vec3 motion,
      double gravity,
      double drag,
      AircraftBombRetarder retarder,
      Function2 segment,
      int $i$f$trace$superbwarfare,
      Object point
   ) {
      if (($i$f$trace$superbwarfare & 16) != 0) {
         retarder = null;
      }

      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(segment, "segment");
      $i$f$trace$superbwarfare = 0;
      double var16 = origin.x;
      if (!Double.isInfinite(var16) && !Double.isNaN(var16)) {
         double var17 = origin.y;
         if (!Double.isInfinite(var17) && !Double.isNaN(var17)) {
            double var18 = origin.z;
            if (!Double.isInfinite(var18) && !Double.isNaN(var18)) {
               double var19 = motion.x;
               if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                  double var20 = motion.y;
                  if (!Double.isInfinite(var20) && !Double.isNaN(var20)) {
                     double var21 = motion.z;
                     if (!Double.isInfinite(var21)
                        && !Double.isNaN(var21)
                        && !Double.isInfinite(gravity)
                        && !Double.isNaN(gravity)
                        && !Double.isInfinite(drag)
                        && !Double.isNaN(drag)) {
                        point = origin;
                        Vec3 velocity = motion;

                        for (int tick = 0; tick < 600; tick++) {
                           Vec3 next = point.add(velocity);
                           Intrinsics.checkNotNull(next);
                           AircraftBombPredictor.Hit hit = (AircraftBombPredictor.Hit)segment.invoke(point, next);
                           if (hit == AircraftBombPredictor.Hit.UNKNOWN) {
                              return null;
                           }

                           if (hit.getPoint() != null) {
                              return hit.getPoint();
                           }

                           point = next;
                           velocity = AircraftBombFlight.afterPredictedAirStep(velocity, gravity, drag, retarder);
                        }

                        return null;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Vec3 predictImpact(@NotNull VehicleEntity vehicle, @NotNull String weaponId) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      return predictImpact$default(vehicle, weaponId, null, 4, null);
   }

      public static final class Hit {
      @NotNull
      public static final AircraftBombPredictor.Hit.Companion Companion = new AircraftBombPredictor.Hit.Companion(null);
      @Nullable
      private final Vec3 point;
      @JvmField
      @NotNull
      public static final AircraftBombPredictor.Hit NONE = new AircraftBombPredictor.Hit(null);
      @JvmField
      @NotNull
      public static final AircraftBombPredictor.Hit UNKNOWN = new AircraftBombPredictor.Hit(null);

      public Hit(@Nullable Vec3 point) {
         this.point = point;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

            public static final class Companion {
         private Companion() {
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Release {
      @NotNull
      private final Vec3 position;
      @NotNull
      private final Vec3 motion;

      public Release(@NotNull Vec3 position, @NotNull Vec3 motion) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(motion, "motion");
         this.position = position;
         this.motion = motion;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec3 getMotion() {
         return this.motion;
      }

      @NotNull
      public final Vec3 component1() {
         return this.position;
      }

      @NotNull
      public final Vec3 component2() {
         return this.motion;
      }

      @NotNull
      public final AircraftBombPredictor.Release copy(@NotNull Vec3 position, @NotNull Vec3 motion) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(motion, "motion");
         return new AircraftBombPredictor.Release(position, motion);
      }

      // $VF: synthetic method
      public static AircraftBombPredictor.Release copy$default(AircraftBombPredictor.Release var0, Vec3 var1, Vec3 var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.motion;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Release(position=" + this.position + ", motion=" + this.motion + ")";
      }

      @Override
      public int hashCode() {
         int result = this.position.hashCode();
         return result * 31 + this.motion.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftBombPredictor.Release var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.position, var2.position) ? false : Intrinsics.areEqual(this.motion, var2.motion);
         }
      }
   }
}
