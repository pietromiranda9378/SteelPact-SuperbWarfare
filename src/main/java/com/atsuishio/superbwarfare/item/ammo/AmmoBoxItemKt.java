package com.atsuishio.superbwarfare.item.ammo;

import com.atsuishio.superbwarfare.data.gun.Ammo;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class AmmoBoxItemKt {
   @NotNull
   public static final AmmoBoxItem.AmmoBoxData getAmmoBoxData(@NotNull ItemStack $this$ammoBoxData) {
      Intrinsics.checkNotNullParameter($this$ammoBoxData, "this");
      CompoundTag tag = $this$ammoBoxData.getOrCreateTag();
      Iterable $this$associateWith$iv = (Iterable)AmmoBoxItemKt.EntriesMappings.entries$0;
      int $i$f$associateWith = 0;
      LinkedHashMap result$iv = new LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
      );
      int $i$f$associateWithTo = 0;

      for (Object element$iv$iv : $this$associateWith$iv) {
         Map var10000 = result$iv;
         Ammo it = (Ammo)element$iv$iv;
         Map var12 = var10000;
         int $i$a$_associateWith_AmmoBoxItemKt$ammoBoxData$map$1 = 0;
         Integer var14 = it.get(tag);
         var12.put(element$iv$iv, var14);
      }

      Map var15 = result$iv;
      $i$f$associateWith = 0;
      result$iv = new LinkedHashMap();

      for (Entry entry$iv : (java.util.Set<Entry>)(java.util.Set)var15.entrySet()) {
         int it = ((Number)entry$iv.getValue()).intValue();
         int $i$a$_filterValues_AmmoBoxItemKt$ammoBoxData$map$2 = 0;
         if (it > 0) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      Map map = result$iv;
      return new AmmoBoxItem.AmmoBoxData(Ammo.getType(tag.getString("Type")), tag.getBoolean("IsDrop"), map);
   }

   public static final void setAmmoBoxData(@NotNull ItemStack $this$ammoBoxData, @NotNull AmmoBoxItem.AmmoBoxData value) {
      Intrinsics.checkNotNullParameter($this$ammoBoxData, "this");
      Intrinsics.checkNotNullParameter(value, "value");
      if (!Intrinsics.areEqual(value, $this$ammoBoxData)) {
         CompoundTag tag;
         String var11;
         label23: {
            tag = $this$ammoBoxData.getOrCreateTag();
            tag.putBoolean("IsDrop", value.isDrop());
            Ammo var10002 = value.getType();
            if (var10002 != null) {
               var11 = var10002.serializationName;
               if (var10002.serializationName != null) {
                  break label23;
               }
            }

            var11 = "All";
         }

         tag.putString("Type", var11);
         Map $this$forEach$iv = value.getStoredAmmo();
         int $i$f$forEach = 0;

         for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
            int $i$a$_forEach_AmmoBoxItemKt$ammoBoxData$1 = 0;
            Ammo ammo = (Ammo)element$iv.getKey();
            int count = ((Number)element$iv.getValue()).intValue();
            ammo.set(tag, count);
         }
      }
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
