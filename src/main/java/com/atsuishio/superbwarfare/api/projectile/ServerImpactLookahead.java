package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor;
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ServerImpactLookahead {
   @NotNull
   public static final ServerImpactLookahead INSTANCE = new ServerImpactLookahead();
   private static final ThreadLocal<ServerImpactLookahead.Scratch> scratch = ThreadLocal.withInitial(ServerImpactLookahead.Scratch::new);
   public static final int STEPS = 9;
   private static long wrongPredictions;
   @NotNull
   private static final LinkedHashMap<String, Integer> withdrawnByCause = new LinkedHashMap<>();
   private static long lastWithdrawnReport = Long.MIN_VALUE;
   private static long withdrawnPredictions;
   @NotNull
   private static final WeakHashMap<Entity, BlockClipCache<LevelChunk>> blockClipCaches = new WeakHashMap<>();
   private static long blockClipsReused;
   private static long blockClipsComputed;
   @NotNull
   private static final Function3<Entity, Vec3, Vec3, Boolean> PASS_EVERY_BODY = ServerImpactLookahead::PASS_EVERY_BODY$lambda$20;

   private ServerImpactLookahead() {
   }

   @JvmStatic
   @JvmOverloads
   public static final void reportWrong(
      @NotNull ServerLevel level,
      @NotNull Entity round,
      @NotNull ServerImpactLookahead.Prediction prediction,
      boolean contactThisStep,
      boolean deviated,
      @Nullable Vec3 stepStart,
      @Nullable String passDetail
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(prediction, "prediction");
      String var10000;
      if (contactThisStep && passDetail != null) {
         var10000 = "the round touched something and flew on: " + passDetail;
      } else if (contactThisStep && deviated) {
         var10000 = "the round touched it and was deflected (ricochet / armor deflection)";
      } else if (contactThisStep) {
         var10000 = "the round touched something and flew on (passed through)";
      } else if (stepStart != null && stepStart.distanceToSqr(prediction.from) > 0.25) {
         String var22 = "%.1f";
         Object[] var27 = new Object[]{stepStart.distanceTo(prediction.from)};
         var10000 = String.format(var22, Arrays.copyOf(var27, var27.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
         var10000 = "the path changed before that step (it started " + var10000 + " blocks from the predicted start)";
      } else if (prediction.entityId >= 0) {
         Entity target = level.getEntity(prediction.entityId);
         if (target != null && !target.isRemoved()) {
            if (target.getBoundingBox().inflate(0.5).contains(prediction.point)) {
               var10000 = "the predicted target is still there but the step did not hit it";
            } else {
               String var9 = "%.1f";
               Object[] var10 = new Object[]{target.getBoundingBox().getCenter().distanceTo(prediction.point)};
               var10000 = String.format(var9, Arrays.copyOf(var10, var10.length));
               Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
               var10000 = "the predicted target moved (" + var10000 + " blocks from the point)";
            }
         } else {
            var10000 = "the predicted target is gone";
         }
      } else {
         BlockPos var10001 = BlockPos.containing((Position)prediction.point.add(prediction.point.subtract(prediction.from).normalize().scale(0.01)));
         Intrinsics.checkNotNullExpressionValue(var10001, "containing(...)");
         var10000 = ProjectileCollisionQueries.blockState(level, var10001).isAir() ? "the predicted block is gone" : "terrain the step did not hit";
      }

      String cause = var10000;
      int var23 = (int)(wrongPredictions++);
      Logger var33 = Mod.LOGGER;
      String var34 = "[SBW PROJECTILE] Predicted contact did not happen: {} {} step {} at ({}, {}, {}) {}: {}";
      ResourceLocation var10002 = EntityType.getKey(round.getType());
      String var10003 = round.getStringUUID();
      Integer var10004 = prediction.step;
      String var24 = "%.2f";
      Object[] var28 = new Object[]{prediction.point.x};
      String var10005 = String.format(var24, Arrays.copyOf(var28, var28.length));
      Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
      String var25 = "%.2f";
      var28 = new Object[]{prediction.point.y};
      String var10006 = String.format(var25, Arrays.copyOf(var28, var28.length));
      Intrinsics.checkNotNullExpressionValue(var10006, "format(...)");
      String var26 = "%.2f";
      var28 = new Object[]{prediction.point.z};
      String var10007 = String.format(var26, Arrays.copyOf(var28, var28.length));
      Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
      String var36;
      if (prediction.entityId >= 0) {
         label38: {
            Entity var10008 = level.getEntity(prediction.entityId);
            if (var10008 != null) {
               Entity it = var10008;
               String var20 = var10007;
               String var19 = var10006;
               String var18 = var10005;
               Integer var17 = var10004;
               String var16 = var10003;
               ResourceLocation var15 = var10002;
               String var14 = "[SBW PROJECTILE] Predicted contact did not happen: {} {} step {} at ({}, {}, {}) {}: {}";
               Logger var13 = var33;
               int $i$a$_let_ServerImpactLookahead$reportWrong$1 = 0;
               ResourceLocation var21 = EntityType.getKey(it.getType());
               var33 = var13;
               var34 = var14;
               var10002 = var15;
               var10003 = var16;
               var10004 = var17;
               var10005 = var18;
               var10006 = var19;
               var10007 = var20;
               if (var21 != null) {
                  var36 = var21.toString();
                  break label38;
               }
            }

            var36 = "entity " + prediction.entityId;
         }

         var36 = "on " + var36;
      } else {
         var36 = "on terrain";
      }

      var33.warn(var34, var10002, var10003, var10004, var10005, var10006, var10007, var36, cause);
   }

   // $VF: synthetic method
   public static void reportWrong$default(
      ServerLevel var0, Entity var1, ServerImpactLookahead.Prediction var2, boolean var3, boolean var4, Vec3 var5, String var6, int var7, Object var8
   ) {
      if ((var7 & 64) != 0) {
         var6 = null;
      }

      reportWrong(var0, var1, var2, var3, var4, var5, var6);
   }

   public static final long getWrongPredictions() {
      return wrongPredictions;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getWrongPredictions$annotations() {
   }

   public static final long getWithdrawnPredictions() {
      return withdrawnPredictions;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getWithdrawnPredictions$annotations() {
   }

   @JvmStatic
   public static final void reportWithdrawn(@NotNull String cause) {
      Intrinsics.checkNotNullParameter(cause, "cause");
      int var1 = (int)(withdrawnPredictions++);
      withdrawnByCause.merge(cause, 1, Integer::sum);
   }

   @JvmStatic
   public static final void flushWithdrawn(long nowNs, boolean force) {
      if (!withdrawnByCause.isEmpty()) {
         if (force || lastWithdrawnReport == Long.MIN_VALUE || nowNs - lastWithdrawnReport >= 10000000000L) {
            lastWithdrawnReport = nowNs;
            Logger var10000 = Mod.LOGGER;
            Collection var10002 = withdrawnByCause.values();
            Intrinsics.checkNotNullExpressionValue(var10002, "<get-values>(...)");
            Integer var3 = CollectionsKt.sumOfInt(var10002);
            Set var10003 = withdrawnByCause.entrySet();
            Intrinsics.checkNotNullExpressionValue(var10003, "<get-entries>(...)");
            var10000.warn(
               "[SBW PROJECTILE] Predicted contacts withdrawn: {} ({})",
               var3,
               CollectionsKt.joinToString(var10003, "; ", "", "", -1, "...", ServerImpactLookahead::flushWithdrawn$lambda$2)
            );
            withdrawnByCause.clear();
         }
      }
   }

   @JvmStatic
   public static final boolean tracked(@NotNull ServerLevel level, @NotNull Entity round) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      ChunkMap var10000 = level.getChunkSource().chunkMap;
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor");
      Object var3 = ((FarProjectileChunkMapAccessor)var10000).sbw$trackedEntities().get(round.getId());
      FarProjectileTrackedEntityAccessor var4 = var3 instanceof FarProjectileTrackedEntityAccessor ? (FarProjectileTrackedEntityAccessor)var3 : null;
      if ((var3 instanceof FarProjectileTrackedEntityAccessor ? (FarProjectileTrackedEntityAccessor)var3 : null) == null) {
         return false;
      } else {
         FarProjectileTrackedEntityAccessor tracked = var4;
         Set var5 = tracked.sbw$seenBy();
         Intrinsics.checkNotNullExpressionValue(var5, "sbw$seenBy(...)");
         return !var5.isEmpty();
      }
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final ServerImpactLookahead.Prediction predict(
      @NotNull ServerLevel level,
      @NotNull Entity round,
      @NotNull SmoothedBallisticProjectile ballistic,
      int shooterId,
      int shooterRootId,
      @Nullable Function1<? super ClipContext, ? extends BlockHitResult> blocks,
      @NotNull ClientImpactClip.BodyTest bodies,
      @Nullable Function3<? super Entity, ? super Vec3, ? super Vec3, Boolean> passes
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(ballistic, "ballistic");
      Intrinsics.checkNotNullParameter(bodies, "bodies");
      if (INSTANCE.ordinaryHorizonAbsent(level, round, ballistic)) {
         blockClipCaches.remove(round);
         return null;
      } else {
         ServerImpactLookahead.Scratch reusable = scratch.get();
         ServerImpactLookahead.Scratch work = reusable.getInUse() ? new ServerImpactLookahead.Scratch() : reusable;
         work.setInUse(true);
         ObjectRef usedCache = new ObjectRef();

         ServerImpactLookahead.Prediction var11;
         try {
            var11 = ProjectileCollisionQueries.INSTANCE.withLoadedColumns(level, round, () -> ServerImpactLookahead.predict$lambda$10(level, round, ballistic, shooterId, shooterRootId, work, blocks, bodies, passes, usedCache));
         } finally {
            if (usedCache.element == null) {
               blockClipCaches.remove(round);
            } else {
               BlockClipCache var10000 = (BlockClipCache)usedCache.element;
               if ((BlockClipCache)usedCache.element != null) {
                  var10000.commit();
               }
            }

            work.getColumns().clear();
            work.setInUse(false);
         }

         return var11;
      }
   }

   // $VF: synthetic method
   public static ServerImpactLookahead.Prediction predict$default(
      ServerLevel var0,
      Entity var1,
      SmoothedBallisticProjectile var2,
      int var3,
      int var4,
      Function1 var5,
      ClientImpactClip.BodyTest var6,
      Function3 var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 128) != 0) {
         var7 = null;
      }

      return predict(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   private final boolean ordinaryHorizonAbsent(ServerLevel level, Entity round, SmoothedBallisticProjectile ballistic) {
      if (ballistic != round) {
         return false;
      } else {
         if (round.getClass() == SmallCannonShellEntity.class) {
            Intrinsics.checkNotNull(round, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity");
            SmallCannonShellEntity shell = (SmallCannonShellEntity)round;
            if (shell.hasPhysicalRocketMotor() || shell.rocketMotorFlight() != null) {
               return false;
            }
         } else if (round.getClass() != ProjectileEntity.class) {
            return false;
         }

         Vec3 var10000 = round.position();
         Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
         Vec3 p$iv = var10000;
         var10000 = round.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10000, "getDeltaMovement(...)");
         Vec3 v$iv = var10000;
         int $i$f$absentHorizon$superbwarfare = 0;
         boolean var24;
         if (access$finite(this, p$iv) && access$finite(this, v$iv) && !(Math.abs(v$iv.x) > 4096.0) && !(Math.abs(v$iv.z) > 4096.0)) {
            double endX$iv = p$iv.x + 9 * v$iv.x;
            double endZ$iv = p$iv.z + 9 * v$iv.z;
            if (!(Math.max(Math.abs(p$iv.x), Math.abs(endX$iv)) > 3.0000001E7) && !(Math.max(Math.abs(p$iv.z), Math.abs(endZ$iv)) > 3.0000001E7)) {
               double pad$iv = 2.000001;
               double var25 = Math.min(p$iv.x, endX$iv) - pad$iv;
               double var10001 = Math.min(p$iv.z, endZ$iv) - pad$iv;
               double var10002 = Math.max(p$iv.x, endX$iv) + pad$iv;
               double z1 = Math.max(p$iv.z, endZ$iv) + pad$iv;
               double x1 = var10002;
               double z0 = var10001;
               double x0 = var25;
               int $i$a$_absentHorizon$superbwarfare_ServerImpactLookahead$ordinaryHorizonAbsent$1 = 0;
               var24 = ProjectileColumnResidency.definitelyAbsent(level, x0, z0, x1, z1);
            } else {
               var24 = false;
            }
         } else {
            var24 = false;
         }

         return var24;
      }
   }

   public final boolean absentHorizon$superbwarfare(
      @NotNull Vec3 p, @NotNull Vec3 v, @NotNull Function4<? super Double, ? super Double, ? super Double, ? super Double, Boolean> absent
   ) {
      Intrinsics.checkNotNullParameter(p, "p");
      Intrinsics.checkNotNullParameter(v, "v");
      Intrinsics.checkNotNullParameter(absent, "absent");
      int $i$f$absentHorizon$superbwarfare = 0;
      if (access$finite(this, p) && access$finite(this, v) && !(Math.abs(v.x) > 4096.0) && !(Math.abs(v.z) > 4096.0)) {
         double endX = p.x + 9 * v.x;
         double endZ = p.z + 9 * v.z;
         if (!(Math.max(Math.abs(p.x), Math.abs(endX)) > 3.0000001E7) && !(Math.max(Math.abs(p.z), Math.abs(endZ)) > 3.0000001E7)) {
            double pad = 2.000001;
            return (Boolean)absent.invoke(Math.min(p.x, endX) - pad, Math.min(p.z, endZ) - pad, Math.max(p.x, endX) + pad, Math.max(p.z, endZ) + pad);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private final LevelChunk chunkAt(ServerLevel level, ServerImpactLookahead.Scratch work, long key) {
      Long2ObjectOpenHashMap columns = work.getColumns();
      if (!columns.containsKey(key)) {
         columns.put(key, level.getChunkSource().getChunkNow(ChunkPos.getX(key), ChunkPos.getZ(key)));
      }

      return (LevelChunk)columns.get(key);
   }

   public static final long getBlockClipsReused() {
      return blockClipsReused;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getBlockClipsReused$annotations() {
   }

   public static final long getBlockClipsComputed() {
      return blockClipsComputed;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getBlockClipsComputed$annotations() {
   }

   private final ServerImpactLookahead.Prediction predictPaths(
      ServerLevel level,
      Entity round,
      SmoothedBallisticProjectile ballistic,
      int shooterId,
      int shooterRootId,
      ServerImpactLookahead.Scratch work,
      Function1<? super ClipContext, ? extends BlockHitResult> blocks,
      ClientImpactClip.BodyTest bodies,
      Function3<? super Entity, ? super Vec3, ? super Vec3, Boolean> passes
   ) {
      Function1 excluded = _a0 -> ServerImpactLookahead.predictPaths$lambda$12(shooterId, shooterRootId, (Entity)_a0);
      boolean standardBullet = round.getClass() == ProjectileEntity.class && ballistic == round;
      Vec3 start = round.position();
      Vec3 velocity = round.getDeltaMovement();
      int decided = 0;
      PassedBody passed = new PassedBody();
      Integer stepVelocity = ballistic.passedBodyExcludedOn(round.tickCount + 1);
      int it = stepVelocity.intValue();
      int $i$a$_takeIf_ServerImpactLookahead$predictPaths$1 = 0;
      Integer var10000 = it >= 0 ? stepVelocity : null;
      if ((it >= 0 ? stepVelocity : null) != null) {
         it = var10000.intValue();
         $i$a$_takeIf_ServerImpactLookahead$predictPaths$1 = 0;
         passed.passed(it, round.tickCount);
      }

      while (decided < 9) {
         Vec3[] path = work.getPath();
         Vec3[] stepVelocityx = work.getVelocity();
         boolean[] needsBlocks = work.getTerrain();
         path[0] = start;
         Vec3 v = velocity;
         int steps = 0;
         boolean mayHitBody = false;
         boolean mayHitBlock = false;

         while (decided + steps < 9) {
            Vec3 var75 = path[steps];
            Intrinsics.checkNotNull(path[steps]);
            Vec3 from = var75;
            Vec3 next = from.add(v);
            Intrinsics.checkNotNull(next);
            if (this.finite(next)) {
               boolean canReachTerrain = ProjectileTerrainBounds.INSTANCE
                  .intersects(from.y, from.y, v.y, 0, 2.0, level.getMinBuildHeight(), level.getMaxBuildHeight());
               ProjectileClearTerrain var62 = ProjectileClearTerrain.INSTANCE;
               int $i$f$coverage$superbwarfare = 0;
               int $i$f$visit$superbwarfare = 0;
               ProjectileClearTerrain.Coverage var81;
               if (var62.withinLimit$superbwarfare(from) && var62.withinLimit$superbwarfare(next)) {
                  int x0$iv$iv = Mth.floor(Math.min(from.x, next.x) - 2.0) >> 4;
                  int x1$iv$iv = Mth.floor(Math.max(from.x, next.x) + 2.0) >> 4;
                  int z0$iv$iv = Mth.floor(Math.min(from.z, next.z) - 2.0) >> 4;
                  int z1$iv$iv = Mth.floor(Math.max(from.z, next.z) + 2.0) >> 4;
                  int y0$iv$iv = Mth.floor(Math.min(from.y, next.y) - 2.0) >> 4;
                  int y1$iv$iv = Mth.floor(Math.max(from.y, next.y) + 2.0) >> 4;
                  long columns$iv$iv = ((long)x1$iv$iv - x0$iv$iv + 1L) * ((long)z1$iv$iv - z0$iv$iv + 1L);
                  label208:
                  if (columns$iv$iv <= 256L && columns$iv$iv * ((long)y1$iv$iv - y0$iv$iv + 1L) <= 512L) {
                     ProjectileClearTerrain.Coverage coverage$iv$iv = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN;
                     int x$iv$iv = x0$iv$iv;
                     if (x0$iv$iv <= x1$iv$iv) {
                        while (true) {
                           int z$iv$iv = z0$iv$iv;
                           if (z0$iv$iv <= z1$iv$iv) {
                              while (true) {
                                 int $i$a$_visit$superbwarfare_ProjectileClearTerrain$coverage$1$iv = 0;
                                 int $i$a$_coverage$superbwarfare_ServerImpactLookahead$predictPaths$coverage$1 = 0;
                                 LevelChunk chunk$iv = INSTANCE.chunkAt(level, work, ChunkPos.asLong(x$iv$iv, z$iv$iv));
                                 ProjectileClearTerrain.Coverage var82;
                                 if (chunk$iv == null) {
                                    var82 = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN;
                                 } else {
                                    int bottom$iv = Math.max(y0$iv$iv, ((Level)level).getMinSection());
                                    int top$iv = Math.min(y1$iv$iv, ((Level)level).getMaxSection() - 1);
                                    int y$iv = bottom$iv;
                                    if (bottom$iv <= top$iv) {
                                       while (true) {
                                          if (!chunk$iv.getSection(y$iv - ((Level)level).getMinSection()).hasOnlyAir()) {
                                             var81 = ProjectileClearTerrain.Coverage.UNKNOWN;
                                             break label208;
                                          }

                                          if (y$iv == top$iv) {
                                             break;
                                          }

                                          y$iv++;
                                       }
                                    }

                                    var82 = ProjectileClearTerrain.Coverage.ONLY_AIR;
                                 }

                                 switch (var82) {
                                    case UNKNOWN:
                                       var81 = ProjectileClearTerrain.Coverage.UNKNOWN;
                                       break label208;
                                    case ONLY_AIR:
                                       coverage$iv$iv = ProjectileClearTerrain.Coverage.ONLY_AIR;
                                    case NO_RESIDENT_COLUMN:
                                       break;
                                    default:
                                       throw new NoWhenBranchMatchedException();
                                 }

                                 if (z$iv$iv == z1$iv$iv) {
                                    break;
                                 }

                                 z$iv$iv++;
                              }
                           }

                           if (x$iv$iv == x1$iv$iv) {
                              break;
                           }

                           x$iv$iv++;
                        }
                     }

                     var81 = coverage$iv$iv;
                  } else {
                     var81 = ProjectileClearTerrain.Coverage.UNKNOWN;
                  }
               } else {
                  var81 = ProjectileClearTerrain.Coverage.UNKNOWN;
               }

               ProjectileClearTerrain.Coverage coverage = var81;
               needsBlocks[steps] = canReachTerrain && blocks != null && coverage == ProjectileClearTerrain.Coverage.UNKNOWN;
               if (needsBlocks[steps]) {
                  mayHitBlock = true;
               }

               if (coverage != ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN) {
                  mayHitBody = true;
               }

               stepVelocityx[steps] = v;
               path[++steps] = next;
               int motionTick = round.tickCount + decided + steps;
               Vec3 var83;
               if (standardBullet && coverage != ProjectileClearTerrain.Coverage.UNKNOWN) {
                  Intrinsics.checkNotNull(v);
                  var83 = ballistic.ballisticStepAt(motionTick, v);
               } else {
                  Intrinsics.checkNotNull(v);
                  var83 = ballistic.ballisticStepThrough(from, next, v, motionTick, ballistic.touchesWaterAt(from));
               }

               v = var83;
               continue;
            }
            break;
         }

         if (steps == 0 || !mayHitBody && !mayHitBlock) {
            return null;
         }

         List candidates = this.loadedEntities(level, round, path, steps, work.getSweeps(), excluded);
         if (!mayHitBlock && candidates.isEmpty()) {
            return null;
         }

         Function1 candidatesOf = _a0 -> ServerImpactLookahead.predictPaths$lambda$16(candidates, ((AABB)_a0));
         ServerImpactLookahead $this$predictPaths_u24lambda_u2418 = this;
         int $i$a$_run_ServerImpactLookahead$predictPaths$outcome$1 = 0;
         ServerImpactLookahead.PathOutcome result = ServerImpactLookahead.PathOutcome.Companion.getCLEAR();
         int k = 1;
         int $i$f$visit$superbwarfarex = steps;
         if (k <= steps) {
            while (true) {
               Vec3 var76 = path[k - 1];
               Intrinsics.checkNotNull(path[k - 1]);
               Vec3 from = var76;
               int step = round.tickCount + decided + k;
               Function3 stepPasses = ballistic.bodiesPassOnStep(step) ? PASS_EVERY_BODY : passes;
               int passedId = passed.excludedOn(step);
               Function1 stepExcluded = passedId < 0 ? excluded : _a0 -> ServerImpactLookahead.predictPaths$lambda$18$lambda$17(excluded, passedId, (Entity)_a0);
               Function1 stepBlocks = needsBlocks[k - 1] ? blocks : null;
               if (stepBlocks != null || !candidates.isEmpty()) {
                  Level var77 = (Level)level;
                  Vec3 var10003 = path[k];
                  Intrinsics.checkNotNull(path[k]);
                  ClientImpactClip.Contact var78 = ClientImpactClip.clipStep(
                     var77, round, from, var10003, stepExcluded, stepBlocks, candidates.isEmpty() ? null : bodies, candidatesOf, stepPasses, decided + k
                  );
                  if (var78 != null) {
                     ClientImpactClip.Contact contact = var78;
                     if (!contact.getPasses()) {
                        result = new ServerImpactLookahead.PathOutcome(
                           new ServerImpactLookahead.Prediction(step, contact.getPoint(), contact.getEntity() != null ? contact.getEntity().getId() : -1, from), null, k
                        );
                        break;
                     }

                     Vec3 var79 = stepVelocityx[k - 1];
                     Intrinsics.checkNotNull(stepVelocityx[k - 1]);
                     Vec3 sv = var79;
                     Entity var10001 = contact.getEntity();
                     Intrinsics.checkNotNull(contact.getEntity());
                     double factor = ballistic.contactPassVelocityFactor(var10001, contact.getPoint(), from, sv);
                     if (factor != 1.0) {
                        var10001 = contact.getEntity();
                        Intrinsics.checkNotNull(contact.getEntity());
                        passed.passed(var10001.getId(), step);
                        result = new ServerImpactLookahead.PathOutcome(null, BallisticPass.after(ballistic, from, sv, factor, step), k);
                        break;
                     }
                  }
               }

               if (k == $i$f$visit$superbwarfarex) {
                  break;
               }

               k++;
            }
         }

         ServerImpactLookahead.Prediction pass = result.getPrediction();
         if (pass != null) {
            int $i$a$_let_ServerImpactLookahead$predictPaths$3 = 0;
            return pass;
         }

         BallisticPass.Step var80 = result.getPass();
         if (var80 == null) {
            return null;
         }

         BallisticPass.Step passx = var80;
         start = passx.getEnd();
         velocity = passx.getVelocity();
         decided += result.getSteps();
      }

      return null;
   }

   private final List<Entity> loadedEntities(
      ServerLevel level, Entity round, Vec3[] path, int steps, AABB[] sweeps, Function1<? super Entity, Boolean> excluded
   ) {
      for (int k = 0; k < steps; k++) {
         Vec3 var10004 = path[k];
         Intrinsics.checkNotNull(path[k]);
         Vec3 var10005 = path[k + 1];
         Intrinsics.checkNotNull(path[k + 1]);
         sweeps[k] = new AABB(var10004, var10005).inflate(1.0);
      }

      AABB var10000 = sweeps[0];
      Intrinsics.checkNotNull(sweeps[0]);
      AABB union = var10000;

      for (int k = 1; k < steps; k++) {
         AABB var10001 = sweeps[k];
         Intrinsics.checkNotNull(sweeps[k]);
         union = union.minmax(var10001);
      }

      List var10 = level.getEntities(round, union, _a0 -> ServerImpactLookahead.loadedEntities$lambda$22(excluded, level, steps, sweeps, (Entity)_a0));
      Intrinsics.checkNotNullExpressionValue(var10, "getEntities(...)");
      return var10;
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   @JvmStatic
   @JvmOverloads
   public static final void reportWrong(
      @NotNull ServerLevel level,
      @NotNull Entity round,
      @NotNull ServerImpactLookahead.Prediction prediction,
      boolean contactThisStep,
      boolean deviated,
      @Nullable Vec3 stepStart
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(prediction, "prediction");
      reportWrong$default(level, round, prediction, contactThisStep, deviated, stepStart, null, 64, null);
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final ServerImpactLookahead.Prediction predict(
      @NotNull ServerLevel level,
      @NotNull Entity round,
      @NotNull SmoothedBallisticProjectile ballistic,
      int shooterId,
      int shooterRootId,
      @Nullable Function1<? super ClipContext, ? extends BlockHitResult> blocks,
      @NotNull ClientImpactClip.BodyTest bodies
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(ballistic, "ballistic");
      Intrinsics.checkNotNullParameter(bodies, "bodies");
      return predict$default(level, round, ballistic, shooterId, shooterRootId, blocks, bodies, null, 128, null);
   }

   private static final Integer reportWithdrawn$lambda$1(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Integer)$tmp0.invoke(p0, p1);
   }

   private static final CharSequence flushWithdrawn$lambda$2(Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getValue() + " x " + it.getKey();
   }

   private static final int predict$lambda$10$lambda$9$lambda$8$lambda$4$lambda$3(LevelChunk chunk) {
      Intrinsics.checkNotNullParameter(chunk, "chunk");
      return ((BlockEpochHolder)chunk).sbw$blockEpoch();
   }

   private static final LevelChunk predict$lambda$10$lambda$9$lambda$8$lambda$6(ServerLevel $level, ServerImpactLookahead.Scratch $work, long key) {
      Intrinsics.checkNotNullParameter($level, "$level");
      ServerImpactLookahead var10000 = INSTANCE;
      Intrinsics.checkNotNull($work);
      return var10000.chunkAt($level, $work, key);
   }

   private static final BlockHitResult predict$lambda$10$lambda$9$lambda$8$lambda$7(Function1 $clip, ClipContext $context) {
      Intrinsics.checkNotNullParameter($clip, "$clip");
      Intrinsics.checkNotNullParameter($context, "$context");
      return (BlockHitResult)$clip.invoke($context);
   }

   private static final BlockHitResult predict$lambda$10$lambda$9$lambda$8(
      ObjectRef $usedCache, Entity $round, ServerLevel $level, ServerImpactLookahead.Scratch $work, Function1 $clip, ClipContext context
   ) {
      Intrinsics.checkNotNullParameter($usedCache, "$usedCache");
      Intrinsics.checkNotNullParameter($round, "$round");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($clip, "$clip");
      Intrinsics.checkNotNullParameter(context, "context");
      BlockClipCache var10000 = (BlockClipCache)$usedCache.element;
      if ((BlockClipCache)$usedCache.element == null) {
         Map $this$getOrPut$iv = blockClipCaches;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get($round);
         if (value$iv == null) {
            int $i$a$_getOrPut_ServerImpactLookahead$predict$1$1$1$cache$1 = 0;
            Object answer$iv = new BlockClipCache(_a0 -> ServerImpactLookahead.predict$lambda$10$lambda$9$lambda$8$lambda$4$lambda$3((LevelChunk)_a0));
            $this$getOrPut$iv.put($round, answer$iv);
            var10000 = (BlockClipCache)answer$iv;
         } else {
            var10000 = (BlockClipCache)value$iv;
         }

         Object var12 = var10000;
         BlockClipCache it = (BlockClipCache)var12;
         int $i$a$_also_ServerImpactLookahead$predict$1$1$1$cache$2 = 0;
         $usedCache.element = it;
         var10000 = (BlockClipCache)var12;
      }

      BlockClipCache cache = var10000;
      long before = cache.getReused();
      Vec3 var10001 = context.getFrom();
      Intrinsics.checkNotNullExpressionValue(var10001, "getFrom(...)");
      Vec3 var10002 = context.getTo();
      Intrinsics.checkNotNullExpressionValue(var10002, "getTo(...)");
      BlockHitResult hit = cache.clip(
         var10001,
         var10002,
         _a0 -> ServerImpactLookahead.predict$lambda$10$lambda$9$lambda$8$lambda$6($level, $work, ((Number)_a0).longValue()),
         () -> ServerImpactLookahead.predict$lambda$10$lambda$9$lambda$8$lambda$7($clip, context)
      );
      if (before == cache.getReused()) {
         int var16 = (int)(blockClipsComputed++);
      } else {
         int var17 = (int)(blockClipsReused++);
      }

      return hit;
   }

   private static final ServerImpactLookahead.Prediction predict$lambda$10(
      ServerLevel $level,
      Entity $round,
      SmoothedBallisticProjectile $ballistic,
      int $shooterId,
      int $shooterRootId,
      ServerImpactLookahead.Scratch $work,
      Function1 $blocks,
      ClientImpactClip.BodyTest $bodies,
      Function3 $passes,
      ObjectRef $usedCache
   ) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($round, "$round");
      Intrinsics.checkNotNullParameter($ballistic, "$ballistic");
      Intrinsics.checkNotNullParameter($bodies, "$bodies");
      Intrinsics.checkNotNullParameter($usedCache, "$usedCache");
      ServerImpactLookahead var10000 = INSTANCE;
      ServerLevel var10001 = $level;
      Entity var10002 = $round;
      SmoothedBallisticProjectile var10003 = $ballistic;
      int var10004 = $shooterId;
      int var10005 = $shooterRootId;
      Intrinsics.checkNotNull($work);
      ServerImpactLookahead.Scratch var10006 = $work;
      Function1 var10007;
      if ($blocks != null) {
         ServerImpactLookahead var12 = var10000;
         int $i$a$_let_ServerImpactLookahead$predict$1$1 = 0;
         Function1 var19 = _a0 -> ServerImpactLookahead.predict$lambda$10$lambda$9$lambda$8($usedCache, $round, $level, $work, $blocks, (ClipContext)_a0);
         var10000 = var12;
         var10001 = $level;
         var10002 = $round;
         var10003 = $ballistic;
         var10004 = $shooterId;
         var10005 = $shooterRootId;
         var10006 = $work;
         var10007 = var19;
      } else {
         var10007 = null;
      }

      return var10000.predictPaths(var10001, var10002, var10003, var10004, var10005, var10006, var10007, $bodies, $passes);
   }

   private static final boolean predictPaths$lambda$12(int $shooterId, int $shooterRootId, Entity e) {
      Intrinsics.checkNotNullParameter(e, "e");
      return e.getId() == $shooterId || $shooterRootId >= 0 && e.getRootVehicle().getId() == $shooterRootId;
   }

   private static final List predictPaths$lambda$16(List $candidates, AABB it) {
      Intrinsics.checkNotNullParameter($candidates, "$candidates");
      Intrinsics.checkNotNullParameter(it, "it");
      return $candidates;
   }

   private static final boolean predictPaths$lambda$18$lambda$17(Function1 $excluded, int $passedId, Entity e) {
      Intrinsics.checkNotNullParameter($excluded, "$excluded");
      Intrinsics.checkNotNullParameter(e, "e");
      return (Boolean)$excluded.invoke(e) || e.getId() == $passedId;
   }

   private static final boolean PASS_EVERY_BODY$lambda$20(Entity var0, Vec3 var1, Vec3 var2) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      return true;
   }

   private static final boolean loadedEntities$lambda$22(Function1 $excluded, ServerLevel $level, int $steps, AABB[] $sweeps, Entity entity) {
      Intrinsics.checkNotNullParameter($excluded, "$excluded");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($sweeps, "$sweeps");
      Intrinsics.checkNotNull(entity);
      if (!(Boolean)$excluded.invoke(entity)
         && entity.isPickable()
         && !entity.isSpectator()
         && entity.isAlive()
         && ProjectileCollisionQueries.allowsInteraction((Level)$level, entity.getX(), entity.getZ())) {
         Iterable $this$any$iv = (Iterable)RangesKt.until(0, $steps);
         int $i$f$any = 0;
         boolean var11;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var11 = false;
         } else {
            Iterator var7 = $this$any$iv.iterator();

            while (true) {
               if (!var7.hasNext()) {
                  var11 = false;
                  break;
               }

               int element$iv = ((IntIterator)var7).nextInt();
               int $i$a$_any_ServerImpactLookahead$loadedEntities$1$1 = 0;
               AABB var10000 = $sweeps[element$iv];
               Intrinsics.checkNotNull($sweeps[element$iv]);
               if (var10000.intersects(entity.getBoundingBox())) {
                  var11 = true;
                  break;
               }
            }
         }

         if (var11) {
            return true;
         }
      }

      return false;
   }

   private static final boolean loadedEntities$lambda$23(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   // $VF: synthetic method
   public static final boolean access$finite(ServerImpactLookahead $this, Vec3 v) {
      return $this.finite(v);
   }

      private static final class PathOutcome {
      @NotNull
      public static final ServerImpactLookahead.PathOutcome.Companion Companion = new ServerImpactLookahead.PathOutcome.Companion(null);
      @Nullable
      private final ServerImpactLookahead.Prediction prediction;
      @Nullable
      private final BallisticPass.Step pass;
      private final int steps;
      @NotNull
      private static final ServerImpactLookahead.PathOutcome CLEAR = new ServerImpactLookahead.PathOutcome(null, null, 0);

      public PathOutcome(@Nullable ServerImpactLookahead.Prediction prediction, @Nullable BallisticPass.Step pass, int steps) {
         this.prediction = prediction;
         this.pass = pass;
         this.steps = steps;
      }

      @Nullable
      public final ServerImpactLookahead.Prediction getPrediction() {
         return this.prediction;
      }

      @Nullable
      public final BallisticPass.Step getPass() {
         return this.pass;
      }

      public final int getSteps() {
         return this.steps;
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final ServerImpactLookahead.PathOutcome getCLEAR() {
            return ServerImpactLookahead.PathOutcome.CLEAR;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Prediction {
      @JvmField
      public final int step;
      @JvmField
      @NotNull
      public final Vec3 point;
      @JvmField
      public final int entityId;
      @JvmField
      @NotNull
      public final Vec3 from;

      public Prediction(int step, @NotNull Vec3 point, int entityId, @NotNull Vec3 from) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(from, "from");
         this.step = step;
         this.point = point;
         this.entityId = entityId;
         this.from = from;
      }
   }

      private static final class Scratch {
      @NotNull
      private final Long2ObjectOpenHashMap<LevelChunk> columns = new Long2ObjectOpenHashMap();
      @NotNull
      private final Vec3[] path = new Vec3[10];
      @NotNull
      private final Vec3[] velocity = new Vec3[9];
      @NotNull
      private final boolean[] terrain = new boolean[9];
      @NotNull
      private final AABB[] sweeps = new AABB[9];
      private boolean inUse;

      public Scratch() {
      }

      @NotNull
      public final Long2ObjectOpenHashMap<LevelChunk> getColumns() {
         return this.columns;
      }

      @NotNull
      public final Vec3[] getPath() {
         return this.path;
      }

      @NotNull
      public final Vec3[] getVelocity() {
         return this.velocity;
      }

      @NotNull
      public final boolean[] getTerrain() {
         return this.terrain;
      }

      @NotNull
      public final AABB[] getSweeps() {
         return this.sweeps;
      }

      public final boolean getInUse() {
         return this.inUse;
      }

      public final void setInUse(boolean var1) {
         this.inUse = var1;
      }
   }
}
