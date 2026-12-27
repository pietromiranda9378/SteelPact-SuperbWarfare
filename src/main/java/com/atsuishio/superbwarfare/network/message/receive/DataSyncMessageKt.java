package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.tools.JavaUtilKt;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializersKt;
import kotlinx.serialization.json.Json;
import org.jetbrains.annotations.NotNull;

public final class DataSyncMessageKt {
   @NotNull
   private static final HashMap<String, PendingChunkSync> PENDING_CHUNK_SYNCS = new HashMap<>();

   // $VF: Extended synchronized range to monitorexit
   public static final void clearPendingDataSyncs() {
      HashMap var0 = PENDING_CHUNK_SYNCS;
      synchronized (var0) {
         int $i$a$_synchronized_DataSyncMessageKt$clearPendingDataSyncs$1 = 0;
         PENDING_CHUNK_SYNCS.clear();
         Unit var3 = Unit.INSTANCE;
      }
   }

   private static final ChunkDescriptor parseChunkDescriptor(String path) {
      int markerIndex = StringsKt.indexOf(path, "#chunk/", 0, false);
      if (markerIndex < 0) {
         return null;
      } else {
         String var10000 = path.substring(0, markerIndex);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
         String directory = var10000;
         var10000 = path.substring(markerIndex + 7);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
         CharSequence var10 = var10000;
         char[] syncId = new char[]{'/'};
         List parts = StringsKt.split(var10, syncId, false, 0);
         if (parts.size() != 3) {
            throw new IllegalStateException("Malformed data sync chunk header '" + path + "'");
         } else {
            Long var11 = StringsKt.toLongOrNull((String)parts.get(0));
            if (var11 != null) {
               long var8 = var11;
               Integer var12 = StringsKt.toIntOrNull((String)parts.get(1));
               if (var12 != null) {
                  int index = var12;
                  Integer var13 = StringsKt.toIntOrNull((String)parts.get(2));
                  if (var13 != null) {
                     int total = var13;
                     if ((2 <= total ? total < 129 : false) && (0 <= index ? index < total : false)) {
                        return new ChunkDescriptor(directory, var8, index, total);
                     } else {
                        throw new IllegalStateException("Out-of-range data sync chunk " + index + "/" + total + " in '" + path + "'");
                     }
                  } else {
                     throw new IllegalStateException("Malformed data sync chunk total in '" + path + "'");
                  }
               } else {
                  throw new IllegalStateException("Malformed data sync chunk index in '" + path + "'");
               }
            } else {
               throw new IllegalStateException("Malformed data sync chunk id in '" + path + "'");
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static final Map<String, Object> decodeDataSyncMap(String directory, DataLoader.GeneralData<?> data, String jsonData) {
      Object decoded;
      if (data.isKtData()) {
         Json json = DataLoader.INSTANCE.getJSON();
         Type mapType = data.getMapType().getType();
         Intrinsics.checkNotNullExpressionValue(mapType, "getType(...)");
         decoded = json.decodeFromString((DeserializationStrategy)SerializersKt.serializer(mapType), jsonData);
      } else {
         decoded = DataLoader.GSON.fromJson(jsonData, data.getMapType());
      }

      Map<String, Object> map = (Map<String, Object>)decoded;
      if (map == null) {
         throw new IllegalStateException("the server's " + directory + " data decodes to nothing");
      } else {
         return map;
      }
   }

   private static final void populateIds(Map<String, ? extends Object> map) {
      for (Entry var2 : (java.util.Set<Entry>)(java.util.Set)map.entrySet()) {
         String key = (String)var2.getKey();
         Object value = var2.getValue();
         if (value instanceof IDBasedData) {
            ((IDBasedData)value).setId(key);
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   public static final void applyDataSync(@NotNull String path, @NotNull String jsonData) {
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(jsonData, "jsonData");
      ChunkDescriptor chunk = parseChunkDescriptor(path);
      if (chunk == null) {
         DataLoader.GeneralData var27 = DataLoader.INSTANCE.getLOADED_DATA().get(path);
         if (var27 == null) {
            throw new IllegalStateException(
               "the server sent data for '" + path + "', a directory this client's Superb Warfare does not load (different mod versions?)"
            );
         } else {
            DataLoader.GeneralData data = var27;
            Map map = decodeDataSyncMap(path, data, jsonData);
            HashMap exception = PENDING_CHUNK_SYNCS;
            synchronized (exception) {
               int $i$a$_synchronized_DataSyncMessageKt$applyDataSync$1 = 0;
               PendingChunkSync var19 = PENDING_CHUNK_SYNCS.remove(path);
            }

            HashMap nextMap = new HashMap(map);
            populateIds(nextMap);
            data.setDataMap(nextMap);
            Consumer var28 = data.getOnReload();
            if (var28 != null) {
               JavaUtilKt.invoke(var28, nextMap);
            }
         }
      } else {
         DataLoader.GeneralData var10000 = DataLoader.INSTANCE.getLOADED_DATA().get(chunk.getDirectory());
         if (var10000 == null) {
            throw new IllegalStateException(
               "the server sent data for '" + chunk.getDirectory() + "', a directory this client's Superb Warfare does not load (different mod versions?)"
            );
         } else {
            DataLoader.GeneralData data = var10000;

            Map completedMap;
            try {
               completedMap = decodeDataSyncMap(chunk.getDirectory(), data, jsonData);
            } catch (Exception var13) {
               HashMap var8 = PENDING_CHUNK_SYNCS;
               synchronized (var8) {
                  int $i$a$_synchronized_DataSyncMessageKt$applyDataSync$chunkMap$1 = 0;
                  PendingChunkSync var22 = PENDING_CHUNK_SYNCS.remove(chunk.getDirectory());
               }

               throw var13;
            }

            Map chunkMap = completedMap;
            HashMap var7 = PENDING_CHUNK_SYNCS;
            HashMap var21;
            synchronized (var7) {
               int $i$a$_synchronized_DataSyncMessageKt$applyDataSync$completedMap$1 = 0;
               HashMap var25;
               if (chunk.getIndex() == 0) {
                  PendingChunkSync staged = new PendingChunkSync(chunk.getSyncId(), chunk.getTotal(), 1, new HashMap<>(chunkMap));
                  PENDING_CHUNK_SYNCS.put(chunk.getDirectory(), staged);
                  var25 = null;
               } else {
                  PendingChunkSync pending = PENDING_CHUNK_SYNCS.get(chunk.getDirectory());
                  if (pending == null
                     || pending.getSyncId() != chunk.getSyncId()
                     || pending.getTotal() != chunk.getTotal()
                     || pending.getNextIndex() != chunk.getIndex()) {
                     PENDING_CHUNK_SYNCS.remove(chunk.getDirectory());
                     throw new IllegalStateException(
                        "Unexpected data sync chunk "
                           + (chunk.getIndex() + 1)
                           + "/"
                           + chunk.getTotal()
                           + " (sync "
                           + chunk.getSyncId()
                           + ") for '"
                           + chunk.getDirectory()
                           + "'"
                     );
                  }

                  pending.getMerged().putAll(chunkMap);
                  int var10 = pending.getNextIndex();
                  pending.setNextIndex(var10 + 1);
                  if (pending.getNextIndex() == pending.getTotal()) {
                     PENDING_CHUNK_SYNCS.remove(chunk.getDirectory());
                     var25 = pending.getMerged();
                  } else {
                     var25 = null;
                  }
               }

               var21 = var25;
            }

            if (var21 != null) {
               populateIds(var21);
               data.setDataMap(var21);
               Consumer var26 = data.getOnReload();
               if (var26 != null) {
                  JavaUtilKt.invoke(var26, var21);
               }
            }
         }
      }
   }
}
