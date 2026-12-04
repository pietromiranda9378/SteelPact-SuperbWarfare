package com.atsuishio.superbwarfare.datagen.base;

import com.atsuishio.superbwarfare.data.loot.WreckageLootData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.JsonUtil;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.json.Json;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public abstract class SbwWreckageLootProvider implements DataProvider {
   @NotNull
   private final PackOutput output;
   @NotNull
   private final ExistingFileHelper existingFileHelper;
   @NotNull
   private final List<WreckageLootData> lootData;

   public SbwWreckageLootProvider(@NotNull PackOutput output, @NotNull ExistingFileHelper existingFileHelper) {
      super();
      Intrinsics.checkNotNullParameter(output, "output");
      Intrinsics.checkNotNullParameter(existingFileHelper, "existingFileHelper");
      this.output = output;
      this.existingFileHelper = existingFileHelper;
      this.lootData = new ArrayList<>();
   }

   @NotNull
   public final PackOutput getOutput() {
      return this.output;
   }

   @NotNull
   public final ExistingFileHelper getExistingFileHelper() {
      return this.existingFileHelper;
   }

   @NotNull
   protected final List<WreckageLootData> getLootData() {
      return this.lootData;
   }

   public abstract void generate();

   public final void add(@NotNull EntityType<? extends VehicleEntity> type, @NotNull WreckageLootData.Builder builder) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(builder, "builder");
      ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(type);
      if (var10000 != null) {
         ResourceLocation id = var10000;
         this.lootData.add(builder.build(id));
      }
   }

   @NotNull
   public CompletableFuture<?> run(@NotNull CachedOutput pOutput) {
      Intrinsics.checkNotNullParameter(pOutput, "pOutput");
      this.generate();
      List list = new ArrayList();
      PathProvider pathProvider = this.output.createPathProvider(Target.DATA_PACK, "sbw/loot");
      Function1 consumer = _a0 -> SbwWreckageLootProvider.run$lambda$0(this, pathProvider, list, pOutput, ((WreckageLootData)_a0));

      for (WreckageLootData loot : this.lootData) {
         consumer.invoke(loot);
      }

      Collection $this$toTypedArray$iv = list;
      int $i$f$toTypedArray = 0;
      CompletableFuture[] var10 = ((java.util.Collection<CompletableFuture>)$this$toTypedArray$iv).toArray(new CompletableFuture[0]);
      CompletableFuture var10000 = CompletableFuture.allOf(Arrays.copyOf(var10, var10.length));
      Intrinsics.checkNotNullExpressionValue(var10000, "allOf(...)");
      return var10000;
   }

   private static final boolean run$lambda$0(
      SbwWreckageLootProvider this$0, PathProvider $pathProvider, List $list, CachedOutput $pOutput, WreckageLootData data
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($list, "$list");
      Intrinsics.checkNotNullParameter($pOutput, "$pOutput");
      Intrinsics.checkNotNullParameter(data, "data");
      ResourceLocation id = data.getId();
      if (this$0.existingFileHelper.exists(id, PackType.SERVER_DATA, ".json", "sbw/loot")) {
         throw new IllegalArgumentException("Duplicate wreckage loot data: " + id);
      } else {
         Path path = $pathProvider.json(id);
         Json $this$encodeToJsonElement$iv = (Json)Json.Default;
         int $i$f$encodeToJsonElement = 0;
         $this$encodeToJsonElement$iv.getSerializersModule();
         CompletableFuture var10001 = DataProvider.saveStable(
            $pOutput,
            JsonUtil.toGson($this$encodeToJsonElement$iv.encodeToJsonElement((SerializationStrategy)WreckageLootData.Companion.serializer(), data)),
            path
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "saveStable(...)");
         return $list.add(var10001);
      }
   }
}
