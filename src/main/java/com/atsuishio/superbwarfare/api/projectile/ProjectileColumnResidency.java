package com.atsuishio.superbwarfare.api.projectile;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;

public final class ProjectileColumnResidency {
   private ProjectileColumnResidency() {
   }

   public static boolean definitelyAbsent(ServerLevel level, double minX, double minZ, double maxX, double maxZ) {
      return minX >= -3.0000001E7
            && maxX <= 3.0000001E7
            && minX <= maxX
            && minZ >= -3.0000001E7
            && maxZ <= 3.0000001E7
            && minZ <= maxZ
            && level.getServer().isSameThread()
         ? ((ProjectileColumnResidency.View)level.getChunkSource())
            .sbw$columnsAbsent(Mth.floor(minX) >> 4, Mth.floor(minZ) >> 4, Mth.floor(maxX) >> 4, Mth.floor(maxZ) >> 4)
         : false;
   }

   static final class HolderBounds {
      static final int KEYS_PER_TICK = 256;
      private WeakReference<Long2ObjectMap<?>> generation = new WeakReference<>(null);
      private long lastScanTick = Long.MIN_VALUE;
      private long lastKey;
      private boolean started;
      private boolean complete;
      private int minX;
      private int maxX;
      private int minZ;
      private int maxZ;

      boolean outside(Long2ObjectMap<?> current, int x0, int z0, int x1, int z1, int serverTick) {
         if (current.isEmpty()) {
            return true;
         } else if (current instanceof Long2ObjectLinkedOpenHashMap<?> linked) {
            if (this.generation.get() != current) {
               if (this.lastScanTick == serverTick) {
                  return false;
               }

               this.generation = new WeakReference<>(current);
               this.started = this.complete = false;
               this.minX = this.minZ = Integer.MAX_VALUE;
               this.maxX = this.maxZ = Integer.MIN_VALUE;
            }

            if (!this.complete) {
               if (this.lastScanTick == serverTick) {
                  return false;
               }

               this.lastScanTick = serverTick;
               LongBidirectionalIterator keys = this.started ? linked.keySet().iterator(this.lastKey) : linked.keySet().iterator();

               for (int i = 0; i < 256 && keys.hasNext(); i++) {
                  this.lastKey = keys.nextLong();
                  this.started = true;
                  int x = ChunkPos.getX(this.lastKey);
                  int z = ChunkPos.getZ(this.lastKey);
                  this.minX = Math.min(this.minX, x);
                  this.maxX = Math.max(this.maxX, x);
                  this.minZ = Math.min(this.minZ, z);
                  this.maxZ = Math.max(this.maxZ, z);
               }

               this.complete = !keys.hasNext();
            }

            return this.complete && (x1 < this.minX || x0 > this.maxX || z1 < this.minZ || z0 > this.maxZ);
         } else {
            return false;
         }
      }
   }

   public static final class Tiles {
      private static final int TILE_SHIFT = 3;
      private static final int TILE_WIDTH = 8;
      private static final int SLOTS = 1024;
      private WeakReference<Long2ObjectMap<?>> visible = new WeakReference<>(null);
      private final long[] keys = new long[1024];
      private final byte[] occupancy = new byte[1024];
      private final ProjectileColumnResidency.HolderBounds bounds = new ProjectileColumnResidency.HolderBounds();

      public boolean absent(Long2ObjectMap<?> current, long[] lastChunkPos, int x0, int z0, int x1, int z1, int serverTick) {
         return this.bounds.outside(current, x0, z0, x1, z1, serverTick)
            ? !recentColumnIntersects(lastChunkPos, x0, z0, x1, z1)
            : this.absent(current, lastChunkPos, x0, z0, x1, z1);
      }

      public boolean absent(Long2ObjectMap<?> current, long[] lastChunkPos, int x0, int z0, int x1, int z1) {
         if (recentColumnIntersects(lastChunkPos, x0, z0, x1, z1)) {
            return false;
         } else {
            int minTileX = x0 >> 3;
            int maxTileX = x1 >> 3;
            int minTileZ = z0 >> 3;
            int maxTileZ = z1 >> 3;
            if (((long)maxTileX - minTileX + 1L) * ((long)maxTileZ - minTileZ + 1L) > 16L) {
               return false;
            } else {
               if (this.visible.get() != current) {
                  this.visible = new WeakReference<>(current);
                  Arrays.fill(this.occupancy, (byte)0);
               }

               if (current.isEmpty()) {
                  return true;
               } else {
                  for (int tx = minTileX; tx <= maxTileX; tx++) {
                     for (int tz = minTileZ; tz <= maxTileZ; tz++) {
                        if (this.hasHolder(current, tx, tz)) {
                           return false;
                        }
                     }
                  }

                  return true;
               }
            }
         }
      }

      private static boolean recentColumnIntersects(long[] positions, int x0, int z0, int x1, int z1) {
         for (long pos : positions) {
            int x = ChunkPos.getX(pos);
            int z = ChunkPos.getZ(pos);
            if (x >= x0 && x <= x1 && z >= z0 && z <= z1) {
               return true;
            }
         }

         return false;
      }

      private boolean hasHolder(Long2ObjectMap<?> current, int tileX, int tileZ) {
         long key = ChunkPos.asLong(tileX, tileZ);
         int slot = (int)HashCommon.mix(key) & 1023;
         if (this.occupancy[slot] != 0 && this.keys[slot] == key) {
            return this.occupancy[slot] == 2;
         } else {
            int firstX = tileX << 3;
            int firstZ = tileZ << 3;
            this.keys[slot] = key;

            for (int x = firstX; x < firstX + 8; x++) {
               for (int z = firstZ; z < firstZ + 8; z++) {
                  if (current.containsKey(ChunkPos.asLong(x, z))) {
                     this.occupancy[slot] = 2;
                     return true;
                  }
               }
            }

            this.occupancy[slot] = 1;
            return false;
         }
      }
   }

   public interface View {
      boolean sbw$columnsAbsent(int var1, int var2, int var3, int var4);
   }
}
