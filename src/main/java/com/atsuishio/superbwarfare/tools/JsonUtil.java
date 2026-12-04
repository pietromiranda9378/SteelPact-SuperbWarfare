package com.atsuishio.superbwarfare.tools;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmName;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonNull;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import org.jetbrains.annotations.NotNull;

@JvmName(name = "JsonUtil")
public final class JsonUtil {
   @NotNull
   public static final JsonElement convertKxJsonToGson(@NotNull kotlinx.serialization.json.JsonElement kxJson) {
      Intrinsics.checkNotNullParameter(kxJson, "kxJson");
      JsonElement var17;
      if (kxJson instanceof JsonNull) {
         com.google.gson.JsonNull var10000 = com.google.gson.JsonNull.INSTANCE;
         Intrinsics.checkNotNullExpressionValue(com.google.gson.JsonNull.INSTANCE, "INSTANCE");
         var17 = (JsonElement)var10000;
      } else if (kxJson instanceof JsonObject) {
         com.google.gson.JsonObject gsonObj = new com.google.gson.JsonObject();
         Map $this$forEach$iv = (Map)kxJson;
         int $i$f$forEach = 0;

         for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
            int $i$a$_forEach_JsonUtil$convertKxJsonToGson$1 = 0;
            String key = (String)element$iv.getKey();
            kotlinx.serialization.json.JsonElement value = (kotlinx.serialization.json.JsonElement)element$iv.getValue();
            gsonObj.add(key, convertKxJsonToGson(value));
         }

         var17 = (JsonElement)gsonObj;
      } else if (kxJson instanceof JsonArray) {
         com.google.gson.JsonArray gsonArray = new com.google.gson.JsonArray();
         Iterable $this$forEach$iv = (Iterable)kxJson;
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            kotlinx.serialization.json.JsonElement it = (kotlinx.serialization.json.JsonElement)element$iv;
            int $i$a$_forEach_JsonUtil$convertKxJsonToGson$2 = 0;
            gsonArray.add(convertKxJsonToGson(it));
         }

         var17 = (JsonElement)gsonArray;
      } else {
         if (!(kxJson instanceof JsonPrimitive)) {
            throw new NoWhenBranchMatchedException();
         }

         var17 = (JsonElement)(
            ((JsonPrimitive)kxJson).isString()
               ? new com.google.gson.JsonPrimitive(((JsonPrimitive)kxJson).getContent())
               : (
                  JsonElementKt.getBooleanOrNull((JsonPrimitive)kxJson) != null
                     ? new com.google.gson.JsonPrimitive(JsonElementKt.getBoolean((JsonPrimitive)kxJson))
                     : (
                        JsonElementKt.getIntOrNull((JsonPrimitive)kxJson) != null
                           ? new com.google.gson.JsonPrimitive(JsonElementKt.getInt((JsonPrimitive)kxJson))
                           : (
                              JsonElementKt.getLongOrNull((JsonPrimitive)kxJson) != null
                                 ? new com.google.gson.JsonPrimitive(JsonElementKt.getLong((JsonPrimitive)kxJson))
                                 : (
                                    JsonElementKt.getDoubleOrNull((JsonPrimitive)kxJson) != null
                                       ? new com.google.gson.JsonPrimitive(JsonElementKt.getDouble((JsonPrimitive)kxJson))
                                       : (
                                          JsonElementKt.getFloatOrNull((JsonPrimitive)kxJson) != null
                                             ? new com.google.gson.JsonPrimitive(JsonElementKt.getFloat((JsonPrimitive)kxJson))
                                             : new com.google.gson.JsonPrimitive(((JsonPrimitive)kxJson).getContent())
                                       )
                                 )
                           )
                     )
               )
         );
      }

      return var17;
   }

   @NotNull
   public static final JsonElement toGson(@NotNull kotlinx.serialization.json.JsonElement $this$toGson) {
      Intrinsics.checkNotNullParameter($this$toGson, "this");
      return convertKxJsonToGson($this$toGson);
   }

   @NotNull
   public static final kotlinx.serialization.json.JsonElement convertGsonToKxJson(@NotNull JsonElement gson) {
      Intrinsics.checkNotNullParameter(gson, "gson");
      kotlinx.serialization.json.JsonElement var10000;
      if (gson instanceof com.google.gson.JsonNull) {
         var10000 = (kotlinx.serialization.json.JsonElement)JsonNull.INSTANCE;
      } else if (gson instanceof com.google.gson.JsonObject) {
         Map $i$f$map = MapsKt.createMapBuilder(((com.google.gson.JsonObject)gson).size());
         Map $this$convertGsonToKxJson_u24lambda_u242 = $i$f$map;
         int $i$a$_buildMap_JsonUtil$convertGsonToKxJson$1 = 0;

         for (Entry var7 : (java.util.Set<Entry>)(java.util.Set)((com.google.gson.JsonObject)gson).entrySet()) {
            Intrinsics.checkNotNull(var7);
            String key = (String)var7.getKey();
            JsonElement value = (JsonElement)var7.getValue();
            Intrinsics.checkNotNull(key);
            Intrinsics.checkNotNull(value);
            $this$convertGsonToKxJson_u24lambda_u242.put(key, convertGsonToKxJson(value));
         }

         Map var12 = MapsKt.build($i$f$map);
         var10000 = (kotlinx.serialization.json.JsonElement)(new JsonObject(var12));
      } else if (gson instanceof com.google.gson.JsonArray) {
         Iterable $this$map$iv = (Iterable)gson;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            JsonElement var19 = (JsonElement)item$iv$iv;
            int $i$a$_map_JsonUtil$convertGsonToKxJson$2 = 0;
            Intrinsics.checkNotNull(var19);
            destination$iv$iv.add(convertGsonToKxJson(var19));
         }

         List var13 = (List)destination$iv$iv;
         var10000 = (kotlinx.serialization.json.JsonElement)(new JsonArray(var13));
      } else {
         var10000 = gson instanceof com.google.gson.JsonPrimitive
            ? (kotlinx.serialization.json.JsonElement)(
               ((com.google.gson.JsonPrimitive)gson).isBoolean()
                  ? JsonElementKt.JsonPrimitive(((com.google.gson.JsonPrimitive)gson).getAsBoolean())
                  : (
                     ((com.google.gson.JsonPrimitive)gson).isNumber()
                        ? JsonElementKt.JsonPrimitive(((com.google.gson.JsonPrimitive)gson).getAsNumber())
                        : JsonElementKt.JsonPrimitive(((com.google.gson.JsonPrimitive)gson).getAsString())
                  )
            )
            : (kotlinx.serialization.json.JsonElement)JsonNull.INSTANCE;
      }

      return var10000;
   }

   @NotNull
   public static final kotlinx.serialization.json.JsonElement toKxJson(@NotNull JsonElement $this$toKxJson) {
      Intrinsics.checkNotNullParameter($this$toKxJson, "this");
      return convertGsonToKxJson($this$toKxJson);
   }
}
