package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries.Keys;
import org.jetbrains.annotations.NotNull;

public final class ModSerializers {
   @NotNull
   public static final ModSerializers INSTANCE = new ModSerializers();
   private static final int MAX_FLAT_LIST_ELEMENTS = 4096;
   private static final int MAX_GUN_DATA_ENTRIES = 64;
   private static final int MAX_WEAPON_NAME_CHARS = 128;
   private static final int MAX_GUN_DATA_NBT_BYTES = 262144;
   private static final int MAX_NESTED_LISTS = 512;
   private static final int MAX_NESTED_LIST_ELEMENTS = 512;
   @NotNull
   private static final DeferredRegister<EntityDataSerializer<?>> REGISTRY;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityDataSerializer<List<Integer>>> INT_LIST_SERIALIZER;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityDataSerializer<List<Float>>> FLOAT_LIST_SERIALIZER;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityDataSerializer<Map<String, GunData>>> VEHICLE_GUN_DATA_MAP_SERIALIZER;
   @JvmField
   @NotNull
   public static final RegistryObject<EntityDataSerializer<List<List<Short>>>> SHORT_LIST_LIST_SERIALIZER;

   private ModSerializers() {
   }

   @NotNull
   public final DeferredRegister<EntityDataSerializer<?>> getREGISTRY() {
      return REGISTRY;
   }

   private final int readBoundedSize(FriendlyByteBuf buf, int maximum, String label) {
      int size = buf.readVarInt();
      if (0 <= size ? size > maximum : true) {
         int $i$a$_require_ModSerializers$readBoundedSize$1 = 0;
         String var6 = label + " size " + size + " exceeds " + maximum;
         throw new IllegalArgumentException(var6.toString());
      } else {
         return size;
      }
   }

   private static final void INT_LIST_SERIALIZER$lambda$4$lambda$1(FriendlyByteBuf buf, List list) {
      if (list.size() > 4096) {
         int $i$a$_require_ModSerializers$INT_LIST_SERIALIZER$1$1$1 = 0;
         String var6 = "Integer entity-data list is too large";
         throw new IllegalArgumentException(var6.toString());
      } else {
         int start = buf.writerIndex();
         buf.writeVarInt(list.size());
         Iterator var3 = list.iterator();

         while (var3.hasNext()) {
            int v = ((Number)var3.next()).intValue();
            buf.writeVarInt(v);
         }

         NetworkTelemetry.INSTANCE.recordEntityDataDirty("int_list", buf.writerIndex() - start);
      }
   }

   private static final List INT_LIST_SERIALIZER$lambda$4$lambda$3(FriendlyByteBuf buf) {
      ModSerializers var10000 = INSTANCE;
      Intrinsics.checkNotNull(buf);
      int length = var10000.readBoundedSize(buf, 4096, "integer entity-data list");
      ArrayList list = new ArrayList(length);

      for (int var3 = 0; var3 < length; var3++) {
         int $i$a$_repeat_ModSerializers$INT_LIST_SERIALIZER$1$2$1 = 0;
         list.add(buf.readVarInt());
      }

      return list;
   }

   private static final EntityDataSerializer INT_LIST_SERIALIZER$lambda$4() {
      return EntityDataSerializer.simple(ModSerializers::INT_LIST_SERIALIZER$lambda$4$lambda$1, ModSerializers::INT_LIST_SERIALIZER$lambda$4$lambda$3);
   }

   private static final void FLOAT_LIST_SERIALIZER$lambda$11$lambda$7(FriendlyByteBuf buf, List list) {
      if (list.size() > 4096) {
         int $i$a$_require_ModSerializers$FLOAT_LIST_SERIALIZER$1$1$1 = 0;
         String var8 = "Float entity-data list is too large";
         throw new IllegalArgumentException(var8.toString());
      } else {
         int start = buf.writerIndex();
         buf.writeVarInt(list.size());
         Iterator var3 = list.iterator();

         while (var3.hasNext()) {
            float v = ((Number)var3.next()).floatValue();
            if (Float.isInfinite(v) || Float.isNaN(v)) {
               int $i$a$_require_ModSerializers$FLOAT_LIST_SERIALIZER$1$1$2 = 0;
               String var9 = "Non-finite float entity data";
               throw new IllegalArgumentException(var9.toString());
            }

            buf.writeFloat(v);
         }

         NetworkTelemetry.INSTANCE.recordEntityDataDirty("float_list", buf.writerIndex() - start);
      }
   }

   private static final List FLOAT_LIST_SERIALIZER$lambda$11$lambda$10(FriendlyByteBuf buf) {
      ModSerializers var10000 = INSTANCE;
      Intrinsics.checkNotNull(buf);
      int length = var10000.readBoundedSize(buf, 4096, "float entity-data list");
      ArrayList list = new ArrayList(length);

      for (int var3 = 0; var3 < length; var3++) {
         int $i$a$_repeat_ModSerializers$FLOAT_LIST_SERIALIZER$1$2$1 = 0;
         float value = buf.readFloat();
         if (Float.isInfinite(value) || Float.isNaN(value)) {
            int $i$a$_require_ModSerializers$FLOAT_LIST_SERIALIZER$1$2$1$1 = 0;
            String var9 = "Non-finite float entity data";
            throw new IllegalArgumentException(var9.toString());
         }

         list.add(value);
      }

      return list;
   }

   private static final EntityDataSerializer FLOAT_LIST_SERIALIZER$lambda$11() {
      return EntityDataSerializer.simple(ModSerializers::FLOAT_LIST_SERIALIZER$lambda$11$lambda$7, ModSerializers::FLOAT_LIST_SERIALIZER$lambda$11$lambda$10);
   }

   private static final void VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17$lambda$14(FriendlyByteBuf buf, Map map) {
      if (map.size() > 64) {
         int $i$a$_require_ModSerializers$VEHICLE_GUN_DATA_MAP_SERIALIZER$1$1$1 = 0;
         String var8 = "Vehicle gun-data map is too large";
         throw new IllegalArgumentException(var8.toString());
      } else {
         int start = buf.writerIndex();
         buf.writeVarInt(map.size());

         for (Entry kv : (java.util.Set<Entry>)(java.util.Set)map.entrySet()) {
            buf.writeUtf((String)kv.getKey(), 128);
            int tagStart = buf.writerIndex();
            buf.writeNbt(((GunData)kv.getValue()).stack.getShareTag());
            if (buf.writerIndex() - tagStart > 262144) {
               int $i$a$_require_ModSerializers$VEHICLE_GUN_DATA_MAP_SERIALIZER$1$1$2 = 0;
               String var9 = "Vehicle gun-data NBT exceeds 262144 bytes";
               throw new IllegalArgumentException(var9.toString());
            }
         }

         NetworkTelemetry.INSTANCE.recordEntityDataDirty("vehicle_gun_data_map", buf.writerIndex() - start);
      }
   }

   private static final Map VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17$lambda$16(FriendlyByteBuf buf) {
      ModSerializers var10000 = INSTANCE;
      Intrinsics.checkNotNull(buf);
      int length = var10000.readBoundedSize(buf, 64, "vehicle gun-data map");
      LinkedHashMap map = new LinkedHashMap(length);

      for (int var3 = 0; var3 < length; var3++) {
         int $i$a$_repeat_ModSerializers$VEHICLE_GUN_DATA_MAP_SERIALIZER$1$2$1 = 0;
         String weaponName = buf.readUtf(128);
         CompoundTag tag = buf.readNbt(new NbtAccounter(262144L));
         ItemStack gunItemStack = new ItemStack((ItemLike)ModItems.VEHICLE_GUN.get());
         gunItemStack.setTag(tag);
         map.put(weaponName, GunData.Companion.from$default(GunData.Companion, gunItemStack, null, 2, null));
      }

      return map;
   }

   private static final EntityDataSerializer VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17() {
      return EntityDataSerializer.simple(
         ModSerializers::VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17$lambda$14, ModSerializers::VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17$lambda$16
      );
   }

   private static final void SHORT_LIST_LIST_SERIALIZER$lambda$25$lambda$21(FriendlyByteBuf buf, List list) {
      if (list.size() > 512) {
         int $i$a$_require_ModSerializers$SHORT_LIST_LIST_SERIALIZER$1$1$1 = 0;
         String var12 = "Nested short entity-data list is too large";
         throw new IllegalArgumentException(var12.toString());
      } else {
         int start = buf.writerIndex();
         buf.writeVarInt(list.size());

         for (List sl : (java.lang.Iterable<List>)(list)) {
            if (sl.size() > 512) {
               int $i$a$_require_ModSerializers$SHORT_LIST_LIST_SERIALIZER$1$1$2 = 0;
               String var14 = "Nested short entity-data row is too large";
               throw new IllegalArgumentException(var14.toString());
            }

            buf.writeVarInt(sl.size());
            Iterable $this$forEach$iv = sl;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               short it = ((Number)element$iv).shortValue();
               int $i$a$_forEach_ModSerializers$SHORT_LIST_LIST_SERIALIZER$1$1$3 = 0;
               buf.writeShort(it);
            }
         }

         NetworkTelemetry.INSTANCE.recordEntityDataDirty("short_list_list", buf.writerIndex() - start);
      }
   }

   private static final List SHORT_LIST_LIST_SERIALIZER$lambda$25$lambda$24(FriendlyByteBuf buf) {
      ModSerializers var10000 = INSTANCE;
      Intrinsics.checkNotNull(buf);
      int size = var10000.readBoundedSize(buf, 512, "nested short entity-data list");
      ArrayList list = new ArrayList(size);

      for (int var3 = 0; var3 < size; var3++) {
         int $i$a$_repeat_ModSerializers$SHORT_LIST_LIST_SERIALIZER$1$2$1 = 0;
         int slSize = INSTANCE.readBoundedSize(buf, 512, "nested short entity-data row");
         ArrayList sl = new ArrayList(slSize);

         for (int var8 = 0; var8 < slSize; var8++) {
            int $i$a$_repeat_ModSerializers$SHORT_LIST_LIST_SERIALIZER$1$2$1$1 = 0;
            sl.add(buf.readShort());
         }

         list.add(sl);
      }

      return list;
   }

   private static final EntityDataSerializer SHORT_LIST_LIST_SERIALIZER$lambda$25() {
      return EntityDataSerializer.simple(
         ModSerializers::SHORT_LIST_LIST_SERIALIZER$lambda$25$lambda$21, ModSerializers::SHORT_LIST_LIST_SERIALIZER$lambda$25$lambda$24
      );
   }

   static {
      DeferredRegister var10000 = DeferredRegister.create(Keys.ENTITY_DATA_SERIALIZERS, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      REGISTRY = var10000;
      RegistryObject var0 = REGISTRY.register("int_list_serializer", ModSerializers::INT_LIST_SERIALIZER$lambda$4);
      Intrinsics.checkNotNullExpressionValue(var0, "register(...)");
      INT_LIST_SERIALIZER = var0;
      RegistryObject var1 = REGISTRY.register("float_list_serializer", ModSerializers::FLOAT_LIST_SERIALIZER$lambda$11);
      Intrinsics.checkNotNullExpressionValue(var1, "register(...)");
      FLOAT_LIST_SERIALIZER = var1;
      RegistryObject var2 = REGISTRY.register("vehicle_gun_data_map_serializer", ModSerializers::VEHICLE_GUN_DATA_MAP_SERIALIZER$lambda$17);
      Intrinsics.checkNotNullExpressionValue(var2, "register(...)");
      VEHICLE_GUN_DATA_MAP_SERIALIZER = var2;
      RegistryObject var3 = REGISTRY.register("short_list_list_serializer", ModSerializers::SHORT_LIST_LIST_SERIALIZER$lambda$25);
      Intrinsics.checkNotNullExpressionValue(var3, "register(...)");
      SHORT_LIST_LIST_SERIALIZER = var3;
   }
}
