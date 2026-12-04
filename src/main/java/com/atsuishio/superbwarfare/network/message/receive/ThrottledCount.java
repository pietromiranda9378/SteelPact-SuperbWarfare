package com.atsuishio.superbwarfare.network.message.receive;

import kotlin.Unit;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class ThrottledCount {
   private final long everyNs;
   @NotNull
   private final Function3<Integer, String, String, Unit> log;
   private int pending;
   @NotNull
   private String example;
   private long last;

   public ThrottledCount(long everyNs, @NotNull Function3<? super Integer, ? super String, ? super String, Unit> log) {
      super();
      Intrinsics.checkNotNullParameter(log, "log");
      this.everyNs = everyNs;
      this.log = (Function3<Integer,String,String,Unit>)(Object)(Function3<Integer,String,String,Unit>)(Object)(log);
      this.example = "";
      this.last = Long.MIN_VALUE;
   }

   public final int getPending() {
      return this.pending;
   }

   public final void add(@NotNull String example, long nowNs) {
      Intrinsics.checkNotNullParameter(example, "example");
      int var4 = this.pending++;
      this.example = example;
      this.tick(nowNs);
   }

   public final void tick(long nowNs) {
      if (this.pending != 0) {
         if (this.last == Long.MIN_VALUE || nowNs - this.last > this.everyNs) {
            this.last = nowNs;
            this.write("");
         }
      }
   }

   public final void flush() {
      if (this.pending > 0) {
         this.write(" (logged at disconnect)");
      }

      this.last = Long.MIN_VALUE;
   }

   private final void write(String suffix) {
      this.log.invoke(this.pending, this.example, suffix);
      this.pending = 0;
   }
}
