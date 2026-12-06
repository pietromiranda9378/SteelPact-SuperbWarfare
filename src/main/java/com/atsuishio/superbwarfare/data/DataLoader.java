package com.atsuishio.superbwarfare.data;

import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel;
import com.atsuishio.superbwarfare.network.PacketLimitProfiles;
import com.atsuishio.superbwarfare.network.message.receive.DataSyncMessage;
import com.atsuishio.superbwarfare.serialization.SerializersModuleKt;
import com.atsuishio.superbwarfare.serialization.kserializer.CompressedStringSerializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.SerializersKt;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import kotlinx.serialization.json.JsonKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class DataLoader {
   @NotNull
   public static final DataLoader INSTANCE = new DataLoader();
   @JvmField
   @NotNull
   public static final Gson GSON;
   @NotNull
   private static final Json JSON = JsonKt.Json(kotlinx.serialization.json.Json.Default, DataLoader::JSON$lambda$0);
   @JvmField
   @NotNull
   public static final LoadingCache<Object, JsonObject> JSON_OBJECT_CACHE;
   @NotNull
   private static final Map<String, DataLoader.GeneralData<?>> LOADED_DATA = new LinkedHashMap<>();
   @NotNull
   private static final Map<String, DataLoader.GeneralData<?>> LOADED_RESOURCE = new LinkedHashMap<>();
   @NotNull
   private static final ComplexJsonResourceReloadListener SERVER_LISTENER = new ComplexJsonResourceReloadListener(LOADED_DATA, PackType.SERVER_DATA);
   @NotNull
   private static final ComplexJsonResourceReloadListener CLIENT_LISTENER = new ComplexJsonResourceReloadListener(LOADED_RESOURCE, PackType.CLIENT_RESOURCES);
   public static final int DATA_SYNC_TARGET_COMPRESSED_BYTES = 524288;
   public static final int DATA_SYNC_MAX_COMPRESSED_BYTES = 1047552;
   public static final int DATA_SYNC_MAX_DECOMPRESSED_BYTES = 12582912;
   @NotNull
   private static final AtomicLong NEXT_SYNC_ID = new AtomicLong(0L);

   private DataLoader() {
   }

   @NotNull
   public final Json getJSON() {
      return JSON;
   }

   /** @deprecated */
   // $VF: synthetic method
   public static void getJSON$annotations() {
   }

   @NotNull
   public final Map<String, DataLoader.GeneralData<?>> getLOADED_DATA() {
      return LOADED_DATA;
   }

   @NotNull
   public final Map<String, DataLoader.GeneralData<?>> getLOADED_RESOURCE() {
      return LOADED_RESOURCE;
   }

   @NotNull
   public final ComplexJsonResourceReloadListener getSERVER_LISTENER() {
      return SERVER_LISTENER;
   }

   @NotNull
   public final ComplexJsonResourceReloadListener getCLIENT_LISTENER() {
      return CLIENT_LISTENER;
   }

   @SubscribeEvent
   public static void __sub_addDataReloadListener_1(@NotNull AddReloadListenerEvent event) {
      INSTANCE.addDataReloadListener(event);
   }

   public final void addDataReloadListener(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)SERVER_LISTENER);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createData(
      @NotNull String directory, @NotNull Class<T> clazz, boolean synced, boolean isKtData, @Nullable Consumer<Map<String, Object>> onReload
   ) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      DataLoader.GeneralData data = LOADED_DATA.get(directory);
      if (data != null) {
         DataMap var10000 = data.getProxyMap();
         Intrinsics.checkNotNull(
            var10000,
            "null cannot be cast to non-null type com.atsuishio.superbwarfare.data.DataMap<T of com.atsuishio.superbwarfare.data.DataLoader.createData>"
         );
         return var10000;
      } else {
         DataMap proxyMap = new DataMap(directory, LOADED_DATA);
         LOADED_DATA.put(directory, new DataLoader.GeneralData(clazz, proxyMap, new HashMap<>(), synced, isKtData, onReload));
         return proxyMap;
      }
   }

   // $VF: synthetic method
   public static DataMap createData$default(DataLoader var0, String var1, Class var2, boolean var3, boolean var4, Consumer var5, int var6, Object var7) {
      if ((var6 & 4) != 0) {
         var3 = false;
      }

      if ((var6 & 8) != 0) {
         var4 = false;
      }

      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.createData(var1, var2, var3, var4, var5);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createResource(
      @NotNull String directory, @NotNull Class<T> clazz, boolean isKtData, @Nullable Consumer<Map<String, Object>> onReload
   ) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      DataLoader.GeneralData resource = LOADED_RESOURCE.get(directory);
      if (resource != null) {
         DataMap var10000 = resource.getProxyMap();
         Intrinsics.checkNotNull(
            var10000,
            "null cannot be cast to non-null type com.atsuishio.superbwarfare.data.DataMap<T of com.atsuishio.superbwarfare.data.DataLoader.createResource>"
         );
         return var10000;
      } else {
         DataMap proxyMap = new DataMap(directory, LOADED_RESOURCE);
         LOADED_RESOURCE.put(directory, new DataLoader.GeneralData(clazz, proxyMap, new HashMap<>(), false, isKtData, onReload));
         return proxyMap;
      }
   }

   // $VF: synthetic method
   public static DataMap createResource$default(DataLoader var0, String var1, Class var2, boolean var3, Consumer var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = false;
      }

      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.createResource(var1, var2, var3, var4);
   }

   @JvmStatic
   @NotNull
   public static final GsonBuilder createCommonBuilder() {
      GsonBuilder var10000 = new GsonBuilder()
         .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
         .setLenient()
         .serializeSpecialFloatingPointValues()
         .registerTypeAdapter(Vec2.class, new Vec2Adapter())
         .registerTypeAdapter(Vec3.class, new Vec3Adapter())
         .registerTypeAdapter(ResourceLocation.class, new ResourceLocationAdapter())
         .registerTypeAdapter(SoundEvent.class, new SoundEventAdapter())
         .registerTypeAdapter(ModColor.class, new ModColor.ModColorAdapter())
         .registerTypeAdapter(StringOrVec3.class, new StringOrVec3.StringOrVec3Adapter())
         .registerTypeAdapter(CollisionLevel.Limit.class, new CollisionLevel.LimitAdapter())
         .registerTypeAdapterFactory(new ObjectToList.AdapterFactory())
         .registerTypeAdapterFactory(new StringToObject.AdapterFactory());
      Intrinsics.checkNotNullExpressionValue(var10000, "registerTypeAdapterFactory(...)");
      return var10000;
   }

   @JvmStatic
   @Nullable
   public static final Object processValue(@Nullable Object value) {
      Object var10000;
      if (value instanceof ObjectToList) {
         Iterable $this$map$iv = ((ObjectToList)value).list;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            int $i$a$_map_DataLoader$processValue$1 = 0;
            destination$iv$iv.add(processValue(item$iv$iv));
         }

         var10000 = (List)destination$iv$iv;
      } else {
         var10000 = value instanceof StringToObject ? processValue(((StringToObject)value).value) : value;
      }

      return var10000;
   }

   @NotNull
   public final List<DataSyncMessage> buildSyncPackets$superbwarfare(@NotNull String key, @NotNull DataLoader.GeneralData<?> data) {
      Intrinsics.checkNotNullParameter(key, "key");
      Intrinsics.checkNotNullParameter(data, "data");
      HashMap source = data.getDataMap();
      List cachedPackets = data.getCachedSyncPackets$superbwarfare();
      if (cachedPackets != null && data.getCachedSyncSource$superbwarfare() == source) {
         return cachedPackets;
      } else {
         String fullJson = data.serializeMapToString$superbwarfare(source);
         Charset var10000 = StandardCharsets.UTF_8;
         Intrinsics.checkNotNullExpressionValue(StandardCharsets.UTF_8, "UTF_8");
         byte[] var9 = fullJson.getBytes(var10000);
         Intrinsics.checkNotNullExpressionValue(var9, "getBytes(...)");
         int fullUtf8Bytes = var9.length;
         int fullCompressedBytes = fullUtf8Bytes <= 12582912
            ? CompressedStringSerializer.INSTANCE.compressedBytes$superbwarfare(fullJson).length
            : Integer.MAX_VALUE;
         List built = fullUtf8Bytes <= 12582912 && fullCompressedBytes <= 524288
            ? CollectionsKt.listOf(new DataSyncMessage(key, fullJson))
            : this.buildChunkedSyncPackets(key, data, source, fullUtf8Bytes, fullCompressedBytes);
         data.setCachedSyncSource$superbwarfare(source);
         data.setCachedSyncPackets$superbwarfare(built);
         return built;
      }
   }

   private final List<DataSyncMessage> buildChunkedSyncPackets(
      String key, DataLoader.GeneralData<?> data, Map<String, ? extends Object> source, int fullUtf8Bytes, int fullCompressedBytes
   ) {
      if (source.isEmpty()) {
         return CollectionsKt.listOf(new DataSyncMessage(key, "{}"));
      } else {
         Iterable $this$sortedBy$iv = source.entrySet();
         int $i$f$sortedBy = 0;
         List entries = CollectionsKt.sortedWith((Iterable<java.util.Map.Entry<String, ?>>)$this$sortedBy$iv, java.util.Comparator.comparing(it -> it.getKey()));
         int estByRaw = (int)Math.ceil((double)fullUtf8Bytes / 12582912);
         $i$f$sortedBy = fullCompressedBytes == Integer.MAX_VALUE ? estByRaw : (int)Math.ceil((double)fullCompressedBytes / 524288);
         int initialChunks = RangesKt.coerceAtMost(Math.max(2, Math.max(estByRaw, $i$f$sortedBy)), entries.size());
         ArrayList chunkPayloads = new ArrayList(initialChunks);
         int step = (entries.size() + initialChunks - 1) / initialChunks;
         int pos = 0;

         while (pos < entries.size()) {
            int next = RangesKt.coerceAtMost(pos + step, entries.size());
            buildChunkedSyncPackets$emitRange(entries, data, chunkPayloads, key, pos, next);
            pos = next;
         }

         if (chunkPayloads.size() == 1) {
            Object var10003 = chunkPayloads.get(0);
            Intrinsics.checkNotNullExpressionValue(var10003, "get(...)");
            return CollectionsKt.listOf(new DataSyncMessage(key, (String)var10003));
         } else if (chunkPayloads.size() > 128) {
            int $i$a$_require_DataLoader$buildChunkedSyncPackets$1 = 0;
            String var31 = "Data sync '" + key + "' required " + chunkPayloads.size() + " chunks (limit=128)";
            throw new IllegalArgumentException(var31.toString());
         } else {
            long syncId = NEXT_SYNC_ID.incrementAndGet();
            Iterable $this$mapIndexed$iv = chunkPayloads;
            int $i$f$mapIndexed = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
            int $i$f$mapIndexedTo = 0;
            int index$iv$iv = 0;

            for (Object item$iv$iv : $this$mapIndexed$iv) {
               int var23 = index$iv$iv++;
               if (var23 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               String payload = (String)item$iv$iv;
               int $i$a$_mapIndexed_DataLoader$buildChunkedSyncPackets$2 = 0;
               destination$iv$iv.add(new DataSyncMessage(DataSyncMessage.Companion.chunkPath$superbwarfare(key, syncId, var23, chunkPayloads.size()), payload));
            }

            return (List<DataSyncMessage>)destination$iv$iv;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onDataPackSync_2(@NotNull OnDatapackSyncEvent event) {
      INSTANCE.onDataPackSync(event);
   }

   public final void onDataPackSync(@NotNull OnDatapackSyncEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      MinecraftServer server = event.getPlayerList().getServer();
      Map $this$filter$iv = LOADED_DATA;
      int $i$f$filter = 0;
      Map destination$iv$iv = new LinkedHashMap();
      int $i$f$filterTo = 0;

      for (Entry element$iv$iv : (java.util.Set<Entry>)(java.util.Set)$this$filter$iv.entrySet()) {
         int $i$a$_filter_DataLoader$onDataPackSync$1 = 0;
         if (((DataLoader.GeneralData)element$iv$iv.getValue()).getSynced()) {
            destination$iv$iv.put(element$iv$iv.getKey(), element$iv$iv.getValue());
         }
      }

      $i$f$filter = 0;

      for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)destination$iv$iv.entrySet()) {
         int $i$a$_forEach_DataLoader$onDataPackSync$2 = 0;
         String key = (String)element$iv.getKey();
         DataLoader.GeneralData data = (DataLoader.GeneralData)element$iv.getValue();
         List packets = INSTANCE.buildSyncPackets$superbwarfare(key, data);
         ServerPlayer player = event.getPlayer();

         for (ServerPlayer playerx : player != null ? CollectionsKt.listOf(player) : event.getPlayerList().getPlayers()) {
            if (!server.isSingleplayerOwner(playerx.getGameProfile())) {
               for (DataSyncMessage packet : (java.lang.Iterable<DataSyncMessage>)(packets)) {
                  MinecraftUtil.sendPacket((Player)playerx, packet);
               }
            }
         }
      }
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createData(@NotNull String directory, @NotNull Class<T> clazz, boolean synced, boolean isKtData) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      return createData$default(this, directory, clazz, synced, isKtData, null, 16, null);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createData(@NotNull String directory, @NotNull Class<T> clazz, boolean synced) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      return createData$default(this, directory, clazz, synced, false, null, 24, null);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createData(@NotNull String directory, @NotNull Class<T> clazz) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      return createData$default(this, directory, clazz, false, false, null, 28, null);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createResource(@NotNull String directory, @NotNull Class<T> clazz, boolean isKtData) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      return createResource$default(this, directory, clazz, isKtData, null, 8, null);
   }

   @JvmOverloads
   @NotNull
   public final <T> DataMap<T> createResource(@NotNull String directory, @NotNull Class<T> clazz) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(clazz, "clazz");
      return createResource$default(this, directory, clazz, false, null, 12, null);
   }

   private static final Unit JSON$lambda$0(JsonBuilder $this$Json) {
      Intrinsics.checkNotNullParameter($this$Json, "$this$Json");
      $this$Json.setLenient(true);
      $this$Json.setIgnoreUnknownKeys(true);
      $this$Json.setSerializersModule(SerializersModuleKt.getSerializersModule());
      $this$Json.setAllowTrailingComma(true);
      $this$Json.setAllowSpecialFloatingPointValues(true);
      return Unit.INSTANCE;
   }

   private static final void buildChunkedSyncPackets$emitRange(
      List<? extends Entry<String, ? extends Object>> entries,
      DataLoader.GeneralData<?> $data,
      ArrayList<String> chunkPayloads,
      String $key,
      int start,
      int endExclusive
   ) {
      LinkedHashMap subset = new LinkedHashMap(endExclusive - start);

      for (int i = start; i < endExclusive; i++) {
         Entry entry = (Entry)entries.get(i);
         subset.put(entry.getKey(), entry.getValue());
      }

      String json = $data.serializeMapToString$superbwarfare(subset);
      Charset var10000 = StandardCharsets.UTF_8;
      Intrinsics.checkNotNullExpressionValue(StandardCharsets.UTF_8, "UTF_8");
      byte[] var17 = json.getBytes(var10000);
      Intrinsics.checkNotNullExpressionValue(var17, "getBytes(...)");
      int utf8Bytes = var17.length;
      int compressedBytes = utf8Bytes <= PacketLimitProfiles.INSTANCE.getDATASET().getMaxDecompressedBytes()
         ? CompressedStringSerializer.INSTANCE.compressedBytes$superbwarfare(json).length
         : Integer.MAX_VALUE;
      boolean fits = utf8Bytes <= 12582912 && compressedBytes <= 524288;
      if (fits) {
         chunkPayloads.add(json);
      } else {
         int count = endExclusive - start;
         if (count > 1) {
            int mid = start + count / 2;
            buildChunkedSyncPackets$emitRange(entries, $data, chunkPayloads, $key, start, mid);
            buildChunkedSyncPackets$emitRange(entries, $data, chunkPayloads, $key, mid, endExclusive);
         } else if (utf8Bytes > PacketLimitProfiles.INSTANCE.getDATASET().getMaxDecompressedBytes() || compressedBytes > 1047552) {
            int $i$a$_require_DataLoader$buildChunkedSyncPackets$emitRange$1 = 0;
            String var16 = "Single data sync entry '"
               + ((Entry)entries.get(start)).getKey()
               + "' in '"
               + $key
               + "' exceeds wire limits ("
               + utf8Bytes
               + " UTF-8 bytes, "
               + compressedBytes
               + " compressed bytes)";
            throw new IllegalArgumentException(var16.toString());
         } else {
            chunkPayloads.add(json);
         }
      }
   }

   static {
      Gson var10000 = createCommonBuilder().create();
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      GSON = var10000;
      LoadingCache var0 = CacheBuilder.newBuilder().weakKeys().build(new CacheLoader<Object, JsonObject>() {
         public JsonObject load(Object obj) {
            Intrinsics.checkNotNullParameter(obj, "obj");
            JsonObject var10000x = DataLoader.GSON.toJsonTree(obj).getAsJsonObject();
            Intrinsics.checkNotNullExpressionValue(var10000x, "getAsJsonObject(...)");
            return var10000x;
         }

      });
      Intrinsics.checkNotNullExpressionValue(var0, "build(...)");
      JSON_OBJECT_CACHE = var0;
   }

   @EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
      public static final class ClientReloadListener {
      @NotNull
      public static final DataLoader.ClientReloadListener INSTANCE = new DataLoader.ClientReloadListener();

      private ClientReloadListener() {
      }

      @SubscribeEvent
      public static void __sub_addResourceReloadListener_3(@NotNull RegisterClientReloadListenersEvent event) {
         INSTANCE.addResourceReloadListener(event);
      }

      public final void addResourceReloadListener(@NotNull RegisterClientReloadListenersEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         event.registerReloadListener((PreparableReloadListener)DataLoader.INSTANCE.getCLIENT_LISTENER());
      }
   }

      public static final class GeneralData<T> {
      @NotNull
      private final Class<?> type;
      @NotNull
      private final DataMap<T> proxyMap;
      @NotNull
      private volatile HashMap<String, Object> dataMap;
      private final boolean synced;
      private final boolean isKtData;
      @Nullable
      private final Consumer<Map<String, Object>> onReload;
      @NotNull
      private final Lazy mapType$delegate;
      @Nullable
      private volatile HashMap<String, Object> cachedSyncSource;
      @Nullable
      private volatile List<DataSyncMessage> cachedSyncPackets;

      public GeneralData(
         @NotNull Class<?> type,
         @NotNull DataMap<T> proxyMap,
         @NotNull HashMap<String, Object> dataMap,
         boolean synced,
         boolean isKtData,
         @Nullable Consumer<Map<String, Object>> onReload
      ) {
         super();
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(proxyMap, "proxyMap");
         Intrinsics.checkNotNullParameter(dataMap, "dataMap");
         this.type = type;
         this.proxyMap = proxyMap;
         this.dataMap = dataMap;
         this.synced = synced;
         this.isKtData = isKtData;
         this.onReload = onReload;
         this.mapType$delegate = LazyKt.lazy(() -> DataLoader.GeneralData.mapType_delegate$lambda$0(this));
      }

      // $VF: synthetic method
      public GeneralData(Class var1, DataMap var2, HashMap var3, boolean var4, boolean var5, Consumer var6, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, var3, var4, ((var7 & 16) != 0 ? (false) : var5), var6);
   }

      @NotNull
      public final Class<?> getType() {
         return this.type;
      }

      @NotNull
      public final DataMap<T> getProxyMap() {
         return this.proxyMap;
      }

      @NotNull
      public final HashMap<String, Object> getDataMap() {
         return this.dataMap;
      }

      public final void setDataMap(@NotNull HashMap<String, Object> var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.dataMap = var1;
      }

      public final boolean getSynced() {
         return this.synced;
      }

      public final boolean isKtData() {
         return this.isKtData;
      }

      @Nullable
      public final Consumer<Map<String, Object>> getOnReload() {
         return this.onReload;
      }

      @NotNull
      public final TypeToken<?> getMapType() {
         Lazy var1 = this.mapType$delegate;
         return (TypeToken<?>)var1.getValue();
      }

      @Nullable
      public final HashMap<String, Object> getCachedSyncSource$superbwarfare() {
         return this.cachedSyncSource;
      }

      public final void setCachedSyncSource$superbwarfare(@Nullable HashMap<String, Object> var1) {
         this.cachedSyncSource = var1;
      }

      @Nullable
      public final List<DataSyncMessage> getCachedSyncPackets$superbwarfare() {
         return this.cachedSyncPackets;
      }

      public final void setCachedSyncPackets$superbwarfare(@Nullable List<DataSyncMessage> var1) {
         this.cachedSyncPackets = var1;
      }

      @NotNull
      public final String serializeToString() {
         return this.serializeMapToString$superbwarfare(this.dataMap);
      }

      @NotNull
      public final String serializeMapToString$superbwarfare(@NotNull Map<String, ? extends Object> map) {
         Intrinsics.checkNotNullParameter(map, "map");
         String var2;
         if (this.isKtData) {
            Json var10000 = DataLoader.INSTANCE.getJSON();
            Type var10001 = this.getMapType().getType();
            Intrinsics.checkNotNullExpressionValue(var10001, "getType(...)");
            var2 = var10000.encodeToString((SerializationStrategy)SerializersKt.serializer(var10001), map);
         } else {
            var2 = DataLoader.GSON.toJson(map);
            Intrinsics.checkNotNull(var2);
         }

         return var2;
      }

      @NotNull
      public final Class<?> component1() {
         return this.type;
      }

      @NotNull
      public final DataMap<T> component2() {
         return this.proxyMap;
      }

      @NotNull
      public final HashMap<String, Object> component3() {
         return this.dataMap;
      }

      public final boolean component4() {
         return this.synced;
      }

      public final boolean component5() {
         return this.isKtData;
      }

      @Nullable
      public final Consumer<Map<String, Object>> component6() {
         return this.onReload;
      }

      @NotNull
      public final DataLoader.GeneralData<T> copy(
         @NotNull Class<?> type,
         @NotNull DataMap<T> proxyMap,
         @NotNull HashMap<String, Object> dataMap,
         boolean synced,
         boolean isKtData,
         @Nullable Consumer<Map<String, Object>> onReload
      ) {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(proxyMap, "proxyMap");
         Intrinsics.checkNotNullParameter(dataMap, "dataMap");
         return new DataLoader.GeneralData<>(type, proxyMap, dataMap, synced, isKtData, onReload);
      }

      // $VF: synthetic method
      public static DataLoader.GeneralData copy$default(
         DataLoader.GeneralData var0, Class var1, DataMap var2, HashMap var3, boolean var4, boolean var5, Consumer var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.type;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.proxyMap;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.dataMap;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.synced;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.isKtData;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.onReload;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "GeneralData(type="
            + this.type
            + ", proxyMap="
            + this.proxyMap
            + ", dataMap="
            + this.dataMap
            + ", synced="
            + this.synced
            + ", isKtData="
            + this.isKtData
            + ", onReload="
            + this.onReload
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.type.hashCode();
         result = result * 31 + this.proxyMap.hashCode();
         result = result * 31 + this.dataMap.hashCode();
         result = result * 31 + Boolean.hashCode(this.synced);
         result = result * 31 + Boolean.hashCode(this.isKtData);
         return result * 31 + (this.onReload == null ? 0 : this.onReload.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DataLoader.GeneralData var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.type, var2.type)) {
            return false;
         } else if (!Intrinsics.areEqual(this.proxyMap, var2.proxyMap)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dataMap, var2.dataMap)) {
            return false;
         } else if (this.synced != var2.synced) {
            return false;
         } else {
            return this.isKtData != var2.isKtData ? false : Intrinsics.areEqual(this.onReload, var2.onReload);
         }
      }

      private static final TypeToken mapType_delegate$lambda$0(DataLoader.GeneralData this$0) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Type var10000 = HashMap.class;
         Type[] var1 = new Type[]{String.class, this$0.type};
         TypeToken var2 = TypeToken.getParameterized(var10000, var1);
         Intrinsics.checkNotNull(var2);
         return var2;
      }
   }
}
