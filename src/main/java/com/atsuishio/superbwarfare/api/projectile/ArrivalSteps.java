package com.atsuishio.superbwarfare.api.projectile;

import java.util.List;
import kotlin.ExceptionsKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.InlineMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class ArrivalSteps {
   @NotNull
   public static final ArrivalSteps INSTANCE = new ArrivalSteps();

   private ArrivalSteps() {
   }

   public final <T> void run(
      @NotNull List<T> pending, @NotNull List<T> batch, @NotNull Function1<? super T, Unit> step, @NotNull Function1<? super T, String> name
   ) {
      Intrinsics.checkNotNullParameter(pending, "pending");
      Intrinsics.checkNotNullParameter(batch, "batch");
      Intrinsics.checkNotNullParameter(step, "step");
      Intrinsics.checkNotNullParameter(name, "name");
      int $i$f$run = 0;
      if (!batch.isEmpty()) {
         int $i$a$_check_ArrivalSteps$run$1 = 0;
         String var17 = "Arrival steps re-entered while " + batch.size() + " arrival(s) were being stepped";
         throw new IllegalStateException(var17.toString());
      } else {
         batch.addAll(pending);
         pending.clear();
         IllegalStateException failure = null;

         try {
            for (Object item : batch) {
               try {
                  ((kotlin.jvm.functions.Function1)step).invoke(item);
               } catch (Exception var14) {
                  IllegalStateException named = new IllegalStateException("[SBW PROJECTILE] Arrival step of " + ((kotlin.jvm.functions.Function1)name).invoke(item) + " failed", var14);
                  if (failure == null) {
                     failure = named;
                  } else {
                     ExceptionsKt.addSuppressed(failure, named);
                  }
               }
            }
         } finally {
            InlineMarker.finallyStart(1);
            batch.clear();
            InlineMarker.finallyEnd(1);
         }

         if (failure != null) {
            int $i$a$_let_ArrivalSteps$run$2 = 0;
            throw failure;
         }
      }
   }
}
