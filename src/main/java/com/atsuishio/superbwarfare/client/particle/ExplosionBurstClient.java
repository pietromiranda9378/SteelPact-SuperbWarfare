package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collection;
import java.util.Iterator;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ExplosionBurstClient {
   @NotNull
   public static final ExplosionBurstClient INSTANCE = new ExplosionBurstClient();

   private ExplosionBurstClient() {
   }

   @JvmStatic
   public static final void spawn(@NotNull ExplosionBurstMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         ClientLevel level = var10000;
         Vec3 position = message.getPosition();
         if (message.getRecipe() == ExplosionBurstMessage.Recipe.AIR_MISSILE || message.getRecipe() == ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP) {
            AircraftCombatParticles.INSTANCE.burst(message);
         } else if (message.getRecipe() != ExplosionBurstMessage.Recipe.FAR_VEHICLE) {
            if (message.getUnderwater()) {
               INSTANCE.spawnHeavyUnderwaterBurst(level, position);
            }

            Random phaseRandom = new Random(message.getSeed());
            switch (message.getRecipe()) {
               case LARGE:
                  INSTANCE.spawnLarge(level, position, phaseRandom);
                  break;
               case HUGE:
                  INSTANCE.spawnHuge(level, position, phaseRandom);
                  break;
               case GIANT:
                  INSTANCE.spawnGiant(level, position, phaseRandom);
               case FAR_VEHICLE:
               case AIR_MISSILE:
               case AIRCRAFT_BREAKUP:
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         } else {
            Iterable var12 = level.entitiesForRendering();
            Intrinsics.checkNotNullExpressionValue(var12, "entitiesForRendering(...)");
            Iterable $this$any$iv = var12;
            int $i$f$any = 0;
            boolean var13;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var13 = false;
            } else {
               Iterator scale = $this$any$iv.iterator();

               while (true) {
                  if (!scale.hasNext()) {
                     var13 = false;
                     break;
                  }

                  Object element$iv = scale.next();
                  Entity it = (Entity)element$iv;
                  int $i$a$_any_ExplosionBurstClient$spawn$1 = 0;
                  if (Intrinsics.areEqual(it.getStringUUID(), message.getVehicleUuid())) {
                     var13 = true;
                     break;
                  }
               }
            }

            if (!var13) {
               double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(position);
               double scale = !Double.isInfinite(distance) && !Double.isNaN(distance) ? RangesKt.coerceIn(distance / 256.0, 1.0, 64.0) : 1.0;
               INSTANCE.spawnBatch(
                  level,
                  new CustomCloudOption(1.0F, 0.45F, 0.08F, 22, 4.0F * (float)scale, 0.0F, true, true),
                  position,
                  5,
                  0.65 * scale,
                  0.65 * scale,
                  0.65 * scale,
                  0.02
               );
               INSTANCE.spawnBatch(
                  level,
                  new CustomCloudOption(0.24F, 0.22F, 0.2F, 45, 3.0F * (float)scale, 0.0F, false, true),
                  position,
                  4,
                  0.8 * scale,
                  0.8 * scale,
                  0.8 * scale,
                  0.03
               );
            }
         }
      }
   }

   private final void spawnLarge(ClientLevel level, Vec3 pos, Random phaseRandom) {
      SimpleParticleType var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
      ParticleOptions var8 = (ParticleOptions)var10002;
      Vec3 var10003 = pos.add(0.0, 1.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      this.spawnBatch(level, var8, var10003, 60, 0.5, 2.0, 0.5, 0.02);
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
      ParticleOptions var10 = (ParticleOptions)var10002;
      var10003 = pos.add(0.0, 0.25, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      this.spawnBatch(level, var10, var10003, 120, 5.0, 0.001, 5.0, 0.01);
      Vec3 var11 = pos.add(0.0, 1.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var11, "add(...)");
      this.spawnFireCore(level, var11, 35, 1.5, 18.0F, 12, 3.0);
      byte var4 = 2;

      for (int var5 = 0; var5 < var4; var5++) {
         int $i$a$_repeat_ExplosionBurstClient$spawnLarge$1 = 0;
         ExplosionBurstClient var10000 = INSTANCE;
         ParticleOptions var12 = new CustomCloudOption(16777215, 25, 2.0F, 0.0F, false, false);
         var10003 = pos.add(0.0, 0.2, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
         var10000.spawnRadial(level, var12, var10003, 150, 140 - 2 * var5, phaseRandom);
      }
   }

   private final void spawnHuge(ClientLevel level, Vec3 pos, Random phaseRandom) {
      byte var4 = 4;

      for (int var5 = 0; var5 < var4; var5++) {
         int $i$a$_repeat_ExplosionBurstClient$spawnHuge$1 = 0;
         ExplosionBurstClient var10000 = INSTANCE;
         ParticleOptions var10002 = new CustomCloudOption(16777215, 25, 4.0F, 0.0F, false, false);
         Vec3 var10003 = pos.add(0.0, 0.5, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
         var10000.spawnRadial(level, var10002, var10003, 200, 200 - 2 * var5, phaseRandom);
      }

      Vec3 var8 = pos.add(0.0, 3.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var8, "add(...)");
      this.spawnFireCore(level, var8, 75, 2.5, 22.0F, 20, 5.0);
      SimpleParticleType var9 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
      ParticleOptions var10 = (ParticleOptions)var9;
      Vec3 var14 = pos.add(0.0, 3.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var14, "add(...)");
      this.spawnBatch(level, var10, var14, 75, 2.0, 3.0, 2.0, 0.005);
      SimpleParticleType var11 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
      this.spawnBatch(level, (ParticleOptions)var11, pos, 150, 7.0, 0.1, 7.0, 0.005);
      SimpleParticleType var12 = ParticleTypes.CLOUD;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
      ParticleOptions var13 = (ParticleOptions)var12;
      var14 = pos.add(0.0, 1.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var14, "add(...)");
      this.spawnBatch(level, var13, var14, 200, 3.0, 4.0, 3.0, 0.4);
   }

   private final void spawnGiant(ClientLevel level, Vec3 pos, Random phaseRandom) {
      Vec3 var10002 = pos.add(0.0, 6.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
      this.spawnFireCore(level, var10002, 100, 6.0, 30.0F, 24, 7.0);
      byte var4 = 5;

      for (int var5 = 0; var5 < var4; var5++) {
         int $i$a$_repeat_ExplosionBurstClient$spawnGiant$1 = 0;
         ExplosionBurstClient var10000 = INSTANCE;
         ParticleOptions var11 = new CustomCloudOption(1.0F, 1.0F, 1.0F, 25, 4.0F, 0.0F, false, false);
         Vec3 var10003 = pos.add(0.0, 1.0, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
         var10000.spawnRadial(level, var11, var10003, 200, 500 - 3 * var5, phaseRandom);
      }

      var4 = 24;

      for (int var9 = 0; var9 < var4; var9++) {
         int $i$a$_repeat_ExplosionBurstClient$spawnGiant$2 = 0;
         int stage = var9;
         Mod.Companion.queueClientWork(stage, () -> ExplosionBurstClient.spawnGiant$lambda$5$lambda$4(level, pos, stage));
      }
   }

   private final void spawnGiantStage(ClientLevel level, Vec3 pos, int stage) {
      if (stage < 12) {
         ParticleOptions var10002 = new CustomCloudOption(1 - stage / 24.0F, 0.5F - stage / 48.0F, 0.0F, 100, 4.0F, 0.0F, true, true);
         Vec3 var10003 = pos.add(0.0, 2.0 * stage, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
         this.spawnBatch(level, var10002, var10003, 35, 2 - 0.1 * stage, 0.5, 2 - 0.1 * stage, 0.005);
         var10002 = new CustomCloudOption(0.8F - stage / 24.0F, 0.4F - stage / 48.0F, 0.0F, 100, 4.0F, 0.0F, true, true);
         var10003 = pos.add(0.0, 0.5, 0.0);
         Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
         this.spawnBatch(level, var10002, var10003, 55, 3 + 0.5 * stage, 0.3, 3 + 0.5 * stage, 0.005);
      }

      if (8 <= stage ? stage < 16 : false) {
         int k = stage - 8;
         Vec3 center = pos.add(0.0, 20.0, 0.0);
         ParticleOptions var7 = new CustomCloudOption(1.0F, 0.5F, 0.0F, 100, 6.0F, 0.0F, true, true);
         Intrinsics.checkNotNull(center);
         this.spawnBatch(level, var7, center, 20 * k, 1 + 0.5 * k, 1 + 0.2 * k, 1 + 0.5 * k, 0.005);
         this.spawnBatch(
            level, new CustomCloudOption(0.5F, 0.25F, 0.0F, 100, 6.0F, 0.0F, true, true), center, 10 * k, 1 + 0.5 * k, 1 + 0.2 * k, 1 + 0.5 * k, 0.005
         );
         this.spawnBatch(
            level, new CustomCloudOption(0.25F, 0.125F, 0.0F, 100, 8.0F, 0.0F, true, true), center, 10 * k, 1 + 0.5 * k, 1 + 0.2 * k, 1 + 0.5 * k, 0.005
         );
      }

      ParticleOptions var8 = new CustomCloudOption(0.667F, 0.631F, 0.592F, 100, 4.0F, 0.0F, false, false);
      Vec3 var10 = pos.add(0.0, 0.2, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10, "add(...)");
      this.spawnBatch(level, var8, var10, 4 * stage, stage, 0.1, stage, 3.0E-4 * stage);
   }

   private final void spawnHeavyUnderwaterBurst(ClientLevel level, Vec3 pos) {
      SimpleParticleType var10002 = ParticleTypes.CLOUD;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
      ParticleOptions var3 = (ParticleOptions)var10002;
      Vec3 var10003 = pos.add(0.0, 3.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      this.spawnBatch(level, var3, var10003, 100, 2.0, 6.0, 2.0, 0.01);
      var10002 = ParticleTypes.CLOUD;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
      ParticleOptions var5 = (ParticleOptions)var10002;
      var10003 = pos.add(0.0, 3.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      this.spawnBatch(level, var5, var10003, 200, 4.0, 2.0, 4.0, 0.01);
      var10002 = ParticleTypes.FALLING_WATER;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.FALLING_WATER, "FALLING_WATER");
      ParticleOptions var7 = (ParticleOptions)var10002;
      var10003 = pos.add(0.0, 3.0, 0.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      this.spawnBatch(level, var7, var10003, 500, 3.0, 8.0, 3.0, 1.0);
      var10002 = ParticleTypes.BUBBLE_COLUMN_UP;
      Intrinsics.checkNotNullExpressionValue(ParticleTypes.BUBBLE_COLUMN_UP, "BUBBLE_COLUMN_UP");
      this.spawnBatch(level, (ParticleOptions)var10002, pos, 350, 6.0, 1.0, 6.0, 0.1);
   }

   private final void spawnFireCore(ClientLevel level, Vec3 center, int fire, double fireSpread, float size, int flashes, double flashSpread) {
      this.spawnBatch(level, new CustomCloudOption(1.0F, 0.55F, 0.12F, 14, size, 0.0F, true, true), center, fire, fireSpread, fireSpread, fireSpread, 1.0);
      this.spawnBatch(
         level, new CustomCloudOption(1.0F, 0.92F, 0.75F, 4, size * 1.6F, 0.0F, false, true), center, flashes, flashSpread, flashSpread, flashSpread, 1.0
      );
   }

   private final void spawnBatch(
      ClientLevel level, ParticleOptions particle, Vec3 center, int count, double xOffset, double yOffset, double zOffset, double speed
   ) {
      if (count == 0) {
         AircraftCombatParticles.emit$default(
            AircraftCombatParticles.INSTANCE, particle, center, new Vec3(xOffset * speed, yOffset * speed, zOffset * speed), null, 8, null
         );
      } else {
         ThreadLocalRandom random = ThreadLocalRandom.current();

         for (int var14 = 0; var14 < count; var14++) {
            int $i$a$_repeat_ExplosionBurstClient$spawnBatch$1 = 0;
            AircraftCombatParticles var10000 = AircraftCombatParticles.INSTANCE;
            Vec3 var10002 = center.add(random.nextGaussian() * xOffset, random.nextGaussian() * yOffset, random.nextGaussian() * zOffset);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            AircraftCombatParticles.emit$default(
               var10000,
               particle,
               var10002,
               new Vec3(random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed),
               null,
               8,
               null
            );
         }
      }
   }

   private final void spawnRadial(ClientLevel level, ParticleOptions particle, Vec3 center, int count, double speed, Random phaseRandom) {
      double phase = phaseRandom.nextDouble() * Math.PI * 2;

      for (int var10 = 0; var10 < count; var10++) {
         int $i$a$_repeat_ExplosionBurstClient$spawnRadial$1 = 0;
         double angle = phase + (Math.PI * 2) * var10 / count;
         AircraftCombatParticles.emit$default(
            AircraftCombatParticles.INSTANCE, particle, center, new Vec3(Math.cos(angle) * speed, 0.0, -Math.sin(angle) * speed), null, 8, null
         );
      }
   }

   private static final void spawnGiant$lambda$5$lambda$4(ClientLevel $level, Vec3 $pos, int $stage) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($pos, "$pos");
      if (MinecraftUtil.getClientLevel() == $level) {
         INSTANCE.spawnGiantStage($level, $pos, $stage);
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ExplosionBurstMessage.Recipe.values().length];

         try {
            var0[ExplosionBurstMessage.Recipe.LARGE.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[ExplosionBurstMessage.Recipe.HUGE.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ExplosionBurstMessage.Recipe.GIANT.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[ExplosionBurstMessage.Recipe.FAR_VEHICLE.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ExplosionBurstMessage.Recipe.AIR_MISSILE.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
