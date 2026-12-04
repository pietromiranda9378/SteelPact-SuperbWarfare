package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ClientVisualTerrainContacts;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight;
import com.atsuishio.superbwarfare.api.projectile.ProjectileClearTerrain;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.particle.BlastEffects;
import com.atsuishio.superbwarfare.compat.voxy.ClientVoxyProjectileTerrain;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.Predicate;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class ClientProjectileTerrainImpacts {
   @NotNull
   public static final ClientProjectileTerrainImpacts INSTANCE = new ClientProjectileTerrainImpacts();
   @Nullable
   private static ClientLevel world;
   @NotNull
   private static final ClientVisualTerrainContacts<ClientProjectileTerrainImpacts.Step, ClientProjectileTerrainImpacts.Contact> contacts = new ClientVisualTerrainContacts<>(
      (Function1<? super ClientProjectileTerrainImpacts.Step, ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact>>)(
         new Function1<ClientProjectileTerrainImpacts.Step, ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact>>(INSTANCE) {
            public final ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact> invoke(ClientProjectileTerrainImpacts.Step p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               return ((ClientProjectileTerrainImpacts)this.receiver).read(p0);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1) {
               return this.invoke((ClientProjectileTerrainImpacts.Step)p1);
            }
         }
      ),
      (Function2<? super UUID, ? super ClientProjectileTerrainImpacts.Contact, Unit>)(
         new Function2<UUID, ClientProjectileTerrainImpacts.Contact, Unit>(INSTANCE) {
            public final void invoke(UUID p0, ClientProjectileTerrainImpacts.Contact p1) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               ((ClientProjectileTerrainImpacts)this.receiver).emit(p0, p1);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2) {
               this.invoke((UUID)p1, (ClientProjectileTerrainImpacts.Contact)p2);
               return Unit.INSTANCE;
            }
         }
      ),
      <unrepresentable>.INSTANCE
   );
   @Nullable
   private static Predicate<ClientTerrainImpact> impactPresenter;
   @NotNull
   private static final HashMap<UUID, Integer> tracking = new HashMap<>();
   @NotNull
   private static final double[] recentDistances = new double[32];
   private static int distanceIndex;
   private static int renderRadius;
   @NotNull
   private static final Long2ObjectOpenHashMap<LevelChunk> columns = new Long2ObjectOpenHashMap();
   private static long columnTick = Long.MIN_VALUE;

   private ClientProjectileTerrainImpacts() {
   }

   @JvmStatic
   public static final void setImpactPresenter(@NotNull Predicate<ClientTerrainImpact> presenter) {
      Intrinsics.checkNotNullParameter(presenter, "presenter");
      impactPresenter = presenter;
   }

   private final LevelChunk column(ClientLevel level, int x, int z) {
      if (level.getGameTime() != columnTick) {
         columns.clear();
         columnTick = level.getGameTime();
      }

      long key = ChunkPos.asLong(x, z);
      LevelChunk cached = (LevelChunk)columns.get(key);
      if (cached == null && !columns.containsKey(key)) {
         LevelChunk loaded = level.getChunkSource().getChunkNow(x, z);
         if (columns.size() < 16384) {
            columns.put(key, loaded);
         }

         return loaded;
      } else {
         return cached;
      }
   }

   public final boolean crossesGap$superbwarfare(@NotNull ClientLevel level, @NotNull Vec3 from, @NotNull Vec3 to) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      this.attach(level);
      LoadedProjectileFlight this_$iv = LoadedProjectileFlight.INSTANCE;
      int $i$f$crossesGap = 0;
      int $i$f$visitColumns = 0;
      int x$iv$iv = LoadedProjectileFlight.access$column(this_$iv, from.x);
      int z$iv$iv = LoadedProjectileFlight.access$column(this_$iv, from.z);
      int lastX$iv$iv = LoadedProjectileFlight.access$column(this_$iv, to.x);
      int lastZ$iv$iv = LoadedProjectileFlight.access$column(this_$iv, to.z);
      int stepX$iv$iv = Intrinsics.compare(lastX$iv$iv, x$iv$iv);
      int stepZ$iv$iv = Intrinsics.compare(lastZ$iv$iv, z$iv$iv);
      double dx$iv$iv = Math.abs(to.x - from.x);
      double dz$iv$iv = Math.abs(to.z - from.z);

      boolean var10000;
      while (true) {
         int $i$a$_visitColumns_LoadedProjectileFlight$crossesGap$1$iv = 0;
         int $i$a$_crossesGap_ClientProjectileTerrainImpacts$crossesGap$1 = 0;
         if (INSTANCE.column(level, x$iv$iv, z$iv$iv) == null) {
            var10000 = true;
            break;
         }

         if (x$iv$iv == lastX$iv$iv && z$iv$iv == lastZ$iv$iv) {
            var10000 = false;
            break;
         }

         if (x$iv$iv == lastX$iv$iv) {
            z$iv$iv += stepZ$iv$iv;
         } else if (z$iv$iv == lastZ$iv$iv) {
            x$iv$iv += stepX$iv$iv;
         } else {
            double boundaryX$iv$iv = ((double)x$iv$iv + (stepX$iv$iv > 0 ? 1 : 0)) * 16.0;
            double boundaryZ$iv$iv = ((double)z$iv$iv + (stepZ$iv$iv > 0 ? 1 : 0)) * 16.0;
            double alongX$iv$iv = Math.abs(boundaryX$iv$iv - from.x) * dz$iv$iv;
            double alongZ$iv$iv = Math.abs(boundaryZ$iv$iv - from.z) * dx$iv$iv;
            if (alongX$iv$iv <= alongZ$iv$iv) {
               x$iv$iv += stepX$iv$iv;
            }

            if (alongZ$iv$iv <= alongX$iv$iv) {
               z$iv$iv += stepZ$iv$iv;
            }
         }
      }

      return var10000;
   }

   private final void observe(Vec3 point) {
      Minecraft mc = Minecraft.getInstance();
      double distance = point.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition());
      double nativeRange = RangesKt.coerceAtLeast(mc.options.getEffectiveRenderDistance() - 1, 1) * 16.0;
      if (!(distance <= nativeRange * nativeRange) && !(distance <= recentDistances[distanceIndex])) {
         recentDistances[distanceIndex] = distance;
         renderRadius = Math.max(renderRadius, (int)Math.ceil(Math.sqrt(distance)) + 32);
      }
   }

   @JvmStatic
   public static final int projectionRadius() {
      return renderRadius;
   }

   private final void reset() {
      contacts.clear();
      columns.clear();
      columnTick = Long.MIN_VALUE;
      tracking.clear();
      ArraysKt.fill$default(recentDistances, 0.0, 0, 0, 6, null);
      renderRadius = 0;
   }

   private final ClientVisualTerrainContacts.Read<ClientProjectileTerrainImpacts.Contact> read(ClientProjectileTerrainImpacts.Step context) {
      if (world == null) {
         return new ClientVisualTerrainContacts.Read<>(null, false, 3, null);
      } else {
         ClientLevel level;
         BlockHitResult var45;
         label130: {
            level = world;
            if (context.getVisualOnly()) {
               ProjectileClearTerrain result = ProjectileClearTerrain.INSTANCE;
               Vec3 var10000 = context.getFrom();
               Intrinsics.checkNotNullExpressionValue(var10000, "getFrom(...)");
               Vec3 voxel = var10000;
               Vec3 var42 = context.getTo();
               Intrinsics.checkNotNullExpressionValue(var42, "getTo(...)");
               Vec3 to$iv = var42;
               int $i$f$coverage$superbwarfare = 0;
               int $i$f$visit$superbwarfare = 0;
               ProjectileClearTerrain.Coverage var43;
               if (result.withinLimit$superbwarfare(voxel) && result.withinLimit$superbwarfare(to$iv)) {
                  int x0$iv$iv = Mth.floor(Math.min(voxel.x, to$iv.x) - 2.0) >> 4;
                  int x1$iv$iv = Mth.floor(Math.max(voxel.x, to$iv.x) + 2.0) >> 4;
                  int z0$iv$iv = Mth.floor(Math.min(voxel.z, to$iv.z) - 2.0) >> 4;
                  int z1$iv$iv = Mth.floor(Math.max(voxel.z, to$iv.z) + 2.0) >> 4;
                  int y0$iv$iv = Mth.floor(Math.min(voxel.y, to$iv.y) - 2.0) >> 4;
                  int y1$iv$iv = Mth.floor(Math.max(voxel.y, to$iv.y) + 2.0) >> 4;
                  long columns$iv$iv = ((long)x1$iv$iv - x0$iv$iv + 1L) * ((long)z1$iv$iv - z0$iv$iv + 1L);
                  label121:
                  if (columns$iv$iv <= 256L && columns$iv$iv * ((long)y1$iv$iv - y0$iv$iv + 1L) <= 512L) {
                     ProjectileClearTerrain.Coverage coverage$iv$iv = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN;
                     int x$iv$iv = x0$iv$iv;
                     if (x0$iv$iv <= x1$iv$iv) {
                        while (true) {
                           int z$iv$iv = z0$iv$iv;
                           if (z0$iv$iv <= z1$iv$iv) {
                              while (true) {
                                 int $i$a$_visit$superbwarfare_ProjectileClearTerrain$coverage$1$iv = 0;
                                 int $i$a$_coverage$superbwarfare_ClientProjectileTerrainImpacts$read$local$1 = 0;
                                 LevelChunk chunk$iv = INSTANCE.column(level, x$iv$iv, z$iv$iv);
                                 ProjectileClearTerrain.Coverage var44;
                                 if (chunk$iv == null) {
                                    var44 = ProjectileClearTerrain.Coverage.NO_RESIDENT_COLUMN;
                                 } else {
                                    int bottom$iv = Math.max(y0$iv$iv, ((Level)level).getMinSection());
                                    int top$iv = Math.min(y1$iv$iv, ((Level)level).getMaxSection() - 1);
                                    $i$a$_coverage$superbwarfare_ClientProjectileTerrainImpacts$read$local$1 = bottom$iv;
                                    if (bottom$iv <= top$iv) {
                                       while (true) {
                                          if (!chunk$iv.getSection(
                                                $i$a$_coverage$superbwarfare_ClientProjectileTerrainImpacts$read$local$1 - ((Level)level).getMinSection()
                                             )
                                             .hasOnlyAir()) {
                                             var43 = ProjectileClearTerrain.Coverage.UNKNOWN;
                                             break label121;
                                          }

                                          if ($i$a$_coverage$superbwarfare_ClientProjectileTerrainImpacts$read$local$1 == top$iv) {
                                             break;
                                          }

                                          $i$a$_coverage$superbwarfare_ClientProjectileTerrainImpacts$read$local$1++;
                                       }
                                    }

                                    var44 = ProjectileClearTerrain.Coverage.ONLY_AIR;
                                 }

                                 switch (var44) {
                                    case UNKNOWN:
                                       var43 = ProjectileClearTerrain.Coverage.UNKNOWN;
                                       break label121;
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

                     var43 = coverage$iv$iv;
                  } else {
                     var43 = ProjectileClearTerrain.Coverage.UNKNOWN;
                  }
               } else {
                  var43 = ProjectileClearTerrain.Coverage.UNKNOWN;
               }

               if (var43 == ProjectileClearTerrain.Coverage.UNKNOWN) {
                  BlockHitResult var34 = level.clip(context);
                  int $i$a$_takeUnless_ClientProjectileTerrainImpacts$read$local$2 = 0;
                  var45 = var34.getType() != Type.MISS ? var34 : null;
                  break label130;
               }
            }

            var45 = null;
         }

         BlockHitResult local = var45;
         ClientVoxyProjectileTerrain.Result resultx = ClientVoxyProjectileTerrain.trace((Level)level, context, ClientProjectileTerrainImpacts::read$lambda$3);
         if (resultx.getPending()) {
            return new ClientVisualTerrainContacts.Read<>(null, true, 1, null);
         } else {
            var45 = resultx.getHit();
            if (var45 == null) {
               ClientProjectileTerrainImpacts.Contact var47;
               if (local != null) {
                  int $i$a$_let_ClientProjectileTerrainImpacts$read$voxel$1 = 0;
                  var47 = new ClientProjectileTerrainImpacts.Contact(local, null, context);
               } else {
                  var47 = null;
               }

               Object var30 = null;
               byte var31 = 2;
               boolean var32 = false;
               ClientProjectileTerrainImpacts.Contact var33 = var47;
               return new ClientVisualTerrainContacts.Read<>(var33, var32, var31, (DefaultConstructorMarker)var30);
            } else {
               BlockHitResult voxelx = var45;
               if (!context.getVisualOnly()) {
                  BlockHitResult nativeVal = level.clip(context);
                  double nativeDistance = nativeVal.getType() == Type.MISS ? Double.POSITIVE_INFINITY : context.getFrom().distanceToSqr(nativeVal.getLocation());
                  return new ClientVisualTerrainContacts.Read<>(
                     ClientVisualTerrainContacts.Companion.cachedFirst$superbwarfare(context.getFrom().distanceToSqr(voxelx.getLocation()), nativeDistance)
                        ? new ClientProjectileTerrainImpacts.Contact(voxelx, resultx.getState(), context)
                        : null,
                     false,
                     2,
                     null
                  );
               } else {
                  return new ClientVisualTerrainContacts.Read<>(
                     local != null && !(context.getFrom().distanceToSqr(voxelx.getLocation()) < context.getFrom().distanceToSqr(local.getLocation()))
                        ? new ClientProjectileTerrainImpacts.Contact(local, null, context)
                        : new ClientProjectileTerrainImpacts.Contact(voxelx, resultx.getState(), context),
                     false,
                     2,
                     null
                  );
               }
            }
         }
      }
   }

   private final void emit(UUID id, ClientProjectileTerrainImpacts.Contact contact) {
      BlockHitResult hit = contact.getHit();
      ClientProjectileTerrainImpacts.Step step = contact.getStep();
      if (step.getVisualOnly()) {
         ClientProjectileVisuals var33 = ClientProjectileVisuals.INSTANCE;
         Vec3 var35 = hit.getLocation();
         Intrinsics.checkNotNullExpressionValue(var35, "getLocation(...)");
         var33.terrainContact$superbwarfare(id, var35);
      } else if (world != null) {
         ClientLevel level = world;
         if (level == Minecraft.getInstance().level) {
            BlockState var10000 = contact.getState();
            if (var10000 == null) {
               ClientProjectileTerrainImpacts $this$emit_u24lambda_u245 = this;
               int $i$a$_run_ClientProjectileTerrainImpacts$emit$state$1 = 0;
               Mod.LOGGER.error("[SBW PROJECTILE] Missing Voxy impact material at {}; skipping visual terrain impact", hit.getBlockPos());
            } else {
               BlockState state = var10000;
               Entity projectile = step.getProjectile();
               Vec3 var10001 = hit.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
               this.observe(var10001);
               ClientLevel var32 = level;
               UUID var34 = id;
               BlockHitResult var10002 = hit;
               BlockState var10003 = state;
               Vec3 var10004 = step.getTo().subtract(step.getFrom()).normalize();
               Intrinsics.checkNotNullExpressionValue(var10004, "normalize(...)");
               Entity var10005 = projectile;
               ResolvedProjectileProfile var10006 = step.getProfile();
               if (var10006 == null) {
                  if (projectile != null) {
                     Vec3 var18 = var10004;
                     int $i$a$_let_ClientProjectileTerrainImpacts$emit$impact$1 = 0;
                     ResolvedProjectileProfile var20 = ProjectileProfiles.resolve(projectile);
                     var32 = level;
                     var34 = id;
                     var10002 = hit;
                     var10003 = state;
                     var10004 = var18;
                     var10005 = projectile;
                     var10006 = var20;
                  } else {
                     var10006 = null;
                  }
               }

               ProjectileTerrainPayload var10007 = step.getPayload();
               if (var10007 == null) {
                  if (projectile != null) {
                     ResolvedProjectileProfile var31 = var10006;
                     Entity var19 = var10005;
                     Vec3 var30 = var10004;
                     BlockState var17 = var10003;
                     BlockHitResult var16 = var10002;
                     UUID var15 = var34;
                     ClientLevel var14 = var32;
                     int $i$a$_let_ClientProjectileTerrainImpacts$emit$impact$2 = 0;
                     ProjectileTerrainPayload var21 = ProjectileTerrainPayload.Companion.from(projectile);
                     var32 = var14;
                     var34 = var15;
                     var10002 = var16;
                     var10003 = var17;
                     var10004 = var30;
                     var10005 = var19;
                     var10006 = var31;
                     var10007 = var21;
                  } else {
                     var10007 = null;
                  }

                  if (var10007 == null) {
                     var10007 = ProjectileTerrainPayload.EMPTY;
                  }
               }

               ProjectileTerrainPayload var22 = var10007;
               ResolvedProjectileProfile var23 = var10006;
               Entity var24 = var10005;
               Vec3 var25 = var10004;
               BlockState var26 = var10003;
               BlockHitResult var27 = var10002;
               UUID var28 = var34;
               ClientLevel var29 = var32;
               ClientTerrainImpact impact = new ClientTerrainImpact(var29, var28, var27, var26, var25, var24, var23, var22);
               if (impactPresenter != null ? !impactPresenter.test(impact) : true) {
                  BlastEffects.INSTANCE.onTerrainImpact$superbwarfare(impact);
               }
            }
         }
      }
   }

   private final void attach(ClientLevel level) {
      if (world != level) {
         this.reset();
         world = level;
      }
   }

   @JvmStatic
   public static final boolean available(@NotNull ClientLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      INSTANCE.attach(level);
      return ClientVoxyProjectileTerrain.available((Level)level);
   }

   @JvmStatic
   public static final boolean hidden(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return ClientVisualTerrainContacts.ended$default(contacts, id, 0L, 2, null);
   }

   @JvmStatic
   public static final boolean ended(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return contacts.ended(id, (world != null ? world.getGameTime() : 0L) + 200);
   }

   public final boolean hasTerminal$superbwarfare(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity.level() == world) {
         ClientVisualTerrainContacts var10000 = contacts;
         UUID var10001 = entity.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         if (var10000.hasTerminal(var10001)) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean hidden(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity.level() == world && entity instanceof FarProjectileAccess) {
         UUID var10000 = entity.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         if (hidden(var10000)) {
            return true;
         }
      }

      return false;
   }

   @JvmStatic
   public static final boolean ended(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity.level() == world && entity instanceof FarProjectileAccess) {
         UUID var10000 = entity.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
         if (ended(var10000)) {
            return true;
         }
      }

      return false;
   }

   public final void confirmedNative$superbwarfare(@NotNull ClientLevel level, @NotNull Entity entity, int step) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.isRemoved() && entity instanceof FarProjectileAccess) {
         this.attach(level);
         UUID id = entity.getUUID();
         ClientVisualTerrainContacts var10000 = contacts;
         Intrinsics.checkNotNull(id);
         if (var10000.hasPending(id) || ClientVoxyProjectileTerrain.available((Level)level)) {
            contacts.confirmedNative(id, level.getGameTime() + RangesKt.coerceAtLeast((long)step - entity.tickCount, 0L) + 200L);
         }
      }
   }

   @JvmStatic
   public static final boolean extendedFlight(@NotNull UUID id, boolean alreadyExtended) {
      Intrinsics.checkNotNullParameter(id, "id");
      if (world == null) {
         return false;
      } else {
         ClientLevel level = world;
         Integer var10000 = tracking.get(id);
         if (var10000 != null) {
            int p0 = var10000.intValue();
            int $i$a$_let_ClientProjectileTerrainImpacts$extendedFlight$entity$1 = 0;
            Entity var7 = level.getEntity(p0);
            if (var7 != null) {
               Entity entity = var7;
               if (!entity.isRemoved() && Intrinsics.areEqual(entity.getUUID(), id)) {
                  if ((entity instanceof FarProjectileAccess ? (FarProjectileAccess)entity : null) != null
                     ? (entity instanceof FarProjectileAccess ? (FarProjectileAccess)entity : null).farProjectileUsesBulletTtl()
                     : false) {
                     return false;
                  }

                  ChunkPos chunk = entity.chunkPosition();
                  return alreadyExtended || level.getChunkSource().getChunkNow(chunk.x, chunk.z) == null;
               }

               return false;
            }
         }

         return false;
      }
   }

   @SubscribeEvent
   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Level var4 = event.getLevel();
      ClientLevel var10000 = var4 instanceof ClientLevel ? (ClientLevel)var4 : null;
      if ((var4 instanceof ClientLevel ? (ClientLevel)var4 : null) != null) {
         ClientLevel level = var10000;
         Entity entity = event.getEntity();
         if (entity instanceof Projectile && entity instanceof FarProjectileAccess) {
            this.attach(level);
            tracking.put(entity.getUUID(), entity.getId());
         }
      }
   }

   @SubscribeEvent
   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity entity = event.getEntity();
      if (event.getLevel() == world && entity instanceof FarProjectileAccess) {
         tracking.remove(entity.getUUID(), entity.getId());
      }
   }

   @JvmStatic
   public static final void moved(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!(entity instanceof FastThrowableProjectile) || !MunitionFlightClient.playing((FastThrowableProjectile)entity)) {
         presented(entity);
      }
   }

   @JvmStatic
   public static final void presented(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Level to = entity.level();
      ClientLevel var10000 = to instanceof ClientLevel ? (ClientLevel)to : null;
      if ((to instanceof ClientLevel ? (ClientLevel)to : null) != null) {
         ClientLevel level = var10000;
         if (entity instanceof Projectile && entity instanceof FarProjectileAccess && !entity.isRemoved() && available(level)) {
            ClientProjectileTerrainImpacts var5 = INSTANCE;
            Vec3 var10001 = entity.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            var5.observe(var10001);
            if (!(entity instanceof ProjectileEntity) || ((ProjectileEntity)entity).clipsClientVisualTerrain()) {
               Vec3 from = new Vec3(entity.xo, entity.yo, entity.zo);
               Vec3 tox = entity.position();
               if (!(from.distanceToSqr(tox) < 1.0E-12)) {
                  ClientVisualTerrainContacts var6 = contacts;
                  UUID var8 = entity.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var8, "getUUID(...)");
                  if (!ClientVisualTerrainContacts.ended$default(var6, var8, 0L, 2, null)) {
                     UUID var7 = entity.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var7, "getUUID(...)");
                     if (FlightRoundVisuals.ownsClientPresentation(var7)) {
                        return;
                     }

                     UUID var9 = entity.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var9, "getUUID(...)");
                     Intrinsics.checkNotNull(tox);
                     sweep(level, var9, from, tox, ((FarProjectileAccess)entity).farProjectileLifetimeTicks(), entity);
                     return;
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void sweep(@NotNull ClientLevel level, @NotNull UUID id, @NotNull Vec3 from, @NotNull Vec3 to, int lifetime, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      INSTANCE.sweep(level, id, lifetime, new ClientProjectileTerrainImpacts.Step(from, to, entity, false, false, null, null, 120, null));
   }

   @JvmStatic
   public static final void sweepReplay(
      @NotNull ClientLevel level,
      @NotNull UUID id,
      @NotNull Vec3 from,
      @NotNull Vec3 to,
      int lifetime,
      @NotNull ResolvedProjectileProfile profile,
      @NotNull ProjectileTerrainPayload payload
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(payload, "payload");
      INSTANCE.sweep(level, id, lifetime, new ClientProjectileTerrainImpacts.Step(from, to, null, false, false, profile, payload, 24, null));
   }

   private final void sweep(ClientLevel level, UUID id, int lifetime, ClientProjectileTerrainImpacts.Step context) {
      if (!(context.getFrom().distanceToSqr(context.getTo()) < 1.0E-12) && !contacts.hasTerminal(id)) {
         if (context.getProjectile() == null) {
            Vec3 var10001 = context.getTo();
            Intrinsics.checkNotNullExpressionValue(var10001, "getTo(...)");
            this.observe(var10001);
         }

         contacts.step(id, context, level.getGameTime() + RangesKt.coerceIn(lifetime, 1, 12000) + 200L);
         if (!contacts.hasTerminal(id)) {
            ClientVoxyProjectileTerrain var10000 = ClientVoxyProjectileTerrain.INSTANCE;
            Level var5 = (Level)level;
            Vec3 var10002 = context.getFrom();
            Intrinsics.checkNotNullExpressionValue(var10002, "getFrom(...)");
            Vec3 var10003 = context.getTo();
            Intrinsics.checkNotNullExpressionValue(var10003, "getTo(...)");
            var10000.prefetch$superbwarfare(var5, var10002, var10003, ClientProjectileTerrainImpacts::sweep$lambda$8);
         }
      }
   }

   public final void visualStep$superbwarfare(@NotNull ClientLevel level, @NotNull UUID id, @NotNull Vec3 from, @NotNull Vec3 to, int ticks, boolean fast) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      if (!ProjectileClearTerrain.INSTANCE.outsideTerrainHeight$superbwarfare(from, to, level.getMinBuildHeight(), level.getMaxBuildHeight())) {
         this.attach(level);
         contacts.step(id, new ClientProjectileTerrainImpacts.Step(from, to, null, true, !fast, null, null, 96, null), level.getGameTime() + ticks + 200L);
      }
   }

   public final void visualEnded$superbwarfare(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      if (contacts.hasPending(id)) {
         contacts.confirmedNative(id, (world != null ? world.getGameTime() : 0L) + 200);
      }
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (world != null) {
            ClientLevel it = world;
            int $i$a$_let_ClientProjectileTerrainImpacts$tick$1 = 0;
            contacts.tick(it.getGameTime());
            distanceIndex = (distanceIndex + 1) % recentDistances.length;
            double prior = recentDistances[distanceIndex];
            recentDistances[distanceIndex] = 0.0;
            if (prior > 0.0) {
               Double var10000 = ArraysKt.maxOrNull(recentDistances);
               double highest = var10000 != null ? var10000 : 0.0;
               renderRadius = highest == 0.0 ? 0 : (int)Math.ceil(Math.sqrt(highest)) + 32;
            }
         }
      }
   }

   @SubscribeEvent
   public final void unloaded(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel() == world) {
         this.reset();
         world = null;
      }
   }

   private static final boolean read$lambda$3(ClientProjectileTerrainImpacts.Step $context, ClientLevel $level, int x, int z) {
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($level, "$level");
      return $context.getVisualOnly() ? INSTANCE.column($level, x, z) != null : $level.getChunkSource().getChunkNow(x, z) != null;
   }

   private static final boolean sweep$lambda$8(ClientLevel $level, int x, int z) {
      Intrinsics.checkNotNullParameter($level, "$level");
      return INSTANCE.column($level, x, z) != null;
   }

      private static final class Contact {
      @NotNull
      private final BlockHitResult hit;
      @Nullable
      private final BlockState state;
      @NotNull
      private final ClientProjectileTerrainImpacts.Step step;

      public Contact(@NotNull BlockHitResult hit, @Nullable BlockState state, @NotNull ClientProjectileTerrainImpacts.Step step) {
         Intrinsics.checkNotNullParameter(hit, "hit");
         Intrinsics.checkNotNullParameter(step, "step");
         super();
         this.hit = hit;
         this.state = state;
         this.step = step;
      }

      @NotNull
      public final BlockHitResult getHit() {
         return this.hit;
      }

      @Nullable
      public final BlockState getState() {
         return this.state;
      }

      @NotNull
      public final ClientProjectileTerrainImpacts.Step getStep() {
         return this.step;
      }
   }

      private static final class Step extends ClipContext {
      @Nullable
      private final Entity projectile;
      private final boolean visualOnly;
      private final boolean nativeBullet;
      @Nullable
      private final ResolvedProjectileProfile profile;
      @Nullable
      private final ProjectileTerrainPayload payload;

      public Step(
         @NotNull Vec3 from,
         @NotNull Vec3 to,
         @Nullable Entity projectile,
         boolean visualOnly,
         boolean nativeBullet,
         @Nullable ResolvedProjectileProfile profile,
         @Nullable ProjectileTerrainPayload payload
      ) {
         Intrinsics.checkNotNullParameter(from, "from");
         Intrinsics.checkNotNullParameter(to, "to");
         super(from, to, Block.COLLIDER, Fluid.NONE, projectile);
         this.projectile = projectile;
         this.visualOnly = visualOnly;
         this.nativeBullet = nativeBullet;
         this.profile = profile;
         this.payload = payload;
      }

      // $VF: synthetic method
      public Step(
         Vec3 var1,
         Vec3 var2,
         Entity var3,
         boolean var4,
         boolean var5,
         ResolvedProjectileProfile var6,
         ProjectileTerrainPayload var7,
         int var8,
         DefaultConstructorMarker var9
      ) {
         if ((var8 & 8) != 0) {
            var4 = false;
         }

         if ((var8 & 16) != 0) {
            var5 = false;
         }

         if ((var8 & 32) != 0) {
            var6 = null;
         }

         if ((var8 & 64) != 0) {
            var7 = null;
         }

         this(var1, var2, var3, var4, var5, var6, var7);
      }

      @Nullable
      public final Entity getProjectile() {
         return this.projectile;
      }

      public final boolean getVisualOnly() {
         return this.visualOnly;
      }

      public final boolean getNativeBullet() {
         return this.nativeBullet;
      }

      @Nullable
      public final ResolvedProjectileProfile getProfile() {
         return this.profile;
      }

      @Nullable
      public final ProjectileTerrainPayload getPayload() {
         return this.payload;
      }

      @NotNull
      public VoxelShape getBlockShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
         Intrinsics.checkNotNullParameter(state, "state");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(pos, "pos");
         VoxelShape var10000;
         if (this.nativeBullet && ProjectileEntity.Companion.isNominalBlockIgnored(state)) {
            var10000 = Shapes.empty();
            Intrinsics.checkNotNullExpressionValue(var10000, "empty(...)");
         } else {
            var10000 = super.getBlockShape(state, level, pos);
            Intrinsics.checkNotNullExpressionValue(var10000, "getBlockShape(...)");
         }

         return var10000;
      }

      @Nullable
      public final ClientProjectileTerrainImpacts.Step join(@NotNull ClientProjectileTerrainImpacts.Step next) {
         Intrinsics.checkNotNullParameter(next, "next");
         if (this.nativeBullet == next.nativeBullet
            && this.visualOnly == next.visualOnly
            && this.projectile == next.projectile
            && this.profile == next.profile
            && Intrinsics.areEqual(this.payload, next.payload)
            && Intrinsics.areEqual(this.getTo(), next.getFrom())) {
            ClientVisualTerrainContacts.Companion var10000 = ClientVisualTerrainContacts.Companion;
            Vec3 var10001 = this.getFrom();
            Intrinsics.checkNotNullExpressionValue(var10001, "getFrom(...)");
            Vec3 var10002 = this.getTo();
            Intrinsics.checkNotNullExpressionValue(var10002, "getTo(...)");
            Vec3 var10003 = next.getTo();
            Intrinsics.checkNotNullExpressionValue(var10003, "getTo(...)");
            if (var10000.straightContinuation$superbwarfare(var10001, var10002, var10003)) {
               var10002 = this.getFrom();
               Intrinsics.checkNotNullExpressionValue(var10002, "getFrom(...)");
               var10003 = next.getTo();
               Intrinsics.checkNotNullExpressionValue(var10003, "getTo(...)");
               return new ClientProjectileTerrainImpacts.Step(
                  var10002, var10003, this.projectile, this.visualOnly, this.nativeBullet, this.profile, this.payload
               );
            }
         }

         return null;
      }
   }
}
