package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAtmosphere;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalCommand;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalPilot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightModel;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.Util;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TestAircraftPilot implements FixedWingExternalPilot {
   @NotNull
   public static final TestAircraftPilot.Companion Companion = new TestAircraftPilot.Companion(null);
   private final boolean fighter;
   @NotNull
   private TestAircraftArea area;
   @NotNull
   private final TestAircraftBrain brain;
   private boolean faulted;
   private long lastCommandTick;
   @Nullable
   private TestAircraftTerrain terrain;
   @Nullable
   private ServerLevel terrainLevel;
   @NotNull
   private static final WeakHashMap<ServerLevel, TestAircraftTerrainEstimates> estimatesByLevel = new WeakHashMap<>();

   public TestAircraftPilot(boolean fighter, long seed, int orbitDirection, @NotNull TestAircraftArea area) {
      super();
      Intrinsics.checkNotNullParameter(area, "area");
      this.fighter = fighter;
      this.area = area;
      this.brain = new TestAircraftBrain(this.fighter, new Random(seed), orbitDirection);
      this.lastCommandTick = Long.MIN_VALUE;
   }

   @NotNull
   public final TestAircraftArea getArea() {
      return this.area;
   }

   public final void setArea(@NotNull TestAircraftArea var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.area = var1;
   }

   @NotNull
   public final TestAircraftBrain getBrain() {
      return this.brain;
   }

   public final boolean getFaulted() {
      return this.faulted;
   }

   public final long getLastCommandTick() {
      return this.lastCommandTick;
   }

   @Nullable
   @Override
   public FixedWingExternalCommand command(
      @NotNull VehicleEntity vehicle, @NotNull FixedWingFlightStrategy strategy, @NotNull FixedWingFlightModel model, @NotNull VehicleFlightInputContext input
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(strategy, "strategy");
      Intrinsics.checkNotNullParameter(model, "model");
      Intrinsics.checkNotNullParameter(input, "input");
      if (this.faulted) {
         return null;
      } else {
         Level handling = vehicle.level();
         ServerLevel var10000 = handling instanceof ServerLevel ? (ServerLevel)handling : null;
         if ((handling instanceof ServerLevel ? (ServerLevel)handling : null) == null) {
            return null;
         } else {
            TestAircraftTerrain var28 = null;
            ServerLevel level;
            label72: {
               level = var10000;
               if (this.terrain != null) {
                  TestAircraftTerrain ahead = this.terrain;
                  int $i$a$_takeIf_TestAircraftPilot$command$sampler$1 = 0;
                  var28 = this.terrainLevel == level ? ahead : null;
                  if ((this.terrainLevel == level ? ahead : null) != null) {
                     break label72;
                  }
               }

               TestAircraftTerrain var20 = Companion.terrainFor(level);
               int $i$a$_also_TestAircraftPilot$command$sampler$2 = 0;
               this.terrain = var20;
               this.terrainLevel = level;
               var28 = var20;
            }

            TestAircraftTerrain sampler = var28;
            FixedWingHandlingProfile handlingx = strategy.getHandling();
            Vec3 velocity = input.getAirVelocity().scale(20.0);
            int below = 0;
            int var23 = TestAircraftPilotLogic.INSTANCE.getLOOKAHEAD_SECONDS().length;

            double[] sensors;
            for (sensors = new double[var23]; below < var23; below++) {
               double t = TestAircraftPilotLogic.INSTANCE.getLOOKAHEAD_SECONDS()[below];
               sensors[below] = sampler.height(vehicle.getX() + velocity.x * t, vehicle.getZ() + velocity.z * t, input.getServerTick());
            }

            Double density = sampler.height(vehicle.getX(), vehicle.getZ(), input.getServerTick());
            double p0 = density.doubleValue();
            int $i$a$_takeIf_TestAircraftPilot$command$below$1 = 0;
            Double var29 = !Double.isInfinite(p0) && !Double.isNaN(p0) ? density : null;
            double belowx = var29 != null ? var29 : level.getMinBuildHeight();
            TestAircraftPilotLogic.Sensors sensorsx = new TestAircraftPilotLogic.Sensors(
               vehicle.getX(),
               vehicle.getY(),
               vehicle.getZ(),
               velocity.x,
               velocity.y,
               velocity.z,
               model.getYawDegrees(),
               model.getPitchDegrees(),
               model.getRollDegrees(),
               model.getRollRateDegreesPerSecond(),
               model.getSideslipDegrees(),
               model.getAngleOfAttackDegrees(),
               model.getStallActive(),
               belowx,
               sensors
            );
            if (!sensorsx.finite()) {
               this.faulted = true;
               return null;
            } else {
               double densityx = FixedWingAtmosphere.densityRatio((vehicle.getY() - level.getSeaLevel()) / handlingx.getSimulationLengthScale());
               TestAircraftPilotLogic.Airframe airframe = TestAircraftPilotLogic.INSTANCE.airframe(handlingx, densityx, velocity.lengthSqr(), this.fighter);
               TestAircraftPilotLogic.Controls controls = this.brain.tick(sensorsx, airframe, this.area);
               if (!controls.finite()) {
                  this.faulted = true;
                  return null;
               } else {
                  this.lastCommandTick = input.getServerTick();
                  return new FixedWingExternalCommand(
                     controls.getElevator(),
                     controls.getAileron(),
                     controls.getRudder(),
                     1.0,
                     controls.getAfterburner(),
                     input.getOnGround() ? 0.0 : 1.0,
                     input.getOnGround()
                  );
               }
            }
         }
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final TestAircraftTerrain terrainFor(@NotNull ServerLevel level) {
         Intrinsics.checkNotNullParameter(level, "level");
         ServerChunkCache source = level.getChunkSource();
         Function2 var10000 = (_a0, _a1) -> TestAircraftPilot.Companion.terrainFor$lambda$0(source, ((Number)_a0).intValue(), ((Number)_a1).intValue());
         Function2 var10001 = (_a0, _a1) -> TestAircraftPilot.Companion.terrainFor$lambda$1(source, level, ((Number)_a0).intValue(), ((Number)_a1).intValue());
         Function2 var10002 = (_a0, _a1) -> TestAircraftPilot.Companion.terrainFor$lambda$2(source, level, ((Number)_a0).intValue(), ((Number)_a1).intValue());
         Map $this$getOrPut$iv = TestAircraftPilot.estimatesByLevel;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(level);
         Object var10003;
         if (value$iv == null) {
            Function2 var9 = var10002;
            Function2 var8 = var10001;
            Function2 var7 = var10000;
            int $i$a$_getOrPut_TestAircraftPilot$Companion$terrainFor$4 = 0;
            ExecutorService var15 = Util.backgroundExecutor();
            Intrinsics.checkNotNullExpressionValue(var15, "backgroundExecutor(...)");
            TestAircraftTerrainEstimates var10 = new TestAircraftTerrainEstimates(var15, 0, 2, null);
            var10000 = var7;
            var10001 = var8;
            var10002 = var9;
            $this$getOrPut$iv.put(level, var10);
            var10003 = var10;
         } else {
            var10003 = value$iv;
         }

         TestAircraftTerrainEstimates var11 = (TestAircraftTerrainEstimates)var10003;
         Function2 var12 = var10002;
         Function2 var13 = var10001;
         Function2 var14 = var10000;
         return new TestAircraftTerrain(var14, var13, var12, var11);
      }

      private static final boolean terrainFor$lambda$0(ServerChunkCache $source, int cx, int cz) {
         return $source.getChunkNow(cx, cz) != null;
      }

      private static final int terrainFor$lambda$1(ServerChunkCache $source, ServerLevel $level, int x, int z) {
         Intrinsics.checkNotNullParameter($level, "$level");
         LevelChunk var10000 = $source.getChunkNow(x >> 4, z >> 4);
         return var10000 != null ? var10000.getHeight(Types.MOTION_BLOCKING, x & 15, z & 15) + 1 : $level.getMinBuildHeight();
      }

      private static final int terrainFor$lambda$2(ServerChunkCache $source, ServerLevel $level, int x, int z) {
         Intrinsics.checkNotNullParameter($level, "$level");
         return $source.getGenerator().getBaseHeight(x, z, Types.MOTION_BLOCKING, (LevelHeightAccessor)$level, $source.randomState());
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
