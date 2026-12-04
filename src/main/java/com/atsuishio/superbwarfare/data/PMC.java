package com.atsuishio.superbwarfare.data;

import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class PMC<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA> {
   @NotNull
   private final DATA data;
   @NotNull
   private final Map<Prop<DATA, ?, ?, ?, ?>, Object> currentProps;

   public PMC(@NotNull DATA data) {
      Intrinsics.checkNotNullParameter(data, "data");
      super();
      this.data = (DATA)data;
      this.currentProps = new LinkedHashMap<>();
   }

   @NotNull
   public final DATA getData() {
      return this.data;
   }

   public final <T extends Prop<DATA, DEFAULT_DATA, ?, RESULT, ?>, RESULT> RESULT get(@NotNull T prop) {
      Intrinsics.checkNotNullParameter(prop, "prop");
      Map $this$getOrPut$iv = this.currentProps;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(prop);
      Object var10000;
      if (value$iv == null) {
         int $i$a$_getOrPut_PMC$get$1 = 0;
         Object answer$iv = prop.getDefault(this.data.getDefault());
         $this$getOrPut$iv.put(prop, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      return (RESULT)var10000;
   }

   public final <T extends Prop<DATA, DEFAULT_DATA, ?, RESULT, ?>, RESULT> void set(@NotNull T prop, RESULT value) {
      Intrinsics.checkNotNullParameter(prop, "prop");
      this.currentProps.put(prop, value);
   }

   public final void reset() {
      this.currentProps.clear();
   }

   @NotNull
   public final PMC<DATA, DEFAULT_DATA> copyFor(@NotNull DATA other) {
      Intrinsics.checkNotNullParameter(other, "other");
      PMC var2 = new PMC((DATA)other);
      int $i$a$_also_PMC$copyFor$1 = 0;
      var2.currentProps.putAll(this.currentProps);
      return var2;
   }

   public final <T extends Prop<DATA, DEFAULT_DATA, ?, RESULT, ?>, RESULT> void modify(
      @NotNull T prop, @NotNull Function1<? super RESULT, ? extends RESULT> modifier
   ) {
      Intrinsics.checkNotNullParameter(prop, "prop");
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      this.set((T)prop, modifier.invoke(this.get((T)prop)));
   }
}
