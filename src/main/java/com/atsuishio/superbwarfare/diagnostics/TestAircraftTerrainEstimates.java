package com.atsuishio.superbwarfare.diagnostics;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class TestAircraftTerrainEstimates {
   @NotNull
   public static final TestAircraftTerrainEstimates.Companion Companion = new TestAircraftTerrainEstimates.Companion(null);
   @NotNull
   private final Executor executor;
   private final int maxPending;
   @NotNull
   private final <unrepresentable> columns;
   @NotNull
   private final HashMap<Long, CompletableFuture<Double>> pending;
   private int estimated;
   private int deferred;
   public static final int MAX_PENDING = 8;
   public static final int MAX_COLUMNS = 16384;

   public TestAircraftTerrainEstimates(@NotNull Executor executor, int maxPending) {
      Intrinsics.checkNotNullParameter(executor, "executor");
      super();
      this.executor = executor;
      this.maxPending = maxPending;
      this.columns = new LinkedHashMap<Long, Double>() {
         @Override
         protected boolean removeEldestEntry(Entry<Long, Double> eldest) {
            return this.size() > 16384;
         }

         // $VF: bridge method
         public boolean containsValue(Double p0) {
            return super.containsValue(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsValue(Object value) {
            return !(value instanceof Double) ? false : this.containsValue((Double)value);
         }

         // $VF: bridge method
         public Double get(Long p0) {
            return (Double)super.get(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object get(Object key) {
            return !(key instanceof Long) ? null : this.get((Long)key);
         }

         // $VF: bridge method
         public final Double get(Object key) {
            return !(key instanceof Long) ? null : this.get((Long)key);
         }

         // $VF: bridge method
         public Double getOrDefault(Long p0, Double p1) {
            return super.getOrDefault(p0, p1);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object getOrDefault(Object key, Object defaultValue) {
            return !(key instanceof Long) ? defaultValue : this.getOrDefault((Long)key, (Double)defaultValue);
         }

         // $VF: bridge method
         public final Double getOrDefault(Object key, Double defaultValue) {
            return !(key instanceof Long) ? defaultValue : this.getOrDefault((Long)key, defaultValue);
         }

         // $VF: bridge method
         public Collection<Double> getValues() {
            return super.values();
         }

         // $VF: bridge method
         @Override
         public final Collection<Double> values() {
            return this.getValues();
         }

         // $VF: bridge method
         public int getSize() {
            return super.size();
         }

         // $VF: bridge method
         @Override
         public final int size() {
            return this.getSize();
         }

         // $VF: bridge method
         public boolean containsKey(Long p0) {
            return super.containsKey(p0);
         }

         // $VF: bridge method
         @Override
         public final boolean containsKey(Object key) {
            return !(key instanceof Long) ? false : this.containsKey((Long)key);
         }

         // $VF: bridge method
         public Double remove(Long p0) {
            return (Double)super.remove(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         @Override
         public final Object remove(Object key) {
            return !(key instanceof Long) ? null : this.remove((Long)key);
         }

         // $VF: bridge method
         public final Double remove(Object key) {
            return !(key instanceof Long) ? null : this.remove((Long)key);
         }

         // $VF: bridge method
         public boolean remove(Long p0, Double p1) {
            return super.remove(p0, p1);
         }

         // $VF: bridge method
         @Override
         public final boolean remove(Object key, Object value) {
            if (!(key instanceof Long)) {
               return false;
            } else {
               return !(value instanceof Double) ? false : this.remove((Long)key, (Double)value);
            }
         }

         // $VF: bridge method
         public Set<Entry<Long, Double>> getEntries() {
            return super.entrySet();
         }

         // $VF: bridge method
         @Override
         public final Set<Entry<Long, Double>> entrySet() {
            return this.getEntries();
         }

         // $VF: bridge method
         public Set<Long> getKeys() {
            return super.keySet();
         }

         // $VF: bridge method
         @Override
         public final Set<Long> keySet() {
            return this.getKeys();
         }
      };
      this.pending = new HashMap<>();
   }

   // $VF: synthetic method
   public TestAircraftTerrainEstimates(Executor var1, int var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = Runnable::run;
      }

      if ((var3 & 2) != 0) {
         var2 = 8;
      }

      this(var1, var2);
   }

   public final int getEstimated() {
      return this.estimated;
   }

   public final int getDeferred() {
      return this.deferred;
   }

   public final double height(int cx, int cz, @NotNull Function2<? super Integer, ? super Integer, Integer> estimate) {
      Intrinsics.checkNotNullParameter(estimate, "estimate");
      long key = (long)cx << 32 | cz & 4294967295L;
      Double x0 = (Double)this.columns.get(key);
      if (x0 != null) {
         double it = x0.doubleValue();
         int $i$a$-let-TestAircraftTerrainEstimates$height$1 = 0;
         return it;
      } else {
         CompletableFuture var14 = this.pending.get(key);
         if (var14 != null) {
            int $i$a$-let-TestAircraftTerrainEstimates$height$2 = 0;
            if (!var14.isDone()) {
               return Double.NaN;
            } else {
               this.pending.remove(key);
               Object var20 = var14.getNow(Double.NaN);
               Double it = (Double)var20;
               int $i$a$-also-TestAircraftTerrainEstimates$height$2$1 = 0;
               Long var24 = key;
               this.columns.put(var24, it);
               Intrinsics.checkNotNullExpressionValue(var20, "also(...)");
               return ((Number)var20).doubleValue();
            }
         } else if (this.pending.size() >= this.maxPending) {
            int var17 = this.deferred++;
            return Double.NaN;
         } else {
            int var15 = this.estimated++;
            int x0x = cx << 4;
            int z0 = cz << 4;
            CompletableFuture future = CompletableFuture.supplyAsync(TestAircraftTerrainEstimates::height$lambda$4, this.executor);
            if (future.isDone()) {
               Object var19 = future.getNow(Double.NaN);
               Double it = (Double)var19;
               int $i$a$-also-TestAircraftTerrainEstimates$height$3 = 0;
               Long var13 = key;
               this.columns.put(var13, it);
               Intrinsics.checkNotNullExpressionValue(var19, "also(...)");
               return ((Number)var19).doubleValue();
            } else {
               Long var10 = key;
               this.pending.put(var10, future);
               return Double.NaN;
            }
         }
      }
   }

   private static final Double height$lambda$4(TestAircraftTerrainEstimates this$0, Function2 $estimate, int $x0, int $z0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($estimate, "$estimate");

      Object $this$height_u24lambda_u244_u24lambda_u243;
      try {
         int $i$a$-runCatching-TestAircraftTerrainEstimates$height$future$1$1 = 0;
         int var10000 = ((Number)$estimate.invoke($x0 + 8, $z0 + 8)).intValue();
         int[] var7 = new int[]{
            ((Number)$estimate.invoke($x0 + 3, $z0 + 3)).intValue(),
            ((Number)$estimate.invoke($x0 + 12, $z0 + 3)).intValue(),
            ((Number)$estimate.invoke($x0 + 3, $z0 + 12)).intValue(),
            ((Number)$estimate.invoke($x0 + 12, $z0 + 12)).intValue()
         };
         $this$height_u24lambda_u244_u24lambda_u243 = Result.constructor-impl((double)ComparisonsKt.maxOf(var10000, var7));
      } catch (Throwable var8) {
         $this$height_u24lambda_u244_u24lambda_u243 = Result.constructor-impl(ResultKt.createFailure(var8));
      }

      Double var9 = Double.NaN;
      return (Double)(Result.isFailure-impl($this$height_u24lambda_u244_u24lambda_u243) ? var9 : $this$height_u24lambda_u244_u24lambda_u243);
   }

   public TestAircraftTerrainEstimates() {
      this(null, 0, 3, null);
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
