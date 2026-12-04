package com.atsuishio.superbwarfare.data.loot;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.tools.JsonUtil;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.json.Json;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(bus = Bus.FORGE)
public final class WreckageLootDataManager extends SimpleJsonResourceReloadListener {
   @NotNull
   public static final WreckageLootDataManager INSTANCE = new WreckageLootDataManager();
   @NotNull
   private static final Map<ResourceLocation, WreckageLootData> data = new LinkedHashMap<>();

   private WreckageLootDataManager() {
      super(new Gson(), "sbw/loot");
   }

   protected void apply(
      @NotNull Map<ResourceLocation, ? extends JsonElement> pObject, @NotNull ResourceManager pResourceManager, @NotNull ProfilerFiller pProfiler
   ) {
      Intrinsics.checkNotNullParameter(pObject, "pObject");
      Intrinsics.checkNotNullParameter(pResourceManager, "pResourceManager");
      Intrinsics.checkNotNullParameter(pProfiler, "pProfiler");
      data.clear();
      int $i$f$forEach = 0;

      for (Entry element$iv : pObject.entrySet()) {
         int $i$a$-forEach-WreckageLootDataManager$apply$1 = 0;
         ResourceLocation id = (ResourceLocation)element$iv.getKey();
         JsonElement json = (JsonElement)element$iv.getValue();

         try {
            JsonObject obj = json.getAsJsonObject();
            Json $this$decodeFromJsonElement$iv = (Json)Json.Default;
            Intrinsics.checkNotNull(obj);
            kotlinx.serialization.json.JsonElement json$iv = JsonUtil.toKxJson((JsonElement)obj);
            int $i$f$decodeFromJsonElement = 0;
            $this$decodeFromJsonElement$iv.getSerializersModule();
            WreckageLootData jsonx = (WreckageLootData)$this$decodeFromJsonElement$iv.decodeFromJsonElement(
               (DeserializationStrategy)WreckageLootData.Companion.serializer(), json$iv
            );
            data.put(id, jsonx);
         } catch (Exception var17) {
            Mod.LOGGER.error("Failed to load wreckage loot data for {}", id, var17);
         }
      }
   }

   @Nullable
   public final WreckageLootData getLootData(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return data.get(id);
   }

   @Nullable
   public final WreckageLootData getLootData(@NotNull EntityType<?> type) {
      Intrinsics.checkNotNullParameter(type, "type");
      return data.get(ForgeRegistries.ENTITY_TYPES.getKey(type));
   }

   @SubscribeEvent
   public final void onAddReloadListeners(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)this);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
      this.apply((Map<ResourceLocation, ? extends JsonElement>)p0, p1, p2);
   }
}
