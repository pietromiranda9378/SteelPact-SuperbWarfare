package com.atsuishio.superbwarfare.api.vehicle.deck;

import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.LongRef;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DeckCollisions {
   @NotNull
   public static final DeckCollisions INSTANCE = new DeckCollisions();
   private static final double RESOLUTION = 0.25;
   private static final int MAX_CELLS = 16384;
   private static final double EPS = 1.0E-7;

   private DeckCollisions() {
   }

   @JvmStatic
   public static final boolean ignores(@NotNull Entity owner, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(owner, "owner");
      return entity != null && (entity == owner || entity.getRootVehicle() == owner);
   }

   @JvmStatic
   @NotNull
   public static final List<AABB> boxes(@NotNull Level level, @NotNull AABB query, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(query, "query");
      Entity[] owners = DeckRegistry.providers(level);
      if (owners.length == 0) {
         return CollectionsKt.emptyList();
      } else {
         ArrayList out = null;
         int var5 = 0;

         for (int var6 = owners.length; var5 < var6; var5++) {
            Entity owner = owners[var5];
            if (!owner.isRemoved() && !ignores(owner, entity)) {
               Intrinsics.checkNotNull(owner, "null cannot be cast to non-null type com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity");
               DeckSurface var10000 = ((DeckSurfaceEntity)owner).deckSurface();
               if (var10000 != null) {
                  DeckSurface surface = var10000;
                  DeckPose pose = DeckPose.Companion.of(owner);
                  if (INSTANCE.mayMeet$superbwarfare(surface, pose, query)) {
                     if (out == null) {
                        out = new ArrayList(4);
                     }

                     rasterize(surface, pose, query, out);
                  }
               }
            }
         }

         return (List<AABB>)(List<?>)(out != null ? out : CollectionsKt.emptyList());
      }
   }

   @JvmStatic
   @NotNull
   public static final List<VoxelShape> shapes(@NotNull Level level, @NotNull AABB query, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(query, "query");
      List boxes = boxes(level, query, entity);
      if (boxes.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         Iterable $this$map$iv = boxes;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AABB it = (AABB)item$iv$iv;
            int $i$a$_map_DeckCollisions$shapes$1 = 0;
            destination$iv$iv.add(Shapes.create(it));
         }

         return (List<VoxelShape>)destination$iv$iv;
      }
   }

   @JvmStatic
   public static final boolean intersects(@NotNull Level level, @NotNull AABB box, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(box, "box");
      var $this$any$iv = boxes(level, box, entity);
      int $i$f$any = 0;
      boolean var10000;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var10000 = false;
      } else {
         Iterator var5 = $this$any$iv.iterator();

         while (true) {
            if (!var5.hasNext()) {
               var10000 = false;
               break;
            }

            Object element$iv = var5.next();
            AABB it = (AABB)element$iv;
            int $i$a$_any_DeckCollisions$intersects$1 = 0;
            if (it.intersects(box)) {
               var10000 = true;
               break;
            }
         }
      }

      return var10000;
   }

   public final boolean mayMeet$superbwarfare(@NotNull DeckSurface surface, @NotNull DeckPose pose, @NotNull AABB query) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(query, "query");
      if (!(query.maxY < pose.getY() + surface.getMinBottom() - 1.0E-7) && !(query.minY > pose.getY() + surface.getMaxTop() + 1.0E-7)) {
         double cx = (query.minX + query.maxX) * 0.5 - pose.getX();
         double cz = (query.minZ + query.maxZ) * 0.5 - pose.getZ();
         double reach = surface.getRadius() + 0.5 * Math.sqrt(query.getXsize() * query.getXsize() + query.getZsize() * query.getZsize()) + 1.0;
         return cx * cx + cz * cz <= reach * reach;
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final void rasterize(@NotNull DeckSurface surface, @NotNull DeckPose pose, @NotNull AABB query, @NotNull List<AABB> out) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(query, "query");
      Intrinsics.checkNotNullParameter(out, "out");
      DoubleRef res = new DoubleRef();
      res.element = 0.25;
      LongRef ix0 = new LongRef();
      long ix1 = 0L;
      LongRef iz0 = new LongRef();
      long iz1 = 0L;

      while (true) {
         ix0.element = (long)Math.floor(query.minX / res.element);
         ix1 = (long)Math.floor(query.maxX / res.element);
         iz0.element = (long)Math.floor(query.minZ / res.element);
         iz1 = (long)Math.floor(query.maxZ / res.element);
         if ((ix1 - ix0.element + 1L) * (iz1 - iz0.element + 1L) <= 16384L) {
            int nx = (int)(ix1 - ix0.element + 1L);
            int nz = (int)(iz1 - iz0.element + 1L);
            int[] openStart = new int[8];
            int[] openEnd = new int[8];
            double[] openTop = new double[8];
            double[] openBottom = new double[8];
            int[] openRow = new int[8];
            int openCount = 0;
            int[] curStart = new int[8];
            int[] curEnd = new int[8];
            double[] curTop = new double[8];
            double[] curBottom = new double[8];
            int[] curRow = new int[8];
            double minY = query.minY - 1.0E-7;
            double maxY = query.maxY + 1.0E-7;
            int row = 0;
            if (row <= nz) {
               while (true) {
                  int curCount = 0;
                  if (row < nz) {
                     double wz = (iz0.element + row + 0.5) * res.element;
                     int runStart = -1;
                     double runTop = 0.0;
                     double runBottom = 0.0;
                     int col = 0;
                     if (col <= nx) {
                        while (true) {
                           int k = -1;
                           if (col < nx) {
                              double wx = (ix0.element + col + 0.5) * res.element;
                              k = surface.column(pose.localX(wx, wz), pose.localZ(wx, wz));
                           }

                           double top = k >= 0 ? surface.topOf(k) : Double.NaN;
                           double bottom = k >= 0 ? surface.bottomOf(k) : Double.NaN;
                           if (runStart >= 0 && (k < 0 || top != runTop || bottom != runBottom)) {
                              if (curCount == curStart.length) {
                                 int[] var10000 = Arrays.copyOf(curStart, curCount * 2);
                                 Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
                                 curStart = var10000;
                                 var10000 = Arrays.copyOf(curEnd, curCount * 2);
                                 Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
                                 curEnd = var10000;
                                 double[] var53 = Arrays.copyOf(curTop, curCount * 2);
                                 Intrinsics.checkNotNullExpressionValue(var53, "copyOf(...)");
                                 curTop = var53;
                                 double[] var54 = Arrays.copyOf(curBottom, curCount * 2);
                                 Intrinsics.checkNotNullExpressionValue(var54, "copyOf(...)");
                                 curBottom = var54;
                                 var10000 = Arrays.copyOf(curRow, curCount * 2);
                                 Intrinsics.checkNotNullExpressionValue(var10000, "copyOf(...)");
                                 curRow = var10000;
                              }

                              curStart[curCount] = runStart;
                              curEnd[curCount] = col - 1;
                              curTop[curCount] = runTop;
                              curBottom[curCount] = runBottom;
                              curRow[curCount] = row;
                              curCount++;
                              runStart = -1;
                           }

                           if (k >= 0 && runStart < 0) {
                              runStart = col;
                              runTop = top;
                              runBottom = bottom;
                           }

                           if (col == nx) {
                              break;
                           }

                           col++;
                        }
                     }
                  }

                  int p = 0;
                  int c = 0;

                  for (int var47 = curCount; c < var47; c++) {
                     while (p < openCount && openStart[p] < curStart[c]) {
                        rasterize$emit(pose, minY, maxY, out, ix0, res, iz0, openStart[p], openEnd[p], openTop[p], openBottom[p], openRow[p], row - 1);
                        p++;
                     }

                     if (p < openCount && openStart[p] == curStart[c] && openEnd[p] == curEnd[c] && openTop[p] == curTop[c] && openBottom[p] == curBottom[c]) {
                        curRow[c] = openRow[p];
                        p++;
                     }
                  }

                  while (p < openCount) {
                     rasterize$emit(pose, minY, maxY, out, ix0, res, iz0, openStart[p], openEnd[p], openTop[p], openBottom[p], openRow[p], row - 1);
                     p++;
                  }

                  int[] ts = openStart;
                  openStart = curStart;
                  curStart = ts;
                  int[] te = openEnd;
                  openEnd = curEnd;
                  curEnd = te;
                  double[] tt = openTop;
                  openTop = curTop;
                  curTop = tt;
                  double[] tb = openBottom;
                  openBottom = curBottom;
                  curBottom = tb;
                  int[] tr = openRow;
                  openRow = curRow;
                  curRow = tr;
                  openCount = curCount;
                  if (row == nz) {
                     break;
                  }

                  row++;
               }
            }

            return;
         }

         res.element *= 2.0;
      }
   }

   @JvmStatic
   @NotNull
   public static final List<OBB> pickableObbs(@NotNull Entity owner, @NotNull List<OBB> obbs) {
      Intrinsics.checkNotNullParameter(owner, "owner");
      Intrinsics.checkNotNullParameter(obbs, "obbs");
      DeckSurfaceEntity var10000 = owner instanceof DeckSurfaceEntity ? (DeckSurfaceEntity)owner : null;
      if ((owner instanceof DeckSurfaceEntity ? (DeckSurfaceEntity)owner : null) != null) {
         DeckSurface var12 = var10000.deckSurface();
         if (var12 != null) {
            DeckSurface surface = var12;
            double deck = owner.getY() + surface.getDeckHeight() + 1.0;
            Iterable $this$filterTo$iv = obbs;
            var destination$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv : $this$filterTo$iv) {
               OBB it = (OBB)element$iv;
               int $i$a$_filterTo_DeckCollisions$pickableObbs$1 = 0;
               if (it.center.y + it.extents().y > deck) {
                  destination$iv.add(element$iv);
               }
            }

            return (List<OBB>)destination$iv;
         }
      }

      return CollectionsKt.toMutableList(obbs);
   }

   @JvmStatic
   public static final double surfaceBelow(@NotNull Level level, double x, double y, double z, double maxDepth, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Entity[] owners = DeckRegistry.providers(level);
      if (owners.length == 0) {
         return Double.NaN;
      } else {
         double best = Double.NaN;
         int var13 = 0;

         for (int var14 = owners.length; var13 < var14; var13++) {
            Entity owner = owners[var13];
            if (!owner.isRemoved() && !ignores(owner, entity)) {
               Intrinsics.checkNotNull(owner, "null cannot be cast to non-null type com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity");
               DeckSurface var10000 = ((DeckSurfaceEntity)owner).deckSurface();
               if (var10000 != null) {
                  DeckSurface surface = var10000;
                  DeckPose pose = DeckPose.Companion.of(owner);
                  int k = surface.column(pose.localX(x, z), pose.localZ(x, z));
                  if (k >= 0) {
                     double top = pose.getY() + surface.topOf(k);
                     if (top <= y + 1.0E-7 && y - top <= maxDepth && (Double.isNaN(best) || top > best)) {
                        best = top;
                     }
                  }
               }
            }
         }

         return best;
      }
   }

   @JvmStatic
   @Nullable
   public static final DeckCollisions.Hit clip(@NotNull Level level, @NotNull Vec3 from, @NotNull Vec3 to, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Entity[] owners = DeckRegistry.providers(level);
      if (owners.length == 0) {
         return null;
      } else {
         DeckCollisions.Hit best = null;
         double bestDistance = Double.MAX_VALUE;
         int var8 = 0;

         for (int var9 = owners.length; var8 < var9; var8++) {
            Entity owner = owners[var8];
            if (!owner.isRemoved() && !ignores(owner, entity)) {
               Intrinsics.checkNotNull(owner, "null cannot be cast to non-null type com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity");
               DeckSurface var10000 = ((DeckSurfaceEntity)owner).deckSurface();
               if (var10000 != null) {
                  DeckSurface surface = var10000;
                  Pair var15 = clip(surface, DeckPose.Companion.of(owner), from, to);
                  if (var15 != null) {
                     Pair entry = var15;
                     double d = ((Vec3)entry.getFirst()).distanceToSqr(from);
                     if (d < bestDistance) {
                        bestDistance = d;
                        best = new DeckCollisions.Hit((Vec3)entry.getFirst(), owner, (Boolean)entry.getSecond());
                     }
                  }
               }
            }
         }

         return best;
      }
   }

   @JvmStatic
   @Nullable
   public static final Pair<Vec3, Boolean> clip(@NotNull DeckSurface surface, @NotNull DeckPose pose, @NotNull Vec3 from, @NotNull Vec3 to) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      double length = from.distanceTo(to);
      if (length < 1.0E-9) {
         return null;
      } else {
         AABB envelope = pose.envelope(surface);
         if (!envelope.intersects(new AABB(from, to).inflate(1.0E-7))) {
            return null;
         } else {
            double t0 = 0.0;
            double t1 = 1.0;
            if (!envelope.contains(from)) {
               Vec3 var10000 = (Vec3)envelope.clip(from, to).orElse(null);
               if (var10000 == null) {
                  return null;
               }

               Vec3 entry = var10000;
               t0 = entry.distanceTo(from) / length;
            }

            if (!envelope.contains(to)) {
               Vec3 exit = (Vec3)envelope.clip(to, from).orElse(null);
               if (exit != null) {
                  t1 = 1.0 - exit.distanceTo(to) / length;
               }
            }

            int steps = RangesKt.coerceIn((int)((t1 - t0) * length / 0.05), 1, 8000);
            double prevT = t0;
            int prevK = -1;
            boolean prevAbove = true;
            int s = 0;
            if (s <= steps) {
               while (true) {
                  double t = t0 + (t1 - t0) * s / steps;
                  Vec3 p = INSTANCE.lerp(from, to, t);
                  int k = clip$inside(surface, pose, p);
                  if (k >= 0) {
                     if (s > 0 && prevK == k && prevAbove) {
                        double topY = pose.getY() + surface.topOf(k);
                        Vec3 a = INSTANCE.lerp(from, to, prevT);
                        double f = Math.abs(a.y - p.y) < 1.0E-12 ? 1.0 : RangesKt.coerceIn((a.y - topY) / (a.y - p.y), 0.0, 1.0);
                        return TuplesKt.to(new Vec3(a.x + (p.x - a.x) * f, topY, a.z + (p.z - a.z) * f), true);
                     }

                     double lo = 0.0;
                     lo = prevT;
                     double hi = 0.0;
                     hi = t;
                     byte e = 16;

                     for (int ke = 0; ke < e; ke++) {
                        int $i$a$_repeat_DeckCollisions$clip$1 = 0;
                        double mid = (lo + hi) * 0.5;
                        if (clip$inside(surface, pose, INSTANCE.lerp(from, to, mid)) >= 0) {
                           hi = mid;
                        } else {
                           lo = mid;
                        }
                     }

                     Vec3 ex = INSTANCE.lerp(from, to, hi);
                     int kex = surface.column(pose.localX(ex.x, ex.z), pose.localZ(ex.x, ex.z));
                     double topY = kex >= 0 ? pose.getY() + surface.topOf(kex) : ex.y;
                     boolean fromAbove = kex >= 0 && Math.abs(ex.y - topY) < 0.05;
                     return TuplesKt.to(fromAbove ? new Vec3(ex.x, topY, ex.z) : ex, fromAbove);
                  }

                  int kc = surface.column(pose.localX(p.x, p.z), pose.localZ(p.x, p.z));
                  prevAbove = kc >= 0 && p.y > pose.getY() + surface.topOf(kc);
                  prevK = kc;
                  prevT = t;
                  if (s == steps) {
                     break;
                  }

                  s++;
               }
            }

            return null;
         }
      }
   }

   private final Vec3 lerp(Vec3 a, Vec3 b, double t) {
      return new Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 backOffFromEdge(@NotNull Entity entity, @NotNull Vec3 movement, double stepDown) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Level level = entity.level();
      AABB box = entity.getBoundingBox();
      AABB support = box.move(0.0, -stepDown, 0.0);
      Intrinsics.checkNotNull(level);
      Intrinsics.checkNotNull(support);
      if (!intersects(level, support, entity)) {
         return null;
      } else {
         double step = 0.05;
         double dx = movement.x;
         double dz = movement.z;

         while (dx != 0.0 && backOffFromEdge$free(box, stepDown, level, entity, dx, 0.0)) {
            dx = dx < step && dx >= -step ? 0.0 : (dx > 0.0 ? dx - step : dx + step);
         }

         while (dz != 0.0 && backOffFromEdge$free(box, stepDown, level, entity, 0.0, dz)) {
            dz = dz < step && dz >= -step ? 0.0 : (dz > 0.0 ? dz - step : dz + step);
         }

         while (dx != 0.0 && dz != 0.0 && backOffFromEdge$free(box, stepDown, level, entity, dx, dz)) {
            dx = dx < step && dx >= -step ? 0.0 : (dx > 0.0 ? dx - step : dx + step);
            dz = dz < step && dz >= -step ? 0.0 : (dz > 0.0 ? dz - step : dz + step);
         }

         return new Vec3(dx, movement.y, dz);
      }
   }

   @JvmStatic
   public static final double supportTop(@NotNull Entity entity, @NotNull DeckPose pose, @NotNull DeckSurface surface, double below, double above) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(surface, "surface");
      AABB box = entity.getBoundingBox();
      double feet = box.minY;
      double inset = 0.05;
      double[] zs = new double[]{(box.minX + box.maxX) * 0.5, box.minX + inset, box.maxX - inset};
      double[] xs = zs;
      double[] best = new double[]{(box.minZ + box.maxZ) * 0.5, box.minZ + inset, box.maxZ - inset};
      zs = best;
      double bestx = Double.NaN;
      int var16 = 0;

      for (int var17 = zs.length; var16 < var17; var16++) {
         double x = xs[var16];
         int var20 = 0;

         for (int var21 = zs.length; var20 < var21; var20++) {
            double z = zs[var20];
            int k = surface.column(pose.localX(x, z), pose.localZ(x, z));
            if (k >= 0) {
               double top = pose.getY() + surface.topOf(k);
               if (feet >= top - below && feet <= top + above && (Double.isNaN(bestx) || top > bestx)) {
                  bestx = top;
               }
            }
         }
      }

      return bestx;
   }

   private static final void rasterize$emit(
      DeckPose $pose,
      double minY,
      double maxY,
      List<AABB> $out,
      LongRef ix0,
      DoubleRef res,
      LongRef iz0,
      int start,
      int end,
      double top,
      double bottom,
      int row0,
      int row1
   ) {
      double y1 = $pose.getY() + top;
      double y0 = $pose.getY() + bottom;
      if (!(y1 < minY) && !(y0 > maxY)) {
         $out.add(
            new AABB(
               (ix0.element + start) * res.element,
               y0,
               (iz0.element + row0) * res.element,
               (ix0.element + end + 1L) * res.element,
               y1,
               (iz0.element + row1 + 1L) * res.element
            )
         );
      }
   }

   private static final int clip$inside(DeckSurface $surface, DeckPose $pose, Vec3 p) {
      int k = $surface.column($pose.localX(p.x, p.z), $pose.localZ(p.x, p.z));
      return k >= 0 && p.y <= $pose.getY() + $surface.topOf(k) + 1.0E-7 && p.y >= $pose.getY() + $surface.bottomOf(k) - 1.0E-7 ? k : -1;
   }

   private static final boolean backOffFromEdge$free(AABB box, double $stepDown, Level level, Entity $entity, double dx, double dz) {
      AABB moved = box.move(dx, -$stepDown, dz);
      if (level.noCollision($entity, moved)) {
         Intrinsics.checkNotNull(level);
         Intrinsics.checkNotNull(moved);
         if (!intersects(level, moved, $entity)) {
            return true;
         }
      }

      return false;
   }

      public static final class Hit {
      @JvmField
      @NotNull
      public final Vec3 location;
      @JvmField
      @NotNull
      public final Entity owner;
      @JvmField
      public final boolean fromAbove;

      public Hit(@NotNull Vec3 location, @NotNull Entity owner, boolean fromAbove) {
         super();
         Intrinsics.checkNotNullParameter(location, "location");
         Intrinsics.checkNotNullParameter(owner, "owner");
         this.location = location;
         this.owner = owner;
         this.fromAbove = fromAbove;
      }
   }
}
