package com.atsuishio.superbwarfare.item.armor;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.init.ModAttributes;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tiers.ModArmorMaterial;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.GeoArmorRenderer;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import java.util.function.Consumer;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public final class UsHelmetPasgtItem extends ArmorItem {
   @NotNull
   public static final UsHelmetPasgtItem.Companion Companion = new UsHelmetPasgtItem.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/armor/us_helmet_pasgt.png");

   public UsHelmetPasgtItem() {
      super(ModArmorMaterial.CEMENTED_CARBIDE, Type.HELMET, new Properties());
   }

   public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      consumer.accept(
         new IClientItemExtensions() {
            private GeoArmorRenderer renderer;

            public HumanoidModel<?> getHumanoidArmorModel(
               LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original
            ) {
               if (this.renderer == null) {
                  this.renderer = new GeoArmorRenderer(
                     BedrockModelLoader.getArmorModel(BedrockModelLoader.INSTANCE.getUS_HELMET_PASGT_MODEL()), UsHelmetPasgtItem.Companion.getTEXTURE()
                  );
               }

               GeoArmorRenderer var10000 = this.renderer;
               Intrinsics.checkNotNull(this.renderer);
               var10000.preparePose(livingEntity, itemStack, equipmentSlot, original);
               var10000 = this.renderer;
               Intrinsics.checkNotNull(this.renderer);
               return (HumanoidModel<?>)var10000;
            }
         }
      );
   }

   @NotNull
   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Multimap map = super.getDefaultAttributeModifiers(slot);
      UUID uuid = new UUID(slot.toString().hashCode(), 0L);
      if (slot == EquipmentSlot.HEAD) {
         map = (Multimap & HashMultimap)HashMultimap.create(map);
         ((HashMultimap)map)
            .put(
               ModAttributes.BULLET_RESISTANCE.get(),
               new AttributeModifier(
                  uuid, "superbwarfare_attribute_modifier", 0.2 * Math.max(0.0, 1 - (double)stack.getDamageValue() / stack.getMaxDamage()), Operation.ADDITION
               )
            );
      }

      Intrinsics.checkNotNull(map);
      return map;
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return UsHelmetPasgtItem.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
