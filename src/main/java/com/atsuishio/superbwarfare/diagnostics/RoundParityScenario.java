package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.RoundManager;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.config.server.ProjectileConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.mixins.EntityRandomAccessor;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.collections.SetsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class RoundParityScenario {
   @NotNull
   public static final RoundParityScenario INSTANCE = new RoundParityScenario();
   @NotNull
   private static final List<String> SHOOTERS;
   @NotNull
   private static final List<String> TARGETS;
   @NotNull
   private static final Set<String> GUN_ROUNDS;
   private static final int SETTLE = 40;
   private static final int TAIL = 200;
   private static final long SEED = 5978641L;
   @Nullable
   private static RoundParityScenario.Run run;
   private static int spawned;

   private RoundParityScenario() {
   }

   @SubscribeEvent
   public static void __sub_commands_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.commands(event);
   }

   public final void commands(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.allowsDebugTools() && Intrinsics.areEqual(System.getProperty("sbw.lagbot"), "true")) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("sbw_round_parity").requires(RoundParityScenario::commands$lambda$0))
                  .then(
                     Commands.argument("label", (ArgumentType)StringArgumentType.word())
                        .then(
                           ((RequiredArgumentBuilder)Commands.argument("mode", (ArgumentType)StringArgumentType.word())
                                 .executes(RoundParityScenario::commands$lambda$1))
                              .then(
                                 Commands.argument("fire", (ArgumentType)IntegerArgumentType.integer(1, 2000)).executes(RoundParityScenario::commands$lambda$2)
                              )
                        )
                  )
            );
      }
   }

   private final int start(CommandSourceStack source, String label, String mode, int fire) {
      if (run != null) {
         source.sendFailure((Component)Component.literal("PARITY already running"));
         return 0;
      } else {
         ServerLevel level = source.getLevel();
         boolean detached = Intrinsics.areEqual(mode, "on");
         ProjectileConfig.DETACHED_GUN_ROUNDS.set(detached);
         GameRules rules = level.getGameRules();
         ((BooleanValue)rules.getRule(GameRules.RULE_DOMOBSPAWNING)).set(false, level.getServer());
         ((BooleanValue)rules.getRule(GameRules.RULE_DAYLIGHT)).set(false, level.getServer());
         ((BooleanValue)rules.getRule(GameRules.RULE_WEATHER_CYCLE)).set(false, level.getServer());
         ((IntegerValue)rules.getRule(GameRules.RULE_RANDOMTICKING)).set(0, level.getServer());
         BlockPos origin = BlockPos.containing((Position)source.getPosition());
         spawned = 0;
         Intrinsics.checkNotNull(level);
         Intrinsics.checkNotNull(origin);
         RoundParityScenario.Run r = new RoundParityScenario.Run(level, label, detached, fire, origin);
         int cx = origin.getX() - 72 >> 4;
         int i = origin.getX() + 72 >> 4;
         if (cx <= i) {
            while (true) {
               int cz = origin.getZ() - 16 >> 4;
               int index$iv = origin.getZ() + 224 >> 4;
               if (cz <= index$iv) {
                  while (true) {
                     level.setChunkForced(cx, cz, true);
                     if (cz == index$iv) {
                        break;
                     }

                     cz++;
                  }
               }

               if (cx == i) {
                  break;
               }

               cx++;
            }
         }

         BlockState bedrock = Blocks.BEDROCK.defaultBlockState();

         for (int x = -64; x < 65; x++) {
            for (int z = -8; z < 205; z++) {
               level.setBlock(origin.offset(x, -1, z), bedrock, 2);
            }
         }

         for (int x = -64; x < 65; x++) {
            for (int y = 0; y < 49; y++) {
               level.setBlock(origin.offset(x, y, 205), bedrock, 2);
            }
         }

         Iterable $this$forEachIndexed$iv = SHOOTERS;
         int $i$f$forEachIndexed = 0;
         int index$ivx = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var16 = index$ivx++;
            if (var16 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String id = (String)item$iv;
            int $i$a$_forEachIndexed_RoundParityScenario$start$1 = 0;
            Entity entity = INSTANCE.spawn(level, id, new Vec3(origin.getX() + (var16 - 2) * 9.0, origin.getY(), origin.getZ()));
            VehicleEntity var42 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
            if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null) {
               VehicleEntity vehicle = var42;
               vehicle.setInvulnerable(true);
               r.getShooters().add(vehicle);
               INSTANCE.slot(r, vehicle, "S" + var16);
            }
         }

         Iterable $this$forEachIndexed$ivx = TARGETS;
         $i$f$forEachIndexed = 0;
         index$ivx = 0;

         for (Object item$iv : $this$forEachIndexed$ivx) {
            int var38 = index$ivx++;
            if (var38 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String var39 = (String)item$iv;
            int $i$a$_forEachIndexed_RoundParityScenario$start$2 = 0;
            Entity var44 = INSTANCE.spawn(
               level, var39, new Vec3(origin.getX() + (var38 % 3 - 1) * 12.0, origin.getY(), origin.getZ() + 60.0 + var38 / 3 * 70.0)
            );
            if (var44 != null) {
               Entity entity = var44;
               r.getTargets().add(entity);
               INSTANCE.slot(r, entity, "T" + var38);
            }
         }

         for (int ix = 0; ix < 3; ix++) {
            IronGolem var45 = (IronGolem)EntityType.IRON_GOLEM.create((Level)level);
            if (var45 != null) {
               IronGolem golem = var45;
               golem.moveTo(origin.getX() + (ix - 1) * 6.0, origin.getY(), origin.getZ() + 100.0, 0.0F, 0.0F);
               golem.setNoAi(true);
               golem.setPersistenceRequired();
               index$ivx = spawned++;
               golem.setUUID(new UUID(5978642L, index$ivx));
               if (level.addFreshEntity((Entity)golem)) {
                  r.getTargets().add(golem);
                  this.slot(r, (Entity)golem, "L" + ix);
               }
            }
         }

         run = r;
         this.observe(r);
         source.sendSuccess(() -> RoundParityScenario.start$lambda$5(label, r), true);
         return 1;
      }
   }

   private final Entity spawn(ServerLevel level, String id, Vec3 at) {
      EntityType var10000 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
      if (var10000 != null) {
         Entity var6 = var10000.create((Level)level);
         if (var6 != null) {
            Entity entity = var6;
            entity.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            int var5 = spawned++;
            entity.setUUID(new UUID(5978642L, var5));
            return level.addFreshEntity(entity) ? entity : null;
         }
      }

      return null;
   }

   private final void slot(RoundParityScenario.Run r, Entity entity, String name) {
      r.getSlots().put(entity, name);
      r.getOrdered().add(entity);
   }

   private final String name(RoundParityScenario.Run r, Entity entity) {
      String var10000;
      if (entity == null) {
         var10000 = "-";
      } else if (r.getSlots().containsKey(entity)) {
         Object var3 = r.getSlots().get(entity);
         Intrinsics.checkNotNull(var3);
         var10000 = (String)var3;
      } else {
         var10000 = r.getShots().containsKey(entity) ? "#" + r.getShots().get(entity) : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
      }

      return var10000;
   }

   private final void log(RoundParityScenario.Run r, String line) {
      r.getLines().add(r.getAge() + " " + line);
   }

   private final void observe(RoundParityScenario.Run r) {
      VehicleHitObserver.setListener((_a0, _a1, _a2, _a3) -> RoundParityScenario.observe$lambda$6(r, _a0, _a1, _a2, _a3));
      ProjectileHitDiagnostics.listener = (_a0, _a1, _a2, _a3) -> RoundParityScenario.observe$lambda$7(r, _a0, _a1, _a2, _a3);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_joined_2(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (run != null) {
         RoundParityScenario.Run r = run;
         Entity entity = event.getEntity();
         if (event.getLevel() == r.getLevel() && !event.isCanceled() && (entity instanceof ProjectileEntity || entity instanceof SmallCannonShellEntity)) {
            int var5 = r.getShotCount();
            r.setShotCount(var5 + 1);
            Integer var6 = var5;
            r.getShots().put(entity, var6);
            r.getRounds().add(entity);
            this.seed(entity, 185337871L + var5);
            entity.setUUID(new UUID(5978641L, var5));
            if (r.getCapturing()) {
               this.aim(r, entity, var5);
            }

            this.log(
               r,
               "spawn #" + var5 + " " + ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()) + " at=" + entity.position() + " v=" + entity.getDeltaMovement()
            );
         }
      }
   }

   private final void aim(RoundParityScenario.Run r, Entity round, int shot) {
      Iterable $this$filter$iv = r.getTargets();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         Entity it = (Entity)element$iv$iv;
         int $i$a$_filter_RoundParityScenario$aim$alive$1 = 0;
         if (!it.isRemoved()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List alive = (List)destination$iv$iv;
      if (!alive.isEmpty()) {
         Entity target = (Entity)alive.get(shot % alive.size());
         $i$f$filter = shot / alive.size() % 9;
         AABB box = target.getBoundingBox();
         Vec3 aim = box.getCenter().add(($i$f$filter % 3 - 1) * 0.4 * box.getXsize(), ($i$f$filter / 3 - 1) * 0.4 * box.getYsize(), 0.0);
         if (shot % 7 == 6) {
            aim = aim.add(0.0, 3.0, 0.0);
         }

         double speed = r.getSpeed() > 0.0 ? r.getSpeed() : RangesKt.coerceAtLeast(round.getDeltaMovement().length(), 1.0);
         double gravity = round instanceof ProjectileEntity
            ? ((ProjectileEntity)round).gravityPerTick()
            : (round instanceof FastThrowableProjectile ? ((FastThrowableProjectile)round).getGravity() : 0.0);
         double flight = aim.distanceTo(round.position()) / speed;
         aim = aim.add(0.0, 0.5 * gravity * flight * flight, 0.0);
         Vec3 velocity = aim.subtract(round.position()).normalize().scale(speed);
         round.setDeltaMovement(velocity);
         round.setYRot((float)(-Mth.atan2(velocity.x, velocity.z) * (180.0 / Math.PI)));
         round.setXRot((float)(-Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180.0 / Math.PI)));
         round.yRotO = round.getYRot();
         round.xRotO = round.getXRot();
      }
   }

   @SubscribeEvent
   public static void __sub_damaged_3(@NotNull LivingDamageEvent event) {
      INSTANCE.damaged(event);
   }

   public final void damaged(@NotNull LivingDamageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (run != null) {
         RoundParityScenario.Run r = run;
         if (r.getSlots().containsKey(event.getEntity())) {
            Entity direct = event.getSource().getDirectEntity();
            this.log(
               r,
               "lhit "
                  + this.name(r, (Entity)event.getEntity())
                  + " by "
                  + this.name(r, direct)
                  + " src="
                  + event.getSource().getMsgId()
                  + " amount="
                  + event.getAmount()
                  + " hp="
                  + event.getEntity().getHealth()
                  + " at="
                  + (direct != null ? direct.position() : null)
            );
         }
      }
   }

   @SubscribeEvent
   public static void __sub_died_4(@NotNull LivingDeathEvent event) {
      INSTANCE.died(event);
   }

   public final void died(@NotNull LivingDeathEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (run != null) {
         RoundParityScenario.Run r = run;
         if (r.getSlots().containsKey(event.getEntity())) {
            this.log(r, "death " + this.name(r, (Entity)event.getEntity()) + " by " + this.name(r, event.getSource().getDirectEntity()));
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_5(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (run != null) {
         RoundParityScenario.Run r = run;
         if (event.phase == Phase.START) {
            this.reseed(r);
            if (r.getAge() >= 40 && r.getAge() < 40 + r.getFireTicks()) {
               this.fire(r);
            }
         } else {
            Iterator var10000 = r.getRounds().iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            Iterator var3 = var10000;

            while (var3.hasNext()) {
               var10000 = (Iterator)var3.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               Entity round = (Entity)var10000;
               Integer var22 = r.getShots().get(round);
               if (var22 != null) {
                  int $i$f$count = var22;
                  if (round.isRemoved() && r.getEnded().add($i$f$count)) {
                     this.log(
                        r,
                        "end #"
                           + $i$f$count
                           + " reason="
                           + round.removalReason
                           + " at="
                           + round.position()
                           + " v="
                           + round.getDeltaMovement()
                           + " age="
                           + round.tickCount
                     );
                  }
               }
            }

            var10000 = r.getOrdered().iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            var3 = var10000;

            while (var3.hasNext()) {
               var10000 = (Iterator)var3.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               Entity entity = (Entity)var10000;
               VehicleEntity var25 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
               float var26;
               if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null) {
                  var26 = var25.getHealth();
               } else {
                  LivingEntity var27 = entity instanceof LivingEntity ? (LivingEntity)entity : null;
                  if ((entity instanceof LivingEntity ? (LivingEntity)entity : null) == null) {
                     continue;
                  }

                  var26 = var27.getHealth();
               }

               float hp = var26;
               if (!Intrinsics.areEqual(r.getHealth().put(entity, hp), hp)) {
                  this.log(r, "hp " + this.name(r, entity) + " " + hp);
               }
            }

            if (r.getAge() % 20 == 0) {
               var10000 = r.getOrdered().iterator();
               Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
               var3 = var10000;

               while (var3.hasNext()) {
                  var10000 = (Iterator)var3.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  Entity entityx = (Entity)var10000;
                  this.log(
                     r,
                     "state "
                        + this.name(r, entityx)
                        + " removed="
                        + entityx.isRemoved()
                        + " at="
                        + entityx.position()
                        + " hp="
                        + (
                           (entityx instanceof VehicleEntity ? (VehicleEntity)entityx : null) != null
                              ? (entityx instanceof VehicleEntity ? (VehicleEntity)entityx : null).getHealth()
                              : (
                                 (entityx instanceof LivingEntity ? (LivingEntity)entityx : null) != null
                                    ? (entityx instanceof LivingEntity ? (LivingEntity)entityx : null).getHealth()
                                    : null
                              )
                        )
                  );
               }
            }

            r.setPeakDetached(Math.max(r.getPeakDetached(), RoundManager.count(r.getLevel())));
            int var15 = r.getPeakStored();
            var var18 = r.getRounds();
            int $i$f$count = 0;
            int var30;
            if (var18 instanceof Collection && var18.isEmpty()) {
               var30 = 0;
            } else {
               int count$iv = 0;

               for (Object element$iv : var18) {
                  Entity it = (Entity)element$iv;
                  int $i$a$_count_RoundParityScenario$tick$1 = 0;
                  if (!it.isRemoved() && r.getLevel().getEntities().get(it.getId()) == it) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var30 = count$iv;
            }

            int var12 = var30;
            r.setPeakStored(Math.max(var15, var12));
            r.setAge(r.getAge() + 1);
            if (r.getAge() > 40 + r.getFireTicks() + 200) {
               this.finish(r);
            }
         }
      }
   }

   private final void seed(Entity entity, long seed) {
      Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.EntityRandomAccessor");
      ((EntityRandomAccessor)entity).sbw$random().setSeed(seed);
   }

   private final void reseed(RoundParityScenario.Run r) {
      Object var24 = null;
      long tick = r.getAge();
      r.getLevel().random.setSeed(5978658935923L + tick);
      Iterator var4 = r.getOrdered().iterator();
      int $this$reseed_u24lambda_u2411 = 0;

      while (var4.hasNext()) {
         int i = $this$reseed_u24lambda_u2411++;
         Entity entity = (Entity)var4.next();
         if (!entity.isRemoved()) {
            this.seed(entity, 5978641L + i * 7919L + tick);
         }
      }

      RoundParityScenario var23 = this;

      try {
         RoundParityScenario $this$reseed_u24lambda_u2411x = var23;
         int $i$a$_runCatching_RoundParityScenario$reseed$1 = 0;
         Math.random();
         Field field = Class.forName("java.lang.Math$RandomNumberGeneratorHolder").getDeclaredField("randomNumberGenerator");
         Field unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
         int $i$a$_also_RoundParityScenario$reseed$1$unsafeField$1 = 0;
         unsafe.setAccessible(true);
         Object unsafex = unsafe.get(null);
         Class type = unsafex.getClass();
         Class[] var12 = new Class[]{Field.class};
         Method var10000 = type.getMethod("staticFieldBase", var12);
         Object[] var32 = new Object[]{field};
         Object base = var10000.invoke(unsafex, var32);
         Class[] seedField = new Class[]{Field.class};
         Method _staticFieldOffset = type.getMethod("staticFieldOffset", seedField);
         Object[] var33 = new Object[]{field};
         Object _offsetObj = _staticFieldOffset.invoke(unsafex, var33);
         Intrinsics.checkNotNull(_offsetObj, "null cannot be cast to non-null type kotlin.Long");
         long offset = ((Long)_offsetObj).longValue();
         Class[] var16 = new Class[]{Object.class, long.class};
         Method _getObjectM = type.getMethod("getObject", var16);
         Object[] var35 = new Object[]{base, offset};
         Object _randomObj = _getObjectM.invoke(unsafex, var35);
         Intrinsics.checkNotNull(_randomObj, "null cannot be cast to non-null type java.util.Random");
         Random random = (Random)_randomObj;
         random.setSeed(101636897L + tick);
         Field seedFieldx = Thread.class.getDeclaredField("threadLocalRandomSeed");
         Class[] var18 = new Class[]{Field.class};
         Method _objectFieldOffset = type.getMethod("objectFieldOffset", var18);
         Object[] var36 = new Object[]{seedFieldx};
         Object _seedOffsetObj = _objectFieldOffset.invoke(unsafex, var36);
         Intrinsics.checkNotNull(_seedOffsetObj, "null cannot be cast to non-null type kotlin.Long");
         long seedOffset = ((Long)_seedOffsetObj).longValue();
         Class[] var21 = new Class[]{Object.class, long.class, long.class};
         Method _putLongM = type.getMethod("putLong", var21);
         Object[] var37 = new Object[]{Thread.currentThread(), seedOffset, 77722333L + tick};
         var24 = ((Object)(_putLongM.invoke(unsafex, var37)));
      } catch (Throwable var22) {
         var24 = ((Object)(ResultKt.createFailure(var22)));
      }

      Throwable var45 = ((var24) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(var24)).exception : null);
      if (var45 != null) {
         Throwable var26 = var45;
         int $i$a$_onFailure_RoundParityScenario$reseed$2 = 0;
         if (r.getAge() == 0) {
            INSTANCE.log(r, "math_random_reseed_failed " + var26);
         }
      }
   }

   private final void fire(RoundParityScenario.Run r) {
      r.setCapturing(true);

      try {
         Iterator var2 = r.getShooters().iterator();
         int var3 = 0;

         while (var2.hasNext()) {
            int s = var3++;
            VehicleEntity vehicle = (VehicleEntity)var2.next();
            if (!vehicle.isRemoved()) {
               for (Entry var7 : (java.util.Set<Entry>)(java.util.Set)vehicle.getGunDataMap().entrySet()) {
                  String name = (String)var7.getKey();
                  GunData data = (GunData)var7.getValue();
                  if (GUN_ROUNDS.contains(data.get(GunProp.PROJECTILE).getItemId())) {
                     vehicle.modifyGunData(name, RoundParityScenario::fire$lambda$13);
                     Object var10001 = data.get(GunProp.VELOCITY);
                     Intrinsics.checkNotNull(var10001, "null cannot be cast to non-null type kotlin.Number");
                     r.setSpeed(((Number)var10001).doubleValue());
                     String key = s + "/" + name;
                     Double var10000 = r.getCredit().get(key);
                     double owed = (var10000 != null ? var10000 : 0.0) + RangesKt.coerceAtLeast(data.get(GunProp.RPM).intValue(), 1) / 1200.0;
                     int fired = 0;

                     while (owed >= 1.0 && fired < 3) {
                        owed--;
                        fired++;
                        ShotResult result = vehicle.vehicleShootResult(null, name, null, null);
                        this.log(r, "fire " + this.name(r, vehicle) + " " + name + " accepted=" + result.isAccepted());
                     }

                     r.getCredit().put(key, RangesKt.coerceAtMost(owed, 3.0));
                  }
               }
            }
         }
      } finally {
         r.setCapturing(false);
      }
   }

   private final void finish(RoundParityScenario.Run r) {
      this.log(r, "finish rounds=" + r.getShotCount() + " ended=" + r.getEnded().size() + " detached_now=" + RoundManager.count(r.getLevel()));
      Iterator var10000 = r.getOrdered().iterator();
      Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
      Iterator text = var10000;

      while (text.hasNext()) {
         var10000 = (Iterator)text.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         Entity entity = (Entity)var10000;
         this.log(
            r,
            "final "
               + this.name(r, entity)
               + " removed="
               + entity.isRemoved()
               + " at="
               + entity.position()
               + " hp="
               + (
                  (entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null
                     ? (entity instanceof VehicleEntity ? (VehicleEntity)entity : null).getHealth()
                     : (
                        (entity instanceof LivingEntity ? (LivingEntity)entity : null) != null
                           ? (entity instanceof LivingEntity ? (LivingEntity)entity : null).getHealth()
                           : null
                     )
               )
         );
      }

      VehicleHitObserver.setListener(null);
      ProjectileHitDiagnostics.listener = null;
      run = null;
      String textx = CollectionsKt.joinToString(r.getLines(), "\n", "", "\n", -1, "...", null);
      File file = new File("parity", r.getLabel() + ".txt");
      file.getParentFile().mkdirs();
      FilesKt.writeText(file, textx, kotlin.text.Charsets.UTF_8);
      MessageDigest var11;
      try {
         var11 = MessageDigest.getInstance("SHA-256");
      } catch (java.security.NoSuchAlgorithmException e) {
         throw new RuntimeException(e);
      }
      byte[] var10001 = textx.getBytes(Charsets.UTF_8);
      Intrinsics.checkNotNullExpressionValue(var10001, "getBytes(...)");
      byte[] var12 = var11.digest(var10001);
      Intrinsics.checkNotNullExpressionValue(var12, "digest(...)");
      String hash = ArraysKt.joinToString(var12, "", "", "", -1, "...", RoundParityScenario::finish$lambda$14);
      java.util.LinkedHashMap<String, Integer> counts = new java.util.LinkedHashMap<>();
      for (Object _lineObj : r.getLines()) {
         String _line = (String)_lineObj;
         String[] _parts = _line.split(" ", -1);
         String _key = 1 < _parts.length ? _parts[1] : "";
         counts.merge(_key, 1, Integer::sum);
      }
      Mod.LOGGER
         .info(
            "PARITY {} mode={} rounds={} peak_detached={} peak_in_level={} counts={} sha256={}",
            r.getLabel(),
            r.getDetached() ? "on" : "off",
            r.getShotCount(),
            r.getPeakDetached(),
            r.getPeakStored(),
            counts,
            hash
         );
   }

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(CommandContext it) {
      RoundParityScenario var10000 = INSTANCE;
      Object var10001 = it.getSource();
      Intrinsics.checkNotNullExpressionValue(var10001, "getSource(...)");
      var10001 = (CommandSourceStack)var10001;
      String var10002 = StringArgumentType.getString(it, "label");
      Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
      String var10003 = StringArgumentType.getString(it, "mode");
      Intrinsics.checkNotNullExpressionValue(var10003, "getString(...)");
      return var10000.start((CommandSourceStack)var10001, var10002, var10003, 100);
   }

   private static final int commands$lambda$2(CommandContext it) {
      RoundParityScenario var10000 = INSTANCE;
      Object var10001 = it.getSource();
      Intrinsics.checkNotNullExpressionValue(var10001, "getSource(...)");
      var10001 = (CommandSourceStack)var10001;
      String var10002 = StringArgumentType.getString(it, "label");
      Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
      String var10003 = StringArgumentType.getString(it, "mode");
      Intrinsics.checkNotNullExpressionValue(var10003, "getString(...)");
      return var10000.start((CommandSourceStack)var10001, var10002, var10003, IntegerArgumentType.getInteger(it, "fire"));
   }

   private static final Component start$lambda$5(String $label, RoundParityScenario.Run $r) {
      Intrinsics.checkNotNullParameter($label, "$label");
      Intrinsics.checkNotNullParameter($r, "$r");
      return (Component)Component.literal("PARITY " + $label + " started, " + $r.getShooters().size() + " shooters, " + $r.getTargets().size() + " targets");
   }

   private static final void observe$lambda$6(RoundParityScenario.Run $r, VehicleEntity vehicle, DamageSource source, float requested, float lost) {
      Intrinsics.checkNotNullParameter($r, "$r");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(source, "source");
      Entity direct = source.getDirectEntity();
      INSTANCE.log(
         $r,
         "vhit "
            + INSTANCE.name($r, vehicle)
            + " by "
            + INSTANCE.name($r, direct)
            + " src="
            + source.getMsgId()
            + " req="
            + requested
            + " lost="
            + lost
            + " hp="
            + vehicle.getHealth()
            + " at="
            + (direct != null ? direct.position() : null)
            + " v="
            + (direct != null ? direct.getDeltaMovement() : null)
      );
   }

   private static final void observe$lambda$7(RoundParityScenario.Run $r, Entity projectile, Entity target, String path, ProjectileCollisionTarget.Hit hit) {
      Intrinsics.checkNotNullParameter($r, "$r");
      if (hit != null) {
         INSTANCE.log(
            $r, "contact " + INSTANCE.name($r, projectile) + " -> " + INSTANCE.name($r, target) + " " + path + " part=" + hit.part() + " point=" + hit.point()
         );
      }
   }

   private static final void fire$lambda$13(GunData it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.ammo.set(Math.max(it.get(GunProp.MAGAZINE).intValue(), 30));
      it.heat.set(0.0);
      it.overHeat.set(false);
   }

   private static final CharSequence finish$lambda$14(byte it) {
      String var1 = "%02x";
      Object[] var2 = new Object[]{it};
      String var10000 = String.format(var1, Arrays.copyOf(var2, var2.length));
      Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      return var10000;
   }

   static {
      String[] var0 = new String[]{
         "berts_vehicle_pack:zsu23_4", "superbwarfare:bmp_2", "superbwarfare:bradley", "superbwarfare:lav_25", "berts_vehicle_pack:zsu23_4"
      };
      SHOOTERS = CollectionsKt.listOf(var0);
      var0 = new String[]{
         "superbwarfare:bmp_2", "superbwarfare:bradley", "berts_vehicle_pack:zsu23_4", "superbwarfare:lav_150", "superbwarfare:lav_25", "superbwarfare:bmp_2"
      };
      TARGETS = CollectionsKt.listOf(var0);
      var0 = new String[]{"superbwarfare:projectile", "superbwarfare:small_cannon_shell"};
      GUN_ROUNDS = SetsKt.setOf(var0);
   }

      private static final class Run {
      @NotNull
      private final ServerLevel level;
      @NotNull
      private final String label;
      private final boolean detached;
      private final int fireTicks;
      @NotNull
      private final BlockPos origin;
      @NotNull
      private final IdentityHashMap<Entity, String> slots;
      @NotNull
      private final ArrayList<Entity> ordered;
      @NotNull
      private final ArrayList<VehicleEntity> shooters;
      @NotNull
      private final ArrayList<Entity> targets;
      @NotNull
      private final HashMap<String, Double> credit;
      @NotNull
      private final IdentityHashMap<Entity, Integer> shots;
      @NotNull
      private final ArrayList<Entity> rounds;
      @NotNull
      private final HashSet<Integer> ended;
      @NotNull
      private final ArrayList<String> lines;
      private int shotCount;
      private int age;
      private boolean capturing;
      private double speed;
      private int peakDetached;
      private int peakStored;
      @NotNull
      private final IdentityHashMap<Entity, Float> health;

      public Run(@NotNull ServerLevel level, @NotNull String label, boolean detached, int fireTicks, @NotNull BlockPos origin) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(origin, "origin");
         this.level = level;
         this.label = label;
         this.detached = detached;
         this.fireTicks = fireTicks;
         this.origin = origin;
         this.slots = new IdentityHashMap<>();
         this.ordered = new ArrayList<>();
         this.shooters = new ArrayList<>();
         this.targets = new ArrayList<>();
         this.credit = new HashMap<>();
         this.shots = new IdentityHashMap<>();
         this.rounds = new ArrayList<>();
         this.ended = new HashSet<>();
         this.lines = new ArrayList<>();
         this.health = new IdentityHashMap<>();
      }

      @NotNull
      public final ServerLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      public final boolean getDetached() {
         return this.detached;
      }

      public final int getFireTicks() {
         return this.fireTicks;
      }

      @NotNull
      public final BlockPos getOrigin() {
         return this.origin;
      }

      @NotNull
      public final IdentityHashMap<Entity, String> getSlots() {
         return this.slots;
      }

      @NotNull
      public final ArrayList<Entity> getOrdered() {
         return this.ordered;
      }

      @NotNull
      public final ArrayList<VehicleEntity> getShooters() {
         return this.shooters;
      }

      @NotNull
      public final ArrayList<Entity> getTargets() {
         return this.targets;
      }

      @NotNull
      public final HashMap<String, Double> getCredit() {
         return this.credit;
      }

      @NotNull
      public final IdentityHashMap<Entity, Integer> getShots() {
         return this.shots;
      }

      @NotNull
      public final ArrayList<Entity> getRounds() {
         return this.rounds;
      }

      @NotNull
      public final HashSet<Integer> getEnded() {
         return this.ended;
      }

      @NotNull
      public final ArrayList<String> getLines() {
         return this.lines;
      }

      public final int getShotCount() {
         return this.shotCount;
      }

      public final void setShotCount(int var1) {
         this.shotCount = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      public final boolean getCapturing() {
         return this.capturing;
      }

      public final void setCapturing(boolean var1) {
         this.capturing = var1;
      }

      public final double getSpeed() {
         return this.speed;
      }

      public final void setSpeed(double var1) {
         this.speed = var1;
      }

      public final int getPeakDetached() {
         return this.peakDetached;
      }

      public final void setPeakDetached(int var1) {
         this.peakDetached = var1;
      }

      public final int getPeakStored() {
         return this.peakStored;
      }

      public final void setPeakStored(int var1) {
         this.peakStored = var1;
      }

      @NotNull
      public final IdentityHashMap<Entity, Float> getHealth() {
         return this.health;
      }
   }
}
