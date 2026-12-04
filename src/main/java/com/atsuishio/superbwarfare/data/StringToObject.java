package com.atsuishio.superbwarfare.data;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable(with = STOSerializer.class)
public final class StringToObject<T extends DeserializeFromString> {
   @NotNull
   public static final StringToObject.Companion Companion = new StringToObject.Companion(null);
   @JvmField
   @NotNull
   public T value;

   public StringToObject(@NotNull T value) {
      super();
      Intrinsics.checkNotNullParameter(value, "value");
      this.value = (T)value;
   }

      public static final class AdapterFactory implements TypeAdapterFactory {
      @Nullable
      public <T> TypeAdapter<T> create(@NotNull Gson gson, @NotNull TypeToken<T> type) {
         Intrinsics.checkNotNullParameter(gson, "gson");
         Intrinsics.checkNotNullParameter(type, "type");
         if (StringToObject.class.isAssignableFrom(type.getRawType()) && type.getType() instanceof ParameterizedType) {
            Type var10002 = type.getType();
            Intrinsics.checkNotNullExpressionValue(var10002, "getType(...)");
            return new StringToObject.StringOrObjectAdapter<>(var10002, gson);
         } else {
            return null;
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final <T> KSerializer<StringToObject<T>> serializer(@NotNull KSerializer<T> typeSerial0) {
         Intrinsics.checkNotNullParameter(typeSerial0, "typeSerial0");
         return new STOSerializer(typeSerial0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class StringOrObjectAdapter<T extends DeserializeFromString> extends TypeAdapter<StringToObject<T>> {
      @NotNull
      private final Gson gson;
      private final Type type;

      public StringOrObjectAdapter(@NotNull Type type, @NotNull Gson gson) {
         super();
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(gson, "gson");
         this.gson = gson;
         this.type = ((ParameterizedType)type).getActualTypeArguments()[0];
      }

      public void write(@NotNull JsonWriter jsonWriter, @Nullable StringToObject<T> obj) throws IOException {
         Intrinsics.checkNotNullParameter(jsonWriter, "jsonWriter");
         if (obj == null) {
            jsonWriter.nullValue();
         } else {
            this.gson.toJson(obj.value, this.type, jsonWriter);
         }
      }

      @NotNull
      public StringToObject<T> read(@NotNull JsonReader jsonReader) throws IOException {
         Intrinsics.checkNotNullParameter(jsonReader, "jsonReader");
         JsonToken token = jsonReader.peek();
         if (token == JsonToken.NULL) {
            jsonReader.nextNull();
            Object var10000 = this.gson.fromJson("{}", this.type);
            Intrinsics.checkNotNullExpressionValue(var10000, "fromJson(...)");
            return (StringToObject<T>)var10000;
         } else if (token != JsonToken.BEGIN_OBJECT && token != JsonToken.BEGIN_ARRAY) {
            DeserializeFromString obj = (DeserializeFromString)this.gson.fromJson("{}", this.type);
            Intrinsics.checkNotNull(obj);
            obj.deserializeFromString((String)this.gson.fromJson(jsonReader, String.class));
            return new StringToObject<>((T)obj);
         } else {
            Object var10002 = this.gson.fromJson(jsonReader, this.type);
            Intrinsics.checkNotNullExpressionValue(var10002, "fromJson(...)");
            return new StringToObject<>((T)var10002);
         }
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void write(JsonWriter p0, Object p1) {
         this.write(p0, (StringToObject<T>)p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object read(JsonReader p0) {
         return this.read(p0);
      }
   }
}
