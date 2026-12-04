package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.deck.DeckCollisions;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSurface;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingGearSupport;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingTerrainPrisms;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingWorldContactProbe {
   @NotNull
   private static final FixedWingWorldContactProbe.Companion Companion = new FixedWingWorldContactProbe.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @Deprecated
   public static final int MAX_BOXES = 64;
   @Deprecated
   public static final int MAX_CELLS = 32768;
   @Deprecated
   public static final int MAX_SECTIONS = 4096;
   @Deprecated
   public static final int MAX_SHAPES = 2048;

   public FixedWingWorldContactProbe(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
   }

   @NotNull
   public final FixedWingWorldContactProbe.Result sample(
      @NotNull Vec3 movement,
      @NotNull Vec3 originOffset,
      @Nullable Double initialSupportFloor,
      @Nullable List<FixedWingContactSweep.Body> previousBodies,
      @Nullable List<OBBInfo> terrainBoxes
   ) {
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(originOffset, "originOffset");
      Level cells = this.vehicle.level();
      ServerLevel var10000 = cells instanceof ServerLevel ? (ServerLevel)cells : null;
      if ((cells instanceof ServerLevel ? (ServerLevel)cells : null) == null) {
         return new FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null);
      } else {
         ServerLevel level = var10000;
         List var99 = terrainBoxes;
         if (terrainBoxes == null) {
            var99 = this.vehicle.getObb();
         }

         List sources = var99;
         if (!sources.isEmpty() && sources.size() <= 64) {
            if (terrainBoxes == null) {
               var $this$none$iv = sources;
               int $i$f$none = 0;
               boolean var100;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var100 = true;
               } else {
                  Iterator sectionVisits = $this$none$iv.iterator();

                  while (true) {
                     if (!sectionVisits.hasNext()) {
                        var100 = true;
                        break;
                     }

                     Object element$iv = sectionVisits.next();
                     OBBInfo it = (OBBInfo)element$iv;
                     int $i$a$_none_FixedWingWorldContactProbe$sample$1 = 0;
                     if (it.getLandingGear()) {
                        var100 = false;
                        break;
                     }
                  }
               }

               if (var100) {
                  return new FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null);
               }
            }

            if (terrainBoxes == null) {
               this.vehicle.updateOBB();
            }

            int cellsx = 0;
            int emptySections = 0;
            int sectionVisits = 0;
            int shapeTests = 0;
            int sweepTests = 0;
            Object partialShapes = null;
            Object countedFull = null;
            boolean complete = true;
            FixedWingContactSweep.Contact best = null;
            boolean bestGear = false;
            double bestPriority = -1.0;
            boolean bodyOverlap = false;
            MutableBlockPos block = new MutableBlockPos();
            CollisionContext context = CollisionContext.of(this.vehicle);
            FixedWingContactSurface.Budget surfaceBudget = new FixedWingContactSurface.Budget(0, 1, null);
            Iterator var24 = sources.iterator();
            int var25 = 0;

            while (true) {
               int index;
               OBBInfo info;
               FixedWingContactSweep.Body exactBounds;
               while (true) {
                  if (!var24.hasNext()) {
                     return new FixedWingWorldContactProbe.Result(best, bestGear, complete, cellsx, emptySections, bodyOverlap);
                  }

                  index = var25++;
                  info = (OBBInfo)var24.next();
                  if (terrainBoxes != null || !info.getLandingGear() || !this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() != 1.0F) {
                     try {
                        exactBounds = new FixedWingContactSweep.Body(info.getOBB().move(originOffset));
                        break;
                     } catch (IllegalArgumentException var68) {
                        complete = false;
                     }
                  }
               }

               FixedWingContactSweep.Body body = exactBounds;
               AABB exactBoundsx = exactBounds.getBounds().expandTowards(movement).inflate(1.0E-7);
               ArrayList terrain = new ArrayList();
               LongArrayList solidCells = new LongArrayList();
               boolean terrainComplete = true;
               AABB swept = exactBoundsx.inflate(1.0);
               if (!(swept.getXsize() > 128.0) && !(swept.getYsize() > 128.0) && !(swept.getZsize() > 128.0)) {
                  int minX = Mth.floor(swept.minX);
                  int maxX = Mth.floor(swept.maxX);
                  int minY = Math.max(level.getMinBuildHeight(), Mth.floor(swept.minY));
                  int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(swept.maxY));
                  int minZ = Mth.floor(swept.minZ);
                  int maxZ = Mth.floor(swept.maxZ);
                  if (minY <= maxY) {
                     int chunkX = minX >> 4;
                     int deck = maxX >> 4;
                     if (chunkX <= deck) {
                        while (true) {
                           int chunkZ = minZ >> 4;
                           int raw = maxZ >> 4;
                           if (chunkZ <= raw) {
                              while (true) {
                                 ChunkAccess chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                                 if (chunk == null) {
                                    complete = false;
                                    terrainComplete = false;
                                 } else {
                                    int sectionY = minY >> 4;
                                    int normalSpeed = maxY >> 4;
                                    if (sectionY <= normalSpeed) {
                                       while (true) {
                                          if (++sectionVisits > 4096) {
                                             return new FixedWingWorldContactProbe.Result(best, bestGear, false, cellsx, emptySections, bodyOverlap);
                                          }

                                          LevelChunkSection section = chunk.getSection(sectionY - level.getMinSection());
                                          if (section.hasOnlyAir()) {
                                             emptySections++;
                                          } else {
                                             int firstX = Math.max(minX, chunkX << 4);
                                             int lastX = Math.min(maxX, (chunkX << 4) + 15);
                                             int firstY = Math.max(minY, sectionY << 4);
                                             int lastY = Math.min(maxY, (sectionY << 4) + 15);
                                             int firstZ = Math.max(minZ, chunkZ << 4);
                                             int lastZ = Math.min(maxZ, (chunkZ << 4) + 15);
                                             int x = firstX;
                                             if (firstX <= lastX) {
                                                while (true) {
                                                   int y = firstY;
                                                   if (firstY <= lastY) {
                                                      while (true) {
                                                         int z = firstZ;
                                                         if (firstZ <= lastZ) {
                                                            while (true) {
                                                               if (++cellsx > 32768) {
                                                                  return new FixedWingWorldContactProbe.Result(
                                                                     best, bestGear, false, cellsx - 1, emptySections, bodyOverlap
                                                                  );
                                                               }

                                                               block.set(x, y, z);
                                                               BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                                                               if (!state.isAir()) {
                                                                  long key = block.asLong();
                                                                  if (countedFull != null && countedFull.contains(key)) {
                                                                     if (swept.intersects(x, y, z, x + 1.0, y + 1.0, z + 1.0)) {
                                                                        solidCells.add(key);
                                                                     }
                                                                  } else {
                                                                     List cached = partialShapes != null ? (List)partialShapes.get(key) : null;
                                                                     if (cached != null) {
                                                                        for (AABB obstacle : (java.util.List<AABB>)(cached)) {
                                                                           if (swept.intersects(obstacle)) {
                                                                              terrain.add(obstacle);
                                                                           }
                                                                        }
                                                                     } else {
                                                                        VoxelShape shape = state.getCollisionShape((BlockGetter)level, (BlockPos)block, context);
                                                                        if (shape == Shapes.block()) {
                                                                           if (++shapeTests > 2048) {
                                                                              return new FixedWingWorldContactProbe.Result(
                                                                                 best, bestGear, false, cellsx, emptySections, bodyOverlap
                                                                              );
                                                                           }

                                                                           Object var104 = countedFull;
                                                                           if (countedFull == null) {
                                                                              LongOpenHashSet var91 = new LongOpenHashSet();
                                                                              int $i$a$_also_FixedWingWorldContactProbe$sample$2 = 0;
                                                                              countedFull = var91;
                                                                              var104 = var91;
                                                                           }

                                                                           var104.add(key);
                                                                           if (swept.intersects(x, y, z, x + 1.0, y + 1.0, z + 1.0)) {
                                                                              solidCells.add(key);
                                                                           }
                                                                        } else {
                                                                           ArrayList loaded = new ArrayList();

                                                                           for (AABB local : shape.toAabbs()) {
                                                                              if (++shapeTests > 2048) {
                                                                                 return new FixedWingWorldContactProbe.Result(
                                                                                    best, bestGear, false, cellsx, emptySections, bodyOverlap
                                                                                 );
                                                                              }

                                                                              loaded.add(local.move(x, y, z));
                                                                           }

                                                                           if (!loaded.isEmpty()) {
                                                                              var10000 = (ServerLevel)partialShapes;
                                                                              if (partialShapes == null) {
                                                                                 Long2ObjectOpenHashMap var95 = new Long2ObjectOpenHashMap();
                                                                                 int $i$a$_also_FixedWingWorldContactProbe$sample$3 = 0;
                                                                                 partialShapes = var95;
                                                                                 var10000 = var95;
                                                                              }

                                                                              Map var93 = (Map)var10000;
                                                                              Long var96 = key;
                                                                              var93.put(var96, loaded);
                                                                           }

                                                                           Iterator var102 = loaded.iterator();
                                                                           Intrinsics.checkNotNullExpressionValue(var102, "iterator(...)");
                                                                           Iterator var94 = var102;

                                                                           while (var94.hasNext()) {
                                                                              var10000 = (ServerLevel)var94.next();
                                                                              Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                                                                              AABB obstaclex = (AABB)var10000;
                                                                              if (swept.intersects(obstaclex)) {
                                                                                 terrain.add(obstaclex);
                                                                              }
                                                                           }
                                                                        }
                                                                     }
                                                                  }
                                                               }

                                                               if (z == lastZ) {
                                                                  break;
                                                               }

                                                               z++;
                                                            }
                                                         }

                                                         if (y == lastY) {
                                                            break;
                                                         }

                                                         y++;
                                                      }
                                                   }

                                                   if (x == lastX) {
                                                      break;
                                                   }

                                                   x++;
                                                }
                                             }
                                          }

                                          if (sectionY == normalSpeed) {
                                             break;
                                          }

                                          sectionY++;
                                       }
                                    }
                                 }

                                 if (chunkZ == raw) {
                                    break;
                                 }

                                 chunkZ++;
                              }
                           }

                           if (chunkX == deck) {
                              break;
                           }

                           chunkX++;
                        }
                     }

                     Level var105 = (Level)level;
                     Intrinsics.checkNotNull(swept);

                     for (AABB deckx : DeckCollisions.boxes(var105, swept, this.vehicle)) {
                        if (swept.intersects(deckx)) {
                           terrain.add(deckx);
                        }
                     }

                     List compactTerrain = FixedWingTerrainPrisms.INSTANCE.compact(terrain, solidCells);

                     for (AABB obstaclex : (java.util.List<AABB>)(compactTerrain)) {
                        if (exactBoundsx.intersects(obstaclex)) {
                           if (++sweepTests > 2048) {
                              return new FixedWingWorldContactProbe.Result(best, bestGear, false, cellsx, emptySections, bodyOverlap);
                           }

                           FixedWingContactSweep.Contact var106 = body.sweep(movement, obstaclex);
                           if (var106 != null) {
                              FixedWingContactSweep.Contact rawx = var106;
                              if (!FixedWingGearSupport.INSTANCE
                                 .rotationCreatedFloorOverlap(
                                    body,
                                    previousBodies != null ? (FixedWingContactSweep.Body)CollectionsKt.getOrNull(previousBodies, index) : null,
                                    rawx,
                                    movement,
                                    obstaclex,
                                    initialSupportFloor
                                 )) {
                                 if (!info.getLandingGear() && rawx.getInitiallyOverlapping()) {
                                    bodyOverlap = true;
                                 }

                                 if (terrainComplete) {
                                    FixedWingContactSweep.Contact var107;
                                    if (terrainBoxes != null) {
                                       AircraftTerrainMotionSolver.Query sample = AircraftTerrainContactQuery.INSTANCE
                                          .resolve(body, info.getOBB(), info.getLandingGear(), movement, obstaclex, rawx, compactTerrain, surfaceBudget);
                                       if (!sample.getComplete()) {
                                          complete = false;
                                       }

                                       var107 = sample.getContact();
                                       if (var107 == null) {
                                          continue;
                                       }
                                    } else {
                                       FixedWingContactSurface.Result surface = FixedWingContactSurface.resolve$default(
                                          FixedWingContactSurface.INSTANCE,
                                          body,
                                          movement,
                                          obstaclex,
                                          rawx,
                                          compactTerrain,
                                          surfaceBudget,
                                          false,
                                          false,
                                          192,
                                          null
                                       );
                                       if (!surface.getComplete()) {
                                          complete = false;
                                       }

                                       Vec3 var10002 = surface.getNormal();
                                       if (var10002 == null) {
                                          continue;
                                       }

                                       var107 = FixedWingContactSweep.Contact.copy$default(rawx, 0.0, var10002, false, 0.0, 13, null);
                                    }

                                    FixedWingContactSweep.Contact contact = var107;
                                    Vec3 normal = contact.getNormal();
                                    double normalSpeed = -movement.dot(normal);
                                    double priority = normalSpeed >= 0.3
                                       ? 2.0 + normalSpeed
                                       : (info.getLandingGear() ? 0.0 : 1.0) + RangesKt.coerceIn(normalSpeed, 0.0, 0.3);
                                    boolean preferred = terrainBoxes == null
                                       ? priority > bestPriority
                                       : AircraftTerrainContactQuery.INSTANCE.preferred(contact, info.getLandingGear(), best, bestGear);
                                    if (best == null || preferred) {
                                       best = contact;
                                       bestGear = info.getLandingGear();
                                       bestPriority = priority;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  complete = false;
               }
            }
         } else {
            return new FixedWingWorldContactProbe.Result(null, false, false, 0, 0, false, 32, null);
         }
      }
   }

   // $VF: synthetic method
   public static FixedWingWorldContactProbe.Result sample$default(
      FixedWingWorldContactProbe var0, Vec3 var1, Vec3 var2, Double var3, List var4, List var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = null;
      }

      if ((var6 & 8) != 0) {
         var4 = null;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.sample(var1, var2, var3, var4, var5);
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Result {
      @Nullable
      private final FixedWingContactSweep.Contact contact;
      private final boolean landingGear;
      private final boolean complete;
      private final int cells;
      private final int emptySections;
      private final boolean bodyOverlap;

      public Result(@Nullable FixedWingContactSweep.Contact contact, boolean landingGear, boolean complete, int cells, int emptySections, boolean bodyOverlap) {
         this.contact = contact;
         this.landingGear = landingGear;
         this.complete = complete;
         this.cells = cells;
         this.emptySections = emptySections;
         this.bodyOverlap = bodyOverlap;
      }

      // $VF: synthetic method
      public Result(FixedWingContactSweep.Contact var1, boolean var2, boolean var3, int var4, int var5, boolean var6, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, var3, var4, var5, ((var7 & 32) != 0 ? (false) : var6));
   }

      @Nullable
      public final FixedWingContactSweep.Contact getContact() {
         return this.contact;
      }

      public final boolean getLandingGear() {
         return this.landingGear;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      public final int getCells() {
         return this.cells;
      }

      public final int getEmptySections() {
         return this.emptySections;
      }

      public final boolean getBodyOverlap() {
         return this.bodyOverlap;
      }

      @Nullable
      public final FixedWingContactSweep.Contact component1() {
         return this.contact;
      }

      public final boolean component2() {
         return this.landingGear;
      }

      public final boolean component3() {
         return this.complete;
      }

      public final int component4() {
         return this.cells;
      }

      public final int component5() {
         return this.emptySections;
      }

      public final boolean component6() {
         return this.bodyOverlap;
      }

      @NotNull
      public final FixedWingWorldContactProbe.Result copy(
         @Nullable FixedWingContactSweep.Contact contact, boolean landingGear, boolean complete, int cells, int emptySections, boolean bodyOverlap
      ) {
         return new FixedWingWorldContactProbe.Result(contact, landingGear, complete, cells, emptySections, bodyOverlap);
      }

      // $VF: synthetic method
      public static FixedWingWorldContactProbe.Result copy$default(
         FixedWingWorldContactProbe.Result var0,
         FixedWingContactSweep.Contact var1,
         boolean var2,
         boolean var3,
         int var4,
         int var5,
         boolean var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.contact;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.landingGear;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.complete;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.cells;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.emptySections;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.bodyOverlap;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Result(contact="
            + this.contact
            + ", landingGear="
            + this.landingGear
            + ", complete="
            + this.complete
            + ", cells="
            + this.cells
            + ", emptySections="
            + this.emptySections
            + ", bodyOverlap="
            + this.bodyOverlap
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.contact == null ? 0 : this.contact.hashCode();
         result = result * 31 + Boolean.hashCode(this.landingGear);
         result = result * 31 + Boolean.hashCode(this.complete);
         result = result * 31 + Integer.hashCode(this.cells);
         result = result * 31 + Integer.hashCode(this.emptySections);
         return result * 31 + Boolean.hashCode(this.bodyOverlap);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingWorldContactProbe.Result var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.contact, var2.contact)) {
            return false;
         } else if (this.landingGear != var2.landingGear) {
            return false;
         } else if (this.complete != var2.complete) {
            return false;
         } else if (this.cells != var2.cells) {
            return false;
         } else {
            return this.emptySections != var2.emptySections ? false : this.bodyOverlap == var2.bodyOverlap;
         }
      }
   }
}
