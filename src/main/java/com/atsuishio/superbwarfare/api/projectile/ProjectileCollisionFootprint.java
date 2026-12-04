package com.atsuishio.superbwarfare.api.projectile;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ProjectileCollisionFootprint {
   @NotNull
   public static final ProjectileCollisionFootprint INSTANCE = new ProjectileCollisionFootprint();
   private static final double MAX_PREVIEW_VOXELS = 65536.0;

   private ProjectileCollisionFootprint() {
   }

   @JvmStatic
   @NotNull
   public static final Set<Long> clipChunks(@NotNull Vec3 from, @NotNull Vec3 to) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Double[] $this$all$iv = new Double[]{from.x, from.y, from.z, to.x, to.y, to.z};
      var $this$all$ivx = CollectionsKt.listOf($this$all$iv);
      int $i$f$all = 0;
      boolean var10000;
      if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
         var10000 = true;
      } else {
         Iterator var4 = $this$all$ivx.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = var4.next();
            double it = ((Number)element$iv).doubleValue();
            int $i$a$_all_ProjectileCollisionFootprint$clipChunks$1 = 0;
            if (Double.isInfinite(it) || Double.isNaN(it)) {
               var10000 = false;
               break;
            }
         }
      }

      if (!var10000) {
         String var14 = "Failed requirement.";
         throw new IllegalArgumentException(var14.toString());
      } else if (!(Math.abs(to.x - from.x) + Math.abs(to.y - from.y) + Math.abs(to.z - from.z) <= 65536.0)) {
         $i$f$all = 0;
         String var13 = "Warming preview is too large";
         throw new IllegalArgumentException(var13.toString());
      } else {
         Object var15 = BlockGetter.traverseBlocks(
            from, to, new LongLinkedOpenHashSet(), ProjectileCollisionFootprint::clipChunks$lambda$2, ProjectileCollisionFootprint::clipChunks$lambda$3
         );
         Intrinsics.checkNotNullExpressionValue(var15, "traverseBlocks(...)");
         return (Set<Long>)var15;
      }
   }

   @JvmStatic
   @NotNull
   public static final Set<Long> entityColumns(@NotNull AABB query) {
      Intrinsics.checkNotNullParameter(query, "query");
      Double[] minX = new Double[]{query.minX, query.minY, query.minZ, query.maxX, query.maxY, query.maxZ};
      var $this$all$iv = CollectionsKt.listOf(minX);
      int $i$f$all = 0;
      boolean var10000;
      if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
         var10000 = true;
      } else {
         Iterator minZ = $this$all$iv.iterator();

         while (true) {
            if (!minZ.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = minZ.next();
            double it = ((Number)element$iv).doubleValue();
            int $i$a$_all_ProjectileCollisionFootprint$entityColumns$1 = 0;
            if (Double.isInfinite(it) || Double.isNaN(it)) {
               var10000 = false;
               break;
            }
         }
      }

      if (!var10000) {
         String var19 = "Failed requirement.";
         throw new IllegalArgumentException(var19.toString());
      } else {
         minX = new Double[]{query.minX - 2.0, query.maxX + 2.0, query.minZ - 2.0, query.maxZ + 2.0};
         var var14 = CollectionsKt.listOf(minX);
         $i$f$all = 0;
         if (var14 instanceof Collection && ((Collection)var14).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var20 = var14.iterator();

            while (true) {
               if (!var20.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var20.next();
               double it = ((Number)element$iv).doubleValue();
               int $i$a$_all_ProjectileCollisionFootprint$entityColumns$2 = 0;
               if (!(it >= -3.3554432E7) || !(it < 3.3554432E7)) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (!var10000) {
            String var18 = "Failed requirement.";
            throw new IllegalArgumentException(var18.toString());
         } else {
            int minXx = SectionPos.posToSectionCoord(query.minX - 2.0);
            $i$f$all = SectionPos.posToSectionCoord(query.maxX + 2.0);
            int minZ = SectionPos.posToSectionCoord(query.minZ - 2.0);
            int maxZ = SectionPos.posToSectionCoord(query.maxZ + 2.0);
            long count = ((long)$i$f$all - minXx + 1L) * ((long)maxZ - minZ + 1L);
            if (count > 2147483647L) {
               int $i$a$_require_ProjectileCollisionFootprint$entityColumns$3 = 0;
               String var29 = "Entity query column count cannot be represented by a JVM Set";
               throw new IllegalArgumentException(var29.toString());
            } else {
               LongLinkedOpenHashSet var27 = new LongLinkedOpenHashSet();
               LongLinkedOpenHashSet chunks = var27;
               int $i$a$_also_ProjectileCollisionFootprint$entityColumns$4 = 0;
               int x = minXx;
               if (minXx <= $i$f$all) {
                  while (true) {
                     int z = minZ;
                     if (minZ <= maxZ) {
                        while (true) {
                           chunks.add(ChunkPos.asLong(x, z));
                           if (z == maxZ) {
                              break;
                           }

                           z++;
                        }
                     }

                     if (x == $i$f$all) {
                        break;
                     }

                     x++;
                  }
               }

               return (Set<Long>)var27;
            }
         }
      }
   }

   private static final Set clipChunks$lambda$2(LongLinkedOpenHashSet chunks, BlockPos position) {
      chunks.add(ChunkPos.asLong(position.getX() >> 4, position.getZ() >> 4));
      return null;
   }

   private static final Set clipChunks$lambda$3(LongLinkedOpenHashSet it) {
      return (Set)it;
   }
}
