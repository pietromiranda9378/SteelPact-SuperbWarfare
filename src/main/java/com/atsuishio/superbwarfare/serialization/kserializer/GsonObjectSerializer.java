package com.atsuishio.superbwarfare.serialization.kserializer;

import com.atsuishio.superbwarfare.tools.JsonUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.json.JsonDecoder;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonEncoder;
import org.jetbrains.annotations.NotNull;

public final class GsonObjectSerializer implements KSerializer<JsonObject> {
   @NotNull
   public static final GsonObjectSerializer INSTANCE = new GsonObjectSerializer();
   @NotNull
   private static final SerialDescriptor descriptor = SerialDescriptorsKt.SerialDescriptor(
      "GsonObject", kotlinx.serialization.json.JsonObject.Companion.serializer().getDescriptor()
   );

   private GsonObjectSerializer() {
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return descriptor;
   }

   /** @deprecated */
   // $VF: synthetic method
   public static void getDescriptor$annotations() {
   }

   public void serialize(@NotNull Encoder encoder, @NotNull JsonObject value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      if (!(encoder instanceof JsonEncoder)) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      } else {
         ((JsonEncoder)encoder).encodeJsonElement(JsonUtil.toKxJson((JsonElement)value));
      }
   }

   @NotNull
   public JsonObject deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      if (!(decoder instanceof JsonDecoder)) {
         String var2 = "Failed requirement.";
         throw new IllegalArgumentException(var2.toString());
      } else {
         JsonObject var10000 = JsonUtil.toGson((kotlinx.serialization.json.JsonElement)JsonElementKt.getJsonObject(((JsonDecoder)decoder).decodeJsonElement()))
            .getAsJsonObject();
         Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonObject(...)");
         return var10000;
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (JsonObject)value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
