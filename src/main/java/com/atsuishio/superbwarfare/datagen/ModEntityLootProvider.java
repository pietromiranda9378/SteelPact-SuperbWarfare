package com.atsuishio.superbwarfare.datagen;

import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import java.util.stream.Stream;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModEntityLootProvider extends EntityLootSubProvider {
   public ModEntityLootProvider() {
      super(FeatureFlags.REGISTRY.allFlags());
   }

   public void generate() {
      this.add(
         (EntityType)ModEntities.STEEL_COIL.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls((NumberProvider)ConstantValue.exactly(1.0F))
                  .add(
                     (Builder)LootItem.lootTableItem((ItemLike)ModItems.STEEL_BLOCK.get())
                        .apply(
                           (net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder)SetItemCountFunction.setCount(
                              (NumberProvider)ConstantValue.exactly(3.0F)
                           )
                        )
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls((NumberProvider)ConstantValue.exactly(1.0F))
                  .add(LootItem.lootTableItem((ItemLike)ModItems.STEEL_BLOCK.get()).when(LootItemRandomChanceCondition.randomChance(0.5F)))
            )
      );
      this.add((EntityType)ModEntities.TARGET.get(), LootTable.lootTable());
      this.add((EntityType)ModEntities.DPS_GENERATOR.get(), LootTable.lootTable());
      this.add(
         (EntityType)ModEntities.SENPAI.get(),
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls((NumberProvider)ConstantValue.exactly(1.0F))
                  .add((Builder)LootItem.lootTableItem((ItemLike)Items.APPLE).setWeight(80))
                  .add((Builder)LootItem.lootTableItem((ItemLike)Items.GOLDEN_APPLE).setWeight(19))
                  .add((Builder)LootItem.lootTableItem((ItemLike)Items.ENCHANTED_GOLDEN_APPLE).setWeight(1))
            )
      );
   }

   @NotNull
   protected Stream<EntityType<?>> getKnownEntityTypes() {
      Stream var10000 = ModEntities.INSTANCE.getREGISTRY().getEntries().stream().map(_a0 -> ModEntityLootProvider.getKnownEntityTypes$lambda$0((RegistryObject)_a0));
      Intrinsics.checkNotNullExpressionValue(var10000, "map(...)");
      return var10000;
   }

   private static final EntityType getKnownEntityTypes$lambda$0(RegistryObject it) {
      return (EntityType)it.get();
   }

   private static final EntityType getKnownEntityTypes$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (EntityType)$tmp0.invoke(p0);
   }
}
