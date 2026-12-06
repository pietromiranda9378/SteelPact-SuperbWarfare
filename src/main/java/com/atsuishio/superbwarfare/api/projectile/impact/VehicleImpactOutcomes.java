package com.atsuishio.superbwarfare.api.projectile.impact;

import com.atsuishio.superbwarfare.Mod;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleImpactOutcomes {
   @NotNull
   public static final VehicleImpactOutcomes INSTANCE = new VehicleImpactOutcomes();
   @NotNull
   private static final ConcurrentSkipListMap<String, VehicleImpactOutcomes.Registered> predictors = new ConcurrentSkipListMap<>();
   @NotNull
   private static final ConcurrentHashMap<Pair<EntityType<?>, EntityType<?>>, Boolean> externallyResolved = new ConcurrentHashMap<>();
   @NotNull
   private static final ConcurrentHashMap<EntityType<?>, int[]> missingReported = new ConcurrentHashMap<>();

   private VehicleImpactOutcomes() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull VehicleImpactOutcomes.Predictor predictor) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(predictor, "predictor");
      predictors.put(id.toString(), new VehicleImpactOutcomes.Registered(id, predictor));
   }

   @JvmStatic
   public static final void unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      predictors.remove(id.toString());
   }

   @JvmStatic
   @Nullable
   public static final Boolean predict(@NotNull Entity projectile, @NotNull Entity target, @NotNull Vec3 hitVec, @NotNull Vec3 direction) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      Intrinsics.checkNotNullParameter(direction, "direction");

      for (Object var10000 : predictors.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         VehicleImpactOutcomes.Registered registered = (VehicleImpactOutcomes.Registered)var10000;

         Boolean var7;
         try {
            var7 = registered.getPredictor().endsFlight(projectile, target, hitVec, direction);
         } catch (RuntimeException var9) {
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] Vehicle impact predictor {} threw for {} hit by {}; the round family's own rule decides what is drawn",
                  registered.getId(),
                  EntityType.getKey(target.getType()),
                  EntityType.getKey(projectile.getType()),
                  var9
               );
            var7 = null;
         }

         if (var7 != null) {
            return var7;
         }
      }

      return null;
   }

   @JvmStatic
   public static final boolean externallyResolved(@Nullable Entity owner, @NotNull Projectile projectile, @NotNull Entity target, @NotNull Vec3 hitVec) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      Object var10000 = externallyResolved.computeIfAbsent(
         TuplesKt.to(target.getRootVehicle().getType(), target.getType()), _a0 -> VehicleImpactOutcomes.externallyResolved$lambda$0(owner, projectile, target, hitVec, (Pair)_a0)
      );
      Intrinsics.checkNotNullExpressionValue(var10000, "computeIfAbsent(...)");
      return (Boolean)var10000;
   }

   @JvmStatic
   public static final void reportMissingPredictor(@NotNull Entity target, @NotNull Entity projectile) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Object var10000 = missingReported.computeIfAbsent(target.getRootVehicle().getType(), _a0 -> VehicleImpactOutcomes.reportMissingPredictor$lambda$2((EntityType)_a0));
      Intrinsics.checkNotNullExpressionValue(var10000, "computeIfAbsent(...)");
      int[] counter = (int[])var10000;
      int var3 = counter[0]++;
      int nowSeconds = (int)(System.nanoTime() / 1000000000L);
      if (counter[1] == 0 || nowSeconds - counter[1] >= 60) {
         Mod.LOGGER
            .error(
               "[SBW PROJECTILE] {} contact(s) of {} with {} (struck: {}) are resolved by an addon (impact volumes) but no vehicle impact predictor answers for it; the round family's own rule decides what is drawn",
               counter[0],
               EntityType.getKey(projectile.getType()),
               EntityType.getKey(target.getRootVehicle().getType()),
               EntityType.getKey(target.getType())
            );
         counter[0] = 0;
         counter[1] = Math.max(nowSeconds, 1);
      }
   }

   @JvmStatic
   public static final void checkOutcome(
      @NotNull Entity projectile, @NotNull Entity target, @NotNull Vec3 hitVec, @Nullable Boolean predicted, boolean endedFlight
   ) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(hitVec, "hitVec");
      if (predicted != null && !Intrinsics.areEqual(predicted, endedFlight)) {
         Logger var10000 = Mod.LOGGER;
         ResourceLocation var10002 = EntityType.getKey(projectile.getType());
         String var10003 = projectile.getStringUUID();
         ResourceLocation var10004 = EntityType.getKey(target.getType());
         String var5 = "%.2f";
         Object[] var6 = new Object[]{hitVec.x};
         String var10005 = String.format(var5, Arrays.copyOf(var6, var6.length));
         Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
         var5 = "%.2f";
         var6 = new Object[]{hitVec.y};
         String var10006 = String.format(var5, Arrays.copyOf(var6, var6.length));
         Intrinsics.checkNotNullExpressionValue(var10006, "format(...)");
         var5 = "%.2f";
         var6 = new Object[]{hitVec.z};
         String var10007 = String.format(var5, Arrays.copyOf(var6, var6.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         var10000.warn(
            "[SBW PROJECTILE] Vehicle impact predictor disagreed with the real outcome: {} {} on {} at ({}, {}, {}): predicted {}, real {}",
            var10002,
            var10003,
            var10004,
            var10005,
            var10006,
            var10007,
            predicted ? "ends" : "passes",
            endedFlight ? "ends" : "passes"
         );
      }
   }

   private static final Boolean externallyResolved$lambda$0(Entity $owner, Projectile $projectile, Entity $target, Vec3 $hitVec, Pair it) {
      Intrinsics.checkNotNullParameter($projectile, "$projectile");
      Intrinsics.checkNotNullParameter($target, "$target");
      Intrinsics.checkNotNullParameter($hitVec, "$hitVec");
      Intrinsics.checkNotNullParameter(it, "it");
      return !VehicleImpactVolumes.query(ProjectileImpactContext.entity($owner, $projectile, $target, $hitVec)).isEmpty();
   }

   private static final Boolean externallyResolved$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final int[] reportMissingPredictor$lambda$2(EntityType it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new int[2];
   }

   private static final int[] reportMissingPredictor$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (int[])$tmp0.invoke(p0);
   }

      public interface Predictor {
      @Nullable
      Boolean endsFlight(@NotNull Entity var1, @NotNull Entity var2, @NotNull Vec3 var3, @NotNull Vec3 var4);
   }

      private static final class Registered {
      @NotNull
      private final ResourceLocation id;
      @NotNull
      private final VehicleImpactOutcomes.Predictor predictor;

      public Registered(@NotNull ResourceLocation id, @NotNull VehicleImpactOutcomes.Predictor predictor) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(predictor, "predictor");
         this.id = id;
         this.predictor = predictor;
      }

      @NotNull
      public final ResourceLocation getId() {
         return this.id;
      }

      @NotNull
      public final VehicleImpactOutcomes.Predictor getPredictor() {
         return this.predictor;
      }
   }
}
