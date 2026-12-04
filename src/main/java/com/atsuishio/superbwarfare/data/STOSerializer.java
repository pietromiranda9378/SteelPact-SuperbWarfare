package com.atsuishio.superbwarfare.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.json.JsonDecoder;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import org.jetbrains.annotations.NotNull;

public final class STOSerializer<T extends DeserializeFromString> implements KSerializer<StringToObject<T>> {
   @NotNull
   private final KSerializer<T> serializer;
   @NotNull
   private final SerialDescriptor descriptor;

   public STOSerializer(@NotNull KSerializer<T> serializer) {
      Intrinsics.checkNotNullParameter(serializer, "serializer");
      super();
      this.serializer = serializer;
      this.descriptor = this.serializer.getDescriptor();
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return this.descriptor;
   }

   public void serialize(@NotNull Encoder encoder, @NotNull StringToObject<T> value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      encoder.encodeSerializableValue((SerializationStrategy)this.serializer, value.value);
   }

   @NotNull
   public StringToObject<T> deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      if (!(decoder instanceof JsonDecoder)) {
         int $i$a$_require_STOSerializer$deserialize$1 = 0;
         String var13 = "only JsonDecoder is supported!";
         throw new IllegalArgumentException(var13.toString());
      } else {
         JsonElement element = ((JsonDecoder)decoder).decodeJsonElement();
         if (element instanceof JsonPrimitive && JsonElementKt.getJsonPrimitive(element).isString()) {
            Iterable $this$filterIsInstance$iv = this.serializer.getDescriptor().getAnnotations();
            int $i$f$filterIsInstance = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterIsInstanceTo = 0;

            for (Object element$iv$iv : $this$filterIsInstance$iv) {
               if (element$iv$iv instanceof STOFactory) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            STOFactory var4 = (STOFactory)CollectionsKt.singleOrNull((List)destination$iv$iv);
            KClass fac = var4 != null ? Reflection.getOrCreateKotlinClass(var4.factory()) : null;
            if (fac == null) {
               int $i$a$_requireNotNull_STOSerializer$deserialize$2 = 0;
               String var15 = "No factory found for "
                  + this.serializer.getDescriptor().getSerialName()
                  + "! Add a @STOFactory annotation to your target class!";
               throw new IllegalArgumentException(var15.toString());
            } else {
               return new StringToObject<>(
                  (T)((StringInstanceBuilder)StringToObjectKt.access$getInstance(fac)).fromString(JsonElementKt.getJsonPrimitive(element).getContent())
               );
            }
         } else {
            return new StringToObject<>((T)((JsonDecoder)decoder).getJson().decodeFromJsonElement((DeserializationStrategy)this.serializer, element));
         }
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (StringToObject<T>)value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
