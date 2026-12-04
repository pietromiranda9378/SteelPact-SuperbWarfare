package com.atsuishio.superbwarfare.data;

import com.atsuishio.superbwarfare.serialization.SerializersModuleKt;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.jvm.internal.Intrinsics;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.reflect.full.KClasses;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializersKt;
import org.jetbrains.annotations.NotNull;

public final class StringToObjectKt {
   @NotNull
   private static final Map<KClass<?>, Object> cachedInstances = new LinkedHashMap<>();

   private static final <T> T getInstance(KClass<T> $this$getInstance) {
      Map $this$getOrPut$iv = cachedInstances;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get($this$getInstance);
      Object var6;
      if (value$iv == null) {
         int $i$a$-getOrPut-StringToObjectKt$getInstance$1 = 0;
         var6 = $this$getInstance.getObjectInstance();
         if (var6 == null) {
            var6 = KClasses.createInstance($this$getInstance);
         }

         Object answer$iv = var6;
         $this$getOrPut$iv.put($this$getInstance, answer$iv);
         var6 = answer$iv;
      } else {
         var6 = value$iv;
      }

      Intrinsics.checkNotNull(var6, "null cannot be cast to non-null type T of com.atsuishio.superbwarfare.data.StringToObjectKt.getInstance");
      return (T)var6;
   }

   @NotNull
   public static final <V> KSerializer<V> serializer(@NotNull KProperty<? extends V> $this$serializer) {
      Intrinsics.checkNotNullParameter($this$serializer, "<this>");
      KSerializer var10000 = SerializersKt.serializer(SerializersModuleKt.getSerializersModule(), $this$serializer.getReturnType());
      Intrinsics.checkNotNull(
         var10000, "null cannot be cast to non-null type kotlinx.serialization.KSerializer<V of com.atsuishio.superbwarfare.data.StringToObjectKt.serializer>"
      );
      return var10000;
   }

   // $VF: synthetic method
   public static final Object access$getInstance(KClass $receiver) {
      return getInstance($receiver);
   }
}
