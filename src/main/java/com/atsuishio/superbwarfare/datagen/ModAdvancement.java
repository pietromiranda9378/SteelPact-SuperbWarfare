package com.atsuishio.superbwarfare.datagen;

import com.atsuishio.superbwarfare.Mod;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MobEffectsPredicate;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.MinMaxBounds.Ints;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ModAdvancement {
   @NotNull
   public static final ModAdvancement.Companion Companion = new ModAdvancement.Companion(null);
   @NotNull
   private final String id;
   @NotNull
   private final net.minecraft.advancements.Advancement.Builder builder;
   @Nullable
   private ModAdvancement parent;
   @Nullable
   private Advancement result;
   @NotNull
   private static final ResourceLocation MAIN_BACKGROUND = Mod.Companion.loc("textures/block/sandbag.png");

   public ModAdvancement(@NotNull String id, @NotNull UnaryOperator<ModAdvancement.Builder> b) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(b, "b");
      super();
      this.id = id;
      net.minecraft.advancements.Advancement.Builder var10001 = net.minecraft.advancements.Advancement.Builder.advancement();
      Intrinsics.checkNotNullExpressionValue(var10001, "advancement(...)");
      this.builder = var10001;
      ModAdvancement.Builder builtInBuilder = new ModAdvancement.Builder();
      b.apply(builtInBuilder);
      ResourceLocation bg = null;
      if (Intrinsics.areEqual(this.id, "root")) {
         bg = MAIN_BACKGROUND;
      }

      net.minecraft.advancements.Advancement.Builder var10000 = this.builder;
      ItemStack var5 = builtInBuilder.getIcon();
      Intrinsics.checkNotNull(var5);
      var10000.display(
         var5,
         this.titleComponent(),
         (Component)Component.translatable(this.description()),
         bg,
         builtInBuilder.getType().getFrame(),
         builtInBuilder.getType().getToast(),
         builtInBuilder.getType().getAnnounce(),
         builtInBuilder.getType().getHide()
      );
   }

   @Nullable
   public final Advancement getResult() {
      return this.result;
   }

   public final void setResult(@Nullable Advancement var1) {
      this.result = <set-?>;
   }

   private final String title() {
      return "superbwarfare.advancement.main." + this.id;
   }

   private final Component titleComponent() {
      MutableComponent var10000 = Component.translatable(this.title());
      Intrinsics.checkNotNullExpressionValue(var10000, "translatable(...)");
      return (Component)var10000;
   }

   private final String description() {
      return this.title() + ".des";
   }

   public final void save(@NotNull Consumer<Advancement> t) {
      Intrinsics.checkNotNullParameter(t, "t");
      if (this.parent != null) {
         net.minecraft.advancements.Advancement.Builder var10000 = this.builder;
         ModAdvancement var10001 = this.parent;
         Intrinsics.checkNotNull(this.parent);
         Advancement var2 = var10001.result;
         Intrinsics.checkNotNull(var10001.result);
         var10000.parent(var2);
      }

      this.result = this.builder.save(t, Mod.Companion.loc("main/" + this.id).toString());
   }

      public final class Builder {
      @NotNull
      private ModAdvancement.Type type = ModAdvancement.Type.DEFAULT;
      private int keyIndex;
      @Nullable
      private ItemStack icon;

      @NotNull
      public final ModAdvancement.Type getType() {
         return this.type;
      }

      public final void setType(@NotNull ModAdvancement.Type var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.type = <set-?>;
      }

      public final int getKeyIndex() {
         return this.keyIndex;
      }

      public final void setKeyIndex(int var1) {
         this.keyIndex = <set-?>;
      }

      @Nullable
      public final ItemStack getIcon() {
         return this.icon;
      }

      public final void setIcon(@Nullable ItemStack var1) {
         this.icon = <set-?>;
      }

      @NotNull
      public final ModAdvancement.Builder type(@NotNull ModAdvancement.Type type) {
         Intrinsics.checkNotNullParameter(type, "type");
         this.type = type;
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder parent(@Nullable ModAdvancement other) {
         ModAdvancement.this.parent = other;
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder icon(@NotNull ItemLike item) {
         Intrinsics.checkNotNullParameter(item, "item");
         return this.icon(new ItemStack(item));
      }

      @NotNull
      public final ModAdvancement.Builder icon(@NotNull ItemStack stack) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         this.icon = stack;
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder whenBlockPlaced(@NotNull Block block) {
         Intrinsics.checkNotNullParameter(block, "block");
         TriggerInstance var10001 = TriggerInstance.placedBlock(block);
         Intrinsics.checkNotNullExpressionValue(var10001, "placedBlock(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenIconCollected() {
         ItemLike[] var1 = new ItemLike[1];
         ItemStack var10003 = this.icon;
         Intrinsics.checkNotNull(this.icon);
         var1[0] = var10003.getItem();
         net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
            var1
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "hasItems(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenItemCollected(@NotNull ItemLike itemProvider) {
         Intrinsics.checkNotNullParameter(itemProvider, "itemProvider");
         ItemLike[] var2 = new ItemLike[]{itemProvider};
         net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
            var2
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "hasItems(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenItemCollected(@NotNull TagKey<Item> tag) {
         Intrinsics.checkNotNullParameter(tag, "tag");
         ItemPredicate[] var2 = new ItemPredicate[]{
            new ItemPredicate(tag, null, Ints.ANY, Ints.ANY, EnchantmentPredicate.NONE, EnchantmentPredicate.NONE, null, NbtPredicate.ANY)
         };
         net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(
            var2
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "hasItems(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenItemConsumed(@NotNull ItemLike itemProvider) {
         Intrinsics.checkNotNullParameter(itemProvider, "itemProvider");
         net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance.usedItem(
            itemProvider
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "usedItem(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenIconConsumed() {
         ItemStack var10001 = this.icon;
         Intrinsics.checkNotNull(this.icon);
         net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance var1 = net.minecraft.advancements.critereon.ConsumeItemTrigger.TriggerInstance.usedItem(
            (ItemLike)var10001.getItem()
         );
         Intrinsics.checkNotNullExpressionValue(var1, "usedItem(...)");
         return this.externalTrigger((CriterionTriggerInstance)var1);
      }

      @NotNull
      public final ModAdvancement.Builder awardedForFree() {
         net.minecraft.advancements.critereon.PlayerTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.PlayerTrigger.TriggerInstance.tick();
         Intrinsics.checkNotNullExpressionValue(var10001, "tick(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder whenEffectChanged(@NotNull MobEffectsPredicate predicate) {
         Intrinsics.checkNotNullParameter(predicate, "predicate");
         net.minecraft.advancements.critereon.EffectsChangedTrigger.TriggerInstance var10001 = net.minecraft.advancements.critereon.EffectsChangedTrigger.TriggerInstance.hasEffects(
            predicate
         );
         Intrinsics.checkNotNullExpressionValue(var10001, "hasEffects(...)");
         return this.externalTrigger((CriterionTriggerInstance)var10001);
      }

      @NotNull
      public final ModAdvancement.Builder externalTrigger(@NotNull CriterionTriggerInstance trigger) {
         Intrinsics.checkNotNullParameter(trigger, "trigger");
         ModAdvancement.this.builder.addCriterion(String.valueOf(this.keyIndex), trigger);
         int var2 = this.keyIndex++;
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder requirement(@NotNull RequirementsStrategy strategy) {
         Intrinsics.checkNotNullParameter(strategy, "strategy");
         ModAdvancement.this.builder.requirements(strategy);
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder rewardExp(int exp) {
         ModAdvancement.this.builder.rewards(net.minecraft.advancements.AdvancementRewards.Builder.experience(exp).build());
         return this;
      }

      @NotNull
      public final ModAdvancement.Builder rewardLootTable(@NotNull ResourceLocation location) {
         Intrinsics.checkNotNullParameter(location, "location");
         ModAdvancement.this.builder.rewards(net.minecraft.advancements.AdvancementRewards.Builder.loot(location).build());
         return this;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getMAIN_BACKGROUND() {
         return ModAdvancement.MAIN_BACKGROUND;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Type {
      DEFAULT(FrameType.TASK, true, true, false),
      DEFAULT_NO_ANNOUNCE(FrameType.TASK, true, false, false),
      DEFAULT_CHALLENGE(FrameType.CHALLENGE, true, true, false),
      SILENT(FrameType.TASK, false, false, false),
      GOAL(FrameType.GOAL, true, true, false),
      SECRET(FrameType.TASK, true, true, true),
      SECRET_CHALLENGE(FrameType.CHALLENGE, true, true, true);

      @NotNull
      private final FrameType frame;
      private final boolean toast;
      private final boolean announce;
      private final boolean hide;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      private Type(FrameType frame, boolean toast, boolean announce, boolean hide) {
         this.frame = frame;
         this.toast = toast;
         this.announce = announce;
         this.hide = hide;
      }

      @NotNull
      public final FrameType getFrame() {
         return this.frame;
      }

      public final boolean getToast() {
         return this.toast;
      }

      public final boolean getAnnounce() {
         return this.announce;
      }

      public final boolean getHide() {
         return this.hide;
      }

      @NotNull
      public static EnumEntries<ModAdvancement.Type> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final ModAdvancement.Type[] $values() {
         return new ModAdvancement.Type[]{DEFAULT, DEFAULT_NO_ANNOUNCE, DEFAULT_CHALLENGE, SILENT, GOAL, SECRET, SECRET_CHALLENGE};
      }
   }
}
